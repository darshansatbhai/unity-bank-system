<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Overview &amp; Analytics" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<section class="hero">
  <div>
    <div class="hero-kicker">Unity Bank Operations Console &middot; Demo Figures Only</div>
    <h1>Welcome, <c:out value="${sessionScope.loggedInAdmin.fullName}"/></h1>
    <p>Portfolio analytics across <c:out value="${dash.totalCustomers}" default="0"/> synthetic customers and <c:out value="${dash.totalTransactions}" default="0"/> unique simulated transactions (~5,000 balanced ledger entries).</p>
  </div>
  <div class="hero-actions">
    <a class="btn btn-hero" style="background:#f4eee0;border-color:#f4eee0;color:#0c1b30;" href="${pageContext.request.contextPath}/admin/kyc">KYC Queue (<c:out value="${dash.pendingKycCount}" default="0"/>)</a>
    <a class="btn btn-hero-ghost" href="${pageContext.request.contextPath}/admin/loans">Loans (<c:out value="${dash.pendingLoans}" default="0"/>)</a>
    <a class="btn btn-hero-ghost" href="${pageContext.request.contextPath}/admin/complaints">Tickets (<c:out value="${dash.openComplaintsCount}" default="0"/>)</a>
  </div>
</section>

<div class="stats-grid">
  <div class="stat-card">
    <div class="stat-top">Total Demo Customers <span class="stat-icon"><svg class="icon" aria-hidden="true"><use href="#i-users"/></svg></span></div>
    <div class="stat-value"><c:out value="${dash.totalCustomers}" default="0"/></div>
    <div class="stat-note"><c:out value="${dash.activeAccounts}" default="0"/> / <c:out value="${dash.totalAccounts}" default="0"/> active accounts</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">Total Demo Deposits <span class="stat-icon is-green"><svg class="icon" aria-hidden="true"><use href="#i-deposit"/></svg></span></div>
    <div class="stat-value">₹ <fmt:formatNumber value="${dash.totalDeposits}" maxFractionDigits="0"/></div>
    <div class="stat-note"><c:out value="${dash.totalTransactions}" default="0"/> unique txns (paired transfers counted once)</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">Fixed &amp; RD Deposits <span class="stat-icon is-gold"><svg class="icon" aria-hidden="true"><use href="#i-percent"/></svg></span></div>
    <div class="stat-value">₹ <fmt:formatNumber value="${dash.totalDepositVolume}" maxFractionDigits="0"/></div>
    <div class="stat-note"><c:out value="${dash.activeDepositsCount}" default="0"/> active FD/RD records</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">Simulated Withdrawals <span class="stat-icon is-red"><svg class="icon" aria-hidden="true"><use href="#i-swap"/></svg></span></div>
    <div class="stat-value">₹ <fmt:formatNumber value="${dash.totalWithdrawals}" maxFractionDigits="0"/></div>
    <div class="stat-note">₹ <fmt:formatNumber value="${dash.totalTransfers}" maxFractionDigits="0"/> transferred</div>
  </div>
</div>

<div class="grid-3">
  <a class="shortcut" href="${pageContext.request.contextPath}/admin/kyc">
    <span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg></span>
    <span class="shortcut-text"><span class="shortcut-title">Pending KYC: <c:out value="${dash.pendingKycCount}" default="0"/></span><span class="shortcut-desc">Review simulated ID records</span></span>
    <svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg>
  </a>
  <a class="shortcut" href="${pageContext.request.contextPath}/admin/loans">
    <span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-bank"/></svg></span>
    <span class="shortcut-text"><span class="shortcut-title">Active Demo Loans: <c:out value="${dash.activeLoansCount}" default="0"/></span><span class="shortcut-desc"><c:out value="${dash.pendingLoans}" default="0"/> pending review</span></span>
    <svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg>
  </a>
  <a class="shortcut" href="${pageContext.request.contextPath}/admin/requests">
    <span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-file"/></svg></span>
    <span class="shortcut-text"><span class="shortcut-title">Requests: <c:out value="${dash.pendingAccountRequests + dash.pendingClosureRequests}" default="0"/></span><span class="shortcut-desc"><c:out value="${dash.openComplaintsCount}" default="0"/> open support tickets</span></span>
    <svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg>
  </a>
</div>

<c:set var="t7Labels" value=""/><c:set var="t7Values" value=""/>
<c:forEach items="${dash.transactionsLast7Days}" var="e" varStatus="st">
  <c:set var="t7Labels" value="${t7Labels}${st.first ? '' : '|'}${e.key}"/>
  <c:set var="t7Values" value="${t7Values}${st.first ? '' : '|'}${e.value}"/>
</c:forEach>

<c:set var="mrLabels" value=""/><c:set var="mrValues" value=""/>
<c:forEach items="${dash.monthlyRegistrations}" var="e" varStatus="st">
  <c:set var="mrLabels" value="${mrLabels}${st.first ? '' : '|'}${e.key}"/>
  <c:set var="mrValues" value="${mrValues}${st.first ? '' : '|'}${e.value}"/>
</c:forEach>

<c:set var="atLabels" value=""/><c:set var="atValues" value=""/>
<c:forEach items="${dash.accountsByType}" var="e" varStatus="st">
  <c:set var="atLabels" value="${atLabels}${st.first ? '' : '|'}${e.key}"/>
  <c:set var="atValues" value="${atValues}${st.first ? '' : '|'}${e.value}"/>
</c:forEach>

<c:set var="kycLabels" value=""/><c:set var="kycValues" value=""/>
<c:forEach items="${dash.kycByStatus}" var="e" varStatus="st">
  <c:set var="kycLabels" value="${kycLabels}${st.first ? '' : '|'}${e.key}"/>
  <c:set var="kycValues" value="${kycValues}${st.first ? '' : '|'}${e.value}"/>
</c:forEach>

<c:set var="lsLabels" value=""/><c:set var="lsValues" value=""/>
<c:forEach items="${dash.loansByStatus}" var="e" varStatus="st">
  <c:set var="lsLabels" value="${lsLabels}${st.first ? '' : '|'}${e.key}"/>
  <c:set var="lsValues" value="${lsValues}${st.first ? '' : '|'}${e.value}"/>
</c:forEach>

<c:set var="asLabels" value=""/><c:set var="asValues" value=""/>
<c:forEach items="${dash.accountsByStatus}" var="e" varStatus="st">
  <c:set var="asLabels" value="${asLabels}${st.first ? '' : '|'}${e.key}"/>
  <c:set var="asValues" value="${asValues}${st.first ? '' : '|'}${e.value}"/>
</c:forEach>

<div class="grid-2">
  <div class="card">
    <div class="card-head"><h2 class="card-title">Monthly Customer Registrations</h2><span class="badge badge-demo">Last 6 months</span></div>
    <div class="chart-box"><canvas data-chart="bar" data-labels="<c:out value='${mrLabels}'/>" data-values="<c:out value='${mrValues}'/>" data-color="#173257"></canvas></div>
  </div>
  <div class="card">
    <div class="card-head"><h2 class="card-title">Transactions — Last 7 Days</h2><span class="badge">Simulated volume</span></div>
    <div class="chart-box"><canvas data-chart="bar" data-labels="<c:out value='${t7Labels}'/>" data-values="<c:out value='${t7Values}'/>" data-color="#1d4f91"></canvas></div>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <div class="card-head"><h2 class="card-title">Account Category Distribution</h2><span class="badge">300/100/75/25 target</span></div>
    <div class="chart-box"><canvas data-chart="doughnut" data-labels="<c:out value='${atLabels}'/>" data-values="<c:out value='${atValues}'/>" data-legend="acctTypeLegend"></canvas></div>
    <div class="chart-legend" id="acctTypeLegend"></div>
  </div>
  <div class="card">
    <div class="card-head"><h2 class="card-title">KYC Verification Distribution</h2><span class="badge">400/60/25/15 target</span></div>
    <div class="chart-box"><canvas data-chart="doughnut" data-labels="<c:out value='${kycLabels}'/>" data-values="<c:out value='${kycValues}'/>" data-legend="kycLegend"></canvas></div>
    <div class="chart-legend" id="kycLegend"></div>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <div class="card-head"><h2 class="card-title">Accounts by Status</h2><span class="badge">Portfolio</span></div>
    <div class="chart-box"><canvas data-chart="doughnut" data-labels="<c:out value='${asLabels}'/>" data-values="<c:out value='${asValues}'/>" data-legend="acctStatusLegend"></canvas></div>
    <div class="chart-legend" id="acctStatusLegend"></div>
  </div>
  <div class="card">
    <div class="card-head"><h2 class="card-title">Loan Applications by Status</h2><span class="badge">Demo loans</span></div>
    <div class="chart-box"><canvas data-chart="doughnut" data-labels="<c:out value='${lsLabels}'/>" data-values="<c:out value='${lsValues}'/>" data-legend="loanStatusLegend"></canvas></div>
    <div class="chart-legend" id="loanStatusLegend"></div>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
