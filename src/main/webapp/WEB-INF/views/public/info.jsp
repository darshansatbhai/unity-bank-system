<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><c:out value="${pageSection == 'about' ? 'About Us' : 'Contact & Branches'}"/> | Unity Bank</title>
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
    <c:when test="${pageSection == 'about'}">
      <div class="page-heading"><div><h1 class="page-title">About Unity Bank</h1><p class="page-subtitle">Fictional Indian private banking concept built for academic demonstration.</p></div></div>
      <div class="grid-2">
        <div class="card"><h2 class="card-title">Our Mission &amp; Vision</h2><p class="muted" style="line-height:1.7;">Unity Bank demonstrates how an established private banking platform presents clarity, security, and trust without visual clutter or neon aesthetics. Every module—from atomic JDBC ledger updates to KYC verification, cards, fixed deposits, and legal governance—runs on real database tables with strict role separation between Customers, Managers, and Administrators.</p></div>
        <div class="card"><h2 class="card-title">Academic Prototype Safety</h2><p class="muted" style="line-height:1.7;">Unity Bank is <strong>not an RBI-licensed bank</strong>. It generates 500 synthetic Indian customer profiles (`CUS100001`–`CUS100500`), demo account numbers (`UBDEMO...`), reserved `.demo` emails, and marks every PDF document with a diagonal <strong>DEMO / NOT VALID</strong> watermark.</p></div>
      </div>
    </c:when>
    <c:otherwise>
      <div class="page-heading"><div><h1 class="page-title">Contact &amp; Demo Support</h1><p class="page-subtitle">Fictional customer care desk and branch directory.</p></div></div>
      <div class="card">
        <div class="detail-grid">
          <div><div class="detail-label">Demo Toll-Free</div><div class="detail-value mono">1800-000-0100</div></div>
          <div><div class="detail-label">Support Email</div><div class="detail-value">support@unitybank.demo</div></div>
          <div><div class="detail-label">Grievance Desk</div><div class="detail-value"><a class="text-cobalt" href="${pageContext.request.contextPath}/support">Raise a ticket (Login)</a></div></div>
          <div><div class="detail-label">Hours</div><div class="detail-value">Mon–Sat, 09:30–16:30 IST</div></div>
        </div>
      </div>
    </c:otherwise>
  </c:choose>

  <h2 class="pub-section-title" style="margin-top:24px;">Branch Directory</h2>
  <div class="pub-grid">
    <c:forEach items="${branches}" var="b">
      <div class="pub-card">
        <div class="acct-top"><h3><c:out value="${b.branchName}"/></h3><span class="badge"><c:out value="${b.city}"/></span></div>
        <p><c:out value="${b.address}"/><br>Branch Code: <strong><c:out value="${b.branchCode}"/></strong> &middot; Demo IFSC: <strong class="mono"><c:out value="${b.ifscDemo}"/></strong><br>Phone: <c:out value="${b.phone}"/> &middot; <c:out value="${b.hours}"/></p>
      </div>
    </c:forEach>
  </div>
</main>
<jsp:include page="../common/public-footer.jspf"/>
