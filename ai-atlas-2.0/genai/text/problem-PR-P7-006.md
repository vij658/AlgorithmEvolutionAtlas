<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-006 · A task longer than the window

## The ask

A task has looked up six boxes, and its history has grown past a limit. Keep the newest two steps word for word, replace the older ones by a short summary, and make sure one fact the program knows it still needs, part P-3, is not lost. Then find, from the notes, which part was in box 2, which the summary did drop. What does shrinking save over the calls that remain?

## The walk

B-context-compaction cuts the history into steps, keeps the newest as they are and replaces the rest by a summary. Any text the program lists as still needed and the summary leaves out is appended. B-external-memory writes every step down as a note before the history shrinks, and later finds notes by the rarest words they share with a question, so what the summary dropped can still be found.

## The answer

```java
import atlas.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ToIntFunction;

public class LongTaskNotes {
    public static void main(String[] args) {
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("lookup", new ToolCall.Tool(new String[][] {{"id", "integer"}},
                a -> "box " + a.get("id") + " holds part P-" + a.get("id")));
        String history = "";
        for (int i = 1; i <= 6; i++) {
            history = AgentLoop.observe(history, "{\"tool\":\"lookup\",\"id\":" + i + "}", tools);
        }
        ToIntFunction<String> count = String::length; // characters stand in for tokens here
        System.out.println(count.applyAsInt(history));
        Map<String, String> notes = new LinkedHashMap<>();
        String shorter = ExternalMemory.externalMemory(notes, history, 2, old -> "looked up boxes 1 to 4",
                count, 200, new String[] {"P-3"});
        System.out.print(shorter);
        System.out.println(count.applyAsInt(shorter));
        System.out.println(ExternalMemory.recall(notes, "which part is in box 2", 1));
    }
}
```

The six steps are 360 characters, which stand in for tokens here, above the limit of 200. After shrinking, the history is the line summary: looked up boxes 1 to 4 | P-3, then steps five and six, 158 characters. P-3 was appended because the summary had dropped it. Asked which part is in box 2, the notes return one numbered line: box 2 holds part P-2.

At sizes that matter: a history of 40000 tokens and 2000 more per call, carried for ten more calls, is 420000 input tokens (drill DR-L7b-004). Reading it once to write a summary of 4000 and then carrying that is 102000 (drill DR-L7b-005), a saving of 318000 tokens (drill DR-P7-018). Five recalled notes of 200 tokens are 1000 tokens (drill DR-L7b-006), 0.025 of the full history (drill DR-P7-019).

Two risks. A summary is written by a model and can drop or change a fact, which is why the needed facts are listed by the program and not trusted to the summary. And a note is only found if the question shares its words; a note written in other words than the later question stays hidden.
