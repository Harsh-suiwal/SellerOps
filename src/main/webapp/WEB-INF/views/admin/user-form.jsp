<c:set var="editing" value="${form.id != null}"/>
<t:page title="${editing ? 'Edit user' : 'New user'}" nav="/admin/users" backUrl="/admin/users" backLabel="Users">
  <form:form modelAttribute="form" cssClass="form form-narrow">
    <t:ruleError/>
    <section class="card"><div class="card-body form">
      <t:input path="fullName" label="Full name"/>
      <t:input path="email" label="Email" type="email" hint="Used to log in"/>
      <t:select path="role" label="Role" placeholder="Choose a role"><c:forEach items="${roles}" var="r"><t:option value="${r}" label="${f:label(r)}"/></c:forEach></t:select>
      <t:input path="password" label="${editing ? 'New password' : 'Password'}" type="password" optional="${editing}" hint="${editing ? 'Leave empty to keep the old one' : 'At least 8 characters'}"/>
      <c:if test="${editing}"><t:check path="active" label="Active" hint="An inactive user is logged out and can't log in."/></c:if>
    </div></section>
    <div class="form-foot"><button class="button primary">Save user</button><a class="button" href="<c:url value='/admin/users'/>">Cancel</a></div>
  </form:form>
</t:page>
