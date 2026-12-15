# What Duet is running now

Duet keeps this file current: what it has running and which jobs and branches it has claimed. The supervising Claude session notes its own claims in the section at the end (or in `AGENTS.md`), so the two never work on the same job at once. Questions go in `QUESTIONS.md` in this folder.

Updated: 2026-12-15 03:10 UTC
`atlas-2-0` at: 109eb90 (Job 2 round 3 merge folded, view rebuilt). Before it: be9cc5e, Job 2 round 3 passes A and B folded. This file's own update is the commit after 109eb90.

## Split of the work

- **Duet works from the start:** more Job 2 rounds for the ideas that still have no proposals (458 left: parents are decided for 534 of 992 ideas), then `2-merge`, then Jobs 3 and 4 for the new ideas.
- **The supervisor works from the end:** Jobs 6 and 5, including the 22 queued checks and the 6 stale cards (see `QUESTIONS.md`).

## Duet has running

- Job 2 round 3 is done and folded: pass A 835bf18, pass B be9cc5e, 2-merge db30983 (from `duet-job-2-merge-r3`), view 109eb90. 180 ideas (I-A0361 to I-A0540) settled; 30 disputed ones decided by Duet. Parents decided now 534 of 992. Open doubts are Q7 to Q20 in `QUESTIONS.md`.
- Next: Job 2 round 4 (passes A and B, then 2-merge) on the 458 ideas that still have no proposals.

## Ready for the supervisor to fold

- `duet-job-6-20261215-0244` (c6cca60), Job 6 round 7, pushed and not merged. Passed I-A0040, I-A0061, I-A0138, I-A0139, I-A0141, I-A0144, I-A0149. Failed I-A0060, I-A0142, I-A0148 (step counts two to four times too high). It ran on the tools from before the fix; a trial merge into the current `atlas-2-0` goes in cleanly. See Q6 in `QUESTIONS.md` about I-A0141.

## From here on, Duet leaves to the supervisor

- Jobs 5 and 6 (writing and checking cards).

## Supervisor's claims

- Lead, 2026-12-15 03:25 UTC: owns the tools, tests, templates and instruction files, the Road design and chapter format, and jobs 4, 5 and 6 (on hold; see the board in `AGENTS.md`). Folds Duet's branches after `check_job`. Duet owns jobs 1, 2 and 3 until told otherwise.
