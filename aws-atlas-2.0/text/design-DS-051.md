<!-- V2 · 2026-12-23 08:52 CST -->
# DS-051 · Configuration push

## The ask

Deliver new settings, such as limits, feature switches and routing tables, to 5,000 servers in three zones. A change should reach every server within an hour, a bad change must reach few servers before it is caught, and servers must keep working if the delivery system itself is down. The figures are invented and each is worked out.

- 5,000 servers, a settings file of about 200 KB, about 50 changes a day.
- A bad setting that breaks half the requests on the servers that take it breaks 0.01 × 0.5 = 0.5 percent of all requests if 1 percent of servers have it, and 0.33 × 0.5 = 17 percent if one zone has it.
- Servers must never stop serving because they could not fetch settings.

DR-168 is the same sum as the second bullet: share of servers reached × failure rate of the bad setting.

## Version 1: one machine

An operator keeps the file on a laptop and copies it to each server in a loop. At about 2 s a server, 5,000 × 2 = 10,000 s, nearly 2.8 hours, during which servers disagree; a failed copy leaves some servers on the old file without anyone knowing, and a bad file reaches all 5,000 just as fast as a good one.

## Then, one pressure at a time

### Step 1 · One copy that every server reads

**Pressure.** 5,000 separate copies, made one by one from one laptop, take 2.8 hours and leave no record of who has what.
**Block.** B-object-storage: each version of the file is written once as a new object, named by its version number and never changed afterwards; servers fetch it themselves. The store keeps copies across zones (F002).
**Cost.** Every server now depends on reaching the store, and a server must know which version to fetch.
**Next.** If the store cannot be reached, what does a server do?

### Step 2 · Keep running on the last good file

**Pressure.** A server that needs the store to start or to keep serving turns a store problem into 5,000 outages.
**Block.** B-static-stability: each server keeps the last good file on its own disk and runs on it when the store is unreachable, so the push path is never in the request path (F117). Servers check a small "current version" object every 30 s, 5,000 / 30 = 167 small reads a second, whether or not anything changed (F024).
**Cost.** A server can run on a file a few minutes old during trouble, and polling costs reads every hour of every day.
**Next.** A change waits on average 15 s, at worst 30 s, to be noticed; most of all, a bad one reaches everyone in 30 s.

### Step 3 · Release a change in waves

**Pressure.** With every server polling the same pointer, a bad version reaches all 5,000 in 30 s: half of all requests fail, 17 percent from each of the three zones.
**Block.** B-safe-deploy: the pointer names which wave may take version N: first 1 server, then 1 percent, 50 servers, then one zone, 1,667 servers, then the rest. Each wave bakes for 10 minutes before the next (F200), so a change reaches everyone in about 4 × 10 = 40 minutes, inside the hour.
**Cost.** Slower changes, and for 40 minutes the fleet runs two versions at once, so every version must work beside the one before it.
**Next.** The waves only help if someone looks at each wave's numbers.

### Step 4 · See each version's effect

**Pressure.** A bad setting on 50 servers breaks 0.5 percent of requests, which hides inside normal noise unless errors are split by settings version.
**Block.** B-three-signals: each server reports the version it runs as a metric label and in every log line, so errors, latency and version can be lined up. The pipeline stops the waves and points everyone back to the last good version when the alarm fires (F201); the old object is still there, unchanged.
**Cost.** One more metric dimension, and an alarm per wave that someone must tune.
**Next.** Waves take 40 minutes; an urgent change wants seconds.

### Step 5 · Announce a change instead of waiting

**Pressure.** An urgent change, such as switching off a broken feature, waits up to 30 s for each wave's polls, and the fast path must not overload the store.
**Block.** B-pub-sub: the pipeline publishes "version N is ready for wave W", and servers in that wave fetch at once after a random delay of up to 10 s, so 5,000 servers arrive at 5,000 / 10 = 500 fetches a second. An urgent switch-off may skip the bakes and name every wave at once, which a second person must approve; it then reaches every server in about 10 s. Polling stays as the backstop: a server that missed the event catches up within 30 s.
**Cost.** Two paths to keep correct, a burst on the store with every publish, and an urgent change that skips the waves has no wave to limit it, so the second person's approval is its only guard.
**Next.** Nothing more: settings need no splits, no agreement beyond one pointer, and no second Region in this ask.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| one copy of each version | B-object-storage | S3 |
| servers survive a missing store | B-static-stability | the servers' own disks |
| changes in waves with bake time | B-safe-deploy | AWS AppConfig or CodePipeline |
| errors split by settings version | B-three-signals | CloudWatch |
| urgent changes announced | B-pub-sub | SNS or EventBridge |

When the store is unreachable for an hour, every server keeps serving on its last good file and catches up when it returns. When a bad version is published, it reaches one server, then 50, breaking 0.5 percent of requests for a few minutes before the alarm sends everyone back.

## Alternatives not taken

- Servers ask a settings service on every request: always current, but that service is in every request's path and its outage is everyone's. It wins for settings that change every second.
- Settings baked into the server image: no runtime dependency at all, but every change is a full deploy. It wins when settings change monthly.
- Push to all at once, roll back fast: simplest, but every bad change hits 100 percent of servers. It wins only in a test environment.

## The six lenses, one line each

- Operational excellence: one pointer, one version history, one dashboard of versions per wave.
- Security: only the pipeline may write the pointer; every change is reviewed and recorded.
- Reliability: last good file on disk, waves, and rollback by pointing back.
- Performance efficiency: 167 tiny reads a second keep 5,000 servers current.
- Cost optimization: a version check of a few bytes instead of the full 200 KB file every 30 s.
- Sustainability: fetch the file only when the version changed.

## Referee

Q05Q06Availability checks every up and down pattern of small systems and shows that a shared cause caps any number of copies; a settings file pushed to all three zones at once is such a cause, which is why waves exist. The poll rates, wave sizes and blast-radius figures are proposed: sums.
