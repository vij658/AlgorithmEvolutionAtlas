<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-008 · The same long instructions for every user

## The ask

Every request starts with the same 1200 tokens of instructions, then 50 tokens of its own, and gets a 200-token answer. The cache is kept in blocks of 16 tokens. What does a second request reuse, and how much work is left? With three replicas and six requests, what does routing by prefix save, if a replica may take a request only while it is at most 2 requests busier than the idlest? Last: on a shared machine, a decoding step of 0.02 seconds sometimes has a 4000-token prompt read in front of it. Assume a model of 8 billion weights in two bytes, a machine of 2 x 10^15 operations and 3 x 10^12 bytes a second, 131072 bytes of cache a token and a link of 25 x 10^9 bytes a second. What does splitting prompt reading and writing onto separate machines change?

## The walk

B-prefix-cache stores the keys and values of whole blocks, named by every token up to the end of the block. B-cache-aware-routing sends a request to the replica that already holds most of its prompt, within a limit on uneven load. B-split-prefill-serving reads prompts on one set of machines and writes answers on another, moving the cache between them.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class WarmPrefix {
    static int[] prompt(int user) {
        int[] p = new int[1250];
        for (int i = 0; i < 1200; i++) p[i] = i % 97;
        for (int i = 1200; i < 1250; i++) p[i] = 100 + user * 50 + i;
        return p;
    }

    public static void main(String[] args) {
        PrefixCache one = new PrefixCache(16, 1000);
        System.out.println(one.prefixCache(prompt(0)) + " " + one.prefixCache(prompt(1)));
        System.out.println(PrefixCache.positions(1250, 200, 0) + " " + PrefixCache.positions(1250, 200, 1200));
        CacheAwareRouting router = new CacheAwareRouting(3, 16, 1000, 2);
        for (int u = 0; u < 6; u++) {
            System.out.print(Arrays.toString(router.cacheAwareRouting(prompt(u))) + " ");
        }
        System.out.println(Arrays.toString(router.load));
        long w = 8_000_000_000L;
        System.out.println(SplitPrefillServing.sharedGap(0.02, 4000, w, 2, 2e15, 3e12) + " " + SplitPrefillServing.transfer(4000, 131072, 25e9)
                + " " + SplitPrefillServing.splitPrefillServing(4000, w, 2, 2e15, 3e12, 131072, 25e9));
    }
}
```

The first request reuses nothing; the second reuses all 1200 tokens of the instructions, which end on a block boundary. Its work falls from 1449 positions per layer (drill DR-P5-046) to 249 (drill DR-P5-047).

With routing, the program sends the first three requests to replica 0 and the next three to replica 1, because replica 0 is then more than 2 busier than the idle replica 2. Four requests find their prefix warm, so the six prompts cost 2700 positions (drill DR-P5-048) instead of 7500 with every replica cold (drill DR-P5-049). Replica 2 stays empty: the slack decides how much evenness is traded for reuse.

On a shared machine, a writer mid-answer sees one gap of 0.052 seconds when the long prompt is read in front of its step (drill DR-P5-050), against 0.02 normally. Split, the writers never see that gap, and the new request waits about 0.053 seconds for its first token: reading plus shipping the cache (drill DR-P5-051). The cost is the link and a second pool of machines to keep busy.
