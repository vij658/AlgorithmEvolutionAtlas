// V1 · 2026-12-23 16:06 CST
import atlas.PreferencePairs;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: the chance written another way, e^s_i / (e^s_i + e^s_j), a circle test on chance tables, and
// counts of seeded draws against their binomial spread.
// 1. chances equal e^s_i / (e^s_i + e^s_j) within 1e-12; p_ij + p_ji = 1 and p_ii = 1/2 within 1e-15.
// 2. Adding one number in [-50, 50] to every score moves no chance by more than 1e-12 (the gap itself
//    is then rounded by at most 2 ulp of 55, about 1.5e-14, and the logistic slope is at most 1/4).
// 3. No circle: for 20000 seeded score triples, i over j and j over k (chance above 1/2) give i over k.
//    A hand table that is not built from scores does make a circle, so the test can fail.
// 4. Seeded draws: the share of pairs won by a over b is within six standard deviations sqrt(p(1-p)/N)
//    of p; wins counts every pair once and in the right cell.
// 5. The page: gaps 2 - 0 and 7 - 5 both give 0.881 to three places; the other answer is chosen about
//    one time in eight (1 / (1 - p) rounds to 8).
public class BkPreferencePairs {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-preference-pairs " + what);
            System.exit(1);
        }
        checks++;
    }

    static boolean circle(double[][] p) {
        int n = p.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < n; k++) {
                    if (p[i][j] > 0.5 && p[j][k] > 0.5 && p[k][i] > 0.5) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 2000; trial++) {
            int n = 2 + r.nextInt(5);
            double[] s = new double[n];
            for (int i = 0; i < n; i++) {
                s[i] = 10 * r.nextDouble() - 5;
            }
            double[][] p = PreferencePairs.chances(s);
            double c = 100 * r.nextDouble() - 50;
            double[] t = new double[n];
            for (int i = 0; i < n; i++) {
                t[i] = s[i] + c;
            }
            double[][] q = PreferencePairs.chances(t);
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    double other = Math.exp(s[i]) / (Math.exp(s[i]) + Math.exp(s[j]));
                    check(Math.abs(p[i][j] - other) < 1e-12, "chance against the exponential form");
                    check(Math.abs(p[i][j] + p[j][i] - 1) < 1e-15, "two chances add to one");
                    check(Math.abs(q[i][j] - p[i][j]) < 1e-12, "a shift of every score changed a chance");
                }
                check(Math.abs(p[i][i] - 0.5) < 1e-15, "an answer against itself");
            }
        }
        for (int trial = 0; trial < 20000; trial++) {
            double[] s = {r.nextGaussian(), r.nextGaussian(), r.nextGaussian()};
            check(!circle(PreferencePairs.chances(s)), "scores gave a circle");
        }
        double[][] hand = {{0.5, 0.7, 0.3}, {0.3, 0.5, 0.7}, {0.7, 0.3, 0.5}};
        check(circle(hand), "the circle test cannot see a circle");

        double[] hidden = {1.0, 0.2, -0.5, -1.4};
        int shows = 40000;
        int[][] shown = new int[shows][];
        double[] u = new double[shows];
        for (int k = 0; k < shows; k++) {
            int a = r.nextInt(4);
            int b = (a + 1 + r.nextInt(3)) % 4;
            shown[k] = new int[] {a, b};
            u[k] = r.nextDouble();
        }
        List<int[]> pairs = PreferencePairs.preferencePairs(shown, hidden, u);
        int[][] wins = PreferencePairs.wins(pairs, 4);
        int[][] seen = new int[4][4];
        int[][] count = new int[4][4];
        for (int k = 0; k < shows; k++) {
            seen[shown[k][0]][shown[k][1]]++;
            seen[shown[k][1]][shown[k][0]]++;
            int[] pair = pairs.get(k);
            check((pair[0] == shown[k][0] && pair[1] == shown[k][1]) || (pair[0] == shown[k][1] && pair[1] == shown[k][0]),
                    "a pair holds an answer that was not shown");
            count[pair[0]][pair[1]]++;
        }
        double[][] p = PreferencePairs.chances(hidden);
        int total = 0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                total += wins[i][j];
                check(wins[i][j] == count[i][j], "wins cell");
                if (i != j) {
                    int n = seen[i][j];
                    double share = (double) wins[i][j] / n;
                    double sd = Math.sqrt(p[i][j] * (1 - p[i][j]) / n);
                    check(Math.abs(share - p[i][j]) <= 6 * sd, "share of wins " + i + " over " + j + ": " + share);
                }
            }
        }
        check(total == shows, "wins counts every pair once");

        double near = PreferencePairs.chances(new double[] {2, 0})[0][1];
        double far = PreferencePairs.chances(new double[] {7, 5})[0][1];
        check(Math.round(near * 1000) == 881 && Math.round(far * 1000) == 881, "0.881");
        check(Math.round(1 / (1 - near)) == 8, "one in eight");
        System.out.println("OK B-preference-pairs checks=" + checks);
        if (args.length > 0) {
            System.out.println("gap 2: " + near + ", gap 7 - 5: " + far + ", one in " + 1 / (1 - near));
        }
    }
}
