---
stop: interval-scheduling-sorted-by-end
title: Interval scheduling sorted by end
class: IntervalSchedulingSortedByEnd
builds_on: sort-the-row intervals-overlap one-pass-over-the-row
ideas: I-A0118
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The depot's one crane gets lifting requests for the coming week, each a job with a start and an end hour, and it can do only one job at a time. A job may start the hour another ends. The yard manager wants to accept as many jobs as possible and turn the rest away early, so their owners can find another crane. This week there are 20 requests, and in spring there will be hundreds. The manager's first instinct is to accept the short jobs, since they take the least of the crane's time.


## In hand

From stop 33 (intervals overlap) the test of whether two jobs clash. From stop 38 (sort the row) jobs put in order by any rule. From stop 10 (one pass over the row) a single walk carrying one number along. From stop 212 (subsets via bitmask) every set of items as a number.


## First try

Try every set of jobs. Write each set of the 20 as a 20 bit number, check every pair in it for a clash, and keep the largest set with no clash; or, quicker, take the shortest jobs first, each one that does not clash with those already taken.


## The wall

Every set takes 6,010,126 pair checks for 20 jobs to find 11, and doubles with every job. The short jobs rule is quick but wrong: with jobs from 0 to 10, 9 to 12 and 11 to 20, it takes the short middle job and blocks both others, 1 job where 2 fit. Taking the earliest start first fails too, on one long early job.


## The turn

Sort the jobs by their end and walk them once. Take a job if it starts at or after the end of the last job taken. The first job taken ends earliest of all, so any best plan can swap its first job for this one and lose nothing; after it, the same holds for the jobs that are left. One sort and 20 steps find 11 jobs. The same walk, with the right job list, chains pairs, picks stretches of a string that each hold all of their letters, and cuts out palindromes or matched-letter pieces earliest end first.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IntervalSchedulingSortedByEnd {
    static long steps;

    // First try: every set of jobs, keeping the biggest set with no two clashing.
    public static int mostBySubsets(int[][] jobs) {
        int n = jobs.length, best = 0;
        for (long set = 0; set < (1L << n); set++) {
            int count = Long.bitCount(set);
            if (count <= best) continue;
            boolean ok = true;
            for (int i = 0; i < n && ok; i++)
                for (int j = i + 1; j < n && ok; j++) {
                    steps++;
                    if ((set >> i & 1) == 1 && (set >> j & 1) == 1
                        && IntervalsOverlap.overlapStrict(jobs[i][0], jobs[i][1], jobs[j][0], jobs[j][1])) ok = false;
                }
            if (ok) best = count;
        }
        return best;
    }

    // A tempting rule that fails: the shortest jobs first.
    public static int mostByShortest(int[][] jobs) {
        int[][] s = jobs.clone();
        Arrays.sort(s, (a, b) -> Integer.compare(a[1] - a[0], b[1] - b[0]));
        List<int[]> taken = new ArrayList<>();
        for (int[] j : s) {
            boolean ok = true;
            for (int[] t : taken) if (IntervalsOverlap.overlapStrict(j[0], j[1], t[0], t[1])) ok = false;
            if (ok) taken.add(j);
        }
        return taken.size();
    }

    // The turn: sort by end and take each job that starts at or after the last end taken.
    public static int most(int[][] jobs) {
        int[][] s = jobs.clone();
        Arrays.sort(s, (a, b) -> Integer.compare(a[1], b[1]));
        int count = 0;
        long lastEnd = Long.MIN_VALUE;
        for (int[] j : s) {
            steps++;
            if (j[0] >= lastEnd) { count++; lastEnd = j[1]; }
        }
        return count;
    }

    // Maximum Length of Pair Chain: the same, with a strict step between pairs.
    public static int findLongestChain(int[][] pairs) {
        int[][] s = pairs.clone();
        Arrays.sort(s, (a, b) -> Integer.compare(a[1], b[1]));
        int count = 0;
        long lastEnd = Long.MIN_VALUE;
        for (int[] p : s) if (p[0] > lastEnd) { count++; lastEnd = p[1]; }
        return count;
    }

    // Set Intersection Size At Least Two: by end, ties by later start first; keep the two
    // largest numbers chosen and add the right end, or the two right ends, when short.
    public static int intersectionSizeTwo(int[][] intervals) {
        int[][] s = intervals.clone();
        Arrays.sort(s, (a, b) -> a[1] != b[1] ? Integer.compare(a[1], b[1]) : Integer.compare(b[0], a[0]));
        int size = 0;
        long a = Long.MIN_VALUE, b = Long.MIN_VALUE;
        for (int[] iv : s) {
            if (iv[0] > b) { size += 2; a = iv[1] - 1; b = iv[1]; }
            else if (iv[0] > a) { size += 1; a = b; b = iv[1]; }
        }
        return size;
    }

    // The stretch each letter forces: from its first to its last place, grown until it holds
    // every place of every letter inside it; -1 if it would have to reach back before its start.
    static int[] closure(String s, int[] first, int[] last, int start) {
        int end = last[s.charAt(start) - 'a'];
        for (int i = start; i <= end; i++) {
            int c = s.charAt(i) - 'a';
            if (first[c] < start) return null;
            end = Math.max(end, last[c]);
        }
        return new int[] {start, end};
    }

    static List<int[]> closures(String s) {
        int[] first = new int[26], last = new int[26];
        Arrays.fill(first, -1);
        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i) - 'a';
            if (first[c] < 0) first[c] = i;
            last[c] = i;
        }
        List<int[]> out = new ArrayList<>();
        for (int c = 0; c < 26; c++) {
            if (first[c] < 0) continue;
            int[] iv = closure(s, first, last, first[c]);
            if (iv != null) out.add(iv);
        }
        out.sort((x, y) -> Integer.compare(x[1], y[1]));
        return out;
    }

    // Maximum Number of Non-Overlapping Substrings: by end, take each forced stretch that fits.
    public static List<String> maxNumOfSubstrings(String s) {
        List<String> out = new ArrayList<>();
        int lastEnd = -1;
        for (int[] iv : closures(s)) if (iv[0] > lastEnd) { out.add(s.substring(iv[0], iv[1] + 1)); lastEnd = iv[1]; }
        return out;
    }

    // Select K Disjoint Special Substrings: the same stretches, never the whole string.
    public static boolean maxSubstringLength(String s, int k) {
        int count = 0, lastEnd = -1;
        for (int[] iv : closures(s)) {
            if (iv[0] == 0 && iv[1] == s.length() - 1) continue;
            if (iv[0] > lastEnd) { count++; lastEnd = iv[1]; }
        }
        return count >= k;
    }

    // Maximum Number of Non-overlapping Palindrome Substrings: from the last cut, take the
    // palindrome of length k or k + 1 that ends earliest.
    public static int maxPalindromes(String s, int k) {
        int count = 0, from = 0, n = s.length();
        for (int end = k - 1; end < n; end++) {
            if (end - k + 1 >= from && mirrored(s, end - k + 1, end)) { count++; from = end + 1; }
            else if (end - k >= from && mirrored(s, end - k, end)) { count++; from = end + 1; }
        }
        return count;
    }

    static boolean mirrored(String s, int lo, int hi) {
        while (lo < hi) if (s.charAt(lo++) != s.charAt(hi--)) return false;
        return true;
    }

    // Find Maximum Number of Non Intersecting Substrings: length at least 4, same first and last
    // letter; cut at the earliest end, remembering each letter's first place since the last cut.
    public static int maxSubstrings(String word) {
        int[] firstSince = new int[26];
        Arrays.fill(firstSince, -1);
        int count = 0;
        for (int i = 0; i < word.length(); i++) {
            int c = word.charAt(i) - 'a';
            if (firstSince[c] >= 0 && i - firstSince[c] >= 3) { count++; Arrays.fill(firstSince, -1); }
            else if (firstSince[c] < 0) firstSince[c] = i;
        }
        return count;
    }

    // ---- the checks (not part of the tool)
    static int palByBrute(String s, int k) {
        int n = s.length();
        int[] best = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            best[i] = best[i - 1];
            for (int j = 0; j + k <= i; j++) if (mirrored(s, j, i - 1)) best[i] = Math.max(best[i], best[j] + 1);
        }
        return best[n];
    }

    static int subsByBrute(String w) {
        int n = w.length();
        int[] best = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            best[i] = best[i - 1];
            for (int j = 0; j + 4 <= i; j++) if (w.charAt(j) == w.charAt(i - 1)) best[i] = Math.max(best[i], best[j] + 1);
        }
        return best[n];
    }

    static int twoByBrute(int[][] iv) {
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int[] x : iv) { lo = Math.min(lo, x[0]); hi = Math.max(hi, x[1]); }
        int span = hi - lo + 1, best = Integer.MAX_VALUE;
        for (int set = 0; set < (1 << span); set++) {
            boolean ok = true;
            for (int[] x : iv) {
                int c = 0;
                for (int v = x[0]; v <= x[1]; v++) if ((set >> (v - lo) & 1) == 1) c++;
                if (c < 2) ok = false;
            }
            if (ok) best = Math.min(best, Integer.bitCount(set));
        }
        return best;
    }

    public static void selfCheck() {
        long seed = 13;
        for (int t = 0; t < 100; t++) {
            int n = 1 + t % 9;
            int[][] jobs = new int[n][2];
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                int st = (int) ((seed >>> 16) % 40);
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                jobs[i][0] = st; jobs[i][1] = st + 1 + (int) ((seed >>> 16) % 12);
            }
            assert most(jobs) == mostBySubsets(jobs);
            assert mostByShortest(jobs) <= most(jobs);
            int[][] small = new int[Math.min(n, 4)][2];
            for (int i = 0; i < small.length; i++) { small[i][0] = jobs[i][0] % 7; small[i][1] = small[i][0] + 1 + jobs[i][1] % 4; }
            assert intersectionSizeTwo(small) == twoByBrute(small);
        }
        assert findLongestChain(new int[][] {{1, 2}, {2, 3}, {3, 4}}) == 2;
        assert findLongestChain(new int[][] {{1, 2}, {7, 8}, {4, 5}}) == 3;
        assert intersectionSizeTwo(new int[][] {{1, 3}, {3, 7}, {8, 9}}) == 5;
        assert intersectionSizeTwo(new int[][] {{1, 3}, {1, 4}, {2, 5}, {3, 5}}) == 3;
        assert maxNumOfSubstrings("adefaddaccc").equals(List.of("e", "f", "ccc"));
        assert maxNumOfSubstrings("abbaccd").size() == 3;
        assert maxSubstringLength("abcdbaefab", 2) && !maxSubstringLength("cdefdc", 3) && maxSubstringLength("abeabe", 0);
        assert maxPalindromes("abaccdbbd", 3) == 2 && maxPalindromes("adbcda", 2) == 0;
        assert maxSubstrings("abcdeafdef") == 2 && maxSubstrings("bcdaaaab") == 1;
        for (int t = 0; t < 200; t++) {
            int n = 1 + t % 14;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                sb.append((char) ('a' + (seed >>> 16) % 3));
            }
            String w = sb.toString();
            assert maxPalindromes(w, 1 + t % 3) == palByBrute(w, 1 + t % 3);
            assert maxSubstrings(w) == subsByBrute(w);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] jobs = new int[20][2];
        long seed = 1215;
        for (int i = 0; i < 20; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int st = (int) ((seed >>> 16) % 160);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            jobs[i][0] = st; jobs[i][1] = st + 2 + (int) ((seed >>> 16) % 20);
        }
        steps = 0;
        int all = mostBySubsets(jobs);
        long slow = steps;
        steps = 0;
        int byEnd = most(jobs);
        System.out.printf("20 jobs, every set: %d in %,d checks%n", all, slow);
        System.out.printf("20 jobs, by end: %d in %d steps%n", byEnd, steps);
        int[][] trap = {{0, 10}, {9, 12}, {11, 20}};
        System.out.printf("3 jobs: shortest first takes %d, by end %d%n", mostByShortest(trap), most(trap));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Whether two jobs clash | intervals-overlap | `IntervalsOverlap.overlapStrict` |
| First try: every set of jobs | new | `IntervalSchedulingSortedByEnd.mostBySubsets` |
| The short jobs rule, which fails | new | `IntervalSchedulingSortedByEnd.mostByShortest` |
| By end, one walk | new | `IntervalSchedulingSortedByEnd.most` |
| Maximum Length of Pair Chain | new | `IntervalSchedulingSortedByEnd.findLongestChain` |
| Set Intersection Size At Least Two | new | `IntervalSchedulingSortedByEnd.intersectionSizeTwo` |
| Maximum Number of Non-Overlapping Substrings | new | `IntervalSchedulingSortedByEnd.maxNumOfSubstrings` |
| Select K Disjoint Special Substrings | new | `IntervalSchedulingSortedByEnd.maxSubstringLength` |
| Maximum Number of Non-overlapping Palindrome Substrings | new | `IntervalSchedulingSortedByEnd.maxPalindromes` |
| Find Maximum Number of Non Intersecting Substrings | new | `IntervalSchedulingSortedByEnd.maxSubstrings` |


## What it costs

One sort of the n jobs by end, about n times log n comparisons, then one pass of n steps, and room for the sorted copy.


## Where it came from

Choosing the most compatible activities by earliest finishing time is the opening greedy example in Cormen, Leiserson, Rivest and Stein [label: documented] [src: T. H. Cormen, C. E. Leiserson, R. L. Rivest and C. Stein, Introduction to Algorithms, 3rd ed., MIT Press, 2009, section 16.1].


## Unlocked

- LC 646 Maximum Length of Pair Chain · anchor
- LC 757 Set Intersection Size At Least Two · constraint
- LC 1520 Maximum Number of Non-Overlapping Substrings · combo
- LC 2472 Maximum Number of Non-overlapping Palindrome Substrings · combo
- LC 3458 Select K Disjoint Special Substrings · combo
- LC 3557 Find Maximum Number of Non Intersecting Substrings · combo


## The hook

The depot's tool cabinet has a lock with 6 digit wheels, and the code is changed every week to the next arrangement of the same six digits in dictionary order, so 1 2 3 4 5 6 is followed by 1 2 3 4 6 5. The clerk lists every arrangement in order and looks for the current one, 720 arrangements for six digits. Only the tail of the code changes from one week to the next. Which digit is the first that has to change?
