<!-- V6 · 2026-12-23 14:49 CST -->
# AR-09 · Services and cells

## How we got here

At AR-08 the shards agree and every call is guarded, but all 33 shards run one release and share one set of pools. One bad release, one poison request or one noisy customer reaches every user at once. Copies give no protection against a bug, since every copy has it: a bug that fails 10 percent of requests fails 10 percent of all of them the moment it is everywhere.

## The design

The whole stack is copied into ten cells, each complete, with its own shards and queues and a tested maximum size, here 1,000,000 users. A thin router sends each user to their cell by a map, the shard map of AR-05 (**B-cell**). Inside a cell a noisy author is held by a rate cap, and a customer can be given its own small combination of workers, so that a poison request harms only that combination (**B-tenant-isolation**; F025 describes shuffle sharding).

Ten copies must be seen. Each request leaves one structured record with its id, and a trace id follows it between parts (F202): metrics say that something is wrong, traces where, logs why (**B-three-signals**). A target of 99.99 percent turns "is this bad enough?" into arithmetic, an error budget (**B-slo-error-budget**; F456 describes service objectives in CloudWatch Application Signals). An alarm pages a person when the budget burns fast, on what the user feels and not on every blip (**B-alarm**; F204: people cannot watch screens, so alarms detect). A release goes to one cell, waits until the signals look healthy, then goes to the next, and rolls back on a signal (**B-safe-deploy**; F200 describes Amazon's waves, early ones one zone or cell at a time). The ten copies come from one reviewed file, so they start identical and a hand change shows as drift (**B-infra-as-code**; F453: CloudFormation reports drift between a stack and its template).

Where teams and releases collide, the program is split into services, each owned by one team, released alone and holding its own data, so a release touches one of them. Each call between them needs the guards of AR-07, and a change across their data the saga of AR-08. The types are cell-based and services.

## The numbers

These figures are assumptions of the walk, not facts about AWS.

- One bad release reaches 100 / 10 = 10 percent of the users with ten cells (DR-325), and 100 percent with one pool.

The price of cells. Each cell holds 1,000,000 users: ceil(1,000,000 / 306,382) = 4 shards of 3 copies and ceil(1,000,000 / 69,120) = 15 program servers, 12 + 15 = 27 machines; ten cells are 270 (DR-348), against 244 in one fleet, 26 more, 10.7 percent (DR-349).

One bad release. A bug that fails 10 percent of requests, in one cell of ten, fails 0.1 × 0.1 = 1 percent of all requests. The 99.99 percent target allows an error ratio of 0.0001 (52.56 minutes a year, 4.32 in 30 days), so the burn rate is 0.01 / 0.0001 = 100 and a 30-day budget empties in 30 / 100 = 0.3 days, 7.2 hours (DR-350). In all cells at once it is 1,000, and 43.2 minutes (DR-351).

The router in series. A cell spread over zones as at AR-04 is up 0.9999947152 (DR-314); with a router up 0.99999 (invented) in front of it, the two give 0.9999947152 × 0.99999 = 0.9999847152, down 0.0000152848 × 525,600 = 8.03 minutes a year (DR-352), so the router must be more reliable than the cells.

No breaking point is stated: this rung limits the damage of a change and does not move a load limit.

## What breaks next

Q05 says a request that needs every part is up only when all of them are, so the router is in series with every cell, and cells in one Region may share a control plane or a name service underneath. The walls hold against a bad release, and not against the loss of the whole Region they stand in; at scale some part is always broken (D01). AR-10 adds a second Region and pays for it in milliseconds and in money.

## Alternatives and skips

- One big pool with strong walls inside it, while the damage of a bad release is acceptable; here cells cost 26 machines more.
- A modular monolith until the organisation, not the load, asks for the split into services.

## Referee

ArLadder checks that ten cells cap a bad release at 10 percent and that one pool leaves it at 100. It counts the users of the bad cell and the requests that fail (1 percent), replays the budget second by second (7.2 hours, 43.2 minutes), and re-adds 27 and 270 machines and the router sum of 8.03 minutes. The sums of DR-348 to DR-352 are also drills that the check recomputes, and all seven blocks have a block referee of their own.
