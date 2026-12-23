<!-- V2 · 2026-12-23 08:41 CST -->
# DS-043 · Traffic routing between Regions

## The ask

Send every user to the nearest Region that is healthy, and when a Region fails, move its users to another within two minutes. The figures are invented and each is worked out.

- 20,000,000 users a day × 30 requests = 600,000,000 requests, 600,000,000 / 86,400 = 6,944 a second, and 20,833 at three times the average (B-sizing).
- The farthest users are 12,000 km from the first Region: 2 × 12,000 / 200 = 120 ms of round trip in fibre (Q02) before any work.
- Users write 500 times a second. Losing a few seconds of writes in a Region failure is accepted; losing the service is not.
- Users move to a healthy Region within 120 s of a failure.

DR-155 is the same sum as the move time: 3 checks × 10 s + a 60 s lifetime on the name = 90 s.

## Version 1: one machine

One server in one Region answers every request under one name. It works for ten users. What breaks first is distance and fate: the far users pay 120 ms on every call, and when that Region has a bad day every user is down with it.

## Then, one pressure at a time

### Step 1 · A second Region, both live

**Pressure.** One Region is one failure for 20,000,000 users, and the farthest users pay 120 ms a call.
**Block.** B-multi-region: run the whole service in two Regions, each with its own copy of the data, copied without waiting. Each user's writes go to one home Region at a time.
**Cost.** Twice the machines and a bill for the copying. The copy lags: at a 1 s lag and 500 writes a second, 500 × 1 = 500 writes vanish when a Region is lost (DR-159).
**Next.** Two Regions exist, but nothing yet knows which one is healthy.

### Step 2 · Ask each Region if it works

**Pressure.** A Region can fail in silence: no reply does not say whether it is down or slow (D02).
**Block.** B-health-check: probe each Region's front every 10 s from several places, and mark it out after 3 misses in a row, so detection takes 3 × 10 = 30 s. The probe follows a real request into the Region, but must not test a dependency that both Regions share, or one fault drops both (F205).
**Cost.** Probe traffic, and a trade: a quicker rule would drop a Region during a busy minute and move users for nothing.
**Next.** A verdict exists; users must now act on it.

### Step 3 · Answer each user with the nearest healthy Region

**Pressure.** The name still gives one answer, and under the usual hour-long lifetime a changed answer would take 3,600 s to reach everyone.
**Block.** B-global-routing on B-dns: the name answers each resolver with the Region nearest it by measured latency, skipping any that fails its checks, and the answer lives 60 s. Moving users then takes about 30 + 60 = 90 s.
**Cost.** A short lifetime means many more lookups: 1,000,000 resolvers asking once a minute is 1,000,000 / 60 = 16,667 queries a second. Some devices keep answers longer than told, so a few users stay on the dead Region past 90 s.
**Next.** Users arrive at the survivor, which must be able to take them.

### Step 4 · Room to carry the other half

**Pressure.** Two Regions each at 60 percent of capacity face 0.6 × 2 = 120 percent when one fails: the move succeeds and the survivor falls over.
**Block.** B-static-stability: each Region runs at 50 percent or less, so it already holds the whole peak. If one server takes 700 a second at its target, each Region keeps ceil(20,833 / 700) = 30 servers, 60 in all. The failover calls no create or change API, only routing on what already runs (F006).
**Cost.** Half of all capacity is idle on a normal day: 100 percent extra, paid every day.
**Next.** The last few users are those whose devices ignore the lifetime.

### Step 5 · A front door with fixed addresses

**Pressure.** If one client in ten holds old answers for an hour, then 6,944 × 0.1 = 694 requests a second keep reaching the failed Region.
**Block.** B-global-routing in its second form: give users two fixed addresses that never change and route behind them, so a move does not wait for anyone's cached answer.
**Cost.** One more service in every request's path, and the routing behind it must itself be spread over many places.
**Next.** Nothing more: no splits or queues are asked for, and because each user writes in one home Region at a time, the design avoids two Regions writing the same record at once.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| the whole service in two Regions, data copied | B-multi-region | DynamoDB global tables or Aurora Global Database |
| know which Region is healthy | B-health-check | Route 53 health checks |
| nearest healthy Region, short-lived answers | B-global-routing, B-dns | Route 53 latency-based routing |
| survivor carries the full peak | B-static-stability | EC2 Auto Scaling with a floor of 30 in each Region |
| moves that skip cached answers | B-global-routing | Global Accelerator |

When a Region fails, the checks drop it after 30 s, new answers point to the survivor, and the fixed front door moves the rest at once. The survivor, already holding 30 servers, carries 20,833 a second with no new resource. About 500 writes of the last second are lost.

## Alternatives not taken

- Active and passive, with the second Region scaled down: about half the cost, but failover must grow the standby through the control plane during the outage. It wins when a recovery time of tens of minutes is accepted.
- Both Regions take writes for the same user: no home to move, but conflicting writes need B-conflict-resolution. It wins when users roam between Regions all day.
- A long lifetime on the name and a manual switch: cheapest and calm, but a move waits an hour. It wins for an internal tool.

## The six lenses, one line each

- Operational excellence: practise the failover often, and alarm when a Region's check flaps.
- Security: the same roles, keys and network rules in both Regions, deployed from one source.
- Reliability: two Regions each at 50 percent or less, failover on routing only, no control-plane step.
- Performance efficiency: the far users drop from 120 ms to the round trip of their nearer Region.
- Cost optimization: the idle half is the price of the two-minute move; question it if the business could wait an hour.
- Sustainability: three Regions at 67 percent each would carry the same peak with less idle capacity.

## Referee

Q02Distance checks that a signal in fibre takes at least 5 microseconds a kilometre, which gives the 120 ms. D02Silence lists every way a request or reply can be lost or slow and shows that a caller waiting to a timeout cannot tell which happened, which is why a Region is dropped only after three missed probes. The move time, the query load and the 50 percent rule are proposed: sums.
