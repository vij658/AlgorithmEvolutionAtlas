<!-- V1 · 2026-12-22 00:01 CST -->
# V6: second reader for the 18 outage rows OU-001 to OU-018

Each AWS post-event summary was read through the fetch tool's stored copy. No outage row was changed. Rows are in the card's order. A date is the day the event began, in the summary's own time zone.

| outage | verdict | what differs | one line on why |
|---|---|---|---|
| OU-001 | ok | nothing | Began late on 19 October 2025 Pacific time in US-EAST-1; the stale-plan race, the empty endpoint record, the lost host leases, the collapse under backlog once DNS returned, the flapping load balancer checks and both fixes (guard against wrong plans, throttle by queue size) all match. Axioms D04, M07 and Q04 fit. |
| OU-002 | weak | the lesson part about testing the cell manager on extreme shapes | Date 30 July 2024, US-EAST-1 and the chain (internal-only cell, many low-traffic shards, oversized status messages, healthy hosts marked bad, connection provisioning overloaded, CloudWatch Logs and S3 events backed up, Lambda logs lost) match; the summary says the new design was tested before rollout and promises to change the cell manager, not extreme-shape testing; load shedding is supported. The deploy itself was harmless; moving hosts in and out set it off. |
| OU-003 | ok | federated sign-in suffered through STS throttles, not directly from Lambda | Date 13 June 2023, US-EAST-1, a cell past a size never reached, the allocated-but-unused environments, the knock-on services, scaling back down and the plan to bound cells to a tested size all match; Q05 fits the dependency chain. |
| OU-004 | ok | nothing | Date 7 December 2021, US-EAST-1; the scaling trigger, the connection surge, the client back-off bug, congested devices between the two networks, retries keeping them congested, control plane APIs failing while running instances kept going, impaired monitoring and the back-off fix all match. Q04 and M07 fit. |
| OU-005 | weak | "new traffic pattern" | Date 2 September 2021 (year in the summary text), Tokyo, Direct Connect; the latent device OS bug, one layer not forwarding, automation alerting but not removing, returned devices failing again and disabling the new protocol all match, but the summary's final trigger is the new protocol meeting a very specific set of packet contents in customer traffic, and a traffic pattern was only an early guess. The lesson is the row's own reading of devices on one OS failing together; Q06 fits it. |
| OU-006 | ok | nothing | Date 25 November 2020 (year in the heading), US-EAST-1; the small capacity addition, every front-end server past the OS thread limit, failed shard-map caches, the named dependent services (ECS and EKS through EventBridge), servers brought back only a few hundred an hour and cellularization as a fix all match. Q05 fits. |

counts so far (rows OU-001 to OU-006): ok 4, weak 2, wrong 0, unread 0
