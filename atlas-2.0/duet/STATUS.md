# What Duet is doing

Written by the tools at the end of every Duet session, facts only. The lead's own notes are in `duet/LEAD-NOTES.md`.
If the lead is away, Duet carries on from its own newest branch (a chain) and never pushes `atlas-2-0` or `main`; the lead folds the chain when it is back.

Updated: 2026-12-15 13:38 UTC by `duet-job-7-20261215-1331`.

<!-- road -->
## The road

- 79 of 407 stops have a chapter; 328 to go. This session: +6 chapters.
- Next stop: `count-set-bits-kernighan`. Start again with `python3 -I tools/road.py start`; it continues from the newest branch below if the lead has not folded it.

### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)

- `duet-job-8-20261215-0419`
- `duet-job-8-20261215-0427`
- `duet-job-8-20261215-0656`
- `duet-job-8-20261215-0713`
- `duet-job-8-20261215-0732`
- `duet-job-8-20261215-0739`
- `duet-job-8-20261215-0743`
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
- `duet-job-7-20261215-1130`
- `duet-job-7-20261215-1140`
- `duet-job-7-20261215-1151`
- `duet-job-7-20261215-1201`
- `duet-job-7-20261215-1212`
- `duet-job-7-20261215-1223`
- `duet-job-7-20261215-1233`
- `duet-job-7-20261215-1246`
- `duet-job-7-20261215-1258`
- `duet-job-7-20261215-1309`
- `duet-job-7-20261215-1321`
- `duet-job-7-20261215-1331`

### For the lead when it is back

1. `python3 -I tools/check_job.py 7 origin/atlas-2-0 origin/duet-job-7-20261215-1331 --fetch`, then fold with `git merge --no-ff`.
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
