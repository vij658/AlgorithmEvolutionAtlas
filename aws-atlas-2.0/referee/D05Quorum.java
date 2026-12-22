// V1 · 2026-12-21 18:17 CST
/**
 * Referee for D05, quorums overlap.
 * With n copies, every set of r copies meets every set of w copies exactly when r + w > n.
 * Exhaustive: every subset pair for n up to 7, every (r, w); and any two majorities for n up to 9.
 */
public class D05Quorum {
    static boolean everyPairMeets(int n, int w, int r) {
        int full = 1 << n;
        for (int ws = 0; ws < full; ws++) {
            if (Integer.bitCount(ws) != w) continue;
            for (int rs = 0; rs < full; rs++) {
                if (Integer.bitCount(rs) == r && (ws & rs) == 0) return false;   // found two quorums with nothing in common
            }
        }
        return true;
    }

    public static void main(String[] args) {
        long checks = 0;
        for (int n = 1; n <= 7; n++) {
            for (int w = 1; w <= n; w++) {
                for (int r = 1; r <= n; r++) {
                    boolean meets = everyPairMeets(n, w, r);
                    if (meets != (r + w > n)) {
                        System.out.println("FAIL D05 n=" + n + " w=" + w + " r=" + r + " meets=" + meets);
                        System.exit(1);
                    }
                    checks++;
                }
            }
        }
        for (int n = 1; n <= 9; n++) {
            int m = n / 2 + 1;                                   // a majority
            if (!everyPairMeets(n, m, m)) {
                System.out.println("FAIL D05 two majorities of " + n + " do not meet");
                System.exit(1);
            }
            checks++;
        }
        System.out.println("OK D05 checks=" + checks);
    }
}
