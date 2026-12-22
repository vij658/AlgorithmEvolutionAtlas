// V1 · 2026-12-22 12:35 CST
import java.util.*;

/**
 * Referee for B-ordering-keys. The page: lane = hash of the key, mod the number of lanes; one consumer reads a lane at a time; 20,000 a
 * second / 1,000 per lane = 20 lanes (DR-142); a key with 10 percent of 20,000 is 2,000 a second, twice what a lane takes; changing the
 * number of lanes moves most keys, 90 percent from 9 to 10 (DR-022); a failed message is held in its lane until it succeeds or is set aside.
 * Models. Keys have equal rates and a good hash puts each key on a lane equally likely and independently of the others. A lane serves 1,000
 * a second (1 ms a message). A held message that never succeeds (a poison message) keeps the lane for its whole retry time, N tries of R
 * each, and is then set aside.
 *
 * Worked out by hand before any run:
 *  1. The busiest lane. K keys of rate 20,000 / K on 20 lanes: a lane holds Binomial(K, 1/20) keys, mean K/20, sd sqrt(K x 0.05 x 0.95); the
 *     busiest of 20 lanes is near mean + 1.867 sd (1.867 is the mean of the largest of 20 normals). K = 10,000: 500 + 1.867 x 21.8 = 540.7
 *     keys, 1,081 a second (8 percent over 1,000; I allow 1,060 to 1,100). K = 1,000: 50 + 1.867 x 6.89 = 62.9 keys, 1,257 a second (allow
 *     1,220 to 1,290). K = 100: counts are small; summing P(busiest >= m) = 1 - (1 - P(count >= m))^20 for Poisson 5 gives 9.6 keys, so about
 *     9.5 keys, 1,900 a second (allow 1,750 to 2,000). Twenty lanes of 1,000 a second do not carry 20,000 a second.
 *  2. Lanes needed so that the average busiest lane fits in 1,000 a second, K = 1,000 (20 a second a key, 50 keys a lane): L lanes: mean 1,000 / L,
 *     sd sqrt(1,000 (1/L)(1 - 1/L)), busiest = mean + z sd with z = 1.98, 1.99 for L = 26, 27: L = 26: 38.46 + 1.98 x 6.08 = 50.5 keys (over);
 *     L = 27: 37.04 + 1.99 x 5.97 = 48.9 (fits). So 27 lanes, not 20 (I allow 26 to 28).
 *  3. Holding a lane for a poison message. A message takes 1 ms; one in a thousand is poison and holds the lane for N x R = 5 x 1 s = 5 s
 *     before it is set aside. The mean time a message takes is 0.999 x 1 ms + 0.001 x 5,000 ms = 5.999 ms, so a lane does 166.7 a second, not
 *     1,000, and 20,000 a second needs 20,000 x 0.005999 = 120 lanes. One in 10,000: 0.9999 x 1 ms + 0.0001 x 5,000 ms = 1.4999 ms, 666.7 a second,
 *     30 lanes. Simulated over 3,000,000 messages (about 3,000 poison, or 300): the noise is 1.5 percent (1.9 percent), so I allow 8 percent
 *     (10 percent).
 *  4. The hot key: 10 percent of 20,000 = 2,000 a second on a lane that takes 1,000, so its backlog grows by 1,000 a second (60,000 after a
 *     minute, a minute of delay for every key on that lane). With K = 1,000 keys the hot key shares its lane with (K - 1) / 20 = 49.95 others
 *     on average, 5 percent of the other keys; I allow 0.75.
 *  5. DR-022: with h from 0 to 89 (a whole period of 9 and 10) h mod 9 differs from h mod 10 for 81 of 90: 90 percent move.
 */
public class BkOrderingKeys {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-ordering-keys " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    /** The mean, over reps, of the busiest lane's load in messages a second when keys of equal rate are dealt to the lanes at random. */
    static double busiest(Random rnd, int keys, int lanes, int reps, double total) {
        int[] count = new int[lanes];
        double sum = 0;
        for (int r = 0; r < reps; r++) {
            Arrays.fill(count, 0);
            int max = 0;
            for (int k = 0; k < keys; k++) {
                int c = ++count[rnd.nextInt(lanes)];
                if (c > max) max = c;
            }
            sum += max;
        }
        return sum / reps * total / keys;
    }

    /** Messages a second one lane does when each message takes 1 ms and a share q of them are poison and hold the lane for 5 s. */
    static double laneRate(Random rnd, double q, int messages) {
        double time = 0;
        for (int m = 0; m < messages; m++) time += rnd.nextDouble() < q ? 5.0 : 0.001;
        return messages / time;
    }

    public static void main(String[] args) {
        Random rnd = new Random(2028);

        // 1. the busiest of 20 lanes
        double b10k = busiest(rnd, 10_000, 20, 3000, 20_000), b1k = busiest(rnd, 1_000, 20, 3000, 20_000), b100 = busiest(rnd, 100, 20, 3000, 20_000);
        need(b10k >= 1060 && b10k <= 1100, "10,000 keys on 20 lanes: the busiest lane should carry 1,060 to 1,100 a second, but " + b10k);
        need(b1k >= 1220 && b1k <= 1290, "1,000 keys on 20 lanes: the busiest lane should carry 1,220 to 1,290 a second, but " + b1k);
        need(b100 >= 1750 && b100 <= 2000, "100 keys on 20 lanes: the busiest lane should carry 1,750 to 2,000 a second, but " + b100);
        notes.append(String.format("busiest of 20 lanes at 20,000 a second: %.0f with 10,000 keys, %.0f with 1,000, %.0f with 100 (a lane takes 1,000)%n", b10k, b1k, b100));

        // 2. lanes needed for the average busiest lane to fit
        int lanesNeeded = -1;
        double atNeeded = 0;
        for (int lanes = 20; lanes <= 40 && lanesNeeded < 0; lanes++) {
            double b = busiest(rnd, 1000, lanes, 2000, 20_000);
            if (b <= 1000.0) {
                lanesNeeded = lanes;
                atNeeded = b;
            }
        }
        need(lanesNeeded >= 26 && lanesNeeded <= 28, "1,000 keys: the busiest lane should fit from 26 to 28 lanes, but " + lanesNeeded);
        notes.append(String.format("1,000 keys at 20,000 a second: the average busiest lane first fits in 1,000 a second with %d lanes (%.0f a second)%n", lanesNeeded, atNeeded));

        // 3. a poison message holds its lane
        double r1 = laneRate(rnd, 0.001, 3_000_000), r2 = laneRate(rnd, 0.0001, 3_000_000);
        need(near(r1, 166.7, 0.08 * 166.7), "1 poison message in 1,000 held 5 s: a lane should do 166.7 a second within 8 percent, but " + r1);
        need(near(r2, 666.7, 0.10 * 666.7), "1 poison message in 10,000 held 5 s: a lane should do 666.7 a second within 10 percent, but " + r2);
        need(Math.ceil(20_000 * (0.999 * 0.001 + 0.001 * 5.0)) == 120 && Math.ceil(20_000 * (0.9999 * 0.001 + 0.0001 * 5.0)) == 30,
                "20,000 a second should need 120 lanes at 1 in 1,000 and 30 at 1 in 10,000");
        notes.append(String.format("one lane with 1 poison message in 1,000 held 5 s: %.1f a second; 1 in 10,000: %.1f a second; lanes for 20,000 a second: 120 and 30%n", r1, r2));

        // 4. the hot key
        need(20_000 / 10 == 2000 && 2000 - 1000 == 1000 && 60 * 1000 == 60_000, "a key with 10 percent of 20,000 is 2,000 a second and its lane falls behind by 1,000 a second");
        long others = 0;
        final int REPS = 2000;
        for (int r = 0; r < REPS; r++) {
            int hotLane = rnd.nextInt(20);
            for (int k = 1; k < 1000; k++) if (rnd.nextInt(20) == hotLane) others++;
        }
        double sharing = others / (double) REPS;
        need(near(sharing, 49.95, 0.75), "the hot key should share its lane with 49.95 of 999 other keys on average, but " + sharing);
        notes.append(String.format("1,000 keys: the hot key shares its lane with %.2f other keys on average (%.1f percent of them)%n", sharing, 100 * sharing / 999));

        // 5. DR-022: lanes 9 to 10
        int moved = 0;
        for (int h = 0; h < 90; h++) if (h % 9 != h % 10) moved++;
        need(moved == 81, "from 9 lanes to 10, 81 of 90 hash values should change lane, but " + moved);
        notes.append(String.format("hash mod 9 against hash mod 10 over a period of 90: %d of 90 change lane%n", moved));

        System.out.println("OK B-ordering-keys checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
