---
stop: boyer-moore-majority-vote
title: Boyer-Moore majority vote
class: BoyerMooreMajorityVote
builds_on: one-pass-over-the-row grid-of-boxes accumulator
ideas: I-A0054 I-A0052
borrows:
status: draft
date: 2026-12-15
---

## The scene

The warehouse controller from the last stop has kept every word it sent for a week: one reading a second, 604,800 readings, each a 32-bit picture of which doors were open. The insurer has asked a plain question. Is there a usual state, one picture of the doors that shows up in more than half of all the readings? If there is, they want to know which one it is, because that is what they will price the policy on.

The manager suspects there is: most of the time the warehouse sits with the same three doors open for ventilation. But suspecting is not an answer, and the log is long. The machine has to find the reading that fills more than half the row, if there is one, and say so plainly if there is not.

Upstairs, the office has a second puzzle of its own. Its wall display is a grid of lamps that runs a little screensaver: every lamp looks at its eight neighbours and decides whether to be lit in the next frame. Someone wants it to run on a smaller controller with no room for a second copy of the grid. That one will join the story halfway through.

## In hand

From One pass over the row you have the habit of reading a row once, left to right, carrying what you need. From The running total you have the variable that lives outside the loop and changes once a round. From Grid of boxes you have a picture as rows of boxes, cell (r, c) found by its two numbers, and its eight neighbours found by stepping one row or column either way. From Count set bits (Kernighan) you have the habit of treating a number as a row of bits, and the tools to read and write single bits: `& 1`, `|`, and the shift `>>`.

## First try

Take the readings one at a time and count each one across the whole log. The moment one of them is seen in more than half of the places, that is the usual state. If the usual state happens to be the very first reading, this finishes after one pass of the row, and on a small log it finishes quickly whatever the order.

## The wall

The order is the trouble. Picture a log of 20,001 readings in which the first 10,000 are all different, odd one-off states, and the last 10,001 are the usual state. The first try counts each of the first 10,000 across all 20,001 places before it reaches one that wins: 200,030,001 looks for a row of twenty thousand. For the full week of 604,800 readings the worst case is 604,800 × 604,800 = 365,783,040,000 looks.

A tally would read the row once, but a reading is any 32-bit number, so a box for every possible reading means 4,294,967,296 boxes. That is the same wall the lone ticket met in Xor cancels itself, and there is no cancelling trick here, because the usual state does not come in pairs.

## The turn

Think of the row as an election in which every reading is a vote. Keep one candidate and a count of its votes. Each new reading that matches the candidate adds a vote. Each reading that does not match takes one away: picture it as pairing off with one of the candidate's supporters, both leaving the room. When the count reaches zero, the next reading becomes the new candidate with one vote.

Why does that find the winner? Every vote that goes away goes away with a partner that is a different reading. If one reading fills more than half the row, it cannot be paired off completely: there are not enough other readings to pair it with. So whatever is left standing at the end, holding at least one vote, must be it. On the log with 10,000 one-offs and 10,001 usual readings, the one-offs pair off with each other, the count is zero after the 10,000th, and the usual state takes over and holds.

There is one catch. If no reading fills more than half the row, the method still hands you a candidate: for 1, 2, 3 it names 3. So the vote gives a suspect, not a verdict. A second pass counts the suspect and checks it really fills more than half. Two passes, 40,002 looks for the twenty-thousand-reading log, two numbers of memory.

The same idea of keeping something small in a spare place solves the office's screensaver. Each lamp's next state depends on its neighbours' current states. Write the new state straight into the grid and the neighbours still to come read a mixture of old and new. A row of three lit lamps should turn into a column of three; written straight in, it turns into four lamps in the wrong shape. A second copy of the grid would fix it, but a 1,000 × 1,000 display needs a million more boxes. The fix is the bit trick from the last stop: each box holds a number, and only the lowest bit is in use. Keep the old state in bit 0, which every neighbour reads with `& 1`, and write the new state into bit 1 with `| 2`. When every lamp has decided, one more pass shifts every box right by one, `>> 1`, and the new state slides into place.

## The tool

```java
public class BoyerMooreMajorityVote {
    public static long looks;                          // readings looked at, so we can count the work

    // The first try: for each reading, count it across the whole row; stop at the first with more than half.
    public static int majorityByCounting(int[] row) {
        for (int i = 0; i < row.length; i++) {
            int seen = 0;
            for (int j = 0; j < row.length; j++) {
                looks++;
                if (row[j] == row[i]) seen++;
            }
            if (2L * seen > row.length) return row[i];
        }
        throw new IllegalArgumentException("no reading fills more than half the row");
    }

    // The turn: one candidate and its votes. A match adds a vote, anything else takes one away;
    // at zero votes the next reading becomes the candidate.
    public static int candidate(int[] row) {
        int cand = 0, votes = 0;
        for (int x : row) {
            looks++;
            if (votes == 0) { cand = x; votes = 1; }
            else if (x == cand) votes++;
            else votes--;
        }
        return cand;
    }

    public static int countOf(int[] row, int value) {
        int seen = 0;
        for (int x : row) {
            looks++;
            if (x == value) seen++;
        }
        return seen;
    }

    // The candidate is only a suspect: a second pass counts it, since a row may have no majority at all.
    public static boolean isMajority(int[] row, int value) {
        return 2L * countOf(row, value) > row.length;
    }

    // Minimum Index of a Valid Split: the first place to cut so both halves keep the row's majority value.
    public static int firstValidSplit(int[] row) {
        int d = candidate(row), total = countOf(row, d), left = 0;
        for (int i = 0; i < row.length - 1; i++) {
            if (row[i] == d) left++;
            if (2 * left > i + 1 && 2 * (total - left) > row.length - i - 1) return i;
        }
        return -1;
    }

    // Live neighbours of cell (r, c), reading only bit 0 of each box: the old state.
    public static int liveAround(int[][] g, int r, int c) {
        int live = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int rr = r + dr, cc = c + dc;
                if ((dr != 0 || dc != 0) && rr >= 0 && rr < g.length && cc >= 0 && cc < g[0].length) live += g[rr][cc] & 1;
            }
        }
        return live;
    }

    // The screensaver the naive way: write each new state straight into the grid.
    public static void stepNaively(int[][] g) {
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[0].length; c++) {
                int live = liveAround(g, r, c);
                g[r][c] = (live == 3 || (live == 2 && g[r][c] == 1)) ? 1 : 0;
            }
        }
    }

    // Game of life in place: bit 0 holds the old state, bit 1 the new one; a last pass slides bit 1 down.
    public static void step(int[][] g) {
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[0].length; c++) {
                int live = liveAround(g, r, c);
                if (live == 3 || (live == 2 && (g[r][c] & 1) == 1)) g[r][c] |= 2;
            }
        }
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[0].length; c++) g[r][c] >>= 1;
        }
    }

    public static int[] demoLog() {
        int[] row = new int[20_001];
        for (int i = 0; i < 10_000; i++) row[i] = 100 + i;   // 10,000 one-off states
        for (int i = 10_000; i < row.length; i++) row[i] = 7; // then the usual state, 10,001 times
        return row;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] log = demoLog();
        looks = 0;
        assert majorityByCounting(log) == 7 && looks == 200_030_001L;
        looks = 0;
        int suspect = candidate(log);
        assert suspect == 7 && isMajority(log, suspect) && looks == 40_002;
        assert 604_800L * 604_800L == 365_783_040_000L;
        assert candidate(new int[]{7, 7, 5, 7, 5, 5, 7}) == 7;
        assert candidate(new int[]{1, 2, 3}) == 3 && !isMajority(new int[]{1, 2, 3}, 3);
        assert firstValidSplit(new int[]{1, 2, 2, 2}) == 2;
        assert firstValidSplit(new int[]{2, 1, 3, 1, 1, 1, 7, 1, 2, 1}) == 4;
        assert firstValidSplit(new int[]{3, 3, 3, 3, 7, 2, 2}) == -1;
        int[][] naive = {{0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}, {0, 1, 1, 1, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}};
        stepNaively(naive);
        assert java.util.Arrays.deepEquals(naive, new int[][]{{0, 0, 0, 0, 0}, {0, 0, 1, 1, 0}, {0, 1, 0, 1, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}});
        int[][] blinker = {{0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}, {0, 1, 1, 1, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}};
        step(blinker);
        assert java.util.Arrays.deepEquals(blinker, new int[][]{{0, 0, 0, 0, 0}, {0, 0, 1, 0, 0}, {0, 0, 1, 0, 0}, {0, 0, 1, 0, 0}, {0, 0, 0, 0, 0}});
        step(blinker);
        assert blinker[2][1] == 1 && blinker[2][2] == 1 && blinker[2][3] == 1 && blinker[1][2] == 0;
        int[][] g = {{0, 1, 0}, {0, 0, 1}, {1, 1, 1}, {0, 0, 0}};
        step(g);
        assert java.util.Arrays.deepEquals(g, new int[][]{{0, 0, 0}, {1, 0, 1}, {0, 1, 1}, {0, 1, 0}});
    }

    public static void main(String[] args) {
        selfCheck();
        int[] log = demoLog();
        looks = 0;
        majorityByCounting(log);
        System.out.println("counting each reading: " + looks + " looks");
        looks = 0;
        int suspect = candidate(log);
        boolean real = isMajority(log, suspect);
        System.out.println("vote then check: " + suspect + " (" + real + ") in " + looks + " looks");
        System.out.println("1, 2, 3 names " + candidate(new int[]{1, 2, 3}) + ", which fills more than half: " + isMajority(new int[]{1, 2, 3}, 3));
        int[][] blinker = {{0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}, {0, 1, 1, 1, 0}, {0, 0, 0, 0, 0}, {0, 0, 0, 0, 0}};
        step(blinker);
        System.out.println("a row of three becomes: " + java.util.Arrays.deepToString(blinker));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: count every reading across the row | new | `BoyerMooreMajorityVote.majorityByCounting` |
| One candidate, one vote count, one pass | new | `BoyerMooreMajorityVote.candidate` |
| Count one value along the row | new | `BoyerMooreMajorityVote.countOf` |
| Check the suspect really fills more than half | new | `BoyerMooreMajorityVote.isMajority` |
| The first cut that keeps the majority on both sides | new | `BoyerMooreMajorityVote.firstValidSplit` |
| Live neighbours, reading only the old bit | new | `BoyerMooreMajorityVote.liveAround` |
| The screensaver written straight in, and wrong | new | `BoyerMooreMajorityVote.stepNaively` |
| New state in bit 1, then shift it down | new | `BoyerMooreMajorityVote.step` |

## What it costs

The vote reads the row once and the check reads it once more: 40,002 looks for the twenty-thousand-reading log against 200,030,001 for counting every reading, and for the week's 604,800 readings 1,209,600 looks against a worst case of over 365 billion. Memory is two numbers, the candidate and its votes. The in-place screensaver reads each lamp's eight neighbours once and then makes one more pass to shift, so a 1,000 × 1,000 display costs about nine million looks a frame and no second grid.

## Where it came from

Robert Boyer and J Strother Moore found the voting method in 1980 and published it in a report on mechanically checked proofs, using it as an example program [label: documented] [src: R. S. Boyer and J S. Moore, "MJRTY: A Fast Majority Vote Algorithm", in Automated Reasoning: Essays in Honor of Woody Bledsoe, 1991; first as a 1981 technical report].

The screensaver's rule is John Conway's Game of Life, made popular by Martin Gardner's column in 1970 [label: documented] [src: M. Gardner, "Mathematical Games", Scientific American, October 1970]. Keeping the next state in a spare bit of the same cell is a common programmer's trick with no known first user [label: folklore].

## Unlocked

- LC 169 Majority Element · anchor
- LC 289 Game of Life · anchor
- LC 2780 Minimum Index of a Valid Split · constraint
- LC 3785 Minimum Swaps to Avoid Forbidden Values · combo

## The hook

The vote kept two numbers and a row. Some jobs want to keep a whole line of things and take them off at either end. The warehouse's loading bay is one: lorries queue at the gate, the front one is served, but a lorry that has been waiting too long may be sent away from the back, and a priority delivery may jump to the front. A stack lets you work at one end and a queue at the other. What do you build when you need both ends at once?
