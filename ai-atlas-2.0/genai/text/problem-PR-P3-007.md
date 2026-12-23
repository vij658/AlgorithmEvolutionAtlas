<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-007 · Spend a budget between size and text

## The ask

Small models were trained at four sizes and their losses fall on a curve with a floor of 1.5. The budget is 6000000000000000000 multiply-adds, at 6 per parameter and token. How large should the model be, and how much text should it read? The curve is made up to show the method.

## The walk

B-scaling-law-fit draws a straight line through the logarithms. B-compute-budget splits a fixed product of size and tokens. B-forward-operation-count supplies the cost per token and weight.

## The answer

```java
import atlas.*;

public class SpendBudget {
    public static void main(String[] args) {
        double[] size = {1e6, 4e6, 16e6, 64e6};
        double[] loss = new double[4];
        for (int i = 0; i < 4; i++) {
            loss[i] = 1.5 + 200 * Math.pow(size[i], -0.4);
        }
        double[] fit = ScalingLawFit.scalingLawFit(size, loss, 1.5);
        System.out.println(fit[0] + " " + fit[1]);
        System.out.println(ScalingLawFit.predict(fit, 1.5, 1e9));
        double[] best = ComputeBudget.computeBudget(6e18, 6, fit[0], -fit[1], fit[0], -fit[1]);
        System.out.println(best[0] + " " + best[1]);
        double[] richer = ComputeBudget.computeBudget(24e18, 6, fit[0], -fit[1], fit[0], -fit[1]);
        System.out.println(richer[0] + " " + richer[1]);
        System.out.println(ComputeBudget.excess(best[0], best[1], fit[0], -fit[1], fit[0], -fit[1]));
        System.out.println(ComputeBudget.excess(10 * best[0], best[1] / 10, fit[0], -fit[1], fit[0], -fit[1]));
        System.out.println(ComputeBudget.kappa(1024, 32000, 512, 8, 2048, 3));
    }
}
```

The fit gives back a factor of about 200 and an exponent of -0.4, and predicts 1.5502377286301916 at 1000000000 weights (drill DR-L3b-011).

Assume the data term has the same factor and exponent. Then the best split is 1000000000 weights (drill DR-L3b-012) and as many tokens, with about 0.1005 of loss above the floor (drill DR-P3-024). Ten times the size with a tenth of the tokens costs the same and leaves about 0.146 (drill DR-P3-025). Four times the budget doubles both, to 2000000000 weights (drill DR-P3-023).

The last number is the cost per token and weight for the small decoder at context 1024, counting the backward pass as twice the forward one, an assumption: about 3.3 (drill DR-P3-026).

The data curve here was assumed, not fitted. In real use both terms need runs of their own, and a held-out larger run to check the line.
