<!-- V8 · 2026-12-23 08:07 CST -->
# B-multi-az-service · Service across zones

Layer 6 · level 5 · lenses: rel · keep or derive: KEEP

## The pressure

A service that lives in one zone is exactly as available as that zone. At 99.9 percent that is about 8.8 hours a year. Two zones fail independently, so the chance both are down at once is 0.001 × 0.001 = one in a million: 99.9999 percent if the switch-over is instant (DR-008). But that holds only if every layer has a copy in each zone. One single-zone database in the middle of the chain turns the whole service back into one zone.

## The block

**Picture.** A bridge with two roadways on separate supports. A fault under one leaves the other open, provided the traffic can actually switch over and the open lane can take it all.

**Rule.**
- put a copy of every layer in at least two zones: the load balancer, the application machines and the data store
- a health check (B-health-check) lets the balancer stop sending to a zone that fails
- parallel copies multiply unavailability only if they are independent (Q06); a bad deploy, a shared setting or a shared dependency fails both at once
- series layers multiply availability (Q05): three layers each in two zones give 0.999999 to the power 3 = 99.9997 percent; the same chain with one layer in a single zone at 0.999 gives 0.999999 squared × 0.999 = 99.8998 percent

**Cost.** About twice the machines and a data store that copies between zones, a billed transfer (M06). Each zone must also carry the other's load (B-static-stability).

**Breaks when.** The copies are not independent, the survivor cannot carry the load, or the switch-over is slow (RDS typically 60 to 120 s; six nines allows 31.5 s a year). Two zones each at 60 percent of capacity face 120 percent when one fails.

**Unlocks.** B-static-stability, B-recovery-ladder and B-safe-deploy.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Redundancy buys availability only where the copies fail for different reasons. Independence is the whole claim, and it must be built, not assumed.

**Fact** (AWS, dated). F001: an Availability Zone is one or more data centres with independent power, networking and connectivity inside a Region, placed up to about 100 km apart so that one flood or power loss does not reach another zone. F410: The Builders' Library article on correlated failures says redundancy only pays when failures are independent. Its example gives one server a 0.01 percent chance of failing on a day and two independent servers a 0.000001 percent chance of both failing that day; a shared cause erodes that benefit. F734: RDS fails a Multi-AZ instance over to its standby on its own when the primary host is unhealthy or unreachable, its storage fails, it is patched offline, or it is busy and unresponsive. Failover repoints the instance DNS record to the standby; the guide says it typically takes 60 to 120 seconds, longer with large transactions, and clients must reconnect. It advises a Java DNS cache of at most 60 seconds. F733: A Multi-AZ DB instance in RDS keeps a standby in a different Availability Zone and replicates to it synchronously. The guide says the standby cannot serve reads, so this is not a way to scale reads (use a read replica or a Multi-AZ DB cluster for that), and that synchronous replication can raise write and commit latency compared with a single-zone instance.

**Story** `[label: documented]` `[src: bl-10]`. Amazon found Availability Zones so effective against correlated failures that EC2 launched with them in 2008 (F489). The article's caution is that independence has to be kept up by deployment too: Amazon configures deployments to avoid reaching two zones at once (F489).

## On AWS

Pointers only: Application Load Balancer (spreads calls over targets in several zones), Amazon RDS Multi-AZ and Amazon Aurora (a standby or replicas in another zone). Look up how each one fails over and how long it takes.

## In numbers

DR-008: two independent zones at 0.999 each give 100 × (1 − 0.001²) = 99.9999 percent.

## Referee

BkMultiAzService enumerates every state, shared causes included; Q05Q06Availability checks the sums.
