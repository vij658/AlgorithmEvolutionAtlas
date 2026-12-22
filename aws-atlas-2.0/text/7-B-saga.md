<!-- V1 · 2026-12-21 20:07 CST -->
# B-saga · Saga

Layer 7 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

An atomic commit holds locks on every participant until all agree, and it cannot span services that each own their data. An order that reserves stock, charges a card, books a courier and sends an email may take minutes and cross four teams; nobody will hold a lock that long.

## The block

**Picture.** A travel booking done step by step: flight, hotel, car. If the car fails, cancel the hotel, then the flight, in reverse.

**Rule.**
- a long task is a list of steps, each with an undo (a compensation)
- run steps in order; on failure, run the undos of the finished steps in reverse
- every step and every undo must be safe to repeat (D07), because the runner retries

**Cost.** In between, others can see a half-done task: stock reserved but not paid. An undo is not a rollback: an email sent cannot be unsent, only followed by another.

**Breaks when.** An undo can fail or is missing. With 4 steps at 99.9 percent success each, 1 − 0.999^4 = 0.4 percent of tasks need undoing; at 10,000 orders a day that is about 40 a day, and each one with a failing undo needs a person.

**Unlocks.** none placed yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Retries are the only answer to silence, so each step must be idempotent (D07); a queue (layer 5) carries the steps and an idempotent consumer applies each once.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. The paper that named the pattern is not yet read; no origin is claimed.

## On AWS

Pointers only: Step Functions (a state machine with retries and catch paths for undos), SQS and EventBridge (carry steps between services), DynamoDB (records which steps have run).

## In numbers

proposed: steps = 4, a = 0.999, orders = 10000; orders × (1 − a^steps) = 39.9 compensations a day.

## Referee

none: cited. No class in referee/ tests D07 yet.
