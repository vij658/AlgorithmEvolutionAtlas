<!-- V1 · 2026-12-23 16:16 CST -->
# B-cosine-similarity · Cosine similarity

Layer 4 · level 1 · keep or derive: DERIVE

## The pressure

Layer 3 turns every input into a vector of features. To ask "which stored item is like this one?" the first idea is the dot product, but A-dot-product grows with length: a long vector beats a short one that points the same way. A document twice as long, or a user who clicked twice as often, looks more similar to everything.

## The block

**Picture.** Two arrows from one point. Stretch either arrow and the angle between them does not move. Cosine similarity reads only that angle: 1 when they point the same way, 0 at a right angle, −1 when opposite.

**Rule.** `cos(x, y) = x·y / (‖x‖ ‖y‖)`, for two vectors x and y of the same n numbers, neither of them zero; the answer lies in [−1, 1].

**Cost.** Three dot products, about 3n multiply-adds, and two square roots. With rows already scaled to length 1, one dot product: n multiply-adds.

**Breaks when.** A vector is all zeros: it has no direction and the rule divides by zero. And when length carries meaning (how much, not which way), cosine throws it away; a program can show two rows with cosine 1 whose lengths differ tenfold.

**Unlocks.** B-nearest-neighbour, B-contrastive-learning, B-bag-of-words.

## Logic, Fact and Story

**Logic** From A-dot-product, `x·y = ‖x‖ ‖y‖ cos θ`. Divide both sides by the two lengths and the lengths cancel, so what is left depends on the angle θ alone. Scaling x by any c > 0 multiplies both x·y and ‖x‖ by c, and the ratio does not change. Dividing each vector by its own length first gives unit vectors u and v with `u·v = cos θ`: that is why systems scale stored rows to length 1 once and then use the plain dot product.

**Fact** none.

**Story** [label: documented] In 1975 Salton, Wong and Yang treated each document as a vector of term weights scaled to unit length and scored a pair of documents by their inner product or by a falling function of the angle between them (F-S1-099). With unit vectors the inner product is the cosine, although the paper does not use that word. [src: src-salton-1975]

## In numbers

Query q = (1, 1). Stored a = (10, 0) and b = (1, 1). By dot product a wins, `q·a = 10` against `q·b = 2` (DR-L4b-001). By cosine b wins: `cos(q, b) = 1` and `cos(q, a) = 10 / (√2 · 10) = 0.7071` (DR-L4b-002). The class prints `0.7071067811865475` for a and `1` (up to rounding: `0.9999999999999998`) for b.

## In code

Uses: `DotProduct`

```java
package atlas;

/** How alike two vectors point, whatever their lengths. */
public class CosineSimilarity {
    /** cos = x·y / (‖x‖ ‖y‖), from 1 (same way) through 0
     *  (at right angles) to −1 (opposite). Clipped to [−1, 1],
     *  because rounding can step just past the end. */
    public static double cosineSimilarity(double[] x, double[] y) {
        double lengths = DotProduct.norm(x) * DotProduct.norm(y);
        if (lengths == 0) {
            throw new IllegalArgumentException("a zero vector has no direction");
        }
        double c = DotProduct.dotProduct(x, y) / lengths;
        return Math.max(-1, Math.min(1, c));
    }

    /** x divided by its length: a vector of length 1. */
    public static double[] unit(double[] x) {
        double n = DotProduct.norm(x);
        if (n == 0) {
            throw new IllegalArgumentException("a zero vector has no direction");
        }
        double[] u = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            u[i] = x[i] / n;
        }
        return u;
    }

    /** The same number another way: the dot product of the two
     *  unit vectors. Store unit rows once and every later
     *  comparison is a plain dot product. */
    public static double byUnitVectors(double[] x, double[] y) {
        return DotProduct.dotProduct(unit(x), unit(y));
    }
}
```

## On the shelf

`torch.nn.functional.cosine_similarity` in PyTorch; in NumPy it is written out as `a @ b / (np.linalg.norm(a) * np.linalg.norm(b))`.

## Referee

none: cited
