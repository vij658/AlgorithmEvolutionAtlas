---
stop: tree-numbered-level-by-level
title: Tree numbered level by level
class: TreeNumberedLevelByLevel
builds_on: index-arithmetic doubling
ideas: I-W0004
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club's knockout tournament has 64 players and 63 matches, and the organiser numbers the matches from the top of the bracket down: the final is match 1, the semi-finals are 2 and 3, the quarter-finals 4 to 7, and so on, until the 32 first-round matches carry the numbers 32 to 63. Results come in by text message, a match number and a winner, and the scoreboard has to move each winner on to the right next match. The winner of match 37 has just texted in. Where does that player go, and how many more matches stand between them and the final?

## In hand

From Index arithmetic you have the habit of treating a box number as a number you can compute with: row i / 50 and column i % 50 told you where light i lived without looking at the grid. From Double and halve you have doubling and halving as the cheapest operations there are, and powers of two built by squaring. Index arithmetic also left you `reversed`, which turns a row round.

## First try

Write the bracket down as a table, one row per match, naming the two matches that feed it. Fill it in reading order: match 1 is fed by 2 and 3, match 2 by 4 and 5, match 3 by 6 and 7. To move a winner on, read the table from the top until you find the row that names their match. For match 37 that is row 18, after reading 18 rows.

## The wall

The table works and it is slow. The club's online cousin runs a bracket for 1,048,576 players: 1,048,575 matches and a table of 2,097,150 numbers. Taking the last first-round match all the way to the final by reading the table, one row search per round, read 1,048,555 rows. Every search starts again from the top, because nothing in the table says where to look. And to know which round a match is in, you would have to count the levels as you write the table.

## The turn

Look at the table you filled in. Row m was fed by 2m and 2m + 1 every single time: 1 by 2 and 3, 2 by 4 and 5, 18 by 36 and 37. That is not luck. Each level of the bracket has twice as many matches as the one above it, so numbering level by level from 1 makes every level start at a power of two, and the two feeders of match m land at 2m and 2m + 1. Then the table is not needed at all. The winner of match k goes to match k / 2, with the remainder thrown away: 37 goes to 18. The other feeder of that match, the opponent's, is the neighbour with the same half: 36.

The level of a match is how many times its number halves before it reaches 1, and level d holds the numbers from 2 to the power d up to twice that, minus one. Match 37 halves five times, 37, 18, 9, 4, 2, 1, so it is five rounds from the final, and it sits on level 5, which runs from 32 to 63. Two winners meet at the first match their halvings share: keep halving whichever number is bigger until the two agree. And if some levels are numbered from the other end, a label on a turned level becomes a plain number by subtracting it from the level's first plus last number.

## The tool

```java
public class TreeNumberedLevelByLevel {
    public static long rounds;                           // rows read or halvings made

    // The first try: write the bracket down as a table. Row m says which two matches feed match m.
    // Fill it in reading order: match 1 is fed by the next two numbers not yet used, then match 2, and so on.
    public static int[][] writeBracket(int matches) {
        int[][] feeds = new int[matches + 1][];
        int next = 2;
        for (int m = 1; next + 1 <= matches; m++) {
            feeds[m] = new int[]{next, next + 1};
            next += 2;
        }
        return feeds;
    }

    // Which match does the winner of match k play next? Read the table from the top until a row names k.
    public static int nextMatchByScanning(int[][] feeds, int k) {
        for (int m = 1; m < feeds.length; m++) {
            rounds++;
            if (feeds[m] != null && (feeds[m][0] == k || feeds[m][1] == k)) return m;
        }
        return 0;                                        // match 1 is the final: nothing comes after it
    }

    // Numbered level by level from 1, match k is fed by 2k and 2k + 1, and feeds k / 2.
    public static int parent(int k) { return k / 2; }
    public static int leftFeeder(int k) { return 2 * k; }
    public static int rightFeeder(int k) { return 2 * k + 1; }
    public static int opponentFeeder(int k) { return k % 2 == 0 ? k + 1 : k - 1; }

    // The level of k is how many times it halves before reaching 1. The final is level 0.
    public static int level(int k) {
        int d = 0;
        while (k > 1) { rounds++; k /= 2; d++; }
        return d;
    }

    // Level d runs from 2 to the power d up to twice that, minus one.
    public static long levelStart(int d) { return (long) Doubling.pow(2, d); }
    public static long levelEnd(int d) { return 2 * levelStart(d) - 1; }

    // Every match from k up to the final, final first: halve all the way, then turn the list round.
    public static int[] pathFromTop(int k) {
        int[] up = new int[level(k) + 1];
        for (int i = 0; i < up.length; i++) { up[i] = k; k = parent(k); }
        return IndexArithmetic.reversed(up);
    }

    // The match where the winners of a and b would meet: halve the deeper one until both are the same match.
    public static int meetingMatch(int a, int b) {
        while (a != b) {
            rounds++;
            if (a > b) a /= 2; else b /= 2;
        }
        return a;
    }

    // Zigzag labels: levels 0, 2, 4, ... are numbered left to right, levels 1, 3, 5, ... right to left.
    // On a turned level the label of the box at plain number k is start + end - k, and the same sum turns it back.
    public static int mirrorOnLevel(int k) {
        int d = level(k);
        return (int) (levelStart(d) + levelEnd(d) - k);
    }

    public static int[] zigzagPathFromTop(int label) {
        int d = level(label);
        int plain = d % 2 == 1 ? mirrorOnLevel(label) : label;
        int[] path = pathFromTop(plain);
        for (int i = 0; i < path.length; i++) if (i % 2 == 1) path[i] = mirrorOnLevel(path[i]);
        return path;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] bracket = writeBracket(63);              // 64 players, 63 matches
        rounds = 0;
        assert nextMatchByScanning(bracket, 37) == 18 && rounds == 18;
        assert parent(37) == 18 && leftFeeder(18) == 36 && rightFeeder(18) == 37 && opponentFeeder(37) == 36;
        assert level(37) == 5 && level(1) == 0 && levelStart(5) == 32 && levelEnd(5) == 63;
        int[] p = pathFromTop(37);
        assert p.length == 6 && p[0] == 1 && p[1] == 2 && p[2] == 4 && p[3] == 9 && p[4] == 18 && p[5] == 37;
        assert meetingMatch(37, 40) == 2 && meetingMatch(37, 50) == 1 && meetingMatch(37, 36) == 18;
        int[] z = zigzagPathFromTop(14);
        assert z.length == 4 && z[0] == 1 && z[1] == 3 && z[2] == 4 && z[3] == 14;
        int[] z2 = zigzagPathFromTop(26);
        assert z2.length == 5 && z2[1] == 2 && z2[2] == 6 && z2[3] == 10 && z2[4] == 26;
    }

    public static void main(String[] args) {
        selfCheck();
        int matches = (1 << 20) - 1;                     // 1,048,576 players
        int[][] bracket = writeBracket(matches);
        int k = matches;
        rounds = 0;
        while (k > 1) k = nextMatchByScanning(bracket, k);
        System.out.println("last first-round match to the final by reading the table: " + rounds + " rows read");
        rounds = 0;
        int steps = pathFromTop(matches).length - 1;
        System.out.println("the same path by halving: " + steps + " steps, " + rounds + " halvings");
        System.out.println("match 37: next " + parent(37) + ", level " + level(37) + ", path " + java.util.Arrays.toString(pathFromTop(37)));
        System.out.println("zigzag label 14: " + java.util.Arrays.toString(zigzagPathFromTop(14)));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: write the bracket as a table | new | `TreeNumberedLevelByLevel.writeBracket` |
| Read the table from the top for the next match | new | `TreeNumberedLevelByLevel.nextMatchByScanning` |
| Next match is k / 2, feeders 2k and 2k + 1 | new | `TreeNumberedLevelByLevel.parent` |
| The other feeder of the same match | new | `TreeNumberedLevelByLevel.opponentFeeder` |
| Count the halvings to find the level | new | `TreeNumberedLevelByLevel.level` |
| Where a level starts: a power of two | doubling | `Doubling.pow` |
| Halve up to the final, then turn the list round | index-arithmetic | `IndexArithmetic.reversed` |
| Halve the bigger number until the two meet | new | `TreeNumberedLevelByLevel.meetingMatch` |
| A turned level: first plus last minus the label | new | `TreeNumberedLevelByLevel.mirrorOnLevel` |
| The zigzag path from the final down | new | `TreeNumberedLevelByLevel.zigzagPathFromTop` |

## What it costs

Moving a winner on is one division, with no table to keep. The whole path from a first-round match to the final costs one halving per level: 19 halvings for the 1,048,576-player bracket, against 1,048,555 rows read by the first try, and the first try also kept 2,097,150 numbers in its table. Finding where two winners meet costs at most two halvings per level. The bracket itself needs no memory beyond the numbers.

## Where it came from

Keeping a complete binary tree in a plain row, with the children of box k at 2k and 2k + 1, is how the heap behind heapsort is stored; J. W. J. Williams published heapsort with that layout in 1964 [label: documented] [src: Wikipedia, Heapsort].

Numbering a knockout bracket from the final down is a habit of programmers and puzzle setters, with no known first user [label: folklore].

## Unlocked

- LC 1104 Path In Zigzag Labelled Binary Tree · anchor

## The hook

The organiser has a second job: setting out the chairs for the prize-giving. Twelve winners from different rounds will each shake hands with every other winner exactly once on stage, and the photographer wants a picture of each handshake. How many pictures is that, and how do you make sure the list misses no pair and has none twice?
