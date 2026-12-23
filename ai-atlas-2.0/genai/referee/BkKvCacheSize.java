// V1 · 2026-12-23 15:36 CST
import atlas.KvCache;
import atlas.KvCacheSize;
import java.util.Random;

// Model: the cache is walked number by number (layer, key-value head, token, key or value, coordinate) and each
// number's bits are laid end to end. Capacity is found by placing one sequence after another.
// 1. numbers and kvCacheSize equal the walk for all small shapes and 1 to 32 bits.
// 2. A batch of s costs s times one; q query heads sharing k key-value heads cost q / k times less.
// 3. held() on a real KvCache of one head is the formula with one layer and one head.
// 4. sequences() equals the count placed. 5. Page numbers: 2147483648, 536870912, 63.
// Left out: what a real allocator or serving stack stores.
public class BkKvCacheSize {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-kv-cache-size " + what);
            System.exit(1);
        }
        checks++;
    }


    static long walk(int layers, int heads, int width, int tokens, int bits) {
        long at = 0;
        for (int l = 0; l < layers; l++) {
            for (int h = 0; h < heads; h++) {
                for (int t = 0; t < tokens; t++) {
                    for (int which = 0; which < 2; which++) {
                        for (int c = 0; c < width; c++) {
                            at += bits;
                        }
                    }
                }
            }
        }
        long bytes = 0;
        while (bytes * 8 < at) {
            bytes++;
        }
        return bytes;
    }

    public static void main(String[] args) {
        for (int layers = 1; layers <= 3; layers++) {
            for (int heads = 1; heads <= 4; heads++) {
                for (int width = 1; width <= 4; width++) {
                    for (int tokens = 0; tokens <= 6; tokens++) {
                        check(KvCacheSize.numbers(layers, heads, width, tokens)
                                == walk(layers, heads, width, tokens, 8), "numbers");
                        for (int bits = 1; bits <= 32; bits++) {
                            check(KvCacheSize.kvCacheSize(layers, heads, width, tokens, bits)
                                    == walk(layers, heads, width, tokens, bits), "bytes");
                        }
                    }
                }
            }
        }
        for (int k = 1; k <= 8; k++) {
            for (int group = 1; group <= 8; group++) {
                long shared = KvCacheSize.kvCacheSize(2, k, 8, 10, 16);
                check(KvCacheSize.kvCacheSize(2, k * group, 8, 10, 16) == group * shared, "sharing");
                long batch = 0;
                for (int s = 1; s <= group; s++) {
                    batch += shared;
                    check(batch == KvCacheSize.kvCacheSize(2, k, 8, 10L * s, 16), "batch");
                }
            }
        }
        Random r = new Random(12345L);
        for (int d = 1; d <= 5; d++) {
            KvCache.Cache cache = new KvCache.Cache();
            double[][] w = new double[d][d];
            for (int t = 1; t <= 20; t++) {
                double[] x = new double[d];
                x[r.nextInt(d)] = 1;
                KvCache.kvCache(cache, x, w, w, w);
                check(KvCacheSize.held(cache) == KvCacheSize.numbers(1, 1, d, t), "held");
            }
        }
        for (int memory = 0; memory <= 60; memory++) {
            for (int weights = 0; weights <= 40; weights++) {
                for (int one = 1; one <= 9; one++) {
                    int fit = 0;
                    for (int used = weights + one; used <= memory; used += one) {
                        fit++;
                    }
                    check(KvCacheSize.sequences(memory, weights, one) == fit, "fit");
                }
            }
        }
        long wide = KvCacheSize.kvCacheSize(32, 32, 128, 4096, 16);
        long grouped = KvCacheSize.kvCacheSize(32, 8, 128, 4096, 16);
        long fit = KvCacheSize.sequences(48_000_000_000L, 14_000_000_000L, grouped);
        check(wide == 2147483648L && grouped == 536870912L && fit == 63, "page");
        System.out.println("OK B-kv-cache-size checks=" + checks);
        if (args.length > 0) {
            System.out.println(wide + " " + grouped + " " + fit);
        }
    }
}
