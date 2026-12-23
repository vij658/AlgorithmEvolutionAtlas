<!-- V8 · 2026-12-23 08:03 CST -->
# B-cost-levers · Cost levers

Layer 8 · level 2 · lenses: cost, sus · keep or derive: DERIVE

## The pressure

The bill from B-metered-bill has several lines, and with made-up prices two of them are 876 dollars of compute and 13,500 dollars of data moved out. A team with a free afternoon will usually cut the line it understands. Which cut saves the most is a product, not a feeling.

## The block

**Picture.** A household budget. The coffee is not the place to find 50 dollars; the biggest line, the rent, is.

**Rule.**
- saving = share cut × the line it is cut from
- 30 percent off compute: 0.3 × 876 = 262.8 dollars; only 10 percent off the data moved out: 0.1 × 13,500 = 1,350 dollars, five times more
- the five levers: match capacity to the peak (B-sizing), commit for the steady part of the load, move cold data to cheaper storage, send less data out, and delete what nobody uses
- commit for load that is busy most of the hours: a committed machine pays when the load stays above it for more than (1 − discount) of them, 70 percent at 30 percent off; the floor (4 busy every hour) is the safe start

**Cost.** Each lever buys a saving with flexibility. A commitment cannot be undone; cold storage is slower or dearer to read; a fleet cut to the average fails at the peak.

**Breaks when.** The commitment is sized to the peak and the load later falls: the unused part is paid for anyway. With 12 machines committed and a floor of 4, two thirds of the commitment sits idle.

**Unlocks.** Nothing stands on it in the tree yet; every design review on cost starts here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A total that is a sum of price times quantity is changed most by changing the biggest term. Resources that nobody uses cost money and use energy, so the cost lens and the sustainability lens usually point the same way.

**Fact** (AWS, dated). F019: The pricing whitepaper names three basic drivers of AWS cost: compute, storage and outbound data transfer. In most cases inbound transfer and transfer between AWS services in the same Region cost nothing, with exceptions to check. Prices go stale fastest, so this page holds none; the prices above are invented. F711: Savings Plans trade a 1- or 3-year commitment to spend a set amount per hour for a lower rate. The guide states up to 66 percent off for Compute Savings Plans, which follow usage across Regions and instance families, and up to 72 percent off for EC2 Instance Savings Plans, which are tied to one instance family in one Region. F732: The S3 guide sets minimum storage periods: 30 days for Standard-IA and One Zone-IA, 90 days for Glacier Instant Retrieval and Glacier Flexible Retrieval, 180 days for Glacier Deep Archive, and none for Standard, Intelligent-Tiering and Express One Zone. The infrequent-access and Instant Retrieval classes bill at least 128 KB per object and charge per GB retrieved; the two colder Glacier classes add 40 KB of metadata per object and need a restore before reading.

**Story** `[label: documented]` `[src: src-vogels-spot-2009]`. Vogels's 2009 launch post for Spot Instances lays out three ways to buy EC2: on demand by the hour, reserved for a one- or three-year payment, and spot at a changing price for work that can be stopped and restarted (F996, F997).

## On AWS

Pointers only: AWS Cost Explorer (what was spent, by service), Savings Plans (a discount for a spending commitment), and the storage-class and lifecycle features of Amazon S3 (cold data to cheaper tiers). Read the price tables there, not here.

## In numbers

DR-016: 0.10 × 730 × 12 = 876 dollars. DR-017: 0.09 × 5 × 1,000 × 30 = 13,500 dollars. Both prices are invented for the drills.

## Referee

BkCostLevers sweeps commitment levels over a seeded load: the cheapest is the level busy more than (1 − discount) of the hours, and the floor is within 4 percent of it up to 40 percent off.
