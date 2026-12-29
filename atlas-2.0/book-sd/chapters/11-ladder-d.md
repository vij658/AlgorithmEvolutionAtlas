<!-- V1 · 2026-12-29 03:07 CST -->
@@color blue

@@block 10 cells "Services and cells" AR-09 "Build the whole stack as ten complete cells of a million users behind a thin router, send each release to one cell at a time, and read each cell by its own signals against an error budget; cap each customer, and give it only a small group of workers. One bad release then reaches a tenth of the users, and the walk needs 26 more machines." needs=ax:series,ax:parallel,ax:queue,ax:fanout,ax:normal,ax:hashing

::: guess title="One bad release"
Rung 8 put a guard on every call and rung 9 gave every shard one history. One thing is still true of the whole design: it is one thing. All 33 shards run one release and share one set of pools. The walk has ten million daily users and 244 machines, and the promise is 99.99% over a year.

(a) The walk is built again as ten complete cells of a million users each. How many machines is that? <span class="blank">&nbsp;</span><br>
(b) A bug in a new release fails 10 calls in 100, in one cell of the ten. What share of all calls fail, and for how many hours does the month's error budget last? <span class="blank">&nbsp;</span><br>
(c) One customer sends 800 calls a second to a pool that serves 1,000, and 99 others send 8 each. What share of everyone's calls is lost? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 8 guarded every call and rung 9 gave every shard one history, and the design is still one thing. All 33 shards run one release and the program servers share one set of pools, so a bad release, a poison request or a noisy customer reaches every user at once. Copies do not help: Law 6 counts on copies that fail separately, and a bug is a fault that all of them share, since every copy runs the same code. The force at this rung is **change**. A system is changed all the time, by new releases and by the traffic of its own customers, and each change can hurt everyone. The answer is to limit the **blast radius**, the share of the users that one fault can reach, by building the system as walled parts that change and fail one at a time.

The design keeps its machines and its rules and builds them again in **cells**. The picture marks the four main parts with the numbers 1 to 4.

*Cells* (1). A **cell** is a complete copy of the stack: its own program servers, shards, queues and pools, and a **size limit that has been tested**, here 1,000,000 users. Ten million daily users make ten cells. By the numbers of the walk a cell needs ⌈1,000,000 ÷ 306,382⌉ = 4 shards of 3 copies and ⌈1,000,000 ÷ 69,120⌉ = 15 program servers, which is 27 machines, and ten cells need 270. When a cell is full the system gets one more cell, and no cell grows past the size that was tested.

*A thin router* (2). Something must send each user to a cell. The **router** holds a map from user to cell, as the shard map of rung 6 did. A rule of the kind *hash mod n* would send n ÷ (n + 1) of the users to another cell when one cell is added, 10 ÷ 11 = 90.9% for the eleventh, and each of them is data to move; with a map, a new cell takes only the users that someone chooses to move. The router must do almost nothing, because every call goes through it: it is in a row with every cell, and their uptimes multiply (Law 5).

*One cell at a time* (3). A release goes to one cell, waits there until the signals of that cell have looked healthy for long enough, and then goes to the next. If a signal turns bad, the release goes back. A bad release then reaches the users of one cell, 100 ÷ 10 = 10%, where one pool would give it to 100%, and a bug that fails 10% of the calls of one cell fails 0.1 × 0.1 = 1% of all calls. For a while two releases run side by side, so the old one must be able to read what the new one wrote, and a change of data format takes two releases. The ten cells are made from **one reviewed file**, the only way in: a change made by hand in one cell shows as a difference from the file, and it is either copied into the file or removed. By hand the cells would drift apart. Ten cells with 200 settings each are 2,000 settings, and if each is right 999 times in 1,000, all of them are right only 13.5% of the time.

*Seeing each cell* (4). A release can be stopped only if a bad one is seen, and seen soon. Each call leaves one **structured record**, with an id for the call and a trace id that goes with it from part to part. Three kinds of signals come from the records. **Metrics**, a few numbers over time, say that something is wrong; **traces**, which follow one call, say where; **logs**, one line for each event, say why. They are kept for each cell, so that a cell that differs from its neighbours shows at once. The promise of 99.99% becomes a number to spend, the **error budget**: 1 − 0.9999 = 0.0001 of the calls may fail, which is 52.56 minutes of a year or 4.32 minutes of a 30-day month. The **burn rate** is the error ratio now divided by the ratio allowed. At a rate of 1 the budget is spent just as the period ends, and at a rate of 100 it lasts 30 ÷ 100 = 0.3 days, which is 7.2 hours. An **alarm** pages a person when the budget burns fast, and it watches what the users feel, errors and slow calls, and not the temperature of a machine.

*Inside a cell.* Two more faults are held in the same way. A **noisy customer** sends more calls than the pool can serve, and all the customers share the loss. A **rate cap** for each customer stops it at the door. A **poison request** crashes the worker that runs it, and the retries of rung 8 carry it from worker to worker. So each customer is given only a small group of the workers, a different group for different customers, and the request kills only that group. The technique is called *shuffle sharding*, and the third program counts what it saves.

*Services.* A team may split the stack into **services**, each owned by one team, so that a release touches one of them. That divides the work among people, and it is not a way to go faster. Every call between services is a network call and needs the guards of rung 8, a change across the data of two services needs the saga of rung 9, and a call through five services in a row is up only as often as all five are (Law 5) and slow whenever one of them is (Law 7). Until the organisation asks for it, one program with clean modules is simpler. Cells are about faults and releases, and they need no services.

@@fig arch cells | Rung 10. The stack is built as ten complete cells of 1,000,000 users each (1), behind a thin router that holds a map from each user to a cell (2). A new release goes to one cell first and waits for healthy signals before it goes to the next (3). Each cell is seen on its own, so the bad cell shows errors of 10% while its neighbours look healthy (4).

**What it buys.** *A small blast radius.* One bad release reaches the users of one cell, 10% and not 100%. A bug that fails 10% of the calls in one cell fails 1% of all calls, and the month's error budget lasts 7.2 hours and not 43.2 minutes (the programs below). *Faults that stay in their place.* A cap holds a noisy customer, so that the 99 quiet customers lose nothing and not 37.2% of their calls, and a poison request kills only the small group of workers of its customer, at worst 3 other customers of 99 and not all of them. *A system that can be seen.* Each call leaves a record, each cell has signals of its own, and the alarm reads the burn rate of the error budget. *A safe way to change.* A release moves one cell at a time and goes back when a signal turns bad, and every cell comes from one reviewed file.

**What it costs.** *More machines.* Ten cells need 270 machines against 244, which is 26 more, 10.7%, because each cell rounds up its own parts and repeats its own fixed parts; the price climbs faster as the cells get smaller, and 100 cells need 500. *A router in a row.* Up 99.999%, it adds 315 seconds of downtime a year, more than the 167 of a cell, so it must stay small and be more reliable than what it serves. *Slower releases.* A release that waits 15 minutes in each of ten cells takes 10 × 15 = 150 minutes, 2.5 hours, to reach everyone. *Data to read.* A record of 500 bytes for each of the 1,000,000,000 calls a day is 500 GB a day, and someone must read the signals: an alarm that pages too often is turned off. *Services have a price.* Five services in a row, each up 99.99%, are down 15,765 seconds a year, five times the 3,154 that 99.99% allows.

In symbols: a cell of u users needs ⌈u ÷ 306,382⌉ shards of 3 copies and ⌈u ÷ 69,120⌉ program servers. For u = 1,000,000 that is 4 × 3 + 15 = 27 machines, ten cells are 270, and 270 − 244 = 26 more, 26 ÷ 244 = 10.7%. A bad release reaches 100 ÷ 10 = 10% of the users, and a bug that fails a share b of the calls of one cell of N fails b ÷ N of all calls: 0.1 ÷ 10 = 0.01. The error budget is 1 − 0.9999 = 0.0001, and the burn rate is the error ratio ÷ 0.0001 = 0.01 ÷ 0.0001 = 100, so the budget of a period lasts period ÷ burn rate = 30 days ÷ 100 = 0.3 days = 7.2 hours, or 30 days ÷ 1,000 = 43.2 minutes if every cell has the bug. A router in a row with a cell: 1 − 0.9999947152 × 0.99999 = 0.0000152848, and 0.0000152848 × 525,600 minutes = 8.03 minutes a year.

The first program counts what the walls cost. For each number of cells it divides the ten million users evenly, finds the shards and program servers that one cell needs, each rounded up with `ceilDiv` of rung 7 since a machine is whole, and multiplies by the number of cells. The first row, one cell, is the walk of rung 9. The last column is the share of the users that one bad release reaches, 100 ÷ the number of cells. Below the table the program puts a router in a row with a cell built as at rung 5, three program servers in three zones and a pair of database copies, with `chain` and `copies` from there. Then it puts five services in a row, and last it counts the chance that the 2,000 settings of ten cells, made by hand, are all right.

```java ex=cells1
static final long USERS = 10_000_000;           // daily users (the walk)
static final long PER_SHARD = 306_382;          // users that a shard carries (rung 7)
static final long PER_SERVER = 69_120;          // users that a program server carries
static final long COPIES = 3;                   // copies of a shard (rung 9)
static final long ONE = 1_000_000_000;          // parts in a billion (ppb)
static final long UP = 999_000_000;             // a machine or a volume: up 99.9%
static final long ZONE_UP = 999_700_000;        // a zone: up 99.97% (invented)
static final long ROUTER_UP = 999_990_000;      // the router: up 99.999% (invented)
static final long SERVICE_UP = 999_900_000;     // one service: up 99.99% (invented)
static final long TARGET_UP = 999_900_000;      // the target: up 99.99% in a year
static final long YEAR_S = 31_536_000;          // seconds in a 365-day year
static final long SETTINGS = 10 * 200;          // ten cells, 200 settings in each

static long ceilDiv(long a, long b) {           // a divided by b, rounded up
    return (a + b - 1) / b;
}

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String tenths(long t) {                  // tenths as text: 107 becomes 10.7
    return t / 10 + "." + t % 10;
}

static long chain(long a, long b) {             // two parts in a row: multiply the ups
    return a * b / ONE;
}

static long copies(long up, int k) {            // k copies: down only if all k are
    long down = ONE - up;
    long allDown = down;
    for (int i = 1; i < k; i++) {
        allDown = allDown * down / ONE;
    }
    return ONE - allDown;
}

static long seconds(long up) {                  // seconds down in a year, rounded
    return roundDiv(YEAR_S * (ONE - up), ONE);
}

public static void main(String[] args) {
    System.out.println("cells  shards  servers  machines a cell  in all  more"
                       + "  percent more  share hit");
    long base = 0;
    for (long cells : new long[] {1, 2, 5, 10, 20, 50, 100}) {
        long size = USERS / cells;                      // users in one cell
        long shards = ceilDiv(size, PER_SHARD);
        long servers = ceilDiv(size, PER_SERVER);
        long each = shards * COPIES + servers;
        long total = cells * each;
        if (cells == 1) {
            base = total;
        }
        System.out.printf("%5d%8d%9d%17d%8d%6d%14s%11s%n", cells, shards, servers,
                          each, total, total - base,
                          tenths(roundDiv(1000 * (total - base), base)),
                          100 / cells + "%");
    }

    System.out.println();
    long server = chain(ZONE_UP, UP);                   // a server needs its zone
    long database = chain(server, UP);                  // a copy: and its volume
    long cell = chain(copies(server, 3), copies(database, 2));
    long both = chain(cell, ROUTER_UP);

    System.out.println("a cell alone: up " + cell + " ppb, down " + seconds(cell)
                       + " s a year");
    System.out.println("the router alone: down " + seconds(ROUTER_UP) + " s a year");
    System.out.println("router and cell in a row: up " + both + " ppb, down "
                       + seconds(both) + " s a year, "
                       + tenths(roundDiv(10 * seconds(both), 60)) + " minutes");

    long line = ONE;
    for (int i = 0; i < 5; i++) {
        line = chain(line, SERVICE_UP);
    }
    System.out.println("5 services in a row, each up 99.99%: down " + seconds(line)
                       + " s a year, " + seconds(TARGET_UP) + " allowed");

    long settings = ONE;
    for (long i = 0; i < SETTINGS; i++) {
        settings = chain(settings, UP);
    }
    System.out.println(SETTINGS + " settings by hand, each right 999 times in 1000: "
                       + "all right " + tenths(roundDiv(1000 * settings, ONE))
                       + " percent");
}
```

```python ex=cells1
USERS = 10_000_000                  # daily users (the walk)
PER_SHARD = 306_382                 # users that a shard carries (rung 7)
PER_SERVER = 69_120                 # users that a program server carries
COPIES = 3                          # copies of a shard (rung 9)
ONE = 1_000_000_000                 # parts in a billion (ppb)
UP = 999_000_000                    # a machine or a volume: up 99.9%
ZONE_UP = 999_700_000               # a zone: up 99.97% (invented)
ROUTER_UP = 999_990_000             # the router: up 99.999% (invented)
SERVICE_UP = 999_900_000            # one service: up 99.99% (invented)
TARGET_UP = 999_900_000             # the target: up 99.99% in a year
YEAR_S = 31_536_000                 # seconds in a 365-day year
SETTINGS = 10 * 200                 # ten cells, 200 settings in each


def ceil_div(a, b):                 # a divided by b, rounded up
    return (a + b - 1) // b


def round_div(a, b):                # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def tenths(t):                      # tenths as text: 107 becomes 10.7
    return f"{t // 10}.{t % 10}"


def chain(a, b):                    # two parts in a row: multiply the ups
    return a * b // ONE


def copies(up, k):                  # k copies: down only if all k are
    down = ONE - up
    all_down = down
    for _ in range(1, k):
        all_down = all_down * down // ONE
    return ONE - all_down


def seconds(up):                    # seconds down in a year, rounded
    return round_div(YEAR_S * (ONE - up), ONE)


print("cells  shards  servers  machines a cell  in all  more"
      "  percent more  share hit")
base = 0
for cells in (1, 2, 5, 10, 20, 50, 100):
    size = USERS // cells                       # users in one cell
    shards = ceil_div(size, PER_SHARD)
    servers = ceil_div(size, PER_SERVER)
    each = shards * COPIES + servers
    total = cells * each
    if cells == 1:
        base = total
    more = tenths(round_div(1000 * (total - base), base))
    print(f"{cells:5d}{shards:8d}{servers:9d}{each:17d}{total:8d}"
          f"{total - base:6d}{more:>14}{str(100 // cells) + '%':>11}")

print()
server = chain(ZONE_UP, UP)                     # a server needs its zone
database = chain(server, UP)                    # a copy: and its volume
cell = chain(copies(server, 3), copies(database, 2))
both = chain(cell, ROUTER_UP)

print(f"a cell alone: up {cell} ppb, down {seconds(cell)} s a year")
print(f"the router alone: down {seconds(ROUTER_UP)} s a year")
print(f"router and cell in a row: up {both} ppb, down {seconds(both)} s a year, "
      f"{tenths(round_div(10 * seconds(both), 60))} minutes")

line = ONE
for _ in range(5):
    line = chain(line, SERVICE_UP)
print(f"5 services in a row, each up 99.99%: down {seconds(line)} s a year, "
      f"{seconds(TARGET_UP)} allowed")

settings = ONE
for _ in range(SETTINGS):
    settings = chain(settings, UP)
print(f"{SETTINGS} settings by hand, each right 999 times in 1000: "
      f"all right {tenths(round_div(1000 * settings, ONE))} percent")
```

The table is the price of the walls. The first row is the walk, 33 shards and 145 program servers, 244 machines. Ten cells, the fourth row, need 4 shards and 15 servers for a million users, 27 machines a cell and **270 in all, 26 more than 244, which is 10.7%**, and one bad release reaches **a tenth** of the users. In this count the whole extra is rounding: a cell needs 3.26 shards and 14.47 servers and gets 4 and 15, where one big fleet rounds once. A real cell repeats other fixed parts too, its queues, its pools and its alarms, and the router is not counted. The price does not rise evenly. Two cells cost 4 machines more and five cost 6, but the cells then get small, and a shard of three copies is the smallest piece that there is: at 50 cells a cell is one shard and 3 servers, 6 machines, and at 100 cells a cell of only 100,000 users still needs one shard of 3 copies and 2 servers, so 100 cells need **500 machines, twice the walk**. The number of cells is a choice between the damage that a bad release may do, 100 ÷ cells, and the machines; the walk takes ten.

The next three lines are Law 5. A cell built as at rung 5 is down 167 seconds a year. The router, up 99.999% (an invented number), is down 315 seconds a year on its own, almost twice as long as the whole cell, and the two in a row are down **482 seconds, 8.0 minutes**. That is inside the 3,154 seconds that 99.99% allows, and it leaves 2,672 seconds, 44.5 minutes, for releases and failovers. Parts in a row multiply their uptime, so the router must be more reliable than anything behind it. The same law counts the services. Five in a row, each up 99.99%, are down 15,765 seconds a year, **five times the allowance**: a call that crosses many services is only as good as the product of them. The last line is the cost of making ten cells by hand: 2,000 settings, each right 999 times in 1,000, are all right in only 13.5% of the tries, so in 86.5% of them at least one cell differs from the others, and nobody knows which. From one reviewed file every cell is made from the same text, and a difference is a change that someone has to explain.

The second program is the clock of the error budget. It takes a steady 10,000 calls a second; any steady rate gives the same times, since the budget grows with the traffic. A promise of 99.99% over 30 days allows 1 failed call in 10,000, which is 2,592,000 failed calls. For a bug that fails 10%, 1% or 0.1% of the calls that it reaches, in one pool or in 1 cell of 10, the program replays the month one second at a time: it adds the failed calls of each second to a total, until the total reaches the budget. The burn rate printed beside it is the error ratio divided by the ratio allowed. The second table asks what a slow alarm costs, as the share of the month's budget that a bug has spent when it is found, and the last line counts the records.

```java ex=cells2
static final long CALLS_S = 10_000;             // calls a second (any rate: same times)
static final long PERIOD_S = 2_592_000;         // a period of 30 days, in seconds
static final long ALLOWED = 10_000;             // 99.99%: 1 failed call in 10,000
static final long CELLS = 10;
static final long USERS = 10_000_000;           // daily users
static final long CALLS_DAY = 100;              // calls of one user in a day
static final long RECORD = 500;                 // bytes in the record of one call

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String tenths(long t) {                  // tenths as text: 432 becomes 43.2
    return t / 10 + "." + t % 10;
}

static String span(long s) {                    // seconds as minutes, hours or days
    if (s < 7_200) {
        return tenths(roundDiv(10 * s, 60)) + " minutes";
    }
    if (s < 172_800) {
        return tenths(roundDiv(10 * s, 3_600)) + " hours";
    }
    return tenths(roundDiv(10 * s, 86_400)) + " days";
}

public static void main(String[] args) {
    long budget = CALLS_S * PERIOD_S / ALLOWED;         // failed calls allowed
    System.out.println("allowed: 1 failed call in " + ALLOWED + ", so " + budget
                       + " in 30 days");
    System.out.println();

    System.out.println("bug fails  where          burn rate   budget empty after");
    for (long bugPer1000 : new long[] {100, 10, 1}) {   // fails 10%, 1%, 0.1%
        for (long cells : new long[] {1, CELLS}) {
            long failed = CALLS_S * bugPer1000 / (1000 * cells);  // failed a second
            long burn = failed * ALLOWED / CALLS_S;

            long spent = 0;
            long second = 0;
            while (spent < budget) {                    // replay it by the second
                spent += failed;
                second++;
            }

            String where = cells == 1 ? "one pool" : "1 cell of " + cells;
            System.out.printf("%8s%%  %-14s%10d   %s%n", tenths(bugPer1000), where,
                              burn, span(second));
        }
    }
    System.out.println();

    System.out.println("percent of the month's budget spent by a bug that fails 10%");
    System.out.println("found after   one pool   1 cell of 10");
    for (long minutes : new long[] {5, 15, 60}) {
        long pool = CALLS_S / 10 * 60 * minutes;        // failed calls in that time
        long cell = pool / CELLS;
        System.out.printf("%3d minutes%11s%15s%n", minutes,
                          tenths(roundDiv(1000 * pool, budget)),
                          tenths(roundDiv(1000 * cell, budget)));
    }
    System.out.println();

    long calls = USERS * CALLS_DAY;
    long gbDay = calls * RECORD / 1_000_000_000;
    System.out.println("records: " + calls + " calls a day of " + RECORD + " bytes: "
                       + gbDay + " GB a day, " + 30 * gbDay + " GB in 30 days");
}
```

```python ex=cells2
CALLS_S = 10_000                    # calls a second (any rate: same times)
PERIOD_S = 2_592_000                # a period of 30 days, in seconds
ALLOWED = 10_000                    # 99.99%: 1 failed call in 10,000
CELLS = 10
USERS = 10_000_000                  # daily users
CALLS_DAY = 100                     # calls of one user in a day
RECORD = 500                        # bytes in the record of one call


def round_div(a, b):                # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def tenths(t):                      # tenths as text: 432 becomes 43.2
    return f"{t // 10}.{t % 10}"


def span(s):                        # seconds as minutes, hours or days
    if s < 7_200:
        return tenths(round_div(10 * s, 60)) + " minutes"
    if s < 172_800:
        return tenths(round_div(10 * s, 3_600)) + " hours"
    return tenths(round_div(10 * s, 86_400)) + " days"


budget = CALLS_S * PERIOD_S // ALLOWED          # failed calls allowed
print(f"allowed: 1 failed call in {ALLOWED}, so {budget} in 30 days")
print()

print("bug fails  where          burn rate   budget empty after")
for bug_per_1000 in (100, 10, 1):               # fails 10%, 1%, 0.1%
    for cells in (1, CELLS):
        failed = CALLS_S * bug_per_1000 // (1000 * cells)    # failed a second
        burn = failed * ALLOWED // CALLS_S

        spent = 0
        second = 0
        while spent < budget:                   # replay it by the second
            spent += failed
            second += 1

        where = "one pool" if cells == 1 else f"1 cell of {cells}"
        print(f"{tenths(bug_per_1000):>8}%  {where:<14}{burn:10d}   {span(second)}")
print()

print("percent of the month's budget spent by a bug that fails 10%")
print("found after   one pool   1 cell of 10")
for minutes in (5, 15, 60):
    pool = CALLS_S // 10 * 60 * minutes         # failed calls in that time
    cell = pool // CELLS
    print(f"{minutes:3d} minutes{tenths(round_div(1000 * pool, budget)):>11}"
          f"{tenths(round_div(1000 * cell, budget)):>15}")
print()

calls = USERS * CALLS_DAY
gb_day = calls * RECORD // 1_000_000_000
print(f"records: {calls} calls a day of {RECORD} bytes: {gb_day} GB a day, "
      f"{30 * gb_day} GB in 30 days")
```

The first line is the budget: 1 failed call in 10,000 is allowed, which is 2,592,000 failed calls in 30 days. The table has one row for each bug and each place. The top row is a bug that fails 10% of the calls that it reaches, in one pool: 10% of all calls fail, the burn rate is 0.1 ÷ 0.0001 = 1,000, and the replay empties the month's budget in 2,592 seconds, **43.2 minutes**. In one cell of ten, the same bug fails 1% of all calls, a burn rate of 100, and the budget lasts 25,920 seconds, **7.2 hours**. Read down the table. Each time the burn rate falls by a factor of ten, the budget lasts ten times as long, and a cell of ten is one such step. The last row is the border: a bug that fails 0.1% of the calls of one cell fails 0.01% of all calls, a burn rate of 1, and it spends the budget just as the 30 days end. It is the failure that the promise allows.

The second table is the cost of looking. A page comes some minutes after a bug starts, and those minutes are paid for in budget. In one pool, 5 minutes of a bug that fails 10% spend 11.6% of the month's budget, 15 minutes spend 34.7%, and an hour spends **138.9%**: the budget was gone, and the promise broken, at minute 43. In one cell the same minutes spend 1.2%, 3.5% and 13.9%, a tenth as much. Cells do not make the alarm quicker. They make each minute of waiting ten times cheaper. The last line is what seeing costs. A record of 500 bytes for each of the 1,000,000,000 calls a day is 500 GB a day, and 15,000 GB in 30 days. Metrics stay a few numbers however many calls there are, and logs grow with the traffic, so most of the cost of seeing is in the logs.

The third program looks inside a cell. A pool serves 1,000 calls a second. 99 customers make 8 calls a second and one makes 800, and the program first prints what is lost with no cap and with a cap of 20 for each customer. Then it takes a pool of 8 workers and a **poison request**, a request that crashes the worker that runs it. The retries of rung 8 send it to a second worker and a third, and a customer that sends one kills every worker that it can reach. So the program gives each customer only k of the 8 workers. It lists every group of k workers as a number with one bit for each worker, as Law 13 did for copies, and `Integer.bitCount(m) == k` keeps the groups with k workers. The 100 customers take the groups in turn. Each customer then plays the poison customer, and the program counts the others that lose every worker (`(mask[i] & dead) == mask[i]` says that all the workers of customer i are among the dead) and the others that lose only some. It prints the worst case over all the poison customers.

```java ex=cells3
static final long CAPACITY = 1_000;             // calls a second the pool can serve
static final long QUIET = 99;                   // customers that make 8 calls a second
static final long QUIET_RATE = 8;
static final long NOISY_RATE = 800;             // one customer makes 800 calls a second
static final long CAP = 20;                     // most calls a second for one customer
static final int WORKERS = 8;                   // workers in the pool
static final int CUSTOMERS = 100;

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String tenths(long t) {                  // tenths as text: 372 becomes 37.2
    return t / 10 + "." + t % 10;
}

static long lost(long demand) {                 // calls lost, in tenths of a percent
    return roundDiv(1000 * Math.max(0, demand - CAPACITY), demand);
}

static long ways(int n, int k) {                // the ways to pick k of n workers
    long w = 1;
    for (int i = 0; i < k; i++) {
        w = w * (n - i) / (i + 1);
    }
    return w;
}

public static void main(String[] args) {
    System.out.println("one pool of " + CAPACITY + " calls a second: " + QUIET
                       + " customers at " + QUIET_RATE + ", one at " + NOISY_RATE);

    long demand = QUIET * QUIET_RATE + NOISY_RATE;
    System.out.println("no cap: demand " + demand + ", so " + tenths(lost(demand))
                       + " percent of every customer's calls are lost");

    long capped = QUIET * QUIET_RATE + CAP;
    System.out.println("cap of " + CAP + ": demand " + capped
                       + ", the quiet customers lose " + tenths(lost(capped))
                       + " percent, the noisy one "
                       + tenths(roundDiv(1000 * (NOISY_RATE - CAP), NOISY_RATE))
                       + " percent");
    System.out.println();

    System.out.println("workers for each   ways to pick   most customers down"
                       + "   most with fewer workers");

    for (int k : new int[] {1, 2, 3, 4, 8}) {
        int[] groups = new int[1 << WORKERS];           // the sets of k workers,
        int count = 0;                                  // each as a number of bits
        for (int m = 0; m < (1 << WORKERS); m++) {
            if (Integer.bitCount(m) == k) {
                groups[count++] = m;
            }
        }

        int[] mask = new int[CUSTOMERS];                // the workers of each customer
        for (int i = 0; i < CUSTOMERS; i++) {
            mask[i] = groups[i % count];
        }

        int mostDown = 0;
        int mostFewer = 0;
        for (int poison = 0; poison < CUSTOMERS; poison++) {
            int dead = mask[poison];                    // the workers that it kills
            int down = 0;
            int fewer = 0;

            for (int i = 0; i < CUSTOMERS; i++) {
                if (i != poison && (mask[i] & dead) == mask[i]) {
                    down++;                             // all of its workers are dead
                } else if (i != poison && (mask[i] & dead) != 0) {
                    fewer++;                            // some are dead, some are not
                }
            }

            mostDown = Math.max(mostDown, down);
            mostFewer = Math.max(mostFewer, fewer);
        }
        System.out.printf("%16d%15d%22d%26d%n", k, count, mostDown, mostFewer);
    }
    System.out.println();

    System.out.println("100 workers, 5 for each customer: " + ways(100, 5)
                       + " ways to pick");
}
```

```python ex=cells3
CAPACITY = 1_000                    # calls a second the pool can serve
QUIET = 99                          # customers that make 8 calls a second
QUIET_RATE = 8
NOISY_RATE = 800                    # one customer makes 800 calls a second
CAP = 20                            # most calls a second for one customer
WORKERS = 8                         # workers in the pool
CUSTOMERS = 100


def round_div(a, b):                # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def tenths(t):                      # tenths as text: 372 becomes 37.2
    return f"{t // 10}.{t % 10}"


def lost(demand):                   # calls lost, in tenths of a percent
    return round_div(1000 * max(0, demand - CAPACITY), demand)


def ways(n, k):                     # the ways to pick k of n workers
    w = 1
    for i in range(k):
        w = w * (n - i) // (i + 1)
    return w


print(f"one pool of {CAPACITY} calls a second: {QUIET} customers at {QUIET_RATE}, "
      f"one at {NOISY_RATE}")

demand = QUIET * QUIET_RATE + NOISY_RATE
print(f"no cap: demand {demand}, so {tenths(lost(demand))} percent "
      f"of every customer's calls are lost")

capped = QUIET * QUIET_RATE + CAP
print(f"cap of {CAP}: demand {capped}, the quiet customers lose "
      f"{tenths(lost(capped))} percent, the noisy one "
      f"{tenths(round_div(1000 * (NOISY_RATE - CAP), NOISY_RATE))} percent")
print()

print("workers for each   ways to pick   most customers down"
      "   most with fewer workers")

for k in (1, 2, 3, 4, 8):
    groups = [m for m in range(1 << WORKERS)    # the sets of k workers,
              if m.bit_count() == k]            # each as a number of bits

    mask = [groups[i % len(groups)]             # the workers of each customer
            for i in range(CUSTOMERS)]

    most_down = 0
    most_fewer = 0
    for poison in range(CUSTOMERS):
        dead = mask[poison]                     # the workers that it kills
        down = 0
        fewer = 0

        for i in range(CUSTOMERS):
            if i != poison and (mask[i] & dead) == mask[i]:
                down += 1                       # all of its workers are dead
            elif i != poison and (mask[i] & dead) != 0:
                fewer += 1                      # some are dead, some are not

        most_down = max(most_down, down)
        most_fewer = max(most_fewer, fewer)
    print(f"{k:16d}{len(groups):15d}{most_down:22d}{most_fewer:26d}")
print()

print(f"100 workers, 5 for each customer: {ways(100, 5)} ways to pick")
```

The pool is asked for 99 × 8 + 800 = 1,592 calls a second and serves 1,000, so 592 are lost, **37.2% of every customer's calls**: the 99 quiet customers pay for one noisy one, as in Law 4, where a load above the capacity cannot be served. With a cap of 20 the noisy customer is cut to 20, and the demand is 99 × 8 + 20 = 812, below 1,000. The quiet customers lose nothing, and the noisy one loses 780 of its 800 calls, 97.5%, which is its own doing and it is told at once.

The table is about the poison request. The last row is a pool in which every customer can reach all 8 workers: one poison customer takes down all 99 others. With a group of k workers for each customer, only the customers whose whole group is dead go down. With 2 workers each there are 28 groups, and the worst case is **3 other customers down**, against 99. The price is in the last column: 45 customers lose one of their 2 workers and run with half the capacity. With groups of 3 or 4, the customers down fall to 1 and the customers with fewer workers rise to 84 and 98, so a bigger group makes a customer harder to kill and easier to bruise. The way out is a small group from a big pool, and the last line shows how big: 100 workers, 5 for each customer, can be picked in 75,287,520 ways. If the groups were drawn by chance, the chance that some two of the 100 customers draw the same group is at most 4,950 ÷ 75,287,520 = 0.0066%, where 4,950 is the number of pairs of customers. The counts of the table are the best case, since the program gives the groups in turn, as even a spread as there can be, and a spread by chance would sometimes put two customers on the same group.

::: logic
**Which laws say so.** Law 4: a customer that pushes the demand above the capacity makes everyone share the loss, 592 of 1,592 calls, 37.2%, and a cap keeps the demand below what the pool can serve. Law 5: the router, the services of a call and the settings of the cells are all parts in a row, so their uptimes multiply: a router up 99.999% adds 315 seconds a year, five services up 99.99% are down 15,765, and 2,000 settings made by hand are all right 13.5% of the time. Law 6: copies help against faults that are apart, and a bad release is on all copies at once; a cell moves the release apart in time, one cell and then the next. Law 7: a call through five services is slow when any one of them is, by the same arithmetic as a request that waits for five calls. Law 9: with 244 machines something fails every 4.10 days, so faults are routine and the only question is how far each one reaches. Law 16: a good hash spreads the customers over the cells almost evenly, but a hot customer stays in its one cell however many cells there are, so the wall is where its harm ends, and a rule of the kind *hash mod n* moves n ÷ (n + 1) of the users when a cell is added, which is why the router holds a map. **Build complete cells with a tested size behind a thin router with a map. Send each release to one cell at a time, and read the signals of each cell against an error budget. Cap each customer, and give it only a small group of workers. Then a bad release reaches a tenth of the users, for 26 more machines, and the budget of a month lasts 7.2 hours and not 43.2 minutes.**
:::

::: breaks
**When the answer changes.** (1) *The size limit is a measurement.* The cell of 1,000,000 users is the size that was tested. If a cell was tested only to 500,000 users the walk needs 20 cells and 280 machines, and at 2,000,000 it needs 5 cells and 250. The tested size sets the number of cells, and not the other way round. (2) *The cells share something underneath.* A control plane, a name service, a store, a tool that deploys: whatever the cells share is a road for a fault from one to the next, and the blast radius is the share of the users that depend on the shared part, 100% if all of them do. (3) *The bug is slower than the hold.* A release goes on to the next cell when the signals look healthy. A bug that shows only after hours, a slow leak or a job that runs once a month, reaches every cell before it shows. The hold must be longer than the time that such a bug needs, or the release must be staged by what it touches as well. (4) *A change that cannot be undone.* Going back changes the code and not the data. What the new release wrote stays, and the old release must be able to read it, which is why a change of format takes two releases. (5) *A router that is not small.* It is in a row with every cell, and at 99.999% it costs 315 seconds a year, more than the cell's 167. A router with rules of its own is a new single point of failure. (6) *An alarm on the wrong thing.* An alarm on a cause, such as processor load, pages for nothing and misses what the users feel. One that waits for the whole budget to be spent pages too late, and one that pages too often is turned off. (7) *A limit only at the front.* A cap at the door does not protect a store behind it that every customer shares: the limit must stand in front of every shared part. (8) *One pool may be enough.* Cells cost 26 machines and a router. A system that can bear a bad hour can keep one pool with its caps and guards, and send a release to 1% of the traffic first: a bug that fails 10% of those calls fails 0.01 × 0.1 = 0.1% of all calls. And a modular monolith, one program with clean modules, serves a team until the organisation asks for services.
:::

::: try
**A better router, a tighter promise, a cap with no room.** In the first program change `ROUTER_UP` to `999_999_000`, a router that is up 99.9999%. It is down 32 seconds a year, and the router and the cell together 198 seconds, 3.3 minutes, only a little more than the 167 of the cell alone: a router several times better than what it serves stops mattering. Put it back. In the second program change `ALLOWED` to `100_000`, a promise of 99.999%. The budget is ten times smaller, 259,200 failed calls, and every time is ten times shorter. A bug that fails 10% empties it in 4.3 minutes in one pool and 43.2 minutes in one cell, and 5 minutes of it spend 115.7% of the budget in a pool, which is more than all of it, and 11.6% in a cell. Each extra nine takes the budget down by a factor of ten, and the alarm must be ten times quicker. Put it back. In the third program change `CAP` to `220`. The quiet customers use 99 × 8 = 792 calls a second, so the noisy one can use 208 before anyone loses, and a cap of 220 gives a demand of 1,012: 1.2% of everyone's calls are lost, and the noisy customer loses 72.5% of its own. The caps must leave room.
:::

::: later
**Where this comes back.** Every release now goes to one cell first, every fault has a wall, and the system can be seen. What the walls do not hold is a fault under all the cells. The ten cells stand in one Region: one set of zones, one control plane, one name service and one distance to the users. A whole Region can be lost, and then every cell goes with it. And distance is not a fault that can be fixed (Law 2): a user 8,000 km away pays at least 8,000 ÷ 100 = 80 ms there and back, so a page that needs four round trips in a row takes at least 320 ms, more than a target of 200 ms, whatever is bought. Rung 11 puts a second Region far from the first. It pays for it in money, and with the question that Law 14 asks of two places that cannot hear each other: what each of them does while it cannot.
:::

::: keep
**Keep:** when one fault or one release must not reach everyone, build **complete cells**, each with a tested size limit, behind a **thin router** that holds a map: here ten cells of 1,000,000 users, 270 machines against 244. Send each release to **one cell at a time** and read the **signals of each cell** against an **error budget**: a bad release reaches 10% of the users, and a bug that fails 10% of the calls of one cell fails 1% of all calls, so the budget of a month lasts 7.2 hours and not 43.2 minutes. Make every cell from **one reviewed file**: by hand, 2,000 settings are all right 13.5% of the time. Hold a noisy customer with a **cap**, which turns 37.2% lost into nothing, and a poison request with **a small group of workers** for each customer, 3 other customers down at worst, where one pool loses 99. The router, the services and the settings are in a row, so keep them few and good. **Derive:** the machines of a cell, ⌈users ÷ per shard⌉ × 3 + ⌈users ÷ per server⌉; the blast radius, 100 ÷ cells; the burn rate, the error ratio ÷ the ratio allowed; the time to empty, the period ÷ the burn rate; the downtime of a router and a cell in a row, the two added. **Watch:** whatever the cells share, a router that grows, an alarm on a cause, a bug that is slower than the hold.
:::

```python ex=cells-check hidden
import itertools
import math
from fractions import Fraction
from math import comb


def half_up(x):                                 # round to the nearest whole, halves up
    return int(x + Fraction(1, 2))


def text(n, places):                            # 1234 with 2 places becomes 12.34
    return f"{n // 10 ** places}.{n % 10 ** places:0{places}d}"


ok = True

# machines for each number of cells, by exact fractions and a ceiling
USERS, PER_SHARD, PER_SERVER = 10_000_000, 306_382, 69_120
machine_ms = 4 * 1000 * Fraction(6, 10) * 86_400     # work a machine does in a day at the plan
ok = ok and machine_ms == 207_360_000 and machine_ms / (3 * 1000) == PER_SERVER
ok = ok and math.floor(machine_ms / 3 / Fraction(2256, 10)) == PER_SHARD    # 225.6 ms a user-day
table = []
for cells in (1, 2, 5, 10, 20, 50, 100):
    size = Fraction(USERS, cells)
    shards = math.ceil(size / PER_SHARD)
    servers = math.ceil(size / PER_SERVER)
    table.append((cells, shards, servers, 3 * shards + servers, cells * (3 * shards + servers)))
ok = ok and table == [(1, 33, 145, 244, 244), (2, 17, 73, 124, 248), (5, 7, 29, 50, 250),
                      (10, 4, 15, 27, 270), (20, 2, 8, 14, 280), (50, 1, 3, 6, 300),
                      (100, 1, 2, 5, 500)]
more = [row[4] - 244 for row in table]
ok = ok and more == [0, 4, 6, 26, 36, 56, 256]
ok = ok and [text(half_up(Fraction(1000 * x, 244)), 1) for x in more] == \
    ["0.0", "1.6", "2.5", "10.7", "14.8", "23.0", "104.9"]
ok = ok and [100 // row[0] for row in table] == [100, 50, 20, 10, 5, 2, 1]
ok = ok and all(100 % row[0] == 0 for row in table)
ok = ok and 33 * 3 + 145 == 244 and 4 * 3 + 15 == 27 and 10 * 27 == 270
ok = ok and [text(half_up(100 * Fraction(1_000_000, d)), 2) for d in (PER_SHARD, PER_SERVER)] == \
    ["3.26", "14.47"]
ok = ok and math.ceil(Fraction(USERS, PER_SHARD)) == 33 and math.ceil(Fraction(USERS, PER_SERVER)) == 145
ok = ok and 3 * 33 + 145 == 244

# the router in a row with a cell: exact fractions, then the whole numbers of the program
year = 365 * 86_400
zone_down, machine_up, volume_up = Fraction(3, 10_000), Fraction(999, 1000), Fraction(999, 1000)
server = (1 - zone_down) * machine_up
database = server * volume_up
cell = (1 - (1 - server) ** 3) * (1 - (1 - database) ** 2)
ok = ok and abs(cell * 10 ** 9 - 999_994_716) < 1
ok = ok and round(float(cell), 10) == 0.9999947152
router = Fraction(99_999, 100_000)
both = cell * router
down = {"cell": (1 - cell) * year, "router": (1 - router) * year, "both": (1 - both) * year}
ok = ok and [half_up(down[k]) for k in ("cell", "router", "both")] == [167, 315, 482]
ok = ok and text(half_up(10 * down["both"] / 60), 1) == "8.0"
ok = ok and text(half_up(100 * (1 - both) * 525_600), 2) == "8.03"
ok = ok and round(float(1 - both), 10) == 0.0000152848
allowed = Fraction(year, 10_000)
ok = ok and allowed == Fraction(31_536, 10) and half_up(allowed) == 3154
ok = ok and half_up(allowed - down["both"]) == 2672
ok = ok and text(half_up(10 * (allowed - down["both"]) / 60), 1) == "44.5"
ok = ok and half_up(100 * down["router"] / down["cell"]) == 189            # almost twice
better = Fraction(999_999, 1_000_000)           # the try-it: a router up 99.9999%
down_better = (1 - better) * year
down_pair = (1 - cell * better) * year
ok = ok and half_up(down_better) == 32 and half_up(down_pair) == 198
ok = ok and text(half_up(10 * down_pair / 60), 1) == "3.3"

# the failure rate of the walk, and the distance that rung 11 meets
ok = ok and text(half_up(100 * Fraction(1000, 244)), 2) == "4.10"
four = 4 * Fraction(8000, 100)                  # four round trips to a user 8,000 km away
ok = ok and Fraction(8000, 100) == 80 and four == 320 and four > 200

# five services in a row, and 2,000 settings by hand
line = Fraction(9_999, 10_000) ** 5
ok = ok and half_up((1 - line) * year) == 15_765
ok = ok and text(half_up(10 * (1 - line) * year / allowed), 1) == "5.0"
ok = ok and round(float(line), 6) == 0.999500
settings = Fraction(999, 1000) ** (10 * 200)
ok = ok and 10 * 200 == 2000 and 2000 * Fraction(1, 1000) == 2
ok = ok and text(half_up(1000 * settings), 1) == "13.5" and text(half_up(1000 * (1 - settings)), 1) == "86.5"
ok = ok and abs(float(settings) - math.exp(2000 * math.log(0.999))) < 1e-12

# hash mod n against a map, by acting it out: residues of a hash mod 110 for 10 and 11 cells
stay = sum(1 for r in range(110) if r % 10 == r % 11)
ok = ok and stay == 10 and Fraction(110 - stay, 110) == Fraction(10, 11)
ok = ok and text(half_up(1000 * Fraction(10, 11)), 1) == "90.9"

# a bug in one cell, by counting: 1,000 users, 100 calls each, a user sits in cell user % 10
failed = sum(10 for u in range(1000) if u % 10 == 0)    # 10 of its 100 calls fail in cell 0
ok = ok and failed == 1000 and Fraction(failed, 1000 * 100) == Fraction(1, 100)
ok = ok and Fraction(1, 10) * Fraction(1, 10) == Fraction(1, 100)
ok = ok and Fraction(1, 100) * Fraction(1, 10) == Fraction(1, 1000)       # 1% of the calls first
ok = ok and 10 * 15 == 150 and Fraction(150, 60) == Fraction(5, 2)

# the error budget: the allowance, the burn rate, and the time to empty
period = 30 * 86_400
rate = 10_000
allow = Fraction(1, 10_000)
budget = rate * period * allow
ok = ok and budget == 2_592_000 and allow * 525_600 == Fraction(5256, 100)
ok = ok and allow * 43_200 == Fraction(432, 100) and 1 - Fraction(9999, 10_000) == allow
rows = []
for bug in (Fraction(1, 10), Fraction(1, 100), Fraction(1, 1000)):
    for cells in (1, 10):
        ratio = bug / cells                     # the share of all calls that fail
        burn = ratio / allow
        empty = Fraction(period) / burn         # the period over the burn rate
        ok = ok and empty == budget / (rate * ratio)    # the same as spending it call by call
        rows.append((burn, empty))
ok = ok and [r[0] for r in rows] == [1000, 100, 100, 10, 10, 1]
ok = ok and [r[1] for r in rows] == [2592, 25_920, 25_920, 259_200, 259_200, 2_592_000]
ok = ok and rows[0][1] / 60 == Fraction(432, 10) and rows[1][1] / 3600 == Fraction(72, 10)
ok = ok and rows[3][1] / 86_400 == 3 and rows[5][1] / 86_400 == 30
ok = ok and Fraction(30, 100) * 24 == Fraction(72, 10) and Fraction(30, 1000) * 1440 == Fraction(432, 10)
shares = []
for minutes in (5, 15, 60):
    pool = rate * Fraction(1, 10) * 60 * minutes
    shares.append((text(half_up(1000 * pool / budget), 1), text(half_up(1000 * pool / 10 / budget), 1)))
ok = ok and shares == [("11.6", "1.2"), ("34.7", "3.5"), ("138.9", "13.9")]
ok = ok and half_up(budget / (rate * Fraction(1, 10)) / 60 * 10) == 432     # gone at minute 43.2
tight = rate * period * Fraction(1, 100_000)    # the try-it: a promise of 99.999%
ok = ok and tight == 259_200 and text(half_up(10 * tight / (rate * Fraction(1, 10)) / 60), 1) == "4.3"
ok = ok and tight / (rate * Fraction(1, 100)) / 60 == Fraction(432, 10)
ok = ok and [text(half_up(1000 * rate * Fraction(1, 10) * 300 / tight / d), 1) for d in (1, 10)] == ["115.7", "11.6"]
ok = ok and USERS * 100 * 500 == 500_000_000_000 and Fraction(USERS * 100 * 500, 10 ** 9) == 500
ok = ok and 30 * 500 == 15_000

# a noisy customer: demand above the capacity is shared by everyone
capacity = 1000
demand = 99 * 8 + 800
lost = Fraction(demand - capacity, demand)
ok = ok and demand == 1592 and demand - capacity == 592
ok = ok and text(half_up(1000 * lost), 1) == "37.2" and lost == Fraction(74, 199)
ok = ok and text(half_up(1000 * Fraction(capacity, demand)), 1) == "62.8"
capped = 99 * 8 + 20
ok = ok and capped == 812 and capped < capacity and Fraction(800 - 20, 800) == Fraction(975, 1000)
over = 99 * 8 + 220                             # the try-it: a cap of 220
ok = ok and capacity - 99 * 8 == 208 and over == 1012
ok = ok and text(half_up(1000 * Fraction(over - capacity, over)), 1) == "1.2"
ok = ok and Fraction(800 - 220, 800) == Fraction(725, 1000)

# a poison request: groups of workers as sets, and the worst case over every poison customer
def worst(k, workers=8, customers=100):
    groups = sorted(itertools.combinations(range(workers), k), key=lambda g: sum(1 << w for w in g))
    mine = [set(groups[i % len(groups)]) for i in range(customers)]
    most_down = most_fewer = 0
    for p in range(customers):
        dead = mine[p]
        down = sum(1 for i in range(customers) if i != p and mine[i] <= dead)
        fewer = sum(1 for i in range(customers) if i != p and mine[i] & dead and not mine[i] <= dead)
        most_down, most_fewer = max(most_down, down), max(most_fewer, fewer)
    return (k, len(groups), most_down, most_fewer)


poison = [worst(k) for k in (1, 2, 3, 4, 8)]
ok = ok and poison == [(1, 8, 12, 0), (2, 28, 3, 45), (3, 56, 1, 84), (4, 70, 1, 98), (8, 1, 99, 0)]
ok = ok and [p[1] for p in poison] == [comb(8, k) for k in (1, 2, 3, 4, 8)]
ok = ok and [-(-100 // p[1]) - 1 for p in poison] == [p[2] for p in poison]
ok = ok and comb(100, 5) == 75_287_520 and comb(100, 2) == 4950
bound = Fraction(comb(100, 2), comb(100, 5))
ok = ok and f"{100 * float(bound):.4f}" == "0.0066"
none = Fraction(1)
for i in range(100):
    none *= 1 - Fraction(i, comb(100, 5))       # a random draw of 100 groups: all different
ok = ok and bound * Fraction(9_999, 10_000) < 1 - none < bound

print("OK" if ok else "WRONG")
```

::: answer
**(a) 270 machines, 26 more than the 244 of one fleet, (b) 1% of all calls fail and the month's budget lasts 7.2 hours, (c) 37.2%.** (a) A cell of 1,000,000 users needs 4 shards of 3 copies and 15 program servers, 4 × 3 + 15 = 27 machines, and ten cells need 270, against 33 × 3 + 145 = 244 for one fleet. The extra 26, 10.7%, is rounding: each cell rounds up its own parts, 3.26 shards to 4 and 14.47 servers to 15. A guess near 244 forgets that a machine is whole and that each cell rounds on its own. (b) One cell of ten that fails 10% of its calls fails 0.1 ÷ 10 = 1% of all calls. The promise allows 0.01% of them, so the burn rate is 0.01 ÷ 0.0001 = 100 and the budget of 30 days lasts 30 ÷ 100 = 0.3 days = 7.2 hours; the program replays it second by second. Without cells the same bug fails 10% of all calls, a burn rate of 1,000, and the budget lasts 43.2 minutes. (c) The pool is asked for 99 × 8 + 800 = 1,592 calls a second and serves 1,000, so 592 are lost, 592 ÷ 1,592 = 37.2%, and everyone shares the loss. With a cap of 20 for each customer the demand is 812, and the quiet customers lose nothing.

In symbols: 4 × 3 + 15 = 27, 10 × 27 = 270, 270 − 244 = 26. 0.1 ÷ 10 = 0.01, 0.01 ÷ 0.0001 = 100, 30 ÷ 100 = 0.3 days = 7.2 hours. 592 ÷ 1,592 = 0.372.
:::
