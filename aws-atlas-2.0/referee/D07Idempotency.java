// V1 · 2026-12-21 18:45 CST
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Referee for D07, retries need idempotency.
 * Model: clients paying through a lossy channel; the request or the acknowledgement can be lost, and the server can crash
 * after applying a payment but before acknowledging it. The client retries until it gets an acknowledgement.
 */
public class D07Idempotency {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D07 " + what);
            System.exit(1);
        }
        checks++;
    }

    /** mode 0: no key. mode 1: the key is recorded together with the apply. mode 2: the key is recorded only after the ack is sent. */
    static int[] simulate(Random rnd, int requests, int mode, long[] balanceOut, long[] expectedOut) {
        int[] applied = new int[requests];
        Set<Integer> seen = new HashSet<>();
        Map<Integer, Integer> amount = new HashMap<>();
        long balance = 0, expected = 0;
        for (int id = 0; id < requests; id++) {
            int amt = 1 + rnd.nextInt(500);
            amount.put(id, amt);
            expected += amt;
            boolean acked = false;
            for (int attempt = 0; attempt < 60 && !acked; attempt++) {
                if (rnd.nextDouble() < 0.2) continue;                          // request lost
                boolean duplicate = mode != 0 && seen.contains(id);
                if (!duplicate) {
                    balance += amt;
                    applied[id]++;
                    if (mode == 1) seen.add(id);                               // recorded with the apply
                }
                if (rnd.nextDouble() < 0.05) continue;                         // crash after applying, before the ack
                if (mode == 2 && !duplicate) seen.add(id);                     // recorded only once the ack goes out
                if (rnd.nextDouble() < 0.2) continue;                          // ack lost
                acked = true;
            }
            check(acked, "request " + id + " never got an acknowledgement");
        }
        balanceOut[0] = balance;
        expectedOut[0] = expected;
        return applied;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261221L);
        int n = 100_000;
        long[] bal = new long[1], exp = new long[1];

        int[] noKey = simulate(rnd, n, 0, bal, exp);
        int twice = 0;
        for (int x : noKey) { check(x >= 1, "a request was never applied"); if (x > 1) twice++; }
        check(twice > 0, "without a key no duplicate ever happened");
        check(bal[0] > exp[0], "without a key the balance was not inflated");

        int[] withKey = simulate(rnd, n, 1, bal, exp);
        for (int i = 0; i < n; i++) check(withKey[i] == 1, "with a key request " + i + " was applied " + withKey[i] + " times");
        check(bal[0] == exp[0], "with a key the balance " + bal[0] + " is not the sum of distinct payments " + exp[0]);

        // counter-case: a key written only after the ack still lets a crash between apply and ack double the payment
        int[] lateKey = simulate(rnd, n, 2, bal, exp);
        int lateTwice = 0;
        for (int x : lateKey) if (x > 1) lateTwice++;
        check(lateTwice > 0, "recording the key late never caused a duplicate");
        System.out.println("OK D07 checks=" + checks);
    }
}
