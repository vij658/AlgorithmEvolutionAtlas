<!-- V8 · 2026-12-23 08:03 CST -->
# B-bulkhead · Bulkhead

Layer 6 · level 3 · lenses: rel · keep or derive: DERIVE

## The pressure

One service has 120 workers and calls three dependencies, A, B and C, at 700 calls a second each. All is well while each call takes 50 ms: 700 × 0.05 = 35 workers per dependency, 105 in all. Then B slows to 5 s a call. Calls to B each hold a worker 100 times longer, the shared pool fills with them within a moment, and calls to A and C wait for a free worker too. One slow dependency has taken everything down.

## The block

**Picture.** The watertight compartments of a ship. A breach floods one of them and the others stay dry.

**Rule.**
- give each dependency its own pool, sized by Q03 (workers = rate × time) with headroom: 40 for each of the three
- when B's 40 workers are all busy, further calls to B are refused or queued briefly in B's own pool; A's and C's workers are untouched
- the loss is bounded by the pool: about a third of the traffic fails instead of nearly all of it
- the walls must hold all the way down: a shared connection limit, memory or thread scheduler is a hole in the wall

**Cost.** Three pools of 40 reserve 120 workers where one shared pool would do with 105 on average, about 14 percent more; at the same refusal rate (54 a lane, 162 in all, against 134 shared) it is nearer 21 percent, because some capacity sits idle in each pool while the others are full.

**Breaks when.** The pools look separate and share something under them: one database connection pool, one machine, one network card. The wall exists only on the diagram. It also breaks when a request needs A, B and C all together, since then B's slowness holds back every request.

**Unlocks.** B-tenant-isolation applies the same idea to customers instead of dependencies.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Shared capacity means shared fate. Separate what can fail separately and the damage from one fault is limited to its own compartment, at a price paid every day in spare room.

**Fact** (AWS, dated). F022: A slow dependency raises the number of requests in flight, so shared threads, memory or connections can run out and break calls that never touch it. Separate limits per dependency (bulkheads) keep the rest working; timeouts and retries alone do not.

**Story** `[label: documented]` `[src: src-cell-what]`. AWS's whitepaper on cell-based architecture borrows the image of a ship's bulkheads: walls that split the hull into watertight compartments, so a single breach floods only one section (F621).

## On AWS

Pointers only: separate thread or connection pools in your own code, separate queues and worker groups per dependency, and separate functions with their own concurrency limits. Look up what each service lets you reserve per caller.

## In numbers

DR-148: per-dependency workers = rate × time = 700 × 0.05 = 35, so pools of 40 give 120 in total against 105 shared; a slow B costs one third of the calls.

## Referee

BkBulkhead simulates this service. With B at 5 s, one pool of 120 refuses 96.6 percent of every kind of call, A and C too. Three pools of 40 refuse 98.9 percent of B's calls and leave A and C at their usual 5.4 percent, so 36.6 percent of all calls fail instead of 96.6. The wall has a daily price: in a normal hour the same 120 workers refuse 5.4 percent of the calls as three pools and 1.4 as one, because 5 spare workers are under one spread of the demand in a lane (5.9) and 15 shared are 1.5 spreads (10.2). Refusing fewer than 1 call in 1,000 takes 54 per lane and 134 shared, 21 percent more workers, not 14. Q03Little checks the rate times time rule that sizes each pool. D01Failures weights every failure pattern of small fleets exactly and simulates a fleet of 1000, to show that some machine failing is the normal case (D01).
