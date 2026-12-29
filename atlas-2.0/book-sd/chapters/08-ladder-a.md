<!-- V5 · 2026-12-29 12:41 CST -->
@@part ladder "The ladder" blue

Parts 1 and 2 gave sixteen laws. This part uses them on one invented product, through twelve designs, from the smallest one that works to one that spans the world. Each design is the one before it plus one change, made because a number said that the design before it was about to fail. The ladder is the order in which numbers force the designs; with other numbers the order would change.

**The product.** A service for short notes with an optional photo. People follow other people, and the home screen shows a feed of the latest notes of the accounts a person follows. It has what most services have: many reads, few writes, big files, a feed to build, and a few accounts that everybody follows.

**The assumptions.** Every figure below is an assumption of this walk, not a fact about a real service, cloud or price (the walk uses no prices). Change a figure and the break points move; each rung says which assumptions would reorder the ladder, and later rungs add the figures they first need.

| What | Assumed |
| --- | --- |
| A daily user | 100 calls a day: 96 reads (24 feed loads, 72 light reads) and 4 writes (1 note, 3 reactions). The peak is 3 times the daily average |
| A machine | 4 cores, planned to be 60% busy at the peak (Law 4), and 800 GB of usable disk |
| Per call | program 10 ms in every call; database 12 ms in a feed load, 1 ms in a light read, 4 ms in a write |
| Photos | 1 note a day for each user, and 3 notes in 10 carry a photo of 2 MB |
| Rows | 1,300 bytes a day for each user, which is 474,500 bytes a year |
| Parts | a machine is up 99.9% of the time, and so is a disk volume |
| Targets | 99.9% up over a month from 10,000 daily users on; 99.99% over a year from 500,000 on; at most 2 feed loads in 100 slow |
| Store calls | 1 call in 100 to any store is slow (Law 7) |

@@block 1 box "One box" AR-00 "Put everything on one machine: it is the simplest design that works, and what it runs out of first is disk, not processor." needs=ax:rate,ax:queue

::: guess title="What runs out first?"
One machine runs the program, the database and the photo files. It has 4 cores, planned to be 60% busy at the peak, and one 800 GB disk. Each daily user makes 100 calls a day and posts 1 note a day, and 3 notes in 10 carry a photo of 2 MB. The work in a call is in the table at the start of this part.

(a) Which runs out first, the processor or the disk? <span class="blank">&nbsp;</span><br>
(b) At about how many daily users? <span class="blank">&nbsp;</span>
:::

**What it is.** The first design is the one that everybody builds first: one machine. The phones send their calls to it over the internet. On it runs the **program**, the code that answers the calls, and next to the program runs the **database**, which keeps the notes, the reactions and the list of who follows whom as rows on the disk. The photos are plain files on the same disk. There is nothing else to build, to pay for or to understand, and for a first version it is the right design. It has a limit all the same, and the limit is a number that can be found before anything is built.

@@fig arch box | Rung 1. The phones talk to one machine. The program, the database and the photo files share one disk, and there is only one copy of anything.

**How to read a rung.** Each rung is one card: a guess, as above, then the design with a picture, and a program that prints its limits from the assumptions in the table at the start of this part, in whole numbers so that the sums can be checked by hand. The smallest limit is where the design ends. The *logic* box names the laws behind the numbers, *breaks* the assumptions that would change the answer, and *later* the trouble that the next rung fixes. A hidden program checks the numbers by another route, and the answer is at the end.

**How to find the limit.** A machine has a few resources, and every daily user spends a little of each. A resource can serve as many users as what it has divided by what one user spends, and **the design ends at the smallest of these numbers.** Law 1 says how to count: an amount is a rate times a time. Two resources matter here. The processor does work, so a user spends milliseconds of core time in a day, and the machine has milliseconds of core time in every second. The disk keeps bytes, so a user adds bytes in a day, and the machine has 800 GB, once. The processor needs a plan. Law 4 says that a machine that is busy all the time makes every request wait without limit, so the plan keeps the 4 cores 60% busy at the peak, which is 2,400 ms of work in each second, and the peak is taken to be 3 times the daily average. At 60% busy a call takes about 1 ÷ (1 − 0.6) = 2.5 times its bare work time, and that is the price of the plan.

In symbols: processor limit = machines × planned ms a second × seconds a day ÷ (peak × ms a user a day). Disk limit = disk ÷ (bytes a user adds a day × days kept).

The program does both sums. It adds up the work that one user causes in a day, finds how many users the processor can carry at the peak, adds up the bytes that one user stores in a day, and finds how many users the disk can keep for a year. Then it prints a table for four numbers of daily users: how many days it takes to fill the disk, and how busy the 4 cores are at the peak. Last, it prints a second table that changes one assumption, which is described below.

::: newjava
`static final long NAME = …;` declares a constant that never changes. `long` is a whole number that reaches about 9 × 10<sup>18</sup>. The type `int` stops at 2,147,483,647, which is fewer than the 800,000,000,000 bytes of the disk, so these numbers need a `long`, and a number written in the code needs an `L` at its end, as in `800_000_000_000L`. The underscores are only there to help the eye. Python integers have no such limit and need none of this. Dividing one whole number by another with `/` drops the part after the point, which is what we want here because users are counted whole; Python writes `//`. `new long[] {1000, 5000}` makes an array of two numbers, and `for (long u : array)` takes them one at a time; Python writes `for u in [1000, 5000]:`.
:::

```java ex=box1
//@borrow work
//@borrow disk

static long percent(long part, long whole) {        // the nearest whole percent
    return (200 * part + whole) / (2 * whole);      // whole-number division
}

static void byUsers(long users) {                   // one row of the first table
    long days = DISK / (users * bytesDay(PHOTO_PERCENT));   // days to fill the disk
    long busy = percent(users * (appMs() + dbMs()) * PEAK, DAY * CORE_MS);
    System.out.printf("%11d%29d%42d%n", users, days, busy);
}

static void byPhotos(long p, long cpuLimit) {       // one row of the second table
    long diskLimit = DISK / (365 * bytesDay(p));    // one year of photos
    String first = diskLimit < cpuLimit ? "disk" : "processor";
    System.out.printf("%17d%%%12d%17d  %s%n", p, diskLimit, cpuLimit, first);
}

public static void main(String[] args) {
    long cpuLimit = usersFor(appMs() + dbMs(), 1);              // 1 machine
    long diskLimit = DISK / (365 * bytesDay(PHOTO_PERCENT));    // one year of photos
    System.out.println("work of a user in a day: program " + appMs()
                       + " ms, database " + dbMs() + " ms");
    System.out.println("bytes of a user in a day: " + bytesDay(PHOTO_PERCENT));
    System.out.println("processor limit at the peak: " + cpuLimit + " daily users");
    System.out.println("disk limit for one year: " + diskLimit + " daily users");
    System.out.println(diskLimit < cpuLimit ? "the disk ends it first"
                                            : "the processor ends it first");
    System.out.println();
    System.out.print("daily users  days until the disk is full");
    System.out.println("  processor busy at the peak, % of 4 cores");
    for (long users : new long[] {1000, diskLimit, 10000, cpuLimit}) {
        byUsers(users);
    }
    System.out.println();
    System.out.print("notes with a photo  disk limit  processor limit");
    System.out.println("  ends first");
    for (long p : new long[] {0, 1, 2, 3, 5, 10, 30}) {
        byPhotos(p, cpuLimit);
    }
}
```
```python ex=box1
#@borrow work
#@borrow disk


def percent(part, whole):                           # the nearest whole percent
    return (200 * part + whole) // (2 * whole)      # whole-number division


def by_users(users):                                # one row of the first table
    days = DISK // (users * bytes_day(PHOTO_PERCENT))       # days to fill the disk
    busy = percent(users * (app_ms() + db_ms()) * PEAK, DAY * CORE_MS)
    print(f"{users:11d}{days:29d}{busy:42d}")


def by_photos(p, cpu_limit):                        # one row of the second table
    disk_limit = DISK // (365 * bytes_day(p))       # one year of photos
    first = "disk" if disk_limit < cpu_limit else "processor"
    print(f"{p:17d}%{disk_limit:12d}{cpu_limit:17d}  {first}")


cpu_limit = users_for(app_ms() + db_ms(), 1)                # 1 machine
disk_limit = DISK // (365 * bytes_day(PHOTO_PERCENT))       # one year of photos
print(f"work of a user in a day: program {app_ms()} ms, database {db_ms()} ms")
print(f"bytes of a user in a day: {bytes_day(PHOTO_PERCENT)}")
print(f"processor limit at the peak: {cpu_limit} daily users")
print(f"disk limit for one year: {disk_limit} daily users")
first = "disk" if disk_limit < cpu_limit else "processor"
print(f"the {first} ends it first")
print()
print("daily users  days until the disk is full", end="")
print("  processor busy at the peak, % of 4 cores")
for users in [1000, disk_limit, 10000, cpu_limit]:
    by_users(users)
print()
print("notes with a photo  disk limit  processor limit", end="")
print("  ends first")
for p in [0, 1, 2, 3, 5, 10, 30]:
    by_photos(p, cpu_limit)
```

Start with the first five lines, which answer the guess. A daily user costs the program 1,000 ms of core time in a day, 100 calls of 10 ms each. The database adds 376 ms: 24 feed loads of 12 ms are 288, 72 light reads of 1 ms are 72, and 4 writes of 4 ms are 16. That is 1,376 ms in all. The plan gives the machine 2,400 ms of work in a second, which is 207,360,000 ms in a day, and the peak takes 3 times the average, so the processor carries 207,360,000 ÷ (3 × 1,376) = 50,232 daily users. On the disk, a user adds 601,300 bytes a day. Of every 100 notes 30 carry a photo, so the photos add 30% of 2,000,000, which is 600,000 bytes, and the rows add 1,300. In a year that is 365 × 601,300 = 219,474,500 bytes, so a disk of 800 GB holds a year of 800,000,000,000 ÷ 219,474,500 = 3,645 users. The disk ends the design at about one fourteenth of what the processor could carry.

In symbols: processor limit = 1 × 2,400 × 86,400 ÷ (3 × 1,376) = 207,360,000 ÷ 4,128 = 50,232 (rounded down). Disk limit = 800,000,000,000 ÷ (365 × 601,300) = 3,645 (rounded down).

@@fig limits processor_at_the_peak=50232 disk_for_one_year=3645 | The two limits of one machine, from the program. The design ends at the smaller one, the disk.

Now the table. With 1,000 users the disk lasts 1,330 days, a little over 3 and a half years, and the 4 cores are 1% busy at the peak. With 3,645 users the disk is full on day 365 and the cores are only 4% busy: a machine that is almost idle has no room left. With 10,000 users the disk is full in 133 days and the cores are 12% busy. The last row is the processor's own limit, 50,232 users, where the cores are at the plan of 60% busy at the peak, and the disk is full in 26 days. A table of the processor alone would say that this machine is good for 50,000 users, and it would be wrong: the disk says 3,645. The resource that ends the design is the one that a user uses up fastest, measured against what the machine has. Here it is the disk, and not the processor that does the work.

Now the second table, which the same program prints. It changes one assumption, the share of notes that carry a photo, and shows both limits for each share.

The processor limit is the same in every row, 50,232, because photos cost it nothing in this walk. The disk limit falls as photos become common. With no photo at all the disk holds 1,685,985 users, 34 times the processor's number, and the processor is first. With 1 note in 100 or 2 in 100 the processor is still first. With 3 in 100 the disk takes over, at 35,754, and by 30 in 100 it is at 3,645. The two limits cross at about 2.1 notes in 100. In this product the photos are what make the disk, and not the processor, the first thing to run out.

In symbols: bytes a user adds in a day = p × 20,000 + 1,300 for p notes in 100 with a photo of 2,000,000 bytes. The disk is first when 365 × (p × 20,000 + 1,300) × 50,232 is more than 800,000,000,000, which is when p is more than 2.1.

::: logic
**Which laws say so.** Law 1: a total is a rate times a time. A user's work in a day is the number of calls of each kind times the work of one, and the disk fills at bytes a day times days. Law 4: the cores may not be run flat out, because the wait grows without limit near 100% busy, so the plan holds them to 60% at the peak, 2,400 ms of work in each second and not 4,000. The plan is for the peak and not for the average, because a machine is judged by its busiest hour, and the walk assumes that hour carries 3 times the average load. The disk needs no peak and no plan: bytes do not go away between busy hours, so what counts is the total after the time that the design must last. The two sums do not interact. That is why the design ends at the smaller one, and why more of one resource does nothing for the other.
:::

::: breaks
**When the answer changes.** (1) *Photos set the order.* The disk is first only because 3 notes in 10 carry a photo. The second table shows the flip: at 2 notes in 100 the processor is first, at 3 in 100 the disk is. A service of short text notes would end on the processor, at 50,232, with the disk good for 1,685,985. (2) *The disk is a choice.* A disk of 8 TB, 10 times the size, would carry 36,450 users for a year and still be first; at about 11 TB, 14 times the size, the two limits meet. The walk uses a plain 800 GB machine because the question is what to do when the one machine is full, whatever its size. (3) *The year is a choice too.* The limit is for a year of photos. Keep them two years and it halves, to 1,822. (4) *The peak is an assumption.* With a peak of 2 times the average and not 3, the processor would carry 75,348 users. (5) *Only two resources are counted.* A machine also has memory and a network link, and in a real system either can end a design before the disk or the processor does. The method is the same, one limit for each resource, and the smallest decides. This walk keeps to the two that its numbers make bind. (6) *One copy.* The design has no second copy of anything. A machine or a disk that fails takes the whole product with it, and the notes and the photos too. That is not a limit of load, so no table shows it, and it is the second reason for the next rung.
:::

::: try
**Take the photos away.** In the program change `PHOTO_PERCENT` from 30 to 0 (in Python the same line holds `PHOTO_PERCENT = 30`). The disk limit jumps to 1,685,985, the fifth line says that the processor ends it first, and the third line gives its limit, 50,232. Then try 2, which is still the processor, with the disk good for 53,069, and 3, which is the disk again, at 35,754. Last, change `PEAK` from 3 to 2 and see the processor limit rise to 75,348 while the disk limit stays where it was.
:::

::: later
**Where this comes back.** The disk ends this design at 3,645 daily users, and the design has a second weakness that the numbers above do not show: it is one copy on one machine. When the machine is down the whole product is down, and when the disk is lost the notes and photos are lost with it. Rung 2 splits the work. The photos go to a store made for files, the database gets a machine of its own with backups, and the program machine only runs the code. The disk limit then rises from 3,645 to 1,685,985, because the database disk holds rows and no photos: 800 GB ÷ 474,500 bytes a year. But a call now needs three parts one after the other, and Law 5 says that a chain of parts is weaker than its weakest part. The next limit is not load but uptime, and it arrives at 10,000 daily users.
:::

::: keep
**Keep:** a design ends at the smallest of the limits of its resources, and each limit is what the resource has divided by what one user spends. Processor: users = machines × planned work a second × 86,400 ÷ (peak × work of a user in a day); here 2,400 ms × 86,400 ÷ (3 × 1,376 ms) = 50,232. Disk: users = disk ÷ (bytes a user adds a day × days kept); here 800 GB ÷ (601,300 B × 365) = 3,645. One machine ends at its smallest limit, here the disk at 3,645 daily users, 14 times sooner than the processor. **Derive:** the work of a user (1,376 ms a day), the bytes (601,300 a day), either limit from the other numbers, and the photo share at which the order flips (about 2.1 notes in 100). **Watch:** the peak and the 60% plan, the horizon of a year, the resources that are not counted, and the single copy.
:::

```python ex=box-check hidden
from fractions import Fraction

# the work of one user, call by call: program 10 ms in every call, database on top
calls = [(24, 10 + 12), (72, 10 + 1), (4, 10 + 4)]      # (calls a day, ms of work in one)
work = sum(n * ms for n, ms in calls)
ok = work == 1376 and sum(n for n, _ in calls) == 100
ok = ok and 24 * 10 + 72 * 10 + 4 * 10 == 1000 and 24 * 12 + 72 * 1 + 4 * 4 == 376


# the processor limit, by trying: the most users whose peak work stays within the plan
def peak_ms_a_second(users):                    # exact, as a fraction
    return Fraction(users * work * 3, 86400)


plan = Fraction(4000 * 60, 100)
ok = ok and plan == 2400
cpu = 50232
ok = ok and peak_ms_a_second(cpu) <= plan < peak_ms_a_second(cpu + 1)
ok = ok and 207360000 == 2400 * 86400 and 207360000 // 4128 == cpu
ok = ok and Fraction(1, 1 - Fraction(6, 10)) == Fraction(5, 2)


# the disk, by filling it day after day
def bytes_day(p):                               # p notes in 100 carry a photo of 2 MB
    return p * 2_000_000 // 100 + 1300


def days_to_full(users, p=30, disk=800_000_000_000):
    used, days = 0, 0
    while used + users * bytes_day(p) <= disk:
        used += users * bytes_day(p)
        days += 1
    return days


ok = ok and bytes_day(30) == 601300 and 365 * 601300 == 219474500
ok = ok and days_to_full(3645) >= 365 and days_to_full(3646) < 365
ok = ok and [days_to_full(u) for u in (1000, 3645, 10000, 50232)] == [1330, 365, 133, 26]


# the share of the processor that is busy at the peak, in whole percent
def busy(users):
    return round(Fraction(users * work * 3, 86400) * 100 / 4000)


ok = ok and [busy(u) for u in (1000, 3645, 10000, 50232)] == [1, 4, 12, 60]


# the second table: the most users for whom a year of photos fits, found by trying
def disk_limit(p, years=1, disk=800_000_000_000):
    lo, hi = 1, 10 ** 8
    while lo < hi:
        mid = (lo + hi + 1) // 2
        if mid * bytes_day(p) * 365 * years <= disk:    # the bytes after the whole time
            lo = mid
        else:
            hi = mid - 1
    return lo


table = [disk_limit(p) for p in (0, 1, 2, 3, 5, 10, 30)]
ok = ok and table == [1685985, 102900, 53069, 35754, 21636, 10888, 3645]
ok = ok and [("disk" if d < cpu else "processor") for d in table] == \
    ["processor", "processor", "processor", "disk", "disk", "disk", "disk"]
ok = ok and 33.5 < 1685985 / cpu < 33.6 and 13.7 < cpu / 3645 < 13.9

# where the two limits cross, and the other what-ifs of the breaks box
cross = Fraction(800_000_000_000, 365 * cpu)            # bytes a user may add in a day
ok = ok and 2.1 < float((cross - 1300) / 20000) < 2.2
ok = ok and disk_limit(30, disk=8_000_000_000_000) == 36450
ok = ok and disk_limit(30, years=2) == 1822
ok = ok and 207360000 // (2 * 1376) == 75348
ok = ok and 11.0e12 < cpu * 365 * 601300 < 11.1e12              # the disk where they meet
ok = ok and 13.7 < cpu * 365 * 601300 / 800_000_000_000 < 13.9  # about 14 times 800 GB
ok = ok and 800_000_000_000 // (365 * 1300) == 1685985 and 2_000_000 // 1300 == 1538
ok = ok and 3.5 < 1330 / 365 < 3.7
print("OK" if ok else "WRONG")
```

::: answer
**(a) The disk, and (b) about 3,600 daily users.** The processor could carry 50,232 daily users at the peak, about 14 times more. The disk is full after a year at 3,645, because a user adds 601,300 bytes a day and almost all of it is photo: 3 notes in 10 carry 2,000,000 bytes. The first lines of the program print both numbers. Most guesses go to the processor, because the processor feels like the place where the work is and the disk like a shelf. But a user spends the processor in thousandths of a second and the disk in millions of bytes, and one photo is as large as 1,500 days of a user's rows.

In symbols: 800,000,000,000 ÷ (365 × 601,300) = 3,645, against 207,360,000 ÷ (3 × 1,376) = 50,232.
:::

@@block 2 tiers "Two tiers and an object store" AR-01 "Move the photos to a store for files and the database to a machine of its own: the disk is no longer the limit, and the new limit is uptime, because three parts now stand in a row." needs=ax:series,ax:normal

::: guess title="Three parts, one target"
Rung 1 ended with a full disk. Now the photos go to a store for files, and the database moves to a machine of its own with its own disk volume. A call needs three parts: the program machine, the database machine and the volume. Each is up 99.9% of the time, which means down for 43 minutes in a 30-day month. From 10,000 daily users on, the product itself must be up 99.9% of the time.

(a) About how many minutes a month is the product down? <span class="blank">&nbsp;</span><br>
(b) What ends this design first, the load on a machine or the target? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 1 failed because very different things shared one machine and one disk. Rung 2 pulls them apart along the lines where they differ. **The photos** are big, are never changed once written, and are always read or written whole. They go to an **object store**, a service made for files: it keeps each file in several places, and there is no disk of yours to fill. **The database** holds what must not be lost. It gets a machine of its own and a disk volume of its own, **backups** (copies of the rows, taken from time to time and kept apart) and no door to the public internet, so that only the program can reach it. **The program machine** is left with one job, running the code, and holds nothing that cannot be rebuilt. A group of machines that do one kind of work is a **tier**, so the design has two: the program tier and the database tier.

@@fig arch tiers | Rung 2. The phones talk to the program machine. The program machine asks the database machine for rows and keeps the photos in an object store. The database machine is not on the public network, and its rows are backed up.

**What it buys.** Each tier now has its own cores, so each has its own load limit, found as in rung 1. The program machine spends 1,000 ms for a user in a day and carries 207,360,000 ÷ (3 × 1,000) = 69,120 daily users. The database machine spends 376 ms and carries 207,360,000 ÷ (3 × 376) = 183,829. The database disk holds rows and no photos, 1,300 bytes a day for each user, so it keeps 800,000,000,000 ÷ (365 × 1,300) = 1,685,985 users for a year. The disk problem of rung 1 is gone. Photos were 600,000 of the 601,300 bytes that a user adds in a day, 99.8%, and without them the same disk lasts more than 460 times as long.

**What it costs.** A call now passes through three parts that can each be down: the program machine, the database machine and the disk volume of the database. If any one of them is down, the call fails. Law 5 says what that does to the uptime: the chain is up only when all of its parts are, so its uptime is the product of theirs, 0.999 × 0.999 × 0.999 = 0.997, and it is lower than the uptime of any part. A backup does not help here. It protects the rows against the loss of the disk, which is a matter of keeping data, and it does not keep the product up while the database machine is down. The uptime that a design offers and the safety of its data are two different numbers.

In symbols: uptime of parts in a row = u₁ × u₂ × … × uₙ. Minutes down in a 30-day month = 43,200 × (1 − uptime). For three parts at 0.999 the uptime is 0.997003, and 43,200 × 0.002997 = 129.5 minutes.

The program does these sums in whole numbers. It counts uptime in **ppm**, parts in a million, so that 999,000 ppm is 99.9%. It prints the load limit of each tier, as in rung 1, then the uptime of the chain of three parts against the target, and how good each part would have to be to meet the target. The table repeats the sums for 1 to 10 parts in a row.

```java ex=tiers1
//@borrow work
//@borrow disk

static final long ONE = 1_000_000;              // parts in a million (ppm)
static final long UP = 999_000;                 // a machine or a volume: up 99.9%
static final long TARGET_UP = 999_000;          // the target: up 99.9% in a month
static final long TARGET_USERS = 10_000;        // the target applies from here on
static final long MONTH = 43_200;               // minutes in a 30-day month

static long chain(int parts, long up) {         // parts in a row: the uptimes multiply
    long all = ONE;
    for (int i = 0; i < parts; i++) {
        all = all * up / ONE;                   // whole-number division
    }
    return all;
}

static long minutesDown(long up) {              // minutes down in a month
    return MONTH * (ONE - up) / ONE;
}

static long needed(int parts) {                 // the least uptime of each part
    long up = TARGET_UP;                        // that still meets the target
    while (chain(parts, up) < TARGET_UP) {
        up++;
    }
    return up;
}

public static void main(String[] args) {
    long program = usersFor(appMs(), 1);                // the program machine alone
    long database = usersFor(dbMs(), 1);                // the database machine alone
    long rows = DISK / (365 * ROWS_DAY);                // the database disk, rows only
    long up = chain(3, UP);                             // program, database, volume
    long uptime = up < TARGET_UP ? TARGET_USERS : Long.MAX_VALUE;
    System.out.println("program machine: " + program + " daily users");
    System.out.println("database machine: " + database + " daily users");
    System.out.println("database disk, rows only: " + rows + " daily users for a year");
    System.out.println("3 parts in a row: up " + up + " ppm, down "
                       + minutesDown(up) + " minutes a month");
    System.out.println("the target allows " + minutesDown(TARGET_UP)
                       + " minutes, from " + TARGET_USERS + " daily users on");
    System.out.println("each of 3 parts would have to be up " + needed(3)
                       + " ppm (down " + minutesDown(needed(3)) + " minutes)");
    long[] limits = {program, database, rows, uptime};
    String[] names = {"program machine", "database machine", "database disk",
                      "uptime target"};
    int first = 0;
    for (int i = 1; i < limits.length; i++) {
        if (limits[i] < limits[first]) {
            first = i;
        }
    }
    System.out.println("the design ends first at " + limits[first]
                       + " daily users: " + names[first]);
    System.out.println();
    System.out.print("parts in a row  chain up  down (min)");
    System.out.println("  each part must be up  down (min)");
    for (int n : new int[] {1, 2, 3, 5, 10}) {
        long u = chain(n, UP);
        long each = needed(n);
        System.out.printf("%14d%10d%12d%22d%12d%n", n, u, minutesDown(u), each,
                          minutesDown(each));
    }
}
```
```python ex=tiers1
#@borrow work
#@borrow disk

ONE = 1_000_000                                 # parts in a million (ppm)
UP = 999_000                                    # a machine or a volume: up 99.9%
TARGET_UP = 999_000                             # the target: up 99.9% in a month
TARGET_USERS = 10_000                           # the target applies from here on
MONTH = 43_200                                  # minutes in a 30-day month


def chain(parts, up):                           # parts in a row: the uptimes multiply
    all_up = ONE
    for _ in range(parts):
        all_up = all_up * up // ONE             # whole-number division
    return all_up


def minutes_down(up):                           # minutes down in a month
    return MONTH * (ONE - up) // ONE


def needed(parts):                              # the least uptime of each part
    up = TARGET_UP                              # that still meets the target
    while chain(parts, up) < TARGET_UP:
        up += 1
    return up


program = users_for(app_ms(), 1)                # the program machine alone
database = users_for(db_ms(), 1)                # the database machine alone
rows = DISK // (365 * ROWS_DAY)                 # the database disk, rows only
up = chain(3, UP)                               # program, database, volume
uptime = TARGET_USERS if up < TARGET_UP else float("inf")
print(f"program machine: {program} daily users")
print(f"database machine: {database} daily users")
print(f"database disk, rows only: {rows} daily users for a year")
print(f"3 parts in a row: up {up} ppm, down {minutes_down(up)} minutes a month")
print(f"the target allows {minutes_down(TARGET_UP)} minutes, "
      f"from {TARGET_USERS} daily users on")
print(f"each of 3 parts would have to be up {needed(3)} ppm "
      f"(down {minutes_down(needed(3))} minutes)")
limits = [program, database, rows, uptime]
names = ["program machine", "database machine", "database disk", "uptime target"]
first = limits.index(min(limits))
print(f"the design ends first at {limits[first]} daily users: {names[first]}")
print()
print("parts in a row  chain up  down (min)", end="")
print("  each part must be up  down (min)")
for n in [1, 2, 3, 5, 10]:
    u = chain(n, UP)
    each = needed(n)
    print(f"{n:14d}{u:10d}{minutes_down(u):12d}{each:22d}{minutes_down(each):12d}")
```

The first three lines are the load limits. The program machine carries 69,120 daily users, the database machine 183,829, and the database disk keeps the rows of 1,685,985 users for a year, so the machines are good for tens of thousands of users and the disk for more than a million. The tiers differ because the program does 1,000 ms of the 1,376 ms of work that a user causes in a day and the database 376 ms. The program machine is the busier one, and when it is full the database machine is at 376 ÷ 1,000 = 38% of its plan. Two machines instead of one lifted the processor limit from 50,232 to 69,120, which is 38% more and not twice as many, because the work does not split into two equal halves. That is Law 8 in the small: the larger share sets the speed.

The next three lines are the uptime. Three parts in a row are up 997,002 ppm, which is 0.997, and down 129 minutes in a 30-day month, a little over two hours, against the 43 minutes that the target allows. That is three times as long, because each of the three parts brings its own 43 minutes. To meet the target each of the three would have to be up 999,667 ppm, which is down only 14 minutes. The last line puts it together. The load limits start at 69,120, and the target starts at 10,000 daily users, so **the design ends first at 10,000 daily users, and no machine is full.** At that point the program machine is at 14% of what it can carry.

In symbols: 69,120 = 207,360,000 ÷ (3 × 1,000), and 183,829 = 207,360,000 ÷ (3 × 376). To meet a target T with n equal parts in a row, each needs an uptime of T<sup>1/n</sup>: for T = 0.999 and n = 3 that is 0.999667, and each part may lose about (1 − T) ÷ n of the month.

@@fig limits program_machine=69120 database_machine=183829 database_disk_rows=1685985 uptime_target=10000 | The four limits of rung 2. Three are what a machine or a disk can carry. The fourth, in rose, is the 10,000 users from which the product must be up 99.9% of the time, and the design ends there.

The table shows how a chain behaves as parts are added. On the left, 1 part is down 43 minutes, 2 are down 86 and 3 are down 129: every part brings its own 43 minutes, because when failures are rare the downtimes simply add, and 10 parts in a row lose 430 minutes, over 7 hours, in a month. On the right is the bill for meeting the target by making the parts better: with 2 parts each may lose 21 minutes, with 3 only 14, with 5 only 8 and with 10 only 4. A part that is up 99.9% would have to be made two, three, five or ten times better, and the walk has no such part. One detail of the left half: whole-number division cuts off a fraction of a ppm at every step, so the later rows are a few ppm below the exact product (ten parts give 990,045 ppm to the nearest ppm, and the program prints 990,037). The minutes are the same.

::: logic
**Which laws say so.** Law 5: uptimes multiply along a chain, so the chain is weaker than its weakest part, and when failures are rare the downtimes simply add: 3 × 43 minutes is 129. Law 9: 99.9% means that a part is down about 1 day in 1,000, and with three parts something is down about 1 day in 334 (1 ÷ 0.002997). Failure is a regular event, and a design with three parts in a row meets one every year. Law 1 gives the load limit of each tier, as in rung 1. Law 8 says why the tiers are not equal: the larger share of the work, the program's 1,000 ms of 1,376, sets the speed. The separation has a price that the load numbers do not show: **a part that is needed is a part that can take the product down.** Rung 1 had two, a machine and its disk, and rung 2 has three. Splitting a design into tiers adds parts to the chain, and parts in a row lose uptime however good each one is.
:::

::: breaks
**When the answer changes.** (1) *The target is the business's number.* If the 99.9% target began at 100,000 daily users, the program machine, at 69,120, would end the design before the target did, and the next rung would be about load and not uptime. If it began at 1,000, uptime would come before even the disk of rung 1. The order of the first rungs depends on a figure that no program can measure. (2) *Better parts.* With parts that are up 99.97%, three in a row are up 99.91% and meet the target, and the design ends at the program machine, at 69,120. The walk assumes 99.9% for machines and volumes, and a real part may be better or worse. (3) *A part that is not counted.* The object store is left out, on the assumption that it is up far more of the time than a machine and that a feed load can still show its notes without a photo. If every call needed it, and it were only as good as a machine, the chain would have four parts, and be down 172 minutes. Every hop on the path counts, as Law 5 says, and later rungs add several: a balancer, a name lookup, a call to another service. (4) *Averages hide the bad month.* The sums give the average downtime. If 99.9% means one failure in 1,000 days and a day to repair it, then a month with a failure is down for a whole day, 1,440 minutes, and a month without one is down for nothing. With three parts about 9 months in 100 have a failure and miss a monthly target by a day, and the other 91 meet it. The average is 129 minutes in both readings, but a contract that is judged month by month sees the 9. (5) *A backup is not a spare.* It brings the data back after a loss, and it takes hours. While the database machine is rebuilt from it the product is down, and that time counts as downtime.
:::

::: try
**Better parts.** In the program change the constant `UP` from 999_000 to 999_700, parts that are up 99.97% (the Python program has the same line). Three in a row are then up 999,100 ppm, down 38 minutes, and the seventh line says that the program machine ends the design first, at 69,120. Then put `UP` back and change `chain(3, UP)` to `chain(4, UP)`, a fourth part for the object store: the chain is down 172 minutes, four times the 43, and the target is missed by even more.
:::

::: later
**Where this comes back.** The uptime of rung 2 is 0.997 and the target is 0.999. Law 6 gives the cure: two copies of a part that is down 0.1% of the time are, if they fail independently, down together 0.1% × 0.1% = 0.0001% of the time, so a part with a copy next to it is almost never the cause. Rung 3 puts the copies in. It adds a second program machine behind a **balancer**, a machine that hands each call to a copy that is up, and a **standby** database that can take over. The program machines hold nothing, so a copy is easy to add and any call can go to any copy. The database holds the rows, so its copy must hold the same rows, and Law 12 says what that takes. Rung 3 has a limit of its own, and the numbers of this rung already show it: three program machines carry 207,360 daily users, but the database machine carries 183,829 however many program machines stand in front of it, and Law 8 says why.
:::

::: keep
**Keep:** splitting a design into tiers gives each tier its own load limit, users = machines × planned work a second × 86,400 ÷ (peak × the work of that tier for a user in a day), as in rung 1, and the busier tier binds: here the program at 69,120, the database at 183,829. It also puts the tiers in a row, and parts in a row multiply their uptimes: 0.999<sup>3</sup> = 0.997003, which is 129 minutes down in a 30-day month against 43 allowed. The downtime of n equal parts is about n times that of one, and to meet a target with n parts in a row each part must be n times better, here 14 minutes down for each of three. A backup keeps the data and not the uptime. **Derive:** the load limit of a tier, the uptime of a chain and its minutes down, the uptime each part needs (the target to the power 1 ÷ n), the share of photos in the bytes (99.8%). **Watch:** the target is the business's number, a part that is not counted is still a part, and an average downtime is not the same as the months that miss.
:::

```python ex=tiers-check hidden
from fractions import Fraction

# the load limit of each tier, by trying: the most users whose peak work fits the plan
app = 100 * 10                                  # 100 calls of 10 ms
db = 24 * 12 + 72 * 1 + 4 * 4                   # feed loads, light reads, writes
ok = app == 1000 and db == 376 and app + db == 1376


def limit(ms_a_day):
    lo, hi = 1, 10 ** 7
    while lo < hi:
        mid = (lo + hi + 1) // 2
        if Fraction(mid * ms_a_day * 3, 86400) <= 2400:
            lo = mid
        else:
            hi = mid - 1
    return lo


ok = ok and limit(app) == 69120 and limit(db) == 183829 and limit(app + db) == 50232
ok = ok and round(100 * 69120 / 183829) == 38 and round(100 * 10000 / 69120) == 14
ok = ok and 1.37 < 69120 / 50232 < 1.38


# the database disk keeps only rows: fill it day by day
def days_to_full(users, bytes_a_day, disk=800_000_000_000):
    used = days = 0
    while used + users * bytes_a_day <= disk:
        used += users * bytes_a_day
        days += 1
    return days


ok = ok and days_to_full(1685985, 1300) >= 365 and days_to_full(1685986, 1300) < 365
ok = ok and round(1000 * 600000 / 601300) == 998 and 1685985 / 3645 > 460

# the chain, exactly
three = Fraction(999, 1000) ** 3
ok = ok and three == Fraction(997002999, 1000000000)
ok = ok and int(43200 * (1 - three)) == 129 and int(43200 * Fraction(1, 1000)) == 43
ok = ok and 333 < 1 / (1 - three) < 334
mins = [int(43200 * (1 - Fraction(999, 1000) ** n)) for n in (1, 2, 3, 5, 10)]
ok = ok and mins == [43, 86, 129, 215, 430]
printed = [999000, 998001, 997002, 995007, 990037]
exact = [Fraction(999, 1000) ** n * 10 ** 6 for n in (1, 2, 3, 5, 10)]
ok = ok and all(0 <= e - p < 10 for e, p in zip(exact, printed))
ok = ok and round(exact[4]) == 990045


# the uptime each part needs, exactly
def needed(n):
    u = 999_000
    while Fraction(u, 10 ** 6) ** n < Fraction(999, 1000):
        u += 1
    return u


each = [needed(n) for n in (1, 2, 3, 5, 10)]
ok = ok and each == [999000, 999500, 999667, 999800, 999900]
ok = ok and [int(43200 * (1 - Fraction(u, 10 ** 6))) for u in each] == [43, 21, 14, 8, 4]
ok = ok and abs(0.999 ** (1 / 3) - 0.999667) < 1e-6

# the what-ifs of the breaks and try boxes
better = Fraction(9997, 10000) ** 3
ok = ok and better >= Fraction(999, 1000) and int(43200 * (1 - better)) == 38
ok = ok and int(43200 * (1 - Fraction(999, 1000) ** 4)) == 172
month_with_failure = 1 - (1 - Fraction(30, 1000)) ** 3        # a failure in 30 days for 3 parts
ok = ok and 0.085 < month_with_failure < 0.09 and 24 * 60 == 1440
ok = ok and Fraction(1, 1000) * Fraction(1, 1000) * 100 == Fraction(1, 10000)   # 0.0001%
print("OK" if ok else "WRONG")
```

::: answer
**(a) About 129 minutes, and (b) the target.** Three parts that are each down 43 minutes a month give a product that is down whenever any one of them is, so the downtimes add: 3 × 43 = 129 minutes, over two hours and three times what the target allows. The first lines of the program print it. The target starts at 10,000 daily users, while the program machine could carry 69,120 and the database machine 183,829: at 10,000 users no machine is even close to full. A common guess is 43 minutes, because each part is 99.9% up, and the chain is not as good as its parts.

In symbols: 43,200 × (1 − 0.999<sup>3</sup>) = 43,200 × 0.002997 = 129.5 minutes, against 43,200 × 0.001 = 43.2.
:::

@@block 3 pair "A pair behind a balancer" AR-02 "Run identical program machines behind a balancer, with a standby database: the uptime target is met with room to spare, and the one database that cannot be copied now sets the limit." needs=ax:little,ax:queue,ax:amdahl

::: guess title="Add machines until it stops"
Rung 2 ended with three parts in a row, down 129 minutes in a month against 43 allowed. The cure is a copy of each part that can fail: several program machines behind a **balancer**, and a standby copy of the database. Now add program machines one after another. One program machine carries 69,120 daily users, and the one database machine carries 183,829.

(a) With ten program machines, how many daily users can the design carry? <span class="blank">&nbsp;</span><br>
(b) What is the fewest program machines that reach that number? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 2 left the program machine with one job and nothing to remember, and that is what makes it easy to copy. Rung 3 runs several **identical** program machines and puts a **balancer** in front of them: one part that holds the public name, takes every call and hands it to a copy. Any copy must be able to answer any call, so a program machine keeps nothing from one call to the next. A tier like that is **stateless**. What a call needs to remember, such as who is logged in, is kept in the database. In return a program machine can be lost, replaced or added at any moment, and nobody can tell which copy answered.

The balancer cannot see that a machine is dead. It can only ask. A **health check** asks every 10 seconds, and a machine that misses 3 checks in a row is taken out of the group, so a dead machine keeps its share of the calls for up to 30 seconds. The size of the group follows the day: machines are added when the busy share passes the plan and taken away when it falls, which is called **autoscaling**, and a new machine needs minutes to start. The database cannot be copied in the same way. It gets a **standby**, a second machine with a volume of its own that applies every write of the first one in the same order (Law 12) and can take over when the first one fails. The standby is a copy that follows, and it answers nothing until it takes over.

@@fig arch pair | Rung 3. The balancer hands each call to one of the identical program machines, two at first and a third when the load needs it. All of them use one database, and a standby copies every write. The photos still go to the object store. Everything but the object store is in one zone.

**What it buys.** *Load.* The program tier grows by adding machines: k machines carry k × 69,120 daily users. *Uptime.* A pair is down only when both copies are (Law 6): 0.1% × 0.1% = 0.0001% of the time, which is 2.6 seconds in a 30-day month and not 43 minutes. A database copy is a machine and a volume, so it is down 0.1999% of the time, and a pair of copies about 10 seconds in a month. The two pairs in a row are down about 13 seconds a month, 200 times less than the 43 minutes that the target allows. The target of rung 2 is met with room to spare.

**What it costs.** The database is still one machine that takes every read and every write, because the standby only copies the writes. Law 8 says what that does: the part that cannot be spread over copies caps the speed-up, however many copies the rest has. Here the database does 376 ms of the 1,376 ms of work of a user in a day, 27%, so the whole design can never carry more than 1,376 ÷ 376 = 3.66 times what one box carried. There are new parts too, and each one can fail: the balancer, the health checks, the standby. And a new kind of mistake exists. Two program machines can read the same row and both write it back, and the second write erases the first. So a write says "change this row only if it is still what I read", a **conditional write**: the database checks and writes in one step, and the one that comes second is refused and must read again.

In symbols: design carries = the smaller of k × 69,120 and 183,829. The cap on the speed-up is (a + d) ÷ d for a program work a = 1,000 ms and a database work d = 376 ms: 1,376 ÷ 376 = 3.66, and 183,829 ÷ 50,232 = 3.66.

::: newjava
`Math.min(a, b)` is the smaller of two numbers; Python writes `min(a, b)`. To divide whole numbers and **round up**, Java writes `(a + b - 1) / b`: adding b − 1 first turns any remainder into one more. Python writes `-(-a // b)`.
:::

The program finds the limit of each tier, adds program machines one after another, and prints for each group size how many users the design carries, how full the database is and what ends it first. Then it does the sums of the pairs in whole numbers, counted in **ppb**, parts in a billion, because a pair is down for so little of the month that parts in a million are too coarse. The last lines count the calls that a dead machine receives before the balancer drops it, and the writes that are still on their way to the standby.

```java ex=pair1
//@borrow work

static final long ONE = 1_000_000_000;          // parts in a billion (ppb)
static final long UP = 999_000_000;             // a machine or a volume: up 99.9%
static final long MONTH_MS = 2_592_000_000L;    // milliseconds in a 30-day month
static final long CALLS = 100;                  // calls of a user in a day
static final long WRITES = 4;                   // of them, writes
static final long PROBE_S = 10;                 // the balancer asks every 10 s
static final long MISSES = 3;                   // and drops a machine after 3 misses
static final long LAG_S = 1;                    // the standby is 1 s behind

static long percent(long part, long whole) {    // part of whole, rounded, in percent
    return (200 * part + whole) / (2 * whole);
}

static long chain(long a, long b) {             // two parts in a row: multiply the ups
    return a * b / ONE;
}

static long pair(long up) {                     // two copies: down only if both are
    long down = ONE - up;
    return ONE - down * down / ONE;
}

static long msDown(long up) {                   // milliseconds down in a month
    return MONTH_MS * (ONE - up) / ONE;
}

static long perPeriod(long users, long perUser, long seconds, long machines) {
    long num = users * perUser * PEAK * seconds;    // calls at the peak, in that time
    long den = DAY * machines;                      // spread over the machines
    return (num + den - 1) / den;                   // rounded up
}

public static void main(String[] args) {
    long oneBox = usersFor(appMs() + dbMs(), 1);        // rung 1: one machine
    long program = usersFor(appMs(), 1);                // one program machine
    long database = usersFor(dbMs(), 1);                // the database: only one
    System.out.println("one box: " + oneBox + ", one program machine: " + program
                       + ", the database machine: " + database);
    System.out.println("the database does " + percent(dbMs(), appMs() + dbMs())
                       + " percent of the work of a user");
    System.out.println();
    System.out.println("machines  program tier  carries  database busy  ends first"
                       + "  times one box");
    for (int k = 1; k <= 6; k++) {
        long tier = usersFor(appMs(), k);
        long carries = Math.min(tier, database);
        String first = tier < database ? "programs" : "database";
        System.out.printf("%8d%14d%9d%13d %%%12s%12d %%%n", k, tier, carries,
                          percent(carries, database), first, percent(carries, oneBox));
    }
    System.out.println();
    long programPair = pair(UP);
    long databaseCopy = chain(UP, UP);                  // machine and volume
    long databasePair = pair(databaseCopy);
    long both = chain(programPair, databasePair);
    System.out.println("down in a month, in milliseconds:");
    System.out.println("one machine (the most that the target allows): " + msDown(UP));
    System.out.println("a pair of program machines: " + msDown(programPair));
    System.out.println("a pair of database copies: " + msDown(databasePair));
    System.out.println("both pairs in a row: " + msDown(both));
    System.out.println();
    System.out.println("calls that a dead machine gets before it is dropped: "
                       + perPeriod(database, CALLS, PROBE_S * MISSES, 3));
    System.out.println("writes on their way to the standby, at most: "
                       + perPeriod(database, WRITES, LAG_S, 1));
}
```
```python ex=pair1
#@borrow work

ONE = 1_000_000_000                             # parts in a billion (ppb)
UP = 999_000_000                                # a machine or a volume: up 99.9%
MONTH_MS = 2_592_000_000                        # milliseconds in a 30-day month
CALLS = 100                                     # calls of a user in a day
WRITES = 4                                      # of them, writes
PROBE_S = 10                                    # the balancer asks every 10 s
MISSES = 3                                      # and drops a machine after 3 misses
LAG_S = 1                                       # the standby is 1 s behind


def percent(part, whole):                       # part of whole, rounded, in percent
    return (200 * part + whole) // (2 * whole)


def chain(a, b):                                # two parts in a row: multiply the ups
    return a * b // ONE


def pair(up):                                   # two copies: down only if both are
    down = ONE - up
    return ONE - down * down // ONE


def ms_down(up):                                # milliseconds down in a month
    return MONTH_MS * (ONE - up) // ONE


def per_period(users, per_user, seconds, machines):
    num = users * per_user * PEAK * seconds     # calls at the peak, in that time
    return -(-num // (DAY * machines))          # spread over the machines, rounded up


one_box = users_for(app_ms() + db_ms(), 1)      # rung 1: everything on one machine
program = users_for(app_ms(), 1)                # one program machine
database = users_for(db_ms(), 1)                # the database machine: only one
print(f"one box: {one_box}, one program machine: {program}, "
      f"the database machine: {database}")
print(f"the database does {percent(db_ms(), app_ms() + db_ms())} "
      "percent of the work of a user")
print()
print("machines  program tier  carries  database busy  ends first  times one box")
for k in range(1, 7):
    tier = users_for(app_ms(), k)
    carries = min(tier, database)
    first = "programs" if tier < database else "database"
    print(f"{k:8d}{tier:14d}{carries:9d}{percent(carries, database):13d} %"
          f"{first:>12}{percent(carries, one_box):12d} %")
print()
program_pair = pair(UP)
database_copy = chain(UP, UP)                   # a copy needs machine and volume
database_pair = pair(database_copy)
both = chain(program_pair, database_pair)
print("down in a month, in milliseconds:")
print("one machine (the most that the target allows):", ms_down(UP))
print("a pair of program machines:", ms_down(program_pair))
print("a pair of database copies:", ms_down(database_pair))
print("both pairs in a row:", ms_down(both))
print()
print("calls that a dead machine gets before it is dropped:",
      per_period(database, CALLS, PROBE_S * MISSES, 3))
print("writes on their way to the standby, at most:",
      per_period(database, WRITES, LAG_S, 1))
```

The first two lines repeat the limits of rung 2: one program machine carries 69,120 daily users, the database machine 183,829, and the database does 27% of the work of a user. The table then adds program machines one after another. The program tier carries k × 69,120, and the design carries the smaller of that and 183,829. With 1 machine the programs end the design at 69,120, and the database is 38% of the way to its limit. With 2 machines the design carries 138,240 and the database is at 75%. With 3 machines the program tier could carry 207,360, but the database carries 183,829, so **the database ends the design at 183,829 daily users, 366% of what one box carried.** The rows for 4, 5 and 6 machines are the same as the row for 3: the extra machines have nothing to add. The answer to the guess is 183,829 and not 691,200, which is what ten machines would carry if the database were not there.

That is Law 8 in numbers. The database cannot be spread over copies, and it does 27% of the work, so everything else together cannot lift the speed-up above 1,376 ÷ 376 = 3.66. The table reaches it, 366%, and stays there.

The next four lines are the downtime of a month, in milliseconds. One machine is down 2,592,000 ms, which is 43 minutes and also the most that the target allows. A pair of program machines is down 2,592 ms, a thousand times less, because both must fail together. A pair of database copies, each a machine and a volume, is down 10,357 ms, about 10 seconds. The two pairs in a row are down 12,949 ms, about 13 seconds, which is 200 times less than the allowance. **The target of rung 2 is met, and the uptime is no longer what ends the design.**

The last two lines are the price of a copy. A dead machine keeps its share of the calls until the balancer has missed three checks in a row. At the limit the peak is 638 calls a second, each of three machines gets about 213 of them, and in 30 seconds (212.77 × 30) that is 6,383 calls sent to a machine that cannot answer. They fail, or the caller must try again, and Law 15 says that a try again must be safe to run twice. The last line is Law 3. The standby is about a second behind the primary, and the writes on their way to it are the ones inside the copying: how many are inside = how fast they arrive × how long each stays, 25.5 writes a second × 1 second, at most 26. If the primary died at that moment and the standby took over, those 26 writes would be lost.

In symbols: calls sent to a dead machine = 183,829 × 100 × 3 ÷ (86,400 × 3) × 30 = 212.77 × 30 = 6,383. Writes inside the lag = 183,829 × 4 × 3 ÷ 86,400 × 1 = 25.5. A pair is down q × q of the time: 0.001 × 0.001 = 0.000001, and 0.000001 × 2,592,000,000 ms = 2,592 ms.

@@fig limits three_program_machines=207360 database_machine=183829 database_disk_rows=1685985 | The limits of rung 3 when the group has three program machines. The database machine, in rose, carries 183,829 and ends the design. The disk of the database keeps the rows of 1,685,985 users for a year, far away.

::: logic
**Which laws say so.** Law 8: the share that cannot be split caps the speed-up. The database is 376 ms of the 1,376 ms of a user, so the cap is 1,376 ÷ 376 = 3.66 times the box of rung 1, and no number of program machines moves it. Only a change to the database itself can. Law 6: a pair is down only when both are, 0.1% × 0.1%, and the second half of Law 6 adds what the sum takes for granted: the survivors must be able to carry the load. When one of k copies is lost the survivors are busy ρ × k ÷ (k − 1): three machines at the plan of 60% become two machines at 90%, where a call takes 1 ÷ (1 − 0.9) = 10 times its bare time instead of 2.5 (Law 4). So a fleet needs one machine more than the load needs, and the same room pays for the minutes that a new machine needs to start. Law 10 is the reason for the 30 seconds: silence is ambiguous, so the balancer waits for three misses before it decides that a machine is dead and not merely slow. Law 3 counts what waits for the standby. **A copy is of no use until something can tell that its partner is dead, and that something is one more part that can fail.**
:::

::: breaks
**When the answer changes.** (1) *The balancer is counted as always up.* If it were one machine at 99.9%, it would use the whole allowance by itself, and with the pairs the product would be down 43.4 minutes a month against 43.2 allowed, a miss by 13 seconds. A balancer must be a group of copies too, or a service made of copies, and then something must decide which copy the phones reach. (2) *A takeover takes time.* The sums count it as instant. If it takes 5 minutes, and the machine and volume of the primary fail twice in 1,000 days, a month holds 0.06 takeovers on average, which is 0.3 minutes, more than the 0.17 minutes of the database pair's own sums. It is still far below 43, but it is the larger part. (3) *Costs the walk does not charge.* A stateless machine must find the session of each caller somewhere. If every call reads it from the database, that is 1 ms more per call, 100 ms more per user-day, 476 instead of 376, and the limit falls from 183,829 to 145,210. Sending every write to the standby costs something too. So 183,829 is an upper bound. (4) *More machines are more ways to fall short.* At the limit three machines are needed, not one, so a spare makes a group of four of which three must be up. That group is short of machines about 15.5 seconds a month, more than the 2.6 seconds of a pair. (5) *Failures that share a cause.* The sums multiply downtimes, which is true only if the copies fail one at a time. Here every copy stands in one zone, with one power supply and one network. (6) *Bigger instead of more.* A database machine with twice the cores carries twice as many users with no new part, until the biggest machine that can be bought is the limit.
:::

::: try
**A bigger database.** In the program change `long database = usersFor(dbMs(), 1);` to `usersFor(dbMs(), 2)`, a database machine with twice the cores (the Python program has the same line with `users_for`). The database now carries 367,659, the table shows that five program machines, at 345,600, are not enough and six are, and the limit has doubled without a new part. Then change it back and try `LAG_S = 5`: the standby is 5 seconds behind and a takeover can lose 128 writes.
:::

::: later
**Where this comes back.** Two troubles are left over. The first ends this rung: the database carries every read and every write, and 96 of the 100 calls of a user are reads, many of them for the same things again and again. A **cache**, a fast store next to the program machines that keeps recent answers, would answer most of them without the database, and **replicas**, copies that answer reads, would take what is left. Rung 4 adds both. The second trouble is hidden in the picture: **all the copies stand in one zone.** Law 6 multiplied their downtimes, and that is true only if they fail one at a time. A zone is one building with one power supply and one network, and when it fails every copy in it fails together. The target of rung 3 is not hurt by that. The target that comes at 500,000 daily users is.
:::

::: keep
**Keep:** a stateless tier is copied by adding machines: k machines carry k times the limit of one, and the group needs one more than the load needs, so that the loss of one leaves the rest at the plan. What cannot be copied sets the limit: the design carries at most (all the work ÷ the work that cannot be spread) × the one-box limit, here 1,376 ÷ 376 = 3.66 times, 183,829, whatever the number of program machines. A pair is down only when both are: 0.1% × 0.1% is 2.6 seconds a month, a database copy is a machine and a volume, and the two pairs in a row are down about 13 seconds. A copy needs a way to tell that its partner is dead, and the way takes time: 30 seconds and 6,383 calls here. **Derive:** the limit for k machines, the cap (a + d) ÷ d, the downtime of a pair and of a chain of pairs, the calls sent to a dead machine (rate × seconds), the writes inside the lag of the standby (rate × lag). **Watch:** the balancer and the takeover are counted as perfect, a session read costs the database, and copies in one zone are not independent.
:::

```python ex=pair-check hidden
from fractions import Fraction
from math import comb, ceil, floor

app = 100 * 10                                  # 100 calls of 10 ms
db = 24 * 12 + 72 * 1 + 4 * 4                   # feed loads, light reads, writes
ok = app == 1000 and db == 376


def limit(ms_a_day, machines=1):
    """The most users whose peak work fits the plan of that many machines, by trying."""
    lo, hi = 1, 10 ** 8
    while lo < hi:
        mid = (lo + hi + 1) // 2
        if Fraction(mid * ms_a_day * 3, 86400) <= 2400 * machines:
            lo = mid
        else:
            hi = mid - 1
    return lo


base = limit(db)
ok = ok and limit(app) == 69120 and base == 183829 and limit(app + db) == 50232
ok = ok and all(limit(app, k) == k * 69120 for k in range(1, 7))
carry = [min(limit(app, k), base) for k in range(1, 7)]
ok = ok and carry == [69120, 138240, 183829, 183829, 183829, 183829]
ok = ok and limit(app, 3) == 207360 and limit(app, 2) == 138240 < base < 207360
ok = ok and 691200 == 10 * 69120 and -(-base // 69120) == 3


def rounded(a, b):                              # 100 a / b, rounded half up
    return floor(Fraction(100 * a, b) + Fraction(1, 2))


rows = [(rounded(c, base), rounded(c, 50232)) for c in carry]
ok = ok and rows == [(38, 138), (75, 275), (100, 366), (100, 366), (100, 366), (100, 366)]
ok = ok and rounded(db, app + db) == 27
ok = ok and 3.659 < 1376 / 376 < 3.660 and 3.659 < base / 50232 < 3.660
ok = ok and 3.65 < 1 / 0.2733 < 3.67

# the pairs, exactly (a month is 2,592,000,000 ms)
q = Fraction(1, 1000)
month = 30 * 24 * 3600 * 1000
copy_down = 1 - (1 - q) ** 2                    # a database copy: machine and volume
both = 1 - (1 - q * q) * (1 - copy_down ** 2)
ok = ok and int(q * month) == 2592000 and int(q * q * month) == 2592
ok = ok and int(copy_down ** 2 * month) == 10357 and int(both * month) == 12949
ok = ok and 199 < 2592000 / 12949 < 201 and q * month / (q * q * month) == 1000

# one machine as the balancer would use up the allowance
with_balancer = 1 - (1 - both) * (1 - q)
minutes = float(with_balancer * month) / 60000
ok = ok and 43.4 < minutes < 43.43 and with_balancer * month > q * month

# a takeover that takes 5 minutes
ok = ok and Fraction(30 * 2, 1000) * 5 == Fraction(3, 10)
ok = ok and 0.17 < float(copy_down ** 2 * month) / 60000 < 0.18

# a group of four of which three must be up
short = sum(comb(4, j) * q ** j * (1 - q) ** (4 - j) for j in range(2, 5))
ok = ok and int(short * month) == 15531 and 15.5 < float(short * month) / 1000 < 15.6
ok = ok and short * month > q * q * month

# a session read of 1 ms in each of the 100 calls
ok = ok and limit(db + 100) == 145210

# a database machine with twice the cores
bigger = limit(db, 2)
ok = ok and bigger == 367659 and limit(app, 5) == 345600 < bigger <= limit(app, 6)

# the survivors after the loss of one of three machines at the plan of 60 percent
busy_after = Fraction(60 * 3, 2)
ok = ok and busy_after == 90 and 1 / (1 - Fraction(90, 100)) == 10
ok = ok and 1 / (1 - Fraction(60, 100)) == Fraction(5, 2)

# a dead machine for 30 seconds, and the writes inside the lag
rate = Fraction(base * 100 * 3, 86400)          # calls a second at the peak
ok = ok and 638 < rate < 639 and 212 < rate / 3 < 213 and ceil(rate / 3 * 30) == 6383
writes = Fraction(base * 4 * 3, 86400)
ok = ok and 25.5 < writes < 25.6 and ceil(writes * 1) == 26 and ceil(writes * 5) == 128

# Law 3: the calls inside the database at once equal the cores that are busy
inside = rate * Fraction(db, 100) / 1000
ok = ok and 2.399 < inside < 2.401 and Fraction(4 * 60, 100) == Fraction(24, 10)

# a lost update, and the conditional write that stops it
row = {"value": 5, "version": 1}


def write(new, seen, only_if_unchanged):
    if only_if_unchanged and row["version"] != seen:
        return False
    row["value"], row["version"] = new, row["version"] + 1
    return True


a_value, a_seen = row["value"], row["version"]
b_value, b_seen = row["value"], row["version"]
write(a_value + 1, a_seen, False)
write(b_value + 1, b_seen, False)
ok = ok and row["value"] == 6                   # two additions, and only one counted
row.update(value=5, version=1)
a_value, a_seen = row["value"], row["version"]
b_value, b_seen = row["value"], row["version"]
first = write(a_value + 1, a_seen, True)
second = write(b_value + 1, b_seen, True)
ok = ok and first and not second and row["value"] == 6
write(row["value"] + 1, row["version"], True)   # the loser reads again and tries again
ok = ok and row["value"] == 7
print("OK" if ok else "WRONG")
```

::: answer
**(a) 183,829 daily users, and (b) 3 program machines.** Each program machine adds 69,120, so ten of them could carry 691,200 on their own, but every one of them asks the same database machine, and that machine carries 183,829. Two program machines carry 138,240, which is short. Three carry 207,360, which is enough, so the third is the last machine that changes the limit. A fourth makes sense only as a spare. The common guess, 691,200, is ten times the limit of one machine, and it forgets the part that cannot be copied.

In symbols: the smaller of 10 × 69,120 = 691,200 and 183,829 is 183,829, and 183,829 ÷ 69,120 = 2.66, which rounds up to 3.
:::
