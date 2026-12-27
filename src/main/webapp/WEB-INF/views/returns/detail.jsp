<c:set var="status" value="${ret.status().name()}"/>
<sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')" var="canWork"/>
<c:set var="inspecting" value="${canWork and status == 'RECEIVED'}"/>
<t:page title="${ret.returnNo()}" nav="/returns" backUrl="/returns" backLabel="Returns">
  <jsp:attribute name="actions"><c:if test="${canWork and status == 'REQUESTED'}">
    <t:action url="/returns/${ret.id()}/reject" label="Reject return" style="danger" confirm="The customer keeps the goods and gets no refund. This can't be changed later."/>
    <t:action url="/returns/${ret.id()}/receive" label="Goods are back" icon="check" style="primary"/>
  </c:if></jsp:attribute>
  <jsp:body>
    <div class="split">
      <form:form modelAttribute="form" cssClass="form" action="${pageContext.request.contextPath}/returns/${ret.id()}/complete">
        <t:ruleError/>
        <section class="card">
          <div class="card-head"><div><h2>Returned units</h2><c:if test="${inspecting}"><p>Restock puts the units back in their batch. Damaged units don't change the stock.</p></c:if></div></div>
          <div class="table-wrap"><table class="table cards">
            <thead><tr><th>Product</th><th>Batch</th><th class="right">Units</th><th class="right">Refund</th><th>Result</th></tr></thead>
            <tbody><c:forEach items="${ret.lines()}" var="line" varStatus="s"><tr>
              <td class="main-cell"><strong><c:out value="${line.name()}"/></strong><span class="sub"><c:out value="${line.sku()}"/></span></td>
              <td data-label="Batch"><div><span class="batch-no"><c:out value="${line.batchNo()}"/></span><span class="sub">${line.expired() ? 'expired' : 'expires'} ${f:date(line.expiryDate())}</span></div></td>
              <td data-label="Units" class="right">${line.quantity()}</td>
              <td data-label="Refund" class="right">${f:money(line.refund())}</td>
              <td data-label="Result"><c:choose>
                <c:when test="${inspecting}">
                  <form:hidden path="lines[${s.index}].lineId"/>
                  <form:select path="lines[${s.index}].disposition" cssClass="input" aria-label="Result for ${fn:escapeXml(line.name())}"><c:if test="${not line.expired()}"><form:option value="RESTOCK">Restock</form:option></c:if><form:option value="DAMAGED">Damaged</form:option></form:select>
                  <form:errors path="lines[${s.index}].disposition" cssClass="field-error"/>
                </c:when>
                <c:when test="${line.disposition() != null}"><t:badge value="${line.disposition()}"/></c:when>
                <c:otherwise>Not inspected</c:otherwise>
              </c:choose></td>
            </tr></c:forEach></tbody>
          </table></div>
        </section>
        <c:if test="${inspecting}"><div class="form-foot"><button class="button primary"><t:icon name="check"/>Complete return</button></div></c:if>
      </form:form>
      <section class="card"><div class="card-body"><dl class="facts">
        <div><dt>Status</dt><dd><t:badge value="${ret.status()}"/></dd></div>
        <div><dt>Refund</dt><dd class="total num">${f:money(ret.refund())}</dd></div>
        <div><dt>Order</dt><dd><a href="<c:url value='/orders/${ret.orderId()}'/>"><c:out value="${ret.orderNo()}"/></a>, ${f:label(ret.channel())}</dd></div>
        <div><dt>Reason</dt><dd><c:out value="${ret.reason()}"/></dd></div>
        <div><dt>Created</dt><dd>${f:dateTime(ret.createdAt())}</dd></div>
        <c:if test="${ret.completedAt() != null}"><div><dt>Completed</dt><dd>${f:dateTime(ret.completedAt())}</dd></div></c:if>
      </dl></div></section>
    </div>
  </jsp:body>
</t:page>
