<!-- V1 · 2026-12-23 16:03 CST -->
# PR-P9-008 · How long is a voice note

## The ask

A voice note lasts 30 seconds at 16000 samples a second. The spectrogram uses windows of 400 samples moved 160 at a time, and the speech model stacks frames in twos before its encoder. How many frames and numbers does the spectrogram hold, how far apart are its frequency columns, and how many positions and attention pairs does the encoder see?

## The walk

B-audio-spectrogram turns the wave into frames of frequency strengths. B-speech-to-text stacks and maps the frames, runs an encoder with no mask over them, and lets a decoder write the words while it attends to the result.

## The answer

```java
import atlas.*;

public class VoiceNote {
    public static void main(String[] args) {
        double[] wave = new double[30 * 16000];
        double[][] s = AudioSpectrogram.audioSpectrogram(wave, 400, 160);
        System.out.println(s.length + " frames of " + s[0].length);
        double[][] into = new double[8][2 * s[0].length];
        double[][] x = SpeechToText.frames(wave, 400, 160, 2, into);
        System.out.println(x.length + " positions of " + x[0].length);
    }
}
```

The note gives 2998 frames (drill DR-P9-031), not the round 3000 of the block page: the last window must fit inside the wave. Each frame has 201 columns, so the spectrogram holds 602598 numbers (drill DR-P9-032), more than the 480000 samples. A spectrogram does not save numbers; it puts them in a shape where neighbouring sounds look alike. The columns are 40 cycles a second apart (drill DR-P9-033), so the last column stands for half the sample rate.

Stacking in twos gives 1499 encoder positions (drill DR-P9-034); the program prints the same, at a made-up width of 8. Every position sees every other, so each head of each encoder block scores 2247001 pairs (drill DR-P9-035). This is paid once per clip: the decoder then attends to the same result for every word it writes.

The first way the block breaks also shows here. A clip longer than the longest one seen in training gives more positions than the model has learned to use, so cut long notes into pieces of the trained length before encoding.
