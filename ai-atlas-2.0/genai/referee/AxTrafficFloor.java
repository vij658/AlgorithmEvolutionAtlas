// V1 · 2026-12-23 14:37 CST
/* Model: a machine run tick by tick. Per tick it reads at most m bytes and does at most r operations, and it
 * may only do the operations whose share of the data has arrived. All counts are integers.
 * 1 no schedule, greedy or randomly idle, beats the floor; 2 the greedy one comes within one tick of it, so
 * the floor is not loose; 3 reading all first stays between the floor and twice the floor (in whole ticks);
 * 4 the larger side is the one whose rate shortens the run; 5 a broken rule (add the two times) is rejected. */
import atlas.TrafficFloor;
import java.util.Random;

public class AxTrafficFloor {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL A-traffic-floor " + what); System.exit(1); }
        checks++;
    }

    /** Ticks to finish. busy: chance in tenths that a port works in a tick (10 = always). */
    static long run(long w, long q, long r, long m, Random rnd, int busy) {
        long read = 0, done = 0, t = 0;
        while (read < q || done < w) {
            t++;
            if (rnd.nextInt(10) < busy) read = Math.min(q, read + m);
            long ready = q == 0 ? w : w * read / q;
            if (rnd.nextInt(10) < busy) done = Math.min(ready, done + r);
        }
        return t;
    }

    static long ceil(long a, long b) { return (a + b - 1) / b; }

    public static void main(String[] args) {
        Random rnd = new Random(12345L);
        boolean sumRuleBeaten = false;
        for (int i = 0; i < 3000; i++) {
            long w = 1 + rnd.nextInt(400), q = 1 + rnd.nextInt(400), r = 1 + rnd.nextInt(20), m = 1 + rnd.nextInt(20);
            double floor = TrafficFloor.trafficFloor(w, q, r, m);
            long whole = Math.max(ceil(w, r), ceil(q, m));
            check(floor == Math.max((double) w / r, (double) q / m), "value");
            long greedy = run(w, q, r, m, rnd, 10);
            long idle = run(w, q, r, m, rnd, 7);
            check(greedy >= floor && idle >= floor, "a schedule beat the floor w=" + w + " q=" + q);
            // whole ticks: when fewer than r operations are ready the machine can lose part of one tick
            check(greedy <= whole + 1, "floor is loose w=" + w + " q=" + q + " r=" + r + " m=" + m);
            long serial = ceil(q, m) + ceil(w, r);
            check(serial >= whole && serial <= 2 * whole, "read-then-compute out of range");
            if (greedy < (double) w / r + (double) q / m) sumRuleBeaten = true;
        }
        check(sumRuleBeaten, "the add-the-times rule was never beaten");

        // page numbers: 2000 operations, 8000 bytes, 100 operations and 200 bytes per tick
        check(TrafficFloor.trafficFloor(2000, 8000, 100, 200) == 40, "page floor");
        check(TrafficFloor.limit(2000, 8000, 100, 200).equals("memory"), "page limit");
        check(run(2000, 8000, 100, 200, rnd, 10) == 40, "page run");
        check(run(2000, 8000, 200, 200, rnd, 10) == 40, "faster arithmetic changed a memory-limited step");
        check(run(2000, 8000, 100, 400, rnd, 10) == 20, "faster memory did not halve it");
        check(TrafficFloor.limit(8000, 2000, 100, 200).equals("arithmetic"), "other side");
        check(TrafficFloor.limit(100, 200, 100, 200).equals("both"), "tie");
        System.out.println("OK A-traffic-floor checks=" + checks);
    }
}
