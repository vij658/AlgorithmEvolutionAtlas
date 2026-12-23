// V1 · 2026-12-22 22:03 CST
/*
 * B-edge-cache referee (layer 3). Standard library only, fixed seed, no clock, no files, no network.
 *
 * What the page says: a copy of the answer near the user cuts the round trip (16,000 km: 0.16 s, 1,000 km: 10 ms,
 * DR-114); the location returns a stored response while it is fresh by the response's own lifetime and otherwise
 * fetches from the origin, stores and returns; the origin sees only the misses (20,000 a second at a 95 percent hit
 * rate: 1,000 a second, DR-018); a stored object is changed by waiting for its lifetime, by asking every location to
 * drop it, or, best, by giving each new version a new name; the cost is staleness for the length of the lifetime and
 * a slow invalidation; it breaks when a response meant for one user is stored and served to others, or when the
 * cache key leaves out something that changes the response (language, device). Choosing the nearby location is the
 * business of B-dns and is not modelled; the round trip to the chosen location is given.
 *
 * Time is in whole microseconds (parts 1 and 2) or milliseconds (parts 3 to 5). A response is fresh iff
 * now - storedAt < lifetime; a request at the same instant as an update or a drop sees the new state.
 *
 * Checks, every number derived by hand before the first run, none statistical (the schedules are periodic):
 *  1. Distance, integers: round trip = 2 x km x 1,000,000 / 200,000 = 10 microseconds a km: 160,000 for 16,000 km
 *     (0.16 s), 10,000 for 1,000 km (10 ms), three trips 480,000 (between 0.45 and 0.5 s); the near copy is 16 times closer.
 *  2. Hit ratio from the lifetime. 1,000 objects, each asked for every 50 ms from its own random offset, 200 requests
 *     each in 10 s (20,000 a second in all). A lifetime L keeps an object fresh for ceil(L / 50 ms) requests, so a miss
 *     starts every c = ceil(L / 50 ms) requests and an object has ceil(200 / c) misses. L = 0.5, 1, 2, 4 s give c = 10,
 *     20, 40, 80, so 20, 10, 5, 3 misses per object (every object, not only the sum), 20,000, 10,000, 5,000, 3,000 in
 *     all, 2,000, 1,000, 500, 300 a second at the origin, hit counts 180,000, 190,000, 195,000, 197,000. The page's
 *     case is L = 1 s: hit ratio 95 percent, origin 1,000 a second = 20,000 x (1 - 0.95) (DR-018). The last case shows
 *     the rounding: 98.5 percent, not 98.75.
 *  3. Latency with the measured counts at L = 1 s: a hit costs the near round trip 10,000, a miss that and the long
 *     trip 170,000 (the origin as far from the location as from the user), so 190,000 x 10,000 + 10,000 x 170,000 =
 *     3,600,000,000 in all, 18,000 a request against 160,000 straight to the origin (8.9 times).
 *  4. Staleness is bounded by the response's own lifetime. A request every 100 ms for 40 s; the origin replaces the
 *     object at 23,456 ms. News, lifetime 2 s (misses at multiples of 2,000): the copy fetched at 22,000 is served
 *     until the miss at 24,000, so the requests at 23,500 to 23,900 are stale: 5, the oldest 444 ms after the update,
 *     20 misses. Image, lifetime 10 s: the copy fetched at 20,000 lasts until 30,000: 65 stale requests, the oldest
 *     6,444 ms, 4 misses. Both below their own lifetime. Broken, one lifetime of 10 s for the news too: 65 stale
 *     requests and 6,444 ms, beyond the news's own 2,000.
 *  5. Dropping at every location. The image copy at four locations is dropped 40, 120, 250 and 900 ms after the
 *     update; the requests between the update and the drop are stale: 0, 1 (23,500), 3 (23,500 to 23,700) and 9
 *     (23,500 to 24,300), the oldest 44, 244 and 844 ms; four drop messages (locations x objects); waiting costs
 *     65 stale requests at each location and no message.
 *  6. New names. A reader loads the page (lifetime 2 s) and then the file the page names (lifetime 10 s), every 100 ms,
 *     40 s; at 23,456 the page and the file change. Same file name: the page refetched at 24,000 names the new
 *     version but the file copy fetched at 20,000 lasts until 30,000, so the 60 readers at 24,000 to 29,900 get a new
 *     page with an old file; 4 file fetches. New file name for each version: 0 mismatches, no message, 5 file
 *     fetches (one more: the new name starts cold; the old name's copy is simply not asked for again).
 *  7. The cache key. 2,100 requests, one every 100 ms, lifetime 10 s (c = 100 requests); request r varies in one
 *     dimension by r mod p. Key = path only: one miss every 100 requests, 21 in all, and the copy made for the
 *     requester at the start of a cycle is served to the rest; a cycle of 100 has ceil(100 / p) right answers, so
 *     wrong = 21 x (100 - ceil(100 / p)): p = 3 (languages) 1,386, p = 7 (users) 1,785. Key = path and dimension:
 *     wrong 0; each entry is asked for every p x 100 ms, c' = ceil(10,000 / (100 p)) requests: p = 3: c' = 34, 700
 *     requests a language, 21 misses a language, 63 in all; p = 7: c' = 15, 300 requests a user, 20 misses a
 *     user, 140 in all. Private responses never stored: 0 wrong and 2,100 misses (every request).
 * Not modelled: the choice of location (B-dns), eviction by size, the billing of invalidations.
 */
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;

public class BkEdgeCache {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-edge-cache " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    public static void main(String[] args) {
        long[] counts = partHitRatio();
        partDistance(counts[0], counts[1]);
        partStaleness();
        partNames();
        partKey();
        System.out.println("OK B-edge-cache checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }

    // ------------------------------------------------------------------ distance, microseconds

    /** Round trip over fibre, 200,000 km a second, in microseconds. */
    static long rttUs(long km) {
        return 2 * km * 1_000_000L / 200_000L;
    }

    static final long NEAR_KM = 1_000, FAR_KM = 16_000;

    static void partDistance(long hits, long misses) {
        eq("1a round trip over 16,000 km", rttUs(FAR_KM), 160_000);
        eq("1a round trip over 1,000 km", rttUs(NEAR_KM), 10_000);
        eq("1b three long round trips", 3 * rttUs(FAR_KM), 480_000);
        need(3 * rttUs(FAR_KM) >= 450_000 && 3 * rttUs(FAR_KM) <= 500_000, "1b three trips are about half a second");
        eq("1c the near copy is closer by", rttUs(FAR_KM) / rttUs(NEAR_KM), 16);
        eq("1c no remainder", rttUs(FAR_KM) % rttUs(NEAR_KM), 0);
        long total = hits * rttUs(NEAR_KM) + misses * (rttUs(NEAR_KM) + rttUs(FAR_KM));
        eq("3a total latency at L = 1 s", total, 3_600_000_000L);
        eq("3b mean latency per request", total / (hits + misses), 18_000);
        eq("3b no remainder", total % (hits + misses), 0);
        need((hits + misses) * rttUs(FAR_KM) / total == 8, "3c straight to the origin is 8.9 times slower, whole part 8");
        note("a. round trips: 16,000 km " + rttUs(FAR_KM) + " us, 1,000 km " + rttUs(NEAR_KM) + " us; mean latency at 95 percent "
                + total / (hits + misses) + " us against " + rttUs(FAR_KM) + " us straight to the origin");
    }

    // ------------------------------------------------------------------ hit ratio from the lifetime

    static final long G_US = 50_000, H_US = 10_000_000;
    static final int NOBJ = 1000, PER_OBJ = 200;

    /** Returns {hits, misses} for the page's case L = 1 s. */
    static long[] partHitRatio() {
        Random g = new Random(20261224L);
        long[] off = new long[NOBJ];
        for (int i = 0; i < NOBJ; i++) off[i] = g.nextInt((int) G_US);
        long[] ev = new long[NOBJ * PER_OBJ];
        int n = 0;
        long maxT = 0;
        for (int i = 0; i < NOBJ; i++) {
            for (int k = 0; k < PER_OBJ; k++) {
                long t = off[i] + k * G_US;
                maxT = Math.max(maxT, t);
                ev[n++] = t * 1024 + i;
            }
        }
        need(maxT < H_US, "2a every request lies inside the 10 s, last at " + maxT);
        Arrays.sort(ev);
        long[] lives = {500_000, 1_000_000, 2_000_000, 4_000_000};
        long[] missPerObj = {20, 10, 5, 3};
        long[] missTotal = {20_000, 10_000, 5_000, 3_000};
        long[] hitTotal = {180_000, 190_000, 195_000, 197_000};
        long[] perSec = {2_000, 1_000, 500, 300};
        long[] page = new long[2];
        for (int j = 0; j < lives.length; j++) {
            long life = lives[j];
            long[] storedAt = new long[NOBJ];
            Arrays.fill(storedAt, -1);
            int[] objMiss = new int[NOBJ];
            long hits = 0, misses = 0;
            for (long e : ev) {
                long t = e / 1024;
                int id = (int) (e % 1024);
                if (storedAt[id] >= 0 && t - storedAt[id] < life) {
                    hits++;
                } else {
                    misses++;
                    objMiss[id]++;
                    storedAt[id] = t;
                }
            }
            long c = (life + G_US - 1) / G_US;                    // requests per cycle, ceil(L / 50 ms)
            long closed = (PER_OBJ + c - 1) / c;                  // ceil(200 / c) misses per object
            eq("2b misses per object by the closed form, L = " + life, closed, missPerObj[j]);
            int off1 = 0;
            for (int i = 0; i < NOBJ; i++) if (objMiss[i] != missPerObj[j]) off1++;
            eq("2b objects whose misses differ from the closed form, L = " + life, off1, 0);
            eq("2c misses in all, L = " + life, misses, missTotal[j]);
            eq("2c hits in all, L = " + life, hits, hitTotal[j]);
            eq("2d origin requests a second, L = " + life, misses / (H_US / 1_000_000), perSec[j]);
            eq("2d no remainder, L = " + life, misses % (H_US / 1_000_000), 0);
            if (j == 1) {
                page[0] = hits;
                page[1] = misses;
                need(Math.abs(20_000 * (1 - 0.95) - 1_000) < 1e-9, "2e DR-018 with the page's numbers");
                eq("2e hit ratio of the page's case, parts per 100,000", hits * 100_000 / (hits + misses), 95_000);
            }
            note("b. lifetime " + life / 1000 + " ms: " + c + " requests a cycle, misses per object " + closed + ", origin "
                    + misses / 10 + " a second, hit ratio " + String.format("%.3f", (double) hits / (hits + misses)));
        }
        return page;
    }

    // ------------------------------------------------------------------ staleness and dropping, milliseconds

    static final long G = 100, END = 40_000, U = 23_456;

    /** One location, one object asked for every G ms; the origin replaces it at u; the copy is dropped at dropAt (-1: never).
     *  Returns {stale requests, oldest staleness (-1 if none), misses}. */
    static long[] runOne(long life, long dropAt) {
        long storedAt = -1, storedVersion = -1, stale = 0, oldest = -1, misses = 0;
        boolean dropped = false;
        for (long t = 0; t < END; t += G) {
            if (dropAt >= 0 && !dropped && t >= dropAt) {
                storedAt = -1;
                dropped = true;
            }
            long current = t >= U ? 2 : 1;
            if (storedAt >= 0 && t - storedAt < life) {
                if (storedVersion != current) {
                    stale++;
                    oldest = Math.max(oldest, t - U);
                }
            } else {
                misses++;
                storedAt = t;
                storedVersion = current;
            }
        }
        return new long[] {stale, oldest, misses};
    }

    static void partStaleness() {
        long newsLife = 2_000, imageLife = 10_000;
        long[] news = runOne(newsLife, -1);
        long[] image = runOne(imageLife, -1);
        eq("4a news stale requests", news[0], 5);
        eq("4a news oldest staleness", news[1], 444);
        eq("4a news misses", news[2], 20);
        eq("4b image stale requests", image[0], 65);
        eq("4b image oldest staleness", image[1], 6_444);
        eq("4b image misses", image[2], 4);
        need(news[1] < newsLife && image[1] < imageLife, "4c staleness below the response's own lifetime");
        long[] broken = runOne(imageLife, -1);          // the news kept with the image's lifetime
        eq("4d broken: news stale requests", broken[0], 65);
        eq("4d broken: news oldest staleness", broken[1], 6_444);
        need(broken[1] >= newsLife, "4d broken: the news must be served older than its own lifetime");

        long[] delays = {40, 120, 250, 900};
        long[] staleExp = {0, 1, 3, 9};
        long[] oldestExp = {-1, 44, 244, 844};
        long messages = 0, staleAll = 0;
        for (int i = 0; i < delays.length; i++) {
            long[] r = runOne(imageLife, U + delays[i]);
            messages++;
            staleAll += r[0];
            eq("5a stale requests with a drop after " + delays[i] + " ms", r[0], staleExp[i]);
            eq("5a oldest staleness with a drop after " + delays[i] + " ms", r[1], oldestExp[i]);
            need(r[0] < image[0], "5b dropping must leave fewer stale requests than waiting");
        }
        eq("5c drop messages (locations x objects)", messages, 4);
        eq("5d stale requests over the four locations", staleAll, 13);
        eq("5d waiting instead, over four locations", 4 * image[0], 260);
        note("c. staleness: news " + news[0] + " requests, oldest " + news[1] + " ms; image " + image[0] + ", oldest "
                + image[1] + " ms; one lifetime for both: news " + broken[0] + ", oldest " + broken[1]
                + " ms; drops after 40, 120, 250, 900 ms leave 0, 1, 3, 9 stale requests (" + messages + " messages)");
    }

    // ------------------------------------------------------------------ new names

    /** Returns {mismatched readers, first, last, file fetches}. */
    static long[] runPage(boolean newNames) {
        long pageAt = -1, pageVersion = 0;
        HashMap<String, long[]> files = new HashMap<>();
        long mismatches = 0, first = -1, last = -1, fetches = 0;
        for (long t = 0; t < END; t += G) {
            if (pageAt < 0 || t - pageAt >= 2_000) {
                pageAt = t;
                pageVersion = t >= U ? 2 : 1;
            }
            String name = newNames ? "app.v" + pageVersion : "app";
            long[] f = files.get(name);
            if (f == null || t - f[0] >= 10_000) {
                long body = newNames ? pageVersion : (t >= U ? 2 : 1);   // a new name fixes the content; the same name gives the origin's current
                f = new long[] {t, body};
                files.put(name, f);
                fetches++;
            }
            if (f[1] != pageVersion) {
                mismatches++;
                if (first < 0) first = t;
                last = t;
            }
        }
        return new long[] {mismatches, first, last, fetches};
    }

    static void partNames() {
        long[] same = runPage(false);
        long[] fresh = runPage(true);
        eq("6a same name: readers with a new page and an old file", same[0], 60);
        eq("6a same name: first", same[1], 24_000);
        eq("6a same name: last", same[2], 29_900);
        eq("6a same name: file fetches", same[3], 4);
        eq("6b new names: mismatched readers", fresh[0], 0);
        eq("6b new names: file fetches", fresh[3], 5);
        need(fresh[3] == same[3] + 1, "6c a new name starts cold: one more fetch");
        note("d. same file name: " + same[0] + " readers get a new page with an old file (" + same[1] + " to " + same[2]
                + " ms); new names: " + fresh[0] + " mismatches, no drop message, " + fresh[3] + " file fetches against " + same[3]);
    }

    // ------------------------------------------------------------------ the cache key

    /** n requests, one every 100 ms, lifetime 10 s; the response depends on r mod p. Returns {misses, wrong answers}. */
    static long[] runKey(int n, int p, boolean keyHasDimension, boolean neverStore) {
        HashMap<String, long[]> store = new HashMap<>();
        long misses = 0, wrong = 0;
        for (int r = 0; r < n; r++) {
            long t = r * 100L;
            int dim = r % p;
            String key = keyHasDimension ? "page#" + dim : "page";
            long[] e = neverStore ? null : store.get(key);
            long served;
            if (e != null && t - e[0] < 10_000) {
                served = e[1];
            } else {
                misses++;
                served = dim;                                  // the origin builds the answer for this requester
                if (!neverStore) store.put(key, new long[] {t, dim});
            }
            if (served != dim) wrong++;
        }
        return new long[] {misses, wrong};
    }

    static void partKey() {
        int n = 2_100;
        long[] lang = runKey(n, 3, false, false);
        long[] langKeyed = runKey(n, 3, true, false);
        long[] user = runKey(n, 7, false, false);
        long[] userKeyed = runKey(n, 7, true, false);
        long[] userPrivate = runKey(n, 7, false, true);
        eq("7a path-only key, languages: misses", lang[0], 21);
        eq("7a path-only key, languages: wrong", lang[1], 21 * (100 - (100 + 2) / 3));
        eq("7a path-only key, languages: wrong, literal", lang[1], 1_386);
        eq("7b path-only key, users: misses", user[0], 21);
        eq("7b path-only key, users: wrong", user[1], 21 * (100 - (100 + 6) / 7));
        eq("7b path-only key, users: wrong, literal", user[1], 1_785);
        eq("7c key with language: wrong", langKeyed[1], 0);
        eq("7c key with language: misses", langKeyed[0], 63);
        eq("7d key with user: wrong", userKeyed[1], 0);
        eq("7d key with user: misses", userKeyed[0], 140);
        eq("7e private responses never stored: wrong", userPrivate[1], 0);
        eq("7e private responses never stored: misses", userPrivate[0], 2_100);
        need(langKeyed[0] > lang[0] && userKeyed[0] > user[0], "7f a fuller key costs hits");
        note("e. key: path only, languages " + lang[1] + " wrong of " + n + " with " + lang[0] + " misses; with the language "
                + langKeyed[1] + " wrong, " + langKeyed[0] + " misses; users, path only " + user[1] + " wrong; with the user "
                + userKeyed[1] + " wrong, " + userKeyed[0] + " misses; never stored " + userPrivate[1] + " wrong, " + userPrivate[0] + " misses");
    }
}
