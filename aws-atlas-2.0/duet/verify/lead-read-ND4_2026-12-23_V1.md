<!-- V1 · 2026-12-23 09:05 CST -->
# Lead read of the ND4 pages: designs DS-076 to DS-100 (25 design walkthroughs)

This is the lead's own newcomer read of 25 design walkthroughs (DS-076 to DS-100). It is NOT an independent read: the lead wrote these pages, so any Duet reader report that arrives is a second opinion and only its report file may be folded. The reader is a newcomer who has met the blocks named in the steps but nothing else. Every term must be said in plain words at its first use, every figure must come from the ask or an earlier line or be worked out where it appears, every line of the ask must be met by a step or be said to be left out, and each Next line must lead into the next Pressure. Every worked number was recomputed, by hand and by the arithmetic checker. Pages marked ok have nothing to change; small means a wording or number-source gap that one clause or sentence closes; no page is big.

Eight of the 25 pages need nothing, and every worked sum on all 25 was recomputed. Two did not hold: the compression alternative on DS-090 said 4 shards for a quarter of the memory (a quarter would be 3, and with the graph unchanged it is 6), and the lens on DS-095 called every server 60 percent busy at all hours while the floor of three servers runs the quiet week at 27 percent.

The commonest gaps were figures with no label or source (DS-077, DS-083, DS-084), a hit time and a miss time written as 1 ms and 5 ms without saying which is which (DS-088, DS-100), and terms not said in plain words: trust anchor and handshake (DS-076), wrapped (DS-080, DS-082), mod and recall (DS-090), canary and spot capacity (DS-091).

Four asks were claimed without a figure that shows them met: the recovery point on DS-079, the 50 ms at the 99th percentile on DS-090, the 99th percentile on DS-100 (cache misses and reads right after a write share the one percent it allows) and the held-out day on DS-091 (the newest of the 30 days is kept aside, so the new model trains on 29). On DS-092 the claim that 2.4 TB is too much for one disk became the real reasons: a failed machine and several readers.

Three steps clashed with their own chain or lens: on DS-098 health checks drop the Region after 30 seconds yet users move last, so the standby's own check now passes only when its database and fleet are ready; on DS-095 the 60 percent target sat beside the 70 percent used to size and now says why it is lower; on DS-099 the lens called a charge removed that the step had said was unverified.

One Fact id stood as the subject of a sentence (DS-078) and is rewritten with the claim first. No Fact id was added or lost, and every page stayed inside 500 to 1,500 words.

Verdicts, in reading order (page | verdict | version of the page that was read):

design-DS-076 | small | V1
design-DS-077 | small | V1
design-DS-078 | small | V1
design-DS-079 | small | V1
design-DS-080 | small | V2
design-DS-081 | ok | V1
design-DS-082 | small | V2
design-DS-083 | small | V1
design-DS-084 | small | V3
design-DS-085 | ok | V2
design-DS-086 | ok | V1
design-DS-087 | ok | V3
design-DS-088 | small | V4
design-DS-089 | small | V2
design-DS-090 | small | V3
design-DS-091 | small | V2
design-DS-092 | small | V2
design-DS-093 | ok | V3
design-DS-094 | ok | V1
design-DS-095 | small | V3
design-DS-096 | ok | V2
design-DS-097 | ok | V1
design-DS-098 | small | V2
design-DS-099 | small | V1
design-DS-100 | small | V1

| page | kind | where | quote | why a newcomer stops | what was done |
|---|---|---|---|---|---|
| design-DS-076 | TERM | Block | "a new trust anchor ships in two steps" | Trust anchor is not said in plain words here or on any block page. | Said it is the authority's own certificate, which every service is told to trust. |
| design-DS-076 | TERM | Block | "a rise in failed handshakes between services" | Handshake is not said in plain words here or on any block page. | Said a handshake is the opening exchange in which two services check each other's certificates. |
| design-DS-077 | NUMBER | Block | "a 100 GB log volume holding one day" | The size of the log volume appears here for the first time with no label. | Said the 100 GB is an invented size. |
| design-DS-078 | FLOW | Picture | "(F401 warns that even so there can briefly be no leader)" | A Fact id is the subject of the sentence. | Put the claim first and the id after it. |
| design-DS-079 | NUMBER | Block | "archived continuously, in pieces of 5 minutes" | The 15-minute recovery point is never matched against the 5-minute pieces with a number. | Said at most 5 minutes of changes wait unarchived, 100 x 300 = 30,000, inside the 90,000 allowed. |
| design-DS-080 | TERM | Block | "wrapped by a master key" | Wrapped is not said in plain words on this page. | Said the data key is itself kept encrypted (wrapped) under a master key. |
| design-DS-082 | TERM | Block | "each file has its own data key, wrapped by a master key" | Wrapped and re-wraps are not said in plain words on this page. | Said the data key is kept encrypted (wrapped) under the master key. |
| design-DS-083 | NUMBER | Pressure | "A budget of 44,000 for the month allows 1,467 a day" | The budget of 44,000 appears with no source. | Said it is the old 40,000 plus 10 percent, invented. |
| design-DS-084 | NUMBER | Pressure | "35 nightly copies are kept, each locked against deletion" | The number of nightly copies appears with no source or label. | Said the 35 is an invented retention. |
| design-DS-088 | VAGUE | Block | "at 90 percent hits, 1 ms and 5 ms" | It is not said which of 1 ms and 5 ms is the hit and which the miss. | Said 1 ms for a hit and 5 ms for a miss. |
| design-DS-089 | VAGUE | Block | "at thousands it would not be" | It is not said why one question in five waiting on a slow shard is fine at 2 a second and not at thousands. | Said it is fine for staff, and at thousands a second it would be a steady stream of slow answers. |
| design-DS-090 | TERM | Block | "shard = hash of the vector's id mod 12" | Mod is not said in plain words on this page. | Said mod 12 is the remainder after dividing by 12. |
| design-DS-090 | LEAP | Cost | "The hedge adds about 5 percent load" | The 50 ms at the 99th percentile is asked for and claimed by the lenses, but no figure shows the hedge reaches it. | Said the hedge shortens the slow end without removing it, so the 50 ms must be measured on a real slice before it is promised. |
| design-DS-090 | NUMBER | Alternatives | "a quarter of the memory, 4 shards instead of 12" | A quarter of the memory would be 3 shards, not 4, and the graph does not shrink with one-byte numbers, so the real figure is 6. | Worked it out: vectors 384 GB, graph unchanged at 768 GB, 1,152 GB, 6 shards instead of 12. |
| design-DS-090 | TERM | Alternatives | "It wins when recall can drop slightly" | Recall is not said in plain words on this page. | Said recall is the share of the true ten nearest that a search finds. |
| design-DS-091 | FLOW | Cost | "the 75 minutes of spare after 00:30" | The 75 minutes and the 01:45 latest start depend on the 255-minute chain, which is first worked out in Step 4. | Said the 255-minute chain is worked out in Step 4. |
| design-DS-091 | TERM | Block | "evaluation (20) and a canary (30) must run in order" | A canary is named before Step 6 says what it is. | Said a canary is a small trial on live traffic, shown in Step 6. |
| design-DS-091 | LEAP | Block | "Both models are scored on the same held-out last day." | The new model trains on the last 30 days, which include the day it is scored on, so that day is not held out. | Said the newest of the 30 days is kept aside: the new model trains on the other 29, and the current one was trained a night earlier. |
| design-DS-091 | TERM | Lenses | "training workers run about 105 minutes a night on spot capacity" | Spot capacity is not said in plain words, and a taken-back machine could delay the night. | Said spot capacity is spare machines sold cheaper that can be taken back, so progress is saved often. |
| design-DS-092 | LEAP | Block | "too much for any one machine's disk" | 2.4 TB can fit on one disk; the real reasons to spread it are a failed machine and several readers. | Said the pairs must survive a failed machine and be read by several people at once. |
| design-DS-095 | CLASH | Block | "keep each server near 60 percent busy" | The fleet is sized at 70 percent busy, yet the target here is 60 percent with no reason given. | Said 60 is a little under 70 so the 11 percent growth while a server starts still ends below 70 (60 x 1.11 = 66.6). |
| design-DS-095 | NUMBER | Lenses | "about 60 percent busy per server at all hours" | At the floor of three servers the quiet week runs at 400 / 1,500 = 27 percent busy, not 60. | Said 60 percent holds once the load passes 900 a second, and gave 27 percent at the floor. |
| design-DS-098 | CLASH | Block | "three misses drop the Region after 30 s" | The checks drop the Region after 30 s, yet moving users is the last 1.5 minutes of the chain, after the database is promoted and the fleet has grown. | Said the standby check passes only once its database takes writes and its fleet has grown, so the 90 s are the last stretch of the chain. |
| design-DS-099 | CLASH | Lenses | "the per-GB gateway line of 6,750 a month removed" | Step 3 says the endpoint type having no per-GB charge is unverified, yet the lens says the line is removed. | Said the line is removed if the endpoint type carries no per-GB charge, still to be checked. |
| design-DS-100 | LEAP | Cost | "the cache key must include language and device" | A miss from a far user pays up to 160 ms, but nothing shows the 99th percentile under 100 ms holds with misses. | Worked out the hit rate public pages need: 0.6 x (1 - hit rate) under 0.01, above 98.3 percent, to be measured. |
| design-DS-100 | CLASH | Block | "Only the 5 percent who just wrote pay the long trip." | Reads that go to the home Region can pass 100 ms, and nothing says they fit inside the 1 percent the 99th percentile allows. | Said those reads count against the same 1 percent as the cache misses, so their share must be measured too. |
| design-DS-100 | VAGUE | Block | "at 90 percent hits with 1 ms and 5 ms" | It is not said which of 1 ms and 5 ms is the hit and which the miss. | Said 1 ms for a hit and 5 ms for a miss. |

counts: ok 8, small 17, big 0, issues 27
