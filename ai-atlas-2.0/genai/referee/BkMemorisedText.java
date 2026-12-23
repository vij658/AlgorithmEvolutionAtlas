// V2 · 2026-12-23 16:27 CST
import atlas.MemorisedText;
import java.util.Random;
import java.util.function.Function;

// Model: a toy language model over 3 tokens whose next-token chances depend on the position and the last
// token, read from a seeded table. Every text of 2 to 6 tokens and every prefix is tried, and the answer
// is found by a hand-written greedy walk (largest chance, lowest index on a tie) and a hand-summed loss.
// 1. memorisedText equals the hand walk for every text, prefix and table (40 tables).
// 2. suffixLoss equals the hand sum of -ln p within 4 ulp (one division and one product add at most 2).
// 3. Whenever the loss is below ln 2, the text comes back; such cases exist.
// 4. The test is not necessary: texts above ln 2 that still come back exist. A wrong line at ln 3 has a
//    counterexample, so check 3 can fail.
// 5. A text missed from one prefix can come back from a longer one (Breaks when).
// 6. Page numbers: ln 2 = 0.693; four tokens at 0.9 give 0.421 and come back; four at 0.45 among three
//    tokens give a loss above ln 2 and still come back.
public class BkMemorisedText {
    static int checks = 0;
    static final int V = 3;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-memorised-text " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][][] table(Random r) {
        double[][][] t = new double[8][V][V];
        for (int pos = 0; pos < 8; pos++) {
            for (int last = 0; last < V; last++) {
                double sum = 0;
                double sharp = 1 + 6 * r.nextDouble();
                for (int k = 0; k < V; k++) {
                    t[pos][last][k] = Math.pow(r.nextDouble(), sharp) + 1e-3;
                    sum += t[pos][last][k];
                }
                for (int k = 0; k < V; k++) {
                    t[pos][last][k] /= sum;
                }
            }
        }
        return t;
    }

    static int argmax(double[] p) {
        int best = 0;
        for (int k = 1; k < p.length; k++) {
            if (p[k] > p[best]) {
                best = k;
            }
        }
        return best;
    }

    static boolean comesBack(double[][][] t, int[] text, int prefix) {
        for (int i = prefix; i < text.length; i++) {
            if (argmax(t[i][text[i - 1]]) != text[i]) {
                return false;
            }
        }
        return true;
    }

    static double loss(double[][][] t, int[] text, int prefix) {
        double s = 0;
        for (int i = prefix; i < text.length; i++) {
            s -= Math.log(t[i][text[i - 1]][text[i]]);
        }
        return s;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        final double ln2 = Math.log(2), ln3 = Math.log(3);
        int below = 0, aboveBack = 0, ln3Counter = 0, laterPrefix = 0;
        for (int tab = 0; tab < 40; tab++) {
            double[][][] t = table(r);
            Function<int[], double[]> model = seq -> t[seq.length][seq[seq.length - 1]].clone();
            for (int n = 2; n <= 6; n++) {
                int total = (int) Math.pow(V, n);
                for (int code = 0; code < total; code++) {
                    int[] text = new int[n];
                    for (int i = 0, c = code; i < n; i++, c /= V) {
                        text[i] = c % V;
                    }
                    boolean missedEarlier = false;
                    for (int prefix = 1; prefix < n; prefix++) {
                        boolean back = comesBack(t, text, prefix);
                        double s = loss(t, text, prefix);
                        check(MemorisedText.memorisedText(model, text, prefix) == back, "memorisedText");
                        double got = MemorisedText.suffixLoss(model, text, prefix);
                        check(Math.abs(got - s) <= 4 * Math.ulp(s), "suffixLoss");
                        if (s < ln2) {
                            check(back, "below ln 2 must come back");
                            below++;
                        } else if (back) {
                            aboveBack++;
                        }
                        if (s < ln3 && !back) {
                            ln3Counter++;
                        }
                        if (back && missedEarlier) {
                            laterPrefix++;
                        }
                        missedEarlier |= !back;
                    }
                }
            }
        }
        check(below > 0, "cases below ln 2 exist");
        check(aboveBack > 0, "not necessary");
        check(ln3Counter > 0, "a line at ln 3 fails");
        check(laterPrefix > 0, "a longer prefix can bring it back");

        double[] sure = {0.05, 0.9, 0.05};
        double[] loose = {0.275, 0.45, 0.275};
        int[] text = {0, 1, 1, 1, 1};
        double s9 = MemorisedText.suffixLoss(seq -> sure, text, 1);
        double s45 = MemorisedText.suffixLoss(seq -> loose, text, 1);
        check(Math.round(ln2 * 1000) == 693, "ln 2 is 0.693");
        check(Math.round(s9 * 1000) == 421 && s9 < ln2 && MemorisedText.memorisedText(seq -> sure, text, 1),
                "four at 0.9");
        check(s45 > ln2 && MemorisedText.memorisedText(seq -> loose, text, 1), "four at 0.45 still come back");
        System.out.println("OK B-memorised-text checks=" + checks);
        if (args.length > 0) {
            System.out.println(s9 + " " + s45 + " " + below + " " + aboveBack + " " + ln3Counter + " " + laterPrefix);
        }
    }
}
