---
stop: alien-dictionary
title: Alien dictionary
class: AlienDictionary
builds_on: kahn-s-algorithm
ideas: I-A0304
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

A visiting troupe leaves behind its prop list: 500 words written with our 26 letters but sorted in the troupe's own alphabet, and a note that says so. Nobody at the fair knows that alphabet. The stage manager wants it, to file next year's props in the same order, and wants to know whether the list really decides it, or leaves some letters' places open. If the list cannot be in any order at all, because it contradicts itself, the stage manager wants to know that too.


## In hand

- **Kahn's algorithm** (`KahnSAlgorithm`): given pairs that say which course must come before which, keep a count of what each still waits for and a queue of those waiting for nothing; it gives an order that keeps every pair, or says the pairs go round in a loop.
- **Direct-address table**: a letter is its own index into a row of 26 boxes.


## First try

Try every order of the letters and keep the ones under which the list is sorted. On a list of 200 words using only 8 letters that is 40,320 orders, each checked word by word, and exactly one of them fits: it is the hidden alphabet, recovered.


## The wall

The troupe uses all 26 letters, and 26 letters can be ordered in 403,291,461,126,605,635,584,000,000 ways. Checking a billion orders a second would take about thirteen billion years. And the checking itself is wasteful: whether two letters are in the right order only ever depends on the places in the list where one word follows another.


## The turn

Look at two neighbouring words in the list. They agree up to some letter and differ there, and since the list is sorted, the earlier word's letter comes first in the alphabet. That is one rule, like a course that needs another, and nothing after the first difference says anything. Neighbours are enough, because the order of words further apart follows from the rules between the words in between. So each pair of neighbours gives at most one rule, and the alphabet is any order of the letters that keeps every rule: exactly what Kahn's queue finds. A word followed by its own beginning, or rules that go round in a loop, means the list cannot be sorted by any alphabet.


## The tool

```java
import java.util.Arrays;

public class AlienDictionary {
    public static long work;                            // orders tried or letters compared, to count the work

    // A hidden order of the first k letters, from a seed: order[r] is the letter of rank r.
    public static char[] hiddenOrder(int k, long seed) {
        char[] order = new char[k];
        for (int i = 0; i < k; i++) order[i] = (char) ('a' + i);
        for (int i = k - 1; i > 0; i--) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int j = (int) ((seed >>> 16) % (i + 1));
            char t = order[i]; order[i] = order[j]; order[j] = t;
        }
        return order;
    }

    static int[] ranks(char[] order) {
        int[] rank = new int[26];
        Arrays.fill(rank, -1);
        for (int r = 0; r < order.length; r++) rank[order[r] - 'a'] = r;
        return rank;
    }

    // Whether the words are in order by the given letter order, a word before any longer word it starts.
    public static boolean inOrder(String[] words, char[] order) {
        int[] rank = ranks(order);
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int k = 0;
            while (k < a.length() && k < b.length() && a.charAt(k) == b.charAt(k)) k++;
            if (k == b.length() && k < a.length()) return false;
            if (k < a.length() && k < b.length() && rank[a.charAt(k) - 'a'] > rank[b.charAt(k) - 'a']) return false;
        }
        return true;
    }

    // The troupe's list: n words of 1 to 6 letters from the hidden order, sorted by it.
    public static String[] propList(int n, char[] order, long seed) {
        String[] w = new String[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int len = 1 + (int) ((seed >>> 16) % 6);
            StringBuilder b = new StringBuilder();
            for (int c = 0; c < len; c++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                b.append(order[(int) ((seed >>> 16) % order.length)]);
            }
            w[i] = b.toString();
        }
        int[] rank = ranks(order);
        Arrays.sort(w, (a, b) -> {
            for (int k = 0; k < a.length() && k < b.length(); k++)
                if (a.charAt(k) != b.charAt(k)) return rank[a.charAt(k) - 'a'] - rank[b.charAt(k) - 'a'];
            return a.length() - b.length();
        });
        return w;
    }

    // First try: try every order of the letters the list uses, and keep those that put the list in order.
    public static int ordersThatFit(String[] words, char[] letters) {
        return countFits(words, letters.clone(), 0);
    }

    static int countFits(String[] words, char[] a, int from) {
        if (from == a.length) { work++; return inOrder(words, a) ? 1 : 0; }
        int fits = 0;
        for (int i = from; i < a.length; i++) {
            char t = a[from]; a[from] = a[i]; a[i] = t;
            fits += countFits(words, a, from + 1);
            t = a[from]; a[from] = a[i]; a[i] = t;
        }
        return fits;
    }

    // The turn: two neighbouring words agree up to their first difference, and there the earlier word's letter
    // comes first in the alphabet. Each such pair is a rule, written as {later letter, earlier letter}.
    // A word followed by a shorter word it starts with cannot be in any order: null.
    public static int[][] rules(String[] words) {
        int[][] pairs = new int[words.length][];
        int used = 0;
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int k = 0;
            while (k < a.length() && k < b.length() && a.charAt(k) == b.charAt(k)) { work++; k++; }
            if (k < a.length() && k < b.length()) pairs[used++] = new int[] {b.charAt(k) - 'a', a.charAt(k) - 'a'};
            else if (k < a.length()) return null;
        }
        return Arrays.copyOf(pairs, used);
    }

    // The letters in an order every rule allows, by Kahn's queue; only letters the words use are kept.
    // Empty when the rules go round in a loop or a word is followed by its own beginning.
    public static String recoverOrder(String[] words) {
        int[][] pairs = rules(words);
        if (pairs == null) return "";
        int[] all = KahnSAlgorithm.order(26, pairs);
        if (all.length == 0) return "";
        boolean[] used = new boolean[26];
        for (String w : words) for (char ch : w.toCharArray()) used[ch - 'a'] = true;
        StringBuilder out = new StringBuilder();
        for (int letter : all) if (used[letter]) out.append((char) ('a' + letter));
        return out.toString();
    }

    // Whether the words pin the order down: each letter of the answer must have a rule tying it to the next.
    public static boolean pinnedDown(String[] words) {
        String order = recoverOrder(words);
        int[][] pairs = rules(words);
        if (order.isEmpty()) return false;
        boolean[][] rule = new boolean[26][26];
        for (int[] p : pairs) rule[p[0]][p[1]] = true;
        for (int i = 0; i + 1 < order.length(); i++)
            if (!rule[order.charAt(i + 1) - 'a'][order.charAt(i) - 'a']) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] w = {"wrt", "wrf", "er", "ett", "rftt"};
        assert recoverOrder(w).equals("wertf") && pinnedDown(w);
        assert recoverOrder(new String[] {"z", "x"}).equals("zx");
        assert recoverOrder(new String[] {"z", "x", "z"}).isEmpty();
        assert recoverOrder(new String[] {"abc", "ab"}).isEmpty();
        assert KahnSAlgorithm.respects(26, rules(w), KahnSAlgorithm.order(26, rules(w)));
        for (long seed = 1; seed <= 5; seed++) {
            char[] hidden = hiddenOrder(6, seed);
            String[] list = propList(60, hidden, seed + 10);
            String got = recoverOrder(list);
            assert inOrder(list, got.toCharArray());
            assert ordersThatFit(list, hidden) >= 1;
            if (pinnedDown(list)) assert got.equals(new String(hidden)) && ordersThatFit(list, hidden) == 1;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        char[] eight = hiddenOrder(8, 244);
        String[] small = propList(200, eight, 2440);
        work = 0; int fits = ordersThatFit(small, eight);
        System.out.println("8 letters, 200 words: " + work + " orders tried, " + fits + " fit; recovered " + recoverOrder(small) + ", hidden " + new String(eight));
        char[] hidden = hiddenOrder(26, 2441);
        String[] list = propList(500, hidden, 2442);
        work = 0; String got = recoverOrder(list);
        System.out.println("26 letters, 500 words: " + got + " after " + work + " letters compared, " + rules(list).length + " rules; pinned "
                + pinnedDown(list) + "; hidden " + new String(hidden));
        int n = 0;
        while (n < 5000 && !pinnedDown(propList(n + 50, hidden, 2442))) n += 50;
        System.out.println("smallest list (in 50s) that pins all 26 letters: " + (n + 50) + " words");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A hidden alphabet from a seed | new | `AlienDictionary.hiddenOrder` |
| The troupe's sorted list | new | `AlienDictionary.propList` |
| Whether a list is in a given order | new | `AlienDictionary.inOrder` |
| First try: every order of the letters | new | `AlienDictionary.ordersThatFit` |
| One rule from each pair of neighbours | new | `AlienDictionary.rules` |
| An order that keeps every rule | kahn-s-algorithm | `KahnSAlgorithm.order` |
| Whether an order keeps the rules | kahn-s-algorithm | `KahnSAlgorithm.respects` |
| The alphabet, letters the list uses only | new | `AlienDictionary.recoverOrder` |
| Whether the list decides every place | new | `AlienDictionary.pinnedDown` |


## What it costs

The rules cost one walk down the list, comparing neighbours letter by letter until they differ, and the queue costs the letters plus the rules. The troupe's 500 words take 588 letter comparisons and give 367 rules, and the queue returns the troupe's alphabet exactly. The order is decided when each letter of the answer has a rule tying it to the next; here it is, and a list of only 100 words made the same way would already have been enough. A shorter list can leave places open, and then the queue gives one alphabet among several that fit.


## Where it came from

Recovering the order of an alphabet from a dictionary sorted by it is a puzzle known from interviews and contest practice, and who first posed it is not clear [label: unknown]. Turning each first difference between neighbouring words into a rule and sorting the letters by those rules is the standard solution with no single author [label: folklore].


## Unlocked

- LC 269 Alien Dictionary · anchor


## The hook

The hill behind the fair is mapped as a grid of 1,000 by 1,000 plots, each with its height. For the children's trail the warden wants the longest walk from plot to neighbouring plot that climbs at every step. A walk from each plot, trying every way up, finds the same climbs again and again. Since a climbing walk can never come back to a plot it left, can each plot simply remember its answer?
