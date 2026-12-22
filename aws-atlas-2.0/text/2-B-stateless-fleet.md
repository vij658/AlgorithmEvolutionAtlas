<!-- V1 · 2026-12-21 20:01 CST -->
# B-stateless-fleet · Stateless fleet

Layer 2 · level 3 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A balancer now spreads 6,944 requests a second over 14 machines. But if machine 7 remembers a shopping cart in its memory, the next request from that user must go back to machine 7, and when machine 7 dies the cart dies with it. Spreading only works if any machine can answer any request.

## The block

**Picture.** Fourteen identical cashiers who each start the day with an empty drawer. Whatever a customer needs comes with the customer or sits in a shared back room, never in a cashier's pocket.

**Rule.**
- a request needs any one machine, so with independent failures unavailability multiplies: down = (1 − a)ⁿ
- a request also needs the balancer, so the whole is at most the balancer's availability

**Cost.** State has to live somewhere else: a store, a cache or the client. Every request may now read that shared place, which adds a hop and a new part to keep alive.

**Breaks when.** A machine keeps anything a later request needs, such as a session, an upload in progress or a local file. Test it by killing one machine at random under load: if any user notices more than one failed request, the fleet is not stateless.

**Unlocks.** B-autoscaling, B-zone-spread and B-session-state; DS-002 stands on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Machines that are interchangeable add up: losing one costs one share of capacity, never a user's data. With three copies at 99 percent each, the chance that all three are down at once is one in a million.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: EC2 Auto Scaling (keeps a group of identical instances at a chosen size), ECS (runs identical containers as a service).

## In numbers

DR-008: two independent copies at 99.9 percent give 100 × (1 − 0.001²) = 99.9999 percent, if either one can serve.

## Referee

Q05Q06Availability tests the rule that parallel copies multiply their downtime.
