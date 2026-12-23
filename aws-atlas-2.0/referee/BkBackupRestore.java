// V1 · 2026-12-22 17:57 CST
import java.math.BigDecimal;
import java.util.*;
import java.util.zip.CRC32;

/*
 * Referee for B-backup-restore: copies on a schedule, what a restore brings back, what replication does not protect against, where the copies sit,
 * how long a restore takes, and which copies can be trusted.
 * Model: time in whole ticks (seconds); r writes arrive in every tick and every write has a number 0, 1, 2, ... A backup is taken at the end of every
 * G-th tick (after ticks G-1, 2G-1, ...) and holds every write made so far; before tick 0 there is an empty backup. A loss strikes at the end of tick T,
 * after that tick's writes and before a backup that falls due at that moment; the store is restored from the latest backup taken before it.
 * Scaled down where the real thing is huge: a toy of 5 writes a tick and a gap of 24 ticks stands for 500 a second and a nightly copy (the claim is the
 * same); the full-size numbers are also run with plain counters. Not run, and why: the price of storage classes and the thinning of old copies (cost and
 * choice), and whether people really run the drill (a habit, not code).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Recovery point. With j = T mod G the latest backup holds writes 0 to r x (T - j) - 1 and the store held 0 to r x (T + 1) - 1, so the writes lost are
 *     exactly r x (j + 1): from r to r x G, the worst case being the whole gap (a loss in the last tick before a backup). Toy: 5 to 120 over 240 ticks, mean 62.5.
 *     Full size, 500 a second and G = 86,400: worst 43,200,000 = 500 x 86,400 (the page), best 500, and over 3 days the sum 3 x r x G x (G + 1) / 2 =
 *     5,598,784,800,000. DR-095: 50 a second and four hours: worst 50 x 14,400 = 720,000. The restored store is exactly the writes up to the backup,
 *     none newer (set equality at each of the 240 ticks).
 *  b. Replication copies a mistake. Three replicas apply every write at once; at the end of tick 30 a wrong command removes every write whose number is
 *     odd (the prefix "b"). Writes made by then: 155, of which 77 are odd; by the backup at the end of tick 23: 120 writes, 60 odd. After the command each
 *     replica holds 0 of the 77; the restore brings back 60; the 17 odd writes of ticks 24 to 30 (35 writes, numbers 120 to 154) are gone for good.
 *  c. Copies kept apart and locked. A command run with the credentials of account A removes every object in A whose lock has run out. Four designs of one
 *     copy, tried at each tick 0 to 59: copy in A without a lock survives 0 times, in A locked until tick 30 survives 30 (ticks 0 to 29), in B survives 60,
 *     in B and locked survives 60. The original (in A, no lock) never survives.
 *  d. Restore time. Reading 5,000,000 MB at 200 MB a tick takes 25,000 ticks = 6.944 hours (DR-147); in the 30 minutes (1,800 ticks) the business named,
 *     360,000 MB are back (7.2 percent), the restore needs 25,000 / 1,800 = 13.9 times that time, and the least read speed that fits 1,800 ticks is
 *     2,778 MB a tick (5,000,000 / 1,800 = 2,777.8). The time grows with the size: 50 TB takes exactly ten times as long (250,000).
 *  e. Trusting a copy. A 64-byte copy with a manifest of length and CRC32: each of the 512 single-bit flips is caught (CRC32 detects every single-bit error),
 *     and each of the 64 truncations 0 to 63 bytes (0 being a dump that stored nothing) is caught by the length: 576 of 576. Without a manifest a restore
 *     accepts all 576. A key deleted for good: 30 daily copies sealed with one key restore 0 of 30; sealed with 30 different keys, deleting one key
 *     leaves 29 restorable.
 *  f. Hardware against a mistake (DR-015). 10^10 objects with a loss chance of 10^-11 each a year (99.999999999 percent: 100 - 99.999999999 = 10^-9 percent
 *     exactly) lose 0.1 object a year; a seeded run of 200,000 years draws a Poisson number each year: the mean lies within 6 x sqrt(0.1 / 200,000) =
 *     0.00424 of 0.1 and the share of years with any loss within 6 x sqrt(p x (1 - p) / 200,000) = 0.00394 of p = 1 - e^-0.1 = 0.09516. One wrong command
 *     that removes all 10^10 objects loses 10^11 times a year's expected hardware loss.
 */
public class BkBackupRestore {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-backup-restore " + why);
            System.exit(1);
        }
    }

    /** Plain counters: returns {worst loss, best loss, sum of the losses} over the ticks, a loss at the end of every tick. */
    static long[] recoveryPoint(long r, long g, long ticks) {
        long written = 0, backedUp = 0, max = 0, min = Long.MAX_VALUE, sum = 0;
        for (long t = 0; t < ticks; t++) {
            written += r;                                  // the writes of tick t
            long lost = written - backedUp;                // a loss at the end of tick t, before the backup that falls due then
            max = Math.max(max, lost);
            min = Math.min(min, lost);
            sum += lost;
            if ((t + 1) % g == 0) backedUp = written;      // the backup taken at the end of every g-th tick
        }
        return new long[]{max, min, sum};
    }

    /** Ticks needed to read a copy of sizeMb at mbPerTick. */
    static long restoreTicks(long sizeMb, long mbPerTick) {
        long done = 0, ticks = 0;
        while (done < sizeMb) {
            done += Math.min(mbPerTick, sizeMb - done);
            ticks++;
        }
        return ticks;
    }

    static long crc(byte[] b, int len) {
        CRC32 c = new CRC32();
        c.update(b, 0, len);
        return c.getValue();
    }

    /** What a restore does with a copy: with a manifest it compares length and CRC32 first; without one it accepts whatever is there. */
    static boolean restoreAccepts(byte[] copy, int len, boolean hasManifest, int manifestLen, long manifestCrc) {
        if (!hasManifest) return true;
        return len == manifestLen && crc(copy, len) == manifestCrc;
    }

    /** A command run with the credentials of account A at tick t removes every object in A whose lock has run out; nothing in B is reachable. */
    static boolean survivesDelete(int account, int lockEnd, int t) {
        return !(account == 0 && t >= lockEnd);
    }

    static int poisson(SplittableRandom rnd, double lambda) {
        double limit = Math.exp(-lambda), p = 1;
        int k = 0;
        do { k++; p *= rnd.nextDouble(); } while (p > limit);
        return k - 1;
    }

    public static void main(String[] args) {
        // a. recovery point
        int r = 5, g = 24, ticks = 240;
        Set<Integer> store = new HashSet<>();
        Set<Integer> latestBackup = new HashSet<>();        // the empty backup before tick 0
        long toyMax = 0, toyMin = Long.MAX_VALUE, toySum = 0;
        for (int t = 0; t < ticks; t++) {
            for (int i = 0; i < r; i++) store.add(r * t + i);
            int j = t % g;
            Set<Integer> restored = new HashSet<>(latestBackup);          // the loss at the end of tick t
            Set<Integer> expected = new HashSet<>();
            for (int id = 0; id < r * (t - j); id++) expected.add(id);
            need(restored.equals(expected), "tick " + t + ": the restored store should be exactly writes 0 to " + (r * (t - j) - 1));
            int lost = store.size() - restored.size();
            need(lost == r * (j + 1), "tick " + t + ": " + (r * (j + 1)) + " writes should be lost, but " + lost);
            boolean newer = false;
            for (int id : restored) if (id >= r * (t - j)) newer = true;
            need(!newer, "tick " + t + ": the restore should hold nothing newer than the backup");
            toyMax = Math.max(toyMax, lost);
            toyMin = Math.min(toyMin, lost);
            toySum += lost;
            if ((t + 1) % g == 0) latestBackup = new HashSet<>(store);
        }
        need(toyMax == (long) r * g && toyMin == r && toySum == (long) (ticks / g) * r * g * (g + 1) / 2, "toy: worst r x G = 120, best 5 and the sum over ten cycles 15,000, but " + toyMax + ", " + toyMin + ", " + toySum);
        need(toySum * 2 == (long) ticks * 125, "toy: the mean loss should be 62.5");
        long[] full = recoveryPoint(500, 86_400, 3 * 86_400L);
        need(full[0] == 43_200_000L && full[0] == 500L * 86_400, "nightly copy at 500 a second: the worst loss should be 43,200,000, but " + full[0]);
        need(full[1] == 500, "nightly copy: the best loss should be 500, but " + full[1]);
        need(full[2] == 3L * 500 * 86_400 * 86_401 / 2, "nightly copy: the sum of the losses over three days should be 5,598,784,800,000, but " + full[2]);
        long[] fourHours = recoveryPoint(50, 4 * 3_600, 3 * 4 * 3_600L);
        need(fourHours[0] == 720_000, "a backup every four hours at 50 a second: the worst loss should be 720,000 (DR-095), but " + fourHours[0]);
        notes.append("recovery point: toy worst " + toyMax + ", best " + toyMin + ", mean " + toySum / (double) ticks + "; nightly at 500 a second: worst " + full[0] + ", best " + full[1] + "; four hours at 50 a second: worst " + fourHours[0] + "\n");

        // b. replication copies a mistake
        List<Set<Integer>> replicas = new ArrayList<>();
        for (int i = 0; i < 3; i++) replicas.add(new HashSet<>());
        Set<Integer> backup = new HashSet<>();
        for (int t = 0; t <= 30; t++) {
            for (int i = 0; i < r; i++) for (Set<Integer> s : replicas) s.add(r * t + i);
            if (t == 23) backup = new HashSet<>(replicas.get(0));
        }
        need(replicas.get(0).size() == 155 && backup.size() == 120, "155 writes by tick 30 and 120 by tick 23");
        int odd = 0, oddBackup = 0;
        for (int id : replicas.get(0)) if (id % 2 == 1) odd++;
        for (int id : backup) if (id % 2 == 1) oddBackup++;
        need(odd == 77 && oddBackup == 60, "77 odd writes by tick 30 and 60 by tick 23, but " + odd + " and " + oddBackup);
        for (Set<Integer> s : replicas) s.removeIf(id -> id % 2 == 1);        // the wrong command, copied faithfully to every replica
        for (Set<Integer> s : replicas) {
            int left = 0;
            for (int id : s) if (id % 2 == 1) left++;
            need(left == 0 && s.size() == 78, "after the mistake every replica should hold 0 of the 77 odd writes and 78 even ones");
        }
        Set<Integer> restoredAll = new HashSet<>(replicas.get(0));
        restoredAll.addAll(backup);                                           // restoring the backup over what is left
        int back = 0;
        for (int id : restoredAll) if (id % 2 == 1) back++;
        need(back == 60 && 77 - back == 17, "the restore should bring back 60 of the 77 and lose 17, but " + back);
        notes.append("replication: all 3 replicas lose " + odd + " writes at once; the backup brings back " + back + ", " + (odd - back) + " are gone for good\n");

        // c. copies kept apart and locked
        int[][] designs = {{0, 0}, {0, 30}, {1, 0}, {1, 30}};                 // {account of the copy (0 = A, 1 = B), lock runs until tick}
        int[] expectSurvive = {0, 30, 60, 60};
        for (int d = 0; d < designs.length; d++) {
            int survives = 0;
            for (int t = 0; t < 60; t++) {
                if (survivesDelete(designs[d][0], designs[d][1], t)) survives++;
                need(!survivesDelete(0, 0, t), "the original (in account A, no lock) should never survive a delete at tick " + t);
            }
            need(survives == expectSurvive[d], "design " + d + ": the copy should survive " + expectSurvive[d] + " of 60 times, but " + survives);
        }
        notes.append("copies: same account unlocked survives 0 of 60 deletes, same account locked to tick 30 survives 30, other account survives 60\n");

        // d. restore time
        long ticksFull = restoreTicks(5_000_000L, 200);
        need(ticksFull == 25_000, "5,000,000 MB at 200 MB a tick should take 25,000 ticks, but " + ticksFull);
        need(Math.abs(ticksFull / 3_600.0 - 6.944444444) < 1e-8, "25,000 s should be 6.944 hours (DR-147)");
        long inThirty = 1_800L * 200;
        need(inThirty == 360_000 && inThirty * 1000 / 5_000_000 == 72, "in 1,800 ticks 360,000 MB (7.2 percent) are back");
        need(ticksFull * 9 == 125L * 1_800, "the restore needs 25,000 / 1,800 = 125 / 9 = 13.9 times the 30 minutes");
        long speed = 200;
        while (restoreTicks(5_000_000L, speed) > 1_800) speed++;
        need(speed == 2_778 && restoreTicks(5_000_000L, 2_777) > 1_800, "the least read speed that fits 30 minutes should be 2,778 MB a tick, but " + speed);
        need(restoreTicks(50_000_000L, 200) == 250_000, "a ten times larger copy should take ten times as long");
        notes.append("restore: 5 TB at 200 MB/s = " + ticksFull + " s = " + String.format(Locale.ROOT, "%.3f", ticksFull / 3600.0) + " h; 30 minutes needs " + speed + " MB/s\n");

        // e. trusting a copy
        byte[] data = new byte[64];
        SplittableRandom dataRnd = new SplittableRandom(20261222L);
        for (int i = 0; i < 64; i++) data[i] = (byte) dataRnd.nextInt(256);
        long manifestCrc = crc(data, 64);
        need(restoreAccepts(data, 64, true, 64, manifestCrc), "the intact copy should be accepted");
        int caught = 0, acceptedWithout = 0, damaged = 0;
        for (int bit = 0; bit < 512; bit++) {
            byte[] c = data.clone();
            c[bit / 8] ^= (byte) (1 << (bit % 8));
            damaged++;
            if (!restoreAccepts(c, 64, true, 64, manifestCrc)) caught++;
            if (restoreAccepts(c, 64, false, 64, manifestCrc)) acceptedWithout++;
        }
        for (int len = 0; len < 64; len++) {
            byte[] c = Arrays.copyOf(data, len);
            damaged++;
            if (!restoreAccepts(c, len, true, 64, manifestCrc)) caught++;
            if (restoreAccepts(c, len, false, 64, manifestCrc)) acceptedWithout++;
        }
        need(damaged == 576 && caught == 576, "with a manifest all 576 damaged copies should be caught, but " + caught + " of " + damaged);
        need(acceptedWithout == 576, "without a manifest all 576 damaged copies should be accepted, but " + acceptedWithout);
        int copies = 30;
        int[] keyOfCopy = new int[copies];                                   // 30 daily copies, all sealed with key 0
        Set<Integer> vault = new HashSet<>(Collections.singleton(0));
        vault.remove(0);                                                     // the key is deleted for good
        int restorable = 0;
        for (int c = 0; c < copies; c++) if (vault.contains(keyOfCopy[c])) restorable++;
        need(restorable == 0, "30 copies sealed with one deleted key should restore 0, but " + restorable);
        vault = new HashSet<>();
        for (int c = 0; c < copies; c++) { keyOfCopy[c] = c; vault.add(c); } // 30 copies, 30 keys
        vault.remove(7);
        restorable = 0;
        for (int c = 0; c < copies; c++) if (vault.contains(keyOfCopy[c])) restorable++;
        need(restorable == 29, "30 copies with 30 keys and one key deleted should leave 29, but " + restorable);
        notes.append("trust: manifest catches " + caught + " of " + damaged + " damaged copies, none without; one shared key lost: 0 of 30 restorable\n");

        // f. hardware against a mistake
        need(new BigDecimal("100").subtract(new BigDecimal("99.999999999")).movePointLeft(2).compareTo(new BigDecimal("1E-11")) == 0, "99.999999999 percent should be a loss chance of 10^-11");
        double lambda = 10_000_000_000.0 * 1e-11;
        need(Math.abs(lambda - 0.1) < 1e-12, "expected hardware loss should be 0.1 object a year (DR-015)");
        SplittableRandom rnd = new SplittableRandom(20261222L);
        int years = 200_000;
        long lostObjects = 0;
        int yearsWithLoss = 0;
        for (int y = 0; y < years; y++) {
            int k = poisson(rnd, lambda);
            lostObjects += k;
            if (k > 0) yearsWithLoss++;
        }
        double mean = lostObjects / (double) years;
        need(Math.abs(mean - 0.1) <= 6 * Math.sqrt(0.1 / years), "the mean loss " + mean + " a year should be within " + 6 * Math.sqrt(0.1 / years) + " of 0.1");
        double pAny = 1 - Math.exp(-0.1);
        double share = yearsWithLoss / (double) years;
        need(Math.abs(share - pAny) <= 6 * Math.sqrt(pAny * (1 - pAny) / years), "the share of years with a loss " + share + " should be within " + 6 * Math.sqrt(pAny * (1 - pAny) / years) + " of " + pAny);
        need(Math.abs(10_000_000_000.0 / lambda - 1e11) < 1, "one wrong command should lose 10^11 times a year's expected hardware loss");
        notes.append("hardware: mean " + String.format(Locale.ROOT, "%.5f", mean) + " lost a year over " + years + " years, " + String.format(Locale.ROOT, "%.4f", share) + " of years lose any (expected 0.09516); a wrong command loses 10^11 times as much\n");

        System.out.println("OK B-backup-restore checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
