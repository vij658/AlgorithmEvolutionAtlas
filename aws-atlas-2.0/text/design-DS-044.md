<!-- V2 · 2026-12-23 08:41 CST -->
# DS-044 · Safe deployment pipeline

## The ask

Sixty teams, one service each, ship about 300 deployments a day to live services. Each change must reach users in steps and roll back on its own when the numbers get worse. The figures are invented and each is worked out.

- 300 deployments over 60 services is 300 / 60 = 5 a day per service.
- One service takes 5,000 requests a second. Its objective is 99.9 percent of requests answered well over 30 days, a budget of 0.001 × 30 × 86,400 × 5,000 = 12,960,000 failed requests, or 0.001 × 43,200 = 43.2 minutes.
- A bad build that fails 10 percent of requests, sent to everyone, fails 5,000 × 0.1 = 500 a second and burns the budget 0.1 / 0.001 = 100 times too fast: gone in 30 / 100 = 0.3 days, 7.2 hours.

DR-168 is the same sum for the first step: 1 percent of traffic × a 10 percent bug = 0.1 percent of all requests.

## Version 1: one machine

One server runs the service; a deploy copies the new build onto it and restarts it. What breaks first is that every deploy is an outage for the length of the restart, and a bad build reaches all 5,000 requests a second at once.

## Then, one pressure at a time

### Step 1 · Copies in several zones

**Pressure.** Five restarts a day on one machine is five outages a day, and the ask allows 43.2 minutes a month.
**Block.** B-multi-az-service: the service runs in three zones behind one balancer, so one zone can be taken out, updated and put back while the others serve.
**Cost.** While one zone is out, the other two carry everything: three zones at 60 percent become 0.6 × 3 / 2 = 90 percent, so each must stay at 67 percent or below.
**Next.** Machines can now be updated one group at a time, but each is still set up by hand.

### Step 2 · The setup written down

**Pressure.** With 2,000 settings across the services and a slip rate of 1 in 1,000 by hand, about 2,000 × 0.001 = 2 settings are wrong at any time, and no deploy is the same twice.
**Block.** B-infra-as-code: every resource and setting lives in a reviewed file, and applying the same file twice gives the same result. A deploy is a change to a file, and the build it names never changes once built (F023).
**Cost.** The files must be tested and versioned, and a hand fix in an incident must reach the file that day or the next apply undoes it.
**Next.** Changes are repeatable; nobody yet knows whether one made things worse.

### Step 3 · See what each version does

**Pressure.** A 10 percent bug on 1 percent of traffic is 5,000 × 0.01 × 0.1 = 5 failures a second, hidden among the normal ones unless the numbers are split by version.
**Block.** B-three-signals: metrics per version and per zone say something is wrong; one log record per request, with a request id, says why (F202); traces say where. Logs are the large part: 5,000 a second × 500 bytes × 86,400 = 216 GB a day, so keep every error and sample the rest.
**Cost.** A bill for logs; a user id as a label would make one metric series into millions.
**Next.** The numbers exist; "worse" still has no definition.

### Step 4 · Define worse as budget spent

**Pressure.** Without a target, is 0.2 percent errors bad?
**Block.** B-slo-error-budget: 99.9 percent over 30 days gives 43.2 minutes of budget, and B-alarm turns it into a page: burn rate = error ratio now / 0.001. At 0.2 percent the rate is 2 and the budget lasts 15 days, a ticket; at 10 percent it is 100 and lasts 7.2 hours, a page.
**Cost.** Someone must own the objective, and a page with no action to take is a bug in the alarm.
**Next.** A machine can now recognise a bad version.

### Step 5 · Waves, bake time, automatic rollback

**Pressure.** Shipped to everyone, the bad build fails 500 requests a second, 150,000 in the five minutes an alarm needs.
**Block.** B-safe-deploy: one machine first, then 1 percent, then one zone, then the rest, each held for a 15-minute bake (F200). If the new version's alarm fires, the pipeline redeploys the last good build by itself (F201). During the five minutes on the 1 percent step the same bug fails 5,000 × 0.01 × 0.1 × 300 = 1,500 requests, a hundred times fewer.
**Cost.** Four steps of 15 minutes make each deploy an hour, so five a day take five hours of pipeline time per service.
**Next.** One kind of change still cannot be rolled back this way.

### Step 6 · Two releases for a new data shape

**Pressure.** A build that writes records in a new shape cannot be rolled back: the old build meets records it cannot read, and one problem becomes two.
**Block.** B-safe-deploy again, in two deployments: first one that can read both shapes, then one that writes the new shape, with a bake between them (F118).
**Cost.** Twice the releases for every format change, and a week or so of waiting.
**Next.** Nothing more: no splits, queues or agreement are asked for; the pipeline itself is the design.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| update one zone while the others serve | B-multi-az-service | Application Load Balancer and EC2 Auto Scaling over three zones |
| every environment built the same way | B-infra-as-code | CloudFormation or CDK |
| numbers split by version | B-three-signals | CloudWatch metrics and logs, X-Ray |
| a definition of worse | B-slo-error-budget, B-alarm | CloudWatch alarms |
| waves, bake time, automatic rollback | B-safe-deploy | CodeDeploy and CodePipeline |

When the worst expected failure happens, a bad build on the 1 percent step, the alarm fires within minutes, the pipeline puts the last good build back, and about 1,500 requests have failed out of a budget of 12,960,000.

## Alternatives not taken

- Blue and green fleets with one switch: clean rollback, but everyone moves at once. It wins when a spare fleet is cheap.
- Feature flags on one build: fast, but a flag change skips the waves. It wins for small teams.
- Weekly deploys by hand: fewer changes, each bigger. It wins when the service barely changes.

## The six lenses, one line each

- Operational excellence: every deploy is a file change, rolled back without a person.
- Security: the pipeline's role may deploy and nothing more.
- Reliability: one zone at a time, a bake per step, and rollback that is itself tested.
- Performance efficiency: the 99th percentile latency per version is an alarm too.
- Cost optimization: logs are the dearest signal, so sample successful requests.
- Sustainability: stop test environments when no pipeline is running in them.

## Referee

Q05Q06Availability checks every up and down pattern of small systems and shows that a shared cause caps the availability of any number of copies; a bad build pushed to all three zones at once is that shared cause, which is why the waves exist. The budget, burn rate and blast-radius figures are proposed: sums.
