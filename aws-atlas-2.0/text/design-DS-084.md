<!-- V4 · 2026-12-23 09:05 CST -->
# DS-084 · Deleting a customer's data everywhere

## The ask

When a customer asks, delete their data within 30 days from the databases, the backups, the logs and the analytics copies, while legal holds keep some records for seven years. The figures are invented and each is worked out.

- 20,000,000 customers, of whom 0.1 percent ask each month: 20,000 requests a month, 20,000 / 30 = 667 a day (B-sizing).
- Each request touches 6 places (orders database, search index, analytics copy, logs, backups, support tickets): 667 × 6 ≈ 4,000 deletions a day.
- The orders table holds 2,000,000,000 rows, keyed by order, not by customer.
- Never miss a place, never delete a held record, never lose a request.

proposed: deletions a day = 20000000 × 0.001 / 30 × 6 = 4000 (Q01).

## Version 1: one machine

One database holds everything, and a script deletes the customer's rows by hand when a ticket arrives. For ten requests that works. What breaks first is reach: data has been copied into five other places the script does not know about, and the orders table has no way to find one customer's rows except reading all 2,000,000,000 of them.

## Then, one pressure at a time

### Step 1 · Find the customer's rows

**Pressure.** A scan reads 2,000,000,000 rows per request, and 667 requests a day would read 1.3 trillion rows a day.
**Block.** B-secondary-index: a second index keyed by customer id lists every order of that customer; an ordered index with 100 entries a page finds it in about log₁₀₀ 2,000,000,000 = 4.7, so 5 page reads.
**Cost.** Every order write is now two writes, and the index lags the table, so a just-placed order can be missed; the delete runs again after a short wait to catch it.
**Next.** One place is solved; five others hold copies.

### Step 2 · Tell every place at once

**Pressure.** Six places, and a seventh will be added next year by a team that never heard of this request.
**Block.** B-pub-sub: the request is published once to a topic; each place has its own queue, works at its own pace and fails on its own, and a new place subscribes without changing the publisher.
**Cost.** Publishing is not doing: the publisher hears nothing back, so each place reports "done" to a tracker that counts six of six. A place that never reports is the new way to fail.
**Next.** Queues deliver at least once, so each place will see some requests twice.

### Step 3 · Safe to do twice

**Pressure.** 4,000 deletions a day with redelivery; a crash between deleting and recording "done" repeats the work or loses the record of it.
**Block.** B-idempotent-consumer: each request carries an id that never changes; the place records that id together with its deletion in one atomic write, and "delete everything of customer X" repeats harmlessly anyway.
**Cost.** The ids must be kept as long as the queue can redeliver; small at 667 a day, but someone must own them.
**Next.** Some records may not be deleted yet, and all must be done within 30 days.

### Step 4 · Holds and deadlines as data

**Pressure.** Records under a legal hold must stay up to seven years, and every other record has a hard 30-day limit.
**Block.** B-delayed-work: each place stores its pending deletion with a due time; a held record's due time is the end of its hold, kept in universal time, and a scheduler hands due items to a queue. An item not done by day 25 raises an alarm.
**Cost.** The hold list becomes critical: a missing hold deletes something the law required, so holds are checked at the moment of deletion, not only at request time.
**Next.** Backups are locked copies; nobody can delete a row inside them.

### Step 5 · Backups by forgetting the key

**Pressure.** 35 nightly copies (an invented retention) are kept, each locked against deletion, and each holds the customer's data.
**Block.** B-backup-restore and B-encryption-keys: copies stay locked and apart, but each customer's data is sealed with that customer's own key, and deleting the key makes every copy of their data unreadable. Records under a legal hold are sealed under a second key of the customer's, which goes only when the hold ends (the due time of Step 4); the first key goes within the 30 days. At most 20,000,000 customers × 2 keys × 32 bytes = 1.28 GB of keys.
**Cost.** The key store is now the most important table: losing it loses all customers, so it has its own copies and its own restore drill. A restore must replay the list of deleted customers before the restored data is used.
**Next.** The deletion workers can delete; that power must not leak.

### Step 6 · Narrow power to delete

**Pressure.** A role that may delete any customer's data in six places is one leaked role away from deleting everyone's.
**Block.** B-least-privilege: each place's worker may delete only in its own store, only by customer id, and nobody may change the tracker or the hold list except its owners; every use is recorded.
**Cost.** Six roles to review instead of one; they drift unless compared with use.
**Next.** Nothing more: the load is small, so no partitioning, copies or second Region are needed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| find a customer's rows fast | B-secondary-index | DynamoDB global secondary index, or an index in Aurora |
| reach every place, add places freely | B-pub-sub | SNS with an SQS queue per place, or EventBridge |
| safe to repeat | B-idempotent-consumer | a DynamoDB table of done ids |
| holds and the 30-day limit | B-delayed-work | EventBridge Scheduler, Step Functions |
| backups without editing them | B-backup-restore, B-encryption-keys | AWS Backup, KMS |
| narrow power to delete | B-least-privilege | IAM |

The worst expected failure is a place that silently stops deleting. The tracker counts six of six, so a request stuck at five is visible by day 25 with five days to spare, and the queue of that place shows the age of its oldest item.

## Alternatives not taken

- One nightly job that deletes everywhere: simpler, but it must know every place, and the seventh place is forgotten. It wins with two or three places owned by one team.
- Rewriting every backup to remove the customer: exact, but 35 copies rewritten per request is far too much work. It wins only for tiny backups.
- Never copying data at all: the cleanest answer, rarely possible. It wins when analytics can run on data with no customer identity.

## The six lenses, one line each

- Operational excellence: a dashboard of requests by age and by place; alarm at day 25.
- Security: per-customer keys, narrow delete roles, a recorded trail of each deletion.
- Reliability: queues per place, safe repeats, a tested restore that replays deletions.
- Performance efficiency: 5 page reads per customer through the index instead of a full scan.
- Cost optimization: 4,000 small deletions a day is cheap; one second index is the main added cost.
- Sustainability: deleting data nobody may keep shrinks every copy and backup.

## Referee

D07Idempotency checks that retries through a lossy channel apply a payment once only when the key and the effect are written together, which is the rule of step 3. No class checks the index or key sums; those are proposed: sums.
