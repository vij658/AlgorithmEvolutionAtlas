<!-- V1 · 2026-12-23 15:16 CST -->
# PR-P1-004 · One distribution and five ways to pick

## The ask

The model gives three tokens the probabilities 0.5, 0.3 and 0.2, and the random number drawn is 0.9. What does each rule pick? Then find a case where keeping two partial texts beats taking the best token each time.

## The walk

B-greedy-decoding takes the largest. B-temperature-sampling draws from the rescaled list by walking its running total. B-top-k-sampling first removes all but k entries. B-top-p-sampling chooses k from the mass. B-beam-search keeps several whole beginnings and ranks them by the sum of the logs.

## The answer

```java
import atlas.*;
import java.util.Arrays;
import java.util.function.Function;

public class FiveChoosers {
    public static void main(String[] args) {
        double[] p = {0.5, 0.3, 0.2};
        double u = 0.9;
        System.out.println(GreedyDecoding.greedyDecoding(p));
        System.out.println(TemperatureSampling.temperatureSampling(p, 1.0, u));
        System.out.println(TopKSampling.topKSampling(p, 2, 1.0, u));
        System.out.println(TopPSampling.size(p, 0.7) + " " + TopPSampling.topPSampling(p, 0.7, u));
        Function<int[], double[]> model = s -> s.length == 0 ? new double[] {0.6, 0.4}
                : s[0] == 0 ? new double[] {0.55, 0.45} : new double[] {0.9, 0.1};
        System.out.println(Arrays.toString(GreedyDecoding.generate(model, new int[0], 2)));
        System.out.println(Arrays.toString(BeamSearch.beamSearch(model, new int[0], 2, 2)));
    }
}
```

| rule | picks | why |
|---|---|---|
| greedy | 0 | the largest |
| temperature 1 | 2 | the running totals are 0.5, 0.8, 1.0 and 0.9 falls in the last |
| top-k with k = 2 | 1 | the two left become 0.625 (drill DR-P1-006) and 0.375 |
| top-p with mass 0.7 | 1 | the top two hold 0.8 (drill DR-P1-005), so k = 2 |

For the beam, the first step offers A at 0.6 and B at 0.4. After A the best continuation has 0.55, after B it has 0.9. Greedy writes A then A, with probability 0.33 (drill DR-L1b-012). A beam of width 2 keeps B alive and ends with B then A at 0.36 (drill DR-L1b-013).

One random number picks different tokens under different rules, so a test of a sampler must fix both the number and the rule. The beam is not sampling at all: it looks for a likely whole text and uses no random number.
