// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai (KRB)
// Pure helpers for exporting / importing the personal dictionary and the output history.
export const MAX_WORDS = 2000;
const ROMAN = /^[a-z']{1,40}$/;

export function exportDict(dict, version) {
  const words = Object.fromEntries(Object.entries(dict).sort(([a], [b]) => (a < b ? -1 : 1)));
  return JSON.stringify({ app: 'krb-nepali-keyboard', format: 1, version, words }, null, 2);
}

/** Validate untrusted JSON text. Returns { words, added, skipped, error }. Never throws. */
export function parseImport(text, existing = {}) {
  let data;
  try { data = JSON.parse(text); } catch { return { words: existing, added: 0, skipped: 0, error: 'json' }; }
  const src = data && typeof data === 'object' && data.words && typeof data.words === 'object' ? data.words : data;
  if (!src || typeof src !== 'object' || Array.isArray(src)) return { words: existing, added: 0, skipped: 0, error: 'shape' };
  const words = { ...existing };
  let added = 0, skipped = 0;
  for (const [k, v] of Object.entries(src)) {
    const key = String(k).trim().toLowerCase();
    const val = typeof v === 'string' ? v.trim() : '';
    const full = !(key in words) && Object.keys(words).length >= MAX_WORDS;
    if (!ROMAN.test(key) || !val || val.length > 60 || /[<>]/.test(val) || full) { skipped++; continue; }
    if (words[key] !== val) added++;
    words[key] = val;
  }
  return { words, added, skipped, error: null };
}

/** Keep the newest 10 distinct outputs. */
export function pushHistory(list, roman, out, now = Date.now()) {
  const text = String(out || '').trim();
  if (!text) return list;
  return [{ roman, out: text, t: now }, ...list.filter((h) => h.out !== text)].slice(0, 10);
}
