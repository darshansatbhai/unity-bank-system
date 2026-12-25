<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Account Details" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Account Details</h1>
    <p class="page-subtitle">Account overview, daily allowances, and recent activity.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/accounts">&larr; All accounts</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/statement-pdf?accountId=${account.accountId}"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-download"/></svg>PDF Statement</a>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/transactions?accountId=${account.accountId}">Full Ledger</a>
  </div>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">Account Overview</h2>
    <div class="page-actions">
      <button type="button" class="btn btn-sm btn-secondary" data-copy="${account.accountNumber}"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-copy"/></svg>Copy Number</button>
      <span class="badge badge-${fn:toLowerCase(account.status)}"><c:out value="${account.status}"/></span>
    </div>
  </div>
  <div class="detail-grid">
    <div><div class="detail-label">Account Number</div><div class="detail-value mono"><c:out value="${account.accountNumber}"/></div></div>
    <div><div class="detail-label">Account Type</div><div class="detail-value"><c:out value="${account.accountType}"/></div></div>
    <div><div class="detail-label">Available Balance</div><div class="detail-value text-green">₹ <fmt:formatNumber value="${account.balance}" minFractionDigits="2" maxFractionDigits="2"/></div></div>
    <div><div class="detail-label">Interest Rate</div><div class="detail-value"><c:out value="${account.interestRate}"/>% p.a.</div></div>
    <div><div class="detail-label">Opened Date</div><div class="detail-value"><fmt:formatDate value="${account.openedDate}" pattern="dd MMM yyyy"/></div></div>
  </div>
  <c:if test="${account.status == 'ACTIVE'}">
    <div class="detail-extra">
      <div class="form-actions">
        <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/deposit">Deposit</a>
        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/withdraw">Withdraw</a>
        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/transfer">Transfer</a>
        <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/requests">Freeze / Close</a>
      </div>
    </div>
  </c:if>
</div>

<c:if test="${not empty accountLimit}">
  <div class="card">
    <h2 class="card-title">Daily Transaction Allowances</h2>
    <div class="detail-grid">
      <div><div class="detail-label">Per-Transaction Limit</div><div class="detail-value">₹ <fmt:formatNumber value="${accountLimit.perTransactionLimit}" minFractionDigits="2" maxFractionDigits="2"/></div></div>
      <div>
        <div class="detail-label">Daily Withdrawal Remaining</div>
        <div class="detail-value">
          <c:choose><c:when test="${not empty remainingWithdraw}">₹ <fmt:formatNumber value="${remainingWithdraw}" minFractionDigits="2" maxFractionDigits="2"/></c:when><c:otherwise>—</c:otherwise></c:choose>
          <span class="muted"> / ₹ <fmt:formatNumber value="${accountLimit.dailyWithdrawLimit}" minFractionDigits="2" maxFractionDigits="2"/></span>
        </div>
      </div>
      <div>
        <div class="detail-label">Daily Transfer Remaining</div>
        <div class="detail-value">
          <c:choose><c:when test="${not empty remainingTransfer}">₹ <fmt:formatNumber value="${remainingTransfer}" minFractionDigits="2" maxFractionDigits="2"/></c:when><c:otherwise>—</c:otherwise></c:choose>
          <span class="muted"> / ₹ <fmt:formatNumber value="${accountLimit.dailyTransferLimit}" minFractionDigits="2" maxFractionDigits="2"/></span>
        </div>
      </div>
    </div>
  </div>
</c:if>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">Mini Statement (Latest 5)</h2>
    <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/transactions?accountId=${account.accountId}&mode=mini">Open in Ledger</a>
  </div>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Reference</th><th>Type</th><th class="num">Amount</th><th class="num">Balance After</th><th>Date</th><th>Description</th><th>Receipt</th></tr></thead>
      <tbody>
        <c:forEach items="${miniStatement}" var="t">
          <c:set var="isCredit" value="${t.transactionType == 'DEPOSIT' || t.transactionType == 'TRANSFER_CREDIT'}"/>
          <tr>
            <td class="mono"><c:out value="${t.referenceNumber}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(t.transactionType)}"><c:out value="${fn:replace(t.transactionType, '_', ' ')}"/></span></td>
            <td class="num ${isCredit ? 'text-green' : 'text-red'}">${isCredit ? '+' : '-'}₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td class="num">₹ <fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><fmt:formatDate value="${t.transactionDate}" pattern="dd MMM yyyy, HH:mm"/></td>
            <td><c:out value="${t.description}" default="—"/></td>
            <td><a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/receipt?ref=${t.referenceNumber}">PDF</a></td>
          </tr>
        </c:forEach>
        <c:if test="${empty miniStatement}"><tr><td colspan="7" class="empty-state">No recent transactions.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
