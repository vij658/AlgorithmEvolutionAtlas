<!-- V7 · 2026-12-23 03:54 CST -->
# B-tenant-isolation · Tenant isolation

Layer 8 · level 4 · lenses: sec, rel · keep or derive: DERIVE

## The pressure

One pool of capacity serves 100 customers. Ninety-nine use 8 requests a second each, 792 together, and one starts a batch job at 800. Demand is now 1,592 against a capacity of 1,000, so every customer gets 62.8 percent of what they ask for: the 99 quiet ones lose 37.2 percent of their requests because of a neighbour they never see. The same sharing can leak data, not only capacity.

## The block

**Picture.** An apartment block against a shared dormitory. Walls, separate meters and separate keys: one tenant's party or one tenant's lost key does not reach the next flat.

**Rule.**
- limit each tenant's rate: with a cap of 20 a second the demand is at most 792 + 20 = 812, under the capacity of 1,000, so nobody else loses anything
- limit where tenants live: put each tenant in one of k cells by a hash of its id; a cell that fails takes out 1 ÷ k of the tenants, 10 percent for k = 10
- limit who can reach what: a tenant's data is reachable only by that tenant's own identity (B-least-privilege)

**Cost.** Caps leave capacity idle when one tenant bursts, cells cost overhead because each one needs its own copy of the machinery, and per-tenant identities mean more to manage. The stronger the wall, the more it costs.

**Breaks when.** The isolation is applied at the front and not at the bottom. Every tenant is capped at 20 a second, but all of them share one database with no limit: the noisy tenant moves the harm into the shared part. An isolation is only as strong as the weakest layer that is still shared.

**Unlocks.** Nothing stands on it in the tree yet; multi-tenant designs walk through it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). It is the bulkhead of layer 6 applied to customers instead of to calls: a fault, a burst or a breach is kept inside a compartment by a limit on load, a limit on placement and a limit on access.

**Fact** (AWS, dated). F408: The fairness article frames fairness as the answer to the abrupt load increase that a single tenant usually causes, which would otherwise fail requests across all tenants. F025: Shuffle sharding gives each customer a small combination of workers, so a poison request or flood from one customer harms that combination while another customer loses at most part of its own; clients that can work around failures, for example by retrying, keep service running. F112: AWS Lambda hashes each customer to a small subset of a fixed set of queues and adds work to the least full of them (shuffle sharding), so one customer's backlog does not hold up the others.

**Story** `[label: documented]` `[src: src-saas-isolation-apn-2020]`. A September 2020 post on the AWS Partner Network blog by Tod Golding, introducing AWS's whitepaper on SaaS tenant isolation, sorts isolation into three models: silo gives each tenant its own full stack, pool shares some or all of the infrastructure, and bridge mixes the two, component by component (F892). The post names noisy neighbours as one reason to choose differently for single services (F893).

## On AWS

Pointers only: separate AWS accounts for a tenant or a group of tenants (the hardest boundary), IAM policies scoped by tenant, and the throttling features of the API front door. Look up the current guidance for multi-tenant designs in the AWS documentation.

## In numbers

DR-169: loss without a cap = 1 − capacity ÷ demand = 1 − 1,000 ÷ 1,592 = 37.2 percent; with a cap of 20 a second the demand is 812 and the loss is 0.

## Referee

BkTenantIsolation runs a shared pool tick by tick: with no cap every tenant loses 37.2 percent; with a token bucket of 20 nobody else loses until the cap passes 208; a shared database behind the caps still hurts them. Hashed cells lose 1 ÷ k of the tenants, and a cross-tenant read is refused, even with a prefix slip.
