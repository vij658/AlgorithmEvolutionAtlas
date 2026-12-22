<!-- V1 · 2026-12-21 20:03 CST -->
# B-session-state · State moved out of the servers

Layer 3 · level 4 · lenses: rel · keep or derive: DERIVE

## The pressure

The stateless fleet promised that any machine could serve any user, but a logged-in user has a session: who they are, what is in the cart. Kept in one machine's memory, it ties the user to that machine and vanishes when the machine is replaced. A million active users need their sessions somewhere every machine can read.

## The block

**Picture.** Coat-check tickets. The cashier keeps nothing; the customer carries a ticket, and any cashier can fetch the coat from the shared room behind them.

**Rule.**
- session store size = active sessions × bytes per session
- each request adds one session read, so the store sees the fleet's whole request rate
- availability of a request = fleet × session store, since both are needed

**Cost.** One more read on every request, and the session store becomes a part in series with the whole fleet. It is DERIVE: it is the stateless fleet plus cache-aside, worked out in a few lines.

**Breaks when.** The session store is a single node: its loss logs out everyone at once. A fleet at 99.9 percent and a store at 99.9 percent give 99.8 percent together, worse than either alone. Test it by restarting the store under load.

**Unlocks.** No block stands on it yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). State has to live somewhere; moving it off the servers makes the servers interchangeable and makes the store critical. One million sessions of 4 KB need about 4 GB.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: ElastiCache (fast shared memory for sessions), DynamoDB (a durable key-value table for sessions that must survive a restart).

## In numbers

proposed: avail = 100*fleet*store with fleet=0.999, store=0.999 gives 99.8001 percent; size = sessions*kb/1000000 with sessions=1000000, kb=4 gives 4 GB.

## Referee

Q05Q06Availability tests the series rule: the fleet and its session store multiply.
