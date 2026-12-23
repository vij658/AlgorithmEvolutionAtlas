<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-005 · Attention that never writes its score table, and one that forgets on purpose

## The ask

A model reads 8192 tokens with head width 128, two bytes a number. Assume, as design choices and not measurements, a machine of 10^14 operations and 10^12 bytes a second. How much slow memory does attention move when the full table of scores is written out and read back, against tiles of 256 queries that keep their scores near the processor? Do the two give the same answer? Then: a conversation runs to 32768 tokens in a model of 32 layers and 8 key-value heads of width 128. What does a window of 1024 positions save, and what does it give up?

## The walk

B-tiled-attention goes through the keys one tile at a time with a running softmax, so the scores are never stored. B-window-attention keeps only the last positions in the cache. B-kv-cache-size gives the bytes of a cache of any length.

## The answer

```java
import atlas.*;

public class NoScoreMatrix {
    public static void main(String[] args) {
        double[][] x = {{1, 0}, {0, 1}, {1, 1}, {2, 0}, {0, 2}};
        double[][] full = CausalMask.causalAttention(x, x, x);
        double[][] tiled = TiledAttention.tiledAttention(x, x, x, 2);
        double most = 0;
        for (int i = 0; i < x.length; i++) {
            for (int c = 0; c < 2; c++) {
                most = Math.max(most, Math.abs(full[i][c] - tiled[i][c]));
            }
        }
        System.out.println(most);
        long n = 8192;
        long stored = TiledAttention.storedBytes(n, 128, 2), tiles = TiledAttention.tiledBytes(n, 128, 2, 256);
        System.out.println(stored + " " + tiles);
        System.out.println(TiledAttention.seconds(n, 128, stored, 1e14, 1e12) + " " + TiledAttention.seconds(n, 128, tiles, 1e14, 1e12));
        KvCache.Cache cache = new KvCache.Cache();
        double[][] one = {{1, 0}, {0, 1}};
        for (int t = 0; t < 10; t++) {
            WindowAttention.windowAttention(cache, x[t % 5], 4, one, one, one);
        }
        System.out.println(cache.length() + " " + WindowAttention.reach(32, 1024));
        System.out.println(KvCacheSize.kvCacheSize(32, 8, 128, 1024, 16) + " " + KvCacheSize.kvCacheSize(32, 8, 128, 32768, 16));
    }
}
```

On five small tokens, the tiled result and the plain causal result differ only in the last digit: the program prints a gap at the size of rounding. The order of the sums changed; the answer did not.

With the scores stored, attention moves 276824064 bytes (drill DR-P5-023) and takes at least 0.000277 seconds, set by reading (drill DR-P5-025). With tiles it moves 138412032 bytes (drill DR-P5-024), and the floor drops to about 0.000172 seconds, now set by arithmetic (drill DR-P5-026). Half the traffic is gone, and the other half is the keys and values themselves, read once per tile.

With a window of 1024, the program's cache holds 4 entries after 10 tokens with a window of 4: it stops growing. For the real model the cache stays at 134217728 bytes (drill DR-P5-028), where the full conversation would need 4294967296 (drill DR-P5-029). The cost: a token can no longer look straight at anything older than the window. Through 32 stacked layers, information can still travel 32736 positions back, one window per layer (drill DR-P5-027), but only as far as each layer chose to carry it. A fact said once at the start of a long talk may be lost.
