<!-- V2 · 2026-12-23 16:30 CST -->
# B-abstention · Saying that it does not know

Layer 8 · level 15 · keep or derive: DERIVE

## The pressure

A system that must always answer turns every doubt into a sentence that sounds sure. When a wrong answer costs more than a missing one, forced answers can make the whole service worth less than silence.

## The block

**Picture.** An exam that takes marks off for wrong answers. A good candidate writes only where the chance of being right is high enough to pay for the risk, and leaves the rest blank.

**Rule.** answer only if every claim passes B-claim-checking and `p > w / (1 + w)`; p is a calibrated chance (ai/B-calibration) that the answer is right, a right answer gains 1, a wrong one loses w, declining gains 0.

**Cost.** the claim check, one estimate of p and one comparison.

**Breaks when.** p is not calibrated: among answers given p = 0.9, the share that is right is far from 0.9.

**Unlocks.** B-model-cascade.

## Logic, Fact and Story

**Logic** Answering is worth p·1 − (1 − p)·w in expectation and declining is worth 0. So answer exactly when p − w + p·w > 0, that is p > w/(1 + w). The rule rests on p meaning what it says, which is calibration. Raising the bar answers fewer questions and gets a larger share of them right, so report both: the share answered and the accuracy on those. A score without the share answered can be bought by declining almost everything.

**Fact** F-S2-027: large models were found well calibrated on many multiple-choice questions in a suitable format, and could be trained to estimate whether they know an answer, as of 2026-12-23.

**Story** [label: documented] Kadavath and others asked in 2022 whether a language model knows what it knows, and measured it instead of assuming either way [src: src-kadavath-2022].

## In numbers

With w = 4 the bar is 0.8 (drill DR-L8b-005). Take five questions with p = 0.95, 0.9, 0.7, 0.6 and 0.3. Answering all of them is worth −0.55 a question (drill DR-L8b-006). Answering only the two above the bar is worth +0.25 (drill DR-L8b-007) and covers 2 of 5.

## In code

Uses: `ClaimChecking`

```java
package atlas;

import java.util.function.BiPredicate;

/** Answer only when the claims check out and the chance of being right pays for the risk. */
public class Abstention {
    public static final String DECLINE = "I do not know";

    /** A right answer gains 1, a wrong one costs w, declining gives 0. */
    public static double threshold(double w) {
        return w / (1 + w);
    }

    /** p is a calibrated chance that the whole answer is right. */
    public static String abstention(String answer, String[] shown, double least,
            BiPredicate<String, String> entails, double p, double w) {
        for (boolean ok : ClaimChecking.claimChecking(answer, shown, least, entails)) {
            if (!ok) {
                return DECLINE;
            }
        }
        return p > threshold(w) ? answer : DECLINE;
    }

    /** {share answered, expected gain per question} when p is calibrated and t is the bar. */
    public static double[] trade(double[] p, double t, double w) {
        double answered = 0;
        double gain = 0;
        for (double x : p) {
            if (x > t) {
                answered++;
                gain += x - w * (1 - x);
            }
        }
        return new double[] {answered / p.length, gain / p.length};
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Guardrails can block a reply that its grounding check scores low, as a pointer only.

## Referee

`BkAbstention`: the choice worked in whole numbers for every p in hundredths and 40 costs; a failed claim always declines; no other bar beats w/(1+w) on 2000 seeded sets; a seeded exam gains as promised when p is calibrated and loses when it is not; the page numbers 0.8, −0.55, +0.25.
