<!-- V3 · 2026-12-23 02:56 CST -->
# AR-04 · Several zones

## How we got here

In rung 3 every copy sat in one zone, and the zone itself was the trouble: it fails as a whole, for about 2.67 hours a year (DR-310), three times the 52.6 minutes that 99.99 percent allows. Copies help only where they fail for different reasons (Q06), and a zone is where the reasons are shared (M01). So the same machines move apart, every tier into more than one zone.

## The design

The program servers are spread over three zones in equal numbers, with a balancer node in each, and the health checks of rung 2 take a failed zone out of rotation (**B-zone-spread**). The database is one primary, so what moves is its copy: the standby goes to another zone (**B-multi-az-service**). Every layer needs a copy in at least two zones, because one layer left in a single zone returns the whole chain to that zone's availability. On AWS, RDS Multi-AZ keeps its standby in another zone and copies to it synchronously; on a failure it repoints the database name to the standby, typically in 60 to 120 seconds (F733, F734).

A spread fleet helps only if the machines left can carry the load. Nobody can count on starting new ones in the hour a zone is lost, because starting machines is a control-plane call that many customers make at once (M07). So the spare is already running (**B-static-stability**): with three zones, ordinary load stays within two thirds of capacity, and the other two take over a lost one. The tools that remove machines must not undo this, so the fleet has a floor sized for the peak with a zone lost, and every tool checks it, refuses to go below it and removes slowly (**B-capacity-floor**).

Last, the targets become numbers (**B-recovery-objectives**): how long Notes may be down after a failure, and how much recent data it may lose. This design can promise no acknowledged write lost, by our reading of F733, and a takeover in 60 to 120 seconds; a tighter target needs more than this rung. Together this is the multi-zone type.

## The numbers

These figures are assumptions of the walk, not facts about AWS. A zone fails alone with a chance of 0.03 percent, which is invented, and failover time is not in the sums.

- Rows: a user adds 0.4745 MB of rows a year, the photos being in the object store, and the disk holds 800 GB = 800,000 MB, so 800,000 / 0.4745 = 1,685,985.2: 1,685,985 users (DR-313).
- Up: a program server needs its zone and itself, 0.9997 × 0.999 = 0.9987003, so all three are down together with chance 0.0012997³ = 0.0000000022. A database machine also needs its volume, 0.9987003 × 0.999 = 0.9977016, so both are down together with chance 0.0022984² = 0.0000052826. Up = (1 − 0.0000000022) × (1 − 0.0000052826) = 0.9999947152 (DR-314).
- Down: 0.0000052848 × 525,600 = 2.78 minutes a year (DR-315), against the 52.56 allowed.

The breaking point is the data, at 1,685,985 users.

The floor. 25 program servers carry 1,728,000 users and 24 carry 1,658,880, so 1,685,985 users need 25. With one zone of three lost, two thirds are left: ceil(25 ÷ (2/3)) = ceil(37.5) = 38 servers (DR-332), in zones of 13, 13 and 12, and losing a zone of 13 leaves exactly 25. That is 13 more, 52 percent extra; over two zones it is 50, over four ceil(25 × 4/3) = 34 (DR-333).

The failovers. The sum spends 2.78 of the 52.56 minutes, leaving 49.78 (DR-334). At 120 seconds a failover, 24 of them take 48 minutes and fit, and a 25th does not (DR-335).

What if: a disk of 2 TB (DR-366), a target of 99.95 percent (DR-368).

## What breaks next

Q01 says an amount divided by a rate is the time it lasts, and the rows of 1,685,985 users fill 800,000 MB in a year. That comes before the processor: the primary could still take the writes of 4,320,000 users (DR-312). More copies do not help, because D04 says copies that apply the same operations in the same order end equal: each holds every row. The rung also costs money and care: traffic between zones is billed, 13 servers' worth of spare is paid for, and a failover nobody has tried is a guess. The next rung, AR-05, splits the rows over several primaries, each keeping a part.

## Alternatives and skips

- One zone and a fast restore. It costs the 2.67 hours a year of DR-310, which is fine when a few hours of downtime are acceptable and the bill matters more.
- Two zones or four instead of three. Two is less to run, but the floor above doubles the fleet to 50 servers against 38; four lowers it to 34 and adds traffic between zones.

## Referee

ArLadder lists every up and down state of the ten parts (three zone events, three program machines, two database machines, two volumes) and matches the product of the tier sums to a billionth. It also finds both database machines in one zone over 50 times worse, and counts the disk day by day to reach 1,685,985. The sums of DR-332 to DR-335 are drills that the check recomputes.
