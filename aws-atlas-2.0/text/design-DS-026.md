<!-- V4 · 2026-12-23 08:19 CST -->
# DS-026 · Distributed lock service

## The ask

Let exactly one worker at a time do a given job, such as running the nightly bill for one customer, even when a worker pauses or crashes while it holds the lock. The figures are invented and each is worked out.

- 5,000 locks in use by 10,000 workers; about 200 new locks are taken a second.
- A lock lasts 10 seconds unless renewed, and holders renew every 3 seconds: 5,000 ÷ 3 = 1,667 renewals a second.
- A worker can freeze for 15 seconds, during a long pause of its runtime or a stalled virtual machine.
- The service must survive the loss of any two of its machines and must never let two workers act as holders.

DR-158: seconds past its lease when the frozen holder wakes = pause − lease = 15 − 10 = 5, and it still believes it holds the lock.

## Version 1: one machine

One server keeps a table in memory: lock name, holder. A worker asks for a lock, gets it if the row is empty, and deletes the row when it is done. What breaks first is a crash of a worker: it never deletes its row, and the job is locked forever. Right behind it, the server is one machine, so its crash loses every lock or blocks every job.

## Then, one pressure at a time

### Step 1 · Locks that run out

**Pressure.** A crashed holder never gives its lock back; with 10,000 workers, crashes happen every day (D01).
**Block.** B-timeout: a lock is granted for 10 seconds, not forever. The holder renews every 3 seconds; a holder that stops renewing loses the lock after 10 seconds and another worker may take it. The holder measures the time on its own clock, counting from when it asked, and stops 2 seconds early to allow for drift (F400, F530).
**Cost.** The service cannot tell a crashed holder from a slow one (D02), so a frozen holder will be presumed dead while it is alive.
**Next.** That frozen holder will wake up.

### Step 2 · A number that rises with every grant

**Pressure.** A holder freezes for 15 seconds on a 10-second lock. A second worker takes the lock at second 10; the first wakes at second 15 and writes, still sure it holds it: 5 seconds of two holders.
**Block.** B-lease-fencing with B-conditional-write: every grant carries a token one higher than the last, 41 and then 42. Every write to the protected data carries the token, and the data store keeps the highest token it has seen and refuses anything lower. The woken worker's write with 41 is refused. The Chubby paper describes exactly this late write, and fencing as its guard (F532).
**Cost.** The protected store must check tokens; a plain file share or an outside service that cannot check makes the lock only a hint (F401).
**Next.** The lock table itself still lives on one machine.

### Step 3 · Copies of the lock table that agree

**Pressure.** One server's crash loses all 5,000 locks; worse, a server restored from a stale copy could grant token 41 a second time.
**Block.** B-replicated-log: five servers, each grant and each release a command in one log; a command counts only once three of five have stored it (DR-045 is the same sum: floor(5 ÷ 2) + 1 = 3). Losing any two leaves three, which is still a majority, so the service goes on and no grant is forgotten.
**Cost.** Every grant now waits for the two fastest of four followers, about a millisecond inside a Region, and five machines run where one did.
**Next.** Someone must decide the order of the log.

### Step 4 · One leader at a time for the table

**Pressure.** Two servers that both append grants would hand the same lock to two workers.
**Block.** B-leader-election: one server leads and orders the log; a follower that hears nothing for its timeout starts a new term and asks for votes, and only a candidate with three votes leads. Timeouts are randomised so two followers rarely stand at once (F307). Five voters, never four, since four tolerate only one failure.
**Cost.** During an election, a second or two, no lock is granted; renewals wait and must not give up early.
**Next.** Nothing more of our own: the ask has no splits, since 5,000 locks and 1,667 renewals a second fit one group, and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| crashed holders free their locks | B-timeout | a lease column with an expiry time |
| a woken holder cannot write | B-lease-fencing, B-conditional-write | DynamoDB condition expressions on the token |
| no lock forgotten after two losses | B-replicated-log | DynamoDB, which keeps copies in several zones (F317) |
| one order of grants | B-leader-election | managed inside the store (F317) |

When two servers of five fail, three remain and grants continue. When a holder freezes, its lock passes to another worker after 10 seconds, and the frozen worker's late writes are refused by token. The weak spot is any side effect the token cannot reach, such as an email.

## Alternatives not taken

- A lock row in the relational database the jobs already use: no new service, but that database becomes the lock's single point. It wins when the jobs touch only that database anyway.
- Make every job idempotent and allow two runners: no lock at all, some wasted work (F403). It wins when a double run is harmless.
- Longer leases, 60 seconds: fewer renewals, but a crashed holder blocks its job for a minute. It wins for long, rare jobs.

## The six lenses, one line each

- Operational excellence: alarm on renewals that arrive late and on refused tokens, which show pauses.
- Security: only the job's own role may take its lock, and grants are recorded.
- Reliability: five copies, a majority to commit, and tokens that make two holders harmless.
- Performance efficiency: 1,667 renewals a second fit one group; no splitting needed.
- Cost optimization: use the managed store's conditional write instead of running five servers.
- Sustainability: short leases mean no job sits locked by a dead worker.

## Referee

D05Quorum checks that any write set and read set overlap when r + w is more than n, which is why two majorities of five always share a server. D02Silence checks that a caller cannot tell a lost request from a slow one, the reason the lease must run out and the token must exist. The renewal rate is a proposed: sum.
