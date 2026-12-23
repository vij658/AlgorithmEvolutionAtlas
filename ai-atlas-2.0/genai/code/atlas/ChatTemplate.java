// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** A conversation as one list of ids: role mark, text, end mark, for every turn. */
public class ChatTemplate {
    public static final int SYSTEM = 0;
    public static final int USER = 1;
    public static final int ASSISTANT = 2;

    /** The three role ids follow the end mark, so no text can produce them. */
    public static int role(List<int[]> merges, int role) {
        return SpecialTokens.end(merges) + 1 + role;
    }

    /** openAnswer adds the assistant mark at the end, so that the model writes the next turn. */
    public static List<Integer> chatTemplate(List<int[]> merges, int[] roles, String[] texts, boolean openAnswer) {
        if (roles.length != texts.length) {
            throw new IllegalArgumentException("need one role per text");
        }
        List<Integer> ids = new ArrayList<>();
        for (int t = 0; t < roles.length; t++) {
            ids.add(role(merges, roles[t]));
            ids.addAll(SubwordEncoding.subwordEncoding(merges, texts[t]));
            ids.add(SpecialTokens.end(merges));
        }
        if (openAnswer) {
            ids.add(role(merges, ASSISTANT));
        }
        return ids;
    }
}
