// V1 · 2026-12-22 07:12 CST
import java.util.*;

/**
 * Referee for B-global-routing: users go to the nearest healthy Region, a health check drops a Region after k failures
 * in a row, a DNS answer lives in caches for its TTL, and a front door with fixed addresses does not wait for caches.
 * Time is in milliseconds, and the sweeps visit every millisecond of the check period, so nothing is sampled except the
 * users on the sphere (seeded).
 * Checked here:
 *  1. the pressure paragraph and DR-114: round trip = 2 x distance / 200,000 km/s, so 16,000 km is 0.16 s, 1,000 km is
 *     10 ms and three round trips over 16,000 km are 0.48 s, about half a second;
 *  2. detection: the check at time 0 passed, the Region fails at any millisecond of the next period, and it is dropped
 *     at the third failed check in a row, 10 s apart: 20 s to just under 30 s later, mean 25 s, so 30 s is the worst case;
 *  3. time to move behind DNS = detection + the rest of the life of the cached answer (0 up to a full TTL of 60 s, in
 *     steps of 100 ms): 20 s to just under 90 s, mean 55 s, so the 90 s of DR-155 is a worst case;
 *  4. behind a front door with fixed addresses the time to move is the detection alone, the same for every TTL; behind
 *     DNS it grows with the TTL (mean + TTL / 2);
 *  5. headroom: with N Regions each at utilisation u, the others carry u x N / (N - 1) after one fails, which fits
 *     exactly when u <= (N - 1) / N: 50 percent for two Regions (60 percent each would face 120), 66 for three, 75 for four;
 *  6. five invented Regions on a sphere and seeded users: the Region chosen is the nearest healthy one for every set of
 *     healthy Regions, a failure never makes the round trip shorter, more Regions never raise the worst round trip, and
 *     about one user in ten is 16,000 km or more from a single Region (so the page's example is an ordinary user);
 *  7. a health check on a shared dependency that is down fails in every Region at once: no Region is left healthy.
 */
public class BkGlobalRouting {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-global-routing " + why);
            System.exit(1);
        }
    }

    static final double EARTH = 6371.0, FIBRE = 200_000.0;       // km, km per second

    static double roundTrip(double km) { return 2 * km / FIBRE; }

    static double[] unit(double latDeg, double lonDeg) {
        double la = Math.toRadians(latDeg), lo = Math.toRadians(lonDeg);
        return new double[]{Math.cos(la) * Math.cos(lo), Math.cos(la) * Math.sin(lo), Math.sin(la)};
    }

    static double distance(double[] a, double[] b) {
        double dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
        return EARTH * Math.acos(Math.max(-1, Math.min(1, dot)));
    }

    /** Milliseconds from a failure at time f until the Region is dropped after k failed checks in a row; the check at time 0 passed. */
    static long dropDelay(long f, long interval, int k) {
        long firstFailed = ((f + interval - 1) / interval) * interval;   // the first check at or after the failure
        return firstFailed + (k - 1) * interval - f;
    }

    /** The nearest Region whose bit is set in the mask of healthy Regions, or -1 if none is healthy. */
    static int nearestHealthy(double[] distances, int mask) {
        int pick = -1;
        for (int r = 0; r < distances.length; r++)
            if ((mask >> r & 1) != 0 && (pick < 0 || distances[r] < distances[pick])) pick = r;
        return pick;
    }

    public static void main(String[] args) {
        // 1. round trips
        need(Math.abs(roundTrip(16_000) - 0.16) < 1e-12, "DR-114: 16,000 km should be 0.16 s");
        need(Math.abs(roundTrip(1_000) - 0.010) < 1e-12, "1,000 km should be 10 ms");
        need(Math.abs(3 * roundTrip(16_000) - 0.48) < 1e-12, "three round trips over 16,000 km should be 0.48 s, about half a second");

        // 2. detection
        final long interval = 10_000;
        final int k = 3;
        long dMin = Long.MAX_VALUE, dMax = 0, dSum = 0;
        for (long f = 1; f <= interval; f++) {
            long d = dropDelay(f, interval, k);
            dMin = Math.min(dMin, d); dMax = Math.max(dMax, d); dSum += d;
        }
        need(dMin == (k - 1) * interval, "the shortest detection should be (k - 1) x interval = 20,000 ms, but was " + dMin);
        need(dMax == k * interval - 1, "the longest detection should be just under k x interval = 30,000 ms, but was " + dMax);
        double dMean = (double) dSum / interval;
        need(Math.abs(dMean - 25_000) < 1, "the mean detection should be 25 s within a millisecond, but was " + dMean);
        notes.append("detection: " + dMin + " to " + dMax + " ms after the failure, mean " + dMean + " ms (30 s is the worst case)\n");

        // 3. time to move behind DNS
        final long ttl = 60_000, step = 100;
        long mMin = Long.MAX_VALUE, mMax = 0, mSum = 0, mCount = 0;
        for (long f = 1; f <= interval; f++) {
            long d = dropDelay(f, interval, k);
            for (long u = 0; u < ttl; u += step) {                 // how much of the cached answer's life is left when the answer changes
                long total = d + u;
                mMin = Math.min(mMin, total); mMax = Math.max(mMax, total); mSum += total; mCount++;
            }
        }
        need(mCount == interval * (ttl / step), "the sweep should visit " + interval * (ttl / step) + " cases");
        need(mMin == (k - 1) * interval, "the shortest time to move should be 20 s, but was " + mMin + " ms");
        need(mMax == k * interval - 1 + ttl - step, "the longest time to move should be just under 90 s (" + (k * interval - 1 + ttl - step) + " ms), but was " + mMax);
        need(mMax < k * interval + ttl, "90 s is only approached, never reached");
        double mMean = (double) mSum / mCount;
        need(Math.abs(mMean - 55_000) <= 60, "the mean time to move should be 55 s within one sweep step, but was " + mMean + " ms");
        notes.append("behind DNS (TTL 60 s): time to move " + mMin + " to " + mMax + " ms, mean " + String.format("%.1f", mMean) + " ms; 3 x 10 s + 60 s = 90 s is the worst case\n");

        // 4. front door against DNS, for several TTLs
        for (long t : new long[]{0, 10_000, 60_000, 300_000}) {
            long dnsSum = 0, frontSum = 0, count = 0, dnsMax = 0, frontMax = 0;
            for (long f = 1; f <= interval; f++) {
                long d = dropDelay(f, interval, k);
                for (long u = 0; u < Math.max(t, 1); u += step) {          // u = what is left of a cached answer's life; a front door has no such wait
                    long behindDns = d + u, behindFront = d;
                    dnsSum += behindDns; frontSum += behindFront; count++;
                    dnsMax = Math.max(dnsMax, behindDns); frontMax = Math.max(frontMax, behindFront);
                }
            }
            double dnsMean = (double) dnsSum / count, frontMean = (double) frontSum / count;
            need(frontMax == k * interval - 1 && Math.abs(frontMean - dMean) < 1e-6, "TTL " + t + " ms: behind a front door the time to move should be the detection alone, but the longest was " + frontMax + " and the mean " + frontMean);
            need(dnsMax == k * interval - 1 + (t == 0 ? 0 : t - step), "TTL " + t + " ms: the longest time to move behind DNS should be the longest detection plus the TTL (less one step), but was " + dnsMax);
            need(Math.abs(dnsMean - frontMean - (t == 0 ? 0 : (t - step) / 2.0)) < 1e-6, "TTL " + t + " ms: the mean wait for caches should be half a TTL (less half a step), but was " + (dnsMean - frontMean));
        }

        // 5. headroom
        for (int n = 2; n <= 4; n++) {
            int largest = 0;
            for (int u = 1; u <= 100; u++) if ((long) u * n <= 100L * (n - 1)) largest = u;       // others carry u x n / (n - 1), which must be at most 100
            need(largest == 100 * (n - 1) / n, n + " Regions: the largest utilisation that survives a failure should be " + 100 * (n - 1) / n + ", but was " + largest);
            notes.append(n + " Regions: each may run at up to " + largest + " percent\n");
        }
        need(60 * 2 == 120 && 60 * 2 > 100, "two Regions at 60 percent each face 120 percent after one fails");

        // 6. five invented Regions on a sphere and seeded users
        double[][] latLon = {{40, -100}, {50, 10}, {20, 80}, {-25, 135}, {-30, -55}};
        double[][] region = new double[5][];
        for (int i = 0; i < 5; i++) region[i] = unit(latLon[i][0], latLon[i][1]);
        Random rnd = new Random(1594L);
        final int users = 20_000;
        double[][] dist = new double[users][5];
        long beyond16000 = 0;
        for (int u = 0; u < users; u++) {
            double[] p = unit(Math.toDegrees(Math.asin(2 * rnd.nextDouble() - 1)), 360 * rnd.nextDouble() - 180);   // uniform on the sphere
            for (int r = 0; r < 5; r++) dist[u][r] = distance(p, region[r]);
            if (dist[u][0] >= 16_000) beyond16000++;
        }
        double theta = 16_000 / EARTH, share = (1 + Math.cos(theta)) / 2;     // the part of a sphere farther than 16,000 km from a point, worked out before the run
        double meanBeyond = users * share, sdBeyond = Math.sqrt(users * share * (1 - share));
        need(Math.abs(beyond16000 - meanBeyond) <= 6 * sdBeyond, "users 16,000 km or more from a single Region: " + beyond16000 + " should be near " + meanBeyond);
        double[] worst = new double[6];
        for (int u = 0; u < users; u++) {
            double[] best = new double[32];
            for (int mask = 1; mask < 32; mask++) {
                int pick = nearestHealthy(dist[u], mask);
                List<Integer> byDistance = new ArrayList<>(List.of(0, 1, 2, 3, 4));
                final int user = u;
                byDistance.sort(Comparator.comparingDouble(r -> dist[user][r]));
                int first = -1;
                for (int r : byDistance) if ((mask >> r & 1) != 0) { first = r; break; }
                need(first == pick, "the nearest healthy Region should be the first healthy one in order of distance");
                best[mask] = roundTrip(dist[u][pick]);
            }
            for (int mask = 1; mask < 32; mask++)
                for (int r = 0; r < 5; r++)
                    if ((mask >> r & 1) != 0 && (mask & ~(1 << r)) != 0)
                        need(best[mask & ~(1 << r)] >= best[mask] - 1e-12, "a failure should never make the round trip shorter");
            for (int count = 1; count <= 5; count++) worst[count] = Math.max(worst[count], best[(1 << count) - 1]);
        }
        for (int count = 2; count <= 5; count++) need(worst[count] <= worst[count - 1] + 1e-12, "more Regions should never raise the worst round trip");
        need(worst[1] <= roundTrip(Math.PI * EARTH) + 1e-12 && worst[1] > 0.15, "with one Region the worst user should be near the far side of the Earth (up to 0.2 s), but the worst was " + worst[1]);
        notes.append("worst round trip with 1, 2, 3, 4, 5 Regions: " + String.format("%.3f %.3f %.3f %.3f %.3f", worst[1], worst[2], worst[3], worst[4], worst[5]) + " s; users 16,000 km or more from one Region: " + beyond16000 + " of " + users + "\n");

        // 7. a shared dependency that is down fails the deep check in every Region at once
        for (boolean dependencyUp : new boolean[]{true, false}) {
            int deep = 0, shallow = 0;                                     // a deep check asks the application and the dependency, a shallow one the application only
            for (int r = 0; r < 5; r++) {
                boolean applicationOk = true;
                if (applicationOk && dependencyUp) deep |= 1 << r;
                if (applicationOk) shallow |= 1 << r;
            }
            int noAnswer = 0, answered = 0;
            for (int u = 0; u < users; u++) {
                if (nearestHealthy(dist[u], deep) < 0) noAnswer++;
                if (nearestHealthy(dist[u], shallow) >= 0) answered++;
            }
            need(answered == users, "a shallow check should leave every user an answer");
            need(noAnswer == (dependencyUp ? 0 : users), "with the shared dependency " + (dependencyUp ? "up" : "down") + " the deep check should leave " + (dependencyUp ? 0 : users) + " users without a Region, but left " + noAnswer);
        }

        System.out.println("OK B-global-routing checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
