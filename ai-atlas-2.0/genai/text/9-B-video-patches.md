<!-- V2 · 2026-12-23 16:01 CST -->
# B-video-patches · Video as patches in space and time

Layer 9 · level 10 · keep or derive: DERIVE

## The pressure

Frames generated one at a time disagree about small things, so the clip flickers. No step ever looked at two frames together.

## The block

**Picture.** Cut the clip into little boxes: a square of the picture followed through a few frames. Each box is one token. Denoise all tokens together, so every box can look at every other one.

**Rule.** `x = boxes(video)·W + b + time(t)`, then `guess = join(Encode(x)·U + c)`. A clip (F × H × W × c) with box pt × p × p gives n = (F/pt)·(H/p)·(W/p) tokens of pt·p·p·c numbers each.

**Cost.** n² pairs per head and layer. Attending within a frame and then along time costs n·(n_space + n_time) pairs instead, where n_space = (H/p)·(W/p) and n_time = F/pt.

**Breaks when.** the frame count is not a multiple of pt or a side is not a multiple of p; or the clip is long enough that n² pairs no longer fit in memory.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-diffusion-transformer treats a noisy picture code as patches with a step mark. Give the patch a third side, time, and nothing else in the denoiser changes: B-patch-transformer only sees a sequence. Motion inside a box is visible to one token, and motion across boxes to attention. In practice the input is the latent code of each frame rather than pixels; the shapes are the same.

**Fact** F-S2-046: ViViT cuts a video into tokens spanning space and time, with variants that treat the two separately because the sequences grow long, as of 2026-12-23. ViViT classifies video; using such tokens to generate it is the same cutting applied to a denoiser.

**Story** [label: documented] The 2021 ViViT paper carried the image-patch idea into time and had to factor attention to afford it [src: src-arnab-2021].

## In numbers

16 frames of 256 × 256 with p = 16 and pt = 2 give 2048 tokens and 4194304 pairs (drill DR-L9b-007); the factored form needs 2048 × (256 + 8) = 540672. In the program, cutting a small clip and joining it returns every number in place.

## In code

Uses: `ImagePatches`, `DiffusionTransformer`, `PatchTransformer`, `TransformerBlock`

```java
package atlas;

/** Cut a clip into small boxes that reach across a few frames, and attend over all of them. */
public class VideoPatches {
    /** video is (frames x h x w x c); a box is pt frames by p by p. Boxes run in time, then row, then column. */
    public static double[][] patches(double[][][][] video, int pt, int p) {
        if (video.length % pt != 0) {
            throw new IllegalArgumentException("the number of frames must be a multiple of the box depth");
        }
        double[][] out = null;
        for (int t = 0; t < video.length; t++) {
            double[][] flat = ImagePatches.patches(video[t], p);
            int size = flat[0].length;
            if (out == null) {
                out = new double[video.length / pt * flat.length][pt * size];
            }
            for (int s = 0; s < flat.length; s++) {
                System.arraycopy(flat[s], 0, out[t / pt * flat.length + s], t % pt * size, size);
            }
        }
        return out;
    }

    /** The reverse of patches, for frames of rows x cols boxes. */
    public static double[][][][] join(double[][] boxes, int pt, int rows, int cols, int p) {
        int perFrame = rows * cols;
        int size = boxes[0].length / pt;
        double[][][][] video = new double[boxes.length / perFrame * pt][][][];
        for (int t = 0; t < video.length; t++) {
            double[][] flat = new double[perFrame][];
            for (int s = 0; s < perFrame; s++) {
                double[] box = boxes[t / pt * perFrame + s];
                flat[s] = java.util.Arrays.copyOfRange(box, t % pt * size, (t % pt + 1) * size);
            }
            video[t] = ImagePatches.join(flat, rows, cols, p);
        }
        return video;
    }

    /** The guess of the noise in every box at once: into, step mark, blocks, back to box size. */
    public static double[][][][] videoPatches(double[][][][] noisy, int t, int pt, int p, double[][] into,
            double[] intoBias, TransformerBlock.Weights[] blocks, double[][] back, double[] backBias) {
        double[][] x = ImagePatches.linear(patches(noisy, pt, p), into, intoBias);
        double[] mark = DiffusionTransformer.time(t, x[0].length);
        for (double[] row : x) {
            for (int c = 0; c < row.length; c++) {
                row[c] += mark[c];
            }
        }
        double[][] out = ImagePatches.linear(PatchTransformer.encode(x, blocks), back, backBias);
        return join(out, pt, noisy[0].length / p, noisy[0][0].length / p, p);
    }
}
```

## On the shelf

`torch.Tensor.unfold` once along time, height and width.

## Referee

`BkVideoPatches`: the cut written number by number from its index formula and the guess written again; every number lands in place and join gives it back; bad frame counts and sides are refused; the guess agrees with and without blocks; the first frame sees the last; 2048 boxes, 4194304 pairs, 540672 factored.
