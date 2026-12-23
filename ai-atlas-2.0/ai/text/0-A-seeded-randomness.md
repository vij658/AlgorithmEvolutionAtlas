<!-- V1 · 2026-12-23 14:16 CST -->
# A-seeded-randomness · Seeded randomness

Axiom · family machine · keep or derive: KEEP

## The statement

`java.util.Random` is not a source of chance. It is a fixed formula: a 48-bit number, the state, is multiplied by a constant, a second constant is added, and only the low 48 bits are kept; each output is the top bits of the new state (F-A0-011). The seed sets the first state, so one seed gives one sequence, on every Java machine.

```
state₀ = (seed XOR m) mod 2^48
stateₖ₊₁ = (m · stateₖ + a) mod 2^48
nextInt() = the top 32 bits of the new state
```

The outputs imitate independent uniform draws well enough for simulation. They are not random: two outputs reveal the state, and after that every output can be predicted.

## Why it needs nothing earlier

It is a documented guarantee of the Java platform, a Fact about one library, not a result of mathematics in this book. Every later page that says "seeded run" or "reproducible experiment" stands on it, and every referee uses it.

## The proof or the check

The referee rebuilds the formula from the specification in its own class and compares it with the JDK, bit for bit. What it found:

- For 200 seeds, the first 1000 `nextInt()` and the first 1000 `nextDouble()` agree exactly. With seed 42 the first five ints are −1170105035, 234785527, −1360544799, 205897768, 1325939940, and the first double is 0.7275636800328681, run after run.
- A rebuild with a 32-bit state in place of 48 disagreed on 100 of 100 outputs, so the comparison can fail.
- One million draws of `nextDouble()` have mean 0.5001835735594523. The bound, derived before the run, is six standard deviations of a mean of uniform draws: 6 · √(1/12/n) = 0.001732050807568877. Ten equal bins hold counts within 383 of 100000, under the bound of 1800.
- From two consecutive `nextInt()` outputs only 16 bits of the state are hidden. Trying all 65536 of them left exactly one state, and it predicted the next 100 outputs exactly.

So a seed makes an experiment repeatable, and a seeded sequence must never guard a secret.

## Story

[label: documented] The Java specification of `Random` writes the formula out in full and attributes the method, a linear congruential generator, to Donald Knuth's book on seminumerical algorithms. The same page warns that these objects are not secure for cryptography. [src: src-java11-random]

## The code

```java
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
```

## Referee

`AxSeededRandomness`: compares the rebuilt formula with `java.util.Random` for 200 seeds, shows a broken 32-bit rebuild fails, checks the mean and ten bins of a million draws against six-standard-deviation bounds derived first, and recovers the state from two outputs to predict the next 100.
