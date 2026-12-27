<t:page title="Users" nav="/admin/users" text="The role decides which pages a person can open.">
  <jsp:attribute name="actions"><a class="button primary" href="<c:url value='/admin/users/new'/>"><t:icon name="plus"/>New user</a></jsp:attribute>
  <jsp:body><section class="card">
    <div class="table-wrap"><table class="table cards">
      <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead>
      <tbody><c:forEach items="${page.items()}" var="u"><tr>
        <td class="main-cell"><a href="<c:url value='/admin/users/${u.id}/edit'/>"><c:out value="${u.fullName}"/></a></td>
        <td data-label="Email"><c:out value="${u.email}"/></td>
        <td data-label="Role">${f:label(u.role)}</td>
        <td data-label="Status"><t:active value="${u.active}"/></td>
      </tr></c:forEach></tbody>
    </table></div>
    <t:pager page="${page}"/>
  </section></jsp:body>
</t:page>
