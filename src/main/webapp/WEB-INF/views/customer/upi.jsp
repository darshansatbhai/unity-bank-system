<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon-pay.svg">
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Unity Pay — UPI, QR &amp; Split Bills</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=20261225u3">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/unity-pay.css?v=20261225u3">

<link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">
<link rel="apple-touch-icon" href="${pageContext.request.contextPath}/icons/apple-touch-icon.png">
<meta name="theme-color" content="#141b19">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Unity Pay">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/pwa.css?v=20261225u4">
</head>
<body class="unity-pay-body">
<c:set var="activeTab" value="${param.tab == 'scan' || param.tab == 'split' || param.tab == 'requests' || param.tab == 'qr' || param.tab == 'history' ? param.tab : 'home'}"/>
<jsp:include page="../common/icons.jspf"/>

<header class="up-header">
  <a class="up-brand" href="${pageContext.request.contextPath}/upi">
    <span class="up-brand-mark"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2.5c.7 5.3 2.7 7.3 9.5 9.5-6.8 2.2-8.8 4.2-9.5 9.5-.7-5.3-2.7-7.3-9.5-9.5 6.8-2.2 8.8-4.2 9.5-9.5z"/></svg></span>
    Unity Pay
  </a>

  <nav class="universe-switch" aria-label="Switch between Bank and UPI app">
    <a class="universe-opt is-bank" href="${pageContext.request.contextPath}/dashboard" data-universe-switch="bank"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-bank"/></svg><span class="lbl">Bank</span></a>
    <a class="universe-opt is-pay active" href="${pageContext.request.contextPath}/upi"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-send"/></svg><span class="lbl">Unity Pay</span></a>
  </nav>

  <div class="user-chip">
    <span class="avatar" style="background:#156947;color:#fff;"><c:out value="${empty sessionScope.loggedInUser.fullName ? 'U' : sessionScope.loggedInUser.fullName.substring(0,1)}"/></span>
  </div>
</header>

<main class="up-shell">
  <jsp:include page="../common/alerts.jspf"/>

  <%-- Wallet Hero Card --%>
  <section class="up-hero">
    <div class="up-hero-top">
      <span style="font-size:11.5px;letter-spacing:.09em;text-transform:uppercase;color:#c9d6d0;font-weight:700;">Unity Pay Wallet &middot; DEMO</span>
      <c:if test="${not empty myHandle}">
        <button type="button" class="up-vpa-pill" data-copy="${myHandle.upiId}" title="Copy UPI ID">
          <span><c:out value="${myHandle.upiId}"/></span>
          <svg class="icon icon-xs" aria-hidden="true"><use href="#i-copy"/></svg>
        </button>
      </c:if>
    </div>
    <div class="up-bal-row">
      <span class="up-bal-amt" id="upWalletBal"
            data-full="₹ <fmt:formatNumber value='${empty myHandle.balance ? 0 : myHandle.balance}' minFractionDigits='2' maxFractionDigits='2'/>"
            data-masked="₹ ••••••"
            data-revealed="true">₹ <fmt:formatNumber value="${empty myHandle.balance ? 0 : myHandle.balance}" minFractionDigits="2" maxFractionDigits="2"/></span>
      <button type="button" class="icon-btn" style="background:rgba(255,255,255,.12);border-color:rgba(255,255,255,.2);color:#fff;" data-mask-toggle="upWalletBal" aria-label="Toggle balance visibility"><svg class="icon icon-xs" aria-hidden="true"><use href="#i-eye"/></svg></button>
    </div>
    <div class="up-hero-sub">Linked to <span class="mono"><c:out value="${myHandle.accountNumber}"/></span> &middot; Atomic Simulated Ledger &middot; Idempotency Protected</div>
  </section>

  <%-- Quick Action Tiles --%>
  <div class="up-actions-grid">
    <button type="button" class="up-action-tile" data-up-tab="scan"><span class="up-tile-icon is-dark"><svg class="icon" aria-hidden="true"><use href="#i-eye"/></svg></span>Scan QR</button>
    <button type="button" class="up-action-tile" data-up-tab="home"><span class="up-tile-icon"><svg class="icon" aria-hidden="true"><use href="#i-send"/></svg></span>Pay UPI ID</button>
    <button type="button" class="up-action-tile" data-up-tab="split"><span class="up-tile-icon is-gold"><svg class="icon" aria-hidden="true"><use href="#i-users"/></svg></span>Split Bill</button>
    <button type="button" class="up-action-tile" data-up-tab="requests"><span class="up-tile-icon"><svg class="icon" aria-hidden="true"><use href="#i-deposit"/></svg></span>Requests<c:if test="${pendingCollectCount > 0}"> (${pendingCollectCount})</c:if></button>
    <button type="button" class="up-action-tile" data-up-tab="qr"><span class="up-tile-icon is-gold"><svg class="icon" aria-hidden="true"><use href="#i-copy"/></svg></span>My QR</button>
    <button type="button" class="up-action-tile" data-up-tab="history"><span class="up-tile-icon is-dark"><svg class="icon" aria-hidden="true"><use href="#i-swap"/></svg></span>History</button>
  </div>

  <c:if test="${empty accounts}">
    <div class="up-card" style="border-color:#e5cfa0;background:#fbf6e9;">
      <div class="up-card-title" style="color:#7e5816;"><span>No active bank account linked</span></div>
      <p style="font-size:13.5px;color:#5a451c;margin:0 0 12px;">You need at least one ACTIVE Unity Bank account before depositing money, paying via UPI/QR, or splitting bills.</p>
      <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/accounts">Open / Activate Account</a>
    </div>
  </c:if>

  <%-- ===================== PANEL 1: HOME / PAY ===================== --%>
  <section class="up-panel ${activeTab == 'home' ? 'active' : ''}" id="panel-home">
    <div class="up-card">
      <div class="up-card-title"><span>People &amp; Quick Pay</span><span class="muted" style="font-size:12px;font-weight:500;">Tap to pay</span></div>
      <div class="up-contacts-row">
        <c:forEach items="${quickContacts}" var="c">
          <button type="button" class="up-contact-chip" data-upi-pick="${c.upiId}">
            <span class="up-contact-avatar"><c:out value="${fn:substring(c.displayName, 0, 1)}"/></span>
            <span style="overflow:hidden;text-overflow:ellipsis;white-space:nowrap;max-width:82px;"><c:out value="${c.displayName}"/></span>
          </button>
        </c:forEach>
      </div>
    </div>

    <div class="up-card">
      <div class="up-card-title"><span>Send Money (SIMULATED)</span><span class="badge badge-verified">Instant</span></div>
      <form method="post" action="${pageContext.request.contextPath}/upi" data-submit-lock="Paying…">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="action" value="pay">
        <input type="hidden" name="idempotencyKey" value="${idempotencyKey}">

        <div class="form-grid">
          <div class="field">
            <label for="upiFromAcct">Pay from account</label>
            <select id="upiFromAcct" name="fromAccountId" required>
              <c:forEach items="${accounts}" var="a">
                <option value="${a.accountId}"><c:out value="${a.accountNumber}"/> &middot; ₹<fmt:formatNumber value="${a.balance}" minFractionDigits="2" maxFractionDigits="2"/></option>
              </c:forEach>
            </select>
          </div>
          <div class="field">
            <label for="toUpiId">To UPI ID (@unity)</label>
            <input id="toUpiId" name="toUpiId" required placeholder="priya@unity or roastcafe@unity" autocomplete="off" data-upi-lookup="${pageContext.request.contextPath}/api/upi/lookup">
            <small id="upiLookupStatus" class="muted">Enter a @unity ID to verify recipient.</small>
          </div>
          <div class="field">
            <label for="upiAmount">Amount (₹)</label>
            <input id="upiAmount" type="number" name="amount" min="1" step="0.01" required placeholder="0.00">
            <div class="chip-row">
              <button type="button" class="chip-btn" data-amount-chip="100" data-target="upiAmount">+₹100</button>
              <button type="button" class="chip-btn" data-amount-chip="250" data-target="upiAmount">+₹250</button>
              <button type="button" class="chip-btn" data-amount-chip="500" data-target="upiAmount">+₹500</button>
              <button type="button" class="chip-btn" data-amount-chip="1000" data-target="upiAmount">+₹1,000</button>
            </div>
          </div>
          <div class="field">
            <label for="upiPin">4-Digit UPI PIN</label>
            <div class="input-group">
              <input id="upiPin" type="password" name="pin" maxlength="4" inputmode="numeric" required placeholder="Demo PIN: 1234" autocomplete="off">
              <button type="button" class="input-toggle" data-toggle-password="upiPin" aria-label="Show PIN"><svg class="icon icon-sm" aria-hidden="true"><use href="#i-eye"/></svg></button>
            </div>
          </div>
          <div class="field span-2">
            <label for="upiNote">Note (optional)</label>
            <input id="upiNote" name="note" maxlength="100" placeholder="Chai, dinner, electricity bill…">
          </div>
        </div>
        <button class="btn btn-block" style="background:#156947;border-color:#156947;" type="submit">Pay Now (Demo Animation)</button>
      </form>
    </div>

    <div class="up-card">
      <div class="up-card-title"><span>Bills &amp; Demo Merchants</span><span class="badge badge-demo">1-Tap Fill</span></div>
      <div class="rate-grid" style="margin-bottom:0;">
        <c:forEach items="${billers}" var="b">
          <button type="button" class="rate-card" data-upi-pick="${b.upiId}" data-upi-amount="${b.defaultAmt}" data-upi-note="${b.billerName}">
            <span class="badge badge-demo" style="margin-bottom:6px;"><c:out value="${b.category}"/></span>
            <div class="rate-name"><c:out value="${b.billerName}"/></div>
            <div class="rate-sub mono"><c:out value="${b.upiId}"/> &middot; ₹<fmt:formatNumber value="${b.defaultAmt}" maxFractionDigits="0"/></div>
          </button>
        </c:forEach>
      </div>
    </div>
  </section>

  <%-- ===================== PANEL 2: SCAN QR ===================== --%>
  <section class="up-panel ${activeTab == 'scan' ? 'active' : ''}" id="panel-scan">
    <div class="up-card" style="text-align:center;">
      <div class="up-card-title" style="justify-content:center;"><span>Scan Any Unity Pay QR Code</span></div>
      <div class="up-scanner-box" id="scannerBox">
        <video id="scannerVideo" playsinline muted></video>
        <div class="up-scanner-placeholder" style="padding:20px;">
          <svg class="icon" style="width:44px;height:44px;margin-bottom:8px;opacity:.75;" aria-hidden="true"><use href="#i-eye"/></svg>
          <div style="font-size:13px;">Tap <strong>Open Camera</strong> on HTTPS phone,<br>or paste any <code>upi://pay?...</code> QR below.</div>
        </div>
        <div class="up-scan-frame"></div>
        <div class="up-scan-line"></div>
      </div>
      <div class="form-actions" style="justify-content:center;margin-bottom:12px;">
        <button type="button" class="btn" style="background:#156947;border-color:#156947;" id="startCamBtn">Open Camera Scanner</button>
        <button type="button" class="btn btn-secondary" id="stopCamBtn" hidden>Stop Camera</button>
      </div>
      <div id="scanStatus" class="muted" style="font-size:12.5px;margin-bottom:16px;">Camera scanning works natively on Android Chrome over HTTPS.</div>

      <div style="text-align:left;max-width:460px;margin:0 auto;">
        <label for="qrPaste" style="display:block;font-size:12.5px;font-weight:600;margin-bottom:6px;">Paste QR String / UPI URI</label>
        <div class="inline-form">
          <input id="qrPaste" placeholder="upi://pay?pa=roastcafe@unity&amp;am=240&amp;tn=Coffee">
          <button type="button" class="btn btn-primary" id="qrParseBtn">Scan &amp; Fill</button>
        </div>
      </div>
    </div>
  </section>

  <%-- ===================== PANEL 3: SPLIT BILL ===================== --%>
  <section class="up-panel ${activeTab == 'split' ? 'active' : ''}" id="panel-split">
    <div class="up-card">
      <div class="up-card-title"><span>Split a Bill with Friends</span><span class="badge badge-gold">Equal or Custom</span></div>
      <p class="muted" style="font-size:13px;margin-bottom:14px;">Sends real individual payment requests to every selected friend's Unity Pay inbox.</p>
      <form method="post" action="${pageContext.request.contextPath}/upi" data-submit-lock="Sending splits…">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="action" value="split">
        <div class="form-grid cols-3">
          <div class="field">
            <label for="splitTitle">Bill title</label>
            <input id="splitTitle" name="splitTitle" required maxlength="70" placeholder="Dinner at Roast Cafe">
          </div>
          <div class="field">
            <label for="splitTotal">Total amount (₹)</label>
            <input id="splitTotal" type="number" name="totalAmount" min="1" step="0.01" value="1000" required>
          </div>
          <div class="field">
            <label for="splitMode">Split method</label>
            <select id="splitMode" name="splitMode">
              <option value="equal">Split Equally</option>
              <option value="custom">Custom Shares</option>
            </select>
          </div>
        </div>

        <label class="check-label" style="margin-bottom:12px;">
          <input type="checkbox" id="includeSelf" name="includeSelf" value="true" checked>
          <span>Include myself when dividing equally</span>
        </label>

        <div class="up-split-grid" id="splitFriendsList">
          <c:forEach items="${quickContacts}" var="c" varStatus="st">
            <label class="up-split-friend">
              <input type="checkbox" name="splitUpi" value="${c.upiId}" ${st.index < 2 ? 'checked' : ''}>
              <span style="min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;"><strong><c:out value="${c.displayName}"/></strong><br><small class="mono muted"><c:out value="${c.upiId}"/></small></span>
              <input type="number" name="splitShare" class="up-split-share" min="1" step="0.01" placeholder="₹" hidden disabled>
            </label>
          </c:forEach>
        </div>

        <div class="inline-form" style="margin-bottom:12px;">
          <input id="addSplitFriendInput" placeholder="Add another friend UPI ID (e.g. cus10@unity)">
          <button type="button" class="btn btn-sm btn-secondary" id="addSplitFriendBtn">+ Add Friend</button>
        </div>

        <div class="preview-box" id="splitPreview" style="font-weight:600;color:#141b19;">Select friends to calculate shares.</div>
        <button class="btn btn-block" style="background:#156947;border-color:#156947;" type="submit">Send Split Requests</button>
      </form>
    </div>
  </section>

  <%-- ===================== PANEL 4: REQUESTS & COLLECT ===================== --%>
  <section class="up-panel ${activeTab == 'requests' ? 'active' : ''}" id="panel-requests">
    <div class="up-card">
      <div class="up-card-title"><span>Incoming Requests</span><span class="badge badge-pending">${pendingCollectCount} pending</span></div>
      <c:forEach items="${incomingRequests}" var="r">
        <div class="list-row" style="flex-direction:column;align-items:stretch;">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;">
            <div>
              <strong><c:out value="${r.requesterName}"/></strong> <span class="mono muted">(<c:out value="${r.requesterUpi}"/>)</span>
              <div class="muted" style="font-size:12.5px;"><c:out value="${r.note}"/> &middot; <span class="mono"><c:out value="${r.requestRef}"/></span></div>
            </div>
            <div style="text-align:right;">
              <strong class="text-red">₹ <fmt:formatNumber value="${r.amount}" minFractionDigits="2" maxFractionDigits="2"/></strong>
              <div><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span></div>
            </div>
          </div>
          <c:if test="${r.status == 'PENDING'}">
            <div class="row-actions" style="margin-top:8px;">
              <form class="inline-form" method="post" action="${pageContext.request.contextPath}/upi" data-submit-lock="Paying…">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="approveCollect">
                <input type="hidden" name="requestId" value="${r.requestId}">
                <input type="hidden" name="idempotencyKey" value="COL-${r.requestRef}">
                <select name="fromAccountId" aria-label="Debit account">
                  <c:forEach items="${accounts}" var="a"><option value="${a.accountId}"><c:out value="${a.accountNumber}"/></option></c:forEach>
                </select>
                <input type="password" name="pin" maxlength="4" inputmode="numeric" required placeholder="PIN" style="max-width:74px;">
                <button class="btn btn-sm btn-success" type="submit">Pay</button>
              </form>
              <form class="inline-form" method="post" action="${pageContext.request.contextPath}/upi">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="declineCollect">
                <input type="hidden" name="requestId" value="${r.requestId}">
                <button class="btn btn-sm btn-danger" type="submit">Decline</button>
              </form>
            </div>
          </c:if>
        </div>
      </c:forEach>
      <c:if test="${empty incomingRequests}"><p class="empty-state">All caught up — no incoming payment requests.</p></c:if>
    </div>

    <div class="up-card">
      <div class="up-card-title"><span>Request Money (Collect)</span></div>
      <form method="post" action="${pageContext.request.contextPath}/upi" data-submit-lock="Sending…">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" name="action" value="collect">
        <div class="form-grid cols-3">
          <div class="field"><label for="payerUpiId">Payer UPI ID</label><input id="payerUpiId" name="payerUpiId" required placeholder="rahul@unity"></div>
          <div class="field"><label for="colAmt">Amount (₹)</label><input id="colAmt" type="number" name="amount" min="1" step="0.01" required placeholder="500"></div>
          <div class="field"><label for="colNote">Reason</label><input id="colNote" name="note" maxlength="100" placeholder="Cab share"></div>
        </div>
        <button class="btn btn-secondary" type="submit">Send Request</button>
      </form>

      <c:if test="${not empty outgoingRequests}">
        <div style="margin-top:18px;border-top:1px solid var(--up-line-soft);padding-top:12px;">
          <h3 style="font-size:14px;font-weight:700;margin-bottom:8px;">Sent Requests &amp; Split Tracker</h3>
          <c:forEach items="${outgoingRequests}" var="o">
            <div class="list-row">
              <div><strong><c:out value="${o.payerName}"/></strong> <span class="mono muted">(<c:out value="${o.payerUpi}"/>)</span><div class="muted" style="font-size:12px;"><c:out value="${o.note}"/></div></div>
              <div style="text-align:right;"><strong>₹ <fmt:formatNumber value="${o.amount}" minFractionDigits="2" maxFractionDigits="2"/></strong><div><span class="badge badge-${fn:toLowerCase(o.status)}"><c:out value="${o.status}"/></span></div></div>
            </div>
          </c:forEach>
        </div>
      </c:if>
    </div>
  </section>

  <%-- ===================== PANEL 5: MY QR CODE ===================== --%>
  <section class="up-panel ${activeTab == 'qr' ? 'active' : ''}" id="panel-qr">
    <div class="up-card" style="text-align:center;">
      <div class="up-card-title" style="justify-content:center;"><span>My Unity Pay QR Standee</span></div>
      <c:if test="${not empty myHandle}">
        <div style="display:inline-block;padding:20px;border:1px solid var(--up-line);border-radius:18px;background:#fff;box-shadow:0 8px 24px rgba(20,27,25,.08);">
          <img id="myQrImg"
               data-base-url="${pageContext.request.contextPath}/upi-qr?pa=${myHandle.upiId}&amp;pn=${fn:escapeXml(myHandle.displayName)}"
               src="${pageContext.request.contextPath}/upi-qr?pa=${myHandle.upiId}&amp;pn=${fn:escapeXml(myHandle.displayName)}"
               alt="Unity Pay QR Code" width="220" height="220" style="display:block;width:220px;height:220px;">
        </div>
        <div style="margin-top:12px;">
          <strong style="font-size:17px;"><c:out value="${myHandle.displayName}"/></strong>
          <div class="mono muted"><c:out value="${myHandle.upiId}"/></div>
          <div id="qrAmtLabel" style="font-size:12.5px;color:#156947;font-weight:600;margin-top:4px;">Any amount (open QR)</div>
        </div>
        <div class="field" style="max-width:240px;margin:14px auto;">
          <label for="qrFixedAmt">Optional fixed amount (₹)</label>
          <input id="qrFixedAmt" type="number" min="1" step="0.01" placeholder="e.g. 500">
        </div>
        <div class="form-actions" style="justify-content:center;">
          <a id="myQrDownload" class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/upi-qr?pa=${myHandle.upiId}&amp;pn=${fn:escapeXml(myHandle.displayName)}" download="unity-pay-qr.svg">Download QR</a>
          <button type="button" class="btn btn-sm" style="background:#156947;border-color:#156947;" id="shareQrBtn" data-vpa="${myHandle.upiId}">Share UPI ID</button>
          <button type="button" class="btn btn-sm btn-secondary" data-print-page>Print Standee</button>
        </div>
      </c:if>
    </div>
  </section>

  <%-- ===================== PANEL 6: HISTORY ===================== --%>
  <section class="up-panel ${activeTab == 'history' ? 'active' : ''}" id="panel-history">
    <div class="up-card">
      <div class="up-card-title"><span>UPI &amp; QR History</span><a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/transactions">Full Bank Ledger</a></div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Ref</th><th>Type</th><th class="num">Amount</th><th>Date</th><th>Note</th><th>Receipt</th></tr></thead>
          <tbody>
            <c:forEach items="${upiTxns}" var="t">
              <c:set var="isCredit" value="${t.transactionType == 'DEPOSIT' || t.transactionType == 'TRANSFER_CREDIT'}"/>
              <tr>
                <td class="mono"><strong><c:out value="${t.referenceNumber}"/></strong></td>
                <td><span class="badge badge-${fn:toLowerCase(t.transactionType)}"><c:out value="${fn:replace(t.transactionType, '_', ' ')}"/></span></td>
                <td class="num ${isCredit ? 'text-green' : 'text-red'}">${isCredit ? '+' : '-'}₹ <fmt:formatNumber value="${t.amount}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td><fmt:formatDate value="${t.transactionDate}" pattern="dd MMM, HH:mm"/></td>
                <td><c:out value="${t.description}"/></td>
                <td><a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/receipt?ref=${t.referenceNumber}">PDF</a></td>
              </tr>
            </c:forEach>
            <c:if test="${empty upiTxns}"><tr><td colspan="6" class="empty-state">No UPI payments yet.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</main>

<%-- Floating FamPay-style Bottom Dock --%>
<nav class="up-dock" aria-label="Unity Pay app tabs">
  <button type="button" class="up-dock-btn ${activeTab == 'home' ? 'active' : ''}" data-up-tab="home"><svg class="icon" aria-hidden="true"><use href="#i-dashboard"/></svg><span class="lbl">Pay</span></button>
  <button type="button" class="up-dock-btn ${activeTab == 'scan' ? 'active' : ''}" data-up-tab="scan"><svg class="icon" aria-hidden="true"><use href="#i-eye"/></svg><span class="lbl">Scan</span></button>
  <button type="button" class="up-dock-btn ${activeTab == 'split' ? 'active' : ''}" data-up-tab="split"><svg class="icon" aria-hidden="true"><use href="#i-users"/></svg><span class="lbl">Split</span></button>
  <button type="button" class="up-dock-btn ${activeTab == 'requests' ? 'active' : ''}" data-up-tab="requests"><svg class="icon" aria-hidden="true"><use href="#i-deposit"/></svg><span class="lbl">Requests</span><c:if test="${pendingCollectCount > 0}"><span class="up-dock-badge">${pendingCollectCount}</span></c:if></button>
  <button type="button" class="up-dock-btn ${activeTab == 'qr' ? 'active' : ''}" data-up-tab="qr"><svg class="icon" aria-hidden="true"><use href="#i-copy"/></svg><span class="lbl">My QR</span></button>
  <button type="button" class="up-dock-btn ${activeTab == 'history' ? 'active' : ''}" data-up-tab="history"><svg class="icon" aria-hidden="true"><use href="#i-swap"/></svg><span class="lbl">History</span></button>
</nav>

<%-- Payment Success Animation Overlay (triggered when ?paid=<REF> is present!) --%>
<c:if test="${not empty paidReceipt}">
  <div class="pay-overlay" id="payOverlay" role="dialog" aria-modal="true" aria-labelledby="paySuccessTitle">
    <div class="pay-sheet">
      <div class="pay-check-wrap">
        <div class="pay-pulse"></div>
        <svg class="pay-check-svg" viewBox="0 0 88 88" aria-hidden="true">
          <circle class="pay-check-circle" cx="44" cy="44" r="36"/>
          <path class="pay-check-tick" d="M28 45 L39 56 L61 33"/>
        </svg>
      </div>
      <div style="font-size:12px;font-weight:700;letter-spacing:.08em;text-transform:uppercase;color:#156947;" id="paySuccessTitle">Payment Successful (Simulated)</div>
      <div class="pay-amt">₹ <fmt:formatNumber value="${paidReceipt.amount}" minFractionDigits="2" maxFractionDigits="2"/></div>
      <div class="muted" style="font-size:13px;"><c:out value="${paidReceipt.description}"/></div>
      <div class="pay-meta">
        <div class="pay-meta-row"><span>UPI Reference</span><strong class="mono"><c:out value="${paidReceipt.referenceNumber}"/></strong></div>
        <div class="pay-meta-row"><span>Account</span><strong class="mono"><c:out value="${paidReceipt.accountNumber}"/></strong></div>
        <div class="pay-meta-row"><span>Balance After</span><strong>₹ <fmt:formatNumber value="${paidReceipt.balanceAfter}" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
        <div class="pay-meta-row"><span>Status</span><strong class="text-green">DEMO / COMPLETED</strong></div>
      </div>
      <div class="pay-actions">
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/receipt?ref=${paidReceipt.referenceNumber}">PDF Receipt</a>
        <button type="button" class="btn btn-secondary" id="payShareBtn" data-share-text="Unity Pay (DEMO) Paid ₹${paidReceipt.amount} · Ref: ${paidReceipt.referenceNumber} · ${fn:escapeXml(paidReceipt.description)}">Share Receipt</button>
        <button type="button" class="btn btn-gold" id="paySplitBtn" data-amt="${paidReceipt.amount}" data-note="${fn:escapeXml(paidReceipt.description)}">Split This Bill</button>
        <button type="button" class="btn" style="background:#156947;border-color:#156947;" id="payDoneBtn">Done</button>
      </div>
    </div>
  </div>
</c:if>

<script src="${pageContext.request.contextPath}/js/app.js?v=20261225u3"></script>
<script src="${pageContext.request.contextPath}/js/unity-pay.js?v=20261225u4"></script>
<script src="${pageContext.request.contextPath}/js/pwa.js?v=20261225u4"></script>
</body>
</html>
