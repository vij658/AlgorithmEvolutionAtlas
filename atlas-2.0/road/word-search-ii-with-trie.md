---
stop: word-search-ii-with-trie
title: Word search II with trie
class: WordSearchIiWithTrie
builds_on: trie-insert-and-search backtracking
ideas: I-A0584
borrows: ArrayList, Arrays, Collections, HashSet, List
status: draft
date: 2026-12-15
---

## The scene

The puzzle tent's word hunt is a 12 by 12 board of letters and a list of 5,000 fair names to hunt for. A name counts as found if it can be spelled by starting on any square and stepping each time to a square touching it above, below, left or right, never using a square twice in one name. The tent wants the list of names on the board before the doors open, to check the players' answers. For the finals, the board is 30 by 30 and the list has 50,000 names.


## In hand

- **Backtracking** (`Backtracking`): `traceable` hunts for one word on a board, stepping from square to square and taking a step back the moment the next letter does not match.
- **Trie insert and search** (`TrieInsertAndSearch`): many words stored as one tree of letters, where words with the same beginning share a path, and each node counts the words passing through it.
- From the stops before, the habit of counting the squares a search steps onto.


## First try

Hunt for the names one at a time with the backtracking trace: for each name, try every square as a start and follow the letters, stepping back at the first mismatch. Each name is found or ruled out on its own, and a name found once need not be hunted again.


## The wall

It found 138 names on the 12 by 12 board, after 100,642 steps onto squares whose letter matched, and every one of the 5,000 hunts began by looking at all 144 squares, 720,000 starts in all. On the finals board the same hunt took 4,128,697 steps for 670 names. The names share their beginnings, so most of those steps are the same walk taken again: every name starting with *ka* walks the same squares to spell *ka*, once per name.


## The turn

Put every name into one trie, then hunt for all of them in a single backtracking search from each square. Walk the trie alongside the board: stepping onto a square, follow that square's letter from the current trie node. If no node is there, no name starts this way, so step back at once. When the node ends a name, write the name down. To avoid hunting for it again, take that name out of the counts along its path, and skip any node whose count has fallen to zero, since nothing left to find lies below it.


## The tool

```java
public class WordSearchIiWithTrie {
    public static long rounds;                           // squares stepped onto while a word could still be spelled
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The puzzle board: size x size letters. A few of the hunt words are laid down as wandering trails,
    // and the other squares get common letters.
    public static char[][] board(int size, String[] words, int laid, long start) {
        seed = start;
        String common = "aeinorstlmkjdvhbu";
        char[][] g = new char[size][size];
        for (char[] row : g) for (int c = 0; c < size; c++) row[c] = common.charAt(next(common.length()));
        for (int k = 0; k < laid; k++) {
            String w = words[next(words.length)];
            int r = next(size), c = next(size);
            boolean[][] used = new boolean[size][size];
            for (int i = 0; i < w.length(); i++) {
                g[r][c] = w.charAt(i);
                used[r][c] = true;
                int[][] ways = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                int pick = -1;
                for (int tries = 0; tries < 8 && pick < 0; tries++) {
                    int d = next(4), nr = r + ways[d][0], nc = c + ways[d][1];
                    if (nr >= 0 && nc >= 0 && nr < size && nc < size && !used[nr][nc]) pick = d;
                }
                if (pick < 0) break;
                r += ways[pick][0];
                c += ways[pick][1];
            }
        }
        return g;
    }

    // The first try: hunt for each word on its own with the backtracking trace.
    public static int foundOneByOne(char[][] g, String[] words) {
        java.util.HashSet<String> found = new java.util.HashSet<>();
        long before = Backtracking.tried;
        for (String w : words) if (!found.contains(w) && Backtracking.traceable(g, w)) found.add(w);
        rounds += Backtracking.tried - before;
        return found.size();
    }

    // The tool: put every word in one trie, then grow one backtracking search from every square, going on
    // only while the letters walked so far are still the start of some word, a path in the trie.
    // A word found is taken out of the counts, so branches with nothing left to find are skipped.
    public static java.util.List<String> findAll(char[][] g, String[] words) {
        int letters = 1;
        for (String w : words) letters += w.length();
        TrieInsertAndSearch.Trie t = new TrieInsertAndSearch.Trie(letters);
        String[] wordAt = new String[letters];
        for (String w : words) {
            if (TrieInsertAndSearch.search(t, w)) continue;
            TrieInsertAndSearch.insert(t, w);
            wordAt[TrieInsertAndSearch.nodeOf(t, w)] = w;
        }
        java.util.List<String> found = new java.util.ArrayList<>();
        boolean[][] onPath = new boolean[g.length][g[0].length];
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++) grow(g, t, 0, r, c, onPath, wordAt, found);
        return found;
    }

    static void grow(char[][] g, TrieInsertAndSearch.Trie t, int at, int r, int c, boolean[][] onPath, String[] wordAt, java.util.List<String> found) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || onPath[r][c]) return;
        int node = t.next[at][g[r][c] - 'a'];
        if (node == 0 || t.passing[node] == 0) return;    // no word left that starts this way
        rounds++;
        if (wordAt[node] != null) {
            found.add(wordAt[node]);
            int x = 0;                                     // take the word out of the counts along its path
            t.passing[0]--;
            for (char ch : wordAt[node].toCharArray()) { x = t.next[x][ch - 'a']; t.passing[x]--; }
            wordAt[node] = null;
        }
        onPath[r][c] = true;
        grow(g, t, node, r + 1, c, onPath, wordAt, found);
        grow(g, t, node, r - 1, c, onPath, wordAt, found);
        grow(g, t, node, r, c + 1, onPath, wordAt, found);
        grow(g, t, node, r, c - 1, onPath, wordAt, found);
        onPath[r][c] = false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        char[][] g = {"oaan".toCharArray(), "etae".toCharArray(), "ihkr".toCharArray(), "iflv".toCharArray()};
        java.util.List<String> f = findAll(g, new String[] {"oath", "pea", "eat", "rain", "oath"});
        java.util.Collections.sort(f);
        assert f.equals(java.util.Arrays.asList("eat", "oath"));
        assert foundOneByOne(g, new String[] {"oath", "pea", "eat", "rain"}) == 2;
        assert findAll(new char[][] {"ab".toCharArray()}, new String[] {"aba"}).isEmpty();
        String[] words = TrieInsertAndSearch.names(400, 5);
        char[][] b = board(8, words, 6, 5);
        assert findAll(b, words).size() == foundOneByOne(b, words);
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] sizes = {{12, 5000, 20}, {30, 50000, 120}};
        for (int[] s : sizes) {
            String[] words = TrieInsertAndSearch.names(s[1], 2041);
            char[][] g = board(s[0], words, s[2], 2042);
            rounds = 0;
            int slow = foundOneByOne(g, words);
            long slowSteps = rounds;
            rounds = 0;
            int fast = findAll(g, words).size();
            System.out.println(s[0] + " x " + s[0] + " board, " + s[1] + " words: one by one found " + slow + " (" + slowSteps
                + " steps), one trie search found " + fast + " (" + rounds + " steps)");
        }
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Hunt for one word on the board | backtracking | `Backtracking.traceable` |
| The list of fair names | trie-insert-and-search | `TrieInsertAndSearch.names` |
| Add a name to the trie | trie-insert-and-search | `TrieInsertAndSearch.insert` |
| Is a name already in the trie | trie-insert-and-search | `TrieInsertAndSearch.search` |
| The node where a name ends | trie-insert-and-search | `TrieInsertAndSearch.nodeOf` |
| The puzzle board | new | `WordSearchIiWithTrie.board` |
| First try: hunt one word at a time | new | `WordSearchIiWithTrie.foundOneByOne` |
| One trie-guided search from every square | new | `WordSearchIiWithTrie.findAll` |


## What it costs

Building the trie costs one step per letter of the list. The search then steps onto a square only while some name not yet found could still be spelled, so dead beginnings stop at the first square. The 12 by 12 board took 1,522 steps for the same 138 names, against 100,642, and the finals board 6,689 steps for 670 names, against 4,128,697. In the worst case, a board of one letter and names made of only that letter, the search still has to try many paths, but on real boards the trie cuts it short almost everywhere.


## Where it came from

Guiding a board search with the dictionary stored as a trie, squeezed into a word graph, is how fast Scrabble move generators work, as Andrew Appel and Guy Jacobson described in 1988 [label: documented] [src: Andrew Appel and Guy Jacobson, The world's fastest Scrabble program, Communications of the ACM, 1988]. The grid word hunt with a trie is a common exercise built on the same idea, with no recorded first author [label: folklore].


## Unlocked

- LC 212 Word Search II · anchor


## The hook

Between rounds, players at the puzzle tent ask for hints: the newest name on the list that starts with *ka* and ends with *ra*. A trie answers questions about beginnings in one walk, but this question is also about the ending, and the trie knows nothing about how words end. Hunting through every name that starts with *ka* is slow on a list of 50,000. Can one trie answer both ends at once?
