<t:page title="Orders" nav="/orders" text="Reserve, pack, ship and deliver.">
  <jsp:attribute name="actions">
    <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')"><a class="button primary" href="<c:url value='/orders/new'/>"><t:icon name="plus"/>New order</a></sec:authorize>
  </jsp:attribute>
  <jsp:body>
    <nav class="tabs" aria-label="Status">
      <c:url var="all" value="/orders"><c:param name="q" value="${q}"/><c:param name="channel" value="${channel}"/><c:param name="from" value="${from}"/><c:param name="to" value="${to}"/></c:url>
      <a href="<c:out value='${all}'/>"<c:if test="${empty status}"> aria-current="page"</c:if>>All</a>
      <c:forEach items="${statuses}" var="s">
        <c:url var="tab" value="/orders"><c:param name="status" value="${s}"/><c:param name="q" value="${q}"/><c:param name="channel" value="${channel}"/><c:param name="from" value="${from}"/><c:param name="to" value="${to}"/></c:url>
        <a href="<c:out value='${tab}'/>"<c:if test="${s == status}"> aria-current="page"</c:if>>${f:label(s)}</a>
      </c:forEach>
    </nav>
    <form class="filters" method="get" action="<c:url value='/orders'/>">
      <input type="hidden" name="status" value="${status}">
      <div class="field grow"><label for="q">Order number</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
      <div class="field"><label for="channel">Channel</label><select class="input" id="channel" name="channel"><option value="">All channels</option><c:forEach items="${channels}" var="c1"><option value="${c1}"<c:if test="${c1 == channel}"> selected</c:if>>${f:label(c1)}</option></c:forEach></select></div>
      <div class="field"><label for="from">Placed from</label><input class="input" id="from" name="from" type="date" value="${from}"></div>
      <div class="field"><label for="to">Placed until</label><input class="input" id="to" name="to" type="date" value="${to}"></div>
      <button class="button"><t:icon name="search"/>Search</button>
    </form>
    <section class="card">
      <c:set var="latest" value="${page.items()}"/>
      <c:choose>
        <c:when test="${empty latest}"><t:empty title="No orders found" text="Change the filters, or place a new order." icon="bag"/></c:when>
        <c:otherwise><%@ include file="table.jspf" %></c:otherwise>
      </c:choose>
      <t:pager page="${page}"/>
    </section>
  </jsp:body>
</t:page>
