<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><c:out value="${docCategory == 'legal' ? 'Legal Agreements' : 'Policies Centre'}"/> | Unity Bank</title>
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
  <div class="page-heading">
    <div>
      <h1 class="page-title"><c:out value="${docCategory == 'legal' ? 'Legal Section — Agreements & Terms' : 'Policies Section — Operational Policies'}"/></h1>
      <p class="page-subtitle">Sample academic material only — not regulatory approval or an actual bank policy.</p>
    </div>
    <div class="page-actions">
      <a class="btn btn-sm ${docCategory == 'legal' ? 'btn-primary' : 'btn-secondary'}" href="${pageContext.request.contextPath}/legal">Legal (10)</a>
      <a class="btn btn-sm ${docCategory == 'policies' ? 'btn-primary' : 'btn-secondary'}" href="${pageContext.request.contextPath}/policies">Policies (12)</a>
    </div>
  </div>

  <c:set var="currentDoc" value="${not empty activeDoc ? activeDoc : items[0]}"/>
  <div class="doc-shell">
    <nav class="doc-nav" aria-label="Document list">
      <c:forEach items="${items}" var="item">
        <a class="${currentDoc.slug == item.slug ? 'active' : ''}" href="${pageContext.request.contextPath}/${docCategory}?slug=${item.slug}">
          <span class="muted mono" style="font-size:11px;display:block;"><c:out value="${item.refNo}"/></span>
          <c:out value="${item.title}"/>
        </a>
      </c:forEach>
    </nav>

    <article class="card doc-body">
      <c:if test="${not empty currentDoc}">
        <div class="card-head">
          <div>
            <span class="badge badge-demo"><c:out value="${currentDoc.refNo}"/> &middot; v<c:out value="${currentDoc.version}"/></span>
            <h2 class="page-title" style="margin-top:8px;font-size:22px;"><c:out value="${currentDoc.title}"/></h2>
          </div>
        </div>
        <div class="muted" style="font-size:12.5px;margin-bottom:16px;">
          Effective: <fmt:formatDate value="${currentDoc.effectiveDate}" pattern="dd MMM yyyy"/> &middot;
          Last updated: <fmt:formatDate value="${currentDoc.updatedDate}" pattern="dd MMM yyyy"/>
        </div>
        <div class="alert alert-info">Academic prototype disclaimer: Sample text stored in the database and editable by Unity Bank administrators.</div>
        <pre><c:out value="${currentDoc.content}"/></pre>
      </c:if>
    </article>
  </div>
</main>
<jsp:include page="../common/public-footer.jspf"/>
