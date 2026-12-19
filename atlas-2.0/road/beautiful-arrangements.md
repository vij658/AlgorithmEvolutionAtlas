---
stop: beautiful-arrangements
title: Beautiful arrangements
class: BeautifulArrangements
builds_on: assign-tasks-to-workers
ideas: I-A0487
borrows:
status: draft
date: 2026-12-16
---

## The scene

The chamber orchestra has 15 chairs on the stage, numbered 1 to 15, and 15 players numbered by seniority. The conductor has an odd rule from an old teacher: a player may sit in a chair only when the player's number divides the chair's number, or the chair's divides the player's. The stage manager wants to know how many seatings follow the rule, to plan a different one for each concert of the season. The season brochure goes to print next week.


## In hand

From stop 233 (assign tasks to workers) the table indexed by a bitmask of what is already taken, filled one set at a time, where the next slot to fill is the number of things already placed, and the count of calls a full search would make.


## First try

Write out every order of the players, by swapping each one into the next chair in turn, and check every chair of each finished order against the conductor's rule, counting the orders that pass.


## The wall

Eleven players already make 39,916,800 orders to check, and only 750 follow the rule. Fifteen players make over a million million orders, and a full search of them would make 3,554,627,472,076 calls, almost none of which lead anywhere.


## The turn

Fill the chairs in order 1, 2, 3, and so on. The next chair is always the number of players already seated, so all that matters is which players are seated: a bitmask of 15 bits. For each set of seated players keep the number of ways to reach it, and pass it on to each set with one more player who fits the next chair. That is 290,880 boxes, and the answer is 24,679 seatings.


## The tool

```java
public class BeautifulArrangements {
    public static long work;                             // orders checked or boxes filled

    // Player p may sit in chair c when one of the two numbers divides the other.
    public static boolean fits(int p, int c) {
        return p % c == 0 || c % p == 0;
    }

    // The first try: write out every order of the players and check each chair in turn.
    public static long countByTrying(int n) {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i + 1;
        return permute(order, 0);
    }

    private static long permute(int[] order, int k) {
        if (k == order.length) {
            work++;
            for (int c = 1; c <= order.length; c++) if (!fits(order[c - 1], c)) return 0;
            return 1;
        }
        long count = 0;
        for (int i = k; i < order.length; i++) {
            int held = order[k]; order[k] = order[i]; order[i] = held;
            count += permute(order, k + 1);
            held = order[k]; order[k] = order[i]; order[i] = held;
        }
        return count;
    }

    // The turn: fill the chairs in order 1, 2, 3. Which chair comes next is the number of players already
    // seated, so the only thing that matters is which players are seated: a bitmask. For each set of seated
    // players, count the ways, and add each player who fits the next chair.
    public static long count(int n) {
        long[] ways = new long[1 << n];
        ways[0] = 1;
        for (int seated = 0; seated < (1 << n); seated++) {
            if (ways[seated] == 0) continue;
            int chair = Integer.bitCount(seated) + 1;
            if (chair > n) continue;
            for (int p = 1; p <= n; p++) {
                work++;
                if ((seated & (1 << (p - 1))) == 0 && fits(p, chair)) ways[seated | (1 << (p - 1))] += ways[seated];
            }
        }
        return ways[(1 << n) - 1];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 526: n = 2 gives 2; n = 1 gives 1; n = 3 gives 3.
        assert count(2) == 2 && count(1) == 1 && count(3) == 3;
        for (int n = 1; n <= 9; n++) assert count(n) == countByTrying(n);
        work = 0; long slow = countByTrying(11); long orders = work;
        work = 0; long small = count(11); long boxes11 = work;
        assert slow == small && orders == 39_916_800;
        work = 0; long fast = count(15); long boxes = work;
        assert slow == 750 && boxes11 == 16_038 && fast == 24_679 && boxes == 290_880;
        assert AssignTasksToWorkers.callsByTrying(15) == 3_554_627_472_076L;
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
| Calls a full search would make | assign-tasks-to-workers | `AssignTasksToWorkers.callsByTrying` |
| Does a player fit a chair | new | `BeautifulArrangements.fits` |
| First try: every order | new | `BeautifulArrangements.countByTrying` |
| Ways for each set of seated players | new | `BeautifulArrangements.count` |


## What it costs

One box for each set of players, two to the power 15, each passing its count to at most 15 others, so time and room grow with the number of sets rather than the number of orders.


## Where it came from

Counting over subsets with a bitmask table is the subset method of Held and Karp [label: documented] [src: Held and Karp, A dynamic programming approach to sequencing problems, SIAM Journal 10(1), 1962].


## Unlocked

- LC 526 Beautiful Arrangement · anchor


## The hook

A game of minesweeper on a board of a million squares: the player clicks a square with no mines nearby, and the whole open field around it must be shown at once. Sweeping the board again and again, opening anything next to an open blank, reads the million squares hundreds of times. Is there a way to open each square once?
