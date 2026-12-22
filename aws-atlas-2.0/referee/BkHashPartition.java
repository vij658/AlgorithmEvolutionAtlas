// V1 · 2026-12-22 08:35 CST
import java.util.*;

/**
 * Referee for B-hash-partition: store = hash of the key, mod n; plan each store at 70 percent, so a peak of 12,000 writes a
 * second on stores that take 1,000 needs ceil(12,000 / 700) = 18 stores; going from 9 stores to 10 moves 90 percent of the keys.
 * Worked out first:
 *  - Changing n to n + 1: a key with hash x keeps its store when x mod n = x mod (n + 1). Over one full period n(n + 1) of x that
 *    holds for x = r, r = 0..n-1 (x = r + k n(n + 1) is the same residue pair), so n of n(n + 1) keep it: a share of 1 / (n + 1)
 *    stays and n / (n + 1) moves (90 percent for n = 9). Doubling n to 2n: x mod n = x mod 2n exactly when x mod 2n < n, a half.
 *  - K equally busy keys hashed into n stores: a store holds Binomial(K, 1/n) keys, mean K/n, standard deviation
 *    sqrt(K (1/n)(1 - 1/n)). The busiest store, as a multiple of the mean, is 1 + z sqrt((n - 1) / K), where z is how many
 *    standard deviations the highest of n stores sits above the mean. For n = 18 the normal tail gives P(z > 2.77) = 18 x 0.0028
 *    = 5 in 100 (the exact chance is about 4.9 in 100 for a normal, a little more for a skewed binomial), and the average of the
 *    highest of 18 standard normals is about 1.815 (1.736 for 15 and 1.868 for 20).
 *    K = 1,000: sqrt(17 / 1,000) = 0.1304, so 1.24 on average and 1.36 in 95 runs of 100; the busiest of 12,000 writes a second
 *    spread over 18 stores (666.7 each) takes 825 on average and 907 in 95 runs of 100.
 *    K = 1,000,000: sqrt(17 / 1,000,000) = 0.00412, 1.0075 on average and 1.011 at 95 in 100: 674 a second.
 *    For the busiest to stay within 5 percent of the mean in 95 runs of 100: K = 17 x (2.77 / 0.05)^2 = about 52,000 keys.
 */
public class BkHashPartition {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-hash-partition " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        // 1. mod n against mod n + 1, counted over a whole period
        boolean allUp = true, allDouble = true;
        long wrongUp = -1, wrongDouble = -1;
        for (int n = 2; n <= 300; n++) {
            long period = (long) n * (n + 1), stay = 0;
            for (long x = 0; x < period; x++) if (x % n == x % (n + 1)) stay++;
            if (stay != n) { allUp = false; wrongUp = n; }
            long period2 = 2L * n, stay2 = 0;
            for (long x = 0; x < period2; x++) if (x % n == x % (2L * n)) stay2++;
            if (stay2 != n) { allDouble = false; wrongDouble = n; }
        }
        need(allUp, "from n to n + 1 stores exactly n of n(n + 1) keys keep their store, but not for n = " + wrongUp);
        need(allDouble, "from n to 2n stores exactly half keep their store, but not for n = " + wrongDouble);
        long stay9 = 0;
        for (long x = 0; x < 90; x++) if (x % 9 == x % 10) stay9++;
        need(stay9 == 9, "from 9 stores to 10, 9 of every 90 keys stay, 90 percent move, but " + stay9 + " stay");
        notes.append("from 9 stores to 10: " + stay9 + " of 90 keys keep their store (" + (90 - stay9) + " move); from n to n + 1 a share 1/(n+1) stays\n");

        // 2. the plan's arithmetic
        need(Math.ceil(12_000.0 / (1_000 * 0.7)) == 18, "the plan is ceil(12,000 / 700) = 18 stores");
        double mean = 12_000.0 / 18;
        need(Math.abs(mean - 666.67) < 0.01, "an even spread puts 667 writes a second on each of 18 stores");

        // 3. how far the busiest store sits above the average
        final int n = 18;
        final double t95 = 2.77;
        for (int keys : new int[]{1_000, 1_000_000}) {
            int runs = keys == 1_000 ? 20_000 : 100;
            Random rnd = new Random(31L * keys + 7);
            int[] count = new int[n];
            double sumZ = 0, sumRatio = 0;
            int over = 0;
            double m = keys / (double) n, sd = Math.sqrt(keys * (1.0 / n) * (1 - 1.0 / n));
            for (int r = 0; r < runs; r++) {
                Arrays.fill(count, 0);
                for (int i = 0; i < keys; i++) count[rnd.nextInt(n)]++;
                int max = 0;
                for (int c : count) if (c > max) max = c;
                double z = (max - m) / sd;
                sumZ += z;
                sumRatio += max / m;
                if (z > t95) over++;
            }
            double meanZ = sumZ / runs, meanRatio = sumRatio / runs, share = over / (double) runs;
            double scale = Math.sqrt((n - 1.0) / keys);
            need(meanZ > 1.65 && meanZ < 1.98, keys + " keys: the busiest of 18 stores should sit about 1.8 standard deviations above the mean, but " + meanZ);
            need(Math.abs(meanRatio - (1 + meanZ * scale)) < 0.002, keys + " keys: the busiest should be 1 + z sqrt(17 / keys) times the mean");
            if (keys == 1_000) {
                need(meanRatio > 1.19 && meanRatio < 1.29, "1,000 keys on 18 stores: the busiest should take about 1.24 times the mean, but " + meanRatio);
                need(share > 0.025 && share < 0.085, "1,000 keys: about 5 runs in 100 should pass 2.77 standard deviations, but " + share);
                double busiest95 = mean * (1 + t95 * scale);
                need(busiest95 > 900 && busiest95 < 915, "1,000 keys: 95 runs in 100 stay under about 907 writes a second on the busiest store, but " + busiest95);
                need(mean * meanRatio > 700, "1,000 keys: the busiest store should average over the 700 a second the plan allows, but " + mean * meanRatio);
            } else {
                need(meanRatio > 1.005 && meanRatio < 1.010, "a million keys: the busiest should take about 1.0075 times the mean, but " + meanRatio);
                need(mean * (1 + t95 * scale) < 676, "a million keys: the busiest store stays near 674 a second");
            }
            notes.append(String.format("%,d keys on 18 stores: the busiest sits %.2f standard deviations above the mean, %.4f times the mean (%.0f writes a second of 12,000), %.1f runs in 100 pass 2.77 standard deviations (about %.0f a second)%n",
                    keys, meanZ, meanRatio, mean * meanRatio, share * 100, mean * (1 + t95 * scale)));
        }
        double needKeys = 17 * Math.pow(t95 / 0.05, 2);
        need(needKeys > 52_000 && needKeys < 52_300, "about 52,000 keys keep the busiest store within 5 percent of the mean, but " + needKeys);
        notes.append(String.format("keys for the busiest store to stay within 5 percent of the mean in 95 runs of 100: %.0f%n", needKeys));
        {   // the size the formula asks for, run: about 5 runs in 100 pass 5 percent above the mean
            int keys = (int) Math.ceil(needKeys);
            Random rnd = new Random(52176L);
            int[] count = new int[n];
            int runs = 1000, over = 0;
            for (int r = 0; r < runs; r++) {
                Arrays.fill(count, 0);
                for (int i = 0; i < keys; i++) count[rnd.nextInt(n)]++;
                int max = 0;
                for (int c : count) if (c > max) max = c;
                if (max > 1.05 * keys / n) over++;
            }
            double share = over / (double) runs;
            need(share > 0.03 && share < 0.075, keys + " keys: about 5 runs in 100 should end more than 5 percent above the mean, but " + share);
            notes.append(String.format("%d keys on 18 stores: %.1f runs in 100 end with the busiest more than 5 percent above the mean%n", keys, share * 100));
        }

        System.out.println("OK B-hash-partition checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
