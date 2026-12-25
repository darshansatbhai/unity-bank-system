<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="KYC Verification" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">KYC Verification Queue (DEMO)</h1>
    <p class="page-subtitle">Showing up to 100 filtered records across 500 synthetic customers.</p>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/admin/kyc" class="search-bar">
    <div class="field">
      <label for="keyword">Search</label>
      <input id="keyword" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="Name, email or DEMO ref">
    </div>
    <div class="field">
      <label for="status">Status</label>
      <select id="status" name="status">
        <option value="">All statuses</option>
        <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Pending</option>
        <option value="UNDER_REVIEW" ${selectedStatus == 'UNDER_REVIEW' ? 'selected' : ''}>Under Review</option>
        <option value="VERIFIED" ${selectedStatus == 'VERIFIED' ? 'selected' : ''}>Verified</option>
        <option value="REJECTED" ${selectedStatus == 'REJECTED' ? 'selected' : ''}>Rejected</option>
      </select>
    </div>
    <button class="btn btn-primary" type="submit">Filter</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/kyc">Reset</a>
  </form>

  <div class="table-wrap">
    <table>
      <thead><tr><th>Customer</th><th>Code</th><th>Doc Type</th><th>Demo Ref</th><th>Status</th><th>Decision</th></tr></thead>
      <tbody>
        <c:forEach items="${kycList}" var="k">
          <tr>
            <td><strong><c:out value="${k.fullName}"/></strong><div class="muted" style="font-size:12px;"><c:out value="${k.email}"/></div></td>
            <td class="mono"><c:out value="${k.customerCode}"/></td>
            <td><c:out value="${fn:replace(k.docType, '_', ' ')}"/></td>
            <td class="mono"><c:out value="${k.docRefDemo}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(k.status)}"><c:out value="${fn:replace(k.status, '_', ' ')}"/></span></td>
            <td>
              <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/kyc">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="kycId" value="${k.kycId}">
                <input name="remarks" placeholder="Remarks" value="<c:out value='${k.remarks}'/>" aria-label="Remarks" style="min-width:110px;">
                <select name="status" aria-label="Status">
                  <option value="VERIFIED">Verify</option>
                  <option value="UNDER_REVIEW">Under Review</option>
                  <option value="REJECTED">Reject</option>
                </select>
                <button class="btn btn-sm btn-primary" type="submit">Save</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty kycList}"><tr><td colspan="6" class="empty-state">No KYC records match this filter.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
