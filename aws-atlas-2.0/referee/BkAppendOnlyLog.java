// V1 · 2026-12-22 18:44 CST
import java.util.*;

/*
 * Referee for B-append-only-log: a record gets the next position and is never changed, every reader sees the same order, a reader keeps its own position and resumes after a
 * crash, records are dropped from the front by retention, and 1,000 records a second of 1,000 bytes is 86.4 GB a day and 604.8 GB for seven days.
 * Model: the log under test keeps its records in segments of 64, so a position is a number that is never renumbered when old segments are freed; it is compared operation by operation
 * with a plain list that remembers where it starts. A reader is a loop with two steps per record, handling it (a side effect that is counted) and saving its position (durable);
 * the order of the two steps is what is varied. A crash wipes the reader's memory and nothing else. Time is whole ticks, one record a tick unless the check says otherwise.
 * Not run, and why: the throughput ceiling of one lane (Q08, the page's Cost line) and the price of storage; they are a rate and a bill, not a behaviour of the log.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Log against list. 20,000 seeded operations (70 percent append, 25 percent read of any position from -2 to 3 past the end, 5 percent trim): the position returned by every
 *     append, the readable range, and every read (the record, or an exception from both) agree. Segments freed: segs x 64 < (end - start) + 2 x 64 (base lies above start - 64
 *     and a segment holds 64). A log that renumbers after a trim (the broken variant) fails: 100 appended, 40 trimmed, positions 40 to 99 should still name r40 to r99: the log
 *     names all 60 and the renumbering variant none (positions 40 to 59 name r80 to r99, positions 60 to 99 do not exist).
 *  b. Same order. Three readers with their own batch sizes (1 to 50) read while a producer appends 5,000 records in chunks of 1 to 40: each reader collects exactly r0 to r4999.
 *  c. Where the position is saved, crash before every step of a run of n = 6 records (12 steps, two per record). Handle then save: crash before step j: j even, nothing repeated;
 *     j odd, record (j - 1) / 2 is handled twice; no record is ever missed, so 6 of the 12 crash points repeat one record and none loses one. Save then handle: j odd, record
 *     (j - 1) / 2 is never handled; 6 of 12 lose one record and none repeats one. Many crashes (seeded, a crash before a step with chance 1 in 50, n = 500, 300 runs): handle
 *     then save never misses a record and handles exactly n + (crashes at odd steps) times; save then handle never repeats a record and handles exactly n - (crashes at odd steps)
 *     times. Saving after a batch of 10: n = 30 gives 33 steps (30 handles and 3 saves); a crash before a step with m handles done since the last save repeats exactly m records,
 *     m = 0 to 10, so at most 10 and, summed over the 33 crash points, 3 x (0 + 1 + ... + 10) = 165.
 *  d. Retention. The producer writes a record a tick and the log keeps the last R. A reader at the head that stalls for s ticks has lost max(0, s - R) records when it comes
 *     back (head h + s, first kept position h + s - R, reader at h). Grid s = 0 to 200, R = 10, 50, 100.
 *  e. Bytes. Appending 1,000 records of 1,000 bytes a second: 1,000,000 bytes after one second (1 MB), 86,400,000,000 after a day (86.4 GB, positions 0 to 86,399,999), and
 *     604,800,000,000 after seven days (604.8 GB, DR-134).
 *  f. Order comes from positions. Two writers whose clocks differ by 5 ticks append alternately (writer A's stamp is the tick, writer B's is the tick - 5): of 20 records, 19 pairs
 *     are in the wrong order by stamp (10 pairs i, i + 1 and 9 pairs i, i + 3 with i even) and none by position. A log that orders by stamp when read changes what a position
 *     names: appending A at 100, A at 101 and B at 96 (B's clock is behind) while one reader follows leaves A at 101 handled twice and B at 96 never, where the real log handles
 *     each once.
 *  g. Lanes. Two lanes of three records each can be read together in C(6, 3) = 20 orders that keep each lane's order and no order is preferred; one lane has exactly one order.
 */
public class BkAppendOnlyLog {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-append-only-log " + why);
            System.exit(1);
        }
    }

    /** The log under test: segments of SEG records; a position is never renumbered; trimming frees whole segments from the front. */
    static final class SegLog {
        static final int SEG = 64;
        final ArrayList<ArrayList<String>> segs = new ArrayList<>();
        long base = 0;    // position of the first record of segs.get(0)
        long start = 0;   // first position still readable
        long end = 0;     // next position to write

        long append(String r) {
            if (segs.isEmpty() || segs.get(segs.size() - 1).size() == SEG) segs.add(new ArrayList<>());
            segs.get(segs.size() - 1).add(r);
            return end++;
        }

        String read(long p) {
            if (p < start || p >= end) throw new IndexOutOfBoundsException("position " + p + " outside " + start + ".." + end);
            long off = p - base;
            return segs.get((int) (off / SEG)).get((int) (off % SEG));
        }

        void trimTo(long k) {
            start = Math.max(start, Math.min(k, end));
            while (!segs.isEmpty() && base + SEG <= start) { segs.remove(0); base += SEG; }
        }
    }

    /** The slow, obvious model: every record kept in a list, a number says where the readable part begins. */
    static final class ListLog {
        final ArrayList<String> all = new ArrayList<>();
        long start = 0;
        long append(String r) { all.add(r); return all.size() - 1; }
        String read(long p) {
            if (p < start || p >= all.size()) throw new IndexOutOfBoundsException();
            return all.get((int) p);
        }
        void trimTo(long k) { start = Math.max(start, Math.min(k, all.size())); }
    }

    /** The broken variant: a trim shifts every later record down, so a position names a different record afterwards. */
    static final class RenumberLog {
        final ArrayList<String> all = new ArrayList<>();
        long append(String r) { all.add(r); return all.size() - 1; }
        String read(long p) {
            if (p < 0 || p >= all.size()) throw new IndexOutOfBoundsException();
            return all.get((int) p);
        }
        void trimTo(long k) { all.subList(0, (int) Math.min(k, all.size())).clear(); }
    }

    static String tryRead(SegLog l, long p) { try { return l.read(p); } catch (IndexOutOfBoundsException e) { return "THROWS"; } }
    static String tryRead(ListLog l, long p) { try { return l.read(p); } catch (IndexOutOfBoundsException e) { return "THROWS"; } }
    static String tryRead(RenumberLog l, long p) { try { return l.read(p); } catch (IndexOutOfBoundsException e) { return "THROWS"; } }

    /**
     * One run of n records by a reader that handles each record and saves its position, in the order given (after = handle then save). Steps are numbered 0 to 2n - 1, two per record.
     * With crashAt >= 0 the reader crashes before that step, loses its memory, restarts after the saved position and finishes without another crash.
     * Returns how many times each record was handled.
     */
    static int[] runOnce(int n, boolean after, int crashAt) {
        int[] handled = new int[n];
        long saved = -1;
        int step = 0;
        boolean crashed = false;
        int pos = 0;
        for (; pos < n; pos++) {
            if (step == crashAt) { crashed = true; break; }
            if (after) handled[pos]++; else saved = pos;
            step++;
            if (step == crashAt) { crashed = true; break; }
            if (after) saved = pos; else handled[pos]++;
            step++;
        }
        if (crashed) {
            for (pos = (int) (saved + 1); pos < n; pos++) {
                if (after) { handled[pos]++; saved = pos; } else { saved = pos; handled[pos]++; }
            }
        }
        return handled;
    }

    /** Many crashes: a crash before a step with chance 1 in 50. Returns {steps crashed at odd places, total handles}; fills handled. */
    static long[] runManyCrashes(int n, boolean after, Random rnd, int[] handled) {
        long saved = -1, oddCrashes = 0;
        int pos = 0;
        while (pos < n) {
            // one attempt at record pos: two steps, either of which may be preceded by a crash
            if (rnd.nextInt(50) == 0) { pos = (int) (saved + 1); continue; }          // crash before the first step (even)
            if (after) handled[pos]++; else saved = pos;
            if (rnd.nextInt(50) == 0) { oddCrashes++; pos = (int) (saved + 1); continue; }   // crash before the second step (odd)
            if (after) saved = pos; else handled[pos]++;
            pos++;
        }
        long total = 0;
        for (int h : handled) total += h;
        return new long[]{oddCrashes, total};
    }

    /** Saving after a batch of k handles: returns {repeats} for a crash before step j of n records (n a multiple of k); steps are n handles and n / k saves. */
    static int batchRepeats(int n, int k, int j, int[] handled) {
        long saved = -1;
        int step = 0, pos = 0;
        boolean crashed = false;
        outer:
        for (int b = 0; b < n / k; b++) {
            for (int i = 0; i < k; i++) {
                if (step == j) { crashed = true; break outer; }
                handled[pos]++; pos++; step++;
            }
            if (step == j) { crashed = true; break; }
            saved = pos - 1; step++;
        }
        if (crashed) {
            for (pos = (int) (saved + 1); pos < n; pos++) handled[pos]++;
        }
        int repeats = 0;
        for (int h : handled) repeats += h - 1;
        return repeats;
    }

    static long choose(int n, int k) {
        long r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }

    static int mergesKeepingLaneOrder(int a, int b) {
        if (a == 0 || b == 0) return 1;
        return mergesKeepingLaneOrder(a - 1, b) + mergesKeepingLaneOrder(a, b - 1);
    }

    public static void main(String[] args) {
        // a. the log against the list, operation by operation
        Random rnd = new Random(20261222L);
        SegLog log = new SegLog();
        ListLog model = new ListLog();
        long appended = 0;
        long maxSegs = 0;
        for (int op = 0; op < 20_000; op++) {
            int d = rnd.nextInt(100);
            if (d < 70) {
                String r = "r" + appended++;
                long p1 = log.append(r), p2 = model.append(r);
                need(p1 == p2 && p1 == appended - 1, "an append should return the next position, " + (appended - 1) + ", but " + p1 + " and " + p2);
            } else if (d < 95) {
                long p = rnd.nextInt((int) appended + 6) - 2;
                String x = tryRead(log, p), y = tryRead(model, p);
                need(x.equals(y), "reading position " + p + " should give the same answer from the log and the list: " + x + " against " + y);
                if (p >= log.start && p < log.end) need(x.equals("r" + p), "position " + p + " should name r" + p + " for ever, but gave " + x);
            } else {
                long k = model.start + rnd.nextInt(20);
                log.trimTo(k);
                model.trimTo(k);
            }
            need(log.start == model.start && log.end == model.all.size(), "the readable range should agree after op " + op);
            need((long) log.segs.size() * SegLog.SEG < (log.end - log.start) + 2L * SegLog.SEG, "segments should be freed from the front: " + log.segs.size() + " held for " + (log.end - log.start) + " records");
            maxSegs = Math.max(maxSegs, log.segs.size());
        }
        need(log.start > 0 && log.end > 10_000, "the random run should have trimmed and appended a lot");
        notes.append("a. 20,000 operations: " + log.end + " appended, first readable position " + log.start + ", at most " + maxSegs + " segments held\n");

        SegLog good = new SegLog();
        RenumberLog bad = new RenumberLog();
        for (int i = 0; i < 100; i++) { good.append("r" + i); bad.append("r" + i); }
        good.trimTo(40);
        bad.trimTo(40);
        int goodNames = 0, badNames = 0;
        for (int p = 40; p < 100; p++) {
            if (tryRead(good, p).equals("r" + p)) goodNames++;
            if (tryRead(bad, p).equals("r" + p)) badNames++;
        }
        need(goodNames == 60, "after a trim the log should still name all of positions 40 to 99, but named " + goodNames);
        need(badNames == 0, "a log that renumbers after a trim should name none of positions 40 to 99 as before, but " + badNames);
        need(tryRead(bad, 40).equals("r80") && tryRead(bad, 59).equals("r99") && tryRead(bad, 60).equals("THROWS"), "the renumbering log should name r80 at 40, r99 at 59 and nothing at 60");
        notes.append("a. broken variant (renumbers after a trim): names 0 of 60 surviving positions as before, the log names 60 of 60\n");

        // b. every reader sees the same order
        SegLog shared = new SegLog();
        int[] batch = {1 + rnd.nextInt(50), 1 + rnd.nextInt(50), 1 + rnd.nextInt(50)};
        long[] next = {0, 0, 0};
        List<List<String>> seen = new ArrayList<>();
        for (int i = 0; i < 3; i++) seen.add(new ArrayList<>());
        long written = 0;
        while (written < 5_000 || next[0] < 5_000 || next[1] < 5_000 || next[2] < 5_000) {
            int chunk = Math.min(1 + rnd.nextInt(40), (int) (5_000 - written));
            for (int i = 0; i < chunk; i++) { shared.append("r" + written); written++; }
            for (int r = 0; r < 3; r++) {
                for (int i = 0; i < batch[r] && next[r] < shared.end; i++) { seen.get(r).add(shared.read(next[r])); next[r]++; }
            }
        }
        for (int r = 0; r < 3; r++) {
            need(seen.get(r).size() == 5_000, "reader " + r + " should read 5,000 records, but read " + seen.get(r).size());
            for (int i = 0; i < 5_000; i++) need(seen.get(r).get(i).equals("r" + i), "reader " + r + " should see r" + i + " at position " + i);
        }
        need(seen.get(0).equals(seen.get(1)) && seen.get(1).equals(seen.get(2)), "all three readers should see the same order");
        notes.append("b. three readers with batches " + batch[0] + ", " + batch[1] + ", " + batch[2] + " saw the same 5,000 records in the same order\n");

        // c. where the position is saved
        int n = 6, repeatPoints = 0, losePoints = 0, afterLoss = 0, beforeRepeat = 0;
        for (int j = 0; j < 2 * n; j++) {
            int[] a = runOnce(n, true, j), s = runOnce(n, false, j);
            int aRepeats = 0, aMissing = 0, sRepeats = 0, sMissing = 0;
            for (int i = 0; i < n; i++) {
                if (a[i] == 0) aMissing++; else aRepeats += a[i] - 1;
                if (s[i] == 0) sMissing++; else sRepeats += s[i] - 1;
            }
            if (j % 2 == 1) {
                need(aRepeats == 1 && a[(j - 1) / 2] == 2 && aMissing == 0, "handle then save, crash before step " + j + ": record " + (j - 1) / 2 + " should be handled twice and none missed");
                need(sMissing == 1 && s[(j - 1) / 2] == 0 && sRepeats == 0, "save then handle, crash before step " + j + ": record " + (j - 1) / 2 + " should be missed and none repeated");
                repeatPoints++;
                losePoints++;
            } else {
                need(aRepeats == 0 && aMissing == 0, "handle then save, crash before step " + j + ": nothing should be repeated or missed");
                need(sRepeats == 0 && sMissing == 0, "save then handle, crash before step " + j + ": nothing should be repeated or missed");
            }
            afterLoss += aMissing;
            beforeRepeat += sRepeats;
        }
        need(repeatPoints == 6 && losePoints == 6 && afterLoss == 0 && beforeRepeat == 0, "6 of 12 crash points should repeat (handle then save) and 6 of 12 should lose (save then handle)");
        int[] none = runOnce(n, true, -1), none2 = runOnce(n, false, -1);
        need(Arrays.equals(none, new int[]{1, 1, 1, 1, 1, 1}) && Arrays.equals(none2, new int[]{1, 1, 1, 1, 1, 1}), "without a crash every record should be handled once");
        long crashesA = 0, crashesB = 0;
        Random rc = new Random(7_001L);
        for (int run = 0; run < 300; run++) {
            int[] ha = new int[500], hb = new int[500];
            long[] ra = runManyCrashes(500, true, rc, ha), rb = runManyCrashes(500, false, rc, hb);
            for (int i = 0; i < 500; i++) {
                need(ha[i] >= 1, "handle then save should never miss a record (run " + run + ", record " + i + ")");
                need(hb[i] <= 1, "save then handle should never repeat a record (run " + run + ", record " + i + ")");
            }
            need(ra[1] == 500 + ra[0], "handle then save: handles should be n plus the crashes at odd steps, " + ra[1] + " against " + (500 + ra[0]));
            need(rb[1] == 500 - rb[0], "save then handle: handles should be n minus the crashes at odd steps, " + rb[1] + " against " + (500 - rb[0]));
            crashesA += ra[0];
            crashesB += rb[0];
        }
        need(crashesA > 0 && crashesB > 0, "the random runs should include crashes at odd steps");
        notes.append("c. 300 runs of 500 records: handle-then-save repeated " + crashesA + " records and lost none; save-then-handle lost " + crashesB + " and repeated none\n");
        int steps = 33, k = 10, nb = 30, maxRepeats = 0, sumRepeats = 0;
        for (int j = 0; j < steps; j++) {
            int[] h = new int[nb];
            int rep = batchRepeats(nb, k, j, h);
            int m = j % (k + 1);
            for (int i = 0; i < nb; i++) need(h[i] >= 1 && h[i] <= 2, "a batch reader should handle every record once or twice (crash before step " + j + ")");
            need(rep == m, "a crash before step " + j + " should repeat " + m + " records, but " + rep);
            maxRepeats = Math.max(maxRepeats, rep);
            sumRepeats += rep;
        }
        need(maxRepeats == 10 && sumRepeats == 165, "saving after a batch of 10: at most 10 repeats and 165 over the 33 crash points, but " + maxRepeats + " and " + sumRepeats);
        notes.append("c. save after a batch of 10: a crash repeats 0 to 10 records, 165 over the 33 crash points\n");

        // d. retention
        for (int r : new int[]{10, 50, 100}) {
            for (int s = 0; s <= 200; s++) {
                SegLog l = new SegLog();
                for (int i = 0; i < 1_000; i++) l.append("r" + i);
                long readerAt = l.end;                       // the reader has read everything so far
                for (int t = 0; t < s; t++) { l.append("x"); l.trimTo(l.end - r); }
                long lost = Math.max(0, l.start - readerAt);
                need(lost == Math.max(0, s - r), "a reader stalled " + s + " ticks with room for " + r + " should have lost " + Math.max(0, s - r) + ", but " + lost);
                if (s > r) need(tryRead(l, readerAt).equals("THROWS"), "the reader's next position should be gone after " + s + " ticks");
                else need(l.start <= readerAt && tryRead(l, readerAt).equals(s == 0 ? "THROWS" : "x"), "the reader's next position should still be there after " + s + " ticks");
            }
        }
        notes.append("d. retention of R records: a reader stalled s ticks loses max(0, s - R); checked for s 0 to 200, R 10, 50, 100\n");

        // e. bytes
        long bytes = 0, position = 0;
        for (int sec = 0; sec < 1; sec++) for (int i = 0; i < 1_000; i++) { bytes += 1_000; position++; }
        need(bytes == 1_000_000L, "one second should hold 1,000,000 bytes");
        long day = 0, days7 = 0;
        long pos = 0;
        for (int d = 1; d <= 7; d++) {
            for (int sec = 0; sec < 86_400; sec++) for (int i = 0; i < 1_000; i++) { days7 += 1_000; pos++; }
            if (d == 1) { day = days7; need(pos == 86_400_000L, "a day should end at position 86,400,000"); }
        }
        need(day == 86_400_000_000L, "a day should hold 86,400,000,000 bytes (86.4 GB), but " + day);
        need(days7 == 604_800_000_000L && pos == 604_800_000L, "seven days should hold 604,800,000,000 bytes (604.8 GB, DR-134), but " + days7);
        notes.append("e. 1 second " + bytes + " B; 1 day " + day + " B; 7 days " + days7 + " B\n");

        // f. order comes from positions, not from clocks
        long[] stamp = new long[20];
        SegLog arrivals = new SegLog();
        for (int i = 0; i < 20; i++) { stamp[i] = (i % 2 == 0) ? i : i - 5; arrivals.append("w" + i); }
        int byStamp = 0, byPosition = 0;
        for (int i = 0; i < 20; i++) for (int j = i + 1; j < 20; j++) {
            if (stamp[i] > stamp[j]) byStamp++;
            int atEarlier = Integer.parseInt(arrivals.read(i).substring(1)), atLater = Integer.parseInt(arrivals.read(j).substring(1));
            if (atEarlier > atLater) byPosition++;   // the log hands over a later arrival at an earlier position
        }
        need(byStamp == 19 && byPosition == 0, "of 20 records 19 pairs should be in the wrong order by stamp and none by position, but " + byStamp + " and " + byPosition);
        String[] label = {"A100", "A101", "B96"};
        long[] ts = {100, 101, 96};
        for (boolean byTime : new boolean[]{false, true}) {
            List<Integer> store = new ArrayList<>();
            Map<String, Integer> handled = new LinkedHashMap<>();
            for (String lb : label) handled.put(lb, 0);
            int nextPos = 0;
            for (int i = 0; i < 3; i++) {
                store.add(i);
                List<Integer> order = new ArrayList<>(store);
                if (byTime) order.sort(Comparator.comparingLong(x -> ts[x]));
                while (nextPos < order.size()) { String lb = label[order.get(nextPos)]; handled.put(lb, handled.get(lb) + 1); nextPos++; }
            }
            if (!byTime) need(handled.get("A100") == 1 && handled.get("A101") == 1 && handled.get("B96") == 1, "the real log should hand every record over once");
            else need(handled.get("A100") == 1 && handled.get("A101") == 2 && handled.get("B96") == 0, "a log ordered by stamp should repeat A101 and miss B96, but " + handled);
        }
        notes.append("f. stamps misorder 19 of 190 pairs of 20 records, positions none; a log ordered by stamp repeats A101 and misses B96\n");

        // g. lanes
        need(mergesKeepingLaneOrder(3, 3) == 20 && choose(6, 3) == 20, "two lanes of three should merge in 20 orders that keep each lane's order");
        need(mergesKeepingLaneOrder(3, 0) == 1 && mergesKeepingLaneOrder(0, 3) == 1, "one lane should have exactly one order");
        need(mergesKeepingLaneOrder(4, 4) == choose(8, 4) && choose(8, 4) == 70, "two lanes of four should merge in 70 orders");
        notes.append("g. two lanes of three records: 20 orders keep each lane's order; one lane: 1\n");

        System.out.println("OK B-append-only-log checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
