# Varnavinyas correction-table attribution

This project adapts 38 explicit Section 4 shuddha/ashuddha correction pairs
from Varnavinyas. Only exact source-table pairs are included; no Varnavinyas
implementation code, lexicon, generated dictionary, or unrelated rule inventory
is copied.

- Upstream: https://github.com/nepalibhasha/varnavinyas
- Source file: crates/prakriya/src/correction_table.rs
- Source policy: docs/RULE_SOURCE_POLICY.md
- Retrieved: 2026-12-12
- License: MIT; see VARNAVINYAS-MIT-LICENSE.txt.

The correction pairs are intended for exact whole-word normalization only.
They are not applied as substring replacements. Ambiguous grammatical or
phrase-level decisions remain outside this table. The upstream project aligns
its rules with the Nepal Academy references listed in its source policy.
