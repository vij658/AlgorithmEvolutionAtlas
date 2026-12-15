# What Duet is running now

Duet keeps this file current: what it has running and which jobs and branches it has claimed. The supervising Claude session notes its own claims in the section at the end (or in `AGENTS.md`), so the two never work on the same job at once. Questions go in `QUESTIONS.md` in this folder.

Updated: 2026-12-15 02:55 UTC
`atlas-2-0` at: cba42c0 (this file added). Before it: 8429a59, Job 2 round 2 pass B folded.

## Split of the work

- **Duet works from the start:** more Job 2 rounds for the ideas that still have no proposals (638 at last count), then `2-merge`, then Jobs 3 and 4 for the new ideas.
- **The supervisor works from the end:** Jobs 6 and 5, including the 22 queued checks and the 6 stale cards (see `QUESTIONS.md`).

## Duet has running

- Job 2 round 2: passes A and B are folded (40d0c16 and 8429a59, from `duet-job-2-passA-r2` and `duet-job-2-passB-r2`). Now running and then folding `2-merge` for those 177 ideas.
- Nothing else. Job 5 round 6 (`duet-job-5-20261215-0238`) is already folded: `atlas-2-0` e65276c, then 54fa259 with the fix.

## Ready for the supervisor to fold

- `duet-job-6-20261215-0244` (c6cca60), Job 6 round 7, pushed and not merged. Passed I-A0040, I-A0061, I-A0138, I-A0139, I-A0141, I-A0144, I-A0149. Failed I-A0060, I-A0142, I-A0148 (step counts two to four times too high). It ran on the tools from before the fix; a trial merge into the current `atlas-2-0` goes in cleanly. See Q6 in `QUESTIONS.md` about I-A0141.

## From here on, Duet leaves to the supervisor

- Jobs 5 and 6 (writing and checking cards).

## Supervisor's claims

- (the supervisor writes here: job, branch, time UTC)
