<!-- V2 · 2026-12-23 08:30 CST -->
# DS-020 · Online checkout

## The ask

Take an order, reserve the stock, charge the card and confirm, with no step left half done. The figures are invented and each is worked out.

- 3,000 orders a minute at the peak is 3,000 ÷ 60 = 50 a second.
- Four services take part: orders, stock, payments and email; each call takes about 200 ms.
- A whole checkout takes about 2 s, more than the four calls at 200 ms because of the waits between steps, so 50 × 2 = 100 are in progress at once (Q03).
- Never charge without reserving, never reserve for ever without charging, never send a confirmation for an order that failed.

proposed: checkouts in progress = 50 × 2 = 100; with each of three calls hanging for a 3 s limit, 50 × 3 × 3 = 450.

## Version 1: one machine

One program in one database: a transaction inserts the order, lowers the stock and records the payment, then calls the card network and sends the email. For a shop that owns all of this in one database it is fine. It breaks when the parts become separate services: stock, payments and email each keep their own data, and no single transaction spans them.

## Then, one pressure at a time

### Step 1 · Take the order, then work

**Pressure.** A customer waits on four services in a row; if payments is slow for a minute, 50 orders a second pile up in the shop's front end.
**Block.** B-queue: the order service saves the order as received and puts one message on a queue; the checkout workers take it from there, and the customer sees "order received" at once.
**Cost.** The customer learns the outcome a few seconds later, by page update or email. A message can be delivered twice.
**Next.** Saving the order and sending the message are two writes.

### Step 2 · Save and announce together

**Pressure.** The order service saves the order and crashes before the message goes out: an order that nobody will ever process.
**Block.** B-outbox: in one local transaction, write the order and an outbox row with the message; a relay publishes outbox rows in order and marks them done. Every later step does the same with its own state.
**Cost.** A relay that crashes after publishing and before marking publishes again; the outbox's age must be watched.
**Next.** So every step will see some messages twice.

### Step 3 · Twice changes nothing

**Pressure.** The relay republishes, or the queue redelivers: the stock service lowers stock twice for one order, and payments could charge twice.
**Block.** B-idempotent-consumer: every message carries the order id; each service records the order id in the same write as its effect and skips an id it has seen.
**Cost.** Each service keeps a table of handled ids for as long as redelivery is possible.
**Next.** Calls to other services can hang.

### Step 4 · Bound the waiting, retry gently

**Pressure.** The card network has a bad minute; calls that take 200 ms now hang, and 50 a second with no limit tie up every worker.
**Block.** B-timeout: each call gets 3 s and passes the time left down. B-retry-jitter: after a timeout or a busy answer, retry with waits of 100 ms, 200, 400, up to 10 s, chosen at random below each bound, at most five tries.
**Cost.** A timed-out charge may have gone through (D02); the retry carries the order id, so payments returns the first answer rather than charging again.
**Next.** Some failures are final, and earlier steps must be undone.

### Step 5 · Undo in reverse

**Pressure.** Stock is reserved, then the card is declined: the reservation must not stay, or the item shows sold out for ever.
**Block.** B-saga: the steps are reserve stock, charge, confirm. Each has a compensation: release the stock, refund the charge. If step k fails, the compensations run from k − 1 down to 1. The email, which cannot be taken back, is sent last, after the charge succeeds.
**Cost.** For a moment the stock is held for an order that will fail; a compensation must itself be safe to repeat, or a retried refund refunds twice.
**Next.** Nothing more of our own: one Region and no split shipments, so no copies across Regions and no second saga per parcel.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| the order is taken at once | B-queue | SQS |
| no order lost between save and send | B-outbox | DynamoDB Streams or an outbox table with a relay |
| repeats change nothing | B-idempotent-consumer | a table of handled order ids per service |
| slow services do not tie up workers | B-timeout, B-retry-jitter | the AWS SDK retry settings and service code |
| no step left half done | B-saga | AWS Step Functions |

When payments is down for ten minutes, orders queue as received, charges are retried as it recovers, and orders that still fail release their stock. The weak spot is a compensation that fails, which needs an alarm and a person.

## Alternatives not taken

- A distributed transaction across the four services: all or nothing, but every service must take part and wait for the slowest. It wins when all data sits in one database.
- Charge first, then reserve: no held stock, but a sold-out item is refunded after the charge. It wins when stock rarely runs out.
- Let each service react to the others with no central plan: no coordinator, but nobody can say where an order stands. It wins for two services, not four.

## The six lenses, one line each

- Operational excellence: show each order's current step and alarm on orders stuck in a step for more than ten minutes.
- Security: payments sees only a card token; the other services see none.
- Reliability: every failure ends in a finished order or a fully undone one.
- Performance efficiency: the customer waits for one write, not four services.
- Cost optimization: workers are sized for 100 checkouts in progress, not for the worst minute.
- Sustainability: abandoned carts release stock on a timer instead of holding it.

## Referee

D07Idempotency checks that a retried payment through a lossy channel is applied once when the server recognises the repeat, which is step 3. D02Silence checks that a timeout cannot tell a lost request from a lost reply, which is why the retry in step 4 carries the order id. Q03Little gives the 100 checkouts in progress. The 450 waiting calls are a proposed: sum.
