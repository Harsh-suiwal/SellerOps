<!DOCTYPE html>
<html lang="en-IN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Log in · SellerOps</title>
  <link rel="icon" type="image/svg+xml" href="<c:url value='/static/favicon.svg'/>">
  <link rel="stylesheet" href="<c:url value='/static/app.css'/>">
  <script src="<c:url value='/static/theme.js'/>"></script>
  <script src="<c:url value='/static/app.js'/>" defer></script>
</head>
<body>
<div class="login">
  <section class="login-story">
    <span class="brand"><img src="<c:url value='/static/favicon.svg'/>" alt="">SellerOps</span>
    <div>
      <h2>Sell the oldest batch first.</h2>
      <p>Track every batch by expiry date, reserve stock the moment an order arrives, and check each marketplace payout against what you are owed.</p>
    </div>
    <svg class="login-shelf" viewBox="0 0 520 190" aria-hidden="true">
      <g fill="#dc3c3d"><rect x="14" y="42" width="34" height="40" rx="3"/></g>
      <g fill="#f3c04b"><rect x="66" y="26" width="38" height="56" rx="3"/><rect x="110" y="42" width="38" height="40" rx="3"/><rect x="154" y="34" width="38" height="48" rx="3"/></g>
      <g fill="#3fc3ae"><rect x="216" y="30" width="44" height="52" rx="3"/><rect x="266" y="30" width="44" height="52" rx="3"/><rect x="316" y="46" width="44" height="36" rx="3"/><rect x="384" y="22" width="36" height="60" rx="3"/><rect x="426" y="22" width="36" height="60" rx="3"/><rect x="468" y="22" width="36" height="60" rx="3"/></g>
      <g fill="#2a5148"><rect x="14" y="122" width="44" height="46" rx="3"/><rect x="64" y="134" width="44" height="34" rx="3"/><rect x="132" y="112" width="36" height="56" rx="3"/><rect x="174" y="112" width="36" height="56" rx="3"/><rect x="236" y="128" width="50" height="40" rx="3"/><rect x="292" y="118" width="50" height="50" rx="3"/><rect x="368" y="126" width="40" height="42" rx="3"/><rect x="414" y="126" width="40" height="42" rx="3"/><rect x="460" y="138" width="40" height="30" rx="3"/></g>
      <path d="M0 85h520M0 171h520" stroke="#e9f2ee" stroke-width="6"/>
    </svg>
  </section>
  <main class="login-panel">
    <div class="login-box">
      <h1>Log in</h1>
      <c:if test="${param.error != null}"><p class="message bad" role="alert"><t:icon name="alert"/>The email or password is wrong, or the user is inactive.</p></c:if>
      <c:if test="${param.logout != null}"><p class="message good" role="status"><t:icon name="check"/>You are logged out.</p></c:if>
      <c:if test="${param.expired != null}"><p class="message" role="status"><t:icon name="info"/>Your account was changed. Please log in again.</p></c:if>
      <form class="form" method="post" action="<c:url value='/login'/>">
        <sec:csrfInput/>
        <div class="field"><label for="email">Email</label><input class="input" id="email" name="email" type="email" autocomplete="username" required autofocus></div>
        <div class="field"><label for="password">Password</label><input class="input" id="password" name="password" type="password" autocomplete="current-password" required></div>
        <button class="button primary wide">Log in</button>
      </form>
      <c:if test="${demo}">
        <div class="demo-logins">
          <p class="hint">Demo data is on. Log in as:</p>
          <div>
            <c:forEach items="admin,purchasing,warehouse,finance" var="name">
              <button class="button small-button" type="button" data-demo-email="${name}@sellerops.test" data-demo-password="Demo@1234">${f:label(name)}</button>
            </c:forEach>
          </div>
        </div>
      </c:if>
    </div>
  </main>
</div>
</body>
</html>
