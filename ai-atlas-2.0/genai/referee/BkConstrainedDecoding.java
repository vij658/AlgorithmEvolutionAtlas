// V1 · 2026-12-23 15:36 CST
import atlas.ConstrainedDecoding;
import atlas.DecoderLanguageModel;
import atlas.TransformerBlock;
import java.util.Arrays;
import java.util.Random;

// Model: a second walker: zero the refused tokens, raise to 1/T, renormalise, take the first token whose running
// sum passes u, move to the next state. 1. mask() over every allowed set of 5 tokens. 2. Random machines and
// models: the same tokens, each allowed, ending in the end state; else both give up. 3. A first token a or b,
// then ten tokens of which all are valid after a and one after b: step by step keeps 0.5, conditioning on a
// valid whole gives 10/11. 4. Page numbers. Left out: whether the content is right.
public class BkConstrainedDecoding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-constrained-decoding " + what);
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

    /** One block of one head and width d, every weight uniform in [-1, 1). */
    static TransformerBlock.Weights weights(Random r, int d) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, d, d)};
        w.wk = new double[][][] {mat(r, d, d)};
        w.wv = new double[][][] {mat(r, d, d)};
        w.wo = mat(r, d, d);
        w.g1 = mat(r, 1, d)[0];
        w.s1 = mat(r, 1, d)[0];
        w.g2 = mat(r, 1, d)[0];
        w.s2 = mat(r, 1, d)[0];
        w.w1 = mat(r, 2 * d, d);
        w.b1 = mat(r, 1, 2 * d)[0];
        w.w2 = mat(r, d, 2 * d);
        w.b2 = mat(r, 1, d)[0];
        return w;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 500; trial++) {
            int[] w = new int[5];
            double[] p = new double[5];
            int sum = 0;
            for (int t = 0; t < 5; t++) {
                w[t] = r.nextInt(4);
                sum += w[t];
            }
            for (int t = 0; t < 5; t++) {
                p[t] = sum == 0 ? 0 : (double) w[t] / sum;
            }
            for (int set = 0; set < 32; set++) {
                int[] row = new int[5];
                int kept = 0;
                for (int t = 0; t < 5; t++) {
                    row[t] = (set >> t & 1) == 1 ? r.nextInt(3) : -1;
                    kept += row[t] >= 0 ? w[t] : 0;
                }
                try {
                    double[] q = ConstrainedDecoding.mask(p, row);
                    check(kept > 0, "no allowed token passed");
                    for (int t = 0; t < 5; t++) {
                        check(Math.abs(q[t] - (row[t] >= 0 ? (double) w[t] / kept : 0)) < 1e-12, "mask");
                    }
                } catch (IllegalStateException x) {
                    check(kept == 0, "refused a possible step");
                }
            }
        }
        int done = 0, gaveUp = 0;
        for (int trial = 0; trial < 600; trial++) {
            int v = 5, states = 4, end = 3;
            double[][] table = mat(r, v, 4);
            TransformerBlock.Weights[] blocks = {weights(r, 4)};
            double[] gain = mat(r, 1, 4)[0], shift = mat(r, 1, 4)[0];
            int[][] next = new int[states][v];
            for (int[] row : next) {
                for (int t = 0; t < v; t++) {
                    row[t] = r.nextInt(2) == 0 ? -1 : r.nextInt(states);
                }
            }
            int[] prompt = {r.nextInt(v), r.nextInt(v)};
            double temperature = new double[] {0, 0.5, 1, 2}[trial % 4];
            double[] u = new double[1 + r.nextInt(8)];
            for (int i = 0; i < u.length; i++) {
                u[i] = r.nextDouble();
            }
            int[] ids = prompt.clone();
            int state = 0, used = 0;
            boolean stuck = false;
            while (state != end && !stuck) {
                double[][] rows = DecoderLanguageModel.decoderLanguageModel(ids, table, blocks, gain, shift);
                double[] p = rows[rows.length - 1].clone();
                double sum = 0;
                int best = -1;
                for (int t = 0; t < v; t++) {
                    p[t] = next[state][t] >= 0 ? p[t] : 0;
                    best = p[t] > 0 && (best < 0 || p[t] > p[best]) ? t : best;
                }
                if (best < 0 || used == u.length) {
                    stuck = true;
                    break;
                }
                for (int t = 0; t < v; t++) {
                    p[t] = temperature == 0 ? (t == best ? 1 : 0) : Math.pow(p[t], 1 / temperature);
                    sum += p[t];
                }
                double upTo = 0;
                int token = -1;
                for (int t = 0; t < v && token < 0; t++) {
                    upTo += p[t] / sum;
                    token = u[used] < upTo ? t : -1;
                }
                used++;
                ids = Arrays.copyOf(ids, ids.length + 1);
                ids[ids.length - 1] = token;
                state = next[state][token];
            }
            try {
                int[] got = ConstrainedDecoding.constrainedDecoding(prompt, next, end, temperature, u, table, blocks,
                        gain, shift);
                check(!stuck && Arrays.equals(got, Arrays.copyOfRange(ids, 2, ids.length)), "tokens " + trial);
                int at = 0;
                for (int token : got) {
                    check(next[at][token] >= 0, "a token the format refuses");
                    at = next[at][token];
                }
                check(at == end, "stopped before the end state");
                done++;
            } catch (IllegalStateException x) {
                check(stuck, "gave up wrongly " + trial);
                gaveUp++;
            }
        }
        check(done > 100 && gaveUp > 50, "both outcomes " + done + " " + gaveUp);
        double[] first = ConstrainedDecoding.mask(new double[] {0.5, 0.5}, new int[] {1, 2});
        double[] ten = new double[10];
        Arrays.fill(ten, 0.1);
        double[] valid = new double[2];
        for (int a = 0; a < 2; a++) {
            int[] row = new int[10];
            Arrays.fill(row, a == 0 ? 0 : -1);
            row[0] = 0;
            double[] second = ConstrainedDecoding.mask(ten, row);
            double total = 0;
            for (int t = 0; t < 10; t++) {
                total += second[t];
                valid[a] += row[t] >= 0 ? ten[t] : 0;
            }
            check(Math.abs(total - 1) < 1e-12, "step by step keeps all the mass");
        }
        double whole = 0.5 * valid[0] / (0.5 * valid[0] + 0.5 * valid[1]);
        check(first[0] == 0.5 && first[1] == 0.5 && Math.abs(whole - 10.0 / 11) < 1e-12
                && Math.round(whole * 1000) == 909, "logic " + whole);
        double[] q = ConstrainedDecoding.mask(new double[] {0.4, 0.3, 0.2, 0.1}, new int[] {-1, 0, -1, 0});
        check(q[0] == 0 && q[2] == 0 && Math.abs(q[1] - 0.75) < 1e-12 && Math.abs(q[3] - 0.25) < 1e-12
                && Math.abs(0.3 / q[1] - 0.4) < 1e-12, "page");
        System.out.println("OK B-constrained-decoding checks=" + checks);
        if (args.length > 0) {
            System.out.println("done " + done + " gave up " + gaveUp + " whole " + whole);
        }
    }
}
