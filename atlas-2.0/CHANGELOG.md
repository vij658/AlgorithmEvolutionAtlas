# Changelog

## Unreleased

- Scaffold: grammar and data model (`ATLAS-2.0.md`), LeetCode fact table (4,129 rows) with its licence notice, the dimension hub, the stage script, Duet job prompts.
- Dimension registry (`data/dimensions.csv`) and its checker (`tools/dims.py`). The Algorithms 1000 list is extracted to rows (`data/a1000-items.csv`) and linked to the LeetCode table by exact title (214 links). `CLAUDE.md` gives every session the same rules.
- The table of contents of the book (`book/evolutionary-atlas-toc`) is extracted to rows by `tools/extract_toc.py` (input D09: 229 chapters, 27 eras, 554 canonical-problem lines, 420 matched to LeetCode by exact title). The ML Era rough notes are registered as D10. The private copy of the table of contents is retired in favour of these public rows.
- The pipeline: `tools/atlas.py` (seed, pack, find, candidates, needs, link, place, merge, gate, log, verify, next, status, index), a test suite in `tools/test_atlas.py`, `PIPELINE.md`, `templates/card.md`, and 1,000 seeded ideas. Ideas are rows in `data/ideas.csv` and cards are markdown files in `data/ideas/`; this replaces the planned `ideas/<id>.yaml` files so that a card can be read and checked as one short document. A card's pack hash is the hash of its inputs, so a reformatted pack never makes cards stale.
- Two cards written as the pilot: I-A0008 (fixed-size sliding window) and I-A0009 (variable-size sliding window), both still drafts until a fresh session verifies them. One duplicate merged (I-A0165 into I-A0012).
- The Atlas page: `tools/build_atlas_view.py` writes `views/atlas.html`, a single file that shows progress, the ideas and their parents, cards, placed problems, levels and the registry. `stage.py` rebuilds it in every staged tree.
- `duet/` rewritten around the pipeline: probe, resolve, skeleton (two blind passes), placements, card pilot, card loop, verify.
- Atlas 2.0 moved into its own folder, `atlas-2.0/`, so the original book and code at the top level stay untouched. `tools/check_job.py` understands the folder (it rejects a branch that changes anything outside it) and still works when the Atlas is the repository root.
- The Duet kit: one fixed prompt (`duet/PROMPT.md`) with only the job key changing, one card per job (`duet/jobs/`), shared rules and report templates (`duet/templates/`), and `tools/job.py`, which serves the work, counts what was done from the files, prints the same NOW / DONE / LEFT / NEXT block every round, and ends with the checks, a report, a commit, a push of only the job's own branch, and a page to open. The seven per-job prompt files are gone.
- `atlas.py queue()` is now the single definition of what waits for each stage, used by `next` and by `job.py`. Fix: a card that had failed its check was offered to a checker again before it was rewritten; it now waits in `fix`.
- Target for 2.0.0: the algorithm spine with every algorithm problem placed, and the learner's skill-tree tracker.
