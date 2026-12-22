// V1 · 2026-12-21 18:45 CST
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Referee for Q02, distance costs time.
 * Model: nodes placed on a plane in kilometres, joined in a line by fibre links at least as long as the straight distance;
 * a train of packets goes store and forward through an event simulation, with a fixed delay per link and processing per node.
 */
public class Q02Distance {
    static final double US_PER_KM = 5.0;     // 200 km per millisecond in fibre is 5 microseconds per km
    static final double EPS = 1e-6;
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL Q02 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261221L);
        for (int trial = 0; trial < 3000; trial++) {
            int k = 2 + rnd.nextInt(8);                         // nodes 0..k-1, links 0..k-2
            double[] x = new double[k], y = new double[k];
            for (int i = 0; i < k; i++) { x[i] = rnd.nextDouble() * 5000; y[i] = rnd.nextDouble() * 5000; }
            double[] prop = new double[k - 1], trans = new double[k - 1], proc = new double[k];
            for (int i = 0; i < k - 1; i++) {
                double straight = Math.hypot(x[i + 1] - x[i], y[i + 1] - y[i]);
                double cable = straight * (1 + rnd.nextDouble() * 0.6);   // real routes are longer than the straight line
                prop[i] = cable * US_PER_KM;
                trans[i] = 1 + rnd.nextInt(50);
            }
            for (int i = 0; i < k; i++) proc[i] = rnd.nextInt(31);
            int packets = 1 + rnd.nextInt(6);

            // event simulation: an event is "packet p is fully received at node i at time t"
            PriorityQueue<double[]> q = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
            for (int p = 0; p < packets; p++) q.add(new double[] {0, p, 0});
            double[] linkFree = new double[k - 1];
            double[] arrival = new double[packets];
            while (!q.isEmpty()) {
                double[] e = q.poll();
                double t = e[0];
                int p = (int) e[1], i = (int) e[2];
                double ready = t + proc[i];
                if (i == k - 1) { arrival[p] = ready; continue; }
                double start = Math.max(ready, linkFree[i]);
                linkFree[i] = start + trans[i];
                q.add(new double[] {start + trans[i] + prop[i], p, i + 1});
            }

            double sum = 0;
            for (double v : proc) sum += v;
            for (int i = 0; i < k - 1; i++) sum += trans[i] + prop[i];
            check(Math.abs(arrival[0] - sum) < EPS, "trial " + trial + " first packet " + arrival[0] + " vs sum of delays " + sum);

            double direct = Math.hypot(x[k - 1] - x[0], y[k - 1] - y[0]);   // D km, straight from end to end
            double floor = direct * US_PER_KM;
            for (int p = 0; p < packets; p++) {
                check(arrival[p] + EPS >= floor, "trial " + trial + " packet " + p + " beat distance over speed");
                if (p > 0) check(arrival[p] >= arrival[p - 1] - EPS, "trial " + trial + " packets overtook each other");
            }
            // a round trip back along the same path is at least D / 100 milliseconds, that is 10 microseconds per km
            check(2 * arrival[0] + EPS >= direct * 10.0, "trial " + trial + " round trip beat D/100 ms");
        }
        System.out.println("OK Q02 checks=" + checks);
    }
}
