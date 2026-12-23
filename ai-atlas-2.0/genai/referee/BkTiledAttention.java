// V1 · 2026-12-23 15:36 CST
import atlas.TiledAttention;
import java.util.Random;

// Model: causal attention written out: all scores of a row, its largest subtracted, softmax, average.
// 1. Every tile size 1 to n + 2 gives the model's output, also with scores in the thousands.
// 2. Traffic counted word by word: stored scores, and tiles of r queries that read all keys and values again.
// 3. A tile of one query moves more than storing. 4. Page: 69206016 and 9437184 bytes, about 69 and 21
// microseconds, arithmetic then the larger term. Left out: the memory the kernel really uses.
public class BkTiledAttention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-tiled-attention " + what);
            System.exit(1);
        }
        checks++;
    }


    static double[][] full(double[][] q, double[][] k, double[][] v) {
        int n = q.length, d = q[0].length;
        double[][] out = new double[n][v[0].length];
        for (int i = 0; i < n; i++) {
            double[] s = new double[i + 1];
            double top = Double.NEGATIVE_INFINITY, sum = 0;
            for (int j = 0; j <= i; j++) {
                for (int c = 0; c < d; c++) {
                    s[j] += q[i][c] * k[j][c] / Math.sqrt(d);
                }
                top = Math.max(top, s[j]);
            }
            for (int j = 0; j <= i; j++) {
                s[j] = Math.exp(s[j] - top);
                sum += s[j];
            }
            for (int j = 0; j <= i; j++) {
                for (int c = 0; c < out[i].length; c++) {
                    out[i][c] += s[j] / sum * v[j][c];
                }
            }
        }
        return out;
    }

    static double[][] mat(Random r, int n, int m, double scale) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = scale * (2 * r.nextDouble() - 1);
            }
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 400; trial++) {
            int n = 1 + r.nextInt(30), d = 1 + r.nextInt(4);
            // scores reach d * scale^2 / sqrt d; a score carries a rounding error of about its size times 1e-16
            double scale = trial % 4 == 0 ? 40 : 1;
            double[][] q = mat(r, n, d, scale), k = mat(r, n, d, scale), v = mat(r, n, 3, 1);
            double[][] want = full(q, k, v);
            for (int tile = 1; tile <= n + 2; tile++) {
                double[][] got = TiledAttention.tiledAttention(q, k, v, tile);
                for (int i = 0; i < n; i++) {
                    for (int c = 0; c < 3; c++) {
                        check(Math.abs(got[i][c] - want[i][c]) <= (scale > 1 ? 1e-9 : 1e-12),
                                "output n " + n + " tile " + tile + " row " + i);
                    }
                }
            }
        }
        for (int n = 1; n <= 24; n++) {
            for (int d = 1; d <= 4; d++) {
                long stored = 0;
                for (int i = 0; i < n; i++) {
                    stored += 4 * d;
                    for (int j = 0; j < n; j++) {
                        stored += 2;
                    }
                }
                check(TiledAttention.storedBytes(n, d, 2) == 2 * stored, "stored bytes");
                for (int rows = 1; rows <= n; rows++) {
                    long tiled = 2L * n * d;
                    for (int from = 0; from < n; from += rows) {
                        for (int j = 0; j < n; j++) {
                            tiled += 2 * d;
                        }
                    }
                    check(TiledAttention.tiledBytes(n, d, 2, rows) == 2 * tiled, "tiled bytes");
                }
                if (d > 1) {
                    check(TiledAttention.tiledBytes(n, d, 2, 1) > TiledAttention.storedBytes(n, d, 2)
                            == (2L * n * n * d + 2L * n * d > 4L * n * d + 2L * n * n), "tiny tiles");
                }
            }
        }
        check(TiledAttention.tiledBytes(4096, 64, 2, 1) > TiledAttention.storedBytes(4096, 64, 2), "tiny tiles page");
        long stored = TiledAttention.storedBytes(4096, 64, 2), tiled = TiledAttention.tiledBytes(4096, 64, 2, 512);
        double before = TiledAttention.seconds(4096, 64, stored, 1e14, 1e12);
        double after = TiledAttention.seconds(4096, 64, tiled, 1e14, 1e12);
        long ops = 0;
        for (long pair = 0; pair < 4096L * 4096 / 2; pair++) {
            ops += 4 * 64;
        }
        check(stored == 69206016L && tiled == 9437184L, "page bytes");
        check(Math.round(before * 1e6) == 69 && Math.round(after * 1e6) == 21
                && Math.abs(after - ops / 1e14) < 1e-15 && ops / 1e14 > tiled / 1e12, "page floors " + before + " " + after);
        System.out.println("OK B-tiled-attention checks=" + checks);
        if (args.length > 0) {
            System.out.println(stored + " " + tiled + " " + before + " " + after);
        }
    }
}
