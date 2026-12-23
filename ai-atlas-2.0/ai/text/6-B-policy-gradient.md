<!-- V1 · 2026-12-23 16:21 CST -->
# B-policy-gradient · Policy gradients

Layer 6 · level 3 · keep or derive: KEEP

## The pressure

Choosing by values, as B-value-function does, needs a max over actions, and a max jumps when two values cross: a tiny change in a value can flip the action. With many or continuous actions the max is itself a search. Sometimes the policy is simpler than the values and can be learned directly.

## The block

**Picture.** A coach who does not price any move. After each game they make the moves of a won game a little more likely and those of a lost game a little less, in proportion to how much was won.

**Rule.** `π(a | s) = softmax(θ[s])[a]` and `∇J ≈ Σ_t γ^t · G_t · ∇ ln π(a_t | s_t)`, where `G_t` is the discounted reward from step t on and `∂ ln π(a | s) / ∂θ[s][b] = 1[b = a] − π(b | s)`. Average over runs, then step uphill: `θ ← θ + η · ∇J`.

**Cost.** One run of length T: T draws and T · m updates; memory k · m knobs. Many runs per step, because one run's estimate is noisy.

**Breaks when.** The returns vary a lot (the estimate is so noisy that progress stalls: B-actor-critic), η is too large, or the policy becomes certain too soon and stops trying other actions.

**Unlocks.** B-actor-critic.

KEEP: the score-function form, reward times the slope of the log-chance.

## Logic, Fact and Story

**Logic** The expected reward is `J = Σ_a π_a · R_a`, a sum over what can happen. Its slope is `Σ_a ∇π_a · R_a = Σ_a π_a · (∇ ln π_a) · R_a`, since `∇π = π · ∇ ln π`. That is again a mean under π, so B-monte-carlo-estimate estimates it from samples without differentiating the world. For B-softmax the slope of `ln π_a` in score b is `1[b = a] − π_b`. In an MDP the same move, run step by step, weights each step by the reward that came after it.

**Fact** none.

**Story** [label: documented] Williams showed in 1992 that his REINFORCE algorithms move the weights, on average, along the slope of expected reward without computing a slope estimate explicitly (F-S2-015). In 1999 Sutton, McAllester, Singh and Mansour proved that such a policy can follow a slope estimated from experience (F-S2-016). [src: src-reinforce-1992, src-policy-gradient-1999]

## In numbers

Two actions paying 2 and 0, chosen half and half: the exact slope in the first score is 0.5 · (2 − 1) = 0.5 (DR-L6b-008). On the machine of B-markov-decision-process, 300 updates of 20 runs each move the class's policy to running when ok and fixing when broken, nearly always.

## In code

Uses: `Softmax`, `GradientDescent`, `MonteCarloEstimate`, `SeededRandomness`

```java
package atlas;

/** A policy with its own knobs: theta[s] are scores, and
 *  softmax(theta[s]) the chances of the actions in s. Learn
 *  them by raising the chance of what paid off. */
public class PolicyGradient {
    public static double[] policy(double[][] theta, int s) {
        return Softmax.softmax(theta[s]);
    }

    static int draw(SeededRandomness rng, double[] dist) {
        double u = rng.nextDouble(), c = 0;
        for (int j = 0; j < dist.length; j++) {
            c += dist[j];
            if (u < c) return j;
        }
        return dist.length - 1;
    }

    /** One run of the given length from start. Returns the
     *  sample slope, flattened as s·m + a: the sum over steps
     *  of gamma^t · (reward from t on) · ∂ ln π(a_t | s_t),
     *  where ∂ ln π(a | s) / ∂ theta[s][b] = 1[b = a] − π_b. */
    public static double[] episode(double[][][] p, double[][] r,
            double[][] theta, double gamma, int start,
            int length, SeededRandomness rng) {
        int m = theta[0].length;
        int[] ss = new int[length], as = new int[length];
        double[] rs = new double[length];
        int s = start;
        for (int t = 0; t < length; t++) {
            ss[t] = s;
            as[t] = draw(rng, policy(theta, s));
            rs[t] = r[s][as[t]];
            s = draw(rng, p[s][as[t]]);
        }
        double[] g = new double[theta.length * m];
        double togo = 0;
        for (int t = length - 1; t >= 0; t--) {
            togo = rs[t] + gamma * togo;
            double w = Math.pow(gamma, t) * togo;
            double[] pr = policy(theta, ss[t]);
            for (int b = 0; b < m; b++) {
                g[ss[t] * m + b] += w * ((b == as[t] ? 1 : 0) - pr[b]);
            }
        }
        return g;
    }

    /** Each update averages the slopes of batch runs and
     *  steps uphill: descent on the negated slope. */
    public static double[][] policyGradient(double[][][] p,
            double[][] r, double gamma, double eta, int updates,
            int batch, int length, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        int k = p.length, m = r[0].length;
        double[] flat = new double[k * m];
        for (int u = 0; u < updates; u++) {
            double[][] theta = unflatten(flat, k, m);
            double[] down = new double[k * m];
            for (int e = 0; e < batch; e++) {
                double[] g = episode(p, r, theta, gamma, start, length, rng);
                for (int i = 0; i < g.length; i++) down[i] -= g[i] / batch;
            }
            flat = GradientDescent.step(flat, down, eta);
        }
        return unflatten(flat, k, m);
    }

    static double[][] unflatten(double[] f, int k, int m) {
        double[][] th = new double[k][m];
        for (int s = 0; s < k; s++)
            System.arraycopy(f, s * m, th[s], 0, m);
        return th;
    }

    /** The expected discounted reward of the policy, by
     *  averaging n seeded runs: {mean, standard error}. */
    public static double[] score(double[][][] p, double[][] r,
            double[][] theta, double gamma, int start,
            int length, int n, long seed) {
        return MonteCarloEstimate.monteCarloEstimate(rng -> {
            double g = 0, w = 1;
            int s = start;
            for (int t = 0; t < length; t++) {
                int a = draw(rng, policy(theta, s));
                g += w * r[s][a];
                w *= gamma;
                s = draw(rng, p[s][a]);
            }
            return g;
        }, seed, n);
    }
}
```

## On the shelf

`torch.distributions.Categorical(logits=theta)`, whose `sample()` picks the action and whose `log_prob(a)` gives the log-chance to multiply by the return.

## Referee

none: cited
