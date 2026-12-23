// V1 · 2026-12-23 14:39 CST
package atlas;

import java.util.function.Function;

/** A model reads one joined sequence: whatever is not written into it is gone. */
public class FlatInput {
    /** The model sees the joined string and nothing else. */
    public static <R> R flatInput(Function<String, R> model, String instruction, String data) {
        return model.apply(instruction + data);
    }

    /** A mark that data cannot write: a role beside every character, 'i' or 'd'. */
    public static String marked(String instruction, String data) {
        StringBuilder out = new StringBuilder();
        for (char c : instruction.toCharArray()) {
            out.append('i').append(c);
        }
        for (char c : data.toCharArray()) {
            out.append('d').append(c);
        }
        return out.toString();
    }
}
