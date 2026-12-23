// V1 · 2026-12-23 15:16 CST
import atlas.Perplexity;
import java.util.Random;

// Model: with chances 2^-e the perplexity is 2^(sum of e / n); in general it is 1 over the n-th root of the product.
// 1. Every true token at 1/m, m up to 50: PP = m, n from 1 to 9.
// 2. 2000 seeded cases: the class equals P^(-1/n) taken from the product, and 1 <= PP.
// 3. bits equals -log2 P; an arithmetic code of length ceil(-log2 P)+1 is within 2 bits of it.
// 4. Page numbers: 0.5, 0.25, 0.125 give 4 and 6 bits.
// 5. Two cuts of one text into tokens give the same total bits and different PP, so PP does not compare.
public class BkPerplexity {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-perplexity " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] rows(double... truth) {
        double[][] q = new double[truth.length][];
        for (int i = 0; i < truth.length; i++) {
            q[i] = new double[] {truth[i], 1 - truth[i]};
        }
        return q;
    }

    public static void main(String[] args) {
        for (int m = 1; m <= 50; m++) {
            for (int n = 1; n <= 9; n++) {
                double[] truth = new double[n];
                java.util.Arrays.fill(truth, 1.0 / m);
                check(Math.abs(Perplexity.perplexity(rows(truth), new int[n]) / m - 1) < 1e-12, "1/m " + m);
            }
        }
        Random r = new Random(12345L);
        for (int run = 0; run < 2000; run++) {
            int n = 1 + r.nextInt(30);
            double[] truth = new double[n];
            double product = 1;
            for (int i = 0; i < n; i++) {
                truth[i] = (1 + r.nextInt(100)) / 100.0;
                product *= truth[i];
            }
            double pp = Perplexity.perplexity(rows(truth), new int[n]);
            check(Math.abs(pp / Math.pow(product, -1.0 / n) - 1) < 1e-10 && pp >= 1, "root of product, run " + run);
            double bits = Perplexity.bits(rows(truth), new int[n]);
            double ideal = -Math.log(product) / Math.log(2);
            check(Math.abs(bits - ideal) < 1e-9, "bits, run " + run);
            check(Math.ceil(ideal) + 1 < bits + 2 + 1e-9, "code length, run " + run);
        }
        double[][] page = rows(0.5, 0.25, 0.125);
        double pp = Perplexity.perplexity(page, new int[3]);
        double bits = Perplexity.bits(page, new int[3]);
        check(Math.abs(pp - 4) < 1e-12 && Math.abs(bits - 6) < 1e-12, "page numbers " + pp + " " + bits);
        // the same text with the same probability, cut into 4 tokens or into 2
        double[][] fine = rows(0.5, 0.5, 0.5, 0.5);
        double[][] coarse = rows(0.25, 0.25);
        check(Math.abs(Perplexity.bits(fine, new int[4]) - Perplexity.bits(coarse, new int[2])) < 1e-12, "same bits");
        check(Math.abs(Perplexity.perplexity(fine, new int[4]) - 2) < 1e-12
                && Math.abs(Perplexity.perplexity(coarse, new int[2]) - 4) < 1e-12, "different PP");
        System.out.println("OK B-perplexity checks=" + checks);
        if (args.length > 0) {
            System.out.println("PP " + pp + " bits " + bits);
        }
    }
}
