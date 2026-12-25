<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Banking Products | Unity Bank</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=20261225u3">

<link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">
<link rel="apple-touch-icon" href="${pageContext.request.contextPath}/icons/apple-touch-icon.png">
<meta name="theme-color" content="#0c1b30">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Unity Bank">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/pwa.css?v=20261225u4">
</head>
<body>
<jsp:include page="../common/public-header.jspf"/>
<main class="pub-wrap">
  <c:choose>
    <c:when test="${pageSection == '/personal-banking'}">
      <h1 class="page-title">Personal Banking</h1>
      <p class="pub-section-sub">Tailored demo deposit accounts for individuals, salaried professionals, and senior citizens.</p>
      <div class="pub-grid">
        <div class="pub-card"><h3>Savings Account</h3><div class="rate-pct">4.00% p.a.</div><p>Ideal for everyday savings, instant simulated transfers, PDF statements, and demo debit cards.</p><a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/register">Open Demo Account</a></div>
        <div class="pub-card"><h3>Salary Account</h3><div class="rate-pct">3.50% p.a.</div><p>Enhanced daily transfer ceiling of ₹1,50,000 and per-transaction cap of ₹75,000.</p><a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/register">Open Demo Account</a></div>
        <div class="pub-card"><h3>Senior Citizen Savings</h3><div class="rate-pct">5.50% p.a.</div><p>Preferential simulated interest rate designed for senior citizen academic demo profiles.</p><a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/register">Open Demo Account</a></div>
      </div>
    </c:when>
    <c:when test="${pageSection == '/business-banking'}">
      <h1 class="page-title">Business Banking</h1>
      <p class="pub-section-sub">High-throughput simulated Current Accounts built for academic business workflows.</p>
      <div class="pub-grid">
        <div class="pub-card"><h3>Current Account</h3><div class="rate-pct">₹5,00,000/day</div><p>Daily transfer limit ₹5,00,000, daily withdrawal ₹1,00,000, per-transaction ₹2,00,000.</p><a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/register">Apply Now</a></div>
        <div class="pub-card"><h3>Operations &amp; Controls</h3><p>Full audit trail, beneficiary management, downloadable PDF statements, and CSV ledger exports.</p></div>
      </div>
    </c:when>
    <c:when test="${pageSection == '/products/loans'}">
      <h1 class="page-title">Loans &amp; Financing (Demo)</h1>
      <p class="pub-section-sub">Transparent indicative interest rates with live EMI calculator inside the customer portal.</p>
      <div class="pub-grid">
        <div class="pub-card"><h3>Home Loan</h3><div class="rate-pct">8.50% p.a.</div><p>Up to 240 months tenure simulation.</p></div>
        <div class="pub-card"><h3>Education Loan</h3><div class="rate-pct">9.00% p.a.</div><p>Flexible tuition &amp; academic expense demo loans.</p></div>
        <div class="pub-card"><h3>Vehicle Loan</h3><div class="rate-pct">9.50% p.a.</div><p>Fast simulated approval &amp; optional account disbursement.</p></div>
        <div class="pub-card"><h3>Personal Loan</h3><div class="rate-pct">10.50% p.a.</div><p>Compare EMIs instantaneously before applying.</p></div>
      </div>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Sign in to Calculate EMI &amp; Apply</a>
    </c:when>
    <c:when test="${pageSection == '/products/deposits'}">
      <h1 class="page-title">Fixed &amp; Recurring Deposits (Demo)</h1>
      <p class="pub-section-sub">Guaranteed simulated returns with auto-generated DEMO FD Certificates.</p>
      <div class="pub-grid">
        <div class="pub-card"><h3>Fixed Deposit (FD)</h3><div class="rate-pct">7.25% p.a.</div><p>6 to 120 month tenures. Debits your active demo account atomically and records a certificate in Documents.</p></div>
        <div class="pub-card"><h3>Recurring Deposit (RD)</h3><div class="rate-pct">6.80% p.a.</div><p>Build savings monthly with instant maturity projections.</p></div>
      </div>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Open a Demo Deposit</a>
    </c:when>
    <c:otherwise>
      <h1 class="page-title">Debit &amp; Credit Cards (Demo)</h1>
      <p class="pub-section-sub">Fictional masked card identifiers only — Unity Bank never stores real CVV or sensitive card data.</p>
      <div class="pub-grid">
        <div class="pub-card"><h3>Unity Debit Card (Demo)</h3><p>Linked directly to Savings, Salary, or Current demo accounts with ₹25,000 daily simulated cap and instant block/unblock.</p></div>
        <div class="pub-card"><h3>Unity Credit Card (Demo)</h3><p>Simulated ₹1,00,000–₹1,50,000 limit with merchant spend history across VISA/RuPay/Mastercard demo networks.</p></div>
      </div>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Manage Cards in Portal</a>
    </c:otherwise>
  </c:choose>
</main>
<jsp:include page="../common/public-footer.jspf"/>
