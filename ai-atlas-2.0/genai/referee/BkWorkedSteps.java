// V1 · 2026-12-23 15:45 CST
import atlas.WorkedSteps;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: the example written by hand as marks and ids of a second encoder; a writing loop that
// counts one pass per token; the result found by scanning from the end for the mark.
// 1. Seeded questions, steps and results: the same ids and the same pass count.
// 2. The result is what follows the last mark, trimmed; no mark gives none; reading after the
//    first mark differs when a step holds the mark.
// 3. The page numbers: 4 passes bare, 41 with the three lines.
// Left out: whether steps raise accuracy, and whether they are right, is measured, not computed.
public class BkWorkedSteps {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-worked-steps " + what);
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

    static int passes(List<int[]> merges, String question, String answer, List<Integer> want) {
        int end = 256 + merges.size();
        want.add(end + 2);
        want.addAll(encode(merges, question));
        want.add(end);
        want.add(end + 3);
        List<Integer> todo = new ArrayList<>(encode(merges, answer));
        todo.add(end);
        int passes = 0;
        for (int id : todo) {
            want.add(id);
            passes++;
        }
        return passes;
    }

    static String after(String s) {
        for (int at = s.length() - 8; at >= 0; at--) {
            if (s.startsWith("Answer: ", at)) {
                return s.substring(at + 8).trim();
            }
        }
        return null;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 3000; trial++) {
            List<int[]> merges = someMerges().subList(0, r.nextInt(5));
            String question = word(r, "low er17*=?", 12);
            String[] steps = new String[r.nextInt(4)];
            String text = "";
            for (int s = 0; s < steps.length; s++) {
                steps[s] = r.nextInt(5) == 0 ? "Answer: " + r.nextInt(9) : word(r, "low er17*=", 10);
                text += steps[s] + "\n";
            }
            String result = String.valueOf(r.nextInt(1000));
            text += "Answer: " + result;
            List<Integer> want = new ArrayList<>();
            int count = passes(merges, question, text, want);
            List<Integer> got = WorkedSteps.workedSteps(merges, question, steps, result);
            check(got.equals(want), "ids " + got);
            check(WorkedSteps.passes(merges, got) == count, "passes " + count);
            check(result.equals(WorkedSteps.result(text)), "result of " + text);
            String loose = word(r, "Answer: 12\n", 30);
            String found = WorkedSteps.result(loose);
            check(after(loose) == null ? found == null : after(loose).equals(found), "scan of " + loose);
        }
        check(WorkedSteps.result("17*24 is 408") == null, "no mark, no result");
        String twice = "Answer: 5\nno, again\nAnswer: 408";
        check("408".equals(WorkedSteps.result(twice)), "last mark");
        check(!twice.substring(twice.indexOf("Answer: ") + 8).trim().equals("408"), "first mark differs");
        List<int[]> none = new ArrayList<>();
        List<Integer> bare = new ArrayList<>();
        check(passes(none, "17*24?", "408", bare) == 4 && WorkedSteps.passes(none, bare) == 4, "4 passes");
        String[] steps = {"17*20=340", "17*4=68", "340+68=408"};
        int long_ = WorkedSteps.passes(none, WorkedSteps.workedSteps(none, "17*24?", steps, "408"));
        check(long_ == 41, "41 passes " + long_);
        check(17 * 20 == 340 && 17 * 4 == 68 && 340 + 68 == 17 * 24, "the sums");
        System.out.println("OK B-worked-steps checks=" + checks);
        if (args.length > 0) {
            System.out.println("passes " + long_);
        }
    }
}
