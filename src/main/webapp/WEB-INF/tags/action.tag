<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- One button that sends a POST. With confirm, a dialog asks first. --%>
<%@ attribute name="url" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="icon" %>
<%@ attribute name="style" %>
<%@ attribute name="confirm" %>
<form method="post" action="<c:url value='${url}'/>"<c:if test="${not empty confirm}"> data-confirm="<c:out value='${confirm}'/>" data-confirm-title="<c:out value='${label}'/>"</c:if>>
  <sec:csrfInput/>
  <button type="submit" class="button ${style}"><c:if test="${not empty icon}"><t:icon name="${icon}"/></c:if><c:out value="${label}"/></button>
</form>
