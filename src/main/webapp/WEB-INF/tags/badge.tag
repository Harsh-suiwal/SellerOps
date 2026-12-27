<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- A status with an icon and a word, so the meaning never depends on colour alone. --%>
<%@ attribute name="value" required="true" type="java.lang.Object" %>
<%@ attribute name="label" %>
<c:set var="tone" value="${f:tone(value)}"/>
<c:set var="icons" value="${tone == 'good' ? 'check' : tone == 'warn' or tone == 'bad' ? 'alert' : 'dot'}"/>
<span class="badge ${tone}"><t:icon name="${icons}"/><c:out value="${empty label ? f:label(value) : label}"/></span>
