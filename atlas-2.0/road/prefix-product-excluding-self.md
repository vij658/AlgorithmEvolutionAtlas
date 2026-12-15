---
stop: prefix-product-excluding-self
title: Prefix product excluding self
class: PrefixProductExcludingSelf
builds_on: one-pass-over-the-row
ideas: I-A0037 I-A0056
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fair's lights hang on one long string of 20 lamps. Each lamp has a factor: 1 for a normal lamp, 2 or 3 for a bright one, -1 for a lamp wired the wrong way round, and 0 for a lamp that has burnt out, which this evening is lamp 7. The crew's test box can switch off one lamp at a time, and for each lamp they want to know what the rest of the string gives while it is off: the product of every factor except that lamp's own.

## In hand

One pass over the row, with its habit of carrying one number along the row and its check on the sign of a product: OnePassOverTheRow.signOfProduct says whether a row multiplies to something positive, negative or zero, stopping early at a zero. Multiplication, and a row of numbered boxes to write answers into.

## First try

For each lamp, multiply all the other lamps together. Twenty lamps, nineteen factors each: 380 multiplications. It gives every answer. Every lamp except lamp 7 sees 0, because the burnt-out lamp is still in their string. Lamp 7, switched off, sees the product of the other nineteen, which is -12.

## The wall

For a string of 100,000 lamps the first try needs nearly 10 billion multiplications, and each lamp's answer repeats almost all of its neighbour's work. The obvious shortcut is to multiply the whole string once and divide by each lamp's own factor. On a string with no dead lamp that is right: 2, 3, 4, 5 multiply to 120, and 120 divided by each gives 60, 40, 30, 24. On the fair's string it fails twice over. The whole product is 0, so it loses the -12 that lamp 7 should see, and dividing by lamp 7's own factor is dividing by zero, which Java refuses with an error. Division can only undo a multiplication that can be undone, and multiplying by zero cannot.

## The turn

Split the others in two: the lamps before this one and the lamps after it. Their product is the answer, and neither half contains the lamp itself, so there is nothing to divide out.

The lamps before each lamp come from one pass from the left with a running product. The order inside the step is the whole trick: first write the running product into the lamp's box, then multiply in the lamp's own factor. So box i holds everything strictly before lamp i, box 0 holds 1, and the running product never includes the lamp whose box it is writing. The lamps after come the same way from the right.

To save a second row of boxes, do the pass from the left into the answer boxes, then walk back from the right carrying a single running product of the lamps after, multiplying it into each box before multiplying in that lamp's factor. Each box ends up holding before times after. On the fair's string that is 60 multiplications, three per lamp, and lamp 7's box holds -12 while every other box holds 0, without a single division.

A grid works the same way once it is read as one row in reading order, cell (r, c) at place r × cols + c. When the products grow too large, keep each one below a modulus after every multiplication; the two passes do not care.

## The tool

```java
public class PrefixProductExcludingSelf {
    public static long multiplications;

    // The lighting crew's string: 20 lamps with factors -1, 1, 2 or 3, and lamp 7 burnt out (factor 0).
    public static long[] lamps() {
        long[] f = new long[20];
        long r = 5;
        for (int i = 0; i < f.length; i++) {
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            f[i] = new long[]{-1, 1, 2, 3}[(int) (r / 65_536 % 4)];
        }
        f[7] = 0;
        return f;
    }

    // The first try: for each lamp, multiply all the others afresh.
    public static long[] othersByRecomputing(long[] f) {
        long[] out = new long[f.length];
        for (int i = 0; i < f.length; i++) {
            long p = 1;
            for (int j = 0; j < f.length; j++) if (j != i) { p *= f[j]; multiplications++; }
            out[i] = p;
        }
        return out;
    }

    // The shortcut that needs division: the whole product divided by the lamp's own factor.
    // Breaks on a factor of zero.
    public static long[] othersByDividing(long[] f) {
        long whole = 1;
        for (long x : f) whole *= x;
        long[] out = new long[f.length];
        for (int i = 0; i < f.length; i++) out[i] = whole / f[i];
        return out;
    }

    // Each box gets the product of everything strictly before it: write the running product first,
    // then multiply in the box's own item.
    public static long[] productsBefore(long[] f) {
        long[] out = new long[f.length];
        long running = 1;
        for (int i = 0; i < f.length; i++) {
            out[i] = running;
            running *= f[i];
            multiplications++;
        }
        return out;
    }

    // The same from the right: everything strictly after each box.
    public static long[] productsAfter(long[] f) {
        long[] out = new long[f.length];
        long running = 1;
        for (int i = f.length - 1; i >= 0; i--) {
            out[i] = running;
            running *= f[i];
            multiplications++;
        }
        return out;
    }

    // Everything but itself, without division: the products before, then a pass from the right that
    // multiplies in the products after, kept in one running number.
    public static long[] productOfOthers(long[] f) {
        long[] out = productsBefore(f);
        long after = 1;
        for (int i = f.length - 1; i >= 0; i--) {
            out[i] *= after;
            after *= f[i];
            multiplications += 2;
        }
        return out;
    }

    // Before any of it, the crew's quick question from One pass over the row: is the whole string's
    // product positive, negative or zero?
    public static int wholeStringSign(int[] f) {
        return OnePassOverTheRow.signOfProduct(f);
    }

    // A grid where each cell gets the product of every other cell, kept below a modulus.
    // Read the grid as one row in reading order (cell r, c is place r * cols + c) and do the same two passes.
    public static int[][] productGrid(int[][] g, int mod) {
        int rows = g.length, cols = g[0].length, n = rows * cols;
        int[][] out = new int[rows][cols];
        long running = 1;
        for (int i = 0; i < n; i++) {
            out[i / cols][i % cols] = (int) running;
            running = running * (g[i / cols][i % cols] % mod) % mod;
        }
        running = 1;
        for (int i = n - 1; i >= 0; i--) {
            out[i / cols][i % cols] = (int) (out[i / cols][i % cols] * running % mod);
            running = running * (g[i / cols][i % cols] % mod) % mod;
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        long[] f = lamps();
        multiplications = 0;
        long[] slow = othersByRecomputing(f);
        assert multiplications == 20 * 19;
        multiplications = 0;
        long[] fast = productOfOthers(f);
        assert java.util.Arrays.equals(slow, fast) && multiplications == 60;
        boolean broke = false;
        try { othersByDividing(f); } catch (ArithmeticException e) { broke = true; }
        assert broke;
        for (int i = 0; i < 20; i++) if (i != 7) assert fast[i] == 0;
        assert fast[7] == -12;
        assert java.util.Arrays.equals(productOfOthers(new long[]{2, 3, 4, 5}), new long[]{60, 40, 30, 24});
        assert java.util.Arrays.equals(productsBefore(new long[]{2, 3, 4}), new long[]{1, 2, 6});
        assert java.util.Arrays.equals(productsAfter(new long[]{2, 3, 4}), new long[]{12, 4, 1});
        assert java.util.Arrays.equals(othersByDividing(new long[]{2, 3, 4, 5}), new long[]{60, 40, 30, 24});
        assert wholeStringSign(new int[]{-1, 2, -3}) == 1 && wholeStringSign(new int[]{4, 0}) == 0;
        assert java.util.Arrays.deepEquals(productGrid(new int[][]{{1, 2}, {3, 4}}, 12_345), new int[][]{{24, 12}, {8, 6}});
        assert productGrid(new int[][]{{12_345}, {2}, {1}}, 12_345)[0][0] == 2 && productGrid(new int[][]{{12_345}, {2}, {1}}, 12_345)[1][0] == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        long[] f = lamps();
        System.out.println(java.util.Arrays.toString(f));
        multiplications = 0;
        othersByRecomputing(f);
        long slow = multiplications;
        multiplications = 0;
        long[] fast = productOfOthers(f);
        System.out.println("lamp 7 sees " + fast[7] + "; recomputing " + slow + " multiplications, two passes " + multiplications);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: multiply all the others afresh for each lamp | new | `PrefixProductExcludingSelf.othersByRecomputing` |
| The shortcut: the whole product over the lamp's own factor | new | `PrefixProductExcludingSelf.othersByDividing` |
| Write the running product, then multiply in the item | new | `PrefixProductExcludingSelf.productsBefore` |
| The same from the right | new | `PrefixProductExcludingSelf.productsAfter` |
| Before times after, without division | new | `PrefixProductExcludingSelf.productOfOthers` |
| Is the whole string positive, negative or zero | one-pass-over-the-row | `OnePassOverTheRow.signOfProduct` |
| The crew's quick check | new | `PrefixProductExcludingSelf.wholeStringSign` |
| A grid read as one row, kept below a modulus | new | `PrefixProductExcludingSelf.productGrid` |

## What it costs

The first try costs n(n - 1) multiplications. The two passes cost about 3n: n for the products before, and two per lamp on the way back. Memory is the answer row itself and one running number. Dividing would have cost about 2n but needs every factor to be nonzero, and with whole numbers it also needs the division to come out exact. The grid version costs the same per cell, plus a remainder after each multiplication.

## Where it came from

Products of everything before each place are the multiplicative twin of running sums, which bookkeepers kept long before programs. [label: folklore]

Combining a pass from the left with a pass from the right to leave each place out is a common technique in programming practice, known from interview and contest problems; I know no first source. [label: unknown]

## Unlocked

- LC 238 Product of Array Except Self · anchor
- LC 2906 Construct Product Matrix · structure

## The hook

Back at the café, the owner still has her question from the sliding window: what is the shortest run of minutes that took at least £500? A window of fixed width cannot answer it, because the width is the thing she wants. Each run that is long enough suggests a shorter one inside it, and each run that is too short needs to stretch.
