<!-- V2 · 2026-12-23 15:03 CST -->
# Lead check of the Duet second reads: Fact rows (seats V7 to V11), chapter 2 (seats C4 and C5) and the page findings (AD4 and RD3)

V2 replaces V1 as a whole: it adds the page findings and closes the last open line of V1.

The lead took each item that a Duet reader called weak or unread and held it against the page it cites, by fetch or search, between 14:36 and 14:56. A fetch gives a summary, not the page, so a row was changed only where a second read agreed or the page said so plainly. Every changed claim was cut back to what the source supports; no row was widened.

## Fact rows

| row | seat | Duet said | what the lead found | outcome |
|---|---|---|---|---|
| F113 | V7 | weak | The early-warning figure is the age of a message at its first delivery attempt, an AWS IoT metric. Message age in general only shows quickly that systems are behind. The alarm on dead-letter contents and the consumer heartbeat before the visibility timeout ends are on the page. | claim narrowed; the pages 5-B-queue, 5-B-dead-letter, DS-075, DS-040 and DS-063 reworded to match |
| F015 | V7 | weak | The page offers jitter as an optional extra ("you can also use jitter"), so the row's wording stands. | unchanged |
| F315 | V8 | weak | Delayed-t consistency is a weaker ordering promise than the stronger claim the row first made. The Duet read and the lead's fetch agree. | claim narrowed |
| F320 | V8 | unread | The full text was read through a university course copy: the second method sets d bits, rejects an item if any bit is clear, can wrongly accept, and a small share of errors buys a much smaller area. The cited page holds the abstract only. | row correct; its note now says how it was read |
| F473 | V9 | weak | The rule is chosen per pair of producer and reader, from how often the reader looks against how often the producer posts; the experiments used a threshold of 3. | rule sentence rewritten; page 4-B-fan-out-read reworded; the claim is 90 words, the limit |
| F986 | V10 | weak | The post says the volumes could not readily be used as a file system. The sizes (160 GB to 1.7 TB and 1 GB to 1 TB), several volumes to an instance, and snapshots kept in S3 all match. | softened; the source title in sources.csv corrected, because it differed from the page's own title |
| F883 | V10 | weak | The cache is updated only after the table write succeeds, so a failed write leaves it as it was (implied, not stated). Write-around suits data written once and never read. "Currently not a write-back cache" is the post's own time word. | claim edited; page 3-B-write-policy reworded |
| F885 | V10 | weak | The post mentions no health checks and no failover of a Region. It says that when each record set holds records from different zones, clients keep alternatives if a zone fails, provided their DNS clients retry. | claim edited; page 7-B-global-routing reworded |
| F984, F985 | V10 | unread | A second read of a translated wiki copy of the Sagas report confirms both rows. | unchanged; read through a copy |

## Chapter 2 (seats C4 and C5)

| finding | what the lead found | outcome |
|---|---|---|
| the cost of a user-day when feeds are filled on write left out the post's own write | The model day has 4 writes (the post and 3 reactions). The cost is 0.2256 core-seconds, not 0.2216, and a shard carries 306,382 users, not 311,913. Shards (33), servers (145), machines (211), the 4.74 days and the cells (4 shards, 270 machines) do not change. With 400 followers a shard carries 162,406 and ten million users need 62 shards. | DR-319, DR-320, DR-321, DR-348, DR-372, the AR-06, AR-08 and AR-09 pages, the rung rows, DESIGN-CH2 and the referee corrected; the referee stays at 268 checks, 0 failing |
| two failure rates for one machine | DR-322 says a machine fails once in 1,000 days; DR-324 said a shard fails over once a year. A shard's primary is a machine, so DR-324 now uses 1,000 days: a failover about every 30.3 days across 33 shards. DR-346 already used 1,000 days; DR-347 is per failover and does not change. | DR-324, AR-07 and AR-08 pages, the AR-08 row, the referee corrected |
| disk claim of AR-06 had no feed size behind it | With unbounded feed rows the disk would limit a shard first, near 235,000 users. A feed of 200 entries of 40 bytes (invented) is 8 KB a reader, so 306,382 readers hold 2.45 GB, under 1 percent of 800 GB. | DR-380 added and checked in the referee; the AR-06 page and DESIGN-CH2 say so |
| a missing failure and repair row in the model | One failure in 1,000 days with about a day of repair is 1 / 1,001, 99.9 percent. | two rows added to the model table of DESIGN-CH2 |
| "two machines in series" was three parts | AR-01 is right (three parts, 0.997003). DESIGN-CH2 and the AF-02 type row said two. | both reworded |
| the zone factor | It enters the sums from AR-03; AR-00 to AR-02 count machines and volumes only (with the zone, the AR-01 series would be 0.9967). | one sentence added to DESIGN-CH2 |
| two voters in common | DR-379 added: two majorities of three share at least one voter, 2 + 2 − 3 = 1, which AR-08 now cites beside DR-344. | added |
| smaller notes | DR-349 says why ten cells need 26 more machines; DR-350 title says one cell of ten fails a tenth; DR-352 note says the cell figure is AR-04's; DR-362 and DR-363 tag Q05, as DR-306 does; DR-370 to DR-372 say the order of the rungs holds and that the average accounts followed equals the average followers in a closed graph. | changed |
| the type rows | AF-01 names object storage beside two tiers; AF-03 says one program server stops everything when it fails; AF-06 says the program tier runs in three zones. | changed |

## Considered and not applied

- C4's seven missing types, and the type rows AF-18, AF-20 and AF-23: left for a later read of the types.
- C4's eleven blocks whose rule of need was not checked: B-least-privilege, B-encryption-keys, B-autoscaling, B-recovery-objectives, B-range-partition, B-fan-out-read, B-hot-key-split, B-change-stream, B-delayed-work, B-outbox, B-lease-fencing. Not yet read by the lead.
- C4's four steps that a rung does not force (AR-00 to AR-01, AR-07 to AR-08, AR-08 to AR-09, AR-09 to AR-10): the pages say what each step buys; they stay.
- The explanation-only findings of RD1 and RD3 that need words on pages that sit at the cap of 700 (listed below), left open.

## Page findings (AD4 and RD1 to RD3)

| page | reader said | what the lead found | outcome |
|---|---|---|---|
| design-DS-060 | AD4, weak | Step 3 makes a global rank a sum over all 4 shards, so with both copies of one shard lost every other rank also misses the players held there; the page said only that a quarter of players have no rank. | sentence repaired (1,497 of 1,500 words) |
| 6-B-load-shedding | RD3, a leap | The wait of a new request passes 1 s when 100 are queued, which at 30 more arrivals a second than service happens at 100 / 30 = 3.3 s, and the block referee says 3.33 s; the page said about 4 s. | 3.3 s |
| 6-B-recovery-ladder | RD3, a clash | Rungs 2 and 3 start or scale machines, a control-plane act that F439 lists and B-static-stability calls hardest in a big event; the page never said so. | Breaks when says it; the runbook is named in plain words; the third picture is no longer a flat tyre; the Story is shortened to pay for the words (the Fact lines are untouched) |
| 6-B-retry-jitter | RD3, a leap | The figure is right: with half of all tries failing, one layer makes 1 + 1/2 + 1/4 = 1.75 tries a call, that call then fails 1 time in 8, and the layers above add about 14 percent, 2.0 in all. | open: the page has no spare word; the fix is one explaining clause paid for by a shorter Picture |
| 3-B-write-policy | RD1, a leap | The sentence is right: of the 6 interleavings of two writers' two steps, opposite orders end unequal in 4 and the same order still in 2 (one writer overtakes the other between its steps); only one writer at a time always ends equal. | open: the page has 1 spare word; the fix needs about 10 |
| 1-B-thread-coordination | RD1, a leap | 75 percent waiting is right: 8 threads do 8 units of work, 4 of them one at a time under the lock, so 4 units pass and each thread is busy 1 of 4. | open: the page has 2 spare words; the fix needs about 20 |
