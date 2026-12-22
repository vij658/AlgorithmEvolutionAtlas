<!-- V1 · 2026-12-21 20:08 CST -->
# B-capacity-planning · Quotas and capacity planning

Layer 8 · level 2 · lenses: ops · keep or derive: KEEP

## The pressure

A design sized for today meets tomorrow's growth at a limit nobody looked up: an account quota, a per-partition rate, a shard count. Limits are part of the machine (M05), and raising one can take longer than the growth that hits it.

## The block

**Picture.** A road planner who counts today's cars, multiplies by ten, and asks for the extra lanes years before the traffic jam.

**Rule.**
- size for the peak at ten times today's load, at a planned use of no more than 70 percent
- list every limit the design meets at that size: per account, per Region, per resource
- ask for changes before they are needed, and alarm when use passes a share of each limit

**Cost.** Time to find and track limits, and capacity reserved before it earns anything.

**Breaks when.** The plan stops at today. A write peak of 12,000 a second needs 18 shards at 1,000 each and 70 percent use; at ten times the load it needs ⌈120,000 ÷ 700⌉ = 172, and any limit between 18 and 172 is hit without warning.

**Unlocks.** none placed yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Waits explode near full use (Q04), so planning targets a share below one; sizing (B-sizing) gives the load; a limit is one more number to compare with it.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: Service Quotas (current limits and requests to raise them), CloudWatch (usage metrics compared with quotas), Trusted Advisor (warns when use nears a limit).

## In numbers

DR-019: a peak of 12,000 writes a second at 1,000 per shard and 70 percent use needs ⌈12000 ÷ (1000 × 0.7)⌉ = 18 shards.

## Referee

none: cited. No class tests Q04 yet; the limits rest on M05.
