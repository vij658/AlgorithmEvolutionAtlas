// V1 · 2026-12-22 13:22 CST
import java.util.*;

/**
 * Referee for B-session-state. The page: the browser holds only a session id; a shared store maps the id to the session data with an expiry equal to the
 * idle timeout T = 30 minutes; every request starts with one lookup; 2,000,000 sessions x 2 KB = 4 GB; 20,000 requests a second are 20,000 lookups a second.
 * The sentence added to the page: an idle timeout means each request also renews the expiry, one more write; renewing only when the last renewal is more
 * than D = 5 minutes old cuts the renewals to one request in four, 5,000 a second, and a session can end up to D early, never late.
 * Model. Every stored session is equally busy: 20,000 / 2,000,000 = 0.01 requests a second, one request per 100 s on average, as a Poisson stream
 * (lambda = 0.01). The store keeps for each session the time r of its last renewal and drops the session at r + T. Rule A renews on every request, so a
 * session lives T after its last request. Rule B renews (r = t) at a request at time t only when t - r >= D. A request on a dropped session (t - r >= T)
 * is refused and the user signs in again (a new session, r = t).
 *
 * Worked out by hand before any run:
 *  1. Rule B renews at the first request at or after r + D. A Poisson stream has no memory, so the wait from r + D to that request is 1 / lambda = 100 s on
 *     average. Renewals come every D + 1 / lambda seconds and requests every 1 / lambda, so renewals per request = (1 / lambda) / (D + 1 / lambda) = 1 / (1 + lambda D).
 *     D = 30: 1 / 1.3 = 0.769231; D = 60: 1 / 1.6 = 0.625; D = 300: 1 / 4 = 0.25; D = 600: 1 / 7 = 0.142857. At 20,000 requests a second, D = 300 gives 5,000 renewals
 *     a second and 25,000 store operations a second (20,000 lookups and 5,000 renewals), against 40,000 when every request renews.
 *  2. Timing. The last renewal r is not after the last request p, and p - r < D when p did not renew (p = r when it did). The store drops the session at r + T, so
 *     a session outlives its last request by more than T - D and at most T: never late, early by less than D. A gap g between two requests can end a live
 *     session wrongly only when T - (p - r) <= g < T, so only for g >= T - D + 1 in whole seconds.
 *  3. Exhaustive, in whole seconds: request 1 at 0 (sign in), request 2 after g1 in 1..T-1, request 3 after g2 in 1..2T. Request 2 is alive under both rules. B renews
 *     at request 2 when g1 >= D, and then request 3 is judged like rule A. When g1 < D (D - 1 values) B kept r = 0, so request 3 is refused when g1 + g2 >= T although
 *     g2 < T exactly when T - g1 <= g2 <= T - 1: g1 values. Wrongly refused = 1 + 2 + ... + (D - 1) = D(D - 1) / 2. T = 12, D = 4: 6; T = 30, D = 7: 21;
 *     T = 1,800, D = 300: 44,850 of 1,799 x 3,600 = 6,476,400 schedules; D = 1: 0; D = T: T(T - 1) / 2 (the session then ends T after sign-in whatever the user does,
 *     an absolute timeout). The smallest g2 wrongly refused is T - D + 1 and the largest T - 1. Rule B never accepts what rule A refuses.
 *  4. A refusal under either rule needs a gap of at least T - D, which has chance e^(-lambda (T - D)) for a Poisson stream: 3.06e-7 for D = 300 (e^-15). So 10,000,000
 *     requests give fewer than 3 refusals on average; the run keeps the count below mean + 6 sd + 10.
 * Checked here: the three groups of figures above, and a mix of gaps (half exponential with mean 100 s, 30 percent uniform on 0..2T, 20 percent in a band
 * around T) in which no refusal falls outside the window of item 2 and none is late.
 */
public class BkSessionState {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-session-state " + why);
            System.exit(1);
        }
    }

    /** One session in the store: the time of its last renewal, and what happened to its requests. */
    static final class Session {
        double r;
        long alive, renewals, refusals;

        Session(double signIn) { r = signIn; }

        /** One request at time t under rule B with renewal gap d and timeout T: true if the session was still there. */
        boolean request(double t, double d, double timeout) {
            if (t - r >= timeout) { refusals++; r = t; return false; }   // dropped: the user signs in again
            alive++;
            if (t - r >= d) { r = t; renewals++; }
            return true;
        }
    }

    /** {schedules, wrongly refused, wrongly accepted, smallest g2 wrongly refused, largest, bad starts}. */
    static long[] exhaustive(int T, int D) {
        long total = 0, early = 0, late = 0, bad = 0;
        long min = Long.MAX_VALUE, max = 0;
        for (int g1 = 1; g1 < T; g1++) {
            for (int g2 = 1; g2 <= 2 * T; g2++) {
                Session s = new Session(0);
                if (!s.request(g1, D, T)) bad++;
                boolean b = s.request(g1 + g2, D, T);
                boolean a = g2 < T;
                total++;
                if (a && !b) { early++; min = Math.min(min, g2); max = Math.max(max, g2); }
                if (!a && b) late++;
            }
        }
        return new long[]{total, early, late, min, max, bad};
    }

    /** {requests on live sessions, renewals, refusals} for a Poisson stream per session. */
    static long[] poisson(long seed, double lambda, double d, double timeout, int sessions, double horizon) {
        Random rnd = new Random(seed);
        long alive = 0, renewals = 0, refusals = 0;
        for (int i = 0; i < sessions; i++) {
            Session s = new Session(0);
            double t = 0;
            while (true) {
                t += -Math.log(1 - rnd.nextDouble()) / lambda;
                if (t > horizon) break;
                s.request(t, d, timeout);
            }
            alive += s.alive;
            renewals += s.renewals;
            refusals += s.refusals;
        }
        return new long[]{alive, renewals, refusals};
    }

    /** {accepted although the gap was T or more, refused outside the window of item 2, wrongly refused}. */
    static long[] mixed(long seed, int n, double d, int T) {
        Random rnd = new Random(seed);
        Session s = new Session(0);
        double t = 0;
        long late = 0, outside = 0, early = 0;
        for (int i = 0; i < n; i++) {
            double u = rnd.nextDouble(), g;
            if (u < 0.5) g = -Math.log(1 - rnd.nextDouble()) * 100;
            else if (u < 0.8) g = rnd.nextDouble() * 2 * T;
            else g = T - 400 + rnd.nextDouble() * 500;
            t += g;
            boolean a = g < T;
            boolean b = s.request(t, d, T);
            if (!a && b) late++;
            if (a && !b) { early++; if (g <= T - d) outside++; }
        }
        return new long[]{late, outside, early};
    }

    public static void main(String[] args) {
        // Page figures.
        need(2_000_000L * 2_000L == 4_000_000_000L, "2,000,000 sessions x 2 KB is 4 GB");
        double lambda = 20_000.0 / 2_000_000.0;
        need(Math.abs(lambda - 0.01) < 1e-12, "20,000 requests a second over 2,000,000 sessions is 0.01 a second each");
        need(Math.abs(1 / lambda - 100) < 1e-9, "one request per session every 100 s");

        // Item 1: renewals per request, by the formula and by seeded simulation (2,000 sessions x 500,000 s = about 10,000,000 requests each).
        double[] dgap = {30, 60, 300, 600};
        double[] hand = {0.769231, 0.625, 0.25, 0.142857};
        for (int i = 0; i < dgap.length; i++) {
            double formula = 1 / (1 + lambda * dgap[i]);
            need(Math.abs(formula - hand[i]) < 1e-6, "formula for D = " + dgap[i] + " differs from the hand value");
            long[] r = poisson(20261222L + i, lambda, dgap[i], 1800, 2_000, 500_000);
            double ratio = (double) r[1] / r[0];
            need(Math.abs(ratio - hand[i]) < 0.002, "renewals per request for D = " + dgap[i] + " measured " + ratio + ", hand " + hand[i]);
            double n = r[0] + r[2], mean = n * Math.exp(-lambda * (1800 - dgap[i]));
            need(r[2] <= mean + 6 * Math.sqrt(mean) + 10, "refusals for D = " + dgap[i] + ": " + r[2] + " of " + (long) n + ", bound " + (mean + 6 * Math.sqrt(mean) + 10));
            notes.append(String.format("D = %.0f: renewals per request %.4f (hand %.6f), refusals %d of %d requests%n", dgap[i], ratio, hand[i], r[2], (long) n));
        }
        need(Math.round(20_000 * hand[2]) == 5_000, "D = 300 gives 5,000 renewals a second");
        need(20_000 + Math.round(20_000 * hand[2]) == 25_000, "25,000 store operations a second");
        need(20_000 + 20_000 == 40_000, "40,000 when every request renews");
        need(Math.abs(Math.exp(-15) - 3.06e-7) < 1e-9, "e^-15 is 3.06e-7");

        // Items 2 and 3: every schedule of three requests, in whole seconds.
        int[][] sets = {{12, 4}, {30, 7}, {1800, 300}, {12, 1}, {12, 12}};
        long[] handEarly = {6, 21, 44_850, 0, 66};
        long[] handTotal = {11L * 24, 29L * 60, 1_799L * 3_600, 11L * 24, 11L * 24};
        for (int i = 0; i < sets.length; i++) {
            int T = sets[i][0], D = sets[i][1];
            long[] e = exhaustive(T, D);
            need(e[5] == 0, "request 2 refused somewhere for T = " + T + ", D = " + D);
            need(e[0] == handTotal[i], "schedules for T = " + T + ", D = " + D + ": " + e[0] + ", hand " + handTotal[i]);
            need(e[1] == handEarly[i], "wrongly refused for T = " + T + ", D = " + D + ": " + e[1] + ", hand " + handEarly[i]);
            need(e[2] == 0, "rule B accepted what rule A refused for T = " + T + ", D = " + D);
            if (handEarly[i] > 0) need(e[3] == T - D + 1 && e[4] == T - 1, "window of wrong refusals for T = " + T + ", D = " + D + ": " + e[3] + " to " + e[4]);
            notes.append(String.format("T = %d, D = %d: %d of %d schedules wrongly refused, hand D(D-1)/2 = %d%n", T, D, e[1], e[0], (long) D * (D - 1) / 2));
        }

        // A mix of gaps, two renewal gaps: never late, never outside the window, and the test does see wrong refusals.
        double[] mixD = {300, 600};
        for (int i = 0; i < mixD.length; i++) {
            long[] m = mixed(7_000L + i, 2_000_000, mixD[i], 1800);
            need(m[0] == 0, "late acceptances for D = " + mixD[i] + ": " + m[0]);
            need(m[1] == 0, "refusals outside the window for D = " + mixD[i] + ": " + m[1]);
            need(m[2] > 0, "no wrong refusal seen for D = " + mixD[i] + ", so the test could not fail");
            notes.append(String.format("mix, D = %.0f: wrong refusals %d of 2,000,000 requests%n", mixD[i], m[2]));
        }

        System.out.println("OK B-session-state checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
