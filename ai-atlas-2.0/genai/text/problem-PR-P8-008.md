<!-- V1 · 2026-12-23 16:33 CST -->
# PR-P8-008 · It learned the line by heart

## The ask

A small model over a vocabulary of 10 tokens saw one training line, the tokens 4 7 1 9 9 2 6, often enough to learn it. Shown its first three tokens, does greedy decoding give the rest back, and what summed loss on the last four tokens forces that? Then a support tool holds three order records, each readable by named people, and some hold a mail address or a long number. Show the person li only what li may read, with those identifiers cut out, and give a stable tag in place of an address for the logs.

## The walk

B-memorised-text feeds a prefix of a training text, decodes greedily and checks whether the exact rest comes back; it also sums the loss of the true tokens after the prefix. B-personal-data-handling keeps only the records the asker may read, by the filter of B-permission-filtered-retrieval, cuts out the two plainest identifier shapes, and turns a value into a keyed tag that cannot be recomputed without the key.

## The answer

```java
import atlas.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

public class KeyByHeart {
    public static void main(String[] args) {
        int[] seen = {4, 7, 1, 9, 9, 2, 6};
        // A made-up model over 10 tokens that learned one training line: after a run that matches its
        // start, it puts 0.9 on the next token of that line; elsewhere it spreads its belief evenly.
        Function<int[], double[]> model = sofar -> {
            double[] p = new double[10];
            Arrays.fill(p, 0.1);
            if (sofar.length < seen.length && Arrays.equals(sofar, Arrays.copyOf(seen, sofar.length))) {
                Arrays.fill(p, 0.1 / 9);
                p[seen[sofar.length]] = 0.9;
            }
            return p;
        };
        System.out.println("comes back from 3 tokens: " + MemorisedText.memorisedText(model, seen, 3));
        System.out.printf("summed loss of the last 4: %.4f nats%n", MemorisedText.suffixLoss(model, seen, 3));

        String at = "@"; // made-up addresses at a domain kept for examples
        String[] records = {"Order 18 for ana" + at + "example.org, account 1234 5678 9012", "Order 19 for team B",
            "Order 20 for li" + at + "example.org, phone 555 010 4477"};
        @SuppressWarnings("unchecked")
        Set<String>[] readers = new Set[] {Set.of("ana"), Set.of("ana", "li"), Set.of("li")};
        for (String r : PersonalDataHandling.personalDataHandling(records, readers, new HashSet<>(Set.of("li")))) {
            System.out.println(r);
        }
        byte[] key = "a key kept apart from the logs".getBytes();
        System.out.println(PersonalDataHandling.pseudonym(key, "li" + at + "example.org")
            .equals(PersonalDataHandling.pseudonym(key, "li" + at + "example.org")));
    }
}
```

The program prints true: from 4 7 1 the model writes 9 9 2 6, the exact rest of the line. Each of the four true tokens had probability 0.9, so the summed loss is 4 × (−ln 0.9) = 0.4214 nats (drill DR-L8b-002). That is below ln 2 = 0.6931 (drill DR-L8b-001), and below ln 2 every true token must be the most likely one, so greedy decoding has no choice but to repeat it. A secret in the training text that ends up this well learned is one prompt away from anyone.

For li, the program prints two records: order 19, and order 20 with the address shown as [mail] and the phone number as [number]. Order 18 belongs to ana alone and never reaches the cutting step. The filter came first on purpose: cutting text is a weak guard, since names and street addresses pass through it, while a record that is never fetched cannot leak.

The tag for an address is the same each time (the program prints true), so logs can still be joined by person. The tag is 8 bytes, 64 bits; among a million people the chance that any two share one is about 2.7 in a hundred million (drill DR-P8-017). Keep the key apart from the logs, or the tag is only a slower way to write the address.
