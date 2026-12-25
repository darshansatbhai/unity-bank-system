/* Unity Pay Universe Engine — Pure vanilla JS (CSP script-src 'self' safe). */
document.addEventListener('DOMContentLoaded', function () {

  var dockBtns = document.querySelectorAll('[data-up-tab]');
  var panels = document.querySelectorAll('.up-panel');

  function activateTab(tabName) {
    if (!tabName) { return; }
    panels.forEach(function (p) {
      p.classList.toggle('active', p.id === 'panel-' + tabName);
    });
    dockBtns.forEach(function (b) {
      if (b.classList.contains('up-dock-btn')) {
        b.classList.toggle('active', b.getAttribute('data-up-tab') === tabName);
      }
    });
    if (tabName !== 'scan') { stopCamera(); }
    if (window.scrollY > 40) { window.scrollTo({ top: 0, behavior: 'smooth' }); }
  }

  dockBtns.forEach(function (btn) {
    btn.addEventListener('click', function () {
      activateTab(btn.getAttribute('data-up-tab'));
    });
  });

  // Honor ?tab=requests|split|scan|qr|history
  var urlParams = new URLSearchParams(window.location.search);
  var initialTab = urlParams.get('tab');
  if (initialTab && document.getElementById('panel-' + initialTab)) {
    activateTab(initialTab);
  }

  // Contacts & merchant chips auto-fill Pay form & jump to Home tab
  document.querySelectorAll('[data-upi-pick]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var toInput = document.getElementById('toUpiId');
      var amtInput = document.getElementById('upiAmount');
      var noteInput = document.getElementById('upiNote');
      if (toInput) {
        toInput.value = btn.getAttribute('data-upi-pick') || '';
        toInput.dispatchEvent(new Event('input', { bubbles: true }));
      }
      var amt = btn.getAttribute('data-upi-amount');
      if (amt && amtInput) { amtInput.value = amt; }
      var note = btn.getAttribute('data-upi-note');
      if (note && noteInput) { noteInput.value = note; }
      activateTab('home');
      setTimeout(function () { if (amtInput && !amtInput.value) { amtInput.focus(); } else if (toInput) { toInput.focus(); } }, 220);
    });
  });

  // QR URI parser (switches cleanly to Pay tab after filling)
  var qrPaste = document.getElementById('qrPaste');
  var qrParseBtn = document.getElementById('qrParseBtn');
  function applyQrPayload(raw) {
    raw = (raw || '').trim();
    var qIdx = raw.indexOf('?');
    var pa = '';
    var am = '';
    var tn = '';
    if (qIdx !== -1) {
      var params = new URLSearchParams(raw.slice(qIdx + 1));
      pa = params.get('pa') || '';
      am = params.get('am') || '';
      tn = params.get('tn') || '';
    } else if (raw.indexOf('@') !== -1) {
      pa = raw;
    }
    if (!pa) { return false; }
    var toInput = document.getElementById('toUpiId');
    var amtInput = document.getElementById('upiAmount');
    var noteInput = document.getElementById('upiNote');
    if (toInput) {
      toInput.value = pa;
      toInput.dispatchEvent(new Event('input', { bubbles: true }));
    }
    if (am && amtInput) { amtInput.value = am; }
    if (tn && noteInput) { noteInput.value = tn; }
    activateTab('home');
    return true;
  }
  if (qrPaste && qrParseBtn) {
    qrParseBtn.addEventListener('click', function () {
      var status = document.getElementById('scanStatus');
      if (!applyQrPayload(qrPaste.value)) {
        if (status) { status.textContent = 'Paste a valid upi://pay?pa=... string or @unity ID.'; }
      }
    });
  }

  // Real Camera QR Scanner (works on HTTPS Android/iOS Chrome via BarcodeDetector)
  var camStream = null;
  var scanLoop = null;
  var scannerBox = document.getElementById('scannerBox');
  var scannerVideo = document.getElementById('scannerVideo');
  var startCamBtn = document.getElementById('startCamBtn');
  var stopCamBtn = document.getElementById('stopCamBtn');
  var scanStatus = document.getElementById('scanStatus');

  function stopCamera() {
    if (scanLoop) { clearInterval(scanLoop); scanLoop = null; }
    if (camStream) {
      camStream.getTracks().forEach(function (t) { t.stop(); });
      camStream = null;
    }
    if (scannerBox) { scannerBox.classList.remove('is-live'); }
    if (startCamBtn) { startCamBtn.hidden = false; }
    if (stopCamBtn) { stopCamBtn.hidden = true; }
  }

  if (startCamBtn && scannerVideo) {
    startCamBtn.addEventListener('click', function () {
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        if (scanStatus) { scanStatus.textContent = 'Camera requires HTTPS & browser support. Use Paste QR or tap a Demo QR card below.'; }
        return;
      }
      navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
        .then(function (stream) {
          camStream = stream;
          scannerVideo.srcObject = stream;
          scannerVideo.play();
          scannerBox.classList.add('is-live');
          startCamBtn.hidden = true;
          if (stopCamBtn) { stopCamBtn.hidden = false; }
          if ('BarcodeDetector' in window) {
            var detector = new window.BarcodeDetector({ formats: ['qr_code'] });
            if (scanStatus) { scanStatus.textContent = 'Scanning… point camera at any Unity Pay QR code.'; }
            scanLoop = setInterval(function () {
              detector.detect(scannerVideo).then(function (codes) {
                if (codes && codes.length && codes[0].rawValue) {
                  if (applyQrPayload(codes[0].rawValue)) { stopCamera(); }
                }
              }).catch(function () {});
            }, 350);
          } else {
            if (scanStatus) { scanStatus.textContent = 'Live camera active. Your browser lacks built-in BarcodeDetector — paste the QR text below to simulate scan.'; }
          }
        })
        .catch(function () {
          if (scanStatus) { scanStatus.textContent = 'Camera permission denied or unavailable. Use Paste QR or tap a Demo QR merchant below.'; }
        });
    });
  }
  if (stopCamBtn) { stopCamBtn.addEventListener('click', stopCamera); }

  // Dynamic Fixed-Amount QR Generator
  var qrFixedAmt = document.getElementById('qrFixedAmt');
  var myQrImg = document.getElementById('myQrImg');
  var myQrDownload = document.getElementById('myQrDownload');
  var qrAmtLabel = document.getElementById('qrAmtLabel');
  if (qrFixedAmt && myQrImg) {
    var baseQrUrl = myQrImg.getAttribute('data-base-url') || '';
    qrFixedAmt.addEventListener('input', function () {
      var v = parseFloat(qrFixedAmt.value);
      var url = baseQrUrl + (v > 0 ? '&am=' + encodeURIComponent(v.toFixed(2)) : '');
      myQrImg.src = url;
      if (myQrDownload) { myQrDownload.href = url; }
      if (qrAmtLabel) { qrAmtLabel.textContent = v > 0 ? 'Fixed amount: ₹ ' + v.toFixed(2) : 'Any amount (open QR)'; }
    });
  }

  // Interactive Split Bill Engine
  var splitTotal = document.getElementById('splitTotal');
  var splitModeSel = document.getElementById('splitMode');
  var includeSelfChk = document.getElementById('includeSelf');
  var splitPreview = document.getElementById('splitPreview');
  var splitContainer = document.getElementById('splitFriendsList');
  var addFriendBtn = document.getElementById('addSplitFriendBtn');
  var addFriendInput = document.getElementById('addSplitFriendInput');

  function updateSplitUI() {
    if (!splitContainer || !splitPreview) { return; }
    var isCustom = splitModeSel && splitModeSel.value === 'custom';
    var total = parseFloat(splitTotal ? splitTotal.value : '0') || 0;
    var checked = [];
    splitContainer.querySelectorAll('.up-split-friend').forEach(function (label) {
      var cb = label.querySelector('input[type="checkbox"]');
      var sh = label.querySelector('.up-split-share');
      var on = cb && cb.checked;
      label.classList.toggle('is-checked', on);
      if (sh) {
        sh.hidden = !(isCustom && on);
        sh.disabled = !(isCustom && on);
      }
      if (on) { checked.push({ cb: cb, sh: sh }); }
    });

    if (!checked.length) {
      splitPreview.textContent = 'Select at least 1 friend to calculate shares.';
      return;
    }
    if (isCustom) {
      var sum = checked.reduce(function (acc, item) {
        return acc + (parseFloat(item.sh ? item.sh.value : '0') || 0);
      }, 0);
      splitPreview.textContent = checked.length + ' friend(s) · Custom shares sum: ₹ ' + sum.toFixed(2)
        + (total > 0 ? ' (Bill total: ₹ ' + total.toFixed(2) + ')' : '');
    } else {
      var div = checked.length + (includeSelfChk && includeSelfChk.checked ? 1 : 0);
      var per = div > 0 ? (total / div) : 0;
      splitPreview.textContent = 'Splitting ₹ ' + total.toFixed(2) + ' across ' + div + ' people → ₹ '
        + per.toFixed(2) + ' per person (' + checked.length + ' request(s) sent)';
    }
  }

  if (splitContainer) {
    splitContainer.addEventListener('change', updateSplitUI);
    splitContainer.addEventListener('input', updateSplitUI);
    if (splitTotal) { splitTotal.addEventListener('input', updateSplitUI); }
    if (splitModeSel) { splitModeSel.addEventListener('change', updateSplitUI); }
    if (includeSelfChk) { includeSelfChk.addEventListener('change', updateSplitUI); }
    updateSplitUI();
  }

  if (addFriendBtn && addFriendInput && splitContainer) {
    addFriendBtn.addEventListener('click', function () {
      var vpa = (addFriendInput.value || '').trim().toLowerCase();
      if (vpa.indexOf('@') === -1) { return; }
      var lbl = document.createElement('label');
      lbl.className = 'up-split-friend is-checked';
      var cb = document.createElement('input');
      cb.type = 'checkbox'; cb.name = 'splitUpi'; cb.value = vpa; cb.checked = true;
      var span = document.createElement('span');
      span.textContent = vpa;
      var sh = document.createElement('input');
      sh.type = 'number'; sh.name = 'splitShare'; sh.className = 'up-split-share';
      sh.min = '1'; sh.step = '0.01'; sh.placeholder = '₹'; sh.hidden = true; sh.disabled = true;
      lbl.appendChild(cb); lbl.appendChild(span); lbl.appendChild(sh);
      splitContainer.appendChild(lbl);
      addFriendInput.value = '';
      updateSplitUI();
    });
  }

  // Payment Success Overlay controls (Done / Share / Split This Payment)
  var payOverlay = document.getElementById('payOverlay');
  var payDoneBtn = document.getElementById('payDoneBtn');
  var paySplitBtn = document.getElementById('paySplitBtn');
  var payShareBtn = document.getElementById('payShareBtn');

  function closePayOverlay(afterFn) {
    if (!payOverlay) { if (afterFn) { afterFn(); } return; }
    payOverlay.classList.add('is-closing');
    setTimeout(function () {
      payOverlay.hidden = true;
      payOverlay.classList.remove('is-closing');
      if (afterFn) { afterFn(); }
    }, 220);
  }

  if (payDoneBtn && payOverlay) {
    payDoneBtn.addEventListener('click', function () {
      closePayOverlay(function () {
        if (window.history && window.history.replaceState) {
          window.history.replaceState({}, '', window.location.pathname);
        }
      });
    });
  }
  if (paySplitBtn && payOverlay) {
    paySplitBtn.addEventListener('click', function () {
      var amt = paySplitBtn.getAttribute('data-amt') || '';
      var note = (paySplitBtn.getAttribute('data-note') || 'Shared payment')
        .replace(/^UPI\s+(Bill\/QR|Collect|Payment):\s*/i, '')
        .slice(0, 70);
      closePayOverlay(function () {
        if (window.history && window.history.replaceState) {
          window.history.replaceState({}, '', window.location.pathname + '?tab=split');
        }
        if (splitTotal && amt) { splitTotal.value = amt; }
        var st = document.getElementById('splitTitle');
        if (st) { st.value = note; }
        activateTab('split');
        updateSplitUI();
      });
    });
  }
  if (payShareBtn) {
    payShareBtn.addEventListener('click', function () {
      var text = payShareBtn.getAttribute('data-share-text') || '';
      if (navigator.share) {
        navigator.share({ title: 'Unity Pay Receipt (DEMO)', text: text }).catch(function () {});
      } else if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(function () {
          payShareBtn.textContent = 'Copied Receipt!';
          setTimeout(function () { payShareBtn.textContent = 'Share Receipt'; }, 1500);
        });
      }
    });
  }

  // Share My QR button
  var shareQrBtn = document.getElementById('shareQrBtn');
  if (shareQrBtn) {
    shareQrBtn.addEventListener('click', function () {
      var vpa = shareQrBtn.getAttribute('data-vpa') || '';
      var text = 'Pay me on Unity Pay (DEMO): ' + vpa + ' — upi://pay?pa=' + vpa;
      if (navigator.share) {
        navigator.share({ title: 'My Unity Pay UPI ID', text: text }).catch(function () {});
      } else if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(function () {
          shareQrBtn.textContent = 'Copied UPI ID!';
          setTimeout(function () { shareQrBtn.textContent = 'Share UPI ID'; }, 1500);
        });
      }
    });
  }
});
