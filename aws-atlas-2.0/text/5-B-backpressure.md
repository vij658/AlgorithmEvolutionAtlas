<!-- V1 · 2026-12-21 20:06 CST -->
# B-backpressure · Backpressure

Layer 5 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

Consumers handle 1,600 messages a second; producers send 2,000. The queue absorbs the difference without complaint: 400 a second, 1,440,000 an hour. After four hours a new message waits about an hour behind the backlog, and much of what is done is answering callers who stopped waiting long ago.

## The block

**Picture.** A sink with a small basin. When the basin is full the tap is turned down, instead of the floor slowly flooding.

**Rule.**
- give the buffer a bound
- when it is full, the producer is slowed, blocked or told no
- a useful bound ≤ caller timeout × service rate

**Cost.** Producers must handle "not now", and that signal has to travel back up the chain to whoever can actually slow down. Some work is refused that a bigger buffer would have done.

**Breaks when.** The bound is larger than anyone will wait. With a 30-second caller timeout and 1,600 a second of service, anything beyond 48,000 waiting is work done for nobody; a bound of 1,000,000 means a 625-second wait at the back. It also breaks when the producer cannot slow down at all, such as people pressing a button: then the pressure must end in refusing work, which is B-load-shedding.

**Unlocks.** B-load-shedding. Problem LC-1188 (a bounded blocking queue) is placed on B-queue but shows this rule in code.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). When arrivals exceed service for long, the backlog grows without bound. Only two things stop it: fewer arrivals, or more service. A bound turns the first into an explicit choice.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. The word comes from plumbing, but we have read no source on how it entered computing.

## On AWS

Pointers only: the block row names no service.

## In numbers

proposed: timeout_s=30; rate=1600; timeout_s*rate = 48,000 messages is the largest useful bound.

## Referee

Q03Little tests the wait-equals-backlog-over-rate rule used above. The R1 branch adds Q04Queue, which shows the backlog growing without bound at utilisation 1.1.
