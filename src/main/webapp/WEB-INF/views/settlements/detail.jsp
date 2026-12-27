<c:set var="file" value="${summary.file()}"/>
<t:page title="${file.fileName()}" nav="/settlements" backUrl="/settlements" backLabel="Settlements" text="${f:label(file.channel())} payout, imported ${f:dateTime(file.createdAt())} by ${file.importedBy()}.">
  <section class="kpis" aria-label="Totals">
    <div class="kpi"><span class="kpi-name">Net in the file</span><strong>${f:money(summary.net())}</strong><span class="small">${f:number(file.lineCount())} lines</span></div>
    <div class="kpi"><span class="kpi-name">Wrong amounts</span><strong>${f:money(summary.difference())}</strong><span class="small">file minus expected</span></div>
    <div class="kpi"><span class="kpi-name">To resolve</span><strong>${f:number(file.openCount())}</strong><span class="small">lines without a note</span></div>
  </section>
  <nav class="tabs" aria-label="Result">
    <a href="<c:url value='/settlements/${file.id()}'/>"<c:if test="${empty status}"> aria-current="page"</c:if>>All <span class="count">${file.lineCount()}</span></a>
    <c:forEach items="${summary.counts()}" var="entry"><a href="<c:url value='/settlements/${file.id()}?status=${entry.key}'/>"<c:if test="${entry.key == status}"> aria-current="page"</c:if>>${f:label(entry.key)} <span class="count">${entry.value}</span></a></c:forEach>
  </nav>
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No lines with this result" icon="check"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>Order</th><th>Result</th><th class="right">Gross</th><th class="right">Fees</th><th class="right">Net paid</th><th class="right">Expected</th><th class="right">Difference</th><th>Resolution</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="l"><tr>
          <td class="main-cell"><strong><c:out value="${l.externalOrderNo}"/></strong><span class="sub">Line ${l.lineNo}, ${f:label(l.lineType)}<c:if test="${not empty l.returnNo}"> <c:out value="${l.returnNo}"/></c:if></span></td>
          <td data-label="Result"><t:badge value="${l.matchStatus}"/></td>
          <td data-label="Gross" class="right">${f:money(l.gross)}</td>
          <td data-label="Fees" class="right">${f:money(l.fees)}</td>
          <td data-label="Net paid" class="right"><strong>${f:money(l.net)}</strong></td>
          <td data-label="Expected" class="right">${f:money(l.expectedNet)}</td>
          <td data-label="Difference" class="right">${f:money(l.difference)}</td>
          <td data-label="Resolution"><div><c:choose>
            <c:when test="${l.resolvedAt != null}"><c:out value="${l.resolutionNote}"/><span class="sub"><c:out value="${l.resolvedBy.fullName}"/>, ${f:dateTime(l.resolvedAt)}</span></c:when>
            <c:when test="${l.open}"><details class="resolve"><summary>Resolve</summary><form method="post" action="<c:url value='/settlements/${file.id()}/lines/${l.id}/resolve'/>"><sec:csrfInput/><label class="sr-only" for="note${l.id}">Note for <c:out value="${l.externalOrderNo}"/></label><input class="input" id="note${l.id}" name="note" maxlength="250" required placeholder="What was the reason?"><button class="button small-button">Save note</button></form></details></c:when>
            <c:otherwise><span class="soft">Nothing to do</span></c:otherwise>
          </c:choose></div></td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
