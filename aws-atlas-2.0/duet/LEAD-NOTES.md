<!-- V5 · 2026-12-22 09:15 CST -->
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

- The inputs folder `aws/` holds the owner's own plans and course material in `aws/keep-local/`. They were kept out of git until the owner decided, on 2026-12-22 at 09:04, to put them into the public repository (commit 0573f95, 93 files, branch `atlas-2-0`). Atlas pages are still written in our own words and never copy from that folder.
- Every fact has a source row that was read, or is `unverified`. Numbers that expire have a recheck date and the check fails when it passes.
- Premium LeetCode rows are placed from the title alone and stay marked `seed-title`.

## Open questions for the owner

- (Answered on 2026-12-22 at 09:04: the private material goes into the public repository.)
- Which cloud study track comes first when time is short: the associate exam tasks, or the designs?

## The 15-minute check (the lead's routine)

1. `git fetch origin`, then list `origin/duet-aws-*` branches by commit date.
2. For each branch with news since the last check: read the newest report in `duet/reports/` on it (Doubts first), look at `git diff --stat origin/atlas-2-0...origin/BRANCH`, and run `python3 -I tools/awsatlas.py check` on it in a throwaway worktree.
3. Spot-check a few rows against the card's rules: own words, a source for every Fact, no forced placements, no copied prompts.
4. Fold a branch only when its check passes and its Doubts need no decision: `git merge --no-ff origin/BRANCH`, `check`, push `atlas-2-0`. Answer Doubts as a message at the top of the section "Messages from the lead" in `AGENTS.md`, and update the board.
5. Tell the owner in one or two lines what changed; nothing more when nothing did.
6. Schedule the next check 15 minutes later until all five jobs are folded or the owner says stop. A job with no push for 45 minutes after its prompt is reported to the owner.

## The lanes added on Mon 21 Dec evening (what to check at a fold)

Fifteen jobs are on the board. They own separate rows, files or ids, so branches can be folded in any order; the check after each fold is the referee.

- **Reading lanes.** S1 (steps 1 to 3, rows `bl-02` to `bl-09`, Fact ids F014 to F099), S4 (`bl-11` to `bl-19`, F100 to F199), S5 (`bl-21` to `bl-29`, F200 to F299), S6 (the fifteen paper rows, F300 to F399). Rows `bl-01`, `bl-10`, `bl-20` and `bl-30` are left on purpose: two branches that edit neighbouring lines of `sources.csv` come out as duplicate rows (tested; `check` says "duplicate id"). If a fold shows that, keep the row with the later `as_of` and delete the other. `sources.csv` has `merge=union` so the stamp lines of two branches never conflict (both stay, the loader skips them). Each lane lists `link | F1xx -> axiom or block | what` in its report: the lead attaches Fact ids to axioms.
- **Walk lanes.** W1 may add up to eight blocks; W2 (designs), W3 (drills) and W4 (outages, starts after S2 is folded and marked `done`) only place. `apply` rewrites `blocks.csv` with a new stamp even for a place-only round, and `placements.csv` in sorted order; both are union-merged, so two lanes that insert at the same spot keep both sets of lines. Lines `gap | idea | ids` in a report call for a block: create it with `apply` NEW after the fold, then place the problems on it.
- **Page lanes.** T1 (layers 2 and 3), T2 (4 and 5), T3 (6 to 8) write `text/<layer>-<block-id>.md` from `templates/block.md` and the model page `text/1-B-sizing.md`. `check` now enforces the page rules (file name, headings, labels, Story label and a read source, Fact ids that are `ok` and fresh, referee line, drill id or `proposed:`, 120 to 700 words, no URL); a page that quotes no Fact says `none yet`. `want | claim | B-id` lines go to the reading lanes.
- **Q1.** Adds 25 to 40 rows to `problems-leetcode.csv`; the check compares title, slug, difficulty and premium with the master list.
- **Choosing a job.** A session that finishes picks the next key by the rule in AGENTS.md (skip a key whose branch is under 90 minutes old, skip `needs` not `done`). After a fold, set the board status to `done` for a finished job and re-open it only with a new card version.
