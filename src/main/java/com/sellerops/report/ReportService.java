package com.sellerops.report;

import com.sellerops.common.IndiaTime;
import com.sellerops.common.PageResult;
import com.sellerops.user.CurrentUser;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reports are plain SQL, because they add up many rows and change nothing. */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final int CHART_DAYS = 30;
    private static final int SLOW_DAYS = 30;
    private static final int PAYOUT_DAYS = 14;

    /** Joins an order to the fee rule that was valid on its day in India. */
    private static final String FEE_RULE_JOIN = " left join fee_rule f on f.channel = o.channel "
            + "and date(convert_tz(o.placed_at, '+00:00', '+05:30')) between f.valid_from "
            + "and coalesce(f.valid_to, '9999-12-31') ";

    private final JdbcTemplate jdbc;
    private final IndiaTime time;
    private final CurrentUser currentUser;
    private final int minimumDays;

    public ReportService(JdbcTemplate jdbc, IndiaTime time, CurrentUser currentUser,
                         @Value("${app.stock.minimum-days}") int minimumDays) {
        this.jdbc = jdbc;
        this.time = time;
        this.currentUser = currentUser;
        this.minimumDays = minimumDays;
    }

    // ---------------------------------------------------------------- profit

    /** Both days are included. In UTC this is a half-open range: start included, end excluded. */
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    public ProfitSummary profitSummary(LocalDate from, LocalDate to) {
        Object[] period = {Timestamp.from(IndiaTime.startOf(from)), Timestamp.from(IndiaTime.startOf(to.plusDays(1)))};

        // First one row per order, then the fee of each order, then the totals.
        Map<String, Object> sales = jdbc.queryForMap("select count(*) as orders, coalesce(sum(t.gross), 0) as sales, "
                + "coalesce(sum(round(t.gross * f.commission_percent / 100 + f.fixed_fee, 2)), 0) as fees, "
                + "coalesce(sum(f.id is null), 0) as without_rule "
                + "from (select o.id, sum(l.quantity * l.unit_price) as gross from sales_order o "
                + "join sales_order_line l on l.order_id = o.id "
                + "where o.delivered_at >= ? and o.delivered_at < ? group by o.id) t "
                + "join sales_order o on o.id = t.id" + FEE_RULE_JOIN, period);

        BigDecimal goodsCost = jdbc.queryForObject("select coalesce(sum(a.quantity * b.unit_cost), 0) "
                + "from sales_order o join sales_order_line l on l.order_id = o.id "
                + "join stock_allocation a on a.order_line_id = l.id join stock_batch b on b.id = a.batch_id "
                + "where o.delivered_at >= ? and o.delivered_at < ?", BigDecimal.class, period);

        Map<String, Object> returns = jdbc.queryForMap("select coalesce(sum(t.refund), 0) as refunds, "
                + "coalesce(sum(t.restocked), 0) as restocked, coalesce(sum(t.damaged), 0) as damaged, "
                + "coalesce(sum(round(t.refund * f.commission_percent / 100, 2)), 0) as fee_reversals "
                + "from (select r.id, r.order_id, sum(rl.refund_amount) as refund, "
                + "sum(case when rl.disposition = 'RESTOCK' then rl.quantity * b.unit_cost else 0 end) as restocked, "
                + "sum(case when rl.disposition = 'DAMAGED' then rl.quantity * b.unit_cost else 0 end) as damaged "
                + "from return_request r join return_line rl on rl.return_id = r.id "
                + "join stock_allocation a on a.id = rl.allocation_id join stock_batch b on b.id = a.batch_id "
                + "where r.completed_at >= ? and r.completed_at < ? group by r.id, r.order_id) t "
                + "join sales_order o on o.id = t.order_id" + FEE_RULE_JOIN, period);

        BigDecimal writtenOff = jdbc.queryForObject("select coalesce(sum(-m.quantity * b.unit_cost), 0) "
                + "from stock_movement m join stock_batch b on b.id = m.batch_id "
                + "where m.movement_type = 'WRITE_OFF' and m.created_at >= ? and m.created_at < ?",
                BigDecimal.class, period);

        return new ProfitSummary(((Number) sales.get("orders")).longValue(), (BigDecimal) sales.get("sales"),
                (BigDecimal) returns.get("refunds"), goodsCost, (BigDecimal) returns.get("restocked"),
                (BigDecimal) sales.get("fees"), (BigDecimal) returns.get("fee_reversals"), writtenOff,
                (BigDecimal) returns.get("damaged"), ((Number) sales.get("without_rule")).longValue());
    }

    /**
     * The cost of each line is added up first and then joined to the line. Joining the
     * allocations directly would count the sales twice when a line uses two batches.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    public PageResult<ProductProfit> profitByProduct(LocalDate from, LocalDate to, int page) {
        Timestamp start = Timestamp.from(IndiaTime.startOf(from));
        Timestamp end = Timestamp.from(IndiaTime.startOf(to.plusDays(1)));
        return page("select p.id as product_id, p.sku, p.name, sum(l.quantity) as units, "
                        + "sum(l.quantity * l.unit_price) as sales, sum(c.cost) as cost "
                        + "from sales_order o join sales_order_line l on l.order_id = o.id "
                        + "join product p on p.id = l.product_id "
                        + "join lateral (select sum(a.quantity * b.unit_cost) as cost from stock_allocation a "
                        + "join stock_batch b on b.id = a.batch_id where a.order_line_id = l.id) c "
                        + "where o.delivered_at >= ? and o.delivered_at < ? group by p.id, p.sku, p.name",
                "sales desc, product_id", ProductProfit.class, page, start, end);
    }

    // ---------------------------------------------------------------- stock reports

    /** Costs are 0 for users who may not see them. */
    public List<ExpiryBucket> expiryBuckets() {
        LocalDate today = time.today();
        LocalDate past = LocalDate.of(1900, 1, 1);
        LocalDate future = LocalDate.of(9999, 12, 31);
        List<ExpiryBucket> buckets = new ArrayList<>();
        buckets.add(bucket("Expired", "EXPIRED", past, today));
        buckets.add(bucket("Within 7 days", "SOON", today, today.plusDays(7)));
        buckets.add(bucket("8 to 15 days", "SOON", today.plusDays(7), today.plusDays(15)));
        buckets.add(bucket("16 to 30 days", "SOON", today.plusDays(15), today.plusDays(30)));
        buckets.add(bucket("Later", "FRESH", today.plusDays(30), future));
        return buckets;
    }

    /** Stock with after < expiry date <= until. */
    private ExpiryBucket bucket(String name, String state, LocalDate after, LocalDate until) {
        boolean costs = currentUser.canSeeCosts();
        return jdbc.queryForObject("select count(*) as batches, coalesce(sum(on_hand), 0) as units, "
                        + "coalesce(sum(on_hand * unit_cost), 0) as cost from stock_batch "
                        + "where on_hand > 0 and expiry_date > ? and expiry_date <= ?",
                (rs, row) -> new ExpiryBucket(name, state, rs.getLong("batches"), rs.getLong("units"),
                        costs ? rs.getBigDecimal("cost") : BigDecimal.ZERO), after, until);
    }

    /** Products with stock but no delivered sale in the last 30 days. */
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'PURCHASING')")
    public PageResult<StockAlert> slowStock(int page) {
        return page("select p.id as product_id, p.sku, p.name, sum(b.on_hand) as units, p.reorder_level "
                        + "from product p join stock_batch b on b.product_id = p.id and b.on_hand > 0 "
                        + "where not exists (select 1 from sales_order_line l join sales_order o on o.id = l.order_id "
                        + "where l.product_id = p.id and o.delivered_at >= ?) "
                        + "group by p.id, p.sku, p.name, p.reorder_level",
                "units desc, product_id", StockAlert.class, page,
                Timestamp.from(IndiaTime.startOf(time.today().minusDays(SLOW_DAYS))));
    }

    /** Active products whose sellable units are at or below their reorder level. */
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'PURCHASING')")
    public PageResult<StockAlert> lowStock(int page) {
        return page(LOW_STOCK, "units, product_id", StockAlert.class, page, time.today().plusDays(minimumDays));
    }

    private static final String LOW_STOCK = "select p.id as product_id, p.sku, p.name, "
            + "coalesce(sum(b.on_hand - b.reserved), 0) as units, p.reorder_level "
            + "from product p left join stock_batch b on b.product_id = p.id and b.expiry_date > ? "
            + "where p.active group by p.id, p.sku, p.name, p.reorder_level having units <= p.reorder_level";

    // ---------------------------------------------------------------- dashboard

    public Dashboard dashboard() {
        LocalDate today = time.today();
        Timestamp chartStart = Timestamp.from(IndiaTime.startOf(today.minusDays(CHART_DAYS - 1)));

        Map<String, Long> orders = new HashMap<>();
        jdbc.query("select status, count(*) as total from sales_order where status in ('RESERVED','PACKED','SHIPPED') "
                + "group by status", rs -> {
                    orders.put(rs.getString("status"), rs.getLong("total"));
                });

        Map<LocalDate, BigDecimal> salesByDay = new HashMap<>();
        jdbc.query("select date(convert_tz(o.delivered_at, '+00:00', '+05:30')) as day, "
                + "sum(l.quantity * l.unit_price) as sales from sales_order o "
                + "join sales_order_line l on l.order_id = o.id where o.delivered_at >= ? group by day", rs -> {
                    salesByDay.put(rs.getObject("day", LocalDate.class), rs.getBigDecimal("sales"));
                }, chartStart);
        DateTimeFormatter dayName = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
        List<ChartPoint> dailySales = new ArrayList<>();
        for (int i = CHART_DAYS - 1; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            dailySales.add(new ChartPoint(dayName.format(day), salesByDay.getOrDefault(day, BigDecimal.ZERO)));
        }
        List<ChartPoint> channelSales = jdbc.query("select o.channel as label, sum(l.quantity * l.unit_price) as value "
                + "from sales_order o join sales_order_line l on l.order_id = o.id where o.delivered_at >= ? "
                + "group by o.channel order by value desc", new DataClassRowMapper<>(ChartPoint.class), chartStart);
        BigDecimal salesTotal = dailySales.stream().map(ChartPoint::value).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ExpiryBucket> shelf = expiryBuckets();
        boolean finance = currentUser.canSeeCosts();
        return new Dashboard(orders.getOrDefault("RESERVED", 0L), orders.getOrDefault("PACKED", 0L),
                orders.getOrDefault("SHIPPED", 0L),
                count("select count(*) from return_request where status in ('REQUESTED','RECEIVED')"),
                count("select count(*) from (" + LOW_STOCK + ") t", today.plusDays(minimumDays)),
                shelf.get(1).units(), shelf.get(0).units(), salesTotal,
                count("select count(*) from sales_order where delivered_at >= ?", chartStart),
                finance ? count("select count(*) from settlement_line where match_status <> 'MATCHED' "
                        + "and resolved_at is null") : null,
                finance ? count("select count(*) from sales_order o where o.delivered_at < ? and not exists "
                        + "(select 1 from settlement_line l join settlement_file s on s.id = l.file_id "
                        + "where l.external_order_no = o.external_order_no and s.channel = o.channel "
                        + "and l.line_type = 'SALE')",
                        Timestamp.from(time.now().minusSeconds(PAYOUT_DAYS * 86_400L))) : null,
                dailySales, channelSales, shelf);
    }

    // ---------------------------------------------------------------- helpers

    private long count(String sql, Object... values) {
        return jdbc.queryForObject(sql, Long.class, values);
    }

    /** Counts the rows of a report query and loads one page of them. */
    private <T> PageResult<T> page(String sql, String order, Class<T> type, int page, Object... values) {
        int size = PageResult.DEFAULT_SIZE;
        int safePage = Math.max(1, page);
        long total = count("select count(*) from (" + sql + ") t", values);
        List<T> items = jdbc.query(sql + " order by " + order + " limit " + size + " offset " + (safePage - 1) * size,
                new DataClassRowMapper<>(type), values);
        return new PageResult<>(items, safePage, size, total);
    }
}
