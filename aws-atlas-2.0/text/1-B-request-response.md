<!-- V7 · 2026-12-23 08:03 CST -->
# B-request-response · Request and response

Layer 1 · level 1 · lenses: perf · keep or derive: KEEP

## The pressure

One program on one machine needs something from another program on another machine. It sends a message and waits. Almost everything later in this book is made of that exchange, and it has an ugly property: when no answer comes, the caller cannot tell what happened. The work may be done, half done, never started, or still running. Before building anything on top, this block says what the caller really knows.

## The block

**Picture.** Post a letter and wait for the reply. A silent mailbox means the letter was lost, or it was read and the reply was lost, or the reader is still writing. Waiting longer does not tell you which.

**Rule.**
- time for one exchange = round trip + time to do the work, and the round trip is at least d ÷ 100 ms for d kilometres one way
- four things can happen: it worked, the request was lost, it ran but the reply was lost, it is still running
- the caller sees an answer in one of the four and silence in the other three
- so every wait needs a deadline, and every deadline needs a plan for the silence that follows

**Cost.** Each exchange costs at least the round trip, even if the work takes no time. At d = 4,000 km that is 40 ms, so 25 exchanges one after another take at least 1,000 ms.

**Breaks when.** The caller reads silence as "it did not happen". A call that usually takes 100 ms and takes 2.1 s one time in a hundred, with a deadline of 2 s and a blind retry, runs the work twice on 1 call in 100. For a payment that is a double charge.

**Unlocks.** B-worker-pool stands on it, and so do B-load-balancer and B-dns on layer 2: a balancer routes requests, and a name lookup is itself a request and a response. The plans for silence are B-timeout and B-retry-jitter on layer 6, and the idea that makes a retry safe is on layer 5 in B-idempotent-consumer.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Over a network that can lose or delay messages, a deadline turns silence into a decision, not into knowledge. With four outcomes and one visible, silence leaves three possibilities open, and no amount of cleverness on the caller's side removes them.

**Fact** (AWS, dated). F207: One request and its reply pass through eight steps that can each fail on their own; when no reply arrives, the caller cannot tell whether the work was done, not done, or received and not processed.

**Story** `[label: documented]` `[src: src-birrell-rpc-1984]`. In 1984 Birrell and Nelson at Xerox PARC described remote procedure call, built to make talking to another machine almost as easy as a local call (F500). Generated helper code packed the call into packets, and a runtime on each machine retransmitted and acknowledged them (F501).

## On AWS

Pointers only: Elastic Load Balancing (spreads callers over many answerers), the timeout and retry settings of the AWS SDKs (read the current defaults in the SDK documentation, not here), CloudWatch latency metrics (the median and the slow tail).

## In numbers

DR-004: a round trip over 4,000 km cannot take less than 4,000 ÷ 100 = 40 ms; the checker recomputes it.

## Referee

Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). Q02Distance sends packets over fibre links in an event simulation and checks that no round trip beats the distance floor (Q02). D02Silence lists every world of a lossy call (request lost or slow, callee crashing, reply lost) and checks that a caller who hears nothing cannot tell them apart (D02). BkRequestResponse plays 24 worlds at a deadline (12 request lost, 4 lost reply, 4 still running, 4 worked): a blind retry runs the work twice in 8 of the 20 silent worlds, and on 1 call in 100 when 1 in 100 is slow; a keyed retry never.
