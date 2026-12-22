<!-- V1 · 2026-12-21 20:08 CST -->
# B-tenant-isolation · Tenant isolation

Layer 8 · level 4 · lenses: sec, rel · keep or derive: KEEP

## The pressure

A service shared by many customers puts them on the same fleet, the same tables and the same queues. One customer's burst can fill a shared queue for everyone, and one customer's leaked credential must never reach another's data. Bulkheads and partitions exist below; this block points them at customers.

## The block

**Picture.** An apartment block: shared walls and plumbing, but each flat has its own lock, its own meter and a fire door.

**Rule.**
- limit each tenant: rate, concurrency, storage
- place each tenant's data so its key or account scopes every read and write
- give each tenant a small random set of workers (shuffle sharding): with 8 workers and 2 per tenant there are 8 × 7 ÷ 2 = 28 sets, so a tenant shares both workers with a given other tenant about 1 time in 28

**Cost.** Per-tenant limits to set and explain, and some idle capacity in each tenant's slice.

**Breaks when.** Isolation exists in the data but not in the queue. A tenant sending ten times its usual load through one shared queue delays every tenant behind it, however well the tables are partitioned.

**Unlocks.** none placed yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A bulkhead bounds the damage of one slow part; a partition key bounds what a request can touch; counting combinations shows how rarely two tenants share every resource.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: IAM (policies scoped by tenant tags or keys), DynamoDB (tenant id as the partition key), API Gateway usage plans (rate limits per customer), AWS Organizations (one account per tenant for the strongest wall).

## In numbers

proposed: workers = 8, per = 2; comb(8, 2) = 28 possible pairs, so 1 ÷ 28 = 3.6 percent full overlap with any one other tenant.

## Referee

none: cited. No class tests shuffle-shard overlap yet.
