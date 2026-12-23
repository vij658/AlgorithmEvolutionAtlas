<!-- V6 · 2026-12-23 08:03 CST -->
# B-alarm · Alarms that page a person

Layer 8 · level 3 · lenses: ops · keep or derive: DERIVE

## The pressure

With a 99.9 percent objective (a budget of 43.2 minutes a month), a service can be down for one long outage or for fifty short blips, and the dashboard looks the same until the budget runs out. An alarm that fires on every blip wakes a person 50 times and teaches them to ignore it. An alarm that fires only when the service is dead wakes them after the budget is gone. The question is when a person must act.

## The block

**Picture.** A smoke detector with a sensible setting. Burnt toast does not wake the house; a fire that will reach the stairs in ten minutes does.

**Rule.**
- burn rate = error ratio now ÷ error ratio the objective allows
- time to empty the budget = budget period ÷ burn rate
- with a 99.9 percent objective over 30 days, an error ratio of 0.01 empties the budget in 30 × 0.001 ÷ 0.01 = 3 days, and 0.0144 (a burn rate of 14.4) in about 2.1 days
- page a person when the burn rate is high enough that the budget would be gone before they could otherwise notice (the Story gives the figures); open a ticket when it is slow but steady

**Cost.** Each alarm that pages is a person woken. Fewer, better alarms cost less than many cheap ones, and a page with no action to take is a bug in the alarm.

**Breaks when.** The alarm watches a cause instead of a symptom: disk at 80 percent, CPU at 90 percent. Both can be true while users are fine, and users can suffer while both are false. Alarm on what the user feels (errors, latency) and keep causes for the investigation.

**Unlocks.** Nothing stands on it in the tree yet; game days and deploys use it to know that something is wrong.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Detection takes time and a human takes time. An alarm is useful only if the time left on the budget is longer than the time both need. That turns the alarm threshold into a sum, not a taste.

**Fact** (AWS, dated). F204: Dashboards help people judge customer impact, find causes and follow recovery, but detecting problems is left to automated alarms because people cannot watch screens reliably. Each dashboard is built for a named audience and purpose.

**Story** `[label: documented]` `[src: src-sre-workbook-alerting-2018]`. The burn-rate sum is written out in 'Alerting on SLOs', a chapter of Google's Site Reliability Workbook (2018). It defines burn rate as how fast a service uses its error budget compared with what the objective allows, and judges an alert by precision, recall, detection time and reset time (F888). For a 99.9 percent, 30-day objective it recommends a page at a burn rate of 14.4 over one hour (2 percent of the budget), a page at 6 over six hours (5 percent) and a ticket at 1 over three days (10 percent), each with a short window one twelfth as long so the alert stops soon after the errors do (F889).

## On AWS

Pointers only: CloudWatch alarms (a rule on a metric or on several), and Amazon SNS (the topic that carries the page to people or tools).

## In numbers

DR-162: days to empty = period × budget fraction ÷ error ratio = 30 × 0.001 ÷ 0.01 = 3 days.

## Referee

BkAlarm steps the budget down minute by minute and runs the Story's three alert rules over sliding windows. It checks when each fires, the 2, 5 and 10 percent of the budget spent first, the fast reset the short window buys, that fifty blips wake nobody, and the sum of detection time and a person's time. The availability arithmetic under the objective stays with Q05Q06Availability.
