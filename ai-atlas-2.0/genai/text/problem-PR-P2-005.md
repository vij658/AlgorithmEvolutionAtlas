<!-- V1 · 2026-12-23 15:25 CST -->
# PR-P2-005 · A whole decoder small enough to check

## The ask

Build a decoder with 5 tokens, width 4, two blocks of two heads and a hidden width of 8, every weight zero. Check its weight count, its loss on a short text and its work over three tokens.

## The walk

B-transformer-block is attention and a feed-forward step, each on a normalised copy and each added back. B-output-head scores every token with the tied table. B-decoder-language-model stacks embedding, blocks and head. B-parameter-count gives the weights from the shape. B-forward-operation-count gives the multiply-adds of one pass.

## The answer

```java
import atlas.*;

public class TinyDecoder {
    public static void main(String[] args) {
        TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[2];
        for (int l = 0; l < blocks.length; l++) {
            TransformerBlock.Weights w = new TransformerBlock.Weights();
            w.wq = new double[2][2][4];
            w.wk = new double[2][2][4];
            w.wv = new double[2][2][4];
            w.wo = new double[4][4];
            w.g1 = new double[4];
            w.s1 = new double[4];
            w.g2 = new double[4];
            w.s2 = new double[4];
            w.w1 = new double[8][4];
            w.b1 = new double[8];
            w.w2 = new double[4][8];
            w.b2 = new double[4];
            blocks[l] = w;
        }
        double[][] table = new double[5][4];
        double[] gain = new double[4];
        double[] shift = new double[4];
        System.out.println(ParameterCount.count(table, blocks, gain, shift));
        System.out.println(ParameterCount.parameterCount(5, 4, 2, 8));
        System.out.println(DecoderLanguageModel.loss(new int[] {0, 1, 2, 3}, table, blocks, gain, shift));
        System.out.println(ForwardOperationCount.forwardOperationCount(3, 5, 4, 2, 8));
    }
}
```

Walking the arrays and using the formula both give 340 weights (drill DR-P2-013).

With all weights zero every score is equal, so the head gives each of the 5 tokens the same chance and the loss is ln 5, about 1.609 (drill DR-P2-014). This is a useful first test of real code: an untrained model with small weights should start near that figure, and a much larger loss points to a fault in the start or in the head.

One pass over three tokens takes 924 multiply-adds by the formula (drill DR-P2-015). The plain loops in these classes do more, because they are written to be read.

Zero weights test the shapes and the uniform case only. They cannot show that the mask works, since every output is the same anyway.
