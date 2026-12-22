// V1 · 2026-12-22 17:31 CST
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * Referee for B-least-privilege: how many permissions a role holds, how a policy decides, how a role is narrowed and kept narrow,
 * and what a record of use can and cannot show.
 * Model: a universe of 200 actions and 1,000 resources, so 200 x 1,000 = 200,000 (action, resource) pairs. A statement allows or
 * denies a rectangle of pairs (a set of actions times a set of resources). A request is a pair. The rule on the page: allowed =
 * (some statement allows it) AND NOT (any statement denies it); a request that no statement mentions is denied (implicit deny).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Counting. A broad role (all 200 actions on all 1,000 resources) holds 200,000 pairs, found by evaluating every pair; the
 *     narrow role (actions 0 to 2 on resources 0 and 1) holds 3 x 2 = 6. 200,000 / 6 = 33,333 with a remainder of 2 (33,333.3),
 *     the page's ratio. A deny of action 199 on every resource takes 1,000 from the broad role (199,000) and nothing from the
 *     narrow one (6). For one rectangle the count is the product of the two sizes; for several statements it is the size of the union.
 *  b. Deny wins in every order. Small universe 2 actions x 2 resources: 2 effects x 3 non-empty action sets x 3 non-empty resource
 *     sets = 18 statements, 18 x 18 = 324 ordered pairs. The decision of the rule is the same in both orders of every pair and
 *     equals a second evaluator that stops at the first deny. A first-match evaluator (the first statement that mentions the request
 *     decides) is order dependent exactly when the two statements have opposite effects and overlap: 7 x 7 = 49 overlapping
 *     (allow, deny) pairs of rectangles (two sets of the 3 non-empty subsets of 2 elements overlap in 7 of 9 ways), and the same
 *     49 as (deny, allow), 98 ordered pairs in all. Universe 3 actions x 2 resources: 2 x 7 x 3 = 42 statements, 42^3 = 74,088 ordered
 *     triples, each in all 6 orders and for all 6 requests: always the same decision, equal to the formula and to the early-deny
 *     evaluator. The 21^3 = 9,261 triples without an allow statement deny every request. Adding an allow statement to any of the
 *     42^2 = 1,764 ordered pairs never removes a permitted request and adding a deny never adds one (74,088 cases), and a deny of
 *     action 0 on both resources, added to any of the 1,764 pairs, leaves both requests for action 0 denied (3,528 requests).
 *  c. Start from nothing. 250 seeded requests, every fifth an attack (50) on a pair outside the 6, the other 200 drawn uniformly
 *     from the 6 pairs the job needs. The learner adds a one-pair allow when a legitimate request is denied and nothing for an
 *     attack. Each of the 6 pairs is denied exactly once, on its first appearance, so there are 6 denials and it ends holding exactly
 *     the 6 pairs; the chance that a pair never appears in 200 draws is at most 6 x (5/6)^200 < 1e-15. No attack gets through. A
 *     broken learner that answers a denial by granting the whole action on every resource ends with 3 x 1,000 = 3,000 pairs after 3 denials, 500 times
 *     the narrow role.
 *  d. Drift and the cure. January 6 pairs; exception 1, every action on resource 7: +200 = 206; exception 2, action 5 on every
 *     resource: +999 (the pair (5,7) was already held) = 1,205; exception 3, actions 0 to 49 on resources 0 to 99 (5,000 pairs, of
 *     which 6 + 50 + 100 - 1 = 155 were held): +4,845 = 6,050, which is 1,008 times the 6 (6,050 / 6 = 1,008.3). Comparing held with used shows
 *     6,044 unused pairs; a policy cut to the used pairs holds 6, no legitimate request of the stream is denied and all 50 attacks are denied.
 *     A permission used once in 90 days (a job on days 0, 90, 180) is cut by a review of the last 30 days on 60 of the 90 review
 *     days from day 90 to day 179, and by a review of the last 90 days on none.
 *  e. A record of use. Entries 0 to 199 (each different), each stored with a hash that covers the one before it (SHA-256), the first
 *     chained to 32 zero bytes. Changing entry i is found at exactly i, for all 200; deleting entry i is found at exactly i for i = 0 to 198 (199) and
 *     not at all for the last; swapping entries i and i + 1 is found at exactly i (199). Cutting off the last k entries (k = 1 to 199)
 *     is not found by the chain alone (0 of 199) and is found by comparing with a head stored apart (199 of 199). A writer who
 *     changes entry i and recomputes every later hash is not found by the chain (0 of 200) and is found against the head stored apart
 *     (200 of 200). Whether the holder of a role can really not write the log is a matter of who holds which permission: not decided by code.
 * Left out: how a real policy language matches wildcards and conditions, and the evaluation order across several policies of
 * an account (cited, not run).
 */
public class BkLeastPrivilege {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-least-privilege " + why);
            System.exit(1);
        }
    }

    static final int ACTIONS = 200, RESOURCES = 1_000;

    /** A statement over the big universe: an effect and a rectangle of actions times resources. */
    static class Stmt {
        final boolean allow;
        final BitSet actions = new BitSet(ACTIONS), resources = new BitSet(RESOURCES);
        Stmt(boolean allow, int aFrom, int aTo, int rFrom, int rTo) {
            this.allow = allow;
            actions.set(aFrom, aTo + 1);
            resources.set(rFrom, rTo + 1);
        }
        boolean matches(int a, int r) { return actions.get(a) && resources.get(r); }
    }

    /** The rule on the page: some allow AND NOT any deny; nothing mentioned means denied. */
    static boolean denyWins(List<Stmt> p, int a, int r) {
        boolean allow = false, deny = false;
        for (Stmt s : p) if (s.matches(a, r)) { if (s.allow) allow = true; else deny = true; }
        return allow && !deny;
    }

    /** Pairs a role holds, found by asking about every pair of the universe. */
    static long held(List<Stmt> p) {
        long n = 0;
        for (int a = 0; a < ACTIONS; a++) for (int r = 0; r < RESOURCES; r++) if (denyWins(p, a, r)) n++;
        return n;
    }

    // statements over a small universe: {effect (1 = allow), action mask, resource mask}
    static boolean hit(int[] s, int a, int r) { return (s[1] >> a & 1) == 1 && (s[2] >> r & 1) == 1; }

    static boolean denyWinsSmall(int[][] p, int a, int r) {
        boolean allow = false, deny = false;
        for (int[] s : p) if (hit(s, a, r)) { if (s[0] == 1) allow = true; else deny = true; }
        return allow && !deny;
    }

    /** A second evaluator: walk the statements and stop at the first deny that mentions the request. */
    static boolean earlyDenySmall(int[][] p, int a, int r) {
        boolean allow = false;
        for (int[] s : p) {
            if (!hit(s, a, r)) continue;
            if (s[0] == 0) return false;
            allow = true;
        }
        return allow;
    }

    /** The broken evaluator: the first statement that mentions the request decides. */
    static boolean firstMatchSmall(int[][] p, int a, int r) {
        for (int[] s : p) if (hit(s, a, r)) return s[0] == 1;
        return false;
    }

    static List<int[]> statements(int actions, int resources) {
        List<int[]> out = new ArrayList<>();
        for (int e = 0; e < 2; e++)
            for (int am = 1; am < (1 << actions); am++)
                for (int rm = 1; rm < (1 << resources); rm++) out.add(new int[] {e, am, rm});
        return out;
    }

    static int allowedMask(int[][] p, int actions, int resources) {
        int mask = 0;
        for (int a = 0; a < actions; a++) for (int r = 0; r < resources; r++) if (denyWinsSmall(p, a, r)) mask |= 1 << (a * resources + r);
        return mask;
    }

    // the record of use
    static byte[] link(byte[] prev, String entry) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(prev);
        md.update(entry.getBytes(StandardCharsets.UTF_8));
        return md.digest();
    }

    static List<byte[]> chain(List<String> entries) throws Exception {
        List<byte[]> out = new ArrayList<>();
        byte[] h = new byte[32];
        for (String e : entries) {
            h = link(h, e);
            out.add(h);
        }
        return out;
    }

    /** Index of the first entry whose hash does not match the stored one, or -1 when everything matches. */
    static int firstBad(List<String> entries, List<byte[]> stored) throws Exception {
        byte[] h = new byte[32];
        for (int i = 0; i < entries.size(); i++) {
            h = link(h, entries.get(i));
            if (i >= stored.size() || !Arrays.equals(h, stored.get(i))) return i;
        }
        return -1;
    }

    static byte[] head(List<String> entries) throws Exception {
        byte[] h = new byte[32];
        for (String e : entries) h = link(h, e);
        return h;
    }

    public static void main(String[] args) throws Exception {
        // a. counting
        List<Stmt> broad = new ArrayList<>(List.of(new Stmt(true, 0, 199, 0, 999)));
        List<Stmt> narrow = new ArrayList<>(List.of(new Stmt(true, 0, 2, 0, 1)));
        long hb = held(broad), hn = held(narrow);
        need(hb == 200_000L && hn == 6, "the broad role should hold 200,000 pairs and the narrow one 6, but " + hb + " and " + hn);
        need(hb / hn == 33_333 && hb % hn == 2, "the ratio should be 33,333 (remainder 2)");
        Stmt fence = new Stmt(false, 199, 199, 0, 999);
        broad.add(fence);
        narrow.add(fence);
        need(held(broad) == 199_000L && held(narrow) == 6, "a deny of action 199 should leave the broad role 199,000 pairs and the narrow one 6");
        need(held(new ArrayList<>()) == 0 && held(new ArrayList<>(List.of(fence))) == 0, "no statement or only a deny should hold nothing (implicit deny)");
        notes.append("broad role " + hb + " pairs, narrow role " + hn + ", ratio " + hb / hn + "; a deny of one action takes 1,000 from the broad role and nothing from the narrow one\n");

        // b. deny wins, exhaustively on small universes
        List<int[]> s22 = statements(2, 2);
        need(s22.size() == 18, "a 2 x 2 universe should have 18 statements");
        int orderDependentFirstMatch = 0, orderDependentRule = 0, ordered22 = 0;
        for (int[] s : s22) for (int[] t : s22) {
            ordered22++;
            int[][] p = {s, t}, q = {t, s};
            boolean firstDiffers = false;
            for (int a = 0; a < 2; a++) for (int r = 0; r < 2; r++) {
                boolean d = denyWinsSmall(p, a, r);
                need(d == denyWinsSmall(q, a, r), "the rule should not depend on order");
                need(d == earlyDenySmall(p, a, r) && d == earlyDenySmall(q, a, r), "the rule should equal the early-deny evaluator");
                need(d == ((hit(s, a, r) && s[0] == 1 || hit(t, a, r) && t[0] == 1) && !(hit(s, a, r) && s[0] == 0 || hit(t, a, r) && t[0] == 0)), "the rule should equal some-allow and not any-deny");
                if (firstMatchSmall(p, a, r) != firstMatchSmall(q, a, r)) firstDiffers = true;
                if (d != denyWinsSmall(q, a, r)) orderDependentRule++;
            }
            if (firstDiffers) orderDependentFirstMatch++;
        }
        need(ordered22 == 324 && orderDependentRule == 0, "324 ordered pairs, none order dependent under the rule");
        need(orderDependentFirstMatch == 98, "a first-match rule should depend on order for exactly 98 of the 324 ordered pairs, but " + orderDependentFirstMatch);

        List<int[]> s32 = statements(3, 2);
        need(s32.size() == 42, "a 3 x 2 universe should have 42 statements");
        int[][] perms = {{0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0}, {2, 0, 1}, {2, 1, 0}};
        int noAllow = 0, triples = 0;
        for (int[] s : s32) for (int[] t : s32) for (int[] u : s32) {
            triples++;
            int[][] base = {s, t, u};
            boolean anyAllow = s[0] == 1 || t[0] == 1 || u[0] == 1;
            if (!anyAllow) noAllow++;
            for (int a = 0; a < 3; a++) for (int r = 0; r < 2; r++) {
                boolean d = denyWinsSmall(base, a, r);
                boolean formulaAllow = false, formulaDeny = false;
                for (int[] x : base) if (hit(x, a, r)) { if (x[0] == 1) formulaAllow = true; else formulaDeny = true; }
                need(d == (formulaAllow && !formulaDeny), "the rule should equal some-allow and not any-deny");
                if (!anyAllow) need(!d, "a policy without an allow should deny every request");
                for (int[] pm : perms) {
                    int[][] q = {base[pm[0]], base[pm[1]], base[pm[2]]};
                    need(denyWinsSmall(q, a, r) == d && earlyDenySmall(q, a, r) == d, "the decision should be the same in every order");
                }
            }
        }
        need(triples == 74_088 && noAllow == 9_261, "74,088 ordered triples of which 9,261 have no allow, but " + triples + " and " + noAllow);
        int monotone = 0, fenced = 0;
        int[] fenceStmt = {0, 0b001, 0b11};
        for (int[] s : s32) for (int[] t : s32) {
            int[][] pair = {s, t};
            int before = allowedMask(pair, 3, 2);
            for (int[] x : s32) {
                int after = allowedMask(new int[][] {s, t, x}, 3, 2);
                if (x[0] == 1) need((before & ~after) == 0, "adding an allow should not remove a permitted request");
                else need((after & ~before) == 0, "adding a deny should not add a permitted request");
                monotone++;
            }
            int withFence = allowedMask(new int[][] {s, t, fenceStmt}, 3, 2);
            for (int r = 0; r < 2; r++) {
                need((withFence >> (0 * 2 + r) & 1) == 0, "a deny of action 0 should leave it denied on resource " + r);
                fenced++;
            }
        }
        need(monotone == 74_088 && fenced == 3_528, "74,088 monotonicity cases and 3,528 fenced requests, but " + monotone + " and " + fenced);
        notes.append("deny wins in every order: 324 ordered pairs (2 x 2) and 74,088 triples x 6 orders (3 x 2) agree with the formula; a first-match rule depends on order for " + orderDependentFirstMatch + " of 324 pairs\n");

        // c. start from nothing
        int[][] needed = {{0, 0}, {0, 1}, {1, 0}, {1, 1}, {2, 0}, {2, 1}};
        SplittableRandom rnd = new SplittableRandom(20261222L);
        List<Stmt> learned = new ArrayList<>(), wide = new ArrayList<>();
        int legit = 0, attacks = 0, legitDenied = 0, wideDenied = 0, attackAllowed = 0;
        for (int i = 0; i < 250; i++) {
            boolean attack = i % 5 == 4;
            int a, r;
            if (attack) {
                do { a = rnd.nextInt(ACTIONS); r = rnd.nextInt(RESOURCES); } while (a <= 2 && r <= 1);
                attacks++;
            } else {
                int[] pair = needed[rnd.nextInt(6)];
                a = pair[0];
                r = pair[1];
                legit++;
            }
            if (!denyWins(learned, a, r)) {
                if (!attack) { legitDenied++; learned.add(new Stmt(true, a, a, r, r)); }
            } else if (attack) attackAllowed++;
            if (!denyWins(wide, a, r) && !attack) { wideDenied++; wide.add(new Stmt(true, a, a, 0, RESOURCES - 1)); }
        }
        need(legit == 200 && attacks == 50, "250 requests should be 200 legitimate and 50 attacks");
        need(legitDenied == 6 && held(learned) == 6, "the learner should be denied 6 times and end with 6 pairs, but " + legitDenied + " and " + held(learned));
        for (int[] pr : needed) need(denyWins(learned, pr[0], pr[1]), "the learner should hold the pair (" + pr[0] + "," + pr[1] + ")");
        need(attackAllowed == 0, "no attack should get through, but " + attackAllowed);
        need(wideDenied == 3 && held(wide) == 3_000 && held(wide) / held(learned) == 500, "the broken learner should be denied 3 times and end with 3,000 pairs, 500 times the narrow role");
        notes.append("start from nothing: " + legitDenied + " denials, ends holding " + held(learned) + " pairs, " + attackAllowed + " of " + attacks + " attacks allowed; granting whole rows ends with " + held(wide) + " pairs\n");

        // d. drift and the cure
        List<Stmt> role = new ArrayList<>(List.of(new Stmt(true, 0, 2, 0, 1)));
        long[] stages = new long[4];
        stages[0] = held(role);
        role.add(new Stmt(true, 0, 199, 7, 7));
        stages[1] = held(role);
        role.add(new Stmt(true, 5, 5, 0, 999));
        stages[2] = held(role);
        role.add(new Stmt(true, 0, 49, 0, 99));
        stages[3] = held(role);
        need(Arrays.equals(stages, new long[] {6, 206, 1_205, 6_050}), "three exceptions should take the role from 6 to 206, 1,205 and 6,050 pairs, but " + Arrays.toString(stages));
        need(stages[3] / stages[0] == 1_008, "the role should hold 1,008 times the 6 pairs after three exceptions");
        long unused = 0;
        for (int a = 0; a < ACTIONS; a++) for (int r = 0; r < RESOURCES; r++) {
            boolean used = a <= 2 && r <= 1;
            if (denyWins(role, a, r) && !used) unused++;
        }
        need(unused == 6_044, "6,044 held pairs should be unused, but " + unused);
        List<Stmt> pruned = new ArrayList<>(List.of(new Stmt(true, 0, 2, 0, 1)));
        need(held(pruned) == 6, "the pruned role should hold 6 pairs");
        int deniedAfterCut = 0, attacksAfterCut = 0;
        for (int[] pr : needed) if (!denyWins(pruned, pr[0], pr[1])) deniedAfterCut++;
        SplittableRandom rnd2 = new SplittableRandom(7L);
        for (int i = 0; i < 50; i++) {
            int a, r;
            do { a = rnd2.nextInt(ACTIONS); r = rnd2.nextInt(RESOURCES); } while (a <= 2 && r <= 1);
            if (denyWins(pruned, a, r)) attacksAfterCut++;
        }
        need(deniedAfterCut == 0 && attacksAfterCut == 0, "after the cut no legitimate request should be denied and no attack allowed");
        int[] wrongDays = new int[2];
        int[] windows = {30, 90};
        for (int k = 0; k < 2; k++) {
            for (int d = 90; d < 180; d++) {
                boolean seen = false;
                for (int u = d - windows[k] + 1; u <= d; u++) if (u % 90 == 0) seen = true;
                if (!seen) wrongDays[k]++;
            }
        }
        need(wrongDays[0] == 60 && wrongDays[1] == 0, "a 30-day review should cut a 90-day job on 60 of 90 days and a 90-day review on none, but " + wrongDays[0] + " and " + wrongDays[1]);
        notes.append("drift: a role of 6 pairs holds " + Arrays.toString(stages) + " after three exceptions (" + unused + " unused); cut back to the used pairs it holds 6; a review of the last 30 days would cut a job that runs every 90 days on " + wrongDays[0] + " of 90 days, a review of 90 days on " + wrongDays[1] + "\n");

        // e. a record of use
        int n = 200;
        List<String> entries = new ArrayList<>();
        for (int i = 0; i < n; i++) entries.add("role" + (i % 7) + " used action" + (i % 13) + " on resource" + i);
        List<byte[]> stored = chain(entries);
        byte[] trustedHead = stored.get(n - 1);
        need(firstBad(entries, stored) == -1 && Arrays.equals(head(entries), trustedHead), "the untouched log should verify");
        int edits = 0, deletes = 0, swaps = 0, cuts = 0, cutsByHead = 0, rewrites = 0, rewritesByHead = 0;
        for (int i = 0; i < n; i++) {
            List<String> e = new ArrayList<>(entries);
            e.set(i, e.get(i) + "x");
            need(firstBad(e, stored) == i, "an edit of entry " + i + " should be found at " + i);
            edits++;
        }
        for (int i = 0; i < n - 1; i++) {
            List<String> e = new ArrayList<>(entries);
            e.remove(i);
            need(firstBad(e, stored) == i, "a deletion of entry " + i + " should be found at " + i);
            deletes++;
            List<String> w = new ArrayList<>(entries);
            Collections.swap(w, i, i + 1);
            need(firstBad(w, stored) == i, "a swap of entries " + i + " and " + (i + 1) + " should be found at " + i);
            swaps++;
        }
        List<String> noLast = new ArrayList<>(entries);
        noLast.remove(n - 1);
        need(firstBad(noLast, stored) == -1, "deleting the last entry should not be found by the chain alone");
        for (int k = 1; k < n; k++) {
            List<String> e = new ArrayList<>(entries.subList(0, n - k));
            need(firstBad(e, stored) == -1, "cutting off " + k + " entries should not be found by the chain alone");
            cuts++;
            need(!Arrays.equals(head(e), trustedHead), "cutting off " + k + " entries should be found against the stored head");
            cutsByHead++;
        }
        for (int i = 0; i < n; i++) {
            List<String> e = new ArrayList<>(entries);
            e.set(i, e.get(i) + "x");
            List<byte[]> redone = chain(e);
            need(firstBad(e, redone) == -1, "a rewrite from entry " + i + " should pass the chain check");
            rewrites++;
            need(!Arrays.equals(head(e), trustedHead), "a rewrite from entry " + i + " should be found against the stored head");
            rewritesByHead++;
        }
        need(edits == 200 && deletes == 199 && swaps == 199 && cuts == 199 && cutsByHead == 199 && rewrites == 200 && rewritesByHead == 200, "the numbers of tamper tests should be 200, 199, 199, 199, 199, 200, 200");
        notes.append("record of use: " + edits + " edits, " + deletes + " deletions and " + swaps + " swaps found at the right entry; cutting the end found by the chain 0 of " + cuts + ", by a head stored apart " + cutsByHead + " of " + cuts + "; a rewrite of the tail found by the chain 0 of " + rewrites + ", by the head " + rewritesByHead + " of " + rewrites + "\n");

        System.out.println("OK B-least-privilege checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
