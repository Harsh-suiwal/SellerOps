<t:page title="Suppliers" nav="/suppliers">
  <jsp:attribute name="actions"><a class="button primary" href="<c:url value='/suppliers/new'/>"><t:icon name="plus"/>New supplier</a></jsp:attribute>
  <jsp:body>
    <form class="filters" method="get" action="<c:url value='/suppliers'/>">
      <div class="field grow"><label for="q">Name or email</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
      <button class="button"><t:icon name="search"/>Search</button>
    </form>
    <section class="card">
      <c:choose>
        <c:when test="${empty page.items()}"><t:empty title="No suppliers found" icon="people"/></c:when>
        <c:otherwise><div class="table-wrap"><table class="table cards">
          <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Status</th></tr></thead>
          <tbody><c:forEach items="${page.items()}" var="s"><tr>
            <td class="main-cell"><a href="<c:url value='/suppliers/${s.id}/edit'/>"><c:out value="${s.name}"/></a></td>
            <td data-label="Email"><c:out value="${s.email}"/></td>
            <td data-label="Phone" class="nowrap"><c:out value="${s.phone}"/></td>
            <td data-label="Status"><t:active value="${s.active}"/></td>
          </tr></c:forEach></tbody>
        </table></div></c:otherwise>
      </c:choose>
      <t:pager page="${page}"/>
    </section>
  </jsp:body>
</t:page>
