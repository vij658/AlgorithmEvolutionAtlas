<!-- V3 · 2026-12-23 08:30 CST -->
# DS-022 · Feature flags

## The ask

Turn behaviour on for some users and off for others without a deploy, and keep working when the flag service is down. The figures are invented and each is worked out.

- 5,000 flags, each a rule of about 200 bytes: 5,000 × 200 = 1,000,000 bytes, so the whole set is 1 MB.
- 2,000 application servers take 50,000 requests a second, and each request asks about 20 flags: 50,000 × 20 = 1,000,000 flag answers a second.
- A change should reach every server within 30 seconds, and an emergency switch-off within a few seconds.
- A flag service outage must not stop a single user request (M07: the flags are a control plane for the product).

proposed: refreshes a second = servers ÷ lifetime = 2000 / 30 = 66.7 (DR-115 is the same sum, hot keys ÷ TTL).

## Version 1: one machine

One flag server holds the rules, and every application server asks it over the network before deciding what to show. What breaks first is the count: a million questions a second against one machine, each paying a round trip. And the flag server sits in series with every request (Q05): if it is up 99.9 percent of the time, so at best is the product.

## Then, one pressure at a time

### Step 1 · Keep a copy in every server

**Pressure.** A million flag questions a second cannot all cross the network to one machine.
**Block.** B-cache-aside: each server keeps the whole 1 MB set in memory and answers locally; the flag service is asked only when the copy needs renewing.
**Cost.** Servers can now hold different, older views; one user can briefly see two answers.
**Next.** The copies need a rule for how old they may get.

### Step 2 · Bound the staleness

**Pressure.** Without a lifetime a copy stays wrong forever; with 2,000 servers renewing in the same second, the service takes 2,000 requests at once.
**Block.** B-eviction-ttl: the copy lives at most 30 seconds, the promise to whoever changes a flag, and each server takes off a random few seconds, so refreshes spread to about 2,000 ÷ 30 = 66.7 a second.
**Cost.** A change takes up to 30 seconds to land. And a naive cache drops an expired entry, which brings the outage question straight back.
**Next.** Decide what a server does when the renewal fails.

### Step 3 · Keep the last good set

**Pressure.** The flag service is down for ten minutes; 2,000 servers each see their copies expire inside 30 seconds and have nothing to answer with.
**Block.** B-static-stability: a failed refresh never empties the copy. The server keeps its last set; a server that starts with none uses defaults built into its release. This is a common AWS shape (F117): the control plane writes configuration, the data plane polls and caches it and runs on the last known version when the control plane is impaired.
**Cost.** During the outage nobody can change a flag, and only an alarm on the age of the copies will say so.
**Next.** The full set travels on every refresh.

### Step 4 · Publish the set as one object

**Pressure.** 66.7 refreshes a second of the full 1 MB set is 66.7 MB a second leaving the flag service, mostly to say nothing has changed.
**Block.** B-object-storage: each new version of the set is one object with its version in the name, plus a tiny pointer to the newest. Servers read the pointer every 30 seconds and fetch the 1 MB only when it moves. Doing the same work every cycle keeps a system steady under stress (F024); the pointer keeps that work small.
**Cost.** A version written but not yet pointed at is invisible; the writer must write the set first, then the pointer.
**Next.** Thirty seconds is too slow for a switch that stops a fire.

### Step 5 · Push the urgent changes

**Pressure.** A new feature is corrupting orders; every second of the 30-second wait lets more through.
**Block.** B-pub-sub: each change publishes one small event to a topic; every server, through its own queue, fetches the new version at once. The 30-second poll stays as the backstop for a missed event.
**Cost.** Each change brings a burst of 2,000 fetches; servers add a small random delay.
**Next.** A flag change can itself break the product.

### Step 6 · Roll a flag out like a deploy

**Pressure.** Turning a broken path on for everyone at once fails 10 percent of all requests if the path fails 10 percent of the time.
**Block.** B-safe-deploy: a flag goes on for 1 percent of users first, picked by a hash of the user id so each user stays put (D08), then 10, then 100. At 1 percent the bug costs 0.01 × 0.1 = 0.1 percent of requests. Each step bakes, watches errors and switches back off on its own (F201).
**Cost.** A slower launch; every flag needs an owner and an end date, or the set grows forever.
**Next.** Nothing more of our own: the ask needs no splits, no agreement between copies and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a million answers a second | B-cache-aside | in-process copy, no service call |
| bounded staleness, spread refreshes | B-eviction-ttl | AWS AppConfig or a timer in the server |
| flag service down, product up | B-static-stability | the last fetched set in memory and on local disk (F117) |
| cheap refresh of the whole set | B-object-storage | Amazon S3 |
| emergency switch in seconds | B-pub-sub | Amazon SNS with SQS |
| rollout by share of users | B-safe-deploy | AWS AppConfig, Amazon CloudWatch alarms |

When the flag service fails, users see nothing: every server answers from its last set. The weak spot is a server that starts during the outage and runs on its built-in defaults, which must be safe.

## Alternatives not taken

- Ask the service on every request: always fresh, but a hard dependency. It wins at a few hundred requests a second.
- Flags inside the release: no service, but every change is a deploy of 2,000 servers. It wins when flags change monthly.
- Push only, no poll: a server that misses an event stays wrong. It wins nowhere alone.

## The six lenses, one line each

- Operational excellence: alarm on the oldest copy in the fleet and on flags past their end date.
- Security: only named roles change flags, and every change is recorded.
- Reliability: the product never waits for the flag service.
- Performance efficiency: every answer is a memory lookup.
- Cost optimization: a pointer read every 30 seconds instead of the full set.
- Sustainability: delete flags that have reached 100 percent.

## Referee

D08Hashing checks that a good hash spreads distinct keys evenly over buckets, which makes a 1 percent group of user ids close to 1 percent of users. Q05Q06Availability checks that parts in series multiply their availability, which caps Version 1. The refresh and traffic sums are proposed: sums.
