<!-- V7 · 2026-12-23 08:03 CST -->
# B-backpressure · Backpressure

Layer 5 · level 2 · lenses: rel · keep or derive: DERIVE

## The pressure

Producers send 150 a second and the consumers do 100. The line grows by 50 a second. After an hour it holds 180,000 messages: a new one would wait 180,000 ÷ 100 = 1,800 s, half an hour, and the oldest has waited 1,200 s (Q03). Nothing has failed and everything is useless. The line has to be able to say "full", and somebody has to listen.

## The block

**Picture.** A tap over a sink. When the sink fills, the tap must be turned down; a bigger sink only delays the overflow.

**Rule.**
- bound the buffer, by length or by age, so that "full" is a visible event and not a slow disaster
- tell the producer when it is full: refuse with a busy answer, make it wait, or have it slow down
- let consumers pull work at their own pace, so that the fast side cannot push the slow one over
- the age of the oldest message is the number to watch: it needs no rates, but here it reads only two thirds (100 ÷ 150) of the wait a new message faces
- a bound of 3,000 messages with 50 a second of surplus fills in 3,000 ÷ 50 = 60 s: the problem shows in a minute instead of in an hour, and no message then waits over 3,000 ÷ 100 = 30 s

**Cost.** The producer is refused and must do something about it: retry with backoff (B-retry-jitter), drop the work, or park it elsewhere. Someone must choose which.

**Breaks when.** The bound is so large that nobody can wait for it: 1,000,000 messages at 100 a second is 10,000 s, nearly three hours, and nothing is refused for the 20,000 s it takes to fill. Or the producer never hears the signal because it sends and forgets.

**Unlocks.** B-load-shedding.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Every buffer is finite. The design choice is where it fills and who is told. A buffer that fills somewhere nobody looks fails later and harder.

**Fact** (AWS, dated). F115: Some Amazon consumers move traffic above a customer's rate to spillover queues and move messages past a set age to a backlog queue that is worked only once the live queue has caught up. F021: Queues should be bounded or served newest first so the system does not spend work on requests whose clients have already given up. A cache that goes cold can overload what sits behind it, so warm it first or limit concurrency.

**Story** `[label: documented]` `[src: src-jacobson-1988]`. In October 1986 throughput between two Berkeley labs about 400 yards apart fell from 32 kilobits to 40 bits per second, the first of a series of congestion collapses. Jacobson and Karels argued that a connection in balance should put a new packet into the network only when an old one leaves (F521).

## On AWS

Pointers only: there is no single service for it. Use the queue's own depth and age metrics in CloudWatch, alarms on them, and limits on how many producers or how much concurrency you allow. Look up which metrics your queue publishes.

## In numbers

Surplus 150 − 100 = 50 a second. DR-136: backlog after an hour 50 × 3,600 = 180,000. DR-137: wait of a new message 180,000 ÷ 100 = 1,800 s. Age of the oldest (proposed): 50 × 3,600 ÷ 150 = 1,200 s.

## Referee

BkBackpressure runs one first come first served line of 150 arrivals a second against 100, in fixed steps and with random times, and matches the figures above: the line, the wait of a new message, the age of the oldest, and when a bound fills.
