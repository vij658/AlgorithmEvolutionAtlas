<!-- V1 · 2026-12-23 14:18 CST -->
# V8: second reader for the origin stories and the papers (F527 to F540, F300 to F321, F200 to F208)

Each source was read through the fetch tool (its stored copy where it had one). No Fact row was changed. Rows are in the card's order. This read was made without the lead's own read of V8 open.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F527 | ok | nothing | Princeton, IEEE Transactions on Computers, January 1982; a coordinator to run the reorganization; id as priority, ask higher nodes, back off if one answers, take over after the timeout and announce (the paper also halts lower nodes first, which the row leaves out without harm). |
| F528 | ok | nothing | The bully method rests on a network that never fails and delivers within a time bound and on nodes that never pause unnoticed; the paper's second theorem says no election protocol meets its two assertions without them; the invitation method lets groups keep their own coordinators and merge. |
| F529 | ok | nothing | Gray and Cheriton, Stanford, 1989; consistent cached data despite crashes and lost messages; rights for a limited term, no write until the holder approves or the term ends, so an unreachable client delays a write only until its lease expires. |
| F530 | ok | nothing | Clocks must stay within a small allowance and the holder treats its term as ending early by that allowance plus message time; long terms cut renewals, short terms cut failure delays and false sharing; the traces come from the V system. |
| F531 | ok | nothing | Burrows, OSDI 2006; GFS appoints its master with a Chubby lock, Bigtable elects its master and finds its servers through Chubby; a lock service needs few changes to existing programs; five replicas, three needed. |
| F532 | ok | nothing | The delayed-request danger, the sequencer with lock name, mode and generation number that the server checks and rejects when stale, and a lock-delay of at most one minute for servers without sequencer support all match. |
| F533 | ok | nothing | The footnote makes Gifford a Stanford graduate student; presented at the Seventh SOSP in December 1979; votes per copy, r plus w above the total, every read quorum holds a current copy found by version number; the paper says the vote setup governs reliability and performance, which the row's "how fast and how reliable" matches. |
| F534 | ok | nothing | The four authors; updates accepted without remote synchronisation for performance and scale; ad hoc resolution called brittle with the Amazon cart anomalies; replicas that delivered the same updates have equivalent state; no roll-back and no consensus needed. |
| F535 | ok | nothing | State-based: a semilattice, monotone states, merge as least upper bound; op-based: concurrent updates commute under the paper's causal delivery; two theorems show each style can emulate the other. |
| F536 | ok | nothing | 2010; modules from different teams, perhaps in different languages, over thousands of machines in several facilities; low overhead, transparency and ubiquitous deployment; sampling and a few common libraries; more than two years of use. |
| F537 | ok | nothing | Beyond some point more reliability slows features and raises cost; the 99 percent phone and 99.99 against 99.999 percent example; product teams judged on speed, SRE on reliability; the budget gives both a shared data-based measure. |
| F538 | ok | nothing | Product sets the objective, monitoring measures as a neutral party, the gap is the quarter's budget, 99.999 leaves 0.001 percent, releases go on while budget is left and pause for testing and resilience when it is spent, and outages outside the team's control spend it too. |
| F539 | ok | nothing | Posted 25 February 2011; a simple text template, resources provisioned in the right order with their dependencies, seen in one place; no extra charge, only the resources are paid for. |
| F540 | ok | nothing | Fowler's article of 6 March 2014 credits Nygard's Release It!; hanging calls until a timeout, many callers on one unresponsive supplier using up resources and cascading; threshold, trip, immediate errors, a trial call after an interval and a reset if it succeeds. |

counts (so far, 14 of 45): ok 14, weak 0, wrong 0, unread 0
