// V1 · 2026-12-23 16:30 CST
import atlas.Abstention;
import atlas.ClaimChecking;
import java.util.Random;
import java.util.function.BiPredicate;

// Model: the exam worked in whole numbers. With p = a/100 and w = b/4, answering beats declining exactly
// when 4a - (100 - a) b > 0; the expected gain of a set of answers is summed in hundredths. A seeded exam
// whose answers come out right with chance p plays the rule against its own formula.
// 1. threshold and the answer-or-decline choice equal the whole-number test for every a in 0..100 and
//    b in 1..40 (the points where the two sides are equal are left out: there both are worth 0).
// 2. abstention declines whenever any claim fails B-claim-checking, whatever p is; else it follows p.
// 3. trade equals the whole-number sum; the bar w/(1+w) is never beaten by any other bar on 2000 seeded
//    sets, and a bar of 0.5 at w = 4 loses on some of them, so the check can fail.
// 4. Calibrated p: the seeded exam's mean gain lands within six standard deviations of trade's gain.
//    Miscalibrated p (truth 0.3 lower): the realised gain falls below zero (Breaks when).
// 5. Page numbers: w = 4 gives 0.8; the five questions give -0.55 answering all, +0.25 and 2 of 5 at the bar.
public class BkAbstention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-abstention " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        int ties = 0;
        for (int b = 1; b <= 40; b++) {
            double w = b / 4.0;
            for (int a = 0; a <= 100; a++) {
                double p = a / 100.0;
                long side = 4L * a - (100L - a) * b;
                if (side == 0) {
                    ties++;
                    continue;
                }
                check((p > Abstention.threshold(w)) == (side > 0), "answer exactly when it pays");
                String got = Abstention.abstention("It ran 40 hours [1].", new String[] {"It ran 40 hours."}, 0.5,
                        (c, s) -> true, p, w);
                check(got.equals(side > 0 ? "It ran 40 hours [1]." : Abstention.DECLINE), "abstention choice");
            }
        }
        check(ties > 0, "ties exist and were left out");

        String[] shown = {"The pump ran 40 hours.", "It was serviced in 2019."};
        String[] answers = {"The pump ran 40 hours [1]. It was serviced in 2019 [2].",
            "The pump ran 400 hours [1]. It was serviced in 2019 [2].",
            "The pump ran 40 hours [1]. It was serviced [3]."};
        BiPredicate<String, String> yes = (c, s) -> true;
        for (String a : answers) {
            boolean all = true;
            for (boolean ok : ClaimChecking.claimChecking(a, shown, 0.5, yes)) {
                all &= ok;
            }
            for (double p : new double[] {0.5, 0.99, 1.0}) {
                String got = Abstention.abstention(a, shown, 0.5, yes, p, 1);
                check(got.equals(all && p > 0.5 ? a : Abstention.DECLINE), "a failed claim declines");
            }
        }

        Random r = new Random(12345L);
        int halfLoses = 0;
        for (int t = 0; t < 2000; t++) {
            int b = 1 + r.nextInt(16);
            double w = b / 4.0;
            int n = 1 + r.nextInt(8);
            int[] a = new int[n];
            double[] p = new double[n];
            for (int i = 0; i < n; i++) {
                a[i] = r.nextInt(101);
                p[i] = a[i] / 100.0;
            }
            double t0 = Abstention.threshold(w);
            double[] got = Abstention.trade(p, t0, w);
            long hundredths = 0;
            int answered = 0;
            for (int i = 0; i < n; i++) {
                if (p[i] > t0) {
                    answered++;
                    hundredths += 4L * a[i] - (100L - a[i]) * b;
                }
            }
            check(Math.abs(got[0] - (double) answered / n) <= 1e-15, "share answered");
            check(Math.abs(got[1] - hundredths / 400.0 / n) <= 1e-12, "gain");
            for (int bar = -1; bar <= 100; bar++) {
                check(Abstention.trade(p, bar / 100.0 + 0.005, w)[1] <= got[1] + 1e-12, "no bar beats w/(1+w)");
            }
            if (b == 16 && Abstention.trade(p, 0.5, w)[1] < got[1] - 1e-12) {
                halfLoses++;
            }
        }
        check(halfLoses > 0, "a bar of 0.5 at w = 4 loses");

        double[] p = {0.95, 0.9, 0.7, 0.6, 0.3};
        double w = 4;
        int rounds = 40000;
        double sum = 0, squares = 0, wrongSum = 0;
        for (int i = 0; i < rounds; i++) {
            double g = 0, gw = 0;
            for (double x : p) {
                if (x > Abstention.threshold(w)) {
                    g += r.nextDouble() < x ? 1 : -w;
                    gw += r.nextDouble() < x - 0.3 ? 1 : -w;
                }
            }
            sum += g / p.length;
            squares += (g / p.length) * (g / p.length);
            wrongSum += gw / p.length;
        }
        double expect = Abstention.trade(p, Abstention.threshold(w), w)[1];
        // Per round: answered q has variance (1+w)^2 x(1-x); the mean of 5 is divided by 5.
        double var = 0;
        for (double x : p) {
            if (x > 0.8) {
                var += (1 + w) * (1 + w) * x * (1 - x);
            }
        }
        double sd = Math.sqrt(var / 25 / rounds);
        check(Math.abs(sum / rounds - expect) <= 6 * sd, "calibrated: gain as promised");
        check(wrongSum / rounds < 0, "miscalibrated: loses");

        double[] all = Abstention.trade(p, -1, w);
        double[] atBar = Abstention.trade(p, Abstention.threshold(w), w);
        check(Abstention.threshold(4) == 0.8, "bar 0.8");
        check(Math.round(all[1] * 100) == -55 && Math.round(atBar[1] * 100) == 25 && atBar[0] == 0.4,
                "page: -0.55, +0.25, 2 of 5");
        System.out.println("OK B-abstention checks=" + checks);
        if (args.length > 0) {
            System.out.println(all[1] + " " + atBar[1] + " " + sum / rounds + " " + sd + " " + wrongSum / rounds
                    + " ties " + ties + " squares " + squares);
        }
    }
}
