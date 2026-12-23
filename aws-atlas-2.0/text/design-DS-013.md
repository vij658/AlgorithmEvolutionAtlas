<!-- V2 · 2026-12-23 08:30 CST -->
# DS-013 · Payment processing

## The ask

Charge a customer exactly once, even when the network fails halfway through a request. The figures are invented and each is worked out.

- 2,000 payments a second at the peak, about 700 on average: 700 × 86,400 = 60.5 million a day.
- A call to the card network takes 300 ms normally and up to 2 s on a bad minute.
- A payment record of about 1 KB is 60.5 GB a day.
- Never charge twice, never lose a charge that succeeded, never store a card number in the clear.

proposed: calls in flight = 2000 × 0.3 = 600 normally, 2000 × 3 = 6000 if every call runs to a 3 s limit (Q03).

## Version 1: one machine

One server takes a payment request, calls the card network, waits for the answer, and writes the result to its database. For a shop with ten orders a day it is fine. What breaks first is not speed but silence: the call to the network times out, and the server cannot tell whether the card was charged. Retrying may charge twice; not retrying may lose a sale that went through (D02).

## Then, one pressure at a time

### Step 1 · Write down the intent first

**Pressure.** A crash between "the network charged the card" and "we saved the result" leaves no trace of a real charge.
**Block.** B-record-store: before calling anyone, write the payment as a row in state pending, with the amount, the customer and the request key the client sent. Every later step moves that row forward: pending, then charged or failed.
**Cost.** One more write per payment, 2,000 a second at the peak. Rows stuck in pending must be found and settled by asking the network.
**Next.** The call to the network can hang.

### Step 2 · Put a limit on waiting

**Pressure.** When the network has a bad minute, calls that normally take 300 ms hang. Without a limit, 2,000 a second pile up and every worker is soon waiting.
**Block.** B-timeout: give the network call 3 s, a little above the slow end of normal, and pass the time left down to anything it calls. At most 2,000 × 3 = 6,000 calls wait at once.
**Cost.** A timed-out call may still have succeeded at the network; the row stays pending, and the truth must be asked for, not guessed.
**Next.** Clients will retry, and retries are where double charges come from.

### Step 3 · Same key, same answer

**Pressure.** The customer's app timed out too and presses Pay again, or its library retries on its own: two requests for one purchase.
**Block.** B-idempotent-consumer: every request carries a key chosen by the client for this purchase. The pending row is keyed by it, written with a condition that it does not yet exist. A second request with the same key finds the row and gets the first one's answer, whatever state it is in. We send our own key to the card network too, so a retry there is recognised as well.
**Cost.** Keys must be kept at least as long as anyone may retry: 60.5 million a day at about 100 bytes is 6 GB a day.
**Next.** Retries must also not swamp the network on a bad minute.

### Step 4 · Retry the network gently

**Pressure.** After a timeout, the pending row needs an answer, and 6,000 rows asking at once can keep a struggling network down.
**Block.** B-retry-jitter: ask the network for the status of the payment by our key, waiting 100 ms, 200, 400 and up to 10 s, each wait chosen at random below its bound, and at most a tenth of all calls may be retries.
**Cost.** Some payments stay pending for seconds; the customer sees "processing" instead of a fast yes.
**Next.** Once charged, other systems need to know.

### Step 5 · Tell others without losing the news

**Pressure.** The receipt, the ledger and the shipping system must each hear about every charge. Writing the row and then sending a message can crash between the two, and a charge goes unannounced.
**Block.** B-outbox: in the same local transaction that moves the row to charged, write an outbox row with the event. A relay reads the outbox and publishes each event; consumers ignore a repeat by payment id.
**Cost.** Events arrive a moment after the charge; the outbox's age must be watched.
**Next.** The rows hold card details that must not leak.

### Step 6 · Keep card numbers sealed

**Pressure.** 60.5 million payments a day; a copy of the table in the wrong hands must not reveal one card number.
**Block.** B-encryption-keys: the card number is replaced by a token at the edge; the few services that need the number read it from a separate store, encrypted with a data key that is itself kept encrypted (wrapped) under a master key. Reading needs both the data permission and the key permission, and both uses are recorded.
**Cost.** Disabling the master key makes every stored card unreadable, so it is guarded like the money itself.
**Next.** Nothing more of our own: one Region and no refunds in the ask, so no saga and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a record before the call | B-record-store | DynamoDB or Aurora |
| bounded waiting | B-timeout | service code |
| one charge per purchase | B-idempotent-consumer | DynamoDB condition expression on the key |
| gentle status checks | B-retry-jitter | the AWS SDK retry settings |
| news after every charge | B-outbox | a DynamoDB stream or an outbox table with a relay |
| card numbers sealed | B-encryption-keys | AWS KMS and Secrets Manager |

When the card network is down for ten minutes, payments stay pending and are settled one by one as it recovers; no customer is charged twice, because every retry carries the same key. The weak spot is a network that cannot answer status questions.

## Alternatives not taken

- Charge first, record after: one write fewer, but a crash loses a real charge. It wins nowhere money moves.
- Ask customers not to press twice: free, and useless. It wins nowhere.
- A distributed transaction across our database and the network: one atomic step, if the network took part in it, which it does not. It wins inside one bank.

## The six lenses, one line each

- Operational excellence: alarm on the count of payments pending longer than a minute.
- Security: card numbers tokenised at the edge; two permissions to read one.
- Reliability: every failure leaves a pending row that can be settled, never a silent charge.
- Performance efficiency: the 3 s limit caps waiting workers at 6,000.
- Cost optimization: keep idempotency keys only as long as retries are possible.
- Sustainability: settle pending rows in batches rather than polling each one.

## Referee

D07Idempotency checks that payments through a lossy channel are applied once when the server recognises repeats, which is step 3. D02Silence checks that a timeout cannot tell a lost request from a lost reply, which is why step 2 leaves the row pending. Q03Little gives the 600 and 6,000 calls in flight. The storage sums are proposed: sums.
