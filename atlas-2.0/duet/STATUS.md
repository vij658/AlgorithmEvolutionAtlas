# What Duet is doing

Written by the tools at the end of every Duet session, facts only. The lead's own notes are in `duet/LEAD-NOTES.md`.
If the lead is away, Duet carries on from its own newest branch (a chain) and never pushes `atlas-2-0` or `main`; the lead folds the chain when it is back.

Updated: 2026-12-15 11:23 UTC by `duet-job-8-20261215-1120`.

<!-- walk -->
## The walk

- 3643 algorithm problems walked, 92 to go; 1102 ideas in the registry. This session: +1440 problems, +1 new blocks.
- The walk goes on: start again; the tool continues from the newest branch below if the lead has not folded it.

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

### For the lead when it is back

1. Review the newest branch: `python3 -I tools/check_job.py 8 origin/atlas-2-0 origin/duet-job-8-20261215-1120 --fetch` and `python3 -I tools/walk.py review --head origin/duet-job-8-20261215-1120`.
2. Fold it in (`git merge --no-ff`), run `walk.py check` and `atlas.py gate --all`, rebuild the tree page, push `atlas-2-0` by name.
3. The doubts are in the "Least sure of" tables of `duet/reports/job-8-*.md`. Answer them with `REVISE` or `--redo` rounds.
<!-- /walk -->
