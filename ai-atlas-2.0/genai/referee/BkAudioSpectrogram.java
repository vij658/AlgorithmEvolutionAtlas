// V1 · 2026-12-23 15:51 CST
import atlas.AudioSpectrogram;
import java.util.Random;

// Model: each column is computed straight from the definition, one frame at a time, as the length of the
// windowed sum of x times cos and sin of an angle reduced modulo n first; nothing is shared with filter().
// 1. filter() equals a naive strided sum for small waves, kernels and hops, and refuses a short wave or hop 0.
// 2. Shape: frames = 1 + floor((samples - n) / hop), columns n/2 + 1, for many small sizes.
// 3. Every value equals the direct sum within a tolerance derived below.
// 4. A tone on column k0 (2 <= k0 <= n/2 - 2) has strength n/4 at k0 whatever its phase; a broken variant that
//    keeps only the cosine filter varies with phase, so the check can fail.
// 5. Column spacing is rate / n: a tone peaks at column m with window n and at 2m with window 2n.
// 6. A tone above half the rate (rate - f) gives the same magnitudes as f.
// 7. log(): equals Math.log(S + floor), silence stays finite, doubling the wave adds log 2.
// 8. Page numbers: 16000 samples, n = 400, hop = 160 give 98 frames of 201 columns; 1000 against 7000 cycles
//    at 8000 samples a second with n = 64 peak in column 8 and agree.
// Left out: the cost line (operation counts) and the Mel bands, which the class does not build.
public class BkAudioSpectrogram {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-audio-spectrogram " + what);
            System.exit(1);
        }
        checks++;
    }

    // Direct definition for one frame and one column. The angle index (k*i) mod n keeps the argument small.
    static double direct(double[] x, int start, int n, int k, boolean withSine) {
        double re = 0;
        double im = 0;
        for (int i = 0; i < n; i++) {
            double w = 0.5 * (1 - Math.cos(2 * Math.PI * i / n));
            double a = 2 * Math.PI * (int) (((long) k * i) % n) / n;
            re += w * x[start + i] * Math.cos(a);
            im -= w * x[start + i] * Math.sin(a);
        }
        return withSine ? Math.sqrt(re * re + im * im) : Math.abs(re);
    }

    static double[] tone(int samples, double cyclesPerSample, double phase) {
        double[] x = new double[samples];
        for (int i = 0; i < samples; i++) {
            x[i] = Math.cos(2 * Math.PI * cyclesPerSample * i + phase);
        }
        return x;
    }

    static int peak(double[] row) {
        int best = 0;
        for (int k = 1; k < row.length; k++) {
            best = row[k] > row[best] ? k : best;
        }
        return best;
    }

    // Tolerance, derived before any run: with |x| <= 1 and |w| <= 1 each of the n products in a sum carries at
    // most about 4 machine epsilons of relative error, and each partial sum is at most n, so a sum is off by at
    // most 4 * n * n * eps; the two ways of forming the angle differ by at most about n * eps radians, adding
    // n * n * eps. Taking the length of (re, im) keeps that order. Bound: 8 * n * n * eps.
    static double tolerance(int n) {
        return 8.0 * n * n * Math.ulp(1.0);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1. filter against a naive strided sum.
        for (int len = 1; len <= 12; len++) {
            for (int kl = 1; kl <= len; kl++) {
                for (int hop = 1; hop <= 4; hop++) {
                    double[] wave = new double[len];
                    double[] kernel = new double[kl];
                    for (int i = 0; i < len; i++) {
                        wave[i] = r.nextInt(7) - 3;
                    }
                    for (int i = 0; i < kl; i++) {
                        kernel[i] = r.nextInt(5) - 2;
                    }
                    double[] got = AudioSpectrogram.filter(wave, kernel, hop);
                    int count = 0;
                    for (int start = 0; start + kl <= len; start += hop) {
                        double s = 0;
                        for (int i = 0; i < kl; i++) {
                            s += kernel[i] * wave[start + i];
                        }
                        check(count < got.length && got[count] == s, "filter value");
                        count++;
                    }
                    check(count == got.length, "filter length");
                }
            }
        }
        boolean refused = false;
        try {
            AudioSpectrogram.filter(new double[3], new double[4], 1);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "short wave refused");
        refused = false;
        try {
            AudioSpectrogram.filter(new double[5], new double[2], 0);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "hop 0 refused");

        // 2 and 3. Shape and every value against the direct sum.
        for (int n = 2; n <= 16; n++) {
            for (int hop = 1; hop <= 5; hop++) {
                for (int samples = n; samples <= n + 11; samples++) {
                    double[] x = new double[samples];
                    for (int i = 0; i < samples; i++) {
                        x[i] = 2 * r.nextDouble() - 1;
                    }
                    double[][] s = AudioSpectrogram.audioSpectrogram(x, n, hop);
                    check(s.length == 1 + (samples - n) / hop, "frames");
                    for (int f = 0; f < s.length; f++) {
                        check(s[f].length == n / 2 + 1, "columns");
                        for (int k = 0; k <= n / 2; k++) {
                            check(Math.abs(s[f][k] - direct(x, f * hop, n, k, true)) <= tolerance(n), "value");
                        }
                    }
                }
            }
        }

        // 4. Phase indifference on an exact column, and a broken cosine-only variant that is not indifferent.
        for (int n = 8; n <= 64; n *= 2) {
            for (int k0 = 2; k0 <= n / 2 - 2; k0++) {
                double low = Double.POSITIVE_INFINITY;
                double high = 0;
                for (int p = 0; p < 16; p++) {
                    double phase = 2 * Math.PI * p / 16;
                    double[][] s = AudioSpectrogram.audioSpectrogram(tone(n, (double) k0 / n, phase), n, n);
                    check(Math.abs(s[0][k0] - n / 4.0) <= tolerance(n), "phase " + n + " " + k0);
                    double broken = direct(tone(n, (double) k0 / n, phase), 0, n, k0, false);
                    low = Math.min(low, broken);
                    high = Math.max(high, broken);
                }
                // The cosine part alone is (n/4)|cos(phase)|, so over 16 phases it spans 0 to n/4.
                check(high - low > n / 8.0, "cosine-only variant depends on phase");
            }
        }

        // 5. Column spacing rate / n.
        for (int m = 2; m <= 12; m++) {
            double cycles = m / 32.0;
            double[][] a = AudioSpectrogram.audioSpectrogram(tone(32, cycles, 0.3), 32, 32);
            double[][] b = AudioSpectrogram.audioSpectrogram(tone(64, cycles, 0.3), 64, 64);
            check(peak(a[0]) == m && peak(b[0]) == 2 * m, "spacing " + m);
        }

        // 6 and 8. Folding above half the rate, with the page's numbers.
        double[] low = new double[640];
        double[] high = new double[640];
        for (int i = 0; i < 640; i++) {
            low[i] = Math.sin(2 * Math.PI * 1000.0 * i / 8000.0);
            high[i] = Math.sin(2 * Math.PI * 7000.0 * i / 8000.0);
        }
        double[][] sl = AudioSpectrogram.audioSpectrogram(low, 64, 32);
        double[][] sh = AudioSpectrogram.audioSpectrogram(high, 64, 32);
        double worst = 0;
        for (int f = 0; f < sl.length; f++) {
            check(peak(sl[f]) == 8, "1000 cycles in column 8");
            for (int k = 0; k <= 32; k++) {
                worst = Math.max(worst, Math.abs(sl[f][k] - sh[f][k]));
            }
        }
        // The two sample rows differ only in the rounding of sin at arguments up to 2*pi*7000*640/8000, about
        // 3519 radians: each sample is off by at most about 3519 * eps, so a column by 64 times that.
        check(worst <= 64 * 3600 * Math.ulp(1.0) + tolerance(64), "7000 folds onto 1000");
        double[][] big = AudioSpectrogram.audioSpectrogram(new double[16000], 400, 160);
        check(big.length == 98 && big[0].length == 201, "page shape 98 x 201");

        // 7. log.
        double[][] quiet = AudioSpectrogram.log(AudioSpectrogram.audioSpectrogram(new double[64], 32, 16), 1e-6);
        for (double[] row : quiet) {
            for (double v : row) {
                check(Double.isFinite(v) && v == Math.log(1e-6), "silence finite");
            }
        }
        double[] wave = tone(64, 4.0 / 32, 0.2);
        double[] twice = new double[64];
        for (int i = 0; i < 64; i++) {
            twice[i] = 2 * wave[i];
        }
        double[][] one = AudioSpectrogram.audioSpectrogram(wave, 32, 16);
        double[][] lo = AudioSpectrogram.log(one, 0);
        double[][] lt = AudioSpectrogram.log(AudioSpectrogram.audioSpectrogram(twice, 32, 16), 0);
        for (int f = 0; f < lo.length; f++) {
            check(lo[f][4] == Math.log(one[f][4]), "log equals Math.log");
            // Doubling is exact in binary, so S doubles to within the sum's rounding; log 2 to within 1e-12.
            check(Math.abs(lt[f][4] - lo[f][4] - Math.log(2)) <= 1e-12, "doubling adds log 2");
        }

        System.out.println("OK B-audio-spectrogram checks=" + checks);
        if (args.length > 0) {
            System.out.println("frames=" + big.length + " columns=" + big[0].length + " peak=" + peak(sl[0])
                    + " fold_gap=" + worst);
        }
    }
}
