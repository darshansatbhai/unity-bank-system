<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Loan Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Loan Management</h1>
    <p class="page-subtitle">Review loan applications, inspect purpose and EMI, and approve (with optional instant disbursement) or reject.</p>
  </div>
</div>

<div class="card">
  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Customer &amp; Account</th><th>Type &amp; Terms</th><th class="num">Principal / EMI</th><th>Purpose</th><th>Status</th><th>Decision / Remarks</th></tr></thead>
      <tbody>
        <c:forEach items="${loans}" var="l">
          <tr>
            <td>#<c:out value="${l.loanId}"/></td>
            <td>
              <a class="text-cobalt" href="${pageContext.request.contextPath}/admin/customers?id=${l.userId}"><strong><c:out value="${l.customerName}"/></strong></a>
              <div class="muted mono" style="font-size:12px;"><c:out value="${l.accountNumber}"/></div>
            </td>
            <td>
              <strong><c:out value="${l.loanType}"/></strong>
              <div class="muted" style="font-size:12px;"><c:out value="${l.interestRate}"/>% &middot; <c:out value="${l.tenureMonths}"/> mo</div>
            </td>
            <td class="num">
              <strong>₹ <fmt:formatNumber value="${l.loanAmount}" minFractionDigits="2" maxFractionDigits="2"/></strong>
              <div class="muted" style="font-size:12px;">EMI ₹ <fmt:formatNumber value="${emiMap[l.loanId]}" minFractionDigits="2" maxFractionDigits="2"/></div>
            </td>
            <td><c:out value="${l.purpose}"/></td>
            <td><span class="badge badge-${fn:toLowerCase(l.status)}"><c:out value="${l.status}"/></span></td>
            <td>
              <c:choose>
                <c:when test="${l.status == 'PENDING'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/loans">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="loanId" value="${l.loanId}">
                    <input type="text" name="remarks" maxlength="255" placeholder="Remarks" aria-label="Remarks" style="min-width:110px;">
                    <select name="action" aria-label="Decision" style="min-width:100px;">
                      <option value="approve">Approve</option>
                      <option value="reject">Reject</option>
                    </select>
                    <label class="check-label" title="Credit approved loan amount to the customer's linked active account on approval">
                      <input type="checkbox" name="disburse" value="true">
                      <span>Disburse</span>
                    </label>
                    <button class="btn btn-sm btn-primary" type="submit">Submit</button>
                  </form>
                </c:when>
                <c:otherwise>
                  <span class="muted"><c:out value="${empty l.adminRemarks ? 'Processed' : l.adminRemarks}"/></span>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty loans}"><tr><td colspan="7" class="empty-state">No loan applications.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
