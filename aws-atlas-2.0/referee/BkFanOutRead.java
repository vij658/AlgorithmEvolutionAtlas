// V1 · 2026-12-22 19:56 CST
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.*;

/*
 * Referee for B-fan-out-read: the opposite of fan-out on write. A post is stored once under its author (one write whoever follows); a view asks the store of every account the user follows (200 calls), merges the answers by
 * time and shows the 50 newest, with a deadline after which what has arrived is shown and called partial. So read load is 200 times the views (DR-122: 100,000 x 200 = 20,000,000 lookups a second), a view takes as long as the
 * slowest call (DR-123: 100 (1 - 0.99^200) = 86.60203251 percent of views meet a slow call), writes are cheap and the view is always fresh; it breaks when a user follows thousands of accounts or when most reads land on a few
 * big accounts.
 * Model: 2,000 accounts that are also readers; a circulant graph: user u follows (u + o) mod 2,000 for 200 distinct seeded offsets o, so every account follows 200 and is followed by 200; 40,000 posts, post t (its time) by a
 * seeded uniform author; one store per account holding its posts oldest first; a call returns one account's list. The merge is a heap over the heads of the lists. The other way, built differently: scan the posts from the
 * newest down and keep the first 50 whose author is followed.
 * Not run, and why: real latencies and the cache the page puts in front; a call is slow or not, with chance 1/100, the page's own picture.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. All 2,000 users, no slow call: the merged feed equals the scan, 50 posts each; the calls are 2,000 x 200 = 400,000 and the building of the stores is 40,000 appends, one per post. A checksum of all the feeds is printed (BkFanOutWrite
 *     computes the same one by pushing). A broken merge that keeps only the newest post of each followed account must differ from the scan for at least 1,980 of the 2,000 users: the 50 newest posts of a user are 50 uniform draws over the
 *     200 followed accounts, all 50 differ with chance the product of (1 - i/200) for i = 0 to 49 = 0.001226, so 1,997.5 users are expected to differ (standard deviation 1.6).
 *  b. 100,000 views by seeded readers, each of the 200 calls slow with chance 1/100: calls = 100,000 x 200 = 20,000,000 exactly (DR-122); every feed, partial or whole, equals the scan over the accounts that answered. Views with at least one slow
 *     call: expected 100,000 x (1 - 0.99^200) = 86,602.03, standard deviation sqrt(100,000 x 0.8660203 x 0.1339797) = 107.7, so within 6 standard deviations 85,956 to 87,248; the exact percent from big integers, 100 (100^200 - 99^200) / 100^200,
 *     equals 86.60203251 to 1e-8. Slow calls: 20,000,000 x 0.01 = 200,000, standard deviation sqrt(198,000) = 445, so 197,331 to 202,669.
 *  c. The cost of a read grows with the number followed: a user following k = 1, 2, 10, 50, 200, 500 and 1,999 accounts makes exactly k calls, and the feed still equals the scan. The chance that a view meets a slow call is 100 (1 - 0.99^k)
 *     percent from big integers: 1.0000 for k = 1, 9.5618 for 10, 39.4994 for 50, 98.9979 for 458 and 99.0079 for 459, so 459 is the first k with at least 99 percent (100 x 99^k <= 100^k; ln 0.01 / ln 0.99 = 458.2), and at 1,999 the
 *     chance of a view with no slow call is below 1 in 10^8. Seeded views, 20,000 for each of k = 1, 50 and 459, must land within 6 standard deviations of n p: 116 to 284, 7,486 to 8,314 and 19,718 to 19,885 views with a slow call.
 *  d. Hot accounts: follow targets drawn with weights 1 / (rank + 1) until 200 distinct ones (not oneself) are held. While the top account is not yet held, the next new target is it with chance at least 1 / H(2,000) = 0.12227 (H(2,000) =
 *     8.1784 is the whole weight), so a user misses it with chance below 0.87773^200 = 4.7 x 10^-12 and any of 1,999 users with chance below 10^-8: everyone but the account itself follows it, 1,999 followers. 20,000 views by users 1 to 1,999 make
 *     exactly 20,000 calls to the top account out of 200 x 20,000 = 4,000,000, a mean of 2,000 per account, so the top account takes 10 times the mean; every feed equals the scan. A post by that account is one append in its author's store,
 *     however many follow it.
 *  e. Fresh: from 30,000 posts on, 5,000 more are written one at a time; after each, a follower of its author (user author - o, where o is the first offset) reads and sees that post first, and the whole feed equals the scan at that moment.
 */
public class BkFanOutRead {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-fan-out-read " + why);
            System.exit(1);
        }
    }

    static final int U = 2_000, K = 200, P = 40_000, TOP = 50;
    static int[] offsets;
    static int[][] follows;
    static int[] authorOf;

    /** The graph and the posts: the same in BkFanOutWrite (same seed, same draws in the same order). */
    static void init() {
        Random g = new Random(20261222L);
        Integer[] all = new Integer[U - 1];
        for (int i = 0; i < U - 1; i++) all[i] = i + 1;
        Collections.shuffle(Arrays.asList(all), g);
        offsets = new int[K];
        for (int j = 0; j < K; j++) offsets[j] = all[j];
        follows = new int[U][K];
        for (int u = 0; u < U; u++) for (int j = 0; j < K; j++) follows[u][j] = (u + offsets[j]) % U;
        authorOf = new int[P + 1];
        for (int t = 1; t <= P; t++) authorOf[t] = g.nextInt(U);
    }

    /** One store per account: its posts oldest first. A call asks one account's store. */
    static final class Store {
        final int[][] list = new int[U][16];
        final int[] len = new int[U];
        final long[] callsTo = new long[U];
        long calls, appends;

        void append(int a, int t) {
            appends++;
            if (len[a] == list[a].length) list[a] = Arrays.copyOf(list[a], 2 * len[a]);
            list[a][len[a]++] = t;
        }

        int[] get(int a) {
            calls++;
            callsTo[a]++;
            return list[a];
        }
    }

    static Store build(int upTo) {
        Store s = new Store();
        for (int t = 1; t <= upTo; t++) s.append(authorOf[t], t);
        return s;
    }

    /** The feed: ask each followed account once, keep the answers that came back in time (slow[j] means the call to fu[j] missed the deadline), merge by time with a heap, take the 50 newest. */
    static int[] read(Store s, int[] fu, boolean[] slow, int[] cur) {
        PriorityQueue<Long> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int j = 0; j < fu.length; j++) {
            int a = fu[j];
            int[] l = s.get(a);                                   // the call is made whether or not the answer is in time
            if (slow != null && slow[j]) continue;
            cur[a] = s.len[a] - 1;
            if (cur[a] >= 0) pq.add(((long) l[cur[a]] << 12) | a);
        }
        int[] out = new int[TOP];
        int m = 0;
        while (m < TOP && !pq.isEmpty()) {
            long top = pq.poll();
            int a = (int) (top & 4095), t = (int) (top >> 12);
            out[m++] = t;
            if (--cur[a] >= 0) pq.add(((long) s.list[a][cur[a]] << 12) | a);
        }
        return m == TOP ? out : Arrays.copyOf(out, m);
    }

    /** A broken merge, to show that the equality check can fail: it keeps only the newest post of each followed account and never looks at an account's second post. It reads the stores directly, so it adds no calls. */
    static int[] readHeadsOnly(Store s, int[] fu) {
        int[] heads = new int[fu.length];
        int n = 0;
        for (int a : fu) if (s.len[a] > 0) heads[n++] = s.list[a][s.len[a] - 1];
        Arrays.sort(heads, 0, n);
        int m = Math.min(TOP, n);
        int[] out = new int[m];
        for (int i = 0; i < m; i++) out[i] = heads[n - 1 - i];
        return out;
    }

    /** 100 (100^k - 99^k) / 100^k from big integers: the percent of views that meet a slow call when each of k calls is slow 1 time in 100. */
    static BigDecimal pctSlow(int k) {
        BigInteger a = BigInteger.valueOf(100).pow(k), b = BigInteger.valueOf(99).pow(k);
        return new BigDecimal(a.subtract(b)).multiply(BigDecimal.valueOf(100)).divide(new BigDecimal(a), 10, RoundingMode.HALF_UP);
    }

    /** The other way: scan the posts up to upTo from the newest and keep the first 50 whose author is followed (and answered). */
    static int[] scan(int[] fu, boolean[] slow, boolean[] in, int upTo) {
        for (int j = 0; j < fu.length; j++) if (slow == null || !slow[j]) in[fu[j]] = true;
        int[] out = new int[TOP];
        int m = 0;
        for (int t = upTo; t >= 1 && m < TOP; t--) if (in[authorOf[t]]) out[m++] = t;
        for (int a : fu) in[a] = false;
        return m == TOP ? out : Arrays.copyOf(out, m);
    }

    static int lowerBound(double[] cum, double x) {
        int a = 0, b = cum.length - 1;
        while (a < b) {
            int m = (a + b) >>> 1;
            if (cum[m] >= x) b = m; else a = m + 1;
        }
        return a;
    }

    public static void main(String[] args) {
        init();
        int[] cur = new int[U];
        boolean[] in = new boolean[U];

        // a. every user, no slow call
        Store s = build(P);
        need(s.appends == P, "building the stores should cost one append per post (" + P + "), but " + s.appends);
        long checksum = 0;
        int differ = 0;
        for (int u = 0; u < U; u++) {
            int[] feed = read(s, follows[u], null, cur);
            if (!Arrays.equals(readHeadsOnly(s, follows[u]), feed)) differ++;
            need(feed.length == TOP && Arrays.equals(feed, scan(follows[u], null, in, P)), "user " + u + ": the merged feed should equal the scan of the posts");
            checksum = checksum * 1_000_003L + feed.length;
            for (int t : feed) checksum = checksum * 1_000_003L + t;
        }
        need(s.calls == (long) U * K, "2,000 reads of 200 calls should be 400,000 calls, but " + s.calls);
        need(differ >= 1_980, "a merge of the newest posts only should differ from the scan for at least 1,980 of 2,000 users, but " + differ);
        notes.append("a. all 2,000 users: the heap merge of 200 lists equals the scan of 40,000 posts; 400,000 calls, 40,000 appends; checksum of all feeds " + checksum + "; the broken merge (newest post of each account only) differs for " + differ + " users\n");

        // b. 100,000 views, each call slow with chance 1/100
        Store sv = build(P);
        SplittableRandom r = new SplittableRandom(7L);
        boolean[] slow = new boolean[K];
        long slowViews = 0, slowCalls = 0;
        for (int v = 0; v < 100_000; v++) {
            int u = r.nextInt(U);
            boolean any = false;
            for (int j = 0; j < K; j++) {
                slow[j] = r.nextInt(100) == 0;
                if (slow[j]) { any = true; slowCalls++; }
            }
            if (any) slowViews++;
            int[] feed = read(sv, follows[u], slow, cur);
            need(Arrays.equals(feed, scan(follows[u], slow, in, P)), "view " + v + ": the feed should equal the scan over the accounts that answered");
        }
        need(sv.calls == 20_000_000L, "100,000 views of 200 calls should be 20,000,000 calls, but " + sv.calls);
        need(slowViews >= 85_956 && slowViews <= 87_248, "views with a slow call should be 85,956 to 87,248, but " + slowViews);
        need(slowCalls >= 197_331 && slowCalls <= 202_669, "slow calls should be 197,331 to 202,669, but " + slowCalls);
        BigInteger h100 = BigInteger.valueOf(100), h99 = BigInteger.valueOf(99);
        BigDecimal percent = pctSlow(200);
        need(percent.setScale(8, RoundingMode.HALF_UP).toPlainString().equals("86.60203251"), "the exact chance of a slow call among 200 should be 86.60203251 percent, but " + percent);
        notes.append("b. 100,000 views: " + sv.calls + " calls (20,000,000), " + slowViews + " views met a slow call (86.60203251 percent would be 86,602), " + slowCalls + " slow calls; exact percent " + percent.setScale(8, RoundingMode.HALF_UP) + "\n");

        // c. the cost of a read grows with the number followed
        Store sk = build(P);
        for (int k : new int[]{1, 2, 10, 50, 200, 500, 1_999}) {
            int[] fk = new int[k];
            for (int j = 0; j < k; j++) fk[j] = 1 + j;
            long before = sk.calls;
            int[] feed = read(sk, fk, null, cur);
            need(sk.calls - before == k, "a user following " + k + " accounts should make " + k + " calls, but " + (sk.calls - before));
            need(Arrays.equals(feed, scan(fk, null, in, P)), "a user following " + k + " accounts: the feed should equal the scan");
        }
        for (String[] e : new String[][]{{"1", "1.0000"}, {"10", "9.5618"}, {"50", "39.4994"}, {"458", "98.9979"}, {"459", "99.0079"}})
            need(pctSlow(Integer.parseInt(e[0])).setScale(4, RoundingMode.HALF_UP).toPlainString().equals(e[1]), "the chance of a slow call among " + e[0] + " should be " + e[1] + " percent, but " + pctSlow(Integer.parseInt(e[0])));
        int first = -1;
        for (int k = 1; k <= 2_000 && first < 0; k++) if (h100.multiply(h99.pow(k)).compareTo(h100.pow(k)) <= 0) first = k;
        need(first == 459, "the first number of calls with at least 99 percent of views slow should be 459, but " + first);
        need(h99.pow(1_999).multiply(BigInteger.TEN.pow(8)).compareTo(h100.pow(1_999)) <= 0, "among 1,999 calls fewer than 1 view in 10^8 should be free of slow calls");
        SplittableRandom rc = new SplittableRandom(11L);
        StringBuilder mcNote = new StringBuilder();
        for (int[] m : new int[][]{{1, 116, 284}, {50, 7_486, 8_314}, {459, 19_718, 19_885}}) {
            int hit = 0;
            for (int v = 0; v < 20_000; v++) {
                boolean any = false;
                for (int j = 0; j < m[0]; j++) if (rc.nextInt(100) == 0) any = true;
                if (any) hit++;
            }
            need(hit >= m[1] && hit <= m[2], "of 20,000 views with " + m[0] + " calls the ones with a slow call should be " + m[1] + " to " + m[2] + ", but " + hit);
            mcNote.append(" k=" + m[0] + ": " + hit);
        }
        notes.append("c. a read makes exactly k calls for k = 1, 2, 10, 50, 200, 500, 1,999; exact chance of a slow call 1.0000, 9.5618, 39.4994, 98.9979 (458) and 99.0079 percent (459, the first at 99); seeded views with a slow call out of 20,000:" + mcNote + "\n");

        // d. hot accounts: follow targets by weight 1 / (rank + 1)
        double[] cum = new double[U];
        double tot = 0;
        for (int a = 0; a < U; a++) { tot += 1.0 / (a + 1); cum[a] = tot; }
        Random gz = new Random(99L);
        int[][] fb = new int[U][];
        for (int u = 0; u < U; u++) {
            LinkedHashSet<Integer> set = new LinkedHashSet<>();
            while (set.size() < K) {
                int a = lowerBound(cum, gz.nextDouble() * tot);
                if (a != u) set.add(a);
            }
            fb[u] = new int[K];
            int i = 0;
            for (int a : set) fb[u][i++] = a;
        }
        int followersOfTop = 0;
        for (int u = 0; u < U; u++) for (int a : fb[u]) if (a == 0) followersOfTop++;
        need(followersOfTop == U - 1, "everyone but the top account itself should follow it (1,999), but " + followersOfTop);
        Store sh = build(P);
        Random rh = new Random(13L);
        for (int v = 0; v < 20_000; v++) {
            int u = 1 + rh.nextInt(U - 1);
            int[] feed = read(sh, fb[u], null, cur);
            need(Arrays.equals(feed, scan(fb[u], null, in, P)), "view " + v + " on the skewed graph: the feed should equal the scan");
        }
        need(sh.callsTo[0] == 20_000 && sh.calls == 4_000_000L, "the top account should take 20,000 of 4,000,000 calls, but " + sh.callsTo[0] + " of " + sh.calls);
        long maxOther = 0;
        for (int a = 1; a < U; a++) maxOther = Math.max(maxOther, sh.callsTo[a]);
        long before = sh.appends;
        sh.append(0, P + 1);
        need(sh.appends - before == 1, "one post by an account with 1,999 followers should cost 1 append");
        notes.append("d. skewed graph: the top account has " + followersOfTop + " followers and takes " + sh.callsTo[0] + " of " + sh.calls + " calls, 10 times the mean (2,000); the next busiest takes " + maxOther + "; its post costs 1 append\n");

        // e. fresh: write one at a time, read after each
        Store sf = new Store();
        for (int t = 1; t <= 30_000; t++) sf.append(authorOf[t], t);
        for (int t = 30_001; t <= 35_000; t++) {
            sf.append(authorOf[t], t);
            int u = ((authorOf[t] - offsets[0]) % U + U) % U;
            need(follows[u][0] == authorOf[t], "user " + u + " should follow the author of post " + t);
            int[] feed = read(sf, follows[u], null, cur);
            need(feed[0] == t, "after post " + t + " its follower should see it first, but saw " + feed[0]);
            need(Arrays.equals(feed, scan(follows[u], null, in, t)), "after post " + t + " the feed should equal the scan");
        }
        notes.append("e. 5,000 posts written one at a time: the next read by a follower shows each at the top and equals the scan\n");

        System.out.println("OK B-fan-out-read checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
