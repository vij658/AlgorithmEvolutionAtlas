<!-- V4 · 2026-12-23 08:41 CST -->
# DS-039 · Multi-tenant platform

## The ask

Run one service for thousands of customer companies, so that one noisy customer cannot slow the others and one breach cannot reach the others' data. The figures are invented and each is worked out.

- 5,000 tenants; the service can take 10,000 requests a second and normally carries 6,000.
- One tenant's runaway script sends 8,000 a second: 6,000 + 8,000 = 14,000, far over 10,000.
- Some requests are heavy reports, about 100 times the work of a normal call.
- A poison request that crashes servers must hurt a small share of tenants, and a leaked credential must expose one tenant at most.

DR-121: share hurt when one cell fails = 100 ÷ cells = 100 ÷ 10 = 10 percent.

## Version 1: one machine

One fleet and one database serve every tenant; tenant id is a column. It works for ten friendly customers. What breaks first is fairness: the runaway script drives the load to 14,000 against 10,000, queues grow without bound near full load (Q04), and all 5,000 tenants time out because of one.

## Then, one pressure at a time

### Step 1 · A limit per tenant

**Pressure.** One tenant's 8,000 a second pushes everyone past capacity.
**Block.** B-quota-throttle: each tenant has a token bucket, 200 a second with a burst of 400 (F405, F407); calls over it are refused at once with a slow-down answer. The runaway tenant now adds 200, and the load is 6,200.
**Cost.** A big tenant with a real need hits the limit; quotas must be raised per contract, and refusals counted per tenant.
**Next.** A tenant under its limit can still send the heavy calls.

### Step 2 · Separate pools for heavy work

**Pressure.** 200 report calls a second at 100 times the work are 200 × 100 = 20,000 normal calls' worth of work a second, twice the 10,000 the service can take, so they fill every worker and normal calls queue behind them.
**Block.** B-bulkhead: heavy reports run in their own pool of 40 workers, with their own queue; normal calls never wait for that pool. Services may give expensive calls a lower quota or count them as larger (F409).
**Cost.** Report users wait in their own line; the walls must hold down to the database, or a shared connection pool is a hole in the wall.
**Next.** A request that crashes servers ignores every limit.

### Step 3 · Tenants placed in cells

**Pressure.** One tenant's poison request crashes each server it reaches; as clients retry, it spreads through the whole fleet.
**Block.** B-tenant-isolation with B-hash-partition and B-cell: the service is built as 10 identical cells, each with its own servers and database, and a tenant lives in the cell given by a hash of its id (D08). A poison request takes down one cell: 10 percent of tenants. Shuffle sharding goes further (F025): give each tenant a pair of workers, picked by a hash of its id, out of a cell's ten (an assumed number): 45 different pairs in all, so any one other tenant shares its exact pair with odds of 1 in 45, and a poison request hurts only the tenants on that pair, about 500 ÷ 45 = 11 of the cell's 500 tenants (5,000 ÷ 10).
**Cost.** Ten of everything to deploy and watch, and a router in front that knows each tenant's cell; one huge tenant may need a cell of its own.
**Next.** A breach is a different kind of spread.

### Step 4 · One tenant's credentials reach one tenant

**Pressure.** A bug or a leaked key that lets code read any row exposes all 5,000 companies.
**Block.** B-least-privilege with B-encryption-keys: each request runs with a role limited to rows whose tenant id matches the caller's, enforced by the store's own access rule, not only by the application's query; and each tenant's data is encrypted under its own key, so a stolen backup or a misrouted query yields only that tenant's key's data.
**Cost.** 5,000 keys to manage and rotate, and a permission layer that every query must pass.
**Next.** A compromised server could still talk to another cell.

### Step 5 · Walls in the network

**Pressure.** An attacker on one cell's server opens connections to other cells' databases.
**Block.** B-network-boundary: each cell has its own private subnets and rule sets; a cell's database admits only that cell's servers, cells have no route to each other, and admin tools live in a separate network reached through an audited door.
**Cost.** Cross-cell work, such as global reports, must go through a deliberate API, not a database link.
**Next.** Nothing more of our own: the ask needs no agreement across cells and names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| no tenant over its share | B-quota-throttle | API Gateway usage plans |
| heavy work in its own lane | B-bulkhead | separate queues and worker pools |
| one failure, 10 percent of tenants | B-tenant-isolation, B-hash-partition | a cell per account or VPC, a routing table of tenants |
| one credential, one tenant | B-least-privilege, B-encryption-keys | IAM conditions on tenant tags, AWS KMS keys per tenant |
| no path between cells | B-network-boundary | Amazon VPC, security groups |

When a cell fails, its 500 tenants are down and the other 4,500 never notice; when one tenant floods the service, it alone is refused.

## Alternatives not taken

- A separate stack for every tenant: perfect isolation, 5,000 stacks to run. It wins for a handful of large tenants who pay for it.
- One pool with limits only: cheap, but a poison request still reaches everyone. It wins for internal tenants who are trusted.
- Isolation in the application's queries only: no extra machinery, but one missing filter leaks everything. It wins nowhere for outside customers.

## The six lenses, one line each

- Operational excellence: dashboards per cell and per tenant; deploy one cell at a time.
- Security: tenant-scoped roles, per-tenant keys and no route between cells.
- Reliability: a failure costs one cell, 10 percent, and retries stay inside it.
- Performance efficiency: heavy and light work never share a line.
- Cost optimization: cells share machines among hundreds of tenants.
- Sustainability: small tenants pack densely into shared cells.

## Referee

D08Hashing checks that a good hash spreads tenant ids evenly over the 10 cells. Q04Queue checks that waits grow without bound as load nears capacity, the failure of Version 1. The cell share and the pair odds are proposed: sums.
