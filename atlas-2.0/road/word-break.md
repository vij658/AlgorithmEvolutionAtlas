---
stop: word-break
title: Word break
class: WordBreak
builds_on: fibonacci-with-memo tabulation design-hash-set running-best
ideas: I-A0386 I-A0395 I-A0392
borrows:
status: draft
date: 2026-12-15
---

## The scene

The producer's last job of the night is the message box on the charity's donation page. Donors type a line to go on the thank-you wall, and the page takes no spaces, so *givegenerously* arrives as one run of letters. Before a message goes on the wall, the page must check that it can be cut into words from the charity's approved list. *givegenerously* can: give, generously. *givegenerouslyx* cannot. Most messages are short and kind. Then someone holds down two keys and sends a laugh, *hahahaha* forty letters long, with a stray x at the end, and the page that was answering in a blink goes quiet for a long time.


## In hand

From Design hash set you have a set that answers is this in it in about one step, here holding the approved words, each turned into a number by reading its letters as digits in base 27. From Fibonacci with memo you have the habit of writing down each answer the first time it is found, and the stairs, where every step is reached from one or two below. From Tabulation you have the same boxes filled in order from the smallest question up, with no recursion at all. This chapter fills boxes in order, asks the hash set at every cut, and meets the stairs again.


## First try

Cut the message the way a person would. Try every first word that fits, the shortest first: if the opening letters are an approved word, ask the same question of the rest of the message. If the rest can be cut, so can the whole; if not, try a longer first word. For *givegenerously* it takes *give*, then *gene*, *rous* and *ly*, and is done after a short run of lookups.


## The wall

The approved list holds a, ah, aha, ha and hah. In *hahaha* the first word can be ha or hah, and each choice leaves a rest that can again start two ways, so the ways to cut the laugh double every couple of letters, and the stray x at the end means every single one of them fails. For the 41 letters of twenty *ha*s and an x, the first try looks up 24,752,975 pieces before it can say no. Ten letters more, 51 in all, and it is 1,291,906,722. And it keeps asking the same thing: whether the letters from the twelfth on can be cut is asked again for every different way of cutting the first eleven.


## The turn

There are only 42 questions here, one for each place in the message: can the first 0 letters be cut, the first 1, the first 2, up to all 41. Each one has the same answer however you got to it. So keep one box per place and fill the boxes in order, as Tabulation did. The first 0 letters can always be cut. The first end letters can be cut if some shorter prefix that can be cut is followed by an approved word, and both halves are things you can check at once: the shorter prefix's box is already filled, and the word is one look in the hash set. Fill all 42 boxes and read the last. The laugh takes 281 lookups to say no, and 361 for the 51-letter one.

The same boxes answer two more questions from the night by changing only what goes in them. The old text line turns letters into numbers, A as 1 up to Z as 26, with no separators, so *1226* could be ABBF, ABZ, AVF, LBF or LZ: five readings. Count instead of yes or no: the last letter is either the last digit, if it is not 0, or the last two digits, if they make 10 to 26, so each box adds the counts from one and two places back. A code made only of 1s offers both every time, and that is the stairs of Fibonacci with memo exactly: twenty 1s have 10,946 readings. And the canteen till, which pays change in the charity's own tokens worth 1, 7 and 10, keeps in each box the fewest tokens that make that amount, trying every token as the last one. Fourteen is two sevens; taking the 10 first would have cost five tokens.


## The tool

```java
public class WordBreak {
    public static long tries;                            // pieces looked up in the word set

    // A word as a number, so the set of plates can hold it: each letter is a digit from 1 to 26 in base 27.
    // Words of up to 13 letters fit in a long; no two words get the same number.
    public static long code(String w) {
        long c = 0;
        for (int i = 0; i < w.length(); i++) c = c * 27 + (w.charAt(i) - 'a' + 1);
        return c;
    }

    // The approved list, filed in the hash set of Design hash set.
    public static DesignHashSet.PlateSet wordSet(String[] words) {
        DesignHashSet.PlateSet s = new DesignHashSet.PlateSet(7);
        for (String w : words) DesignHashSet.add(s, code(w));
        return s;
    }

    public static boolean isWord(DesignHashSet.PlateSet s, String piece) {
        tries++;
        return DesignHashSet.contains(s, code(piece));
    }

    // The first try: cut off a first word every possible way, and ask the same question of the rest.
    public static boolean canSplitByTrying(String m, DesignHashSet.PlateSet s, int from, int longest) {
        if (from == m.length()) return true;
        for (int end = from + 1; end <= Math.min(m.length(), from + longest); end++)
            if (isWord(s, m.substring(from, end)) && canSplitByTrying(m, s, end, longest)) return true;
        return false;
    }

    // The turn: one box per prefix, filled from the shortest. The first `end` letters can be cut into words
    // if some shorter prefix that can be cut is followed by a word.
    public static boolean canSplit(String m, DesignHashSet.PlateSet s, int longest) {
        boolean[] ok = new boolean[m.length() + 1];
        ok[0] = true;
        for (int end = 1; end <= m.length(); end++)
            for (int start = Math.max(0, end - longest); start < end && !ok[end]; start++)
                if (ok[start] && isWord(s, m.substring(start, end))) ok[end] = true;
        return ok[m.length()];
    }

    // The same table, counting: in how many ways can a string of digits be read as letters, 1 for A up to 26
    // for Z? The last letter is either the last digit (not 0) or the last two digits (10 to 26).
    public static long readings(String digits) {
        int n = digits.length();
        long[] ways = new long[n + 1];
        ways[0] = 1;
        for (int i = 1; i <= n; i++) {
            if (digits.charAt(i - 1) != '0') ways[i] += ways[i - 1];
            if (i >= 2) {
                int two = (digits.charAt(i - 2) - '0') * 10 + (digits.charAt(i - 1) - '0');
                if (two >= 10 && two <= 26) ways[i] += ways[i - 2];
            }
        }
        return ways[n];
    }

    // A code made only of 1s offers both readings at every place: it climbs like the stairs.
    public static long readingsOfOnes(int n) {
        return FibonacciWithMemo.ways(n);
    }

    // The same table, keeping the best: the fewest coins that make each amount, trying every coin as the last.
    // -1 if the amount cannot be made.
    public static int fewestCoins(int[] coins, int amount) {
        int[] fewest = new int[amount + 1];
        for (int a = 1; a <= amount; a++) {
            fewest[a] = -1;
            for (int c : coins)
                if (c <= a && fewest[a - c] >= 0 && (fewest[a] < 0 || fewest[a - c] + 1 < fewest[a])) fewest[a] = fewest[a - c] + 1;
        }
        return fewest[amount];
    }

    // ---- the checks (not part of the tool)
    static final String[] WORDS = {"a", "ah", "aha", "ha", "hah", "give", "generously", "generous", "gene", "rous", "ly", "thanks", "thank", "s"};

    public static void selfCheck() {
        DesignHashSet.PlateSet s = wordSet(WORDS);
        assert canSplit("givegenerously", s, 10) && !canSplit("givegenerouslyx", s, 10);
        assert canSplitByTrying("givegenerously", s, 0, 10) && !canSplitByTrying("givegenerouslyx", s, 0, 10);
        String laugh = "ha".repeat(20) + "x";
        tries = 0;
        assert !canSplitByTrying(laugh, s, 0, 10) && tries == SLOW;
        tries = 0;
        assert !canSplit(laugh, s, 10) && tries == FAST;
        assert readings("1226") == 5 && readings("106") == 1 && readings("301") == 0;
        assert readings("1".repeat(20)) == readingsOfOnes(20) && readingsOfOnes(20) == 10_946;
        assert fewestCoins(new int[]{1, 7, 10}, 14) == 2 && fewestCoins(new int[]{5, 7}, 3) == -1;
    }
    static final long SLOW = 24_752_975, FAST = 281;

    public static void main(String[] args) {
        DesignHashSet.PlateSet s = wordSet(WORDS);
        for (int k = 20; k <= 25; k += 5) {
            String laugh = "ha".repeat(k) + "x";
            tries = 0; canSplitByTrying(laugh, s, 0, 10); long a = tries;
            tries = 0; canSplit(laugh, s, 10); long b = tries;
            System.out.println(laugh.length() + " letters: trying " + a + ", table " + b);
        }
        System.out.println("readings 1226: " + readings("1226") + "; twenty 1s: " + readings("1".repeat(20)));
        System.out.println("fewest coins for 14 from 1, 7, 10: " + fewestCoins(new int[]{1, 7, 10}, 14));
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A word as a number, letters as base-27 digits | new | `WordBreak.code` |
| The approved list as a hash set | new | `WordBreak.wordSet` |
| File each word | design-hash-set | `DesignHashSet.add` |
| Is this piece a word? | new | `WordBreak.isWord` |
| Look it up | design-hash-set | `DesignHashSet.contains` |
| The first try: every first word, then the rest | new | `WordBreak.canSplitByTrying` |
| One box per prefix, filled from the shortest | new | `WordBreak.canSplit` |
| Count the readings of a digit code | new | `WordBreak.readings` |
| A code of 1s climbs the stairs | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| The readings of n ones | new | `WordBreak.readingsOfOnes` |
| The fewest tokens for an amount | new | `WordBreak.fewestCoins` |


## What it costs

The table has one box per letter, n + 1 boxes, and each box tries at most L shorter prefixes, where L is the longest approved word: at most n times L lookups, 281 for the 41-letter laugh against 24,752,975 for the first try, which doubles about every two letters. The readings cost two steps per digit; the fewest tokens cost one step per token per amount, here 3 times 14.


## Where it came from

Filling a table of answers to smaller questions in order is dynamic programming, the name Richard Bellman gave the method in the 1950s. [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957]

The word-splitting and digit-reading questions in this form are common programming exercises, and the fewest-coins table is a textbook example; I do not know who first posed each. [label: unknown]


## Unlocked

- LC 91 Decode Ways · anchor
- LC 139 Word Break · anchor
- LC 322 Coin Change · anchor
- LC 279 Perfect Squares · structure
- LC 2369 Check if There is a Valid Partition For The Array · structure
- LC 2707 Extra Characters in a String · structure
- LC 2767 Partition String Into Minimum Beautiful Substrings · structure
- LC 3144 Minimum Substring Partition of Equal Character Frequency · structure
- LC 2979 Most Expensive Item That Can Not Be Bought · structure
- LC 4050 Minimum Days to Score Exactly N Points · structure
- LC 639 Decode Ways II · constraint
- LC 1416 Restore The Array · constraint
- LC 2266 Count Number of Texts · constraint
- LC 140 Word Break II · combo


## The hook

Next year's show wants a game: a viewer rolls dice on air, and if the total of their rolls lands exactly on a number the presenter calls, the sponsor doubles their pledge. The producer needs to know the chance of landing on each total, to price the sponsor's risk. Throwing two dice gives 36 outcomes, easy to list; throwing ten gives 60,466,176. Can the chance of each total be built, a die at a time, from the chances one die before?
