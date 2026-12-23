<!-- V3 · 2026-12-23 09:05 CST -->
# DS-080 · Keeping tenants apart in shared databases

## The ask

A business software service keeps data for 5,000 customers in shared databases. No customer may ever read another's rows, even when the application has a bug. Design the isolation. The figures are invented and each is worked out.

- 5,000 tenants over 20 shared databases: 5,000 / 20 = 250 tenants on each.
- A query that forgets its tenant filter on one database shows rows of 250 tenants.
- The largest tenants, 2 percent of them, 0.02 × 5,000 = 100, hold most of the data and may need their own databases.
- The rule holds against a bug, so it cannot rest on the application alone.

proposed: tenants exposed by one missing filter = 5000 / 20 = 250.

## Version 1: one machine

One database, every table with a tenant column, and the application adding "where tenant equals" to each query. It works until one query, written in a hurry, leaves the filter out; then one customer sees 4,999 others. The isolation lives in the most error-prone place.

## Then, one pressure at a time

### Step 1 · Every request knows its tenant

**Pressure.** A request that does not carry a trusted tenant id leaves each query to guess or to accept one from the user.
**Block.** B-identity-permission: every request names who, and the who includes the tenant, taken from the signed-in token, never from a field the user can edit.
**Cost.** Every service in the path must pass the tenant along, including background jobs, which have no user.
**Next.** The database must enforce it, not just receive it.

### Step 2 · The database filters, whatever the query

**Pressure.** One forgotten filter exposes 250 tenants.
**Block.** B-tenant-isolation: the database applies the tenant rule itself on every row, set from the session's tenant before any query runs, so a query without a filter returns only that tenant's rows. Limit each tenant's rate too, so one tenant's load does not harm the other 249.
**Cost.** A connection must be set to one tenant before use and reset after; a pooled connection reused without reset would carry the wrong tenant.
**Next.** The database user the application connects as can still read everything.

### Step 3 · Credentials that cannot cross

**Pressure.** If the application's database user may bypass the rule, a bug or a leaked password still reads every tenant.
**Block.** B-least-privilege: the application's role is bound by the tenant rule and cannot turn it off; only a separate, recorded support role reads across tenants.
**Cost.** Reports across tenants need their own path, with its own checks.
**Next.** Where each tenant lives must be decided and changed.

### Step 4 · Place tenants on databases

**Pressure.** 250 tenants per database is fine for most, but one large tenant can fill a database by itself.
**Block.** B-hash-partition: by default a tenant goes to a database by a hash of its id. B-shard-map: a small map overrides that for the 100 largest, each moved to its own database.
**Cost.** A map to keep consistent, and a move procedure for a tenant that outgrows its database.
**Next.** A leak of stored data, a backup or a disk, must still reveal nothing.

### Step 5 · A key per tenant

**Pressure.** A copied backup holds 250 tenants' rows in readable form.
**Block.** B-encryption-keys: each tenant's sensitive fields are encrypted with that tenant's own data key, which is itself kept encrypted (wrapped) under a master key; reading needs permission to use that tenant's key, and every use is logged.
**Cost.** A key lookup per tenant per session, cached for a few minutes; a deleted key makes that tenant's data unreadable for good, which is also how a departing customer's data is erased.
**Next.** Nothing more of our own: no Region, ordering or agreement is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a trusted tenant on every request | B-identity-permission | Amazon Cognito tokens |
| rows filtered by the database | B-tenant-isolation | PostgreSQL row-level security on Aurora |
| no role bypasses the rule | B-least-privilege | IAM database authentication |
| tenants placed and moved | B-hash-partition, B-shard-map | 20 shared Aurora clusters, a database of its own for each of the 100 largest, and a DynamoDB map table |
| a key per tenant | B-encryption-keys | AWS KMS |

If a new query ships without its filter, the database still returns only the caller's rows; if a backup leaks, each tenant's fields need that tenant's key.

## Alternatives not taken

- A separate database per tenant: the strongest wall, but 5,000 databases to run and patch. It wins for the 100 largest, which is why the map allows it.
- Filters only in the application, checked by tests: no database feature needed, but one untested query undoes it. It wins never for this ask.

## The six lenses, one line each

- Operational excellence: a test in the pipeline that runs every query as one tenant and fails on any row of another.
- Security: three walls, request, database rule and key, each enough to stop a single bug.
- Reliability: a database failure touches 250 tenants, not 5,000.
- Performance efficiency: the tenant column leads every index, so the database rule costs little.
- Cost optimization: shared databases for most tenants, dedicated ones only where size pays for them.
- Sustainability: 20 databases well used rather than 5,000 mostly idle.

## Referee

D08Hashing checks that distinct keys spread evenly over buckets while a skewed mix does not, which is why most tenants hash evenly and the largest need the map. No class checks the permission or key rules; those are cited, and the counts are proposed: sums.
