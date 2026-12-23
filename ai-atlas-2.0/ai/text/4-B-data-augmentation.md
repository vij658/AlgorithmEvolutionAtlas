<!-- V1 · 2026-12-23 16:18 CST -->
# B-data-augmentation · Data augmentation

Layer 4 · level 7 · keep or derive: DERIVE

## The pressure

B-overfitting-regularisation names more data as the first cure for memorised noise, but labelled pictures cost money and time. A picture of a cat moved two places to the left, or seen in a mirror, is still a cat; the network does not know that unless it is shown.

## The block

**Picture.** Photocopy each labelled picture with small changes that cannot change its label: slide it a little, mirror it, crop a corner. The pile of training pictures grows many times over and every copy keeps the original label.

**Rule.** For each training pair (x, y) and each change g in a set G that keeps the label, add the pair `(g(x), y)`. Shifts of at most m places each way and an optional mirror give `(2m + 1)²` or `2·(2m + 1)²` copies of each picture.

**Cost.** No new labels. Training time grows with the rows; the copies can be made on the fly each epoch instead of stored.

**Breaks when.** A change alters the label: a mirrored `b` is a `d`, a mirrored word cannot be read, and a 6 turned upside down is a 9. A program can mirror a small `b` pattern and find the `d` pattern. Changes that never happen at test time also waste capacity.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Derive it from the needs. B-overfitting-regularisation: more rows with the right labels pull the fit towards the rule and away from the noise. B-convolution: a convolution answers a shifted picture with the same shifted output (`shiftGap` finds a gap of 0 away from the edges), so inside one layer a shift is already understood; but pooling, the edges and the dense layers on top break that, so a whole network still learns from shifted copies. A mirror is not built into a convolution at all, so a mirror teaches the network something it could not know.

**Fact** F-S1-044 (as of 2026-12-23): the 2003 paper below.

**Story** [label: documented] In 2003 Simard, Steinkraus and Platt at Microsoft Research named a training set made as large as possible, enlarged with distorted copies of the pictures, as the most important practice for networks that read documents, and showed it on handwritten digits (F-S1-044). Label-keeping changes are older than that paper. [src: src-simard-2003]

## In numbers

1,000 labelled pictures, shifts of up to 1 place each way and a mirror: `1000 · (2·1 + 1)² · 2 = 18,000` rows (DR-L4a-016). For digits the mirror is wrong, so only the shifts: `1000 · 9 = 9,000` rows (DR-L4a-017).

## In code

`shift` and `flip` are the changes; `dataAugmentation` lists every copy; `shiftGap` shows that one convolution already answers a shift with a shift.

Uses: `Convolution`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** More training rows from changes that keep the label. */
public class DataAugmentation {
    /** The picture seen in a mirror: column j becomes w − 1 − j. */
    public static double[][] flip(double[][] x) {
        double[][] y = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            for (int j = 0; j < x[0].length; j++) {
                y[i][x[0].length - 1 - j] = x[i][j];
            }
        }
        return y;
    }

    /** The picture moved di rows down and dj columns right; the
     *  places it leaves are filled with 0. */
    public static double[][] shift(double[][] x, int di, int dj) {
        double[][] y = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            for (int j = 0; j < x[0].length; j++) {
                int a = i - di, b = j - dj;
                if (a >= 0 && a < x.length && b >= 0 && b < x[0].length) {
                    y[i][j] = x[a][b];
                }
            }
        }
        return y;
    }

    /** Every shift of at most m places each way, each also in the
     *  mirror if mirror is true: (2m + 1)² or twice that. */
    public static List<double[][]> dataAugmentation(double[][] x,
            int m, boolean mirror) {
        List<double[][]> out = new ArrayList<>();
        for (int di = -m; di <= m; di++) {
            for (int dj = -m; dj <= m; dj++) {
                double[][] s = shift(x, di, dj);
                out.add(s);
                if (mirror) {
                    out.add(flip(s));
                }
            }
        }
        return out;
    }

    /** The largest gap between convolving the shifted picture and
     *  shifting the convolved one, over output places whose window
     *  stays inside both pictures: 0 means a convolution answers
     *  a shift with the same shift, so a shift tells it nothing
     *  new inside one layer. */
    public static double shiftGap(double[][] x, double[][] k,
            int di, int dj) {
        double[][] a = Convolution.convolution(shift(x, di, dj), k, 0, 1);
        double[][] b = Convolution.convolution(x, k, 0, 1);
        double gap = 0;
        for (int i = Math.max(0, di); i < a.length; i++) {
            for (int j = Math.max(0, dj); j < a[0].length; j++) {
                int p = i - di, q = j - dj;
                if (p < b.length && q < b[0].length) {
                    gap = Math.max(gap, Math.abs(a[i][j] - b[p][q]));
                }
            }
        }
        return gap;
    }
}
```

## On the shelf

`torch.flip` mirrors along chosen dimensions and `torch.roll` shifts with wrap-around (the places that leave come back on the other side, unlike `shift` here).

## Referee

none: cited
