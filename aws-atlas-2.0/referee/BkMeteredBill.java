// V1 · 2026-12-23 00:28 CST
/*
 * B-metered-bill referee (layer 1). Standard library only, fixed numbers, no clock, no files, no network.
 *
 * What the page claims: a bill is the sum over every metered line of price times quantity; the quantities come from
 * sizing; the shape of the design, not the sticker price, makes one line the largest; with invented prices the machines
 * line of DR-016 is 876 dollars and the transfer line of DR-017 is 13,500. Every price below is invented for the test:
 * machines 0.10 an hour, transfer 0.09 a gigabyte, storage 0.02 a gigabyte-month, requests 0.0000005 each.
 *
 * Model. Money is a whole number of nano-dollars (a billionth of a dollar), so nothing is rounded inside a bill; whole
 * cents show up because the drill prices are whole cents. A design is four quantities (machine-hours, gigabytes out,
 * gigabyte-months, requests) and its bill is the sum of price times quantity. A second implementation does the same sums
 * with BigDecimal and the prices as decimal text. Four designs share the prices and differ only in quantities: A is the
 * page's design (12 machines for 730 hours, 5 TB a day out for 30 days with 1 TB = 1,000 GB, 20,000 gigabyte-months,
 * 150,000,000 requests); B has 200 machines and 10 GB out; C has 5,000,000 gigabyte-months and 10 GB out; D has
 * 4,000,000,000 requests and 10 GB out (what B, C and D do not name stays as in A). All quantities are even.
 *
 * Checks (every number derived before the first run by a separate Python program; none widened):
 *  1. A metering log with one event per machine-hour (12 machines x 730 hours) and one per gigabyte out (30 days x 5 TB x
 *     1,000 GB) is billed event by event: the machines line is 87,600 cents (876 dollars) and the transfer line is
 *     1,350,000 cents (13,500 dollars); each equals the closed form in cents, 10 x 730 x 12 and 9 x 5 x 1,000 x 30.
 *  2. The transfer line is the larger one: 100 x 1,350,000 / 87,600 is 1,541 by integer division, so 15.41 times.
 *  3. The long-integer bill and the BigDecimal bill agree on every line and every total of the four designs, and the
 *     totals are 14,851; 15,075.90; 100,951.90 and 3,276.90 dollars.
 *  4. The largest line is transfer in A, machines in B, storage in C, requests in D: each of the four lines is the
 *     largest exactly once while the prices never change. (The sticker prices fall from machines to requests, so the
 *     largest line has the highest sticker price only in B and the lowest only in D.)
 *  5. Halve each quantity in turn and bill again: in all four designs the largest saving comes from the quantity behind
 *     the largest line (6,750; 7,300; 50,000 and 1,000 dollars), while the biggest raw quantity, requests in every
 *     design, is the quantity behind the largest line in one design only (D).
 *  6. Transfer passes the 876-dollar machines line at the first whole gigabyte count above 876 / 0.09 = 9,733.33, which
 *     is 9,734; a scan of the bill and an integer division give the same number.
 *  7. Seven lines (the four of A plus 10 GB and 1 GB more transfer and 3 more machine-hours) kept in integer nano-dollars
 *     sum to 14,852.29 dollars (1,485,229 cents) in all 5,040 orderings, and BigDecimal agrees.
 *  8. A broken variant keeps the same seven lines as decimal dollars in floating point: its total depends on the order,
 *     14852.289999999999 in 3,388 orderings and 14852.29 in the other 1,652 (two distinct totals).
 */
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class BkMeteredBill {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-metered-bill " + why);
            System.exit(1);
        }
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    static String dollars(long nano) {
        return BigDecimal.valueOf(nano, 9).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    static final int COMPUTE = 0, TRANSFER = 1, STORAGE = 2, REQUESTS = 3;
    static final String[] LINE = {"machines", "transfer", "storage", "requests"};
    static final long[] PRICE_NANO = {100_000_000L, 90_000_000L, 20_000_000L, 500L};
    static final String[] PRICE_TEXT = {"0.10", "0.09", "0.02", "0.0000005"};
    static final long NANO_PER_CENT = 10_000_000L;

    static long bill(long[] q) {
        long total = 0;
        for (int i = 0; i < q.length; i++) total += PRICE_NANO[i] * q[i];
        return total;
    }

    static BigDecimal billExact(long[] q) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < q.length; i++) total = total.add(new BigDecimal(PRICE_TEXT[i]).multiply(BigDecimal.valueOf(q[i])));
        return total;
    }

    static int argmax(long[] v) {
        int best = 0;
        for (int i = 1; i < v.length; i++) if (v[i] > v[best]) best = i;
        return best;
    }

    static final long[][] DESIGN = {
            {12L * 730, 5L * 1_000 * 30, 20_000L, 150_000_000L},
            {200L * 730, 10L, 20_000L, 150_000_000L},
            {12L * 730, 10L, 5_000_000L, 150_000_000L},
            {12L * 730, 10L, 20_000L, 4_000_000_000L}};
    static final String[] DESIGN_NAME = {"A", "B", "C", "D"};

    static void partReplay() {
        int[] kind = new int[200_000];
        int events = 0;
        for (int machine = 0; machine < 12; machine++)
            for (int hour = 0; hour < 730; hour++) kind[events++] = COMPUTE;
        for (int day = 0; day < 30; day++)
            for (int tb = 0; tb < 5; tb++)
                for (int gb = 0; gb < 1_000; gb++) kind[events++] = TRANSFER;
        long[] lineNano = new long[4];
        for (int e = 0; e < events; e++) lineNano[kind[e]] += PRICE_NANO[kind[e]];
        long computeCents = lineNano[COMPUTE] / NANO_PER_CENT, transferCents = lineNano[TRANSFER] / NANO_PER_CENT;
        long computeClosed = (PRICE_NANO[COMPUTE] / NANO_PER_CENT) * 730 * 12;
        long transferClosed = (PRICE_NANO[TRANSFER] / NANO_PER_CENT) * 5 * 1_000 * 30;
        need(computeCents == 87_600L && computeCents == computeClosed, "1a machines line " + computeCents + " cents, closed form " + computeClosed);
        need(transferCents == 1_350_000L && transferCents == transferClosed, "1b transfer line " + transferCents + " cents, closed form " + transferClosed);
        long ratio = transferCents * 100 / computeCents;
        need(transferCents > computeCents && ratio == 1_541L, "2 transfer line over machines line, hundredths: " + ratio);
        note("replay: " + c(events) + " metered events; machines " + c(computeCents) + " cents (" + dollars(lineNano[COMPUTE]) + " dollars), transfer " + c(transferCents) + " cents ("
                + dollars(lineNano[TRANSFER]) + " dollars), transfer is " + ratio / 100 + "." + String.format(Locale.ROOT, "%02d", ratio % 100) + " times the machines line");
        long binaryTb = PRICE_NANO[TRANSFER] * 5 * 1_024 * 30;
        note("unit sensitivity: with 1 TB = 1,024 GB the transfer line would be " + dollars(binaryTb) + " dollars instead of " + dollars(lineNano[TRANSFER])
                + "; the same line in floating-point dollars is " + (0.09 * 5 * 1_000 * 30) + " (not exactly 13,500)");
    }

    static int[] partDesigns() {
        long[] expectTotal = {14_851_000_000_000L, 15_075_900_000_000L, 100_951_900_000_000L, 3_276_900_000_000L};
        long bad = 0;
        for (int d = 0; d < DESIGN.length; d++) {
            long[] q = DESIGN[d];
            boolean same = BigDecimal.valueOf(bill(q), 9).compareTo(billExact(q)) == 0 && bill(q) == expectTotal[d];
            for (int i = 0; i < q.length; i++)
                same &= BigDecimal.valueOf(PRICE_NANO[i] * q[i], 9).compareTo(new BigDecimal(PRICE_TEXT[i]).multiply(BigDecimal.valueOf(q[i]))) == 0;
            if (!same) bad++;
        }
        need(bad == 0, "3 designs where the integer bill and the BigDecimal bill (or the hand total) differ: " + bad);

        int[] largest = new int[DESIGN.length];
        for (int d = 0; d < DESIGN.length; d++) {
            long[] lines = new long[4];
            for (int i = 0; i < 4; i++) lines[i] = PRICE_NANO[i] * DESIGN[d][i];
            largest[d] = argmax(lines);
            note("design " + DESIGN_NAME[d] + ": total " + dollars(bill(DESIGN[d])) + " dollars; lines machines " + dollars(lines[0]) + ", transfer " + dollars(lines[1]) + ", storage "
                    + dollars(lines[2]) + ", requests " + dollars(lines[3]) + "; largest " + LINE[largest[d]]);
        }
        need(Arrays.equals(largest, new int[]{TRANSFER, COMPUTE, STORAGE, REQUESTS}), "4 largest lines " + Arrays.toString(largest));
        return largest;
    }

    static void partHalving(int[] largest) {
        long[] expectSaving = {6_750_000_000_000L, 7_300_000_000_000L, 50_000_000_000_000L, 1_000_000_000_000L};
        long agree = 0, rawMatch = 0, wrongSaving = 0;
        for (int d = 0; d < DESIGN.length; d++) {
            long[] saving = new long[4];
            for (int i = 0; i < 4; i++) {
                long[] half = DESIGN[d].clone();
                half[i] = DESIGN[d][i] / 2;
                saving[i] = bill(DESIGN[d]) - bill(half);
            }
            int best = argmax(saving);
            if (best == largest[d]) agree++;
            if (saving[best] != expectSaving[d]) wrongSaving++;
            if (argmax(DESIGN[d]) == largest[d]) rawMatch++;
            note("design " + DESIGN_NAME[d] + ": halving the quantity behind " + LINE[best] + " saves " + dollars(saving[best]) + " dollars; the biggest raw quantity is behind " + LINE[argmax(DESIGN[d])]);
        }
        need(agree == 4 && wrongSaving == 0 && rawMatch == 1, "5 designs where the biggest saving is behind the largest line " + agree + ", wrong savings " + wrongSaving + ", designs where the biggest raw quantity is the largest line " + rawMatch);
    }

    static void partCrossover() {
        long machinesLine = PRICE_NANO[COMPUTE] * DESIGN[0][COMPUTE];
        long first = -1;
        for (long q = 0; q <= 100_000L; q++)
            if (PRICE_NANO[TRANSFER] * q > machinesLine) {
                first = q;
                break;
            }
        long byDivision = machinesLine / PRICE_NANO[TRANSFER] + 1;
        need(first == 9_734L && byDivision == 9_734L, "6 transfer passes machines at " + first + " GB by scan, " + byDivision + " by division");
        note("crossover: transfer passes the machines line of design A at " + c(first) + " GB a month, about " + String.format(Locale.ROOT, "%.2f", first / 30.0) + " GB a day; design A sends " + c(DESIGN[0][TRANSFER]) + " GB");
    }

    static final long[] PRICE7 = {100_000_000L, 90_000_000L, 20_000_000L, 500L, 90_000_000L, 100_000_000L, 90_000_000L};
    static final double[] DOLLAR7 = {0.10, 0.09, 0.02, 0.0000005, 0.09, 0.10, 0.09};
    static final String[] TEXT7 = {"0.10", "0.09", "0.02", "0.0000005", "0.09", "0.10", "0.09"};
    static final long[] QTY7 = {8_760L, 150_000L, 20_000L, 150_000_000L, 10L, 3L, 1L};
    static final long[] nano7 = new long[7];
    static final double[] dollar7 = new double[7];
    static long orderings = 0;
    static final Set<Long> intTotals = new HashSet<>();
    static final Map<Double, Integer> dblTotals = new HashMap<>();

    static void walk(int k, int[] order) {
        if (k == order.length) {
            long t = 0;
            double s = 0.0;
            for (int i : order) {
                t += nano7[i];
                s += dollar7[i];
            }
            orderings++;
            intTotals.add(t);
            dblTotals.merge(s, 1, Integer::sum);
            return;
        }
        for (int i = k; i < order.length; i++) {
            int tmp = order[k];
            order[k] = order[i];
            order[i] = tmp;
            walk(k + 1, order);
            tmp = order[k];
            order[k] = order[i];
            order[i] = tmp;
        }
    }

    static void partOrder() {
        BigDecimal exact = BigDecimal.ZERO;
        for (int i = 0; i < 7; i++) {
            nano7[i] = PRICE7[i] * QTY7[i];
            dollar7[i] = DOLLAR7[i] * QTY7[i];
            exact = exact.add(new BigDecimal(TEXT7[i]).multiply(BigDecimal.valueOf(QTY7[i])));
        }
        walk(0, new int[]{0, 1, 2, 3, 4, 5, 6});
        boolean oneTotal = intTotals.size() == 1 && intTotals.contains(14_852_290_000_000L) && exact.compareTo(BigDecimal.valueOf(14_852_290_000_000L, 9)) == 0;
        need(orderings == 5_040L && oneTotal && 14_852_290_000_000L / NANO_PER_CENT == 1_485_229L && 14_852_290_000_000L % NANO_PER_CENT == 0,
                "7 orderings " + orderings + ", distinct integer totals " + intTotals.size());
        Integer low = dblTotals.get(14852.289999999999), high = dblTotals.get(14852.29);
        need(dblTotals.size() == 2 && low != null && high != null && low == 3_388 && high == 1_652,
                "8 floating-point totals " + dblTotals.size() + ", counts " + low + " and " + high);
        note("order: all " + c(orderings) + " orderings of seven lines give " + dollars(14_852_290_000_000L) + " dollars in integers; in floating-point dollars " + dblTotals.size()
                + " different totals appear (" + low + " orderings give 14852.289999999999, " + high + " give 14852.29)");
    }

    public static void main(String[] args) {
        partReplay();
        int[] largest = partDesigns();
        partHalving(largest);
        partCrossover();
        partOrder();
        System.out.println("OK B-metered-bill checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
