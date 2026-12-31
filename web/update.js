// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai (KRB)
// Update check: asks the public GitHub Releases API for the latest version. No account, no
// telemetry, nothing about the user is sent. Offline or slow network = silently skipped.
const API = 'https://api.github.com/repos/khemraj73-coder/nepali-translit-keyboard/releases/latest';
const PAGE = 'https://github.com/khemraj73-coder/nepali-translit-keyboard/releases/latest';
const TIMEOUT_MS = 6000, RECHECK_MS = 6 * 3600 * 1000;

export function cmp(a, b) {
  const p = (v) => String(v).replace(/^v/, '').split('-')[0].split('.').map((n) => parseInt(n, 10) || 0);
  const x = p(a), y = p(b);
  for (let i = 0; i < 3; i++) { if ((x[i] || 0) !== (y[i] || 0)) return (x[i] || 0) > (y[i] || 0) ? 1 : -1; }
  return 0;
}

// Pick the direct app file for this platform (never a zip).
export function pickAsset(assets, ua = navigator.userAgent) {
  const pats = /Android/i.test(ua) ? [/\.apk$/i]
    : /iPhone|iPad|iPod/i.test(ua) ? [/\.ipa$/i]
    : /Windows/i.test(ua) ? [/setup.*\.exe$/i, /\.exe$/i]
    : /Mac/i.test(ua) ? [/\.dmg$/i]
    : /Linux|X11/i.test(ua) ? [/\.AppImage$/i, /\.deb$/i] : [];
  const files = assets.filter((a) => !/\.(zip|blockmap|yml|txt)$/i.test(a.name));
  for (const re of pats) { const hit = files.find((a) => re.test(a.name)); if (hit) return hit.browser_download_url; }
  return null;
}

export async function fetchLatest() {
  const ctl = new AbortController(); const h = setTimeout(() => ctl.abort(), TIMEOUT_MS);
  try {
    const r = await fetch(API, { signal: ctl.signal, headers: { Accept: 'application/vnd.github+json' }, cache: 'no-store' });
    if (!r.ok) return null;
    const j = await r.json();
    return { version: String(j.tag_name || '').replace(/^v/, ''), notes: String(j.body || ''), url: j.html_url || PAGE, direct: pickAsset(j.assets || []) };
  } catch { return null; } finally { clearTimeout(h); }
}

/** Start background checks. `ui.show(info)` renders the popup; `ui.offline(bool)` is optional. */
export function startUpdateChecks({ current, skipped, ui }) {
  let delay = 15000, timer = null, stopped = false, shown = false;
  async function run() {
    clearTimeout(timer);
    if (stopped || shown) return;
    if (navigator.onLine === false) { ui.offline?.(true); return; }
    const info = await fetchLatest();
    if (info) {
      ui.offline?.(false); delay = 15000;
      if (info.version && cmp(info.version, current) > 0 && info.version !== skipped()) { shown = true; ui.show(info); return; }
      timer = setTimeout(run, RECHECK_MS);
    } else { delay = Math.min(delay * 2, RECHECK_MS); timer = setTimeout(run, delay); }
  }
  addEventListener('online', () => { ui.offline?.(false); delay = 15000; shown = false; run(); });
  addEventListener('offline', () => ui.offline?.(true));
  // Never block startup: first check runs after the app is idle.
  const idle = window.requestIdleCallback || ((f) => setTimeout(f, 2500));
  idle(() => { timer = setTimeout(run, 3000); });
  return () => { stopped = true; clearTimeout(timer); };
}
