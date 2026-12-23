<!-- V2 · 2026-12-23 14:25 CST -->
# RD1: a newcomer read of the block pages of layers 1 to 3

A fresh reader (Duet seat RD1) who knows the 24 axiom statements and the earlier pages in the card order, and nothing else. No page was changed. Read on branch atlas-2-0 at a7b87e1. This read was made without first reading the lead's own read of these pages.

Progress: 6 of 34 pages read.

## Verdicts, in reading order

1-B-sizing | small
1-B-request-response | small
1-B-worker-pool | small
1-B-block-storage | small
1-B-object-storage | small
1-B-record-store | small

## Issues

| page | kind | where | quote | why a newcomer stops | a fix in your own words (40 words at most) |
|---|---|---|---|---|---|
| 1-B-sizing | PICTURE | Picture | "the same water poured into a much smaller bucket" | suggests the peak is the whole day's total squeezed into a minute; the peak is a rate that is a few times the average, not the day's water | Say the busiest minute runs at several times the average flow, as if the tap opened wider, not the whole day poured at once. |
| 1-B-sizing | TERM | Fact | "one strongly consistent read, or two eventually consistent reads" | DynamoDB, provisioned mode, read and write capacity units and the two read kinds are met here first and never tied to the four sizing numbers | Add one line linking the Fact to the Rule: capacity units are the rate from the Rule, rounded up per item size; or point to where consistent reads are explained. |
| 1-B-sizing | TERM | Referee | "beats the average by over six deviations" | deviation (standard deviation) is used nowhere else before and the reader cannot tell what six of them mean | Say "far above the average (more than six standard deviations)" or give the busiest second and the average as numbers. |
| 1-B-sizing | VAGUE | Referee | "averaging its two columns separately gives 2.6 times too much" | the reader does not know which two columns or why averaging them apart is wrong | Name the two columns (events a day and bytes each) and say that the mean of a product is not the product of the means. |
| 1-B-request-response | VAGUE | Fact | "eight steps that can each fail on their own" | the eight steps are never named, so the reader cannot check the claim or see how it maps to the four outcomes | List the eight steps in a short line, or say which of them make each of the four outcomes. |
| 1-B-request-response | TERM | Breaks when | "with a deadline of 2 s and a blind retry" | blind retry is not defined; the contrast with a keyed retry comes only in the Referee, last on the page | Say "a retry that resends the same request with no way to spot a repeat" here, and point to D07. |
| 1-B-request-response | LEAP | Rule | "the caller sees an answer in one of the four" | the Rule counts outcomes that are not equally likely; the Referee then plays 12 of 24 worlds as request lost without saying why that share | Say the four are cases, not equal odds, and give the Referee's 12, 4, 4, 4 split a reason or call it arbitrary. |
| 1-B-worker-pool | LEAP | Rule | "a margin on top grows as the square root of that average" | nothing before explains why the margin goes with the square root, or where 3 in 100, 449 and 4,152 come from; Q03 and Q04 give neither | Say that these come from the queue formula for many servers (Erlang C), which the Referee computes, and that the square root is a rule of thumb from it. |
| 1-B-worker-pool | LEAP | Rule | "a pool of 440 (91 percent busy) waits 0.15 ms" | it follows the one-server formula, which at 91 percent busy gives about 11 service times (2.2 s), so the reader cannot see how 0.15 ms follows | Say plainly that a big pool waits far less than one server at the same load, and that 0.15 ms is 3 in 100 waiting times a short wait, from the many-server formula. |
| 1-B-worker-pool | TERM | Fact | "stay hidden for the queue's visibility timeout" | queue polling, a batch and the visibility timeout belong to B-queue on layer 5; here the Fact leans on them and says nothing about sizing a pool | Pick a Fact about pool limits (for example Lambda concurrency), or add one line saying how the batch size changes the time one request holds a worker. |
| 1-B-block-storage | TERM | Fact | "saves only the blocks that changed since the most recent snapshot" | a disk block (a fixed-size chunk) is never defined, and this book also calls its building ideas blocks, so a newcomer can mix the two | Add one line to the Rule or Picture: a disk is read and written in fixed-size pieces called blocks, which is where the name comes from. |
| 1-B-block-storage | VAGUE | Cost | "made-up numbers of 1 ms access time and 200 MB a second" | the reader cannot tell whether real disks are near these numbers or a hundred times off | Say these are round numbers for the sum only, and point to where a dated Fact for one real volume type would sit, or mark the real figures unverified. |
| 1-B-object-storage | CLASH | Fact | "while one class keeps it in a single zone" | F002 says one class keeps data in one zone, F731 in the same section says two one-zone classes (Express One Zone and One Zone-IA), and axiom M02 says one | Say "the one-zone classes" in F002, or name both, so the two Facts and M02 agree. |
| 1-B-object-storage | MATCH | Referee | "runs every interleaving of one put and one get" | the Referee tests that a reader never sees a mix of old and new bytes, but the Rule never states that guarantee, so the test checks a claim the page does not make | Add a Rule line: a get returns the whole old object or the whole new one, never a mix, because a put replaces the object whole. |
| 1-B-object-storage | TERM | Referee | "on a copy-then-publish store (never a mix)" | copy-then-publish and in-place store are named only here; "whose checker M02 has no class" means nothing to a reader who has not seen the code | Say in plain words: write the new bytes aside, then switch the name to them in one step; and drop the note about the checker class. |
| 1-B-record-store | TERM | Fact | "A partition key value can be 1 to 2,048 bytes" | partition key, sort key, Query, Scan and LastEvaluatedKey are new words, and the Fact does not say which of them is the keyed index the Rule is about | Add one line: in DynamoDB the partition key finds the item by hash and the sort key keeps items of one partition key in order; or move the limits to a later page. |
| 1-B-record-store | PICTURE | Picture | "open near the middle, see whether the name comes before or after" | the picture is a halving search, which takes about 27 looks for 100,000,000, but the Rule reads 4 pages because each page splits a hundred ways | Keep the phone book but say each page turn picks one of a hundred tabbed sections, so four turns cover a hundred million names. |
| 1-B-record-store | VAGUE | Referee | "1,000 neighbouring keys sit in 12 or 13 pages" | at 100 entries a page 1,000 keys would fill 10 pages, and the page never says why the index pages are part full | Say the pages are kept partly empty so inserts fit (for example about 80 percent full), which gives 12 or 13 pages. |

counts: ok 0, small 6, big 0, issues 18
