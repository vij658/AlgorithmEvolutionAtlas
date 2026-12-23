<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-008 · Why deep stacks start their outputs small

## The ask

A stack of 12 blocks has 24 residual branches. If each adds an independent output of variance 1 to an input of variance 1, how large is the sum, and how should the branches start?

## The walk

B-depth-scaled-initialisation multiplies the output map of every branch by one over the square root of the branch count.

## The answer

Variances of independent terms of mean zero add. With input variance a and N branches of variance b the sum has a + N·b. For a = b = 1 and N = 24 that is 25 (drill DR-P3-027): the signal depends on the depth before anything is learned.

Scale each branch output by s. Its variance becomes s²·b, so the sum has a + N·s²·b. Choosing s = 1/√N gives a + b, here 2 (drill DR-P3-028), at any depth. For 24 branches s is about 0.2041 (drill DR-L3a-010).

```java
import atlas.*;

public class QuietStart {
    public static void main(String[] args) {
        TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[12];
        for (int l = 0; l < blocks.length; l++) {
            TransformerBlock.Weights w = new TransformerBlock.Weights();
            w.wq = new double[][][] {{{1}}};
            w.wo = new double[][] {{1}};
            w.w2 = new double[][] {{1}};
            w.b2 = new double[] {1};
            blocks[l] = w;
        }
        DepthScaledInitialisation.depthScaledInitialisation(blocks);
        System.out.println(blocks[0].wo[0][0]);
        System.out.println(blocks[11].w2[0][0] + " " + blocks[11].b2[0] + " " + blocks[11].wq[0][0][0]);
        System.out.println(DepthScaledInitialisation.sumVariance(1, 1, 24, 1));
        System.out.println(DepthScaledInitialisation.sumVariance(1, 1, 24, DepthScaledInitialisation.scale(24)));
    }
}
```

The program confirms that only the output maps change: the query map keeps its value 1, while the others take the factor.

The argument is a model. The branches of a real stack are not independent, and aligned outputs add faster than this.
