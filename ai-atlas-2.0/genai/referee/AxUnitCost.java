// V1 · 2026-12-23 14:39 CST
/* Model: a resource billed second by second. In a busy second it finishes a fixed number of units, in an idle
 * one none; the bill is paid either way. All sums are exact integers.
 * 1 bill over units equals the class at the average rate; 2 adding idle seconds raises the unit cost in the
 * ratio of all seconds to busy seconds; 3 a broken variant that bills busy seconds only does not see idle
 * time and disagrees; 4 the worked numbers of the page. */
import atlas.UnitCost;
import java.util.Random;

public class AxUnitCost {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL A-unit-cost " + what); System.exit(1); }
        checks++;
    }

    public static void main(String[] args) {
        Random rnd = new Random(12345L);
        boolean brokenDiffers = false;
        for (int run = 0; run < 4000; run++) {
            long c = 1 + rnd.nextInt(50), perBusy = 1 + rnd.nextInt(40);
            long busy = 1 + rnd.nextInt(30), idle = rnd.nextInt(30);
            long bill = 0, units = 0;
            for (long t = 0; t < busy + idle; t++) {
                bill += c;
                if (t < busy) units += perBusy;
            }
            double paid = (double) bill / units;
            double full = (double) c / perBusy;
            double got = UnitCost.unitCost(c, (double) units / (busy + idle));
            check(Math.abs(got - paid) <= 1e-12 * paid, "class, run " + run);
            // bill/units = (c/perBusy) * (all seconds / busy seconds), cross-multiplied
            check(bill * perBusy * busy == c * (busy + idle) * units, "idle ratio, run " + run);
            check(idle == 0 ? bill * perBusy == c * units : bill * perBusy > c * units, "idle did not raise the cost");
            if (idle > 0 && Math.abs(full - paid) > 1e-9) brokenDiffers = true;
        }
        check(brokenDiffers, "billing only busy seconds was not told apart");
        check(UnitCost.unitCost(6, 3) == 2, "page busy");
        check(UnitCost.unitCost(6, 1.5) == 4, "page half idle");
        System.out.println("OK A-unit-cost checks=" + checks);
    }
}
