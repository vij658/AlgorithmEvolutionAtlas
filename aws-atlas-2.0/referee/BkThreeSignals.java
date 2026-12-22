// V1 · 2026-12-22 17:20 CST
import java.util.*;

/**
 * Referee for B-three-signals: metrics, logs and traces, their sizes over a day, and what each one can say about an incident.
 * Model: a day is 86,400 seconds, 1,440 one-minute buckets. A metric store keeps 50 series and appends one point per series at
 * the end of every minute (the events are counted into the open bucket, not kept); a log keeps one record of 500 bytes per
 * event; a raw store (the broken variant) keeps one point per event. Bounds worked out before the first run (the run only
 * confirms them):
 *  a. Sizes of a day at 100, 2,000 and 4,000 requests a second. Metric points: 50 x 1,440 = 72,000 at every rate, and the
 *     values in the points add up to the events (nothing is lost). Log records: 100 x 86,400 = 8,640,000, 2,000 x 86,400 =
 *     172,800,000 and 345,600,000; log bytes 500 times that: 4.32 GB, 86.4 GB (DR-135) and 172.8 GB, so doubling the traffic
 *     doubles the log exactly and leaves the metric unchanged. The raw store holds as many points as events: 8.64 million,
 *     172.8 million and 345.6 million, so "independent of traffic" fails for it.
 *  b. A label with a user id. One request a minute from each of 1,000,000 users, a user on route (id mod 5): with the route as
 *     the only label there are 5 series, 7,200 points a day; with the user id added there are 1,000,000 series (a series
 *     for every distinct label set), 1,000,000 x 1,440 = 1,440,000,000 points a day, 200,000 times as many.
 *  c. One trace for one request across four services A, B, C, D (A calls B, B calls C, C calls D): 4 spans each, the same trace
 *     id on all four, each span's parent the span of the hop before and the root with none, and all trace ids different.
 *  d. A seeded incident: 30 minutes of 3,000 requests a minute (one every 20 ms); every hop takes its own time of 5, 5, 5 and
 *     10 ms plus 0 to 4 ms of jitter, a service's total time includes the hops below it, so a normal request totals 25 to 41 ms
 *     at A; in minutes 10 to 19 each request has chance 0.3 that D waits for an exhausted pool and takes 500 ms more (a
 *     total of 525 to 541 at A). The alarm is a 99th percentile of total time over 100 ms (nearest rank: the 2,970th of 3,000).
 *     It is over 100 in a minute exactly when at least 31 requests are slow, which is certain in the window (mean 900, sd 25)
 *     and impossible outside it: every service A to D flags in exactly minutes 10 to 19. Each request's total at A is at
 *     least its total at D plus 15, so the highest 99th percentile is A's, not the cause's. In every slow request the largest
 *     own time is D's (at least 510 against at most 9 elsewhere), and a request is slow exactly when its total is over 100.
 *     Slow requests number 9,000 +- 6 x sqrt(30,000 x 0.3 x 0.7) = 9,000 +- 476. D logs one record per request with the request
 *     id and a reason that is "pool exhausted" in the slow ones and empty in the others. Joined by request id each slow trace
 *     finds exactly one record, the right one, with the reason. Joined by time within 50 ms, with D's clock 2,000 ms behind, the
 *     right record is never found (it sits 2,000 ms away), 0 correct joins.
 *  e. Clock skew of 2,000 ms between two machines: an event on X at time t and a later event on Y at t + g, with Y's clock
 *     behind: Y's stamp is t + g - 2,000, before X's exactly when g < 2,000. Over g = 1 to 4,000 ms that is 1,999 misordered,
 *     1 tie (g = 2,000) and 2,000 right; ordered by the parent link from the trace, all 4,000 are right.
 * Left out: real percentile sketches, sampling rules, and what each signal costs per gigabyte (looked up, never guessed).
 */
public class BkThreeSignals {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-three-signals " + why);
            System.exit(1);
        }
    }

    static final int MINUTES = 1_440, SERIES = 50, RECORD = 500;

    static class Day { long events, logRecords, logBytes, metricPoints, valueSum, rawPoints; }

    static Day simulateDay(int rps) {
        long[] bucket = new long[SERIES];
        Day d = new Day();
        int series = 0;
        for (int minute = 0; minute < MINUTES; minute++) {
            for (int second = 0; second < 60; second++) {
                for (int e = 0; e < rps; e++) {
                    bucket[series]++;                       // the event is counted into the open bucket of one series
                    if (++series == SERIES) series = 0;
                    d.events++;
                    d.logRecords++;                         // the log keeps one record per event
                    d.logBytes += RECORD;
                    d.rawPoints++;                          // the broken variant keeps one point per event
                }
            }
            for (int k = 0; k < SERIES; k++) {              // one point per series per minute, whatever came in
                d.metricPoints++;
                d.valueSum += bucket[k];
                bucket[k] = 0;
            }
        }
        return d;
    }

    // the incident
    static final int[] BASE = {5, 5, 5, 10};                // own time at A, B, C, D (ms)
    static final int THRESHOLD = 100, EXTRA = 500, PER_MINUTE = 3_000, RUN_MINUTES = 30, SKEW = 2_000, WINDOW = 50, D_OFFSET = 15;

    static class Span {
        final long traceId, id, parent;
        final int service, self, total;
        Span(long traceId, long id, long parent, int service, int self, int total) {
            this.traceId = traceId; this.id = id; this.parent = parent; this.service = service; this.self = self; this.total = total;
        }
    }

    static int p99(int[] values) {
        int[] v = values.clone();
        Arrays.sort(v);
        int rank = (99 * v.length + 99) / 100;             // nearest rank, in integers: ceil(0.99 n)
        return v[rank - 1];
    }

    /** How many parent links lead from a span to the root of its trace. */
    static int depth(Span[] trace, Span s) {
        int d = 0;
        long p = s.parent;
        while (p != -1) {
            d++;
            Span next = null;
            for (Span t : trace) if (t.id == p) next = t;
            p = next.parent;
        }
        return d;
    }

    static int lowerBound(long[] a, long x) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] < x) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    public static void main(String[] args) {
        // a. sizes of a day
        int[] rates = {100, 2_000, 4_000};
        Day[] days = new Day[3];
        for (int i = 0; i < 3; i++) {
            days[i] = simulateDay(rates[i]);
            Day d = days[i];
            need(d.events == (long) rates[i] * 86_400 && d.logRecords == d.events, "rate " + rates[i] + ": events a day should be rate x 86,400");
            need(d.metricPoints == 72_000, "rate " + rates[i] + ": a metric store of 50 series should hold 72,000 points a day, but " + d.metricPoints);
            need(d.valueSum == d.events, "rate " + rates[i] + ": the points should add up to the events");
            need(d.logBytes == (long) rates[i] * 86_400 * 500, "rate " + rates[i] + ": log bytes should be rate x 500 x 86,400");
        }
        need(days[1].events == 172_800_000L && days[1].logBytes == 86_400_000_000L && Math.abs(days[1].logBytes / 1e9 - 86.4) < 1e-9, "2,000 requests of 500 bytes a second should make 86.4 GB a day (DR-135)");
        need(days[0].logBytes == 4_320_000_000L && days[2].logBytes == 172_800_000_000L, "100 and 4,000 requests a second should make 4.32 and 172.8 GB");
        need(days[2].logBytes == 2 * days[1].logBytes && days[2].metricPoints == days[1].metricPoints, "doubling the traffic should double the log and leave the metric unchanged");
        need(days[0].rawPoints != days[1].rawPoints && days[1].rawPoints != days[2].rawPoints && days[2].rawPoints == 345_600_000L, "a store that keeps a point per event should grow with the traffic, so 'independent of traffic' must fail for it");
        notes.append("a day at 100, 2,000 and 4,000 a second: metric points " + days[0].metricPoints + "/" + days[1].metricPoints + "/" + days[2].metricPoints + "; log " + String.format("%.2f", days[0].logBytes / 1e9) + "/" + String.format("%.1f", days[1].logBytes / 1e9) + "/" + String.format("%.1f", days[2].logBytes / 1e9) + " GB; a point per event " + days[0].rawPoints + "/" + days[1].rawPoints + "/" + days[2].rawPoints + "\n");

        // b. a user id in a label
        int users = 1_000_000;
        BitSet byRoute = new BitSet(5), byRouteAndUser = new BitSet(users);
        for (int u = 0; u < users; u++) {
            byRoute.set(u % 5);                              // label: route
            byRouteAndUser.set(u);                           // labels: route and user; a user is on one route, so each user is one label set
        }
        long seriesRoute = byRoute.cardinality(), seriesUser = byRouteAndUser.cardinality();
        need(seriesRoute == 5 && seriesRoute * MINUTES == 7_200, "five routes should be 5 series and 7,200 points a day");
        need(seriesUser == 1_000_000 && seriesUser * MINUTES == 1_440_000_000L, "a user id in the label should make a million series and 1,440,000,000 points a day");
        need(seriesUser / seriesRoute == 200_000, "the user id should multiply the series by 200,000");
        notes.append("label cardinality: " + seriesRoute + " series with the route, " + seriesUser + " with the user id added (" + (seriesUser * MINUTES) + " points a day)\n");

        // c, d. the incident
        SplittableRandom rnd = new SplittableRandom(20261222L);
        int total = PER_MINUTE * RUN_MINUTES;
        Span[][] spans = new Span[total][4];
        boolean[] slow = new boolean[total];
        int[][] minuteTotals = new int[RUN_MINUTES * 4][PER_MINUTE];   // [minute * 4 + service][request in the minute]
        long slowCount = 0;
        Set<Long> traceIds = new HashSet<>();
        for (int g = 0; g < total; g++) {
            int minute = g / PER_MINUTE;
            int[] self = new int[4];
            for (int i = 0; i < 4; i++) self[i] = BASE[i] + rnd.nextInt(5);
            if (minute >= 10 && minute < 20 && rnd.nextDouble() < 0.3) { self[3] += EXTRA; slow[g] = true; slowCount++; }
            int[] tot = new int[4];
            tot[3] = self[3];
            for (int i = 2; i >= 0; i--) tot[i] = self[i] + tot[i + 1];
            for (int i = 0; i < 4; i++) {
                spans[g][i] = new Span(g, 4L * g + i, i == 0 ? -1 : 4L * g + i - 1, i, self[i], tot[i]);
                minuteTotals[minute * 4 + i][g % PER_MINUTE] = tot[i];
            }
            traceIds.add((long) g);
        }
        // c. one trace per request, one span per hop
        need(traceIds.size() == total, "every request should have its own trace id");
        for (int g = 0; g < total; g++) {
            need(spans[g].length == 4, "a request through four services should have 4 spans");
            for (int i = 0; i < 4; i++) {
                need(spans[g][i].traceId == g, "every span of a request should carry its trace id");
                need(i == 0 ? spans[g][i].parent == -1 : spans[g][i].parent == spans[g][i - 1].id, "each span's parent should be the span of the hop before it");
            }
        }
        // d. what each signal says
        int maxNormal = 0, minNormal = Integer.MAX_VALUE, minSlow = Integer.MAX_VALUE, maxSlow = 0;
        for (int g = 0; g < total; g++) {
            int t = spans[g][0].total;
            if (slow[g]) { minSlow = Math.min(minSlow, t); maxSlow = Math.max(maxSlow, t); } else { minNormal = Math.min(minNormal, t); maxNormal = Math.max(maxNormal, t); }
        }
        need(minNormal >= 25 && maxNormal <= 41, "a normal request should total 25 to 41 ms at A, but the range is " + minNormal + " to " + maxNormal);
        need(minSlow >= 525 && maxSlow <= 541, "a slow request should total 525 to 541 ms at A, but the range is " + minSlow + " to " + maxSlow);
        for (int m = 0; m < RUN_MINUTES; m++) {
            boolean inWindow = m >= 10 && m < 20;
            int[] p = new int[4];
            int top = 0;
            for (int i = 0; i < 4; i++) {
                p[i] = p99(minuteTotals[m * 4 + i]);
                need((p[i] > THRESHOLD) == inWindow, "minute " + m + ", service " + i + ": the 99th percentile " + p[i] + " should be over " + THRESHOLD + " exactly in minutes 10 to 19");
                if (p[i] > p[top]) top = i;
            }
            need(p[0] >= p[3] + 15, "minute " + m + ": the 99th percentile at A should be at least D's plus 15");
            if (inWindow) need(top == 0, "minute " + m + ": the highest 99th percentile should be the front service A's, not the cause's");
        }
        long expectedSlow = 9_000;
        double sdSlow = Math.sqrt(30_000 * 0.3 * 0.7);
        need(Math.abs(slowCount - expectedSlow) <= 6 * sdSlow, "slow requests: " + slowCount + " should be within " + 6 * sdSlow + " of 9,000");
        int culpritD = 0, detected = 0;
        for (int g = 0; g < total; g++) {
            boolean over = spans[g][0].total > THRESHOLD;
            need(over == slow[g], "a request should be over 100 ms exactly when it is slow");
            if (!over) continue;
            detected++;
            int best = 0;
            for (int i = 1; i < 4; i++) if (spans[g][i].self > spans[g][best].self) best = i;
            if (best == 3) culpritD++;
        }
        need(detected == slowCount && culpritD == slowCount, "in every slow trace the largest own time should be D's, but " + culpritD + " of " + slowCount);
        // the log of D: one record per request, with the request id and a reason
        Map<Long, String> dLog = new HashMap<>();             // D's log: the request id written into each line, and the reason
        long[] dStamp = new long[total];                     // stamps of D's log lines on D's own clock, which is 2,000 ms behind
        for (int g = 0; g < total; g++) {
            dLog.put((long) g, slow[g] ? "pool exhausted" : "");
            dStamp[g] = (long) g * 20 + D_OFFSET - SKEW;
        }
        need(dLog.size() == total, "D should log one record per request");
        int foundById = 0, withReason = 0;
        for (int g = 0; g < total; g++) {
            String r = dLog.get(spans[g][3].traceId);          // the join: the trace id of D's span is the request id in D's log
            need(r != null, "every trace should find D's record by request id");
            if (!slow[g]) { need(r.isEmpty(), "a normal request should have no reason in D's log"); continue; }
            foundById++;
            if (r.equals("pool exhausted")) withReason++;
        }
        need(foundById == slowCount && withReason == slowCount, "joined by request id every slow trace should find its record with the reason");
        long correctByTime = 0, linesByTime = 0;
        for (int g = 0; g < total; g++) {
            if (!slow[g]) continue;
            long spanStamp = (long) g * 20 + D_OFFSET;       // the trace's stamp for D's span, on the tracing clock
            for (int j = lowerBound(dStamp, spanStamp - WINDOW); j < total && dStamp[j] <= spanStamp + WINDOW; j++) {
                linesByTime++;
                if (j == g) correctByTime++;
            }
        }
        need(correctByTime == 0, "joined by time within 50 ms with a 2,000 ms skew the right record should never be found, but " + correctByTime + " were");
        need(linesByTime > 0, "the join by time should still return lines (of other requests): the wrong answer looks like an answer");
        notes.append("incident: " + slowCount + " slow of 30,000 in minutes 10 to 19; every service's 99th percentile is over 100 ms in exactly those minutes, highest at A; the largest own time is D's in " + culpritD + " of " + detected + " slow traces; join by request id " + withReason + " of " + slowCount + " right, join by time " + correctByTime + " right (" + linesByTime + " lines returned)\n");

        // e. clock skew
        Span parentSpan = spans[7][0], childSpan = spans[7][1];   // in one trace, B's span is the child of A's
        need(childSpan.parent == parentSpan.id, "B's span should be the child of A's");
        int misordered = 0, tie = 0, right = 0, rightByParent = 0;
        for (int gap = 1; gap <= 4_000; gap++) {
            long stampX = 0, stampY = gap - SKEW;             // Y's clock is 2,000 ms behind
            if (stampY < stampX) misordered++; else if (stampY == stampX) tie++; else right++;
            if (depth(spans[7], childSpan) > depth(spans[7], parentSpan)) rightByParent++;   // the trace puts a child after its parent whatever the clocks say
        }
        need(misordered == 1_999 && tie == 1 && right == 2_000, "gaps 1 to 4,000 ms with a skew of 2,000 should give 1,999 misordered, 1 tie and 2,000 right, but " + misordered + ", " + tie + ", " + right);
        need(rightByParent == 4_000, "ordered by the parent link every pair should be right");
        notes.append("skew 2,000 ms, gaps 1 to 4,000 ms: " + misordered + " misordered by timestamp, " + tie + " tie, " + right + " right; by parent link " + rightByParent + " right\n");

        System.out.println("OK B-three-signals checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
