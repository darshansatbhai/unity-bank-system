<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Customer Management" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Customer Management</h1>
    <p class="page-subtitle">Search customer profiles, inspect linked accounts, or block/activate customer access.</p>
  </div>
</div>

<div class="card">
  <form method="get" action="${pageContext.request.contextPath}/admin/customers" class="search-bar">
    <div class="field">
      <label for="keyword">Search customers</label>
      <input id="keyword" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="Name, email or mobile">
    </div>
    <button class="btn btn-primary" type="submit">Search</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/customers">Reset</a>
  </form>
  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Mobile</th><th>Joined</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>
        <c:forEach items="${customers}" var="u">
          <tr>
            <td>#<c:out value="${u.userId}"/></td>
            <td><strong><c:out value="${u.fullName}"/></strong></td>
            <td><c:out value="${u.email}"/></td>
            <td class="mono"><c:out value="${u.mobile}"/></td>
            <td><fmt:formatDate value="${u.createdAt}" pattern="dd MMM yyyy"/></td>
            <td><span class="badge badge-${fn:toLowerCase(u.status)}"><c:out value="${u.status}"/></span></td>
            <td>
              <div class="row-actions">
                <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/admin/customers?id=${u.userId}">View</a>
                <c:choose>
                  <c:when test="${u.status == 'ACTIVE'}">
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/customers" data-confirm="Block customer ${fn:escapeXml(u.fullName)}? They will not be able to log in or transact.">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="userId" value="${u.userId}">
                      <input type="hidden" name="action" value="block">
                      <button class="btn btn-sm btn-danger" type="submit">Block</button>
                    </form>
                  </c:when>
                  <c:otherwise>
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/customers" data-confirm="Reactivate customer ${fn:escapeXml(u.fullName)}?">
                      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="userId" value="${u.userId}">
                      <input type="hidden" name="action" value="activate">
                      <button class="btn btn-sm btn-success" type="submit">Activate</button>
                    </form>
                  </c:otherwise>
                </c:choose>
              </div>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty customers}"><tr><td colspan="7" class="empty-state">No customer records found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
