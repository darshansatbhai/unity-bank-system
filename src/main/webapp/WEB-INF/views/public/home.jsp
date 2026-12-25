<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Unity Bank — Banking with Trust. Growing Together.</title>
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
  <section class="pub-hero">
    <div>
      <div class="hero-kicker">Academic Digital Banking Prototype</div>
      <h1>Banking with Trust.<br>Growing Together.</h1>
      <p>Experience a calm, private-banking inspired digital platform with 500 synthetic customers, simulated ledger transfers, virtual debit &amp; credit cards, fixed deposits, KYC workflows, and DEMO watermarked PDF documents.</p>
      <div class="form-actions">
        <a class="btn btn-hero" style="background:#f4eee0;border-color:#f4eee0;color:#0c1b30;" href="${pageContext.request.contextPath}/login">Open Customer Portal</a>
        <a class="btn btn-hero-ghost" style="background:rgba(255,255,255,.1);border-color:rgba(255,255,255,.25);color:#fff;" href="${pageContext.request.contextPath}/register">Create Demo Account</a>
        <a class="btn btn-hero-ghost" style="background:transparent;border-color:rgba(255,255,255,.22);color:#fff;" href="${pageContext.request.contextPath}/admin/login">Admin / Manager</a>
      </div>
    </div>
    <div class="pub-hero-card">
      <div class="pub-stat-row"><span>Synthetic Demo Customers</span><strong>500</strong></div>
      <div class="pub-stat-row"><span>Simulated Ledger Entries</span><strong>5,000</strong></div>
      <div class="pub-stat-row"><span>Legal &amp; Policy Modules</span><strong>10 + 12</strong></div>
      <div class="pub-stat-row"><span>Demo Branch Network</span><strong>6 Cities</strong></div>
    </div>
  </section>

  <h2 class="pub-section-title">Complete Digital Banking Modules</h2>
  <p class="pub-section-sub">Explore realistic banking workflows backed by relational database records and atomic JDBC transactions — strictly simulated for academic demonstration.</p>

  <div class="pub-grid">
    <a class="pub-card" href="${pageContext.request.contextPath}/personal-banking"><h3>Personal Banking</h3><p>Savings (4.00% p.a.), Salary (3.50% p.a.), and Senior Citizen Savings (5.50% p.a.) demo accounts with statements.</p></a>
    <a class="pub-card" href="${pageContext.request.contextPath}/business-banking"><h3>Business Banking</h3><p>Current accounts with higher per-transaction and daily transfer ceilings for simulated corporate workflows.</p></a>
    <a class="pub-card" href="${pageContext.request.contextPath}/products/cards"><h3>Debit &amp; Credit Cards</h3><p>Fictional masked card listings, applications, instant block/unblock simulation, and merchant history. No real CVV stored.</p></a>
    <a class="pub-card" href="${pageContext.request.contextPath}/products/deposits"><h3>Fixed &amp; Recurring Deposits</h3><p>Demo FD (7.25% p.a.) and RD (6.80% p.a.) creation with automatic maturity projection and certificate generation.</p></a>
    <a class="pub-card" href="${pageContext.request.contextPath}/products/loans"><h3>Loans &amp; EMI Workbench</h3><p>Personal, Home, Education, and Vehicle demo loans with live EMI calculator and manager review workflow.</p></a>
    <a class="pub-card" href="${pageContext.request.contextPath}/legal"><h3>Legal &amp; Policies Centre</h3><p>Separate Legal (10 agreements) and Policies (12 operational policies) sections, editable live from the admin console.</p></a>
  </div>

  <h2 class="pub-section-title">Demo Branch Network</h2>
  <p class="pub-section-sub">Fictional Unity Bank branches seeded in the database.</p>
  <div class="pub-grid">
    <c:forEach items="${branches}" var="b">
      <div class="pub-card">
        <div class="acct-top"><h3><c:out value="${b.branchName}"/></h3><span class="badge badge-demo"><c:out value="${b.branchCode}"/></span></div>
        <p><c:out value="${b.address}"/><br>Demo IFSC: <strong class="mono"><c:out value="${b.ifscDemo}"/></strong><br><c:out value="${b.hours}"/></p>
      </div>
    </c:forEach>
  </div>
</main>
<jsp:include page="../common/public-footer.jspf"/>
