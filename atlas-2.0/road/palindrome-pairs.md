---
stop: palindrome-pairs
title: Palindrome pairs
class: PalindromePairs
builds_on: linked-list valid-palindrome
ideas: I-A0730
borrows: ArrayList, List
status: draft
date: 2026-12-16
---

## The scene

A word game app has a list of 5,000 different short words, each of 2 to 6 letters made from a, b, c and d. One of its puzzles shows two words side by side and asks whether, joined together, they read the same forwards and backwards. The puzzle writer wants every ordered pair of words from the list that works, so that the app can pick puzzles from them and check each player's answer straight away, and the list will grow each time new words are added.


## In hand

From stop 28 (linked list) the table of boxes with a chain in each, where a key finds its entry in about one step. From stop 18 (valid palindrome) the check that reads a stretch of letters from both ends towards the middle.


## First try

Join every ordered pair of different words, one after the other, and read the join from both ends with the check of stop 18. Keep the pair when the join reads the same both ways.


## The wall

Five thousand words make 24,995,000 ordered pairs, and the first try joins every one and compares 33,299,274 letters to find 19,688 pairs that work. Doubling the list quadruples the joins, though most words have no partner at all.


## The turn

A join reads the same both ways exactly when one word is the reverse of a front piece of the other and the rest of the other word is a palindrome on its own, or the mirror case at the back. So file every word in the table of stop 28, cut each word at every place, and where the rest is a palindrome look up the reversed piece: 21,332 lookups and 53,413 letters compared.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class PalindromePairs {
    public static long work;                             // joins made and lookups asked

    // A number for a word, so that it can go into the table of stop 28; equal numbers are checked letter by
    // letter before they are trusted.
    public static long code(String w, int from, int to, boolean backwards) {
        long h = 7;
        if (!backwards) for (int i = from; i < to; i++) h = h * 131 + w.charAt(i);
        else for (int i = to - 1; i >= from; i--) h = h * 131 + w.charAt(i);
        return h;
    }

    // Does words[j] equal the piece w[from, to), read backwards?
    static boolean isReverse(String word, String w, int from, int to) {
        if (word.length() != to - from) return false;
        for (int i = 0; i < word.length(); i++) if (word.charAt(i) != w.charAt(to - 1 - i)) return false;
        return true;
    }

    // The first try: join every ordered pair of different words and read the join from both ends.
    public static List<List<Integer>> pairsByJoining(String[] words) {
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < words.length; i++)
            for (int j = 0; j < words.length; j++) {
                if (i == j) continue;
                work++;
                String joined = words[i] + words[j];
                if (ValidPalindrome.isPalindrome(joined, 0, joined.length() - 1)) out.add(List.of(i, j));
            }
        return out;
    }

    // The turn: words[i] + words[j] reads the same both ways when words[j] is the reverse of a front piece of
    // words[i] and the rest of words[i] is a palindrome itself, or the mirror case at the back. So file every
    // word in a table, cut each word at every place, and look up the reverse of the piece across the cut.
    public static List<List<Integer>> palindromePairs(String[] words) {
        StopLinkedList.Entry[] table = StopLinkedList.newTable(2 * words.length + 1);
        for (int i = 0; i < words.length; i++) StopLinkedList.put(table, code(words[i], 0, words[i].length(), false), i);
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            int n = w.length();
            for (int k = 0; k <= n; k++) {
                // front piece w[0, k) reversed is a word j, and the back w[k, n) is a palindrome: w + words[j]
                if (ValidPalindrome.isPalindrome(w, k, n - 1)) {
                    work++;
                    int j = StopLinkedList.get(table, code(w, 0, k, true), -1);
                    if (j >= 0 && j != i && isReverse(words[j], w, 0, k)) out.add(List.of(i, j));
                }
                // back piece w[k, n) reversed is a word j, and the front w[0, k) is a palindrome: words[j] + w
                if (k > 0 && ValidPalindrome.isPalindrome(w, 0, k - 1)) {
                    work++;
                    int j = StopLinkedList.get(table, code(w, k, n, true), -1);
                    if (j >= 0 && j != i && isReverse(words[j], w, k, n)) out.add(List.of(j, i));
                }
            }
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    static boolean samePairs(List<List<Integer>> a, List<List<Integer>> b) {
        return new java.util.HashSet<>(a).equals(new java.util.HashSet<>(b)) && a.size() == b.size();
    }

    public static void selfCheck() {
        // LC 336: the five words give four pairs; "bat", "tab", "cat" give two; "a" and "" give two.
        String[] a = {"abcd", "dcba", "lls", "s", "sssll"};
        List<List<Integer>> pa = palindromePairs(a);
        assert pa.size() == 4 && pa.contains(List.of(0, 1)) && pa.contains(List.of(1, 0)) && pa.contains(List.of(3, 2)) && pa.contains(List.of(2, 4));
        assert samePairs(palindromePairs(new String[]{"bat", "tab", "cat"}), List.of(List.of(0, 1), List.of(1, 0)));
        assert samePairs(palindromePairs(new String[]{"a", ""}), List.of(List.of(0, 1), List.of(1, 0)));
        assert samePairs(pairsByJoining(a), pa);
        // The scene: 5,000 different words of 2 to 6 letters from a, b, c and d.
        String[] words = new String[5000];
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        long seed = 336;
        int m = 0;
        while (m < 5000) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int len = 2 + (int) ((seed >>> 33) % 5);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < len; i++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                sb.append((char) ('a' + (seed >>> 33) % 4));
            }
            if (seen.add(sb.toString())) words[m++] = sb.toString();
        }
        work = 0; ValidPalindrome.rounds = 0;
        List<List<Integer>> slow = pairsByJoining(words); long slowJoins = work, slowLetters = ValidPalindrome.rounds;
        work = 0; ValidPalindrome.rounds = 0;
        List<List<Integer>> fast = palindromePairs(words); long fastLooks = work, fastLetters = ValidPalindrome.rounds;
        assert samePairs(slow, fast);
        assert slow.size() == 19_688 && slowJoins == 24_995_000 && slowLetters == 33_299_274;
        assert fastLooks == 21_332 && fastLetters == 53_413;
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
| A table with a chain in each box | linked-list | `StopLinkedList.newTable` |
| Filing a word | linked-list | `StopLinkedList.put` |
| Finding a word | linked-list | `StopLinkedList.get` |
| Reading a stretch from both ends | valid-palindrome | `ValidPalindrome.isPalindrome` |
| A number for a word or a reversed piece | new | `PalindromePairs.code` |
| First try: every ordered pair joined | new | `PalindromePairs.pairsByJoining` |
| Cut each word, look up the reversed piece | new | `PalindromePairs.palindromePairs` |


## What it costs

Each word is cut at every place and each cut is checked and looked up, so time in step with the words times the square of a word's length, and space for the table of words.


## Where it came from

Finding palindrome pairs by splitting each word and looking up the reversed parts in a hash table is a known interview problem and its standard answer [label: folklore].


## Unlocked

- LC 336 Palindrome Pairs · anchor


## The hook

A raffle desk keeps a set of ticket numbers that changes all day: tickets are added, handed back, and every few minutes one is drawn, each ticket equally likely. A list makes the draw easy but a hand-back slow; a hash table makes a hand-back quick but a fair draw hard. Can all three take about one step?
