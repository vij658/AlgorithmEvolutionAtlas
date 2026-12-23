// V1 · 2026-12-23 16:34 CST
import atlas.PersonalDataHandling;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

// Model: made-up records built from pieces whose kind is known (words, short numbers, mail addresses,
// long numbers), joined with ", " so that no two pieces run together; the expected output is the same
// pieces with each mail and long number swapped for its mark. The keyed tag is rebuilt from its
// definition with a plain SHA-256 digest; visibility is a hand test of shared readers.
// 1. redact equals the hand result on 5000 seeded records; names, streets and short numbers stay.
// 2. A digit run is cut from 7 digits on and kept up to 6, with spaces or dashes between digits.
// 3. pseudonym equals H((K xor opad) || H((K xor ipad) || m)), first 8 bytes; same key and value give the
//    same tag, another key another; with the key, a guess can be tested (Logic).
// 4. personalDataHandling shows exactly the records that share a reader with the asker, in order, each
//    redacted; a record with no shared reader never shows.
// 5. Page numbers: the made-up line keeps its name and street and loses mail and phone; a 0.98 detector
//    leaves 200 of 10000, and a seeded detector lands within six standard deviations of it.
public class BkPersonalDataHandling {
    static int checks = 0;
    // The at sign is built from its code so that no address stands in this public file.
    static final String AT = String.valueOf((char) 64);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-personal-data-handling " + what);
            System.exit(1);
        }
        checks++;
    }

    static final String[] WORDS = {"Sam", "Doe", "Elm", "Street", "called", "about", "the", "pump", "invoice"};

    static String digits(Random r, int n, boolean seps) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0 && seps && r.nextInt(3) == 0) {
                b.append(r.nextBoolean() ? ' ' : '-');
            }
            b.append((char) ('0' + r.nextInt(10)));
        }
        return b.toString();
    }

    static String hex(byte[] b, int n) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            out.append(String.format("%02x", b[i] & 0xff));
        }
        return out.toString();
    }

    static String hmac(byte[] key, String value) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] k = key.length > 64 ? sha.digest(key) : key;
        byte[] block = Arrays.copyOf(k, 64);
        byte[] in = new byte[64], out = new byte[64];
        for (int i = 0; i < 64; i++) {
            in[i] = (byte) (block[i] ^ 0x36);
            out[i] = (byte) (block[i] ^ 0x5c);
        }
        sha.reset();
        sha.update(in);
        byte[] inner = sha.digest(value.getBytes(StandardCharsets.UTF_8));
        sha.reset();
        sha.update(out);
        return hex(sha.digest(inner), 8);
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        Random r = new Random(12345L);
        for (int t = 0; t < 5000; t++) {
            List<String> in = new ArrayList<>(), want = new ArrayList<>();
            for (int i = 0, n = 1 + r.nextInt(6); i < n; i++) {
                switch (r.nextInt(4)) {
                    case 0: {
                        String w = WORDS[r.nextInt(WORDS.length)] + " " + WORDS[r.nextInt(WORDS.length)];
                        in.add(w);
                        want.add(w);
                        break;
                    }
                    case 1: {
                        String s = digits(r, 1 + r.nextInt(6), false) + " " + WORDS[r.nextInt(WORDS.length)];
                        in.add(s);
                        want.add(s);
                        break;
                    }
                    case 2: {
                        String m = "user" + r.nextInt(100) + (r.nextBoolean() ? ".x" : "") + AT + "example"
                                + (r.nextBoolean() ? ".org" : ".co.uk");
                        in.add(m);
                        want.add("[mail]");
                        break;
                    }
                    default: {
                        in.add(digits(r, 7 + r.nextInt(8), true));
                        want.add("[number]");
                    }
                }
            }
            check(PersonalDataHandling.redact(String.join(", ", in)).equals(String.join(", ", want)),
                    "redact equals hand result");
        }
        for (int n = 1; n <= 14; n++) {
            for (int t = 0; t < 20; t++) {
                String d = digits(r, n, t % 2 == 1);
                String got = PersonalDataHandling.redact("tel " + d + " end");
                check(got.equals(n >= 7 ? "tel [number] end" : "tel " + d + " end"), "cut from 7 digits on");
            }
        }

        byte[] key = new byte[32], other = new byte[32];
        r.nextBytes(key);
        r.nextBytes(other);
        String[] guesses = new String[50];
        for (int i = 0; i < 50; i++) {
            guesses[i] = "person-" + i;
            String tag = PersonalDataHandling.pseudonym(key, guesses[i]);
            check(tag.equals(hmac(key, guesses[i])) && tag.length() == 16, "pseudonym equals HMAC");
            check(tag.equals(PersonalDataHandling.pseudonym(key, guesses[i])), "same key same tag");
            check(!tag.equals(PersonalDataHandling.pseudonym(other, guesses[i])), "another key another tag");
        }
        String target = PersonalDataHandling.pseudonym(key, "person-17");
        int hit = -1;
        for (int i = 0; i < 50; i++) {
            if (PersonalDataHandling.pseudonym(key, guesses[i]).equals(target)) {
                hit = i;
            }
        }
        check(hit == 17, "the key holder can test guesses");

        String[] people = {"ann", "bo", "cy", "di"};
        for (int t = 0; t < 2000; t++) {
            int n = 1 + r.nextInt(6);
            String[] records = new String[n];
            Set<String>[] readers = new Set[n];
            for (int i = 0; i < n; i++) {
                records[i] = "record " + i + " mail" + i + AT + "example.org";
                readers[i] = new HashSet<>();
                for (String p : people) {
                    if (r.nextInt(3) == 0) {
                        readers[i].add(p);
                    }
                }
            }
            Set<String> asker = new HashSet<>();
            for (String p : people) {
                if (r.nextBoolean()) {
                    asker.add(p);
                }
            }
            List<String> want = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                boolean shared = false;
                for (String p : readers[i]) {
                    shared |= asker.contains(p);
                }
                if (shared) {
                    want.add("record " + i + " [mail]");
                }
            }
            check(Arrays.asList(PersonalDataHandling.personalDataHandling(records, readers, asker)).equals(want),
                    "visible, in order, redacted");
        }

        String line = "Sam Doe, 12 Elm Street, sam" + AT + "example.org, 555 0100 2000";
        check(PersonalDataHandling.redact(line).equals("Sam Doe, 12 Elm Street, [mail], [number]"),
                "page line: name and street stay");
        double left = 10000 * (1 - 0.98);
        check(Math.round(left) == 200, "200 left");
        int missed = 0;
        Random sim = new Random(12345L);
        for (int i = 0; i < 10000; i++) {
            missed += sim.nextDouble() < 0.98 ? 0 : 1;
        }
        check(Math.abs(missed - 200) <= 6 * Math.sqrt(10000 * 0.98 * 0.02), "seeded detector near 200");
        System.out.println("OK B-personal-data-handling checks=" + checks);
        if (args.length > 0) {
            System.out.println(missed);
        }
    }
}
