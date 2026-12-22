// V1 · 2026-12-22 06:55 CST
import java.util.*;

/**
 * Referee for B-leader-election: with n voters a candidate needs a majority, a voter votes once per term, and when the
 * group splits only the side that holds a majority goes on.
 * The model is a term: every voter casts at most one vote, for any candidate, or none; a candidate with at least the
 * majority of votes leads that term. Everything is enumerated, never sampled.
 * Checked here, for n from 1 to 7:
 *  1. the majority n / 2 rounded down plus 1 is the smallest size for which any two groups of that size share a voter
 *     (all pairs of groups tried), and the page's 3 of 5, 2 of 3 and 4 of 7 come out;
 *  2. over all (n + 1)^n ways to vote, never two leaders in one term; the number of ways to vote with exactly one
 *     leader equals the closed form n x sum over j from the majority to n of C(n,j) x n^(n-j); some ways to vote give
 *     no leader at all (a split vote), which is why a new term exists;
 *  3. the broken variant, a voter who may vote for two candidates in one term, does give two leaders (n = 3, 4, 5);
 *  4. failures tolerated = voters - majority: 2 of 5, 1 of 4, 1 of 3, 2 of 6 and no more than for 5 (DR-156, DR-157):
 *     with that many voters down some way to vote elects, with one more down no way to vote elects;
 *  5. a split: whatever way the voters are cut into up to three groups that cannot talk, at most one group holds a
 *     majority; with an odd n a two-way split always leaves one side that goes on, with an even n an even split
 *     (3 and 3 of six) leaves none, so six voters stop where five would not;
 *  6. the sign of life: a follower starts a new term only if no sign of life arrives for a timeout T; with signs sent
 *     every h and delayed by up to J, a leader is never replaced while h + J < T, and the worst-case delays (none, then
 *     J) do make a follower give up when T is below h + J;
 *  7. the voter's own rule with terms: a request for a vote carries a term; an older term is refused, a newer one moves
 *     the voter to it and clears its vote, and within a term it grants one candidate only. Over 20,000 seeded runs of
 *     30 requests in any order, a term never has two leaders and a voter's term never falls; the broken voter, which
 *     ignores whom it already voted for, does make two leaders in a term.
 */
public class BkLeaderElection {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-leader-election " + why);
            System.exit(1);
        }
    }

    static int majority(int n) { return n / 2 + 1; }

    static long choose(int n, int k) {
        if (k < 0 || k > n) return 0;
        long r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }

    static long pow(long b, int e) {
        long r = 1;
        for (int i = 0; i < e; i++) r *= b;
        return r;
    }

    /** One voter with the rule of terms. The broken voter does not remember whom it voted for in a term. */
    static class Voter {
        int term = 0, votedFor = -1;
        final boolean forgets;

        Voter(boolean forgets) { this.forgets = forgets; }

        /** A request for a vote in a term; true if granted. */
        boolean request(int t, int candidate) {
            if (t < term) return false;
            if (t > term) { term = t; votedFor = -1; }
            if (forgets || votedFor == -1 || votedFor == candidate) { votedFor = candidate; return true; }
            return false;
        }
    }

    /** True if every two groups of m voters out of n share a voter, by trying all pairs. */
    static boolean alwaysShare(int n, int m) {
        List<Integer> groups = new ArrayList<>();
        for (int g = 0; g < (1 << n); g++) if (Integer.bitCount(g) == m) groups.add(g);
        for (int a : groups) for (int b : groups) if ((a & b) == 0) return false;
        return true;
    }

    /** Every way for n voters to cast at most one vote each. Returns {most leaders in one term, ways with one leader, ways with none}. */
    static long[] singleVotes(int n) {
        int m = majority(n);
        int base = n + 1;                                       // digit n means no vote
        long total = pow(base, n);
        long most = 0, one = 0, none = 0;
        int[] count = new int[n];
        for (long a = 0; a < total; a++) {
            Arrays.fill(count, 0);
            long x = a;
            for (int v = 0; v < n; v++) {
                int d = (int) (x % base);
                x /= base;
                if (d < n) count[d]++;
            }
            int leaders = 0;
            for (int c : count) if (c >= m) leaders++;
            most = Math.max(most, leaders);
            if (leaders == 1) one++;
            if (leaders == 0) none++;
        }
        return new long[]{most, one, none};
    }

    /** The broken variant: a voter may vote for up to two candidates in one term. Returns the most leaders in one term. */
    static int doubleVotes(int n) {
        int m = majority(n);
        List<Integer> options = new ArrayList<>();             // sets of at most two candidates, as bit masks
        for (int s = 0; s < (1 << n); s++) if (Integer.bitCount(s) <= 2) options.add(s);
        int k = options.size();
        long total = pow(k, n);
        int most = 0;
        int[] count = new int[n];
        for (long a = 0; a < total; a++) {
            Arrays.fill(count, 0);
            long x = a;
            for (int v = 0; v < n; v++) {
                int set = options.get((int) (x % k));
                x /= k;
                for (int c = 0; c < n; c++) if ((set >> c & 1) != 0) count[c]++;
            }
            int leaders = 0;
            for (int c : count) if (c >= m) leaders++;
            most = Math.max(most, leaders);
        }
        return most;
    }

    /** True if some way for the live voters to vote (each for any live candidate, or none) gives a candidate the majority of the whole group. */
    static boolean canElect(int n, int live) {
        if (live == 0) return false;
        int m = majority(n);
        int base = live + 1;
        long total = pow(base, live);
        int[] count = new int[live];
        for (long a = 0; a < total; a++) {
            Arrays.fill(count, 0);
            long x = a;
            for (int v = 0; v < live; v++) {
                int d = (int) (x % base);
                x /= base;
                if (d < live) count[d]++;
            }
            for (int c : count) if (c >= m) return true;
        }
        return false;
    }

    /** Followers hear a sign of life every h ms plus a delay; true if some follower gave up (no sign for T ms) over the given delays. */
    static boolean gaveUp(long h, long timeout, long[] delays) {
        long lastArrival = 0;                                  // the first sign has arrived at time 0
        for (int i = 0; i < delays.length; i++) {
            long arrival = (i + 1) * h + delays[i];
            if (arrival - lastArrival > timeout) return true;
            lastArrival = arrival;
        }
        return false;
    }

    public static void main(String[] args) {
        // 1. the majority is the smallest size for which any two groups share a voter
        for (int n = 1; n <= 7; n++) {
            int smallest = -1;
            for (int m = 1; m <= n; m++) {
                boolean share = alwaysShare(n, m);
                need(share == (2 * m > n), "n = " + n + ", groups of " + m + ": any two share a voter exactly when 2m > n");
                if (share && smallest < 0) smallest = m;
            }
            need(smallest == majority(n), "n = " + n + ": the smallest groups that always share a voter should be the majority " + majority(n) + ", but were " + smallest);
        }
        need(majority(5) == 3 && majority(3) == 2 && majority(7) == 4, "the page's 3 of 5, 2 of 3 and 4 of 7");

        // 2. one vote each: never two leaders in one term; the number of ways with one leader has a closed form
        for (int n = 1; n <= 7; n++) {
            long[] r = singleVotes(n);
            long closed = 0;
            for (int j = majority(n); j <= n; j++) closed += choose(n, j) * pow(n, n - j);
            closed *= n;
            need(r[0] <= 1, "n = " + n + ": the most leaders in one term should be 1, but was " + r[0]);
            need(r[1] == closed, "n = " + n + ": ways with one leader " + r[1] + " should be " + closed);
            need(r[1] + r[2] == pow(n + 1, n), "n = " + n + ": every way to vote has one leader or none");
            if (n >= 2) need(r[2] > 0, "n = " + n + ": a split vote with no leader should be possible");
            notes.append("n = " + n + ": " + pow(n + 1, n) + " ways to vote, " + r[1] + " with one leader, " + r[2] + " with none, never two\n");
        }

        // 3. the broken variant: two votes per voter
        for (int n = 3; n <= 5; n++) {
            int most = doubleVotes(n);
            need(most >= 2, "n = " + n + ": a voter who votes twice should make two leaders possible, but the most was " + most);
            notes.append("n = " + n + ": with two votes each, up to " + most + " leaders in one term\n");
        }

        // 4. failures tolerated
        int[] tolerates = new int[8];
        for (int n = 1; n <= 7; n++) {
            int tolerated = -1;
            for (int f = 0; f < n; f++) {
                boolean can = canElect(n, n - f);
                need(can == (f <= n - majority(n)), "n = " + n + ", " + f + " voters down: an election should be possible exactly up to n - majority lost");
                if (can) tolerated = f;
            }
            need(tolerated == n - majority(n), "n = " + n + ": failures tolerated should be voters - majority, but was " + tolerated);
            tolerates[n] = tolerated;
        }
        need(tolerates[5] == 2 && tolerates[4] == 1 && tolerates[3] == 1, "DR-156: five voters tolerate 2, four tolerate 1, three tolerate 1");
        need(majority(6) == 4 && tolerates[6] == 2 && tolerates[6] == tolerates[5], "DR-157: six voters need 4 and tolerate 2, no more than five");
        for (int k = 1; k <= 3; k++) need(tolerates[2 * k] == tolerates[2 * k - 1], "a group of " + 2 * k + " should tolerate no more failures than " + (2 * k - 1));

        // 5. a split: at most one group holds a majority
        for (int n = 1; n <= 7; n++) {
            long total = pow(3, n);
            int m = majority(n);
            for (long a = 0; a < total; a++) {
                int[] size = new int[3];
                long x = a;
                for (int v = 0; v < n; v++) { size[(int) (x % 3)]++; x /= 3; }
                int holding = 0;
                for (int s : size) if (s >= m) holding++;
                need(holding <= 1, "n = " + n + ": two groups of a split both hold a majority");
            }
            long none = 0;
            for (long a = 0; a < (1L << n); a++) {
                int sizeA = Long.bitCount(a), sizeB = n - sizeA;
                int holding = (sizeA >= m ? 1 : 0) + (sizeB >= m ? 1 : 0);
                if (holding == 0) none++;
                need(holding <= 1, "n = " + n + ": two sides of a two-way split both hold a majority");
            }
            need(none == (n % 2 == 0 ? choose(n, n / 2) : 0), "n = " + n + ": two-way splits that leave no side with a majority should be " + (n % 2 == 0 ? choose(n, n / 2) : 0) + ", but were " + none);
            notes.append("n = " + n + ": two-way splits with no side able to go on: " + none + " of " + (1L << n) + "\n");
        }

        // 6. the sign of life
        long h = 1000, jitter = 500;
        Random random = new Random(1561L);
        for (long timeout : new long[]{h + jitter + 1, 2000, 5000}) {
            long[] delays = new long[10_000];
            for (int i = 0; i < delays.length; i++) delays[i] = random.nextInt((int) jitter + 1);
            need(!gaveUp(h, timeout, delays), "with T = " + timeout + " above h + J = " + (h + jitter) + " no follower should give up on a live leader");
        }
        long[] worst = new long[10];
        for (int i = 0; i < worst.length; i++) worst[i] = i % 2 == 0 ? 0 : jitter;       // none, then J: the two signs are h + J apart
        need(gaveUp(h, h + jitter - 1, worst), "worst-case delays should make a follower give up when T is below h + J");
        need(!gaveUp(h, h + jitter, worst), "a timeout of h + J should just hold with the same delays");

        // 7. the voter's own rule with terms
        int voters = 5, wantMajority = majority(voters);
        long twoLeadersCorrect = 0, twoLeadersBroken = 0;
        Random rnd = new Random(1562L);
        for (int run = 0; run < 20_000; run++) {
            Voter[] right = new Voter[voters], wrong = new Voter[voters];
            for (int i = 0; i < voters; i++) { right[i] = new Voter(false); wrong[i] = new Voter(true); }
            boolean[][][] grantedRight = new boolean[4][voters][voters], grantedWrong = new boolean[4][voters][voters];   // [term][candidate][voter]
            int[][] votedInTerm = new int[voters][4];              // the candidate a voter granted in a term, +1; 0 for none
            for (int i = 0; i < voters; i++) Arrays.fill(votedInTerm[i], 0);
            for (int request = 0; request < 30; request++) {
                int term = 1 + rnd.nextInt(3), candidate = rnd.nextInt(voters), voter = rnd.nextInt(voters);
                int before = right[voter].term;
                if (right[voter].request(term, candidate)) {
                    grantedRight[term][candidate][voter] = true;
                    need(votedInTerm[voter][term] == 0 || votedInTerm[voter][term] == candidate + 1, "a voter granted two candidates in one term");
                    votedInTerm[voter][term] = candidate + 1;
                    need(term >= before, "a vote was granted for an older term");
                }
                need(right[voter].term >= before, "a voter's term fell");
                if (wrong[voter].request(term, candidate)) grantedWrong[term][candidate][voter] = true;
            }
            for (int term = 1; term <= 3; term++) {
                int leadersRight = 0, leadersWrong = 0;
                for (int c = 0; c < voters; c++) {
                    int a = 0, b = 0;
                    for (int v = 0; v < voters; v++) { if (grantedRight[term][c][v]) a++; if (grantedWrong[term][c][v]) b++; }
                    if (a >= wantMajority) leadersRight++;
                    if (b >= wantMajority) leadersWrong++;
                }
                if (leadersRight > 1) twoLeadersCorrect++;
                if (leadersWrong > 1) twoLeadersBroken++;
            }
        }
        need(twoLeadersCorrect == 0, "with the voter's rule two leaders were made in one term in " + twoLeadersCorrect + " cases");
        need(twoLeadersBroken > 0, "a voter that forgets whom it voted for should make two leaders in a term, but never did");
        notes.append("20,000 runs of 30 requests, five voters: terms with two leaders " + twoLeadersCorrect + " with the rule, " + twoLeadersBroken + " with a voter that forgets its vote\n");

        System.out.println("OK B-leader-election checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
