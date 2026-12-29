<!-- V2 · 2026-12-29 01:09 CST -->
@@color blue

@@block 4 copies "Copies nearby" AR-03 "Keep recent answers in a cache, let copies of the database answer reads, and keep photos near the users: the database carries seven times more and more, and then the new uptime target is missed because every copy stands in one zone." needs=ax:amdahl,ax:parallel,ax:order

::: guess title="Nine reads in ten from memory"
Rung 3 ended at one database that answers everything: 96 of the 100 calls of a user are reads, and many of them ask for the same thing again and again. Put a **cache** beside the program machines, a store in memory that keeps recent answers, and say that it answers 9 reads in 10. A user costs the database 376 ms of work a day, 360 for the reads and 16 for the writes, and the database carried 183,829 daily users.

(a) How many daily users can the database carry with the cache? <span class="blank">&nbsp;</span><br>
(b) Suppose that something else answers every read, so that the primary only writes. What is the most it could carry, with any number of copies? <span class="blank">&nbsp;</span><br>
(c) From 500,000 daily users the target is 99.99% a year. Does the design meet it, yes or no? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 3 made the program tier easy to copy and left one part that cannot be: every read and every write still goes to the one database. A copy of something that is *written* is hard, because the copies must agree. A copy of something that is only *read* is easy, as long as it may be a little old. Rung 4 makes three copies of that kind.

A **cache** is a store in memory, small and fast, beside the program machines. It keeps the answers that were asked for lately. A read asks the cache first. If the answer is there, a **hit**, the database never hears of the read. If not, a **miss**, the program asks the database, keeps the answer in the cache and returns it. A write changes the database and then deletes the entry, so that the next read fetches the new value. The cache is smaller than the data, so it forgets what was used least recently, and every entry has a **lifetime**, after which it is dropped. The lifetime is the longest that an answer from the cache can be out of date.

The reads that miss go to **read replicas**: copies of the database that apply every change of the primary in the same order (Law 12), a moment later. Read capacity grows with the number of replicas. Write capacity does not, because every write still goes to the primary and is then replayed by every copy. A replica is a moment behind, so a user who has just written reads from the primary for a little while, to see their own note.

Photos rarely change, and a changed photo is stored under a new name, so a copy of a photo is never out of date. An **edge cache** keeps photos near the phones, and the object store hears only of the misses. Sessions move too: what a call must remember about the caller leaves the database row for the cache, with an expiry as long as the idle timeout, so the session reads that worried rung 3 land in memory and not in the database.

@@fig arch copies | Rung 4. A call reaches a program machine through the balancer. The program machine asks the cache first, sends a write to the primary and a read that missed to a replica, and the standby and the replicas follow the primary. Photos reach the phones through an edge cache. The cache and every copy of the database stand in the same zone as the program machines.

**What it buys.** *Load.* A user costs the database 360 ms for reads and 16 ms for writes. If a share h of the reads hit the cache, it costs 360 × (1 − h) + 16. At h = 90% that is 36 + 16 = 52 ms, and the limit moves from 183,829 to 1,329,230 daily users. It is 7.2 times and not 10, because the cache cannot answer a write: the 16 ms stays, and Law 8 says what a part that stays does to a speed-up. With replicas taking every read, the primary has only the 16 ms of writes, and nothing that only reads can lift it above 376 ÷ 16 = 23.5 times, which is 4,320,000. *Price.* The cache is the cheaper copy. To answer the reads of 4,320,000 daily users the replicas alone would need 23 machines, and with a cache that hits 9 in 10 they need 3.

In symbols: users = 69,120,000 ÷ w, where w is the database work of a user-day in ms and 69,120,000 = 4,000 × 0.6 × 86,400 ÷ 3. With w = 360 × (1 − h) + 16: h = 0 gives 69,120,000 ÷ 376 = 183,829; h = 0.9 gives 69,120,000 ÷ 52 = 1,329,230; h = 1 gives 69,120,000 ÷ 16 = 4,320,000.

**What it costs.** *Answers can be old.* An answer from the cache is as old as its lifetime, and an answer from a replica as old as its lag. Deleting the entry on a write does not close every gap: a reader that fetched the old value just before the write can store it just after the delete, and it stays until its lifetime ends. *The cache is now load-bearing.* At 500,000 daily users the database is busy 38% of its limit with the cache and 272% with an empty one. A cache that has just started, or has lost its memory, sends the database more than it can take, and a database that is asked for more than all its cores does not merely slow down: its queue grows without end (Law 4). When a popular entry expires, many callers miss at once and all ask for the same row, a **stampede**, and the cure is to let one caller rebuild the entry while the others wait or take the old value. *There are more parts in every read's path*, each of which can fail, and what only the cache holds, the sessions, is lost with it: everyone logs in again.

The program counts, for a few hit shares, the work that the database is left with and the users it then carries, finds by trying the smallest hit share that carries 500,000 users, and counts the replica machines for the reads with and without a cache. The costs are in microseconds, thousandths of a millisecond, so that every hit percent gives a whole number, and the borrowed `usersFor` is given a cost and a number of machines that are both 1,000 times larger, which gives the same answer. The last table is the sum of rung 3 again, in ppb, with one more part that every copy shares: the zone.

```java ex=copies1
//@borrow work

static final long ONE = 1_000_000_000;          // parts in a billion (ppb)
static final long UP = 999_000_000;             // a machine or a volume: up 99.9%
static final long ZONE_UP = 999_700_000;        // a whole zone: up 99.97% (invented)
static final long MONTH_MS = 2_592_000_000L;    // milliseconds in a 30-day month
static final long YEAR_MS = 31_536_000_000L;    // milliseconds in a 365-day year
static final long MONTH_TARGET = 999_000_000;   // 99.9% a month, from 10,000 users
static final long YEAR_TARGET = 999_900_000;    // 99.99% a year, from 500,000 users
static final long CROWD = 500_000;              // the users from which the year counts

static long percent(long part, long whole) {    // part of whole, rounded, in percent
    return (200 * part + whole) / (2 * whole);
}

static long readMicros(long hit) {              // work of the reads that miss, per
    long reads = 24 * FEED_MS + 72 * LIGHT_MS;  // user-day: 360 ms, in microseconds
    return reads * 10 * (100 - hit);            // the hits never reach the database
}

static long costMicros(long hit) {              // the reads that miss, plus the writes
    return readMicros(hit) + 4 * WRITE_MS * 1000;
}

static long carries(long hit) {                 // users the database carries
    return usersFor(costMicros(hit), 1000);     // cost and machines both 1000 times
}

static long replicas(long users, long hit) {    // machines to answer the misses
    long one = usersFor(readMicros(hit), 1000); // users whose misses one machine takes
    return (users + one - 1) / one;             // rounded up
}

static long chain(long a, long b) {             // two parts in a row: multiply the ups
    return a * b / ONE;
}

static long copies(long up, int k) {            // k copies: down only if all k are
    long down = ONE - up;
    long all = down;
    for (int i = 1; i < k; i++) {
        all = all * down / ONE;
    }
    return ONE - all;
}

static long design(int k) {                     // k copies of each tier, in one zone
    long programs = copies(UP, k);
    long databases = copies(chain(UP, UP), k);  // a copy is a machine and a volume
    return chain(ZONE_UP, chain(programs, databases));
}

static long seconds(long up, long periodMs) {   // seconds down in that time, rounded
    return (periodMs * (ONE - up) / ONE + 500) / 1000;
}

public static void main(String[] args) {
    long before = carries(0);                           // rung 3: no cache
    System.out.println("reads " + (24 * FEED_MS + 72 * LIGHT_MS) + " ms, writes "
                       + 4 * WRITE_MS + " ms, carried with no cache: " + before);
    System.out.println();
    System.out.println("hits  database ms  carries  times no cache");
    int[] hits = {0, 50, 80, 90, 95, 100};
    for (int hit : hits) {
        System.out.printf("%3d %%%13d%10d%12d %%%n", hit, costMicros(hit) / 1000,
                          carries(hit), percent(carries(hit), before));
    }
    long need = 0;
    while (carries(need) < CROWD) {
        need++;                                         // by trying, one percent more
    }
    System.out.println("the least hit percent for " + CROWD + " users: " + need
                       + " (one less carries " + carries(need - 1) + ")");
    System.out.println("database busy at " + CROWD + " users, percent of its limit:");
    System.out.println("with the cache " + percent(CROWD, carries(90))
                       + ", with an empty one " + percent(CROWD, before));
    System.out.println();
    System.out.println("replica machines for the reads  no cache  90 percent hits");
    long[] crowds = {CROWD, carries(100)};
    for (long users : crowds) {
        System.out.printf("%8d users%23d%16d%n", users, replicas(users, 0),
                          replicas(users, 90));
    }
    System.out.println();
    long month = seconds(MONTH_TARGET, MONTH_MS);
    long year = seconds(YEAR_TARGET, YEAR_MS);
    System.out.println("allowed down: " + month + " s a month, " + year + " s a year");
    System.out.println("copies of each tier, all in one zone:");
    System.out.println("copies      up (ppb)  a month (s)  a year (s)  of allowed");
    for (int k = 1; k <= 5; k++) {
        long up = design(k);
        System.out.printf("%6d%14d%13d%12d%10d %%%n", k, up, seconds(up, MONTH_MS),
                          seconds(up, YEAR_MS), percent(seconds(up, YEAR_MS), year));
    }
    long floor = seconds(ZONE_UP, YEAR_MS);
    System.out.println("the zone alone: " + floor + " s a year, " + percent(floor, year)
                       + " percent of the allowance");
}
```
```python ex=copies1
#@borrow work

ONE = 1_000_000_000                             # parts in a billion (ppb)
UP = 999_000_000                                # a machine or a volume: up 99.9%
ZONE_UP = 999_700_000                           # a whole zone: up 99.97% (invented)
MONTH_MS = 2_592_000_000                        # milliseconds in a 30-day month
YEAR_MS = 31_536_000_000                        # milliseconds in a 365-day year
MONTH_TARGET = 999_000_000                      # 99.9% a month, from 10,000 users
YEAR_TARGET = 999_900_000                       # 99.99% a year, from 500,000 users
CROWD = 500_000                                 # the users from which the year counts


def percent(part, whole):                       # part of whole, rounded, in percent
    return (200 * part + whole) // (2 * whole)


def read_micros(hit):                           # work of the reads that miss, per
    reads = 24 * FEED_MS + 72 * LIGHT_MS        # user-day: 360 ms, in microseconds
    return reads * 10 * (100 - hit)             # the hits never reach the database


def cost_micros(hit):                           # the reads that miss, plus the writes
    return read_micros(hit) + 4 * WRITE_MS * 1000


def carries(hit):                               # users the database carries
    return users_for(cost_micros(hit), 1000)    # cost and machines both 1000 times


def replicas(users, hit):                       # machines to answer the misses
    one = users_for(read_micros(hit), 1000)     # users whose misses one machine takes
    return -(-users // one)                     # rounded up


def chain(a, b):                                # two parts in a row: multiply the ups
    return a * b // ONE


def copies(up, k):                              # k copies: down only if all k are
    down = ONE - up
    every = down
    for _ in range(k - 1):
        every = every * down // ONE
    return ONE - every


def design(k):                                  # k copies of each tier, in one zone
    programs = copies(UP, k)
    databases = copies(chain(UP, UP), k)        # a copy is a machine and a volume
    return chain(ZONE_UP, chain(programs, databases))


def seconds(up, period_ms):                     # seconds down in that time, rounded
    return (period_ms * (ONE - up) // ONE + 500) // 1000


before = carries(0)                             # rung 3: no cache
print(f"reads {24 * FEED_MS + 72 * LIGHT_MS} ms, writes {4 * WRITE_MS} ms, "
      f"carried with no cache: {before}")
print()
print("hits  database ms  carries  times no cache")
for hit in (0, 50, 80, 90, 95, 100):
    print(f"{hit:3d} %{cost_micros(hit) // 1000:13d}{carries(hit):10d}"
          f"{percent(carries(hit), before):12d} %")
need = 0
while carries(need) < CROWD:
    need += 1                                   # by trying, one percent more
print(f"the least hit percent for {CROWD} users: {need} "
      f"(one less carries {carries(need - 1)})")
print(f"database busy at {CROWD} users, percent of its limit:")
print(f"with the cache {percent(CROWD, carries(90))}, "
      f"with an empty one {percent(CROWD, before)}")
print()
print("replica machines for the reads  no cache  90 percent hits")
for users in (CROWD, carries(100)):
    print(f"{users:8d} users{replicas(users, 0):23d}{replicas(users, 90):16d}")
print()
month = seconds(MONTH_TARGET, MONTH_MS)
year = seconds(YEAR_TARGET, YEAR_MS)
print(f"allowed down: {month} s a month, {year} s a year")
print("copies of each tier, all in one zone:")
print("copies      up (ppb)  a month (s)  a year (s)  of allowed")
for k in range(1, 6):
    up = design(k)
    print(f"{k:6d}{up:14d}{seconds(up, MONTH_MS):13d}{seconds(up, YEAR_MS):12d}"
          f"{percent(seconds(up, YEAR_MS), year):10d} %")
floor = seconds(ZONE_UP, YEAR_MS)
print(f"the zone alone: {floor} s a year, "
      f"{percent(floor, year)} percent of the allowance")
```

The first line repeats the work of a user: 360 ms of reads and 16 ms of writes, and 183,829 daily users when nothing is cached. The table then gives the cache a larger and larger share of the reads. At 50% the database does 196 ms and carries 352,653. At 80% it does 88 ms and carries 785,454. **At 90% it does 52 ms and carries 1,329,230, which is 723% of the first line: 7.2 times and not 10.** The last row is a cache that never misses, or replicas that take every read: the database does only the 16 ms of writes and carries 4,320,000, which is 2,350% of the first line, 23.5 times. That is the cap, and nothing that only reads can lift it. **The part that stays is the writes.** The table holds the answers to (a) and (b).

The next line finds, by trying, the least hit share that carries 500,000 daily users: 67%. One percent less carries 499,421, a little short. The two lines after it are the ones to remember. At 500,000 users the database is busy 38% of its limit with the cache and 272% with an empty one. The cache began as a convenience and now holds the design up: if it is lost, or starts cold, the database gets almost three times what it can carry. The limit is set at 60% of the cores, so 272% of the limit is 163% of the cores, and cores that are asked for more than all they have fall behind and stay behind (Law 4).

The next table counts the replica machines that would answer the reads that miss. For 500,000 users it takes 3 machines with no cache and 1 with a cache that hits 9 in 10. For the 4,320,000 users that the primary can carry at most, it takes 23 with no cache and 3 with one. So the cache is the cheaper copy, and the replicas come next: at 500,000 users the primary, at 38% of its limit, can still answer the misses itself, and the replicas begin to matter when it nears 1,329,230.

The last table is the sum of rung 3 with one more part that every copy shares, the zone. A month is allowed 2,592 seconds of downtime and a year 3,154. Two copies of each tier, as in rung 3, are up 999,695,005 parts in a billion. In a month they are down 791 seconds, under a third of the allowance, so **the target of rung 3 still holds when the zone is counted.** In a year they are down 9,618 seconds, 160 minutes, **305% of the 3,154 seconds, 52.6 minutes, that the new target allows.** The first row is rung 2 with the zone counted. The rows for 3, 4 and 5 copies are the point of the table. A third copy of each tier takes the year from 9,618 seconds to 9,461, and a fourth and a fifth change nothing: all three stand at 300%. The last line says why. **The zone alone, with perfect copies in it, is down 9,461 seconds a year**, because it is down 0.03% of the time and the copies stand in it. The design is exactly three times as down as the target allows, 0.03% ÷ 0.01%, whatever the number of copies. The answer to (c) is no.

In symbols: the zone alone: 0.0003 × 31,536,000 s = 9,461 s, which is 157.7 minutes. The allowance: 0.0001 × 31,536,000 = 3,154 s, which is 52.6 minutes, and 9,461 ÷ 3,154 = 3.0. The design with two copies of each tier: 1 − 0.9997 × (1 − 0.001²) × (1 − 0.001999²) = 0.000305, and 0.000305 × 31,536,000 = 9,618 s.

@@fig limits uptime_target=500000 cache_90_percent=1329230 database_disk_rows=1685985 writes_only_cap=4320000 | The limits of rung 4, in daily users. The uptime target, in rose, begins at 500,000 and is the first to bind. The database with a cache that hits 90% carries 1,329,230. The rows fill the disk of the primary at 1,685,985, and the disk of every replica too. The cap of the writes, 4,320,000, is the farthest.

::: logic
**Which laws say so.** Law 8: the part that cannot be spread caps the speed-up. Before the cache that part was the whole database, 376 ms. A cache removes only the reads that it answers, so what is left is the writes and the misses: 16 + 36 = 52 ms, a speed-up of 376 ÷ 52 = 7.2. Take every read away and only the writes are left, 16 ms, and the cap is 376 ÷ 16 = 23.5. A copy that only reads cannot answer a write. Law 12: a replica applies the writes in the order in which the primary made them, so it always shows a state that the primary once had, never a mixture, but a state from a moment ago. Law 4: a database below its limit answers in 1 ÷ (1 − busy) times its bare time, and a database asked for more than all its cores never catches up, which is the empty cache. Law 6, second half: copies multiply their downtimes only if they fail one at a time. The zone is one cause behind all of them, and the design is down whenever the zone is down, so 0.03% is a floor that no number of copies passes, 157.7 minutes a year against 52.6 allowed. **A copy protects against what is wrong with one machine, and it does nothing against what is wrong with the place.**
:::

::: breaks
**When the answer changes.** (1) *The hit share is a guess.* The walk assumes 90%. At 80% the limit is 785,454, still over 500,000, but the cache must hit at least 67%, because at 66% the database carries 499,421. A feed is different for every reader, so a hit needs the same reader to ask again within the lifetime of the entry. (2) *The cache is counted as a part that is always up.* If it is one machine at 99.9% it is down 43 minutes a month by itself, the whole allowance, and while it is down the database gets the empty-cache load of 272%. So the cache needs copies of its own, and a design that can lose it and live. (3) *The replicas answer at once.* Each is a moment behind. With a lag of 1 second and 500,000 daily users, up to 70 writes are on their way to a replica at the peak (Law 3), and a user who has just posted may not find the post there. The cure is to send that user's reads to the primary for a while. (4) *The replicas replay every write.* If a replay costs what the write cost, each replica spends 16 ms a user-day on replay alone, the same as the primary, so 4,320,000 is where each replica's cores are full too, and its room for reads shrinks to nothing as the users come near. (5) *The zone figure is invented.* If a zone were ten times as reliable, down 0.003% of the time, two copies of each tier would be down 1,104 seconds a year, 18 minutes, inside the 3,154 allowed. The break at 500,000 rests on that number. What does not rest on it is the shape: a cause that the copies share sets a floor that no copy lowers. (6) *The edge cache and the object store are counted as always up*, and the photos are not charged to anything.
:::

::: try
**The luck of the zone, and a bigger crowd.** In the program change `ZONE_UP` to `999_970_000`, a zone that is down 0.003% of the time and not 0.03%. The design with two copies of each tier is then down 1,104 seconds a year, inside the 3,154 allowed, so the failure of this rung rests on an invented number, and the rows for 3, 4 and 5 copies still change almost nothing, because the floor is now 946 seconds. Then put `ZONE_UP` back and change `CROWD` to `800_000`: the least hit share becomes 81%.
:::

::: later
**Where this comes back.** The trouble that ends this rung is a shared fate. The balancer, the program machines, the cache and every copy of the database stand in one zone, and the design cannot be more up than that zone is. Rung 5 spreads the copies over several zones. Two more troubles wait behind it. Every copy holds all the rows, so a copy adds capacity for reads and no room for data: when the rows of 1,685,985 daily users fill the disk of the primary, they fill the disk of every replica too. And the cache, the replicas and the standby are each a moment behind, a trouble that grows with the distance between the copies.
:::

::: keep
**Keep:** a copy of what is read is cheap and may be old, and a copy of what is written is the hard one. If a share h of the reads is answered elsewhere, the database does 360 × (1 − h) + 16 ms of work a user-day and carries 69,120,000 ÷ that many users: 183,829 with no cache, 1,329,230 at 90%, which is 7.2 times and not 10, and at most 4,320,000, 23.5 times, however many copies read, because the writes stay. The cache is cheaper than replicas, 3 machines against 23 for the reads of 4,320,000 users, and it becomes load-bearing: at 500,000 users the database is at 38% of its limit with it and 272% without. Copies that share a cause do not multiply their downtimes. The zone is down 0.03% of the time, which is a floor of 157.7 minutes a year, three times the 52.6 allowed, and a third and a fourth copy of each tier take 160.3 minutes down to 157.7 and no lower. **Derive:** the cost 360 × (1 − h) + 16, the limit 69,120,000 ÷ cost, the cap (all the work ÷ the writes), the least hit share by trying, the floor (down share of the zone × the minutes of a year). **Watch:** the hit share is a guess, the cache is counted as always up, answers are old, replicas replay every write, and the zone figure is invented.
:::

```python ex=copies-check hidden
from fractions import Fraction
from itertools import product
from math import ceil, floor

reads = 24 * 12 + 72 * 1                        # feed loads and light reads, in ms
writes = 4 * 4                                  # four writes
ok = reads == 360 and writes == 16 and reads + writes == 376


def work(hit):                                  # database ms of a user-day, exactly
    return Fraction(reads * (100 - hit), 100) + writes


def limit(ms_a_day, machines=1):
    """The most users whose peak work fits the plan, by trying."""
    lo, hi = 1, 10 ** 8
    while lo < hi:
        mid = (lo + hi + 1) // 2
        if mid * Fraction(ms_a_day) * 3 / 86400 <= 2400 * machines:
            lo = mid
        else:
            hi = mid - 1
    return lo


def rounded(a, b):                              # 100 a / b, rounded half up
    return floor(Fraction(100 * a, b) + Fraction(1, 2))


base = limit(work(0))
rows = {0: (376, 183829, 100), 50: (196, 352653, 192), 80: (88, 785454, 427),
        90: (52, 1329230, 723), 95: (34, 2032941, 1106), 100: (16, 4320000, 2350)}
for hit, (ms, users, pct) in rows.items():
    ok = ok and work(hit) == ms and limit(work(hit)) == users
    ok = ok and rounded(users, base) == pct
ok = ok and base == 183829

# the formula in symbols: 69,120,000 divided by the work
ok = ok and Fraction(4000 * 6 * 86400, 10 * 3) == 69_120_000
ok = ok and 69_120_000 // 52 == 1329230 and 69_120_000 // 16 == 4320000
ok = ok and 7.23 < 376 / 52 < 7.24 and 23.49 < 376 / 16 < 23.51 and 16 + 36 == 52

# the least hit share for 500,000 users, by trying every percent, and by hand
least = next(h for h in range(101) if limit(work(h)) >= 500_000)
ok = ok and least == 67 and limit(work(66)) == 499421 and limit(work(67)) > 500_000
cost_limit = Fraction(2400 * 86400, 500_000 * 3)        # most ms of work a user-day
ok = ok and cost_limit == Fraction(13824, 100) and work(67) <= cost_limit < work(66)
ok = ok and next(h for h in range(101) if limit(work(h)) >= 800_000) == 81

# the empty cache at 500,000 users: the share of the limit and of the cores
ok = ok and rounded(500_000, limit(work(90))) == 38 and rounded(500_000, base) == 272
offered = Fraction(500_000 * 376 * 3, 86400)            # ms of work a second, at the peak
ok = ok and offered > 4000 and rounded(offered, 4000) == 163


def machines(users, hit):                       # replica machines for the misses, by trying
    n = 1
    while users * Fraction(reads * (100 - hit), 100) * 3 / 86400 > 2400 * n:
        n += 1
    return n


ok = ok and [machines(500_000, 0), machines(500_000, 90)] == [3, 1]
ok = ok and [machines(4_320_000, 0), machines(4_320_000, 90)] == [23, 3]

# a replica that replays every write at the cost of the write is full at the cap
ok = ok and limit(Fraction(writes)) == 4320000
# the writes inside a lag of 1 second at 500,000 users (Law 3)
ok = ok and ceil(Fraction(500_000 * 4 * 3, 86400)) == 70

# the zone: exact sums, and by listing every state of the seven parts
q = Fraction(1, 1000)                           # a machine or a volume is down 0.1%
zone = Fraction(3, 10000)                       # a zone is down 0.03%
copy_down = 1 - (1 - q) ** 2                    # a database copy: machine and volume
year_s = 365 * 24 * 3600
month_s = 30 * 24 * 3600


def up_exact(k, z=zone):
    return (1 - z) * (1 - q ** k) * (1 - copy_down ** k)


def down_s(k, period, z=zone):
    return (1 - up_exact(k, z)) * period


allowed_year = round(Fraction(1, 10000) * year_s)
allowed_month = Fraction(1, 1000) * month_s
ok = ok and allowed_year == 3154 and allowed_month == 2592
table = {1: (8543, 103946, 3296), 2: (791, 9618, 305), 3: (778, 9461, 300),
         4: (778, 9461, 300), 5: (778, 9461, 300)}
for k, (m, y, pct) in table.items():
    ok = ok and round(down_s(k, month_s)) == m and round(down_s(k, year_s)) == y
    ok = ok and round(Fraction(100 * y, allowed_year)) == pct
ok = ok and down_s(2, month_s) < allowed_month / 3

parts = [zone, q, q, q, q, q, q]                # zone, 2 programs, 2 machines, 2 volumes
listed = Fraction(0)
for state in product([True, False], repeat=7):  # True means up
    z, p1, p2, m1, m2, v1, v2 = state
    chance = Fraction(1)
    for up, down in zip(state, parts):
        chance *= (1 - down) if up else down
    if z and (p1 or p2) and ((m1 and v1) or (m2 and v2)):
        listed += chance
ok = ok and listed == up_exact(2)

# the zone alone is exactly three times the allowance
ok = ok and zone / Fraction(1, 10000) == 3 and round(zone * year_s) == 9461
ok = ok and round(float(zone * 525_600), 1) == 157.7
ok = ok and round(float(down_s(2, year_s)) / 60, 1) == 160.3
ok = ok and round(float(Fraction(1, 10000) * 525_600), 1) == 52.6
ok = ok and down_s(2, year_s) > down_s(3, year_s) > zone * year_s

# a zone ten times as reliable, and a cache that is one machine
better = Fraction(3, 100000)
ok = ok and round(down_s(2, year_s, better)) == 1104 and 1104 < allowed_year
ok = ok and round(float(down_s(2, year_s, better)) / 60, 1) == 18.4
ok = ok and round(better * year_s) == 946 and round(down_s(3, year_s, better)) == 946
ok = ok and q * month_s == 2592 and Fraction(2592, 60) == Fraction(432, 10)

# the race of the delete on a write, acted out
database = {"note": 1}
cache = {}                                      # key: (value, tick when stored)
LIFETIME = 3


def read_start():                               # a miss: the reader asks the database
    return database["note"]


def read_finish(value, tick):                   # and then stores what it read
    cache["note"] = (value, tick)


def write(value):                               # change the database, delete the entry
    database["note"] = value
    cache.pop("note", None)


def get(tick):                                  # a read through the cache
    if "note" in cache and tick - cache["note"][1] < LIFETIME:
        return cache["note"][0]
    return None


old = read_start()                              # the reader fetches 1
write(2)                                        # a write comes in and deletes nothing
read_finish(old, 0)                             # and the reader stores the old 1
ok = ok and database["note"] == 2 and get(1) == 1 and get(2) == 1
ok = ok and get(3) is None                      # the lifetime has ended
read_finish(read_start(), 3)
ok = ok and get(3) == 2                         # and the next read fetches the new value
print("OK" if ok else "WRONG")
```

::: answer
**(a) 1,329,230 daily users, (b) 4,320,000, and (c) no.** (a) The cache takes 9 of every 10 reads off the database, so a user costs it 36 ms of reads and 16 ms of writes, 52 ms instead of 376. And 376 ÷ 52 = 7.2, so the limit goes from 183,829 to 1,329,230. The common guess, ten times, forgets that the writes do not shrink. (b) If something else answers every read, the primary does only the 16 ms of writes: 376 ÷ 16 = 23.5 times, 4,320,000, and no hit share and no number of copies passes it. (c) At 500,000 the load is no longer the trouble, the uptime is. The balancer, the program pair, the cache and the database pair all stand in one zone, which is down 0.03% of the time, and the whole design is down about 160 minutes a year against 52.6 allowed.

In symbols: 69,120,000 ÷ 52 = 1,329,230 and 69,120,000 ÷ 16 = 4,320,000. The zone alone: 0.0003 × 525,600 = 157.7 minutes, and with the other parts 160.3.
:::

@@block 5 zones "Several zones" AR-04 "Move the copies apart and keep enough running to lose a whole zone: the uptime target is met by a wide margin, and then the rows fill the disk of the primary, which no number of copies can help." needs=ax:rate,ax:parallel,ax:order

::: guess title="Lose a whole zone"
Rung 4 ended with every copy in one zone, down about 160 minutes a year against 52.6 allowed. Now move the copies apart: the program servers go over three zones in equal numbers, and the two database machines over two. Say the load takes 25 program servers, which carry 1,728,000 daily users between them.

(a) How many program servers must run, over the three zones, so that 25 are left when one whole zone is lost? <span class="blank">&nbsp;</span><br>
(b) About how many minutes a year is the design down now? <span class="blank">&nbsp;</span><br>
(c) What ends the design next, and at how many daily users? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 4 gave every part a copy, and every copy stood in one zone. Law 6 says that copies multiply their downtimes only if they fail for different reasons, and a zone is where the reasons are shared. So the same machines move apart. The program servers are spread over **three zones** in equal numbers, each zone with a balancer node of its own, and the health checks of rung 3 take a zone out of the rotation when it stops answering. The database is one primary, so what moves is its copy: the standby goes to another zone, the replicas of rung 4 are spread too, and the cache gets a copy in every zone. Each tier needs copies in at least two zones, because a tier left in a single zone brings the whole chain back to the uptime of that zone.

A spread fleet helps only if the machines that are left can carry the load. Nobody can count on starting new machines in the hour in which a zone is lost: starting a machine is a request to the provider, and in a bad hour many customers make it at once. So the spare is **already running**, which is called **static stability**. With three zones the ordinary load stays within two thirds of what the fleet can carry, and the other two zones can take over a lost one. The tools that take machines away, such as scaling down at night, must not undo this. So the fleet has a **floor**, sized for the peak with one zone lost, and every tool checks it and refuses to go below.

The standby in the other zone raises a question that Law 14 asks: may the primary answer a write before the standby has it? If it must wait, nothing that was acknowledged is lost when the zone of the primary fails, but every write waits for a message to another building, and while the zones cannot talk the primary must choose between refusing writes and writing alone. If it need not wait, writes are quick, and the writes inside the lag are lost with the zone, which rung 3 counted. The walk takes the first choice and assumes that a takeover takes 120 seconds. These two numbers, how long the service may be down after a failure and how much recent data it may lose, are the **recovery time** and the **recovery point**. This design says 120 seconds, and none.

@@fig arch zones | Rung 5. The same parts stand in three zones. Each zone has a balancer node, program servers and a copy of the cache, with 13, 13 and 12 of the 38 program servers so that no zone holds more than a third. The database primary stands in zone 1, its standby, which has every write too, in zone 2, and a read replica in zone 3. The object store stands outside the zones.

**What it buys.** *Uptime.* A copy now has a zone of its own, so a zone event takes one copy and not all of them. A program server is up when its zone and its machine are up, 0.9997 × 0.999 = 0.9987003, and all three are down together with chance 0.0012997³, about 2 parts in a billion. A database copy needs its volume too, 0.9987003 × 0.999 = 0.9977016, and both are down together with chance 0.0022984² = 0.0000052826. The design is down about 5.3 parts in a million, which is 167 seconds a year, 2.8 minutes, against the 52.6 minutes that the target allows and the 160 minutes of rung 4. In rung 4 the zone stood outside the copies and multiplied the whole chain. Here it stands inside each copy, so the zone of one copy is not the zone of another, and the downs multiply like those of any copies that do not share a cause. What the target leaves over, 49.8 minutes, pays for failovers: at 120 seconds each, 24 of them fit in a year.

In symbols: down ≈ d_p³ + d_d², with d_p = 1 − 0.9997 × 0.999 = 0.0012997 and d_d = 1 − 0.9997 × 0.999 × 0.999 = 0.0022984. Then d_p³ = 0.0000000022 and d_d² = 0.0000052826, and 0.0000052848 × 31,536,000 s = 167 s.

**What it costs.** *The floor.* 25 program servers carry the load, and a whole zone may go, so after the loss 25 must still run. Three zones lose a third of the fleet, so n − n ÷ 3 ≥ 25, and n is 38, in zones of 13, 13 and 12: lose a zone of 13 and exactly 25 are left. That is 13 more machines than the load needs, 52% more, and in ordinary times the fleet runs at two thirds of its plan. Two zones lose half of the fleet and need 50 servers, four zones need 34. *Every write crosses a zone boundary*, which takes time and costs money, and the sums do not charge for it. *A failover that nobody has tried is a guess.* The floor, the takeover and the health checks are worth what their last practice was worth. *Every copy of the data is a full copy*, and that leads to the limit of this rung.

The program first finds the data limit of rung 2 and the number of program servers that it needs. Then, by trying, it finds how many servers must run over two to six zones so that a lost zone leaves enough, and how much of its plan each server uses in ordinary times. Then it does the sum of rung 4 again, in ppb, with the zones apart. It also counts the same design with both database copies in one zone, how many failovers the rest of the year pays for, and how much room 1, 2, 3 and 5 copies of the database give for rows.

```java ex=zones1
//@borrow work
//@borrow disk

static final long ONE = 1_000_000_000;          // parts in a billion (ppb)
static final long UP = 999_000_000;             // a machine or a volume: up 99.9%
static final long ZONE_UP = 999_700_000;        // a whole zone: up 99.97% (invented)
static final long YEAR_MS = 31_536_000_000L;    // milliseconds in a 365-day year
static final long YEAR_TARGET = 999_900_000;    // 99.99% a year
static final long FAILOVER_S = 120;             // one takeover takes 120 seconds

static long percent(long part, long whole) {    // part of whole, rounded, in percent
    return (200 * part + whole) / (2 * whole);
}

static long chain(long a, long b) {             // two parts in a row: multiply the ups
    return a * b / ONE;
}

static long copies(long up, int k) {            // k copies: down only if all k are
    long down = ONE - up;
    long all = down;
    for (int i = 1; i < k; i++) {
        all = all * down / ONE;
    }
    return ONE - all;
}

static long seconds(long up) {                  // seconds down in a year, rounded
    return (YEAR_MS * (ONE - up) / ONE + 500) / 1000;
}

static long fewest(long needed, int zones) {    // servers to run, so that the loss of
    long n = needed;                            // the biggest zone leaves enough
    while (n - (n + zones - 1) / zones < needed) {  // even spread: n/zones, up
        n++;
    }
    return n;
}

public static void main(String[] args) {
    long rows = DISK / (365 * ROWS_DAY);                // the disk, rows only
    long one = usersFor(appMs(), 1);                    // one program server
    long needed = (rows + one - 1) / one;               // servers for that many users
    System.out.println("the rows of a year fill the disk at " + rows + " daily users");
    System.out.println("program servers needed: " + needed + " ("
                       + (needed - 1) + " carry " + usersFor(appMs(), needed - 1)
                       + ", " + needed + " carry " + usersFor(appMs(), needed) + ")");
    System.out.println();
    System.out.println("zones  servers  more  percent more  load, percent of plan");
    for (int z = 2; z <= 6; z++) {
        long n = fewest(needed, z);
        System.out.printf("%5d%9d%6d%14d%23d%n", z, n, n - needed,
                          percent(n - needed, needed), percent(needed, n));
    }
    System.out.println();
    long server = chain(ZONE_UP, UP);                   // a server needs its zone
    long database = chain(server, UP);                  // a copy: and its volume
    long apart = chain(copies(server, 3), copies(database, 2));
    long oneZone = chain(copies(server, 3), chain(ZONE_UP, copies(chain(UP, UP), 2)));
    long allowed = seconds(YEAR_TARGET);
    long left = allowed - seconds(apart);
    System.out.println("zones apart: up " + apart + " ppb, down " + seconds(apart)
                       + " s a year, allowed " + allowed + " s");
    System.out.println("left for failovers: " + left + " s, " + left / FAILOVER_S
                       + " of " + FAILOVER_S + " s fit, the next is "
                       + ((left / FAILOVER_S + 1) * FAILOVER_S - left) + " s short");
    System.out.println("both database copies in one zone: down " + seconds(oneZone)
                       + " s a year, " + (ONE - oneZone) / (ONE - apart)
                       + " times as much");
    System.out.println();
    System.out.println("copies  disk bought (GB)  users whose rows fit");
    for (int c : new int[] {1, 2, 3, 5}) {
        System.out.printf("%6d%18d%22d%n", c, c * DISK / 1_000_000_000, rows);
    }
}
```
```python ex=zones1
#@borrow work
#@borrow disk

ONE = 1_000_000_000                             # parts in a billion (ppb)
UP = 999_000_000                                # a machine or a volume: up 99.9%
ZONE_UP = 999_700_000                           # a whole zone: up 99.97% (invented)
YEAR_MS = 31_536_000_000                        # milliseconds in a 365-day year
YEAR_TARGET = 999_900_000                       # 99.99% a year
FAILOVER_S = 120                                # one takeover takes 120 seconds


def percent(part, whole):                       # part of whole, rounded, in percent
    return (200 * part + whole) // (2 * whole)


def chain(a, b):                                # two parts in a row: multiply the ups
    return a * b // ONE


def copies(up, k):                              # k copies: down only if all k are
    down = ONE - up
    every = down
    for _ in range(k - 1):
        every = every * down // ONE
    return ONE - every


def seconds(up):                                # seconds down in a year, rounded
    return (YEAR_MS * (ONE - up) // ONE + 500) // 1000


def fewest(needed, zones):                      # servers to run, so that the loss of
    n = needed                                  # the biggest zone leaves enough
    while n - (n + zones - 1) // zones < needed:    # even spread: n/zones, up
        n += 1
    return n


rows = DISK // (365 * ROWS_DAY)                 # the disk, rows only
one = users_for(app_ms(), 1)                    # one program server
needed = -(-rows // one)                        # servers for that many users
print(f"the rows of a year fill the disk at {rows} daily users")
print(f"program servers needed: {needed} ({needed - 1} carry "
      f"{users_for(app_ms(), needed - 1)}, {needed} carry "
      f"{users_for(app_ms(), needed)})")
print()
print("zones  servers  more  percent more  load, percent of plan")
for z in range(2, 7):
    n = fewest(needed, z)
    print(f"{z:5d}{n:9d}{n - needed:6d}{percent(n - needed, needed):14d}"
          f"{percent(needed, n):23d}")
print()
server = chain(ZONE_UP, UP)                     # a server needs its zone
database = chain(server, UP)                    # a database copy: its volume too
apart = chain(copies(server, 3), copies(database, 2))
one_zone = chain(copies(server, 3), chain(ZONE_UP, copies(chain(UP, UP), 2)))
allowed = seconds(YEAR_TARGET)
left = allowed - seconds(apart)
print(f"zones apart: up {apart} ppb, down {seconds(apart)} s a year, "
      f"allowed {allowed} s")
print(f"left for failovers: {left} s, {left // FAILOVER_S} of {FAILOVER_S} s fit, "
      f"the next is {(left // FAILOVER_S + 1) * FAILOVER_S - left} s short")
print(f"both database copies in one zone: down {seconds(one_zone)} s a year, "
      f"{(ONE - one_zone) // (ONE - apart)} times as much")
print()
print("copies  disk bought (GB)  users whose rows fit")
for c in (1, 2, 3, 5):
    print(f"{c:6d}{c * DISK // 1_000_000_000:18d}{rows:22d}")
```

The first two lines repeat the data limit of rung 2 and say what it needs: the rows of a year fill the 800 GB disk at 1,685,985 daily users, and 25 program servers carry them, since 24 carry only 1,658,880 and 25 carry 1,728,000.

The table answers (a). After the loss of a zone the fleet must still hold 25 servers. **Over three zones that takes 38 servers, 13 more than the load needs, 52% more**, in zones of 13, 13 and 12: lose a zone of 13 and exactly 25 are left. In ordinary times the 38 servers do the work of 25, so each runs at 66% of its plan, two thirds. The rest of the table is the price of the number of zones. Two zones lose half of the fleet at once, so 50 servers run, each at 50% of its plan. Four zones need 34, five need 32 and six need 30. The spare is the number of servers that the load needs, divided by the number of zones less one, and rounded up, so more zones make it smaller. Going from two zones to three roughly halves the spare, from 100% to 52%, which is 25 servers and then 13. The zones after that save 4, 2 and 2 servers, and each adds one more place to run, to link and to keep in step.

The next lines are the uptime. With the zones apart the design is up 999,994,716 parts in a billion and **down 167 seconds a year, 2.8 minutes**, against 3,154 seconds allowed and the 9,618 seconds of rung 4, which no number of copies in one zone could take below 9,461. That is the answer to (b). What the target leaves, 2,987 seconds, is for failovers: at 120 seconds each, 24 fit in a year, which is two a month, and a 25th would be 13 seconds short. The last line of the group is a design that went wrong on purpose: both database copies in one zone. It is down 9,587 seconds a year, 57 times as much, because a zone event takes both copies at once and the pair is no longer a pair. Spreading the program servers was not enough. **Every tier that matters needs its copies in different zones.**

The last table is the next trouble. A copy of the database holds every row (Law 12), so each added copy costs a whole disk and adds no room: with 1, 2, 3 or 5 copies, 800, 1,600, 2,400 or 4,000 GB are bought, and the rows of 1,685,985 daily users are what fits every time. Copies add capacity for reads and not for data. **The disk of rows ends the design at 1,685,985 daily users**, well before the writes of the primary are at their cap of 4,320,000. That is the answer to (c).

In symbols: users by disk = 800,000,000,000 ÷ (365 × 1,300) = 800,000,000,000 ÷ 474,500 = 1,685,985, and ⌈1,685,985 ÷ 69,120⌉ = 25 servers. With z zones the fewest servers n have n − ⌈n ÷ z⌉ ≥ 25, which is n = 25 + ⌈25 ÷ (z − 1)⌉: for z = 3, 25 + 13 = 38.

@@fig limits database_disk_rows=1685985 writes_only_cap=4320000 | The limits of rung 5, in daily users. The rows fill the disk of the primary, and of every copy, at 1,685,985, and that ends the design. With replicas taking the reads that miss, the primary is limited only by its writes, at 4,320,000.

::: logic
**Which laws say so.** Law 6, both halves. First half: copies multiply their downtimes only if each fails alone, and a zone for each copy makes the zone events separate. The design is down only if all three program servers are down together, or both database copies are. Second half: when a copy is lost, the survivors carry its share, and the busy share rises from ρ to ρ × z ÷ (z − 1) when one of z equal zones goes. A fleet that ran at the plan of 60% in ordinary times would be at 90% after the loss of one of three zones. With 38 servers the ordinary load is 60% × 25 ÷ 38 = 39% busy, and the loss of a zone of 13 brings the 25 survivors exactly to the plan of 60%. The floor 25 + ⌈25 ÷ (z − 1)⌉ is that rule solved for the number of machines. Law 1: the rows arrive at a steady rate, 1,300 bytes a day for each user, and an amount divided by a rate is the time it lasts: 800 GB ÷ (users × 1,300 bytes a day) is a year at 1,685,985 users. Law 12: copies that apply the same writes in the same order end with the same rows, so every copy needs as much disk as the first. Law 14: a standby that must acknowledge a write before the primary answers costs a wait on every write, and when the zones cannot talk the primary must choose between refusing writes and writing alone. **Spread the copies so that no one cause can take two of them, and keep room enough to lose the biggest cause.**
:::

::: breaks
**When the answer changes.** (1) *The zones are assumed to fail alone.* Each is down 0.03% of the time, by itself. A bad release, a shared control system or a wide network fault can take several zones together, and none of the sums count that. Rung 10 is about the bad release and rung 11 about a whole region. (2) *A takeover takes 120 seconds, every time.* The allowance leaves room for 24 of them a year. A takeover of 10 minutes leaves room for 4. (3) *The spread must stay even.* 38 servers in zones of 13, 13 and 12 survive the loss of any one zone. 38 servers in zones of 15, 12 and 11 do not: lose the first and 23 are left. The tools that start and stop machines must keep the spread even, and not only the total. (4) *Writes cross a zone boundary.* If the standby must acknowledge each write, every write waits for the trip, and the walk has not charged it. A cache copy that restarts is cold, and a cold cache sends its zone's reads to the database. (5) *A bigger disk only moves the limit.* A disk of 2 TB holds the rows of 4,214,963 users. That needs 61 program servers, and 92 over three zones, and it brings the writes cap of 4,320,000 close. (6) *The replicas are not in the uptime sums.* If they are lost the reads fall back on the primary, which carries 1,329,230 users with the cache and no more.
:::

::: try
**A slower takeover, and a bigger disk.** In the program change `FAILOVER_S` to `600`, a takeover of ten minutes: the year leaves room for 4 of them and not 24. Then put it back and change `DISK` in the borrowed lines to `2_000_000_000_000L` (the Python program has the same line without the L), a disk of 2 TB: the rows of 4,214,963 users fit, 61 program servers are needed, and the table says that 92 must run over three zones. The data limit has moved out, and the cost of the floor has gone up with it.
:::

::: later
**Where this comes back.** The trouble that ends this rung is the data. The rows of 1,685,985 daily users fill the disk of the primary and, because every copy holds every row, the disk of every copy as well. More copies do not help, and a bigger disk helps only for a while. Rung 6 splits the rows over several primaries, each keeping a part, so that the room grows with the number of parts. It brings a new trouble: a feed load must ask many parts, and the slowest of them decides how long it takes. A second trouble is here already. The takeover, the health checks and the floor are worth what their last practice was worth, and rung 12 comes back to that.
:::

::: keep
**Keep:** copies help where they fail for different reasons, so spread each tier over zones. With a zone for each copy the design is down 167 seconds a year, where one zone could not go below 9,461, and 49.8 minutes of the allowance are left for failovers, 24 of 120 seconds. A fleet that must survive the loss of one of z equal zones needs n servers with n − ⌈n ÷ z⌉ ≥ what the load needs, which is 25 + ⌈25 ÷ (z − 1)⌉: 38 for z = 3, which is 52% more, running at two thirds of the plan in ordinary times. The spare must be running already, and the tools that scale down need a floor. Both database copies in one zone is 57 times worse. Copies hold every row, so they add reads and no room: the disk of 800 GB ends the design at 1,685,985 daily users. **Derive:** the downs d³ and d², the floor, the rows limit disk ÷ (365 × bytes a day), the failovers that fit (what is left ÷ the takeover time). **Watch:** zones are assumed to fail alone, the spread must stay even, writes now cross a boundary, and a failover that was never tried is a guess.
:::

```python ex=zones-check hidden
from fractions import Fraction
from itertools import product
from math import ceil, floor

# the disk of rows, by filling it day after day for a year
DISK, ROWS_DAY = 800_000_000_000, 1300
per_year = 365 * ROWS_DAY
ok = per_year == 474_500
users = DISK // per_year


def fills(crowd):                               # does a year of rows fit the disk?
    used = 0
    for day in range(365):
        used += crowd * ROWS_DAY
        if used > DISK:
            return False
    return True


ok = ok and users == 1685985 and fills(users) and not fills(users + 1)
per_server = 69120


def servers(crowd):                             # program servers, by trying
    s = 1
    while s * per_server < crowd:
        s += 1
    return s


ok = ok and servers(users) == 25 and 24 * per_server == 1658880
ok = ok and 25 * per_server == 1728000


def placements(n, z, biggest=None):             # every way to place n servers in z zones
    if z == 1:
        if biggest is None or n <= biggest:
            yield (n,)
        return
    top = n if biggest is None else min(n, biggest)
    for first in range(top, -1, -1):
        for rest in placements(n - first, z - 1, first):
            yield (first,) + rest


def best_left(n, z):                            # the most that survive the biggest zone
    return max(n - max(p) for p in placements(n, z))


def fewest(needed, z):
    n = needed
    while best_left(n, z) < needed:
        n += 1
    return n


def rounded(a, b):                              # 100 a / b, rounded half up
    return floor(Fraction(100 * a, b) + Fraction(1, 2))


got = {z: fewest(25, z) for z in range(2, 7)}
ok = ok and got == {2: 50, 3: 38, 4: 34, 5: 32, 6: 30}
ok = ok and best_left(37, 3) == 24 and best_left(38, 3) == 25
ok = ok and all(got[z] == 25 + ceil(Fraction(25, z - 1)) for z in got)
ok = ok and {z: got[z] - 25 for z in got} == {2: 25, 3: 13, 4: 9, 5: 7, 6: 5}
ok = ok and {z: rounded(got[z] - 25, 25) for z in got} == {2: 100, 3: 52, 4: 36, 5: 28, 6: 20}
ok = ok and {z: rounded(25, got[z]) for z in got} == {2: 50, 3: 66, 4: 74, 5: 78, 6: 83}
ok = ok and (13, 13, 12) in set(placements(38, 3)) and 38 - 13 == 25
ok = ok and 38 - max((15, 12, 11)) == 23 and sum((15, 12, 11)) == 38

# the survivors: busy share in ordinary times and after the loss of a zone
ordinary = Fraction(60 * 25, 38)
ok = ok and round(float(ordinary)) == 39 and Fraction(60 * 25, 25) == 60
ok = ok and Fraction(60 * 25, 26) < 60 and Fraction(60, 1) * 3 / 2 == 90

# the uptime, exactly
q = Fraction(1, 1000)
zone = Fraction(3, 10000)
year_s = 365 * 24 * 3600
server_up = (1 - zone) * (1 - q)
database_up = server_up * (1 - q)
down_p = (1 - server_up) ** 3
down_d = (1 - database_up) ** 2
total_down = 1 - (1 - down_p) * (1 - down_d)
ok = ok and server_up == Fraction(9987003, 10_000_000)
ok = ok and round(float(1 - server_up), 7) == 0.0012997
ok = ok and round(float(1 - database_up), 7) == 0.0022984
ok = ok and round(float(down_p) * 10 ** 9) == 2 and round(float(down_d) * 10 ** 6, 2) == 5.28
ok = ok and round(total_down * year_s) == 167
ok = ok and round(float(database_up), 7) == 0.9977016
ok = ok and round(float(down_d), 10) == 0.0000052826 and round(float(down_p), 10) == 0.0000000022
ok = ok and round(float(total_down), 10) == 0.0000052848 and round(float(total_down) * 10 ** 6, 1) == 5.3
ok = ok and 25 * 3 / 2 == 37.5
ok = ok and round(float(total_down * year_s) / 60, 1) == 2.8

# the same by listing every state of the ten parts (the zone events are shared)
parts = [zone] * 3 + [q] * 3 + [q] * 2 + [q] * 2
listed = Fraction(0)
for st in product([True, False], repeat=10):    # True means up
    z1, z2, z3, p1, p2, p3, m1, m2, v1, v2 = st
    chance = Fraction(1)
    for up, down in zip(st, parts):
        chance *= (1 - down) if up else down
    if (z1 and p1 or z2 and p2 or z3 and p3) and (z1 and m1 and v1 or z2 and m2 and v2):
        listed += chance
ok = ok and abs((1 - listed) - total_down) < Fraction(1, 10 ** 9)
ok = ok and round((1 - listed) * year_s) == 167

# both database copies in one zone
one_zone_db = 1 - (1 - zone) * (1 - (1 - (1 - q) ** 2) ** 2)
total_one = 1 - (1 - down_p) * (1 - one_zone_db)
ok = ok and 57 < total_one / total_down < 58 and round(total_one * year_s) == 9587

# the year that is left, and the failovers that fit
allowed = Fraction(1, 10000) * year_s
left = allowed - total_down * year_s
ok = ok and round(allowed) == 3154 and 24 < left / 120 < 25 and int(left // 120) == 24
ok = ok and 25 * 120 - round(left) == 13 and int(left // 600) == 4
ok = ok and round(float(left) / 60, 1) == 49.8

# the copies add disk, not room
ok = ok and [c * DISK // 10 ** 9 for c in (1, 2, 3, 5)] == [800, 1600, 2400, 4000]

# a disk of 2 TB
big = 2_000_000_000_000 // per_year
ok = ok and big == 4214963 and servers(big) == 61 and fewest(61, 3) == 92
ok = ok and 61 + ceil(Fraction(61, 2)) == 92 and big < 4_320_000
print("OK" if ok else "WRONG")
```

::: answer
**(a) 38 program servers, (b) about 2.8 minutes a year, and (c) the disk of rows, at 1,685,985 daily users.** (a) A zone is a third of the fleet, so after the loss of one the other two thirds must still be 25 servers: n × 2 ÷ 3 ≥ 25 gives 37.5, and 38 servers in zones of 13, 13 and 12 leave exactly 25 when a zone of 13 is lost. The common guess, 26, is one spare machine, enough for one lost machine and not for a lost zone of 13. (b) Each copy now has a zone of its own, so the design is down only if all three program servers are, or both database copies: 5.3 parts in a million, 167 seconds a year, against 160 minutes in rung 4. (c) The rows of 1,685,985 users fill the 800 GB disk in a year, and every copy holds every row, so more copies bring no room.

In symbols: n ≥ 25 × 3 ÷ 2 = 37.5, so n = 38. 0.0000052848 × 31,536,000 s = 167 s. 800,000,000,000 ÷ 474,500 = 1,685,985.
:::
