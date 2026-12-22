// V1 · 2026-12-22 07:07 CST
import java.util.*;

/**
 * Referee for B-lease-fencing: a lease lets one holder act for a limited time, and a token that rises with every new
 * lease lets the store refuse a holder that does not know its lease has ended.
 * Time is counted in ticks of 100 ms, never slept. Everything below is enumerated or seeded.
 * Checked here:
 *  1. the page's scene: the old leader A holds token 41 on a lease of 10 s, checks its lease at a tick c, pauses p ticks
 *     and then writes; the new leader B is granted 42 when the lease ends (after a gap g) and its first write reaches
 *     the store d ticks later. Over every c, p from 0 to 30 s, g and d: a store that looks at tokens never lets A's
 *     write land after B's (0 stale writes accepted) and the value left is always B's; a store that does not look
 *     keeps A's value in exactly the cases where A's write arrives last, counted by a closed form. The check A made
 *     passes in all those cases, so the check cannot be what stops it;
 *  2. DR-158: a pause of 15 s on a lease of 10 s wakes the leader 5 s past it; its write is refused exactly when B's
 *     first write got there within those 5 s, and a write that is accepted lands before B's first write;
 *  3. all 720 arrival orders of three writes of A (41) and three of B (42): accepted tokens never go down, B's writes
 *     are never refused, the value left is B's; the store that does not look keeps A's in 360 of 720 orders;
 *  4. tokens from a counter moved by a conditional write: of three racing candidates exactly one wins each time, and
 *     the winners hold 41, 42, 43 ... without a gap or a repeat;
 *  5. tokens made from a clock: B's token is not above A's exactly when A's clock is ahead of B's by at least the
 *     real time between the two grants, counted over a grid of offsets (a counter is never wrong);
 *  6. drift: with clocks off by up to a fraction rho, a lease with no margin overlaps the next holder by
 *     T x 2 rho / (1 - rho squared) in the worst case, the margin T (1 + rho) / (1 - rho) removes the overlap and is the
 *     smallest that does, and failover then takes T / (1 - rho) to T (1 + rho) / (1 - rho) squared real seconds;
 *  7. the cost: with renewal every third of a lease, a dead leader is replaced after between two thirds of the lease
 *     and the whole lease (mean 5/6), and a live leader that stalls is replaced by mistake with a share that matches
 *     the stall distribution and falls as the lease grows (stalls drawn from a heavy-tailed distribution, seeded).
 */
public class BkLeaseFencing {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-lease-fencing " + why);
            System.exit(1);
        }
    }

    /** The store keeps one value and the highest token it has accepted; the policy says whether it looks at tokens. */
    static class Store {
        final boolean looksAtTokens;
        long highest = 0, lastToken = 0;
        Store(boolean looksAtTokens) { this.looksAtTokens = looksAtTokens; }

        boolean write(long token) {
            if (looksAtTokens && token < highest) return false;
            highest = Math.max(highest, token);
            lastToken = token;
            return true;
        }
    }

    /**
     * One scene. A (token 41) checks its lease at tick c, pauses p ticks and writes at tick c + p; B (token 42) is
     * granted at tick lease + g and its first write reaches the store at tick lease + g + d. A tie goes to A.
     * Returns {A's write accepted, A's write landed after B's first, the token of the value left in the store}.
     */
    static long[] scene(boolean looksAtTokens, int lease, int c, int p, int g, int d) {
        long arrivalB = lease + g + d, arrivalA = c + p;
        Store s = new Store(looksAtTokens);
        boolean accepted;
        if (arrivalA <= arrivalB) { accepted = s.write(41); s.write(42); }
        else { s.write(42); accepted = s.write(41); }
        return new long[]{accepted ? 1 : 0, arrivalA > arrivalB ? 1 : 0, s.lastToken};
    }

    static void permute(int[] a, int k, List<int[]> out) {
        if (k == a.length) { out.add(a.clone()); return; }
        for (int i = k; i < a.length; i++) {
            int t = a[k]; a[k] = a[i]; a[i] = t;
            permute(a, k + 1, out);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
    }

    public static void main(String[] args) {
        // 1. the page's scene, every pause
        final int lease = 100;
        long cases = 0, staleWith = 0, staleWithout = 0, leftAWith = 0, leftAWithout = 0, expectedLeftA = 0, passedCheckLateWrite = 0;
        for (int g : new int[]{0, 10, 30, 50}) {
            for (int d : new int[]{5, 20}) {
                long arrivalB = lease + g + d;
                for (int c = 0; c < lease; c++) {
                    for (int p = 0; p <= 300; p++) {
                        cases++;
                        long[] with = scene(true, lease, c, p, g, d), without = scene(false, lease, c, p, g, d);
                        if (with[0] == 1 && with[1] == 1) staleWith++;
                        if (without[0] == 1 && without[1] == 1) staleWithout++;
                        if (with[2] == 41) leftAWith++;
                        if (without[2] == 41) leftAWithout++;
                        if (c + p >= lease) passedCheckLateWrite++;
                    }
                }
                expectedLeftA += 100L * (300 - arrivalB) + 4950;     // for each c the p above arrivalB - c, up to 300
            }
        }
        need(cases == 4L * 2 * 100 * 301, "the scene should cover 240,800 cases, but covered " + cases);
        need(staleWith == 0, "with tokens " + staleWith + " stale writes of the old leader landed after the new leader's");
        need(leftAWith == 0, "with tokens the value left in the store should always be the new leader's, but A's was left " + leftAWith + " times");
        need(staleWithout == expectedLeftA && leftAWithout == expectedLeftA && expectedLeftA > 0,
                "without tokens A's value should be left in " + expectedLeftA + " cases (the write arrives last), but was " + leftAWithout + " (stale accepted " + staleWithout + ")");
        need(passedCheckLateWrite > 0, "some writes should come after the lease ended although the check before the pause passed");
        notes.append("scene: " + cases + " cases; stale writes accepted with tokens " + staleWith + ", without tokens " + staleWithout + " (the old leader's value left in " + leftAWithout + ")\n");

        // 2. DR-158
        final int pause = 150;                                     // 15 s
        need(pause - lease == 50, "DR-158: 15 s on a lease of 10 s is 5 s = 50 ticks past it");
        for (int g : new int[]{0, 10, 30, 50}) {
            for (int d : new int[]{5, 20}) {
                long[] with = scene(true, lease, 0, pause, g, d);
                boolean newLeaderFirst = g + d < pause - lease;
                need((with[0] == 0) == newLeaderFirst, "waking 5 s past the lease the write should be refused exactly when the new leader's first write is in within those 5 s (g + d = " + (g + d) + " ticks)");
                if (with[0] == 1) need(with[1] == 0, "an accepted write of the old leader must land before the new leader's first write");
                need(scene(false, lease, 0, pause, g, d)[0] == 1, "a store that does not look at tokens should accept the write");
            }
        }

        // 3. every arrival order of three writes of A (token 41) and three of B (token 42)
        List<int[]> orders = new ArrayList<>();
        permute(new int[]{0, 1, 2, 3, 4, 5}, 0, orders);
        need(orders.size() == 720, "there should be 720 orders");
        int keepsA = 0;
        for (int[] order : orders) {
            Store looks = new Store(true), blind = new Store(false);
            long previous = 0;
            int beforeB = 0, acceptedA = 0;
            boolean seenB = false;
            for (int w : order) {
                long token = w < 3 ? 41 : 42;
                boolean ok = looks.write(token);
                blind.write(token);
                if (ok) { need(token >= previous, "accepted tokens went down"); previous = token; }
                if (token == 42) { need(ok, "a write of the new leader was refused"); seenB = true; }
                else { if (!seenB) beforeB++; if (ok) acceptedA++; }
            }
            need(looks.lastToken == 42, "with tokens the value left should be the new leader's");
            need(acceptedA == beforeB, "only the writes of the old leader that arrive before the new leader's first should be accepted");
            if (blind.lastToken == 41) keepsA++;
        }
        need(keepsA == 360, "without tokens the old leader's value should be left in 360 of 720 orders, but was " + keepsA);
        notes.append("720 arrival orders: the old leader's value is left in " + keepsA + " without tokens and in 0 with tokens\n");

        // 4. tokens from a counter and a conditional write
        Random rnd = new Random(1578L);
        long counter = 40;
        for (int round = 0; round < 20_000; round++) {
            long[] read = new long[3];
            for (int k = 0; k < 3; k++) read[k] = counter;                  // all three read the counter
            Integer[] order = {0, 1, 2};
            Collections.shuffle(Arrays.asList(order), rnd);
            int winners = 0;
            long token = -1;
            for (int k : order) {
                if (counter == read[k]) { counter = read[k] + 1; winners++; token = counter; }   // the conditional write
            }
            need(winners == 1, "exactly one of three racing candidates should win each token, but " + winners + " did");
            need(token == 41 + round, "the winners should hold 41, 42, 43 ... but round " + round + " gave " + token);
        }

        // 5. tokens made from a clock
        for (int gap : new int[]{10, 15, 20, 30}) {                           // real seconds between the two grants: at least one lease
            long wrong = 0, grid = 0, counterWrong = 0;
            for (int a = -30; a <= 30; a++) {
                for (int b = -30; b <= 30; b++) {                             // clock offsets of A's and B's machines
                    grid++;
                    long tokenA = 1000 + a, tokenB = 1000 + gap + b;
                    boolean bThenAWorks = tokenB > tokenA;                    // B's token must be above A's, or the store treats them as one
                    if (!bThenAWorks) wrong++;
                    long counterA = 41, counterB = 42;
                    if (!(counterB > counterA)) counterWrong++;
                    if (a == b) need(bThenAWorks, "with agreeing clocks a token from the clock should work");
                }
            }
            long expected = (long) (61 - gap) * (62 - gap) / 2;                // pairs of offsets with a - b >= gap
            need(grid == 61L * 61, "the grid of offsets should hold 3,721 pairs");
            need(wrong == expected, "gap " + gap + " s: clock tokens should fail in " + expected + " of " + grid + " pairs of offsets, but failed in " + wrong);
            need(counterWrong == 0, "a counter token should never fail");
            notes.append("clock tokens, grants " + gap + " s apart: fail in " + wrong + " of " + grid + " pairs of clock offsets (one clock ahead of the other by at least " + gap + " s); counters never\n");
        }

        // 6. drift
        final double T = 10.0;
        for (double rho : new double[]{0.0005, 0.01, 0.05}) {
            double[] rates = {1 - rho, 1 + rho};
            double bare = 0;
            for (double holder : rates) for (double follower : rates) bare = Math.max(bare, T / holder - T / follower);
            need(Math.abs(bare - T * 2 * rho / (1 - rho * rho)) < 1e-9 && bare > 0, "rho " + rho + ": a lease without margin should overlap by T x 2 rho / (1 - rho squared), but overlapped by " + bare);
            double wait = T * (1 + rho) / (1 - rho);                           // on the follower's own clock
            double worst = -1e9, shortest = 1e9, longest = 0, tooShort = -1e9;
            for (double holder : rates) {
                for (double follower : rates) {
                    worst = Math.max(worst, T / holder - wait / follower);
                    tooShort = Math.max(tooShort, T / holder - (wait * (1 - 1e-6)) / follower);
                    shortest = Math.min(shortest, wait / follower);
                    longest = Math.max(longest, wait / follower);
                }
            }
            need(worst <= 1e-9, "rho " + rho + ": the margin should remove the overlap, but it was " + worst);
            need(tooShort > 0, "rho " + rho + ": a wait shorter by a millionth should still overlap in the worst case");
            need(Math.abs(shortest - T / (1 - rho)) < 1e-9 && Math.abs(longest - T * (1 + rho) / ((1 - rho) * (1 - rho))) < 1e-9, "rho " + rho + ": failover should take " + T / (1 - rho) + " to " + longest + " s");
            notes.append("drift " + rho + ": no margin overlaps up to " + String.format("%.4f", bare) + " s; with the margin failover takes " + String.format("%.3f", shortest) + " to " + String.format("%.3f", longest) + " s on a 10 s lease\n");
            if (rho == 0.01) need(longest < T * 1.031, "a 1% drift should keep failover within 3.1% of one lease");
        }

        // 7. the cost of the lease length: renewal every third of the lease
        final double alpha = 1.5, scale = 0.1;                                // stalls: P(stall > x) = (0.1 / x) ^ 1.5, in seconds
        final long cycles = 4_000_000;
        final int deaths = 1_000_000;
        double previousShare = 1;
        for (double length : new double[]{3, 6, 10, 20}) {
            double renew = length / 3, limit = length - renew;
            double p = Math.pow(scale / limit, alpha);                         // derived before the run: a stall past the limit makes the renewal late
            long late = 0;
            for (long i = 0; i < cycles; i++) {
                double u = 1.0 - rnd.nextDouble();
                if (scale / Math.pow(u, 1 / alpha) > limit) late++;
            }
            double mean = cycles * p, sd = Math.sqrt(cycles * p * (1 - p));
            need(Math.abs(late - mean) <= 6 * sd, "lease " + length + " s: late renewals " + late + " should lie within 6 sigma of " + mean);
            double share = (double) late / cycles;
            need(share < previousShare, "a longer lease should lose its leader to a stall less often");
            previousShare = share;
            double min = 1e9, max = 0, sum = 0;
            for (int i = 0; i < deaths; i++) {
                double wait = length - rnd.nextDouble() * renew;                 // the leader dies at a random point of a renewal period
                min = Math.min(min, wait); max = Math.max(max, wait); sum += wait;
            }
            double meanWait = sum / deaths, sdMean = renew / Math.sqrt(12) / Math.sqrt(deaths);
            need(min >= length - renew - 1e-9 && max <= length + 1e-9, "lease " + length + " s: the wait should lie between " + (length - renew) + " and " + length + " s");
            need(Math.abs(meanWait - (length - renew / 2)) <= 6 * sdMean, "lease " + length + " s: the mean wait should be " + (length - renew / 2) + " s, but was " + meanWait);
            notes.append("lease " + length + " s: dead leader replaced after " + String.format("%.2f", min) + " to " + String.format("%.2f", max) + " s (mean " + String.format("%.2f", meanWait) + "); a stalled live leader replaced by mistake in " + String.format("%.3f", 100 * share) + "% of renewal periods\n");
        }

        System.out.println("OK B-lease-fencing checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
