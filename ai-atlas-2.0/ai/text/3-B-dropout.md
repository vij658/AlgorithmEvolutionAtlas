<!-- V2 · 2026-12-23 16:10 CST -->
# B-dropout · Dropout

Layer 3 · level 7 · keep or derive: DERIVE

## The pressure

A wide B-mlp has far more knobs than training rows, and B-overfitting-regularisation showed what follows: the error on training rows falls while the error on held-out rows rises. Units learn to lean on particular partners, and together they memorise.

## The block

**Picture.** A team that never knows who will turn up. Every practice, a random half stays home, so nobody can rely on one teammate always being there, and each learns to be useful alone.

**Rule.** While training, for each unit output h of a bent layer:

- with chance p: `h̃ = 0`
- with chance 1 − p: `h̃ = h / (1 − p)`

At test time, `h̃ = h`: the full network, unchanged.

**Cost.** One random number per unit per step while training; nothing at test time.

**Breaks when.** p is so large that too few units survive to carry the signal, so the training error stays high; or the random numbers are not seeded, so a run cannot be repeated (A-seeded-randomness). Both can be tested: sweep p and watch the training error; run twice with one seed and compare.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Derive it from the needs. Each unit's mean over its two outcomes is `p · 0 + (1 − p) · h / (1 − p) = h`, so by A-expectation-linear the next layer's sum `Σ W_ij h̃_j` has the same mean as without dropout. That is why test time can use the full network with no change. Each training step uses one random thinned network; with n units there are `2ⁿ` of them sharing one set of knobs, and training them all at once is a cheap stand-in for averaging many models. Like the cures of B-overfitting-regularisation, it trades a worse fit on training rows for a better one on held-out rows, and held-out rows choose p.

**Fact** F-S1-088 (as of 2026-12-23): the 2014 paper below.

**Story** [label: documented] Srivastava, Hinton, Krizhevsky, Sutskever and Salakhutdinov set out dropout in 2014: drop units at random while training, which samples many thinned networks, then at test time let one full network with smaller weights stand in for their average (F-S1-088). They scaled the weights down at test time; this page scales the kept units up while training instead, which gives the same means. [src: src-dropout-2014]

## In numbers

A unit of value 3 with `p = 0.5` gives 0 or `3 / 0.5 = 6` (DR-L3b-028), and its mean over the two outcomes is 3 (DR-L3b-029), its value at test time. A layer of 100 units has `2¹⁰⁰ ≈ 1.27 × 10³⁰` thinned networks (DR-L3b-030).

## In code

`dropout` drops and scales, `meanOverMasks` computes the exact mean of each unit, `forward` is a network with dropout after every bent layer, and `atTest` is the full network.

Uses: `ExpectationLinear`, `SeededRandomness`, `LinearLayer`, `ActivationFunctions`, `Mlp`

```java
package atlas;

/** Silence units at random while training; scale the rest up. */
public class Dropout {
    /** Training: each unit is kept with chance 1 − p and then
     *  divided by 1 − p; dropped units give 0. Test: no change. */
    public static double[] dropout(double[] h, double p,
            SeededRandomness r, boolean training) {
        double[] out = h.clone();
        if (!training || p == 0) {
            return out;
        }
        for (int i = 0; i < h.length; i++) {
            out[i] = r.nextDouble() < p ? 0 : h[i] / (1 - p);
        }
        return out;
    }

    /** The exact mean of each unit over the two outcomes,
     *  dropped (chance p) and kept and scaled (chance 1 − p). */
    public static double[] meanOverMasks(double[] h, double p) {
        double[] out = new double[h.length];
        double[][] chance = {{p, 1 - p}};
        for (int i = 0; i < h.length; i++) {
            double[][] value = {{0, h[i] / (1 - p)}};
            out[i] = ExpectationLinear.mean(chance, value);
        }
        return out;
    }

    /** A network of B-mlp with dropout on the output of every
     *  bent layer. */
    public static double[] forward(String kind, double[][][] w,
            double[][] b, double[] x, double p,
            SeededRandomness r, boolean training) {
        double[] h = x;
        for (int k = 0; k < w.length; k++) {
            double[] z = LinearLayer.linearLayer(w[k], b[k], h);
            if (k == w.length - 1) {
                return z;
            }
            for (int i = 0; i < z.length; i++) {
                z[i] = ActivationFunctions.apply(kind, z[i]);
            }
            h = dropout(z, p, r, training);
        }
        return h;
    }

    /** At test time the full network: B-mlp unchanged. */
    public static double[] atTest(String kind, double[][][] w,
            double[][] b, double[] x) {
        return Mlp.mlp(kind, w, b, x);
    }
}
```

## On the shelf

PyTorch: `torch.nn.Dropout`; `model.train()` and `model.eval()` switch between the two behaviours.

## Referee

`BkDropout`: test time changes nothing; each training output is 0 or h / (1 − p) as a replayed draw says; seeded counts match p and keep each mean at h; over all 2ⁿ masks the next sum keeps its mean exactly, which dropping without scaling breaks; the network with and without dropout; the worked numbers.
