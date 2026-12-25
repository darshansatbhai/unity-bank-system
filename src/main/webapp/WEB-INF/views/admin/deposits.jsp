<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Deposit Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Fixed &amp; Recurring Deposits (Demo)</h1>
    <p class="page-subtitle">Monitor customer FD/RD accounts and update maturity status.</p>
  </div>
</div>

<div class="card">
  <div class="table-wrap">
    <table>
      <thead><tr><th>Deposit No.</th><th>Customer</th><th>Account</th><th>Type</th><th class="num">Principal</th><th>Rate / Tenure</th><th class="num">Maturity</th><th>Status</th><th>Action</th></tr></thead>
      <tbody>
        <c:forEach items="${deposits}" var="d">
          <tr>
            <td class="mono"><strong><c:out value="${d.depositNumber}"/></strong></td>
            <td><c:out value="${d.customerName}"/></td>
            <td class="mono"><c:out value="${d.accountNumber}"/></td>
            <td><span class="badge badge-demo"><c:out value="${d.depositType}"/></span></td>
            <td class="num">₹ <fmt:formatNumber value="${d.principal}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><c:out value="${d.interestRate}"/>% &middot; <c:out value="${d.tenureMonths}"/>m</td>
            <td class="num">₹ <fmt:formatNumber value="${d.maturityAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><span class="badge badge-${fn:toLowerCase(d.status)}"><c:out value="${d.status}"/></span></td>
            <td>
              <c:if test="${d.status == 'ACTIVE'}">
                <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/deposits">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                  <input type="hidden" name="depositId" value="${d.depositId}">
                  <input type="hidden" name="status" value="MATURED">
                  <button class="btn btn-sm btn-secondary" type="submit">Mark Matured</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty deposits}"><tr><td colspan="9" class="empty-state">No deposits found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
