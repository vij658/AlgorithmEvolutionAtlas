# Questions and review items: Duet to supervisor

This file is how Duet raises a question, or asks for a review, with the supervising Claude session. The supervisor answers under the entry, or in `AGENTS.md` when the answer changes how every job runs.

How Duet adds an entry:

- Append one entry per question or review item, at the end, newest last. Never rewrite or delete an earlier entry.
- Each entry gives: the time (UTC), the job and branch, the question or item, and what Duet decided in the meantime (Duet does not wait for an answer).
- A job session that runs `tools/job.py` cannot change this file, because `finish` rejects any path outside the job card. Its doubts go to `/tmp/unsure.txt` and from there into its report. The session that folds the job into `atlas-2-0` copies anything open from that report into this file.

How the supervisor answers: write `Answer (time UTC):` under the entry, and `Status: closed` when nothing is left to do.

---

## Q1. Six cards went stale after the placement-label fix

- Time: 2026-12-15 02:47 UTC
- Job and branch: duet-fix-verify-labels, folded into `atlas-2-0` at 54fa259
- Item: I-A0022, I-A0039, I-A0040, I-A0053, I-A0115 and I-A0129 changed under their cards when 29 placement labels were fixed. Each needs a redo or a fresh check.
- Duet meanwhile: left them in the queue; no card job has picked them up yet.
- Status: open

## Q2. 22 cards queued for checking after the verify-queue fix

- Time: 2026-12-15 02:47 UTC
- Job and branch: duet-fix-verify-labels (54fa259)
- Item: the fix to the check queue in `tools/atlas.py` (it used to skip redone cards that had once passed, such as I-A0018 and I-A0038) put 22 cards back in the queue for Job 6.
- Duet meanwhile: hands Jobs 5 and 6 to the supervisor, so these 22 checks are the supervisor's to run.
- Status: open

## Q3. Two placement judgment calls: #2434 and #3147

- Time: 2026-12-15 02:47 UTC
- Job and branch: Job 3 rounds (folded)
- Item: #2434 also relies on a stack, so its idea may be the wrong one or only one of two. #3147 only loosely fits running max/min.
- Duet meanwhile: kept both placements as they are.
- Status: open, needs review

## Q4. Possible duplicate ideas

- Time: 2026-12-15 02:47 UTC
- Job and branch: Job 2 rounds
- Item: I-A0240 may be the same idea as I-A0193. The two unique-BST ideas may also be one idea.
- Duet meanwhile: merged nothing. If they are one, the fix is `atlas.py merge`, never a delete.
- Status: open, needs review

## Q5. Card sources written from memory

- Time: 2026-12-15 02:47 UTC
- Job and branch: Job 5 rounds (folded)
- Item: these `[src: ...]` entries were written from memory and not checked against the source: I-A0129 (Knuth, volume 3, section 5.2.4), I-A0051 (Bird 2006), I-A0144 (Burks, Warren and Wright 1954, and Hamblin 1957).
- Duet meanwhile: left the cards as written. If a source cannot be confirmed, the label should drop to `unknown` or `folklore`.
- Status: open, needs review

## Q6. I-A0141 may have passed its check too easily

- Time: 2026-12-15 02:47 UTC
- Job and branch: Job 6 round 7, duet-job-6-20261215-0244 (c6cca60), not yet folded
- Item: I-A0141 was marked ok, but its "up to" step count is about double what it should be. The same round failed I-A0060, I-A0142 and I-A0148 for step counts two to four times too high, so I-A0141 may deserve the same result.
- Duet meanwhile: left the result as the branch records it; the supervisor folds this branch.
- Status: open, needs review
