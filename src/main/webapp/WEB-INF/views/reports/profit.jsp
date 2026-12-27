<t:page title="Profit" nav="/reports/profit" text="Sales, goods cost and fees count on the delivery date. Returns count on the day they were completed.">
  <form class="filters" method="get" action="<c:url value='/reports/profit'/>">
    <div class="field"><label for="from">First day</label><input class="input" id="from" name="from" type="date" value="${from}"></div>
    <div class="field"><label for="to">Last day</label><input class="input" id="to" name="to" type="date" value="${to}"></div>
    <button class="button">Show period</button>
  </form>
  <c:if test="${not empty periodError}"><p class="message" role="status"><t:icon name="info"/><c:out value="${periodError}"/></p></c:if>
  <c:if test="${summary.ordersWithoutFeeRule() > 0}"><p class="message warn" role="status"><t:icon name="alert"/><span>Orders without a fee rule: ${summary.ordersWithoutFeeRule()} of ${summary.orders()}. Their fees are missing here, so the profit looks higher than it is.</span></p></c:if>
  <div class="split">
    <section class="card">
      <div class="card-head"><h2>Profit by product</h2><p>Before fees, returns and write-offs</p></div>
      <c:choose>
        <c:when test="${empty page.items()}"><t:empty title="No data" text="No order was delivered in this period." icon="chart"/></c:when>
        <c:otherwise><div class="table-wrap"><table class="table cards">
          <thead><tr><th>Product</th><th class="right">Units</th><th class="right">Sales</th><th class="right">Goods cost</th><th class="right">Margin</th></tr></thead>
          <tbody><c:forEach items="${page.items()}" var="p"><tr>
            <td class="main-cell"><a href="<c:url value='/products/${p.productId()}'/>"><c:out value="${p.name()}"/></a><span class="sub"><c:out value="${p.sku()}"/></span></td>
            <td data-label="Units" class="right">${f:number(p.units())}</td>
            <td data-label="Sales" class="right">${f:money(p.sales())}</td>
            <td data-label="Goods cost" class="right">${f:money(p.cost())}</td>
            <td data-label="Margin" class="right"><strong>${f:money(p.margin())}</strong></td>
          </tr></c:forEach></tbody>
        </table></div></c:otherwise>
      </c:choose>
      <t:pager page="${page}"/>
    </section>
    <section class="card">
      <div class="card-head"><h2>${f:date(from)} to ${f:date(to)}</h2></div>
      <div class="card-body stack">
        <dl class="statement">
          <div><dt>Sales (${f:number(summary.orders())} orders)</dt><dd>${f:money(summary.sales())}</dd></div>
          <div><dt>Refunds</dt><dd>${f:money(summary.refunds().negate())}</dd></div>
          <div><dt>Goods cost</dt><dd>${f:money(summary.goodsCost().negate())}</dd></div>
          <div><dt>Restocked returns</dt><dd>${f:money(summary.restockedCost())}</dd></div>
          <div><dt>Marketplace fees</dt><dd>${f:money(summary.fees().negate())}</dd></div>
          <div><dt>Fees given back</dt><dd>${f:money(summary.feeReversals())}</dd></div>
          <div><dt>Written-off stock</dt><dd>${f:money(summary.writtenOff().negate())}</dd></div>
          <div class="result"><dt>Profit</dt><dd>${f:money(summary.profit())}</dd></div>
        </dl>
        <p class="hint">Damaged returns cost ${f:money(summary.damagedCost())}. That is already part of goods cost.</p>
      </div>
    </section>
  </div>
</t:page>
