<!-- V1 · 2026-12-21 20:08 CST -->
# B-cost-levers · Cost levers

Layer 8 · level 2 · lenses: cost, sus · keep or derive: KEEP

## The pressure

Every earlier block added copies, spare capacity and logs, and the bill grew with each. A design that is correct and reliable can still be shut down because it costs too much, and the bill arrives after the money is spent.

## The block

**Picture.** A household budget with four knobs: smaller rooms, a cheaper annual contract for what you use every day, the attic for things rarely needed, and a skip for what nobody uses.

**Rule.**
- bill = sum over metered things of price × quantity (M06)
- right-size: match each resource to measured use
- commit for steady load; pay on demand for spikes
- move cold data to cheaper tiers; delete what nobody reads

**Cost.** Measurement and review time; commitments that outlast the need; cold tiers that are slow or charge to read.

**Breaks when.** Sizing follows the peak forever. Twelve instances that average 10 percent busy could be four at 30 percent, so 12 − 4 = 8 of them, two thirds, are paid for and idle.

**Unlocks.** none placed yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A bill is a sum of products; each lever lowers either a price or a quantity. Sizing (B-sizing) gives the quantities, so the same arithmetic that builds a design prices it.

**Fact** (AWS, dated). The Well-Architected Framework names six pillars, among them cost optimization and sustainability, F009, as of 2026-12-21.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: Cost Explorer (where the money went), Savings Plans (a commitment for steady use), S3 storage classes and lifecycle rules (cold data moves down), Compute Optimizer (right-sizing advice).

## In numbers

DR-016: an invented price of 0.10 an hour × 730 hours × 12 instances = 876 a month; four instances would be a third of it.

## Referee

none: cited. The block rests on M06; prices are never on this page.
