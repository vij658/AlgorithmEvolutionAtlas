// V1 · 2026-12-23 14:39 CST
import atlas.FlatInput;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

// Model: every string up to length 6 over {a, b, |}, cut at every place into instruction and data.
// 1. Four different "models" answer the same for every cut of one string.
// 2. Broken variant (a model handed the two parts separately) does answer differently for two cuts.
// 3. A bar between the parts, which data can also type, still gives one text for two different cuts.
// 4. A role beside each character gives a different text for every (instruction, data) pair.
public class AxFlatInput {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-flat-input " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        List<String> texts = new ArrayList<>();
        texts.add("");
        for (int i = 0; i < texts.size(); i++) {
            if (texts.get(i).length() < 6) {
                for (char c : "ab|".toCharArray()) {
                    texts.add(texts.get(i) + c);
                }
            }
        }
        List<Function<String, Object>> models = new ArrayList<>();
        models.add(s -> s);
        models.add(s -> s.length());
        models.add(s -> s.hashCode());
        models.add(s -> s.indexOf('b'));
        Set<String> roles = new HashSet<>();
        Set<String> bars = new HashSet<>();
        int pairs = 0;
        for (String t : texts) {
            for (int cut = 0; cut <= t.length(); cut++) {
                String a = t.substring(0, cut), b = t.substring(cut);
                for (Function<String, Object> m : models) {
                    check(FlatInput.flatInput(m, a, b).equals(m.apply(t)), "cut changed the answer");
                }
                check(roles.add(FlatInput.marked(a, b)), "two pairs share a marked text");
                bars.add(barred(a, b));
                pairs++;
            }
        }
        check(!apart("a", "b").equals(apart("ab", "")), "separate parts should differ");
        check(barred("a", "|b").equals(barred("a|", "b")), "the bar can be typed by data");
        check(bars.size() < pairs, "a typed bar should cause collisions");
        System.out.println("OK A-flat-input checks=" + checks);
        if (args.length > 0) {
            System.out.println("texts " + texts.size() + " pairs " + pairs + " bar texts " + bars.size()
                    + " role texts " + roles.size());
        }
    }

    static String barred(String instruction, String data) {
        return instruction + "|" + data;
    }

    static String apart(String instruction, String data) {
        return instruction.length() + " obeyed, " + data.length() + " read";
    }
}
