<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Notifications &amp; Announcements" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Notifications &amp; Announcements</h1>
    <p class="page-subtitle">Broadcast bank-wide notices or send targeted alerts to a specific customer ID.</p>
  </div>
</div>

<div class="card card-form">
  <h2 class="card-title">Publish Announcement</h2>
  <form method="post" action="${pageContext.request.contextPath}/admin/notifications">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <div class="form-grid">
      <div class="field">
        <label for="userId">Customer ID (leave blank to broadcast)</label>
        <input id="userId" type="number" name="userId" min="1" placeholder="Optional customer user_id">
      </div>
      <div class="field">
        <label for="category">Category</label>
        <select id="category" name="category">
          <option value="ANNOUNCEMENT">Announcement</option>
          <option value="ALERT">Alert</option>
          <option value="SECURITY">Security</option>
          <option value="ACCOUNT">Account</option>
        </select>
      </div>
      <div class="field span-2">
        <label for="title">Title</label>
        <input id="title" name="title" maxlength="120" required placeholder="Announcement heading">
      </div>
      <div class="field span-2">
        <label for="message">Message</label>
        <textarea id="message" name="message" maxlength="500" required placeholder="Announcement details"></textarea>
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Publish Notification</button></div>
  </form>
</div>

<div class="card">
  <h2 class="card-title">Recent Broadcasts &amp; Alerts</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Audience</th><th>Category</th><th>Title</th><th>Message</th><th>Published</th></tr></thead>
      <tbody>
        <c:forEach items="${notifications}" var="n">
          <tr>
            <td><c:out value="${empty n.recipientName ? 'All Customers' : n.recipientName}"/></td>
            <td><span class="badge badge-demo"><c:out value="${n.category}"/></span></td>
            <td><strong><c:out value="${n.title}"/></strong></td>
            <td><c:out value="${n.message}"/></td>
            <td><fmt:formatDate value="${n.createdAt}" pattern="dd MMM, HH:mm"/></td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
