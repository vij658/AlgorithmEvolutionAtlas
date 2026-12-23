<!-- V2 · 2026-12-23 15:55 CST -->
# B-cache-aware-routing · Sending a request where its prefix is warm

Layer 5 · level 14 · keep or derive: DERIVE

## The pressure

One replica keeps a shared prefix after computing it once. With four replicas and a balancer that ignores content, each of them computes it, and each holds its own copy.

## The block

**Picture.** Several kitchens, each with some sauces already made. Send an order to the kitchen that has its sauce, unless that kitchen already has a long line.

**Rule.** `eligible = replicas with load ≤ lowest load + slack`; `choose the eligible one with the longest cached prefix, then the lower load`.

**Cost.** one prefix match per eligible replica, and an index of what each holds, which may be out of date.

**Breaks when.** one prefix is very popular and slack is large: all requests pile on one replica. Test it with the largest load minus the smallest, which choices alone, with nothing finishing, keep at most slack + 1.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-prefix-cache saves work only where the blocks are. B-continuous-batching lets a replica take a request at any step, so the choice of replica is free at arrival. The two aims pull apart: slack 0 is plain least-loaded routing with cache as a tie-break, and a huge slack is routing by content alone. Hashing the opening tokens, as in aws/B-consistent-hashing, is cheaper but cannot see load without an extra bound.

**Fact** F-S1-058: Preble scheduled requests across many GPUs by weighing reuse of cached prompt state against balance of load, as of 2026-12-23.

**Story** [label: documented] The Preble work treats cache reuse and load as one scheduling choice [src: src-srivatsa-2024].

## In numbers

Eight requests of 1050 tokens share 1000; four replicas, blocks of 16, none finishing. Slack 0 computes 8·1050 − 4·992 = 4432 positions of prompt, loads 2 each (drill DR-L5b-017). Slack 2 computes 3440 with loads 3, 3, 2, 0. Slack 100 computes 1456, with all 8 on one replica (drill DR-L5b-018).

## In code

Uses: `PrefixCache`

```java
package atlas;

/** Choose the replica holding most of the prompt, among those not much busier than the idlest. */
public class CacheAwareRouting {
    public final PrefixCache[] caches;
    public final int[] load;
    private final int slack;

    public CacheAwareRouting(int replicas, int blockTokens, int capacity, int slack) {
        caches = new PrefixCache[replicas];
        for (int r = 0; r < replicas; r++) {
            caches[r] = new PrefixCache(blockTokens, capacity);
        }
        load = new int[replicas];
        this.slack = slack;
    }

    /** Returns {replica, tokens reused}; the request then counts in that replica's load. */
    public int[] cacheAwareRouting(int[] prompt) {
        int idlest = Integer.MAX_VALUE;
        for (int l : load) {
            idlest = Math.min(idlest, l);
        }
        int best = -1;
        int bestMatch = -1;
        for (int r = 0; r < load.length; r++) {
            if (load[r] > idlest + slack) {
                continue;
            }
            int match = caches[r].match(prompt);
            if (match > bestMatch || match == bestMatch && load[r] < load[best]) {
                best = r;
                bestMatch = match;
            }
        }
        load[best]++;
        return new int[] {best, caches[best].prefixCache(prompt)};
    }

    public void done(int replica) {
        load[replica]--;
    }
}
```

## On the shelf

No NumPy or PyTorch name. It refines aws/B-load-balancer. On AWS: Amazon SageMaker endpoints.

## Referee

`BkCacheAwareRouting`: the router replayed by hand, each replica's reuse read from the prompts it served, on seeded streams with and without finishes; with nothing finishing the busiest minus the idlest stays at most slack + 1; the page numbers 4432, 3440 and 1456 with their loads.
