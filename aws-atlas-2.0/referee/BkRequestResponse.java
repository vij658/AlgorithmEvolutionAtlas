// V1 · 2026-12-22 23:59 CST
/*
 * B-request-response referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: an exchange costs at least the distance over the speed of light in fibre, out and back; the
 * outcome is one of four (it worked, the request never got there, the work ran but the answer was lost, the work is
 * still going); only the first is visible to the caller, so silence leaves three open and a deadline can only turn
 * silence into a decision. A retry after a deadline runs the work twice when the first try was merely slow: with a
 * usual 100 ms and 2.1 s once in a hundred, a 2 s deadline and a blind retry duplicate 1 call in 100 (a double charge
 * for a payment). Fact F207 (eight steps that can each fail on their own) is the vendor's description of the path; code
 * cannot decide it, so it is not played.
 *
 * Model, in three pieces:
 *   A. Links: one way takes 5 microseconds a kilometre (200,000 km a second, derived below from the speed), plus seeded
 *      jitter and work time, in integer microseconds.
 *   B. Worlds: a caller and a callee with one-way delay of 20 or 40 ms (4,000 or 8,000 km), work of 1, 100 or 2,100 ms, a
 *      request that arrives or is lost and a reply that arrives or is lost: 24 worlds, judged at a deadline T. A world's
 *      label comes from the true state (a tree: request, then work, then reply); the caller's view comes from its own
 *      record of what it received, computed apart.
 *   C. Callee ledger: every request the callee receives is executed and charged unless the callee remembers keys; three
 *      caller plans (give up, retry blind once, retry once with the same key) are run on the 24 worlds and on calls
 *      with 100 ms or 2,100 ms durations.
 *
 * Checks (every number was derived before the first run, by hand or by a separate program; none was widened):
 *  1. Floor. The per-kilometre time is 1,000,000 / 200,000 = 5 microseconds, so an ideal exchange (no jitter, no work)
 *     takes 10 d microseconds = d / 100 ms, which is 40 ms at 4,000 km (DR-004); for d = 1, 100, 1,000, 4,000, 10,000
 *     and 20,000 km, in 20,000 seeded exchanges at each distance (jitter 0 to 999 each way, work 0 to 4,999) none falls below the
 *     floor, and the fastest is within 1,000 microseconds of it (the chance that the sum of the three delays always
 *     exceeds 1,000 is 0.9667 to the 20,000, under e to the minus 600); 25 exchanges one after another at 4,000 km take
 *     exactly 1,000,000 microseconds when ideal and at least that when seeded; the same floor test run on a link at the speed of
 *     light in vacuum (10 d / 3 microseconds each way, integers) flags all 6 distances, so the test can fail.
 *  2. Worlds at a deadline of 2,000 ms: 24 worlds fall into 12 request lost, 4 ran but the answer did not come, 4
 *     still running and 4 worked (request ok: per delay, work of 1 and 100 ms give 2 worked and 2 lost-reply, work of
 *     2,100 ms gives 2 still running); the caller's record shows an answer in exactly the worked worlds, for every
 *     deadline from 41 to 6,000 ms; the labels among silent worlds are exactly {request lost, lost reply, still running}
 *     and among answered worlds exactly {worked}; for every deadline from 41 to 6,000 ms the silent worlds still hold
 *     12 request-lost worlds and at least 2 lost-reply worlds, so waiting never separates the two; still-running
 *     worlds exist for exactly the 2,099 deadlines from 41 to 2,139 (the last work ends at 40 + 2,100); the worked count
 *     never falls as the deadline grows, is 5 at 2,179 and 6 at 2,180 (the slowest answer: 2 x 40 + 2,100), and 6
 *     from then on.
 *  3. Plans on the 24 worlds, retry sent at the deadline when nothing has come: executions in all worlds are 12 giving
 *     up, 32 retrying blind, 24 retrying with a key; worlds with two executions are 8 (4 lost-reply and 4 still-running) blind
 *     and 0 keyed; worlds where the caller is silent although the work ran or runs are 8 of the 20 silent ones.
 *     On calls: every 100th of 10,000 calls slow (2,100 ms), deadline 2,000 ms, blind retry: 100 calls run twice, with
 *     a key 0; 200,000 seeded calls with 1 in 100 slow: the calls run twice equal the slow calls drawn and lie within 6
 *     standard deviations of 2,000 (sqrt(200,000 x 0.01 x 0.99) = 44.50, so 1,733 to 2,267); sweeping the deadline over 50, 99,
 *     100, 1,000, 2,000, 2,099, 2,100 and 5,000 ms the repeated calls of 10,000 are 10,000, 10,000, 100, 100, 100,
 *     100, 0 and 0; at 4,999 cents a call the blind plan charges 499,900 cents more than the keyed plan over 10,000
 *     calls (100 repeated calls).
 */
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class BkRequestResponse {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-request-response " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format("%,d", x);
    }

    // ---------- piece A: the floor ----------
    static final long FIBRE_KM_PER_SECOND = 200_000;
    static final long US_PER_KM = 1_000_000 / FIBRE_KM_PER_SECOND;

    static long exchangeUs(long km, boolean fibre, long jitterOut, long jitterBack, long work) {
        long oneWay = fibre ? US_PER_KM * km : (10 * km) / 3;
        return 2 * oneWay + jitterOut + jitterBack + work;
    }

    static void partFloor() {
        final long[] distances = {1, 100, 1000, 4000, 10000, 20000};
        Random rnd = new Random(20261222L);
        long below = 0, loose = 0, flagged = 0;
        for (long d : distances) {
            long floor = 10 * d, min = Long.MAX_VALUE;
            for (int i = 0; i < 20000; i++) {
                long rt = exchangeUs(d, true, rnd.nextInt(1000), rnd.nextInt(1000), rnd.nextInt(5000));
                if (rt < floor) below++;
                min = Math.min(min, rt);
            }
            if (min - floor > 1000) loose++;
            if (exchangeUs(d, false, 0, 0, 0) < floor) flagged++;
        }
        eq("1a DR-004: ideal exchange over 4,000 km, in milliseconds", exchangeUs(4000, true, 0, 0, 0) / 1000, 40);
        eq("1b seeded exchanges below the floor", below, 0);
        eq("1c distances where the fastest seeded exchange is over 1,000 microseconds above the floor", loose, 0);
        long ideal25 = 0, seeded25 = 0;
        Random rnd2 = new Random(20261223L);
        for (int i = 0; i < 25; i++) {
            ideal25 += exchangeUs(4000, true, 0, 0, 0);
            seeded25 += exchangeUs(4000, true, rnd2.nextInt(1000), rnd2.nextInt(1000), rnd2.nextInt(5000));
        }
        eq("1d 25 ideal exchanges one after another at 4,000 km, in microseconds", ideal25, 1_000_000);
        need(seeded25 >= 1_000_000, "1e 25 seeded exchanges took under 1,000 ms");
        eq("1f distances flagged by the floor test on a link at the speed of light in vacuum", flagged, distances.length);
        note("floor: 5 microseconds a km; ideal 4,000 km exchange " + exchangeUs(4000, true, 0, 0, 0) / 1000 + " ms; 25 in a row at least 1,000 ms (seeded "
                + seeded25 / 1000 + " ms); a link at the speed of light in vacuum would take " + exchangeUs(4000, false, 0, 0, 0) / 1000 + " ms over 4,000 km, which is below the floor");
    }

    // ---------- piece B: the worlds ----------
    static final int REQUEST_LOST = 0, LOST_REPLY = 1, STILL_RUNNING = 2, WORKED = 3;
    static final int[] DELAYS = {20, 40};
    static final int[] WORKS = {1, 100, 2100};

    static int label(int delay, int work, boolean requestOk, boolean replyOk, int deadline) {
        if (!requestOk || delay > deadline) return REQUEST_LOST;
        int finish = delay + work;
        if (finish > deadline) return STILL_RUNNING;
        if (replyOk && finish + delay <= deadline) return WORKED;
        return LOST_REPLY;
    }

    static boolean callerHasAnswer(int delay, int work, boolean requestOk, boolean replyOk, int deadline) {
        return requestOk && replyOk && 2 * delay + work <= deadline;
    }

    static int[] countsAt(int deadline) {
        int[] c = new int[4];
        for (int delay : DELAYS)
            for (int work : WORKS)
                for (int rq = 0; rq < 2; rq++)
                    for (int rp = 0; rp < 2; rp++) c[label(delay, work, rq == 0, rp == 0, deadline)]++;
        return c;
    }

    static void partWorlds() {
        final int T = 2000;
        int[] c = countsAt(T);
        eq("2a request lost worlds", c[REQUEST_LOST], 12);
        eq("2b ran but the answer did not come", c[LOST_REPLY], 4);
        eq("2c still running", c[STILL_RUNNING], 4);
        eq("2d worked", c[WORKED], 4);
        long disagree = 0;
        for (int t = 41; t <= 6000; t++)
            for (int delay : DELAYS)
                for (int work : WORKS)
                    for (int rq = 0; rq < 2; rq++)
                        for (int rp = 0; rp < 2; rp++) {
                            boolean worked = label(delay, work, rq == 0, rp == 0, t) == WORKED;
                            if (worked != callerHasAnswer(delay, work, rq == 0, rp == 0, t)) disagree++;
                        }
        eq("2e worlds and deadlines where the caller's record and the true state disagree on 'worked'", disagree, 0);
        int silentMask = 0, answeredMask = 0;
        for (int delay : DELAYS)
            for (int work : WORKS)
                for (int rq = 0; rq < 2; rq++)
                    for (int rp = 0; rp < 2; rp++) {
                        int lab = label(delay, work, rq == 0, rp == 0, T);
                        if (callerHasAnswer(delay, work, rq == 0, rp == 0, T)) answeredMask |= 1 << lab;
                        else silentMask |= 1 << lab;
                    }
        eq("2f labels the caller cannot tell apart in silence", silentMask, (1 << REQUEST_LOST) | (1 << LOST_REPLY) | (1 << STILL_RUNNING));
        eq("2g labels behind an answer", answeredMask, 1 << WORKED);
        long unresolved = 0, stillRunningDeadlines = 0, fell = 0;
        int prevWorked = 0;
        for (int t = 41; t <= 6000; t++) {
            int[] k = countsAt(t);
            if (k[REQUEST_LOST] != 12 || k[LOST_REPLY] < 2) unresolved++;
            if (k[STILL_RUNNING] > 0) stillRunningDeadlines++;
            if (k[WORKED] < prevWorked) fell++;
            prevWorked = k[WORKED];
        }
        eq("2h deadlines where silence stopped holding both request loss and reply loss", unresolved, 0);
        eq("2i deadlines from 41 to 6,000 that still have a world running", stillRunningDeadlines, 2099);
        eq("2j deadlines where the worked count fell", fell, 0);
        eq("2k worked worlds at 2,179 ms", countsAt(2179)[WORKED], 5);
        eq("2l worked worlds at 2,180 ms", countsAt(2180)[WORKED], 6);
        eq("2m worked worlds at 6,000 ms", countsAt(6000)[WORKED], 6);
        note("worlds at 2,000 ms: " + c[REQUEST_LOST] + " request lost, " + c[LOST_REPLY] + " ran but the answer was lost, " + c[STILL_RUNNING] + " still running, "
                + c[WORKED] + " worked; the caller sees an answer in " + c[WORKED] + " of 24 and silence in 20, which hold three different true states; waiting to 6,000 ms settles the slow ones only");
    }

    // ---------- piece C: plans for the silence ----------
    static final int GIVE_UP = 0, RETRY_BLIND = 1, RETRY_KEYED = 2;

    static final class Callee {
        final boolean remembersKeys;
        final Set<Long> seen = new HashSet<>();
        long executions = 0, chargedCents = 0;

        Callee(boolean remembersKeys) {
            this.remembersKeys = remembersKeys;
        }

        void receive(long key, long cents) {
            if (remembersKeys && !seen.add(key)) return;
            executions++;
            chargedCents += cents;
        }
    }

    static void partPlans() {
        final int T = 2000;
        long[] total = new long[3];
        long[] twice = new long[3];
        long notOnceKeyed = 0, silentButRan = 0, silent = 0;
        for (int plan = 0; plan < 3; plan++) {
            for (int delay : DELAYS)
                for (int work : WORKS)
                    for (int rq = 0; rq < 2; rq++)
                        for (int rp = 0; rp < 2; rp++) {
                            Callee callee = new Callee(plan == RETRY_KEYED);
                            boolean requestOk = rq == 0, replyOk = rp == 0;
                            if (requestOk) callee.receive(7, 1);
                            boolean answered = callerHasAnswer(delay, work, requestOk, replyOk, T);
                            long afterFirst = callee.executions;
                            if (!answered && plan != GIVE_UP) callee.receive(7, 1);
                            total[plan] += callee.executions;
                            if (callee.executions >= 2) twice[plan]++;
                            if (plan == RETRY_KEYED && callee.executions != 1) notOnceKeyed++;
                            if (plan == GIVE_UP) {
                                if (!answered) silent++;
                                if (!answered && afterFirst >= 1) silentButRan++;
                            }
                        }
        }
        eq("3a executions over the 24 worlds, giving up", total[GIVE_UP], 12);
        eq("3b executions over the 24 worlds, blind retry", total[RETRY_BLIND], 32);
        eq("3c executions over the 24 worlds, retry with a key", total[RETRY_KEYED], 24);
        eq("3d worlds with two executions, blind retry", twice[RETRY_BLIND], 8);
        eq("3e worlds with two executions, retry with a key", twice[RETRY_KEYED], 0);
        eq("3f worlds where a keyed plan does not run the work exactly once", notOnceKeyed, 0);
        eq("3g silent worlds", silent, 20);
        eq("3h silent worlds where the work ran or runs", silentButRan, 8);

        long[] periodic = callsRun(10000, true, 0, 2000, false);
        eq("3i calls run twice, blind retry, every 100th call slow", periodic[0], 100);
        long[] keyed = callsRun(10000, true, 0, 2000, true);
        eq("3j calls run twice, retry with a key", keyed[0], 0);
        eq("3k cents charged by the blind plan over the keyed plan", periodic[1] - keyed[1], 499_900);
        final int calls = 200000;
        long[] seeded = callsRun(calls, false, 20261224L, 2000, false);
        Random again = new Random(20261224L);
        long slowDrawn = 0;
        for (int i = 0; i < calls; i++) if (again.nextInt(100) == 0) slowDrawn++;
        eq("3l seeded calls run twice against slow calls drawn", seeded[0], slowDrawn);
        double sd = Math.sqrt(calls * 0.01 * 0.99);
        need(Math.abs(seeded[0] - calls * 0.01) <= 6 * sd, "3m calls run twice " + seeded[0] + " are over six deviations from " + calls / 100);
        int[] deadlines = {50, 99, 100, 1000, 2000, 2099, 2100, 5000};
        long[] want = {10000, 10000, 100, 100, 100, 100, 0, 0};
        long sweepOff = 0;
        for (int i = 0; i < deadlines.length; i++) if (callsRun(10000, true, 0, deadlines[i], false)[0] != want[i]) sweepOff++;
        eq("3n deadlines where the repeated calls differ from the derived count", sweepOff, 0);
        note("plans on 24 worlds: executions " + total[GIVE_UP] + " giving up, " + total[RETRY_BLIND] + " blind, " + total[RETRY_KEYED] + " with a key; blind retry runs the work twice in "
                + twice[RETRY_BLIND] + " worlds; the caller is silent in " + silent + " worlds and the work ran in " + silentButRan + " of them; calls: 1 in 100 slow gives "
                + c(periodic[0]) + " repeated in 10,000 (" + c(seeded[0]) + " in 200,000 seeded), 0 with a key, and " + c(periodic[1] - keyed[1]) + " cents too much");
    }

    /** Returns {calls with two executions, cents charged}. Duration 100 ms, or 2,100 ms for the slow ones. */
    static long[] callsRun(int calls, boolean periodic, long seed, int deadline, boolean keyed) {
        Random rnd = new Random(seed);
        Callee callee = new Callee(keyed);
        long twice = 0;
        final long price = 4999;
        for (int i = 0; i < calls; i++) {
            boolean slow = periodic ? i % 100 == 99 : rnd.nextInt(100) == 0;
            int duration = slow ? 2100 : 100;
            long before = callee.executions;
            callee.receive(i, price);
            if (duration > deadline) callee.receive(i, price);
            if (callee.executions - before == 2) twice++;
        }
        return new long[]{twice, callee.chargedCents};
    }

    public static void main(String[] args) {
        partFloor();
        partWorlds();
        partPlans();
        System.out.println("OK B-request-response checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
