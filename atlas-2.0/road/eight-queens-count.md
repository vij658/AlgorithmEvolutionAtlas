---
stop: eight-queens-count
title: Eight queens count
class: EightQueensCount
builds_on: n-queens accumulator
ideas: I-A0968
borrows:
status: draft
date: 2026-12-16
---

## The scene

A chess club prints a puzzle sheet each month, and this month's question is how many ways there are to set 12 queens on a board of 12 by 12 squares so that no queen attacks another along a row, a column or a diagonal. The club only wants the number for the answers page, not the boards themselves. Next month it plans the same question for 14 queens, and the club's old laptop at the front desk has little memory to spare.

## In hand

From stop 252 (N-Queens) the search that places one queen per row, trying each free column and stepping back when a row has none. From stop 7 (accumulator) the running total that grows by one each time something is found.

## First try

Run the search of stop 252, which builds each board that works as a list of rows of squares and keeps every board it finds. When it is done, count the boards in the list.

## The wall

For 12 queens the list holds 14,200 boards, 2,044,800 squares in all, only to be counted and thrown away. For 14 queens it would hold 365,596 boards and 71,656,816 squares, more than the old laptop can keep.

## The turn

Keep the search and drop the boards. A board that reaches the last row adds one to a running count and is forgotten. Even the taken squares need no board: three numbers, one bit per column, say which columns and which diagonals are taken, and the diagonals shift one place with each row. The 12 queens take 856,188 placements and give 14,200.

## The tool

```java
public class EightQueensCount {
    public static long work;                             // squares tried

    // The first try: build every board with the search of stop 252, keep them all, and count the list.
    public static int countByListing(int n) {
        return NQueens.solveNQueens(n).size();
    }

    // How many characters the listed boards hold: n rows of n squares for each board.
    public static long charactersKept(int n) {
        long boards = countByListing(n);
        return boards * n * n;
    }

    // The turn: the same search, row by row, but a board that reaches the last row adds one to a running
    // count and is forgotten. Three numbers say which columns and which diagonals are taken: bit c of cols
    // is column c, and the two diagonal numbers shift by one place each row, so a row's free squares are
    // the bits none of the three hold.
    public static int totalNQueens(int n) {
        return count(n, 0, 0, 0, 0);
    }

    public static int count(int n, int row, int cols, int down, int up) {
        if (row == n) return 1;
        int total = 0;
        int all = (1 << n) - 1;
        int free = all & ~(cols | down | up);
        while (free != 0) {
            int bit = free & -free;                       // the lowest free square of this row
            free -= bit;
            work++;
            total += count(n, row + 1, cols | bit, ((down | bit) << 1) & all, (up | bit) >> 1);
        }
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 52: n 4 has 2 ways, n 1 has 1.
        assert totalNQueens(4) == 2 && totalNQueens(1) == 1;
        int[] known = {1, 0, 0, 2, 10, 4, 40, 92, 352, 724};
        for (int n = 1; n <= 9; n++) assert totalNQueens(n) == known[n - 1] && countByListing(n) == known[n - 1];
        assert totalNQueens(10) == 724 && totalNQueens(8) == 92;
        // The scene: 12 queens. The list holds 14,200 boards; the count keeps one number.
        assert countByListing(12) == 14_200 && charactersKept(12) == 2_044_800L;
        work = 0; int c = totalNQueens(12); long tried = work;
        assert c == 14_200 && tried == 856_188;
        // With 14 queens a list would hold 365,596 boards of 196 squares each.
        assert totalNQueens(14) == 365_596;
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
| First try: list the boards and count them | n-queens | `NQueens.solveNQueens` |
| First try: the list counted | new | `EightQueensCount.countByListing` |
| What the list holds | new | `EightQueensCount.charactersKept` |
| A count in place of a list | new | `EightQueensCount.totalNQueens` |
| One row of the search, with three numbers for taken lines | new | `EightQueensCount.count` |

## What it costs

The same number of placements as the listing search, but the space is one count and three numbers for each row on the call stack, rather than every board found.

## Where it came from

Counting queen placements with one number for the columns and two for the diagonals, shifted each row, is a well-known way to count solutions without listing them [label: folklore].

## Unlocked

- LC 52 N-Queens-II · anchor

## The hook

A word game takes a word, cuts it into two parts, may swap the two parts, and then does the same inside each part, again and again. A player is shown two words of 16 letters and must say whether one could have come from the other. Trying every cut and every swap explodes. Can answers for shorter pieces be saved and shared?
