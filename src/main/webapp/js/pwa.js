/* Unity Bank & Unity Pay — PWA Engine (CSP script-src 'self' safe)
 * 1. Registers safe static-only Service Worker (sw.js)
 * 2. Branded native-app splash screen on fresh launch / standalone open
 * 3. Smooth Install-to-Home-Screen sheet (Android/Desktop Chrome + iOS Safari tip)
 * 4. Smooth resume animation when reopening app from background
 */
(function () {
  var reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var isStandalone = (window.matchMedia && window.matchMedia('(display-mode: standalone)').matches)
    || window.navigator.standalone === true;

  // Detect app base path safely for both "/" (Railway) and "/bank-system/" (local Tomcat)
  var base = '';
  var manifestLink = document.querySelector('link[rel="manifest"]');
  if (manifestLink) {
    var mHref = manifestLink.getAttribute('href') || '';
    var idx = mHref.indexOf('manifest.webmanifest');
    if (idx !== -1) {
      base = mHref.slice(0, idx); // e.g. "/" or "/bank-system/"
    }
  }

  // 1. Register Service Worker for offline shell & home-screen installability
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', function () {
      navigator.serviceWorker.register(base + 'sw.js', { scope: base || '/' }).catch(function () {});
    });
  }

  // 2. Branded Launch Splash (fires once per session or on fresh PWA launch!)
  var isPay = false;
  function maybeShowSplash() {
    if (reduced) { return; }
    var params = new URLSearchParams(window.location.search);
    var forcePwa = params.get('source') === 'pwa';
    var seen = false;
    try { seen = sessionStorage.getItem('ub_splash_seen') === '1'; } catch (e) {}
    if (seen && !forcePwa) { return; }
    try { sessionStorage.setItem('ub_splash_seen', '1'); } catch (e) {}

    isPay = document.body.classList.contains('unity-pay-body');
    var splash = document.createElement('div');
    splash.className = 'app-splash' + (isPay ? ' is-pay' : '');
    splash.setAttribute('aria-hidden', 'true');
    splash.innerHTML =
      '<div class="app-splash-inner">'
      + '<div class="app-splash-mark"><img src="' + base + 'icons/' + (isPay ? 'icon-pay-192.png' : 'icon-192.png') + '" alt=""></div>'
      + '<h1 class="app-splash-title">' + (isPay ? 'Unity <span>Pay</span>' : 'UNITY <span>BANK</span>') + '</h1>'
      + '<div class="app-splash-sub">' + (isPay ? 'UPI · QR · Split Bills' : 'Banking with Trust') + '</div>'
      + '<div class="app-splash-bar"><i></i></div>'
      + '</div>';
    document.body.appendChild(splash);

    var holdMs = isStandalone ? 640 : 500;
    setTimeout(function () {
      splash.classList.add('is-closing');
      setTimeout(function () {
        if (splash.parentNode) { splash.parentNode.removeChild(splash); }
      }, 420);
    }, holdMs);
  }

  // 3. Install-to-Home-Screen Prompt & iOS Safari Hint
  var deferredPrompt = null;
  var sheetEl = null;

  function buildSheet(mode) {
    if (sheetEl) { return sheetEl; }
    sheetEl = document.createElement('div');
    sheetEl.className = 'pwa-sheet';
    sheetEl.setAttribute('role', 'dialog');
    sheetEl.setAttribute('aria-label', 'Install Unity Bank app');
    var subText = mode === 'ios'
      ? 'Tap Share ↑ then "Add to Home Screen"'
      : 'Install for instant full-screen launch';
    var actionHtml = mode === 'ios'
      ? ''
      : '<button type="button" class="pwa-sheet-btn" id="pwaInstallBtn">Install</button>';
    sheetEl.innerHTML =
      '<img class="pwa-sheet-icon" src="' + base + 'icons/icon-192.png" alt="Unity Bank">'
      + '<div class="pwa-sheet-copy"><strong>Install Unity Bank</strong><span>' + subText + '</span></div>'
      + actionHtml
      + '<button type="button" class="pwa-sheet-close" id="pwaDismissBtn" aria-label="Close">&times;</button>';
    document.body.appendChild(sheetEl);

    var closeBtn = sheetEl.querySelector('#pwaDismissBtn');
    if (closeBtn) {
      closeBtn.addEventListener('click', function () {
        hideSheet();
        try { localStorage.setItem('ub_pwa_dismissed', String(Date.now())); } catch (e) {}
      });
    }
    var installBtn = sheetEl.querySelector('#pwaInstallBtn');
    if (installBtn) {
      installBtn.addEventListener('click', triggerInstall);
    }
    return sheetEl;
  }

  function showSheet(mode) {
    if (isStandalone) { return; }
    try {
      var ts = parseInt(localStorage.getItem('ub_pwa_dismissed') || '0', 10);
      if (ts && (Date.now() - ts) < 3 * 24 * 60 * 60 * 1000) { return; }
    } catch (e) {}
    var el = buildSheet(mode);
    requestAnimationFrame(function () { el.classList.add('is-open'); });
  }

  function hideSheet() {
    if (sheetEl) { sheetEl.classList.remove('is-open'); }
  }

  function triggerInstall() {
    if (!deferredPrompt) { return; }
    deferredPrompt.prompt();
    deferredPrompt.userChoice.finally(function () {
      deferredPrompt = null;
      hideSheet();
    });
  }

  window.addEventListener('beforeinstallprompt', function (e) {
    e.preventDefault();
    deferredPrompt = e;
    document.querySelectorAll('[data-pwa-install]').forEach(function (btn) { btn.hidden = false; });
    setTimeout(function () { showSheet('native'); }, 1200);
  });

  window.addEventListener('appinstalled', function () {
    deferredPrompt = null;
    hideSheet();
    document.querySelectorAll('[data-pwa-install]').forEach(function (btn) { btn.hidden = true; });
  });

  // 4. Smooth Resume Motion when returning from background on phones
  var hiddenAt = 0;
  document.addEventListener('visibilitychange', function () {
    if (document.hidden) {
      hiddenAt = Date.now();
    } else if (hiddenAt && (Date.now() - hiddenAt) > 1500 && !reduced) {
      document.body.classList.remove('is-resuming');
      void document.body.offsetWidth;
      document.body.classList.add('is-resuming');
      setTimeout(function () { document.body.classList.remove('is-resuming'); }, 300);
    }
  });

  document.addEventListener('DOMContentLoaded', function () {
    maybeShowSplash();

    document.querySelectorAll('[data-pwa-install]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        if (deferredPrompt) { triggerInstall(); }
        else { showSheet('ios'); }
      });
    });

    // Show subtle iOS Safari install tip when not installed
    var ua = window.navigator.userAgent || '';
    var isIos = /iPad|iPhone|iPod/.test(ua) && !window.MSStream;
    var isSafari = /^((?!chrome|android).)*safari/i.test(ua);
    if (isIos && isSafari && !isStandalone) {
      setTimeout(function () { showSheet('ios'); }, 1600);
    }
  });
})();
