<!-- V3 · 2026-12-23 16:03 CST -->
# B-beam-search · Keeping several partial answers

Layer 1 · level 2 · keep or derive: DERIVE

## The pressure

Say the best first token has chance 0.6. Greedy takes it, and then finds only weak continuations. A first token of 0.4 led to a far better whole.

## The block

**Picture.** Carry the best few partial texts side by side. Extend every one by every token, then keep only the best few again.

**Rule.** `score(x1 … xs) = Σi ln q(xi | earlier)`; at each step keep the w highest-scoring extensions of the w texts kept before. w = 1 is greedy.

**Cost.** Per step w calls of the model and a sort of w·V scores.

**Breaks when.** every prefix of the best text must rank among the top w at its step; if one drops out, the text is lost. All kept texts here have the same length.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** By A-sequence-factorisation the sum of the logs is the log of the text's probability, so ranking by the sum ranks by probability. Trying all texts costs V^s for s steps; a beam looks at about w·V per step and can miss the best one. A wider beam looks at more, but it is still a guess: it can even drop the path greedy would have followed.

**Fact** none.

**Story** [label: documented] Freitag and Al-Onaizan noted that a fixed beam keeps weak candidates and can drop good ones, and that widening it slows decoding [src: src-freitag-2017].

## In numbers

First step: A 0.6, B 0.4. After A the best next token has 0.55; after B it has 0.9. Greedy gets 0.6 · 0.55 = 0.33 (drill DR-L1b-012). A beam of 2 keeps B and finds 0.4 · 0.9 = 0.36 (drill DR-L1b-013).

## In code

Uses: none

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/** Keeps the best few partial texts, scored by the sum of ln p, and extends all of them each step. */
public class BeamSearch {
    /** model maps all tokens so far to next-token probabilities. Returns the best of the final width texts. */
    public static int[] beamSearch(Function<int[], double[]> model, int[] prompt, int steps, int width) {
        if (width < 1) {
            throw new IllegalArgumentException("width must be at least 1");
        }
        List<int[]> beam = new ArrayList<>();
        List<Double> score = new ArrayList<>();
        beam.add(prompt.clone());
        score.add(0.0);
        for (int s = 0; s < steps; s++) {
            List<int[]> all = new ArrayList<>();
            List<Double> sums = new ArrayList<>();
            for (int b = 0; b < beam.size(); b++) {
                double[] p = model.apply(beam.get(b));
                for (int t = 0; t < p.length; t++) {
                    int[] longer = Arrays.copyOf(beam.get(b), beam.get(b).length + 1);
                    longer[longer.length - 1] = t;
                    all.add(longer);
                    sums.add(score.get(b) + Math.log(p[t]));
                }
            }
            Integer[] order = new Integer[all.size()];
            for (int i = 0; i < order.length; i++) {
                order[i] = i;
            }
            Arrays.sort(order, (a, b) -> Double.compare(sums.get(b), sums.get(a)));
            beam = new ArrayList<>();
            score = new ArrayList<>();
            for (int r = 0; r < Math.min(width, order.length); r++) {
                beam.add(all.get(order[r]));
                score.add(sums.get(order[r]));
            }
        }
        return beam.get(0);
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

BkBeamSearch: the class against every text listed with its product on seeded tables, width 1 as greedy, full width as the best text, the prefix condition, call counts and the page numbers.
