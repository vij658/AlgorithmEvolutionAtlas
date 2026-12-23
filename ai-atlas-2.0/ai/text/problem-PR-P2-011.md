<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-011 · The shares are the best guess, and KL measures the rest

## The ask

Ten outcomes fell 6, 3 and 1 times into three classes. Show that the chances which make these data most probable are the shares 0.6, 0.3 and 0.1. Score a guess q = (0.5, 0.3, 0.2) by its average surprise, and split that surprise into the entropy of the shares and a KL divergence.

## The walk

- B-maximum-likelihood: the chances count_k / n maximise the likelihood, and the average −ln of the data's chance is a cross-entropy.
- B-cross-entropy: H(p, q) = −Σ p ln q.
- B-kl-divergence: KL(p ‖ q) = Σ p ln(p/q), which is 0 only when q = p.

## The answer

The average surprise of the ten outcomes under any guess q is −(6 ln q₁ + 3 ln q₂ + 1 ln q₃) / 10. That is the cross-entropy between the shares p = (0.6, 0.3, 0.1) and q, about 0.938 nats for the q given (DR-P2-075, DR-P2-077).

It splits as H(p, q) = H(p) + KL(p ‖ q). The entropy of the shares is about 0.898 nats (DR-P2-074) and does not depend on q. The KL divergence is about 0.040 (DR-P2-076). Since KL is never negative and is 0 only at q = p, the smallest average surprise, and so the largest likelihood, is at q = p: the shares are the maximum-likelihood chances.

This is why a classifier trained by cross-entropy is a maximum-likelihood fit: minimising the cross-entropy over the guesses is minimising the KL divergence from the data's own shares, because the entropy part is fixed by the data.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-011: ten outcomes, the chances that explain them best. */
public class SharesAreTheBestGuess {
    public static void main(String[] args) {
        int[] counts = {6, 3, 1};
        double[] p = MaximumLikelihood.maximumLikelihood(counts);
        double[] q = {0.5, 0.3, 0.2};
        System.out.println("shares " + Arrays.toString(p));
        System.out.println("surprise under the shares "
                + MaximumLikelihood.averageNegLogLikelihood(counts, p));
        System.out.println("surprise under q "
                + MaximumLikelihood.averageNegLogLikelihood(counts, q));
        System.out.println("cross-entropy " + CrossEntropy.between(p, q)
                + " = entropy plus KL " + CrossEntropy.entropyPlusKl(p, q));
        System.out.println("KL(p || q) " + KlDivergence.klDivergence(p, q));
    }
}
```

Uses: `MaximumLikelihood`, `CrossEntropy`, `KlDivergence`.
