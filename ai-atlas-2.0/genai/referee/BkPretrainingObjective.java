// V1 · 2026-12-23 15:36 CST
import atlas.DecoderLanguageModel;
import atlas.PretrainingObjective;
import atlas.TransformerBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: (1) with no gain in the output head every row is softmax(table . shift), so J is a unigram
// log loss computed here by hand; (2) with real blocks, J is the sum of -ln p over every next token.
// 1. Unigram model.  2. Token weighting, not document weighting; chain rule.  3. Short documents, refusal.
// 4. Page numbers 2.3333 and ln 5.
public class BkPretrainingObjective {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-pretraining-objective " + what);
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

    static double[] vec(Random r, int n) {
        return mat(r, 1, n)[0];
    }

    static TransformerBlock.Weights block(Random r, int d) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, d, d)};
        w.wk = new double[][][] {mat(r, d, d)};
        w.wv = new double[][][] {mat(r, d, d)};
        w.wo = mat(r, d, d);
        w.g1 = vec(r, d);
        w.s1 = vec(r, d);
        w.g2 = vec(r, d);
        w.s2 = vec(r, d);
        w.w1 = mat(r, 2 * d, d);
        w.b1 = vec(r, 2 * d);
        w.w2 = mat(r, d, 2 * d);
        w.b2 = vec(r, d);
        return w;
    }

    static List<int[]> documents(Random r, int vocabulary) {
        List<int[]> docs = new ArrayList<>();
        int n = 1 + r.nextInt(5);
        for (int k = 0; k < n; k++) {
            int[] ids = new int[k == 0 ? 2 + r.nextInt(5) : r.nextInt(7)];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = r.nextInt(vocabulary);
            }
            docs.add(ids);
        }
        return docs;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int apart = 0;
        for (int t = 0; t < 300; t++) {
            int v = 2 + r.nextInt(5), d = 4;
            double[][] table = mat(r, v, d);
            double[] shift = vec(r, d), gain = new double[d];
            List<int[]> docs = documents(r, v);
            double z = 0;
            double[] score = new double[v];
            for (int a = 0; a < v; a++) {
                for (int c = 0; c < d; c++) {
                    score[a] += table[a][c] * shift[c];
                }
                z += Math.exp(score[a]);
            }
            double sum = 0, means = 0;
            int n = 0, used = 0;
            for (int[] ids : docs) {
                double one = 0;
                for (int i = 1; i < ids.length; i++) {
                    one += Math.log(z) - score[ids[i]];
                }
                sum += one;
                if (ids.length >= 2) {
                    n += ids.length - 1;
                    means += one / (ids.length - 1);
                    used++;
                }
            }
            double got = PretrainingObjective.pretrainingObjective(docs, table, new TransformerBlock.Weights[0], gain, shift);
            check(Math.abs(got - sum / n) <= 1e-12 * (1 + sum / n), "unigram");
            if (Math.abs(means / used - sum / n) > 1e-6) {
                apart++;
            }
        }
        check(apart > 100, "a mean of document means is a different number");
        for (int t = 0; t < 60; t++) {
            int v = 3 + r.nextInt(4), d = 4;
            double[][] table = mat(r, v, d);
            double[] gain = vec(r, d), shift = vec(r, d);
            TransformerBlock.Weights[] blocks = {block(r, d)};
            List<int[]> docs = documents(r, v);
            double product = 1;
            int n = 0;
            for (int[] ids : docs) {
                for (int i = 1; i < ids.length; i++) {
                    int[] before = java.util.Arrays.copyOfRange(ids, 0, i);
                    double[][] q = DecoderLanguageModel.decoderLanguageModel(before, table, blocks, gain, shift);
                    product *= q[i - 1][ids[i]];
                    n++;
                }
            }
            double got = PretrainingObjective.pretrainingObjective(docs, table, blocks, gain, shift);
            check(Math.abs(Math.exp(-n * got) / product - 1) <= 1e-9, "chain rule: exp(-N J) is the probability of the text");
        }
        double page = PretrainingObjective.perToken(new double[] {1, 3}, new int[] {4, 8});
        check(Math.abs(page - 7.0 / 3) <= 4 * EPS && Math.abs((1 + 3) / 2.0 - page) > 0.3, "page 2.3333");
        double[] gain = {1, 1, 1, 1}, shift = new double[4];
        double flat = PretrainingObjective.pretrainingObjective(List.of(new int[] {0, 3, 4, 1}), new double[5][4],
                new TransformerBlock.Weights[0], gain, shift);
        check(Math.abs(flat - Math.log(5)) <= 8 * EPS && Math.abs(flat - 1.6094) <= 5e-5, "page ln 5");
        boolean refused = false;
        try {
            PretrainingObjective.pretrainingObjective(List.of(new int[] {1}, new int[0]), new double[5][4],
                    new TransformerBlock.Weights[0], gain, shift);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "no document has two ids");
        System.out.println("OK B-pretraining-objective checks=" + checks);
    }
}
