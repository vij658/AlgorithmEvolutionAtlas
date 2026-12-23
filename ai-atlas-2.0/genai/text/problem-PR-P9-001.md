<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-001 · Tiles before attention

## The ask

A colour picture is 256 by 256 pixels with 3 channels. The model width is 768 and the hidden width of each block is 3072; both are choices for this exercise. Cut the picture into patches of side 16. How many patches are there, how long is each, what does the map that turns a patch into a vector weigh, and what does attention pay at side 16 against side 32? Then show on a tiny picture that cutting and joining again loses nothing.

## The walk

B-image-patches cuts the squares and maps each to a vector of the model width. B-patch-transformer adds position marks and runs blocks with no mask over the row of patch vectors, so the number of patches sets the size of every attention table.

## The answer

```java
import atlas.*;

public class TileCount {
    public static void main(String[] args) {
        double[][][] picture = new double[4][4][1];
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                picture[y][x][0] = 4 * y + x;
            }
        }
        double[][] tiles = ImagePatches.patches(picture, 2);
        System.out.println(tiles.length + " tiles of " + tiles[0].length);
        System.out.println(java.util.Arrays.toString(tiles[1]));
        double[][][] back = ImagePatches.join(tiles, 2, 2, 2);
        System.out.println(java.util.Arrays.deepEquals(picture, back));
        double[][] w = {{1, 0, 0, 0}, {0, 0, 0, 1}};
        double[][] rows = PatchTransformer.encode(ImagePatches.linear(tiles, w, new double[2]),
                new TransformerBlock.Weights[0]);
        System.out.println(rows.length + " rows of " + rows[0].length);
    }
}
```

The tiny picture holds the numbers 0 to 15, row by row. The program prints 4 tiles of 4 numbers; the second tile, top right, reads 2, 3, 6 and 7; joining the tiles gives back the same picture; and with no blocks the patch transformer returns one row per tile, here 4 rows of width 2.

The real picture gives 256 patches (drill DR-P9-001), each of 768 numbers (drill DR-P9-002). The patch map has 590592 weights (drill DR-P9-003). That figure holds for a picture of any size, because the same map serves every tile.

Each head of each block scores 65536 pairs at side 16 (drill DR-P9-004) and 4096 at side 32 (drill DR-P9-005). One block over the 256 patches costs 1912602624 multiply-adds (drill DR-P9-006), by the cost line of B-patch-transformer.

So the patch side is the first dial of an image model. Doubling it divides the pairs by 16 but merges four tiles into one vector, and detail smaller than a patch must then survive the single linear map.
