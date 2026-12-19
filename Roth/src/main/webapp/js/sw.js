let pendingDesktopHeader = '';

self.addEventListener('install', (event) => {
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(self.clients.claim());
});

self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'SET_ROTH_DESKTOP') {
    pendingDesktopHeader = event.data.value || '';
    // Acknowledge receipt back to the page
    if (event.ports && event.ports[0]) {
      event.ports[0].postMessage({ ready: true });
    }
  }
});

self.addEventListener('fetch', (event) => {
  // Only intercept top-level navigations when we actually have a header to attach
  if (event.request.mode !== 'navigate' || !pendingDesktopHeader) {
    return;
  }
  const headerVal = pendingDesktopHeader;
  pendingDesktopHeader = '';
  const headers = new Headers();
  headers.append('Roth-Desktop', headerVal);
  event.respondWith(
    fetch(event.request.url, {
      method: 'GET',
      headers: headers,
      mode: 'same-origin',
      credentials: 'include'
    })
  );
});