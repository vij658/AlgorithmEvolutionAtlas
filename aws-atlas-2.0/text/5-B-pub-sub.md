<!-- V1 · 2026-12-21 20:05 CST -->
# B-pub-sub · Publish and subscribe

Layer 5 · level 2 · lenses: perf · keep or derive: KEEP

## The pressure

When an order is placed, billing, email and search all need to know. If the order service calls the three in a row and waits for each, all three must be up: at 99.9 percent each, the order call is up only 99.7 percent of the time. And every new team that cares means another change to the order service.

## The block

**Picture.** A noticeboard. The order service pins one notice; each team that signed up gets its own copy in its own tray and reads it when it can.

**Rule.**
- the publisher sends once; the topic gives each subscriber its own copy, usually in its own queue
- deliveries per second = events per second × subscribers

**Cost.** The publisher no longer knows who listens or whether they acted. Failures move out of sight: a subscriber can be broken for hours while publishing still succeeds. Every subscriber needs its own handling of duplicates.

**Breaks when.** The publisher needs an answer, for example a fraud check that must pass before the order is accepted; that is request and response, not publish. It also breaks on volume: 1,000 events a second to 12 subscribers is 12,000 deliveries a second to pay for and watch.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Parts in series multiply their availability. Turning three calls in series into one publish takes the subscribers out of the publisher's chain.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: SNS (topics fanning out to queues and other endpoints), EventBridge (event buses with rules that route each event).

## In numbers

DR-007: 100 × 0.999³ = 99.70 percent for three parts in series, the chain this block removes.

## Referee

Q05Q06Availability tests that availabilities in series multiply.
