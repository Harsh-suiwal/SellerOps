<t:page title="Audit log" nav="/admin/audit" text="Who changed what. Entries can't be edited.">
  <form class="filters" method="get" action="<c:url value='/admin/audit'/>">
    <div class="field grow"><label for="action">Action</label><select class="input" id="action" name="action"><option value="">All actions</option><c:forEach items="${actions}" var="a"><option value="<c:out value='${a}'/>"<c:if test="${a == action}"> selected</c:if>>${f:label(a)}</option></c:forEach></select></div>
    <button class="button">Show</button>
  </form>
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No entries" icon="list"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Action</th><th>Detail</th><th>Record</th><th>User</th><th>When</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="a"><tr>
          <td class="main-cell"><strong>${f:label(a.action())}</strong></td>
          <td data-label="Detail"><c:out value="${a.detail()}"/></td>
          <td data-label="Record" class="nowrap">${a.entityType()} ${a.entityId()}</td>
          <td data-label="User"><c:out value="${a.actor()}"/></td>
          <td data-label="When" class="nowrap">${f:dateTime(a.createdAt())}</td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
