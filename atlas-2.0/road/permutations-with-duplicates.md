---
stop: permutations-with-duplicates
title: Permutations with duplicates
class: PermutationsWithDuplicates
builds_on: permutations sort-the-row
ideas: I-A0564 I-A0575
borrows: ArrayList HashSet List Set
status: draft
date: 2026-12-16
---

## The scene

The florist is putting up a new shop sign and has the eight letter tiles of BALLOONS laid out on the counter, with two Ls and two Os among them. The owner wants to see every different order of the tiles, printed on cards, to pick the arrangement that looks best in the window, however silly most of them are. A word that appears twice wastes a card and the owner's time. The sign painter comes on Thursday, and the cards must be ready before then.


## In hand

From stop 79 (permutations) the backtracking that fills each place with every tile not used yet, marking it, filling the next place, then clearing the mark. From stop 38 (sort the row) a sorted copy of a row, so equal values sit side by side.


## First try

List every order of the eight tiles as if all of them were different, as the permutations stop does, and keep a set of the words already printed so each repeat is thrown away.


## The wall

BALLOONS has 40,320 orders of its tiles but only 10,080 different words, so three cards in four are thrown away after being built: 554,248 tiles tried. A sign like AAAAAABB tries just as many tiles to keep only 28 words.


## The turn

Equal tiles are interchangeable, so fix the order in which they go down. Sort the tiles so equal letters sit side by side. In any one place, try a letter equal to the tile just before it only when that earlier tile is already used. Then the first L always goes down before the second, each different word is built exactly once, and nothing is thrown away. BALLOONS takes 146,520 tiles tried; AAAAAABB takes 728.


## The tool

```java
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PermutationsWithDuplicates {
    public static long tried;                            // letters tried in a place

    // The first try: every order of the tiles, as if all were different, then throw away the repeats.
    public static List<String> ordersByDropping(String tiles) {
        long before = Permutations.tried;
        Set<String> seen = new HashSet<>();
        List<String> out = new ArrayList<>();
        for (String s : Permutations.orders(tiles)) if (seen.add(s)) out.add(s);
        tried += Permutations.tried - before;
        return out;
    }

    // Sort the tiles so equal letters sit side by side.
    public static char[] sortedTiles(String tiles) {
        int[] codes = new int[tiles.length()];
        for (int i = 0; i < codes.length; i++) codes[i] = tiles.charAt(i);
        int[] s = SortTheRow.sorted(codes);
        char[] out = new char[s.length];
        for (int i = 0; i < s.length; i++) out[i] = (char) s[i];
        return out;
    }

    // The turn: backtracking over the sorted tiles. In any one place, a letter equal to the tile just before it
    // is tried only when that earlier tile is already used, so equal tiles always go down in the same order and
    // each different word is built once.
    public static List<String> orders(String tiles) {
        List<String> out = new ArrayList<>();
        char[] t = sortedTiles(tiles);
        fill(t, new char[t.length], 0, new boolean[t.length], out);
        return out;
    }

    private static void fill(char[] t, char[] word, int place, boolean[] used, List<String> out) {
        if (place == t.length) { out.add(new String(word)); return; }
        for (int i = 0; i < t.length; i++) {
            tried++;
            if (used[i] || (i > 0 && t[i] == t[i - 1] && !used[i - 1])) continue;
            used[i] = true;
            word[place] = t[i];
            fill(t, word, place + 1, used, out);
            used[i] = false;
        }
    }

    // The k-th order of 1 to n, counting from 1, without listing the ones before it: each place holds blocks of
    // (places left)! orders, so k says which unused number leads.
    public static String kthOrder(int n, int k) {
        List<Integer> left = new ArrayList<>();
        long block = 1;
        for (int i = 1; i <= n; i++) { left.add(i); block *= i; }
        StringBuilder b = new StringBuilder();
        k--;
        for (int places = n; places >= 1; places--) {
            block /= places;
            int lead = (int) (k / block);
            b.append(left.remove(lead));
            k -= lead * block;
        }
        return b.toString();
    }

    // How many different orders of the numbers have every two neighbours adding to a square: the same skip of
    // equal values, and a branch is cut as soon as a pair fails.
    public static int squarefulOrders(int[] nums) {
        int[] s = SortTheRow.sorted(nums);
        return squareful(s, new boolean[s.length], -1, 0);
    }

    private static boolean square(int v) { int r = (int) Math.round(Math.sqrt(v)); return r * r == v; }

    private static int squareful(int[] s, boolean[] used, int last, int placed) {
        if (placed == s.length) return 1;
        int count = 0;
        for (int i = 0; i < s.length; i++) {
            if (used[i] || (i > 0 && s[i] == s[i - 1] && !used[i - 1])) continue;
            if (last >= 0 && !square(last + s[i])) continue;
            used[i] = true;
            count += squareful(s, used, s[i], placed + 1);
            used[i] = false;
        }
        return count;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 47, LC 60 and LC 996.
        assert orders("112").size() == 3 && orders("123").size() == 6;
        assert orders("112").toString().equals("[112, 121, 211]");
        assert kthOrder(3, 3).equals("213") && kthOrder(4, 9).equals("2314") && kthOrder(3, 1).equals("123");
        assert squarefulOrders(new int[] {1, 17, 8}) == 2 && squarefulOrders(new int[] {2, 2, 2}) == 1;
        for (String s : new String[] {"AAB", "ABAB", "SEES", "BANANA"})
            assert orders(s).size() == ordersByDropping(s).size() && new HashSet<>(orders(s)).equals(new HashSet<>(ordersByDropping(s)));
        tried = 0; List<String> slow = ordersByDropping("BALLOONS"); long st = tried;
        tried = 0; List<String> fast = orders("BALLOONS"); long ft = tried;
        assert slow.size() == fast.size() && new HashSet<>(slow).equals(new HashSet<>(fast));
        tried = 0; int few = ordersByDropping("AAAAAABB").size(); long fewSlow = tried;
        tried = 0; int few2 = orders("AAAAAABB").size(); long fewFast = tried;
        assert fast.size() == 10_080 && st == 554_248 && ft == 146_520;
        assert few == 28 && few2 == 28 && fewSlow == 554_248 && fewFast == 728;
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
| Every order of the tiles | permutations | `Permutations.orders` |
| A sorted copy | sort-the-row | `SortTheRow.sorted` |
| First try: drop the repeats | new | `PermutationsWithDuplicates.ordersByDropping` |
| Equal letters side by side | new | `PermutationsWithDuplicates.sortedTiles` |
| Skip an equal letter in the same place | new | `PermutationsWithDuplicates.orders` |
| The k-th order without the others | new | `PermutationsWithDuplicates.kthOrder` |
| Orders whose neighbours add to squares | new | `PermutationsWithDuplicates.squarefulOrders` |


## What it costs

Work in step with the number of different words times the length of the sign, since each word is built once, plus one sort, and a row of marks as long as the sign.


## Where it came from

Skipping an equal value in the same position after sorting is the standard way to list multiset permutations by backtracking, described among others by Knuth [label: documented] [src: Knuth, The Art of Computer Programming, Volume 4A, section 7.2.1.2].


## Unlocked

- LC 47 Permutations II · anchor
- LC 60 Permutation Sequence · anchor
- LC 996 Number of Squareful Arrays · constraint
- LC 267 Palindrome Permutation II · constraint


## The hook

The forklift drives from the north-west corner of the warehouse floor to the south-east corner, always moving east or south along the aisles. Pallets now block 105 of the 900 crossings. The planner wants the number of routes that avoid every pallet. Counting all the routes and taking away those through each pallet sounds right. Is it?
