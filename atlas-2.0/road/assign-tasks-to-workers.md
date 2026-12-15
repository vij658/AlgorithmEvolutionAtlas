---
stop: assign-tasks-to-workers
title: Assign tasks to workers
class: AssignTasksToWorkers
builds_on: subsets-via-bitmask fibonacci-with-memo
ideas: I-A0483 I-A0486
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

Closing night. Twelve stewards must each take one of twelve stalls, and every steward has a different walk to every stall, from 1 to 60 minutes. Every stall must be covered by exactly one steward, and the head steward wants the least walking in total. Next season the fair grows to 20 stalls and 20 stewards, and the same rota has to be drawn up again before the gates open. The rota is pinned up at six, and nobody wants to be the one who sent the youngest steward across the whole fairground for nothing.


## In hand

- **Subsets via bitmask** (`SubsetsViaBitmask`): a set of a few things is a row of yes-or-no bits in one number, and the next set with the same number of members is one step away.
- **Fibonacci with memo** (`FibonacciWithMemo`): ask each question once and write its answer in a box.
- **Bits as flags** (`BitsAsFlags`), in reach: test a bit and switch one on.


## First try

Give the first steward each free stall in turn, then the second steward each stall still free, and so on, keeping the least total once all are placed. The stalls already taken travel along as a bit mask. It is right, and on 9 stewards it finds 99 minutes after 986,410 calls.


## The wall

Each extra steward multiplies the calls: 10 stewards took 9,864,101 calls and 11 took 108,505,112. The 12 stewards of closing night would take 1,302,061,345 calls, and 20 stewards about 6,613,313,319,248,080,001. Yet most of those calls ask a question already answered: after the first five stewards have taken stalls 1, 3, 4, 8 and 9, the best way to place the other seven is the same whichever of the five took which stall.


## The turn

Place the stewards in order, and let the question be only which stalls are taken. The number of stalls taken says how many stewards are placed, so the next steward to place is known from the set alone. That gives one box per set of stalls, 4,096 for 12 stalls, and each box tries the free stalls for the next steward. The prize van at stop 223 needed its set and the fair it stood at; here the set is enough by itself. The same boxes can be filled from the bottom, sets of one stall first, then sets of two, stepping through each size with the next set of the same count.


## The tool

```java
import java.util.Arrays;

public class AssignTasksToWorkers {
    public static long work;                            // calls made or boxes filled, to count the work
    static final int FAR = Integer.MAX_VALUE / 2;

    // walk[s][t]: minutes for steward s to walk to stall t, from 1 to 60.
    public static int[][] walks(int n, long seed) {
        int[][] w = new int[n][n];
        for (int s = 0; s < n; s++)
            for (int t = 0; t < n; t++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                w[s][t] = 1 + (int) (seed % 60);
            }
        return w;
    }

    // How many calls the first try makes for n stewards, without making them: 1 + n + n(n-1) + ... + n!.
    public static long callsByTrying(int n) {
        long calls = 0, ways = 1;
        for (int k = 0; k <= n; k++) { calls += ways; ways *= n - k; }
        return calls;
    }

    // First try: give steward 0 each free stall in turn, then steward 1, and so on: every assignment.
    public static int byTryingAll(int[][] walk) {
        return tryFrom(walk, 0, 0);
    }

    static int tryFrom(int[][] walk, int s, int taken) {
        work++;
        if (s == walk.length) return 0;
        int best = FAR;
        for (int t = 0; t < walk[0].length; t++)
            if (!BitsAsFlags.has(taken, t))
                best = Math.min(best, walk[s][t] + tryFrom(walk, s + 1, BitsAsFlags.with(taken, t)));
        return best;
    }

    // The turn, from the top: stewards are placed in order, so the set of stalls taken also says
    // how many stewards are placed. That set alone is the state; keep one box per set.
    public static int bestMemo(int[][] walk, int taken, int[] box) {
        int s = Integer.bitCount(taken);
        if (s == walk.length) return 0;
        if (box[taken] >= 0) return box[taken];
        int best = FAR;
        for (int t = 0; t < walk[0].length; t++)
            if (!BitsAsFlags.has(taken, t)) {
                work++;
                best = Math.min(best, walk[s][t] + bestMemo(walk, BitsAsFlags.with(taken, t), box));
            }
        return box[taken] = best;
    }

    // The same boxes from the bottom, one size of set at a time: least[set] is the least walking
    // for the first |set| stewards using exactly the stalls in set.
    public static int[] table(int[][] walk) {
        int n = walk.length, stalls = walk[0].length;
        int[] least = new int[1 << stalls];
        Arrays.fill(least, FAR);
        least[0] = 0;
        for (int k = 1; k <= n; k++)
            for (int set = (1 << k) - 1; set < (1 << stalls); set = SubsetsViaBitmask.nextWithSameCount(set)) {
                for (int t = 0; t < stalls; t++)
                    if (BitsAsFlags.has(set, t)) {
                        int before = set ^ (1 << t);
                        if (least[before] < FAR) { work++; least[set] = Math.min(least[set], least[before] + walk[k - 1][t]); }
                    }
                if (set == (1 << stalls) - 1 || Integer.bitCount(set) == stalls) break;
            }
        return least;
    }

    public static int best(int[][] walk) {
        int[] least = table(walk);
        int answer = FAR;
        for (int set = 0; set < least.length; set++)
            if (Integer.bitCount(set) == walk.length) answer = Math.min(answer, least[set]);
        return answer;
    }

    // Who goes where: walk back from the best full set, finding the last steward's stall each time.
    public static int[] assignment(int[][] walk) {
        int n = walk.length;
        int[] least = table(walk);
        int set = 0;
        for (int s = 0; s < least.length; s++)
            if (Integer.bitCount(s) == n && (set == 0 || least[s] < least[set])) set = s;
        int[] stall = new int[n];
        for (int k = n; k >= 1; k--)
            for (int t = 0; t < walk[0].length; t++)
                if (BitsAsFlags.has(set, t) && least[set ^ (1 << t)] + walk[k - 1][t] == least[set]) {
                    stall[k - 1] = t; set ^= 1 << t; break;
                }
        return stall;
    }

    // Maximum Compatibility Score Sum: the score of a pair is how many answers agree;
    // the most total score is the least total of (questions - score).
    public static int maxCompatibilitySum(int[][] students, int[][] mentors) {
        int n = students.length, q = students[0].length;
        int[][] miss = new int[n][n];
        for (int s = 0; s < n; s++)
            for (int m = 0; m < n; m++)
                for (int k = 0; k < q; k++) if (students[s][k] != mentors[m][k]) miss[s][m]++;
        return n * q - best(miss);
    }

    // Minimum Cost to Connect Two Groups of Points: every point of the first group takes one partner
    // (the set records which of the second group are covered); the second group's points left uncovered
    // then each take their cheapest partner.
    public static int connectTwoGroups(int[][] cost) {
        int a = cost.length, b = cost[0].length;
        int[] cheapest = new int[b];
        Arrays.fill(cheapest, FAR);
        for (int[] row : cost) for (int j = 0; j < b; j++) cheapest[j] = Math.min(cheapest[j], row[j]);
        int[] least = new int[1 << b];
        Arrays.fill(least, FAR);
        least[0] = 0;
        for (int i = 0; i < a; i++) {
            int[] next = new int[1 << b];
            Arrays.fill(next, FAR);
            for (int set = 0; set < (1 << b); set++) {
                if (least[set] == FAR) continue;
                for (int j = 0; j < b; j++) {
                    int to = BitsAsFlags.with(set, j);
                    next[to] = Math.min(next[to], least[set] + cost[i][j]);
                }
            }
            least = next;
        }
        int answer = FAR;
        for (int set = 0; set < (1 << b); set++) {
            if (least[set] == FAR) continue;
            int extra = 0;
            for (int j = 0; j < b; j++) if (!BitsAsFlags.has(set, j)) extra += cheapest[j];
            answer = Math.min(answer, least[set] + extra);
        }
        return answer;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        for (long seed = 1; seed <= 5; seed++) {
            int[][] w = walks(7, seed);
            int[] box = new int[1 << 7];
            Arrays.fill(box, -1);
            int a = byTryingAll(w), b = bestMemo(w, 0, box), c = best(w);
            assert a == b && b == c;
            int[] st = assignment(w);
            int total = 0, used = 0;
            for (int s = 0; s < 7; s++) { total += w[s][st[s]]; used = BitsAsFlags.with(used, st[s]); }
            assert total == c && used == (1 << 7) - 1;
        }
        assert callsByTrying(7) == 13700 && callsByTrying(11) == 108505112L;
        int[][] three = {{1, 9, 9}, {9, 9, 1}, {9, 1, 9}};
        assert best(three) == 3;
        assert maxCompatibilitySum(new int[][] {{1, 1, 0}, {1, 0, 1}, {0, 0, 1}}, new int[][] {{1, 0, 0}, {0, 0, 1}, {1, 1, 0}}) == 8;
        assert maxCompatibilitySum(new int[][] {{0, 0}, {0, 0}, {0, 0}}, new int[][] {{1, 1}, {1, 1}, {1, 1}}) == 0;
        assert connectTwoGroups(new int[][] {{15, 96}, {36, 2}}) == 17;
        assert connectTwoGroups(new int[][] {{1, 3, 5}, {4, 1, 1}, {1, 5, 3}}) == 4;
        assert connectTwoGroups(new int[][] {{2, 5, 1}, {3, 4, 7}, {8, 1, 2}, {6, 2, 4}, {3, 8, 8}}) == 10;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {9, 10, 11}) {
            int[][] w = walks(n, 233);
            work = 0; int a = byTryingAll(w); long w1 = work;
            work = 0; int b = best(w);
            System.out.println(n + " stewards: " + a + " minutes; trying " + w1 + " calls; sets " + b + " after " + work + " steps");
        }
        int[][] w12 = walks(12, 233);
        int[] box = new int[1 << 12];
        Arrays.fill(box, -1);
        work = 0; int m = bestMemo(w12, 0, box); long w2 = work;
        work = 0; int b = best(w12);
        System.out.println("12 stewards by trying: " + callsByTrying(12) + " calls");
        System.out.println("12 stewards: memo " + m + " after " + w2 + " steps; table " + b + " after " + work + "; stalls " + Arrays.toString(assignment(w12)));
        int[][] w20 = walks(20, 234);
        work = 0; long t0 = System.nanoTime(); int c = best(w20);
        System.out.println("20 stewards: " + c + " minutes after " + work + " steps, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Walking times from a seed | new | `AssignTasksToWorkers.walks` |
| First try: every assignment | new | `AssignTasksToWorkers.byTryingAll` |
| Calls the first try would make | new | `AssignTasksToWorkers.callsByTrying` |
| A stall taken, a stall free | bits-as-flags | `BitsAsFlags.has`, `BitsAsFlags.with` |
| One box per set of stalls taken | new | `AssignTasksToWorkers.bestMemo` |
| The boxes from the bottom, size by size | new | `AssignTasksToWorkers.table` |
| The next set with the same count | subsets-via-bitmask | `SubsetsViaBitmask.nextWithSameCount` |
| The least total walking | new | `AssignTasksToWorkers.best` |
| Who takes which stall | new | `AssignTasksToWorkers.assignment` |
| Maximum Compatibility Score Sum | new | `AssignTasksToWorkers.maxCompatibilitySum` |
| Minimum Cost to Connect Two Groups of Points | new | `AssignTasksToWorkers.connectTwoGroups` |


## What it costs

There are 2 to the power of n sets and each tries at most n stalls, so the work is about n times 2 to the power of n, and the room is one box per set. Closing night's 12 stewards need 122 minutes of walking, found after 24,576 steps from the top or from the bottom, against 1,302,061,345 calls. Twenty stewards need 118 minutes, found after 10,485,760 steps in about a tenth of a second. The boxes double with every steward, so this is for a few dozen at most; for hundreds there are methods that grow far more slowly.


## Where it came from

Giving each worker one job at the least total cost is the assignment problem, and Harold Kuhn published a method for it in 1955 whose work grows only as a power of the size [label: documented][src: Kuhn, The Hungarian method for the assignment problem, Naval Research Logistics Quarterly 2, 1955]. Keeping one box per set of jobs taken, with workers placed in order, is a common technique in competitive programming with no single author, a close cousin of the table at stop 223 [label: folklore].


## Unlocked

- LC 1947 Maximum Compatibility Score Sum · anchor
- LC 1066 Campus Bikes II · anchor
- LC 1595 Minimum Cost to Connect Two Groups of Points · constraint


## The hook

The prize office now has 2,000 vouchers of different values and wants to know every total a winner could be handed, up to 100,000. The knapsack row of stop 230 answers yes or no for each total, one box at a time, which is 200,000,000 boxes. Each box holds only a yes or a no. What if the whole row were one long row of bits, moved and merged in one stroke for each voucher?
