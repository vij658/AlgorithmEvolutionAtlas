// V1 · 2026-12-23 00:39 CST
/*
 * B-content-dedup referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page claims: a chunk named by a hash of its own bytes is stored once however many files hold it; a file is
 * a list of such names and is rebuilt exactly from them; saved storage is 100 x (1 - 1 / copies), 99.9999 percent for
 * a million identical files; a delete needs a count of users per chunk; chunk edges at fixed offsets stop matching after
 * a one-byte insertion, while edges that follow the content survive it; per-user encryption removes the saving; a clash
 * between two different chunks is about 4 x 10^-52 percent for 10^12 chunks and a 256-bit hash. Drills replayed:
 * DR-079 (1,000 nightly backups of 1 TB with 2 percent changed need 20.98 TB) and DR-080 (a 64 GB index of 40-byte
 * entries covers 12.8 TB of 8 KB chunks).
 *
 * Model. A store keeps chunk bytes under a name and a count of users per name; the hash is SHA-256 in hex, or the broken
 * variant that names a chunk by its first byte. Two chunkers: fixed size, and content-defined, which ends a chunk after any
 * byte where the sum of the last 8 bytes is a multiple of 64. A seeded xorshift64 generator makes the bytes; the numbers
 * below came from a separate Python program with its own copy of the generator and the chunkers.
 *
 * Checks (every number derived before the first run; none widened):
 *  1. A corpus of 400 files built from 16 random blocks of 150 bytes plus a short unique tail (file j has j mod 9 blocks,
 *     the blocks (5j + 3k + 1) mod 16, and a tail of j mod 50 bytes) is stored with each chunker and every file is rebuilt
 *     exactly; exactly one file (j = 0) is empty.
 *  2. With 150-byte fixed chunks the store holds 408 distinct chunks (16 blocks and 392 tails) and 12,200 bytes for 248,300
 *     bytes of files and 1,982 chunk references: 9,508 ten-thousandths saved.
 *  3. Two files built from blocks 1, 2, 3 and from blocks 3, 4, 2 take 600 bytes together, not 900, and both rebuild.
 *  4. 100,000 identical files of 4 chunks of 64 bytes take 256 bytes of 25,600,000; the saved share, 999,990 per million, equals
 *     1,000,000 - 1,000,000 / copies; the same formula gives 999,999 per million, 99.9999 percent, for 1,000,000 copies.
 *  5. Ten users with the same 6-chunk file share 6 chunks (90 percent saved); if each user encrypts with their own key the
 *     store holds 60 chunks and saves nothing.
 *  6. Four files [b0 b1], [b1 b2], [b2 b3], [b3 b0]: deleting the first with a count of users keeps all other files whole and the
 *     count empties the store after all four go; deleting the first by removing its chunks outright breaks exactly 2 files.
 *  7. One byte inserted at the front of 100,000 random bytes: with fixed 64-byte chunks 1,563 chunks share nothing (0 shared);
 *     with content-defined chunks 1,554 chunks keep 1,553 of them.
 *  8. 1,024 one-chunk files whose chunks differ in the second byte: the first-byte hash makes 256 names and 768 files come back
 *     wrong; SHA-256 makes 1,024 names and no wrong file.
 *  9. The clash odds: for three small cases (100 names of 32 bits, 1,000 of 40, 10,000 of 64) the exact chance, computed as one
 *     minus a product with 80 digits, lies between S - S^2/2 and S, where S = n(n-1)/2 over 2^bits; for 10^12 chunks and 256 bits
 *     100 x S is between 4.3 and 4.4 x 10^-52 percent.
 * 10. DR-079 replayed: 1,000 nightly versions of a 1,000-chunk dataset with 20 chunks replaced each night hold 20,980 distinct chunks
 *     (20.98 backups' worth) for 1,000,000 chunk references; the last night rebuilds exactly.
 * 11. DR-080: a SHA-256 name is 32 bytes, an entry 40, so 64 GB holds 1,600,000,000 entries and covers 12.8 TB of 8 KB chunks and
 *     6.4 TB of 4 KB chunks.
 */
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class BkContentDedup {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-content-dedup " + why);
            System.exit(1);
        }
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    // ---------- generator ----------
    static long state;

    static void seed(long s) {
        state = s;
    }

    static long next() {
        long x = state;
        x ^= x << 13;
        x ^= x >>> 7;
        x ^= x << 17;
        state = x;
        return x;
    }

    static int below(int n) {
        return (int) Long.remainderUnsigned(next(), n);
    }

    static byte[] randomBytes(int n) {
        byte[] b = new byte[n];
        for (int i = 0; i < n; i++) b[i] = (byte) below(256);
        return b;
    }

    static byte[] join(byte[]... parts) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : parts) o.write(p, 0, p.length);
        return o.toByteArray();
    }

    // ---------- hashes and chunkers ----------
    interface Hasher {
        String name(byte[] chunk);
    }

    interface Chunker {
        List<byte[]> cut(byte[] file);
    }

    static final MessageDigest SHA;

    static {
        try {
            SHA = MessageDigest.getInstance("SHA-256");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static final Hasher GOOD = chunk -> {
        StringBuilder sb = new StringBuilder(64);
        for (byte b : SHA.digest(chunk)) sb.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
        return sb.toString();
    };

    static final Hasher WEAK = chunk -> chunk.length == 0 ? "" : Integer.toString(chunk[0] & 0xFF);

    static Chunker fixed(final int size) {
        return file -> {
            List<byte[]> out = new ArrayList<>();
            for (int i = 0; i < file.length; i += size) out.add(Arrays.copyOfRange(file, i, Math.min(file.length, i + size)));
            return out;
        };
    }

    static final int WINDOW = 8, MODULUS = 64;

    static final Chunker CDC = file -> {
        List<byte[]> out = new ArrayList<>();
        int start = 0, sum = 0;
        for (int i = 0; i < file.length; i++) {
            sum += file[i] & 0xFF;
            if (i >= WINDOW) sum -= file[i - WINDOW] & 0xFF;
            if (i >= WINDOW - 1 && sum % MODULUS == 0) {
                out.add(Arrays.copyOfRange(file, start, i + 1));
                start = i + 1;
            }
        }
        if (start < file.length) out.add(Arrays.copyOfRange(file, start, file.length));
        return out;
    };

    // ---------- the store ----------
    static final class Store {
        final Hasher hasher;
        final Map<String, byte[]> chunks = new HashMap<>();
        final Map<String, Integer> users = new HashMap<>();
        long storedBytes = 0, logicalBytes = 0, chunkRefs = 0;

        Store(Hasher hasher) {
            this.hasher = hasher;
        }

        List<String> put(byte[] file, Chunker chunker) {
            List<String> names = new ArrayList<>();
            for (byte[] chunk : chunker.cut(file)) {
                String name = hasher.name(chunk);
                logicalBytes += chunk.length;
                chunkRefs++;
                if (!chunks.containsKey(name)) {
                    chunks.put(name, chunk);
                    storedBytes += chunk.length;
                }
                users.merge(name, 1, Integer::sum);
                names.add(name);
            }
            return names;
        }

        byte[] get(List<String> names) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            for (String n : names) {
                byte[] chunk = chunks.get(n);
                if (chunk == null) return null;
                o.write(chunk, 0, chunk.length);
            }
            return o.toByteArray();
        }

        void delete(List<String> names, boolean countUsers) {
            for (String n : names) {
                if (countUsers) {
                    int left = users.merge(n, -1, Integer::sum);
                    if (left > 0) continue;
                }
                byte[] chunk = chunks.remove(n);
                if (chunk != null) storedBytes -= chunk.length;
                users.remove(n);
            }
        }
    }

    static boolean rebuilds(Store s, List<String> names, byte[] original) {
        byte[] got = s.get(names);
        return got != null && Arrays.equals(got, original);
    }

    // ---------- the parts ----------
    static byte[][] pool = new byte[16][];
    static byte[][] corpus = new byte[400][];

    static void partCorpus() {
        seed(88_172_645_463_325_252L);
        for (int p = 0; p < 16; p++) pool[p] = randomBytes(150);
        for (int j = 0; j < 400; j++) {
            int nb = j % 9, t = j % 50;
            byte[] tail = new byte[t];
            for (int k = 0; k < t; k++) tail[k] = k == 0 ? (byte) (j & 0xFF) : k == 1 ? (byte) (j >> 8) : (byte) below(256);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            for (int k = 0; k < nb; k++) o.write(pool[(j * 5 + k * 3 + 1) % 16], 0, 150);
            o.write(tail, 0, t);
            corpus[j] = o.toByteArray();
        }
        long wrong = 0, empties = 0;
        for (byte[] f : corpus) if (f.length == 0) empties++;
        Chunker[] chunkers = {fixed(150), CDC};
        for (Chunker ch : chunkers) {
            Store s = new Store(GOOD);
            List<List<String>> lists = new ArrayList<>();
            for (byte[] f : corpus) lists.add(s.put(f, ch));
            for (int j = 0; j < corpus.length; j++) if (!rebuilds(s, lists.get(j), corpus[j])) wrong++;
        }
        need(wrong == 0 && empties == 1, "1 files that do not rebuild " + wrong + ", empty files " + empties);

        Store s = new Store(GOOD);
        for (byte[] f : corpus) s.put(f, fixed(150));
        long saved = (s.logicalBytes - s.storedBytes) * 10_000 / s.logicalBytes;
        need(s.chunks.size() == 408 && s.storedBytes == 12_200L && s.logicalBytes == 248_300L && s.chunkRefs == 1_982L && saved == 9_508L,
                "2 distinct chunks " + s.chunks.size() + ", stored " + s.storedBytes + ", logical " + s.logicalBytes + ", references " + s.chunkRefs + ", saved ten-thousandths " + saved);
        note("corpus: " + c(corpus.length) + " files, " + c(s.logicalBytes) + " bytes, " + c(s.chunks.size()) + " distinct chunks of 150 bytes or less, " + c(s.storedBytes) + " bytes stored, saved " + saved / 100 + "." + String.format(Locale.ROOT, "%02d", saved % 100) + " percent");

        Store pair = new Store(GOOD);
        byte[] a = join(pool[1], pool[2], pool[3]), b = join(pool[3], pool[4], pool[2]);
        List<String> na = pair.put(a, fixed(150)), nb = pair.put(b, fixed(150));
        need(pair.storedBytes == 600L && pair.logicalBytes == 900L && na.get(2).equals(nb.get(0)) && na.get(1).equals(nb.get(2)) && rebuilds(pair, na, a) && rebuilds(pair, nb, b),
                "3 pair of files stores " + pair.storedBytes + " bytes of " + pair.logicalBytes);
    }

    static long savedPpm(long copies) {
        return 1_000_000L - 1_000_000L / copies;
    }

    static void partSavings() {
        seed(1_234_567_891L);
        byte[] file = randomBytes(256);
        Store s = new Store(GOOD);
        for (int i = 0; i < 100_000; i++) s.put(file, fixed(64));
        long measured = (s.logicalBytes - s.storedBytes) * 1_000_000L / s.logicalBytes;
        need(s.storedBytes == 256L && s.logicalBytes == 25_600_000L && measured == 999_990L && measured == savedPpm(100_000) && savedPpm(1_000_000) == 999_999L,
                "4 stored " + s.storedBytes + " of " + s.logicalBytes + ", saved per million " + measured + ", formula for a million copies " + savedPpm(1_000_000));
        note("savings: 100,000 identical files store " + s.storedBytes + " bytes of " + c(s.logicalBytes) + " (" + measured + " per million saved); the formula gives " + savedPpm(1_000_000) + " per million for 1,000,000 copies");

        byte[] plain = randomBytes(384);
        Store shared = new Store(GOOD), keyed = new Store(GOOD);
        for (int user = 0; user < 10; user++) {
            shared.put(plain, fixed(64));
            byte[] ks = new byte[plain.length], cipher = new byte[plain.length];
            new Random(1_000L + user).nextBytes(ks);
            for (int i = 0; i < plain.length; i++) cipher[i] = (byte) (plain[i] ^ ks[i]);
            keyed.put(cipher, fixed(64));
        }
        long savedShared = (shared.logicalBytes - shared.storedBytes) * 100 / shared.logicalBytes, savedKeyed = (keyed.logicalBytes - keyed.storedBytes) * 100 / keyed.logicalBytes;
        need(shared.chunks.size() == 6 && keyed.chunks.size() == 60 && savedShared == 90 && savedKeyed == 0,
                "5 chunks without keys " + shared.chunks.size() + " and with keys " + keyed.chunks.size() + ", saved percent " + savedShared + " and " + savedKeyed);
    }

    static void partDelete() {
        seed(77_777L);
        byte[][] block = new byte[4][];
        for (int i = 0; i < 4; i++) block[i] = randomBytes(150);
        byte[][] file = new byte[4][];
        for (int k = 0; k < 4; k++) file[k] = join(block[k], block[(k + 1) % 4]);

        Store counted = new Store(GOOD);
        List<List<String>> names = new ArrayList<>();
        for (byte[] f : file) names.add(counted.put(f, fixed(150)));
        long broken = 0, firstStored = -1;
        for (int k = 0; k < 4; k++) {
            counted.delete(names.get(k), true);
            if (k == 0) firstStored = counted.storedBytes;
            for (int m = k + 1; m < 4; m++) if (!rebuilds(counted, names.get(m), file[m])) broken++;
        }
        boolean emptyAtEnd = counted.chunks.isEmpty() && counted.storedBytes == 0 && counted.users.isEmpty();

        Store outright = new Store(GOOD);
        List<List<String>> names2 = new ArrayList<>();
        for (byte[] f : file) names2.add(outright.put(f, fixed(150)));
        outright.delete(names2.get(0), false);
        long brokenOutright = 0;
        for (int m = 1; m < 4; m++) if (!rebuilds(outright, names2.get(m), file[m])) brokenOutright++;
        need(broken == 0 && firstStored == 600L && emptyAtEnd && brokenOutright == 2, "6 files broken with a count " + broken + ", bytes after the first delete " + firstStored + ", empty at the end " + emptyAtEnd + ", files broken by removing outright " + brokenOutright);
    }

    static long[] shareAfterInsert(Chunker ch, byte[] data, byte[] changed) {
        Store s = new Store(GOOD);
        List<String> a = s.put(data, ch), b = s.put(changed, ch);
        Set<String> sa = new HashSet<>(a), sb = new HashSet<>(b), both = new HashSet<>(sa);
        both.retainAll(sb);
        return new long[]{a.size(), b.size(), sa.size(), sb.size(), both.size()};
    }

    static void partEdges() {
        seed(362_436_069L);
        byte[] data = randomBytes(100_000);
        byte[] changed = join(new byte[]{(byte) 171}, data);
        long[] f = shareAfterInsert(fixed(64), data, changed), g = shareAfterInsert(CDC, data, changed);
        need(Arrays.equals(f, new long[]{1_563, 1_563, 1_563, 1_563, 0}) && Arrays.equals(g, new long[]{1_554, 1_554, 1_554, 1_554, 1_553}),
                "7 fixed edges " + Arrays.toString(f) + ", content edges " + Arrays.toString(g));
        note("edges: after one byte is inserted at the front of 100,000 bytes, fixed 64-byte chunks share " + f[4] + " of " + f[2] + ", content-defined chunks share " + g[4] + " of " + g[2]);
    }

    static void partWeak() {
        byte[][] file = new byte[1_024][];
        for (int i = 0; i < 1_024; i++) file[i] = new byte[]{(byte) i, (byte) (i >> 8), 1, 2, 3, 4, 5, 6};
        long[] wrong = new long[2], names = new long[2];
        Hasher[] hashers = {WEAK, GOOD};
        for (int h = 0; h < 2; h++) {
            Store s = new Store(hashers[h]);
            List<List<String>> lists = new ArrayList<>();
            for (byte[] f : file) lists.add(s.put(f, fixed(8)));
            for (int i = 0; i < file.length; i++) if (!rebuilds(s, lists.get(i), file[i])) wrong[h]++;
            names[h] = s.chunks.size();
        }
        need(names[0] == 256 && wrong[0] == 768 && names[1] == 1_024 && wrong[1] == 0, "8 first-byte hash: names " + names[0] + ", wrong files " + wrong[0] + "; SHA-256: names " + names[1] + ", wrong files " + wrong[1]);
    }

    static final MathContext MC = new MathContext(80);

    static BigDecimal bound(BigInteger n, int bits) {
        BigInteger pairs = n.multiply(n.subtract(BigInteger.ONE)).shiftRight(1);
        return new BigDecimal(pairs).divide(new BigDecimal(BigInteger.ONE.shiftLeft(bits)), MC);
    }

    static BigDecimal exactClash(int n, int bits) {
        BigDecimal m = new BigDecimal(BigInteger.ONE.shiftLeft(bits)), none = BigDecimal.ONE;
        for (int i = 0; i < n; i++) none = none.multiply(BigDecimal.ONE.subtract(BigDecimal.valueOf(i).divide(m, MC), MC), MC);
        return BigDecimal.ONE.subtract(none, MC);
    }

    static void partOdds() {
        int[][] cases = {{100, 32}, {1_000, 40}, {10_000, 64}};
        long bad = 0;
        for (int[] cs : cases) {
            BigDecimal s = bound(BigInteger.valueOf(cs[0]), cs[1]), exact = exactClash(cs[0], cs[1]);
            BigDecimal lower = s.subtract(s.multiply(s, MC).divide(BigDecimal.valueOf(2), MC), MC);
            if (exact.compareTo(s) > 0 || exact.compareTo(lower) < 0) bad++;
        }
        BigDecimal pct = bound(BigInteger.TEN.pow(12), 256).multiply(BigDecimal.valueOf(100), MC);
        need(bad == 0 && pct.compareTo(new BigDecimal("4.3E-52")) >= 0 && pct.compareTo(new BigDecimal("4.4E-52")) < 0, "9 small cases outside the bounds " + bad + ", percent for 10^12 chunks " + pct.round(new MathContext(6)));
        note("odds: for 10^12 chunks and 256 bits the chance of any clash is at most " + pct.round(new MathContext(4)).toString() + " percent");
    }

    static void partBackups() {
        seed(555_001L);
        byte[][] chunk = new byte[1_000][];
        for (int i = 0; i < 1_000; i++) chunk[i] = randomBytes(16);
        Store s = new Store(GOOD);
        List<String> last = null;
        byte[] lastFile = null;
        for (int night = 0; night < 1_000; night++) {
            if (night > 0) for (int i = 0; i < 20; i++) chunk[((night - 1) * 20 + i) % 1_000] = randomBytes(16);
            lastFile = join(chunk);
            last = s.put(lastFile, fixed(16));
        }
        long hundredths = s.chunks.size() * 100L / 1_000;
        need(s.chunks.size() == 20_980 && s.logicalBytes == 16_000_000L && s.storedBytes == 335_680L && hundredths == 2_098L && s.chunkRefs == 1_000_000L && rebuilds(s, last, lastFile),
                "10 distinct chunks " + s.chunks.size() + ", logical " + s.logicalBytes + ", stored " + s.storedBytes + ", references " + s.chunkRefs);
        note("backups: 1,000 nights of 1,000 chunks hold " + c(s.chunks.size()) + " distinct chunks, " + hundredths / 100 + "." + String.format(Locale.ROOT, "%02d", hundredths % 100) + " backups' worth");
    }

    static void partIndex() {
        long entryBytes = SHA.getDigestLength() + 8;
        long entries = 64_000_000_000L / entryBytes;
        long cover8k = entries * 8_000L, cover4k = entries * 4_000L;
        need(entryBytes == 40 && entries == 1_600_000_000L && cover8k == 12_800_000_000_000L && cover4k == 6_400_000_000_000L, "11 entry " + entryBytes + ", entries " + entries + ", cover 8 KB " + cover8k + ", cover 4 KB " + cover4k);
    }

    public static void main(String[] args) {
        partCorpus();
        partSavings();
        partDelete();
        partEdges();
        partWeak();
        partOdds();
        partBackups();
        partIndex();
        System.out.println("OK B-content-dedup checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
