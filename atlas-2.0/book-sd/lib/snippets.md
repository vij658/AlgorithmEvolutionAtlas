<!-- V3 · 2026-12-28 22:11 CST -->
@@snippet generator home=ax:little
```java
static long state = 12345;                      // the generator's one box of memory

static double nextFraction() {                  // from 0 up to (not including) 1
    state = (state * 25214903917L + 11) & 281474976710655L;   // keep the low 48 bits
    return (state >> 16) / 4294967296.0;        // the top 32 bits, as a fraction
}

static double nextGap(double mean) {            // a random wait with this average
    return -mean * Math.log(1 - nextFraction());
}
```
```python
state = 12345                                   # the generator's one box of memory


def next_fraction():                            # from 0 up to (not including) 1
    global state
    state = (state * 25214903917 + 11) % (1 << 48)    # keep the low 48 bits
    return (state >> 16) / 4294967296           # the top 32 bits, as a fraction


def next_gap(mean):                             # a random wait with this average
    return -mean * math.log(1 - next_fraction())
```

@@snippet choose home=ax:quorums
```java
static long choose(int n, int k) {              // how many groups of k from n
    if (k > n) {
        return 0;
    }
    long c = 1;
    for (int i = 1; i <= k; i++) {
        c = c * (n - k + i) / i;                // a whole number at every step
    }
    return c;
}
```
```python
def choose(n, k):                               # how many groups of k from n
    return math.comb(n, k)
```

@@snippet work home=bl:box
```java
static final long DAY = 86400;              // seconds in a day
static final long CORE_MS = 4000;           // work a machine does in 1 s: 4 cores
static final long PLAN_PERCENT = 60;        // plan the cores to be 60% busy
static final long PEAK = 3;                 // the peak is 3 times the average
static final long APP_MS = 10;              // program work in every call
static final long FEED_MS = 12;             // database work in a feed load
static final long LIGHT_MS = 1;             // database work in a light read
static final long WRITE_MS = 4;             // database work in a write

static long appMs() {                       // program work of a user in a day
    return (24 + 72 + 4) * APP_MS;          // 24 feeds, 72 light reads, 4 writes
}

static long dbMs() {                        // database work of a user in a day
    return 24 * FEED_MS + 72 * LIGHT_MS + 4 * WRITE_MS;
}

static long usersFor(long msPerUserDay, long machines) {    // users it can carry
    return machines * CORE_MS * PLAN_PERCENT * DAY / (100 * PEAK * msPerUserDay);
}
```
```python
DAY = 86400                                 # seconds in a day
CORE_MS = 4000                              # work a machine does in 1 s: 4 cores
PLAN_PERCENT = 60                           # plan the cores to be 60% busy
PEAK = 3                                    # the peak is 3 times the average
APP_MS = 10                                 # program work in every call
FEED_MS = 12                                # database work in a feed load
LIGHT_MS = 1                                # database work in a light read
WRITE_MS = 4                                # database work in a write


def app_ms():                               # program work of a user in a day
    return (24 + 72 + 4) * APP_MS           # 24 feeds, 72 light reads, 4 writes


def db_ms():                                # database work of a user in a day
    return 24 * FEED_MS + 72 * LIGHT_MS + 4 * WRITE_MS


def users_for(ms_per_user_day, machines):   # users it can carry
    return machines * CORE_MS * PLAN_PERCENT * DAY // (100 * PEAK * ms_per_user_day)
```

@@snippet disk home=bl:box
```java
static final long DISK = 800_000_000_000L;  // bytes on the disk: 800 GB
static final long PHOTO = 2_000_000;        // bytes in one photo
static final long ROWS_DAY = 1300;          // bytes of rows a user adds a day
static final long PHOTO_PERCENT = 30;       // of 100 notes, so many have a photo

static long bytesDay(long photoPercent) {   // bytes a user adds in a day
    return photoPercent * PHOTO / 100 + ROWS_DAY;       // 1 note a day
}
```
```python
DISK = 800_000_000_000                      # bytes on the disk: 800 GB
PHOTO = 2_000_000                           # bytes in one photo
ROWS_DAY = 1300                             # bytes of rows a user adds a day
PHOTO_PERCENT = 30                          # of 100 notes, so many have a photo


def bytes_day(photo_percent):               # bytes a user adds in a day
    return photo_percent * PHOTO // 100 + ROWS_DAY      # 1 note a day
```
