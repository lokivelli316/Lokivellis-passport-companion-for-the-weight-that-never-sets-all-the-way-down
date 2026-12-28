// Offline copy of the app itself. It never sees, stores or forwards anything you log.
const NAME = 'passport-companion-shell-1', SHELL = ['index.html', 'app.webmanifest', 'icon.svg', 'icon-192.png', 'icon-512.png'];
self.addEventListener('install', e => { self.skipWaiting(); e.waitUntil(caches.open(NAME).then(c => c.addAll(SHELL))); });
self.addEventListener('activate', e => e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k.startsWith('passport-companion-shell-') && k !== NAME).map(k => caches.delete(k)))).then(() => self.clients.claim())));
self.addEventListener('fetch', e => {
  const u = new URL(e.request.url), file = (u.pathname.split('/').pop() || 'index.html');
  if (e.request.method !== 'GET' || u.origin !== location.origin || !SHELL.includes(file)) return;
  e.respondWith(caches.open(NAME).then(async c => {
    const have = await c.match(file), fresh = fetch(file, { cache: 'no-cache' }).then(r => { if (r.ok) return c.put(file, r.clone()).then(() => r); return r; });
    if (have) { e.waitUntil(fresh.catch(() => {})); return have; }
    return fresh;
  }));
});
