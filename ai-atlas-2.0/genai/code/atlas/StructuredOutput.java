// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/** A flat record such as {"city":"Pune","days":3}: read it strictly, check it, ask again if it fails. */
public class StructuredOutput {
    /** Reads one object of texts and whole numbers. Anything before, after or malformed is refused. */
    public static Map<String, Object> parse(String s) {
        Map<String, Object> out = new LinkedHashMap<>();
        int i = expect(s, 0, '{');
        while (i >= s.length() || s.charAt(i) != '}') {
            if (!out.isEmpty()) {
                i = expect(s, i, ',');
            }
            StringBuilder name = new StringBuilder();
            i = expect(s, text(s, i, name), ':');
            Object value;
            if (i < s.length() && s.charAt(i) == '"') {
                StringBuilder v = new StringBuilder();
                i = text(s, i, v);
                value = v.toString();
            } else {
                int from = i;
                while (i < s.length() && "-0123456789".indexOf(s.charAt(i)) >= 0) {
                    i++;
                }
                value = Long.valueOf(s.substring(from, i));
            }
            if (out.put(name.toString(), value) != null) {
                throw new IllegalArgumentException("field twice: " + name);
            }
        }
        if (i != s.length() - 1) {
            throw new IllegalArgumentException("something follows the object");
        }
        return out;
    }

    private static int expect(String s, int i, char c) {
        if (i >= s.length() || s.charAt(i) != c) {
            throw new IllegalArgumentException("expected " + c + " at " + i);
        }
        return i + 1;
    }

    /** A quoted text from position i; a backslash keeps the next quote or backslash, and n means a new line. */
    private static int text(String s, int i, StringBuilder out) {
        i = expect(s, i, '"');
        while (i < s.length() && s.charAt(i) != '"') {
            char c = s.charAt(i++);
            if (c == '\\') {
                if (i >= s.length() || "\"\\n".indexOf(s.charAt(i)) < 0) {
                    throw new IllegalArgumentException("unknown escape at " + i);
                }
                c = s.charAt(i++);
                c = c == 'n' ? '\n' : c;
            }
            out.append(c);
        }
        return expect(s, i, '"');
    }

    /** One spelling for one record: names in order, texts escaped. */
    public static String write(Map<String, Object> record) {
        StringBuilder out = new StringBuilder("{");
        for (Map.Entry<String, Object> e : new TreeMap<>(record).entrySet()) {
            out.append(out.length() > 1 ? "," : "").append(quote(e.getKey())).append(':');
            Object v = e.getValue();
            out.append(v instanceof String ? quote((String) v) : String.valueOf(v));
        }
        return out.append('}').toString();
    }

    private static String quote(String s) {
        return '"' + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + '"';
    }

    /** schema rows are {name, "text" or "integer"}: every field present, none extra, each of its type. */
    public static void check(Map<String, Object> record, String[][] schema) {
        if (record.size() != schema.length) {
            throw new IllegalArgumentException("need exactly " + schema.length + " fields");
        }
        for (String[] field : schema) {
            Object v = record.get(field[0]);
            if (!(field[1].equals("integer") ? v instanceof Long : v instanceof String)) {
                throw new IllegalArgumentException(field[0] + " must be " + field[1]);
            }
        }
    }

    /** Writes an answer, reads and checks it, and tries again up to tries times before giving up. */
    public static Map<String, Object> structuredOutput(List<int[]> merges, List<Integer> prompt,
            Function<List<Integer>, double[]> next, double temperature, DoubleSupplier uniform, int limit,
            String[][] schema, int tries) {
        String why = "no try was allowed";
        for (int i = 0; i < tries; i++) {
            List<Integer> ids = Prompting.prompting(merges, prompt, next, temperature, uniform, limit);
            try {
                Map<String, Object> record = parse(SubwordEncoding.decode(merges, ids));
                check(record, schema);
                return record;
            } catch (IllegalArgumentException e) {
                why = e.getMessage();
            }
        }
        throw new IllegalStateException("no valid record: " + why);
    }
}
