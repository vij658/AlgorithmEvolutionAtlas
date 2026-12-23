<!-- V1 · 2026-12-23 15:45 CST -->
# B-structured-output · Answers a program can read

Layer 7 · level 11 · keep or derive: KEEP

## The pressure

The answer is now read by code. `Sure! {"city":"Pune","days":3}` is fine for a person and fails at the first character for a parser. `"days":"3"` parses and then breaks the arithmetic.

## The block

**Picture.** A form, not a letter. The program hands over the boxes and their types, reads what comes back box by box, and returns the form if a box is wrong, a few times at most.

**Rule.** `repeat ≤ tries: s = write(prompt); r = parse(s); if r has exactly the fields of schema, each of its type: return r` and otherwise fail loudly. A schema here is a list of (name, text or integer).

**Cost.** Up to tries whole answers. Parsing and checking are linear in the length of s.

**Breaks when.** the writer adds a space, a greeting or a fence, which this strict reader refuses; or a record passes the check with a wrong value, since a shape says nothing about truth.

**Unlocks.** B-tool-call.

## Logic, Fact and Story

**Logic** Two tools, one job. B-constrained-decoding stops a bad token from being drawn; the check here looks at the finished text and works with any writer, including one you cannot steer. A run cut off by the length limit fails the parse, so keep the check even when decoding is constrained. If each try passed with chance p, independently, all tries fail with chance (1 − p)^tries. Tries are not independent when the prompt itself causes the error, so do not count on that figure.

**Fact** F-S2-010: Willard and Louf handled guided generation as movement through a finite-state machine made from a regular expression or a grammar, as of 2026-12-23.

**Story** [label: documented] Their 2023 paper added an index over the vocabulary so that the check stays cheap at each step [src: src-willard-2023].

## In numbers

Three scripted answers meet the schema city: text, days: integer. The greeting is refused at position 0, the quoted 3 is refused for its type, and the third is accepted. With independent tries that each pass with p = 0.9, three tries succeed with chance 1 − 0.1³ = 0.999 (drill DR-L7a-001).

## In code

Uses: `Prompting`, `SubwordEncoding`

```java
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
```

## On the shelf

No NumPy or PyTorch name; in Python the standard `json.loads` parses, and a schema check is still yours to write. On AWS: structured outputs in Amazon Bedrock.

## Referee

none: cited
