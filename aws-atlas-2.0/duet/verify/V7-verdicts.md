<!-- V6 · 2026-12-23 14:17 CST -->
# V7: second reader for Fact rows F100 to F119 and F001 to F025

An independent second reading of 45 Fact rows written by the first source readers (S1 and S4). Each source was fetched and read on 2026-12-23; no Fact row was changed. Finished: all 45 rows have a verdict.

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
| F001 | ok | none | The zones page gives one or more discrete data centres with independent, redundant power, networking and connectivity, up to about 100 km apart against shared-fate events, no shared generators or cooling, designed for different substations, and deployments separated in time. |
| F002 | ok | none | The S3 durability page says S3 Standard is designed for eleven nines of durability and 99.99 percent availability over a year, most classes store across a minimum of three zones, and One Zone-IA keeps data in one zone. |
| F003 | ok | none | The shared responsibility page puts hardware, software, networking and facilities on AWS, and says the customer's part depends on the services chosen, with guest systems, applications, security group firewalls and data as examples. |
| F004 | ok | none | The evaluation-logic page says, for each pair of policy types it covers, that an explicit deny overrides the allow; it speaks of one account, which the row does not need to repeat. |
| F005 | ok | none | The deny-allow page says every request is implicitly denied by default unless a policy allows it, with the account root user named as the exception, as the row's note says. |
| F006 | ok | none | The fault-isolation page defines the control plane by its create, describe, update, delete and list APIs and the data plane by the primary work, calls data planes simpler and more reliable, and says a data-plane dependency will likely have higher availability. |
| F007 | ok | none | The SQS guide says standard queues give at-least-once delivery and best-effort order, a message may come twice or out of order, and they suit applications that can handle that. |
| F008 | ok | none | The DynamoDB page says reads are eventually consistent by default, GetItem, Query and Scan take ConsistentRead, eventual reads are half the cost of strong ones, and strong reads are not supported on global secondary indexes or streams. |
| F009 | ok | none | The pillars page names the same six pillars and shows no date, as the row's note says. |
| F010 | ok | none | The exam guide gives four domains weighted 30, 26, 24 and 20 percent in the order the row names, with 3, 2, 5 and 4 task statements, 14 in all. |
| F011 | ok | none | The post-event summaries page lists 18 summaries, the oldest from April 2011 and the newest from October 2025. |
| F012 | ok | none | The list page shows 30 distinct articles (43 entries, since some sit under more than one topic) and says nothing about whether the list is complete. |
| F013 | ok | none | The zones page says AWS operates over 100 Availability Zones within multiple Regions worldwide. |
| F014 | ok | none | The Service Quotas guide defines a quota as the most resources or operations for an account or a Region, says each service sets defaults, that adjustable quotas can be raised, and that a request may be approved, denied or partly approved. |
| F015 | weak | the row says the guide mentions jitter as an extra; the guide recommends jitter | The EC2 throttling page matches on per-account per-Region token buckets, RequestLimitExceeded, backoff with a maximum delay and tries, and fixing client errors; it lists jitter among its retry advice, not as an optional extra. |
| F016 | ok | none | The Lambda quotas page gives 1,000 concurrent executions per Region by default and says it can be increased; it also notes new accounts start lower. |
| F017 | ok | none | The page gives 15 requests per second shared across the other control-plane APIs (not per API), not increasable, with invoke, GetFunction and GetPolicy on their own rows. |
| F018 | ok | none | The pricing whitepaper says services are priced independently and on demand, that you do not pay for resources while they are not running, instances billed from launch to stop or terminate, and says nothing of kept storage. |
| F019 | ok | none | The whitepaper names compute, storage and outbound transfer as the three drivers, and says inbound and same-Region transfer between services cost nothing in most cases, with exceptions; it does not mention Regional price differences. |
| F020 | ok | none | The lunch-rush article calls forecasting and scaling ahead, with capacity to lose a zone, the primary strategy, and keeps load shedding and rate limits for spikes that scaling cannot catch. |
| F021 | ok | none | The article bounds queues or serves newest first so work is not spent on clients that gave up, and says a cold cache can overload what sits behind it, so prewarm it or limit concurrency. |
| F022 | ok | none | The dependency-isolation article uses Little's law to show a slow dependency raising work in flight until shared threads, memory or connections run out, prescribes a bulkhead per dependency, and says tuning timeouts and retries is unlikely to prevent it. |
| F023 | ok | none | The pipeline article rolls back by redeploying an earlier release that deployed well, not by changing code, and makes each artifact immutable and records the commit it was built from. |
| F024 | ok | none | The constant-work article describes the same work whatever the load or rate of change, a full configuration reprocessed every few seconds, no slowdown under stress, self-healing on the next cycle, and wasted work as the price. |
| F025 | ok | none | The shuffle-sharding article gives two of eight workers per customer and 28 shards, a poison request or flood confined to one shard, fault-tolerant clients that retry keep service running, and enough Route 53 shards that every domain can have its own. |

counts: ok 43, weak 2, wrong 0, unread 0
