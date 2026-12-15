---
stop: every-pair-once
title: Every pair once
class: EveryPairOnce
builds_on: carry
ideas: I-W0003
borrows:
status: draft
date: 2026-12-15
---

## The scene

Twelve winners stand on the stage at the prize-giving, and the organiser wants each of them to shake hands with every other winner exactly once, with a photograph of every handshake for the club newsletter. The photographer asks for a list before she starts, so she can tick the pictures off as she takes them. The list should have 66 lines. If it has 132, she takes every picture twice and runs out of memory card; if it has one line too few, somebody goes home without their photo. This chapter is about writing that list, and every list like it, without a pair missed or doubled.

## In hand

Everything so far has walked a row with one finger: a running total, a running best, a single pass that looks at each box once. In Valid palindrome and Swap two boxes you held two fingers at once, but they moved toward each other and met in the middle, so they never saw most pairs. And from Carry the one you have `addStrings`, which adds two numbers written as long digit strings.

## First try

Two fingers, each sweeping the whole row. The first finger points at winner i, the second sweeps over every winner j, and whenever i and j differ, write down the pair. For 12 winners the loops look at 144 pairs, skip the 12 where a winner meets themselves, and write 132 lines.

## The wall

The list is twice as long as it should be. Alice with Ben is on it, and so is Ben with Alice, and the photographer cannot tell them apart. For a count you could halve the answer, but halving only works when the question does not care about order. Ask instead which pairs have the earlier winner's number dividing the later one's, or which earlier word is the start of a later word, and halving gives the wrong count. For 2,000 people the first try looks at 4,000,000 pairs to report 3,998,000 photographs, and a list cannot be halved without finding which half to keep.

## The turn

Make the second finger start one box after the first. When the first finger is at winner i, the second sweeps only the winners after i. Then a pair is written down only in the order earlier, later, so Alice with Ben appears once and Ben with Alice never, and nobody is paired with themselves. Winner 0 meets 11 others, winner 1 meets 10 new ones, and the last winner meets nobody new, because everyone already met them. That is 11 + 10 + ... + 1 = 66 handshakes.

The same rule stretches. A third finger that starts after the second visits every triple once. Two different rows, points and circles, need no starting rule at all, since a point is never a circle: every point meets every circle. And when order does matter, as in a + b = c where 3, 4 is not 4, 3, let both fingers sweep everything again. The question to ask before writing the loops is always the same: is the pair i, j the same thing as the pair j, i?

## The tool

```java
public class EveryPairOnce {
    public static long rounds;                           // pairs looked at

    // The first try: every i with every j, both fingers sweeping the whole row, skipping only i == j.
    public static long handshakesBothWays(int n) {
        long photos = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                rounds++;
                if (i != j) photos++;
            }
        return photos;
    }

    // The second finger starts one box after the first, so each pair i < j is met exactly once.
    public static int[][] pairs(int n) {
        int[][] out = new int[n * (n - 1) / 2][];
        int count = 0;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                rounds++;
                out[count++] = new int[]{i, j};
            }
        return out;
    }

    // Equal values at i < j, and i * j divisible by k.
    public static int equalAndDivisiblePairs(int[] nums, int k) {
        int count = 0;
        for (int i = 0; i < nums.length; i++)
            for (int j = i + 1; j < nums.length; j++)
                if (nums[i] == nums[j] && i * j % k == 0) count++;
        return count;
    }

    // Three fingers, each starting after the one before: every triple i < j < k once.
    public static int goodTriplets(int[] arr, int a, int b, int c) {
        int count = 0;
        int n = arr.length;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                if (Math.abs(arr[i] - arr[j]) > a) continue;
                for (int k = j + 1; k < n; k++)
                    if (Math.abs(arr[j] - arr[k]) <= b && Math.abs(arr[i] - arr[k]) <= c) count++;
            }
        return count;
    }

    // Triples a, b, c up to n with a * a + b * b == c * c. Here order counts, so both fingers sweep everything.
    public static int squareSumTriples(int n) {
        int count = 0;
        for (int a = 1; a <= n; a++)
            for (int b = 1; b <= n; b++)
                for (int c = 1; c <= n; c++)
                    if (a * a + b * b == c * c) count++;
        return count;
    }

    // Pairs from two different rows: every point against every circle.
    public static int[] pointsInsideCircles(int[][] points, int[][] circles) {
        int[] answer = new int[circles.length];
        for (int q = 0; q < circles.length; q++)
            for (int[] p : points) {
                int dx = p[0] - circles[q][0], dy = p[1] - circles[q][1];
                if (dx * dx + dy * dy <= circles[q][2] * circles[q][2]) answer[q]++;
            }
        return answer;
    }

    // For every pair of towns: roads at the first plus roads at the second, minus one if a road joins them.
    public static int bestPairOfTowns(int towns, int[][] roads) {
        int[] degree = new int[towns];
        boolean[][] joined = new boolean[towns][towns];
        for (int[] r : roads) {
            degree[r[0]]++;
            degree[r[1]]++;
            joined[r[0]][r[1]] = joined[r[1]][r[0]] = true;
        }
        int best = 0;
        for (int i = 0; i < towns; i++)
            for (int j = i + 1; j < towns; j++)
                best = Math.max(best, degree[i] + degree[j] - (joined[i][j] ? 1 : 0));
        return best;
    }

    // n sweets for three children, at most limit each: choose the first two, and the third takes what is left.
    public static int shareSweets(int n, int limit) {
        int ways = 0;
        for (int first = 0; first <= limit; first++)
            for (int second = 0; second <= limit; second++) {
                int third = n - first - second;
                if (third >= 0 && third <= limit) ways++;
            }
        return ways;
    }

    // Word i is both the start and the end of a later word j.
    public static int prefixAndSuffixPairs(String[] words) {
        int count = 0;
        for (int i = 0; i < words.length; i++)
            for (int j = i + 1; j < words.length; j++)
                if (words[j].startsWith(words[i]) && words[j].endsWith(words[i])) count++;
        return count;
    }

    // Two amounts, written as long digit strings, that add up to exactly the target: each pair added by the carry.
    public static int[] twoAmountsMaking(String[] amounts, String target) {
        for (int i = 0; i < amounts.length; i++)
            for (int j = i + 1; j < amounts.length; j++) {
                rounds++;
                if (Carry.addStrings(amounts[i], amounts[j]).equals(target)) return new int[]{i, j};
            }
        return null;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        rounds = 0;
        assert handshakesBothWays(12) == 132 && rounds == 144;
        rounds = 0;
        int[][] p = pairs(12);
        assert p.length == 66 && rounds == 66 && p[0][1] == 1 && p[65][0] == 10 && p[65][1] == 11;
        assert equalAndDivisiblePairs(new int[]{3, 1, 2, 2, 2, 1, 3}, 2) == 4;
        assert goodTriplets(new int[]{3, 0, 1, 1, 9, 7}, 7, 2, 3) == 4;
        assert squareSumTriples(5) == 2 && squareSumTriples(10) == 4;
        int[] inside = pointsInsideCircles(new int[][]{{1, 3}, {3, 3}, {5, 3}, {2, 2}}, new int[][]{{2, 3, 1}, {4, 3, 1}, {1, 1, 2}});
        assert inside[0] == 3 && inside[1] == 2 && inside[2] == 2;
        assert bestPairOfTowns(4, new int[][]{{0, 1}, {0, 3}, {1, 2}, {1, 3}}) == 4;
        assert shareSweets(5, 2) == 3 && shareSweets(3, 3) == 10;
        assert prefixAndSuffixPairs(new String[]{"a", "aba", "ababa", "aa"}) == 4;
        String[] vouchers = {"7999999999999999999", "1250000000000000000", "2000000000000000001", "5000000000000000000"};
        int[] found = twoAmountsMaking(vouchers, "10000000000000000000");
        assert found[0] == 0 && found[1] == 2;
    }

    public static void main(String[] args) {
        selfCheck();
        rounds = 0;
        long both = handshakesBothWays(2_000);
        long seen = rounds;
        rounds = 0;
        int once = pairs(2_000).length;
        System.out.println("2,000 people: " + both + " photos both ways after " + seen + " looks; " + once + " pairs after " + rounds + " looks");
        rounds = 0;
        pairs(12);
        System.out.println("12 winners: " + rounds + " handshakes");
        System.out.println("triples a*a + b*b = c*c up to 10: " + squareSumTriples(10) + "; 5 sweets, at most 2 each: " + shareSweets(5, 2));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: both fingers sweep the whole row | new | `EveryPairOnce.handshakesBothWays` |
| The second finger starts after the first | new | `EveryPairOnce.pairs` |
| Equal values whose positions multiply to a multiple of k | new | `EveryPairOnce.equalAndDivisiblePairs` |
| A third finger after the second: every triple once | new | `EveryPairOnce.goodTriplets` |
| Order counts, so every finger sweeps everything | new | `EveryPairOnce.squareSumTriples` |
| Two different rows: every point against every circle | new | `EveryPairOnce.pointsInsideCircles` |
| Every pair of towns, roads counted first | new | `EveryPairOnce.bestPairOfTowns` |
| Choose two shares, the third is what is left | new | `EveryPairOnce.shareSweets` |
| An earlier word at both ends of a later one | new | `EveryPairOnce.prefixAndSuffixPairs` |
| Add each pair of long amounts with the carry | carry | `Carry.addStrings` |
| Two vouchers that make exactly the target | new | `EveryPairOnce.twoAmountsMaking` |

## What it costs

Every pair once costs n times (n minus 1), over two, looks: 66 for 12 winners and 1,999,000 for 2,000 people, half the 4,000,000 of the first try. That still grows with the square of the row: 100,000 items have 4,999,950,000 pairs, far too many to visit. A third finger brings it to about n cubed over six. So this is the tool for short rows, and for checking a faster method on small inputs.

## Where it came from

The number of pairs that can be chosen from n things, n times (n minus 1) over two, is the binomial coefficient written as n choose 2. Rules for these counts were known in India by the sixth century, and Blaise Pascal set them out in his treatise on the arithmetical triangle, published in 1665 [label: documented] [src: Wikipedia, Binomial coefficient].

Starting the inner loop one past the outer one is a habit every programmer picks up early, and no one is credited with it [label: folklore].

## Unlocked

- LC 2176 Count Equal and Divisible Pairs in an Array · anchor
- LC 1534 Count Good Triplets · anchor
- LC 1925 Count Square Sum Triples · anchor
- LC 1828 Queries on Number of Points Inside a Circle · anchor
- LC 4111 Count Consistent Subarrays I · anchor
- LC 1615 Maximal Network Rank · structure
- LC 2928 Distribute Candies Among Children I · structure
- LC 2932 Maximum Strong Pair XOR I · structure
- LC 3162 Find the Number of Good Pairs I · structure
- LC 3197 Find the Minimum Area to Cover All Ones II · structure
- LC 4056 Number of Intersecting Interval Pairs I · structure
- LC 2903 Find Indices With Index and Value Difference I · constraint
- LC 2970 Count the Number of Incremovable Subarrays I · constraint
- LC 3015 Count the Number of Houses at a Certain Distance I · constraint
- LC 3095 Shortest Subarray With OR at Least K I · constraint
- LC 3258 Count Substrings That Satisfy K-Constraint I · constraint
- LC 3737 Count Subarrays With Majority Element I · constraint
- LC 2782 Number of Unique Categories · constraint
- LC 750 Number Of Corner Rectangles · combo
- LC 1453 Maximum Number of Darts Inside of a Circular Dartboard · combo
- LC 2232 Minimize Result by Adding Parentheses to Expression · combo
- LC 2763 Sum of Imbalance Numbers of All Subarrays · combo
- LC 3042 Count Prefix and Suffix Pairs I · combo
- LC 3411 Maximum Subarray With Equal Products · combo
- LC 982 Triples with Bitwise AND Equal To Zero · combo

## The hook

The photographer's 66 came from adding 11 + 10 + 9 and so on down to 1. Next year the club expects 300 winners, and she would rather not add 299 numbers on her phone to know how many memory cards to buy. Is there a way to get the sum of every whole number from 1 to n in one step, however large n is?
