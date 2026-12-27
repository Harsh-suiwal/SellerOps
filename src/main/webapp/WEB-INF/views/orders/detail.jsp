<c:set var="status" value="${order.status().name()}"/>
<c:set var="step" value="${status == 'DELIVERED' ? 4 : status == 'SHIPPED' ? 3 : status == 'PACKED' ? 2 : 1}"/>
<t:page title="Order ${order.externalOrderNo()}" nav="/orders" backUrl="/orders" backLabel="Orders">
  <jsp:attribute name="actions">
    <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')">
      <c:if test="${order.cancellable()}"><t:action url="/orders/${order.id()}/cancel" label="Cancel order" style="danger" confirm="The reserved units become available for other orders. A cancelled order can't be opened again."/></c:if>
      <c:if test="${status == 'RESERVED'}"><t:action url="/orders/${order.id()}/pack" label="Mark as packed" icon="box" style="primary"/></c:if>
      <c:if test="${status == 'PACKED'}"><t:action url="/orders/${order.id()}/ship" label="Ship order" icon="truck" style="primary"/></c:if>
      <c:if test="${status == 'SHIPPED'}"><t:action url="/orders/${order.id()}/deliver" label="Mark as delivered" icon="check" style="primary"/></c:if>
      <c:if test="${order.hasReturnableUnits()}"><a class="button" href="<c:url value='/returns/new?orderId=${order.id()}'/>"><t:icon name="undo"/>Create return</a></c:if>
    </sec:authorize>
  </jsp:attribute>
  <jsp:body>
    <section class="card"><div class="card-body">
      <c:choose>
        <c:when test="${status == 'CANCELLED'}"><p class="message"><t:icon name="info"/>This order was cancelled and its reserved units were given back.</p></c:when>
        <c:otherwise>
          <ol class="steps" aria-label="Progress">
            <li class="done"><span class="step-dot"><t:icon name="check"/></span>Reserved<time>${f:dateTime(order.placedAt())}</time></li>
            <li class="${step >= 2 ? 'done' : ''}"><span class="step-dot"><t:icon name="${step >= 2 ? 'check' : 'box'}"/></span>Packed<span class="waiting">${step >= 2 ? 'Done' : 'Waiting'}</span></li>
            <li class="${step >= 3 ? 'done' : ''}"><span class="step-dot"><t:icon name="${step >= 3 ? 'check' : 'truck'}"/></span>Shipped<span class="waiting">${step >= 3 ? f:dateTime(order.shippedAt()) : 'Waiting'}</span></li>
            <li class="${step >= 4 ? 'done' : ''}"><span class="step-dot"><t:icon name="${step >= 4 ? 'check' : 'store'}"/></span>Delivered<span class="waiting">${step >= 4 ? f:dateTime(order.deliveredAt()) : 'Waiting'}</span></li>
          </ol>
        </c:otherwise>
      </c:choose>
    </div></section>
    <div class="split">
      <section class="card">
        <div class="card-head"><h2>Products and batches</h2></div>
        <div class="table-wrap"><table class="table cards">
          <thead><tr><th>Product</th><th>Batches used</th><th class="right">Quantity</th><th class="right">Price</th><th class="right">Total</th></tr></thead>
          <tbody>
            <c:forEach items="${order.lines()}" var="line">
              <tr>
                <td class="main-cell"><strong><c:out value="${line.name()}"/></strong><span class="sub"><c:out value="${line.sku()}"/></span></td>
                <td data-label="Batches"><ul class="batch-list"><c:forEach items="${line.allocations()}" var="a"><li><span><strong>${a.quantity()}</strong> from <span class="batch-no"><c:out value="${a.batchNo()}"/></span></span><span class="soft">expires ${f:date(a.expiryDate())}</span></li></c:forEach></ul></td>
                <td data-label="Quantity" class="right">${line.quantity()}</td>
                <td data-label="Price" class="right">${f:money(line.unitPrice())}</td>
                <td data-label="Total" class="right">${f:money(line.lineTotal())}</td>
              </tr>
            </c:forEach>
          </tbody>
        </table></div>
      </section>
      <div class="stack">
        <section class="card"><div class="card-body"><dl class="facts">
          <div><dt>Status</dt><dd><t:badge value="${order.status()}"/></dd></div>
          <div><dt>Order total</dt><dd class="total num">${f:money(order.total())}</dd></div>
          <div><dt>Channel</dt><dd>${f:label(order.channel())}</dd></div>
          <div><dt>Warehouse</dt><dd><c:out value="${order.warehouse()}"/></dd></div>
        </dl></div></section>
        <c:if test="${not empty order.returns()}">
          <section class="card"><div class="card-head"><h2>Returns</h2></div><div class="card-body"><ul class="batch-list">
            <c:forEach items="${order.returns()}" var="r"><li>
              <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE','FINANCE')" var="canOpen"/>
              <c:choose><c:when test="${canOpen}"><a href="<c:url value='/returns/${r.id()}'/>">${r.returnNo()}</a></c:when><c:otherwise>${r.returnNo()}</c:otherwise></c:choose>
              <t:badge value="${r.status()}"/></li></c:forEach>
          </ul></div></section>
        </c:if>
      </div>
    </div>
  </jsp:body>
</t:page>
