# Job 1: resolve (links from the other inputs to ideas)

Goal: for each of the 249 technique tags and the 322 table-of-contents chapters and variants, say which ideas it names, or that it names none. This is what makes the packs rich: until it is done, most packs say "none linked yet".

Before you paste: read Settings > Usage; afterwards read it again and tell me both numbers (they go in `duet/cost-log.csv` when the branch is folded in).

Paste everything below the line into a new Duet task.

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Read `CLAUDE.md`. Create the branch `duet-job-1`.

Work in rounds. Do the tags first, then the chapters and variants.

1. Run `python3 -I tools/atlas.py candidates D02 --size 15` (later: `candidates D09 --size 15`). Each line is one item and the ideas that look most like it, ranked by code.
2. For each item decide which ideas it really belongs to. Write rows into a file `/tmp/rows.csv` with the columns `idea_id,dim,item_id,role,match,confidence,by`:
   - `role` is `names` (the item is about this idea), `uses` (the idea relies on the item's technique), or `part-of` (the idea is one piece of a chapter).
   - `match` is `judged`. `confidence` is `high` if the names agree, `medium` if you reasoned it out, `low` if you are guessing. Prefer setting an item aside over a low guess.
   - `by` is `duet-job-1`.
   - Link at most three ideas to an item unless it plainly covers a whole family.
   - If the right idea is not in the list, use `python3 -I tools/atlas.py find WORDS` to look for it.
3. Run `python3 -I tools/atlas.py link --batch /tmp/rows.csv`. For items that name no idea, run `python3 -I tools/atlas.py link --none D02 "tag:Name"` (or `D09 37.4.1`), several items in one command.
4. If two ideas are the same concept listed twice, do not link both. Run `python3 -I tools/atlas.py merge DUPLICATE KEEP --note "why"`, keeping the one whose category fits the name. Merge only when you are sure; list every merge in the report.
5. Repeat until `candidates` reports 0 open for both D02 and D09, or you have done 40 rounds.

Rules: a table-of-contents arrow is a map of how ideas evolved, not a prerequisite, so do not read it as one here. Part 0 chapters (0.1 to 0.20) are basic programming ideas and most will have no idea of ours: set them aside. Own words. Never copy text from any site.

Finish: `python3 -I tools/atlas.py gate --all`, `python3 -I tools/test_atlas.py`, then write `duet/reports/job-1.md` with: links added per dimension, items set aside, merges made, and the ten judgments you were least sure of (item, idea, why). Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-1` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.
