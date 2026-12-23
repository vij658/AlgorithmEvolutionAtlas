<!-- V2 · 2026-12-23 09:05 CST -->
# DS-077 · Database disk full at night

## The ask

A database server's disk filled with logs at 3 a.m. and all writes stopped. Logs grow 40 GB a day. Design alarms, limits and cleanup so writes never stop this way again. The figures are invented and each is worked out.

- A 500 GB disk holding 220 GB of data leaves 280 GB; at 40 GB a day of logs, 280 / 40 = 7 days to full (B-sizing).
- The nightly cleanup stopped working a week earlier and nobody knew.
- Logs grow 5 percent a month with traffic: in a year 40 × 1.05^12 = 71.8 GB a day.
- Writes must never stop because of logs; losing some log lines is acceptable, losing data is not.

proposed: days to full = (500 − 220) / 40 = 7; log growth in a year = 40 × 1.05^12 = 71.8 GB a day.

## Version 1: one machine

One server, one disk, the database and its logs side by side, and a cleanup script run by a timer. The design worked for a year. What broke was not the disk size but the silence: the script failed, nothing said so, and the only signal was the disk reaching full, which stopped the database too.

## Then, one pressure at a time

### Step 1 · Logs on their own disk

**Pressure.** A full disk shared by logs and data stops the database, so the cheapest data, logs, takes down the most valuable.
**Block.** B-block-storage: put logs on a separate volume, so a full log volume stops logging, not writes.
**Cost.** Two volumes to size and watch, and the logging program must survive a full disk without crashing the server.
**Next.** Logs still pile up on that volume.

### Step 2 · Ship logs off the machine

**Pressure.** 40 GB a day kept on the server is wasted space and lost with the server.
**Block.** B-object-storage: every 5 minutes, closed log files are sent to an object store; the server keeps only the last day.
**Cost.** A shipping agent per server, and a moment of risk between closing a file and sending it.
**Next.** Deleting the local copy is the job that failed last time.

### Step 3 · Cleanup as scheduled work that can fail loudly

**Pressure.** A timer script that fails says nothing; a week of failures filled the disk.
**Block.** B-delayed-work: the cleanup is stored work with a due time, handed to a worker that deletes local files already shipped and older than a day; it records each run.
**Cost.** The cleanup must only delete what was shipped, and must be safe to run twice.
**Next.** A run that does not happen must be noticed.

### Step 4 · Measure what matters

**Pressure.** Disk percent used says little; 80 percent can be fine or two hours from full.
**Block.** B-three-signals: record free space and its growth as metrics, the cleanup's runs as logs, and from them compute hours until full at the current rate.
**Cost.** A few series per server, cheap, but they must exist on every database, including the one set up last month.
**Next.** A number nobody reads is the same silence as before.

### Step 5 · Alarm on time left

**Pressure.** The 3 a.m. outage began a week before; someone needed to know on day one.
**Block.** B-alarm: page when hours until full falls under 24 on either volume, and open a ticket when the cleanup misses two runs in a row.
**Cost.** Hours until full jumps with bursts of logging; average it over an hour before paging.
**Next.** The volume will be too small again as logs grow.

### Step 6 · Plan the growth

**Pressure.** At 5 percent a month, a day of local logs grows from 40 to 71.8 GB in a year.
**Block.** B-capacity-planning: time to a limit is the log of the ratio over the log of growth; a 100 GB log volume (an invented size) holding one day lasts ln(100 / 40) / ln(1.05) = 18.8 months.
**Cost.** A review each quarter, and a volume resize planned months before it is needed.
**Next.** Nothing more of our own: no splitting, copies or Regions are asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| logs apart from data | B-block-storage | a separate EBS volume |
| logs kept off the server | B-object-storage | S3, shipped by the CloudWatch agent |
| cleanup that records its runs | B-delayed-work | EventBridge Scheduler and Systems Manager |
| free space as a metric | B-three-signals | CloudWatch metrics |
| page before full | B-alarm | CloudWatch alarms |
| growth planned | B-capacity-planning | a quarterly review |

If the cleanup fails again, a ticket opens after two missed runs, a page comes a day before the log volume fills, and even if all of that is ignored, the database keeps writing because its data volume is separate.

## Alternatives not taken

- A much larger disk: the same failure, later and with less warning. It wins as a stopgap for one night.
- Turn logging down: less to keep, but less to learn from in the next incident. It wins for noisy debug logs only.

## The six lenses, one line each

- Operational excellence: every database is created from one template that includes the log volume, the agent and the alarms.
- Security: shipped logs are encrypted and readable by the operations role only, since they can hold query text.
- Reliability: a full log volume can no longer stop writes.
- Performance efficiency: logs on their own volume no longer compete with data reads.
- Cost optimization: one day local, older logs in object storage with a lifecycle to a colder class.
- Sustainability: keep logs only as long as someone will read them.

## Referee

Q01Units checks that an amount divided by a rate gives the time, which gives the 7 days to full. No class checks the growth sum or the alarm thresholds; those are proposed: sums.
