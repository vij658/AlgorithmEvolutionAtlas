// V2 · 2026-12-22 04:40 CST
import java.util.*;

/**
 * Referee for B-idempotent-consumer: a consumer that can see the same message twice and still change things once.
 * Checked here:
 *  1. five ways to handle a message when delivery is at least once, a crash can fall at any step, and the broker
 *     sometimes sends a late copy after the ack:
 *       plain add             effect, ack                                       over-counts
 *       id after the effect   effect, write id, ack                             over-counts when a crash falls between the two writes
 *       id before the effect  write id, effect, ack                             loses effects when a crash falls between the two writes
 *       id with the effect    one atomic write of both, ack                     exactly once
 *       harmless operation    set a slot to a value, ack (no id store at all)   exactly once
 *  2. an id must be kept at least as long as the queue can redeliver: a copy slips through exactly when it arrives
 *     after its id has expired, so keeping ids for the whole redelivery window lets none through;
 *  3. the arithmetic of the page: 2,000 messages a second for a day is 172.8 million ids, about 2.8 GB at 16 bytes each.
 * Fixed seeds, so every run gives the same numbers.
 */
public class BkIdempotentConsumer {
    static final int PLAIN = 0, ID_AFTER = 1, ID_BEFORE = 2, ATOMIC = 3, HARMLESS = 4;
    static final double P_CRASH = 0.2;   // a crash falls after each step with this chance
    static final double P_COPY = 0.1;    // after the ack, the broker sends one more copy with this chance
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-idempotent-consumer " + why);
            System.exit(1);
        }
    }

    static boolean crash(Random rnd) { return rnd.nextDouble() < P_CRASH; }

    /** One delivery of message i. Returns true when the consumer crashed before the ack, so the broker will deliver again. */
    static boolean attempt(int strategy, int i, int[] amount, long[] balance, boolean[] seen, long[] slot, Random rnd) {
        switch (strategy) {
            case PLAIN:
                if (crash(rnd)) return true;
                balance[0] += amount[i];
                return crash(rnd);
            case ID_AFTER:
                if (seen[i]) return false;                 // the id is there: acknowledge and do nothing
                if (crash(rnd)) return true;
                balance[0] += amount[i];
                if (crash(rnd)) return true;               // the effect is done, the id is not
                seen[i] = true;
                return crash(rnd);
            case ID_BEFORE:
                if (seen[i]) return false;
                if (crash(rnd)) return true;
                seen[i] = true;
                if (crash(rnd)) return true;               // the id is there, the effect is not
                balance[0] += amount[i];
                return crash(rnd);
            case ATOMIC:
                if (seen[i]) return false;
                if (crash(rnd)) return true;
                balance[0] += amount[i];                   // the effect and the id are one write:
                seen[i] = true;                            // a crash falls before it or after it, never inside
                return crash(rnd);
            default:
                if (crash(rnd)) return true;
                slot[i] = amount[i];                       // set a value: doing it again changes nothing
                return crash(rnd);
        }
    }

    /** One consumer run over all messages; returns the final total. */
    static long run(int strategy, int[] amount, Random rnd) {
        int m = amount.length;
        long[] balance = new long[1];
        long[] slot = new long[m];
        boolean[] seen = new boolean[m];
        for (int i = 0; i < m; i++) {
            while (attempt(strategy, i, amount, balance, seen, slot, rnd)) { }                 // redelivered until a try ends in an ack
            if (rnd.nextDouble() < P_COPY)                                                     // a late copy, redelivered the same way
                while (attempt(strategy, i, amount, balance, seen, slot, rnd)) { }
        }
        if (strategy == HARMLESS) {
            long t = 0;
            for (long s : slot) t += s;
            return t;
        }
        return balance[0];
    }

    public static void main(String[] args) {
        // 1. the five handlers
        final int R = 3000, M = 40;
        int[] amount = new int[M];
        long expected = 0;
        for (int i = 0; i < M; i++) { amount[i] = 1 + (i * 7) % 11; expected += amount[i]; }
        int[][] outcome = new int[5][3];                           // runs that came out exact, over, under
        for (int s = 0; s < 5; s++) {
            Random rnd = new Random(12345 + s);
            for (int r = 0; r < R; r++) {
                long got = run(s, amount, rnd);
                outcome[s][got == expected ? 0 : got > expected ? 1 : 2]++;
            }
        }
        String[] names = {"plain add", "id after", "id before", "atomic", "harmless"};
        for (int s = 0; s < 5; s++)
            notes.append(names[s] + ": exact " + outcome[s][0] + ", over " + outcome[s][1] + ", under " + outcome[s][2] + " of " + R + "\n");
        need(outcome[ATOMIC][0] == R, "id with the effect must be exactly once in every run");
        need(outcome[HARMLESS][0] == R, "a harmless operation must be exactly once in every run");
        need(outcome[PLAIN][2] == 0 && outcome[PLAIN][1] > 0.95 * R, "plain add should over-count in nearly every run and never under-count");
        need(outcome[ID_AFTER][2] == 0 && outcome[ID_AFTER][1] > 0.95 * R, "id after the effect should over-count and never under-count");
        need(outcome[ID_BEFORE][1] == 0 && outcome[ID_BEFORE][2] > 0.95 * R, "id before the effect should lose effects and never over-count");

        // 2. how long the ids must be kept: a first copy at second i, a late copy 1..W seconds later
        final int N = 100_000, W = 3600;
        Random rnd = new Random(777);
        int[] delay = new int[N];
        for (int i = 0; i < N; i++) delay[i] = 1 + rnd.nextInt(W);
        for (int keep : new int[]{W, W / 2, 0}) {
            long[] ev = new long[2 * N];                          // time * 2 + kind (0 first copy, 1 late copy)
            long[] who = new long[2 * N];
            Integer[] order = new Integer[2 * N];
            for (int i = 0; i < N; i++) {
                ev[2 * i] = (long) i * 2;
                ev[2 * i + 1] = ((long) i + delay[i]) * 2 + 1;
                who[2 * i] = i;
                who[2 * i + 1] = i;
            }
            for (int i = 0; i < 2 * N; i++) order[i] = i;
            Arrays.sort(order, (a, b) -> ev[a] != ev[b] ? Long.compare(ev[a], ev[b]) : Integer.compare(a, b));
            Set<Long> store = new HashSet<>();
            ArrayDeque<long[]> expiry = new ArrayDeque<>();       // (last second the id is kept, id), in time order
            long slipped = 0;
            for (int o : order) {
                long now = ev[o] / 2;
                while (!expiry.isEmpty() && expiry.peekFirst()[0] < now) store.remove(expiry.pollFirst()[1]);
                if ((ev[o] & 1) == 0) {
                    store.add(who[o]);
                    expiry.addLast(new long[]{now + keep, who[o]});
                } else if (!store.contains(who[o])) slipped++;
            }
            long late = 0;
            for (int i = 0; i < N; i++) if (delay[i] > keep) late++;     // the closed form: a copy slips when it comes after the id is gone
            notes.append("keep ids " + keep + " s: " + slipped + " late copies slipped through of " + N + "\n");
            need(slipped == late, "keep " + keep + ": " + slipped + " slipped but " + late + " arrived after their id expired");
            if (keep == W) need(slipped == 0, "ids kept for the whole redelivery window must let no copy through");
            if (keep == 0) need(slipped == N, "ids that expire at once must let every copy through");
        }

        // 3. the size of the id store on the page
        long ids = 2000L * 86_400L;
        double gb = ids * 16.0 / 1e9;
        need(ids == 172_800_000L, "ids in a day: " + ids);
        need(Math.round(gb * 10) / 10.0 == 2.8, "id store: " + gb + " GB");

        System.out.println("OK B-idempotent-consumer checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
