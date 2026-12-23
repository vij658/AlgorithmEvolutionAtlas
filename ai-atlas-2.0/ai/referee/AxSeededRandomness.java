// V1 · 2026-12-23 14:16 CST
import atlas.SeededRandomness;

import java.util.Random;

/*
 * Referee for A-seeded-randomness. Two models built apart: the JDK's java.util.Random and atlas.SeededRandomness,
 * written from the formula in the specification. Exact comparisons on ints and on the bits of doubles.
 * Checked:
 *  1. For 200 seeds, the first 1000 nextInt() and the first 1000 nextDouble() agree bit for bit.
 *  2. The same seed twice gives the same sequence; seeds 1 and 2 give different first values.
 *  3. A broken rebuild (a 32-bit state in place of 48 bits) disagrees with the JDK (the check can fail).
 *  4. Uniform-looking: the mean of 1000000 nextDouble() lies within 6 standard deviations of 1/2, where the
 *     standard deviation is sqrt(1/12 / n) (derived before the run); each of 10 equal bins holds a count within
 *     6 standard deviations of n/10, sd = sqrt(n * 0.1 * 0.9).
 *  5. Not truly random: from two consecutive nextInt() outputs, trying the 2^16 hidden low bits recovers the
 *     state, and the next 100 outputs are then predicted exactly.
 */
public class AxSeededRandomness {
    static int checks = 0;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-seeded-randomness " + what);
            System.exit(1);
        }
    }

    static final long M = 0x5DEECE66DL, A = 0xBL, MASK = (1L << 48) - 1;

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        // 1
        Random seeds = new Random(12345L);
        for (int s = 0; s < 200; s++) {
            long seed = seeds.nextLong();
            Random jdk = new Random(seed);
            SeededRandomness ours = new SeededRandomness(seed);
            boolean same = true;
            for (int i = 0; i < 1000; i++) {
                same &= jdk.nextInt() == ours.nextInt();
            }
            for (int i = 0; i < 1000; i++) {
                same &= Double.doubleToLongBits(jdk.nextDouble()) == Double.doubleToLongBits(ours.nextDouble());
            }
            ok(same, "the rebuilt formula and java.util.Random differ for seed " + seed);
        }
        // 2
        int[] a = SeededRandomness.seededRandomness(42L, 5), b = SeededRandomness.seededRandomness(42L, 5);
        ok(java.util.Arrays.equals(a, b), "seed 42 twice gave two sequences");
        ok(SeededRandomness.seededRandomness(1L, 1)[0] != SeededRandomness.seededRandomness(2L, 1)[0], "seeds 1 and 2 agree");
        // 3
        Random jdk42 = new Random(42L);
        long s32 = (42L ^ M) & 0xFFFFFFFFL;
        int differ = 0;
        for (int i = 0; i < 100; i++) {
            s32 = (s32 * M + A) & 0xFFFFFFFFL;
            if ((int) s32 != jdk42.nextInt()) {
                differ++;
            }
        }
        ok(differ > 0, "the broken 32-bit rebuild matched, so check 1 could not fail");
        // 4
        int n = 1000000;
        Random u = new Random(2026L);
        double sum = 0;
        long[] bins = new long[10];
        for (int i = 0; i < n; i++) {
            double x = u.nextDouble();
            sum += x;
            bins[(int) (x * 10)]++;
        }
        double mean = sum / n, sdMean = Math.sqrt(1.0 / 12 / n);
        ok(Math.abs(mean - 0.5) <= 6 * sdMean, "the mean is " + mean);
        double sdBin = Math.sqrt(n * 0.1 * 0.9);
        long worst = 0;
        for (long c : bins) {
            ok(Math.abs(c - n / 10.0) <= 6 * sdBin, "a bin holds " + c);
            worst = Math.max(worst, Math.abs(c - n / 10));
        }
        // 5
        Random victim = new Random(987654321L);
        int o1 = victim.nextInt(), o2 = victim.nextInt();
        long found = -1;
        int candidates = 0;
        for (long low = 0; low < (1L << 16); low++) {
            long st = (((long) o1 & 0xFFFFFFFFL) << 16) | low;
            long nx = (st * M + A) & MASK;
            if ((int) (nx >>> 16) == o2) {
                found = nx;
                candidates++;
            }
        }
        ok(candidates == 1, "recovering the state gave " + candidates + " candidates, not 1");
        long st = found;
        boolean predicted = true;
        for (int i = 0; i < 100; i++) {
            st = (st * M + A) & MASK;
            predicted &= (int) (st >>> 16) == victim.nextInt();
        }
        ok(predicted, "the recovered state did not predict the next 100 outputs");

        System.out.println("OK A-seeded-randomness checks=" + checks);
        if (show) {
            System.out.println("seed 42, first five nextInt(): " + java.util.Arrays.toString(a));
            System.out.println("seed 42, first nextDouble(): " + new Random(42L).nextDouble());
            System.out.println("broken 32-bit rebuild differs in " + differ + " of 100");
            System.out.println("mean of 1e6 draws = " + mean + "  sd of the mean = " + sdMean + "  six sd = " + 6 * sdMean);
            System.out.println("bins " + java.util.Arrays.toString(bins) + "  worst gap from 100000 = " + worst + "  six sd = " + 6 * sdBin);
            System.out.println("state recovered from 2 outputs in 65536 tries; candidates=" + candidates + "; next 100 predicted=" + predicted);
        }
    }
}
