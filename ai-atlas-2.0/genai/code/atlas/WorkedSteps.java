// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.List;

/** A training example whose answer writes the steps first and the result last. */
public class WorkedSteps {
    public static final String MARK = "Answer: ";

    /** The question, then one assistant turn holding every step and then the marked result. */
    public static List<Integer> workedSteps(List<int[]> merges, String question, String[] steps, String result) {
        String text = "";
        for (String step : steps) {
            text += step + "\n";
        }
        return ChatTemplate.chatTemplate(merges, new int[] {ChatTemplate.USER, ChatTemplate.ASSISTANT},
                new String[] {question, text + MARK + result}, false);
    }

    /** One pass of the model writes one token, so this is the number of passes the answer takes. */
    public static int passes(List<int[]> merges, List<Integer> ids) {
        return SupervisedTuning.pairs(ids).size()
                - ids.indexOf(ChatTemplate.role(merges, ChatTemplate.ASSISTANT));
    }

    /** The result of a written answer: what follows the last mark, or null if there is none. */
    public static String result(String answer) {
        int at = answer.lastIndexOf(MARK);
        return at < 0 ? null : answer.substring(at + MARK.length()).trim();
    }
}
