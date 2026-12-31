// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai (KRB)
//
// JavaScript port of translit-core/Transliterator.kt. It reads the same shared
// JSON data (mapping, dictionary, orthography corrections) so the web, desktop
// and Kotlin keyboards produce identical output. Conformance is checked against
// translit-core/src/test/resources/test-vectors.json by web/test/conformance.mjs.

const PATTERN = /(\{[^}]*\}|https?:\/\/\S+|www\.\S+|[A-Za-z~]+(?:'[A-Za-z]+)?|\d+(?:[.,:\/-]\d+)*|\s+|[^A-Za-z]+)/g;
const LOCATIVE = /\b([a-z]+)(\s+)ma\b/gi;
const IS_DIGIT = /^\p{Nd}/u;
const IS_LETTER = /^\p{L}/u;

export function createEngine({ mapping, dictionary, corrections }) {
  const vowels = mapping.vowels, consonants = mapping.consonants;
  const matras = mapping.matras, special = mapping.special;
  const has = (o, k) => Object.prototype.hasOwnProperty.call(o, k);
  const wordMapping = { ...vowels, ...consonants, ...special };
  // Longest-first token order, prepared once (same as the Kotlin cache).
  const wordKeys = Object.keys(wordMapping).sort((a, b) => b.length - a.length);
  const dictKeys = Object.keys(dictionary).sort();

  const correct = (v) => (has(corrections, v) ? corrections[v] : v);

  function tokenize(input) {
    const out = [];
    let i = 0;
    while (i < input.length) {
      const k = wordKeys.find((key) => input.startsWith(key, i));
      if (k === undefined) { out.push(input[i]); i++; } else { out.push(k); i += k.length; }
    }
    return out;
  }

  function word(source, mode) {
    let s = source.replace(/M/g, 'ṃ').replace(/H/g, 'ḥ').toLowerCase();
    if (has(dictionary, s)) return dictionary[s];
    if (mode === 'lenient') {
      if (s.endsWith('chu') && s.length > 3) s = s.slice(0, -3) + 'chhu';
      else if (s.endsWith('chan') && s.length > 4) s = s.slice(0, -4) + 'chhan';
      else if (s.endsWith('cha') && s.length > 3) s = s.slice(0, -3) + 'chha';
    }
    const ts = tokenize(s);
    let out = '';
    let i = 0;
    while (i < ts.length) {
      const t = ts[i], next = ts[i + 1];
      if (has(consonants, t)) {
        out += consonants[t];
        if (next !== undefined && has(vowels, next)) {
          if (next !== 'a') out += matras[next];
          i += 2;
        } else {
          if (next !== undefined && has(consonants, next)) out += '्';
          i++;
        }
      } else if (has(vowels, t)) { out += vowels[t]; i++; }
      else if (has(special, t)) { out += special[t]; i++; }
      else { out += t; i++; }
    }
    return out.endsWith('अ') ? out.slice(0, -1) : out;
  }

  function translit(text, { mode = 'lenient', userDict = {} } = {}) {
    const custom = {};
    for (const [k, v] of Object.entries(userDict)) custom[k.toLowerCase()] = v;
    const prepared = text.replace(LOCATIVE, (m, w) => {
      const key = (w + 'ma').toLowerCase();
      if (has(custom, key)) return custom[key];
      if (has(dictionary, key)) return correct(dictionary[key]);
      return m;
    });
    return prepared.replace(PATTERN, (token) => {
      if (has(special, token)) return special[token];
      if (token.startsWith('{') || token.startsWith('http://') || token.startsWith('https://') || token.startsWith('www.')) return token;
      if (IS_DIGIT.test(token)) return token;
      const first = token.charCodeAt(0);
      if (!IS_LETTER.test(token) || first >= 128) {
        return token.split('').map((ch) => (has(special, ch) ? special[ch] : ch)).join('');
      }
      const key = token.toLowerCase();
      if (has(custom, key)) return custom[key];
      return correct(has(dictionary, key) ? dictionary[key] : word(token, mode));
    });
  }

  /** Dictionary words that start with the typed roman prefix, for the suggestion strip. */
  function suggest(prefix, limit = 6) {
    const p = prefix.toLowerCase();
    if (!/^[a-z]{2,}$/.test(p)) return [];
    let lo = 0, hi = dictKeys.length;
    while (lo < hi) { const mid = (lo + hi) >> 1; if (dictKeys[mid] < p) lo = mid + 1; else hi = mid; }
    const out = [], seen = new Set();
    for (let i = lo; i < dictKeys.length && out.length < limit && dictKeys[i].startsWith(p); i++) {
      const dev = correct(dictionary[dictKeys[i]]);
      if (!seen.has(dev)) { seen.add(dev); out.push({ roman: dictKeys[i], devanagari: dev }); }
    }
    return out;
  }

  return { translit, suggest, previewKey: (k) => (has(consonants, k) ? consonants[k] : has(vowels, k) ? vowels[k] : '') };
}

export async function loadEngine(base = './data/') {
  const get = (n) => fetch(base + n).then((r) => { if (!r.ok) throw new Error(n + ' ' + r.status); return r.json(); });
  const [mapping, dictionary, corrections] = await Promise.all([
    get('mapping.json'), get('dictionary.json'), get('orthography_corrections.json'),
  ]);
  return createEngine({ mapping, dictionary, corrections });
}
