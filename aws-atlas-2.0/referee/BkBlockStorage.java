// V1 · 2026-12-23 00:05 CST
/*
 * B-block-storage referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page claims: a read of n bytes costs one access time plus n over the throughput, so small reads are paid in
 * access time and large reads in transfer time; the stored amount in a year is bytes per event times events a day times
 * 365 (2,000,000 uploads of 3 MB: 2,190 TB in decimal units); a disk on one machine is one failure domain, and a second
 * copy in the same domain is no second chance. Fact F445 (what an EBS snapshot keeps) is the vendor's rule and is not played.
 *
 * Model. Time in whole nanoseconds. The page's disk: 1 ms to get into position, 200 MB a second (5 ns a byte). A read is
 * played as an event loop: the head positions, then bytes move in chunks of 4,096; the formula is the closed form. Failure
 * play uses invented yearly odds (disk 5 percent, machine 2, zone 1) so every placement of two copies has an exact answer
 * by listing all failure patterns, and a seeded run of 1,000,000 trials is held to six standard errors of it.
 *
 * Checks (bounds derived before the first run, none widened):
 *  1. Model against formula. 1a: a 4,000-byte read is 1,020,000 ns; 1b: a 1,000,000,000-byte read is 5,001,000,000 ns.
 *     1c: for 6 anchors (1,000; 4,000; 4,096; 64,000; 1,000,000 and 1,000,000,000 bytes) and 600 seeded sizes between 1 KB
 *     and 1 GB the chunk loop and the formula never differ. 1d: a disk that positions again for every chunk (a scattered file) differs
 *     from the formula for exactly the sizes over one chunk, so the comparison can fail.
 *  2. Crossover. 2a: with access time (s) times throughput (bytes a second) the size at which transfer time first reaches
 *     access time is 200,000; 50,000; 1,250,000; 50,000 bytes for four disks (1 ms and 200 MB/s; 0.1 ms and 500; 10 ms
 *     and 125; 0.05 ms and 1,000), found by binary search on the model. 2b: below that size twice the access time is more
 *     than the total, at it equal, above it less (anchors, 600 seeded sizes and the sizes just beside the crossover).
 *  3. Same bytes, different jobs. 3a: a seeded stream of 1,000,000 reads (90 percent 4,000 bytes, 9 percent 1,000,000, 1
 *     percent 100,000,000) costs the same by a loop over reads and by class counts times class cost; 3b: the large
 *     reads number 10,000 within 6 x sqrt(1,000,000 x 0.01 x 0.99) = 597. 3c-3e: moving 10,000,000,000 bytes serially takes
 *     2,550,000,000,000 ns in 4,000-byte reads, 60,000,000,000 in 1,000,000-byte reads, 50,010,000,000 in 10 reads of
 *     1 GB; 3f: the first over the last is 50.9898 (to 0.0001); 3g: rates 200 / 51 MB a second (to 0.0001) and 199.96 (to 0.001).
 *  4. Throughput cap (DR-072). Whole operations finished in one second at 250 MB a second: 3,906 for 64,000-byte blocks
 *     (4a; the drill's 3,906.25 is the rate) and 62,500 for 4,000-byte blocks (4b).
 *  5. A year of storage. 5a: a day-by-day tally of 2,000,000 x 3,000,000 bytes over 365 days is 2,190,000,000,000,000 bytes;
 *     5b: that is 2,190 TB with no remainder; 5c: a month-by-month tally agrees; 5d: counted in binary units it is only
 *     1,991 whole TiB, which is why the page says decimal.
 *  6. Failure domains. 6a-6d: the exact loss of both copies a year by listing all patterns: same disk 0.07831, two disks
 *     in one machine 0.0322255, two machines in one zone 0.01471339, two zones 0.0061324561 (to 1e-12). 6e-6h: the seeded
 *     runs are within six standard errors (0.0016120, 0.0010596, 0.0007224, 0.0004684). 6i: single failures that kill both
 *     copies, by kind (zone, machine, disk): {1,1,1}, {1,1,0}, {1,0,0}, {0,0,0}. Blocks are then placed on disks and one
 *     rule (a block is lost when every disk holding a copy has failed) is applied to each placement in 10,000 trials with 100
 *     blocks. 6j: with one copy the lost count is always 0 or 100, and the trials with a loss number 500 within 6 sd (369.2
 *     to 630.8); 6k: a second copy on the same disk loses as many blocks as no second copy; 6l: with copies on two disks a
 *     trial loses all 100 blocks when both disks failed and none otherwise, and the trials with exactly one disk down
 *     number 950 within 6 sd (774 to 1,126), so the survival case is not empty.
 */
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public class BkBlockStorage {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-block-storage " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void near(String what, double got, double want, double tol) {
        need(Math.abs(got - want) <= tol, what + ": got " + got + ", want " + want + " (tolerance " + tol + ")");
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    // ---------- the disk ----------
    static final long NS = 1_000_000_000L;
    static final int CHUNK = 4096;
    static final long ACCESS = 1_000_000L, THROUGHPUT = 200_000_000L;

    static long formulaNs(long accessNs, long throughput, long n) {
        long transfer = n * NS;
        if (transfer % throughput != 0) throw new IllegalStateException("not a whole number of nanoseconds");
        return accessNs + transfer / throughput;
    }

    static long simulateNs(long accessNs, long throughput, long n, boolean positionPerChunk) {
        long step = NS / throughput;
        long clock = accessNs;
        long left = n;
        boolean first = true;
        while (left > 0) {
            long chunk = Math.min(left, CHUNK);
            if (positionPerChunk && !first) clock += accessNs;
            clock += chunk * step;
            left -= chunk;
            first = false;
        }
        return clock;
    }

    static long[] sizes() {
        long[] anchors = {1_000L, 4_000L, 4_096L, 64_000L, 1_000_000L, 1_000_000_000L};
        long[] out = new long[anchors.length + 600];
        System.arraycopy(anchors, 0, out, 0, anchors.length);
        Random rnd = new Random(20261225L);
        double lo = StrictMath.log(1_000.0), hi = StrictMath.log(1_000_000_000.0);
        for (int i = anchors.length; i < out.length; i++) {
            long n = (long) StrictMath.exp(lo + rnd.nextDouble() * (hi - lo));
            out[i] = Math.max(1_000L, Math.min(1_000_000_000L, n));
        }
        return out;
    }

    static void partModel(long[] sizes) {
        long off = 0, scatteredOff = 0, overOneChunk = 0;
        for (long n : sizes) {
            long f = formulaNs(ACCESS, THROUGHPUT, n);
            if (simulateNs(ACCESS, THROUGHPUT, n, false) != f) off++;
            if (simulateNs(ACCESS, THROUGHPUT, n, true) != f) scatteredOff++;
            if (n > CHUNK) overOneChunk++;
        }
        eq("1a 4,000-byte read in nanoseconds", formulaNs(ACCESS, THROUGHPUT, 4_000), 1_020_000);
        eq("1b 1 GB read in nanoseconds", formulaNs(ACCESS, THROUGHPUT, 1_000_000_000L), 5_001_000_000L);
        eq("1c sizes where the chunk loop and the formula differ", off, 0);
        eq("1d sizes where a disk that positions per chunk differs, against sizes over one chunk", scatteredOff, overOneChunk);
        note("1 KB to 1 GB: 4,000 bytes take " + c(formulaNs(ACCESS, THROUGHPUT, 4_000)) + " ns, 1 GB takes " + c(formulaNs(ACCESS, THROUGHPUT, 1_000_000_000L))
                + " ns; a scattered 1 GB file (a position per 4,096 bytes) would take " + c(simulateNs(ACCESS, THROUGHPUT, 1_000_000_000L, true)) + " ns");
    }

    // ---------- the crossover ----------
    static final long[][] DISKS = {{1_000_000L, 200_000_000L}, {100_000L, 500_000_000L}, {10_000_000L, 125_000_000L}, {50_000L, 1_000_000_000L}};

    static long crossoverBySearch(long accessNs, long throughput) {
        long lo = 1, hi = 4_000_000_000L;
        while (lo < hi) {
            long mid = (lo + hi) / 2;
            long transfer = formulaNs(accessNs, throughput, mid) - accessNs;
            if (transfer >= accessNs) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static void partCrossover(long[] sizes) {
        long[] star = new long[DISKS.length];
        for (int d = 0; d < DISKS.length; d++) star[d] = crossoverBySearch(DISKS[d][0], DISKS[d][1]);
        need(Arrays.equals(star, new long[]{200_000L, 50_000L, 1_250_000L, 50_000L}), "2a crossover sizes " + Arrays.toString(star));
        long wrongSide = 0;
        for (int d = 0; d < DISKS.length; d++) {
            long a = DISKS[d][0], th = DISKS[d][1];
            long[] probe = Arrays.copyOf(sizes, sizes.length + 3);
            probe[sizes.length] = star[d] - 1;
            probe[sizes.length + 1] = star[d];
            probe[sizes.length + 2] = star[d] + 1;
            for (long n : probe) {
                long total = formulaNs(a, th, n);
                boolean ok = n < star[d] ? 2 * a > total : (n == star[d] ? 2 * a == total : 2 * a < total);
                if (!ok) wrongSide++;
            }
        }
        eq("2b sizes on the wrong side of the crossover", wrongSide, 0);
        note("crossover sizes in bytes (access time x throughput): " + c(star[0]) + ", " + c(star[1]) + ", " + c(star[2]) + ", " + c(star[3]));
    }

    // ---------- the same bytes, different jobs ----------
    static long serialJobNs(long readSize, long totalBytes) {
        long reads = totalBytes / readSize;
        long t = 0;
        for (long i = 0; i < reads; i++) t += formulaNs(ACCESS, THROUGHPUT, readSize);
        return t;
    }

    static void partJobs() {
        final int reads = 1_000_000;
        Random rnd = new Random(20261226L);
        long total = 0;
        long[] count = new long[3];
        final long[] classSize = {4_000L, 1_000_000L, 100_000_000L};
        for (int i = 0; i < reads; i++) {
            int r = rnd.nextInt(100);
            int k = r < 90 ? 0 : (r < 99 ? 1 : 2);
            count[k]++;
            total += formulaNs(ACCESS, THROUGHPUT, classSize[k]);
        }
        long byClass = 0;
        for (int k = 0; k < 3; k++) byClass += count[k] * formulaNs(ACCESS, THROUGHPUT, classSize[k]);
        eq("3a stream cost by reads against by class counts", total, byClass);
        double sd = Math.sqrt(reads * 0.01 * 0.99);
        need(Math.abs(count[2] - 10_000) <= 6 * sd, "3b large reads " + count[2] + " are over six deviations from 10,000");

        final long bytes = 10_000_000_000L;
        long small = serialJobNs(4_000L, bytes), mid = serialJobNs(1_000_000L, bytes), large = serialJobNs(1_000_000_000L, bytes);
        eq("3c 4,000-byte reads, 10,000,000,000 bytes, in ns", small, 2_550_000_000_000L);
        eq("3d 1,000,000-byte reads in ns", mid, 60_000_000_000L);
        eq("3e 1 GB reads in ns", large, 50_010_000_000L);
        near("3f first job over last", (double) small / large, 50.9898, 0.0001);
        double rateSmall = bytes / (small / 1e9) / 1e6, rateLarge = bytes / (large / 1e9) / 1e6;
        need(Math.abs(rateSmall - 200.0 / 51.0) <= 0.0001 && Math.abs(rateLarge - 199.96) <= 0.001,
                "3g rates in MB a second " + rateSmall + " and " + rateLarge);
        note("10,000,000,000 bytes on one disk: " + c(small / 1_000_000_000L) + " s in 4,000-byte reads (" + String.format(Locale.ROOT, "%.2f", rateSmall) + " MB a second), "
                + c(mid / 1_000_000_000L) + " s in 1,000,000-byte reads, " + String.format(Locale.ROOT, "%.2f", large / 1e9) + " s in 1 GB reads (" + String.format(Locale.ROOT, "%.2f", rateLarge)
                + " MB a second); seeded stream: " + c(count[0]) + " small, " + c(count[1]) + " mid, " + c(count[2]) + " large reads, " + c(total / 1_000_000_000L) + " s in all");
    }

    // ---------- the throughput cap ----------
    static long wholeOpsInOneSecond(long throughput, long block) {
        long step = NS / throughput;
        long clock = 0, done = 0;
        while (clock + block * step <= NS) {
            clock += block * step;
            done++;
        }
        return done;
    }

    static void partCap() {
        eq("4a whole 64,000-byte operations in a second at 250 MB a second", wholeOpsInOneSecond(250_000_000L, 64_000L), 3_906);
        eq("4b whole 4,000-byte operations in a second", wholeOpsInOneSecond(250_000_000L, 4_000L), 62_500);
    }

    // ---------- a year of storage ----------
    static void partYear() {
        final long perDay = 2_000_000L * 3_000_000L;
        long byDay = 0;
        for (int day = 1; day <= 365; day++) byDay += perDay;
        eq("5a bytes in a year by day", byDay, 2_190_000_000_000_000L);
        need(byDay % 1_000_000_000_000L == 0 && byDay / 1_000_000_000_000L == 2_190, "5b terabytes (decimal) " + byDay / 1_000_000_000_000L + " with remainder " + byDay % 1_000_000_000_000L);
        int[] month = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        long byMonth = 0;
        for (int m : month) byMonth += m * perDay;
        eq("5c bytes in a year by month", byMonth, byDay);
        eq("5d whole binary terabytes in that year", byDay >> 40, 1_991);
        note("a year: " + c(byDay) + " bytes = 2,190 TB decimal = " + c(byDay >> 40) + " whole TiB");
    }

    // ---------- failure domains ----------
    static final int ZONE = 0, MACHINE = 1, DISK = 2;

    /** Chance that every copy is lost: all failure patterns listed. kind[u] is the kind of unit u, path[c] the units whose failure takes copy c. */
    static double lossByListing(double[] p, int[][] path) {
        int u = p.length;
        double total = 0;
        for (int mask = 0; mask < (1 << u); mask++) {
            double pr = 1;
            for (int i = 0; i < u; i++) pr *= ((mask >> i) & 1) == 1 ? p[i] : 1 - p[i];
            if (allLost(mask, path)) total += pr;
        }
        return total;
    }

    static boolean allLost(int mask, int[][] path) {
        for (int[] copy : path) {
            boolean lost = false;
            for (int x : copy) if (((mask >> x) & 1) == 1) lost = true;
            if (!lost) return false;
        }
        return true;
    }

    /** Blocks lost when the disks marked failed take every copy stored on them; copyDisks[b] lists the disk of each copy of block b. */
    static int blocksLost(int[][] copyDisks, boolean[] diskFailed) {
        int lost = 0;
        for (int[] copies : copyDisks) {
            boolean alive = false;
            for (int d : copies) if (!diskFailed[d]) alive = true;
            if (!alive) lost++;
        }
        return lost;
    }

    static int[][] placement(int blocks, int... disks) {
        int[][] out = new int[blocks][];
        for (int b = 0; b < blocks; b++) out[b] = disks.clone();
        return out;
    }

    static long[] fatalSingles(int[] kind, int[][] path) {
        long[] byKind = new long[3];
        for (int i = 0; i < kind.length; i++) if (allLost(1 << i, path)) byKind[kind[i]]++;
        return byKind;
    }

    static double lossBySeededRun(double[] p, int[][] path, int trials, long seed) {
        Random rnd = new Random(seed);
        long lost = 0;
        for (int t = 0; t < trials; t++) {
            int mask = 0;
            for (int i = 0; i < p.length; i++) if (rnd.nextDouble() < p[i]) mask |= 1 << i;
            if (allLost(mask, path)) lost++;
        }
        return (double) lost / trials;
    }

    static void partFailure() {
        final double z = 0.01, m = 0.02, k = 0.05;
        double[][] p = {{z, m, k}, {z, m, k, k}, {z, m, k, m, k}, {z, m, k, z, m, k}};
        int[][] kind = {{ZONE, MACHINE, DISK}, {ZONE, MACHINE, DISK, DISK}, {ZONE, MACHINE, DISK, MACHINE, DISK}, {ZONE, MACHINE, DISK, ZONE, MACHINE, DISK}};
        int[][][] path = {
                {{0, 1, 2}, {0, 1, 2}},
                {{0, 1, 2}, {0, 1, 3}},
                {{0, 1, 2}, {0, 3, 4}},
                {{0, 1, 2}, {3, 4, 5}}};
        double[] want = {0.07831, 0.0322255, 0.01471339, 0.0061324561};
        String[] name = {"one disk", "two disks, one machine", "two machines, one zone", "two zones"};
        double[] tol = {0.0016120, 0.0010596, 0.0007224, 0.0004684};
        for (int i = 0; i < 4; i++) near("6" + (char) ('a' + i) + " exact loss, " + name[i], lossByListing(p[i], path[i]), want[i], 1e-12);
        final int trials = 1_000_000;
        double[] seen = new double[4];
        for (int i = 0; i < 4; i++) {
            seen[i] = lossBySeededRun(p[i], path[i], trials, 20261227L + i);
            near("6" + (char) ('e' + i) + " seeded loss, " + name[i], seen[i], want[i], tol[i]);
        }
        long[][] fatal = new long[4][];
        for (int i = 0; i < 4; i++) fatal[i] = fatalSingles(kind[i], path[i]);
        need(Arrays.deepEquals(fatal, new long[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 0}, {0, 0, 0}}), "6i single failures that kill both copies, by zone, machine, disk: " + Arrays.deepToString(fatal));

        // blocks placed on disks: the loss rule is applied to each placement, not coded per case
        final int blocks = 100, runs = 10_000;
        int[][] oneCopy = placement(blocks, 0), twoOnOneDisk = placement(blocks, 0, 0), twoOnTwoDisks = placement(blocks, 0, 1);
        Random rnd = new Random(20261231L);
        long mixed = 0, runsWithLoss = 0, oneCopyLost = 0, twoSameLost = 0, wrong = 0, oneFailed = 0;
        for (int t = 0; t < runs; t++) {
            boolean[] failed = {rnd.nextDouble() < k, rnd.nextDouble() < k};
            int a = blocksLost(oneCopy, failed), b = blocksLost(twoOnOneDisk, failed), d = blocksLost(twoOnTwoDisks, failed);
            if (a != 0 && a != blocks) mixed++;
            if (a > 0) runsWithLoss++;
            oneCopyLost += a;
            twoSameLost += b;
            boolean both = failed[0] && failed[1];
            if (failed[0] != failed[1]) oneFailed++;
            if (d != (both ? blocks : 0)) wrong++;
        }
        double sd = Math.sqrt(runs * k * (1 - k));
        need(mixed == 0 && Math.abs(runsWithLoss - runs * k) <= 6 * sd, "6j blocks on one disk: mixed runs " + mixed + ", runs with loss " + runsWithLoss);
        eq("6k blocks lost with two copies on one disk against one copy", twoSameLost, oneCopyLost);
        double sdOne = Math.sqrt(runs * 0.095 * 0.905);
        need(wrong == 0 && Math.abs(oneFailed - runs * 0.095) <= 6 * sdOne, "6l copies on two disks: wrong runs " + wrong + ", runs with one disk down " + oneFailed);
        note("loss of both copies in a year (exact | seeded, 1,000,000 runs): " + name[0] + " " + want[0] + " | " + seen[0] + "; " + name[1] + " " + want[1] + " | " + seen[1]
                + "; " + name[2] + " " + want[2] + " | " + seen[2] + "; " + name[3] + " " + want[3] + " | " + seen[3]
                + "; two copies on one disk lose " + c(twoSameLost) + " blocks in 10,000 runs, as many as one copy (" + c(oneCopyLost) + "); exactly one disk is down in " + c(oneFailed) + " of 10,000 runs and a copy on a second disk keeps every block");
    }

    public static void main(String[] args) {
        long[] sizes = sizes();
        partModel(sizes);
        partCrossover(sizes);
        partJobs();
        partCap();
        partYear();
        partFailure();
        System.out.println("OK B-block-storage checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
