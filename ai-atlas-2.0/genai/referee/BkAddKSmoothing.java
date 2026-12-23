// V1 · 2026-12-23 15:18 CST
import atlas.AddKSmoothing;
import atlas.NgramModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Model: for k = a/b the row is counted in units of 1/b: every seen token adds b marks and every token gets a
// more; a share is its marks over all marks.
// 1. Every count row over V = 3 with counts 0..5, k = 1/4, 1/2, 1, 2, 7: the class equals the marks, sums to 1,
//    has no zero, is the blend w*seen + (1-w)/V, and is within w of 1/V.
// 2. A history never seen gives 1/V. w rises with C. A small k with large V can still leave a row far from flat.
// 3. k = 0 and below is refused. Page numbers: 1/15 unseen, 3/15 seen.
public class BkAddKSmoothing {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-add-k-smoothing " + what);
            System.exit(1);
        }
        checks++;
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) < 1e-12;
    }

    public static void main(String[] args) {
        int[][] ks = {{1, 4}, {1, 2}, {1, 1}, {2, 1}, {7, 1}};
        for (int code = 0; code < 216; code++) {
            int[] c = {code % 6, code / 6 % 6, code / 36};
            List<Integer> text = new ArrayList<>();
            for (int b = 0; b < 3; b++) {
                for (int i = 0; i < c[b]; i++) {
                    text.add(b); // n = 1: one empty history counts every token
                }
            }
            var model = NgramModel.ngramModel(text, 1, 3);
            int total = c[0] + c[1] + c[2];
            for (int[] k : ks) {
                double[] p = AddKSmoothing.addKSmoothing(model, List.of(), 3, (double) k[0] / k[1]);
                int marks = total * k[1] + 3 * k[0];
                double w = total / (total + 3.0 * k[0] / k[1]);
                double sum = 0;
                for (int b = 0; b < 3; b++) {
                    sum += p[b];
                    check(p[b] > 0 && near(p[b], (double) (c[b] * k[1] + k[0]) / marks), "marks " + code);
                    double seen = total == 0 ? 0 : (double) c[b] / total;
                    check(near(p[b], w * seen + (1 - w) / 3), "blend " + code);
                    check(Math.abs(p[b] - 1.0 / 3) <= w + 1e-12, "near flat " + code);
                }
                check(near(sum, 1), "sum " + code);
            }
        }
        var empty = NgramModel.ngramModel(List.of(), 2, 4);
        for (double x : AddKSmoothing.addKSmoothing(empty, List.of(2), 4, 0.5)) {
            check(x == 0.25, "unseen history");
        }
        for (int total = 0; total < 100; total++) {
            check((total + 1) / (total + 1 + 11.0) > total / (total + 11.0), "w rises " + total);
        }
        List<Integer> many = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            many.add(0);
        }
        double[] p = AddKSmoothing.addKSmoothing(NgramModel.ngramModel(many, 1, 1000), List.of(), 1000, 0.001);
        check(p[0] > 0.98, "V = 1000 > C = 100 but k*V = 1: not flat " + p[0]);
        for (double k : new double[] {0, -1, Double.NaN}) {
            boolean refused = false;
            try {
                AddKSmoothing.addKSmoothing(empty, List.of(2), 4, k);
            } catch (IllegalArgumentException x) {
                refused = true;
            }
            check(refused, "k " + k);
        }
        String line = "the cat sat on the mat";
        List<Integer> chars = new ArrayList<>();
        line.chars().forEach(x -> chars.add((int) "the casonm".indexOf(x)));
        double[] after = AddKSmoothing.addKSmoothing(NgramModel.ngramModel(chars, 2, 11), List.of(0), 11, 1);
        double[] sorted = after.clone();
        Arrays.sort(sorted);
        check(near(after[1], 3.0 / 15) && near(after[3], 3.0 / 15) && near(sorted[0], 1.0 / 15), "page");
        System.out.println("OK B-add-k-smoothing checks=" + checks);
        if (args.length > 0) {
            System.out.println("after t: unseen " + sorted[0] + " h " + after[1]);
        }
    }
}
