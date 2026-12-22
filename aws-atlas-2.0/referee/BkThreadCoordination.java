// V1 · 2026-12-22 12:42 CST
import java.util.*;

/**
 * Referee for B-thread-coordination. The page: two threads that each read a counter at 7, add one and write 8 have lost an increment; a lock
 * lets one thread at a time into the code; a thread that must wait sleeps on a signal; two threads that take two locks in opposite orders each
 * wait for the other forever (take them in one fixed order, LC-1226); a thread that waits for a signal sent before it began to wait sleeps for
 * good; with a share s held under the lock n threads are at most 1 / s times faster (Q08), 2 times for s = 0.5; "a lock taken often becomes the
 * speed limit" (Cost: waiting).
 * Models. Two threads run programs of steps; a schedule picks, at every step, one thread that can run. A thread whose next step takes a held
 * lock cannot run; a thread asleep cannot run until a notify wakes it (a notify with nobody asleep is lost). The paths of the tree of choices are
 * the schedules; the second figure is the chance of an outcome when every thread that can run is equally likely to be picked. One lock
 * for n threads: a thread works (1 - s) outside, holds the lock for s, the lock is first come first served, one cycle unloaded takes 1.
 *
 * Worked out by hand before any run:
 *  1. Lost update. Thread i reads the counter (R) and writes the value + 1 (W); the counter starts at 7. The 6 interleavings of R1 W1 and
 *     R2 W2: R1 W1 R2 W2 and R2 W2 R1 W1 end at 9; the other 4 have both reads before the first write and end at 8. With a lock around each
 *     thread's read and write the only schedules are those 2 (one thread, then the other): 9 in both. With equal chances: R1 first, then W1 (1/2)
 *     gives 9 and R2 (1/2) gives 8, so 8 comes up in 1/2 of the runs.
 *  2. Two locks, thread 1 locks A then B, thread 2 locks B then A (each unlocks afterwards). Count the schedules by hand over the states (i, j) of
 *     steps done; thread 1 holds A for i = 1..3 and B for i = 2, thread 2 holds B for j = 1..3 and A for j = 2: from (1, 1) neither can move (thread 1 wants
 *     B, thread 2 wants A): a deadlock. Counting paths backwards gives 6 schedules in all, 2 of them end in (1, 1). With equal chances: the first
 *     move takes A or B (1/2 each), say A; then thread 1 takes B (1/2, it finishes) or thread 2 takes B (1/2, deadlock): 1/2 of the runs. Both threads
 *     locking A then B: the second thread cannot start until the first has unlocked A: 2 schedules, none deadlocks, chance 0.
 *  3. A lost signal. The waiter checks a flag (W1; if it is set it is done, else it goes on) and then sleeps (W2); the signaler sets the flag (S1)
 *     and notifies (S2). By hand, the paths: W1 W2 S1 S2 (the notify wakes it); W1 S1 W2 S2 (wakes); W1 S1 S2 W2 (the notify finds nobody asleep, and
 *     the waiter then sleeps for good); S1 W1 S2 (done, the flag was set); S1 S2 W1 (done): 5 schedules, 1 stuck; with equal chances
 *     1/2 x 1/2 x 1/2 = 1/8. With the check and the sleep done in one step under the lock, the signaler's two steps cannot fall between them:
 *     2 schedules, none stuck.
 *  4. One lock, n threads, hold share s, one cycle unloaded is 1. While n s <= 1 the lock is idle part of the time and nobody waits: the speed-up
 *     is n. Once n s > 1 the lock is busy all the time and does one cycle in s: the speed-up stops at 1 / s and a thread's cycle takes n s, so it
 *     waits n s - 1. s = 0.5: speed-ups 1, 2, 2, 2 for n = 1, 2, 4, 8; at n = 8 a cycle takes 4, the wait is 3, 75 percent of the time. s = 0.1:
 *     5, 10, 10 for n = 5, 10, 20; at n = 20 a cycle takes 2, the wait is 1, 50 percent. I allow 1 percent for the start-up.
 */
public class BkThreadCoordination {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-thread-coordination " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    // ---- 1. lost update: steps 0 = read, 1 = write (value read + 1) of two threads
    static void counter(int[] pc, int[] seen, int value, int lockHolder, boolean locked, int[] tally) {
        boolean any = false;
        for (int t = 0; t < 2; t++) {
            if (pc[t] == 2) continue;
            if (locked && pc[t] == 0 && lockHolder != -1 && lockHolder != t) continue;   // the other thread holds the lock
            any = true;
            int[] pc2 = pc.clone(), seen2 = seen.clone();
            int value2 = value, holder2 = lockHolder;
            if (locked && pc[t] == 0) holder2 = t;
            if (pc[t] == 0) seen2[t] = value;
            else {
                value2 = seen[t] + 1;
                if (locked) holder2 = -1;
            }
            pc2[t]++;
            counter(pc2, seen2, value2, holder2, locked, tally);
        }
        if (!any) {
            tally[0]++;
            if (value == 8) tally[1]++;
            if (value == 9) tally[2]++;
        }
    }

    static int[] lostUpdate(boolean locked) {
        int[] tally = new int[3];   // schedules, ending at 8, ending at 9
        counter(new int[2], new int[2], 7, -1, locked, tally);
        return tally;
    }

    // ---- 2. two locks: a program is a list of +1 lock A, +2 lock B, -1 unlock A, -2 unlock B
    static double[] lockTree(int[][] prog, int[] pc, int[] owner) {   // {schedules, deadlocked schedules, chance of deadlock with equal chances}
        double paths = 0, dead = 0, chance = 0;
        int runnable = 0;
        List<double[]> kids = new ArrayList<>();
        for (int t = 0; t < 2; t++) {
            if (pc[t] == prog[t].length) continue;
            int step = prog[t][pc[t]];
            if (step > 0 && owner[step - 1] != -1) continue;
            runnable++;
            int[] pc2 = pc.clone(), owner2 = owner.clone();
            owner2[Math.abs(step) - 1] = step > 0 ? t : -1;
            pc2[t]++;
            kids.add(lockTree(prog, pc2, owner2));
        }
        if (runnable == 0) {
            boolean done = pc[0] == prog[0].length && pc[1] == prog[1].length;
            return new double[]{1, done ? 0 : 1, done ? 0 : 1};
        }
        for (double[] k : kids) {
            paths += k[0];
            dead += k[1];
            chance += k[2] / runnable;
        }
        return new double[]{paths, dead, chance};
    }

    // ---- 3. lost signal: waiter pc 0 = check, 1 = sleep, 2 = asleep, 3 = done; signaler pc 0 = set, 1 = notify, 2 = done
    static double[] signal(int w, int s, boolean flag, boolean atomic) {
        List<double[]> kids = new ArrayList<>();
        // under the lock the check and the sleep are one step, and so are the set and the notify
        if (w == 0 || w == 1) {
            int w2, s2 = s;
            boolean f2 = flag;
            if (w == 0) {
                if (flag) w2 = 3;
                else w2 = atomic ? 2 : 1;
            } else w2 = 2;
            kids.add(signal(w2, s2, f2, atomic));
        }
        if (s == 0 || s == 1) {
            int s2, w2 = w;
            boolean f2 = flag;
            if (s == 0) {
                f2 = true;
                if (atomic) { s2 = 2; if (w == 2) w2 = 3; }   // set and notify together
                else s2 = 1;
            } else {
                s2 = 2;
                if (w == 2) w2 = 3;   // wakes a sleeper; with nobody asleep the notify is lost
            }
            kids.add(signal(w2, s2, f2, atomic));
        }
        if (kids.isEmpty()) {
            boolean stuck = (w == 2);
            return new double[]{1, stuck ? 1 : 0, stuck ? 1 : 0};
        }
        double paths = 0, stuck = 0, chance = 0;
        for (double[] k : kids) {
            paths += k[0];
            stuck += k[1];
            chance += k[2] / kids.size();
        }
        return new double[]{paths, stuck, chance};
    }

    // ---- 4. one lock for n threads, first come first served
    /** Returns {cycles a unit of time, mean wait a cycle} measured in the window from 200 to 2,200. */
    static double[] oneLock(int n, double s) {
        double[] ready = new double[n];
        double lockFree = 0, wait = 0;
        long cycles = 0;
        final double FROM = 200, TO = 2200;
        while (true) {
            int pick = 0;
            for (int t = 1; t < n; t++) if (ready[t] < ready[pick]) pick = t;
            double at = Math.max(ready[pick], lockFree);
            if (at >= TO) break;
            if (at >= FROM) {
                cycles++;
                wait += at - ready[pick];
            }
            lockFree = at + s;
            ready[pick] = lockFree + (1 - s);
        }
        return new double[]{cycles / (TO - FROM), wait / cycles};
    }

    public static void main(String[] args) {
        // 1. the counter
        int[] free = lostUpdate(false), held = lostUpdate(true);
        need(free[0] == 6 && free[1] == 4 && free[2] == 2, "without a lock: 6 schedules, 4 end at 8 and 2 at 9, but " + Arrays.toString(free));
        need(held[0] == 2 && held[1] == 0 && held[2] == 2, "with a lock: 2 schedules, both end at 9, but " + Arrays.toString(held));
        notes.append(String.format("counter 7, two threads add one: %d schedules, %d end at 8 (lost increment), %d at 9; with a lock %d schedules, all end at 9%n", free[0], free[1], free[2], held[0]));

        // 2. two locks
        int[][] opposite = {{1, 2, -2, -1}, {2, 1, -1, -2}}, same = {{1, 2, -2, -1}, {1, 2, -2, -1}};
        double[] opp = lockTree(opposite, new int[2], new int[]{-1, -1}), one = lockTree(same, new int[2], new int[]{-1, -1});
        need(opp[0] == 6 && opp[1] == 2 && near(opp[2], 0.5, 1e-12), "opposite orders: 6 schedules, 2 deadlock, chance 1/2, but " + Arrays.toString(opp));
        need(one[0] == 2 && one[1] == 0 && one[2] == 0, "one order: 2 schedules, none deadlocks, but " + Arrays.toString(one));
        notes.append(String.format("two locks: opposite orders %.0f schedules, %.0f deadlock, chance %.3f with equal chances; one order %.0f schedules, %.0f deadlock%n", opp[0], opp[1], opp[2], one[0], one[1]));

        // 3. the signal
        double[] sep = signal(0, 0, false, false), atomic = signal(0, 0, false, true);
        need(sep[0] == 5 && sep[1] == 1 && near(sep[2], 0.125, 1e-12), "check and sleep apart: 5 schedules, 1 sleeps for good, chance 1/8, but " + Arrays.toString(sep));
        need(atomic[0] == 2 && atomic[1] == 0, "check and sleep together: 2 schedules, none sleeps for good, but " + Arrays.toString(atomic));
        notes.append(String.format("signal sent before the wait: %.0f schedules, %.0f sleeps for good, chance %.3f; check and sleep as one step %.0f schedules, %.0f stuck%n", sep[0], sep[1], sep[2], atomic[0], atomic[1]));

        // 4. one lock
        double[] ns = {1, 2, 4, 8};
        boolean half = true;
        double[] su = new double[4];
        for (int k = 0; k < 4; k++) {
            su[k] = oneLock((int) ns[k], 0.5)[0];
            if (!near(su[k], new double[]{1, 2, 2, 2}[k], 0.01 * new double[]{1, 2, 2, 2}[k])) half = false;
        }
        need(half, "s = 0.5: speed-ups 1, 2, 2, 2 for 1, 2, 4, 8 threads, but " + Arrays.toString(su));
        double[] tenth = {oneLock(5, 0.1)[0], oneLock(10, 0.1)[0], oneLock(20, 0.1)[0]};
        need(near(tenth[0], 5, 0.05) && near(tenth[1], 10, 0.1) && near(tenth[2], 10, 0.1), "s = 0.1: speed-ups 5, 10, 10 for 5, 10, 20 threads, but " + Arrays.toString(tenth));
        double worst = 0;
        for (int n = 1; n <= 64; n++) {
            worst = Math.max(worst, oneLock(n, 0.5)[0] / 2.0);
            worst = Math.max(worst, oneLock(n, 0.1)[0] / 10.0);
        }
        need(worst <= 1.001, "no number of threads should beat 1 / s times, but the largest ratio is " + worst);
        double w8 = oneLock(8, 0.5)[1], w20 = oneLock(20, 0.1)[1];
        need(near(w8 / (1 + w8), 0.75, 0.01) && near(w20 / (1 + w20), 0.5, 0.01), "waiting share: 75 percent at 8 threads with s = 0.5 and 50 percent at 20 threads with s = 0.1, but " + w8 / (1 + w8) + " and " + w20 / (1 + w20));
        need(1 / 0.5 == 2.0, "1 / s with s = 0.5 is 2");
        notes.append(String.format("one lock, s = 0.5: speed-up %.2f %.2f %.2f %.2f for 1 2 4 8 threads; s = 0.1: %.2f %.2f %.2f for 5 10 20; largest speed-up over 1 / s for 1 to 64 threads %.4f; waiting %.1f percent (8 threads, s = 0.5) and %.1f percent (20 threads, s = 0.1)%n",
                su[0], su[1], su[2], su[3], tenth[0], tenth[1], tenth[2], worst, 100 * w8 / (1 + w8), 100 * w20 / (1 + w20)));

        System.out.println("OK B-thread-coordination checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
