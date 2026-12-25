<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Request Center" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Request Center</h1>
    <p class="page-subtitle">Review customer-submitted account open, freeze, unfreeze, and closure requests.</p>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Account Requests (Open / Freeze / Unfreeze)</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Customer</th><th>Account</th><th>Type</th><th>Customer Reason</th><th>Submitted</th><th>Status</th><th>Decision / Remarks</th></tr></thead>
      <tbody>
        <c:forEach items="${accountRequests}" var="r">
          <tr>
            <td>#<c:out value="${r.requestId}"/></td>
            <td><a class="text-cobalt" href="${pageContext.request.contextPath}/admin/customers?id=${r.userId}"><c:out value="${r.customerName}"/></a></td>
            <td class="mono"><c:out value="${r.accountNumber}"/></td>
            <td><strong><c:out value="${r.requestType}"/></strong></td>
            <td><c:out value="${empty r.reason ? '—' : r.reason}"/></td>
            <td><fmt:formatDate value="${r.requestedAt}" pattern="dd MMM, HH:mm"/></td>
            <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span></td>
            <td>
              <c:choose>
                <c:when test="${r.status == 'PENDING'}">
                  <div class="row-actions">
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/requests">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="requestId" value="${r.requestId}">
                      <input type="hidden" name="action" value="approveRequest">
                      <button class="btn btn-sm btn-success" type="submit">Approve</button>
                    </form>
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/requests">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="requestId" value="${r.requestId}">
                      <input type="hidden" name="action" value="rejectRequest">
                      <input name="remarks" maxlength="255" placeholder="Rejection reason" aria-label="Reason for rejection">
                      <button class="btn btn-sm btn-danger" type="submit">Reject</button>
                    </form>
                  </div>
                </c:when>
                <c:otherwise>
                  <span class="muted"><c:out value="${empty r.adminRemarks ? 'Processed' : r.adminRemarks}"/></span>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty accountRequests}"><tr><td colspan="8" class="empty-state">No account requests.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Closure Requests</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Customer</th><th>Account</th><th>Reason</th><th>Submitted</th><th>Status</th><th>Action / Remarks</th></tr></thead>
      <tbody>
        <c:forEach items="${closureRequests}" var="r">
          <tr>
            <td>#<c:out value="${r.closureId}"/></td>
            <td><a class="text-cobalt" href="${pageContext.request.contextPath}/admin/customers?id=${r.userId}"><c:out value="${r.customerName}"/></a></td>
            <td class="mono"><c:out value="${r.accountNumber}"/></td>
            <td><c:out value="${r.reason}"/></td>
            <td><fmt:formatDate value="${r.requestedAt}" pattern="dd MMM, HH:mm"/></td>
            <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span></td>
            <td>
              <c:choose>
                <c:when test="${r.status == 'PENDING'}">
                  <div class="row-actions">
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/requests">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="closureId" value="${r.closureId}">
                      <input type="hidden" name="action" value="approveClosure">
                      <button class="btn btn-sm btn-success" type="submit">Approve</button>
                    </form>
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/requests">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="closureId" value="${r.closureId}">
                      <input type="hidden" name="action" value="rejectClosure">
                      <input name="remarks" maxlength="255" placeholder="Rejection reason" aria-label="Reason for rejection">
                      <button class="btn btn-sm btn-danger" type="submit">Reject</button>
                    </form>
                  </div>
                </c:when>
                <c:otherwise>
                  <span class="muted"><c:out value="${empty r.adminRemarks ? 'Processed' : r.adminRemarks}"/></span>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty closureRequests}"><tr><td colspan="7" class="empty-state">No closure requests.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
