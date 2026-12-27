<t:page title="Fee rules" nav="/admin/fee-rules" text="What each channel keeps from an order. The rule on the day the order was placed counts.">
  <jsp:attribute name="actions"><a class="button primary" href="<c:url value='/admin/fee-rules/new'/>"><t:icon name="plus"/>New fee rule</a></jsp:attribute>
  <jsp:body><section class="card">
    <c:choose>
      <c:when test="${empty rules}"><t:empty title="No fee rules yet" text="Without a rule, payouts can't be checked." icon="percent"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Channel</th><th class="right">Commission</th><th class="right">Fixed fee per order</th><th>First day</th><th>Last day</th></tr></thead>
        <tbody><c:forEach items="${rules}" var="r"><tr>
          <td class="main-cell"><a href="<c:url value='/admin/fee-rules/${r.id}/edit'/>">${f:label(r.channel)}</a></td>
          <td data-label="Commission" class="right">${r.commissionPercent}%</td>
          <td data-label="Fixed fee" class="right">${f:money(r.fixedFee)}</td>
          <td data-label="First day" class="nowrap">${f:date(r.validFrom)}</td>
          <td data-label="Last day" class="nowrap">${r.validTo == null ? 'No end date' : f:date(r.validTo)}</td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
  </section></jsp:body>
</t:page>
