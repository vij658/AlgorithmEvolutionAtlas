// V1 · 2026-12-22 19:41 CST
import java.util.*;

/*
 * Referee for B-queue: producers add to the back and consumers take from the front; the backlog changes by arrivals minus service each second and drains only if service is the larger, in backlog / (service -
 * arrival) seconds; a new message waits backlog / service rate and the oldest has waited backlog / arrival rate, so the age and not the length is the number to watch; a message can be repeated on its way, so a consumer
 * must expect to see one twice; near full load the wait is 1 / (1 - busy) service times. For a minute 2,000 requests a second arrive and the workers do 1,200 (backlog 48,000); DR-020 drains 3,600,000 against 1,200
 * arriving at 2,000 a second in 75 minutes and DR-145 has a new message wait 1,800 s.
 * Model: a line is a FIFO of batches {second stamped, messages left}. In each whole second the arrivals are stamped and appended, then the service takes up to its rate from the front. The age is the distance in seconds
 * from the stamp of the front batch; the first message of a batch is served in the second its batch is first reached. The one-server numbers come from the stationary distribution of a queue with random arrivals and
 * service (weights rho^n summed and normalised, nothing assumed in advance).
 * Not run, and why: a random arrival process in whole seconds and a real consumer's visibility timeout (Q04 runs the one-server queue customer by customer and D02 the lossy call); the claims here are the rates, the ages
 * and the waits.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. The minute and on. Arrivals 2,000, service 1,200 from second 1. The backlog never clips, so it is 800 t at the end of second t: 48,000 at t = 60 with 120,000 arrived, 72,000 served, 48,000 waiting, none lost
 *     (arrived - served = backlog every second). At the end of second t message 1,200 t + 1 is at the front; it arrived in second ceil((1,200 t + 1) / 2,000), so the age in whole seconds is t minus that: 23 at t = 60 and 239 at
 *     t = 600, and for every t 2,000 x age <= backlog <= 2,000 x (age + 1) (backlog / arrival rate is 24 s at t = 60 and 240 s at t = 600). The first message of second s sits behind 800 (s - 1) others, so it is served in second
 *     s + floor(800 (s - 1) / 1,200) and waits floor(2 (s - 1) / 3) s: 40 s for s = 61 (48,000 / 1,200). Checked for s = 1 to 360, all served by second 600.
 *  b. After the minute, from 48,000 waiting: arrivals 1,000 a second leave 48,000 - 200 k, so the line is first empty at k = 240 (48,000 / 200, second 300); arrivals 1,200 leave it at 48,000 for 1,000 seconds; arrivals 1,300
 *     add 100 a second, 148,000 after 1,000 seconds.
 *  c. DR-020 and DR-145. 3,600,000 waiting before second 1, service 2,000, arrivals 1,200: 3,600,000 - 800 k waiting, first empty at k = 4,500 s, 75 minutes (at k = 4,499 it is 800 and 800 + 1,200 = 2,000). The first message of
 *     second s waits floor((3,600,000 - 800 (s - 1)) / 2,000) s: 1,800 s, 30 minutes, for s = 1, and 1,400, 900, 300 and 0 for s = 1,001, 2,251, 3,751 and 4,501.
 *  d. Same length, other age. Arrivals 200 and service 120 for 600 s also leave 48,000 waiting (80 t); message 72,001 is at the front, stamped ceil(72,001 / 200) = 361, so the age is 239 s against 23 s after the minute above: more
 *     than ten times the age for the same length, as 2,000 / 200 says.
 *  e. Repeats. 10,000 messages; a send whose acknowledgement is lost (message i with i mod 50 = 7) is sent again: 200 repeats, 10,200 in the line. A consumer that handles every delivery makes 10,200 effects, one that skips an
 *     id it has handled 10,000.
 *  f. One server. With busy fraction rho = 0.5, 0.9, 0.99, 0.999 the mean time in the system is 1 / (1 - rho) = 2, 10, 100, 1,000 service times (Little's law on the mean number rho / (1 - rho)), the mean wait before service
 *     rho / (1 - rho) = 1, 9, 99, 999 service times, and the line is empty a fraction 1 - rho = 0.5, 0.1, 0.01, 0.001 of the time (relative error under one part in a billion, the tail beyond 600,000 customers being below
 *     10^-260).
 */
public class BkQueue {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-queue " + why);
            System.exit(1);
        }
    }

    /** A line in whole seconds: a FIFO of batches {second stamped, messages left}. */
    static final class Line {
        final ArrayDeque<long[]> fifo = new ArrayDeque<>();
        final Map<Long, Long> firstServed = new HashMap<>();   // stamp -> second its first message was served
        long backlog = 0, arrived = 0, served = 0;

        void seed(long n, long stamp) {
            fifo.add(new long[]{stamp, n});
            backlog += n;
            arrived += n;
        }

        void second(long t, long arrivals, long service) {
            if (arrivals > 0) {
                fifo.add(new long[]{t, arrivals});
                backlog += arrivals;
                arrived += arrivals;
            }
            long left = Math.min(backlog, service);
            backlog -= left;
            served += left;
            while (left > 0) {
                long[] head = fifo.peek();
                firstServed.putIfAbsent(head[0], t);
                long take = Math.min(left, head[1]);
                head[1] -= take;
                left -= take;
                if (head[1] == 0) fifo.poll();
            }
        }

        long age(long t) { return fifo.isEmpty() ? 0 : t - fifo.peek()[0]; }
    }

    static Line minute() {
        Line l = new Line();
        for (int t = 1; t <= 60; t++) l.second(t, 2_000, 1_200);
        return l;
    }

    static boolean close(double a, double b) { return Math.abs(a - b) <= 1e-9 * Math.abs(b); }

    public static void main(String[] args) {
        // a. the minute and on
        Line burst = new Line();
        for (int t = 1; t <= 600; t++) {
            burst.second(t, 2_000, 1_200);
            long age = burst.age(t);
            need(burst.backlog == 800L * t, "the backlog at second " + t + " should be " + 800L * t + ", but " + burst.backlog);
            need(burst.arrived - burst.served == burst.backlog, "nothing should be lost at second " + t);
            need(2_000 * age <= burst.backlog && burst.backlog <= 2_000 * (age + 1), "at second " + t + " the age " + age + " should sit within one second below backlog / arrival rate");
            if (t == 60) need(burst.arrived == 120_000 && burst.served == 72_000 && burst.backlog == 48_000 && age == 23, "after the minute 120,000 arrived, 72,000 served, 48,000 waiting, the oldest 23 s old, but " + burst.arrived + ", " + burst.served + ", " + burst.backlog + ", " + age);
            if (t == 600) need(age == 239, "at second 600 the oldest should be 239 s old, but " + age);
        }
        for (long s = 1; s <= 360; s++) {
            long wait = burst.firstServed.get(s) - s;
            need(wait == 2 * (s - 1) / 3, "the first message of second " + s + " should wait " + 2 * (s - 1) / 3 + " s, but " + wait);
        }
        need(burst.firstServed.get(61L) - 61 == 40, "a message arriving after the minute should wait 48,000 / 1,200 = 40 s");
        notes.append("a. the minute: 800 t waiting, 48,000 at 60 s, oldest 23 s (backlog / arrival rate 24 s), a new message waits 40 s; at 600 s the oldest is 239 s old with nothing lost\n");

        // b. after the minute
        for (int variant = 0; variant < 3; variant++) {
            long rate = variant == 0 ? 1_000 : variant == 1 ? 1_200 : 1_300;
            Line l = minute();
            long emptyAt = -1;
            for (int k = 1; k <= 1_000; k++) {
                l.second(60 + k, rate, 1_200);
                if (variant == 0 && k < 240) need(l.backlog == 48_000 - 200L * k, "with 1,000 arriving the backlog after " + k + " s should be " + (48_000 - 200L * k) + ", but " + l.backlog);
                if (l.backlog == 0 && emptyAt < 0) emptyAt = k;
            }
            if (variant == 0) need(emptyAt == 240 && l.backlog == 0 && 48_000 / (1_200 - 1_000) == 240, "arrivals of 1,000 should empty the line after 240 s, but " + emptyAt);
            if (variant == 1) need(emptyAt == -1 && l.backlog == 48_000, "arrivals equal to the service should leave 48,000 for ever, but " + l.backlog + " and " + emptyAt);
            if (variant == 2) need(emptyAt == -1 && l.backlog == 148_000, "arrivals above the service should leave 148,000 after 1,000 s, but " + l.backlog);
        }
        notes.append("b. from 48,000 waiting: arrivals 1,000 empty it in 240 s; 1,200 leave it at 48,000; 1,300 grow it to 148,000 in 1,000 s\n");

        // c. DR-020 and DR-145
        Line big = new Line();
        big.seed(3_600_000, 0);
        long emptyBig = -1;
        for (long k = 1; k <= 4_600; k++) {
            big.second(k, 1_200, 2_000);
            long expect = k <= 4_500 ? 3_600_000 - 800 * k : 0;
            need(big.backlog == expect, "after " + k + " s the backlog should be " + expect + ", but " + big.backlog);
            if (big.backlog == 0 && emptyBig < 0) emptyBig = k;
        }
        need(emptyBig == 4_500 && emptyBig % 60 == 0 && emptyBig / 60 == 75, "DR-020: the line should first be empty after 4,500 s = 75 minutes, but " + emptyBig);
        long[] probes = {1, 1_001, 2_251, 3_751, 4_501};
        long[] expectWait = {1_800, 1_400, 900, 300, 0};
        for (int i = 0; i < probes.length; i++) {
            long s = probes[i];
            long wait = big.firstServed.get(s) - s;
            need(wait == expectWait[i] && wait == (3_600_000 - 800 * (s - 1)) / 2_000, "the first message of second " + s + " should wait " + expectWait[i] + " s, but " + wait);
        }
        need(expectWait[0] == 30 * 60 && 3_600_000 / 2_000 == 1_800, "DR-145: 1,800 s is 30 minutes");
        notes.append("c. 3,600,000 waiting, 2,000 served, 1,200 arriving: empty after 4,500 s (75 minutes); a new message at the start waits 1,800 s (30 minutes), 1,400 s, 900 s, 300 s later\n");

        // d. same length, other age
        Line slow = new Line();
        for (int t = 1; t <= 600; t++) slow.second(t, 200, 120);
        long ageSlow = slow.age(600), ageFast = minute().age(60);
        need(slow.backlog == 48_000 && minute().backlog == 48_000, "both lines should hold 48,000");
        need(ageSlow == 239 && ageFast == 23 && 200 * ageSlow <= 48_000 && 48_000 <= 200 * (ageSlow + 1), "the ages should be 239 s and 23 s, but " + ageSlow + " and " + ageFast);
        need(ageSlow > 10 * ageFast, "the same length should be more than ten times the age");
        notes.append("d. both lines hold 48,000: the oldest is 23 s old at 2,000 arriving a second and 239 s old at 200 a second\n");

        // e. repeats
        {
            ArrayDeque<Integer> line = new ArrayDeque<>();
            int repeats = 0;
            for (int i = 0; i < 10_000; i++) {
                line.add(i);
                if (i % 50 == 7) { line.add(i); repeats++; }      // the acknowledgement was lost, so the producer sends again
            }
            BitSet handled = new BitSet();
            int effectsAll = 0, effectsOnce = 0;
            for (int id : line) {
                effectsAll++;
                if (!handled.get(id)) { handled.set(id); effectsOnce++; }
            }
            need(repeats == 200 && line.size() == 10_200 && effectsAll == 10_200 && effectsOnce == 10_000, "200 repeats, 10,200 in the line, 10,200 effects against 10,000, but " + repeats + ", " + line.size() + ", " + effectsAll + ", " + effectsOnce);
            notes.append("e. 10,000 messages with 200 resent after a lost acknowledgement: 10,200 in the line; handling every one makes 10,200 effects, skipping handled ids 10,000\n");
        }

        // f. one server
        double[] rho = {0.5, 0.9, 0.99, 0.999};
        double[] expectTime = {2, 10, 100, 1_000}, expectBefore = {1, 9, 99, 999}, expectEmpty = {0.5, 0.1, 0.01, 0.001};
        for (int i = 0; i < rho.length; i++) {
            double w = 1, z = 0, l = 0;
            for (int n = 0; n <= 600_000; n++) { z += w; l += n * w; w *= rho[i]; }
            double empty = 1 / z, inSystem = l / z;
            double time = inSystem / rho[i];                       // Little's law, in service times
            double beforeService = (inSystem - (1 - empty)) / rho[i];
            need(close(time, expectTime[i]), "rho = " + rho[i] + ": the time in the system should be " + expectTime[i] + " service times, but " + time);
            need(close(beforeService, expectBefore[i]), "rho = " + rho[i] + ": the wait before service should be " + expectBefore[i] + " service times, but " + beforeService);
            need(close(empty, expectEmpty[i]), "rho = " + rho[i] + ": the line should be empty " + expectEmpty[i] + " of the time, but " + empty);
            notes.append("f. busy " + rho[i] + ": time in system " + String.format("%.4f", time) + " service times, wait before service " + String.format("%.4f", beforeService) + ", empty " + String.format("%.4f", empty) + " of the time\n");
        }

        System.out.println("OK B-queue checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
