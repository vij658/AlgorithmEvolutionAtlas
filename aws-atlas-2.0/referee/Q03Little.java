// V1 · 2026-12-21 18:17 CST
import java.util.Random;

/**
 * Referee for Q03, Little's law.
 * For a run that starts and ends empty, the area under the number-in-system curve equals the sum of the times the
 * items spent inside, whatever the service order. Dividing both by the length of the run gives L = lambda * W.
 * We compute the two sides by different routes with integer arithmetic on seeded random traces, for two disciplines.
 */
public class Q03Little {
    /** One server, integer times. Returns {arrival, departure} per item. lifo picks the latest arrival among those waiting. */
    static int[][] run(int[] arr, int[] svc, boolean lifo) {
        int n = arr.length;
        int[][] out = new int[n][2];
        boolean[] done = new boolean[n];
        int t = 0, served = 0;
        while (served < n) {
            int pick = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && arr[i] <= t) {
                    if (pick < 0 || lifo) pick = i;     // arrivals are sorted: first eligible is FIFO, last eligible is LIFO
                }
            }
            if (pick < 0) {                              // idle until the next arrival
                int next = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) if (!done[i]) next = Math.min(next, arr[i]);
                t = next;
                continue;
            }
            t += svc[pick];
            out[pick][0] = arr[pick];
            out[pick][1] = t;
            done[pick] = true;
            served++;
        }
        return out;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261221L);
        long checks = 0;
        for (int trace = 0; trace < 3000; trace++) {
            int n = 1 + rnd.nextInt(40);
            int[] arr = new int[n], svc = new int[n];
            int clock = 0;
            for (int i = 0; i < n; i++) {
                clock += rnd.nextInt(6);
                arr[i] = clock;
                svc[i] = 1 + rnd.nextInt(6);
            }
            for (int lifo = 0; lifo < 2; lifo++) {
                int[][] r = run(arr, svc, lifo == 1);
                int end = 0;
                long sumTimeInside = 0;
                for (int[] x : r) { end = Math.max(end, x[1]); sumTimeInside += x[1] - x[0]; }
                long area = 0;                           // sum over each unit of time of the number inside
                for (int u = 0; u < end; u++) {
                    for (int[] x : r) if (x[0] <= u && u < x[1]) area++;
                }
                if (area != sumTimeInside) {
                    System.out.println("FAIL Q03 trace " + trace + " lifo=" + lifo + " area=" + area + " sum=" + sumTimeInside);
                    System.exit(1);
                }
                // the same statement as L = lambda * W, cross-multiplied so that it stays in integers:
                // (area / end) * end == (n / end) * (sumTimeInside / n) * end
                if (area * (long) n != (long) n * sumTimeInside) {
                    System.out.println("FAIL Q03 cross-multiplied form, trace " + trace);
                    System.exit(1);
                }
                checks += 2;
            }
        }
        System.out.println("OK Q03 checks=" + checks);
    }
}
