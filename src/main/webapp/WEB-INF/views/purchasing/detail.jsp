<c:set var="status" value="${order.status().name()}"/>
<t:page title="${order.poNo()}" nav="/purchase-orders" backUrl="/purchase-orders" backLabel="Purchase orders">
  <jsp:attribute name="actions">
    <sec:authorize access="hasAnyRole('ADMIN','PURCHASING')">
      <c:if test="${order.cancellable()}"><t:action url="/purchase-orders/${order.id()}/cancel" label="Cancel order" style="danger" confirm="A cancelled purchase order can't be opened again."/></c:if>
      <c:if test="${status == 'DRAFT'}">
        <a class="button" href="<c:url value='/purchase-orders/${order.id()}/edit'/>"><t:icon name="edit"/>Edit draft</a>
        <t:action url="/purchase-orders/${order.id()}/approve" label="Approve" icon="check" style="primary"/>
      </c:if>
    </sec:authorize>
    <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')"><c:if test="${order.receivable()}"><a class="button primary" href="<c:url value='/purchase-orders/${order.id()}/receive'/>"><t:icon name="truck"/>Receive goods</a></c:if></sec:authorize>
  </jsp:attribute>
  <jsp:body>
    <div class="split">
      <div class="stack">
        <section class="card">
          <div class="card-head"><h2>Ordered products</h2></div>
          <div class="table-wrap"><table class="table cards">
            <thead><tr><th>Product</th><th class="right">Ordered</th><th class="right">Received</th><th class="right">Still to come</th><c:if test="${order.total() != null}"><th class="right">Unit cost</th><th class="right">Total</th></c:if></tr></thead>
            <tbody><c:forEach items="${order.lines()}" var="line"><tr>
              <td class="main-cell"><strong><c:out value="${line.name()}"/></strong><span class="sub"><c:out value="${line.sku()}"/></span></td>
              <td data-label="Ordered" class="right">${f:number(line.ordered())}</td>
              <td data-label="Received" class="right">${f:number(line.received())}</td>
              <td data-label="Still to come" class="right">${f:number(line.remaining())}</td>
              <c:if test="${order.total() != null}"><td data-label="Unit cost" class="right">${f:money(line.unitCost())}</td><td data-label="Total" class="right">${f:money(line.lineCost())}</td></c:if>
            </tr></c:forEach></tbody>
          </table></div>
        </section>
        <section class="card">
          <div class="card-head"><h2>Received batches</h2></div>
          <c:choose>
            <c:when test="${empty order.receipts()}"><t:empty title="Nothing received yet" icon="truck"/></c:when>
            <c:otherwise><div class="table-wrap"><table class="table cards">
              <thead><tr><th>Product</th><th>Batch</th><th>Expires</th><th>Received</th><th class="right">Units</th></tr></thead>
              <tbody><c:forEach items="${order.receipts()}" var="r"><tr>
                <td class="main-cell"><strong><c:out value="${r.name()}"/></strong></td>
                <td data-label="Batch"><span class="batch-no"><c:out value="${r.batchNo()}"/></span></td>
                <td data-label="Expires" class="nowrap">${f:date(r.expiryDate())}</td>
                <td data-label="Received"><div>${f:dateTime(r.receivedAt())}<span class="sub"><c:out value="${r.receivedBy()}"/></span></div></td>
                <td data-label="Units" class="right">${f:number(r.quantity())}</td>
              </tr></c:forEach></tbody>
            </table></div></c:otherwise>
          </c:choose>
        </section>
      </div>
      <section class="card"><div class="card-body"><dl class="facts">
        <div><dt>Status</dt><dd><t:badge value="${order.status()}"/></dd></div>
        <c:if test="${order.total() != null}"><div><dt>Order value</dt><dd class="total num">${f:money(order.total())}</dd></div></c:if>
        <div><dt>Supplier</dt><dd><c:out value="${order.supplier()}"/></dd></div>
        <div><dt>Deliver to</dt><dd><c:out value="${order.warehouse()}"/></dd></div>
        <div><dt>Created</dt><dd>${f:dateTime(order.createdAt())}<br><span class="soft">by <c:out value="${order.createdBy()}"/></span></dd></div>
      </dl></div></section>
    </div>
  </jsp:body>
</t:page>
