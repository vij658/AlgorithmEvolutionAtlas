# What Duet is doing

Written by the tools at the end of every Duet session, facts only. The lead's own notes are in `duet/LEAD-NOTES.md`.
If the lead is away, Duet carries on from its own newest branch (a chain) and never pushes `atlas-2-0` or `main`; the lead folds the chain when it is back.

Updated: 2026-12-16 05:57 UTC by `duet-job-7-20261216-0553`.

<!-- road -->
## The road

- 403 of 407 stops have a chapter; 4 to go. This session: +6 chapters.
- Next stop: `smallest-enclosing-circle`. Start again with `python3 -I tools/road.py start`; it continues from the newest branch below if the lead has not folded it.

### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)

- `duet-job-7-20261215-1859`
- `duet-job-7-20261215-1915`
- `duet-job-7-20261215-2104`
- `duet-job-7-20261215-2122`
- `duet-job-7-20261215-2142`
- `duet-job-7-20261215-2208`
- `duet-job-7-20261215-2230`
- `duet-job-7-20261215-2248`
- `duet-job-7-20261215-2313`
- `duet-job-7-20261215-2333`
- `duet-job-7-20261215-2354`
- `duet-job-7-20261216-0013`
- `duet-job-7-20261216-0029`
- `duet-job-7-20261216-0042`
- `duet-job-7-20261216-0056`
- `duet-job-7-20261216-0109`
- `duet-job-7-20261216-0125`
- `duet-job-7-20261216-0138`
- `duet-job-7-20261216-0151`
- `duet-job-7-20261216-0204`
- `duet-job-7-20261216-0223`
- `duet-job-7-20261216-0236`
- `duet-job-7-20261216-0250`
- `duet-job-7-20261216-0309`
- `duet-job-7-20261216-0324`
- `duet-job-7-20261216-0339`
- `duet-job-7-20261216-0354`
- `duet-job-7-20261216-0410`
- `duet-job-7-20261216-0425`
- `duet-job-7-20261216-0439`
- `duet-job-7-20261216-0455`
- `duet-job-7-20261216-0515`
- `duet-job-7-20261216-0534`
- `duet-job-7-20261216-0553`

### For the lead when it is back

1. `python3 -I tools/check_job.py 7 origin/atlas-2-0 origin/duet-job-7-20261216-0553 --fetch`, then fold with `git merge --no-ff`.
2. Compile every new chapter: `python3 -I tools/road.py check`. List failures in `data/road-fixes.csv` (slug, errors); Duet fixes them first.
3. The doubts are in the "Least sure of" tables of `duet/reports/job-7-*.md`.
<!-- /road -->

<!-- walk -->
## The walk

- 3735 algorithm problems walked, 0 to go; 1103 ideas in the registry. This session: +1532 problems, +2 new blocks.
- The walk is COMPLETE: the next job is the road (see the board).

### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)

- `duet-job-8-20261215-0806`
- `duet-job-8-20261215-0811`
- `duet-job-8-20261215-0816`
- `duet-job-8-20261215-0821`
- `duet-job-8-20261215-0825`
- `duet-job-8-20261215-0834`
- `duet-job-8-20261215-0840`
- `duet-job-8-20261215-0846`
- `duet-job-8-20261215-0851`
- `duet-job-8-20261215-0855`
- `duet-job-8-20261215-0859`
- `duet-job-8-20261215-0904`
- `duet-job-8-20261215-0909`
- `duet-job-8-20261215-1115`
- `duet-job-8-20261215-1120`
- `duet-job-8-20261215-1125`

### For the lead when it is back

1. Review the newest branch: `python3 -I tools/check_job.py 8 origin/atlas-2-0 origin/duet-job-8-20261215-1125 --fetch` and `python3 -I tools/walk.py review --head origin/duet-job-8-20261215-1125`.
2. Fold it in (`git merge --no-ff`), run `walk.py check` and `atlas.py gate --all`, rebuild the tree page, push `atlas-2-0` by name.
3. The doubts are in the "Least sure of" tables of `duet/reports/job-8-*.md`. Answer them with `REVISE` or `--redo` rounds.
<!-- /walk -->
