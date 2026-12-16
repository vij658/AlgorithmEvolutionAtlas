---
stop: stirling-numbers
title: Stirling numbers
class: StirlingNumbers
builds_on: digit-dp ncr-with-pascal-s-triangle fibonacci-with-memo
ideas: I-A0525 I-A0528 I-A0536
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The depot's 10 trucks are to be split into 3 convoys for the winter routes. The trucks are all different, each with its own driver and load, but the convoys have no names: two splits that differ only in which convoy is called first are the same split. Every convoy needs at least one truck. The dispatcher wants to know how many splits there are before choosing one, and next winter there will be 30 trucks and 6 convoys. Stars and bars at stop 277 counted like vouchers in named crews, so it counts something else.


## In hand

From stop 215 (nCr with Pascal's triangle) a table filled from the row above by a rule about smaller cases. From stop 76 (Fibonacci with memo) the habit of asking what the last item did and keeping each answer once. From stop 222 (digit DP) a count built place by place with only a little remembered. From stop 277 the sharing of like items among named boxes.


## First try

Give every truck a convoy number from 1 to 3, in every possible way, keep the numberings that use all three numbers, and divide by 6, the ways to renumber three convoys, since renumbering gives the same split.


## The wall

For 10 trucks the numberings come to 59,049 and give 9,330 splits, right but already wasteful. For 30 trucks and 6 convoys there are 6 to the power 30 numberings, more than 200,000 billion billion, to walk through for an answer near 4 billion billion.


## The turn

Watch the last truck. Either it drives alone, a convoy of its own, and the other 29 trucks form the other 5 convoys; or it joins one of the 6 convoys that the other 29 already formed, and it has 6 choices. So the splits of n items into k groups are the splits of n minus 1 into k minus 1, plus k times the splits of n minus 1 into k. Fill that table like Pascal's: 165 boxes give 4,162,197,567,595,859,901 splits. These are the Stirling numbers of the second kind. The same last-item question about where the shortest stick goes in a row gives the Stirling numbers of the first kind, with n minus 1 in place of k.


## The tool

```java
public class StirlingNumbers {
    static final long P = 1_000_000_007L;
    static long steps;

    // First try: give every truck a convoy number, keep the ways that use every convoy,
    // then divide by the ways to renumber the convoys.
    public static long splitsByListing(int trucks, int convoys) {
        steps = 0;
        int[] pick = new int[trucks];
        long onto = 0;
        while (true) {
            steps++;
            boolean[] used = new boolean[convoys];
            int seen = 0;
            for (int c : pick) if (!used[c]) { used[c] = true; seen++; }
            if (seen == convoys) onto++;
            int i = 0;
            while (i < trucks && pick[i] == convoys - 1) pick[i++] = 0;
            if (i == trucks) break;
            pick[i]++;
        }
        long renumber = 1;
        for (int c = 2; c <= convoys; c++) renumber *= c;
        return onto / renumber;
    }

    // The turn: the last truck joins one of the k convoys the others formed, or drives alone.
    public static long[][] secondKind(int n, int k) {
        long[][] s = new long[n + 1][k + 1];
        s[0][0] = 1;
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= Math.min(i, k); j++) {
                s[i][j] = s[i - 1][j - 1] + j * s[i - 1][j];
                steps++;
            }
        return s;
    }

    // The same rule kept as remainders.
    public static long[][] secondKindMod(int n, int k) {
        long[][] s = new long[n + 1][k + 1];
        s[0][0] = 1;
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= Math.min(i, k); j++)
                s[i][j] = (s[i - 1][j - 1] + j * s[i - 1][j]) % P;
        return s;
    }

    // A second road to the same count: share among named convoys, take away the shares that
    // leave a convoy empty, put them back where taken twice, and so on; then drop the names.
    public static long byInclusionExclusion(int n, int k) {
        long total = 0;
        for (int j = 0; j <= k; j++) {
            long ways = NcrWithPascalSTriangle.choose(k, j);
            for (int t = 0; t < n; t++) ways *= (k - j);
            total += (j % 2 == 0) ? ways : -ways;
        }
        for (int c = 2; c <= k; c++) total /= c;
        return total;
    }

    // Number of Ways to Rearrange Sticks With K Sticks Visible: place the shortest stick last;
    // at the front it is seen, anywhere else (n - 1 places) it is hidden. Cycles, the first kind.
    public static int rearrangeSticks(int n, int k) {
        long[] row = new long[k + 1];
        row[0] = 1;
        for (int i = 1; i <= n; i++) {
            for (int j = Math.min(i, k); j >= 1; j--) row[j] = (row[j - 1] + (long) (i - 1) * row[j]) % P;
            row[0] = 0;
        }
        return (int) row[k];
    }

    // Find the Number of Possible Ways for an Event: split the n performers into j bands,
    // seat the bands on j of the x stages in order, and give each band one of y scores.
    public static int numberOfWays(int n, int x, int y) {
        long[][] s = secondKindMod(n, Math.min(n, x));
        long ans = 0, stages = 1, scores = 1;
        for (int j = 1; j <= Math.min(n, x); j++) {
            stages = stages * (x - j + 1) % P;
            scores = scores * y % P;
            ans = (ans + s[n][j] * stages % P * scores) % P;
        }
        return (int) ans;
    }

    // Count Vowels Permutation: the strings of length n ending in each vowel, built from n - 1.
    public static int countVowelPermutation(int n) {
        long a = 1, e = 1, i = 1, o = 1, u = 1;
        for (int len = 2; len <= n; len++) {
            long na = (e + i + u) % P, ne = (a + i) % P, ni = (e + o) % P, no = i, nu = (i + o) % P;
            a = na; e = ne; i = ni; o = no; u = nu;
        }
        return (int) ((a + e + i + o + u) % P);
    }

    // Count of Integers: numbers up to a bound whose digit sum lies in a range, digit by digit,
    // remembering only the place, the sum so far and whether the bound still holds.
    public static int countIntegers(String num1, String num2, int minSum, int maxSum) {
        long hi = upTo(num2, minSum, maxSum), lo = upTo(num1, minSum, maxSum);
        int own = 0;
        for (char c : num1.toCharArray()) own += c - '0';
        long add = (own >= minSum && own <= maxSum) ? 1 : 0;
        return (int) (((hi - lo + add) % P + P) % P);
    }

    private static long upTo(String bound, int minSum, int maxSum) {
        long[][] memo = new long[bound.length() + 1][maxSum + 1];
        for (long[] r : memo) java.util.Arrays.fill(r, -1);
        return count(bound, 0, 0, true, minSum, maxSum, memo);
    }

    private static long count(String b, int pos, int sum, boolean tight, int lo, int hi, long[][] memo) {
        if (sum > hi) return 0;
        if (pos == b.length()) return sum >= lo ? 1 : 0;
        if (!tight && memo[pos][sum] >= 0) return memo[pos][sum];
        int top = tight ? b.charAt(pos) - '0' : 9;
        long total = 0;
        for (int d = 0; d <= top; d++)
            total = (total + count(b, pos + 1, sum + d, tight && d == top, lo, hi, memo)) % P;
        if (!tight) memo[pos][sum] = total;
        return total;
    }

    // ---- the checks (not part of the tool)
    static long sticksByBrute(int n, int k) {
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        long c = 0;
        do {
            int seen = 0, tall = -1;
            for (int v : p) if (v > tall) { tall = v; seen++; }
            if (seen == k) c++;
        } while (nextPermutation(p));
        return c;
    }

    static boolean nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        int t = a[i]; a[i] = a[j]; a[j] = t;
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; }
        return true;
    }

    static long digitsByBrute(int a, int b, int lo, int hi) {
        long c = 0;
        for (int v = a; v <= b; v++) {
            int s = 0;
            for (int w = v; w > 0; w /= 10) s += w % 10;
            if (s >= lo && s <= hi) c++;
        }
        return c;
    }

    public static void selfCheck() {
        long[][] s = secondKind(12, 12);
        for (int n = 1; n <= 7; n++)
            for (int k = 1; k <= n; k++) {
                assert splitsByListing(n, k) == s[n][k];
                assert byInclusionExclusion(n, k) == s[n][k];
            }
        assert s[10][3] == 9330 && s[4][2] == 7;
        assert rearrangeSticks(3, 2) == 3 && rearrangeSticks(5, 5) == 1 && rearrangeSticks(20, 11) == 647427950;
        for (int n = 1; n <= 7; n++)
            for (int k = 1; k <= n; k++) assert rearrangeSticks(n, k) == sticksByBrute(n, k);
        assert numberOfWays(1, 2, 3) == 6 && numberOfWays(5, 2, 1) == 32 && numberOfWays(3, 3, 4) == 684;
        assert countVowelPermutation(1) == 5 && countVowelPermutation(2) == 10 && countVowelPermutation(5) == 68;
        assert countIntegers("1", "12", 1, 8) == 11 && countIntegers("1", "5", 1, 5) == 5;
        for (int a = 1; a <= 300; a += 37)
            for (int b = a; b <= 400; b += 53)
                assert countIntegers(Integer.toString(a), Integer.toString(b), 3, 11) == digitsByBrute(a, b, 3, 11);
    }

    public static void main(String[] args) {
        selfCheck();
        long listed = splitsByListing(10, 3);
        System.out.printf("10 trucks, 3 convoys: %,d splits from %,d numberings%n", listed, steps);
        steps = 0;
        long[][] s = secondKind(30, 6);
        System.out.printf("30 trucks, 6 convoys: %,d splits, %d table boxes%n", s[30][6], steps);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: number every truck, keep the onto numberings | new | `StirlingNumbers.splitsByListing` |
| The last item's rule, as a table | new | `StirlingNumbers.secondKind` |
| The same table kept as remainders | new | `StirlingNumbers.secondKindMod` |
| A check by inclusion and exclusion | ncr-with-pascal-s-triangle | `NcrWithPascalSTriangle.choose` |
| Number of Ways to Rearrange Sticks With K Sticks Visible | new | `StirlingNumbers.rearrangeSticks` |
| Find the Number of Possible Ways for an Event | new | `StirlingNumbers.numberOfWays` |
| Count Vowels Permutation | new | `StirlingNumbers.countVowelPermutation` |
| Count of Integers: place by place with the digit sum | new | `StirlingNumbers.countIntegers` |


## What it costs

About n times k additions and multiplications for the whole table up to n items and k groups, and one row of k numbers if only the last row is wanted.


## Where it came from

James Stirling tabulated both kinds of these numbers in his Methodus Differentialis of 1730 [label: documented] [src: R. L. Graham, D. E. Knuth and O. Patashnik, Concrete Mathematics, 2nd ed., Addison-Wesley, 1994, section 6.1]. Counting them by the last item's choice is the usual textbook proof [label: folklore].


## Unlocked

- LC 1220 Count Vowels Permutation · anchor
- LC 2719 Count of Integers · constraint
- LC 3317 Find the Number of Possible Ways for an Event · combo
- LC 1866 Number of Ways to Rearrange Sticks With K Sticks Visible · combo


## The hook

The yard's floor is a strip 5 tiles wide and 1,000 tiles long, and the painters have 3 colours. No two tiles that share an edge may have the same colour, and the foreman wants to know how many paintings there are. Trying every painting means 3 to the power 5,000 of them. A column of 5 tiles has only 243 colourings, and the next column only cares about the one before it. Can a whole column be treated as one number?
