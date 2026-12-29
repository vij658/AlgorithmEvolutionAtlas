<!-- V5 · 2026-12-29 12:41 CST -->
@@color orange

@@axiom 7 fanout "Fan out to many, and the slowest one decides" Q07 "A request that waits for n calls is slow whenever any one call is slow, so a rare slow call becomes a common slow request."

::: guess title="The slow one decides"
A page is built from 100 calls to 100 different servers, all sent at the same moment, and the page waits for every one of them. Each call takes about 10 milliseconds, except that 1 call in 100 stalls for a full second. What share of page loads take more than a second?

(a) about 1 in 100<br>
(b) about 10 in 100<br>
(c) about 63 in 100<br>
(d) nearly all of them<br>
Write a, b, c or d: <span class="blank">&nbsp;</span>
:::

**What it is.** A **fan-out** is a request that splits into n calls, sends them all at once, and waits for all of them before it answers: a search that asks 100 index servers, a page built from 100 small services. The request is done when the *slowest* call is done. It is slow if *any* call is slow.

In symbols: let p be the chance that one call is slow. The request is fast only if all n calls are fast, and that chance is (1 − p)ⁿ. So the chance that the request is slow = 1 − (1 − p)ⁿ. For p = 0.01 and n = 100: 1 − 0.99¹⁰⁰ = 0.634.

@@fig fanout 6 | A request that sends six calls at once is done only when the slowest call is. One slow call among the six is enough to make the whole request slow.

This is Law 5 again, with time in place of uptime. Every call has to be fast, so the chances of being fast multiply, and the product shrinks as n grows.

How many calls turn "rare" into "usual"? Half of the requests are slow when (1 − p)ⁿ = ½.

In symbols: n = ln 2 ÷ (−ln(1 − p)), which is about 0.69 ÷ p. For p = 1% that is about 69 calls.

The first program prints the exact chance for three kinds of call and four sizes of fan-out.

```java ex=fan1
double[] slow = {0.001, 0.01, 0.05};                // chance that one call is slow
int[] calls = {1, 10, 100, 1000};
System.out.println("requests that are slow (%), when a request waits for n calls");
System.out.println("slow call %       n=1      n=10     n=100    n=1000"
                   + "    half slow at n");
for (double p : slow) {
    System.out.printf("%11.1f", 100 * p);
    for (int n : calls) {
        double requestSlow = 1 - Math.pow(1 - p, n);    // fast only if all n are fast
        System.out.printf("%10.3f", 100 * requestSlow);
    }
    System.out.printf("%18.1f%n", Math.log(0.5) / Math.log(1 - p));
}
```
```python ex=fan1
import math

print("requests that are slow (%), when a request waits for n calls")
print("slow call %       n=1      n=10     n=100    n=1000"
      "    half slow at n")
for p in [0.001, 0.01, 0.05]:                       # chance that one call is slow
    row = f"{100 * p:11.1f}"
    for n in [1, 10, 100, 1000]:
        request_slow = 1 - (1 - p) ** n             # fast only if all n are fast
        row += f"{100 * request_slow:10.3f}"
    row += f"{math.log(0.5) / math.log(1 - p):18.1f}"
    print(row)
```

The answer to the guess is in the middle row, n=100 column: **63.4%**. Calls that stall only 1% of the time give pages that are slow 63 times in 100, so the typical page, the one at the median, is a slow one. Read along the rows: with 1000 calls even a stall rate of 0.1% slows 63% of the requests. The last column gives the size of fan-out at which half of all requests are slow: 693, 69 and 14 calls.

There is a rule for working backwards. To keep the share of slow requests down to P with n calls, each call may be slow only about P ÷ n of the time.

In symbols: p ≈ P ÷ n. To keep slow requests down to 1 in 100 with 100 calls, each call may be slow 1 time in 10,000. That is a demand on the 99.99th percentile of one call, not on its 99th.

The second program builds the page. A call takes 10 ms on average (a random wait, as in Law 3), and 1 call in 100 stalls for an extra second. A request sends n calls and takes as long as the slowest. The program runs 10,000 requests for each n. The right half of the table adds a cure that you can guess from Law 6, a pair instead of a single call: when a call has not answered after 50 ms, the same call goes to a second server, and whichever answer comes first is used. Now a call is slow only if *both* servers stall.

::: newjava
`double[] b = a.clone()` makes a copy of the array `a` that you can change without touching `a`; Python writes `sorted(a)` for a sorted copy. `(long) requests * n` turns the number into a `long` first, so that a big product does not overflow an `int`. A `static` method is a function that belongs to the program, and `double[] times` is a parameter that is an array of decimal numbers.
:::

```java ex=fan2
import java.util.Arrays;

//@borrow generator

static double callTime() {                          // one call, in milliseconds
    double t = nextGap(10);                         // usually quick: 10 ms on average
    if (nextFraction() < 0.01) {
        t += 1000;                                  // but 1 call in 100 stalls a second
    }
    return t;
}

static double median(double[] times) {
    double[] sorted = times.clone();
    Arrays.sort(sorted);
    return sorted[sorted.length / 2];
}

static double share(double[] times) {               // percent of requests over a second
    int slow = 0;
    for (double t : times) {
        if (t > 1000) {
            slow++;
        }
    }
    return 100.0 * slow / times.length;
}

public static void main(String[] args) {
    int requests = 10000;
    double wait = 50;                               // backup after 50 ms of silence
    System.out.println("        no backup                    backup after 50 ms");
    System.out.println("calls  median ms  over 1 s  formula  median ms  over 1 s"
                       + "  extra calls");
    for (int n : new int[]{1, 10, 100}) {
        double[] plain = new double[requests];      // the time of each request
        double[] backed = new double[requests];
        long extra = 0;                             // backup calls sent
        for (int r = 0; r < requests; r++) {
            for (int c = 0; c < n; c++) {
                double first = callTime();
                double second = callTime();         // used only if a backup is sent
                double best = first;
                if (first > wait) {
                    extra++;
                    best = Math.min(first, wait + second);
                }
                plain[r] = Math.max(plain[r], first);   // wait for the slowest call
                backed[r] = Math.max(backed[r], best);
            }
        }
        double formula = 100 * (1 - Math.pow(0.99, n));
        System.out.printf("%5d%11.1f%10.2f%9.2f%11.1f%10.2f%13.2f%n", n,
                          median(plain), share(plain), formula, median(backed),
                          share(backed), 100.0 * extra / ((long) requests * n));
    }
}
```
```python ex=fan2
import math

#@borrow generator


def call_time():                                    # one call, in milliseconds
    t = next_gap(10)                                # usually quick: 10 ms on average
    if next_fraction() < 0.01:
        t += 1000                                   # but 1 call in 100 stalls a second
    return t


def median(times):
    return sorted(times)[len(times) // 2]


def share(times):                                   # percent of requests over a second
    return 100 * sum(1 for t in times if t > 1000) / len(times)


requests = 10000
wait = 50                                           # backup after 50 ms of silence
print("        no backup                    backup after 50 ms")
print("calls  median ms  over 1 s  formula  median ms  over 1 s  extra calls")
for n in [1, 10, 100]:
    plain = [0.0] * requests                        # the time of each request
    backed = [0.0] * requests
    extra = 0                                       # backup calls sent
    for r in range(requests):
        for c in range(n):
            first = call_time()
            second = call_time()                    # used only if a backup is sent
            best = first
            if first > wait:
                extra += 1
                best = min(first, wait + second)
            plain[r] = max(plain[r], first)         # wait for the slowest call
            backed[r] = max(backed[r], best)
    formula = 100 * (1 - 0.99 ** n)
    print(f"{n:5d}{median(plain):11.1f}{share(plain):10.2f}{formula:9.2f}"
          f"{median(backed):11.1f}{share(backed):10.2f}"
          f"{100 * extra / (requests * n):13.2f}")
```

Read the left half first. For one call the run finds 0.97% slow, where the formula says 1.00%. For 10 calls it finds 9.5%, for 100 calls 63.0%, against 63.4% from the formula. **At 100 calls the median request takes 1003.6 ms.** The typical page is now a slow page: it waits out a stall, and the 10 ms that each call usually takes hardly matters any more. A page with no stall at all would be done in about 50 ms, the time of the slowest of 100 quick calls.

Now the right half. A request is slow only if some call is slow *and* its backup is slow too.

In symbols: the chance that a call with a backup is slow ≈ p × p, which is 0.01 × 0.01 = 0.0001, and for 100 calls 1 − 0.9999¹⁰⁰ ≈ 0.01.

**With a backup, the share of slow requests at 100 calls falls from 63.0% to 0.93%**, close to the 1% that p × p predicts, and the median falls from 1003.6 ms to 56.5 ms. At 10 calls the slow share falls from 9.5% to 0.09%, and at one call from 0.97% to 0.03%. The price is the last column. Only 1.6% to 1.7% of the calls needed a backup, because a call waits out 50 ms only when it is unusually slow. About one extra call in sixty buys a drop from 63% to 1%.

In symbols: the share of calls that need a backup = the chance that a call takes more than 50 ms = 0.99 × e<sup>−50/10</sup> + 0.01 = 0.0167.

::: story label=documented src=tail-scale
**Google's tail.** In 2013 Jeffrey Dean and Luiz André Barroso wrote up how large services at Google cope with this. Their worked example is the one of this law: a server that usually answers in 10 ms but needs a second at its 99th percentile. A request that has to collect answers from 100 such servers in parallel takes over a second 63% of the time. With 2,000 servers, each slow for only 1 request in 10,000, almost one request in five is slow. Their cure is the backup call of the second program, which they call a hedged request: wait until the first request has been outstanding longer than the 95th percentile of its usual time, then send a second copy to another server and take whichever answer arrives first. That limits the extra load to about 5%. In one benchmark a backup sent after 10 ms added about 2% more requests, and it cut the 99.9th-percentile time for reading 1,000 keys spread over 100 servers from 1,800 ms to 74 ms.
:::

::: breaks
**When the law stops applying.** (1) *Independence.* If the slow calls share a cause, such as one busy network link or a pause that hits every server at once, they come together, so fewer requests are slow than the formula says, though each slow one is worse. A backup sent to a server with the same cause does not help. (2) *A backup costs load, and it must be safe.* Near full busyness Law 4 says a little extra load makes every wait explode, so a backup is a way to use spare capacity, not a way to create it. And a call that can arrive twice must be safe to run twice, which Part 2's law on retries takes up. (3) *Not every request needs every answer.* A search can answer with what it has when a deadline passes and say that the result is partial. That is another way to cut the tail, and it asks what a late answer is worth. (4) *"Slow" needs a line.* Here it is one second. Real tails are shaped by queues, garbage collection, disks and networks, and you have to measure yours.
:::

::: try
**Change the stalls and the wait.** Make the stall chance 0.001 in `callTime` and look at n = 100: about 9.5% of the requests should be slow, as the first table says for 0.1%. Then move the backup wait from 50 ms to 20 ms. The extra calls grow from about 0.8% to 14%, and the tail hardly moves: a shorter wait costs load and buys little.
:::

::: later
**Where this comes back.** Law 8 asks what splitting the work does to the speed, where this law asked what waiting for the pieces does. Law 10 shows why a backup call can reach a server that has already done the work. Part 3 uses deadlines and partial answers when a feed load has to ask every shard, in the rungs "Split the data" and "Survive partial failure".
:::

::: keep
**Keep:** a request that waits for n calls is slow with chance 1 − (1 − p)ⁿ, which is about n × p while that is small: 63% for 100 calls that are each slow 1 time in 100. Half of the requests are slow at about n = 0.7 ÷ p. To keep the share of slow requests down to P, each call may be slow only about P ÷ n of the time. A backup after the 95th-percentile wait cuts a call's slow chance to about p², for a few percent more load. **Derive:** the table 1 − (1 − p)ⁿ; the extra load of a backup, which is the share of calls slower than the wait. **Watch:** slowness that comes together, load near full busyness, calls that are not safe to run twice.
:::

```python ex=fan-check hidden
import math

#@borrow generator

ok = True
# the table the sentences quote
def slow(p, n):
    return 1 - (1 - p) ** n
ok = ok and round(slow(0.01, 100), 3) == 0.634 and round(slow(0.001, 1000), 3) == 0.632
ok = ok and round(slow(0.001, 100), 3) == 0.095 and round(slow(0.01, 10), 3) == 0.096
ok = ok and round(slow(0.01, 1000), 4) == 1.0 and round(100000 * (1 - slow(0.01, 1000))) == 4
ok = ok and round(slow(0.05, 10), 3) == 0.401 and round(slow(0.05, 100), 3) == 0.994
# half of the requests are slow at n = ln 2 / -ln(1 - p), about 0.69 / p
ok = ok and [round(math.log(0.5) / math.log(1 - p)) for p in (0.001, 0.01, 0.05)] == [693, 69, 14]
ok = ok and round(0.693 / 0.01) == 69
# 2,000 servers, each slow 1 time in 10,000: almost one request in five
ok = ok and round(slow(0.0001, 2000), 3) == 0.181
# working backwards: 100 calls, 1 request in 100 slow, so each call may be slow 1 in 10,000
ok = ok and round(slow(0.0001, 100), 4) == 0.01 and 0.01 / 100 == 0.0001
# the backup: the chance that a call needs one, and the slow chance with one
need = 0.99 * math.exp(-50 / 10) + 0.01
ok = ok and round(100 * need, 1) == 1.7
ok = ok and round(100 * (0.99 * math.exp(-20 / 10) + 0.01), 1) == 14.4
ok = ok and round(100 * slow(0.0001, 100), 2) == 1.0
# a short run of the fan-out simulation sits near the formula
def call():
    t = next_gap(10)
    if next_fraction() < 0.01:
        t += 1000
    return t
over = 0
for r in range(3000):
    worst = 0
    for c in range(100):
        worst = max(worst, call())
    if worst > 1000:
        over += 1
ok = ok and abs(over / 3000 - slow(0.01, 100)) < 0.04
print("OK" if ok else "WRONG")
```

::: answer
**(c), about 63 in 100.** Each call stalls only 1 time in 100, but the page needs all 100 calls to be fast. The chance that none of them stalls is 0.99 multiplied by itself 100 times, which is about 0.37, so about 0.63 of the pages stall. The first table prints 63.397 for the row with 1.0 percent slow calls, in the column n=100. With 1,000 calls it prints 99.996: a rare stall has become the normal case.

In symbols: share slow = 1 − 0.99<sup>100</sup> = 1 − 0.366 = 0.634.
:::

@@axiom 8 amdahl "The part that cannot be split caps the speed-up" Q08 "If a share s of a job must be done one step after another, no number of machines can make it more than 1 ÷ s times faster."

::: guess title="The part that will not split"
A job takes 100 minutes on one machine. 95 of those minutes can be shared out perfectly among any number of machines. The other 5 minutes cannot be split at all.

(a) With 1,000 machines, how many minutes does the job take? <span class="blank">&nbsp;</span><br>
(b) With as many machines as you like, what is the least it could ever take? <span class="blank">&nbsp;</span>
:::

**What it is.** Split a job into a part that can be shared among machines and a part that cannot, the **serial** part: work that has to be done one step after another by one machine, such as reading the input, taking a lock, or combining the answers. Let s be the serial share of the work, measured on one machine. With n machines the shared part takes 1 ÷ n of its time, and the serial part still takes all of its time.

In symbols: time on n machines = T₁ × (s + (1 − s) ÷ n), so the speed-up S(n) = 1 ÷ (s + (1 − s) ÷ n). As n grows the second term goes to zero, and S never passes 1 ÷ s. For s = 0.05 and n = 1000: 1 ÷ (0.05 + 0.95 ÷ 1000) = 1 ÷ 0.05095 = 19.6, and the limit is 1 ÷ 0.05 = 20.

@@fig amdahl 1 5 25 | Speed-up against the number of machines, for jobs that are 1%, 5% and 25% serial. Each curve climbs with the dotted line at first and then flattens at one divided by its serial share: 100, 20 and 4.

The first program is the guess: the 100-minute job on 1, 10, 100, 1,000 and 100,000 machines. *Efficiency* is the speed-up divided by the number of machines: what each machine is worth, next to the first one.

```java ex=amd1
double job = 100;                                   // minutes on one machine
double serial = 5;                                  // 5 minutes of it cannot be split
int[] machines = {1, 10, 100, 1000, 100000};
System.out.println("machines   minutes   speed-up   efficiency %");
for (int n : machines) {
    double minutes = serial + (job - serial) / n;   // the rest is shared out equally
    double speedUp = job / minutes;
    System.out.printf("%8d%10.3f%11.2f%15.2f%n", n, minutes, speedUp,
                      100 * speedUp / n);
}
```
```python ex=amd1
job = 100                                           # minutes on one machine
serial = 5                                          # 5 minutes of it cannot be split
print("machines   minutes   speed-up   efficiency %")
for n in [1, 10, 100, 1000, 100000]:
    minutes = serial + (job - serial) / n           # the rest is shared out equally
    speed_up = job / minutes
    print(f"{n:8d}{minutes:10.3f}{speed_up:11.2f}{100 * speed_up / n:15.2f}")
```

The answer to the guess: **5.095 minutes with 1,000 machines, and never less than 5.** Ten machines take the job from 100 minutes to 14.5. The next ninety only get it to 5.95, and the next nine hundred shave off another 0.855 of a minute. The last column shows what that costs. With 1,000 machines each one is worth 2% of the first, and with 100,000 machines each is worth 0.02%. You pay for 1,000 machines and get the work of 19.6.

The second program prints the speed-up for jobs with different serial shares. It ends with a row for a different question: what if the job grows along with the machines? The last row assumes that 5% of the *time* on the big machine stays serial, however big the job gets.

```java ex=amd2
double[] serial = {0.001, 0.01, 0.05, 0.25};        // the share that cannot be split
int[] machines = {2, 8, 64, 1024, 1000000};
System.out.println("speed-up with n machines, when the job stays the same size");
System.out.println("serial share       n=2       n=8      n=64    n=1024 n=1000000"
                   + "   never above");
for (double s : serial) {
    System.out.printf("%11.1f%%", 100 * s);
    for (int n : machines) {
        System.out.printf("%10.2f", 1 / (s + (1 - s) / n));
    }
    System.out.printf("%14.0f%n", 1 / s);
}
System.out.println("and when the job grows with the machines "
                   + "(5% of the time is serial):");
System.out.print("            ");
for (int n : machines) {
    System.out.printf("%10.2f", n - 0.05 * (n - 1));
}
System.out.println();
```
```python ex=amd2
print("speed-up with n machines, when the job stays the same size")
print("serial share       n=2       n=8      n=64    n=1024 n=1000000"
      "   never above")
for s in [0.001, 0.01, 0.05, 0.25]:                 # the share that cannot be split
    row = f"{100 * s:11.1f}%"
    for n in [2, 8, 64, 1024, 1000000]:
        row += f"{1 / (s + (1 - s) / n):10.2f}"
    print(row + f"{1 / s:14.0f}")
print("and when the job grows with the machines (5% of the time is serial):")
row = " " * 12
for n in [2, 8, 64, 1024, 1000000]:
    row += f"{n - 0.05 * (n - 1):10.2f}"
print(row)
```

Read each row from left to right and watch it flatten against the limit in its last column. The 1% job reaches 91 with 1,024 machines and 99.99 with a million: the limit of 100 is a wall that you approach and never cross. The 25% job is nearly at its limit of 4 with only 64 machines. **The smaller the serial share, the longer the curve keeps climbing, and the more it is worth to shrink the serial part rather than add machines.** For the 5% job, cutting the serial part to 1% lifts the limit from 20 to 100, a gain that no number of machines can buy.

The last row asks a different question. If the job grows with the machines and 5% of the time stays serial, the speed-up is 972.85 with 1,024 machines: nearly every machine pays its way. That is Gustafson's reply, in the story below.

Where does your own service sit? A request that needs 18 ms of work that any server can do and 2 ms on one shared thing (a lock, a single database, one queue) is 10% serial. One server finishes a request in 20 ms and serves 50 a second, so ten servers could serve 500. The shared thing can do 1 ÷ 0.002 = 500 a second. That is exactly the load that ten servers would put on it, so an eleventh server would add nothing. It is already 80% busy at 400 a second (eight servers), and there Law 4 says a request spends 5 work times in it. **Whatever one thing must do for everybody sets the limit for everybody.**

In symbols: busy share of the shared thing = requests a second × time on it = 400 × 0.002 = 0.8, and 1 ÷ (1 − 0.8) = 5.

::: logic
**Two different questions.** *"How much faster is this one job on more machines?"* is Amdahl's question. The job stays the same size, and the serial part caps the gain, as the first rows show. *"How much more can n machines do in the same time?"* is a different question. The job grows with the machines, and if the serial part stays small, the gain keeps growing, as the last row shows. In symbols: if a share s of the time on n machines is serial, the scaled speed-up is n − s × (n − 1). For s = 0.05 and n = 1000: 1000 − 0.05 × 999 = 950.05. Serving more users is mostly the second kind of question and often scales well. Making one request faster is the first kind, and it meets the wall.
:::

**More machines can make it slower.** The sums so far were kind: they gave every machine a free start. Real machines need to be fed and their answers gathered, and that work grows with their number. Suppose each machine added costs a small extra share k of the one-machine time. That is a guess for the picture, not a measurement of any system.

In symbols: time on n machines ÷ time on one = s + (1 − s) ÷ n + k × (n − 1). The shared part falls like 1 ÷ n and the cost rises like n, and the two balance at n = √((1 − s) ÷ k). For s = 0.05 and k = 0.0001 that is √9500 ≈ 97.5.

The third program tries every n from 1 to 2,000 and keeps the best.

```java ex=amd3
static double timeOn(double s, double k, int n) {   // one machine takes 1
    return s + (1 - s) / n + k * (n - 1);
}

public static void main(String[] args) {
    double s = 0.05;                                // 5% of the work cannot be split
    double k = 0.0001;                              // each added machine costs 0.01%
    int best = 1;
    double bestTime = 1;
    for (int n = 1; n <= 2000; n++) {
        if (timeOn(s, k, n) < bestTime) {
            bestTime = timeOn(s, k, n);
            best = n;
        }
    }
    System.out.println("machines   speed-up");
    for (int n : new int[]{1, 10, 50, 100, 200, 500, 1000}) {
        System.out.printf("%8d%11.2f%n", n, 1 / timeOn(s, k, n));
    }
    System.out.printf("best of every n up to 2000: n = %d, speed-up %.2f%n",
                      best, 1 / bestTime);
    System.out.printf("the formula sqrt((1 - s) / k) gives n = %.1f%n",
                      Math.sqrt((1 - s) / k));
}
```
```python ex=amd3
import math


def time_on(s, k, n):                               # one machine takes 1
    return s + (1 - s) / n + k * (n - 1)


s = 0.05                                            # 5% of the work cannot be split
k = 0.0001                                          # each added machine costs 0.01%
best = 1
best_time = 1
for n in range(1, 2001):
    if time_on(s, k, n) < best_time:
        best_time = time_on(s, k, n)
        best = n
print("machines   speed-up")
for n in [1, 10, 50, 100, 200, 500, 1000]:
    print(f"{n:8d}{1 / time_on(s, k, n):11.2f}")
print(f"best of every n up to 2000: n = {best}, speed-up {1 / best_time:.2f}")
print(f"the formula sqrt((1 - s) / k) gives n = {math.sqrt((1 - s) / k):.1f}")
```

The speed-up climbs to **14.41 at 97 machines**, and from there it *falls*: 13.40 with 200 machines, 9.82 with 500 and 6.63 with 1,000, which is less than the 6.85 of just ten. The scan and the formula agree. The best n found by trying them all is 97, and the formula's 97.5 sits between 97 and 98, whose times are almost tied. Past the best n, more machines make the job slower, because they cost more to coordinate than they save.

**A rule for where the curve bends.** The speed-up reaches half of its limit when the shared part has shrunk to the size of the serial part: (1 − s) ÷ n = s.

In symbols: n = (1 − s) ÷ s. For s = 10% that is 9 machines, for 5% it is 19, for 1% it is 99. Past that point each doubling of the machines buys at most a third more speed, and only beyond about four and a half times that many machines does it buy less than a tenth.

::: story label=documented src=amdahl67,gustafson88
**A short argument and its reply.** In 1967 Gene Amdahl published a paper of three pages with the title *Validity of the single processor approach to achieving large scale computing capabilities*. What is now called Amdahl's law is the argument in it, and John Gustafson put it this way in 1988: when a share s of a job is serial, even an endless number of processors cannot make it more than 1 ÷ s times faster. Gustafson worked at Sandia National Laboratories, on programs for a machine with 1,024 processors, at a time when many doubted such machines were worth building. His reply was that the formula quietly assumes that the serial share does not depend on the number of processors. In practice people give a bigger machine a bigger job, and then the serial share of the job shrinks and the speed-up keeps growing with the machine. The two papers do not contradict each other. They answer the two questions of the box above.
:::

::: breaks
**When the law stops applying.** (1) *A job has many parts, not two.* In a real job each stage has its own limit, and the slowest stage caps the whole, as the shared thing capped the service above. (2) *The serial share moves with the size of the job*, which is the point of the reply above. (3) *Coordination costs* can make more machines slower, as the third program showed; the cost k there is invented, and a real one has to be measured. (4) *Serial parts hide.* A lock, a single primary database, a queue with one reader, the time to load the data, and the slowest straggler of Law 7 are all serial parts that nobody put on the plan.
:::

::: try
**Move the wall.** In the first program set `serial` to 1 so that the job is 1% serial: 1,000 machines now give a speed-up of about 91, and the limit is 100. Then in the third program set k to 0.00001 and see where the best n moves. The formula says √(0.95 ÷ 0.00001), about 308.
:::

::: later
**Where this comes back.** Part 3 meets this wall when it adds web servers in front of one database: the database is the serial part. Part 5 (optional) meets it when a model is split across many chips, where talking between the chips is the serial part.
:::

::: keep
**Keep:** the speed-up with n machines is 1 ÷ (s + (1 − s) ÷ n), and it never passes 1 ÷ s: 5% serial means never above 20 times. Half of the limit comes at n = (1 − s) ÷ s machines. Whatever one thing must do for everybody caps everybody. A bigger job on bigger machines is a different, kinder question: n − s × (n − 1). **Derive:** the minutes for any n; the best n when each machine costs k, which is √((1 − s) ÷ k). **Watch:** hidden serial parts, coordination costs that grow with n, and whether the job grows with the machines.
:::

```python ex=amd-check hidden
import math

ok = True
# the 100-minute job: 5 + 95 / n minutes
def minutes(n):
    return 5 + 95 / n
ok = ok and round(minutes(1000), 3) == 5.095 and round(minutes(10), 1) == 14.5
ok = ok and round(minutes(100), 2) == 5.95 and round(minutes(100000), 3) == 5.001
ok = ok and round(100 / minutes(1000), 1) == 19.6 and round(100 / minutes(100), 2) == 16.81
ok = ok and round(100 / minutes(1000) / 1000 * 100, 2) == 1.96
# speed-up from the formula, and the same number from the minutes
def speed(s, n):
    return 1 / (s + (1 - s) / n)
ok = ok and abs(speed(0.05, 1000) - 100 / minutes(1000)) < 1e-12
ok = ok and round(speed(0.05, 1000), 1) == 19.6 and round(1 / 0.05) == 20
ok = ok and round(speed(0.01, 1024), 1) == 91.2 and round(speed(0.001, 1024), 0) == 506
ok = ok and round(speed(0.25, 1000000), 2) == 4.0 and round(speed(0.05, 8), 2) == 5.93
# the speed-up never passes 1 / s
for s in (0.001, 0.01, 0.05, 0.25):
    for n in (2, 8, 64, 1024, 1000000, 10 ** 9):
        ok = ok and speed(s, n) < 1 / s
# half of the limit at n = (1 - s) / s
for s in (0.1, 0.05, 0.01):
    n = round((1 - s) / s)
    ok = ok and abs(speed(s, n) - 0.5 / s) < 1e-9
ok = ok and [round((1 - s) / s) for s in (0.1, 0.05, 0.01)] == [9, 19, 99]
# the scaled job: n - s (n - 1), found again as (s + n (1 - s)) / (s + (1 - s))
ok = ok and round(1000 - 0.05 * 999, 2) == 950.05
ok = ok and abs((0.05 + 1000 * 0.95) / (0.05 + 0.95) - 950.05) < 1e-9
# the shared thing in a service: 18 ms any server can do and 2 ms on one shared thing
ok = ok and 1 / 0.020 == 50 and round(1 / 0.002) == 500 and round(400 * 0.002, 1) == 0.8
ok = ok and round(1 / (1 - 0.8)) == 5 and abs(2 / 20 - 0.1) < 1e-12
# coordination cost: try every n, and compare with the formula
def t(s, k, n):
    return s + (1 - s) / n + k * (n - 1)
best = min(range(1, 2001), key=lambda n: t(0.05, 0.0001, n))
ok = ok and best == 97 and round(1 / t(0.05, 0.0001, best), 2) == 14.41
ok = ok and round(math.sqrt(0.95 / 0.0001), 1) == 97.5 and round(math.sqrt(0.95 / 0.00001)) == 308
ok = ok and [round(1 / t(0.05, 0.0001, n), 2) for n in (1, 10, 50, 100, 200, 500, 1000)] == \
    [1.0, 6.85, 13.53, 14.41, 13.4, 9.82, 6.63]
print("OK" if ok else "WRONG")
```

::: answer
**(a) About 5.1 minutes. (b) Never less than 5.** The 95 shared minutes shrink to 0.095 with 1,000 machines, but the 5 serial minutes stay. The first table prints 5.095 minutes for 1,000 machines, a speed-up of 19.63 and an efficiency of 1.96 percent: each machine is worth about 2% of the first. With 100,000 machines it prints 5.001 and a speed-up of 20.00, and nothing can pass that.

In symbols: time on n machines = 5 + 95 ÷ n. For n = 1,000: 5 + 0.095 = 5.095. As n grows, 95 ÷ n goes to 0 and the time goes to 5, so the speed-up never passes 100 ÷ 5 = 20.
:::
