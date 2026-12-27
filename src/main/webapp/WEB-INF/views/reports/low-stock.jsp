<t:page title="Low stock" nav="/reports/low-stock" text="Active products whose sellable units are at or below their reorder level.">
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No data" text="No product has to be reordered." icon="check"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Product</th><th class="right">Sellable units</th><th class="right">Reorder level</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="p"><tr>
          <td class="main-cell"><a href="<c:url value='/products/${p.productId()}'/>"><c:out value="${p.name()}"/></a><span class="sub"><c:out value="${p.sku()}"/></span></td>
          <td data-label="Units" class="right"><strong>${f:number(p.units())}</strong></td>
          <td data-label="Reorder level" class="right">${f:number(p.reorderLevel())}</td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
