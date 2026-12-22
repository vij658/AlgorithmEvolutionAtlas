// V1 · 2026-12-21 18:45 CST
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Referee for D08, hashing spreads and hot keys do not.
 * Model: one million keys sent to n buckets by two unrelated hash functions (FNV-1a over the bytes, and a 64-bit mixer
 * over the string's own hash), first with every key once, then with a seeded skewed (Zipf-like) mix of requests.
 */
public class D08Hashing {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D08 " + what);
            System.exit(1);
        }
        checks++;
    }

    static long fnv1a(String s) {
        long h = 0xcbf29ce484222325L;
        for (byte b : s.getBytes(StandardCharsets.UTF_8)) { h ^= (b & 0xff); h *= 0x100000001b3L; }
        return h;
    }

    static long mix(String s) {
        long z = s.hashCode() + 0x9e3779b97f4a7c15L;
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    static int bucket(long h, int n) { return (int) Long.remainderUnsigned(h, n); }

    static String name(int i) { return "user-" + i; }

    public static void main(String[] args) {
        int m = 1_000_000;
        String[] keys = new String[m];
        for (int i = 0; i < m; i++) keys[i] = name(i);

        for (int hf = 0; hf < 2; hf++) {
            for (int n : new int[] {100, 1000, 10000}) {
                int[] load = new int[n];
                for (String k : keys) load[bucket(hf == 0 ? fnv1a(k) : mix(k), n)]++;
                int max = 0, min = Integer.MAX_VALUE;
                for (int x : load) { max = Math.max(max, x); min = Math.min(min, x); }
                double mean = (double) m / n, margin = 6 * Math.sqrt(mean);      // a few standard deviations of a fair spread
                check(max <= mean + margin, "hash " + hf + " n=" + n + " fullest bucket " + max + " is far above the mean " + mean);
                check(min >= mean - margin, "hash " + hf + " n=" + n + " emptiest bucket " + min + " is far below the mean " + mean);
            }
            // counter-case: the margin is small only when each bucket gets many keys. With as many buckets as keys it is not.
            int n = 100_000;
            int[] load = new int[n];
            for (int i = 0; i < n; i++) load[bucket(hf == 0 ? fnv1a(keys[i]) : mix(keys[i]), n)]++;
            int max = 0;
            for (int x : load) max = Math.max(max, x);
            check(max >= 5, "hash " + hf + " with one key per bucket on average the fullest held only " + max);
        }

        // skewed traffic: one million requests over 100000 distinct keys, key i drawn with weight 1 / i^1.1
        int distinct = 100_000;
        double[] cdf = new double[distinct];
        double total = 0;
        for (int i = 0; i < distinct; i++) { total += 1 / Math.pow(i + 1, 1.1); cdf[i] = total; }
        Random rnd = new Random(20261221L);
        int[] drawn = new int[m];
        int topCount = 0;
        for (int r = 0; r < m; r++) {
            double u = rnd.nextDouble() * total;
            int lo = 0, hi = distinct - 1;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (cdf[mid] < u) lo = mid + 1; else hi = mid; }
            drawn[r] = lo;
            if (lo == 0) topCount++;
        }
        for (int hf = 0; hf < 2; hf++) {
            for (int n : new int[] {1000, 100_000}) {
                int[] load = new int[n];
                for (int r = 0; r < m; r++) {
                    String k = name(drawn[r]);
                    load[bucket(hf == 0 ? fnv1a(k) : mix(k), n)]++;
                }
                int hottest = 0;
                for (int x : load) hottest = Math.max(hottest, x);
                double mean = (double) m / n;
                check(hottest >= topCount, "hash " + hf + " n=" + n + " the hot key was split across buckets");
                check(hottest >= 20 * mean, "hash " + hf + " n=" + n + " hottest bucket " + hottest + " is not far above the mean " + mean);
            }
        }
        System.out.println("OK D08 checks=" + checks);
    }
}
