// V1 · 2026-12-23 15:19 CST
import atlas.NeuralLanguageModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: ids by replaying the merges here; scores by explicit sums; -ln q as log-sum-exp of the scores minus the
// true score, so no softmax is formed.
// 1. 200 seeded nets (V = 261, d = 3, c = 1..3, h = 4): the mean loss and predict equal the model; each place
//    uses only the c tokens before it.
// 2. Parameters of the page sizes, counted from the arrays: 2116.
// 3. All zero: loss ln 261. A change to any single W1, W2, b1 or table entry still leaves it there, even with b2
//    fitted, so those gradients are zero: training from all zero moves only b2.
// 4. A text with no more than c tokens and an id of V or more are refused.
// Left out: training.
public class BkNeuralLanguageModel {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-neural-language-model " + what);
            System.exit(1);
        }
        checks++;
    }

    static final int V = 261;
    static final List<int[]> MERGES = List.of(new int[] {'l', 'o'}, new int[] {256, 'w'});

    static List<Integer> ids(String text) {
        List<Integer> out = new ArrayList<>();
        for (char ch : text.toCharArray()) {
            out.add((int) ch); // ASCII: one byte each
        }
        for (int k = 0; k < MERGES.size(); k++) {
            List<Integer> next = new ArrayList<>();
            for (int i = 0; i < out.size(); i++) {
                if (i + 1 < out.size() && out.get(i) == MERGES.get(k)[0] && out.get(i + 1) == MERGES.get(k)[1]) {
                    next.add(256 + k);
                    i++;
                } else {
                    next.add(out.get(i));
                }
            }
            out = next;
        }
        return out;
    }

    static double[] scores(double[][] table, List<Integer> before, double[][] w1, double[] b1, double[][] w2,
            double[] b2) {
        int d = table[0].length;
        double[] s = b2.clone();
        for (int j = 0; j < b1.length; j++) {
            double z = b1[j];
            for (int i = 0; i < before.size() * d; i++) {
                z += w1[j][i] * table[before.get(i / d)][i % d];
            }
            for (int t = 0; t < V; t++) {
                s[t] += w2[t][j] * Math.tanh(z);
            }
        }
        return s;
    }

    static double logSumExp(double[] s) {
        double top = Arrays.stream(s).max().getAsDouble();
        return top + Math.log(Arrays.stream(s).map(x -> Math.exp(x - top)).sum());
    }

    static double[][] random(Random r, int rows, int cols) {
        double[][] m = new double[rows][cols];
        for (double[] row : m) {
            for (int j = 0; j < cols; j++) {
                row[j] = r.nextDouble() - 0.5;
            }
        }
        return m;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        String text = "slow lowly low";
        List<Integer> ids = ids(text);
        for (int run = 0; run < 200; run++) {
            int c = 1 + run % 3;
            double[][] table = random(r, V, 3);
            double[][] w1 = random(r, 4, c * 3);
            double[] b1 = random(r, 1, 4)[0];
            double[][] w2 = random(r, V, 4);
            double[] b2 = random(r, 1, V)[0];
            double sum = 0;
            for (int i = c; i < ids.size(); i++) {
                double[] s = scores(table, ids.subList(i - c, i), w1, b1, w2, b2);
                sum += logSumExp(s) - s[ids.get(i)];
                double[][] context = new double[c][];
                for (int k = 0; k < c; k++) {
                    context[k] = table[ids.get(i - c + k)];
                }
                double[] q = NeuralLanguageModel.predict(context, w1, b1, w2, b2);
                double z = logSumExp(s);
                double off = 0;
                for (int t = 0; t < V; t++) {
                    off = Math.max(off, Math.abs(q[t] - Math.exp(s[t] - z)));
                }
                check(off < 1e-12, "predict " + run + " place " + i);
            }
            double got = NeuralLanguageModel.neuralLanguageModel(table, MERGES, text, c, w1, b1, w2, b2);
            check(Math.abs(got - sum / (ids.size() - c)) < 1e-10, "loss " + run);
        }
        int c = 2;
        double[][] table = new double[V][3];
        double[][] w1 = new double[4][c * 3];
        double[] b1 = new double[4];
        double[][] w2 = new double[V][4];
        double[] b2 = new double[V];
        int count = V * table[0].length + w1.length * w1[0].length + b1.length + w2.length * w2[0].length + b2.length;
        check(count == 2116, "parameters " + count);
        double zero = NeuralLanguageModel.neuralLanguageModel(table, MERGES, text, c, w1, b1, w2, b2);
        check(Math.abs(zero - Math.log(261)) < 1e-12 && Math.round(zero * 1000) == 5565, "ln 261 " + zero);
        for (int t = 0; t < V; t++) {
            b2[t] = r.nextDouble();
        }
        double fitted = NeuralLanguageModel.neuralLanguageModel(table, MERGES, text, c, w1, b1, w2, b2);
        List<double[]> rest = new ArrayList<>(Arrays.asList(w1));
        rest.addAll(Arrays.asList(w2));
        rest.add(b1);
        rest.add(table[ids.get(3)]);
        for (double[] row : rest) {
            for (int j = 0; j < row.length; j++) {
                row[j] = 0.5;
                double moved = NeuralLanguageModel.neuralLanguageModel(table, MERGES, text, c, w1, b1, w2, b2);
                row[j] = 0;
                check(moved == fitted, "a zero weight has a gradient");
            }
        }
        for (String s : new String[] {"ab", "a"}) {
            boolean refused = false;
            try {
                NeuralLanguageModel.neuralLanguageModel(table, MERGES, s, c, w1, b1, w2, b2);
            } catch (IllegalArgumentException | NegativeArraySizeException x) {
                refused = true;
            }
            check(refused, "short text " + s);
        }
        boolean refused = false;
        try {
            NeuralLanguageModel.neuralLanguageModel(new double[100][3], MERGES, text, c, w1, b1, w2, b2);
        } catch (ArrayIndexOutOfBoundsException x) {
            refused = true;
        }
        check(refused, "id at least V");
        System.out.println("OK B-neural-language-model checks=" + checks);
        if (args.length > 0) {
            System.out.println("parameters " + count + " zero loss " + zero);
        }
    }
}
