<%@ tag body-content="scriptless" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="f" uri="http://sellerops.com/format" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- The frame of every page: menu, title, messages and content. --%>
<%@ attribute name="title" required="true" %>
<%@ attribute name="nav" %>
<%@ attribute name="text" %>
<%@ attribute name="backUrl" %>
<%@ attribute name="backLabel" %>
<%@ attribute name="actions" fragment="true" %>
<!DOCTYPE html>
<html lang="en-IN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${title}"/> · SellerOps</title>
  <link rel="icon" type="image/svg+xml" href="<c:url value='/static/favicon.svg'/>">
  <link rel="stylesheet" href="<c:url value='/static/app.css'/>">
  <script src="<c:url value='/static/theme.js'/>"></script>
  <script src="<c:url value='/static/app.js'/>" defer></script>
  <script src="<c:url value='/static/charts.js'/>" defer></script>
</head>
<body>
<a class="skip-link" href="#content">Skip to content</a>
<div class="shell">
  <header class="topbar">
    <a class="brand" href="<c:url value='/'/>"><img src="<c:url value='/static/favicon.svg'/>" alt="">SellerOps</a>
    <button class="rail-button" type="button" data-menu-toggle aria-controls="menu" aria-expanded="false"><t:icon name="menu"/><span class="sr-only">Menu</span></button>
  </header>
  <button class="rail-shade" type="button" hidden tabindex="-1" aria-label="Close the menu"></button>
  <aside class="rail" id="menu">
    <a class="brand" href="<c:url value='/'/>"><img src="<c:url value='/static/favicon.svg'/>" alt="">SellerOps</a>
    <sec:authorize access="isAuthenticated()">
    <nav aria-label="Main">
      <div class="rail-group">
        <t:navLink href="/dashboard" icon="grid" label="Dashboard" current="${nav}"/>
        <t:navLink href="/orders" icon="bag" label="Orders" current="${nav}"/>
        <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE','FINANCE')"><t:navLink href="/returns" icon="undo" label="Returns" current="${nav}"/></sec:authorize>
      </div>
      <div class="rail-group">
        <p class="rail-title">Stock</p>
        <t:navLink href="/products" icon="box" label="Products" current="${nav}"/>
        <t:navLink href="/stock" icon="layers" label="Batches" current="${nav}"/>
        <sec:authorize access="hasAnyRole('ADMIN','WAREHOUSE')"><t:navLink href="/stock/expired" icon="alert" label="Expired" current="${nav}"/></sec:authorize>
        <t:navLink href="/stock/movements" icon="swap" label="Movements" current="${nav}"/>
      </div>
      <sec:authorize access="hasAnyRole('ADMIN','PURCHASING','WAREHOUSE')">
      <div class="rail-group">
        <p class="rail-title">Buying</p>
        <t:navLink href="/purchase-orders" icon="truck" label="Purchase orders" current="${nav}"/>
        <sec:authorize access="hasAnyRole('ADMIN','PURCHASING')"><t:navLink href="/suppliers" icon="people" label="Suppliers" current="${nav}"/></sec:authorize>
      </div>
      </sec:authorize>
      <sec:authorize access="hasAnyRole('ADMIN','FINANCE')">
      <div class="rail-group">
        <p class="rail-title">Payouts</p>
        <t:navLink href="/settlements" icon="rupee" label="Settlements" current="${nav}"/>
        <t:navLink href="/settlements/missing" icon="clock" label="Missing payouts" current="${nav}"/>
      </div>
      </sec:authorize>
      <sec:authorize access="hasAnyRole('ADMIN','FINANCE','PURCHASING')">
      <div class="rail-group">
        <p class="rail-title">Reports</p>
        <sec:authorize access="hasAnyRole('ADMIN','FINANCE')">
        <t:navLink href="/reports/profit" icon="chart" label="Profit" current="${nav}"/>
        <t:navLink href="/reports/expiry" icon="calendar" label="Expiry" current="${nav}"/>
        </sec:authorize>
        <t:navLink href="/reports/slow-stock" icon="slow" label="Slow stock" current="${nav}"/>
        <t:navLink href="/reports/low-stock" icon="down" label="Low stock" current="${nav}"/>
      </div>
      </sec:authorize>
      <sec:authorize access="hasRole('ADMIN')">
      <div class="rail-group">
        <p class="rail-title">Settings</p>
        <t:navLink href="/admin/users" icon="user" label="Users" current="${nav}"/>
        <t:navLink href="/admin/warehouses" icon="store" label="Warehouses" current="${nav}"/>
        <t:navLink href="/admin/fee-rules" icon="percent" label="Fee rules" current="${nav}"/>
        <t:navLink href="/admin/audit" icon="list" label="Audit log" current="${nav}"/>
      </div>
      </sec:authorize>
    </nav>
    <div class="rail-user">
      <div><strong><sec:authentication property="principal.fullName"/></strong><span><sec:authentication property="principal.role" var="role" scope="page"/>${f:label(role)}</span></div>
      <div class="rail-tools">
        <form method="post" action="<c:url value='/logout'/>"><sec:csrfInput/><button class="rail-button"><t:icon name="logout"/>Log out</button></form>
        <button class="rail-button square" type="button" data-theme-toggle><t:icon name="moon"/><span class="sr-only">Switch between light and dark</span></button>
      </div>
    </div>
    </sec:authorize>
  </aside>
  <main class="main" id="content" tabindex="-1">
    <div class="page">
      <div class="page-head">
        <div>
          <c:if test="${not empty backUrl}"><a class="back" href="<c:url value='${backUrl}'/>"><t:icon name="left"/><c:out value="${backLabel}"/></a></c:if>
          <h1><c:out value="${title}"/></h1>
          <c:if test="${not empty text}"><p><c:out value="${text}"/></p></c:if>
        </div>
        <c:if test="${not empty actions}"><div class="actions"><jsp:invoke fragment="actions"/></div></c:if>
      </div>
      <c:if test="${not empty success}"><p class="message good" role="status"><t:icon name="check"/><c:out value="${success}"/></p></c:if>
      <c:if test="${not empty info}"><p class="message" role="status"><t:icon name="info"/><c:out value="${info}"/></p></c:if>
      <c:if test="${not empty error}"><p class="message bad" role="alert"><t:icon name="alert"/><c:out value="${error}"/></p></c:if>
      <jsp:doBody/>
    </div>
  </main>
</div>
<dialog class="dialog" id="confirm" aria-labelledby="confirm-title">
  <h2 id="confirm-title"></h2>
  <p></p>
  <div class="actions"><button class="button" type="button" data-no>Go back</button><button class="button primary" type="button" data-yes></button></div>
</dialog>
</body>
</html>
