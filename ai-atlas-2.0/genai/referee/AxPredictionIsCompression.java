// V1 · 2026-12-23 14:39 CST
import atlas.PredictionIsCompression;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: predictors with integer weights over 3 symbols, all texts of length 1 to 6, exact integers.
// Derived first: a block of size 2^-L inside an interval of width p needs 2^-L <= p, and one always
// exists once 2^-L <= p/2. So the shortest L has 1 <= p * 2^L < 4, that is -log2 p <= L < -log2 p + 2.
// 1. Every text: the length is inside that bound and decoding returns the text.
// 2. Per model and length: no code is the beginning of another, and the 2^-L add to at most 1.
// 3. A predictor giving a text more than 4 times the probability writes it in strictly fewer bits.
// 4. Broken variant (last bit cut off): a code ending in 1 decodes to a different text.
public class AxPredictionIsCompression {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-prediction-is-compression " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        List<long[][]> models = new ArrayList<>();
        long[] flat = {1, 1, 1};
        models.add(new long[][] {flat, flat, flat, flat});
        models.add(new long[][] {{8, 1, 1}, {8, 1, 1}, {1, 8, 1}, {1, 1, 8}});
        for (int m = 0; m < 6; m++) {
            long[][] w = new long[4][3];
            for (long[] row : w) {
                for (int i = 0; i < 3; i++) {
                    row[i] = 1 + r.nextInt(20);
                }
            }
            models.add(w);
        }
        int cut = 0;
        for (int n = 1; n <= 6; n++) {
            int count = (int) Math.round(Math.pow(3, n));
            List<List<BigInteger[]>> spans = new ArrayList<>();
            List<int[]> lengths = new ArrayList<>();
            for (long[][] w : models) {
                List<BigInteger[]> sp = new ArrayList<>();
                int[] len = new int[count];
                String[] codes = new String[count];
                for (int t = 0; t < count; t++) {
                    int[] text = new int[n];
                    for (int i = 0, v = t; i < n; i++, v /= 3) {
                        text[i] = v % 3;
                    }
                    String code = PredictionIsCompression.predictionIsCompression(w, text);
                    BigInteger[] s = PredictionIsCompression.span(w, text);
                    BigInteger scaled = s[1].shiftLeft(code.length());
                    check(scaled.compareTo(s[2]) >= 0 && scaled.compareTo(s[2].shiftLeft(2)) < 0, "length bound");
                    check(Arrays.equals(PredictionIsCompression.decode(w, code, n), text), "round trip");
                    if (code.endsWith("1")) {
                        String shorter = code.substring(0, code.length() - 1);
                        check(!Arrays.equals(PredictionIsCompression.decode(w, shorter, n), text), "cut code still right");
                        cut++;
                    }
                    sp.add(s);
                    len[t] = code.length();
                    codes[t] = code;
                }
                String[] sorted = codes.clone();
                Arrays.sort(sorted);
                for (int t = 1; t < count; t++) {
                    check(!sorted[t].startsWith(sorted[t - 1]), "one code begins another");
                }
                BigInteger kraft = BigInteger.ZERO;
                for (int l : len) {
                    kraft = kraft.add(BigInteger.ONE.shiftLeft(200 - l));
                }
                check(kraft.compareTo(BigInteger.ONE.shiftLeft(200)) <= 0, "Kraft sum above 1");
                spans.add(sp);
                lengths.add(len);
            }
            for (int a = 0; a < models.size(); a++) {
                for (int b = 0; b < models.size(); b++) {
                    for (int t = 0; t < count; t++) {
                        BigInteger[] x = spans.get(a).get(t), y = spans.get(b).get(t);
                        if (x[1].multiply(y[2]).compareTo(y[1].multiply(x[2]).shiftLeft(2)) > 0) {
                            check(lengths.get(a)[t] < lengths.get(b)[t], "better predictor, longer code");
                        }
                    }
                }
            }
        }
        check(cut > 0, "the broken variant was never tried");
        System.out.println("OK A-prediction-is-compression checks=" + checks);
        if (args.length > 0) {
            int[] text = {0, 0, 0, 0, 0, 0};
            for (int m = 0; m < 2; m++) {
                BigInteger[] s = PredictionIsCompression.span(models.get(m), text);
                System.out.println("model " + m + " p=" + s[1] + "/" + s[2] + " bits "
                        + -Math.log(s[1].doubleValue() / s[2].doubleValue()) / Math.log(2) + " code "
                        + PredictionIsCompression.predictionIsCompression(models.get(m), text));
            }
            int[] other = {2, 1, 0, 2, 1, 0};
            System.out.println("other " + PredictionIsCompression.predictionIsCompression(models.get(0), other).length()
                    + " " + PredictionIsCompression.predictionIsCompression(models.get(1), other).length());
        }
    }
}
