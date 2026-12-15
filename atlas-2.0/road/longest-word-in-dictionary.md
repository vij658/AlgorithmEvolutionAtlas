---
stop: longest-word-in-dictionary
title: Longest word in dictionary
class: LongestWordInDictionary
builds_on: trie-insert-and-search stack
ideas: I-A0727
borrows:
status: draft
date: 2026-12-15
---

## The scene

The radio team's word game uses a list of 2,000 made-up words from the letters a to e, most of them short. A player must find the longest word that can be built one letter at a time, where every step along the way is also on the list: *a*, then *aa*, then *aaa*, and so on. If two words tie for length, the one that comes first in the alphabet wins. The state final uses a list of 200,000 words, and the judges want the answer before the players have theirs.


## In hand

- **Trie insert and search** (`TrieInsertAndSearch`): words kept as paths in a tree of letters, each node with 26 boxes and a mark where a word ends; walking down a word or a beginning.
- **Stack** (`StopStack`): places still to visit, taken from one end.
- From the radio masts, a search that marks what it reaches and never goes back.


## First try

Take each word in turn and check each of its shorter beginnings by reading the whole list until that beginning turns up. A word whose beginnings are all there is a candidate; keep the longest, and the first in the alphabet among equals.


## The wall

Every beginning costs a read of the list, and most of the list is read before a missing beginning is given up on. The 2,000-word list took 427,289 words compared to find *aaabe*. The work grows with the square of the list, so the state's 200,000 words would take about ten thousand times as long.


## The turn

Put every word in a trie first. A word can be built letter by letter exactly when every node on its path is marked as a word end. So walk the trie from the top with a stack, and step down only into children that are word ends; anything below a missing step is never visited. Take the letters in order from a to e, and the first node met at the greatest depth spells the answer, the longest buildable word and the first in the alphabet among its length.


## The tool

```java
public class LongestWordInDictionary {
    public static long steps;                            // letters compared or boxes looked at

    // The game's word list: n words of 1 to 9 letters from a to e, short words far more common than long ones.
    public static String[] words(int n, long seed) {
        String[] out = new String[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int len = 1 + Integer.numberOfTrailingZeros((int) (x >>> 33) | 256);
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < len; k++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                b.append((char) ('a' + (x >>> 33) % 5));
            }
            out[i] = b.toString();
        }
        return out;
    }

    public static boolean better(String w, String best) {
        return best == null || w.length() > best.length() || (w.length() == best.length() && w.compareTo(best) < 0);
    }

    // The first try: for every word, check each of its shorter beginnings by reading the whole list.
    public static String longestByReading(String[] list) {
        String best = null;
        for (String w : list) {
            boolean ok = true;
            for (int k = 1; k < w.length() && ok; k++) {
                String p = w.substring(0, k);
                boolean there = false;
                for (String s : list) { steps++; if (s.equals(p)) { there = true; break; } }
                ok = there;
            }
            if (ok && better(w, best)) best = w;
        }
        return best;
    }

    public static TrieInsertAndSearch.Trie trieOf(String[] list) {
        int letters = 1;
        for (String w : list) letters += w.length();
        TrieInsertAndSearch.Trie t = new TrieInsertAndSearch.Trie(letters);
        for (String w : list) TrieInsertAndSearch.insert(t, w);
        return t;
    }

    // A middle way: with the words in a trie, check each beginning of each word by walking down from the top.
    public static String longestBySearching(String[] list, TrieInsertAndSearch.Trie t) {
        String best = null;
        for (String w : list) {
            boolean ok = true;
            for (int k = 1; k < w.length() && ok; k++) ok = TrieInsertAndSearch.search(t, w.substring(0, k));
            if (ok && better(w, best)) best = w;
        }
        return best;
    }

    // The turn: walk the trie from the top, going down only into nodes where a word ends, letters in order a to e.
    // Every node reached is a word that can be built letter by letter; the first one met at the greatest depth is
    // the longest, and alphabetically the first of that length.
    public static String longest(TrieInsertAndSearch.Trie t) {
        int[] s = StopStack.newStack(t.used), depth = new int[t.used], up = new int[t.used];
        char[] letter = new char[t.used];
        int best = 0;
        StopStack.push(s, 0);
        while (!StopStack.isEmpty(s)) {
            int v = StopStack.pop(s);
            if (depth[v] > depth[best]) best = v;
            for (int c = 25; c >= 0; c--) {              // pushed backwards, so 'a' comes off the stack first
                steps++;
                int w = t.next[v][c];
                if (w != 0 && t.wordEnds[w]) { depth[w] = depth[v] + 1; up[w] = v; letter[w] = (char) ('a' + c); StopStack.push(s, w); }
            }
        }
        StringBuilder b = new StringBuilder();
        for (int v = best; v != 0; v = up[v]) b.append(letter[v]);
        return b.reverse().toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] a = {"w", "wo", "wor", "worl", "world"}, b = {"a", "banana", "app", "appl", "ap", "apply", "apple"};
        assert longest(trieOf(a)).equals("world") && longest(trieOf(b)).equals("apple");
        assert longestByReading(b).equals("apple") && longestBySearching(b, trieOf(b)).equals("apple");
        assert longest(trieOf(new String[] {"b", "ab"})).equals("b");
        String[] game = words(2_000, 2026L);
        TrieInsertAndSearch.Trie t = trieOf(game);
        steps = 0; String r1 = longestByReading(game); long reading = steps;
        TrieInsertAndSearch.steps = 0; String r2 = longestBySearching(game, t); long searching = TrieInsertAndSearch.steps;
        steps = 0; String r3 = longest(t); long walking = steps;
        assert r1.equals("aaabe") && r2.equals(r1) && r3.equals(r1) && TrieInsertAndSearch.countWithPrefix(t, r3) == 1;
        assert reading == 427_289 && searching == 3_173 && walking == 6_578;
        String[] state = words(200_000, 2027L);
        TrieInsertAndSearch.Trie st = trieOf(state);
        TrieInsertAndSearch.steps = 0; String s2 = longestBySearching(state, st); long ss = TrieInsertAndSearch.steps;
        steps = 0; String s3 = longest(st);
        assert s2.equals("baeeeeca") && s3.equals(s2) && ss == 373_532 && steps == 159_796 && st.used == 14_296;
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
| Adding a word to the trie | trie-insert-and-search | `TrieInsertAndSearch.insert` |
| Whether a beginning is a word | trie-insert-and-search | `TrieInsertAndSearch.search` |
| Words starting with given letters | trie-insert-and-search | `TrieInsertAndSearch.countWithPrefix` |
| Nodes still to visit | stack | `StopStack.newStack` |
| Adding a node | stack | `StopStack.push` |
| Taking the next node | stack | `StopStack.pop` |
| Whether any node is left | stack | `StopStack.isEmpty` |
| The game's word list | new | `LongestWordInDictionary.words` |
| Longer, or as long and earlier in the alphabet | new | `LongestWordInDictionary.better` |
| Reading the list for every beginning, for comparison | new | `LongestWordInDictionary.longestByReading` |
| The list as a trie | new | `LongestWordInDictionary.trieOf` |
| Searching the trie for every beginning | new | `LongestWordInDictionary.longestBySearching` |
| The walk through word ends only | new | `LongestWordInDictionary.longest` |


## What it costs

The walk checks the 26 boxes of each buildable word's node once. On the game's list that is 6,578 boxes, more than the 3,173 letters of searching the trie for every beginning, because short lists have few letters to save. On the state's list the walk looked at 159,796 boxes against 373,532 letters and found *baeeeeca*. Building the trie costs one step per letter and 26 boxes per node.


## Where it came from

Finding the longest word whose every prefix is also in the list, by walking a trie only through nodes that end a word, is a common programming exercise; I do not know who first set it. [label: unknown]


## Unlocked

- LC 1858 Longest Word With All Prefixes · anchor


## The hook

The race office has one more question about last year's finish list. For each runner, how many of those who crossed the line after them had predicted a faster time? The office already counts the out-of-order pairs for the whole list while merge sorting. Can the same sort keep a separate count for every runner?
