<!-- V7 · 2026-12-22 09:02 CST -->
# B-unique-ids · Unique ids

Layer 4 · level 1 · lenses: perf · keep or derive: DERIVE

## The pressure

Many machines create records at once and every record needs an id. Two machines must never give the same one. A single central counter would settle it, but it is a serial point that every write waits for (Q08) and a part that fails (D01). Asking the clocks to agree on the order is no better, since they do not (D03). Ids that roughly follow time are wanted, so an index fills at the end instead of scattering.

## The block

**Picture.** A numbered ticket roll in every shop, where each number is built from the time, the shop's own number and a count of tickets within that second. No two shops can print the same ticket.

**Rule.**
- build a 64-bit id from three parts and a top bit left at 0: 41 bits of time in milliseconds, 10 bits of machine number, 12 bits of count within the millisecond
- 41 bits of milliseconds last 2 to the power 41 ms, about 69.7 years; 10 bits allow 1,024 machines; 12 bits allow 4,096 ids a millisecond per machine, 4,096,000 a second
- ids from one machine increase; across machines they sort wrong by at most the gap between two clocks (D03); in an index of a million ids, 100 to a page, 1,024 inserts (a millisecond of ids from 1,024 machines) touch 11 pages in time order, 62 when that gap is 10 ms, about 970 with random ids
- or use random bits: no order, and each bit given up doubles the chance of a collision; among a trillion ids, 128 bits give about 1.5 in a thousand trillion, 122 (a version 4 UUID, F998) 64 times that

**Cost.** Machine numbers must be handed out so that no two machines share one, a small step of coordination at start (a lease, B-lease-fencing). A clock that steps back must make the generator wait, not repeat.

**Breaks when.** Two machines get the same number, as when an image is cloned. Or the clock goes back and the generator trusts it: each millisecond it shows twice repeats its ids. Or more than 4,096 ids are asked for in one millisecond, and the generator must wait for the next: 10,000 at once take 3 milliseconds, the last waiting 2.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Uniqueness comes from partitioning the space of ids among machines in advance, not from asking each time. Order comes only roughly, from a clock that is only roughly right.

**Fact** (AWS, dated). F465: An AWS X-Ray trace ID has three parts: the version, 1; the original request's Unix time in seconds, as 8 hex digits; and a globally unique 96-bit identifier, as 24 hex digits. The guide's sample scripts build one from the current time and 12 random bytes. It gives no collision probability.

**Story** `[label: documented]` `[src: src-rfc9562-2024]`. RFC 9562 of May 2024 replaced RFC 4122 because UUIDs had become common database keys: random version 4 values scatter inserts across B-tree indexes, and many projects, Snowflake among them, had invented time-sortable ids (F523). Its version 7 puts a millisecond Unix timestamp in the top 48 bits and random bits below, so ids sort by creation time (F524).

## On AWS

Pointers only: the block row names no AWS service. Check whether the store you use hands out its own ids before you build a generator. The X-Ray trace id (F465) has this block's shape: a time part and random bits.

## In numbers

DR-132: ids a millisecond per machine = 2 to the power 12 = 4,096. DR-133: time range = 2 to the power 41 ms ÷ (1,000 × 86,400 × 365) = 69.7 years.

## Referee

BkUniqueIds runs the layout on 1,024 machines with clocks up to 10 ms apart, then a clock that goes back, a burst of 10,000 ids in one millisecond, machines sharing a number, random-id collisions against runs, and the index pages that 1,024 inserts touch (D03Clocks: raw timestamps misorder events).
