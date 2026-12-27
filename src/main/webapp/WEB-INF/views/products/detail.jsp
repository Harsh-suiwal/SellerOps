<sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')" var="canAdjust"/>
<sec:authorize access="hasAnyRole('ADMIN','FINANCE')" var="canSeeCosts"/>
<t:page title="${product.name}" nav="/products" backUrl="/products" backLabel="Products">
  <jsp:attribute name="actions"><sec:authorize access="hasRole('ADMIN')">
    <t:action url="/products/${product.id}/delete" label="Delete product" style="danger" confirm="Only a product that was never bought, stocked or sold can be deleted."/>
    <a class="button primary" href="<c:url value='/products/${product.id}/edit'/>"><t:icon name="edit"/>Edit</a>
  </sec:authorize></jsp:attribute>
  <jsp:body>
    <c:set var="onHand" value="${0}"/><c:set var="reserved" value="${0}"/>
    <c:forEach items="${batches}" var="b"><c:set var="onHand" value="${onHand + b.onHand()}"/><c:set var="reserved" value="${reserved + b.reserved()}"/></c:forEach>
    <section class="kpis" aria-label="Stock">
      <div class="kpi"><span class="kpi-name">Available</span><strong>${f:number(onHand - reserved)}</strong><span class="small">on hand minus reserved</span></div>
      <div class="kpi"><span class="kpi-name">On hand</span><strong>${f:number(onHand)}</strong><span class="small">units in the warehouses</span></div>
      <div class="kpi"><span class="kpi-name">Reserved</span><strong>${f:number(reserved)}</strong><span class="small">promised to open orders</span></div>
      <div class="kpi"><span class="kpi-name">Selling price</span><strong>${f:money(product.sellingPrice)}</strong><span class="small">SKU <c:out value="${product.sku}"/></span></div>
      <div class="kpi"><span class="kpi-name">Reorder level</span><strong>${f:number(product.reorderLevel)}</strong><span class="small"><t:active value="${product.active}"/></span></div>
    </section>
    <section class="card">
      <div class="card-head"><div><h2>Batches by warehouse</h2><p>Orders use the batch that expires first.</p></div></div>
      <c:choose>
        <c:when test="${empty batches}"><t:empty title="No stock" text="Receive a purchase order to add the first batch."/></c:when>
        <c:otherwise><div class="table-wrap"><table class="table cards">
          <thead><tr><th>Batch</th><th>Warehouse</th><th>Expiry</th><th class="right">On hand</th><th class="right">Reserved</th><th class="right">Available</th><c:if test="${canSeeCosts}"><th class="right">Unit cost</th></c:if><c:if test="${canAdjust}"><th></th></c:if></tr></thead>
          <tbody><c:forEach items="${batches}" var="b"><tr>
            <td class="main-cell"><span class="batch-no"><c:out value="${b.batchNo()}"/></span></td>
            <td data-label="Warehouse"><c:out value="${b.warehouse()}"/></td>
            <td data-label="Expiry"><div><t:fresh batch="${b}"/></div></td>
            <td data-label="On hand" class="right">${b.onHand()}</td>
            <td data-label="Reserved" class="right">${b.reserved()}</td>
            <td data-label="Available" class="right"><strong>${b.available()}</strong></td>
            <c:if test="${canSeeCosts}"><td data-label="Unit cost" class="right">${f:money(b.unitCost())}</td></c:if>
            <c:if test="${canAdjust}"><td class="right"><a class="button small-button" href="<c:url value='/stock/adjust?batchId=${b.id()}'/>">Adjust</a></td></c:if>
          </tr></c:forEach></tbody>
        </table></div></c:otherwise>
      </c:choose>
    </section>
  </jsp:body>
</t:page>
