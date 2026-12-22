<!-- V1 · 2026-12-21 20:08 CST -->
# B-alarm · Alarms that page a person

Layer 8 · level 3 · lenses: ops · keep or derive: KEEP

## The pressure

With objectives in place, someone must know when the budget is burning, but a person woken by every spike stops trusting the pager. Alarms on causes (CPU, disk, one host) fire often and say little about users; silence on a real outage costs the whole budget.

## The block

**Picture.** A smoke detector that ignores toast but wakes the house for a fire.

**Rule.**
- page on symptoms users feel: errors and latency against the objective
- burn rate = observed error rate ÷ budgeted error rate; the budget lasts window ÷ burn rate
- page when the burn rate is high over both a short and a longer window; file a ticket for slow burns

**Cost.** Tuning per service, and a person on call who must be able to act on every page.

**Breaks when.** Thresholds ignore the budget. With an objective of 99.9 percent and a current error rate of 1 percent, the burn rate is 0.01 ÷ 0.001 = 10, and a 30-day budget is gone in 30 ÷ 10 = 3 days; an alarm set at 5 percent errors never fires while that happens.

**Unlocks.** B-game-day.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A budget spent at rate b lasts window ÷ b; that arithmetic (Q01) turns an error rate into a deadline for a person to act.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin of burn-rate alarms.

## On AWS

Pointers only: CloudWatch alarms (thresholds and composite alarms), SNS (sends the page), AWS Systems Manager Incident Manager (runs the response).

## In numbers

proposed: err = 0.01, budget = 0.001, days = 30; days ÷ (err ÷ budget) = 3 days until the budget is gone.

## Referee

none: cited. The rule is Q01 arithmetic; no class tests it yet.
