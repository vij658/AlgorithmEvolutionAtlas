<!-- V3 · 2026-12-23 15:44 CST -->
# B-prompting · Instructions and examples in the input

Layer 4 · level 6 · keep or derive: KEEP

## The pressure

The weights are fixed and were not made for your task. The only thing left to change is what goes in, and there is a largest length.

## The block

**Picture.** A short brief on a fixed-size desk: the job, a few worked samples, then the real question. When the desk is full, samples come off first; the job and the question stay.

**Rule.** `prompt = template(instruction, example pairs, question, open answer)`; while its length is above max, drop the oldest example. Then write: `id = sample(next(ids), temperature)`, append, until the end mark or a limit.

**Cost.** Every prompt id is read again for each request, so a longer brief costs work on every call.

**Breaks when.** the instruction and the question alone exceed the window; or a plain cut keeps the newest ids and silently removes the instruction.

**Unlocks.** B-retrieval-augmented-generation, B-structured-output, B-model-judge.

## Logic, Fact and Story

**Logic** A model gives a distribution of the next token after all the ids so far (B-decoder-language-model), so changing the ids changes the distribution without changing a weight. Solved examples are turns that look as if the assistant had already answered. The window (B-context-window) forces a choice of what to lose, and the choice should be made by the program, by meaning, not by position. Temperature 0 takes the likeliest token each time (B-temperature-sampling).

**Fact** none.

**Story** [label: documented] The GPT-3 paper gave tasks and a few examples in the text alone, with no weight updates [src: src-brown-2020].

## In numbers

With no merges, the instruction `Add.`, the examples (`2+2`, `4`) and (`3+3`, `6`) and the question `5+5` make 28 ids. Each example pair costs 8, so a window of 20 forces one pair out, leaving 20 (drill DR-L4a-002). A plain cut of `Add.5+5` to 4 ids leaves only the last four bytes: the instruction is gone.

## In code

Uses: `ChatTemplate`, `ContextWindow`, `TemperatureSampling`, `SpecialTokens`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/** Builds a prompt from an instruction, solved examples and a question, then writes the answer. */
public class Prompting {
    /** Each example is {question, answer}. The oldest examples are dropped until the prompt fits in max ids. */
    public static List<Integer> prompt(List<int[]> merges, String instruction, String[][] examples,
            String question, int max) {
        for (int first = 0; first <= examples.length; first++) {
            int turns = 2 + 2 * (examples.length - first);
            int[] roles = new int[turns];
            String[] texts = new String[turns];
            roles[0] = ChatTemplate.SYSTEM;
            texts[0] = instruction;
            for (int e = first, t = 1; e < examples.length; e++, t += 2) {
                roles[t] = ChatTemplate.USER;
                texts[t] = examples[e][0];
                roles[t + 1] = ChatTemplate.ASSISTANT;
                texts[t + 1] = examples[e][1];
            }
            roles[turns - 1] = ChatTemplate.USER;
            texts[turns - 1] = question;
            List<Integer> ids = ChatTemplate.chatTemplate(merges, roles, texts, true);
            if (ids.size() <= max) {
                return ids;
            }
        }
        throw new IllegalArgumentException("instruction and question alone do not fit");
    }

    /** What a plain cut from the front leaves: the newest max ids, with no regard for what they were. */
    public static List<Integer> plainCut(List<int[]> merges, String instruction, String question, int max) {
        return ContextWindow.contextWindow(merges, instruction + question, max);
    }

    /** next gives the distribution after the ids; writing stops at the end mark or after limit ids. */
    public static List<Integer> prompting(List<int[]> merges, List<Integer> prompt,
            Function<List<Integer>, double[]> next, double temperature, DoubleSupplier uniform, int limit) {
        List<Integer> ids = new ArrayList<>(prompt);
        List<Integer> answer = new ArrayList<>();
        while (answer.size() < limit) {
            int id = TemperatureSampling.temperatureSampling(next.apply(ids), temperature, uniform.getAsDouble());
            if (id == SpecialTokens.end(merges)) {
                break;
            }
            ids.add(id);
            answer.add(id);
        }
        return answer;
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`referee/BkPrompting.java`: every window size against a hand-built prompt, oldest example dropped or refusal; seeded answer writing against its own temperature draw; broken cuts differ; the page numbers. The window check covers the prompt, not the written answer.
