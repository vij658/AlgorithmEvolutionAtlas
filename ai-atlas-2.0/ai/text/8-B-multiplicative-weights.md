<!-- V2 · 2026-12-23 16:27 CST -->
# B-multiplicative-weights · Multiplicative weights

Layer 8 · level 5 · keep or derive: DERIVE

## The pressure

With a few experts and losses chosen against you, following the expert with the best record so far can lose every round: on the losses of `foolTheLeader`, over 100 rounds the leader loses 99 while the best expert loses 49.5, a regret of 49.5 (DR-L8-024) that grows in proportion to T.

## The block

**Picture.** A panel of advisers whose votes carry weight. After each round, every adviser's weight is cut in proportion to how badly they did. Nobody is ever dropped, so a lucky streak cannot fool the panel for long.

**Rule.**

- weights after the losses so far: `p_i ∝ exp(−η L_i)`, with `L_i` expert i's total loss; that is the softmax of the scores `−η L_i` (B-softmax)
- with losses in [0, 1] and n experts, expected regret ≤ `ln n / η + η T / 8`
- the best fixed step `η = √(8 ln n / T)` gives regret ≤ `√(T ln n / 2)`

**Cost.** n additions and one softmax per round: `O(n)`.

**Breaks when.** Losses are unbounded, or η is far from tuned: a large η is follow-the-leader again, a tiny η ignores the evidence.

**Unlocks.** none yet in the tree.

## Logic, Fact and Story

**Logic** Track the total weight `W_t = Σ exp(−η L_i)`. One round multiplies it by the expected value of `exp(−η ℓ)` under p; Hoeffding's lemma bounds that by `exp(−η E[ℓ] + η²/8)`. Over T rounds, `ln W_T ≤ ln n − η (learner's loss) + η² T / 8`. And `W_T` is at least the best expert's own weight `exp(−η L_best)`. Put the two together and divide by η. Balancing the two terms gives the tuned η. The bound is the same shape as B-online-learning-regret, and only `ln n` of the number of experts enters.

**Fact** F-S2-046 (as of 2026-12-23): Arora, Hazan and Kale wrote in 2012 that many fields keep a distribution over choices and scale the weights by a multiplicative rule, and gave one meta-algorithm covering them.

**Story** [label: independent] The rule was found again and again, in game theory, in machine learning and in fast algorithms for linear programs, before Arora, Hazan and Kale wrote it up in 2012 as a single meta-algorithm. Its first users are not named in the part of the survey read. [src: src-mwu-survey-2012]

## In numbers

For 10 experts over 1000 rounds the tuned step is 0.136 (DR-L8-022) and regret is at most 33.9 (DR-L8-023), about 0.034 a round. On the fooling losses where the leader's regret is 49.5 (DR-L8-024), the program's weighted panel has a regret near 3.

## In code

`weights` is one softmax; `multiplicativeWeights` and `followTheLeader` play the same losses so the two can be compared.

Uses: `Softmax`

```java
package atlas;

/** Weigh every expert; shrink each weight by its loss. */
public class MultiplicativeWeights {
    /** The weights after the losses so far: proportional to
     *  exp(-eta·total loss), which is the softmax of the
     *  scores -eta·total. */
    public static double[] weights(double[] totals, double eta) {
        double[] s = new double[totals.length];
        for (int i = 0; i < s.length; i++) {
            s[i] = -eta * totals[i];
        }
        return Softmax.softmax(s);
    }

    /** loss[t][i] in [0, 1] is expert i's loss in round t.
     *  Returns {the learner's expected total loss, the best
     *  expert's total, the regret}. */
    public static double[] multiplicativeWeights(
            double[][] loss, double eta) {
        int n = loss[0].length;
        double[] totals = new double[n];
        double learner = 0;
        for (double[] round : loss) {
            double[] p = weights(totals, eta);
            for (int i = 0; i < n; i++) {
                learner += p[i] * round[i];
                totals[i] += round[i];
            }
        }
        double best = Double.POSITIVE_INFINITY;
        for (double v : totals) {
            best = Math.min(best, v);
        }
        return new double[] {learner, best, learner - best};
    }

    /** Follow the leader: all weight on the expert with the
     *  least loss so far (the first one on a tie). The same
     *  output shape. */
    public static double[] followTheLeader(double[][] loss) {
        int n = loss[0].length;
        double[] totals = new double[n];
        double learner = 0;
        for (double[] round : loss) {
            int lead = 0;
            for (int i = 1; i < n; i++) {
                if (totals[i] < totals[lead]) {
                    lead = i;
                }
            }
            learner += round[lead];
            for (int i = 0; i < n; i++) {
                totals[i] += round[i];
            }
        }
        double best = Double.POSITIVE_INFINITY;
        for (double v : totals) {
            best = Math.min(best, v);
        }
        return new double[] {learner, best, learner - best};
    }

    /** Losses that fool the leader with two experts: a half
     *  loss to expert 1 first, then losses that always hit the
     *  current leader. */
    public static double[][] foolTheLeader(int rounds) {
        double[][] loss = new double[rounds][];
        loss[0] = new double[] {0, 0.5};
        for (int t = 1; t < rounds; t++) {
            loss[t] = t % 2 == 1
                    ? new double[] {1, 0} : new double[] {0, 1};
        }
        return loss;
    }

    /** The best fixed eta for T rounds and n experts,
     *  sqrt(8·ln n / T), and its guarantee sqrt(T·ln n / 2). */
    public static double[] tuned(int n, int rounds) {
        double ln = Math.log(n);
        return new double[] {
            Math.sqrt(8 * ln / rounds), Math.sqrt(rounds * ln / 2)};
    }
}
```

## On the shelf

PyTorch: `torch.nn.functional.softmax` of the negative total losses times η gives the weights; there is no optimiser of this name.

## Referee

none: cited
