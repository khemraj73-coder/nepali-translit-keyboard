// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai (KRB)
// Web keyboard UI. Everything runs locally; the only storage is this browser's localStorage.
import { loadEngine } from './engine.js';
import { startUpdateChecks } from './update.js';
import { exportDict, parseImport, pushHistory } from './dictio.js';

const VERSION = '0.4.0';
const $ = (id) => document.getElementById(id);
const store = {
  get(k, d) { try { const v = localStorage.getItem('krb.kbd.' + k); return v === null ? d : JSON.parse(v); } catch { return d; } },
  set(k, v) { try { localStorage.setItem('krb.kbd.' + k, JSON.stringify(v)); } catch { /* private mode */ } },
};

const STR = {
  ne: {
    appName: 'KRB नेपाली किबोर्ड', tagline: 'रोमनमा लेख्नुहोस्, देवनागरी पाउनुहोस्', romanLabel: 'रोमन नेपाली',
    lenient: 'सहज', strict: 'कडा', placeholder: 'जस्तै: ma ghar jaanchu', outLabel: 'देवनागरी',
    copy: 'प्रतिलिपि', save: '.txt सेभ', clear: 'खाली गर्नुहोस्', myDict: 'मेरो शब्दकोश',
    myDictHelp: 'आफ्नै शब्द थप्नुहोस्। यो यही उपकरणमा मात्र बस्छ।', dRoman: 'रोमन', dDev: 'देवनागरी', add: 'थप्नुहोस्',
    privacy: 'अफलाइन · कुनै ट्र्याकिङ छैन · © KRB', copied: 'प्रतिलिपि भयो', cleared: 'खाली भयो', added: 'शब्द थपियो',
    removed: 'हटाइयो', saved: 'फाइल सेभ भयो', theme: 'रङ', words: 'शब्द', chars: 'अक्षर', space: 'खाली ठाउँ',
    copyFail: 'प्रतिलिपि हुन सकेन', remove: 'हटाउनुहोस्', loadFail: 'डेटा लोड हुन सकेन',
    updTitle: 'नयाँ संस्करण आयो', updNow: 'अहिले अपडेट गर्नुहोस्', updLater: 'पछि', updSkip: 'यो संस्करण छोड्नुहोस्',
 skip: 'मुख्य भागमा जानुहोस्', about: 'बारेमा', share: 'सेयर', exp: 'निर्यात (JSON)', imp: 'आयात', history: 'हालका प्रतिलिपि',
    imported: 'शब्द थपिए', importBad: 'फाइल मिलेन', skipped: 'छोडिए', restore: 'फिर्ता ल्याउनुहोस्', close: 'बन्द', aboutVer: 'संस्करण',
    aboutDesc: 'पूर्ण अफलाइन रोमन→देवनागरी किबोर्ड: Android, वेब, Windows, macOS, Linux।', hl1: 'पूर्ण अफलाइन', hl2: 'कुनै ट्र्याकिङ छैन', hl3: 'आफ्नै शब्दकोश',
    hl4: 'सबै स्क्रिनमा फिट', license: 'लाइसेन्स', licText: 'Source-available proprietary · © 2026 Khemraj Bhattarai · सर्वाधिकार सुरक्षित', updHist: 'अपडेट इतिहास', noneYet: 'अहिलेसम्म केही छैन',
    keys: 'सर्टकट: Ctrl+Enter प्रतिलिपि · Tab पहिलो सुझाव · Esc बन्द', tooBig: 'फाइल धेरै ठूलो छ',
    updReload: 'नयाँ संस्करण तयार छ', reload: 'रिलोड', offlineNote: 'इन्टरनेट छैन — जोडिएपछि आफैं हुन्छ', online: 'इन्टरनेट जोडियो', whatsNew: 'के नयाँ छ',
  },
  en: {
    appName: 'KRB Nepali Keyboard', tagline: 'Type Roman, get Devanagari', romanLabel: 'Roman Nepali',
    lenient: 'Lenient', strict: 'Strict', placeholder: 'e.g. ma ghar jaanchu', outLabel: 'Devanagari',
    copy: 'Copy', save: 'Save .txt', clear: 'Clear', myDict: 'My dictionary',
    myDictHelp: 'Add your own words. They stay on this device only.', dRoman: 'roman', dDev: 'देवनागरी', add: 'Add',
    privacy: 'Offline · no tracking · © KRB', copied: 'Copied', cleared: 'Cleared', added: 'Word added',
    removed: 'Removed', saved: 'File saved', theme: 'Theme', words: 'words', chars: 'characters', space: 'space',
    copyFail: 'Could not copy', remove: 'Remove', loadFail: 'Could not load data',
    updTitle: 'New version available', updNow: 'Update now', updLater: 'Later', updSkip: 'Skip this version',
 skip: 'Skip to main content', about: 'About', share: 'Share', exp: 'Export (JSON)', imp: 'Import', history: 'Recent copies',
    imported: 'words added', importBad: 'File not recognised', skipped: 'skipped', restore: 'Restore', close: 'Close', aboutVer: 'Version',
    aboutDesc: 'A fully offline Roman→Devanagari keyboard for Android, web, Windows, macOS and Linux.', hl1: 'Fully offline', hl2: 'No tracking', hl3: 'Personal dictionary',
    hl4: 'Fits every screen', license: 'License', licText: 'Source-available proprietary · © 2026 Khemraj Bhattarai · All rights reserved', updHist: 'Update history', noneYet: 'Nothing yet',
    keys: 'Shortcuts: Ctrl+Enter copy · Tab first suggestion · Esc close', tooBig: 'File is too large',
    updReload: 'A new version is ready', reload: 'Reload', offlineNote: 'No internet — it will happen on its own once connected', online: 'Back online', whatsNew: "What's new",
  },
};

let lang = store.get('lang', 'ne');
let mode = store.get('mode', 'lenient');
let userDict = store.get('dict', {});
let shift = false;
let engine = null;
const t = (k) => STR[lang][k] ?? k;

const roman = $('roman'), out = $('out'), sugg = $('suggest');

function toast(msg, ms = 1600) {
  const el = $('toast'); el.textContent = msg; el.classList.add('show');
  clearTimeout(toast.h); toast.h = setTimeout(() => el.classList.remove('show'), ms);
}

function applyLang() {
  document.documentElement.lang = lang;
  document.querySelectorAll('[data-i18n]').forEach((el) => { el.textContent = t(el.dataset.i18n); });
  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => { el.placeholder = t(el.dataset.i18nPlaceholder); });
  document.querySelectorAll('[data-i18n-title]').forEach((el) => { el.title = t(el.dataset.i18nTitle); });
  $('langBtn').textContent = lang === 'ne' ? 'EN' : 'ने';
  renderDict(); render();
}

function applyTheme(th) {
  const theme = th ?? store.get('theme', matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
  document.documentElement.dataset.theme = theme; store.set('theme', theme);
}

function currentWord() {
  const upto = roman.value.slice(0, roman.selectionEnd ?? roman.value.length);
  const m = /[A-Za-z]+$/.exec(upto);
  return m ? m[0] : '';
}

function render() {
  if (!engine) return;
  const text = engine.translit(roman.value, { mode, userDict });
  out.textContent = text;
  const words = text.trim() ? text.trim().split(/\s+/).length : 0;
  $('stats').textContent = `${words} ${t('words')} · ${[...text].length} ${t('chars')}`;
  store.set('draft', roman.value);
  sugg.replaceChildren();
  const w = currentWord();
  const own = Object.entries(userDict).filter(([k]) => w.length >= 2 && k.startsWith(w.toLowerCase()))
    .map(([roman, devanagari]) => ({ roman, devanagari }));
  for (const s of [...own, ...engine.suggest(w)].slice(0, 6)) {
    const b = document.createElement('button');
    b.type = 'button'; b.className = 'sg'; b.textContent = s.devanagari;
    const small = document.createElement('small'); small.textContent = s.roman; b.append(small);
    b.addEventListener('click', () => replaceCurrentWord(s.roman));
    sugg.append(b);
  }
}

function replaceCurrentWord(word) {
  const end = roman.selectionEnd ?? roman.value.length;
  const w = currentWord();
  const start = end - w.length;
  roman.setRangeText(word + ' ', start, end, 'end');
  roman.focus(); render();
}

function insert(text) {
  const s = roman.selectionStart ?? roman.value.length, e = roman.selectionEnd ?? s;
  roman.setRangeText(text, s, e, 'end'); render();
}

function backspace() {
  const s = roman.selectionStart, e = roman.selectionEnd;
  if (s !== e) roman.setRangeText('', s, e, 'end');
  else if (s > 0) roman.setRangeText('', s - 1, s, 'end');
  render();
}

function buildKeyboard() {
  const rows = [
    'qwertyuiop'.split(''), 'asdfghjkl'.split(''),
    ['shift', ...'zxcvbnm'.split(''), 'back'],
    ['~', 'space', '.', 'enter'],
  ];
  const kbd = $('kbd'); kbd.replaceChildren();
  for (const row of rows) {
    const r = document.createElement('div'); r.className = 'krow';
    for (const k of row) {
      const b = document.createElement('button'); b.type = 'button'; b.className = 'key'; b.dataset.k = k;
      const main = document.createElement('b'), hint = document.createElement('i');
      if (k === 'shift') { b.classList.add('mid'); main.textContent = '⇧'; hint.textContent = 'M · H'; b.setAttribute('aria-label', 'Shift'); }
      else if (k === 'back') { b.classList.add('mid'); main.textContent = '⌫'; b.setAttribute('aria-label', 'Backspace'); }
      else if (k === 'space') { b.classList.add('wide'); main.textContent = 'KRB'; hint.textContent = t('space'); b.setAttribute('aria-label', 'Space'); }
      else if (k === 'enter') { b.classList.add('mid', 'accent'); main.textContent = '↵'; b.setAttribute('aria-label', 'Enter'); }
      else if (k === '~') { main.textContent = '~'; hint.textContent = 'ँ'; }
      else if (k === '.') { main.textContent = '.'; hint.textContent = '।'; }
      else { main.textContent = shift ? k.toUpperCase() : k; hint.textContent = engine?.previewKey(k) ?? ''; }
      b.append(main); if (hint.textContent) b.append(hint);
      r.append(b);
    }
    kbd.append(r);
  }
}

function press(k) {
  if (k === 'shift') { shift = !shift; buildKeyboard(); return; }
  if (k === 'back') backspace();
  else if (k === 'space') insert(' ');
  else if (k === 'enter') insert('\n');
  else { insert(shift ? k.toUpperCase() : k); if (shift) { shift = false; buildKeyboard(); } }
}

function renderDict() {
  const ul = $('dictList'); ul.replaceChildren();
  for (const [k, v] of Object.entries(userDict).sort()) {
    const li = document.createElement('li');
    li.append(`${k} → `);
    const dev = document.createElement('span'); dev.lang = 'ne'; dev.textContent = v; li.append(dev);
    const x = document.createElement('button'); x.type = 'button'; x.textContent = '×'; x.setAttribute('aria-label', `${t('remove')} ${k}`);
    x.addEventListener('click', () => { delete userDict[k]; store.set('dict', userDict); renderDict(); render(); toast(t('removed')); });
    li.append(x); ul.append(li);
  }
}


let history = store.get('hist', []);
function remember() { history = pushHistory(history, roman.value, out.textContent); store.set('hist', history); renderHistory(); }
function renderHistory() {
  const ul = $('histList'); ul.replaceChildren(); $('histCard').hidden = history.length === 0;
  for (const h of history) {
    const li = document.createElement('li');
    const sp = document.createElement('span'); sp.lang = 'ne'; sp.textContent = h.out.length > 80 ? h.out.slice(0, 80) + '…' : h.out;
    const b = document.createElement('button'); b.type = 'button'; b.className = 'btn ghost'; b.textContent = t('restore');
    b.addEventListener('click', () => { roman.value = h.roman; render(); roman.focus(); });
    li.append(sp, b); ul.append(li);
  }
}

function setFont(delta) {
  const size = Math.min(2.2, Math.max(1, +(store.get('font', 1.4) + delta).toFixed(2)));
  store.set('font', size); out.style.fontSize = size + 'rem';
}

function download(name, text, type) {
  const a = document.createElement('a'); a.href = URL.createObjectURL(new Blob([text], { type })); a.download = name; a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 1000);
}

function showAbout() {
  const upd = store.get('updhist', []);
  const d = dialog('<h2><img src="icons/icon-192.png" alt="" width="40" height="40"> ' + t('appName') + '</h2>' +
    '<p class="ver-line">' + t('aboutVer') + ' <b class="vcount" data-v="' + VERSION + '">v' + VERSION + '</b></p>' +
    '<p>' + t('aboutDesc') + '</p>' +
    '<ul class="hl"><li>' + t('hl1') + '</li><li>' + t('hl2') + '</li><li>' + t('hl3') + '</li><li>' + t('hl4') + '</li></ul>' +
    '<div class="dev"><strong>Khemraj Bhattarai · KRB</strong><span>Developer • Builder • Innovator</span>' +
    '<em>AI-powered software builder passionate about creating innovative applications, smart solutions, and open-source projects.</em>' +
    '<span>🚀 Dream • Code • Build • Share.</span><span>Turning Ideas into Digital Reality.</span>' +
    '<a href="mailto:Khemraj73@gmail.com">Khemraj73@gmail.com</a> · <a target="_blank" rel="noopener" href="https://github.com/Khemraj73-coder">GitHub @Khemraj73-coder</a> · ' +
    '<a target="_blank" rel="noopener" href="https://github.com/khemraj73-coder/nepali-translit-keyboard">Repo</a></div>' +
    '<h3>' + t('license') + '</h3><p class="muted">' + t('licText') + '</p>' +
    '<h3>' + t('updHist') + '</h3><p class="muted">' + (upd.length ? upd.map((u) => 'v' + esc(u)).join(' · ') : t('noneYet')) + '</p>' +
    '<p class="muted">' + t('keys') + '</p>' +
    '<div class="row"><button class="btn primary" id="abClose" type="button">' + t('close') + '</button></div>');
  d.querySelector('#abClose').onclick = () => closeDialog(d); d.querySelector('#abClose').focus();
  const v = d.querySelector('.vcount');
  if (!matchMedia('(prefers-reduced-motion: reduce)').matches) {
    const parts = VERSION.split('.').map(Number), t0 = performance.now();
    const tick = (n) => { const p = Math.min(1, (n - t0) / 700); v.textContent = 'v' + parts.map((x) => Math.round(x * p)).join('.'); if (p < 1) requestAnimationFrame(tick); };
    requestAnimationFrame(tick);
  }
}
function closeDialog(d) { d.classList.remove('open'); setTimeout(() => d.remove(), 300); $('aboutBtn').focus(); }

function setupTilt() {
  const reduce = matchMedia('(prefers-reduced-motion: reduce)');
  const fine = matchMedia('(hover: hover) and (pointer: fine)');
  document.querySelectorAll('.tilt').forEach((card) => {
    card.addEventListener('pointermove', (e) => {
      if (reduce.matches || !fine.matches) return;
      const r = card.getBoundingClientRect();
      const x = (e.clientX - r.left) / r.width - 0.5, y = (e.clientY - r.top) / r.height - 0.5;
      card.classList.add('tilting');
      card.style.setProperty('--ry', `${(x * 5).toFixed(2)}deg`);
      card.style.setProperty('--rx', `${(-y * 4).toFixed(2)}deg`);
    });
    card.addEventListener('pointerleave', () => {
      card.classList.remove('tilting'); card.style.setProperty('--rx', '0deg'); card.style.setProperty('--ry', '0deg');
    });
  });
}

function wire() {
  $('aboutBtn').addEventListener('click', showAbout);
  $('fMinus').addEventListener('click', () => setFont(-0.1)); $('fPlus').addEventListener('click', () => setFont(0.1));
  if (navigator.share) { $('shareBtn').hidden = false; $('shareBtn').addEventListener('click', () => navigator.share({ text: out.textContent }).then(remember).catch(() => {})); }
  $('histClear').addEventListener('click', () => { history = []; store.set('hist', history); renderHistory(); toast(t('cleared')); });
  $('expBtn').addEventListener('click', () => { download('krb-dictionary.json', exportDict(userDict, VERSION), 'application/json'); toast(t('saved')); });
  $('impBtn').addEventListener('click', () => $('impFile').click());
  $('impFile').addEventListener('change', async (e) => {
    const f = e.target.files[0]; e.target.value = ''; if (!f) return;
    if (f.size > 512 * 1024) { toast(t('tooBig')); return; }
    const r = parseImport(await f.text(), userDict);
    if (r.error) { toast(t('importBad')); return; }
    userDict = r.words; store.set('dict', userDict); renderDict(); render();
    toast(`${r.added} ${t('imported')}` + (r.skipped ? ` · ${r.skipped} ${t('skipped')}` : ''), 2600);
  });
  document.addEventListener('keydown', (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') { e.preventDefault(); $('copyBtn').click(); }
    else if (e.key === 'Escape') { const m = document.querySelector('.modal.open'); if (m) closeDialog(m); }
    else if (e.key === 'Tab' && !e.shiftKey && e.target === roman) { const first = sugg.querySelector('.sg'); if (first && currentWord().length >= 2) { e.preventDefault(); first.click(); } }
  });
  roman.addEventListener('input', render);
  roman.addEventListener('click', render);
  roman.addEventListener('keyup', (e) => { if (e.key.startsWith('Arrow')) render(); });
  $('kbd').addEventListener('pointerdown', (e) => {
    const key = e.target.closest('.key'); if (!key) return;
    e.preventDefault(); key.classList.add('down'); press(key.dataset.k);
    if (navigator.vibrate) navigator.vibrate(8);
  });
  $('kbd').addEventListener('keydown', (e) => {
    const key = e.target.closest('.key'); if (key && (e.key === 'Enter' || e.key === ' ')) { e.preventDefault(); press(key.dataset.k); }
  });
  document.addEventListener('pointerup', () => document.querySelectorAll('.key.down').forEach((k) => k.classList.remove('down')));
  document.querySelectorAll('.seg button').forEach((b) => b.addEventListener('click', () => {
    mode = b.dataset.mode; store.set('mode', mode);
    document.querySelectorAll('.seg button').forEach((x) => x.setAttribute('aria-checked', String(x === b)));
    render();
  }));
  $('copyBtn').addEventListener('click', async () => {
    try { await navigator.clipboard.writeText(out.textContent); remember(); toast(t('copied')); } catch { toast(t('copyFail')); }
  });
  $('saveBtn').addEventListener('click', () => {
    const blob = new Blob([out.textContent], { type: 'text/plain;charset=utf-8' });
    const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'krb-nepali.txt'; a.click();
    setTimeout(() => URL.revokeObjectURL(a.href), 1000); remember(); toast(t('saved'));
  });
  $('clearBtn').addEventListener('click', () => { roman.value = ''; render(); roman.focus(); toast(t('cleared')); });
  $('langBtn').addEventListener('click', () => { lang = lang === 'ne' ? 'en' : 'ne'; store.set('lang', lang); applyLang(); buildKeyboard(); });
  $('themeBtn').addEventListener('click', () => applyTheme(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark'));
  $('dictForm').addEventListener('submit', (e) => {
    e.preventDefault();
    const k = $('dRoman').value.trim().toLowerCase(), v = $('dDev').value.trim();
    if (!k || !v) return;
    userDict[k] = v; store.set('dict', userDict); $('dRoman').value = ''; $('dDev').value = '';
    renderDict(); render(); toast(t('added'));
  });
}

async function main() {
  applyTheme();
  document.querySelectorAll('.seg button').forEach((x) => x.setAttribute('aria-checked', String(x.dataset.mode === mode)));
  $('ver').textContent = 'v' + VERSION;
  roman.value = store.get('draft', 'ma ghar jaanchu');
  setFont(0); renderHistory();
  wire(); setupTilt();
  try { engine = await loadEngine(); } catch (err) { out.textContent = t('loadFail'); console.warn(err); }
  applyLang(); buildKeyboard(); render(); renderHistory();
  setupUpdates();
}

function dialog(html) {
  const d = document.createElement('div'); d.className = 'modal'; d.setAttribute('role', 'dialog'); d.setAttribute('aria-modal', 'true');
  d.innerHTML = '<div class="sheet">' + html + '</div>'; document.body.appendChild(d);
  requestAnimationFrame(() => d.classList.add('open')); return d;
}
const esc = (x) => String(x).replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));

function showUpdate(info) {
  { const h = store.get('updhist', []); if (!h.includes(info.version)) store.set('updhist', [info.version, ...h].slice(0, 10)); }
  const notes = esc(info.notes.split(/\*\*English\*\*/)[lang === 'en' && /\*\*English\*\*/.test(info.notes) ? 1 : 0].replace(/^## .*$/m, '').replace(/\*\*/g, '').trim().slice(0, 700));
  const d = dialog('<h2>' + t('updTitle') + ' · v' + esc(info.version) + '</h2><h3>' + t('whatsNew') + '</h3><pre class="notes">' + notes +
    '</pre><div class="row"><a class="btn primary" id="updGo" target="_blank" rel="noopener" href="' + esc(info.direct || info.url) + '">' + t('updNow') +
    '</a><button class="btn" id="updLater" type="button">' + t('updLater') + '</button><button class="btn ghost" id="updSkip" type="button">' + t('updSkip') + '</button></div>');
  const close = () => { d.classList.remove('open'); setTimeout(() => d.remove(), 300); };
  d.querySelector('#updLater').onclick = close;
  d.querySelector('#updGo').addEventListener('click', () => setTimeout(close, 400));
  d.querySelector('#updSkip').onclick = () => { store.set('skip', info.version); close(); };
}

function setupUpdates() {
  startUpdateChecks({ current: VERSION, skipped: () => store.get('skip', ''), ui: { show: showUpdate, offline: (off) => {
    document.documentElement.classList.toggle('is-offline', off);
    if (off !== setupUpdates.off) { setupUpdates.off = off; if (setupUpdates.seen || off) toast(off ? t('offlineNote') : t('online'), 2600); setupUpdates.seen = true; }
  } } });
  if ('serviceWorker' in navigator && /^https?:$/.test(location.protocol)) {
    navigator.serviceWorker.register('sw.js').then((reg) => {
      const ready = (w) => { const d = dialog('<h2>' + t('updReload') + '</h2><div class="row"><button class="btn primary" id="rl" type="button">' + t('reload') + '</button><button class="btn" id="rlx" type="button">' + t('updLater') + '</button></div>');
        d.querySelector('#rl').onclick = () => { navigator.serviceWorker.addEventListener('controllerchange', () => location.reload()); w.postMessage('SKIP_WAITING'); };
        d.querySelector('#rlx').onclick = () => { d.classList.remove('open'); setTimeout(() => d.remove(), 300); }; };
      if (reg.waiting && navigator.serviceWorker.controller) ready(reg.waiting);
      reg.addEventListener('updatefound', () => { const w = reg.installing; w?.addEventListener('statechange', () => { if (w.state === 'installed' && navigator.serviceWorker.controller) ready(w); }); });
      setInterval(() => reg.update().catch(() => {}), 6 * 3600 * 1000);
    }).catch(() => { /* offline cache is optional */ });
  }
}
main();
