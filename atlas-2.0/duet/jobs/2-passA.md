---
key: 2-passA
name: skeleton A
title: Parents of each idea, pass A
unit: round
size: 9
work: skeleton
proposal: passA
batch: 20
stage: skeleton
tests: no
unsure: 10
step: write /tmp/rows.csv, apply it with needs --batch --propose passA, then run job.py now
next: tell Claude "job 2-passA done". Pass B must be a different task. After both, run job 2-merge.
---
## Task
You are pass A. For each idea, say which other ideas a person must understand first (its parents), and for two or more parents the one new thing that joins them (the glue). Another session, pass B, does the same separately. Never open anything under `data/proposals/` except through the commands here, so the two passes stay independent: a proposal is applied only where both agree. At most {n} rounds, one subcategory of about 20 ideas each.

## Each round
1. Read the batch printed after the block. Round 1 starts with an INDEX of every idea: choose parents from it, from any category. Each batch line has an idea, what is linked to it, and sometimes a `toc-hint`: the book's story puts those ideas earlier. The book calls its arrows a map, not a prerequisite chain, so a hint is a place to look, not an answer.
2. Decide the parents: the ideas someone must already understand before this one makes sense. Zero parents is a normal answer for a basic idea. Use the fewest that are truly needed, at most three. A shared category is not a reason. With two or more parents, write the glue in at most 20 words.
3. Write `/tmp/rows.csv` with `idea_id,needs,glue` (parents joined with `|`; leave `needs` empty for none).
4. Apply it: `python3 -I tools/atlas.py needs --batch /tmp/rows.csv --propose {proposal}`. If it refuses (a cycle, an unknown id), fix the rows.
5. Run `python3 -I tools/job.py now`.

## When it says STOP
Write `/tmp/unsure.txt` (up to 10 lines, `idea | parents chosen | why unsure`), then run {finish}.
