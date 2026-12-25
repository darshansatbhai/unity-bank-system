<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Beneficiaries" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Beneficiaries</h1>
    <p class="page-subtitle">Save trusted recipients for faster, verified fund transfers.</p>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Add New Beneficiary</h2>
  <p class="card-note">The recipient account must be an active 12-digit Unity Bank account.</p>
  <form method="post" action="${pageContext.request.contextPath}/beneficiaries">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <input type="hidden" name="action" value="add">
    <div class="form-grid">
      <div class="field">
        <label for="accountNumber">Account number</label>
        <input id="accountNumber" name="accountNumber" required maxlength="20" placeholder="12-digit or UBDEMO100004">
      </div>
      <div class="field">
        <label for="nickname">Nickname</label>
        <input id="nickname" name="nickname" maxlength="50" placeholder="e.g. Priya, Rent, Family">
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Add beneficiary</button></div>
  </form>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">Saved Beneficiaries</h2>
    <span class="badge"><c:out value="${fn:length(beneficiaries)}"/> saved</span>
  </div>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Nickname</th><th>Beneficiary Name</th><th>Account Number</th><th>Added</th><th>Actions</th></tr></thead>
      <tbody>
        <c:forEach items="${beneficiaries}" var="b">
          <tr>
            <td><strong><c:out value="${empty b.nickname ? '—' : b.nickname}"/></strong></td>
            <td><c:out value="${b.beneficiaryName}"/></td>
            <td class="mono"><c:out value="${b.beneficiaryAccountNumber}"/></td>
            <td><fmt:formatDate value="${b.addedAt}" pattern="dd MMM yyyy"/></td>
            <td>
              <div class="row-actions">
                <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/transfer?to=${b.beneficiaryAccountNumber}">Transfer</a>
                <button type="button" class="btn btn-sm btn-secondary" data-copy="${b.beneficiaryAccountNumber}">Copy</button>
                <form class="inline-form" method="post" action="${pageContext.request.contextPath}/beneficiaries" data-confirm="Remove this beneficiary from your saved payees?">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="beneficiaryId" value="${b.beneficiaryId}">
                  <button class="btn btn-sm btn-danger" type="submit">Remove</button>
                </form>
              </div>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty beneficiaries}"><tr><td colspan="5" class="empty-state">No beneficiaries added yet.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
