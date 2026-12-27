<t:page title="Missing payouts" nav="/settlements/missing" text="Orders delivered more than 14 days ago that no payout file of their channel mentions.">
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No missing payouts" text="Every older order is in a payout file." icon="check"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Order</th><th>Channel</th><th>Delivered</th><th class="right">Order total</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="m"><tr>
          <td class="main-cell"><a href="<c:url value='/orders/${m.orderId()}'/>"><c:out value="${m.orderNo()}"/></a></td>
          <td data-label="Channel">${f:label(m.channel())}</td>
          <td data-label="Delivered" class="nowrap">${f:dateTime(m.deliveredAt())}</td>
          <td data-label="Order total" class="right">${f:money(m.gross())}</td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
