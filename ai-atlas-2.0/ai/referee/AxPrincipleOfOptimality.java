// V1 · 2026-12-23 14:19 CST
import atlas.PrincipleOfOptimality;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/*
 * Referee for A-principle-of-optimality (exhaustive). The second model lists every simple path of small
 * directed graphs (2 to 6 nodes, integer weights 1 to 9, each edge present with chance 0.6, 400 seeded
 * graphs per size) and takes the cheapest by brute force. Integers only, so every comparison is exact.
 * Checked:
 *  1. The cheapest cost from every node to the last node, built from neighbours' costs, equals brute force.
 *  2. Every tail of every brute-force cheapest path is itself a cheapest path from where it starts.
 *  3. cheapestPath reads a path whose cost is the cheapest cost.
 *  4. Broken variant: with a cost that does not add up (the distance of the total from 12), some cheapest
 *     path has a tail that is not cheapest (the check can fail).
 *  5. Greedy (always take the cheapest edge out) is beaten on some graph: the tails must be solved, not guessed.
 */
public class AxPrincipleOfOptimality {
    static int checks = 0;
    static final long NONE = PrincipleOfOptimality.NONE;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-principle-of-optimality " + what);
            System.exit(1);
        }
    }

    static void paths(long[][] w, int u, int t, boolean[] on, List<Integer> cur, List<int[]> out) {
        if (u == t) {
            out.add(cur.stream().mapToInt(Integer::intValue).toArray());
            return;
        }
        for (int v = 0; v < w.length; v++) {
            if (!on[v] && w[u][v] < NONE) {
                on[v] = true;
                cur.add(v);
                paths(w, v, t, on, cur, out);
                cur.remove(cur.size() - 1);
                on[v] = false;
            }
        }
    }

    static List<int[]> allPaths(long[][] w, int s, int t) {
        List<int[]> out = new ArrayList<>();
        boolean[] on = new boolean[w.length];
        on[s] = true;
        List<Integer> cur = new ArrayList<>();
        cur.add(s);
        paths(w, s, t, on, cur, out);
        return out;
    }

    static long sum(long[][] w, int[] p, int from) {
        long c = 0;
        for (int i = from; i + 1 < p.length; i++) c += w[p[i]][p[i + 1]];
        return c;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        Random r = new Random(12345L);
        int brokenTails = 0, greedyBeaten = 0, graphs = 0, pathsSeen = 0;
        for (int n = 2; n <= 6; n++) {
            for (int g = 0; g < 400; g++) {
                graphs++;
                long[][] w = new long[n][n];
                for (int i = 0; i < n; i++)
                    for (int j = 0; j < n; j++)
                        w[i][j] = (i != j && r.nextDouble() < 0.6) ? 1 + r.nextInt(9) : NONE;
                int t = n - 1;
                long[] dp = PrincipleOfOptimality.principleOfOptimality(w, t);
                long[] brute = new long[n];
                List<List<int[]>> byStart = new ArrayList<>();
                for (int s = 0; s < n; s++) {
                    List<int[]> ps = s == t ? List.of(new int[] { t }) : allPaths(w, s, t);
                    byStart.add(ps);
                    pathsSeen += ps.size();
                    long best = NONE;
                    for (int[] p : ps) best = Math.min(best, sum(w, p, 0));
                    brute[s] = best;
                }
                for (int s = 0; s < n; s++) {
                    ok(dp[s] == brute[s], "node " + s + ": built " + dp[s] + ", brute force " + brute[s]);
                    for (int[] p : byStart.get(s)) {
                        if (sum(w, p, 0) != brute[s]) continue;
                        for (int i = 0; i < p.length; i++) {
                            ok(sum(w, p, i) == brute[p[i]], "a tail of a cheapest path is not cheapest");
                        }
                    }
                    if (dp[s] < NONE) {
                        int[] p = PrincipleOfOptimality.cheapestPath(w, dp, s, t);
                        ok(p[p.length - 1] == t && sum(w, p, 0) == dp[s], "cheapestPath did not read a cheapest path");
                        // greedy walk
                        int u = s;
                        long gc = 0;
                        boolean[] vis = new boolean[n];
                        vis[u] = true;
                        while (u != t) {
                            int nxt = -1;
                            for (int v = 0; v < n; v++)
                                if (!vis[v] && w[u][v] < NONE && (nxt < 0 || w[u][v] < w[u][nxt])) nxt = v;
                            if (nxt < 0) { gc = NONE; break; }
                            gc += w[u][nxt];
                            vis[nxt] = true;
                            u = nxt;
                        }
                        if (gc > dp[s]) greedyBeaten++;
                    }
                    // broken cost: distance of the total from 12
                    long bestB = NONE;
                    for (int[] p : byStart.get(s)) bestB = Math.min(bestB, Math.abs(sum(w, p, 0) - 12));
                    for (int[] p : byStart.get(s)) {
                        if (p.length < 2 || Math.abs(sum(w, p, 0) - 12) != bestB) continue;
                        int mid = p[1];
                        long bestMid = NONE;
                        for (int[] q : mid == t ? List.of(new int[] { t }) : allPaths(w, mid, t))
                            bestMid = Math.min(bestMid, Math.abs(sum(w, q, 0) - 12));
                        if (Math.abs(sum(w, p, 1) - 12) != bestMid) brokenTails++;
                    }
                }
            }
        }
        ok(brokenTails > 0, "the non-additive cost never broke the tail property, so check 2 could not fail");
        ok(greedyBeaten > 0, "greedy was never beaten");
        System.out.println("OK A-principle-of-optimality checks=" + checks);
        if (show) {
            System.out.println("graphs " + graphs + ", simple paths listed " + pathsSeen);
            System.out.println("non-additive cost: cheapest paths with a tail that is not cheapest: " + brokenTails);
            System.out.println("starts where greedy cost more than the cheapest: " + greedyBeaten);
            long[][] w = { { NONE, 1, 4, NONE }, { NONE, NONE, NONE, 9 }, { NONE, NONE, NONE, 2 }, { NONE, NONE, NONE, NONE } };
            long[] c = PrincipleOfOptimality.principleOfOptimality(w, 3);
            System.out.println("example costs to D: " + java.util.Arrays.toString(c) + " path " + java.util.Arrays.toString(PrincipleOfOptimality.cheapestPath(w, c, 0, 3)));
        }
    }
}
