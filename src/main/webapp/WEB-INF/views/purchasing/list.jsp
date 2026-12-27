<t:page title="Purchase orders" nav="/purchase-orders" text="Order goods from suppliers and receive them in batches.">
  <jsp:attribute name="actions"><sec:authorize access="hasAnyRole('ADMIN','PURCHASING')"><a class="button primary" href="<c:url value='/purchase-orders/new'/>"><t:icon name="plus"/>New purchase order</a></sec:authorize></jsp:attribute>
  <jsp:body>
    <form class="filters" method="get" action="<c:url value='/purchase-orders'/>">
      <div class="field grow"><label for="q">Number or supplier</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
      <div class="field"><label for="status">Status</label><select class="input" id="status" name="status"><option value="">All</option><c:forEach items="${statuses}" var="s"><option value="${s}"<c:if test="${s == status}"> selected</c:if>>${f:label(s)}</option></c:forEach></select></div>
      <button class="button"><t:icon name="search"/>Search</button>
    </form>
    <section class="card">
      <c:choose>
        <c:when test="${empty page.items()}"><t:empty title="No purchase orders found" icon="truck"/></c:when>
        <c:otherwise><div class="table-wrap"><table class="table cards">
          <thead><tr><th>Number</th><th>Status</th><th>Warehouse</th><th>Created</th><th class="right">Received</th></tr></thead>
          <tbody><c:forEach items="${page.items()}" var="o"><tr>
            <td class="main-cell"><a href="<c:url value='/purchase-orders/${o.id()}'/>">${o.poNo()}</a><span class="sub"><c:out value="${o.supplier()}"/></span></td>
            <td data-label="Status"><t:badge value="${o.status()}"/></td>
            <td data-label="Warehouse"><c:out value="${o.warehouse()}"/></td>
            <td data-label="Created" class="nowrap">${f:dateTime(o.createdAt())}</td>
            <td data-label="Received" class="right">${f:number(o.receivedUnits())} of ${f:number(o.orderedUnits())} units</td>
          </tr></c:forEach></tbody>
        </table></div></c:otherwise>
      </c:choose>
      <t:pager page="${page}"/>
    </section>
  </jsp:body>
</t:page>
