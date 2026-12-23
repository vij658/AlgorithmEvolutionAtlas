<!-- V1 · 2026-12-23 15:25 CST -->
# PR-P2-004 · Four choices inside one position

## The ask

After attention, each position is treated on its own. Run the four choices for this step on tiny inputs, and count what each would store at d = 512 and dff = 2048.

## The walk

B-rms-norm sets the size of the vector. B-feed-forward-block is two maps with a cut at zero between them. B-gated-feed-forward multiplies a second map into the hidden vector. B-mixture-of-experts holds several feed-forward blocks and runs only a few for each token.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class OnePosition {
    public static void main(String[] args) {
        double[] gain = {1, 1};
        System.out.println(Arrays.deepToString(
                RmsNorm.rmsNorm(new double[][] {{3, 4}, {30, 40}}, gain, 0)));
        double[][] x = {{1, -1}};
        double[][] one = {{1, 0}, {0, 1}};
        double[] none = {0, 0};
        System.out.println(Arrays.deepToString(
                FeedForwardBlock.feedForwardBlock(x, one, none, one, none)));
        System.out.println(Arrays.deepToString(GatedFeedForward.gatedFeedForward(x, one, one, one)));
        double[][] minus = {{-1, 0}, {0, -1}};
        System.out.println(Arrays.deepToString(MixtureOfExperts.mixtureOfExperts(x, one, 1,
                new double[][][] {one, minus}, new double[][] {none, none},
                new double[][][] {one, one}, new double[][] {none, none})));
    }
}
```

The two rows (3, 4) and (30, 40) come out alike, about 0.849 and 1.131 (drills DR-L2b-001 and DR-P2-012): only direction is left. The plain block turns the negative entry into zero. The gated block keeps part of it: a small negative value times a negative gate leaves a positive entry. The gate of the experts scores the first expert higher, so only the first runs.

| choice | weights | drill |
|---|---|---|
| plain, two maps | 2097152 | DR-L2b-002 |
| gated, hidden width 1365 | 2096640 | DR-P2-011 |
| eight experts, stored | 16777216 | DR-L2b-004 |
| two of them, used by one token | 4194304 | DR-P2-009 |

The gated block gets its third map by narrowing: two thirds of 2048 is about 1365 (drill DR-L2b-003). The experts add a gate of 4096 weights (drill DR-P2-010). They buy a larger store at the price of memory and of a gate that must spread the tokens well.
