// V1 · 2026-12-21 18:45 CST
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Referee for D03, no shared clock.
 * Model: four processes whose local clocks are offset and drift, doing local steps and passing messages with seeded delays.
 * Cause and effect is found by walking the graph of process order and message edges, not from any clock.
 */
public class D03Clocks {
    static final int P = 4;
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D03 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261221L);
        long wrongByWallClock = 0;
        long concurrentPairsOrderedByLamport = 0;
        for (int run = 0; run < 300; run++) {
            double[] offset = new double[P], rate = new double[P];
            for (int i = 0; i < P; i++) { offset[i] = (rnd.nextDouble() - 0.5) * 100; rate[i] = 1 + (rnd.nextDouble() - 0.5) * 2e-4; }
            List<int[]> edges = new ArrayList<>();      // {from event, to event}
            List<Double> stamp = new ArrayList<>();      // local wall-clock reading at each event
            List<Integer> lamport = new ArrayList<>();
            List<int[]> vector = new ArrayList<>();
            int[] lastEvent = new int[P];
            java.util.Arrays.fill(lastEvent, -1);
            int[] lam = new int[P];
            int[][] vec = new int[P][P];
            List<double[]> inFlight = new ArrayList<>(); // {deliver at real time, to, send event, lamport, vector index}
            List<int[]> sentVectors = new ArrayList<>();
            double now = 0;
            int events = 80 + rnd.nextInt(80);
            for (int e = 0; e < events; e++) {
                now += rnd.nextDouble() * 5;
                int proc;
                int receiveOf = -1;
                for (int k = 0; k < inFlight.size(); k++) if (inFlight.get(k)[0] <= now) { receiveOf = k; break; }
                double[] msg = null;
                if (receiveOf >= 0 && rnd.nextBoolean()) { msg = inFlight.remove(receiveOf); proc = (int) msg[1]; }
                else proc = rnd.nextInt(P);
                int id = stamp.size();
                if (lastEvent[proc] >= 0) edges.add(new int[] {lastEvent[proc], id});
                lastEvent[proc] = id;
                lam[proc]++;
                vec[proc][proc]++;
                if (msg != null) {
                    edges.add(new int[] {(int) msg[2], id});
                    lam[proc] = Math.max(lam[proc], (int) msg[3] + 1);
                    int[] sv = sentVectors.get((int) msg[4]);
                    for (int i = 0; i < P; i++) vec[proc][i] = Math.max(vec[proc][i], sv[i]);
                }
                stamp.add(offset[proc] + rate[proc] * now);
                lamport.add(lam[proc]);
                vector.add(vec[proc].clone());
                if (msg == null && rnd.nextInt(3) == 0) {                   // this step also sends a message
                    int to = (proc + 1 + rnd.nextInt(P - 1)) % P;
                    sentVectors.add(vec[proc].clone());
                    inFlight.add(new double[] {now + 1 + rnd.nextDouble() * 20, to, id, lam[proc], sentVectors.size() - 1});
                }
            }
            int m = stamp.size();
            boolean[][] before = new boolean[m][m];      // before[a][b]: a could have influenced b
            List<List<Integer>> out = new ArrayList<>();
            for (int i = 0; i < m; i++) out.add(new ArrayList<>());
            for (int[] e : edges) out.get(e[0]).add(e[1]);
            for (int a = 0; a < m; a++) {
                java.util.ArrayDeque<Integer> stack = new java.util.ArrayDeque<>(out.get(a));
                while (!stack.isEmpty()) {
                    int b = stack.pop();
                    if (before[a][b]) continue;
                    before[a][b] = true;
                    stack.addAll(out.get(b));
                }
            }
            for (int a = 0; a < m; a++) for (int b = 0; b < m; b++) {
                if (a == b) continue;
                boolean vLess = true, vStrict = false;
                for (int i = 0; i < P; i++) {
                    if (vector.get(a)[i] > vector.get(b)[i]) vLess = false;
                    if (vector.get(a)[i] < vector.get(b)[i]) vStrict = true;
                }
                check((vLess && vStrict) == before[a][b], "run " + run + " vector clocks disagree with cause and effect for " + a + "," + b);
                if (before[a][b]) {
                    check(lamport.get(a) < lamport.get(b), "run " + run + " a logical clock put a cause after its effect");
                    if (stamp.get(a) >= stamp.get(b)) wrongByWallClock++;
                } else if (!before[b][a] && lamport.get(a) < lamport.get(b)) {
                    concurrentPairsOrderedByLamport++;
                }
            }
        }
        check(wrongByWallClock > 0, "wall clocks never ordered a cause after its effect");
        check(concurrentPairsOrderedByLamport > 0, "no unrelated pair got a Lamport order");
        System.out.println("OK D03 checks=" + checks);
    }
}
