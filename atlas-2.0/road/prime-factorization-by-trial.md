---
stop: prime-factorization-by-trial
title: Prime factorization by trial
class: PrimeFactorizationByTrial
builds_on: sieve union-find-with-path-compression
ideas: I-A0747 I-A0339
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The office's last list of the season: 20,000 stall-holders, each with a badge number from 2 to 100,000. Two stall-holders count as one circle when their badge numbers share a factor bigger than 1, so 6 and 15 are together through 3, and 15 and 35 through 5, which puts 6 and 35 in the same circle even though they share nothing. The biggest circle wins the team prize, and the office wants to know how many people are in it before the trophies are engraved.


## In hand

- **Union-find with path compression** (`UnionFindWithPathCompression`): `UnionFindWithPathCompression.newParents`, `UnionFindWithPathCompression.union` and `UnionFindWithPathCompression.find` keep circles that only ever join.
- **The sieve** (`Sieve`): `Sieve.primesUpTo` crosses off multiples and lists every prime up to a limit.
- **Divide with remainder**, the axiom, and the Babylonian square root, which the sieve used to stop at the square root of its limit.


## First try

Union-find can keep the circles; the question is which pairs to join. Compare every pair of badges with Euclid's remainders and join the two when their greatest common divisor is bigger than 1. On 2,000 badges that is 1,999,000 pairs and 19,536,492 remainders, and it finds a biggest circle of 1,805.


## The wall

The pairs grow with the square of the badges. The office has 20,000 badges, which makes 199,990,000 pairs and about 1,950,000,000 remainders, a hundred times the work for 2,000. And almost all of it is wasted: most pairs share nothing, and each badge has only a handful of primes in it. Two badges are in one circle because of a prime they share, not because of each other. If each badge knew its own primes, it could meet the others through them.


## The turn

Split each badge into its primes. Try 2, and divide it out as often as it goes; then 3, then 4, and so on. A divisor that is not prime never divides, because its own primes have already been divided out. The saving comes from where to stop: if what is left has a divisor at all, it has one no bigger than its square root, so stop as soon as d times d is bigger than what is left. Anything above 1 that remains is one last prime. Then give union-find a box for every number up to 100,000 and join each badge to the boxes of its own primes. Two badges that share a prime land in the same circle through that prime's box, and no pair is ever compared.


## The tool

```java
import java.util.Arrays;

public class PrimeFactorizationByTrial {
    public static long divisions;                       // remainders taken, to count the work

    // n badge numbers from 2 to top.
    public static int[] badges(int n, int top, long seed) {
        int[] b = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            b[i] = 2 + (int) (seed % (top - 1));
        }
        return b;
    }

    static int gcd(int a, int b) {
        while (b != 0) { divisions++; int r = a % b; a = b; b = r; }
        return a;
    }

    // First try: compare every pair of badges, and join the two when they share a factor.
    public static int largestByPairs(int[] nums) {
        int n = nums.length;
        int[] parent = UnionFindWithPathCompression.newParents(n);
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                if (gcd(nums[i], nums[j]) > 1) UnionFindWithPathCompression.union(parent, i, j);
        int[] size = new int[n];
        int best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, ++size[UnionFindWithPathCompression.find(parent, i)]);
        return best;
    }

    // Splitting a number the slow way: try every divisor from 2 up to the number itself.
    public static int[] factorsTryingAll(int x) {
        int[] out = new int[32];
        int k = 0;
        for (int d = 2; d <= x; d++)
            while (true) { divisions++; if (x % d != 0) break; out[k++] = d; x /= d; }
        return Arrays.copyOf(out, k);
    }

    // The turn: try divisors from 2 only while d times d is no bigger than what is left,
    // dividing each out as often as it goes. Whatever is left above 1 is one last prime.
    public static long[] factorsOf(long x) {
        long[] out = new long[64];
        int k = 0;
        for (long d = 2; d * d <= x; d++)
            while (true) { divisions++; if (x % d != 0) break; out[k++] = d; x /= d; }
        if (x > 1) out[k++] = x;
        return Arrays.copyOf(out, k);
    }

    // The same for a number that fits in an int, so its primes do too.
    public static int[] factors(int x) {
        long[] f = factorsOf(x);
        int[] out = new int[f.length];
        for (int i = 0; i < f.length; i++) out[i] = (int) f[i];
        return out;
    }

    // The same, trying only primes from the sieve.
    public static long[] factorsByPrimes(long x, int[] primes) {
        long[] out = new long[64];
        int k = 0;
        for (int p : primes) {
            if ((long) p * p > x) break;
            while (true) { divisions++; if (x % p != 0) break; out[k++] = p; x /= p; }
        }
        if (x > 1) out[k++] = x;
        return Arrays.copyOf(out, k);
    }

    public static boolean isPrime(int x) {
        if (x < 2) return false;
        for (int d = 2; (long) d * d <= x; d++) { divisions++; if (x % d == 0) return false; }
        return true;
    }

    // Largest Component Size by Common Factor: every badge joins the boxes of its own primes,
    // so two badges meet through any prime they share, with no pair compared.
    public static int largestComponentSize(int[] nums) {
        int top = 0;
        for (int v : nums) top = Math.max(top, v);
        int[] parent = UnionFindWithPathCompression.newParents(top + 1);
        for (int v : nums)
            for (int p : factors(v)) UnionFindWithPathCompression.union(parent, v, p);
        int[] size = new int[top + 1];
        int best = 0;
        for (int v : nums) best = Math.max(best, ++size[UnionFindWithPathCompression.find(parent, v)]);
        return best;
    }

    // 2 Keys Keyboard: copying a block of length d and pasting it out to length d times p costs p presses,
    // and splitting p further never costs more, so the fewest presses is the sum of the prime factors.
    public static int minSteps(int n) {
        int total = 0;
        for (int p : factors(n)) total += p;
        return total;
    }

    // Smallest Value After Replacing With Sum of Prime Factors: repeat until the sum stops changing.
    public static int smallestValue(int n) {
        while (true) {
            int s = 0;
            for (int p : factors(n)) s += p;
            if (s == n) return n;
            n = s;
        }
    }

    // Distinct Prime Factors of Product of Array: mark each prime of each number in a box.
    public static int distinctPrimeFactors(int[] nums) {
        boolean[] seen = new boolean[1001];
        int count = 0;
        for (int v : nums)
            for (int p : factors(v)) if (!seen[p]) { seen[p] = true; count++; }
        return count;
    }

    // Split the Array to Make Coprime Products: for each prime, the last place it appears.
    // A split after i works when no prime seen so far appears again after i.
    public static int findValidSplit(int[] nums) {
        int[] last = new int[1_000_001];
        for (int i = 0; i < nums.length; i++)
            for (int p : factors(nums[i])) last[p] = i;
        int reach = 0;
        for (int i = 0; i < nums.length - 1; i++) {
            for (int p : factors(nums[i])) reach = Math.max(reach, last[p]);
            if (reach == i) return i;
        }
        return -1;
    }

    // Prime In Diagonal: the largest prime on either diagonal of a square.
    public static int diagonalPrime(int[][] nums) {
        int best = 0, n = nums.length;
        for (int i = 0; i < n; i++)
            for (int v : new int[] {nums[i][i], nums[i][n - 1 - i]})
                if (v > best && isPrime(v)) best = v;
        return best;
    }

    // GCD Sort of an Array: two numbers can swap when they share a factor, so numbers in one
    // circle can be put in any order. Sorting works when each place keeps a number of its own circle.
    public static boolean gcdSort(int[] nums) {
        int top = 0;
        for (int v : nums) top = Math.max(top, v);
        int[] parent = UnionFindWithPathCompression.newParents(top + 1);
        for (int v : nums)
            for (int p : factors(v)) UnionFindWithPathCompression.union(parent, v, p);
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        for (int i = 0; i < nums.length; i++)
            if (UnionFindWithPathCompression.find(parent, nums[i]) != UnionFindWithPathCompression.find(parent, sorted[i])) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert Arrays.equals(factors(360), new int[] {2, 2, 2, 3, 3, 5});
        assert Arrays.equals(factors(97), new int[] {97});
        assert Arrays.equals(factors(2 * 999_983), new int[] {2, 999_983});
        assert Arrays.equals(factorsOf(999_999_000_001L * 6), new long[] {2, 3, 999_999_000_001L});
        assert Arrays.equals(factorsTryingAll(360), new int[] {2, 2, 2, 3, 3, 5});
        assert Arrays.equals(factorsByPrimes(1_000_000_007L * 2, Sieve.primesUpTo(50_000)), new long[] {2, 1_000_000_007L});
        int[] b = badges(300, 100_000, 3);
        assert largestByPairs(b) == largestComponentSize(b);
        assert largestComponentSize(new int[] {4, 6, 15, 35}) == 4;
        assert largestComponentSize(new int[] {20, 50, 9, 63}) == 2;
        assert largestComponentSize(new int[] {2, 3, 6, 7, 4, 12, 21, 39}) == 8;
        assert minSteps(3) == 3 && minSteps(1) == 0 && minSteps(12) == 7;
        assert smallestValue(15) == 5 && smallestValue(3) == 3;
        assert distinctPrimeFactors(new int[] {2, 4, 3, 7, 10, 6}) == 4;
        assert distinctPrimeFactors(new int[] {2, 4, 8, 16}) == 1;
        assert findValidSplit(new int[] {4, 7, 8, 15, 3, 5}) == 2;
        assert findValidSplit(new int[] {4, 7, 15, 8, 3, 5}) == -1;
        assert diagonalPrime(new int[][] {{1, 2, 3}, {5, 6, 7}, {9, 10, 11}}) == 11;
        assert diagonalPrime(new int[][] {{1, 2, 3}, {5, 17, 7}, {9, 11, 10}}) == 17;
        assert gcdSort(new int[] {7, 21, 3}) && !gcdSort(new int[] {5, 2, 6, 2}) && gcdSort(new int[] {10, 5, 9, 3, 15});
    }

    public static void main(String[] args) {
        selfCheck();
        int[] few = badges(2_000, 100_000, 227);
        divisions = 0; int a = largestByPairs(few); long d1 = divisions;
        divisions = 0; int c = largestComponentSize(few);
        System.out.println("2,000 badges: pairs " + a + " after " + d1 + " remainders; by primes " + c + " after " + divisions);
        int[] all = badges(20_000, 100_000, 228);
        divisions = 0; int e = largestComponentSize(all);
        System.out.println("20,000 badges by primes: largest circle " + e + " after " + divisions + " remainders");
        divisions = 0; factorsTryingAll(99_991); long slow = divisions;
        divisions = 0; factors(99_991);
        System.out.println("99,991: trying all " + slow + ", to the square root " + divisions);
        long big = 999_999_000_001L;
        divisions = 0; long[] f = factorsOf(big); long d2 = divisions;
        divisions = 0; long[] g = factorsByPrimes(big, Sieve.primesUpTo(1_000_000));
        System.out.println(big + " = " + Arrays.toString(f) + " after " + d2 + "; by primes " + Arrays.toString(g) + " after " + divisions);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Every prime up to a limit | sieve | `Sieve.primesUpTo` |
| Everyone in a circle of one | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Join a badge to a prime | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| The circle a badge is in | union-find-with-path-compression | `UnionFindWithPathCompression.find` |
| The badge numbers | new | `PrimeFactorizationByTrial.badges` |
| First try: compare every pair | new | `PrimeFactorizationByTrial.largestByPairs` |
| Split a number, trying every divisor | new | `PrimeFactorizationByTrial.factorsTryingAll` |
| Split a number, stopping at the square root | new | `PrimeFactorizationByTrial.factorsOf` |
| The same for a number that fits in an int | new | `PrimeFactorizationByTrial.factors` |
| Split a number, trying only primes | new | `PrimeFactorizationByTrial.factorsByPrimes` |
| Is a number prime | new | `PrimeFactorizationByTrial.isPrime` |
| Largest Component Size by Common Factor | new | `PrimeFactorizationByTrial.largestComponentSize` |
| 2 Keys Keyboard | new | `PrimeFactorizationByTrial.minSteps` |
| Smallest Value After Replacing With Sum of Prime Factors | new | `PrimeFactorizationByTrial.smallestValue` |
| Distinct Prime Factors of Product of Array | new | `PrimeFactorizationByTrial.distinctPrimeFactors` |
| Split the Array to Make Coprime Products | new | `PrimeFactorizationByTrial.findValidSplit` |
| Prime In Diagonal | new | `PrimeFactorizationByTrial.diagonalPrime` |
| GCD Sort of an Array | new | `PrimeFactorizationByTrial.gcdSort` |


## What it costs

Splitting a number x takes at most about the square root of x remainders. The prime 99,991 took 99,991 remainders when every divisor up to it was tried and 315 when the trial stopped at the square root. The 2,000 badges took 142,150 remainders by primes against 19,536,492 by pairs, with the same circle of 1,805. All 20,000 badges took 1,397,889 remainders and found a biggest circle of 18,607. For a large number the square root is still a lot: the prime 999,999,000,001 took 999,998 remainders, and 78,498 when only the primes from the sieve were tried. The room is one box per number up to the largest badge.


## Where it came from

That every whole number splits into primes in only one way was proved in full by Carl Friedrich Gauss [label: documented][src: Gauss, Disquisitiones Arithmeticae, 1801, article 16]. Trying divisors up to the square root is described in Leonardo of Pisa's book of calculation [label: documented][src: Leonardo Pisano, Liber Abaci, 1202; English translation by L. E. Sigler, Springer, 2002].

Joining each number to its primes in union-find, so that numbers meet through a shared prime, is a common competitive programming trick with no known first author [label: folklore].


## Unlocked

- LC 952 Largest Component Size by Common Factor · anchor
- LC 650 2 Keys Keyboard · structure
- LC 2507 Smallest Value After Replacing With Sum of Prime Factors · structure
- LC 2521 Distinct Prime Factors of Product of Array · structure
- LC 2584 Split the Array to Make Coprime Products · structure
- LC 2862 Maximum Element-Sum of a Complete Subset of Indices · structure
- LC 3556 Sum of Largest Prime Substrings · structure
- LC 3765 Complete Prime Number · structure
- LC 2614 Prime In Diagonal · constraint
- LC 1998 GCD Sort of an Array · combo
- LC 2572 Count the Number of Square-Free Subsets · combo
- LC 3044 Most Frequent Prime · combo
- LC 3715 Sum of Perfect Square Ancestors · combo
- LC 3348 Smallest Divisible Digit Product II · structure


## The hook

With the trophies engraved, the head steward goes back to the stewards' chart. All season, tokens are handed out by stewards, a few at a time, and at any moment someone asks how many tokens a whole branch of the chart has handed out: one boss and everyone below. The Fenwick tree answered totals over a stretch of a row while the numbers kept changing. A branch of a tree is not a stretch of a row. Or could the chart be laid out in a row so that every branch is one?
