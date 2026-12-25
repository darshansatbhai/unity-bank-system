<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Service Requests" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Service Requests</h1>
    <p class="page-subtitle">Submit freeze, unfreeze, or account closure requests and track bank review.</p>
  </div>
</div>

<div class="card card-form">
  <h2 class="card-title">Request an Account Change</h2>
  <p class="card-note">Note: Account closure requires a ₹0.00 balance before approval.</p>
  <form method="post" action="${pageContext.request.contextPath}/requests">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <div class="form-grid">
      <div class="field">
        <label for="reqAccount">Account</label>
        <select id="reqAccount" name="accountId" required>
          <option value="">Select account</option>
          <c:forEach items="${accounts}" var="a">
            <option value="${a.accountId}"><c:out value="${a.accountNumber}"/> &middot; <c:out value="${a.status}"/> &middot; ₹<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option>
          </c:forEach>
        </select>
      </div>
      <div class="field">
        <label for="reqAction">Request type</label>
        <select id="reqAction" name="action" required>
          <option value="freeze">Freeze account</option>
          <option value="unfreeze">Unfreeze account</option>
          <option value="close">Close account</option>
        </select>
      </div>
      <div class="field span-2">
        <label for="reqReason">Reason</label>
        <textarea id="reqReason" name="reason" required maxlength="250" placeholder="Tell us why you are making this request"></textarea>
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Submit request</button></div>
  </form>
</div>

<div class="card">
  <h2 class="card-title">Account Requests (Open / Freeze / Unfreeze)</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Account</th><th>Type</th><th>Reason</th><th>Submitted</th><th>Status</th><th>Admin Remarks</th></tr></thead>
      <tbody>
        <c:forEach items="${accountRequests}" var="r">
          <tr>
            <td class="mono"><strong><c:out value="${r.accountNumber}"/></strong></td>
            <td><c:out value="${r.requestType}"/></td>
            <td><c:out value="${r.reason}" default="—"/></td>
            <td><fmt:formatDate value="${r.requestedAt}" pattern="dd MMM yyyy"/></td>
            <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span></td>
            <td><c:out value="${empty r.adminRemarks ? '—' : r.adminRemarks}"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty accountRequests}"><tr><td colspan="6" class="empty-state">No account requests.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Account Closure Requests</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Account</th><th>Reason</th><th>Submitted</th><th>Status</th><th>Admin Remarks</th></tr></thead>
      <tbody>
        <c:forEach items="${closureRequests}" var="r">
          <tr>
            <td class="mono"><strong><c:out value="${empty r.accountNumber ? r.accountId : r.accountNumber}"/></strong></td>
            <td><c:out value="${r.reason}"/></td>
            <td><fmt:formatDate value="${r.requestedAt}" pattern="dd MMM yyyy"/></td>
            <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span></td>
            <td><c:out value="${empty r.adminRemarks ? '—' : r.adminRemarks}"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty closureRequests}"><tr><td colspan="5" class="empty-state">No closure requests.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
