// V1 · 2026-12-22 19:41 CST
import java.math.BigInteger;
import java.util.*;

/*
 * Referee for B-running-aggregate: keep a small state per key and update it as each event arrives (a count adds 1, a sum adds the value, a mean is sum / count); for a window keep one sum per time bucket, add the new
 * bucket and drop the oldest (LC-0346); per-pair totals are one sum and one count per pair (LC-1396); write the state with its offset now and then so a restart resumes; an event delivered twice is counted twice unless the
 * counter remembers what it has applied; a median cannot be kept this small (LC-0295 needs two heaps that hold every value); one record taking 1,000 updates a second cannot take 100,000, so split into ceil(100,000 /
 * 1,000) = 100 sub-counters and add them up on read; the textbook one-pass variance loses its digits, the updating one does not, and two batches kept as count, mean and sum of squared deviations merge with a correction term; the means of two windows must not be averaged (DR-090: 10.89108911, not 55), and a
 * count and a sum a key is a fixed 32 bytes (DR-089: 1.6 GB for 50,000,000 keys) while an exact median needs every value.
 * Model: seeded events with a key (0 to 49) and a value (0 to 999); every kept state is compared with a recount from the raw events.
 * Not run, and why: the approximations the page names for medians and distinct counts, and what the record store costs; the claims here are the exact ones and the size of the state.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. 10,000 events over 50 keys; after every 500 events (20 recounts) each key's kept count, sum, minimum and maximum equal a recount from all the events so far. The state is 4 numbers a key, 200 in all, while the events are 10,000.
 *  b. One sum per bucket. 1,000 minute buckets of 0 to 99 events, window of 5: the running sum (add the new bucket, drop the one 5 back) equals the sum of the last 5 buckets at all 996 positions (minute 4 to 999).
 *     LC-0346 with size 3 on 1,000 values from -100 to 100: the kept sum and count equal those of the last up to 3 values at every step, so the average sum / count is the same fraction.
 *  c. LC-1396. 5,000 trips between 6 stations (start and end different), 1 to 100 minutes: one sum and one count per ordered pair equal a recount over the 5,000 trips for all 30 pairs, none for the 6 pairs of a station with itself;
 *     all 30 pairs are used (a pair with none in 5,000 trips has chance (29/30)^5000, under 10^-70) and the counts add to 5,000. The state is 30 pairs against 5,000 trips.
 *  d. Restart and repeats. Checkpoints every 1,000 events hold the state together with its offset. A crash before event c (c = 0 to 9,999) restarts from the checkpoint at o = 1,000 floor(c / 1,000) and replays o to 9,999: the final
 *     state equals the one without a crash for all 10,000 crash points. If the offset is saved newer than the state (c, not o), events o to c - 1 are lost: N - (c - o) counted; if the state is newer than the offset, they are
 *     counted twice: N + (c - o). Over all crash points c - o = c mod 1,000, each of 0 to 999 ten times, so the sums are 10 x 499,500 = 4,995,000 lost and 4,995,000 doubled. Redelivery: 10,000 events, every 7th delivered twice
 *     (events 0, 7, ..., 9,996: 1,429 of them): 11,429 deliveries; a counter that adds every delivery counts 11,429, one that remembers applied ids 10,000 (10,000 ids kept), one that keeps only the last applied offset 10,000
 *     (1 number kept, enough only because the repeats come in order).
 *  e. Medians. Two heaps (smaller half in a max-heap, larger half in a min-heap) fed 3,000 values keep twice the median equal to a sorted list's at every step, hold every value (sizes add to n) and stay balanced (differ by 0 or 1).
 *     Over multisets of n values from 0 to 9 there are C(n + 9, n) = 10, 55, 220, 715, 2,002, 5,005 for n = 1 to 6. Appending k copies of 0 (n + k odd, k <= n) puts the ((n - k + 1) / 2)-th smallest of the n values in the
 *     middle and appending k copies of 9 the ((n + k + 1) / 2)-th, so the answers to these later medians read off every order statistic and two different multisets always differ in one of them: 10, 55, 220, 715, 2,002,
 *     5,005 different signatures. The state (min, max, sum) has, for min < max, 1 + (n - 2)(max - min) sums, so (10 - d)(1 + (n - 2) d) states for a gap d = 1 to 9 when n >= 2, plus 10 for min = max (n = 1 has just
 *     the 10): 10, 55, 220, 385, 550, 715 for n = 1 to 6, fewer than the multisets from n = 4 on (the 2,002 five-value multisets fall onto 550 states, so at least 1,452 of them share a state with another). Explicit pair: 0, 5, 5, 10, 10 and 0, 0, 10, 10, 10 share
 *     count 5, sum 30, minimum 0 and maximum 10 but have medians 5 and 10.
 *  f. Hot key. ceil(100,000 / 1,000) = 100 by integer arithmetic. Spreading 100,000 updates round-robin over s sub-counters leaves the busiest ceil(100,000 / s): 1,011 for s = 99, 1,000 for s = 100, and 100 is the first s
 *     with the busiest at or under 1,000; the sub-counters add up to 100,000 (the read). Spreading at random, a sub-counter's load is binomial with mean 100,000 / s: with s = 100 (mean 1,000, standard deviation 31.5) the busiest
 *     is over 1,000 in every one of 50 seeded trials (all 100 at or under their mean has chance below 10^-28); with s = 125 (mean 800, standard deviation 28.2, the limit 7.1 deviations away, 10^-10 a trial) in none.
 *  g. Variance. 7,000 values 10,000,000,000 + (i mod 7) have mean 10,000,000,003 and variance exactly 4 (the offsets 0 to 6 lie 3, 2, 1, 0, 1, 2, 3 from their mean; the squares 9, 4, 1, 0, 1, 4, 9 add to 28 and 28 / 7 = 4).
 *     The textbook form sum of squares / n - mean^2 in doubles adds squares near 10^20 whose partial sums, near 10^23 to 10^24, are rounded to multiples of up to 2^27 (1.3 x 10^8), so its quotient is off by about 10^5 to 10^6
 *     against a true 4: it must be off by more than 4 itself (the chance of landing within 4 of 4 is about 10^-5). The updating form (delta against the running mean) has the known bound of about n x u x kappa times the true
 *     value, u = 1.1e-16 and kappa = 5e9 (the mean over the standard deviation): 7,000 x 1.1e-16 x 5e9 = 3.9e-3 of 4, so 0.016 absolute, and 0.1 leaves a factor of 6 for the constants. Merging two parts with count n, sum S
 *     and sum of squares Q (D = n Q - S^2 is n times the sum of squared deviations): D_A / n_A + D_B / n_B + (n_A S_B - n_B S_A)^2 / (n_A n_B n) equals D / n exactly in integer fractions for all 199 splits of 200 values; the
 *     two parts alone, without the last term, equal the whole exactly when n_A S_B = n_B S_A, that is when the two parts have the same mean, and not otherwise (checked for all 199 splits). Explicit: [1, 1] and [3, 3] have
 *     part deviations 0 and 0, the whole has 4, and the last term is 8^2 / (2 x 2 x 4) = 4.
 *  h. DR-090 and DR-089. Two windows kept as (count, sum): 1,000 events of 10 give (1,000; 10,000) and 10 events of 100 give (10; 1,000). Merged: (1,010; 11,000), mean 11,000 / 1,010 = 10.891089..., within 1e-8 of the
 *     drill's 10.89108911; the mean of the two means is (10 + 100) / 2 = 55. In general 2 (S1 + S2) - (m1 + m2)(n1 + n2) = (n1 - n2)(m1 - m2) with S = n m, so the mean of means is right exactly when the counts or the means
 *     are equal: checked exactly in integers for n1, n2 from 1 to 40 and m1, m2 from 0 to 9 (160,000 cases, of which 4,000 + 16,000 - 400 = 19,600 are equal). DR-089: 50,000,000 keys x (16 + 8 + 8) bytes = 1,600,000,000
 *     bytes = 1.6 GB however many events a key has (the pair is 2 numbers), while two heaps for the exact median hold all n values: 16 + 8 n bytes a key, 24 at n = 1, 32 at n = 2 (the same), more from n = 3: 96, 816 and
 *     2,416 at n = 10, 100 and 300; at n = 100 that is 25.5 times as much (816 / 32) and 50,000,000 x 816 = 40,800,000,000 bytes (40.8 GB).
 */
public class BkRunningAggregate {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-running-aggregate " + why);
            System.exit(1);
        }
    }

    static final int K = 50, N = 10_000;
    static final int[] key = new int[N], val = new int[N];

    /** The state {count, sum} per key, flattened; applies events from..N-1 to a copy of start. */
    static long[] replay(long[] start, int from) {
        long[] s = start.clone();
        for (int i = from; i < N; i++) { s[2 * key[i]]++; s[2 * key[i] + 1] += val[i]; }
        return s;
    }

    static long total(long[] state) {
        long t = 0;
        for (int q = 0; q < K; q++) t += state[2 * q];
        return t;
    }

    static int median(int[] a, int k, int x) {            // median of a plus k copies of x; the size is odd
        int[] b = Arrays.copyOf(a, a.length + k);
        for (int i = a.length; i < b.length; i++) b[i] = x;
        Arrays.sort(b);
        return b[(b.length - 1) / 2];
    }

    /** The two-heap median: the smaller half in a max-heap, the larger half in a min-heap, the larger never holding more than the smaller. */
    static void insert(PriorityQueue<Integer> lo, PriorityQueue<Integer> hi, int v) {
        lo.add(v);
        hi.add(lo.poll());
        if (hi.size() > lo.size()) lo.add(hi.poll());
    }

    static void gen(int[] a, int pos, int min, Set<Long> states, Set<Long> sigs, long[] multisets) {
        int n = a.length;
        if (pos == n) {
            multisets[0]++;
            long sum = 0;
            for (int v : a) sum += v;
            states.add((sum * 10 + a[0]) * 10 + a[n - 1]);
            long sig = 0;
            for (int x : new int[]{0, 9}) for (int k = 0; k <= n; k++) if ((n + k) % 2 == 1) sig = sig * 10 + median(a, k, x);
            sigs.add(sig);
            return;
        }
        for (int v = min; v <= 9; v++) { a[pos] = v; gen(a, pos + 1, v, states, sigs, multisets); }
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261222L);
        for (int i = 0; i < N; i++) { key[i] = rnd.nextInt(K); val[i] = rnd.nextInt(1_000); }

        // a. a small state per key against a recount
        long[] cnt = new long[K], sum = new long[K];
        int[] mn = new int[K], mx = new int[K];
        Arrays.fill(mn, Integer.MAX_VALUE);
        Arrays.fill(mx, -1);
        int recounts = 0;
        for (int i = 0; i < N; i++) {
            int k = key[i], v = val[i];
            cnt[k]++;
            sum[k] += v;
            mn[k] = Math.min(mn[k], v);
            mx[k] = Math.max(mx[k], v);
            if ((i + 1) % 500 == 0) {
                recounts++;
                for (int q = 0; q < K; q++) {
                    long c = 0, s = 0;
                    int lo = Integer.MAX_VALUE, hi = -1;
                    for (int j = 0; j <= i; j++) if (key[j] == q) { c++; s += val[j]; lo = Math.min(lo, val[j]); hi = Math.max(hi, val[j]); }
                    need(cnt[q] == c && sum[q] == s && mn[q] == lo && mx[q] == hi, "key " + q + " after " + (i + 1) + " events: the kept count, sum, minimum and maximum should equal a recount");
                }
            }
        }
        need(recounts == 20, "there should be 20 recounts, but " + recounts);
        notes.append("a. 10,000 events over 50 keys: count, sum, minimum and maximum kept in 200 numbers match a recount 20 times\n");

        // b. one sum per bucket
        {
            int m = 1_000, w = 5, positions = 0;
            int[] bucket = new int[m];
            for (int i = 0; i < m; i++) bucket[i] = rnd.nextInt(100);
            long run = 0;
            for (int i = 0; i < m; i++) {
                run += bucket[i];
                if (i >= w) run -= bucket[i - w];
                if (i >= w - 1) {
                    long brute = 0;
                    for (int j = i - w + 1; j <= i; j++) brute += bucket[j];
                    need(run == brute, "minute " + i + ": the running sum of the last 5 buckets should be " + brute + ", but " + run);
                    positions++;
                }
            }
            need(positions == 996, "there should be 996 window positions, but " + positions);
            int size = 3;
            int[] stream = new int[1_000];
            for (int i = 0; i < stream.length; i++) stream[i] = rnd.nextInt(201) - 100;
            ArrayDeque<Integer> window = new ArrayDeque<>();
            long kept = 0;
            for (int i = 0; i < stream.length; i++) {
                window.add(stream[i]);
                kept += stream[i];
                if (window.size() > size) kept -= window.poll();
                long bruteSum = 0;
                int bruteCount = 0;
                for (int j = Math.max(0, i - size + 1); j <= i; j++) { bruteSum += stream[j]; bruteCount++; }
                need(window.size() == bruteCount && kept == bruteSum, "step " + i + ": the moving window should hold " + bruteCount + " values summing to " + bruteSum + ", but " + window.size() + " and " + kept);
            }
            notes.append("b. a 5-bucket running sum matches the brute sum at all 996 positions; a size-3 moving average matches at all 1,000 steps\n");
        }

        // c. per-pair totals
        {
            int stations = 6, trips = 5_000;
            long[][] pairSum = new long[stations][stations], pairCount = new long[stations][stations];
            int[] from = new int[trips], to = new int[trips], minutes = new int[trips];
            for (int i = 0; i < trips; i++) {
                from[i] = rnd.nextInt(stations);
                to[i] = (from[i] + 1 + rnd.nextInt(stations - 1)) % stations;
                minutes[i] = 1 + rnd.nextInt(100);
                pairSum[from[i]][to[i]] += minutes[i];
                pairCount[from[i]][to[i]]++;
            }
            int pairsUsed = 0;
            long tripsSeen = 0;
            for (int a = 0; a < stations; a++) {
                for (int b = 0; b < stations; b++) {
                    long c = 0, s = 0;
                    for (int i = 0; i < trips; i++) if (from[i] == a && to[i] == b) { c++; s += minutes[i]; }
                    need(c == pairCount[a][b] && s == pairSum[a][b], "pair " + a + "," + b + ": the kept count and sum should match a recount");
                    if (a == b) need(c == 0, "a station should have no trip to itself");
                    if (c > 0) pairsUsed++;
                    tripsSeen += c;
                }
            }
            need(pairsUsed == 30 && tripsSeen == 5_000, "30 pairs should be used by 5,000 trips, but " + pairsUsed + " and " + tripsSeen);
            notes.append("c. 5,000 trips: one sum and one count for each of 30 pairs match a recount\n");
        }

        // d. restart and repeats
        long[] full = replay(new long[2 * K], 0);
        for (int q = 0; q < K; q++) need(full[2 * q] == cnt[q] && full[2 * q + 1] == sum[q], "the replayed state of key " + q + " should equal the kept one");
        {
            long[][] checkpoint = new long[10][];
            long[] live = new long[2 * K];
            long lostSum = 0, doubledSum = 0;
            for (int c = 0; c < N; c++) {
                if (c % 1_000 == 0) checkpoint[c / 1_000] = live.clone();       // state and offset saved together
                int o = (c / 1_000) * 1_000;
                need(Arrays.equals(replay(checkpoint[c / 1_000], o), full), "a crash before event " + c + " should restart from the checkpoint at " + o + " and reach the same state");
                long lostTotal = total(replay(checkpoint[c / 1_000], c));       // offset newer than the state: events o to c - 1 are never counted
                need(lostTotal == N - (c - o), "crash " + c + ": with the offset ahead of the state " + (N - (c - o)) + " should be counted, but " + lostTotal);
                lostSum += N - lostTotal;
                long doubledTotal = total(replay(live, o));                     // state newer than the offset: events o to c - 1 are counted twice
                need(doubledTotal == N + (c - o), "crash " + c + ": with the state ahead of the offset " + (N + (c - o)) + " should be counted, but " + doubledTotal);
                doubledSum += doubledTotal - N;
                live[2 * key[c]]++;
                live[2 * key[c] + 1] += val[c];
            }
            need(lostSum == 4_995_000 && doubledSum == 4_995_000, "over all crash points 4,995,000 events should be lost and 4,995,000 doubled, but " + lostSum + " and " + doubledSum);
            int deliveries = 0, naive = 0, byId = 0, byOffset = 0, lastOffset = -1;
            BitSet seenIds = new BitSet();
            for (int i = 0; i < N; i++) {
                int copies = i % 7 == 0 ? 2 : 1;
                for (int c = 0; c < copies; c++) {
                    deliveries++;
                    naive++;
                    if (!seenIds.get(i)) { seenIds.set(i); byId++; }
                    if (i > lastOffset) { lastOffset = i; byOffset++; }
                }
            }
            need(deliveries == 11_429 && naive == 11_429 && byId == 10_000 && byOffset == 10_000 && seenIds.cardinality() == 10_000, "11,429 deliveries should count 11,429 naively and 10,000 by id or by offset, but " + naive + ", " + byId + ", " + byOffset);
            notes.append("d. a restart from a checkpoint with its offset is exact at all 10,000 crash points; a newer offset loses and a newer state doubles 4,995,000 events in all; 11,429 deliveries count 11,429 naively, 10,000 with ids or an offset\n");
        }

        // e. medians
        {
            PriorityQueue<Integer> lo = new PriorityQueue<>(Collections.reverseOrder()), hi = new PriorityQueue<>();
            ArrayList<Integer> sorted = new ArrayList<>();
            for (int n = 1; n <= 3_000; n++) {
                int v = rnd.nextInt(10_000);
                insert(lo, hi, v);
                int pos = Collections.binarySearch(sorted, v);
                if (pos < 0) pos = -pos - 1;
                sorted.add(pos, v);
                long twice, ref;
                if (n % 2 == 1) { twice = 2L * lo.peek(); ref = 2L * sorted.get((n - 1) / 2); }
                else { long a = lo.peek(), b = hi.peek(), x1 = sorted.get(n / 2 - 1), x2 = sorted.get(n / 2); twice = a + b; ref = x1 + x2; }
                int gap = lo.size() - hi.size();
                need(twice == ref && lo.size() + hi.size() == n && (gap == 0 || gap == 1), "after " + n + " values twice the median should be " + ref + ", but " + twice + " (heaps " + lo.size() + " and " + hi.size() + ")");
            }
            long[] expectMultisets = {10, 55, 220, 715, 2_002, 5_005};
            long[] expectStates = {10, 55, 220, 385, 550, 715};
            for (int n = 1; n <= 6; n++) {
                Set<Long> states = new HashSet<>(), sigs = new HashSet<>();
                long[] multisets = new long[1];
                gen(new int[n], 0, 0, states, sigs, multisets);
                need(multisets[0] == expectMultisets[n - 1], "n = " + n + ": there should be " + expectMultisets[n - 1] + " multisets, but " + multisets[0]);
                need(sigs.size() == expectMultisets[n - 1], "n = " + n + ": every multiset should have its own answers to later medians (" + expectMultisets[n - 1] + "), but " + sigs.size());
                need(states.size() == expectStates[n - 1], "n = " + n + ": the state (minimum, maximum, sum) should have " + expectStates[n - 1] + " values, but " + states.size());
                need((n < 4) == (states.size() == multisets[0]), "n = " + n + ": the small state should lose information from n = 4 on");
                notes.append("e. n = " + n + ": " + multisets[0] + " multisets, " + sigs.size() + " distinct later-median signatures, " + states.size() + " states of (minimum, maximum, sum)\n");
            }
            int[] a = {0, 5, 5, 10, 10}, b = {0, 0, 10, 10, 10};
            need(median(a, 0, 0) == 5 && median(b, 0, 0) == 10 && Arrays.stream(a).sum() == 30 && Arrays.stream(b).sum() == 30, "the pair should share count, sum, minimum and maximum but have medians 5 and 10");
        }

        // f. one hot key
        {
            int rate = 100_000, perKey = 1_000, firstEnough = -1;
            need((rate + perKey - 1) / perKey == 100, "ceil(100,000 / 1,000) should be 100");
            for (int s = 1; s <= 200; s++) {
                int[] load = new int[s];
                for (int u = 0; u < rate; u++) load[u % s]++;
                int max = 0, read = 0;
                for (int x : load) { max = Math.max(max, x); read += x; }
                need(max == (rate + s - 1) / s && read == rate, s + " sub-counters: the busiest should hold " + (rate + s - 1) / s + " and the read add up to 100,000, but " + max + " and " + read);
                if (max <= perKey && firstEnough < 0) firstEnough = s;
                if (s == 99) need(max == 1_011, "99 sub-counters should leave the busiest at 1,011, but " + max);
            }
            need(firstEnough == 100, "100 should be the first number of sub-counters that fits, but " + firstEnough);
            Random r2 = new Random(7L);
            int over100 = 0, over125 = 0;
            for (int trial = 0; trial < 50; trial++) {
                int[] l100 = new int[100], l125 = new int[125];
                for (int u = 0; u < rate; u++) l100[r2.nextInt(100)]++;
                for (int u = 0; u < rate; u++) l125[r2.nextInt(125)]++;
                int m100 = 0, m125 = 0;
                for (int x : l100) m100 = Math.max(m100, x);
                for (int x : l125) m125 = Math.max(m125, x);
                if (m100 > perKey) over100++;
                if (m125 > perKey) over125++;
            }
            need(over100 == 50 && over125 == 0, "spread at random, 100 sub-counters should have the busiest over 1,000 in all 50 trials and 125 in none, but " + over100 + " and " + over125);
            notes.append("f. 100 sub-counters fit 100,000 updates only when spread evenly; spread at random the busiest of 100 is over 1,000 in 50 of 50 trials and of 125 in " + over125 + "\n");
        }

        // g. variance
        {
            final long offset = 10_000_000_000L;
            int nv = 7_000;
            double sumD = 0, sumsq = 0, mean = 0, m2 = 0;
            for (int i = 0; i < nv; i++) {
                double x = (double) (offset + i % 7);
                sumD += x;
                sumsq += x * x;
                double delta = x - mean;
                mean += delta / (i + 1);
                m2 += delta * (x - mean);
            }
            double naive = sumsq / nv - (sumD / nv) * (sumD / nv);
            double welford = m2 / nv;
            need(Math.abs(welford - 4) < 0.1, "the updating variance should be within 0.1 of 4, but " + welford);
            need(Math.abs(naive - 4) > 4, "the textbook variance should be off by more than 4, but " + naive);
            int[] xs = new int[200];
            for (int i = 0; i < xs.length; i++) xs[i] = rnd.nextInt(1_000);
            int correctionNeeded = 0;
            for (int split = 1; split < xs.length; split++) {
                BigInteger nA = BigInteger.valueOf(split), nB = BigInteger.valueOf(xs.length - split), n = nA.add(nB);
                BigInteger sA = BigInteger.ZERO, sB = BigInteger.ZERO, qA = BigInteger.ZERO, qB = BigInteger.ZERO;
                for (int i = 0; i < xs.length; i++) {
                    BigInteger x = BigInteger.valueOf(xs[i]), x2 = x.multiply(x);
                    if (i < split) { sA = sA.add(x); qA = qA.add(x2); } else { sB = sB.add(x); qB = qB.add(x2); }
                }
                BigInteger dA = nA.multiply(qA).subtract(sA.multiply(sA)), dB = nB.multiply(qB).subtract(sB.multiply(sB));
                BigInteger s = sA.add(sB), q = qA.add(qB), d = n.multiply(q).subtract(s.multiply(s));
                BigInteger c = nA.multiply(sB).subtract(nB.multiply(sA));
                BigInteger lhsNum = dA.multiply(nB).multiply(n).add(dB.multiply(nA).multiply(n)).add(c.multiply(c));
                BigInteger lhsDen = nA.multiply(nB).multiply(n);
                need(lhsNum.multiply(n).equals(d.multiply(lhsDen)), "split " + split + ": merging two parts with the correction term should equal the sum of squared deviations of the whole");
                boolean partsEqualWhole = dA.multiply(nB).add(dB.multiply(nA)).multiply(n).equals(d.multiply(nA).multiply(nB));
                need(partsEqualWhole == (c.signum() == 0), "split " + split + ": the two parts alone should equal the whole exactly when their means are equal");
                if (c.signum() != 0) correctionNeeded++;
            }
            {
                long na = 2, sa = 2, qa = 2, nb = 2, sb = 6, qb = 18;                       // [1, 1] and [3, 3]
                long da = na * qa - sa * sa, db = nb * qb - sb * sb, nn = na + nb, dd = nn * (qa + qb) - (sa + sb) * (sa + sb), cc = na * sb - nb * sa;
                need(da == 0 && db == 0 && dd == 16 && dd / nn == 4 && cc * cc == 64 && cc * cc / (na * nb * nn) == 4, "[1, 1] and [3, 3]: the parts have deviation 0 and 0, the whole 4, and the last term is 64 / 16 = 4");
            }
            notes.append("g. variance of 7,000 values at offset 1e10 (true 4): textbook " + naive + ", updating " + welford + "; the merge formula is exact for all 199 splits and its last term mattered in " + correctionNeeded + " of them\n");
        }

        // h. DR-090 and DR-089
        {
            long n1 = 1_000, s1 = 10_000, n2 = 10, s2 = 1_000;                  // 1,000 events of 10 and 10 events of 100, kept as count and sum
            long[] raw = new long[1_010];
            for (int i = 0; i < raw.length; i++) raw[i] = i < 1_000 ? 10 : 100;
            long recount = 0;
            for (long x : raw) recount += x;
            double trueMean = (double) (s1 + s2) / (n1 + n2), meanOfMeans = ((double) s1 / n1 + (double) s2 / n2) / 2;
            need(raw.length == n1 + n2 && recount == s1 + s2, "the two kept windows should add up to the 1,010 raw events");
            need(Math.abs(trueMean - 10.89108911) < 1e-8 && meanOfMeans == 55.0, "the true mean should be 10.89108911 and the mean of the two means 55, but " + trueMean + " and " + meanOfMeans);
            int cases = 0, agree = 0;
            for (int c1 = 1; c1 <= 40; c1++) {
                for (int c2 = 1; c2 <= 40; c2++) {
                    for (int a1 = 0; a1 <= 9; a1++) {
                        for (int a2 = 0; a2 <= 9; a2++) {
                            long t = 2L * (c1 * a1 + c2 * a2) - (long) (a1 + a2) * (c1 + c2);
                            need(t == (long) (c1 - c2) * (a1 - a2), "counts " + c1 + " and " + c2 + ", means " + a1 + " and " + a2 + ": the gap formula should hold");
                            need((t == 0) == (c1 == c2 || a1 == a2), "counts " + c1 + " and " + c2 + ", means " + a1 + " and " + a2 + ": the mean of means should be right exactly when the counts or the means are equal");
                            cases++;
                            if (t == 0) agree++;
                        }
                    }
                }
            }
            need(cases == 160_000 && agree == 19_600, "there should be 160,000 cases of which 19,600 agree, but " + cases + " and " + agree);
            long keys = 50_000_000L, keyBytes = 16, countSum = keyBytes + 8 + 8;
            need(countSum == 32 && keys * countSum == 1_600_000_000L, "50,000,000 keys at 32 bytes should be 1,600,000,000 bytes (1.6 GB)");
            int[] sizes = {1, 2, 3, 10, 100, 300};
            long[] expectBytes = {24, 32, 40, 96, 816, 2_416};
            for (int i = 0; i < sizes.length; i++) {
                PriorityQueue<Integer> lo2 = new PriorityQueue<>(Collections.reverseOrder()), hi2 = new PriorityQueue<>();
                for (int j = 0; j < sizes[i]; j++) insert(lo2, hi2, rnd.nextInt(10_000));
                long held = lo2.size() + hi2.size(), medianBytes = keyBytes + 8 * held;
                need(held == sizes[i] && medianBytes == expectBytes[i], "an exact median over " + sizes[i] + " values should hold them all, " + expectBytes[i] + " bytes a key, but " + held + " and " + medianBytes);
                need((medianBytes > countSum) == (sizes[i] > 2), "an exact median should cost more than a count and a sum from the third value on");
            }
            need(keys * 816 == 40_800_000_000L && 816 * 2 == 51 * countSum, "at 100 values a key the median state should be 816 bytes, 25.5 times a count and a sum, 40.8 GB in all");
            notes.append("h. DR-090: true mean " + String.format("%.8f", trueMean) + ", mean of the two means " + meanOfMeans + "; the mean of means is right in " + agree + " of " + cases + " small cases (equal counts or equal means); DR-089: 1.6 GB for a count and a sum over 50,000,000 keys, an exact median holds every value (816 bytes a key at 100 values, 40.8 GB in all)\n");
        }

        System.out.println("OK B-running-aggregate checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
