<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Documents Centre" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Documents Centre</h1>
    <p class="page-subtitle">Generate and download database-driven PDFs stamped with a <strong>DEMO / NOT VALID</strong> watermark.</p>
  </div>
</div>

<div class="card card-form">
  <h2 class="card-title">Generate a Demo Document</h2>
  <form method="post" action="${pageContext.request.contextPath}/documents">
    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
    <div class="form-grid">
      <div class="field">
        <label for="docType">Document Type</label>
        <select id="docType" name="docType" required>
          <option value="ACCOUNT_OPENING_FORM">Account Opening Form</option>
          <option value="ACCOUNT_STATEMENT">Account Statement</option>
          <option value="PASSBOOK">Passbook</option>
          <option value="KYC_SUMMARY">KYC Verification Summary</option>
          <option value="ADDRESS_PROOF_DEMO">Address Proof (demo placeholder)</option>
          <option value="DEBIT_CARD_APP">Debit Card Application</option>
          <option value="FD_CERTIFICATE">Fixed Deposit Certificate</option>
          <option value="LOAN_AGREEMENT_DEMO">Loan Agreement (demo)</option>
          <option value="TRANSACTION_RECEIPT">Transaction Receipt</option>
          <option value="INTEREST_CERTIFICATE">Interest Certificate</option>
        </select>
      </div>
      <div class="field">
        <label for="accountId">Linked Account (optional)</label>
        <select id="accountId" name="accountId">
          <option value="">Default / Profile</option>
          <c:forEach items="${accounts}" var="a">
            <option value="${a.accountId}"><c:out value="${a.accountNumber}"/> (<c:out value="${a.accountType}"/>)</option>
          </c:forEach>
        </select>
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Generate Document</button></div>
  </form>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">My Documents</h2>
    <span class="badge badge-demo"><c:out value="${fn:length(documents)}"/> document(s)</span>
  </div>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Doc ID</th><th>Title</th><th>Type</th><th>Issued Date</th><th>Status</th><th>Download</th></tr></thead>
      <tbody>
        <c:forEach items="${documents}" var="d">
          <tr>
            <td class="mono"><strong><c:out value="${d.docCode}"/></strong></td>
            <td><c:out value="${d.title}"/></td>
            <td><c:out value="${fn:replace(d.docType, '_', ' ')}"/></td>
            <td><fmt:formatDate value="${d.issuedAt}" pattern="dd MMM yyyy"/></td>
            <td><span class="badge badge-${fn:toLowerCase(d.status)}"><c:out value="${d.status}"/></span></td>
            <td><a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/document-pdf?id=${d.documentId}">PDF (DEMO)</a></td>
          </tr>
        </c:forEach>
        <c:if test="${empty documents}"><tr><td colspan="6" class="empty-state">No documents yet. Generate one above.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
