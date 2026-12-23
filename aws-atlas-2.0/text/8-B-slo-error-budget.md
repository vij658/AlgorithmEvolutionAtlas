<!-- V5 · 2026-12-23 08:03 CST -->
# B-slo-error-budget · Objectives and error budget

Layer 8 · level 2 · lenses: ops, rel · keep or derive: KEEP

## The pressure

With the three signals in hand there is now a number for how the service is doing, and an argument waiting to happen. One side wants to ship every day; the other wants nothing to break. Without a target both are guessing. A target such as 99.95 percent turns the argument into arithmetic: it says exactly how much failure is allowed, and what has been spent so far.

## The block

**Picture.** A monthly allowance. At the start of the month you hold a fixed amount of permitted failure. Bad deploys, outages and slow days all spend from it, and when it is empty the rule is to stop changing things and fix them.

**Rule.**
- error budget = 1 − objective, as a fraction of time or of requests; counted in requests, an outage at the busy hour spends it faster than the same outage at night
- objective 99.95 percent over a year allows (1 − 0.9995) × 365 × 24 × 60 = 262.8 minutes
- the same objective over 30 days allows (1 − 0.9995) × 43,200 = 21.6 minutes
- budget left = budget − failure so far; a service that needs every part of a request to be up has the product of their availabilities (Q05), so the objective cannot be better than that product

**Cost.** Every extra nine cuts the budget by 10 and costs more. An objective set above what the users need is paid for in money and in slow change.

**Breaks when.** The objective is measured where it is easy and not where the user is. A service that is up 99.99 percent of the time on its own health check but returns errors to 1 request in 100 has an availability of 99 percent for the users, and the budget is gone while the dashboard stays green.

**Unlocks.** B-alarm: an alarm is a rule about how fast the budget is being spent.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A budget is a way to price change. If failure has a fixed allowance, then each risky change can be compared with what is left, instead of with a feeling.

**Fact** (AWS, dated). F456: In CloudWatch Application Signals an SLO is a target for a service operation, measured by an SLI: a key metric paired with a threshold, such as 200 ms of latency. The attainment goal is the share of periods or requests that must meet the threshold in each interval, from hours to a year, calendar or rolling. The error budget is the breaching time, or number of bad requests, that the goal still allows; alarms can watch the burn rate, how fast it is used up.

**Story** `[label: documented]` `[src: src-sre-embracing-risk]`. The Google SRE book argues that full reliability is the wrong target, since past some point it slows features and raises cost (F537). Product sets an objective, a neutral monitor measures it, and the gap is the quarter's error budget; releases pause once failures spend it (F538).

## On AWS

Pointers only: Amazon CloudWatch (the metrics an objective is computed from, and its composite and metric-math features for a ratio of errors to requests).

## In numbers

DR-009: at 99.95 percent the year allows (1 − 0.9995) × 365 × 24 × 60 = 262.8 minutes; the checker recomputes it.

## Referee

Q05Q06Availability tests the availability arithmetic that sets the best objective a design can reach. BkSloErrorBudget keeps the budget in whole numbers, in time and in requests: on a day of hill-shaped traffic, the 21.6 minutes of budget last 11.7 minutes of total outage at the peak and 93.6 at night. It also finds the longest chain a 99.95 percent objective can carry: five parts of 99.99 percent.
