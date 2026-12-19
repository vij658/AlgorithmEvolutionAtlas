# The Axioms and the Layers

One book, built from the tree (`data/ideas.csv`, `data/placements.csv`): the 24 axioms first, then every block one layer above
the highest block it needs, the same layers as the tree page. Each layer is a story (`text/layer-N.md`) and two Java files:

- `java/LayerN.java`: the blocks of the layer, in the order a reader meets them, each under `// @block ID name`.
- `java/LayerNProblems.java`: the problems that stand on the layer, each under `// @problem NUMBER title`, with a
  `// asks:` line in our own words and a method `lcNUMBER...` that calls its main block and its also-blocks.
  A problem's layer is the highest layer among its main block and its also-blocks.
  Premium problems, and problems listed in `title-only.csv`, have a number and a title and no code.

A layer calls only lower layers or its own earlier methods, always by qualified name (`Layer1.digits`), never by copying.
Every file ends with `selfCheck()`.

    python3 -I layers/gate.py                 the gate: compile on Java 11, run every selfCheck, no upward calls, ...
    python3 -I layers/gate.py --progress BR   the gate, and rewrite progress.csv (BR names the branch)
    python3 -I layers/build.py --out FILE     the page: one self-contained HTML file (views/ is not committed)
    python3 -I layers/build.py --split        an index page plus one page per layer, beside FILE

The page needs no network. Past 12 MB (`SPLIT_AT` in build.py) build.py splits it on its own: the index keeps the
title and the contents, each layer gets FILE's stem plus `-L<n>.html`, and every link between the pages is relative.
`--single` keeps one page whatever its size.

The page uses the full screen width. Every axiom and block is a box and every problem is a box, in columns that
fill the width. An axiom's code is open; every other code box folds. Each code box has a Copy button, and Expand all
and Collapse all sit on the page, on every layer, on every section and on every group of problems. Click a heading to
fold it. Light colours by default, one hue per layer, and a Dark button.

`progress.csv` says where the work stands, so the next session resumes from it.
