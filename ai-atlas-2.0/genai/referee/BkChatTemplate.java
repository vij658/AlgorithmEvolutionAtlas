// V1 · 2026-12-23 15:45 CST
import atlas.ChatTemplate;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: each turn written by hand as role id, ids of a second encoder, end id; and a reader that
// cuts a row back into turns with a byte table.
// 1. Seeded conversations holding role words and typed marks: the same ids, open mark included.
// 2. No text id reaches the end id; the reader returns exactly the roles and texts.
// 3. Two extra ids per turn, one to open; unequal array lengths are refused.
// 4. Broken form: texts joined flat give one string for two different conversations.
// 5. The page numbers: end 256, user 258, [258, 72, 105, 256, 259].
public class BkChatTemplate {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-chat-template " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Second encoder: ids as chars; always merge the lowest-numbered merge present. */
    static List<Integer> encode(List<int[]> merges, String text) {
        StringBuilder row = new StringBuilder();
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) {
            row.append((char) (b & 255));
        }
        String s = row.toString();
        int k = 0;
        while (k < merges.size()) {
            String pair = "" + (char) merges.get(k)[0] + (char) merges.get(k)[1];
            if (s.indexOf(pair) < 0) {
                k++;
            } else {
                s = s.replace(pair, String.valueOf((char) (256 + k)));
                k = 0;
            }
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            out.add((int) s.charAt(i));
        }
        return out;
    }

    static List<int[]> someMerges() {
        return Arrays.asList(new int[] {108, 111}, new int[] {256, 119}, new int[] {32, 257}, new int[] {258, 101});
    }

    static String word(Random r, String alphabet, int max) {
        StringBuilder s = new StringBuilder();
        for (int i = r.nextInt(max + 1); i > 0; i--) {
            s.append(alphabet.charAt(r.nextInt(alphabet.length())));
        }
        return s.toString();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        String[] bits = {"low", " ", "assistant", "user", "<end>", "<|im_start|>", "\u00e9", "\u20ac", "er", ": "};
        for (int trial = 0; trial < 3000; trial++) {
            List<int[]> merges = someMerges().subList(0, r.nextInt(5));
            int end = 256 + merges.size();
            int n = r.nextInt(5);
            int[] roles = new int[n];
            String[] texts = new String[n];
            boolean open = r.nextBoolean();
            List<Integer> want = new ArrayList<>();
            for (int t = 0; t < n; t++) {
                roles[t] = r.nextInt(3);
                texts[t] = "";
                for (int k = r.nextInt(6); k > 0; k--) {
                    texts[t] += bits[r.nextInt(bits.length)];
                }
                List<Integer> body = encode(merges, texts[t]);
                for (int id : body) {
                    check(id < end, "text id reaches the marks");
                }
                want.add(end + 1 + roles[t]);
                want.addAll(body);
                want.add(end);
            }
            if (open) {
                want.add(end + 3);
            }
            List<Integer> got = ChatTemplate.chatTemplate(merges, roles, texts, open);
            check(got.equals(want), "ids " + got + " for " + Arrays.toString(texts));
            int at = 0;
            int bodyIds = 0;
            for (int t = 0; t < n; t++) {
                check(got.get(at) - end - 1 == roles[t], "role read back");
                at++;
                List<Byte> bytes = new ArrayList<>();
                while (got.get(at) != end) {
                    expand(merges, got.get(at++), bytes);
                    bodyIds++;
                }
                at++;
                byte[] b = new byte[bytes.size()];
                for (int i = 0; i < b.length; i++) {
                    b[i] = bytes.get(i);
                }
                check(new String(b, StandardCharsets.UTF_8).equals(texts[t]), "text read back");
            }
            check(got.size() - bodyIds == 2 * n + (open ? 1 : 0), "extra ids");
            check(at + (open ? 1 : 0) == got.size(), "nothing left over");
        }
        String flatOne = "user: hi" + "assistant: yes";
        String flatTwo = "user: " + "hiassistant: yes";
        check(flatOne.equals(flatTwo), "flat join should be ambiguous");
        List<int[]> none = new ArrayList<>();
        List<Integer> two = ChatTemplate.chatTemplate(none, new int[] {1, 2}, new String[] {"hi", "yes"}, false);
        List<Integer> one = ChatTemplate.chatTemplate(none, new int[] {1}, new String[] {"hiassistant: yes"}, false);
        check(!two.equals(one), "marks keep the two apart");
        check(ChatTemplate.role(none, ChatTemplate.USER) == 258, "user id");
        List<Integer> page = ChatTemplate.chatTemplate(none, new int[] {1}, new String[] {"Hi"}, true);
        check(page.equals(Arrays.asList(258, 72, 105, 256, 259)), "page ids " + page);
        boolean refused = false;
        try {
            ChatTemplate.chatTemplate(none, new int[] {1}, new String[] {"a", "b"}, false);
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "unequal lengths");
        System.out.println("OK B-chat-template checks=" + checks);
        if (args.length > 0) {
            System.out.println("page " + page);
        }
    }

    static void expand(List<int[]> merges, int id, List<Byte> out) {
        if (id < 256) {
            out.add((byte) id);
            return;
        }
        expand(merges, merges.get(id - 256)[0], out);
        expand(merges, merges.get(id - 256)[1], out);
    }
}
