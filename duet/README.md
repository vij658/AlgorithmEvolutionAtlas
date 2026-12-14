# Duet plan

Duet does the volume work of the pipeline in `PIPELINE.md`. Each job below is a prompt you paste into a new Duet task. A job is small on purpose: it ends by running the checks and writing a report, so you can see what happened without reading anything long.

**The credit terms this plan is built on** (Anthropic's help page for the Duet credit, checked 2026-12-13): $500 a week; each week follows your own reset (Tuesday 1:00 PM on your account); unused credit expires at every reset and does not roll over; the final week's credit expires January 8, 2027, 11:59 PM PT. It covers most Duet work, but not Claude Cowork sessions, Claude Code sessions that Duet starts, or fast mode. When it runs out, Duet uses plan limits, and usage credits are charged only if you turned them on (leave them off). The page also says the account may have a limit of about $75 per 24 hours, shown in Settings > Usage.

## What the credit is for

The content to read and write is small: roughly two to three million tokens for the whole first pass of 1,000 ideas, because code does the lookups and a session only judges. So volume is not what the credit is for. It buys **redundancy where a mistake would spread**:

- The parent graph is built twice by two sessions that never see each other. Only the ideas where they agree are applied; the rest are decided once, by a third session that sees both. The agreement rate is a number you can read.
- The first 100 cards are each checked by a second, fresh session. After that, one in three, then one in five.
- Anything code can do (seeding, candidate ranking, checks, views) is done by code, free.

## Do this before you spend anything

1. **Job 0** proves Duet can open the repository, run the commands and write a file. It is the smallest job there is, and its cost is your first reading in the log.
2. Open Settings > Usage before and after every job and tell me the two numbers; I add them to `duet/cost-log.csv`. That is how the plan learns what a card really costs. I cannot see it from here, and a guess is worse than a measurement.
3. If Job 0 says Duet cannot run the commands, or the usage meter that moved is the plan limit and not the credit, use the same prompts in Claude Code on the repository. The whole first pass is small enough to run on ordinary usage over a few weeks; the credit would only make it faster.

## Standing rules (every job prompt repeats the short version)

1. Read `CLAUDE.md` first. Use `python3 -I tools/atlas.py` for everything; never open a data file whole.
2. Work on a new branch named `duet-job-N`. Never push to `main`.
3. Own words. No problem statements. No text copied from other sites.
4. If the same check fails twice, stop and say so. Do not spend the rest of the day on more of the same.
5. Finish with `python3 -I tools/atlas.py gate --all`, `python3 -I tools/test_atlas.py`, and a report in `duet/reports/job-N.md` that has the counts, the gate result, and the ten judgments the session was least sure of.

## How a job's work reaches `atlas-2-0`

A Duet task never merges anything. It pushes its own branch (`duet-job-N`) and stops. Folding the branch in is a separate, checked step:

1. You tell me "job N done" in the chat, with the two Usage numbers.
2. I run `python3 -I tools/check_job.py KEY origin/atlas-2-0 origin/duet-job-N --fetch`. KEY is the job: `0`, `1`, `2-passA`, `2-passB`, `2-merge`, `3`, `4`, `5` or `6`. It refuses the branch if it changed any path that job may not write (the tools, the instruction files, the job prompts, another job's files, any deletion), and it unpacks the branch into a clean folder to run the gate and the tests there.
3. If it passes, I merge with `git merge --no-ff origin/duet-job-N`, run the gate on the result, rebuild the Atlas page with `python3 -I tools/build_atlas_view.py`, add your numbers to `duet/cost-log.csv`, and push `atlas-2-0`. If it fails, I tell you the reason in one line and nothing is merged.
4. Branches are folded in one at a time. Rows that two branches both added to the files in `.gitattributes` are both kept, but only when the merge is done with git on the command line: the GitHub merge button does not do this, so do not use it for these branches.
5. Nothing reaches `main` until the release pull request you open on January 5 to 8.

Without me, the same commands work in Claude Code or any terminal that has the repository.

## Schedule

The weekly reset is Tuesday 1:00 PM Central. If the daily limit applies, about $70 a day is the most that can be spent, so the week that ends Tuesday, December 15 at 1:00 PM cannot use the full $500, whatever the plan: only about a day of it is left on Monday morning. The jobs are sized to run inside one day and to be repeated.

| When | Job | What it produces | Your time |
|---|---|---|---|
| Today, first | **0** Probe (`job-0-probe.md`) | proof that Duet can run the commands; first cost reading | 5 min |
| Today, then | **1** Resolve (`job-1-resolve.md`) | links from the 249 tags and the 322 table-of-contents chapters and variants to ideas | none |
| Before Tue 1:00 PM, then Tue to Wed | **2** Skeleton (`job-2-skeleton.md`), pass A and pass B, categories 1 to 4 first, then the rest | the parent graph, with an agreement rate | 20 min: read the foundation list and the disputes |
| Wed to Fri | **3** Placements (`job-3-placements.md`) | every algorithm problem under an idea, with a delta | 10 min |
| Sat to Mon | **4** Card pilot (`job-4-card-pilot.md`), then **6** Verify (`job-6-verify.md`) on all ten | ten cards, checked; the real cost of a card | 40 min: read five cards. This is also your study time. |
| Dec 22 to Jan 4 | **5** Cards (`job-5-cards.md`), several tasks a day, each followed by **6** | the rest of the cards, level by level | read cards as they unlock |
| Jan 5 to 8 | finish, regenerate the views, open the pull request | a release branch | 30 min |

You can stop after any level. Every finished level is usable on its own, because a card only needs its parents.

## Keeping the cost honest

- After Job 4, divide the dollars in `cost-log.csv` by the cards written. Set the quota in Job 5 so one day stays under about $70. Ask for fewer cards a day if the checks are failing; a bad card costs more than a slow day.
- `python3 -I tools/atlas.py status` prints pack and card sizes in tokens. That is an estimate of volume, not billing.
