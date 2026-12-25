<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Create Account | Unity Bank</title>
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
      <h2>Open your Unity Bank account</h2>
      <p>Complete the details below to get started with secure banking.</p>
      <c:if test="${not empty successMessage}"><div class="alert alert-success" role="status"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span><c:out value="${successMessage}"/></span></div></c:if>
      <c:if test="${not empty errorMessage}"><div class="alert alert-error" role="alert"><svg class="icon" aria-hidden="true"><use href="#i-alert"/></svg><span><c:out value="${errorMessage}"/></span></div></c:if>
      <form method="post" action="${pageContext.request.contextPath}/register">
        <div class="field">
          <label for="fullName">Full name</label>
          <input id="fullName" name="fullName" required maxlength="100" placeholder="Your full name">
        </div>
        <div class="form-grid">
          <div class="field">
            <label for="email">Email</label>
            <input id="email" type="email" name="email" required placeholder="you@example.com">
          </div>
          <div class="field">
            <label for="mobile">Mobile number</label>
            <input id="mobile" name="mobile" required placeholder="10-digit mobile">
          </div>
          <div class="field">
            <label for="dateOfBirth">Date of birth</label>
            <input id="dateOfBirth" type="date" name="dateOfBirth" required>
          </div>
          <div class="field">
            <label for="pin">Transaction PIN (4 digits)</label>
            <div class="input-group">
              <input id="pin" type="password" name="pin" inputmode="numeric" maxlength="4" required autocomplete="off" placeholder="4 digits">
              <button type="button" class="input-toggle" data-toggle-password="pin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
            </div>
          </div>
          <div class="field">
            <label for="confirmPin">Confirm PIN</label>
            <div class="input-group">
              <input id="confirmPin" type="password" name="confirmPin" inputmode="numeric" maxlength="4" required autocomplete="off" placeholder="Re-enter PIN">
              <button type="button" class="input-toggle" data-toggle-password="confirmPin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
            </div>
          </div>
        </div>
        <div class="field">
          <label for="address">Address</label>
          <textarea id="address" name="address" required placeholder="Your residential address"></textarea>
        </div>
        <div class="form-grid">
          <div class="field">
            <label for="password">Password</label>
            <div class="input-group">
              <input id="password" type="password" name="password" minlength="8" required autocomplete="new-password" placeholder="Min. 8 chars">
              <button type="button" class="input-toggle" data-toggle-password="password" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
            </div>
            <div class="strength-meter" data-strength-for="password">
              <div class="strength-track"><div class="strength-fill"></div></div>
              <div class="strength-text">Enter at least 8 characters</div>
            </div>
          </div>
          <div class="field">
            <label for="confirmPassword">Confirm password</label>
            <div class="input-group">
              <input id="confirmPassword" type="password" name="confirmPassword" minlength="8" required autocomplete="new-password" placeholder="Re-enter password">
              <button type="button" class="input-toggle" data-toggle-password="confirmPassword" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
            </div>
          </div>
        </div>
        <button class="btn btn-primary btn-block" type="submit">Create secure account</button>
      </form>
      <div class="auth-links"><a href="${pageContext.request.contextPath}/login">Already registered? Sign in</a></div>
      <div class="auth-footer">Protected with BCrypt encryption and strict session controls.</div>
    </div>
  </section>
</div>
<script src="${pageContext.request.contextPath}/js/app.js?v=20261225u3"></script>
<script src="${pageContext.request.contextPath}/js/pwa.js?v=20261225u4"></script>
</body>
</html>
