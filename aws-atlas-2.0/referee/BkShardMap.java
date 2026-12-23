// V1 · 2026-12-22 21:54 CST
/*
 * B-shard-map referee (layer 4). Standard library only, fixed seed, no clock, no files, no network.
 *
 * What the page says: a small, strongly consistent map lists each slice with its store and a version number;
 * clients keep a copy and refresh it when a store answers "not mine" and attaches the newer version; a slice moves
 * by: copy it while the old store serves, replay the changes made meanwhile, switch the map in one step and raise
 * the version, then the old store redirects and finally deletes. DR-130: 1,000,000 MB at 200 MB/s is 5,000 s.
 * DR-131: 5,000 s of 1 MB/s writes is 5,000 MB, replayed at 200 MB/s in 25 s. The map store is a part every move
 * depends on, but data requests do not, as clients cache. Two owners that both take writes is the failure.
 *
 * PART 1 - copy arithmetic in integers (kB and ms, decimal units; r = 200 kB per ms, w = writes in kB per ms).
 *  1. Copying 1,000,000,000 kB one step per ms takes exactly 5,000,000 ms = 5,000 s = 83 whole minutes; the DR-130
 *     formula size_mb / speed gives 5000.
 *  2. Writes of 1 kB per ms (1 MB/s) during the copy leave a backlog of 5,000,000 kB = 5,000 MB; one replay round
 *     at 200 kB per ms takes exactly 25,000 ms = 25 s; the DR-131 formula gives 25.
 *  3. With the writes still arriving while the backlog is replayed (each ms: replay min(200, pending), then add w),
 *     the time is T = ceil((B0 - 200) / (200 - w)) + 1 ms with B0 = w x 5,000,000. By hand: w = 1: 25,126;
 *     w = 10: 263,158; w = 100: 4,999,999; w = 190: 94,999,981 ms (first rounds 25,000; 250,000; 2,500,000;
 *     4,750,000). The simulation must equal the closed form, T x (200 - w) - B0 must lie in [-w, 200 - 2w), and T
 *     must exceed the first round: the page's 25 s is the first round, the whole catch-up is 25.126 s, within 1
 *     percent; for w = 200 or more the backlog never empties (checked over 1,000,000 ms).
 *
 * PART 2 - one slice moves in a small world. 2,000 keys in 8 blocks of 250: blocks 0-1 on store 0, 2-3 on store 1,
 * 4-5 on store 2, 6-7 on store 3, store 4 empty; a map store with a version (1); 42 clients, each with a cached
 * copy of the map (40 random ones, a probe writer and a probe reader); 1,000 ticks of 50 requests (client, key and
 * read-or-write drawn from Random(20261223), the same draws in every run). The move takes block 3 (keys 750 to
 * 999) from store 1 to store 4: from tick 100 copy 2 keys a tick (the copy ends with tick 224; key x is copied at
 * tick 100 + (x - 750) / 2), keep a log of every write the old store takes meanwhile, from tick 225 replay 8 log
 * entries a tick, and at the first tick where at most 5 are left replay them and flip in one step (claims of both
 * stores, the map owner and the version 2) before that tick's requests; this is the switch tick Ts. The map store
 * is down for ticks Ts+5 to Ts+44; a probe write on key 900 by a client with the old map at Ts+50 and a probe read
 * on key 900 by another such client at Ts+60; the old store deletes the slice at Ts+200. A store answers "not
 * mine" for a key it does not claim; the client counts a redirect and, if the map is newer than its copy,
 * refreshes (map up) or is refused (map down), then retries once; a second "not mine" is unavailable.
 *  4. The correct move, all exact: at the end of each of the 2,000,000 key-ticks exactly one store claims the key
 *     and it is the one the map names; the map version is 1 before Ts and 2 from Ts on; Ts equals the tick
 *     recomputed from the request log by counting (copy ends, 8 a tick, at most 5 left); the new store equals the
 *     oracle of acknowledged writes at the switch; the final data of every key equals a second oracle built by
 *     replaying the request log; keys per store 500, 250, 500, 500, 250 with no slice key left on the old store;
 *     no wrong read, no unavailable request, no write acknowledged by a store the map does not name; redirects,
 *     refusals, map reads and the set of refreshed clients equal a second model that replays only the request
 *     log (a client with the old map that touches a slice key after Ts is a redirect; map up it becomes fresh and
 *     reads the map once, map down it is refused); map reads at most 42 and fewer than one per 1,000 requests;
 *     the probe reader gets the second model's value of key 900 at that moment (the probe write's, or a later one
 *     if another client wrote the key in between), never an older one; no request outside the slice is refused
 *     and all are served;
 *     the outage refuses at least one request (a client without the new map met it; P(none) < 1e-9). Workload
 *     sanity: random reads in [24,329, 25,671] (Bin(50,000, 1/2), 6 sigma).
 *  5. No catch-up (switch at tick 225): the keys where the new store differs from the oracle at the switch are
 *     exactly the slice keys with an acknowledged write at some tick from their copy tick up to the switch,
 *     counted from the log; at least 80 (expected 124.3, sd 7.1, 6 sigma bound 81.9); at least one wrong read after
 *     the switch (each such key is read before it is rewritten with probability about 1/2).
 *  6. The new store claims one tick before the old one releases: exactly 250 two-owner key-ticks and no key-tick
 *     without an owner; the writes the old store acknowledges in that tick equal the slice writes of that tick in
 *     the log; every key that ends wrong was written in that tick.
 *  7. A gap of one tick (old releases, new claims a tick later): exactly 250 key-ticks without an owner and none
 *     with two; exactly the slice requests of that tick are unavailable; no write is lost and no read is wrong.
 *  8. The old store keeps answering reads for moved keys: ownership is exact, yet the probe read is older than the
 *     probe write (the old store's value was written before the switch) and at least one read is wrong.
 *  9. Clients that read the map on every request instead of caching it: during the outage every request is
 *     refused, exactly 40 ticks x 50 = 2,000; with the cache the refusals are only requests for slice keys, at
 *     most the slice requests of the window (Bin(2,000, 1/8): at most 339 at 6 sigma), so fewer than a quarter of
 *     2,000; and the map store takes at least 1,000 times more reads.
 * Not modelled: the lease and fencing token that stop two stores taking writes at once (B-lease-fencing).
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

@SuppressWarnings("unchecked")
public class BkShardMap {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-shard-map " + why);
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
        partOne();
        partTwo();
        System.out.println("OK B-shard-map checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }

    // ------------------------------------------------------------------ part 1

    static final long S_KB = 1_000_000_000L;   // 1 TB in kB
    static final long R_KB = 200;              // 200 MB a second = 200 kB a millisecond

    /** Milliseconds until the backlog is empty when w kB arrive every millisecond; -1 if not within cap. */
    static long catchUp(long b0, long w, long cap) {
        long p = b0;
        for (long n = 1; n <= cap; n++) {
            p -= Math.min(R_KB, p);   // replay this millisecond
            if (p == 0) return n;
            p += w;                   // the writes of this millisecond join the queue
        }
        return -1;
    }

    static void partOne() {
        long copied = 0, ms = 0;
        while (copied < S_KB) {
            copied += Math.min(R_KB, S_KB - copied);
            ms++;
        }
        eq("1a copy time in ms", ms, 5_000_000L);
        eq("1b copy time in whole seconds", ms / 1000, 5000);
        eq("1b copy time, ms left over", ms % 1000, 0);
        eq("1c whole minutes", ms / 60_000, 83);
        need((double) ms / 1000.0 == 1_000_000.0 / 200.0, "1d simulation must equal the DR-130 formula");

        long b0 = 1 * ms;   // w = 1 kB per ms = 1 MB a second
        eq("2a backlog in kB", b0, 5_000_000L);
        eq("2b backlog in MB", b0 / 1000, 5000);
        eq("2c first replay round in ms", b0 / R_KB, 25_000);
        eq("2c first replay round, kB left over", b0 % R_KB, 0);
        need(1_000_000.0 / 200.0 * 1.0 / 200.0 == 25.0, "2d the DR-131 formula gives 25");

        long[] ws = {1, 10, 100, 190};
        long[] firstExp = {25_000, 250_000, 2_500_000, 4_750_000};
        long[] tExp = {25_126, 263_158, 4_999_999, 94_999_981};
        long[] tGot = new long[ws.length];
        for (int i = 0; i < ws.length; i++) {
            long w = ws[i], back = w * ms;
            eq("3a first round, w = " + w, back / R_KB, firstExp[i]);
            eq("3a first round, kB left over, w = " + w, back % R_KB, 0);
            long t = catchUp(back, w, 200_000_000L);
            tGot[i] = t;
            eq("3b catch-up in ms, w = " + w, t, tExp[i]);
            long closed = ((back - R_KB) + (R_KB - w) - 1) / (R_KB - w) + 1;   // ceil((B0 - r) / (r - w)) + 1
            eq("3c closed form, w = " + w, t, closed);
            long off = t * (R_KB - w) - back;
            need(off >= -w && off < R_KB - 2 * w, "3d T x (r - w) - B0 = " + off + " outside [-w, r - 2w), w = " + w);
            need(t > firstExp[i], "3e the whole catch-up must exceed the first round, w = " + w);
        }
        need(tExp[0] * 100 < firstExp[0] * 101, "3f for w = 1 the whole catch-up is within 1 percent of the first round");
        eq("3g w = r never catches up", catchUp(R_KB * ms, R_KB, 1_000_000L), -1);
        eq("3g w > r never catches up", catchUp(250 * ms, 250, 1_000_000L), -1);

        note("a. copy " + ms + " ms = " + (ms / 1000) + " s = " + (ms / 60_000) + " whole minutes; backlog at w=1: "
                + b0 + " kB = " + (b0 / 1000) + " MB; first replay round " + (b0 / R_KB) + " ms");
        for (int i = 0; i < ws.length; i++) {
            note("b. w=" + ws[i] + " kB/ms: first round " + firstExp[i] + " ms, whole catch-up " + tGot[i]
                    + " ms (" + String.format("%.4f", (double) tGot[i] / firstExp[i]) + " x the first round), fluid "
                    + String.format("%.2f", (double) (ws[i] * ms) / (R_KB - ws[i])) + " ms");
        }
    }

    // ------------------------------------------------------------------ part 2

    enum Variant { CORRECT, NO_CATCHUP, NEW_FIRST, GAP, OLD_SERVES, NO_CACHE }

    static final int K = 2000, BLOCK = 250, NS = 5, NCL = 42, NRAND = 40;
    static final int TICKS = 1000, RPT = 50;
    static final int SLICE_LO = 750, SLICE_HI = 1000, SLICE_BLOCK = 3, OLD = 1, NEWS = 4;
    static final int TM = 100, COPY_PER_TICK = 2, REPLAY_PER_TICK = 8, SWITCH_AT = 5;
    static final int OUT_START = 5, OUT_LEN = 40, PROBE_W = 50, PROBE_R = 60, CLEAN = 200;
    static final int PROBE_KEY = 900, PROBE_WRITER = 40, PROBE_READER = 41;
    static final long SEED = 20261223L;
    static final long NOT_MINE = Long.MIN_VALUE;

    static boolean inSlice(int x) {
        return x >= SLICE_LO && x < SLICE_HI;
    }

    static boolean outage(int t, int ts) {
        return t >= ts + OUT_START && t < ts + OUT_START + OUT_LEN;
    }

    static final class Req {
        final int t, c, k;
        final boolean w;
        final long v;

        Req(int t, int c, int k, boolean w, long v) {
            this.t = t;
            this.c = c;
            this.k = k;
            this.w = w;
            this.v = v;
        }
    }

    static final class World {
        final Variant var;
        final HashMap<Integer, Long>[] data = new HashMap[NS];
        final boolean[][] claim = new boolean[NS][K];
        final int[] mapOwner = {0, 0, 1, 1, 2, 2, 3, 3};
        int mapVersion = 1;
        boolean mapUp = true;
        final int[][] cache = new int[NCL][];
        final int[] cver = new int[NCL];
        final boolean[] refreshed = new boolean[NCL];
        final long[] latest = new long[K];
        int phase = 0, cursor = SLICE_LO, switchTick = -1, logPos = 0;
        final ArrayList<long[]> log = new ArrayList<>();
        long mismatchAtSwitch = -1, seq = 0, lastRead = -1;
        long requests, redirects, refused, unavailable, mapReads, wrongReads;
        long randomReads, randomWrites, nonSlice, servedNonSlice, refusedNonSlice, writesByNonOwner;
        long zeroKT, twoKT, wrongKT, goodKT;
        final int[] verEnd = new int[TICKS];
        final ArrayList<Req> reqs = new ArrayList<>();
        long probeWrote = -1, probeRead = -1;

        World(Variant v) {
            var = v;
            for (int s = 0; s < NS; s++) data[s] = new HashMap<>();
            for (int x = 0; x < K; x++) {
                int s = mapOwner[x / BLOCK];
                data[s].put(x, 0L);
                claim[s][x] = true;
            }
            for (int c = 0; c < NCL; c++) {
                cache[c] = mapOwner.clone();
                cver[c] = 1;
            }
        }

        /** One store answers one request: NOT_MINE, or the value read, or 0 for an acknowledged write. */
        long handle(int s, boolean write, int x, long val) {
            if (!claim[s][x]) {
                if (var == Variant.OLD_SERVES && !write && s == OLD && switchTick >= 0 && inSlice(x)
                        && data[s].containsKey(x)) {
                    return data[s].get(x);   // broken: the old store still answers for a key it gave away
                }
                return NOT_MINE;
            }
            if (write) {
                data[s].put(x, val);
                if (s == OLD && (phase == 1 || phase == 2) && inSlice(x)) log.add(new long[] {x, val});
                return 0;
            }
            return data[s].get(x);
        }

        boolean request(int c, boolean write, int x, long val) {
            requests++;
            boolean slice = inSlice(x);
            if (!slice) nonSlice++;
            int b = x / BLOCK, s;
            if (var == Variant.NO_CACHE) {
                if (!mapUp) {
                    refused++;
                    if (!slice) refusedNonSlice++;
                    return false;
                }
                mapReads++;
                s = mapOwner[b];
            } else {
                s = cache[c][b];
            }
            long r = handle(s, write, x, val);
            if (r == NOT_MINE) {
                redirects++;
                if (mapVersion <= cver[c]) {   // the store has nothing newer to tell
                    unavailable++;
                    return false;
                }
                if (!mapUp) {
                    refused++;
                    if (!slice) refusedNonSlice++;
                    return false;
                }
                mapReads++;
                cache[c] = mapOwner.clone();
                cver[c] = mapVersion;
                refreshed[c] = true;
                s = cache[c][b];
                r = handle(s, write, x, val);
                if (r == NOT_MINE) {
                    unavailable++;
                    return false;
                }
            }
            if (write) {
                latest[x] = val;
                if (s != mapOwner[b]) writesByNonOwner++;
            } else {
                lastRead = r;
                if (r != latest[x]) wrongReads++;
            }
            if (!slice) servedNonSlice++;
            return true;
        }

        void replayOne() {
            long[] e = log.get(logPos++);
            data[NEWS].put((int) e[0], e[1]);
        }

        void doSwitch(int t) {
            long mm = 0;
            for (int x = SLICE_LO; x < SLICE_HI; x++) if (data[NEWS].get(x) != latest[x]) mm++;
            mismatchAtSwitch = mm;
            switchTick = t;
            phase = 3;
            mapOwner[SLICE_BLOCK] = NEWS;
            mapVersion = 2;
            for (int x = SLICE_LO; x < SLICE_HI; x++) {
                if (var != Variant.NEW_FIRST) claim[OLD][x] = false;   // all but the early claim release now
                if (var != Variant.GAP) claim[NEWS][x] = true;         // all but the gap claim now
            }
        }

        void stepA(int t) {
            if (var == Variant.NEW_FIRST && switchTick >= 0 && t == switchTick + 1) {
                for (int x = SLICE_LO; x < SLICE_HI; x++) claim[OLD][x] = false;
            }
            if (var == Variant.GAP && switchTick >= 0 && t == switchTick + 1) {
                for (int x = SLICE_LO; x < SLICE_HI; x++) claim[NEWS][x] = true;
            }
            if (t >= TM && phase == 0) phase = 1;
            if (phase == 1) {
                for (int i = 0; i < COPY_PER_TICK && cursor < SLICE_HI; i++, cursor++) {
                    data[NEWS].put(cursor, data[OLD].get(cursor));
                }
                if (cursor >= SLICE_HI) phase = 2;
            } else if (phase == 2) {
                if (var == Variant.NO_CATCHUP) {
                    doSwitch(t);
                } else {
                    for (int i = 0; i < REPLAY_PER_TICK && logPos < log.size(); i++) replayOne();
                    if (log.size() - logPos <= SWITCH_AT) {
                        while (logPos < log.size()) replayOne();
                        doSwitch(t);
                    }
                }
            }
            if (switchTick >= 0 && t == switchTick + CLEAN) {
                for (int x = SLICE_LO; x < SLICE_HI; x++) data[OLD].remove(x);
            }
            mapUp = !(switchTick >= 0 && outage(t, switchTick));
        }

        void run() {
            Random g = new Random(SEED);
            for (int t = 0; t < TICKS; t++) {
                stepA(t);
                for (int i = 0; i < RPT; i++) {
                    int c = g.nextInt(NRAND), x = g.nextInt(K);
                    boolean w = g.nextBoolean();
                    long v = w ? ++seq : 0;
                    reqs.add(new Req(t, c, x, w, v));
                    request(c, w, x, v);
                    if (w) randomWrites++;
                    else randomReads++;
                }
                if (switchTick >= 0 && t == switchTick + PROBE_W) {
                    long v = ++seq;
                    reqs.add(new Req(t, PROBE_WRITER, PROBE_KEY, true, v));
                    if (request(PROBE_WRITER, true, PROBE_KEY, v)) probeWrote = v;
                }
                if (switchTick >= 0 && t == switchTick + PROBE_R) {
                    reqs.add(new Req(t, PROBE_READER, PROBE_KEY, false, 0));
                    if (request(PROBE_READER, false, PROBE_KEY, 0)) probeRead = lastRead;
                }
                for (int x = 0; x < K; x++) {   // end of the tick: who claims each key
                    int n = 0, who = -1;
                    for (int s = 0; s < NS; s++) {
                        if (claim[s][x]) {
                            n++;
                            who = s;
                        }
                    }
                    if (n == 0) zeroKT++;
                    else if (n >= 2) twoKT++;
                    else if (who != mapOwner[x / BLOCK]) wrongKT++;
                    else goodKT++;
                }
                verEnd[t] = mapVersion;
            }
        }
    }

    /** Second model: replays only the request log; nothing of the stores is used. */
    static final class Replay {
        long redirects, refused, mapReads, atProbeRead = -1;   // atProbeRead: this model's value of key 900 when the probe reader asks
        final boolean[] fresh = new boolean[NCL];
        final long[] latest2 = new long[K];
        final int[] lastWriteBefore = new int[K];   // last tick of a random write before the switch, -1 if none

        Replay(List<Req> reqs, int ts) {
            Arrays.fill(lastWriteBefore, -1);
            for (Req q : reqs) {
                boolean refusedReq = false;
                if (q.c == PROBE_READER && !q.w) atProbeRead = latest2[q.k];
                if (q.t >= ts && inSlice(q.k) && !fresh[q.c]) {
                    redirects++;
                    if (outage(q.t, ts)) {
                        refused++;
                        refusedReq = true;
                    } else {
                        fresh[q.c] = true;
                        mapReads++;
                    }
                }
                if (q.w && !refusedReq) latest2[q.k] = q.v;
                if (q.w && q.t < ts && q.c < NRAND) lastWriteBefore[q.k] = q.t;
            }
        }
    }

    /** The switch tick from the request log alone: the copy ends, then 8 replays a tick, until at most 5 are left. */
    static int deriveTs(List<Req> reqs) {
        int[] add = new int[TICKS + 1];
        for (Req q : reqs) if (q.w && inSlice(q.k) && q.c < NRAND) add[q.t]++;
        int copyEnd = TM + (SLICE_HI - SLICE_LO) / COPY_PER_TICK;   // 225, the first tick after the copy
        int pend = 0;
        for (int t = TM; t < TICKS; t++) {
            if (t >= copyEnd) {
                pend -= Math.min(REPLAY_PER_TICK, pend);
                if (pend <= SWITCH_AT) return t;
            }
            pend += add[t];
        }
        return -1;
    }

    static int finalOwner(int x) {
        return inSlice(x) ? NEWS : (x / BLOCK) / 2;
    }

    static long finalMismatch(World w) {
        long bad = 0;
        for (int x = 0; x < K; x++) {
            Long v = w.data[finalOwner(x)].get(x);
            need(v != null, "data missing for key " + x);
            if (v != w.latest[x]) bad++;
        }
        return bad;
    }

    /** Requests of the random clients at one tick on slice keys: [0] all, [1] writes. */
    static long[] sliceAt(List<Req> reqs, int tick) {
        long all = 0, wr = 0;
        for (Req q : reqs) {
            if (q.t == tick && q.c < NRAND && inSlice(q.k)) {
                all++;
                if (q.w) wr++;
            }
        }
        return new long[] {all, wr};
    }

    static void partTwo() {
        World ok = new World(Variant.CORRECT);
        ok.run();
        World nc = new World(Variant.NO_CATCHUP);
        nc.run();
        World nf = new World(Variant.NEW_FIRST);
        nf.run();
        World gp = new World(Variant.GAP);
        gp.run();
        World os = new World(Variant.OLD_SERVES);
        os.run();
        World nk = new World(Variant.NO_CACHE);
        nk.run();
        checkCorrect(ok);
        checkNoCatchUp(nc);
        checkNewFirst(nf);
        checkGap(gp);
        checkOldServes(os);
        checkNoCache(nk, ok);
    }

    static void checkCorrect(World w) {
        eq("4a requests", w.requests, (long) RPT * TICKS + 2);
        eq("4a key-ticks without an owner", w.zeroKT, 0);
        eq("4a key-ticks with two owners", w.twoKT, 0);
        eq("4a key-ticks with one owner who is not the map's", w.wrongKT, 0);
        eq("4a key-ticks with exactly the map's owner", w.goodKT, (long) K * TICKS);
        int ts = w.switchTick;
        // the log holds about 390 entries when the replay starts (Bin(6,250, 1/16)), 8 a tick cannot drain it at once
        need(ts > TM + (SLICE_HI - SLICE_LO) / COPY_PER_TICK, "4b the switch must come after the first replay tick, got " + ts);
        need(ts + CLEAN < TICKS, "4b the clean-up must fit in the run, switch at " + ts);
        int badVer = 0;
        for (int t = 0; t < TICKS; t++) if (w.verEnd[t] != (t < ts ? 1 : 2)) badVer++;
        eq("4b ticks whose version is not 1 before Ts and 2 from Ts", badVer, 0);
        eq("4c switch tick against the one recomputed from the log", ts, deriveTs(w.reqs));
        eq("4d slice keys where the new store differs from the oracle at the switch", w.mismatchAtSwitch, 0);

        Replay r = new Replay(w.reqs, ts);
        int wrongFinal = 0, oracleDiff = 0;
        for (int x = 0; x < K; x++) {
            Long v = w.data[finalOwner(x)].get(x);
            need(v != null, "4e data missing for key " + x);
            if (v != r.latest2[x]) wrongFinal++;
            if (w.latest[x] != r.latest2[x]) oracleDiff++;
        }
        eq("4e keys whose final data differs from the second oracle", wrongFinal, 0);
        eq("4e keys where the two oracles differ", oracleDiff, 0);
        eq("4f keys on store 0", w.data[0].size(), 500);
        eq("4f keys on store 1", w.data[1].size(), 250);
        eq("4f keys on store 2", w.data[2].size(), 500);
        eq("4f keys on store 3", w.data[3].size(), 500);
        eq("4f keys on store 4", w.data[4].size(), 250);
        int left = 0;
        for (int x = SLICE_LO; x < SLICE_HI; x++) if (w.data[OLD].containsKey(x)) left++;
        eq("4f slice keys left on the old store", left, 0);
        eq("4g wrong reads", w.wrongReads, 0);
        eq("4g unavailable requests", w.unavailable, 0);
        eq("4g writes acknowledged by a store the map does not name", w.writesByNonOwner, 0);
        eq("4h redirects against the second model", w.redirects, r.redirects);
        eq("4h refused against the second model", w.refused, r.refused);
        eq("4h map reads against the second model", w.mapReads, r.mapReads);
        int diffSet = 0;
        for (int c = 0; c < NCL; c++) if (w.refreshed[c] != r.fresh[c]) diffSet++;
        eq("4h clients whose refresh differs from the second model", diffSet, 0);
        need(w.mapReads <= NCL, "4i map reads " + w.mapReads + " exceed the 42 clients");
        need(w.mapReads * 1000 < w.requests, "4i map reads " + w.mapReads + " are not below one per 1,000 requests");
        need(w.probeWrote > 0, "4j the probe write must succeed");
        // other clients may write key 900 between the probe write and the probe read: compare with the second model
        eq("4j probe read against the second model's value of key 900", w.probeRead, r.atProbeRead);
        need(w.probeRead >= w.probeWrote, "4j the probe read " + w.probeRead + " is older than the acknowledged probe write " + w.probeWrote);
        eq("4k requests outside the slice that were refused", w.refusedNonSlice, 0);
        eq("4k requests outside the slice that were served", w.servedNonSlice, w.nonSlice);
        need(w.refused >= 1, "4k the outage must refuse at least one request");
        eq("4l random requests", w.randomReads + w.randomWrites, 50_000);
        need(w.randomReads >= 24_329 && w.randomReads <= 25_671, "4l random reads " + w.randomReads + " outside [24,329, 25,671]");

        int fresh = 0;
        for (int c = 0; c < NCL; c++) if (r.fresh[c]) fresh++;
        int staleAtOutage = 0;
        boolean[] touched = new boolean[NCL];
        for (Req q : w.reqs) if (q.t >= ts && q.t < ts + OUT_START && inSlice(q.k)) touched[q.c] = true;
        for (int c = 0; c < NCL; c++) if (!touched[c]) staleAtOutage++;
        note("c. correct move: switch tick " + ts + ", requests " + w.requests + ", redirects " + w.redirects
                + ", map reads " + w.mapReads + " (" + fresh + " clients refreshed), refused in the outage " + w.refused
                + ", clients still on the old map when the outage began " + staleAtOutage + ", wrong reads "
                + w.wrongReads + ", key-ticks with one right owner " + w.goodKT + " of " + (long) K * TICKS);
        note("d. probe: wrote " + w.probeWrote + ", read " + w.probeRead + "; random reads " + w.randomReads
                + " of 50,000; replayed log entries " + w.logPos);
    }

    static void checkNoCatchUp(World w) {
        eq("5a switch tick", w.switchTick, TM + (SLICE_HI - SLICE_LO) / COPY_PER_TICK);
        Replay r = new Replay(w.reqs, w.switchTick);
        long expect = 0;
        for (int x = SLICE_LO; x < SLICE_HI; x++) {
            int copyTick = TM + (x - SLICE_LO) / COPY_PER_TICK;
            if (r.lastWriteBefore[x] >= copyTick) expect++;
        }
        eq("5b keys that differ at the switch against the count from the log", w.mismatchAtSwitch, expect);
        need(w.mismatchAtSwitch >= 80, "5c without catch-up at least 80 keys must differ, got " + w.mismatchAtSwitch);
        need(w.wrongReads >= 1, "5d without catch-up at least one read must be wrong");
        note("e. no catch-up: switch at tick " + w.switchTick + ", keys that differ at the switch " + w.mismatchAtSwitch
                + " (expected 124.3), wrong reads " + w.wrongReads + ", ownership counts " + w.zeroKT + "/" + w.twoKT
                + "/" + w.wrongKT);
    }

    static void checkNewFirst(World w) {
        eq("6a key-ticks with two owners", w.twoKT, 250);
        eq("6a key-ticks without an owner", w.zeroKT, 0);
        eq("6a key-ticks with one owner who is not the map's", w.wrongKT, 0);
        eq("6b unavailable requests", w.unavailable, 0);
        int ts = w.switchTick;
        long[] at = sliceAt(w.reqs, ts);
        eq("6c writes the old store acknowledges in the double-owner tick", w.writesByNonOwner, at[1]);
        boolean[] wroteAtTs = new boolean[K];
        for (Req q : w.reqs) if (q.t == ts && q.w && q.c < NRAND && inSlice(q.k)) wroteAtTs[q.k] = true;
        int bad = 0, unexplained = 0;
        for (int x = SLICE_LO; x < SLICE_HI; x++) {
            if (w.data[NEWS].get(x) != w.latest[x]) {
                bad++;
                if (!wroteAtTs[x]) unexplained++;
            }
        }
        eq("6d keys that end wrong without a write in the double-owner tick", unexplained, 0);
        note("f. new store claims first: two-owner key-ticks " + w.twoKT + ", writes taken by the old store in that tick "
                + w.writesByNonOwner + ", keys that end wrong " + bad + ", wrong reads " + w.wrongReads);
    }

    static void checkGap(World w) {
        eq("7a key-ticks without an owner", w.zeroKT, 250);
        eq("7a key-ticks with two owners", w.twoKT, 0);
        eq("7a key-ticks with one owner who is not the map's", w.wrongKT, 0);
        long[] at = sliceAt(w.reqs, w.switchTick);
        eq("7b unavailable requests against the slice requests of the gap tick", w.unavailable, at[0]);
        eq("7c keys that end wrong", finalMismatch(w), 0);
        eq("7c wrong reads", w.wrongReads, 0);
        eq("7c writes acknowledged by a store the map does not name", w.writesByNonOwner, 0);
        note("g. gap: key-ticks without an owner " + w.zeroKT + ", unavailable requests " + w.unavailable
                + " (slice requests of that tick " + at[0] + "), wrong reads " + w.wrongReads);
    }

    static void checkOldServes(World w) {
        eq("8a key-ticks without an owner", w.zeroKT, 0);
        eq("8a key-ticks with two owners", w.twoKT, 0);
        eq("8a key-ticks with one owner who is not the map's", w.wrongKT, 0);
        need(w.probeWrote > 0, "8b the probe write must succeed");
        need(w.probeRead >= 0 && w.probeRead < w.probeWrote, "8b the probe read must be older than the acknowledged probe write, got " + w.probeRead + " after " + w.probeWrote);
        need(w.wrongReads >= 1, "8c at least one read must be wrong");
        eq("8d keys that end wrong", finalMismatch(w), 0);
        note("h. old store still answers reads: probe wrote " + w.probeWrote + ", probe read " + w.probeRead
                + ", wrong reads " + w.wrongReads);
    }

    static void checkNoCache(World w, World cached) {
        eq("9a redirects", w.redirects, 0);
        eq("9a unavailable requests", w.unavailable, 0);
        eq("9a wrong reads", w.wrongReads, 0);
        long inWindow = 0, sliceInWindow = 0;
        for (Req q : cached.reqs) {
            if (outage(q.t, cached.switchTick)) {
                inWindow++;
                if (inSlice(q.k)) sliceInWindow++;
            }
        }
        eq("9b requests in the outage window", inWindow, (long) OUT_LEN * RPT);
        eq("9b refused without a cache against the requests of the window", w.refused, inWindow);
        eq("9c map reads without a cache", w.mapReads, w.requests - w.refused);
        need(sliceInWindow <= 339, "9d slice requests in the window " + sliceInWindow + " beyond the 6 sigma bound 339");
        need(cached.refused <= sliceInWindow, "9d the cached run refused " + cached.refused + " more than the slice requests of the window");
        need(cached.refused * 4 < w.refused, "9d with the cache fewer than a quarter of the requests are refused");
        need(w.mapReads >= 1000L * cached.mapReads, "9e the map store must take at least 1,000 times more reads");
        note("i. no client cache: refused in the outage " + w.refused + " (all requests of the window) against "
                + cached.refused + " with the cache; map reads " + w.mapReads + " against " + cached.mapReads);
    }
}
