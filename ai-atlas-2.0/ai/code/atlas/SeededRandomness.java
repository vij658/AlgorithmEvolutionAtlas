// V1 · 2026-12-23 14:16 CST
package atlas;

/** A-seeded-randomness: java.util.Random rebuilt from its specified formula, so one seed gives one sequence. */
public class SeededRandomness {
    static final long MULTIPLIER = 0x5DEECE66DL;
    static final long ADDEND = 0xBL;
    static final long MASK = (1L << 48) - 1;

    private long state;

    public SeededRandomness(long seed) {
        state = (seed ^ MULTIPLIER) & MASK;
    }

    /** One step of the 48-bit linear congruential formula; the top BITS bits of the new state. */
    public int next(int bits) {
        state = (state * MULTIPLIER + ADDEND) & MASK;
        return (int) (state >>> (48 - bits));
    }

    public int nextInt() {
        return next(32);
    }

    /** A double in [0, 1) from 53 random bits, as the specification builds it. */
    public double nextDouble() {
        return (((long) next(26) << 27) + next(27)) * 0x1.0p-53;
    }

    /** The first n values of nextInt() for a seed: the same on every Java machine. */
    public static int[] seededRandomness(long seed, int n) {
        SeededRandomness r = new SeededRandomness(seed);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = r.nextInt();
        }
        return out;
    }
}
