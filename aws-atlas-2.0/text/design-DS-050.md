<!-- V2 · 2026-12-23 08:41 CST -->
# DS-050 · Presence

## The ask

Show each person which of their friends are online right now: a green dot that appears when a friend opens the app and fades when they leave. The figures are invented and each is worked out.

- 100,000,000 people use the app each day; at the peak 20,000,000 are online at once.
- Each open app sends a small "still here" signal every 30 s: 20,000,000 / 30 = 666,667 signals a second.
- A status is about 100 bytes, so 20,000,000 × 100 = 2 GB for everyone online.
- Each person goes online or offline about 10 times a day: 100,000,000 × 10 / 86,400 = 11,574 changes a second. Each person has 200 friends, about one in five online at a time.
- A friend's dot is allowed to be wrong for about a minute and a half; presence is a hint, not a promise.

DR-001 is the same sum as the change rate: users × actions / 86,400.

## Version 1: one machine

One server keeps a table of person and last signal time; a person is online if the last signal is under 90 s old. It works for a club. What breaks first is the write rate: 666,667 signals a second update one table on one machine, and every friend list then asks that same machine for 200 rows.

## Then, one pressure at a time

### Step 1 · Define online as signals that keep coming

**Pressure.** An app that crashes, loses signal or runs out of battery never says goodbye; silence is the only sign, and silence is ambiguous (D02).
**Block.** B-health-check, applied to people: the app sends a signal every 30 s and is marked offline after 3 missed signals, so 3 × 30 = 90 s. A clean sign-out says so at once.
**Cost.** The trade is speed against load: a 10 s signal would mark someone offline in 30 s but triple the load to 20,000,000 / 10 = 2,000,000 signals a second.
**Next.** A definition exists; 666,667 signals a second must land somewhere.

### Step 2 · Keep status in memory and let it expire

**Pressure.** Writing each signal to a disk-backed table, and sweeping it for stale rows, is far more work than a status deserves.
**Block.** B-session-state: status lives in a shared in-memory store keyed by person, not on the server the app is connected to. B-eviction-ttl: each entry is written with a 90 s lifetime and each signal renews it, so an entry that is not renewed disappears by itself; no sweeper runs.
**Cost.** If the store loses a node, everyone on it looks offline until their next signal, at most 30 s later. 2 GB is small, but every signal is still a write.
**Next.** The data fits in memory, but the writes do not fit one node.

### Step 3 · Split the status by person

**Pressure.** 666,667 writes a second against a memory node that handles, say, 100,000 (invented).
**Block.** B-hash-partition: hash each person's id to one of ceil(666,667 / 70,000) = 10 nodes run at 70 percent, about 66,667 signals a second each; a good hash spreads people evenly (D08).
**Cost.** A friend list of 200 now touches up to 10 nodes, and adding an 11th node moves most people at once, a short burst of false "offline".
**Next.** Status is stored; friends must learn of changes.

### Step 4 · Tell friends when a dot changes

**Pressure.** If each opened friend list asked for 200 statuses, say 50,000 list opens a second (invented) would make 50,000 × 200 = 10,000,000 lookups a second, mostly for unchanged dots.
**Block.** B-pub-sub: each change of status, online or offline, is published once; the servers that keep open connections to that person's online friends subscribe, and pass it on. A person fetches their 200 friends' statuses once, on coming online, not at every list open: half of the 11,574 changes are people coming online, 5,787 a second × 200 = 1,157,400 lookups a second. After that the pushes keep the dots current: 11,574 changes a second × about 40 online friends = 462,960 deliveries a second. Together that is 1,620,360 operations a second, about a sixth of the 10,000,000 lookups.
**Cost.** A person on a bad network flickers online and offline; announce "online" at once but "offline" only when the entry expires, so short drops never reach friends. Deliveries arrive at least once and out of order, so each carries the time of the change and an older one is ignored.
**Next.** Nothing more: presence is a hint, so the design needs no agreement, no copies beyond the store's own, and no queue that would make an old dot arrive late.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| online means signals keep coming | B-health-check | the app's own timer |
| status in memory that expires by itself | B-session-state, B-eviction-ttl | ElastiCache |
| writes spread over nodes | B-hash-partition | ElastiCache cluster mode |
| friends told of changes | B-pub-sub | ElastiCache channels, or SNS to the connection servers |

When one memory node fails, a tenth of online people vanish from it; their apps' next signals, within 30 s, write them again to the node's replacement, and their friends see a dot blink. Nothing is lost that matters, because nothing here is a record.

## Alternatives not taken

- Status in a durable database: survives every failure, but 666,667 durable writes a second for data that is out of date in 90 s anyway. It wins when "last seen" must be kept for a year.
- Friend lists poll every 30 s: no fan-out, but asking at every open already costs the 10,000,000 lookups a second above, and polling open lists adds more. It wins for a small network.
- Status kept by the connection server only: no store at all, but a friend on another server cannot see it without asking every server. It wins when everyone connects to one server.

## The six lenses, one line each

- Operational excellence: watch signals a second per node, and the share of status changes that are flickers.
- Security: a person can hide their dot, and only friends may read a status.
- Reliability: a lost node costs at most one signal interval of wrong dots, and the app reconnects on its own.
- Performance efficiency: one write per signal, no sweep, and push instead of 10,000,000 lookups a second.
- Cost optimization: the signal interval is the main lever: doubling it halves the store's load.
- Sustainability: apps in the background stop signalling and show as away.

## Referee

D02Silence lists every way a request or reply can be lost or late and shows that a caller waiting to a timeout cannot tell a crash from a slow line, which is why offline is only a guess after three silent intervals. D08Hashing checks that a good hash spreads keys evenly over buckets. The signal, change and delivery rates are proposed: sums.
