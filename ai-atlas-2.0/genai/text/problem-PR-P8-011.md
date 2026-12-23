<!-- V1 · 2026-12-23 16:33 CST -->
# PR-P8-011 · Which release gave that answer?

## The ask

A customer complains about an answer the assistant gave on Tuesday. The team uses a model from a supplier, so it holds no weights, but it does hold the retrieval index, the prompt and its test cases. Monday's and Tuesday's releases differ by a few words in the prompt. Record a fingerprint for each input and for the release as a whole, find what changed between the two days, and show why the fingerprint must be long.

## The walk

B-lineage-record hashes each input of a release (weights when they are held, data, prompt, the cases of the B-evaluation-set) and then hashes those fingerprints together into one for the release. Two records are compared field by field, so a change shows up by name.

## The answer

```java
import atlas.*;
import java.util.HashSet;
import java.util.Map;

public class WhichRelease {
    public static void main(String[] args) {
        EvaluationSet set = EvaluationSet.evaluationSet(new String[][] {{"2+3", "5"}, {"7*6", "42"}}, new HashSet<>());
        Map<String, String> monday = LineageRecord.lineageRecord("supplier model, dated name", null,
            "retrieval index of 1 December", "Answer in one line.", set);
        Map<String, String> tuesday = LineageRecord.lineageRecord("supplier model, dated name", null,
            "retrieval index of 1 December", "Answer in one short line.", set);
        System.out.println("weights: " + monday.get("weights"));
        System.out.println("changed: " + LineageRecord.changed(monday, tuesday));
        System.out.println("fingerprint length " + monday.get("release").length() + " hex digits");
    }
}
```

The program prints that the weights are not held, then that only the prompt and the release fingerprint changed, and that the fingerprint has 64 hex digits, which is 256 bits. Tuesday's answer can now be rebuilt from Tuesday's inputs and run against Monday's to see whether the prompt is the cause. Without the record, the team would be guessing which of many edits that week was live.

The model is recorded by its name only, because the team cannot hash what it does not hold. That is the weak link: if the supplier changes the model behind the same name, the record cannot show it. Pin a dated model name where the supplier offers one, and keep the outputs of the fixed cases with each release, so a change behind a name still shows up as changed answers.

Why so long? With 32-bit fingerprints, among 77163 releases there is already an even chance that two share one (drill DR-L8b-016). With 256 bits, even a billion releases share one with a chance below 4.3 × 10⁻⁶⁰ (drill DR-P8-020). A short hash would one day say that two different releases were the same.
