---
stop: parity-of-number
title: Parity of number
class: ParityOfNumber
builds_on: xor-cancels-itself one-pass-over-the-row count-set-bits-kernighan accumulator
ideas: I-A0806 I-A0817 I-A0816
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The altimeter radios its readings to the yard as 32-bit words, and the radio adds one check bit so that every word goes out with an even number of ones. A burst of noise that flips one bit makes the count odd, and the yard asks for that word again. A day's log is a million words, and the yard's old receiver checks each one. The office then asks for more: whether a whole stretch of the log, xored together, has an even count of ones, for a thousand stretches at a time. And the stocktake clerk has a list of tile numbers from 0 to n with one number missing, and wants it found without sorting or a table.


## In hand

From stop 80 (count set bits, Kernighan) counting the ones of a word by dropping its lowest one bit with x and (x minus 1), once per one bit. From stop 60 (xor cancels itself) that a number xored with itself is zero, so pairs vanish, and prefix xors that give the xor of any stretch from two lookups. From stop 7 (the running total) whether a number is even.


## First try

Count the ones in each word, dropping the lowest one bit each round, and call the word odd when the count is odd. For a stretch of words, read each word in it and combine the answers.


## The wall

The million words cost 15,998,895 rounds of dropping a bit, about 16 a word, all to learn a single bit per word. A thousand stretches of up to 100,001 words cost 95,330,644 words reread. The counting works out the whole count of ones, when only whether it is odd was asked.


## The turn

Keep only what was asked. Xor adds bits with no carry, so the xor of two bits is 1 exactly when their sum is odd. Fold the word in half onto itself: x xor (x shifted right by 16) leaves in the low 16 bits the pairwise sums, without carry, of the two halves, and so the same parity. Fold again by 8, 4, 2 and 1, and the lowest bit is the parity of all 32, in five steps whatever the word. The same fact makes parities combine without the numbers: the parity of a xor b is the parity of a xor the parity of b. So the parity of a stretch is the parity of its xor, which two prefix xors give at once. The missing tile is the same cancelling: xor every place from 0 to n with every value, and every number present meets itself and vanishes.


## The tool

```java
public class ParityOfNumber {
    public static long steps;                            // operations on whole words, to count the work

    // The radio log: n seeded 32-bit words.
    public static int[] words(int n, long seed) {
        int[] w = new int[n];
        for (int i = 0; i < n; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            w[i] = (int) (seed >>> 32);
        }
        return w;
    }

    // First try: count the ones, as at stop 80, and ask whether the count is odd.
    public static int parityByCounting(int x) {
        return CountSetBitsKernighan.count(x) & 1;
    }

    // The turn: only whether the count is odd matters, and xor adds bits without carrying, keeping exactly
    // that. Fold the word in half onto itself with xor: the low half now holds the parity of the whole.
    // Fold again and again, 16, 8, 4, 2, 1, and the last bit is the parity of all 32.
    public static int parity(int x) {
        steps += 5;
        x ^= x >>> 16;
        x ^= x >>> 8;
        x ^= x >>> 4;
        x ^= x >>> 2;
        x ^= x >>> 1;
        return x & 1;
    }

    // Parities combine without the numbers: the parity of a xor b is the parity of a xor the parity of b.
    // So the parity of every stretch of the log comes from prefix xors, as at stop 60.
    public static int stretchParity(int[] prefix, int from, int to) {
        return parity(XorCancelsItself.rangeXor(prefix, from, to));
    }

    // The lowest one bit of x by itself, and x with it dropped.
    public static int lowestOneBit(int x) {
        return x & -x;
    }

    public static int dropLowestOneBit(int x) {
        return x & (x - 1);
    }

    // Missing Number: xor every place 0 .. n and every value; each number present cancels with its place.
    public static int missingNumber(int[] nums) {
        int x = nums.length;
        for (int i = 0; i < nums.length; i++) x ^= i ^ nums[i];
        return x;
    }

    // Decode XORed Permutation: n is odd and the list is 1 .. n in some order. The xor of all of 1 .. n,
    // with the xor of every second encoded link from the second, leaves the first number.
    public static int[] decode(int[] encoded) {
        int n = encoded.length + 1, all = 0, tail = 0;
        for (int v = 1; v <= n; v++) all ^= v;
        for (int i = 1; i < encoded.length; i += 2) tail ^= encoded[i];
        int[] perm = new int[n];
        perm[0] = all ^ tail;
        for (int i = 0; i < encoded.length; i++) perm[i + 1] = perm[i] ^ encoded[i];
        return perm;
    }

    // Alice and Bob Playing Flower Game: the first player wins when the total is odd, which needs one odd
    // and one even part.
    public static long flowerGame(int n, int m) {
        long evenN = 0, evenM = 0;
        for (int x = 1; x <= n; x++) if (Accumulator.isEven(x)) evenN++;
        for (int y = 1; y <= m; y++) if (Accumulator.isEven(y)) evenM++;
        return (n - evenN) * evenM + evenN * (m - evenM);
    }

    // Construct the Minimum Bitwise Array II: the smallest a with a | (a + 1) == p. Adding one turns the
    // trailing ones of a to zero, so a must end in ones; clear the highest of p's trailing ones.
    public static int[] minBitwiseArray(int[] nums) {
        int[] out = new int[nums.length];
        for (int i = 0; i < nums.length; i++) {
            int p = nums[i];
            out[i] = (p & 1) == 0 ? -1 : p - lowestOneBit(p + 1) / 2;
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert missingNumber(new int[] {3, 0, 1}) == 2 && missingNumber(new int[] {0, 1}) == 2;
        assert missingNumber(new int[] {9, 6, 4, 2, 3, 5, 7, 0, 1}) == 8;
        assert java.util.Arrays.equals(decode(new int[] {3, 1}), new int[] {1, 2, 3});
        assert java.util.Arrays.equals(decode(new int[] {6, 5, 4, 6}), new int[] {2, 4, 1, 5, 3});
        assert flowerGame(3, 2) == 3 && flowerGame(1, 1) == 0;
        assert java.util.Arrays.equals(minBitwiseArray(new int[] {2, 3, 5, 7}), new int[] {-1, 1, 4, 3});
        assert java.util.Arrays.equals(minBitwiseArray(new int[] {11, 13, 31}), new int[] {9, 12, 15});
        assert lowestOneBit(12) == 4 && dropLowestOneBit(12) == 8 && lowestOneBit(0) == 0;
        int[] w = words(2000, 9);
        int[] prefix = XorCancelsItself.prefixXors(w);
        for (int i = 0; i < w.length; i++) {
            assert parity(w[i]) == parityByCounting(w[i]) && parity(w[i]) == (Integer.bitCount(w[i]) & 1);
            assert (CountSetBitsKernighan.countByShifting(w[i]) & 1) == parity(w[i]);
            int j = (i * 7 + 3) % w.length, a = Math.min(i, j), b = Math.max(i, j);
            int direct = 0;
            for (int k = a; k <= b; k++) direct ^= parity(w[k]);
            assert stretchParity(prefix, a, b) == direct;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] w = words(1_000_000, 257);
        CountSetBitsKernighan.rounds = 0;
        int odd = 0;
        for (int x : w) odd += parityByCounting(x);
        System.out.println("a million words: " + odd + " with odd parity, " + CountSetBitsKernighan.rounds + " rounds of dropping a bit");
        steps = 0; odd = 0;
        for (int x : w) odd += parity(x);
        System.out.println("by folding: " + odd + " odd, " + steps + " xor steps");
        int[] prefix = XorCancelsItself.prefixXors(w);
        long naive = 0, fast = 0;
        for (int q = 0; q < 1000; q++) {
            int a = q * 997 % 1_000_000, b = Math.min(999_999, a + 100_000);
            naive += b - a + 1;
            fast += 1;
            stretchParity(prefix, a, b);
        }
        System.out.println("1000 stretches of up to 100001 words: " + naive + " words by rereading, " + fast + " prefix lookups");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The seeded radio log | new | `ParityOfNumber.words` |
| Ones counted by dropping the lowest bit | count-set-bits-kernighan | `CountSetBitsKernighan.count` |
| Ones counted by shifting, to check against | count-set-bits-kernighan | `CountSetBitsKernighan.countByShifting` |
| First try: parity from the count | new | `ParityOfNumber.parityByCounting` |
| Parity by folding the word with xor | new | `ParityOfNumber.parity` |
| Prefix xors of the log | xor-cancels-itself | `XorCancelsItself.prefixXors` |
| The xor of a stretch from two prefixes | xor-cancels-itself | `XorCancelsItself.rangeXor` |
| The parity of a stretch | new | `ParityOfNumber.stretchParity` |
| The lowest one bit, by x and minus x | new | `ParityOfNumber.lowestOneBit` |
| Dropping the lowest one bit | new | `ParityOfNumber.dropLowestOneBit` |
| Missing Number | new | `ParityOfNumber.missingNumber` |
| Decode XORed Permutation | new | `ParityOfNumber.decode` |
| Whether a number is even | accumulator | `Accumulator.isEven` |
| Alice and Bob Playing Flower Game | new | `ParityOfNumber.flowerGame` |
| Construct the Minimum Bitwise Array II | new | `ParityOfNumber.minBitwiseArray` |


## What it costs

Folding takes five xor steps a word, 5,000,000 for the log, and finds the same 499,973 odd words. A stretch's parity takes two prefix lookups and one fold, after one pass to build the prefixes, so the thousand stretches take a thousand lookups instead of 95 million reads.


## Where it came from

A parity bit to catch a single flipped bit goes back to early telegraph and computer memory practice, and Hamming built his error-correcting codes on parities of chosen bits [label: documented] [src: R. W. Hamming, Error detecting and error correcting codes, Bell System Technical Journal 29(2), 1950]. Folding a word onto itself with xor is folklore of bit-twiddling collections [label: folklore].


## Unlocked

- LC 268 Missing Number · anchor
- LC 1734 Decode XORed Permutation · structure
- LC 3021 Alice and Bob Playing Flower Game · structure
- LC 1506 Find Root of N-Ary Tree · structure
- LC 3875 Construct Uniform Parity Array I · structure
- LC 3315 Construct the Minimum Bitwise Array II · constraint
- LC 3215 Count Triplets with Even XOR Set Bits II · combo
- LC 3247 Number of Subsequences with Odd Sum · combo


## The hook

The yard now has 14 lorries and 14 depots, each with a radio code, and every lorry must be paired with one depot. The interference on a pair grows with the xor of their codes, and the yard wants the pairing with the least total interference. Trying every pairing means 14 factorial, more than 87 billion. At stop 233 the stewards were sent to stalls with a box for each set of stalls already taken. Does the same table work when the cost of a pair is a xor?
