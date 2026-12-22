// V1 · 2026-12-22 06:57 CST
import java.util.*;

/**
 * Referee for B-replicated-log: the leader puts a command at the next position, an entry is committed when a majority
 * of the copies hold it, and a new leader may be chosen only if it holds every committed entry.
 * The model is five copies (the page's), each with a term and a log of entry terms. The leader appends to its own log
 * and copies its log to any subset of followers; an election is won with a majority of votes, and a voter grants a
 * vote only to a candidate whose log is at least as up to date as its own, and at most once in a term. A leader marks
 * an entry committed after a copy step when a majority hold it with the same history and it is an entry of the
 * leader's own term, and everything before it with it.
 * Checked here:
 *  1. over 40,000 seeded runs of 40 random steps (elections, appends, partial copies, stale leaders still at work):
 *     every elected leader holds every committed entry, committed entries stay on a majority, no index is ever
 *     committed twice with different entries, and no term has two leaders; there are many elections and many commits,
 *     so that the check is not empty;
 *  2. the broken variant, voters that ignore how up to date the candidate is, elects leaders that lack committed
 *     entries and then loses committed entries by copying over them;
 *  3. in any election at least one voter holds each committed entry: every pair of majority sets of 3, 5 and 7 copies
 *     shares a member;
 *  4. the commit time: with 5 copies the entry commits at the reply of the second-fastest follower, so followers that
 *     answer in 2, 3, 4 and 40 ms give 3 ms and the 40 ms copy does not slow it; in general at the (majority - 1)-th
 *     fastest follower, checked over random latencies, and unchanged if the slowest n - majority followers are made
 *     slower still.
 */
public class BkReplicatedLog {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-replicated-log " + why);
            System.exit(1);
        }
    }

    static int majority(int n) { return n / 2 + 1; }

    static class Node {
        int term = 0, votedFor = -1;
        boolean leader = false;
        ArrayList<Integer> log = new ArrayList<>();           // the term of each entry, by position
    }

    /** The candidate's log is at least as up to date as the voter's: later last term, or the same and not shorter. */
    static boolean upToDate(List<Integer> candidate, List<Integer> voter) {
        int lc = candidate.isEmpty() ? 0 : candidate.get(candidate.size() - 1);
        int lv = voter.isEmpty() ? 0 : voter.get(voter.size() - 1);
        return lc > lv || (lc == lv && candidate.size() >= voter.size());
    }

    /** True if log a holds the first i + 1 entries of log b. */
    static boolean holdsPrefix(List<Integer> a, List<Integer> b, int i) {
        if (a.size() <= i) return false;
        for (int k = 0; k <= i; k++) if (!a.get(k).equals(b.get(k))) return false;
        return true;
    }

    /** Seeded runs. Returns {elections, committed entries, leaders lacking a committed entry, runs that lost a committed entry, terms with two leaders, conflicting commits}. */
    static long[] simulate(boolean checkUpToDate, int runs, long seed) {
        final int n = 5, m = majority(n);
        Random r = new Random(seed);
        long elections = 0, commits = 0, lacks = 0, lostRuns = 0, twoLeaders = 0, conflicting = 0;
        for (int run = 0; run < runs; run++) {
            Node[] node = new Node[n];
            for (int i = 0; i < n; i++) node[i] = new Node();
            ArrayList<Integer> committed = new ArrayList<>();           // the term of the committed entry at each position
            int[] leaderOfTerm = new int[200];
            Arrays.fill(leaderOfTerm, -1);
            boolean lost = false;
            for (int step = 0; step < 40; step++) {
                int kind = r.nextInt(100);
                if (kind < 25) {                                         // an election
                    int c = r.nextInt(n);
                    Node cn = node[c];
                    int term = cn.term + 1;
                    cn.term = term; cn.votedFor = c; cn.leader = false;
                    int votes = 1;
                    for (int v = 0; v < n; v++) {
                        if (v == c || r.nextInt(100) >= 70) continue;     // each other voter hears the request with probability 0.7
                        Node vn = node[v];
                        if (vn.term > term) continue;
                        if (vn.term < term) { vn.term = term; vn.votedFor = -1; vn.leader = false; }
                        if ((vn.votedFor == -1 || vn.votedFor == c) && (!checkUpToDate || upToDate(cn.log, vn.log))) { vn.votedFor = c; votes++; }
                    }
                    if (votes >= m) {
                        elections++;
                        cn.leader = true;
                        if (leaderOfTerm[term] != -1 && leaderOfTerm[term] != c) twoLeaders++;
                        leaderOfTerm[term] = c;
                        for (int j = 0; j < committed.size(); j++)
                            if (cn.log.size() <= j || !cn.log.get(j).equals(committed.get(j))) { lacks++; break; }
                    }
                } else {
                    List<Node> leaders = new ArrayList<>();
                    for (Node x : node) if (x.leader) leaders.add(x);
                    if (leaders.isEmpty()) continue;
                    Node leader = leaders.get(r.nextInt(leaders.size()));
                    if (kind < 55) {                                     // the leader puts a command at the next position
                        leader.log.add(leader.term);
                    } else {                                             // the leader copies its log to some followers
                        for (Node f : node) {
                            if (f == leader || r.nextInt(100) >= 60) continue;
                            if (f.term > leader.term) { leader.leader = false; leader.term = f.term; leader.votedFor = -1; break; }
                            if (f.term < leader.term) { f.term = leader.term; f.votedFor = -1; f.leader = false; }
                            f.log = new ArrayList<>(leader.log);
                        }
                        if (leader.leader) {
                            int best = -1;
                            for (int i = 0; i < leader.log.size(); i++) {
                                if (leader.log.get(i) != leader.term) continue;       // only an entry of the leader's own term is counted
                                int count = 0;
                                for (Node x : node) if (holdsPrefix(x.log, leader.log, i)) count++;
                                if (count >= m) best = i;
                            }
                            for (int j = 0; j <= best; j++) {
                                if (j < committed.size()) { if (!committed.get(j).equals(leader.log.get(j))) conflicting++; }
                                else { committed.add(leader.log.get(j)); commits++; }
                            }
                        }
                    }
                }
                for (int j = 0; j < committed.size() && !lost; j++) {    // committed entries stay on a majority
                    int count = 0;
                    for (Node x : node) if (x.log.size() > j && x.log.get(j).equals(committed.get(j))) count++;
                    if (count < m) lost = true;
                }
            }
            if (lost) lostRuns++;
        }
        return new long[]{elections, commits, lacks, lostRuns, twoLeaders, conflicting};
    }

    /** Time at which the entry is held by a majority, running the replies in order; the leader holds it from time 0. */
    static int commitTime(int[] follower, int n) {
        PriorityQueue<Integer> arrivals = new PriorityQueue<>();
        for (int l : follower) arrivals.add(l);
        int held = 1, t = 0;
        while (held < majority(n)) { t = arrivals.poll(); held++; }
        return t;
    }

    public static void main(String[] args) {
        // 1. the protocol, with the rule that voters look at how up to date the candidate is
        long[] good = simulate(true, 40_000, 1569L);
        need(good[0] > 100_000, "the runs should hold many elections, but held " + good[0]);
        need(good[1] > 100_000, "the runs should commit many entries, but committed " + good[1]);
        need(good[2] == 0, good[2] + " elected leaders lacked a committed entry");
        need(good[3] == 0, good[3] + " runs lost a committed entry from the majority");
        need(good[4] == 0, good[4] + " terms had two leaders");
        need(good[5] == 0, good[5] + " positions were committed with two different entries");
        notes.append("40,000 runs, voters check the log: " + good[0] + " elections, " + good[1] + " committed entries, leaders lacking one " + good[2] + ", runs that lost one " + good[3] + "\n");

        // 2. the broken variant: voters ignore how up to date the candidate is
        long[] bad = simulate(false, 40_000, 1569L);
        need(bad[2] > 0, "voters that ignore the candidate's log should elect a leader that lacks a committed entry, but none did");
        need(bad[3] > 0, "such leaders should lose a committed entry by copying over it, but no run did");
        notes.append("40,000 runs, voters do not check: leaders lacking a committed entry " + bad[2] + ", runs that lost one " + bad[3] + "\n");

        // 3. any two majorities share a member
        for (int n : new int[]{3, 5, 7}) {
            List<Integer> sets = new ArrayList<>();
            for (int s = 0; s < (1 << n); s++) if (Integer.bitCount(s) >= majority(n)) sets.add(s);
            for (int a : sets) for (int b : sets) need((a & b) != 0, "n = " + n + ": two majorities should share a copy");
        }

        // 4. the commit time
        need(commitTime(new int[]{2, 3, 4, 40}, 5) == 3, "with replies in 2, 3, 4 and 40 ms five copies should commit at 3 ms");
        need(commitTime(new int[]{2, 3, 4, 4000}, 5) == 3, "making the 40 ms copy slower should not change the commit time");
        Random r = new Random(1570L);
        for (int trial = 0; trial < 5000; trial++) {
            int n = new int[]{3, 5, 7}[r.nextInt(3)];
            int[] l = new int[n - 1];
            for (int i = 0; i < l.length; i++) l[i] = 1 + r.nextInt(100);
            int[] sorted = l.clone();
            Arrays.sort(sorted);
            int t = commitTime(l, n);
            need(t == sorted[majority(n) - 2], "n = " + n + ": the commit time should be the reply of follower number " + (majority(n) - 1) + " in order of speed");
            int[] slower = l.clone();
            for (int i = 0; i < slower.length; i++) if (l[i] > sorted[majority(n) - 2]) slower[i] = l[i] + 1 + r.nextInt(1000);
            need(commitTime(slower, n) == t, "n = " + n + ": slowing the slowest followers should not change the commit time");
        }

        System.out.println("OK B-replicated-log checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
