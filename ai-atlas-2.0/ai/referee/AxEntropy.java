// V1 · 2026-12-23 14:19 CST
import atlas.Entropy;

/*
 * Model: every distribution on m = 2..5 outcomes whose chances are positive multiples of 1/12 (all compositions of
 * 12 into m parts: 11 + 55 + 165 + 330 = 561 distributions), and the same with 1/16 (15 + 105 + 455 + 1365 = 1940).
 * A prefix code exists for code lengths l(x) exactly when the Kraft sum Σ 2^(−l(x)) <= 1 (Kraft and McMillan), so
 * "every prefix code" is "every length vector with Kraft sum <= 1". An optimal code on m symbols never needs a length
 * above m − 1, so lengths 1..m−1 cover every optimal code; longer lengths only raise the average.
 * Checked, for every distribution:
 * 1. Brute force over all length vectors in 1..m−1 with Kraft sum <= 1 (in whole numbers: Σ 2^(L − l) <= 2^L):
 *    the least average is at least H (no prefix code beats entropy).
 * 2. The class's Huffman lengths satisfy Kraft, and their average equals the brute-force least average exactly
 *    (in whole numbers: Σ k(x)·l(x) over the common denominator).
 * 3. H <= Huffman average < H + 1, and the Shannon lengths ceil(log2 1/p) satisfy Kraft with average < H + 1.
 * 4. The class's entropy against a second model, the sum of −p·ln p / ln 2 in a different order (from the end).
 * Tolerance: H is a sum of at most 5 terms each at most 1 in size, computed in a handful of operations: 64 ulp(4).
 * 5. Broken variant: the "code" with lengths floor(log2 1/p) averages below H for some distribution, and then
 *    breaks Kraft: the check of 1 can fail.
 */
public class AxEntropy {
    static int checks = 0;
    static final double TOL = 64 * Math.ulp(4.0);
    static boolean brokenCaught = false;

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-entropy " + what);
            System.exit(1);
        }
    }

    static boolean kraft(int[] l, int L) {
        long s = 0;
        for (int x : l) s += 1L << (L - x);
        return s <= 1L << L;
    }

    static void judge(int[] k, int D) {
        int m = k.length, L = 16;
        double[] p = new double[m];
        for (int i = 0; i < m; i++) p[i] = (double) k[i] / D;
        double H = Entropy.entropy(p), H2 = 0;
        for (int i = m - 1; i >= 0; i--) H2 += -p[i] * Math.log(p[i]) / Math.log(2);
        need(Math.abs(H - H2) <= TOL, "entropy against a second sum");
        // brute force over lengths 1..m−1 (m = 2: length 1 only)
        int top = Math.max(1, m - 1);
        long best = Long.MAX_VALUE;
        int[] l = new int[m];
        int total = 1;
        for (int i = 0; i < m; i++) total *= top;
        for (int code = 0; code < total; code++) {
            int c = code;
            for (int i = 0; i < m; i++) { l[i] = 1 + c % top; c /= top; }
            if (!kraft(l, L)) continue;
            long s = 0;
            for (int i = 0; i < m; i++) s += (long) k[i] * l[i];
            best = Math.min(best, s);
        }
        need((double) best / D >= H - TOL, "a prefix code beats entropy: " + java.util.Arrays.toString(k));
        int[] h = Entropy.huffmanLengths(p);
        need(kraft(h, L), "Huffman breaks Kraft");
        long hs = 0;
        for (int i = 0; i < m; i++) hs += (long) k[i] * h[i];
        need(hs == best, "Huffman is not optimal on " + java.util.Arrays.toString(k));
        double avg = Entropy.averageLength(p, h);
        need(Math.abs(avg - (double) hs / D) <= TOL, "averageLength");
        need(H <= avg + TOL && avg < H + 1, "Huffman average outside [H, H + 1)");
        int[] sh = new int[m], fl = new int[m];
        for (int i = 0; i < m; i++) {
            // ceil and floor of log2(D / k) found in whole numbers: the least j with 2^j * k >= D, and that j or j − 1
            int j = 0;
            while ((1L << j) * k[i] < D) j++;
            sh[i] = j;
            fl[i] = ((1L << j) * k[i] == D) ? j : j - 1;
        }
        need(kraft(sh, L), "Shannon lengths break Kraft");
        need(Entropy.averageLength(p, sh) < H + 1, "Shannon lengths average H + 1 or more");
        double favg = Entropy.averageLength(p, fl);
        boolean ok = true;
        for (int x : fl) if (x < 1) ok = false;
        if (ok && favg < H - TOL) {
            brokenCaught = true;
            need(!kraft(fl, L), "a code beat entropy without breaking Kraft");
        }
    }

    static void compositions(int left, int parts, int[] cur, int at, int D) {
        if (at == parts - 1) {
            cur[at] = left;
            judge(cur.clone(), D);
            return;
        }
        for (int v = 1; v <= left - (parts - at - 1); v++) {
            cur[at] = v;
            compositions(left - v, parts, cur, at + 1, D);
        }
    }

    public static void main(String[] args) {
        for (int D : new int[] {12, 16})
            for (int m = 2; m <= 5; m++) compositions(D, m, new int[m], 0, D);
        need(brokenCaught, "the floor lengths never beat entropy");
        System.out.println("OK A-entropy checks=" + checks);
        if (args.length > 0) {
            double[] p = {6 / 12.0, 3 / 12.0, 2 / 12.0, 1 / 12.0};
            int[] h = Entropy.huffmanLengths(p);
            System.out.println("p = 6,3,2,1 twelfths: H = " + Entropy.entropy(p) + ", Huffman lengths "
                    + java.util.Arrays.toString(h) + ", average " + Entropy.averageLength(p, h));
            double[] q = {0.5, 0.25, 0.125, 0.125};
            int[] g = Entropy.huffmanLengths(q);
            System.out.println("p = 1/2,1/4,1/8,1/8: H = " + Entropy.entropy(q) + ", average " + Entropy.averageLength(q, g));
        }
    }
}
