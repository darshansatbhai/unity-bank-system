<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Profile &amp; KYC" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">KYC Verification Centre (DEMO)</h1>
    <p class="page-subtitle">Simulated identity verification — never enter real Aadhaar, PAN, or government ID numbers.</p>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <div class="card-head">
      <h2 class="card-title">Current KYC Status</h2>
      <c:if test="${not empty kyc}">
        <span class="badge badge-${fn:toLowerCase(kyc.status)}"><c:out value="${fn:replace(kyc.status, '_', ' ')}"/></span>
      </c:if>
    </div>
    <c:choose>
      <c:when test="${not empty kyc}">
        <div class="detail-grid">
          <div><div class="detail-label">Demo Customer ID</div><div class="detail-value mono"><c:out value="${empty sessionScope.loggedInUser.customerCode ? 'CUS' : sessionScope.loggedInUser.customerCode}"/></div></div>
          <div><div class="detail-label">Document Type</div><div class="detail-value"><c:out value="${fn:replace(kyc.docType, '_', ' ')}"/></div></div>
          <div><div class="detail-label">Demo Reference</div><div class="detail-value mono"><c:out value="${kyc.docRefDemo}"/></div></div>
          <div><div class="detail-label">Submitted</div><div class="detail-value"><fmt:formatDate value="${kyc.submittedAt}" pattern="dd MMM yyyy"/></div></div>
        </div>
        <div class="detail-extra"><div><span class="detail-label">Reviewer Remarks</span><br><c:out value="${empty kyc.remarks ? '—' : kyc.remarks}"/></div></div>
      </c:when>
      <c:otherwise><p class="muted">No demo KYC record found. Submit a fictional DEMO reference on the right.</p></c:otherwise>
    </c:choose>
  </div>

  <div class="card">
    <h2 class="card-title">Submit / Resubmit Demo KYC</h2>
    <div class="alert alert-info">For privacy safety, only references starting with <strong>DEMO-</strong> are accepted.</div>
    <form method="post" action="${pageContext.request.contextPath}/kyc">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <div class="field">
        <label for="docType">Placeholder Document Type</label>
        <select id="docType" name="docType" required>
          <option value="DEMO_NATIONAL_ID">Demo National ID</option>
          <option value="DEMO_TAX_CARD">Demo Tax Card</option>
          <option value="DEMO_PASSPORT">Demo Passport</option>
          <option value="DEMO_ADDRESS_PROOF">Demo Address Proof</option>
        </select>
      </div>
      <div class="field">
        <label for="docRefDemo">Fictional Reference Number</label>
        <input id="docRefDemo" name="docRefDemo" required maxlength="40" placeholder="e.g. DEMO-ID-999001">
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Submit for Demo Review</button></div>
    </form>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
