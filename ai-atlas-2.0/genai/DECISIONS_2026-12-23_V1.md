<!-- V1 · 2026-12-23 14:33 CST -->
# DECISIONS of the Gen AI skeleton (A0)

| # | decision | why | how to undo |
|---|---|---|---|
| D1 | Java 11, standard library only, for every class and referee | same checker and rules as the other tracks | change the tool and rewrite the classes |
| D2 | Layers in this order: axioms; text as numbers; look back; train it; shape it; serve it; ground it; act; judge and guard; other modalities; designs | each layer opens on what the one below cannot do (`data/layers.csv`) | edit `layers.csv` and the lanes |
| D3 | A layer with more than 12 blocks is split into lanes a and b; a lane seat needs X1, X2, X3 and the seat of every lane holding a block one of its blocks needs | lead message of 2026-12-23 14:13; `check` enforces it on all layers | restore the old test in `tools/gencheck.py` |
| D4 | Volatile and product facts live only in `data/facts.csv`, recheck at most 60 days out | START-GENAI section 3 | none needed |
| D5 | `start` pushes the new seat branch with an empty commit | a second starter must see the seat as running (lead order) | remove three lines in `tools/genatlas.py` |
| D6 | No `ai/` id is used yet | each lane seat can ask when it needs one of the CONTRACT ids | add the id to a block's needs |
| D7 | NumPy, PyTorch and service names in block rows are unchecked pointers | lane seats verify them against library documentation | none needed |
| D8 | Sources marked `checked=yes` were read at abstract or page level through search results or a summarising fetch, not in full | time and access; said on the Facts too | S seats deepen them |
