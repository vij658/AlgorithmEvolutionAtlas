<!-- V4 · 2026-12-23 09:05 CST -->
# DS-095 · Scaling a web tier with least effort

## The ask

A web app runs on two fixed servers that fail under Monday morning traffic, five times the weekly average. The company wants automatic scaling with the least operational effort. The figures are invented and each is worked out.

- 400 requests a second on average; Monday from 8 to 9 a.m. it climbs to 5 × 400 = 2,000.
- One server handles about 500 a second, so two give 1,000: half the Monday peak.
- At 70 percent per server, machines needed = ⌈2,000 ÷ 350⌉ = 6 on Monday and ⌈400 ÷ 350⌉ = 2 the rest of the week (B-sizing).
- 200,000 signed-in users keep a 2 KB session each: 400 MB.
- Survive the loss of one zone; keep users signed in when a server goes.

DR-107 does the balancer sum: ⌈rate ÷ (per machine × 0.7)⌉ machines.

## Version 1: one machine

The app runs on one server, which keeps sessions in its own memory; a second server was added by hand with a DNS name for each. That carried the old traffic. What breaks on Monday is capacity, 1,000 a second against 2,000, and with it the failure mode: each server queues, slows down and times out together.

## Then, one pressure at a time

### Step 1 · One name in front of many

**Pressure.** Users are tied to whichever of two names they got; adding a third server means changing what users connect to.
**Block.** B-load-balancer: one name for all servers; the balancer sends each request to the server with the fewest in progress, and it is itself several nodes, at least one per zone.
**Cost.** One more managed part on every request, and requests of very different cost still make some servers queue.
**Next.** A new server is useless if users' sessions live on the old ones.

### Step 2 · Servers that hold nothing

**Pressure.** Sessions live in each server's memory, so a request sent to another server signs the user out, and removing a server signs out a sixth of users.
**Block.** B-stateless-fleet and B-session-state: every server is built from one image and keeps nothing; the browser holds only a session id, and a shared store with copies maps it to 400 MB of session data, one lookup of about a millisecond per request.
**Cost.** The session store becomes a dependency of every request; if it is down, nobody can sign in, so public pages must work without it.
**Next.** The balancer must know which servers can take traffic.

### Step 3 · Drop the sick, keep the rest

**Pressure.** A frozen server keeps getting its share; at 2,000 a second over 6 servers, a check every 10 s that needs 3 misses sends it 2,000 ÷ 6 × 30 = 10,000 requests it cannot serve.
**Block.** B-health-check: probe every 10 s, out after 3 misses and back after 2 passes; keep the probe shallow, asking only whether the server answers, so a slow shared database does not make every server fail at once.
**Cost.** 30 s of bad answers from a dead server before it is dropped; a too-shallow probe keeps a server that answers but returns errors.
**Next.** All servers in one zone is still one failure.

### Step 4 · Spread over three zones

**Pressure.** Four servers are needed at the Monday peak (2,000 ÷ 500); if they sit in one zone, losing it stops the app.
**Block.** B-zone-spread: servers spread evenly over three zones; to survive one, run 4 × 3 ÷ 2 = 6 at the peak, two per zone, so losing a zone leaves 4, enough at full load.
**Cost.** Two extra servers at every peak, and the session store must also span zones, or it becomes the one zone everything depends on.
**Next.** Six on Monday, three the rest of the week: someone must change the count.

### Step 5 · Let the count follow the load

**Pressure.** The load grows from 400 to 2,000 in an hour, about 2.7 percent a minute; a new server takes 4 minutes to start, by which time the load is 1.027⁴ = 1.11 times larger.
**Block.** B-autoscaling and B-capacity-floor: keep each server near 60 percent busy, a little under the 70 percent used to size the fleet, so that the 11 percent growth while a server starts still ends below 70 (60 × 1.11 = 66.6); machines wanted = machines now × measure ÷ target. Scale out quickly and in slowly, with a floor of one per zone, 3 in all (the load needs 2, but a group over three zones cannot hold fewer than 3), and a ceiling of 12; and because Monday is known, schedule six servers from 7:45.
**Cost.** The ceiling must fit the account's quotas; a slow dependency makes servers look idle, and adding servers then adds load to it.
**Next.** Nothing more: the ask is the web tier, so the database, caches and other Regions stay outside this design.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| one name in front of many servers | B-load-balancer | Application Load Balancer |
| servers that hold nothing | B-stateless-fleet, B-session-state | EC2 launch template, ElastiCache or DynamoDB for sessions |
| sick servers dropped | B-health-check | load balancer target group health checks |
| survive a zone | B-zone-spread | Auto Scaling group across three zones |
| count follows the load | B-autoscaling | EC2 Auto Scaling target tracking and a scheduled action |

If a zone fails at 8:30 on Monday, two of six servers go; four carry 2,000 a second at full load while the group starts two more in the other zones, so the hour is slow but not down.

## Alternatives not taken

- A container service that runs the app without servers to manage: even less effort, but it means repackaging the app. It wins if the app is being rebuilt anyway.
- Two much larger fixed servers: no scaling to set up, but they idle six days a week and still share one failure. It wins for a stable, small load.
- Scale on a schedule only: simple and predictable, blind to an unexpected peak. It wins when the traffic never surprises.

## The six lenses, one line each

- Operational excellence: one template and one group, changed through reviewed files.
- Security: servers in private subnets; only the balancer faces the internet.
- Reliability: three zones, shallow health checks, sessions in a store with copies.
- Performance efficiency: about 60 percent busy per server once the load passes 900 a second (3 × 500 × 0.6); below that the floor of three servers runs the quiet week at 400 ÷ 1,500 = 27 percent.
- Cost optimization: three servers most of the week, six for a few hours on Monday.
- Sustainability: idle servers are removed instead of left running.

## Referee

Q05Q06Availability checks that copies multiply unavailability only when failures are independent, which is why the servers spread over zones. The server and session sums are proposed: sums.
