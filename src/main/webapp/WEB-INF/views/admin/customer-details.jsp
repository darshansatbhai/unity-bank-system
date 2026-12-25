<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Customer Details" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Customer Profile: <c:out value="${customer.fullName}"/></h1>
    <p class="page-subtitle">Profile verification, linked accounts, loans, and recent ledger activity.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/customers">&larr; All customers</a>
    <c:choose>
      <c:when test="${customer.status == 'ACTIVE'}">
        <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/customers" data-confirm="Block this customer profile?">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
          <input type="hidden" name="userId" value="${customer.userId}">
          <input type="hidden" name="returnTo" value="details">
          <input type="hidden" name="action" value="block">
          <button class="btn btn-danger" type="submit">Block Customer</button>
        </form>
      </c:when>
      <c:otherwise>
        <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/customers" data-confirm="Activate this customer profile?">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
          <input type="hidden" name="userId" value="${customer.userId}">
          <input type="hidden" name="returnTo" value="details">
          <input type="hidden" name="action" value="activate">
          <button class="btn btn-success" type="submit">Activate Customer</button>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<div class="card">
  <div class="card-head">
    <h2 class="card-title">Personal &amp; KYC Details</h2>
    <span class="badge badge-${fn:toLowerCase(customer.status)}"><c:out value="${customer.status}"/></span>
  </div>
  <div class="detail-grid">
    <div><div class="detail-label">Customer ID</div><div class="detail-value">#<c:out value="${customer.userId}"/></div></div>
    <div><div class="detail-label">Email</div><div class="detail-value"><c:out value="${customer.email}"/></div></div>
    <div><div class="detail-label">Mobile</div><div class="detail-value mono"><c:out value="${customer.mobile}"/></div></div>
    <div><div class="detail-label">Date of Birth</div><div class="detail-value"><fmt:formatDate value="${customer.dateOfBirth}" pattern="dd MMM yyyy"/></div></div>
    <div><div class="detail-label">Member Since</div><div class="detail-value"><fmt:formatDate value="${customer.createdAt}" pattern="dd MMM yyyy"/></div></div>
  </div>
  <div class="detail-extra"><div><span class="detail-label">Residential Address</span><br><c:out value="${customer.address}"/></div></div>
</div>

<div class="card">
  <h2 class="card-title">Linked Accounts</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Account Number</th><th>Type</th><th>Interest</th><th>Opened</th><th class="num">Balance</th><th>Status</th></tr></thead>
      <tbody>
        <c:forEach items="${accounts}" var="a">
          <tr>
            <td class="mono"><strong><c:out value="${a.accountNumber}"/></strong></td>
            <td><c:out value="${a.accountType}"/></td>
            <td><c:out value="${a.interestRate}"/>%</td>
            <td><fmt:formatDate value="${a.openedDate}" pattern="dd MMM yyyy"/></td>
            <td class="num">₹ <fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><span class="badge badge-${fn:toLowerCase(a.status)}"><c:out value="${a.status}"/></span></td>
          </tr>
        </c:forEach>
        <c:if test="${empty accounts}"><tr><td colspan="6" class="empty-state">This customer has no accounts.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<div class="grid-2">
  <div class="card">
    <h2 class="card-title">Loan Applications</h2>
    <div class="table-wrap">
      <table>
        <thead><tr><th>ID</th><th>Type</th><th class="num">Amount</th><th>Tenure</th><th>Status</th></tr></thead>
        <tbody>
          <c:forEach items="${loans}" var="l">
            <tr>
              <td>#<c:out value="${l.loanId}"/></td>
              <td><c:out value="${l.loanType}"/></td>
              <td class="num">₹ <fmt:formatNumber value="${l.loanAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td><c:out value="${l.tenureMonths}"/> mo</td>
              <td><span class="badge badge-${fn:toLowerCase(l.status)}"><c:out value="${l.status}"/></span></td>
            </tr>
          </c:forEach>
          <c:if test="${empty loans}"><tr><td colspan="5" class="empty-state">No loan applications.</td></tr></c:if>
        </tbody>
      </table>
    </div>
  </div>

  <div class="card">
    <h2 class="card-title">Recent Transactions</h2>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Reference</th><th>Account</th><th>Type</th><th class="num">Amount</th><th>Date</th></tr></thead>
        <tbody>
          <c:forEach items="${transactions}" var="t">
            <tr>
              <td class="mono"><c:out value="${t.referenceNumber}"/></td>
              <td class="mono"><c:out value="${t.accountNumber}"/></td>
              <td><span class="badge badge-${fn:toLowerCase(t.transactionType)}"><c:out value="${fn:replace(t.transactionType, '_', ' ')}"/></span></td>
              <td class="num">₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td><fmt:formatDate value="${t.transactionDate}" pattern="dd MMM, HH:mm"/></td>
            </tr>
          </c:forEach>
          <c:if test="${empty transactions}"><tr><td colspan="5" class="empty-state">No recent transactions.</td></tr></c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
