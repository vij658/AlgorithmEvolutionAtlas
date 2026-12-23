<!-- V1 · 2026-12-23 07:53 CST -->
# Lead read of the RD2 pages: layers 4 and 5 (24 block pages)

This is the lead's own newcomer read of 24 block pages (layers 4 and 5, the same pages as the Duet card RD2). It is NOT an independent read: the lead wrote these pages, so any Duet RD2 report that arrives is a third opinion and only its report file may be folded. The reader is the same as for RD1: a programmer who knows the axioms and the layers before these pages. Every worked number was recomputed; none was wrong, and one referee figure differs from the Rule only by whole-second counting (B-queue). No page is marked big. The global notes (a legend for the codes, the words shard and lane, the words block row) are in the RD1 file.

Tiny notes on pages marked ok: B-fan-out-read tells a hybrid by event rate where B-fan-out-write tells a hybrid by follower count (both are true, the criteria differ); B-scatter-gather uses the 95th percentile without a definition; B-pub-sub points forward to B-backpressure and B-dead-letter (allowed); B-idempotent-consumer has four Facts and the Rule uses each; B-delayed-work gives its scan lateness (50 to 60 s at a 60 s scan) only in the referee.

Verdicts, in reading order (page | verdict | version of the page that was read):

4-B-hash-partition | small | V6
4-B-range-partition | small | V6
4-B-consistent-hashing | small | V7
4-B-hot-key-split | small | V8
4-B-shard-map | small | V5
4-B-secondary-index | small | V5
4-B-fan-out-write | small | V6
4-B-fan-out-read | ok | V8
4-B-scatter-gather | ok | V7
4-B-unique-ids | small | V7
4-B-location-index | small | V8
5-B-queue | small | V10
5-B-append-only-log | small | V7
5-B-pub-sub | ok | V6
5-B-idempotent-consumer | ok | V9
5-B-dead-letter | small | V8
5-B-backpressure | small | V6
5-B-ordering-keys | small | V9
5-B-time-window | small | V6
5-B-delayed-work | ok | V7
5-B-outbox | small | V7
5-B-dependency-order | small | V6
5-B-change-stream | small | V5
5-B-running-aggregate | small | V5

| page | kind | where | quote | why a newcomer stops | a fix in the lead's own words |
|---|---|---|---|---|---|
| 4-B-hash-partition | LEAP | Rule | "takes 1.25 times the mean at 1,000 equally busy keys" | The bullet packs four ideas (capacity grows with n, plan at 70 percent, the rounded-up sum, evenness) and the figures 1.25 and 1.007 have no path on the page; the referee finds them by counting how random keys fill stores. | Split it in two bullets, one for the count of stores and one for evenness, and say the two figures come from how unevenly random keys fill stores. |
| 4-B-range-partition | TERM | Fact | "with Multi-Paxos electing a leader" | Multi-Paxos and quorum are met here before layer 7 explains them (the same row as on B-read-replica). | Leave the dated row alone and add one gloss line after it, or point to layer 7. |
| 4-B-range-partition | VAGUE | On AWS | "the block row names no AWS service" | The block row is the data table, which an edition reader cannot see. | Say "no AWS service stands for this block" (global note 3 of the RD1 file). |
| 4-B-consistent-hashing | LEAP | Rule | "the largest share at 10 stores is about 2.9 times the average" | No path on the page; the referee finds 2.9 by simulation and a newcomer cannot derive it. | Say it is what a simulation of 10 stores with one point each gives, or move the figure to the referee line. |
| 4-B-consistent-hashing | VAGUE | On AWS | "the block row names no AWS service" | Same wording as above. | Say "no AWS service stands for this block". |
| 4-B-hot-key-split | MATCH | Rule | "stored wherever its hash sends it" | Bullet 1 leaves placement to the hash, bullet 3 says one to a store, and the Breaks when paragraph then shows two sub-keys landing together. | Say "about one to a store" in bullet 3, or "so each could have a store to itself". |
| 4-B-hot-key-split | LEAP | Breaks when | "15 put two in one store 67 times in 100" | This and the 15 in 100 and 1 in 1,000 that follow have no path on the page; they are a shared-birthday count that only the referee does. | Add one clause: the chance that two of 15 sub-keys share one of 100 stores, counted the way shared birthdays are counted. |
| 4-B-shard-map | TERM | Breaks when | "a lease with a fencing token (B-lease-fencing)" | The sentence leans on a block that comes in layer 7; a pointer is allowed, but the sentence cannot be read without it. | Say in a clause what a fencing token does: a number that grows with each new owner, so a store can refuse the older one. |
| 4-B-shard-map | TERM | Story | "a Chubby file names the root tablet" | Chubby is never explained. | Say "Chubby (a lock and small-file service)". |
| 4-B-shard-map | FLOW | Fact | "F443" | The row lists partition limits and says nothing about a map or a move, so it is a weak tie to the argument. | Leave it: a new Fact needs a source row; swap it if a better row turns up. |
| 4-B-secondary-index | TERM | Rule | "updated from the base data's change feed" | The change feed is explained only on layer 5 (B-change-stream). | Add "(the list of changes the base store publishes)". |
| 4-B-fan-out-write | TERM | Fact | "When an Amazon SQS queue is subscribed to an Amazon SNS topic" | Queue and topic are first explained on layer 5 (B-queue, B-pub-sub); here the Fact is a pointer to the AWS side, not the argument. | Leave the dated row; the On AWS line can say that a topic sends each message to many queues. |
| 4-B-fan-out-write | VAGUE | Rule | "choose by comparing posts × followers with reads × accounts followed" | The write page and the read page use different traffic (2,000,000 list writes against 20,000,000 lookups), so the comparison is never done on one set of numbers. | Do the comparison once on this page's numbers: posts × followers written against reads × accounts followed, and say which is smaller. |
| 4-B-unique-ids | LEAP | Rule | "62 when that gap is 10 ms, about 970 with random ids" | The sentence needs the idea of an index page (from B-record-store) and gives no path to 62 or 970; a newcomer stops. | Move 11, 62 and 970 to In numbers or the referee; keep the claim that ordered ids touch few pages and random ids about one page each. |
| 4-B-location-index | TERM | Rule | "interleave the bits of latitude and longitude into one code" | The code is never named a geohash, though the Fact and Story use the word. | Add "(a geohash)" after one code: two words, and the page is at 697 of 700. |
| 4-B-location-index | TERM | Breaks when | "so embeddings need a different index" | Embeddings is an AI-track word that is not explained here. | Say "points with many numbers each, such as embeddings". |
| 5-B-queue | MATCH | Referee | "the oldest 23 s old" | The Rule gives backlog ÷ arrival rate = 48,000 ÷ 2,000 = 24 s; the referee counts whole seconds and says 23. | Add "(24 s by the rule; 23 in whole seconds)" to the referee line; check the page word count first. |
| 5-B-queue | VAGUE | In numbers | "(2000 − 1200) × 60 = 48000 messages" | The thousands commas used everywhere else are missing, so the line looks like a different kind of figure. | Write 2,000, 1,200 and 48,000. |
| 5-B-append-only-log | TERM | Cost | "A single log is one serial lane (Q08)" | Lane is the page's word for what the Fact and Story call a shard or a partition, and nowhere does it say they are the same thing. | Add "(a shard or partition)" at the first use of lane; check the page word count. |
| 5-B-dead-letter | VAGUE | Fact | "not the 20,000 that F114 takes from a 2019 article" | F114 is a Fact row the reader of this page cannot see, and the remark about an older article leans on it. | Say "an older article gave 20,000; the guide is current" and drop the row id from the prose. |
| 5-B-backpressure | LEAP | Rule | "it reads only two thirds of the wait a new message faces" | The reason, 100 ÷ 150, is not given. | Add "(100 ÷ 150)" after two thirds. |
| 5-B-backpressure | MATCH | The pressure | "and the oldest has waited 1,200 s (Q04)" | The rules used are the queue and Little rules of B-queue (Q03), not the near-full-load blow-up that Q04 shows. | Cite Q03 here, or B-queue. |
| 5-B-ordering-keys | LEAP | Rule | "the busiest of 20 lanes gets about 1,270 a second" | No path on the page: it is a normal approximation in the referee (a mean of 50 keys a lane, a spread of about 7), and 27 lanes follows from it. | Add a clause: with 1,000 keys over 20 lanes the count per lane averages 50 and varies by about 7, so the busiest lane carries about 1,270 a second. |
| 5-B-ordering-keys | VAGUE | Fact | "An older article gave 20,000 (F114)" | The row id again (see B-dead-letter). | Say "an older article gave 20,000; the guide is current" without the row id. |
| 5-B-time-window | MATCH | Cost | "1,000,000 keys × 6 windows × 100 bytes is 600 MB" | It sits right after the allowance sentence but holds only with no allowance; with five minutes the referee gets 3,600 MB. | Add "with no allowance; 3,600 MB with a five minute allowance"; check the page word count. |
| 5-B-outbox | TERM | Story | "takes part in a saga or publishes a domain event" | Saga, broker and domain event are used with no explanation, and B-saga is on layer 7. | Say "a broker (the service that carries messages)" and "a saga (a long task made of steps with undo steps)", or cut the clause. |
| 5-B-outbox | TERM | Rule | "the database's change feed" | Change feed is explained only in the On AWS pointer. | Add "(the list of changes the database publishes)". |
| 5-B-dependency-order | VAGUE | Rule | "4 steps × 5 minutes = 20 minutes, not 60" | The page never shows a longest chain of 4 for the 12-step release; only In numbers says it. | Say "if the longest chain has 4 steps" and list one such chain. |
| 5-B-change-stream | VAGUE | In numbers | "1,000,000 / 200 × 1 / 200 = 25 s" | The formula is cryptic away from B-shard-map. | Say: 5,000 s of copying at 1 MB a second of new writes is 5,000 MB, replayed at 200 MB a second: 25 s. |
| 5-B-running-aggregate | MATCH | Fact | "Amazon logs first and computes aggregate metrics from the logs later" | It reads as the opposite of the Rule, which keeps a small state and not the events; the id also sits at the end of the sentence, unlike every other page. | Add one own-words line: the running aggregate is the live copy of the sum that is later recomputed from the logs, and percentiles need the logs. Put the id first. |
| 5-B-running-aggregate | VAGUE | Referee | "the mean of two windows (10.89108911, not 55)" | The page never makes the point that a mean of means is wrong. | Add one clause to the Rule (keep the sum and the count, not the mean) or drop the figure from the referee line. |
| 5-B-running-aggregate | FLOW | Breaks when | "split it into 100 sub-counters and add them up on read" | This is the trick of B-hot-key-split and it is not named. | Add "as in B-hot-key-split" (three words). |

counts: ok 5, small 19, big 0, issues 32
