<!-- V6 · 2026-12-22 17:00 CST -->
# B-capacity-planning · Quotas and capacity planning

Layer 8 · level 2 · lenses: ops · keep or derive: DERIVE

## The pressure

A design sized for ten times today's load can stop at a limit nobody sized: a service that allows only so many calls a second to an account, or so many resources in a Region. Money is not the problem and neither are the machines; the answer to a request is "no" because the platform says so. A limit like that is found on launch day unless someone listed it before.

## The block

**Picture.** A road with a toll booth. The road may hold ten times today's cars, but the booth lets through a fixed number a minute, and widening the booth takes a request and a wait.

**Rule.**
- headroom = limit ÷ peak load now
- time to the limit = ln(limit ÷ load now) ÷ ln(1 + growth per month); with an invented limit of 1,000 a second, a load of 80 a second and 20 percent growth a month: ln(12.5) ÷ ln(1.2) = 13.9 months
- ask for a change before the time left becomes shorter than the time a change takes, with room for the gap between two looks at the numbers; that time is unknown until you ask once, so ask once early to learn it
- plan at ten times today's load (B-sizing) and list every limit it meets, in the order it is met

**Cost.** Asking costs nothing and a higher limit usually costs only what is used. Some limits are a safety against runaway bills or loops; raise them on purpose and keep an alarm.

**Breaks when.** The plan counts one number for a limit that is per Region and per account, so a second Region starts with its own limits; or the limit sits on a call you never make yourself because a service makes it for you. A design that loops over items and calls an API once per item meets the limit sooner than its request rate suggests.

**Unlocks.** Nothing stands on it in the tree yet; B-game-day is the other way of finding a limit, by hitting it on purpose.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A limit is a constant of the machine, like a clock speed. Growth is exponential, a limit is fixed, and so the day they meet can be computed and put on a calendar.

**Fact** (AWS, dated). F020: Amazon tries first to stay ahead of load by forecasting demand and scaling early, with spare room to lose a zone. Load shedding and rate limits are the fallback for spikes that outrun scaling. Never guess a limit: look it up in the service's own list at the moment of the decision. The numbers above are invented.

**Story** `[label: documented]` `[src: src-service-quotas-blog-2019]`. On 24 June 2019 AWS introduced Service Quotas: one place to view quotas, which it had called limits, to ask for increases and to track the request, with default quotas for about 90 services at launch (F890). Its example developer checks the Lambda concurrency quota, reads usage from a graph, asks for more and sets an alarm at 80 percent of the default: the habit this block asks for (F891).

## On AWS

Pointers only: Service Quotas (see every limit and ask for a change), the quota pages of each service's documentation, and CloudWatch usage metrics for how close you are.

## In numbers

DR-163: months to the limit = ln(limit ÷ load) ÷ ln(1 + g) = ln(1,000 ÷ 80) ÷ ln(1.2) = 13.9, with an invented limit.

## Referee

BkCapacityPlanning steps a growing load month by month in exact whole numbers and checks the closed form (13.9 months), when to ask given the time a change takes plus the month between two looks, which limits a plan at ten times meets and in what order, and how a call per item brings the limit months sooner.
