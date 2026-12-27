<t:page title="Returns" nav="/returns" text="To start a return, open the delivered order and choose Create return.">
  <nav class="tabs" aria-label="Status">
    <c:url var="all" value="/returns"><c:param name="q" value="${q}"/></c:url>
    <a href="<c:out value='${all}'/>"<c:if test="${empty status}"> aria-current="page"</c:if>>All</a>
    <c:forEach items="${statuses}" var="s"><c:url var="tab" value="/returns"><c:param name="status" value="${s}"/><c:param name="q" value="${q}"/></c:url><a href="<c:out value='${tab}'/>"<c:if test="${s == status}"> aria-current="page"</c:if>>${f:label(s)}</a></c:forEach>
  </nav>
  <form class="filters" method="get" action="<c:url value='/returns'/>">
    <input type="hidden" name="status" value="${status}">
    <div class="field grow"><label for="q">Return or order number</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
    <button class="button"><t:icon name="search"/>Search</button>
  </form>
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No returns found" icon="undo"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Return</th><th>Status</th><th>Order</th><th>Reason</th><th>Created</th><th class="right">Refund</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="r"><tr>
          <td class="main-cell"><a href="<c:url value='/returns/${r.id()}'/>">${r.returnNo()}</a></td>
          <td data-label="Status"><t:badge value="${r.status()}"/></td>
          <td data-label="Order"><a href="<c:url value='/orders/${r.orderId()}'/>"><c:out value="${r.orderNo()}"/></a></td>
          <td data-label="Reason"><c:out value="${r.reason()}"/></td>
          <td data-label="Created" class="nowrap">${f:dateTime(r.createdAt())}</td>
          <td data-label="Refund" class="right">${f:money(r.refund())}</td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
