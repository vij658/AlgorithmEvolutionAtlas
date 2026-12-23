// V1 · 2026-12-22 23:31 CST
/*
 * B-load-balancer referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: one name stands in front of many machines and picks a machine for each request or connection.
 * Round robin takes turns; least outstanding sends each request to whichever machine has the fewest unfinished; a
 * hash of the client pins every client to a single machine. Machines needed = ceil(peak / (capacity x 0.7)): 6,000 over
 * machines of 1,000 gives 9, so 667 each (DR-107, the sum of DR-019). Round robin evens out counts, not work, when
 * requests differ in cost, and a hash leaves one heavy client on a single machine however big the fleet. The balancer is a part
 * in every path, so it needs a node in each zone behind its name. Balancing by connection is cheap and coarse.
 *
 * Model: n machines each serve one request at a time, first come first served. A policy picks the machine when a
 * request arrives; a request that arrives at the instant another finishes finds that machine free. Outstanding means
 * given to a machine and not yet finished. Machines are numbered from 0 and ties go to the lowest number. Policies:
 * ROUND (request i goes to machine i mod n), LEAST (fewest outstanding), HASH (a fixed mixing function of the client
 * key), BROKEN (the machine with the second fewest outstanding, a deliberately wrong least outstanding).
 *
 * Checks (every number is derived before the first run, by a separate program; none is widened afterwards):
 *  1. Sizing with a dispatcher that deals 6,000 requests in turn: the least fleet whose busiest machine stays at or
 *     under 700 of 1,000 is 9; 8 machines leave the busiest 750 (75 percent); with 9, six machines get 667 and three
 *     get 666. For 12,000 over shards of 1,000 it is 18 (17 leave 706). One machine taken out of rotation sheds its
 *     share on the rest: six machines at 60 percent (3,600 in all) leave 720 each, 72 percent (DR-073); nine machines
 *     can carry at most 6,400 in all if each of the 8 survivors is to stay at 800, 71.11 percent of 9,000 (DR-074),
 *     so 6,000 (66.7 percent) is safe.
 *  2. Turns: for 1 to 24 machines and 0 to 300 requests the counts differ by at most 1 and exactly (requests mod n)
 *     machines carry the larger one. A machine leaving the rotation at request 100 of 300 on 9 machines gets none of
 *     the last 200 and the 8 survivors share them within 1.
 *  3. A convoy on 9 machines: a request of 100 ms at time 0, then one of 1 ms every millisecond up to 120. Round
 *     robin sends requests 9, 18, ..., 108 behind the long one: 12 requests wait, the j-th for 99 - 8j ms (91, 83,
 *     ..., 11, 3), 564 ms in all, longest 91, and only machine 0 ever has a queue; in the first 100 ms it is given 12
 *     requests, its queue reaches 12 while the total in progress is 12, so a spread of the same work would put at most
 *     ceil(12 / 9) = 2 on each machine. Least outstanding: nobody waits, machine 0 is given 1 request in the first 100
 *     ms, the busiest queue is 1 with 2 in progress at most.
 *  4. Same cost every time except that request number 100, 200, ... costs 100 units and the rest 1 (10,000 requests).
 *     Round robin counts differ by at most 1 for every fleet of 1 to 100 machines, yet the long requests reach exactly
 *     n / gcd(n, 100) machines: 1 machine of 10 gets all 100 and carries 10,900 units against 1,000 on each of the
 *     others; 9 machines are all reached (2,300 at most, 2,200 at least over the whole run), but in the first 100
 *     requests one machine carries 111 units and the rest 11.
 *  5. Hash: 2,000 clients send 30 requests each in a seeded random order over 9 machines; a hash leaves every client
 *     on one machine, round robin leaves none on one machine (the chance that a client stays put is (1/9)^29). One
 *     client sends 30 percent of 100,000 requests, the rest come from 5,000 others: for 1 to 64 machines the busiest
 *     machine under the hash carries at least 30,000, round robin carries ceil(100,000 / n), which is lower than the
 *     hash from 4 machines on (25,000 against 30,000 or more).
 *  6. Least outstanding keeps the busiest queue within ceil(P / n), where P is the most requests in progress at any
 *     moment: when a request makes a queue q long, every other queue held at least q - 1, so P >= n(q - 1) + 1. All
 *     746,496 orders of six requests on 3 machines (first request at 0 with cost 1, 3 or 9, then each next request 0,
 *     1, 2 or 5 later with cost 1, 3 or 9) never break it under least outstanding; round robin and the broken variant
 *     do (a long first request, then three of 1 each 2 later, shows round robin: queue 2 against ceil(2 / 3) = 1; three
 *     requests at once with costs 9 shows the broken variant: queue 2 against ceil(3 / 3) = 1). A second, simpler
 *     implementation agrees with the main one on every 1,001st order. Four seeded streams (n, share of long requests,
 *     long cost, load) = (9, 1 percent, 100 times, 0.60), (5, 1 percent, 100 times, 0.60), (13, 5 percent, 20 times,
 *     0.70) and (2, 10 percent, 10 times, 0.50), with 200,000 requests each, keep the bound under least outstanding
 *     and never make a request wait while another machine stands idle. In the first stream round robin does make
 *     requests wait while a machine idles (at least 1,000, since each of the 2,000 or so long requests leaves about 30
 *     requests queued behind it) and its busiest queue is at least 25: a long request lasts 100 ms, 270 arrivals come
 *     in that time, a ninth of them go to its machine.
 *  7. By connection or by request: 90 connections, 10 of them carrying 90 requests and 80 carrying 1 (980 requests).
 *     By connection there are 90 decisions, by request 980. Dealing connections in turn gives each machine 10
 *     connections; over every way the 10 busy ones can fall on the 9 machines the busiest machine carries from 188
 *     requests (2 busy ones and 8 single ones) to 900 (all 10 busy ones), in 43,758 ways, and so never fewer than 188
 *     in any order; by request the busiest machine carries 109 (eight carry 109 and one 108).
 *  8. The balancer in the path: with k nodes behind a name that lists all of them, the service is down only when all
 *     k are down, so the least set of failures that stops it has size k (1 for k = 1); if the name lists only one
 *     node the least set has size 1 however many nodes exist. With nodes up 99 percent of the time, the weights of
 *     the states with at least one node up add to 100^k - 1 of 100^k. In series with a fleet that is up 99.99
 *     percent, one node leaves 98.9901 percent and three leave 99.98990001 percent: the single node loses 99.99
 *     times as much time as the three.
 */
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.Random;

public class BkLoadBalancer {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-load-balancer " + why);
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

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    static final int ROUND = 0, LEAST = 1, HASH = 2, BROKEN = 3;

    static long mix(long z) {
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static final class Req {
        final long t, cost, key;

        Req(long t, long cost, long key) {
            this.t = t;
            this.cost = cost;
            this.key = key;
        }
    }

    static final class Out {
        long qmax, npeak, viol, idleWaits, waited, waitTotal, waitMax;
        int machinesThatQueued;
        long[] counts, work, waits;
    }

    // The main simulation: requests must be sorted by arrival time.
    @SuppressWarnings("unchecked")
    static Out run(int n, Req[] reqs, int policy) {
        ArrayDeque<Long>[] fin = new ArrayDeque[n];
        for (int m = 0; m < n; m++) fin[m] = new ArrayDeque<>();
        long[] last = new long[n];
        boolean[] queued = new boolean[n];
        int[] out = new int[n];
        Out o = new Out();
        o.counts = new long[n];
        o.work = new long[n];
        o.waits = new long[reqs.length];
        for (int i = 0; i < reqs.length; i++) {
            Req r = reqs[i];
            for (int m = 0; m < n; m++) {
                while (!fin[m].isEmpty() && fin[m].peekFirst() <= r.t) fin[m].pollFirst();
                out[m] = fin[m].size();
            }
            int pick;
            if (policy == ROUND) {
                pick = i % n;
            } else if (policy == LEAST) {
                pick = 0;
                for (int m = 1; m < n; m++) if (out[m] < out[pick]) pick = m;
            } else if (policy == HASH) {
                pick = (int) Math.floorMod(mix(r.key), (long) n);
            } else {
                int first = 0;
                for (int m = 1; m < n; m++) if (out[m] < out[first]) first = m;
                int second = -1;
                for (int m = 0; m < n; m++) if (m != first && (second < 0 || out[m] < out[second])) second = m;
                pick = second < 0 ? first : second;
            }
            boolean idleElsewhere = false;
            for (int m = 0; m < n; m++) if (m != pick && out[m] == 0) idleElsewhere = true;
            long start = Math.max(r.t, last[pick]);
            long wait = start - r.t;
            last[pick] = start + r.cost;
            fin[pick].addLast(last[pick]);
            o.counts[pick]++;
            o.work[pick] += r.cost;
            o.waits[i] = wait;
            if (wait > 0) {
                o.waited++;
                o.waitTotal += wait;
                o.waitMax = Math.max(o.waitMax, wait);
                queued[pick] = true;
                if (idleElsewhere) o.idleWaits++;
            }
            long q = fin[pick].size();
            long inProgress = 0;
            for (int m = 0; m < n; m++) inProgress += fin[m].size();
            o.qmax = Math.max(o.qmax, q);
            o.npeak = Math.max(o.npeak, inProgress);
            if (q > (inProgress + n - 1) / n) o.viol++;
        }
        for (boolean b : queued) if (b) o.machinesThatQueued++;
        return o;
    }

    // ---------- part 1: sizing ----------
    static long[] deal(long requests, int n) {
        long[] c = new long[n];
        for (long i = 0; i < requests; i++) c[(int) (i % n)]++;
        return c;
    }

    static long max(long[] a) {
        long m = Long.MIN_VALUE;
        for (long x : a) m = Math.max(m, x);
        return m;
    }

    static long min(long[] a) {
        long m = Long.MAX_VALUE;
        for (long x : a) m = Math.min(m, x);
        return m;
    }

    static int smallestFleet(long peak, long perMachine, long num, long den) {
        for (int n = 1; n < 1000; n++) {
            if (max(deal(peak, n)) * den <= perMachine * num) return n;
        }
        return -1;
    }

    static long largestTotal(int machines, long limit) {
        long r = 0;
        while (max(deal(r + 1, machines)) <= limit) r++;
        return r;
    }

    static void partSizing() {
        eq("1a least fleet for 6,000 a second at 70 percent of 1,000", smallestFleet(6000, 1000, 7, 10), 9);
        eq("1b busiest of 8 machines", max(deal(6000, 8)), 750);
        long[] nine = deal(6000, 9);
        eq("1c busiest of 9 machines", max(nine), 667);
        eq("1d least busy of 9 machines", min(nine), 666);
        long withMore = 0;
        for (long c : nine) if (c == 667) withMore++;
        eq("1e machines with 667", withMore, 6000 % 9);
        eq("1f least fleet for 12,000 over shards of 1,000 (DR-019)", smallestFleet(12000, 1000, 7, 10), 18);
        eq("1g busiest of 17 shards", max(deal(12000, 17)), 706);
        long[] six = deal(3600, 6);
        eq("1h each of six machines at 60 percent", max(six), 600);
        long[] survivors = deal(3600, 5);
        eq("1i survivors after one of six leaves, each", max(survivors), 720);
        eq("1j and none carries less", min(survivors), 720);
        long total = largestTotal(8, 800);
        eq("1k most that 9 machines can carry so that 8 survivors stay at 800", total, 6400);
        near("1l that total as a share of 9,000 (DR-074)", 100.0 * total / 9000, 71.11111111, 1e-6);
        need(6000 <= total, "1m the sized fleet's 6,000 is under what survives a loss");
        note("1. sizing by dealing requests in turn: 9 machines for 6,000 a second (busiest 667), 18 shards for 12,000, survivors of one loss 720 (six at 60 percent) and 750 (nine at 6,000): the most nine machines can carry for survivors at 800 is " + c(total));
    }

    // ---------- part 2: turns ----------
    static void partTurns() {
        long bad = 0, cells = 0;
        for (int n = 1; n <= 24; n++) {
            for (int requests = 0; requests <= 300; requests++) {
                long[] c = deal(requests, n);
                cells++;
                if (max(c) - min(c) > 1) bad++;
                long larger = 0, sum = 0;
                for (long x : c) {
                    sum += x;
                    if (x == requests / n + 1) larger++;
                }
                if (sum != requests) bad++;
                if (requests % n != 0 && larger != requests % n) bad++;
                if (requests % n == 0 && max(c) != min(c)) bad++;
            }
        }
        eq("2a fleet sizes and request counts tried", cells, 24L * 301);
        eq("2b cases where turns broke", bad, 0);
        int n = 9, failed = 3, failAt = 100, requests = 300;
        long[] after = new long[n];
        int[] alive = new int[n - 1];
        for (int m = 0, k = 0; m < n; m++) if (m != failed) alive[k++] = m;
        for (int i = failAt; i < requests; i++) after[alive[(i - failAt) % (n - 1)]]++;
        eq("2c requests the failed machine gets after leaving", after[failed], 0);
        long hi = Long.MIN_VALUE, lo = Long.MAX_VALUE, sum = 0;
        for (int m = 0; m < n; m++) {
            if (m == failed) continue;
            hi = Math.max(hi, after[m]);
            lo = Math.min(lo, after[m]);
            sum += after[m];
        }
        eq("2d requests the survivors share", sum, 200);
        need(hi - lo <= 1, "2e survivors differ by at most 1");
        eq("2f survivors carry 25 each", hi, 25);
        note("2. turns: counts differ by at most 1 for 1 to 24 machines and 0 to 300 requests; a machine that leaves gets nothing and 8 survivors take 25 each of the last 200");
    }

    // ---------- part 3: a convoy ----------
    static Req[] convoy(int upTo) {
        Req[] r = new Req[upTo + 1];
        r[0] = new Req(0, 100, 0);
        for (int k = 1; k <= upTo; k++) r[k] = new Req(k, 1, k);
        return r;
    }

    static void partConvoy() {
        Out rr = run(9, convoy(120), ROUND);
        eq("3a requests that waited, round robin", rr.waited, 12);
        eq("3b longest wait, round robin", rr.waitMax, 91);
        eq("3c total wait, round robin", rr.waitTotal, 564);
        long off = 0;
        int j = 0;
        for (long w : rr.waits) {
            if (w > 0) {
                j++;
                if (w != 99 - 8L * j) off++;
            }
        }
        eq("3d waits that differ from 99 - 8j", off, 0);
        eq("3e machines that ever queued, round robin", rr.machinesThatQueued, 1);
        eq("3f busiest queue, round robin", rr.qmax, 12);
        eq("3g most in progress, round robin", rr.npeak, 12);
        long spread = (rr.npeak + 8) / 9;
        eq("3h what a spread of that work would put on one machine", spread, 2);
        need(rr.qmax > spread, "3i round robin queues more than a spread would");
        Out le = run(9, convoy(120), LEAST);
        eq("3j requests that waited, least outstanding", le.waited, 0);
        eq("3k busiest queue, least outstanding", le.qmax, 1);
        eq("3l most in progress, least outstanding", le.npeak, 2);
        eq("3m bound broken, least outstanding", le.viol, 0);
        Req[] first = new Req[100];
        System.arraycopy(convoy(120), 0, first, 0, 100);
        eq("3n requests given to the long one's machine in 100 ms, round robin", run(9, first, ROUND).counts[0], 12);
        eq("3o requests given to the long one's machine in 100 ms, least outstanding", run(9, first, LEAST).counts[0], 1);
        note("3. convoy: round robin makes 12 requests wait behind a 100 ms one (longest " + rr.waitMax + " ms, " + rr.waitTotal + " ms in all) while 8 machines are free; least outstanding makes none wait");
    }

    // ---------- part 4: counts even, work not ----------
    static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    static long[][] lockedRun(int n, int window) {
        long[] work = new long[n], count = new long[n], heavy = new long[n];
        for (int i = 1; i <= window; i++) {
            int m = i % n;
            long c = (i % 100 == 0) ? 100 : 1;
            work[m] += c;
            count[m]++;
            if (c == 100) heavy[m]++;
        }
        return new long[][]{work, count, heavy};
    }

    static void partLocked() {
        long bad = 0;
        long[][] ten = null;
        long[][] nine = null;
        for (int n = 1; n <= 100; n++) {
            long[][] r = lockedRun(n, 10000);
            long hit = 0;
            for (long h : r[2]) if (h > 0) hit++;
            if (hit != n / gcd(n, 100)) bad++;
            if (max(r[1]) - min(r[1]) > 1) bad++;
            long heavySum = 0;
            for (long h : r[2]) heavySum += h;
            if (heavySum != 100) bad++;
            if (n == 10) ten = r;
            if (n == 9) nine = r;
        }
        eq("4a fleets where reach or counts differ from the rule", bad, 0);
        eq("4b work on the one machine that gets the long requests, 10 machines", max(ten[0]), 10900);
        eq("4c work on each other machine, 10 machines", min(ten[0]), 1000);
        eq("4d machines reached by the long requests, 10 machines", n10Reached(ten), 1);
        eq("4e most work on a machine, 9 machines", max(nine[0]), 2300);
        eq("4f least work on a machine, 9 machines", min(nine[0]), 2200);
        eq("4g machines reached, 9 machines", n10Reached(nine), 9);
        long[][] shortRun = lockedRun(9, 100);
        eq("4h most work in the first 100 requests, 9 machines", max(shortRun[0]), 111);
        eq("4i least work in the first 100 requests, 9 machines", min(shortRun[0]), 11);
        note("4. one request in a hundred costs 100: 10 machines get equal counts but one carries 10,900 units against 1,000; 9 machines even out over the run (2,300 against 2,200) but in the first 100 requests one carries 111 and the rest 11");
    }

    static long n10Reached(long[][] r) {
        long hit = 0;
        for (long h : r[2]) if (h > 0) hit++;
        return hit;
    }

    // ---------- part 5: hash ----------
    static void partHash() {
        final int clients = 2000, perClient = 30, n = 9;
        int total = clients * perClient;
        int[] who = new int[total];
        for (int i = 0; i < total; i++) who[i] = i / perClient;
        Random rnd = new Random(20261222L);
        for (int i = total - 1; i > 0; i--) {
            int k = rnd.nextInt(i + 1);
            int tmp = who[i];
            who[i] = who[k];
            who[k] = tmp;
        }
        int[] hashMask = new int[clients], roundMask = new int[clients];
        for (int i = 0; i < total; i++) {
            hashMask[who[i]] |= 1 << (int) Math.floorMod(mix(who[i]), (long) n);
            roundMask[who[i]] |= 1 << (i % n);
        }
        long hashPinned = 0, roundPinned = 0;
        for (int c = 0; c < clients; c++) {
            if (Integer.bitCount(hashMask[c]) == 1) hashPinned++;
            if (Integer.bitCount(roundMask[c]) == 1) roundPinned++;
        }
        eq("5a clients that a hash keeps on one machine", hashPinned, clients);
        eq("5b clients that round robin keeps on one machine", roundPinned, 0);

        final int requests = 100000, hot = 30000;
        long[] keyCount = new long[5001];
        keyCount[0] = hot;
        Random keys = new Random(7L);
        for (int i = 0; i < requests - hot; i++) keyCount[1 + keys.nextInt(5000)]++;
        long sumKeys = 0;
        for (long c : keyCount) sumKeys += c;
        eq("5c requests in the stream", sumKeys, requests);
        long bad = 0, roundExact = 0, roundBeatsHash = 0;
        long hashBusiest9 = 0, hashBusiest64 = 0;
        for (int m = 1; m <= 64; m++) {
            long[] load = new long[m];
            for (int k = 0; k < keyCount.length; k++) load[(int) Math.floorMod(mix(k), (long) m)] += keyCount[k];
            long hb = max(load);
            long rb = max(deal(requests, m));
            if (hb < hot) bad++;
            if (rb != (requests + m - 1) / m) roundExact++;
            if (m >= 4 && rb >= hb) roundBeatsHash++;
            if (m == 9) hashBusiest9 = hb;
            if (m == 64) hashBusiest64 = hb;
        }
        eq("5d fleets of 1 to 64 where the hash busiest machine carries under 30,000", bad, 0);
        eq("5e fleets where round robin busiest differs from ceil(100,000 / n)", roundExact, 0);
        eq("5f fleets of 4 to 64 where round robin is not lower than the hash", roundBeatsHash, 0);
        note("5. hash: every client stays on one machine; a client sending 30 percent of 100,000 requests keeps its machine at " + c(hashBusiest9) + " with 9 machines and " + c(hashBusiest64) + " with 64, round robin carries " + c(max(deal(requests, 9))) + " and " + c(max(deal(requests, 64))));
    }

    // ---------- part 6: least outstanding keeps the busiest queue within a bound ----------
    static final long[] COSTS = {1, 3, 9};
    static final long[] GAPS = {0, 1, 2, 5};

    // The second, simpler implementation, for six requests on three machines.
    static long[] lite(int policy, long[] t, long[] cost) {
        final int n = 3, count = t.length;
        long[][] fin = new long[n][count];
        int[] head = new int[n], tail = new int[n];
        long[] last = new long[n];
        long qmax = 0, npeak = 0, viol = 0, waitTotal = 0;
        for (int i = 0; i < count; i++) {
            int[] out = new int[n];
            for (int m = 0; m < n; m++) {
                while (head[m] < tail[m] && fin[m][head[m]] <= t[i]) head[m]++;
                out[m] = tail[m] - head[m];
            }
            int pick;
            if (policy == ROUND) {
                pick = i % n;
            } else if (policy == LEAST) {
                pick = 0;
                for (int m = 1; m < n; m++) if (out[m] < out[pick]) pick = m;
            } else {
                int a = 0;
                for (int m = 1; m < n; m++) if (out[m] < out[a]) a = m;
                int b = -1;
                for (int m = 0; m < n; m++) if (m != a && (b < 0 || out[m] < out[b])) b = m;
                pick = b;
            }
            long start = Math.max(t[i], last[pick]);
            waitTotal += start - t[i];
            last[pick] = start + cost[i];
            fin[pick][tail[pick]++] = last[pick];
            long q = tail[pick] - head[pick];
            long inProgress = 0;
            for (int m = 0; m < n; m++) inProgress += tail[m] - head[m];
            qmax = Math.max(qmax, q);
            npeak = Math.max(npeak, inProgress);
            if (q > (inProgress + n - 1) / n) viol++;
        }
        return new long[]{qmax, npeak, viol, waitTotal};
    }

    static Req[] stream(long count, long meanGapUs, double longShare, long shortUs, long longUs, long seed) {
        Random rnd = new Random(seed);
        Req[] r = new Req[(int) count];
        double t = 0;
        for (int i = 0; i < count; i++) {
            t += -StrictMath.log(1.0 - rnd.nextDouble()) * meanGapUs;
            long cost = rnd.nextDouble() < longShare ? longUs : shortUs;
            r[i] = new Req((long) t, cost, rnd.nextInt(5000));
        }
        return r;
    }

    static void partLeast() {
        final int perSequence = 6;
        long sequences = 0, leastBad = 0, roundBad = 0, brokenBad = 0, leastGlobal = 0, roundGlobal = 0, brokenGlobal = 0;
        long compared = 0, mismatch = 0;
        long total = 3L * 12 * 12 * 12 * 12 * 12;
        int policyCount = 3;
        int[] policies = {LEAST, ROUND, BROKEN};
        for (long code = 0; code < total; code++) {
            long x = code;
            long[] t = new long[perSequence], cost = new long[perSequence];
            cost[0] = COSTS[(int) (x % 3)];
            x /= 3;
            for (int i = 1; i < perSequence; i++) {
                int d = (int) (x % 12);
                x /= 12;
                cost[i] = COSTS[d % 3];
                t[i] = t[i - 1] + GAPS[d / 3];
            }
            sequences++;
            for (int p = 0; p < policyCount; p++) {
                long[] r = lite(policies[p], t, cost);
                boolean step = r[2] > 0;
                boolean global = r[0] > (r[1] + 2) / 3;
                if (p == 0) {
                    if (step) leastBad++;
                    if (global) leastGlobal++;
                } else if (p == 1) {
                    if (step) roundBad++;
                    if (global) roundGlobal++;
                } else {
                    if (step) brokenBad++;
                    if (global) brokenGlobal++;
                }
                if (code % 1001 == 0) {
                    Req[] reqs = new Req[perSequence];
                    for (int i = 0; i < perSequence; i++) reqs[i] = new Req(t[i], cost[i], i);
                    Out o = run(3, reqs, policies[p]);
                    compared++;
                    if (o.qmax != r[0] || o.npeak != r[1] || o.viol != r[2] || o.waitTotal != r[3]) mismatch++;
                }
            }
        }
        eq("6a orders of six requests tried", sequences, 746496);
        eq("6b orders where least outstanding put a request on a queue above ceil(in progress / n)", leastBad, 0);
        eq("6c orders where least outstanding's busiest queue exceeded ceil(peak / n)", leastGlobal, 0);
        need(roundBad > 0, "6d round robin breaks the per-request bound somewhere");
        need(roundGlobal > 0, "6e round robin breaks the bound on the busiest queue somewhere");
        need(brokenBad > 0, "6f the broken variant breaks the per-request bound somewhere");
        need(brokenGlobal > 0, "6g the broken variant breaks the bound on the busiest queue somewhere");
        eq("6h orders compared with the main implementation", compared, 3L * ((total + 1000) / 1001));
        eq("6i disagreements between the two implementations", mismatch, 0);
        // the two hand-made orders of the header
        long[] lt = {0, 2, 4, 6}, lc = {9, 1, 1, 1};
        long[] rr = lite(ROUND, lt, lc);
        eq("6j round robin busiest queue in the long-first order", rr[0], 2);
        eq("6k round robin most in progress there", rr[1], 2);
        long[] zt = {0, 0, 0}, zc = {9, 9, 9};
        long[] bk = lite(BROKEN, zt, zc);
        eq("6l broken variant busiest queue in the three-at-once order", bk[0], 2);
        eq("6m broken variant most in progress there", bk[1], 3);
        eq("6n least outstanding busiest queue there", lite(LEAST, zt, zc)[0], 1);

        long[][] setups = {
                {9, 369, 100, 1000, 100000, 1}, {5, 663, 100, 1000, 100000, 2},
                {13, 214, 500, 1000, 20000, 3}, {2, 1900, 1000, 1000, 10000, 4}};
        long leastViol = 0, leastIdle = 0, leastOver = 0;
        long roundIdle = 0, roundQmax = 0, longCount = 0;
        for (long[] s : setups) {
            int n = (int) s[0];
            double share = s[2] / 10000.0;
            Req[] reqs = stream(200000, s[1], share, s[3], s[4], 1000 + s[5]);
            Out le = run(n, reqs, LEAST);
            leastViol += le.viol;
            leastIdle += le.idleWaits;
            if (le.qmax > (le.npeak + n - 1) / n) leastOver++;
            if (s[5] == 1) {
                Out ro = run(n, reqs, ROUND);
                roundIdle = ro.idleWaits;
                roundQmax = ro.qmax;
                for (Req r : reqs) if (r.cost == s[4]) longCount++;
                note("6 (stream). 200,000 requests, 1 percent long, 9 machines: round robin " + c(ro.idleWaits) + " waits while a machine idled, busiest queue " + ro.qmax + "; least outstanding " + le.idleWaits + " such waits, busiest queue " + le.qmax + " of at most " + ((le.npeak + n - 1) / n));
            }
        }
        eq("6o requests that broke the bound under least outstanding, four streams", leastViol, 0);
        eq("6p streams where least outstanding's busiest queue exceeded the bound", leastOver, 0);
        eq("6q requests that waited while a machine idled under least outstanding", leastIdle, 0);
        need(roundIdle >= 1000, "6r round robin makes at least 1,000 requests wait while a machine idles");
        need(roundQmax >= 25, "6s round robin's busiest queue is at least 25");
        near("6t long requests in the first stream against 2,000", longCount, 2000, 6 * Math.sqrt(200000 * 0.01 * 0.99));
        note("6. least outstanding: busiest queue within ceil(peak in progress / n) in all 746,496 orders and four streams; round robin and the broken variant break it");
    }

    // ---------- part 7: by connection or by request ----------
    static long busiest;
    static long fewest;

    static void compositions(int machine, int left, int[] busy, long[] tally) {
        if (machine == 8) {
            busy[8] = left;
            long hi = 0;
            for (int m = 0; m < 9; m++) hi = Math.max(hi, busy[m] * 90L + (10 - busy[m]));
            busiest = Math.max(busiest, hi);
            fewest = Math.min(fewest, hi);
            tally[0]++;
            return;
        }
        for (int b = 0; b <= left && b <= 10; b++) {
            busy[machine] = b;
            compositions(machine + 1, left - b, busy, tally);
        }
    }

    static void partConnections() {
        int[] perConnection = new int[90];
        for (int k = 0; k < 90; k++) perConnection[k] = k < 10 ? 90 : 1;
        long requests = 0;
        for (int k : perConnection) requests += k;
        eq("7a requests in all", requests, 980);
        eq("7b decisions when deciding for each connection", perConnection.length, 90);
        need(requests > 10L * perConnection.length, "7c deciding for each request takes over ten times the decisions");
        long[] byRequest = deal(requests, 9);
        eq("7d busiest machine by request", max(byRequest), 109);
        eq("7e least busy machine by request", min(byRequest), 108);
        busiest = 0;
        fewest = Long.MAX_VALUE;
        long[] tally = new long[1];
        compositions(0, 10, new int[9], tally);
        eq("7f ways the 10 busy connections can fall on 9 machines", tally[0], 43758);
        eq("7g fewest requests the busiest machine can carry by connection", fewest, 188);
        eq("7h most requests the busiest machine can carry by connection", busiest, 900);
        need(fewest > max(byRequest), "7i by connection the busiest machine always carries more than by request");
        Random rnd = new Random(99L);
        long best = Long.MAX_VALUE, outOfRange = 0;
        for (int round = 0; round < 1000; round++) {
            int[] order = new int[90];
            for (int k = 0; k < 90; k++) order[k] = k;
            for (int k = 89; k > 0; k--) {
                int j = rnd.nextInt(k + 1);
                int tmp = order[k];
                order[k] = order[j];
                order[j] = tmp;
            }
            long[] load = new long[9];
            for (int k = 0; k < 90; k++) load[k % 9] += perConnection[order[k]];
            long hi = max(load);
            best = Math.min(best, hi);
            if (hi < 188 || hi > 900) outOfRange++;
        }
        eq("7j shuffled orders outside 188 to 900", outOfRange, 0);
        int[] lined = new int[90];
        int busyNext = 0, singleNext = 10;
        for (int k = 0; k < 90; k++) lined[k] = (k % 9 == 0) ? busyNext++ : singleNext++;
        long[] load = new long[9];
        for (int k = 0; k < 90; k++) load[k % 9] += perConnection[lined[k]];
        eq("7k busy connections all dealt to machine 0: its requests", load[0], 900);
        eq("7l and each other machine carries", max(new long[]{load[1], load[2], load[3], load[4], load[5], load[6], load[7], load[8]}), 10);
        note("7. by connection: " + perConnection.length + " decisions, busiest machine carries " + fewest + " to " + busiest + " of " + requests + " requests (" + best + " in the best of 1,000 shuffles); by request: " + requests + " decisions, " + max(byRequest) + " on the busiest");
    }

    // ---------- part 8: the balancer is in the path ----------
    static boolean downWith(int failedMask, int listedMask) {
        return (listedMask & ~failedMask) == 0;
    }

    static void partInPath() {
        for (int k = 1; k <= 4; k++) {
            int all = (1 << k) - 1;
            int leastListedAll = 99, leastListedOne = 99;
            long total = 1;
            for (int i = 0; i < k; i++) total *= 100;
            long upWeight = 0;
            for (int failed = 0; failed <= all; failed++) {
                if (downWith(failed, all)) leastListedAll = Math.min(leastListedAll, Integer.bitCount(failed));
                if (downWith(failed, 1)) leastListedOne = Math.min(leastListedOne, Integer.bitCount(failed));
                int up = k - Integer.bitCount(failed);
                long w = 1;
                for (int i = 0; i < up; i++) w *= 99;
                if (!downWith(failed, all)) upWeight += w;
            }
            eq("8a least failures that stop a name listing all " + k + " nodes", leastListedAll, k);
            eq("8b least failures that stop a name listing one of " + k + " nodes", leastListedOne, 1);
            eq("8c weight of states with a node up, " + k + " nodes at 99 percent", upWeight, total - 1);
        }
        double single = 0.99 * 0.9999;
        double three = (1 - Math.pow(0.01, 3)) * 0.9999;
        near("8d path up time with one node", single, 0.989901, 1e-12);
        near("8e path up time with three nodes", three, 0.9998990001, 1e-12);
        near("8f time lost with one node against three", (1 - single) / (1 - three), 99.99, 0.02);
        note("8. balancer in the path: k nodes behind a name listing all of them need k failures to stop; a single node in series with a fleet at 99.99 percent loses " + f((1 - single) / (1 - three), 2) + " times the time that three do");
    }

    public static void main(String[] args) {
        partSizing();
        partTurns();
        partConvoy();
        partLocked();
        partHash();
        partLeast();
        partConnections();
        partInPath();
        System.out.println("OK B-load-balancer checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
