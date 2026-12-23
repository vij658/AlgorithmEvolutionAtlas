<!-- V2 · 2026-12-23 15:45 CST -->
# B-answer-only-loss · Grading only the answer tokens

Layer 4 · level 13 · keep or derive: DERIVE

## The pressure

Tuning on whole conversations grades every token, the user's words too. The model is then also taught to talk like the one who asks.

## The block

**Picture.** A teacher marks only the pupil's lines of a script, not the lines the other actor reads. The pupil still sees those lines and answers to them.

**Rule.** `loss = Σ m_i · (−ln p_i) / Σ m_i`, where p_i is the probability given to the true next token at place i, and m_i = 1 when that token is inside an assistant turn (its end mark included), else 0.

**Cost.** No extra pass; one flag per place.

**Breaks when.** no place is graded, so Σ m_i = 0; or the end mark is left out, and the model is never taught to stop.

**Unlocks.** none yet (a problem of this layer may use it).

## Logic, Fact and Story

**Logic** Derivation from B-supervised-tuning: that loss is a mean over {token, next token} pairs. A mean may be taken over any chosen subset, and the choice is what the model is asked to imitate. We want it to write answers, not questions, so we keep the pairs whose next token is the assistant's. Reading is untouched: every id stays in the input, so the answer is still predicted from the whole conversation. The role marks (B-chat-template) say where each turn starts, so the mask needs no guessing.

**Fact** none.

**Story** [label: unknown] Who first masked the user's turns was not traced.

## In numbers

The conversation `2+2` then `4`, with no merges, is 8 ids, so it has 7 pairs. Only two are graded: the one predicting `4` and the one predicting its end mark (drill DR-L4a-004).

## In code

Uses: `ChatTemplate`, `SpecialTokens`, `SupervisedTuning`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** The tuning loss taken only over the places whose true token belongs to an answer. */
public class AnswerOnlyLoss {
    /** mask[i] is true when ids[i + 1] is inside an assistant turn, its end mark included. */
    public static boolean[] mask(List<int[]> merges, List<Integer> ids) {
        boolean[] mask = new boolean[Math.max(0, ids.size() - 1)];
        boolean answer = false;
        for (int i = 0; i < ids.size(); i++) {
            int id = ids.get(i);
            if (i > 0) {
                mask[i - 1] = answer;
            }
            if (id == ChatTemplate.role(merges, ChatTemplate.ASSISTANT)) {
                answer = true;
            } else if (id == SpecialTokens.end(merges)) {
                answer = false;
            }
        }
        return mask;
    }

    /** The graded {token, next token} pairs; SupervisedTuning.objective takes them as they are. */
    public static List<int[]> answerOnlyLoss(List<int[]> merges, List<Integer> ids) {
        boolean[] mask = mask(merges, ids);
        List<int[]> all = SupervisedTuning.pairs(ids);
        List<int[]> graded = new ArrayList<>();
        for (int i = 0; i < mask.length; i++) {
            if (mask[i]) {
                graded.add(all.get(i));
            }
        }
        return graded;
    }
}
```

## On the shelf

The `ignore_index` argument of `torch.nn.functional.cross_entropy`: targets set to that value are left out of the loss.

## Referee

`referee/BkAnswerOnlyLoss.java`: seeded conversations with flags built turn by turn; masked loss against its own formula; no graded place gives no number; masks without the end mark, or over every place, are shown wrong; the page numbers.
