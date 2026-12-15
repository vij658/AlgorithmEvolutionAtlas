---
stop: frequency-counting
title: Frequency counting
class: FrequencyCounting
builds_on: direct-address-table one-pass-over-the-row
ideas: I-A0643
borrows:
status: draft
date: 2026-12-15
---

## The scene

The secretary has the shoebox on her desk: 12,000 membership cards, each stamped with the year its member joined, somewhere from 1980 to 2026. That is 47 years, and her chart needs one bar for each, the number of cards carrying that year. When the chart is drawn she has more questions for it. Did the intake ever fall from one year to the next? Which year's cards are missing, if a box of them was lost in the move? Which years were stamped on twice as many cards as they should be? All of those are questions about how often each value turns up.

## In hand

Direct-address table gave you the key idea already: when every key is a small whole number, let the key be the box number, and a row of counters answers how often each key appeared. There you used it to find one winner, the code typed most. One pass over the row gave you `isMonotonic`, which says in one walk whether a row only rises or only falls.

## First try

Do what the chart asks, one bar at a time. For 1980, go through the whole box and count the cards stamped 1980. Then do it again for 1981, and so on to 2026. Each bar is right, and the chart is finished after 47 trips through the box.

## The wall

The 47 trips read 564,000 cards to look at 12,000 cards. Every trip throws away what it saw about the other 46 years. With letters instead of years it is 26 trips through a word; with the numbers 1 to 1,000,000 it is a million trips. The keypad in Direct-address table avoided this because its keys started at 0, but these keys start at 1980, and a row of 2,027 boxes where the first 1,980 stay empty is a waste that grows with the date.

## The turn

Go through the box once and let every card add one to its own bar. The trick from Direct-address table needs one change: subtract the smallest key, so 1980 lands in box 0 and 2026 in box 46. Letters work the same way, with the letter minus a going to box 0 to 25. One pass of 12,000 reads builds the whole chart, and the chart, a tally, is the thing to keep.

The tally is a summary of the row with the order thrown away, and many questions only need that summary. A box with count 0 is a missing value; a box with count 2 is a doubled one. Two words are near-anagrams when their tallies are close, box by box. You can write the row out again in any order you like straight from the tally: all the c's, then all the b's, or up the alphabet and back down. You can count triples of three different values without visiting a single triple, by multiplying how many came before a value, how many have it and how many come after. And whether the intake never fell is a question about the chart, so One pass over the row's `isMonotonic` answers it.

## The tool

```java
public class FrequencyCounting {
    public static long rounds;                           // cards or boxes read

    // The first try: for each year, go through the whole box of cards and count that year's stamps.
    public static int[] chartByPasses(int[] years, int first, int last) {
        int[] chart = new int[last - first + 1];
        for (int y = first; y <= last; y++)
            for (int stamp : years) {
                rounds++;
                if (stamp == y) chart[y - first]++;
            }
        return chart;
    }

    // One pass: the key minus the smallest key is a box number, and each card adds one to its box.
    public static int[] tally(int[] items, int smallest, int size) {
        int[] count = new int[size];
        for (int item : items) {
            rounds++;
            count[item - smallest]++;
        }
        return count;
    }

    public static int[] chart(int[] years, int first, int last) {
        return tally(years, first, last - first + 1);
    }

    // Did the yearly intake never fall? One pass over the chart, as in One pass over the row.
    public static boolean neverFell(int[] chart) {
        if (chart.length < 2) return true;
        return OnePassOverTheRow.isMonotonic(chart) && chart[0] <= chart[chart.length - 1];   // in one direction, and that one up
    }

    // Letters: the box number is the letter minus 'a'.
    public static int[] letterTally(String s) {
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) count[s.charAt(i) - 'a']++;
        return count;
    }

    // Two words are close when no letter's count differs by more than limit.
    public static boolean almostSame(String a, String b, int limit) {
        int[] ca = letterTally(a), cb = letterTally(b);
        for (int c = 0; c < 26; c++) if (Math.abs(ca[c] - cb[c]) > limit) return false;
        return true;
    }

    // A grid that should hold 1 to n * n once each: the box with count 2 is doubled, the box with 0 is missing.
    public static int[] doubledAndMissing(int[][] grid) {
        int n = grid.length;
        int[] count = new int[n * n + 1];
        for (int[] row : grid) for (int x : row) count[x]++;
        int doubled = 0, missing = 0;
        for (int v = 1; v <= n * n; v++) {
            if (count[v] == 2) doubled = v;
            if (count[v] == 0) missing = v;
        }
        return new int[]{doubled, missing};
    }

    // Numbers 0 to n - 1 where exactly two turn up twice: list them smallest first.
    public static int[] theTwoDoubles(int[] nums) {
        int[] count = tally(nums, 0, nums.length);
        int[] found = new int[2];
        int k = 0;
        for (int v = 0; v < count.length && k < 2; v++) if (count[v] == 2) found[k++] = v;
        return found;
    }

    // Triples of three different values: for each value, the ones before it times its count times the ones after it.
    public static long triplesAllDifferent(int[] nums) {
        int[] count = tally(nums, 0, 1_001);
        long before = 0, total = 0;
        for (int v = 0; v <= 1_000; v++) {
            if (count[v] == 0) continue;
            long after = nums.length - before - count[v];
            total += before * count[v] * after;
            before += count[v];
        }
        return total;
    }

    // A queue that only cares how many want each kind: serve from the pile until no one left wants the top one.
    public static int leftHungry(int[] wants, int[] pile) {
        int[] count = tally(wants, 0, 2);
        for (int i = 0; i < pile.length; i++) {
            if (count[pile[i]] == 0) return pile.length - i;
            count[pile[i]]--;
        }
        return 0;
    }

    // Lay the letters out in a given order: spend each letter's whole count, then the rest alphabetically.
    public static String inOrder(String order, String s) {
        int[] count = letterTally(s);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < order.length(); i++) {
            int c = order.charAt(i) - 'a';
            while (count[c]-- > 0) out.append((char) ('a' + c));
            count[c] = 0;
        }
        for (int c = 0; c < 26; c++) while (count[c]-- > 0) out.append((char) ('a' + c));
        return out.toString();
    }

    // Up the alphabet taking one of each letter left, then down it, until the tally is empty.
    public static String upAndDown(String s) {
        int[] count = letterTally(s);
        StringBuilder out = new StringBuilder();
        while (out.length() < s.length()) {
            for (int c = 0; c < 26; c++) if (count[c] > 0) { out.append((char) ('a' + c)); count[c]--; }
            for (int c = 25; c >= 0; c--) if (count[c] > 0) { out.append((char) ('a' + c)); count[c]--; }
        }
        return out.toString();
    }

    // Remove equal values two or three at a time: each count c needs c / 3 rounded up, and a lone 1 cannot go.
    public static int removalsToEmpty(int[] nums) {
        int[] count = tally(nums, 0, 1_000_001);
        int moves = 0;
        for (int c : count) {
            if (c == 1) return -1;
            moves += (c + 2) / 3;
        }
        return moves;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] box = new int[12_000];
        for (int i = 0; i < box.length; i++) box[i] = 1980 + (int) ((long) i * 7_919 % 47);
        rounds = 0;
        int[] slow = chartByPasses(box, 1980, 2026);
        assert rounds == 564_000;
        rounds = 0;
        int[] fast = chart(box, 1980, 2026);
        assert rounds == 12_000 && fast.length == 47 && fast[0] == slow[0] && fast[46] == slow[46];
        int sum = 0;
        for (int c : fast) sum += c;
        assert sum == 12_000;
        assert neverFell(new int[]{1, 1, 2, 3, 5, 8}) && !neverFell(new int[]{3, 5, 4}) && !neverFell(new int[]{8, 5, 3});
        assert !almostSame("aaaa", "bccb", 3) && almostSame("abcdeef", "abaaacc", 3);
        int[] dm = doubledAndMissing(new int[][]{{1, 3}, {2, 2}});
        assert dm[0] == 2 && dm[1] == 4;
        int[] two = theTwoDoubles(new int[]{0, 3, 2, 1, 3, 2});
        assert two[0] == 2 && two[1] == 3;
        assert triplesAllDifferent(new int[]{4, 4, 2, 4, 3}) == 3 && triplesAllDifferent(new int[]{1, 1, 1, 1, 1}) == 0;
        assert leftHungry(new int[]{1, 1, 0, 0}, new int[]{0, 1, 0, 1}) == 0;
        assert leftHungry(new int[]{1, 1, 1, 0, 0, 1}, new int[]{1, 0, 0, 0, 1, 1}) == 3;
        assert inOrder("cba", "abcd").equals("cbad");
        assert upAndDown("aaaabbbbcccc").equals("abccbaabccba");
        assert removalsToEmpty(new int[]{2, 3, 3, 2, 2, 4, 2, 3, 4}) == 4 && removalsToEmpty(new int[]{2, 1, 2, 2, 3, 3}) == -1;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] box = new int[12_000];
        for (int i = 0; i < box.length; i++) box[i] = 1980 + (int) ((long) i * 7_919 % 47);
        rounds = 0;
        chartByPasses(box, 1980, 2026);
        long slow = rounds;
        rounds = 0;
        int[] c = chart(box, 1980, 2026);
        System.out.println("12,000 cards, 47 years: " + slow + " reads by passes, " + rounds + " in one pass");
        System.out.println("cards stamped 1980: " + c[0] + "; stamped 2026: " + c[46]);
        System.out.println("up and down: " + upAndDown("aaaabbbbcccc") + "; triples all different: " + triplesAllDifferent(new int[]{4, 4, 2, 4, 3}));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: one trip through the box per year | new | `FrequencyCounting.chartByPasses` |
| One pass, key minus the smallest key as the box | new | `FrequencyCounting.tally` |
| The year chart from the tally | new | `FrequencyCounting.chart` |
| Did the chart only rise? One pass over it | one-pass-over-the-row | `OnePassOverTheRow.isMonotonic` |
| The intake never fell | new | `FrequencyCounting.neverFell` |
| Letters, keyed by the letter minus a | new | `FrequencyCounting.letterTally` |
| Two tallies close box by box | new | `FrequencyCounting.almostSame` |
| Count 2 is doubled, count 0 is missing | new | `FrequencyCounting.doubledAndMissing` |
| The two values that turn up twice | new | `FrequencyCounting.theTwoDoubles` |
| Triples of different values from before, here and after | new | `FrequencyCounting.triplesAllDifferent` |
| Serve while anyone still wants the top of the pile | new | `FrequencyCounting.leftHungry` |
| Write the letters out in a chosen order | new | `FrequencyCounting.inOrder` |
| Up the alphabet and back down | new | `FrequencyCounting.upAndDown` |
| Each count removed two or three at a time | new | `FrequencyCounting.removalsToEmpty` |

## What it costs

The tally costs one read per item plus one box per possible key: 12,000 reads and 47 boxes for the shoebox, against 564,000 reads by the first try. Anything asked of the tally afterwards costs one look per box, so 26 for letters and 47 for the years, however long the row was. The limit is the number of boxes. Keys from 0 to 1,000,000 need a million counters, and keys like member numbers up to a billion do not fit at all.

## Where it came from

Sorting by counting how many times each key occurs, then writing the keys out from the counts, is counting sort, which Harold H. Seward described in 1954 in a master's thesis at MIT [label: documented] [src: Wikipedia, Counting sort].

Using a tally of letters to test whether two words are anagrams is a well-worn programming exercise with no known first author [label: folklore].

## Unlocked

- LC 3289 The Two Sneaky Numbers of Digitville · anchor
- LC 2965 Find Missing and Repeated Values · anchor
- LC 2068 Check Whether Two Strings are Almost Equivalent · anchor
- LC 1700 Number of Students Unable to Eat Lunch · anchor
- LC 794 Valid Tic-Tac-Toe State · anchor
- LC 791 Custom Sort String · structure
- LC 1267 Count Servers that Communicate · structure
- LC 1370 Increasing Decreasing String · structure
- LC 2013 Detect Squares · structure
- LC 2182 Construct String With Repeat Limit · structure
- LC 2207 Maximize Number of Subsequences in a String · structure
- LC 2275 Largest Combination With Bitwise AND Greater Than Zero · structure
- LC 2364 Count Number of Bad Pairs · structure
- LC 2475 Number of Unequal Triplets in Array · structure
- LC 2610 Convert an Array Into a 2D Array With Conditions · structure
- LC 2670 Find the Distinct Difference Array · structure
- LC 2856 Minimum Array Length After Pair Removals · structure
- LC 2870 Minimum Number of Operations to Make Array Empty · structure
- LC 2910 Minimum Number of Groups to Create a Valid Assignment · structure
- LC 3012 Minimize Length of Array Using Operations · structure
- LC 3084 Count Substrings Starting and Ending with Given Character · structure
- LC 3128 Right Triangles · structure
- LC 3623 Count Number of Trapezoids I · structure
- LC 1198 Find Smallest Common Element in All Rows · structure
- LC 2083 Substrings That Begin and End With the Same Letter · structure

## The hook

The membership list itself is a row of 12,000 names in joining order, and the secretary has to keep it that way. A member who joined in 1995 but was left off by mistake has to go back into the middle, between two names from 1995. In a row of boxes that means moving every name after that point one box along, about 6,000 moves for one new name. Is there a way to keep a list in order where squeezing a name into the middle costs the same few steps wherever it goes?
