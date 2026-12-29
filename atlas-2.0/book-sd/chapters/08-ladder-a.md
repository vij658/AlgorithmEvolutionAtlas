<!-- V1 · 2026-12-28 22:19 CST -->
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

Now the table. With 1,000 users the disk lasts 1,330 days, a little over 3 and a half years, and the 4 cores are 1% busy at the peak. With 3,645 users the disk is full on day 365 and the cores are only 4% busy: a machine that is almost idle has no room left. With 10,000 users the disk is full in 133 days and the cores are 12% busy. The last row is the processor's own limit, 50,232 users, where the cores are at the plan of 60% busy at the peak, and the disk is full in 26 days. A table of the processor alone would say that this machine is good for 50,000 users, and it would be wrong: the disk says 3,645. The resource that a user spends in the largest share of what the machine has is the one that ends the design, and here it is not the one that does the work.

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
**Take the photos away.** In the program change `PHOTO_PERCENT` from 30 to 0 (in Python the same line holds `PHOTO_PERCENT = 30`). The disk limit jumps to 1,685,985 and the last line says that the processor ends it first, at 50,232. Then try 2, which is still the processor, with the disk good for 53,069, and 3, which is the disk again, at 35,754. Last, change `PEAK` from 3 to 2 and see the processor limit rise to 75,348 while the disk limit stays where it was.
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
