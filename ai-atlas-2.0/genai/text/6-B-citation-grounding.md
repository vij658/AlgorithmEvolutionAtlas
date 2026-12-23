<!-- V1 · 2026-12-23 15:45 CST -->
# B-citation-grounding · Tying each claim to a passage

Layer 6 · level 13 · keep or derive: DERIVE

## The pressure

An answer built from passages still mixes them with what the weights remember. A reader who sees one confident paragraph cannot tell which sentence came from the manual and which was made up.

## The block

**Picture.** Every sentence must carry the number of a passage on the desk. A checker then looks: is there a number, does that page exist, and are the sentence's words really on it?

**Rule.** For each sentence s with marks M: no mark gives NO_CITATION; a number outside 1 … u gives NO_SUCH_PASSAGE; else `share = |words(s) ∩ words(cited)| / |words(s)|`, SUPPORTED if share ≥ t and WEAK if not. words(cited) is the union over the cited passages and t is chosen by the builder.

**Cost.** one pass over the answer and the cited passages.

**Breaks when.** the sentence reuses the passage's words and says the opposite, for example by adding never. The word check passes it. It also fails a true rewording.

**Unlocks.** B-claim-checking.

## Logic, Fact and Story

**Logic** From B-retrieval-augmented-generation the program knows exactly which passages it put in and under which numbers. A number in the answer can therefore be checked with certainty: it names one of them or none. Whether the passage supports the claim is a question of meaning, and no count of shared words decides it. The word share is a cheap alarm for claims that drift far from the source, not a proof. A model can also write a correct number beside a wrong claim.

**Fact** F-S2-006, as of 2026-12-23: on the ELI5 questions of the ALCE benchmark, even the best models tested lacked full support from their citations about half the time.

**Story** [label: documented] In 2023 Gao and others built a benchmark that marks answers on their citations as well as their correctness, and found that a citation on the page often did not back its sentence [src: src-gao-2023].

## In numbers

Passage [1] reads: The pump stops at 5 bar. The claim that the pump never stops at 5 bar [1] has 7 words, of which 6 are in the passage: share 0.857 (drill DR-L6b-004). With t = 0.8 the false sentence is marked SUPPORTED.

## In code

Uses: `WordVocabulary`

```java
package atlas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Each sentence of an answer must name a passage that exists and that holds most of its words. */
public class CitationGrounding {
    public enum Verdict { SUPPORTED, NO_CITATION, NO_SUCH_PASSAGE, WEAK }

    private static final Pattern MARK = Pattern.compile("\\[(\\d{1,6})\\]");

    /** A sentence ends at . ? or ! followed by a space, so a mark goes before the full stop. */
    public static String[] sentences(String answer) {
        return answer.trim().split("(?<=[.?!])\\s+");
    }

    /** Lower-case words, with punctuation and marks removed. */
    public static Set<String> words(String text) {
        String plain = MARK.matcher(text).replaceAll(" ").toLowerCase(Locale.ROOT);
        return new HashSet<>(WordVocabulary.words(plain.replaceAll("[^\\p{L}\\p{N}]+", " ")));
    }

    /** shown[0] is passage [1]. least is the share of a sentence's words its cited passages must hold. */
    public static List<Verdict> citationGrounding(String answer, String[] shown, double least) {
        List<Verdict> out = new ArrayList<>();
        for (String sentence : sentences(answer)) {
            Set<String> held = new HashSet<>();
            int marks = 0;
            boolean unknown = false;
            for (Matcher m = MARK.matcher(sentence); m.find(); marks++) {
                int n = Integer.parseInt(m.group(1));
                if (n < 1 || n > shown.length) {
                    unknown = true;
                } else {
                    held.addAll(words(shown[n - 1]));
                }
            }
            out.add(marks == 0 ? Verdict.NO_CITATION : unknown ? Verdict.NO_SUCH_PASSAGE
                    : share(sentence, held) >= least ? Verdict.SUPPORTED : Verdict.WEAK);
        }
        return out;
    }

    public static double share(String sentence, Set<String> held) {
        Set<String> said = words(sentence);
        int found = 0;
        for (String w : said) {
            found += held.contains(w) ? 1 : 0;
        }
        return said.isEmpty() ? 0 : (double) found / said.size();
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Knowledge Bases, as a pointer for citations.

## Referee

none: cited
