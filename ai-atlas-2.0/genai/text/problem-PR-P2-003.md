<!-- V1 · 2026-12-23 15:25 CST -->
# PR-P2-003 · Which word came first

## The ask

Two texts hold the same words, but the first two are swapped. Show that causal attention gives the last position the same output for both. Then repair it.

## The walk

The score of a key depends only on its vector, so swapping two earlier tokens swaps two terms of one sum. Three blocks break the tie. B-positional-encoding adds fixed waves. B-learned-positions adds a trained row for each place. B-rotary-position turns queries and keys by an angle set by their place.

## The answer

```java
import atlas.*;

public class TwoOrders {
    static double gap(double[][] a, double[][] b) {
        return Math.abs(a[2][0] - b[2][0]) + Math.abs(a[2][1] - b[2][1]);
    }

    public static void main(String[] args) {
        double[][] one = {{1, 0}, {0, 1}};
        double[][] ab = {{1, 0}, {0, 1}, {1, 1}};
        double[][] ba = {{0, 1}, {1, 0}, {1, 1}};
        System.out.println(gap(SelfAttention.selfAttention(ab, one, one, one),
                SelfAttention.selfAttention(ba, one, one, one)) < 1e-12);
        System.out.println(gap(PositionalEncoding.positionedAttention(ab, one, one, one),
                PositionalEncoding.positionedAttention(ba, one, one, one)) > 1e-3);
        double[][] table = {{0.5, 0}, {0, 0.25}, {0, 0}};
        System.out.println(gap(
                SelfAttention.selfAttention(LearnedPositions.learnedPositions(ab, table), one, one, one),
                SelfAttention.selfAttention(LearnedPositions.learnedPositions(ba, table), one, one, one)) > 1e-3);
        System.out.println(gap(RotaryPosition.rotaryAttention(ab, one, one, one),
                RotaryPosition.rotaryAttention(ba, one, one, one)) > 1e-3);
    }
}
```

All four lines print `true`: a tie without marks, and three ways out of it.

The three repairs differ in what they cost and where they stop.

- Fixed waves need no weights. At width 4 the slow pair advances by 0.01 radians per place (drill DR-L2a-007).
- A learned table needs one row per place: 1024 places at width 768 are 786432 weights (drill DR-L2a-008). A longer text has no row.
- Rotation adds no weights and leaves values alone. A score depends on the distance between two tokens: two places apart turns the slow pair by 0.02 (drill DR-L2a-009) wherever the pair sits.
