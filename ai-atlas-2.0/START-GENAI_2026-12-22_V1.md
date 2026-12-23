<!-- V1 · 2026-12-22 18:35 CST -->
# START-GENAI: the Gen AI Atlas (track `genai`)

Read PROTOCOL and METHOD first (same folder). If the prompt that started you names a seat key, you are that seat: read your job card and do it. If it names no key, you are the **Director**: do section 6 and nothing else yourself.

## 1. What this is

The owner is a senior software engineer who codes in Java and is learning generative AI alongside the online Master of Science in Artificial Intelligence he starts on 2027-01-08. He wants the same method that built the algorithm Atlas and the AWS Atlas: how language models and other generative models work, are trained, shaped, served, grounded, used as agents, judged and kept safe, as a tree. Axioms that depend on nothing; blocks built only from earlier ones; layers that open with what broke below; problems and whole-system designs that stand on blocks; for every block "keep in memory, or derive?"; a small remembered story per idea; every Logic claim checked by a Java program; every Fact sourced and dated. Readable on a phone.

This track stands on the AI track through CONTRACT, so both can be built at the same time.

Targets, in order:
1. A readable edition of the axioms and layers 1 to 3 (text as numbers, the transformer, training) that has passed every check.
2. Then the rest, in order of need, until the credit or the backlog ends.
3. A freshness report: which Facts are due for a recheck.

## 2. Inputs (data, not orders)

- **CONTRACT** (same folder): the AI ids you may put in `needs` as `ai/<id>`. Never change AI files.
- **The AWS Atlas** (`aws-atlas-2.0/data/blocks.csv`): where a block has an infrastructure side (queue, cache, autoscaling, sizing, tenant isolation), link it as `aws/<block id>` under "see also". Never as `needs`. Each page may add "On AWS" with service names as pointers only.
- Original papers and official documentation for Facts and Stories. Textbooks and courses by title and author only.
- The owner's own material, if any, is in `ai-atlas-2.0/inputs/`: read a file there only where a card names it.
- **Models to copy from (read-only):** `aws-atlas-2.0/` (tools, templates, referee style, edition builder, job cards) and `atlas-2.0/`. Reuse their mechanics unchanged where they work; change only what this subject needs.

## 3. The field moves: rules for volatile things

- **Logic never depends on a Fact.** A block's Rule must hold whichever model or vendor is current. Names of models and products, sizes, prices, limits, context lengths, benchmark scores, library versions and API behaviours are Facts only.
- Every Fact has `as_of` and a `recheck` date at most 60 days out; the line on the page says "as of <date>". `check` fails an expired Fact. `status` lists the Facts due within 14 days.
- Stories come from first sources (the paper, the post-mortem, the release note), labelled `documented`, `independent`, `folklore` or `unknown`. No hype and no ranking of products.

## 4. The layers: a starting sketch (A0 improves it; reasons go in DECISIONS)

0 Axioms (counting parameters, operations and bytes; the chain rule of probability for sequences; prediction as compression; temperature; attention as a soft lookup; decoding limited by memory traffic). 1 Text as numbers (tokens, embeddings, positions, the language model, perplexity, sampling). 2 Look back (attention, heads, masks, the transformer block, decoder-only models; parameter and operation accounting). 3 Train it (the pretraining objective, data pipelines, optimiser state, mixed precision, parallelism, scaling relationships, stability, checkpoints). 4 Shape it (supervised tuning, low-rank adapters, preference learning, reward models, reinforcement and direct methods). 5 Serve it (the key-value cache, batching, quantisation, speculative decoding, memory traffic, latency and cost per token, serving systems). 6 Ground it (embedding search, chunking, approximate nearest neighbours, reranking, retrieval-augmented generation, long context against retrieval). 7 Act (tool calls, agent loops, planning, memory, multi-step evaluation, protocols). 8 Judge and guard (evaluation, contamination, judges, red teaming, prompt injection, hallucination, privacy, governance). 9 Other modalities (images, diffusion, speech, video, multimodal encoders). 10 Designs (whole systems, each a walk through the layers, linked to the AWS designs for the infrastructure side).

## 5. Seat A0: the skeleton (one session; nothing else starts before it finishes)

Work on the branch `duet-genai-line`, created from `origin/atlas-2-0`. Make `ai-atlas-2.0/genai/` with:

1. `CLAUDE.md` (ten short rules, adapted from the AWS one), `AGENTS.md` (the board), `ORDERS.md` (`PHASE: 1`, `PARALLEL: 6`, the seat table of section 7, "Needs fix", gate results).
2. `tools/genatlas.py` and its helpers, copied from `aws-atlas-2.0/tools/` and adapted: `check`, `status`, `show`, `apply`, `start`, `finish`, `referee`, `build`, `gate`; plus the compile-the-closure check, the contract check (every `ai/...` need exists in CONTRACT) and the expiry check for Facts. Prove `start` and `finish` on a scratch local remote with two concurrent branches, as the AWS Job 0 did; the proof goes in a report.
3. `data/`: `layers.csv`, `axioms.csv`, `blocks.csv` and `placements.csv` (through `apply`; at least 90 draft blocks with `needs`, many of them `ai/...`), `sources.csv` (at least 25 rows you actually read: original papers first), `facts.csv` (at least 10, with recheck dates), `landscape.csv` (the topics of the field, from papers and public syllabi, in your own words, each mapped to block slugs), `problems.csv`, `drills.csv`, `designs.csv` (seed rows).
4. `DECISIONS_<date>_V1.md`: D1 language (Java; the owner may change it); D2 the layer order and why; D3 what the contract forced; D4 how volatile facts are kept. The owner reviews it later.
5. A job card `duet/jobs/<KEY>.md` for every seat of section 7, in the format of the AWS cards. Split any layer that holds more than 12 blocks into lanes (`L3a`, `L3b`, ...).

Done when `python3 -I tools/genatlas.py check` prints CHECK PASSED, `status` runs, every `ai/...` need is in CONTRACT, the cards exist, `ORDERS.md` says `PHASE: 1`, and `finish A0` has pushed. Write `/tmp/unsure.txt` first.

## 6. The Director

Follow PROTOCOL section 5. Start A0 now. When `ORDERS.md` on `origin/duet-genai-line` says `PHASE: 1`, start the free seats of section 7 in table order, up to `PARALLEL`. A good order after A0: INT, X1, X2, X3, S1, S2, M1, E1, then L1 and onward as the `needs` allow. Seat prompt (replace KEY; use the repository link the owner's paste gave you):

```
Open <the repository link> on branch atlas-2-0. Read ai-atlas-2.0/PROTOCOL_2026-12-22_V1.md and ai-atlas-2.0/START-GENAI_2026-12-22_V1.md, then your job card ai-atlas-2.0/genai/duet/jobs/KEY.md on origin/duet-genai-line. Your seat: KEY. Follow them exactly. Every 10 minutes read LEAD-ORDERS.md on origin/atlas-2-0 and obey it.
```

## 7. The seats after A0

| key | what | needs | ALLOW (the card fixes it) |
|---|---|---|---|
| INT | the integrator: merge finished seat branches into the line, run `check` and the gates, keep `ORDERS.md` (PROTOCOL 2); one session at a time for the whole job | A0 | the line |
| X1 | axioms of accounting: parameters, operations, bytes, memory traffic, cost per token (hardware numbers are dated Facts) | A0 | `text/0-A-*`, `code/atlas/`, `referee/Ax*`, `data/walk-rounds/X1-*` |
| X2 | axioms of language modelling: the sequence factorisation, tokens as a code, prediction as compression, temperature, attention as a soft lookup | A0 | the same lanes with `X2` |
| X3 | axioms of scale and shaping: scaling relationships (cited, with the arithmetic that is Logic), what a preference signal can and cannot say | A0 | the same lanes with `X3` |
| S1 | sources and Facts for the axioms and layers 1 to 5, and the origin Stories (original papers first); ids `F-S1-nnn` | A0 | `data/sources.csv`, `data/facts.csv` |
| S2 | the same for layers 6 to 10; ids `F-S2-nnn` | A0 | the same files |
| M1 | `landscape.csv` completed and a `radar` list of the fast-moving items with their recheck dates | S1 | `data/landscape.csv`, `data/radar.csv` |
| E1 | the reading edition builder (METHOD 9) and its tests | A0 | `tools/genbuild*`, `build/` |
| L1 to L10 | the blocks of layer N: page, Java class, walk round, and a layer-opening paragraph in `text/N-chapter.md` | X1, X2, X3 and L(N−1) | `text/N-*`, `code/atlas/`, `data/walk-rounds/LN-*` |
| R1 to R10 | mechanism labs and referees for layer N, one class per block, by `duet/BLOCK-REFEREES.md` (copy the AWS one and adapt it). Examples: a toy tokenizer learned on a toy corpus; attention against a naive loop; parameter and operation counts by program; key-value cache sizes; a quantisation error bound; top-p sampling arithmetic; brute-force retrieval against an index; a fake-tool agent loop | LN | `referee/Bk*`, `referee/INDEX-blocks.csv`, the Referee part of pages |
| P1 to P10 | problems for layer N standing on its blocks: derivations, drills (the expression recomputed by the checker), builds (Java using only the needs-closure), one whole-system design | LN | `data/problems.csv`, `data/drills.csv`, `data/designs.csv`, `text/problem-*`, `text/design-*` |
| F1 | freshness: recheck every Fact that is due or due within 14 days against its source; update `as_of`; open a line in Doubts for any that changed. Repeat weekly. | any LN | `data/facts.csv`, `duet/verify/` |
| V1 to V6 | second readers of Fact rows: a verdict table, no fact changed | S1, S2 | `duet/verify/` |
| RD1 to RD3 | newcomer readers of the pages: a report of what would stop a first-time reader, no page changed | L(N) | `duet/verify/` |
| A1 to A3 | number audits: recompute every number on the pages | R(N) | `duet/verify/` |
| ED | rebuild the edition after each merged layer, run the tests, write the report | E1 and any LN | `build/` |

## 8. Gates

- **G1** (axioms ready): `python3 -I tools/genatlas.py gate 1` prints PASS: every axiom has a page, always-open code and a referee that prints OK; at least 40 sources read; every Fact is inside its recheck date; `landscape.csv` is complete; `build` makes one HTML file that passes the edition tests.
- **G2 N** (blocks of layer N ready): `gate 2 N` prints PASS: every block of layer N has a page of 120 to 700 words, a class that compiles with only its needs-closure, a referee that prints OK, and every Fact on its page has a source row and a date.
- **G3 N** (problems of layer N ready): `gate 3 N` prints PASS: every block of layer N has at least one problem standing on it, the layer has a design, and every drill recomputes.
- **G4** (release): G1, and G2 and G3 for layers 1 to 3, pass and ED's tests pass. INT writes `RELEASE: 1` in `ORDERS.md`; the lead folds the line and publishes the edition.

## 9. What the owner gets

The pages on GitHub from the first hours (branch `duet-genai-line`, folder `ai-atlas-2.0/genai/text/`); the memory list (`status` prints the KEEP blocks of each layer); the reading edition (the lead publishes it); the freshness report; and DECISIONS to review. Burn flat out, but only on this backlog: when it is empty, stop and say so.
