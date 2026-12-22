// V1 · 2026-12-22 17:16 CST
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.util.*;

/**
 * Referee for B-encryption-keys: envelope encryption with javax.crypto. Each object has its own data key (AES-256, 32 bytes)
 * and is encrypted with AES in GCM mode; the data key is stored only wrapped (AES key wrap) by a master key that sits in a
 * key service, which records every use and can be disabled. The keys are test keys from a seeded generator and no key is
 * ever printed; a seeded generator is never fit for real keys.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Sizes. AES-256 key 32 bytes; AES key wrap (RFC 3394) is 64 bits longer than the key, so 40 bytes; the GCM ciphertext is
 *     the plaintext length plus a 16-byte tag; the IV is 12 bytes. N = 200 objects of seeded lengths 0 to 2,000 bytes: every
 *     object reads back to its own plaintext; the 200 data keys are all different and so are the 200 wrapped keys (random
 *     256-bit keys, a clash has chance under 2^-240); the plain data key occurs in no stored record (a record has at most
 *     12 + 2,016 + 40 = 2,068 bytes, so at most 2,037 places where a 32-byte key could sit, each with chance 2^-256). The key
 *     service has recorded exactly 200 wraps and 200 unwraps.
 *  b. Permissions. Of the four combinations of permission to the data and permission to use the master key, only (yes, yes) reads:
 *     10 of 40 attempts over 10 objects; the data reads recorded are 20 (the two roles with the data permission), the master
 *     key uses are 10, one for each read that got that far. A leaked role that holds both reads all 200 objects; a leaked role
 *     that holds only one reads 0 of 200.
 *  c. Rotation to a new master key: each of the 200 data keys is unwrapped by the old key service and wrapped by the new, so the
 *     bytes of key passed to the wrapper are 200 x 32 = 6,400 and no byte of an object is encrypted again; the 200 ciphertexts
 *     are byte for byte the same; all 200 read with the new key; the old master key unwraps none of the 200 new wrapped keys
 *     (an integrity failure each) and the new master key unwraps none of the 200 old ones. Per object that is 32 bytes of key,
 *     so 10,000,000 objects move 10,000,000 x 32 = 320,000,000 bytes = 320 MB (DR-164), against 10,000,000 x 1,000,000 bytes =
 *     10 TB to encrypt the objects again: a ratio of 1,000,000 / 32 = 31,250. (The wrapped form stored is 40 bytes, 400 MB.)
 *  d. A broken variant, one key for every object. A rotation must decrypt and encrypt every object again: the bytes through the
 *     cipher are exactly the sum of the plaintext lengths and all 200 ciphertexts change, so the "nothing is encrypted again"
 *     check of (c) fails for it. A leaked shared key opens 200 of 200 objects; a leaked data key of the envelope scheme opens
 *     exactly 1 of 200 (a wrong key fails the GCM tag, chance of a pass 2^-128).
 *  e. A disabled master key: all 200 reads refused, and after it is enabled again all 200 read: the data lasts as long as the
 *     key does.
 *  f. Reuse of data keys. 5,000 seeded reads over the 200 objects: with one master-key use for every read there are exactly 5,000
 *     uses; with unwrapped keys kept and reused there is exactly one use for each distinct object read.
 * Left out: the charge for each call, how a real service writes its key policy, and the availability of the key service, which
 * multiplies into the product that Q05Q06Availability checks.
 */
public class BkEncryptionKeys {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-encryption-keys " + why);
            System.exit(1);
        }
    }

    static final Random RND = new Random(20261222L);

    static byte[] randomBytes(int n) {
        byte[] b = new byte[n];
        RND.nextBytes(b);
        return b;
    }

    static SecretKey newKey() { return new SecretKeySpec(randomBytes(32), "AES"); }

    static byte[] gcm(int mode, SecretKey k, byte[] iv, byte[] data) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(mode, k, new GCMParameterSpec(128, iv));
        return c.doFinal(data);
    }

    /** A key service: one master key, wraps and unwraps data keys, records every use, can be disabled. */
    static class Kms {
        final SecretKey master;
        boolean enabled = true;
        final List<String> log = new ArrayList<>();
        long keyBytesWrapped = 0;
        Kms(SecretKey master) { this.master = master; }

        byte[] wrap(SecretKey dataKey) throws Exception {
            if (!enabled) throw new IllegalStateException("master key disabled");
            log.add("wrap");
            Cipher c = Cipher.getInstance("AESWrap");
            c.init(Cipher.WRAP_MODE, master);
            keyBytesWrapped += dataKey.getEncoded().length;
            return c.wrap(dataKey);
        }

        SecretKey unwrap(byte[] wrapped) throws Exception {
            if (!enabled) throw new IllegalStateException("master key disabled");
            log.add("unwrap");
            Cipher c = Cipher.getInstance("AESWrap");
            c.init(Cipher.UNWRAP_MODE, master);
            return (SecretKey) c.unwrap(wrapped, "AES", Cipher.SECRET_KEY);
        }
    }

    /** What is stored for one object: the wrapped data key, the IV and the ciphertext (the plain data key is kept only for the checks). */
    static class Stored {
        byte[] wrapped, iv, cipher, dataKeyForTest;
    }

    static Stored put(Kms kms, byte[] plain) throws Exception {
        SecretKey dk = newKey();
        Stored s = new Stored();
        s.iv = randomBytes(12);
        s.cipher = gcm(Cipher.ENCRYPT_MODE, dk, s.iv, plain);
        s.wrapped = kms.wrap(dk);
        s.dataKeyForTest = dk.getEncoded();
        return s;
    }

    static byte[] get(Kms kms, Stored s) throws Exception {
        return gcm(Cipher.DECRYPT_MODE, kms.unwrap(s.wrapped), s.iv, s.cipher);
    }

    static class Shared { byte[] iv, cipher; }              // the broken variant: one key for every object

    static Shared putShared(SecretKey k, byte[] plain) throws Exception {
        Shared s = new Shared();
        s.iv = randomBytes(12);
        s.cipher = gcm(Cipher.ENCRYPT_MODE, k, s.iv, plain);
        return s;
    }

    static class Role {
        final boolean data, key;
        Role(boolean data, boolean key) { this.data = data; this.key = key; }
    }

    /** Reading needs the permission to the data and the permission to use the master key; the data uses are recorded here, the key uses by the key service. */
    static byte[] read(Role role, Kms kms, Stored s, List<String> dataLog) throws Exception {
        if (!role.data) return null;
        dataLog.add("data");
        if (!role.key) return null;
        return get(kms, s);
    }

    static boolean opens(SecretKey k, byte[] iv, byte[] cipher) {
        try { gcm(Cipher.DECRYPT_MODE, k, iv, cipher); return true; } catch (Exception e) { return false; }
    }

    static boolean unwrapFails(Kms kms, byte[] blob) throws Exception {
        try {
            kms.unwrap(blob);
            return false;
        } catch (Exception e) {
            need(e instanceof InvalidKeyException, "a wrong master key should fail the unwrap integrity check, but got " + e.getClass().getSimpleName());
            return true;
        }
    }

    static boolean contains(byte[] hay, byte[] needle) {
        outer:
        for (int i = 0; i + needle.length <= hay.length; i++) {
            for (int j = 0; j < needle.length; j++) if (hay[i + j] != needle[j]) continue outer;
            return true;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        final int N = 200;
        Kms k1 = new Kms(newKey());
        byte[][] plain = new byte[N][];
        Stored[] store = new Stored[N];
        long sumLen = 0;
        for (int i = 0; i < N; i++) {
            plain[i] = randomBytes(RND.nextInt(2_001));
            sumLen += plain[i].length;
            store[i] = put(k1, plain[i]);
        }

        // a. sizes, own key for each object, the plain key never stored
        Set<String> dataKeys = new HashSet<>(), wrappedKeys = new HashSet<>();
        for (int i = 0; i < N; i++) {
            Stored s = store[i];
            need(s.wrapped.length == 40 && s.iv.length == 12 && s.cipher.length == plain[i].length + 16, "object " + i + ": sizes should be 40, 12 and length + 16");
            need(s.dataKeyForTest.length == 32, "a data key should be 32 bytes");
            need(Arrays.equals(get(k1, s), plain[i]), "object " + i + " should read back to its plaintext");
            dataKeys.add(Base64.getEncoder().encodeToString(s.dataKeyForTest));
            wrappedKeys.add(Base64.getEncoder().encodeToString(s.wrapped));
            byte[] record = new byte[s.wrapped.length + s.iv.length + s.cipher.length];
            System.arraycopy(s.wrapped, 0, record, 0, s.wrapped.length);
            System.arraycopy(s.iv, 0, record, s.wrapped.length, s.iv.length);
            System.arraycopy(s.cipher, 0, record, s.wrapped.length + s.iv.length, s.cipher.length);
            need(!contains(record, s.dataKeyForTest), "object " + i + ": the plain data key should not appear in what is stored");
        }
        need(dataKeys.size() == N && wrappedKeys.size() == N, "every object should have its own data key and its own wrapped key");
        need(k1.log.size() == 2 * N, "the key service should have recorded 200 wraps and 200 unwraps, but " + k1.log.size());
        notes.append("200 objects of " + sumLen + " bytes in all: wrapped key 40 bytes, ciphertext = length + 16, 200 different data keys, none visible in what is stored\n");

        // b. two permissions
        Role[] roles = {new Role(false, false), new Role(true, false), new Role(false, true), new Role(true, true)};
        List<String> dataLog = new ArrayList<>();
        int usesBefore = k1.log.size();
        int[] readable = new int[4];
        for (int r = 0; r < 4; r++) {
            for (int i = 0; i < 10; i++) {
                byte[] out = read(roles[r], k1, store[i], dataLog);
                if (out != null) {
                    need(Arrays.equals(out, plain[i]), "a permitted read should return the plaintext");
                    readable[r]++;
                }
            }
        }
        need(Arrays.equals(readable, new int[] {0, 0, 0, 10}), "only the role with both permissions should read, but " + Arrays.toString(readable));
        need(dataLog.size() == 20 && k1.log.size() - usesBefore == 10, "20 data reads and 10 master-key uses should be recorded, but " + dataLog.size() + " and " + (k1.log.size() - usesBefore));
        int[] leakedReads = new int[4];
        for (int r = 0; r < 4; r++) for (int i = 0; i < N; i++) if (read(roles[r], k1, store[i], new ArrayList<>()) != null) leakedReads[r]++;
        need(Arrays.equals(leakedReads, new int[] {0, 0, 0, N}), "a leaked role should read all 200 only when it holds both permissions, but " + Arrays.toString(leakedReads));
        notes.append("permissions (none, data only, key only, both) read " + Arrays.toString(readable) + " of 10; a leaked role reads " + Arrays.toString(leakedReads) + " of 200\n");

        // c. rotation: only the keys move
        Kms k2 = new Kms(newKey());
        byte[][] cipherBefore = new byte[N][], oldWrapped = new byte[N][];
        for (int i = 0; i < N; i++) {
            cipherBefore[i] = store[i].cipher.clone();
            oldWrapped[i] = store[i].wrapped.clone();
        }
        for (int i = 0; i < N; i++) store[i].wrapped = k2.wrap(k1.unwrap(store[i].wrapped));
        need(k2.keyBytesWrapped == 32L * N, "the bytes of key passed to the wrapper should be 200 x 32 = 6,400, but " + k2.keyBytesWrapped);
        for (int i = 0; i < N; i++) {
            need(Arrays.equals(store[i].cipher, cipherBefore[i]), "object " + i + ": no ciphertext byte should change when the master key changes");
            need(Arrays.equals(get(k2, store[i]), plain[i]), "object " + i + " should still read with the new master key");
            need(unwrapFails(k1, store[i].wrapped), "object " + i + ": the old master key should no longer unwrap");
            need(unwrapFails(k2, oldWrapped[i]), "object " + i + ": the new master key should not unwrap an old wrapped key");
        }
        long perObject = k2.keyBytesWrapped / N;
        need(perObject == 32, "a rotation should move 32 bytes of key per object");
        need(10_000_000L * perObject == 320_000_000L && 10_000_000L * perObject / 1_000_000L == 320, "10,000,000 objects should move 320 MB of key");
        need(10_000_000L * 1_000_000L == 10_000_000_000_000L && 1_000_000L / perObject == 31_250, "encrypting 10,000,000 objects of 1 MB again is 10 TB, 31,250 times as much");
        notes.append("rotation: " + k2.keyBytesWrapped + " key bytes moved for 200 objects, 0 object bytes; at 10,000,000 objects: 320 MB against 10 TB (31,250 times)\n");

        // d. the broken variant: one key for every object
        SecretKey shared1 = newKey(), shared2 = newKey();
        Shared[] sh = new Shared[N];
        byte[][] shBefore = new byte[N][];
        for (int i = 0; i < N; i++) {
            sh[i] = putShared(shared1, plain[i]);
            shBefore[i] = sh[i].cipher.clone();
        }
        long moved = 0;
        for (int i = 0; i < N; i++) {
            byte[] p = gcm(Cipher.DECRYPT_MODE, shared1, sh[i].iv, sh[i].cipher);
            sh[i] = putShared(shared2, p);
            moved += p.length;
        }
        int changed = 0;
        for (int i = 0; i < N; i++) if (!Arrays.equals(sh[i].cipher, shBefore[i])) changed++;
        need(moved == sumLen, "one shared key: a rotation should pass the sum of the lengths, " + sumLen + ", through the cipher, but " + moved);
        need(changed == N, "one shared key: every ciphertext should change in a rotation, but " + changed);
        int opensShared = 0, opensEnvelope = 0;
        SecretKey leakedDataKey = new SecretKeySpec(store[7].dataKeyForTest, "AES");
        for (int j = 0; j < N; j++) {
            if (opens(shared2, sh[j].iv, sh[j].cipher)) opensShared++;
            if (opens(leakedDataKey, store[j].iv, store[j].cipher)) opensEnvelope++;
        }
        need(opensShared == N, "a leaked shared key should open all 200 objects, but " + opensShared);
        need(opensEnvelope == 1, "a leaked data key should open exactly one object, but " + opensEnvelope);
        notes.append("one key for every object: a rotation passes " + moved + " bytes through the cipher and changes " + changed + " of 200 ciphertexts; a leaked key opens " + opensShared + " of 200 (envelope: " + opensEnvelope + ")\n");

        // e. a disabled master key
        k2.enabled = false;
        int refused = 0;
        for (int i = 0; i < N; i++) {
            try { get(k2, store[i]); } catch (IllegalStateException e) { refused++; }
        }
        need(refused == N, "with the master key disabled all 200 reads should be refused, but " + refused);
        k2.enabled = true;
        int back = 0;
        for (int i = 0; i < N; i++) if (Arrays.equals(get(k2, store[i]), plain[i])) back++;
        need(back == N, "with the master key enabled again all 200 should read, but " + back);
        notes.append("master key disabled: " + refused + " of 200 reads refused; enabled again: " + back + " read\n");

        // f. reusing data keys
        Random work = new Random(5L);
        int reads = 5_000;
        int[] seq = new int[reads];
        Set<Integer> distinct = new HashSet<>();
        for (int r = 0; r < reads; r++) {
            seq[r] = work.nextInt(N);
            distinct.add(seq[r]);
        }
        int u0 = k2.log.size();
        for (int r = 0; r < reads; r++) need(Arrays.equals(get(k2, store[seq[r]]), plain[seq[r]]), "a read without a cache should return the plaintext");
        need(k2.log.size() - u0 == reads, "with no cache there should be one master-key use for each of 5,000 reads");
        int u1 = k2.log.size();
        Map<Integer, SecretKey> cache = new HashMap<>();
        for (int r = 0; r < reads; r++) {
            SecretKey dk = cache.get(seq[r]);
            if (dk == null) {
                dk = k2.unwrap(store[seq[r]].wrapped);
                cache.put(seq[r], dk);
            }
            need(Arrays.equals(gcm(Cipher.DECRYPT_MODE, dk, store[seq[r]].iv, store[seq[r]].cipher), plain[seq[r]]), "a read with a cached key should return the plaintext");
        }
        need(k2.log.size() - u1 == distinct.size(), "with a cache there should be one master-key use for each distinct object, " + distinct.size() + ", but " + (k2.log.size() - u1));
        notes.append("5,000 reads: " + reads + " master-key uses without a cache, " + (k2.log.size() - u1) + " with one (" + distinct.size() + " distinct objects)\n");

        System.out.println("OK B-encryption-keys checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
