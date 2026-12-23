<!-- V8 · 2026-12-23 04:26 CST -->
# B-safe-deploy · Safe deployment

Layer 8 · level 6 · lenses: ops, rel · keep or derive: KEEP

## The pressure

A fleet that spans zones survives a lost machine and does not survive a bad build that goes to every machine at once. A bug that fails 10 percent of requests is 10 percent of all traffic the moment it reaches 100 percent of the fleet. Failures of code are not independent copies of one another (Q06 does not help): every copy has the same bug.

## The block

**Picture.** A staircase with a rail. Take one step, look down, take the next. If the step is bad you are one step from the bottom, not at the top of the building.

**Rule.**
- overall error = share of traffic on the new version × error rate of the new version
- a bug that fails 10 percent of requests costs 0.01 × 0.1 = 0.1 percent of all requests at a 1 percent share, 1 percent at 10 percent, and 10 percent at 100
- roll out in steps (a small share first, then more, then all), each step held until the signals look healthy for long enough to see the bug
- roll back automatically on a signal, and keep the old version able to read what the new one wrote

**Cost.** Steps take time: four steps held for 15 minutes each is an hour. The slower rollout buys a blast radius that is a hundred times smaller on the first step.

**Breaks when.** The new version writes data the old version cannot read. A rollback then turns one problem into two, because the old code meets records in a shape it does not know. The cure is two releases: first one that can read both shapes, then one that writes the new shape.

**Unlocks.** Nothing stands on it in the tree yet; it is where B-multi-az-service and B-three-signals meet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A change is a bet on its own correctness. A rollout in steps limits what a lost bet costs, and an automatic rollback limits how long it lasts. Copies of one build fail together, so only time and traffic share can separate them.

**Fact** (AWS, dated). F200: Amazon deploys to production in waves of increasing size, and each wave starts with a one-box stage. The first two waves go to one Availability Zone or cell at a time, which limits the blast radius of a bad change. F201: Between deployment steps the pipeline waits a bake time and watches for slow-burning problems; when high-severity alarms fire it rolls back on its own to the previously deployed version, so a developer typically does not need to watch each deployment. F118: Amazon plans for rollback before every deployment and checks compatibility at each revision. One way to ship a format change is two deployments: prepare, which can read the new format, then activate, which writes it, with a bake period of usually a few days between.

**Story** `[label: documented]` `[src: src-sre-embracing-risk]`. Google's SRE book ties releases to an error budget: while budget remains they go ahead, and when failures spend it they pause while effort turns to testing (F538). That row says when to release, not how to roll out; we have not read where staged rollout began.

## On AWS

Pointers only: AWS CodeDeploy (deployment in steps with rollback on alarms) and AWS CloudFormation (changes to the infrastructure itself, with its own rollback). Look up each service's current deployment options in its documentation.

## In numbers

DR-168: overall error = share × bug rate = 0.01 × 0.1 = 0.001, that is 0.1 percent of all requests at a 1 percent share.

## Referee

BkSafeDeploy checks share times bug rate for every whole percent of traffic, the failures of a staged rollout against one release to everyone (about a hundred times fewer), how often a step held too short lets the bug through, and a format change in one release against two. Q05Q06Availability covers the independent case that this page contrasts with.
