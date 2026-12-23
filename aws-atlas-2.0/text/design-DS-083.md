<!-- V2 · 2026-12-23 09:05 CST -->
# DS-083 · The bill that doubled

## The ask

The monthly cloud bill went from 40,000 to 80,000 dollars in one month with no new features. Find the cause within a week and make sure it cannot quietly come back. This is a design for finding and fencing a cost, not for serving traffic. The figures and prices are invented and each is worked out.

- The extra is 40,000 / 30 = 1,333 dollars a day, on top of a normal 1,333 (B-sizing).
- The bill has about 300 lines (a service and a usage type each); by day that is 300 × 30 = 9,000 rows to compare.
- One service writes 2,000 log lines a second of 500 bytes: 2,000 × 500 × 86,400 = 86.4 GB a day in normal times.
- The fix must not lose data or break a user-facing path, and the cause must be found in seven days.

DR-135 does the log sum: 2,000 × 500 × 86,400 / 1,000,000,000 = 86.4 GB a day.

## Version 1: one machine

For a small team the bill is one page and one person reads it monthly, and that works when the bill is ten lines long. What breaks first is time: the bill arrives once a month, so a mistake made on day 2 runs for 30 days before anyone sees it, and one total of 80,000 says nothing about where the money went.

## Then, one pressure at a time

### Step 1 · Split the bill into lines

**Pressure.** One total doubled, and 9,000 daily rows hide which of 300 lines moved.
**Block.** B-metered-bill: the bill is the sum of price × quantity over every metered thing, so compare each line with last month and sort by the change. Two lines explain the jump: logs ingested, up about 24,600 dollars, and data moved out of the Region, up 13,500; together 38,124 of the 40,000, 95 percent.
**Cost.** Resources with no owner tag land in a pile called unknown; tagging every resource by team is the price of an answer next time.
**Next.** We know which lines grew, not why.

### Step 2 · Ask the signals why

**Pressure.** The log line grew from 86.4 GB a day to 1,728 GB, twenty times, and the move out went from near zero to 5 TB a day.
**Block.** B-three-signals: a metric of bytes written per service shows the day the log curve jumped, and the deployment record of that day shows a debug level left on; flow records for the transfer show a new nightly job copying a table to a bucket in another Region. Metrics say that, logs say why.
**Cost.** The investigation reads logs, which adds a little to the very line being chased; keep the search narrow and short.
**Next.** Two causes, each with a number; now cut them.

### Step 3 · Pull the right levers

**Pressure.** 24,624 dollars a month from extra logs (49,248 GB × 0.5) and 13,500 from transfer (5 TB × 30 days × 0.09 per GB, invented prices).
**Block.** B-cost-levers: saving = share cut × the line it is cut from. Turning debug off returns almost all of 24,624. Keeping the nightly copy inside the Region, or sending only changed rows, cuts nine tenths of the transfer: 0.9 × 13,500 = 12,150. Together that is about 36,800 back.
**Cost.** Lower logging means less detail the next time something breaks; agree a level per service and a short window for debug. The copy job must still meet whoever needed it.
**Next.** The bill is back, but it took a month to see; nothing says it would not happen again.

### Step 4 · Alarm on spend, daily

**Pressure.** A budget of 44,000 for the month (the old 40,000 plus 10 percent, invented) allows 1,467 a day; spending 2,667 a day is a burn rate of 2,667 ÷ 1,467 = 1.82, which empties the month's budget in 30 ÷ 1.82 = 16.5 days.
**Block.** B-alarm: page a person when the burn rate says the budget will be gone before the month ends, and open a ticket when a single line grows faster than its own trend; alarm on the spend the business feels, not on a machine count.
**Cost.** Billing data arrives with a delay of hours, so the alarm sees a mistake a day late at best; a threshold too tight cries wolf every busy Monday.
**Next.** A day's delay is acceptable, but the same switch can be flipped again by hand.

### Step 5 · Make the settings reviewable

**Pressure.** The debug level and the copy job were each set by hand, one click among about 2,000 settings; at one slip in a thousand that is 2,000 × 0.001 = 2 expected slips.
**Block.** B-infra-as-code: log levels, log retention, transfer jobs and their destinations live in files the team reviews; a change that raises a log level or adds a cross-Region copy needs a second reader, and the same file applied twice gives the same result.
**Cost.** A hand fix during an incident must be copied into the files the same day, or the next apply undoes it; reviews slow small changes.
**Next.** Nothing more is needed: the ask has no traffic to scale, copy or split, so no fleet, partition or Region steps.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| see which line moved, by team | B-metered-bill | Cost Explorer, cost allocation tags |
| know why it moved | B-three-signals | CloudWatch metrics and Logs, VPC Flow Logs, CloudTrail |
| cut the two causes | B-cost-levers | CloudWatch Logs retention settings, S3 in the same Region |
| hear about it within a day | B-alarm | AWS Budgets, Cost Anomaly Detection |
| stop it coming back quietly | B-infra-as-code | CloudFormation |

The worst expected failure is the next silent switch: a new team turns on something costly on a Friday. The daily alarm sees it by Saturday or Sunday, a weekend of extra spend instead of a month, and the review of the file shows who changed what.

## Alternatives not taken

- Cut 30 percent across every team: fast to announce, but it hits lines that did not grow and leaves the two causes running. It wins only when no line-level data exists at all.
- Commit to a year of capacity at a discount: lowers compute, which was not the problem here. It wins once the steady floor of compute is known.
- A person reads the bill every week: catches it in seven days instead of thirty, with no alarm to build. It wins for one small account.

## The six lenses, one line each

- Operational excellence: every cost-bearing setting lives in reviewed files; a weekly look at the top ten changes.
- Security: billing data is readable by finance and team leads only; the investigation uses read-only roles.
- Reliability: lowering a log level never removes error logs; the copy job keeps a tested restore path.
- Performance efficiency: logs sized for what is read; transfers send only what changed.
- Cost optimization: tags per team, a daily burn-rate alarm, and the two levers that matched the two causes.
- Sustainability: 1,641.6 GB a day of logs nobody read are no longer written or kept.

## Referee

Q01Units checks that a total counted by the second, by the hour and as size times count comes out the same, which is the log sum of DR-135. No class checks the burn-rate or saving sums; those are proposed: sums from the block pages.
