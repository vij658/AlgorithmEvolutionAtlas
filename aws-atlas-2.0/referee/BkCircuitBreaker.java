// V1 · 2026-12-22 04:41 CST
import java.util.*;

/**
 * Referee for B-circuit-breaker: fail at once instead of failing slowly.
 * One tick is 10 ms and 20 calls arrive every tick, so 2,000 a second. A call to a dead dependency fails after a 1 s
 * timeout. The breaker is the page's rule: closed, counting results over a 10 s window; it opens when at least 20 calls
 * were counted and half of them failed; open for a cooldown of 30 s, with every call refused at once; then half-open,
 * with 3 trial calls, all of which must succeed to close it, and one failure opens it again.
 * Checked here:
 *  1. without a breaker a dead dependency ties up rate x timeout = 2,000 x 1 s = 2,000 workers (Little's rule, Q03);
 *  2. with the breaker the share of failures in the window reaches half (window + timeout) / 2 = 5.5 s after the outage
 *     begins, because the failures that have timed out must equal the successes still in the window; until then the
 *     workers pile up to 2,000; once it is open the workers tied up fall to the trial calls, at most 3;
 *  3. while it is open the dependency sees only the trial calls, 3 per cooldown instead of 2,000 a second, and the
 *     breaker closes at the first trial round that starts after the dependency is back;
 *  4. the cost: good calls are refused until the next trial, which is at most cooldown + timeout after the dependency
 *     is back; checked over many outage lengths, and the worst case comes close to that bound;
 *  5. the limits: a dependency that fails 30 percent of its calls never opens it, one that fails 70 percent does; at
 *     1 call a second a dead dependency never opens it (fewer than 20 calls in the window), at 5 a second it does;
 *  6. a fleet of 1,000 breakers that opened together sends its trial calls all in one second without jitter, and in no
 *     more than about 1 / 15 of them per second with up to 50 percent added to each cooldown.
 * Fixed seeds, so every run gives the same numbers.
 */
public class BkCircuitBreaker {
    static final int SEC = 100;                 // ticks in a second
    static final int RATE = 20;                 // calls per tick
    static final int TIMEOUT = 1 * SEC;
    static final int WINDOW = 10 * SEC;
    static final int MIN_CALLS = 20;
    static final int COOLDOWN = 30 * SEC;
    static final int TRIALS = 3;
    // the share of failures that opens the breaker is one half: 2 * failures >= calls

    static final int CLOSED = 0, OPEN = 1, HALF_OPEN = 2;
    static final int PASS = 0, TRIAL = 1, REFUSE = 2;

    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-circuit-breaker " + why);
            System.exit(1);
        }
    }

    static class Breaker {
        int state = CLOSED;
        final int cooldown;
        int openedAt, trialsLeft, trialsPending, rounds, opens;
        final int[] okAt = new int[WINDOW], badAt = new int[WINDOW];     // results counted per tick, over the last WINDOW ticks
        int sumOk, sumBad;

        Breaker(int cooldown) { this.cooldown = cooldown; }

        /** Once at the start of every tick, before the calls and results of that tick. */
        void tick(int t) {
            int slot = t % WINDOW;
            sumOk -= okAt[slot];
            sumBad -= badAt[slot];
            okAt[slot] = 0;
            badAt[slot] = 0;
            if (state == OPEN && t - openedAt >= cooldown) {
                state = HALF_OPEN;
                trialsLeft = TRIALS;
                trialsPending = 0;
                rounds++;
            }
        }

        int permit() {
            if (state == CLOSED) return PASS;
            if (state == HALF_OPEN && trialsLeft > 0) {
                trialsLeft--;
                trialsPending++;
                return TRIAL;
            }
            return REFUSE;                                  // open, or half-open with every trial already out
        }

        void result(int t, boolean ok, boolean trial) {
            if (state == CLOSED && !trial) {
                if (ok) { okAt[t % WINDOW]++; sumOk++; } else { badAt[t % WINDOW]++; sumBad++; }
                int n = sumOk + sumBad;
                if (n >= MIN_CALLS && 2 * sumBad >= n) { state = OPEN; openedAt = t; opens++; }
            } else if (state == HALF_OPEN && trial) {
                trialsPending--;
                if (!ok) { state = OPEN; openedAt = t; opens++; }
                else if (trialsLeft == 0 && trialsPending == 0) {
                    state = CLOSED;
                    Arrays.fill(okAt, 0);
                    Arrays.fill(badAt, 0);
                    sumOk = 0;
                    sumBad = 0;
                }
            }
            // a result from a call that started before the breaker opened, or from an earlier round, changes nothing
        }
    }

    static class Run {
        int[] inflight, reached;              // workers tied up at the end of each tick; calls that reached the dependency
        int refused, refusedGood;             // refused by the breaker; of these, refused while the dependency was healthy
        int firstOpen = -1, stateAtT1 = -1, closedAfter = -1, rounds, opens;
    }

    /**
     * perTick calls arrive every period ticks. The dependency is down from tick t0 to t1: a call issued then fails with
     * chance pDuring after the timeout. Otherwise a call succeeds at once.
     */
    static Run simulate(boolean useBreaker, int end, int perTick, int period, int t0, int t1, double pDuring, int cooldown, long seed) {
        Breaker br = new Breaker(cooldown);
        Random rnd = new Random(seed);
        Run r = new Run();
        r.inflight = new int[end];
        r.reached = new int[end];
        int ring = TIMEOUT + 1;
        int[] failNormal = new int[ring], failTrial = new int[ring];
        int inflight = 0;
        for (int t = 0; t < end; t++) {
            br.tick(t);
            int slot = t % ring;
            for (int k = 0; k < failTrial[slot]; k++) br.result(t, false, true);      // calls that time out now
            for (int k = 0; k < failNormal[slot]; k++) br.result(t, false, false);
            inflight -= failTrial[slot] + failNormal[slot];
            failTrial[slot] = 0;
            failNormal[slot] = 0;
            if (t % period == 0) {
                boolean down = t >= t0 && t < t1;
                for (int c = 0; c < perTick; c++) {
                    int p = useBreaker ? br.permit() : PASS;
                    if (p == REFUSE) {
                        r.refused++;
                        if (!down) r.refusedGood++;
                        continue;
                    }
                    r.reached[t]++;
                    boolean fails = down && rnd.nextDouble() < pDuring;
                    if (fails) {
                        inflight++;
                        int due = (t + TIMEOUT) % ring;
                        if (p == TRIAL) failTrial[due]++; else failNormal[due]++;
                    } else if (useBreaker) br.result(t, true, p == TRIAL);
                }
            }
            r.inflight[t] = inflight;
            if (useBreaker) {
                if (r.firstOpen < 0 && br.opens > 0) r.firstOpen = t;
                if (t == t1) r.stateAtT1 = br.state;
                if (t >= t1 && r.closedAfter < 0 && r.stateAtT1 > CLOSED && br.state == CLOSED) r.closedAfter = t;
            }
        }
        r.rounds = br.rounds;
        r.opens = br.opens;
        return r;
    }

    public static void main(String[] args) {
        final int T0 = 1500;                                  // the dependency fails from here
        final int OUT = 60 * SEC;                             // for 60 s
        final int END = T0 + OUT + COOLDOWN + 3 * TIMEOUT;
        final int workers = RATE * TIMEOUT;                   // calls arriving per tick x ticks each one waits

        // 1. no breaker
        Run plain = simulate(false, END, RATE, 1, T0, T0 + OUT, 1.0, COOLDOWN, 1);
        boolean steady = true;
        int maxPlain = 0;
        for (int t = T0 + TIMEOUT; t < T0 + OUT; t++) steady &= plain.inflight[t] == workers;
        for (int x : plain.inflight) maxPlain = Math.max(maxPlain, x);
        notes.append("no breaker: workers tied up " + plain.inflight[T0 + OUT - 1] + " (rate x timeout = " + RATE * SEC + " x 1 s)\n");
        need(RATE * SEC == 2000 && workers == 2000, "the page's numbers: 2,000 calls a second x 1 s = 2,000 workers");
        need(steady, "without a breaker the workers tied up should stay at rate x timeout for the whole outage");
        need(maxPlain == workers, "without a breaker the workers tied up should never pass rate x timeout");

        // 2. with the breaker
        Run cb = simulate(true, END, RATE, 1, T0, T0 + OUT, 1.0, COOLDOWN, 1);
        int o = cb.firstOpen;
        int expectOpen = T0 + (WINDOW + TIMEOUT) / 2;
        notes.append("breaker opens " + (o - T0) + " ticks after the outage begins (half-failed window: " + (expectOpen - T0) + ")\n");
        need(o >= 0 && Math.abs(o - expectOpen) <= 2, "it opened at tick " + o + " but the share of failures reaches half at " + expectOpen);
        int peak = 0, tail = 0;
        for (int t = 0; t < END; t++) peak = Math.max(peak, cb.inflight[t]);
        for (int t = o + TIMEOUT; t < T0 + OUT; t++) tail = Math.max(tail, cb.inflight[t]);
        notes.append("breaker: peak workers " + peak + ", after it is open at most " + tail + "\n");
        need(peak == workers, "before it opens the workers still pile up to rate x timeout");
        need(tail <= TRIALS, "once it is open only the trial calls may hold workers, but " + tail + " did");

        // 3. what the dependency sees while it is open, and when it closes
        int seen = 0;
        for (int t = o + 1; t < T0 + OUT; t++) seen += cb.reached[t];
        int roundsInOutage = 0;
        for (int k = 1; o + (long) k * COOLDOWN + (long) (k - 1) * TIMEOUT < T0 + OUT; k++) roundsInOutage = k;
        int k = 1;
        while (o + k * COOLDOWN + (k - 1) * TIMEOUT < T0 + OUT) k++;
        int expectClose = o + k * COOLDOWN + (k - 1) * TIMEOUT;                 // the first round that starts after the outage
        notes.append("dependency saw " + seen + " calls in " + (T0 + OUT - o) + " ticks of outage while open, " + RATE + " per tick without a breaker; closed at tick " + cb.closedAfter + " (outage ended at " + (T0 + OUT) + ")\n");
        need(seen == TRIALS * roundsInOutage, "the dependency saw " + seen + " calls, expected " + TRIALS + " per trial round, " + roundsInOutage + " rounds");
        need((double) seen / ((T0 + OUT - o) * RATE) < 0.001, "the dependency should see under one thousandth of the load while the breaker is open");
        need(cb.closedAfter == expectClose, "closed at tick " + cb.closedAfter + ", expected the first round after the outage, at " + expectClose);

        // 4. the cost: how long good calls are refused after the dependency is back
        int worstDelay = 0, runs = 0;
        long worstRefused = 0;
        for (int len = 8 * SEC; len <= 100 * SEC; len += 37) {
            int t1 = T0 + len;
            Run x = simulate(true, t1 + COOLDOWN + 3 * TIMEOUT, RATE, 1, T0, t1, 1.0, COOLDOWN, 3);
            need(x.stateAtT1 > CLOSED && x.closedAfter >= 0, "outage of " + len + " ticks: it should still be open when the outage ends, and close later");
            int delay = x.closedAfter - t1;
            need(delay <= COOLDOWN + TIMEOUT + 1, "outage of " + len + " ticks: closed " + delay + " ticks after the dependency came back, bound " + (COOLDOWN + TIMEOUT));
            need(x.refusedGood <= (long) RATE * (COOLDOWN + TIMEOUT + 1), "outage of " + len + " ticks: " + x.refusedGood + " good calls refused");
            worstDelay = Math.max(worstDelay, delay);
            worstRefused = Math.max(worstRefused, x.refusedGood);
            runs++;
        }
        notes.append("over " + runs + " outage lengths: worst wait for the next trial " + worstDelay + " ticks (cooldown + timeout = " + (COOLDOWN + TIMEOUT) + "), most good calls refused " + worstRefused + "\n");
        need(worstDelay >= COOLDOWN, "the cost is real: some outage should leave good calls refused for about a cooldown, the worst was " + worstDelay);

        // 5. the limits
        Run mild = simulate(true, END, RATE, 1, T0, T0 + OUT, 0.3, COOLDOWN, 11);
        Run severe = simulate(true, END, RATE, 1, T0, T0 + OUT, 0.7, COOLDOWN, 12);
        notes.append("30 percent failing: first open " + mild.firstOpen + "; 70 percent failing: first open " + (severe.firstOpen - T0) + " ticks after the outage begins\n");
        need(mild.firstOpen < 0, "a dependency that fails 30 percent of calls must not open a breaker that opens at half");
        need(severe.firstOpen >= T0 + TIMEOUT && severe.firstOpen <= T0 + WINDOW + TIMEOUT, "a dependency that fails 70 percent should open it within a window and a timeout, but opened at " + severe.firstOpen);
        int LONG = 120 * SEC;
        Run slow = simulate(true, T0 + LONG + 2 * SEC, 1, 100, T0, T0 + LONG, 1.0, COOLDOWN, 21);   // 1 call a second, all failing
        Run quick = simulate(true, T0 + LONG + 2 * SEC, 1, 20, T0, T0 + LONG, 1.0, COOLDOWN, 22);   // 5 calls a second, all failing
        notes.append("1 call a second, all failing: first open " + slow.firstOpen + "; 5 a second: first open " + (quick.firstOpen - T0) + " ticks after the outage begins\n");
        need(slow.firstOpen < 0, "at 1 call a second the window never holds 20 calls, so a dead dependency must not open the breaker");
        need(quick.firstOpen >= T0 + TIMEOUT && quick.firstOpen <= T0 + WINDOW + TIMEOUT, "at 5 calls a second a dead dependency should open it, but first open was " + quick.firstOpen);

        // 6. a fleet of breakers that opened at the same moment
        final int N = 1000;
        int[] peaks = new int[2];
        for (int mode = 0; mode < 2; mode++) {
            Random jr = new Random(99);
            Breaker[] fleet = new Breaker[N];
            for (int i = 0; i < N; i++) {
                fleet[i] = new Breaker(COOLDOWN + (mode == 0 ? 0 : jr.nextInt(COOLDOWN / 2)));
                fleet[i].state = OPEN;
                fleet[i].openedAt = 0;
            }
            int[] perSecond = new int[2 * COOLDOWN / SEC + 2];
            for (int t = 0; t <= 2 * COOLDOWN; t++)
                for (Breaker b : fleet) {
                    int before = b.rounds;
                    b.tick(t);
                    if (b.rounds > before) perSecond[t / SEC]++;
                }
            int peakSec = 0, total = 0;
            for (int c : perSecond) { peakSec = Math.max(peakSec, c); total += c; }
            need(total == N, "every breaker should start one trial round, but " + total + " did");
            peaks[mode] = peakSec;
        }
        double bound = N / 15.0 + 6 * Math.sqrt(N * (1.0 / 15) * (14.0 / 15));       // even spread over 15 s, plus six standard deviations
        notes.append("fleet of " + N + ": most trial rounds in one second " + peaks[0] + " without jitter, " + peaks[1] + " with jitter (bound " + Math.round(bound) + ")\n");
        need(peaks[0] == N, "without jitter all " + N + " trial rounds should fall in one second, but the peak was " + peaks[0]);
        need(peaks[1] <= bound, "with jitter the peak should stay near " + N / 15 + " a second, but was " + peaks[1]);

        System.out.println("OK B-circuit-breaker checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
