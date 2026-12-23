// V1 · 2026-12-22 19:14 CST
import java.util.*;

/*
 * Referee for B-outbox: write the order and an outbox row in one local transaction, let a relay publish the rows and mark them done, accept that a relay that dies between the two steps
 * publishes again, publish in row order, and expect a delay of up to the polling interval and an outbox that grows while the relay is down. If one run in a thousand fails between the two
 * steps, a million orders leave 1,000 half done (DR-143), and none with the outbox.
 * Model: a store holds two tables, orders and outbox; inside a transaction its inserts wait in a buffer and are applied together at the commit, a crash drops the buffer, outside a transaction
 * each insert is applied at once. Three designs without the outbox are run beside it: save then send, send then save, and the order and the outbox row in two stores (no transaction can span
 * them). The relay scans the outbox from its first unmarked row and a crash wipes everything it remembers but the marks. Time is whole seconds.
 * Not run, and why: the price of the extra table and what a real change feed keeps for how long; the page's claims are the counts and the order.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. 1,000,000 orders, run i failing between the two steps when i mod 1,000 = 999: 1,000 runs fail (1,000,000 x 0.001, DR-143). Save then send: 1,000,000 orders, 999,000 messages, 1,000 orders
 *     nobody is told of, no message without an order. Send then save: 999,000 orders, 1,000,000 messages, 1,000 messages about orders that do not exist, none the other way. Order and outbox row
 *     in two stores: 1,000,000 orders, 999,000 outbox rows and so 999,000 messages, 1,000 half done. One transaction: the failing runs lose the buffer, 999,000 orders, 999,000 outbox rows,
 *     999,000 messages, the same ids, 0 half done in either direction.
 *  b. The relay over 10,000 rows, dying between its two steps at rows 99, 199, ... (100 of them). Publish then mark: each of those rows is sent twice, 10,100 messages, 100 duplicates, none lost,
 *     every row sent at least once. Mark then publish: those 100 rows are marked and never sent, 9,900 messages, 100 lost, no duplicate. A consumer that applies every message makes 10,100 effects
 *     after the first and 9,900 after the second; one that skips an id it has applied makes 10,000 after the first (one per row) and 9,900 after the second.
 *  c. Order. Six rows of one key, versions 1 to 6; relay A takes the odd rows and publishes at seconds 2, 4, 6, relay B takes the even rows and publishes at seconds 1, 3, 5. The queue holds 2, 1, 4,
 *     3, 6, 5: 3 pairs out of order. A consumer that keeps the last message ends at version 5; one that applies a message only if its version is newer applies 2, 4 and 6, skips 1, 3 and 5, and
 *     ends at 6. One relay in row order puts 1 to 6 in the queue: 0 pairs out of order, ends at 6.
 *  d. Delay. The relay wakes at seconds 0, 10, 20, ... and publishes what is committed; one order a second at seconds 0 to 999. A row waits until the next wake at or after its second: 0 if its
 *     second ends in 0, else 10 minus the last digit, so 9, 8, ..., 1 for the other nine of each ten: 45 a ten, 4,500 in all, 4.5 on average, 9 at most, under the interval of 10.
 *  e. The relay down. 100 orders a second at seconds 1 to 900; the relay is down at seconds 1 to 600 and then publishes up to 300 a second. The outbox holds 100 s rows at the end of second s up to 600:
 *     60,000. After that it falls by 200 a second, 60,000 - 200 k at second 600 + k, so it is empty at second 900 and 90,000 messages have gone. The oldest unsent row is from second 1 until the
 *     relay returns, so its age at second s is s - 1: 599 at second 600, the most it ever is, and 300 is first reached at second 301. Afterwards the relay clears three seconds of rows a second,
 *     so at second 600 + k the oldest unsent row is from second 3 k + 1 and its age is 599 - 2 k, down to 1 at second 899.
 */
public class BkOutbox {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-outbox " + why);
            System.exit(1);
        }
    }

    static final int ORDERS = 0, OUTBOX = 1;

    /** A store with two tables: inside a transaction the inserts wait and are applied together at the commit; a crash drops them. */
    static final class Store {
        final BitSet[] t = {new BitSet(), new BitSet()};
        final int[] bufTable = new int[8], bufId = new int[8];
        int nbuf = 0;
        boolean inTx = false;
        void begin() { inTx = true; nbuf = 0; }
        void insert(int table, int id) {
            if (inTx) { bufTable[nbuf] = table; bufId[nbuf++] = id; } else t[table].set(id);
        }
        void commit() { for (int k = 0; k < nbuf; k++) t[bufTable[k]].set(bufId[k]); inTx = false; nbuf = 0; }
        void crash() { inTx = false; nbuf = 0; }
    }

    /** One of the four designs over n orders, run i dying between its two steps when i mod 1,000 = 999. Returns {orders, messages, orders nobody is told of, messages without an order, failing runs}. */
    static long[] design(int which, int n) {
        Store db = new Store(), other = new Store();
        BitSet messages = new BitSet();
        long failing = 0;
        for (int i = 0; i < n; i++) {
            boolean dies = i % 1_000 == 999;
            if (dies) failing++;
            switch (which) {
                case 0:   // save then send
                    db.insert(ORDERS, i);
                    if (dies) continue;
                    messages.set(i);
                    break;
                case 1:   // send then save
                    messages.set(i);
                    if (dies) continue;
                    db.insert(ORDERS, i);
                    break;
                case 2:   // order in one store, outbox row in another: no transaction can span them
                    db.insert(ORDERS, i);
                    if (dies) continue;
                    other.insert(OUTBOX, i);
                    break;
                default:  // one transaction holding both
                    db.begin();
                    db.insert(ORDERS, i);
                    if (dies) { db.crash(); continue; }
                    db.insert(OUTBOX, i);
                    db.commit();
                    break;
            }
        }
        if (which == 2) messages.or(other.t[OUTBOX]);      // the relay sends every outbox row
        if (which == 3) messages.or(db.t[OUTBOX]);
        BitSet orphans = (BitSet) db.t[ORDERS].clone();
        orphans.andNot(messages);
        BitSet ghosts = (BitSet) messages.clone();
        ghosts.andNot(db.t[ORDERS]);
        return new long[]{db.t[ORDERS].cardinality(), messages.cardinality(), orphans.cardinality(), ghosts.cardinality(), failing};
    }

    /** The relay over n rows: dies between its two steps at rows crashEvery - 1, 2 crashEvery - 1, ... (once each). Returns the messages in the order sent. */
    static List<Integer> relay(int n, boolean publishFirst, int crashEvery) {
        List<Integer> queue = new ArrayList<>();
        boolean[] marked = new boolean[n], crashedAt = new boolean[n];
        int r = 0;
        while (true) {
            while (r < n && marked[r]) r++;
            if (r == n) break;
            boolean dies = r % crashEvery == crashEvery - 1 && !crashedAt[r];
            if (publishFirst) {
                queue.add(r);
                if (dies) { crashedAt[r] = true; continue; }
                marked[r] = true;
            } else {
                marked[r] = true;
                if (dies) { crashedAt[r] = true; continue; }
                queue.add(r);
            }
        }
        return queue;
    }

    static int inversions(int[] order) {
        int n = 0;
        for (int i = 0; i < order.length; i++) for (int j = i + 1; j < order.length; j++) if (order[i] > order[j]) n++;
        return n;
    }

    public static void main(String[] args) {
        // a. the designs
        long[][] expect = {
            {1_000_000, 999_000, 1_000, 0, 1_000},     // save then send
            {999_000, 1_000_000, 0, 1_000, 1_000},     // send then save
            {1_000_000, 999_000, 1_000, 0, 1_000},     // two stores
            {999_000, 999_000, 0, 0, 1_000},           // one transaction
        };
        String[] names = {"save then send", "send then save", "two stores", "one transaction"};
        for (int d = 0; d < 4; d++) {
            long[] r = design(d, 1_000_000);
            for (int k = 0; k < 5; k++) need(r[k] == expect[d][k], names[d] + ": value " + k + " should be " + expect[d][k] + ", but " + r[k]);
            need(r[4] == 1_000_000L / 1_000, "DR-143: one run in a thousand of 1,000,000 should be the failing runs");
            notes.append("a. " + names[d] + ": " + r[0] + " orders, " + r[1] + " messages, " + r[2] + " orders nobody is told of, " + r[3] + " messages about no order\n");
        }

        // b. the relay between publishing and marking
        for (boolean publishFirst : new boolean[]{true, false}) {
            List<Integer> q = relay(10_000, publishFirst, 100);
            int[] times = new int[10_000];
            for (int row : q) times[row]++;
            int duplicates = 0, lost = 0, distinct = 0;
            for (int c : times) { if (c == 0) lost++; else distinct++; if (c > 1) duplicates += c - 1; }
            BitSet appliedIds = new BitSet();
            int applyAll = 0, applyOnce = 0;
            for (int row : q) { applyAll++; if (!appliedIds.get(row)) { appliedIds.set(row); applyOnce++; } }
            if (publishFirst) {
                need(q.size() == 10_100 && duplicates == 100 && lost == 0 && distinct == 10_000, "publish then mark: 10,100 messages, 100 duplicates, none lost, but " + q.size() + ", " + duplicates + ", " + lost);
                for (int row = 0; row < 10_000; row++) need(times[row] == (row % 100 == 99 ? 2 : 1), "row " + row + " should be sent " + (row % 100 == 99 ? 2 : 1) + " times");
                need(applyAll == 10_100 && applyOnce == 10_000, "a consumer that applies every message should make 10,100 effects and one that skips an applied id 10,000, but " + applyAll + " and " + applyOnce);
            } else {
                need(q.size() == 9_900 && duplicates == 0 && lost == 100 && distinct == 9_900, "mark then publish: 9,900 messages, 0 duplicates, 100 lost, but " + q.size() + ", " + duplicates + ", " + lost);
                for (int row = 0; row < 10_000; row++) need(times[row] == (row % 100 == 99 ? 0 : 1), "row " + row + " should be sent " + (row % 100 == 99 ? 0 : 1) + " times");
                need(applyAll == 9_900 && applyOnce == 9_900, "either consumer should make 9,900 effects, but " + applyAll + " and " + applyOnce);
            }
            notes.append("b. " + (publishFirst ? "publish then mark" : "mark then publish") + ": " + q.size() + " messages, " + duplicates + " duplicates, " + lost + " lost\n");
        }

        // c. order
        {
            List<int[]> events = new ArrayList<>();    // {second, row}
            for (int k = 0; k < 3; k++) {
                events.add(new int[]{2 * (k + 1), 2 * k + 1});     // relay A: odd rows at seconds 2, 4, 6
                events.add(new int[]{2 * k + 1, 2 * (k + 1)});     // relay B: even rows at seconds 1, 3, 5
            }
            events.sort(Comparator.comparingInt(e -> e[0]));
            int[] queue = new int[6];
            for (int i = 0; i < 6; i++) queue[i] = events.get(i)[1];
            need(Arrays.equals(queue, new int[]{2, 1, 4, 3, 6, 5}), "two relays should leave 2, 1, 4, 3, 6, 5 in the queue, but " + Arrays.toString(queue));
            need(inversions(queue) == 3, "3 pairs should be out of order");
            int lastWins = queue[5], newest = 0, skipped = 0, applied = 0;
            for (int v : queue) { if (v > newest) { newest = v; applied++; } else skipped++; }
            need(lastWins == 5 && newest == 6 && applied == 3 && skipped == 3, "last-message-wins should end at 5 and the version guard at 6 (3 applied, 3 skipped)");
            List<Integer> single = relay(6, true, 1_000);      // one relay scans from the first unmarked row, so its queue is in row order
            int[] ordered = new int[6];
            for (int i = 0; i < single.size() && i < 6; i++) ordered[i] = single.get(i) + 1;   // row r holds version r + 1
            need(single.size() == 6 && inversions(ordered) == 0 && ordered[5] == 6, "one relay in row order should have 0 pairs out of order and end at 6");
            notes.append("c. two relays: queue 2, 1, 4, 3, 6, 5, 3 pairs out of order, last message wins at version 5, a version guard ends at 6; one relay in row order ends at 6\n");
        }

        // d. delay of polling
        {
            final int interval = 10;
            List<Integer> pending = new ArrayList<>();
            long sum = 0, max = 0;
            int published = 0;
            for (int t = 0; t <= 1_000; t++) {
                if (t < 1_000) pending.add(t);
                if (t % interval == 0) {
                    for (int a : pending) { long delay = t - a; sum += delay; max = Math.max(max, delay); published++; }
                    pending.clear();
                }
            }
            need(published == 1_000 && sum == 4_500 && max == 9, "the delays should sum to 4,500 with a most of 9 over 1,000 rows, but " + sum + " and " + max);
            need(max == interval - 1 && sum * 2 == (long) published * (interval - 1), "the delay should be at most the interval less 1 and half of that on average");
            notes.append("d. polling every 10 s: mean delay 4.5 s, at most 9 s\n");
        }

        // e. the relay down
        {
            ArrayDeque<long[]> fifo = new ArrayDeque<>();      // {second the rows were written, rows left}
            long backlog = 0, sent = 0, maxAge = 0, firstAge300 = -1, peakBacklog = 0, emptyAt = -1;
            for (int s = 1; s <= 900; s++) {
                fifo.add(new long[]{s, 100});
                backlog += 100;
                if (s > 600) {
                    long go = Math.min(backlog, 300), left = go;
                    while (left > 0) {
                        long[] head = fifo.peek();
                        long take = Math.min(left, head[1]);
                        head[1] -= take;
                        left -= take;
                        if (head[1] == 0) fifo.poll();
                    }
                    backlog -= go;
                    sent += go;
                }
                long age = fifo.isEmpty() ? 0 : s - fifo.peek()[0];
                maxAge = Math.max(maxAge, age);
                if (age >= 300 && firstAge300 < 0) firstAge300 = s;
                peakBacklog = Math.max(peakBacklog, backlog);
                if (s <= 600) {
                    need(backlog == 100L * s && age == s - 1, "while the relay is down the outbox should hold " + (100 * s) + " rows, the oldest " + (s - 1) + " s old, at second " + s + ", but " + backlog + " and " + age);
                } else {
                    long k = s - 600;
                    need(backlog == 60_000 - 200 * k, "after the relay returns the outbox should hold " + (60_000 - 200 * k) + " rows at second " + s + ", but " + backlog);
                    long expectAge = k < 300 ? 599 - 2 * k : 0;
                    need(age == expectAge, "the oldest unsent row should be " + expectAge + " s old at second " + s + ", but " + age);
                }
                if (s > 600 && backlog == 0 && emptyAt < 0) emptyAt = s;
            }
            need(peakBacklog == 60_000 && emptyAt == 900 && sent == 90_000 && backlog == 0 && fifo.isEmpty(), "the outbox should peak at 60,000, empty at second 900, with 90,000 sent, but " + peakBacklog + ", " + emptyAt + ", " + sent);
            need(maxAge == 599 && firstAge300 == 301, "the oldest unsent row should be 599 s old at most and reach 300 s at second 301, but " + maxAge + " and " + firstAge300);
            notes.append("e. relay down 600 s at 100 orders a second: outbox peaks at 60,000, empty at second 900 (300 a second out); oldest row 599 s old, 300 s reached at second 301, then 2 s younger every second\n");
        }

        System.out.println("OK B-outbox checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
