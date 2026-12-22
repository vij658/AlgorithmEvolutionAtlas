// V1 · 2026-12-21 18:45 CST
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

/**
 * Referee for D04, same order, same state.
 * Model: a ledger of three accounts with a no-overdraft rule (deposit, withdraw, transfer; a withdrawal or transfer that
 * would go below zero is refused). Three replicas built differently, one of them crashing and replaying from a snapshot.
 */
public class D04SameOrder {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D04 " + what);
            System.exit(1);
        }
        checks++;
    }

    /** An operation: kind 0 deposit, 1 withdraw, 2 transfer; from, to are account indexes; amount. */
    static int[] op(int kind, int from, int to, int amount) { return new int[] {kind, from, to, amount}; }

    /** Replica 1: an array of balances. */
    static long[] applyArray(int[][] ops, int[] order, boolean noOverdraft) {
        long[] bal = {100, 100, 100};
        for (int i : order) {
            int[] o = ops[i];
            if (o[0] == 0) bal[o[1]] += o[3];
            else if (!noOverdraft || bal[o[1]] >= o[3]) { bal[o[1]] -= o[3]; if (o[0] == 2) bal[o[2]] += o[3]; }
        }
        return bal;
    }

    /** Replica 2: a sorted map from account name, written as a sequence of credits and debits. */
    static String applyMap(int[][] ops, int[] order) {
        TreeMap<String, Long> bal = new TreeMap<>();
        for (String k : new String[] {"a", "b", "c"}) bal.put(k, 100L);
        String[] name = {"a", "b", "c"};
        for (int i : order) {
            int[] o = ops[i];
            if (o[0] == 0) { bal.merge(name[o[1]], (long) o[3], Long::sum); continue; }
            if (bal.get(name[o[1]]) < o[3]) continue;
            bal.merge(name[o[1]], (long) -o[3], Long::sum);
            if (o[0] == 2) bal.merge(name[o[2]], (long) o[3], Long::sum);
        }
        return bal.get("a") + "," + bal.get("b") + "," + bal.get("c");
    }

    /** Replica 3: applies the first k operations, saves a text snapshot, crashes, restores from the text and replays the rest. */
    static String applyWithCrash(int[][] ops, int[] order, int k) {
        int[] head = java.util.Arrays.copyOfRange(order, 0, k);
        long[] before = applyArray(ops, head, true);
        String snapshot = before[0] + "," + before[1] + "," + before[2];
        String[] parts = snapshot.split(",");
        long[] bal = {Long.parseLong(parts[0]), Long.parseLong(parts[1]), Long.parseLong(parts[2])};
        for (int j = k; j < order.length; j++) {
            int[] o = ops[order[j]];
            if (o[0] == 0) bal[o[1]] += o[3];
            else if (bal[o[1]] >= o[3]) { bal[o[1]] -= o[3]; if (o[0] == 2) bal[o[2]] += o[3]; }
        }
        return bal[0] + "," + bal[1] + "," + bal[2];
    }

    static String key(long[] b) { return b[0] + "," + b[1] + "," + b[2]; }

    static void permutations(int[] a, int k, java.util.List<int[]> out) {
        if (k == a.length) { out.add(a.clone()); return; }
        for (int i = k; i < a.length; i++) {
            int t = a[k]; a[k] = a[i]; a[i] = t;
            permutations(a, k + 1, out);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
    }

    public static void main(String[] args) {
        java.util.List<int[]> orders = new java.util.ArrayList<>();
        permutations(new int[] {0, 1, 2, 3, 4, 5}, 0, orders);
        check(orders.size() == 720, "not all 720 orders of six operations");
        Random rnd = new Random(20261221L);
        int setsWithDifferentEnds = 0;
        for (int set = 0; set < 60; set++) {
            int[][] ops = new int[6][];
            if (set == 0) {
                ops = new int[][] {op(0, 0, 0, 50), op(1, 0, 0, 120), op(2, 0, 1, 80), op(1, 1, 1, 150), op(0, 2, 2, 30), op(2, 2, 0, 60)};
            } else {
                for (int i = 0; i < 6; i++) {
                    int from = rnd.nextInt(3);
                    ops[i] = op(rnd.nextInt(3), from, (from + 1 + rnd.nextInt(2)) % 3, 10 + rnd.nextInt(150));
                }
            }
            Set<String> ends = new HashSet<>(), endsWithoutRule = new HashSet<>();
            for (int[] order : orders) {
                String r1 = key(applyArray(ops, order, true));
                String r2 = applyMap(ops, order);
                String r3 = applyWithCrash(ops, order, rnd.nextInt(7));
                check(r1.equals(r2) && r1.equals(r3), "set " + set + " replicas fed the same order ended different: " + r1 + " " + r2 + " " + r3);
                ends.add(r1);
                endsWithoutRule.add(key(applyArray(ops, order, false)));
            }
            if (ends.size() > 1) setsWithDifferentEnds++;
            // without the overdraft rule every operation is an addition, so they commute and every order ends the same
            check(endsWithoutRule.size() == 1, "set " + set + " operations without the rule did not commute");
            if (set == 0) check(ends.size() > 1, "the fixed set ended equal in every order");
        }
        check(setsWithDifferentEnds > 0, "no set of operations ended differently in different orders");

        // only deposits: they commute, so every order ends equal
        int[][] deposits = new int[6][];
        for (int i = 0; i < 6; i++) deposits[i] = op(0, i % 3, 0, 5 + 7 * i);
        Set<String> depositEnds = new HashSet<>();
        for (int[] order : orders) depositEnds.add(key(applyArray(deposits, order, true)));
        check(depositEnds.size() == 1, "deposits alone did not commute");
        System.out.println("OK D04 checks=" + checks);
    }
}
