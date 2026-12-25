<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Reset Password | Unity Bank</title>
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
      <h2>Forgot your password?</h2>
      <p>Enter your registered email to request a password reset.</p>
      <c:if test="${not empty successMessage}"><div class="alert alert-success" role="status"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span><c:out value="${successMessage}"/></span></div></c:if>
      <c:if test="${not empty errorMessage}"><div class="alert alert-error" role="alert"><svg class="icon" aria-hidden="true"><use href="#i-alert"/></svg><span><c:out value="${errorMessage}"/></span></div></c:if>
      <form method="post" action="${pageContext.request.contextPath}/forgot-password">
        <div class="field">
          <label for="email">Registered email</label>
          <input id="email" type="email" name="email" required placeholder="you@example.com">
        </div>
        <button class="btn btn-block" type="submit">Request reset link</button>
      </form>
      <c:if test="${not empty resetLink}">
        <div class="alert alert-success"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span>Development reset link: <a href="<c:out value='${resetLink}'/>">Open reset page</a></span></div>
      </c:if>
      <div class="auth-links"><a href="${pageContext.request.contextPath}/login">&larr; Back to sign in</a></div>
      <div class="auth-footer">Protected with secure session and encrypted password handling.</div>
    </div>
  </section>
</div>
<script src="${pageContext.request.contextPath}/js/app.js?v=20261225u3"></script>
<script src="${pageContext.request.contextPath}/js/pwa.js?v=20261225u4"></script>
</body>
</html>
