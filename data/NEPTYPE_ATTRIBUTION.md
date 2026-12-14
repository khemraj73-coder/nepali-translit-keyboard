# NepType dictionary attribution

This project incorporates the first-choice spellings for 1,652 Roman keys from
NepType's project-authored common spelling preferences, with additional local
corrections maintained by this project.

- Upstream project: https://github.com/anuphunt/nep-type
- Upstream source file: `engine/data/common-spelling-preferences.json`
- Upstream file blob: `59b66e9721ee9bdf2409ef0fd18481bfc90e6cf2`
- Upstream source commit recorded in that file: `6a109b4f575a5c341abfeffd25e16d05d4107d3a`
- License: MIT; see `NEPTYPE-MIT-LICENSE.txt`.

Only the first preferred spelling is imported into the active lookup dictionary.
Alternative candidates, third-party corpus indexes, and third-party datasets are
not copied. Existing local dictionary entries retain precedence. Two requested
local corrections, `hajurko` → `हजुरको` and `sampurna` / `sampoorna` →
`सम्पूर्ण`, are maintained as project-local additions.

The upstream preferences are an everyday typing resource, not a guarantee that
every entry is formal or universally preferred in every context. Ambiguous
spellings still require context or user correction. In particular, the standalone
`ma` remains `म`; it is not globally changed to `मा`.
