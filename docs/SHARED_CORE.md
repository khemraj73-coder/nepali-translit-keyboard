# Shared core synchronization

Canonical source: https://github.com/khemraj73-coder/nepali-translit. Sync mapping.json, dictionary.json and orthography_corrections.json with `python tools/sync-from-translit.py ../nepali-translit`.

The Kotlin port mirrors Python longest-match tokenization, dictionary precedence, strict/lenient suffix handling, exact-word corrections, dictionary-backed spaced locative fusion and protected-token pass-through. Keep test-vectors.json synchronized with upstream tests. Prefix suggestions are a UI extension. Upstream Python does not currently implement uppercase retroflex distinctions, so this project does not invent them.

Upstream data attribution and MIT licence texts are preserved under `data/`.
