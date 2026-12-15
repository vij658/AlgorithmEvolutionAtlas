---
stop: trie-insert-and-search
title: Trie insert and search
class: TrieInsertAndSearch
builds_on: linked-node direct-address-table
ideas: I-A0721
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club's website has a box for finding a member. As soon as someone starts typing, it shows how many of the 50,000 members' names begin with what has been typed so far, and narrows with every letter. The names are built from a handful of common sounds, so thousands share each beginning: 9,059 start with *mar*, and 1,517 with *marsan*. Over one afternoon, 200 people each type a full name, one keystroke at a time, and every keystroke asks the question again.


## In hand

From Linked node: a value that carries references to other values, so a structure can grow one piece at a time without shifting anything. From Direct-address table: when the keys are small whole numbers, a row with one box per possible key finds any key's box in a single step. A letter from a to z is such a key.


## First try

At every keystroke, read every name and compare its first letters with what has been typed, stopping at the first letter that differs. Count the names that match all the way. It is simple and it gives the right counts.


## The wall

Every keystroke reads all 50,000 names, and the names that match have their beginnings compared letter by letter, again and again as the typed part grows. The afternoon's 200 searches cost 86,356,431 letter comparisons. Most of that work repeats itself: after *mar*, the names starting *mars* are a part of those already found, but the first try forgets that and starts over from the whole list.


## The turn

Store the names as a tree of letters. The root stands for the empty beginning. Each node holds a direct-address table with a box for each of the 26 letters, and each box holds the node that letter leads to, if any. A name is a path from the root, one letter per step, with its last node marked as the end of a name. Names that share a beginning share the path down to it, so each node can also count how many names pass through it. A question about a beginning is then one walk down, one table lookup per typed letter, and the count is waiting at the node where the walk stops, however many names lie below.


## The tool

```java
public class TrieInsertAndSearch {
    public static long steps;                            // letters compared, or nodes stepped through

    // Member names built from a few common syllables, so many of them begin the same way.
    public static String[] names(int n, long seed) {
        String[] syl = {"mar", "san", "ka", "li", "jo", "an", "el", "ra", "de", "vi", "ti", "no", "su", "ha", "be"};
        String[] out = new String[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int parts = 2 + (int) ((x >>> 33) % 3);
            StringBuilder b = new StringBuilder();
            for (int p = 0; p < parts; p++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                int r = (int) ((x >>> 33) % 100);
                b.append(syl[r < 40 ? r % 3 : r % syl.length]);   // the first three syllables are the most common
            }
            out[i] = b.toString();
        }
        return out;
    }

    // The first try: at every keystroke, read every name to see whether it begins with what has been typed.
    public static int countByScanning(String[] names, String typed) {
        int count = 0;
        for (String s : names) {
            if (s.length() < typed.length()) { steps++; continue; }
            int k = 0;
            while (k < typed.length()) { steps++; if (s.charAt(k) != typed.charAt(k)) break; k++; }
            if (k == typed.length()) count++;
        }
        return count;
    }

    // The turn: a tree of letters. Each node has a table with a box for each of the 26 letters, holding the
    // number of the node that letter leads to, or 0 for none. A word is a path from the root (node 0).
    public static class Trie {
        public int[][] next;
        public boolean[] wordEnds;
        public int[] passing;                            // how many words go through this node
        public int used = 1;
        public Trie(int capacity) { next = new int[capacity][26]; wordEnds = new boolean[capacity]; passing = new int[capacity]; }
    }

    public static void insert(Trie t, String word) {
        int at = 0;
        t.passing[0]++;
        for (int k = 0; k < word.length(); k++) {
            int c = word.charAt(k) - 'a';
            steps++;
            if (t.next[at][c] == 0) t.next[at][c] = t.used++;
            at = t.next[at][c];
            t.passing[at]++;
        }
        t.wordEnds[at] = true;
    }

    // Walk down the letters of a prefix; -1 if the path falls off.
    public static int nodeOf(Trie t, String prefix) {
        int at = 0;
        for (int k = 0; k < prefix.length() && at >= 0; k++) {
            steps++;
            int nx = t.next[at][prefix.charAt(k) - 'a'];
            at = nx == 0 ? -1 : nx;
        }
        return at;
    }

    public static boolean search(Trie t, String word) {
        int at = nodeOf(t, word);
        return at >= 0 && t.wordEnds[at];
    }

    public static boolean startsWith(Trie t, String prefix) {
        return nodeOf(t, prefix) >= 0;
    }

    public static int countWithPrefix(Trie t, String prefix) {
        int at = nodeOf(t, prefix);
        return at < 0 ? 0 : t.passing[at];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 50_000;
        String[] members = names(n, 208_2026L);
        long letters = 0; for (String s : members) letters += s.length();
        Trie t = new Trie((int) letters + 1);
        steps = 0; for (String s : members) insert(t, s); long buildSteps = steps;

        long scanSteps = 0, trieSteps = 0, scanTotal = 0, trieTotal = 0;
        for (int q = 0; q < 200; q++) {                  // 200 searches, typed one keystroke at a time
            String target = members[(q * 7919) % n];
            for (int k = 1; k <= target.length(); k++) {
                String typed = target.substring(0, k);
                steps = 0; scanTotal += countByScanning(members, typed); scanSteps += steps;
                steps = 0; trieTotal += countWithPrefix(t, typed); trieSteps += steps;
            }
        }
        assert letters == 352_819 && t.used == 29_741 && buildSteps == 352_819;
        assert scanTotal == 3_424_841 && trieTotal == scanTotal && scanSteps == 86_356_431 && trieSteps == 6_367;
        assert countWithPrefix(t, "mar") == 9_059 && countWithPrefix(t, "marsan") == 1_517 && countWithPrefix(t, "q") == 0;
        assert search(t, members[0]) && !search(t, "q");

        Trie lc = new Trie(32);
        insert(lc, "apple");
        boolean a1 = search(lc, "apple"), a2 = search(lc, "app"), a3 = startsWith(lc, "app");
        insert(lc, "app");
        assert a1 && !a2 && a3 && search(lc, "app") && !startsWith(lc, "b");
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
| The members' names | new | `TrieInsertAndSearch.names` |
| The first try: compare every name at every keystroke | new | `TrieInsertAndSearch.countByScanning` |
| Add a name as a path, counting the names through each node | new | `TrieInsertAndSearch.insert` |
| Walk down the letters of a beginning | new | `TrieInsertAndSearch.nodeOf` |
| Is this whole name stored? | new | `TrieInsertAndSearch.search` |
| Does any name begin this way? | new | `TrieInsertAndSearch.startsWith` |
| How many names begin this way? | new | `TrieInsertAndSearch.countWithPrefix` |


## What it costs

Building the tree takes one step per letter of every name, 352,819 steps, and makes 29,741 nodes, because shared beginnings are stored once. After that the afternoon's keystrokes cost 6,367 steps, one per typed letter, against 86,356,431 by scanning, with the same counts. The price is memory: 26 boxes per node, mostly empty. A search box that kept the node from the last keystroke would need only one step per new letter.


## Where it came from

Storing words as paths in a tree of letters was described by René de la Briandais for searching files by keys of varying length. [label: documented] [src: R. de la Briandais, "File searching using variable length keys", Proceedings of the Western Joint Computer Conference, 1959]

Edward Fredkin named the structure a trie, from retrieval. [label: documented] [src: E. Fredkin, "Trie memory", Communications of the ACM 3(9), 1960]


## Unlocked

- LC 208 Implement Trie (Prefix Tree) · anchor
- LC 1032 Stream of Characters · structure
- LC 3093 Longest Common Suffix Queries · structure
- LC 1065 Index Pairs of a String · structure
- LC 2261 K Divisible Elements Subarrays · structure
- LC 588 Design In-Memory File System · structure
- LC 1166 Design File System · structure
- LC 1698 Number of Distinct Substrings in a String · structure
- LC 648 Replace Words · constraint
- LC 1233 Remove Sub-Folders from the Filesystem · constraint
- LC 3043 Find the Length of the Longest Common Prefix · constraint
- LC 676 Implement Magic Dictionary · constraint
- LC 820 Short Encoding of Words · constraint
- LC 3491 Phone Number Prefix · constraint
- LC 720 Longest Word in Dictionary · combo
- LC 3291 Minimum Number of Valid Strings to Form Target I · combo
- LC 3485 Longest Common Prefix of K Strings After Removal · combo
- LC 472 Concatenated Words · constraint
- LC 3213 Construct String with Minimum Cost · combo
- LC 3253 Construct String with Minimum Cost (Easy) · structure


## The hook

The website also keeps the members in a search tree, as in BST insert, and its shape depends on the order the names arrived in. Three names can make five different shapes. The web team wants to test every shape their tree code might meet, so they ask how many shapes there are for 19 names. Listing them all is hopeless. Is there a way to count them that splits the problem in two and counts each side the same way?
