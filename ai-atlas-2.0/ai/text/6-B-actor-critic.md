<!-- V1 · 2026-12-23 16:21 CST -->
# B-actor-critic · Actor-critic

Layer 6 · level 5 · keep or derive: DERIVE

## The pressure

B-policy-gradient multiplies each slope by a raw return, which swings widely from run to run even when the policy is fixed. With two actions paying 2 and 0 at even odds, the one-sample slope has variance 0.25 around its mean of 0.5: as large as the signal squared.

## The block

**Picture.** A player (the actor) and a commentator (the critic). After each move the commentator says whether it went better or worse than expected; the player leans toward moves that beat the expectation.

**Rule.** Each step: draw a from `softmax(θ[s])`; observe r, s2; `δ = r + γ · v[s2] − v[s]`; critic `v[s] ← v[s] + α_v · δ`; actor `θ[s][b] ← θ[s][b] + α_π · δ · (1[b = a] − π_b)`.

**Cost.** Per step: one draw, m actor updates and one critic update; memory k · m + k. No need to wait for the end of a run.

**Breaks when.** The critic is badly wrong (the actor follows a biased signal), the two step sizes fight (the critic must learn faster than the actor changes), or exploration dies early.

**Unlocks.** none in this lane.

DERIVE: the policy gradient with a baseline, and the baseline learned by temporal difference.

## Logic, Fact and Story

**Logic** Derivation. Subtracting any b that does not depend on the action leaves the mean slope unchanged, because `Σ_a π_a · ∇ ln π_a · b = b · ∇ Σ_a π_a = b · ∇1 = 0`. Choosing b = v[s] keeps the mean and cuts the spread: only how much better than usual counts. The return after the step is estimated by `r + γ · v[s2]` as in B-temporal-difference, so `G − v[s]` becomes δ, and the actor's step is the step of B-policy-gradient with δ in place of G.

**Fact** none.

**Story** [label: documented] Barto, Sutton and Anderson in 1983 paired an element that searches for actions with an adaptive critic that judges them, and tested the pair on balancing a pole (F-S2-017). [src: src-actor-critic-1983]

## In numbers

Actions paying 2 and 0 at even odds: the one-sample slope has variance 0.25 (DR-L6b-009). Subtracting the mean reward 1 turns the rewards into 1 and −1, and the variance falls to 0 (DR-L6b-010) while the mean slope stays 0.5. On the machine of B-markov-decision-process, 200000 steps make the class's actor run when ok and fix when broken.

## In code

Uses: `PolicyGradient`, `TemporalDifference`, `SeededRandomness`

```java
package atlas;

/** The policy (the actor) learns from the surprise of a
 *  learned value (the critic) instead of a whole return. */
public class ActorCritic {
    /** One run of the given steps from start. Each step: act
     *  from softmax(theta[s]); the critic's surprise is
     *  delta = reward + gamma · v[s2] − v[s]; the critic
     *  moves v[s] by aV · delta, and the actor moves
     *  theta[s][b] by aPi · delta · (1[b = a] − π_b).
     *  Returns {theta row by row..., then v}. */
    public static double[][] actorCritic(double[][][] p,
            double[][] r, double gamma, double aV, double aPi,
            int steps, int start, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        int k = p.length, m = r[0].length;
        double[][] theta = new double[k][m];
        double[] v = new double[k];
        int s = start;
        for (int t = 0; t < steps; t++) {
            double[] pr = PolicyGradient.policy(theta, s);
            int a = TemporalDifference.next(rng, pr);
            int s2 = TemporalDifference.next(rng, p[s][a]);
            double delta = TemporalDifference.update(
                    v, s, r[s][a], s2, gamma, aV);
            for (int b = 0; b < m; b++) {
                theta[s][b] += aPi * delta * ((b == a ? 1 : 0) - pr[b]);
            }
            s = s2;
        }
        double[][] out = new double[k + 1][];
        for (int i = 0; i < k; i++) out[i] = theta[i];
        out[k] = v;
        return out;
    }
}
```

## On the shelf

Two `torch.nn.Module` networks, one for the scores (sampled with `torch.distributions.Categorical`) and one for the value.

## Referee

none: cited
