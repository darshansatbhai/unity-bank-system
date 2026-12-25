<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Complaints Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Complaints &amp; Support Desk</h1>
    <p class="page-subtitle">Respond to customer grievance tickets and track resolution status.</p>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/admin/complaints" class="search-bar">
    <div class="field">
      <label for="status">Status</label>
      <select id="status" name="status">
        <option value="">All tickets</option>
        <option value="OPEN" ${selectedStatus == 'OPEN' ? 'selected' : ''}>Open</option>
        <option value="IN_PROGRESS" ${selectedStatus == 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>
        <option value="RESOLVED" ${selectedStatus == 'RESOLVED' ? 'selected' : ''}>Resolved</option>
        <option value="CLOSED" ${selectedStatus == 'CLOSED' ? 'selected' : ''}>Closed</option>
      </select>
    </div>
    <button class="btn btn-primary" type="submit">Filter</button>
  </form>

  <div class="table-wrap">
    <table>
      <thead><tr><th>Ticket</th><th>Customer</th><th>Category &amp; Subject</th><th>Status</th><th>Response / Update</th></tr></thead>
      <tbody>
        <c:forEach items="${complaints}" var="t">
          <tr>
            <td class="mono"><strong><c:out value="${t.ticketNo}"/></strong></td>
            <td><c:out value="${t.customerName}"/><div class="muted mono" style="font-size:11.5px;"><c:out value="${t.customerCode}"/></div></td>
            <td><strong><c:out value="${t.category}"/></strong>: <c:out value="${t.subject}"/><div class="muted" style="font-size:12px;"><c:out value="${t.description}"/></div></td>
            <td><span class="badge badge-${fn:toLowerCase(t.status)}"><c:out value="${fn:replace(t.status, '_', ' ')}"/></span></td>
            <td>
              <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/complaints">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="complaintId" value="${t.complaintId}">
                <input name="adminResponse" placeholder="Response" value="<c:out value='${t.adminResponse}'/>" aria-label="Response">
                <select name="status" aria-label="Status">
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="RESOLVED">Resolve</option>
                  <option value="CLOSED">Close</option>
                </select>
                <button class="btn btn-sm btn-primary" type="submit">Save</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty complaints}"><tr><td colspan="5" class="empty-state">No complaints found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
