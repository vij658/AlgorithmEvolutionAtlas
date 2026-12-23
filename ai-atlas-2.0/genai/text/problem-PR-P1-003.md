<!-- V1 · 2026-12-23 15:16 CST -->
# PR-P1-003 · Does one more token of history help

## The ask

Fit on `the cat sat on the mat`, one token per character. Score the last four characters of the held-out line `cat on` with a history of one character and of two, adding one to every count. Which predicts better?

## The walk

B-bigram-model counts neighbouring pairs; B-ngram-model is the same count with a longer history. B-add-k-smoothing keeps every probability above zero. B-next-token-loss averages minus the log of the chance given to the true character. Both models are scored on the same four places, so the two losses can be compared.

## The answer

```java
import atlas.*;
import java.util.List;
import java.util.Map;

public class MoreHistory {
    public static void main(String[] args) {
        String train = "the cat sat on the mat";
        String held = "cat on";
        String[] vocab = CharacterTokens.vocabulary(train);
        int v = vocab.length + 1;
        List<Integer> ids = CharacterTokens.characterTokens(vocab, train);
        List<Integer> test = CharacterTokens.characterTokens(vocab, held);
        for (int n = 2; n <= 3; n++) {
            Map<List<Integer>, long[]> model = NgramModel.ngramModel(ids, n, v);
            double[][] q = new double[test.size() - 2][];
            int[] target = new int[q.length];
            for (int i = 2; i < test.size(); i++) {
                List<Integer> history = test.subList(i - n + 1, i);
                q[i - 2] = AddKSmoothing.addKSmoothing(model, history, v, 1.0);
                target[i - 2] = test.get(i);
                long total = 0;
                for (long c : NgramModel.row(model, history, v)) {
                    total += c;
                }
                System.out.println("count " + NgramModel.row(model, history, v)[target[i - 2]] + " of " + total);
            }
            System.out.println("n=" + n + " loss " + NextTokenLoss.nextTokenLoss(q, target));
        }
        double[] afterT = BigramModel.bigramModel(vocab, train)[CharacterTokens.characterTokens(vocab, "t").get(0)];
        System.out.println(afterT[CharacterTokens.characterTokens(vocab, "h").get(0)]);
    }
}
```

The vocabulary has 11 entries with the spare id. Each cell below is (count + 1) / (row total + 11).

| true character | one of history | two of history |
|---|---|---|
| t | 4/14 | 2/12 |
| space | 3/15 | 3/13 |
| o | 2/16 | 2/13 |
| n | 2/12 | 2/12 |

The loss is about 1.683 with one character of history (drill DR-P1-003) and 1.730 with two (drill DR-P1-004). The longer history predicts worse here. Its raw counts are more certain, but its rows hold only one or two observations, so the added ones outweigh them. With the letter t as the clearest case: one character of history had seen it 3 times out of 3, two characters only once out of 1.

This is one tiny text. It shows the trade, not a rule that short histories win: with much more text the longer rows fill up.
