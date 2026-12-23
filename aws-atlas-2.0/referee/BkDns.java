// V1 · 2026-12-22 23:20 CST
/*
 * B-dns referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: a record carries a time to live (TTL); a resolver keeps an answer that long and hands it to
 * everyone who asks, so after a change the old answer can live on for up to a TTL (3,600 s is an hour, 60 s a
 * minute). Moving a name quickly means a lowered TTL a day ahead, then the record change, then the TTL raised
 * again. Every resolver
 * asks the owning servers once per TTL, so 1,000,000 resolvers at 60 s put about 16,667 queries a second on them
 * (DR-105); 120 s into a 300 s TTL, 60 percent of the clients are still on the old address if the resolvers last
 * asked at an even spread (DR-075). It breaks when a client keeps an answer longer than the TTL says, when the single
 * owner is down, or when a failover has to wait out a long TTL. A lookup costs at least one round trip to the
 * resolver (DR-076: eight one after another at 1,500 km take 120 ms).
 *
 * Model: time moves in whole ticks (one second unless a check says otherwise). The owning servers (Authority) answer
 * OLD before the change tick and NEW from it, hand out a TTL, may hand out another TTL from a given tick, and may be
 * down from a given tick. A resolver (Resolver) holds one copy with an expiry tick; a client asks it at every tick,
 * so it goes back to the owner at the very tick its copy runs out. A "phase" is the tick f, from -TTL to -1, at which
 * a resolver fetched the copy it holds when the change happens at tick 0; "all phases" means every f.
 *
 * Checks (every number is derived before the first run, by a separate program; none is widened afterwards):
 *  1. Staleness after a change, all phases, TTL 60 and 3,600: a resolver serves the old answer for f + TTL ticks, so
 *     the stale lengths are 0, 1, ..., TTL - 1, each once (60 and 3,600 different values, the longest 59 and 3,599:
 *     never a full TTL, so the page's "up to" is a ceiling), and no resolver goes back to the old answer afterwards.
 *     A cache that ignores any TTL below 300 s, fed a TTL of 60, has stale lengths 0 to 299 over its 300 phases: the
 *     longest is 299, five times the planned 59 (the first way the block breaks).
 *  2. Share still on the old answer (DR-075): elapsed e ticks after the change, TTL - 1 - e phases are still old for
 *     0 <= e <= TTL - 1 and none after, for every e from 0 to 320 with TTL 300. At 120 s into 300 s: 179 of 300 phases
 *     (59.667 percent) in whole seconds and 1,799 of 3,000 (59.967 percent) in tenth-second ticks, within one phase in
 *     TTL of the page's 60 percent, which is the limit of ever finer ticks.
 *  3. Load on the owner: R resolvers, each with a seeded random phase, a client asking every tick, 7,200 ticks: exactly
 *     R x 7,200 / TTL queries, because each resolver asks once per TTL. For R = 10,000: 2,400,000 at TTL 30, 1,200,000
 *     at 60, 240,000 at 300 and 20,000 at 3,600 (333.33, 166.67, 33.33 and 2.78 a second); 100 times the rate at TTL 60
 *     is the page's 16,667 (the rounded measured rate). A second implementation that jumps from expiry to expiry agrees with the tick-by-tick run
 *     on 200 resolvers at the four TTLs. Clients that ask rarely cost less: one resolver asked at random about every
 *     50 s with TTL 60 goes back to the owner once per 60 + 50 = 110 s, so 600,000 s bring 5,454.5 fetches within 6
 *     sigma = 201.42 (sigma squared = 600,000 x 50^2 / 110^3), that is 54.5 percent of the ceiling of 10,000.
 *  4. Lowering the TTL ahead: the TTL 3,600 is lowered to 60 at tick 0 and the record changes at tick L. The longest
 *     stale time over all phases is max(59, 3,599 - L): 3,599 at L = 0, 2,999 at 600, 599 at 3,000, 60 at 3,539, and
 *     59 at 3,540, 3,541, 3,600 and 86,400. The least L that reaches 59, found by binary search over a model that
 *     never uses the formula, is old TTL - new TTL = 3,540 (270 when 300 is lowered to 30), so a day ahead is plenty.
 *  5. Owner down from tick 0, all phases: a resolver fails at the tick its own copy ends, never before. With TTL 60,
 *     min(60, x + 1) resolvers fail at tick x for every x from 0 to 70, half at x = 29; with TTL 3,600 half fail at
 *     x = 1,799 and all at 3,599.
 *  6. Lookups: 600 lookups a second apart at a resolver 1,500 km away (a round trip of km / 100 ms = 15 ms) with the
 *     owner 4,000 km behind it (40 ms). TTL 60 gives 10 cold lookups and 9,400 ms in all (15.667 ms each); TTL 5
 *     gives 120 cold lookups and 13,800 ms (23 ms each); no lookup is under 15 ms. DR-076: eight names, a copy of each
 *     already at the resolver, take 120 ms one after another and 15 ms all at once; with none of them at the resolver
 *     (each costs 15 + 40 ms) 440 ms and 55 ms.
 */
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class BkDns {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-dns " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void near(String what, double got, double want, double tol) {
        need(Math.abs(got - want) <= tol, what + ": got " + got + ", want " + want + " within " + tol);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String f(double x, int digits) {
        return String.format(Locale.ROOT, "%." + digits + "f", x);
    }

    static final int OLD = 0, NEW = 1, FAILED = -1;

    // The owning servers of the name.
    static final class Authority {
        long changeAt = Long.MAX_VALUE;          // a fetch at or after this tick gets the new answer
        long downFrom = Long.MAX_VALUE;          // a fetch at or after this tick gets no answer
        long ttlOld, ttlNew, ttlSwitchAt = Long.MAX_VALUE;   // a fetch at or after ttlSwitchAt gets ttlNew
        long queries, lastTtl;

        Authority(long ttl) {
            ttlOld = ttl;
            ttlNew = ttl;
        }

        int answer(long t) {
            queries++;
            if (t >= downFrom) return FAILED;
            lastTtl = t >= ttlSwitchAt ? ttlNew : ttlOld;
            return t >= changeAt ? NEW : OLD;
        }
    }

    // One resolver's copy of the answer; floor is the shortest TTL it is willing to honour.
    static final class Resolver {
        long expiresAt = Long.MIN_VALUE;
        int cached = FAILED;
        final long floor;

        Resolver(long floor) {
            this.floor = floor;
        }

        void preload(long fetchedAt, long ttl, int answer) {
            cached = answer;
            expiresAt = fetchedAt + Math.max(ttl, floor);
        }

        int lookup(long t, Authority a) {
            if (t < expiresAt) return cached;
            int answer = a.answer(t);
            if (answer == FAILED) return FAILED;
            cached = answer;
            expiresAt = t + Math.max(a.lastTtl, floor);
            return answer;
        }
    }

    // ---------- part 1: stale time after a change, over all phases ----------
    static final class Stale {
        long max = -1, min = Long.MAX_VALUE, regressions;
        int distinct;
    }

    static Stale staleAllPhases(long ttl, long floor) {
        long span = Math.max(ttl, floor);
        Stale res = new Stale();
        Set<Long> lengths = new HashSet<>();
        for (long f = -span; f < 0; f++) {
            Authority a = new Authority(ttl);
            a.changeAt = 0;
            Resolver r = new Resolver(floor);
            r.preload(f, ttl, OLD);
            long t = 0, stale = 0;
            while (r.lookup(t, a) == OLD) {
                stale++;
                t++;
            }
            lengths.add(stale);
            res.max = Math.max(res.max, stale);
            res.min = Math.min(res.min, stale);
            for (long k = 0; k < 2 * span; k++, t++) {
                if (r.lookup(t, a) != NEW) res.regressions++;
            }
        }
        res.distinct = lengths.size();
        return res;
    }

    static void partStale() {
        Stale a = staleAllPhases(60, 0);
        eq("1a distinct stale lengths, TTL 60", a.distinct, 60);
        eq("1b longest stale time, TTL 60", a.max, 59);
        eq("1c shortest stale time, TTL 60", a.min, 0);
        eq("1d lookups that went back to the old answer, TTL 60", a.regressions, 0);
        Stale b = staleAllPhases(3600, 0);
        eq("1e distinct stale lengths, TTL 3,600", b.distinct, 3600);
        eq("1f longest stale time, TTL 3,600", b.max, 3599);
        eq("1g shortest stale time, TTL 3,600", b.min, 0);
        eq("1h lookups that went back to the old answer, TTL 3,600", b.regressions, 0);
        Stale c = staleAllPhases(60, 300);
        eq("1i distinct stale lengths, cache that ignores TTLs under 300", c.distinct, 300);
        eq("1j longest stale time with a floor of 300", c.max, 299);
        eq("1k that is five times the planned 59 (rounded down)", c.max / a.max, 5);
        note("1. stale time after a change: 0 to TTL - 1 ticks, each once (59 s at TTL 60, 3,599 s at 3,600); a cache that ignores TTLs under 300 s keeps the old answer up to " + c.max + " s");
    }

    // ---------- part 2: share still on the old answer ----------
    static long stillOld(long ttl, long elapsed) {
        long count = 0;
        for (long f = -ttl; f < 0; f++) {
            Authority a = new Authority(ttl);
            a.changeAt = 0;
            Resolver r = new Resolver(0);
            r.preload(f, ttl, OLD);
            if (r.lookup(elapsed, a) == OLD) count++;
        }
        return count;
    }

    static void partShare() {
        long off = 0;
        for (long e = 0; e <= 320; e++) {
            long want = Math.max(0, 300 - 1 - e);
            if (stillOld(300, e) != want) off++;
        }
        eq("2a elapsed ticks where the count differs from TTL - 1 - e (TTL 300)", off, 0);
        long whole = stillOld(300, 120);
        eq("2b phases still old 120 s into 300 s, whole seconds", whole, 179);
        near("2c share, whole seconds, against the page's 60 percent", 100.0 * whole / 300, 60, 100.0 / 300 + 1e-9);
        long fine = stillOld(3000, 1200);
        eq("2d phases still old 120 s into 300 s, tenth-second ticks", fine, 1799);
        near("2e share, tenth-second ticks, against the page's 60 percent", 100.0 * fine / 3000, 60, 100.0 / 3000 + 1e-9);
        note("2. share still on the old answer 120 s into 300 s: " + f(100.0 * whole / 300, 3) + " with whole seconds, " + f(100.0 * fine / 3000, 3) + " with tenth-second ticks; the page's 60 is the limit");
    }

    // ---------- part 3: load on the owner ----------
    static long queriesTickByTick(int resolvers, long ttl, long window, long seed) {
        Random rnd = new Random(seed);
        Authority a = new Authority(ttl);
        Resolver[] rs = new Resolver[resolvers];
        for (int i = 0; i < resolvers; i++) {
            rs[i] = new Resolver(0);
            rs[i].preload(-1 - rnd.nextInt((int) ttl), ttl, OLD);
        }
        for (long t = 0; t < window; t++) {
            for (Resolver r : rs) r.lookup(t, a);
        }
        return a.queries;
    }

    static long queriesByJumping(int resolvers, long ttl, long window, long seed) {
        Random rnd = new Random(seed);
        Authority a = new Authority(ttl);
        for (int i = 0; i < resolvers; i++) {
            Resolver r = new Resolver(0);
            r.preload(-1 - rnd.nextInt((int) ttl), ttl, OLD);
            for (long t = r.expiresAt; t < window; t = r.expiresAt) r.lookup(t, a);
        }
        return a.queries;
    }

    static double gap(Random rnd, double rate) {
        return -StrictMath.log(1.0 - rnd.nextDouble()) / rate;
    }

    static long sparseFetches(double rate, double ttl, double horizon, long seed) {
        Random rnd = new Random(seed);
        double t = 0, expires = -1;
        long fetches = 0;
        while (true) {
            t += gap(rnd, rate);
            if (t >= horizon) break;
            if (t >= expires) {
                fetches++;
                expires = t + ttl;
            }
        }
        return fetches;
    }

    static void partLoad() {
        final long window = 7200;
        long[] ttls = {30, 60, 300, 3600};
        long[] want = {2400000, 1200000, 240000, 20000};
        long[] measured = new long[ttls.length];
        for (int i = 0; i < ttls.length; i++) {
            long jump = queriesByJumping(10000, ttls[i], window, 100 + i);
            measured[i] = jump;
            eq("3a queries in 7,200 ticks, 10,000 resolvers, TTL " + ttls[i], jump, want[i]);
            long ticked = queriesTickByTick(200, ttls[i], window, 200 + i);
            long jumped = queriesByJumping(200, ttls[i], window, 200 + i);
            eq("3c tick by tick and jumping agree for 200 resolvers, TTL " + ttls[i], ticked, jumped);
            eq("3d 200 resolvers ask 200 x window / TTL times, TTL " + ttls[i], ticked, 200L * window / ttls[i]);
        }
        eq("3f a hundred times the measured rate at TTL 60 rounds to the page's 16,667 a second", Math.round(100.0 * measured[1] / window), 16667);

        double rate = 1.0 / 50, ttl = 60, horizon = 600000;
        double cycle = ttl + 1 / rate;
        double mean = horizon / cycle;
        double sigma = Math.sqrt(horizon * (1 / rate) * (1 / rate) / (cycle * cycle * cycle));
        long got = sparseFetches(rate, ttl, horizon, 20261225L);
        near("3j fetches for a resolver asked about every 50 s", got, mean, 6 * sigma);
        need(got < horizon / ttl, "3k rare clients cost less than the ceiling of one fetch per TTL");
        note("3. owner load: exactly R x window / TTL queries (10,000 resolvers, TTL 60: 166.67 a second, so 16,667 at a million); a resolver asked about every 50 s fetched "
                + got + " times in 600,000 s against " + f(mean, 1) + " expected and a ceiling of 10,000");
    }

    // ---------- part 4: lowering the TTL ahead ----------
    static long worstStale(long lead, long oldTtl, long newTtl) {
        long worst = 0;
        for (long f = -oldTtl; f < 0; f++) {
            Authority a = new Authority(oldTtl);
            a.ttlNew = newTtl;
            a.ttlSwitchAt = 0;
            a.changeAt = lead;
            Resolver r = new Resolver(0);
            r.preload(f, oldTtl, OLD);
            long t = r.expiresAt;
            while (t < lead) {
                r.lookup(t, a);
                t = r.expiresAt;
            }
            long stale = 0;
            for (t = lead; r.lookup(t, a) == OLD; t++) stale++;
            worst = Math.max(worst, stale);
        }
        return worst;
    }

    static long smallestLead(long oldTtl, long newTtl) {
        long lo = 0, hi = 86400;
        while (lo < hi) {
            long mid = (lo + hi) / 2;
            if (worstStale(mid, oldTtl, newTtl) <= newTtl - 1) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static void partLowerAhead() {
        long[] leads = {0, 1, 600, 3000, 3539, 3540, 3541, 3600, 86400};
        long[] want = {3599, 3598, 2999, 599, 60, 59, 59, 59, 59};
        for (int i = 0; i < leads.length; i++) {
            eq("4a longest stale time with a lead of " + leads[i], worstStale(leads[i], 3600, 60), want[i]);
        }
        eq("4b least lead that reaches the new TTL less one", smallestLead(3600, 60), 3540);
        eq("4c the same for 300 lowered to 30", smallestLead(300, 30), 270);
        note("4. lowering 3,600 to 60: longest stale time max(59, 3,599 - lead); the least lead is 3,540 s (old TTL minus new TTL), so a day ahead is far more than needed");
    }

    // ---------- part 5: the owner is down ----------
    static long failingAt(long ttl, long x) {
        long n = 0;
        for (long f = -ttl; f < 0; f++) {
            Authority a = new Authority(ttl);
            a.downFrom = 0;
            Resolver r = new Resolver(0);
            r.preload(f, ttl, OLD);
            if (r.lookup(x, a) == FAILED) n++;
        }
        return n;
    }

    static long firstFailure(long f, long ttl) {
        Authority a = new Authority(ttl);
        a.downFrom = 0;
        Resolver r = new Resolver(0);
        r.preload(f, ttl, OLD);
        long t = 0;
        while (r.lookup(t, a) != FAILED) t++;
        return t;
    }

    static void partOwnerDown() {
        long off = 0;
        for (long x = 0; x <= 70; x++) {
            if (failingAt(60, x) != Math.min(60, x + 1)) off++;
        }
        eq("5a ticks where failing resolvers differ from min(60, x + 1), TTL 60", off, 0);
        long half60 = 0;
        for (long x = 0; x < 60; x++) {
            if (failingAt(60, x) * 2 >= 60) {
                half60 = x;
                break;
            }
        }
        eq("5b first tick with half failing, TTL 60", half60, 29);
        eq("5c failing at tick 1,798, TTL 3,600", failingAt(3600, 1798), 1799);
        eq("5d failing at tick 1,799, TTL 3,600 (half)", failingAt(3600, 1799), 1800);
        eq("5e failing at tick 3,599, TTL 3,600 (all)", failingAt(3600, 3599), 3600);
        long early = 0;
        for (long f = -60; f < 0; f++) {
            if (firstFailure(f, 60) != f + 60) early++;
        }
        for (long f = -3600; f < 0; f++) {
            if (firstFailure(f, 3600) != f + 3600) early++;
        }
        eq("5f resolvers that failed before, or after, their own copy ended", early, 0);
        note("5. owner down: a resolver fails when its own copy ends; half of them by tick 29 at TTL 60 and by tick 1,799 at TTL 3,600, all within one TTL");
    }

    // ---------- part 6: lookups cost ----------
    static long rtt(long km) {
        return km / 100;                                   // ms, a round trip at about 200,000 km a second
    }

    // eight different names, each in a copy of its own at the resolver, warm (still valid) or cold (never fetched)
    static long[] lookupEight(boolean warm) {
        long sequential = 0, together = 0;
        for (int name = 0; name < 8; name++) {
            Authority a = new Authority(300);
            Resolver r = new Resolver(0);
            if (warm) r.preload(-10, 300, OLD);
            long before = a.queries;
            r.lookup(0, a);
            long ms = rtt(1500) + (a.queries > before ? rtt(4000) : 0);
            sequential += ms;
            together = Math.max(together, ms);
        }
        return new long[]{sequential, together};
    }

    static void partLatency() {
        long[] ttls = {60, 5};
        long[] wantCold = {10, 120};
        long[] wantTotal = {9400, 13800};
        for (int i = 0; i < ttls.length; i++) {
            Authority a = new Authority(ttls[i]);
            Resolver r = new Resolver(0);
            long total = 0, minimum = Long.MAX_VALUE, cold = 0;
            for (long t = 0; t < 600; t++) {
                long before = a.queries;
                r.lookup(t, a);
                boolean wentToOwner = a.queries > before;
                long ms = rtt(1500) + (wentToOwner ? rtt(4000) : 0);
                if (wentToOwner) cold++;
                total += ms;
                minimum = Math.min(minimum, ms);
            }
            eq("6a cold lookups with TTL " + ttls[i], cold, wantCold[i]);
            eq("6b total time of 600 lookups with TTL " + ttls[i] + " in ms", total, wantTotal[i]);
            eq("6c shortest lookup in ms", minimum, 15);
        }
        long[] warm = lookupEight(true);
        long[] cold = lookupEight(false);
        eq("6d eight names one after another, resolver warm, ms", warm[0], 120);
        eq("6e eight names at once, resolver warm, ms", warm[1], 15);
        eq("6f eight names one after another, resolver cold, ms", cold[0], 440);
        eq("6g eight names at once, resolver cold, ms", cold[1], 55);
        note("6. 600 lookups through a resolver 1,500 km away: TTL 60 means 10 trips to the owner and 15.67 ms each, TTL 5 means 120 trips and 23 ms each");
    }

    public static void main(String[] args) {
        partStale();
        partShare();
        partLoad();
        partLowerAhead();
        partOwnerDown();
        partLatency();
        System.out.println("OK B-dns checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
