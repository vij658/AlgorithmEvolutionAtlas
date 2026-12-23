<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-006 · Which weights does the absolute-value penalty switch off?

## The ask

Three features pull their weights toward 2, 0.3 and −0.1: the data loss is Σ (w_j − a_j)²/2 with a = (2, 0.3, −0.1). Add λ = 0.5 times Σ|w_j| and walk with step 0.1. Then add λ = 0.5 times Σ w_j²/2 instead. Which weights end at exactly zero, and what do the large ones pay?

## The walk

- B-l1-sparsity: a plain step on the data loss, then every weight pulled toward 0 by η λ and stopped at 0. Its answer for one weight is sign(a) · max(|a| − λ, 0).
- B-weight-decay: the squared penalty adds λ w to the slope; for one weight the walk rests at a / (1 + λ).

## The answer

Under the absolute-value penalty:

- the strong pull 2 keeps 2 − 0.5 = 1.5 (DR-P2-042);
- the pull 0.3 is weaker than λ, so its weight is exactly 0 (DR-P2-043);
- the pull −0.1 also ends at exactly 0 (DR-P2-044).

Under the squared penalty every weight keeps two thirds of its pull: 1.333 (DR-P2-045), 0.2 (DR-P2-046) and −0.067 (DR-P2-047). None is zero, so all three features stay in the model.

Why exact zeros: in each step the plain step moves a weight near 0 by η (w − a), and then the pull of η λ = 0.05 (DR-P2-048) is applied. For the weight with a = 0.3, starting at 0, the plain step gives 0.03, which is less than 0.05, so the pull lands it back on 0, every step. A squared penalty pulls by η λ w, which shrinks as w shrinks and never reaches 0.

What the large weights pay: under the absolute penalty every surviving weight loses the same λ = 0.5, whatever its size, so 2 becomes 1.5. Under the squared penalty every weight loses the same share, a third, so 2 becomes 1.333. Both bias the weights that matter. A common fix is to use the zeros to choose the features and then refit the chosen ones without the penalty. When two features are equal, which of them keeps the weight is not settled (the block's Breaks when), so a zero there says nothing about which feature matters.

The class prints 1.5, 0 and 0 for the absolute penalty, the zeros exactly, and 1.333, 0.2 and −0.067 for the squared one, up to the rounding of the nudged slopes.

```java
import atlas.*;
import java.util.Arrays;
import java.util.function.ToDoubleFunction;

/** PR-P2-006: the same three pulls under an absolute and a squared penalty. */
public class WhichWeightsGoToZero {
    public static void main(String[] args) {
        double[] pull = {2, 0.3, -0.1};
        ToDoubleFunction<double[]> loss = w -> {
            double total = 0;
            for (int j = 0; j < w.length; j++) {
                total += (w[j] - pull[j]) * (w[j] - pull[j]) / 2;
            }
            return total;
        };
        double[] start = new double[3];
        double[] sparse = L1Sparsity.l1Sparsity(
                loss, start, 0.1, 0.5, 500, 1e-5);
        double[] small = WeightDecay.walk(
                loss, start, 0.1, 0.5, 500, 1e-5);
        System.out.println("absolute penalty " + Arrays.toString(sparse));
        System.out.println("squared penalty  " + Arrays.toString(small));
    }
}
```

Uses: `L1Sparsity`, `WeightDecay`.
