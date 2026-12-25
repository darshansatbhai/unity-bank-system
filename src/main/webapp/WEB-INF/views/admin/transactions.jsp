<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Transaction Monitor" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Transaction Monitor</h1>
    <p class="page-subtitle">Monitor and export transaction activity across all customer accounts.</p>
  </div>
  <div class="page-actions">
    <button type="button" class="btn btn-secondary" data-export-csv="adminTxnTable" data-filename="unitybank-admin-transactions.csv"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-download"/></svg>Export CSV</button>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/admin/transactions" class="search-bar">
    <div class="field">
      <label for="keyword">Search</label>
      <input id="keyword" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="Reference, account number or description">
    </div>
    <div class="field">
      <label for="type">Type</label>
      <select id="type" name="type">
        <option value="">All types</option>
        <option value="DEPOSIT" ${selectedType == 'DEPOSIT' ? 'selected' : ''}>Deposit</option>
        <option value="WITHDRAWAL" ${selectedType == 'WITHDRAWAL' ? 'selected' : ''}>Withdrawal</option>
        <option value="TRANSFER_DEBIT" ${selectedType == 'TRANSFER_DEBIT' ? 'selected' : ''}>Transfer Debit</option>
        <option value="TRANSFER_CREDIT" ${selectedType == 'TRANSFER_CREDIT' ? 'selected' : ''}>Transfer Credit</option>
      </select>
    </div>
    <div class="field">
      <label for="limit">Rows</label>
      <select id="limit" name="limit">
        <option value="50" ${selectedLimit == 50 ? 'selected' : ''}>50</option>
        <option value="100" ${selectedLimit == 100 ? 'selected' : ''}>100</option>
        <option value="200" ${selectedLimit == 200 ? 'selected' : ''}>200</option>
        <option value="250" ${selectedLimit == 250 ? 'selected' : ''}>250</option>
      </select>
    </div>
    <button class="btn btn-primary" type="submit">Apply</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/transactions">Reset</a>
  </form>

  <div class="table-wrap">
    <table id="adminTxnTable">
      <thead><tr><th>Reference</th><th>Account</th><th>Other Account</th><th>Type</th><th class="num">Amount</th><th class="num">Balance After</th><th>Date</th><th>Description</th></tr></thead>
      <tbody>
        <c:forEach items="${transactions}" var="t">
          <c:set var="isCredit" value="${t.transactionType == 'DEPOSIT' || t.transactionType == 'TRANSFER_CREDIT'}"/>
          <tr>
            <td class="mono"><strong><c:out value="${t.referenceNumber}"/></strong></td>
            <td class="mono"><c:out value="${t.accountNumber}"/></td>
            <td class="mono"><c:out value="${empty t.relatedAccountNumber ? '—' : t.relatedAccountNumber}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(t.transactionType)}"><c:out value="${fn:replace(t.transactionType, '_', ' ')}"/></span></td>
            <td class="num ${isCredit ? 'text-green' : 'text-red'}">${isCredit ? '+' : '-'}₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td class="num">₹ <fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><fmt:formatDate value="${t.transactionDate}" pattern="dd MMM yyyy, HH:mm"/></td>
            <td><c:out value="${t.description}" default="—"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty transactions}"><tr><td colspan="8" class="empty-state">No transactions available.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
