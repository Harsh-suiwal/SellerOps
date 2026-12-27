<t:page title="${heading}">
  <section class="card">
    <div class="empty">
      <t:icon name="alert"/>
      <strong>Error ${status}</strong>
      <p><c:out value="${message}"/></p>
      <div class="actions">
        <c:if test="${not empty backUrl}"><a class="button primary" href="<c:url value='${backUrl}'/>">Back to the record</a></c:if>
        <a class="button" href="<c:url value='/'/>">Go to my start page</a>
      </div>
    </div>
  </section>
</t:page>
