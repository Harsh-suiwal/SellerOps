<c:set var="canSeeCosts" value="${true}"/>
<sec:authorize access="hasRole('ADMIN')" var="canAdjust"/>
<t:page title="Expiry report" nav="/reports/expiry" text="Stock that has expired or expires in the next 30 days.">
  <section class="card"><div class="table-wrap"><table class="table cards">
    <thead><tr><th>Time left</th><th class="right">Batches</th><th class="right">Units</th><th class="right">Cost</th></tr></thead>
    <tbody><c:forEach items="${buckets}" var="b"><tr>
      <td class="main-cell"><span class="fresh ${b.state()}"><t:icon name="${b.state() == 'FRESH' ? 'check' : 'alert'}"/>${b.name()}</span></td>
      <td data-label="Batches" class="right">${f:number(b.batches())}</td>
      <td data-label="Units" class="right">${f:number(b.units())}</td>
      <td data-label="Cost" class="right">${f:money(b.cost())}</td>
    </tr></c:forEach></tbody>
  </table></div></section>
  <section class="card">
    <div class="card-head"><h2>Batches to act on</h2></div>
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No data" text="Nothing expires in the next 30 days." icon="calendar"/></c:when>
      <c:otherwise><%@ include file="../stock/table.jspf" %></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
