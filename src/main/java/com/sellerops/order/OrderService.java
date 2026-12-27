package com.sellerops.order;

import com.sellerops.catalog.Product;
import com.sellerops.common.BusinessException;
import com.sellerops.common.IndiaTime;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import com.sellerops.stock.StockPick;
import com.sellerops.stock.StockService;
import com.sellerops.warehouse.Warehouse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

    @PersistenceContext
    private EntityManager em;

    private final StockService stock;
    private final IndiaTime time;

    public OrderService(StockService stock, IndiaTime time) {
        this.stock = stock;
        this.time = time;
    }

    // ---------------------------------------------------------------- placing an order

    /** Reserves every product of the order, or fails and saves nothing. */
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Long place(OrderForm form) {
        String orderNo = form.getExternalOrderNo().toUpperCase();
        findId(form.getChannel(), orderNo).ifPresent(id -> {
            throw new DuplicateOrderException(id);
        });
        Warehouse warehouse = NotFoundException.require(em.find(Warehouse.class, form.getWarehouseId()), "Warehouse");
        if (!warehouse.isActive()) {
            throw new BusinessException("This warehouse is not active.");
        }

        // TreeMap: one entry per product, in ascending product id.
        Map<Long, Integer> quantityByProduct = new TreeMap<>();
        form.getLines().forEach(line -> quantityByProduct.merge(line.getProductId(), line.getQuantity(), Integer::sum));

        SalesOrder order = new SalesOrder(form.getChannel(), orderNo, warehouse, time.now());
        em.persist(order);
        stock.lock(warehouse.getId(), quantityByProduct.keySet());
        quantityByProduct.forEach((productId, quantity) -> {
            Product product = NotFoundException.require(em.find(Product.class, productId), "Product");
            if (!product.isActive()) {
                throw new BusinessException(product.getName() + " is not active, so it can't be sold.");
            }
            List<StockPick> picks = stock.reserve(product, warehouse.getId(), quantity);
            SalesOrderLine line = new SalesOrderLine(order, product, quantity, picks);
            order.addLine(line);
            em.persist(line);
        });
        return order.getId();
    }

    @Transactional(readOnly = true)
    public Optional<Long> findId(Channel channel, String externalOrderNo) {
        return em.createQuery("select o.id from SalesOrder o where o.channel = :channel "
                        + "and o.externalOrderNo = :no", Long.class)
                .setParameter("channel", channel)
                .setParameter("no", externalOrderNo.toUpperCase())
                .getResultStream().findFirst();
    }

    // ---------------------------------------------------------------- status changes

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void pack(Long id) {
        lock(id).pack();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void ship(Long id) {
        SalesOrder order = lock(id);
        order.ship(time.now());
        Map<Long, Integer> quantities = lockStockOf(order);
        stock.ship(quantities, id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void deliver(Long id) {
        lock(id).deliver(time.now());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void cancel(Long id) {
        SalesOrder order = lock(id);
        order.cancel();
        stock.release(lockStockOf(order));
    }

    /** Locks the order row first, so a double click finds the new status and is refused. */
    private SalesOrder lock(Long id) {
        return NotFoundException.require(em.find(SalesOrder.class, id, LockModeType.PESSIMISTIC_WRITE), "Order");
    }

    /** Locks the products of the order and returns the units it holds in each batch. */
    private Map<Long, Integer> lockStockOf(SalesOrder order) {
        List<Object[]> rows = em.createQuery("select l.product.id, a.batch.id, a.quantity from StockAllocation a "
                        + "join a.orderLine l where l.salesOrder = :order", Object[].class)
                .setParameter("order", order).getResultList();
        stock.lock(order.getWarehouse().getId(), rows.stream().map(row -> (Long) row[0]).toList());
        Map<Long, Integer> quantities = new HashMap<>();
        rows.forEach(row -> quantities.merge((Long) row[1], (Integer) row[2], Integer::sum));
        return quantities;
    }

    // ---------------------------------------------------------------- reading

    @Transactional(readOnly = true)
    public PageResult<OrderRow> search(String text, Channel channel, OrderStatus status, LocalDate from, LocalDate to,
                                       int page) {
        String where = " from SalesOrder o join o.warehouse w where o.externalOrderNo like :text"
                + " and (:channel is null or o.channel = :channel) and (:status is null or o.status = :status)"
                + " and o.placedAt >= :from and o.placedAt < :until";
        TypedQuery<OrderRow> list = em.createQuery("select new com.sellerops.order.OrderRow(o.id, o.channel, "
                + "o.externalOrderNo, w.code, o.status, o.placedAt, "
                + "(select sum(l.quantity) from SalesOrderLine l where l.salesOrder = o), "
                + "(select sum(l.quantity * l.unitPrice) from SalesOrderLine l where l.salesOrder = o))"
                + where + " order by o.placedAt desc, o.id desc", OrderRow.class);
        TypedQuery<Long> count = em.createQuery("select count(o)" + where, Long.class);
        Instant start = from == null ? Instant.EPOCH : IndiaTime.startOf(from);
        Instant end = to == null ? Instant.parse("9000-01-01T00:00:00Z") : IndiaTime.startOf(to.plusDays(1));
        for (TypedQuery<?> query : List.of(list, count)) {
            query.setParameter("text", "%" + text + "%");
            query.setParameter("channel", channel);
            query.setParameter("status", status);
            query.setParameter("from", start);
            query.setParameter("until", end);
        }
        return PageResult.of(list, count, page);
    }

    @Transactional(readOnly = true)
    public OrderView view(Long id) {
        SalesOrder order = NotFoundException.require(em.find(SalesOrder.class, id), "Order");
        Map<Long, Long> returnedUnits = returnedUnits(id);

        // One query loads the lines, products, allocations and batches together.
        List<StockAllocation> allocations = em.createQuery("select a from StockAllocation a "
                        + "join fetch a.batch join fetch a.orderLine l join fetch l.product "
                        + "where l.salesOrder = :order order by l.id, a.id", StockAllocation.class)
                .setParameter("order", order).getResultList();
        Map<SalesOrderLine, List<OrderView.Allocation>> byLine = new LinkedHashMap<>();
        for (StockAllocation allocation : allocations) {
            int returned = returnedUnits.getOrDefault(allocation.getId(), 0L).intValue();
            byLine.computeIfAbsent(allocation.getOrderLine(), line -> new ArrayList<>())
                    .add(new OrderView.Allocation(allocation.getId(), allocation.getBatch().getBatchNo(),
                            allocation.getBatch().getExpiryDate(), allocation.getQuantity(),
                            allocation.getQuantity() - returned));
        }
        List<OrderView.Line> lines = byLine.entrySet().stream()
                .map(entry -> toLine(entry.getKey(), entry.getValue())).toList();
        BigDecimal total = lines.stream().map(OrderView.Line::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<OrderView.Return> returns = em.createQuery("select new com.sellerops.order.OrderView$Return(r.id, "
                        + "r.returnNo, r.status, r.createdAt) from ReturnRequest r where r.salesOrder = :order "
                        + "order by r.id", OrderView.Return.class)
                .setParameter("order", order).getResultList();

        return new OrderView(order.getId(), order.getChannel(), order.getExternalOrderNo(),
                order.getWarehouse().getCode() + " · " + order.getWarehouse().getName(), order.getStatus(),
                order.getPlacedAt(), order.getShippedAt(), order.getDeliveredAt(), order.isCancellable(), total,
                lines, returns);
    }

    private static OrderView.Line toLine(SalesOrderLine line, List<OrderView.Allocation> allocations) {
        return new OrderView.Line(line.getProduct().getSku(), line.getProduct().getName(), line.getQuantity(),
                line.getUnitPrice(), line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity())), allocations);
    }

    /** Units of each allocation that are already in a return. Rejected returns don't count. */
    @Transactional(readOnly = true)
    public Map<Long, Long> returnedUnits(Long orderId) {
        Map<Long, Long> result = new HashMap<>();
        em.createQuery("select l.allocation.id, sum(l.quantity) from ReturnLine l join l.returnRequest r "
                        + "where r.salesOrder.id = :id and r.status <> com.sellerops.returns.ReturnStatus.REJECTED "
                        + "group by l.allocation.id", Object[].class)
                .setParameter("id", orderId)
                .getResultList()
                .forEach(row -> result.put((Long) row[0], (Long) row[1]));
        return result;
    }
}
