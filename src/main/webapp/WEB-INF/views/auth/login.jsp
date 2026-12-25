<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Sign In | Unity Bank</title>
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
      <h2>Welcome back</h2>
      <p>Sign in to access your personal banking dashboard.</p>
      <c:if test="${not empty successMessage}"><div class="alert alert-success" role="status"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span><c:out value="${successMessage}"/></span></div></c:if>
      <c:if test="${not empty errorMessage}"><div class="alert alert-error" role="alert"><svg class="icon" aria-hidden="true"><use href="#i-alert"/></svg><span><c:out value="${errorMessage}"/></span></div></c:if>
      <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="field">
          <label for="email">Email address</label>
          <input id="email" type="email" name="email" required autocomplete="username" placeholder="you@example.com">
        </div>
        <div class="field">
          <label for="password">Password</label>
          <div class="input-group">
            <input id="password" type="password" name="password" required autocomplete="current-password" placeholder="Enter your password">
            <button type="button" class="input-toggle" data-toggle-password="password" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
          </div>
        </div>
        <button class="btn btn-primary btn-block" type="submit">Sign in</button>
      </form>
      <div class="auth-links">
        <a href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a>
        <a href="${pageContext.request.contextPath}/register">Create account</a>
      </div>
      <div class="demo-box">
        <div class="demo-box-title">Quick demo sign-in (PIN: 1234 — Academic Demo Only)</div>
        <div>Select a synthetic customer to pre-fill credentials:</div>
        <div class="demo-btns">
          <button type="button" class="btn btn-sm btn-gold" data-demo-fill data-user-field="email" data-pass-field="password" data-user="customer@unitybank.demo" data-pass="Customer@123">Aarav (Demo Customer)</button>
          <button type="button" class="btn btn-sm btn-gold" data-demo-fill data-user-field="email" data-pass-field="password" data-user="rahul@example.com" data-pass="Customer@123">Rahul Sharma</button>
          <button type="button" class="btn btn-sm btn-gold" data-demo-fill data-user-field="email" data-pass-field="password" data-user="priya@example.com" data-pass="Customer@123">Priya Patel</button>
        </div>
      </div>
      <div class="auth-links center"><a href="${pageContext.request.contextPath}/admin/login">Manager / Administrator sign in</a> &nbsp;&middot;&nbsp; <a href="${pageContext.request.contextPath}/home">Public website</a></div>
      <div class="auth-footer">Protected with BCrypt encryption and CSRF session guards.</div>
    </div>
  </section>
</div>
<script src="${pageContext.request.contextPath}/js/app.js?v=20261225u3"></script>
<script src="${pageContext.request.contextPath}/js/pwa.js?v=20261225u4"></script>
</body>
</html>
