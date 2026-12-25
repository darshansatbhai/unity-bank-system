/* Unity Bank & Unity Pay — Safe Banking Service Worker
 * Strictly caches ONLY static shell assets & offline fallback page.
 * NEVER caches authenticated HTML pages, JSON APIs, receipts, or POST requests.
 */
var CACHE_NAME = 'unity-bank-pwa-v1';
var PRECACHE_URLS = [
  './offline.html',
  './favicon.svg',
  './favicon-pay.svg',
  './manifest.webmanifest',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './icons/icon-pay-192.png'
];

self.addEventListener('install', function (event) {
  event.waitUntil(
    caches.open(CACHE_NAME).then(function (cache) {
      return cache.addAll(PRECACHE_URLS).catch(function () {});
    }).then(function () {
      return self.skipWaiting();
    })
  );
});

self.addEventListener('activate', function (event) {
  event.waitUntil(
    caches.keys().then(function (keys) {
      return Promise.all(
        keys.filter(function (k) { return k !== CACHE_NAME; })
            .map(function (k) { return caches.delete(k); })
      );
    }).then(function () {
      return self.clients.claim();
    })
  );
});

self.addEventListener('fetch', function (event) {
  var req = event.request;
  if (req.method !== 'GET') { return; }

  var url = new URL(req.url);
  if (url.origin !== self.location.origin) { return; }

  // Never touch APIs, PDFs, receipts, or QR image endpoints
  if (url.pathname.indexOf('/api/') !== -1
      || url.pathname.indexOf('/health') !== -1
      || url.pathname.indexOf('/receipt') !== -1
      || url.pathname.indexOf('pdf') !== -1
      || url.pathname.indexOf('upi-qr') !== -1) {
    return;
  }

  // Navigation requests (HTML): network-first, branded offline fallback if disconnected
  if (req.mode === 'navigate') {
    event.respondWith(
      fetch(req).catch(function () {
        return caches.match('./offline.html');
      })
    );
    return;
  }

  // Static shell assets only: cache-first with network fallback
  var isStatic = /\.(css|js|svg|png|webmanifest)$/i.test(url.pathname);
  if (!isStatic) { return; }

  event.respondWith(
    caches.match(req).then(function (cached) {
      var fetchPromise = fetch(req).then(function (networkRes) {
        if (networkRes && networkRes.status === 200) {
          var copy = networkRes.clone();
          caches.open(CACHE_NAME).then(function (cache) { cache.put(req, copy); });
        }
        return networkRes;
      }).catch(function () { return cached; });
      return cached || fetchPromise;
    })
  );
});
