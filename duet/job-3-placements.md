# Job 3: placements (every algorithm problem under an idea)

Goal: put each of the algorithm problems in the LeetCode table (3,521 are still open) under the idea it best shows, and say what that problem adds: `anchor` (the plain case), `constraint` (the same idea with a rule added), `structure` (the same idea on a different structure), `combo` (this idea joined with another).

Run this after Job 2. About 25 problems fit in a round; 40 rounds is a day's work and covers about 1,000 problems.

Before you paste: read Settings > Usage; afterwards read it again and tell me both numbers (they go in `duet/cost-log.csv` when the branch is folded in).

Paste everything below the line into a new Duet task.

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Read `CLAUDE.md`. Create the branch `duet-job-3`.

1. Run `python3 -I tools/atlas.py candidates D01 --size 25`. Each line is a problem (with its tags) and the ideas that look most like it, ranked from the tags, the book chapter it appears in, and its title.
2. For each problem, choose the one idea that it best shows. Write rows `problem_id,idea_id,delta,also_needs,confidence,by` into `/tmp/rows.csv`. `also_needs` is the other idea ids (joined with `|`) a combo joins in. `by` is `duet-job-3`. Confidence: `high` if you know the problem and it plainly fits, `medium` if you are reasoning from the title and tags, `low` if you are guessing. Use only the title and tags and what you already know about the problem. Never copy a problem statement, and for a premium problem (marked `*`) use its title only.
3. Run `python3 -I tools/atlas.py place --batch /tmp/rows.csv`. Problems that fit no idea go to `python3 -I tools/atlas.py place --none ID ID ...`.
4. Repeat until you have done 40 rounds or `candidates D01` reports none open.

If you notice one of your own placements is wrong, take it back with `python3 -I tools/atlas.py place --drop PROBLEM IDEA --note "why"` and place it again.

Finish: `python3 -I tools/atlas.py gate --all`, then write `duet/reports/job-3.md` with the problems placed per delta and per confidence, the number set aside, and the twenty placements you were least sure of. Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-3` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.
