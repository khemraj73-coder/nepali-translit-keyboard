// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai (KRB)
// Desktop shell for Windows, macOS and Linux: serves the offline web keyboard
// from a private app:// origin so fetch(), ES modules and storage work.
// Only network use: an anonymous read of the public GitHub Releases API to offer updates. No telemetry.
const { app, BrowserWindow, Menu, protocol, net, shell, session } = require("electron");
const path = require("node:path");
const { pathToFileURL } = require("node:url");

protocol.registerSchemesAsPrivileged([
  { scheme: "app", privileges: { standard: true, secure: true, supportFetchAPI: true } }
]);
const WEB_ROOT = path.join(__dirname, "web");
let win = null;
// One window only: a second launch focuses the first.
if (!app.requestSingleInstanceLock()) app.quit();
app.on("second-instance", () => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } });
const fs = require("node:fs");
const stateFile = () => path.join(app.getPath("userData"), "window-state.json");
function loadState() {
  try { const s = JSON.parse(fs.readFileSync(stateFile(), "utf8")); if (s.width >= 380 && s.height >= 620 && s.width <= 8000 && s.height <= 8000) return s; } catch { /* first run */ }
  return { width: 1040, height: 900 };
}
function saveState() { try { if (win && !win.isMinimized() && !win.isMaximized()) { const { width, height } = win.getBounds(); fs.writeFileSync(stateFile(), JSON.stringify({ width, height })); } } catch { /* ignore */ } }

function createWindow() {
  win = new BrowserWindow({
    ...loadState(), minWidth: 380, minHeight: 620,
    backgroundColor: "#eef0f5", title: "KRB नेपाली किबोर्ड",
    icon: path.join(WEB_ROOT, "icons", "icon-512.png"), autoHideMenuBar: true,
    webPreferences: { contextIsolation: true, sandbox: true, nodeIntegration: false, spellcheck: false }
  });
  win.webContents.setWindowOpenHandler(({ url }) => {
    if (/^(https?|mailto):/.test(url)) shell.openExternal(url);
    return { action: "deny" };
  });
  win.webContents.on("will-navigate", (event, url) => {
    if (!url.startsWith("app://")) { event.preventDefault(); if (/^(https?|mailto):/.test(url)) shell.openExternal(url); }
  });
  win.on("close", saveState);
  win.on("closed", () => { win = null; });
  win.loadURL("app://keyboard/index.html");
}

app.whenReady().then(() => {
  // Block every request that is not the bundled app itself.
  session.defaultSession.webRequest.onBeforeRequest((details, cb) => {
    const ok = /^(app|devtools|chrome-extension|data|blob):/.test(details.url) ||
      details.url.startsWith("https://api.github.com/repos/khemraj73-coder/nepali-translit-keyboard/releases/latest");
    cb({ cancel: !ok });
  });
  protocol.handle("app", (request) => {
    const { pathname } = new URL(request.url);
    const target = path.normalize(path.join(WEB_ROOT, decodeURIComponent(pathname)));
    if (!target.startsWith(WEB_ROOT)) return new Response("Not found", { status: 404 });
    return net.fetch(pathToFileURL(target).toString());
  });
  if (process.platform !== "darwin") Menu.setApplicationMenu(null);
  createWindow();
  app.on("activate", () => { if (!win) createWindow(); });
});
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
