<!-- V1 · 2026-12-23 16:03 CST -->
# PR-P9-009 · Speak as fast as it plays

## The ask

A codec names each chunk of sound by one row of each of several code books. On a toy codec with chunks of 2 samples and two books of three rows, name the wave 5, 3, 9, minus 1 and rebuild it, then try the chunk 6, 6. For a real codec at 24000 samples a second and chunks of 320, how many ids a second must the speaking model write with eight books or four, and how long may one model call take?

## The walk

B-audio-codec-tokens names a chunk by the nearest row of the first book, then names what is left over with the next. B-text-to-speech writes those ids after the text, one model call per id, and the codec turns them back into sound.

## The answer

```java
import atlas.*;

public class CodecIds {
    public static void main(String[] args) {
        double[][] same = {{1, 0}, {0, 1}};
        double[][][] books = {{{0, 0}, {4, 4}, {8, 0}}, {{0, 0}, {1, -1}, {-1, 1}}};
        double[] wave = {5, 3, 9, -1};
        int[][] ids = AudioCodecTokens.audioCodecTokens(wave, 2, same, books);
        System.out.println(java.util.Arrays.deepToString(ids));
        System.out.println(java.util.Arrays.toString(AudioCodecTokens.decode(ids, same, books)));
        int[][] odd = AudioCodecTokens.audioCodecTokens(new double[] {6, 6}, 2, same, books);
        System.out.println(java.util.Arrays.deepToString(odd));
        System.out.println(java.util.Arrays.toString(AudioCodecTokens.decode(odd, same, books)));
        System.out.println(TextToSpeech.token(100, 3, 1, 2));
    }
}
```

The first chunk is named row 1 of the first book, (4, 4), and its rest (1, minus 1) is row 1 of the second. The second chunk is row 2, (8, 0), then row 1 again. Both rebuild exactly. The chunk (6, 6) takes (4, 4) and leaves (2, 2), which no row of the second book is near, so it keeps row 0 and rebuilds as (4, 4), a squared miss of 8 (drill DR-P9-040). Books learned on other sound fail the same way. With 100 text ids and books of 3 rows, row 2 of book 1 is model id 105, so the two kinds of id never collide.

The real codec writes 600 ids a second with eight books (drill DR-P9-036) and 300 with four (drill DR-P9-037). At four books with 10 bits each that is 3000 bits a second (drill DR-P9-039). To speak as fast as the sound plays with eight books, each call may take at most 1.67 milliseconds (drill DR-P9-038), and the calls grow longer as the context fills unless keys and values are kept. Fewer books halve the calls but give rougher sound.
