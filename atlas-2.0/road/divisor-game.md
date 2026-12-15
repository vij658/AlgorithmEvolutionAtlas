---
stop: divisor-game
title: Divisor game
class: DivisorGame
builds_on: state
ideas: I-A0520
borrows:
status: draft
date: 2026-12-15
---

## The scene

At closing time two stall keepers play a game with the leftover sweets. On each turn a player takes away a number of sweets that divides the size of the pile exactly but is not the whole pile: from 12 they may take 1, 2, 3, 4 or 6. A player who cannot move, facing a pile of 1, loses. Tonight's pile is 1,000 sweets, but the stalls want a rule for any pile, up to the wholesaler's sack of a million, so that whoever goes first knows at once whether to bother.


## In hand

- **State** (`State`): a game position is worth knowing once. A pile wins for the player to move if some move leaves a pile that loses for the other player, and a table remembers the answer for every smaller pile.
- From the café's sugar cubes, the habit of filling that table from the smallest pile up and then looking for a pattern in it.
- The divisors of a number come in pairs, d and n over d, so trying up to the square root finds them all.


## First try

Fill the table from the smallest pile up. A pile of 1 loses. For each bigger pile n, try every d from 1 to n minus 1; if d divides n and the pile n minus d loses, then n wins. Stop trying as soon as a winning move turns up. The table says the pile of 1,000 wins for whoever moves first.


## The wall

Filling the table to 1,000 took 250,000 tries, and to 10,000 took 25,000,000: every odd pile tries every smaller number, because no winning move exists to stop the search early. Trying divisors only up to the square root, with their partners, brings 10,000 down to 335,849 tries, but a table up to a million still takes 333,583,499. The table answers every pile up to its end and nothing beyond it, while a wholesaler's sack can be any size.


## The turn

Read the table instead of filling more of it: every even pile wins and every odd pile loses. Then see why. An odd pile has only odd divisors, and odd minus odd is even, so any move from an odd pile hands the other player an even one. From an even pile, taking 1 always works and hands over an odd one. So the player facing odd piles faces them for the rest of the game, until the pile of 1, which has no move. The first player wins exactly when the pile is even: one look, for a pile of any size.


## The tool

```java
public class DivisorGame {
    public static long tries;                            // divisors tried

    // The first try: a table of who wins from each pile size, filled from small piles up. A pile wins for the
    // player to move if some divisor d (not the whole pile) leaves a pile n - d that loses for the other player.
    public static boolean[] tableByTrying(int most) {
        boolean[] wins = new boolean[most + 1];
        for (int n = 2; n <= most; n++)
            for (int d = 1; d < n && !wins[n]; d++) {
                tries++;
                if (n % d == 0 && !wins[n - d]) wins[n] = true;
            }
        return wins;
    }

    // The same table trying divisors only up to the square root, each small divisor bringing its partner n / d.
    public static boolean[] tableByRoots(int most) {
        boolean[] wins = new boolean[most + 1];
        for (int n = 2; n <= most; n++)
            for (int d = 1; (long) d * d <= n && !wins[n]; d++) {
                tries++;
                if (n % d != 0) continue;
                if (!wins[n - d]) wins[n] = true;
                int other = n / d;
                if (other < n && !wins[n - other]) wins[n] = true;
            }
        return wins;
    }

    // The tool: the player to move wins exactly when the pile is even. An odd pile has only odd divisors, so
    // any move leaves an even pile. From an even pile, taking 1 leaves an odd one. A pile of 1 has no move
    // and loses, so the player facing odd piles is the one who ends up stuck.
    public static boolean firstWins(long n) {
        tries++;
        return n % 2 == 0;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert !firstWins(1) && firstWins(2) && !firstWins(3) && firstWins(4);
        boolean[] t = tableByTrying(1500), r = tableByRoots(1500);
        for (int n = 1; n <= 1500; n++) assert t[n] == firstWins(n) && r[n] == t[n];
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int most : new int[] {1000, 10000}) {
            tries = 0;
            boolean[] t = tableByTrying(most);
            long a = tries;
            tries = 0;
            boolean[] r = tableByRoots(most);
            System.out.println("piles up to " + most + ": table by trying every divisor " + a + " tries, by roots " + tries
                + "; pile " + most + " wins " + t[most]);
        }
        tries = 0;
        boolean[] r = tableByRoots(1_000_000);
        System.out.println("piles up to 1000000: table by roots " + tries + " tries");
        tries = 0;
        int evens = 0;
        for (int n = 1; n <= 1_000_000; n++) if (firstWins(n)) evens++;
        System.out.println("the even rule: " + evens + " winning piles of 1000000 in " + tries + " looks, agrees " + (r[999_999] == firstWins(999_999)));
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: the table, trying every number below the pile | new | `DivisorGame.tableByTrying` |
| The table, trying divisors up to the square root | new | `DivisorGame.tableByRoots` |
| The even rule | new | `DivisorGame.firstWins` |


## What it costs

One look at the last digit of the pile, whatever its size. Deciding all million piles took 1,000,000 looks, one each, against 333,583,499 tries for the table by square roots, and the two agree on every pile the table holds. A sack of a million million sweets takes the same one look, where no table could reach. The table is still worth building once: the rule was found by reading it.


## Where it came from

Finding who wins a game by working back from positions with no move is the idea of Ernst Zermelo's 1913 paper on chess [label: documented] [src: Ernst Zermelo, Über eine Anwendung der Mengenlehre auf die Theorie des Schachspiels, 1913]. This particular subtraction game and its even rule are a common puzzle with no recorded first author [label: folklore].


## Unlocked

- LC 1025 Divisor Game · anchor


## The hook

Back at the ticket office, the sheet of daily sales is now a living thing: the manager raises the price for a whole run of days at once, then asks for the total over another run. A segment tree answers a total over any run quickly, but changing a whole run means changing every leaf in it. A run of 100,000 days is 100,000 changes. Can a change to a whole run wait until someone actually needs it?
