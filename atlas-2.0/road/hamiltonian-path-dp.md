---
stop: hamiltonian-path-dp
title: Hamiltonian path DP
class: HamiltonianPathDp
builds_on: subsets-via-bitmask fibonacci-with-memo
ideas: I-A0361 I-A0481
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The raffle's prize van has to call at all 15 regional fairs, each exactly once, to hand over the prizes. It may start at any fair and finish at any other, and the driver wants the shortest drive. The fairs are scattered over a map 1,000 kilometres across, and the drive between two of them is the straight line, rounded to the kilometre. Next year there will be 20 fairs, and the year after the organisers want a round trip, ending where it began.


## In hand

- **Subsets via bitmask** (`SubsetsViaBitmask`): a set of up to 20 things is a number, each set is reached once by counting, and `SubsetsViaBitmask.nextWithSameCount` steps to the next set with the same number of members.
- **Bits as flags** (`BitsAsFlags`): `BitsAsFlags.has` asks whether fair v is in a set, and `BitsAsFlags.with` adds it.
- **Fibonacci with memo** (`FibonacciWithMemo`): when the same question comes back again and again, write its answer in a box the first time and read the box after that.
- From the raffle tickets, the habit of asking what a half-finished job still needs to know.


## First try

There is a quick guess: start at some fair and always drive to the nearest fair not yet visited. Tried from every starting fair, it gives 3,056 km. It is fast, but nothing says it is the shortest, and it is not. The honest first try is to drive every order of the fairs on paper, one leg at a time, and keep the shortest. For 8 fairs that adds 109,592 legs and finds 1,905 km. For 11 fairs it adds 108,505,100 legs and finds 2,676 km.


## The wall

Each new fair multiplies the orders by the number of fairs. With 15 fairs there are 1,307,674,368,000 orders, and trying them leg by leg adds 3,554,627,472,060 legs, about 33,000 times the work for 11 fairs. A computer that took a second for 11 fairs would need about nine hours for 15, and with 20 fairs the orders outnumber the seconds since the universe began. Yet most of that work repeats itself: two routes that have seen the same fairs and stand at the same fair have exactly the same best way to finish.


## The turn

Ask the question the tickets taught: what does a half-driven route still need to know? Only where the van is now, and which fairs it has already seen. That is one fair and one set of 15 bits. So keep a box for every pair, best[set][here]: the shortest drive that has seen exactly the fairs in set and stands at here. A route of one fair costs nothing. Every other box is filled from boxes for a set one fair smaller, by adding one leg, and a smaller set is always a smaller number, so counting the sets upwards fills every box before it is needed. The answer is the best box for the full set.


## The tool

```java
import java.util.Arrays;

public class HamiltonianPathDp {
    public static long steps;                           // legs added or boxes filled, to count the work
    static final int FAR = Integer.MAX_VALUE / 2;       // a box no route has reached yet

    // n fairs scattered over a 1,000 by 1,000 km map; the drive between two is the straight line, rounded.
    public static int[][] fairs(int n, long seed) {
        int[] x = new int[n], y = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; x[i] = (int) (seed % 1000);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; y[i] = (int) (seed % 1000);
        }
        int[][] d = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                d[i][j] = (int) Math.round(Math.sqrt((double) (x[i] - x[j]) * (x[i] - x[j]) + (double) (y[i] - y[j]) * (y[i] - y[j])));
        return d;
    }

    // A quick guess: start at each fair in turn, always drive to the nearest fair not yet seen.
    public static int nearestNext(int[][] d) {
        int n = d.length, best = FAR;
        for (int start = 0; start < n; start++) {
            int seen = BitsAsFlags.with(0, start), here = start, total = 0;
            for (int k = 1; k < n; k++) {
                int next = -1;
                for (int v = 0; v < n; v++)
                    if (!BitsAsFlags.has(seen, v) && (next < 0 || d[here][v] < d[here][next])) next = v;
                total += d[here][next]; seen = BitsAsFlags.with(seen, next); here = next; steps++;
            }
            best = Math.min(best, total);
        }
        return best;
    }

    // First try: drive every order of the fairs, adding one leg at a time.
    public static int shortestByOrders(int[][] d) {
        int n = d.length, best = FAR;
        for (int start = 0; start < n; start++)
            best = Math.min(best, orders(d, start, BitsAsFlags.with(0, start), 0));
        return best;
    }

    static int orders(int[][] d, int here, int seen, int sofar) {
        int n = d.length;
        if (seen == (1 << n) - 1) return sofar;
        int best = FAR;
        for (int v = 0; v < n; v++)
            if (!BitsAsFlags.has(seen, v)) {
                steps++;
                best = Math.min(best, orders(d, v, BitsAsFlags.with(seen, v), sofar + d[here][v]));
            }
        return best;
    }

    // best[set][here]: the shortest drive that has seen exactly the fairs in set and stands at here.
    // A set is built only from sets one fair smaller, and those are smaller numbers, so count upwards.
    public static int[][] table(int[][] d) {
        int n = d.length;
        int[][] best = new int[1 << n][n];
        for (int[] row : best) Arrays.fill(row, FAR);
        for (int v = 0; v < n; v++) best[1 << v][v] = 0;
        for (int set = 1; set < (1 << n); set++)
            for (int here = 0; here < n; here++) {
                if (best[set][here] == FAR) continue;
                for (int v = 0; v < n; v++)
                    if (!BitsAsFlags.has(set, v)) {
                        int to = BitsAsFlags.with(set, v), c = best[set][here] + d[here][v];
                        steps++;
                        if (c < best[to][v]) best[to][v] = c;
                    }
            }
        return best;
    }

    public static int shortestPath(int[][] d) {
        int n = d.length, full = (1 << n) - 1, best = FAR;
        int[][] t = table(d);
        for (int v = 0; v < n; v++) best = Math.min(best, t[full][v]);
        return best;
    }

    // The same table, filled one size of set at a time, as the travelling salesman method is usually told.
    public static int shortestPathBySize(int[][] d) {
        int n = d.length, full = (1 << n) - 1;
        int[][] best = new int[1 << n][n];
        for (int[] row : best) Arrays.fill(row, FAR);
        for (int v = 0; v < n; v++) best[1 << v][v] = 0;
        for (int k = 2; k <= n; k++)
            for (int set = (1 << k) - 1; set <= full; set = SubsetsViaBitmask.nextWithSameCount(set)) {
                for (int here = 0; here < n; here++) {
                    if (!BitsAsFlags.has(set, here)) continue;
                    int before = set ^ (1 << here);
                    for (int u = 0; u < n; u++)
                        if (BitsAsFlags.has(before, u) && best[before][u] < FAR) {
                            steps++;
                            best[set][here] = Math.min(best[set][here], best[before][u] + d[u][here]);
                        }
                }
                if (set == full) break;
            }
        int answer = FAR;
        for (int v = 0; v < n; v++) answer = Math.min(answer, best[full][v]);
        return answer;
    }

    // Read the route back out of the table, from its last fair to its first.
    public static int[] route(int[][] d) {
        int n = d.length, full = (1 << n) - 1;
        int[][] t = table(d);
        int here = 0;
        for (int v = 1; v < n; v++) if (t[full][v] < t[full][here]) here = v;
        int[] order = new int[n];
        int set = full;
        for (int k = n - 1; k >= 0; k--) {
            order[k] = here;
            int before = set ^ (1 << here);
            if (before == 0) break;
            for (int u = 0; u < n; u++)
                if (BitsAsFlags.has(before, u) && t[before][u] + d[u][here] == t[set][here]) { here = u; break; }
            set = before;
        }
        return order;
    }

    public static int length(int[][] d, int[] order) {
        int total = 0;
        for (int k = 1; k < order.length; k++) total += d[order[k - 1]][order[k]];
        return total;
    }

    // The travelling salesman's tour: start at fair 0, see every fair, and drive back to fair 0.
    public static int shortestTour(int[][] d) {
        int n = d.length, full = (1 << n) - 1;
        int[][] best = new int[1 << n][n];
        for (int[] row : best) Arrays.fill(row, FAR);
        best[1][0] = 0;
        for (int set = 1; set <= full; set += 2)
            for (int here = 0; here < n; here++) {
                if (best[set][here] == FAR) continue;
                for (int v = 0; v < n; v++)
                    if (!BitsAsFlags.has(set, v)) {
                        steps++;
                        int to = set | (1 << v);
                        best[to][v] = Math.min(best[to][v], best[set][here] + d[here][v]);
                    }
            }
        int answer = FAR;
        for (int v = 1; v < n; v++) answer = Math.min(answer, best[full][v] + d[v][0]);
        return n == 1 ? 0 : answer;
    }

    // Find the Shortest Superstring: words are fairs, and the drive from a to b is what b adds after a.
    public static String shortestSuperstring(String[] words) {
        int n = words.length, full = (1 << n) - 1;
        int[][] add = new int[n][n];
        for (int a = 0; a < n; a++)
            for (int b = 0; b < n; b++) {
                int o = Math.min(words[a].length(), words[b].length());
                while (o > 0 && !words[a].endsWith(words[b].substring(0, o))) o--;
                add[a][b] = words[b].length() - o;
            }
        int[][] best = new int[1 << n][n];
        int[][] from = new int[1 << n][n];
        for (int[] row : best) Arrays.fill(row, FAR);
        for (int v = 0; v < n; v++) best[1 << v][v] = words[v].length();
        for (int set = 1; set <= full; set++)
            for (int here = 0; here < n; here++) {
                if (best[set][here] == FAR) continue;
                for (int v = 0; v < n; v++)
                    if (!BitsAsFlags.has(set, v)) {
                        int to = set | (1 << v), c = best[set][here] + add[here][v];
                        if (c < best[to][v]) { best[to][v] = c; from[to][v] = here; }
                    }
            }
        int here = 0;
        for (int v = 1; v < n; v++) if (best[full][v] < best[full][here]) here = v;
        int[] order = new int[n];
        for (int k = n - 1, set = full; k >= 0; k--) {
            order[k] = here;
            int before = set ^ (1 << here);
            if (before == 0) break;
            here = from[set][here]; set = before;
        }
        StringBuilder sb = new StringBuilder(words[order[0]]);
        for (int k = 1; k < n; k++) {
            String w = words[order[k]];
            sb.append(w.substring(w.length() - add[order[k - 1]][order[k]]));
        }
        return sb.toString();
    }

    // Special Permutations: count orders where each neighbour divides the next or the other way round.
    public static int specialPerm(int[] nums) {
        int n = nums.length, full = (1 << n) - 1, mod = 1_000_000_007;
        long[][] ways = new long[1 << n][n];
        for (int v = 0; v < n; v++) ways[1 << v][v] = 1;
        for (int set = 1; set <= full; set++)
            for (int here = 0; here < n; here++) {
                if (ways[set][here] == 0) continue;
                for (int v = 0; v < n; v++)
                    if (!BitsAsFlags.has(set, v) && (nums[v] % nums[here] == 0 || nums[here] % nums[v] == 0)) {
                        int to = set | (1 << v);
                        ways[to][v] = (ways[to][v] + ways[set][here]) % mod;
                    }
            }
        long total = 0;
        for (int v = 0; v < n; v++) total += ways[full][v];
        return (int) (total % mod);
    }

    // Find the Minimum Cost Array Permutation: a closed tour of 0..n-1, so it may start at 0;
    // rest[set][last] is the cheapest way to finish, and the route takes the smallest next that keeps it.
    public static int[] minCostPermutation(int[] nums) {
        int n = nums.length, full = (1 << n) - 1;
        int[][] rest = new int[1 << n][n];
        for (int set = full; set >= 1; set--)
            for (int last = 0; last < n; last++) {
                if (!BitsAsFlags.has(set, last)) continue;
                if (set == full) { rest[set][last] = Math.abs(last - nums[0]); continue; }
                int b = FAR;
                for (int v = 0; v < n; v++)
                    if (!BitsAsFlags.has(set, v)) b = Math.min(b, Math.abs(last - nums[v]) + rest[set | (1 << v)][v]);
                rest[set][last] = b;
            }
        int[] perm = new int[n];
        int set = 1, last = 0;
        for (int k = 1; k < n; k++) {
            for (int v = 0; v < n; v++)
                if (!BitsAsFlags.has(set, v) && Math.abs(last - nums[v]) + rest[set | (1 << v)][v] == rest[set][last]) {
                    perm[k] = v; set |= 1 << v; last = v; break;
                }
        }
        return perm;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        for (long seed = 1; seed <= 6; seed++) {
            int[][] d = fairs(7, seed);
            int a = shortestByOrders(d), b = shortestPath(d), c = shortestPathBySize(d);
            assert a == b && b == c : seed + ": " + a + " " + b + " " + c;
            int[] r = route(d);
            assert length(d, r) == b;
            boolean[] seen = new boolean[7];
            for (int v : r) { assert !seen[v]; seen[v] = true; }
            assert nearestNext(d) >= b;
        }
        int[][] tiny = {{0, 2, 9, 10}, {1, 0, 6, 4}, {15, 7, 0, 8}, {6, 3, 12, 0}};
        assert shortestTour(tiny) == 21;
        assert shortestPath(tiny) == 12;
        String s = shortestSuperstring(new String[] {"alex", "loves", "leetcode"});
        assert s.length() == 17 && s.contains("alex") && s.contains("loves") && s.contains("leetcode");
        s = shortestSuperstring(new String[] {"catg", "ctaagt", "gcta", "ttca", "atgcatc"});
        assert s.length() == 16 : s;
        for (String w : new String[] {"catg", "ctaagt", "gcta", "ttca", "atgcatc"}) assert s.contains(w);
        assert specialPerm(new int[] {2, 3, 6}) == 2;
        assert specialPerm(new int[] {1, 4, 3}) == 2;
        assert Arrays.equals(minCostPermutation(new int[] {1, 0, 2}), new int[] {0, 1, 2});
        assert Arrays.equals(minCostPermutation(new int[] {0, 2, 1}), new int[] {0, 2, 1});
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] d = fairs(15, 15);
        steps = 0; int g = nearestNext(d);
        System.out.println("15 fairs, nearest next: " + g + " km in " + steps + " legs");
        for (int n = 8; n <= 11; n++) {
            int[][] e = fairs(n, 15);
            steps = 0; int a = shortestByOrders(e); long s1 = steps;
            steps = 0; int b = shortestPath(e);
            System.out.println(n + " fairs, every order: " + a + " km after " + s1 + " legs; table " + b + " after " + steps);
        }
        steps = 0; int b = shortestPath(d); long s2 = steps;
        steps = 0; int c = shortestPathBySize(d);
        int[] r = route(d);
        System.out.println("15 fairs, table: " + b + " km after " + s2 + " steps; by size " + c + " after " + steps + "; route " + Arrays.toString(r) + " = " + length(d, r));
        steps = 0; int t = shortestTour(d);
        System.out.println("15 fairs, round trip from fair 0: " + t + " km after " + steps);
        int[][] big = fairs(20, 20);
        steps = 0; long t0 = System.nanoTime(); int bb = shortestPath(big);
        System.out.println("20 fairs, table: " + bb + " km after " + steps + " steps, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        steps = 0; int gb = nearestNext(big);
        System.out.println("20 fairs, nearest next: " + gb);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Is fair v in the set | bits-as-flags | `BitsAsFlags.has` |
| Add fair v to the set | bits-as-flags | `BitsAsFlags.with` |
| The next set with as many fairs | subsets-via-bitmask | `SubsetsViaBitmask.nextWithSameCount` |
| The fairs and the drives between them | new | `HamiltonianPathDp.fairs` |
| Quick guess: always the nearest fair next | new | `HamiltonianPathDp.nearestNext` |
| First try: drive every order | new | `HamiltonianPathDp.shortestByOrders` |
| The table of seen sets and current fairs | new | `HamiltonianPathDp.table` |
| The shortest drive through every fair | new | `HamiltonianPathDp.shortestPath` |
| The same table, one size of set at a time | new | `HamiltonianPathDp.shortestPathBySize` |
| Read the route back out of the table | new | `HamiltonianPathDp.route` |
| The length of a route | new | `HamiltonianPathDp.length` |
| The round trip from fair 0 | new | `HamiltonianPathDp.shortestTour` |
| Find the Shortest Superstring | new | `HamiltonianPathDp.shortestSuperstring` |
| Special Permutations | new | `HamiltonianPathDp.specialPerm` |
| Find the Minimum Cost Array Permutation | new | `HamiltonianPathDp.minCostPermutation` |


## What it costs

There are 2^n sets times n fairs of boxes, and each box tries at most n next fairs, so the work grows like n times n times 2^n instead of n factorial. For 15 fairs the table has 491,520 boxes and took 1,720,320 steps to give 3,044 km, 12 km shorter than the quick guess. Filled one size of set at a time it gave the same 3,044 km after 3,440,640 steps. The round trip from fair 0 is 3,511 km, after 745,486 steps. For 20 fairs the table holds 20,971,520 boxes and took 99,614,720 steps, about a second and a half, for 4,043 km against the guess's 4,220. Room is the limit: each fair more doubles the table, so 30 fairs would need 32,212,254,720 boxes, more than an ordinary computer holds.


## Where it came from

Filling a table over sets of cities and the current city was published in 1962, at about the same time, by Richard Bellman and by Michael Held and Richard Karp [label: documented][src: Bellman, "Dynamic programming treatment of the travelling salesman problem", Journal of the ACM 9(1), 1962; Held and Karp, "A dynamic programming approach to sequencing problems", Journal of SIAM 10(1), 1962]. Using the same table for a path that may start and end anywhere, rather than a tour, is a common variation with no single author [label: folklore].


## Unlocked

- LC 2741 Special Permutations · anchor
- LC 943 Find the Shortest Superstring · structure
- LC 3149 Find the Minimum Cost Array Permutation · structure
- LC 2247 Maximum Cost of Trip With K Highways · constraint


## The hook

The van reaches the last fair, where the children's corner has a hedge maze of 6 by 7 squares. A prize goes to any child who walks from the entry square to the exit square, stepping on every open square exactly once. The keeper wants to know how many such walks there are. A table of seen sets would need 2^40 sets for 40 open squares, far more boxes than any computer holds. But in a maze each step has at most four neighbours, and most are hedges or already walked. Could a child simply try, and step back when stuck?
