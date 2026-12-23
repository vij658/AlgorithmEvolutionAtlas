<!-- V2 · 2026-12-23 16:29 CST -->
# B-lineage-record · Recording data, prompt and model versions

Layer 8 · level 14 · keep or derive: DERIVE

## The pressure

Answers changed last week and nobody can say what else did. The prompt was edited in place, the data folder was refreshed, and the file called final is the third of that name.

## The block

**Picture.** A sealed label on every release, listing a fingerprint of each thing that went in. Two labels side by side show at once which ingredient changed.

**Rule.** `field = SHA-256(bytes of that input)` for weights, data, prompt and cases; `release = SHA-256(all fields, each with its length)`. The model's name is stored as written.

**Cost.** one hash pass over every input byte for each release; a few hundred bytes to store.

**Breaks when.** an input is left out (a setting, an index, a library), a vendor changes a model behind one name, or the hashed bytes were not kept and cannot be found again.

**Unlocks.** none yet. See also aws/B-versioned-store.

## Logic, Fact and Story

**Logic** Equal bytes give equal hashes, and a good hash makes unequal bytes with equal hashes practically impossible to meet. So comparing short fingerprints stands for comparing whole inputs. The saved state of B-run-checkpointing fixes the weights, and the cases of B-evaluation-set fix what the release was judged on. A fingerprint finds a change but cannot rebuild anything: keep the inputs themselves under those names. Lengths before the values stop two different lists from joining into one string.

**Fact** F-S2-034: a model card is a short document shipped with a model that records intended uses, how it was evaluated and how it scores across groups, as of 2026-12-23.

**Story** [label: documented] Mitchell and others proposed it in 2018, so that the facts about a model would travel with it [src: src-mitchell-2018].

## In numbers

Changing one mark at the end of a prompt changes two fields, prompt and release. A 32-bit fingerprint is too short: among 77163 releases the chance that two share one is about one half (drill DR-L8b-016). SHA-256 has 256 bits.

## In code

Uses: `EvaluationSet`, `RunCheckpointing`

```java
package atlas;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One fingerprint for each input of a release, and one for all of them together. */
public class LineageRecord {
    /** model names a model you do not hold; run is the saved state of one you train. */
    public static Map<String, String> lineageRecord(String model, RunCheckpointing.Run run, String data,
            String prompt, EvaluationSet set) {
        StringBuilder cases = new StringBuilder();
        for (String[] c : set.cases) {
            cases.append(c[0].length()).append(':').append(c[0]).append(c[1].length()).append(':').append(c[1]);
        }
        Map<String, String> out = new LinkedHashMap<>();
        out.put("model", model);
        out.put("weights", run == null ? "not held" : hash(RunCheckpointing.runCheckpointing(run)));
        out.put("data", hash(bytes(data)));
        out.put("prompt", hash(bytes(prompt)));
        out.put("cases", hash(bytes(cases.toString())));
        StringBuilder all = new StringBuilder();
        out.values().forEach(v -> all.append(v.length()).append(':').append(v));
        out.put("release", hash(bytes(all.toString())));
        return out;
    }

    public static List<String> changed(Map<String, String> before, Map<String, String> after) {
        List<String> out = new ArrayList<>();
        before.forEach((field, value) -> {
            if (!value.equals(after.get(field))) {
                out.add(field);
            }
        });
        return out;
    }

    public static String hash(byte[] input) {
        try {
            StringBuilder out = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(input)) {
                out.append(String.format("%02x", b & 0xff));
            }
            return out.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
```

## On the shelf

Python's hashlib.sha256 computes the same hash, as a pointer. On AWS: Amazon SageMaker Model Registry and versioned objects in Amazon S3, as pointers only.

## Referee

`BkLineageRecord`: SHA-256 written out by hand from its definition judges the digest on 2000 inputs; every field and the release rebuilt; one changed input changes exactly its field and the release; lengths keep ("ab","c") and ("a","bc") apart; 77163 releases share a 32-bit fingerprint with chance 0.5.
