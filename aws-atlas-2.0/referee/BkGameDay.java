// V1 · 2026-12-22 17:39 CST
import java.util.*;

/**
 * Referee for B-game-day: the plan that is written before a drill, the timing table that the drill produces, what fixing the
 * biggest step does, and why a drill needs a failure big enough to matter and an abort rule.
 * Model: minutes after the failure is injected; all arithmetic in whole numbers (tenths of a minute where a fix cuts a step by a
 * share). A plan has four parts: a hypothesis (a limit on errors in percent and a recovery target in minutes), a blast radius (the
 * percent of production traffic exposed, 0 for a test environment), an abort condition (a signal, a threshold in percent and a number
 * of minutes in a row) and an owner for every signal that is watched; the plan watches "error rate" and "latency".
 * Bounds worked out before the first run (the run only confirms them):
 *  a. The plan. Presence of the four parts: 2^4 = 16 combinations, of which only the one with all four is accepted, and each of the
 *     other 15 is rejected with exactly the missing parts named. Values: blast radius in {-1, 0, 1, 99, 100, 101}, hypothesis in
 *     {0, 1} errors x {0, 30} target, abort in {0, 5} threshold x {0, 2} minutes in a row, owners covering none, the first, the second or
 *     both signals: 6 x 4 x 4 x 4 = 384 plans of which exactly 4 are accepted (blast radius 0, 1, 99 or 100, the one sound hypothesis,
 *     the one sound abort rule, both signals owned). An abort condition on a signal that nobody watches (queue depth) is rejected.
 *  b. The timing table. Events at minutes 0 (injected), 5 (detected), 15 (decided), 40 (restored) and 47 (verified) give steps 5, 10,
 *     25 and 7, a total of 47 = 5 + 10 + 25 + 7 and a gap of 47 - 30 = 17 (DR-165); the hypothesis of 30 minutes is not met. For targets
 *     1 to 100 the gap is always total minus target. For 2,000 seeded drills of four steps of 1 to 60 minutes the steps read back from
 *     the event times equal the steps that made them and add up to the last event.
 *  c. Fixing the biggest step. A fix cuts a step by 60 percent, so a step of s minutes saves 0.6 s, in tenths of a minute 6 s: 30, 60,
 *     150 and 42 for the four steps (3.0, 6.0, 15.0 and 4.2 minutes). The biggest step (restore, 25) gives the biggest saving and
 *     the total falls by exactly that saving: 47.0 to 32.0, a gap of 2.0, the target still missed. The biggest steps are now decide and
 *     restore at 10 each; cutting the first of them (decide) saves 6.0: 26.0, under 30, so two fixes. For 5,000 seeded vectors of four
 *     steps of 1 to 60 minutes the total falls by exactly the saving of the step fixed, and the biggest step gives a saving at least
 *     that of every other step. If a fix saved a fixed 5 minutes whatever the step, all four steps would save the same 5 and the
 *     biggest step would have no edge: the rule is a good choice when savings are in proportion, not a law.
 *  d. A failure that is big enough. 50 units of capacity; load L; k units killed leave 50 - k and lose max(0, L - (50 - k)); the
 *     hypothesis of errors under 1 percent is broken when 100 x lost > L. For L = 35 (70 percent): killing 1 loses nothing, the
 *     hypothesis is broken from k = 16 (lost 1 of 35, 2.86 percent), and a zone of 17 units loses 2 of 35 (5.71 percent). For L = 30
 *     it is broken from k = 21. For every load L = 1 to 49 killing one unit loses nothing, and only at L = 50 does it break the
 *     hypothesis (100 x 1 > 50).
 *  e. An abort rule and a blast radius. A run planned for 60 minutes (minutes 0 to 59). The error rate of those exposed is the
 *     repeating pattern 0, 1, 2 percent, with a one-minute blip of 8 percent at minute 3; the injected fault makes it 30 percent from
 *     minute 10 until the run stops. An alarm stops the run at the end of the first minute at which the rate has been over the
 *     threshold for the given number of minutes in a row. For thresholds 2 to 29 and 1 to 3 minutes in a row it stops at minute 3 if
 *     the threshold is under 8 and the number of minutes is 1 (a false stop on the blip), and otherwise at minute 10 + (minutes - 1);
 *     with a threshold of 30 or more it never stops. With the rule of 5 percent for 2 minutes in a row the fault is in place in minutes
 *     10 and 11, 2 minutes; with no rule it is in place in minutes 10 to 59, 50 minutes. Harm = exposed percent x 30 x minutes in place:
 *     100 x 30 x 50 = 150,000 with no rule, 100 x 30 x 2 = 6,000 with the rule, and with the rule at 0, 1, 10 and 100 percent of traffic
 *     0, 60, 600 and 6,000; going straight to 100 percent with no rule costs 150,000 / 60 = 2,500 times the first step into production
 *     with the rule.
 * Left out: what a rehearsal teaches the people who take part (who has the key, whether the door sticks) is not decided by code; nor
 * is how fast a real system changes after a drill, which is the reason to repeat it; the targets rest on B-recovery-objectives.
 */
public class BkGameDay {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-game-day " + why);
            System.exit(1);
        }
    }

    // ---- the plan ----
    static class Plan {
        int[] hypothesis;                 // {errors under, recovery target in minutes}; null when missing
        Integer blast;                    // percent of production traffic exposed, 0 = test environment; null when missing
        Object[] abort;                   // {signal, threshold percent, minutes in a row}; null when missing
        Map<String, String> owners;       // signal -> person; null when missing
        final List<String> signals = List.of("error rate", "latency");
    }

    /** The reasons a plan is rejected; empty means accepted. */
    static List<String> validate(Plan p) {
        List<String> why = new ArrayList<>();
        if (p.hypothesis == null) why.add("hypothesis");
        else if (p.hypothesis[0] <= 0 || p.hypothesis[1] <= 0) why.add("hypothesis numbers");
        if (p.blast == null) why.add("blast radius");
        else if (p.blast < 0 || p.blast > 100) why.add("blast radius range");
        if (p.abort == null) why.add("abort condition");
        else if ((Integer) p.abort[1] <= 0 || (Integer) p.abort[2] < 1) why.add("abort numbers");
        else if (!p.signals.contains((String) p.abort[0])) why.add("abort signal not watched");
        if (p.owners == null) why.add("owners");
        else for (String s : p.signals) if (p.owners.get(s) == null || p.owners.get(s).isEmpty()) why.add("owner of " + s);
        return why;
    }

    // ---- the timing table ----
    static int[] stepsFrom(int[] events) {
        int[] s = new int[events.length - 1];
        for (int i = 0; i < s.length; i++) s[i] = events[i + 1] - events[i];
        return s;
    }

    static int biggest(int[] steps) {           // the first of equals
        int b = 0;
        for (int i = 1; i < steps.length; i++) if (steps[i] > steps[b]) b = i;
        return b;
    }

    static int sum(int[] a) {
        int t = 0;
        for (int x : a) t += x;
        return t;
    }

    // ---- a failure that is big enough ----
    static int lost(int capacity, int load, int killed) { return Math.max(0, load - (capacity - killed)); }

    static boolean broken(int capacity, int load, int killed, int maxErrorPercent) { return 100 * lost(capacity, load, killed) > maxErrorPercent * load; }

    // ---- an abort rule ----
    /** Minute at the end of which the alarm stops the run, or -1 when it never does. */
    static int stopMinute(int[] rate, int threshold, int inARow) {
        int run = 0;
        for (int m = 0; m < rate.length; m++) {
            run = rate[m] > threshold ? run + 1 : 0;
            if (run >= inARow) return m;
        }
        return -1;
    }

    public static void main(String[] args) {
        // a. the plan
        String[] part = {"hypothesis", "blast radius", "abort condition", "owners"};
        int accepted = 0;
        for (int mask = 0; mask < 16; mask++) {
            Plan p = new Plan();
            if ((mask & 1) != 0) p.hypothesis = new int[] {1, 30};
            if ((mask & 2) != 0) p.blast = 1;
            if ((mask & 4) != 0) p.abort = new Object[] {"error rate", 5, 2};
            if ((mask & 8) != 0) p.owners = Map.of("error rate", "ana", "latency", "ben");
            List<String> expected = new ArrayList<>();
            for (int i = 0; i < 4; i++) if ((mask >> i & 1) == 0) expected.add(part[i]);
            List<String> got = validate(p);
            need(got.equals(expected), "parts present " + mask + ": the reasons should be the missing parts " + expected + ", but " + got);
            if (got.isEmpty()) accepted++;
        }
        need(accepted == 1, "exactly one of the 16 combinations of parts should be accepted, but " + accepted);
        int[] blasts = {-1, 0, 1, 99, 100, 101};
        int[][] hyps = {{0, 0}, {0, 30}, {1, 0}, {1, 30}};
        int[][] aborts = {{0, 0}, {0, 2}, {5, 0}, {5, 2}};
        int plans = 0, soundPlans = 0;
        for (int b : blasts) for (int[] h : hyps) for (int[] a : aborts) for (int o = 0; o < 4; o++) {
            Plan p = new Plan();
            p.hypothesis = h;
            p.blast = b;
            p.abort = new Object[] {"error rate", a[0], a[1]};
            Map<String, String> owners = new HashMap<>();
            if ((o & 1) != 0) owners.put("error rate", "ana");
            if ((o & 2) != 0) owners.put("latency", "ben");
            p.owners = owners;
            boolean sound = b >= 0 && b <= 100 && h[0] > 0 && h[1] > 0 && a[0] > 0 && a[1] >= 1 && o == 3;
            boolean ok = validate(p).isEmpty();
            need(ok == sound, "plan " + plans + ": accepted should be " + sound);
            plans++;
            if (ok) soundPlans++;
        }
        need(plans == 384 && soundPlans == 4, "384 plans of which 4 accepted, but " + plans + " and " + soundPlans);
        Plan unwatched = new Plan();
        unwatched.hypothesis = new int[] {1, 30};
        unwatched.blast = 1;
        unwatched.abort = new Object[] {"queue depth", 5, 2};
        unwatched.owners = Map.of("error rate", "ana", "latency", "ben");
        need(validate(unwatched).equals(List.of("abort signal not watched")), "an abort condition on a signal nobody watches should be rejected");
        notes.append("plan validator: 1 of 16 combinations of parts accepted, each of the 15 others rejected with exactly the missing parts; 4 of 384 plans with odd values accepted\n");

        // b. the timing table
        int[] events = {0, 5, 15, 40, 47};
        int[] steps = stepsFrom(events);
        need(Arrays.equals(steps, new int[] {5, 10, 25, 7}), "the steps should be 5, 10, 25 and 7, but " + Arrays.toString(steps));
        int total = events[4] - events[0];
        need(total == 47 && total == sum(steps) && total == 5 + 10 + 25 + 7, "the total should be 47");
        need(total - 30 == 17 && total > 30, "the gap to 30 should be 17");
        for (int target = 1; target <= 100; target++) need((total - target) + target == total, "gap plus target should be the total at target " + target);
        SplittableRandom rnd = new SplittableRandom(20261222L);
        for (int d = 0; d < 2_000; d++) {
            int[] made = new int[4];
            int[] ev = new int[5];
            int start = rnd.nextInt(1_000);
            ev[0] = start;
            for (int i = 0; i < 4; i++) {
                made[i] = 1 + rnd.nextInt(60);
                ev[i + 1] = ev[i] + made[i];
            }
            need(Arrays.equals(stepsFrom(ev), made) && sum(made) == ev[4] - ev[0], "drill " + d + ": the steps read back from the event times should equal the steps that made them");
        }
        notes.append("timing table: steps " + Arrays.toString(steps) + ", total " + total + " minutes against 30, gap " + (total - 30) + "\n");

        // c. fixing the biggest step (a fix cuts a step by 60 percent: saving in tenths of a minute = 6 x minutes)
        int[] tenths = {50, 100, 250, 70};
        int[] saving = new int[4];
        for (int i = 0; i < 4; i++) saving[i] = tenths[i] * 6 / 10;
        need(Arrays.equals(saving, new int[] {30, 60, 150, 42}), "the savings should be 3.0, 6.0, 15.0 and 4.2 minutes");
        int first = biggest(tenths);
        need(first == 2 && saving[first] == 150, "the biggest step should be restore and save 15.0 minutes");
        int totalTenths = sum(tenths);
        int[] after = tenths.clone();
        after[first] -= saving[first];
        need(sum(after) == totalTenths - saving[first] && sum(after) == 320 && sum(after) - 300 == 20, "after the first fix the total should be 32.0 minutes, a gap of 2.0");
        int second = biggest(after);
        need(second == 1 && after[1] == 100 && after[2] == 100, "the biggest steps should now be decide and restore at 10 each, the first of them decide");
        int[] after2 = after.clone();
        int saving2 = after2[second] * 6 / 10;
        after2[second] -= saving2;
        need(saving2 == 60 && sum(after2) == 260 && sum(after2) <= 300, "after the second fix the total should be 26.0 minutes, under 30");
        for (int v = 0; v < 5_000; v++) {
            int[] st = new int[4];
            for (int i = 0; i < 4; i++) st[i] = 10 * (1 + rnd.nextInt(60));
            int bi = biggest(st);
            int t0 = sum(st);
            for (int i = 0; i < 4; i++) {
                int sv = st[i] * 6 / 10;
                int[] fixed = st.clone();
                fixed[i] -= sv;
                need(sum(fixed) == t0 - sv, "the total should fall by exactly the saving of the step fixed");
                need(st[bi] * 6 / 10 >= sv, "the biggest step should give a saving at least that of every other step");
            }
        }
        int[] flat = {5, 5, 5, 5};
        for (int i = 0; i < 4; i++) flat[i] = Math.min(steps[i], 5);
        need(Arrays.equals(flat, new int[] {5, 5, 5, 5}), "a fix of a fixed 5 minutes should save the same from all four steps, so the biggest step has no edge");
        notes.append("fixing the biggest step (restore) saves 15.0 minutes: 47.0 to 32.0; then decide saves 6.0: 26.0, so two fixes; with a fixed saving of 5 minutes all four steps tie\n");

        // d. a failure that is big enough
        int[] loads = {35, 30};
        int[] firstBroken = new int[2];
        for (int li = 0; li < 2; li++) {
            int load = loads[li];
            int fb = -1;
            for (int k = 0; k <= 50; k++) {
                boolean br = broken(50, load, k, 1);
                if (br && fb < 0) fb = k;
                if (fb >= 0) need(br, "load " + load + ": once broken, a bigger failure should stay broken (k = " + k + ")");
                else need(!br, "load " + load + ": below the first broken k the hypothesis should hold (k = " + k + ")");
            }
            firstBroken[li] = fb;
        }
        need(firstBroken[0] == 16 && firstBroken[1] == 21, "the hypothesis should break from 16 killed at load 35 and 21 at load 30, but " + Arrays.toString(firstBroken));
        need(lost(50, 35, 1) == 0 && lost(50, 35, 16) == 1 && lost(50, 35, 17) == 2, "killing 1 should lose nothing at load 35, 16 should lose 1 and a zone of 17 should lose 2");
        for (int load = 1; load <= 49; load++) need(lost(50, load, 1) == 0 && !broken(50, load, 1, 1), "killing one unit at load " + load + " should lose nothing");
        need(lost(50, 50, 1) == 1 && broken(50, 50, 1, 1), "at load 50 killing one unit should break the hypothesis");
        notes.append("big enough failure: at load 35 of 50 units killing 1 loses nothing, the hypothesis breaks from 16 killed, a zone of 17 loses 2 of 35 (" + String.format("%.2f", 200.0 / 35) + " percent); at load 30 from " + firstBroken[1] + "; one unit matters only at full load\n");

        // e. an abort rule and a blast radius
        int[] rate = new int[60];
        for (int m = 0; m < 60; m++) rate[m] = m % 3;
        rate[3] = 8;
        for (int m = 10; m < 60; m++) rate[m] = 30;
        for (int threshold = 2; threshold <= 29; threshold++) {
            for (int inARow = 1; inARow <= 3; inARow++) {
                int expected = (inARow == 1 && threshold < 8) ? 3 : 10 + (inARow - 1);
                need(stopMinute(rate, threshold, inARow) == expected, "threshold " + threshold + ", " + inARow + " in a row: the run should stop at minute " + expected + ", but " + stopMinute(rate, threshold, inARow));
            }
        }
        for (int inARow = 1; inARow <= 3; inARow++) need(stopMinute(rate, 30, inARow) == -1 && stopMinute(rate, 45, inARow) == -1, "a threshold of 30 or more should never stop the run");
        int stop = stopMinute(rate, 5, 2);
        need(stop == 11, "the rule of 5 percent for 2 minutes in a row should stop the run at minute 11, but " + stop);
        int inPlaceWithRule = stop - 10 + 1, inPlaceWithout = 60 - 10;
        need(inPlaceWithRule == 2 && inPlaceWithout == 50, "the fault should be in place for 2 minutes with the rule and 50 without");
        long harmWithout = 100L * 30 * inPlaceWithout, harmWith = 100L * 30 * inPlaceWithRule;
        need(harmWithout == 150_000L && harmWith == 6_000L && harmWithout / harmWith == 25, "harm at 100 percent should be 150,000 without the rule and 6,000 with it");
        long[] stageHarm = new long[4];
        int[] stagePercent = {0, 1, 10, 100};
        for (int i = 0; i < 4; i++) stageHarm[i] = (long) stagePercent[i] * 30 * inPlaceWithRule;
        need(Arrays.equals(stageHarm, new long[] {0, 60, 600, 6_000}), "harm with the rule at 0, 1, 10 and 100 percent should be 0, 60, 600 and 6,000, but " + Arrays.toString(stageHarm));
        need(harmWithout / stageHarm[1] == 2_500 && harmWithout % stageHarm[1] == 0, "going straight to 100 percent with no rule should cost 2,500 times the first step with the rule");
        notes.append("abort rule (5 percent for 2 minutes in a row) stops the run at minute " + stop + ": fault in place " + inPlaceWithRule + " minutes against " + inPlaceWithout + "; harm " + harmWithout + " (100 percent, no rule) against " + stageHarm[1] + " (1 percent, rule): " + harmWithout / stageHarm[1] + " times\n");

        System.out.println("OK B-game-day checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
