// V1 · 2026-12-23 15:45 CST
import atlas.Prompting;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

// Model: the prompt written turn by turn with a second encoder, dropping 0, 1, 2 ... oldest examples;
// the writing loop redone with its own inverse of the running total of p^(1/T).
// 1. Seeded instructions, examples and every max: the same prompt, or a refusal when none fits.
// 2. Seeded distributions and temperatures (0 included): the same answer, stop at end or limit.
// 3. Broken forms: dropping the newest example, or cutting from the front, gives something else.
// 4. The page numbers: 28 ids, 8 per pair, 20 at max 20, plain cut keeps ".5+5".
// Left out: the max bounds the prompt only; the class does not count the written answer in it.
public class BkPrompting {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-prompting " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Second encoder: ids as chars; always merge the lowest-numbered merge present. */
    static List<Integer> encode(List<int[]> merges, String text) {
        StringBuilder row = new StringBuilder();
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) {
            row.append((char) (b & 255));
        }
        String s = row.toString();
        int k = 0;
        while (k < merges.size()) {
            String pair = "" + (char) merges.get(k)[0] + (char) merges.get(k)[1];
            if (s.indexOf(pair) < 0) {
                k++;
            } else {
                s = s.replace(pair, String.valueOf((char) (256 + k)));
                k = 0;
            }
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            out.add((int) s.charAt(i));
        }
        return out;
    }

    static List<int[]> someMerges() {
        return Arrays.asList(new int[] {108, 111}, new int[] {256, 119}, new int[] {32, 257}, new int[] {258, 101});
    }

    static String word(Random r, String alphabet, int max) {
        StringBuilder s = new StringBuilder();
        for (int i = r.nextInt(max + 1); i > 0; i--) {
            s.append(alphabet.charAt(r.nextInt(alphabet.length())));
        }
        return s.toString();
    }

    static List<Integer> write(List<int[]> merges, String system, String[][] ex, int from, int to, String question) {
        int end = 256 + merges.size();
        List<Integer> ids = new ArrayList<>();
        turn(merges, ids, end + 1, system);
        for (int e = from; e < to; e++) {
            turn(merges, ids, end + 2, ex[e][0]);
            turn(merges, ids, end + 3, ex[e][1]);
        }
        turn(merges, ids, end + 2, question);
        ids.add(end + 3);
        return ids;
    }

    static void turn(List<int[]> merges, List<Integer> ids, int role, String text) {
        ids.add(role);
        ids.addAll(encode(merges, text));
        ids.add(256 + merges.size());
    }

    static boolean refuses(List<int[]> merges, String system, String[][] ex, String q, int max) {
        try {
            Prompting.prompt(merges, system, ex, q, max);
            return false;
        } catch (IllegalArgumentException no) {
            return true;
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 300; trial++) {
            List<int[]> merges = someMerges().subList(0, r.nextInt(5));
            String system = word(r, "low er", 8);
            String q = word(r, "low er", 8);
            String[][] ex = new String[r.nextInt(4)][];
            for (int e = 0; e < ex.length; e++) {
                ex[e] = new String[] {word(r, "low er", 8), word(r, "low er", 8)};
            }
            int most = write(merges, system, ex, 0, ex.length, q).size();
            for (int max = 0; max <= most + 1; max++) {
                List<Integer> want = null;
                for (int first = 0; first <= ex.length && want == null; first++) {
                    List<Integer> c = write(merges, system, ex, first, ex.length, q);
                    want = c.size() <= max ? c : null;
                }
                if (want == null) {
                    check(refuses(merges, system, ex, q, max), "should refuse at " + max);
                } else {
                    check(Prompting.prompt(merges, system, ex, q, max).equals(want), "prompt at " + max);
                }
            }
        }
        List<int[]> none = new ArrayList<>();
        int end = 256;
        for (int trial = 0; trial < 2000; trial++) {
            double t = trial % 4 == 0 ? 0 : 0.25 + 2 * r.nextDouble();
            int limit = r.nextInt(8);
            int endAfter = r.nextInt(8);
            double[][] dist = new double[10][end + 1];
            for (double[] p : dist) {
                double sum = 0;
                for (int i = 0; i < 4; i++) {
                    sum += p[97 + i] = 0.05 + r.nextDouble();
                }
                for (int i = 0; i < 4; i++) {
                    p[97 + i] /= sum;
                }
            }
            double[] u = new double[10];
            for (int i = 0; i < u.length; i++) {
                u[i] = r.nextDouble();
            }
            List<Integer> prompt = Arrays.asList(257, 1, 256, 259);
            List<Integer> want = new ArrayList<>();
            while (want.size() < limit && want.size() != endAfter) {
                double[] p = dist[want.size()];
                int pick = 97;
                if (t == 0) {
                    for (int i = 98; i < 101; i++) {
                        pick = p[i] > p[pick] ? i : pick;
                    }
                } else {
                    double total = 0;
                    for (int i = 97; i < 101; i++) {
                        total += Math.pow(p[i], 1 / t);
                    }
                    double sum = Math.pow(p[97], 1 / t) / total;
                    while (u[want.size()] >= sum && pick < 100) {
                        sum += Math.pow(p[++pick], 1 / t) / total;
                    }
                }
                want.add(pick);
            }
            int[] drawn = {0};
            boolean[] seen = {true};
            Function<List<Integer>, double[]> next = ids -> {
                int k = ids.size() - prompt.size();
                seen[0] &= ids.subList(0, prompt.size()).equals(prompt) && ids.subList(prompt.size(), ids.size()).equals(want.subList(0, k));
                if (k == endAfter) {
                    double[] stop = new double[end + 1];
                    stop[end] = 1;
                    return stop;
                }
                return dist[k];
            };
            List<Integer> got = Prompting.prompting(none, prompt, next, t, () -> u[Math.min(9, drawn[0]++)], limit);
            check(got.equals(want), "answer " + got + " want " + want);
            check(seen[0], "model was not fed prompt plus answer");
        }
        String[][] ex = {{"2+2", "4"}, {"3+3", "6"}};
        List<Integer> full = Prompting.prompt(none, "Add.", ex, "5+5", 1000);
        List<Integer> cut = Prompting.prompt(none, "Add.", ex, "5+5", 20);
        check(full.size() == 28, "28 ids, got " + full.size());
        check(write(none, "Add.", ex, 0, 1, "5+5").size() == 20 && write(none, "Add.", ex, 0, 0, "5+5").size() == 12, "8 per pair");
        check(cut.size() == 20 && cut.equals(write(none, "Add.", ex, 1, 2, "5+5")), "oldest dropped");
        check(!cut.equals(write(none, "Add.", ex, 0, 1, "5+5")), "dropping the newest should differ");
        check(refuses(none, "Add.", ex, "5+5", 11) && !refuses(none, "Add.", ex, "5+5", 12), "smallest window is 12");
        check(Prompting.plainCut(none, "Add.", "5+5", 4).equals(Arrays.asList(46, 53, 43, 53)), "plain cut");
        System.out.println("OK B-prompting checks=" + checks);
        if (args.length > 0) {
            System.out.println("full " + full + " cut " + cut);
        }
    }
}
