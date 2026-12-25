<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Legal &amp; Policies Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Legal &amp; Policies Content Manager</h1>
    <p class="page-subtitle">Edit versions and sample academic content for all 10 Legal agreements and 12 Policies stored in the database.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/legal">View Public Legal</a>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/policies">View Public Policies</a>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Legal Agreements (10)</h2>
  <c:forEach items="${legalDocs}" var="doc">
    <details style="border-bottom:1px solid var(--line-soft);padding:10px 0;">
      <summary style="cursor:pointer;font-weight:600;color:var(--navy-900);"><span class="mono muted">${doc.refNo}</span> &middot; <c:out value="${doc.title}"/> <span class="badge badge-demo">v<c:out value="${doc.version}"/></span></summary>
      <form method="post" action="${pageContext.request.contextPath}/admin/content" style="margin-top:12px;">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="kind" value="legal">
        <input type="hidden" name="id" value="${doc.id}">
        <div class="form-grid">
          <div class="field"><label>Title</label><input name="title" value="<c:out value='${doc.title}'/>" required></div>
          <div class="field"><label>Version</label><input name="version" value="<c:out value='${doc.version}'/>" required></div>
          <div class="field span-2"><label>Content</label><textarea name="content" rows="5" required><c:out value="${doc.content}"/></textarea></div>
        </div>
        <button class="btn btn-sm btn-primary" type="submit">Save Legal Document</button>
      </form>
    </details>
  </c:forEach>
</div>

<div class="card">
  <h2 class="card-title">Operational Policies (12)</h2>
  <c:forEach items="${policies}" var="p">
    <details style="border-bottom:1px solid var(--line-soft);padding:10px 0;">
      <summary style="cursor:pointer;font-weight:600;color:var(--navy-900);"><span class="mono muted">${p.refNo}</span> &middot; <c:out value="${p.title}"/> <span class="badge badge-demo">v<c:out value="${p.version}"/></span></summary>
      <form method="post" action="${pageContext.request.contextPath}/admin/content" style="margin-top:12px;">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="kind" value="policy">
        <input type="hidden" name="id" value="${p.id}">
        <div class="form-grid">
          <div class="field"><label>Title</label><input name="title" value="<c:out value='${p.title}'/>" required></div>
          <div class="field"><label>Version</label><input name="version" value="<c:out value='${p.version}'/>" required></div>
          <div class="field span-2"><label>Content</label><textarea name="content" rows="5" required><c:out value="${p.content}"/></textarea></div>
        </div>
        <button class="btn btn-sm btn-primary" type="submit">Save Policy</button>
      </form>
    </details>
  </c:forEach>
</div>

<jsp:include page="../common/end.jspf"/>
