<!-- V6 · 2026-12-22 19:16 CST -->
# B-pub-sub · Publish and subscribe

Layer 5 · level 2 · lenses: perf · keep or derive: DERIVE

## The pressure

An order is placed. Billing, shipping, email and analytics all need to hear of it. If the order service calls each one it must know them all, wait for the slowest, and change whenever a fifth arrives. Four calls that must all succeed at 99.9 percent each give 0.999 to the power 4, 99.6 percent (Q05), where one call gives 99.9.

## The block

**Picture.** A notice board with subscribers. The writer pins one notice; each subscriber takes a copy to their own tray, and a slow reader slows nobody else.

**Rule.**
- the publisher sends one event to a topic and is done
- the topic puts a copy in a queue per subscriber (B-queue), so each subscriber works at its own pace and fails on its own
- a new subscriber is added without touching the publisher
- a filter on attributes sends each subscriber only the events it cares about

**Cost.** One event becomes n deliveries, so traffic and bill grow with the number of subscribers (M06). Each subscriber gets its own at-least-once stream (F007) with duplicates. There is no order across subscribers, and it gets harder to say who depends on what.

**Breaks when.** A subscriber falls behind and its queue grows without limit (B-backpressure), or keeps failing on a message (B-dead-letter). It also breaks when the publisher assumes that publishing means the work is done; nothing is said back.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Decoupling here is about knowledge: the publisher does not know who listens. That removes calls from its critical path and so removes failures from it as well (Q05).

**Fact** (AWS, dated). F444: When an Amazon SQS queue is subscribed to an Amazon SNS topic, each message published to the topic makes SNS send a message to the queue, as a JSON document holding the published subject and message plus metadata. The guide says SNS pushes time-critical events to applications so they need not poll, and SQS decouples sender and receiver so they need not be available at the same time, with messages kept in the queue for later processing.

**Story** `[label: documented]` `[src: src-infobus-1993]`. In 1993 Oki, Pfluegl, Siegel and Skeen of Teknekron described the Information Bus for systems that run around the clock, such as trading floors and chip plants. Publishers label each object with a subject and consumers subscribe to subjects, so neither knows the other and new ones can join while it runs (F525).

## On AWS

Pointers only: Amazon SNS (a topic that fans out to queues and other targets) and Amazon EventBridge (an event bus with rules). Look up how each filters, retries and orders events.

## In numbers

DR-144: four required calls at 0.999 each = 0.999 to the power 4 = 0.996, against 0.999 for one publish.

## Referee

Q05Q06Availability checks the series product used above. BkPubSub lists every outcome of up to six required calls (four give 99.6005996 percent, one publish 99.9), counts deliveries with and without filters (25,000 against 40,000), runs a fast, a slow and a stuck subscriber side by side, and finds the later event handled first, across two subscribers, in 28 of 100 delay pairs.
