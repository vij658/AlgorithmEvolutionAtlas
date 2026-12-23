// V1 · 2026-12-23 15:45 CST
import atlas.AnswerOnlyLoss;
import atlas.ChatTemplate;
import atlas.SupervisedTuning;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: ids and grade flags written together turn by turn (a flag is set for assistant text and its
// end mark only); the loss as sum of flag * -ln p over sum of flags, from its own softmax.
// 1. Seeded conversations: the same ids, mask and graded pairs.
// 2. Seeded scores: the loss over the graded pairs equals the masked sum within 1e-10.
// 3. No graded place gives no number. Broken mask without the end mark never pushes toward it;
//    broken mask over all places also grades the user's words.
// 4. The page numbers: 8 ids, 7 pairs, 2 graded ('4' and its end mark).
public class BkAnswerOnlyLoss {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-answer-only-loss " + what);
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
        for (int trial = 0; trial < 500; trial++) {
            List<int[]> merges = someMerges().subList(0, r.nextInt(5));
            int end = 256 + merges.size();
            int v = end + 4;
            int n = 1 + r.nextInt(5);
            int[] roles = new int[n];
            String[] texts = new String[n];
            List<Integer> ids = new ArrayList<>();
            List<Boolean> flag = new ArrayList<>();
            for (int t = 0; t < n; t++) {
                roles[t] = r.nextInt(3);
                texts[t] = word(r, "low er", 6);
                ids.add(end + 1 + roles[t]);
                flag.add(false);
                for (int id : encode(merges, texts[t])) {
                    ids.add(id);
                    flag.add(roles[t] == 2);
                }
                ids.add(end);
                flag.add(roles[t] == 2);
            }
            check(ChatTemplate.chatTemplate(merges, roles, texts, false).equals(ids), "ids");
            boolean[] mask = AnswerOnlyLoss.mask(merges, ids);
            check(mask.length == ids.size() - 1, "mask length");
            List<int[]> graded = AnswerOnlyLoss.answerOnlyLoss(merges, ids);
            int count = 0;
            for (int i = 1; i < ids.size(); i++) {
                check(mask[i - 1] == flag.get(i), "mask at " + i);
                if (flag.get(i)) {
                    check(graded.get(count)[0] == ids.get(i - 1) && graded.get(count)[1] == ids.get(i), "pair");
                    count++;
                }
            }
            check(graded.size() == count, "graded count");
            if (trial % 10 == 0) {
                double[] w = new double[v * v];
                for (int i = 0; i < w.length; i++) {
                    w[i] = r.nextDouble();
                }
                double sum = 0;
                for (int i = 1; i < ids.size(); i++) {
                    if (flag.get(i)) {
                        double z = 0;
                        for (int b = 0; b < v; b++) {
                            z += Math.exp(w[ids.get(i - 1) * v + b]);
                        }
                        sum -= Math.log(Math.exp(w[ids.get(i - 1) * v + ids.get(i)]) / z);
                    }
                }
                double got = SupervisedTuning.objective(graded, v).lossAndGradient(w, new double[w.length]);
                check(count == 0 ? Double.isNaN(got) : Math.abs(got - sum / count) < 1e-10, "loss " + got);
            }
        }
        List<int[]> none = new ArrayList<>();
        List<Integer> ids = ChatTemplate.chatTemplate(none, new int[] {1, 2}, new String[] {"2+2", "4"}, false);
        List<int[]> graded = AnswerOnlyLoss.answerOnlyLoss(none, ids);
        check(ids.size() == 8 && SupervisedTuning.pairs(ids).size() == 7, "8 ids, 7 pairs");
        check(graded.size() == 2 && graded.get(0)[1] == '4' && graded.get(1)[1] == 256 && graded.get(1)[0] == '4', "2 graded");
        int v = 260;
        double[] right = new double[v * v];
        SupervisedTuning.objective(graded, v).lossAndGradient(new double[v * v], right);
        double[] noEnd = new double[v * v];
        SupervisedTuning.objective(graded.subList(0, 1), v).lossAndGradient(new double[v * v], noEnd);
        check(right['4' * v + 256] < 0, "end mark is pushed up");
        check(noEnd['4' * v + 256] == 0, "without the end mark it is never pushed");
        double[] all = new double[v * v];
        SupervisedTuning.objective(SupervisedTuning.pairs(ids), v).lossAndGradient(new double[v * v], all);
        check(all['2' * v + '+'] < 0 && right['2' * v + '+'] == 0, "user words graded only by the broken mask");
        List<Integer> user = ChatTemplate.chatTemplate(none, new int[] {1}, new String[] {"2+2"}, false);
        double empty = SupervisedTuning.objective(AnswerOnlyLoss.answerOnlyLoss(none, user), v)
                .lossAndGradient(new double[v * v], new double[v * v]);
        check(Double.isNaN(empty), "no graded place");
        System.out.println("OK B-answer-only-loss checks=" + checks);
        if (args.length > 0) {
            System.out.println("ids " + ids + " graded " + graded.size());
        }
    }
}
