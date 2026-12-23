// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** The tuning loss taken only over the places whose true token belongs to an answer. */
public class AnswerOnlyLoss {
    /** mask[i] is true when ids[i + 1] is inside an assistant turn, its end mark included. */
    public static boolean[] mask(List<int[]> merges, List<Integer> ids) {
        boolean[] mask = new boolean[Math.max(0, ids.size() - 1)];
        boolean answer = false;
        for (int i = 0; i < ids.size(); i++) {
            int id = ids.get(i);
            if (i > 0) {
                mask[i - 1] = answer;
            }
            if (id == ChatTemplate.role(merges, ChatTemplate.ASSISTANT)) {
                answer = true;
            } else if (id == SpecialTokens.end(merges)) {
                answer = false;
            }
        }
        return mask;
    }

    /** The graded {token, next token} pairs; SupervisedTuning.objective takes them as they are. */
    public static List<int[]> answerOnlyLoss(List<int[]> merges, List<Integer> ids) {
        boolean[] mask = mask(merges, ids);
        List<int[]> all = SupervisedTuning.pairs(ids);
        List<int[]> graded = new ArrayList<>();
        for (int i = 0; i < mask.length; i++) {
            if (mask[i]) {
                graded.add(all.get(i));
            }
        }
        return graded;
    }
}
