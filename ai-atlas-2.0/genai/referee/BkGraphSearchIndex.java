// V1 · 2026-12-23 15:35 CST
import atlas.GraphSearchIndex;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

// Model: the walk kept as an ordered set cut to w entries; a plain greedy climb for w = 1.
// Opened points are counted as reads of a link list.
// 1. Links are both ways and hold each point's m nearest. 2. Walk equals the model, same opened count.
// 3. w = 1, k = 1: the answer has no better neighbour. 4. w = N on a connected graph: exact search.
// 5. Page: ring of 1000, 251 points opened (250 hops); two bunches, answered from the first.
// Left out: the logarithmic growth of layered graphs, and this class has no layers.
public class BkGraphSearchIndex {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-graph-search-index " + what);
            System.exit(1);
        }
        checks++;
    }

    static class Counted extends AbstractList<TreeSet<Integer>> {
        final List<TreeSet<Integer>> in;
        int reads = 0;

        Counted(List<TreeSet<Integer>> in) {
            this.in = in;
        }

        public TreeSet<Integer> get(int i) {
            reads++;
            return in.get(i);
        }

        public int size() {
            return in.size();
        }
    }

    static double dot(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += a[c] * b[c];
        }
        return s;
    }

    static List<Integer> ranked(double[][] v, double[] q) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < v.length; i++) {
            out.add(i);
        }
        out.sort((a, b) -> dot(q, v[a]) != dot(q, v[b]) ? Double.compare(dot(q, v[b]), dot(q, v[a])) : a - b);
        return out;
    }

    static int opened;

    static int[] model(double[][] v, List<TreeSet<Integer>> links, double[] q, int k, int w, int entry) {
        TreeSet<Integer> kept = new TreeSet<>(
                (a, b) -> dot(q, v[a]) != dot(q, v[b]) ? Double.compare(dot(q, v[b]), dot(q, v[a])) : a - b);
        TreeSet<Integer> seen = new TreeSet<>(), done = new TreeSet<>();
        kept.add(entry);
        seen.add(entry);
        for (boolean more = true; more;) {
            more = false;
            for (int i : kept) {
                if (!done.contains(i)) {
                    done.add(i);
                    for (int j : links.get(i)) {
                        if (seen.add(j)) {
                            kept.add(j);
                        }
                    }
                    while (kept.size() > Math.max(w, k)) {
                        kept.pollLast();
                    }
                    more = true;
                    break;
                }
            }
        }
        opened = done.size();
        return kept.stream().limit(k).mapToInt(Integer::intValue).toArray();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int connected = 0, short1 = 0;
        for (int t = 0; t < 600; t++) {
            int n = 3 + r.nextInt(30), d = 2 + r.nextInt(3), m = 1 + r.nextInt(Math.min(4, n - 1));
            double[][] v = new double[n][d];
            for (double[] row : v) {
                for (int c = 0; c < d; c++) {
                    row[c] = r.nextGaussian();
                }
            }
            double[] q = new double[d];
            for (int c = 0; c < d; c++) {
                q[c] = r.nextGaussian();
            }
            List<TreeSet<Integer>> links = GraphSearchIndex.links(v, m);
            for (int i = 0; i < n; i++) {
                int near = 0;
                for (int j : ranked(v, v[i])) {
                    if (j != i && near < m) {
                        check(links.get(i).contains(j), "nearest linked");
                        near++;
                    }
                }
                for (int j : links.get(i)) {
                    check(j != i && links.get(j).contains(i), "both ways");
                }
            }
            int k = 1 + r.nextInt(3), w = k + r.nextInt(4), entry = r.nextInt(n);
            Counted c = new Counted(links);
            check(Arrays.equals(GraphSearchIndex.graphSearchIndex(v, c, q, k, w, entry),
                    model(v, links, q, k, w, entry)), "walk");
            check(c.reads == opened, "points opened");
            int got = GraphSearchIndex.graphSearchIndex(v, links, q, 1, 1, entry)[0];
            for (int j : links.get(got)) {
                check(dot(q, v[j]) <= dot(q, v[got]), "greedy stops with no better neighbour");
            }
            short1 += got == ranked(v, q).get(0) ? 0 : 1;
            TreeSet<Integer> reach = new TreeSet<>(List.of(entry));
            for (int round = 0; round < n; round++) {
                for (int i : new ArrayList<>(reach)) {
                    reach.addAll(links.get(i));
                }
            }
            if (reach.size() == n) {
                connected++;
                int[] all = GraphSearchIndex.graphSearchIndex(v, links, q, k, n, entry);
                for (int a = 0; a < all.length; a++) {
                    check(all[a] == ranked(v, q).get(a), "full width is exact");
                }
            }
        }
        check(connected > 0, "some graphs are connected");
        check(short1 > 0, "a greedy climb must miss somewhere");
        double[][] ring = new double[1000][];
        for (int i = 0; i < 1000; i++) {
            ring[i] = new double[] {Math.cos(2 * Math.PI * i / 1000), Math.sin(2 * Math.PI * i / 1000)};
        }
        List<TreeSet<Integer>> links = GraphSearchIndex.links(ring, 4);
        for (int i = 0; i < 1000; i++) {
            check(links.get(i).equals(new TreeSet<>(List.of((i + 1) % 1000, (i + 2) % 1000, (i + 998) % 1000,
                    (i + 999) % 1000))), "two on each side");
        }
        Counted c = new Counted(links);
        check(GraphSearchIndex.graphSearchIndex(ring, c, ring[500], 1, 1, 0)[0] == 500, "ring answer");
        check(c.reads == 251, "page hops");
        double[][] bunch = {{1, 0}, {0.99, 0.1}, {0.99, -0.1}, {0, 1}, {0.1, 0.99}, {-0.1, 0.99}};
        List<TreeSet<Integer>> two = GraphSearchIndex.links(bunch, 2);
        for (int i = 0; i < 6; i++) {
            for (int j : two.get(i)) {
                check(i / 3 == j / 3, "no link between bunches");
            }
        }
        check(GraphSearchIndex.graphSearchIndex(bunch, two, bunch[3], 1, 6, 0)[0] < 3, "answered from the first");
        System.out.println("OK B-graph-search-index checks=" + checks);
        if (args.length > 0) {
            System.out.println("hops " + (c.reads - 1) + " greedy misses " + short1 + " connected " + connected);
        }
    }
}
