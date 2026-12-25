/* Unity Bank front-end engine. Pure vanilla JavaScript (CSP script-src 'self' compliant). */
document.addEventListener('DOMContentLoaded', function () {

  var PALETTE = ['#1e3152', '#2653ab', '#146c47', '#996b1f', '#ad2938', '#4f648a'];

  function formatInr(num) {
    if (isNaN(num)) { return '0.00'; }
    return Number(num).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }

  /* 1. Mobile navigation drawer */
  var toggle = document.querySelector('[data-menu-toggle]');
  var side = document.querySelector('.sidebar');
  if (toggle && side) {
    var backdrop = document.createElement('div');
    backdrop.className = 'sidebar-backdrop';
    document.body.appendChild(backdrop);

    var setMenu = function (open) {
      side.classList.toggle('open', open);
      backdrop.classList.toggle('show', open);
      toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
    };
    toggle.addEventListener('click', function () { setMenu(!side.classList.contains('open')); });
    backdrop.addEventListener('click', function () { setMenu(false); });
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { setMenu(false); } });
    window.addEventListener('resize', function () { if (window.innerWidth > 900) { setMenu(false); } });
  }

  /* 2. Confirmation dialogs */
  document.querySelectorAll('[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!confirm(form.getAttribute('data-confirm'))) { e.preventDefault(); }
    });
  });

  /* 3. Password / PIN visibility toggle */
  document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var input = document.getElementById(btn.getAttribute('data-toggle-password'));
      if (!input) { return; }
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.setAttribute('aria-label', show ? 'Hide value' : 'Show value');
      btn.setAttribute('aria-pressed', show ? 'true' : 'false');
    });
  });

  /* 4. Password strength meter */
  document.querySelectorAll('[data-strength-for]').forEach(function (meter) {
    var input = document.getElementById(meter.getAttribute('data-strength-for'));
    var fill = meter.querySelector('.strength-fill');
    var text = meter.querySelector('.strength-text');
    if (!input || !fill || !text) { return; }

    input.addEventListener('input', function () {
      var val = input.value || '';
      var score = 0;
      if (val.length >= 8) { score++; }
      if (/[a-z]/.test(val) && /[A-Z]/.test(val)) { score++; }
      if (/\d/.test(val)) { score++; }
      if (/[^A-Za-z0-9]/.test(val)) { score++; }

      var widths = ['0%', '28%', '54%', '80%', '100%'];
      var colors = ['#e2e4ea', '#ad2938', '#945d0a', '#2653ab', '#146c47'];
      var labels = ['Enter at least 8 characters', 'Weak password', 'Fair password', 'Good password', 'Strong password'];
      fill.style.width = val.length === 0 ? '0%' : widths[score];
      fill.style.background = colors[score];
      text.textContent = val.length === 0 ? labels[0] : labels[score];
    });
  });

  /* 5. Demo credential quick-fill buttons */
  document.querySelectorAll('[data-demo-fill]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var userField = document.getElementById(btn.getAttribute('data-user-field') || 'email');
      var passField = document.getElementById(btn.getAttribute('data-pass-field') || 'password');
      if (userField) { userField.value = btn.getAttribute('data-user') || ''; }
      if (passField) { passField.value = btn.getAttribute('data-pass') || ''; }
      if (userField) { userField.focus(); }
    });
  });

  /* 6. Account number mask/reveal & copy-to-clipboard */
  document.querySelectorAll('[data-mask-toggle]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var target = document.getElementById(btn.getAttribute('data-mask-toggle'));
      if (!target) { return; }
      var full = target.getAttribute('data-full') || '';
      var masked = target.getAttribute('data-masked') || full;
      var revealed = target.getAttribute('data-revealed') === 'true';
      target.textContent = revealed ? masked : full;
      target.setAttribute('data-revealed', revealed ? 'false' : 'true');
      btn.setAttribute('title', revealed ? 'Show full number' : 'Mask number');
    });
  });

  document.querySelectorAll('[data-copy]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var text = btn.getAttribute('data-copy');
      if (!text) { return; }
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(function () {
          var prev = btn.getAttribute('title') || 'Copy';
          btn.setAttribute('title', 'Copied!');
          btn.classList.add('is-copied');
          setTimeout(function () {
            btn.setAttribute('title', prev);
            btn.classList.remove('is-copied');
          }, 1400);
        });
      }
    });
  });

  /* 7. Quick amount chips */
  document.querySelectorAll('[data-amount-chip]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var targetId = btn.getAttribute('data-target') || 'amount';
      var input = document.getElementById(targetId);
      if (!input) { return; }
      var addVal = parseFloat(btn.getAttribute('data-amount-chip'));
      var mode = btn.getAttribute('data-mode') || 'add';
      var current = parseFloat(input.value) || 0;
      var next = mode === 'set' ? addVal : current + addVal;
      input.value = Math.round(next * 100) / 100;
      input.dispatchEvent(new Event('input', { bubbles: true }));
    });
  });

  /* 8. Beneficiary picker + quick-pick chips on transfer form */
  var picker = document.getElementById('beneficiaryPicker');
  var destination = document.getElementById('toAccountNumber');
  if (picker && destination) {
    picker.addEventListener('change', function () {
      if (picker.value) {
        destination.value = picker.value;
        destination.dispatchEvent(new Event('input', { bubbles: true }));
      }
    });
  }
  document.querySelectorAll('[data-pick-beneficiary]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var acct = btn.getAttribute('data-pick-beneficiary');
      if (destination && acct) {
        destination.value = acct;
        if (picker) { picker.value = acct; }
        destination.dispatchEvent(new Event('input', { bubbles: true }));
      }
    });
  });

  /* 9. Live Deposit / Withdraw / Transfer Preview */
  var txForm = document.querySelector('[data-tx-preview]');
  if (txForm) {
    var txMode = txForm.getAttribute('data-tx-preview'); // deposit | withdraw | transfer
    var acctSel = txForm.querySelector('select[name="accountId"], select[name="fromAccountId"]');
    var amtInput = txForm.querySelector('input[name="amount"]');
    var balEl = document.getElementById('pvBalance');
    var limEl = document.getElementById('pvLimit');
    var afterEl = document.getElementById('pvAfter');
    var warnEl = document.getElementById('pvWarn');

    var updatePreview = function () {
      if (!acctSel || !amtInput) { return; }
      var opt = acctSel.options[acctSel.selectedIndex];
      var bal = opt && opt.getAttribute('data-balance') ? parseFloat(opt.getAttribute('data-balance')) : NaN;
      var lim = opt && opt.getAttribute('data-limit') ? parseFloat(opt.getAttribute('data-limit')) : NaN;
      var amt = parseFloat(amtInput.value);

      if (balEl) { balEl.textContent = isNaN(bal) ? 'Select an account' : '₹ ' + formatInr(bal); }
      if (limEl) { limEl.textContent = isNaN(lim) ? '—' : '₹ ' + formatInr(lim); }

      if (!isNaN(bal) && !isNaN(amt) && amt > 0) {
        var after = txMode === 'deposit' ? bal + amt : bal - amt;
        if (afterEl) { afterEl.textContent = '₹ ' + formatInr(after); }
        if (warnEl) {
          var msg = '';
          if (txMode !== 'deposit' && amt > bal) {
            msg = 'Amount exceeds available account balance.';
          } else if (txMode !== 'deposit' && !isNaN(lim) && amt > lim) {
            msg = 'Amount exceeds remaining daily limit (₹ ' + formatInr(lim) + ').';
          }
          warnEl.textContent = msg;
          warnEl.style.display = msg ? 'block' : 'none';
        }
      } else {
        if (afterEl) { afterEl.textContent = isNaN(bal) ? '—' : '₹ ' + formatInr(bal); }
        if (warnEl) { warnEl.style.display = 'none'; }
      }
    };
    if (acctSel) { acctSel.addEventListener('change', updatePreview); }
    if (amtInput) { amtInput.addEventListener('input', updatePreview); }
    updatePreview();
  }

  /* 10. Live Loan EMI Calculator + Loan Product Rate Cards */
  var rateCards = document.querySelectorAll('[data-loan-rate-card]');
  var loanTypeSel = document.getElementById('loanType');
  var emiTypeSel = document.getElementById('emiType');
  var emiAmtInput = document.getElementById('emiAmount');
  var emiTenureInput = document.getElementById('emiTenure');
  var liveEmiVal = document.getElementById('liveEmiValue');
  var liveEmiRate = document.getElementById('liveEmiRate');
  var liveEmiInterest = document.getElementById('liveEmiInterest');
  var liveEmiTotal = document.getElementById('liveEmiTotal');
  var livePrincipalBar = document.getElementById('livePrincipalBar');

  var ratesMap = {};
  rateCards.forEach(function (card) {
    var code = card.getAttribute('data-loan-rate-card');
    var pct = parseFloat(card.getAttribute('data-rate'));
    if (code && !isNaN(pct)) { ratesMap[code] = pct; }

    card.addEventListener('click', function () {
      rateCards.forEach(function (c) { c.classList.remove('active'); });
      card.classList.add('active');
      if (loanTypeSel) { loanTypeSel.value = code; }
      if (emiTypeSel) { emiTypeSel.value = code; }
      updateLiveEmi();
    });
  });

  function updateLiveEmi() {
    if (!emiTypeSel || !emiAmtInput || !emiTenureInput || !liveEmiVal) { return; }
    var type = emiTypeSel.value;
    var rate = ratesMap[type] || 10.5;
    var P = parseFloat(emiAmtInput.value) || 0;
    var n = parseInt(emiTenureInput.value, 10) || 0;

    if (liveEmiRate) { liveEmiRate.textContent = rate.toFixed(2) + '% p.a.'; }
    if (P <= 0 || n <= 0) {
      liveEmiVal.textContent = '—';
      if (liveEmiInterest) { liveEmiInterest.textContent = '—'; }
      if (liveEmiTotal) { liveEmiTotal.textContent = '—'; }
      if (livePrincipalBar) { livePrincipalBar.style.width = '100%'; }
      return;
    }
    var r = rate / 1200;
    var factor = Math.pow(1 + r, n);
    var emi = (P * r * factor) / (factor - 1);
    var total = emi * n;
    var interest = total - P;
    var principalPct = total > 0 ? Math.max(5, Math.min(95, (P / total) * 100)) : 100;

    liveEmiVal.textContent = '₹ ' + formatInr(emi);
    if (liveEmiInterest) { liveEmiInterest.textContent = '₹ ' + formatInr(interest); }
    if (liveEmiTotal) { liveEmiTotal.textContent = '₹ ' + formatInr(total); }
    if (livePrincipalBar) { livePrincipalBar.style.width = principalPct.toFixed(1) + '%'; }
  }
  if (emiTypeSel && emiAmtInput && emiTenureInput) {
    emiTypeSel.addEventListener('change', updateLiveEmi);
    emiAmtInput.addEventListener('input', updateLiveEmi);
    emiTenureInput.addEventListener('input', updateLiveEmi);
    updateLiveEmi();
  }

  /* 11. Live Savings Interest Estimator (accounts.jsp) */
  var savPrincipal = document.getElementById('savCalcPrincipal');
  var savMonths = document.getElementById('savCalcMonths');
  var savOut = document.getElementById('savCalcInterest');
  var savMaturity = document.getElementById('savCalcMaturity');
  var savAcctSel = document.getElementById('savCalcAccount');
  function updateSavingsCalc() {
    if (!savPrincipal || !savMonths || !savOut) { return; }
    var p = parseFloat(savPrincipal.value) || 0;
    var m = parseInt(savMonths.value, 10) || 0;
    if (p <= 0 || m <= 0) {
      savOut.textContent = '—';
      if (savMaturity) { savMaturity.textContent = '—'; }
      return;
    }
    var interest = (p * 4.0 * m) / 1200;
    savOut.textContent = '₹ ' + formatInr(interest);
    if (savMaturity) { savMaturity.textContent = '₹ ' + formatInr(p + interest); }
  }
  if (savAcctSel && savPrincipal) {
    savAcctSel.addEventListener('change', function () {
      var opt = savAcctSel.options[savAcctSel.selectedIndex];
      var bal = opt ? opt.getAttribute('data-balance') : '';
      if (bal) {
        savPrincipal.value = bal;
        updateSavingsCalc();
      }
    });
  }
  if (savPrincipal && savMonths) {
    savPrincipal.addEventListener('input', updateSavingsCalc);
    savMonths.addEventListener('input', updateSavingsCalc);
    updateSavingsCalc();
  }

  /* 12. Date preset buttons on /transactions */
  var fromInput = document.getElementById('from');
  var toInput = document.getElementById('to');
  function toIsoDate(d) {
    var y = d.getFullYear();
    var m = String(d.getMonth() + 1).padStart(2, '0');
    var day = String(d.getDate()).padStart(2, '0');
    return y + '-' + m + '-' + day;
  }
  document.querySelectorAll('[data-date-preset]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      if (!fromInput || !toInput) { return; }
      var now = new Date();
      var preset = btn.getAttribute('data-date-preset');
      var start = new Date(now);
      if (preset === '7d') { start.setDate(now.getDate() - 6); }
      else if (preset === '30d') { start.setDate(now.getDate() - 29); }
      else if (preset === 'month') { start = new Date(now.getFullYear(), now.getMonth(), 1); }
      fromInput.value = toIsoDate(start);
      toInput.value = toIsoDate(now);
    });
  });

  /* 13. Print & CSV export buttons */
  document.querySelectorAll('[data-print-page]').forEach(function (btn) {
    btn.addEventListener('click', function () { window.print(); });
  });

  document.querySelectorAll('[data-export-csv]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var tableId = btn.getAttribute('data-export-csv');
      var table = document.getElementById(tableId);
      if (!table) { return; }
      var skipLast = table.getAttribute('data-csv-skip-last') === 'true';
      var rows = [];
      table.querySelectorAll('tr').forEach(function (tr) {
        if (tr.querySelector('.empty-state')) { return; }
        var cells = Array.prototype.slice.call(tr.children);
        if (skipLast && cells.length > 1) { cells.pop(); }
        var line = cells.map(function (c) {
          var txt = (c.textContent || '').replace(/\s+/g, ' ').trim();
          return '"' + txt.replace(/"/g, '""') + '"';
        }).join(',');
        if (line) { rows.push(line); }
      });
      if (!rows.length) { return; }
      var blob = new Blob([rows.join('\r\n')], { type: 'text/csv;charset=utf-8;' });
      var url = URL.createObjectURL(blob);
      var a = document.createElement('a');
      a.href = url;
      a.download = btn.getAttribute('data-filename') || 'unitybank-export.csv';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    });
  });

  /* 14. Responsive stacked tables */
  document.querySelectorAll('.table-wrap table').forEach(function (table) {
    var heads = Array.prototype.map.call(table.querySelectorAll('thead th'), function (th) {
      return th.textContent.trim();
    });
    if (!heads.length) { return; }
    table.querySelectorAll('tbody tr').forEach(function (row) {
      Array.prototype.forEach.call(row.children, function (cell, i) {
        if (cell.tagName === 'TD' && !cell.hasAttribute('colspan') && heads[i]) {
          cell.setAttribute('data-label', heads[i]);
        }
      });
    });
    table.classList.add('is-stacked');
  });

  /* 15. Pure Canvas Charts (non-neon institutional palette) */
  function parseSeries(el) {
    var rawLabels = (el.getAttribute('data-labels') || '').split('|').filter(function (s) { return s.length > 0; });
    var rawValues = (el.getAttribute('data-values') || '').split('|').map(function (v) {
      var n = parseFloat(v);
      return isNaN(n) ? 0 : n;
    });
    return { labels: rawLabels, values: rawValues.slice(0, rawLabels.length) };
  }

  function drawBarChart(canvas, labels, values, color, progress) {
    if (progress === undefined) { progress = 1; }
    var box = canvas.parentElement;
    var dpr = window.devicePixelRatio || 1;
    var w = Math.max(260, box.clientWidth || 320);
    var h = Math.max(180, box.clientHeight || 220);
    canvas.width = w * dpr;
    canvas.height = h * dpr;
    var ctx = canvas.getContext('2d');
    ctx.scale(dpr, dpr);
    ctx.clearRect(0, 0, w, h);

    if (!labels.length) {
      ctx.fillStyle = '#64728a';
      ctx.font = '13px "Segoe UI", sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('No activity recorded yet', w / 2, h / 2);
      return;
    }

    var pad = { top: 24, right: 16, bottom: 34, left: 36 };
    var plotW = w - pad.left - pad.right;
    var plotH = h - pad.top - pad.bottom;
    var rawMax = Math.max.apply(null, values.concat([1]));
    var yMax = Math.ceil(rawMax);
    var step = yMax <= 4 ? 1 : Math.ceil(yMax / 4);
    var stepCount = Math.max(1, Math.ceil(yMax / step));
    yMax = stepCount * step;

    ctx.strokeStyle = '#eef0f4';
    ctx.lineWidth = 1;
    ctx.fillStyle = '#64728a';
    ctx.font = '11px "Segoe UI", sans-serif';
    ctx.textAlign = 'right';
    for (var s = 0; s <= stepCount; s++) {
      var y = pad.top + (plotH * s) / stepCount;
      var tick = yMax - s * step;
      ctx.beginPath();
      ctx.moveTo(pad.left, y);
      ctx.lineTo(w - pad.right, y);
      ctx.stroke();
      ctx.fillText(String(tick), pad.left - 8, y + 4);
    }

    var months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
    var slot = plotW / labels.length;
    var barW = Math.min(38, Math.max(14, slot * 0.56));
    for (var i = 0; i < labels.length; i++) {
      var val = values[i] || 0;
      var barH = (val / yMax) * plotH * progress;
      var x = pad.left + slot * i + (slot - barW) / 2;
      var yTop = pad.top + plotH - barH;

      ctx.fillStyle = color || PALETTE[1];
      ctx.beginPath();
      var r = Math.min(5, barW / 2, barH);
      if (barH > 0) {
        ctx.moveTo(x, yTop + barH);
        ctx.lineTo(x, yTop + r);
        ctx.quadraticCurveTo(x, yTop, x + r, yTop);
        ctx.lineTo(x + barW - r, yTop);
        ctx.quadraticCurveTo(x + barW, yTop, x + barW, yTop + r);
        ctx.lineTo(x + barW, yTop + barH);
        ctx.closePath();
        ctx.fill();
      }

      if (val > 0 && progress > 0.72) {
        ctx.globalAlpha = Math.min(1, (progress - 0.72) / 0.28);
        ctx.fillStyle = '#121b2d';
        ctx.font = '600 11px "Segoe UI", sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(String(Math.round(val * 100) / 100), x + barW / 2, yTop - 6);
        ctx.globalAlpha = 1;
      }

      ctx.fillStyle = '#64728a';
      ctx.font = '11px "Segoe UI", sans-serif';
      ctx.textAlign = 'center';
      var lbl = labels[i];
      if (/^\d{4}-\d{2}-\d{2}$/.test(lbl)) {
        var parts = lbl.split('-');
        lbl = parseInt(parts[2], 10) + ' ' + months[parseInt(parts[1], 10) - 1];
      }
      ctx.fillText(lbl, x + barW / 2, h - 12);
    }
  }

  function drawDoughnutChart(canvas, labels, values, legendEl, progress) {
    if (progress === undefined) { progress = 1; }
    var box = canvas.parentElement;
    var dpr = window.devicePixelRatio || 1;
    var w = Math.max(220, box.clientWidth || 260);
    var h = Math.max(180, box.clientHeight || 200);
    canvas.width = w * dpr;
    canvas.height = h * dpr;
    var ctx = canvas.getContext('2d');
    ctx.scale(dpr, dpr);
    ctx.clearRect(0, 0, w, h);

    var total = values.reduce(function (a, b) { return a + b; }, 0);
    if (!labels.length || total <= 0) {
      ctx.fillStyle = '#64728a';
      ctx.font = '13px "Segoe UI", sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('No records yet', w / 2, h / 2);
      if (legendEl) { legendEl.innerHTML = ''; }
      return;
    }

    var cx = w / 2;
    var cy = h / 2;
    var outerR = Math.min(w, h) * 0.42;
    var innerR = outerR * 0.58;
    var angle = -Math.PI / 2;
    var sweepLimit = Math.PI * 2 * progress;
    var drawn = 0;

    for (var i = 0; i < labels.length; i++) {
      var val = values[i] || 0;
      if (val <= 0 || drawn >= sweepLimit) { continue; }
      var slice = Math.min((val / total) * Math.PI * 2, sweepLimit - drawn);
      ctx.beginPath();
      ctx.arc(cx, cy, outerR, angle, angle + slice);
      ctx.arc(cx, cy, innerR, angle + slice, angle, true);
      ctx.closePath();
      ctx.fillStyle = PALETTE[i % PALETTE.length];
      ctx.fill();
      angle += slice;
      drawn += slice;
    }

    ctx.fillStyle = '#121b2d';
    ctx.font = '700 20px "Segoe UI", sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(total % 1 === 0 ? String(total) : formatInr(total), cx, cy - 6);
    ctx.fillStyle = '#64728a';
    ctx.font = '11px "Segoe UI", sans-serif';
    ctx.fillText('Total', cx, cy + 12);

    if (legendEl) {
      legendEl.innerHTML = '';
      labels.forEach(function (lbl, idx) {
        var item = document.createElement('span');
        item.className = 'legend-item';
        var dot = document.createElement('span');
        dot.className = 'legend-dot';
        dot.style.background = PALETTE[idx % PALETTE.length];
        var txt = document.createElement('span');
        txt.textContent = lbl.replace(/_/g, ' ') + ' (' + (values[idx] % 1 === 0 ? values[idx] : formatInr(values[idx])) + ')';
        item.appendChild(dot);
        item.appendChild(txt);
        legendEl.appendChild(item);
      });
    }
  }

  var reducedMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  function renderAllCharts(animate) {
    var canvases = Array.prototype.slice.call(document.querySelectorAll('canvas[data-chart]'));
    if (!canvases.length) { return; }

    function paint(p) {
      canvases.forEach(function (canvas) {
        var kind = canvas.getAttribute('data-chart');
        var series = parseSeries(canvas);
        var legendId = canvas.getAttribute('data-legend');
        var legendEl = legendId ? document.getElementById(legendId) : null;
        if (kind === 'bar') {
          drawBarChart(canvas, series.labels, series.values, canvas.getAttribute('data-color') || PALETTE[1], p);
        } else if (kind === 'doughnut') {
          drawDoughnutChart(canvas, series.labels, series.values, p === 1 ? legendEl : null, p);
        }
      });
    }

    if (!animate || reducedMotion) {
      paint(1);
      return;
    }
    var start = null;
    var dur = 520;
    function frame(ts) {
      if (!start) { start = ts; }
      var t = Math.min(1, (ts - start) / dur);
      var eased = 1 - Math.pow(1 - t, 3);
      paint(eased);
      if (t < 1) {
        requestAnimationFrame(frame);
      } else {
        paint(1);
      }
    }
    requestAnimationFrame(frame);
  }

  renderAllCharts(true);
  var resizeTimer;
  window.addEventListener('resize', function () {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () { renderAllCharts(false); }, 120);
  });

  /* 15b. Smooth top navigation progress bar & gentle exit fade */
  var navBar = document.createElement('div');
  navBar.className = 'nav-progress';
  document.body.appendChild(navBar);

  window.addEventListener('pageshow', function () {
    document.body.classList.remove('is-leaving');
    navBar.classList.remove('is-active');
  });

  document.addEventListener('click', function (e) {
    if (reducedMotion || e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) { return; }
    var a = e.target.closest ? e.target.closest('a[href]') : null;
    if (!a || a.hasAttribute('data-universe-switch')) { return; }
    var href = a.getAttribute('href') || '';
    if (!href || href.charAt(0) === '#' || a.target === '_blank' || a.hasAttribute('download')) { return; }
    if (href.indexOf('receipt') !== -1 || href.indexOf('pdf') !== -1 || href.indexOf('upi-qr') !== -1) { return; }
    try {
      var targetUrl = new URL(a.href, window.location.href);
      if (targetUrl.origin !== window.location.origin) { return; }
      if (targetUrl.href === window.location.href) { return; }
    } catch (err) { return; }

    navBar.classList.add('is-active');
    if (!CSS.supports || !CSS.supports('view-transition-name: root')) {
      e.preventDefault();
      document.body.classList.add('is-leaving');
      setTimeout(function () { window.location.href = a.href; }, 120);
    }
  });

  /* 15c. Cinematic Two-Universe Switch Curtain (Unity Bank <-> Unity Pay) */
  var switchLinks = document.querySelectorAll('[data-universe-switch]');
  if (switchLinks.length) {
    var curtain = document.createElement('div');
    curtain.className = 'universe-curtain';
    curtain.innerHTML = '<div class="universe-curtain-inner"><div style="font-size:12px;letter-spacing:.12em;text-transform:uppercase;opacity:.75;">Switching Universe</div><h2 id="curtainTitle">Unity Pay</h2><p id="curtainSub">Instant UPI, QR &amp; Split Bills</p></div>';
    document.body.appendChild(curtain);

    switchLinks.forEach(function (link) {
      link.addEventListener('click', function (e) {
        var target = link.getAttribute('data-universe-switch');
        if (reducedMotion || !link.href) { return; }
        e.preventDefault();
        curtain.classList.remove('to-pay', 'to-bank');
        curtain.classList.add(target === 'pay' ? 'to-pay' : 'to-bank');
        var t = document.getElementById('curtainTitle');
        var s = document.getElementById('curtainSub');
        if (t) { t.textContent = target === 'pay' ? 'Unity Pay' : 'Unity Bank'; }
        if (s) { s.textContent = target === 'pay' ? 'UPI · Scannable QR · Split Bills · Collect' : 'Accounts · Deposits · Loans · Statements'; }
        requestAnimationFrame(function () { curtain.classList.add('is-open'); });
        setTimeout(function () { window.location.href = link.href; }, 260);
      });
    });
  }

  /* 16. Duplicate-submission guard for financial forms (Practice #10) */
  document.querySelectorAll('form[data-submit-lock]').forEach(function (form) {
    form.addEventListener('submit', function () {
      var btn = form.querySelector('button[type="submit"]');
      if (!btn || btn.classList.contains('is-busy')) { return; }
      btn.classList.add('is-busy');
      btn.disabled = true;
      btn.textContent = form.getAttribute('data-submit-lock') || 'Processing…';
    });
  });

  /* 17. Range sliders synced with exact Loan EMI numeric inputs (Practice #15) */
  var emiAmtSlider = document.getElementById('emiAmountSlider');
  var emiTenSlider = document.getElementById('emiTenureSlider');
  if (emiAmtSlider && emiAmtInput) {
    emiAmtSlider.addEventListener('input', function () { emiAmtInput.value = emiAmtSlider.value; updateLiveEmi(); });
    emiAmtInput.addEventListener('input', function () { emiAmtSlider.value = emiAmtInput.value; });
  }
  if (emiTenSlider && emiTenureInput) {
    emiTenSlider.addEventListener('input', function () { emiTenureInput.value = emiTenSlider.value; updateLiveEmi(); });
    emiTenureInput.addEventListener('input', function () { emiTenSlider.value = emiTenureInput.value; });
  }

  /* 18. Unity Pay UPI: quick contact / biller chips, QR URI parser & debounced lookup (Practice #2) */
  var toUpiInput = document.getElementById('toUpiId');
  var upiAmountInput = document.getElementById('upiAmount');
  var upiNoteInput = document.getElementById('upiNote');
  var upiStatus = document.getElementById('upiLookupStatus');
  var lookupTimer = null;
  var lookupController = null;

  function triggerUpiLookup() {
    if (!toUpiInput || !upiStatus) { return; }
    var endpoint = toUpiInput.getAttribute('data-upi-lookup');
    var vpa = (toUpiInput.value || '').trim().toLowerCase();
    if (!endpoint || vpa.length < 4 || vpa.indexOf('@') === -1) {
      upiStatus.textContent = 'Enter a @unity ID to verify recipient automatically.';
      upiStatus.className = 'muted';
      return;
    }
    if (lookupController && lookupController.abort) { lookupController.abort(); }
    lookupController = window.AbortController ? new AbortController() : null;
    upiStatus.textContent = 'Verifying recipient…';
    upiStatus.className = 'muted';
    var opts = lookupController ? { signal: lookupController.signal } : {};
    fetch(endpoint + '?pa=' + encodeURIComponent(vpa), opts)
      .then(function (r) { return r.json(); })
      .then(function (data) {
        if (data && data.found) {
          upiStatus.textContent = 'Verified: ' + data.name + ' (' + data.kind.replace(/_/g, ' ') + ')';
          upiStatus.className = 'text-green';
        } else {
          upiStatus.textContent = 'UPI ID not found or inactive.';
          upiStatus.className = 'text-red';
        }
      })
      .catch(function (err) {
        if (err && err.name === 'AbortError') { return; }
        upiStatus.textContent = 'Could not verify right now.';
        upiStatus.className = 'muted';
      });
  }

  if (toUpiInput) {
    toUpiInput.addEventListener('input', function () {
      clearTimeout(lookupTimer);
      lookupTimer = setTimeout(triggerUpiLookup, 300);
    });
  }

  var isUnityPayUniverse = document.body.classList.contains('unity-pay-body');

  if (!isUnityPayUniverse) {
    document.querySelectorAll('[data-upi-pick]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        if (toUpiInput) {
          toUpiInput.value = btn.getAttribute('data-upi-pick') || '';
          triggerUpiLookup();
        }
        var amt = btn.getAttribute('data-upi-amount');
        if (amt && upiAmountInput) { upiAmountInput.value = amt; }
        var nt = btn.getAttribute('data-upi-note');
        if (nt && upiNoteInput) { upiNoteInput.value = nt; }
        if (toUpiInput) { toUpiInput.focus(); }
      });
    });

    var qrPaste = document.getElementById('qrPaste');
    var qrParseBtn = document.getElementById('qrParseBtn');
    if (qrPaste && qrParseBtn) {
      qrParseBtn.addEventListener('click', function () {
        var raw = (qrPaste.value || '').trim();
        var qIdx = raw.indexOf('?');
        if (qIdx === -1) { return; }
        var params = new URLSearchParams(raw.slice(qIdx + 1));
        var pa = params.get('pa');
        var am = params.get('am');
        var tn = params.get('tn');
        if (pa && toUpiInput) {
          toUpiInput.value = pa;
          triggerUpiLookup();
        }
        if (am && upiAmountInput) { upiAmountInput.value = am; }
        if (tn && upiNoteInput) { upiNoteInput.value = tn; }
      });
    }
  }
});
