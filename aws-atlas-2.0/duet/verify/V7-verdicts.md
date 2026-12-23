<!-- V3 · 2026-12-23 14:14 CST -->
# V7: second reader for Fact rows F100 to F119 and F001 to F025

An independent second reading of 45 Fact rows written by the first source readers (S1 and S4). Each source was fetched and read on 2026-12-23; no Fact row was changed. Running: 20 of 45 rows read, in card order.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F100 | ok | none | The timeouts article picks the acceptable false-timeout rate first and then the matching downstream percentile; its in-Region example is 0.1 percent and p99.9, as the row says. |
| F101 | ok | none | The article calls single-point retry best practice for low-cost control-plane and data-plane calls and gives five layers, three tries each, 243 times the database load; the article itself words it as three retries but its sum counts three attempts, as the row does. |
| F102 | ok | none | The article describes a local token bucket that allows free retries while tokens last, then a fixed rate, and dates the SDK change to 2016. |
| F103 | ok | none | The article adds jitter to backoff, suggests it for all timers and delayed work, and gives each host a fixed jitter value for scheduled work so repeated overload shows a pattern. |
| F104 | ok | none | The idempotency article says many AWS operations model the client request identifier as ClientToken, prefers a semantically equivalent reply, and says the SDK and CLI create one when none is given and reuse it on retries. |
| F105 | ok | none | The article returns a validation error on a parameter mismatch, stores the original parameters with the identifier, records token and change all or nothing, and keeps it for a limited time (for EC2, the resource's life plus an interval, no figure). |
| F106 | ok | none | The fallback article says Amazon almost never uses fallback because it is hard to test, may itself fail and can widen an outage, and prefers a more available primary path plus caller retries. |
| F107 | ok | none | The article recommends keeping needed data local ahead of the request and gives IAM role credentials pushed to EC2 instances that stay valid for many hours (no exact figure). |
| F108 | ok | none | The article says a fallback that must exist should be exercised in production, both paths run continuously, choosing at random between two returned answers, and that this then counts as failover. |
| F109 | ok | none | The load-shedding article says servers reject excess work so accepted requests stay fast, and treats load-balancer pings as the most important request so a browning-out fleet is not shrunk. |
| F110 | ok | none | The article defines goodput as throughput handled without errors and fast enough to use, tests well past the breaking point, and aims for goodput that stays flat as offered load rises. |
| F111 | ok | none | The article keeps shed requests out of latency metrics, records the rejected client and operation, alarms on large rejections, says misconfigured shedding can starve CPU-based scaling of a signal, and that zone-failure limits must allow for shedding. |
| F112 | ok | none | The queue-backlog article says Lambda hashes each customer to a few of a fixed set of queues and writes to the one with the fewest messages; it gives no queue counts, and the row gives none. |
| F113 | weak | the first-attempt age as an early warning is one team's metric, not all Amazon teams' | The article tracks message age generally and alarms on dead-letter queues, but names AgeOfFirstAttempt as an AWS IoT metric; the heartbeat and visibility-timeout part matches. |
| F114 | ok | none | The 2019 article says FIFO polls only the newest 20,000 unprocessed messages, so groups with fresh messages can starve; the row dates the figure and points to F706 for today's number. The article speaks of a subset of groups, the row of one group: same meaning. |
| F115 | ok | none | The article describes moving traffic above a customer's rate to a spillover queue and moving old messages to a backlog queue worked only once the live queue has caught up. |
| F116 | ok | none | The smaller-service article says the data plane is frequently 100 or more times the size of its control plane (1,000 or more in extreme cases) and has the control plane push to the data plane. |
| F117 | ok | none | The article gives the S3 write, poll and cache pattern with static stability on the last known configuration, and its three limits: large changing configuration, propagation in seconds, and not working in all cases. |
| F118 | ok | none | The rollback article prepares for rollback before every deployment, checks compatibility at each revision, and uses prepare then activate with a bake period of usually a few days. |
| F119 | ok | none | The article tests in multi-zone test environments: deploy to about half the fleet, complete, roll back, and pass only with no errors in any stage. |

counts: ok 19, weak 1, wrong 0, unread 0
