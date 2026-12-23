<!-- V2 · 2026-12-23 15:45 CST -->
# B-worked-steps · Writing the steps before the answer

Layer 4 · level 13 · keep or derive: DERIVE

## The pressure

A model does a fixed amount of work for each token it writes. A hard sum answered in three tokens gets three tokens' worth of work.

## The block

**Picture.** Let the pupil use scrap paper. Each line written can be read again before the next one, and the final answer comes last, clearly marked.

**Rule.** A training answer is `step 1, step 2, …, then "Answer: " result`. Work to write k tokens is about k passes. The program reads only what follows the last mark.

**Cost.** More tokens to write, so more time and money per request, and more of the window used.

**Breaks when.** the answer has no mark, so no result can be read; or the steps are wrong, and the result that follows them is wrong too.

**Unlocks.** B-checkable-reward, B-plan-then-act.

## Logic, Fact and Story

**Logic** Derivation from B-supervised-tuning: a model learns to continue in the shape of its examples. Each written token is fed back as input (B-decoder-language-model), so later passes can read earlier results in place of holding them inside one pass. Work grows with the number of passes: k tokens give about k times the computation of one. So if examples write the steps first, the tuned model spends that work before it commits to a result. Whether this raises accuracy is not Logic; it is measured.

**Fact** F-S1-044: Wei and others showed that examples containing the intermediate steps make large models do better on arithmetic and reasoning questions, as of 2026-12-23.

**Story** [label: documented] Wei and others studied intermediate steps placed in the prompt [src: src-wei-2022].

## In numbers

For `17*24?` with no merges, the bare answer `408` takes 4 passes, end mark included. With the three lines `17*20=340`, `17*4=68`, `340+68=408` and then `Answer: 408`, it takes 41 (drill DR-L4a-008).

## In code

Uses: `ChatTemplate`, `SupervisedTuning`

```java
package atlas;

import java.util.List;

/** A training example whose answer writes the steps first and the result last. */
public class WorkedSteps {
    public static final String MARK = "Answer: ";

    /** The question, then one assistant turn holding every step and then the marked result. */
    public static List<Integer> workedSteps(List<int[]> merges, String question, String[] steps, String result) {
        String text = "";
        for (String step : steps) {
            text += step + "\n";
        }
        return ChatTemplate.chatTemplate(merges, new int[] {ChatTemplate.USER, ChatTemplate.ASSISTANT},
                new String[] {question, text + MARK + result}, false);
    }

    /** One pass of the model writes one token, so this is the number of passes the answer takes. */
    public static int passes(List<int[]> merges, List<Integer> ids) {
        return SupervisedTuning.pairs(ids).size()
                - ids.indexOf(ChatTemplate.role(merges, ChatTemplate.ASSISTANT));
    }

    /** The result of a written answer: what follows the last mark, or null if there is none. */
    public static String result(String answer) {
        int at = answer.lastIndexOf(MARK);
        return at < 0 ? null : answer.substring(at + MARK.length()).trim();
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`referee/BkWorkedSteps.java`: seeded examples built a second way; passes counted one written token at a time; the result read after the last mark, none without a mark; the page numbers. Accuracy and wrong steps are not code-decidable.
