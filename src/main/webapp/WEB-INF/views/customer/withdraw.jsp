<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Withdraw Money" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Withdraw Money</h1>
    <p class="page-subtitle">Withdraw securely from your active account with PIN verification.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/limits">View daily limits</a>
  </div>
</div>

<div class="card card-form">
  <form method="post" action="${pageContext.request.contextPath}/withdraw" data-tx-preview="withdraw" data-submit-lock="Processing withdrawal…">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <input type="hidden" name="formToken" value="${formToken}">
    <div class="field">
      <label for="accountId">From account</label>
      <select id="accountId" name="accountId" required>
        <option value="">Select active account</option>
        <c:forEach items="${accounts}" var="a">
          <option value="${a.accountId}" data-balance="${a.balance}" data-limit="${remainingWithdraw[a.accountId]}"><c:out value="${a.accountNumber}"/> &middot; <c:out value="${a.accountType}"/> &middot; ₹<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option>
        </c:forEach>
      </select>
    </div>
    <div class="form-grid">
      <div class="field">
        <label for="amount">Amount (₹)</label>
        <input id="amount" type="number" name="amount" min="1" step="0.01" required placeholder="Enter amount">
        <div class="chip-row">
          <button type="button" class="chip-btn" data-amount-chip="500">+₹500</button>
          <button type="button" class="chip-btn" data-amount-chip="1000">+₹1,000</button>
          <button type="button" class="chip-btn" data-amount-chip="5000">+₹5,000</button>
        </div>
      </div>
      <div class="field">
        <label for="pin">Transaction PIN</label>
        <div class="input-group">
          <input id="pin" type="password" name="pin" inputmode="numeric" maxlength="4" required placeholder="4-digit PIN" autocomplete="off">
          <button type="button" class="input-toggle" data-toggle-password="pin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
        </div>
      </div>
    </div>
    <div class="preview-box">
      <div class="preview-row"><span>Available balance</span><strong id="pvBalance">Select an account</strong></div>
      <div class="preview-row"><span>Remaining daily withdrawal limit</span><strong id="pvLimit">—</strong></div>
      <div class="preview-row"><span>Projected balance after withdrawal</span><strong id="pvAfter">—</strong></div>
    </div>
    <div id="pvWarn" class="alert alert-error" style="display:none;" role="alert"></div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Withdraw securely</button></div>
  </form>
</div>

<jsp:include page="../common/end.jspf"/>
