// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available · KRB · Khemraj Bhattarai
// Offline cache for the web keyboard. Same-origin only; nothing is sent anywhere.
const CACHE = 'krb-kbd-0.4.0';
const FILES = ['./', 'index.html', 'styles.css', 'app.js', 'engine.js', 'update.js', 'dictio.js', 'manifest.webmanifest',
  'data/mapping.json', 'data/dictionary.json', 'data/orthography_corrections.json',
  'icons/icon-192.png', 'icons/icon-512.png', 'icons/maskable-512.png', 'icons/favicon-64.png', 'icons/apple-touch-icon.png', 'fonts/NotoSansDevanagari-Regular.woff', 'fonts/NotoSansDevanagari-SemiBold.woff'];
self.addEventListener('install', (e) => { e.waitUntil(caches.open(CACHE).then((c) => c.addAll(FILES))); });
self.addEventListener('message', (e) => { if (e.data === 'SKIP_WAITING') self.skipWaiting(); });
self.addEventListener('activate', (e) => {
  e.waitUntil(caches.keys().then((ks) => Promise.all(ks.filter((k) => k !== CACHE).map((k) => caches.delete(k)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== location.origin) return;
  e.respondWith(caches.match(e.request).then((hit) => hit || fetch(e.request)));
});
