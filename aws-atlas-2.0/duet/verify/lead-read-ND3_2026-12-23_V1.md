<!-- V1 · 2026-12-23 08:52 CST -->
# Lead read of the ND3 pages: designs DS-051 to DS-075 (25 design walkthroughs)

This is the lead's own newcomer read of 25 design walkthroughs (DS-051 to DS-075). It is NOT an independent read: the lead wrote these pages, so any Duet reader report that arrives is a second opinion and only its report file may be folded. The reader is a newcomer who has met the blocks named in the steps but nothing else. Every term must be said in plain words at its first use, every figure must come from the ask or an earlier line or be worked out where it appears, every line of the ask must be met by a step or be said to be left out, and each Next line must lead into the next Pressure. Every worked number was recomputed, by hand and by the arithmetic checker. Pages marked ok have nothing to change; small means a wording or number-source gap that one clause or sentence closes; no page is big.

The largest gaps were steps that clashed with an earlier step of the same page: DS-054 (calls said to reach pricing in numbers that its own pool of 140 workers would refuse), DS-051 (a share of failures that held for one zone but was said for all three), DS-061 (50,000 batches queued for 35,000,000 awake phones), DS-056 (a line told it was sold out while expired holds were offered again) and DS-073 (browsing said never to stop in one step and to dip in the next).

Several figures had no source or label: the 5 TB and the speed behind 6.9 hours (DS-055), the database load of 3,000 queries a second (DS-056), the 200 ms slowest normal call (DS-054), the 5,000 readings a second a partition takes (DS-070), and the one-hour recovery time that DS-074 claimed to meet without adding any step times.

One reasoning gap needed a real change: on DS-057 one of 15 stateless servers cannot see that a resent message repeats one it never saw, so the repeat check moved to the lane reader that sees the whole channel.

Four Fact ids stood as the subject of a sentence (DS-053, DS-063, DS-072, DS-075) and one Fact (F204 on DS-072) was cited for more than it says; the claim now comes first and the id after it.

Every fix is a clause or a sentence in the lead's own words; no Fact id was added or lost and every page stayed inside 500 to 1,500 words.

Verdicts, in reading order (page | verdict | version of the page that was read):

design-DS-051 | small | V1
design-DS-052 | small | V1
design-DS-053 | small | V3
design-DS-054 | small | V1
design-DS-055 | small | V1
design-DS-056 | small | V2
design-DS-057 | small | V4
design-DS-058 | ok | V3
design-DS-059 | small | V2
design-DS-060 | small | V3
design-DS-061 | small | V2
design-DS-062 | ok | V4
design-DS-063 | small | V2
design-DS-064 | small | V3
design-DS-065 | ok | V2
design-DS-066 | small | V3
design-DS-067 | ok | V2
design-DS-068 | ok | V3
design-DS-069 | ok | V2
design-DS-070 | small | V1
design-DS-071 | ok | V3
design-DS-072 | small | V2
design-DS-073 | small | V2
design-DS-074 | small | V2
design-DS-075 | small | V3

| page | kind | where | quote | why a newcomer stops | what was done |
|---|---|---|---|---|---|
| design-DS-051 | NUMBER | Pressure | "17 percent of requests fail per zone, in all three zones" | If all three zones hold the bad version, half of all requests fail; 17 percent is the share from one zone. | Said half of all requests fail, 17 percent from each of the three zones. |
| design-DS-051 | MATCH | Block | "fetch at once after a random delay of up to 10 s" | Step 4 says an urgent change wants seconds, but the 10-minute bakes still stand, so the step does not give seconds. | Added that an urgent switch-off may skip the bakes with a second person's approval and then reaches every server in about 10 s, and that this removes the wave protection. |
| design-DS-052 | VAGUE | Block | "add a random spread of 10 percent to each lifetime" | Adding 10 percent would spread the rebuilds over 6 s, not the 12 s used; only plus or minus 10 percent gives 12 s. | Said plus or minus 10 percent, 6 s, so the window is 12 s. |
| design-DS-053 | MATCH | Block | "F319 describes a store whose fixed per-partition limits throttled skewed tables" | The fact does not say fixed limits throttled tables; it says a scheme that raised a partition's share only after throttling was replaced, and the id is the subject of the sentence. | Rewrote the clause to say what the fact says, with the claim first and the id after it. |
| design-DS-054 | NUMBER | Block | "a little above the slowest normal call of 200 ms" | The ask says calls normally take 50 ms; the slowest normal call of 200 ms is a new figure with no label. | Said "say 200 ms (invented)" beside it. |
| design-DS-054 | CLASH | Pressure | "2,000 calls become 6,000 a second against pricing's 2,500" | Step 2 already limits pricing to a pool of 140 workers, so 6,000 a second cannot all reach pricing. | Said the 6,000 are offered to the pool, and that even the 140 / 0.05 = 2,800 a second the pool lets through is above 2,500. |
| design-DS-054 | CLASH | Pressure | "2,200 calls a second still reach it" | With a pool of 140 workers held 300 ms a call, at most 467 calls a second go out; 2,200 x 0.3 would be 660 workers. | Said the pool of 140 sends out 140 / 0.3 = 467 calls a second and the other 1,733 of the 2,200 offered are refused at once. |
| design-DS-055 | NUMBER | Pressure | "Restoring from backup takes hours (6.9 hours for 5 TB)" | The 5 TB size and the 200 MB a second speed are in no line of the ask, so 6.9 hours has no source. | Said an invented 5 TB database at 200 MB a second and showed 5,000,000 / 200 / 3,600 = 6.9 hours (DR-147). |
| design-DS-055 | MATCH | Block | "A person now confirms only the database promotion" | Health checks act in 30 s, yet the second run still counts 5 minutes to detect and 7 to verify, and the page never says why. | Said the 5 minutes to detect stay because a person must still be alerted and see the whole Region is gone, and the 7 to verify stay because the payment path is still checked by hand. |
| design-DS-056 | NUMBER | Block | "3,000 × 0.02 = 60 in all" | The 3,000 queries a second and the 20 ms each have no source in the ask. | Said they are invented: 3,000 queries a second reach the database, 20 ms each. |
| design-DS-056 | NUMBER | Block | "With 200 seats held a second" | The 200 seats a second is used here but only set by the waiting room in the next step. | Said it is 100 buyers a second at 2 seats each, the rate Step 5 sets. |
| design-DS-056 | CLASH | Block | "the line is told the concert is sold out" | The line is told it is sold out, yet the Cost says seats from expired holds are offered to the line again. | Said sold out for now, and that those who stay in line are offered the seats that come back when holds expire. |
| design-DS-057 | LEAP | Block | "a server that sees the same key twice returns the id" | Any of 15 servers may take the resend and servers keep nothing, so no one server can see the same key twice. | Moved the repeat check to the lane reader of Step 4, which sees every message of the channel and remembers recent request keys. |
| design-DS-057 | TERM | Block | "lane = hash(channel) mod lanes" | Mod is not said in plain words on this page. | Added: the remainder after dividing by the number of lanes. |
| design-DS-059 | NUMBER | Block | "connections held = 4,800 × 0.01 = 48" | The 0.01 is a query time of 10 ms that is named only in the Cost line below. | Said 10 ms a query, invented, beside the sum. |
| design-DS-060 | MATCH | Block | "read the 100 friends' scores from their stores in parallel" | The ask gives 4,000 friends boards a second, which is 400,000 lookups, but nothing shows the 15 stores take them. | Added 400,000 / 15 = 26,667 reads a second a store, 53 percent of an invented 50,000. |
| design-DS-061 | CLASH | Block | "turns it into 50,000 batch messages of 1,000 phones each" | 50,000 batches are all 50,000,000 phones, but only the 35,000,000 awake phones are sent now. | Said 35,000 batches go on the queue for the awake phones and the other 15,000 wait for Step 6. |
| design-DS-063 | NUMBER | Pressure | "1,200 MB a second of originals and thumbnails on one disk" | The 1,200 MB a second is the originals alone (400 uploads of 3 MB); the thumbnails come on top. | Said 1,200 MB a second of originals, with the thumbnails beside them. |
| design-DS-063 | FLOW | Lenses | "F113 treats message age as an early warning" | A Fact id is the subject of the sentence, so a newcomer reads a code before the claim. | Put the claim first and the id after it. |
| design-DS-064 | NUMBER | Alternatives | "reading an hour of files takes longer than ten minutes" | The claim that an hour of files takes more than ten minutes to read is never worked out. | Worked it: a peak hour is 144 GB, 12 minutes for one reader at an invented 200 MB a second, so a fleet must finish inside ten. |
| design-DS-066 | VAGUE | Block | "one, two and three days and six hours after it ends" | It is unclear whether six hours belongs to the third time only or to all three. | Wrote the three due times out: one day, two days, and three days and six hours. |
| design-DS-070 | NUMBER | Next | "One log cannot take 10 MB a second at one point" | The 10 MB a second appears here for the first time with no sum. | Added 200,000 × 50 bytes beside it. |
| design-DS-070 | NUMBER | Pressure | "If one log partition takes 5,000 readings a second" | Forty partitions at exactly 5,000 a second each leave no headroom, unlike the 70 percent planning used on the other pages. | Said 5,000 is the planned rate, 70 percent of a limit of about 7,100. |
| design-DS-072 | MATCH | Pressure | "A person watching a dashboard misses a slow change (F204)" | The fact says people cannot watch screens reliably; it does not say they miss a slow change. | Said a person cannot be relied on to catch a problem, which is what the fact supports. |
| design-DS-072 | FLOW | Cost | "(F118 describes this two-step way)" | A Fact id is the subject of the sentence and the two steps are never said. | Said what the two releases do, with a bake period between, and put the id after the claim. |
| design-DS-072 | VAGUE | Picture | "about 0.013 percent of requests saw the bug for a few minutes" | 0.013 percent is the share of all requests that fail (1 server in 300 times 4 percent), not the share that reached the new version. | Said 0.013 percent of all requests failed, and showed 1 server in 300 and 4 percent of its requests. |
| design-DS-073 | VAGUE | Cost | "a fleet half as large again as the 6 servers" | It is unclear what half as large again refers to; the cost is nine servers bought where six carry the load. | Said nine servers are bought where six carry the load once a zone is gone, 1.5 times the cost. |
| design-DS-073 | MATCH | Cost | "about 10 orders a second for 30 s" | The ask says no write succeeds for 155 s, so these orders are already in the 4,650 and are not extra; the page did not say so. | Said the 10 orders a second are already inside the 4,650 because no write succeeds until the standby takes over. |
| design-DS-073 | CLASH | Block | "browsing never stops" | Step 3 says a third of requests fail for 30 s, and the finished picture says browsing dips for 30 s. | Said browsing dips for 30 s but never stops. |
| design-DS-074 | NUMBER | Cost | "alarm when the lag passes 60 seconds, well before 300" | The lag is first called a number of positions and then given in seconds; the two were never tied together. | Said 60 seconds is 500 x 60 = 30,000 entries and 300 seconds is 150,000 entries. |
| design-DS-074 | NUMBER | Picture | "the ledger is back within the hour" | The one-hour recovery time is claimed met but no step times are added up anywhere. | Gave an invented budget in Step 7, 15 + 10 + 20 + 2 + 10 = 57 minutes, and used it in the finished picture. |
| design-DS-075 | FLOW | Block | "(F113 treats message age as an early warning)" | A Fact id is the subject of the sentence, and the same id is then given again at the end. | Put each claim first and its id after it. |

counts: ok 7, small 18, big 0, issues 32
