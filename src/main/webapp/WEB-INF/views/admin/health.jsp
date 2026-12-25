<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<c:set var="pageTitle" value="Health &amp; Production Readiness" scope="request"/>
<jsp:include page="../common/admin-start.jspf"/>

<div class="page-heading">
  <div>
    <h1 class="page-title">System Health &amp; Production Readiness</h1>
    <p class="page-subtitle">Live p50 / p95 / p99 endpoint telemetry, DB health check, and 35-Practice engineering scorecard.</p>
  </div>
  <div class="page-actions">
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/health" target="_blank">JSON /health Probe</a>
  </div>
</div>

<div class="stats-grid">
  <div class="stat-card">
    <div class="stat-top">Database Health <span class="stat-icon ${dbOk ? 'is-green' : 'is-red'}"><svg class="icon" aria-hidden="true"><use href="#i-check-circle"/></svg></span></div>
    <div class="stat-value"><c:out value="${dbOk ? 'UP' : 'DOWN'}"/></div>
    <div class="stat-note">SELECT 1 latency: <c:out value="${dbLatencyMs}"/> ms</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">Server Uptime <span class="stat-icon"><svg class="icon" aria-hidden="true"><use href="#i-clock"/></svg></span></div>
    <div class="stat-value"><c:out value="${uptimeSec}"/>s</div>
    <div class="stat-note"><c:out value="${totalRequests}"/> requests tracked</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">5xx Errors <span class="stat-icon ${errors5xx == 0 ? 'is-green' : 'is-red'}"><svg class="icon" aria-hidden="true"><use href="#i-alert"/></svg></span></div>
    <div class="stat-value"><c:out value="${errors5xx}"/></div>
    <div class="stat-note">Server error count since boot</div>
  </div>
  <div class="stat-card">
    <div class="stat-top">Rate-Limit Blocks <span class="stat-icon is-gold"><svg class="icon" aria-hidden="true"><use href="#i-shield"/></svg></span></div>
    <div class="stat-value"><c:out value="${rateLimited429}"/></div>
    <div class="stat-note">HTTP 429 responses served</div>
  </div>
</div>

<div class="card">
  <h2 class="card-title">Endpoint Latency Percentiles (p50 / p95 / p99)</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Endpoint Path</th><th class="num">Samples</th><th class="num">p50 (ms)</th><th class="num">p95 (ms)</th><th class="num">p99 (ms)</th><th class="num">Max (ms)</th></tr></thead>
      <tbody>
        <c:forEach items="${endpoints}" var="e">
          <tr>
            <td class="mono"><strong><c:out value="${e.path}"/></strong></td>
            <td class="num"><c:out value="${e.count}"/></td>
            <td class="num"><c:out value="${e.p50}"/></td>
            <td class="num ${e.p95 > 500 ? 'text-red' : 'text-green'}"><c:out value="${e.p95}"/></td>
            <td class="num"><c:out value="${e.p99}"/></td>
            <td class="num"><c:out value="${e.max}"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty endpoints}"><tr><td colspan="6" class="empty-state">No requests sampled yet.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<div class="card">
  <h2 class="card-title">35-Practice Production Readiness Scorecard</h2>
  <p class="card-note">Honest status of practices implemented in this single-node academic/local deployment vs. cloud-scale items deferred until needed.</p>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Category</th><th>Implemented Here</th><th>Deferred (Scale-Dependent / Infra)</th></tr></thead>
      <tbody>
        <tr>
          <td><strong>01 · FAST</strong></td>
          <td>Debounced UPI lookup API (300ms), skeleton loading states, DB-indexed queries without N+1 loops, Tomcat gzip compression, paginated queues.</td>
          <td>Redis distributed cache, CDN Brotli, external WebP photo pipeline (no user photo uploads yet).</td>
        </tr>
        <tr>
          <td><strong>02 · LOOKS GOOD</strong></td>
          <td>Non-neon private-bank UI, duplicate-submit locking, reserved aspect-ratio QR &amp; charts (zero CLS), responsive tables, actionable empty states, EMI range sliders.</td>
          <td>Real-user RUM Core Web Vitals collector.</td>
        </tr>
        <tr>
          <td><strong>03 · SECURE</strong></td>
          <td>BCrypt password &amp; PIN hashing, env-var DB secrets, strict RBAC (ADMIN vs MANAGER on /admin/limits), prepared statements, c:out XSS escaping, HTTP 429 rate limiter, HttpOnly + SameSite=Lax cookies, CSRF tokens.</td>
          <td>Argon2id migration &amp; HTTPS Secure cookie flag (enable in prod behind TLS).</td>
        </tr>
        <tr>
          <td><strong>04 · SCALABLE</strong></td>
          <td>DB-backed idempotency keys (idempotency_keys SHA-256 payload check), JDBC transactions with ascending row-lock order, /health probe.</td>
          <td>Horizontal autoscaling, load balancer, Redis session store, background queues &amp; circuit breakers (not needed for single node).</td>
        </tr>
        <tr>
          <td><strong>05 · RELIABLE</strong></td>
          <td>scripts/backup_db.ps1 automated backup utility, structured JSON logs (ObservabilityFilter), X-Request-Id correlation headers, live p50/p95/p99 latency console, smoke test checks.</td>
          <td>Canary rollouts, external APM/log shipper, scheduled offsite restore drills.</td>
        </tr>
      </tbody>
    </table>
  </div>
</div>

<jsp:include page="../common/end.jspf"/>
