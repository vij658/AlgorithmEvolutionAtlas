---
stop: prefix-and-suffix-search
title: Prefix and suffix search
class: PrefixAndSuffixSearch
builds_on: trie-insert-and-search linked-list
ideas: I-A0735
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

Between rounds of the word hunt, players come to the puzzle tent's desk for hints. Each hint question gives a beginning and an ending, such as *ka* and *ra*, and the desk answers with the newest name on the list that has both, or says there is none. The list for the day has 5,000 names, in the order they were added, and the desk expects about 2,000 questions. For the finals the list grows to 20,000 names, and the questions keep coming at the same rate.


## In hand

- **Trie insert and search** (`TrieInsertAndSearch`): names stored as a tree of letters, so a question about a beginning is one walk down, and `countWithPrefix` reads how many names share it.
- **Linked list** (`StopLinkedList`): a table of short lists chosen by a remainder, the idea behind looking a key up in a step or two.
- From the word hunt, the fair's list of names, `TrieInsertAndSearch.names`.


## First try

Go down the list from the newest name and stop at the first one that starts and ends the right way. A question with an answer near the end of the list is quick. The trie cannot help with the ending: it can tell how many names start with *ka*, 832 of them on the day's list, but not which of those end with *ra*.


## The wall

Answering the day's 2,000 questions looked at 3,141,185 names, and on the finals list 7,348,908. A question with no answer, 390 of the day's 2,000, has to look at every name before it can say so. A walk down the trie by beginning still leaves hundreds or thousands of names to check one by one for their ending, 3,327 starting with *ka* on the finals list alone.


## The turn

Make the ending part of the beginning. For each name, take every ending of it, the empty one too, and put into the trie the ending, then a marker that no name contains, then the whole name. A name ending in *ra* and starting with *ka* now has a path that begins *ra*, marker, *ka*. A question walks its ending, the marker and its beginning, and lands on one node. Each node remembers the newest name that passed through it, so the answer is waiting there. The trie gets a 27th letter for the marker.


## The tool

```java
public class PrefixAndSuffixSearch {
    public static long rounds;                           // names looked at, or trie steps taken
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The players' hint questions: a beginning cut from one name on the list and an ending cut from another.
    public static String[][] questions(String[] names, int count, long start) {
        seed = start;
        String[][] q = new String[count][];
        for (int i = 0; i < count; i++) {
            String a = names[next(names.length)], b = names[next(names.length)];
            int pa = 1 + next(Math.min(4, a.length())), sb = 1 + next(Math.min(4, b.length()));
            q[i] = new String[] {a.substring(0, pa), b.substring(b.length() - sb)};
        }
        return q;
    }

    // The first try: go down the list from the newest name and stop at the first one with both ends.
    public static int newestByScanning(String[] names, String prefix, String suffix) {
        for (int i = names.length - 1; i >= 0; i--) {
            rounds++;
            if (names[i].startsWith(prefix) && names[i].endsWith(suffix)) return i;
        }
        return -1;
    }

    // The tool: a trie over 27 letters, the 27th a marker that no name contains. For each name, every
    // ending of it (the empty one too) goes in as ending, marker, whole name, and each node on the way
    // remembers the newest name that passed through it. A question walks ending, marker, beginning.
    public static class EndsTrie {
        public int[][] next = new int[1024][];
        public int[] newest = new int[1024];
        public int used = 1;
        EndsTrie() { next[0] = new int[27]; }
    }

    static final int MARK = 26;

    public static EndsTrie build(String[] names) {
        EndsTrie t = new EndsTrie();
        for (int i = 0; i < names.length; i++) {
            String w = names[i];
            for (int cut = 0; cut <= w.length(); cut++) {
                int at = 0;
                t.newest[0] = i;
                String key = w.substring(cut);
                for (int k = 0; k <= key.length() + w.length(); k++) {
                    int c = k < key.length() ? key.charAt(k) - 'a' : k == key.length() ? MARK : w.charAt(k - key.length() - 1) - 'a';
                    rounds++;
                    if (t.next[at][c] == 0) {
                        if (t.used == t.next.length) {
                            t.next = java.util.Arrays.copyOf(t.next, t.used * 2);
                            t.newest = java.util.Arrays.copyOf(t.newest, t.used * 2);
                        }
                        t.next[t.used] = new int[27];
                        t.next[at][c] = t.used++;
                    }
                    at = t.next[at][c];
                    t.newest[at] = i;
                }
            }
        }
        return t;
    }

    public static int newest(EndsTrie t, String prefix, String suffix) {
        int at = 0;
        String walk = suffix + "{" + prefix;              // '{' is the letter after z, the marker
        for (int k = 0; k < walk.length(); k++) {
            rounds++;
            at = t.next[at][walk.charAt(k) - 'a'];
            if (at == 0) return -1;
        }
        return t.newest[at];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] list = {"apple", "ample", "maple", "apply"};
        EndsTrie t = build(list);
        assert newest(t, "a", "e") == 1;
        assert newest(t, "ap", "y") == 3;
        assert newest(t, "", "ple") == 2;
        assert newest(t, "map", "") == 2;
        assert newest(t, "b", "") == -1 && newest(t, "a", "z") == -1;
        String[] names = TrieInsertAndSearch.names(2000, 8);
        EndsTrie big = build(names);
        for (String[] q : questions(names, 300, 8)) assert newest(big, q[0], q[1]) == newestByScanning(names, q[0], q[1]);
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int n : new int[] {5000, 20000}) {
            String[] names = TrieInsertAndSearch.names(n, 2043);
            String[][] qs = questions(names, 2000, 2044);
            TrieInsertAndSearch.Trie starts = new TrieInsertAndSearch.Trie(n * 13 + 1);
            for (String w : names) TrieInsertAndSearch.insert(starts, w);
            rounds = 0;
            int none = 0;
            for (String[] q : qs) if (newestByScanning(names, q[0], q[1]) < 0) none++;
            long scan = rounds;
            rounds = 0;
            EndsTrie t = build(names);
            long buildSteps = rounds;
            rounds = 0;
            for (String[] q : qs) newest(t, q[0], q[1]);
            System.out.println(n + " names, 2000 questions (" + none + " with no answer): scanning " + scan + " names; trie of "
                + t.used + " nodes built in " + buildSteps + " steps, answers in " + rounds + " steps; names starting ka: "
                + TrieInsertAndSearch.countWithPrefix(starts, "ka"));
        }
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The list of fair names | trie-insert-and-search | `TrieInsertAndSearch.names` |
| A trie of beginnings, to count the names starting a certain way | trie-insert-and-search | `TrieInsertAndSearch.insert` |
| How many names share a beginning | trie-insert-and-search | `TrieInsertAndSearch.countWithPrefix` |
| The players' hint questions | new | `PrefixAndSuffixSearch.questions` |
| First try: scan from the newest name | new | `PrefixAndSuffixSearch.newestByScanning` |
| Every ending, marker, whole name, with the newest at each node | new | `PrefixAndSuffixSearch.build` |
| Walk ending, marker, beginning | new | `PrefixAndSuffixSearch.newest` |


## What it costs

Building costs, for each name, one path per ending, each about twice the name's length: 500,309 steps and 180,065 nodes for the day's list, 1,984,623 steps and 481,079 nodes for the finals list. After that, a question costs only the letters in its ending and beginning plus one: 11,756 steps for the day's 2,000 questions and 11,939 for the finals, against millions of names scanned. The price is memory, a box for each of 27 letters at every node. A hash table keyed by every beginning and ending pair of each name is the other way to pay it.


## Where it came from

Storing every ending of a word so that questions about endings become questions about beginnings is the idea behind the suffix trie and suffix tree of Peter Weiner [label: documented] [src: Peter Weiner, Linear pattern matching algorithms, 14th Annual Symposium on Switching and Automata Theory, 1973]. Joining each ending to the whole word with a marker, to answer beginning and ending together, is a puzzle-solving trick with no recorded first author [label: folklore].


## Unlocked

- LC 745 Prefix and Suffix Search · anchor


## The hook

The fair's prize stall trades in tokens, and the exchange rates come in pairs: a gold token is worth 3 silver, a silver token 4 copper, a ribbon 2 gold. Visitors ask what one thing is worth in another, through any chain of rates. The groups of things that can be traded are exactly the circles of union-find. Could each thing also keep its worth relative to its group's root, so any rate can be read off?
