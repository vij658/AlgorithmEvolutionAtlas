<!-- V1 · 2026-12-21 20:08 CST -->
# B-slo-error-budget · Objectives and error budget

Layer 8 · level 2 · lenses: ops, rel · keep or derive: KEEP

## The pressure

The three signals show everything and decide nothing. A team that sees 0.05 percent errors cannot tell whether to stop and fix or to keep shipping, and every change carries some risk. Without a number agreed in advance, each argument starts from nothing.

## The block

**Picture.** A monthly allowance. The service may fail a set amount; the team spends it on deploys and experiments, and saves it when it runs low.

**Rule.**
- objective: the share of good events over a window, for example 99.9 percent of requests in 30 days
- error budget = (1 − objective) × events in the window
- when the budget is spent, change slows until it recovers

**Cost.** Choosing what counts as a good event is work, and an objective too tight freezes every change.

**Breaks when.** The objective is set without measuring. At 99.9 percent over 30 days the budget is 0.001 × 43,200 = 43.2 minutes; a single 45-minute outage spends all of it and more.

**Unlocks.** B-alarm.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Every part in series lowers the whole (Q05), so an objective for a service caps what each part may spend. The budget turns a percentage into minutes or requests a team can count.

**Fact** (AWS, dated). The Well-Architected Framework names six pillars, among them reliability and operational excellence, F009, as of 2026-12-21.

**Story** `[label: unknown]`. We have not read a documented origin of error budgets.

## On AWS

Pointers only: CloudWatch Application Signals (service level objectives on metrics), CloudWatch metrics and dashboards (good and bad event counts).

## In numbers

proposed: objective = 0.999, minutes = 43200; (1 − objective) × minutes = 43.2 minutes of failure allowed in 30 days.

## Referee

Q05Q06Availability tests the series rule that splits a budget across parts.
