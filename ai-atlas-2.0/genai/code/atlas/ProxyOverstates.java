// V1 · 2026-12-23 14:38 CST
package atlas;

public class ProxyOverstates {
    /**
     * Expected best score minus best true value. Candidate i is scored value[i] + e, where e is drawn with
     * equal chance from noise[i], independently of the others; each noise[i] must add to zero.
     */
    public static double proxyOverstates(int[] value, int[][] noise) {
        long best = value[0], combos = 1;
        for (int i = 0; i < value.length; i++) {
            long sum = 0;
            for (int e : noise[i]) {
                sum += e;
            }
            if (sum != 0) {
                throw new IllegalArgumentException("noise must have mean zero");
            }
            best = Math.max(best, value[i]);
            combos *= noise[i].length;
        }
        long total = 0;
        for (long c = 0; c < combos; c++) {
            long rest = c, top = Long.MIN_VALUE;
            for (int i = 0; i < value.length; i++) {
                top = Math.max(top, value[i] + noise[i][(int) (rest % noise[i].length)]);
                rest /= noise[i].length;
            }
            total += top;
        }
        return (double) (total - best * combos) / combos;
    }
}
