<!-- V1 · 2026-12-23 15:56 CST -->
# B-rater-agreement · How often judges agree

Layer 8 · level 14 · keep or derive: DERIVE

## The pressure

Two people label the same answers and match 90 times in 100. It sounds fine, until you see that both say yes to nine answers in ten and would often match by luck.

## The block

**Picture.** Two weather forecasters in a desert who both say dry every day. They always agree, and their agreement shows nothing about skill.

**Rule.** `κ = (p_o − p_e) / (1 − p_e)`, p_o the share of equal labels, `p_e = Σ_c P_A(c)·P_B(c)` over labels c. 1 is full agreement, 0 is what the label shares alone give, below 0 is worse.

**Cost.** n·C for n cases and C labels.

**Breaks when.** both judges give one label to everything (p_e = 1, so κ is undefined), labels are ordered and a near miss should count for part, or n is small.

**Unlocks.** B-model-judge.

## Logic, Fact and Story

**Logic** By the product rule of ai/A-probability-rules, two judges who label independently of the case both say c with chance P_A(c)·P_B(c). Summing over c gives the agreement expected from habit alone, p_e. The room above it is 1 − p_e, and κ is the share of that room the judges used. Low κ between people means the question or the rubric is unclear: fix that before grading anything by it.

**Fact** F-S2-024: Zheng and others reported a model judge agreeing with human preferences over 80 percent of the time, about as often as people agreed with each other, as of 2026-12-23.

**Story** [label: documented] In 2023 Zheng and others set the judge beside the agreement among people, and not beside perfection [src: src-zheng-2023]. That share is raw agreement, not κ.

## In numbers

Both pairs below agree on 90 of 100. If each judge says yes to 90, p_e = 0.82 and κ = 0.44 (drill DR-L8a-009). If each says yes to 50, p_e = 0.5 and κ = 0.8 (drill DR-L8a-010).

## In code

Uses: none

```java
package atlas;

/** Cohen's kappa: agreement of two judges beyond what their label shares alone would give. */
public class RaterAgreement {
    /** Share of cases with the same label. */
    public static double observed(int[] a, int[] b) {
        if (a.length != b.length || a.length == 0) {
            throw new IllegalArgumentException("both must label the same cases");
        }
        int same = 0;
        for (int i = 0; i < a.length; i++) {
            same += a[i] == b[i] ? 1 : 0;
        }
        return (double) same / a.length;
    }

    /** Agreement expected if each judge labelled at random with its own label shares. */
    public static double byChance(int[] a, int[] b, int labels) {
        double chance = 0;
        for (int c = 0; c < labels; c++) {
            double inA = 0;
            double inB = 0;
            for (int i = 0; i < a.length; i++) {
                inA += a[i] == c ? 1 : 0;
                inB += b[i] == c ? 1 : 0;
            }
            chance += inA / a.length * (inB / b.length);
        }
        return chance;
    }

    /** NaN when both judges give one and the same label to everything. */
    public static double raterAgreement(int[] a, int[] b, int labels) {
        double chance = byChance(a, b, labels);
        return (observed(a, b) - chance) / (1 - chance);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon SageMaker Ground Truth collects labels from several people; computing agreement is your own step.

## Referee

none: cited
