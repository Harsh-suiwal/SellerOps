package com.sellerops.returns;

import com.sellerops.audit.AuditService;
import com.sellerops.common.BusinessException;
import com.sellerops.common.IndiaTime;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import com.sellerops.order.OrderService;
import com.sellerops.order.OrderStatus;
import com.sellerops.order.SalesOrder;
import com.sellerops.order.StockAllocation;
import com.sellerops.stock.StockService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReturnService {

    @PersistenceContext
    private EntityManager em;

    private final OrderService orders;
    private final StockService stock;
    private final AuditService audit;
    private final IndiaTime time;

    public ReturnService(OrderService orders, StockService stock, AuditService audit, IndiaTime time) {
        this.orders = orders;
        this.stock = stock;
        this.audit = audit;
        this.time = time;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Long create(ReturnForm form) {
        // The order stays locked, so two returns can't claim the same units.
        SalesOrder order = NotFoundException.require(
                em.find(SalesOrder.class, form.getOrderId(), LockModeType.PESSIMISTIC_WRITE), "Order");
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BusinessException("Only a delivered order can have a return.");
        }
        Map<Long, StockAllocation> allocations = em.createQuery("select a from StockAllocation a "
                        + "join fetch a.batch join fetch a.orderLine l where l.salesOrder = :order", StockAllocation.class)
                .setParameter("order", order)
                .getResultStream().collect(Collectors.toMap(StockAllocation::getId, a -> a));
        Map<Long, Long> alreadyReturned = orders.returnedUnits(order.getId());

        Map<Long, Integer> wanted = new HashMap<>();
        for (ReturnForm.Line line : form.getLines()) {
            if (line.getQuantity() != null && line.getQuantity() > 0) {
                wanted.merge(line.getAllocationId(), line.getQuantity(), Integer::sum);
            }
        }
        if (wanted.isEmpty()) {
            throw new BusinessException("Enter how many units are returned on at least one line.");
        }

        ReturnRequest request = new ReturnRequest("NEW-" + UUID.randomUUID().toString().substring(0, 30), order,
                form.getReason(), time.now());
        wanted.forEach((allocationId, quantity) -> {
            StockAllocation allocation = NotFoundException.require(allocations.get(allocationId), "Order line");
            long left = allocation.getQuantity() - alreadyReturned.getOrDefault(allocationId, 0L);
            if (quantity > left) {
                throw new BusinessException("Batch " + allocation.getBatch().getBatchNo() + ": " + quantity
                        + " entered, but only " + left + " can still be returned.");
            }
            request.addLine(allocation, quantity);
        });
        em.persist(request);
        request.assignNumber();
        audit.record("RETURN_REQUESTED", "ReturnRequest", request.getId(), "Order " + order.getExternalOrderNo());
        return request.getId();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void receive(Long id) {
        ReturnRequest request = lock(id);
        request.receive();
        audit.record("RETURN_RECEIVED", "ReturnRequest", id, request.getReturnNo());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void reject(Long id) {
        ReturnRequest request = lock(id);
        request.reject();
        audit.record("RETURN_REJECTED", "ReturnRequest", id, request.getReturnNo());
    }

    /** RESTOCK puts units back in their batch. DAMAGED changes no stock, because the units already left it. */
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public void complete(Long id, InspectForm form) {
        ReturnRequest request = lock(id);
        request.complete(time.now());
        Map<Long, Disposition> results = form.getLines().stream()
                .collect(Collectors.toMap(InspectForm.Line::getLineId, InspectForm.Line::getDisposition, (a, b) -> b));

        List<Object[]> rows = em.createQuery("select l, o.product.id, a.batch.id from ReturnLine l "
                        + "join l.allocation a join a.orderLine o where l.returnRequest = :request", Object[].class)
                .setParameter("request", request).getResultList();
        Map<Long, Integer> restocked = new HashMap<>();
        List<Long> productIds = new ArrayList<>();
        for (Object[] row : rows) {
            ReturnLine line = (ReturnLine) row[0];
            Disposition result = results.get(line.getId());
            if (result == null) {
                throw new BusinessException("Choose a result for every returned line.");
            }
            line.inspect(result);
            if (result == Disposition.RESTOCK) {
                productIds.add((Long) row[1]);
                restocked.merge((Long) row[2], line.getQuantity(), Integer::sum);
            }
        }
        if (!restocked.isEmpty()) {
            stock.lock(request.getSalesOrder().getWarehouse().getId(), productIds);
            stock.restock(restocked, id);
        }
        audit.record("RETURN_COMPLETED", "ReturnRequest", id, request.getReturnNo());
    }

    /** Locks the sales order and then the return, so its status is up to date. */
    private ReturnRequest lock(Long id) {
        Long orderId = em.createQuery("select r.salesOrder.id from ReturnRequest r where r.id = :id", Long.class)
                .setParameter("id", id).getResultStream().findFirst().orElse(null);
        NotFoundException.require(orderId, "Return");
        em.find(SalesOrder.class, orderId, LockModeType.PESSIMISTIC_WRITE);
        return em.find(ReturnRequest.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    // ---------------------------------------------------------------- reading

    @Transactional(readOnly = true)
    public PageResult<ReturnRow> search(String text, ReturnStatus status, int page) {
        String from = " from ReturnRequest r join r.salesOrder o where (:status is null or r.status = :status)"
                + " and (r.returnNo like :text or o.externalOrderNo like :text)";
        return PageResult.of(
                em.createQuery("select new com.sellerops.returns.ReturnRow(r.id, r.returnNo, o.id, o.channel, "
                                + "o.externalOrderNo, r.status, r.reason, r.createdAt, "
                                + "(select sum(l.refundAmount) from ReturnLine l where l.returnRequest = r))"
                                + from + " order by r.id desc", ReturnRow.class)
                        .setParameter("status", status).setParameter("text", "%" + text + "%"),
                em.createQuery("select count(r)" + from, Long.class)
                        .setParameter("status", status).setParameter("text", "%" + text + "%"),
                page);
    }

    @Transactional(readOnly = true)
    public ReturnView view(Long id) {
        ReturnRequest request = NotFoundException.require(em.find(ReturnRequest.class, id), "Return");
        SalesOrder order = request.getSalesOrder();
        List<ReturnView.Line> lines = em.createQuery("select l from ReturnLine l join fetch l.allocation a "
                        + "join fetch a.batch join fetch a.orderLine o join fetch o.product "
                        + "where l.returnRequest = :request order by l.id", ReturnLine.class)
                .setParameter("request", request)
                .getResultStream()
                .map(line -> new ReturnView.Line(line.getId(),
                        line.getAllocation().getOrderLine().getProduct().getSku(),
                        line.getAllocation().getOrderLine().getProduct().getName(),
                        line.getAllocation().getBatch().getBatchNo(),
                        line.getAllocation().getBatch().getExpiryDate(),
                        line.getAllocation().getBatch().isExpired(time.today()),
                        line.getQuantity(), line.getDisposition(), line.getRefundAmount()))
                .toList();
        BigDecimal refund = lines.stream().map(ReturnView.Line::refund).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReturnView(id, request.getReturnNo(), order.getId(), order.getChannel(),
                order.getExternalOrderNo(), request.getStatus(), request.getReason(), request.getCreatedAt(),
                request.getCompletedAt(), refund, lines);
    }
}
