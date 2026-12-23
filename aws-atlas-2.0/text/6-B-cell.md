<!-- V5 · 2026-12-23 03:54 CST -->
# B-cell · Cell

Layer 6 · level 6 · lenses: rel, ops · keep or derive: KEEP

## The pressure

One fleet serves every customer. A small addition of capacity pushes every server in it past an operating-system limit at once, and all customers lose the service together (OU-006). Bulkheads (B-bulkhead) separate pools inside a service, but here the whole service is one pool. Some part is always broken (D01); the question is how many customers one break reaches.

## The block

**Picture.** A ship of sealed compartments, each with its own pumps. A hole floods one; the ship keeps sailing.

**Rule.**
- build N complete copies of the service, front end, workers and store, each with a maximum size that has been tested
- a thin router keeps a map from customer to cell, the shard map (B-shard-map), and sends each request to its customer's cell
- deploy one cell at a time, so a bad change reaches 1 / N of the customers before it is seen
- with N = 20, one failed cell reaches 5 percent of the customers, not all
- when a cell is full, add a cell; never let one grow past the size you tested (OU-003)

**Cost.** Every cell repeats the fixed parts, so N cells cost more than one fleet. The shared router must stay tiny. Moving a customer between cells is a migration.

**Breaks when.** The cells share something underneath: one control plane, one name service, one store. That part fails for all of them at once. It also breaks when the router fails, or a cell grows past its tested size.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because OU-002, OU-003 and OU-006 show what happens without it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). If one change or fault can reach only one copy, the worst day touches 1 / N of the users.

**Fact** (AWS, dated).
- A Builders' Library article on correlated failures recommends partitioning into independent cells and never deploying to several zones at once, F412, as of 2026-12-21.
- Amazon deploys in waves, and early waves touch one Availability Zone or one cell at a time to limit the blast radius, F200, as of 2026-12-21.
- Shuffle sharding gives each customer a small combination of workers, so one bad customer harms that combination and others lose at most part of theirs, F025, as of 2026-12-21.

**Story** `[label: documented]` `[src: src-cell-what, src-cell-why, src-s3-pes-2017]`. AWS's cell whitepaper takes the idea from a ship's bulkheads: each cell is a full copy of the workload that shares no state, reached through a thin router by partition key (F621). Each cell has a capped size that is tested often (F622). After the February 2017 outage, AWS split the S3 index subsystem into cells (F623).

## On AWS

Pointers only: separate AWS accounts or stacks per cell, Amazon Route 53 or a small routing service to send a customer to a cell, and AWS CodePipeline stages to deploy one cell per wave.

## In numbers

proposed: share of customers reached by one failed cell = 100 / cells, with cells = 20, gives 5 percent.

More drills: DR-091, DR-092.

## Referee

BkCell splits 100,000 tenants over 20 cells: none holds over 5,413, a failed cell reaches 5 percent on average, a poison tenant takes down only its own cell, and the router and a shared store still reach everyone. A 21st cell moves no tenant with a map, 95 percent by hash modulo. D01Failures checks, by simulation, that n parts failing with chance p give n × p failures on average and (1 − p)^n chance that none fails (D01).
