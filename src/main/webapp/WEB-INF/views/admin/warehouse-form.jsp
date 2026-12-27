<c:set var="editing" value="${form.id != null}"/>
<t:page title="${editing ? 'Edit warehouse' : 'New warehouse'}" nav="/admin/warehouses" backUrl="/admin/warehouses" backLabel="Warehouses">
  <form:form modelAttribute="form" cssClass="form form-narrow">
    <t:ruleError/>
    <section class="card"><div class="card-body form">
      <div class="form-grid"><t:input path="name" label="Name"/><t:input path="code" label="Code" hint="Short, such as DEL-1"/></div>
      <c:if test="${editing}"><t:check path="active" label="Active" hint="An inactive warehouse can't take new orders."/></c:if>
    </div></section>
    <div class="form-foot"><button class="button primary">Save warehouse</button><a class="button" href="<c:url value='/admin/warehouses'/>">Cancel</a></div>
  </form:form>
</t:page>
