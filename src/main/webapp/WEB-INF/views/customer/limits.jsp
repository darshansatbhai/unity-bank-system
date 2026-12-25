<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Transaction Limits" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Transaction Limits</h1>
    <p class="page-subtitle">Monitor today's remaining withdrawal and transfer allowances across your active accounts.</p>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Today's Remaining Allowances</h2>
  <c:choose>
    <c:when test="${not empty accounts}">
      <div class="account-cards-grid">
        <c:forEach items="${accounts}" var="a">
          <c:set var="lim" value="${limitsMap[a.accountType]}"/>
          <c:set var="remW" value="${remainingWithdraw[a.accountId]}"/>
          <c:set var="remT" value="${remainingTransfer[a.accountId]}"/>
          <c:set var="wPct" value="${lim.dailyWithdrawLimit > 0 ? ((lim.dailyWithdrawLimit - remW) * 100 / lim.dailyWithdrawLimit) : 0}"/>
          <c:set var="tPct" value="${lim.dailyTransferLimit > 0 ? ((lim.dailyTransferLimit - remT) * 100 / lim.dailyTransferLimit) : 0}"/>

          <div class="acct-card">
            <div class="acct-top">
              <span class="acct-type"><c:out value="${a.accountType}"/> ACCOUNT</span>
              <span class="badge badge-active"><c:out value="${a.accountNumber}"/></span>
            </div>

            <div class="progress-block">
              <div class="progress-meta">
                <span>Withdrawal remaining today</span>
                <strong>₹ <fmt:formatNumber value="${remW}" minFractionDigits="2" maxFractionDigits="2"/> / ₹ <fmt:formatNumber value="${lim.dailyWithdrawLimit}" maxFractionDigits="0"/></strong>
              </div>
              <div class="progress-track">
                <div class="progress-fill ${wPct > 85 ? 'is-red' : (wPct > 55 ? 'is-amber' : 'is-green')}" style="width: ${wPct > 100 ? 100 : (wPct < 0 ? 0 : wPct)}%;"></div>
              </div>
            </div>

            <div class="progress-block">
              <div class="progress-meta">
                <span>Transfer remaining today</span>
                <strong>₹ <fmt:formatNumber value="${remT}" minFractionDigits="2" maxFractionDigits="2"/> / ₹ <fmt:formatNumber value="${lim.dailyTransferLimit}" maxFractionDigits="0"/></strong>
              </div>
              <div class="progress-track">
                <div class="progress-fill ${tPct > 85 ? 'is-red' : (tPct > 55 ? 'is-amber' : '')}" style="width: ${tPct > 100 ? 100 : (tPct < 0 ? 0 : tPct)}%;"></div>
              </div>
            </div>

            <div class="muted" style="font-size:12.5px;">Per-transaction cap: <strong>₹ <fmt:formatNumber value="${lim.perTransactionLimit}" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
          </div>
        </c:forEach>
      </div>
    </c:when>
    <c:otherwise>
      <p class="empty-state">No active accounts available.</p>
    </c:otherwise>
  </c:choose>
</div>

<div class="card">
  <h2 class="card-title">Configured Policy Limits by Account Type</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Account Type</th><th class="num">Per Transaction</th><th class="num">Daily Withdrawal</th><th class="num">Daily Transfer</th></tr></thead>
      <tbody>
        <c:forEach items="${limits}" var="l">
          <tr>
            <td><strong><c:out value="${l.accountType}"/></strong></td>
            <td class="num">₹ <fmt:formatNumber value="${l.perTransactionLimit}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td class="num">₹ <fmt:formatNumber value="${l.dailyWithdrawLimit}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td class="num">₹ <fmt:formatNumber value="${l.dailyTransferLimit}" minFractionDigits="2" maxFractionDigits="2"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty limits}"><tr><td colspan="4" class="empty-state">No limits configured.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
