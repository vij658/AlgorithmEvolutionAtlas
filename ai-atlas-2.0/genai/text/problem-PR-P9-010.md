<!-- V1 · 2026-12-23 16:03 CST -->
# PR-P9-010 · Boxes across frames

## The ask

A video model cuts a clip into boxes that reach across two frames. On a toy clip of 4 frames of 4 by 4 pixels, cut boxes of 2 frames by 2 by 2 pixels and join them again. For a clip of 16 frames of 256 by 256 colour pixels, with p = 16 and two frames a box, how long is a box, and how do full and factored attention compare? What happens at 32 frames?

## The walk

B-video-patches cuts the clip into boxes in time, row and column, maps each box to a vector, and runs the attention of the diffusion transformer over all of them at once, so that frames are denoised together and do not flicker.

## The answer

```java
import atlas.*;

public class ClipBoxes {
    public static void main(String[] args) {
        double[][][][] clip = new double[4][4][4][1];
        for (int t = 0; t < 4; t++) {
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 4; x++) {
                    clip[t][y][x][0] = 100 * t + 10 * y + x;
                }
            }
        }
        double[][] boxes = VideoPatches.patches(clip, 2, 2);
        System.out.println(boxes.length + " boxes of " + boxes[0].length);
        System.out.println(java.util.Arrays.toString(boxes[0]));
        System.out.println(java.util.Arrays.deepEquals(clip, VideoPatches.join(boxes, 2, 2, 2, 2)));
    }
}
```

Each pixel holds 100 times its frame plus 10 times its row plus its column, so a box shows where it came from. The program prints 8 boxes of 8 numbers. The first box reads 0, 1, 10, 11 from frame 0 and then 100, 101, 110, 111 from frame 1: one square, two frames. Joining the boxes gives back the clip exactly.

For the real clip a box holds 1536 numbers (drill DR-P9-041). There are 2048 boxes, and full attention scores 4194304 pairs per head and layer (drill DR-L9b-007). Attending within each frame and then along time scores 540672 (drill DR-P9-042), 7.76 times fewer (drill DR-P9-043).

Doubling the clip to 32 frames makes full attention 16777216 pairs (drill DR-P9-044), four times as many, while the factored form needs 1114112 (drill DR-P9-045), about twice. The longer the clip, the more the factored form is worth. It has a cost: a box no longer sees every other box in one step, so motion across both space and time takes two steps to connect.
