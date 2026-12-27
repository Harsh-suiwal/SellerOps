<t:page title="New return" nav="/returns" backUrl="/orders/${order.id()}" backLabel="Order ${order.externalOrderNo()}" text="Enter the units the customer sends back. Each row is one batch, so the units can go back to the right place.">
  <form:form modelAttribute="form" cssClass="form" action="${pageContext.request.contextPath}/returns/new">
    <form:hidden path="orderId"/>
    <t:ruleError/>
    <section class="card"><div class="table-wrap"><table class="table cards">
      <thead><tr><th>Product</th><th>Batch</th><th class="right">Price</th><th class="right">Can be returned</th><th>Units returned</th></tr></thead>
      <tbody>
        <c:set var="i" value="0"/>
        <c:forEach items="${order.lines()}" var="line"><c:forEach items="${line.allocations()}" var="a">
          <tr>
            <td class="main-cell"><strong><c:out value="${line.name()}"/></strong><span class="sub"><c:out value="${line.sku()}"/></span></td>
            <td data-label="Batch"><span class="batch-no"><c:out value="${a.batchNo()}"/></span></td>
            <td data-label="Price" class="right">${f:money(line.unitPrice())}</td>
            <td data-label="Can be returned" class="right">${a.returnable()}</td>
            <td><form:hidden path="lines[${i}].allocationId"/><t:input path="lines[${i}].quantity" label="Units" type="number" min="0"/></td>
          </tr>
          <c:set var="i" value="${i + 1}"/>
        </c:forEach></c:forEach>
      </tbody>
    </table></div></section>
    <section class="card"><div class="card-body"><t:input path="reason" label="Reason" type="textarea"/></div></section>
    <div class="form-foot"><button class="button primary">Create return</button><a class="button" href="<c:url value='/orders/${order.id()}'/>">Cancel</a></div>
  </form:form>
</t:page>
