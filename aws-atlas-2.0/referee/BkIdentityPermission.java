// V1 · 2026-12-23 00:18 CST
/*
 * B-identity-permission referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page claims: a request names a who, an action and a resource; it is allowed when some statement allows it and no
 * statement denies it; permissions are written as patterns, not one line per combination; the same policy answers
 * differently for different holders. The vendor's own evaluation order (F004, F005) and the root-user lists (F430, F723)
 * come from its documentation and are not played: this class plays the rule as the page states it, as a model.
 *
 * Model. A statement is an effect (allow or deny) plus three glob patterns for who, action and resource; a star matches any
 * run of characters and a question mark one character. The evaluator checks every statement against a request. A second
 * implementation builds the set of requests each effect covers over the whole universe and subtracts. Two broken variants:
 * first matching statement decides, and any allow beats a deny.
 *
 * Checks (every number derived before the first run by a separate Python program with its own matcher, plus hand
 * inclusion and exclusion for the large universe; none widened):
 *  1. A universe of 4 holders (alice, bob, carol, dave) x 6 actions (s3:Get, s3:Put, s3:Delete, db:Read, db:Write, db:Drop)
 *     x 6 resources (two log objects and two data objects in a bucket, two tables) = 144 requests; six statements:
 *     allow anyone s3:* on bucket/*; allow alice db:* on table/*; allow bob db:Read on table/*; deny anyone s3:Delete on
 *     bucket/data/*; deny anyone db:Drop on anything; allow carol anything. 1a: the evaluator and the set-difference
 *     implementation agree on all 144 requests and 64 are allowed. 1b: 16 requests are matched by an allow and a deny. 1c: 48
 *     requests are matched by no statement. (That the 16 are refused and the 48 refused by default is implied by 1a and 2c,
 *     so it is not a check of its own.)
 *  2. 2a: over all 720 orderings of the six statements the answers never change. 2b: the variant where the first matching
 *     statement decides changes the answers in 624 of the 720 orderings. 2c: the variant where any allow beats a deny
 *     differs from the rule on exactly those 16 requests.
 *  3. Holders. 3a: the numbers of allowed requests for alice, bob, carol, dave are 14, 12, 28, 10, and in 18 of the 36 (action,
 *     resource) pairs at least two holders get different answers.
 *  4. Patterns. 50 holders (user00 to user49) x 200 actions (svc00:op0 to svc19:op9) x 1,000 resources (bucket-0/obj00 to
 *     bucket-9/obj99) = 10,000,000 combinations (DR-101), four statements: allow user* anything; deny any holder
 *     svc1?:op9 anywhere (500,000); deny user4* anything in bucket-9/* (200,000); deny any holder svc00:* (500,000). The deny
 *     union is 500,000 + 200,000 + 500,000 - 10,000 - 10,000 = 1,180,000, so 8,820,000 are allowed; every combination is
 *     enumerated.
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class BkIdentityPermission {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-identity-permission " + why);
            System.exit(1);
        }
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    // ---------- glob matching ----------
    static boolean glob(String pattern, String text) {
        int p = 0, t = 0, star = -1, mark = 0;
        while (t < text.length()) {
            if (p < pattern.length() && (pattern.charAt(p) == '?' || pattern.charAt(p) == text.charAt(t))) {
                p++;
                t++;
            } else if (p < pattern.length() && pattern.charAt(p) == '*') {
                star = p++;
                mark = t;
            } else if (star >= 0) {
                p = star + 1;
                t = ++mark;
            } else {
                return false;
            }
        }
        while (p < pattern.length() && pattern.charAt(p) == '*') p++;
        return p == pattern.length();
    }

    static final class Statement {
        final boolean allow;
        final String who, action, resource;

        Statement(boolean allow, String who, String action, String resource) {
            this.allow = allow;
            this.who = who;
            this.action = action;
            this.resource = resource;
        }

        boolean matches(String w, String a, String r) {
            return glob(who, w) && glob(action, a) && glob(resource, r);
        }
    }

    // ---------- the rule and its variants ----------
    static boolean rule(List<Statement> policy, String w, String a, String r) {
        boolean allowed = false, denied = false;
        for (Statement s : policy) {
            if (!s.matches(w, a, r)) continue;
            if (s.allow) allowed = true;
            else denied = true;
        }
        return allowed && !denied;
    }

    static boolean firstMatchWins(List<Statement> policy, String w, String a, String r) {
        for (Statement s : policy) if (s.matches(w, a, r)) return s.allow;
        return false;
    }

    static boolean anyAllowWins(List<Statement> policy, String w, String a, String r) {
        for (Statement s : policy) if (s.allow && s.matches(w, a, r)) return true;
        return false;
    }

    static void permute(List<Statement> items, int k, List<List<Statement>> out) {
        if (k == items.size()) {
            out.add(new ArrayList<>(items));
            return;
        }
        for (int i = k; i < items.size(); i++) {
            java.util.Collections.swap(items, k, i);
            permute(items, k + 1, out);
            java.util.Collections.swap(items, k, i);
        }
    }

    static void partSmallUniverse() {
        String[] whos = {"alice", "bob", "carol", "dave"};
        String[] actions = {"s3:Get", "s3:Put", "s3:Delete", "db:Read", "db:Write", "db:Drop"};
        String[] resources = {"bucket/logs/a", "bucket/logs/b", "bucket/data/a", "bucket/data/b", "table/orders", "table/users"};
        List<Statement> policy = new ArrayList<>();
        policy.add(new Statement(true, "*", "s3:*", "bucket/*"));
        policy.add(new Statement(true, "alice", "db:*", "table/*"));
        policy.add(new Statement(true, "bob", "db:Read", "table/*"));
        policy.add(new Statement(false, "*", "s3:Delete", "bucket/data/*"));
        policy.add(new Statement(false, "*", "db:Drop", "*"));
        policy.add(new Statement(true, "carol", "*", "*"));

        // second implementation: the set of requests each effect covers, then subtract
        int total = whos.length * actions.length * resources.length;
        boolean[] allowSet = new boolean[total], denySet = new boolean[total];
        int idx = 0;
        for (String w : whos)
            for (String a : actions)
                for (String r : resources) {
                    for (Statement s : policy) if (s.matches(w, a, r)) (s.allow ? allowSet : denySet)[idx] = true;
                    idx++;
                }
        long mismatches = 0, allowedCount = 0, contested = 0, unmatched = 0, abdDiff = 0;
        boolean[] base = new boolean[total];
        idx = 0;
        for (String w : whos)
            for (String a : actions)
                for (String r : resources) {
                    boolean got = rule(policy, w, a, r);
                    base[idx] = got;
                    if (got != (allowSet[idx] && !denySet[idx])) mismatches++;
                    if (got) allowedCount++;
                    if (allowSet[idx] && denySet[idx]) contested++;
                    if (!allowSet[idx] && !denySet[idx]) unmatched++;
                    if (anyAllowWins(policy, w, a, r) != got) abdDiff++;
                    idx++;
                }
        need(total == 144 && mismatches == 0 && allowedCount == 64, "1a requests " + total + ", mismatches " + mismatches + ", allowed " + allowedCount);
        need(contested == 16, "1b requests matched by an allow and a deny: " + contested);
        need(unmatched == 48, "1c requests matched by no statement: " + unmatched);

        List<List<Statement>> orders = new ArrayList<>();
        permute(new ArrayList<>(policy), 0, orders);
        long ruleChanges = 0, firstChanges = 0;
        for (List<Statement> order : orders) {
            boolean ruleSame = true, firstSame = true;
            idx = 0;
            for (String w : whos)
                for (String a : actions)
                    for (String r : resources) {
                        if (rule(order, w, a, r) != base[idx]) ruleSame = false;
                        if (firstMatchWins(order, w, a, r) != base[idx]) firstSame = false;
                        idx++;
                    }
            if (!ruleSame) ruleChanges++;
            if (!firstSame) firstChanges++;
        }
        need(orders.size() == 720 && ruleChanges == 0, "2a orderings " + orders.size() + ", orderings that change the answers " + ruleChanges);
        need(firstChanges == 624, "2b first-match variant changes the answers in " + firstChanges + " orderings");
        need(abdDiff == 16, "2c allow-beats-deny variant differs on " + abdDiff + " requests");

        long[] perHolder = new long[whos.length];
        long differing = 0;
        for (int a = 0; a < actions.length; a++)
            for (int r = 0; r < resources.length; r++) {
                boolean any = false, all = true;
                for (int w = 0; w < whos.length; w++) {
                    boolean ok = rule(policy, whos[w], actions[a], resources[r]);
                    if (ok) perHolder[w]++;
                    any |= ok;
                    all &= ok;
                }
                if (any && !all) differing++;
            }
        need(Arrays.equals(perHolder, new long[]{14, 12, 28, 10}) && differing == 18, "3a allowed per holder " + Arrays.toString(perHolder) + ", pairs that differ " + differing);
        note("small universe: " + total + " requests, " + allowedCount + " allowed, " + contested + " matched by an allow and a deny, " + unmatched + " matched by nothing; allowed per holder "
                + Arrays.toString(perHolder) + "; " + differing + " of 36 (action, resource) pairs get different answers for different holders; first-match-wins changes the answers in " + firstChanges
                + " of " + orders.size() + " orderings, the rule in " + ruleChanges + "; any-allow-wins differs on " + abdDiff + " requests");
    }

    static void partPatterns() {
        String[] whos = new String[50], actions = new String[200], resources = new String[1_000];
        for (int i = 0; i < 50; i++) whos[i] = String.format(Locale.ROOT, "user%02d", i);
        for (int i = 0; i < 20; i++) for (int j = 0; j < 10; j++) actions[i * 10 + j] = String.format(Locale.ROOT, "svc%02d:op%d", i, j);
        for (int i = 0; i < 10; i++) for (int j = 0; j < 100; j++) resources[i * 100 + j] = String.format(Locale.ROOT, "bucket-%d/obj%02d", i, j);
        Statement[] policy = {
                new Statement(true, "user*", "*", "*"),
                new Statement(false, "*", "svc1?:op9", "*"),
                new Statement(false, "user4*", "*", "bucket-9/*"),
                new Statement(false, "*", "svc00:*", "*")};
        boolean[][] w = new boolean[policy.length][50], a = new boolean[policy.length][200], r = new boolean[policy.length][1_000];
        for (int s = 0; s < policy.length; s++) {
            for (int i = 0; i < 50; i++) w[s][i] = glob(policy[s].who, whos[i]);
            for (int i = 0; i < 200; i++) a[s][i] = glob(policy[s].action, actions[i]);
            for (int i = 0; i < 1_000; i++) r[s][i] = glob(policy[s].resource, resources[i]);
        }
        long combinations = 0, allowed = 0;
        for (int i = 0; i < 50; i++)
            for (int j = 0; j < 200; j++)
                for (int k = 0; k < 1_000; k++) {
                    combinations++;
                    boolean yes = false, no = false;
                    for (int s = 0; s < policy.length; s++) {
                        if (!(w[s][i] && a[s][j] && r[s][k])) continue;
                        if (policy[s].allow) yes = true;
                        else no = true;
                    }
                    if (yes && !no) allowed++;
                }
        need(combinations == 10_000_000L && policy.length == 4 && allowed == 8_820_000L, "4a combinations " + combinations + ", statements " + policy.length + ", allowed " + allowed);
        note("patterns: " + c(combinations) + " combinations (50 x 200 x 1,000) described by " + policy.length + " statements; " + c(allowed) + " allowed, " + c(combinations - allowed) + " refused by the three denies together");
    }

    public static void main(String[] args) {
        partSmallUniverse();
        partPatterns();
        System.out.println("OK B-identity-permission checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
