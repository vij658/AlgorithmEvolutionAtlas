---
stop: word-ladder-bfs
title: Word ladder BFS
class: WordLadderBfs
builds_on: linked-node
ideas: I-A0179
borrows: Arrays HashMap
status: draft
date: 2026-12-15
---

## The scene

The second round of the radio team's word game is a ladder. The list has 1,500 made-up words of six letters from a to e. A player gets a start word and an end word, and may change one letter at a time, each step landing on a word from the list. The fewest steps wins. The judges want the true fewest before the players start, and for the hardest pair on the list. The state final uses 50,000 words of seven letters, with the same rules.


## In hand

- **Linked node** (`LinkedNode`): items joined by links; lists of neighbours built from pairs; a chain of names spelled out in order.
- Through it, the **direct-address table** and **index arithmetic**: a row of boxes used as a queue, with one finger at the front and one at the back.
- From the radio masts, a search that marks each place the first time it is reached.


## First try

Link every pair of words that differ in exactly one letter by comparing the pair letter by letter. Then try every chain of changes from the start word, never reusing a word within one chain, first all chains of one step, then of two, and so on, until a chain reaches the end word.


## The wall

Comparing every pair took 1,124,250 comparisons for the 1,500 words. The chains are worse: the hardest pair needs 18 steps, and trying chains of each length in turn took 1,154,316 words visited, since the same words are reached again along countless different chains. Each extra step multiplies the chains.


## The turn

Find the links by changing each letter of each word to every other letter and looking the result up in a table of the words: six letters times four changes per word. Then search level by level from the start word, with a row of boxes as the queue. Each word goes into the queue once, with its distance and the word it was reached from. All words one step away come off before any word two steps away, so the first time the end word comes off the queue, its distance is the fewest changes, and following the reached-from words back spells the ladder.


## The tool

```java
import java.util.Arrays;
import java.util.HashMap;

public class WordLadderBfs {
    public static long steps;                            // words looked at or letters tried

    // n different made-up words of 'len' letters from the first 'k' letters of the alphabet.
    public static String[] words(int n, int len, int k, long seed) {
        HashMap<String, Integer> seen = new HashMap<>();
        String[] out = new String[n];
        long x = seed;
        int have = 0;
        while (have < n) {
            char[] w = new char[len];
            for (int i = 0; i < len; i++) { x = x * 6364136223846793005L + 1442695040888963407L; w[i] = (char) ('a' + (x >>> 33) % k); }
            String s = new String(w);
            if (seen.putIfAbsent(s, have) == null) out[have++] = s;
        }
        return out;
    }

    public static boolean oneApart(String a, String b) {
        int diff = 0;
        for (int i = 0; i < a.length() && diff < 2; i++) if (a.charAt(i) != b.charAt(i)) diff++;
        return diff == 1;
    }

    // The links by comparing every pair of words letter by letter.
    public static int[][] linksByComparing(String[] list) {
        int n = list.length, m = 0;
        int[][] pairs = new int[16][];
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                steps++;
                if (!oneApart(list[i], list[j])) continue;
                if (m == pairs.length) pairs = Arrays.copyOf(pairs, 2 * m);
                pairs[m++] = new int[] {i, j};
            }
        return LinkedNode.joined(n, Arrays.copyOf(pairs, m));
    }

    // The links by changing each letter of each word to every other letter of the alphabet and looking the result up.
    public static int[][] links(String[] list, String alphabet) {
        int n = list.length, m = 0;
        HashMap<String, Integer> at = new HashMap<>();
        for (int i = 0; i < n; i++) at.put(list[i], i);
        int[][] pairs = new int[16][];
        for (int i = 0; i < n; i++) {
            char[] w = list[i].toCharArray();
            for (int p = 0; p < w.length; p++) {
                char keep = w[p];
                for (int c = 0; c < alphabet.length(); c++) {
                    if (alphabet.charAt(c) == keep) continue;
                    steps++;
                    w[p] = alphabet.charAt(c);
                    Integer j = at.get(new String(w));
                    if (j != null && j > i) {
                        if (m == pairs.length) pairs = Arrays.copyOf(pairs, 2 * m);
                        pairs[m++] = new int[] {i, j};
                    }
                }
                w[p] = keep;
            }
        }
        return LinkedNode.joined(n, Arrays.copyOf(pairs, m));
    }

    // The first try: try every chain of changes up to a given length, never reusing a word within one chain,
    // allowing one more step each time until the end word is reached.
    public static int stepsByTrying(int[][] adj, int from, int to, int most) {
        boolean[] onChain = new boolean[adj.length];
        for (int limit = 0; limit <= most; limit++)
            if (tryChains(adj, from, to, limit, onChain)) return limit;
        return -1;
    }

    public static boolean tryChains(int[][] adj, int v, int to, int left, boolean[] onChain) {
        steps++;
        if (v == to) return true;
        if (left == 0) return false;
        onChain[v] = true;
        for (int w : adj[v]) if (!onChain[w] && tryChains(adj, w, to, left - 1, onChain)) { onChain[v] = false; return true; }
        onChain[v] = false;
        return false;
    }

    // The turn: search level by level from the start word, with a row of boxes as the queue. Each word is put in the
    // queue once, with its distance and the word it was reached from. The first time the end word comes off the
    // queue, its distance is the fewest changes. Returns the ladder as a chain of words, or null.
    public static LinkedNode.Node ladder(int[][] adj, String[] list, int from, int to, int[] distance) {
        int n = adj.length;
        int[] queue = new int[n], cameFrom = new int[n];
        Arrays.fill(distance, -1);
        int head = 0, tail = 0;
        queue[tail++] = from;
        distance[from] = 0;
        while (head < tail) {
            int v = queue[head++];
            steps++;
            if (v == to) break;
            for (int w : adj[v])
                if (distance[w] < 0) { distance[w] = distance[v] + 1; cameFrom[w] = v; queue[tail++] = w; }
        }
        if (distance[to] < 0) return null;
        LinkedNode.Node chain = null;
        for (int v = to; ; v = cameFrom[v]) { chain = new LinkedNode.Node(list[v], chain); if (v == from) break; }
        return chain;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] ex = {"hit", "hot", "dot", "dog", "lot", "log", "cog"};
        int[][] a = links(ex, "abcdefghijklmnopqrstuvwxyz");
        int[] d = new int[7];
        LinkedNode.Node lad = ladder(a, ex, 0, 6, d);
        assert d[6] == 4 && LinkedNode.spelled(lad).equals("hit hot dot dog cog") && stepsByTrying(a, 0, 6, 10) == 4;
        String[] noCog = {"hit", "hot", "dot", "dog", "lot", "log"};
        assert ladder(links(noCog, "abcdefghijklmnopqrstuvwxyz"), noCog, 0, 3, new int[6]) != null;
        String[] gene = {"AACCGGTT", "AACCGGTA", "AACCGCTA", "AAACGGTA"};
        assert ladder(links(gene, "ACGT"), gene, 0, 3, d) != null && d[3] == 2;
        String[] game = words(1_500, 6, 5, 2026L);
        steps = 0; int[][] g1 = linksByComparing(game); long comparing = steps;
        steps = 0; int[][] g2 = links(game, "abcde"); long changing = steps;
        int edges = 0;
        for (int[] r : g2) edges += r.length;
        assert edges == Arrays.stream(g1).mapToInt(r -> r.length).sum();
        int far = 0;
        int[] dist = new int[1_500];
        ladder(g2, game, 0, 1, dist);
        for (int v = 0; v < 1_500; v++) if (dist[v] > dist[far]) far = v;
        steps = 0; LinkedNode.Node best = ladder(g2, game, 0, far, dist); long bfs = steps;
        steps = 0; int tried = stepsByTrying(g2, 0, far, 40); long trying = steps;
        assert comparing == 1_124_250 && changing == 36_000 && edges / 2 == 1_717 && dist[far] == 18 && tried == 18;
        assert bfs == 1_220 && trying == 1_154_316 && LinkedNode.spelled(best).startsWith("cbddda ceddda") && LinkedNode.spelled(best).endsWith("aedbdd");
        String[] state = words(50_000, 7, 5, 2027L);
        steps = 0; int[][] s = links(state, "abcde"); long sl = steps;
        int[] sd = new int[50_000];
        ladder(s, state, 0, 1, sd);
        int sf = 0, reached = 0;
        for (int v = 0; v < 50_000; v++) { if (sd[v] > sd[sf]) sf = v; if (sd[v] >= 0) reached++; }
        steps = 0; ladder(s, state, 0, sf, sd);
        assert sl == 1_400_000 && reached == 49_890 && sd[sf] == 8 && steps == 49_879;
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
| Lists of neighbours from pairs of words | linked-node | `LinkedNode.joined` |
| The ladder as a chain of words, spelled out | linked-node | `LinkedNode.spelled` |
| The game's word list | new | `WordLadderBfs.words` |
| Whether two words differ in one letter | new | `WordLadderBfs.oneApart` |
| Links by comparing every pair, for comparison | new | `WordLadderBfs.linksByComparing` |
| Links by changing one letter and looking it up | new | `WordLadderBfs.links` |
| Trying every chain, one step longer each time, for comparison | new | `WordLadderBfs.stepsByTrying` |
| One round of trying chains | new | `WordLadderBfs.tryChains` |
| The fewest changes, level by level, as a ladder | new | `WordLadderBfs.ladder` |


## What it costs

Finding the links took 36,000 lookups for the game's list instead of 1,124,250 comparisons, and 1,400,000 for the state's 50,000 words. The search takes each word off the queue at most once: 1,220 for the game's hardest pair instead of 1,154,316. On the state's list, 49,890 words can be reached from the first word, the farthest 8 steps away. The table and the queue each hold every word once.


## Where it came from

The word ladder puzzle was published by Lewis Carroll, who called it Doublets. [label: documented] [src: Lewis Carroll, Doublets: A Word-Puzzle, Macmillan, 1879]

Searching level by level from the start, so the first time a place is reached is along a shortest route, was described by Moore for finding the shortest path through a maze. [label: documented] [src: E. F. Moore, The shortest path through a maze, Proceedings of the International Symposium on the Theory of Switching, Harvard University Press, 1959]


## Unlocked

- LC 127 Word Ladder · anchor
- LC 433 Minimum Genetic Mutation · structure
- LC 126 Word Ladder II · combo


## The hook

The radio team is planning a new backcountry network shaped like a tree: masts joined by links with no loops. One mast must be the hub, and the team wants the hub that makes the longest chain of relays from it as short as possible. Searching from every mast in turn would work. Can the leaves be peeled away instead, layer by layer, until only the middle is left?
