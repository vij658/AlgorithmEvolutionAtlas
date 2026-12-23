<!-- V1 · 2026-12-23 08:11 CST -->
# Lead read of the RD1 pages: layers 1 to 3 (34 block pages)

This is the lead's own newcomer read of 34 block pages (layers 1 to 3, the same pages as the Duet card RD1). It is NOT an independent read: the lead wrote these pages, so any Duet RD1 report that arrives is a third opinion and only its report file may be folded. The lead read the pages in the card's order as a programmer who knows the axioms Q01 to Q08, D01 to D08 and M01 to M08 and nothing else. Every worked number was recomputed by hand or by python3 -c; none was wrong. All issues are wording or order, so no page is marked big. The verdicts say what each page said when it was read; later repairs are listed in the hand-off.

Global notes (they apply to all 90 block pages and are not repeated per page). 1. The edition opening explains KEEP and DERIVE and the layer mark but never says what LC-nnnn (a LeetCode problem that practises the block), DS-nnn (a design walkthrough), DR-nnn (a napkin drill) and OU-nnn (an outage record) mean: fix once in the builder opening, not on 90 pages. 2. The word shard is used from layer 3 on and never defined; B-hash-partition says stores. 3. On many layer 4 pages the words "the block row names no AWS service" refer to the data table, which an edition reader cannot see: say "no AWS service stands for this block". 4. The word lane is used for what the Fact and Story call a shard or partition and is defined nowhere. 5. The header lens ids (perf, rel, sec, ops, cost, sus) are shown in full in the edition, because the builder expands each id to its name; only the raw page text carries the short ids, so no fix is needed. 6. A few Fact rows are repeated word for word on several pages (F021, F443, F317, F734): that is allowed, and none was edited.

Tiny notes on pages marked ok (nothing a newcomer would stop at): B-content-dedup uses the code DS-010 without saying what it is; B-autoscaling uses flap before it is described; B-session-state could say "on average" after the 100 s per request; B-ranked-index and B-inverted-index say shards (global note 2); B-versioned-store leaves "51 answers" unexplained (50 versions plus none yet); B-interval-index does not put the half-open interval into words (its example shows it); B-random-choice packs six small tricks into one Rule and writes "(any cloud)" in its Logic header where the others say "(holds on any cloud, whatever the vendor)"; B-cache-aside starts its Fact paragraph with queues, and the cache sentence comes second.

Verdicts, in reading order (page | verdict | version of the page that was read):

1-B-sizing | small | V6
1-B-request-response | small | V6
1-B-worker-pool | small | V7
1-B-block-storage | small | V6
1-B-object-storage | small | V8
1-B-record-store | small | V8
1-B-identity-permission | small | V8
1-B-metered-bill | ok | V8
1-B-serialization-framing | small | V5
1-B-resource-pool | small | V5
1-B-thread-coordination | small | V6
1-B-content-dedup | ok | V6
2-B-load-balancer | small | V9
2-B-stateless-fleet | ok | V6
2-B-health-check | ok | V8
2-B-autoscaling | ok | V8
2-B-zone-spread | ok | V7
2-B-dns | ok | V8
2-B-network-boundary | ok | V9
2-B-quota-throttle | small | V10
2-B-conditional-write | ok | V7
3-B-cache-aside | ok | V6
3-B-eviction-ttl | ok | V7
3-B-stampede-guard | small | V6
3-B-read-replica | small | V7
3-B-edge-cache | ok | V7
3-B-write-policy | small | V8
3-B-session-state | ok | V7
3-B-prefix-index | ok | V5
3-B-ranked-index | ok | V6
3-B-versioned-store | ok | V6
3-B-inverted-index | ok | V6
3-B-interval-index | ok | V5
3-B-random-choice | ok | V2

| page | kind | where | quote | why a newcomer stops | a fix in the lead's own words |
|---|---|---|---|---|---|
| 1-B-sizing | TERM | Breaks when | "⌈23,148 ÷ 500⌉ = 47 machines" | The brackets are never read aloud; later pages write the same step as ceil( without saying it is the same thing. | Add "(rounded up)" after the sum, and use one symbol for rounding up on every page, or say once in the edition opening what the brackets mean. |
| 1-B-request-response | TERM | Story | "Generated stubs packed the call into packets" | The word stubs is not explained, and a newcomer has met no remote call before this page. | Say "generated stubs (small pieces of code on each side that hide the packets)", or call them helper code. |
| 1-B-worker-pool | TERM | Rule | "mean time in the system = 1 ÷ (μ − λ)" | Neither μ nor λ is defined on the page; Q04 gives the formula only in words. | Say in words what each stands for (service rate, arrival rate) and cut the same number of words from the margin bullet, because the page is at 699 of 700. |
| 1-B-worker-pool | LEAP | Rule | "exactly 400 never settles; 440 workers leave 3 in 100 requests waiting" | The figures 3 in 100, 2 in 1,000, 449 and 4,152 have no path on the page; the chance of waiting is computed only in the referee. | Keep one pair of figures, say they come from how widely a count of 400 on average varies (about 20 either way), and leave the rest to the referee line. |
| 1-B-worker-pool | MATCH | Rule | "440 workers (91 percent busy) wait 0.15 ms on average" | A result for many workers sits next to a formula for one server, and nothing says how the two are linked. | Say it is for 440 servers sharing one line, or drop it. |
| 1-B-block-storage | TERM | Rule | "one disk on one machine is one failure domain" | Failure domain is used without a definition, and it comes back on the next pages. | Add "(everything that fails together)" at this first use. |
| 1-B-object-storage | LEAP | Breaks when | "a loss chance of 10⁻¹¹ per object a year" | Nothing ties 10⁻¹¹ to the eleven nines of durability, which only the Fact paragraph states, later on the page. | Add "(eleven nines)" after the loss chance. |
| 1-B-record-store | TERM | Rule | "reads about log base f of n pages" | A newcomer who knows only arithmetic has no picture of a logarithm. | Say in words: how many times n can be divided by f before it reaches 1. |
| 1-B-record-store | TERM | In numbers | "⌈log(n) ÷ log(f)⌉" | The brackets again, and B-sizing, which first used them, did not explain them either. | Add "rounded up" after the formula (see B-sizing). |
| 1-B-identity-permission | VAGUE | Rule | "holding the badge matters as much as the lists" | It is the only bullet with no rule or number a reader can check. | State what it adds in one sentence (a stolen or shared badge gets in as its owner), or drop the bullet. |
| 1-B-identity-permission | VAGUE | Breaks when | "more than one kind of statement can apply" | The kinds are never named, so the reader does not know what to look for. | Name two kinds: a statement attached to the person and one attached to the resource. |
| 1-B-serialization-framing | TERM | Breaks when | "LC-0271 avoids this with a length" | The LC codes are used before anything says they are LeetCode problems that practise the block. | No change on the page: explain LC, DS, DR and OU codes once in the edition opening (global note 1). |
| 1-B-resource-pool | LEAP | Rule | "the largest number that overlap at one moment" | The Pressure names seats, numbers, spaces and memory blocks, and then the Rule arrives at meeting rooms with no bridge. | Add rooms for meetings to the list in the Pressure, or begin the bullet with "the same count, for meeting rooms:". |
| 1-B-thread-coordination | VAGUE | Breaks when | "2 of their 6 possible schedules, half of all runs" | Two different fractions are given for one event, and the page never says why they differ. | Say the first counts the possible orders of the steps and the second counts runs when each runnable thread is equally likely to move next. |
| 1-B-thread-coordination | LEAP | Breaks when | "1 schedule in 5 when checking and sleeping are separate steps" | No path from the steps to 1 in 5 appears on the page; the referee enumerates it. | Say there are five orders and one of them loses the signal, or move the figure to the referee line. |
| 2-B-load-balancer | LEAP | The pressure | "Clients know one address, not nine." | Nine machines are named before the Rule derives them: 6,000 ÷ 1,000 is 6, and nine comes from planning at 70 percent. | Say "not a list of machines" in the Pressure and keep nine for the Rule, where it is derived. |
| 2-B-load-balancer | VAGUE | Rule | "ceil(peak ÷ (capacity of one × 0.7))" | The 0.7 (plan at 70 percent busy) is not explained here, and ceil( differs from the brackets on B-sizing. | Add "(plan for 70 percent busy so waits stay short, Q04)" and use the same rounding symbol as B-sizing. |
| 2-B-quota-throttle | MATCH | Logic | "cheaper than finding out what the platform does" | Q04 shows how waits grow near full load; it says nothing about what a platform does to a caller that ignores a limit. | Drop the cite here; Q04 belongs to the waiting argument in the Referee line. |
| 2-B-quota-throttle | TERM | Story | "split a table's allowance equally among its partitions" | Partitions and router-side token buckets are used before layer 4 explains partitions. | Say "pieces" for partitions and "at the front door" for router-side (word-neutral; the page is at 699 of 700). |
| 3-B-stampede-guard | FLOW | The pressure | "Take a store that shares its speed equally among running rebuilds" | The model and five results (2.2 s, 11,000 callers, 11 s, 164 s, 1,001) arrive in the Pressure before anything derives them; the formula stands only under In numbers. | Keep the first four sentences in the Pressure; move the 200-and-100 model to In numbers, where the formula is, and keep the word count. |
| 3-B-read-replica | MATCH | Rule | "three replicas make four machines, so 10,000 reads become 2,500 each" | It leaves out that every copy also applies all 500 writes; the referee finds four machines carry 3.5 times one, not 4. | Add "before writes; every copy also applies each write, so the gain is nearer 3.5 times" in a few words; check the page word count first. |
| 3-B-read-replica | TERM | Fact | "with Multi-Paxos electing a leader" | Multi-Paxos and quorum are met here before layer 7 explains them; D05 covers only how majorities overlap. | Leave the dated row alone and add one gloss line after it: an agreement protocol among the copies, a quorum being a majority. |
| 3-B-write-policy | LEAP | Rule | "of the 6 ways two writers' steps can interleave" | Opposite orders go wrong in 4 of 6, the same order in 2 of 6, one writer at a time never; the bullet says it in a code a newcomer cannot read, and its first half promises more than the numbers give. | Rewrite: opposite orders end unequal in 4 of 6 interleavings, the same order in 2 of 6, one writer at a time in none. |

counts: ok 19, small 15, big 0, issues 23
