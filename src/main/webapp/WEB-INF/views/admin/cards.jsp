<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Card Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Card Management (Demo)</h1>
    <p class="page-subtitle">Approve pending card applications or block/unblock fictional masked cards.</p>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/admin/cards" class="search-bar">
    <div class="field">
      <label for="status">Status</label>
      <select id="status" name="status">
        <option value="">All cards</option>
        <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Pending</option>
        <option value="ACTIVE" ${selectedStatus == 'ACTIVE' ? 'selected' : ''}>Active</option>
        <option value="BLOCKED" ${selectedStatus == 'BLOCKED' ? 'selected' : ''}>Blocked</option>
      </select>
    </div>
    <button class="btn btn-primary" type="submit">Filter</button>
  </form>

  <div class="table-wrap">
    <table>
      <thead><tr><th>Ref</th><th>Customer</th><th>Account</th><th>Type / Network</th><th>Masked Number</th><th>Expiry</th><th>Status</th><th>Action</th></tr></thead>
      <tbody>
        <c:forEach items="${cards}" var="c">
          <tr>
            <td class="mono"><c:out value="${c.cardRef}"/></td>
            <td><strong><c:out value="${c.customerName}"/></strong></td>
            <td class="mono"><c:out value="${c.accountNumber}"/></td>
            <td><c:out value="${c.cardType}"/> &middot; <c:out value="${fn:replace(c.network, '_', ' ')}"/></td>
            <td class="mono"><c:out value="${c.cardNumberMasked}"/></td>
            <td><c:out value="${c.expiryMmYy}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(c.status)}"><c:out value="${c.status}"/></span></td>
            <td>
              <div class="row-actions">
                <c:if test="${c.status != 'ACTIVE'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/cards">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="cardId" value="${c.cardId}">
                    <input type="hidden" name="status" value="ACTIVE">
                    <button class="btn btn-sm btn-success" type="submit">Activate</button>
                  </form>
                </c:if>
                <c:if test="${c.status == 'ACTIVE'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/cards">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="cardId" value="${c.cardId}">
                    <input type="hidden" name="status" value="BLOCKED">
                    <button class="btn btn-sm btn-danger" type="submit">Block</button>
                  </form>
                </c:if>
              </div>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty cards}"><tr><td colspan="8" class="empty-state">No cards found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
