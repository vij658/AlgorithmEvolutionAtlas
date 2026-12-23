<!-- V1 · 2026-12-23 07:55 CST -->
# Lead read of the RD3 pages: layers 6, 7 and 8 (32 block pages)

This is the lead's own newcomer read of 32 block pages (layers 6, 7 and 8, the same pages as the Duet card RD3). It is NOT an independent read: the lead wrote these pages, so any Duet RD3 report that arrives is a third opinion and only its report file may be folded. The reader is the same as for RD1 and RD2. Every worked number was recomputed; none was wrong. Two issues are more than wording: B-capacity-floor and B-autoscaling both call a number the floor but size it for different loads (a clash), and B-multi-az-service quotes six nines while its own Fact gives a failover time that alone is two to four times the yearly allowance (a mismatch). No page is marked big. The global notes are in the RD1 file.

Tiny notes on pages marked ok: B-retry-jitter has one dense sentence on the 240 and the 88, derivable on a second read; B-static-stability uses "control-plane action (M07)" before its Fact paragraph defines the term (the axiom M07 does); B-backup-restore says "the business had said 30 minutes" one page before B-recovery-objectives names the idea; B-recovery-objectives has F734 (a failover time of 60 to 120 s) without tying it to a recovery time objective, though it is an example of a measured one; B-saga carries only F007 as its Fact; B-conflict-resolution uses vector clocks, least upper bound and strong eventual consistency in the Story without explaining them; B-global-routing writes "30 + 60" in the Rule and "3 checks of 10 s + 60 s" in In numbers (the same 90 s) and leaves "a front door with fixed addresses" unexplained until On AWS; B-multi-region has F006 as a loose tie; B-game-day says blast radius without a definition; B-safe-deploy is at 688 of 700 words; B-least-privilege repeats the allow-and-deny rule of B-identity-permission on purpose.

Verdicts, in reading order (page | verdict | version of the page that was read):

6-B-timeout | small | V8
6-B-retry-jitter | ok | V8
6-B-circuit-breaker | ok | V7
6-B-bulkhead | small | V7
6-B-load-shedding | small | V7
6-B-multi-az-service | small | V7
6-B-static-stability | ok | V7
6-B-backup-restore | ok | V5
6-B-recovery-objectives | ok | V5
6-B-recovery-ladder | small | V6
6-B-cell | small | V5
6-B-capacity-floor | small | V4
7-B-leader-election | ok | V8
7-B-lease-fencing | small | V8
7-B-replicated-log | small | V6
7-B-quorum-store | ok | V4
7-B-atomic-commit | small | V6
7-B-saga | ok | V6
7-B-conflict-resolution | ok | V8
7-B-global-routing | ok | V6
7-B-multi-region | ok | V4
8-B-three-signals | ok | V7
8-B-slo-error-budget | small | V4
8-B-alarm | small | V5
8-B-safe-deploy | ok | V8
8-B-infra-as-code | small | V5
8-B-least-privilege | ok | V6
8-B-encryption-keys | small | V6
8-B-cost-levers | small | V7
8-B-capacity-planning | ok | V6
8-B-game-day | ok | V7
8-B-tenant-isolation | small | V7

| page | kind | where | quote | why a newcomer stops | a fix in the lead's own words |
|---|---|---|---|---|---|
| 6-B-timeout | LEAP | Breaks when | "times out 0.06 percent of calls at half load" | Two results are given for a dependency whose mean time (20 ms) and limit (300 ms) are not stated together on the page; only the referee says 20 ms. | Name "20 ms mean, 300 ms limit" in the sentence, word-neutral because the page is at 700 of 700. |
| 6-B-bulkhead | TERM | Rule | "queued briefly in B's own lane" | Lane is used before anything defines it (global note 4 of the RD1 file). | Say "B's own pool" here. |
| 6-B-bulkhead | MATCH | Rule | "one third of the traffic fails instead of all of it" | The referee says 36.6 percent fail against 96.6, so "all" overstates. | Say "about a third instead of nearly all of it". |
| 6-B-bulkhead | LEAP | Cost | "at the same refusal rate it is nearer 21 percent" | The 21 has no path on the page; 54 workers a lane against 134 shared come from the referee. | Say what the same refusal rate costs: 54 workers a lane (162 in all) against 134 shared, 21 percent more, or move the figure to the referee line. |
| 6-B-load-shedding | LEAP | Rule | "about 1 answer in 100 takes over 0.3 s" | No path on the page to 1 in 100; it comes from a queue with room for the limit, in the referee. | Word-neutral: say it is the chance that a random service time (mean 0.2 s) runs long, or move the bracket to the referee line. |
| 6-B-load-shedding | LEAP | Breaks when | "a limit of 2 refuses 30 percent" | The sum 0.9 squared × 0.1 ÷ (1 − 0.9 cubed) = 0.299 is not on the page. | Show the one line of arithmetic or move the figure to the referee line. |
| 6-B-multi-az-service | MATCH | The pressure | "99.9999 percent (DR-008)" | Six nines (31.5 s of downtime a year) assumes an instant switch-over, but the Fact says a Multi-AZ failover takes 60 to 120 s, two to four times the whole yearly allowance. | Add one clause: the sum holds only for an instant switch-over; one failover already costs two to four times the allowance. The page is at 700 of 700: cut elsewhere. |
| 6-B-recovery-ladder | PICTURE | Picture | "a spare already mounted and flat" | The four tyre images are not tied to rungs 1 to 4 in order, and "mounted and flat" is hard to place. | Number the four images to the four rungs, or say "in rung order". |
| 6-B-recovery-ladder | VAGUE | Referee | "a standby needing 6 minutes misses 5" | A target of 5 minutes appears nowhere on the page. | Make 5 minutes one more target in the Rule, or drop the line. |
| 6-B-cell | TERM | The pressure | "all customers lose the service together (OU-006)" | OU codes are used as if the reader knew them; they are outage records that sit on no page. | No change on the page: explain the OU codes once in the edition opening (global note 1 of the RD1 file). |
| 6-B-cell | FLOW | Fact | "F412, as of 2026-12-21" | The Fact is a bullet with the id at the end, unlike the F-number-first style of other pages (also B-capacity-floor and B-running-aggregate). | Normalise in one pass: id first, then the sentence. |
| 6-B-capacity-floor | CLASH | Rule | "the floor is sized for peak load with a zone lost" | B-autoscaling sets its floor so that losing a zone still carries the quietest hour; here a floor is sized for the busiest load. Both are called a floor and the two are never reconciled. | Add one clause: this is the floor the removal tools enforce, sized for the busiest load; an autoscaler's own floor may follow the load. Check the page word count. |
| 6-B-capacity-floor | TERM | The pressure | "too many hosts leave service (OU-008)" | OU codes again. | No change on the page (global note 1 of the RD1 file). |
| 7-B-lease-fencing | LEAP | Rule | "the holder stops acting when its own clock says T has passed" | The Logic then says the stale leader cannot see the time that passed, and a reader asks why it does not just look at its clock; the missing step is that a pause can fall between the check and the write. | Add one clause: a pause can fall between the check and the write, so the check alone cannot protect; the ordered number does. |
| 7-B-replicated-log | LEAP | Rule | "may be chosen only if it holds every committed entry" | The voting rule that makes it so (a voter refuses a candidate whose log is behind its own) is never stated; only the referee says what happens without it. | Add the voting rule as a clause. |
| 7-B-atomic-commit | LEAP | Breaks when | "one splits the outcome if the coordinator dies right after it commits" | What one and two count (stores with no prepare step) is not said, so "two whenever the second says no" cannot be followed. | Say "with one such store ... with two such stores ...". |
| 7-B-atomic-commit | LEAP | Cost | "(10 or more in 3 windows in 100)" | No path on the page; it is a count with a mean of 5 that reaches 10 or more about 3 times in 100. | Say that, or drop the bracket. |
| 8-B-slo-error-budget | VAGUE | Cost | "usually costs far more than 10 times as much" | It cannot be checked: no figure on the page supports usually. | Drop usually, or give a figure the page supplies. |
| 8-B-slo-error-budget | LEAP | Referee | "last 11.7 minutes of total outage at the peak" | A budget counted in requests runs out sooner at the busy hour; the Rule says "of time or of requests" and never shows how they differ, and the figures stand only in the referee. | Add one clause to the Rule: counted in requests, a full outage at the busiest hour spends the budget in about half the time. |
| 8-B-alarm | MATCH | The pressure | "With a budget of 43.2 minutes a month" | The 43.2 minutes arrives before the 99.9 percent objective is named. | Say "With a 99.9 percent objective, a budget of 43.2 minutes a month". |
| 8-B-alarm | LEAP | Rule | "0.0144 in about 2.1 days" | The 0.0144 (14.4 × 0.001) is explained only in the Story. | Say "a burn rate of 14.4 is an error ratio of 0.0144". |
| 8-B-alarm | VAGUE | Rule | "page a person when the burn rate is high enough" | No figure for high enough; 14.4, 6 and 1 are in the Story only. | Add "(the Story gives the figures)". |
| 8-B-infra-as-code | FLOW | Rule | "and the tool works out the difference" | Fact F448 (the tool orders resources by their references) supports a point the Rule never makes. | Add "and the order" after difference. |
| 8-B-encryption-keys | TERM | Rule | "the data key is stored next to it only in wrapped form" | Wrapped, wrapped by and re-wraps are never said in plain words: wrapped means encrypted under another key. | Add "(encrypted under)" at the first use. |
| 8-B-cost-levers | LEAP | Rule | "the floor of 4 is the safe start" | Floor is never defined on this page; it is the number of machines busy in every hour. | Say "the floor (the machines busy in every hour) of 4". |
| 8-B-tenant-isolation | FLOW | Fact | "Shuffle sharding gives each customer a small combination of workers" | The Rule puts each tenant in one cell; shuffle sharding is a finer relative of that and the page never says so. | Add one clause: shuffle sharding is the cell idea with overlapping small groups, so two tenants rarely share all of their workers. The page is at 700 of 700: cut elsewhere. |
| 8-B-tenant-isolation | VAGUE | Referee | "nobody else loses until the cap passes 208" | 208 is 1,000 − 792, the spare capacity, and it stands nowhere else on the page. | Say "the spare 208 (1,000 − 792)" in the Rule's first bullet, or drop the figure. |

counts: ok 16, small 16, big 0, issues 27
