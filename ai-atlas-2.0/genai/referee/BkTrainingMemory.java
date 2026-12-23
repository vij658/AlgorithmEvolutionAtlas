// V1 · 2026-12-23 15:44 CST
import atlas.TrainingMemory;
import atlas.TrainingStep;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: the saved tables written out one by one as shapes and added up; weights counted matrix by matrix.
// 1. The activation count, and its growth with batch and length.  2. Two optimiser numbers per weight.
// 3. Bytes, adding one number at a time.  4. Page numbers; attention without its table saves less.
// Left out: which tensors a real library keeps, buffers and fragmentation (the choice is stated on the page).
public class BkTrainingMemory {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-training-memory " + what);
            System.exit(1);
        }
        checks++;
    }

    /** The shapes one block keeps for one sequence, in the page's list. */
    static long saved(long n, long d, long heads, long layers, long dff) {
        List<long[]> shapes = new ArrayList<>();
        for (long l = 0; l < layers; l++) {
            for (int i = 0; i < 8; i++) {
                shapes.add(new long[] {n, d});
            }
            for (long h = 0; h < heads; h++) {
                shapes.add(new long[] {n, n});
            }
            shapes.add(new long[] {n, dff});
        }
        long sum = 0;
        for (long[] s : shapes) {
            sum += s[0] * s[1];
        }
        return sum;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 2000; t++) {
            int n = 1 + r.nextInt(40), d = 1 + r.nextInt(40), h = 1 + r.nextInt(8), layers = 1 + r.nextInt(6),
                    dff = 1 + r.nextInt(80);
            long a = TrainingMemory.activationNumbers(n, d, h, layers, dff);
            check(a == saved(n, d, h, layers, dff), "activation count");
            check(TrainingMemory.activationNumbers(2 * n, d, h, layers, dff) - 2 * a == 2L * layers * h * n * n,
                    "length: the attention tables grow with its square");
            int weights = 1 + r.nextInt(200), wb = 8 << r.nextInt(3), ab = 1 + r.nextInt(32);
            long weightBits = 0, activationBits = 0;
            for (int i = 0; i < 4 * weights; i++) {
                weightBits += wb;
            }
            for (long i = 0; i < a % 1000; i++) {
                activationBits += ab;
            }
            check(TrainingMemory.trainingMemory(weights, a % 1000, wb, ab)
                    == (weightBits + 7) / 8 + (activationBits + 7) / 8, "bytes");
            TrainingStep.State state = new TrainingStep.State(weights);
            double[] w = new double[weights], g = new double[weights];
            TrainingStep.update(w, g, state, 0.1, 0);
            check(TrainingMemory.optimiserNumbers(state) == 2L * weights, "two per weight");
        }
        // vocabulary table, then per block four attention maps, two feed-forward maps with biases, two norms
        long p = 32000L * 512 + 2 * 512;
        for (int l = 0; l < 8; l++) {
            p += 4L * 512 * 512 + 2L * 512 * 2048 + 2048 + 512 + 4 * 512;
        }
        long a = 0;
        for (int b = 0; b < 8; b++) {
            a += TrainingMemory.activationNumbers(1024, 512, 8, 8, 2048);
        }
        check(p == 41587712L, "page P");
        check(a == 939524096L && a == 8 * saved(1024, 512, 8, 8, 2048), "page A");
        check(TrainingMemory.trainingMemory(p, a, 32, 32) == 4423499776L && (4 * p + a) * 4 == 4423499776L, "page bytes");
        check(TrainingMemory.trainingMemory(p, 0, 32, 32) == 665403392L, "page weights, gradients, averages");
        check(TrainingMemory.trainingMemory(p, a, 32, 32) > 20 * p * 4, "weights alone are far too little");
        check(a - 8L * 8 * 8 * 1024 * 1024 < a, "without the n x n tables A is smaller");
        if (args.length > 0) {
            System.out.println("P " + p + " A " + a);
        }
        System.out.println("OK B-training-memory checks=" + checks);
    }
}
