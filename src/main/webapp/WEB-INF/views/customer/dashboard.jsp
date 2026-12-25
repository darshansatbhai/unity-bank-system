<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Your Dashboard" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<section class="hero">
  <div>
    <div class="hero-kicker">Personal Banking Overview</div>
    <h1>Welcome back, <c:out value="${sessionScope.loggedInUser.fullName}"/></h1>
    <p>Total liquid balance across <c:out value="${dash.activeAccountCount}" default="0"/> active account(s): <strong>₹ <fmt:formatNumber value="${dash.totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></strong></p>
  </div>
  <div class="hero-actions">
    <a class="btn btn-hero" style="background:#f4eee0;border-color:#f4eee0;color:#0c1b30;" href="${pageContext.request.contextPath}/upi"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-send"/></svg>Unity Pay (UPI/QR)</a>
    <a class="btn btn-hero-ghost" href="${pageContext.request.contextPath}/transfer"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-swap"/></svg>Transfer</a>
    <a class="btn btn-hero-ghost" href="${pageContext.request.contextPath}/deposit"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-deposit"/></svg>Deposit</a>
    <a class="btn btn-hero-ghost" href="${pageContext.request.contextPath}/withdraw"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-withdraw"/></svg>Withdraw</a>
  </div>
</section>

<div class="stats-grid">
  <div class="stat-card">
    <div class="stat-top">Total Liquid Balance <span class="stat-icon"><svg class="icon" aria-hidden="true"><use href="#i-rupee"/></svg></span></div>
    <div class="stat-value">₹ <fmt:formatNumber value="${dash.totalBalance}" minFractionDigits="2" maxFractionDigits="2"/></div>
    <div class="stat-note"><c:out value="${dash.activeAccountCount}" default="0"/> active account(s)</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">30-Day Inflow <span class="stat-icon is-green"><svg class="icon" aria-hidden="true"><use href="#i-trend-up"/></svg></span></div>
    <div class="stat-value text-green">₹ <fmt:formatNumber value="${dash.monthlyInflow}" minFractionDigits="2" maxFractionDigits="2"/></div>
    <div class="stat-note">Deposits &amp; incoming transfers</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">30-Day Outflow <span class="stat-icon is-red"><svg class="icon" aria-hidden="true"><use href="#i-trend-down"/></svg></span></div>
    <div class="stat-value text-red">₹ <fmt:formatNumber value="${dash.monthlyOutflow}" minFractionDigits="2" maxFractionDigits="2"/></div>
    <div class="stat-note">Withdrawals &amp; outgoing transfers</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">Pending Reviews <span class="stat-icon is-gold"><svg class="icon" aria-hidden="true"><use href="#i-clock"/></svg></span></div>
    <div class="stat-value"><c:out value="${dash.pendingLoanCount + dash.pendingRequestCount}" default="0"/></div>
    <div class="stat-note"><c:out value="${dash.pendingLoanCount}" default="0"/> loan(s) &middot; <c:out value="${dash.pendingRequestCount}" default="0"/> request(s)</div>
  </div>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">Your Accounts</h2>
    <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/accounts">Manage all accounts</a>
  </div>
  <c:choose>
    <c:when test="${not empty dash.accounts}">
      <div class="account-cards-grid">
        <c:forEach items="${dash.accounts}" var="a">
          <c:set var="cardClass" value="${a.status == 'ACTIVE' ? (a.accountType == 'SAVINGS' ? 'is-savings' : 'is-current') : 'is-inactive'}"/>
          <div class="acct-card ${cardClass}">
            <div class="acct-top">
              <span class="acct-type"><c:out value="${a.accountType}"/> ACCOUNT</span>
              <span class="badge badge-${fn:toLowerCase(a.status)}"><c:out value="${a.status}"/></span>
            </div>
            <div>
              <div class="acct-bal-label">Account Number</div>
              <div class="acct-num-row">
                <c:set var="alen" value="${fn:length(a.accountNumber)}"/>
                <span class="acct-num" id="dashAcct${a.accountId}" data-full="${a.accountNumber}" data-masked="••••••••${fn:substring(a.accountNumber, alen - 4, alen)}" data-revealed="false">••••••••<c:out value="${fn:substring(a.accountNumber, alen - 4, alen)}"/></span>
                <button type="button" class="icon-btn" data-mask-toggle="dashAcct${a.accountId}" title="Show full number" aria-label="Show full account number"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-eye"/></svg></button>
                <button type="button" class="icon-btn" data-copy="${a.accountNumber}" title="Copy account number" aria-label="Copy account number"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-copy"/></svg></button>
              </div>
            </div>
            <div>
              <div class="acct-bal-label">Available Balance</div>
              <div class="acct-bal">₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></div>
            </div>
            <div class="acct-meta">
              <span><c:choose><c:when test="${a.accountType == 'SAVINGS'}"><c:out value="${a.interestRate}"/>% APY</c:when><c:otherwise>Zero-fee Current</c:otherwise></c:choose></span>
              <div class="acct-links">
                <a href="${pageContext.request.contextPath}/accounts?id=${a.accountId}">Details</a>
                <a href="${pageContext.request.contextPath}/transactions?accountId=${a.accountId}">Statement</a>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:when>
    <c:otherwise>
      <p class="muted">You do not have any accounts yet. <a class="text-cobalt" href="${pageContext.request.contextPath}/accounts">Open your first account &rarr;</a></p>
    </c:otherwise>
  </c:choose>
</div>

<c:set var="d7Labels" value=""/>
<c:set var="d7Values" value=""/>
<c:forEach items="${dash.transactionsLast7Days}" var="entry" varStatus="st">
  <c:set var="d7Labels" value="${d7Labels}${st.first ? '' : '|'}${entry.key}"/>
  <c:set var="d7Values" value="${d7Values}${st.first ? '' : '|'}${entry.value}"/>
</c:forEach>

<c:set var="mixLabels" value=""/>
<c:set var="mixValues" value=""/>
<c:forEach items="${dash.flowByType}" var="entry" varStatus="st">
  <c:set var="mixLabels" value="${mixLabels}${st.first ? '' : '|'}${entry.key}"/>
  <c:set var="mixValues" value="${mixValues}${st.first ? '' : '|'}${entry.value}"/>
</c:forEach>

<div class="grid-dash">
  <div class="card">
    <div class="card-head">
      <h2 class="card-title">7-Day Transaction Activity</h2>
      <span class="badge">Last 7 days</span>
    </div>
    <div class="chart-box">
      <canvas data-chart="bar" data-labels="<c:out value='${d7Labels}'/>" data-values="<c:out value='${d7Values}'/>" data-color="#2653ab"></canvas>
    </div>
  </div>

  <div class="card">
    <div class="card-head">
      <h2 class="card-title">Cashflow Breakdown</h2>
      <span class="badge badge-gold">All-time volume</span>
    </div>
    <div class="chart-box">
      <canvas data-chart="doughnut" data-labels="<c:out value='${mixLabels}'/>" data-values="<c:out value='${mixValues}'/>" data-legend="custMixLegend"></canvas>
    </div>
    <div class="chart-legend" id="custMixLegend"></div>
  </div>
</div>

<div class="grid-dash">
  <div class="card">
    <div class="card-head">
      <h2 class="card-title">Recent Transactions</h2>
      <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/transactions">View full ledger</a>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Reference</th><th>Type</th><th>Date</th><th class="num">Amount</th><th class="num">Balance</th><th>Receipt</th></tr></thead>
        <tbody>
          <c:forEach items="${dash.recentTransactions}" var="t">
            <c:set var="isCredit" value="${t.transactionType == 'DEPOSIT' || t.transactionType == 'TRANSFER_CREDIT'}"/>
            <tr>
              <td class="mono"><c:out value="${t.referenceNumber}"/></td>
              <td><span class="badge badge-${fn:toLowerCase(t.transactionType)}"><c:out value="${fn:replace(t.transactionType, '_', ' ')}"/></span></td>
              <td><fmt:formatDate value="${t.transactionDate}" pattern="dd MMM, HH:mm"/></td>
              <td class="num ${isCredit ? 'text-green' : 'text-red'}">${isCredit ? '+' : '-'}₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td class="num">₹ <fmt:formatNumber value="${t.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td><a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/receipt?ref=${t.referenceNumber}">PDF</a></td>
            </tr>
          </c:forEach>
          <c:if test="${empty dash.recentTransactions}"><tr><td colspan="6" class="empty-state">No recent transactions yet.</td></tr></c:if>
        </tbody>
      </table>
    </div>
  </div>

  <div class="card">
    <div class="card-head">
      <h2 class="card-title">Quick Transfer Payees</h2>
      <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/beneficiaries">Manage</a>
    </div>
    <c:forEach items="${dash.beneficiaries}" var="b">
      <div class="list-row">
        <div>
          <strong><c:out value="${empty b.nickname ? b.beneficiaryName : b.nickname}"/></strong>
          <div class="muted mono"><c:out value="${b.beneficiaryAccountNumber}"/> &middot; <c:out value="${b.beneficiaryName}"/></div>
        </div>
        <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/transfer?to=${b.beneficiaryAccountNumber}">Pay</a>
      </div>
    </c:forEach>
    <c:if test="${empty dash.beneficiaries}">
      <p class="muted">No saved beneficiaries yet. <a class="text-cobalt" href="${pageContext.request.contextPath}/beneficiaries">Add a payee &rarr;</a></p>
    </c:if>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Quick Services</h2>
  <div class="shortcut-grid">
    <a class="shortcut" href="${pageContext.request.contextPath}/loans"><span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-bank"/></svg></span><span class="shortcut-text"><span class="shortcut-title">Loans &amp; EMI</span><span class="shortcut-desc">Calculate EMI and apply online</span></span><svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg></a>
    <a class="shortcut" href="${pageContext.request.contextPath}/limits"><span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-sliders"/></svg></span><span class="shortcut-text"><span class="shortcut-title">Daily Limits</span><span class="shortcut-desc">Track remaining daily allowances</span></span><svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg></a>
    <a class="shortcut" href="${pageContext.request.contextPath}/requests"><span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-file"/></svg></span><span class="shortcut-text"><span class="shortcut-title">Account Requests</span><span class="shortcut-desc">Freeze, unfreeze, or close accounts</span></span><svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg></a>
    <a class="shortcut" href="${pageContext.request.contextPath}/profile"><span class="shortcut-icon"><svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg></span><span class="shortcut-text"><span class="shortcut-title">Security &amp; PIN</span><span class="shortcut-desc">Update password, PIN, and profile</span></span><svg class="icon icon-sm shortcut-arrow" aria-hidden="true"><use href="#i-chevron"/></svg></a>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
