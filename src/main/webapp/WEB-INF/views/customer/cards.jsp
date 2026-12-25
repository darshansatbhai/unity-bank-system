<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Debit &amp; Credit Cards" scope="request"/>
<jsp:include page="../common/customer-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">Debit &amp; Credit Cards (Demo)</h1>
    <p class="page-subtitle">Fictional masked card identifiers only — real CVV or sensitive payment credentials are never stored.</p>
  </div>
</div>

<div class="card">
  <h2 class="card-title">My Cards</h2>
  <c:choose>
    <c:when test="${not empty cards}">
      <div class="account-cards-grid">
        <c:forEach items="${cards}" var="c">
          <div>
            <div class="bank-card-visual ${c.cardType == 'CREDIT' ? 'is-credit' : ''} ${c.status == 'BLOCKED' ? 'is-blocked' : ''}">
              <div class="acct-top">
                <span class="acct-type">UNITY <c:out value="${c.cardType}"/> &middot; <c:out value="${fn:replace(c.network, '_', ' ')}"/></span>
                <span class="badge badge-${fn:toLowerCase(c.status)}"><c:out value="${c.status}"/></span>
              </div>
              <div class="card-num-mono"><c:out value="${c.cardNumberMasked}"/></div>
              <div class="card-foot">
                <div><div style="opacity:.7;font-size:10px;">CARDHOLDER</div><strong><c:out value="${c.holderName}"/></strong></div>
                <div><div style="opacity:.7;font-size:10px;">EXPIRY</div><strong><c:out value="${c.expiryMmYy}"/></strong></div>
              </div>
            </div>
            <div class="preview-box" style="margin-top:10px;">
              <div class="preview-row"><span>Linked Account</span><strong class="mono"><c:out value="${c.accountNumber}"/></strong></div>
              <div class="preview-row"><span>Daily Limit</span><strong>₹ <fmt:formatNumber value="${c.dailyLimit}" maxFractionDigits="0"/></strong></div>
              <c:if test="${c.cardType == 'CREDIT'}">
                <div class="preview-row"><span>Credit Limit</span><strong>₹ <fmt:formatNumber value="${c.creditLimit}" maxFractionDigits="0"/></strong></div>
              </c:if>
              <div class="form-actions">
                <c:if test="${c.status == 'ACTIVE'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/cards" data-confirm="Block this demo card?">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="cardId" value="${c.cardId}">
                    <input type="hidden" name="action" value="block">
                    <button class="btn btn-sm btn-danger" type="submit">Block Card</button>
                  </form>
                </c:if>
                <c:if test="${c.status == 'BLOCKED'}">
                  <form class="inline-form" method="post" action="${pageContext.request.contextPath}/cards">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="cardId" value="${c.cardId}">
                    <input type="hidden" name="action" value="unblock">
                    <button class="btn btn-sm btn-success" type="submit">Unblock Card</button>
                  </form>
                </c:if>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:when>
    <c:otherwise><p class="empty-state">No demo cards issued yet. Apply below.</p></c:otherwise>
  </c:choose>
</div>

<div class="grid-2">
  <div class="card">
    <h2 class="card-title">Apply for a Demo Card</h2>
    <form method="post" action="${pageContext.request.contextPath}/cards">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="action" value="apply">
      <div class="field">
        <label for="cardAccount">Linked active account</label>
        <select id="cardAccount" name="accountId" required>
          <option value="">Select account</option>
          <c:forEach items="${accounts}" var="a">
            <option value="${a.accountId}"><c:out value="${a.accountNumber}"/> (<c:out value="${a.accountType}"/>)</option>
          </c:forEach>
        </select>
      </div>
      <div class="form-grid">
        <div class="field">
          <label for="cardType">Card type</label>
          <select id="cardType" name="cardType" required>
            <option value="DEBIT">Debit Card (Demo)</option>
            <option value="CREDIT">Credit Card (Demo)</option>
          </select>
        </div>
        <div class="field">
          <label for="network">Network (Demo)</label>
          <select id="network" name="network">
            <option value="VISA_DEMO">VISA Demo</option>
            <option value="RUPAY_DEMO">RuPay Demo</option>
            <option value="MASTERCARD_DEMO">Mastercard Demo</option>
          </select>
        </div>
      </div>
      <div class="form-actions"><button class="btn btn-primary" type="submit">Submit Card Application</button></div>
    </form>
  </div>

  <div class="card">
    <h2 class="card-title">Card Transaction History (Simulated)</h2>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Card</th><th>Merchant</th><th>Category</th><th class="num">Amount</th><th>Status</th></tr></thead>
        <tbody>
          <c:forEach items="${cardTxns}" var="ct">
            <tr>
              <td class="mono"><c:out value="${fn:substring(ct.cardNumberMasked, 15, 19)}"/></td>
              <td><strong><c:out value="${ct.merchant}"/></strong></td>
              <td><c:out value="${ct.category}"/></td>
              <td class="num">₹ <fmt:formatNumber value="${ct.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td><span class="badge badge-approved"><c:out value="${fn:replace(ct.status, '_', ' ')}"/></span></td>
            </tr>
          </c:forEach>
          <c:if test="${empty cardTxns}"><tr><td colspan="5" class="empty-state">No simulated card spend yet.</td></tr></c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
