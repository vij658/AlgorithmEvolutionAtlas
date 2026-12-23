<!-- V3 · 2026-12-23 08:52 CST -->
# DS-072 · Catching a bad release early

## The ask

A new release raises the error rate from 0.1 to 4 percent within a minute on the servers that get it. Design the rollout so this is caught and undone before most users notice. The figures are invented and each is worked out.

- A fleet of 300 servers taking 30,000 requests a second: 30,000 / 300 = 100 a second each.
- One bad server in one minute: 100 × 60 = 6,000 requests, 0.04 × 6,000 = 240 errors where 0.001 × 6,000 = 6 are normal.
- On the whole fleet at once: 0.04 × 30,000 = 1,200 errors a second.
- On one server of 300, the extra error across all users is 1 / 300 × 0.04 = 0.013 percent.

proposed: errors in the first minute on one server = 30000 / 300 × 60 × 0.04 = 240 against 6 normal.

## Version 1: one machine

The release is copied to every server at once and restarted. Within a minute 1,200 requests a second fail, every user notices, and undoing it means another fleet-wide copy of the old code while the errors continue.

## Then, one pressure at a time

### Step 1 · One server first

**Pressure.** A fleet-wide release exposes every user to a 4 percent error rate at once.
**Block.** B-safe-deploy: overall error is the share on the new version times its error rate. One server of 300 first, then waves of growing size, one zone at a time (F200).
**Cost.** A release takes hours to reach the whole fleet, and two versions run side by side for that time.
**Next.** The bad server must be seen among 299 good ones.

### Step 2 · See each version apart

**Pressure.** 240 errors on one server are hidden in a fleet-wide error rate that moves from 0.1 to 0.11 percent.
**Block.** B-three-signals: every request's log line and metric carries the version that served it, so error rate is graphed per version, not per fleet.
**Cost.** More metric series, one set per version, and every log line must carry the version and a request id.
**Next.** A number on a graph does not undo anything by itself.

### Step 3 · Decide from the budget

**Pressure.** A person watching a dashboard cannot be relied on to catch a problem (F204), and the decision has to come within minutes.
**Block.** B-slo-error-budget and B-alarm: with an objective of 99.9 percent, the new version burns budget at 0.04 / 0.001 = 40 times the allowed rate; an alarm on a burn rate above 10, for that version only, fires within a minute or two.
**Cost.** A version with only a little more errors, say 0.2 percent, burns at 2 and is caught by the slower alarm or the bake time, not this one.
**Next.** Once the alarm fires, the undo must be automatic.

### Step 4 · Undo by sending the old build again

**Pressure.** A person paged at night takes minutes to decide; meanwhile the bad server keeps failing 4 requests in 100.
**Block.** B-safe-deploy again: on the alarm the pipeline stops and redeploys the last known good build, not a hand-made revert (F023, F201). Between waves it waits a bake time, watching the same alarm.
**Cost.** A change that alters stored data must ship in two releases, read first and write second, or the rollback meets data it cannot read; the first release can read the new format, the second writes it, with a bake period between (F118).
**Next.** The load balancer must also stop sending to a server that is plainly broken.

### Step 5 · Health checks that do not lie

**Pressure.** A server whose new code crashes on start still answers a shallow check and keeps getting traffic.
**Block.** B-health-check and B-load-balancer: a local check that the process answers and its own disk and settings are good takes a broken server out within 30 seconds, while checks of shared dependencies stay out of it, since those would fail every server together (F205).
**Cost.** A health check never catches a server that answers wrongly but promptly; that is Step 3's job.
**Next.** Nothing more of our own: the ask needs no change to data placement, copies or Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| one server, then waves by zone | B-safe-deploy | CodeDeploy with deployment groups |
| errors per version | B-three-signals | CloudWatch metrics with a version dimension |
| burn-rate alarm | B-slo-error-budget, B-alarm | CloudWatch alarms |
| automatic rollback | B-safe-deploy | CodeDeploy rollback on alarm |
| broken servers taken out | B-health-check, B-load-balancer | Application Load Balancer health checks |

In the expected bad case, one server of 300 serves 6,000 requests in the first minute, 240 of them fail, the alarm fires and the old build returns; across the fleet, about 0.013 percent of all requests failed because of the bug, for a few minutes: 1 server in 300, 4 percent of its requests.

## Alternatives not taken

- Blue and green fleets with one switch: rollback is instant, but the switch moves all traffic at once, so a bug reaches every user before it is seen. It wins when a release must change behaviour for everyone together.
- Feature flags only, same code everywhere: turns the change off in seconds, but bugs outside the flagged code still ship fleet-wide. It wins for product changes, not runtime upgrades.

## The six lenses, one line each

- Operational excellence: every release passes the same pipeline; nobody deploys by hand.
- Security: only the pipeline's role may deploy; the rollback build is the same signed artifact that passed tests.
- Reliability: a bad release reaches one server and then one zone at most before it is undone.
- Performance efficiency: compare latency per version too, since a slower release is a bug.
- Cost optimization: rollouts need no second fleet, only time.
- Sustainability: catching a bad build early saves the work of the failed requests.

## Referee

Q05Q06Availability lists every up and down pattern and checks that a shared cause caps what any number of copies gives, which is why a fleet-wide release is a shared cause and waves are not. Q01Units checks that a rate times a time gives the count, which gives the 240 errors in a minute. The burn rate is proposed: sums.
