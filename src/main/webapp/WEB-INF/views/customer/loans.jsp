<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Loans &amp; EMI" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Loans &amp; EMI Workbench</h1>
    <p class="page-subtitle">Compare interest rates, preview monthly EMI &amp; total interest, and submit loan applications.</p>
  </div>
</div>

<div class="rate-grid">
  <c:forEach items="${loanRates}" var="entry" varStatus="st">
    <button type="button" class="rate-card${st.first ? ' active' : ''}" data-loan-rate-card="${entry.key}" data-rate="${entry.value}">
      <div class="rate-name"><c:out value="${entry.key}"/> LOAN</div>
      <div class="rate-pct"><c:out value="${entry.value}"/>% <span class="muted" style="font-size:13px;font-weight:500;">p.a.</span></div>
      <div class="rate-sub">Click to select</div>
    </button>
  </c:forEach>
</div>

<div class="grid-2">
  <div class="card">
    <h2 class="card-title">Apply for a Loan</h2>
    <form method="post" action="${pageContext.request.contextPath}/loans">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="apply">
      <div class="form-grid">
        <div class="field">
          <label for="loanAccount">Linked active account</label>
          <select id="loanAccount" name="accountId" required>
            <option value="">Select active account</option>
            <c:forEach items="${accounts}" var="a">
              <option value="${a.accountId}"><c:out value="${a.accountNumber}"/> &middot; <c:out value="${a.accountType}"/></option>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="loanType">Loan type</label>
          <select id="loanType" name="loanType" required>
            <option value="PERSONAL">Personal Loan (10.50%)</option>
            <option value="HOME">Home Loan (8.50%)</option>
            <option value="EDUCATION">Education Loan (9.00%)</option>
            <option value="VEHICLE">Vehicle Loan (9.50%)</option>
          </select>
        </div>
        <div class="field">
          <label for="loanAmount">Loan amount (₹)</label>
          <input id="loanAmount" type="number" name="amount" min="10000" max="5000000" step="0.01" required placeholder="10,000 – 50,00,000">
          <div class="chip-row">
            <button type="button" class="chip-btn" data-amount-chip="50000" data-mode="set" data-target="loanAmount">₹50K</button>
            <button type="button" class="chip-btn" data-amount-chip="100000" data-mode="set" data-target="loanAmount">₹1L</button>
            <button type="button" class="chip-btn" data-amount-chip="500000" data-mode="set" data-target="loanAmount">₹5L</button>
          </div>
        </div>
        <div class="field">
          <label for="loanTenure">Tenure (months)</label>
          <input id="loanTenure" type="number" name="tenure" min="6" max="240" required placeholder="6 to 240 months">
        </div>
        <div class="field span-2">
          <label for="loanPurpose">Purpose</label>
          <input id="loanPurpose" name="purpose" maxlength="250" required placeholder="Describe how the funds will be used">
        </div>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Submit loan application</button></div>
    </form>
  </div>

  <div class="card">
    <h2 class="card-title">Interactive EMI Calculator</h2>
    <p class="card-note">Adjust amount and tenure for an instant breakdown, or verify via server calculation.</p>
    <form method="post" action="${pageContext.request.contextPath}/loans">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="emi">
      <div class="form-grid cols-3">
        <div class="field">
          <label for="emiType">Loan type</label>
          <select id="emiType" name="loanType">
            <option value="PERSONAL">Personal</option>
            <option value="HOME">Home</option>
            <option value="EDUCATION">Education</option>
            <option value="VEHICLE">Vehicle</option>
          </select>
        </div>
        <div class="field">
          <label for="emiAmount">Amount (₹)</label>
          <input id="emiAmount" type="number" name="amount" min="10000" max="5000000" step="1000" value="100000" required placeholder="Loan amount">
          <input type="range" id="emiAmountSlider" min="10000" max="5000000" step="10000" value="100000" aria-label="Loan amount slider" class="range-input">
        </div>
        <div class="field">
          <label for="emiTenure">Months</label>
          <input id="emiTenure" type="number" name="tenure" min="6" max="240" value="24" required placeholder="6 to 240">
          <input type="range" id="emiTenureSlider" min="6" max="240" step="6" value="24" aria-label="Loan tenure slider" class="range-input">
        </div>
      </div>

      <div class="preview-box">
        <div class="preview-row"><span>Interest Rate</span><strong id="liveEmiRate">10.50% p.a.</strong></div>
        <div class="preview-row"><span>Estimated Monthly EMI</span><strong id="liveEmiValue" class="text-cobalt">—</strong></div>
        <div class="preview-row"><span>Total Interest Payable</span><strong id="liveEmiInterest">—</strong></div>
        <div class="preview-row"><span>Total Repayment</span><strong id="liveEmiTotal">—</strong></div>
        <div class="progress-block" style="margin-top:4px;">
          <div class="progress-meta"><span class="muted">Principal vs. Interest split</span></div>
          <div class="progress-track"><div class="progress-fill" id="livePrincipalBar" style="width:80%;"></div></div>
        </div>
      </div>

      <div class="form-actions"><button class="btn btn-secondary" type="submit">Verify EMI on server</button></div>
    </form>
    <c:if test="${not empty emiPreview}">
      <div class="alert alert-success" role="status"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg><span>Server-verified EMI: <strong>₹ <fmt:formatNumber value="${emiPreview}" minFractionDigits="2" maxFractionDigits="2"/></strong> / month at <c:out value="${emiRate}"/>% p.a.</span></div>
    </c:if>
  </div>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">My Loan Applications</h2>
    <span class="badge"><c:out value="${fn:length(loans)}"/> application(s)</span>
  </div>
  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Account</th><th>Type</th><th class="num">Principal</th><th>Rate</th><th>Tenure</th><th class="num">Monthly EMI</th><th>Purpose</th><th>Status</th><th>Remarks</th></tr></thead>
      <tbody>
        <c:forEach items="${loans}" var="l">
          <tr>
            <td>#<c:out value="${l.loanId}"/></td>
            <td class="mono"><c:out value="${l.accountNumber}"/></td>
            <td><strong><c:out value="${l.loanType}"/></strong></td>
            <td class="num">₹ <fmt:formatNumber value="${l.loanAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><c:out value="${l.interestRate}"/>%</td>
            <td><c:out value="${l.tenureMonths}"/> mo</td>
            <td class="num">₹ <fmt:formatNumber value="${emiMap[l.loanId]}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><c:out value="${l.purpose}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(l.status)}"><c:out value="${l.status}"/></span></td>
            <td><c:out value="${empty l.adminRemarks ? '—' : l.adminRemarks}"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty loans}"><tr><td colspan="10" class="empty-state">No loan applications found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
