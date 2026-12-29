<!-- V17 · 2026-12-29 03:39 CST -->
This folder holds the System Design Atlas: a book of laws, numbers and small programs in Java and Python, built from the same engine as the algorithms book in the folder `book-v2`.

It is a sample of sixteen laws, the eight laws of Part 1 and the eight laws of Part 2, and the first eleven rungs of the ladder of Part 3. It is made so that the style can be judged before the rest is written. The plan for the whole book is on the last page of the book itself.

How to build it, from inside the folder `book-v2`:

    python3 -I tools/build.py check --book ../book-sd
    python3 -I tools/build.py run --book ../book-sd
    python3 -I tools/build.py build --book ../book-sd --name NAME_V1

The build compiles and runs every program in Java and in Python, stops when a hidden check does not end with OK or when the two outputs differ without a reason, and writes a PDF and an EPUB. The settings are in `book.json`. The chapters are in `chapters/`, the shared random-number code in `lib/snippets.md`, and the sources of the story boxes in `sources.csv`.
