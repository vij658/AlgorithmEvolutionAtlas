---
stop: flip-game
title: Flip game
class: FlipGame
builds_on: state
ideas: I-A0510
borrows: HashMap, Arrays
status: draft
date: 2026-12-15
---

## The scene

Two of the stewards' children sit at the games table with a slate showing a row of 20 plus signs. They take turns. On a turn a player picks two plus signs that stand side by side and turns both into minus signs, and a player who has no such pair left loses. The older child wants to know whether the first player can always win from that row, whatever the other one does. The puzzle corner then wants the same answer for rows of 21, 25 and 32, and a card for the wall saying who wins on a row of every length up to 1,000.


## In hand

- **State** (`State`): what decides the rest of a game is only what is left on the table, so a game position is won when some move leaves the other player a lost one, and the answer for each position can be written down once. `State.nimWins` says whether a set of nim heaps is won: combine their sizes bit by bit with exclusive or, and the first player wins unless that comes to 0.
- **Recursion**, to play a game out, and **the direct-address table**, through the stops before.
- From the cube game, the idea that a position's value can be a small number, not only win or lose.


## First try

Play every game out. The player to move wins if some move leaves a row the other player loses, and a row with no move is lost. Asking that of the row of 20 looks at 180,022 rows before it finds a winning first move: the first player wins. It is short to write and right every time.


## The wall

A lost row is the expensive kind, because every move has to be tried and every answer refuted. The row of 21 is lost for the first player, and showing it took 642,471 rows. The row of 25 is lost too, and took 26,046,271. Each extra plus sign multiplies the work by about three and a half, so a row of 1,000 is far out of reach. Writing each row's answer down, as the cube game did, helps a great deal: the row of 25 then takes 71,467 different rows. But the different rows grow too. The row of 32 already needs 1,086,183 of them remembered, and the number keeps multiplying with the length.


## The turn

The state is the row, so writing each row's answer down is the first step. The second comes from looking at what a move does. Turning two neighbours into minus signs cuts a run of plus signs into two shorter runs that never touch again, so a row is just several separate games played side by side, and on each turn a player moves in one of them. A separate game can be worth a number, as the cube game's piles were: the smallest number that no move from it reaches. A run of n is worth g[n], found from the values of the two runs each move leaves, combined with exclusive or. Then the whole row is a set of nim heaps, one per run, and nim already says who wins. The table g needs only the lengths of runs, not every row.


## The tool

```java
import java.util.HashMap;

public class FlipGame {
    public static long positions;                       // rows looked at, to count the work

    // A row of n plus signs, as a string.
    public static String pluses(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append('+');
        return sb.toString();
    }

    // Every row reachable by one move: two plus signs side by side turned into minus signs.
    static String[] moves(String row) {
        String[] out = new String[row.length()];
        int k = 0;
        for (int i = 0; i + 1 < row.length(); i++)
            if (row.charAt(i) == '+' && row.charAt(i + 1) == '+')
                out[k++] = row.substring(0, i) + "--" + row.substring(i + 2);
        return java.util.Arrays.copyOf(out, k);
    }

    // First try: the player to move wins if some move leaves the other player a row they lose.
    // Play every game out to the end.
    public static boolean winsByTrying(String row) {
        positions++;
        for (String next : moves(row))
            if (!winsByTrying(next)) return true;
        return false;
    }

    // The same question, with each row's answer written down the first time it is found.
    // Only the row decides what can still happen, so the row is the state.
    public static boolean winsWithMemo(String row, HashMap<String, Boolean> memo) {
        Boolean known = memo.get(row);
        if (known != null) return known;
        positions++;
        boolean win = false;
        for (String next : moves(row))
            if (!winsWithMemo(next, memo)) { win = true; break; }
        memo.put(row, win);
        return win;
    }

    // A run of plus signs is a game of its own: a move inside it leaves two shorter runs, a and b,
    // with a + b + 2 the old length. g[n] is the smallest number that no move from a run of n reaches,
    // and a pair of runs is worth the two values combined bit by bit with exclusive or.
    public static int[] grundy(int n) {
        int[] g = new int[n + 1];
        for (int len = 2; len <= n; len++) {
            boolean[] reached = new boolean[len + 2];
            for (int a = 0; a + 2 <= len; a++) {
                int v = g[a] ^ g[len - 2 - a];
                if (v < reached.length) reached[v] = true;
                positions++;
            }
            int v = 0;
            while (reached[v]) v++;
            g[len] = v;
        }
        return g;
    }

    // The turn after the memo: a whole row is its runs side by side, so it is a heap of nim per run,
    // and the row is won exactly when nim says the heaps are.
    public static boolean winsByRuns(String row) {
        int[] g = grundy(row.length());
        int[] heaps = new int[row.length()];
        int k = 0, run = 0;
        for (int i = 0; i <= row.length(); i++) {
            if (i < row.length() && row.charAt(i) == '+') { run++; continue; }
            if (run > 0) heaps[k++] = g[run];
            run = 0;
        }
        return State.nimWins(java.util.Arrays.copyOf(heaps, k));
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert winsByTrying("++++") && !winsByTrying("+") && !winsByTrying("+++++");
        for (int n = 0; n <= 14; n++) {
            String row = pluses(n);
            boolean a = winsByTrying(row), b = winsWithMemo(row, new HashMap<>()), c = winsByRuns(row);
            assert a == b && b == c : n;
        }
        for (String row : new String[] {"++-++", "+++-+++", "++++-++", "++--+++-++++", "+-+-+"}) {
            boolean a = winsByTrying(row), c = winsByRuns(row);
            assert a == c : row;
        }
        int[] g = grundy(10);
        assert g[0] == 0 && g[1] == 0 && g[2] == 1 && g[3] == 1 && g[4] == 2 && g[5] == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {20, 21, 25}) {
            positions = 0; boolean w = winsByTrying(pluses(n));
            System.out.println(n + " plus signs, trying: " + (w ? "first player wins" : "first player loses") + " after " + positions + " rows");
        }
        for (int n : new int[] {20, 21, 25, 32}) {
            positions = 0; long t0 = System.nanoTime(); HashMap<String, Boolean> memo = new HashMap<>();
            boolean w = winsWithMemo(pluses(n), memo);
            System.out.println(n + " plus signs, memo: " + w + " after " + positions + " rows, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        }
        positions = 0; boolean r20 = winsByRuns(pluses(20)); long p20 = positions;
        positions = 0; boolean r = winsByRuns(pluses(1000));
        System.out.println("by runs: 20 " + r20 + " after " + p20 + "; 1,000 " + r + " after " + positions);
        int[] g = grundy(40);
        StringBuilder lost = new StringBuilder();
        for (int n = 0; n <= 40; n++) if (g[n] == 0) lost.append(n).append(' ');
        System.out.println("runs up to 40 that the first player loses: " + lost.toString().trim());
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Who wins a set of nim heaps | state | `State.nimWins` |
| A row of n plus signs | new | `FlipGame.pluses` |
| First try: play every game out | new | `FlipGame.winsByTrying` |
| Each row's answer written down once | new | `FlipGame.winsWithMemo` |
| The value of a run of each length | new | `FlipGame.grundy` |
| A row as one nim heap per run | new | `FlipGame.winsByRuns` |


## What it costs

The table of run values costs about n squared over 2 small steps: 190 for a row of 20 and 499,500 for a row of 1,000, and its room is one number per length. Remembering whole rows cost 4,762 rows for 20 signs, 71,467 for 25 and 1,086,183 for 32, which took about two and a half seconds and a table of strings. Playing every game out cost 26,046,271 rows for 25 signs. Up to 40, the first player loses only on rows of 0, 1, 5, 9, 15, 21, 25, 29, 35 and 39 plus signs, and wins on every other length.


## Where it came from

That every game of this kind, where both players have the same moves and the last to move wins, is worth a nim heap of some size was found by Roland Sprague and, independently, by Patrick Grundy [label: independent][src: Sprague, Tohoku Mathematical Journal 41, 1935; Grundy, Eureka 2, 1939].

Removing two neighbours from a row is the game known as Dawson's Kayles, and its values are worked out in the standard book on such games [label: documented][src: Berlekamp, Conway and Guy, Winning Ways for your Mathematical Plays, Academic Press, 1982].


## Unlocked

- LC 294 Flip Game II · anchor


## The hook

The prize van is loaded for next season's tour. There are 60 prizes, each with a weight and a value, and the van takes 1,000 kilograms. The driver wants the most valuable load that fits. Each prize is in or out, so the loads are the subsets, and counting through them as numbers would mean 1,152,921,504,606,846,976 loads. The van at the fairs found that a half-finished route needed to know only where it was and what it had seen. What does a half-packed van need to know?
