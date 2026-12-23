<!-- V8 · 2026-12-23 03:59 CST -->
# B-autoscaling · Autoscaling

Layer 2 · level 4 · lenses: perf, cost · keep or derive: DERIVE

## The pressure

Load follows the day: 2,000 requests a second at night and 6,000 at the peak. Paying for the peak all day wastes two thirds of the night. Adding machines as load rises and removing them as it falls follows the day, but it reacts after the load has moved, and a new machine needs minutes before it can serve.

## The block

**Picture.** A shop that opens extra tills when the queue grows. The extra cashier takes a few minutes to arrive, so the rule must open tills before the queue is out of the door.

**Rule.**
- target tracking: keep one measure, such as busy share per machine, near a target; machines wanted = machines now × measure ÷ target, so 10 machines at 80 percent with a target of 50 give 10 × 80 ÷ 50 = 16
- the lag is the measuring interval plus the decision plus the start-up, say 6 minutes; load growing 10 percent a minute is 1.1 to the power 6 = 1.77 times as large by then, so the target must leave room for it
- scale out quickly and in slowly, with a cooldown, so the fleet does not flap
- set a floor (at least one per zone, and enough that losing a zone still carries the quietest hour) and a ceiling (budget and quotas)

**Cost.** Lag, flapping and a bill that moves. The savings are real only if machines really are removed at night and nothing is left running for the sake of the last request.

**Breaks when.** The load jumps faster than machines start, as at the minute a sale opens; schedule capacity before it. Or the measure lies: busy share is low because machines are waiting on a slow dependency, and adding machines adds load to that dependency (Q04). Or the ceiling is a quota that was never raised (B-quota-throttle).

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A control loop with delay overshoots or lags. The delay is the start-up time, and headroom is what pays for it. Pool size follows Little's law (Q03).

**Fact** (AWS, dated). F020: Amazon tries first to stay ahead of load by forecasting demand and scaling early, with spare room to lose a zone. Load shedding and rate limits are the fallback for spikes that outrun scaling. F111: Amazon keeps shed requests out of latency metrics, records which client and operation was rejected, alarms on large rejection volume, notes that misconfigured shedding can hide CPU-based autoscaling signals, and sets zone-failover headroom with shedding in mind.

**Story** `[label: documented]` `[src: src-ec2-scaling-2009, src-vogels-scaling-2009]`. On 17 May 2009 AWS announced CloudWatch, Auto Scaling and Elastic Load Balancing together, as a public beta (F515). Vogels wrote that they gave customers the automation Amazon already used in its own retail platform (F516).

## On AWS

Pointers only: EC2 Auto Scaling and Application Auto Scaling (scaling of other services). Look up the policy types, the cooldowns, and how a new machine is counted before it is ready.

## In numbers

DR-103: machines wanted = 10 × 80 ÷ 50 = 16. DR-104: load growth over the lag = 1.1 to the power 6 = 1.77.

## Referee

Q03Little checks the rule that sizes a pool from rate and time. Q04Queue runs a one-server queue customer by customer against the formula, and also shows the counter-case of a fixed service time (Q04). BkAutoscaling steps the controller minute by minute: with a 6-minute lag and load growing 10 percent a minute, a target above 56 percent overloads the fleet. A controller that ignores machines still starting orders 520 where 120 do. A 10-minute scale-in cooldown cuts four hours of flapping from about 160 changes of direction to at most 48.
