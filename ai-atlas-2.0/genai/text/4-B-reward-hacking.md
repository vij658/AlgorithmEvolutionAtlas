<!-- V2 · 2026-12-23 16:11 CST -->
# B-reward-hacking · When the score is gamed

Layer 4 · level 15 · keep or derive: KEEP

## The pressure

The learned score agreed with people on the judged pairs. Then training searched for whatever it rates highest, and found long wrong answers.

## The block

**Picture.** A school judged only by exam marks starts teaching the exam. The harder it chases the mark, the less the mark says about learning.

**Rule.** `pick = argmax over k candidates of r_hat(y)`; with `r_hat = r + error`, `E[r_hat(pick) − r(pick)]` grows as k grows when the errors are independent with mean 0 and the true values are equal.

**Cost.** Nothing extra to suffer it; to catch it, fresh human judgements or a check the score was not trained on.

**Breaks when.** true quality, measured on a held-out check, stops rising or falls while the learned score keeps rising.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** The pick favours candidates whose error is large and positive (A-proxy-overstates). More pressure, whether more samples or more training steps, searches further into those errors. A feature that merely went along with quality in the judged pairs, such as length, becomes a lever (B-reward-model). This needs no intent: it is what maximising an estimate does.

**Fact** F-S1-040: Gao and others saw the true score drop when a learned reward was optimised too hard, as of 2026-12-23.

**Story** [label: documented] Gao, Schulman and Hilton measured this overoptimisation [src: src-gao-2022].

## In numbers

k equally good answers, each scored with error +1 or −1: the pick is overrated by 0 for k = 1, 0.5 for k = 2, 0.875 for k = 4 and about 0.992 for k = 8 (drill DR-L4b-008). In the class, a score fitted where right answers were longer picks a right answer from the first 3 candidates and a wrong, longer one from 4 or more.

## In code

Uses: `RewardModel`, `ProxyOverstates`

```java
package atlas;

/** Picking by a learned score: the harder the pick, the more the score's errors are what gets picked. */
public class RewardHacking {
    /** The candidate, among the first k, that the fitted score ranks highest. */
    public static int rewardHacking(double[][] features, double[] w, int k) {
        int best = 0;
        for (int a = 1; a < k; a++) {
            if (RewardModel.score(features[a], w) > RewardModel.score(features[best], w)) {
                best = a;
            }
        }
        return best;
    }

    /** k equally good candidates, each scored with an error of +1 or -1: the expected overstatement. */
    public static double overstatement(int k) {
        int[][] noise = new int[k][];
        for (int i = 0; i < k; i++) {
            noise[i] = new int[] {-1, 1};
        }
        return ProxyOverstates.proxyOverstates(new int[k], noise);
    }
}
```

## On the shelf

No NumPy or PyTorch name. AWS pointer: Amazon SageMaker evaluation jobs for the held-out check.

## Referee

`referee/BkRewardHacking.java`: the overrating of the best of k against 1 − 2^(1−k), rising with k, and the page values 0, 0.5, 0.875 and 0.992; the pick against a full listing of scores; a score fitted where right answers were longer picks the right answer from 3 candidates and a wrong, longer one from 4 on, its learned score still rising.
