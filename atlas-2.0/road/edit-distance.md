---
stop: edit-distance
title: Edit distance
class: EditDistance
builds_on: longest-common-subsequence
ideas: I-A0443 I-A0451
borrows:
status: draft
date: 2026-12-16
---

## The scene

The new bay plan needs signs, and the colour names reach the sign shop as the clerks typed them from customers' notes: gray for grey, ivroy for ivory, charcol for charcoal. The shop's program should read each typed name, count how many single-letter fixes it is from each of the sixteen catalogue names, and print the sign for the nearest one. A fix is one of three things: insert a letter, delete a letter, or replace one letter with another. The program needs the count to be right, because a count that is too high for the right name makes a wrong name look nearer.


## In hand

From stop 231 (longest common subsequence) the table over two words, one box for each pair of starting places, each box built from its neighbours, and the length of the longest run of letters the two words share in order.


## First try

Use the shared part. Letters of the typed name outside the longest common subsequence must be deleted, and letters of the catalogue name outside it must be inserted. So the fixes are the two lengths added, minus twice the shared length.


## The wall

That count knows inserts and deletes but not replacements. Gray and grey share g, r and y, so it says two fixes, delete a and insert e, where one replacement does it. Over 10,000 typed names it overstates the fixes for 4,312. Trying every fix at the first difference, by recursion, gets the count right, but the calls grow wildly: charcoal to graphite takes 165,804 calls, and charcoalslate to graphitestone 386,192,230.


## The turn

Make the boxes count fixes instead of shared letters. Box i, j holds the fewest fixes that turn the first i letters of the typed name into the first j letters of the catalogue name. A row and a column of edges are free to fill: turning i letters into nothing takes i deletes. For any other box, look at the last letters. If they agree, the box copies the diagonal box, since nothing needs fixing. If not, one fix comes last: a replacement, which leaves the diagonal box; a delete, which leaves the box above; or an insert, which leaves the box to the left. Take the cheapest and add one. Charcoalslate to graphitestone is now 169 boxes, and gray to grey is 1. The old table still has a use. To print one sign that both clerks can read their word in, the shortest string that holds both names in order, write the shared letters once and every other letter from its own side, walking the common subsequence table from the start.


## The tool

```java
public class EditDistance {
    public static long work;                             // boxes filled
    static final String[] CATALOGUE = {"ash", "bone", "charcoal", "dove", "ivory", "slate", "sand", "pewter",
        "graphite", "linen", "mocha", "smoke", "grey", "stone", "cream", "taupe"};

    public static String[] catalogue() { return CATALOGUE.clone(); }

    // A clerk's typing: a catalogue name with one or two slips, each a letter inserted, deleted or replaced.
    public static String typed(String word, long seed) {
        StringBuilder sb = new StringBuilder(word);
        long x = seed;
        x = x * 6364136223846793005L + 1442695040888963407L;
        int slips = 1 + (int) ((x >>> 33) % 2);
        for (int s = 0; s < slips; s++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int kind = (int) ((x >>> 33) % 3);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int at = (int) ((x >>> 33) % (sb.length() + (kind == 0 ? 1 : 0)));
            x = x * 6364136223846793005L + 1442695040888963407L;
            char c = (char) ('a' + (x >>> 33) % 26);
            if (kind == 0) sb.insert(at, c);
            else if (kind == 1 && sb.length() > 1) sb.deleteCharAt(at);
            else sb.setCharAt(at, c);
        }
        return sb.toString();
    }

    // First try: the common subsequence of stop 231. What is not shared must be deleted from one word or
    // inserted from the other, so the fixes are both lengths minus twice the shared part.
    public static int byCommon(String a, String b) {
        return a.length() + b.length() - 2 * LongestCommonSubsequence.longestCommonSubsequence(a, b);
    }

    public static long calls;

    // Second try: ask the three fixes at every first difference and keep the cheapest, by recursion.
    public static int byTrying(String a, int i, String b, int j) {
        calls++;
        if (i == a.length()) return b.length() - j;
        if (j == b.length()) return a.length() - i;
        if (a.charAt(i) == b.charAt(j)) return byTrying(a, i + 1, b, j + 1);
        return 1 + Math.min(byTrying(a, i + 1, b, j + 1), Math.min(byTrying(a, i + 1, b, j), byTrying(a, i, b, j + 1)));
    }

    // The turn: box [i][j] is the fewest fixes that turn the first i letters of a into the first j of b. If the
    // last letters agree, the diagonal box costs nothing more; otherwise one fix: replace (diagonal), delete
    // from a (above) or insert into a (left), whichever box is cheapest.
    public static int minDistance(String a, String b) {
        int n = a.length(), m = b.length();
        int[] prev = new int[m + 1], cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            cur[0] = i;
            for (int j = 1; j <= m; j++) {
                work++;
                if (a.charAt(i - 1) == b.charAt(j - 1)) cur[j] = prev[j - 1];
                else cur[j] = 1 + Math.min(prev[j - 1], Math.min(prev[j], cur[j - 1]));
            }
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[m];
    }

    // The catalogue name nearest a typed one, the first in catalogue order among equals.
    public static String nearest(String typed, boolean byCommonOnly) {
        String best = null;
        int bestD = Integer.MAX_VALUE;
        for (String c : CATALOGUE) {
            int d = byCommonOnly ? byCommon(typed, c) : minDistance(typed, c);
            if (d < bestD) { bestD = d; best = c; }
        }
        return best;
    }

    // Shortest Common Supersequence: fill the common subsequence table over suffixes, then walk it from the
    // start, writing a shared letter once and every other letter from the side the table says to drop.
    public static String shortestCommonSupersequence(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] box = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int j = m - 1; j >= 0; j--)
                box[i][j] = a.charAt(i) == b.charAt(j) ? box[i + 1][j + 1] + 1 : Math.max(box[i + 1][j], box[i][j + 1]);
        StringBuilder sb = new StringBuilder();
        int i = 0, j = 0;
        while (i < n && j < m) {
            if (a.charAt(i) == b.charAt(j)) { sb.append(a.charAt(i)); i++; j++; }
            else if (box[i + 1][j] >= box[i][j + 1]) sb.append(a.charAt(i++));
            else sb.append(b.charAt(j++));
        }
        sb.append(a, i, n).append(b, j, m);
        return sb.toString();
    }

    // ---- the checks (not part of the tool)
    static boolean holds(String big, String small) {
        int k = 0;
        for (int i = 0; i < big.length() && k < small.length(); i++) if (big.charAt(i) == small.charAt(k)) k++;
        return k == small.length();
    }

    public static void selfCheck() {
        assert minDistance("horse", "ros") == 3;
        assert minDistance("intention", "execution") == 5;
        assert minDistance("gray", "grey") == 1 && byCommon("gray", "grey") == 2;
        String s = shortestCommonSupersequence("abac", "cab");
        assert s.length() == 5 && holds(s, "abac") && holds(s, "cab");
        assert shortestCommonSupersequence("aaaaaaaa", "aaaaaaaa").equals("aaaaaaaa");
        for (long seed = 1; seed <= 60; seed++) {
            String a = typed(CATALOGUE[(int) (seed % 16)], seed), b = CATALOGUE[(int) (seed * 5 % 16)];
            assert minDistance(a, b) == byTrying(a, 0, b, 0);
            assert minDistance(a, b) <= byCommon(a, b);
            String t = shortestCommonSupersequence(a, b);
            assert holds(t, a) && holds(t, b) && t.length() == a.length() + b.length() - LongestCommonSubsequence.longestCommonSubsequence(a, b);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 10_000, overstated = 0;
        for (int k = 0; k < n; k++) {
            String word = CATALOGUE[k % 16], t = typed(word, 264L * 100_000 + k);
            if (byCommon(t, word) > minDistance(t, word)) overstated++;
        }
        System.out.println(n + " typed names: the common count overstates the fixes for " + overstated);
        String[][] pairs = {{"charcoal", "graphite"}, {"charcoalash", "graphitegrey"}, {"charcoalslate", "graphitestone"}};
        for (String[] p : pairs) {
            calls = 0; work = 0;
            int a = byTrying(p[0], 0, p[1], 0), b = minDistance(p[0], p[1]);
            System.out.println(p[0] + " to " + p[1] + ": " + a + " fixes after " + calls + " calls, " + b + " after " + work + " boxes");
        }
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The sixteen catalogue names | new | `EditDistance.catalogue` |
| Seeded typing slips | new | `EditDistance.typed` |
| First try: fixes from the shared letters | longest-common-subsequence | `LongestCommonSubsequence.longestCommonSubsequence` |
| First try: lengths minus twice the shared part | new | `EditDistance.byCommon` |
| Second try: every fix by recursion | new | `EditDistance.byTrying` |
| The fewest fixes, row by row | new | `EditDistance.minDistance` |
| The nearest catalogue name | new | `EditDistance.nearest` |
| Shortest Common Supersequence | new | `EditDistance.shortestCommonSupersequence` |


## What it costs

One box for each pair of prefixes, the product of the two lengths, and only two rows are kept at a time, so the room is one more than the shorter length. The shortest common supersequence keeps the whole table, since its walk needs every box.


## Where it came from

The fewest inserts, deletes and replacements was defined by Levenshtein for correcting codes [label: documented] [src: V. I. Levenshtein, Binary codes capable of correcting deletions, insertions, and reversals, Soviet Physics Doklady 10, 1966]. The table over prefixes was published by Wagner and Fischer, and found independently by several others around the same time [label: documented] [src: R. A. Wagner and M. J. Fischer, The string-to-string correction problem, Journal of the ACM 21, 1974].


## Unlocked

- LC 72 Edit Distance · anchor
- LC 1092 Shortest Common Supersequence · anchor
- LC 161 One Edit Distance · constraint


## The hook

The signs are printed, and the yard's stock program needs a speed-up. It turns stock counts into truck loads through a chain of tables: bays to aisles, aisles to zones, zones to docks, docks to trucks, each step a multiplication by a grid of numbers. The answer is the same whichever pair of grids is multiplied first, yet one grouping of the chain can take a thousand times the work of another. A chain of 300 grids has more groupings than there are atoms in the universe. Which grouping is cheapest, and can a table over every stretch of the chain find it?
