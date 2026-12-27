<c:set var="editing" value="${form.id != null}"/>
<t:page title="${editing ? 'Edit product' : 'New product'}" nav="/products" backUrl="${editing ? '/products/'.concat(form.id) : '/products'}" backLabel="${editing ? 'Product' : 'Products'}">
  <form:form modelAttribute="form" cssClass="form form-narrow">
    <form:hidden path="version"/>
    <t:ruleError/>
    <section class="card"><div class="card-body form">
      <t:input path="name" label="Name"/>
      <div class="form-grid">
        <t:input path="sku" label="SKU" hint="A short unique code, such as SNK-001"/>
        <t:input path="sellingPrice" label="Selling price (₹)" type="number" step="0.01" min="0.01" hint="Old orders keep their price"/>
        <t:input path="reorderLevel" label="Reorder level" type="number" min="0" hint="Low stock starts here"/>
      </div>
      <c:if test="${editing}"><t:check path="active" label="Active" hint="An inactive product can't be ordered."/></c:if>
    </div></section>
    <div class="form-foot"><button class="button primary">Save product</button><a class="button" href="<c:url value='${editing ? "/products/".concat(form.id) : "/products"}'/>">Cancel</a></div>
  </form:form>
</t:page>
