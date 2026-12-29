<!-- V5 · 2026-12-29 12:41 CST -->
@@color orange

@@axiom 5 series "Parts in a row multiply their uptime" Q05 "If a request needs every part, the chain is up only when all of them are, so it is weaker than its weakest part."

::: guess title="Weakest link?"
A request has to pass through five services in a row, and it needs all five. Each service is up 99.9% of the time, which is 43 minutes of downtime in a 30-day month, and they fail independently of one another. About how many minutes a month is the request path down?

(a) about 43, like one service<br>
(b) about 86, like two services<br>
(c) about 216, like five services<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A **chain** is a set of parts that a request passes through one after another: a load balancer, then a web server, then a login service, then a database. The request works only if *every* part works at that moment. **Availability** is the share of time a part works. If part 1 is up 99.9% of the time and part 2 is up 99.9% of the time, and they fail independently, the chance that both are up together is 0.999 × 0.999.

In symbols: availability of the chain = a₁ × a₂ × … × aₙ, and with n equal parts aⁿ. For example five parts at 0.999: 0.999⁵ = 0.99501. The chain is up 99.50% of the time and down 0.50%, about five times the downtime of one part.

@@fig series 5 99.9 | Five parts in a row, each up 99.9% of the time. The request works only if all five do: 0.999 five times over comes to 0.995.

::: logic
**Why multiply?** For two things that do not affect each other, the chance that both happen is the product of the two chances. If half of all days are rainy and one day in ten you miss the bus, and the two are unrelated, then one day in twenty is both. The chain follows the same rule with "up" in place of "rainy".
:::

**Nines.** People speak of availability in *nines*: 99% is two nines, 99.9% is three, 99.99% is four. Each extra nine cuts the downtime by a factor of ten. The first program prints what each one allows. A 30-day month has 43,200 minutes and a year has 525,600.

::: newjava
`Math.pow(a, n)` is a to the power n; Python writes `a ** n`. In `printf`, `%7.3f` prints a decimal number in 7 places with 3 after the point, and `%%` prints a percent sign. Python writes the same with `{x:7.3f}` inside an f-string.
:::

```java ex=series1
double minutesMonth = 30 * 24 * 60;                 // 43,200 minutes in 30 days
double minutesYear = 365 * 24 * 60;                 // 525,600 minutes in a year
double[] up = {99, 99.9, 99.99, 99.999};            // availability, in percent
System.out.println("   up %  down a month (min)   down a year (min)");
for (double a : up) {
    double down = 1 - a / 100;                      // the share of time that is lost
    System.out.printf("%7.3f%20.2f%20.2f%n", a,
                      down * minutesMonth, down * minutesYear);
}
```
```python ex=series1
minutes_month = 30 * 24 * 60                        # 43,200 minutes in 30 days
minutes_year = 365 * 24 * 60                        # 525,600 minutes in a year
print("   up %  down a month (min)   down a year (min)")
for a in [99, 99.9, 99.99, 99.999]:                 # availability, in percent
    down = 1 - a / 100                              # the share of time that is lost
    print(f"{a:7.3f}{down * minutes_month:20.2f}{down * minutes_year:20.2f}")
```

Three nines is about **43 minutes a month and 8.8 hours a year**. Four nines is 4 minutes a month and 53 minutes a year. Five nines is 26 seconds a month and 5 minutes a year. Keep those three pairs of numbers in your head, and the whole table follows. Two nines (99%) is down 7.2 hours a month and 87.6 hours a year, ten times as long as three nines.

Now the chain. The second program prints, for each uptime of one part, how many minutes a month a request path of n parts in a row is down.

```java ex=series2
double minutesMonth = 43200;
double[] up = {99, 99.9, 99.99, 99.999};
int[] length = {1, 2, 5, 10};
System.out.println("minutes down in a 30-day month, for n parts in a row");
System.out.println("part up %      n=1      n=2      n=5     n=10");
for (double a : up) {
    System.out.printf("%9.3f", a);
    for (int n : length) {
        double chain = Math.pow(a / 100, n);        // all n parts must be up: multiply
        System.out.printf("%9.2f", (1 - chain) * minutesMonth);
    }
    System.out.println();
}
```
```python ex=series2
minutes_month = 43200
print("minutes down in a 30-day month, for n parts in a row")
print("part up %      n=1      n=2      n=5     n=10")
for a in [99, 99.9, 99.99, 99.999]:
    row = f"{a:9.3f}"
    for n in [1, 2, 5, 10]:
        chain = (a / 100) ** n                      # all n parts must be up: multiply
        row += f"{(1 - chain) * minutes_month:9.2f}"
    print(row)
```

The answer to the guess is in the 99.900 row, n=5 column: **about 216 minutes, 3.6 hours**. It is not the 43 minutes of the weakest part. The parts do not take turns to fail; each one adds its own downtime, so five parts cost about five times as much. Ten parts at three nines are down about 430 minutes, 7.2 hours, which is only two nines. And it takes ten parts at *four* nines to make a chain that is as good as one part at three: the 99.990 row, n=10 column, is 43 minutes.

When failures are rare you can skip the multiplication and **just add the downtimes**: 5 × 43.2 = 216, against the exact 215.6. The shortcut works because 0.999⁵ is very close to 1 − 5 × 0.001.

In symbols: for small x, (1 − x)ⁿ ≈ 1 − n × x. So the downtime of a chain is about the sum of the downtimes of its parts. The shortcut slips when failures are not rare: ten parts at 99% add up to 4,320 minutes, and the exact figure is 4,131.

The third program checks the product rule by brute force. Each part fails 1 request in 100, so it is a 99% part, and the program sends 1,000,000 requests through each of the chains of 1, 2, 5 and 10 parts and counts the failures. A request fails if any part along its path fails.

```java ex=series3
//@borrow generator

public static void main(String[] args) {
    int requests = 1000000;
    double fails = 0.01;                            // each part fails 1 request in 100
    int[] length = {1, 2, 5, 10};
    System.out.println("parts   failed requests   run %   formula %");
    for (int n : length) {
        int failed = 0;
        for (int r = 0; r < requests; r++) {
            boolean ok = true;
            for (int part = 0; part < n; part++) {
                if (nextFraction() < fails) {       // this part failed this request
                    ok = false;
                }
            }
            if (!ok) {
                failed++;
            }
        }
        double formula = 1 - Math.pow(1 - fails, n);
        System.out.printf("%5d%18d%9.4f%12.4f%n", n, failed,
                          100.0 * failed / requests, 100 * formula);
    }
}
```
```python ex=series3
import math

#@borrow generator

requests = 1000000
fails = 0.01                                        # each part fails 1 request in 100
print("parts   failed requests   run %   formula %")
for n in [1, 2, 5, 10]:
    failed = 0
    for r in range(requests):
        ok = True
        for part in range(n):
            if next_fraction() < fails:             # this part failed this request
                ok = False
        if not ok:
            failed += 1
    formula = 1 - (1 - fails) ** n
    print(f"{n:5d}{failed:18d}{100 * failed / requests:9.4f}{100 * formula:12.4f}")
```

In every row the run lands within about 1.5% of the formula. At n = 10, 9.5 requests in 100 fail, against 1 in 100 for a single part: nearly ten times as many. The program never used the product rule, and the product rule predicted what it counted.

**The budget.** Turn the law round. Suppose the whole chain must reach 99.9%. How good must each of n parts be? Each part has to reach a, where aⁿ comes to 0.999.

In symbols: a = 0.999^(1 ÷ n), which is about 1 − 0.001 ÷ n. For n = 10: 1 − 0.001 ÷ 10 = 0.9999.

```java ex=series4
double target = 99.9;                               // the whole chain must be up 99.9%
int[] length = {1, 2, 5, 10, 20, 50};
System.out.println("parts  each part up %    each down (min a month)");
for (int n : length) {
    double each = Math.pow(target / 100, 1.0 / n);  // each to the power n gives 0.999
    System.out.printf("%5d%16.4f%27.2f%n", n, 100 * each, (1 - each) * 43200);
}
```
```python ex=series4
target = 99.9                                       # the whole chain must be up 99.9%
print("parts  each part up %    each down (min a month)")
for n in [1, 2, 5, 10, 20, 50]:
    each = (target / 100) ** (1 / n)                # each to the power n gives 0.999
    print(f"{n:5d}{100 * each:16.4f}{(1 - each) * 43200:27.2f}")
```

Read the last column. A chain that may lose 43 minutes a month, built from 10 parts, may let each part lose only 4.3. **Each part must be n times better than the chain it sits in.** That is why long chains are expensive: every extra hop has to be built to a higher standard than the whole. It is also why teams count hops. A request that touches 20 services needs each of them at 99.995% to reach 99.9% overall, and few services are that good.

::: story label=documented src=lusser-history
**Ten missiles, ten failures.** A standard textbook on reliability opens its history with this tale. In the Second World War the first ten V-1 flying bombs all failed: some blew up on the launch pad and others fell short into the English Channel, although the parts were of high quality and the work was careful. A mathematician, Robert Lusser, was called in as a consultant and quickly worked out the product rule for parts in a row. A system that needs every part works with the product of the chances that each part works, so a machine with very many parts can be unreliable even when each part is good. The textbook gives no part count and no reliability figures for the V-1, and I did not find Lusser's own report, so this box keeps the textbook's telling and its lesson, and nothing more.
:::

::: breaks
**When the law stops applying.** (1) *Independence.* Parts that share a cause (one power feed, one release, one data centre) fail together. That makes a chain look *better* than the product says, because the failures overlap instead of adding, and it ruins a pair of copies, as Law 6 shows. (2) *"Up" means "works for this request".* A part that is up but slow, or up but wrong, is down for the request that needed it; Law 7 deals with slow. (3) *Only the path counts, but all of it.* A nightly report is not on the path of a page view. The load balancer, the name lookup, the login service, the database and the certificate that must be renewed are. A forgotten part is a part with an unknown uptime. (4) *A fallback changes the shape.* If the page can be served from a stale copy when the database is down, the database is no longer a part in a row; it has a spare, which is Law 6.
:::

::: try
**Change the parts.** In the third program set `fails` to 0.05 and run it again. At n = 10 the formula says 40.1% of requests fail. Then use the add-the-downtimes shortcut to guess how many parts at 99.9% it takes before the chain drops below 90%: about 100. The exact answer is 106.
:::

::: later
**Where this comes back.** Law 6 turns the same arithmetic round: copies side by side. Law 7 is about parts that are slow instead of down. Part 3 counts the parts on the request path of a growing service, and Part 4 (planned) gives each hop of a design a budget.
:::

::: keep
**Keep:** a chain of parts that are all needed is up with the product of their uptimes: 0.999⁵ = 0.995, and ten parts at three nines make two nines. Three nines is 43 minutes a month, four nines 4, five nines 26 seconds. Rare failures simply add. **Derive:** minutes down a month = 43,200 × (1 − availability); each of n parts must lose n times less time than the whole chain may lose. **Watch:** independence (shared causes), "up" must mean "works for this request", and count every hop on the path.
:::

```python ex=series-check hidden
import math

#@borrow generator

ok = True
# the minutes in a month and a year, and the nines table the sentences quote
ok = ok and 30 * 24 * 60 == 43200 and 365 * 24 * 60 == 525600
ok = ok and round(0.001 * 43200, 1) == 43.2 and round(0.001 * 525600 / 60, 1) == 8.8
ok = ok and round(0.0001 * 43200, 1) == 4.3 and round(0.0001 * 525600, 0) == 53
ok = ok and round(0.00001 * 43200 * 60, 0) == 26 and round(0.00001 * 525600, 0) == 5
# the product law by another route: list all 32 up/down states of 5 parts and add up the
# chance of the states in which a request gets through (all five up)
a = 0.999
through = 0.0
for state in range(32):
    p = 1.0
    for part in range(5):
        p *= a if (state >> part) & 1 else 1 - a
    if state == 31:
        through += p
ok = ok and abs(through - a ** 5) < 1e-12
ok = ok and round(a ** 5, 5) == 0.99501 and round((1 - a ** 5) * 43200, 1) == 215.6
ok = ok and round((1 - a ** 5) / (1 - a), 2) == 4.99
# ten parts: two nines; ten four-nine parts are as good as one three-nine part
ok = ok and round(1 - a ** 10, 5) == 0.00996 and round((1 - a ** 10) * 43200) == 430
ok = ok and round((1 - 0.9999 ** 10) * 43200) == 43
ok = ok and round((1 - 0.99 ** 10) * 43200) == 4131 and 10 * 0.01 * 43200 == 4320
# rare failures add: 5 x 43.2 = 216
ok = ok and round(5 * 43.2, 1) == 216.0
# the budget: each of n parts must be up 0.999 to the power 1/n
ok = ok and round(100 * 0.999 ** (1 / 10), 4) == 99.99 and round(0.001 / 10, 4) == 0.0001
ok = ok and round((1 - 0.999 ** (1 / 10)) * 43200, 1) == 4.3
ok = ok and round(100 * 0.999 ** (1 / 20), 3) == 99.995
# the try box: 10 parts at 95 percent; how many 99.9 percent parts to fall below 90 percent
ok = ok and round(100 * (1 - 0.95 ** 10), 1) == 40.1
n = 1
while 0.999 ** n >= 0.9:
    n += 1
ok = ok and n == 106 and round(math.log(0.9) / math.log(0.999)) == 105
# a short run of the simulation agrees with the formula within noise
failed = 0
for r in range(20000):
    ok_request = True
    for part in range(5):
        if next_fraction() < 0.01:
            ok_request = False
    if not ok_request:
        failed += 1
ok = ok and abs(failed / 20000 - (1 - 0.99 ** 5)) < 0.005
print("OK" if ok else "WRONG")
```

::: answer
**(c), about 216 minutes**, which is 3.6 hours. The parts do not take turns to fail. Each one adds its own downtime, so five parts cost about five times as much as one, and a chain is worse than its weakest part. The second table prints 215.57 in the row for 99.900, in the column n=5. Ten parts at three nines print 430.06, over seven hours.

In symbols: 0.999<sup>5</sup> = 0.99501, so the chain is down 1 − 0.99501 = 0.00499 of a 43,200-minute month, which is 215.6 minutes.
:::

@@axiom 6 parallel "Copies side by side multiply their downtime" Q06 "If any one copy can serve the request, the group is down only when every copy is down at the same time."

::: guess title="One more copy"
One server is down 1% of the time, which is 7.2 hours in a 30-day month. You run two copies of it, or three, side by side, and a request is served as long as at least one copy is up. The copies fail independently of one another. About how long a month is the group down in each case?

(a) with two copies: <span class="blank">&nbsp;</span><br>
(b) with three copies: <span class="blank">&nbsp;</span>
:::

**What it is.** Put several **copies** of a part side by side, behind something that sends each request to a copy that is up. The request is served if *any* copy is up. The group is down only when *every* copy is down at the same moment. If one copy is down a share q of the time and the copies fail independently, the chance that all k of them are down together is q × q × … × q.

In symbols: downtime of the group = q₁ × q₂ × … × q_k, and with k equal copies qᵏ. Availability of the group = 1 − qᵏ. For example q = 0.01 and k = 2: 0.01 × 0.01 = 0.0001, so the pair is up 99.99% of the time.

@@fig parallel 3 1 | Three copies side by side, each down 1% of the time. The group is down only when all three are: 0.01 three times over comes to 0.000001.

Put Law 5 beside this one. **In a row, multiply the ups. Side by side, multiply the downs.**

::: logic
**One rule, two questions.** For independent events, the chance that all of them happen is the product of their chances. "All parts up" gives Law 5. "All copies down" gives Law 6. Only the question changes.
:::

The first program prints the downtime a month for copies that are each up 99% or 99.9%, with 1 to 4 copies. A month has 2,592,000 seconds, and a small function turns a number of seconds into words.

::: newjava
`static String human(double seconds)` is a function you write: it takes a number and hands back text. `String.format(...)` builds a text the way `printf` prints one. `%.1f` means one digit after the point and `%14s` right-aligns a text in 14 places. Python writes the same with an f-string: `f"{x:.1f}"` and `f"{text:>14}"`.
:::

```java ex=parallel1
static String human(double seconds) {
    if (seconds >= 3600) {
        return String.format("%.1f hours", seconds / 3600);
    } else if (seconds >= 60) {
        return String.format("%.1f minutes", seconds / 60);
    } else if (seconds >= 1) {
        return String.format("%.1f seconds", seconds);
    } else if (seconds >= 0.001) {
        return String.format("%.1f ms", seconds * 1000);
    }
    return "under 1 ms";
}

public static void main(String[] args) {
    double month = 30 * 24 * 3600;                  // 2,592,000 seconds in 30 days
    double[] up = {99, 99.9};                       // uptime of one copy, in percent
    System.out.println("down a month, with k copies side by side");
    System.out.println("one copy up %             k=1             k=2             k=3"
                       + "             k=4");
    for (double a : up) {
        System.out.printf("%13.1f", a);
        double q = 1 - a / 100;                     // the share of time one is down
        for (int k = 1; k <= 4; k++) {
            double group = Math.pow(q, k);          // all k down together: multiply
            System.out.printf("%16s", human(group * month));
        }
        System.out.println();
    }
}
```
```python ex=parallel1
def human(seconds):
    if seconds >= 3600:
        return f"{seconds / 3600:.1f} hours"
    elif seconds >= 60:
        return f"{seconds / 60:.1f} minutes"
    elif seconds >= 1:
        return f"{seconds:.1f} seconds"
    elif seconds >= 0.001:
        return f"{seconds * 1000:.1f} ms"
    return "under 1 ms"


month = 30 * 24 * 3600                              # 2,592,000 seconds in 30 days
print("down a month, with k copies side by side")
print("one copy up %             k=1             k=2             k=3             k=4")
for a in [99, 99.9]:                                # uptime of one copy, in percent
    row = f"{a:13.1f}"
    q = 1 - a / 100                                 # the share of time one is down
    for k in range(1, 5):
        group = q ** k                              # all k down together: multiply
        row += f"{human(group * month):>16}"
    print(row)
```

Read the 99.0 row. One copy is down 7.2 hours a month. **Two copies are down 4.3 minutes, and three are down 2.6 seconds.** That is the answer to the guess. Each copy divides the downtime by 100, because q is 0.01, and the money goes from one server to two to buy a drop from seven hours to four minutes. In the 99.9 row the third copy is already down only 2.6 milliseconds a month, and the fourth is below anything you could measure.

That looks too good, and it is, for two reasons.

**1. A shared cause sets a floor.** The sums assumed that the copies fail independently. Copies that share a power feed, a network switch, a software release or a configuration push do not: when the shared thing fails, they all fail together. Model it by splitting the failure in two. With chance s a shared cause takes every copy down. Otherwise each copy fails on its own with chance q.

In symbols: downtime of the group = s + (1 − s) × qᵏ. As k grows, qᵏ goes to zero and s stays. For s = 0.001 and q = 0.01 the group is down 1.0990% of the time with one copy, 0.10999% with two, 0.1001% with three, and never less than 0.1%.

The second program tests that with a million requests. Each request first draws whether the shared cause hits it (1 in 1000). If it does not, each of four copies is down for this request with chance 1 in 100. A group of k copies fails the request when the shared cause hit it, or when its first k copies were all down. All the groups are tried on the same requests, so the numbers can be compared.

```java ex=parallel2
//@borrow generator

public static void main(String[] args) {
    int requests = 1000000;
    double shared = 0.001;                          // shared cause: 1 request in 1000
    double down = 0.01;                             // each copy: down for 1 in 100
    int[] failed = new int[5];                      // failed[k]: a group of k copies
    int sharedHits = 0;
    for (int r = 0; r < requests; r++) {
        boolean cause = nextFraction() < shared;    // takes every copy down together
        if (cause) {
            sharedHits++;
        }
        boolean allDown = true;                     // are the first k copies all down?
        for (int k = 1; k <= 4; k++) {
            allDown = (nextFraction() < down) && allDown;
            if (cause || allDown) {
                failed[k]++;
            }
        }
    }
    System.out.println("copies   failed requests   run %   formula %");
    for (int k = 1; k <= 4; k++) {
        double formula = shared + (1 - shared) * Math.pow(down, k);
        System.out.printf("%6d%18d%9.4f%12.4f%n", k, failed[k],
                          100.0 * failed[k] / requests, 100 * formula);
    }
    System.out.println("the shared cause alone hit " + sharedHits + " requests");
}
```
```python ex=parallel2
import math

#@borrow generator

requests = 1000000
shared = 0.001                                      # shared cause: 1 request in 1000
down = 0.01                                         # each copy: down for 1 in 100
failed = [0] * 5                                    # failed[k]: a group of k copies
shared_hits = 0
for r in range(requests):
    cause = next_fraction() < shared                # takes every copy down together
    if cause:
        shared_hits += 1
    all_down = True                                 # are the first k copies all down?
    for k in range(1, 5):
        all_down = (next_fraction() < down) and all_down
        if cause or all_down:
            failed[k] += 1
print("copies   failed requests   run %   formula %")
for k in range(1, 5):
    formula = shared + (1 - shared) * down ** k
    run = 100 * failed[k] / requests
    print(f"{k:6d}{failed[k]:18d}{run:9.4f}{100 * formula:12.4f}")
print(f"the shared cause alone hit {shared_hits} requests")
```

**The second copy took the group from 1.09% down to 0.11%, a factor of ten, not a hundred. The third bought almost nothing (0.1001%) and the fourth nothing at all (0.1000%).** Every row sits on the same floor: the 1,000 requests that the shared cause hit in this run. The only cure for a floor is to cut the shared cause: copies on separate power and separate networks, in separate zones, running releases that were not all pushed at once. The story below shows a harder cure.

**2. The survivors must carry the load.** When one of k copies is down, the other k − 1 share its traffic. If each copy was busy a share ρ of the time, each survivor is busy ρ × k ÷ (k − 1). If that comes to 100% or more, the survivors drown, as Law 4 showed, and the group fails although copies remain.

In symbols: busy after a loss = ρ × k ÷ (k − 1). For k = 2 and ρ = 0.6: 0.6 × 2 ÷ 1 = 1.2, more than full. For k = 3 and ρ = 0.6: 0.6 × 3 ÷ 2 = 0.9.

The third program prints, for a few groups, how busy each copy is now and after one copy is lost, and how many work times a request spends in the system, using the 1 ÷ (1 − ρ) of Law 4. It ends with the highest busyness that keeps the survivors at 80% or less.

```java ex=parallel3
static String slow(double busy) {
    if (busy >= 1) {
        return "no end";
    }
    return String.format("%.2f", 1 / (1 - busy));   // work times in the system
}

public static void main(String[] args) {
    int[] copies = {2, 2, 3, 3, 4, 5};
    double[] busy = {0.40, 0.60, 0.60, 0.70, 0.70, 0.75};
    System.out.println("copies  busy now  busy after a loss  slowdown now"
                       + "  slowdown after");
    for (int i = 0; i < copies.length; i++) {
        int k = copies[i];
        double after = busy[i] * k / (k - 1);       // survivors share the whole load
        System.out.printf("%6d%8.0f%%%16.0f%%%14s%16s%n", k, 100 * busy[i], 100 * after,
                          slow(busy[i]), slow(after));
    }
    System.out.println("most each copy may be busy, so that survivors stay at 80%:");
    for (int k = 2; k <= 5; k++) {
        System.out.printf("%d copies: %.1f%%%n", k, 100 * 0.8 * (k - 1) / k);
    }
}
```
```python ex=parallel3
def slow(busy):
    if busy >= 1:
        return "no end"
    return f"{1 / (1 - busy):.2f}"                  # work times in the system


copies = [2, 2, 3, 3, 4, 5]
busy = [0.40, 0.60, 0.60, 0.70, 0.70, 0.75]
print("copies  busy now  busy after a loss  slowdown now  slowdown after")
for k, b in zip(copies, busy):
    after = b * k / (k - 1)                         # the survivors share the whole load
    print(f"{k:6d}{100 * b:8.0f}%{100 * after:16.0f}%{slow(b):>14}{slow(after):>16}")
print("most each copy may be busy, so that survivors stay at 80%:")
for k in range(2, 6):
    print(f"{k} copies: {100 * 0.8 * (k - 1) / k:.1f}%")
```

Two copies that are each 60% busy look safe and are not. When one dies the other is asked to do 120% of what it can, and Law 4 says that line never settles. Three copies at 60% survive a loss at 90% busy, with each request taking ten work times. The last lines give the rule: for k copies, keep each below 0.8 × (k − 1) ÷ k, which is 40%, 53%, 60% and 64% for two to five copies. People call this **N+1**: enough capacity for the load, plus one spare. For a pair it means each copy runs at under half.

::: story label=documented src=shuttle-software,tomayko-shuttle
**The fifth computer.** The Space Shuttle flew with five general-purpose computers. Four ran the same primary flight software. The fifth was kept for a separate backup flight system, developed independently of the primary software, that could bring the vehicle safely through ascent or entry if the primary software failed. NASA's history of its flight computers gives the reason: four copies of one program protect against a broken machine but not against a mistake in the program that all four share, and that insurance was judged worth more than the weight, power and complexity the fifth computer cost. It was not an easy choice. The same account reports that John Garman, of the software division at the Johnson Space Center, argued that the backup did more harm than good, because it took pressure off the primary developers and forced compromises in the primary system. The shared mistake is the floor of this law (the s in its formula), and writing the software twice is one way of lowering it.
:::

::: breaks
**When the law stops applying.** (1) *Independence*, as above: a shared cause is a floor, and the common shared causes are the dull ones, such as one release, one configuration file, one power feed, one team. (2) *Switching is not instant.* The sums assume a request goes to a copy that is up at once. Real systems need time to notice that a copy is down and move its traffic, and that time counts as downtime. Law 10 shows why noticing is hard. (3) *The survivors must carry the load*, as the third program showed. (4) *Copies of data must agree.* Copies of a worker that holds no data are free to add. Copies of data have to be kept in step, which is Law 12.
:::

::: try
**Lower the floor.** In the second program set `shared` to 0.0001. The floor drops tenfold, and the third copy begins to matter again. Then set it to 0 and see how many requests four copies lose out of a million: expect none or one.
:::

::: later
**Where this comes back.** Law 7 uses a pair of calls as the cure for slow calls. Law 10 asks how a machine can tell that its partner is down. Law 12 keeps the copies' data in step. Part 3 puts the first pair behind a balancer and spreads the pair over zones.
:::

::: keep
**Keep:** copies side by side are down only when all are down: qᵏ. In a row multiply the ups; side by side multiply the downs. One copy at 99% is 7.2 hours a month, two are 4.3 minutes, three are 2.6 seconds. A shared cause s sets a floor: down = s + (1 − s) × qᵏ. Survivors must carry the load: busy after a loss = ρ × k ÷ (k − 1). **Derive:** the downtime with k copies, the highest safe busyness for k copies (0.8 × (k − 1) ÷ k for survivors at 80%). **Watch:** shared causes, the time it takes to switch, the load on the survivors, and data that must agree.
:::

```python ex=parallel-check hidden
import math

#@borrow generator

ok = True
month = 30 * 24 * 3600
ok = ok and month == 2592000
q = 0.01
# the downtime table: 7.2 hours, 4.3 minutes, 2.6 seconds, 26 milliseconds
ok = ok and round(q * month / 3600, 1) == 7.2
ok = ok and round(q ** 2 * month / 60, 1) == 4.3
ok = ok and round(q ** 3 * month, 1) == 2.6 and round(q ** 4 * month * 1000, 0) == 26
ok = ok and round(0.001 * month / 60, 1) == 43.2 and round(0.001 ** 3 * month * 1000, 1) == 2.6
# by another route: list every up/down state of k copies and add up the chance that all are down
def all_down(q, k):
    total = 0.0
    for state in range(2 ** k):
        p = 1.0
        for copy in range(k):
            p *= q if (state >> copy) & 1 else 1 - q
        if state == 2 ** k - 1:
            total += p
    return total
ok = ok and all(abs(all_down(q, k) - q ** k) < 1e-15 for k in (1, 2, 3, 4))
# a shared cause s: list the states of the cause and of k copies
def group_down(s, q, k):
    total = 0.0
    for cause in (0, 1):
        pc = s if cause else 1 - s
        for state in range(2 ** k):
            p = pc
            for copy in range(k):
                p *= q if (state >> copy) & 1 else 1 - q
            if cause or state == 2 ** k - 1:
                total += p
    return total
for k, quoted in ((1, 1.0989), (2, 0.10999), (3, 0.1001), (4, 0.1)):
    ok = ok and abs(100 * group_down(0.001, 0.01, k) - quoted) < 0.0001
    ok = ok and abs(group_down(0.001, 0.01, k) - (0.001 + 0.999 * 0.01 ** k)) < 1e-15
# the load on the survivors
ok = ok and round(0.6 * 2 / 1, 1) == 1.2 and round(0.6 * 3 / 2, 2) == 0.9
ok = ok and round(1 / (1 - 0.9)) == 10 and round(1 / (1 - 0.8)) == 5
ok = ok and [round(100 * 0.8 * (k - 1) / k, 1) for k in range(2, 6)] == [40.0, 53.3, 60.0, 64.0]
# a short run of the shared-cause simulation sits near the formula
hits = [0] * 3
for r in range(200000):
    cause = next_fraction() < 0.01
    d1 = next_fraction() < 0.1
    d2 = next_fraction() < 0.1
    hits[1] += cause or d1
    hits[2] += cause or (d1 and d2)
ok = ok and abs(hits[1] / 200000 - group_down(0.01, 0.1, 1)) < 0.004
ok = ok and abs(hits[2] / 200000 - group_down(0.01, 0.1, 2)) < 0.002
print("OK" if ok else "WRONG")
```

::: answer
**(a) About 4.3 minutes. (b) About 2.6 seconds.** The group is down only when every copy is down at the same time, so each extra copy multiplies the downtime by 0.01. The row for 99.0 in the first table prints 7.2 hours for one copy, then 4.3 minutes, 2.6 seconds and 25.9 milliseconds for two, three and four. All of this holds only while the copies fail independently. The second table shows a shared cause: it hit 1,000 requests no matter how many copies there were.

In symbols: group down = 0.01<sup>k</sup> × 43,200 minutes. For k = 2: 0.0001 × 43,200 = 4.32 minutes. For k = 3: 0.000001 × 2,592,000 seconds = 2.59 seconds.
:::
