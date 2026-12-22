// V1 · 2026-12-22 06:53 CST
import java.util.*;

/**
 * Referee for B-quorum-store: n copies, a write waits for w, a read asks r, and r + w > n makes the read meet the newest write.
 * The model is operational, not the set argument of D05: every copy holds a version number; a write of version v is
 * stored on exactly w copies (the ones that answered in time) and the others keep what they had; a read asks r copies
 * and keeps the answer with the highest version.
 * Checked here, for every n from 1 to 6 and every w and r from 1 to n, over every choice of the copies involved:
 *  1. two writes (versions 1 and 2, each to any w copies) and then a read of any r copies: the read returns version 2
 *     in every case exactly when r + w > n, and the number of cases in which it returns an older one is
 *     C(n,w) x C(n,w) x C(n-w,r) (the read set lies wholly outside the newest write set);
 *  2. the smallest read quorum that is never stale is n - w + 1: 3 for 5 copies and w = 3 (DR-012);
 *  3. losses: with f copies down an operation can still finish only if it needs no more than the live ones, so writes
 *     survive n - w lost copies and reads n - r, and the page's three cases for n = 3 come out: w = 2 and r = 2
 *     survives one on each side; w = 3 and r = 1 reads with two down but writes with none; w = 1 and r = 1 survives two
 *     and can be stale (it fails the first check);
 *  4. speed: an operation finishes when the q-th reply arrives, so with replies in 2, 3 and 40 ms the write of w = 3
 *     takes 40 ms and the read of r = 1 takes 2 ms, while w = 2 and r = 2 take 3 ms each;
 *  5. where the version comes from: two clients write one after the other, the second after the first has finished.
 *     With a counter (the second client first asks a read quorum for the highest version and adds one) the read
 *     returns the second write in every case; with a client clock that runs behind by more than the time between the
 *     writes, the second write has the lower version and every read returns the first; with clocks that agree
 *     it works, so it is the skew that breaks it.
 */
public class BkQuorumStore {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-quorum-store " + why);
            System.exit(1);
        }
    }

    static long choose(int n, int k) {
        if (k < 0 || k > n) return 0;
        long r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }

    /** Every subset of {0..n-1} with k members, as a bit mask. */
    static List<Integer> subsets(int n, int k) {
        List<Integer> out = new ArrayList<>();
        for (int m = 0; m < (1 << n); m++) if (Integer.bitCount(m) == k) out.add(m);
        return out;
    }

    /** Highest version held among the copies of the read set. */
    static int read(int[] version, int set) {
        int best = -1;
        for (int i = 0; i < version.length; i++) if ((set >> i & 1) != 0) best = Math.max(best, version[i]);
        return best;
    }

    static void write(int[] version, int set, int v) {
        for (int i = 0; i < version.length; i++) if ((set >> i & 1) != 0) version[i] = v;
    }

    /** Number of (first write set, second write set, read set) cases in which the read does not return version 2. */
    static long stale(int n, int w, int r) {
        long bad = 0;
        for (int w1 : subsets(n, w))
            for (int w2 : subsets(n, w))
                for (int rs : subsets(n, r)) {
                    int[] version = new int[n];                 // every copy starts at version 0
                    write(version, w1, 1);
                    write(version, w2, 2);
                    if (read(version, rs) != 2) bad++;
                }
        return bad;
    }

    /** Most copies that can be down, whichever they are, while an operation that needs q live copies can still finish. */
    static int survives(int n, int q) {
        int best = -1;
        for (int f = 0; f <= n; f++) {
            boolean always = true;
            for (int down : subsets(n, f)) if (n - Integer.bitCount(down) < q) always = false;
            if (always) best = f;
        }
        return best;
    }

    /** Time at which the q-th reply arrives, by running the arrivals in order. */
    static int timeOfQthReply(int[] latency, int q) {
        PriorityQueue<Integer> arrivals = new PriorityQueue<>();
        for (int l : latency) arrivals.add(l);
        int t = 0;
        for (int i = 0; i < q; i++) t = arrivals.poll();
        return t;
    }

    /**
     * Two writes in turn, then a read, over every choice of sets. Returns the number of cases in which the read does not
     * return the second client's value. A version is a counter if the second client reads a quorum first; otherwise it is
     * a timestamp: the first client writes at time 100 and the second at time 110, and the second client's clock is
     * behind by the skew (in the same units).
     */
    static long staleByVersionSource(int n, int w, int r, boolean counter, int skew) {
        long bad = 0;
        for (int w1 : subsets(n, w))
            for (int rb : subsets(n, r))
                for (int w2 : subsets(n, w))
                    for (int rs : subsets(n, r)) {
                        int[] version = new int[n];
                        int vA = counter ? 1 : 100;
                        write(version, w1, vA);
                        int vB = counter ? read(version, rb) + 1 : 110 - skew;
                        // a copy keeps the higher version if it holds one already (a lower stamp does not overwrite)
                        for (int i = 0; i < n; i++) if ((w2 >> i & 1) != 0 && version[i] < vB) version[i] = vB;
                        if (read(version, rs) != vB) bad++;
                    }
        return bad;
    }

    public static void main(String[] args) {
        // 1 and 2. the read meets the newest write exactly when r + w > n; the smallest safe read quorum is n - w + 1
        for (int n = 1; n <= 6; n++)
            for (int w = 1; w <= n; w++) {
                int smallestSafe = -1;
                for (int r = 1; r <= n; r++) {
                    long bad = stale(n, w, r);
                    long expected = choose(n, w) * choose(n, w) * choose(n - w, r);
                    need(bad == expected, "n = " + n + ", w = " + w + ", r = " + r + ": stale cases " + bad + " should be C(n,w) x C(n,w) x C(n-w,r) = " + expected);
                    need((bad == 0) == (r + w > n), "n = " + n + ", w = " + w + ", r = " + r + ": the read should be never stale exactly when r + w > n");
                    if (bad == 0 && smallestSafe < 0) smallestSafe = r;
                }
                need(smallestSafe == n - w + 1, "n = " + n + ", w = " + w + ": the smallest safe read quorum should be n - w + 1, but was " + smallestSafe);
            }
        int smallest = 1;
        while (stale(5, 3, smallest) != 0) smallest++;
        need(smallest == 3, "DR-012: five copies and a write quorum of three need a read quorum of three, but the search found " + smallest);

        // 3. copies lost: an operation needs as many live copies as its quorum
        for (int n = 1; n <= 6; n++)
            for (int q = 1; q <= n; q++)
                need(survives(n, q) == n - q, "n = " + n + ", quorum " + q + ": lost copies survived should be n - q, but was " + survives(n, q));
        int[][] cases = {{2, 2}, {3, 1}, {1, 1}};
        for (int[] c : cases) {
            int w = c[0], r = c[1];
            boolean fresh = stale(3, w, r) == 0;
            notes.append("n = 3, w = " + w + ", r = " + r + ": " + (fresh ? "never stale" : "can be stale (share of cases " + choose(3 - w, r) + "/" + choose(3, r) + ")")
                    + ", writes survive " + survives(3, w) + " lost, reads survive " + survives(3, r) + " lost\n");
        }
        need(stale(3, 2, 2) == 0 && survives(3, 2) == 1, "w = 2 and r = 2 should be fresh and survive one lost copy on each side");
        need(stale(3, 3, 1) == 0 && survives(3, 3) == 0 && survives(3, 1) == 2, "w = 3 and r = 1 should be fresh, with writes failing at one lost copy and reads surviving two");
        need(stale(3, 1, 1) > 0 && survives(3, 1) == 2, "w = 1 and r = 1 gives 2, which is not above 3, so reads can be stale, though both survive two lost copies");

        // 4. an operation finishes at the q-th reply
        int[] latency = {2, 3, 40};
        need(timeOfQthReply(latency, 2) == 3, "w = 2 and r = 2 should take 3 ms");
        need(timeOfQthReply(latency, 3) == 40, "w = 3 should take as long as the slowest copy, 40 ms");
        need(timeOfQthReply(latency, 1) == 2, "r = 1 should take as long as the fastest copy, 2 ms");
        Random random = new Random(1201L);
        for (int trial = 0; trial < 2000; trial++) {
            int n = 1 + random.nextInt(7);
            int[] l = new int[n];
            for (int i = 0; i < n; i++) l[i] = 1 + random.nextInt(100);
            int[] sorted = l.clone();
            Arrays.sort(sorted);
            for (int q = 1; q <= n; q++) need(timeOfQthReply(l, q) == sorted[q - 1], "the q-th reply should arrive at the q-th smallest latency");
        }

        // 5. where the version comes from, with two sequential writers: n = 3, w = 2, r = 2 and n = 5, w = 3, r = 3
        int[][] shapes = {{3, 2, 2}, {5, 3, 3}};
        for (int[] s : shapes) {
            int n = s[0], w = s[1], r = s[2];
            long total = choose(n, w) * choose(n, r) * choose(n, w) * choose(n, r);
            long viaCounter = staleByVersionSource(n, w, r, true, 0);
            long behind = staleByVersionSource(n, w, r, false, 50);          // second client's clock 50 behind, the writes 10 apart
            long agree = staleByVersionSource(n, w, r, false, 0);
            long slightly = staleByVersionSource(n, w, r, false, 5);         // behind by less than the time between the writes
            need(viaCounter == 0, "n = " + n + ": with a counter the read should always return the second write, but " + viaCounter + " cases did not");
            need(behind == total, "n = " + n + ": with a clock behind by more than the gap, every read should return the first write, but only " + behind + " of " + total + " did");
            need(agree == 0, "n = " + n + ": with clocks that agree the read should return the second write");
            need(slightly == 0, "n = " + n + ": a skew smaller than the gap should not matter");
            notes.append("n = " + n + ", w = " + w + ", r = " + r + ": cases " + total + ", wrong answers with a counter " + viaCounter + ", with a clock 50 behind " + behind + ", with agreeing clocks " + agree + "\n");
        }

        System.out.println("OK B-quorum-store checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
