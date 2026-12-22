<!-- V5 · 2026-12-22 07:22 CST -->
# B-saga · Saga

Layer 7 · level 3 · lenses: rel · keep or derive: DERIVE

## The pressure

Book a trip: reserve a seat, reserve a room, take the payment. Three services, three stores. One transaction across all of them would hold locks in each while the others answer, which is slow, and it fails the way B-atomic-commit fails. The other way is to do the steps one after another and, if a later one fails, undo the earlier ones.

## The block

**Picture.** A recipe with a note on every line saying how to mop up if this step goes wrong. If the third step spoils, you follow the notes back, last first.

**Rule.**
- split the task into steps t1 to tn, each with a compensation c1 to cn that cancels its effect
- run the steps in order; if step k fails, run c(k−1) down to c1, last first, since each step stands on the one before it
- if step k only timed out, it may have been done (D02): run ck as well, written to do nothing when its step never ran
- every step and every compensation must be safe to repeat (D07), because each is started by a message that can arrive twice (F007)
- do the step that cannot be undone last, so that nothing after it can fail: first of five steps that each fail 1 time in 100, it goes out and is then rolled back in 3.9 percent of runs, last in none

**Cost.** You write twice as many things, and between steps the half-done state is visible to others: a seat is held and the payment is not yet taken. A saga gives up isolation to keep availability.

**Breaks when.** A compensation fails or is not repeatable: retrying it twice refunds twice. Some steps cannot be undone at all (an email that was sent); the compensation is then a new action, such as a correcting email, not a reversal.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Trade one large step that must never be seen half-done for many small steps that can each be repeated and each undone. The price is that the middle states are real.

**Fact** (AWS, dated). F007: standard SQS queues guarantee at-least-once delivery and best-effort ordering, so consumers must handle duplicate and out-of-order messages.

**Story** `[label: documented]` `[src: src-sagas-1987]`. The name comes from a 1987 report by Garcia-Molina and Salem. Its trouble was the long transaction, such as a monthly bank statement or an airline booking of several seats: locked until the end, it makes everyone else wait, yet the customer still wants all of it or none (F984). Their answer splits it into small steps that others may interleave with, each with a compensation, so a failure runs the compensations backwards. A compensation undoes the meaning, not the old state: cancel the seat, do not restore the count (F985).

## On AWS

Pointers only: AWS Step Functions (steps run in order, with retries and an error path that can lead to a compensating step) and Amazon SQS where a message starts a step. Look up how each one retries and orders work.

## In numbers

DR-160: with each step succeeding 99 times in 100, five steps all succeed with 0.99 to the power 5 = 0.951, so 4.9 percent of runs need compensation. DR-161: ten steps give 9.6 percent.

## Referee

BkSaga tries every way step k can go wrong: after a clean failure, undoing steps k−1 to 1 leaves nothing, but a timeout may hide a step that was done (D02), so ck runs too. It tries every order of undoing up to six steps that each stand on the one before: only last first leaves nothing standing on a gap. A refund that adds on every arrival is wrong in 29,880 of 100,000 sagas when 30 percent of messages come twice; one keyed by saga and step, in none. Q05Q06Availability tests the product rule behind DR-160 and DR-161; D07Idempotency tests that a repeat changes nothing when the record is stored with the effect (D07).
