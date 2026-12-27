<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ attribute name="path" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="hint" %>
<div class="check">
  <form:checkbox path="${path}" id="${path}"/>
  <div><label for="${path}"><c:out value="${label}"/></label><c:if test="${not empty hint}"><br><span class="hint"><c:out value="${hint}"/></span></c:if></div>
</div>
