// V1 · 2026-12-22 07:24 CST
import java.util.*;

/**
 * Referee for B-atomic-commit (two-phase commit): phase one asks every store, each writes "prepared", keeps its locks and
 * answers; phase two writes the decision, then tells everyone; any no or silence gives abort; a store that has said yes may
 * not change its mind. Checked here:
 *  1. money: moving 100 by committing each store alone loses 100 or makes up 100 exactly when a crash falls between the
 *     two commits (and never otherwise); under the rule the total is 200 in every world of two stores;
 *  2. cost: one run of the rule over 1 to 8 stores is counted from a trace: 4 messages per store, 2 round trips, 2 forced
 *     writes at every store and 1 at the coordinator (2n + 1 in all), the locks held from the answer to the decision;
 *  3. the window (DR-153): arrivals at 1,000 a second, each in doubt for 5 ms, counted in disjoint 5 ms windows of a seeded
 *     run of 200 s: the mean is 5, and the share of windows with 10 or more or with none matches the Poisson values worked
 *     out before the run;
 *  4. every world of 2 to 4 stores (who can commit, whose answer reached the coordinator, where the coordinator dies: before
 *     it writes the decision, or after, having told any set of stores): the stores end alike once it recovers; before the
 *     decision is written nothing is decided; a store that said yes and has heard nothing is consistent with both outcomes, so
 *     deciding alone is wrong in some world whichever way it decides; nobody waits when the coordinator does not die; three
 *     broken coordinators (tell first and write after, commit on a majority, count silence as yes) end mixed in some world;
 *  5. stores with no prepare step (they commit at once and cannot take it back), asked last: none is safe; one splits the
 *     outcome when the coordinator dies right after it commits; two split it whenever the second says no.
 */
public class BkAtomicCommit {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-atomic-commit " + why);
            System.exit(1);
        }
    }

    static final int NONE = 0, COMMIT = 1, ABORT = 2;

    // ---- 2. one run of the rule, counted ----------------------------------------------------------------------------

    static class Store {
        final boolean canCommit;
        int forcedWrites = 0;
        boolean locked = false;
        int outcome = NONE;

        Store(boolean canCommit) { this.canCommit = canCommit; }

        boolean prepare() {                       // write "prepared", keep the locks, answer
            if (!canCommit) { outcome = ABORT; return false; }
            forcedWrites++;
            locked = true;
            return true;
        }

        void learn(int decision) {                // write the outcome, let go of the locks
            forcedWrites++;
            outcome = decision;
            locked = false;
        }
    }

    /** messages, writes at the stores, writes at the coordinator, round trips, stores with exactly 2 writes, stores locked after phase one, stores locked at the end, stores that committed */
    static int[] cost(int n) {
        Store[] store = new Store[n];
        for (int i = 0; i < n; i++) store[i] = new Store(true);
        int messages = 0, rounds = 0, coordinatorWrites = 0;
        boolean allYes = true;
        for (int i = 0; i < n; i++) { messages++; if (!store[i].prepare()) allYes = false; messages++; }   // ask, answer
        rounds++;
        int lockedAfterOne = 0;
        for (Store s : store) if (s.locked) lockedAfterOne++;
        int decision = allYes ? COMMIT : ABORT;
        coordinatorWrites++;                                                                               // the decision is written before anyone is told
        for (int i = 0; i < n; i++) { messages++; store[i].learn(decision); messages++; }                  // tell, confirm
        rounds++;
        int storeWrites = 0, two = 0, lockedAtEnd = 0, committed = 0;
        for (Store s : store) {
            storeWrites += s.forcedWrites;
            if (s.forcedWrites == 2) two++;
            if (s.locked) lockedAtEnd++;
            if (s.outcome == COMMIT) committed++;
        }
        return new int[]{messages, storeWrites, coordinatorWrites, rounds, two, lockedAfterOne, lockedAtEnd, committed};
    }

    // ---- 4. every world ---------------------------------------------------------------------------------------------

    static class Tally {
        long worlds, mixed, moneyOff, blockedWorlds, noCrashWorlds, noCrashBlocked, inDoubt, wrongIfAbortAlone, wrongIfCommitAlone, recorded, recordHolds, undecided;
        boolean[] sawCommit, sawAbort;
    }

    /** the coordinator's decision from what it has heard; variant 2 commits on a majority of yes answers, 3 counts a missing answer as yes */
    static int decision(int variant, int n, int yes, int heard) {
        int full = (1 << n) - 1;
        boolean commit;
        switch (variant) {
            case 2: commit = Integer.bitCount(yes & heard) * 2 > n; break;
            case 3: commit = ((yes | (full & ~heard)) & full) == full; break;
            default: commit = heard == full && yes == full;
        }
        return commit ? COMMIT : ABORT;
    }

    /** variant 0 is the page's rule; 1 tells first and writes the decision after; 2 and 3 as above */
    static Tally worlds(int n, int variant) {
        int full = (1 << n) - 1;
        Tally t = new Tally();
        t.sawCommit = new boolean[n];
        t.sawAbort = new boolean[n];
        for (int yes = 0; yes <= full; yes++) {                        // who can commit
            for (int heard = 0; heard <= full; heard++) {              // whose answer reached the coordinator
                int d = decision(variant, n, yes, heard);
                for (int stage = 0; stage <= full + 1; stage++) {      // 0: dies before it writes; 1 + S: written, told the stores in S
                    int told = stage == 0 ? 0 : stage - 1;
                    boolean noCrash = stage == full + 1;
                    int record;
                    if (variant == 1) record = (stage > 0 && told == full) ? d : NONE;
                    else record = stage == 0 ? NONE : d;
                    int eventual = record == COMMIT ? COMMIT : ABORT;  // no record once it is back: abort
                    t.worlds++;
                    int[] fin = new int[n];
                    boolean anyInDoubt = false;
                    for (int i = 0; i < n; i++) {
                        boolean canCommit = ((yes >> i) & 1) == 1, wasTold = ((told >> i) & 1) == 1;
                        if (!canCommit) fin[i] = ABORT;                // it said no, and aborted at once whatever it is told
                        else if (wasTold) fin[i] = d;
                        else {
                            fin[i] = eventual;                         // waits, then learns what the coordinator recorded
                            anyInDoubt = true;
                            if (variant == 0) {
                                t.inDoubt++;
                                if (eventual == COMMIT) { t.wrongIfAbortAlone++; t.sawCommit[i] = true; }
                                else { t.wrongIfCommitAlone++; t.sawAbort[i] = true; }
                            }
                        }
                    }
                    boolean mixed = false;
                    for (int i = 1; i < n; i++) if (fin[i] != fin[0]) mixed = true;
                    if (mixed) t.mixed++;
                    if (n == 2) {
                        int total = 200 + (fin[0] == COMMIT ? -100 : 0) + (fin[1] == COMMIT ? 100 : 0);
                        if (total != 200) t.moneyOff++;
                    }
                    if (anyInDoubt) t.blockedWorlds++;
                    if (noCrash) { t.noCrashWorlds++; if (anyInDoubt) t.noCrashBlocked++; }
                    if (variant == 0) {
                        if (record != NONE) { t.recorded++; if (eventual == d) t.recordHolds++; }
                        else if (yes == full && heard == full) { t.undecided++; need(eventual == ABORT, "before the decision is written nothing is decided"); }
                    }
                }
            }
        }
        return t;
    }

    // ---- 5. stores with no prepare step -----------------------------------------------------------------------------

    /** returns {worlds, mixed after a crash, mixed with no crash}: n stores, the last m commit at once and are asked last */
    static long[] noPrepare(int n, int m) {
        int p = n - m;
        long worlds = 0, crashMixed = 0, noCrashMixed = 0;
        for (int yes = 0; yes < (1 << n); yes++) {
            for (int c = 0; c <= m + 1; c++) {                         // dies after c of the at-once stores have answered; c = m + 1: does not die
                worlds++;
                boolean preparedAllYes = true;
                for (int i = 0; i < p; i++) if (((yes >> i) & 1) == 0) preparedAllYes = false;
                int committedAtOnce = 0;
                boolean refused = false;
                int answered = 0;
                if (preparedAllYes) {
                    answered = Math.min(c, m);
                    for (int q = 1; q <= answered; q++) {
                        if (((yes >> (p + q - 1)) & 1) == 1) committedAtOnce++;
                        else { refused = true; break; }
                    }
                }
                boolean allCommit = preparedAllYes && !refused && answered == m && c == m + 1;   // the record is written only if it did not die and nobody refused
                boolean mixed;
                if (allCommit) mixed = false;
                else mixed = committedAtOnce >= 1 && (n - committedAtOnce) >= 1;                  // someone committed for good, someone else aborts
                if (mixed) { if (c == m + 1) noCrashMixed++; else crashMixed++; }
            }
        }
        return new long[]{worlds, crashMixed, noCrashMixed};
    }

    public static void main(String[] args) {
        // 1. money
        int gone = 0, madeUp = 0, same = 0;
        for (int first = 0; first < 2; first++) {                      // which store commits first
            for (int done = 0; done <= 2; done++) {                    // how many of the two commits happened before the crash
                int[] bal = {100, 100};
                int[] change = {-100, +100};                           // store 0 pays out, store 1 takes in
                for (int k = 0; k < done; k++) { int s = k == 0 ? first : 1 - first; bal[s] += change[s]; }
                int total = bal[0] + bal[1];
                if (total == 100) gone++;
                else if (total == 300) madeUp++;
                else { need(total == 200, "the total should be 100, 200 or 300"); same++; }
                need((total != 200) == (done == 1), "the total should be wrong exactly when the crash falls between the commits");
            }
        }
        need(gone == 1 && madeUp == 1 && same == 4, "100 gone once, 100 made up once, the total kept in four of six cases");
        notes.append("committing each store alone: of 6 cases, 100 gone in " + gone + ", 100 made up in " + madeUp + ", both only when the crash falls between the commits\n");

        // 2. the cost of one run
        for (int n = 1; n <= 8; n++) {
            int[] c = cost(n);
            need(c[0] == 4 * n, n + " stores: 4 messages per store, but " + c[0]);
            need(c[3] == 2, n + " stores: 2 round trips, but " + c[3]);
            need(c[1] == 2 * n && c[4] == n, n + " stores: 2 forced writes at each store, but " + c[1] + " in all");
            need(c[2] == 1, "one forced write at the coordinator");
            need(c[1] + c[2] == 2 * n + 1, n + " stores: 2n + 1 forced writes in all");
            need(c[5] == n && c[6] == 0 && c[7] == n, n + " stores: locked from the answer to the decision, all committed");
        }
        int[] two = cost(2);
        notes.append("two stores: " + two[0] + " messages, " + two[3] + " round trips, " + (two[1] + two[2]) + " forced writes in all (2 at each store, 1 at the coordinator)\n");

        // 3. the window
        double lambda = 1000.0, window = 0.005, spacing = 0.010, horizon = 200.0;
        need(Math.round(lambda * window) == 5, "DR-153: 1,000 a second times 5 ms is 5");
        double pk = Math.exp(-lambda * window), below10 = 0, expectedZero = pk;
        for (int k = 0; k < 10; k++) { below10 += pk; pk *= (lambda * window) / (k + 1); }
        double expectedTail = 1 - below10;                                                  // P(10 or more), worked out before the run
        int instants = (int) Math.round(horizon / spacing) - 1;                             // disjoint windows, so independent counts
        int[] inWindow = new int[instants + 2];
        Random rnd = new Random(1621L);
        double t = 0;
        while (true) {
            t += -Math.log(1.0 - rnd.nextDouble()) / lambda;
            if (t >= horizon) break;
            int j = (int) Math.ceil(t / spacing);
            if (j >= 1 && j <= instants && j * spacing - t < window) inWindow[j]++;
        }
        double sum = 0;
        long tail = 0, none = 0;
        int max = 0;
        for (int j = 1; j <= instants; j++) {
            sum += inWindow[j];
            if (inWindow[j] >= 10) tail++;
            if (inWindow[j] == 0) none++;
            max = Math.max(max, inWindow[j]);
        }
        double mean = sum / instants;
        need(Math.abs(mean - 5.0) <= 6 * Math.sqrt(5.0 / instants), "mean in doubt " + mean + " should be near 5");
        need(Math.abs(tail / (double) instants - expectedTail) <= 6 * Math.sqrt(expectedTail * (1 - expectedTail) / instants), "share of windows with 10 or more: " + tail + " of " + instants + ", expected " + expectedTail);
        need(Math.abs(none / (double) instants - expectedZero) <= 6 * Math.sqrt(expectedZero * (1 - expectedZero) / instants), "share of windows with none: " + none + " of " + instants + ", expected " + expectedZero);
        need(max >= 12, "some window should hold 12 or more, most was " + max);
        notes.append("in doubt in a 5 ms window: mean " + String.format("%.2f", mean) + ", 10 or more in " + String.format("%.2f", 100.0 * tail / instants) + " percent of windows (expected " + String.format("%.2f", 100 * expectedTail) + "), none in " + String.format("%.2f", 100.0 * none / instants) + " percent (expected " + String.format("%.2f", 100 * expectedZero) + "), most " + max + "\n");

        // 4. every world
        for (int n = 2; n <= 4; n++) {
            Tally page = worlds(n, 0);
            need(page.worlds == (long) (1 << n) * (1 << n) * ((1 << n) + 1), n + " stores: every world should be tried");
            need(page.mixed == 0, n + " stores: the rule should end alike in every world, but " + page.mixed + " end mixed");
            need(page.moneyOff == 0 || n != 2, "two stores: the total should stay 200");
            need(page.recorded > 0 && page.recorded == page.recordHolds, n + " stores: once the decision is written it should be what the stores end with");
            need(page.undecided > 0, n + " stores: some world should be all yes with nothing written yet");
            need(page.noCrashBlocked == 0 && page.noCrashWorlds == (long) (1 << n) * (1 << n), n + " stores: nobody should wait when the coordinator does not die");
            need(page.blockedWorlds > 0 && page.inDoubt > 0, n + " stores: some store should be left in doubt");
            for (int i = 0; i < n; i++) need(page.sawCommit[i] && page.sawAbort[i], n + " stores: store " + i + " in doubt should be consistent with both outcomes");
            need(page.wrongIfAbortAlone > 0 && page.wrongIfCommitAlone > 0, n + " stores: deciding alone should be wrong either way");
            long[] broken = new long[4];
            for (int v = 1; v <= 3; v++) {
                Tally b = worlds(n, v);
                broken[v] = b.mixed;
                if (v == 2 && n == 2) need(b.mixed == 0, "two stores: a majority of two is both, so the majority rule cannot differ");
                else need(b.mixed > 0, n + " stores: broken coordinator " + v + " should end mixed in some world");
                // worked out before the run: telling first splits exactly when all said yes and it dies after telling some but not all
                // (2^n - 2 worlds); with the decision written first, a world splits exactly when it says commit, the decision was
                // written, and some store can commit and some cannot
                long expected = 0;
                if (v == 1) expected = (1L << n) - 2;
                else {
                    int full = (1 << n) - 1;
                    for (int yes = 1; yes < full; yes++)
                        for (int heard = 0; heard <= full; heard++)
                            if (decision(v, n, yes, heard) == COMMIT) expected += 1L << n;          // 2^n stages in which the decision was written
                }
                need(b.mixed == expected, n + " stores: broken coordinator " + v + " should split " + expected + " worlds, but " + b.mixed);
                if (n == 2 && v != 2) need(b.moneyOff > 0, "two stores: broken coordinator " + v + " should make or lose money in some world");
            }
            notes.append(n + " stores: " + page.worlds + " worlds, " + page.mixed + " mixed under the rule; in doubt in " + page.blockedWorlds + " worlds; of " + page.inDoubt + " in-doubt cases deciding alone is wrong in " + page.wrongIfAbortAlone + " if it aborts and " + page.wrongIfCommitAlone + " if it commits; mixed worlds with tell-first " + broken[1] + ", majority " + broken[2] + ", silence as yes " + broken[3] + "\n");
        }

        // 5. stores with no prepare step
        long[] none0 = noPrepare(3, 0), one = noPrepare(3, 1), twoAtOnce = noPrepare(3, 2);
        need(none0[1] == 0 && none0[2] == 0, "stores that all prepare should never end mixed");
        need(one[2] == 0 && one[1] == 1, "one store that commits at once: mixed only after a crash, in 1 world, but " + one[1] + " after a crash and " + one[2] + " without");
        need(twoAtOnce[2] == 1 && twoAtOnce[1] == 4, "two stores that commit at once: mixed in 1 world with no crash and 4 after a crash, but " + twoAtOnce[2] + " and " + twoAtOnce[1]);
        notes.append("three stores, mixed worlds after a crash / with no crash: all prepare " + none0[1] + "/" + none0[2] + ", one commits at once " + one[1] + "/" + one[2] + ", two commit at once " + twoAtOnce[1] + "/" + twoAtOnce[2] + "\n");

        System.out.println("OK B-atomic-commit checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
