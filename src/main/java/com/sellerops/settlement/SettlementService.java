package com.sellerops.settlement;

import com.sellerops.audit.AuditService;
import com.sellerops.common.BusinessException;
import com.sellerops.common.IndiaTime;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import com.sellerops.order.Channel;
import com.sellerops.order.OrderStatus;
import com.sellerops.order.SalesOrder;
import com.sellerops.user.CurrentUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Imports payout files and compares each line with the amount we expect. */
@Service
@Transactional
@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
public class SettlementService {

    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final int CHUNK = 1000;
    private static final BigDecimal TOLERANCE = BigDecimal.ONE;
    private static final Duration PAYOUT_TIME = Duration.ofDays(14);

    @PersistenceContext
    private EntityManager em;

    private final JdbcTemplate jdbc;
    private final AuditService audit;
    private final CurrentUser currentUser;
    private final IndiaTime time;

    public SettlementService(JdbcTemplate jdbc, AuditService audit, CurrentUser currentUser, IndiaTime time) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.currentUser = currentUser;
        this.time = time;
    }

    // ---------------------------------------------------------------- import

    /** Imports the whole file or nothing. */
    public Long importFile(Channel channel, String fileName, byte[] content) {
        if (content.length == 0) {
            throw new BusinessException("Choose a CSV file.");
        }
        if (content.length > MAX_BYTES) {
            throw new BusinessException("The file is larger than 5 MB.");
        }
        List<CsvRow> rows = SettlementCsv.parse(content);

        // Orders are locked first, so two imports can't settle the same order together.
        Map<String, SalesOrder> orders = lockOrders(channel, rows);
        String sha256 = sha256(content);
        long sameFile = em.createQuery("select count(f) from SettlementFile f where f.sha256 = :sha", Long.class)
                .setParameter("sha", sha256).getSingleResult();
        if (sameFile > 0) {
            throw new BusinessException("This file was already imported.");
        }

        Map<Long, BigDecimal> saleTotals = saleTotals(orders);
        Map<String, Refund> refunds = completedRefunds(orders);
        Set<String> settled = alreadySettled(channel, orders);
        List<FeeRule> rules = em.createQuery("select r from FeeRule r where r.channel = :channel", FeeRule.class)
                .setParameter("channel", channel).getResultList();

        String safeName = fileName == null || fileName.isBlank() ? "settlement.csv"
                : fileName.substring(Math.max(0, fileName.length() - 200));
        SettlementFile file = new SettlementFile(channel, safeName, sha256, currentUser.reference(), time.now());
        em.persist(file);
        em.flush();

        List<Object[]> values = new ArrayList<>();
        for (CsvRow row : rows) {
            SalesOrder order = orders.get(row.orderNo());
            BigDecimal amount = null;
            if (order != null && order.getStatus() == OrderStatus.DELIVERED) {
                if (row.type() == LineType.SALE) {
                    amount = saleTotals.get(order.getId());
                } else {
                    Refund refund = refunds.get(row.returnNo());
                    amount = refund != null && refund.orderId().equals(order.getId()) ? refund.amount() : null;
                }
            }
            BigDecimal expected = null;
            MatchStatus status;
            if (amount == null) {
                status = MatchStatus.UNKNOWN_ORDER;
            } else {
                expected = expectedNet(row.type(), amount, ruleFor(rules, order));
                status = compare(row, expected, settled.add(settledKey(row.type(), row.orderNo(), row.returnNo())));
            }
            BigDecimal difference = expected == null ? null : row.net().subtract(expected);
            values.add(new Object[] {file.getId(), row.lineNo(), row.orderNo(), row.returnNo(), row.type().name(),
                    row.gross(), row.fees(), row.net(), expected, difference, status.name()});
        }
        // Hibernate can't batch inserts with auto-increment ids, so JDBC writes the lines.
        // Both use the same connection and transaction.
        jdbc.batchUpdate("insert into settlement_line (file_id, line_no, external_order_no, return_no, line_type, "
                + "gross, fees, net, expected_net, difference, match_status) values (?,?,?,?,?,?,?,?,?,?,?)", values);
        audit.record("SETTLEMENT_IMPORTED", "SettlementFile", file.getId(),
                channel + " " + safeName + ", " + rows.size() + " lines");
        return file.getId();
    }

    /** The order of these checks matters: a second payout is a duplicate even when its amount is right. */
    private static MatchStatus compare(CsvRow row, BigDecimal expected, boolean firstTime) {
        if (!firstTime) {
            return MatchStatus.DUPLICATE;
        }
        if (expected == null) {
            return MatchStatus.NO_FEE_RULE;
        }
        boolean wrong = row.net().subtract(expected).abs().compareTo(TOLERANCE) > 0;
        return wrong ? MatchStatus.WRONG_AMOUNT : MatchStatus.MATCHED;
    }

    private static BigDecimal expectedNet(LineType type, BigDecimal amount, FeeRule rule) {
        if (rule == null) {
            return null;
        }
        return type == LineType.SALE ? rule.expectedForSale(amount) : rule.expectedForRefund(amount);
    }

    private static FeeRule ruleFor(List<FeeRule> rules, SalesOrder order) {
        return rules.stream().filter(rule -> rule.covers(IndiaTime.dateOf(order.getPlacedAt()))).findFirst().orElse(null);
    }

    private Map<String, SalesOrder> lockOrders(Channel channel, List<CsvRow> rows) {
        Map<String, SalesOrder> orders = new HashMap<>();
        for (List<String> numbers : chunks(rows.stream().map(CsvRow::orderNo).distinct().sorted().toList())) {
            em.createQuery("select o from SalesOrder o where o.channel = :channel "
                            + "and o.externalOrderNo in :numbers order by o.id", SalesOrder.class)
                    .setParameter("channel", channel)
                    .setParameter("numbers", numbers)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getResultList()
                    .forEach(order -> orders.put(order.getExternalOrderNo(), order));
        }
        return orders;
    }

    private Map<Long, BigDecimal> saleTotals(Map<String, SalesOrder> orders) {
        Map<Long, BigDecimal> totals = new HashMap<>();
        for (List<SalesOrder> chunk : chunks(List.copyOf(orders.values()))) {
            em.createQuery("select l.salesOrder.id, sum(l.quantity * l.unitPrice) from SalesOrderLine l "
                            + "where l.salesOrder in :orders group by l.salesOrder.id", Object[].class)
                    .setParameter("orders", chunk).getResultList()
                    .forEach(row -> totals.put((Long) row[0], (BigDecimal) row[1]));
        }
        return totals;
    }

    private record Refund(Long orderId, BigDecimal amount) {
    }

    private Map<String, Refund> completedRefunds(Map<String, SalesOrder> orders) {
        Map<String, Refund> refunds = new HashMap<>();
        for (List<SalesOrder> chunk : chunks(List.copyOf(orders.values()))) {
            em.createQuery("select r.returnNo, r.salesOrder.id, sum(l.refundAmount) from ReturnLine l "
                            + "join l.returnRequest r where r.salesOrder in :orders "
                            + "and r.status = com.sellerops.returns.ReturnStatus.COMPLETED "
                            + "group by r.returnNo, r.salesOrder.id", Object[].class)
                    .setParameter("orders", chunk).getResultList()
                    .forEach(row -> refunds.put((String) row[0], new Refund((Long) row[1], (BigDecimal) row[2])));
        }
        return refunds;
    }

    /** Keys of sales and refunds that an earlier file already paid. Unknown orders don't count. */
    private Set<String> alreadySettled(Channel channel, Map<String, SalesOrder> orders) {
        Set<String> settled = new HashSet<>();
        for (List<String> numbers : chunks(List.copyOf(orders.keySet()))) {
            em.createQuery("select l.lineType, l.externalOrderNo, l.returnNo from SettlementLine l "
                            + "where l.file.channel = :channel and l.externalOrderNo in :numbers "
                            + "and l.matchStatus <> com.sellerops.settlement.MatchStatus.UNKNOWN_ORDER", Object[].class)
                    .setParameter("channel", channel).setParameter("numbers", numbers).getResultList()
                    .forEach(row -> settled.add(settledKey((LineType) row[0], (String) row[1], (String) row[2])));
        }
        return settled;
    }

    private static String settledKey(LineType type, String orderNo, String returnNo) {
        return type == LineType.SALE ? "SALE " + orderNo : "REFUND " + returnNo;
    }

    private static <T> List<List<T>> chunks(List<T> all) {
        List<List<T>> chunks = new ArrayList<>();
        for (int i = 0; i < all.size(); i += CHUNK) {
            chunks.add(all.subList(i, Math.min(all.size(), i + CHUNK)));
        }
        return chunks;
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------------------------------------------------------------- review

    public void resolve(Long fileId, Long lineId, String note) {
        if (note == null || note.isBlank() || note.length() > 250) {
            throw new BusinessException("Enter a note of 1 to 250 characters.");
        }
        SettlementLine line = em.find(SettlementLine.class, lineId, LockModeType.PESSIMISTIC_WRITE);
        if (line == null || !line.getFile().getId().equals(fileId)) {
            throw new NotFoundException("Settlement line was not found.");
        }
        line.resolve(currentUser.reference(), time.now(), note.trim());
        audit.record("DIFFERENCE_RESOLVED", "SettlementLine", lineId, line.getExternalOrderNo() + ": " + note.trim());
    }

    // ---------------------------------------------------------------- reading

    private static final String FILE_ROW = "select new com.sellerops.settlement.FileRow(f.id, f.channel, f.fileName, "
            + "u.fullName, f.createdAt, (select count(l) from SettlementLine l where l.file = f), "
            + "(select count(l) from SettlementLine l where l.file = f and l.resolvedAt is null "
            + "and l.matchStatus <> com.sellerops.settlement.MatchStatus.MATCHED)) "
            + "from SettlementFile f join f.importedBy u ";

    @Transactional(readOnly = true)
    public PageResult<FileRow> files(int page) {
        return PageResult.of(em.createQuery(FILE_ROW + "order by f.id desc", FileRow.class),
                em.createQuery("select count(f) from SettlementFile f", Long.class), page);
    }

    @Transactional(readOnly = true)
    public FileSummary summary(Long fileId) {
        FileRow file = em.createQuery(FILE_ROW + "where f.id = :id", FileRow.class).setParameter("id", fileId)
                .getResultStream().findFirst()
                .orElseThrow(() -> new NotFoundException("Settlement was not found."));
        Map<MatchStatus, Long> counts = new EnumMap<>(MatchStatus.class);
        for (MatchStatus status : MatchStatus.values()) {
            counts.put(status, 0L);
        }
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal difference = BigDecimal.ZERO;
        for (Object[] row : em.createQuery("select l.matchStatus, count(l), sum(l.net), "
                        + "coalesce(sum(l.difference), 0) from SettlementLine l where l.file.id = :id "
                        + "group by l.matchStatus", Object[].class).setParameter("id", fileId).getResultList()) {
            counts.put((MatchStatus) row[0], (Long) row[1]);
            net = net.add((BigDecimal) row[2]);
            if (row[0] == MatchStatus.WRONG_AMOUNT) {
                difference = difference.add((BigDecimal) row[3]);
            }
        }
        return new FileSummary(file, counts, net, difference);
    }

    @Transactional(readOnly = true)
    public PageResult<SettlementLine> lines(Long fileId, MatchStatus status, int page) {
        String where = " where l.file.id = :id and (:status is null or l.matchStatus = :status)";
        return PageResult.of(
                em.createQuery("select l from SettlementLine l left join fetch l.resolvedBy" + where
                                + " order by l.lineNo", SettlementLine.class)
                        .setParameter("id", fileId).setParameter("status", status),
                em.createQuery("select count(l) from SettlementLine l" + where, Long.class)
                        .setParameter("id", fileId).setParameter("status", status),
                page);
    }

    /** Orders delivered more than 14 days ago with no SALE line in any file of their channel. */
    @Transactional(readOnly = true)
    public PageResult<MissingPayout> missing(int page) {
        Instant before = time.now().minus(PAYOUT_TIME);
        String from = " from SalesOrder o where o.status = com.sellerops.order.OrderStatus.DELIVERED "
                + "and o.deliveredAt < :before and not exists (select l.id from SettlementLine l "
                + "where l.externalOrderNo = o.externalOrderNo and l.file.channel = o.channel "
                + "and l.lineType = com.sellerops.settlement.LineType.SALE)";
        return PageResult.of(
                em.createQuery("select new com.sellerops.settlement.MissingPayout(o.id, o.channel, o.externalOrderNo, "
                                + "o.deliveredAt, (select sum(l.quantity * l.unitPrice) from SalesOrderLine l "
                                + "where l.salesOrder = o))" + from + " order by o.deliveredAt, o.id",
                                MissingPayout.class).setParameter("before", before),
                em.createQuery("select count(o)" + from, Long.class).setParameter("before", before),
                page);
    }
}
