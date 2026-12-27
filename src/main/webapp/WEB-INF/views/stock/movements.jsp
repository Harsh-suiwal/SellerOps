<t:page title="Stock movements" nav="/stock/movements" text="Every unit that entered or left a warehouse. Reserving an order is not a movement.">
  <form class="filters" method="get" action="<c:url value='/stock/movements'/>">
    <div class="field grow"><label for="q">Product, SKU or batch</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
    <div class="field"><label for="type">Type</label><select class="input" id="type" name="type"><option value="">All</option><c:forEach items="${types}" var="m"><option value="${m}"<c:if test="${m == type}"> selected</c:if>>${f:label(m)}</option></c:forEach></select></div>
    <button class="button"><t:icon name="search"/>Search</button>
  </form>
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No movements found" icon="swap"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Product</th><th>Type</th><th class="right">Units</th><th>Batch</th><th>When</th><th>Reference</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="m"><tr>
          <td class="main-cell"><strong><c:out value="${m.productName()}"/></strong><span class="sub"><c:out value="${m.sku()}"/></span></td>
          <td data-label="Type"><t:badge value="${m.type()}"/></td>
          <td data-label="Units" class="right"><span class="${m.quantity() > 0 ? 'plus' : 'minus'}">${m.quantity() > 0 ? '+' : ''}${f:number(m.quantity())}</span></td>
          <td data-label="Batch"><div><span class="batch-no"><c:out value="${m.batchNo()}"/></span><span class="sub"><c:out value="${m.warehouse()}"/></span></div></td>
          <td data-label="When"><div class="nowrap">${f:dateTime(m.createdAt())}<span class="sub"><c:out value="${m.actor()}"/></span></div></td>
          <td data-label="Reference"><div><c:choose>
            <c:when test="${m.referenceType() == 'SALES_ORDER'}"><a href="<c:url value='/orders/${m.referenceId()}'/>">Order ${m.referenceId()}</a></c:when>
            <c:when test="${m.referenceType() == 'PURCHASE_ORDER'}">PO-${m.referenceId()}</c:when>
            <c:when test="${m.referenceType() == 'RETURN'}">RET-${m.referenceId()}</c:when>
            <c:otherwise>${f:label(m.referenceType())}</c:otherwise>
          </c:choose><c:if test="${not empty m.reason()}"><span class="sub"><c:out value="${m.reason()}"/></span></c:if></div></td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
