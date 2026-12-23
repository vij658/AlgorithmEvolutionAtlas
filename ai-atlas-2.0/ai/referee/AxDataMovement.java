// V1 · 2026-12-23 14:14 CST
import atlas.DataMovement;

import java.util.Random;

/*
 * Referee for A-data-movement. The model: a tiny machine that in one tick can move at most B bytes from
 * memory into a buffer and run at most F operations, each operation needing its own q bytes to have
 * arrived (this tick or earlier). A kernel is W operations, so Q = W * q bytes. All arithmetic is in
 * integers, so every comparison is exact. Bound derived before any run: in T ticks at most T*F operations
 * run and T*B bytes arrive, so T >= ceil(W/F) and T >= ceil(Q/B); the greedy machine that moves and
 * computes as much as it can every tick reaches exactly max of the two (done(t) = min(tF, floor(tB/q)),
 * by induction).
 * Checked, for every F, B, q in 1..6 and W in 1..40:
 *  1. The greedy machine finishes in exactly DataMovement.dataMovement(W, Q, F, B) ticks.
 *  2. 200 seeded random schedules that obey the two limits never finish sooner than that floor.
 *  3. A machine that loads everything first and then computes takes ceil(W/F) + ceil(Q/B) ticks, which is
 *     more than the floor whenever both parts take a tick: overlap is what reaches the floor.
 *  4. The broken model "time = W/F, memory is free" is wrong for some memory-bound kernel (the check can fail).
 *  5. memoryBound agrees with intensity below ridge, up to rounding to whole ticks: exact when F and B divide.
 */
public class AxDataMovement {
    static int checks = 0;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-data-movement " + what);
            System.exit(1);
        }
    }

    static long greedy(long w, long q, long f, long b) {
        long arrived = 0, done = 0, t = 0, need = w * q;
        while (done < w) {
            t++;
            arrived = Math.min(need, arrived + b);
            done = Math.min(w, Math.min(done + f, arrived / q));
        }
        return t;
    }

    static long randomSchedule(long w, long q, long f, long b, Random r) {
        long arrived = 0, done = 0, t = 0, need = w * q;
        while (done < w) {
            t++;
            long move = r.nextInt(3) == 0 ? r.nextInt((int) b + 1) : b;
            arrived = Math.min(need, arrived + move);
            long can = Math.min(done + f, arrived / q);
            long run = r.nextInt(3) == 0 ? done + r.nextInt((int) (can - done) + 1) : can;
            done = Math.min(w, run);
            if (t > 100000) {
                break;
            }
        }
        return t;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        Random r = new Random(12345L);
        int brokenWrong = 0, serialMore = 0;
        for (long f = 1; f <= 6; f++) {
            for (long b = 1; b <= 6; b++) {
                for (long q = 1; q <= 6; q++) {
                    for (long w = 1; w <= 40; w++) {
                        long bytes = w * q;
                        long floor = DataMovement.dataMovement(w, bytes, f, b);
                        ok(greedy(w, q, f, b) == floor, "greedy took " + greedy(w, q, f, b) + " ticks, floor " + floor
                                + " for F=" + f + " B=" + b + " q=" + q + " W=" + w);
                        for (int k = 0; k < 200; k++) {
                            long t = randomSchedule(w, q, f, b, r);
                            if (t < floor) {
                                ok(false, "a schedule beat the floor: " + t + " < " + floor);
                            }
                        }
                        checks++;
                        long cw = (w + f - 1) / f, cq = (bytes + b - 1) / b;
                        long serial = cw + cq;
                        ok(serial == cw + cq && serial > floor, "load-then-compute was not slower than the floor");
                        if (serial > floor) {
                            serialMore++;
                        }
                        if (cw != floor) {
                            brokenWrong++;
                        }
                        if (w % f == 0 && bytes % b == 0) {
                            boolean byIntensity = DataMovement.intensity(w, bytes) < DataMovement.ridge(f, b);
                            ok(byIntensity == DataMovement.memoryBound(w, bytes, f, b), "memoryBound and intensity disagree");
                        }
                    }
                }
            }
        }
        ok(brokenWrong > 0, "the model that ignores memory was never wrong, so the check could not fail");

        // the two kernels on the page, on a hypothetical machine of 8 operations and 16 bytes a tick
        long n = 1000;
        long dotW = 2 * n, dotQ = 16 * n;
        long m = 100;
        long mmW = 2 * m * m * m, mmQ = 24 * m * m;
        ok(DataMovement.dataMovement(dotW, dotQ, 8, 16) == 1000, "dot-product floor");
        ok(DataMovement.memoryBound(dotW, dotQ, 8, 16), "dot product should be memory-bound");
        ok(DataMovement.dataMovement(mmW, mmQ, 8, 16) == 250000, "matrix-product floor");
        ok(!DataMovement.memoryBound(mmW, mmQ, 8, 16), "matrix product should be compute-bound");

        System.out.println("OK A-data-movement checks=" + checks);
        if (show) {
            System.out.println("ridge of the 8-op, 16-byte machine = " + DataMovement.ridge(8, 16) + " operations per byte");
            System.out.println("dot product n=1000: W=" + dotW + " Q=" + dotQ + " intensity=" + DataMovement.intensity(dotW, dotQ)
                    + " compute ticks=" + (dotW / 8) + " memory ticks=" + (dotQ / 16) + " floor=" + DataMovement.dataMovement(dotW, dotQ, 8, 16));
            System.out.println("matrix product n=100: W=" + mmW + " Q=" + mmQ + " intensity=" + DataMovement.intensity(mmW, mmQ)
                    + " compute ticks=" + (mmW / 8) + " memory ticks=" + (mmQ / 16) + " floor=" + DataMovement.dataMovement(mmW, mmQ, 8, 16));
            System.out.println("cases where load-then-compute is slower: " + serialMore + "; where ignoring memory is wrong: " + brokenWrong);
        }
    }
}
