# Job 2: skeleton (which ideas need which)

Goal: for every idea, decide which other ideas a person must understand first, and for two or more parents, the one new thing that joins them (A + B = C). Two sessions do this separately and never see each other's work; only where they agree is it applied.

Run it as three kinds of task: pass A, pass B, then merge and reconcile. Pass A and pass B can run on the same day in different tasks. Start with categories 1 to 4 (the first 9 subcategories, 180 ideas); the prompt says how to continue.

Before you paste: read Settings > Usage; afterwards read it again and tell me both numbers (they go in `duet/cost-log.csv` when the branch is folded in).

## Pass A, and pass B (paste this; change PASS to `passA` or `passB`)

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Read `CLAUDE.md`. Create the branch `duet-job-2-PASS`. You are PASS. Never open anything under `data/proposals/` except through the commands below; another session is doing the same job separately and you must not see its answers.

1. Run `python3 -I tools/atlas.py index` once. This is every idea in the Atlas, grouped by subcategory. Parents are chosen from this list, and they may be in another category.
2. Run `python3 -I tools/atlas.py next skeleton -n 20 --proposal PASS`. It lists the next ideas, what is linked to each, and sometimes a `toc-hint`. A hint says which ideas the book's story puts earlier. The book calls its arrows a map and not a prerequisite chain, so treat a hint as a place to look, not an answer.
3. For each idea decide its parents: the ideas someone must already understand before this one makes sense. Zero parents is a normal answer for a basic idea. Prefer the fewest parents that are truly needed, at most three. A shared category is not a reason. If there are two or more parents, write the glue: the one new thing that joins them, in at most 20 words. Write rows `idea_id,needs,glue` into `/tmp/rows.csv` (parents joined with `|`).
4. Run `python3 -I tools/atlas.py needs --batch /tmp/rows.csv --propose PASS`. If it refuses (a cycle, an unknown id), fix the rows.
5. Repeat from step 2. Stop after 9 batches for categories 1 to 4 (or the number the user gives you).

Finish: `python3 -I tools/atlas.py gate --all`. Write `duet/reports/job-2-PASS.md` with the number of ideas covered, how many you gave no parents, and the ten judgments you were least sure of. Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-2-PASS` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.

## Merge and reconcile (a third task, after both passes are on the branch `atlas-2-0`)

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`, with both proposals present. Read `CLAUDE.md`. Create the branch `duet-job-2-merge`.

1. Run `python3 -I tools/atlas.py needs --merge passA passB`. It applies only the ideas where both passes chose the same parents and writes the others to `data/proposals/needs-disputed.csv`. Print its output.
2. Open `data/proposals/needs-disputed.csv` (it is small). For each disputed idea, read both versions and decide: use one, combine them, or choose differently. Write your final rows to `/tmp/final.csv` (`idea_id,needs,glue`) and run `python3 -I tools/atlas.py needs --batch /tmp/final.csv`.
3. Run `python3 -I tools/atlas.py status` and print it.

Finish: `python3 -I tools/atlas.py gate --all`; write `duet/reports/job-2-merge.md` with the agreement rate, the number disputed, how you decided them (one line each for the twenty hardest), and the list of ideas that now have no parents (the foundations), because the user will read that list. Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-2-merge` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.
