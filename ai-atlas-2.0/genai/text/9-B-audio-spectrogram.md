<!-- V2 · 2026-12-23 15:51 CST -->
# B-audio-spectrogram · Sound as a picture of frequencies

Layer 9 · level 1 · keep or derive: KEEP

## The pressure

A recording is one long row of pressure readings, many thousands for each second. A single reading says nothing about pitch, and attention over all of them would score billions of pairs.

## The block

**Picture.** Look at the sound through a short window, then slide the window on. In each window, measure how strongly each pitch is present. Stack the windows side by side: time runs one way, pitch the other.

**Rule.** `S[f][k] = |Σ_i w(i) · x[f·hop + i] · e^(−2πi·k·i/n)|` for frame f, frequency index k = 0..n/2, window length n and window weights w that fade to zero at the ends. S is (frames × n/2+1), frames = 1 + floor((samples − n)/hop). Column k stands for k·rate/n cycles per second. The imaginary unit in e is not the sample index i.

**Cost.** frames × (n/2+1) × 2n multiply-adds when written as filters; a fast Fourier transform gets the same numbers with on the order of frames × n·log2 n.

**Breaks when.** a tone lies above half the sample rate, since it then gives the same magnitudes as a lower tone; or the task needs the exact wave back, because the magnitude drops the phase.

**Unlocks.** B-speech-to-text, B-audio-codec-tokens.

## Logic, Fact and Story

**Logic** Each column is two fixed filters, a windowed cosine and a windowed sine, slid along the signal with a stride of hop: that is ai/B-convolution with weights chosen rather than learned. Taking the length of the pair makes the result nearly indifferent to where in its cycle the tone started. A longer window separates close pitches better, rate/n apart, and blurs the moment at which they happen. The log of S is usually fed to models, because loudness differs by ratios.

**Fact** F-S2-068: Whisper turns audio at 16 kHz into an 80-channel log Mel spectrogram, with 25 millisecond windows stepped by 10 milliseconds, as of 2026-12-23. A Mel scale merges the columns into bands that widen with pitch; this class stops before that step.

**Story** [label: unknown] Describing a signal by the waves that add up to it is far older than machine learning. Who first fed such pictures to a network is not settled here.

## In numbers

One second at 16000 samples with n = 400 and hop = 160 gives 98 frames (drill DR-L9b-001) of 201 columns each. In the program a 1000 cycle tone sampled 8000 times a second with n = 64 peaks in column 8, and a 7000 cycle tone gives the same magnitudes to within rounding.

## In code

Uses: none

```java
package atlas;

/** Slide fixed cosine and sine filters along the sound and keep the strength of each frequency. */
public class AudioSpectrogram {
    /** A one-dimensional strided convolution: one output per place where the whole kernel fits. */
    public static double[] filter(double[] wave, double[] kernel, int hop) {
        if (wave.length < kernel.length || hop < 1) {
            throw new IllegalArgumentException("need at least one full frame and a positive hop");
        }
        double[] out = new double[1 + (wave.length - kernel.length) / hop];
        for (int f = 0; f < out.length; f++) {
            for (int i = 0; i < kernel.length; i++) {
                out[f] += kernel[i] * wave[f * hop + i];
            }
        }
        return out;
    }

    /** Result is (frames x n/2+1); column k is the strength at k * rate / n cycles per second. */
    public static double[][] audioSpectrogram(double[] wave, int n, int hop) {
        double[][] out = null;
        for (int k = 0; k <= n / 2; k++) {
            double[] cos = new double[n];
            double[] sin = new double[n];
            for (int i = 0; i < n; i++) {
                double window = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / n);
                cos[i] = window * Math.cos(2 * Math.PI * k * i / n);
                sin[i] = window * Math.sin(2 * Math.PI * k * i / n);
            }
            double[] re = filter(wave, cos, hop);
            double[] im = filter(wave, sin, hop);
            if (out == null) {
                out = new double[re.length][n / 2 + 1];
            }
            for (int f = 0; f < re.length; f++) {
                out[f][k] = Math.hypot(re[f], im[f]);
            }
        }
        return out;
    }

    /** Loudness is heard by ratios, so models are usually fed the log; floor keeps silence finite. */
    public static double[][] log(double[][] spectrogram, double floor) {
        double[][] out = new double[spectrogram.length][spectrogram[0].length];
        for (int f = 0; f < out.length; f++) {
            for (int k = 0; k < out[f].length; k++) {
                out[f][k] = Math.log(spectrogram[f][k] + floor);
            }
        }
        return out;
    }
}
```

## On the shelf

`torch.stft`.

## Referee

`BkAudioSpectrogram`: every value against the windowed sum written out directly; the frame and column counts; the same strength for a tone whatever its phase, where a cosine-only variant fails; column spacing rate/n; 7000 cycles folding onto 1000 at 8000 samples a second; the log; the page numbers 98 and 201.
