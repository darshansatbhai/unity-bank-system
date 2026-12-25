<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Support &amp; Tickets" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Customer Support &amp; Grievance Desk</h1>
    <p class="page-subtitle">Raise a simulated support ticket or track resolution responses.</p>
  </div>
</div>

<div class="card card-form">
  <h2 class="card-title">Raise a New Ticket</h2>
  <form method="post" action="${pageContext.request.contextPath}/support">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <div class="form-grid">
      <div class="field">
        <label for="cat">Category</label>
        <select id="cat" name="category" required>
          <option value="ACCOUNT">Account</option>
          <option value="TRANSACTION">Transaction</option>
          <option value="CARD">Debit / Credit Card</option>
          <option value="LOAN">Loans</option>
          <option value="DEPOSIT">FD / RD Deposits</option>
          <option value="KYC">KYC Verification</option>
          <option value="TECHNICAL">Technical</option>
          <option value="OTHER">Other</option>
        </select>
      </div>
      <div class="field">
        <label for="subject">Subject</label>
        <input id="subject" name="subject" maxlength="150" required placeholder="Brief issue summary">
      </div>
      <div class="field span-2">
        <label for="desc">Description</label>
        <textarea id="desc" name="description" maxlength="1000" required placeholder="Describe your query (do not enter real sensitive data)"></textarea>
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Submit Support Ticket</button></div>
  </form>
</div>

<div class="card">
  <h2 class="card-title">My Tickets</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Ticket</th><th>Category</th><th>Subject</th><th>Status</th><th>Response</th><th>Created</th></tr></thead>
      <tbody>
        <c:forEach items="${complaints}" var="t">
          <tr>
            <td class="mono"><strong><c:out value="${t.ticketNo}"/></strong></td>
            <td><c:out value="${t.category}"/></td>
            <td><c:out value="${t.subject}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(t.status)}"><c:out value="${fn:replace(t.status, '_', ' ')}"/></span></td>
            <td><c:out value="${empty t.adminResponse ? 'Awaiting review' : t.adminResponse}"/></td>
            <td><fmt:formatDate value="${t.createdAt}" pattern="dd MMM yyyy"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty complaints}"><tr><td colspan="6" class="empty-state">No support tickets yet.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
