<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Deposit Money" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Deposit Money</h1>
    <p class="page-subtitle">Add funds instantly to one of your active accounts.</p>
  </div>
</div>

<c:if test="${empty accounts}">
  <div class="alert alert-error" role="alert" style="margin-bottom:16px;">
    <div><strong>No active account found.</strong> Only ACTIVE accounts can receive deposits. Open your starter Savings account now or wait for admin approval on a pending request.</div>
    <div style="margin-top:8px;"><a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/accounts">Go to My Accounts</a></div>
  </div>
</c:if>

<div class="card card-form">
  <form method="post" action="${pageContext.request.contextPath}/deposit" data-tx-preview="deposit" data-submit-lock="Processing deposit…">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <input type="hidden" name="formToken" value="${formToken}">
    <div class="field">
      <label for="accountId">Deposit to account</label>
      <select id="accountId" name="accountId" required>
        <option value="">Select active account</option>
        <c:forEach items="${accounts}" var="a">
          <option value="${a.accountId}" data-balance="${a.balance}" ${fn:length(accounts) == 1 ? 'selected' : ''}><c:out value="${a.accountNumber}"/> &middot; <c:out value="${a.accountType}"/> &middot; ₹<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option>
        </c:forEach>
      </select>
      <small class="muted">Only ACTIVE accounts are listed here. Pending accounts appear after approval.</small>
    </div>
    <div class="field">
      <label for="amount">Amount (₹)</label>
      <input id="amount" type="number" name="amount" min="1" step="0.01" required placeholder="Enter deposit amount">
      <div class="chip-row">
        <button type="button" class="chip-btn" data-amount-chip="500">+₹500</button>
        <button type="button" class="chip-btn" data-amount-chip="1000">+₹1,000</button>
        <button type="button" class="chip-btn" data-amount-chip="5000">+₹5,000</button>
        <button type="button" class="chip-btn" data-amount-chip="10000">+₹10,000</button>
      </div>
    </div>
    <div class="preview-box">
      <div class="preview-row"><span>Current balance</span><strong id="pvBalance">Select an account</strong></div>
      <div class="preview-row"><span>Projected balance after deposit</span><strong id="pvAfter" class="text-green">—</strong></div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Confirm deposit</button></div>
  </form>
</div>

<jsp:include page="../common/end.jspf"/>
