---
stop: modular-exponentiation
title: Modular exponentiation
class: ModularExponentiation
builds_on: doubling
ideas: I-A0754 I-A0762
borrows: List, ArrayList, Arrays
status: draft
date: 2026-12-15
---

## The scene

The puzzle corner prints all its answers modulo 1,000,000,007, a prime, so that every answer fits on a card. Tonight's puzzles: how many groups of any size can be chosen from the million stewards of all the regional fairs, which is 2 to the power 1,000,000; the same for a silly puzzle with 10^18 stewards; and how many ways to choose half of the million, 500,000 of 1,000,000. A visitor who works with codes also asks for a power modulo a number of nineteen digits.


## In hand

- **Double and halve** (`Doubling`): write the multiplier, or the power, in binary and use only the rows whose digit is 1; `multiply` does a product with about log b doublings and `pow` raises a number to the power n in about log n squarings.
- Through it, **long multiplication** (`LongMultiplication`) and the **carry** (`Carry`).


## First try

Remainders can be taken at any time without changing the final remainder, so multiply by 2 one step at a time and keep only the remainder after each product. The numbers never grow past the prime times 2, and 2 to the 1,000,000 modulo the prime came out as 235,042,059. It is honest work, and it never overflows.


## The wall

It took 1,000,000 multiplications, one per unit of the power, and 10^18 of them would run for centuries. Squaring with `Doubling.pow` is fast, but it works in floating point: 3 to the 40 came out as 1.2157665459056929E19 where the exact answer ends in ...928801, and 2 to the 1,000,000 came out as Infinity. A remainder of a number that has lost its last digits is worthless.


## The turn

Do both. Square and multiply by the binary digits of the power, as in doubling and halving, and take the remainder after every product. Each number stays below m, so each product stays below m times m, which fits in a long when m is a billion or so. For a larger m, do the product itself by doubling, with a remainder after each addition. And for a prime p, the power p minus 2 undoes multiplication, so factorials can be divided after all.


## The tool

```java
public class ModularExponentiation {
    public static long steps;                          // multiplications done, to count the work
    public static final long MOD = 1_000_000_007L;

    // First try: multiply by the base once for each unit of the power, taking the remainder each time.
    public static long powBySteps(long base, long power, long m) {
        long total = 1 % m;
        base %= m;
        for (long i = 0; i < power; i++) { total = total * base % m; steps++; }
        return total;
    }

    // The turn: square and multiply by the binary digits of the power, as in doubling and halving,
    // but take the remainder after every product, so no number ever grows past m times m.
    public static long pow(long base, long power, long m) {
        long total = 1 % m;
        base %= m;
        if (base < 0) base += m;
        while (power > 0) {
            steps++;
            if ((power & 1) == 1) total = total * base % m;
            base = base * base % m;
            power >>= 1;
        }
        return total;
    }

    // For m past about three billion, m times m no longer fits: multiply by doubling, with remainders.
    public static long mulMod(long a, long b, long m) {
        a %= m;
        long total = 0;
        while (b > 0) {
            if ((b & 1) == 1) { total += a; if (total >= m) total -= m; }
            a += a;
            if (a >= m) a -= m;
            b >>= 1;
        }
        return total;
    }

    public static long powBig(long base, long power, long m) {
        long total = 1 % m;
        base %= m;
        while (power > 0) {
            steps++;
            if ((power & 1) == 1) total = mulMod(total, base, m);
            base = mulMod(base, base, m);
            power >>= 1;
        }
        return total;
    }

    // Fermat: for a prime p and a not divisible by p, a to the power p - 2 is the number that undoes a.
    public static long inverse(long a, long p) {
        return pow(a, p - 2, p);
    }

    // Choosing r of n modulo a prime: factorials and their inverses, made once.
    public static long[][] factorials(int n, long p) {
        long[] f = new long[n + 1], inv = new long[n + 1];
        f[0] = 1;
        for (int i = 1; i <= n; i++) { f[i] = f[i - 1] * i % p; steps++; }
        inv[n] = inverse(f[n], p);
        for (int i = n; i > 0; i--) { inv[i - 1] = inv[i] * i % p; steps++; }
        return new long[][] {f, inv};
    }

    public static long choose(long[][] fact, int n, int r, long p) {
        if (r < 0 || r > n) return 0;
        return fact[0][n] * fact[1][r] % p * fact[1][n - r] % p;
    }

    // Count Good Numbers: even places take one of 5 even digits, odd places one of 4 primes.
    public static int goodNumbers(long n) {
        return (int) (pow(5, (n + 1) / 2, MOD) * pow(4, n / 2, MOD) % MOD);
    }

    // Count Collisions of Monkeys on a Polygon: every way to move but the two where all turn the same way.
    public static int monkeyCollisions(int n) {
        return (int) ((pow(2, n, MOD) - 2 + MOD) % MOD);
    }

    // Double Modular Exponentiation: the indices where ((a^b mod 10)^c) mod m is the target.
    public static java.util.List<Integer> goodIndices(int[][] variables, int target) {
        java.util.List<Integer> good = new java.util.ArrayList<>();
        for (int i = 0; i < variables.length; i++) {
            int[] v = variables[i];
            if (pow(pow(v[0], v[1], 10), v[2], v[3]) == target) good.add(i);
        }
        return good;
    }

    // Super Pow: a to a power given as a list of decimal digits, modulo 1337.
    // Each new digit raises what came before to the 10th power and multiplies in a to that digit.
    public static int superPow(int a, int[] digits) {
        long total = 1;
        for (int d : digits) total = pow(total, 10, 1337) * pow(a, d, 1337) % 1337;
        return (int) total;
    }

    // Minimum Non-Zero Product of the Array Elements: (2^p - 1) times (2^p - 2) to the power 2^(p-1) - 1.
    public static int minNonZeroProduct(int p) {
        long top = ((1L << p) - 1) % MOD;
        long rest = pow(((1L << p) - 2) % MOD, (1L << (p - 1)) - 1, MOD);
        return (int) (top * rest % MOD);
    }

    // Number of Sets of K Non-Overlapping Line Segments: choose 2k of n + k - 1 places.
    public static int lineSegments(int n, int k) {
        long[][] f = factorials(n + k, MOD);
        return (int) choose(f, n + k - 1, 2 * k, MOD);
    }

    // Count Ways to Build Rooms in an Ant Colony: n! divided by the size of every room's part of the tree.
    public static int antColony(int[] prev) {
        int n = prev.length;
        int[] count = new int[n];
        for (int i = 1; i < n; i++) count[prev[i]]++;
        int[][] kids = new int[n][];
        for (int i = 0; i < n; i++) kids[i] = new int[count[i]];
        int[] fill = new int[n];
        for (int i = 1; i < n; i++) kids[prev[i]][fill[prev[i]]++] = i;
        int[] order = new int[n];
        int filled = 1;
        for (int i = 0; i < filled; i++) for (int k : kids[order[i]]) order[filled++] = k;
        int[] size = new int[n];
        for (int i = n - 1; i >= 0; i--) { size[order[i]]++; if (order[i] != 0) size[prev[order[i]]] += size[order[i]]; }
        long[][] f = factorials(n, MOD);
        long ways = f[0][n];
        for (int s : size) ways = ways * f[1][s] % MOD * f[0][s - 1] % MOD;
        return (int) ways;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        for (long b = 0; b < 12; b++) for (long e = 0; e < 40; e++) for (long m : new long[] {1, 2, 7, 10, 1337, MOD}) {
            assert pow(b, e, m) == powBySteps(b, e, m);
            assert powBig(b, e, m) == pow(b, e, m);
        }
        assert pow(3, 40, MOD) == java.math.BigInteger.valueOf(3).modPow(java.math.BigInteger.valueOf(40),
            java.math.BigInteger.valueOf(MOD)).longValue();
        long big = 4_000_000_000_000_000_037L;
        assert mulMod(big - 1, big - 1, big) == 1;
        assert inverse(2, MOD) * 2 % MOD == 1;
        long[][] f = factorials(300, MOD);
        assert choose(f, 49, 6, MOD) == 13_983_816L;
        assert choose(f, 300, 10, MOD) == 1_398_320_233_241_701_770L % MOD;
        assert Doubling.multiply(13, 11) == 143;
        assert goodNumbers(1) == 5 && goodNumbers(4) == 400 && goodNumbers(50) == 564908303;
        assert monkeyCollisions(3) == 6 && monkeyCollisions(4) == 14;
        assert goodIndices(new int[][] {{2, 3, 3, 10}, {3, 3, 3, 1}, {6, 1, 1, 4}}, 2).equals(java.util.Arrays.asList(0, 2));
        assert superPow(2, new int[] {3}) == 8 && superPow(2, new int[] {1, 0}) == 1024;
        assert superPow(1, new int[] {4, 3, 3, 8, 5, 2}) == 1 && superPow(2147483647, new int[] {2, 0, 0}) == 1198;
        assert minNonZeroProduct(1) == 1 && minNonZeroProduct(2) == 6 && minNonZeroProduct(3) == 1512;
        assert lineSegments(4, 2) == 5 && lineSegments(3, 1) == 3 && lineSegments(30, 7) == 796297179;
        assert antColony(new int[] {-1, 0, 1}) == 1 && antColony(new int[] {-1, 0, 0, 1, 2}) == 6;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        steps = 0;
        long a = powBySteps(2, 1_000_000, MOD);
        System.out.println("2 to the 1000000 by steps: " + a + " after " + steps + " multiplications");
        steps = 0;
        long b = pow(2, 1_000_000, MOD);
        System.out.println("by squaring: " + b + " after " + steps + " rounds");
        steps = 0;
        long c = pow(2, 1_000_000_000_000_000_000L, MOD);
        System.out.println("2 to the 10^18: " + c + " after " + steps + " rounds");
        System.out.println("3 to the 40 as a double: " + Doubling.pow(3, 40) + ", exactly 12157665459056928801");
        System.out.println("2 to the 1000000 as a double: " + Doubling.pow(2, 1_000_000));
        steps = 0;
        long[][] f = factorials(1_000_000, MOD);
        long made = steps;
        System.out.println("500000 of 1000000 modulo the prime: " + choose(f, 1_000_000, 500_000, MOD) + " after "
            + made + " multiplications for the tables");
        long big = 4_000_000_000_000_000_037L;
        steps = 0;
        System.out.println("2 to the 10^18 modulo " + big + ": " + powBig(2, 1_000_000_000_000_000_000L, big)
            + " after " + steps + " rounds");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A product by doubling | doubling | `Doubling.multiply` |
| A power by squaring, in floating point | doubling | `Doubling.pow` |
| First try: one multiplication per unit of the power | new | `ModularExponentiation.powBySteps` |
| Square and multiply, with remainders | new | `ModularExponentiation.pow` |
| A product modulo a large m, by doubling | new | `ModularExponentiation.mulMod` |
| A power modulo a large m | new | `ModularExponentiation.powBig` |
| The number that undoes a, by Fermat | new | `ModularExponentiation.inverse` |
| Factorials and their inverses | new | `ModularExponentiation.factorials` |
| Choosing r of n modulo a prime | new | `ModularExponentiation.choose` |
| Count Good Numbers | new | `ModularExponentiation.goodNumbers` |
| Count Collisions of Monkeys on a Polygon | new | `ModularExponentiation.monkeyCollisions` |
| Double Modular Exponentiation | new | `ModularExponentiation.goodIndices` |
| Super Pow | new | `ModularExponentiation.superPow` |
| Minimum Non-Zero Product of the Array Elements | new | `ModularExponentiation.minNonZeroProduct` |
| Number of Sets of K Non-Overlapping Line Segments | new | `ModularExponentiation.lineSegments` |
| Count Ways to Build Rooms in an Ant Colony | new | `ModularExponentiation.antColony` |


## What it costs

One round per binary digit of the power: 2 to the 1,000,000 took 20 rounds, the same answer as a million steps, and 2 to the 10^18 took 60 rounds. With the nineteen-digit modulus each product becomes a loop of doublings, still 60 rounds. Choosing 500,000 of 1,000,000 modulo the prime needed tables of factorials and inverses, 2,000,030 multiplications, where Pascal's triangle would need hundreds of billions of boxes; after that every choice is three lookups. This works for m below 2^62.


## Where it came from

Squaring and multiplying by the digits of the power is very old: Pingala's rules for metres, around the 2nd century BCE, compute powers of two this way, and Knuth traces the method's history [label: documented] [src: D. E. Knuth, The Art of Computer Programming, volume 2, Seminumerical Algorithms, section 4.6.3].

That a to the power p minus 1 leaves remainder 1 for a prime p is Fermat's little theorem, stated in a letter of 1640 and proved by Euler [label: documented] [src: P. de Fermat, letter to Frenicle de Bessy, 18 October 1640].


## Unlocked

- LC 1922 Count Good Numbers · anchor
- LC 2550 Count Collisions of Monkeys on a Polygon · structure
- LC 2961 Double Modular Exponentiation · structure
- LC 2450 Number of Distinct Binary Strings After Applying Operations · structure
- LC 4039 Sum of Decoded Numbers · structure
- LC 372 Super Pow · constraint
- LC 1916 Count Ways to Build Rooms in an Ant Colony · combo
- LC 1969 Minimum Non-Zero Product of the Array Elements · combo
- LC 1621 Number of Sets of K Non-Overlapping Line Segments · structure
- LC 2818 Apply Operations to Maximize Score · combo
- LC 2930 Number of Strings Which Can Be Rearranged to Contain Substring · structure
- LC 2963 Count the Number of Good Partitions · combo
- LC 3145 Find Products of Elements of Big Array · combo
- LC 3266 Final Array State After K Multiplication Operations II · combo
- LC 3405 Count the Number of Arrays with K Matching Adjacent Elements · combo
- LC 3653 XOR After Range Multiplication Queries I · structure
- LC 3535 Unit Conversion II · combo
- LC 3930 Power Update After K-th Largest Insertion II · combo
- LC 3935 Power Update After K-th Largest Insertion I · combo
- LC 4126 Count Valid K-Distance Strings · combo


## The hook

The party is over and the 300 stewards hand back their badges, numbered 1 to 300, dropping them into a tray of 300 numbered slots in no order at all. One badge never came back. The steward on duty has no second tray and wants every badge in its own slot and the missing number found, touching each badge only a few times. Sorting by comparing would do, but the badges already say where they belong. Can each badge just be sent home?
