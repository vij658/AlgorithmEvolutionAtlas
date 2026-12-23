// V1 · 2026-12-23 14:15 CST
import atlas.ProbabilityRules;

/*
 * Model: a sample space of five outcomes with whole-number weights; the chance of an event is its weight
 * over the total, kept as an exact fraction (two longs). Every event (2^5 = 32) and every pair and triple of events.
 * Checked:
 * 1. Every event has 0 <= P(A) <= 1, the empty event 0 and the whole space 1 (exact).
 * 2. P(A or B) + P(A and B) = P(A) + P(B) for every pair (exact, in counts).
 * 3. Bayes: the class's P(B | A) P(A) / P(B) equals the exact P(A | B) for every pair with positive chances.
 * 4. The chain rule: the class's P(A | B and C) P(B | C) P(C) equals the exact P(A and B and C) for every triple.
 * 5. The class agrees with the exact fractions: prob, both, either, given, bayes and isDistribution, within a
 *    tolerance derived below; probabilityRules reports a gap within that tolerance.
 * 6. Broken variants: the union without the overlap, P(A) + P(B), is wrong for some pair; a table with a
 *    negative weight gives some event a negative chance and fails isDistribution.
 * Tolerance: each double is a sum of at most 5 numbers in [0, 1] (error <= 5 ulp(1)), then at most 3 more
 * operations, each adding a relative error of ulp(1)/2 on a value at most 1 / (smallest positive chance) = 32.
 * So 64 * 32 * ulp(1) bounds every comparison; that is about 4.5e-13.
 */
public class AxProbabilityRules {
    static int checks = 0;
    static final double TOL = 64 * 32 * Math.ulp(1.0);

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-probability-rules " + what);
            System.exit(1);
        }
    }

    static long count(long[] w, int mask) {
        long s = 0;
        for (int k = 0; k < w.length; k++) if ((mask >> k & 1) == 1) s += w[k];
        return s;
    }

    static boolean[] ev(int mask, int n) {
        boolean[] e = new boolean[n];
        for (int k = 0; k < n; k++) e[k] = (mask >> k & 1) == 1;
        return e;
    }

    static boolean close(double x, long num, long den) {
        return Math.abs(x - (double) num / den) <= TOL;
    }

    public static void main(String[] args) {
        long[][] tables = {{1, 2, 3, 4, 6}, {1, 1, 1, 1, 28}, {5, 0, 7, 2, 9}};
        double worstGap = 0;
        for (long[] w : tables) {
            int n = w.length, all = (1 << n) - 1;
            long N = count(w, all);
            double[] p = new double[n];
            for (int k = 0; k < n; k++) p[k] = (double) w[k] / N;
            need(ProbabilityRules.isDistribution(p), "a true table is not a distribution");
            need(count(w, 0) == 0 && count(w, all) == N, "empty or whole event");
            for (int a = 0; a <= all; a++) {
                long ca = count(w, a);
                need(ca >= 0 && ca <= N, "an event outside [0, 1]");
                need(close(ProbabilityRules.prob(p, ev(a, n)), ca, N), "prob");
                for (int b = 0; b <= all; b++) {
                    long cb = count(w, b), cab = count(w, a & b), cor = count(w, a | b);
                    boolean[] A = ev(a, n), B = ev(b, n);
                    need(cor + cab == ca + cb, "the union rule in counts");
                    need(close(ProbabilityRules.both(p, A, B), cab, N), "both");
                    need(close(ProbabilityRules.either(p, A, B), cor, N), "either");
                    if (cb > 0) need(close(ProbabilityRules.given(p, A, B), cab, cb), "given");
                    if (ca > 0 && cb > 0) {
                        double viaBayes = ProbabilityRules.bayes(ProbabilityRules.given(p, B, A),
                                ProbabilityRules.prob(p, A), ProbabilityRules.prob(p, B));
                        need(close(viaBayes, cab, cb), "bayes");
                    }
                    double g = ProbabilityRules.probabilityRules(p, A, B);
                    worstGap = Math.max(worstGap, g);
                    need(g <= TOL, "probabilityRules reports a gap of " + g);
                }
            }
            for (int a = 0; a <= all; a++)
                for (int b = 0; b <= all; b++)
                    for (int c = 0; c <= all; c++) {
                        long cc = count(w, c), cbc = count(w, b & c), cabc = count(w, a & b & c);
                        if (cc == 0 || cbc == 0) continue;
                        boolean[] A = ev(a, n), B = ev(b, n), C = ev(c, n), BC = ev(b & c, n);
                        double chain = ProbabilityRules.given(p, A, BC) * ProbabilityRules.given(p, B, C)
                                * ProbabilityRules.prob(p, C);
                        need(close(chain, cabc, N), "the chain rule");
                    }
        }
        // broken variant 1: the union without the overlap
        long[] w = tables[0];
        boolean wrongSomewhere = false;
        for (int a = 0; a < 32; a++)
            for (int b = 0; b < 32; b++)
                if (count(w, a) + count(w, b) != count(w, a | b)) wrongSomewhere = true;
        need(wrongSomewhere, "the broken union P(A) + P(B) was never wrong");
        // broken variant 2: a negative weight
        long[] bad = {3, -1, 2, 1, 1};
        boolean negative = false;
        for (int a = 0; a < 32; a++) if (count(bad, a) < 0) negative = true;
        double[] pb = new double[5];
        for (int k = 0; k < 5; k++) pb[k] = bad[k] / 6.0;
        need(negative, "a negative weight gave no negative event");
        need(!ProbabilityRules.isDistribution(pb), "isDistribution took a negative chance");
        need(!ProbabilityRules.isDistribution(new double[] {0.5, 0.6}), "isDistribution took a total of 1.1");
        System.out.println("OK A-probability-rules checks=" + checks);
        if (args.length > 0) System.out.println("largest gap reported " + worstGap + ", tolerance " + TOL);
    }
}
