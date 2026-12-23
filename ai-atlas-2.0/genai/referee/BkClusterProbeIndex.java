// V1 · 2026-12-23 15:34 CST
import atlas.ClusterProbeIndex;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: its own k-means steps and, for a search, every vector marked in or out by the rank of its
// nearest centre, then the best taken one at a time.
// 1. Centres after training agree within 64 n eps. 2. Lists hold each id once, under its nearest centre.
// 3. Probed search equals the model; probing all lists is exact search; some one-probe answer is not.
// 4. c + p N / c is smallest at c = sqrt(p N) (all integer c). 5. Page: 11,000 scores; the miss at 40.5 deg.
// Left out: how even the lists of real data are.
public class BkClusterProbeIndex {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-cluster-probe-index " + what);
            System.exit(1);
        }
        checks++;
    }

    static double d2(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += Math.pow(a[c] - b[c], 2);
        }
        return s;
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += a[c] * b[c];
        }
        return s;
    }

    static int home(double[][] c, double[] x) {
        int best = 0;
        for (int j = c.length - 1; j >= 0; j--) {
            best = d2(x, c[j]) <= d2(x, c[best]) ? j : best;
        }
        return best;
    }

    static int[] model(double[][] v, double[][] c, double[] q, int k, int probes) {
        List<Integer> in = new ArrayList<>();
        for (int i = 0; i < v.length; i++) {
            int h = home(c, v[i]), rank = 0;
            for (int j = 0; j < c.length; j++) {
                rank += d2(q, c[j]) < d2(q, c[h]) || d2(q, c[j]) == d2(q, c[h]) && j < h ? 1 : 0;
            }
            if (rank < probes) {
                in.add(i);
            }
        }
        int[] out = new int[Math.min(k, in.size())];
        for (int r = 0; r < out.length; r++) {
            int best = 0;
            for (int a = 1; a < in.size(); a++) {
                best = dot(q, v[in.get(a)]) > dot(q, v[in.get(best)]) ? a : best;
            }
            out[r] = in.remove(best);
        }
        return out;
    }

    static double[] at(double degrees) {
        return new double[] {Math.cos(Math.toRadians(degrees)), Math.sin(Math.toRadians(degrees))};
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int missed = 0;
        for (int t = 0; t < 300; t++) {
            int n = 4 + r.nextInt(40), d = 2 + r.nextInt(3), k = 1 + r.nextInt(3), count = 1 + r.nextInt(4);
            int rounds = r.nextInt(5);
            double[][] v = new double[n][d];
            for (double[] row : v) {
                for (int a = 0; a < d; a++) {
                    row[a] = r.nextGaussian();
                }
            }
            double[][] c = new double[count][];
            for (int j = 0; j < count; j++) {
                c[j] = v[j * n / count].clone();
            }
            for (int round = 0; round < rounds; round++) {
                int[] where = new int[n];
                for (int i = 0; i < n; i++) {
                    where[i] = home(c, v[i]);
                }
                for (int j = 0; j < count; j++) {
                    double[] sum = new double[d];
                    int members = 0;
                    for (int i = 0; i < n; i++) {
                        if (where[i] == j) {
                            members++;
                            for (int a = 0; a < d; a++) {
                                sum[a] += v[i][a];
                            }
                        }
                    }
                    for (int a = 0; members > 0 && a < d; a++) {
                        c[j][a] = sum[a] / members;
                    }
                }
            }
            double[][] got = ClusterProbeIndex.train(v, count, rounds);
            for (int j = 0; j < count; j++) {
                for (int a = 0; a < d; a++) {
                    check(Math.abs(got[j][a] - c[j][a]) <= 64 * n * Math.ulp(1.0), "k-means");
                }
            }
            List<List<Integer>> lists = ClusterProbeIndex.lists(v, got);
            int[] seen = new int[n];
            for (int j = 0; j < count; j++) {
                for (int i : lists.get(j)) {
                    seen[i]++;
                    check(home(got, v[i]) == j, "nearest centre");
                }
            }
            for (int s : seen) {
                check(s == 1, "each id once");
            }
            double[] q = new double[d];
            for (int a = 0; a < d; a++) {
                q[a] = r.nextGaussian();
            }
            for (int probes = 1; probes <= count; probes++) {
                check(Arrays.equals(ClusterProbeIndex.clusterProbeIndex(v, got, lists, q, k, probes),
                        model(v, got, q, k, probes)), "search");
            }
            int[] exact = model(v, got, q, k, count);
            missed += Arrays.equals(ClusterProbeIndex.clusterProbeIndex(v, got, lists, q, k, 1), exact) ? 0 : 1;
        }
        check(missed > 0, "one probe must miss somewhere");
        long[][] sizes = {{1, 10000}, {10, 100000}, {10, 1000000}, {40, 250000}};
        for (long[] s : sizes) {
            long probes = s[0], total = s[1], best = 1;
            for (long c = 2; c <= total; c++) {
                best = c + (double) probes * total / c < best + (double) probes * total / best ? c : best;
            }
            check(Math.abs(best - Math.sqrt((double) probes * total)) <= 1, "best number of centres");
        }
        int scores = 1000;
        for (int p = 0; p < 10; p++) {
            scores += 1_000_000 / 1000;
        }
        check(scores == 11000, "page scores");
        double[][] centres = {at(10), at(70)};
        double[][] v = {at(0), at(38), at(44), at(90)};
        double[] q = at(40.5);
        List<List<Integer>> lists = ClusterProbeIndex.lists(v, centres);
        check(lists.equals(List.of(List.of(0, 1), List.of(2, 3))), "page lists");
        check(model(v, centres, q, 1, 2)[0] == 1, "page true nearest is 38");
        check(ClusterProbeIndex.clusterProbeIndex(v, centres, lists, q, 1, 1)[0] == 2, "page one probe gives 44");
        check(ClusterProbeIndex.clusterProbeIndex(v, centres, lists, q, 1, 2)[0] == 1, "page two probes find 38");
        System.out.println("OK B-cluster-probe-index checks=" + checks);
        if (args.length > 0) {
            System.out.println(scores + " scores, one-probe misses " + missed + " of 300");
        }
    }
}
