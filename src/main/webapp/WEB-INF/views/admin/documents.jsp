<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Documents Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Documents Management (DEMO)</h1>
    <p class="page-subtitle">Review and verify customer-generated demo document metadata.</p>
  </div>
</div>

<div class="card">
  <div class="table-wrap">
    <table>
      <thead><tr><th>Doc Code</th><th>Customer</th><th>Title</th><th>Type</th><th>Issued</th><th>Status</th><th>Review</th></tr></thead>
      <tbody>
        <c:forEach items="${documents}" var="d">
          <tr>
            <td class="mono"><strong><c:out value="${d.docCode}"/></strong></td>
            <td><c:out value="${d.customerName}"/><div class="muted mono" style="font-size:11.5px;"><c:out value="${d.customerCode}"/></div></td>
            <td><c:out value="${d.title}"/></td>
            <td><c:out value="${fn:replace(d.docType, '_', ' ')}"/></td>
            <td><fmt:formatDate value="${d.issuedAt}" pattern="dd MMM yyyy"/></td>
            <td><span class="badge badge-${fn:toLowerCase(d.status)}"><c:out value="${d.status}"/></span></td>
            <td>
              <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/documents">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="documentId" value="${d.documentId}">
                <select name="status" aria-label="Status">
                  <option value="VERIFIED">Verify</option>
                  <option value="ISSUED">Issued</option>
                  <option value="REJECTED">Reject</option>
                </select>
                <button class="btn btn-sm btn-secondary" type="submit">Update</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty documents}"><tr><td colspan="7" class="empty-state">No documents found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
