<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Account Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Account Management</h1>
    <p class="page-subtitle">Search customer accounts, inspect balances, and block or reactivate accounts.</p>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/admin/accounts" class="search-bar">
    <div class="field">
      <label for="keyword">Search account</label>
      <input id="keyword" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="Account number or customer name">
    </div>
    <div class="field">
      <label for="status">Status</label>
      <select id="status" name="status">
        <option value="">All statuses</option>
        <option value="ACTIVE" ${selectedStatus == 'ACTIVE' ? 'selected' : ''}>Active</option>
        <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Pending</option>
        <option value="FROZEN" ${selectedStatus == 'FROZEN' ? 'selected' : ''}>Frozen</option>
        <option value="BLOCKED" ${selectedStatus == 'BLOCKED' ? 'selected' : ''}>Blocked</option>
        <option value="CLOSED" ${selectedStatus == 'CLOSED' ? 'selected' : ''}>Closed</option>
      </select>
    </div>
    <button class="btn btn-primary" type="submit">Filter</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/accounts">Reset</a>
  </form>

  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Account Number</th><th>Customer</th><th>Type</th><th>Opened</th><th class="num">Balance</th><th>Status</th><th>Controls</th></tr></thead>
      <tbody>
        <c:forEach items="${accounts}" var="a">
          <tr>
            <td>#<c:out value="${a.accountId}"/></td>
            <td class="mono"><strong><c:out value="${a.accountNumber}"/></strong></td>
            <td><a class="text-cobalt" href="${pageContext.request.contextPath}/admin/customers?id=${a.userId}"><c:out value="${a.ownerName}"/></a></td>
            <td><c:out value="${a.accountType}"/></td>
            <td><fmt:formatDate value="${a.openedDate}" pattern="dd MMM yyyy"/></td>
            <td class="num">₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><span class="badge badge-${fn:toLowerCase(a.status)}"><c:out value="${a.status}"/></span></td>
            <td>
              <div class="row-actions">
                <c:if test="${a.status == 'ACTIVE' || a.status == 'FROZEN'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/accounts" data-confirm="Block account ${a.accountNumber}?">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="accountId" value="${a.accountId}">
                    <input type="hidden" name="action" value="block">
                    <button class="btn btn-sm btn-danger" type="submit">Block</button>
                  </form>
                </c:if>
                <c:if test="${a.status == 'BLOCKED' || a.status == 'FROZEN'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/accounts" data-confirm="Activate account ${a.accountNumber}?">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="accountId" value="${a.accountId}">
                    <input type="hidden" name="action" value="activate">
                    <button class="btn btn-sm btn-success" type="submit">Activate</button>
                  </form>
                </c:if>
                <c:if test="${a.status == 'PENDING'}">
                  <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/requests">Review in Requests</a>
                </c:if>
                <c:if test="${a.status == 'CLOSED'}">
                  <span class="muted">Closed</span>
                </c:if>
              </div>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty accounts}"><tr><td colspan="8" class="empty-state">No accounts found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
