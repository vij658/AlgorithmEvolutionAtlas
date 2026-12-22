// V1 · 2026-12-22 07:15 CST
import java.util.*;

/**
 * Referee for B-cost-levers: a saving is a share cut times the line it is cut from, and a commitment pays for the
 * machines the load keeps busy. All prices are the page's invented ones, and all money is whole units of a hundredth of
 * a cent (10,000 units = 1 dollar), so nothing is rounded.
 * Checked here:
 *  1. the bill of the page: DR-016 compute = 12 machines x 730 h x 10 cents = 876 dollars, DR-017 data moved out =
 *     5 TB a day x 1,000 GB x 30 days x 9 cents = 13,500 dollars; 30 percent off compute saves 262.80 dollars, 10 percent
 *     off data saves 1,350, a little over five times more (5.14), and even 2 percent off data beats 30 percent off
 *     compute while 1 percent does not;
 *  2. a seeded load for a year (8,760 hours) that swings between 4 and 12 machines through the day, with the always-there
 *     floor of 4 and a peak of 12;
 *  3. the commitment sweep: committing k machines for every hour at a discount d, the rest on demand. For each discount
 *     the cheapest k found by sweeping 0 to 12 equals the level worked out before the run: a machine is worth committing
 *     exactly when the load stays above it for more than (1 - d) of the hours; the cost curve is convex, and the cheapest
 *     level never falls as the discount grows;
 *  4. what the floor and the peak cost against the cheapest level, and how much of a commitment of 12 sits idle (two
 *     thirds at the floor, less on average); a fleet cut to the average is short in part of the hours, one sized to the
 *     peak never.
 */
public class BkCostLevers {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-cost-levers " + why);
            System.exit(1);
        }
    }

    static final long DOLLAR = 10_000;                           // units of a hundredth of a cent
    static final int HOURS = 8_760;

    static final int[] BASE = {4, 4, 4, 4, 4, 4, 4, 7, 7, 7, 9, 9, 12, 12, 12, 12, 9, 9, 9, 7, 7, 7, 5, 5};   // machines needed by hour of the day

    /** Cost in units of committing k machines for every hour at a committed price, the rest on demand. */
    static long cost(int[] load, int k, long committedPrice, long onDemandPrice) {
        long total = (long) k * load.length * committedPrice;
        for (int l : load) total += (long) Math.max(l - k, 0) * onDemandPrice;
        return total;
    }

    public static void main(String[] args) {
        // 1. the bill of the page
        long computeBill = 12L * 730 * 1_000;                    // 10 cents an hour = 1,000 units
        long dataBill = 9L * 100 * 5 * 1_000 * 30;               // 9 cents a GB = 900 units, 5 TB = 5,000 GB a day, 30 days
        need(computeBill == 876 * DOLLAR, "DR-016: compute should be 876 dollars");
        need(dataBill == 13_500 * DOLLAR, "DR-017: data moved out should be 13,500 dollars");
        long saveCompute = computeBill * 30 / 100, saveData = dataBill * 10 / 100;
        need(saveCompute * 100 == 26_280 * DOLLAR, "30 percent off compute should save 262.80 dollars");
        need(saveData == 1_350 * DOLLAR, "10 percent off data should save 1,350 dollars");
        need(saveData > 5 * saveCompute && saveData < 52 * saveCompute / 10, "the data cut should save a little over five times more (5.14)");
        long smallest = -1;
        for (long x = 1; x <= 100; x++) if (dataBill * x / 100 > saveCompute) { smallest = x; break; }
        need(smallest == 2, "the smallest whole-percent cut of data that beats 30 percent off compute should be 2, but was " + smallest);
        notes.append("bill: compute " + computeBill / DOLLAR + " dollars, data " + dataBill / DOLLAR + "; 30% off compute saves " + saveCompute / (double) DOLLAR + ", 10% off data " + saveData / DOLLAR + " (" + String.format("%.2f", (double) saveData / saveCompute) + " times); 2% off data already beats 30% off compute\n");

        // 2. the load of a year
        Random rnd = new Random(1601L);
        int[] load = new int[HOURS];
        long[] atLeast = new long[14];                           // hours with load of at least k
        long sum = 0;
        int min = 99, max = 0;
        for (int h = 0; h < HOURS; h++) {
            int noise = rnd.nextDouble() < 0.15 ? -1 : rnd.nextDouble() < 0.1765 ? 1 : 0;      // 15 percent below, 15 percent above
            load[h] = Math.max(4, Math.min(12, BASE[h % 24] + noise));
            min = Math.min(min, load[h]); max = Math.max(max, load[h]); sum += load[h];
        }
        for (int l : load) for (int k = 0; k <= l; k++) atLeast[k]++;
        need(min == 4 && max == 12, "the load should swing between 4 and 12, but was " + min + " to " + max);
        need(atLeast[4] == HOURS, "the floor of 4 should be there in every hour");
        double mean = (double) sum / HOURS;

        // 3. the commitment sweep
        final long onDemand = 1_000;
        int previousBest = 0;
        for (int discount : new int[]{20, 30, 40, 66}) {
            long committed = onDemand * (100 - discount) / 100;
            need(committed * 100 == onDemand * (100 - discount), "the committed price should be a whole number of units");
            long[] cost = new long[13];
            int best = 0;
            for (int k = 0; k <= 12; k++) {
                cost[k] = cost(load, k, committed, onDemand);
                if (cost[k] < cost[best]) best = k;
            }
            int expected = 0;                                      // worked out from the hours, before looking at the costs
            for (int k = 1; k <= 12; k++) if (atLeast[k] * 100 > (long) (100 - discount) * HOURS) expected = k;
            need(best == expected, "discount " + discount + ": the cheapest level should be " + expected + ", but the sweep found " + best);
            for (int k = 1; k <= 11; k++) need(cost[k + 1] - cost[k] >= cost[k] - cost[k - 1], "discount " + discount + ": the cost curve should be convex at " + k);
            need(best >= previousBest, "the cheapest level should not fall as the discount grows");
            need(best >= 4, "discount " + discount + ": the floor of 4 is always worth committing, but the cheapest level was " + best);
            previousBest = best;
            need(cost[best] < cost[12] && cost[best] <= cost[4], "discount " + discount + ": the cheapest level should cost no more than the floor and less than the peak");
            notes.append("discount " + discount + "%: cheapest level " + best + " (" + String.format("%.1f", 100.0 * atLeast[best] / HOURS) + "% of hours at or above it); cost floor 4 vs best: +"
                    + String.format("%.2f", 100.0 * (cost[4] - cost[best]) / cost[best]) + "%, peak 12 vs best: +" + String.format("%.1f", 100.0 * (cost[12] - cost[best]) / cost[best])
                    + "%, all on demand vs best: +" + String.format("%.1f", 100.0 * (cost[0] - cost[best]) / cost[best]) + "%\n");
        }

        // 4. idle commitment and the fleet cut to the average
        need(4 * 3 == 12 && (12 - 4) * 3 == 2 * 12, "at the floor two thirds of a commitment of 12 are idle");
        double idleAverage = 1 - mean / 12;
        need(idleAverage > 0 && idleAverage < 2.0 / 3, "averaged over the year less than two thirds of a commitment of 12 sit idle, but " + idleAverage);
        int average = (int) Math.ceil(mean);
        long short1 = 0, short2 = 0;
        for (int l : load) { if (l > average) short1++; if (l > 12) short2++; }
        need(short1 > 0 && short2 == 0, "a fleet cut to the average should be short in some hours and one sized to the peak in none");
        notes.append("mean load " + String.format("%.2f", mean) + " machines; a commitment of 12 sits idle 66.7% of the hours at the floor and " + String.format("%.1f", 100 * idleAverage) + "% averaged over the year; a fleet of " + average + " is short in " + String.format("%.1f", 100.0 * short1 / HOURS) + "% of the hours\n");

        System.out.println("OK B-cost-levers checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
