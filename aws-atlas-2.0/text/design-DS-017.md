<!-- V3 · 2026-12-23 08:30 CST -->
# DS-017 · Job scheduler

## The ask

Run tasks at set times, or after other tasks finish, each one once, even if a scheduler machine dies. The figures are invented and each is worked out.

- 5 million jobs a day is 5,000,000 ÷ 86,400 = 58 a second on average.
- But people love round hours: 1 million jobs are due at exactly 00:00.
- A job takes 5 minutes on average, and the workers can start 2,000 jobs a second between them.
- A job may start a little late, never twice in a way that matters, and never be forgotten.

proposed: time to start the midnight jobs = 1000000 ÷ 2000 = 500 s, 8.3 minutes; spread over 10 minutes they arrive at 1000000 ÷ 600 = 1667 a second and fit.

## Version 1: one machine

One server keeps a table of jobs and their due times, wakes every second, starts whatever is due on its own processes and marks it done. For a team's nightly reports it is ideal. It breaks on failure first: the server dies at 23:59 and nothing runs at midnight, and nobody knows until morning.

## Then, one pressure at a time

### Step 1 · Due times as data

**Pressure.** A restart must not forget a job, and 5 million timers cannot live in one process's memory.
**Block.** B-delayed-work: each job is a row with its due time in universal time, stored where it survives a restart. A scheduler loop finds rows due in the next few seconds.
**Cost.** The loop reads the store every second; the index by due time is the hottest part of the table. Local clock changes are ignored, which is the point: on the night clocks go back, 01:30 on the wall happens twice, but a stored universal time happens once.
**Next.** The scheduler should find work, not do it.

### Step 2 · Hand due jobs to a pool

**Pressure.** At midnight, 1 million jobs are due at once; one machine running them would take days.
**Block.** B-queue and B-worker-pool: the scheduler puts each due job on a queue; a pool of workers takes them. At 58 jobs a second × 300 s each, about 17,400 jobs run at any moment on average (Q03). The midnight wave is a different size: released over 10 minutes at 1,667 a second, it means 1,667 × 300 = 500,100 jobs running at once, about 29 times the average, so the pool grows for the wave (workers billed by the second, added as the queue's backlog grows) or the wave waits in the queue behind a smaller pool.
**Cost.** Jobs due at 00:00 may start at 00:08; and if the pool stays at the size of an average day, the million jobs take 1,000,000 × 300 ÷ 17,400 = 17,241 s, about 4.8 hours, to run. Owners who need the exact second must say so and pay for reserved room.
**Next.** The scheduler itself is now the single point.

### Step 3 · One scheduler at a time

**Pressure.** If the scheduler dies, nothing is released; if two run, every job is released twice.
**Block.** B-leader-election: three scheduler machines in three zones vote; one leads per term with the votes of two, and only the leader releases jobs. If the followers hear nothing for 5 s, they elect a new leader.
**Cost.** For about 5 s after a leader dies, nothing is released; the queue still feeds the workers meanwhile.
**Next.** A leader that was only paused can wake up still believing it leads.

### Step 4 · Fence the old leader

**Pressure.** The leader freezes for 15 s on a long pause; a new leader is chosen and releases the next jobs; the old one wakes and releases the same jobs again.
**Block.** B-lease-fencing: each term comes with a token that rises by one. The leader marks a job released with a conditional write that carries its token; the store refuses any token lower than the highest it has seen, so the old leader's writes fail.
**Cost.** Every release is one conditional write, 1,667 a second during the midnight wave.
**Next.** A worker can still run a job twice.

### Step 5 · Twice must be harmless

**Pressure.** A worker finishes a job and dies before saying so; after a timeout the job goes back on the queue and runs again.
**Block.** B-idempotent-consumer: each run carries the job id and the due time; the job records that pair with its effect, so a second run finds it and stops. Jobs that cannot check, such as sending a report by mail, are told so.
**Cost.** "Once" is now a promise the job's own code must keep; the scheduler can only offer the id.
**Next.** Some jobs wait on others, not on a time.

### Step 6 · After the others finish

**Pressure.** A nightly report needs four loading jobs done first; started at a fixed time, it runs on half-loaded data whenever a loader is late.
**Block.** B-dependency-order: each job keeps a count of the jobs it waits on; when one finishes, the count of each job that needs it drops, and at zero the job is put on the queue. A plan with a cycle is refused before anything runs.
**Cost.** A failed loader leaves the report waiting forever unless an alarm watches jobs stuck above zero. Four steps of 5 minutes in a chain take 20 minutes, however many workers there are.
**Next.** Nothing more of our own: the ask names one Region and universal time only, so no copies across Regions and no time-zone rules.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| jobs survive restarts | B-delayed-work | DynamoDB with an index on due time, or EventBridge Scheduler |
| a million at midnight | B-queue, B-worker-pool | SQS and ECS or Lambda workers |
| one scheduler at a time | B-leader-election | three scheduler tasks across Availability Zones |
| no release from a stale leader | B-lease-fencing | DynamoDB condition expression on a token |
| once in effect | B-idempotent-consumer | a table of job id and due time |
| run after the others | B-dependency-order | AWS Step Functions or our own counts |

When the leader's zone fails, a new leader is chosen within seconds and carries on from the rows; jobs due meanwhile start a few seconds late, none twice. The weak spot is jobs that cannot recognise a repeat.

## Alternatives not taken

- Every worker scans for due jobs itself: no leader, but every job is found by many workers and races. It wins with a conditional claim per job and few workers.
- Cron on each machine: nothing to build, but a machine's loss loses its jobs. It wins for one machine's own housekeeping.
- Release at the exact second always: no midnight spread, but a pool sized for 1 million at once sits idle the rest of the day. It wins when the second truly matters.

## The six lenses, one line each

- Operational excellence: alarm on jobs overdue by more than ten minutes and on jobs stuck waiting.
- Security: each job runs with only the permissions its owner granted it.
- Reliability: a scheduler machine's loss costs seconds, not a night.
- Performance efficiency: the midnight wave is spread so starts stay under the 2,000 a second the workers can take; the pool still has to grow for it.
- Cost optimization: workers billed by the second grow for the wave and shrink after it; a million 5-minute jobs are 300 million worker-seconds however they are spread.
- Sustainability: spreading the round-hour wave over an hour, not ten minutes, needs 300,000,000 ÷ 3,600 = 83,333 workers instead of 500,000, and the capacity is released afterwards.

## Referee

D05Quorum checks that two majorities of the same group always share a voter, which is why two leaders cannot be chosen in one term. D03Clocks checks that order cannot come from clock readings, which is why the fencing token, not a time, decides. Q03Little gives the 17,400 jobs in flight. The spread and pool sums are proposed: sums.
