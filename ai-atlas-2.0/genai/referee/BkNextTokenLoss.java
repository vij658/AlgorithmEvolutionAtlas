// V1 · 2026-12-23 15:16 CST
import atlas.NextTokenLoss;
import java.util.Random;

// Model: every chance is 2^-e, so the mean loss is (sum of e) * ln 2 / n with an integer sum; no log of q is taken.
// 1. 2000 seeded cases, n up to 40, V up to 6: the class equals the integer form, within 1e-12.
// 2. exp(-n L) equals the exact product 2^-(sum e); a truth given chance 1 every time scores 0.
// 3. The order of the places does not matter; a repeated text has the same L (it is a mean, not a sum).
// 4. One true token at 0 gives infinity; a 0 on another token does not. Page numbers: 2 ln 2 = 1.386.
// 5. A long text: the product underflows to 0 while L stays finite.
public class BkNextTokenLoss {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-next-token-loss " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int run = 0; run < 2000; run++) {
            int n = 1 + r.nextInt(40);
            int v = 2 + r.nextInt(5);
            double[][] q = new double[n][v];
            double[][] q2 = new double[2 * n][];
            double[][] back = new double[n][];
            int[] t = new int[n];
            int[] t2 = new int[2 * n];
            int[] tb = new int[n];
            int bits = 0;
            for (int i = 0; i < n; i++) {
                t[i] = r.nextInt(v);
                // halve the last piece v-1 times: the chances are powers of two that sum to 1
                double left = 1;
                for (int j = 0; j < v - 1; j++) {
                    left /= 2;
                    q[i][j] = left;
                }
                q[i][v - 1] = left;
                bits += t[i] == v - 1 ? v - 1 : t[i] + 1;
            }
            for (int i = 0; i < n; i++) {
                q2[i] = q2[n + i] = back[n - 1 - i] = q[i];
                t2[i] = t2[n + i] = tb[n - 1 - i] = t[i];
            }
            double loss = NextTokenLoss.nextTokenLoss(q, t);
            check(Math.abs(loss - bits * Math.log(2) / n) < 1e-12, "integer form, run " + run);
            double product = Math.scalb(1.0, -bits);
            check(Math.abs(Math.exp(-n * loss) / product - 1) < 1e-10, "product, run " + run);
            check(Math.abs(NextTokenLoss.nextTokenLoss(back, tb) - loss) < 1e-12, "order, run " + run);
            check(Math.abs(NextTokenLoss.nextTokenLoss(q2, t2) - loss) < 1e-12, "repeat, run " + run);
        }
        double[][] q = {{0.5, 0.5, 0}, {0.25, 0.75, 0}, {0.125, 0.875, 0}};
        double page = NextTokenLoss.nextTokenLoss(q, new int[] {0, 0, 0});
        check(Math.abs(page - 2 * Math.log(2)) < 1e-12 && Math.round(page * 1000) == 1386, "page numbers " + page);
        check(NextTokenLoss.nextTokenLoss(new double[][] {{1, 0}, {0, 1}}, new int[] {0, 1}) == 0, "sure and right");
        check(NextTokenLoss.nextTokenLoss(q, new int[] {0, 2, 0}) == Double.POSITIVE_INFINITY, "a truth at 0");
        double[][] longQ = new double[2000][];
        java.util.Arrays.fill(longQ, new double[] {0.5, 0.5});
        check(Math.scalb(1.0, -2000) == 0, "the product underflows");
        check(Math.abs(NextTokenLoss.nextTokenLoss(longQ, new int[2000]) - Math.log(2)) < 1e-12, "long text");
        System.out.println("OK B-next-token-loss checks=" + checks);
        if (args.length > 0) {
            System.out.println("page loss " + page);
        }
    }
}
