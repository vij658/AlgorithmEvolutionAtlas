---
stop: coin-change-ways
title: Coin change (ways)
class: CoinChangeWays
builds_on: word-break
ideas: I-A0393 I-A0415
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The ticket booth closes its till for the season. Change is given in coins of 1, 2, 5, 10, 20 and 50 tokens, and the booth never runs out of any of them. The cashier, counting the last bags, wonders how many different handfuls of coins make exactly 500 tokens. A handful is just how many coins of each kind it holds: a 50 then a 20 is the same handful as a 20 then a 50. Next season's till adds coins of 100 and 200, and the same question comes back for 10,000 tokens.


## In hand

- **Word break** (`WordBreak`): one box per place, each filled from the boxes before it. Its `readings` counted the ways to cut a coded message, and its `fewestCoins` found the fewest coins for an amount.
- **Tabulation** and **Fibonacci with memo**, through the stops before: fill boxes in an order where each needs only boxes already filled, and answer each question once.


## First try

Count the way the cut message was counted. The last coin picked up is one of the six, so the ways to make an amount are the ways to make it less a 1, plus the ways to make it less a 2, and so on for every coin. One box per amount, filled in order, and the boxes for 10 tokens say 129.


## The wall

There are only 11 handfuls that make 10 tokens. The first try counts orders, not handfuls: the handful of a 5, two 2s and a 1 is counted 12 times, once for each order the four coins can be picked up in. The count runs away with itself. For 30 tokens it says 5,878,212 and for 60 tokens 57,298,663,902,145, when the handfuls for 60 number 793. For 500 tokens the orders make a number with 117 digits. Picking coins in a fixed order of kinds and recursing gets the right count, but 500 tokens then take 357,344,996 calls.


## The turn

The trouble is that every coin is offered at every step, so the same handful is reached by many paths. Take the coins one kind at a time instead. Fill the boxes with 1-token coins only; then let the 2-token coins in, and go up the amounts again, adding to each box the box 2 below it; then the 5s, and so on. Each pass adds the handfuls that use the new kind at least once, built on handfuls of the kinds already let in, so a handful is counted once: in the pass for its last kind. The only change from the first try is which loop is on the outside.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class CoinChangeWays {
    public static long work;                            // calls made or boxes filled, to count the work

    // First try, the readings of the cut message: the last coin picked up is any coin, so
    // ways to make a = sum over coins of ways to make a - coin. This counts every order separately.
    public static long orders(int[] coins, int amount) {
        long[] ways = new long[amount + 1];
        ways[0] = 1;
        for (int a = 1; a <= amount; a++)
            for (int c : coins) {
                work++;
                if (c <= a) ways[a] += ways[a - c];
            }
        return ways[amount];
    }

    // Second try: pick coins in the order they are listed, never going back to an earlier kind,
    // so each handful is picked up in exactly one way.
    public static long handfulsByChoosing(int[] coins, int from, int amount) {
        work++;
        if (amount == 0) return 1;
        long ways = 0;
        for (int k = from; k < coins.length; k++)
            if (coins[k] <= amount) ways += handfulsByChoosing(coins, k, amount - coins[k]);
        return ways;
    }

    // The turn: coins in the outer loop, amounts in the inner. After the loop for a coin, ways[a]
    // counts the handfuls that use only the coins so far, so each handful is counted once.
    public static long handfuls(int[] coins, int amount) {
        long[] ways = new long[amount + 1];
        ways[0] = 1;
        for (int c : coins)
            for (int a = c; a <= amount; a++) {
                work++;
                ways[a] += ways[a - c];
            }
        return ways[amount];
    }

    // Coin Change II.
    public static int change(int amount, int[] coins) {
        return (int) handfuls(coins, amount);
    }

    // Inverse Coin Change: numWays[i - 1] is the count for amount i. Go up the amounts; whenever the
    // coins found so far make one way too few, the amount itself must be a coin.
    public static List<Integer> findCoins(int[] numWays) {
        int n = numWays.length;
        long[] ways = new long[n + 1];
        ways[0] = 1;
        List<Integer> coins = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (ways[i] == numWays[i - 1]) continue;
            if (ways[i] + 1 != numWays[i - 1]) return new ArrayList<>();
            coins.add(i);
            for (int a = i; a <= n; a++) ways[a] += ways[a - i];
        }
        return coins;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert orders(new int[] {1, 2, 5}, 5) == 9 && handfuls(new int[] {1, 2, 5}, 5) == 4;
        assert change(5, new int[] {1, 2, 5}) == 4 && change(3, new int[] {2}) == 0 && change(10, new int[] {10}) == 1;
        assert change(0, new int[] {7}) == 1;
        int[] booth = {1, 2, 5, 10, 20, 50};
        for (int amount = 0; amount <= 120; amount += 7)
            assert handfuls(booth, amount) == handfulsByChoosing(booth, 0, amount);
        assert handfuls(new int[] {50, 20, 10, 5, 2, 1}, 100) == handfuls(booth, 100);
        assert findCoins(new int[] {0, 1, 0, 2, 0, 3, 0, 4, 0, 5}).equals(List.of(2, 4, 6));
        assert findCoins(new int[] {1, 2, 2, 3, 4}).equals(List.of(1, 2, 5));
        assert findCoins(new int[] {1, 2, 3, 4, 15}).isEmpty();
        assert WordBreak.fewestCoins(booth, 500) == 10;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] booth = {1, 2, 5, 10, 20, 50};
        for (int amount : new int[] {10, 30, 60}) {
            work = 0; long o = orders(booth, amount);
            System.out.println(amount + " tokens: " + o + " orders");
        }
        System.out.println("10 tokens: " + handfuls(booth, 10) + " handfuls; 60 tokens: " + handfuls(booth, 60));
        for (int amount : new int[] {100, 300, 500}) {
            work = 0; long h = handfulsByChoosing(booth, 0, amount);
            System.out.println(amount + " tokens by choosing: " + h + " handfuls after " + work + " calls");
        }
        work = 0; long h500 = handfuls(booth, 500);
        System.out.println("500 tokens: " + h500 + " handfuls after " + work + " boxes; fewest coins " + WordBreak.fewestCoins(booth, 500));
        int[] wide = {1, 2, 5, 10, 20, 50, 100, 200};
        work = 0; long big = handfuls(wide, 10000);
        System.out.println("10000 tokens with 8 coins: " + big + " handfuls after " + work + " boxes");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The fewest coins, to compare | word-break | `WordBreak.fewestCoins` |
| First try: every order counted | new | `CoinChangeWays.orders` |
| Coins picked in a fixed order of kinds | new | `CoinChangeWays.handfulsByChoosing` |
| Coins outside, amounts inside | new | `CoinChangeWays.handfuls` |
| Coin Change II | new | `CoinChangeWays.change` |
| Inverse Coin Change | new | `CoinChangeWays.findCoins` |


## What it costs

The work is the kinds of coin times the amount, and the room is one box per amount. The booth's 500 tokens make 3,937,256 handfuls, counted in 2,918 boxes, against 357,344,996 calls by choosing; the fewest coins for 500 is 10. Next season's 8 kinds of coin and 10,000 tokens give 1,133,873,304,647,601 handfuls after 79,620 boxes. The counts grow fast, so for larger amounts they are kept modulo a prime, as the problems ask.


## Where it came from

Counting the ways to change an amount into coins is an old exercise in counting; George Pólya used the ways to change a dollar into pennies, nickels, dimes, quarters and half dollars to show how a counting problem can be built up one kind of coin at a time [label: documented][src: Pólya, On picture-writing, American Mathematical Monthly 63(10), 1956]. Putting the coin loop outside the amount loop, so that a table counts handfuls rather than orders, is a standard teaching point with no single author [label: folklore].


## Unlocked

- LC 518 Coin Change II · anchor
- LC 3592 Inverse Coin Change · structure
- LC 3183 The Number of Ways to Make the Sum · constraint


## The hook

Before the booth is packed away, the row of 30 stalls along the main path is to be repainted for next season, in red, green or blue. No two stalls side by side may share a colour, and each stall's painter quotes a different price for each colour. The steward wants the cheapest row. Trying every colouring means about 205,891,132,094,649 rows. What does the stall being painted need to know about the stalls already done?
