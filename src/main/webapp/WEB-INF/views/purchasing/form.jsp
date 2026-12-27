<c:set var="editing" value="${form.id != null}"/>
<t:page title="${editing ? 'Edit draft' : 'New purchase order'}" nav="/purchase-orders" backUrl="${editing ? '/purchase-orders/'.concat(form.id) : '/purchase-orders'}" backLabel="${editing ? 'Purchase order' : 'Purchase orders'}" text="It is saved as a draft. Goods can be received after it is approved.">
  <form:form modelAttribute="form" cssClass="form">
    <form:hidden path="version"/>
    <t:ruleError/>
    <section class="card"><div class="card-body form-grid">
      <t:select path="supplierId" label="Supplier" placeholder="Choose a supplier"><c:forEach items="${suppliers}" var="s"><t:option value="${s.id}" label="${s.name}"/></c:forEach></t:select>
      <t:select path="warehouseId" label="Deliver to" placeholder="Choose a warehouse"><c:forEach items="${warehouses}" var="w"><t:option value="${w.id}" label="${w.code} · ${w.name}"/></c:forEach></t:select>
    </div></section>
    <section class="card">
      <div class="card-head"><h2>Products</h2></div>
      <div class="card-body stack">
        <form:errors path="lines" cssClass="field-error"/>
        <div class="rows" data-rows>
          <c:forEach items="${form.lines}" varStatus="s"><c:set var="i" value="${s.index}"/>
            <div class="row purchase-row" data-row>
              <div class="field span">
                <form:label path="lines[${i}].productId">Product</form:label>
                <form:select path="lines[${i}].productId" cssClass="input" cssErrorClass="input invalid">
                  <form:option value="">Choose a product</form:option>
                  <c:forEach items="${products}" var="p"><form:option value="${p.id()}"><c:out value="${p.name()} · ${p.sku()}"/></form:option></c:forEach>
                </form:select>
                <form:errors path="lines[${i}].productId" cssClass="field-error"/>
              </div>
              <t:input path="lines[${i}].quantity" label="Quantity" type="number" min="1" mark="quantity"/>
              <t:input path="lines[${i}].unitCost" label="Unit cost (₹)" type="number" min="0" step="0.01" mark="cost"/>
              <button class="icon-button" type="button" data-remove-row><t:icon name="trash"/><span class="sr-only">Remove this product</span></button>
            </div>
          </c:forEach>
        </div>
        <div class="row-foot">
          <button class="button" type="button" data-add-row><t:icon name="plus"/>Add product</button>
          <span>Order value <span class="total num" data-total>₹0.00</span></span>
        </div>
      </div>
    </section>
    <div class="form-foot"><button class="button primary">Save draft</button><a class="button" href="<c:url value='/purchase-orders'/>">Cancel</a></div>
    <template>
      <div class="row purchase-row" data-row>
        <div class="field span"><label for="p__i__">Product</label><select class="input" id="p__i__" name="lines[__i__].productId"><option value="">Choose a product</option><c:forEach items="${products}" var="p"><option value="${p.id()}"><c:out value="${p.name()} · ${p.sku()}"/></option></c:forEach></select></div>
        <div class="field"><label for="q__i__">Quantity</label><input class="input" id="q__i__" name="lines[__i__].quantity" type="number" min="1" data-quantity></div>
        <div class="field"><label for="c__i__">Unit cost (₹)</label><input class="input" id="c__i__" name="lines[__i__].unitCost" type="number" min="0" step="0.01" data-cost></div>
        <button class="icon-button" type="button" data-remove-row><t:icon name="trash"/><span class="sr-only">Remove this product</span></button>
      </div>
    </template>
  </form:form>
</t:page>
