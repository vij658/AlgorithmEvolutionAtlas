<!-- V6 · 2026-12-29 12:41 CST -->
@@color green

@@axiom 13 quorums "Quorums overlap" D05 "If a write must reach W of N copies and a read must ask R of them, the two groups share a copy whenever W + R is more than N. Any two majorities do."

::: guess title="Will the read see it?"
Five copies hold one value. A write is finished when any 2 of the copies have it, and the other 3 get the news later. A read right after the write asks any 2 copies, chosen at random, and believes the newest answer it gets. In what percent of the reads have both of the copies that were asked missed the write? Write your number: <span class="blank">&nbsp;</span>
:::

**What it is.** A value is kept on N machines, the copies. A **write** is finished when W of them hold the new value. A **read** asks R of them and believes the newest answer. It can tell which answer is newest because every value carries a *version number*, a counter that goes up by 1 with each write. (A clock would do only if clocks agreed, and Law 11 says they do not.) A copy outside the W that the write reached still holds an older version for a while. So the question is whether the R copies that a read asks must include at least one of the W copies that the write reached.

They must if W + R is more than N, and counting shows why. The two groups have W + R members between them, and there are only N copies. If W + R is more than N, at least W + R − N members are counted twice, and a copy counted twice is a copy in both groups. This is the pigeonhole idea: more guests than rooms.

In symbols: the two groups share at least W + R − N copies, and when W + R ≤ N nothing forces them to share any. For N = 5, W = 3, R = 3: 3 + 3 − 5 = 1. For N = 5, W = 2, R = 2: 2 + 2 − 5 = −1, so nothing forces a meeting.

@@fig quorum 5 3 3 | Five copies. A write reached three of them and a read asks three. Even with the two groups pushed as far apart as they will go, they share one copy: 3 + 3 − 5 = 1.

The first program does not trust the arithmetic. It writes a group of copies as a number whose bits say who is in: bit i is 1 if copy i is in the group. It runs through every possible write group and every possible read group of five copies, finds the copies in both with a bitwise AND, and counts the pairs of groups that have nothing in common. The helper `choose(n, k)` is the number of different groups of k that can be picked from n copies. For example, `choose(5, 2)` is 10.

A second table follows the first. It asks what a quorum does for uptime. A group where *more than half* of the copies must answer, a **majority**, works as long as enough copies are up. As in Law 6, each copy is down 1% of the time. The program tries every pattern of up and down copies (again a number, with bit i set if copy i is up), adds the chances of the patterns in which too few copies are up, and turns the failing share into minutes a year.

::: newjava
`Integer.bitCount(x)` counts the 1 bits of the number x; Python writes `x.bit_count()`. `1 << n` is 2 to the power n, so `a < (1 << n)` runs `a` through all the groups of n copies; Python writes the same. `a & b` keeps the bits that are 1 in both numbers (Axiom 18 of the *Algorithms* book). `continue` skips the rest of the loop body and goes on with the next round. `Math.pow(a, n)` is a to the power n; Python writes `a ** n`.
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

Look at the first and third rows. One copy written and one asked misses **80%** of the time: four times in five the copy asked is not the copy written. And W + R = N = 5 (the third row, 2 and 3) is still not enough: it misses 10% of the time. Added together, the two groups have to be larger than the number of copies, by one at least: W + R must be N + 1 or more.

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
**Where this comes back.** Law 14 asks what a group does when it is cut in two and the halves cannot talk: only the side with a majority can go on. Part 3 has the rung "Agree on one history", where one machine becomes the leader only if a majority votes for it. Part 4 (planned) has a design called "two primaries after a network split", which is what happens when two machines each believe they hold such a majority.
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
**30 percent.** 3 of the 5 copies missed the write. Of the 10 ways to choose 2 copies out of 5, 3 ways choose both from the 3 that missed. The row "2 2" of the first table counts 100 pairs of a write group and a read group, 30 of them with no copy in common, a miss of 30.00 percent, the same as the formula. The stale-read table that the second program prints shows 29.83 percent for 2 written and 2 read. The fix is in the same tables: with 3 and 3 over 5 copies the miss is 0.00 percent, because 3 + 3 is more than 5.

In symbols: chance of a miss = C(3, 2) ÷ C(5, 2) = 3 ÷ 10 = 0.30.
:::

@@axiom 14 partition "A partition forces a choice" D06 "During a split, a side can answer and risk disagreeing with the other side, or refuse and stay consistent; no rule does both."

::: guess title="Two branches, one account"
An account holds 100 and is kept on five copies. The network is cut, and 3 copies are left on one side and 2 on the other. During the cut one customer on each side asks to withdraw an amount, 10, 20, … or 100, and each side approves a request whenever its own copy of the balance covers it. Ten amounts on one side and ten on the other make 100 pairs of requests. Once the cut is repaired and both withdrawals count, in how many of the 100 pairs is the account below zero?

(a) none<br>
(b) about 10<br>
(c) about 55<br>
(d) about 90<br>
Write a, b, c or d: <span class="blank">&nbsp;</span>
:::

**What it is.** A **partition** is a cut in the network. Every machine is still running, but some machines cannot get a message through to others for as long as the cut lasts. Law 10 explains why this is hard to see from the inside: a machine cannot tell a cut from dead machines on the other side, and a message that is late enough is as good as lost. So a request that arrives during a cut forces a choice on the machine that receives it. It can **answer** from the copy it has, which keeps the service up, but its answer may disagree with what the other side is saying at the same moment. Or it can **refuse** until the cut is repaired, which keeps the copies in agreement and leaves the customer without an answer. The law says that no rule does both, and the logic box below shows why.

Take a bank account with a balance B. Side A is asked to withdraw a, and side B is asked to withdraw b. If each side approves whatever its own copy covers, both approve whenever a ≤ B and b ≤ B. When the cut is repaired the two withdrawals count together.

In symbols: balance after the repair = B − a − b, which is below zero exactly when a + b > B. For B = 100 and a = b = 80: 100 − 80 − 80 = −60.

@@fig partition | Five copies of an account that holds 100, cut into a side of three and a side of two. Each side is asked to withdraw 80, sees 100 on its own copy and approves. After the repair both withdrawals count: 100 − 80 − 80 = −60.

The first program lists the cases instead of arguing about them. The account holds 100. A customer on side A asks for one of the ten amounts 10, 20, …, 100, and so does a customer on side B, which gives the 100 pairs of the guess. A **rule** is two numbers: how much side A may approve while it cannot hear side B, and how much side B may. The program tries three rules.

- **always answer** lets each side approve up to the whole 100, because its own copy says that the account holds 100.
- **majority only** lets the side that holds a majority of the copies, 3 of the 5 (Law 13), approve up to the whole 100, and lets the other side approve nothing. Only one side can hold a majority, so only one side ever answers, and its copy is the true balance.
- **shares** divides the 100 before the cut, in proportion to the copies: 60 for side A and 40 for side B. Each side approves only up to its own share.

For each rule the program counts the requests approved and refused (200 requests in all, two for each pair), the pairs in which the account ends below zero, and the lowest balance reached.

::: newjava
`int[][] allow` is a table of numbers: `allow[r][0]` is the first number in row r. Python uses a list of lists, and `allow[r][0]` reads the same. `a += 10` adds 10 to `a`; Python counts in tens with `range(10, balance + 1, 10)`, which stops at `balance`. `Math.min(a, b)` is the smaller of two numbers; Python writes `min(a, b)`. `printf("%-16s", text)` pads a text on the right to 16 characters, and `%18s` pads on the left; Python writes `{text:<16}` and `{text:>18}`.
:::

```java ex=partition1
static void table(int balance, String[] names, int[][] allow) {
    System.out.printf("%-16s%6s%7s%10s%9s%18s%8s%n", "rule", "A may", "B may",
                      "approved", "refused", "pairs below zero", "lowest");
    for (int r = 0; r < names.length; r++) {
        int pairs = 0;
        int approved = 0;
        int below = 0;
        int lowest = balance;
        for (int a = 10; a <= balance; a += 10) {       // the request on side A
            for (int b = 10; b <= balance; b += 10) {   // the request on side B
                int left = balance;                     // the balance after the repair
                pairs++;
                if (a <= allow[r][0]) {                 // side A approves what it may
                    left -= a;
                    approved++;
                }
                if (b <= allow[r][1]) {                 // side B approves what it may
                    left -= b;
                    approved++;
                }
                if (left < 0) {
                    below++;
                }
                lowest = Math.min(lowest, left);
            }
        }
        System.out.printf("%-16s%6d%7d%10d%9d%18d%8d%n", names[r], allow[r][0],
                          allow[r][1], approved, 2 * pairs - approved, below, lowest);
    }
}

public static void main(String[] args) {
    String[] names = {"always answer", "majority only", "shares"};
    int[][] allow = {{100, 100}, {100, 0}, {60, 40}};   // what A may, what B may
    table(100, names, allow);
}
```
```python ex=partition1
def table(balance, names, allow):
    print(f"{'rule':<16}{'A may':>6}{'B may':>7}{'approved':>10}{'refused':>9}"
          f"{'pairs below zero':>18}{'lowest':>8}")
    for r in range(len(names)):
        pairs = 0
        approved = 0
        below = 0
        lowest = balance
        for a in range(10, balance + 1, 10):            # the request on side A
            for b in range(10, balance + 1, 10):        # the request on side B
                left = balance                          # the balance after the repair
                pairs += 1
                if a <= allow[r][0]:                    # side A approves what it may
                    left -= a
                    approved += 1
                if b <= allow[r][1]:                    # side B approves what it may
                    left -= b
                    approved += 1
                if left < 0:
                    below += 1
                lowest = min(lowest, left)
        print(f"{names[r]:<16}{allow[r][0]:6d}{allow[r][1]:7d}{approved:10d}"
              f"{2 * pairs - approved:9d}{below:18d}{lowest:8d}")


names = ["always answer", "majority only", "shares"]
allow = [[100, 100], [100, 0], [60, 40]]                # what A may, what B may
table(100, names, allow)
```

The answer to the guess is **55 of the 100 pairs**. Both sides approve all 200 requests, because every amount is within the 100 that each side can see, and the account ends below zero whenever the two amounts together are more than 100. With a = 10 × i and b = 10 × j that means i + j > 10, which holds for 1 + 2 + … + 10 = 55 of the 100 pairs. The worst pair is 100 and 100, and it ends at **−100**: the bank has paid out twice what the account held.

The other two rows never go below zero, **and each pays by refusing 100 of the 200 requests**. They do not refuse the same requests. Majority only turns away every request on side B, and answers every request on side A, because the true balance covers them all. Shares answers on both sides and turns away the large requests: everything above 60 on side A and everything above 40 on side B. A request for 80 on side A is refused although the account holds 100.

In symbols: if side A may approve at most x and side B at most y, then at most x + y is approved in all, and the balance after the repair is at least B − x − y. A rule is safe when x + y ≤ B. For B = 100: 100 + 0 and 60 + 40 pass, and 100 + 100 does not.

::: logic
**Why no rule does both.** Suppose a rule answers every request on both sides of a cut and never lets the copies disagree. Let a customer on side A deposit 50, and let side A approve it and tell the customer so. A moment later a customer on side B asks for the balance. Side B has heard nothing from side A, because the cut lets no message through. From where side B stands, this world cannot be told from one in which the deposit never happened: in both, no message arrived (Law 10). So side B has to give the same reply in both worlds. The right reply is the old balance in one and the new balance in the other, so it is wrong in one of the two. To be right in both, side B would have to wait until it hears from side A, and waiting is refusing. Answering now means that the two sides disagree. This is the whole argument. The exact version, for one value that can be read and written, is the proof of Gilbert and Lynch in 2002 (story below).

In symbols: balance 100; side A approves a deposit of 50 and holds 150; side B holds 100. Asked for the balance, side B can say 100, which is stale in the world with the deposit, or say nothing.
:::

One request on each side is a thin test. A cut lasts a while, and many requests arrive during it. The second program lets a number of requests arrive during each cut. Each request lands on side A with chance 0.6, the share of the copies that side holds, and on side B otherwise, and it asks for 10, 20, 30, 40 or 50, each equally likely. All three rules see the same requests. A side approves a request when the allowance it has left covers it, and takes the amount off that allowance; otherwise it refuses. The program runs 10,000 cuts for each number of requests, with the random numbers of Law 3, and prints two percentages for each rule: of all the requests, the share that was refused, and of all the cuts, the share that ended with the account below zero.

::: newjava
`new int[rules][2]` makes a table with `rules` rows and 2 columns, all zeros, and the loop under it fills it with a copy of `allow`, so that taking amounts off the copy leaves `allow` alone. Python makes the copy in one line: `[list(a) for a in allow]` is a list that holds a copy of every row. Dividing one whole number by another in Java drops the fraction, so `7 / 2` is 3; Python writes `7 // 2`. `(int) x` cuts the decimals off a number, and `c ? x : y` means x if c is true and y if not; Python writes `int(x)` and `x if c else y`. `System.out.printf("%8d", n)` without `%n` leaves the line open for more; Python writes `print(n, end="")`.
:::

```java ex=partition2
//@borrow generator

static int percent(int part, int whole) {           // the nearest whole percent
    return (200 * part + whole) / (2 * whole);      // whole-number division
}

static void row(int balance, int requests, int cuts, int[][] allow) {
    int rules = allow.length;
    int[] refused = new int[rules];                 // requests turned away
    int[] below = new int[rules];                   // cuts that ended below zero
    for (int c = 0; c < cuts; c++) {
        int[][] left = new int[rules][2];           // what each side may still approve
        int[] spent = new int[rules];               // what has been approved in all
        for (int r = 0; r < rules; r++) {
            left[r][0] = allow[r][0];
            left[r][1] = allow[r][1];
        }
        for (int q = 0; q < requests; q++) {
            int side = nextFraction() < 0.6 ? 0 : 1;    // A holds 3 of 5 copies
            int amount = 10 * (1 + (int) (nextFraction() * 5)); // 10, 20, 30, 40 or 50
            for (int r = 0; r < rules; r++) {       // every rule sees the request
                if (amount <= left[r][side]) {
                    left[r][side] -= amount;
                    spent[r] += amount;
                } else {
                    refused[r]++;
                }
            }
        }
        for (int r = 0; r < rules; r++) {
            if (spent[r] > balance) {               // approved more than it held
                below[r]++;
            }
        }
    }
    System.out.printf("%8d", requests);
    for (int r = 0; r < rules; r++) {
        System.out.printf("%11d%9d", percent(refused[r], cuts * requests),
                          percent(below[r], cuts));
    }
    System.out.println();
}

public static void main(String[] args) {
    int[][] allow = {{100, 100}, {100, 0}, {60, 40}};   // the same three rules
    System.out.println("           always answer       majority only           shares");
    System.out.println("requests    refused  below 0    refused  below 0"
                       + "    refused  below 0");
    for (int requests : new int[] {2, 3, 4, 6, 8}) {
        row(100, requests, 10000, allow);           // 10,000 cuts for each row
    }
}
```
```python ex=partition2
import math

#@borrow generator


def percent(part, whole):                           # the nearest whole percent
    return (200 * part + whole) // (2 * whole)      # whole-number division


def row(balance, requests, cuts, allow):
    rules = len(allow)
    refused = [0] * rules                           # requests turned away
    below = [0] * rules                             # cuts that ended below zero
    for c in range(cuts):
        left = [list(a) for a in allow]             # what each side may still approve
        spent = [0] * rules                         # what has been approved in all
        for q in range(requests):
            side = 0 if next_fraction() < 0.6 else 1    # A holds 3 of 5 copies
            amount = 10 * (1 + int(next_fraction() * 5))        # 10, 20, 30, 40 or 50
            for r in range(rules):                  # every rule sees the request
                if amount <= left[r][side]:
                    left[r][side] -= amount
                    spent[r] += amount
                else:
                    refused[r] += 1
        for r in range(rules):
            if spent[r] > balance:                  # approved more than it held
                below[r] += 1
    print(f"{requests:8d}", end="")
    for r in range(rules):
        print(f"{percent(refused[r], cuts * requests):11d}{percent(below[r], cuts):9d}",
              end="")
    print()


allow = [[100, 100], [100, 0], [60, 40]]            # the same three rules
print("           always answer       majority only           shares")
print("requests    refused  below 0    refused  below 0    refused  below 0")
for requests in [2, 3, 4, 6, 8]:
    row(100, requests, 10000, allow)                # 10,000 cuts for each row
```

Each row is 10,000 cuts, so a percentage can move by about half a point from run to run. Read the two "below 0" columns first. **The two safe rules print 0 in every row**: in 10,000 cuts for each number of requests, none ended with the account below zero, as the first program said. Always answering prints 0 for two requests, because two requests of at most 50 add up to at most 100. Then it prints **20%** of the cuts for three requests, **53%** for four, **90%** for six and **97%** for eight. The price of answering grows with what happens during the cut.

Now the "refused" columns. With two requests, always answering turns nobody away, and the two safe rules turn away **40%** and **19%** of the requests. Every one of those refusals was unnecessary, because two requests could not overdraw the account. The price of refusing is paid even when nothing would have gone wrong. Always answering refuses too, once the cut is busy, 27% of the requests at eight: each side's own copy runs dry. It turns customers away and still overdraws the account.

So the numbers alone name no best row. A rule that refuses less overdraws more, and a rule that never overdraws must refuse. Which price is smaller is a question about the business and not about arithmetic. A cash machine can accept an overdraft and charge a fee, as the story below tells. A seat sold twice cannot be repaired with a fee.

::: story label=documented src=gilbert-lynch02,brewer12
**From a talk to a proof to a second thought, 2000 to 2012.** In July 2000, at a conference on the principles of distributed computing, Eric Brewer, a professor at Berkeley and a founder of the search company Inktomi, gave an invited talk in which he put forward what became known as the CAP conjecture: a web service cannot have consistency, availability and tolerance of partitions all at once. In 2002 Seth Gilbert and Nancy Lynch published a proof. They stated it for one value that can be read and written, in a model where the messages between two sides may be lost for as long as one likes, and their argument is the one in the logic box above. In 2012 Brewer looked back and said that the slogan "two of three" had misled designers: it hid how rare partitions are, and how much there is to choose while one lasts. His advice was to detect the cut, go into an explicit partition mode that limits some operations, and when the cut is repaired, recover and make good the mistakes. His example was a cash machine cut off from its bank. In that mode it still lets a customer withdraw, but only up to a limit, and it still takes deposits and shows balances. If the account turns out to be overdrawn once the cut is over, the bank charges a fee and expects the money back. It is the first rule of the programs, with a bound on the damage and a repair afterwards.
:::

::: fact src=brewer17
**What one company said about its own database, 2017.** Brewer, by then at Google, called Google's Spanner database technically a system that keeps its answers consistent and gives up availability when a partition comes. He added that partitions can happen at Google and have happened. But the company runs its own private network, with redundant paths and controlled upgrades, and the network caused less than a tenth of Spanner's outages, which were already rare. He gave its availability as better than five nines, so high that users could treat it as if it had both. The claim belongs to its year, to that database and to that network. The choice in this law does not.
:::

::: breaks
**When the law stops applying.** (1) *No cut, no choice.* The law is about the time of a partition only. When the network is whole, a system can answer every request and keep its copies in agreement, and most of the time the network is whole. The safe rules cost something only while a cut lasts. (2) *The words are narrow.* Here "consistent" means that every read sees the latest finished write, and "available" means that every request to a machine that is working gets an answer. A system that promises less on both counts, for example one that answers from an old copy and says so, can keep both promises on both sides of a cut. (3) *The choice can be made one operation at a time.* The cash machine of the story takes deposits and shows balances on both sides and limits only the withdrawals. (4) *A cut is not always clean.* A link can fail in one direction only, or the machines can fall into three groups, or some machines on one side can still reach some on the other. The two sides of the programs are the simplest case. What counts as a cut is also a time bound that a designer picks (Law 10): a longer bound means fewer cuts, and a longer wait before a side gives up and refuses. (5) *The repair is part of the design.* A side that answered during the cut leaves work for afterwards. Some rules can be restored by merging the two sides, but money that was paid out can only be made good with a charge or a debt.
:::

::: try
**Change the shares.** In the first program, change the third rule of `allow` from `{60, 40}` to `{70, 40}` (in Python, from `[60, 40]` to `[70, 40]`). The shares now add up to 110, more than the balance, and the last row changes: 110 requests are approved and 90 refused, 1 pair ends below zero (the pair 70 and 40), and the lowest balance is −10. One pair out of the 100 is enough to show the rule is unsafe, and the sum of the two numbers decides it: with the shares at 60 and 40 the table printed 0 pairs.
:::

::: later
**Where this comes back.** Law 15 follows the customer who, hearing no answer during a cut, asks again: a request that may arrive twice must be safe to run twice. Part 3 has the rung "Agree on one history", a leader chosen by a majority vote as in Law 13, and the rung "A second Region", where a cut between two Regions is the case of this law. Part 4 (planned) has a design called "two primaries after a network split", which is what happens when each side goes on answering as if it were the one true copy.
:::

::: keep
**Keep:** during a cut a side must either answer from the copy it can see and risk disagreeing with the other side, or refuse until the cut is repaired, and no rule does both, because from inside one side a cut looks like nothing having happened on the other (Law 10). A rule that lets each side approve up to a limit is safe when the two limits add up to at most the balance. The two prices differ: refusing is paid on every request that arrives during a cut, even on those that would have been fine, and answering is paid only when what is approved on both sides adds up to more than the account holds, which becomes likely as the cut gets busier. **Derive:** the pairs below zero, those with a + b > B, which are 55 of the 100 for B = 100 and ten amounts, 1 + 2 + … + 10; the worst balance, B − 2B = −B; the safe limits, x + y ≤ B. **Watch:** the narrow meaning of "consistent" and "available", cuts that are one-way or in three groups, and the repair after the cut.
:::

```python ex=partition-check hidden
import itertools
from fractions import Fraction

ok = True
amounts = list(range(10, 101, 10))
pairs = list(itertools.product(amounts, amounts))
ok = ok and len(pairs) == 100
# the guess: the pairs whose two amounts add up to more than the balance
ok = ok and sum(1 for a, b in pairs if a + b > 100) == 55 == sum(range(1, 11))
ok = ok and min(100 - a - b for a, b in pairs) == -100
# the first table, one row for each rule, counted another way
def rule(may_a, may_b, balance=100):
    approved = 0
    below = 0
    lowest = balance
    for a, b in pairs:
        taken = [x for x, may in ((a, may_a), (b, may_b)) if x <= may]
        approved += len(taken)
        below += balance - sum(taken) < 0
        lowest = min(lowest, balance - sum(taken))
    return approved, 200 - approved, below, lowest
ok = ok and rule(100, 100) == (200, 0, 55, -100)
ok = ok and rule(100, 0) == (100, 100, 0, 0)
ok = ok and rule(60, 40) == (100, 100, 0, 0)
ok = ok and rule(70, 40) == (110, 90, 1, -10)
# a rule is safe exactly when the two limits add up to at most the balance
for x in range(0, 101, 10):
    for y in range(0, 101, 10):
        ok = ok and ((rule(x, y)[2] == 0) == (x + y <= 100))
# the two safe rules refuse 100 requests each, but not the same ones
ok = ok and sum(1 for a, b in pairs if a > 60) + sum(1 for a, b in pairs if b > 40) == 100
ok = ok and sum(1 for a, b in pairs if b > 0) == 100       # majority only: all of side B
# the second table, worked out exactly: spent on side A and on side B, step by step
def exact(k, may_a, may_b):
    dist = {(0, 0): Fraction(1)}
    refused = Fraction(0)
    for step in range(k):
        new = {}
        for (sa, sb), p in dist.items():
            for side, chance in ((0, Fraction(3, 5)), (1, Fraction(2, 5))):
                for amount in (10, 20, 30, 40, 50):
                    q = p * chance * Fraction(1, 5)
                    if side == 0 and sa + amount <= may_a:
                        key = (sa + amount, sb)
                    elif side == 1 and sb + amount <= may_b:
                        key = (sa, sb + amount)
                    else:
                        key = (sa, sb)
                        refused += q
                    new[key] = new.get(key, 0) + q
        dist = new
    over = sum(p for (sa, sb), p in dist.items() if sa + sb > 100)
    return 100 * float(refused) / k, 100 * float(over)
printed = {2: (0, 0, 40, 0, 19, 0), 3: (3, 20, 42, 0, 28, 0), 4: (7, 53, 45, 0, 35, 0),
           6: (17, 90, 53, 0, 47, 0), 8: (27, 97, 60, 0, 55, 0)}
for k, row in printed.items():
    got = []
    for may in ((100, 100), (100, 0), (60, 40)):
        got.extend(exact(k, *may))
    # 10,000 cuts: a printed percentage is within 1.6 points of the exact one
    ok = ok and all(abs(g - p) < 1.6 for g, p in zip(got, row))
# the claims in the text, from the exact values
ok = ok and exact(2, 100, 100) == (0.0, 0.0)
ok = ok and exact(2, 100, 0)[0] == 40.0 and round(exact(2, 60, 40)[0]) == 18
ok = ok and all(exact(k, 100, 0)[1] == 0 and exact(k, 60, 40)[1] == 0 for k in range(1, 9))
ok = ok and [round(exact(k, 100, 100)[1]) for k in (3, 4, 6, 8)] == [20, 53, 89, 97]
print("OK" if ok else "WRONG")
```

::: answer
**(c) 55 of the 100 pairs.** Each side sees 100 on its own copy and no amount is above 100, so both sides approve every request, and the account ends below zero whenever the two amounts together are more than 100. For the amounts 10 × i and 10 × j that means i + j > 10, which holds in 1 + 2 + … + 10 = 55 of the 100 pairs. The first row of the first table prints 55, with a lowest balance of −100 for the pair 100 and 100. The two safe rules in the same table print 0 pairs below zero, and each refuses 100 of the 200 requests.

In symbols: pairs below zero = number of (i, j) with i and j from 1 to 10 and i + j > 10 = 1 + 2 + … + 10 = 55.
:::
