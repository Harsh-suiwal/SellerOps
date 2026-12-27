package com.sellerops.purchasing;

import com.sellerops.audit.AuditService;
import com.sellerops.catalog.Product;
import com.sellerops.common.BusinessException;
import com.sellerops.common.IndiaTime;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import com.sellerops.stock.StockBatch;
import com.sellerops.stock.StockService;
import com.sellerops.user.CurrentUser;
import com.sellerops.user.Role;
import com.sellerops.warehouse.Warehouse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING', 'WAREHOUSE')")
public class PurchaseService {

    @PersistenceContext
    private EntityManager em;

    private final StockService stock;
    private final AuditService audit;
    private final CurrentUser currentUser;
    private final IndiaTime time;

    public PurchaseService(StockService stock, AuditService audit, CurrentUser currentUser, IndiaTime time) {
        this.stock = stock;
        this.audit = audit;
        this.currentUser = currentUser;
        this.time = time;
    }

    // ---------------------------------------------------------------- reading

    @Transactional(readOnly = true)
    public PageResult<PurchaseRow> search(String text, PurchaseStatus status, int page) {
        String from = " from PurchaseOrder o join o.supplier s join o.warehouse w"
                + " where (:status is null or o.status = :status) and (o.poNo like :text or s.name like :text)";
        return PageResult.of(
                em.createQuery("select new com.sellerops.purchasing.PurchaseRow(o.id, o.poNo, s.name, w.code, "
                                + "o.status, o.createdAt, "
                                + "(select coalesce(sum(l.orderedQty), 0) from PurchaseOrderLine l where l.purchaseOrder = o), "
                                + "(select coalesce(sum(l.receivedQty), 0) from PurchaseOrderLine l where l.purchaseOrder = o))"
                                + from + " order by o.id desc", PurchaseRow.class)
                        .setParameter("status", status).setParameter("text", "%" + text + "%"),
                em.createQuery("select count(o)" + from, Long.class)
                        .setParameter("status", status).setParameter("text", "%" + text + "%"),
                page);
    }

    @Transactional(readOnly = true)
    public PurchaseView view(Long id) {
        PurchaseOrder order = NotFoundException.require(em.find(PurchaseOrder.class, id), "Purchase order");
        // Buyers type these prices, so they can see them here. Warehouse users can't.
        boolean showCosts = currentUser.get().getRole() != Role.WAREHOUSE;

        List<PurchaseView.Line> lines = linesOf(id).stream()
                .map(line -> new PurchaseView.Line(line.getId(), line.getProduct().getSku(),
                        line.getProduct().getName(), line.getOrderedQty(), line.getReceivedQty(),
                        line.getRemainingQty(), showCosts ? line.getUnitCost() : null,
                        showCosts ? line.getUnitCost().multiply(BigDecimal.valueOf(line.getOrderedQty())) : null))
                .toList();
        BigDecimal total = showCosts
                ? lines.stream().map(PurchaseView.Line::lineCost).reduce(BigDecimal.ZERO, BigDecimal::add) : null;

        List<PurchaseView.Receipt> receipts = em.createQuery(
                        "select new com.sellerops.purchasing.PurchaseView$Receipt(r.receivedAt, u.fullName, p.sku, "
                                + "p.name, b.batchNo, b.expiryDate, l.quantity) from GoodsReceiptLine l "
                                + "join l.goodsReceipt r join r.receivedBy u join l.batch b join b.product p "
                                + "where r.purchaseOrder.id = :id order by r.id desc, l.id",
                        PurchaseView.Receipt.class)
                .setParameter("id", id).getResultList();

        return new PurchaseView(order.getId(), order.getPoNo(), order.getSupplier().getName(),
                order.getWarehouse().getCode() + " · " + order.getWarehouse().getName(), order.getStatus(),
                order.getCreatedBy().getFullName(), order.getCreatedAt(), order.isCancellable(), order.isReceivable(),
                total, lines, receipts);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    public PurchaseForm form(Long id) {
        PurchaseOrder order = NotFoundException.require(em.find(PurchaseOrder.class, id), "Purchase order");
        order.requireDraft();
        PurchaseForm form = new PurchaseForm();
        form.setId(order.getId());
        form.setVersion(order.getVersion());
        form.setSupplierId(order.getSupplier().getId());
        form.setWarehouseId(order.getWarehouse().getId());
        for (PurchaseOrderLine line : linesOf(id)) {
            PurchaseForm.Line formLine = new PurchaseForm.Line();
            formLine.setProductId(line.getProduct().getId());
            formLine.setQuantity(line.getOrderedQty());
            formLine.setUnitCost(line.getUnitCost());
            form.getLines().add(formLine);
        }
        return form;
    }

    private List<PurchaseOrderLine> linesOf(Long orderId) {
        return em.createQuery("select l from PurchaseOrderLine l join fetch l.product "
                        + "where l.purchaseOrder.id = :id order by l.id", PurchaseOrderLine.class)
                .setParameter("id", orderId).getResultList();
    }

    // ---------------------------------------------------------------- creating and editing

    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    public Long create(PurchaseForm form) {
        PurchaseOrder order = new PurchaseOrder("NEW-" + UUID.randomUUID(), supplier(form), warehouse(form),
                currentUser.reference(), time.now());
        applyLines(order, form);
        em.persist(order);
        order.assignNumber();
        return order.getId();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    public void update(Long id, PurchaseForm form) {
        PurchaseOrder order = lock(id);
        order.requireDraft();
        if (form.getVersion() == null || form.getVersion() != order.getVersion()) {
            throw new BusinessException("Someone else changed this order. Open it again and repeat your change.");
        }
        order.changeHeader(supplier(form), warehouse(form));
        applyLines(order, form);
        em.lock(order, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
    }

    private Supplier supplier(PurchaseForm form) {
        return NotFoundException.require(em.find(Supplier.class, form.getSupplierId()), "Supplier");
    }

    private Warehouse warehouse(PurchaseForm form) {
        return NotFoundException.require(em.find(Warehouse.class, form.getWarehouseId()), "Warehouse");
    }

    /** Keeps lines whose product is still on the form, removes the others and adds new ones. */
    private void applyLines(PurchaseOrder order, PurchaseForm form) {
        Set<Long> productIds = new HashSet<>();
        for (PurchaseForm.Line line : form.getLines()) {
            if (!productIds.add(line.getProductId())) {
                throw new BusinessException("The same product is on the form twice. Use one row for each product.");
            }
        }
        order.getLines().removeIf(line -> !productIds.contains(line.getProduct().getId()));
        Map<Long, PurchaseOrderLine> existing = order.getLines().stream()
                .collect(Collectors.toMap(line -> line.getProduct().getId(), Function.identity()));
        for (PurchaseForm.Line line : form.getLines()) {
            PurchaseOrderLine current = existing.get(line.getProductId());
            if (current != null) {
                current.change(line.getQuantity(), line.getUnitCost());
            } else {
                Product product = NotFoundException.require(em.find(Product.class, line.getProductId()), "Product");
                order.getLines().add(new PurchaseOrderLine(order, product, line.getQuantity(), line.getUnitCost()));
            }
        }
    }

    // ---------------------------------------------------------------- status changes

    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    public void approve(Long id) {
        PurchaseOrder order = lock(id);
        order.approve();
        audit.record("PO_APPROVED", "PurchaseOrder", id, order.getPoNo());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    public void cancel(Long id) {
        PurchaseOrder order = lock(id);
        order.cancel();
        audit.record("PO_CANCELLED", "PurchaseOrder", id, order.getPoNo());
    }

    /** Batches, movements, the receipt and the order status are saved together or not at all. */
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void receive(Long id, ReceiveForm form) {
        PurchaseOrder order = lock(id);
        order.requireReceivable();
        Map<Long, PurchaseOrderLine> lines = linesOf(id).stream()
                .collect(Collectors.toMap(PurchaseOrderLine::getId, Function.identity()));
        for (ReceiveForm.Line row : form.getLines()) {
            NotFoundException.require(lines.get(row.getLineId()), "Purchase order line");
        }
        stock.lock(order.getWarehouse().getId(), form.getLines().stream()
                .map(row -> lines.get(row.getLineId()).getProduct().getId()).toList());

        GoodsReceipt receipt = new GoodsReceipt(order, currentUser.reference(), time.now());
        for (ReceiveForm.Line row : form.getLines()) {
            PurchaseOrderLine line = lines.get(row.getLineId());
            line.receive(row.getQuantity());
            StockBatch batch = stock.receive(line.getProduct(), order.getWarehouse(), row.getBatchNo().toUpperCase(),
                    row.getExpiryDate(), line.getUnitCost(), row.getQuantity(), id);
            receipt.addLine(line, batch, row.getQuantity());
        }
        em.persist(receipt);
        order.updateReceivedStatus();
    }

    /** Locks the order row, so a double click finds the new status and is refused. */
    private PurchaseOrder lock(Long id) {
        return NotFoundException.require(
                em.find(PurchaseOrder.class, id, LockModeType.PESSIMISTIC_WRITE), "Purchase order");
    }
}
