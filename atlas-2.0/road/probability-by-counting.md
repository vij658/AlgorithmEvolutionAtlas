---
stop: probability-by-counting
title: Probability by counting
class: ProbabilityByCounting
builds_on: direct-address-table
ideas: I-A0780
borrows:
status: draft
date: 2026-12-16
---

## The scene

Twenty-four passengers board a plane with 24 seats, one at a time, in the order of their seat numbers. The first passenger has lost the ticket and sits in any seat at random. Each later passenger sits in their own seat if it is free, and otherwise in a free seat chosen at random. The airline's planners, who are writing a short note for the crew on lost tickets, want the exact chance that the last passenger to board still finds their own seat free.

## In hand

From stop 13 (direct-address table) a table with one box per value, so that counting outcomes is one write each and the fullest box is found by one running best, and a seat that is taken is just a box that is marked.

## First try

Follow every branch of the boarding. Each time a passenger finds their seat taken, split into one branch for each free seat, each branch carrying one over the number of free seats, and add up the branches where the last seat stays free.

## The wall

Every displaced passenger splits the boarding again, so the 24 passengers lead through 29,360,102 branches to a chance of one half. Each extra passenger roughly doubles the branches, so a full plane of 200 passengers is far out of reach.

## The turn

When all outcomes are equally likely, the chance of an event is its outcomes over all outcomes, so find the outcomes that are equally likely. Watch only seat 1 and the last seat. Anyone who must choose picks among the free seats, and while the game goes on both of these are free, equally likely to be picked. Once seat 1 is taken everyone else finds their own seat; once the last seat is taken the last passenger cannot. Two equal outcomes, one good: one half.

## The tool

```java
public class ProbabilityByCounting {
    public static long work;                             // branches followed or outcomes counted

    // When all outcomes are equally likely, the chance of an event is the outcomes in it over all outcomes.
    // Count every outcome into a table, one box per value, then read the box.
    public static double chance(int[] outcomes, int value, int largest) {
        int[] count = new int[largest + 1];
        for (int o : outcomes) { work++; count[o]++; }
        return (double) count[value] / outcomes.length;
    }

    // Every way two dice can land, each pair equally likely: the 36 sums.
    public static int[] twoDiceSums() {
        int[] sums = new int[36];
        for (int a = 1; a <= 6; a++) for (int b = 1; b <= 6; b++) sums[(a - 1) * 6 + b - 1] = a + b;
        return sums;
    }

    // The sum that comes up most often is the fullest box of the same table.
    public static int likeliestSum() {
        return DirectAddressTable.mostTyped(twoDiceSums());
    }

    // The first try at the boarding: follow every branch of who sits where, each with its chance. Seats
    // already taken are boxes of a table. Passenger p sits in seat p if it is free; if not, each free seat
    // is equally likely, so each branch carries one over the number of free seats.
    public static double lastGetsOwnSeatByBranches(int n) {
        boolean[] taken = new boolean[n + 1];
        double sum = 0;
        for (int s = 1; s <= n; s++) {                    // the first passenger has lost the ticket
            taken[s] = true;
            sum += board(n, 2, taken, n - 1) / n;
            taken[s] = false;
        }
        return sum;
    }

    private static double board(int n, int p, boolean[] taken, int free) {
        work++;
        if (p > n) return taken[n] ? 1 : 0;              // seat n was taken by passenger n, the last to board
        if (!taken[p]) { taken[p] = true; double r = board(n, p + 1, taken, free - 1); taken[p] = false; return r; }
        double sum = 0;
        for (int s = 1; s <= n; s++)
            if (!taken[s]) {
                taken[s] = true;
                if (p == n) sum += s == n ? 1 : 0; else sum += board(n, p + 1, taken, free - 1);
                taken[s] = false;
            }
        return sum / free;
    }

    // The turn: watch only seat 1 and seat n. Anyone who must choose picks among the free seats, and while
    // the game goes on both of those are free and equally likely. Once seat 1 is taken everyone else sits
    // in their own seat; once seat n is taken the last passenger cannot. Two equal outcomes, one good.
    public static double lastGetsOwnSeat(int n) {
        work++;
        return n == 1 ? 1.0 : 1.0 / 2;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1227: n 1 gives 1.0, n 2 gives 0.5.
        assert lastGetsOwnSeat(1) == 1.0 && lastGetsOwnSeat(2) == 0.5;
        assert lastGetsOwnSeatByBranches(1) == 1.0 && lastGetsOwnSeatByBranches(2) == 0.5;
        for (int n = 2; n <= 9; n++) assert Math.abs(lastGetsOwnSeatByBranches(n) - 0.5) < 1e-12;
        assert likeliestSum() == 7 && Math.abs(chance(twoDiceSums(), 7, 12) - 6.0 / 36) < 1e-12;
        assert chance(twoDiceSums(), 2, 12) == 1.0 / 36;
        work = 0; double slow = lastGetsOwnSeatByBranches(24); long followed = work;
        work = 0; double fast = lastGetsOwnSeat(24); long counted = work;
        assert Math.abs(slow - fast) < 1e-12 && fast == 0.5 && followed == 29_360_102 && counted == 1;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The fullest box of a table | direct-address-table | `DirectAddressTable.mostTyped` |
| Outcomes in the event over all outcomes | new | `ProbabilityByCounting.chance` |
| Every way two dice land | new | `ProbabilityByCounting.twoDiceSums` |
| The likeliest sum of two dice | new | `ProbabilityByCounting.likeliestSum` |
| First try: follow every branch of the boarding | new | `ProbabilityByCounting.lastGetsOwnSeatByBranches` |
| Two equal outcomes, one good | new | `ProbabilityByCounting.lastGetsOwnSeat` |

## What it costs

Counting a list of equally likely outcomes reads each one once into its box. Once the two outcomes that matter are found, the boarding answer takes a single step for any number of passengers.

## Where it came from

The chance of an event as favourable cases over all equally likely cases is the classical definition of probability, set out by Laplace in 1812 [label: documented] [src: P.-S. Laplace, Théorie analytique des probabilités, 1812].

## Unlocked

- LC 1227 Airplane Seat Assignment Probability · anchor

## The hook

A rotary dial on a machine passes through all 256 settings of 8 switches in a circle, starting from the setting it shows now. Between neighbouring settings only one switch may flip, so the motor never moves two at once. How can the order of settings be written down?
