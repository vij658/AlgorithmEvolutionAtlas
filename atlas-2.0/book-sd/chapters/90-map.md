<!-- V18 · 2026-12-29 04:21 CST -->
@@chapter plan "The plan for the whole book" yellow

This page is a plan, not a promise. It shows where the laws and the rungs of this sample sit in the whole book and what is meant to come after them. Everything marked *planned* can change, and you decide.

**The idea.** Small laws first, built from nothing but multiplication and a little patience. Then a ladder: a design that starts as one machine and grows one step at a time, where each step is added only because the step before it breaks at a number you can compute. Last come a few complete designs that use only what the reader has already met. At every step the question is the same: what do I keep in my head, and what can I derive?

**What the book will not do.** It will not ask you to memorise the names of services, their limits or their prices. Those sit on one shelf, each with its date, and the laws do not lean on them.

## Part 1: Numbers you can feel (eight laws, all in this sample)

| # | Law | In one line | State |
|--:|---|---|---|
| 1 | Rate, time, amount | how often times how long is how many | written |
| 2 | Distance costs time | 100 km costs 1 ms of round trip | written |
| 3 | Little's law | the number inside is the arrival rate times the stay | written |
| 4 | Queues explode near full load | the last slice of capacity is the dearest | written |
| 5 | Parts in a row multiply their uptime | a request that needs every part is up only when all parts are up | written |
| 6 | Copies side by side multiply their downtime | a request that needs any one copy is down only when all copies are down | written |
| 7 | Fan out to many, and the slowest one decides | wait for many calls and the slow one becomes the usual one | written |
| 8 | The part that cannot be split caps the speed-up | a part that cannot be split limits what more machines can do | written |

## Part 2: How machines that only talk behave (eight laws, all in this sample)

| # | Law | In one line | State |
|--:|---|---|---|
| 9 | Failure is normal at scale | with enough parts, something fails every day | written |
| 10 | Silence is ambiguous | no answer cannot tell a lost request, a dead machine, a lost reply and a late reply apart | written |
| 11 | There is no shared clock | a stamp from one machine says little about the order of events on another | written |
| 12 | Same order, same state | copies that apply the same commands in the same order end equal | written |
| 13 | Quorums overlap | any two majorities of one group share a machine | written |
| 14 | A partition forces a choice | during a split, answer and risk disagreement, or refuse and stay consistent | written |
| 15 | Retries need idempotency | a request that may arrive twice must be safe to run twice | written |
| 16 | Hashing spreads keys, and hot keys do not spread | a good hash evens out many keys, but not one popular key | written |

Each law is a short argument you can check with a program that simulates the machines and the lost messages, or the keys and the requests that a hash sends to them.

## Part 3: The ladder (twelve rungs, all written)

A design that starts as one machine and grows one rung at a time. The first rung breaks after a few thousand users; every later rung comes in when a number computed from the laws of Parts 1 and 2 says that the one before it has run out, and the last rung runs the finished design: its bill, its limits and its recovery.

| # | Rung | It breaks because of | State |
| --- | --- | --- | --- |
| 1 | One box | disk: it fills in a year at 3,645 daily users | written |
| 2 | Two tiers and an object store | uptime: three parts in a row, from 10,000 daily users | written |
| 3 | A pair behind a balancer | load: the one database cannot be copied, at 183,829 daily users | written |
| 4 | Copies nearby | uptime: copies in one place share their fate, from 500,000 daily users | written |
| 5 | Several zones | data: the rows fill the disk of the primary, at 1,685,985 daily users | written |
| 6 | Split the data | the tail: a feed load asks every shard, and a third shard breaks the target, at 3,371,970 daily users | written |
| 7 | Precompute what readers want | failure: ten million daily users take 211 machines, and something fails every 4.74 days | written |
| 8 | Survive partial failure | agreement: a shard changes its primary every 30.3 days, and the copies must agree on who leads | written |
| 9 | Agree on one history | change: one bad release, one poison request or one noisy customer reaches all 33 shards at once | written |
| 10 | Services and cells | distance, and the loss of a whole place: a user 8,000 km away pays at least 80 ms there and back, and one Region is one place that can be lost | written |
| 11 | A second Region | cost, limits and practice: 540 machines run every hour of the month, each Region has limits of its own, and a recovery that has never been tried is right only on paper | written |
| 12 | Run it | none: the ladder stops here, and what is left stands beside it, in the designs of Part 4 | written |

## Part 4: Designs (six to eight, planned)

Complete designs that stand only on laws and rungs already met. A first list, which you may change: a URL shortener, an API rate limiter, a news feed, a chat service, a hot partition, a retry storm, two primaries after a network split, and serving a model under load.

## Part 5: The arithmetic of serving a language model (optional, planned)

Requests in flight, memory per request and the effect of batching, all worked out with the laws of Part 1. Whether this part teaches the content or only points to other books is decided later.

## The shelf

Eight dated facts about one cloud: regions and zones; durability is not availability; who secures what; a deny beats an allow; every call is an API with limits; you pay for what you meter; the control plane and the data plane; only documented guarantees count. Each fact carries its date, because facts go out of date and laws do not.

## Size and next pieces

About forty cards. This piece holds twenty-eight of them: the eight laws of Part 1, the eight laws of Part 2 and the twelve rungs of the ladder. The next pieces would hold the designs of Part 4. Cards that need chance experiments reuse the random-number rule of Law 3 and point to the maths shelf of the algorithms book for probability and distributions.
