<!-- V3 · 2026-12-23 15:44 CST -->
# B-chat-template · Turning a conversation into tokens

Layer 4 · level 5 · keep or derive: KEEP

## The pressure

A conversation has turns and speakers, but a model reads one flat list of ids. Join the texts and the boundary is gone: a user who types the word that names the assistant looks like the assistant.

## The block

**Picture.** Each turn is put in an envelope: a role mark in front, an end mark behind. The marks are ids that typing cannot make. The envelopes are laid in a row.

**Rule.** `ids = for each turn: role_id, encode(text), end_id` and, when an answer is wanted, the assistant's role_id once more at the end. With m merges: end_id = 256 + m, and the roles are end_id + 1, + 2, + 3.

**Cost.** Two extra ids per turn, one more to open the answer.

**Breaks when.** the form used in use differs from the form used in training: another mark, another order or a missing open mark.

**Unlocks.** B-prompting, B-supervised-tuning.

## Logic, Fact and Story

**Logic** Every text id is below end_id (B-special-tokens), so no text, whatever it says, can produce a role or an end mark, and the turns can be read back without doubt. Writing the marks as ordinary words instead would break this (A-flat-input). The open mark matters because the model only continues what it is given.

**Fact** F-S1-036: Hugging Face warns that a chat formatted differently from the form used in training raises no error but lowers quality, as of 2026-12-23.

**Story** [label: documented] OpenAI described marking each chat message with start and end tokens and a role, so that typed text cannot pass as a boundary [src: src-chatml-2023].

## In numbers

With no merges the end id is 256 and the user's role id is 258. The one user turn `Hi`, opened for an answer, becomes `258, 72, 105, 256, 259`: five ids for two bytes of text (drill DR-L4a-001).

## In code

Uses: `SpecialTokens`, `SubwordEncoding`

```java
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
```

## On the shelf

No NumPy or PyTorch name. Use the template the model was trained with, not a copy written from memory.

## Referee

`referee/BkChatTemplate.java`: seeded conversations, holding role words and typed marks, built a second way and read back exactly; no text id reaches the marks; two extra ids per turn; a flat join is shown ambiguous; the page numbers.
