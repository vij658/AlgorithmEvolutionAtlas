<!-- V3 · 2026-12-26 21:07 CST -->
# Book V2: the axioms, Layer 1 and the first problems

This folder builds **a book to read on a colour e-ink reader**: *The Axioms and Layer 1*. It is the second take on the first Atlas layer book (the first take is in `../layers/`). It comes out as a PDF and an EPUB from the same text.

## What is in the book

| Part | Source file | What it holds |
|---|---|---|
| Front | `chapters/00-front.md` | how to read the book, the boxes, Java and Python on one page |
| Axioms | `chapters/01` to `06` | 27 axioms in six parts, plus two interludes (containers; same or different) |
| Maths shelf | `chapters/07-math-shelf.md` | sixteen yellow cards, M1 to M16, on the maths that coding leans on: powers, logarithms, counting, growth, bases, statistics, random numbers, sets, vectors, matrices, graphs, fitting a line, remainders, chance, distributions and reading an A/B test |
| Problems 1 to 14 | `chapters/10-problems-l0.md` | problems that need only axioms |
| Layer 1 | `chapters/20-layer1.md` | 11 block cards, and a map of the other 37 blocks |
| Atlas map | `chapters/90-atlas-map.md` | which card is which entry of the Atlas registry |
| How it was checked | `chapters/zz-back.html` | notes added to the last page |

Problems 15 to 20 are paused. When they come back they go in `chapters/30-problems-l1.md`, and the "next edition" words in the cards are removed.

## How to build

Run everything from inside this folder.

    python3 -I tools/build.py check                      lint the sources
    python3 -I tools/build.py run                        compile and run every example, in Java and Python
    python3 -I tools/build.py build --name BASE_V<N>     make the PDF and the EPUB
    python3 -I tools/build.py build --only 20 --no-epub  a quick build of a few chapters

Outputs go to the staging folder named in `tools/build.py`, never into the repository.

## The rules the lint enforces

- Every file starts with a line that holds its version and the time. `tools/stamp.py FILE` writes it.
- No web address in any `.md` file. Addresses live in the address column of `sources.csv`.
- No dollar sign anywhere in the sources.
- Every code line shown is at most 88 characters wide, so it fits the reader without wrapping. Hidden checks are exempt.
- Every example that is shown has a Java version and a Python version. If the two print different things it carries the `diff` flag, and the book shows both outputs.
- Keys are unique, and every `needs=` and `stands=` names a card that exists and comes earlier.

## How a card is written

A card is a few lines of a small markup (see the top of `tools/build.py`): a header line that starts with `@@`, then paragraphs, boxes written as `::: kind ... :::`, figures written as `@@fig`, and code in fenced pairs with the same `ex=` id. Methods from earlier cards are pulled in with `//@borrow name` (Java) or `#@borrow name` (Python) from `lib/snippets.md`; the build copies them in and labels where they came from.

## Rules about content

- Own words. No long quotations, no copied problem statements, no third-party text.
- A story is shown only with a source named in `sources.csv`, and with its sureness label: documented, independent, folklore or unknown.
- Notes on the book's history, with the decisions and the versions, are in `notes/`.
