// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Runs the shared regression vectors and the Kotlin ConformanceTest cases
// against the web engine, and checks web/data matches the Kotlin resources.
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
import assert from 'node:assert/strict';
import { createEngine } from '../engine.js';

const root = join(dirname(fileURLToPath(import.meta.url)), '..', '..');
const read = (p) => readFileSync(join(root, p), 'utf8');
const res = 'translit-core/src/main/resources/';
for (const n of ['mapping.json', 'dictionary.json', 'orthography_corrections.json']) {
  assert.equal(read('web/data/' + n), read(res + n), `web/data/${n} is out of sync with ${res}${n}`);
}
const e = createEngine({
  mapping: JSON.parse(read(res + 'mapping.json')),
  dictionary: JSON.parse(read(res + 'dictionary.json')),
  corrections: JSON.parse(read(res + 'orthography_corrections.json')),
});
const vectors = JSON.parse(read('translit-core/src/test/resources/test-vectors.json'));
let pass = 0;
for (const { input, expected } of vectors) { assert.equal(e.translit(input), expected, `input=${input}`); pass++; }
assert.equal(e.translit('jaanchu', { mode: 'strict' }), 'जान्चु');
assert.equal(e.translit('jaanchu', { mode: 'lenient' }), 'जान्छु');
assert.equal(e.translit('namaste', { userDict: { namaste: 'नमस्कार' } }), 'नमस्कार');
const x = e.translit('hello {World} https://example.com 2026 😊');
for (const keep of ['{World}', 'https://example.com', '2026', '😊']) assert.ok(x.includes(keep), keep);
assert.ok(e.suggest('nam').length > 0, 'suggestions for "nam"');
assert.deepEqual(e.suggest('a'), []);
console.log(`web engine: ${pass}/${vectors.length} shared vectors + mode, custom-dictionary, protected-token and suggestion checks passed`);

// Personal-dictionary import/export and history helpers (web/dictio.js).
const { exportDict, parseImport, pushHistory, MAX_WORDS } = await import('../dictio.js');
const round = parseImport(exportDict({ ghar: 'घर', namaste: 'नमस्ते' }, '0.4.0'), {});
assert.deepEqual(round.words, { ghar: 'घर', namaste: 'नमस्ते' }); assert.equal(round.added, 2);
assert.equal(parseImport('not json').error, 'json');
assert.equal(parseImport('[1,2]').error, 'shape');
const bad = parseImport(JSON.stringify({ words: { 'ok': 'ठीक', 'B@d': 'x', empty: '', xss: '<b>', long: 'क'.repeat(61) } }), {});
assert.deepEqual(bad.words, { ok: 'ठीक' }); assert.equal(bad.skipped, 4);
const big = parseImport(JSON.stringify(Object.fromEntries(Array.from({ length: MAX_WORDS + 5 }, (_, i) => ['w' + String.fromCharCode(97 + (i % 26)).repeat(1) + 'a'.repeat(1 + Math.floor(i / 26)), 'क']))), {});
assert.ok(Object.keys(big.words).length <= MAX_WORDS);
let h = []; for (let i = 0; i < 12; i++) h = pushHistory(h, 'r' + i, 'o' + i, i);
h = pushHistory(h, 'r5', 'o5', 99);
assert.equal(h.length, 10); assert.equal(h[0].out, 'o5'); assert.equal(h.filter((x) => x.out === 'o5').length, 1);
console.log('web dictio: import/export validation and history checks passed');
