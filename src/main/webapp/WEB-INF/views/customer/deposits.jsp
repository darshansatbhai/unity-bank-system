<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Fixed &amp; Recurring Deposits" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Fixed &amp; Recurring Deposits (Demo)</h1>
    <p class="page-subtitle">Open simulated FD (7.25% p.a.) or RD (6.80% p.a.) deposits linked to your active account.</p>
  </div>
</div>

<div class="card card-form">
  <h2 class="card-title">Open a New Demo Deposit</h2>
  <p class="card-note">Debits your selected active demo account atomically and automatically issues a DEMO certificate in Documents.</p>
  <form method="post" action="${pageContext.request.contextPath}/deposits">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <div class="form-grid">
      <div class="field">
        <label for="depAccount">Funding account</label>
        <select id="depAccount" name="accountId" required>
          <option value="">Select active account</option>
          <c:forEach items="${accounts}" var="a">
            <option value="${a.accountId}"><c:out value="${a.accountNumber}"/> &middot; ₹<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option>
          </c:forEach>
        </select>
      </div>
      <div class="field">
        <label for="depType">Deposit type</label>
        <select id="depType" name="depositType" required>
          <option value="FD">Fixed Deposit (FD — 7.25% p.a.)</option>
          <option value="RD">Recurring Deposit (RD — 6.80% p.a.)</option>
        </select>
      </div>
      <div class="field">
        <label for="depAmount">Amount / Monthly Installment (₹)</label>
        <input id="depAmount" type="number" name="amount" min="1000" step="0.01" required placeholder="Minimum 1,000">
      </div>
      <div class="field">
        <label for="depTenure">Tenure (months, 6–120)</label>
        <input id="depTenure" type="number" name="tenure" min="6" max="120" value="12" required>
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Create Demo Deposit</button></div>
  </form>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">My Deposits</h2>
    <span class="badge"><c:out value="${fn:length(deposits)}"/> deposit(s)</span>
  </div>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Deposit No.</th><th>Type</th><th>Account</th><th class="num">Principal</th><th>Rate / Tenure</th><th class="num">Maturity Value</th><th>Maturity Date</th><th>Status</th></tr></thead>
      <tbody>
        <c:forEach items="${deposits}" var="d">
          <tr>
            <td class="mono"><strong><c:out value="${d.depositNumber}"/></strong></td>
            <td><span class="badge badge-demo"><c:out value="${d.depositType}"/></span></td>
            <td class="mono"><c:out value="${d.accountNumber}"/></td>
            <td class="num">₹ <fmt:formatNumber value="${d.principal}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><c:out value="${d.interestRate}"/>% &middot; <c:out value="${d.tenureMonths}"/> mo</td>
            <td class="num text-green">₹ <fmt:formatNumber value="${d.maturityAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><fmt:formatDate value="${d.maturityDate}" pattern="dd MMM yyyy"/></td>
            <td><span class="badge badge-${fn:toLowerCase(d.status)}"><c:out value="${d.status}"/></span></td>
          </tr>
        </c:forEach>
        <c:if test="${empty deposits}"><tr><td colspan="8" class="empty-state">No fixed or recurring deposits yet.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
