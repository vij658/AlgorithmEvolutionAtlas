<!-- V4 · 2026-12-23 14:25 CST -->
# V10: second reader for the newest facts (F980 to F997, then F880 to F895)

Each source was fetched again by this reader and compared part by part with the claim. Nothing in data/ was changed. A row that rests on a part of the source this reader could not read is marked unread, and the line says which part.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F980 | ok | nothing | The whitepaper's continuity section defines both objectives this way, says the organization defines them, and speaks of the business setting its maximum permissible delay. |
| F981 | ok | nothing | The same section has the impact analysis on internal and external customers, the payday example, the cost test with regulation as a second driver, and zones far enough apart that common disasters hit one. |
| F982 | ok | nothing | The paper lists incremental scalability one host at a time, MD5 to a 128-bit id, the first node clockwise, the two flaws of random positions and the fix of several positions per node. |
| F983 | ok | nothing | The paper uses a 15 percent threshold, 24 hours in 30-minute windows, about 20 percent out of balance at low load (an eighth of peak) and near 10 percent at high load. |
| F984 | unread | body of the report not readable | The catalogue abstract confirms long-lived transactions holding resources and delaying others; the examples, the airline booking and the fourth-power deadlock result are in the body, and the linked PDF is a scan with no text this reader could open. |
| F985 | unread | body of the report not readable | The abstract confirms interleavable steps, compensating transactions and the all-or-compensate guarantee; the order Cj down to C1 and the point that a compensation undoes meaning rather than state are in the unreadable body. |
| F986 | weak | "could not use either as an ordinary file system" | The post says applications could not readily use S3 or SimpleDB as a file system, which is softer; the sizes 160 GB to 1.7 TB and 1 GB to 1 TB, several volumes, independence from the instance and snapshots to S3 all match. |
| F987 | ok | nothing | The post of 20 August 2008 gives the three patterns from Amazon's own analysis and every volume property in the row. |
| F988 | ok | nothing | The RFC of February 1996 gives both concerns, calls routing overhead the more pressing one, and sorts hosts into the three kinds with only the third needing unique addresses. |
| F989 | ok | nothing | The three blocks, the mediating gateways and both renumbering costs are as the row says. |
| F990 | ok | nothing | The post of 30 June 2020 names the re:Invent 2019 preview, the serverless services, the connection problem and the return of idle connections to the pool. |
| F991 | ok | nothing | The RFC of September 1993 gives the three problems with 254 and 65534 hosts, and aims the plan mainly at the first two as a short-term step. |
| F992 | ok | nothing | Topological allocation through providers, one aggregate route, network number plus mask with longest match, and the two failures of aggregation (several providers, a provider change that punches a hole) are all in the RFC. |
| F993 | ok | nothing | The post of 12 December 2013 has primary-key queries, local indexes since April 2013, the two workarounds and every property of a global index in the row; the note is right that it says nothing of when index updates happen. |
| F994 | ok | nothing | Delay queues with the 120-second example, per-message timers through both send calls and the 0, 60, 120, 180 second stagger are all in the post; the page this reader saw is dated 20 October 2011 and signed by Jeff Barr. |
| F995 | ok | nothing | The post of 12 November 2014 names the four services and the two RDS engines with AWS-managed master keys, and every control in the row, CloudTrail logging included. |
| F996 | ok | nothing | The post of 13 December 2009 gives the three ways to buy as the row says, capacity in the chosen zone included. |
| F997 | ok | nothing | Price per type per Region from supply and demand, paying the Spot Price not the bid, termination above the bid, the three workloads and saving state to EBS or S3 all match. |
| F880 | ok | nothing | The March 1984 column opens with Martin's question in a conversation on software engineering, reaches about half a cubic mile, has the almanac's 0.4 in a footnote, and tells the 120-second minute story. |
| F881 | ok | nothing | Vyssotsky's factors of two, four or six and two or four, Roebling's six-fold bridge, the two closing principles and the advice to double-check quick sums and do them early are all in the column. |
| F882 | ok | nothing | The post of 28 June 2017 by Joseph Idziorek contrasts the side cache, including the two-step dance phrase, with an in-line read-through/write-through cache that needs no cache code. |
| F883 | weak | "the cache is left alone"; "DAX is not a write-back cache" | The post says DAX updates its cache only after DynamoDB succeeds and returns the error on failure, but never says in words that the cache stays unchanged; and it says DAX is not a write-back cache currently, which the row states as permanent. |
| F884 | ok | nothing | The post of 21 March 2012 has lowest-latency Region routing, the CloudFront technology, anonymous measurements kept in RDS and tables to almost every network. |
| F885 | weak | "does not mention health checks or failover" | The weighted 1 percent start, raised over time, is in the post's example; it has no health checks, but it does remark that other records remain for clients when a zone is unavailable, which touches failover. |
| F886 | ok | nothing | The post of 24 March 2015 has new objects copied to another Region, the four reasons, versioning on both buckets, existing objects not copied and no stated time for a copy. |
| F887 | ok | nothing | The post of 29 November 2017 has two or more Regions with multi-master writes, last write wins by an item timestamp, asynchronous replication through Streams, typically within one second, and the two replication metrics. |
| F888 | ok | nothing | The chapter, copyright 2018, defines burn rate against the objective with 1 spending the whole budget by the end of the window, names the four judging attributes, and gives 15 days at rate 2 and 3 days at rate 10. |
| F889 | ok | nothing | The recommended table has pages at 14.4 over 1 hour and 6 over 6 hours and a ticket at 1 over 3 days (2, 5 and 10 percent), with short windows a twelfth as long, which the chapter calls a good guideline. |
| F890 | ok | nothing | The post of 24 June 2019 has one place through console, API or command line, 90 services at launch, the move to the word quotas for more control, tracked increase requests and a free service. |
| F891 | ok | nothing | The Lambda example, the usage graph, the console request passed to customer support for extra review and the alarm at 80 percent of the default quota are all in the post. |
| F892 | ok | nothing | Tod Golding's post of 25 September 2020 introduces the whitepaper, calls isolation fundamental and describes silo, pool and bridge as the row does. |
| F893 | ok | nothing | The pool and silo trade-offs, the shared identity, onboarding, metering and operations that keep a silo SaaS, noisy neighbours as a reason for per-service choices and the brief mention of tiers all match. |
| F894 | ok | nothing | The readable first pages show the abstract naming store-through versus copy-back updating, and the contents list section 2.5 as write-through versus copy-back; the body of that section was not visible. |
| F895 | ok | nothing | The post of 4 March 2025 by Paul Brodsky gives about 203,000 km per second, about two thirds of vacuum speed, round-trip delay in milliseconds as the usual measure and about 10 ms per 1,000 km for a segment. |

counts: ok 29, weak 3, wrong 0, unread 2
