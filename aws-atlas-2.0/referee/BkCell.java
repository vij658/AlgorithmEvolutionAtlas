// V1 · 2026-12-22 18:02 CST
import java.util.*;

/*
 * Referee for B-cell: tenants split over N complete copies of a service, what one failed cell reaches, a poisonous tenant, a bad change deployed one cell at a time,
 * moving a tenant, the number of cells for a given load, and the parts the cells share.
 * Model: 100,000 tenants numbered 0 to 99,999; a tenant's cell is a 64-bit mixing hash of its number taken modulo the number of cells N (a good hash is assumed to behave like
 * a fair random draw, and this is what the 6-standard-deviation bounds test); a router keeps the map from tenant to cell. A request from a tenant fails when its cell is down.
 * Not run, and why: whether a real cell shares nothing underneath (that is a design review, not a program), and what a real router costs.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Balance. For N = 1, 2, 5, 10, 20, 50 the cell sizes add up to 100,000 and every tenant sits in exactly one cell (a count of memberships per tenant). Each size lies within
 *     6 x sqrt(100,000 x (1/N) x (1 - 1/N)) of 100,000 / N; for N = 20 that is 6 x 68.92 = 413.5 of 5,000, so no cell holds more than 5,413 tenants.
 *  b. One failed cell. The share of tenants whose requests fail when cell i is down is its size over 100,000: exactly 1/N on average (the sizes sum to 100,000), 5 percent for 20 cells
 *     (DR-091), never above 5.42 percent; failing each of the 20 cells in turn fails every tenant in exactly one of the 20 runs. One cell (a single fleet) reaches 100 percent.
 *  c. A poisonous tenant. Its 1,000 requests each kill the cell that takes them; they all reach one cell, the cell of the tenant, and no other. Afterwards the tenants that fail are
 *     the members of that cell (at most 5,413) and the other tenants' requests all succeed; with one cell all 100,000 fail.
 *  d. One cell at a time. A bad change deployed to the first k of 20 cells reaches k/20 of the tenants, within 6 x sqrt((k/20) x (1 - k/20) / 100,000) of it (k = 1, 2, 5, 10: 5, 10, 25,
 *     50 percent), and exactly all of them for k = 20; detected after the first cell it reaches at most 5.42 percent.
 *  e. Moving a tenant. With the router's map, moving tenant 12,345 to another cell changes exactly one entry and the two sizes by one. Adding a 21st cell: the map is untouched, 0
 *     of the 100,000 move; routing by hash modulo the number of cells instead moves 20/21 of the tenants: exactly 400,000 of 420,000 numbered 0 to 419,999 when the hash is the number
 *     itself (the numbers repeat every 420), and 100,000 x 20/21 = 95,238 within 6 x sqrt(100,000 x (20/21) x (1/21)) = 404 for the mixing hash.
 *  f. Cells for a load (DR-092). 1,300,000 customers, a tested cap of 50,000 and a fill of 0.8 (40,000 a cell): filling a cell up to 40,000 and then opening the next takes 32.5 cells, so 33,
 *     the last holding 20,000, and no cell above 40,000. Twenty fixed cells would hold 65,000 each, 15,000 over the cap. Hash placement over 33 cells: the busiest cell is at most
 *     1,300,000 / 33 + 6 x sqrt(1,300,000 x (1/33) x (32/33)) = 39,394 + 1,173 = 40,567, over the 40,000 target but under the cap.
 *  g. Shared parts. With 20 cells, a router and one shared store, failing one cell reaches at most 5.42 percent, failing the router or the shared store reaches 100 percent: 2 parts of 22
 *     reach every tenant; the worst single failure is 100 percent however many cells there are, and at most 5.42 percent only when nothing is shared.
 */
public class BkCell {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument
    static final int TENANTS = 100_000;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-cell " + why);
            System.exit(1);
        }
    }

    static long mix(long x) {                                  // the finalizer of a well-known 64-bit hash
        x ^= x >>> 33;
        x *= 0xff51afd7ed558ccdL;
        x ^= x >>> 33;
        x *= 0xc4ceb9fe1a85ec53L;
        x ^= x >>> 33;
        return x;
    }

    static int cellOf(long tenant, int cells) {
        return (int) Long.remainderUnsigned(mix(tenant + 0x9E3779B97F4A7C15L), cells);
    }

    static int[] assign(int tenants, int cells) {
        int[] map = new int[tenants];
        for (int t = 0; t < tenants; t++) map[t] = cellOf(t, cells);
        return map;
    }

    static int[] sizes(int[] map, int cells) {
        int[] c = new int[cells];
        for (int cell : map) c[cell]++;
        return c;
    }

    static double sd(long n, double p) { return Math.sqrt(n * p * (1 - p)); }

    public static void main(String[] args) {
        // a. balance
        int[] cellCounts = {1, 2, 5, 10, 20, 50};
        int[] map20 = null, size20 = null;
        for (int n : cellCounts) {
            int[] map = assign(TENANTS, n);
            int[] size = sizes(map, n);
            int sum = 0, memberships = 0;
            int[] listed = new int[TENANTS];
            for (int cell = 0; cell < n; cell++) {
                sum += size[cell];
                for (int t = 0; t < TENANTS; t++) if (map[t] == cell) { listed[t]++; memberships++; }
                double bound = 6 * sd(TENANTS, 1.0 / n);
                need(Math.abs(size[cell] - (double) TENANTS / n) <= bound + 1e-9, n + " cells: cell " + cell + " holds " + size[cell] + ", which should be within " + bound + " of " + (double) TENANTS / n);
            }
            need(sum == TENANTS && memberships == TENANTS, n + " cells: the sizes should add up to 100,000");
            for (int t = 0; t < TENANTS; t++) need(listed[t] == 1, "tenant " + t + " should be in exactly one cell");
            if (n == 20) { map20 = map; size20 = size; }
        }
        int maxSize20 = 0;
        for (int s : size20) maxSize20 = Math.max(maxSize20, s);
        need(maxSize20 <= 5_413, "with 20 cells no cell should hold more than 5,413 tenants, but " + maxSize20);
        notes.append("balance: 20 cells hold " + Arrays.stream(size20).min().getAsInt() + " to " + maxSize20 + " tenants (mean 5,000, bound 5,413)\n");

        // b. one failed cell
        double worstShare = 0;
        int[] failedInRuns = new int[TENANTS];
        for (int down = 0; down < 20; down++) {
            int fail = 0;
            for (int t = 0; t < TENANTS; t++) if (map20[t] == down) { fail++; failedInRuns[t]++; }
            need(fail == size20[down], "failing cell " + down + " should fail exactly its " + size20[down] + " tenants");
            worstShare = Math.max(worstShare, fail / (double) TENANTS);
        }
        for (int t = 0; t < TENANTS; t++) need(failedInRuns[t] == 1, "tenant " + t + " should fail in exactly one of the 20 runs");
        need(worstShare <= 0.0542 && 100.0 / 20 == 5, "the worst failed cell should reach at most 5.42 percent, but " + worstShare * 100);
        for (int n : cellCounts) {
            int[] size = sizes(assign(TENANTS, n), n);
            long sum = 0;
            int max = 0;
            for (int s : size) { sum += s; max = Math.max(max, s); }
            need(sum == TENANTS && sum * 1.0 / n / TENANTS == 1.0 / n, n + " cells: the mean share one failed cell reaches should be exactly 1/" + n);
            need(n != 1 || max == TENANTS, "one cell should reach 100 percent");
            need(max / (double) TENANTS <= 1.0 / n + 6 * sd(TENANTS, 1.0 / n) / TENANTS + 1e-12, n + " cells: the worst cell should be within 6 sd of 1/" + n);
        }
        notes.append("one failed cell: worst share with 20 cells " + String.format(Locale.ROOT, "%.3f", worstShare * 100) + " percent (mean 5); with one cell 100 percent\n");

        // c. a poisonous tenant
        for (int n : new int[]{1, 20}) {
            int[] map = n == 20 ? map20 : assign(TENANTS, 1);
            int[] size = sizes(map, n);
            boolean[] down = new boolean[n];
            int poison = 777;
            Set<Integer> reached = new HashSet<>();
            for (int i = 0; i < 1_000; i++) {
                int cell = map[poison];                      // the router sends each request to the tenant's own cell
                reached.add(cell);
                down[cell] = true;                           // a poisonous request kills the cell that takes it
            }
            need(reached.size() == 1 && reached.contains(map[poison]), n + " cells: the poison tenant's requests should reach exactly one cell");
            int failing = 0, ok = 0;
            for (int t = 0; t < TENANTS; t++) {
                if (down[map[t]]) failing++; else ok++;
                if (map[t] != map[poison]) need(!down[map[t]], "tenant " + t + " outside the poison tenant's cell should succeed");
            }
            need(failing == size[map[poison]] && failing + ok == TENANTS, n + " cells: the failing tenants should be exactly the members of one cell");
            need(n == 1 ? failing == TENANTS : failing <= 5_413 && ok >= TENANTS - 5_413, "with " + n + " cells the poison tenant should take down " + (n == 1 ? "all" : "at most 5,413") + " tenants, but " + failing);
            notes.append("poison tenant with " + n + " cell" + (n == 1 ? "" : "s") + ": " + failing + " tenants fail, " + ok + " are fine\n");
        }

        // d. one cell at a time
        int exposed = 0, upTo = 0;
        for (int k = 1; k <= 20; k++) {
            exposed += size20[k - 1];
            if (k == 1 || k == 2 || k == 5 || k == 10 || k == 20) {
                double p = k / 20.0;
                double bound = k == 20 ? 0 : 6 * sd(TENANTS, p) / TENANTS;
                need(Math.abs(exposed / (double) TENANTS - p) <= bound + 1e-12, "a bad change in " + k + " of 20 cells should reach " + p * 100 + " percent, but " + exposed * 100.0 / TENANTS);
            }
            if (k == 20) upTo = exposed;
        }
        need(upTo == TENANTS, "deployed to all 20 cells the change should reach every tenant");
        need(size20[0] / (double) TENANTS <= 0.0542, "detected after the first cell the change should reach at most 5.42 percent");
        notes.append("one cell at a time: the first cell reaches " + String.format(Locale.ROOT, "%.2f", size20[0] * 100.0 / TENANTS) + " percent; all 20 reach 100\n");

        // e. moving a tenant, adding a cell
        int[] moved = map20.clone();
        int tenant = 12_345, from = map20[tenant], to = (from + 7) % 20;
        moved[tenant] = to;
        int diffs = 0;
        for (int t = 0; t < TENANTS; t++) if (moved[t] != map20[t]) diffs++;
        int[] size20b = sizes(moved, 20);
        boolean sizesOk = true;
        for (int c = 0; c < 20; c++) {
            int expected = size20[c] + (c == to ? 1 : 0) - (c == from ? 1 : 0);
            if (size20b[c] != expected) sizesOk = false;
        }
        need(diffs == 1 && sizesOk, "moving one tenant should change exactly one entry and two sizes by one, but " + diffs);
        int[] grown = Arrays.copyOf(map20, TENANTS + 10_000);                // 10,000 new tenants go to the new cell 20 only
        for (int t = TENANTS; t < grown.length; t++) grown[t] = 20;
        int changedOld = 0;
        for (int t = 0; t < TENANTS; t++) if (grown[t] != map20[t]) changedOld++;
        need(changedOld == 0, "adding a cell with a map should move none of the existing tenants, but " + changedOld);
        int movedByModulo = 0, movedIdentity = 0;
        for (int t = 0; t < 420_000; t++) if (t % 20 != t % 21) movedIdentity++;
        need(movedIdentity == 400_000, "numbers modulo 20 against modulo 21 should differ for exactly 400,000 of 420,000, but " + movedIdentity);
        for (int t = 0; t < TENANTS; t++) if (cellOf(t, 20) != cellOf(t, 21)) movedByModulo++;
        double expectedMoved = TENANTS * 20.0 / 21;
        need(Math.abs(movedByModulo - expectedMoved) <= 6 * sd(TENANTS, 20.0 / 21), "routing by hash modulo the number of cells should move about 95,238 tenants, but " + movedByModulo);
        notes.append("moving: one tenant changes 1 entry; a 21st cell with a map moves 0, with hash modulo " + movedByModulo + " of 100,000 move (expected " + (long) expectedMoved + ")\n");

        // f. cells for a load
        long customers = 1_300_000, cap = 50_000, target = cap * 4 / 5;
        List<Long> loads = new ArrayList<>();
        loads.add(0L);
        for (long c = 0; c < customers; c++) {
            int last = loads.size() - 1;
            if (loads.get(last) >= target) { loads.add(0L); last++; }
            loads.set(last, loads.get(last) + 1);
        }
        long maxLoad = 0;
        for (long l : loads) maxLoad = Math.max(maxLoad, l);
        need(loads.size() == 33 && maxLoad == 40_000 && loads.get(32) == 20_000, "filling cells to 40,000 should take 33 cells with the last at 20,000, but " + loads.size() + ", " + maxLoad + ", " + loads.get(loads.size() - 1));
        need(maxLoad < cap && customers / 20 == 65_000 && customers / 20 - cap == 15_000, "twenty fixed cells should hold 65,000 each, 15,000 over the cap");
        need(33 * target >= customers && 32 * target < customers, "33 cells should be the least that hold the customers at 80 percent fill");
        int[] hashed = new int[33];
        for (long c = 0; c < customers; c++) hashed[cellOf(c, 33)]++;
        int hashMax = 0;
        for (int h : hashed) hashMax = Math.max(hashMax, h);
        double hashBound = customers / 33.0 + 6 * sd(customers, 1.0 / 33);
        need(hashMax <= hashBound && hashMax < cap, "over 33 cells by hash the busiest should hold at most " + hashBound + " and stay under the cap, but " + hashMax);
        notes.append("cells for 1,300,000 customers: " + loads.size() + "; by hash over 33 cells the busiest holds " + hashMax + " (bound " + (long) hashBound + ", target 40,000, cap 50,000)\n");

        // g. shared parts
        int components = 20 + 2;                                              // 20 cell parts, the router and one shared store
        int reachAll = 0;
        double worstCell = 0, worstOverall = 0;
        for (int comp = 0; comp < components; comp++) {
            long reach = comp < 20 ? size20[comp] : TENANTS;                 // the router and the shared store sit under every tenant
            if (reach == TENANTS) reachAll++;
            if (comp < 20) worstCell = Math.max(worstCell, reach / (double) TENANTS);
            worstOverall = Math.max(worstOverall, reach / (double) TENANTS);
        }
        need(reachAll == 2 && worstOverall == 1.0 && worstCell <= 0.0542, "2 of 22 parts should reach every tenant and the worst cell part at most 5.42 percent");
        notes.append("shared parts: " + reachAll + " of " + components + " parts reach all tenants; the worst cell part reaches " + String.format(Locale.ROOT, "%.2f", worstCell * 100) + " percent\n");

        System.out.println("OK B-cell checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
