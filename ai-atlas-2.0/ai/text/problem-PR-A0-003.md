<!-- V1 · 2026-12-23 15:45 CST -->
# PR-A0-003 · Softmax and shifted scores

## The ask

Show that adding one number to every score leaves softmax unchanged. Use it to compute softmax of the scores 1002, 1001 and 1000, where the plain formula overflows, and give the log of the sum of exponentials on the way.

## The walk

- B-softmax: q_i = exp(s_i) / Σ_j exp(s_j).
- B-log-sum-exp: ln Σ exp(s_j) = m + ln Σ exp(s_j − m), with m the largest score.

## The answer

Add c to every score. Each exponential gains the factor exp(c): exp(s_i + c) = exp(c) · exp(s_i). The same factor stands in every term of the sum below, so it cancels:

q_i = exp(c) · exp(s_i) / (exp(c) · Σ_j exp(s_j)) = exp(s_i) / Σ_j exp(s_j).

Softmax sees only the gaps between the scores, never their level. So subtract the largest score first. The scores 1002, 1001 and 1000 become 0, −1 and −2, every exponential is at most 1, and the probabilities are about 0.665, 0.245 and 0.090 (DR-P2-078, DR-P2-079, DR-P2-080). They are the probabilities of the scores 2, 1 and 0 (DR-A0-004), as the gaps are the same.

Done the plain way, exp(1002) is past the largest double. In Java that gives infinity with no error (F-A0-010), and infinity over infinity is not a number: the plain formula fails without a word. The same shift gives the log of the sum: 1002 + ln(1 + e⁻¹ + e⁻²), about 1002.408 (DR-P2-081), while the plain form returns infinity. Softmax is then exp(s_i − 1002.408) for each score, which is how B-softmax computes it.

The shift is also why a classifier's scores can drift up or down together during training without changing a single prediction: only differences between scores matter.

```java
import atlas.*;
import java.util.Arrays;

/** PR-A0-003: the same probabilities from scores 1000 apart. */
public class ShiftedScores {
    public static void main(String[] args) {
        double[] small = {2, 1, 0};
        double[] large = {1002, 1001, 1000};
        System.out.println("softmax of 2, 1, 0:          "
                + Arrays.toString(Softmax.softmax(small)));
        System.out.println("softmax of 1002, 1001, 1000: "
                + Arrays.toString(Softmax.softmax(large)));
        System.out.println("log-sum-exp, shifted: "
                + LogSumExp.logSumExp(large));
        System.out.println("log-sum-exp, plain:   "
                + LogSumExp.naive(large));
    }
}
```

Uses: `Softmax`, `LogSumExp`.
