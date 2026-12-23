<!-- V4 · 2026-12-23 08:30 CST -->
# DS-019 · Ticket booking

## The ask

Sell a limited number of seats without selling any seat twice, while a crowd arrives at the same moment. The figures are invented and each is worked out.

- 20,000 seats; 100,000 buyers arrive in the first minute, 100,000 ÷ 60 = 1,667 a second.
- A buyer takes 3 minutes from choosing seats to paying, and buys 2 seats on average, so the seats are gone after about 10,000 buyers.
- Suppose the booking system handles 6,000 buyers in checkout at once.
- Never sell a seat twice; never charge a buyer without a ticket; tell late buyers the truth quickly.

proposed: admitted a second = 6000 ÷ 180 = 33 (Q03); the seats last 10000 ÷ 33 ≈ 300 s.

## Version 1: one machine

One server and one table of seats: a buyer picks a seat, the server marks it sold and charges the card. For a school play it is fine. It breaks on the crowd: 1,667 new buyers a second all hit the same table, the same popular seats and the same "seats left" number, and the server slows until everyone times out at once.

## Then, one pressure at a time

### Step 1 · A waiting room

**Pressure.** 1,667 buyers a second against a system that can have 6,000 in checkout, each staying 180 s: it can admit only 6,000 ÷ 180 = 33 a second.
**Block.** B-queue: buyers join a line in arrival order and get a place number; the line admits 33 a second into checkout, and each buyer sees their place and an honest estimate.
**Cost.** Buyer 10,000 waits about 300 s. Someone has to tell buyer 50,000 early that the seats will likely be gone.
**Next.** Even joining the line costs something, and the crowd keeps coming.

### Step 2 · Refuse what cannot be served

**Pressure.** Bots and refreshes make 20,000 requests a second, twelve times the real crowd, and each join costs a write.
**Block.** B-load-shedding: cap work at the front; past the cap, answer "busy, try in a few seconds" at once, before any costly step, and refuse repeat joins from a buyer who already holds a place in the line.
**Cost.** Some honest buyers are refused and must come back, with a random wait, or they return together.
**Next.** Inside checkout, two buyers want seat 14C.

### Step 3 · Hold a seat, briefly

**Pressure.** Two buyers choose 14C a millisecond apart; one must get it, the other must hear no at once. A buyer who walks away must not keep a seat for ever.
**Block.** B-lease-fencing: choosing a seat takes a hold for 5 minutes, granted by a conditional write only if the seat is free, with a token that rises on each new hold. Paying presents the token; the store refuses a token older than the newest one for that seat.
**Cost.** A seat sits held and unsold for up to 5 minutes when a buyer leaves. A slow buyer who pays at 5 minutes and 1 second loses the seat and must not be charged.
**Next.** Everyone also reads and changes "seats left".

### Step 4 · Spread the hot number

**Pressure.** Every hold, release and sale changes one "seats left" count for the show. At 33 buyers admitted a second with 2 seats each that is about 66 holds a second, and as many releases or sales again: 132 writes a second on one key, on one store node. One node takes far more than that (about 1,000 a second in the sums of B-hot-key-split), so this show alone does not force a split; it is the margin for a sale ten times as big, which would put 1,320 a second on that one key.
**Block.** B-hot-key-split: split the seats into 20 pools of 1,000, each with its own count, a key of its own on its own node. A buyer is placed in a pool with seats; the total shown is the sum of the 20 counts, read once a second.
**Cost.** One pool can be empty while others are not, so a buyer may be moved to another pool. The total shown is a second old.
**Next.** A held seat must become a paid ticket, or be freed.

### Step 5 · Pay and confirm as one story

**Pressure.** Hold the seat, charge the card, issue the ticket: three steps, and any of them can fail after the one before succeeded.
**Block.** B-saga: each step has a way to undo it. If the charge fails, release the hold; if the ticket cannot be issued, refund and release. The ticket email, which cannot be undone, goes last.
**Cost.** For a moment a buyer may be charged with no ticket yet; the refund path must be as well tested as the happy path.
**Next.** The buyer presses Pay twice.

### Step 6 · Once per order

**Pressure.** A nervous buyer presses Pay three times, and the network repeats one of those.
**Block.** B-idempotent-consumer: the order carries a key from the page; the charge and the ticket record that key with their effect, so repeats return the first answer.
**Cost.** Keys must be kept as long as a retry may come, a day at most.
**Next.** Nothing more of our own: one show, one Region, no resale, so no copies across Regions and no second market.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a fair line at 33 a second | B-queue | SQS or a waiting-room table in DynamoDB |
| refuse the excess at the front | B-load-shedding | AWS WAF rate-based rules and service code |
| one holder per seat | B-lease-fencing | DynamoDB condition expression with a hold token |
| no single hot count | B-hot-key-split | DynamoDB items per pool |
| no charge without a ticket | B-saga | AWS Step Functions |
| one charge per order | B-idempotent-consumer | DynamoDB table of order keys |

When the payment provider fails for a minute, holds expire and seats return to the pools; nobody is charged without a ticket. The weak spot is a buyer charged just as a hold expires, which the saga must refund.

## Alternatives not taken

- First come, first served with no line: simplest, but the system melts and the fastest bots win. It wins for small venues.
- A lottery after a sign-up window: fair and calm, but buyers wait days. It wins for the biggest events.
- One lock on the whole seat map: no double sale, one buyer at a time. It wins for a few hundred seats.

## The six lenses, one line each

- Operational excellence: watch admissions a second, the age of the line, and holds that expire.
- Security: a hold token is bound to the buyer's session; bots are slowed at the front.
- Reliability: every failure path releases the seat or refunds the buyer.
- Performance efficiency: only 6,000 buyers at a time do real work.
- Cost optimization: the line is cheap; the checkout is sized for 6,000, not 100,000.
- Sustainability: refusing bots at the front saves the work they would cause.

## Referee

Q03Little checks that the number inside equals the admission rate times the time spent, which gives 33 a second. D07Idempotency checks that repeated payments are applied once when repeats are recognised. The seat and wait sums are proposed: sums.
