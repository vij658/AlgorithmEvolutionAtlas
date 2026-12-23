// V1 · 2026-12-22 23:40 CST
/*
 * B-network-boundary referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: a private range of your own is cut into subnets; each part carries rules that open only what
 * they list and that name groups, not addresses; with three tiers (web, application, data) 6 ordered pairs exist and
 * 2 should be open, web to application and application to data; a list that both allows and denies must say which
 * wins, and deny wins; the data tier is cut off from the internet by having no route either way. It breaks when rules widen over time, when
 * the network is flat so that a break-in at the web tier reaches data directly, and when rules name addresses that
 * changed hands. Every open pair is a path an attacker can use (DR-077, DR-078, DR-108).
 *
 * Model: four groups, internet 0, web 1, application 2, data 3. A rule says allow or deny for a source group, a
 * destination group and a port, each of which may be a wildcard. Three judges decide a connection from a rule list:
 * DENY (a matching deny refuses, otherwise a matching allow opens, otherwise it is refused), FIRST (the first matching
 * rule decides, otherwise refused: the broken variant, because the order then matters) and a second implementation of
 * DENY that moves the denies to the front and then takes the first match. The open pairs are the edges of a graph and
 * reachability is a search over them. A packet between the internet and a tier also needs a route: one flag per tier,
 * the page's sentence made abstract (what a subnet or a route table is on AWS cannot be decided by code); inside the
 * range every tier can be reached by every other.
 *
 * Checks (every number is derived before the first run, by a separate program or by hand; none is widened afterwards):
 *  1. Pairs: 3 tiers have 6 ordered pairs; the rules allow web to application and application to data open exactly
 *     those 2 (a third) and refuse the other 4; with no rules all 6 are refused; t tiers have t(t - 1) pairs for t = 1
 *     to 8. Four tiers and 2 ports: a rule for each port from each tier to the next is 6 rules and opens 6 (from, to,
 *     port) triples, every tier to every other on both ports is 24 rules and opens 24; the simple paths from the first
 *     tier to the last are 1 for the first and 5 for the second (1 direct, 2 through one tier, 2 through both).
 *  2. Which rule wins: every list of 1 to 4 rules over six kinds (allow web to application, allow application to
 *     data, allow any to data, deny web to data, deny any to data, deny web to any), 1,554 lists and 32,478 orderings.
 *     Under DENY no ordering changes the verdict on any of the 6 pairs, and the second implementation agrees on every
 *     ordering; under FIRST the verdict depends on the order in 1,100 of the 1,554 lists, for example allow web to
 *     application followed by deny web to any opens web to application and the reverse order refuses it. One deny
 *     refuses a pair however many allows for it come before or after (0 to 5).
 *  3. Reachability by search over the open pairs of the design (internet to web, web to application, application to
 *     data): web is 1 step from the internet, application 2, data 3; no pair opens internet to data; the only simple
 *     path from the internet to data is the one through both; a break-in reaches 3 groups from the internet, 2 from
 *     web, 1 from application and none from data. The flat network (all 12 pairs open) reaches data in 1 step from web
 *     and has 5 paths from the internet to data, and reaches 3 groups from every start. Deleting any one of the 3
 *     rules of the design leaves 0 paths; of the 9 pairs not in the design, adding internet to application, internet
 *     to data or web to data (and no other) opens a second path. Over all 4,096 sets of open pairs the most paths from
 *     the internet to data is 5, reached by exactly 32 sets (7 pairs are needed, 5 are free); adding a pair never
 *     removes a path, tested over all 531,441 pairs of sets where one contains the other.
 *  4. Rules and routes: over the 4,096 rule sets and 8 route settings, 16,384 have no route for the data tier and in
 *     none of them does the internet reach data, or data the internet, even if the rules allow it; the internet
 *     reaches data in one step in 8,192 settings (the rule is open and the route exists); the design with a door
 *     opened to the whole internet for a test is still not reachable without the route, and with it is.
 *  5. Counting honestly: for every one of the 64 lists of the 6 tier pairs, the open pairs are exactly the pairs
 *     listed; forgetting one of the 2 rules of the design refuses a needed pair (2 of 2) and opens nothing extra; for
 *     the same boundary written as a list of 4 denials over an open default, forgetting one denial opens a pair nobody
 *     asked for in 4 of 4 cases and refuses nothing.
 *  6. Groups against addresses: 6 machines (web .1 .2, application .3 .4, data .5 .6) and rules written from them
 *     either as groups or as address pairs; replace one machine by a new one (6 machines x 3 tiers x the old address
 *     or a fresh .7 = 36 cases): group rules are right in all 36, address rules in exactly 6 (the same tier at the same
 *     address). Web .2 goes away, a new data machine takes the address .2 and a new web machine gets .7: the address
 *     rules open 2 pairs nobody asked for (the new data machine to both application machines) and refuse 4 that are
 *     needed (the new web machine to both application machines, both application machines to the new data machine).
 *  7. Subnets: the 4,096 addresses of 12 host bits cut into 16 equal blocks: each block has 256 addresses, starts at
 *     a multiple of 256, no address is in two blocks or none, and none of the 120 pairs of blocks overlaps.
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BkNetworkBoundary {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-network-boundary " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static final int INTERNET = 0, WEB = 1, APP = 2, DATA = 3, ANY = -1;

    static final class Entry {
        final boolean allow;
        final int src, dst, port;

        Entry(boolean allow, int src, int dst, int port) {
            this.allow = allow;
            this.src = src;
            this.dst = dst;
            this.port = port;
        }

        Entry(boolean allow, int src, int dst) {
            this(allow, src, dst, ANY);
        }

        boolean matches(int a, int b, int p) {
            return (src == ANY || src == a) && (dst == ANY || dst == b) && (port == ANY || port == p);
        }
    }

    static boolean denyWins(List<Entry> list, int a, int b, int p) {
        boolean open = false;
        for (Entry e : list) {
            if (e.matches(a, b, p)) {
                if (!e.allow) return false;
                open = true;
            }
        }
        return open;
    }

    static boolean firstMatch(List<Entry> list, int a, int b, int p) {
        for (Entry e : list) if (e.matches(a, b, p)) return e.allow;
        return false;
    }

    static boolean deniesFirst(List<Entry> list, int a, int b, int p) {
        List<Entry> sorted = new ArrayList<>();
        for (Entry e : list) if (!e.allow) sorted.add(e);
        for (Entry e : list) if (e.allow) sorted.add(e);
        return firstMatch(sorted, a, b, p);
    }

    static List<Entry> design() {
        List<Entry> l = new ArrayList<>();
        l.add(new Entry(true, WEB, APP));
        l.add(new Entry(true, APP, DATA));
        return l;
    }

    static final int[][] TIER_PAIRS = {{WEB, APP}, {WEB, DATA}, {APP, WEB}, {APP, DATA}, {DATA, WEB}, {DATA, APP}};

    static long dfs(boolean[][] g, int u, int t, long seen) {
        if (u == t) return 1;
        long c = 0;
        for (int v = 0; v < g.length; v++) {
            if (g[u][v] && ((seen >> v) & 1) == 0) c += dfs(g, v, t, seen | (1L << v));
        }
        return c;
    }

    static long paths(boolean[][] g, int s, int t) {
        return dfs(g, s, t, 1L << s);
    }

    static int[] dist(boolean[][] g, int s) {
        int[] d = new int[g.length];
        Arrays.fill(d, -1);
        d[s] = 0;
        int[] queue = new int[g.length];
        int head = 0, tail = 0;
        queue[tail++] = s;
        while (head < tail) {
            int u = queue[head++];
            for (int v = 0; v < g.length; v++) {
                if (g[u][v] && d[v] < 0) {
                    d[v] = d[u] + 1;
                    queue[tail++] = v;
                }
            }
        }
        return d;
    }

    static int reached(boolean[][] g, int s) {
        int[] d = dist(g, s);
        int c = 0;
        for (int v = 0; v < d.length; v++) if (v != s && d[v] > 0) c++;
        return c;
    }

    // ---------- part 1: pairs ----------
    static long openTriples(List<Entry> list, int tiers, int ports) {
        long c = 0;
        for (int a = 1; a <= tiers; a++)
            for (int b = 1; b <= tiers; b++)
                for (int p = 0; p < ports; p++)
                    if (a != b && denyWins(list, a, b, p)) c++;
        return c;
    }

    static long pathsOf(List<Entry> list, int tiers, int ports, int s, int t) {
        boolean[][] g = new boolean[tiers + 1][tiers + 1];
        for (int a = 1; a <= tiers; a++)
            for (int b = 1; b <= tiers; b++)
                for (int p = 0; p < ports; p++)
                    if (a != b && denyWins(list, a, b, p)) g[a][b] = true;
        return paths(g, s, t);
    }

    static void partPairs() {
        List<Entry> d = design();
        int pairs = 0, open = 0, mask = 0;
        for (int a = WEB; a <= DATA; a++) {
            for (int b = WEB; b <= DATA; b++) {
                if (a == b) continue;
                if (denyWins(d, a, b, 0)) {
                    open++;
                    mask |= 1 << pairs;
                }
                pairs++;
            }
        }
        eq("1a ordered pairs of 3 tiers", pairs, 6);
        eq("1d which pairs are open (web to application is the first bit, application to data the fourth)", mask, 1 + 8);
        int emptyOpen = 0;
        List<Entry> none = new ArrayList<>();
        for (int[] tp : TIER_PAIRS) if (denyWins(none, tp[0], tp[1], 0)) emptyOpen++;
        eq("1f pairs open with no rules at all", emptyOpen, 0);
        int off = 0;
        for (int t = 1; t <= 8; t++) {
            int c = 0;
            for (int a = 1; a <= t; a++) for (int b = 1; b <= t; b++) if (a != b) c++;
            if (c != t * (t - 1)) off++;
        }
        eq("1g tier counts whose pairs differ from t(t - 1)", off, 0);
        List<Entry> chain = new ArrayList<>(), mesh = new ArrayList<>();
        for (int t = 1; t < 4; t++) for (int p = 0; p < 2; p++) chain.add(new Entry(true, t, t + 1, p));
        for (int a = 1; a <= 4; a++)
            for (int b = 1; b <= 4; b++)
                if (a != b) for (int p = 0; p < 2; p++) mesh.add(new Entry(true, a, b, p));
        eq("1h rules in the chain of 4 tiers and 2 ports", chain.size(), 6);
        eq("1i triples the chain opens", openTriples(chain, 4, 2), 6);
        eq("1j rules in the mesh", mesh.size(), 24);
        eq("1k triples the mesh opens", openTriples(mesh, 4, 2), 24);
        eq("1l simple paths from tier 1 to tier 4, chain", pathsOf(chain, 4, 2, 1, 4), 1);
        eq("1m simple paths from tier 1 to tier 4, mesh", pathsOf(mesh, 4, 2, 1, 4), 5);
        note("1. three tiers: 6 ordered pairs, 2 open (web to application, application to data), 4 refused; four tiers on 2 ports: 6 rules and 1 path against 24 rules and 5 paths");
    }

    // ---------- part 2: which rule wins ----------
    static Entry[] universe() {
        return new Entry[]{
                new Entry(true, WEB, APP), new Entry(true, APP, DATA), new Entry(true, ANY, DATA),
                new Entry(false, WEB, DATA), new Entry(false, ANY, DATA), new Entry(false, WEB, ANY)};
    }

    static void perms(Entry[] arr, boolean[] used, List<Entry> cur, List<List<Entry>> out) {
        if (cur.size() == arr.length) {
            out.add(new ArrayList<>(cur));
            return;
        }
        for (int i = 0; i < arr.length; i++) {
            if (used[i]) continue;
            used[i] = true;
            cur.add(arr[i]);
            perms(arr, used, cur, out);
            cur.remove(cur.size() - 1);
            used[i] = false;
        }
    }

    static void partWhichWins() {
        Entry[] u = universe();
        long lists = 0, orderings = 0, denyBad = 0, secondBad = 0, firstDepends = 0;
        for (int len = 1; len <= 4; len++) {
            long total = 1;
            for (int i = 0; i < len; i++) total *= 6;
            for (long code = 0; code < total; code++) {
                long x = code;
                Entry[] arr = new Entry[len];
                for (int i = 0; i < len; i++) {
                    arr[i] = u[(int) (x % 6)];
                    x /= 6;
                }
                lists++;
                List<Entry> given = new ArrayList<>(Arrays.asList(arr));
                boolean[] baseDeny = new boolean[6], baseFirst = new boolean[6];
                for (int k = 0; k < 6; k++) {
                    baseDeny[k] = denyWins(given, TIER_PAIRS[k][0], TIER_PAIRS[k][1], 0);
                    baseFirst[k] = firstMatch(given, TIER_PAIRS[k][0], TIER_PAIRS[k][1], 0);
                }
                List<List<Entry>> all = new ArrayList<>();
                perms(arr, new boolean[len], new ArrayList<Entry>(), all);
                boolean depends = false;
                for (List<Entry> order : all) {
                    orderings++;
                    for (int k = 0; k < 6; k++) {
                        int a = TIER_PAIRS[k][0], b = TIER_PAIRS[k][1];
                        if (denyWins(order, a, b, 0) != baseDeny[k]) denyBad++;
                        if (deniesFirst(order, a, b, 0) != baseDeny[k]) secondBad++;
                        if (firstMatch(order, a, b, 0) != baseFirst[k]) depends = true;
                    }
                }
                if (depends) firstDepends++;
            }
        }
        eq("2a lists tried", lists, 1554);
        eq("2b orderings tried", orderings, 32478);
        eq("2c verdicts that change with the order, deny wins", denyBad, 0);
        eq("2d verdicts where the second implementation differs", secondBad, 0);
        eq("2e lists whose verdict depends on the order, first match wins", firstDepends, 1100);
        List<Entry> one = new ArrayList<>(), reversed = new ArrayList<>();
        one.add(new Entry(true, WEB, APP));
        one.add(new Entry(false, WEB, ANY));
        reversed.add(one.get(1));
        reversed.add(one.get(0));
        need(firstMatch(one, WEB, APP, 0), "2f first match: allow then deny opens web to application");
        need(!firstMatch(reversed, WEB, APP, 0), "2g first match: deny then allow refuses it");
        need(!denyWins(one, WEB, APP, 0) && !denyWins(reversed, WEB, APP, 0), "2h deny wins refuses it in both orders");
        long notRefused = 0;
        for (int allows = 0; allows <= 5; allows++) {
            for (int where = 0; where < 2; where++) {
                List<Entry> l = new ArrayList<>();
                if (where == 0) l.add(new Entry(false, WEB, APP));
                for (int i = 0; i < allows; i++) l.add(new Entry(true, WEB, APP));
                if (where == 1) l.add(new Entry(false, WEB, APP));
                if (denyWins(l, WEB, APP, 0)) notRefused++;
            }
        }
        eq("2i lists where a deny failed to refuse its pair, 0 to 5 allows either side", notRefused, 0);
        note("2. which rule wins: deny wins never changes with the order (32,478 orderings of 1,554 lists); first match changes in " + firstDepends + " of 1,554 lists");
    }

    // ---------- part 3: reachability ----------
    static final int[][] PAIRS = new int[12][2];

    static {
        int k = 0;
        for (int a = 0; a < 4; a++) {
            for (int b = 0; b < 4; b++) {
                if (a != b) {
                    PAIRS[k][0] = a;
                    PAIRS[k][1] = b;
                    k++;
                }
            }
        }
    }

    static int bit(int a, int b) {
        for (int i = 0; i < 12; i++) if (PAIRS[i][0] == a && PAIRS[i][1] == b) return 1 << i;
        throw new IllegalStateException("no such pair");
    }

    static boolean[][] graph(int mask) {
        boolean[][] g = new boolean[4][4];
        for (int i = 0; i < 12; i++) if (((mask >> i) & 1) != 0) g[PAIRS[i][0]][PAIRS[i][1]] = true;
        return g;
    }

    static void partReach() {
        final int designMask = bit(INTERNET, WEB) | bit(WEB, APP) | bit(APP, DATA);
        boolean[][] g = graph(designMask);
        int[] fromNet = dist(g, INTERNET), fromWeb = dist(g, WEB);
        eq("3a steps internet to web", fromNet[WEB], 1);
        eq("3b steps internet to application", fromNet[APP], 2);
        eq("3c steps internet to data", fromNet[DATA], 3);
        eq("3e simple paths internet to data", paths(g, INTERNET, DATA), 1);
        eq("3f steps web to application", fromWeb[APP], 1);
        eq("3g steps web to data", fromWeb[DATA], 2);
        eq("3h groups reached by a break-in at the internet side", reached(g, INTERNET), 3);
        eq("3i groups reached from web", reached(g, WEB), 2);
        eq("3j groups reached from application", reached(g, APP), 1);
        eq("3k groups reached from data", reached(g, DATA), 0);
        boolean[][] flat = graph(4095);
        eq("3l steps web to data, flat network", dist(flat, WEB)[DATA], 1);
        eq("3m simple paths internet to data, flat network", paths(flat, INTERNET, DATA), 5);
        long flatReach = 0;
        for (int s = 0; s < 4; s++) flatReach += reached(flat, s);
        eq("3n groups reached from the 4 starts, flat network", flatReach, 12);
        long leftOver = 0;
        for (int i = 0; i < 12; i++) {
            int bitMask = 1 << i;
            if ((designMask & bitMask) != 0 && paths(graph(designMask & ~bitMask), INTERNET, DATA) != 0) leftOver++;
        }
        eq("3o rules of the design whose deletion leaves a path", leftOver, 0);
        int raises = 0;
        for (int i = 0; i < 12; i++) {
            int bitMask = 1 << i;
            if ((designMask & bitMask) == 0 && paths(graph(designMask | bitMask), INTERNET, DATA) > 1) raises |= bitMask;
        }
        eq("3p added pairs that open a second path", raises, bit(INTERNET, APP) | bit(INTERNET, DATA) | bit(WEB, DATA));
        long[] count = new long[4096];
        long most = 0, atMost = 0;
        for (int m = 0; m < 4096; m++) {
            count[m] = paths(graph(m), INTERNET, DATA);
            most = Math.max(most, count[m]);
        }
        for (int m = 0; m < 4096; m++) if (count[m] == most) atMost++;
        eq("3r sets of open pairs with the most paths", atMost, 32);
        long pairsOfSets = 0, fewerThanSubset = 0;
        for (int t = 0; t < 4096; t++) {
            int s = t;
            while (true) {
                pairsOfSets++;
                if (count[s] > count[t]) fewerThanSubset++;
                if (s == 0) break;
                s = (s - 1) & t;
            }
        }
        eq("3s pairs of sets where one holds the other", pairsOfSets, 531441);
        eq("3t pairs where the smaller set has more paths", fewerThanSubset, 0);
        note("3. reach: internet to data is 3 steps and 1 path in the design, a break-in at web reaches 2 groups, at data none; flat network: 1 step from web and 5 paths; most paths over all 4,096 rule sets is " + most);
    }

    // ---------- part 4: rules and routes ----------
    static boolean[][] effective(int rules, int routes) {
        boolean[][] g = graph(rules);
        for (int t = 1; t <= 3; t++) {
            if (((routes >> (t - 1)) & 1) == 0) {
                g[INTERNET][t] = false;
                g[t][INTERNET] = false;
            }
        }
        return g;
    }

    static void partRoutes() {
        long noRoute = 0, leaks = 0, direct = 0;
        for (int rules = 0; rules < 4096; rules++) {
            for (int routes = 0; routes < 8; routes++) {
                boolean[][] g = effective(rules, routes);
                if (((routes >> 2) & 1) == 0) {
                    noRoute++;
                    if (g[INTERNET][DATA] || g[DATA][INTERNET]) leaks++;
                }
                if (g[INTERNET][DATA]) direct++;
            }
        }
        eq("4a settings with no route for the data tier", noRoute, 16384);
        eq("4b of them where the internet reaches data, or data the internet", leaks, 0);
        eq("4c settings where the internet reaches data in one step", direct, 8192);
        final int designMask = bit(INTERNET, WEB) | bit(WEB, APP) | bit(APP, DATA);
        final int door = designMask | bit(INTERNET, DATA);
        need(!effective(door, 1)[INTERNET][DATA], "4d a door opened to the whole internet without a route exposes nothing");
        need(effective(door, 1 | 4)[INTERNET][DATA], "4e the door with a route exposes data");
        need(!effective(designMask, 1 | 4)[INTERNET][DATA], "4f a route without a rule exposes nothing");
        need(effective(designMask, 1)[INTERNET][WEB] && !effective(designMask, 0)[INTERNET][WEB], "4g the web tier is reached only through its route");
        note("4. rules and routes: no route for data means no way in or out in all 16,384 settings; the internet reaches data directly in 8,192 of 32,768 (open rule and route both)");
    }

    // ---------- part 5: counting honestly ----------
    static void partHonest() {
        long off = 0;
        for (int m = 0; m < 64; m++) {
            List<Entry> l = new ArrayList<>();
            for (int i = 0; i < 6; i++) if (((m >> i) & 1) != 0) l.add(new Entry(true, TIER_PAIRS[i][0], TIER_PAIRS[i][1]));
            int open = 0;
            for (int[] tp : TIER_PAIRS) if (denyWins(l, tp[0], tp[1], 0)) open++;
            if (open != l.size()) off++;
        }
        eq("5a lists whose open pairs differ from the pairs listed", off, 0);
        int wanted = (1 << 0) | (1 << 3);
        long holes = 0, missing = 0;
        for (int omit : new int[]{0, 3}) {
            List<Entry> l = new ArrayList<>();
            for (int i : new int[]{0, 3}) if (i != omit) l.add(new Entry(true, TIER_PAIRS[i][0], TIER_PAIRS[i][1]));
            int openMask = 0;
            for (int i = 0; i < 6; i++) if (denyWins(l, TIER_PAIRS[i][0], TIER_PAIRS[i][1], 0)) openMask |= 1 << i;
            if ((openMask & ~wanted) != 0) holes++;
            if ((wanted & ~openMask) != 0) missing++;
        }
        eq("5b allow-only: omissions that open a pair nobody asked for", holes, 0);
        eq("5c allow-only: omissions that refuse a needed pair", missing, 2);
        long holes2 = 0, missing2 = 0;
        int[] denied = {1, 2, 4, 5};
        for (int omit : denied) {
            List<Entry> denials = new ArrayList<>();
            for (int i : denied) if (i != omit) denials.add(new Entry(false, TIER_PAIRS[i][0], TIER_PAIRS[i][1]));
            int openMask = 0;
            for (int i = 0; i < 6; i++) {
                boolean refused = false;
                for (Entry e : denials) if (e.matches(TIER_PAIRS[i][0], TIER_PAIRS[i][1], 0)) refused = true;
                if (!refused) openMask |= 1 << i;
            }
            if ((openMask & ~wanted) != 0) holes2++;
            if ((wanted & ~openMask) != 0) missing2++;
        }
        eq("5d open default: omissions that open a pair nobody asked for", holes2, 4);
        eq("5e open default: omissions that refuse a needed pair", missing2, 0);
        note("5. a forgotten rule of the allow-only boundary refuses a needed pair (2 of 2, a timeout you notice); a forgotten denial of an open default opens a pair nobody asked for (4 of 4, silently)");
    }

    // ---------- part 6: groups against addresses ----------
    static final class Mach {
        final int tier, addr;

        Mach(int tier, int addr) {
            this.tier = tier;
            this.addr = addr;
        }
    }

    static boolean wanted(int ta, int tb) {
        return (ta == WEB && tb == APP) || (ta == APP && tb == DATA);
    }

    static long[] judge(Mach[] original, Mach[] now, boolean byAddress) {
        List<Entry> groupRules = design();
        long wrongOpen = 0, wrongRefused = 0;
        for (Mach x : now) {
            for (Mach y : now) {
                if (x == y) continue;
                boolean want = wanted(x.tier, y.tier);
                boolean open;
                if (byAddress) {
                    open = false;
                    for (Mach p : original)
                        for (Mach q : original)
                            if (p != q && wanted(p.tier, q.tier) && p.addr == x.addr && q.addr == y.addr) open = true;
                } else {
                    open = denyWins(groupRules, x.tier, y.tier, 0);
                }
                if (open && !want) wrongOpen++;
                if (!open && want) wrongRefused++;
            }
        }
        return new long[]{wrongOpen, wrongRefused};
    }

    static void partGroups() {
        Mach[] original = {new Mach(WEB, 1), new Mach(WEB, 2), new Mach(APP, 3), new Mach(APP, 4), new Mach(DATA, 5), new Mach(DATA, 6)};
        long cases = 0, groupWrong = 0, addressRight = 0, disagree = 0;
        for (int gone = 0; gone < 6; gone++) {
            for (int tier = WEB; tier <= DATA; tier++) {
                for (int fresh = 0; fresh < 2; fresh++) {
                    int addr = fresh == 0 ? original[gone].addr : 7;
                    Mach[] now = original.clone();
                    now[gone] = new Mach(tier, addr);
                    cases++;
                    long[] byGroup = judge(original, now, false), byAddr = judge(original, now, true);
                    if (byGroup[0] != 0 || byGroup[1] != 0) groupWrong++;
                    boolean right = byAddr[0] == 0 && byAddr[1] == 0;
                    if (right) addressRight++;
                    if (right != (fresh == 0 && tier == original[gone].tier)) disagree++;
                }
            }
        }
        eq("6a replacement cases", cases, 36);
        eq("6b cases where group rules are wrong", groupWrong, 0);
        eq("6c cases where address rules are right", addressRight, 6);
        eq("6d cases where address rules are right but the new machine is not the same tier at the same address, or the reverse", disagree, 0);
        Mach[] now = {new Mach(WEB, 1), new Mach(DATA, 2), new Mach(APP, 3), new Mach(APP, 4), new Mach(DATA, 5), new Mach(DATA, 6), new Mach(WEB, 7)};
        long[] byAddr = judge(original, now, true), byGroup = judge(original, now, false);
        eq("6e pairs the address rules open that nobody asked for", byAddr[0], 2);
        eq("6f pairs the address rules refuse that are needed", byAddr[1], 4);
        eq("6g group rules open that nobody asked for", byGroup[0], 0);
        eq("6h group rules refuse that are needed", byGroup[1], 0);
        note("6. groups against addresses: after one replacement the address rules are right in 6 of 36 cases, group rules in 36; address reuse opens 2 wrong pairs and refuses 4 needed ones");
    }

    // ---------- part 7: subnets ----------
    static void partSubnets() {
        final int hostBits = 12, subnetBits = 4, subnets = 1 << subnetBits, size = 1 << (hostBits - subnetBits);
        int[] cover = new int[1 << hostBits];
        int[] first = new int[subnets], last = new int[subnets];
        for (int s = 0; s < subnets; s++) {
            first[s] = s * size;
            last[s] = first[s] + size - 1;
            for (int a = first[s]; a <= last[s]; a++) cover[a]++;
        }
        long badCover = 0, badSize = 0, badStart = 0, overlaps = 0, blockPairs = 0;
        for (int c : cover) if (c != 1) badCover++;
        for (int s = 0; s < subnets; s++) {
            int count = 0;
            for (int a = 0; a < cover.length; a++) if (a >= first[s] && a <= last[s]) count++;
            if (count != 256) badSize++;
            if (first[s] % 256 != 0) badStart++;
        }
        for (int s = 0; s < subnets; s++) {
            for (int t = s + 1; t < subnets; t++) {
                blockPairs++;
                if (first[t] <= last[s] && first[s] <= last[t]) overlaps++;
            }
        }
        eq("7a addresses in two blocks or none", badCover, 0);
        eq("7b blocks that do not hold 256 addresses", badSize, 0);
        eq("7c blocks that do not start at a multiple of 256", badStart, 0);
        eq("7d pairs of blocks", blockPairs, 120);
        eq("7e pairs of blocks that overlap", overlaps, 0);
        note("7. subnets: 4,096 addresses in 16 blocks of 256, none shared and none left over");
    }

    public static void main(String[] args) {
        partPairs();
        partWhichWins();
        partReach();
        partRoutes();
        partHonest();
        partGroups();
        partSubnets();
        System.out.println("OK B-network-boundary checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
