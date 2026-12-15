---
stop: current-run
title: Current run
class: CurrentRun
builds_on: accumulator
ideas: I-W0015
borrows:
status: draft
date: 2026-12-15
---

## The scene

The till keeps a star rating for every customer, one digit from 1 to 5, in the order they paid. For the year that is a row of 20,000 digits, mostly fives, broken now and then by a week of fours. The treasurer wants the café's best streak: the longest run of fives in a row. After that come a few cousins of the same question, such as whether three odd numbers ever sit side by side, or how to write a long run of the same letter as the letter and a count.

## In hand

From The running total you know how to walk a row once and keep one number in your hand, changing it at every step. You also have `Accumulator.isEven`, which tells an even number from an odd one. Comparing an item with the one just before it is a single look back.

## First try

From every place in the row, count forward while the rating stays the same, and keep the longest count seen. For a row of eight ratings, 5 5 4 5 5 5 3 5, that takes 11 comparisons and finds the run of three fives. For the year's 20,000 ratings it took 515,067 comparisons.

## The wall

The count from place 2 repeats most of the count from place 1, and the count from place 3 repeats it again. A run of length r is walked over about r times r over 2 times. In a perfect year of 20,000 fives the first try makes 199,990,000 comparisons to report a run of 20,000, which one look at the row could have told you.

## The turn

Carry one number from one customer to the next: the length of the run that ends right here. If this rating equals the one before it, the run ending here is one longer than the run ending just before. If it differs, a new run starts, of length 1. Keep the best value it ever reaches. That is one comparison per step, 19,999 for the year, whether the year is perfect or broken.

The same counter answers the cousins once you change what "same as before" means. Count only odd numbers and reset to 0 on an even one, and three odds in a row is the moment the counter reaches 3. Ask whether each number is one more than the last, and you get the rising runs, or the ranges like 0->2 in a sorted list. Write out each run when it ends, its length and its digit, and you have the count-and-say sequence or a compressed string. And since a run of length r ending here closes exactly r stretches that end here, adding the counter at every step counts all the stretches made only of zeros, or of days that fall by one.

## The tool

```java
public class CurrentRun {
    public static long rounds;                           // comparisons made

    // The first try: from every place, count forward while the item stays the same, and keep the longest count.
    public static int longestRunByStartingEach(int[] row) {
        int best = 0;
        for (int i = 0; i < row.length; i++) {
            int length = 1;
            for (int j = i + 1; j < row.length; j++) {
                rounds++;
                if (row[j] != row[i]) break;
                length++;
            }
            best = Math.max(best, length);
        }
        return best;
    }

    // One walk: the run ending here is one more than the run ending just before if the item repeats, otherwise 1.
    public static int longestRun(int[] row) {
        if (row.length == 0) return 0;
        int run = 1, best = 1;
        for (int i = 1; i < row.length; i++) {
            rounds++;
            run = row[i] == row[i - 1] ? run + 1 : 1;
            best = Math.max(best, run);
        }
        return best;
    }

    // The longest run of one chosen value: the run drops to 0 on any other value.
    public static int longestRunOf(int[] row, int value) {
        int run = 0, best = 0;
        for (int x : row) {
            run = x == value ? run + 1 : 0;
            best = Math.max(best, run);
        }
        return best;
    }

    // Three odd numbers in a row somewhere? The run of odds is counted with the parity test from The running total.
    public static boolean threeOddsInARow(int[] nums) {
        int run = 0;
        for (int x : nums) {
            run = Accumulator.isEven(x) ? 0 : run + 1;
            if (run == 3) return true;
        }
        return false;
    }

    // Read a string of digits aloud, run by run: "1211" is one 1, one 2, two 1s, so it becomes "111221".
    public static String sayIt(String s) {
        StringBuilder out = new StringBuilder();
        int run = 1;
        for (int i = 1; i <= s.length(); i++) {
            if (i < s.length() && s.charAt(i) == s.charAt(i - 1)) run++;
            else { out.append(run).append(s.charAt(i - 1)); run = 1; }
        }
        return out.toString();
    }

    public static String countAndSay(int n) {
        String s = "1";
        for (int i = 1; i < n; i++) s = sayIt(s);
        return s;
    }

    // Runs of numbers that go up by exactly one, written as ranges "a->b" or a single "a".
    public static String[] ranges(int[] sorted) {
        String[] found = new String[sorted.length];
        int count = 0, start = 0;
        for (int i = 1; i <= sorted.length; i++) {
            if (i < sorted.length && (long) sorted[i] == (long) sorted[i - 1] + 1) continue;   // the run goes on
            found[count++] = start == i - 1 ? "" + sorted[start] : sorted[start] + "->" + sorted[i - 1];
            start = i;
        }
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = found[i];
        return out;
    }

    // The longest run that keeps rising, and the biggest total of a rising run.
    public static int longestRising(int[] nums) {
        int run = 1, best = 1;
        for (int i = 1; i < nums.length; i++) {
            run = nums[i] > nums[i - 1] ? run + 1 : 1;
            best = Math.max(best, run);
        }
        return best;
    }

    public static int biggestRisingSum(int[] nums) {
        int sum = nums[0], best = nums[0];
        for (int i = 1; i < nums.length; i++) {
            sum = nums[i] > nums[i - 1] ? sum + nums[i] : nums[i];
            best = Math.max(best, sum);
        }
        return best;
    }

    // Where runs of three or more of one letter start and end.
    public static int[][] bigGroups(String s) {
        int[][] found = new int[s.length() / 3 + 1][];
        int count = 0, start = 0;
        for (int i = 1; i <= s.length(); i++) {
            if (i < s.length() && s.charAt(i) == s.charAt(start)) continue;
            if (i - start >= 3) found[count++] = new int[]{start, i - 1};
            start = i;
        }
        int[][] out = new int[count][];
        for (int i = 0; i < count; i++) out[i] = found[i];
        return out;
    }

    // Keep a letter only while its run is at most two long.
    public static String noThreeInARow(String s) {
        StringBuilder out = new StringBuilder();
        int run = 0;
        for (int i = 0; i < s.length(); i++) {
            run = i > 0 && s.charAt(i) == s.charAt(i - 1) ? run + 1 : 1;
            if (run <= 2) out.append(s.charAt(i));
        }
        return out.toString();
    }

    // Write each run as its letter followed by its length (the length left out when it is 1).
    public static String compressed(String s) {
        StringBuilder out = new StringBuilder();
        int run = 1;
        for (int i = 1; i <= s.length(); i++) {
            if (i < s.length() && s.charAt(i) == s.charAt(i - 1)) { run++; continue; }
            out.append(s.charAt(i - 1));
            if (run > 1) out.append(run);
            run = 1;
        }
        return out.toString();
    }

    // Count every stretch made only of the run: a run of length r ending here adds r stretches ending here.
    public static long zeroStretches(int[] nums) {
        long total = 0;
        int run = 0;
        for (int x : nums) {
            run = x == 0 ? run + 1 : 0;
            total += run;
        }
        return total;
    }

    // Stretches that fall by exactly one each day: the same counting with a different test.
    public static long smoothFalls(int[] prices) {
        long total = 0;
        int run = 0;
        for (int i = 0; i < prices.length; i++) {
            run = i > 0 && prices[i] == prices[i - 1] - 1 ? run + 1 : 1;
            total += run;
        }
        return total;
    }

    // Stretches of three or more with one fixed step: a run of equal steps of length r adds r - 1 new ones.
    public static long evenlySpacedStretches(int[] nums) {
        long total = 0;
        int run = 0;
        for (int i = 2; i < nums.length; i++) {
            run = nums[i] - nums[i - 1] == nums[i - 1] - nums[i - 2] ? run + 1 : 0;
            total += run;
        }
        return total;
    }

    // In a row of seats, sit as far as possible from the nearest person: an inside run of r empty seats gives
    // (r + 1) / 2; a run at either end gives all of r.
    public static int bestSeatDistance(int[] seats) {
        int n = seats.length, best = 0, run = 0, first = -1;
        for (int i = 0; i < n; i++) {
            if (seats[i] == 1) {
                if (first < 0) best = i;                   // the empty run at the left end
                else best = Math.max(best, (run + 1) / 2);
                first = i;
                run = 0;
            } else run++;
        }
        return Math.max(best, run);                        // the empty run at the right end
    }

    // A value filling more than a quarter of a sorted row: its run is longer than n / 4.
    public static int overAQuarter(int[] sorted) {
        int run = 1;
        for (int i = 1; i < sorted.length; i++) {
            run = sorted[i] == sorted[i - 1] ? run + 1 : 1;
            if (run * 4 > sorted.length) return sorted[i];
        }
        return sorted[0];
    }

    // Letters one after another in the alphabet: the run grows when each letter is the next one.
    public static int longestAlphabeticalRun(String s) {
        int run = 1, best = 1;
        for (int i = 1; i < s.length(); i++) {
            run = s.charAt(i) == s.charAt(i - 1) + 1 ? run + 1 : 1;
            best = Math.max(best, run);
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] stars = {5, 5, 4, 5, 5, 5, 3, 5};
        rounds = 0;
        assert longestRunByStartingEach(stars) == 3 && rounds == 11;
        rounds = 0;
        assert longestRun(stars) == 3 && rounds == 7 && longestRunOf(stars, 5) == 3 && longestRunOf(stars, 1) == 0;
        assert !threeOddsInARow(new int[]{2, 6, 4, 1}) && threeOddsInARow(new int[]{1, 2, 34, 3, 4, 5, 7, 23, 12});
        assert countAndSay(1).equals("1") && countAndSay(4).equals("1211") && countAndSay(5).equals("111221");
        String[] r = ranges(new int[]{0, 1, 2, 4, 5, 7});
        assert r.length == 3 && r[0].equals("0->2") && r[1].equals("4->5") && r[2].equals("7");
        assert longestRising(new int[]{1, 3, 5, 4, 7}) == 3 && biggestRisingSum(new int[]{10, 20, 30, 5, 10, 50}) == 65;
        int[][] g = bigGroups("abcdddeeeeaabbbcd");
        assert g.length == 3 && g[0][0] == 3 && g[0][1] == 5 && g[1][1] == 9 && g[2][0] == 12;
        assert noThreeInARow("leeetcode").equals("leetcode") && noThreeInARow("aaabaaaa").equals("aabaa");
        assert compressed("aabbccc").equals("a2b2c3") && compressed("abbbbbbbbbbbb").equals("ab12");
        assert zeroStretches(new int[]{1, 3, 0, 0, 2, 0, 0, 4}) == 6 && smoothFalls(new int[]{3, 2, 1, 4}) == 7;
        assert evenlySpacedStretches(new int[]{1, 2, 3, 4}) == 3 && evenlySpacedStretches(new int[]{1}) == 0;
        assert bestSeatDistance(new int[]{1, 0, 0, 0, 1, 0, 1}) == 2 && bestSeatDistance(new int[]{1, 0, 0, 0}) == 3 && bestSeatDistance(new int[]{0, 1}) == 1;
        assert overAQuarter(new int[]{1, 2, 2, 6, 6, 6, 6, 7, 10}) == 6;
        assert longestAlphabeticalRun("abacaba") == 2 && longestAlphabeticalRun("abcde") == 5;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = new int[20_000];
        for (int i = 0; i < year.length; i++) year[i] = (i / 7) % 9 == 0 ? 4 : 5;   // fives, broken by a week of fours now and then
        rounds = 0;
        int slow = longestRunByStartingEach(year);
        long tries = rounds;
        rounds = 0;
        int fast = longestRunOf(year, 5);
        longestRun(year);
        System.out.println("20,000 ratings: longest run of fives " + fast + "; starting at each place took " + tries + " comparisons, one walk " + rounds);
        int[] perfect = new int[20_000];
        for (int i = 0; i < perfect.length; i++) perfect[i] = 5;
        rounds = 0;
        longestRunByStartingEach(perfect);
        System.out.println("a perfect year of 20,000 fives: " + rounds + " comparisons starting at each place; longest run " + longestRun(perfect));
        System.out.println("count and say, line 8: " + countAndSay(8));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: count forward from every place | new | `CurrentRun.longestRunByStartingEach` |
| The run ending here, one look back | new | `CurrentRun.longestRun` |
| The longest run of one chosen value | new | `CurrentRun.longestRunOf` |
| Tell odd from even | accumulator | `Accumulator.isEven` |
| Three odd numbers side by side | new | `CurrentRun.threeOddsInARow` |
| Read a line aloud, run by run | new | `CurrentRun.sayIt` |
| The count-and-say sequence | new | `CurrentRun.countAndSay` |
| Runs that go up by one, as ranges | new | `CurrentRun.ranges` |
| The longest rising run | new | `CurrentRun.longestRising` |
| The biggest total of a rising run | new | `CurrentRun.biggestRisingSum` |
| Where the long runs start and end | new | `CurrentRun.bigGroups` |
| No letter three times in a row | new | `CurrentRun.noThreeInARow` |
| Each run as letter and count | new | `CurrentRun.compressed` |
| Every stretch of zeros, counted by run length | new | `CurrentRun.zeroStretches` |
| Every stretch falling by one a day | new | `CurrentRun.smoothFalls` |
| Stretches with one fixed step | new | `CurrentRun.evenlySpacedStretches` |
| The seat furthest from anyone | new | `CurrentRun.bestSeatDistance` |
| A value filling over a quarter of a sorted row | new | `CurrentRun.overAQuarter` |
| Letters that follow the alphabet | new | `CurrentRun.longestAlphabeticalRun` |

## What it costs

One look at each item after the first and one number carried: n minus 1 comparisons, 19,999 for the year's ratings against 515,067 for the first try and 199,990,000 for a perfect year. Writing runs out, as in count-and-say or compression, also costs the length of what is written.

## Where it came from

Writing a run of repeated symbols as the symbol and its length is run-length encoding, used for fax pages and simple picture formats from the 1960s on [label: documented] [src: Wikipedia, Run-length encoding]. The count-and-say sequence, where each line reads the line before it aloud, is the look-and-say sequence that John Conway studied in the 1980s [label: documented] [src: Wikipedia, Look-and-say sequence]. Keeping the length of the run that ends here is a habit of programmers that nobody seems to have named or claimed [label: folklore].

## Unlocked

- LC 38 Count and Say · anchor
- LC 228 Summary Ranges · anchor
- LC 674 Longest Continuous Increasing Subsequence · anchor
- LC 830 Positions of Large Groups · anchor
- LC 1180 Count Substrings with Only One Distinct Letter · anchor
- LC 1446 Consecutive Characters · anchor
- LC 1529 Bulb Switcher IV · anchor
- LC 1550 Three Consecutive Odds · anchor
- LC 1800 Maximum Ascending Subarray Sum · anchor
- LC 1869 Longer Contiguous Segments of Ones than Zeros · anchor
- LC 1933 Check if String Is Decomposable Into Value-Equal Substrings · anchor
- LC 1957 Delete Characters to Make Fancy String · anchor
- LC 2038 Remove Colored Pieces if Both Neighbors are the Same Color · anchor
- LC 2110 Number of Smooth Descent Periods of a Stock · structure
- LC 2348 Number of Zero-Filled Subarrays · structure
- LC 3208 Alternating Groups II · structure
- LC 3499 Maximize Active Section with Trade I · structure
- LC 413 Arithmetic Slices · constraint
- LC 443 String Compression · constraint
- LC 849 Maximize Distance to Closest Person · constraint
- LC 978 Longest Turbulent Subarray · constraint
- LC 1287 Element Appearing More Than 25% In Sorted Array · constraint
- LC 1566 Detect Pattern of Length M Repeated K or More Times · constraint
- LC 1839 Longest Substring Of All Vowels in Order · constraint
- LC 2414 Length of the Longest Alphabetical Continuous Substring · constraint

## The hook

The club hires out the café's back room, and each booking is a stretch of time, such as 2 to 5 or 4 to 7. The booking sheet already has a few hundred of them, and the manager wants to know which pairs of bookings clash. Drawing two stretches on a line, they clearly clash when they share a moment. But what is the one short test on their start and end times that says so, without drawing anything?
