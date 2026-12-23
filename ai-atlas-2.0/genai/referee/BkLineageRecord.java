// V1 · 2026-12-23 16:29 CST
import atlas.EvaluationSet;
import atlas.LineageRecord;
import atlas.RunCheckpointing;
import atlas.TrainingStep;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Model: SHA-256 written out by hand from its definition (padding, the 64 rounds, the eight words), so
// the library digest is judged by a second program; every field and the release are rebuilt with it.
// 1. hash equals the hand SHA-256 on "abc", on the empty input and on 2000 seeded inputs of 0 to 300 bytes
//    (lengths across the 55, 56 and 64 byte padding edges); 64 hex digits, 256 bits.
// 2. Each field and the release equal the hand rebuild; with no run the weights read "not held".
// 3. Changing one input changes exactly that field and the release; the same inputs give the same record.
// 4. Lengths before values: cases ("ab","c") and ("a","bc") get different fingerprints, while joining them
//    without lengths would make the two equal.
// 5. Page numbers: one mark added to a prompt changes 2 fields; 77163 random 32-bit fingerprints share one
//    with chance 0.5 to three places.
public class BkLineageRecord {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-lineage-record " + what);
            System.exit(1);
        }
        checks++;
    }

    static final int[] K = new int[64];

    static {
        // The first 32 bits of the fractional parts of the cube roots of the first 64 primes.
        int found = 0;
        for (int c = 2; found < 64; c++) {
            boolean prime = true;
            for (int d = 2; d * d <= c; d++) {
                prime &= c % d != 0;
            }
            if (prime) {
                K[found++] = frac(Math.cbrt(c), 3, c);
            }
        }
    }

    /** First 32 bits of the fraction of the root, corrected with integer arithmetic (root^power vs c). */
    static int frac(double root, int power, long c) {
        java.math.BigInteger scale = java.math.BigInteger.ONE.shiftLeft(32);
        long guess = (long) Math.floor(root * 4294967296.0);
        // Correct the floor of root * 2^32 so that guess^power <= c * 2^(32 power) < (guess+1)^power.
        java.math.BigInteger target = java.math.BigInteger.valueOf(c).multiply(scale.pow(power));
        while (java.math.BigInteger.valueOf(guess).pow(power).compareTo(target) > 0) {
            guess--;
        }
        while (java.math.BigInteger.valueOf(guess + 1).pow(power).compareTo(target) <= 0) {
            guess++;
        }
        return (int) guess;
    }

    static int[] start() {
        int[] h = new int[8];
        int found = 0;
        for (int c = 2; found < 8; c++) {
            boolean prime = true;
            for (int d = 2; d * d <= c; d++) {
                prime &= c % d != 0;
            }
            if (prime) {
                h[found++] = frac(Math.sqrt(c), 2, c);
            }
        }
        return h;
    }

    static String sha(byte[] msg) {
        int padded = ((msg.length + 9 + 63) / 64) * 64;
        byte[] m = Arrays.copyOf(msg, padded);
        m[msg.length] = (byte) 0x80;
        long bits = (long) msg.length * 8;
        for (int i = 0; i < 8; i++) {
            m[padded - 1 - i] = (byte) (bits >>> (8 * i));
        }
        int[] h = start();
        int[] w = new int[64];
        for (int block = 0; block < padded; block += 64) {
            for (int t = 0; t < 16; t++) {
                int at = block + 4 * t;
                w[t] = (m[at] & 0xff) << 24 | (m[at + 1] & 0xff) << 16 | (m[at + 2] & 0xff) << 8 | (m[at + 3] & 0xff);
            }
            for (int t = 16; t < 64; t++) {
                int s0 = Integer.rotateRight(w[t - 15], 7) ^ Integer.rotateRight(w[t - 15], 18) ^ (w[t - 15] >>> 3);
                int s1 = Integer.rotateRight(w[t - 2], 17) ^ Integer.rotateRight(w[t - 2], 19) ^ (w[t - 2] >>> 10);
                w[t] = w[t - 16] + s0 + w[t - 7] + s1;
            }
            int a = h[0], b = h[1], c = h[2], d = h[3], e = h[4], f = h[5], g = h[6], hh = h[7];
            for (int t = 0; t < 64; t++) {
                int big1 = Integer.rotateRight(e, 6) ^ Integer.rotateRight(e, 11) ^ Integer.rotateRight(e, 25);
                int choose = (e & f) ^ (~e & g);
                int t1 = hh + big1 + choose + K[t] + w[t];
                int big0 = Integer.rotateRight(a, 2) ^ Integer.rotateRight(a, 13) ^ Integer.rotateRight(a, 22);
                int major = (a & b) ^ (a & c) ^ (b & c);
                int t2 = big0 + major;
                hh = g;
                g = f;
                f = e;
                e = d + t1;
                d = c;
                c = b;
                b = a;
                a = t1 + t2;
            }
            h[0] += a;
            h[1] += b;
            h[2] += c;
            h[3] += d;
            h[4] += e;
            h[5] += f;
            h[6] += g;
            h[7] += hh;
        }
        StringBuilder out = new StringBuilder();
        for (int x : h) {
            out.append(String.format("%08x", x));
        }
        return out.toString();
    }

    static byte[] utf8(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    static String cases(String[][] c) {
        StringBuilder b = new StringBuilder();
        for (String[] x : c) {
            b.append(x[0].length()).append(':').append(x[0]).append(x[1].length()).append(':').append(x[1]);
        }
        return b.toString();
    }

    static RunCheckpointing.Run run(Random r) {
        RunCheckpointing.Run run = new RunCheckpointing.Run();
        int size = 1 + r.nextInt(4);
        run.weights = new double[size];
        run.state = new TrainingStep.State(size);
        for (int i = 0; i < size; i++) {
            run.weights[i] = r.nextGaussian();
            run.state.m[i] = r.nextGaussian();
            run.state.v[i] = r.nextDouble();
        }
        run.state.steps = r.nextInt(100);
        run.epoch = r.nextInt(5);
        run.position = r.nextInt(1000);
        run.seed = r.nextLong();
        return run;
    }

    static final String[] FIELDS = {"model", "weights", "data", "prompt", "cases"};

    public static void main(String[] args) {
        check(sha(utf8("abc")).equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), "hand sha abc");
        check(LineageRecord.hash(utf8("abc")).equals(sha(utf8("abc"))), "abc");
        check(LineageRecord.hash(new byte[0]).equals(sha(new byte[0])), "empty");
        Random r = new Random(12345L);
        for (int t = 0; t < 2000; t++) {
            byte[] b = new byte[t < 300 ? t : r.nextInt(301)];
            r.nextBytes(b);
            String got = LineageRecord.hash(b);
            check(got.equals(sha(b)) && got.length() == 64, "hash equals hand sha");
        }

        for (int t = 0; t < 300; t++) {
            RunCheckpointing.Run run = t % 5 == 0 ? null : run(r);
            String[][] cs = {{"q" + r.nextInt(50), "a" + r.nextInt(9)}, {"w" + r.nextInt(50), "b"}};
            EvaluationSet set = EvaluationSet.evaluationSet(cs, Collections.emptySet());
            String model = "model-" + r.nextInt(7), data = "rows " + r.nextInt(1000), prompt = "Be brief " + t;
            Map<String, String> rec = LineageRecord.lineageRecord(model, run, data, prompt, set);
            check(rec.get("model").equals(model), "model as written");
            check(rec.get("weights").equals(run == null ? "not held" : sha(RunCheckpointing.runCheckpointing(run))),
                    "weights");
            check(rec.get("data").equals(sha(utf8(data))) && rec.get("prompt").equals(sha(utf8(prompt)))
                    && rec.get("cases").equals(sha(utf8(cases(cs)))), "data, prompt, cases");
            StringBuilder all = new StringBuilder();
            for (String f : FIELDS) {
                all.append(rec.get(f).length()).append(':').append(rec.get(f));
            }
            check(rec.get("release").equals(sha(utf8(all.toString()))), "release");
            check(LineageRecord.lineageRecord(model, run, data, prompt, set).equals(rec), "same inputs, same record");
            check(LineageRecord.changed(rec, LineageRecord.lineageRecord(model, run, data, prompt + ".", set))
                    .equals(List.of("prompt", "release")), "prompt changes two fields");
            check(LineageRecord.changed(rec, LineageRecord.lineageRecord(model, run, data + " ", prompt, set))
                    .equals(List.of("data", "release")), "data changes two fields");
            check(LineageRecord.changed(rec, LineageRecord.lineageRecord(model + "x", run, data, prompt, set))
                    .equals(List.of("model", "release")), "model changes two fields");
            String[][] other = {{cs[0][0], cs[0][1] + "!"}, cs[1]};
            check(LineageRecord.changed(rec, LineageRecord.lineageRecord(model, run, data, prompt,
                    EvaluationSet.evaluationSet(other, Collections.emptySet()))).equals(List.of("cases", "release")),
                    "cases change two fields");
            if (run != null) {
                run.seed++;
                check(LineageRecord.changed(rec, LineageRecord.lineageRecord(model, run, data, prompt, set))
                        .equals(List.of("weights", "release")), "weights change two fields");
            }
        }

        String[][] one = {{"ab", "c"}}, two = {{"a", "bc"}};
        String f1 = LineageRecord.lineageRecord("m", null, "", "", EvaluationSet.evaluationSet(one, new HashSet<>()))
                .get("cases");
        String f2 = LineageRecord.lineageRecord("m", null, "", "", EvaluationSet.evaluationSet(two, new HashSet<>()))
                .get("cases");
        check(!f1.equals(f2), "lengths keep lists apart");
        check(sha(utf8("ab" + "c")).equals(sha(utf8("a" + "bc"))), "without lengths they join");

        double none = 1;
        int releases = 77163;
        for (int i = 0; i < releases; i++) {
            none *= 1 - i / 4294967296.0;
        }
        double shared = 1 - none;
        check(Math.round(shared * 1000) == 500, "77163 releases share a 32-bit fingerprint with chance 0.5");
        System.out.println("OK B-lineage-record checks=" + checks);
        if (args.length > 0) {
            System.out.println(shared);
        }
    }
}
