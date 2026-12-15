---
stop: xor-cancels-itself
title: Xor cancels itself
class: XorCancelsItself
builds_on: one-pass-over-the-row prefix-sum-array
ideas: I-L0058 I-A0803 I-A0038
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fair's tickets come back in one box of 20,001. The printer was careless: almost every ticket number was printed twice, on two tickets, but one number was printed on a single ticket, and that ticket is the one that wins the closing prize. The numbers are not small. They run up to two billion, because the printer numbers tickets with a scrambled code so that they cannot be forged. The organisers want the lone number, and they want it before the band stops.

## In hand

One pass over the row, carrying one number along. Prefix sum array: the running total at every place, so that the sum of any stretch is the total at its end minus the total before its start. From First unique character there is also the tally: a box per possible number, counted in one pass.

## First try

Take the tickets one at a time, and for each one count its number across the whole box. A count of one means the lone ticket. In this box it is the ticket at place 12,001, number 1,234,567,891. To reach it, the first try reads the box 12,002 times: 240,052,002 looks.

## The wall

The tally from First unique character would do it in two passes, but it needs a box for every possible ticket number, and the numbers go up to 2,147,483,647: more than two billion boxes, eight gigabytes of counters for twenty thousand tickets. Sums do not help either. A running total of the box adds every pair in twice, and nothing about the total says which number is lonely, because many different boxes give the same total.

What is wanted is a way of combining numbers in which a number meeting its twin disappears, whatever came between them.

## The turn

That operation exists, and it is built into every computer: xor. Write both numbers in binary and compare them bit by bit; the result has a 1 wherever the two differ and a 0 wherever they agree. Three facts follow. A number xored with itself is 0, because it agrees with itself everywhere. A number xored with 0 is itself, because 0 changes nothing. And xor does not care about order or grouping, like addition: a ^ b ^ a can be regrouped as (a ^ a) ^ b, which is 0 ^ b, which is b.

So xor every ticket in the box together, in one pass, with one number. Each pair meets its twin somewhere in the long xor and cancels to 0, wherever the two tickets lie, and only the lone number is left: 1,234,567,891 after 20,001 xors.

The same cancelling answers its cousins. A word and a shuffled copy with one extra letter: xor every letter of both, and only the extra one is left. Two lone numbers: the xor of the box is a ^ b, which has a 1 where a and b differ; the lowest such bit splits the box into two piles, each holding one lone number and only whole pairs, and xoring each pile gives each number.

Running xors work like running totals. Keep the xor of the first i items at every place. The xor of the stretch from..to is the running xor up to to, xored with the running xor before from: everything before from appears in both and cancels, so where running totals needed a subtraction, xor needs only itself. Going backwards, neighbouring running xors differ by exactly one item, so xoring them gives the row back. And in xors over pairs, an item survives only if it appears an odd number of times, which is a question of even or odd.

## The tool

```java
public class XorCancelsItself {
    public static long looks;

    // The box of tickets: 10,000 numbers below 2,147,483,648, each printed twice in a scrambled order,
    // and one number, 1,234,567,891, printed once, at place 12,001.
    public static int[] tickets() {
        int[] t = new int[20_001];
        for (int i = 0, j = 0; i < t.length; i++) {
            if (i == 12_001) { t[i] = 1_234_567_891; continue; }
            long k = (long) j * 7_919 % 10_000;
            t[i] = (int) (k * 2_654_435_761L % 2_147_483_648L);
            j++;
        }
        return t;
    }

    // The first try: for each ticket in turn, count its number over the whole box.
    public static int loneByCounting(int[] t) {
        for (int x : t) {
            int times = 0;
            for (int y : t) { looks++; if (y == x) times++; }
            if (times == 1) return x;
        }
        throw new IllegalArgumentException("no lone number");
    }

    // Xor every number together. A number xored with itself is 0, 0 changes nothing, and xor can be
    // regrouped in any order, so every pair meets and vanishes and only the lone number is left.
    public static int lone(int[] t) {
        int x = 0;
        for (int v : t) { x ^= v; looks++; }
        return x;
    }

    // One letter was added to a shuffled copy of a word: xor all the letters of both.
    public static char addedLetter(String s, String t) {
        int x = 0;
        for (int i = 0; i < s.length(); i++) x ^= s.charAt(i);
        for (int i = 0; i < t.length(); i++) x ^= t.charAt(i);
        return (char) x;
    }

    // Two lone numbers: the xor of everything is a ^ b, which is not 0, so a and b differ in some bit.
    // Its lowest set bit splits the box into two piles, each with one lone number and whole pairs.
    public static int[] twoLones(int[] t) {
        int both = 0;
        for (int v : t) both ^= v;
        int bit = both & -both, a = 0;
        for (int v : t) if ((v & bit) != 0) a ^= v;
        int b = both ^ a;
        return a < b ? new int[]{a, b} : new int[]{b, a};
    }

    // The running xor at every place, the way Prefix sum array keeps running totals: p[i] is the xor of
    // the first i items, so p[0] is 0.
    public static int[] prefixXors(int[] xs) {
        int[] p = new int[xs.length + 1];
        for (int i = 0; i < xs.length; i++) p[i + 1] = p[i] ^ xs[i];
        return p;
    }

    // The xor of items from..to: the running xor up to to, xored with the one before from.
    // Everything before from appears in both and cancels. Xor undoes itself, so no subtraction is needed.
    public static int rangeXor(int[] p, int from, int to) {
        return p[to + 1] ^ p[from];
    }

    public static int rangeXorByWalking(int[] xs, int from, int to) {
        int x = 0;
        for (int i = from; i <= to; i++) { x ^= xs[i]; looks++; }
        return x;
    }

    // A box's sum and its xor side by side, the sum from Prefix sum array's running totals.
    public static long[] stretchSumAndXor(int[] xs, int from, int to) {
        long[] sums = PrefixSumArray.prefixes(xs);
        return new long[]{PrefixSumArray.rangeSum(sums, from, to), rangeXor(prefixXors(xs), from, to)};
    }

    // Given the running xors, get the row back: neighbouring running xors differ by exactly one item.
    public static int[] fromPrefixXors(int[] pref) {
        int[] out = new int[pref.length];
        out[0] = pref[0];
        for (int i = 1; i < pref.length; i++) out[i] = pref[i] ^ pref[i - 1];
        return out;
    }

    // A row of bits whose neighbour xors (going round, last with first) are given: every original bit
    // appears in exactly two of them, so they must xor to 0, and when they do a row exists.
    public static boolean ringPossible(int[] derived) {
        int x = 0;
        for (int d : derived) x ^= d;
        return x == 0;
    }

    // The xor of a[i] ^ b[j] over all pairs: each a[i] appears once per item of b, so it survives
    // only if b's length is odd, and the same the other way round.
    public static int allPairings(int[] a, int[] b) {
        int x = 0;
        if (!Accumulator.isEven(b.length)) for (int v : a) x ^= v;
        if (!Accumulator.isEven(a.length)) for (int v : b) x ^= v;
        return x;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] t = tickets();
        looks = 0;
        assert loneByCounting(t) == 1_234_567_891 && looks == 12_002L * 20_001;
        looks = 0;
        assert lone(t) == 1_234_567_891 && looks == 20_001;
        assert lone(new int[]{4, 1, 2, 1, 2}) == 4 && (5 ^ 5) == 0 && (7 ^ 0) == 7;
        assert addedLetter("cake", "kaecs") == 's';
        assert java.util.Arrays.equals(twoLones(new int[]{1, 2, 1, 3, 2, 5}), new int[]{3, 5});
        int[] xs = {1, 3, 4, 8};
        int[] p = prefixXors(xs);
        assert rangeXor(p, 0, 1) == 2 && rangeXor(p, 1, 2) == 7 && rangeXor(p, 0, 3) == 14 && rangeXor(p, 3, 3) == 8;
        assert rangeXor(p, 1, 3) == rangeXorByWalking(xs, 1, 3);
        assert java.util.Arrays.equals(stretchSumAndXor(xs, 1, 3), new long[]{15, 15}) && stretchSumAndXor(new int[]{3, 3}, 0, 1)[1] == 0;
        assert java.util.Arrays.equals(fromPrefixXors(new int[]{5, 2, 0, 3, 1}), new int[]{5, 7, 2, 3, 2});
        assert ringPossible(new int[]{1, 1, 0}) && !ringPossible(new int[]{1, 0});
        assert allPairings(new int[]{2, 1, 3}, new int[]{10, 2, 5, 0}) == 13 && allPairings(new int[]{1, 2}, new int[]{3, 4}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] t = tickets();
        looks = 0;
        int a = loneByCounting(t);
        long slow = looks;
        looks = 0;
        int b = lone(t);
        System.out.println("lone ticket " + a + " after " + slow + " looks; by xor " + b + " after " + looks);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The box of tickets | new | `XorCancelsItself.tickets` |
| The first try: count each ticket's number over the box | new | `XorCancelsItself.loneByCounting` |
| Xor everything: pairs cancel | new | `XorCancelsItself.lone` |
| The added letter | new | `XorCancelsItself.addedLetter` |
| Two lone numbers, split by one differing bit | new | `XorCancelsItself.twoLones` |
| Running xors at every place | new | `XorCancelsItself.prefixXors` |
| A stretch from two running xors | new | `XorCancelsItself.rangeXor` |
| A stretch walked item by item | new | `XorCancelsItself.rangeXorByWalking` |
| Running totals | prefix-sum-array | `PrefixSumArray.prefixes` |
| A stretch's sum from two running totals | prefix-sum-array | `PrefixSumArray.rangeSum` |
| Sum and xor of a stretch side by side | new | `XorCancelsItself.stretchSumAndXor` |
| The row back from its running xors | new | `XorCancelsItself.fromPrefixXors` |
| Neighbour xors round a ring must cancel | new | `XorCancelsItself.ringPossible` |
| Is a length even | accumulator | `Accumulator.isEven` |
| The xor of all pairings | new | `XorCancelsItself.allPairings` |

## What it costs

The first try costs up to n looks per ticket, 240,052,002 for this box. The tally costs two passes but a box for every possible number, 2,147,483,648 of them. The xor costs one pass and one number: 20,001 xors. Two lone numbers cost two passes. The running xors cost one pass and n + 1 numbers, and then any stretch costs a single xor, against a walk of the whole stretch each time.

The one condition: every other number must appear an even number of times. If some number appeared three times, one copy would survive the cancelling and mix with the lone number.

## Where it came from

Exclusive or as a logical operation goes back to Boole's algebra of logic in the nineteenth century. [label: documented] [src: G. Boole, An Investigation of the Laws of Thought, 1854]

Its cancelling property is what makes the one-time pad work: the same key xored on twice gives back the message, as in Vernam's teleprinter cipher. [label: documented] [src: G. S. Vernam, US patent 1,310,719, 1919]

Using xor to find the unpaired item in a list is a well known programming trick whose first user is not recorded. [label: folklore]

## Unlocked

- LC 136 Single Number · anchor
- LC 1310 XOR Queries of a Subarray · anchor
- LC 389 Find the Difference · structure
- LC 2683 Neighboring Bitwise XOR · structure
- LC 260 Single Number III · constraint
- LC 1442 Count Triplets That Can Form Two Arrays of Equal XOR · constraint
- LC 2425 Bitwise XOR of All Pairings · constraint
- LC 2433 Find The Original Array of Prefix Xor · constraint
- LC 2527 Find Xor-Beauty of Array · constraint
- LC 3702 Longest Subsequence With Non-Zero Bitwise XOR · constraint
- LC 1829 Maximum XOR for Each Query · combo
- LC 2588 Count the Number of Beautiful Subarrays · combo
- LC 2791 Count Paths That Can Form a Palindrome in a Tree · combo
- LC 2564 Substring XOR Queries · combo
- LC 4100 Minimum Cost Path With Even XOR Parity · structure

## The hook

The xor kept one number for a whole box. Back at the sugar-cube game from State, the memo kept one answer for every pile, and the answers were found by asking about smaller piles, which asked about smaller piles still. For a pile of a million cubes those questions go a million calls deep, and the program runs out of room for calls before it runs out of time. The answers could be filled in from the bottom instead.
