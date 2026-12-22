<!-- V5 · 2026-12-22 11:52 CST -->
# B-resource-pool · Pool of reusable resources

Layer 1 · level 3 · lenses: cost, perf · keep or derive: DERIVE

## The pressure

A service makes 3,000 database queries a second. If each query opens a fresh connection and throws it away, the database spends its time shaking hands instead of answering. Seats, phone numbers, parking spaces and memory blocks have the same shape: there is a fixed set, and each one must be handed out, used and given back. Kept in a record store (B-record-store), the question is how many the set must hold.

## The block

**Picture.** A rack of numbered keys at a front desk. A guest takes the lowest free key and hangs it back when leaving. An empty rack means the next guest waits or is turned away.

**Rule.**
- items held at once = rate × holding time (Q03): 3,000 a second × 0.02 s = 60 connections
- size the pool for the peak rate and the slow holding time, then add a margin
- hand out from a free list or a min-heap of free ids (LC-1845, LC-0379); a returned item goes back on it
- the count of rooms needed for a list of meetings is the largest number that overlap at one moment (LC-0253)

**Cost.** Idle items still cost money or memory, and every item has a state that must be reset before the next user gets it. The pool is DERIVE: its size follows from Q03 in one line.

**Breaks when.** The holding time grows. If a slow dependency stretches each query from 0.02 s to 0.5 s, the same 3,000 a second needs 1,500 connections; a pool of 60 is empty within a moment and every caller waits. Or an item is never given back: the pool shrinks by one each time until nothing is left.

**Unlocks.** Nothing stands on it in the tree yet; LC-0253, LC-0379, LC-1603, LC-1845 and LC-2502 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A pool turns an unbounded demand into a bounded one; Little's law says where the bound must sit.

**Fact** (AWS, dated). F446: RDS Proxy keeps a pool of database connections that applications share, which avoids the memory and CPU cost of opening a new connection each time. The owner can cap the connections it opens; it queues or throttles requests it cannot serve at once, and rejects those beyond the limits. A statement with text longer than 16 KB pins the session to one connection.

**Story** `[label: documented]` `[src: src-rds-proxy-ga-2020]`. When AWS made RDS Proxy generally available in 2020, it named this block's pressure itself: applications, serverless ones above all, hold many database connections or open and close them at a high rate, and the connections eat the database's memory and compute (F990). Its answer is a shared pool: when a client goes idle, the real database connection goes back to the pool for someone else (F990).

## On AWS

Pointers only: Amazon RDS Proxy (a shared pool of database connections in front of a database) and Elastic IP addresses (a small set of addresses handed out to instances).

## In numbers

DR-032: connections = rate × ms ÷ 1,000 = 3,000 × 20 ÷ 1,000 = 60.

More drills: DR-053, DR-054.

## Referee

BkResourcePool checks that the heap gives the same lowest free id as a plain scan, and that the ids ever made equal the most meetings overlapping at one moment (LC-0253). It also shows that with 60 out on average a pool of 60 is short 47 moments in 100 and turns 1 request in 10 away, that about 85 ids keep the shortfall to 1 moment in 1,000, and that a slow 0.5 s holding turns 96 in 100 away. Q03Little checks on random traces, by two routes, that the average number inside equals the arrival rate times the average time inside; that is the sizing rule above.
