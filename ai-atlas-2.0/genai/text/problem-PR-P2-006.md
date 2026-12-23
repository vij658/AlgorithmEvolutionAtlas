<!-- V1 · 2026-12-23 15:25 CST -->
# PR-P2-006 · Reading all of one text while writing another

## The ask

A source has 100 tokens and a target 20. Which changes can alter an output: a later word of the source, or a later word of the target?

## The walk

B-encoder-decoder runs one stack over the source with nothing hidden, and a second stack over the target with later positions hidden. B-cross-attention joins them: queries come from the target side, keys and values from the finished source side.

## The answer

A later source word can change the first output. The whole source is known before writing starts, so every source position reads every other, and every target position reads all of them. A later target word cannot change an earlier output, because the target stack is masked. The cross step takes its keys and values from the source only, so it opens no path around the mask.

The smallest case shows the cross step. The query stays fixed and only the second source vector changes.

```java
import atlas.*;
import java.util.Arrays;

public class ReadAcross {
    public static void main(String[] args) {
        double[][] one = {{1, 0}, {0, 1}};
        double[][] target = {{1, 0}};
        System.out.println(Arrays.deepToString(CrossAttention.crossAttention(
                target, new double[][] {{1, 0}, {0, 1}}, one, one, one)));
        System.out.println(Arrays.deepToString(CrossAttention.crossAttention(
                target, new double[][] {{1, 0}, {0, 5}}, one, one, one)));
    }
}
```

The two printed rows differ: the second source position reaches the first target position.

The counts for one head in one layer: 10000 pairs inside the source (drill DR-L2b-008), 210 open pairs inside the target (drill DR-P2-016), and 2000 pairs across (drill DR-L2a-011). The source side is computed once and reused for every word written.

Test the two claims on any real implementation by changing one input token and comparing outputs position by position.
