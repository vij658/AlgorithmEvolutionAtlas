<!-- V2 · 2026-12-29 01:48 CST -->
@@color blue

@@block 7 feeds "Precompute what readers want" AR-06 "Build each feed when a note is written, by workers behind a queue, so that a feed load reads one row of one shard again: a shard then carries 306,382 users, and the copying work, not the disk, is what limits it." needs=ax:queue,ax:idempotent,ax:order

::: guess title="Copy it when it is written"
Rung 6 ended at 3,371,970 daily users: the rows fit, but a third shard would make 2.97 feed loads in 100 slow, because a feed load asks every shard. Turn the work round. When a note is written, copy it into the feed of each of its author's followers, one **feed row** for each, kept on the shard of that follower, so that a feed load reads one row from one shard. An average author has 200 followers, and each feed row costs a shard 1 ms to insert. A user's day is one post and three reactions (four writes, 4 ms each) and 96 reads, of which 1 in 10 misses the cache and costs a shard 1 ms, because a feed load is now a read of one row. A shard is planned like a machine: 4 cores, 60% busy at the peak, and a peak 3 times the average.

(a) How many daily users does one shard carry? <span class="blank">&nbsp;</span><br>
(b) How many shards does a crowd of ten million need? <span class="blank">&nbsp;</span><br>
(c) One author has a million followers. How many times the work of an average author's post is one post of theirs? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 6 left every feed load asking every shard, and each shard added for room made it slower. The way out is to do the work of building a feed *before* it is asked for. When a note is written, it is copied, as a small feed row, into the feed of each of its author's followers, and every feed lives on the shard of its reader, picked by a hash of the reader's id (Law 16). This is **fan-out on write**: one thing written becomes many things written. A feed is now a **precomputed answer**, and a feed load is a read of one row on one shard, slow one time in a hundred as a single call is, however many shards there are.

The copying must not make the author wait for 200 inserts. So the program server does two quick things and answers: it stores the note on the shard of its author (1 in the picture), and it puts **one message** in a **queue**, which says "note 4711 was written, copy it" (2). **Workers**, machines that do nothing else, take messages from the queue at their own pace and insert the feed rows on the shards of the followers (3). The author's request ends after two steps, whatever the number of followers, and when the line grows more workers can be added without anyone noticing. A queue holds a burst, but it does not make the work go away (Law 4): the workers must keep up on average and be planned well below full load, or the line grows without limit.

A queue hands out each message **at least once**, and in **no promised order**. A worker that dies after copying a note to 12 of its 20 followers never deletes the message, so the line hands it out again to another worker, behind the messages that are waiting. So a message can come twice, late, or after one that was sent after it, and the design needs an answer to each. *Twice:* the insert is **keyed**. Each feed row has an id made of the post and the follower, and the table keeps one row for each id, so inserting it again leaves one row: the receiver carries out each identity once (Law 15). *A message that always fails* would be handed out again for ever and hold up the line, so after a few tries it moves to a **dead-letter queue**, which a person watches. *Too many messages:* the line is bounded and the age of its oldest message is watched, and a full line tells the sender at once, which is **backpressure**: slow down or refuse, instead of a line that grows until it has eaten the memory.

*Late or in the wrong order:* the order of the whole line is not promised, but the order inside a **lane** can be. A message gets its lane from a hash of the follower's id, and one worker takes each lane, handing out the next message only when the current one is finished, so for one reader's feed things happen in the order they were sent (Law 12). Nothing is promised between lanes, and nothing is needed. Without that order, an author's deletion can overtake the post: the delete finds no row to remove, then the post arrives and stays. A **deletion marker**, keyed like the row, repairs that in any order: a delete writes the marker, and an insert is skipped when the marker is there.

*Other readers of the same post.* The notifier and the search index want every post too. The server **publishes** one event to a **topic**, and each subscriber has a queue of its own, so a slow subscriber holds up no other: this is **publish and subscribe**. A post that is meant for later is stored with the time it is due and handed to the queue when the time comes.

*A crash between the two steps.* Storing the note and queueing the message are two steps, and a server that dies between them leaves a post whose copies are never made. So every committed change is also appended, in order, to a **log**, and each reader of the log remembers its place in it. A lost feed builder, or one that has to be changed, is rebuilt by **replaying** the log, and because the inserts are keyed, replaying twice is harmless. The log is the record, and the feeds are what was built from it.

*One kind of author loses.* A post by an author with a million followers is a million inserts, 5,000 times the work of an average post. For these few authors the post is not copied. It is kept in one place, and a feed load adds the latest notes of each famous author that the reader follows, when it reads: **fan-out on read**, one more call for each such author followed. The line between the two kinds of author is a number of followers that the product picks.

@@fig arch feeds | Rung 7. A note is stored once, on the shard of its author (1), and one message goes into a queue (2). Workers take the messages and write a feed row for each follower, on the shard of that follower (3). Every shard now holds the notes of its authors and the feeds of its readers. Every change is also appended to a log. The notes of famous authors are not copied, and are added when a feed is read, shown dashed. A feed load reads one row from one shard.

**What it buys.** *Reads.* A feed load is a read of one row on one shard, slow one time in a hundred, and the number of shards no longer matters to it. The tail that stopped rung 6 at two shards is gone, and shards can be added as the crowd grows. *The writer's wait.* The author waits for two quick steps and not for 200 inserts. *Bursts.* A burst of posts makes the line longer and not the service slower, for as long as the workers catch up.

**What it costs.** *Write work.* One post becomes about 200 inserts. Of the 225.6 ms that a user-day costs a shard, 200.0 are copying, nearly nine tenths, so a shard carries 306,382 users, and it is the copying that limits it: the disk is 18% full by then and the writes alone would allow far more. *The feed is behind.* A follower sees a note when the workers reach it, a moment later when the line is short and longer when it is not, because the number of messages waiting is the rate they arrive times the time each waits (Law 3). *More parts.* A queue, workers, a topic, a log and a dead-letter queue are more things that can fail, each with its own rule for messages that come twice, late or never. *Space.* Every note exists once for each follower, but a feed keeps only its latest 200 entries of 40 bytes, so the feeds of the users of a shard take 2.45 GB, small next to the disk. *Two paths.* Two kinds of author mean two ways to build a feed, and both must be tested.

In symbols: a user-day costs a shard (200 × 1 + 4 × 4 + 0.1 × 96 × 1) ms = (200 + 16 + 9.6) ms = 225.6 ms. A shard does 4 × 1,000 × 0.6 × 86,400 ÷ 3 = 69,120,000 ms of work a day at the planned load, which is 69,120,000 ÷ 225.6 = 306,382.98 user-days, so it carries 306,382 users. Shards for a crowd: ⌈10,000,000 ÷ 306,382⌉ = ⌈32.64⌉ = 33.

::: newjava
`printf("%-22s%8s%n", name, text)` writes the name padded on the right with spaces to 22 characters, so the names line up on the left, and the text padded on the left to 8 characters, so the numbers line up on the right. Python writes `f"{name:<22}{text:>8}"`: `<` means left, `>` means right. In `for (long f : new long[] {200, 2000})`, `f` takes the values of the list one at a time.
:::

The first program prices a user-day for a shard, finds how many users one shard carries, and sizes the system for ten million users. It borrows the numbers of the walk, `work` and `disk`, copied from rung 1 and shown in full. A cost with a decimal, 225.6 ms, does not fit a whole number of milliseconds, so the program counts the cost in microseconds, thousandths of a millisecond, and asks `usersFor` about 1,000 machines, which is the same question as one machine at the cost in milliseconds.

```java ex=feeds1
//@borrow work
//@borrow disk

static final long FOLLOWERS = 200;              // followers of an average author
static final long INSERT_US = 1000;             // shard work for one feed row: 1 ms
static final long MISS_PERCENT = 10;            // reads that miss the cache (percent)
static final long ENTRY_BYTES = 40;             // one entry of a feed
static final long FEED_ENTRIES = 200;           // a feed keeps its latest 200 entries
static final long CROWD = 10_000_000;           // the crowd to build for
static final long FAIL_DAYS = 1000;             // a machine fails once in 1,000 days

static long copiesUs(long followers) {          // copying one post, in microseconds
    return followers * INSERT_US;
}

static long writesUs() {                        // the post and 3 reactions: 4 writes
    return 4 * WRITE_MS * 1000;
}

static long missesUs() {                        // 96 reads, 1 in 10 misses, at 1 ms
    return 96 * MISS_PERCENT * LIGHT_MS * 1000 / 100;
}

static String tenths(long t) {                  // tenths as text: 2256 becomes 225.6
    return t / 10 + "." + t % 10;
}

static long percent(long part, long whole) {    // rounded to a whole percent
    return (200 * part + whole) / (2 * whole);
}

static long ceilDiv(long a, long b) {           // a divided by b, rounded up
    return (a + b - 1) / b;
}

static void line(String name, long us) {        // one line of the cost table, in ms
    System.out.printf("%-22s%8s%n", name, tenths(us / 100));
}

public static void main(String[] args) {
    long perUser = copiesUs(FOLLOWERS) + writesUs() + missesUs();
    System.out.println("one user-day costs a shard, in ms:");
    line("  copies of the post", copiesUs(FOLLOWERS));
    line("  four writes", writesUs());
    line("  reads that miss", missesUs());
    line("  total", perUser);

    long carried = usersFor(perUser, 1000);     // microseconds, so 1000 machines
    long byRows = DISK / (365 * ROWS_DAY);      // the disk alone, as in rung 6
    long byWrites = usersFor(writesUs() / 1000, 1);
    long feeds = carried * FEED_ENTRIES * ENTRY_BYTES;      // the feeds of those users
    long rowBytes = carried * 365 * ROWS_DAY;               // a year of rows each
    System.out.println();
    System.out.println("users that one shard carries: " + carried);
    System.out.println("  the disk alone would allow: " + byRows);
    System.out.println("  the writes alone would allow: " + byWrites);
    System.out.println("  their feeds: " + feeds + " bytes, and the disk is "
                       + percent(rowBytes + feeds, DISK) + "% full");

    long shards = ceilDiv(CROWD, carried);
    long servers = ceilDiv(CROWD, usersFor(appMs(), 1));
    long machines = servers + 2 * shards;       // a primary and a standby each
    long days = (200 * FAIL_DAYS + machines) / (2 * machines);  // hundredths of a day
    System.out.println();
    System.out.println("for " + CROWD + " daily users:");
    System.out.println("  shards: " + shards);
    System.out.println("  program servers: " + servers);
    System.out.println("  machines: " + servers + " + 2 x " + shards + " = "
                       + machines);
    System.out.println("  some machine fails every " + days / 100 + "."
                       + days % 100 / 10 + days % 10 + " days");

    System.out.println();
    System.out.println("followers  shard work of the post, s  times an average post");
    for (long f : new long[] {FOLLOWERS, 10 * FOLLOWERS, 100 * FOLLOWERS, 1_000_000}) {
        System.out.printf("%9d%27s%23d%n", f, tenths(copiesUs(f) / 100_000),
                          f / FOLLOWERS);
    }
}
```
```python ex=feeds1
#@borrow work
#@borrow disk

FOLLOWERS = 200                                 # followers of an average author
INSERT_US = 1000                                # shard work for one feed row: 1 ms
MISS_PERCENT = 10                               # reads that miss the cache (percent)
ENTRY_BYTES = 40                                # one entry of a feed
FEED_ENTRIES = 200                              # a feed keeps its latest 200 entries
CROWD = 10_000_000                              # the crowd to build for
FAIL_DAYS = 1000                                # a machine fails once in 1,000 days


def copies_us(followers):                       # copying one post, in microseconds
    return followers * INSERT_US


def writes_us():                                # the post and 3 reactions: 4 writes
    return 4 * WRITE_MS * 1000


def misses_us():                                # 96 reads, 1 in 10 misses, at 1 ms
    return 96 * MISS_PERCENT * LIGHT_MS * 1000 // 100


def tenths(t):                                  # tenths as text: 2256 becomes 225.6
    return f"{t // 10}.{t % 10}"


def percent(part, whole):                       # rounded to a whole percent
    return (200 * part + whole) // (2 * whole)


def ceil_div(a, b):                             # a divided by b, rounded up
    return -(-a // b)


def line(name, us):                             # one line of the cost table, in ms
    print(f"{name:<22}{tenths(us // 100):>8}")


per_user = copies_us(FOLLOWERS) + writes_us() + misses_us()
print("one user-day costs a shard, in ms:")
line("  copies of the post", copies_us(FOLLOWERS))
line("  four writes", writes_us())
line("  reads that miss", misses_us())
line("  total", per_user)

carried = users_for(per_user, 1000)             # microseconds, so 1000 machines
by_rows = DISK // (365 * ROWS_DAY)              # the disk alone, as in rung 6
by_writes = users_for(writes_us() // 1000, 1)
feeds = carried * FEED_ENTRIES * ENTRY_BYTES    # the feeds of those users
row_bytes = carried * 365 * ROWS_DAY            # a year of rows each
print()
print(f"users that one shard carries: {carried}")
print(f"  the disk alone would allow: {by_rows}")
print(f"  the writes alone would allow: {by_writes}")
full = percent(row_bytes + feeds, DISK)
print(f"  their feeds: {feeds} bytes, and the disk is {full}% full")

shards = ceil_div(CROWD, carried)
servers = ceil_div(CROWD, users_for(app_ms(), 1))
machines = servers + 2 * shards                 # a primary and a standby for each shard
days = (200 * FAIL_DAYS + machines) // (2 * machines)   # in hundredths of a day
print()
print(f"for {CROWD} daily users:")
print(f"  shards: {shards}")
print(f"  program servers: {servers}")
print(f"  machines: {servers} + 2 x {shards} = {machines}")
print(f"  some machine fails every {days // 100}.{days % 100 // 10}{days % 10} days")

print()
print("followers  shard work of the post, s  times an average post")
for f in (FOLLOWERS, 10 * FOLLOWERS, 100 * FOLLOWERS, 1_000_000):
    print(f"{f:9d}{tenths(copies_us(f) // 100_000):>27}{f // FOLLOWERS:23d}")
```

The cost table answers the first part of (a). A user-day costs a shard 225.6 ms, and **200.0 of it is copying**, 16.0 the four writes and only 9.6 the reads that miss the cache. Nearly all the work of a shard is now the copying of posts into feeds, and the reads, which were the trouble of rung 6, are the smallest part.

The lines under the table finish (a). One shard carries **306,382 users**, and 306,383 would be a little more than it has. The disk alone would allow 1,685,985 users, the number that ended rung 5, and the writes alone 4,320,000. The feeds of the 306,382 users come to 2,451,056,000 bytes, 2.45 GB, and with a year of their rows the disk is only 18% full when the copying is at its limit. So **the copying work limits a shard, long before the disk does**, and that is new: in rungs 1 to 6 the limit was the processor, the disk or the tail, and it is now the work of writing.

The next lines are (b), and the cost in machines. A crowd of ten million needs **33 shards** (32.64, rounded up), 145 program servers, each of which still carries 69,120 users, and a standby for each shard: 145 + 2 × 33 = **211 machines**, with no spare for a lost zone. If each machine fails once in 1,000 days, which is about the 99.9% up of the walk when a repair takes a day, some machine fails every 1,000 ÷ 211 = **4.74 days** (Law 9). That is the number that the next rung has to deal with.

The table at the end is (c). One post costs the shards its number of followers × 1 ms: 0.2 s for an average author, and **1,000 s for an author with a million followers, 5,000 times as much**. The average hides this from the sums but cannot hide it from the workers: a post of a million followers is a line of work 5,000 times as long as the others in it, which is why such a post is not copied at all.

In symbols: 225.6 = 200 + 16 + 9.6 ms, and 200 ÷ 225.6 = 0.887. 306,382 × 365 × 1,300 bytes = 145.38 GB of rows, and 306,382 × 200 × 40 bytes = 2.45 GB of feeds: 147.83 GB of the 800 GB, which is 18%. ⌈10,000,000 ÷ 69,120⌉ = ⌈144.68⌉ = 145, and 145 + 66 = 211. 1,000 ÷ 211 = 4.74 days. 1,000,000 ÷ 200 = 5,000, and 1,000,000 × 1 ms = 1,000 s.

The second program acts out the queue with small numbers, and with failures much more common than real ones, so that they show in 200 posts. Each post has 20 followers, so 4,000 rows are wanted. The server dies between the two steps for 1 post in 50, and a worker dies part of the way through 1 delivery in 10, after copying a random number of the followers and before deleting the message, so the line hands the message out again, behind the messages that are waiting. The id of a pair of post and follower is one number, the post number × 20 + the follower number, and each pair has a slot of its own in two tables. A **plain insert** adds a row to the slot every time (`+= 1`). A **keyed insert** sets the slot to one row (`= 1`), so doing it again changes nothing. The last step replays the log, which holds every post, with keyed inserts.

```java ex=feeds2
//@borrow generator

static final int POSTS = 200;                   // posts in the run
static final int FOLLOWERS = 20;                // followers of each author (few)
static final double DIES = 0.10;                // a worker dies during 1 delivery in 10
static final double LOST = 0.02;                // server dies between steps: 1 in 50

static int rows(int[] table) {                  // rows stored in all
    int sum = 0;
    for (int i = 0; i < table.length; i++) {
        sum += table[i];
    }
    return sum;
}

static int keys(int[] table) {                  // pairs (post, follower) with a row
    int n = 0;
    for (int i = 0; i < table.length; i++) {
        if (table[i] > 0) {
            n++;
        }
    }
    return n;
}

static void report(String way, int[] table) {   // one line of the table
    int wanted = POSTS * FOLLOWERS;
    System.out.printf("%-30s%6d%8d%9d%n", way, rows(table), rows(table) - keys(table),
                      wanted - keys(table));
}

public static void main(String[] args) {
    int[] plain = new int[POSTS * FOLLOWERS];   // rows of each pair, plain insert
    int[] keyed = new int[POSTS * FOLLOWERS];   // the same, with a keyed insert
    int[] queue = new int[POSTS * 5];           // the line: posts, repeats too
    int tail = 0;                               // where the next message goes in

    for (int p = 0; p < POSTS; p++) {           // step 1 (store, log) always happens;
        if (nextFraction() < LOST) {            // step 2 (queue the message) may not
            continue;
        }
        queue[tail] = p;
        tail++;
    }
    int queued = tail;

    int late = 0;                               // deliveries after a later post
    int newest = -1;                            // the latest post delivered so far
    for (int head = 0; head < tail; head++) {   // the workers take messages in turn
        int p = queue[head];
        if (p < newest) {
            late++;
        } else {
            newest = p;
        }
        int copies = FOLLOWERS;                 // a worker normally copies to everyone
        if (nextFraction() < DIES) {
            copies = (int) (nextFraction() * FOLLOWERS);    // it stops part of the way
            queue[tail] = p;                    // and the message is not deleted:
            tail++;                             // the line hands it out again
        }
        for (int f = 0; f < copies; f++) {
            int key = p * FOLLOWERS + f;        // the id of a post and a follower
            plain[key] += 1;                    // a plain insert adds a row every time
            keyed[key] = 1;                     // a keyed insert fills the slot again
        }
    }

    System.out.println("posts: " + POSTS + ", followers each: " + FOLLOWERS
                       + ", rows wanted: " + POSTS * FOLLOWERS);
    System.out.println("messages queued: " + queued + " of " + POSTS + ", "
                       + (POSTS - queued) + " lost between the two steps");
    System.out.println("deliveries: " + tail + ", " + (tail - queued)
                       + " of them again, " + late + " after a later post");
    System.out.println();
    System.out.printf("%-30s%6s%8s%9s%n", "way", "rows", "copies", "missing");
    report("line, plain insert", plain);
    report("line, keyed insert", keyed);

    for (int p = 0; p < POSTS; p++) {           // the log holds every post, in order
        for (int f = 0; f < FOLLOWERS; f++) {   // so a replay writes all of them, keyed
            keyed[p * FOLLOWERS + f] = 1;
        }
    }
    report("line, keyed insert, log replay", keyed);
}
```
```python ex=feeds2
#@borrow generator

POSTS = 200                                     # posts in the run
FOLLOWERS = 20                                  # followers of each author (few)
DIES = 0.10                                     # a worker dies during 1 delivery in 10
LOST = 0.02                                     # server dies between steps: 1 in 50


def keys(table):                                # (post, follower) pairs that have a row
    return sum(1 for r in table if r > 0)


def report(way, table):                         # one line of the table
    rows, have = sum(table), keys(table)
    print(f"{way:<30}{rows:6d}{rows - have:8d}{POSTS * FOLLOWERS - have:9d}")


plain = [0] * (POSTS * FOLLOWERS)               # rows of each pair, plain insert
keyed = [0] * (POSTS * FOLLOWERS)               # the same, with a keyed insert
queue = []                                      # the line: posts, repeats too

for p in range(POSTS):                          # step 1 (store the note, log it) always
    if next_fraction() < LOST:                  # happens; step 2 (the message) may not
        continue
    queue.append(p)
queued = len(queue)

late = 0                                        # deliveries after a later post
newest = -1                                     # the latest post delivered so far
head = 0
while head < len(queue):                        # the workers take messages in turn
    p = queue[head]
    head += 1
    if p < newest:
        late += 1
    else:
        newest = p
    copies = FOLLOWERS                          # a worker normally copies to everyone
    if next_fraction() < DIES:
        copies = int(next_fraction() * FOLLOWERS)       # it stops part of the way
        queue.append(p)                         # and the message is not deleted:
    for f in range(copies):                     # the line hands it out again
        key = p * FOLLOWERS + f                 # the id of a post and a follower
        plain[key] += 1                         # a plain insert adds a row every time
        keyed[key] = 1                          # a keyed insert fills the slot again

print(f"posts: {POSTS}, followers each: {FOLLOWERS}, rows wanted: {POSTS * FOLLOWERS}")
print(f"messages queued: {queued} of {POSTS}, "
      f"{POSTS - queued} lost between the two steps")
print(f"deliveries: {len(queue)}, {len(queue) - queued} of them again, "
      f"{late} after a later post")
print()
print(f"{'way':<30}{'rows':>6}{'copies':>8}{'missing':>9}")
report("line, plain insert", plain)
report("line, keyed insert", keyed)

for p in range(POSTS):                          # the log holds every post, in order
    for f in range(FOLLOWERS):                  # so a replay writes all of them, keyed
        keyed[p * FOLLOWERS + f] = 1
report("line, keyed insert, log replay", keyed)
```

The first lines are the failures. Of the 200 posts, **6 never reached the line**, because the server died between the two steps, so 194 messages were queued. The workers made 210 deliveries: **16 were repeats**, messages that came again after a worker died, and all 16 came after a later post, because a message that is handed out again goes behind the ones already waiting. The line kept the posts in order only until something failed.

The table shows what that does to the feeds. A **plain insert** stored 4,068 rows: 3,880 different ones and **188 copies**, which a feed would show twice. A **keyed insert** stored 3,880: the copies are gone, because a second insert of the same id fills the same slot, and the whole difference in the program is `= 1` where the other has `+= 1`. But **120 rows are missing**, in both lines: they belong to the 6 posts whose message was never queued, 6 × 20. No queue can deliver a message that was never put in, and a keyed insert cannot make it up. The **log** can: replaying all of it, with keyed inserts, fills the 120 and leaves 4,000 rows, no copy and none missing, and replaying the posts whose rows exist is harmless for the same reason as the repeats. Each of the three, the line, the keyed insert and the log, answers one failure, and none of them answers the others.

In symbols: 200 × 20 = 4,000 rows wanted. 6 lost posts × 20 followers = 120 missing rows. 4,068 − 3,880 = 188 copies, and 3,880 + 120 = 4,000.

@@fig limits copying_work=306382 disk_space=1685985 writes_alone=4320000 legend=the_smallest_limit_sets_the_number_of_shards axis=daily_users_that_one_shard_can_carry | The limits of one shard in rung 7, in daily users. The copying work is the smallest, 306,382, and it sets how many shards a crowd needs. It no longer ends the design, because a shard can be added without making any feed load slower. The disk alone would allow 1,685,985 and the writes alone 4,320,000.

::: logic
**Which laws say so.** Law 4: a queue holds a burst, and its wait has no limit as the workers near full load, so the workers are planned well below it and the line has a bound. Law 15: a message that may come twice must be safe to run twice, so every insert has an identity, the post and the follower, and the receiver carries out each identity once, which is the keyed insert. Law 12: copies that apply the same changes in the same order end equal, and in another order need not, as a delete that is delivered before its insert shows, so the feeds are built from the log in its order, and a lane gives that order to one follower. Law 16: the lane, like the shard, is picked by a hash, which spreads the followers well and cannot spread one famous author, whose million followers are a million inserts however they are hashed. Law 3: the messages waiting are the rate they arrive times the time each waits, so a long line is a feed that is that far behind. Law 9 comes next: with 211 machines something fails every 4.74 days. And a plain piece of arithmetic: moving work from the read to the write does not by itself make the work smaller, it makes it happen where nobody waits for it and where it can be spread out, delayed and repeated. **Do the work of the common question when the data is written, if the writing can wait, and give every step an identity, a place in the log and a lane, so that doing it twice, late or again is harmless.**
:::

::: breaks
**When the answer changes.** (1) *An average post has 200 followers.* The copying work depends on the average over **posts**, which is not the average over authors: if the authors with many followers also write more often, it is higher. With 400 followers a user-day costs 425.6 ms, a shard carries 162,406 users and ten million need 62 shards (try it below). (2) *An insert costs 1 ms.* Workers that write many rows in one call pay less for each row, and a shard that is busy with other work pays more, so the 1 ms is a number to be replaced by a measured one. (3) *The workers keep up.* The sums count the average, and the line takes the bursts; a burst longer than the bound of the line, such as one post of a million followers, needs the other path or a longer wait, and workers that are too few give a wait with no limit (Law 4). (4) *A feed a moment behind is fine.* Some readers mind when they have just replied and cannot see their reply; one repair is to add the reader's own latest notes when the feed is read. (5) *The question stays the same.* A feed is the answer to one question. If the order of a feed changes, or someone follows a new author, the rows that exist do not match: a new builder reads the log from the start and builds new feeds, and a new follow needs the notes of its author added, or read when the feed is read. (6) *Failure is rare enough to leave out.* It is not: with 211 machines something fails every 4.74 days, and the sums above did not charge for a single retry. The next rung takes it up.
:::

::: try
**More followers, and no failures.** In the first program change `FOLLOWERS` to `400`: a user-day costs 425.6 ms, a shard carries 162,406 users, ten million users need 62 shards and 269 machines, and some machine fails every 3.72 days. Put it back, and in the second program change `DIES` and `LOST` to `0.0`: nothing fails, and the three lines of the table all read 4,000 rows with no copy and none missing. The keyed insert and the log cost nothing when nothing fails, and they are what holds when something does.
:::

::: later
**Where this comes back.** Nothing in the sums limits the design now: a shard can be added without making any feed load slower, and a crowd is a number of machines, 211 for ten million users. The trouble is the machines themselves. By Law 9 some machine fails every 4.74 days, and a feed load or a worker calls several parts, so most failures are partial: one call slow or lost while the rest work. A retry of a call that was only slow does the work twice, which is why the insert is keyed (Law 15). Rung 8 puts a deadline on every call, spreads out the retries, stops calling a part that is sick, walls off each pool of work from the others, and sheds work when it is overloaded.
:::

::: keep
**Keep:** when the common question is a read that is slow or reaches many parts, and the write can wait, **precompute the answer when the data is written**: copy each note into a feed row for each follower, on the shard of the reader, so that a feed load reads one row of one shard, slow 1 time in 100 however many shards there are. The writer must not wait, so the program server stores the note and puts **one message in a queue**, and workers make the inserts. A queue hands a message out at least once and in no promised order, so give every insert an **identity** (post and follower) and keep one row for each; bound the line and say when it is full; move a message that always fails to a dead-letter queue; keep the order for one reader in a lane; and append every change to a **log**, so that a lost message or a lost builder is made up by replaying it. A user-day costs a shard 200.0 + 16.0 + 9.6 = 225.6 ms, so a shard carries 306,382 users and the copying, not the disk, limits it. Ten million users need 33 shards, 145 program servers and 211 machines, and something fails every 4.74 days. A famous author's post is 5,000 times the work, so it is read and not copied. **Derive:** the cost of a user-day, the users of a shard, the shards and machines of a crowd. **Watch:** the average followers of a post, the 1 ms, a line that does not keep up, feeds that are behind, and every failure, which comes next.
:::

```python ex=feeds-check hidden
import math
from collections import deque
from fractions import Fraction
from itertools import product

#@borrow generator

# the cost of a user-day, in ms, by another route: exact fractions
copies = Fraction(200) * 1                      # 200 followers, 1 ms each
writes = Fraction(4) * 4                        # 4 writes, 4 ms each
misses = Fraction(1, 10) * 96 * 1               # 1 read in 10 of 96 reaches a shard at 1 ms
cost = copies + writes + misses
ok = (copies, writes, misses) == (200, 16, Fraction(48, 5)) and cost == Fraction(1128, 5)
ok = ok and float(cost) == 225.6 and float(cost / 1000) == 0.2256
ok = ok and round(float(copies / cost), 3) == 0.887 and 24 * 12 == 288

# the users of a shard: the largest n whose work fits the planned day, by search
day_ms = Fraction(4 * 1000 * 60 * 86400, 100 * 3)    # 4 cores, 60% busy, a peak 3 times the average
ok = ok and day_ms == 69_120_000


def carried(cost_ms):
    lo, hi = 0, 10 ** 9
    while lo < hi:
        mid = (lo + hi + 1) // 2
        if mid * cost_ms <= day_ms:
            lo = mid
        else:
            hi = mid - 1
    return lo


users = carried(cost)
ok = ok and users == 306_382 and users * cost <= day_ms < (users + 1) * cost
ok = ok and round(float(day_ms / cost), 2) == 306382.98

# the crowd: shards, program servers, machines, and the time between failures
crowd = 10_000_000
shards = next(s for s in range(1, 1000) if s * users >= crowd)
per_server = day_ms / 1000                      # a program server: 1,000 ms of work for a user-day
servers = next(n for n in range(1, 1000) if n * per_server >= crowd)
machines = servers + 2 * shards
ok = ok and (shards, servers, machines) == (33, 145, 211) and 2 * shards == 66 and 32 * users < crowd
ok = ok and per_server == 69_120 and 144 * per_server < crowd
ok = ok and round(crowd / users, 2) == 32.64 and round(crowd / 69_120, 2) == 144.68
ok = ok and round(float(Fraction(1000, machines)), 2) == 4.74
ok = ok and abs(Fraction(1000, 1001) - Fraction(999, 1000)) < Fraction(1, 10 ** 6)   # a day down in 1,000

# the disk: a year of rows, and the feeds
rows_bytes = users * 365 * 1300
feeds_bytes = users * 200 * 40
ok = ok and feeds_bytes == 2_451_056_000 and rows_bytes == 145_378_259_000 and 200 * 40 == 8000
ok = ok and round(feeds_bytes / 1e9, 2) == 2.45 and round(rows_bytes / 1e9, 2) == 145.38
ok = ok and round((rows_bytes + feeds_bytes) / 1e9, 2) == 147.83
ok = ok and round(100 * (rows_bytes + feeds_bytes) / 800e9) == 18
ok = ok and 800_000_000_000 // (365 * 1300) == 1_685_985 and day_ms // 16 == 4_320_000

# a famous author: the work of a post is its followers times 1 ms
ok = ok and [Fraction(f, 200) for f in (200, 2000, 20_000, 1_000_000)] == [1, 10, 100, 5000]
ok = ok and Fraction(1_000_000, 1000) == 1000 and Fraction(200, 1000) == Fraction(1, 5)

# 400 followers
cost400 = Fraction(400) + 16 + Fraction(48, 5)
users400 = carried(cost400)
shards400 = next(s for s in range(1, 1000) if s * users400 >= crowd)
machines400 = servers + 2 * shards400
ok = ok and cost400 == Fraction(2128, 5) and float(cost400) == 425.6
ok = ok and (users400, shards400, machines400) == (162_406, 62, 269)
ok = ok and round(float(Fraction(1000, machines400)), 2) == 3.72


# the queue acted out again, by another route: a deque and a set of pairs
def simulate(lost_rate, dies_rate):
    global state
    state = 12345                               # start the generator again
    queue = deque()
    lost = []
    for p in range(200):
        if next_fraction() < lost_rate:
            lost.append(p)
        else:
            queue.append(p)
    queued, deliveries, late, newest = len(queue), 0, 0, -1
    rows_plain, slots = 0, set()
    while queue:
        p = queue.popleft()
        deliveries += 1
        if p < newest:
            late += 1
        newest = max(newest, p)
        n = 20
        if next_fraction() < dies_rate:
            n = int(next_fraction() * 20)
            queue.append(p)
        for f in range(n):
            rows_plain += 1
            slots.add((p, f))
    return lost, queued, deliveries, late, rows_plain, slots


wanted = {(p, f) for p in range(200) for f in range(20)}
lost, queued, deliveries, late, rows_plain, slots = simulate(0.02, 0.10)
ok = ok and (len(lost), queued, deliveries, deliveries - queued, late) == (6, 194, 210, 16, 16)
ok = ok and (rows_plain, len(slots), rows_plain - len(slots)) == (4068, 3880, 188)
missing = wanted - slots
ok = ok and len(missing) == 120 == len(lost) * 20 and {p for p, _ in missing} == set(lost)
ok = ok and len(slots | wanted) == 4000 == 200 * 20 and 3880 + 120 == 4000
none = simulate(0.0, 0.0)                       # nothing fails: the table has one answer
ok = ok and (len(none[0]), none[1], none[2], none[3]) == (0, 200, 200, 0)
ok = ok and (none[4], len(none[5])) == (4000, 4000) and none[5] == wanted


# order: a delete that overtakes its insert, under two rules, in every order and with repeats
def final(rule, messages):
    row, marked = False, False
    for m in messages:
        if m == 'add':
            if rule == 'keyed' or not marked:
                row = True
        else:
            marked = True
            row = False
    return row


def sequences(longest):
    for n in range(1, longest + 1):
        for seq in product(('add', 'remove'), repeat=n):
            yield seq


some_delete = [s for s in sequences(4) if 'remove' in s]
ok = ok and all(not final('marker', s) for s in some_delete)        # a marker: no row survives a delete
ok = ok and final('keyed', ('remove', 'add')) is True               # keyed alone: the delete lost the race
ok = ok and [s for s in some_delete if final('keyed', s)] != []
in_lane = [('add',) * a + ('remove',) * r for a in (1, 2) for r in (1, 2)]   # repeats stay in place
ok = ok and all(not final('keyed', s) for s in in_lane)
ok = ok and not any(final('marker', s) for s in in_lane)
print("OK" if ok else "WRONG")
```

::: answer
**(a) 306,382 daily users, (b) 33 shards, (c) 5,000 times.** (a) A user-day costs a shard 200 × 1 + 4 × 4 + 0.1 × 96 × 1 = 225.6 ms: the copies, the four writes and the reads that miss. At the planned load a shard does 4 × 1,000 × 0.6 × 86,400 ÷ 3 = 69,120,000 ms of work a day, which is 69,120,000 ÷ 225.6 = 306,382.98 user-days, so 306,382 users. A guess near 1,685,985 or near 4,320,000 takes the limit of the disk or of the writes alone, and forgets that every post is 200 more inserts. (b) 10,000,000 ÷ 306,382 = 32.64, so 33 shards. (c) 1,000,000 ÷ 200 = 5,000 times as many inserts, and as much work, which is why a famous author's post is read when the feed is read and not copied.

In symbols: 225.6 = 200 + 16 + 9.6. 69,120,000 ÷ 225.6 = 306,382.98. 10,000,000 ÷ 306,382 = 32.64. 1,000,000 ÷ 200 = 5,000.
:::
