<!-- V2 · 2026-12-23 16:34 CST -->
# B-personal-data-handling · Keeping personal data out

Layer 8 · level 14 · keep or derive: DERIVE

## The pressure

Prompts, logs and tuning files fill with what people typed: names, mail addresses, account numbers. By B-memorised-text a model can give such strings back, and a shared index can show one person another's record.

## The block

**Picture.** Take in less, black out what you can before it is written down, lock each record to its readers, and throw it away on a date.

**Rule.** `shown = redact(records visible to the asker)`: filter by permission first, then cut known shapes. Apply redact before any storing, logging or training.

**Cost.** one pattern scan over each stored or shown character, and one permission test for each record.

**Breaks when.** the data has a shape no pattern or model knows: a name in a sentence, an address, or facts that identify a person only together.

**Unlocks.** none yet. See also aws/B-encryption-keys.

## Logic, Fact and Story

**Logic** What never enters a store cannot leak from it, and text that never enters training is not there to be memorised; that is why removal comes early. A detector with recall below 1 leaves some items, so it lowers risk without ending it, and access must still be limited as in B-permission-filtered-retrieval. A keyed tag replaces a value and still lets records be joined. It is not anonymity: whoever holds the key can test guesses, and the other fields may identify the person.

**Fact** F-S2-032: scrubbing personal data from training text lowered leakage but did not remove it, as of 2026-12-23.

**Story** [label: documented] Lukas and others measured this in 2023, and saw some leakage remain even with sentence-level differential privacy [src: src-lukas-2023].

## In numbers

In a made-up line with a name, a street, a mail address and a phone number, the class cuts the last two and keeps the first two. A detector that finds 0.98 of 10000 identifiers leaves 200 (drill DR-L8b-013).

## In code

Uses: `PermissionFilteredRetrieval`

```java
package atlas;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Set;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Show a person only their permitted records, with the plainest identifiers cut out. */
public class PersonalDataHandling {
    private static final Pattern MAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern LONG_NUMBER = Pattern.compile("\\d(?:[ -]?\\d){6,}");

    /** Catches only these two shapes; names and addresses stay. */
    public static String redact(String text) {
        return LONG_NUMBER.matcher(MAIL.matcher(text).replaceAll("[mail]")).replaceAll("[number]");
    }

    /** The same value and key give the same tag; without the key the tag cannot be recomputed. */
    public static String pseudonym(byte[] key, String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            byte[] tag = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                out.append(String.format("%02x", tag[i]));
            }
            return out.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String[] personalDataHandling(String[] records, Set<String>[] readers, Set<String> asker) {
        int[] ids = PermissionFilteredRetrieval.visible(readers, asker);
        String[] out = new String[ids.length];
        for (int i = 0; i < ids.length; i++) {
            out[i] = redact(records[ids[i]]);
        }
        return out;
    }
}
```

## On the shelf

Python's re.sub replaces matched text, as a pointer. On AWS: Amazon Comprehend can detect personal data in text, and AWS KMS holds keys; pointers only.

## Referee

`BkPersonalDataHandling`: redaction against records built from pieces of known kind; digit runs cut from 7 digits on; the keyed tag rebuilt from the HMAC definition, and a key holder can test guesses; only records that share a reader show, in order, redacted; the page line, and 200 left of 10000.
