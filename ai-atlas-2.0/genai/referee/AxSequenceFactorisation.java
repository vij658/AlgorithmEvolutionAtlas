// V1 · 2026-12-23 14:38 CST
import atlas.SequenceFactorisation;
import java.math.BigInteger;
import java.util.Random;

// Model: every joint table is a list of integer weights, so P(x) = weight[x] / total exactly.
// 1. For k = 2, 3 and n = 1..4, 200 seeded tables with zeros: the chain product equals weight[x] / total.
// 2. The products over all sequences of a table add to 1.
// 3. Broken variant (condition on the previous item only): on "third item copies the first" it gives 1/8, not 1/4.
public class AxSequenceFactorisation {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-sequence-factorisation " + what);
            System.exit(1);
        }
        checks++;
    }

    static int[] digits(int s, int k, int n) {
        int[] x = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = s % k;
            s /= k;
        }
        return x;
    }

    /** P(x1) times P(xi | x(i-1)) for i > 1, returned as {num, den}. */
    static long[] shortMemory(long[] w, int k, int[] x) {
        long num = 1, den = 1;
        for (int i = 0; i < x.length; i++) {
            long both = 0, prev = 0;
            for (int s = 0; s < w.length; s++) {
                int[] y = digits(s, k, x.length);
                if (i == 0 || y[i - 1] == x[i - 1]) {
                    prev += w[s];
                    if (y[i] == x[i]) {
                        both += w[s];
                    }
                }
            }
            num *= both;
            den *= prev;
        }
        return new long[] {num, den};
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int k = 2; k <= 3; k++) {
            for (int n = 1; n <= 4; n++) {
                int size = (int) Math.round(Math.pow(k, n));
                for (int t = 0; t < 200; t++) {
                    long[] w = new long[size];
                    long total = 0;
                    for (int s = 0; s < size; s++) {
                        w[s] = r.nextInt(4) == 0 ? 0 : r.nextInt(10);
                        total += w[s];
                    }
                    if (total == 0) {
                        continue;
                    }
                    BigInteger sumNum = BigInteger.ZERO, sumDen = BigInteger.ONE;
                    for (int s = 0; s < size; s++) {
                        BigInteger[] p = SequenceFactorisation.sequenceFactorisation(w, k, digits(s, k, n));
                        check(p[0].multiply(BigInteger.valueOf(total)).equals(p[1].multiply(BigInteger.valueOf(w[s]))),
                                "product differs from the joint, k=" + k + " n=" + n);
                        sumNum = sumNum.multiply(p[1]).add(p[0].multiply(sumDen));
                        sumDen = sumDen.multiply(p[1]);
                        BigInteger g = sumNum.gcd(sumDen);
                        sumNum = sumNum.divide(g);
                        sumDen = sumDen.divide(g);
                    }
                    check(sumNum.equals(sumDen), "products do not add to 1");
                }
            }
        }
        long[] copy = new long[8];
        for (int s = 0; s < 8; s++) {
            int[] y = digits(s, 2, 3);
            copy[s] = y[0] == y[2] ? 1 : 0;
        }
        int[] x = {0, 1, 0};
        BigInteger[] full = SequenceFactorisation.sequenceFactorisation(copy, 2, x);
        long[] cut = shortMemory(copy, 2, x);
        check(full[0].intValue() == 1 && full[1].intValue() == 4, "full chain should give 1/4");
        check(cut[0] * 8 == cut[1], "short memory should give 1/8");
        System.out.println("OK A-sequence-factorisation checks=" + checks);
        if (args.length > 0) {
            System.out.println("x=010 full " + full[0] + "/" + full[1] + " short " + cut[0] + "/" + cut[1]);
        }
    }
}
