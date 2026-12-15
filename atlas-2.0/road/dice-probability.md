---
stop: dice-probability
title: Dice probability
class: DiceProbability
builds_on: fibonacci-with-memo
ideas: I-A0532 I-A0533
borrows:
status: draft
date: 2026-12-15
---

## The scene

Next year's show will have a game. A caller rolls ten dice on air, the presenter calls a number before the roll, and if the ten dice add up to exactly that number, the sponsor doubles the caller's pledge. The sponsor's insurer wants the chance of every total from 10 to 60 before agreeing to cover it, because a presenter who called 35 every time would cost far more than one who called 10. Meanwhile the canteen has a question of its own about chance: two urns of soup, tomato and leek, served in four random mixes, and the cook would like to know how likely it is that the tomato runs out first.


## In hand

Fibonacci with memo taught you to write each answer in a box the first time it is found, and showed the stairs climbed one or two steps at a time. Tabulation filled such boxes in order with no recursion, and Word break filled one box per prefix by trying every last piece. This chapter fills a box per total by trying every last face, and keeps a memo box for the soup.


## First try

List the falls. Roll the first die six ways; for each, roll the second six ways; and so on down to the tenth, adding up the faces and counting the falls that hit the called number. Every fall is equally likely, so the chance is the count divided by the number of falls. For two dice that is 36 falls, and 6 of them make 7, a chance of one in six.


## The wall

Ten dice fall 6 to the power 10 ways, 60,466,176 of them, and the listing visits every one for every number the presenter might call. It does find that 4,395,456 of them make 35, the likeliest total, a chance of 7.27 per cent. But the insurer wants all 51 totals, and next year's producer is already talking about twenty dice, 3,656,158,440,062,976 falls. The listing keeps doing the same sums: the first nine dice add to 29 in the same number of ways whether the tenth shows a 6 or anything else.


## The turn

Count the totals, not the falls. After one die, each total from 1 to 6 can be made one way. To know how many ways ten dice make 35, you only need how many ways nine dice make 34, 33, 32, 31, 30 and 29: the tenth die adds its face to one of those, and each face is one of the six. So keep a row of counts per die, one box per total, and build each row from the row before, each box adding up the six boxes one roll back. It is the stair rule again with six steps instead of two, and the boxes are filled in order as Tabulation did. Ten dice take 1,525 additions instead of 60,466,176 falls, and give every total at once: 35 comes up 7.27 per cent of the time, 50 only 0.14 per cent, and 10, all ones, once in 60,466,176. Divide each count by the falls and you have the chance. In fact the stairs were a dice question all along: a coin marked 1 and 2, tossed until its total lands exactly on 40, can land there in 165,580,141 ways, the stairs count from Fibonacci with memo.

The soup needs the other habit, the memo. Each serving takes one of four equally likely mixes from the two urns, so the question at any moment depends only on the pair of amounts left, and the same pairs come up again and again: write each pair's chance in a box. With 50 ml in each urn the tomato runs out first five times in eight; with 4,800 ml it is within 0.00001 of certain, after 7,696 boxes. Tomato goes faster on average, so for bigger urns there is nothing left to compute: the answer is 1.


## The tool

```java
public class DiceProbability {
    public static long steps;                            // outcomes listed, or table additions made

    // The first try: list every way the dice can fall, one die at a time, and count those that hit the total.
    public static long countByListing(int dice, int total) {
        if (dice == 0) { steps++; return total == 0 ? 1 : 0; }
        long n = 0;
        for (int face = 1; face <= 6; face++) n += countByListing(dice - 1, total - face);
        return n;
    }

    // The turn: a table, one row per die. ways[t] is how many of the 6^d falls of d dice total t. Each total
    // of one more die adds up the totals one roll before it, one for each face the new die can show.
    public static long[] waysAfter(int dice) {
        long[] ways = {1};                               // no dice: one way, total 0
        for (int d = 1; d <= dice; d++) {
            long[] next = new long[6 * d + 1];
            for (int t = d; t <= 6 * d; t++)
                for (int face = 1; face <= 6 && face <= t; face++)
                    if (t - face < ways.length) { steps++; next[t] += ways[t - face]; }
            ways = next;
        }
        return ways;
    }

    // The chance of each total: the count over all 6^d falls.
    public static double chance(int dice, int total) {
        long[] ways = waysAfter(dice);
        if (total < 0 || total >= ways.length) return 0;
        long all = 1;
        for (int d = 0; d < dice; d++) all *= 6;
        return (double) ways[total] / all;
    }

    // Rolls of any count that land exactly on n, with a die whose faces are given: the same table with one
    // row for every total instead of one per die.
    public static long waysToLand(int[] faces, int n) {
        long[] ways = new long[n + 1];
        ways[0] = 1;
        for (int t = 1; t <= n; t++)
            for (int f : faces)
                if (f <= t) { steps++; ways[t] += ways[t - f]; }
        return ways[n];
    }

    // A coin marked 1 and 2 is the staircase climbed one or two steps at a time.
    public static long stairs(int n) {
        return FibonacciWithMemo.ways(n);
    }

    // The canteen's two soup urns, in units of 25 ml. Each serving is one of four equally likely pairs taken
    // from (tomato, leek): (4, 0), (3, 1), (2, 2), (1, 3). The chance that tomato runs out first, plus half the
    // chance that both run out on the same serving, remembered in a box for each pair of amounts left.
    public static double tomatoFirst(int a, int b, double[][] box) {
        if (a <= 0 && b <= 0) return 0.5;
        if (a <= 0) return 1;
        if (b <= 0) return 0;
        if (box[a][b] >= 0) return box[a][b];
        steps++;
        double p = 0.25 * (tomatoFirst(a - 4, b, box) + tomatoFirst(a - 3, b - 1, box)
                         + tomatoFirst(a - 2, b - 2, box) + tomatoFirst(a - 1, b - 3, box));
        box[a][b] = p;
        return p;
    }

    // Soup Servings: both urns start with n ml. Tomato goes faster on average (2.5 units a serving against 1.5),
    // so the chance climbs toward 1 as the urns grow; past 4,800 ml it is within 0.00001 of 1, so stop early.
    public static double soupServings(int n) {
        if (n > 4_800) return 1;
        int u = (n + 24) / 25;
        double[][] box = new double[u + 1][u + 1];
        for (double[] row : box) for (int j = 0; j < row.length; j++) row[j] = -1;
        return tomatoFirst(u, u, box);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        steps = 0;
        assert countByListing(10, 35) == 4_395_456 && steps == 60_466_176;
        steps = 0;
        long[] w = waysAfter(10);
        assert w[35] == 4_395_456 && steps == TABLE_STEPS;
        long sum = 0;
        for (long x : w) sum += x;
        assert sum == 60_466_176;
        assert waysAfter(2)[7] == 6 && Math.abs(chance(2, 7) - 1.0 / 6) < 1e-12;
        assert waysToLand(new int[]{1, 2}, 40) == stairs(40);
        assert Math.abs(soupServings(50) - 0.625) < 1e-12 && Math.abs(soupServings(100) - 0.71875) < 1e-12;
        steps = 0;
        double big = soupServings(4_800);
        assert big > 0.99999 && big < 1 && steps == 7_696 && soupServings(1_000_000_000) == 1;
    }
    static final long TABLE_STEPS = 1_525;

    public static void main(String[] args) {
        steps = 0; long a = countByListing(10, 35); System.out.println("listing: " + a + " of " + steps);
        steps = 0; long[] w = waysAfter(10); System.out.println("table: " + w[35] + " after " + steps + " additions");
        System.out.println("chance of 35 with 10 dice: " + chance(10, 35) + "; of 10: " + chance(10, 10) + "; of 50: " + chance(10, 50));
        System.out.println("stairs 40: " + stairs(40) + " coin " + waysToLand(new int[]{1, 2}, 40));
        for (int n : new int[]{50, 100, 1_000, 4_800}) { steps = 0; double p = soupServings(n); System.out.println("soup, " + n + " ml each: " + p + " after " + steps + " boxes"); }
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: list every fall | new | `DiceProbability.countByListing` |
| One row of counts per die, each box from six boxes back | new | `DiceProbability.waysAfter` |
| The chance: count over all falls | new | `DiceProbability.chance` |
| Rolls of any count landing exactly on n | new | `DiceProbability.waysToLand` |
| The stairs, as a coin marked 1 and 2 | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| The stairs count, for the check | new | `DiceProbability.stairs` |
| The soup chance, one memo box per pair of amounts | new | `DiceProbability.tomatoFirst` |
| Both urns of n ml, stopping early when the answer is 1 | new | `DiceProbability.soupServings` |


## What it costs

Listing costs 6 to the power d falls for d dice: 60,466,176 for ten. The table costs at most six additions per box, about 6 times 5d boxes per row added up over the rows, 1,525 additions for ten dice, and two rows of at most 6d + 1 boxes of memory. The soup memo costs one box per pair of amounts, at most u squared for urns of u units: 7,696 boxes at 4,800 ml, and nothing at all above that.


## Where it came from

Counting the ways dice make a total was studied by Cardano in the sixteenth century and by Pascal and Fermat in their letters of 1654, which are usually taken as the start of probability theory. [label: documented] [src: A. Hald, A History of Probability and Statistics and Their Applications before 1750, Wiley, 1990]

Building the counts a die at a time in a table is the dynamic-programming form of the same idea; I do not know who first wrote it so. [label: unknown]


## Unlocked

- LC 808 Soup Servings · anchor
- LC 837 New 21 Game · structure
- LC 1230 Toss Strange Coins · constraint


## The hook

The thank-you letters are ready to go out. The donors' names sit in a chain, each name pointing to the next, and the franking machine stamps envelopes in bundles of five but always stamps a bundle from its last envelope to its first. So within every bundle of five the chain must be turned round, while the bundles themselves keep their order. Turning a whole chain round is something you know how to do. Can it be done five links at a time without ever losing the rest of the chain?
