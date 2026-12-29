<!-- V2 · 2026-12-28 20:36 CST -->
@@color green

@@axiom 13 quorums "Quorums overlap" D05 "If a write must reach W of N copies and a read must ask R of them, the two groups share a copy whenever W + R is more than N. Any two majorities do."

::: guess title="Will the read see it?"
Five copies hold one value. A write is finished when any 2 of the copies have it, and the other 3 get the news later. A read right after the write asks any 2 copies, chosen at random, and believes the newest answer it gets. In what percent of the reads are both copies asked ones that missed the write? Write your number: <span class="blank">&nbsp;</span>
:::

**What it is.** A value is kept on N machines, the copies. A **write** is finished when W of them hold the new value. A **read** asks R of them and believes the newest answer. It can tell which answer is newest because every value carries a *version number*, a counter that goes up by 1 with each write. (A clock would do only if clocks agreed, and Law 11 says they do not.) A copy outside the W that the write reached still holds an older version for a while. So the question is whether the R copies that a read asks must include at least one of the W copies that the write reached.

They must if W + R is more than N, and counting shows why. The two groups have W + R members between them, and there are only N copies. If W + R is more than N, at least W + R − N members are counted twice, and a copy counted twice is a copy in both groups. This is the pigeonhole idea: more guests than rooms.

In symbols: the two groups share at least W + R − N copies, and when W + R ≤ N nothing forces them to share any. For N = 5, W = 3, R = 3: 3 + 3 − 5 = 1. For N = 5, W = 2, R = 2: 2 + 2 − 5 = −1, so nothing forces a meeting.

@@fig quorum 5 3 3 | Five copies. A write reached three of them and a read asks three. Even with the two groups pushed as far apart as they will go, they share one copy: 3 + 3 − 5 = 1.

The first program does not trust the arithmetic. It writes a group of copies as a number whose bits say who is in: bit i is 1 if copy i is in the group. It runs through every possible write group and every possible read group of five copies, finds the copies in both with a bitwise AND, and counts the pairs of groups that have nothing in common. The helper `choose(n, k)` is the number of different groups of k that can be picked from n copies. For example, `choose(5, 2)` is 10.

A second table follows the first. It asks what a quorum does for uptime. A group where *more than half* of the copies must answer, a **majority**, works as long as enough copies are up. As in Law 6, each copy is down 1% of the time. The program tries every pattern of up and down copies (again a number, with bit i set if copy i is up), adds the chances of the patterns in which too few copies are up, and turns the failing share into minutes a year.

::: newjava
`Integer.bitCount(x)` counts the 1 bits of the number x; Python writes `x.bit_count()`. `1 << n` is 2 to the power n, so `a < (1 << n)` runs `a` through all the groups of n copies; Python writes the same. `a & b` keeps the bits that are 1 in both numbers (Axiom 18 of the first book). `continue` skips the rest of the loop body and goes on with the next round. `Math.pow(a, n)` is a to the power n; Python writes `a ** n`.
:::

```java ex=quorum1
//@borrow choose

static void groups(int n, int[][] settings) {       // table 1: every pair of groups
    System.out.println("write read  pairs  pairs with no copy in both   miss %"
                       + "  formula %  least overlap");
    for (int[] s : settings) {
        int pairs = 0;
        int apart = 0;
        int least = n;
        for (int a = 0; a < (1 << n); a++) {        // a group is a number of n bits
            if (Integer.bitCount(a) != s[0]) {
                continue;                           // not a write group
            }
            for (int b = 0; b < (1 << n); b++) {
                if (Integer.bitCount(b) != s[1]) {
                    continue;                       // not a read group
                }
                int both = Integer.bitCount(a & b); // copies in both groups
                pairs++;
                if (both == 0) {
                    apart++;
                }
                least = Math.min(least, both);
            }
        }
        double formula = 100.0 * choose(n - s[0], s[1]) / choose(n, s[1]);
        System.out.printf("%5d%5d%7d%28d%9.2f%11.2f%15d%n", s[0], s[1], pairs, apart,
                          100.0 * apart / pairs, formula, least);
    }
}

static void majorities() {                          // table 2: a majority must be up
    System.out.println("copies  majority  failures survived  operation fails %"
                       + "  minutes a year");
    for (int copies = 1; copies <= 7; copies++) {
        int majority = copies / 2 + 1;              // more than half
        double fails = 0;
        for (int up = 0; up < (1 << copies); up++) {    // every pattern of up and down
            int alive = Integer.bitCount(up);
            if (alive < majority) {
                fails += Math.pow(0.99, alive) * Math.pow(0.01, copies - alive);
            }
        }
        System.out.printf("%6d%10d%19d%19.6f%16.1f%n", copies, majority,
                          copies - majority, 100 * fails, fails * 525600);
    }
}

public static void main(String[] args) {
    groups(5, new int[][] {{1, 1}, {2, 2}, {2, 3}, {3, 3}, {4, 2}, {5, 1}});  // W, R
    System.out.println();
    majorities();
}
```
```python ex=quorum1
import math

#@borrow choose


def groups(n, settings):                            # table 1: every pair of groups
    print("write read  pairs  pairs with no copy in both   miss %"
          "  formula %  least overlap")
    for w, r in settings:
        pairs = 0
        apart = 0
        least = n
        for a in range(1 << n):                     # a group is a number of n bits
            if a.bit_count() != w:
                continue                            # not a write group
            for b in range(1 << n):
                if b.bit_count() != r:
                    continue                        # not a read group
                both = (a & b).bit_count()          # copies in both groups
                pairs += 1
                if both == 0:
                    apart += 1
                least = min(least, both)
        formula = 100 * choose(n - w, r) / choose(n, r)
        print(f"{w:5d}{r:5d}{pairs:7d}{apart:28d}{100 * apart / pairs:9.2f}"
              f"{formula:11.2f}{least:15d}")


def majorities():                                   # table 2: a majority must be up
    print("copies  majority  failures survived  operation fails %  minutes a year")
    for copies in range(1, 8):
        majority = copies // 2 + 1                  # more than half
        fails = 0.0
        for up in range(1 << copies):               # every pattern of up and down
            alive = up.bit_count()
            if alive < majority:
                fails += 0.99 ** alive * 0.01 ** (copies - alive)
        print(f"{copies:6d}{majority:10d}{copies - majority:19d}{100 * fails:19.6f}"
              f"{fails * 525600:16.1f}")


groups(5, [(1, 1), (2, 2), (2, 3), (3, 3), (4, 2), (5, 1)])         # W, R
print()
majorities()
```

Read the first table from the top. The counting rule holds in every row. The least overlap found is 0 in the first three rows, where W + R is 2, 4 and 5, and **1 in the last three, where W + R is 6**, one more than N. In those three rows there is no pair of groups with nothing in common.

The answer to the guess is **30%**. Of the 100 pairs made of a write group of two and a read group of two, 30 have no copy in common. The formula column says why: a read that asks R copies misses the write only if all R of them come from the N − W copies that the write did not reach, which can happen in `choose(N − W, R)` ways out of `choose(N, R)`. For N = 5, W = 2, R = 2 that is 3 ÷ 10. It is not 0.6 × 0.6 = 36%, because the second copy asked is picked from the four that are left, so it is behind only 2 times in 4.

In symbols: chance that a read misses the write = C(N − W, R) ÷ C(N, R), where C(n, k) is the number of groups of k out of n. For N = 5, W = 2, R = 2: C(3, 2) ÷ C(5, 2) = 3 ÷ 10 = 30%.

Look at the first and third rows. One copy written and one asked misses **80%** of the time: four times in five the copy asked is not the copy written. And W + R = N = 5 (the third row, 2 and 3) is still not enough: it misses 10% of the time. The groups have to be larger than the number of copies, by one, to be sure.

::: logic
**Why a majority elects only one leader.** In a vote, each machine casts at most one vote in a round. Suppose two candidates each got a majority, which is more than N ÷ 2 votes. Together they would hold more than N votes, from N machines, so some machine would have voted twice. That cannot happen, so a round has at most one winner. It is the counting of this law with W = R = a majority, and it is the reason a group of machines that cannot see each other, as in Law 10, can still agree on one leader: only the side with a majority can elect one.

In symbols: if m > N ÷ 2, then m + m > N, so any two groups of m among N machines share at least 2m − N ≥ 1 machine.
:::

Now the second table. **A majority of three copies fails 0.0298% of the time, 156.6 minutes a year, against 5,256 minutes for one copy.** Five copies fail 5.2 minutes a year, and seven, 0.2 minutes, about 11 seconds. A majority is a middle road between the two laws of Part 1. A chain of parts that all must answer (Law 5) is weaker than its weakest part. Copies of which any one will do (Law 6) fail only when all of them do. A majority is "at least m of n", and it fails when more than n − m copies are down.

Now look at the even rows. **Four copies are worse than three: 311.2 minutes a year against 156.6.** A group of four needs 3 answers and so survives one failure, exactly like a group of three that needs 2, and it has one more machine that can fail. Six copies, at 10.3 minutes, are worse than five. Two copies are worse than one: both must be up, so the group fails twice as often. **A majority of an even number of copies buys nothing, so groups come in odd sizes.**

The second program measures what a group costs in time, and what a stale read looks like. There are five copies. A write goes to all five at once, and each copy replies after at least 1 ms plus a random wait with an average of 1 ms, the delays of Law 11. The write is finished at the W-th reply. The copies that had replied by then hold the new version, and the others, to keep the model simple, do not hold it yet when the read comes. The read follows at once, goes to all five, and has its answer at the R-th reply. It is stale if none of the R copies it heard from holds the new version. Each row is 50,000 writes with a read after each.

```java ex=quorum2
//@borrow generator

//@borrow choose

static int[] fastest(double[] delay) {              // copies, quickest reply first
    int[] order = new int[delay.length];
    for (int i = 0; i < order.length; i++) {
        order[i] = i;
    }
    for (int i = 1; i < order.length; i++) {        // insertion sort, by delay
        int c = order[i];
        int j = i - 1;
        while (j >= 0 && delay[order[j]] > delay[c]) {
            order[j + 1] = order[j];
            j--;
        }
        order[j + 1] = c;
    }
    return order;
}

static double wait(int n, int k) {                  // wait for the k-th reply of n
    double w = 1;                                   // the least delay, 1 ms
    for (int j = n - k + 1; j <= n; j++) {
        w += 1.0 / j;
    }
    return w;
}

static void row(int n, int trials, int w, int r) {  // one row of the table
    int stale = 0;
    double writeWait = 0;
    double readWait = 0;
    for (int t = 0; t < trials; t++) {
        double[] wd = new double[n];
        double[] rd = new double[n];
        for (int c = 0; c < n; c++) {
            wd[c] = 1 + nextGap(1);                 // at least 1 ms, 2 ms on average
            rd[c] = 1 + nextGap(1);
        }
        int[] wo = fastest(wd);
        int[] ro = fastest(rd);
        boolean[] hasNew = new boolean[n];          // the copies that took the write
        for (int i = 0; i < w; i++) {
            hasNew[wo[i]] = true;
        }
        writeWait += wd[wo[w - 1]];                 // done at the W-th reply
        readWait += rd[ro[r - 1]];                  // answered at the R-th reply
        boolean fresh = false;
        for (int i = 0; i < r; i++) {
            fresh = fresh || hasNew[ro[i]];         // one such copy is enough
        }
        if (!fresh) {
            stale++;
        }
    }
    double formula = 100.0 * choose(n - w, r) / choose(n, r);
    System.out.printf("%2d%3d%15.2f%11.2f%10.2f%9.2f%9.2f%9.2f%n", w, r,
                      100.0 * stale / trials, formula, writeWait / trials,
                      wait(n, w), readWait / trials, wait(n, r));
}

public static void main(String[] args) {
    System.out.println(" W  R  stale reads %  formula %  write ms  formula"
                       + "  read ms  formula");
    int[][] settings = {{1, 1}, {2, 2}, {3, 3}, {4, 2}, {5, 1}, {1, 5}};   // W, R
    for (int[] s : settings) {
        row(5, 50000, s[0], s[1]);                  // 5 copies, 50,000 writes and reads
    }
}
```
```python ex=quorum2
import math

#@borrow generator

#@borrow choose


def fastest(delay):                                 # copies, quickest reply first
    return sorted(range(len(delay)), key=lambda c: delay[c])


def wait(n, k):                                     # wait for the k-th reply of n
    w = 1                                           # the least delay, 1 ms
    for j in range(n - k + 1, n + 1):
        w += 1 / j
    return w


def row(n, trials, w, r):                           # one row of the table
    stale = 0
    write_wait = 0.0
    read_wait = 0.0
    for t in range(trials):
        wd = []
        rd = []
        for c in range(n):
            wd.append(1 + next_gap(1))              # at least 1 ms, 2 ms on average
            rd.append(1 + next_gap(1))
        wo = fastest(wd)
        ro = fastest(rd)
        has_new = set(wo[:w])                       # the copies that took the write
        write_wait += wd[wo[w - 1]]                 # done at the W-th reply
        read_wait += rd[ro[r - 1]]                  # answered at the R-th reply
        fresh = False
        for i in range(r):
            fresh = fresh or ro[i] in has_new       # one such copy is enough
        if not fresh:
            stale += 1
    formula = 100 * choose(n - w, r) / choose(n, r)
    print(f"{w:2d}{r:3d}{100 * stale / trials:15.2f}{formula:11.2f}"
          f"{write_wait / trials:10.2f}{wait(n, w):9.2f}"
          f"{read_wait / trials:9.2f}{wait(n, r):9.2f}")


print(" W  R  stale reads %  formula %  write ms  formula  read ms  formula")
settings = [(1, 1), (2, 2), (3, 3), (4, 2), (5, 1), (1, 5)]         # W, R
for w, r in settings:
    row(5, 50000, w, r)                             # 5 copies, 50,000 writes and reads
```

Read the stale column first. The first two rows are the ones with W + R of 5 or less, and they show what the first table counted. With 1 and 1, **79.99%** of the reads are stale, and the formula says 80%. With the guess row, 2 and 2, **29.83%**, against 30%. The other four rows, where W + R is 6, show **0.00**: in 50,000 reads not one missed the write, and by the first table none can. With 50,000 trials a share of 30% moves by about 0.2 points from run to run, which is the size of the small gaps.

Now the waits. Each wait is the wait for the W-th or the R-th reply, and the column next to it is the formula, 1 + 1/n + 1/(n − 1) + … + 1/(n − k + 1) ms. The two agree to within 0.01 ms in every row (3.27 against 3.28 in one row, 1.79 against 1.78 in another: noise). The rows that are never stale differ in what they cost.

In symbols: the average wait for the k-th reply out of n is 1 + (1/n + 1/(n − 1) + … + 1/(n − k + 1)) ms, for a delay of 1 ms plus a random wait that averages 1 ms. For n = 5 and k = 3: 1 + 0.2 + 0.25 + 0.333… = 1.78 ms.

- **5 and 1** reads as fast as it can, 1.20 ms, which is the first reply of five. A write waits for the slowest of the five, 3.28 ms (Law 7). It also needs all five copies, a chain of five parts in a row (Law 5), so it works only 0.99 five times over, 95.1%, of the time.
- **1 and 5** is the mirror image: writes in 1.20 ms, reads in 3.28 ms.
- **3 and 3**, the majority, takes 1.78 ms both ways. That is 46% less than the 3.28 ms of waiting for everybody, and it keeps working while 3 of the 5 copies are up: 5.2 minutes of downtime a year in the second table.
- **4 and 2** reads in 1.45 ms and writes in 2.28 ms, a middle way for a store that is read far more often than it is written.

So W and R are two knobs that trade speed against uptime. The one line to stay on the right side of, if every read must see the last write, is W + R > N.

::: story label=documented src=gifford79
**A table of three files, 1979.** David Gifford, at Stanford and at the Xerox Palo Alto Research Center, published in 1979 a way to keep copies of a file on several servers and still read the newest one. Each copy gets a number of votes. A read must collect r votes and a write w votes, with r + w more than all the votes, so that every read group meets every write group, and version numbers show which copies are current. His paper gives a table of three example files, taking each server to be unavailable 1 time in 100. For a file that is read very often, on three servers with one vote each, he sets r = 1 and w = 3. The read takes 75 ms and is blocked 1 time in a million. The write takes 750 ms and is blocked 3 times in 100. Those two figures are Laws 6 and 5 over again: a read that any one copy can serve, and a write that every copy must take. His middle example gives the nearby server two votes and the other two one each, with r = 2 and w = 3. There the read takes 75 ms and is blocked 2 times in 10,000, and the write takes 100 ms and is blocked 1 time in 100. Votes, r and w were knobs for trading speed, uptime and safety, and the one rule that no setting could break was r + w more than the total.
:::

::: fact src=dynamo07
**What one company ran.** In the paper of 2007 that describes its Dynamo store, Amazon calls the number of copies of an item N, the number that must answer a read R, and the number that must answer a write W, and says that R + W > N gives a quorum-like system. It names (N, R, W) = (3, 2, 2) as the common setting of several instances: three copies, two answers for a read and two for a write, so R + W = 4, one more than N. It says the delay of a read or write is set by the slowest of the R or W copies it waits for, which is why R and W are usually set below N. It also describes a looser rule, a *sloppy quorum*: if one of the N machines that own an item cannot be reached, the request goes to the next healthy machine in line, which keeps the item for a while and hands it back later. The overlap is then no longer guaranteed. The setting belongs to the paper's year. The counting does not.
:::

::: breaks
**When the law stops applying.** (1) *Everyone must use the same list of N machines.* The count W + R − N assumes that writers and readers mean the same N copies. If a machine is added or removed and some clients still use the old list, a write to 3 of the old 5 and a read of 3 of a new 5 need not meet. Changing the list needs the same care as any other write. (2) *Stand-ins break the guarantee.* If a write that cannot reach one of its copies goes to some other machine instead, as in the sloppy quorum above, then a later read of the real N copies may miss it until the stand-in hands it back. (3) *Version numbers must never go backwards.* Taking the newest answer by comparing stamps from different machines can pick the older write (Law 11). And two writers who write at once must see each other: if W is no more than half of N, two writes can land on two groups with nothing in common, and both believe they hold the next version. So W must be more than N ÷ 2 as well. (4) *A write that stops halfway.* If the writer dies when the new value has reached fewer than W copies, the write is neither done nor undone, and a read may or may not find it. That is Law 10 again: nobody can tell whether it happened. A read that finds a value on fewer than W copies can write it back to W copies before it answers, so that every later read sees it too. (5) *Waiting for more answers costs time.* Each step up in the size of a group adds a wait for a slower reply (the second program), and every operation sends more messages.
:::

::: try
**Six copies, three and three.** In the first program, in the line of `main` that calls `groups` (in Python, the call `groups(5, ...)` near the end), change the 5 to a 6 and the list of settings to `{{3, 3}, {4, 3}}` (in Python, `[(3, 3), (4, 3)]`). The first row now has 400 pairs, and 20 of them have nothing in common: 5.00%, and a least overlap of 0. Exactly half of the copies is not a majority. In the second row W + R = 7 is more than 6, and no pair is apart. The second table does not depend on this number, so it stays as it was.
:::

::: later
**Where this comes back.** Law 14 asks what a group does when it is cut in two and the halves cannot talk: only the side with a majority can go on. Part 3 (next piece) has the rung "Agree", where one machine becomes the leader only if a majority votes for it. Part 4 (planned) has a design called "two primaries after a network split", which is what happens when two machines each believe they hold such a majority.
:::

::: keep
**Keep:** with N copies, a write that reaches W and a read that asks R share at least W + R − N copies, so W + R > N means that a read meets a copy holding the newest version, provided the versions are numbered by a counter and not by a clock. Any two majorities meet, so a vote has one winner. Waiting for the k-th reply of n costs the k-th fastest reply, not the slowest. **Derive:** the share of reads that miss, C(N − W, R) ÷ C(N, R); the failures a majority survives, N − (N ÷ 2 + 1) in whole numbers; the average wait for k replies out of n, 1 + 1/n + 1/(n − 1) + … + 1/(n − k + 1) ms for the delays used here. **Watch:** even-sized groups, stand-ins in place of the real copies, versions taken from clocks, and writes that stopped halfway.
:::

```python ex=quorum-check hidden
import itertools
import math
import random
from fractions import Fraction

ok = True
# the guess, drawing the two copies one after the other: 3 of the 5 copies missed the write
ok = ok and Fraction(3, 5) * Fraction(2, 4) == Fraction(3, 10)
ok = ok and math.comb(5, 2) == 10
# every pair of groups of five copies, listed: the share with nothing in common
n = 5
shares = []
for w, r in [(1, 1), (2, 2), (2, 3), (3, 3), (4, 2), (5, 1)]:
    wg = list(itertools.combinations(range(n), w))
    rg = list(itertools.combinations(range(n), r))
    apart = sum(1 for a in wg for b in rg if not set(a) & set(b))
    ok = ok and Fraction(apart, len(wg) * len(rg)) == Fraction(math.comb(n - w, r), math.comb(n, r))
    shares.append(round(100 * apart / (len(wg) * len(rg)), 2))
ok = ok and shares == [80.0, 30.0, 10.0, 0.0, 0.0, 0.0]
# the rule for every size up to 9: the groups share at least W + R - N, and that is reached
for N in range(1, 10):
    least = {}
    for a_size in range(1, N + 1):
        for b_size in range(1, N + 1):
            least[(a_size, b_size)] = N
    for a_size in range(1, N + 1):
        for a in itertools.combinations(range(N), a_size):
            sa = set(a)
            for b_size in range(1, N + 1):
                for b in itertools.combinations(range(N), b_size):
                    both = len(sa & set(b))
                    if both < least[(a_size, b_size)]:
                        least[(a_size, b_size)] = both
    for (a_size, b_size), got in least.items():
        ok = ok and got == max(0, a_size + b_size - N)
# majorities: any two share a copy; they share 2m - N, which is 1 for odd N and 2 for even N
for N in range(1, 10):
    m = N // 2 + 1
    smallest = min(len(set(a) & set(b)) for a in itertools.combinations(range(N), m)
                   for b in itertools.combinations(range(N), m))
    ok = ok and smallest == 2 * m - N and smallest == (1 if N % 2 else 2)
    ok = ok and N - m == (N - 1) // 2
# the six-copy exercise
for w, r, pairs, apart in [(3, 3, 400, 20), (4, 3, 300, 0)]:
    wg = list(itertools.combinations(range(6), w))
    rg = list(itertools.combinations(range(6), r))
    ok = ok and len(wg) * len(rg) == pairs
    ok = ok and sum(1 for a in wg for b in rg if not set(a) & set(b)) == apart
# a majority of copies, each down 1% of the time, worked out exactly
down = Fraction(1, 100)
pct = []
minutes = []
fails = []
for N in range(1, 8):
    m = N // 2 + 1
    fail = sum(math.comb(N, u) * (1 - down) ** u * down ** (N - u) for u in range(m))
    fails.append(fail)
    pct.append(round(100 * float(fail), 6))
    minutes.append(round(float(fail) * 525600, 1))
ok = ok and pct == [1.0, 1.99, 0.0298, 0.059203, 0.000985, 0.001955, 0.000034]
ok = ok and minutes == [5256.0, 10459.4, 156.6, 311.2, 5.2, 10.3, 0.2]
ok = ok and fails[3] > fails[2] and fails[5] > fails[4] and fails[1] > fails[0]
ok = ok and round(float(fails[6]) * 31536000) == 11
# the average wait for the k-th reply of n: 1 ms plus a random wait that averages 1 ms
def wait_formula(n, k):
    return 1 + sum(1 / j for j in range(n - k + 1, n + 1))
def wait_integral(n, k, step=0.0005, top=40.0):
    total = 0.0
    t = step / 2
    while t < top:
        q = 1 - math.exp(-t)                        # the chance that one reply is already in
        total += sum(math.comb(n, j) * q ** j * (1 - q) ** (n - j) for j in range(k)) * step
        t += step
    return 1 + total
for k in range(1, 6):
    ok = ok and abs(wait_integral(5, k) - wait_formula(5, k)) < 1e-3
ok = ok and [round(wait_formula(5, k), 2) for k in range(1, 6)] == [1.2, 1.45, 1.78, 2.28, 3.28]
ok = ok and round(100 * (1 - wait_formula(5, 3) / wait_formula(5, 5))) == 46
ok = ok and round(100 * 0.99 ** 5, 1) == 95.1
# stale reads by drawing the groups with Python's own random numbers
rng = random.Random(11)
def stale_share(w, r, trials=20000):
    stale = 0
    for t in range(trials):
        reached = set(rng.sample(range(5), w))      # the copies that took the write
        asked = rng.sample(range(5), r)
        if not any(c in reached for c in asked):
            stale += 1
    return stale / trials
ok = ok and abs(stale_share(1, 1) - 0.8) < 0.012 and abs(stale_share(2, 2) - 0.3) < 0.012
ok = ok and stale_share(3, 3) == 0 and stale_share(4, 2) == 0
ok = ok and stale_share(5, 1) == 0 and stale_share(1, 5) == 0
# with version numbers: a read always finds the newest version when W + R > N, and not otherwise
def newest_always_found(w, r, rounds=2000):
    version = [0] * 5
    latest = 0
    for t in range(rounds):
        latest += 1
        for c in rng.sample(range(5), w):
            version[c] = latest
        if max(version[c] for c in rng.sample(range(5), r)) != latest:
            return False
    return True
ok = ok and all(newest_always_found(w, r) for w, r in [(3, 3), (4, 2), (5, 1), (1, 5)])
ok = ok and not newest_always_found(2, 3) and not newest_always_found(2, 2)
# two writes of 2 among 5 copies can be apart; two writes of 3 cannot
ok = ok and any(not set(a) & set(b) for a in itertools.combinations(range(5), 2)
                for b in itertools.combinations(range(5), 2))
ok = ok and all(set(a) & set(b) for a in itertools.combinations(range(5), 3)
                for b in itertools.combinations(range(5), 3))
# Gifford's three servers, each down 1% of the time: votes, latencies in ms, r and w
def gifford(votes, lat, r, w, down=0.01):
    read_block = 0.0
    write_block = 0.0
    for state in itertools.product([False, True], repeat=3):       # True = up
        chance = 1.0
        for up in state:
            chance *= (1 - down) if up else down
        have = sum(v for v, up in zip(votes, state) if up)
        if have < r:
            read_block += chance
        if have < w:
            write_block += chance
    def fastest_group(need):
        best = None
        for pick in itertools.product([False, True], repeat=3):
            if sum(v for v, p in zip(votes, pick) if p) >= need:
                slowest = max(l for l, p in zip(lat, pick) if p)
                best = slowest if best is None else min(best, slowest)
        return best
    return fastest_group(r), read_block, fastest_group(w), write_block
a, b, c, d = gifford((1, 1, 1), (75, 750, 750), 1, 3)
ok = ok and (a, c) == (75, 750) and abs(b - 1e-6) < 1e-9 and round(d, 2) == 0.03
a, b, c, d = gifford((2, 1, 1), (75, 100, 750), 2, 3)
ok = ok and (a, c) == (75, 100) and round(b * 1e4) == 2 and round(d, 2) == 0.01
# Dynamo's usual setting
ok = ok and 2 + 2 == 3 + 1
print("OK" if ok else "WRONG")
```

::: answer
**30 percent.** 3 of the 5 copies missed the write. Of the 10 ways to choose 2 copies out of 5, 3 ways choose both from the 3 that missed. The row "2 2" of the first table counts 100 pairs of a write group and a read group, 30 of them with no copy in common, a miss of 30.00 percent, the same as the formula. The simulation in the second table prints 29.83 percent stale reads. The fix is in the same tables: with 3 and 3 over 5 copies the miss is 0.00 percent, because 3 + 3 is more than 5.

In symbols: chance of a miss = C(3, 2) ÷ C(5, 2) = 3 ÷ 10 = 0.30.
:::
