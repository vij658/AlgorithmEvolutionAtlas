<!-- V1 · 2026-12-23 16:33 CST -->
# PR-P8-009 · Say it with a source or say you do not know

## The ask

A shop assistant answers from two passages of its return policy: the refund window is 30 days from delivery, and opened items can be returned only if they are faulty. Three draft answers cite them. One is right, one says 60 days, and one drops the word only. Check each sentence against what it cites. Then let the assistant answer only when its claims pass and its chance of being right is worth the risk, when a wrong answer costs four times what a right one gains.

## The walk

B-claim-checking runs three tests on each sentence: B-citation-grounding first asks that the cited passage exists and holds most of the sentence's words; then every number in the sentence must appear in the passage; then a reader of meaning, here a made-up rule that a model or a person would stand in for, must agree that the passage implies the claim. B-abstention returns the answer only if every claim passes and its calibrated chance of being right is above w / (1 + w); otherwise it declines.

## The answer

```java
import atlas.*;

public class SayOrDecline {
    public static void main(String[] args) {
        String[] shown = {"The refund window is 30 days from delivery.",
            "Opened items can be returned only if they are faulty."};
        // A made-up reader of meaning: it rejects a claim that drops the word "only" its passage holds.
        java.util.function.BiPredicate<String, String> entails =
            (claim, cited) -> !cited.contains(" only ") || claim.contains(" only ");
        String good = "The refund window is 30 days from delivery [1].";
        String wrongNumber = "The refund window is 60 days from delivery [1].";
        String loose = "Opened items can be returned if they are faulty [2].";
        for (String a : new String[] {good, wrongNumber, loose}) {
            System.out.println(ClaimChecking.claimChecking(a, shown, 0.7, entails)[0]);
        }
        System.out.println(Abstention.abstention(good, shown, 0.7, entails, 0.9, 4));
        System.out.println(Abstention.abstention(good, shown, 0.7, entails, 0.7, 4));
        System.out.println(Abstention.abstention(loose, shown, 0.7, entails, 0.95, 4));
        double[] p = {0.95, 0.9, 0.7, 0.6, 0.3};
        double[] all = Abstention.trade(p, 0, 4);
        double[] barred = Abstention.trade(p, Abstention.threshold(4), 4);
        System.out.printf("answer all: %.2f answered, gain %.2f%n", all[0], all[1]);
        System.out.printf("bar %.2f: %.2f answered, gain %.2f%n", Abstention.threshold(4), barred[0], barred[1]);
    }
}
```

The program prints true, false, false. The answer with 60 days holds 7 of its 8 words in the passage, a share of 0.875 (drill DR-P8-018), so a word check alone at a bar of 0.7 would pass it; the number test catches it, because 60 is not in the passage. The loose answer holds every one of its words, and only the reader of meaning catches that it turned a narrow rule into a broad one. Each test catches a fault the one before it lets through.

The right answer at a chance of 0.9 is given, because 0.9 is above the bar of 4 / 5 = 0.8 (drill DR-L8b-005). The same answer at 0.7 is declined. The loose answer is declined even at 0.95, because a claim failed. The program prints the answer, then I do not know twice.

For five questions with calibrated chances 0.95, 0.9, 0.7, 0.6 and 0.3, answering all of them gives an expected −0.55 points per question (drill DR-L8b-006); with the bar at 0.8 the assistant answers two in five and gains 0.25 per question (drill DR-L8b-007). The program prints 1.00 and −0.55, then 0.40 and 0.25. Declining loses three answers and turns a loss into a gain, but only if the chances are calibrated; an overconfident model clears the bar it should not.
