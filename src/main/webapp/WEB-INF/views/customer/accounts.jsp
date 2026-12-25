<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="My Accounts" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">My Accounts</h1>
    <p class="page-subtitle">Manage your savings and current accounts, inspect interest yields, or open a new account.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/requests">Freeze / Closure Requests</a>
  </div>
</div>

<c:if test="${not empty accounts}">
  <div class="card">
    <div class="card-head">
      <h2 class="card-title">Account Portfolio</h2>
      <span class="badge"><c:out value="${fn:length(accounts)}"/> account(s)</span>
    </div>
    <div class="account-cards-grid">
      <c:forEach items="${accounts}" var="a">
        <c:set var="cardClass" value="${a.status == 'ACTIVE' ? (a.accountType == 'SAVINGS' ? 'is-savings' : 'is-current') : 'is-inactive'}"/>
        <div class="acct-card ${cardClass}">
          <div class="acct-top">
            <span class="acct-type"><c:out value="${a.accountType}"/> ACCOUNT</span>
            <span class="badge badge-${fn:toLowerCase(a.status)}"><c:out value="${a.status}"/></span>
          </div>
          <div>
            <div class="acct-bal-label">Account Number</div>
            <div class="acct-num-row">
              <c:set var="len" value="${fn:length(a.accountNumber)}"/>
              <span class="acct-num" id="acctNum${a.accountId}" data-full="${a.accountNumber}" data-masked="••••••••${fn:substring(a.accountNumber, len - 4, len)}" data-revealed="false">••••••••<c:out value="${fn:substring(a.accountNumber, len - 4, len)}"/></span>
              <button type="button" class="icon-btn" data-mask-toggle="acctNum${a.accountId}" title="Show full number" aria-label="Show full number"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-eye"/></svg></button>
              <button type="button" class="icon-btn" data-copy="${a.accountNumber}" title="Copy account number" aria-label="Copy account number"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-copy"/></svg></button>
            </div>
          </div>
          <div>
            <div class="acct-bal-label">Available Balance</div>
            <div class="acct-bal">₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></div>
          </div>
          <div class="acct-meta">
            <span>Opened <fmt:formatDate value="${a.openedDate}" pattern="dd MMM yyyy"/> &middot; <c:out value="${a.interestRate}"/>% p.a.</span>
            <div class="acct-links">
              <a href="${pageContext.request.contextPath}/accounts?id=${a.accountId}">Details</a>
              <a href="${pageContext.request.contextPath}/transactions?accountId=${a.accountId}">Ledger</a>
            </div>
          </div>
        </div>
      </c:forEach>
    </div>
  </div>
</c:if>

<div class="card">
  <h2 class="card-title">All Accounts Summary</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Account Number</th><th>Type</th><th>Interest Rate</th><th>Opened Date</th><th class="num">Balance</th><th>Status</th><th>Action</th></tr></thead>
      <tbody>
        <c:forEach items="${accounts}" var="a">
          <tr>
            <td class="mono"><strong><c:out value="${a.accountNumber}"/></strong></td>
            <td><c:out value="${a.accountType}"/></td>
            <td><c:out value="${a.interestRate}"/>% p.a.</td>
            <td><fmt:formatDate value="${a.openedDate}" pattern="dd MMM yyyy"/></td>
            <td class="num">₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><span class="badge badge-${fn:toLowerCase(a.status)}"><c:out value="${a.status}"/></span></td>
            <td><a class="btn btn-secondary" href="${pageContext.request.contextPath}/accounts?id=${a.accountId}">Details</a></td>
          </tr>
        </c:forEach>
        <c:if test="${empty accounts}"><tr><td colspan="7" class="empty-state">No accounts found yet.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <h2 class="card-title">Open a New Account</h2>
    <p class="card-note">Savings accounts earn 4.00% annual interest. New accounts are activated after quick admin review (maximum 5 open accounts per customer).</p>
    <form method="post" action="${pageContext.request.contextPath}/accounts">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="open">
      <div class="field">
        <label for="accountType">Account type</label>
        <select id="accountType" name="accountType" required>
          <option value="">Select account type</option>
          <option value="SAVINGS">Savings Account (4.00% interest p.a.)</option>
          <option value="SALARY">Salary Account (3.50% interest p.a.)</option>
          <option value="SENIOR_SAVINGS">Senior Citizen Savings (5.50% interest p.a.)</option>
          <option value="CURRENT">Current Account (higher daily limits)</option>
        </select>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Submit account request</button></div>
    </form>
  </div>

  <div class="card">
    <h2 class="card-title">Savings Interest Projector</h2>
    <p class="card-note">Estimate simple interest on a Savings account at 4.00% p.a. or verify an exact projection on the server.</p>
    <form method="post" action="${pageContext.request.contextPath}/accounts">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="interest">
      <div class="form-grid">
        <div class="field">
          <label for="savCalcAccount">Savings account</label>
          <select id="savCalcAccount" name="accountId" required>
            <option value="">Select savings account</option>
            <c:forEach items="${accounts}" var="a">
              <c:if test="${a.accountType == 'SAVINGS'}">
                <option value="${a.accountId}" data-balance="${a.balance}" ${interestAccountId == a.accountId ? 'selected' : ''}><c:out value="${a.accountNumber}"/> (₹<c:out value="${a.balance}"/>)</option>
              </c:if>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="savCalcMonths">Duration (months, 1–120)</label>
          <input id="savCalcMonths" type="number" name="months" min="1" max="120" value="${not empty interestMonths ? interestMonths : 12}" required>
        </div>
        <div class="field span-2">
          <label for="savCalcPrincipal">Preview amount (₹, auto-filled from account)</label>
          <input id="savCalcPrincipal" type="number" min="0" step="0.01" placeholder="Select account or enter amount">
        </div>
      </div>
      <div class="preview-box">
        <div class="preview-row"><span>Live estimated interest (4.00% p.a.)</span><strong id="savCalcInterest" class="text-green">—</strong></div>
        <div class="preview-row"><span>Projected balance at maturity</span><strong id="savCalcMaturity">—</strong></div>
      </div>
      <div class="form-actions"><button class="btn btn-secondary" type="submit">Verify on server</button></div>
    </form>
    <c:if test="${not empty interestAmount}">
      <div class="alert alert-success" role="status"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span>Server calculation for <c:out value="${interestMonths}"/> month(s): <strong>₹ <fmt:formatNumber value="${interestAmount}" minFractionDigits="2" maxFractionDigits="2"/></strong> interest earned.</span></div>
    </c:if>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
