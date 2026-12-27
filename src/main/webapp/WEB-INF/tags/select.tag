<%@ tag body-content="scriptless" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Label, drop-down and error. The body holds t:option tags. --%>
<%@ attribute name="path" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="placeholder" %>
<spring:bind path="${path}">
  <c:set var="selectedValue" value="${status.displayValue}" scope="request"/>
  <c:set var="invalid" value="${status.error}"/>
</spring:bind>
<div class="field">
  <label for="${path}"><c:out value="${label}"/></label>
  <select id="${path}" name="${path}" class="input ${invalid ? 'invalid' : ''}" aria-describedby="${path}.errors">
    <c:if test="${not empty placeholder}"><option value=""><c:out value="${placeholder}"/></option></c:if>
    <jsp:doBody/>
  </select>
  <form:errors path="${path}" cssClass="field-error"/>
</div>
