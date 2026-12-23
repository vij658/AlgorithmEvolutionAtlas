// V1 · 2026-12-22 19:14 CST
import java.math.BigInteger;
import java.util.*;

/*
 * Referee for B-pub-sub: the publisher sends one event to a topic and is done; the topic puts a copy in a queue per subscriber, so each works at its own pace and fails on its own; a new
 * subscriber joins without touching the publisher; a filter on attributes sends each only what it cares about. One event becomes n deliveries, each subscriber's stream is at-least-once,
 * and nothing orders events across subscribers. Four required calls at 99.9 percent each give 0.999 to the power 4, 99.6 percent (DR-144), where one publish gives 99.9.
 * Model: a topic holds subscriptions (each with an optional filter on the event type) and counts publish calls and deliveries; the publisher is one method that calls publish and never names
 * a subscriber. A lane is one subscriber's queue in whole seconds: it serves one message every `period` seconds, and a poison message at its head is retried forever with nothing behind it moving.
 * Not run, and why: what one delivery costs and what a real topic does about retries and ordering; the page's claims are the product, the counts and the order.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Required calls. For n = 1 to 6 every one of the 2^n outcomes of n calls is listed; a call that succeeds weighs 999 and one that fails weighs 1, out of 1,000. All weights add to 1,000^n, and
 *     the outcome where every call succeeds weighs 999^n: 999; 998,001; 997,002,999; 996,005,996,001; 995,009,990,004,999; 994,014,980,014,994,001, that is 99.9, 99.8, 99.7, 99.6, 99.5, 99.4
 *     percent to one decimal. For n = 4 that is 996,005,996,001 over 10^12: 99.6005996 percent (DR-144; 996,005,996 in units of a ten-millionth of a percent), and the failures are 3,994,003,999
 *     over 10^12, 3,994 whole orders in a million, against 1,000 in a million for the one publish. With a topic the publisher makes 1 call an event whatever the number of subscribers, so its
 *     weight stays 999 of 1,000; calling k subscribers directly needs k calls and weighs the n = k figure above.
 *  b. Fan-out. 10,000 events, event i of type i mod 4 (0 created, 1 paid, 2 shipped, 3 cancelled: 2,500 of each). billing takes paid and cancelled: 5,000; shipping takes paid: 2,500; email takes
 *     created, shipped and cancelled: 7,500; analytics takes all: 10,000. That is 25,000 deliveries, 2.5 an event, against 4 x 10,000 = 40,000 with no filter, 15,000 fewer (37.5 percent). The
 *     publisher makes 10,000 publish calls either way. An unfiltered fifth subscriber joins at event 5,000 through the topic: it gets 5,000, the other four get what they got before, deliveries are
 *     30,000, publish calls stay 10,000, and the same publisher method runs both halves. k unfiltered subscribers over 1,000 events get k x 1,000 deliveries for k = 1 to 10 and the publisher makes
 *     1,000 calls.
 *  c. Pace. One event is published each second at seconds 1 to 1,000. F serves one a second, S one every second second (even seconds), P one a second but is stuck on event 300. At second 1,000:
 *     F has done 1,000 (event e at second e, no waiting) with 0 waiting; S has done 500 (event e at second 2 e) with 500 waiting, and its backlog at second t is ceil(t / 2), 5, 50, 500 at 10, 100,
 *     1,000; P has done 299 with 701 waiting (events 300 to 1,000). F's seconds are the same in a run with F alone. When events stop at second 1,000, S has 500 - (t - 1,000) / 2 waiting at second t
 *     (whole seconds): 250 at second 1,500 and none at 2,000; P never moves. The publisher has been told 1,000 times that its event is published; done by all three are events 1 to 299, so 701 of
 *     those told "published" are not done. Calling F and S directly and waiting for the slower (2 s a call), the publisher finishes 500 events in 1,000 seconds; with the topic it finishes 1,000.
 *  d. Streams. 10,000 events to four subscribers; subscriber j does not acknowledge the first delivery of event i when i mod m = r, with (m, r) = (50, 7), (100, 33), (200, 150) and none for the
 *     fourth. Duplicates are 200, 100, 50 and 0; deliveries 10,200, 10,100, 10,050 and 10,000, 40,350 in all; every event reaches every subscriber at least once. A handler that runs on every delivery
 *     makes as many effects as deliveries; one that skips an id it has handled makes 10,000 each.
 *  e. No order across subscribers. paid is published at second 0 and shipped at second 2. billing hands over a message d_B seconds after it was published and shipping d_S seconds after, each from 1
 *     to 10 (100 pairs, all tried). Shipping's handling of shipped is before billing's handling of paid when 2 + d_S < d_B: 1 + 2 + ... + 7 = 28 pairs (d_B = 4 to 10); in the same second when
 *     2 + d_S = d_B: 8 pairs (d_B = 3 to 10); after it in 10 + 10 + 9 + 8 + 7 + 6 + 5 + 4 + 3 + 2 = 64 pairs. In each queue on its own paid is handled before shipped for all 100 pairs.
 */
public class BkPubSub {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-pub-sub " + why);
            System.exit(1);
        }
    }

    /** All 2^n outcomes of n required calls; a call that succeeds weighs 999, one that fails weighs 1, out of 1,000. Returns {the weights added, the weight of the outcome where every call succeeds}. */
    static long[] outcomes(int n) {
        long total = 0, allOk = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            long w = 1;
            for (int c = 0; c < n; c++) w *= (mask >> c & 1) != 0 ? 999 : 1;
            total += w;
            if (mask == (1 << n) - 1) allOk += w;
        }
        return new long[]{total, allOk};
    }

    /** A subscription: an optional filter on the event type (0 created, 1 paid, 2 shipped, 3 cancelled). */
    static final class Sub {
        final boolean[] wants;
        int delivered = 0;
        Sub(boolean... wants) { this.wants = wants.length == 0 ? null : wants; }
    }

    static final class Topic {
        final List<Sub> subs = new ArrayList<>();
        long publishCalls = 0, deliveries = 0;
        void subscribe(Sub s) { subs.add(s); }
        void publish(int type) {
            publishCalls++;
            for (Sub s : subs) if (s.wants == null || s.wants[type]) { s.delivered++; deliveries++; }
        }
    }

    /** The publisher: one publish call per event and nothing else; it never names a subscriber. */
    static void publisher(Topic topic, int from, int to) {
        for (int i = from; i < to; i++) topic.publish(i % 4);
    }

    /** One subscriber's queue in whole seconds: serves one message every `period` seconds; a poison message at the head is retried every time and never succeeds, and nothing behind it moves. */
    static final class Lane {
        final int period, poison;
        final ArrayDeque<Integer> queue = new ArrayDeque<>();
        final int[] doneAt, backlogAt;
        Lane(int period, int poison, int events, int end) {
            this.period = period;
            this.poison = poison;
            doneAt = new int[events + 1];
            backlogAt = new int[end + 1];
        }
        void serve(int t) {
            if (t % period != 0 || queue.isEmpty()) return;
            int head = queue.peek();
            if (head == poison) return;
            queue.poll();
            doneAt[head] = t;
        }
    }

    /** Event t is published at second t (t = 1 to events) to every lane; each lane then serves for the second; the run goes on to second end. */
    static void run(int events, int end, Lane... lanes) {
        for (int t = 1; t <= end; t++) {
            if (t <= events) for (Lane l : lanes) l.queue.add(t);
            for (Lane l : lanes) { l.serve(t); l.backlogAt[t] = l.queue.size(); }
        }
    }

    static int doneBy(Lane l, int t) {
        int n = 0;
        for (int e = 1; e < l.doneAt.length; e++) if (l.doneAt[e] > 0 && l.doneAt[e] <= t) n++;
        return n;
    }

    /** One subscriber's queue with a fixed delay: a message is ready `latency` seconds after it was published and the queue hands over its head when that is ready. Returns the second each message was handled. */
    static int[] delayedLane(int latency, int[] publishedAt) {
        ArrayDeque<int[]> q = new ArrayDeque<>();          // {message, second it is ready}
        int[] handled = new int[publishedAt.length];
        for (int t = 0; t <= 30; t++) {
            for (int m = 0; m < publishedAt.length; m++) if (publishedAt[m] == t) q.add(new int[]{m, t + latency});
            if (!q.isEmpty() && q.peek()[1] <= t) handled[q.poll()[0]] = t;
        }
        return handled;
    }

    public static void main(String[] args) {
        // a. required calls
        long[] expectAll = {999L, 998_001L, 997_002_999L, 996_005_996_001L, 995_009_990_004_999L, 994_014_980_014_994_001L};
        long[] expectTotal = {1_000L, 1_000_000L, 1_000_000_000L, 1_000_000_000_000L, 1_000_000_000_000_000L, 1_000_000_000_000_000_000L};
        int[] expectTenths = {999, 998, 997, 996, 995, 994};
        for (int n = 1; n <= 6; n++) {
            long[] o = outcomes(n);
            need(o[0] == expectTotal[n - 1], "n = " + n + ": the weights of all outcomes should add to " + expectTotal[n - 1] + ", but " + o[0]);
            need(o[1] == expectAll[n - 1], "n = " + n + ": the outcome where every call succeeds should weigh " + expectAll[n - 1] + ", but " + o[1]);
            BigInteger tenths = BigInteger.valueOf(o[1]).multiply(BigInteger.valueOf(2_000)).add(BigInteger.valueOf(o[0])).divide(BigInteger.valueOf(o[0]).multiply(BigInteger.TWO));
            need(tenths.intValueExact() == expectTenths[n - 1], "n = " + n + ": the percent to one decimal should be " + expectTenths[n - 1] + " tenths, but " + tenths);
        }
        long[] four = outcomes(4), one = outcomes(1);
        need(four[1] / 1_000 == 996_005_996L, "DR-144: four required calls should give 99.6005996 percent, but " + four[1] / 1_000);
        need((four[0] - four[1]) / 1_000_000 == 3_994, "four required calls should fail 3,994 times in a million, but " + (four[0] - four[1]) / 1_000_000);
        need((one[0] - one[1]) * 1_000_000 / one[0] == 1_000, "one publish should fail 1,000 times in a million");
        notes.append("a. four required calls: " + four[1] + " over " + four[0] + " (99.6005996 percent), 3,994 failures in a million; one publish 99.9 percent, 1,000 in a million\n");

        // b. fan-out
        final boolean[] billingWants = {false, true, false, true}, shippingWants = {false, true, false, false}, emailWants = {true, false, true, true};
        long[] expectDelivered = {5_000, 2_500, 7_500, 10_000};
        Topic filtered = new Topic();
        Sub billing = new Sub(billingWants), shipping = new Sub(shippingWants), email = new Sub(emailWants), analytics = new Sub();
        for (Sub s : new Sub[]{billing, shipping, email, analytics}) filtered.subscribe(s);
        publisher(filtered, 0, 10_000);
        Sub[] four4 = {billing, shipping, email, analytics};
        for (int j = 0; j < 4; j++) need(four4[j].delivered == expectDelivered[j], "subscriber " + j + " should get " + expectDelivered[j] + " deliveries, but " + four4[j].delivered);
        need(filtered.deliveries == 25_000 && filtered.publishCalls == 10_000, "filtered: 25,000 deliveries and 10,000 publish calls, but " + filtered.deliveries + " and " + filtered.publishCalls);
        Topic open = new Topic();
        for (int j = 0; j < 4; j++) open.subscribe(new Sub());
        publisher(open, 0, 10_000);
        need(open.deliveries == 40_000 && open.publishCalls == 10_000 && 40_000 - filtered.deliveries == 15_000 && (40_000 - filtered.deliveries) * 8 == 40_000 * 3, "no filter: 40,000 deliveries, 15,000 more, 37.5 percent of them");
        Topic joined = new Topic();
        Sub b2 = new Sub(billingWants), s2 = new Sub(shippingWants), e2 = new Sub(emailWants), a2 = new Sub(), audit = new Sub();
        for (Sub s : new Sub[]{b2, s2, e2, a2}) joined.subscribe(s);
        publisher(joined, 0, 5_000);
        joined.subscribe(audit);                 // the topic is changed from outside; the publisher method below is the same code
        publisher(joined, 5_000, 10_000);
        Sub[] after = {b2, s2, e2, a2};
        for (int j = 0; j < 4; j++) need(after[j].delivered == four4[j].delivered, "a subscriber joining should change nothing for subscriber " + j);
        need(audit.delivered == 5_000 && joined.deliveries == 30_000 && joined.publishCalls == 10_000, "the joiner should get 5,000, deliveries 30,000, calls 10,000, but " + audit.delivered + ", " + joined.deliveries + ", " + joined.publishCalls);
        for (int k = 1; k <= 10; k++) {
            Topic t = new Topic();
            for (int j = 0; j < k; j++) t.subscribe(new Sub());
            publisher(t, 0, 1_000);
            need(t.deliveries == 1_000L * k && t.publishCalls == 1_000, k + " unfiltered subscribers should get " + 1_000 * k + " deliveries from 1,000 calls, but " + t.deliveries + " and " + t.publishCalls);
            long callsPerEvent = t.publishCalls / 1_000;
            if (k <= 6) {
                need(outcomes((int) callsPerEvent)[1] == expectAll[0], "with a topic the publisher should need 1 call whatever k = " + k);
                long[] direct = outcomes(k);
                boolean lower = BigInteger.valueOf(direct[1]).multiply(BigInteger.valueOf(one[0])).compareTo(BigInteger.valueOf(one[1]).multiply(BigInteger.valueOf(direct[0]))) < 0;
                need(direct[1] == expectAll[k - 1] && (k == 1 || lower), "calling " + k + " subscribers directly should need " + k + " calls and fall below the one publish");
            }
        }
        notes.append("b. 10,000 events: 25,000 deliveries with filters, 40,000 without (15,000 fewer, 37.5 percent); a fifth subscriber joining at event 5,000 gets 5,000, calls stay 10,000\n");

        // c. pace
        {
            final int events = 1_000, end = 2_000;
            Lane aloneF = new Lane(1, -1, events, end);
            run(events, end, aloneF);
            Lane f = new Lane(1, -1, events, end), s = new Lane(2, -1, events, end), p = new Lane(1, 300, events, end);
            run(events, end, f, s, p);
            need(Arrays.equals(aloneF.doneAt, f.doneAt), "F should finish every event at the same second with or without S and P beside it");
            for (int e = 1; e <= events; e++) need(f.doneAt[e] == e, "F should handle event " + e + " in second " + e + ", but " + f.doneAt[e]);
            need(doneBy(f, 1_000) == 1_000 && f.backlogAt[1_000] == 0, "F should have done 1,000 with 0 waiting at second 1,000");
            for (int t = 1; t <= 1_000; t++) need(s.backlogAt[t] == (t + 1) / 2, "S's backlog at second " + t + " should be " + (t + 1) / 2 + ", but " + s.backlogAt[t]);
            need(s.backlogAt[10] == 5 && s.backlogAt[100] == 50 && s.backlogAt[1_000] == 500 && doneBy(s, 1_000) == 500, "S should have 5, 50, 500 waiting at seconds 10, 100, 1,000 and have done 500");
            for (int e = 1; e <= events; e++) need(s.doneAt[e] == 2 * e, "S should handle event " + e + " in second " + 2 * e + ", but " + s.doneAt[e]);
            need(s.backlogAt[1_500] == 250 && s.backlogAt[2_000] == 0 && doneBy(s, 2_000) == 1_000, "S should have 250 waiting at second 1,500 and be done at 2,000");
            for (int t = 1_000; t <= 2_000; t++) need(s.backlogAt[t] == 500 - (t - 1_000) / 2, "S's backlog at second " + t + " should be " + (500 - (t - 1_000) / 2) + ", but " + s.backlogAt[t]);
            for (int e = 1; e <= 299; e++) need(p.doneAt[e] == e, "P should handle event " + e + " in second " + e);
            need(p.doneAt[300] == 0 && doneBy(p, 1_000) == 299 && p.backlogAt[1_000] == 701 && p.backlogAt[2_000] == 701, "P should be stuck on event 300 with 701 waiting at seconds 1,000 and 2,000");
            int doneByAll = 0;
            for (int e = 1; e <= events; e++) if (f.doneAt[e] > 0 && f.doneAt[e] <= 1_000 && s.doneAt[e] > 0 && s.doneAt[e] <= 1_000 && p.doneAt[e] > 0 && p.doneAt[e] <= 1_000) doneByAll++;
            need(doneByAll == 299 && events - doneByAll == 701, "299 events should be done by all three, leaving 701 that were announced but are not done, but " + doneByAll);
            int slowest = Math.max(f.period, s.period), clock = 0, finishedDirect = 0;
            while (clock + slowest <= 1_000) { clock += slowest; finishedDirect++; }
            need(finishedDirect == 500, "waiting for the slower of F and S the publisher should finish 500 events in 1,000 seconds, but " + finishedDirect);
            notes.append("c. at second 1,000: F done 1,000 (0 waiting), S done 500 (500 waiting, empty at 2,000), P done 299 (701 waiting, never moves); 701 events announced but not done; direct calls finish 500 events\n");
        }

        // d. streams
        {
            final int events = 10_000;
            int[] mod = {50, 100, 200, 0}, res = {7, 33, 150, 0};
            long[] expectDup = {200, 100, 50, 0};
            long totalDeliveries = 0;
            for (int j = 0; j < 4; j++) {
                ArrayDeque<Integer> q = new ArrayDeque<>();
                int[] attempts = new int[events];
                BitSet handled = new BitSet();
                long deliveries = 0, effectsAll = 0, effectsOnce = 0;
                for (int i = 0; i < events; i++) q.add(i);
                while (!q.isEmpty()) {
                    int i = q.peek();
                    attempts[i]++;
                    deliveries++;
                    effectsAll++;
                    if (!handled.get(i)) { handled.set(i); effectsOnce++; }
                    boolean noAck = mod[j] > 0 && i % mod[j] == res[j] && attempts[i] == 1;
                    if (!noAck) q.poll();
                }
                int missed = 0, dup = 0;
                for (int i = 0; i < events; i++) { if (attempts[i] == 0) missed++; if (attempts[i] > 1) dup += attempts[i] - 1; }
                need(missed == 0, "subscriber " + j + " should miss no event, but " + missed);
                need(dup == expectDup[j] && deliveries == events + expectDup[j], "subscriber " + j + " should see " + expectDup[j] + " duplicates in " + (events + expectDup[j]) + " deliveries, but " + dup + " in " + deliveries);
                need(effectsAll == deliveries && effectsOnce == events, "a handler that runs on every delivery should make " + deliveries + " effects and one that skips a handled id " + events + ", but " + effectsAll + " and " + effectsOnce);
                totalDeliveries += deliveries;
            }
            need(totalDeliveries == 40_350, "the four streams should carry 40,350 deliveries, but " + totalDeliveries);
            notes.append("d. four streams of 10,000: duplicates 200, 100, 50, 0; 40,350 deliveries; nothing lost; skipping handled ids makes 10,000 effects each\n");
        }

        // e. no order across subscribers
        {
            int shippingFirst = 0, sameSecond = 0, billingFirst = 0, orderKept = 0;
            int[] published = {0, 2};       // paid at second 0, shipped at second 2
            for (int dB = 1; dB <= 10; dB++) {
                for (int dS = 1; dS <= 10; dS++) {
                    int[] billingHandled = delayedLane(dB, published), shippingHandled = delayedLane(dS, published);
                    if (billingHandled[0] < billingHandled[1] && shippingHandled[0] < shippingHandled[1]) orderKept++;
                    if (shippingHandled[1] < billingHandled[0]) shippingFirst++;
                    else if (shippingHandled[1] == billingHandled[0]) sameSecond++;
                    else billingFirst++;
                }
            }
            need(orderKept == 100, "in each queue on its own paid should be handled before shipped for all 100 pairs, but " + orderKept);
            need(shippingFirst == 28 && sameSecond == 8 && billingFirst == 64, "shipping's step should come first in 28 pairs, tie in 8 and come after in 64, but " + shippingFirst + ", " + sameSecond + ", " + billingFirst);
            notes.append("e. 100 delay pairs: shipping handles shipped before billing handles paid in 28, in the same second in 8, after in 64; inside each queue the order holds in all 100\n");
        }

        System.out.println("OK B-pub-sub checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
