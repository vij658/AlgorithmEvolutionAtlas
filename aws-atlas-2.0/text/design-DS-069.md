<!-- V2 · 2026-12-22 03:54 CST -->
# DS-069 · Order changes copied into a warehouse

## The ask

Copy every change from an orders database into an analytics warehouse, with at most 5 minutes of delay and no lost or doubled rows. The figures are invented and each is worked out.

- 2,000 writes a second: 2,000 × 86,400 = 172,800,000 changes a day.
- About 1 KB a change: 172,800,000 × 1,000 = 172.8 GB a day.
- 5 minutes of delay is 2,000 × 300 = 600,000 changes that may be on their way at once.
- Loaded in one-minute batches: 2,000 × 60 = 120,000 rows a batch.

proposed: changes in flight at the 5-minute limit = 2000 × 300 = 600000 (Q03).

## Version 1: one machine

A script runs every few minutes, asks the orders database for rows changed since its last run, and inserts them into the warehouse. It misses deletes, misses rows changed twice within a run, puts read load on the database, and when it fails after inserting but before saving its mark, the next run inserts the same rows again.

## Then, one pressure at a time

### Step 1 · Take changes from the database's own record

**Pressure.** Polling by a timestamp loses deletes and second changes, and the application writing twice, once to the database and once to a message, loses changes when it crashes between them.
**Block.** B-outbox and B-change-stream: the relay reads the database's change feed, the record the database itself keeps of every committed change, so a change exists in the feed exactly when it exists in the table.
**Cost.** The feed must be kept long enough for the relay to read it; a relay down for longer than that leaves a gap that only a full reload fills.
**Next.** The changes need a place to wait, with positions, between the database and the warehouse.

### Step 2 · A log between the two

**Pressure.** The warehouse loads in batches and sometimes pauses; the database feed must not wait for it.
**Block.** B-append-only-log: the relay appends each change; the loader reads by position and stores the last position it loaded, so after a crash it resumes from there.
**Cost.** A crash after loading and before saving the position loads a batch twice; Step 4 handles that.
**Next.** Two changes to one order must stay in order.

### Step 3 · Order per order

**Pressure.** An order created and then cancelled within a second must arrive in that order, or the warehouse shows it open.
**Block.** B-ordering-keys: the order id is the key, so every change of one order goes to one lane of the log and is read in order.
**Cost.** A very busy order, such as a big company account, loads one lane; the lanes elsewhere stay quick.
**Next.** Batches will be loaded twice now and then.

### Step 4 · Loading twice changes nothing

**Pressure.** At 120,000 rows a batch, one repeated batch doubles 120,000 rows.
**Block.** B-idempotent-consumer: each change carries the log position; the loader merges by order id and keeps the row with the highest position, so a repeat finds the same position and writes nothing new.
**Cost.** A merge costs more than a plain insert; the warehouse table needs the order id as its merge key.
**Next.** The warehouse sometimes refuses a load or times out.

### Step 5 · Retry, gently

**Pressure.** A load that fails must be retried, and many loaders retrying at once keep a busy warehouse busy.
**Block.** B-retry-jitter: retry a failed batch after a wait that doubles each time, with a random part, up to a cap; Step 4 makes the retry safe.
**Cost.** Each retry spends some of the 5-minute budget, so after three failures it stops retrying and pages a person.
**Next.** If the warehouse stays down, changes pile up.

### Step 6 · Let the log hold the backlog

**Pressure.** A warehouse down for an hour leaves 2,000 × 3,600 = 7,200,000 changes waiting.
**Block.** B-backpressure: the log is the bounded buffer, by age; the loader pulls at its own pace, and the database is never slowed. An alarm fires when the oldest unloaded change is 3 minutes old.
**Cost.** During the outage the warehouse is late, visibly; the log must keep more than the longest outage it should survive.
**Next.** Nothing more of our own: no second Region or agreement across stores is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| every committed change taken | B-outbox | AWS Database Migration Service change capture |
| changes kept in order with positions | B-append-only-log, B-ordering-keys | Amazon MSK or Kinesis Data Streams |
| no doubled rows | B-idempotent-consumer | MERGE into Redshift |
| failed loads retried | B-retry-jitter | the loader's retry policy |
| a down warehouse does not stop orders | B-backpressure | log retention and an age alarm in CloudWatch |

If the warehouse is down for an hour, orders keep flowing, the log holds 7.2 million changes, and the loader drains them in order when it returns, with no row lost or doubled.

## Alternatives not taken

- A nightly full copy: simple and exact, but a day late. It wins when analysts read yesterday's numbers only.
- The application publishes each change itself: no change feed needed, but a crash between the two writes loses rows. It wins when a lost row now and then is acceptable.

## The six lenses, one line each

- Operational excellence: alarm on the age of the oldest unloaded change and on rows per batch falling to zero.
- Security: the relay reads only the change feed; the warehouse never connects to the orders database.
- Reliability: the log holds the backlog, so either end can fail without loss.
- Performance efficiency: one-minute batches of 120,000 rows suit a warehouse better than single rows.
- Cost optimization: keep the log only as long as the longest outage to survive, plus margin.
- Sustainability: copy changes, not whole tables, every minute.

## Referee

D07Idempotency checks that a key recorded with the effect stops a retry from applying twice, which is the rule behind merging by position. D04SameOrder checks that copies fed the same order of operations end equal, which is why each order keeps one lane. The batch sizes are proposed: sums.
