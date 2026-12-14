# Atlas 2.0 pipeline

How a thousand concepts get mapped, one small piece at a time, without any session having to remember the whole. `CLAUDE.md` is the short version every session reads; this is the reasoning and the numbers.

## 1. The idea

- **The session is the worker.** It holds one idea at a time.
- **The repository is the memory.** Every input, link, parent, card and result is a row or a file that a tool can look up.
- **The code is the referee.** It builds what the worker reads, and it refuses work that breaks a rule.

Nothing depends on a session remembering something. A new session reads `CLAUDE.md`, asks `next`, reads one pack, writes one card.

## 2. Why this is not a trained model

- There are about 1,000 concepts and 4,000 problems, and no labels for "this must come before that". A model trained on that would give a score, not a reason. The Atlas needs reasons: the need, the wall, the fix.
- What is worth borrowing from transformers is attention: for each piece of work, weight and fetch the relevant parts of everything known. Here that is the **pack**, built by code from every registered input, with fixed rules about who is authoritative for what (name from the Atlas list, difficulty from the LeetCode table, order from the graph, history only if it has a source).
- Embeddings may later help *find* possible aliases. Every candidate would still be judged and recorded (rule 2 in `CLAUDE.md`).
- Learned ranking becomes worth trying only once there is progress data (a learner's own results) to learn from.

## 3. Memory in three tiers

| Tier | Holds | Read how | Size |
|---|---|---|---|
| L1, in the session | `CLAUDE.md`, one `next` line, one pack | every touch | about 0.7k fixed, then 0.4k to 0.65k per idea |
| L2, repository files | ideas, links, placements, cards, ledger, table-of-contents rows | only through `pack`, `find`, `candidates`, `status` | never loaded whole |
| L3, raw inputs | Word files, saved pages, lists | only by an extract script at intake | never in a card session |

## 4. The tables

| File | One row is | Key columns |
|---|---|---|
| `data/dimensions.csv` | one input (a list, a book, a sheet) | id, name, status, where, joins_to, limits |
| `data/ideas.csv` | one concept | `idea_id` (I-A0123), name, kind, category, subcategory, `needs` (parents), `glue`, `merged_into` |
| `data/idea-links.csv` | one idea tied to one item of one input | idea, dim, item, role (`is`, `names`, `uses`, `part-of`), match, confidence, by |
| `data/idea-links-private.csv` | the same, for private inputs only | same columns |
| `data/placements.csv` | one problem under one idea | problem, idea, delta (`anchor`, `constraint`, `structure`, `combo`), confidence |
| `data/pipeline.csv` | one thing that happened (append-only) | date, idea, stage, result, pack hash, tokens, note |
| `data/link-none.csv` | one item judged to have no idea | dim, item |
| `data/ideas/I-A0123.md` | one card | front matter, nine sections |

An idea's **level** is one more than its deepest parent. An idea unlocks when its parents are done. `needs` means "what you need in your head first".

## 5. The stages

```
intake ─ seed ─ resolve ─ skeleton ─ placement ─ card ─ verify ─ publish
 (once   (code)  (judge    (parents   (judge      (write  (fresh   (code)
 per              ranked    + glue)    ranked      from    session,
 input)           candi-               candi-      pack)   sampled)
                  dates)               dates)
```

| Stage | Worker | Reads | Writes | Referee | Unit |
|---|---|---|---|---|---|
| Intake | script | the raw input | rows, a registry row | `dims.py check` | one input |
| Seed | code | the 1000 list, LeetCode table | ideas, exact-name links | `gate --all` | all, once |
| Resolve | session | `candidates D02` or `D09` | `link --batch` / `link --none`; `merge` | link validation | 15 items |
| Skeleton | session | the ideas of one subcategory with their links | `needs --batch` | no cycle, parents exist, glue when two or more | 20 ideas |
| Placement | session | `candidates D01` | `place --batch` / `place --none` | problem and delta validation | 25 problems |
| Card | session | one pack | `data/ideas/<id>.md` | `gate`: titles, sections, history labels, quotes, every hit acknowledged | 1 idea |
| Verify | a fresh session | the card and its pack | `verify ok` or `verify fail --note`; `place --drop` for a wrong placement | `ok` re-runs the gate; `verified` needs the row | every one of the first 100 cards, then 1 in 3, then 1 in 5 |
| Publish | code | everything | views (`build_atlas_view.py`, `build_hub.py`), appendices, CHANGELOG | `stage.py` leak guard, `dims.py check` | per release |

Resolve and Placement are cheap because code ranks the candidates first (shared words, the problem's tags, the chapter it appears in) and the session only judges. Skeleton comes before cards so the graph can be reviewed while it is still cheap to change.

**Seeing the result.** `python3 -I tools/build_atlas_view.py` writes `views/atlas.html`, one page that opens in any browser with no server and no internet: progress by stage, the ideas by category with filters and search, each idea's parents (A + B = C), card, placed problems and linked inputs, the levels, and the registry of inputs. It reads only `data/`, leaves private inputs out unless you pass `--private` (never commit that file), and changes nothing. A stage that has not run is shown as pending, never as none. Rebuild and commit it after each fold-in; `stage.py` rebuilds it inside the staged tree, so a staged page always matches its data. GitHub shows an HTML file as source: download the file, or open it from the chat, to see it. The LeetCode problem list has its own page, `views/hub.html`.

## 6. How every dimension is considered, every time

- **The pack names every registered input.** Each is `HIT n` (rows linked to this idea), `none linked yet` (rows exist, nothing linked), `unknown` (not extracted, with the reason), or `not supplied yet`. Nothing can be skipped quietly.
- **The gate forces an answer.** Each `HIT` input needs a bullet in the card's Dimensions section saying what it told you, or why it was set aside.
- **The hash notices change.** `pack_hash` is a hash of the real inputs: parents and the first sentence of each parent's Fix, the glue, the links and what each linked item says, the placements. If any changes, the card is stale and `next redo` lists exactly those cards. A reformatted pack changes nothing.
- **A new input.** Register it, extract it, crosswalk it, then run a Resolve job for it. Only the ideas that gained a link go stale.
- **Private inputs** appear in the pack marked PRIVATE. Their notes go in `private/ideas/<id>.md`, their links in the private link file, and the public card may not mention them. They are left out of the hash, so a card moves between repositories unchanged.

## 7. What can go wrong, and what catches it

| Failure | Caught by |
|---|---|
| An invented LeetCode number or a wrong title | the gate checks both against the table |
| An invented history, or one with no source | the gate: a label on every bullet, `[src: ...]` unless unknown; verify |
| One input quietly ignored | the pack lists all; the gate wants a bullet for each hit |
| A cycle, a missing parent, two parents with no glue | `needs` refuses and writes nothing |
| An input changed after the card was written | the hash: stale, listed by `next redo` |
| The same concept listed twice | `merge`: nothing is deleted, links and parents follow |
| Private material in a public card | the gate; private links in their own file; the stage script's leak guard |
| A long quotation or copied text | the gate: no quote over 15 words, 650 words at most |
| A session approving its own card | `verified` needs a `verify ok` row from the ledger |
| A bug in the tools | `python3 -I tools/test_atlas.py` (the suite was also run against deliberately broken copies of the checker, to confirm it notices) |
| A problem placed from its title alone | placements carry a confidence; the pack marks unchecked ones `[low]`; the gate warns when a card features one; `verify ok` confirms the ones the card features; `place --drop PROBLEM IDEA --note WHY` takes back a wrong one, and the cards that used it go stale |

## 8. Tokens per touch

Measured in this repository (characters divided by four, so an estimate, not billing):

| Item | Tokens |
|---|---|
| `CLAUDE.md` (once per session) | about 750 |
| `templates/card.md` (once per session) | 490 |
| `next` | 40 |
| a pack: an idea with only its seed link, or one with several inputs linked | 350 to 450, or 500 to 650 (a repository that holds private inputs adds about 60) |
| the card the session writes | 660 to 730 |
| `gate` and `log` | about 20 |
| a Resolve batch of 15 tags or chapters | 730 to 760 |
| a Placement batch of 25 problems | 1,580 |

Once problems are placed, a pack also lists them, about 13 tokens each (ten at most). A card therefore adds about 1.4k tokens to a session, and a session has about 1.2k fixed. Ten cards in one session is about 15k tokens of new content. Short sessions are cheaper than one long one, because a long session re-reads everything it has already seen on every turn.

## 9. The work, in batches

The 1000 list is 19 categories, 50 subcategories, exactly 20 ideas in each. One subcategory is one skeleton batch.

| # | Category | Subcategories | Ideas |
|---|---|---|---|
| 1 | Array Manipulation | 3 | 60 |
| 2 | Searching & Sorting | 3 | 60 |
| 3 | Linked Lists | 1 | 20 |
| 4 | Stacks & Queues | 2 | 40 |
| 5 | Trees | 4 | 80 |
| 6 | Graphs | 6 | 120 |
| 7 | Dynamic Programming | 9 | 180 |
| 8 | Backtracking | 2 | 40 |
| 9 | Greedy | 2 | 40 |
| 10 | Hashing | 2 | 40 |
| 11 | Strings | 3 | 60 |
| 12 | Math & Number Theory | 3 | 60 |
| 13 | Bit Manipulation | 1 | 20 |
| 14 | Divide & Conquer | 1 | 20 |
| 15 | Heaps & Priority Queues | 2 | 40 |
| 16 | Advanced Data Structures | 2 | 40 |
| 17 | Concurrency & System Design | 1 | 20 |
| 18 | Randomized Algorithms | 1 | 20 |
| 19 | Miscellaneous | 2 | 40 |

Cards are written level by level: an idea waits until its parents have cards, so a card can quote its parent's Fix.

## 10. The table of contents is the spine

`book/evolutionary-atlas-toc` in the Atlas repository is read by `tools/extract_toc.py` into `data/atlas-*.csv` (input D09): 229 chapters in 27 eras, the came-from and leads-to links between chapters, the family and Pattern, Blind and Foundation labels, and 554 canonical-problem lines, 420 of which match a LeetCode title exactly.

- **Two kinds of edge.** The table of contents calls its own arrows a map, not a prerequisite chain. They record how ideas evolved in the book's story. `needs` in `ideas.csv` records what you must understand first. One may seed a guess for the other; they are never merged.
- **Outputs that fill the book's appendices.** The skeleton (`needs` with `glue`) is Appendix B, the combination map A + B = C. Placements give Appendix D, the canonical problem index. Verified history gives Appendix F, the timeline.
- **Cleanups found while reading it.** The Blind numbers are not unique labels (23 of the 74 in use point at more than one problem), so LeetCode numbers are the ids and the labels are mentions. Patterns 6, 9 and 90 and Foundations 17 and 19 appear nowhere. Chapter 18 says it came from chapter 16, but chapter 16 does not lead to it. Installments 1 and 25 still say the ML Era has 26 chapters; the entries list 30. Sixteen of the 30 ML chapters have rough notes.

## 11. Commands

`python3 -I tools/atlas.py -h` lists them all: `next`, `pack`, `find`, `candidates`, `needs`, `link`, `place`, `merge`, `gate`, `log`, `verify`, `status`, `seed`. Tests: `python3 -I tools/test_atlas.py`. Registry: `python3 -I tools/dims.py check`.

Duet runs the volume stages through one tool: `python3 -I tools/job.py start KEY` begins a job, `now` serves the next piece of work and prints the status block, `done IDEA` gates and logs a card, and `finish` runs the checks, writes the report, commits and pushes the job's own branch. What each job is and may change is on its card in `duet/jobs/`; `duet/README.md` has the order and the credit terms. `tools/check_job.py` is the check made before a job's branch is merged. The queue each stage works from is one function, `queue()` in `tools/atlas.py`, used by both `next` and `job.py`, so what you are shown and what a job serves cannot disagree.
