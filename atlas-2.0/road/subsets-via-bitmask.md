---
stop: subsets-via-bitmask
title: Subsets via bitmask
class: SubsetsViaBitmask
builds_on: bits-as-flags
ideas: I-A0809
borrows:
status: draft
date: 2026-12-15
---

## The scene

Closing night at the fair. The electrician has 20 generators parked behind the stalls, each with its own power and its own noise, and the fair needs at least 300 units of power for the lights and the music. Any set of generators can be switched on together. The neighbours have complained about the noise all week, so the question is plain: which set gives enough power and makes the least noise? Twenty yes-or-no choices make 1,048,576 sets, and next week the fair hires four more generators.


## In hand

- **Bits as flags** (`BitsAsFlags`): a number is a row of yes-or-no lamps; `has` reads lamp i, `with` switches it on and `without` switches it off, each in one step.


## First try

Build the sets as lists. Start with the one empty list. For each generator in turn, copy every list made so far and add that generator to the copy, so the number of lists doubles each time. After 20 generators there are 1,048,576 lists, and walking each one to add up its power and noise finds the quietest set that is strong enough: noise 94.


## The wall

The lists are all held at once. For 20 generators they hold 10,485,760 entries, and building and reading them took 20,971,520 steps. With the four new generators the lists would hold 201,326,592 entries before the first one is even read, and each further generator doubles that again. Most of the copying only repeats lists already made, one item longer.


## The turn

A set of generators is a row of yes-or-no lamps, and a number is a row of lamps. So the numbers 0 to 2^20 minus 1 are the sets themselves, each exactly once: count, and read bit i of the count as the choice for generator i. Nothing is stored; the count is the set. Better still, a set's total is the total of the same set without its lowest chosen item, plus that item, and the smaller set has a smaller number, so it was counted earlier.


## The tool

```java
public class SubsetsViaBitmask {
    public static long work;                           // list entries written, bits read or sums added, to count the work
    static long seed;

    static int next(int bound) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (seed % bound);
    }

    // The fair's generators: power and noise of each one.
    public static int[][] generators(int n, long s) {
        seed = s;
        int[][] g = new int[2][n];
        for (int i = 0; i < n; i++) {
            g[0][i] = 5 + next(36);
            g[1][i] = 1 + next(30);
        }
        return g;
    }

    // The first try: build every set as a list, doubling the lists with each new generator.
    public static int[][] allSetsAsLists(int n) {
        int[][] sets = new int[1 << n][];
        sets[0] = new int[0];
        int made = 1;
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < made; k++) {
                int[] old = sets[k];
                int[] grown = new int[old.length + 1];
                for (int j = 0; j < old.length; j++) { grown[j] = old[j]; work++; }
                grown[old.length] = i;
                work++;
                sets[made + k] = grown;
            }
            made *= 2;
        }
        return sets;
    }

    public static int quietestByLists(int[] power, int[] noise, int need) {
        int best = Integer.MAX_VALUE;
        for (int[] set : allSetsAsLists(power.length)) {
            int p = 0, q = 0;
            for (int i : set) { p += power[i]; q += noise[i]; work++; }
            if (p >= need && q < best) best = q;
        }
        return best;
    }

    // The turn: the numbers 0 to 2^n - 1 are the sets. Bit i of the number says yes or no to item i.
    public static int quietestByCounting(int[] power, int[] noise, int need) {
        int n = power.length, best = Integer.MAX_VALUE;
        for (int set = 0; set < (1 << n); set++) {
            int p = 0, q = 0;
            for (int i = 0; i < n; i++) {
                work++;
                if (BitsAsFlags.has(set, i)) { p += power[i]; q += noise[i]; }
            }
            if (p >= need && q < best) best = q;
        }
        return best;
    }

    // Each set's total from a smaller set: take away the lowest chosen item, which was counted earlier.
    public static int[] totalsOfEverySet(int[] value) {
        int n = value.length;
        int[] total = new int[1 << n];
        for (int set = 1; set < (1 << n); set++) {
            int low = Integer.numberOfTrailingZeros(set);
            total[set] = total[BitsAsFlags.without(set, low)] + value[low];
            work++;
        }
        return total;
    }

    public static int quietestByTotals(int[] power, int[] noise, int need) {
        int[] p = totalsOfEverySet(power), q = totalsOfEverySet(noise);
        int best = Integer.MAX_VALUE;
        for (int set = 0; set < p.length; set++) if (p[set] >= need && q[set] < best) best = q[set];
        return best;
    }

    // The sets of exactly k of n items, in order: the next number with the same count of ones.
    public static int nextWithSameCount(int set) {
        int low = set & -set;
        int up = set + low;
        return up | (((set ^ up) >>> 2) / low);
    }

    // Maximum Points in an Archery Competition: Bob wins section i by shooting one more arrow than Alice.
    public static int[] archery(int arrows, int[] alice) {
        int bestPoints = -1, bestSet = 0;
        for (int set = 0; set < (1 << 12); set++) {
            int used = 0, points = 0;
            for (int i = 0; i < 12; i++) {
                if (BitsAsFlags.has(set, i)) { used += alice[i] + 1; points += i; }
            }
            if (used <= arrows && points > bestPoints) { bestPoints = points; bestSet = set; }
        }
        int[] bob = new int[12];
        int left = arrows;
        for (int i = 0; i < 12; i++) {
            if (BitsAsFlags.has(bestSet, i)) { bob[i] = alice[i] + 1; left -= bob[i]; }
        }
        bob[0] += left;
        return bob;
    }

    // Maximum Rows Covered by Columns: pick exactly k columns, with the sets of k columns in order.
    public static int rowsCovered(int[][] matrix, int k) {
        int cols = matrix[0].length;
        int[] row = new int[matrix.length];
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < cols; c++) if (matrix[r][c] == 1) row[r] = BitsAsFlags.with(row[r], c);
        }
        int best = 0;
        for (int set = (1 << k) - 1; set < (1 << cols); set = nextWithSameCount(set)) {
            int covered = 0;
            for (int r : row) if ((r & ~set) == 0) covered++;
            best = Math.max(best, covered);
            if (set == 0) break;
        }
        return best;
    }

    // Maximum Number of Achievable Transfer Requests: a set of requests works when every building ends even.
    public static int transferRequests(int buildings, int[][] requests) {
        int best = 0;
        for (int set = 0; set < (1 << requests.length); set++) {
            int count = Integer.bitCount(set);
            if (count <= best) continue;
            int[] change = new int[buildings];
            for (int i = 0; i < requests.length; i++) {
                if (BitsAsFlags.has(set, i)) { change[requests[i][0]]--; change[requests[i][1]]++; }
            }
            boolean even = true;
            for (int c : change) if (c != 0) { even = false; break; }
            if (even) best = count;
        }
        return best;
    }

    // Maximum Good People Based on Statements: guess who is good; the good never lie.
    public static int goodPeople(int[][] says) {
        int n = says.length, best = 0;
        for (int set = 0; set < (1 << n); set++) {
            boolean fits = true;
            for (int i = 0; i < n && fits; i++) {
                if (!BitsAsFlags.has(set, i)) continue;
                for (int j = 0; j < n; j++) {
                    if (says[i][j] == 2) continue;
                    if ((says[i][j] == 1) != BitsAsFlags.has(set, j)) { fits = false; break; }
                }
            }
            if (fits) best = Math.max(best, Integer.bitCount(set));
        }
        return best;
    }

    // Maximum Score Words Formed by Letters: try every set of words against the letters in hand.
    public static int wordScore(String[] words, char[] letters, int[] score) {
        int[] have = new int[26];
        for (char c : letters) have[c - 'a']++;
        int best = 0;
        for (int set = 1; set < (1 << words.length); set++) {
            int[] used = new int[26];
            int total = 0;
            boolean ok = true;
            for (int i = 0; i < words.length && ok; i++) {
                if (!BitsAsFlags.has(set, i)) continue;
                for (int k = 0; k < words[i].length(); k++) {
                    int c = words[i].charAt(k) - 'a';
                    if (++used[c] > have[c]) { ok = false; break; }
                    total += score[c];
                }
            }
            if (ok) best = Math.max(best, total);
        }
        return best;
    }

    // Partition Array into Two Equal Product Subsets: the chosen part and the rest must each multiply to target.
    public static boolean twoEqualProducts(int[] nums, long target) {
        int n = nums.length;
        for (int set = 1; set < (1 << n) - 1; set++) {
            long in = 1, out = 1;
            boolean over = false;
            for (int i = 0; i < n && !over; i++) {
                if (BitsAsFlags.has(set, i)) in *= nums[i]; else out *= nums[i];
                if (in > target || out > target) over = true;
            }
            if (!over && in == target && out == target) return true;
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    static int quietestByTrying(int[] power, int[] noise, int need, int i, int p, int q) {
        if (i == power.length) return p >= need ? q : Integer.MAX_VALUE;
        return Math.min(quietestByTrying(power, noise, need, i + 1, p, q),
            quietestByTrying(power, noise, need, i + 1, p + power[i], q + noise[i]));
    }

    public static void selfCheck() {
        int[] bob = archery(9, new int[] {1, 1, 0, 1, 0, 0, 2, 1, 0, 1, 2, 0});
        int pts = 0, sum = 0;
        for (int i = 0; i < 12; i++) { sum += bob[i]; if (bob[i] > new int[] {1, 1, 0, 1, 0, 0, 2, 1, 0, 1, 2, 0}[i]) pts += i; }
        assert sum == 9 && pts == 47;
        assert rowsCovered(new int[][] {{0, 0, 0}, {1, 0, 1}, {0, 1, 1}, {0, 0, 1}}, 2) == 3;
        assert rowsCovered(new int[][] {{1}, {0}}, 1) == 2;
        assert transferRequests(5, new int[][] {{0, 1}, {1, 0}, {0, 1}, {1, 2}, {2, 0}, {3, 4}}) == 5;
        assert transferRequests(3, new int[][] {{0, 0}, {1, 2}, {2, 1}}) == 3;
        assert goodPeople(new int[][] {{2, 1, 2}, {1, 2, 2}, {2, 0, 2}}) == 2;
        assert goodPeople(new int[][] {{2, 0}, {0, 2}}) == 1;
        assert wordScore(new String[] {"dog", "cat", "dad", "good"}, "aacddddgoo".toCharArray(),
            new int[] {1, 0, 9, 5, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}) == 23;
        assert twoEqualProducts(new int[] {3, 1, 6, 8, 4}, 24);
        assert !twoEqualProducts(new int[] {2, 5, 3, 7}, 15);
        int count = 0;
        for (int set = 7; set < 64; set = nextWithSameCount(set)) { assert Integer.bitCount(set) == 3; count++; }
        assert count == 20;
        for (long s = 1; s <= 30; s++) {
            int n = 1 + (int) (s % 12);
            int[][] g = generators(n, s);
            int need = 20 * n;
            int want = quietestByTrying(g[0], g[1], need, 0, 0, 0);
            assert quietestByLists(g[0], g[1], need) == want;
            assert quietestByCounting(g[0], g[1], need) == want;
            assert quietestByTotals(g[0], g[1], need) == want;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] g = generators(20, 212);
        int need = 300;
        work = 0;
        int a = quietestByLists(g[0], g[1], need);
        System.out.println("20 generators, lists: noise " + a + " after " + work + " list steps");
        work = 0;
        int b = quietestByCounting(g[0], g[1], need);
        System.out.println("counting: noise " + b + " after " + work + " bit reads");
        work = 0;
        int c = quietestByTotals(g[0], g[1], need);
        System.out.println("totals from smaller sets: noise " + c + " after " + work + " additions");
        int[][] h = generators(24, 213);
        work = 0;
        long t = System.nanoTime();
        int d = quietestByTotals(h[0], h[1], 380);
        System.out.println("24 generators: noise " + d + " after " + work + " additions, "
            + (System.nanoTime() - t) / 1_000_000 + " ms");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Is item i in the set | bits-as-flags | `BitsAsFlags.has` |
| Add item i to the set | bits-as-flags | `BitsAsFlags.with` |
| Take item i out of the set | bits-as-flags | `BitsAsFlags.without` |
| The generators | new | `SubsetsViaBitmask.generators` |
| First try: every set as a list | new | `SubsetsViaBitmask.allSetsAsLists` |
| First try: the quietest set from the lists | new | `SubsetsViaBitmask.quietestByLists` |
| Count from 0 and read the bits | new | `SubsetsViaBitmask.quietestByCounting` |
| Each set's total from a smaller set | new | `SubsetsViaBitmask.totalsOfEverySet` |
| The quietest set from the totals | new | `SubsetsViaBitmask.quietestByTotals` |
| The next set with the same number of items | new | `SubsetsViaBitmask.nextWithSameCount` |
| Maximum Points in an Archery Competition | new | `SubsetsViaBitmask.archery` |
| Maximum Rows Covered by Columns | new | `SubsetsViaBitmask.rowsCovered` |
| Maximum Number of Achievable Transfer Requests | new | `SubsetsViaBitmask.transferRequests` |
| Maximum Good People Based on Statements | new | `SubsetsViaBitmask.goodPeople` |
| Maximum Score Words Formed by Letters | new | `SubsetsViaBitmask.wordScore` |
| Partition Array into Two Equal Product Subsets | new | `SubsetsViaBitmask.twoEqualProducts` |


## What it costs

Counting holds one number at a time, but it reads all 20 bits of every set: 20,971,520 reads, the same work as the lists with none of the memory. Building each total from a smaller set takes one addition per set: 2,097,150 additions for power and noise together, ten times fewer, with one total kept per set. With 24 generators that came to 33,554,430 additions and about a tenth of a second. Every way still visits all 2^n sets, so each new generator doubles the work, and 40 generators would be out of reach.


## Where it came from

Reading the binary digits of a count as a list of yes-or-no choices is folklore among programmers, with no first user recorded [label: folklore].

The step to the next number with the same count of ones, used here to list only the sets of exactly k columns, is item 175 of the MIT memo HAKMEM, credited to Bill Gosper [label: documented] [src: M. Beeler, R. W. Gosper and R. Schroeppel, HAKMEM, MIT AI Memo 239, 1972, item 175].

Taking away the lowest chosen item to reach a smaller set, counted earlier, is a common way to fill a table over all sets [label: unknown].


## Unlocked

- LC 2212 Maximum Points in an Archery Competition · anchor
- LC 1601 Maximum Number of Achievable Transfer Requests · structure
- LC 2172 Maximum AND Sum of Array · structure
- LC 2152 Minimum Number of Lines to Cover Points · structure
- LC 2174 Remove All Ones With Row and Column Flips II · structure
- LC 1255 Maximum Score Words Formed by Letters · constraint
- LC 2151 Maximum Good People Based on Statements · constraint
- LC 2397 Maximum Rows Covered by Columns · constraint
- LC 3566 Partition Array into Two Equal Product Subsets · constraint
- LC 1617 Count Subtrees With Max Distance Between Cities · combo
- LC 1986 Minimum Number of Work Sessions to Finish the Tasks · combo
- LC 1994 The Number of Good Subsets · combo
- LC 2959 Number of Possible Sets of Closing Branches · combo
- LC 3276 Select Cells in Grid With Maximum Score · combo
- LC 3283 Maximum Number of Moves to Kill All Pawns · combo
- LC 3376 Minimum Time to Break Locks I · combo
- LC 3435 Frequencies of Shortest Supersequences · combo
- LC 3530 Maximum Profit from Valid Topological Order in DAG · combo
- LC 3533 Concatenated Divisibility · combo
- LC 3615 Longest Palindromic Path in Graph · combo
- LC 3646 Next Special Palindrome Number · combo
- LC 2184 Number of Ways to Build Sturdy Brick Wall · combo
- LC 2403 Minimum Time to Kill All Monsters · combo
- LC 2992 Number of Self-Divisible Permutations · combo
- LC 3910 Count Connected Subgraphs with Even Node Sum · combo


## The hook

Taking away the lowest one bit has met us before, on the race office's board, where it carried a running total along a single row. The fair's ground, though, is not a row. It is a grid of 1,000 by 1,000 plots, ticket sales in each plot change all evening, and the organisers keep asking how many tickets were sold inside some rectangle of the ground. Can the lowest-bit trick carry a whole grid?
