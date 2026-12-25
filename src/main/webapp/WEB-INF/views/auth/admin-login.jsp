<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Staff Sign In | Unity Bank</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=20261225u3">

<link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">
<link rel="apple-touch-icon" href="${pageContext.request.contextPath}/icons/apple-touch-icon.png">
<meta name="theme-color" content="#0c1b30">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Unity Bank">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/pwa.css?v=20261225u4">
</head>
<body>
<div class="auth-page">
  <jsp:include page="../common/auth-visual.jspf"/>
  <section class="auth-box-wrap">
    <div class="auth-box">
      <h2>Administrator access</h2>
      <p>Sign in to manage customers, accounts, loans, and banking operations.</p>
      <c:if test="${not empty successMessage}"><div class="alert alert-success" role="status"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span><c:out value="${successMessage}"/></span></div></c:if>
      <c:if test="${not empty errorMessage}"><div class="alert alert-error" role="alert"><svg class="icon" aria-hidden="true"><use href="#i-alert"/></svg><span><c:out value="${errorMessage}"/></span></div></c:if>
      <form method="post" action="${pageContext.request.contextPath}/admin/login">
        <div class="field">
          <label for="username">Username or Demo Email</label>
          <input id="username" name="username" required autocomplete="username" placeholder="admin@unitybank.demo">
        </div>
        <div class="field">
          <label for="password">Password</label>
          <div class="input-group">
            <input id="password" type="password" name="password" required autocomplete="current-password" placeholder="Enter password">
            <button type="button" class="input-toggle" data-toggle-password="password" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
          </div>
        </div>
        <button class="btn btn-primary btn-block" type="submit">Sign in securely</button>
      </form>
      <div class="demo-box">
        <div class="demo-box-title">Demo staff identities (Academic Demo Only)</div>
        <div class="demo-btns">
          <button type="button" class="btn btn-sm btn-gold" data-demo-fill data-user-field="username" data-pass-field="password" data-user="admin@unitybank.demo" data-pass="Admin@123">Admin</button>
          <button type="button" class="btn btn-sm btn-gold" data-demo-fill data-user-field="username" data-pass-field="password" data-user="manager@unitybank.demo" data-pass="Manager@123">Manager</button>
        </div>
      </div>
      <div class="auth-links"><a href="${pageContext.request.contextPath}/login">&larr; Customer sign in</a></div>
      <div class="auth-footer">All administrative actions are recorded in the audit log.</div>
    </div>
  </section>
</div>
<script src="${pageContext.request.contextPath}/js/app.js?v=20261225u3"></script>
<script src="${pageContext.request.contextPath}/js/pwa.js?v=20261225u4"></script>
</body>
</html>
