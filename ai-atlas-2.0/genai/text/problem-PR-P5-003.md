<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-003 · Drafts that cannot change the answer, and samples a checker picks

## The ask

Over three tokens, the large model's next-token chances are 0.5, 0.3 and 0.2, and a small draft model's are 0.6, 0.2 and 0.2. How often does a draft survive, what is drawn after a refusal, and does the output still follow the large model? If every draft survives with the same chance, how many tokens does one large pass give with three drafts? Separately: the model is right 1 time in 5, and a checker passes a right answer 9 times in 10 and a wrong one 1 time in 10. What do 8 samples buy, and what do they cost for a prompt of 500 tokens and answers of 200?

## The walk

B-speculative-decoding lets the small model propose and the large one check all the proposals in one pass, keeping or replacing each. B-best-of-samples draws several whole answers and lets a checker choose one.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class DraftAndCheck {
    public static void main(String[] args) {
        double[] p = {0.5, 0.3, 0.2};
        double[] q = {0.6, 0.2, 0.2};
        System.out.println(SpeculativeDecoding.acceptance(p, q));
        System.out.println(Arrays.toString(SpeculativeDecoding.remainder(p, q)));
        System.out.println(Arrays.toString(SpeculativeDecoding.outputDistribution(p, q)));
        System.out.println(SpeculativeDecoding.tokensPerPass(0.9, 3));
        double[][] pp = {p, p, p, p};
        double[][] qq = {q, q, q};
        System.out.println(Arrays.toString(SpeculativeDecoding.speculativeDecoding(pp, qq, new int[] {0, 0, 1}, new double[] {0.1, 0.95, 0.4, 0.7})));
        System.out.println(BestOfSamples.anyRight(0.2, 8) + " " + BestOfSamples.chosenRight(0.2, 8, 0.9, 0.1));
        System.out.println(BestOfSamples.positions(500, 200, 8) + " " + 8 * KvCache.positionsWith(500, 200));
    }
}
```

A draft survives with chance 0.9, the sum of the smaller of the two chances for each token (drill DR-P5-015). After a refusal, the draw comes from what the large model wanted and the draft did not cover: here only the second token (number 1, counting from 0), so the program prints a remainder with all its weight there. The output distribution the program computes is 0.5, 0.3 and 0.2 again, the large model's own: the drafts change the speed and never the answer. In the worked pass, the first draft is kept, the second refused and replaced, so one pass gave two tokens.

With acceptance 0.9 and three drafts, one large pass gives 3.439 tokens on average (drill DR-P5-016). The large model still reads all its weights once per pass, so its reading cost is shared across those tokens.

Eight samples hold at least one right answer with chance about 0.832 (drill DR-P5-017). A checker that is sometimes fooled cannot reach that: however many samples are drawn, picking among the passed ones is right at most about 0.692 of the time (drill DR-P5-018), and the program's exact sum for 8 samples falls below that ceiling. The cost: with the prompt read once and its cache shared, 8 samples put 2092 positions through each layer (drill DR-P5-019), against 5592 as eight separate requests (drill DR-P5-020).
