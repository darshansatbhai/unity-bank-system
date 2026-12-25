<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Transaction History" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Transaction History &amp; Statements</h1>
    <p class="page-subtitle">Filter by account, date range, transaction type, or keyword and export statements.</p>
  </div>
  <div class="page-actions">
    <button type="button" class="btn btn-secondary" data-export-csv="custTxnTable" data-filename="unitybank-transactions.csv"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-download"/></svg>Export CSV</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/statement-pdf?accountId=${selectedAccountId > 0 ? selectedAccountId : ''}&amp;from=${fn:escapeXml(param.from)}&amp;to=${fn:escapeXml(param.to)}"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-file"/></svg>Statement PDF</a>
    <button type="button" class="btn btn-secondary" data-print-page><svg class="icon icon-sm" aria-hidden="true"><use href="#i-printer"/></svg>Print</button>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/transactions">
    <div class="search-bar">
      <div class="field">
        <label for="keyword">Keyword</label>
        <input id="keyword" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="Reference or description">
      </div>
      <div class="field">
        <label for="accountId">Account</label>
        <select id="accountId" name="accountId">
          <option value="">All accounts</option>
          <c:forEach items="${accounts}" var="a">
            <option value="${a.accountId}" ${selectedAccountId == a.accountId ? 'selected' : ''}><c:out value="${a.accountNumber}"/> (<c:out value="${a.accountType}"/>)</option>
          </c:forEach>
        </select>
      </div>
      <div class="field">
        <label for="type">Transaction type</label>
        <select id="type" name="type">
          <option value="">All types</option>
          <option value="DEPOSIT" ${selectedType == 'DEPOSIT' ? 'selected' : ''}>Deposit</option>
          <option value="WITHDRAWAL" ${selectedType == 'WITHDRAWAL' ? 'selected' : ''}>Withdrawal</option>
          <option value="TRANSFER_DEBIT" ${selectedType == 'TRANSFER_DEBIT' ? 'selected' : ''}>Transfer Debit</option>
          <option value="TRANSFER_CREDIT" ${selectedType == 'TRANSFER_CREDIT' ? 'selected' : ''}>Transfer Credit</option>
        </select>
      </div>
      <div class="field">
        <label for="from">From date</label>
        <input id="from" type="date" name="from" value="<c:out value='${param.from}'/>">
      </div>
      <div class="field">
        <label for="to">To date</label>
        <input id="to" type="date" name="to" value="<c:out value='${param.to}'/>">
      </div>
      <button class="btn btn-primary" type="submit">Apply filter</button>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/transactions">Reset</a>
    </div>
    <div class="chip-row no-print">
      <button type="button" class="chip-btn" data-date-preset="7d">Last 7 days</button>
      <button type="button" class="chip-btn" data-date-preset="30d">Last 30 days</button>
      <button type="button" class="chip-btn" data-date-preset="month">This month</button>
      <c:if test="${selectedAccountId > 0}">
        <a class="chip-btn" href="${pageContext.request.contextPath}/transactions?accountId=${selectedAccountId}&amp;mode=mini">Mini Statement (5)</a>
      </c:if>
    </div>
  </form>

  <c:if test="${not empty transactions}">
    <div class="summary-strip" style="margin-top: 16px;">
      <div class="summary-item"><div class="detail-label">Entries</div><div class="detail-value"><c:out value="${fn:length(transactions)}"/></div></div>
      <div class="summary-item"><div class="detail-label">Total Credits</div><div class="detail-value text-green">+₹ <fmt:formatNumber value="${totalCredits}" minFractionDigits="2" maxFractionDigits="2"/></div></div>
      <div class="summary-item"><div class="detail-label">Total Debits</div><div class="detail-value text-red">-₹ <fmt:formatNumber value="${totalDebits}" minFractionDigits="2" maxFractionDigits="2"/></div></div>
      <div class="summary-item"><div class="detail-label">Net Flow</div><div class="detail-value">₹ <fmt:formatNumber value="${netFlow}" minFractionDigits="2" maxFractionDigits="2"/></div></div>
    </div>
  </c:if>

  <div class="card-head" style="margin-top: 16px;">
    <h2 class="card-title"><c:out value="${resultTitle}" default="Recent transactions"/></h2>
  </div>
  <div class="table-wrap">
    <table id="custTxnTable" data-csv-skip-last="true">
      <thead><tr><th>Reference</th><th>Account</th><th>Type</th><th class="num">Amount</th><th class="num">Balance After</th><th>Date</th><th>Description</th><th>Receipt</th></tr></thead>
      <tbody>
        <c:forEach items="${transactions}" var="t">
          <c:set var="isCredit" value="${t.transactionType == 'DEPOSIT' || t.transactionType == 'TRANSFER_CREDIT'}"/>
          <tr>
            <td class="mono"><c:out value="${t.referenceNumber}"/></td>
            <td class="mono"><c:out value="${t.accountNumber}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(t.transactionType)}"><c:out value="${fn:replace(t.transactionType, '_', ' ')}"/></span></td>
            <td class="num ${isCredit ? 'text-green' : 'text-red'}">${isCredit ? '+' : '-'}₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td class="num">₹ <fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><fmt:formatDate value="${t.transactionDate}" pattern="dd MMM yyyy, HH:mm"/></td>
            <td><c:out value="${t.description}" default="—"/></td>
            <td><a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/receipt?ref=${t.referenceNumber}">PDF</a></td>
          </tr>
        </c:forEach>
        <c:if test="${empty transactions}"><tr><td colspan="8" class="empty-state">No transactions available for this filter.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
