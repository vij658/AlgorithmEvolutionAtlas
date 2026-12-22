<!-- V1 · 2026-12-21 20:05 CST -->
# B-static-stability · Static stability

Layer 6 · level 6 · lenses: rel · keep or derive: KEEP

## The pressure

A multi-zone service that reacts to a zone failure by launching new servers needs the control plane at the very moment many other customers want it too. If three zones each run at full use and one fails, the other two must grow by half within minutes, and every step of that growth is a control plane call.

## The block

**Picture.** A table with three legs cut so that it still stands on two. Nothing has to be added when a leg breaks.

**Rule.**
- with z zones, run each at no more than (z − 1) ÷ z of its capacity at peak
- in steady state, rely on the data plane only; keep what the data plane needs (configuration, credentials) cached locally
- a failure changes routing, not the amount of running capacity

**Cost.** Spare capacity paid for every hour: with 3 zones, 50 percent more than peak; with 2 zones, 100 percent more.

**Breaks when.** Any recovery step needs a create, update or list call. If a zone fails and the plan is to launch 50 percent more instances, the plan rests on the control plane being healthy during the event.

**Unlocks.** B-recovery-ladder.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Fewer moving parts during a failure means fewer things that can fail with it. Removing one of z equal parts leaves z − 1 to carry the load, so each must already have room for z ÷ (z − 1) of its share.

**Fact** (AWS, dated). A control plane runs the calls that create, change and list resources; a data plane does the running work, is simpler, and depending on it is likely to give higher availability, F006, as of 2026-12-17.

**Story** `[label: unknown]`. The source we read does not explain the term, so we claim no origin.

## On AWS

Pointers only: EC2 Auto Scaling (minimum capacity set high enough per zone), Route 53 health checks (routing moves without creating resources), EC2 instance metadata (credentials delivered to the instance).

## In numbers

proposed: z = 3; 100 × (z ÷ (z − 1) − 1) = 50 percent capacity kept spare.

## Referee

none: cited. The rule rests on M07 and F006; no class tests it.
