// V1 · 2026-12-22 12:09 CST
import java.util.*;

/**
 * Referee for B-bulkhead: a service with 120 workers calls three dependencies A, B and C at 700 calls a second each; each call holds a
 * worker 50 ms, so 700 x 0.05 = 35 workers per dependency and 105 in all. B slows to 5 s, a hundred times longer. One shared pool
 * fills with B's calls and A and C starve; three pools of 40 keep A and C alive and lose only B's third of the traffic.
 * Models. (1) The loss model: a call that finds no free worker in its pool is refused (the page also allows a short queue, not
 * modelled). (2) Calls of the three kinds arrive as one Poisson stream of 2,100 a second, each kind equally often; A and C hold a worker
 * 0.05 s, B holds it 0.05 s or 5 s. (3) The exact figure for such a pool is Erlang B, which does not depend on the shape of the holding
 * time, so a fixed holding time may be simulated against it; the exact figure is found a second way, from the Poisson tail.
 *
 * Worked out by hand before any run:
 *  1. Offered load a = rate x time: 35 for each dependency, 105 for the three; 3 x 40 = 120 workers against 105 is 1.143, the page's
 *     "about 14 percent more". B slow: 700 x 5 = 3,500, a hundred times 35; the three together 35 + 35 + 3,500 = 3,570.
 *  2. Erlang B is P(N = c) / P(N <= c) for N Poisson with mean a. For c = 40, a = 35: ln P(N = 40) = -35 + 40 ln 35 - ln 40! = -35 +
 *     142.2139 - 110.3206 = -3.1067, so 0.04473; P(N <= 40) = Phi(0.9296) + 0.0010 = 0.8247; so B = 0.0542. For c = 120, a = 105: ln P =
 *     -105 + 558.475 - 457.813 = -4.338, so 0.01306; P(N <= 120) = Phi(1.5126) - 0.0027 = 0.9321; so B = 0.0140. With the same 120
 *     workers, three pools of 40 refuse 5.4 percent of the calls in a normal hour and one shared pool 1.4 percent: the headroom of 5
 *     is 0.85 spreads of the demand (the spread is sqrt 35 = 5.9) in a lane, and the 15 of the shared pool is 1.46 spreads (sqrt 105 =
 *     10.2).
 *  3. The pool that refuses fewer than 1 call in 1,000. Erlang B is P(N = c) / P(N <= c), about phi(z) / (sqrt(a) Phi(z)) with z = (c - a)
 *     / sqrt(a), so phi(z) = 0.001 sqrt(a) Phi(z). a = 35: phi(z) = 0.00592, z = 2.90, c = 35 + 2.90 x 5.916 = 52.2, and the skew and the
 *     whole-number step of a Poisson add about 1.5: about 54 (the range 52 to 56). a = 105: phi(z) = 0.01022, z = 2.707, c = 105 + 27.7 =
 *     132.7, about 134 (the range 132 to 136). Three lanes of 54 = 162 against 134 shared: 1.21, so isolation costs about 20 percent at
 *     that refusal rate, not 14 (the range 1.15 to 1.25). (The first draft of this line used the tail, c = a + 3.09 sqrt(a) + 1.4, 55 and
 *     138; that is the share of moments in which the demand is above the pool, not the share of calls refused. The first run gave 54 and
 *     134, and the line was redone for the refusal.)
 *  4. A pool that is overloaded (a much more than c) carries about c workers' worth and refuses B >= 1 - c / a; the idle workers
 *     between a departure and the next arrival add c / a^2: B = 1 - c / a + c / a^2. Shared, c = 120, a = 3,570: 1 - 0.033613 +
 *     0.000009 = 0.966396, the same for every kind of call (arrivals see the same pool): A and C are refused 96.6 times in 100, as B
 *     is. Lane of B, c = 40, a = 3,500: 1 - 0.011429 + 0.000003 = 0.988575. Lanes of A and C are not touched: they keep 0.0542. The
 *     refused share of all calls is (0.988575 + 2 x 0.0542) / 3 = 0.3656: B's own third is 0.988575 / 3 = 0.3295 and the rest is the
 *     refusal of a normal hour.
 *  5. Bands. A pool is sampled by about T / (2 x 0.05) independent moments in T seconds (the holding time is the correlation time):
 *     T = 2,000 gives 20,000, so a refused share B is within 6 sqrt(B (1 - B) / 20,000) + 0.0008 of its figure: 0.0057 for 0.0140 and
 *     0.0104 for 0.0542. For the overloaded cases the number refused is nearly fixed (c / a of the calls get through), so 0.003 for the
 *     shared pool in 100 s and 0.001 for B's lane in 2,000 s.
 */
public class BkBulkhead {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-bulkhead " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    /** Erlang B: the share refused by c workers that refuse what they cannot serve, when rate x time is a. */
    static double erlangB(int c, double a) {
        double b = 1;
        for (int n = 1; n <= c; n++) b = a * b / (n + a * b);
        return b;
    }

    /** The smallest pool that refuses fewer than one call in 1,000. */
    static int smallest(double a) {
        int c = 1;
        while (erlangB(c, a) >= 0.001) c++;
        return c;
    }

    /** The second way to Erlang B: P(N = c) / P(N <= c) for N Poisson with mean a, by summing the terms. */
    static double poissonTail(int c, double a) {
        double term = 1, sum = 1;
        for (int n = 1; n <= c; n++) {
            term *= a / n;
            sum += term;
        }
        return term / sum;
    }

    /**
     * Calls of the kinds A, B, C arrive as one Poisson stream of 2,100 a second, each kind equally often; A and C hold a worker 0.05 s, B
     * holds it holdB s. One shared pool of capShared workers, or one pool of capEach for each kind. A call that finds no free worker in
     * its pool is refused. Returns the refused share of each kind over the seconds that follow the warm-up.
     */
    static double[] run(boolean shared, int capShared, int capEach, double holdB, double warm, double seconds, long seed) {
        Random r = new Random(seed);
        PriorityQueue<Double> one = new PriorityQueue<>();
        List<PriorityQueue<Double>> pool = new ArrayList<>();
        for (int k = 0; k < 3; k++) pool.add(shared ? one : new PriorityQueue<>());
        int cap = shared ? capShared : capEach;
        long[] calls = new long[3], refused = new long[3];
        double t = 0, end = warm + seconds;
        while (true) {
            t += -Math.log(1 - r.nextDouble()) / 2100.0;
            if (t > end) break;
            int k = r.nextInt(3);
            PriorityQueue<Double> p = pool.get(k);
            while (!p.isEmpty() && p.peek() <= t) p.poll();
            boolean ok = p.size() < cap;
            if (ok) p.add(t + (k == 1 ? holdB : 0.05));
            if (t >= warm) {
                calls[k]++;
                if (!ok) refused[k]++;
            }
        }
        return new double[]{refused[0] / (double) calls[0], refused[1] / (double) calls[1], refused[2] / (double) calls[2]};
    }

    static double band(double p, long n) { return 6 * Math.sqrt(p * (1 - p) / n) + 0.0008; }

    public static void main(String[] args) {
        final double rate = 700, normal = 0.05, slow = 5.0;

        // 1. the sizes
        double a = rate * normal, aSlow = rate * slow;
        need(near(a, 35, 1e-9) && near(3 * a, 105, 1e-9) && near(slow / normal, 100, 1e-9) && near(aSlow, 3500, 1e-9) && near(2 * a + aSlow, 3570, 1e-9),
                "offered load: 35 each, 105 together, B slow 3,500 (a hundred times), 3,570 together, but " + a + ", " + aSlow);
        need(3 * 40 == 120 && near(120 / 105.0, 1.1429, 0.0001), "three pools of 40 against 105 should be 14 percent more");

        // 2. Erlang B, two ways, against the hand figures
        double b40 = erlangB(40, 35), b120 = erlangB(120, 105);
        need(near(b40, 0.0542, 0.0005) && near(b120, 0.0140, 0.0003), "Erlang B should be 0.0542 for 40 at 35 and 0.0140 for 120 at 105, but " + b40 + " and " + b120);
        need(near(poissonTail(40, 35), b40, 1e-9) && near(poissonTail(120, 105), b120, 1e-9), "the Poisson tail should give the same Erlang B");
        double bShared = erlangB(120, 3570), bLane = erlangB(40, 3500);
        need(near(bShared, 0.966396, 0.00002) && near(bLane, 0.988575, 0.00001) && bShared >= 1 - 120 / 3570.0 && bLane >= 1 - 40 / 3500.0,
                "overloaded: 0.966396 for the shared pool and 0.988575 for the lane of B, but " + bShared + " and " + bLane);
        int c35 = smallest(35), c105 = smallest(105);
        need(c35 >= 52 && c35 <= 56 && c105 >= 132 && c105 <= 136, "one call in 1,000: about 54 for a lane and 134 shared, but " + c35 + " and " + c105);
        double dearer = 3.0 * c35 / c105;
        need(dearer > 1.15 && dearer < 1.25, "three lanes should cost about 20 percent more than one pool at the same refusal, but " + dearer);
        notes.append(String.format("Erlang B: 40 workers at 35: %.4f; 120 at 105: %.4f; overloaded: shared %.5f, lane of B %.5f; one in 1,000 needs %d for a lane (3 x %d = %d) and %d shared: %.3f times%n",
                b40, b120, bShared, bLane, c35, c35, 3 * c35, c105, dearer));

        // 3. a normal hour: the same 120 workers, one pool or three
        double[] ns = run(true, 120, 0, normal, 5, 2000, 11), nb = run(false, 0, 40, normal, 5, 2000, 12);
        boolean sharedOk = true, laneOk = true;
        for (int k = 0; k < 3; k++) {
            if (!near(ns[k], 0.0140, band(0.0140, 20000))) sharedOk = false;
            if (!near(nb[k], 0.0542, band(0.0542, 20000))) laneOk = false;
        }
        need(sharedOk, "normal hour, one pool of 120: 0.0140 of each kind refused, but " + Arrays.toString(ns));
        need(laneOk, "normal hour, three pools of 40: 0.0542 of each kind refused, but " + Arrays.toString(nb));
        notes.append(String.format("normal hour, refused: one pool of 120 %.4f %.4f %.4f; three pools of 40 %.4f %.4f %.4f%n", ns[0], ns[1], ns[2], nb[0], nb[1], nb[2]));

        // 4. B slows to 5 s
        double[] ss = run(true, 120, 0, slow, 10, 100, 13), sb = run(false, 0, 40, slow, 10, 2000, 14);
        boolean allDown = true;
        for (int k = 0; k < 3; k++) if (!near(ss[k], 0.966396, 0.003)) allDown = false;
        need(allDown, "B slow, one pool of 120: every kind should be refused 0.9664, A and C too, but " + Arrays.toString(ss));
        need(near(sb[1], 0.988575, 0.001), "B slow, three pools: B's lane should refuse 0.9886, but " + sb[1]);
        need(near(sb[0], 0.0542, band(0.0542, 20000)) && near(sb[2], 0.0542, band(0.0542, 20000)), "B slow, three pools: A and C should keep their normal 0.0542, but " + sb[0] + " and " + sb[2]);
        double all = (sb[0] + sb[1] + sb[2]) / 3;
        need(near(sb[1] / 3, 0.3295, 0.0005) && near(all, 0.3656, 0.01), "B slow, three pools: B's third 0.3295 and in all 0.3656 of the calls refused, but " + sb[1] / 3 + " and " + all);
        need(ss[0] > 0.9 && sb[0] < 0.08 && ss[2] > 0.9 && sb[2] < 0.08, "the wall should protect A and C: refused with one pool above 0.9, with three below 0.08");
        notes.append(String.format("B slow (5 s), refused: one pool of 120 %.4f %.4f %.4f (all %.4f); three pools of 40 %.4f %.4f %.4f (all %.4f, B's third %.4f)%n",
                ss[0], ss[1], ss[2], (ss[0] + ss[1] + ss[2]) / 3, sb[0], sb[1], sb[2], all, sb[1] / 3));

        System.out.println("OK B-bulkhead checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
