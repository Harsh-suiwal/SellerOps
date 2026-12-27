<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- Label, input, hint and error of one form field. --%>
<%@ attribute name="path" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="type" %>
<%@ attribute name="hint" %>
<%@ attribute name="optional" type="java.lang.Boolean" %>
<%@ attribute name="css" %>
<%@ attribute name="step" %>
<%@ attribute name="min" %>
<%@ attribute name="autocomplete" %>
<%@ attribute name="mark" %>
<div class="field ${css}">
  <form:label path="${path}"><c:out value="${label}"/><c:if test="${optional}"> <span class="optional">(optional)</span></c:if></form:label>
  <c:choose>
    <c:when test="${type == 'textarea'}"><form:textarea path="${path}" cssClass="input" cssErrorClass="input invalid" aria-describedby="${path}.errors"/></c:when>
    <c:when test="${type == 'password'}"><form:password path="${path}" cssClass="input" cssErrorClass="input invalid" autocomplete="new-password" aria-describedby="${path}.errors"/></c:when>
    <c:when test="${type == 'number'}">
      <c:choose>
        <c:when test="${mark == 'quantity'}"><form:input path="${path}" type="number" step="${empty step ? '1' : step}" min="${min}" cssClass="input" cssErrorClass="input invalid" data-quantity="true" aria-describedby="${path}.errors"/></c:when>
        <c:when test="${mark == 'cost'}"><form:input path="${path}" type="number" step="${empty step ? '1' : step}" min="${min}" cssClass="input" cssErrorClass="input invalid" data-cost="true" aria-describedby="${path}.errors"/></c:when>
        <c:otherwise><form:input path="${path}" type="number" step="${empty step ? '1' : step}" min="${min}" cssClass="input" cssErrorClass="input invalid" aria-describedby="${path}.errors"/></c:otherwise>
      </c:choose>
    </c:when>
    <c:otherwise><form:input path="${path}" type="${empty type ? 'text' : type}" cssClass="input" cssErrorClass="input invalid" autocomplete="${empty autocomplete ? 'off' : autocomplete}" aria-describedby="${path}.errors"/></c:otherwise>
  </c:choose>
  <c:if test="${not empty hint}"><span class="hint"><c:out value="${hint}"/></span></c:if>
  <form:errors path="${path}" cssClass="field-error"/>
</div>
