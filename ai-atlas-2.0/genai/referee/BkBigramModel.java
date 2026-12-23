// V1 · 2026-12-23 15:17 CST
import atlas.BigramModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Model: the text is read as characters; c(a,b) is found by testing every neighbouring pair for each cell.
// 1. Every string of length 0 to 6 over a, b and an unknown z, vocabulary {a,b}: each cell is c / row total,
//    a row never seen is all zero.
// 2. Every count row with 3 entries 0 to 6: the shares sum to 1 and no distribution on a grid of 1/60 gives the
//    seen pairs a higher log probability (maximum likelihood).
// 3. A new pair with count 0 makes the product 0. Page number: p(h | t) = 2/4.
public class BkBigramModel {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-bigram-model " + what);
            System.exit(1);
        }
        checks++;
    }

    static double logp(int[] c, double[] p) {
        double s = 0;
        for (int j = 0; j < c.length; j++) {
            s += c[j] == 0 ? 0 : c[j] * Math.log(p[j]);
        }
        return s;
    }

    public static void main(String[] args) {
        String[] vocab = {"a", "b"};
        String letters = "abz";
        List<String> texts = new ArrayList<>(List.of(""));
        for (int i = 0; i < texts.size(); i++) {
            if (texts.get(i).length() < 6) {
                for (char c : letters.toCharArray()) {
                    texts.add(texts.get(i) + c);
                }
            }
        }
        for (String t : texts) {
            double[][] p = BigramModel.bigramModel(vocab, t);
            check(p.length == 3 && p[0].length == 3, "shape " + t);
            for (int a = 0; a < 3; a++) {
                int[] c = new int[3];
                for (int i = 0; i + 1 < t.length(); i++) {
                    if (t.charAt(i) == letters.charAt(a)) {
                        c[letters.indexOf(t.charAt(i + 1))]++;
                    }
                }
                int total = c[0] + c[1] + c[2];
                for (int b = 0; b < 3; b++) {
                    check(p[a][b] == (total == 0 ? 0 : (double) c[b] / total), "cell " + t + " " + a + b);
                }
            }
        }
        for (int code = 1; code < 343; code++) {
            int[] c = {code % 7, code / 7 % 7, code / 49};
            double[] share = BigramModel.shares(new long[] {c[0], c[1], c[2]});
            check(Math.abs(share[0] + share[1] + share[2] - 1) < 1e-12, "sum " + code);
            double mine = logp(c, share);
            boolean top = true;
            for (int i = 0; i <= 60; i++) {
                for (int j = 0; i + j <= 60; j++) {
                    double[] q = {i / 60.0, j / 60.0, (60 - i - j) / 60.0};
                    top &= logp(c, q) <= mine + 1e-12;
                }
            }
            check(top, "maximum likelihood " + Arrays.toString(c));
        }
        double[][] p = BigramModel.bigramModel(vocab, "abab");
        check(p[0][1] * p[1][1] == 0 && p[0][1] * p[1][0] == 1, "unseen pair gives product 0");
        String line = "the cat sat on the mat";
        String[] v = line.chars().sorted().distinct().mapToObj(x -> String.valueOf((char) x)).toArray(String[]::new);
        double[][] m = BigramModel.bigramModel(v, line);
        int t = Arrays.asList(v).indexOf("t");
        int h = Arrays.asList(v).indexOf("h");
        int space = Arrays.asList(v).indexOf(" ");
        check(m[t][h] == 0.5 && m[t][space] == 0.5, "p(h|t) and p(space|t)");
        System.out.println("OK B-bigram-model checks=" + checks);
        if (args.length > 0) {
            System.out.println("p(h|t) " + m[t][h] + " vocabulary " + v.length);
        }
    }
}
