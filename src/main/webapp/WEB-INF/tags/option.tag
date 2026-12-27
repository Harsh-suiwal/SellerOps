<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- One choice inside t:select. --%>
<%@ attribute name="value" required="true" %>
<%@ attribute name="label" required="true" %>
<option value="<c:out value='${value}'/>"<c:if test="${value == selectedValue}"> selected</c:if>><c:out value="${label}"/></option>
