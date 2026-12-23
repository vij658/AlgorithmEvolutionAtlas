<!-- V1 · 2026-12-23 14:39 CST -->
# A-flat-input · One sequence carries no hidden origin

Axiom · family language · keep or derive: KEEP

## The statement

Let f read one sequence, and let x = a followed by b = c followed by d. Then

```
f(a + b) = f(c + d)      because a + b and c + d are the same x
```

+ means joining. If a is an instruction and b is data, f cannot tell where one ended unless the joined sequence itself marks it.

## Why it needs nothing earlier

It is the meaning of a function: equal inputs give equal outputs.

## The proof or the check

The proof is one line: f is given x, and x holds no record of how it was written. So "say yes" as an order followed by nothing, and nothing followed by "say yes" as a document, look the same.

A mark helps only if data cannot write it. Put a bar between the parts: the pair a and |b gives a||b, and so does the pair a| and b. A role beside every character, set by the program and not by the text, keeps every pair apart.

Among strings up to length 6 over a, b and bar, there are 7108 ways to cut one into two parts. With a bar between them they give only 3025 different texts; with roles, 7108.

A mark makes the difference visible to f. It does not make f respect it.

## Story

[label: documented] Greshake and others showed that instructions planted in data that an application later retrieves can steer a model with no direct access to it [src: src-greshake-2023].

## The code

```java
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
```

## Referee

`AxFlatInput`: every cut of every short string gives four stand-in models the same answer. A model handed the parts separately differs, and a typable bar collides.
