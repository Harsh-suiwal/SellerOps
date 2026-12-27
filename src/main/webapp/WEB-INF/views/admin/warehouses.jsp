<t:page title="Warehouses" nav="/admin/warehouses">
  <jsp:attribute name="actions"><a class="button primary" href="<c:url value='/admin/warehouses/new'/>"><t:icon name="plus"/>New warehouse</a></jsp:attribute>
  <jsp:body><section class="card">
    <c:choose>
      <c:when test="${empty warehouses}"><t:empty title="No warehouses yet" icon="store"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Name</th><th>Code</th><th>Status</th></tr></thead>
        <tbody><c:forEach items="${warehouses}" var="w"><tr>
          <td class="main-cell"><a href="<c:url value='/admin/warehouses/${w.id}/edit'/>"><c:out value="${w.name}"/></a></td>
          <td data-label="Code"><c:out value="${w.code}"/></td>
          <td data-label="Status"><t:active value="${w.active}"/></td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
  </section></jsp:body>
</t:page>
