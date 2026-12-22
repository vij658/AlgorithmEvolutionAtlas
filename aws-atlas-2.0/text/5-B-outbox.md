<!-- V1 · 2026-12-21 20:06 CST -->
# B-outbox · Outbox

Layer 5 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

An order service saves the order and then publishes "order placed". If it crashes between the two, there is an order nobody hears about; if it publishes first and the save fails, everyone hears about an order that does not exist. At 1,000 orders a second, even one crash in 100,000 orders leaves about 864 such orphans a day.

## The block

**Picture.** The clerk files the order and, in the same folder, a slip saying "tell billing". A messenger later walks through the folders, delivers each slip and ticks it off.

**Rule.**
- write the change and the outgoing message in one transaction in the same store
- a relay reads unsent messages, or the store's change stream, and publishes them
- the relay marks each one sent after publishing

**Cost.** A relay to run and watch, a delay between the write and the publish, and an outbox table to clean up. The relay can publish twice, so every consumer must be an idempotent consumer.

**Breaks when.** The relay publishes and crashes before marking the message sent: it publishes again after restart, and a consumer without a key acts twice. It also breaks when the relay is slower than the writes: at 1,000 orders a second and a relay that manages 800, the outbox grows by 200 a second and the delay grows without bound.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Two separate writes can fail between each other; one write cannot. Moving the second write into the first turns a possible loss into a possible duplicate, which a key can absorb.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on who named the pattern.

## On AWS

Pointers only: DynamoDB Streams (a change stream a relay can read), RDS (a relational store where the order and the outbox row share a transaction).

## In numbers

proposed: rate=1000; p_crash=0.00001; rate*86400*p_crash = 864 orphan orders a day with two separate writes.

## Referee

none: cited until the R1 branch is folded. Its class D07Idempotency includes the crash between apply and acknowledge that makes duplicates.
