// V1 · 2026-12-23 15:45 CST
import atlas.MatmulCost;
import atlas.VectorisedBatch;
import java.util.Random;

/**
 * Referee for B-vectorised-batch. The second models: exact long sums for the answers, and a
 * counting machine that walks each schedule and tallies every number it reads and writes (8 bytes
 * each) and every multiply-add, then takes the floor max(ceil(work / rate), ceil(bytes / bandwidth))
 * by its own arithmetic. Every bound was derived before the first run.
 *  1. whole-number X, W, b: Y = X W^T + b equals the long sums exactly, row i equals W x_i + b,
 *     and the product equals the loop exactly; for random reals they agree within 2 (n + 1) u
 *     times the sum of |terms|;
 *  2. the work is B m n multiply-adds in both (counted by the direct triple loop of A-matmul-cost);
 *  3. the loop's floor and the product's floor equal the counting machine's for random sizes,
 *     rates and bandwidths, so the bytes are 8 B (m n + n + m) and 8 (B n + m n + B m);
 *  4. the worked numbers: 100 million multiply-adds, 801.6 million and 9.6 million bytes,
 *     50.1 million and 12.5 million ticks, a ratio that rounds to 4;
 *  5. the Breaks-when: on a machine where arithmetic is the floor for both (bandwidth at least
 *     8 (m n + n + m) times the rate over m n), the loop is not slower; and the check can fail:
 *     a schedule that fetched W once per row and per output would count more bytes than either.
 * Left out: real caches, which the page's own made-up machine also leaves out.
 */
public class BkVectorisedBatch {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-vectorised-batch " + why);
            System.exit(1);
        }
    }

    static long ceil(long a, long b) {
        return a / b + (a % b == 0 ? 0 : 1);
    }

    /** The counting machine: {multiply-adds, bytes} of the loop, W read again for each row. */
    static long[] countLoop(long batch, long m, long n) {
        long work = 0, numbers = 0;
        for (long i = 0; i < batch; i++) {
            numbers += n;            // the row x_i
            numbers += m * n;        // all of W again
            numbers += m;            // the m answers written
            work += m * n;
        }
        return new long[] {work, 8 * numbers};
    }

    /** The same for the one product: X, W and Y each moved once. */
    static long[] countProduct(long batch, long m, long n) {
        long work = 0;
        for (long i = 0; i < batch; i++) work += m * n;
        return new long[] {work, 8 * (batch * n + m * n + batch * m)};
    }

    static long floor(long[] wb, long rate, long bandwidth) {
        return Math.max(ceil(wb[0], rate), ceil(wb[1], bandwidth));
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. the answers and the work
        for (int trial = 0; trial < 10000; trial++) {
            int bsz = 1 + r.nextInt(8), m = 1 + r.nextInt(6), n = 1 + r.nextInt(6);
            double[][] w = new double[m][n], x = new double[bsz][n];
            double[] b = new double[m];
            long[][] wl = new long[m][n], xl = new long[bsz][n];
            long[] bl = new long[m];
            for (int k = 0; k < m; k++) {
                b[k] = bl[k] = r.nextInt(41) - 20;
                for (int j = 0; j < n; j++) w[k][j] = wl[k][j] = r.nextInt(41) - 20;
            }
            for (int i = 0; i < bsz; i++) for (int j = 0; j < n; j++) x[i][j] = xl[i][j] = r.nextInt(41) - 20;
            double[][] y = VectorisedBatch.vectorisedBatch(w, b, x), loop = VectorisedBatch.oneByOne(w, b, x);
            need(y.length == bsz && y[0].length == m, "Y is not (B x m)");
            for (int i = 0; i < bsz; i++) {
                for (int k = 0; k < m; k++) {
                    long s = bl[k];
                    for (int j = 0; j < n; j++) s += wl[k][j] * xl[i][j];
                    need(y[i][k] == s, "Y = X W^T + b is not the exact sum");
                    need(loop[i][k] == s, "the loop is not W x_i + b");
                }
            }
            double[][] wr = new double[m][n], xr = new double[bsz][n];
            double[] br = new double[m];
            for (int k = 0; k < m; k++) {
                br[k] = r.nextGaussian();
                for (int j = 0; j < n; j++) wr[k][j] = r.nextGaussian();
            }
            for (int i = 0; i < bsz; i++) for (int j = 0; j < n; j++) xr[i][j] = r.nextGaussian();
            double[][] yr = VectorisedBatch.vectorisedBatch(wr, br, xr), lr = VectorisedBatch.oneByOne(wr, br, xr);
            for (int i = 0; i < bsz; i++) {
                for (int k = 0; k < m; k++) {
                    double mag = Math.abs(br[k]);
                    for (int j = 0; j < n; j++) mag += Math.abs(wr[k][j] * xr[i][j]);
                    need(Math.abs(yr[i][k] - lr[i][k]) <= 2 * (n + 1) * U * mag, "the product and the loop disagree");
                }
            }
            long[] count = {0};
            double[][] wt = new double[n][m];
            for (int k = 0; k < m; k++) for (int j = 0; j < n; j++) wt[j][k] = w[k][j];
            MatmulCost.multiply(x, wt, count);
            need(count[0] == (long) bsz * m * n && countLoop(bsz, m, n)[0] == count[0], "the work is not B m n");
        }

        // 3. the floors against the counting machine
        for (int trial = 0; trial < 20000; trial++) {
            long bsz = 1 + r.nextInt(300), m = 1 + r.nextInt(300), n = 1 + r.nextInt(300);
            long rate = 1 + r.nextInt(64), bw = 1 + r.nextInt(256);
            need(VectorisedBatch.loopTicks(bsz, m, n, rate, bw) == floor(countLoop(bsz, m, n), rate, bw), "the loop's floor is wrong");
            need(VectorisedBatch.batchTicks(bsz, m, n, rate, bw) == floor(countProduct(bsz, m, n), rate, bw), "the product's floor is wrong");
        }

        // 4. the worked numbers
        long[] lw = countLoop(100, 1000, 1000), pw = countProduct(100, 1000, 1000);
        need(lw[0] == 100_000_000L && pw[0] == 100_000_000L, "the work is not 100 million");
        need(lw[1] == 801_600_000L && pw[1] == 9_600_000L, "the bytes are not 801.6 and 9.6 million");
        long lt = VectorisedBatch.loopTicks(100, 1000, 1000, 8, 16), bt = VectorisedBatch.batchTicks(100, 1000, 1000, 8, 16);
        need(lt == 50_100_000L && bt == 12_500_000L, "the floors are not 50.1 and 12.5 million ticks");
        need(Math.round((double) lt / bt) == 4, "the product is not about 4 times faster");

        // 5. when the loop loses nothing, and a schedule that the count would catch
        for (int trial = 0; trial < 2000; trial++) {
            long bsz = 1 + r.nextInt(100), m = 1 + r.nextInt(100), n = 1 + r.nextInt(100), rate = 1 + r.nextInt(16);
            long bw = ceil(8 * (m * n + n + m) * rate, m * n);
            need(VectorisedBatch.loopTicks(bsz, m, n, rate, bw) == VectorisedBatch.batchTicks(bsz, m, n, rate, bw),
                    "the loop is slower even when arithmetic is the floor");
            long wasteful = 8 * bsz * (m * m * n + n + m);
            need(m == 1 || wasteful > countLoop(bsz, m, n)[1], "a wasteful schedule is not caught by the byte count");
        }

        System.out.println("OK B-vectorised-batch checks=" + checks);
        if (args.length > 0) System.out.println("loop " + lt + " ticks, product " + bt + " ticks, ratio " + (double) lt / bt);
    }
}
