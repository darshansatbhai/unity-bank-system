<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Notifications" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Notifications &amp; Announcements</h1>
    <p class="page-subtitle">Personal account alerts and bank-wide academic prototype notices.</p>
  </div>
  <div class="page-actions">
    <form method="post" action="${pageContext.request.contextPath}/notifications">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="readAll">
      <button class="btn btn-secondary" type="submit">Mark personal alerts read</button>
    </form>
  </div>
</div>

<div class="card">
  <c:forEach items="${notifications}" var="n">
    <div class="list-row" style="align-items:flex-start;">
      <div>
        <div style="display:flex;align-items:center;gap:8px;margin-bottom:4px;">
          <span class="badge ${empty n.userId ? 'badge-demo' : 'badge-active'}"><c:out value="${n.category}"/></span>
          <strong><c:out value="${n.title}"/></strong>
          <c:if test="${not empty n.userId && !n.isRead}"><span class="badge badge-pending">Unread</span></c:if>
        </div>
        <div class="muted" style="font-size:13.5px;"><c:out value="${n.message}"/></div>
        <div class="muted" style="font-size:11.5px;margin-top:4px;"><fmt:formatDate value="${n.createdAt}" pattern="dd MMM yyyy, HH:mm"/></div>
      </div>
      <c:if test="${not empty n.userId && !n.isRead}">
        <form method="post" action="${pageContext.request.contextPath}/notifications">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
          <input type="hidden" name="notificationId" value="${n.notificationId}">
          <button class="btn btn-sm btn-secondary" type="submit">Mark read</button>
        </form>
      </c:if>
    </div>
  </c:forEach>
  <c:if test="${empty notifications}"><p class="empty-state">No notifications available.</p></c:if>
</div>

<jsp:include page="../common/end.jspf"/>
