<!-- V1 · 2026-12-21 21:52 CST -->
# DS-014 · Unique id generator

## The ask

Hand out ids that never collide across thousands of machines and that roughly follow time, so that sorting by id is close to sorting by creation. The figures are invented and each is worked out.

- 1 million ids a second at the peak, asked for by thousands of application machines.
- An id is 64 bits, so it fits a plain integer column in any database.
- The scheme must last for decades.
- No id may ever be issued twice, even when a generator restarts, is cloned or its clock jumps.

proposed: years of ids = 2^41 ÷ 1000 ÷ 86400 ÷ 365.25 = 69.7, with 41 bits of milliseconds.

## Version 1: one machine

One database holds a counter; each request adds one and returns the new value. It is perfect: no repeats, strict order. It breaks on rate and on failure: a million round trips a second to one counter is far more than one machine serves, and while it is down nobody anywhere can create anything.

## Then, one pressure at a time

### Step 1 · Lay out the bits

**Pressure.** A million ids a second cannot all pass through one counter, so each generator must make ids alone and still never clash with another.
**Block.** B-unique-ids and B-sizing: an id is 41 bits of time in milliseconds since a chosen start, 10 bits of generator number and 12 bits of count within that millisecond. 2^41 ms is 69.7 years; 2^10 allows 1,024 generators; 2^12 allows 4,096 ids a millisecond each, 4,096,000 a second.
**Cost.** Ids from different generators follow time only to within the difference of their clocks (D03): "roughly follows time" is the honest promise. The bits are fixed for 69.7 years, so the start date must be chosen with care.
**Next.** The bits allow 1,024 generators; we need far fewer.

### Step 2 · A small fleet that anyone can ask

**Pressure.** 1 million a second in single requests is a million round trips. With 10 generators, each makes 100 ids a millisecond, 2.4 percent of its 4,096.
**Block.** B-stateless-fleet: ten generators behind a balancer, each built from the same image. Clients ask for 100 ids at a time and hand them out locally, so the fleet sees 1,000,000 ÷ 100 = 10,000 requests a second.
**Cost.** Ids handed out in batches arrive slightly out of order across clients. A client that crashes wastes the rest of its batch, which is harmless: gaps are allowed, repeats are not.
**Next.** Ten identical machines must still carry ten different numbers.

### Step 3 · Lease the generator number

**Pressure.** The image is the same on every machine, so the number cannot be baked in. A cloned machine, or a replacement started while the old one is only frozen, would issue the same ids as its twin.
**Block.** B-lease-fencing: on start, a generator claims a free number in a small, strongly consistent store by a conditional write, as a lease of 10 minutes with a token that rises on every new claim. It renews every minute, and if it cannot renew before its own clock says the lease is over, minus a margin, it stops issuing.
**Cost.** A generator that loses the store for ten minutes stops; the others carry on. A frozen machine that wakes past its lease must check before issuing again.
**Next.** The time bits can still go backwards.

### Step 4 · Never let time run backwards

**Pressure.** The clock on a generator is corrected by 300 ms backwards. Without care it would reissue the 300 ms of ids it has already made.
**Block.** B-unique-ids again, by its own rule: a generator keeps the last millisecond it used; if the clock reads earlier, it waits until the clock passes that value, and if more than 4,096 ids are asked for in one millisecond, it waits for the next.
**Cost.** A large backward jump stalls that generator for its length; clients go to another one. The waits are short and rare; a repeat would be silent and permanent.
**Next.** Nothing more of our own: the ask needs no strict global order and no secrecy, so no consensus per id and no random ids.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| ids that fit 64 bits for 69.7 years | B-unique-ids, B-sizing | code in each generator |
| 10,000 batch requests a second | B-stateless-fleet | EC2 Auto Scaling or Lambda behind a load balancer |
| no two generators share a number | B-lease-fencing | DynamoDB condition expression on a table of numbers |
| a backward clock never repeats an id | B-unique-ids | Amazon Time Sync Service on the hosts, and the wait rule |

When the lease store is down, running generators keep issuing until their leases near their end, which gives ten minutes to fix it. The weak spot is a generator whose clock is far ahead: its ids sort later than everyone else's until the clock is corrected.

## Alternatives not taken

- 128 random bits: no coordination at all, and a collision among a trillion ids is about 1.5 in a thousand trillion, but they do not follow time and do not fit 64 bits. It wins when order does not matter.
- One counter that hands out blocks of 10,000 numbers: strictly increasing within each block, but the counter is still a single point. It wins below a few thousand blocks a second.
- Let the database assign ids on insert: simplest, but every insert goes through one machine. It wins for one database that never splits.

## The six lenses, one line each

- Operational excellence: alarm on lease renewals failing and on any generator waiting for its clock.
- Security: ids that follow time reveal when something was made and how many; expose random ids publicly if that matters.
- Reliability: ten generators, any of which can serve any client.
- Performance efficiency: batches of 100 cut round trips a hundredfold.
- Cost optimization: ten small machines are enough for a million ids a second.
- Sustainability: no shared counter means no busy coordinator burning cycles on contention.

## Referee

D03Clocks checks that separate clocks drift and that order must come from something other than their readings, which is why ids follow time only roughly and why step 4 waits. Q01Units checks that rates and totals agree across units, as in 4,096 a millisecond and 4,096,000 a second. The 69.7 years is a proposed: sum.
