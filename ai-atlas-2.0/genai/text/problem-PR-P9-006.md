<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-006 · Find the caption that belongs

## The ask

Two pictures and two captions already have vectors of length 1, and true pairs point the same way. Score them at temperature 0.1, matched and then with the captions swapped. Then give both pictures the same caption and find the loss. Last, pick the closest of three captions for one picture.

## The walk

B-image-text-contrast takes the loss of B-contrastive-training both ways, pictures to captions and captions to pictures, and averages the two. Its search for the best caption is a largest dot product.

## The answer

```java
import atlas.*;

public class CaptionFinder {
    public static void main(String[] args) {
        double[][] pictures = {{1, 0}, {0, 1}};
        double[][] captions = {{1, 0}, {0, 1}};
        double[][] swapped = {{0, 1}, {1, 0}};
        System.out.println(ImageTextContrast.imageTextContrast(pictures, captions, 0.1));
        System.out.println(ImageTextContrast.imageTextContrast(pictures, swapped, 0.1));
        double h = Math.sqrt(0.5);
        double[][] same = {{h, h}, {h, h}};
        for (double tau : new double[] {0.1, 1}) {
            System.out.println(ImageTextContrast.imageTextContrast(pictures, same, tau));
        }
        double[][] three = {{1, 0}, {h, h}, {0, 1}};
        System.out.println(ImageTextContrast.bestCaption(new double[] {0.6, 0.8}, three));
    }
}
```

Matched, each row sees similarity 1 for its own caption and 0 for the other, so the loss is 0.0000454 nats (drill DR-P9-023). Swapped, it is 10.000045 (drill DR-P9-024). The gap is set by the temperature: dividing by 0.1 turns a similarity gap of 1 into a score gap of 10.

With the same caption on both pictures, every row has two equal scores, so the loss is ln 2, 0.6931 nats, at temperature 0.1 and at 1 alike (drill DR-P9-025). No training can lower it. This is the first way the block breaks: a batch that holds two pairs with one caption punishes a true match as a wrong one. Remove repeated captions from a batch before training.

The picture (0.6, 0.8) picks the middle caption, index 1, whose dot product is the largest of the three. That is also how a search for pictures by words works once both sit in one space.
