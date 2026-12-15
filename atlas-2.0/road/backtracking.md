---
stop: backtracking
title: Backtracking
class: Backtracking
builds_on: recursion stack grid-of-boxes index-arithmetic
ideas: I-W0027 I-A0280 I-A0583
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

With the stall map clean, the fair's head of security spreads an eight-by-eight corner of the grid on the table and puts down eight wooden pegs. Each peg is a guard. A guard watches its whole row, its whole column and both diagonals through its square, and the rule is that no guard may stand where another is watching, so that every guard covers ground nobody else covers. She moves the pegs around for a while, gets seven placed, finds no square left for the eighth, and starts again from the empty board. After the third restart she asks whether there is any layout at all, how many there are, and whether there is a way to search that does not throw away everything when one peg goes wrong.

## In hand

Recursion solves a problem by solving the same problem a little smaller and trusting the smaller answer. Stack keeps items in the order they went in and gives back the newest first, which is exactly the order in which things are undone. Grid of boxes gives the board, a box for every square, and Index arithmetic showed that a square's number can be worked out from its row and column and back again. From Diagonal traversal there is one more fact: every square on a slanting line has the same row plus column.

## First try

One guard goes in each row, since two in a row would watch each other. So a layout is a list of eight column numbers, one per row, and there are 8 × 8 × ... × 8 = 16,777,216 such lists. Write each one down, then test the whole layout: does any pair share a column or a diagonal? Count the layouts that pass. This finds the answer, 92 good layouts, and it is plainly correct, because it misses nothing.

## The wall

It is also plainly wasteful. Put the first guard in column 0 and the second in column 0 too, and the layout is already ruined, yet the first try goes on to write out all 262,144 ways of filling the remaining six rows behind that mistake and tests each one in full. The wall is that the test is run only at the end, on a whole layout, so a mistake made in row two is paid for 262,144 times. With nine or ten guards the count of lists grows by a factor of nine or ten for every guard added, and the first try runs out of patience long before the board runs out of squares.

## The turn

Test as you go, and when a choice cannot work, take it back and try the next one, instead of starting over. Place a guard in row 0. Then solve the same problem one row down, which is Recursion: place a guard in row 1 on a square nobody is watching, then row 2, and so on. If a row has no safe square left, the trouble lies with some guard above it, so return to the row above, lift that guard, and move it to its next safe square. This is backtracking.

What makes it fast is one shared board of marks rather than a fresh copy for every attempt. Three rows of yes-or-no marks say which columns and which diagonals are already watched. A downward diagonal is named by row plus column, an upward one by row minus column, so each mark is one box found by arithmetic. Placing a guard sets three marks; lifting it clears the same three. The rule that keeps the whole search honest is the one in the name: change the shared state before going one level deeper, and change it back on the way out, so that the next choice sees the board exactly as it was. The guards standing at any moment sit on a Stack: pushed when placed, popped when lifted, newest first, as an undo should be.

On the 8 × 8 board this tries 15,720 squares in all and still finds all 92 layouts, the first of them putting the guards in columns 0, 4, 7, 5, 2, 6, 1 and 3.

The same shape solves the stall map's next puzzle, finding a word spelled out by stepping from box to side-by-side box, never using a box twice. Start from each box, step to a neighbour holding the next letter, mark each box while it is on the path, and unmark it when the walk backs up. Leave out the unmarking and a box tried on a dead-end path stays marked for good: on the small grid in the checks, the word AAB is there to be found, and the walk without the undo misses it.

## The tool

```java
public class Backtracking {
    public static long tried;                            // placements or steps tried

    // The first try: write down every way to put one guard in each row (8 rows, 8 columns each, 8^8 ways)
    // and test each whole layout at the end.
    public static int guardsByTryingAll(int n) {
        int[] col = new int[n];
        long ways = 1;
        for (int i = 0; i < n; i++) ways *= n;
        int good = 0;
        for (long w = 0; w < ways; w++) {
            long x = w;
            for (int r = 0; r < n; r++) { col[r] = (int) (x % n); x /= n; }
            tried++;
            if (noTwoMeet(col, n)) good++;
        }
        return good;
    }

    public static boolean noTwoMeet(int[] col, int rows) {
        for (int a = 0; a < rows; a++)
            for (int b = a + 1; b < rows; b++)
                if (col[a] == col[b] || Math.abs(col[a] - col[b]) == b - a) return false;
        return true;
    }

    // Backtracking: one shared board of marks. Place a guard, mark its column and both diagonals, go to the
    // next row; on the way back, unmark them so the next column sees the board as it was. The guards
    // standing are kept on a stack: pushed when placed, popped when taken back.
    public static int guards(int n) {
        boolean[] colTaken = new boolean[n], downTaken = new boolean[2 * n], upTaken = new boolean[2 * n];
        int[] standing = StopStack.newStack(n);
        return place(0, n, colTaken, downTaken, upTaken, standing);
    }

    public static int place(int r, int n, boolean[] colTaken, boolean[] downTaken, boolean[] upTaken, int[] standing) {
        if (r == n) return 1;
        int found = 0;
        for (int c = 0; c < n; c++) {
            tried++;
            int down = r + c, up = r - c + n;            // a diagonal is named by a sum or a difference
            if (colTaken[c] || downTaken[down] || upTaken[up]) continue;
            colTaken[c] = downTaken[down] = upTaken[up] = true;
            StopStack.push(standing, c);
            found += place(r + 1, n, colTaken, downTaken, upTaken, standing);
            StopStack.pop(standing);
            colTaken[c] = downTaken[down] = upTaken[up] = false;
        }
        return found;
    }

    // The first layout found, row by row, or null.
    public static int[] firstLayout(int n) {
        int[] col = new int[n];
        return firstFrom(0, n, col, new boolean[n], new boolean[2 * n], new boolean[2 * n]) ? col : null;
    }

    public static boolean firstFrom(int r, int n, int[] col, boolean[] ct, boolean[] dt, boolean[] ut) {
        if (r == n) return true;
        for (int c = 0; c < n; c++) {
            if (ct[c] || dt[r + c] || ut[r - c + n]) continue;
            ct[c] = dt[r + c] = ut[r - c + n] = true;
            col[r] = c;
            if (firstFrom(r + 1, n, col, ct, dt, ut)) return true;
            ct[c] = dt[r + c] = ut[r - c + n] = false;
        }
        return false;
    }

    // Word search: can the word be traced through the grid by steps up, down, left or right, using no box
    // twice? A box is marked while it is on the path and unmarked when the walk backs up.
    public static boolean traceable(char[][] g, String word) {
        boolean[][] onPath = new boolean[g.length][g[0].length];
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (walk(g, word, 0, r, c, onPath, true)) return true;
        return false;
    }

    // The same walk with the unmarking left out: a box once tried stays marked for good.
    public static boolean traceableWithoutUndo(char[][] g, String word) {
        boolean[][] onPath = new boolean[g.length][g[0].length];
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (walk(g, word, 0, r, c, onPath, false)) return true;
        return false;
    }

    public static boolean walk(char[][] g, String word, int i, int r, int c, boolean[][] onPath, boolean undo) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length) return false;
        if (onPath[r][c] || g[r][c] != word.charAt(i)) return false;
        tried++;
        if (i == word.length() - 1) return true;
        onPath[r][c] = true;
        boolean ok = walk(g, word, i + 1, r + 1, c, onPath, undo) || walk(g, word, i + 1, r - 1, c, onPath, undo)
                  || walk(g, word, i + 1, r, c + 1, onPath, undo) || walk(g, word, i + 1, r, c - 1, onPath, undo);
        if (undo) onPath[r][c] = false;
        return ok;
    }

    // Restore IP addresses: cut a string of digits into four numbers from 0 to 255, no leading zeros.
    // Choose the length of each piece in turn, go on, and take the choice back.
    public static java.util.List<String> addresses(String digits) {
        java.util.List<String> out = new java.util.ArrayList<>();
        cut(digits, 0, new String[4], 0, out);
        return out;
    }

    public static void cut(String s, int at, String[] parts, int k, java.util.List<String> out) {
        if (k == 4) { if (at == s.length()) out.add(String.join(".", parts)); return; }
        for (int len = 1; len <= 3 && at + len <= s.length(); len++) {
            String p = s.substring(at, at + len);
            if ((len > 1 && p.charAt(0) == '0') || Integer.parseInt(p) > 255) break;
            parts[k] = p;
            cut(s, at + len, parts, k + 1, out);
        }
    }

    // Numbers with same consecutive differences: every n-digit number whose neighbouring digits differ by k.
    public static java.util.List<Integer> sameSteps(int n, int k) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        for (int d = 1; d <= 9; d++) grow(d, d, 1, n, k, out);
        return out;
    }

    public static void grow(int num, int last, int len, int n, int k, java.util.List<Integer> out) {
        if (len == n) { out.add(num); return; }
        if (last + k <= 9) grow(num * 10 + last + k, last + k, len + 1, n, k, out);
        if (k > 0 && last - k >= 0) grow(num * 10 + last - k, last - k, len + 1, n, k, out);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        tried = 0;
        assert guardsByTryingAll(8) == 92 && tried == 16_777_216;
        tried = 0;
        assert guards(8) == 92 && tried == TRIED8;
        assert java.util.Arrays.equals(firstLayout(8), new int[]{0, 4, 7, 5, 2, 6, 1, 3});
        assert guards(4) == 2 && guards(6) == 4 && firstLayout(3) == null;
        char[][] g = {"SEND".toCharArray(), "ESAB".toCharArray(), "NDMA".toCharArray()};
        assert traceable(g, "SEND") && traceable(g, "SEAS") == false && traceable(g, "BAND");
        char[][] h = {"CAA".toCharArray(), "AAA".toCharArray(), "BCD".toCharArray()};
        assert traceable(h, "AAB") && !traceableWithoutUndo(h, "AAB");
        assert addresses("25525511135").equals(java.util.Arrays.asList("255.255.11.135", "255.255.111.35"));
        assert addresses("0000").equals(java.util.Arrays.asList("0.0.0.0"));
        assert sameSteps(3, 7).equals(java.util.Arrays.asList(181, 292, 707, 818, 929));
    }
    static final long TRIED8 = 15_720;

    public static void main(String[] args) {
        tried = 0; System.out.println("all layouts: " + guardsByTryingAll(8) + " good of " + tried);
        tried = 0; System.out.println("backtracking: " + guards(8) + " good, " + tried + " squares tried");
        System.out.println("first: " + java.util.Arrays.toString(firstLayout(8)));
        char[][] h = {"CAA".toCharArray(), "AAA".toCharArray(), "BCD".toCharArray()};
        System.out.println("AAB " + traceable(h, "AAB") + " without undo " + traceableWithoutUndo(h, "AAB"));
        System.out.println(addresses("25525511135"));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: every layout, tested at the end | new | `Backtracking.guardsByTryingAll` |
| Does any pair of guards watch each other | new | `Backtracking.noTwoMeet` |
| Place, go deeper, lift: count every layout | new | `Backtracking.guards` |
| One row at a time, marks set and cleared | new | `Backtracking.place` |
| The guards standing, newest on top | stack | `StopStack.push` |
| Lift the newest guard | stack | `StopStack.pop` |
| Stop at the first layout | new | `Backtracking.firstLayout` |
| Trace a word through the grid | new | `Backtracking.traceable` |
| Mark on the way in, unmark on the way out | new | `Backtracking.walk` |
| The walk with the undo left out | new | `Backtracking.traceableWithoutUndo` |
| Cut digits into four numbers from 0 to 255 | new | `Backtracking.addresses` |
| Grow numbers whose neighbouring digits differ by k | new | `Backtracking.sameSteps` |

## What it costs

The first try costs n to the power n layouts, each tested in about n² / 2 pair checks: 16,777,216 layouts for eight guards. Backtracking has no neat formula, because the cost is the number of partial layouts that survive their tests, but it is far smaller: 15,720 squares tried for eight guards. Each try costs three mark checks, so time per step is constant. Memory is the board of marks, about 5n boxes, plus one level of the call for every row placed, so n levels deep. The word search tries at most every box as a start and at most three new directions per letter after the first, so about rows × columns × 3 to the power of the word's length in the worst case, with one mark per box.

## Where it came from

The puzzle of placing eight queens on a chessboard so that none attacks another was published by the chess composer Max Bezzel in 1848. [label: documented] [src: Berliner Schachzeitung, 1848, puzzle by Max Bezzel]

The search method was described and named in print by Golomb and Baumert in 1965. [label: documented] [src: S. W. Golomb and L. D. Baumert, Backtrack Programming, Journal of the ACM 12(4), 1965]

The word backtrack is often credited to D. H. Lehmer in the 1950s; I have not checked a source for that. [label: unknown]

## Unlocked

- LC 79 Word Search · anchor
- LC 93 Restore IP Addresses · anchor
- LC 756 Pyramid Transition Matrix · anchor
- LC 967 Numbers With Same Consecutive Differences · anchor
- LC 247 Strobogrammatic Number II · anchor
- LC 679 24 Game · structure
- LC 1079 Letter Tile Possibilities · structure
- LC 1219 Path with Maximum Gold · structure
- LC 1774 Closest Dessert Cost · structure
- LC 2065 Maximum Path Quality of a Graph · structure
- LC 488 Zuma Game · structure
- LC 1999 Smallest Greater Multiple Made of Two Digits · structure
- LC 3799 Word Squares II · structure
- LC 3955 Valid Binary Strings With Cost Limit · structure
- LC 4129 Count K-Products in Range · structure
- LC 695 Max Area of Island · constraint
- LC 1391 Check if There is a Valid Path in a Grid · constraint
- LC 1415 The k-th Lexicographical String of All Happy Strings of Length n · constraint
- LC 1718 Construct the Lexicographically Largest Valid Sequence · constraint
- LC 1723 Find Minimum Time to Finish All Jobs · constraint
- LC 2556 Disconnect Path in a Binary Matrix by at Most One Flip · constraint
- LC 2597 The Number of Beautiful Subsets · constraint
- LC 3211 Generate Binary Strings Without Adjacent Zeros · constraint
- LC 301 Remove Invalid Parentheses · combo
- LC 1240 Tiling a Rectangle with the Fewest Squares · combo

## The hook

The guards came off the stack in the reverse of the order they went on, and that is the next job. The fair's delivery van follows a chain of stops, each stop's card saying only which stop comes next. Tomorrow the van must drive the route backwards, from the last stop to the first. There is no room for a second set of cards, and no card says which stop came before it. Every link in the chain has to be turned around, one card at a time, without losing the rest of the chain while one card is in hand.
