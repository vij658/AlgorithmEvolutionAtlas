<!-- V5 · 2026-12-21 22:14 CST -->
# V1: second reader for the origin facts F500 to F526 and F600 to F626

Each row was checked against the page named by its source_id in data/sources.csv, read on 2026-12-21 (Chicago date). No Fact row was changed.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F500 | weak | Xerox PARC, Cedar, the ease-of-use aim and the security aim are not on the named page | the named page is a catalogue abstract: it confirms Birrell, Nelson, 1984 and the RPC subject, nothing more; the full paper was not read |
| F501 | unread | none checked | the named page holds only the abstract; the five parts, stub generation and the runtime duties are not on it, and the full paper was not opened |
| F502 | unread | none checked | the named page is an index to the paper; the eight principles sit in a linked section that is not the named source and was not opened |
| F503 | unread | none checked | same index page as F502; least privilege and separation of privilege are not on it |
| F504 | ok | | date, both prices, no minimum fee and Amazon's own sites on the same storage all match the release |
| F505 | ok | | June 1970, IBM Research San Jose, the three dependencies, trees and networks, n-ary relations all match |
| F506 | ok | | Eindhoven, intricate shared-variable solutions, busy waiting criticised, P and V as stated, one binary semaphore per critical section |
| F507 | ok | | three semaphores (filled, empty, buffer guard) and the waiting rules match the notes |
| F508 | ok | | HOSTS.TXT kept by the NIC, cost growing with the square of hosts, local delays, Mockapetris November 1987, hierarchy and caching all match |
| F509 | ok | | Yorktown, M44/44X as IBM's first experimental virtual machine, IBM Systems Journal June 1966, minimum page loads as a yardstick all match |
| F510 | weak | "stale work" as a cost of background recomputation | the source says a separate refresher is a burden to run and may rebuild items nobody asked for; stale data appears only when a lock holder fails; the rest matches |
| F511 | ok | | per-request early refresh, rising chance near expiry, XFetch, exponential gap, beta default 1, larger beta earlier and safer all match |
| F512 | weak | "90 percent of users" | the paper speaks of 90 percent of access traffic, not of users; authors, July 2010, 5 percent, over 650 networks and the 61,000 / 1,000 / 70 figures match |
| F513 | unread | none checked beyond the headline | the named page is a short abstract with no author shown; it supports only probabilistic balancing being simpler and faster, not the trees, pointers or cost claims |
| F514 | wrong | Reed as the first; readers never waiting | the paper lists Reed 1978 among several who developed the idea formally (Stearns et al. 1976 is earlier) and traces first use to a 1973 Honeywell system; it also notes a reader can still wait in one case |
| F515 | ok | | 17 May 2009, the three services together, public beta |
| F516 | ok | | retail automation, minutes, Availability Zones, the metrics, Auto Scaling on customer conditions and health-checked load balancing all match |
| F517 | ok | | Dean and Ghemawat, OSDI 2004, map and reduce, runtime duties and use by people without distributed experience all match |
| F518 | ok | | hundreds of programs, over a thousand jobs a day, many terabytes on thousands of machines |
| F519 | ok | | Kreps, Narkhede, Rao, LinkedIn, NetDB June 2011, the shortcomings listed and hundreds of gigabytes a day all match |
| F520 | ok | | partitions as appended segment files, offset addressing, consumer pull with own offsets, time-based retention, rewind and at-least-once all match |
| F521 | ok | | October 1986, LBL and UC Berkeley 400 yards apart, 32 kilobits to 40 bits per second, and the packet-conservation rule match |
| F522 | ok | | SIGCOMM 1988, slow-start from one packet, timer using RTT deviation, exponential backoff argued for, halve on timeout and about one packet per RTT growth match |
| F523 | ok | | May 2024, Davis, Peabody and Leach, replaces RFC 4122, database keys, B-tree scatter, odd v1 epoch and MAC address, 16 schemes incl. ULID, Snowflake, KSUID |
| F524 | ok | | 48-bit Unix millisecond timestamp in the top bits, the rest mostly random, sortable by creation time |
| F525 | weak | one author's name is spelled Pflugl | the paper spells it Pfluegl; Teknekron, 1993, around-the-clock trading floors and fabs, subjects, mutual anonymity and over 150 sites all match |
| F526 | ok | | quiet late-2004 beta, production in 2006, no cap on queues or items, 8 KB items, used as a buffer between parts of an application |
| F600 | ok | | Quinlan and Dorward, Bell Labs, 2002, tape and jukebox troubles, SHA-1 names, write-once, free duplicates, full backup as cheap as incremental |
| F601 | ok | | append-only log, rebuildable index, 27.8 and 31.3 percent, totals 59.7 and 76.5 percent, about a decade of data |
| F602 | ok | | exabyte as about 10^14 blocks of 8 KB, collision chance below 10^-20, larger hashes later, client and server can recheck the hash |
| F603 | weak | SOSP 2001 | the paper as fetched does not state its venue or year; the authors, the frozen interactive work, SHA-1 chunk indexes on both sides, skipping chunks the other side holds and the order-of-magnitude saving match |
| F604 | ok | | content-defined cuts, Rabin fingerprint over 48-byte windows, low 13 bits, about 8 KB average, 2 KB minimum and 64 KB maximum |
| F605 | ok | | content-addressable filesystem, key-value core, SHA-1 over type, size and null byte plus content, two-character folders, blobs, trees and commits as stated |
| F606 | weak | hits, 64 barrels and the sorter are not on the named page | the named page is the abstract: it confirms 1998, at least 24 million pages and little academic work on large engines; the indexing detail is in the full paper, not read |
| F607 | unread | none checked | the named page is the abstract only; lexicon, doclists, two-byte hits and the short barrels are not on it |
| F608 | ok | | Kriegel, Poetke, Seidl, VLDB 2000, the three uses, the disk and R-tree problems with long overlapping intervals, Edelsbrunner 1980 |
| F609 | ok | | registration at the first node inside the interval, lower and upper lists, two composite indexes, tree never stored, queries in one SQL statement |
| F610 | ok | | Brodsky, Uber marketplace team, June 2018, open-sourced that year, millions of events a day, surge pricing in hexagons, postal codes and hand-drawn zones |
| F611 | ok | | one neighbour distance against two and three, movement error, 16 resolutions, one seventh per level, 64-bit index, cells within k steps |
| F612 | ok | | specialised systems needing transaction-consistent capture, built 2005, open-sourced 2013, relays, commit order by transaction, bootstrap then catch-up |
| F613 | ok | | milliseconds end to end, thousands of events per second per server, in production since 2011, bootstrap spares the primary |
| F614 | ok | | December 2013, append-only totally ordered numbered records, same log gives same state, many specialised systems, N squared pipelines against one central log |
| F615 | ok | | readers at their own pace with their own position, reads checked against a write's position, crash catch-up, new readers with no source change, over 60 billion writes a day |
| F616 | ok | | 10 November 2014 preview, time-ordered item changes, 24 hours, duplicates removed, cross-Region replication, Redshift analytics, notifications |
| F617 | ok | | create, update and delete records with key and optional images, exactly once, per-item order only, 24 hours, no record for a no-op write |
| F618 | ok | | Chan, Golub, LeVeque; two-pass accurate but two reads; textbook one-pass loses digits and can go negative; Welford, West and Hanson updating formulas |
| F619 | ok | | pairwise merge of batches, order log N storage in one pass, error like log N instead of N |
| F620 | ok | | 4 December 2015, endless sensor stream with no final sum, rolling sum hides change, tumbling, sliding and count windows, memory held until purged |
| F621 | ok | | bulkheads, complete workload copy with no shared state serving a subset, thin router on a key such as customer id, 10 cells leave 90 percent unaffected |
| F622 | ok | | scale out, capped and regularly tested size, largest per-cell load simulated, problems found in one cell, a canary cell, n times the events at one n-th the impact |
| F623 | ok | | the index subsystem split into smaller cells, already planned, moved up to start at once |
| F624 | ok | | 28 February 2017, 9:37 AM PST, billing slowness, playbook command, wrong input, index and placement subsystems, full restarts, 12:26 PM reads, 1:54 PM normal |
| F625 | ok | | slower removal, refusal below minimum required capacity, audit of other tools, no full restart in larger Regions for many years |
| F626 | ok | | protected instances not ended on scale-in, desired count still drops, no protection against health replacement, Spot, Capacity Block end or manual termination, EC2 termination protection separate |

counts: ok 42, weak 6, wrong 1, unread 5
