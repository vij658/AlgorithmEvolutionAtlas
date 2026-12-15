# What Duet is doing

Written by the tools at the end of every Duet session, facts only. The lead's own notes are in `duet/LEAD-NOTES.md`.
If the lead is away, Duet carries on from its own newest branch (a chain) and never pushes `atlas-2-0` or `main`; the lead folds the chain when it is back.

Updated: 2026-12-15 18:05 UTC by `duet-job-7-20261215-1756`.

<!-- road -->
## The road

- 187 of 407 stops have a chapter; 220 to go. This session: +6 chapters.
- Next stop: `bipartite-check`. Start again with `python3 -I tools/road.py start`; it continues from the newest branch below if the lead has not folded it.

### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)

- `duet-job-7-20261215-1436`
- `duet-job-7-20261215-1505`
- `duet-job-7-20261215-1518`
- `duet-job-7-20261215-1529`
- `duet-job-7-20261215-1540`
- `duet-job-7-20261215-1548`
- `duet-job-7-20261215-1558`
- `duet-job-7-20261215-1610`
- `duet-job-7-20261215-1623`
- `duet-job-7-20261215-1636`
- `duet-job-7-20261215-1648`
- `duet-job-7-20261215-1700`
- `duet-job-7-20261215-1715`
- `duet-job-7-20261215-1729`
- `duet-job-7-20261215-1745`
- `duet-job-7-20261215-1756`

### For the lead when it is back

1. `python3 -I tools/check_job.py 7 origin/atlas-2-0 origin/duet-job-7-20261215-1756 --fetch`, then fold with `git merge --no-ff`.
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
