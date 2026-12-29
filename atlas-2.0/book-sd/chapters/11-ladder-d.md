<!-- V2 · 2026-12-29 03:51 CST -->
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

@@block 11 region "A second Region" AR-10 "Put a second Region near the users who are far from the first, send each user to the nearest Region that is up, and copy the data knowing that the copy is late; choose how ready the second Region is, from a backup to a full second set of machines, and keep one count for each Region where two Regions both write. Far users then pay 10 ms and not 80 ms for a round trip, a lost Region costs a move of at most 90 seconds, and the walk needs 540 machines." needs=ax:distance,ax:little,ax:parallel,ax:clocks,ax:order,ax:partition,ax:idempotent

::: guess title="Far away, and a whole place lost"
Rung 10 built ten cells, and all ten stand in one Region. The walk has ten million daily users and 270 machines, and a page needs four round trips one after another, with a target of 200 ms. Light in glass goes 200 km in a millisecond.

(a) A user is 8,000 km from the Region. What is the least time for one round trip, and for a page of four? <span class="blank">&nbsp;</span><br>
(b) A second Region stands 1,000 km from those users. How long do the four trips take then? <span class="blank">&nbsp;</span><br>
(c) Two Regions each carry 60% of what they can, and one of them fails. What load does the other face, and how many machines do two Regions need in all if either one must be able to carry every user? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 10 limited what one fault can reach, and every cell stands in one place. The ten cells share one **Region**, a place with its own power, network, zones and control plane, far enough from other Regions that one event does not reach two. That leaves two things that no wall between cells can hold. The first is **distance**. A user 8,000 km away pays at least 2 × 8,000 ÷ 200 = 80 ms for one round trip, and a page that needs four round trips in a row takes at least 320 ms, more than the target of 200 ms, whatever is bought: Law 2 says that no software shortens the road, and more machines do not either. The second is the loss of the **whole Region**. A storm, a power cut or a bad change to the control plane takes every cell with it, and a copy in the same Region goes with it too. The force at this rung is **distance and the whole place**, and the answer to both is a second Region. It comes with a question that Law 14 asks of any two places that cannot hear each other: what does each of them do while it cannot?

The design keeps its cells and builds them again in a second place. The picture marks the four main parts with the numbers 1 to 4.

@@fig arch region | Rung 11. Half of the users are near each Region, 1,000 km away, 10 ms there and back. The routing layer sends each user to the nearest Region that is up and drops a Region that fails its checks (1). The data is copied each way between Regions 8,000 km apart, 80 ms there and back, and the copy arrives seconds late (2). The second Region comes in four steps, from a backup to a full second set of machines (3). Where two Regions write, each keeps its own count and a merge takes the larger (4).

*Routing* (1). A **routing layer** sends each user to the Region with the least round trip, as long as a **health check** says that the Region is up. A health check asks a test page of each Region every 10 seconds, and a Region is dropped after 3 failed checks in a row. The answer is kept by the users' machines for up to 60 seconds. A Region that has failed is silent, and silence is ambiguous (Law 10): one failed check may be a late reply, and only repeated checks tell. So the time from the fault to the move is the time to drop the Region plus the life that is left in the kept answer. It is at least 3 × 10 s − 10 s = 20 s and at most 30 s + 60 s = 90 s, and on average 25 s + 30 s = 55 s. Where the users reach one fixed address that the routing layer itself forwards, nothing is kept and only the first part remains, 20 to 30 seconds. The check must test what the users need, a page that reads the database and the queue, and not whether a machine is on.

*A copy that is late* (2). The data must be in both Regions. A write is made in one Region and copied to the other, and the copy takes time: the Regions are 8,000 km apart, 80 ms there and back, and an **asynchronous** copy answers 'done' first and sends the change after, seconds behind. If the Region is lost, the writes that were not yet copied are lost with it: **writes at risk = write rate × lag**. This is Law 3: what is inside a system, here the writes that are not yet copied, is the rate times the time each stays. At the peak the walk makes 10,000,000 × 4 × 3 ÷ 86,400 = 1,389 writes a second, so a lag of one second puts up to 1,389 writes at risk, ten seconds put 13,889 and a minute 83,334. A **synchronous** copy makes the write wait until the other Region holds it. Nothing is lost, and every write pays one more round trip between the Regions, 80 ms. And when the Regions cannot hear each other, a write that waits for the copy cannot be answered at all, which is the choice of Law 14.

*How ready is the second Region?* (3). There are four steps, each dearer and quicker than the one before. **Backup and restore**: copies of the data are written to the other Region now and then, here up to 4 hours old, and no machines stand there. After a loss the machines are built and the data is read back. The rows of a year, 10,000,000 users × 1,300 bytes × 365 = 4.745 TB, read at an invented 200 MB a second take 23,725 seconds, 6.6 hours. **Pilot light**: the data is copied all the time and only its core runs in the second Region, with the programs switched off; after a loss the rest is started, an invented 1,800 seconds. **Warm standby**: a small but complete system runs all the time and is grown when it is needed, an invented 360 seconds. **Both live**: both Regions serve users all the time, nothing needs to start, and the move is the 90 seconds of the routing layer. The cost of each step is a multiple of one Region, an invented 1.05, 1.2, 1.5 and 2.0 times 270 machines, which is 284, 324, 405 and 540. A standby of any kind fixes the loss of a Region and leaves the far users far away, 320 ms for a page. Only both live gives them a nearer Region, 40 ms.

*Two writers* (4). With both Regions live, most items are written from one place, but some are written from both: a count of likes, a shared note, an account used in two places. While the Regions cannot hear each other both go on taking writes, and when they hear again two histories meet. **Last writer wins** keeps the write with the larger time stamp, and the other is lost. It rests on clocks that disagree (Law 11): if each clock may be off by up to 100 ms, two writes made 50 ms apart in real time get the wrong order in 28.0% of the cases, and the earlier one wins. Even a right order loses a write: two Regions that each add one like to a count of 10 should reach 12, and last writer wins gives 11. A **merge** loses nothing when the data is made for it. A counter keeps one count for each Region, a Region adds only to its own count, and a merge takes the larger of each count: the total is the sum, and the same answer comes whatever the order and however often a change is delivered (Laws 12 and 15). Where no merge exists, as with two edits of one text, the system **keeps both** and lets a rule or a person choose.

*Room to take over.* If a Region is lost, its users go to the other, and the other must have room for them. Two Regions that each carry 60% of what they can would face 120% after a loss, so each may carry at most half: for n Regions at most (n − 1) ÷ n. Two Regions that both serve users therefore need 2 × 270 = 540 machines. More Regions need less spare, and each is one more place to copy to and to keep alike: six Regions need only 324.

**What it buys.** *Users near a Region.* A page of four trips takes 40 ms for the far half of the users and not 320 ms, and the share of users over the target falls from 50% to 0% (the first program). *A Region that can be lost.* The users of a failed Region move in at most 90 seconds, 55 on average, and are served by the other. With both live only the half that was in the lost Region waits, and the loss spends 1.4% of what a year of 99.99% allows; a restore from a backup spends 752.3% of it. *A choice of price.* The four steps go from 284 to 540 machines, and the programs say which step meets a goal: back within 600 seconds with at most 5 seconds of writes lost is a warm standby, 405 machines, and every page within 200 ms is both live, 540. *No lost write where it counts.* A counter with one count for each Region keeps every add, where last writer wins loses some.

**What it costs.** *Machines.* Both live needs 540 against 270, twice as many, and a standby needs 284 to 405. *Data between Regions.* Every byte copied from one Region to the other is metered and has a price of its own, and rung 12 counts it. *Two sets of everything.* Each Region has its own settings, limits and keys, and the two must be kept alike. *A copy that is late.* Writes in the gap, rate × lag, are lost if the Region is lost, and a copy that waits costs 80 ms for each write. *Data that must be made for merging.* A counter can be merged, and a bank balance cannot. *A routing layer in a row.* Every user goes through it, so it must be simpler and more reliable than the Regions behind it (Law 5).

In symbols: a round trip over d km takes at least 2d ÷ 200 ms. For d = 8,000 it is 80 ms and four trips are 4 × 80 = 320 ms; for d = 1,000 they are 10 and 40 ms. Writes at risk = rate × lag = 1,389 × 1 s = 1,389. The time to move = the time to drop + the life of the kept answer = 3 × 10 + 60 = 90 s at most, and the mean is 25 + 30 = 55 s. Each of n Regions may carry at most (n − 1) ÷ n of its capacity, so two carry at most 1 ÷ 2 = 50% each and need 2 × 270 = 540 machines. A merge takes the larger of each count: with 6 and 4 before the split and one add in each Region, max(7, 6) + max(4, 5) = 7 + 5 = 12.

The first program is about place. It starts from the floor of Law 2: a round trip over d km takes at least 2d ÷ 200 ms (`roundTrip`) and a page takes four of them (`page`). The first table lists distances and shows which of them meet the target of 200 ms; the farthest user that can is 200 × 200 ÷ (2 × 4) = 5,000 km. Then it takes two halves of the ten million users, one 1,000 km from Region 1 and 8,000 km from Region 2 and the other the other way round. `nearest` gives the distance to the nearest Region that is up, and `row` prints what each half pays in three situations: only Region 1, both Regions, and Region 1 lost. Four lines then test the room to take over, two Regions that each carry 40, 50, 60 and 70% of what they can. The last table is for n Regions. Each needs ⌈10 ÷ (n − 1)⌉ cells of 27 machines, so that the other n − 1 can carry all ten cells' worth of users, and the program prints the machines in all, the machines more than one Region, the load of a cell when all are up and its load after one Region is lost.

```java ex=region1
static final long KM_PER_MS = 200;              // light in glass: 200 km a millisecond
static final long TARGET_MS = 200;              // a page may take 200 ms
static final long TRIPS = 4;                    // round trips of a page, one by one
static final long USERS = 10_000_000;           // daily users (the walk)
static final long CELL_USERS = 1_000_000;       // users in one cell (rung 10)
static final long CELL_MACHINES = 27;           // machines in one cell (rung 10)
static final long NEAR_KM = 1_000;              // a user and the Region next to it
static final long FAR_KM = 8_000;               // a user and the other Region

static long roundTrip(long km) {                // least ms there and back (Law 2)
    return 2 * km / KM_PER_MS;
}

static long page(long km) {                     // least ms of a page of four trips
    return TRIPS * roundTrip(km);
}

static long ceilDiv(long a, long b) {           // a divided by b, rounded up
    return (a + b - 1) / b;
}

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String tenths(long t) {                  // tenths as text: 107 becomes 10.7
    return t / 10 + "." + t % 10;
}

static long nearest(long to1, long to2, boolean up1, boolean up2) {
    if (up1 && up2) {                           // km to the nearest Region that is up
        return Math.min(to1, to2);
    }
    return up1 ? to1 : to2;
}

static void row(String name, boolean up1, boolean up2) {    // what each half pays
    long[][] groups = {{NEAR_KM, FAR_KM}, {FAR_KM, NEAR_KM}};   // km to Region 1 and 2
    long late = 0;
    String text = "";
    for (long[] g : groups) {                   // users near Region 1, then near 2
        long km = nearest(g[0], g[1], up1, up2);
        text += String.format("%8d%8d", roundTrip(km), page(km));
        if (page(km) > TARGET_MS) {
            late += USERS / 2;                  // this half misses the target
        }
    }
    System.out.printf("%-14s%s%13d%%%n", name, text, 100 * late / USERS);
}

public static void main(String[] args) {
    System.out.println("  distance (km)  round trip (ms)  page of four trips (ms)"
                       + "  within 200 ms");
    for (long km : new long[] {100, 1000, 2000, 5000, 8000, 12000, 16000}) {
        String fits = page(km) <= TARGET_MS ? "yes" : "no";
        System.out.printf("%15d%17d%25d%15s%n", km, roundTrip(km), page(km), fits);
    }
    System.out.println("the farthest user that can meet it: "
                       + TARGET_MS * KM_PER_MS / (2 * TRIPS) + " km");
    System.out.println();

    System.out.println("trip is one round trip, page is four of them, "
                       + "both in milliseconds");
    System.out.println("               near Region 1   near Region 2      users over");
    System.out.println("situation         trip    page    trip    page    the target");
    row("one Region", true, false);
    row("two Regions", true, true);
    row("Region 1 lost", false, true);
    System.out.println();

    for (long load : new long[] {40, 50, 60, 70}) {     // each at this load
        String verdict = 2 * load <= 100 ? "fits" : "too much";
        System.out.println("two Regions, each at " + load + "%: the other faces "
                           + 2 * load + "%, " + verdict);
    }
    System.out.println();

    long one = USERS / CELL_USERS * CELL_MACHINES;      // the machines of one Region
    System.out.println("Regions  cells each  machines  more than one  load when up"
                       + "  after a loss");
    for (long n = 2; n <= 6; n++) {
        long cells = ceilDiv(USERS / CELL_USERS, n - 1);    // a survivor takes 1/(n-1)
        long machines = n * cells * CELL_MACHINES;
        long up = roundDiv(1000 * USERS, n * cells * CELL_USERS);
        long lost = roundDiv(1000 * USERS, (n - 1) * cells * CELL_USERS);
        System.out.printf("%7d%12d%10d%15d%13s%%%13s%%%n", n, cells, machines,
                          machines - one, tenths(up), tenths(lost));
    }
}
```

```python ex=region1
KM_PER_MS = 200                                 # light in glass: 200 km a millisecond
TARGET_MS = 200                                 # a page may take 200 ms
TRIPS = 4                                       # round trips of a page, one by one
USERS = 10_000_000                              # daily users (the walk)
CELL_USERS = 1_000_000                          # users in one cell (rung 10)
CELL_MACHINES = 27                              # machines in one cell (rung 10)
NEAR_KM = 1_000                                 # a user and the Region next to it
FAR_KM = 8_000                                  # a user and the other Region


def round_trip(km):                             # least ms there and back (Law 2)
    return 2 * km // KM_PER_MS


def page(km):                                   # least ms of a page of four trips
    return TRIPS * round_trip(km)


def ceil_div(a, b):                             # a divided by b, rounded up
    return (a + b - 1) // b


def round_div(a, b):                            # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def tenths(t):                                  # tenths as text: 107 becomes 10.7
    return f"{t // 10}.{t % 10}"


def nearest(to1, to2, up1, up2):                # km to the nearest Region that is up
    if up1 and up2:
        return min(to1, to2)
    return to1 if up1 else to2


def row(name, up1, up2):                        # what each half pays
    groups = ((NEAR_KM, FAR_KM), (FAR_KM, NEAR_KM))     # km to Region 1 and 2
    late = 0
    text = ""
    for to1, to2 in groups:                     # users near Region 1, then near 2
        km = nearest(to1, to2, up1, up2)
        text += f"{round_trip(km):8d}{page(km):8d}"
        if page(km) > TARGET_MS:
            late += USERS // 2                  # this half misses the target
    print(f"{name:14}{text}{100 * late // USERS:13d}%")


print("  distance (km)  round trip (ms)  page of four trips (ms)  within 200 ms")
for km in (100, 1000, 2000, 5000, 8000, 12000, 16000):
    fits = "yes" if page(km) <= TARGET_MS else "no"
    print(f"{km:15d}{round_trip(km):17d}{page(km):25d}{fits:>15}")
print(f"the farthest user that can meet it: {TARGET_MS * KM_PER_MS // (2 * TRIPS)} km")
print()
print("trip is one round trip, page is four of them, both in milliseconds")
print("               near Region 1   near Region 2      users over")
print("situation         trip    page    trip    page    the target")
row("one Region", True, False)
row("two Regions", True, True)
row("Region 1 lost", False, True)
print()
for load in (40, 50, 60, 70):                   # each at this load
    verdict = "fits" if 2 * load <= 100 else "too much"
    print(f"two Regions, each at {load}%: the other faces {2 * load}%, {verdict}")
print()
one = USERS // CELL_USERS * CELL_MACHINES       # the machines of one Region
print("Regions  cells each  machines  more than one  load when up  after a loss")
for n in range(2, 7):
    cells = ceil_div(USERS // CELL_USERS, n - 1)        # a survivor takes 1/(n-1)
    machines = n * cells * CELL_MACHINES
    up = round_div(1000 * USERS, n * cells * CELL_USERS)
    lost = round_div(1000 * USERS, (n - 1) * cells * CELL_USERS)
    print(f"{n:7d}{cells:12d}{machines:10d}{machines - one:15d}"
          f"{tenths(up):>13}%{tenths(lost):>13}%")
```

The first table is Law 2 as a column. A round trip is 1 ms at 100 km and **80 ms at 8,000 km**, and a page of four of them is 320 ms. **A page meets the target of 200 ms only up to 5,000 km**, and no machine bought changes that. The second table is the walk. With one Region the far half, the users near Region 2, pay 80 ms a trip and 320 ms a page: **50% of the users are over the target**. With two Regions both halves pay 10 and 40, and **0% are over**. When Region 1 is lost its users move to Region 2 and pay 80 and 320, as before the second Region was there, so 50% are over the target again, but the system is up; with one Region and that Region lost, nobody is served.

The next four lines are the room to take over. Each Region at 60% leaves the other facing 120%, which is more than it can carry, and at 50% exactly 100%: **each of two Regions may run at most half**, 100 × (2 − 1) ÷ 2 = 50%. The last table counts it in machines. Two Regions with 10 cells each are 540 machines, **270 more than one Region**. Three Regions with 5 cells each are 405, 135 more, and the load of a cell is 66.7% when all three are up and 100.0% after a loss, a cell at the size that was tested. Six Regions with 2 cells each are 324, only 54 more, and run at 83.3% when all are up. The spare falls as the number of Regions rises, because a lost Region's users are shared among more of them; the price is in the places to copy to, to test and to keep alike.

The second program is about time. It starts with the health check. A fault falls on every millisecond of a 10-second period in turn (`f`), `first` is the first check at or after it, and the Region is dropped after 3 failed checks in a row, so `wait` is `first` plus two more periods, minus `f`. The program keeps the least, the most and the sum of the waits. It does the same for the life that is left in a kept answer, anything from 0 to 59,999 ms, and prints the time to move in seconds, behind kept answers and behind a fixed address; the mean of a sum is the sum of the means, so the two means are added. Then it counts the writes at risk: for a copy that is 0.1, 1, 10 and 60 seconds behind it prints the rate times the lag, rounded up. The last part is the ladder. `restore` is the time to read a year of rows at 200 MB a second, and `move` is the 90 seconds just found. For each step the program prints the cost in machines, the time until users are served again, the gap of the copy, the page of the far users and the share of a year's allowance that one loss spends: the time down, times the share of the users who are down, over the 3,153.6 seconds that 99.99% allows in a year. `cheapest` goes up the ladder and returns the first step that meets the goals, and the program asks it twice.

```java ex=region2
static final long CHECK_MS = 10_000;            // a health check every 10 s
static final long CHECKS = 3;                   // failed checks in a row drop a Region
static final long TTL_MS = 60_000;              // a cached answer lives up to 60 s

static final long USERS = 10_000_000;           // daily users (the walk)
static final long WRITES_DAY = 4;               // writes of a user in a day (rung 1)
static final long PEAK = 3;                     // the peak is 3 times the average
static final long DAY_S = 86_400;               // seconds in a day
static final long ROWS_DAY = 1_300;             // bytes of rows a user adds a day
static final long READ_MB_S = 200;              // a restore reads 200 MB a second
static final long ONE_REGION = 270;             // machines of one Region (rung 10)
static final long LAG_S = 1;                    // the copy is 1 s behind (invented)
static final long ALLOWED = 31_536;             // tenths of a second a year at 99.99%

static final long KM_PER_MS = 200;              // light in glass: 200 km a millisecond
static final long TARGET_MS = 200;              // a page may take 200 ms
static final long TRIPS = 4;                    // round trips of a page, one by one
static final long NEAR_KM = 1_000;              // a user and the Region next to it
static final long FAR_KM = 8_000;               // a user and the other Region

static final long GOAL_BACK = 600;              // goal: served again within 600 s
static final long GOAL_GAP = 5;                 // goal: at most 5 s of writes lost
static final long ANY = 1_000_000_000;          // no goal: any number meets it

static final String[] NAME = {"backup and restore", "pilot light", "warm standby",
                              "both live"};
static final long[] COST = {105, 120, 150, 200};  // hundredths of one Region (invented)
static final long[] GAP = {4 * 3600, LAG_S, LAG_S, LAG_S};  // seconds the copy lags
static final long[] DOWN = {100, 100, 100, 50};  // percent of the users down in a loss

static long ceilDiv(long a, long b) {           // a divided by b, rounded up
    return (a + b - 1) / b;
}

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String tenths(long t) {                  // tenths as text: 107 becomes 10.7
    return t / 10 + "." + t % 10;
}

static String seconds(long ms) {                // ms as text in seconds: 89998 is 90.0
    return tenths(roundDiv(ms, 100));
}

static long page(long km) {                     // least ms of a page of four trips
    return TRIPS * 2 * km / KM_PER_MS;
}

static void show(String name, long least, long mean, long most) {   // one table line
    System.out.printf("%-27s%8s%8s%8s%n", name, seconds(least), seconds(mean),
                      seconds(most));
}

static int cheapest(long[] back, long[] km, long pageGoal) {
    for (int i = 0; i < 4; i++) {               // the first rung that meets the goals
        if (back[i] <= GOAL_BACK && GAP[i] <= GOAL_GAP && page(km[i]) <= pageGoal) {
            return i;
        }
    }
    return -1;
}

public static void main(String[] args) {
    long least = ANY, most = 0, total = 0;      // least, most and sum of the waits
    for (long f = 0; f < CHECK_MS; f++) {       // the failure falls on every ms
        long first = ceilDiv(f, CHECK_MS) * CHECK_MS;  // the first check that sees it
        long wait = first + (CHECKS - 1) * CHECK_MS - f;   // ms until it is dropped
        least = Math.min(least, wait);
        most = Math.max(most, wait);
        total += wait;
    }
    long oldLeast = ANY, oldMost = 0, oldTotal = 0;  // the same for cached answers
    for (long life = 0; life < TTL_MS; life++) {     // ms left in a cached answer
        oldLeast = Math.min(oldLeast, life);
        oldMost = Math.max(oldMost, life);
        oldTotal += life;
    }

    long door = roundDiv(total, CHECK_MS);      // the mean wait behind a front door
    long cached = door + roundDiv(oldTotal, TTL_MS);    // mean of a sum: add the means
    System.out.println("a Region fails: seconds until its users move");
    System.out.println("                              least    mean    most");
    show("behind cached names", least + oldLeast, cached, most + oldMost);
    show("behind a fixed front door", least, door, most);
    System.out.println();

    long perDay = USERS * WRITES_DAY * PEAK;    // writes a day, at the peak pace
    System.out.println("writes a second at the peak: " + ceilDiv(perDay, DAY_S));
    for (long lagMs : new long[] {100, 1000, 10_000, 60_000}) {  // copy this far behind
        long lost = ceilDiv(perDay * lagMs, DAY_S * 1000);  // rate x lag
        System.out.printf("copy %4s s behind: up to %d writes lost%n", seconds(lagMs),
                          lost);
    }
    System.out.println("a write that waits for the copy: " + 2 * FAR_KM / KM_PER_MS
                       + " ms more, none lost");
    System.out.println();

    long restore = USERS * ROWS_DAY * 365 / (READ_MB_S * 1_000_000);  // a year of rows
    long move = roundDiv(most + oldMost, 1000);     // both live: the move is all
    long[] back = {restore, 1_800, 360, move};  // seconds until users are served again
    long[] km = {FAR_KM, FAR_KM, FAR_KM, NEAR_KM};  // km to the far users' Region
    System.out.println("cost in machines, times in seconds, page in milliseconds");
    System.out.println("rung                cost  back after  copy gap  far page"
                       + "  of the allowance");
    for (int i = 0; i < 4; i++) {
        long machines = ceilDiv(ONE_REGION * COST[i], 100);
        long full = back[i] * DOWN[i] / 10;     // as tenths of a second of full outage
        System.out.printf("%-19s%5d%12d%10d%10d%17s%%%n", NAME[i], machines, back[i],
                          GAP[i], page(km[i]), tenths(roundDiv(1000 * full, ALLOWED)));
    }
    System.out.println();

    int pick = cheapest(back, km, ANY);
    System.out.println("back in " + GOAL_BACK + " s, at most " + GOAL_GAP
                       + " s of writes lost: " + NAME[pick] + ", "
                       + ceilDiv(ONE_REGION * COST[pick], 100) + " machines");
    pick = cheapest(back, km, TARGET_MS);
    System.out.println("and every page within " + TARGET_MS + " ms: " + NAME[pick]
                       + ", " + ceilDiv(ONE_REGION * COST[pick], 100) + " machines");
}
```

```python ex=region2
CHECK_MS = 10_000                               # a health check every 10 s
CHECKS = 3                                      # failed checks in a row drop a Region
TTL_MS = 60_000                                 # a cached answer lives up to 60 s

USERS = 10_000_000                              # daily users (the walk)
WRITES_DAY = 4                                  # writes of a user in a day (rung 1)
PEAK = 3                                        # the peak is 3 times the average
DAY_S = 86_400                                  # seconds in a day
ROWS_DAY = 1_300                                # bytes of rows a user adds a day
READ_MB_S = 200                                 # a restore reads 200 MB a second
ONE_REGION = 270                                # machines of one Region (rung 10)
LAG_S = 1                                       # the copy is 1 s behind (invented)
ALLOWED = 31_536                                # tenths of a second a year at 99.99%

KM_PER_MS = 200                                 # light in glass: 200 km a millisecond
TARGET_MS = 200                                 # a page may take 200 ms
TRIPS = 4                                       # round trips of a page, one by one
NEAR_KM = 1_000                                 # a user and the Region next to it
FAR_KM = 8_000                                  # a user and the other Region

GOAL_BACK = 600                                 # goal: served again within 600 s
GOAL_GAP = 5                                    # goal: at most 5 s of writes lost
ANY = 1_000_000_000                             # no goal: any number meets it

NAME = ["backup and restore", "pilot light", "warm standby", "both live"]
COST = [105, 120, 150, 200]                     # hundredths of one Region (invented)
GAP = [4 * 3600, LAG_S, LAG_S, LAG_S]           # seconds the copy lags
DOWN = [100, 100, 100, 50]                      # percent of the users down in a loss


def ceil_div(a, b):                             # a divided by b, rounded up
    return (a + b - 1) // b


def round_div(a, b):                            # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def tenths(t):                                  # tenths as text: 107 becomes 10.7
    return f"{t // 10}.{t % 10}"


def seconds(ms):                                # ms as text in seconds: 89998 is 90.0
    return tenths(round_div(ms, 100))


def page(km):                                   # least ms of a page of four trips
    return TRIPS * 2 * km // KM_PER_MS


def show(name, least, mean, most):              # one table line
    print(f"{name:27}{seconds(least):>8}{seconds(mean):>8}{seconds(most):>8}")


def cheapest(back, km, page_goal):              # the first rung that meets the goals
    for i in range(4):
        if back[i] <= GOAL_BACK and GAP[i] <= GOAL_GAP and page(km[i]) <= page_goal:
            return i
    return -1


least, most, total = ANY, 0, 0                  # least, most and sum of the waits
for f in range(CHECK_MS):                       # the failure falls on every ms
    first = ceil_div(f, CHECK_MS) * CHECK_MS    # the first check that sees it
    wait = first + (CHECKS - 1) * CHECK_MS - f  # ms until it is dropped
    least = min(least, wait)
    most = max(most, wait)
    total += wait
old_least, old_most, old_total = ANY, 0, 0      # the same for cached answers
for life in range(TTL_MS):                      # ms left in a cached answer
    old_least = min(old_least, life)
    old_most = max(old_most, life)
    old_total += life

door = round_div(total, CHECK_MS)               # the mean wait behind a front door
cached = door + round_div(old_total, TTL_MS)    # mean of a sum: add the means
print("a Region fails: seconds until its users move")
print("                              least    mean    most")
show("behind cached names", least + old_least, cached, most + old_most)
show("behind a fixed front door", least, door, most)
print()
per_day = USERS * WRITES_DAY * PEAK             # writes a day, at the peak pace
print(f"writes a second at the peak: {ceil_div(per_day, DAY_S)}")
for lag_ms in (100, 1000, 10_000, 60_000):      # copy this far behind
    lost = ceil_div(per_day * lag_ms, DAY_S * 1000)     # rate x lag
    print(f"copy {seconds(lag_ms):>4} s behind: up to {lost} writes lost")
print(f"a write that waits for the copy: {2 * FAR_KM // KM_PER_MS} ms more, none lost")
print()
restore = USERS * ROWS_DAY * 365 // (READ_MB_S * 1_000_000)     # a year of rows
move = round_div(most + old_most, 1000)         # both live: the move is all
back = [restore, 1_800, 360, move]              # seconds until users are served again
km = [FAR_KM, FAR_KM, FAR_KM, NEAR_KM]         # km to the far users' Region
print("cost in machines, times in seconds, page in milliseconds")
print("rung                cost  back after  copy gap  far page  of the allowance")
for i in range(4):
    machines = ceil_div(ONE_REGION * COST[i], 100)
    full = back[i] * DOWN[i] // 10              # as tenths of a second of full outage
    print(f"{NAME[i]:19}{machines:5d}{back[i]:12d}{GAP[i]:10d}{page(km[i]):10d}"
          f"{tenths(round_div(1000 * full, ALLOWED)):>17}%")
print()
pick = cheapest(back, km, ANY)
print(f"back in {GOAL_BACK} s, at most {GOAL_GAP} s of writes lost: {NAME[pick]}, "
      f"{ceil_div(ONE_REGION * COST[pick], 100)} machines")
pick = cheapest(back, km, TARGET_MS)
print(f"and every page within {TARGET_MS} ms: {NAME[pick]}, "
      f"{ceil_div(ONE_REGION * COST[pick], 100)} machines")
```

The first table is Law 10 as a clock. A Region that has failed is only silent, so the system waits for 3 checks, 20 to 30 seconds, before it is sure enough to move anyone. Behind kept answers the users move after **at least 20 seconds, 55 on average and at most 90**: the time to be sure, plus up to 60 seconds for the kept answer to run out. Behind a fixed address nothing is kept, and the move takes 20 to 30 seconds, 25 on average. Each of these times is a choice with a price. A shorter period asks more questions, a shorter life of the kept answer sends more questions to the routing layer, and a rule that drops a Region at one failed check would move users whenever a reply is late.

The next lines are the copy. The peak is **1,389 writes a second**, so a copy 0.1 second behind puts up to 139 writes at risk, one second puts 1,389, ten seconds 13,889 and a minute **83,334**: the writes at risk grow with the lag, as Law 3 says of anything that waits. A write that waits for the copy loses none, and pays 80 ms more.

The ladder is the price list. Backup and restore is the cheapest, 284 machines, and the slowest. The restore alone takes 23,725 seconds, 6.6 hours, and the last copy may be 14,400 seconds, 4 hours, old. One such loss spends **752.3% of what a year of 99.99% allows**, more than seven years' worth. A pilot light, 1,800 seconds (invented), spends 57.1%, so a second loss of that kind in the same year would break the promise. A warm standby, 360 seconds (invented), spends 11.4%. Both live moves in 90 seconds, and only for the half of the users who were in the lost Region, and spends 1.4%. The column of the far page shows what the first three steps do not do: they fix a lost Region, and the far users still wait 320 ms for a page. Only both live gives them 40. The last two lines choose a step from goals. For back within 600 seconds and at most 5 seconds of writes lost the first step that meets them is the **warm standby, 405 machines**, and when every page must also be within 200 ms only **both live, 540 machines** is left. The goals pick the step; a price list does not.

The third program is about two writers. Part A counts how often last writer wins picks the wrong winner. Two writes are made 50 ms apart in real time. The clock that stamped the earlier write is off by `e1` and the clock of the later write by `e2`, each a whole number of milliseconds from −off to +off, and the program tries every pair. The earlier write gets the larger stamp when e1 > 50 + e2, and then it wins, which is wrong. The table gives the count and the share for clocks that are off by up to 25, 50, 100 and 200 ms. Part B counts likes. Before the split Region 1 had counted 6 and Region 2 had counted 4, in all 10. While they cannot hear each other Region 1 adds `a` and Region 2 adds `b`, and the program prints the true count, what last writer wins keeps, and what a merge gives. The merge holds a count for each Region, `one` for Region 1 and `two` for Region 2, each grown in its own Region, and takes the larger of each count. Part C asks whether the merge is safe when the changes arrive in any order and some twice. Region 2 has made 4 changes, and change k carries the count k + 1. The program tries every order of 4, 5 and 6 deliveries in which every change arrives at least once, and counts the orders in which each of two ways to keep count ends right. One adds 1 for each delivery. The other keeps the largest count that has arrived.

::: newjava
Java has no ready list of every order, so the program builds each one from a number. A delivery is one of the 4 changes, a digit from 0 to 3, so an order of `length` deliveries is a number of `length` digits in base 4, and `code` counts through all of them. `rest % SENT` is the last digit of `rest` in base 4, `(int)` in front turns it into an `int`, and `rest /= SENT` drops that digit; `x /= y` means `x = x / y`. `seen |= 1 << k` sets bit k of `seen` to 1: `1 << k` is the number with only bit k set (Law 13), `|` keeps the bits that are 1 in either number, and `x |= y` means `x = x | y`. When all four bits are set, `seen` is `(1 << SENT) - 1`, which is 15. Python writes `itertools.product(range(SENT), repeat=length)`, which gives every order as a row of digits, and `set(order)` is the digits that appear, so `len(set(order)) < SENT` says that some change is missing. Python can add a true or false as 1 or 0, so `add_right += added == OWN + SENT` counts the orders that end right; Java writes `... ? 1 : 0`. `import itertools` comes first in Python.
:::

```java ex=region3
static final long GAP_MS = 50;                  // two writes, 50 ms apart in real time
static final long[] BEFORE = {6, 4};            // likes counted by Region 1 and 2
static final long OWN = 2;                      // changes made in this Region
static final int SENT = 4;                      // changes made in the other Region

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String tenths(long t) {                  // tenths as text: 280 becomes 28.0
    return t / 10 + "." + t % 10;
}

public static void main(String[] args) {
    System.out.println("two writes " + GAP_MS
                       + " ms apart; each clock is wrong by up to some ms");
    System.out.println(" clock error up to      earlier write wins of all pairs");

    for (int off : new int[] {25, 50, 100, 200}) {
        long wins = 0, pairs = 0;
        for (int e1 = -off; e1 <= off; e1++) {      // clock error of the earlier write
            for (int e2 = -off; e2 <= off; e2++) {  // and of the later write
                pairs++;
                if (e1 > GAP_MS + e2) {         // the earlier stamp is the larger
                    wins++;
                }
            }
        }
        String share = tenths(roundDiv(1000 * wins, pairs));
        System.out.printf("%15d ms%14d of %6d%12s%%%n", off, wins, pairs, share);
    }
    System.out.println();

    System.out.println("likes added in each Region while they cannot hear each other");
    System.out.println("added      true count  last writer wins  merged by the larger");
    long[][] adds = {{1, 1}, {3, 4}, {10, 10}};
    for (long[] ab : adds) {
        long a = ab[0], b = ab[1];
        long start = BEFORE[0] + BEFORE[1];     // the count before they parted: 10
        long last = start + b;                  // Region 2 wrote later, and wins
        long[] one = {BEFORE[0] + a, BEFORE[1]};    // Region 1: its own count grew
        long[] two = {BEFORE[0], BEFORE[1] + b};    // Region 2: its own count grew

        long merged = 0;
        for (int i = 0; i < 2; i++) {
            merged += Math.max(one[i], two[i]); // the larger of each count
        }
        System.out.printf("%2d and %2d%12d%18d%22d%n", a, b, start + a + b, last,
                          merged);
    }
    System.out.println();

    long orders = 0, addRight = 0, mergeRight = 0;
    for (int length = SENT; length < SENT + 3; length++) {  // 4 to 6 deliveries in all
        long all = 1;
        for (int i = 0; i < length; i++) {
            all *= SENT;
        }
        for (long code = 0; code < all; code++) {   // every order
            long rest = code;
            int seen = 0;
            long added = OWN;                   // one added for each delivery
            long larger = 0;                    // the largest count that arrived

            for (int i = 0; i < length; i++) {  // change k carries the count k + 1
                int k = (int) (rest % SENT);
                rest /= SENT;
                seen |= 1 << k;
                added++;
                larger = Math.max(larger, k + 1);
            }
            if (seen != (1 << SENT) - 1) {      // every change arrives at least once
                continue;
            }

            orders++;
            addRight += added == OWN + SENT ? 1 : 0;
            mergeRight += OWN + larger == OWN + SENT ? 1 : 0;
        }
    }
    System.out.println("the " + SENT + " changes of the other Region arrive in any"
                       + " order, some twice:");
    System.out.println(orders + " orders; adding one for each delivery is right in "
                       + addRight + ",");
    System.out.println("keeping the larger count is right in " + mergeRight);
}
```

```python ex=region3
import itertools

GAP_MS = 50                                     # two writes, 50 ms apart in real time
BEFORE = (6, 4)                                 # likes counted by Region 1 and 2
OWN = 2                                         # changes made in this Region
SENT = 4                                        # changes made in the other Region


def round_div(a, b):                            # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def tenths(t):                                  # tenths as text: 280 becomes 28.0
    return f"{t // 10}.{t % 10}"


print(f"two writes {GAP_MS} ms apart; each clock is wrong by up to some ms")
print(" clock error up to      earlier write wins of all pairs")
for off in (25, 50, 100, 200):
    wins = pairs = 0
    for e1 in range(-off, off + 1):             # clock error of the earlier write
        for e2 in range(-off, off + 1):         # and of the later write
            pairs += 1
            if e1 > GAP_MS + e2:                # the earlier stamp is the larger
                wins += 1
    share = tenths(round_div(1000 * wins, pairs))
    print(f"{off:15d} ms{wins:14d} of {pairs:6d}{share:>12}%")
print()

print("likes added in each Region while they cannot hear each other")
print("added      true count  last writer wins  merged by the larger")
for a, b in ((1, 1), (3, 4), (10, 10)):
    start = BEFORE[0] + BEFORE[1]               # the count before they parted: 10
    last = start + b                            # Region 2 wrote later, and wins
    one = (BEFORE[0] + a, BEFORE[1])            # Region 1: its own count grew
    two = (BEFORE[0], BEFORE[1] + b)            # Region 2: its own count grew
    merged = 0
    for i in range(2):
        merged += max(one[i], two[i])           # the larger of each count
    print(f"{a:2d} and {b:2d}{start + a + b:12d}{last:18d}{merged:22d}")
print()

orders = add_right = merge_right = 0
for length in range(SENT, SENT + 3):            # 4 to 6 deliveries in all
    for order in itertools.product(range(SENT), repeat=length):  # every order
        added = OWN                             # one added for each delivery
        larger = 0                              # the largest count that arrived
        for k in order:                         # change k carries the count k + 1
            added += 1
            larger = max(larger, k + 1)
        if len(set(order)) < SENT:              # every change arrives at least once
            continue
        orders += 1
        add_right += added == OWN + SENT
        merge_right += OWN + larger == OWN + SENT
print(f"the {SENT} changes of the other Region arrive in any order, some twice:")
print(f"{orders} orders; adding one for each delivery is right in {add_right},")
print(f"keeping the larger count is right in {merge_right}")
```

The first table is Law 11 as a count. With clocks off by up to 25 ms two writes 50 ms apart are never put in the wrong order, because the two stamps can move toward each other by 50 ms at most. With clocks off by up to 50 ms, 1,275 of 10,201 pairs of errors, **12.5%**, give the earlier write the larger stamp. At 100 ms it is **11,325 of 40,401, 28.0%**, and at 200 ms 38.2%; the share rises toward 50%, a toss of a coin, as the clocks get worse. And the write that loses is lost without a trace.

The next table is the count of likes. With one like added in each Region the true count is 12 and last writer wins keeps **11**, where the merge keeps 12. With 3 and 4 added they are 17, 14 and 17: the 3 likes of the earlier write are gone. With 10 and 10 they are 30, 20 and 30: half of the likes are gone. Last writer wins does not lose a little. It loses the whole of one side's work for the time of the split, and the more the Regions did apart, the more it loses. The merge lost nothing in any row, because each Region adds only to its own count, and the larger of two counts of one Region is the later one.

The last lines are Laws 12 and 15. The 4 changes can arrive in 1,824 orders of 4, 5 or 6 deliveries in which each arrives at least once: 24 + 240 + 1,560, the orders of each length. Adding 1 for each delivery is right in **24**, the orders in which each change comes exactly once, 4 × 3 × 2 × 1; a repeated delivery adds a like that was never made. Keeping the larger count is right in **all 1,824**. It gives the same answer in any order and however often a change is delivered, which is what a message that may arrive twice needs, and it asks for no talk between the Regions to settle an order.

::: logic
**Which laws say so.** Law 2: distance is a floor that no purchase lowers. A round trip over 8,000 km takes at least 2 × 8,000 ÷ 200 = 80 ms and a page of four takes 320 ms, against a target of 200, and only a nearer Region lowers it, to 10 and 40 ms. Law 3: what is inside a system is the rate times the time each item stays, so the writes at risk in a copy that is late are 1,389 for each second of lag at the peak, and 83,334 for a minute. Law 6: two Regions are down together only when both are, but each must be able to carry the users of the other, so each may run at most (n − 1) ÷ n of its capacity, one half for two, and two Regions that serve users need 540 machines. Law 10: a dead Region and a silent one look the same, and only repeated checks tell them apart; the 20 to 30 seconds to be sure, plus up to 60 seconds of kept answers, make the time to move, 90 seconds at most. Law 11: a time stamp from one Region says little about the order of events in another. With clocks off by up to 100 ms, two writes 50 ms apart are put in the wrong order in 28.0% of the cases. Law 12: copies that apply the same changes in the same order end equal, and in a different order they need not; a merge that gives the same answer in any order needs no order. Law 14: while the Regions cannot hear each other, each side answers and risks disagreeing, or refuses, and a design with both Regions live chooses to answer, so it needs a rule for the day they meet. Law 15: a change that may arrive twice must be safe to apply twice. Keeping the larger count is right in all 1,824 orders of delivery, where adding one for each delivery is right in 24. **Put a second Region near the users who are far, send each user to the nearest Region that is up, and decide for each kind of data what happens in the gap: lose a few seconds of writes, wait for the copy, or merge. How ready the second Region is, is a price on a ladder from 284 to 540 machines, and the goals choose the step.**
:::

::: breaks
**When the answer changes.** (1) *The Regions share something underneath.* A global control plane, a name service, a tool that deploys to both, a login service: whatever both Regions use is a road for one fault to reach both, and the whole point of a second place is lost. The Regions must be able to run without each other, and without the one thing they share. (2) *A check that tests the wrong thing.* A check that asks whether a machine is on says 'up' while the Region cannot serve. A check that tests a part that all Regions share drops them all together, and then no Region is left to move to; the routing layer must keep at least one. And a rule that drops a Region at one failed check, or brings it back at one good one, makes users bounce between Regions whenever a reply is late: that is why the rule here is 3 in a row. (3) *A move that needs something new.* A failover that must create machines, change a setting or fetch a key during the outage depends on the control plane of the Region that has just failed, and on limits that were never raised. It must use only what already runs in the other Region, and that Region must have room: two Regions at 60% each face 120% after a loss. (4) *A standby that was never run.* Its settings drift, its limit is too low, its copy of the data has stopped without a signal. Only a run proves that the step is as quick as the table says, and rung 12 puts a game day on the calendar. (5) *The lag is not a constant.* A copy is 1 second behind in a quiet minute and 60 in a busy one, and the loss that matters comes at the worst moment: 1,389 writes at risk for 1 second and 83,334 for 60. Measure the lag and raise an alarm on it. (6) *Waiting for the copy adds up.* A write that waits pays 80 ms, and a page with four such writes in a row pays 4 × 80 = 320 ms more, more than the whole target. A copy that waits is for the few writes that must not be lost. (7) *A conflict rule chosen without asking what a lost write costs.* Last writer wins is fine for the colour of a profile and wrong for a balance. Ask what a lost write costs, merge what is made for merging, and keep both of what is not. (8) *A routing layer that is not small.* Every user goes through it, it is in a row with every Region (Law 5), and one with rules of its own is a new single point of failure. (9) *One Region may be enough.* If every user is within 5,000 km, a page meets the target from one Region, and if the promise can bear hours of repair, backup and restore costs 284 machines against 540, and nothing needs a merge.
:::

::: try
**A nearer far user, a quicker check, writes further apart.** In the first program change `FAR_KM` to `4_000`. A user 4,000 km away pays 40 ms a trip and 160 ms a page, inside the target, so one Region leaves 0% of the users over it and the second Region would be bought for the loss of a Region and not for speed. Put it back. In the second program change `CHECKS` to `1`, so that one failed check drops a Region. Users now move after 0 to 70 seconds, 35 on average, and both live moves in 70 seconds and spends 1.1% of the allowance, a little less than 1.4%. The price is that one late reply drops a healthy Region. Put it back. In the third program change `GAP_MS` to `100`, writes 100 ms apart. With clocks off by up to 100 ms the wrong order falls from 28.0% to 12.5% (5,050 of 40,401), and at 200 ms from 38.2% to 28.1%. The closer two writes are, the more last writer wins is a guess.
:::

::: later
**Where this comes back.** The design now has two places, a nearest Region for each user, and a ladder of readiness, and it costs 540 machines for both live, twice the 270 of one Region, plus a charge for what is copied between Regions and two sets of settings to keep alike. Rung 12 asks what it costs to run. The bill is a price times a quantity over everything that is metered, and it grows with the machines, the storage and the data that leaves a Region. Each Region has limits of its own that a plan must stay under, and the growth of the users reaches them at a date that can be computed. And a game day tests what this rung only counted: that users move in 90 seconds, and that a pilot light is back in 30 minutes, which would spend 57.1% of a year's allowance. Law 14's rule for the day two Regions meet comes back with the designs of the next part, where each kind of data gets its own.
:::

::: keep
**Keep:** the floor of Law 2: a round trip takes at least 2 × km ÷ 200 ms, and four in a row at least four times that, so **only a nearer Region** lowers it, 40 ms for a page and not 320. Send each user to the **nearest Region that is up**. The time to move is the time to drop a Region plus the life of the kept answer: 20 to 90 seconds, 55 on average, with 3 checks 10 seconds apart and a kept answer of 60 seconds. Copy the data knowing that the copy is late: **writes at risk = rate × lag**, 1,389 for each second at the peak, and a write that waits for the copy costs one round trip between the Regions, 80 ms. Choose a step of the **ladder** from the goals: back within 600 seconds with at most 5 seconds of writes lost is a warm standby, 405 machines, and every page within 200 ms is both live, 540. Each of n Regions may run at most **(n − 1) ÷ n** of its capacity, one half for two, so two Regions that serve users need twice the machines of one. Where two Regions write, keep **one count for each Region and merge by the larger**: it is right in every order and with repeats, where last writer wins puts two writes 50 ms apart in the wrong order in 28.0% of the cases when clocks are off by up to 100 ms. **Derive:** the round trip, 2 × km ÷ 200; the time to move, at most checks × period + the kept life; the writes at risk, rate × lag; the machines of a step, 270 × its ratio; the share of the year's allowance, the time down × the share of users down ÷ 3,153.6 seconds; the cells of each Region, ⌈10 ÷ (n − 1)⌉. **Watch:** whatever both Regions share, a check that tests the wrong thing, a standby that was never run, a conflict rule that nobody priced.
:::

```python ex=region-check hidden
import itertools
import math
from fractions import Fraction
from math import comb


def half_up(x):                                 # round to the nearest whole, halves up
    return int(x + Fraction(1, 2))


def text(n, places):                            # 1234 with 2 places becomes 12.34
    return f"{n // 10 ** places}.{n % 10 ** places:0{places}d}"


ok = True

# distance, the target and the walk of two halves: exact fractions, no program helpers
TARGET, TRIPS, NEAR, FAR, FULL, HOUR = 200, 4, 1000, 8000, 100, 3600


def trip(km):                                   # least round trip in ms: there and back
    return Fraction(2 * km, 200)


kms = (100, 1000, 2000, 5000, 8000, 12000, 16000)
ok = ok and [trip(d) for d in kms] == [1, 10, 20, 50, 80, 120, 160]
ok = ok and [TRIPS * trip(d) for d in kms] == [4, 40, 80, 200, 320, 480, 640]
ok = ok and [TRIPS * trip(d) <= TARGET for d in kms] == [True] * 4 + [False] * 3
ok = ok and max(d for d in range(20_001) if TRIPS * trip(d) <= TARGET) == 5000
ok = ok and Fraction(TARGET * 200, 2 * TRIPS) == 5000
ok = ok and trip(FAR) == 80 and TRIPS * trip(FAR) == 320 and trip(NEAR) == 10
ok = ok and TRIPS * trip(NEAR) == 40
walk = []
for up in ((True, False), (True, True), (False, True)):     # which Regions are up
    line, over = [], 0
    for to in ((NEAR, FAR), (FAR, NEAR)):       # a half near Region 1, a half near Region 2
        km = min(d for d, alive in zip(to, up) if alive)
        line += [trip(km), TRIPS * trip(km)]
        over += 50 if TRIPS * trip(km) > TARGET else 0
    walk.append((line, over))
ok = ok and walk == [([10, 40, 80, 320], 50), ([10, 40, 10, 40], 0), ([80, 320, 10, 40], 50)]
loads = (40, 50, 60, 70)
ok = ok and [2 * load for load in loads] == [80, 100, 120, 140]
ok = ok and [2 * load <= FULL for load in loads] == [True, True, False, False]
ok = ok and max(load for load in range(FULL + 1) if 2 * load <= FULL) == 50
ok = ok and Fraction(FULL * (2 - 1), 2) == 50 and 60 + 60 == 120

# room to take over: the smallest whole number of cells for which the others can carry all ten
rows = []
for n in range(2, 7):
    c = next(c for c in range(1, 100) if (n - 1) * c >= 10)
    up, lost = Fraction(10, n * c), Fraction(10, (n - 1) * c)
    rows.append((n, c, n * c * 27, n * c * 27 - 270, up, lost,
                 text(half_up(1000 * up), 1), text(half_up(1000 * lost), 1)))
ok = ok and rows == [(2, 10, 540, 270, Fraction(1, 2), 1, "50.0", "100.0"),
                     (3, 5, 405, 135, Fraction(2, 3), 1, "66.7", "100.0"),
                     (4, 4, 432, 162, Fraction(5, 8), Fraction(5, 6), "62.5", "83.3"),
                     (5, 3, 405, 135, Fraction(2, 3), Fraction(5, 6), "66.7", "83.3"),
                     (6, 2, 324, 54, Fraction(5, 6), 1, "83.3", "100.0")]
ok = ok and 10 * 27 == 270 and 2 * 270 == 540

# the health check, replayed by checks at 0, 10 s, 20 s ... and a fault at every millisecond
waits = []
for f in range(10_000):
    t, seen = 0, 0
    while seen < 3:                             # three failed checks in a row
        if t >= f:
            seen += 1
        t += 10_000
    waits.append(t - 10_000 - f)                # the third failed check, minus the fault
life = range(60_000)                            # a kept answer has 0 to 59,999 ms left
ok = ok and min(waits) == 20_000 and max(waits) == 29_999 and sum(waits) == 249_995_000
ok = ok and sorted(waits) == list(range(20_000, 30_000))
ok = ok and min(waits) + min(life) == 20_000 and max(waits) + max(life) == 89_998
door = Fraction(sum(waits), len(waits))
kept = Fraction(sum(life), len(life))
ok = ok and door == Fraction(49_999, 2) and kept == Fraction(59_999, 2)


def secs(ms):                                   # milliseconds as seconds with one place
    return text(half_up(Fraction(ms) / 100), 1)


ok = ok and [secs(min(waits)), secs(door + kept), secs(max(waits) + max(life))] == \
    ["20.0", "55.0", "90.0"]
ok = ok and [secs(min(waits)), secs(door), secs(max(waits))] == ["20.0", "25.0", "30.0"]
ok = ok and half_up(Fraction(max(waits) + max(life), 1000)) == 90
ok = ok and 3 * 10 - 10 == 20 and 30 + 60 == 90 and 25 + 30 == 55

# writes at risk, the copy and the restore
rate = Fraction(10_000_000 * 4 * 3, 86_400)
ok = ok and rate == Fraction(12_500, 9) and math.ceil(rate) == 1389
ok = ok and [math.ceil(rate * lag) for lag in (Fraction(1, 10), 1, 10, 60)] == [139, 1389, 13_889, 83_334]
ok = ok and TRIPS * trip(FAR) == 320 and trip(FAR) == 80
rows_bytes = 10_000_000 * 1_300 * 365
ok = ok and rows_bytes == 4_745_000_000_000 and Fraction(rows_bytes, 10 ** 12) == Fraction(4745, 1000)
restore = Fraction(rows_bytes, 200 * 10 ** 6)
ok = ok and restore == 23_725 and text(half_up(10 * restore / HOUR), 1) == "6.6"
ok = ok and 4 * HOUR == 14_400

# the ladder: machines, shares of the year's allowance, and the two picks
allowed = 365 * 24 * HOUR * Fraction(1, 10_000)
ok = ok and allowed == Fraction(31_536, 10)
steps = [("backup and restore", Fraction(105, 100), restore, 1, 4 * HOUR),
         ("pilot light", Fraction(120, 100), 1800, 1, 1),
         ("warm standby", Fraction(150, 100), 360, 1, 1),
         ("both live", Fraction(200, 100), 90, Fraction(1, 2), 1)]
ok = ok and [s[2] for s in steps] == [23_725, 1800, 360, 90]
ok = ok and [s[3] for s in steps] == [1, 1, 1, Fraction(1, 2)]
ok = ok and [s[4] for s in steps] == [14_400, 1, 1, 1]
ok = ok and [math.ceil(270 * r) for _, r, _, _, _ in steps] == [284, 324, 405, 540]
ok = ok and [text(half_up(10 * FULL * back * down / allowed), 1) for _, _, back, down, _ in steps] == \
    ["752.3", "57.1", "11.4", "1.4"]
ok = ok and restore / allowed > 7
ok = ok and [int(allowed // s[2]) for s in steps] == [0, 1, 8, 35]
meets = [i for i, (_, _, back, _, gap) in enumerate(steps) if back <= 600 and gap <= 5]
ok = ok and meets == [2, 3] and math.ceil(270 * steps[meets[0]][1]) == 405
fast = [i for i in meets if TRIPS * trip(NEAR if i == 3 else FAR) <= TARGET]
ok = ok and fast == [3] and math.ceil(270 * steps[fast[0]][1]) == 540

# two writers: the pairs of clock errors, by the number of pairs with each difference
pairs = [(2 * m + 1) ** 2 for m in (25, 50, 100, 200)]
wins = [sum(2 * m + 1 - d for d in range(51, 2 * m + 1)) for m in (25, 50, 100, 200)]
ok = ok and pairs == [2601, 10_201, 40_401, 160_801]
ok = ok and wins == [0, 1275, 11_325, 61_425]
ok = ok and wins == [max(0, (2 * m - 50) * (2 * m - 49) // 2) for m in (25, 50, 100, 200)]
ok = ok and [text(half_up(Fraction(1000 * w, p)), 1) for w, p in zip(wins, pairs)] == \
    ["0.0", "12.5", "28.0", "38.2"]
ok = ok and all(2 * Fraction(w, p) < 1 for w, p in zip(wins, pairs))
ok = ok and wins[0] == sum(1 for a in range(-25, 26) for b in range(-25, 26) if a > 50 + b)
ok = ok and wins[1] == sum(1 for a in range(-50, 51) for b in range(-50, 51) if a > 50 + b)

# likes: a count for each Region, a merge by the larger, against the later write
likes = []
for a, b in ((1, 1), (3, 4), (10, 10)):
    one, two = (6 + a, 4), (6, 4 + b)           # what each Region holds after its own adds
    merged = [max(x, y) for x, y in zip(one, two)]
    likes.append((a + b + sum((6, 4)), sum((6, 4)) + b, sum(merged), one, two, merged))
ok = ok and [x[:3] for x in likes] == [(12, 11, 12), (17, 14, 17), (30, 20, 30)]
ok = ok and likes[0][3:] == ((7, 4), (6, 5), [7, 5]) and sum(likes[0][5]) == 12

# deliveries in any order, by inclusion and exclusion: orders that use all 4 changes
def onto(length):                               # orders of this many deliveries using every change
    return sum((-1) ** j * comb(4, j) * (4 - j) ** length for j in range(5))


ok = ok and [onto(length) for length in (4, 5, 6)] == [24, 240, 1560]
ok = ok and sum(onto(length) for length in (4, 5, 6)) == 1824 and onto(4) == math.factorial(4)
ok = ok and all(max(k + 1 for k in order) == 4 for order in itertools.permutations(range(4)))

print("OK" if ok else "WRONG")
```

::: answer
**(a) 80 ms for a round trip and 320 ms for a page, (b) 40 ms, (c) 120%, and 540 machines.** (a) A signal goes 200 km in a millisecond, so 8,000 km one way takes 8,000 ÷ 200 = 40 ms and there and back 80 ms (Law 2). A page of four round trips one after another takes 4 × 80 = 320 ms, more than the target of 200 ms, and no purchase lowers it. A guess near 100 ms forgets that the four trips cannot overlap, and one near 40 forgets the way back. (b) At 1,000 km a round trip is 2 × 1,000 ÷ 200 = 10 ms and four trips are 40 ms, eight times less, and inside the target. (c) The failed Region's 60% goes to the other, which already carries 60%, so it faces 60% + 60% = 120% of what it can carry, more than it can. For the survivor to take every user each Region must stay at or below 50%, and each must be as large as a Region that carries everyone, 270 machines, so two Regions need 2 × 270 = 540. A guess of 270 forgets that the second Region must be able to stand alone.

In symbols: 2 × 8,000 ÷ 200 = 80, 4 × 80 = 320. 2 × 1,000 ÷ 200 = 10, 4 × 10 = 40. 60% + 60% = 120%, 100 × (2 − 1) ÷ 2 = 50%, 2 × 270 = 540.
:::
