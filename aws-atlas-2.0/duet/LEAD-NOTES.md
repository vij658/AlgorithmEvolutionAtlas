<!-- V3 · 2026-12-21 19:00 CST -->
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

## The 15-minute check (the lead's routine)

1. `git fetch origin`, then list `origin/duet-aws-*` branches by commit date.
2. For each branch with news since the last check: read the newest report in `duet/reports/` on it (Doubts first), look at `git diff --stat origin/atlas-2-0...origin/BRANCH`, and run `python3 -I tools/awsatlas.py check` on it in a throwaway worktree.
3. Spot-check a few rows against the card's rules: own words, a source for every Fact, no forced placements, no copied prompts.
4. Fold a branch only when its check passes and its Doubts need no decision: `git merge --no-ff origin/BRANCH`, `check`, push `atlas-2-0`. Answer Doubts as a message at the top of the section "Messages from the lead" in `AGENTS.md`, and update the board.
5. Tell the owner in one or two lines what changed; nothing more when nothing did.
6. Schedule the next check 15 minutes later until all five jobs are folded or the owner says stop. A job with no push for 45 minutes after its prompt is reported to the owner.
