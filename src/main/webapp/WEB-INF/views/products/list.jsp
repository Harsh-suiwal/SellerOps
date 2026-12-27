<t:page title="Products" nav="/products" text="Units are the total over all warehouses.">
  <jsp:attribute name="actions"><sec:authorize access="hasRole('ADMIN')"><a class="button primary" href="<c:url value='/products/new'/>"><t:icon name="plus"/>New product</a></sec:authorize></jsp:attribute>
  <jsp:body>
    <form class="filters" method="get" action="<c:url value='/products'/>">
      <div class="field grow"><label for="q">Name or SKU</label><input class="input" id="q" name="q" type="search" value="<c:out value='${q}'/>"></div>
      <button class="button"><t:icon name="search"/>Search</button>
    </form>
    <section class="card">
      <c:choose>
        <c:when test="${empty page.items()}"><t:empty title="No products found" text="Try another name or SKU."/></c:when>
        <c:otherwise><div class="table-wrap"><table class="table cards">
          <thead><tr><th>Product</th><th>Status</th><th class="right">Price</th><th class="right">On hand</th><th class="right">Reserved</th><th class="right">Available</th></tr></thead>
          <tbody><c:forEach items="${page.items()}" var="p"><tr>
            <td class="main-cell"><a href="<c:url value='/products/${p.id()}'/>"><c:out value="${p.name()}"/></a><span class="sub"><c:out value="${p.sku()}"/></span></td>
            <td data-label="Status"><c:choose><c:when test="${p.low()}"><t:badge value="SOON" label="Low stock"/></c:when><c:otherwise><t:active value="${p.active()}"/></c:otherwise></c:choose></td>
            <td data-label="Price" class="right">${f:money(p.sellingPrice())}</td>
            <td data-label="On hand" class="right">${f:number(p.onHand())}</td>
            <td data-label="Reserved" class="right">${f:number(p.reserved())}</td>
            <td data-label="Available" class="right"><strong>${f:number(p.available())}</strong></td>
          </tr></c:forEach></tbody>
        </table></div></c:otherwise>
      </c:choose>
      <t:pager page="${page}"/>
    </section>
  </jsp:body>
</t:page>
