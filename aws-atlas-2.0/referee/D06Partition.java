// V1 · 2026-12-21 18:45 CST
/**
 * Referee for D06, partition: consistency or availability.
 * Model: one register kept by two replicas A and B on a tick-by-tick network that drops every message while partitioned.
 * Every write policy at A and every read policy at B (ask A or not, how long to wait, what to answer for each view) is run
 * in a world where the client wrote 1 at A and a world where nobody wrote, with the partition on and off.
 */
public class D06Partition {
    static final int REFUSE = 0, LOCAL = 1, ZERO = 2, ONE = 3;
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D06 " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Returns {writeAccepted (or -1 when no write), readAnswer (-1 refused), acknowledgedValue, viewSeenByB}. */
    static int[] run(boolean wrote, boolean partition, int writeMode, int writeWait, boolean ask, int readWait, int[] table) {
        int aVal = 0, bVal = 0, acked = 0, writeAccepted = -1;
        int bStoredAt = Integer.MAX_VALUE, ackToAAt = Integer.MAX_VALUE, replicaAt = Integer.MAX_VALUE;
        if (wrote) {                                           // the write reaches A at tick 0
            if (writeMode == 0) {                              // accept at once, copy to B in the background
                aVal = 1; acked = 1; writeAccepted = 1;
                if (!partition) replicaAt = 1;
            } else {                                           // ask B to store it first, wait up to writeWait ticks for its ack
                if (!partition) { bStoredAt = 1; ackToAAt = 2; }
                if (ackToAAt <= writeWait) { aVal = 1; acked = 1; writeAccepted = 1; }
                else if (writeMode == 2) { aVal = 1; acked = 1; writeAccepted = 1; if (!partition) replicaAt = writeWait + 1; }
                else writeAccepted = 0;                        // mode 1: refuse when B did not confirm
            }
        }
        int readAt = 4;
        if (bStoredAt <= readAt || replicaAt <= readAt) bVal = 1;
        int view = 0;                                          // 0 nothing heard from A, 1 A said 0, 2 A said 1
        if (ask && !partition && readAt + 2 <= readAt + readWait) view = aVal == 1 ? 2 : 1;   // query out at 4, answer back at 6
        int choice = table[view], answer;
        if (choice == REFUSE) answer = -1;
        else if (choice == LOCAL) answer = bVal;
        else answer = choice == ZERO ? 0 : 1;
        return new int[] {writeAccepted, answer, acked, view};
    }

    static boolean good(int[] r) {
        boolean available = r[0] != 0 && r[1] >= 0;
        boolean fresh = r[1] == r[2];
        return available && fresh;
    }

    public static void main(String[] args) {
        long pairs = 0;
        boolean someGoodWithoutPartition = false;
        for (int writeMode = 0; writeMode < 3; writeMode++) {
            for (int writeWait = 1; writeWait <= 3; writeWait++) {
                for (int ask = 0; ask < 2; ask++) {
                    for (int readWait = 0; readWait <= 3; readWait++) {
                        for (int t = 0; t < 64; t++) {
                            int[] table = {t & 3, (t >> 2) & 3, (t >> 4) & 3};
                            pairs++;
                            int[] w0 = run(false, true, writeMode, writeWait, ask == 1, readWait, table);
                            int[] w1 = run(true, true, writeMode, writeWait, ask == 1, readWait, table);
                            check(w0[3] == w1[3], "during the partition B saw different things in the two worlds");
                            check(!(good(w0) && good(w1)), "a policy was fresh and available in both worlds during a partition: mode "
                                + writeMode + " ask " + ask + " table " + t);
                            int[] h0 = run(false, false, writeMode, writeWait, ask == 1, readWait, table);
                            int[] h1 = run(true, false, writeMode, writeWait, ask == 1, readWait, table);
                            if (good(h0) && good(h1)) someGoodWithoutPartition = true;
                        }
                    }
                }
            }
        }
        check(pairs == 3 * 3 * 2 * 4 * 64, "not every policy was tried");
        check(someGoodWithoutPartition, "no policy was fresh and available even without a partition");
        System.out.println("OK D06 checks=" + checks);
    }
}
