# What Duet is doing

Written by the tools at the end of every Duet session, facts only. The lead's own notes are in `duet/LEAD-NOTES.md`.
If the lead is away, Duet carries on from its own newest branch (a chain) and never pushes `atlas-2-0` or `main`; the lead folds the chain when it is back.

Updated: 2026-12-15 07:36 UTC by `duet-job-8-20261215-0732`.

<!-- walk -->
## The walk

- 1723 algorithm problems walked, 2012 to go; 1101 ideas in the registry. This session: +480 problems, +0 new blocks.
- The walk goes on: start again; the tool continues from the newest branch below if the lead has not folded it.

### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)

- `duet-job-8-20261215-0713`
- `duet-job-8-20261215-0719`
- `duet-job-8-20261215-0724`
- `duet-job-8-20261215-0728`
- `duet-job-8-20261215-0732`

### For the lead when it is back

1. Review the newest branch: `python3 -I tools/check_job.py 8 origin/atlas-2-0 origin/duet-job-8-20261215-0732 --fetch` and `python3 -I tools/walk.py review --head origin/duet-job-8-20261215-0732`.
2. Fold it in (`git merge --no-ff`), run `walk.py check` and `atlas.py gate --all`, rebuild the tree page, push `atlas-2-0` by name.
3. The doubts are in the "Least sure of" tables of `duet/reports/job-8-*.md`. Answer them with `REVISE` or `--redo` rounds.
<!-- /walk -->
