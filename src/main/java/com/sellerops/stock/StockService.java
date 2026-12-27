package com.sellerops.stock;

import com.sellerops.audit.AuditService;
import com.sellerops.catalog.Product;
import com.sellerops.common.BusinessException;
import com.sellerops.common.IndiaTime;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import com.sellerops.user.CurrentUser;
import com.sellerops.warehouse.Warehouse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** The only class that changes stock quantities. */
@Service
@Transactional
public class StockService {

    @PersistenceContext
    private EntityManager em;

    private final IndiaTime time;
    private final CurrentUser currentUser;
    private final AuditService audit;
    private final int minimumDays;

    public StockService(IndiaTime time, CurrentUser currentUser, AuditService audit,
                        @Value("${app.stock.minimum-days}") int minimumDays) {
        this.time = time;
        this.currentUser = currentUser;
        this.audit = audit;
        this.minimumDays = minimumDays;
    }

    // ---------------------------------------------------------------- changes made by other services

    /**
     * Locks the product and warehouse pairs, always in ascending product id. Because every
     * transaction uses the same order, two of them can't wait for each other in a circle.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock(Long warehouseId, Collection<Long> productIds) {
        for (Long productId : new TreeSet<>(productIds)) {
            em.createQuery("select s from StockLevel s where s.productId = :product and s.warehouseId = :warehouse",
                            StockLevel.class)
                    .setParameter("product", productId)
                    .setParameter("warehouse", warehouseId)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getSingleResult();
        }
    }

    /**
     * Reserves units from the batches that expire first. Call lock() before this method.
     * Fails without changing anything when there is not enough sellable stock.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public List<StockPick> reserve(Product product, Long warehouseId, int quantity) {
        // The query itself locks, so it reads the newest committed quantities.
        List<StockBatch> batches = em.createQuery("select b from StockBatch b where b.product.id = :product "
                        + "and b.warehouse.id = :warehouse and b.expiryDate > :sellableAfter "
                        + "order by b.expiryDate, b.id", StockBatch.class)
                .setParameter("product", product.getId())
                .setParameter("warehouse", warehouseId)
                .setParameter("sellableAfter", sellableAfter())
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        int available = batches.stream().mapToInt(StockBatch::available).sum();
        if (available < quantity) {
            throw new BusinessException("Not enough stock of " + product.getName() + " (" + product.getSku()
                    + "): " + quantity + " asked for, " + available + " available in this warehouse.");
        }

        List<StockPick> picks = new ArrayList<>();
        int remaining = quantity;
        for (StockBatch batch : batches) {
            int taken = Math.min(remaining, batch.available());
            if (taken > 0) {
                batch.reserve(taken);
                picks.add(new StockPick(batch, taken));
                remaining -= taken;
            }
        }
        return picks;
    }

    /** Gives reserved units back. Nothing moves physically, so there is no movement. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void release(Map<Long, Integer> quantityByBatch) {
        for (StockBatch batch : lockBatches(quantityByBatch.keySet())) {
            batch.release(quantityByBatch.get(batch.getId()));
        }
    }

    /** Reserved units leave the warehouse. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ship(Map<Long, Integer> quantityByBatch, Long orderId) {
        for (StockBatch batch : lockBatches(quantityByBatch.keySet())) {
            if (batch.isExpired(time.today())) {
                throw new BusinessException("Batch " + batch.getBatchNo() + " has expired, so this order can't ship. "
                        + "Cancel it and place it again under a new order number.");
            }
            int quantity = quantityByBatch.get(batch.getId());
            batch.ship(quantity);
            addMovement(batch, MovementType.SALE, -quantity, "SALES_ORDER", orderId, null);
        }
    }

    /** Adds received goods to a new batch, or to the same batch if it already exists. */
    @Transactional(propagation = Propagation.MANDATORY)
    public StockBatch receive(Product product, Warehouse warehouse, String batchNo, LocalDate expiryDate,
                              BigDecimal unitCost, int quantity, Long purchaseOrderId) {
        if (!expiryDate.isAfter(time.today())) {
            throw new BusinessException("Batch " + batchNo + " of " + product.getName() + " has already expired.");
        }
        StockBatch batch = em.createQuery("select b from StockBatch b where b.product = :product "
                        + "and b.warehouse = :warehouse and b.batchNo = :batchNo", StockBatch.class)
                .setParameter("product", product)
                .setParameter("warehouse", warehouse)
                .setParameter("batchNo", batchNo)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream().findFirst().orElse(null);
        if (batch == null) {
            batch = new StockBatch(product, warehouse, batchNo, expiryDate, unitCost);
            em.persist(batch);
        } else if (!batch.getExpiryDate().equals(expiryDate)) {
            throw new BusinessException("Batch " + batchNo + " of " + product.getName()
                    + " already exists with the expiry date " + batch.getExpiryDate() + ".");
        } else if (batch.getUnitCost().compareTo(unitCost) != 0) {
            throw new BusinessException("Batch " + batchNo + " of " + product.getName()
                    + " already exists with a different unit cost. Use another batch number.");
        }
        batch.changeOnHand(quantity);
        addMovement(batch, MovementType.RECEIPT, quantity, "PURCHASE_ORDER", purchaseOrderId, null);
        return batch;
    }

    /** Puts a returned unit back in its original batch. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void restock(Map<Long, Integer> quantityByBatch, Long returnId) {
        for (StockBatch batch : lockBatches(quantityByBatch.keySet())) {
            if (batch.isExpired(time.today())) {
                throw new BusinessException("Batch " + batch.getBatchNo()
                        + " has expired, so its units can't be restocked. Mark them as damaged.");
            }
            int quantity = quantityByBatch.get(batch.getId());
            batch.changeOnHand(quantity);
            addMovement(batch, MovementType.RETURN, quantity, "RETURN", returnId, null);
        }
    }

    /** A person corrects a count (plus or minus) or writes units off. */
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void adjust(AdjustForm form) {
        boolean writeOff = form.getType() == MovementType.WRITE_OFF;
        if (!writeOff && form.getType() != MovementType.ADJUSTMENT) {
            throw new BusinessException("Choose an adjustment or a write-off.");
        }
        if (form.getQuantity() == 0 || (writeOff && form.getQuantity() < 0)) {
            throw new BusinessException(writeOff ? "Enter how many units to write off, as a positive number."
                    : "Enter a quantity other than 0.");
        }
        Object[] ids = em.createQuery("select b.warehouse.id, b.product.id from StockBatch b where b.id = :id",
                        Object[].class)
                .setParameter("id", form.getBatchId())
                .getResultStream().findFirst().orElse(null);
        NotFoundException.require(ids, "Batch");
        lock((Long) ids[0], List.of((Long) ids[1]));
        StockBatch batch = lockBatches(List.of(form.getBatchId())).getFirst();

        int change = writeOff ? -form.getQuantity() : form.getQuantity();
        batch.changeOnHand(change);
        addMovement(batch, form.getType(), change, "MANUAL", null, form.getReason());
        audit.record(writeOff ? "STOCK_WRITTEN_OFF" : "STOCK_ADJUSTED", "StockBatch", batch.getId(),
                batch.getProduct().getSku() + " batch " + batch.getBatchNo() + ": " + change + ". " + form.getReason());
    }

    private List<StockBatch> lockBatches(Collection<Long> ids) {
        return em.createQuery("select b from StockBatch b where b.id in :ids order by b.expiryDate, b.id",
                        StockBatch.class)
                .setParameter("ids", ids)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
    }

    private void addMovement(StockBatch batch, MovementType type, int quantity, String referenceType,
                             Long referenceId, String reason) {
        em.persist(new StockMovement(batch, type, quantity, referenceType, referenceId, reason,
                currentUser.reference(), time.now()));
    }

    /** Sellable means: expires later than this day. */
    private LocalDate sellableAfter() {
        return time.today().plusDays(minimumDays);
    }

    // ---------------------------------------------------------------- stock_level rows

    @Transactional(propagation = Propagation.MANDATORY)
    public void createLevelsForProduct(Long productId) {
        em.createNativeQuery("insert into stock_level (product_id, warehouse_id) select :id, w.id from warehouse w")
                .setParameter("id", productId).executeUpdate();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void createLevelsForWarehouse(Long warehouseId) {
        em.createNativeQuery("insert into stock_level (product_id, warehouse_id) select p.id, :id from product p")
                .setParameter("id", warehouseId).executeUpdate();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteLevelsForProduct(Long productId) {
        em.createQuery("delete from StockLevel s where s.productId = :id")
                .setParameter("id", productId).executeUpdate();
    }

    // ---------------------------------------------------------------- reading

    /** Stock list. state is "expired", "soon" (within 30 days), "ending" (both) or "" for everything. */
    @Transactional(readOnly = true)
    public PageResult<BatchRow> search(String text, Long warehouseId, String state, int page) {
        LocalDate today = time.today();
        String where = " where b.onHand > 0 and (p.sku like :text or p.name like :text or b.batchNo like :text)"
                + " and (:warehouse is null or w.id = :warehouse) and b.expiryDate > :after and b.expiryDate <= :until";
        LocalDate after = "soon".equals(state) ? today : LocalDate.of(2000, 1, 1);
        LocalDate until = switch (state) {
            case "expired" -> today;
            case "soon", "ending" -> today.plusDays(30);
            default -> LocalDate.of(9999, 12, 31);
        };
        TypedQuery<StockBatch> list = em.createQuery("select b from StockBatch b join fetch b.product p "
                + "join fetch b.warehouse w" + where + " order by b.expiryDate, b.id", StockBatch.class);
        TypedQuery<Long> count = em.createQuery("select count(b) from StockBatch b join b.product p "
                + "join b.warehouse w" + where, Long.class);
        for (TypedQuery<?> query : List.of(list, count)) {
            query.setParameter("text", "%" + text + "%");
            query.setParameter("warehouse", warehouseId);
            query.setParameter("after", after);
            query.setParameter("until", until);
        }
        return PageResult.of(list, count, page).map(this::toRow);
    }

    @Transactional(readOnly = true)
    public List<BatchRow> batchesOf(Long productId) {
        return em.createQuery("select b from StockBatch b join fetch b.product join fetch b.warehouse w "
                        + "where b.product.id = :id and b.onHand > 0 order by w.code, b.expiryDate", StockBatch.class)
                .setParameter("id", productId)
                .getResultStream().map(this::toRow).toList();
    }

    @Transactional(readOnly = true)
    public BatchRow batch(Long id) {
        return toRow(NotFoundException.require(em.find(StockBatch.class, id), "Batch"));
    }

    @Transactional(readOnly = true)
    public PageResult<MovementRow> movements(MovementType type, String text, int page) {
        String from = " from StockMovement m join m.batch b join b.product p join b.warehouse w join m.actor u"
                + " where (:type is null or m.movementType = :type)"
                + " and (p.sku like :text or p.name like :text or b.batchNo like :text)";
        TypedQuery<MovementRow> list = em.createQuery("select new com.sellerops.stock.MovementRow(m.createdAt, p.sku, "
                + "p.name, w.code, b.batchNo, m.movementType, m.quantity, m.referenceType, m.referenceId, m.reason, "
                + "u.fullName)" + from + " order by m.createdAt desc, m.id desc", MovementRow.class);
        TypedQuery<Long> count = em.createQuery("select count(m)" + from, Long.class);
        for (TypedQuery<?> query : List.of(list, count)) {
            query.setParameter("type", type);
            query.setParameter("text", "%" + text + "%");
        }
        return PageResult.of(list, count, page);
    }

    /** Sellable units for each product, written as "warehouseId:units,warehouseId:units". */
    @Transactional(readOnly = true)
    public Map<Long, String> sellableByProduct() {
        Map<Long, String> result = new HashMap<>();
        em.createQuery("select b.product.id, b.warehouse.id, sum(b.onHand - b.reserved) from StockBatch b "
                        + "where b.expiryDate > :after group by b.product.id, b.warehouse.id", Object[].class)
                .setParameter("after", sellableAfter())
                .getResultList()
                .forEach(row -> result.merge((Long) row[0], row[1] + ":" + row[2], (a, b) -> a + "," + b));
        return result;
    }

    private BatchRow toRow(StockBatch batch) {
        return new BatchRow(batch.getId(), batch.getProduct().getId(), batch.getProduct().getSku(),
                batch.getProduct().getName(), batch.getWarehouse().getCode(), batch.getBatchNo(),
                batch.getExpiryDate(), ChronoUnit.DAYS.between(time.today(), batch.getExpiryDate()),
                batch.getOnHand(), batch.getReserved(), currentUser.canSeeCosts() ? batch.getUnitCost() : null);
    }
}
