<!-- V5 · 2026-12-23 08:30 CST -->
# DS-002 · API rate limiter

## The ask

Stop any caller from exceeding an agreed request rate, even though its requests land on many servers at once. The figures are invented and each is worked out.

- Each caller may send 600 requests a minute (10 a second) with a burst of up to 100.
- 2,000 callers together send up to 5,000 requests a second at the peak, over 20 servers.
- The check adds at most 2 ms at the 99th percentile, and a refused caller is told how long to wait.
- The limiter must never be the reason the API is down.
- In two years traffic is twenty times larger: 100,000 checks a second.

proposed: a server sees more than 30 of a caller's 600 requests in a minute, each landing on one of 20 servers at random = sum over k = 31 to 600 of C(600,k) (1/20)^k (19/20)^(600-k) = 0.4516. DR-117 and DR-150 are the same kinds of sums as steps 2 and 6.

## Version 1: one machine

One server keeps a table in memory: caller, tokens, time of the last refill. A request adds the tokens earned since then, 10 a second up to the burst of 100, then takes one token or answers "slow down" with the wait. It is exact. What breaks first is not speed: the work behind the check needs 20 servers, and one caller's requests now reach all of them.

## Then, one pressure at a time

### Step 1 · Twenty servers, twenty tables

**Pressure.** A caller's requests spread over 20 servers, about one in twenty to each. Give every server the whole limit and the caller can send 20 × 600 = 12,000 a minute, twenty times the agreement. Give each its fair share, 30 a minute, and a caller who sends exactly 600 meets a server over its share almost every minute: any one server is over in about 45 of every 100 minutes (the sum in The ask), and with 20 servers one nearly always is. The caller is refused though it kept its word.
**Block.** B-stateless-fleet: any server answers any request, so no server knows a caller's total.
**Cost.** Both settings are wrong, in opposite directions.
**Next.** The count must live where every server can see it.

### Step 2 · One shared bucket

**Pressure.** The caller's total is in no single place.
**Block.** B-session-state: keep each caller's bucket in a store shared by all servers, keyed by the caller's id; every request starts with one lookup, about 1 ms inside the zone (Q02).
**Cost.** A part in every request's path: a store at 99.9 percent in series with an API at 99.99 percent gives 0.999 × 0.9999 = 0.9989 (Q05), about 9.6 hours of downtime a year.
**Next.** Twenty servers now read and write the same two numbers.

### Step 3 · Check and take in one step

**Pressure.** Two servers read "1 token left" in the same millisecond, both take it and both serve. A caller firing 20 requests at once can get all 20 through a bucket with room for 1.
**Block.** B-conditional-write: write the new count only if the version read is still current; the loser reads again, sees 0 and refuses.
**Cost.** Retries when servers collide; allow two, then refuse. A bucket at its limit adds nothing: a refused request only reads, so the writes that can collide are at most the refill rate, 10 a second.
**Next.** The bucket's arithmetic needs a clock.

### Step 4 · The rule itself

**Pressure.** A counter per fixed minute lets 600 requests through in the last second of one minute and 600 in the first second of the next: 1,200 in two seconds, twice the rate. A sliding window of 60 s every 10 s fixes that but touches six windows per request: 5,000 × 6 = 30,000 updates a second instead of 5,000.
**Block.** B-quota-throttle: two numbers per caller, tokens and the time of the last refill; refill = 10 a second × time since, capped at 100. B-time-window names the window forms this replaces.
**Cost.** The burst is allowed on purpose: 100 at once from a full bucket, then 10 a second. Servers' clocks differ (D03), but 50 ms of skew at 10 tokens a second is half a token, so their own time will do.
**Next.** The store now sees every check.

### Step 5 · Split the store by caller

**Pressure.** In two years: 100,000 checks a second. If one store node takes 30,000 a second (invented; to be measured) and is kept to 70 percent, 100,000 ÷ (0.7 × 30,000) = 4.8, so five nodes.
**Block.** B-hash-partition: place each bucket by a hash of the caller's id, so all checks of one caller reach one partition and none needs two nodes.
**Cost.** One caller is one key on one node (D08): a caller sending 20,000 a second loads that node with reads, though it writes only 10 a second.
**Next.** The store is in every request's path, so its trouble is the API's.

### Step 6 · When the store is slow or gone

**Pressure.** Normally 5,000 a second × 0.08 s of work behind each check (an invented figure) is 400 requests in flight (Q03). If lookups hang for 2 s it is 5,000 × 2 = 10,000, and the servers drown in waiting calls (Q04).
**Block.** B-timeout: the check gets 5 ms, a little above the slow end of normal; after silence we cannot know whether the update ran (D02), which costs at most one token. B-load-shedding: on a timeout use a local bucket at twice the fair share, 60 a minute; near capacity, refuse background callers first, at the front.
**Cost.** While it lasts the limit is approximate: a caller spread evenly can reach 20 × 60 = 1,200 a minute, twice the agreement.
**Next.** Nothing more: no queue, since a refused caller is told to come back, and no second Region, since the ask has none.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| any server serves any caller | B-stateless-fleet | EC2 Auto Scaling or containers behind a load balancer |
| one count for all servers | B-session-state | ElastiCache or DynamoDB |
| no double spending | B-conditional-write | DynamoDB condition expression |
| the rule itself | B-quota-throttle, B-time-window | code in the service |
| growth to 100,000 checks a second | B-hash-partition | DynamoDB partitions or cache shards |
| a sick store | B-timeout, B-load-shedding | code in the service |

When the store fails, each server uses its local bucket after one 5 ms silence and nobody is blocked. Run that switch as a drill: a path that never runs cannot be trusted.

## Alternatives not taken

- Stick each caller to one server and count there: no shared store, exact counts. It loses when a server dies, since its callers' counts vanish; it wins with two or three servers.
- A fixed counter per minute: one increment per request, but twice the rate at the minute's edge. It wins when the limit is only a rough fence.
- Refuse everything when the store is down: it protects the API but turns a limiter fault into a full outage. It wins when one excess request costs more than a refused one, as with a paid or dangerous operation.

## The six lenses, one line each

- Operational excellence: a dashboard of refusals per caller, an alarm on the check's 99th percentile above 2 ms, and a drill that turns the store off.
- Security: limit by the signed-in caller, not by network address alone; log refusals, since a spike signals abuse.
- Reliability: the store is in series (0.9989); the local fallback keeps the API up at the price of an approximate limit.
- Performance efficiency: one lookup of about 1 ms per request; a refused request skips the costly work behind it.
- Cost optimization: 2,000 buckets of 100 bytes are 200 KB; the cost is the lookups, at most 5,000 × 86,400 = 432 million a day.
- Sustainability: refusing at the front saves all the work behind it for each refused request.

## Referee

Q04Queue runs one server on seeded random arrivals and shows waits blowing up near full load (step 6). Q05Q06Availability checks every up-and-down pattern of a small system and confirms that a series multiplies availability (step 2). D03Clocks gives processes offset, drifting clocks and finds cause and effect without them, which is why step 3 orders updates by the store's version. The binomial sum, the bucket arithmetic and the node count are proposed: sums.
