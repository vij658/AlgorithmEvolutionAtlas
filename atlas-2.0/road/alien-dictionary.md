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

Deep under the quarry the diggers have lifted out a clay glossary: 2,000 words in a script of 26 signs, which we write as the letters a to z. The linguist who has been called in cannot read a single word, but she can see how the tablets are laid out. They are in dictionary order: of two neighbouring words, the one whose first differing sign comes earlier in the aliens' own order of signs stands first, and a word that is only the start of another stands before it. The aliens' order of signs is the one thing nobody knows, and it is the thing she wants: the signs in the order the aliens recited them. The state vault has a glossary of 100,000 words and the same question.

## In hand

Kahn's algorithm orders a graph so that every item stands after everything it needs. `KahnSAlgorithm.order(n, pairs)` takes pairs `[item, needs]` and keeps, for each item, a count of what it still waits on, and a queue of the items that wait on nothing. It hands back an order, or an empty array when some items wait on each other in a loop.

## First try

Every pair of words tells the linguist something. So compare every pair: for words i and j, look along both until the first sign where they differ, and write down that the sign in the earlier word comes before the sign in the later one. When one word is the start of the other and the longer one stands first, the tablet breaks its own rule: no order of signs can be right. Collect the facts "x before y", and let Kahn's algorithm put the 26 signs in an order that obeys all of them.

## The wall

The facts come out right, and the cost does not. Two thousand words have 1,999,000 pairs, and comparing them all looks at 2,053,086 signs. The vault's 100,000 words have 4,999,950,000 pairs, and the count grows with the square of the number of words, so ten times the words costs a hundred times the work. Meanwhile there are only 26 signs, so at most 650 different facts are possible. Almost every pair repeats a fact the linguist already has.

## The turn

The tablets are already in order, and order is passed along a chain. If word 5 stands before word 6, and word 6 before word 7, then word 5 stands before word 7 without anyone looking: any order of signs that fits each neighbouring pair fits the whole list. So a pair of words that are far apart can say nothing that the neighbours between them have not already said. Compare only neighbours: 1,999 comparisons for the tablet, one fact at most from each.

Each neighbouring pair gives one of three results. Their first differing signs give the fact "x before y". Or one word is the start of the other, and it stands first, so there is nothing to learn. Or the longer word stands before its own start, and the glossary cannot be in anyone's order: the answer is none. The facts are a graph on the signs, and a topological order of that graph is an alphabet that fits. Two cautions. The answer need not be unique: when the facts do not decide between two signs, either may come first, and Kahn's algorithm gives one fit. And a sign that no word uses is not part of the answer, so the Java drops it. If Kahn's algorithm cannot finish because the signs wait on each other, the tablet contradicts itself and again the answer is none.

Measured, the neighbours-only walk compares 4,421 signs for the tablet, against 2,053,086 for every pair, and 284,194 signs for the vault's 100,000 words. All three runs return the very alphabet the glossary was built from.

## The tool

```java
public class AlienDictionary {
    public static long looks;                            // signs compared

    static long next(long x) { return x * 6364136223846793005L + 1442695040888963407L; }

    // The aliens' order of the 26 letters, kept hidden from the reader: a shuffle from a fixed seed.
    public static String hiddenAlphabet(long seed) {
        char[] a = "abcdefghijklmnopqrstuvwxyz".toCharArray();
        long x = seed;
        for (int i = a.length - 1; i > 0; i--) {
            x = next(x);
            int j = (int) ((x >>> 33) % (i + 1));
            char t = a[i]; a[i] = a[j]; a[j] = t;
        }
        return new String(a);
    }

    // Which of two words stands first in the given alphabet: negative, zero or positive. A word that is only
    // the start of another stands first.
    public static int compareIn(String alphabet, String p, String q) {
        int n = Math.min(p.length(), q.length());
        for (int k = 0; k < n; k++) {
            int d = alphabet.indexOf(p.charAt(k)) - alphabet.indexOf(q.charAt(k));
            if (d != 0) return d;
        }
        return p.length() - q.length();
    }

    // The glossary: n words of one to six letters from a fixed rule, then sorted by the hidden alphabet.
    public static String[] glossary(int n, String alphabet, long seed) {
        String[] w = new String[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = next(x);
            char[] c = new char[1 + (int) ((x >>> 33) % 6)];
            for (int k = 0; k < c.length; k++) { x = next(x); c[k] = (char) ('a' + (x >>> 33) % 26); }
            w[i] = new String(c);
        }
        java.util.Arrays.sort(w, (p, q) -> compareIn(alphabet, p, q));
        return w;
    }

    // Whether the words stand in order under the alphabet.
    public static boolean sortedIn(String alphabet, String[] words) {
        for (int i = 1; i < words.length; i++) if (compareIn(alphabet, words[i - 1], words[i]) > 0) return false;
        return true;
    }

    // The signs where two words first differ, as [sign in a, sign in b]; null if one is the start of the other.
    public static int[] firstDifference(String a, String b) {
        int n = Math.min(a.length(), b.length());
        for (int k = 0; k < n; k++) {
            looks++;
            if (a.charAt(k) != b.charAt(k)) return new int[] {a.charAt(k) - 'a', b.charAt(k) - 'a'};
        }
        return null;
    }

    // The first try: every pair of words gives a fact, so compare every pair.
    public static String orderByEveryPair(String[] words) {
        boolean[][] before = new boolean[26][26];
        for (int i = 0; i < words.length; i++)
            for (int j = i + 1; j < words.length; j++) {
                int[] d = firstDifference(words[i], words[j]);
                if (d != null) before[d[0]][d[1]] = true;
                else if (words[i].length() > words[j].length()) return "";
            }
        return alphabetFrom(words, before);
    }

    // The turn: the list is in order, so each neighbouring pair says all that a pair can say.
    public static String order(String[] words) {
        boolean[][] before = new boolean[26][26];
        for (int i = 1; i < words.length; i++) {
            int[] d = firstDifference(words[i - 1], words[i]);
            if (d != null) before[d[0]][d[1]] = true;
            else if (words[i - 1].length() > words[i].length()) return "";
        }
        return alphabetFrom(words, before);
    }

    // From the facts "x before y" to an alphabet: Kahn's algorithm on the 26 signs, where y needs x, then drop
    // the signs that no word uses. Empty when the facts contradict each other.
    public static String alphabetFrom(String[] words, boolean[][] before) {
        boolean[] used = new boolean[26];
        for (String w : words) for (int k = 0; k < w.length(); k++) used[w.charAt(k) - 'a'] = true;
        int count = 0;
        for (int x = 0; x < 26; x++) for (int y = 0; y < 26; y++) if (before[x][y]) count++;
        int[][] pairs = new int[count][];
        int at = 0;
        for (int x = 0; x < 26; x++) for (int y = 0; y < 26; y++) if (before[x][y]) pairs[at++] = new int[] {y, x};
        int[] signs = KahnSAlgorithm.order(26, pairs);
        if (signs.length == 0) return "";
        StringBuilder s = new StringBuilder();
        for (int v : signs) if (used[v]) s.append((char) ('a' + v));
        return s.toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String alphabet = hiddenAlphabet(51L);
        String[] tablet = glossary(2_000, alphabet, 52L);
        assert sortedIn(alphabet, tablet);
        looks = 0;
        assert orderByEveryPair(tablet).equals(alphabet) && looks == SLOW;
        looks = 0;
        assert order(tablet).equals(alphabet) && looks == FAST;
        String vaultAlphabet = hiddenAlphabet(61L);
        String[] vault = glossary(100_000, vaultAlphabet, 62L);
        looks = 0;
        assert order(vault).equals(vaultAlphabet) && looks == VAULT;
        String[] small = {"lam", "lap", "al", "am", "pl"};      // the order is l, a, m, p; a and m could swap
        String fit = order(small);
        assert fit.equals("lamp") && sortedIn(fit, small);
        assert order(new String[] {"ab", "ba", "ab"}).isEmpty();                 // a before b, and b before a
        assert order(new String[] {"abc", "ab"}).isEmpty();                      // a word before its own start
        assert order(new String[] {"ab", "abc", "abc"}).equals("abc");           // starts and repeats are fine
        assert orderByEveryPair(small).equals(fit);
    }
    static final long SLOW = 2_053_086, FAST = 4_421, VAULT = 284_194;

    public static void main(String[] args) {
        String alphabet = hiddenAlphabet(51L);
        String[] tablet = glossary(2_000, alphabet, 52L);
        looks = 0; String a = orderByEveryPair(tablet);
        System.out.println("every pair: " + looks + " signs compared; alphabet found: " + a + "; the hidden one: " + alphabet);
        looks = 0; String b = order(tablet);
        System.out.println("neighbours only: " + looks + " signs compared; same alphabet: " + b.equals(alphabet));
        String vaultAlphabet = hiddenAlphabet(61L);
        String[] vault = glossary(100_000, vaultAlphabet, 62L);
        looks = 0; String c = order(vault);
        System.out.println("vault of 100000 words, neighbours only: " + looks + " signs compared; same alphabet: " + c.equals(vaultAlphabet));
        selfCheck();
        System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The aliens' hidden order and the glossary sorted by it | new | `AlienDictionary.hiddenAlphabet`, `AlienDictionary.glossary` |
| Which of two words stands first in an alphabet | new | `AlienDictionary.compareIn` |
| Whether a list is in order under an alphabet | new | `AlienDictionary.sortedIn` |
| The signs where two words first differ | new | `AlienDictionary.firstDifference` |
| The first try: every pair of words | new | `AlienDictionary.orderByEveryPair` |
| The turn: neighbouring words only | new | `AlienDictionary.order` |
| From facts to an alphabet | new | `AlienDictionary.alphabetFrom` |
| Put the signs in an order that obeys the facts | kahn-s-algorithm | `KahnSAlgorithm.order` |

## What it costs

Comparing every pair costs about n² / 2 pair comparisons for n words, each looking at up to the length of the shorter word: 2,053,086 signs for the 2,000 tablet words, and billions for the vault. Comparing neighbours costs n − 1 comparisons, each looking at no more signs than the shorter word has, so at most the total length of the words: 4,421 signs for the tablet and 284,194 for the vault. The facts are at most 26 × 26 distinct pairs however long the list is, so Kahn's algorithm on the 26 signs is a matter of a few hundred looks. The memory is the 26 × 26 table of facts and Kahn's counts and queue for 26 signs.

## Where it came from

Reading an alphabet's order off the first sign where two sorted words differ rests on lexicographic order, the rule dictionaries use to sort words, which is transitive: if each word is no later than its neighbour, each is no later than every word after it. [label: unknown]

The final step, putting the signs in an order that obeys all the facts, is the topological sorting of Kahn's algorithm, published by Kahn for ordering the activities of project networks. [label: documented] [src: A. B. Kahn, Topological sorting of large networks, Communications of the ACM 5(11) (1962) 558-562]

Recovering an alphabet from a list sorted in an unknown alphabet is a well-known programming puzzle; I do not know who first posed it. [label: unknown]

## Unlocked

- LC 269 Alien Dictionary · anchor

## The hook

The diggers' site map is a grid of squares, each with a height, and they want the longest walk that climbs on every step: from a square to a neighbour that is strictly higher, with no limit on where it starts. Starting a search from every square and trying every route works, but the same rising stretch is walked again and again from different starts. Which of the earlier stops remembered an answer so that it would never be found twice, and could that memory be given to the climbing walk?
