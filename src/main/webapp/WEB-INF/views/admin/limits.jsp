<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Limits Configuration" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Transaction Limits Configuration</h1>
    <p class="page-subtitle">Configure per-transaction and daily withdrawal/transfer ceilings by account type.</p>
  </div>
</div>

<div class="grid-2">
  <c:forEach items="${limits}" var="l">
    <div class="card">
      <div class="card-head">
        <h2 class="card-title"><c:out value="${l.accountType}"/> Account Policy</h2>
        <span class="badge badge-gold">Active Policy</span>
      </div>
      <form method="post" action="${pageContext.request.contextPath}/admin/limits" data-confirm="Update ${l.accountType} transaction limits?">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="accountType" value="${l.accountType}">
        <div class="field">
          <label for="perTxn_${l.accountType}">Per-transaction limit (₹)</label>
          <input id="perTxn_${l.accountType}" type="number" name="perTransactionLimit" min="1" step="0.01" value="${l.perTransactionLimit}" required>
        </div>
        <div class="field">
          <label for="dailyW_${l.accountType}">Daily withdrawal limit (₹)</label>
          <input id="dailyW_${l.accountType}" type="number" name="dailyWithdrawLimit" min="1" step="0.01" value="${l.dailyWithdrawLimit}" required>
        </div>
        <div class="field">
          <label for="dailyT_${l.accountType}">Daily transfer limit (₹)</label>
          <input id="dailyT_${l.accountType}" type="number" name="dailyTransferLimit" min="1" step="0.01" value="${l.dailyTransferLimit}" required>
        </div>
        <div class="form-actions"><button class="btn btn-primary" type="submit">Save <c:out value="${l.accountType}"/> Limits</button></div>
      </form>
    </div>
  </c:forEach>
</div>

<jsp:include page="../common/end.jspf"/>
