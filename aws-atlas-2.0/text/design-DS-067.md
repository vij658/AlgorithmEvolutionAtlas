<!-- V2 · 2026-12-23 05:37 CST -->
# DS-067 · Backfill after a bad computed field

## The ask

A bug corrupted one computed field in 18 months of analytics tables. Recompute it from the raw events without stopping the daily jobs, using at most 20 percent extra compute. The figures are invented and each is worked out.

- 18 months is about 548 days; at 2 TB of raw events a day, 548 × 2 = 1,096 TB to read.
- The daily jobs keep 200 workers busy; 20 percent extra is 0.2 × 200 = 40 workers.
- One worker recomputes one day in 6 hours: 548 × 6 = 3,288 worker-hours, so 3,288 / 40 = 82.2 hours, about three and a half days, for the daily tasks alone; the roll-ups of Step 4 come after and are not sized here.
- The daily jobs must finish on time every day of the backfill.

proposed: backfill hours = 548 × 6 / (0.2 × 200) = 82.2.

## Version 1: one machine

One machine reads the raw events of each day in turn, recomputes the field and rewrites the tables. At 6 hours a day it would take 548 × 6 = 3,288 hours, more than four months, and every failure halfway through leaves a mix of old and new rows that nobody can tell apart.

## Then, one pressure at a time

### Step 1 · Start from the raw events

**Pressure.** The corrupted tables cannot fix themselves; only the raw events still hold the truth for 548 days.
**Block.** B-append-only-log and B-object-storage: the raw events were appended and never changed, and they sit in object storage by day, so any day can be read again exactly as it arrived.
**Cost.** 1,096 TB to read, which is the real size of the job.
**Next.** One reader would take months; the work must be split.

### Step 2 · Split the work into days

**Pressure.** 3,288 worker-hours on one worker is 137 days.
**Block.** B-worker-pool: each day is one task on a queue; a pool of workers takes tasks, so the time is worker-hours divided by workers.
**Cost.** 548 tasks to track; a slow day holds one worker for longer, and the pool must notice a task that never finishes.
**Next.** A pool that takes every free worker starves the daily jobs.

### Step 3 · A wall around the backfill

**Pressure.** The daily jobs need their 200 workers on time; a backfill sharing the same pool takes them.
**Block.** B-bulkhead: the backfill gets its own pool, capped at 40 workers, and the daily jobs keep theirs; when the backfill's 40 are busy, its next task waits in its own line.
**Cost.** The cap stretches the day tasks to 82.2 hours. The wall must reach below the workers: if both pools write to one table store, its limit is shared too.
**Next.** The field feeds other tables, and they must not be rebuilt from half-fixed days.

### Step 4 · Rebuild in dependency order

**Pressure.** Monthly roll-ups and dashboards read the daily tables; rebuilding a month before its days are fixed bakes the bug in again.
**Block.** B-dependency-order: a month's roll-up waits until all of its days are done; a dashboard waits for its months. Each task starts when its needs are finished.
**Cost.** The last month starts only when its last day finishes, so the tail of the job is serial. The 82.2 hours count the 548 day tasks only: the 18 monthly roll-ups and the dashboards are more compute, and this page does not size them; they run in the same 40-worker pool after their days, so the job ends later than 82.2 hours by their time and that serial tail.
**Next.** Workers will fail, and some days will run twice.

### Step 5 · A rerun changes nothing

**Pressure.** Across 548 tasks some workers crash and some tasks are retried, so a day can run twice.
**Block.** B-idempotent-consumer: each day writes its output to a new path named by the day and the run, then switches the day's pointer in one step. A rerun writes the same result and switches the same pointer.
**Cost.** Old and new outputs exist side by side until the switch; storage for the new copy, about one day of tables per worker at a time.
**Next.** Most of the cost is compute that could be cheaper.

### Step 6 · Pay less for the extra compute

**Pressure.** The 3,288 worker-hours of day tasks at the normal price fill the 20 percent cap for three and a half days, and the roll-ups come on top.
**Block.** B-cost-levers: the backfill can be stopped and restarted at any day, so its 40 workers can run on interruptible capacity; the saving is the share cut times the compute line. If the cut is 60 percent (invented), 3,288 worker-hours cost as much as 3,288 × 0.4 = 1,315 at the normal price.
**Cost.** An interrupted task restarts from the start of its day; Step 5 makes that safe, only slower.
**Next.** Nothing more of our own: no user waits on it and no Region or agreement is involved.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| raw events as the truth | B-append-only-log, B-object-storage | S3 |
| 548 days as tasks | B-worker-pool | AWS Batch or EMR |
| daily jobs untouched | B-bulkhead | a separate Batch compute environment |
| roll-ups after their days | B-dependency-order | Step Functions |
| reruns harmless | B-idempotent-consumer | output path per day and run |
| cheaper extra compute | B-cost-levers | EC2 Spot Instances |

If the backfill pool dies halfway, the finished days keep their switched pointers, the rest keep the old ones, and the job resumes with the days not yet done.

## Alternatives not taken

- Patch the field in place with an update query: no reading of raw events, but the bad value cannot be undone from itself. It wins only when the bug can be reversed from the stored value.
- Run the backfill at full speed over a weekend with the daily jobs paused: faster, but the ask forbids stopping them. It wins when the daily jobs can wait.

## The six lenses, one line each

- Operational excellence: a progress table of 548 days with their state, and a check comparing a sample of new values with a hand calculation.
- Security: the backfill role reads raw events and writes only the analytics output paths.
- Reliability: every day switches in one step, so a reader never sees half a day.
- Performance efficiency: the job is bounded by the 40-worker cap, not by any one machine.
- Cost optimization: interruptible capacity for work that can restart; keep the old outputs only until the new ones are checked.
- Sustainability: recompute only the field and the tables that depend on it, not every table.

## Referee

Q08SpeedUp runs a job with a serial chain on more and more workers and checks that the serial part sets a floor no worker count removes, which is why the last month's roll-up limits the finish. D07Idempotency checks that a key recorded with the effect stops double application, which is the rule behind the per-day switch. The worker-hours are proposed: sums.
