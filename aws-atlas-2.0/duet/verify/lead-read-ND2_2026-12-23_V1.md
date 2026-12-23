<!-- V1 · 2026-12-23 08:41 CST -->
# Lead read of the ND2 pages: designs DS-026 to DS-050 (25 design walkthroughs)

This is the lead's own newcomer read of 25 design walkthroughs (DS-026 to DS-050). It is NOT an independent read: the lead wrote these pages, so any Duet reader report that arrives is a second opinion and only its report file may be folded. The reader is a newcomer who has met the blocks named in the steps but nothing else. Every term must be said in plain words at its first use, every figure must come from the ask or an earlier line or be worked out where it appears, every line of the ask must be met by a step or be said to be left out, and each Next line must lead into the next Pressure. Every worked number was recomputed, by hand and by the arithmetic checker. Pages marked ok have nothing to change; small means a wording or number-source gap that one clause or sentence closes; no page is big.

Four arithmetic slips were found and corrected, each by one figure: a month counted as 730 hours in one line and as 30 days in the next (DS-045, which moves the new bill from 28,092 to 28,292, still a cut of 72 percent), a product written as 86,805 instead of 86,800 (DS-049), a figure that stopped at its integer instead of its sum (DS-050), and a lens that credited two bill lines with the saving of two steps (DS-045).

The larger gaps were on DS-050 (nothing said how a person first sees who is online), DS-047 (a 5-a-second shortfall at an average of 0.05 a second), DS-042 (a fleet that could not carry the peak after the loss of a zone, and a one-minute freshness rule that was broken in Step 4 and never shown to hold again) and DS-039 (a shuffle-sharding claim that did not count the tenants sharing a pair).

Every fix is a clause or a sentence in the lead's own words; no Fact id was added or lost and every page stayed inside 500 to 1,500 words.

Verdicts, in reading order (page | verdict | version of the page that was read):

design-DS-026 | ok | V4
design-DS-027 | ok | V3
design-DS-028 | small | V3
design-DS-029 | small | V4
design-DS-030 | small | V4
design-DS-031 | ok | V4
design-DS-032 | ok | V4
design-DS-033 | ok | V3
design-DS-034 | small | V3
design-DS-035 | small | V4
design-DS-036 | small | V3
design-DS-037 | small | V2
design-DS-038 | small | V2
design-DS-039 | small | V3
design-DS-040 | small | V4
design-DS-041 | small | V3
design-DS-042 | small | V1
design-DS-043 | small | V1
design-DS-044 | small | V1
design-DS-045 | small | V1
design-DS-046 | ok | V1
design-DS-047 | small | V2
design-DS-048 | ok | V3
design-DS-049 | small | V2
design-DS-050 | small | V1

| page | kind | where | quote | why a newcomer stops | what was done |
|---|---|---|---|---|---|
| design-DS-028 | TERM | Block | "node = hash of the key mod 20" | Mod is never said in plain words, and Step 1 and the title of Step 2 rest on it. | Added: the remainder after dividing the hash by 20. |
| design-DS-029 | CLASH | Cost | "3,333 page renders a second at the origin" | 2,500 misses a second is the 95 percent hit rate of Step 2; 3,333 more on top makes 5,833, a hit rate of 88 percent, and the page never says so. | Added the total (5,833 a second) and the hit rate over all requests (1 − 5,833 ÷ 50,000 = 88 percent); the performance lens now says 88 percent of requests and the renderer at 167 a second. |
| design-DS-030 | TERM | Block | "a hash of the series mod 16" | Mod is never said in plain words on this page. | Added: the remainder after dividing by 16. |
| design-DS-034 | MATCH | Block | "a search for a week reads a short ordered range" | The ask gives 2,000 searches a second, but no step shows the store can take them. | Said a week is 7 records, so 2,000 searches a second are 14,000 small reads a second, about 2.8 a second for each of 5,000 hotels. |
| design-DS-035 | NUMBER | Block | "each of 20 ingest servers keeps a running sum" | The fleet of 20 comes from nowhere, yet the crash loss of 5,000 events later rests on it. | Said the 20 servers are an invented fleet taking 5,000 events a second each (100,000 / 20). |
| design-DS-036 | NUMBER | Block | "At about six windows open per page" | Neither the six windows nor the 50 bytes an open count takes (the ask says 20) is explained. | Said six is the current minute plus five waiting out the allowance, and that 50 bytes is an assumed in-memory size that includes the key. |
| design-DS-036 | NUMBER | Block | "split into shards by a hash of the page address" | The peak is never turned into a number of shards, so the home page being too big for one shard cannot be seen. | Added 173,611 × 500 bytes = 86.8 MB a second, 124 shards at an invented 1 MB each planned at 70 percent, and the home page at about 8.7 MB a second, twelve times one shard. |
| design-DS-037 | MATCH | The ask | "50,000 reads and 5,000 writes a second" | The rates are used for the record lookups only; no step shows that the 1,500 disks carry the bytes. | Added to Step 3: 50 GB a second out plus 15 GB a second in over 1,500 disks is 43 MB a second each, against an invented 200 MB a second a disk. |
| design-DS-038 | TERM | Block | "the data key is stored wrapped by a master key" | Wrapped is not said in plain words at its first use on this page. | Added: wrapped means encrypted by the master key. |
| design-DS-038 | NUMBER | Pressure | "millions of reads a second" | The ask has no request rate, so the millions have no source. | Added an assumed 100 requests a second on each of 20,000 servers, which is 2,000,000. |
| design-DS-038 | CLASH | Cost | "A leaked secret stays usable on servers for up to an hour" | Step 4 keeps an old value valid for 24 hours, so a leaked secret staying usable for an hour contradicts it, and the real cost of the one-hour cache is failed calls. | Said an emergency change skips the 24-hour overlap, so the leaked value dies at once and servers still holding it fail their calls for up to an hour. |
| design-DS-039 | VAGUE | The ask | "the service takes 10,000 requests a second" | Takes could mean receives or can take; the next clause says it carries 6,000. | Said "can take" for the capacity. |
| design-DS-039 | NUMBER | Pressure | "200 report calls a second at 100 times the work" | That 200 heavy calls fill every worker is never worked out against the capacity. | Added 200 × 100 = 20,000 normal calls of work a second, twice the 10,000 the service can take. |
| design-DS-039 | NUMBER | Block | "give each tenant its own pair of workers" | With 500 tenants in a cell and 45 pairs, tenants cannot each have their own pair, and a poison request still hurts those that share its pair, which the page never counts. | Said the pair is picked by a hash, the ten workers are assumed, and a poison request hurts about 500 / 45 = 11 of the cell's 500 tenants. |
| design-DS-040 | CLASH | Alternatives | "A fixed fleet sized for the burst" | A fleet sized for the burst is 10,000 handlers by the ask, not the 3,000 given, and idle most of the day is not worked out. | Said a fixed fleet at the same 3,000 ceiling, with only 50 × 2 = 100 busy at the usual rate and 2,900 idle. |
| design-DS-041 | MATCH | Block | "never changed after they land (F002)" | The fact is about durability across zones, not about files never changing, so the id sits after the wrong claim. | Put the durability claim next to the id and said in plain words that nothing changes the files after they land. |
| design-DS-041 | NUMBER | Block | "The saving is the share moved times the storage line" | The saving is the share of the cost that the move cuts, not the moved share of the whole line, and no share is worked out. | Added the bytes old enough to move (about 1,550 TB of 2 PB, 78 percent) and made the saving that share times the price drop between classes. |
| design-DS-042 | MATCH | Block | "ten or more over two zones behind one balancer name" | The ask says one zone may be lost, but ten machines over two zones leave five, half of what the peak needs. | Said ten in each of two zones, twice the machines the peak needs, so one zone alone carries it. |
| design-DS-042 | NUMBER | Pressure | "Say one store answers 2,000 reads a second" | The primary takes 1,389 price writes with no capacity given, and the few thousand hot products here become 20,000 in Step 3. | Counted the store as 2,000 operations a second, reads or writes, so the writes use 69 percent of it; made the hot set 20,000 of 5,000,000 from the start. |
| design-DS-042 | MATCH | Cost | "Three subscribers make 1,389 × 3 = 4,167 deliveries a second" | A price is shown never to be more than a minute old only until Step 4 breaks it, never again, and the third subscriber is never named. | Said a price is now at most the edge 30 s plus the event delay old, falls back to 90 s only if an event is lost, and named the three subscribers. |
| design-DS-042 | CLASH | Alternatives | "It wins below about 2,000 views a second" | Below 2,000 views a second one store does the job, so replicas without a cache cannot be what wins there. | Said it wins when views spread over so many products that a cache would mostly miss. |
| design-DS-042 | NUMBER | Lenses | "check whether three would do" | The page leaves open whether three replicas would do, but its own figures answer it. | Worked it out: 6,944 / 2,000 = 3.5, so four, and three would not do. |
| design-DS-043 | VAGUE | Pressure | "the far half pays 120 ms a call" | The ask names the farthest users at 120 ms, not a half of all users. | Said the farthest users pay the 120 ms. |
| design-DS-044 | VAGUE | The ask | "Sixty teams ship about 300 deployments a day" | Sixty teams become sixty services in the next line without a word on how. | Said one service for each team. |
| design-DS-045 | NUMBER | Block | "Compute falls to 320 × 30 × 1.50 = 14,400 dollars" | The bill line counts a month as 730 hours but this sum counts 30 days, so the saving is 200 off; the final total follows it. | Made it a third of 43,800, since 320 / 960 = 1/3: 14,600 dollars, saving 29,200; the final total is 28,292, still a cut of 72 percent. |
| design-DS-045 | NUMBER | Lenses | "compute and storage, give 65,500 of the savings" | The 65,500 is the saving of two steps, not of two bill lines, since compute also loses 2,628 to the commitment. | Named the two levers and worked it: 29,200 + 36,100 = 65,300 of the 71,708 saved. |
| design-DS-047 | NUMBER | Block | "If a server writes 100,000 messages a second" | The writing speed of a server has no source. | Labelled it an invented speed. |
| design-DS-047 | NUMBER | Pressure | "takes 5 messages a second fewer than it is sent" | A fan gets about 0.05 messages a second on average, so a shortfall of 5 a second cannot happen unless the page says where 5 comes from. | Made 5 a second the invented rate of the busiest minute of the final, set against the average of 0.05, and called the buffer filling a backlog. |
| design-DS-047 | LEAP | Referee | "25 percent of goals meet one slow server" | The referee gives the 25 percent but never says what it means for the one-second promise. | Said that for those goals only the fans of that one server, 1 in 29, see the update late. |
| design-DS-049 | NUMBER | Pressure | "say, 300 GB of fast storage per machine (invented)" | A shard index of 300 GB fills a 300 GB machine exactly, with no room to grow. | Made the machine 400 GB filled to 75 percent, which is the same 300 GB usable and still 50 shards. |
| design-DS-049 | NUMBER | Pressure | "50 shards = 86,805 shard requests a second" | 1,736 times 50 is 86,800, not 86,805. | Corrected to 86,800. |
| design-DS-050 | NUMBER | Pressure | "50,000 list opens a second would make 50,000 × 200" | The rate of list opens has no source in the ask. | Labelled it an invented rate. |
| design-DS-050 | LEAP | Block | "the connection servers that hold that person's online friends subscribe" | Pushes keep dots current but nothing says how a person sees who is online at the start; connection servers are not explained; 11,574 times 40 is 462,960. | Added the one-time fetch of 200 statuses on coming online (5,787 a second, 1,157,400 lookups), explained connection servers in plain words, corrected the deliveries and compared the total with 10,000,000. |
| design-DS-050 | CLASH | Alternatives | "but 10,000,000 lookups a second when lists are open" | The 10,000,000 is the cost of list opens alone, not of polling every 30 s. | Said asking at every open already costs the 10,000,000 a second and polling open lists adds more. |

counts: ok 7, small 18, big 0, issues 34
