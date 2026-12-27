<t:page title="Slow stock" nav="/reports/slow-stock" text="Products with stock but no delivered sale in the last 30 days.">
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No data" text="Every product in stock was sold in the last 30 days." icon="slow"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Product</th><th class="right">Units on hand</th><th class="right">Reorder level</th></tr></thead>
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
