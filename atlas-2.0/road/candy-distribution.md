---
stop: candy-distribution
title: Candy distribution
class: CandyDistribution
builds_on: one-pass-over-the-row
ideas: I-A0609
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

At the depot's family day, 12 children stand in a row, each with a score from the treasure hunt: 4, 6, 6, 3, 2, 5, 8, 8, 7, 1, 2, 9. Every child gets at least one sweet, and a child who scored higher than a neighbour must get more sweets than that neighbour. Equal scores need nothing. The organiser wants to buy as few sweets as possible. Next year the whole school of 2,000 children comes, and the organiser wants a method that settles the count before the shopping trip.


## In hand

From stop 10 (one pass over the row) a single walk that settles a question about the whole row, carrying what it needs from the box before. And a walk can run from either end.


## First try

Give every child one sweet. Then walk along the row and fix any child who has too few compared with a lower scored neighbour, giving one more than that neighbour, and keep walking until a whole walk changes nothing.


## The wall

Each fix can break the child before it, so the fixes ripple back one place per walk. For 2,000 children whose scores fall from left to right, it takes 2,000 walks over the row, four million looks, to settle at 2,001,000 sweets. A single walk from the left only sees the left neighbour.


## The turn

Split the rule in two. Walking from the left, each child needs one more than the left neighbour if scored higher, otherwise one. Walking from the right, the same for the right neighbour. Each walk alone is right for its own half of the rule, and both counts are as small as their half allows. So each child takes the larger of the two counts, which meets both halves and is no more than either half forces. Twelve children get 25 sweets; 2,000 falling scores take two sweeps.


## The tool

```java
import java.util.Arrays;

public class CandyDistribution {

    public static long passes = 0;

    // First try: start everyone at one and keep fixing any child who has too few, until nothing changes.
    public static int sweetsByFixing(int[] rating) {
        int n = rating.length;
        int[] got = new int[n];
        Arrays.fill(got, 1);
        boolean changed = true;
        passes = 0;
        while (changed) {
            changed = false;
            passes++;
            for (int i = 0; i < n; i++) {
                if (i > 0 && rating[i] > rating[i - 1] && got[i] <= got[i - 1]) {
                    got[i] = got[i - 1] + 1;
                    changed = true;
                }
                if (i + 1 < n && rating[i] > rating[i + 1] && got[i] <= got[i + 1]) {
                    got[i] = got[i + 1] + 1;
                    changed = true;
                }
            }
        }
        int total = 0;
        for (int g : got) total += g;
        return total;
    }

    // The turn: one sweep from the left for the left neighbour, one from the right for the right,
    // and each child takes the larger of the two counts.
    public static int[] sweets(int[] rating) {
        int n = rating.length;
        int[] left = new int[n], right = new int[n], got = new int[n];
        for (int i = 0; i < n; i++) left[i] = i > 0 && rating[i] > rating[i - 1] ? left[i - 1] + 1 : 1;
        for (int i = n - 1; i >= 0; i--) right[i] = i + 1 < n && rating[i] > rating[i + 1] ? right[i + 1] + 1 : 1;
        for (int i = 0; i < n; i++) got[i] = Math.max(left[i], right[i]);
        return got;
    }

    public static int candy(int[] ratings) {
        int total = 0;
        for (int g : sweets(ratings)) total += g;
        return total;
    }

    // ---- the checks (not part of the tool)

    private static boolean fair(int[] r, int[] g) {
        for (int i = 0; i < r.length; i++) {
            if (g[i] < 1) return false;
            if (i > 0 && r[i] > r[i - 1] && g[i] <= g[i - 1]) return false;
            if (i + 1 < r.length && r[i] > r[i + 1] && g[i] <= g[i + 1]) return false;
        }
        return true;
    }

    public static void selfCheck() {
        assert candy(new int[] {1, 0, 2}) == 5;
        assert candy(new int[] {1, 2, 2}) == 4;
        assert candy(new int[] {1}) == 1;
        assert candy(new int[] {5, 4, 3, 2, 1}) == 15;
        assert candy(new int[] {1, 3, 4, 5, 2}) == 11;

        long seed = 29;
        for (int round = 0; round < 500; round++) {
            int n = 1 + round % 10;
            int[] r = new int[n];
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                r[i] = (int) ((seed >>> 16) % 4);
            }
            int[] g = sweets(r);
            assert fair(r, g);
            assert candy(r) == sweetsByFixing(r);
            // nothing smaller is fair: lowering any one child breaks a rule
            for (int i = 0; i < n; i++) {
                g[i]--;
                assert !fair(r, g);
                g[i]++;
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] row = new int[2000];
        for (int i = 0; i < row.length; i++) row[i] = row.length - i;
        int slow = sweetsByFixing(row);
        System.out.println("2,000 children falling: " + String.format("%,d", slow) + " sweets after " + passes + " passes");
        System.out.println("two sweeps: " + String.format("%,d", candy(row)) + " sweets");
        int[] hunt = {4, 6, 6, 3, 2, 5, 8, 8, 7, 1, 2, 9};
        System.out.println("12 children: " + Arrays.toString(sweets(hunt)) + " = " + candy(hunt));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: fix until nothing changes | new | `CandyDistribution.sweetsByFixing` |
| A sweep from each side, the larger count | new | `CandyDistribution.sweets` |
| Candy | new | `CandyDistribution.candy` |


## What it costs

Two walks over the n children and a third to take the larger count, with two rows of n counts to hold the two sweeps.


## Where it came from

The two sweep solution to this sweet sharing puzzle is a common greedy exercise in programming practice, with no single source [label: folklore].


## Unlocked

- LC 135 Candy · anchor


## The hook

Two drivers split the year's bonus envelopes, laid out in a row on the table. They take turns, and each turn a driver takes one envelope from either end of the row. Both play their best. The first driver wants to know before starting whether going first can win. Trying every line of play doubles with each envelope. Is there a table that knows?
