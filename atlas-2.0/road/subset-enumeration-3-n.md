---
stop: subset-enumeration-3-n
title: Subset enumeration 3^n
class: SubsetEnumeration3N
builds_on: subsets-via-bitmask 2d-prefix-sum
ideas: I-A0482 I-A0498
borrows: Arrays HashMap Map
status: draft
date: 2026-12-15
---

## The scene

The tile yard sells 12 kinds of tile, and every set of kinds has a listed bundle price: a box of red and blue together, a box of red, blue and slate, and so on, 4,095 bundles in all. The prices are not consistent, so a set of kinds can sometimes be bought more cheaply as two smaller bundles than as its own. The clerk wants, for every set of kinds, the cheapest way to buy it, whether as its listed bundle or split into pieces, so the order desk can quote any customer at once. The yard plans to grow to 16 kinds and then 18. A second question waits: the yard has 100,000 past orders, each a set of kinds, and for every set the clerk wants to know how many past orders would have fitted inside it.


## In hand

From stop 212 (subsets via bitmask) a set of kinds written as the bits of one number, every set visited by counting from 0 to 2 to the n minus 1, and the total of every set built from the set without its lowest kind. From stop 90 (2D prefix sum) adding up a block by folding in one axis at a time.


## First try

Fill a box per set, smallest first. A set's cheapest price is its listed price, or the cheapest of its splits into a part and the rest, both already boxed. To find the parts, go through all the sets and keep those that sit inside this one.


## The wall

With 12 kinds, looking at all sets for each set is 16,769,025 pairs, and almost all of them are thrown away because the second set is not inside the first. With 14 kinds it is 268,402,689 pairs, and with 18 kinds it would be 68 billion. A set of 3 kinds has only 8 subsets, yet the search looks at all 4,096 sets to find them.


## The turn

Step through the subsets of a set directly. Start from the set itself and move to (sub minus 1) and set: subtracting one clears the lowest bit of sub and sets every bit below it, and the and keeps only bits of the set, so the result is the next smaller subset, every time, until it reaches zero. Now count the steps over all sets together. For each kind, a pair of a set and one of its subsets either has the kind in both, in the set only, or in neither, three choices per kind, so all the pairs number 3 to the n, not 4 to the n. For the past orders, even 3 to the n can be beaten: fold in one kind at a time, as a two-dimensional prefix sum folds in one axis at a time, adding to each set with the kind the box of the same set without it. After every kind is folded, each box holds the orders inside its set, in n times 2 to the n steps.


## The tool

```java
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class SubsetEnumeration3N {
    public static long steps;                            // pairs of sets looked at, to count the work

    // The yard's price list: a bundle of kinds costs the sum of its kinds' prices less a discount that grows with
    // the bundle, plus a fixed packing fee, from a seed. Kinds are bits of the set.
    public static int[] bundlePrices(int kinds, long seed) {
        int[] each = new int[kinds];
        for (int k = 0; k < kinds; k++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            each[k] = 20 + (int) ((seed >>> 16) % 80);
        }
        int[] sum = SubsetsViaBitmask.totalsOfEverySet(each);
        int[] price = new int[1 << kinds];
        for (int set = 1; set < 1 << kinds; set++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int size = Integer.bitCount(set);
            price[set] = sum[set] - (int) ((seed >>> 16) % (8 * size + 1)) + 30;
        }
        return price;
    }

    // First try: for each set, look at every set and keep those inside it as one half of a split.
    public static int[] cheapestByLookingAtAll(int[] price) {
        int full = price.length;
        int[] best = new int[full];
        for (int set = 1; set < full; set++) {
            best[set] = price[set];
            for (int sub = 1; sub < full; sub++) {
                steps++;
                if ((sub & set) == sub && sub != set) best[set] = Math.min(best[set], best[sub] + best[set ^ sub]);
            }
        }
        return best;
    }

    // The turn: step only through the subsets of the set, by sub = (sub - 1) & set, which lands on the next
    // smaller subset every time. Over all sets each kind is in the set and the sub, in the set only, or in
    // neither: three choices per kind, so 3 to the n steps in all.
    public static int[] cheapest(int[] price) {
        int full = price.length;
        int[] best = new int[full];
        for (int set = 1; set < full; set++) {
            best[set] = price[set];
            for (int sub = (set - 1) & set; sub > 0; sub = (sub - 1) & set) {
                steps++;
                best[set] = Math.min(best[set], best[sub] + best[set ^ sub]);
            }
        }
        return best;
    }

    // How many orders fit inside each set, by listing every subset of every set.
    public static int[] fitsBySubsets(int[] orders, int kinds) {
        int[] count = new int[1 << kinds], inside = new int[1 << kinds];
        for (int o : orders) count[o]++;
        for (int set = 0; set < 1 << kinds; set++)
            for (int sub = set; ; sub = (sub - 1) & set) {
                steps++;
                inside[set] += count[sub];
                if (sub == 0) break;
            }
        return inside;
    }

    // Sum over subsets: fold in one kind at a time, as a two-dimensional prefix sum folds in one axis at a time.
    // After kind k, box [set] holds the orders that agree with set outside kinds 0 .. k and lie inside it there.
    public static int[] fitsByFolding(int[] orders, int kinds) {
        int[] inside = new int[1 << kinds];
        for (int o : orders) inside[o]++;
        for (int k = 0; k < kinds; k++)
            for (int set = 0; set < 1 << kinds; set++) {
                steps++;
                if ((set >> k & 1) == 1) inside[set] += inside[set ^ 1 << k];
            }
        return inside;
    }

    // Maximum Product of Two Integers With No Common Bits: for every mask, the largest number inside it, by
    // folding; then each number pairs with the largest inside its complement.
    public static long maxProduct(int[] nums) {
        int bits = 1;
        for (int x : nums) while (x >= 1 << bits) bits++;
        int full = (1 << bits) - 1;
        int[] largest = new int[1 << bits];
        for (int x : nums) largest[x] = Math.max(largest[x], x);
        for (int k = 0; k < bits; k++)
            for (int set = 0; set <= full; set++)
                if ((set >> k & 1) == 1) largest[set] = Math.max(largest[set], largest[set ^ 1 << k]);
        long best = 0;
        for (int x : nums) best = Math.max(best, (long) x * largest[full ^ x]);
        return best;
    }

    // Number of Valid Words for Each Puzzle: tally the words by their set of letters; for each puzzle, step
    // through the subsets of its other six letters, each with the first letter added.
    public static int[] findNumOfValidWords(String[] words, String[] puzzles) {
        Map<Integer, Integer> tally = new HashMap<>();
        for (String w : words) {
            int m = 0;
            for (char ch : w.toCharArray()) m |= 1 << (ch - 'a');
            if (Integer.bitCount(m) <= 7) tally.merge(m, 1, Integer::sum);
        }
        int[] out = new int[puzzles.length];
        for (int i = 0; i < puzzles.length; i++) {
            int first = 1 << (puzzles[i].charAt(0) - 'a'), rest = 0;
            for (char ch : puzzles[i].substring(1).toCharArray()) rest |= 1 << (ch - 'a');
            rest &= ~first;
            for (int sub = rest; ; sub = (sub - 1) & rest) {
                out[i] += tally.getOrDefault(sub | first, 0);
                if (sub == 0) break;
            }
        }
        return out;
    }

    // Fair Distribution of Cookies: box [j][set] is the smallest largest share giving the bags in set to j
    // children; the last child takes some subset of the set.
    public static int distributeCookies(int[] cookies, int k) {
        int n = cookies.length;
        int[] sum = SubsetsViaBitmask.totalsOfEverySet(cookies);
        int[] box = Arrays.copyOf(sum, 1 << n);
        for (int j = 2; j <= k; j++) {
            int[] next = new int[1 << n];
            for (int set = 0; set < 1 << n; set++) {
                next[set] = box[set];
                for (int sub = set; sub > 0; sub = (sub - 1) & set)
                    next[set] = Math.min(next[set], Math.max(box[set ^ sub], sum[sub]));
            }
            box = next;
        }
        return box[(1 << n) - 1];
    }

    // Minimum Incompatibility: the groups of size n / k with no number twice, each with its max less min;
    // then the cheapest way to split everything into such groups, taking the group with the lowest item next.
    public static int minimumIncompatibility(int[] nums, int k) {
        int n = nums.length, size = n / k, inf = Integer.MAX_VALUE / 2;
        int[] cost = new int[1 << n];
        Arrays.fill(cost, inf);
        for (int set = 0; set < 1 << n; set++) {
            if (Integer.bitCount(set) != size) continue;
            int seen = 0, lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
            boolean ok = true;
            for (int i = 0; i < n && ok; i++)
                if ((set >> i & 1) == 1) {
                    if ((seen >> nums[i] & 1) == 1) ok = false;
                    seen |= 1 << nums[i];
                    lo = Math.min(lo, nums[i]); hi = Math.max(hi, nums[i]);
                }
            if (ok) cost[set] = hi - lo;
        }
        int[] best = new int[1 << n];
        Arrays.fill(best, inf);
        best[0] = 0;
        for (int set = 1; set < 1 << n; set++) {
            if (Integer.bitCount(set) % size != 0) continue;
            int low = Integer.lowestOneBit(set), restOf = set ^ low;
            for (int sub = restOf; ; sub = (sub - 1) & restOf) {
                int group = sub | low;
                if (cost[group] < inf && best[set ^ group] < inf)
                    best[set] = Math.min(best[set], best[set ^ group] + cost[group]);
                if (sub == 0) break;
            }
        }
        return best[(1 << n) - 1] >= inf ? -1 : best[(1 << n) - 1];
    }

    // Distribute Repeating Integers: only the counts of the distinct numbers matter. Box [i][set] says whether
    // the customers in set can be served from the first i counts; count i serves some subset of them.
    public static boolean canDistribute(int[] nums, int[] quantity) {
        Map<Integer, Integer> tally = new HashMap<>();
        for (int x : nums) tally.merge(x, 1, Integer::sum);
        int m = quantity.length;
        int[] need = SubsetsViaBitmask.totalsOfEverySet(quantity);
        boolean[] can = new boolean[1 << m];
        can[0] = true;
        for (int have : tally.values()) {
            boolean[] next = can.clone();
            for (int set = 1; set < 1 << m; set++)
                for (int sub = set; sub > 0 && !next[set]; sub = (sub - 1) & set)
                    if (need[sub] <= have && can[set ^ sub]) next[set] = true;
            can = next;
        }
        return can[(1 << m) - 1];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert maxProduct(new int[] {1, 2, 3, 4, 5, 6, 7}) == 12;
        assert maxProduct(new int[] {5, 6, 4}) == 0 && maxProduct(new int[] {64, 8, 32}) == 2048;
        assert Arrays.equals(findNumOfValidWords(
            new String[] {"aaaa", "asas", "able", "ability", "actt", "actor", "access"},
            new String[] {"aboveyz", "abrodyz", "abslute", "absoryz", "actresz", "gaswxyz"}), new int[] {1, 1, 3, 2, 4, 0});
        assert distributeCookies(new int[] {8, 15, 10, 20, 8}, 2) == 31;
        assert distributeCookies(new int[] {6, 1, 3, 2, 2, 4, 1, 2}, 3) == 7;
        assert minimumIncompatibility(new int[] {1, 2, 1, 4}, 2) == 4;
        assert minimumIncompatibility(new int[] {6, 3, 8, 1, 3, 1, 2, 2}, 4) == 6;
        assert minimumIncompatibility(new int[] {5, 3, 3, 6, 3, 3}, 3) == -1;
        assert !canDistribute(new int[] {1, 2, 3, 4}, new int[] {2});
        assert canDistribute(new int[] {1, 2, 3, 3}, new int[] {2}) && canDistribute(new int[] {1, 1, 2, 2}, new int[] {2, 2});
        int[] price = bundlePrices(8, 3);
        assert Arrays.equals(cheapest(price), cheapestByLookingAtAll(price));
        int[] orders = {0, 1, 3, 5, 7, 7, 2, 6};
        assert Arrays.equals(fitsBySubsets(orders, 3), fitsByFolding(orders, 3));
    }

    public static void main(String[] args) {
        selfCheck();
        for (int kinds : new int[] {12, 14}) {
            int[] price = bundlePrices(kinds, 255);
            steps = 0; int a = cheapestByLookingAtAll(price)[(1 << kinds) - 1]; long sa = steps;
            steps = 0; int b = cheapest(price)[(1 << kinds) - 1];
            System.out.println(kinds + " kinds: every set for " + a + " by looking at all (" + sa + " pairs), " + b + " by subsets (" + steps + " steps)");
        }
        for (int kinds : new int[] {16, 18}) {
            int[] price = bundlePrices(kinds, 255);
            steps = 0; long t0 = System.nanoTime(); int b = cheapest(price)[(1 << kinds) - 1];
            System.out.println(kinds + " kinds: " + b + " by subsets, " + steps + " steps, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        }
        int kinds = 16;
        int[] orders = new int[100_000];
        long seed = 255;
        for (int i = 0; i < orders.length; i++) { seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; orders[i] = (int) ((seed >>> 8) & 0xffff) & (int) ((seed >>> 12) & 0xffff); }
        steps = 0; int[] x = fitsBySubsets(orders, kinds); long sx = steps;
        steps = 0; int[] y = fitsByFolding(orders, kinds);
        System.out.println("100000 orders over 16 kinds: the same counts " + Arrays.equals(x, y) + ", " + sx + " steps by subsets, " + steps + " by folding; all kinds fit " + y[(1 << kinds) - 1]);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The total of every set of kinds | subsets-via-bitmask | `SubsetsViaBitmask.totalsOfEverySet` |
| The seeded bundle prices | new | `SubsetEnumeration3N.bundlePrices` |
| First try: every set looked at for every set | new | `SubsetEnumeration3N.cheapestByLookingAtAll` |
| Stepping through subsets by (sub - 1) and set | new | `SubsetEnumeration3N.cheapest` |
| Orders inside each set, by listing subsets | new | `SubsetEnumeration3N.fitsBySubsets` |
| Sum over subsets, one kind folded at a time | new | `SubsetEnumeration3N.fitsByFolding` |
| Maximum Product of Two Integers With No Common Bits | new | `SubsetEnumeration3N.maxProduct` |
| Number of Valid Words for Each Puzzle | new | `SubsetEnumeration3N.findNumOfValidWords` |
| Fair Distribution of Cookies | new | `SubsetEnumeration3N.distributeCookies` |
| Minimum Incompatibility | new | `SubsetEnumeration3N.minimumIncompatibility` |
| Distribute Repeating Integers | new | `SubsetEnumeration3N.canDistribute` |


## What it costs

Stepping through subsets takes 523,250 steps for 12 kinds, 4,750,202 for 14, 42,915,650 for 16 and 386,896,202 for 18, about 0.6 seconds: 3 to the n, against 4 to the n. Folding counts the orders inside every set of 16 kinds in 1,048,576 steps, against 43,046,721 by listing subsets.


## Where it came from

The step from sub to (sub minus 1) and set is a classic bit trick of the hackers' literature [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 4A, Combinatorial Algorithms Part 1, Addison-Wesley, 2011]. Summing over subsets one bit at a time is the zeta transform, known in contest circles as SOS dynamic programming [label: folklore].


## Unlocked

- LC 3670 Maximum Product of Two Integers With No Common Bits · anchor
- LC 1178 Number of Valid Words for Each Puzzle · combo
- LC 1655 Distribute Repeating Integers · combo
- LC 1681 Minimum Incompatibility · combo
- LC 2305 Fair Distribution of Cookies · combo
- LC 3444 Minimum Increments for Target Multiples in an Array · combo
- LC 3757 Number of Effective Subsequences · combo
- LC 3801 Minimum Cost to Merge Sorted Lists · combo
- LC 2002 Maximum Product of the Length of Two Palindromic Subsequences · combo
- LC 3594 Minimum Time to Transport All Individuals · combo


## The hook

The yard's lorry delivers over the hills, and its altimeter logs the road's height every ten metres, a million readings with no two neighbours equal. The driver wants a summit for the photograph: any reading higher than both readings beside it. Walking the log from the start finds one, but may read nearly all of it. Looking at one reading and the reading after it shows whether the road is climbing or falling there. If it is climbing, must a summit lie ahead, and can the search halve the log each time?
