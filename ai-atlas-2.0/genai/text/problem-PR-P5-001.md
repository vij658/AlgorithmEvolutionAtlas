<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-001 · Why a cache makes writing affordable

## The ask

A model of 7 billion weights, stored in two bytes each, reads a prompt of 2000 tokens and writes 300 more. It has 32 layers and 8 key-value heads of width 128. Assume, as design choices and not measurements, a machine that does 10^14 operations a second and reads 10^12 bytes a second from memory. How much work does a cache save, what does it cost in bytes, and what limits the speed of writing?

## The walk

B-prefill-and-decode splits the job in two: one pass reads the prompt, then each new token needs a pass of its own. B-kv-cache keeps the keys and values of every token already seen, so a pass works only on the new token. B-kv-cache-size turns that store into bytes. B-decode-bandwidth-limit says why one token at a time leaves the machine waiting on memory.

## The answer

```java
import atlas.*;

public class CacheMakesWriting {
    public static void main(String[] args) {
        long n = 2000, m = 300;
        System.out.println(KvCache.positionsWithout(n, m) + " " + KvCache.positionsWith(n, m));
        System.out.println(KvCacheSize.kvCacheSize(32, 8, 128, n + m, 16));
        long weights = 7_000_000_000L;
        double rate = 1e14, bandwidth = 1e12;
        System.out.println(PrefillAndDecode.passFloor(n, weights, 2, rate, bandwidth));
        for (long batch : new long[] {1, 64, 200}) {
            System.out.println(batch + " " + DecodeBandwidthLimit.decodeBandwidthLimit(batch, weights, 2, rate, bandwidth)
                    + " " + DecodeBandwidthLimit.limit(batch, weights, 2, rate, bandwidth));
        }
        KvCache.Cache cache = new KvCache.Cache();
        double[][] one = {{1, 0}, {0, 1}};
        for (double[] x : new double[][] {{1, 0}, {0, 1}, {1, 1}}) {
            KvCache.kvCache(cache, x, one, one, one);
        }
        System.out.println(KvCacheSize.held(cache) + " " + KvCacheSize.numbers(1, 1, 2, 3));
    }
}
```

Without a cache, each new token puts every earlier position through every layer again: 644850 positions per layer (drill DR-P5-001). With it, the prompt goes through once and then each new token but the last once: 2299 positions (drill DR-P5-002). The price is memory: the keys and values of the 2300 tokens take 301465600 bytes (drill DR-P5-003). The small cache in the program holds 12 numbers, as the formula says for one layer, one head of width 2 and three tokens (drill DR-P5-008).

Reading the prompt takes at least 0.28 seconds, and there arithmetic sets the pace (drill DR-P5-004). Writing is the other way round. Each step reads all the weights to make one token, so one sequence gets at most about 71.4 tokens a second (drill DR-P5-005), and the program reports that memory is the limit. Sharing each read among 64 sequences raises the ceiling to about 4571 tokens a second, still limited by memory (drill DR-P5-006). Only past the balance point does arithmetic take over: at 200 sequences the ceiling is about 7143 tokens a second (drill DR-P5-007). This is why servers batch many users, and why the cache, which grows with every user, becomes the next limit.
