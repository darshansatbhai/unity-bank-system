<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Transfer Funds" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Transfer Funds</h1>
    <p class="page-subtitle">Send money securely to a saved beneficiary or any active 12-digit Unity Bank account.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/beneficiaries">Manage payees</a>
  </div>
</div>

<div class="card card-form">
  <form method="post" action="${pageContext.request.contextPath}/transfer" data-tx-preview="transfer" data-submit-lock="Sending transfer…">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <input type="hidden" name="formToken" value="${formToken}">

    <div class="field">
      <label for="fromAccountId">From account</label>
      <select id="fromAccountId" name="fromAccountId" required>
        <option value="">Select active account</option>
        <c:forEach items="${accounts}" var="a">
          <option value="${a.accountId}" data-balance="${a.balance}" data-limit="${remainingTransfer[a.accountId]}"><c:out value="${a.accountNumber}"/> &middot; <c:out value="${a.accountType}"/> &middot; ₹<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option>
        </c:forEach>
      </select>
    </div>

    <c:if test="${not empty beneficiaries}">
      <div class="field">
        <label for="beneficiaryPicker">Quick-pick saved payee</label>
        <select id="beneficiaryPicker">
          <option value="">Choose a saved beneficiary or enter manually below</option>
          <c:forEach items="${beneficiaries}" var="b">
            <option value="${b.beneficiaryAccountNumber}" ${param.to == b.beneficiaryAccountNumber ? 'selected' : ''}><c:out value="${b.nickname}"/> &middot; <c:out value="${b.beneficiaryName}"/> &middot; <c:out value="${b.beneficiaryAccountNumber}"/></option>
          </c:forEach>
        </select>
        <div class="chip-row">
          <c:forEach items="${beneficiaries}" var="b">
            <button type="button" class="chip-btn" data-pick-beneficiary="${b.beneficiaryAccountNumber}"><c:out value="${empty b.nickname ? b.beneficiaryName : b.nickname}"/></button>
          </c:forEach>
        </div>
      </div>
    </c:if>

    <div class="field">
      <label for="toAccountNumber">Destination account number (SIMULATED)</label>
      <input id="toAccountNumber" name="toAccountNumber" value="<c:out value='${param.to}'/>" required maxlength="20" placeholder="12-digit or UBDEMO100004">
    </div>

    <div class="form-grid">
      <div class="field">
        <label for="amount">Amount (₹)</label>
        <input id="amount" type="number" name="amount" min="1" step="0.01" required placeholder="Enter amount">
        <div class="chip-row">
          <button type="button" class="chip-btn" data-amount-chip="500">+₹500</button>
          <button type="button" class="chip-btn" data-amount-chip="2000">+₹2,000</button>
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

    <div class="field">
      <label for="remark">Remark (optional)</label>
      <input id="remark" name="remark" maxlength="100" placeholder="Payment reference or note">
    </div>

    <div class="preview-box">
      <div class="preview-row"><span>Available balance</span><strong id="pvBalance">Select an account</strong></div>
      <div class="preview-row"><span>Remaining daily transfer limit</span><strong id="pvLimit">—</strong></div>
      <div class="preview-row"><span>Projected balance after transfer</span><strong id="pvAfter">—</strong></div>
    </div>
    <div id="pvWarn" class="alert alert-error" style="display:none;" role="alert"></div>

    <div class="form-actions"><button class="btn btn-primary" type="submit">Send transfer</button></div>
  </form>
</div>

<jsp:include page="../common/end.jspf"/>
