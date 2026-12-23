// V1 · 2026-12-23 15:17 CST
import atlas.BeamSearch;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

// Model: every text of each length is listed with its probability as a plain product (no logs); a text survives
// step s if its prefix survived step s-1 and fewer than w survivors' extensions have a larger product.
// A row is drawn for every history, so two different texts never tie by having the same factors.
// 1. 600 seeded models, V = 3 or 4, 4 steps, w = 1..5 and V^4: the class returns the model's best survivor.
// 2. w = 1 is the walk along the largest entry of each row; w = V^4 is the best of all texts.
// 3. The best of all texts is returned whenever every one of its prefixes is in the top w; never when one is not.
// 4. All texts have the asked length; the model is called at most w times per step.
// 5. Cases exist where w = 2 drops greedy's path. Page numbers: 0.33 for greedy, 0.36 for a beam of 2.
public class BkBeamSearch {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-beam-search " + what);
            System.exit(1);
        }
        checks++;
    }

    static double prob(double[][] m, int[] s) {
        double p = 1;
        int row = 0; // the history read so far, as a number: children of h are h*V+1 .. h*V+V
        for (int t : s) {
            p *= m[row][t];
            row = row * m[0].length + t + 1;
        }
        return p;
    }

    static int at(double[][] m, int[] s) {
        int row = 0;
        for (int t : s) {
            row = row * m[0].length + t + 1;
        }
        return row;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int dropped = 0;
        int lost = 0;
        for (int run = 0; run < 600; run++) {
            int v = 3 + run % 2;
            double[][] m = new double[1 + v + v * v + v * v * v][v]; // one row per history of 0 to 3 tokens
            for (double[] row : m) {
                double sum = 0;
                for (int t = 0; t < v; t++) {
                    row[t] = 0.01 + r.nextDouble();
                    sum += row[t];
                }
                for (int t = 0; t < v; t++) {
                    row[t] /= sum;
                }
            }
            List<List<int[]>> all = new ArrayList<>();
            all.add(List.of(new int[0]));
            for (int s = 1; s <= 4; s++) {
                List<int[]> next = new ArrayList<>();
                for (int[] a : all.get(s - 1)) {
                    for (int t = 0; t < v; t++) {
                        int[] b = Arrays.copyOf(a, s);
                        b[s - 1] = t;
                        next.add(b);
                    }
                }
                all.add(next);
            }
            Comparator<int[]> bySize = Comparator.comparingDouble((int[] a) -> -prob(m, a));
            int[] best = all.get(4).stream().min(bySize).get();
            int[] greedy = new int[4];
            for (int s = 0, row = 0; s < 4; s++) {
                for (int t = 1; t < v; t++) {
                    greedy[s] = m[row][t] > m[row][greedy[s]] ? t : greedy[s];
                }
                row = row * v + greedy[s] + 1;
            }
            int full = (int) Math.pow(v, 4);
            for (int w : new int[] {1, 2, 3, 4, 5, full}) {
                List<int[]> kept = List.of(new int[0]);
                boolean prefixes = true;
                boolean greedyIn = true;
                for (int s = 1; s <= 4; s++) {
                    List<int[]> ext = new ArrayList<>();
                    for (int[] a : all.get(s)) {
                        for (int[] k : kept) {
                            if (Arrays.equals(k, Arrays.copyOf(a, s - 1))) {
                                ext.add(a);
                            }
                        }
                    }
                    ext.sort(bySize);
                    kept = ext.subList(0, Math.min(w, ext.size()));
                    int[] bp = Arrays.copyOf(best, s);
                    int[] gp = Arrays.copyOf(greedy, s);
                    prefixes &= kept.stream().anyMatch(k -> Arrays.equals(k, bp));
                    greedyIn &= kept.stream().anyMatch(k -> Arrays.equals(k, gp));
                }
                int[] calls = new int[4];
                Function<int[], double[]> model = s -> {
                    calls[s.length]++;
                    return m[at(m, s)];
                };
                int[] got = BeamSearch.beamSearch(model, new int[0], 4, w);
                check(Arrays.equals(got, kept.get(0)), "run " + run + " w " + w);
                check(got.length == 4 && Arrays.stream(calls).allMatch(c -> c <= w), "length and calls " + run);
                check(Arrays.equals(got, best) == prefixes, "prefix rule " + run + " w " + w);
                if (w == 1) {
                    check(Arrays.equals(got, greedy), "greedy " + run);
                }
                if (w == full) {
                    check(Arrays.equals(got, best), "full width " + run);
                }
                dropped += w == 2 && !greedyIn ? 1 : 0;
                lost += w == 2 && !prefixes ? 1 : 0;
            }
        }
        check(dropped > 0, "a beam of 2 never dropped greedy's path");
        check(lost > 0, "a beam of 2 never missed the best");
        double[][] page = {{0.6, 0.4}, {0.55, 0.45}, {0.9, 0.1}}; // start, after A, after B
        Function<int[], double[]> model = s -> page[at(page, s)];
        double one = prob(page, BeamSearch.beamSearch(model, new int[0], 2, 1));
        double two = prob(page, BeamSearch.beamSearch(model, new int[0], 2, 2));
        check(Math.abs(one - 0.33) < 1e-12 && Math.abs(two - 0.36) < 1e-12, "page " + one + " " + two);
        System.out.println("OK B-beam-search checks=" + checks);
        if (args.length > 0) {
            System.out.println("w=2 dropped greedy " + dropped + " missed best " + lost + " page " + one + " " + two);
        }
    }
}
