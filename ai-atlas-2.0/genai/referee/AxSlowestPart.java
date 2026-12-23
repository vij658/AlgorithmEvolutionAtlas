// V1 · 2026-12-23 14:39 CST
/* Model: a job of n one-tick units, k of which cannot be split and run alone. Workers are simulated tick by
 * tick, with the alone units placed at seeded random points; all comparisons are in integers.
 * 1 no run beats the bound; 2 the bound is reached when the split part divides evenly; 3 the speed-up never
 * passes n/k = 1/s; 4 the class equals the exact bound; 5 if the unsplit part may run while others work, the
 * bound is beaten, so "alone" is needed; 6 the worked numbers of the page. */
import atlas.SlowestPart;
import java.util.Random;

public class AxSlowestPart {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL A-slowest-part " + what); System.exit(1); }
        checks++;
    }

    public static void main(String[] args) {
        Random rnd = new Random(12345L);
        for (int n = 1; n <= 60; n++) {
            for (int k = 0; k <= n; k++) {
                for (int p = 1; p <= 12; p++) {
                    int alone = k, shared = n - k, time = 0;
                    while (alone + shared > 0) {
                        time++;
                        if (alone > 0 && (shared == 0 || rnd.nextBoolean())) alone--;
                        else shared -= Math.min(p, shared);
                    }
                    long boundTop = (long) n * p, boundBottom = (long) k * p + (n - k);   // bound = top / bottom
                    check((long) n * boundBottom <= boundTop * time, "beat the bound n=" + n + " k=" + k + " p=" + p);
                    if ((n - k) % p == 0) check((long) n * boundBottom == boundTop * time, "bound not reached");
                    if (k > 0) check((long) n <= (long) time * n / k && time >= k, "passed 1/s");
                    double exact = (double) boundTop / boundBottom;
                    check(Math.abs(SlowestPart.slowestPart((double) k / n, p) - exact) <= 1e-12 * exact, "class");
                }
            }
        }
        // overlap: 5 units that one worker must do, 5 that the other does at the same time
        int oneWorker = 10, overlapped = Math.max(5, 5);
        check((double) oneWorker / overlapped > SlowestPart.slowestPart(0.5, 2), "overlap did not beat the bound");

        check(Math.abs(SlowestPart.slowestPart(0.1, 9) - 5) < 1e-12, "page 9");
        check(Math.abs(SlowestPart.slowestPart(0.1, 99) - 55.0 / 6) < 1e-12, "page 99");
        check(SlowestPart.slowestPart(0.1, 1000000) < 10, "page limit");
        System.out.println("OK A-slowest-part checks=" + checks);
    }
}
