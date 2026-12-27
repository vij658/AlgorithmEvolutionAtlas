<!-- V1 · 2026-12-27 16:23 CST -->
@@chapter plan "The plan for the whole book" yellow

This page is a plan, not a promise. It shows where the four laws of this sample sit in the whole book and what is meant to come after them. Everything marked *planned* can change, and you decide.

**The idea.** Small laws first, built from nothing but multiplication and a little patience. Then a ladder: a design that starts as one machine and grows one step at a time, where each step is added only because the step before it breaks at a number you can compute. Last come a few complete designs that use only what the reader has already met. At every step the question is the same: what do I keep in my head, and what can I derive?

**What the book will not do.** It will not ask you to memorise the names of services, their limits or their prices. Those sit on one shelf, each with its date, and the laws do not lean on them.

## Part 1: Numbers you can feel (eight laws, four in this sample)

| # | Law | In one line | Where |
|--:|---|---|---|
| 1 | Rate, time, amount | how often times how long is how many | this sample |
| 2 | Distance costs time | 100 km costs 1 ms of round trip | this sample |
| 3 | Little's law | the number inside is the arrival rate times the stay | this sample |
| 4 | Queues explode near full load | the last slice of capacity is the dearest | this sample |
| 5 | Series multiplies availability | a request that needs every part is up only when all parts are up | planned |
| 6 | Parallel copies multiply unavailability | a request that needs any one copy is down only when all copies are down | planned |
| 7 | Fan-out multiplies the tail | wait for many calls and the slow one becomes the usual one | planned |
| 8 | Serial work caps speed-up | a part that cannot be split limits what more machines can do | planned |

## Part 2: How machines that only talk behave (eight laws, planned)

Failure is normal at scale. Silence is ambiguous. There is no shared clock. Same order, same state. Quorums overlap. A partition forces a choice between consistency and availability. Retries need idempotency. Hashing spreads keys, and hot keys do not spread. Each law is a short argument you can check with a program that simulates the machines and the lost messages.

## Part 3: The ladder (twelve rungs, planned)

One box. Two tiers and an object store. A pair behind a balancer. Copies nearby. Several zones. Split the data. Precompute what readers want. Survive partial failure. Agree. Services and cells. A second Region. Run it. The first rung breaks after a few thousand users; every later rung comes in when a number computed from the laws of Part 1 says the one before it has run out.

## Part 4: Designs (six to eight, planned)

Complete designs that stand only on laws and rungs already met. A first list, which you may change: a URL shortener, an API rate limiter, a news feed, a chat service, a hot partition, a retry storm, two primaries after a network split, and serving a model under load.

## Part 5: The arithmetic of serving a language model (optional, planned)

Requests in flight, memory per request and the effect of batching, all worked out with the laws of Part 1. Whether this part teaches the content or only points to other books is decided later.

## The shelf

Eight dated facts about one cloud: regions and zones; durability is not availability; who secures what; a deny beats an allow; every call is an API with limits; you pay for what you meter; the control plane and the data plane; only documented guarantees count. Each fact carries its date, because facts go out of date and laws do not.

## Size and next pieces

About forty cards, 220 to 260 pages. The next piece would hold Laws 5 to 8 and the first four laws of Part 2. Cards that need chance experiments reuse the random-number rule of Law 3 and point to the maths shelf of the algorithms book for probability and distributions.
