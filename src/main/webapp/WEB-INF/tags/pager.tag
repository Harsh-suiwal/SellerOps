<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- Previous and next links. They keep the filters that are in the address. --%>
<%@ attribute name="page" required="true" type="com.sellerops.common.PageResult" %>
<c:if test="${page.total() > 0}">
  <nav class="pager" aria-label="Pages">
    <span class="soft small">${f:number(page.total())} in total<c:if test="${page.pageCount() > 1}">, page ${page.page()} of ${page.pageCount()}</c:if></span>
    <span class="pager-links">
      <c:if test="${page.page() > 1}">
        <c:url var="previous" value=""><c:param name="page" value="${page.page() - 1}"/><c:forEach items="${param}" var="p"><c:if test="${p.key != 'page' and p.key != '_csrf'}"><c:param name="${p.key}" value="${p.value}"/></c:if></c:forEach></c:url>
        <a class="button small-button" rel="prev" href="<c:out value='${previous}'/>"><t:icon name="left"/>Previous</a>
      </c:if>
      <c:if test="${page.page() < page.pageCount()}">
        <c:url var="next" value=""><c:param name="page" value="${page.page() + 1}"/><c:forEach items="${param}" var="p"><c:if test="${p.key != 'page' and p.key != '_csrf'}"><c:param name="${p.key}" value="${p.value}"/></c:if></c:forEach></c:url>
        <a class="button small-button" rel="next" href="<c:out value='${next}'/>">Next<t:icon name="right"/></a>
      </c:if>
    </span>
  </nav>
</c:if>
