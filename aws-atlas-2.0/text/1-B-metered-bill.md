<!-- V8 · 2026-12-23 03:54 CST -->
# B-metered-bill · The bill as a function of the design

Layer 1 · level 1 · lenses: cost · keep or derive: DERIVE

## The pressure

Owning a data centre means buying machines once and paying little for each extra request. In the cloud every second of a machine, every gigabyte kept and every gigabyte sent out is a line on a bill. That moves the price from the purchasing department into the drawing: a design with no price on it is half a design, and two drawings that do the same job can differ many times over in cost.

## The block

**Picture.** A taxi meter against owning a car. The meter ticks for every minute and every kilometre, and the route you pick decides what you pay.

**Rule.**
- bill = the sum, over every metered thing, of price × quantity
- the quantities come from B-sizing: how many hours, how many gigabytes, how many requests, how many gigabytes out
- the shape of the design, not the sticker price, sets the largest line

**Cost.** The model costs only arithmetic. The prices are the weak part: they differ by Region, by option and over time, so keep the formula and read the prices at the moment of the decision.

**Breaks when.** Only the compute is counted. With invented prices, 12 machines for 730 hours at 0.10 dollars come to 876 dollars a month, while moving 5 TB a day out for 30 days at 0.09 dollars per GB comes to 13,500 dollars. The line nobody drew is the biggest.

**Unlocks.** B-cost-levers stands on it, and every design that is compared on cost starts by writing its quantities and multiplying.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A total that is a sum of price times quantity is linear in each quantity. Halving the quantity behind the biggest line helps more than halving one behind a small line, so the first job is to find the biggest line.

**Fact** (AWS, dated). F018: AWS prices each service on its own and on demand. The pricing whitepaper says you do not pay for cloud resources while they are not running, taking instances as its example, with compute billed from launch until stop or terminate; it does not say what happens to storage that a stopped resource keeps. F019: The pricing whitepaper names three basic drivers of AWS cost: compute, storage and outbound data transfer. In most cases inbound transfer and transfer between AWS services in the same Region cost nothing, with exceptions to check. Prices are the kind of fact that goes stale fastest, so this page keeps none and the prices above are invented. F710: AWS describes On-Demand EC2 as pay as you go: no long commitment and nothing up front, start and stop at will. Its decision guide says billing can be as fine as per second for Linux, RHEL and Windows, and its comparison table lists a 60-second minimum.

**Story** `[label: documented]` `[src: src-s3-launch-2006]`. When AWS announced Amazon S3 on 14 March 2006, the release priced it per gigabyte stored each month and per gigabyte transferred, with no minimum fee (F504).

## On AWS

Pointers only: the AWS Pricing Calculator (turns quantities into a bill), Cost Explorer and the cost and usage report (what was actually billed), and budgets and alerts (warnings before the month ends).

## In numbers

DR-016: 0.10 × 730 × 12 = 876 dollars. DR-017: 0.09 × 5 × 1,000 × 30 = 13,500 dollars. Both prices are invented for the drill.

## Referee

Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). BkMeteredBill replays DR-016 and DR-017 (whose checker M06 has no class) one metered event at a time, bills four designs on the same prices with a different largest line each, finds where transfer overtakes machines, and tries every order of seven lines: integer totals never change, floating-point totals do.
