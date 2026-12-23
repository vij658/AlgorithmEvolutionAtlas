// V1 · 2026-12-22 20:03 CST
import java.util.*;

/*
 * Referee for B-fan-out-write: the other way round from B-fan-out-read. The post is stored once and its id is also appended to the list of every follower at the moment it is written; a view reads one list and the posts it names, so
 * a read does not grow with the accounts followed (1 list + 50 posts = 51 calls, against 200 in BkFanOutRead) while a write costs the number of followers. The page: 10,000 posts a second x 200 followers = 2,000,000 list writes a second
 * (DR-124); an account with 10,000,000 followers puts 10,000,000 writes behind one post, which at 100,000 a second takes 100 seconds (DR-125); the cure is a hybrid (copy for ordinary accounts, merge at read for the huge ones); a
 * deleted post has to be found in every list.
 * Model: the same graph and posts as BkFanOutRead (a copy of its init(): 2,000 accounts, each following 200 by a seeded circulant, so each is followed by exactly 200; 40,000 posts with seeded uniform authors). A list store holds one
 * list per follower, post ids in time order; a write appends to each follower's list; a read takes the last 50 of one list. The other way, built differently: scan the posts from the newest down and keep the first 50 whose author is followed.
 * Not run, and why: the caches and the capacity of a real list store; a rate is a plain count of list writes a second, served one after another in whole seconds.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Pushing all 40,000 posts: 40,000 x 200 = 8,000,000 list appends and 40,000 bodies; the lists hold 8,000,000 entries in all (4,000 a user); the feed of each of the 2,000 users (the last 50 of its list) equals the scan; the checksum
 *     of all the feeds equals the one BkFanOutRead prints for the same graph by merging at read, -656535018015404292. A broken push that forgets the first follower of every author makes 40,000 x 199 = 7,960,000 appends, and the first
 *     follower of the newest post's author gets a feed that differs (that post is missing), so at least 1 user differs.
 *  b. One second of the page's load: 10,000 posts x 200 = 2,000,000 list appends and 10,000 bodies (reading at read time writes the 10,000 bodies only: 200 times fewer).
 *  c. One post to 10,000,000 followers at 100,000 list writes a second, in whole seconds: 100,000 are served after second 1, 5,000,000 after second 50, the last in second 100 (10,000,000 / 100,000). Behind it in the same first-come
 *     queue, an ordinary post of 200 writes that arrives at the start of second 2 meets 9,900,000 burst writes still waiting, which take 99 more seconds, so it is served in second 101 (second 2 with no burst): it waits 99 seconds.
 *  d. A skewed graph as in BkFanOutRead d (every user follows 200 accounts drawn by weight 1 / (rank + 1)): the top account has 1,999 followers (a user misses it with chance below 4.7 x 10^-12) and the followers of all accounts add up
 *     to 2,000 x 200 = 400,000. Pushing the 40,000 posts costs the sum over the accounts of posts(a) x followers(a) list appends (counted, and recomputed from the graph) and the dearest single post costs 1,999 (the top account fails to post
 *     at all with chance (1,999 / 2,000)^40,000 = 2 x 10^-9). The hybrid cut: accounts with at least 1,000 followers are not copied; their posts stay under the author, and a view merges the newest 50 of each such account it follows with its own
 *     list. The hybrid feeds equal the pushed feeds and the scan for all 2,000 users; no post costs more than 999 list appends; the hybrid's appends equal the sum of posts x followers over the accounts with fewer than 1,000 followers and are
 *     fewer than the pure push's.
 *  e. Deleting 1,000 distinct seeded posts from the circulant store: removing only the body leaves 1,000 x 200 = 200,000 list entries that name a missing post; the full delete finds each post in each of its author's 200 follower lists,
 *     200,000 removals, leaves 0 such entries and 8,000,000 - 200,000 = 7,800,000 entries, and every feed equals the scan that skips the deleted posts.
 */
public class BkFanOutWrite {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-fan-out-write " + why);
            System.exit(1);
        }
    }

    static final int U = 2_000, K = 200, P = 40_000, TOP = 50;
    static int[] offsets;
    static int[][] follows;
    static int[] authorOf;

    /** The graph and the posts: the same as in BkFanOutRead (same seed, same draws in the same order). */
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

    static int lowerBound(double[] cum, double x) {
        int a = 0, b = cum.length - 1;
        while (a < b) {
            int m = (a + b) >>> 1;
            if (cum[m] >= x) b = m; else a = m + 1;
        }
        return a;
    }

    /** The skewed graph of BkFanOutRead d: every user follows 200 other accounts drawn by weight 1 / (rank + 1). */
    static int[][] zipfGraph() {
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
        return fb;
    }

    /** followers[a] = the users that follow account a, in increasing order. */
    static int[][] invert(int[][] fl) {
        int[] deg = new int[U];
        for (int[] row : fl) for (int a : row) deg[a]++;
        int[][] out = new int[U][];
        for (int a = 0; a < U; a++) out[a] = new int[deg[a]];
        int[] fill = new int[U];
        for (int u = 0; u < U; u++) for (int a : fl[u]) out[a][fill[a]++] = u;
        return out;
    }

    /** One list per owner, post ids in the order written (so increasing). appends counts every entry added to a list; bodies counts posts stored. */
    static final class Lists {
        final int[][] list;
        final int[] len;
        long appends, bodies;

        Lists(int n) {
            list = new int[n][8];
            len = new int[n];
        }

        void append(int u, int t) {
            appends++;
            if (len[u] == list[u].length) list[u] = Arrays.copyOf(list[u], 2 * len[u]);
            list[u][len[u]++] = t;
        }
    }

    /** Writing post t: the body once, then its id onto the list of every follower of its author. skipFirst is the broken variant that forgets the first follower. Returns the list appends this post cost. */
    static int push(Lists ls, int[][] followers, int t, boolean skipFirst) {
        ls.bodies++;
        int[] f = followers[authorOf[t]];
        int n = 0;
        for (int i = skipFirst ? 1 : 0; i < f.length; i++) {
            ls.append(f[i], t);
            n++;
        }
        return n;
    }

    /** A read: the last 50 ids of the user's one list, newest first. */
    static int[] feedOf(Lists ls, int u) {
        int m = Math.min(TOP, ls.len[u]);
        int[] out = new int[m];
        for (int i = 0; i < m; i++) out[i] = ls.list[u][ls.len[u] - 1 - i];
        return out;
    }

    /** The other way: scan the posts up to upTo from the newest and keep the first 50 whose author is followed and that are not deleted. */
    static int[] scan(int[] fu, boolean[] in, int upTo, boolean[] dead) {
        for (int a : fu) in[a] = true;
        int[] out = new int[TOP];
        int m = 0;
        for (int t = upTo; t >= 1 && m < TOP; t--) if (in[authorOf[t]] && (dead == null || !dead[t])) out[m++] = t;
        for (int a : fu) in[a] = false;
        return m == TOP ? out : Arrays.copyOf(out, m);
    }

    /** The hybrid read: the user's own list (ordinary accounts, copied on write) merged with the newest 50 of each popular account it follows (kept once under the author). The newest 50 of a union lie among the newest 50 of its parts. */
    static int[] hybridFeed(Lists own, Lists pop, int[] fu, boolean[] popular, int u) {
        int cnt = Math.min(TOP, own.len[u]);
        for (int a : fu) if (popular[a]) cnt += Math.min(TOP, pop.len[a]);
        int[] cand = new int[cnt];
        int n = 0;
        for (int i = 0; i < Math.min(TOP, own.len[u]); i++) cand[n++] = own.list[u][own.len[u] - 1 - i];
        for (int a : fu) if (popular[a]) for (int i = 0; i < Math.min(TOP, pop.len[a]); i++) cand[n++] = pop.list[a][pop.len[a] - 1 - i];
        Arrays.sort(cand);
        int m = Math.min(TOP, n);
        int[] out = new int[m];
        for (int i = 0; i < m; i++) out[i] = cand[n - 1 - i];
        return out;
    }

    /** Removes post t from user u's list (ids are in increasing order, so by binary search). Returns whether it was there. */
    static boolean removeId(Lists ls, int u, int t) {
        int n = ls.len[u];
        int i = Arrays.binarySearch(ls.list[u], 0, n, t);
        if (i < 0) return false;
        System.arraycopy(ls.list[u], i + 1, ls.list[u], i, n - i - 1);
        ls.len[u]--;
        return true;
    }

    /** The checksum of BkFanOutRead: feed length, then every post id, over all the users in order. */
    static long mix(long c, int[] feed) {
        c = c * 1_000_003L + feed.length;
        for (int t : feed) c = c * 1_000_003L + t;
        return c;
    }

    /**
     * One worker serves 100,000 list writes a second, first come first served. If burst is true, the 10,000,000 writes of one post of an account with 10,000,000 followers are queued at the start of second 1; an ordinary post
     * of 200 writes is queued at the start of second 2. Returns the second in which the ordinary post's last write is served; burstDone[0] gets the second of the burst's last write.
     */
    static int ordinaryServedAt(boolean burst, int[] burstDone) {
        ArrayDeque<long[]> q = new ArrayDeque<>();
        int served = -1;
        for (int s = 1; s <= 1_000 && served < 0; s++) {
            if (s == 1 && burst) q.add(new long[]{10_000_000L, 0});
            if (s == 2) q.add(new long[]{200L, 1});
            long budget = 100_000L;
            while (budget > 0 && !q.isEmpty()) {
                long[] head = q.peek();
                long take = Math.min(budget, head[0]);
                head[0] -= take;
                budget -= take;
                if (head[0] == 0) {
                    q.poll();
                    if (head[1] == 0) burstDone[0] = s; else served = s;
                }
            }
        }
        return served;
    }

    public static void main(String[] args) {
        init();
        int[][] fol = invert(follows);
        boolean[] in = new boolean[U];

        // a. push every post; the feeds must be the ones built by merging at read
        {
            Lists ls = new Lists(U);
            for (int t = 1; t <= P; t++) push(ls, fol, t, false);
            need(ls.appends == 8_000_000L && ls.bodies == P, "pushing 40,000 posts to 200 followers each should be 8,000,000 list appends and 40,000 bodies, but " + ls.appends + " and " + ls.bodies);
            long entries = 0;
            for (int u = 0; u < U; u++) entries += ls.len[u];
            need(entries == 8_000_000L, "the lists should hold 8,000,000 entries, but " + entries);
            long checksum = 0;
            for (int u = 0; u < U; u++) {
                int[] feed = feedOf(ls, u);
                need(feed.length == TOP && Arrays.equals(feed, scan(follows[u], in, P, null)), "user " + u + ": the last 50 of its list should equal the scan of the posts");
                checksum = mix(checksum, feed);
            }
            need(checksum == -656535018015404292L, "the pushed feeds should be the feeds that BkFanOutRead builds by merging at read (checksum -656535018015404292), but " + checksum);

            Lists bl = new Lists(U);
            for (int t = 1; t <= P; t++) push(bl, fol, t, true);
            need(bl.appends == 7_960_000L, "a push that forgets the first follower should make 40,000 x 199 = 7,960,000 appends, but " + bl.appends);
            int skipped = fol[authorOf[P]][0];
            int[] bf = feedOf(bl, skipped);
            need(!Arrays.equals(bf, scan(follows[skipped], in, P, null)) && bf[0] != P, "the first follower of the newest post's author should miss that post in the broken push");
            int differ = 0;
            for (int u = 0; u < U; u++) if (!Arrays.equals(feedOf(bl, u), feedOf(ls, u))) differ++;
            need(differ >= 1, "at least 1 user should see a different feed under the broken push");
            notes.append("a. 40,000 posts pushed: " + ls.appends + " list appends, " + ls.bodies + " bodies, " + entries + " list entries; every feed (last 50 of one list) equals the scan and the checksum equals the one of BkFanOutRead (" + checksum
                    + "); a view costs 1 list + 50 posts = 51 calls against 200; the broken push (first follower forgotten) makes " + bl.appends + " appends and " + differ + " users see a different feed\n");
        }

        // b. one second of the page's load
        {
            Lists sec = new Lists(U);
            for (int t = 1; t <= 10_000; t++) push(sec, fol, t, false);
            need(sec.appends == 2_000_000L && sec.bodies == 10_000, "10,000 posts of 200 followers should be 2,000,000 list appends and 10,000 bodies, but " + sec.appends + " and " + sec.bodies);
            notes.append("b. one second of 10,000 posts: " + sec.appends + " list appends against " + sec.bodies + " body writes when reading at read time (200 times fewer)\n");
        }

        // c. one post of an account with ten million followers
        {
            long left = 10_000_000L, afterOne = -1, afterFifty = -1;
            int secs = 0;
            while (left > 0) {
                secs++;
                left -= Math.min(100_000L, left);
                if (secs == 1) afterOne = 10_000_000L - left;
                if (secs == 50) afterFifty = 10_000_000L - left;
            }
            need(secs == 100, "10,000,000 list writes at 100,000 a second should take 100 seconds, but " + secs);
            need(afterOne == 100_000L && afterFifty == 5_000_000L, "after second 1 there should be 100,000 served and after second 50 5,000,000, but " + afterOne + " and " + afterFifty);
            int[] burstDone = {-1};
            int withBurst = ordinaryServedAt(true, burstDone);
            need(burstDone[0] == 100, "the burst's last write should be served in second 100, but " + burstDone[0]);
            need(withBurst == 101, "an ordinary post queued in second 2 behind the burst should be served in second 101, but " + withBurst);
            int[] none = {-1};
            int without = ordinaryServedAt(false, none);
            need(without == 2, "an ordinary post queued in second 2 with no burst should be served in second 2, but " + without);
            notes.append("c. ten million followers at 100,000 a second: " + afterOne + " served after second 1, " + afterFifty + " after second 50, the last in second " + secs + " (" + burstDone[0]
                    + " in the queue run); an ordinary post of 200 writes queued in second 2 is served in second " + withBurst + " against second " + without + ": it waits " + (withBurst - without) + " seconds\n");
        }

        // d. skewed graph: the cost of the dearest post, and the hybrid
        {
            int[][] fb = zipfGraph();
            int[][] fz = invert(fb);
            need(fz[0].length == U - 1, "everyone but the top account itself should follow it (1,999), but " + fz[0].length);
            long sumIn = 0;
            for (int a = 0; a < U; a++) sumIn += fz[a].length;
            need(sumIn == (long) U * K, "the followers of all accounts should add up to 400,000, but " + sumIn);
            long[] postsBy = new long[U];
            for (int t = 1; t <= P; t++) postsBy[authorOf[t]]++;
            long expectPure = 0;
            for (int a = 0; a < U; a++) expectPure += postsBy[a] * fz[a].length;
            Lists pure = new Lists(U);
            long pureMax = 0;
            for (int t = 1; t <= P; t++) pureMax = Math.max(pureMax, push(pure, fz, t, false));
            need(pure.appends == expectPure, "the pure push should cost the sum of posts x followers (" + expectPure + "), but " + pure.appends);
            need(pureMax == U - 1, "the dearest single post should cost 1,999 appends, but " + pureMax);
            boolean[] popular = new boolean[U];
            int popularCount = 0;
            for (int a = 0; a < U; a++) if (fz[a].length >= 1_000) { popular[a] = true; popularCount++; }
            Lists own = new Lists(U), pop = new Lists(U);
            long hybridMax = 0, popularPosts = 0;
            for (int t = 1; t <= P; t++) {
                int a = authorOf[t];
                if (popular[a]) { pop.append(a, t); popularPosts++; }
                else hybridMax = Math.max(hybridMax, push(own, fz, t, false));
            }
            long expectHybrid = 0;
            for (int a = 0; a < U; a++) if (!popular[a]) expectHybrid += postsBy[a] * fz[a].length;
            need(own.appends == expectHybrid, "the hybrid should cost the sum of posts x followers over the accounts below 1,000 followers (" + expectHybrid + "), but " + own.appends);
            need(hybridMax <= 999, "no hybrid post should cost more than 999 list appends, but " + hybridMax);
            need(own.appends < pure.appends, "the hybrid should make fewer list appends than the pure push");
            long extraCalls = 0;
            for (int u = 0; u < U; u++) {
                int[] pf = feedOf(pure, u);
                int[] hf = hybridFeed(own, pop, fb[u], popular, u);
                need(Arrays.equals(pf, scan(fb[u], in, P, null)), "user " + u + " on the skewed graph: the pushed feed should equal the scan");
                need(Arrays.equals(hf, pf), "user " + u + " on the skewed graph: the hybrid feed should equal the pushed feed");
                for (int a : fb[u]) if (popular[a]) extraCalls++;
            }
            notes.append("d. skewed graph: the top account has " + fz[0].length + " followers; pushing costs " + pure.appends + " list appends and the dearest post " + pureMax + "; the hybrid (accounts with at least 1,000 followers are read at read time: " + popularCount
                    + " of them, " + popularPosts + " posts) costs " + own.appends + " list appends, no post over " + hybridMax + ", and a view makes " + extraCalls / (double) U + " extra calls on average; all 2,000 hybrid feeds equal the pushed feeds and the scan\n");
        }

        // e. deleting posts
        {
            Lists st = new Lists(U);
            for (int t = 1; t <= P; t++) push(st, fol, t, false);
            boolean[] dead = new boolean[P + 1];
            Random rd = new Random(5L);
            for (int c = 0; c < 1_000; ) {
                int t = 1 + rd.nextInt(P);
                if (!dead[t]) { dead[t] = true; c++; }
            }
            long dangling = 0;
            int usersShowingDead = 0;
            for (int u = 0; u < U; u++) {
                for (int i = 0; i < st.len[u]; i++) if (dead[st.list[u][i]]) dangling++;
                for (int t : feedOf(st, u)) if (dead[t]) { usersShowingDead++; break; }
            }
            need(dangling == 200_000L, "removing only the bodies of 1,000 posts should leave 200,000 list entries naming a missing post, but " + dangling);
            long removals = 0;
            for (int t = 1; t <= P; t++) if (dead[t]) for (int u : fol[authorOf[t]]) if (removeId(st, u, t)) removals++;
            need(removals == 200_000L, "deleting 1,000 posts should find each in the 200 lists of its author's followers (200,000 removals), but " + removals);
            long left = 0, stale = 0;
            for (int u = 0; u < U; u++) {
                left += st.len[u];
                for (int i = 0; i < st.len[u]; i++) if (dead[st.list[u][i]]) stale++;
            }
            need(left == 7_800_000L && stale == 0, "after the deletes 7,800,000 entries should remain and none name a deleted post, but " + left + " and " + stale);
            for (int u = 0; u < U; u++)
                need(Arrays.equals(feedOf(st, u), scan(follows[u], in, P, dead)), "user " + u + ": after the deletes the feed should equal the scan that skips the deleted posts");
            notes.append("e. 1,000 posts deleted: removing only the body leaves " + dangling + " dangling list entries (" + usersShowingDead + " users would show one in their first 50); the full delete makes " + removals + " list removals (200 a post), leaves " + left
                    + " entries and none stale, and every feed equals the scan without the deleted posts\n");
        }

        System.out.println("OK B-fan-out-write checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
