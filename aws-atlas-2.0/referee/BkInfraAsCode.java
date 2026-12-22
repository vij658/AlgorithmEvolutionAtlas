// V1 · 2026-12-22 17:06 CST
import java.math.BigDecimal;
import java.util.*;
import java.util.function.UnaryOperator;

/**
 * Referee for B-infra-as-code: a file that states the wanted state, an applier that works out the difference, and the
 * arithmetic of doing the same thing by hand.
 * Model: a state maps resource names to settings (name to whole number); the file is a state and so is the world. The plan
 * lists one action for each resource to create or delete and one for each setting to set or unset; apply runs the plan.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Every world against every file over three resources a, b, c, each absent or holding two settings p, q of 0 or 1 (five
 *     states each, so 125 worlds and 125 files, 15,625 pairs). For one resource the cost of getting from one state to
 *     another is: absent to absent 0 (1 pair); absent to present or the reverse 1 (4 + 4 = 8 pairs); present to present the
 *     number of settings that differ, 0 for 4 pairs, 1 for 8, 2 for 4. So one resource has 5 pairs of cost 0, 16 of cost 1 and
 *     4 of cost 2: 5 + 16 z + 4 z^2, and three resources give (5 + 16 z + 4 z^2)^3 = 125 + 1,200 z + 4,140 z^2 + 6,016 z^3 +
 *     3,312 z^4 + 768 z^5 + 64 z^6. The plans over the 15,625 pairs must therefore have 125, 1,200, 4,140, 6,016, 3,312, 768
 *     and 64 actions' worth of size 0 to 6, 45,000 actions in all (3 x 24 x 625). In every pair one apply makes the world
 *     equal to the file whatever the world was (the dish comes out the same each time), a second apply does nothing, the plan
 *     before it is what it did, and the resources it names are exactly the ones that differ: nothing else is written.
 *  b. A broken variant, so that the check can fail. A script that makes one more of each named thing every time it runs,
 *     over the 8 scripts that use some of three steps, is unchanged by a second run only when it is empty (1 of 8), while the
 *     wanted-state apply of the same names is unchanged by a second run in all 8.
 *  c. A hand change to a world that was built from a file: one setting changed (2 per present resource) or one resource
 *     deleted (1 per present resource). A resource is present in 4 x 5 x 5 = 100 of the 125 files, so the present resources
 *     over all files number 3 x 100 = 300 and the hand changes 3 x 300 = 900. In each the plan has exactly one action (set or
 *     create), the next apply reverts the change, and if the same change is copied into the file the plan is empty and the
 *     next apply keeps it.
 *  d. Creation order. Resources that refer to one another must be made after the ones they refer to and removed before them.
 *     Over every directed graph of n = 1, 2, 3, 4 resources (1, 4, 64, 4,096 graphs with no resource referring to itself), a
 *     greedy order exists exactly when some order of all n resources exists (brute force over the n! orders), and the
 *     graphs for which one exists number a(1..4) = 1, 3, 25, 543, the count of labelled acyclic graphs by the recurrence
 *     a(m) = sum over k of (-1)^(k+1) C(m, k) 2^(k(m-k)) a(m-k): a(2) = 2 x 2 x 1 - 1 = 3, a(3) = 3 x 4 x 3 - 3 x 4 x 1 + 1 =
 *     25, a(4) = 4 x 8 x 25 - 6 x 16 x 3 + 4 x 8 x 1 - 1 = 543. The greedy order puts every resource after what it refers
 *     to; reversed it puts every resource before what it refers to.
 *  e. The page's numbers. n x p = 2,000 x 0.001 = 2 slips; 0.999^2,000 = e^(2,000 x ln 0.999) = e^-2.0010007 = 0.135200
 *     (13.5 percent all right), so at least one wrong is 100 x (1 - 0.1352000) = 86.48000746 percent (DR-166, 86.5 on the
 *     page); an exact product of 2,000 factors of 0.999 agrees with the library power to 1e-12; the Poisson shortcut e^-2 =
 *     0.1353353 is off by about e^-2 x n x p^2 / 2 = 0.000135, under 0.0002. A seeded run of 10,000 estates of 2,000 hand-set
 *     settings: estates with at least one slip number 10,000 x 0.8648001 = 8,648.0 with a standard deviation of
 *     sqrt(10,000 x 0.8648 x 0.1352) = 34.2, so within 6 x 34.2 = 205 of it; all slips number 20,000,000 x 0.001 = 20,000 with
 *     a standard deviation of sqrt(19,980) = 141.4, so within 848 of it.
 *  f. One file, ten environments. A file of 20 resources of 10 settings is 200 settings, a tenth of the 2,000: its
 *     expected slips are 200 x 0.001 = 0.2 against 2, and 0.999^200 = 0.81865 of files have none (a seeded run of 10,000 files:
 *     2,000 slips +- 6 x sqrt(1,998) = 268; 8,186.5 clean files +- 6 x sqrt(10,000 x 0.81865 x 0.18135) = 231). For a slip in
 *     any one of the 200 settings (each position in turn), ten environments built from the file are identical, each differs
 *     from the intent in exactly that one setting, and one edit of the file makes every one of the ten plans a single action
 *     and every one of the ten equal to the intent after the next apply.
 * Left out: that a real tool cannot always change a resource in place, how well a review catches a slip, and the cost of
 * keeping the files in step with the world.
 */
public class BkInfraAsCode {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-infra-as-code " + why);
            System.exit(1);
        }
    }

    /** A state: resource name to (setting name to value). The file is a state, so is the world. */
    static class State extends TreeMap<String, TreeMap<String, Integer>> {
        State() { }
        State(Map<String, TreeMap<String, Integer>> other) {                       // a deep copy
            for (Map.Entry<String, TreeMap<String, Integer>> e : other.entrySet()) put(e.getKey(), new TreeMap<>(e.getValue()));
        }
    }

    /** What would change: one action for each resource to create or delete, one for each setting to set or unset. */
    static List<String> plan(Map<String, TreeMap<String, Integer>> file, Map<String, TreeMap<String, Integer>> world) {
        List<String> actions = new ArrayList<>();
        TreeSet<String> names = new TreeSet<>(file.keySet());
        names.addAll(world.keySet());
        for (String r : names) {
            TreeMap<String, Integer> f = file.get(r), w = world.get(r);
            if (f != null && w == null) actions.add("create " + r);
            else if (f == null) actions.add("delete " + r);
            else {
                TreeSet<String> settings = new TreeSet<>(f.keySet());
                settings.addAll(w.keySet());
                for (String s : settings) {
                    Integer fv = f.get(s), wv = w.get(s);
                    if (fv != null && !fv.equals(wv)) actions.add("set " + r + "." + s);
                    else if (fv == null && wv != null) actions.add("unset " + r + "." + s);
                }
            }
        }
        return actions;
    }

    /** Runs the plan on the world and returns what it did, in order. */
    static List<String> apply(Map<String, TreeMap<String, Integer>> file, State world) {
        List<String> actions = plan(file, world);
        for (String a : actions) {
            String[] parts = a.split(" ", 2);
            String target = parts[1];
            if (parts[0].equals("create")) world.put(target, new TreeMap<>(file.get(target)));
            else if (parts[0].equals("delete")) world.remove(target);
            else {
                int dot = target.indexOf('.');
                String r = target.substring(0, dot), s = target.substring(dot + 1);
                if (parts[0].equals("set")) world.get(r).put(s, file.get(r).get(s)); else world.get(r).remove(s);
            }
        }
        return actions;
    }

    /** The resources that an action list names. */
    static Set<String> mentioned(List<String> actions) {
        Set<String> out = new TreeSet<>();
        for (String a : actions) {
            String t = a.split(" ", 2)[1];
            int dot = t.indexOf('.');
            out.add(dot < 0 ? t : t.substring(0, dot));
        }
        return out;
    }

    /** The resources whose state differs between two states, by direct comparison. */
    static Set<String> differing(Map<String, TreeMap<String, Integer>> x, Map<String, TreeMap<String, Integer>> y) {
        TreeSet<String> names = new TreeSet<>(x.keySet());
        names.addAll(y.keySet());
        Set<String> out = new TreeSet<>();
        for (String r : names) if (!Objects.equals(x.get(r), y.get(r))) out.add(r);
        return out;
    }

    /** Three resources, each absent or holding settings p and q of 0 or 1: 5 x 5 x 5 = 125 states. */
    static State decode(int code) {
        State s = new State();
        for (String name : new String[] {"a", "b", "c"}) {
            int d = code % 5;
            code /= 5;
            if (d == 0) continue;
            TreeMap<String, Integer> m = new TreeMap<>();
            m.put("p", (d - 1) & 1);
            m.put("q", ((d - 1) >> 1) & 1);
            s.put(name, m);
        }
        return s;
    }

    static <S> boolean idempotent(UnaryOperator<S> op, S start) {
        S once = op.apply(start);
        return once.equals(op.apply(once));
    }

    /** One change made by hand to a world that was built from the file. */
    static void drift(State file, State hand, String expected) {
        need(plan(file, hand).equals(Collections.singletonList(expected)), "a single hand change should show up as exactly '" + expected + "' in the plan");
        State reverted = new State(hand);
        apply(file, reverted);
        need(reverted.equals(file) && !reverted.equals(hand), "the next apply should revert the hand change ('" + expected + "')");
        State fileWithFix = new State(hand);                                         // the hand fix copied into the file the same day
        need(plan(fileWithFix, hand).isEmpty(), "with the hand fix copied into the file the plan should be empty");
        State kept = new State(hand);
        apply(fileWithFix, kept);
        need(kept.equals(hand) && !kept.equals(file), "with the hand fix in the file the next apply should keep it");
    }

    // creation order of resources that refer to one another: needs[i] is the set (bits) of resources that i refers to
    static int[] order(int n, int[] needs) {
        int done = 0, k = 0;
        int[] out = new int[n];
        while (k < n) {
            int pick = -1;
            for (int i = 0; i < n && pick < 0; i++) if ((done >> i & 1) == 0 && (needs[i] & ~done) == 0) pick = i;
            if (pick < 0) return null;                                              // they refer to each other in a circle
            out[k++] = pick;
            done |= 1 << pick;
        }
        return out;
    }

    /** true when, in this order, every resource comes after everything it refers to (or before it, when 'after' is false). */
    static boolean valid(int[] ord, int[] needs, boolean after) {
        int[] pos = new int[ord.length];
        for (int k = 0; k < ord.length; k++) pos[ord[k]] = k;
        for (int i = 0; i < ord.length; i++)
            for (int j = 0; j < ord.length; j++)
                if ((needs[i] >> j & 1) == 1 && (after ? pos[j] >= pos[i] : pos[j] <= pos[i])) return false;
        return true;
    }

    static void permutations(int[] cur, int k, List<int[]> out) {
        if (k == cur.length) { out.add(cur.clone()); return; }
        for (int i = k; i < cur.length; i++) {
            int t = cur[k]; cur[k] = cur[i]; cur[i] = t;
            permutations(cur, k + 1, out);
            t = cur[k]; cur[k] = cur[i]; cur[i] = t;
        }
    }

    static long binom(int n, int k) {
        long r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }

    public static void main(String[] args) {
        // a. every world against every file
        int[] hist = new int[7];
        long sizeTotal = 0, pairs = 0;
        for (int fc = 0; fc < 125; fc++) {
            State file = decode(fc);
            for (int wc = 0; wc < 125; wc++) {
                State world = decode(wc), before = new State(world);
                List<String> pl = plan(file, world);
                need(world.equals(before), "the plan should not change the world");
                need(pl.size() <= 6, "a plan over three resources of two settings should have at most 6 actions");
                List<String> log = apply(file, world);
                need(log.equals(pl), "apply should do exactly what the plan said (file " + fc + ", world " + wc + ")");
                need(world.equals(file), "after one apply the world should equal the file (file " + fc + ", world " + wc + ")");
                List<String> second = apply(file, world);
                need(second.isEmpty() && world.equals(file), "a second apply should do nothing");
                need(plan(file, world).isEmpty(), "the plan after an apply should be empty");
                Set<String> diff = differing(file, before);
                need(mentioned(pl).equals(diff) && differing(before, world).equals(diff), "the plan and the writes should touch exactly the resources that differ");
                hist[pl.size()]++;
                sizeTotal += pl.size();
                pairs++;
            }
        }
        int[] derived = {125, 1_200, 4_140, 6_016, 3_312, 768, 64};
        need(pairs == 15_625, "there should be 125 x 125 pairs");
        need(Arrays.equals(hist, derived), "the plan sizes over all pairs should be 125, 1,200, 4,140, 6,016, 3,312, 768, 64, but " + Arrays.toString(hist));
        need(sizeTotal == 45_000, "the actions over all pairs should number 45,000, but " + sizeTotal);
        notes.append("15,625 file and world pairs: plan sizes 0 to 6 number " + Arrays.toString(hist) + ", " + sizeTotal + " actions in all\n");

        // b. a broken variant: a script instead of a wanted state
        String[] steps = {"web", "db", "cache"};
        int scriptSame = 0, fileSame = 0;
        for (int mask = 0; mask < 8; mask++) {
            final List<String> script = new ArrayList<>();
            final State file = new State();
            for (int i = 0; i < 3; i++) {
                if ((mask >> i & 1) == 0) continue;
                script.add(steps[i]);
                TreeMap<String, Integer> m = new TreeMap<>();
                m.put("size", 1);
                file.put(steps[i], m);
            }
            UnaryOperator<TreeMap<String, Integer>> run = w -> {
                TreeMap<String, Integer> c = new TreeMap<>(w);
                for (String s : script) c.merge(s, 1, Integer::sum);                  // make one more of this
                return c;
            };
            UnaryOperator<State> declare = w -> {
                State c = new State(w);
                apply(file, c);
                return c;
            };
            if (idempotent(run, new TreeMap<>())) scriptSame++;
            if (idempotent(declare, new State())) fileSame++;
        }
        need(scriptSame == 1, "only the empty script should be unchanged by a second run, but " + scriptSame + " of 8 were");
        need(fileSame == 8, "the wanted state should be unchanged by a second apply in all 8 cases, but " + fileSame);
        notes.append("scripts unchanged by a second run: " + scriptSame + " of 8; wanted-state applies unchanged: " + fileSame + " of 8\n");

        // c. changes made by hand
        int changes = 0;
        for (int fc = 0; fc < 125; fc++) {
            State file = decode(fc);
            for (String r : file.keySet()) {
                for (String s : new String[] {"p", "q"}) {
                    State hand = new State(file);
                    hand.get(r).put(s, 1 - file.get(r).get(s));
                    drift(file, hand, "set " + r + "." + s);
                    changes++;
                }
                State hand = new State(file);
                hand.remove(r);
                drift(file, hand, "create " + r);
                changes++;
            }
        }
        need(changes == 900, "there should be 900 single hand changes, but " + changes);
        notes.append(changes + " single hand changes: each shows as one action, is reverted by the next apply, and is kept once it is copied into the file\n");

        // d. creation order
        long[] a = new long[5];
        a[0] = 1;
        for (int m = 1; m <= 4; m++) {
            long sum = 0;
            for (int k = 1; k <= m; k++) sum += (k % 2 == 1 ? 1 : -1) * binom(m, k) * (1L << (k * (m - k))) * a[m - k];
            a[m] = sum;
        }
        need(a[1] == 1 && a[2] == 3 && a[3] == 25 && a[4] == 543, "the recurrence should give 1, 3, 25, 543, but " + Arrays.toString(a));
        for (int n = 1; n <= 4; n++) {
            List<int[]> perms = new ArrayList<>();
            int[] id = new int[n];
            for (int i = 0; i < n; i++) id[i] = i;
            permutations(id, 0, perms);
            int slots = n * (n - 1);
            int[] user = new int[slots], target = new int[slots];
            int idx = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j) { user[idx] = i; target[idx] = j; idx++; }
            long acyclic = 0;
            for (int g = 0; g < (1 << slots); g++) {
                int[] needs = new int[n];
                for (int e = 0; e < slots; e++) if ((g >> e & 1) == 1) needs[user[e]] |= 1 << target[e];
                boolean brute = false;
                for (int[] perm : perms) if (valid(perm, needs, true)) { brute = true; break; }
                int[] ord = order(n, needs);
                need((ord != null) == brute, "n=" + n + " graph " + g + ": an order should exist exactly when brute force finds one");
                if (ord == null) continue;
                acyclic++;
                need(valid(ord, needs, true), "n=" + n + " graph " + g + ": every resource should be created after what it refers to");
                int[] rev = new int[n];
                for (int k = 0; k < n; k++) rev[k] = ord[n - 1 - k];
                need(valid(rev, needs, false), "n=" + n + " graph " + g + ": every resource should be removed before what it refers to");
            }
            need(acyclic == a[n], "n=" + n + ": " + acyclic + " graphs with an order, but the recurrence gives " + a[n]);
            notes.append(n + " resources: " + (1 << slots) + " graphs, " + acyclic + " with an order\n");
        }

        // e. the page's numbers
        double q = 0.999;
        int n = 2_000;
        need(Math.abs(n * 0.001 - 2.0) < 1e-12, "n x p should be 2");
        BigDecimal exact = BigDecimal.ONE, factor = new BigDecimal("0.999");
        for (int i = 0; i < n; i++) exact = exact.multiply(factor);
        double allRight = Math.pow(q, n);
        need(Math.abs(exact.doubleValue() - allRight) < 1e-12, "the exact product and the library power should agree");
        need(Math.abs(allRight - 0.1352000) < 1e-6 && Math.round(allRight * 1000) == 135, "all 2,000 right should be 13.5 percent, but " + allRight);
        need(Math.abs(100 * (1 - allRight) - 86.48000746) < 1e-6, "at least one wrong should be 86.48000746 percent (DR-166), but " + 100 * (1 - allRight));
        need(Math.abs(allRight - Math.exp(-2)) < 0.0002, "the Poisson shortcut should be within 0.0002");
        SplittableRandom rnd = new SplittableRandom(20261222L);
        int estates = 10_000;
        long anyWrong = 0, slips = 0;
        for (int i = 0; i < estates; i++) {
            int wrong = 0;
            for (int j = 0; j < n; j++) if (rnd.nextDouble() < 0.001) wrong++;
            if (wrong > 0) anyWrong++;
            slips += wrong;
        }
        double pAny = 1 - allRight;
        need(Math.abs(anyWrong - estates * pAny) <= 6 * Math.sqrt(estates * pAny * (1 - pAny)), "estates with a slip: " + anyWrong + " should be within six standard deviations of " + estates * pAny);
        need(Math.abs(slips - (double) estates * n * 0.001) <= 6 * Math.sqrt((double) estates * n * 0.001 * 0.999), "all slips: " + slips + " should be within six standard deviations of " + (double) estates * n * 0.001);
        notes.append("hand-set estates: " + anyWrong + " of " + estates + " with at least one slip (mean " + String.format("%.1f", estates * pAny) + ", six sd " + String.format("%.0f", 6 * Math.sqrt(estates * pAny * (1 - pAny))) + "), " + slips + " slips in all (mean 20,000)\n");

        // f. one file, ten environments
        int files = 10_000, perFile = 200;
        long fileSlips = 0, cleanFiles = 0;
        for (int i = 0; i < files; i++) {
            int wrong = 0;
            for (int j = 0; j < perFile; j++) if (rnd.nextDouble() < 0.001) wrong++;
            if (wrong == 0) cleanFiles++;
            fileSlips += wrong;
        }
        double pClean = Math.pow(q, perFile);
        need(Math.abs((double) n * 0.001 / (perFile * 0.001) - 10) < 1e-9, "a file of 200 settings should expect a tenth of the slips of 2,000 by hand");
        need(Math.abs(cleanFiles - files * pClean) <= 6 * Math.sqrt(files * pClean * (1 - pClean)), "files without a slip: " + cleanFiles + " should be within six standard deviations of " + files * pClean);
        need(Math.abs(fileSlips - (double) files * perFile * 0.001) <= 6 * Math.sqrt((double) files * perFile * 0.001 * 0.999), "slips in files: " + fileSlips + " should be within six standard deviations of " + (double) files * perFile * 0.001);
        notes.append("files of 200 settings: " + cleanFiles + " of " + files + " without a slip (mean " + String.format("%.1f", files * pClean) + "), " + fileSlips + " slips in all (mean 2,000)\n");
        State intent = new State();
        for (int r = 0; r < 20; r++) {
            TreeMap<String, Integer> m = new TreeMap<>();
            for (int s = 0; s < 10; s++) m.put("s" + s, (r * 7 + s * 3) % 5);
            intent.put(String.format("r%02d", r), m);
        }
        for (int k = 0; k < 200; k++) {
            String rk = String.format("r%02d", k / 10), sk = "s" + (k % 10);
            State file = new State(intent);
            file.get(rk).put(sk, file.get(rk).get(sk) + 1);                           // the slip, made once in the file
            List<State> envs = new ArrayList<>();
            for (int e = 0; e < 10; e++) {
                State w = new State();
                apply(file, w);
                envs.add(w);
            }
            for (int e = 0; e < 10; e++) {
                need(envs.get(e).equals(envs.get(0)), "slip " + k + ": the ten environments built from one file should be identical");
                need(plan(intent, envs.get(e)).equals(Collections.singletonList("set " + rk + "." + sk)), "slip " + k + ": each environment should differ from the intent in exactly the slipped setting");
            }
            for (int e = 0; e < 10; e++) {
                apply(intent, envs.get(e));                                            // after the one edit of the file
                need(envs.get(e).equals(intent), "slip " + k + ": one edit of the file should repair environment " + e);
            }
        }
        notes.append("200 slips in turn: ten environments identical each time, each repaired by the one edit of the file\n");

        System.out.println("OK B-infra-as-code checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
