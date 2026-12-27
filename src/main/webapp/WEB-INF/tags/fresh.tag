<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- Expiry date with the days left. --%>
<%@ attribute name="batch" required="true" type="com.sellerops.stock.BatchRow" %>
<span class="fresh ${batch.state()}"><t:icon name="${batch.state() == 'FRESH' ? 'check' : 'alert'}"/><c:choose>
  <c:when test="${batch.daysLeft() < 0}">Expired ${-batch.daysLeft()} days ago</c:when>
  <c:when test="${batch.daysLeft() == 0}">Expires today, can't be sold</c:when>
  <c:when test="${batch.daysLeft() == 1}">1 day left</c:when>
  <c:otherwise>${batch.daysLeft()} days left</c:otherwise>
</c:choose></span>
<span class="sub">${f:date(batch.expiryDate())}</span>
