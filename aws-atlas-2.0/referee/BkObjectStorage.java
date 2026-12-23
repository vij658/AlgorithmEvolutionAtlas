// V1 · 2026-12-23 00:11 CST
/*
 * B-object-storage referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page claims: an object store has three moves on whole objects (put, get, delete); a change is a fresh put under
 * the same key, so there is no editing in place; the expected yearly loss is objects times one minus durability, the
 * unreachable time is one minus availability times the year, and the two numbers answer different questions. The vendor's
 * design targets (F002, F731) and the launch story are not played.
 *
 * Model, in four pieces:
 *   A. Exact fractions (long arithmetic, reduced by the greatest common divisor) for the page's numbers.
 *   B. Interleavings: one writer replaces an object of L bytes while one reader fetches it, each step an atomic move;
 *      every ordering of the two step lists is run. Two stores: copy then publish (the writer fills a fresh buffer nobody
 *      can see and publishes it in one step; the reader reads the pointer first, then the bytes of the buffer it got) and
 *      in place (the writer overwrites the bytes of the stored object one at a time). Whole or mixed is judged from the bytes
 *      the reader copied, never from the ordering.
 *   C. A seeded run of 100,000 put, get and delete moves on 8 keys against a reference map, for a store of whole objects and
 *      for an in-place store (writes at offset 0, nothing trimmed).
 *   D. Seeded runs at a loss rate scaled up by a factor of 100,000,000 and at the outage rates of the page and its drill.
 *
 * Checks (every bound derived before the first run, none widened):
 *  1. 1a: 10,000,000,000 objects at one loss in 100,000,000,000 per object a year give 1/10 of an object a year. 1b: 99.99
 *     percent over the 525,600 minutes of a year leaves 1,314/25 = 52.56 minutes unreachable. 1c: DR-099, 99.9 percent over
 *     43,200 minutes leaves 216/5 = 43.2. 1d: reading 99.99 percent as a durability predicts 1,000,000 objects lost a year,
 *     10,000,000 times the true tenth of an object.
 *  2. 2a: copy then publish, for L = 1 to 5: 6, 20, 70, 252 and 924 interleavings (C(2L+2, L+1)), of which exactly 1 gives
 *     the whole new object, all the others the whole old one, and none a mix. 2b: in place: 2, 6, 20, 70, 252 interleavings
 *     (C(2L, L)), of which the whole-old and whole-new ones each number Catalan(L) = 1, 2, 5, 14, 42, so the mixes number
 *     0, 2, 10, 42, 168. 2c: the whole-object store agrees with the reference map on every get. 2d: a shorter put over a
 *     longer object (abcde, then xyz) reads back as xyz from the whole-object store and as xyzde from the in-place store,
 *     and the in-place store disagrees with the reference somewhere in the seeded run.
 *  3. A million objects with a loss chance of 1 in 1,000 a year, replaced after a loss, over 10 years. 3a: every year's loss count is
 *     within 6 sqrt(1,000,000 x 0.001 x 0.999) = 189.64 of 1,000. 3b: the ten-year total is within 6 sqrt(10,000,000 x 0.001
 *     x 0.999) = 599.70 of 10,000. 3c: the total is more than 599.70 away from the 1,000 that a loss chance of one minus
 *     availability (1 in 10,000) would give.
 *  4. Outage minutes drawn one by one. 4a: 100 years of 525,600 minutes at 99.99 percent: 5,256 within 434.97. 4b: 1,000 windows
 *     of 43,200 minutes at 99.9 percent: 43,200 within 1,246.45.
 */
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class BkObjectStorage {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-object-storage " + why);
            System.exit(1);
        }
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    // ---------- A: exact fractions ----------
    static long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    static long[] frac(long num, long den) {
        long g = gcd(num, den);
        return new long[]{num / g, den / g};
    }

    /** objects x (1 - durability) where durability = 1 - lossNum / lossDen. */
    static long[] expectedLoss(long objects, long lossNum, long lossDen) {
        return frac(objects * lossNum, lossDen);
    }

    /** (1 - availability) x period, availability = upNum / upDen, period in minutes. */
    static long[] unreachable(long upNum, long upDen, long minutes) {
        return frac((upDen - upNum) * minutes, upDen);
    }

    static void partArithmetic() {
        need(Arrays.equals(expectedLoss(10_000_000_000L, 1, 100_000_000_000L), new long[]{1, 10}), "1a loss per year is not 1/10");
        need(Arrays.equals(unreachable(9_999, 10_000, 525_600), new long[]{1_314, 25}), "1b unreachable minutes at 99.99 percent");
        need(Arrays.equals(unreachable(999, 1_000, 30 * 24 * 60), new long[]{216, 5}), "1c DR-099 unreachable minutes at 99.9 percent");
        long[] misread = expectedLoss(10_000_000_000L, 1, 10_000);
        long[] truth = expectedLoss(10_000_000_000L, 1, 100_000_000_000L);
        need(misread[1] == 1 && misread[0] == 1_000_000 && misread[0] * truth[1] / truth[0] == 10_000_000, "1d durability misread as availability");
        note("loss a year at 10,000,000,000 objects: " + truth[0] + "/" + truth[1] + " of an object; 99.99 percent leaves " + 525_600 / 10_000.0 + " minutes a year; a misread (99.99 percent taken as durability) would predict "
                + c(misread[0]) + " objects a year");
    }

    // ---------- B: every interleaving of one writer and one reader ----------
    static final byte OLD = 'o', NEW = 'n';

    /** Returns {interleavings, whole old, whole new, mixed}. */
    static long[] interleavings(int len, boolean copyThenPublish) {
        int steps = copyThenPublish ? len + 1 : len;
        long total = 0, old = 0, neu = 0, mixed = 0;
        for (int mask = 0; mask < (1 << (2 * steps)); mask++) {
            if (Integer.bitCount(mask) != steps) continue;
            byte[][] buf = new byte[2][len];
            Arrays.fill(buf[0], OLD);
            int pointer = 0, myPointer = -1, w = 0, r = 0;
            byte[] out = new byte[len];
            for (int s = 0; s < 2 * steps; s++) {
                if (((mask >> s) & 1) == 1) {
                    if (copyThenPublish) {
                        if (w < len) buf[1][w] = NEW;
                        else pointer = 1;
                    } else {
                        buf[0][w] = NEW;
                    }
                    w++;
                } else {
                    if (copyThenPublish) {
                        if (r == 0) myPointer = pointer;
                        else out[r - 1] = buf[myPointer][r - 1];
                    } else {
                        out[r] = buf[0][r];
                    }
                    r++;
                }
            }
            int oldBytes = 0, newBytes = 0;
            for (byte b : out) {
                if (b == OLD) oldBytes++;
                if (b == NEW) newBytes++;
            }
            total++;
            if (oldBytes == len) old++;
            else if (newBytes == len) neu++;
            else mixed++;
        }
        return new long[]{total, old, neu, mixed};
    }

    // ---------- C: a store against a reference map ----------
    interface Store {
        void put(int key, byte[] v);

        byte[] get(int key);

        void delete(int key);
    }

    static final class WholeObjectStore implements Store {
        final byte[][] dir = new byte[8][];

        public void put(int key, byte[] v) {
            dir[key] = v.clone();
        }

        public byte[] get(int key) {
            return dir[key] == null ? null : dir[key].clone();
        }

        public void delete(int key) {
            dir[key] = null;
        }
    }

    static final class InPlaceStore implements Store {
        final byte[][] file = new byte[8][];

        public void put(int key, byte[] v) {
            byte[] old = file[key];
            byte[] next = new byte[Math.max(old == null ? 0 : old.length, v.length)];
            if (old != null) System.arraycopy(old, 0, next, 0, old.length);
            System.arraycopy(v, 0, next, 0, v.length);
            file[key] = next;
        }

        public byte[] get(int key) {
            return file[key] == null ? null : file[key].clone();
        }

        public void delete(int key) {
            file[key] = null;
        }
    }

    static String text(byte[] b) {
        return b == null ? null : new String(b, StandardCharsets.ISO_8859_1);
    }

    static void partInterleavings() {
        long[][] cow = new long[5][], inPlace = new long[5][];
        for (int len = 1; len <= 5; len++) {
            cow[len - 1] = interleavings(len, true);
            inPlace[len - 1] = interleavings(len, false);
        }
        need(Arrays.deepEquals(cow, new long[][]{{6, 5, 1, 0}, {20, 19, 1, 0}, {70, 69, 1, 0}, {252, 251, 1, 0}, {924, 923, 1, 0}}), "2a copy then publish: " + Arrays.deepToString(cow));
        need(Arrays.deepEquals(inPlace, new long[][]{{2, 1, 1, 0}, {6, 2, 2, 2}, {20, 5, 5, 10}, {70, 14, 14, 42}, {252, 42, 42, 168}}), "2b in place: " + Arrays.deepToString(inPlace));

        Random rnd = new Random(20261229L);
        Store whole = new WholeObjectStore(), inplace = new InPlaceStore();
        Map<Integer, String> reference = new HashMap<>();
        long wholeWrong = 0, inPlaceWrong = 0, gets = 0;
        for (int i = 0; i < 100_000; i++) {
            int r = rnd.nextInt(100), key = rnd.nextInt(8);
            if (r < 45) {
                byte[] v = new byte[1 + rnd.nextInt(20)];
                for (int j = 0; j < v.length; j++) v[j] = (byte) ('a' + rnd.nextInt(26));
                whole.put(key, v);
                inplace.put(key, v);
                reference.put(key, text(v));
            } else if (r < 90) {
                gets++;
                String want = reference.get(key);
                if (!java.util.Objects.equals(text(whole.get(key)), want)) wholeWrong++;
                if (!java.util.Objects.equals(text(inplace.get(key)), want)) inPlaceWrong++;
            } else {
                whole.delete(key);
                inplace.delete(key);
                reference.remove(key);
            }
        }
        need(wholeWrong == 0 && gets > 40_000, "2c whole-object store differs from the reference on " + wholeWrong + " of " + gets + " gets");
        Store w2 = new WholeObjectStore(), p2 = new InPlaceStore();
        byte[] first = "abcde".getBytes(StandardCharsets.ISO_8859_1), second = "xyz".getBytes(StandardCharsets.ISO_8859_1);
        w2.put(0, first);
        w2.put(0, second);
        p2.put(0, first);
        p2.put(0, second);
        need("xyz".equals(text(w2.get(0))) && "xyzde".equals(text(p2.get(0))) && inPlaceWrong > 0, "2d shorter put over a longer object: whole " + text(w2.get(0)) + ", in place " + text(p2.get(0)) + ", in-place disagreements " + inPlaceWrong);
        note("interleavings of one put and one get, copy then publish (total, old, new, mixed) for 1 to 5 bytes: " + Arrays.deepToString(cow));
        note("the same with in-place writes: " + Arrays.deepToString(inPlace));
        note("seeded run of 100,000 moves: " + c(gets) + " gets; the whole-object store matched the reference on all but " + wholeWrong + ", the in-place store on all but " + c(inPlaceWrong));
    }

    // ---------- D: seeded loss and outage runs ----------
    static void partRuns() {
        final long objects = 1_000_000L;
        final int years = 10;
        long[] formula = expectedLoss(objects, 1, 1_000);
        double mean = (double) formula[0] / formula[1];
        double band = 6 * Math.sqrt(objects * 0.001 * 0.999);
        Random rnd = new Random(20261230L);
        long total = 0, outOfBand = 0;
        for (int y = 0; y < years; y++) {
            long lost = 0;
            for (long o = 0; o < objects; o++) if (rnd.nextInt(1_000) == 0) lost++;
            total += lost;
            if (Math.abs(lost - mean) > band) outOfBand++;
        }
        double totalBand = 6 * Math.sqrt((double) objects * years * 0.001 * 0.999);
        need(outOfBand == 0, "3a years outside six deviations: " + outOfBand);
        need(Math.abs(total - years * mean) <= totalBand, "3b ten-year total " + total + " against " + years * mean + " +- " + totalBand);
        double misread = years * ((double) expectedLoss(objects, 1, 10_000)[0] / expectedLoss(objects, 1, 10_000)[1]);
        need(Math.abs(total - misread) > totalBand, "3c total " + total + " is not far from the misread " + misread);

        Random rnd2 = new Random(20261231L);
        final int minutesPerYear = 525_600;
        long down = 0;
        for (long m = 0; m < 100L * minutesPerYear; m++) if (rnd2.nextInt(10_000) == 0) down++;
        double band4a = 6 * Math.sqrt(100.0 * minutesPerYear * 1e-4 * 0.9999);
        need(Math.abs(down - 5_256.0) <= band4a, "4a outage minutes in 100 years " + down + " against 5,256 +- " + band4a);
        long window = 0;
        for (long m = 0; m < 1_000L * 43_200; m++) if (rnd2.nextInt(1_000) == 0) window++;
        double band4b = 6 * Math.sqrt(1_000.0 * 43_200 * 1e-3 * 0.999);
        need(Math.abs(window - 43_200.0) <= band4b, "4b outage minutes in 1,000 windows " + window + " against 43,200 +- " + band4b);
        note("scaled loss run (1,000,000 objects, 1 in 1,000 a year): ten-year total " + c(total) + " against " + c((long) (years * mean)) + " +- " + (long) totalBand
                + "; a loss chance of 1 in 10,000 would have predicted " + c((long) misread) + "; outage minutes in 100 years at 99.99 percent: " + c(down) + " against 5,256 +- " + (long) band4a
                + "; in 1,000 windows of 30 days at 99.9 percent: " + c(window) + " against 43,200 +- " + (long) band4b);
    }

    public static void main(String[] args) {
        partArithmetic();
        partInterleavings();
        partRuns();
        System.out.println("OK B-object-storage checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
