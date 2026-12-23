// V1 · 2026-12-22 20:29 CST
// Referee for block B-secondary-index (layer 4: an index is a second partitioning of the same records, kept by a feed).
// Prints "OK B-secondary-index checks=N" and exits 0, or "FAIL B-secondary-index <what>" and exits 1; with an argument it prints notes.
//
// MODEL. Orders sit in P = 8 base stores, cut by the hash of the order id. An order has four fields: customer (C = 5,000
// values), status (4 values: open 90, paid 4, shipped 3, closed 3 of every 100), region (R = 20 values) and amount (never
// indexed). An index on a field is Q = 8 more stores cut by the hash of the field's VALUE; its entry is the pair (value, id).
// Indexes 0, 1, 2 are on customer, status, region; a table keeps the first k of them. A store write is one put or one remove
// in one store, and the program counts them. Every base write puts changes on a feed with a due tick; the index applies the
// changes whose tick has come, in due order (ties in write order). A query through the index asks ONE store; a query by scan
// asks all P base stores.
//
// CHECKS, with every bound derived before the first run (n = 100,000 orders, U = 50,000 updates, D = 20,000 deletes):
//  a. Write cost, exact: 12,000 inserts (the page's one second, DR-129) cost 12,000 x (1 + k) store writes for k = 0..3:
//     12,000 in the base and 12,000 in each index; k = 3 gives 48,000. Deleting them again costs the same and leaves the
//     base and every index empty.
//  b. Mixed run, k = 3: n inserts, U updates of a random field of a random order (new value always different), D deletes of
//     distinct orders. Writes counted by the stores equal the cost rule counted from the operation list: insert and delete
//     1 + k; update of an indexed field 1 + 2 (remove the old entry, write the new one); update of amount 1. Updates per
//     field lie in 12,500 +- 6 x 96.82 = [11,919, 13,081] (Binomial(U, 1/4)). Then for EVERY value of every indexed field
//     (5,024 queries) the index answer equals the answer of a scan of the base; each index holds exactly n - D = 80,000
//     entries; each entry sits in the store of its value; the base equals the generator's own final records.
//  c. Broken variant (an update leaves the old entry): the rows the index returns that a scan does not (no longer at that
//     value, or deleted) number EXACTLY (distinct (order, value) pairs ever held, from the operation list) - n, per index;
//     the scan's rows are never missed; the index holds pairs - D entries; an indexed update costs 2 instead of 3. Each index
//     returns at least 11,000 wrong rows: they number at least the orders that got one or more updates of the field,
//     n x (1 - exp(-lambda)) = 11,236 for the fewest updates allowed in b (lambda = 11,919 / n), standard deviation 24.2,
//     minus 6 sd = 11,091.
//  d. Lag L = 0, 1, 5, 30 ticks, 400 ticks of 5 random operations on 50 customers, plus a probe order inserted at tick 100
//     for customer 7, moved to customer 9 at tick 200, deleted at tick 300. The index lists the probe under customer 7
//     exactly in [100 + L, 200 + L) and under 9 in [200 + L, 300 + L); the base read by key shows every write at once; so
//     the index and the live base disagree about the probe in exactly 4 L (query, tick) pairs. At every tick the index
//     equals the base as it stood L ticks before, for all 74 values; every order on which index and live base differ was
//     changed in the last L ticks; L = 0 never disagrees; for L > 0 the disagreeing (tick, value) pairs number at least 8 L
//     (the probe alone: customer 4 L, status 2 L, region 2 L). L ticks after the last write the feed is empty and the
//     index equals the live base for all 74 values.
//  e. Order of the feed (D04): 2,000 orders get two updates in consecutive ticks (customer A to B, then B to C), each change
//     delayed by a random 0..20 ticks. A change overtakes the earlier one when d1 - d2 >= 2: 190 of the 441 delay pairs, so
//     the count is 861.7 +- 6 x 22.15 = [728, 995]. After the drain an out-of-order feed leaves exactly one stale entry
//     (B, id) per overtaken order and no other; a feed that never lets a change go before an earlier one leaves none.
//  f. Skew: 100,000 inserts. Open orders lie in 90,000 +- 6 x 94.87 = [89,430, 90,570]; the status index puts every open entry
//     in one store, so its busiest store takes at least that many and at most 4 stores take any write; the busiest customer
//     store takes between n/Q = 12,500 and 12,500 + 6 x 479.26 = 15,376 (variance 10,937.5 from the orders plus 218,750 from
//     the number of customers hashed to the store); so the busiest status store takes at least 89,430 / 15,376 = 5.8 times
//     the busiest customer store.
//  g. Calls: for 324 queries (300 customers, 4 statuses, 20 regions) the index asks 1 store each and a scan asks all 8;
//     the answers are equal.
import java.util.*;

public class BkSecondaryIndex {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-secondary-index " + why);
            System.exit(1);
        }
    }

    static void note(String s) { notes.append(s).append('\n'); }

    static final int P = 8, Q = 8, MAXK = 3, C = 5000, R = 20, NONE = -1;
    static final int[] DOM = {C, 4, R};
    static final int N = 100000, U = 50000, D = 20000;

    static long mix(long z) {
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static int baseHome(int id) { return (int) Long.remainderUnsigned(mix(id), P); }

    static int idxHome(int j, int v) { return (int) Long.remainderUnsigned(mix(((long) v << 4) | j), Q); }

    static long key(int v, int id) { return ((long) v << 32) | (id & 0xFFFFFFFFL); }

    static int status(Random g) {
        int x = g.nextInt(100);
        return x < 90 ? 0 : x < 94 ? 1 : x < 97 ? 2 : 3;
    }

    // ---- the stores -------------------------------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    static final class Table {
        final int k;
        final boolean stale, fifo;
        final HashMap<Integer, int[]>[] base = new HashMap[P];
        final TreeSet<Long>[][] ix = new TreeSet[MAXK][Q];
        long baseWrites = 0, idxWrites = 0, idxCalls = 0, baseCalls = 0, seq = 0, lastDue = Long.MIN_VALUE;
        final long[][] idxStore = new long[MAXK][Q];
        final PriorityQueue<long[]> feed = new PriorityQueue<>(
                (x, y) -> x[0] != y[0] ? Long.compare(x[0], y[0]) : Long.compare(x[1], y[1]));

        Table(int k, boolean stale, boolean fifo) {
            this.k = k;
            this.stale = stale;
            this.fifo = fifo;
            for (int h = 0; h < P; h++) base[h] = new HashMap<>();
            for (int j = 0; j < MAXK; j++) for (int s = 0; s < Q; s++) ix[j][s] = new TreeSet<>();
        }

        void put(int id, int[] rec) {
            base[baseHome(id)].put(id, rec);
            baseWrites++;
        }

        int[] get(int id) { return base[baseHome(id)].get(id); }

        void drop(int id) {
            base[baseHome(id)].remove(id);
            baseWrites++;
        }

        void emit(long tick, long delay, int id, int j, int oldV, int newV) {
            long due = tick + delay;
            if (fifo) {
                if (due < lastDue) due = lastDue;
                lastDue = due;
            }
            feed.add(new long[]{due, seq++, id, j, oldV, newV});
        }

        void insert(long tick, long delay, int id, int[] rec) {
            put(id, rec);
            for (int j = 0; j < k; j++) emit(tick, delay, id, j, NONE, rec[j]);
        }

        void update(long tick, long delay, int id, int attr, int val) {
            int[] rec = get(id);
            int old = rec[attr];
            int[] nr = rec.clone();
            nr[attr] = val;
            put(id, nr);
            if (attr < k) emit(tick, delay, id, attr, stale ? NONE : old, val);
        }

        void delete(long tick, long delay, int id) {
            int[] rec = get(id);
            drop(id);
            for (int j = 0; j < k; j++) emit(tick, delay, id, j, rec[j], NONE);
        }

        void deliver(long tick) {
            while (!feed.isEmpty() && feed.peek()[0] <= tick) {
                long[] c = feed.poll();
                int id = (int) c[2], j = (int) c[3], o = (int) c[4], n = (int) c[5];
                if (o != NONE) {
                    int h = idxHome(j, o);
                    ix[j][h].remove(key(o, id));
                    idxWrites++;
                    idxStore[j][h]++;
                }
                if (n != NONE) {
                    int h = idxHome(j, n);
                    ix[j][h].add(key(n, id));
                    idxWrites++;
                    idxStore[j][h]++;
                }
            }
        }

        int[] idxQuery(int j, int v) {
            idxCalls++;
            NavigableSet<Long> s = ix[j][idxHome(j, v)].subSet(key(v, 0), true, key(v + 1, 0), false);
            ArrayList<Integer> r = new ArrayList<>();
            for (long e : s) r.add((int) (e & 0xFFFFFFFFL));
            int[] a = new int[r.size()];
            for (int i = 0; i < a.length; i++) a[i] = r.get(i);
            return a;
        }

        int[] scanQuery(int j, int v) {
            ArrayList<Integer> r = new ArrayList<>();
            for (int h = 0; h < P; h++) {
                baseCalls++;
                for (Map.Entry<Integer, int[]> e : base[h].entrySet()) if (e.getValue()[j] == v) r.add(e.getKey());
            }
            int[] a = new int[r.size()];
            for (int i = 0; i < a.length; i++) a[i] = r.get(i);
            Arrays.sort(a);
            return a;
        }
    }

    static long entries(Table t, int j) {
        long n = 0;
        for (TreeSet<Long> s : t.ix[j]) n += s.size();
        return n;
    }

    static long rows(Table t) {
        long n = 0;
        for (HashMap<Integer, int[]> b : t.base) n += b.size();
        return n;
    }

    // one pass over the base stores: ids of every value of field j, ascending
    static int[][] groupScan(Table t, int j, int dom) {
        HashMap<Integer, int[]> all = new HashMap<>();
        for (HashMap<Integer, int[]> b : t.base) all.putAll(b);
        return groupMap(all, j, dom);
    }

    static int[][] groupMap(HashMap<Integer, int[]> m, int j, int dom) {
        int[] cnt = new int[dom];
        for (int[] r : m.values()) cnt[r[j]]++;
        int[][] g = new int[dom][];
        for (int v = 0; v < dom; v++) g[v] = new int[cnt[v]];
        int[] fill = new int[dom];
        for (Map.Entry<Integer, int[]> e : m.entrySet()) {
            int v = e.getValue()[j];
            g[v][fill[v]++] = e.getKey();
        }
        for (int v = 0; v < dom; v++) Arrays.sort(g[v]);
        return g;
    }

    // ids of a (sorted) that are not in b, and of b that are not in a
    static long[] diff(int[] a, int[] b) {
        long extras = 0, misses = 0;
        int i = 0, j = 0;
        while (i < a.length || j < b.length) {
            if (j >= b.length || (i < a.length && a[i] < b[j])) {
                extras++;
                i++;
            } else if (i >= a.length || b[j] < a[i]) {
                misses++;
                j++;
            } else {
                i++;
                j++;
            }
        }
        return new long[]{extras, misses};
    }

    static ArrayList<Integer> symdiff(int[] a, int[] b) {
        ArrayList<Integer> r = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.length || j < b.length) {
            if (j >= b.length || (i < a.length && a[i] < b[j])) r.add(a[i++]);
            else if (i >= a.length || b[j] < a[i]) r.add(b[j++]);
            else {
                i++;
                j++;
            }
        }
        return r;
    }

    static boolean contains(int[] a, int id) { return Arrays.binarySearch(a, id) >= 0; }

    // ---- the workload of sections b and c: {0,id,customer,status,region,amount} | {1,id,attr,value} | {2,id} ------------
    static final ArrayList<int[]> OPS = new ArrayList<>();
    static final int[][] FINAL = new int[N + 1][];

    static void makeOps() {
        Random g = new Random(20261222L);
        for (int id = 1; id <= N; id++) {
            int[] r = {g.nextInt(C), status(g), g.nextInt(R), g.nextInt(1_000_000)};
            FINAL[id] = r;
            OPS.add(new int[]{0, id, r[0], r[1], r[2], r[3]});
        }
        for (int i = 0; i < U; i++) {
            int id = 1 + g.nextInt(N);
            int attr = g.nextInt(4);
            int v;
            do {
                v = attr == 0 ? g.nextInt(C) : attr == 1 ? status(g) : attr == 2 ? g.nextInt(R) : g.nextInt(1_000_000);
            } while (v == FINAL[id][attr]);
            FINAL[id][attr] = v;
            OPS.add(new int[]{1, id, attr, v});
        }
        int[] perm = new int[N];
        for (int i = 0; i < N; i++) perm[i] = i + 1;
        for (int i = N - 1; i > 0; i--) {
            int j = g.nextInt(i + 1);
            int x = perm[i];
            perm[i] = perm[j];
            perm[j] = x;
        }
        for (int i = 0; i < D; i++) {
            FINAL[perm[i]] = null;
            OPS.add(new int[]{2, perm[i]});
        }
    }

    static void runOps(Table t) {
        long tick = 0;
        for (int[] o : OPS) {
            tick++;
            if (o[0] == 0) t.insert(tick, 0, o[1], new int[]{o[2], o[3], o[4], o[5]});
            else if (o[0] == 1) t.update(tick, 0, o[1], o[2], o[3]);
            else t.delete(tick, 0, o[1]);
            t.deliver(tick);
        }
    }

    // ---- a. write cost ----------------------------------------------------------------------------------------------
    static void sectionA() {
        final int n = 12000;
        Random g = new Random(1226L);
        int[][] recs = new int[n + 1][];
        for (int id = 1; id <= n; id++) recs[id] = new int[]{g.nextInt(C), status(g), g.nextInt(R), g.nextInt(1_000_000)};
        for (int k = 0; k <= MAXK; k++) {
            Table t = new Table(k, false, false);
            for (int id = 1; id <= n; id++) {
                t.insert(id, 0, id, recs[id].clone());
                t.deliver(id);
            }
            need(t.baseWrites == n, "a. base writes " + t.baseWrites + " for k=" + k);
            need(t.idxWrites == (long) n * k, "a. index writes " + t.idxWrites + " for k=" + k);
            need(t.baseWrites + t.idxWrites == (long) n * (1 + k), "a. total writes for k=" + k);
            if (k == MAXK) need(t.baseWrites + t.idxWrites == 48000, "a. DR-129: 12,000 inserts with 3 indexes must be 48,000 writes");
            for (int j = 0; j < MAXK; j++) need(entries(t, j) == (j < k ? n : 0), "a. entries of index " + j + " for k=" + k);
            long before = t.baseWrites + t.idxWrites;
            for (int id = 1; id <= n; id++) {
                t.delete(n + id, 0, id);
                t.deliver(n + id);
            }
            need(t.baseWrites + t.idxWrites - before == (long) n * (1 + k), "a. delete cost for k=" + k);
            need(rows(t) == 0, "a. rows left after deleting all, k=" + k);
            for (int j = 0; j < MAXK; j++) need(entries(t, j) == 0, "a. entries left in index " + j + " for k=" + k);
        }
        note("a. 12,000 inserts cost 12,000 x (1 + k) store writes: k=0..3 -> 12000, 24000, 36000, 48000 (DR-129 = 48,000); deletes cost the same");
    }

    // ---- b. mixed run, index equals scan -----------------------------------------------------------------------------
    static Table BIG;
    static final long[] UPD = new long[4];

    static void sectionB() {
        Table t = new Table(3, false, false);
        runOps(t);
        BIG = t;
        long ins = 0, del = 0;
        for (int[] o : OPS) {
            if (o[0] == 0) ins++;
            else if (o[0] == 1) UPD[o[2]]++;
            else del++;
        }
        need(ins == N && del == D && UPD[0] + UPD[1] + UPD[2] + UPD[3] == U, "b. operation counts");
        for (int a = 0; a < 4; a++) need(UPD[a] >= 11919 && UPD[a] <= 13081, "b. updates of field " + a + " = " + UPD[a] + " outside [11919, 13081]");
        need(t.baseWrites == ins + del + U, "b. base writes " + t.baseWrites);
        for (int j = 0; j < 3; j++) {
            long per = 0;
            for (long w : t.idxStore[j]) per += w;
            need(per == ins + del + 2 * UPD[j], "b. writes of index " + j + " = " + per + ", rule says " + (ins + del + 2 * UPD[j]));
        }
        need(t.baseWrites + t.idxWrites == 4 * ins + 4 * del + 3 * (UPD[0] + UPD[1] + UPD[2]) + UPD[3], "b. total writes against the cost rule");
        need(rows(t) == N - D, "b. live rows " + rows(t));
        boolean same = true;
        for (int id = 1; id <= N; id++) {
            int[] got = t.get(id);
            if (FINAL[id] == null ? got != null : (got == null || !Arrays.equals(got, FINAL[id]))) same = false;
        }
        need(same, "b. the base differs from the generator's final records");
        long queries = 0;
        for (int j = 0; j < 3; j++) {
            int[][] grp = groupScan(t, j, DOM[j]);
            long sum = 0;
            for (int v = 0; v < DOM[j]; v++) {
                int[] ans = t.idxQuery(j, v);
                queries++;
                need(Arrays.equals(ans, grp[v]), "b. index " + j + " value " + v + " differs from the scan");
                sum += ans.length;
            }
            need(sum == N - D, "b. answers of index " + j + " cover " + sum + " rows");
            need(entries(t, j) == N - D, "b. entries of index " + j + " = " + entries(t, j));
            boolean home = true;
            for (int s = 0; s < Q; s++) for (long e : t.ix[j][s]) if (idxHome(j, (int) (e >>> 32)) != s) home = false;
            need(home, "b. an entry of index " + j + " sits outside the store of its value");
        }
        need(queries == C + 4 + R, "b. query count " + queries);
        note("b. updates per field " + Arrays.toString(UPD) + "; writes " + (t.baseWrites + t.idxWrites) + " = base " + t.baseWrites + " + index " + t.idxWrites
                + "; 5,024 values: index == scan; 80,000 entries per index");
    }

    // ---- c. broken variant: an update leaves the old entry ------------------------------------------------------------
    @SuppressWarnings("unchecked")
    static void sectionC() {
        Table st = new Table(3, true, false);
        runOps(st);
        HashSet<Long>[] held = new HashSet[3];
        for (int j = 0; j < 3; j++) held[j] = new HashSet<>();
        for (int[] o : OPS) {
            if (o[0] == 0) for (int j = 0; j < 3; j++) held[j].add(((long) o[1] << 20) | o[2 + j]);
            else if (o[0] == 1 && o[2] < 3) held[o[2]].add(((long) o[1] << 20) | o[3]);
        }
        need(st.baseWrites == N + U + D, "c. base writes of the broken table");
        need(st.idxWrites == 3L * N + 3L * D + UPD[0] + UPD[1] + UPD[2], "c. an indexed update must cost 2 in the broken table, writes " + st.idxWrites);
        long[] wrong = new long[3];
        for (int j = 0; j < 3; j++) {
            int[][] grp = groupScan(st, j, DOM[j]);
            long extras = 0, misses = 0;
            for (int v = 0; v < DOM[j]; v++) {
                long[] d = diff(st.idxQuery(j, v), grp[v]);
                extras += d[0];
                misses += d[1];
            }
            long model = held[j].size() - N;
            need(extras == model, "c. index " + j + " returns " + extras + " wrong rows, the history says " + model);
            need(misses == 0, "c. index " + j + " misses " + misses + " rows of the scan");
            need(extras >= 11000, "c. index " + j + " returns only " + extras + " wrong rows");
            need(entries(st, j) == held[j].size() - D, "c. entries of index " + j + " = " + entries(st, j) + ", history says " + (held[j].size() - D));
            wrong[j] = extras;
        }
        note("c. update leaves the old entry: wrong rows returned per index " + Arrays.toString(wrong) + " (= pairs ever held - n); an indexed update costs 2, not 3");
    }

    // ---- d. lag ------------------------------------------------------------------------------------------------------
    static int[] background(Random g, ArrayList<Integer> live, HashMap<Integer, int[]> cur, int[] nextId, int cl) {
        int r = g.nextInt(10);
        if (live.isEmpty() || r < 4) {
            int id = nextId[0]++;
            live.add(id);
            return new int[]{0, id, g.nextInt(cl), status(g), g.nextInt(R), g.nextInt(1_000_000)};
        }
        int pos = g.nextInt(live.size());
        int id = live.get(pos);
        if (r < 8) {
            int attr = g.nextInt(4);
            int old = cur.get(id)[attr];
            int v;
            do {
                v = attr == 0 ? g.nextInt(cl) : attr == 1 ? status(g) : attr == 2 ? g.nextInt(R) : g.nextInt(1_000_000);
            } while (v == old);
            return new int[]{1, id, attr, v};
        }
        live.set(pos, live.get(live.size() - 1));
        live.remove(live.size() - 1);
        return new int[]{2, id};
    }

    static void applyOp(Table t, long lag, int tick, int[] o, HashMap<Integer, int[]> cur, ArrayList<int[]> log, int[] lastChange) {
        int id = o[1];
        if (o[0] == 0) {
            int[] rec = {o[2], o[3], o[4], o[5]};
            t.insert(tick, lag, id, rec.clone());
            cur.put(id, rec);
        } else if (o[0] == 1) {
            t.update(tick, lag, id, o[2], o[3]);
            int[] nr = cur.get(id).clone();
            nr[o[2]] = o[3];
            cur.put(id, nr);
        } else {
            t.delete(tick, lag, id);
            cur.remove(id);
        }
        int[] got = t.get(id), want = cur.get(id);
        need(got == null ? want == null : (want != null && Arrays.equals(got, want)), "d. a read of the base by key does not show the latest write, id " + id);
        log.add(new int[]{tick, o[0], id, o.length > 2 ? o[2] : 0, o.length > 3 ? o[3] : 0, o.length > 4 ? o[4] : 0, o.length > 5 ? o[5] : 0});
        lastChange[id] = tick;
    }

    static void replay(HashMap<Integer, int[]> snap, int[] e) {
        int id = e[2];
        if (e[1] == 0) snap.put(id, new int[]{e[3], e[4], e[5], e[6]});
        else if (e[1] == 1) {
            int[] nr = snap.get(id).clone();
            nr[e[3]] = e[4];
            snap.put(id, nr);
        } else snap.remove(id);
    }

    static void sectionD() {
        final int T = 400, TA = 100, TB = 200, TE = 300, CL = 50;
        final int[] dom = {CL, 4, R};
        StringBuilder summary = new StringBuilder();
        for (int lag : new int[]{0, 1, 5, 30}) {
            Table t = new Table(3, false, false);
            Random g = new Random(4242L + lag);
            HashMap<Integer, int[]> cur = new HashMap<>(), snap = new HashMap<>();
            ArrayList<int[]> log = new ArrayList<>();
            ArrayList<Integer> live = new ArrayList<>();
            int[] nextId = {1000};
            int[] lastChange = new int[4000];
            Arrays.fill(lastChange, -1_000_000);
            int logPos = 0;
            long probePairs = 0, anyDisagree = 0;
            for (int tick = 0; tick < T; tick++) {
                if (tick == TA) applyOp(t, lag, tick, new int[]{0, 1, 7, 1, 3, 555}, cur, log, lastChange);
                if (tick == TB) applyOp(t, lag, tick, new int[]{1, 1, 0, 9}, cur, log, lastChange);
                if (tick == TE) applyOp(t, lag, tick, new int[]{2, 1}, cur, log, lastChange);
                for (int q = 0; q < 5; q++) applyOp(t, lag, tick, background(g, live, cur, nextId, CL), cur, log, lastChange);
                t.deliver(tick);
                while (logPos < log.size() && log.get(logPos)[0] <= tick - lag) replay(snap, log.get(logPos++));
                boolean snapOk = true, windowOk = true;
                int[] ans7 = null, ans9 = null;
                for (int j = 0; j < 3; j++) {
                    int[][] liveG = groupMap(cur, j, dom[j]), snapG = groupMap(snap, j, dom[j]);
                    for (int v = 0; v < dom[j]; v++) {
                        int[] ia = t.idxQuery(j, v);
                        if (!Arrays.equals(ia, snapG[v])) snapOk = false;
                        if (!Arrays.equals(ia, liveG[v])) {
                            anyDisagree++;
                            for (int id : symdiff(ia, liveG[v])) if (tick - lastChange[id] >= lag) windowOk = false;
                        }
                        if (j == 0 && v == 7) ans7 = ia;
                        if (j == 0 && v == 9) ans9 = ia;
                    }
                }
                need(snapOk, "d. lag " + lag + " tick " + tick + ": the index is not the base as it stood " + lag + " ticks before");
                need(windowOk, "d. lag " + lag + " tick " + tick + ": index and base differ on an order not changed in the last " + lag + " ticks");
                boolean in7 = contains(ans7, 1), in9 = contains(ans9, 1);
                need(in7 == (tick >= TA + lag && tick < TB + lag), "d. lag " + lag + " tick " + tick + ": probe under customer 7 through the index is " + in7);
                need(in9 == (tick >= TB + lag && tick < TE + lag), "d. lag " + lag + " tick " + tick + ": probe under customer 9 through the index is " + in9);
                boolean base7 = tick >= TA && tick < TB, base9 = tick >= TB && tick < TE;
                int[] pr = t.get(1);
                if (base7) need(pr != null && pr[0] == 7, "d. base read of the probe at tick " + tick);
                else if (base9) need(pr != null && pr[0] == 9, "d. base read of the probe at tick " + tick);
                else need(pr == null, "d. base read of the probe at tick " + tick);
                if (in7 != base7) probePairs++;
                if (in9 != base9) probePairs++;
            }
            // changes written in the last L ticks are still on the feed: give it L more ticks, then the index must be exact
            t.deliver(T + lag);
            need(t.feed.isEmpty(), "d. feed not drained L ticks after the last write, lag " + lag);
            for (int j = 0; j < 3; j++) {
                int[][] liveG = groupMap(cur, j, dom[j]);
                for (int v = 0; v < dom[j]; v++) need(Arrays.equals(t.idxQuery(j, v), liveG[v]), "d. lag " + lag + ": index " + j + " value " + v + " differs from the base after the drain");
            }
            need(probePairs == 4L * lag, "d. lag " + lag + ": index and base disagree about the probe in " + probePairs + " pairs, not " + 4L * lag);
            if (lag == 0) need(anyDisagree == 0, "d. lag 0 must never disagree, got " + anyDisagree);
            else need(anyDisagree >= 8L * lag, "d. lag " + lag + ": only " + anyDisagree + " disagreeing pairs");
            summary.append(" L=").append(lag).append(":").append(probePairs).append("/").append(anyDisagree);
        }
        note("d. probe pairs (= 4 L) / all disagreeing (tick, value) pairs, per lag:" + summary);
    }

    // ---- e. order of the feed ------------------------------------------------------------------------------------------
    static void sectionE() {
        final int rowsN = 2000, dmax = 20, t0 = 5000;
        Random g = new Random(31415L);
        int[] a = new int[rowsN + 1], b = new int[rowsN + 1], c = new int[rowsN + 1], d1 = new int[rowsN + 1], d2 = new int[rowsN + 1];
        for (int i = 1; i <= rowsN; i++) {
            a[i] = g.nextInt(C);
            do {
                b[i] = g.nextInt(C);
            } while (b[i] == a[i]);
            do {
                c[i] = g.nextInt(C);
            } while (c[i] == a[i] || c[i] == b[i]);
            d1[i] = g.nextInt(dmax + 1);
            d2[i] = g.nextInt(dmax + 1);
        }
        HashSet<Long> expected = new HashSet<>();
        for (int i = 1; i <= rowsN; i++) if (d1[i] - d2[i] >= 2) expected.add(key(b[i], i));
        long flips = expected.size();
        need(flips >= 728 && flips <= 995, "e. overtaken orders " + flips + " outside [728, 995]");
        long[] stale = new long[2];
        for (int mode = 0; mode < 2; mode++) {
            Table t = new Table(1, false, mode == 1);
            for (int i = 1; i <= rowsN; i++) {
                t.insert(i, 0, i, new int[]{a[i], 0, 0, 0});
                t.deliver(i);
            }
            for (int tick = t0; tick < t0 + 250; tick++) {
                for (int i = 1; i <= rowsN; i++) {
                    int s = t0 + 2 * (i % 100);
                    if (tick == s) t.update(tick, d1[i], i, 0, b[i]);
                    if (tick == s + 1) t.update(tick, d2[i], i, 0, c[i]);
                }
                t.deliver(tick);
            }
            t.deliver(t0 + 10_000);
            need(t.feed.isEmpty(), "e. feed not drained");
            int[][] grp = groupScan(t, 0, C);
            HashSet<Long> seen = new HashSet<>();
            long misses = 0;
            for (int v = 0; v < C; v++) {
                int[] ia = t.idxQuery(0, v);
                misses += diff(ia, grp[v])[1];
                for (int id : ia) if (Arrays.binarySearch(grp[v], id) < 0) seen.add(key(v, id));
            }
            need(misses == 0, "e. mode " + mode + " misses rows");
            if (mode == 0) {
                need(seen.equals(expected), "e. out-of-order feed: stale entries are not exactly the overtaken orders (" + seen.size() + " against " + expected.size() + ")");
                need(entries(t, 0) == rowsN + flips, "e. entries after an out-of-order feed " + entries(t, 0));
            } else {
                need(seen.isEmpty(), "e. an ordered feed left " + seen.size() + " stale entries");
                need(entries(t, 0) == rowsN, "e. entries after an ordered feed " + entries(t, 0));
            }
            stale[mode] = seen.size();
        }
        need(stale[0] > 0 && stale[1] == 0, "e. the two feeds must differ");
        note("e. 2,000 orders, two changes each: overtaken " + flips + " (6-sigma range 728..995); stale entries out of order " + stale[0] + ", in order " + stale[1]);
    }

    // ---- f. skew -------------------------------------------------------------------------------------------------------
    static void sectionF() {
        Random g = new Random(6061L);
        Table t = new Table(3, false, false);
        long open = 0;
        for (int id = 1; id <= N; id++) {
            int[] r = {g.nextInt(C), status(g), g.nextInt(R), g.nextInt(1_000_000)};
            if (r[1] == 0) open++;
            t.insert(id, 0, id, r);
            t.deliver(id);
        }
        need(open >= 89430 && open <= 90570, "f. open orders " + open + " outside [89430, 90570]");
        long maxStatus = 0, maxCust = 0, busy = 0;
        for (int s = 0; s < Q; s++) {
            maxStatus = Math.max(maxStatus, t.idxStore[1][s]);
            maxCust = Math.max(maxCust, t.idxStore[0][s]);
            if (t.idxStore[1][s] > 0) busy++;
        }
        need(maxStatus >= open, "f. busiest status store " + maxStatus + " below the open orders " + open);
        need(busy <= 4, "f. " + busy + " status stores took writes");
        need(maxStatus * 1000 >= (long) N * 894, "f. the open entries took only " + maxStatus + " of " + N);
        need(maxCust >= N / Q && maxCust <= 15376, "f. busiest customer store " + maxCust + " outside [12500, 15376]");
        need(maxStatus * 1000 >= maxCust * 5800, "f. status store " + maxStatus + " is not 5.8 times the customer store " + maxCust);
        note("f. 100,000 inserts: open " + open + "; busiest status-index store " + maxStatus + " (" + (maxStatus * 100 / N) + " percent), stores used "
                + busy + " of 8; busiest customer-index store " + maxCust + " (fair share " + (N / Q) + ")");
    }

    // ---- g. calls ------------------------------------------------------------------------------------------------------
    static void sectionG() {
        Table t = BIG;
        t.idxCalls = 0;
        t.baseCalls = 0;
        int q = 0;
        for (int i = 0; i < 300; i++) {
            int v = 16 * i;
            need(Arrays.equals(t.idxQuery(0, v), t.scanQuery(0, v)), "g. customer " + v + ": index and scan differ");
            q++;
        }
        for (int v = 0; v < 4; v++) {
            need(Arrays.equals(t.idxQuery(1, v), t.scanQuery(1, v)), "g. status " + v + ": index and scan differ");
            q++;
        }
        for (int v = 0; v < R; v++) {
            need(Arrays.equals(t.idxQuery(2, v), t.scanQuery(2, v)), "g. region " + v + ": index and scan differ");
            q++;
        }
        need(q == 324, "g. query count " + q);
        need(t.idxCalls == 324, "g. index calls " + t.idxCalls);
        need(t.baseCalls == 324L * P, "g. scan calls " + t.baseCalls);
        note("g. 324 queries: " + t.idxCalls + " store calls through the index against " + t.baseCalls + " by scan");
    }

    public static void main(String[] args) {
        makeOps();
        sectionA();
        sectionB();
        sectionC();
        sectionD();
        sectionE();
        sectionF();
        sectionG();
        System.out.println("OK B-secondary-index checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
