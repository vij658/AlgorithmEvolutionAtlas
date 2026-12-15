---
stop: tabulation
title: Tabulation
class: Tabulation
builds_on: state
ideas: I-L0056
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The sugar-cube game from State was such a success that the fair wants a giant version for the closing night: a pile of a million cubes, with the same rules. Two players take turns removing one, two or three cubes, and whoever takes the last cube wins. Before anyone volunteers to go first, the organisers want the program to say who wins from a million. The program from State answered for 2,000 cubes before anyone could blink, so nobody expects trouble from a bigger pile; it is the same game with the same rules, only taller.

## In hand

State: the only thing that decides the rest of the game is the number of cubes left, so each pile size is a state with one answer, win or lose for the player to move. The memo keeps that answer in a box per pile, so no pile is worked out twice. Under it, Recursion: a method that answers a question by calling itself on smaller questions.

## First try

Ask the memo from the top. State.wins for a million cubes asks about 999,999, which asks about 999,998, and so on, each call waiting inside the one before it until the pile reaches 0, and then the answers come back up and fill the boxes. For 2,000 cubes this is instant. For a million, Java stops with a stack overflow error before it gets anywhere near the bottom.

## The wall

The memo removed the repeated work, but not the waiting. Every call that is still waiting for an answer keeps its place on the call stack, a region of memory that holds one frame per waiting call, and that region is small: big enough for thousands of frames, not for a million. Asking from the top builds a chain of calls as long as the pile, and nothing about the memo shortens it. State already hinted at the way out: its own memo was filled from small piles up so that the calls stayed shallow. Take that idea all the way, and the calls are not needed at all.

## The turn

Look at which boxes each box needs. The box for p cubes needs only the boxes for p - 1, p - 2 and p - 3: the player to move wins if some move leaves the other player in a losing pile. Those are all smaller piles. So fill the boxes in order of pile size, from 0 up. Box 0 is a loss, since there are no cubes to take; box 1 looks at box 0, box 2 at boxes 1 and 0, and when the loop reaches any box, the boxes it needs are already filled. No call waits for another, because there are no calls: one loop, one table, and the last box is the answer. For a million cubes that is 1,000,000 boxes, and the last one says the first player loses, as a pile that is a multiple of 4 always does.

This is tabulation: give every state a box, and fill the boxes in an order where each one's inputs are already filled. The work is the same as the memo's, but the order is chosen by you rather than discovered by the calls.

Most of the work is choosing the state and the order. A row built by a rule from earlier boxes fills from left to right. The cheapest travel passes up to day d need the boxes for the day before, a week before and thirty days before. Cutting the first i items of a row tries every length for the last piece. A knight on a phone keypad needs one box per key for each round, filled from the round before, and a ball on a board needs one table of squares per move. Sometimes a place needs two boxes, one for each choice made there, as when each position is either swapped or kept. And the lowest bookcase for the first i books tries every way to put the last books together on the top shelf.

## The tool

```java
public class Tabulation {
    public static long filled;                           // boxes of a table filled

    // The sugar-cube game from State, filled from the bottom: box p says whether the player to move
    // with p cubes left wins. Box 0 is a loss, and each box looks only at the three boxes below it,
    // which are already filled when the loop gets there.
    public static boolean[] winTable(int n) {
        boolean[] won = new boolean[n + 1];
        for (int p = 1; p <= n; p++) {
            filled++;
            for (int take = 1; take <= 3 && take <= p; take++) if (!won[p - take]) { won[p] = true; break; }
        }
        return won;
    }

    // State's memo asked from the top: wins(n) asks wins(n - 1), which asks wins(n - 2), and so on down,
    // one call waiting inside another. Returns true if that chain of calls fits in the call stack.
    public static boolean topDownFits(int n) {
        try {
            State.wins(n, new boolean[n + 1], new boolean[n + 1]);
            return true;
        } catch (StackOverflowError e) {
            return false;
        }
    }

    // A row built by a rule from earlier boxes: box 2i copies box i, box 2i + 1 adds boxes i and i + 1.
    // The largest box is found with Running best.
    public static int largestGenerated(int n) {
        if (n == 0) return 0;
        int[] box = new int[n + 1];
        box[1] = 1;
        for (int i = 2; i <= n; i++)
            box[i] = Accumulator.isEven(i) ? box[i / 2] : box[i / 2] + box[i / 2 + 1];
        return RunningBest.largest(box);
    }

    // The cheapest passes to cover the travel days of one year: a day pass, a week pass or a 30-day pass.
    // Box d is the cheapest cover for days 1..d; a day you do not travel costs nothing more than the day before.
    public static int cheapestPasses(int[] days, int[] cost) {
        int last = days[days.length - 1];
        boolean[] travel = new boolean[last + 1];
        for (int d : days) travel[d] = true;
        int[] best = new int[last + 1];
        for (int d = 1; d <= last; d++) {
            if (!travel[d]) { best[d] = best[d - 1]; continue; }
            best[d] = Math.min(best[d - 1] + cost[0],
                      Math.min(best[Math.max(0, d - 7)] + cost[1], best[Math.max(0, d - 30)] + cost[2]));
        }
        return best[last];
    }

    // Cut a row into pieces of at most k; each piece counts as its largest times its length.
    // Box i is the best for the first i items: try every length for the last piece.
    public static int bestCutting(int[] arr, int k) {
        int[] best = new int[arr.length + 1];
        for (int i = 1; i <= arr.length; i++) {
            int largest = 0;
            for (int len = 1; len <= k && len <= i; len++) {
                largest = Math.max(largest, arr[i - len]);
                best[i] = Math.max(best[i], best[i - len] + largest * len);
            }
        }
        return best[arr.length];
    }

    // How many numbers of n digits a chess knight can tap on a phone keypad. The state is the key the
    // knight is on; each round fills ten boxes from the ten boxes of the round before.
    public static int knightNumbers(int n) {
        final int MOD = 1_000_000_007;
        int[][] from = {{4, 6}, {6, 8}, {7, 9}, {4, 8}, {0, 3, 9}, {}, {0, 1, 7}, {2, 6}, {1, 3}, {2, 4}};
        long[] ways = new long[10];
        java.util.Arrays.fill(ways, 1);
        for (int round = 2; round <= n; round++) {
            long[] next = new long[10];
            for (int key = 0; key < 10; key++) for (int prev : from[key]) next[key] = (next[key] + ways[prev]) % MOD;
            ways = next;
        }
        long total = 0;
        for (long w : ways) total = (total + w) % MOD;
        return (int) total;
    }

    // Ways for a ball on an m x n board to leave it within maxMove moves. The state is the move and the
    // square; one table of squares per move, filled from the one before.
    public static int waysOff(int m, int n, int maxMove, int row, int col) {
        final int MOD = 1_000_000_007;
        long[][] here = new long[m][n];
        here[row][col] = 1;
        long out = 0;
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        for (int move = 0; move < maxMove; move++) {
            long[][] next = new long[m][n];
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                if (here[r][c] == 0) continue;
                for (int d = 0; d < 4; d++) {
                    int nr = r + dr[d], nc = c + dc[d];
                    if (nr < 0 || nr >= m || nc < 0 || nc >= n) out = (out + here[r][c]) % MOD;
                    else next[nr][nc] = (next[nr][nc] + here[r][c]) % MOD;
                }
            }
            here = next;
        }
        return (int) out;
    }

    // Swap a[i] with b[i] at some places so that both rows strictly increase, with as few swaps as
    // possible. The state is the place and whether it was swapped: two boxes per place.
    public static int fewestSwaps(int[] a, int[] b) {
        int keep = 0, swap = 1;
        for (int i = 1; i < a.length; i++) {
            int k = Integer.MAX_VALUE, s = Integer.MAX_VALUE;
            if (a[i - 1] < a[i] && b[i - 1] < b[i]) { k = Math.min(k, keep); s = Math.min(s, swap + 1); }
            if (b[i - 1] < a[i] && a[i - 1] < b[i]) { k = Math.min(k, swap); s = Math.min(s, keep + 1); }
            keep = k;
            swap = s;
        }
        return Math.min(keep, swap);
    }

    // Books in order on shelves of a given width; a shelf is as tall as its tallest book. Box i is the
    // lowest bookcase for the first i books: try putting the last j books together on the top shelf.
    public static int lowestBookcase(int[][] books, int width) {
        int[] best = new int[books.length + 1];
        for (int i = 1; i <= books.length; i++) {
            best[i] = Integer.MAX_VALUE;
            int w = 0, h = 0;
            for (int j = i; j >= 1; j--) {
                w += books[j - 1][0];
                if (w > width) break;
                h = Math.max(h, books[j - 1][1]);
                best[i] = Math.min(best[i], best[j - 1] + h);
            }
        }
        return best[books.length];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        filled = 0;
        boolean[] won = winTable(1_000_000);
        assert filled == 1_000_000 && !won[1_000_000] && won[999_999];
        for (int p = 0; p <= 40; p++) assert won[p] == (p % 4 != 0) && won[p] == State.winsWithMemo(p);
        assert topDownFits(2_000);
        assert largestGenerated(7) == 3 && largestGenerated(2) == 1 && largestGenerated(0) == 0;
        assert cheapestPasses(new int[]{1, 4, 6, 7, 8, 20}, new int[]{2, 7, 15}) == 11;
        assert cheapestPasses(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 30, 31}, new int[]{2, 7, 15}) == 17;
        assert bestCutting(new int[]{1, 15, 7, 9, 2, 5, 10}, 3) == 84;
        assert knightNumbers(1) == 10 && knightNumbers(2) == 20 && knightNumbers(3) == 46;
        assert waysOff(2, 2, 2, 0, 0) == 6 && waysOff(1, 3, 3, 0, 1) == 12;
        assert fewestSwaps(new int[]{1, 3, 5, 4}, new int[]{1, 2, 3, 7}) == 1;
        assert lowestBookcase(new int[][]{{1, 1}, {2, 3}, {2, 3}, {1, 1}, {1, 1}, {1, 1}, {1, 2}}, 4) == 6;
    }

    public static void main(String[] args) {
        selfCheck();
        filled = 0;
        boolean[] won = winTable(1_000_000);
        System.out.println("pile of 1,000,000: first player " + (won[1_000_000] ? "wins" : "loses") + ", " + filled + " boxes filled");
        System.out.println("asking from the top, 2,000 cubes fit: " + topDownFits(2_000) + "; 1,000,000 cubes fit: " + topDownFits(1_000_000));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Fill the game's boxes from 0 up | new | `Tabulation.winTable` |
| The memo asked from the top | state | `State.wins` |
| Does the top-down chain of calls fit | new | `Tabulation.topDownFits` |
| The memo filled from small piles, to compare | state | `State.winsWithMemo` |
| Even boxes copy, odd boxes add | accumulator | `Accumulator.isEven` |
| The largest box | running-best | `RunningBest.largest` |
| A row built from earlier boxes | new | `Tabulation.largestGenerated` |
| Cheapest cover up to each day | new | `Tabulation.cheapestPasses` |
| Best cutting of the first i items | new | `Tabulation.bestCutting` |
| Ten boxes per round, one per key | new | `Tabulation.knightNumbers` |
| One table of squares per move | new | `Tabulation.waysOff` |
| Two boxes per place: swapped or not | new | `Tabulation.fewestSwaps` |
| Lowest bookcase for the first i books | new | `Tabulation.lowestBookcase` |

## What it costs

Tabulation costs one box per state and, for each box, the work of reading the boxes it depends on: for the game, a million boxes and at most three looks each. It costs the same time as the memo asked from the top, but no stack: the deepest the program ever goes is one loop. When each box needs only the last few, the table can shrink to those few boxes, as the knight's ten boxes per round and the two boxes per place show. When the state has two parts, such as move and square, the table has a box for each pair, and the work is the number of pairs times the moves out of each.

## Where it came from

Richard Bellman named dynamic programming in the 1950s and described filling a table of values for smaller stages in order. [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957]

Filling a table from the smallest cases up, rather than calling down from the largest, was standard in numerical tables long before programs, and the name tabulation for it is common in teaching; I do not know who first used the word this way. [label: unknown]

## Unlocked

- LC 576 Out of Boundary Paths · anchor
- LC 801 Minimum Swaps To Make Sequences Increasing · anchor
- LC 983 Minimum Cost For Tickets · anchor
- LC 1043 Partition Array for Maximum Sum · anchor
- LC 1105 Filling Bookcase Shelves · anchor
- LC 1646 Get Maximum in Generated Array · anchor
- LC 256 Paint House · anchor
- LC 276 Paint Fence · anchor
- LC 3717 Minimum Operations to Make the Array Beautiful · anchor
- LC 3891 Minimum Increase to Maximize Special Indices · anchor
- LC 935 Knight Dialer · structure
- LC 1521 Find a Value of a Mysterious Function Closest to Target · structure
- LC 1824 Minimum Sideway Jumps · structure
- LC 2209 Minimum White Tiles After Covering With Carpets · structure
- LC 3077 Maximum Strength of K Disjoint Subarrays · structure
- LC 3171 Find Subarray With Bitwise OR Closest to K · structure
- LC 3209 Number of Subarrays With AND Value of K · structure
- LC 3277 Maximum XOR Score Subarray Queries · structure
- LC 3332 Maximum Points Tourist Can Earn · structure
- LC 3448 Count Substrings Divisible By Last Digit · structure
- LC 3459 Length of Longest V-Shaped Diagonal Segment · structure
- LC 3877 Minimum Removals to Achieve Target XOR · structure
- LC 2060 Check if an Original String Exists Given Two Encoded Strings · structure
- LC 2361 Minimum Costs Using the Train Line · structure
- LC 2912 Number of Ways to Reach Destination in the Grid · structure

## The hook

One kind of table keeps coming up: at every place, the best so far. The bookcase needed the tallest book among the last few, and the cutting needed the largest item of each piece. Running best gave the largest of a whole row in one pass. The next stop keeps it at every place, from the left and from the right, so that any place can ask what is the tallest to its left and the tallest to its right in one look.
