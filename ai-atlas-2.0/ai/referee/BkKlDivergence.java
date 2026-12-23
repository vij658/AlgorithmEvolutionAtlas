// V1 · 2026-12-23 15:39 CST
import atlas.Entropy;
import atlas.KlDivergence;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Referee for B-kl-divergence. The second model is the same sum in 80-digit decimals: each chance
 * is taken as the exact decimal value of its double, and ln is an atanh series after taking out
 * powers of two, with no double arithmetic. A third reading is a real code: for chances that are
 * powers of one half, a Huffman code built for q has lengths -log2 q exactly, and its average
 * length under p, minus H(p), is the divergence in bits.
 * Every bound was derived before the first run (u = 2^-53; Math.log within 1 ulp, at most 2u):
 *  1. against the decimal model, k = 2 to 30 outcomes: |class - exact| <= 2u (k + 3)(1 + S), with
 *     S = sum p |ln(p/q)|. Derivation: per term, the ratio rounds (u), ln adds 2u |L| and passes on
 *     the ratio's u, the product adds u p |L|, so p u (1 + 3|L|); the sum of k terms adds
 *     (k - 1) u S; then doubled for second-order terms and for rounding the exact value;
 *  2. never below 0 (Gibbs): the decimal model is at least -4ku, the slack for chances that sum to
 *     1 only up to rounding; and q = p gives exactly 0;
 *  3. in bits, extraBits is the divergence divided by ln 2, within the same bound plus 4u per term
 *     for the two extra logs and the division;
 *  4. a real code: dyadic q, Huffman lengths equal -log2 q, and average length under p minus H(p)
 *     equals the divergence in bits within the bound of 3;
 *  5. not symmetric: on random pairs with no zero chance the two directions differ by more than both bounds in at least
 *     9 pairs in 10; a version that swaps p and q fails check 1;
 *  6. a p of 0 adds nothing; a q of 0 under a p above 0 gives infinity;
 *  7. the worked numbers: fair coin against 0.9, 0.1 is 0.5108 nats, the other way 0.3681.
 */
public class BkKlDivergence {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(80, RoundingMode.HALF_EVEN);
    static final BigDecimal TINY = new BigDecimal("1e-90");
    static final BigDecimal TWO = BigDecimal.valueOf(2);
    static final BigDecimal LN2 = lnReduced(TWO);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-kl-divergence " + why);
            System.exit(1);
        }
    }

    /** ln y for y in [1, 2]: 2 atanh((y - 1) / (y + 1)), where the ratio is at most 1/3. */
    static BigDecimal lnReduced(BigDecimal y) {
        BigDecimal z = y.subtract(BigDecimal.ONE).divide(y.add(BigDecimal.ONE), MC);
        BigDecimal z2 = z.multiply(z, MC), p = z, sum = BigDecimal.ZERO;
        for (int n = 0; n < 400; n++) {
            sum = sum.add(p.divide(BigDecimal.valueOf(2 * n + 1), MC), MC);
            p = p.multiply(z2, MC);
            if (p.abs().compareTo(TINY) < 0) break;
        }
        return sum.multiply(TWO, MC);
    }

    /** ln y for any y > 0. */
    static BigDecimal ln(BigDecimal y) {
        if (y.compareTo(BigDecimal.ONE) < 0) return ln(BigDecimal.ONE.divide(y, MC)).negate();
        int twos = 0;
        while (y.compareTo(TWO) > 0) {
            y = y.divide(TWO, MC);
            twos++;
        }
        return LN2.multiply(BigDecimal.valueOf(twos), MC).add(lnReduced(y), MC);
    }

    /** The decimal model of KL(p || q), and S = sum p |ln(p/q)|. */
    static double[] exact(double[] p, double[] q) {
        BigDecimal kl = BigDecimal.ZERO, s = BigDecimal.ZERO;
        for (int i = 0; i < p.length; i++) {
            if (p[i] == 0) continue;
            BigDecimal pi = new BigDecimal(p[i]);
            BigDecimal t = pi.multiply(ln(pi.divide(new BigDecimal(q[i]), MC)), MC);
            kl = kl.add(t, MC);
            s = s.add(t.abs(), MC);
        }
        return new double[] {kl.doubleValue(), s.doubleValue()};
    }

    static double[] randomDist(Random r, int k, boolean zeros) {
        double[] p = new double[k];
        double t = 0;
        for (int i = 0; i < k; i++) {
            p[i] = zeros && r.nextInt(4) == 0 ? 0 : Math.pow(r.nextDouble() + 1e-6, 3);
            t += p[i];
        }
        if (t == 0) p[0] = t = 1;
        for (int i = 0; i < k; i++) p[i] /= t;
        return p;
    }

    static double swapped(double[] p, double[] q) {
        double s = 0;
        for (int i = 0; i < p.length; i++) if (q[i] > 0) s += q[i] * Math.log(q[i] / p[i]);
        return s;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double worst = 0;
        int asym = 0, caught = 0, pairs = 1500;

        for (int trial = 0; trial < pairs; trial++) {
            int k = 2 + r.nextInt(29);
            double[] p = randomDist(r, k, trial % 2 == 0), q = randomDist(r, k, false);
            double[] ex = exact(p, q);
            double b = 2 * U * (k + 3) * (1 + ex[1]);
            double got = KlDivergence.klDivergence(p, q);
            // 1. against the decimal model
            need(Math.abs(got - ex[0]) <= b, "off the decimal model by " + Math.abs(got - ex[0]) + " with k = " + k);
            worst = Math.max(worst, Math.abs(got - ex[0]) / b);
            // 2. Gibbs
            need(ex[0] >= -4 * k * U, "the divergence is below 0");
            need(KlDivergence.klDivergence(p, p) == 0, "q = p does not give 0");
            // 3. bits
            double bits = KlDivergence.extraBits(p, q);
            need(Math.abs(bits - ex[0] / Math.log(2)) <= (b + 4 * k * U * (1 + ex[1])) / Math.log(2) * 2,
                    "extraBits is not the divergence in bits");
            // 5. not symmetric
            if (trial % 2 == 1) {          // p has no zeros, so KL(q || p) is finite
                double[] back = exact(q, p);
                double bb = 2 * U * (k + 3) * (1 + back[1]);
                if (Math.abs(KlDivergence.asymmetry(p, q)) > b + bb) asym++;
                if (Math.abs(swapped(p, q) - ex[0]) > b) caught++;
            }
        }
        need(asym >= pairs / 2 * 9 / 10, "the two directions agree too often: " + asym + " of " + pairs);
        need(caught >= pairs / 2 * 9 / 10, "check 1 cannot catch p and q swapped");

        // 4. a real code for dyadic q
        for (int trial = 0; trial < 500; trial++) {
            int k = 2 + r.nextInt(12);
            int[] len = new int[k];
            // a random full binary tree: split leaves until there are k of them
            java.util.List<Integer> leaves = new java.util.ArrayList<>();
            leaves.add(0);
            while (leaves.size() < k) {
                int at = r.nextInt(leaves.size()), d = leaves.remove(at);
                leaves.add(d + 1);
                leaves.add(d + 1);
            }
            double[] q = new double[k];
            for (int i = 0; i < k; i++) q[i] = Math.scalb(1.0, -leaves.get(i));
            double[] p = randomDist(r, k, true);
            len = Entropy.huffmanLengths(q);
            for (int i = 0; i < k; i++) need(len[i] == leaves.get(i), "Huffman length is not -log2 q");
            double avg = Entropy.averageLength(p, len) - Entropy.entropy(p);
            double[] ex = exact(p, q);
            double b = 2 * U * (k + 3) * (1 + ex[1]) / Math.log(2) * 2 + 8 * k * U;
            need(Math.abs(avg - ex[0] / Math.log(2)) <= b, "the code's extra length is not the divergence in bits");
            need(Math.abs(KlDivergence.extraBits(p, q) - avg) <= 2 * b, "extraBits is not the code's extra length");
        }

        // 6. zeros
        need(KlDivergence.klDivergence(new double[] {1, 0}, new double[] {0.5, 0.5}) == Math.log(2), "a p of 0 should add nothing");
        need(KlDivergence.klDivergence(new double[] {0.5, 0.5}, new double[] {1, 0}) == Double.POSITIVE_INFINITY,
                "a q of 0 under p > 0 should be infinite");
        need(KlDivergence.klDivergence(new double[] {1, 0}, new double[] {1, 0}) == 0, "q of 0 under p of 0 is fine");

        // 7. the worked numbers
        double[] fair = {0.5, 0.5}, bent = {0.9, 0.1};
        double a = KlDivergence.klDivergence(fair, bent), c = KlDivergence.klDivergence(bent, fair);
        double ea = exact(fair, bent)[0], ec = exact(bent, fair)[0];
        need(Math.abs(a - ea) <= 20 * U && Math.abs(c - ec) <= 20 * U, "the coin numbers against the model");
        need(Math.round(a * 1e4) == 5108 && Math.round(c * 1e4) == 3681, "should be 0.5108 and 0.3681 nats");
        need(KlDivergence.asymmetry(fair, bent) > 0.14, "the two directions should differ");

        System.out.println("OK B-kl-divergence checks=" + checks);
        if (args.length > 0) {
            System.out.println("worst error as a share of its bound: " + worst + "; asymmetric " + asym + " of " + pairs / 2);
            System.out.println("fair vs 0.9: " + a + " / " + ea + "; back: " + c + " / " + ec);
        }
    }
}
