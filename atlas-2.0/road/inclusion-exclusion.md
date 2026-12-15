---
stop: inclusion-exclusion
title: Inclusion-exclusion
class: InclusionExclusion
builds_on: 
ideas: I-A0765
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle tickets are numbered from 1 to a million, and the sponsor gives a small prize to every ticket whose number is a multiple of 6, of 10 or of 15. The printer needs the number of prize stickers before the run starts tonight. The sponsor also wants the ticket that gets the 100,000th sticker, for a bigger prize. And next year there is talk of an online raffle with a million million tickets and a fourth prize number, 21, where the same count is needed before the site opens.


## In hand

This stop builds on no earlier class. What it needs is older than code: adding and taking away, and the remainder test for whether one number divides another. Counting the multiples of 6 up to a million needs no list at all: it is a million divided by 6, rounded down, 166,666.


## First try

Look at every ticket from 1 to a million and ask whether 6, 10 or 15 divides it. Count the ones where any does. It is plainly right. A quicker idea also comes to mind: count the multiples of each prize number on its own, 166,666 and 100,000 and 66,666, and add them.


## The wall

Checking every ticket gives 266,666 prizes after a million looks, which is fine tonight; for next year's million million tickets it would take hours of computing. The quick sum gives 333,332, which is 66,666 too many. Ticket 30 is a multiple of 6, of 10 and of 15, so the sum counts it three times; ticket 60 the same. Every ticket divisible by two prize numbers is counted twice, and by three, three times.


## The turn

Count how many times the sum counted each ticket, and correct for it. A ticket divisible by both 6 and 10 is a multiple of 30, their least common multiple, so the tickets counted twice by those two are a million divided by 30. Take every pair's overlap off once. But a ticket divisible by all three was added three times and has now been taken off three times, once per pair, so it counts zero times: add the multiples of all three back once.

That is the whole rule: add the sizes of the single lists, take off the overlaps of each pair, add the overlaps of each three, and keep alternating up to the overlap of all of them. Every ticket in the union ends up counted exactly once. For three prize numbers there are seven terms, and they give 266,666, the same as checking every ticket.

The count for next year's million million tickets with four prize numbers takes 15 terms: 285,714,285,714 prizes. And since the count up to a ticket never falls as the ticket grows, halving on the ticket finds the first one with 100,000 prizes up to it: ticket 375,000.


## The tool

```java
public class InclusionExclusion {
    public static long steps;                            // tickets checked, or terms added

    // The first try: look at every ticket and ask whether some prize number divides it.
    public static long prizesByChecking(long tickets, long[] by) {
        long count = 0;
        for (long t = 1; t <= tickets; t++) {
            steps++;
            boolean prize = false;
            for (long d : by) if (t % d == 0) prize = true;
            if (prize) count++;
        }
        return count;
    }

    // Counting each list of multiples and adding them counts a ticket once for every prize number that divides it.
    public static long prizesByAdding(long tickets, long[] by) {
        long count = 0;
        for (long d : by) count += tickets / d;
        return count;
    }

    public static long gcd(long a, long b) {
        while (b != 0) { long r = a % b; a = b; b = r; }
        return a;
    }

    public static long lcm(long a, long b) {
        return a / gcd(a, b) * b;
    }

    // The turn: for every group of prize numbers, the tickets divisible by all of them are the multiples of
    // their least common multiple. Add the groups of one, take off the groups of two, add the groups of three...
    public static long prizes(long tickets, long[] by) {
        long count = 0;
        int k = by.length;
        for (int mask = 1; mask < (1 << k); mask++) {
            steps++;
            long l = 1;
            int size = 0;
            for (int i = 0; i < k; i++) if ((mask >> i & 1) == 1) { l = lcm(l, by[i]); size++; }
            count += (size % 2 == 1 ? 1 : -1) * (tickets / l);
        }
        return count;
    }

    // Which ticket gets the n-th prize sticker? The count of prizes up to t never falls as t grows,
    // so halve on t for the first ticket with n prizes up to it.
    public static long nthPrize(long n, long[] by) {
        long lo = 1, hi = n * by[0];
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (prizes(mid, by) >= n) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        long[] by = {6, 10, 15};
        steps = 0;
        long slow = prizesByChecking(1_000_000, by);
        long checked = steps;
        steps = 0;
        long fast = prizes(1_000_000, by);
        long terms = steps;
        long added = prizesByAdding(1_000_000, by);
        long big = prizes(1_000_000_000_000L, new long[]{6, 10, 15, 21});
        long nth = nthPrize(100_000, by);
        assert slow == 266_666 && checked == 1_000_000 && fast == slow && terms == 7;
        assert added == 333_332 && big == 285_714_285_714L && nth == 375_000;
        assert nthPrize(1, new long[]{2, 3}) == 2 && nthPrize(4, new long[]{2, 3}) == 6;
        assert nthPrize(3, new long[]{2, 3, 5}) == 4 && nthPrize(4, new long[]{2, 3, 4}) == 6;
        assert nthPrize(5, new long[]{2, 11, 13}) == 10 && prizes(10, new long[]{2, 3}) == 7;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: check every ticket | new | `InclusionExclusion.prizesByChecking` |
| The quick sum that counts overlaps more than once | new | `InclusionExclusion.prizesByAdding` |
| Greatest common divisor by remainders | new | `InclusionExclusion.gcd` |
| Least common multiple of two numbers | new | `InclusionExclusion.lcm` |
| Add singles, take off pairs, add threes | new | `InclusionExclusion.prizes` |
| The ticket of the n-th prize, by halving | new | `InclusionExclusion.nthPrize` |


## What it costs

With k prize numbers there are 2 to the power k minus 1 groups, each needing a few least common multiples: 7 terms for three numbers and 15 for four, however many tickets there are. Checking every ticket costs one look per ticket, a million tonight and a million million next year. Finding the n-th prize ticket costs one count per halving round, about 40 rounds for numbers up to a million million.


## Where it came from

The principle of inclusion and exclusion goes back to Abraham de Moivre, and was stated in general form by Daniel da Silva and by James Joseph Sylvester in the 19th century. [label: documented] [src: R. P. Stanley, Enumerative Combinatorics, Vol. 1, Cambridge University Press, 1997, chapter 2 notes]

The greatest common divisor by repeated remainders is Euclid's algorithm, from his Elements. [label: documented] [src: Euclid, Elements, Book VII, propositions 1 and 2]


## Unlocked

- LC 878 Nth Magical Number · combo
- LC 1201 Ugly Number III · anchor
- LC 3733 Minimum Time to Complete All Deliveries · combo


## The hook

The raffle draw is read on air from a script, and a volunteer edits the script on a small screen as the producer calls out changes: a word in the middle here, a name deleted there, the cursor moving back and forth. The script is 50,000 letters long, and the editor keeps it in one row. Every letter typed in the middle shifts all the letters after it by one place. Is there a way to keep the text so that typing, deleting and moving the cursor touch only the letters next to the cursor?
