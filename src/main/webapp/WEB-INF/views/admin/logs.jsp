<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Activity Logs" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Admin Activity Logs</h1>
    <p class="page-subtitle">Immutable audit trail of all administrative approvals, blocks, and configuration updates.</p>
  </div>
  <div class="page-actions">
    <button type="button" class="btn btn-secondary" data-export-csv="adminLogTable" data-filename="unitybank-admin-logs.csv"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-download"/></svg>Export CSV</button>
  </div>
</div>

<div class="card">
  <div class="table-wrap">
    <table id="adminLogTable">
      <thead><tr><th>Log ID</th><th>Admin</th><th>Action</th><th>Details</th><th>IP Address</th><th>Timestamp</th></tr></thead>
      <tbody>
        <c:forEach items="${logs}" var="l">
          <tr>
            <td>#<c:out value="${l.logId}"/></td>
            <td><strong><c:out value="${l.adminUsername}"/></strong></td>
            <td>
              <span class="badge ${fn:contains(l.action, 'REJECT') || fn:contains(l.action, 'BLOCK') ? 'badge-rejected' : (fn:contains(l.action, 'APPROVE') || fn:contains(l.action, 'ACTIVATE') ? 'badge-approved' : '')}">
                <c:out value="${fn:replace(l.action, '_', ' ')}"/>
              </span>
            </td>
            <td><c:out value="${l.details}"/></td>
            <td class="mono"><c:out value="${l.ipAddress}"/></td>
            <td><fmt:formatDate value="${l.createdAt}" pattern="dd MMM yyyy, HH:mm:ss"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty logs}"><tr><td colspan="6" class="empty-state">No activity logs available.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
