// V1 · 2026-12-22 08:13 CST
import java.util.*;

/**
 * Referee for B-stampede-guard: a hot entry is read 5,000 times a second and takes 0.2 s to rebuild; when it expires every caller
 * that finds nothing starts the same rebuild; the guard lets one caller rebuild.
 * The store is modelled as one that gives every running rebuild an equal share of its speed, and can run k rebuilds at full speed.
 * Worked out first (fluid form): with n(t) = 1 + 5,000 t rebuilds running, the oldest one progresses at min(1, k / n) work-seconds a
 * second and is done when 0.2 work-seconds are done. If k >= 1,001 that is at 0.2 s. Otherwise it is at T with
 * 1 + 5,000 T = k x e^((1,001 - k) / k), so T = (k x e^((1,001 - k) / k) - 1) / 5,000, and 1 + 5,000 T rebuilds have been started by then:
 * k = 500: 0.27 s and 1,362 rebuilds; 300: 0.62 s and 3,105; 200: 2.2 s and 10,980; 150: 8.7 s and 43,640; 100: 164 s and 820,000;
 * 50: about 1.8 million s (never). Checked here:
 *  1. callers that arrive during one rebuild: 5,000 x 0.2 = 1,000 (even spacing, and the mean of random arrivals);
 *  2. the unguarded storm, exactly (even spacing, a step at a time) against the formula, for each k above;
 *  3. single flight: one rebuild whatever k is, finished at 0.2 s, the 1,000 waiters wait 0.1 s on average and 0.2 s at most;
 *  4. the marker's time to live (rebuild times random with mean 0.2 s): a marker that expires before the holder is done lets a
 *     second caller start another rebuild, with chance e^(-ttl / 0.2) per rebuild; one that is never removed after a crash blocks
 *     the entry for ever, one with a time to live blocks it for that time.
 */
public class BkStampedeGuard {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-stampede-guard " + why);
            System.exit(1);
        }
    }

    static final double LAMBDA = 5000.0;    // reads a second of the hot entry
    static final double W = 0.2;            // seconds one rebuild needs when it has the store to itself

    /** Start of the j-th rebuild: the first caller at 0, then the callers that find nothing, evenly spaced and never exactly on 0.2 s. */
    static double start(long j) { return j == 0 ? 0.0 : (j - 0.5) / LAMBDA; }

    /** {time the first rebuild finishes, rebuilds started by then}; the time is infinite if it is not done by the horizon. */
    static double[] unguarded(double k, double horizon) {
        double progress = 0;
        for (long j = 0; ; j++) {
            double s = start(j), e = start(j + 1);
            if (s > horizon) return new double[]{Double.POSITIVE_INFINITY, j};
            double rate = Math.min(1.0, k / (double) (j + 1));      // j + 1 rebuilds run from s to e, sharing the store's speed
            if (progress + rate * (e - s) >= W) return new double[]{s + (W - progress) / rate, j + 1};
            progress += rate * (e - s);
        }
    }

    static double closedTime(double k) { return k >= 1 + LAMBDA * W ? W : (k * Math.exp((LAMBDA * W + 1 - k) / k) - 1) / LAMBDA; }

    public static void main(String[] args) {
        // 1. callers that arrive during one rebuild
        long evenly = 0;
        for (long j = 1; start(j) < W; j++) evenly++;
        need(evenly == 1000, "5,000 a second for 0.2 s should bring 1,000 more callers, but " + evenly);
        Random rnd = new Random(31415L);
        int windows = 4000;
        double sum = 0;
        for (int w = 0; w < windows; w++) {                     // random arrivals: exponential gaps at 5,000 a second
            double t = 0;
            int c = 0;
            while (true) { t += -Math.log(1.0 - rnd.nextDouble()) / LAMBDA; if (t >= W) break; c++; }
            sum += c;
        }
        double mean = sum / windows, sdMean = Math.sqrt(LAMBDA * W) / Math.sqrt(windows);
        need(Math.abs(mean - 1000) <= 6 * sdMean, "random arrivals: the mean number in a 0.2 s window should be 1,000, but " + mean);
        notes.append(String.format("callers arriving during one rebuild: %d evenly spaced, mean %.1f with random arrivals\n", evenly, mean));

        // 2. the unguarded storm
        double[] ks = {2000, 1001, 500, 300, 200, 150, 100};
        double[] expectedT = {0.2, 0.2, 0.2722, 0.6208, 2.196, 8.73, 164.0};
        double[] expectedStarted = {1001, 1001, 1362, 3105, 10980, 43640, 820000};
        StringBuilder st = new StringBuilder();
        for (int i = 0; i < ks.length; i++) {
            double[] r = unguarded(ks[i], 1e4);
            double closed = closedTime(ks[i]);
            need(Math.abs(closed - expectedT[i]) <= 0.005 * expectedT[i] + 1e-9, "worked out: k = " + ks[i] + " gives T = " + expectedT[i] + ", but the formula gives " + closed);
            need(Math.abs(1 + LAMBDA * closed - expectedStarted[i]) <= 0.005 * expectedStarted[i] + 1, "worked out: k = " + ks[i] + " starts " + expectedStarted[i] + " rebuilds");
            need(Math.abs(r[0] - closed) <= 0.02 * closed, "k = " + ks[i] + ": the first rebuild should finish at " + closed + " s, but the run says " + r[0]);
            need(Math.abs(r[1] - (1 + LAMBDA * closed)) <= 0.02 * (1 + LAMBDA * closed) + 1, "k = " + ks[i] + ": " + (1 + LAMBDA * closed) + " rebuilds should be started, but " + r[1]);
            st.append(String.format(" k=%d: %.3f s, %d rebuilds;", (int) ks[i], r[0], (long) r[1]));
        }
        double[] fifty = unguarded(50, 60.0);
        need(Double.isInfinite(fifty[0]) && closedTime(50) > 1.0e6, "k = 50: the first rebuild is not done after 60 s, and the formula says about 1.8 million s");
        need(unguarded(300, 1e4)[0] < unguarded(200, 1e4)[0] && unguarded(200, 1e4)[0] < unguarded(100, 1e4)[0], "the smaller the store the longer the first rebuild takes");
        notes.append("unguarded: first rebuild done at, and rebuilds started by then (store runs k at full speed):" + st + String.format(" k=50: not done at 60 s (formula %.2e s)\n", closedTime(50)));

        // 3. single flight: one rebuild runs, the others wait for it; the work the store is left with is that of one rebuild, not of all those started
        double[] work = new double[ks.length];
        for (int i = 0; i < ks.length; i++) work[i] = unguarded(ks[i], 1e4)[1] * W / ks[i];     // seconds of the whole store's speed needed to finish every started rebuild
        need(work[3] > 2.0 && work[4] > 10.0 && work[6] > 1600.0 && work[0] < 0.11, "the store's busy time in all, from the expiry: k = 300 over 2 s, 200 over 10 s, 100 over 1,600 s, 2,000 about 0.1 s, but " + Arrays.toString(work));
        need(Math.abs(W / ks[0] - 0.0001) < 1e-12, "one guarded rebuild is 0.2 work-seconds, 0.0001 s of a store that runs 2,000 at full speed");
        double waitSum = 0, waitMax = 0;
        long waiters = 0;
        for (long j = 1; start(j) < W; j++) { double wait = W - start(j); waitSum += wait; waitMax = Math.max(waitMax, wait); waiters++; }
        need(waiters == 1000 && Math.abs(waitSum / waiters - 0.1) < 0.001 && waitMax <= W, "the 1,000 waiters wait 0.1 s on average and at most 0.2 s, but " + waitSum / waiters + " and " + waitMax);
        notes.append(String.format("single flight: 1 rebuild, done at 0.2 s for any store; %d waiters, mean wait %.3f s, longest %.4f s\n", waiters, waitSum / waiters, waitMax));

        // 4. the marker's time to live (rebuild times exponential with mean 0.2 s)
        Random r2 = new Random(27182L);
        int rebuilds = 2_000_000;
        double[] ttls = {0.2, 0.5, 1.0, 2.0};
        long[] over = new long[ttls.length];
        for (int i = 0; i < rebuilds; i++) {
            double d = -Math.log(1.0 - r2.nextDouble()) * W;
            for (int t = 0; t < ttls.length; t++) if (d > ttls[t]) over[t]++;
        }
        StringBuilder tt = new StringBuilder();
        for (int t = 0; t < ttls.length; t++) {
            double p = Math.exp(-ttls[t] / W), got = over[t] / (double) rebuilds;
            double sd = Math.sqrt(p * (1 - p) / rebuilds);
            need(Math.abs(got - p) <= 6 * sd, "marker time to live " + ttls[t] + " s: " + p + " of rebuilds should outlast it, but " + got);
            tt.append(String.format(" ttl %.1f s: %.4f (formula %.4f);", ttls[t], got, p));
        }
        need(Math.exp(-0.2 / W) > 0.36 && Math.exp(-2.0 / W) < 0.0001, "worked out: a marker of 0.2 s outlasted by 37 percent, of 2 s by 1 in 22,000");
        StringBuilder crash = new StringBuilder();
        for (double ttl : new double[]{0.5, 2.0}) {             // the holder takes the marker at 0 and crashes: the first caller after the marker has expired takes it and rebuilds in 0.2 s
            double back = Double.POSITIVE_INFINITY;
            for (long j = 1; start(j) < 100.0; j++) if (start(j) >= ttl) { back = start(j) + W; break; }
            need(Math.abs(back - (ttl + W)) < 0.001, "a crashed holder blocks the entry for the time to live: back at " + (ttl + W) + " s, but " + back);
            crash.append(String.format(" ttl %.1f s: entry back at %.4f s;", ttl, back));
        }
        notes.append("share of rebuilds that outlast the marker's time to live:" + tt + " after a crash of the holder:" + crash + " with no time to live nobody takes the marker again\n");
        notes.append("store busy time to finish every started rebuild (seconds of the whole store):" + Arrays.toString(work) + "\n");

        System.out.println("OK B-stampede-guard checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
