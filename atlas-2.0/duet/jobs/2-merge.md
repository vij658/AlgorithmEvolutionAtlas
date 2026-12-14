---
key: 2-merge
name: skeleton merge
title: Settle the parents where pass A and pass B disagree
unit: round
size: 12
work: disputed
batch: 25
stage: skeleton
tests: no
unsure: 20
step: write /tmp/final.csv, apply it with needs --batch, then run job.py now
next: tell Claude "job 2-merge done". Read the list of foundation ideas in the report. Then run job 3.
---
## Task
Passes A and B proposed parents separately. Code has already applied the ideas where both chose the same parents (its output is printed above, with the agreement rate). Decide the rest, one by one. At most {n} rounds.

## Each round
1. Read the disputed ideas printed after the block: what pass A chose and what pass B chose, with the glue each wrote.
2. For each, use A, use B, combine them, or choose other parents (`python3 -I tools/atlas.py find WORDS`). The rules are those of the passes: only what someone must understand first, the fewest, at most three, a glue for two or more.
3. Write `/tmp/final.csv` with `idea_id,needs,glue` and apply it: `python3 -I tools/atlas.py needs --batch /tmp/final.csv`.
4. Run `python3 -I tools/job.py now`.

## When it says STOP
Write `/tmp/unsure.txt` (up to 20 lines, `idea | what you chose | how you decided`, the hardest ones), then run {finish}. The report lists the ideas that now have no parents; the user reads that list.
