<t:page title="New order" nav="/orders" backUrl="/orders" backLabel="Orders" text="Stock is reserved from the batches that expire first. If one product is short, nothing is reserved.">
  <form:form modelAttribute="form" cssClass="form" action="${pageContext.request.contextPath}/orders/new">
    <t:ruleError/>
    <c:if test="${not empty existingOrderId}">
      <p class="message warn" role="alert"><t:icon name="alert"/><span>This order was already placed, so nothing was created. <a href="<c:url value='/orders/${existingOrderId}'/>">Open the existing order</a></span></p>
    </c:if>
    <section class="card"><div class="card-body form-grid">
      <t:select path="channel" label="Channel" placeholder="Choose a channel"><c:forEach items="${channels}" var="c1"><t:option value="${c1}" label="${f:label(c1)}"/></c:forEach></t:select>
      <t:input path="externalOrderNo" label="Marketplace order number" hint="For example BLK-5001"/>
      <t:select path="warehouseId" label="Warehouse" placeholder="Choose a warehouse"><c:forEach items="${warehouses}" var="w"><t:option value="${w.id}" label="${w.code} · ${w.name}"/></c:forEach></t:select>
    </div></section>
    <section class="card">
      <div class="card-head"><h2>Products</h2></div>
      <div class="card-body stack">
        <form:errors path="lines" cssClass="field-error"/>
        <div class="rows" data-rows>
          <c:forEach items="${form.lines}" varStatus="s"><c:set var="i" value="${s.index}"/><%@ include file="row.jspf" %></c:forEach>
        </div>
        <div class="row-foot">
          <button class="button" type="button" data-add-row><t:icon name="plus"/>Add product</button>
          <span>Order total <span class="total num" data-total>₹0.00</span></span>
        </div>
      </div>
    </section>
    <div class="form-foot"><button class="button primary"><t:icon name="check"/>Place order</button><a class="button" href="<c:url value='/orders'/>">Cancel</a></div>
    <template>
      <div class="row order-row" data-row>
        <div class="field span"><label for="p__i__">Product</label>
          <select class="input" id="p__i__" name="lines[__i__].productId"><option value="">Choose a product</option><c:forEach items="${products}" var="p"><option value="${p.id()}" data-price="${p.price()}" data-stock="${p.stock()}"><c:out value="${p.name()}"/> · <c:out value="${p.sku()}"/></option></c:forEach></select>
          <span class="hint stock-hint" data-stock-hint></span></div>
        <div class="field"><label for="q__i__">Quantity</label><input class="input" id="q__i__" name="lines[__i__].quantity" type="number" min="1" data-quantity></div>
        <div class="row-value num" data-row-value></div>
        <button class="icon-button" type="button" data-remove-row><t:icon name="trash"/><span class="sr-only">Remove this product</span></button>
      </div>
    </template>
  </form:form>
</t:page>
