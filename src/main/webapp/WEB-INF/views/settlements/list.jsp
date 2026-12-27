<t:page title="Settlements" nav="/settlements" text="Import a payout file. Each line is compared with the amount the marketplace owes.">
  <c:if test="${not empty importError}">
    <div class="message bad" role="alert"><t:icon name="alert"/><div><c:out value="${importError}"/><c:if test="${not empty rowErrors}"><ul><c:forEach items="${rowErrors}" var="e" end="49"><li><c:out value="${e}"/></li></c:forEach></ul></c:if></div></div>
  </c:if>
  <section class="card">
    <div class="card-head"><h2>Import a file</h2></div>
    <form class="card-body form" method="post" enctype="multipart/form-data" action="<c:url value='/settlements'/>">
      <sec:csrfInput/>
      <div class="form-grid">
        <div class="field"><label for="channel">Channel</label><select class="input" id="channel" name="channel" required><option value="">Choose a channel</option><c:forEach items="${channels}" var="c1"><option value="${c1}"<c:if test="${c1 == channel}"> selected</c:if>>${f:label(c1)}</option></c:forEach></select></div>
        <div class="field"><label for="file">CSV file</label><input class="input" id="file" name="file" type="file" accept=".csv,text/csv" required></div>
      </div>
      <p class="hint">UTF-8 CSV, at most 5 MB, with the header: external_order_no, return_no, line_type, gross, fees, net. If one row is wrong, nothing is imported.</p>
      <div><button class="button primary"><t:icon name="upload"/>Import file</button></div>
    </form>
  </section>
  <section class="card">
    <div class="card-head"><h2>Imported files</h2></div>
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No files yet" icon="rupee"/></c:when>
      <c:otherwise><div class="table-wrap"><table class="table cards">
        <thead><tr><th>File</th><th>Channel</th><th>Imported</th><th class="right">Lines</th><th>To resolve</th></tr></thead>
        <tbody><c:forEach items="${page.items()}" var="s"><tr>
          <td class="main-cell"><a href="<c:url value='/settlements/${s.id()}'/>"><c:out value="${s.fileName()}"/></a></td>
          <td data-label="Channel">${f:label(s.channel())}</td>
          <td data-label="Imported"><div class="nowrap">${f:dateTime(s.createdAt())}<span class="sub"><c:out value="${s.importedBy()}"/></span></div></td>
          <td data-label="Lines" class="right">${f:number(s.lineCount())}</td>
          <td data-label="To resolve"><c:choose><c:when test="${s.openCount() > 0}"><t:badge value="SOON" label="${s.openCount()} open"/></c:when><c:otherwise><t:badge value="MATCHED" label="All clear"/></c:otherwise></c:choose></td>
        </tr></c:forEach></tbody>
      </table></div></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
