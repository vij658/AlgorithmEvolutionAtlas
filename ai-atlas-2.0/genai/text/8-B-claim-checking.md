<!-- V2 · 2026-12-23 16:27 CST -->
# B-claim-checking · Checking claims against sources

Layer 8 · level 14 · keep or derive: KEEP

## The pressure

B-citation-grounding passes a sentence that shares most of its words with a passage. A sentence with 400 where the passage says 40 shares four words of five and passes.

## The block

**Picture.** Cut the answer into claims. For each one open the cited passage and ask three things in order: are the words there, are the numbers there, and does the passage actually say this.

**Rule.** `ok_i = shared(i) ≥ least ∧ numbers(claim_i) ⊆ numbers(passages_i) ∧ entails(passages_i, claim_i)`, with shared(i) the word share of B-citation-grounding, and entails a judge that reads both.

**Cost.** two text scans for each sentence, and one judge call for each sentence that survives them.

**Breaks when.** the judge accepts a claim its passage does not imply; one sentence carries several claims; or the passage itself is false.

**Unlocks.** B-abstention.

## Logic, Fact and Story

**Logic** Each test can only reject, so the chain passes no more than any single test. The cheap tests go first and save judge calls. The number test is exact and blunt: 40.0 and 40 count as different, and it cannot see which thing a number belongs to. Words and numbers cannot see a negation, so the last test must read for meaning. Support is not truth: the chain shows that the source says it, not that the source is right.

**Fact** F-S2-026: FActScore breaks a long answer into small facts and reports the share that a trusted source supports, as of 2026-12-23.

**Story** [label: documented] Min and others proposed that measure in 2023, because one mark for a whole biography hid how many of its single statements were wrong [src: src-min-2023].

## In numbers

The passage reads: The pump was serviced in 2019 and ran 40 hours. Three cited claims say it ran 40 hours, ran 400 hours, and was not serviced in 2019. The wrong number has word share 4/5 = 0.8 (drill DR-L8b-003), above a bar of 0.7. The number test stops it. Only a judge that sees the negation stops the third, leaving 1 of 3 (drill DR-L8b-004).

## In code

Uses: `CitationGrounding`

```java
package atlas;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A sentence passes only if its cited passages share its words, hold its numbers and imply it. */
public class ClaimChecking {
    private static final Pattern MARK = Pattern.compile("\\[(\\d{1,6})\\]");
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:[.,]\\d+)*");

    /** entails gets (claim, cited passages); it is a model or a person, and it can be wrong. */
    public static boolean[] claimChecking(String answer, String[] shown, double least,
            BiPredicate<String, String> entails) {
        String[] claims = CitationGrounding.sentences(answer);
        List<CitationGrounding.Verdict> first = CitationGrounding.citationGrounding(answer, shown, least);
        boolean[] passed = new boolean[claims.length];
        for (int i = 0; i < claims.length; i++) {
            if (first.get(i) != CitationGrounding.Verdict.SUPPORTED) {
                continue;
            }
            StringBuilder cited = new StringBuilder();
            for (Matcher m = MARK.matcher(claims[i]); m.find();) {
                cited.append(shown[Integer.parseInt(m.group(1)) - 1]).append('\n');
            }
            String claim = MARK.matcher(claims[i]).replaceAll("").trim();
            passed[i] = numbers(cited.toString()).containsAll(numbers(claim))
                    && entails.test(claim, cited.toString());
        }
        return passed;
    }

    /** The numbers written in digits, exactly as written. */
    public static Set<String> numbers(String text) {
        Set<String> out = new HashSet<>();
        for (Matcher m = NUMBER.matcher(text); m.find();) {
            out.add(m.group());
        }
        return out;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Guardrails has a contextual grounding check, as a pointer only.

## Referee

`BkClaimChecking`: the three tests rebuilt by hand on 6000 seeded answers; the judge asked only after the cheap tests; the chain only rejects; 40.0 is not 40; the page numbers, 0.8 and 3, 2, then 1 of 3.
