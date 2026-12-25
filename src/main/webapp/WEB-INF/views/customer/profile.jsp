<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Profile &amp; Security" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Profile &amp; Security</h1>
    <p class="page-subtitle">Manage your personal details, login password, and 4-digit transaction PIN.</p>
  </div>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">Customer Identity Summary</h2>
    <span class="badge badge-${fn:toLowerCase(profile.status)}"><c:out value="${profile.status}"/></span>
  </div>
  <div class="detail-grid">
    <div><div class="detail-label">Customer ID</div><div class="detail-value">#<c:out value="${profile.userId}"/></div></div>
    <div><div class="detail-label">Email Address</div><div class="detail-value"><c:out value="${profile.email}"/></div></div>
    <div><div class="detail-label">Date of Birth</div><div class="detail-value"><fmt:formatDate value="${profile.dateOfBirth}" pattern="dd MMM yyyy"/></div></div>
    <div><div class="detail-label">Member Since</div><div class="detail-value"><fmt:formatDate value="${profile.createdAt}" pattern="dd MMM yyyy"/></div></div>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <h2 class="card-title">Personal Information</h2>
    <form method="post" action="${pageContext.request.contextPath}/profile">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="updateProfile">
      <div class="field">
        <label for="fullName">Full name</label>
        <input id="fullName" name="fullName" value="<c:out value='${profile.fullName}'/>" required>
      </div>
      <div class="field">
        <label for="address">Residential address</label>
        <textarea id="address" name="address" required><c:out value="${profile.address}"/></textarea>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Save profile</button></div>
    </form>
  </div>

  <div class="card">
    <h2 class="card-title">Update Mobile Number</h2>
    <p class="card-note">Keep your 10-digit mobile number current for account alerts and verification.</p>
    <form method="post" action="${pageContext.request.contextPath}/profile">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="changeMobile">
      <div class="field">
        <label for="mobile">Mobile number</label>
        <input id="mobile" name="mobile" value="<c:out value='${profile.mobile}'/>" required>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Update mobile</button></div>
    </form>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <h2 class="card-title">Change Login Password</h2>
    <form method="post" action="${pageContext.request.contextPath}/profile">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="changePassword">
      <div class="field">
        <label for="currentPassword">Current password</label>
        <div class="input-group">
          <input id="currentPassword" type="password" name="currentPassword" required autocomplete="current-password">
          <button type="button" class="input-toggle" data-toggle-password="currentPassword" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
      </div>
      <div class="field">
        <label for="newPassword">New password</label>
        <div class="input-group">
          <input id="newPassword" type="password" name="newPassword" minlength="8" required autocomplete="new-password">
          <button type="button" class="input-toggle" data-toggle-password="newPassword" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
        <div class="strength-meter" data-strength-for="newPassword">
          <div class="strength-track"><div class="strength-fill"></div></div>
          <div class="strength-text">Enter at least 8 characters</div>
        </div>
      </div>
      <div class="field">
        <label for="confirmPassword">Confirm new password</label>
        <div class="input-group">
          <input id="confirmPassword" type="password" name="confirmPassword" minlength="8" required autocomplete="new-password">
          <button type="button" class="input-toggle" data-toggle-password="confirmPassword" aria-label="Show password"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Update password</button></div>
    </form>
  </div>

  <div class="card">
    <h2 class="card-title">Change Transaction PIN</h2>
    <p class="card-note">Your 4-digit PIN authorizes all withdrawals and outgoing fund transfers.</p>
    <form method="post" action="${pageContext.request.contextPath}/profile">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="changePin">
      <div class="field">
        <label for="currentPin">Current PIN</label>
        <div class="input-group">
          <input id="currentPin" type="password" name="currentPin" maxlength="4" inputmode="numeric" required autocomplete="off">
          <button type="button" class="input-toggle" data-toggle-password="currentPin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
      </div>
      <div class="field">
        <label for="newPin">New PIN</label>
        <div class="input-group">
          <input id="newPin" type="password" name="newPin" maxlength="4" inputmode="numeric" required autocomplete="off">
          <button type="button" class="input-toggle" data-toggle-password="newPin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
      </div>
      <div class="field">
        <label for="confirmPin">Confirm PIN</label>
        <div class="input-group">
          <input id="confirmPin" type="password" name="confirmPin" maxlength="4" inputmode="numeric" required autocomplete="off">
          <button type="button" class="input-toggle" data-toggle-password="confirmPin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Change PIN</button></div>
    </form>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
