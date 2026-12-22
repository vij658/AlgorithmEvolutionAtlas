<!-- V2 · 2026-12-22 00:27 CST -->
# DS-023 · API gateway

## The ask

Put one front door before forty internal services that checks who is calling, holds each caller to a limit, and sends each request to the right service. The figures are invented and each is worked out.

- 8,000 requests a second on average, 24,000 at three times the average.
- One gateway machine handles about 2,000 a second; planned at 70 percent that is 1,400.
- 40 services behind the door; the busiest is slow on bad days.
- The gateway may add 10 ms at the 99th percentile, must survive the loss of one zone, and must never let an unknown caller through.

proposed: gateway machines = ceil(24000 / (2000 × 0.7)) = ceil(17.1) = 18 (DR-107 is the same sum).

## Version 1: one machine

One proxy looks each caller up in a table, counts its calls in memory and forwards the request to the service named in the path. What breaks first is size: 24,000 a second against a machine that takes 2,000. Close behind, the proxy is one failure for all forty services.

## Then, one pressure at a time

### Step 1 · Many gateways behind one name

**Pressure.** The peak is twelve times what one machine can take, and one machine is one outage for everything.
**Block.** B-load-balancer and B-stateless-fleet: 18 identical gateway machines, spread over the zones, behind one balancer; none keeps anything between requests, so any one can be killed.
**Cost.** The caller table and the call counts can no longer live in one machine's memory.
**Next.** Each of 18 machines must now decide who a caller is without asking a shared table every time.

### Step 2 · Check identity at the door

**Pressure.** A call to an identity service for each request is 24,000 extra calls a second and a new dependency on the busiest path.
**Block.** B-identity-permission: every request names a who, an action and a resource. Callers present a signed token; the gateway checks the signature with a public key it caches, and refreshes the key every five minutes, so 18 machines make 18 ÷ 300 = 0.06 key fetches a second. The allow and deny rule is evaluated in the gateway (F004, F005).
**Cost.** A token stays valid until it expires, so a revoked caller keeps working for up to its lifetime, say 15 minutes; short lifetimes trade that risk for more token renewals.
**Next.** A known caller can still flood the door.

### Step 3 · Hold each caller to a limit

**Pressure.** One partner's bug sends 10,000 a second, nearly half the peak, and every other caller slows.
**Block.** B-quota-throttle: each caller gets a token bucket, say 100 a second with a burst of 200 (F407), and a call that finds no token is answered at once with a slow-down reply (F406). With 18 gateways, each holds a bucket of 100 ÷ 18 = 5.6 a second per caller, since the balancer spreads one caller over all of them.
**Cost.** Split buckets are only roughly fair: a caller whose calls land unevenly is refused a little early. A shared counter would be exact but adds a call per request.
**Next.** The services behind the door must not be reachable around it.

### Step 4 · Close the side doors

**Pressure.** A service with its own public address skips every check of Steps 2 and 3.
**Block.** B-network-boundary: the gateways sit in subnets that the internet can reach; the 40 services sit in private subnets with no route from outside, and their rules admit traffic only from the gateways' group.
**Cost.** Every new service must be wired in; a rule opened for a test and left open undoes the design.
**Next.** The door is now the only path, so one slow service can block it.

### Step 5 · A deadline on every forwarded call

**Pressure.** One service with 1 in 40 of the traffic, 600 a second, starts hanging. With a 30-second limit the gateways hold 600 × 30 = 18,000 open calls, enough to starve the other 39 services.
**Block.** B-timeout: each route gets a limit just above its normal slow end, say 1 second, and passes the time left to the service. The same failure now ties up 600 × 1 = 600 calls.
**Cost.** A slow but working call is cut off; the caller must retry, so writes behind the gateway must be safe to repeat (D07).
**Next.** When a caller says "it failed", someone must find out where.

### Step 6 · One request id through every hop

**Pressure.** A request crosses the gateway and up to three services; a failure report names none of them. The gateway's logs alone are 8,000 × 500 bytes × 86,400 = 345.6 GB a day.
**Block.** B-three-signals: the gateway stamps each request with an id and passes it on; metrics per route show that something is wrong, a trace shows where, and the log line with that id shows why.
**Cost.** Log storage grows with traffic; sample the successes and keep every failure.
**Next.** Nothing more of our own: the ask has no data of its own to split or copy, and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 24,000 a second, any machine answers | B-load-balancer, B-stateless-fleet | Amazon API Gateway, or an Application Load Balancer and EC2 |
| only known callers | B-identity-permission | IAM, Amazon Cognito |
| one caller cannot flood the rest | B-quota-throttle | API Gateway usage plans, AWS WAF |
| no path around the door | B-network-boundary | Amazon VPC, security groups |
| one slow service stays one problem | B-timeout | gateway integration timeouts |
| find where a request failed | B-three-signals | Amazon CloudWatch, AWS X-Ray |

When a zone fails, the balancer stops sending to its gateways and the other zones carry the load. At the average 8,000 a second the 12 machines left run at 8,000 ÷ 24,000 = 33 percent; at the 24,000 peak they run at 24,000 ÷ 24,000 = 100 percent, with no spare. Keeping the 70 percent plan through a zone loss at the peak needs 18 × 3 ÷ 2 = 27 machines; this design takes 18 and accepts that a zone lost in the peak hour leaves no room, a price the owner can choose to pay.

## Alternatives not taken

- Each service checks identity and limits itself: forty copies of the rules, each slightly different. It wins with two or three services.
- A shared counter for exact limits: one more call per request. It wins when limits are billed and must be exact.
- A proxy beside each service: checks inside the network too, at a proxy per service. It wins when services call each other more than outsiders do.

## The six lenses, one line each

- Operational excellence: alarms per route on errors, refusals and the 99th percentile.
- Security: deny by default, signed tokens, private services.
- Reliability: 18 stateless machines over the zones and a deadline on every route.
- Performance efficiency: identity checked with a cached key, no call per request.
- Cost optimization: size the fleet from the peak; sample the logs of successes.
- Sustainability: stop bad traffic at the door, not at forty services.

## Referee

Q03Little checks that the number inside a system equals the arrival rate times the time spent there, which gives the 18,000 and the 600 open calls of Step 5. D07Idempotency checks that a retried operation has one effect only when it is idempotent, the condition Step 5 puts on the services. The machine count and log volume are proposed: sums.
