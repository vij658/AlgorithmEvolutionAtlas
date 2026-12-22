// V1 · 2026-12-22 17:14 CST
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * Referee for B-tenant-isolation: a shared pool, a rate cap for each tenant, cells chosen by a hash of the tenant id, and
 * a check that a tenant's data is reachable only with that tenant's own identity.
 * Model: a pool serves 1,000 calls a tick (a tick is a second). Each tick tenants offer calls; when the demand is over the
 * capacity the pool admits 1,000 of the calls offered, chosen uniformly at random (no tenant is favoured). Tenants 0 to 98
 * offer 8 a tick and tenant 99 offers 800. A cap is a token bucket per tenant with a burst and a refill of the cap, full at
 * the start, refilled at the end of every tick. Bounds worked out before the first run (the run only confirms them):
 *  a. No cap. Demand 99 x 8 + 800 = 1,592 against 1,000. Each call is admitted with chance 1,000 / 1,592 = 0.628141 (62.8
 *     percent) and every tenant loses 1 - 0.628141 = 0.371859 (37.2 percent; DR-169 gives 37.18592965). A tenant that offers
 *     K calls a tick has a hypergeometric number admitted: mean K x 1,000 / 1,592 and variance 1,000 x (K / 1,592) x
 *     (1 - K / 1,592) x (592 / 1,591). Over T = 2,000 ticks: a quiet tenant (K = 8) has mean 10,050.25, variance 2,000 x 1.8604 =
 *     3,720.9, six standard deviations 366; the noisy tenant (K = 800) has mean 1,005,025.1, variance 2,000 x 93.020 = 186,041,
 *     six standard deviations 2,588; the 99 quiet tenants together (K = 792, the same variance as 800) lose 0.371859 within
 *     2,588 / 1,584,000 = 0.00163. The pool is full every tick, so 2,000,000 calls are admitted in all, exactly.
 *  b. Cap of 20. A quiet tenant uses 8 of its 20 tokens and the refill restores them, the noisy tenant uses all 20 every
 *     tick: the pool sees 99 x 8 + 20 = 812 every tick, sheds nothing, every quiet call is served (loss exactly 0) and the
 *     noisy tenant is served 20 x 2,000 = 40,000 of 1,600,000 (2.5 percent).
 *  c. Size of the cap. For a cap c of 8 or more the demand is 792 + c and the pool sheds max(0, c - 208) calls a tick: the
 *     largest cap with no loss is 208 (1,000 - 792) and at 209 one call a tick is shed. With m tenants at a cap of 20 the
 *     demand is 800 + 12 m (each moves from 8 to 20) and the pool sheds max(0, 12 m - 200): nothing up to m = 16 (992), 4 a tick
 *     at m = 17 (1,004), 1,000 a tick at m = 100 (all caps together are 2,000 against 1,000).
 *  d. Idle capacity. With every other tenant silent the noisy tenant offers 800, which fits under 1,000: with no cap all 800
 *     are served; with the cap 20 are served, 780 a tick are refused and 980 of the 1,000 stand idle.
 *  e. The weakest layer that is still shared. Behind the front pool, a database with 1,000 calls a tick and no limit for a
 *     tenant. A quiet request makes 1 database call, a request of the noisy tenant makes w (invented: the page gives no
 *     figure). The front admits 812 requests, the database is asked for 792 + 20 w calls: nothing is shed while w is 10 or
 *     less (992) and 12 a tick at w = 11 (1,012), exactly. At w = 20 the database is asked for 1,192, the quiet calls
 *     lose 1 - 1,000 / 1,192 = 0.161074, a hypergeometric count with K = 792, N = 1,192, n = 1,000: variance 1,000 x
 *     (792 / 1,192) x (400 / 1,192) x (192 / 1,191) = 35.944, six standard deviations of 2,000 ticks 1,609 calls, so the loss is
 *     within 1,609 / 1,584,000 = 0.00102 of it. With a limit of 10 database calls a tick for each tenant (an equal share,
 *     1,000 / 100) the database is asked for 792 + 10 = 802 whatever w is, and the quiet tenants lose exactly 0.
 *  f. Cells. 10,000 tenant ids hashed by SHA-256 and taken mod k: the number in a cell is binomial (10,000, 1 / k), so within
 *     6 x sqrt(10,000 / k x (1 - 1 / k)) of 10,000 / k (k = 10: 1,000 +- 180). The cell sizes add up to 10,000, so the share of
 *     tenants lost when one cell fails is its size over 10,000, 10 percent +- 1.8 points for k = 10 and 100 percent for k = 1,
 *     and the mean over the cells is exactly 1 / k. A broken variant, a 'hash' that is only the length of the id, sees ids of
 *     4 lengths (8, 9, 10 and 11 characters: 10, 90, 900 and 9,000 ids), so for k of 2 or more some cell holds at least 9,000
 *     of the 10,000, far over the bound (at most 5,000 + 6 x 50 = 5,300 for k = 2).
 *  g. Access. Twelve tenants t0 to t11 of three items each, keyed like "t4/i2": 12 x 36 = 432 (identity, item) pairs, of
 *     which 36 are an identity's own items and 396 are another tenant's. The rule "the key starts with the identity and a
 *     slash" allows exactly the 36 and leaks nothing. A variant that checks only that the key starts with the identity
 *     allows 42: t1 reads the items of t10 and t11 (2 x 3 = 6). A data layer that trusts anything that got in allows all 432,
 *     396 of them across tenants. The leak count must see both broken variants.
 * Left out: the price of a copy of the machinery for each cell, shuffle sharding and account boundaries (looked up, never
 * guessed), and how well a real hash spreads real ids.
 */
public class BkTenantIsolation {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-tenant-isolation " + why);
            System.exit(1);
        }
    }

    static final int CAPACITY = 1_000, QUIET = 8, NOISY = 800, TENANTS = 100;     // the last tenant is the noisy one

    /** A rate cap: a burst of tokens, refilled by a fixed number at the end of every tick. */
    static class Bucket {
        final int burst, rate;
        int tokens;
        Bucket(int burst, int rate) { this.burst = burst; this.rate = rate; this.tokens = burst; }
        int take(int want) { int got = Math.min(tokens, want); tokens -= got; return got; }
        void refill() { tokens = Math.min(burst, tokens + rate); }
    }

    /** One tick of a pool: demand[t] calls from tenant t; over capacity, a uniformly random subset of 'capacity' calls is admitted. */
    static int[] tick(SplittableRandom rnd, int[] demand, int capacity, int[] scratch) {
        int total = 0;
        for (int d : demand) total += d;
        int[] admitted = new int[demand.length];
        if (total <= capacity) {
            System.arraycopy(demand, 0, admitted, 0, demand.length);
            return admitted;
        }
        int idx = 0;
        for (int t = 0; t < demand.length; t++) for (int j = 0; j < demand[t]; j++) scratch[idx++] = t;
        for (int i = 0; i < capacity; i++) {                                    // partial shuffle: the first 'capacity' places are a uniform subset
            int j = i + rnd.nextInt(total - i);
            int tmp = scratch[i]; scratch[i] = scratch[j]; scratch[j] = tmp;
            admitted[scratch[i]]++;
        }
        return admitted;
    }

    static class Result {
        long[] admitted, offered;
        long shed;
        int minDemand = Integer.MAX_VALUE, maxDemand;
    }

    /** Ticks of a pool; cap 0 means no cap, otherwise each tenant has a token bucket of that burst and refill. */
    static Result run(SplittableRandom rnd, int ticks, int[] offer, int cap, int capacity, int[] scratch) {
        int n = offer.length;
        Result r = new Result();
        r.admitted = new long[n];
        r.offered = new long[n];
        Bucket[] buckets = null;
        if (cap > 0) {
            buckets = new Bucket[n];
            for (int i = 0; i < n; i++) buckets[i] = new Bucket(cap, cap);
        }
        int[] demand = new int[n];
        for (int t = 0; t < ticks; t++) {
            int total = 0;
            for (int i = 0; i < n; i++) {
                r.offered[i] += offer[i];
                if (buckets == null) demand[i] = offer[i];
                else { demand[i] = buckets[i].take(offer[i]); buckets[i].refill(); }
                total += demand[i];
            }
            r.minDemand = Math.min(r.minDemand, total);
            r.maxDemand = Math.max(r.maxDemand, total);
            int[] adm = tick(rnd, demand, capacity, scratch);
            int got = 0;
            for (int i = 0; i < n; i++) { r.admitted[i] += adm[i]; got += adm[i]; }
            r.shed += total - got;
        }
        return r;
    }

    /** The offers of 100 tenants when the last m of them are noisy. */
    static int[] offers(int m) {
        int[] o = new int[TENANTS];
        for (int i = 0; i < TENANTS; i++) o[i] = i >= TENANTS - m ? NOISY : QUIET;
        return o;
    }

    static double hyperVar(int population, int successes, int draws) {
        double p = (double) successes / population;
        return draws * p * (1 - p) * ((double) (population - draws) / (population - 1));
    }

    static long hash(String id) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(id.getBytes(StandardCharsets.UTF_8));
            long v = 0;
            for (int i = 0; i < 8; i++) v = (v << 8) | (h[i] & 0xff);
            return v;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // access: items are keyed "tX/iY"; the real rule and two broken variants
    static boolean canRead(String identity, String key) { return key.startsWith(identity + "/"); }
    static boolean canReadPrefix(String identity, String key) { return key.startsWith(identity); }                      // forgets the separator: t1 matches t10
    static boolean canReadTrusting(String identity, int tenants) {                                                       // anyone who got in
        int n = Integer.parseInt(identity.substring(1));
        return n >= 0 && n < tenants;
    }

    public static void main(String[] args) {
        SplittableRandom rnd = new SplittableRandom(20261222L);
        int[] scratch = new int[4_096];
        final int T = 2_000;

        // a. no cap: everyone loses 37.2 percent
        Result none = run(rnd, T, offers(1), 0, CAPACITY, scratch);
        long all = 0;
        for (long a : none.admitted) all += a;
        need(all == (long) CAPACITY * T, "the pool is full every tick, so 2,000,000 calls should be admitted, but " + all);
        need(none.minDemand == 1_592 && none.maxDemand == 1_592, "the demand should be 99 x 8 + 800 = 1,592 every tick");
        double keep = 1_000.0 / 1_592;
        need(Math.abs(100 * (1 - keep) - 37.18592965) < 1e-6, "the loss without a cap should be 37.18592965 percent (DR-169)");
        double sdQuiet = Math.sqrt(T * hyperVar(1_592, QUIET, CAPACITY)), sdNoisy = Math.sqrt(T * hyperVar(1_592, NOISY, CAPACITY));
        for (int i = 0; i < TENANTS - 1; i++)
            need(Math.abs(none.admitted[i] - T * QUIET * keep) <= 6 * sdQuiet, "quiet tenant " + i + ": admitted " + none.admitted[i] + " should be within " + 6 * sdQuiet + " of " + T * QUIET * keep);
        need(Math.abs(none.admitted[TENANTS - 1] - T * NOISY * keep) <= 6 * sdNoisy, "the noisy tenant: admitted " + none.admitted[TENANTS - 1] + " should be within " + 6 * sdNoisy + " of " + T * NOISY * keep);
        long quietAdmitted = all - none.admitted[TENANTS - 1];
        double quietLoss = 1 - (double) quietAdmitted / (99L * QUIET * T);
        double sdAll = Math.sqrt(T * hyperVar(1_592, 792, CAPACITY));
        need(Math.abs(quietLoss - (1 - keep)) <= 6 * sdAll / (99.0 * QUIET * T), "the quiet tenants together should lose 37.2 percent, but " + quietLoss);
        need(Math.abs(sdAll - sdNoisy) < 1e-9, "a draw of 792 and a draw of 800 from 1,592 should have the same variance");
        notes.append("no cap: demand 1,592 against 1,000; the 99 quiet tenants lose " + String.format("%.4f", quietLoss) + " (exact 0.3719), the noisy tenant " + String.format("%.4f", 1 - (double) none.admitted[TENANTS - 1] / ((long) NOISY * T)) + "\n");

        // b. a cap of 20
        Result capped = run(rnd, T, offers(1), 20, CAPACITY, scratch);
        need(capped.minDemand == 812 && capped.maxDemand == 812, "with a cap of 20 the pool should see 812 every tick");
        need(capped.shed == 0, "with a cap of 20 the pool should shed nothing, but " + capped.shed);
        for (int i = 0; i < TENANTS - 1; i++) need(capped.admitted[i] == (long) QUIET * T, "quiet tenant " + i + " should lose nothing with a cap of 20");
        need(capped.admitted[TENANTS - 1] == 20L * T, "the noisy tenant should be served 20 a tick");
        need(capped.admitted[TENANTS - 1] == 40_000 && capped.offered[TENANTS - 1] == 1_600_000 && capped.admitted[TENANTS - 1] * 40 == capped.offered[TENANTS - 1], "the noisy tenant should be served 40,000 of 1,600,000 (2.5 percent)");
        notes.append("cap 20: the pool sees 812 a tick, sheds " + capped.shed + "; quiet tenants lose 0; the noisy tenant is served 2.5 percent\n");

        // d. idle capacity with every other tenant silent
        int[] alone = new int[TENANTS];
        alone[TENANTS - 1] = NOISY;
        Result aloneFree = run(rnd, 50, alone, 0, CAPACITY, scratch), aloneCapped = run(rnd, 50, alone, 20, CAPACITY, scratch);
        need(aloneFree.admitted[TENANTS - 1] == 800L * 50 && aloneFree.shed == 0, "alone, the noisy tenant should be fully served when there is no cap");
        need(aloneCapped.admitted[TENANTS - 1] == 20L * 50 && aloneCapped.offered[TENANTS - 1] - aloneCapped.admitted[TENANTS - 1] == 780L * 50, "alone, the cap should refuse 780 a tick");
        need(CAPACITY - 20 == 980 && NOISY < CAPACITY, "the refused calls would have fitted: 980 of the capacity stands idle");
        notes.append("noisy tenant alone: no cap serves 800 a tick; cap 20 refuses 780 a tick with 980 of 1,000 idle\n");

        // c. the size of the cap, and how many tenants at the cap the pool can take
        int largest = -1;
        for (int cap = 8; cap <= 300; cap++) {
            Result r = run(rnd, 20, offers(1), cap, CAPACITY, scratch);
            need(r.minDemand == 792 + cap && r.maxDemand == 792 + cap, "cap " + cap + ": the demand should be 792 + cap");
            need(r.shed == 20L * Math.max(0, cap - 208), "cap " + cap + ": the pool should shed " + 20L * Math.max(0, cap - 208) + " in 20 ticks, but " + r.shed);
            if (r.shed == 0) largest = cap;
        }
        need(largest == 208, "the largest cap with no loss should be 208, but " + largest);
        int safe = -1;
        for (int m = 0; m <= TENANTS; m++) {
            Result r = run(rnd, 20, offers(m), 20, CAPACITY, scratch);
            need(r.minDemand == 800 + 12 * m && r.maxDemand == 800 + 12 * m, "m=" + m + ": the demand should be 800 + 12 m");
            need(r.shed == 20L * Math.max(0, 12 * m - 200), "m=" + m + ": the pool should shed " + 20L * Math.max(0, 12 * m - 200) + " in 20 ticks, but " + r.shed);
            if (r.shed == 0) safe = m;
        }
        need(safe == 16, "up to 16 tenants at the cap of 20 should fit, but " + safe);
        need(TENANTS * 20 == 2_000, "the caps of 100 tenants add up to 2,000");
        notes.append("largest cap with no loss " + largest + "; tenants that can sit at a cap of 20 together " + safe + " (17 shed 4 a tick, 100 shed 1,000 a tick)\n");

        // e. the database behind the caps
        for (int w : new int[] {1, 5, 10}) {
            double[] r = database(rnd, 50, w, 0, scratch);
            need(r[0] == 0 && r[1] == 792 + 20 * w, "w=" + w + ": a database asked for " + (792 + 20 * w) + " calls should shed nothing");
        }
        double[] eleven = database(rnd, 50, 11, 0, scratch);
        need(eleven[0] == 12.0 * 50 && eleven[1] == 1_012, "w=11: the database should shed 12 calls a tick, but " + eleven[0] / 50);
        double[] twenty = database(rnd, T, 20, 0, scratch);
        double meanLoss = 1 - 1_000.0 / 1_192, sdDb = Math.sqrt(T * hyperVar(1_192, 792, CAPACITY));
        need(twenty[1] == 1_192, "w=20: the database should be asked for 1,192 calls a tick");
        need(Math.abs(twenty[2] - meanLoss) <= 6 * sdDb / (792.0 * T), "w=20: the quiet tenants should lose 16.1 percent at the database, but " + twenty[2]);
        need(twenty[2] > 0.15, "a front cap that holds at the front should leave the quiet tenants losing at a shared database");
        for (int w : new int[] {1, 5, 10, 11, 20, 100}) {
            double[] limited = database(rnd, 50, w, 10, scratch);
            need(limited[0] == 0 && limited[1] == 802 && limited[2] == 0, "w=" + w + ": with a limit of 10 database calls each the database should be asked for 802 and shed nothing");
        }
        notes.append("database behind the caps: w=20 calls per noisy request asks for 1,192 and the quiet tenants lose " + String.format("%.4f", twenty[2]) + " (exact 0.1611); with a limit of 10 calls a tick each, 802 asked and 0 lost\n");

        // f. cells chosen by a hash
        final int N = 10_000;
        for (int k : new int[] {1, 2, 5, 10, 20}) {
            int[] size = new int[k];
            int[] cellOf = new int[N];
            for (int i = 0; i < N; i++) {
                cellOf[i] = (int) Math.floorMod(hash("tenant-" + i), (long) k);
                size[cellOf[i]]++;
            }
            int sum = 0, biggest = 0;
            double sd = Math.sqrt((double) N / k * (1 - 1.0 / k));
            for (int c = 0; c < k; c++) {
                need(Math.abs(size[c] - (double) N / k) <= 6 * sd, "k=" + k + ": cell " + c + " has " + size[c] + ", which should be within " + 6 * sd + " of " + (double) N / k);
                sum += size[c];
                biggest = Math.max(biggest, size[c]);
            }
            need(sum == N, "k=" + k + ": the cells should hold all the tenants");
            double meanShare = 0;
            for (int c = 0; c < k; c++) meanShare += (double) size[c] / N;               // the share lost if cell c fails
            meanShare /= k;
            need(Math.abs(meanShare - 1.0 / k) < 1e-12, "k=" + k + ": the share lost when one cell fails should average 1 / k");
            if (k == 1) need(size[0] == N, "with one cell everyone is down when it fails");
            // a broken variant, so that the bound can fail: a 'hash' that is only the length of the id puts nearly everyone in one cell
            int[] badSize = new int[k];
            for (int i = 0; i < N; i++) badSize[("tenant-" + i).length() % k]++;
            int badBiggest = 0;
            for (int c = 0; c < k; c++) badBiggest = Math.max(badBiggest, badSize[c]);
            if (k >= 2) need(badBiggest > (double) N / k + 6 * sd, "k=" + k + ": a length-of-id 'hash' should break the cell-size bound, but its biggest cell is " + badBiggest);
            notes.append("k=" + k + ": cells of " + (N / k) + " expected, largest " + biggest + " (a share of " + String.format("%.1f", 100.0 * biggest / N) + " percent lost if it fails); a length-of-id 'hash' puts " + badBiggest + " in one cell\n");
        }

        // g. access: only the owner's identity reads an item
        int tenants = 12, perTenant = 3;
        int[] allowed = new int[3], leaks = new int[3];                                  // rule: owner only, prefix without the slash, trusts anything inside
        int pairs = 0;
        for (int identity = 0; identity < tenants; identity++) {
            for (int owner = 0; owner < tenants; owner++) {
                for (int item = 0; item < perTenant; item++) {
                    String key = "t" + owner + "/i" + item, who = "t" + identity;
                    boolean[] ok = {canRead(who, key), canReadPrefix(who, key), canReadTrusting(who, tenants)};
                    pairs++;
                    for (int v = 0; v < 3; v++) if (ok[v]) { allowed[v]++; if (owner != identity) leaks[v]++; }
                    need(canRead(who, key) == (owner == identity), "identity " + who + " reading " + key + ": allowed exactly when it is the owner");
                }
            }
        }
        need(pairs == 432, "12 tenants of 3 items against 12 identities should give 432 pairs");
        need(allowed[0] == 36 && leaks[0] == 0, "the owner-only rule should allow the 36 own items and leak nothing, but allowed " + allowed[0] + " and leaked " + leaks[0]);
        need(allowed[1] == 42 && leaks[1] == 6, "the prefix check should let t1 read t10 and t11 (6 items): 42 allowed, 6 leaked, but " + allowed[1] + " and " + leaks[1]);
        need(allowed[2] == 432 && leaks[2] == 396, "the trusting data layer should allow all 432 pairs, 396 of them across tenants, but " + allowed[2] + " and " + leaks[2]);
        notes.append("access: 432 pairs; owner-only allows " + allowed[0] + " and leaks " + leaks[0] + "; a prefix check without the slash leaks " + leaks[1] + "; a data layer that trusts anything inside leaks " + leaks[2] + "\n");

        System.out.println("OK B-tenant-isolation checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }

    /**
     * The front caps (20 a tick) sit in front of a database with 1,000 calls a tick. Quiet tenants make 1 call per request, the noisy
     * tenant makes w calls per admitted request; dbLimit 0 means no limit per tenant at the database, otherwise at most dbLimit calls
     * a tick from one tenant. Returns {calls shed in all, calls asked for each tick, share of the quiet tenants' calls lost}.
     */
    static double[] database(SplittableRandom rnd, int ticks, int w, int dbLimit, int[] scratch) {
        Bucket[] front = new Bucket[TENANTS];
        for (int i = 0; i < TENANTS; i++) front[i] = new Bucket(20, 20);
        int[] offer = offers(1);
        double shed = 0, asked = 0, quietOffered = 0, quietAdmitted = 0;
        for (int t = 0; t < ticks; t++) {
            int[] calls = new int[TENANTS];
            int frontTotal = 0;
            for (int i = 0; i < TENANTS; i++) {
                int requests = front[i].take(offer[i]);
                front[i].refill();
                frontTotal += requests;
                int c = i == TENANTS - 1 ? requests * w : requests;
                calls[i] = dbLimit > 0 ? Math.min(c, dbLimit) : c;
            }
            need(frontTotal == 812 && frontTotal <= CAPACITY, "the front should see 812 requests, under its capacity");
            int total = 0;
            for (int c : calls) total += c;
            int[] adm = tick(rnd, calls, CAPACITY, scratch);
            int got = 0;
            for (int i = 0; i < TENANTS; i++) {
                got += adm[i];
                if (i < TENANTS - 1) { quietOffered += offer[i]; quietAdmitted += adm[i]; }
            }
            shed += total - got;
            asked = total;
        }
        return new double[] {shed, asked, 1 - quietAdmitted / quietOffered};
    }
}
