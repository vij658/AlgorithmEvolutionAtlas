---
stop: naive-string-match
title: Naive string match
class: NaiveStringMatch
builds_on: carry
ideas: I-A0681
borrows:
status: draft
date: 2026-12-15
---

## The scene

The charity keeps every message donors have sent with their gifts, typed into one long line of text: two million letters, words separated by single spaces. The web team is building a page that shows the messages with a chosen word picked out in colour, and the first word they want is *thanks*. They need every place in the archive where those six letters start, in order. Later the same page will be pointed at the bank's transaction log, which is longer and much less friendly.


## In hand

From Carry the one we have a variable that lives outside a loop and carries something from one round to the next, and the habit of walking two rows of characters side by side, one position at a time. We can read the letter at any position of a text, and compare two letters.


## First try

At every starting place, copy the next six letters of the archive into a small window, then compare the window with *thanks*, letter by letter. If all six agree, write the starting place down. Move one place along and do it again.


## The wall

It finds 13,621 places, and it is right. But every start copies six letters and compares six, whether the first letter is a *t* or not: 23,999,940 letter steps for a two-million-letter archive. Most starts are hopeless from the first letter, a space or an *o* or a *w*, and the window copies all six anyway.


## The turn

Skip the copy and stop early. At each starting place, compare the archive's letter with the pattern's first letter. If they differ, that start is finished: move on. If they agree, compare the second pair, then the third, and stop at the first pair that differs. Only a start that survives all six comparisons is a match.

The answer is the same 13,621 places, now for 2,354,362 letter comparisons, about 1.18 per letter of the archive. Most starts end after one comparison; the starts at *the*, *that*, *than* and *thank* get a little further before they fail. The first *thanks* sits at place 35 and is found after 48 comparisons. On *abracadabra*, looking for *abra* finds places 0 and 7 in 16 comparisons.


## The tool

```java
public class NaiveStringMatch {

    // Does the pattern sit in the text at this start? Compare letter by letter
    // and stop at the first mismatch. cost[0] counts the letters compared.
    public static boolean matchAt(String text, String pattern, int start, long[] cost) {
        for (int j = 0; j < pattern.length(); j++) {
            cost[0]++;
            if (text.charAt(start + j) != pattern.charAt(j)) {
                return false;
            }
        }
        return true;
    }

    // The first try: copy the window at every start and compare the copy.
    // Copying always costs the whole pattern length, match or not.
    public static int countByCopying(String text, String pattern, long[] cost) {
        int m = pattern.length();
        int found = 0;
        for (int start = 0; start + m <= text.length(); start++) {
            char[] window = new char[m];
            for (int j = 0; j < m; j++) {
                window[j] = text.charAt(start + j);
                cost[0]++;
            }
            boolean same = true;
            for (int j = 0; j < m; j++) {
                cost[0]++;
                if (window[j] != pattern.charAt(j)) {
                    same = false;
                }
            }
            if (same) {
                found++;
            }
        }
        return found;
    }

    // Every place the pattern starts, in order.
    public static int[] allMatches(String text, String pattern, long[] cost) {
        int m = pattern.length();
        int found = 0;
        int[] places = new int[16];
        for (int start = 0; start + m <= text.length(); start++) {
            if (matchAt(text, pattern, start, cost)) {
                if (found == places.length) {
                    int[] bigger = new int[places.length * 2];
                    for (int k = 0; k < found; k++) {
                        bigger[k] = places[k];
                    }
                    places = bigger;
                }
                places[found++] = start;
            }
        }
        int[] exact = new int[found];
        for (int k = 0; k < found; k++) {
            exact[k] = places[k];
        }
        return exact;
    }

    // The first place the pattern starts, or -1.
    public static int firstMatch(String text, String pattern, long[] cost) {
        for (int start = 0; start + pattern.length() <= text.length(); start++) {
            if (matchAt(text, pattern, start, cost)) {
                return start;
            }
        }
        return -1;
    }

    // ---- the checks (not part of the tool)

    static final String[] WORDS = {
        "thank", "you", "for", "the", "lovely", "evening", "than", "ever", "that", "thanks",
        "so", "much", "we", "had", "a", "great", "time", "kind", "team", "raffle",
        "prize", "with", "love", "from", "all", "of", "us", "and", "best", "wishes"
    };

    static String archive(int letters) {
        StringBuilder sb = new StringBuilder(letters + 16);
        long seed = 20261215L;
        while (sb.length() < letters) {
            seed = (seed * 6364136223846793005L + 1442695040888963407L);
            int w = (int) ((seed >>> 33) % WORDS.length);
            sb.append(WORDS[w]).append(' ');
        }
        sb.setLength(letters);
        return sb.toString();
    }

    static String references(int count) {
        StringBuilder sb = new StringBuilder(count * 12);
        for (int r = 1; r <= count; r++) {
            String digits = Integer.toString(r);
            for (int z = digits.length(); z < 12; z++) {
                sb.append('0');
            }
            sb.append(digits);
        }
        return sb.toString();
    }

    public static void selfCheck() {
        String text = archive(2_000_000);
        long[] copying = {0};
        int byCopying = countByCopying(text, "thanks", copying);
        long[] stopping = {0};
        int[] places = allMatches(text, "thanks", stopping);
        long[] first = {0};
        int firstPlace = firstMatch(text, "thanks", first);
        String log = references(200_000);
        long[] logCost = {0};
        int[] hits = allMatches(log, "000000123456", logCost);
        long[] small = {0};
        int[] smallHits = allMatches("abracadabra", "abra", small);
        assert byCopying == 13_621 && places.length == 13_621;
        assert copying[0] == 23_999_940 && stopping[0] == 2_354_362;
        assert firstPlace == 35 && first[0] == 48;
        assert log.length() == 2_400_000 && hits.length == 1 && hits[0] == 1_481_460 && logCost[0] == 7_594_983;
        assert smallHits.length == 2 && smallHits[0] == 0 && smallHits[1] == 7 && small[0] == 16;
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
| Compare at one start, stop at the first mismatch | new | `NaiveStringMatch.matchAt` |
| The first try: copy the window, then compare | new | `NaiveStringMatch.countByCopying` |
| Every start, in order | new | `NaiveStringMatch.allMatches` |
| The first start only | new | `NaiveStringMatch.firstMatch` |


## What it costs

Stopping early costs one comparison per start plus however far each start gets before it fails. On ordinary words that is barely more than the text's length. The bad case is a text that agrees with the pattern for a long way at many starts. The bank's log writes each reference as twelve digits padded with zeros, 2,400,000 digits for 200,000 references. Searching it for *000000123456* finds the one reference at place 1,481,460, but costs 7,594,983 comparisons, more than three per digit, because every start inside a run of zeros matches several zeros before failing. The worst case is the pattern length times the number of starts.


## Where it came from

Comparing a pattern at every position of a text is the method anyone tries first, and it has no known inventor. Every text editor's search and the first versions of library search routines worked this way. [label: folklore]

Its worst case, a cost of the pattern length times the text length, was the starting point for the faster methods of the 1970s. [label: documented] [src: D. E. Knuth, J. H. Morris and V. R. Pratt, Fast pattern matching in strings, SIAM Journal on Computing 6(2), 1977]


## Unlocked

- LC 28 Implement strStr() · anchor
- LC 1408 String Matching in an Array · structure
- LC 1455 Check If a Word Occurs As a Prefix of Any Word in a Sentence · structure
- LC 1668 Maximum Repeating Substring · structure
- LC 1764 Form Array by Concatenating Subarrays of Another Array · structure
- LC 1967 Number of Strings That Appear as Substrings in Word · structure
- LC 3029 Minimum Time to Revert Word to Initial State I · structure
- LC 3034 Number of Subarrays That Match a Pattern I · structure
- LC 2301 Match Substring After Replacement · constraint
- LC 3407 Substring Matching Pattern · constraint
- LC 686 Repeated String Match · combo
- LC 1910 Remove All Occurrences of a Substring · combo
- LC 2800 Shortest String That Contains Three Strings · combo
- LC 3006 Find Beautiful Indices in the Given Array I · combo
- LC 1367 Linked List in Binary Tree · combo


## The hook

The raffle wheel prints each ticket's code around its rim, so a volunteer reading a ticket starts wherever their eye lands: *A7K2Q9* on file may come back as *K2Q9A7*. Before a prize is paid, someone has to say whether the code read off the rim is the same ring of letters as the one on file. Can the search we just built answer that, and how?
