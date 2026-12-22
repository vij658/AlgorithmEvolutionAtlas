<!-- V3 · 2026-12-22 03:51 CST -->
# DS-087 · Serving a model under load

## The ask

Serve predictions from a model that needs 30 milliseconds on one accelerator, at 5,000 requests a second, with the 99th percentile under 100 milliseconds. The figures are invented and each is worked out.

- One accelerator handles one request at a time: 1 / 0.03 = 33.3 requests a second.
- In flight at 5,000 a second: 5,000 × 0.03 = 150 requests at once, so at least 150 accelerators are busy all the time (B-sizing, Q03).
- The budget is 100 ms in all, and 30 ms of it is the model itself; waiting may use at most about 70 ms.
- Bursts of 8,000 a second for a couple of seconds happen; a refused request is better than one that answers after 2 seconds.

proposed: accelerators busy = 5000 × 0.03 = 150 (Q03; DR-005 is the same sum).

## Version 1: one machine

One machine with one accelerator runs the model behind a small web server. It serves 33 requests a second, enough for a demo. What breaks first is plain capacity: 5,000 a second is 150 times what it can do, and as it nears full load its wait grows without bound (Q04).

## Then, one pressure at a time

### Step 1 · A pool behind one name

**Pressure.** 150 accelerators must be busy at once, and none may sit near full load: one server alone at 70 percent busy has a mean time of 30 / (1 − 0.7) = 100 ms, the whole budget.
**Block.** B-worker-pool and B-load-balancer: machines needed = ⌈5,000 ÷ (33.3 × 0.7)⌉ = 215; the balancer sends each request to the machine with the fewest in progress, so the pool behaves like one short shared line instead of 215 separate ones.
**Cost.** 215 accelerators at 70 percent busy: 65 are headroom that is paid for. Requests of unusual size still make some machines queue.
**Next.** 5,000 a second is the peak; the night is a fraction of it.

### Step 2 · Follow the day's curve

**Pressure.** Paying for 215 accelerators at 3 a.m. wastes most of them, but a new accelerator machine takes about 5 minutes to start; load rising 10 percent a minute is 1.1⁵ = 1.61 times larger by the time it is ready.
**Block.** B-autoscaling: keep busy share near 50 to 60 percent rather than 70, so the room covers two to three of the five minutes of growth (0.5 × 1.1³ = 0.67); scale out quickly and in slowly; a floor of two per zone.
**Cost.** The lower target costs more machines at the peak, and covering all five minutes would need a target of 70 ÷ 1.61 = 43 percent, about 350 machines, so Steps 3 and 4 meet the rest. A sudden jump faster than start-up still outruns it, and a quota on accelerators can cap the fleet.
**Next.** A burst arrives faster than any machine can start.

### Step 3 · A short line, watched by age

**Pressure.** 215 machines serve 215 / 0.03 = 7,167 a second; a 2-second burst at 8,000 leaves (8,000 − 7,167) × 2 ≈ 1,667 waiting, and the last of them waits 1,667 ÷ 7,167 = 0.23 s, already past 100 ms.
**Block.** B-queue: a short line in front of the pool absorbs small bursts; the number to watch is the age of the oldest request, not the length, and it must stay well under 70 ms.
**Cost.** A line hides overload until the age jumps; on its own it only delays the failure.
**Next.** Beyond a short line, extra requests must be turned away.

### Step 4 · Refuse at the door

**Pressure.** At 7,167 a second and 100 ms, more than 7,167 × 0.1 = 717 requests inside means someone will miss the target.
**Block.** B-load-shedding: cap the work inside at about 700; above it, answer "busy" at once, before any work is done, and refuse background or batch calls before user ones.
**Cost.** Some users get a refusal during a burst; their clients must back off instead of retrying at once, or the refusals multiply.
**Next.** Work that does get in can still outlive its caller.

### Step 5 · Stop work nobody waits for

**Pressure.** A caller gives up after 100 ms; at 5,000 a second, a slow dependency that held each request for 1 second would tie up 5,000 × 1 = 5,000 slots.
**Block.** B-timeout: every request carries its deadline; a worker that picks up a request whose deadline has passed drops it instead of running the model; calls to feature lookups get their own limits within the budget.
**Cost.** Dropped work is wasted; a limit set too tight in a quiet hour fails many requests together when load rises.
**Next.** Nothing more: the model is read-only, so no copies of data, partitions or second Region are needed for this ask.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 150 busy accelerators at 70 percent | B-worker-pool, B-load-balancer | SageMaker endpoints, or EC2 accelerator instances behind an Application Load Balancer |
| follow the daily curve | B-autoscaling | SageMaker or EC2 Auto Scaling |
| absorb short bursts | B-queue | a short in-process queue per endpoint |
| refuse past 700 in flight | B-load-shedding | admission limit in the serving code |
| stop late work | B-timeout | deadlines passed in request headers |

When one of three zones is lost, 215 machines become about 143, and 5,000 a second needs 150 busy, just past full load; shedding keeps the 99th percentile for the requests let in, while autoscaling replaces the lost machines in about five minutes.

## Alternatives not taken

- Batch several requests per accelerator call: more throughput per machine, but each request waits for its batch. It wins when the budget is seconds, not 100 ms.
- A long queue and no shedding: no refusals, but every request becomes late during a burst. It wins for offline scoring.
- Run on ordinary processors: cheaper per machine but far slower per request. It wins for small models.

## The six lenses, one line each

- Operational excellence: alarm on the 99th percentile and on the age of the oldest request.
- Security: the endpoint accepts signed callers only; inputs are size-checked before the model runs.
- Reliability: machines in at least two zones; shedding keeps the service up during bursts.
- Performance efficiency: 70 percent busy at peak, a shared line, deadlines that drop dead work.
- Cost optimization: scale in at night; commit only to the night-time floor.
- Sustainability: accelerators are released when idle; dropped late work saves energy.

## Referee

Q03Little checks that the number in a system equals arrival rate times time inside, which gives the 150 in flight and the cap of about 700. Q04Queue checks that waits explode as a server nears full load, which is why the pool runs at 70 percent. The burst sums are proposed: sums.
