<c:set var="editing" value="${form.id != null}"/>
<t:page title="${editing ? 'Edit supplier' : 'New supplier'}" nav="/suppliers" backUrl="/suppliers" backLabel="Suppliers">
  <jsp:attribute name="actions"><c:if test="${editing}"><t:action url="/suppliers/${form.id}/delete" label="Delete supplier" style="danger" confirm="Only a supplier without purchase orders can be deleted."/></c:if></jsp:attribute>
  <jsp:body>
    <form:form modelAttribute="form" cssClass="form form-narrow">
      <section class="card"><div class="card-body form">
        <t:input path="name" label="Name"/>
        <div class="form-grid">
          <t:input path="email" label="Email" type="email" optional="true"/>
          <t:input path="phone" label="Phone" type="tel" optional="true"/>
        </div>
        <c:if test="${editing}"><t:check path="active" label="Active" hint="An inactive supplier isn't offered for new purchase orders."/></c:if>
      </div></section>
      <div class="form-foot"><button class="button primary">Save supplier</button><a class="button" href="<c:url value='/suppliers'/>">Cancel</a></div>
    </form:form>
  </jsp:body>
</t:page>
