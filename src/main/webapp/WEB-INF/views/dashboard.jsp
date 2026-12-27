<t:page title="Dashboard" nav="/dashboard" text="What needs attention on ${f:date(today)}.">
  <jsp:attribute name="actions">
    <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')"><a class="button primary" href="<c:url value='/orders/new'/>"><t:icon name="plus"/>New order</a></sec:authorize>
    <sec:authorize access="hasRole('PURCHASING')"><a class="button primary" href="<c:url value='/purchase-orders/new'/>"><t:icon name="plus"/>New purchase order</a></sec:authorize>
  </jsp:attribute>
  <jsp:body>
    <section class="kpis" aria-label="Open work">
      <a class="kpi" href="<c:url value='/orders?status=RESERVED'/>"><span class="kpi-name"><t:icon name="bag"/>To pack</span><strong>${f:number(data.toPack())}</strong><span class="small">orders reserved</span></a>
      <a class="kpi" href="<c:url value='/orders?status=PACKED'/>"><span class="kpi-name"><t:icon name="box"/>To ship</span><strong>${f:number(data.toShip())}</strong><span class="small">orders packed</span></a>
      <a class="kpi" href="<c:url value='/orders?status=SHIPPED'/>"><span class="kpi-name"><t:icon name="truck"/>On the way</span><strong>${f:number(data.onTheWay())}</strong><span class="small">orders shipped</span></a>
      <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE','FINANCE')">
        <a class="kpi" href="<c:url value='/returns'/>"><span class="kpi-name"><t:icon name="undo"/>Returns</span><strong>${f:number(data.openReturns())}</strong><span class="small">to receive or inspect</span></a>
      </sec:authorize>
      <sec:authorize access="hasAnyRole('ADMIN','FINANCE','PURCHASING')">
        <a class="kpi" href="<c:url value='/reports/low-stock'/>"><span class="kpi-name"><t:icon name="down"/>Low stock</span><strong>${f:number(data.lowStock())}</strong><span class="small">products to reorder</span></a>
      </sec:authorize>
      <c:if test="${data.openDifferences() != null}">
        <a class="kpi" href="<c:url value='/settlements'/>"><span class="kpi-name"><t:icon name="rupee"/>Differences</span><strong>${f:number(data.openDifferences())}</strong><span class="small">payout lines to resolve</span></a>
        <a class="kpi" href="<c:url value='/settlements/missing'/>"><span class="kpi-name"><t:icon name="clock"/>Unpaid</span><strong>${f:number(data.missingPayouts())}</strong><span class="small">orders, 14+ days old</span></a>
      </c:if>
    </section>

    <section class="card">
      <div class="card-head"><div><h2>Expiry shelf</h2><p>Units on hand by the time left until they expire.</p></div><a href="<c:url value='/stock?state=soon'/>">See batches expiring soon</a></div>
      <div class="card-body">
        <c:set var="largest" value="${1}"/>
        <c:forEach items="${data.shelf()}" var="bucket"><c:if test="${bucket.units() > largest}"><c:set var="largest" value="${bucket.units()}"/></c:if></c:forEach>
        <ul class="shelf">
          <c:forEach items="${data.shelf()}" var="bucket">
            <li class="${bucket.state()}">
              <div class="packs" aria-hidden="true"><c:if test="${bucket.units() > 0}"><c:forEach begin="1" end="${1 + bucket.units() * 27 / largest}"><i></i></c:forEach></c:if></div>
              <span class="shelf-name"><t:icon name="${bucket.state() == 'FRESH' ? 'check' : 'alert'}"/>${bucket.name()}</span>
              <strong>${f:number(bucket.units())} units</strong>
            </li>
          </c:forEach>
        </ul>
      </div>
    </section>

    <div class="charts">
      <section class="card">
        <div class="card-head"><div><h2>Delivered sales per day</h2><p>Last 30 days: ${f:money(data.salesTotal())} from ${f:number(data.deliveredOrders())} orders.</p></div></div>
        <div class="card-body">
          <c:choose>
            <c:when test="${data.deliveredOrders() == 0}"><t:empty title="No data" text="No order was delivered in the last 30 days." icon="chart"/></c:when>
            <c:otherwise>
              <div class="chart" data-chart="columns" data-table="daily-sales" data-label="Delivered sales per day"></div>
              <details class="table-view"><summary>Show as a table</summary>
                <div class="table-wrap"><table class="table" id="daily-sales"><thead><tr><th>Day</th><th class="right">Sales</th></tr></thead><tbody>
                  <c:forEach items="${data.dailySales()}" var="point"><tr><td>${point.label()}</td><td class="right" data-value="${point.value()}">${f:money(point.value())}</td></tr></c:forEach>
                </tbody></table></div>
              </details>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
      <section class="card">
        <div class="card-head"><div><h2>Sales by channel</h2><p>Delivered in the last 30 days.</p></div></div>
        <div class="card-body">
          <c:choose>
            <c:when test="${empty data.channelSales()}"><t:empty title="No data" icon="chart"/></c:when>
            <c:otherwise>
              <div class="chart" data-chart="bars" data-table="channel-sales" data-label="Sales by channel"></div>
              <table class="sr-only" id="channel-sales"><caption>Sales by channel</caption><thead><tr><th>Channel</th><th>Sales</th></tr></thead><tbody>
                <c:forEach items="${data.channelSales()}" var="point"><tr><td>${f:label(point.label())}</td><td data-value="${point.value()}">${f:money(point.value())}</td></tr></c:forEach>
              </tbody></table>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
    </div>

    <section class="card">
      <div class="card-head"><h2>Latest orders</h2><a href="<c:url value='/orders'/>">See all orders</a></div>
      <c:choose>
        <c:when test="${empty latest}"><t:empty title="No orders yet" icon="bag"/></c:when>
        <c:otherwise><%@ include file="orders/table.jspf" %></c:otherwise>
      </c:choose>
    </section>
  </jsp:body>
</t:page>
