// V1 · 2026-12-22 08:07 CST
import java.util.*;

/**
 * Referee for B-retry-jitter: a retry is more load on the thing that struggles; retries stack across layers; the wait grows
 * as base x 2^k up to a cap; jitter picks the wait at random below that bound so that callers do not arrive together; a budget
 * caps the share of calls that are retries. Checked here:
 *  1. the waits: 100, 200, 400, ... ms up to the cap of 10 s;
 *  2. layers: with n tries at each of L layers the bottom sees n^L calls when every call fails (3 x 3 x 3 = 27; the five layers
 *     of the Builders' Library example give 243); when each bottom call fails with chance p it sees 1 + p + ... + p^26 times the
 *     load for three layers of three tries (worked out first: the first success at the bottom stops every layer above it, so
 *     the count is cut short by the first success): 2.0 at p = 1/2, 9.4 at 0.9, 1.11 at 0.1; a seeded run of two million top
 *     calls through explicit layers agrees;
 *  3. contention: 1,000 callers fail at once against a server that takes 20 calls in each 10 ms slot and refuses the rest
 *     (50 slots of work in all): retrying at once, or backing off without jitter, makes 25,500 calls (1,000 + 980 + ... + 20:
 *     the callers stay in step, so every round all the rest call again); backing off without jitter ends after
 *     0.1 + 0.2 + ... + 6.4 s + 42 x 10 s = 432.7 s; with only 8 tries each, 160 callers get through and 840 give up; with full
 *     jitter (a random wait from 0 up to the bound) the calls fall to a fraction, all get through within seconds, and the first
 *     retries spread over the first 100 ms instead of coming in one slot;
 *  4. a retry storm: a server that answers 100 attempts a second and still works on an attempt whose caller has gone, callers that
 *     give up after 1 s and try again up to 3 attempts in all, one minute of healthy work, a 5 s outage, and 300 s in all. Worked
 *     out first: once every attempt times out each call makes 3 attempts, so the load is 3 x demand; if that is over 100 the line
 *     never drains (demand 40 and 80), if it is under 100 the line drains at 100 - 3 x demand (demand 30); the length of the
 *     line at the end is then 717 x demand - 23,500 (counted attempt by attempt in the comments below). A retry budget of 10 percent
 *     (a token for every 10 calls, a retry takes one) keeps the load at 1.1 x demand: the service recovers at 80 and not at 95.
 *     Jitter alone changes nothing about the total. A server that skips an attempt that has waited a full second recovers.
 */
public class BkRetryJitter {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-retry-jitter " + why);
            System.exit(1);
        }
    }

    // ---- 1. the waits
    static double boundMs(int failures, double baseMs, double capMs) { return Math.min(capMs, baseMs * Math.pow(2, failures - 1)); }

    // ---- 2. layers
    static double productForm(double p, int layers, int tries) {
        double q = p, a = 1.0;
        for (int l = 0; l < layers; l++) {
            double s = 0, t = 1;
            for (int j = 0; j < tries; j++) { s += t; t *= q; }
            a *= s;
            q = Math.pow(q, tries);
        }
        return a;
    }

    static double sumForm(double p, int layers, int tries) {   // 1 + p + ... + p^(n^L - 1), the first success at the bottom stops everything
        int top = (int) Math.round(Math.pow(tries, layers));
        double s = 0, t = 1;
        for (int j = 0; j < top; j++) { s += t; t *= p; }
        return s;
    }

    static long bottomCalls;
    static Random layerRnd;

    /** One call at the given layer (0 is the bottom, which fails with chance p); every layer above retries its callee up to 'tries' times. */
    static boolean call(int layer, int tries, double p) {
        if (layer == 0) { bottomCalls++; return layerRnd.nextDouble() >= p; }
        for (int t = 0; t < tries; t++) if (call(layer - 1, tries, p)) return true;
        return false;
    }

    // ---- 3. contention: callers fail at once against a server that takes K calls in each 10 ms slot
    static class Result { long calls, successes, givenUp; double lastSuccessSeconds; int peakAfterFirstSlot; int[] firstRetryPerSlot = new int[40]; }

    /** mode 0: retry in the next slot; 1: wait base x 2^k (to the cap) exactly; 2: wait a random time from 0 up to that bound. */
    static Result contend(int mode, long seed, int callers, int perSlot, int maxTries) {
        Random rnd = new Random(seed);
        Result res = new Result();
        TreeMap<Integer, ArrayList<Integer>> schedule = new TreeMap<>();
        int[] failures = new int[callers];
        ArrayList<Integer> first = new ArrayList<>();
        for (int i = 0; i < callers; i++) first.add(i);
        schedule.put(0, first);
        int lastSlot = 0;
        while (!schedule.isEmpty()) {
            Map.Entry<Integer, ArrayList<Integer>> e = schedule.pollFirstEntry();
            int slot = e.getKey();
            ArrayList<Integer> list = e.getValue();
            res.calls += list.size();
            if (slot > 0) res.peakAfterFirstSlot = Math.max(res.peakAfterFirstSlot, list.size());
            if (list.size() > perSlot) Collections.shuffle(list, rnd);       // the server takes perSlot of them, chosen at random
            int served = Math.min(perSlot, list.size());
            res.successes += served;
            if (served > 0) lastSlot = Math.max(lastSlot, slot);
            for (int idx = served; idx < list.size(); idx++) {
                int who = list.get(idx);
                failures[who]++;
                if (failures[who] >= maxTries) { res.givenUp++; continue; }
                double waitMs;
                double bound = boundMs(failures[who], 100, 10_000);
                if (mode == 0) waitMs = 10;
                else if (mode == 1) waitMs = bound;
                else waitMs = rnd.nextDouble() * bound;
                int waitSlots = Math.max(1, (int) Math.ceil(waitMs / 10.0 - 1e-9));
                int next = slot + waitSlots;
                if (failures[who] == 1 && next < res.firstRetryPerSlot.length) res.firstRetryPerSlot[next]++;
                schedule.computeIfAbsent(next, k -> new ArrayList<>()).add(who);
            }
        }
        res.lastSuccessSeconds = lastSlot * 0.01;
        return res;
    }

    // ---- 4. a retry storm
    static final int W = 100;                  // the caller's timeout: 100 slots of 10 ms = 1 s

    static class Storm {
        long calls, attempts, retries, failedCalls, answeredStale, callsLast60, goodLast60;
        int queueAtOutageEnd, queueAtEnd;
        long[] good;                           // answers in time, by the second they come in
        long goodBetween(int fromSecond, int toSecondExclusive) { long t = 0; for (int i = fromSecond; i < toSecondExclusive; i++) t += good[i]; return t; }
    }

    /**
     * One run in slots of 10 ms. The server is down from outageFrom to outageTo and otherwise answers one attempt per slot (100 a second).
     * An attempt taken at slot s is answered in time when s + 1 <= made + W. A caller whose attempt is not answered in time by made + W
     * tries again (after a random wait from 0 up to jitterBase x 2^(k-1) slots when jitterBase is more than 0), up to maxAttempts in
     * all, and only when the budget allows: each new call adds 'budget' tokens (at most 10, starting full) and each retry takes one;
     * a negative budget means no limit. shed: the server skips, at no cost, an attempt that has already waited a full second.
     * demand is whole calls a second, evenly spaced, or drawn at random for each slot when poisson is set.
     */
    @SuppressWarnings("unchecked")
    static Storm storm(int demand, int outageFrom, int outageTo, int totalSlots, int maxAttempts, double budget, int jitterBase, boolean shed, boolean poisson, long seed) {
        Random rnd = new Random(seed);
        Storm st = new Storm();
        st.good = new long[totalSlots / 100 + 2];
        int maxCalls = (int) ((long) demand * totalSlots / 100) * 2 + 1000;
        int[] tries = new int[maxCalls];
        boolean[] done = new boolean[maxCalls];
        ArrayList<Integer>[] retryAt = new ArrayList[totalSlots + 1000];
        ArrayDeque<int[]> queue = new ArrayDeque<>();        // attempts waiting: {call, slot made}
        ArrayDeque<int[]> timeouts = new ArrayDeque<>();     // {call, slot the caller gives up on this attempt}; made in order of time, so already in order
        double tokens = 10;
        int nextId = 0;
        int lastMinute = totalSlots - 6000;
        for (int s = 0; s < totalSlots; s++) {
            if (s == outageTo) st.queueAtOutageEnd = queue.size();
            if (retryAt[s] != null) for (int id : retryAt[s]) {            // retries whose wait ends now
                tries[id]++; st.attempts++; st.retries++;
                queue.addLast(new int[]{id, s}); timeouts.addLast(new int[]{id, s + W});
            }
            int n;                                                          // new calls
            if (poisson) { double l = Math.exp(-demand / 100.0), p = 1; n = -1; do { n++; p *= rnd.nextDouble(); } while (p > l); }
            else n = (int) (((long) (s + 1) * demand) / 100 - ((long) s * demand) / 100);
            for (int j = 0; j < n; j++) {
                int id = nextId++;
                tries[id] = 1; st.calls++; st.attempts++;
                if (s >= lastMinute) st.callsLast60++;
                queue.addLast(new int[]{id, s}); timeouts.addLast(new int[]{id, s + W});
                if (budget >= 0) tokens = Math.min(10, tokens + budget);
            }
            while (!timeouts.isEmpty() && timeouts.peekFirst()[1] <= s) {   // callers whose attempt was not answered in time decide about another
                int id = timeouts.pollFirst()[0];
                if (done[id]) continue;
                if (tries[id] < maxAttempts && (budget < 0 || tokens >= 1)) {
                    if (budget >= 0) tokens -= 1;
                    int wait = jitterBase == 0 ? 0 : (int) (rnd.nextDouble() * jitterBase * (1 << (tries[id] - 1)));
                    if (wait == 0) {
                        tries[id]++; st.attempts++; st.retries++;
                        queue.addLast(new int[]{id, s}); timeouts.addLast(new int[]{id, s + W});
                    } else {
                        if (retryAt[s + wait] == null) retryAt[s + wait] = new ArrayList<>();
                        retryAt[s + wait].add(id);
                    }
                } else st.failedCalls++;
            }
            if (s < outageFrom || s >= outageTo) {                          // the server takes one attempt a slot
                while (!queue.isEmpty()) {
                    int[] a = queue.pollFirst();
                    if (shed && s - a[1] >= W) continue;                   // too old: skipped at no cost
                    if (s + 1 <= a[1] + W) {
                        if (!done[a[0]]) { done[a[0]] = true; st.good[s / 100]++; if (s >= lastMinute) st.goodLast60++; }
                    } else st.answeredStale++;
                    break;
                }
            }
        }
        st.queueAtEnd = queue.size();
        return st;
    }

    public static void main(String[] args) {
        // 1. the waits
        double[] expectedWaits = {100, 200, 400, 800, 1600, 3200, 6400, 10000, 10000};
        for (int k = 1; k <= expectedWaits.length; k++)
            need(boundMs(k, 100, 10_000) == expectedWaits[k - 1], "the bound after failure " + k + " should be " + expectedWaits[k - 1] + " ms");

        // 2. layers
        need(Math.round(productForm(1.0, 3, 3)) == 27 && Math.round(productForm(1.0, 5, 3)) == 243 && Math.round(productForm(1.0, 3, 2)) == 8, "when every call fails the bottom sees n to the power L: 27, 243 and 8");
        double[] ps = {1.0, 0.9, 0.5, 0.25, 0.1};
        StringBuilder amp = new StringBuilder();
        for (double p : ps) {
            double a = productForm(p, 3, 3), b = sumForm(p, 3, 3);
            need(Math.abs(a - b) < 1e-9, "the product form and the geometric sum should agree at p = " + p + ": " + a + " and " + b);
            int runs = 2_000_000;
            layerRnd = new Random(8800L + (long) (p * 100));
            bottomCalls = 0;
            double sum = 0, sumSq = 0;
            for (int r = 0; r < runs; r++) {
                long before = bottomCalls;
                call(3, 3, p);
                double c = bottomCalls - before;
                sum += c;
                sumSq += c * c;
            }
            double mean = sum / runs, sd = Math.sqrt(Math.max(sumSq / runs - mean * mean, 0));
            need(Math.abs(mean - a) <= 6 * sd / Math.sqrt(runs) + 1e-9, "p = " + p + ": the bottom should see " + a + " calls per top call, but " + mean);
            amp.append(String.format(" p=%.2f: %.3f (run %.3f);", p, a, mean));
        }
        need(Math.abs(sumForm(0.5, 3, 3) - 2.0) < 1e-6 && Math.abs(sumForm(0.1, 3, 3) - 1.1111111) < 1e-6 && Math.round(100 * sumForm(0.9, 3, 3)) == 942, "worked out: 2.0 at p = 1/2, 1.11 at 0.1, 9.42 at 0.9");
        notes.append("bottom calls per top call, 3 layers of 3 tries, by the chance p that a bottom call fails:" + amp + "\n");

        // 3. contention
        final int N = 1000, K = 20;
        long expectedAtOnce = 0;
        for (int r = 0; r < N / K; r++) expectedAtOnce += N - (long) K * r;     // 1,000 + 980 + ... + 20, worked out first
        need(expectedAtOnce == 25_500, "worked out: 25,500 calls when the callers stay in step");
        double expectedSeconds = 0;
        for (int r = 1; r < N / K; r++) expectedSeconds += boundMs(r, 100, 10_000) / 1000.0;
        need(Math.abs(expectedSeconds - 432.7) < 1e-9, "worked out: 432.7 s");

        Result atOnce = contend(0, 9001L, N, K, 1_000_000);
        Result noJitter = contend(1, 9002L, N, K, 1_000_000);
        Result jitter = contend(2, 9003L, N, K, 1_000_000);
        need(atOnce.calls == expectedAtOnce && atOnce.successes == N, "retrying at once: 25,500 calls and everyone through, but " + atOnce.calls);
        need(noJitter.calls == expectedAtOnce && noJitter.successes == N, "backing off without jitter: the same 25,500 calls, but " + noJitter.calls);
        need(Math.abs(noJitter.lastSuccessSeconds - expectedSeconds) <= 0.011, "without jitter the last caller gets through after 432.7 s, but " + noJitter.lastSuccessSeconds);
        need(Math.abs(atOnce.lastSuccessSeconds - 0.49) <= 0.011, "retrying at once ends after 49 slots (0.49 s), but " + atOnce.lastSuccessSeconds);
        need(noJitter.peakAfterFirstSlot == N - K && atOnce.peakAfterFirstSlot == N - K, "without jitter the whole second wave of 980 comes in one slot");
        need(noJitter.firstRetryPerSlot[10] == N - K, "without jitter all 980 first retries come in slot 10 (after 100 ms)");
        need(jitter.successes == N && jitter.givenUp == 0, "with jitter everyone gets through");
        need(jitter.calls > N && jitter.calls * 5 < noJitter.calls, "with jitter the calls fall to under a fifth of 25,500, but " + jitter.calls);
        need(jitter.lastSuccessSeconds < 10.0, "with jitter the last caller gets through within 10 s, but " + jitter.lastSuccessSeconds);
        need(jitter.peakAfterFirstSlot <= 0.2 * (N - K), "with jitter no later slot holds more than a fifth of the 980, but " + jitter.peakAfterFirstSlot);
        int firstMax = 0, firstMin = Integer.MAX_VALUE, firstSum = 0;
        for (int s = 1; s <= 10; s++) { firstMax = Math.max(firstMax, jitter.firstRetryPerSlot[s]); firstMin = Math.min(firstMin, jitter.firstRetryPerSlot[s]); firstSum += jitter.firstRetryPerSlot[s]; }
        need(firstSum == N - K, "with jitter the 980 first retries all fall in the first 100 ms (slots 1 to 10), but " + firstSum);
        double mean = (N - K) / 10.0, sd = Math.sqrt((N - K) * 0.1 * 0.9);
        need(firstMax <= mean + 6 * sd && firstMin >= mean - 6 * sd, "with jitter the first retries spread evenly over 10 slots: " + firstMin + " to " + firstMax);

        Result cappedNo = contend(1, 9004L, N, K, 8);
        Result cappedJitter = contend(2, 9005L, N, K, 8);
        need(cappedNo.successes == 8 * K && cappedNo.givenUp == N - 8 * K, "with 8 tries and no jitter 160 get through and 840 give up, but " + cappedNo.successes + " and " + cappedNo.givenUp);
        need(cappedJitter.successes >= 990, "with 8 tries and jitter nearly everyone gets through, but " + cappedJitter.successes);
        notes.append(String.format("1,000 callers, a server that takes 20 per 10 ms: retry at once %d calls, last through at %.2f s; backoff no jitter %d calls, last at %.1f s, peak %d in a slot, first retries %d in slot 10; full jitter %d calls, last at %.2f s, peak %d in a later slot, first retries %d to %d per slot over 10 slots; with 8 tries: no jitter %d through and %d gave up, jitter %d through and %d gave up\n",
                atOnce.calls, atOnce.lastSuccessSeconds, noJitter.calls, noJitter.lastSuccessSeconds, noJitter.peakAfterFirstSlot, noJitter.firstRetryPerSlot[10], jitter.calls, jitter.lastSuccessSeconds, jitter.peakAfterFirstSlot, firstMin, firstMax, cappedNo.successes, cappedNo.givenUp, cappedJitter.successes, cappedJitter.givenUp));

        // 4. a retry storm: the first minute is healthy, the server is down from slot 6000 to 6500, the run lasts 30,000 slots (300 s)
        final int E = 30_000, A = 6_000, B = 6_500;
        for (int d : new int[]{80, 95}) {
            Storm h = storm(d, 0, 0, E, 3, -1, 0, false, false, 1L);
            need(h.attempts == h.calls && h.retries == 0 && h.queueAtEnd == 0, "healthy at " + d + " a second: one attempt a call and no line");
            need(h.goodLast60 == 60L * d && h.callsLast60 == 60L * d, "healthy at " + d + " a second: all " + 60 * d + " calls of the last minute answered in time");
        }
        StringBuilder stormNotes = new StringBuilder();
        for (int d : new int[]{40, 80}) {
            Storm st = storm(d, A, B, E, 3, -1, 0, false, false, 1L);
            // at slot 6500 the line holds 5d first attempts (calls of the 5 s outage), 4d second attempts (calls of its first 4 s) and 3d third attempts
            need(st.queueAtOutageEnd == 12 * d, "demand " + d + ": the line at the end of the outage should hold " + 12 * d + ", but " + st.queueAtOutageEnd);
            // after it 3 x 235d more attempts arrive by slot 30,000 (first, second and third attempts of 23,500 slots of calls) and 23,500 are taken
            long expected = 12L * d + 705L * d - 23_500;
            need(expected == 717L * d - 23_500 && st.queueAtEnd == expected, "demand " + d + ": the line at the end should hold " + expected + ", but " + st.queueAtEnd);
            need(st.goodBetween(0, 60) == 60L * d && st.goodBetween(60, 301) == 0, "demand " + d + ": the first minute is answered in time and nothing after the outage is, but " + st.goodBetween(0, 60) + " and " + st.goodBetween(60, 301));
            need(st.goodLast60 == 0 && st.answeredStale == 23_500, "demand " + d + ": all 23,500 attempts the server takes after the outage are for callers who have gone, but " + st.answeredStale);
            need(st.attempts > 2.5 * st.calls - 3000, "demand " + d + ": the attempts a call tend to 3");
            stormNotes.append(String.format("demand %d, no budget: line %d at the end of the outage, %d at 300 s, %d attempts for %d calls, in time in the last minute %d, taken for callers who had gone %d; ", d, st.queueAtOutageEnd, st.queueAtEnd, st.attempts, st.calls, st.goodLast60, st.answeredStale));
        }
        Storm s30 = storm(30, A, B, E, 3, -1, 0, false, false, 1L);
        need(s30.queueAtOutageEnd == 360, "demand 30: the line at the end of the outage holds 360");
        need(s30.goodBetween(66, 89) == 0, "demand 30: nothing is answered in time while 360 drain at 10 a second (until about 91 s), but " + s30.goodBetween(66, 89));
        need(s30.goodBetween(100, 300) >= 0.99 * 30 * 200 && s30.goodLast60 >= 0.99 * s30.callsLast60 && s30.queueAtEnd == 0, "demand 30 recovers: 3 x 30 is under 100, so the line drains, but " + s30.goodBetween(100, 300) + " in time from 100 s to 300 s and a line of " + s30.queueAtEnd);
        stormNotes.append(String.format("demand 30, no budget: recovers, in time in the last minute %d of %d; ", s30.goodLast60, s30.callsLast60));

        Storm j80 = storm(80, A, B, E, 3, -1, 10, false, false, 2L);                     // waits from 0 up to 100 ms, then up to 200 ms
        need(j80.goodLast60 == 0 && j80.queueAtEnd > 33_000 && j80.queueAtEnd <= 33_860, "demand 80 with jitter and no budget is still down: the same total attempts, a line of " + j80.queueAtEnd);
        need(j80.attempts > 2.5 * j80.calls - 3000, "demand 80 with jitter: still about 3 attempts a call");
        stormNotes.append(String.format("demand 80, jitter and no budget: still down, line %d; ", j80.queueAtEnd));

        for (int d : new int[]{80}) {
            Storm b = storm(d, A, B, E, 3, 0.1, 0, false, false, 3L);
            need(b.goodLast60 >= 0.99 * b.callsLast60 && b.goodLast60 == 60L * d && b.queueAtEnd == 0, "demand " + d + " with a 10 percent budget recovers: " + b.goodLast60 + " of " + b.callsLast60);
            need(b.retries <= 10 + 0.1 * b.calls + 1 && b.attempts <= 1.1 * b.calls + 11, "the retries stay within a tenth of the calls (plus the 10 tokens at the start): " + b.retries + " of " + b.calls);
            need(b.failedCalls > 0, "the budget has a cost: calls that are not retried fail");
            stormNotes.append(String.format("demand %d, 10%% budget: recovers, retries %d of %d calls, %d calls failed; ", d, b.retries, b.calls, b.failedCalls));
            Storm bj = storm(d, A, B, E, 3, 0.1, 10, false, false, 4L);
            need(bj.goodLast60 >= 0.99 * bj.callsLast60 && bj.queueAtEnd == 0, "demand " + d + " with budget and jitter recovers");
        }
        Storm b95 = storm(95, A, B, E, 3, 0.1, 0, false, false, 5L);
        need(b95.goodLast60 == 0 && b95.queueAtEnd > b95.queueAtOutageEnd && b95.queueAtEnd > 1_000, "demand 95 with a 10 percent budget stays down: 95 x 1.1 is over 100, line " + b95.queueAtOutageEnd + " then " + b95.queueAtEnd);
        stormNotes.append(String.format("demand 95, 10%% budget: stays down, line %d then %d; ", b95.queueAtOutageEnd, b95.queueAtEnd));

        Storm sh = storm(80, A, B, E, 3, -1, 0, true, false, 6L);
        need(sh.goodLast60 >= 0.99 * sh.callsLast60 && sh.answeredStale == 0 && sh.queueAtEnd == 0, "demand 80 with a server that skips an attempt a full second old recovers: " + sh.goodLast60 + " of " + sh.callsLast60);
        stormNotes.append(String.format("demand 80, server skips attempts a second old: recovers, %d of %d in time in the last minute; ", sh.goodLast60, sh.callsLast60));

        Storm p30 = storm(30, A, B, E, 3, -1, 0, false, true, 7L);
        Storm p80 = storm(80, A, B, E, 3, -1, 0, false, true, 8L);
        Storm p80b = storm(80, A, B, E, 3, 0.1, 0, false, true, 9L);
        need(p30.goodLast60 >= 0.99 * p30.callsLast60, "random arrivals, demand 30: recovers, " + p30.goodLast60 + " of " + p30.callsLast60);
        need(p80.goodLast60 == 0 && p80.queueAtEnd > 20_000, "random arrivals, demand 80: stays down, line " + p80.queueAtEnd);
        need(p80b.goodLast60 >= 0.99 * p80b.callsLast60, "random arrivals, demand 80 with a 10 percent budget: recovers, " + p80b.goodLast60 + " of " + p80b.callsLast60);
        stormNotes.append(String.format("random arrivals: demand 30 in time %d of %d, demand 80 in time %d (line %d), demand 80 with budget %d of %d", p30.goodLast60, p30.callsLast60, p80.goodLast60, p80.queueAtEnd, p80b.goodLast60, p80b.callsLast60));
        notes.append("retry storm (server 100 a second, timeout 1 s, 3 attempts, first minute healthy, 5 s outage, 300 s): " + stormNotes + "\n");

        System.out.println("OK B-retry-jitter checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
