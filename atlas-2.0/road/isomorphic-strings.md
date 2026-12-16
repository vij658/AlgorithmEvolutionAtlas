---
stop: isomorphic-strings
title: Isomorphic strings
class: IsomorphicStrings
builds_on: direct-address-table one-pass-over-the-row
ideas: I-A0646
borrows: ArrayList HashMap List Map
status: draft
date: 2026-12-16
---

## The scene

A word puzzle book prints 2,000 letter patterns of six letters each, and beside each pattern the number of words in its list of 5,000 six-letter words that fit it. A word fits a pattern if its letters can be renamed one for one to spell the pattern: mee fits abb, but abc does not, and neither does ccc, since one letter cannot become two. The editor wants every one of those counts checked again before the book goes to the printer.

## In hand

From stop 13 (direct-address table) a table with one box per letter, and the check with two such tables, what each letter became and what each letter came from, that says whether two words have the same shape. From stop 10 (one pass over the row) the habit of reading a row once from left to right.

## First try

For every pattern, run the two-table check against every word in the list, and count the words where the check says yes. That is 2,000 times 5,000 checks.

## The wall

Ten million checks read 34,180,523 letters in all, even though most checks stop early at the first clash. The list and the patterns are fixed, yet every pattern reads the whole list again, so doubling the patterns doubles the reading.

## The turn

Give each word a shape in one pass: replace each letter by the order in which it first appeared, so mee and aqq both become abb, and dkd becomes aba. Two words fit each other exactly when their shapes are equal. Find the shape of each of the 5,000 words once and count the words of each shape, then each pattern needs only its own shape looked up. That reads 42,000 letters and gives the same counts, 34,264 fits in all.

## The tool

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IsomorphicStrings {
    public static long work;                             // letters read, so we can count the work

    // The word list: n words of the given length over the first few letters, so that many share a shape.
    public static String[] words(int n, int length, int letters, long seed) {
        String[] out = new String[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            char[] w = new char[length];
            for (int k = 0; k < length; k++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                w[k] = (char) ('a' + (x >>> 33) % letters);
            }
            out[i] = new String(w);
        }
        return out;
    }

    // The first try: hold every pattern against every word with the two-table check from stop 13.
    public static int[] fitsByPairs(String[] patterns, String[] list) {
        int[] fits = new int[patterns.length];
        DirectAddressTable.rounds = 0;
        for (int p = 0; p < patterns.length; p++)
            for (String w : list) if (DirectAddressTable.sameShape(patterns[p], w)) fits[p]++;
        work = DirectAddressTable.rounds;
        return fits;
    }

    // The shape of a word in one pass: each letter is replaced by the order in which it first appeared,
    // so mee and aqq both become abb, and two words fit each other exactly when their shapes are equal.
    public static String shape(String w) {
        int[] order = new int[128];                      // 0 means "not seen yet"
        int seen = 0;
        char[] out = new char[w.length()];
        for (int i = 0; i < w.length(); i++) {
            work++;
            char c = w.charAt(i);
            if (order[c] == 0) order[c] = ++seen;
            out[i] = (char) ('a' + order[c] - 1);
        }
        return new String(out);
    }

    // The turn: find the shape of every word once and count the words of each shape, then each pattern
    // needs only its own shape looked up.
    public static int[] fits(String[] patterns, String[] list) {
        work = 0;
        Map<String, Integer> count = new HashMap<>();
        for (String w : list) count.merge(shape(w), 1, Integer::sum);
        int[] fits = new int[patterns.length];
        for (int p = 0; p < patterns.length; p++) fits[p] = count.getOrDefault(shape(patterns[p]), 0);
        return fits;
    }

    // The words of the list that fit one pattern.
    public static List<String> fitting(String[] list, String pattern) {
        List<String> out = new ArrayList<>();
        for (String w : list) if (DirectAddressTable.sameShape(pattern, w)) out.add(w);
        return out;
    }

    // ---- the checks (not part of the tool)
    private static boolean sameCounts(int[] a, int[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return false;
        return true;
    }

    public static void selfCheck() {
        // LC 890: words abc deq mee aqq dkd ccc with pattern abb gives mee and aqq.
        assert fitting(new String[] {"abc", "deq", "mee", "aqq", "dkd", "ccc"}, "abb").toString().equals("[mee, aqq]");
        assert shape("mee").equals("abb") && shape("dkd").equals("aba") && shape("xyzzy").equals("abccb");
        String[] small = words(300, 5, 4, 7L), pats = words(40, 5, 26, 8L);
        assert sameCounts(fitsByPairs(pats, small), fits(pats, small));
        String[] list = words(5_000, 6, 5, 2026L), patterns = words(2_000, 6, 26, 99L);
        int[] slow = fitsByPairs(patterns, list); long paired = work;
        int[] fast = fits(patterns, list); long shaped = work;
        int total = 0;
        for (int f : fast) total += f;
        assert sameCounts(slow, fast) && total == 34_264;
        assert paired == 34_180_523 && shaped == 42_000;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Two tables: do two words have one shape? | direct-address-table | `DirectAddressTable.sameShape` |
| The word list | new | `IsomorphicStrings.words` |
| First try: every pattern against every word | new | `IsomorphicStrings.fitsByPairs` |
| The shape of a word in one pass | new | `IsomorphicStrings.shape` |
| Count words by shape, look up each pattern | new | `IsomorphicStrings.fits` |
| The words that fit one pattern | new | `IsomorphicStrings.fitting` |

## What it costs

One pass over every word and every pattern, so time in step with the letters read, and one count kept for each different shape that turns up in the word list.

## Where it came from

Mapping letters both ways, or by order of first appearance, to compare word patterns is a common string exercise with no single first source [label: folklore].

## Unlocked

- LC 890 Find and Replace Pattern · anchor

## The hook

A factory plans 400 shifts, and each of its 400 crews quotes its own price for each shift. The union rule says no crew may work two shifts in a row. The planner wants the cheapest rota that covers every shift. Is there a way that does not compare every crew against every crew on the shift before?
