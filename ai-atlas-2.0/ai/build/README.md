<!-- V5 · 2026-12-23 15:30 CST -->
# build: the reading edition of the AI Atlas

Seat E1 built the builder (done 14:34 CST). Seat ED rebuilds this folder after each merged layer. `python3 -I tools/aibuild.py` writes `ai-atlas-reading-edition_<date>_V<n>.html` here; `python3 -I tools/aibuild.py test` runs the edition tests of METHOD section 9. Older editions are kept.

Newest: V5 (15:31 CST), built by ED after layer 2 was merged (L2a and L2b done): the axioms, the pages of layer 1 and the 21 block pages of layer 2. Its MARKDOWN, FIXTURE and EDITION tests pass. The PHONE test (headless Chrome at 430 pixels) did not run: this session has no Chrome.

V4 (15:11 CST): the axioms and layer 1.
