<!-- V2 · 2026-12-23 16:00 CST -->
# B-text-conditioning · Steering generation with words

Layer 9 · level 5 · keep or derive: DERIVE

## The pressure

A diffusion model trained on pictures alone makes some likely picture. Nothing in its input can carry the request for a red bicycle.

## The block

**Picture.** Turn the words into vectors. Inside the denoiser, every small cell of the noisy code asks those vectors what belongs in its place, adds the answer to itself and then guesses the noise.

**Rule.** `h = x + CrossAttention(x, T)`, `guess = rest(h, t)`, with x the noisy code as (cells × m), T the text vectors as (words × e) and W_q: (dk × m), W_k: (dk × e), W_v: (m × e). Training noises the code of a captioned picture and gives the model its caption.

**Cost.** cells × words scores per attention head, layer and sampling step, on top of the denoiser.

**Breaks when.** changing the words leaves the guess unchanged, which means the text is ignored; or captions were not paired with their pictures in training.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Start from B-latent-diffusion. Its sampler calls a model on a noisy vector and a step, so the words must travel inside that model. There are as many words as there are and as many cells as there are, with no one-to-one match, which is exactly the case B-cross-attention handles. The loss is unchanged: the squared miss of the noise. To push harder toward the request, run the model with and without the words and combine the two guesses as in B-guidance-strength. A real network repeats the reading step in many layers; this class does it once.

**Fact** F-S2-041: latent diffusion added cross-attention layers to the denoising network so that text or bounding boxes can steer what image is made, as of 2026-12-23.

**Story** [label: documented] The latent diffusion paper of 2021 used cross-attention as its general socket for conditions [src: src-rombach-2021].

## In numbers

With 4096 code cells, 20 words and 50 steps, one head in one layer forms 4096000 scores over a whole generation (drill DR-L9b-005). In the program, two different texts give different guesses, and a zero W_v gives back x exactly.

## In code

Uses: `CrossAttention`, `DenoisingObjective`, `LatentDiffusion`

```java
package atlas;

/** Inside the denoiser, every cell of the noisy code asks the words what belongs there. */
public class TextConditioning {
    /** x is (cells x m) laid out as one vector, text is (words x e); wq (dk x m), wk (dk x e), wv (m x e). */
    public static double[] attend(double[] x, double[][] text, int m, double[][] wq, double[][] wk,
            double[][] wv) {
        double[][] cells = new double[x.length / m][m];
        for (int i = 0; i < x.length; i++) {
            cells[i / m][i % m] = x[i];
        }
        double[][] read = CrossAttention.crossAttention(cells, text, wq, wk, wv);
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] + read[i / m][i % m];
        }
        return out;
    }

    /** A denoiser that has read the words: the sampler and the loss take it like any other model. */
    public static DenoisingObjective.Model model(DenoisingObjective.Model rest, double[][] text, int m,
            double[][] wq, double[][] wk, double[][] wv) {
        return (x, t) -> rest.guess(attend(x, text, m, wq, wk, wv), t);
    }

    /** Generation from noise, steered by text; the other arguments are those of latent diffusion. */
    public static double[][][] textConditioning(double[] start, int[] steps, double[] keep,
            DenoisingObjective.Model model, double[][] dec, int k, int rows, int cols, double size) {
        return LatentDiffusion.latentDiffusion(start, steps, keep, model, dec, k, rows, cols, size);
    }
}
```

## On the shelf

`torch.nn.MultiheadAttention` with the code as query and the text as key and value.

## Referee

`BkTextConditioning`: the reading step and a whole generation written again; attend, the loss and the pictures agree; a zero W_v gives back x and makes the words ignored; two texts give different guesses and pictures; word order alone changes nothing; one generation of 50 steps over 4096 cells and 20 words forms 4096000 scores, counted.
