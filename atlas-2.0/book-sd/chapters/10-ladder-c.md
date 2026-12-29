<!-- V6 · 2026-12-29 12:41 CST -->
@@color blue

@@block 7 feeds "Precompute what readers want" AR-06 "Build each feed when a note is written, by workers behind a queue, so that a feed load reads one row of one shard again: a shard then carries 306,382 users, and the copying work, not the disk, is what limits it." needs=ax:queue,ax:idempotent,ax:order

::: guess title="Copy it when it is written"
Rung 6 ended at 3,371,970 daily users: the rows fit, but a third shard would make 2.97 feed loads in 100 slow, because a feed load asks every shard. Turn the work round. When a note is written, copy it into the feed of each of its author's followers, one **feed row** for each, kept on the shard of that follower, so that a feed load reads one row from one shard. An average author has 200 followers, and each feed row costs a shard 1 ms to insert. A user's day is one post and three reactions (four writes, 4 ms each) and 96 reads, of which 1 in 10 misses the cache and costs a shard 1 ms, because a feed load is now a read of one row. A shard is planned like a machine: 4 cores, 60% busy at the peak, and a peak 3 times the average.

(a) How many daily users does one shard carry? <span class="blank">&nbsp;</span><br>
(b) How many shards does a crowd of ten million need? <span class="blank">&nbsp;</span><br>
(c) One author has a million followers. How many times the work of an average author's post is one post of theirs? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 6 left every feed load asking every shard, and each shard added for room made it slower. The way out is to do the work of building a feed *before* it is asked for. When a note is written, it is copied, as a small feed row, into the feed of each of its author's followers, and every feed lives on the shard of its reader, picked by a hash of the reader's id (Law 16). This is **fan-out on write**: one thing written becomes many things written. A feed is now a **precomputed answer**, and a feed load is a read of one row on one shard, slow one time in a hundred as a single call is, however many shards there are, for a reader who follows no famous author.

The copying must not make the author wait for 200 inserts. So the program server does two quick things and answers: it stores the note on the shard of its author (1 in the picture), and it puts **one message** in a **queue**, which says "note 4711 was written, copy it" (2). **Workers**, machines that do nothing else, take messages from the queue at their own pace and insert the feed rows on the shards of the followers (3). The author's request ends after two steps, whatever the number of followers, and when the line grows more workers can be added without anyone noticing. A queue holds a burst, but it does not make the work go away (Law 4): the workers must keep up on average and be planned well below full load, or the line grows without limit.

A queue hands out each message **at least once**, and in **no promised order**. A worker that dies after copying a note to 12 of its 20 followers never deletes the message, so the line hands it out again to another worker, behind the messages that are waiting. So a message can come twice, late, or after one that was sent after it, and the design needs an answer to each. *Twice:* the insert is **keyed**. Each feed row has an id made of the post and the follower, and the table keeps one row for each id, so inserting it again leaves one row: the receiver carries out each identity once (Law 15). *A message that always fails* would be handed out again for ever and hold up the line, so after a few tries it moves to a **dead-letter queue**, which a person watches. *Too many messages:* the line is bounded and the age of its oldest message is watched, and a full line tells the sender at once, which is **backpressure**: slow down or refuse, instead of a line that grows until it has eaten the memory.

*Late or in the wrong order:* the order of the whole line is not promised, but the order inside a **lane** can be. The message of a post is split into one small message for each lane, and a hash of the follower's id picks the lane. One worker takes each lane, handing out the next message only when the current one is finished, so for one reader's feed things happen in the order they were sent (Law 12). Nothing is promised between lanes, and nothing is needed. Without that order, an author's deletion can overtake the post: the delete finds no row to remove, then the post arrives and stays. A **deletion marker**, keyed like the row, repairs that in any order: a delete writes the marker, and an insert is skipped when the marker is there.

*Other readers of the same post.* The notifier and the search index want every post too. The server **publishes** one event to a **topic**, and each subscriber has a queue of its own, so a slow subscriber holds up no other: this is **publish and subscribe**. A post that is meant for later is stored with the time it is due and handed to the queue when the time comes.

*A crash between the two steps.* Storing the note and queueing the message are two steps, and a server that dies between them leaves a post whose copies are never made. So every committed change is also appended, in order, to a **log**, and each reader of the log remembers its place in it. A lost feed builder, or one that has to be changed, is rebuilt by **replaying** the log, and because the inserts are keyed, replaying twice is harmless. The log is the record, and the feeds are what was built from it.

*One kind of author loses.* A post by an author with a million followers is a million inserts, 5,000 times the work of an average post. For these few authors the post is not copied. It is kept in one place, and a feed load adds the latest notes of each famous author that the reader follows, when it reads: **fan-out on read**, one more call for each such author followed. The line between the two kinds of author is a number of followers that the product picks.

@@fig arch feeds | Rung 7. A note is stored once, on the shard of its author (1), and one message goes into a queue (2). Workers take the messages and write a feed row for each follower, on the shard of that follower (3). Every shard now holds the notes of its authors and the feeds of its readers. Every change is also appended to a log. The notes of famous authors are not copied, and are added when a feed is read, shown dashed. A feed load reads one row from one shard.

**What it buys.** *Reads.* A feed load is a read of one row on one shard, slow one time in a hundred for a reader who follows no famous author, and the number of shards no longer matters to it. The tail that stopped rung 6 at two shards is gone, and shards can be added as the crowd grows. *The writer's wait.* The author waits for two quick steps and not for 200 inserts. *Bursts.* A burst of posts makes the line longer and not the service slower, for as long as the workers catch up.

**What it costs.** *Write work.* One post becomes about 200 inserts. Of the 225.6 ms that a user-day costs a shard, 200.0 are copying, nearly nine tenths, so a shard carries 306,382 users, and it is the copying that limits it: the disk is 18% full by then and the writes alone would allow far more. *The feed is behind.* A follower sees a note when the workers reach it, a moment later when the line is short and longer when it is not, because the number of messages waiting is the rate they arrive times the time each waits (Law 3). *More parts.* A queue, workers, a topic, a log and a dead-letter queue are more things that can fail, each with its own rule for messages that come twice, late or never. *Space.* Every note exists once for each follower, but a feed keeps only its latest 200 entries of 40 bytes, so the feeds of the users of a shard take 2.45 GB, small next to the disk. *Two paths.* Two kinds of author mean two ways to build a feed, and both must be tested. A reader who follows 1 famous author waits for 2 calls in a feed load, and the load is slow with chance 1 − 0.99² = 1.99%; with 3 famous authors it is 4 calls and 1 − 0.99⁴ = 3.94% (Law 7), the figures that rung 8 prints for 2 and 4 stores.

In symbols: a user-day costs a shard (200 × 1 + 4 × 4 + 0.1 × 96 × 1) ms = (200 + 16 + 9.6) ms = 225.6 ms. A shard does 4 × 1,000 × 0.6 × 86,400 ÷ 3 = 69,120,000 ms of work a day at the planned load, which is 69,120,000 ÷ 225.6 = 306,382.98 user-days, so it carries 306,382 users. Shards for a crowd: ⌈10,000,000 ÷ 306,382⌉ = ⌈32.64⌉ = 33.

::: newjava
`printf("%-22s%8s%n", name, text)` writes the name padded on the right with spaces to 22 characters, so the names line up on the left, and the text padded on the left to 8 characters, so the numbers line up on the right. Python writes `f"{name:<22}{text:>8}"`: `<` means left, `>` means right. In `for (long f : new long[] {200, 2000})`, `f` takes the values of the list one at a time.
:::

The first program prices a user-day for a shard, finds how many users one shard carries, and sizes the system for ten million users. It borrows the numbers of the walk, `work` and `disk`, copied from rung 1 and shown in full. A cost with a decimal, 225.6 ms, does not fit a whole number of milliseconds, so the program counts the cost in microseconds, thousandths of a millisecond: 225,600. To keep the answer the same, it asks `usersFor` about 1,000 machines, because 1,000 machines at 225,600 microseconds carry as many users as one machine at 225.6 ms.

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

The lines under the table finish (a). One shard carries **306,382 users**, and 306,383 would be a little more than it has. The disk alone would allow 1,685,985 users, the number that ended rung 5, and the writes alone 4,320,000. The feeds of the 306,382 users come to 2,451,056,000 bytes, 2.45 GB, and with a year of their rows the disk is only 18% full when the copying is at its limit. So **the copying work limits a shard, long before the disk does**, and that is new: in rungs 1 to 6 the limit was the processor, the disk, the uptime or the tail, and it is now the work of writing.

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
**Keep:** when the common question is a read that is slow or reaches many parts, and the write can wait, **precompute the answer when the data is written**: copy each note into a feed row for each follower, on the shard of the reader, so that a feed load reads one row of one shard, plus one call for each famous author followed, and is slow 1 time in 100 for a reader who follows none, however many shards there are. The writer must not wait, so the program server stores the note and puts **one message in a queue**, and workers make the inserts. A queue hands a message out at least once and in no promised order, so give every insert an **identity** (post and follower) and keep one row for each; bound the line and say when it is full; move a message that always fails to a dead-letter queue; keep the order for one reader in a lane; and append every change to a **log**, so that a lost message or a lost builder is made up by replaying it. A user-day costs a shard 200.0 + 16.0 + 9.6 = 225.6 ms, so a shard carries 306,382 users and the copying, not the disk, limits it. Ten million users need 33 shards, 145 program servers and 211 machines, and something fails every 4.74 days. A famous author's post is 5,000 times the work, so it is read and not copied. **Derive:** the cost of a user-day, the users of a shard, the shards and machines of a crowd. **Watch:** the average followers of a post, the 1 ms, a line that does not keep up, feeds that are behind, and every failure, which comes next.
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

@@block 8 guards "Survive partial failure" AR-07 "Put a guard on every call: a deadline, few retries after a random wait, a breaker on a part that is sick, a pool of workers for each part, and a limit at the door. A sick part then costs about 6 workers and some partial answers, and not the whole server; the users that the design carries do not change." needs=ax:normal,ax:silence,ax:little,ax:fanout

::: guess title="A part that does not answer"
Rung 7 ended with 211 machines for ten million daily users, and something failing every 4.74 days (Law 9). Most failures are not a machine that stops: they are one call that is slow or never answered, while the rest work. A feed load now calls 8 stores at once, and each call is slow 1 time in 100, independently of the others. A program server at the peak gets 57.6 feed loads a second, and a worker is held from the moment a feed load starts until it ends. One store stops answering, and a caller with no deadline waits 30 seconds for it.

(a) How many feed loads in 100 are slow, because one of their 8 calls is? <span class="blank">&nbsp;</span><br>
(b) How many workers of one program server are held by the feed loads that wait for the sick store? <span class="blank">&nbsp;</span><br>
(c) At the peak 8,333 feed loads a second reach the sick store, one call each. If every call is tried 3 times at each of 2 layers of the program, how many calls a second reach it? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 7 ended with something failing every 4.74 days, and most failures are *partial*: a machine does not stop, but one call to it is slow or never answered while the rest work. A partial failure is worse than a stop, for two reasons. It is common, because a request that waits for many parts is slow whenever one of them is (Law 7): a feed load calls 8 stores, each slow 1 time in 100, so 1 − 0.99⁸ = 7.73% of feed loads are slow, nearly one in 13, though every store is quick 99 times in 100. And it spreads. A caller that waits for a call that never ends holds a worker for as long as it waits, and the number of workers held is the rate of calls times the wait (Law 3). When the wait has no end the workers run out, and then the requests that never touch the sick store find no worker either. One sick part brings down the parts that are well.

The design keeps its shape, and every call to another part is **guarded**. There are five guards, each for one way of going wrong, and the picture marks them with four numbers, because the deadline and the retry are drawn together.

*A deadline on every call* (3 in the picture). A **deadline** is the time after which a caller gives up on a call. It is set above the slow end of healthy calls, from the share of healthy calls that may be cut off by mistake. Here a healthy call takes 12 ms and the deadline is 100 ms, a round value more than eight times as long; in a real system the slow end is measured. A deadline is a guess about silence (Law 10): when it passes, the caller cannot tell a call that was lost from one that is late, or from one that was done and whose reply was lost. So whatever the caller does next must be safe to do twice (Law 15).

*A careful retry* (3). A call that failed is often fine a moment later, and a **retry** rescues the call that was only unlucky. But a retry is load, sent when the other part is least able to carry it, so it has three limits. It is made in **one layer** of the program, because layers multiply: 3 tries at each of 2 layers send 3 × 3 = 9 calls for each original. It waits before it goes, longer each time and by a **random** amount, so that callers that failed together do not come back together: this is **jitter**. And it has a **budget**: retries may be no more than a share of all calls, such as 10%, so that the extra load has a ceiling.

*A breaker on a part that is sick* (4). When a part is truly sick every try fails, and retries only add load. A **circuit breaker** counts the failures of the calls to a part. After too many in a row, 5 here, it **opens**: for a cooldown, 1 second here, calls to that part are not sent at all, and the caller answers from a copy that it keeps, or without the part. When the cooldown is over the breaker is **half open**: it lets one call through as a test. If that call works the breaker closes, and if it fails the breaker opens for another cooldown. The part is left in peace to recover, and the callers get their answer at once and not after a deadline.

*A wall round each pool of workers* (2). Each part gets a **pool** of workers of its own. This is a **bulkhead**, named after the walls in a ship's hull that keep one leak from flooding the whole ship. A sick store can fill its own pool and no other, so calls to the stores that are well still find workers.

*A limit at the door* (1). When the work inside has reached a limit, new requests are turned away **at once**, background work first, and are not left in a line that has no bound (Law 4). The limit comes from the wait that the product will accept. The number of requests inside is the rate times the wait (Law 3), so the rate that the server can carry, times the longest wait that is acceptable, is the most requests that may be inside. Beyond that number everyone waits longer than accepted. A request that is refused is told so quickly and can try somewhere else. And *a quota for each caller*: every caller of the front door gets a **token bucket**, a rate and a burst that it may use, so that one noisy caller cannot take everyone's share.

@@fig arch guards | Rung 8. A door refuses new work at a limit (1). The program server has a pool of workers for each store, a wall between them (2), and every call has a deadline, with a careful retry (3), and a breaker (4). The feed store is sick and does not answer: it can fill its own pool, and the pools of the other two stores go on working.

**What it buys.** *A part that fails costs little.* With a deadline a hung store holds 5.76 workers of a program server and not 1,728, and with a breaker it is sent 16 calls and not 375, so that it can recover (the programs below). *The parts that are well keep working.* With no guard 1,013 light reads are refused although they never touch the sick store; with a deadline of 100 ms, or with a wall, none are. *The load is bounded.* Tries multiply across layers, and a budget holds the calls to a sick store to about 1.1 times the original. *An answer, though not a whole one.* A feed load without its feed is better than an error.

**What it costs.** *Settings that are guesses.* The deadline, the tries, the budget, the failures that open a breaker, the cooldown and the sizes of the pools are all guesses about how the parts behave, and a wrong guess brings the trouble back: a deadline of 800 ms fills a pool of 40. They must be measured, and they go out of date when the parts change. *Answers that are not whole.* A guarded call may end without its part, so the product must say in advance what a feed load shows without the feed. *Idle workers.* A wall keeps workers for a part while another pool may be full. *Code that runs rarely.* A guard does its work only when something fails, so it is the least used code, and it is tested by causing the failure on purpose. *Safe repeats.* A retry needs an operation that is safe to repeat (Law 15).

In symbols: a load of n calls, each slow with chance p, is slow with chance 1 − (1 − p)ⁿ = 1 − 0.99⁸ = 1 − 0.9227 = 0.0773. The workers held are the rate times the wait: 57.6 × 30 = 1,728, or 57.6 × 0.1 = 5.76 with a deadline of 100 ms. The calls that reach a sick part are the loads times tries^layers: 8,333.3 × 3 = 25,000 and 8,333.3 × 3² = 75,000, or the loads times (1 + budget): 8,333.3 × 1.1 = 9,167, each to the nearest whole number. With one retry a call is lost with chance p² = 0.0001, and a load of 8 calls misses a part with chance 1 − 0.9999⁸ = 0.0008.

::: newjava
`String.format("%02d", h % 100)` makes text from a number with at least two digits, putting a zero in front when it needs one, so that 5 becomes `05`. Python writes `f"{h % 100:02d}"`. In `(int) (x * 200) / 10` the cast to `int` first cuts the decimals off `x * 200`, and the division then rounds down, as it does for whole numbers.
:::

The first program does the sums of the guards. It borrows the numbers of the walk (`work`, copied from rung 1) and the generator of Law 3. Its arithmetic is in whole numbers: a chance is counted in parts per billion, and each further call multiplies it by the chance of a quick call, rounded to the nearest part. It prints five things. The chance that a feed load is slow, for 1 to 16 stores. The workers that a program server holds while its store is healthy, hung with no deadline, and hung with a deadline. The calls that reach a store that has stopped answering, under four retry rules. The chance that a load is left without a part when every call has one retry. And what happens when 1,000 callers fail at the same moment and all retry, either after the same wait or after a random one: it counts the calls in the busiest slot of 10 ms.

```java ex=guards1
//@borrow work
//@borrow generator

static final long CROWD = 10_000_000;           // the crowd of rung 7
static final long FEEDS_DAY = 24;               // feed loads of a user in a day
static final long STORES = 8;                   // stores that a feed load calls at once
static final long ONE = 1_000_000_000;          // the number 1, as parts per billion
static final long SLOW = 10_000_000;            // a call is slow 1 time in 100
static final long HANG_MS = 30_000;             // a wait with no deadline: 30 seconds
static final long DEADLINE_MS = 100;            // the deadline
static final int CALLERS = 1000;                // callers that fail at the same moment
static final int WAIT_MS = 100;                 // their wait before a retry, on average

static long allQuick(long slow, long calls) {   // chance that all the calls are quick
    long quick = ONE;
    for (long i = 0; i < calls; i++) {
        quick = (quick * (ONE - slow) + ONE / 2) / ONE;     // one more call, rounded
    }
    return quick;
}

static long hundredths(long ppb) {              // ppb, as hundredths of 1%
    return (ppb + 50_000) / 100_000;
}

static String twoPlaces(long h) {               // 773 becomes 7.73
    return h / 100 + "." + String.format("%02d", h % 100);
}

static String tenths(long t) {                  // tenths as text: 576 becomes 57.6
    return t / 10 + "." + t % 10;
}

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static long callsAtPeak(long percent) {         // calls a second that reach one store
    return roundDiv(CROWD * FEEDS_DAY * PEAK * percent, 100 * DAY);
}

static int busiest(int[] slots) {               // the most calls in one slot
    int most = 0;
    for (int i = 0; i < slots.length; i++) {
        most = Math.max(most, slots[i]);
    }
    return most;
}

static void held(String label, long rate, long ms) {   // workers held: rate times wait
    System.out.printf("  %-34s%8s%n", label, twoPlaces(rate * ms / 100));
}

static void calls(String label, long percent) {
    System.out.printf("  %-36s%7d%n", label, callsAtPeak(percent));
}

public static void main(String[] args) {
    System.out.println("a feed load calls " + STORES
                       + " stores, each slow 1 time in 100:");
    for (long n : new long[] {1, 2, 4, 8, 16}) {
        long h = hundredths(ONE - allQuick(SLOW, n));
        System.out.printf("  %2d stores: %s percent of the loads are slow%n",
                          n, twoPlaces(h));
    }
    long slow8 = ONE - allQuick(SLOW, STORES);
    System.out.println("  with " + STORES + " stores one load in "
                       + roundDiv(ONE, slow8) + " is slow");
    System.out.println();

    long users = usersFor(appMs(), 1);          // users that one program server carries
    long rate = 10 * users * FEEDS_DAY * PEAK / DAY;    // loads a second, in tenths
    System.out.println("one program server at the peak: " + tenths(rate)
                       + " feed loads a second");
    System.out.println("workers held while the store behind them is:");
    held("healthy, a call takes " + FEED_MS + " ms", rate, FEED_MS);
    held("hung, the caller waits " + HANG_MS + " ms", rate, HANG_MS);
    held("hung, the deadline is " + DEADLINE_MS + " ms", rate, DEADLINE_MS);
    System.out.println();

    System.out.println("a store stops answering at the peak;"
                       + " calls a second that reach it:");
    calls("one try", 100);
    calls("three tries, one layer", 300);
    calls("three tries at each of two layers", 900);
    calls("three tries, budget of 10 percent", 110);
    System.out.println();

    long lost = SLOW * SLOW / ONE;              // both tries slow: 1 time in 10,000
    long missing = ONE - allQuick(lost, STORES);
    System.out.println("with one retry a call is lost with chance "
                       + twoPlaces(hundredths(lost)) + " percent");
    System.out.println("a load of " + STORES + " calls misses a part with chance "
                       + twoPlaces(hundredths(missing)) + " percent, one load in "
                       + roundDiv(ONE, missing));
    System.out.println();

    int[] fixed = new int[20];                  // retries in each slot of 10 ms
    int[] spread = new int[20];
    for (int c = 0; c < CALLERS; c++) {
        fixed[WAIT_MS / 10]++;                  // everyone waits the same time
        spread[(int) (nextFraction() * 2 * WAIT_MS) / 10]++;    // random, 0 to 200
    }
    System.out.println(CALLERS + " callers failed together and retry;"
                       + " busiest slot of 10 ms:");
    System.out.println("  everyone waits " + WAIT_MS + " ms: " + busiest(fixed));
    System.out.println("  a random wait of 0 to " + 2 * WAIT_MS + " ms: "
                       + busiest(spread) + " (an even spread is " + CALLERS / 20 + ")");
}
```
```python ex=guards1
#@borrow work
#@borrow generator

CROWD = 10_000_000                              # the crowd of rung 7
FEEDS_DAY = 24                                  # feed loads of a user in a day
STORES = 8                                      # stores that a feed load calls at once
ONE = 1_000_000_000                             # the number 1, as parts per billion
SLOW = 10_000_000                               # a call is slow 1 time in 100
HANG_MS = 30_000                                # a wait with no deadline: 30 seconds
DEADLINE_MS = 100                               # the deadline
CALLERS = 1000                                  # callers that fail at the same moment
WAIT_MS = 100                                   # their wait before a retry, on average


def all_quick(slow, calls):                     # chance that all the calls are quick
    quick = ONE
    for i in range(calls):
        quick = (quick * (ONE - slow) + ONE // 2) // ONE    # one more call, rounded
    return quick


def hundredths(ppb):                            # parts per billion, as hundredths of 1%
    return (ppb + 50_000) // 100_000


def two_places(h):                              # 773 becomes 7.73
    return f"{h // 100}.{h % 100:02d}"


def tenths(t):                                  # tenths as text: 576 becomes 57.6
    return f"{t // 10}.{t % 10}"


def round_div(a, b):                            # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def calls_at_peak(percent):                     # calls a second that reach one store
    return round_div(CROWD * FEEDS_DAY * PEAK * percent, 100 * DAY)


def busiest(slots):                             # the most calls in one slot
    return max(slots)


def held(label, rate, ms):                      # workers held: rate times wait
    print(f"  {label:<34}{two_places(rate * ms // 100):>8}")


def calls(label, percent):
    print(f"  {label:<36}{calls_at_peak(percent):>7}")


print(f"a feed load calls {STORES} stores, each slow 1 time in 100:")
for n in (1, 2, 4, 8, 16):
    h = hundredths(ONE - all_quick(SLOW, n))
    print(f"  {n:2d} stores: {two_places(h)} percent of the loads are slow")
slow8 = ONE - all_quick(SLOW, STORES)
print(f"  with {STORES} stores one load in {round_div(ONE, slow8)} is slow")
print()

users = users_for(app_ms(), 1)                  # users that one program server carries
rate = 10 * users * FEEDS_DAY * PEAK // DAY     # feed loads a second, in tenths
print(f"one program server at the peak: {tenths(rate)} feed loads a second")
print("workers held while the store behind them is:")
held(f"healthy, a call takes {FEED_MS} ms", rate, FEED_MS)
held(f"hung, the caller waits {HANG_MS} ms", rate, HANG_MS)
held(f"hung, the deadline is {DEADLINE_MS} ms", rate, DEADLINE_MS)
print()

print("a store stops answering at the peak; calls a second that reach it:")
calls("one try", 100)
calls("three tries, one layer", 300)
calls("three tries at each of two layers", 900)
calls("three tries, budget of 10 percent", 110)
print()

lost = SLOW * SLOW // ONE                       # both tries slow: 1 time in 10,000
missing = ONE - all_quick(lost, STORES)
print(f"with one retry a call is lost with chance "
      f"{two_places(hundredths(lost))} percent")
print(f"a load of {STORES} calls misses a part with chance "
      f"{two_places(hundredths(missing))} percent, "
      f"one load in {round_div(ONE, missing)}")
print()

fixed = [0] * 20                                # retries in each slot of 10 ms
spread = [0] * 20
for c in range(CALLERS):
    fixed[WAIT_MS // 10] += 1                   # everyone waits the same time
    spread[int(next_fraction() * 2 * WAIT_MS) // 10] += 1   # a random wait, 0 to 200
print(f"{CALLERS} callers failed together and retry; busiest slot of 10 ms:")
print(f"  everyone waits {WAIT_MS} ms: {busiest(fixed)}")
print(f"  a random wait of 0 to {2 * WAIT_MS} ms: {busiest(spread)}"
      f" (an even spread is {CALLERS // 20})")
```

Read the output from the top. **A feed load that waits for 8 stores is slow 7.73% of the time**, nearly one load in 13, though each store is slow only 1 time in 100. Each store adds nearly a point: 1.00 with one, 3.94 with four, 14.85 with sixteen (Law 7). This is the common part of a partial failure, and it is there when nothing is wrong.

The second block is the **spread**. A program server at the peak gets 57.6 feed loads a second. While the store behind them is healthy a call takes 12 ms and the loads hold 0.69 workers at a time, less than one. When the store hangs and the caller waits 30 seconds, every feed load holds a worker for the whole wait, and **1,728 workers** are needed (57.6 × 30), far more than a server has: it runs out of workers long before the 30 seconds are over, and then the requests that have nothing to do with the store are refused as well. With a deadline of 100 ms the same hung store holds **5.76 workers**. The wait is 300 times shorter and the workers are 300 times fewer, which is Law 3 in its simplest form.

In symbols: workers held = rate × wait. 57.6 × 0.012 = 0.69, 57.6 × 30 = 1,728, 57.6 × 0.1 = 5.76. 30 ÷ 0.1 = 300.

The third block counts the **retries at the worst moment**. At the peak 8,333 feed loads a second reach a store, one call each. If the store stops answering and every caller tries 3 times in one layer, **25,000** calls a second reach it, and with 3 tries at each of 2 layers **75,000**, nine times the original: the part that is ill gets the most load. A retry budget of 10 percent holds the calls to **9,167**, 1.1 times the original.

The fourth block is the good side of a retry. If a call is slow 1 time in 100, and slow calls are independent, a retry is slow again 1 time in 100 of those, so a call is lost only with chance 0.01 percent, and a load of 8 calls misses a part with chance 0.08 percent: **one load in 1,250**, against one in 13 without a retry. This holds only while slowness is independent. A sick part is slow every time, and then a retry gives it nothing but load, which is the case for the breaker.

The last block is **jitter**. 1,000 callers fail at the same moment. If all of them wait the same 100 ms, all 1,000 retries arrive in one slot of 10 ms: a wave. If each waits a random time between 0 and 200 ms, the same 100 ms on average, the retries spread over 20 slots, and the busiest slot has 71, not far from the even 50. The wave is 14 times smaller.

::: newjava
`int[][] ways = {{0, 1}, {100, 3}}` is a table written out row by row: `ways[i]` is row i, and `ways[i][0]` is the first number of that row. A `static` number that stands outside every method, such as `state` below, is shared by all the methods, so `hear` can change what `run` reads. Python needs `global state` in a function that changes such a number.
:::

The second program is a small server, run for ten seconds at about its peak. A request arrives every 4 ms, 250 a second, and every fourth one is a **feed load**: 10 ms of the program's work, and then a call to the feed store, which takes 12 ms when the store is well. The others are **light reads**: 10 ms of work and a read of 1 ms from a store that is never sick. (The walk has 240 calls a second and 57.6 feed loads; 250 and 62.5 keep the gaps a whole number of milliseconds.) The server has 40 workers. A request takes one when it arrives and holds it until the request ends, and a request that finds none free is refused at once. From 2.0 s to 8.0 s the feed store answers nothing, and a call that starts in that time is answered only when the store is well again, at 8.0 s.

The function `run` plays the ten seconds for one **way** of guarding the calls: a deadline in ms (0 for none), a number of tries, a retry budget in percent (0 for none), whether there is a breaker, and whether there are walls. With walls the first 10 workers are for feed loads and the other 30 for everything else. The breaker is the three numbers `state`, `failures` and `openUntil`, and it learns that a call has failed only when the call ends, which the arrays `endsOk` and `endsBad` keep by the millisecond. The table has a row for each way. `whole` is the feed loads answered in full, `cut` those answered without the feed, `refused` the feed loads turned away, `reads` the light reads turned away, `sick` the calls that reached the sick store, `busy` the most workers busy at once, and `slowest` the longest that a feed load held its worker, in ms.

```java ex=guards2
static final int POOL = 40;                     // workers on one program server
static final int FEED_POOL = 10;                // with walls: workers for feed loads
static final int GAP = 4;                       // a request every 4 ms: 250 a second
static final int RUN = 10_000;                  // ten seconds, in ms
static final int SICK_FROM = 2_000;             // the feed store is silent from 2.0 s
static final int SICK_TO = 8_000;               // and is well again at 8.0 s
static final int WORK = 10;                     // ms of program work in a request
static final int FEED_MS = 12;                  // a call to the feed store, if well
static final int LIGHT_MS = 1;                  // a light read
static final int FAILS = 5;                     // failures in a row that open a breaker
static final int COOLDOWN = 1_000;              // ms that a breaker stays open

static final int CLOSED = 0;                    // the three states of a breaker
static final int OPEN = 1;
static final int HALF = 2;

static final int WHOLE = 0;                     // the places in a result
static final int CUT = 1;
static final int FEEDS_REFUSED = 2;
static final int READS_REFUSED = 3;
static final int SICK = 4;
static final int BUSIEST = 5;
static final int SLOWEST = 6;

static int state = CLOSED;                      // the breaker: its state,
static int failures = 0;                        // the failures in a row,
static int openUntil = 0;                       // and when it may be tried again

static void hear(int bad, int ok, int ms) {     // calls that ended at this ms
    for (int i = 0; i < bad; i++) {
        if (state == HALF || (state == CLOSED && failures + 1 >= FAILS)) {
            state = OPEN;                       // a failed test, or too many failures
            failures = 0;
            openUntil = ms + COOLDOWN;
        } else if (state == CLOSED) {
            failures++;
        }
    }
    if (ok > 0 && state == HALF) {
        state = CLOSED;                         // the test call worked
    }
    if (ok > 0 && state == CLOSED) {
        failures = 0;                           // a call that worked ends the run
    }
}

static long[] run(int deadline, int tries, int budget,
                  boolean breaker, boolean walls) {
    long[] r = new long[7];                     // the result, a number for each place
    int[] freeAt = new int[POOL];               // a worker is free from this ms on
    int[] endsOk = new int[RUN + 3000];         // calls that end well, by the ms
    int[] endsBad = new int[RUN + 3000];        // calls that fail, by the ms they end
    int credit = 0;                             // retries earned: 100 pays for one
    state = CLOSED;
    failures = 0;
    openUntil = 0;

    for (int t = 0; t < RUN; t += GAP) {        // a request arrives
        for (int ms = Math.max(0, t - GAP + 1); ms <= t; ms++) {
            hear(endsBad[ms], endsOk[ms], ms);  // the breaker hears of calls that ended
        }
        boolean feed = (t / GAP) % 4 == 0;      // 1 request in 4 is a feed load
        int lo = 0;                             // the workers that it may use
        int hi = POOL;
        if (walls && feed) {
            hi = FEED_POOL;                     // feed loads use the first workers only
        } else if (walls) {
            lo = FEED_POOL;                     // everything else uses the rest
        }
        int w = -1;                             // a free worker that it may use, if any
        int busy = 0;                           // workers busy now, of all of them
        for (int i = 0; i < POOL; i++) {
            if (freeAt[i] > t) {
                busy++;
            } else if (w < 0 && i >= lo && i < hi) {
                w = i;
            }
        }
        if (w < 0) {                            // no worker is free: refuse at once
            if (feed) {
                r[FEEDS_REFUSED]++;
            } else {
                r[READS_REFUSED]++;
            }
            continue;
        }
        r[BUSIEST] = Math.max(r[BUSIEST], busy + 1);
        if (!feed) {
            freeAt[w] = t + WORK + LIGHT_MS;    // 10 ms of work, then a read of 1 ms
            continue;
        }
        int s = t + WORK;                       // the call to the feed store starts
        if (breaker && state == OPEN && s >= openUntil) {
            state = HALF;                       // cooldown over: this call is a test
        } else if (breaker && state != CLOSED) {
            r[CUT]++;                           // open: answer without the feed
            freeAt[w] = s;
            continue;
        }
        boolean ok = false;
        for (int k = 0; k < tries && !ok; k++) {
            if (k > 0 && budget > 0) {
                if (credit < 100) {
                    break;                      // the budget is spent: no more retries
                }
                credit -= 100;
            }
            if (k == 0) {
                credit += budget;               // each call earns a part of a retry
            }
            boolean sick = s >= SICK_FROM && s < SICK_TO;
            if (sick) {
                r[SICK]++;
            }
            int answer = s + FEED_MS;           // when the store would answer
            if (sick) {
                answer = SICK_TO + FEED_MS;     // a sick store answers when it is well
            }
            if (deadline == 0 || answer <= s + deadline) {
                endsOk[answer]++;
                s = answer;
                ok = true;
            } else {
                endsBad[s + deadline]++;        // the caller gives up at the deadline
                s += deadline;
            }
        }
        freeAt[w] = s;                          // the worker is held until the end
        r[SLOWEST] = Math.max(r[SLOWEST], s - t);
        if (ok) {
            r[WHOLE]++;
        } else {
            r[CUT]++;
        }
    }
    return r;
}

public static void main(String[] args) {
    String[] names = {"no guard", "deadline 100 ms", "deadline, 3 tries",
        "deadline, 3 tries, budget", "deadline, breaker", "wall, no deadline",
        "deadline 800 ms", "deadline 800 ms, wall"};
    int[][] ways = {                            // deadline, tries, budget, ...
        {0, 1, 0, 0, 0}, {100, 1, 0, 0, 0}, {100, 3, 0, 0, 0}, {100, 3, 10, 0, 0},
        {100, 1, 0, 1, 0}, {0, 1, 0, 0, 1}, {800, 1, 0, 0, 0}, {800, 1, 0, 0, 1}};
    System.out.printf("%-26s%6s%5s%8s%6s%6s%5s%8s%n",
        "way", "whole", "cut", "refused", "reads", "sick", "busy", "slowest");
    for (int i = 0; i < ways.length; i++) {
        int[] w = ways[i];
        long[] r = run(w[0], w[1], w[2], w[3] == 1, w[4] == 1);
        System.out.printf("%-26s%6d%5d%8d%6d%6d%5d%8d%n", names[i], r[WHOLE], r[CUT],
            r[FEEDS_REFUSED], r[READS_REFUSED], r[SICK], r[BUSIEST], r[SLOWEST]);
    }
}
```
```python ex=guards2
POOL = 40                                       # workers on one program server
FEED_POOL = 10                                  # with walls: the workers for feed loads
GAP = 4                                         # a request every 4 ms: 250 a second
RUN = 10_000                                    # ten seconds, in ms
SICK_FROM = 2_000                               # the feed store is silent from 2.0 s
SICK_TO = 8_000                                 # and is well again at 8.0 s
WORK = 10                                       # ms of program work in a request
FEED_MS = 12                                    # a call to the feed store, if well
LIGHT_MS = 1                                    # a light read
FAILS = 5                                       # failures in a row that open a breaker
COOLDOWN = 1_000                                # ms that a breaker stays open

CLOSED, OPEN, HALF = 0, 1, 2                    # the three states of a breaker
WHOLE, CUT, FEEDS_REFUSED, READS_REFUSED, SICK, BUSIEST, SLOWEST = range(7)  # a result

state = CLOSED                                  # the breaker: its state,
failures = 0                                    # the failures in a row,
open_until = 0                                  # and when it may be tried again


def hear(bad, ok, ms):                          # calls that ended at this ms
    global state, failures, open_until
    for i in range(bad):
        if state == HALF or (state == CLOSED and failures + 1 >= FAILS):
            state = OPEN                        # a failed test, or too many failures
            failures = 0
            open_until = ms + COOLDOWN
        elif state == CLOSED:
            failures += 1
    if ok > 0 and state == HALF:
        state = CLOSED                          # the test call worked
    if ok > 0 and state == CLOSED:
        failures = 0                            # a call that worked ends the run


def run(deadline, tries, budget, breaker, walls):
    global state, failures, open_until
    r = [0] * 7                                 # the result, a number for each place
    free_at = [0] * POOL                        # a worker is free from this ms on
    ends_ok = [0] * (RUN + 3000)                # calls that end well, by the ms
    ends_bad = [0] * (RUN + 3000)               # calls that fail, by the ms they end
    credit = 0                                  # retries earned: 100 pays for one
    state, failures, open_until = CLOSED, 0, 0

    for t in range(0, RUN, GAP):                # a request arrives
        for ms in range(max(0, t - GAP + 1), t + 1):
            hear(ends_bad[ms], ends_ok[ms], ms) # the breaker hears of calls that ended
        feed = (t // GAP) % 4 == 0              # 1 request in 4 is a feed load
        lo, hi = 0, POOL                        # the workers that it may use
        if walls and feed:
            hi = FEED_POOL                      # feed loads use the first workers only
        elif walls:
            lo = FEED_POOL                      # everything else uses the rest
        w = -1                                  # a free worker that it may use, if any
        busy = 0                                # workers busy now, of all of them
        for i in range(POOL):
            if free_at[i] > t:
                busy += 1
            elif w < 0 and lo <= i < hi:
                w = i
        if w < 0:                               # no worker is free: refuse at once
            if feed:
                r[FEEDS_REFUSED] += 1
            else:
                r[READS_REFUSED] += 1
            continue
        r[BUSIEST] = max(r[BUSIEST], busy + 1)
        if not feed:
            free_at[w] = t + WORK + LIGHT_MS    # 10 ms of work, then a read of 1 ms
            continue
        s = t + WORK                            # the call to the feed store starts
        if breaker and state == OPEN and s >= open_until:
            state = HALF                        # cooldown over: this call is a test
        elif breaker and state != CLOSED:
            r[CUT] += 1                         # open: answer without the feed, at once
            free_at[w] = s
            continue
        ok = False
        for k in range(tries):
            if ok:
                break
            if k > 0 and budget > 0:
                if credit < 100:
                    break                       # the budget is spent: no more retries
                credit -= 100
            if k == 0:
                credit += budget                # each call earns a part of a retry
            sick = SICK_FROM <= s < SICK_TO
            if sick:
                r[SICK] += 1
            answer = s + FEED_MS                # when the store would answer
            if sick:
                answer = SICK_TO + FEED_MS      # a sick store answers when it is well
            if deadline == 0 or answer <= s + deadline:
                ends_ok[answer] += 1
                s, ok = answer, True
            else:
                ends_bad[s + deadline] += 1     # the caller gives up at the deadline
                s += deadline
        free_at[w] = s                          # the worker is held until the end
        r[SLOWEST] = max(r[SLOWEST], s - t)
        if ok:
            r[WHOLE] += 1
        else:
            r[CUT] += 1
    return r


WAYS = [("no guard", 0, 1, 0, False, False),    # name, deadline, tries, budget,
        ("deadline 100 ms", 100, 1, 0, False, False),   # breaker, walls
        ("deadline, 3 tries", 100, 3, 0, False, False),
        ("deadline, 3 tries, budget", 100, 3, 10, False, False),
        ("deadline, breaker", 100, 1, 0, True, False),
        ("wall, no deadline", 0, 1, 0, False, True),
        ("deadline 800 ms", 800, 1, 0, False, False),
        ("deadline 800 ms, wall", 800, 1, 0, False, True)]
print(f"{'way':<26}{'whole':>6}{'cut':>5}{'refused':>8}{'reads':>6}"
      f"{'sick':>6}{'busy':>5}{'slowest':>8}")
for name, deadline, tries, budget, breaker, walls in WAYS:
    r = run(deadline, tries, budget, breaker, walls)
    print(f"{name:<26}{r[WHOLE]:6d}{r[CUT]:5d}{r[FEEDS_REFUSED]:8d}"
          f"{r[READS_REFUSED]:6d}{r[SICK]:6d}{r[BUSIEST]:5d}{r[SLOWEST]:8d}")
```

Read the table from the top. **With no guard** the feed loads that start after 2.0 s hold their workers until the store answers. They come every 16 ms, so 40 of them, 0.64 s later, hold all the workers, and for the rest of the 6 seconds nothing can be served: 336 feed loads and **1,013 light reads**, more than half of the 1,875, are refused, though the reads never touch the sick store. The store was sent only 40 calls, because the server had stopped before it could send more, and the slowest feed load held its worker for 6,012 ms.

**With a deadline of 100 ms** a feed load that meets the sick store gives up after 100 ms and is answered without the feed. It holds its worker for 110 ms, which is 62.5 × 0.11 = 6.9 workers at a time on average (Law 3) and 10 at the busiest, so nothing is refused, the reads are untouched, and the slowest feed load takes 110 ms and not 6,012. The price is the 369 feed loads that are cut: 375 feed loads started a call in the 6 seconds, and 6 of them started less than 100 ms before the store came back and were answered in full.

**Three tries** hold each cut load for 310 ms, three times as long, so the busiest moment is 22 workers and not 10, and the sick store is sent **1,106 calls** and not 375. The retries do not help here, because the store is sick the whole time and every try fails: 357 loads are cut, 12 fewer than before, only because a retry made just before the store came back finds it well. A retry earns its keep when a call was unlucky, as in the sums of the first program, and not when a part is sick. **A budget of 10 percent** keeps the extra calls to about a tenth of all calls, the healthy ones included: 424 calls, 49 more than the 375 first tries, and 17 workers at the busiest.

**A breaker** opens after 5 failures in a row. By then 11 calls have been sent, because a call takes 100 ms to fail and a new one starts every 16 ms. From then on only its test calls reach the sick store, 5 of them, about one a second. In all, the sick store is sent **16 calls**, not 375. A feed load that meets the open breaker is answered at once and holds its worker for 10 ms, so the busiest moment is 10 workers and the slowest load 110 ms, as with the deadline alone. The price is in the `cut` column, 419, which is 50 more than the 369 of the deadline row. The store was well again at 8.0 s, but the breaker stays open until its next test, up to a second later, and the feed loads in between were answered without the feed that they could have had.

@@fig breaker | The three states of a circuit breaker. It is closed while calls go through. Five failures in a row open it, and while it is open calls are refused at once. When the cooldown is over it is half open, and one call goes through as a test, which closes the breaker if it works and opens it again if it fails.

**A wall with no deadline** shows what a wall does on its own. The feed loads hang as they did in the first row, 6,012 ms, but they can hold only the 10 workers of their pool: 366 feed loads are refused, and **no light read** is. The busiest moment is 13 workers, the 10 of the feed pool and a few for reads. The wall keeps the damage inside the pool: the feed loads are no better off, and everything else is untouched.

The last two rows show why the guards come together. A deadline is a guess, and **a deadline of 800 ms** is a bad one: a cut feed load holds its worker for 810 ms, and 62.5 × 0.81 = 50.6 workers are needed, more than the 40 there are. The pool fills again, and 91 feed loads and **273 reads** are refused. **Add the wall** and the reads are safe again, with none refused: the feed loads still suffer, 296 of them refused, but the damage stays in their pool, and the wall does not depend on guessing the deadline right.

In symbols: workers held = rate × time held, with 62.5 feed loads a second. 62.5 × 0.11 = 6.9, 62.5 × 0.31 = 19.4, 62.5 × 0.81 = 50.6. 40 ÷ 62.5 = 0.64 s. 375 − 6 = 369, and 419 − 369 = 50.
::: logic
**Which laws say so.** Law 9: with 211 machines something fails every 4.74 days, and most failures are partial, so a guard is not for a rare day: it is used all the time. Law 7: a request that waits for 8 calls is slow whenever one of them is, 1 − 0.99⁸ = 7.73%, so the slow call is a common case and the design must not wait for it for ever. Law 3: the workers held are the rate times the wait, 57.6 × 30 = 1,728 with no deadline and 57.6 × 0.1 = 5.76 with one, so it is the wait that must be cut, and a pool that is full is the sign of a wait that is too long. Law 10: when a deadline passes the caller cannot tell a lost call from a late one, so a deadline is a guess and whatever follows must be safe to repeat; Law 15 gives the means, an identity for each operation. Law 4: a line with no bound has a wait with no bound, so a server that is full refuses at once and does not queue. And a plain piece of arithmetic: tries multiply across layers, 3 × 3 = 9, so a retry is made in one layer and capped at a share of the calls. **Bound every wait, repeat only what is safe to repeat and only a little, stop calling a part that is sick, give each part workers of its own, and turn work away at a limit: then a part that fails costs the answers that needed it, and no more.**
:::

::: breaks
**When the answer changes.** (1) *Calls are slow one at a time, 1 time in 100.* The 7.73% and the 0.08% count calls that are slow independently. A sick part makes all its calls slow together, a retry meets the same trouble, and the chance that a load is left without that part is near 1 for as long as the part is sick: that case is what the breaker is for. (2) *The deadline is 100 ms.* It comes from measuring healthy calls. Too short, and healthy calls are cut off and retried, which adds load; too long, and workers are held: a deadline of 800 ms fills a pool of 40, since 62.5 × 0.81 = 50.6 workers are needed. (3) *A retry is harmless.* Only if the operation is safe to repeat (Law 15): a read is, a keyed insert is, a payment with no identity is not. (4) *The part can be left out.* A feed without its counts can be shown, a payment without its ledger cannot. Where there is no fallback, a breaker that opens turns a slow answer into a sure error. (5) *A wall is free.* A wall reserves workers: with a deadline of 400 ms the shared pool of 40 holds, and a wall of 10 refuses 226 feed loads (try it below). With few parts a deadline and a limit at the door do most of the work. (6) *The sick part is somebody else's.* A server that is itself overloaded is slow for every request, and walls do nothing for that: the limit at the door, and capacity added before the peak, are what protect it. (7) *Silence stays ambiguous.* A deadline that passes does not say whether the work was done, so a retry may do it twice, and a caller may report a failure for work that was done. The next rung takes this on.
:::

::: try
**A longer deadline, a different wall.** In the first program change `DEADLINE_MS` to `400`: a hung store holds 23.04 workers of a server, and not 5.76. In the second program change the `800` to `400` in the last two rows of the table of ways, and in their names: the shared pool of 40 now holds, with at most 28 workers busy and nothing refused, but the wall refuses 226 feed loads, because the 10 workers that it keeps are fewer than the 25.6 that the feed loads need. A wall is a reservation, and one that is too small is a limit of its own. Put them back, and in the first program change `SLOW` to `1_000_000`, one call in a thousand: with 8 stores 0.80% of the feed loads are slow, and not 7.73%.
:::

::: later
**Where this comes back.** The guards turn a sick part into a few workers and a few cut answers, and they do not say what happened. When a deadline passes the caller does not know whether the work was done (Law 10), and the same doubt reaches the parts that must agree. A machine fails about once in 1,000 days in the walk, so with 33 shards some shard has to change its primary every 1,000 ÷ 33 = 30.3 days, and a standby that takes over because its primary was only slow leaves two machines that both accept writes: two histories of the same rows. Rung 9 makes the parts agree on who leads, even when machines and the network misbehave.
:::

::: keep
**Keep:** when a request calls other parts, **guard every call**. Put a **deadline** above the slow end of healthy calls, because the workers held are the rate times the wait: a hung store holds 57.6 × 30 = 1,728 workers of a program server with no deadline and 5.76 with one of 100 ms. **Retry in one layer only**, after a random wait, with a budget, since tries multiply across layers (3 × 3 = 9) and a budget of 10% holds the calls to a sick part to about 1.1 times; a retry needs an operation that is safe to repeat. A **breaker** that opens after 5 failures in a row stops the calls to a part that is sick, for a cooldown, and the answer is made without it: the sick store was sent 16 calls and not 375. A **pool of workers for each part** keeps a sick part from using all the workers, and a **limit at the door** turns work away at once, background first, when the server is full. A feed load that calls 8 stores is slow 7.73% of the time when each is slow 1%. **Derive:** the chance that a load is slow, 1 − (1 − p)ⁿ; the workers held, rate times wait; the calls to a sick part, loads times tries per layer to the power of the layers. **Watch:** every setting is a guess (a deadline of 800 ms fills the pool of 40), answers that are partial, walls that are too small, and the doubt that a deadline leaves, which comes next.
:::

```python ex=guards-check hidden
import heapq
import math
from collections import Counter
from fractions import Fraction
from itertools import product

#@borrow generator

# the chance that a load of n calls is slow, by two routes: the formula, and every pattern
p = Fraction(1, 100)


def by_formula(n):
    return 1 - (1 - p) ** n


def by_patterns(n):                             # every pattern of slow (1) and quick (0) calls
    total = Fraction(0)
    for pattern in product((0, 1), repeat=n):
        if sum(pattern) > 0:
            chance = Fraction(1)
            for slow in pattern:
                chance *= p if slow else 1 - p
            total += chance
    return total


def half_up(x):                                 # to the nearest whole, halves up
    return int(x + Fraction(1, 2))


ok = all(by_formula(n) == by_patterns(n) for n in range(1, 11))
chances = [half_up(by_formula(n) * 10000) for n in (1, 2, 4, 8, 16)]
ok = ok and chances == [100, 199, 394, 773, 1485]
ok = ok and round(float((1 - p) ** 8), 4) == 0.9227 and round(float(by_formula(8)), 4) == 0.0773
ok = ok and round(1 / float(by_formula(8))) == 13 and round(float(by_formula(8)), 7) == 0.0772553
one_in_1000 = 1 - (1 - Fraction(1, 1000)) ** 8                  # the try-it: one call in a thousand
ok = ok and round(float(one_in_1000), 6) == 0.007972 and half_up(one_in_1000 * 10000) == 80

# the walk's numbers: users of a program machine, feed loads a second, workers held
users = Fraction(4 * 1000 * 60 * 86400, 100 * 3 * 1000)     # 4 cores, 60% busy, peak 3, 1,000 ms a user-day
rate = users * 24 * 3 / 86400
ok = ok and users == 69_120 and rate == Fraction(288, 5) and float(rate) == 57.6
ok = ok and users * 100 * 3 / 86400 == 240          # calls a second of a program machine at the peak
held = [float(rate * Fraction(ms, 1000)) for ms in (12, 30_000, 100, 400)]
ok = ok and [round(h, 4) for h in held] == [0.6912, 1728.0, 5.76, 23.04]
ok = ok and [int(rate * 10 * ms / 100) for ms in (12, 30_000, 100)] == [69, 172_800, 576]   # as the program counts, in hundredths
ok = ok and Fraction(30_000, 100) == 300 and held[1] / held[2] == 300

# the calls that reach a store that has stopped answering
loads = Fraction(10 ** 7 * 24 * 3, 86400)       # feed loads a second at the peak: 8,333.33
ok = ok and [half_up(loads * m) for m in (1, 3, 9, Fraction(11, 10))] == [8333, 25000, 75000, 9167]

# one retry: both tries must be slow
lost = p * p
missing = 1 - (1 - lost) ** 8
ok = ok and lost == Fraction(1, 10_000) and half_up(lost * 10000) == 1 and half_up(missing * 10000) == 8
ok = ok and round(float(missing), 7) == 0.0007997 and round(1 / float(missing)) == 1250

# a wave of retries, counted again with a Counter
slots = Counter(int(next_fraction() * 200) // 10 for _ in range(1000))
ok = ok and sum(slots.values()) == 1000 and len(slots) == 20 and max(slots.values()) == 71
ok = ok and Counter([100 // 10] * 1000).most_common(1)[0][1] == 1000 and 1000 // 71 == 14


def simulate(deadline, tries, budget, breaker, walls):
    """The ten seconds again, by another route: events in a heap, workers counted by pool."""
    events = []                                 # (ms, kind, pool): 0 a call fails, 1 works, 2 frees a worker
    size = {'feeds': 10, 'rest': 30, 'all': 40}
    busy = {'feeds': 0, 'rest': 0, 'all': 0}
    br = {'state': 'closed', 'failures': 0, 'until': 0}
    out = Counter()
    credit = 0

    def settle(upto):                           # everything that happened up to this ms, in order
        while events and events[0][0] <= upto:
            ms, kind, pool = heapq.heappop(events)
            if kind == 2:
                busy[pool] -= 1
            elif kind == 0:
                if br['state'] == 'half' or (br['state'] == 'closed' and br['failures'] == 4):
                    br.update(state='open', failures=0, until=ms + 1000)
                elif br['state'] == 'closed':
                    br['failures'] += 1
            else:
                if br['state'] == 'half':
                    br['state'] = 'closed'
                if br['state'] == 'closed':
                    br['failures'] = 0

    for n in range(2500):                       # request n arrives at 4n ms
        t = 4 * n
        settle(t)
        feed = n % 4 == 0
        pool = 'all'
        if walls:
            pool = 'feeds' if feed else 'rest'
        if busy[pool] >= size[pool]:
            out['feeds_refused' if feed else 'reads_refused'] += 1
            continue
        busy[pool] += 1
        out['busiest'] = max(out['busiest'], busy['all'] if not walls else busy['feeds'] + busy['rest'])
        if not feed:
            heapq.heappush(events, (t + 11, 2, pool))
            continue
        s = t + 10
        if breaker and br['state'] == 'open' and s >= br['until']:
            br['state'] = 'half'
        elif breaker and br['state'] != 'closed':
            out['cut'] += 1
            heapq.heappush(events, (s, 2, pool))
            continue
        worked = False
        for k in range(tries):
            if worked:
                break
            if k > 0 and budget > 0:
                if credit < 100:
                    break
                credit -= 100
            if k == 0:
                credit += budget
            sick = 2000 <= s < 8000
            out['sick'] += sick
            answer = 8012 if sick else s + 12
            if deadline == 0 or answer <= s + deadline:
                heapq.heappush(events, (answer, 1, ''))
                s, worked = answer, True
            else:
                heapq.heappush(events, (s + deadline, 0, ''))
                s += deadline
        heapq.heappush(events, (s, 2, pool))
        out['slowest'] = max(out['slowest'], s - t)
        out['whole' if worked else 'cut'] += 1
    return tuple(out[k] for k in ('whole', 'cut', 'feeds_refused', 'reads_refused', 'sick', 'busiest', 'slowest'))


ways = [(0, 1, 0, False, False), (100, 1, 0, False, False), (100, 3, 0, False, False),
        (100, 3, 10, False, False), (100, 1, 0, True, False), (0, 1, 0, False, True),
        (800, 1, 0, False, False), (800, 1, 0, False, True)]
table = [simulate(*way) for way in ways]
ok = ok and table == [
    (289, 0, 336, 1013, 40, 40, 6012),
    (256, 369, 0, 0, 375, 10, 110),
    (268, 357, 0, 0, 1106, 22, 310),
    (257, 368, 0, 0, 424, 17, 310),
    (206, 419, 0, 0, 16, 10, 110),
    (259, 0, 366, 0, 10, 13, 6012),
    (286, 248, 91, 273, 284, 40, 810),
    (259, 70, 296, 0, 80, 13, 810)]
ok = ok and simulate(400, 1, 0, False, False) == (274, 351, 0, 0, 375, 28, 410)
ok = ok and simulate(400, 1, 0, False, True) == (259, 140, 226, 0, 150, 13, 410)

# some of the table by counting, with no simulation
feeds = [n for n in range(2500) if n % 4 == 0]
started = [n for n in feeds if 2000 <= 4 * n + 10 < 8000]       # calls that start while the store is sick
caught = [n for n in started if 8012 <= 4 * n + 10 + 100]       # the store is back within the deadline
ok = ok and len(feeds) == 625 and len(started) == 375 and len(caught) == 6
ok = ok and len(started) - len(caught) == table[1][1] == 369 and 625 - 369 == table[1][0] == 256
rescued = [n for n in started if 7712 <= 4 * n + 10 < 7912]    # a second or third try finds the store back
ok = ok and len(rescued) == 12 and 375 - 357 == len(caught) + len(rescued) == 18
ok = ok and table[4][1] - table[1][1] == 50 and table[3][4] - 375 == 49 and table[2][1] == 369 - 12
ok = ok and 2500 * 3 // 4 == 1875 and round(1013 / 1875, 3) == 0.54 and 40 * 16 == 640
ok = ok and table[0][6] == 8012 - 2000 and table[1][6] == 100 + 10 and table[2][6] == 3 * 100 + 10
rate_here = Fraction(1000, 4) / 4               # feed loads a second in the simulation
ok = ok and rate_here == Fraction(125, 2) and Fraction(40) / rate_here == Fraction(16, 25)
ok = ok and [rate_here * Fraction(ms, 1000) for ms in (110, 310, 810, 410)] == [Fraction(55, 8), Fraction(155, 8), Fraction(405, 8), Fraction(205, 8)]
ok = ok and [round(float(x), 1) for x in (Fraction(55, 8), Fraction(155, 8), Fraction(405, 8), Fraction(205, 8))] == [6.9, 19.4, 50.6, 25.6]
ok = ok and rate_here * Fraction(810, 1000) > 40 > rate_here * Fraction(410, 1000) > 10

# the numbers carried over from rungs 6 and 7
ok = ok and 145 + 2 * 33 == 211 and round(1000 / 211, 3) == 4.739 and round(1000 / 33, 2) == 30.3
print('OK' if ok else 'WRONG')
```


::: answer
**(a) 7.73 in 100, (b) 1,728 workers, (c) 75,000 calls a second.** (a) A feed load is quick only if all 8 calls are: 0.99⁸ = 0.9227, so it is slow with chance 1 − 0.9227 = 0.0773, nearly one load in 13, though every store is quick 99 times in 100. (b) The workers held are the rate times the wait: 57.6 feed loads a second × 30 s = 1,728 workers, far more than a server has, so the server has run out of workers before the half minute is over; with a deadline of 100 ms it is 57.6 × 0.1 = 5.76. A guess near 58 has used the rate and forgotten the wait. (c) Each layer multiplies the calls by its tries: 3 × 3 = 9, and 9 × 8,333.3 = 75,000 a second, against 8,333 with one try, 25,000 with 3 tries in one layer, and 9,167 with a retry budget of 10%.

In symbols: 1 − 0.99⁸ = 0.0773. 57.6 × 30 = 1,728. 57.6 × 0.1 = 5.76. 8,333.3 × 3² = 75,000.
:::

@@block 9 agree "Agree on one history" AR-08 "Give each shard three copies that vote: one leader at a time, its right a lease with a number that rises, and a command done only when a majority holds it; keep a change across stores whole. A failover then costs about one lease, and two histories cannot form." needs=ax:normal,ax:silence,ax:clocks,ax:order,ax:quorums,ax:partition,ax:idempotent

::: guess title="A leader that fell asleep"
Rung 8 ended with a caller that cannot tell whether its work was done (Law 10). The same doubt reaches a question that every shard must answer: who leads? Each of the 33 shards has a primary, a machine that fails once in 1,000 days, as in the walk. A standby that hears nothing from its primary cannot tell a dead machine from a slow one.

(a) How many days pass, on average, between two changes of leader somewhere among the 33 shards? <span class="blank">&nbsp;</span><br>
(b) A leader holds a lease of 10 seconds and then sleeps for a random time, 5 seconds on average, as in the random gaps of Law 3: short sleeps are common and long ones rare. In how many of 100 sleeps does the lease run out before the leader wakes? <span class="blank">&nbsp;</span><br>
(c) Each shard now keeps three copies, and not a primary with a standby. With the 145 program servers, how many machines is that, and how many days pass between failures? <span class="blank">&nbsp;</span>
:::

**What it is.** Rung 8 made every call safe to give up on, and it left one question open: who leads? A shard has a primary, the one machine that takes its writes, and the walk says that a machine fails once in 1,000 days. With 33 shards some primary fails every 1,000 ÷ 33 = 30.3 days, about 12 times a year, so a change of leader is routine and the rule for it must be right. It is hard because of Law 10: when the standby hears nothing, the primary may be dead, or slow, or cut off from the standby alone. If the standby takes over and the old primary was only slow, **two machines accept writes**, and the same rows have two histories that nobody can merge. The question "who leads?" must have one answer even when machines and the network misbehave.

The design keeps its shape, and each shard becomes a group of copies that run by four rules, which the picture marks with the numbers 1 to 4.

*Three copies, one in each zone* (1). A pair gains nothing from a vote. A majority of 2 is 2, so a pair with one machine down has no majority and stops: it survives no failure at all. Three copies need a majority of 2 and survive one failure, and five need 3 and survive two. Four copies need 3 and survive one, no better than three, and they can split 2 and 2 so that nobody leads. So a shard has three copies, one in each zone (rung 5), and the third copy is what lets it go on when a machine or a whole zone is lost.

*A vote, once in each term* (2). The copies choose a leader by majority. A **term** is a numbered round of the vote, and a copy votes at most once in a term. By Law 13 two majorities of one group share a copy, so two candidates cannot both win the same term. A copy that hears nothing from the leader for a timeout starts a new term and asks for votes. When the group is split only the side that still holds a majority can elect a leader, and the smaller side waits (Law 14).

*A lease and a number that rises* (3). A vote chooses a leader, and it does not stop the old one. A leader that only paused wakes up still believing that it leads: a long pause cannot be felt from the inside, and the clocks of other machines are not its own (Law 11). So leadership is a **lease**, a right to lead that runs out unless it is renewed, and the leader stops when its own clock says that the lease is over. A lease alone is a hint, because a leader can check it, pause, and write after it has run out. So each new lease comes with a **number** that is one higher than the last, every write carries it, and the store keeps the highest number it has seen and refuses any lower one. No design can promise that there is exactly one leader at every instant. This one promises that the old leader's writes are refused.

*A log, and a majority to finish a command* (4). The leader gives each command the next place in a **log** and sends it to the others, and a command is **done when a majority of the copies hold it**. Only then does the leader tell the client. The copies that apply the same commands in the same order end equal (Law 12), and the log is that order. A new leader may come only from a copy that holds every command that was done: a copy refuses to vote for a candidate whose log is behind its own. This is Law 13 once more. A done command is on a majority, the voters of the next election are a majority, so one voter at least holds the command, and it refuses a candidate that lacks it.

The shard map and the record of who leads are small and critical, and live in such a group of their own. Where any copy must accept a write there is another way, with no leader: three copies, a write waits for 2 and a read asks 2, and 2 + 2 > 3 means that a read meets the latest write (Law 13). It gives up one order for all the writes.

*Changes across stores.* Some changes touch two shards. A user's handle must be unique, so it is kept in the user's row and in an index cut by handle, and the two live on different shards. There are three ways to keep such a change whole. **Two-phase commit** asks every store to prepare and hold its locks, and then decides: all of them change or none. If the one that decides dies between the two phases, the stores that said yes wait with their locks held. A **saga** does the steps one by one and undoes the earlier ones if a later one fails. Every step and every undo must be safe to repeat (Law 15), and a step that cannot be undone goes last. An **outbox** writes the message about a change beside the data, in one local transaction, and a relay sends it at least once, so the receiver must be safe to run twice. Or avoid the change across stores, and choose keys so that what changes together lives together.

@@fig arch agree | Rung 9. A shard of three copies, one in each zone (1). Each copy votes once in a term (2). The leader holds a lease with a number that rises, and the copies refuse an older number (3), so the old leader that woke up is refused. A command is done when two of the three hold it (4).

**What it buys.** *One history.* Two leaders cannot win the same term, the writes of an old leader are refused, and a command that was told to the client as done is on a majority and is not lost when the leader changes (the programs below). *A shard that goes on.* Lose any one of the three copies, and the shard takes writes again as soon as it has a leader: at once if a follower was lost, after a failover if the leader was. *A cheap failover.* A new leader may write once the old lease has run out, 10 s here, and each failover then uses 0.317% of the 3,153.6 seconds a year that 99.99% allows.

**What it costs.** *A third copy of everything.* The walk has 244 machines, and something fails every 4.10 days, against 211 machines and 4.74 days: more machines, and more failures to repair. *A round trip for every write.* A command is done only when a majority holds it, so a write waits for a round trip to the leader's faster follower. *Writes stop without a majority.* With two of three copies lost no majority is left, and the shard refuses writes: that is the price of one history (Law 14). *A lease is a trade.* A longer lease makes a second leader rarer and costs more on each failover. *Rules that are easy to get wrong.* They are small, and a mistake shows only under failure, so they belong in a database or a coordination service that others have tested, and a team should not write its own.

In symbols: a majority of n voters is ⌊n ÷ 2⌋ + 1, and the group survives n − (⌊n ÷ 2⌋ + 1) failures: 3 voters survive 1, and 5 survive 2. Two majorities of n voters share at least 2 × (⌊n ÷ 2⌋ + 1) − n of them, which is 1 for n = 3 and for n = 5. A change of leader somewhere comes every 1,000 ÷ 33 = 30.3 days. 145 + 33 × 3 = 244 machines, and 1,000 ÷ 244 = 4.10 days. A lease of T seconds uses T ÷ 3,153.6 of the year's allowance for being down, where 3,153.6 = 365 × 86,400 × 0.0001. When sleeps are random with an average m, a sleep is longer than T with chance e^(−T ÷ m): e^(−10 ÷ 5) = e^(−2) = 0.135.

::: newjava
`String.format("%0" + places + "d", n)` is the `%02d` of the last rung with the number of places chosen when the program runs: with `places` 3 the format is `%03d`, and 7 becomes `007`. `!check || number >= highest` reads "no check, or the number is high enough"; Python writes `not check or number >= highest`.
:::

The first program does the sums. It gives the days between changes of leader, the voters against the failures they survive, and the machines. It then counts what a lease costs against the year's allowance of being down, and runs 100,000 random sleeps of a leader, counting those that outlast the lease and what a store does with the write of the old leader that wakes, with a check of its number and without one. The last block puts numbers on keeping a change across stores whole. It borrows the generator of Law 3, and its arithmetic is in whole numbers, as in rung 8: a chance is counted in parts per billion, and a share of a percent in hundredths or thousandths.

```java ex=agree1
//@borrow generator

static final long SHARDS = 33;                  // shards (rung 7)
static final long PROGRAMS = 145;               // program servers (rung 7)
static final long DAYS_EACH = 1000;             // a machine fails once in 1000 days
static final long YEAR_DAYS = 365;
static final long DOWN_PARTS = 10_000;          // 99.99% up: down 1 part in 10000
static final long[] LEASES = {10, 30};          // seconds
static final int PAUSES = 100_000;              // random pauses of a leader
static final double MEAN_PAUSE_MS = 5_000;      // a pause lasts 5 s on average
static final long ONE = 1_000_000_000;          // a chance of 1, in parts per billion
static final long STEP_FAILS = 10_000_000;      // a step fails 1 time in 100
static final long CHANGES_DAY = 1_000_000;      // changes across two stores in a day
static final long CUT_PER_1000 = 1;             // cut off between the two writes
static final long RATE = 1000;                  // changes a second
static final long WINDOW_MS = 5;                // from the vote to the decision

static long roundDiv(long a, long b) {          // a divided by b, to the nearest whole
    return (2 * a + b) / (2 * b);
}

static String decimals(long n, int places) {    // 1234 with 2 places becomes 12.34
    long scale = 1;
    for (int i = 0; i < places; i++) {
        scale *= 10;
    }
    return (n / scale) + "." + String.format("%0" + places + "d", n % scale);
}

static boolean accepts(boolean check, long highest, long number) {
    return !check || number >= highest;         // no check, or a high enough number
}

static long allOk(int steps) {                  // all steps work, in parts per billion
    long ok = ONE;
    for (int i = 0; i < steps; i++) {
        ok = roundDiv(ok * (ONE - STEP_FAILS), ONE);
    }
    return ok;
}

static String percent(long ppb) {               // parts per billion, as percent
    return decimals(roundDiv(ppb, 100_000), 2);
}

public static void main(String[] args) {
    long every = roundDiv(10 * DAYS_EACH, SHARDS);          // tenths of a day
    System.out.println(SHARDS + " shards, a primary fails once in "
                       + DAYS_EACH + " days:");
    System.out.println("  a leader changes somewhere every " + decimals(every, 1)
                       + " days, about " + roundDiv(YEAR_DAYS * SHARDS, DAYS_EACH)
                       + " times a year");
    System.out.println();

    System.out.println("voters  majority  failures survived");
    for (int voters = 1; voters <= 7; voters++) {
        int majority = voters / 2 + 1;
        System.out.printf("%6d%10d%19d%n", voters, majority, voters - majority);
    }
    System.out.println();

    for (int copies = 2; copies <= 3; copies++) {
        long machines = PROGRAMS + SHARDS * copies;
        long days = roundDiv(100 * DAYS_EACH, machines);    // hundredths of a day
        System.out.println(PROGRAMS + " program servers + " + SHARDS
                           + " shards x " + copies + " = " + machines
                           + " machines: something fails every "
                           + decimals(days, 2) + " days");
    }
    System.out.println();

    long budget = YEAR_DAYS * 86_400 * 100 / DOWN_PARTS;    // hundredths of a second
    System.out.println("a year allows " + decimals(budget, 2)
                       + " s down (99.99 percent up); a failover waits one lease:");
    for (long lease : LEASES) {
        // both in hundredths of a second; the share in thousandths of a percent
        long share = roundDiv(lease * 100 * 100_000, budget);
        System.out.println("  lease " + lease + " s: " + decimals(share, 3)
                           + " percent of the year for one failover");
    }
    long perYear = YEAR_DAYS * 1000 / DAYS_EACH;     // failovers a year, in 1/1000
    long down = perYear * LEASES[0] * 100 / 1000;    // hundredths of a second a year
    System.out.println("  one shard fails over " + decimals(perYear, 3)
                       + " times a year: " + decimals(down, 2) + " s, "
                       + decimals(roundDiv(down * 100_000, budget), 3) + " percent");
    System.out.println();

    System.out.println("a leader pauses at random, " + (long) MEAN_PAUSE_MS / 1000
                       + " s on average; " + PAUSES + " pauses:");
    for (long lease : LEASES) {
        long number = 1;                            // the number of the current lease
        int outlasted = 0, free = 0, checked = 0;
        for (int i = 0; i < PAUSES; i++) {
            double pause = nextGap(MEAN_PAUSE_MS);  // how long the leader sleeps, in ms
            long old = number;                      // the number the sleeper holds
            if (pause > lease * 1000) {             // the lease ran out
                number++;                           // another copy leads, next number
                outlasted++;
                if (accepts(false, number, old)) {  // the sleeper wakes and writes
                    free++;                         // with its own, older, number
                }
                if (accepts(true, number, old)) {
                    checked++;
                }
            }
        }

        long share = roundDiv(outlasted * 10_000L, PAUSES);
        double chance = Math.exp(-lease * 1000 / MEAN_PAUSE_MS);    // e^(-T/m)
        long formula = (long) (chance * 10_000 + 0.5);
        System.out.println("  lease " + lease + " s: it runs out in " + outlasted
                           + " pauses (" + decimals(share, 2) + " percent; "
                           + "the formula says " + decimals(formula, 2) + ")");
        System.out.println("    the old leader then writes: " + free
                           + " land with no check, " + checked + " with the check");
    }
    System.out.println();

    System.out.println("a change across two stores, such as the handle of a user:");
    long half = CHANGES_DAY * CUT_PER_1000 / 1000;
    System.out.println("  " + CHANGES_DAY + " changes a day, " + CUT_PER_1000
                       + " in 1000 cut off between the two writes: " + half
                       + " end half done");
    System.out.println("  two-phase commit, " + RATE + " a second, " + WINDOW_MS
                       + " ms from vote to decision: " + RATE * WINDOW_MS / 1000
                       + " in doubt at any moment");

    System.out.println("  a saga whose steps each fail 1 time in 100 needs an undo:");
    for (int steps : new int[]{5, 10}) {
        System.out.printf("    %2d steps: in %s percent of the runs%n",
                          steps, percent(ONE - allOk(steps)));
    }

    System.out.println("  a step that cannot be undone, in a saga of 5:");
    String[] where = {"first", "last"};
    int[] before = {0, 4};                          // steps before it
    for (int k = 0; k < 2; k++) {
        long goesOut = allOk(before[k] + 1);        // it and the steps before it work
        long laterFails = ONE - allOk(4 - before[k]);   // then some later step fails
        long chance = roundDiv(goesOut * laterFails, ONE);
        System.out.printf("    %s: it goes out and a later step fails in "
                          + "%s percent of the runs%n", where[k], percent(chance));
    }
}
```
```python ex=agree1
import math

#@borrow generator

SHARDS = 33                                     # shards (rung 7)
PROGRAMS = 145                                  # program servers (rung 7)
DAYS_EACH = 1000                                # a machine fails once in 1000 days
YEAR_DAYS = 365
DOWN_PARTS = 10_000                             # 99.99% up: down 1 part in 10000
LEASES = (10, 30)                               # seconds
PAUSES = 100_000                                # random pauses of a leader
MEAN_PAUSE_MS = 5_000                           # a pause lasts 5 s on average
ONE = 1_000_000_000                             # a chance of 1, in parts per billion
STEP_FAILS = 10_000_000                         # a step fails 1 time in 100
CHANGES_DAY = 1_000_000                         # changes across two stores in a day
CUT_PER_1000 = 1                                # cut off between the two writes
RATE = 1000                                     # changes a second
WINDOW_MS = 5                                   # from the vote to the decision


def round_div(a, b):                            # a divided by b, to the nearest whole
    return (2 * a + b) // (2 * b)


def decimals(n, places):                        # 1234 with 2 places becomes 12.34
    return f"{n // 10 ** places}.{n % 10 ** places:0{places}d}"


def accepts(check, highest, number):
    return not check or number >= highest       # no check, or a high enough number


def all_ok(steps):                              # all steps work, in parts per billion
    ok = ONE
    for i in range(steps):
        ok = round_div(ok * (ONE - STEP_FAILS), ONE)
    return ok


def percent(ppb):                               # parts per billion, as percent
    return decimals(round_div(ppb, 100_000), 2)


every = round_div(10 * DAYS_EACH, SHARDS)       # tenths of a day
print(f"{SHARDS} shards, a primary fails once in {DAYS_EACH} days:")
print(f"  a leader changes somewhere every {decimals(every, 1)} days, "
      f"about {round_div(YEAR_DAYS * SHARDS, DAYS_EACH)} times a year")
print()

print("voters  majority  failures survived")
for voters in range(1, 8):
    majority = voters // 2 + 1
    print(f"{voters:6d}{majority:10d}{voters - majority:19d}")
print()

for copies in (2, 3):
    machines = PROGRAMS + SHARDS * copies
    days = round_div(100 * DAYS_EACH, machines)     # hundredths of a day
    print(f"{PROGRAMS} program servers + {SHARDS} shards x {copies} = "
          f"{machines} machines: something fails every {decimals(days, 2)} days")
print()

budget = YEAR_DAYS * 86_400 * 100 // DOWN_PARTS     # hundredths of a second
print(f"a year allows {decimals(budget, 2)} s down (99.99 percent up); "
      f"a failover waits one lease:")
for lease in LEASES:
    # both in hundredths of a second; the share in thousandths of a percent
    share = round_div(lease * 100 * 100_000, budget)
    print(f"  lease {lease} s: {decimals(share, 3)} percent of the year "
          f"for one failover")
per_year = YEAR_DAYS * 1000 // DAYS_EACH        # failovers a year, in 1/1000
down = per_year * LEASES[0] * 100 // 1000       # hundredths of a second a year
print(f"  one shard fails over {decimals(per_year, 3)} times a year: "
      f"{decimals(down, 2)} s, "
      f"{decimals(round_div(down * 100_000, budget), 3)} percent")
print()

print(f"a leader pauses at random, {MEAN_PAUSE_MS // 1000} s on average; "
      f"{PAUSES} pauses:")
for lease in LEASES:
    number = 1                                  # the number of the current lease
    outlasted = free = checked = 0
    for i in range(PAUSES):
        pause = next_gap(MEAN_PAUSE_MS)         # how long the leader sleeps, in ms
        old = number                            # the number the sleeper holds
        if pause > lease * 1000:                # the lease ran out
            number += 1                         # another copy leads, next number
            outlasted += 1
            free += accepts(False, number, old)     # the sleeper wakes and writes
            checked += accepts(True, number, old)   # with its own, older, number

    share = round_div(outlasted * 10_000, PAUSES)
    formula = int(math.exp(-lease * 1000 / MEAN_PAUSE_MS) * 10_000 + 0.5)   # e^(-T/m)
    print(f"  lease {lease} s: it runs out in {outlasted} pauses "
          f"({decimals(share, 2)} percent; the formula says {decimals(formula, 2)})")
    print(f"    the old leader then writes: {free} land with no check, "
          f"{checked} with the check")
print()

print("a change across two stores, such as the handle of a user:")
half = CHANGES_DAY * CUT_PER_1000 // 1000
print(f"  {CHANGES_DAY} changes a day, {CUT_PER_1000} in 1000 cut off between "
      f"the two writes: {half} end half done")
print(f"  two-phase commit, {RATE} a second, {WINDOW_MS} ms from vote to decision: "
      f"{RATE * WINDOW_MS // 1000} in doubt at any moment")

print("  a saga whose steps each fail 1 time in 100 needs an undo:")
for steps in (5, 10):
    undo = percent(ONE - all_ok(steps))
    print(f"    {steps:2d} steps: in {undo} percent of the runs")

print("  a step that cannot be undone, in a saga of 5:")
for where, before in (("first", 0), ("last", 4)):   # steps before it
    goes_out = all_ok(before + 1)               # it and the steps before it work
    later_fails = ONE - all_ok(4 - before)      # then some later step fails
    chance = round_div(goes_out * later_fails, ONE)
    print(f"    {where}: it goes out and a later step fails in "
          f"{percent(chance)} percent of the runs")
```

Read the output from the top. A change of leader comes **every 30.3 days** somewhere in the 33 shards, about 12 times a year. The table of voters shows why a shard has three copies. A majority is half the voters rounded down, plus 1, and the group survives as many failures as it has voters beyond the majority. **One voter and two voters survive no failure**, so a pair gains nothing from voting. Three survive one, and five survive two. Four survive one, no more than three, and six survive two, no more than five: **an even number of voters buys nothing**.

The third copy takes the shards from 66 machines to 99 and the whole fleet from **211 to 244**, so something fails every **4.10 days** and not every 4.74. The safety is paid for with more machines and more failures.

The year allows 3,153.60 seconds of being down at 99.99% up. A failover waits one lease before a new leader may write, so a lease of **10 s uses 0.317%** of the allowance on each failover, and a lease of 30 s uses 0.951%. One shard fails over 0.365 times a year, which with a lease of 10 s is 3.65 s a year, 0.116% of the allowance. A failover is cheap over a year, and it is still 10 seconds in which that shard takes no writes.

Then the sleeps. With sleeps that average 5 s, a lease of 10 s runs out in **13.73%** of 100,000 random sleeps. The formula e^(−2) says 13.53%, and the rest is the noise of random draws. So in nearly one sleep in seven another copy leads by the time the old one wakes. With a lease of 30 s it is 0.24%. A longer lease makes a second leader rarer, costs three times as much on each failover, and never makes a second leader impossible. Each old leader wakes up and writes with its old number. A store that does not check lets all of those writes land, **13,729** of them with a lease of 10 s, and a store that refuses a lower number lets none land. That is why the number is needed even though there is a lease.

The last block puts numbers on keeping a change across stores whole. Of a million changes a day, 1 in 1,000 is cut off between two plain writes, so **1,000 changes a day are left half done**. Two-phase commit leaves none half done and puts changes in doubt. Take a busier stream, 1,000 changes a second, with 5 ms from the vote to the decision: rate times wait gives **5 changes in doubt** at any moment (Law 3), and if the coordinator dies those 5 wait with their locks held. A saga of 5 steps that each fail 1 time in 100 needs an undo in **4.90%** of the runs, and a saga of 10 steps in 9.56%: the longer the saga, the more undoing. A step that cannot be undone, a sent email or a charged card, should come **last**. If it comes first of 5, it goes out and a later step then fails in 3.90% of the runs, and there is no taking it back; if it comes last, no step that can fail comes after it, and the chance is 0.

::: newjava
A method that must give back two numbers returns them in an array: `return new long[]{won, lost};`, and the caller reads `r[0]` and `r[1]`. Python returns `won, lost` and the caller writes `won, lost = cases(...)`. `(held >> x) & 1` reads bit x of `held`: `>>` moves all the bits x places to the right, so that bit x lands in the last place, and `& 1` keeps only that place (Law 13 counted bits with `Integer.bitCount` and `1 << n`). Java needs the brackets in `((held >> x) & 1) == 1`, because it does `==` before `&`; Python does `&` first, so `(held >> x) & 1 == 1` reads the same.
:::

The second program is about the fourth rule. A leader has just told a client that a command is done, and then it fails. The program lists every case. A case says which of the other copies had stored the command, every subset of them, each copy a bit of a number as in Law 13, and which of the survivors wins the next vote. The command is **lost** in a case when the winner does not hold it, because the log of the new leader goes on without it. There are two rules, each with two settings. The leader says *done* when it alone has stored the command, or when a majority has. A copy votes for any candidate that asks, or only for a candidate that is not behind, so that a copy that holds the command refuses a candidate that lacks it. The table runs all four ways for 3, 5 and 7 copies, and counts the cases and the lost ones. The cases are not equally likely, so the share lost is not a chance. What matters is whether a lost case exists.

```java ex=agree2
static final int[] SIZES = {3, 5, 7};           // copies in a shard
static final String[] TOLD = {"the leader has it", "a majority has it"};
static final String[] VOTES = {"any candidate", "a candidate not behind"};

static long[] cases(int copies, boolean majorityTold, boolean refuseBehind) {
    int need = copies / 2 + 1;                  // a majority of all the copies
    long won = 0, lost = 0;
    for (int held = 0; held < (1 << copies); held += 2) {   // bit 0: the leader
        int stored = 1 + Integer.bitCount(held);            // the leader holds it too
        if (majorityTold && stored < need) {
            continue;                           // the leader would not have said done
        }
        for (int x = 1; x < copies; x++) {      // copy x asks the others for votes
            boolean holds = ((held >> x) & 1) == 1;
            int votes = 1;                      // x votes for itself
            for (int v = 1; v < copies; v++) {
                if (v == x) {
                    continue;
                }
                boolean vHolds = ((held >> v) & 1) == 1;
                if (!refuseBehind || holds || !vHolds) {
                    votes++;                    // v does not refuse x
                }
            }
            if (votes >= need) {                // x wins the vote
                won++;
                if (!holds) {
                    lost++;                     // and the command is not in its log
                }
            }
        }
    }
    return new long[]{won, lost};
}

public static void main(String[] args) {
    System.out.printf("%-8s%-27s%-24s%6s%7s%n", "copies", "the leader says done when",
                      "a copy votes for", "cases", "lost");
    for (int copies : SIZES) {
        for (int way = 0; way < 4; way++) {
            long[] r = cases(copies, way % 2 == 1, way >= 2);
            System.out.printf("%-8d%-27s%-24s%6d%7d%n", copies, TOLD[way % 2],
                              VOTES[way / 2], r[0], r[1]);
        }
    }
}
```
```python ex=agree2
SIZES = (3, 5, 7)                               # copies in a shard
TOLD = ("the leader has it", "a majority has it")
VOTES = ("any candidate", "a candidate not behind")


def cases(copies, majority_told, refuse_behind):
    need = copies // 2 + 1                      # a majority of all the copies
    won = lost = 0
    for held in range(0, 1 << copies, 2):       # bit 0 is the failed leader
        stored = 1 + held.bit_count()           # the leader holds it too
        if majority_told and stored < need:
            continue                            # the leader would not have said done
        for x in range(1, copies):              # copy x asks the others for votes
            holds = (held >> x) & 1 == 1
            votes = 1                           # x votes for itself
            for v in range(1, copies):
                if v == x:
                    continue
                v_holds = (held >> v) & 1 == 1
                if not refuse_behind or holds or not v_holds:
                    votes += 1                  # v does not refuse x
            if votes >= need:                   # x wins the vote
                won += 1
                if not holds:
                    lost += 1                   # and the command is not in its log
    return won, lost


print(f"{'copies':<8}{'the leader says done when':<27}{'a copy votes for':<24}"
      f"{'cases':>6}{'lost':>7}")
for copies in SIZES:
    for way in range(4):
        won, lost = cases(copies, way % 2 == 1, way >= 2)
        print(f"{copies:<8}{TOLD[way % 2]:<27}{VOTES[way // 2]:<24}{won:6d}{lost:7d}")
```

Read the table by copies. Take 3 copies, with the leader saying *done* as soon as it holds the command itself. There are **8 cases**: the other two copies may hold the command in 4 ways (neither, one, the other, or both), and either of the two may win the vote. In **4 of the 8** the winner lacks the command, and it is lost. Let the leader say *done* only when a majority holds the command, and 3 of the 4 ways are left, since one of the other two must hold it: **6 cases and 2 lost**, the cases in which the copy that lacks the command wins, because any copy votes for any candidate. Keep the early *done* and let a copy refuse a candidate that is behind: 6 cases and 2 lost again, but now they are the cases in which no other copy holds the command, and no vote can find a command that sits only on the machine that failed. **With both rules there are 4 cases and none is lost.**

The rows for 5 and 7 copies say the same at a larger size. Each rule alone still loses commands: 16 of 44 cases and 16 of 48 with 5 copies, 96 of 252 and 96 of 288 with 7. The two together lose none: 28 cases with 5 copies and 156 with 7.

Why both rules lose none is Law 13 again, in a few lines. Let n be the number of copies and m = ⌊n ÷ 2⌋ + 1 the size of a majority. A done command is held by at least m copies: the leader, which has failed, and at least m − 1 of the survivors. A candidate that lacks the command is refused by those m − 1, so it can get votes only from the survivors that do not hold it, itself included, which are at most (n − 1) − (m − 1) = n − m. That is fewer than m, because 2m is more than n. So a candidate that lacks the command never wins. With 5 copies m = 3, and a candidate without the command can collect at most 5 − 3 = 2 votes where it needs 3.

In symbols: n copies, a majority m = ⌊n ÷ 2⌋ + 1. Survivors that hold a done command: at least m − 1. Votes for a candidate that lacks it: at most (n − 1) − (m − 1) = n − m, and n − m < m since 2m > n. For n = 5: 5 − 3 = 2 < 3.

::: logic
**Which laws say so.** Law 9: with 33 shards a leader changes every 30.3 days, so the rules for a change of leader are used all the time. Law 10: when a standby hears nothing it cannot tell a dead primary from a slow one, so taking over is a guess, and the design makes the guess harmless. Law 11: a lease is measured by the holder's own elapsed time, since the clocks of different machines do not agree, and its number is a counter that rises and not a time. Law 12: copies that apply the same commands in the same order end equal, and the log is that order. Law 13: two majorities of one group share a copy, so a term has one leader, and a command that was done survives a change of leader. Law 14: in a split only the side with a majority goes on, and the price of one history is that a shard with two of its three copies lost stops taking writes. Law 15: a step of a saga and its undo must each be safe to repeat, because the message that starts them may arrive twice. **Vote by majority, once in a term. Make the right to lead a lease with a number that rises, and have the store refuse a lower one. Call a command done when a majority holds it, and let a copy that holds it refuse a candidate that lacks it. Then a shard has one history, and a change of leader costs about one lease.**
:::

::: breaks
**When the answer changes.** (1) *An even number of voters.* Four copies can split 2 and 2 so that nobody has the 3 that they need, and they survive one failure, as three do. (2) *Two of three copies are lost.* No majority is left, and the shard stops taking writes (Law 14). The design chooses to refuse and stay consistent. (3) *The store cannot check the number.* With a plain file share, or a service that you do not control, the lease is only a hint: the old leader can check it, pause, and write after it has run out. (4) *A number made from a clock.* It can repeat or go backwards when clocks differ (Law 11), so the number must be a counter that goes up by one for each new lease. (5) *A leader that is slow and not dead.* Followers that time out start elections, and while one runs no write is taken. A timeout that is too short starts needless elections, and one that is too long leaves the shard without a leader for longer. (6) *The coordinator of a two-phase commit dies between the phases.* Every store that said yes waits, in doubt, with its locks held. (7) *An undo that is not safe to repeat.* A saga whose undo refunds twice when it runs twice is worse than no saga, and a step that cannot be undone must come last. (8) *One order costs more than it is worth.* A leader is one path for all the writes of its shard. Where the state is small and a short outage is fine, one machine with backups is simpler. Where any copy must accept writes, a quorum with no leader is the other way, and it gives up one order for all the writes.
:::

::: try
**A longer lease, a smaller majority.** In the first program change the `30` in `LEASES` to `20`: a lease of 20 s runs out in 1.78% of the sleeps, where the formula says e^(−4) = 1.83%, and a failover costs 0.634% of the year's allowance, twice the 0.317% of 10 s. A longer lease makes a second leader rarer and a failover dearer. Put it back. In the second program change `stored < need` to `stored < 2`, so that the leader says *done* when two copies hold the command, whatever the size of the group. With 3 copies nothing changes, since a majority of 3 is 2. With 5 copies the last row, which lost nothing, now loses 12 of 44 cases, and with 7 copies 90 of 282: two copies are not a majority of 5, and a candidate that lacks the command can still win. The majority is not a detail.
:::

::: later
**Where this comes back.** Every shard now has one history, and every call is guarded. What is left is the **blast radius**, the share of the users that one fault reaches, and here it is all of them. All 33 shards run one release and share one set of pools, so one bad release, one poison request or one noisy customer reaches every user at once. Copies do not help: every copy runs the same code, so a bad release is on all of them together. Rung 10 builds the whole stack in cells, each complete and with a size limit of its own, and sends a release to one cell at a time, so that one bad release reaches one cell and not everyone.
:::

::: keep
**Keep:** when a shard must have one history, give it **three copies, one in each zone**, because a pair cannot survive a failure and four are no better than three. **Vote once in a term**: two majorities share a copy, so a term has one leader. Make the right to lead a **lease** with a **number that rises**, and let the store refuse a lower number, because a leader that slept cannot know that it was replaced: a lease of 10 s runs out in about 13.7% of random sleeps that average 5 s. Call a command **done when a majority holds it**, and let a copy that holds it refuse a candidate that lacks it: then no done command is lost, in every case listed for 3, 5 and 7 copies. Keep a change across stores whole with a **two-phase commit** (locks held, and a coordinator that may die), a **saga** (steps and undos that are safe to repeat, the step that cannot be undone last) or an **outbox** (the message written beside the data, sent at least once). **Derive:** the majority ⌊n ÷ 2⌋ + 1 and the failures survived, n minus it; the overlap 2m − n; a change of leader every 1,000 ÷ 33 = 30.3 days; the cost of a lease, its seconds over 3,153.6; the chance that a sleep outlasts a lease, e^(−lease ÷ mean). **Watch:** the lost majority, the store that cannot check numbers, and the coordinator that dies between two phases.
:::

```python ex=agree-check hidden
import itertools
import math
from fractions import Fraction
from math import comb

#@borrow generator


def half_up(x):                                 # round to the nearest whole, halves up
    return int(x + Fraction(1, 2))


def text(n, places):                            # 1234 with 2 places becomes 12.34
    return f"{n // 10 ** places}.{n % 10 ** places:0{places}d}"


ok = True

# a change of leader somewhere: 33 primaries, each failing once in 1,000 days
rate = 33 * Fraction(1, 1000)                   # failures of some primary, a day
every = 1 / rate
a_year = 365 * rate
ok = ok and every == Fraction(1000, 33) and text(half_up(every * 10), 1) == "30.3"
ok = ok and a_year == Fraction(12045, 1000) and half_up(a_year) == 12

# majorities by counting: the smallest group such that two groups of it always share a copy
table = []
for n in range(1, 8):
    m = next(k for k in range(1, n + 1)
             if all(set(a) & set(b) for a in itertools.combinations(range(n), k)
                    for b in itertools.combinations(range(n), k)))
    table.append((n, m, n - m))
ok = ok and table == [(1, 1, 0), (2, 2, 0), (3, 2, 1), (4, 3, 1), (5, 3, 2), (6, 4, 2), (7, 4, 3)]
ok = ok and all(m == n // 2 + 1 for n, m, _ in table)
ok = ok and [2 * m - n for n, m, _ in table if n in (3, 5)] == [1, 1]

# machines, and the days between failures
machines = [145 + 33 * copies for copies in (2, 3)]
ok = ok and machines == [211, 244] and 33 * 2 == 66 and 33 * 3 == 99
days = [Fraction(1000, m) for m in machines]
ok = ok and [half_up(d * 1000) for d in days] == [4739, 4098]
ok = ok and [text(half_up(d * 100), 2) for d in days] == ["4.74", "4.10"]

# the lease against the year's allowance for being down
allowed = Fraction(365 * 86400) * Fraction(1, 10_000)
ok = ok and allowed == Fraction(31536, 10)
shares = [Fraction(lease) / allowed for lease in (10, 30)]
ok = ok and [f"{100 * float(s):.3f}" for s in shares] == ["0.317", "0.951"]
ok = ok and shares[1] == 3 * shares[0]
per_year = 365 * Fraction(1, 1000)              # failovers of one shard in a year
down = per_year * 10                            # seconds a year, with a lease of 10 s
ok = ok and per_year == Fraction(365, 1000) and down == Fraction(365, 100)
ok = ok and f"{100 * float(down / allowed):.3f}" == "0.116"
ok = ok and f"{100 * float(Fraction(20) / allowed):.3f}" == "0.634"      # the try-it

# random pauses, counted against a threshold on the draw and not by computing the gap
draws = [next_fraction() for _ in range(200_000)]
s = 12345                                       # the generator again, from its constants
for i in range(200_000):
    s = (s * 25214903917 + 11) % (1 << 48)
ok = ok and state == s                          # exactly 200,000 draws were made


def count_longer(lease, mean, part):            # pauses longer than the lease, in one 100,000
    threshold = 1 - math.exp(-lease / mean)     # a gap is longer than the lease above this
    return sum(1 for u in part if u > threshold)


first, second = draws[:100_000], draws[100_000:]
ok = ok and len(first) == len(second) == 100_000
counts = [count_longer(10, 5, first), count_longer(30, 5, second)]
ok = ok and counts == [13729, 241]
ok = ok and count_longer(20, 5, second) == 1781                           # the try-it
ok = ok and [f"{c / 1000:.2f}" for c in counts] == ["13.73", "0.24"]
ok = ok and f"{1781 / 1000:.3f}" == "1.781"
ok = ok and [f"{100 * math.exp(-lease / 5):.2f}" for lease in (10, 30)] == ["13.53", "0.25"]
ok = ok and f"{100 * math.exp(-20 / 5):.2f}" == "1.83"                    # the try-it
ok = ok and round(math.exp(-2), 6) == 0.135335 and round(math.exp(-6), 6) == 0.002479
ok = ok and Fraction(1, 8) < math.exp(-2) < Fraction(1, 7)
ok = ok and 0.13 < counts[0] / 100_000 < 1 / 7
for c, lease in zip(counts, (10, 30)):
    p = math.exp(-lease / 5)
    sigma = math.sqrt(100_000 * p * (1 - p))
    ok = ok and abs(c - 100_000 * p) < 4 * sigma         # near what the formula says


def store(check, numbers):                      # a store that may refuse a lower number
    highest, kept = 0, []
    for n in numbers:
        if not check or n >= highest:
            kept.append(n)
            highest = max(highest, n)
    return kept


ok = ok and store(True, [41, 42, 41, 42, 41]) == [41, 42, 42]
ok = ok and store(False, [41, 42, 41, 42, 41]) == [41, 42, 41, 42, 41]

# a change across two stores
ok = ok and Fraction(1_000_000, 1000) == 1000 and 1000 * Fraction(5, 1000) == 5


def all_work(n):                                # all n steps work, each 99 times in 100
    return Fraction(99, 100) ** n


def weights(n):                                 # every pattern of n steps, and its chance
    for pattern in itertools.product((True, False), repeat=n):
        weight = Fraction(1)
        for works in pattern:
            weight *= Fraction(99, 100) if works else Fraction(1, 100)
        yield pattern, weight


for n in range(0, 11):
    every_pattern = list(weights(n))
    ok = ok and len(every_pattern) == 2 ** n and sum(w for _, w in every_pattern) == 1
    ok = ok and sum(w for p, w in every_pattern if all(p)) == all_work(n)
    ok = ok and sum(w for p, w in every_pattern if not all(p)) == 1 - all_work(n)
ok = ok and [f"{100 * float(1 - all_work(n)):.2f}" for n in (5, 10)] == ["4.90", "9.56"]
goes_out_first = all_work(1) * (1 - all_work(4))     # first of 5: it goes out, a later step fails
goes_out_last = all_work(5) * (1 - all_work(0))      # last of 5: no later step is left to fail
ok = ok and f"{100 * float(goes_out_first):.2f}" == "3.90" and goes_out_last == 0


# the lost commands, by counting how many survivors hold the command
def closed(n, told, refuse_behind):
    s = n - 1                                   # survivors
    need = n // 2 + 1
    won = lost = 0
    for k in range(s + 1):                      # k survivors hold the command
        if 1 + k < told:
            continue                            # the leader would not have said done
        if refuse_behind:
            lacking_wins = s - k >= need        # it gets votes only from those without it
        else:
            lacking_wins = s >= need            # every survivor votes for any candidate
        won += comb(s, k) * (k + (s - k if lacking_wins else 0))     # holders always win
        lost += comb(s, k) * (s - k if lacking_wins else 0)
    return won, lost


expected = {3: [(8, 4), (6, 2), (6, 2), (4, 0)],
            5: [(64, 32), (44, 16), (48, 16), (28, 0)],
            7: [(384, 192), (252, 96), (288, 96), (156, 0)]}
for n in (3, 5, 7):
    told = (1, n // 2 + 1, 1, n // 2 + 1)       # alone, or a majority
    ways = [closed(n, told[way], way >= 2) for way in range(4)]
    ok = ok and ways == expected[n]
# why both rules lose none: a candidate without the command gets at most n - m votes
for n in range(3, 12):
    m = next(k for k in range(1, n + 1) if 2 * k > n)   # two groups of m always share a copy
    ok = ok and m == n // 2 + 1 and (n - 1) - (m - 1) == n - m < m
    ok = ok and closed(n, m, True)[1] == 0
m5 = 5 // 2 + 1
ok = ok and m5 == 3 and 5 - m5 == 2 < m5
# the try-it: told "done" when two copies hold it, whatever the size of the group
ok = ok and [closed(n, 2, True) for n in (3, 5, 7)] == [(4, 0), (44, 12), (282, 90)]
print('OK' if ok else 'WRONG')
```

::: answer
**(a) 30.3 days, (b) about 13.5 in 100, (c) 244 machines and 4.10 days.** (a) A primary fails once in 1,000 days and there are 33 of them, so a change of leader comes every 1,000 ÷ 33 = 30.3 days, about 12 times a year. A change of leader is routine. (b) When sleeps are random with an average of 5 s, the chance of a sleep longer than 10 s is e^(−10 ÷ 5) = e^(−2) = 0.135, between one in eight and one in seven. The program counts 13.73% in 100,000 random sleeps. A guess of 5 in 100 or less trusts a lease of twice the average sleep to be safe. It is not safe, and that is why the store must check the number as well. (c) 145 program servers and 33 shards of 3 copies make 145 + 99 = 244 machines. Something fails every 1,000 ÷ 244 = 4.10 days, against 4.74 with 211 machines.

In symbols: 1,000 ÷ 33 = 30.3. e^(−10 ÷ 5) = 0.135. 145 + 33 × 3 = 244, and 1,000 ÷ 244 = 4.10.
:::
