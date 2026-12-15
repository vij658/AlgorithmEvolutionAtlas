---
stop: longest-common-prefix
title: Longest common prefix
class: LongestCommonPrefix
builds_on: carry
ideas: I-A0703
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The café's new till has a key for each group of menu codes, and the manager wants each key labelled with the longest start that every code in its group shares. The coffee group has 5,000 codes such as CAF-LAT-L-10000 and CAF-LAT-S-10001, so its key should read CAF-LAT-. The same question turns up on the comments side: two sentences that differ only by a block of words in the middle, and whether the till can tell they are the same remark.

## In hand

You can read a string letter by letter with `charAt` and know where it ends with `length`. From Sort the row you can sort codes with the library, so codes with the same start sit together. From Carry the one you know the habit of working column by column through two strings at once.

## First try

The group's shared start is only as long as the shortest start any two codes share. So compare every pair of codes, letter by letter from the front, and keep the shortest match. It gives CAF-LAT- for the coffee group.

## The wall

There are 12,497,500 pairs among 5,000 codes, and every pair is read until it differs. The first try made 99,980,001 letter comparisons to find eight letters. Most of the work checks the same columns again and again, pair after pair.

## The turn

Read the codes column by column instead. Take the first letter of the first code and check that every other code has the same first letter; then the second letter; and so on. Stop at the first column where some code has a different letter, or has already ended: everything before that column is shared by all, and nothing after it can be. For the coffee group that is 39,993 comparisons, eight full columns and the start of the ninth.

There is a second way when the codes are sorted: every code lies between the first and the last in sorted order, so the start shared by those two is shared by all. The same front-to-back scan, run from both ends of two sentences word by word, tells whether one sentence is the other with a block of words inserted.

## The tool

```java
public class LongestCommonPrefix {
    public static long compares;                         // letters compared

    // The first try: the group's shared start is the shortest shared start of any two codes, so compare every
    // pair of codes letter by letter and keep the shortest.
    public static String prefixByEveryPair(String[] codes) {
        if (codes.length == 0) return "";
        int best = codes[0].length();
        for (int i = 0; i < codes.length; i++)
            for (int j = i + 1; j < codes.length; j++) {
                int k = 0;
                while (k < best && k < codes[i].length() && k < codes[j].length()) {
                    compares++;
                    if (codes[i].charAt(k) != codes[j].charAt(k)) break;
                    k++;
                }
                best = Math.min(best, k);
            }
        return codes[0].substring(0, best);
    }

    // Column by column from the front: compare the k-th letter of every code with the first code's, and stop at
    // the first column where one differs or one code has ended.
    public static String commonPrefix(String[] codes) {
        if (codes.length == 0) return "";
        for (int k = 0; ; k++) {
            if (k == codes[0].length()) return codes[0];
            char c = codes[0].charAt(k);
            for (int i = 1; i < codes.length; i++) {
                compares++;
                if (k == codes[i].length() || codes[i].charAt(k) != c) return codes[0].substring(0, k);
            }
        }
    }

    // How many letters two strings share at the front.
    public static int sharedStart(String a, String b) {
        int k = 0;
        while (k < a.length() && k < b.length() && a.charAt(k) == b.charAt(k)) { compares++; k++; }
        return k;
    }

    // Once the codes are sorted, every code lies between the first and the last, so their shared start is everyone's.
    public static String commonPrefixAfterSorting(String[] codes) {
        if (codes.length == 0) return "";
        String[] s = codes.clone();
        java.util.Arrays.sort(s);
        return s[0].substring(0, sharedStart(s[0], s[s.length - 1]));
    }

    // Delete letters from the right ends of three strings until they are equal: they can only meet at their
    // shared start, so the deletions are what lies past it, or -1 if they share nothing.
    public static int deletionsToMatch(String a, String b, String c) {
        int shared = Math.min(sharedStart(a, b), sharedStart(a, c));
        if (shared == 0) return -1;
        return a.length() + b.length() + c.length() - 3 * shared;
    }

    // Split a sentence on single spaces into words.
    public static String[] words(String s) {
        int count = 1;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ' ') count++;
        String[] out = new String[count];
        int start = 0, k = 0;
        for (int i = 0; i <= s.length(); i++)
            if (i == s.length() || s.charAt(i) == ' ') { out[k++] = s.substring(start, i); start = i + 1; }
        return out;
    }

    // Two sentences are similar when one can be made from the other by inserting a block of words: the words they
    // share at the front and at the back must cover the shorter sentence.
    public static boolean similarByOneInsert(String s1, String s2) {
        String[] a = words(s1), b = words(s2);
        int n = Math.min(a.length, b.length), front = 0, back = 0;
        while (front < n && a[front].equals(b[front])) front++;
        while (back < n - front && a[a.length - 1 - back].equals(b[b.length - 1 - back])) back++;
        return front + back >= n;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] menu = {"flower", "flow", "flight"};
        assert commonPrefix(menu).equals("fl") && prefixByEveryPair(menu).equals("fl") && commonPrefixAfterSorting(menu).equals("fl");
        assert commonPrefix(new String[]{"dog", "racecar", "car"}).equals("") && commonPrefix(new String[]{"ab", "ab"}).equals("ab");
        assert commonPrefix(new String[]{"abc", "ab"}).equals("ab") && prefixByEveryPair(new String[]{"abc", "ab"}).equals("ab");
        assert sharedStart("CAF-LAT-L", "CAF-LAT-S") == 8;
        assert deletionsToMatch("abc", "abb", "ab") == 2 && deletionsToMatch("dac", "bac", "cac") == -1;
        assert similarByOneInsert("My name is Haley", "My Haley") && !similarByOneInsert("of", "A lot of words");
        assert similarByOneInsert("Eating right now", "Eating") && !similarByOneInsert("Luky", "Lucccky");
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 5_000;
        String[] codes = new String[n];
        for (int i = 0; i < n; i++) codes[i] = "CAF-LAT-" + (i % 2 == 0 ? "L-" : "S-") + (10000 + i);
        compares = 0;
        String slow = prefixByEveryPair(codes);
        long tries = compares;
        compares = 0;
        String fast = commonPrefix(codes);
        System.out.println(n + " codes share \"" + fast + "\": every pair " + tries + " compares, column by column " + compares + "; same " + slow.equals(fast));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: compare every pair | new | `LongestCommonPrefix.prefixByEveryPair` |
| Column by column, stopping early | new | `LongestCommonPrefix.commonPrefix` |
| Letters two strings share at the front | new | `LongestCommonPrefix.sharedStart` |
| Sorted, only the first and last matter | new | `LongestCommonPrefix.commonPrefixAfterSorting` |
| Deletions until three strings match | new | `LongestCommonPrefix.deletionsToMatch` |
| A sentence split on spaces | new | `LongestCommonPrefix.words` |
| Shared words at the front and at the back | new | `LongestCommonPrefix.similarByOneInsert` |

## What it costs

At most one comparison per letter of the shared start per code, plus one column that fails: about the number of codes times the length of the answer. For 5,000 codes and an eight-letter start that was 39,993 comparisons, against 99,980,001 for every pair. The sorted way costs a sort first, then one comparison of two codes.

## Where it came from

The longest common prefix is a basic step in text indexing: a trie stores strings so that shared starts are stored once, and suffix arrays keep a table of the longest common prefix of neighbours in sorted order [label: documented] [src: Wikipedia, Trie; Wikipedia, LCP array]. Using the first and last strings in sorted order is a programmer's shortcut with no known author [label: folklore].

## Unlocked

- LC 3460 Longest Common Prefix After at Most One Removal · constraint
- LC 2937 Make Three Strings Equal · anchor
- LC 1813 Sentence Similarity III · structure

## The hook

The loyalty club gives out vouchers worth 6 dollars and 10 dollars, and the till can add vouchers or give them back as change. A member asks for exactly 2 dollars of credit. Trying combinations, 2 times 6 minus 1 times 10 makes 2, but 1 dollar seems impossible. Which amounts can two voucher values make, adding and giving back as many as you like, and what does the greatest common divisor have to do with it?
