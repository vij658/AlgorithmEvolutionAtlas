<!-- V2 · 2026-12-21 18:29 CST -->
# Lead notes

Written by the lead (Claude in chat) for the lead's next session and for the owner. Duet does not edit this file.

## How the lead folds a Duet branch

1. `git fetch origin`, read the report in `duet/reports/` on the branch (Doubts first).
2. `git merge --no-ff origin/duet-aws-KEY-...` onto `atlas-2-0`. `.gitattributes` merges the append-only data files without conflict.
3. `python3 -I tools/awsatlas.py check` must print `CHECK PASSED`; a duplicate id after a merge shows up there.
4. Act on the Doubts: attach `link` lines from S1 to axioms, flip an axiom from `draft` to `ok` only when its Facts are `ok` (or its referee passes) and its statement is right, review each new block from W1 (`status` `draft` until reviewed), and answer each question.
5. Update the board in `AGENTS.md` (status column) and push `atlas-2-0`.

## Order

All five jobs can start at once: S1, S2, S3 and R1 touch different files, and W1 reads axioms only by id, so it need not wait for them. If Duet's credit is short, run W1 first (the walk is the heart), then S3, R1, S1, S2. W2 (designs), W3 (drills and outages) and the first `text/` pages are written after W1 has been folded and reviewed.

## Decisions so far

- The inputs folder `aws/` is public-safe only; the owner's private AWS material is in `aws/keep-local/`, which is never committed (the repository is public).
- Every fact has a source row that was read, or is `unverified`. Numbers that expire have a recheck date and the check fails when it passes.
- Premium LeetCode rows are placed from the title alone and stay marked `seed-title`.

## Open questions for the owner

- Push the private material to a private repository, or keep it local?
- Which cloud study track comes first when time is short: the associate exam tasks, or the designs?
