// V1 · 2026-12-22 04:38 CST
import java.util.*;

/**
 * Referee for B-consistent-hashing.
 * Keys and stores sit on one ring of positions; a key belongs to the first store point at or after it, going round.
 * What the block says, and what is checked here:
 *  1. a joining store takes keys only; no key moves between two old stores, and about 1 in n+1 keys move
 *     (placing by key mod n instead moves about n in n+1);
 *  2. a leaving store gives away only its own keys, and they spread over the survivors;
 *  3. one point per store leaves the largest share near 2.9 times the average at 10 stores (the expected largest of
 *     10 random arcs is H10 / 10 of the ring, H10 = 2.929);
 *  4. 100 points per store bring the spread of the shares to about 1 / sqrt(100) = 10 percent;
 *  5. a store with twice the points takes about twice the share.
 * Fixed seeds; the hash is the splitmix64 finaliser, so every run gives the same numbers.
 */
public class BkConsistentHashing {
    static long mix(long z) {
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static final long RING = 1L << 62;                       // positions are 0 .. RING-1

    static long pos(long x) { return mix(x) >>> 2; }

    /** A ring is a sorted map from point position to the store that owns the point. */
    static TreeMap<Long, Integer> ring(int[] pointsPerStore, long seed) {
        TreeMap<Long, Integer> r = new TreeMap<>();
        int total = 0;
        for (int s = 0; s < pointsPerStore.length; s++) {
            for (int p = 0; p < pointsPerStore[s]; p++) r.put(pos(seed * 1_000_003L + s * 10_007L + p * 31L + 17), s);
            total += pointsPerStore[s];
        }
        if (r.size() != total) throw new IllegalStateException("two points share a position");
        return r;
    }

    static int ownerOf(TreeMap<Long, Integer> r, long keyPos) {
        Map.Entry<Long, Integer> e = r.ceilingEntry(keyPos);
        return (e != null ? e : r.firstEntry()).getValue();
    }

    /** Exact share of the ring that each store owns (the arc before each point belongs to that point's store). */
    static double[] shares(TreeMap<Long, Integer> r, int stores) {
        double[] sh = new double[stores];
        long prev = r.lastKey() - RING;
        for (Map.Entry<Long, Integer> e : r.entrySet()) {
            sh[e.getValue()] += (double) (e.getKey() - prev) / RING;
            prev = e.getKey();
        }
        return sh;
    }

    static int[] uniform(int stores, int points) {
        int[] a = new int[stores];
        Arrays.fill(a, points);
        return a;
    }

    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void fail(String why) {
        System.out.println("FAIL B-consistent-hashing " + why);
        System.exit(1);
    }

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) fail(why);
    }

    public static void main(String[] args) {
        final int K = 100_000;
        long[] key = new long[K];
        for (int i = 0; i < K; i++) key[i] = pos(0xABCDEFL + i);

        // 1. joins: 3 to 19 stores become 4 to 20, 100 points per store
        double sumScaled = 0;
        int joins = 0;
        for (int n = 3; n <= 19; n++) {
            TreeMap<Long, Integer> before = ring(uniform(n, 100), 5);
            TreeMap<Long, Integer> after = ring(uniform(n + 1, 100), 5);   // same points for the old stores, plus the new store's
            int moved = 0, movedMod = 0;
            for (int i = 0; i < K; i++) {
                int a = ownerOf(before, key[i]), b = ownerOf(after, key[i]);
                if (a != b) {
                    moved++;
                    need(b == n, "n=" + n + " key moved between two old stores");
                }
                if ((int) Long.remainderUnsigned(key[i], n) != (int) Long.remainderUnsigned(key[i], n + 1)) movedMod++;
                checks++;
            }
            double f = (double) moved / K, fMod = (double) movedMod / K, ideal = 1.0 / (n + 1);
            need(Math.abs(f - ideal) <= 0.4 * ideal, "n=" + n + " moved " + f + " against about " + ideal);
            need(fMod > 0.6 && f < fMod / 2, "n=" + n + " the ring should move far fewer keys than mod: " + f + " against " + fMod);
            sumScaled += f / ideal;
            joins++;
        }
        notes.append("mean moved share over joins, scaled by n+1: " + sumScaled / joins + "\n");
        need(Math.abs(sumScaled / joins - 1.0) <= 0.05, "over all joins the mean moved share is not 1 in n+1");

        // 2. a leave: store 4 of 10 goes; only its keys move, and they land on several survivors
        TreeMap<Long, Integer> ten = ring(uniform(10, 100), 9);
        TreeMap<Long, Integer> nine = new TreeMap<>(ten);
        nine.values().removeIf(s -> s == 4);
        int[] gained = new int[10];
        int movedKeys = 0;
        for (int i = 0; i < K; i++) {
            int a = ownerOf(ten, key[i]), b = ownerOf(nine, key[i]);
            if (a != 4) need(a == b, "a key of a store that stayed has moved");
            else {
                need(b != 4, "a key stayed on the store that left");
                gained[b]++;
                movedKeys++;
            }
        }
        int mx = 0;
        for (int s = 0; s < 10; s++) {
            if (s == 4) continue;
            need(gained[s] > 0, "survivor " + s + " gained nothing");
            mx = Math.max(mx, gained[s]);
        }
        notes.append("leave: keys moved " + movedKeys + ", largest gain " + mx + ", even share " + movedKeys / 9.0 + "\n");
        need(mx <= 2.0 * movedKeys / 9, "one survivor took more than twice its even share of the leaver's keys");

        // 3. one point per store: the expected largest share at 10 stores is H10 / 10 of the ring, 2.93 times the average
        double sumMax = 0;
        final int R = 2000;
        for (int run = 0; run < R; run++) {
            double[] sh = shares(ring(uniform(10, 1), 1000 + run), 10);
            double m = 0;
            for (double x : sh) m = Math.max(m, x);
            sumMax += m * 10;
        }
        double meanMax = sumMax / R;
        notes.append("one point each: mean largest share times n " + meanMax + "\n");
        need(meanMax > 2.75 && meanMax < 3.1, "one point each: largest share " + meanMax + " times the average, expected about 2.93");

        // 4. 100 points per store: the spread of a store's share is about 1 / sqrt(100)
        double sumSq = 0;
        int cnt = 0;
        for (int run = 0; run < 400; run++) {
            for (double x : shares(ring(uniform(10, 100), 5000 + run), 10)) {
                sumSq += (x * 10 - 1.0) * (x * 10 - 1.0);
                cnt++;
            }
        }
        double spread = Math.sqrt(sumSq / cnt);
        notes.append("100 points each: spread " + spread + "\n");
        need(spread > 0.08 && spread < 0.12, "100 points each: spread " + spread + ", expected about 0.10");

        // 5. twice the points, twice the share (stores 0..8 have 100 points, store 9 has 200)
        double ratio = 0;
        for (int run = 0; run < 200; run++) {
            int[] pts = uniform(10, 100);
            pts[9] = 200;
            double[] sh = shares(ring(pts, 9000 + run), 10);
            double others = 0;
            for (int s = 0; s < 9; s++) others += sh[s];
            ratio += sh[9] / (others / 9);
        }
        ratio /= 200;
        notes.append("double points: ratio " + ratio + "\n");
        need(ratio > 1.9 && ratio < 2.1, "double points gave " + ratio + " times the share of an ordinary store");

        System.out.println("OK B-consistent-hashing checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
