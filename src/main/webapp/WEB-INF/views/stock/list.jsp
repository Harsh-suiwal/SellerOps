<sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')" var="canAdjust"/>
<sec:authorize access="hasAnyRole('ADMIN','FINANCE')" var="canSeeCosts"/>
<t:page title="Batches" nav="/stock" text="Everything on hand, with the earliest expiry first.">
  <nav class="tabs" aria-label="Expiry">
    <c:forEach items="all,soon,expired" var="s">
      <c:set var="value" value="${s == 'all' ? '' : s}"/>
      <c:url var="tab" value="/stock"><c:param name="state" value="${value}"/><c:param name="q" value="${q}"/><c:param name="warehouseId" value="${warehouseId}"/></c:url>
      <a href="<c:out value='${tab}'/>"<c:if test="${value == state}"> aria-current="page"</c:if>>${s == 'all' ? 'All batches' : s == 'soon' ? 'Expiring in 30 days' : 'Expired'}</a>
    </c:forEach>
  </nav>
  <form class="filters" method="get" action="<c:url value='/stock'/>">
    <input type="hidden" name="state" value="<c:out value='${state}'/>">
    <div class="field grow"><label for="q">Product, SKU or batch</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
    <div class="field"><label for="warehouseId">Warehouse</label><select class="input" id="warehouseId" name="warehouseId"><option value="">All</option><c:forEach items="${warehouses}" var="w"><option value="${w.id}"<c:if test="${w.id == warehouseId}"> selected</c:if>><c:out value="${w.code}"/></option></c:forEach></select></div>
    <button class="button"><t:icon name="search"/>Search</button>
  </form>
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No batches found" icon="layers"/></c:when>
      <c:otherwise><%@ include file="table.jspf" %></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
