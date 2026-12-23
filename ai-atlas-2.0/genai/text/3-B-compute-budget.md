<!-- V3 · 2026-12-23 15:53 CST -->
# B-compute-budget · Splitting a budget between size and data

Layer 3 · level 12 · keep or derive: DERIVE

## The pressure

A fixed amount of compute can train a large model on little text or a small one on much text. Both ends waste it: one model is starved of data, the other too small to use what it reads.

## The block

**Picture.** A rectangle of fixed area: width is parameters, height is tokens. A thin tall one and a flat wide one both lose. The best shape is where growing either side would help equally. In the Rule, the first term is loss from a small model, the second from little data; a, b, α, β are fitted.

**Rule.** Minimise `a·N^(−α) + b·D^(−β)` with `κ·N·D = C`: N parameters, D training tokens, C multiply-adds, κ multiply-adds per parameter and token. Then `N* = (α·a/(β·b) · (C/κ)^β)^(1/(α+β))`, `D* = C/(κ·N*)`.

**Cost.** a closed form; κ comes from the forward count of B-forward-operation-count over one context, times a factor for the backward pass.

**Breaks when.** the fitted terms do not add as assumed; the optimum lies outside the measured sizes; or the model must also be cheap to serve, which argues for a smaller N trained longer.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Put D = C/(κ·N) into the loss: f(N) = a·N^(−α) + b·(κ/C)^β·N^β. Set the slope to zero: α·a·N^(−α−1) = β·b·(κ/C)^β·N^(β−1). Hence N^(α+β) = (α·a/(β·b))·(C/κ)^β. So N* grows like C^(β/(α+β)); when α = β, size and data both grow like the square root of C. The fitted terms come from B-scaling-law-fit.

**Fact** F-A0-005: Hoffmann and others trained more than 400 models and found that size and training tokens should grow together as the budget grows, as of 2026-12-23.

F-S1-111: their model of 70 billion parameters, trained on about four times more data, did better than one of 280 billion at equal compute, as of 2026-12-23.

**Story** [label: documented] In 2022 Hoffmann and others argued that large models of the time were trained on too little data for their size [src: src-hoffmann-2022].

## In numbers

Let a = b = 100, α = β = 0.5, κ = 6 and C = 6·10^18. Then N* = 10^9 (drill DR-L3b-012) and D* = 10^9, excess loss about 0.00632. Ten times the size with a tenth of the data gives 0.011. Four times the budget doubles both N* and D*.

## In code

Uses: `ForwardOperationCount`, `ParameterCount`

```java
package atlas;

/** Loss = floor + a N^-alpha + b D^-beta with cost kappa*N*D = budget: the best N and D in closed form. */
public class ComputeBudget {
    /** Returns {N, D}. */
    public static double[] computeBudget(double budget, double kappa, double a, double alpha, double b, double beta) {
        if (!(budget > 0 && kappa > 0 && a > 0 && alpha > 0 && b > 0 && beta > 0)) {
            throw new IllegalArgumentException("need positive numbers");
        }
        double n = Math.pow(alpha * a / (beta * b) * Math.pow(budget / kappa, beta), 1 / (alpha + beta));
        return new double[] {n, budget / (kappa * n)};
    }

    /** The loss above the floor. */
    public static double excess(double n, double d, double a, double alpha, double b, double beta) {
        return a * Math.pow(n, -alpha) + b * Math.pow(d, -beta);
    }

    /**
     * Multiply-adds per training token and per weight: the forward count over one context,
     * times `passes` (the forward pass is 1; the backward pass adds its own share).
     */
    public static double kappa(long context, long vocabulary, long d, long layers, long dff, double passes) {
        return passes * ForwardOperationCount.forwardOperationCount(context, vocabulary, d, layers, dff)
                / context / ParameterCount.parameterCount(vocabulary, d, layers, dff);
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkComputeBudget` (numeric): the closed form against a golden-section search over 2000 random cases, the budget spent, growth like C^(β/(α+β)), and the page numbers.
