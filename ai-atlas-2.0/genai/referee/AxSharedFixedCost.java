// V1 · 2026-12-23 14:38 CST
/* Model: a ledger. A pass is billed F once and c for every request, and the bill is split evenly; all sums are
 * exact integers, so a share is the fraction bill/b.
 * 1 the class equals the ledger share; 2 the share falls with b when F > 0 and is flat when F = 0; 3 it never
 * goes below c; 4 its distance from c is F/b, so it gets as close as wanted; 5 a broken variant that also
 * divides c by b goes below c; 6 the worked numbers of the page. */
import atlas.SharedFixedCost;

public class AxSharedFixedCost {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL A-shared-fixed-cost " + what); System.exit(1); }
        checks++;
    }

    public static void main(String[] args) {
        boolean brokenBelow = false;
        for (long f = 0; f <= 60; f += 3) {
            for (long c = 0; c <= 12; c++) {
                long bill = f;
                long prevBill = 0, prevB = 0;
                for (long b = 1; b <= 64; b++) {
                    bill += c;
                    double share = (double) bill / b;
                    check(Math.abs(SharedFixedCost.sharedFixedCost(f, c, b) - share) <= 1e-12 * Math.max(1, share),
                            "share f=" + f + " c=" + c + " b=" + b);
                    if (prevB > 0) {
                        long cross = bill * prevB - prevBill * b;    // sign of new share minus old share
                        check(f > 0 ? cross < 0 : cross == 0, "trend f=" + f + " b=" + b);
                    }
                    check(bill >= c * b, "below c");
                    check(bill - c * b == f, "gap times b is not F");
                    if ((double) f / b + (double) c / b < c) brokenBelow = true;
                    prevBill = bill;
                    prevB = b;
                }
            }
        }
        check(brokenBelow, "the variant that shares c was never below c");
        check(SharedFixedCost.sharedFixedCost(120, 3, 1) == 123, "page 1");
        check(SharedFixedCost.sharedFixedCost(120, 3, 4) == 33, "page 4");
        check(SharedFixedCost.sharedFixedCost(120, 3, 40) == 6, "page 40");
        check(SharedFixedCost.sharedFixedCost(120, 3, 120) == 4, "page 120");
        System.out.println("OK A-shared-fixed-cost checks=" + checks);
    }
}
