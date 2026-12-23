// V1 · 2026-12-23 15:36 CST
import atlas.KvCache;
import atlas.SpeculativeDecoding;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

// Model: two made-up models over 3 tokens whose chances, in tenths, depend on the whole text so far. A draft has
// chance q; a draft is kept or refused with chance min(1, p/q), each counted over 2520 equal slots of u.
// 1. One draft: kept in exactly that share of slots; refusals draw max(0, p - q) renormalised.
// 2. Every draft string and accept pattern, 1 to 3 drafts, passes repeated: the first 4 tokens have the large
// model's chance. 3. outputDistribution is p. 4. tokensPerPass is the mean over accept patterns.
// 5. rollBack cuts refused rows. 6. Page numbers. Left out: running time.
public class BkSpeculativeDecoding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-speculative-decoding " + what);
            System.exit(1);
        }
        checks++;
    }


    static final int SLOTS = 2520, V = 3, L = 4;
    static final Map<String, int[]> P = new HashMap<>(), Q = new HashMap<>();
    static Random r = new Random(12345L);

    static int[] tenths(Map<String, int[]> m, String text) {
        return m.computeIfAbsent(text, t -> {
            int[] w = new int[V];
            for (int i = 0; i < 10; i++) {
                w[r.nextInt(V)]++;
            }
            return w;
        });
    }

    static double[] probs(int[] w) {
        return new double[] {w[0] / 10.0, w[1] / 10.0, w[2] / 10.0};
    }

    static final Map<String, Map<String, Double>> DONE = new HashMap<>();

    /** The chance of each L-token text reached from text by passes of g drafts; kept, as it depends on text only. */
    static Map<String, Double> passes(String text, int g) {
        Map<String, Double> out = DONE.get(text);
        if (out != null) {
            return out;
        }
        out = new HashMap<>();
        DONE.put(text, out);
        if (text.length() >= L) {
            out.put(text.substring(0, L), 1.0);
            return out;
        }
        for (int code = 0; code < (int) Math.pow(V, g); code++) {
            int[] drafts = new int[g];
            double[][] p = new double[g + 1][], q = new double[g][];
            String at = text;
            double chance = 1;
            for (int i = 0, c = code; i < g; i++, c /= V) {
                drafts[i] = c % V;
                p[i] = probs(tenths(P, at));
                q[i] = probs(tenths(Q, at));
                chance *= q[i][drafts[i]];
                at += drafts[i];
            }
            p[g] = probs(tenths(P, at));
            if (chance == 0) {
                continue;
            }
            // pattern: the first refused draft is number stop (stop = g: none refused)
            String kept = text;
            double sofar = chance;
            for (int stop = 0; stop <= g; stop++) {
                double share = sofar;
                double[] u = new double[g + 1];
                if (stop < g) {
                    double keep = Math.min(1, p[stop][drafts[stop]] / q[stop][drafts[stop]]);
                    share *= 1 - keep;
                    u[stop] = 1 - 1e-9;
                    sofar *= keep;
                }
                if (share > 0) {
                    int[] count = new int[V];
                    for (int slot = 0; slot < SLOTS; slot++) {
                        u[g] = (slot + 0.5) / SLOTS;
                        int[] got = SpeculativeDecoding.speculativeDecoding(p, q, drafts, u);
                        if (got.length != Math.min(stop, g) + 1) {
                            check(false, "length " + got.length + " at " + stop);
                        }
                        for (int i = 0; i < stop; i++) {
                            if (got[i] != drafts[i]) {
                                check(false, "kept draft changed");
                            }
                        }
                        count[got[got.length - 1]]++;
                    }
                    check(true, "pass");
                    for (int x = 0; x < V; x++) {
                        if (count[x] > 0) {
                            for (Map.Entry<String, Double> e : passes(kept + x, g).entrySet()) {
                                out.merge(e.getKey(), share * count[x] / SLOTS * e.getValue(), Double::sum);
                            }
                        }
                    }
                }
                if (stop < g) {
                    kept += drafts[stop];
                }
            }
        }
        return out;
    }

    public static void main(String[] args) {
        // one draft: the share of slots that keep it, and what comes out otherwise
        for (int a = 0; a <= 10; a++) {
            for (int b = 0; a + b <= 10; b++) {
                for (int c = 1; c <= 10; c++) {
                    for (int d = 0; c + d <= 10; d++) {
                        int[] pw = {a, b, 10 - a - b}, qw = {c, d, 10 - c - d};
                        double[][] p = {probs(pw), probs(pw)}, q = {probs(qw)};
                        int kept = 0;
                        for (int slot = 0; slot < SLOTS; slot++) {
                            int[] got = SpeculativeDecoding.speculativeDecoding(p, q, new int[] {0},
                                    new double[] {(slot + 0.5) / SLOTS, 0.5});
                            kept += got.length == 2 ? 1 : 0;
                        }
                        check(kept == SLOTS / c * Math.min(a, c), "keep share " + a + " " + c);
                        int surplus = 0;
                        for (int x = 0; x < 3; x++) {
                            surplus += Math.max(0, pw[x] - qw[x]);
                        }
                        double both = 0;
                        for (int x = 0; x < 3; x++) {
                            both += Math.min(pw[x], qw[x]) / 10.0;
                        }
                        check(Math.abs(SpeculativeDecoding.acceptance(probs(pw), probs(qw)) - both) < 1e-12, "a");
                        if (surplus > 0) {
                            double[] rest = SpeculativeDecoding.remainder(probs(pw), probs(qw));
                            double[] out = SpeculativeDecoding.outputDistribution(probs(pw), probs(qw));
                            for (int x = 0; x < 3; x++) {
                                check(Math.abs(rest[x] - (double) Math.max(0, pw[x] - qw[x]) / surplus) < 1e-12
                                        && Math.abs(out[x] - pw[x] / 10.0) < 1e-12, "remainder and output");
                            }
                        }
                    }
                }
            }
        }
        for (int trial = 0; trial < 9; trial++) {
            int g = 1 + trial % 3;
            P.clear();
            Q.clear();
            DONE.clear();
            Map<String, Double> out = passes("", g);
            double total = 0;
            for (int code = 0; code < (int) Math.pow(V, L); code++) {
                String text = "";
                double want = 1;
                for (int i = 0, c = code; i < L; i++, c /= V) {
                    want *= tenths(P, text)[c % V] / 10.0;
                    text += c % V;
                }
                double got = out.getOrDefault(text, 0.0);
                total += got;
                check(Math.abs(got - want) < 1e-9, "text " + text + " g " + g + ": " + got + " not " + want);
            }
            check(Math.abs(total - 1) < 1e-9, "total");
        }
        for (int tenth = 0; tenth <= 10; tenth++) {
            for (int g = 0; g <= 8; g++) {
                double a = tenth / 10.0, mean = 0;
                for (int pattern = 0; pattern < 1 << g; pattern++) {
                    double chance = 1;
                    int tokens = 1;
                    boolean running = true;
                    for (int i = 0; i < g; i++) {
                        boolean kept = (pattern >> i & 1) == 1;
                        chance *= kept ? a : 1 - a;
                        running &= kept;
                        tokens += running ? 1 : 0;
                    }
                    mean += chance * tokens;
                }
                check(Math.abs(SpeculativeDecoding.tokensPerPass(a, g) - mean) < 1e-9, "per pass");
            }
        }
        for (int held = 0; held <= 6; held++) {
            for (int before = 0; before <= held; before++) {
                for (int accepted = 0; accepted <= 6; accepted++) {
                    KvCache.Cache cache = new KvCache.Cache();
                    for (int i = 0; i < held; i++) {
                        cache.keys.add(new double[] {i});
                        cache.values.add(new double[] {-i});
                    }
                    SpeculativeDecoding.rollBack(cache, before, accepted);
                    int left = Math.min(held, before + accepted);
                    check(cache.length() == left && cache.values.size() == left
                            && (left == 0 || cache.keys.get(left - 1)[0] == left - 1), "roll back");
                }
            }
        }
        double[] p = {0.5, 0.3, 0.2}, q = {0.2, 0.6, 0.2};
        double a = SpeculativeDecoding.acceptance(p, q);
        double[] out = SpeculativeDecoding.outputDistribution(p, q);
        for (int x = 0; x < 3; x++) {
            check(Math.abs(out[x] - p[x]) < 1e-12, "page output");
        }
        double four = SpeculativeDecoding.tokensPerPass(a, 4);
        check(Math.abs(a - 0.7) < 1e-12 && Math.round(four * 10000) == 27731, "page " + a + " " + four);
        System.out.println("OK B-speculative-decoding checks=" + checks);
        if (args.length > 0) {
            double[] same = {0.7, 0.2, 0.1};
            System.out.println(a + " " + four + " p=q gives "
                    + Arrays.toString(SpeculativeDecoding.outputDistribution(same, same.clone())));
        }
    }
}
