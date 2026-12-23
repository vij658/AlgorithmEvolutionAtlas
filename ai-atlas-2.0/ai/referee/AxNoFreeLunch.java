// V1 · 2026-12-23 14:18 CST
import atlas.NoFreeLunch;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/*
 * Referee for A-no-free-lunch (exhaustive). The model: m inputs, labels 0 or 1, training on the first t.
 * Derived before any run: for a fixed training part, the off-training labels run over all 2^(m-t) patterns,
 * and each prediction matches its label in exactly half of them, whatever the learner does. So over all 2^m
 * labellings the correct count is exactly (m - t) * 2^m / 2, an integer identity.
 * Checked:
 *  1. Every deterministic learner for m = 3, t = 1 (all 16 maps from one training label to two predictions)
 *     scores exactly half.
 *  2. For m = 8, t = 4: majority vote, its opposite, always 0, copy the last label, and 50 seeded lookup-table
 *     learners all score exactly half.
 *  3. Where an assumption matches the world, learners differ: on labellings that are constant, majority vote
 *     is right on all of them and its opposite on none.
 *  4. Broken variant: scoring on all m inputs (training included) lets a learner that repeats what it saw
 *     beat half, so the off-training rule matters (the check can fail).
 */
public class AxNoFreeLunch {
    static int checks = 0;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-no-free-lunch " + what);
            System.exit(1);
        }
    }

    static Function<int[], int[]> constant(int m, int t, int v) {
        return tr -> { int[] g = new int[m - t]; java.util.Arrays.fill(g, v); return g; };
    }

    static Function<int[], int[]> majority(int m, int t, boolean opposite) {
        return tr -> {
            int ones = 0;
            for (int x : tr) ones += x;
            int v = 2 * ones >= tr.length ? 1 : 0;
            if (opposite) v = 1 - v;
            int[] g = new int[m - t];
            java.util.Arrays.fill(g, v);
            return g;
        };
    }

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        // 1: all 16 learners for m = 3, t = 1
        int m1 = 3, t1 = 1;
        for (int table = 0; table < 16; table++) {
            final int tb = table;
            Function<int[], int[]> f = tr -> {
                int bits = (tb >>> (2 * tr[0])) & 3;
                return new int[] { bits & 1, (bits >>> 1) & 1 };
            };
            long[] s = NoFreeLunch.noFreeLunch(m1, t1, f);
            ok(2 * s[0] == s[1] && s[1] == (long) (m1 - t1) << m1, "learner " + table + " scored " + s[0] + " of " + s[1]);
        }
        // 2
        int m = 8, t = 4;
        long half = (long) (m - t) * (1L << m) / 2;
        List<Function<int[], int[]>> learners = new ArrayList<>();
        List<String> names = new ArrayList<>();
        learners.add(majority(m, t, false)); names.add("majority vote");
        learners.add(majority(m, t, true)); names.add("opposite of majority");
        learners.add(constant(m, t, 0)); names.add("always 0");
        learners.add(tr -> { int[] g = new int[m - t]; java.util.Arrays.fill(g, tr[tr.length - 1]); return g; });
        names.add("copy the last label");
        Random r = new Random(12345L);
        for (int k = 0; k < 50; k++) {
            int[][] table = new int[1 << t][m - t];
            for (int[] row : table) for (int i = 0; i < row.length; i++) row[i] = r.nextInt(2);
            learners.add(tr -> { int idx = 0; for (int i = 0; i < tr.length; i++) idx |= tr[i] << i; return table[idx]; });
            names.add("lookup table " + k);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < learners.size(); i++) {
            long[] s = NoFreeLunch.noFreeLunch(m, t, learners.get(i));
            ok(s[0] == half, names.get(i) + " scored " + s[0] + " not " + half);
            if (i < 4) sb.append(names.get(i)).append(": ").append(s[0]).append(" of ").append(s[1]).append('\n');
        }
        // 3: the world is constant
        long[] constantWorld = { 0L, (1L << m) - 1 };
        long[] maj = NoFreeLunch.score(m, t, learners.get(0), constantWorld);
        long[] opp = NoFreeLunch.score(m, t, learners.get(1), constantWorld);
        ok(maj[0] == maj[1], "majority vote is not perfect on constant labellings");
        ok(opp[0] == 0, "the opposite learner is not always wrong on constant labellings");
        // 4: score on every input, training included, for a learner that repeats the training labels
        long correctAll = 0, totalAll = 0;
        for (long code = 0; code < (1L << m); code++) {
            int[] y = NoFreeLunch.labels(m, code);
            for (int i = 0; i < m; i++) {
                int guess = i < t ? y[i] : 0;
                if (guess == y[i]) correctAll++;
                totalAll++;
            }
        }
        ok(2 * correctAll > totalAll, "scoring with the training inputs did not favour the memoriser");

        System.out.println("OK A-no-free-lunch checks=" + checks);
        if (show) {
            System.out.print(sb);
            System.out.println("half = " + half + "; on constant worlds majority " + maj[0] + "/" + maj[1] + ", opposite " + opp[0] + "/" + opp[1]);
            System.out.println("memoriser scored on all inputs: " + correctAll + " of " + totalAll);
        }
    }
}
