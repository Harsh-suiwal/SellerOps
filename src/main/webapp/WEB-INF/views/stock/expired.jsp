<c:set var="canAdjust" value="${true}"/>
<sec:authorize access="hasRole('ADMIN')" var="canSeeCosts"/>
<t:page title="Expired stock" nav="/stock/expired" text="These units are never sold. Take them off the shelf, then write them off.">
  <section class="card">
    <c:choose>
      <c:when test="${empty page.items()}"><t:empty title="No expired stock" text="Nothing has to be written off today." icon="check"/></c:when>
      <c:otherwise><%@ include file="table.jspf" %></c:otherwise>
    </c:choose>
    <t:pager page="${page}"/>
  </section>
</t:page>
