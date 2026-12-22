<!-- V2 · 2026-12-21 22:11 CST -->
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

counts so far (rows F500 to F519): ok 12, weak 3, wrong 1, unread 4
