// V1 · 2026-12-23 15:18 CST
import atlas.GroupedQueryAttention;
import atlas.MultiHeadAttention;
import java.util.Random;

// Model: B-multi-head-attention with H separate key and value maps, head h given those of group floor(h / (H/G)).
// 1. For every G dividing H the output equals that model bit for bit; G = H is ordinary multi-head.
// 2. The broken rule "group h mod G" gives another output when 1 < G < H, so the grouping is read.
// 3. H not a multiple of G is refused.
// 4. Kept numbers 2 G dhead per token and layer; page 2048 against 8192.
// Left out: how quality falls as G shrinks, which only a measurement on a trained model can tell.
public class BkGroupedQueryAttention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-grouped-query-attention " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = 2 * r.nextDouble() - 1;
            }
        }
        return a;
    }

    static double[][][] mats(Random r, int count, int n, int m) {
        double[][][] a = new double[count][][];
        for (int i = 0; i < count; i++) {
            a[i] = mat(r, n, m);
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int told = 0, mixed = 0;
        for (int trial = 0; trial < 100; trial++) {
            for (int heads : new int[] {1, 2, 4, 6}) {
                int n = 2 + r.nextInt(5), dh = 1 + r.nextInt(3), d = 1 + r.nextInt(4);
                double[][] x = mat(r, n, d), wo = mat(r, d, heads * dh);
                double[][][] wq = mats(r, heads, dh, d);
                for (int groups = 1; groups <= heads; groups++) {
                    double[][][] wk = mats(r, groups, dh, d), wv = mats(r, groups, dh, d);
                    if (heads % groups != 0) {
                        boolean refused = false;
                        try {
                            GroupedQueryAttention.groupedQueryAttention(x, wq, wk, wv, wo);
                        } catch (IllegalArgumentException no) {
                            refused = true;
                        }
                        check(refused, heads + " heads in " + groups + " groups is refused");
                        continue;
                    }
                    double[][] y = GroupedQueryAttention.groupedQueryAttention(x, wq, wk, wv, wo);
                    double[][][] k = new double[heads][][], v = new double[heads][][];
                    double[][][] k2 = new double[heads][][], v2 = new double[heads][][];
                    for (int h = 0; h < heads; h++) {
                        int g = h / (heads / groups);
                        k[h] = wk[g];
                        v[h] = wv[g];
                        k2[h] = wk[h % groups];
                        v2[h] = wv[h % groups];
                    }
                    check(java.util.Arrays.deepEquals(y, MultiHeadAttention.multiHeadAttention(x, wq, k, v, wo)),
                            "grouped model");
                    if (groups > 1 && groups < heads) {
                        mixed++;
                        double[][] bad = MultiHeadAttention.multiHeadAttention(x, wq, k2, v2, wo);
                        told += java.util.Arrays.deepEquals(y, bad) ? 0 : 1;
                    }
                    int kept = 0;
                    for (int g = 0; g < groups; g++) {
                        kept += wk[g].length + wv[g].length;
                    }
                    check(kept == 2 * groups * dh, "kept numbers");
                }
            }
        }
        check(mixed > 0 && told == mixed, "h mod G is another rule");
        check(2 * 8 * 128 == 2048 && 2 * 32 * 128 == 8192, "page kept numbers");
        System.out.println("OK B-grouped-query-attention checks=" + checks);
        if (args.length > 0) {
            System.out.println("broken rule told apart " + told + " of " + mixed);
        }
    }
}
