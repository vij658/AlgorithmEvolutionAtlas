// V1 · 2026-12-23 15:34 CST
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
