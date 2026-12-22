<!-- V1 · 2026-12-21 20:06 CST -->
# B-ordering-keys · Order within a key

Layer 5 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

Account events go through 18 parallel lanes so that the work spreads. A deposit and a withdrawal for the same account land in different lanes, the withdrawal is handled first, and the no-overdraft rule refuses it. Running the same events in a different order gave a different balance.

## The block

**Picture.** Many checkout lanes, with one rule: everyone from the same family uses the same lane. Families keep their order; different families do not wait for each other.

**Rule.**
- lane = hash(key) mod lanes
- one consumer per lane at a time, in the order of arrival
- order holds within a key and not across keys

**Cost.** A lane is serial, so one busy key is capped at what one consumer can do. A stuck message blocks its whole lane, including other keys that share it.

**Breaks when.** A key needs more than one consumer's worth. At 500 messages a second for one key and 5 ms each, the key needs 2.5 consumers but gets one, which handles 200 a second, so its lane falls further behind every second. It also breaks when the lane count changes while messages are in flight: under hash mod n, going from 9 to 10 lanes moves 90 percent of keys, and a key's old and new messages can then run side by side.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Copies that apply the same operations in the same order end equal; operations that do not commute need one agreed order. Keeping all of one key's operations in one lane gives that order where it matters and nowhere else.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: SQS FIFO (a message group keeps order within the group), Kinesis Data Streams (records with the same partition key go to the same shard).

## In numbers

proposed: rate=500; ms=5; rate*ms/1000 = 2.5 consumers needed by one key that can have only one.

## Referee

none: cited until the R1 branch is folded. Its class D04SameOrder shows, over all 720 orders of six operations, that the same order ends equal and some different orders end different.
