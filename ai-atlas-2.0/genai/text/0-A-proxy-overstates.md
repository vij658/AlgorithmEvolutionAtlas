<!-- V1 · 2026-12-23 14:38 CST -->
# A-proxy-overstates · The winner of a noisy score is flattered

Axiom · family scale · keep or derive: KEEP

## The statement

Score several candidates with errors that average to zero, take the top score, and on average it is at least as high as the best true value.

```
s_i = v_i + e_i,   E[e_i] = 0
E[max_i s_i]  ≥  max_i v_i
gap = E[max_i s_i] − max_i v_i  ≥ 0
```

v_i is the true value of candidate i, e_i its noise, s_i the score seen. Adding candidates that are truly no better than the best cannot shrink the gap.

## Why it needs nothing earlier

It uses only averages and the meaning of "largest". The noises need not be independent or alike.

## The proof or the check

In every outcome max_j s_j ≥ s_i. Average both sides: E[max_j s_j] ≥ E[s_i] = v_i. This holds for each i, so also for the best one.

With more candidates the maximum can only rise in each outcome, while max v stays put if the newcomers are no better. So the gap cannot fall.

The winner w itself is flattered at least as much: v_w ≤ max v, so E[s_w − v_w] ≥ gap.

Worked: all true values 0, each noise −1 or +1 by a fair independent coin. The top score is −1 only if every coin fails. The gap for 1, 2, 3, 4 candidates is 0, 0.5, 0.75, 0.875.

Two limits. If the noise has a negative mean, the bound can fail. A newcomer that is truly far better can close the gap: two candidates of true value 0 with coin noise −2 or +2 have gap 1; add a noiseless candidate of value 10 and the gap is 0.

## Story

[label: unknown] The origin was not traced for this page. A made-up picture to keep: ten equal cooks each have a lucky or unlucky night, and the prize goes to the luckiest, whose next dinner is likely to disappoint.

## The code

```java
package atlas;

public class ProxyOverstates {
    /**
     * Expected best score minus best true value. Candidate i is scored value[i] + e, where e is drawn with
     * equal chance from noise[i], independently of the others; each noise[i] must add to zero.
     */
    public static double proxyOverstates(int[] value, int[][] noise) {
        long best = value[0], combos = 1;
        for (int i = 0; i < value.length; i++) {
            long sum = 0;
            for (int e : noise[i]) {
                sum += e;
            }
            if (sum != 0) {
                throw new IllegalArgumentException("noise must have mean zero");
            }
            best = Math.max(best, value[i]);
            combos *= noise[i].length;
        }
        long total = 0;
        for (long c = 0; c < combos; c++) {
            long rest = c, top = Long.MIN_VALUE;
            for (int i = 0; i < value.length; i++) {
                top = Math.max(top, value[i] + noise[i][(int) (rest % noise[i].length)]);
                rest /= noise[i].length;
            }
            total += top;
        }
        return (double) (total - best * combos) / combos;
    }
}
```

## Referee

`AxProxyOverstates`: every case of small worlds, independent and shared noise, against a second model; biased noise and a far better newcomer are the broken variants.
