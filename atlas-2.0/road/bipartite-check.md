---
stop: bipartite-check
title: Bipartite check
class: BipartiteCheck
builds_on: linked-node
ideas: I-A0268
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The winter fair ends with a tug of war, and 80 people have signed up. On the sign-up sheet, 100 pairs of them have asked to be kept apart: neighbours mid-feud, rival bakers, two siblings who never stop arguing. The organisers want two teams with every one of those pairs on opposite sides, and they want to know quickly whether such a split exists at all, because one more request can make it impossible. On the day itself, the full fair has 800 people and 1,000 pairs.


## In hand

- **Linked node** (`LinkedNode`): people joined by links, kept as a row of rows (`LinkedNode.joined`), so everyone a person must be kept apart from is read in one sweep.
- From the same stop, the queue walk: start from one person, put each partner not yet reached at the back, and take people from the front, so the walk spreads outward level by level.
- **The row of boxes**, through the stops before: one box per person for a mark such as a team.


## First try

Go down the sheet in order. Put each person on the first team that keeps all of their partners further up the sheet on the other side. When someone fits neither team, go back to the person before and switch their team, and so on further back if that fails too. With two teams this is a search over choices, and the checks guarantee any answer it gives is right.


## The wall

On the 80-person sheet the search tried 129,198 team choices before it found a split. Add one more pair that makes a split impossible, and it tried 1,006,718 before it could say no, because no must mean every choice has failed. On the full fair's 800 people it gave up after 200,000,000 choices without an answer either way. A choice that goes wrong early is only found out much later, so the search keeps undoing work it did long ago.


## The turn

Only the first person in each group is a real choice. Put that person on team 0, and every partner is forced onto team 1, every partner of those back onto team 0, and so on. Walk outward with a queue, giving each newly reached person the other team from whoever reached them. If a link ever joins two people already on the same team, that is a clash: a ring of odd length, which no split can satisfy. If no clash appears, the teams are a valid split. Each link is looked at twice, once from each end.


## The tool

```java
public class BipartiteCheck {
    public static long rounds;                           // team choices tried, or links looked at
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The fair's list: n people, each secretly on one of two teams, and pairs who asked to be apart,
    // always one from each secret team. With clash set, one extra pair joins two partners of the same person, who are on the same team.
    public static int[][] keepApart(int n, int pairs, long start, boolean clash) {
        seed = start;
        int[] hidden = new int[n];
        for (int i = 0; i < n; i++) hidden[i] = next(2);
        int[][] links = new int[pairs + (clash ? 1 : 0)][];
        int made = 0;
        while (made < pairs) {
            int a = next(n), b = next(n);
            if (hidden[a] != hidden[b]) links[made++] = new int[] {a, b};
        }
        if (clash) {
            // Pick someone y with two partners x and z: x and z are on the same team, so a pair x, z clashes.
            while (true) {
                int k = next(pairs), y = links[k][0], x = links[k][1], z = -1;
                for (int[] e : links) if (e != null && e[0] == y && e[1] != x) { z = e[1]; break; }
                if (z >= 0) { links[made] = new int[] {x, z}; break; }
            }
        }
        return links;
    }

    // The first try: place people in list order, each on the first team that keeps every earlier
    // partner on the other side; when someone fits neither team, go back and change an earlier choice.
    public static int[] byTrying(int[][] adj, long budget) {
        int[] side = new int[adj.length];
        java.util.Arrays.fill(side, -1);
        return place(adj, side, 0, budget) ? side : null;
    }

    static boolean place(int[][] adj, int[] side, int i, long budget) {
        if (i == adj.length) return true;
        for (int team = 0; team < 2; team++) {
            if (rounds >= budget) return false;
            rounds++;
            boolean fits = true;
            for (int j : adj[i]) if (j < i && side[j] == team) { fits = false; break; }
            if (!fits) continue;
            side[i] = team;
            if (place(adj, side, i + 1, budget)) return true;
            side[i] = -1;
        }
        return false;
    }

    // The tool: the first person of each group goes on team 0, and from there every team is forced.
    // Walk outward with a queue; each partner goes on the other team from the one who reached them.
    // A partner already on the same team is a clash, and then no split exists.
    public static int[] twoTeams(int[][] adj) {
        int n = adj.length;
        int[] side = new int[n], queue = new int[n];
        java.util.Arrays.fill(side, -1);
        for (int s = 0; s < n; s++) {
            if (side[s] != -1) continue;
            side[s] = 0;
            int front = 0, back = 0;
            queue[back++] = s;
            while (front < back) {
                int v = queue[front++];
                for (int w : adj[v]) {
                    rounds++;
                    if (side[w] == -1) { side[w] = 1 - side[v]; queue[back++] = w; }
                    else if (side[w] == side[v]) return null;
                }
            }
        }
        return side;
    }

    // How many groups the pairs split people into: each group's first person could start on either
    // team, so a list that can be split has 2 to the power of this many splits.
    public static int groups(int[][] adj) {
        int[] seen = new int[adj.length], queue = new int[adj.length];
        int count = 0;
        for (int s = 0; s < adj.length; s++) {
            if (seen[s] == 1) continue;
            count++;
            seen[s] = 1;
            int front = 0, back = 0;
            queue[back++] = s;
            while (front < back) for (int w : adj[queue[front++]]) if (seen[w] == 0) { seen[w] = 1; queue[back++] = w; }
        }
        return count;
    }

    // ---- the checks (not part of the tool)
    static boolean valid(int[][] links, int[] side) {
        for (int[] e : links) if (side[e[0]] == side[e[1]]) return false;
        return true;
    }

    public static void selfCheck() {
        int[][] square = LinkedNode.joined(4, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 0}});
        int[] s = twoTeams(square);
        assert s != null && s[0] == s[2] && s[1] == s[3] && s[0] != s[1];
        int[][] triangle = LinkedNode.joined(3, new int[][] {{0, 1}, {1, 2}, {2, 0}});
        assert twoTeams(triangle) == null;
        assert byTrying(triangle, 1000) == null;
        assert groups(LinkedNode.joined(5, new int[][] {{0, 1}, {3, 4}})) == 3;
        int[][] links = keepApart(30, 40, 7, false);
        int[][] adj = LinkedNode.joined(30, links);
        assert valid(links, twoTeams(adj));
        int[] t = byTrying(adj, Long.MAX_VALUE);
        assert t != null && valid(links, t);
        assert twoTeams(LinkedNode.joined(30, keepApart(30, 40, 7, true))) == null;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int n : new int[] {40, 60, 80}) {
            for (boolean clash : new boolean[] {false, true}) {
                int[][] links = keepApart(n, n * 5 / 4, 2029, clash);
                int[][] adj = LinkedNode.joined(n, links);
                rounds = 0;
                int[] tried = byTrying(adj, 200_000_000L);
                long tries = rounds;
                rounds = 0;
                int[] fast = twoTeams(adj);
                System.out.println(n + " people, " + links.length + " pairs, clash " + clash + ": trying " + tries
                    + (tried == null ? " (no split)" : " (split)") + ", walking " + rounds
                    + (fast == null ? " (no split)" : " (split)") + ", groups " + groups(adj));
            }
        }
        for (int n : new int[] {800, 200_000}) {
            for (boolean clash : new boolean[] {false, true}) {
                int[][] links = keepApart(n, n * 5 / 4, 2030, clash);
                int[][] adj = LinkedNode.joined(n, links);
                rounds = 0;
                int[] fast = twoTeams(adj);
                long walk = rounds;
                String tryNote = "";
                if (n == 800) { rounds = 0; int[] tr = byTrying(adj, 200_000_000L); tryNote = ", trying " + rounds + (tr == null ? " (no split or gave up)" : " (split)"); }
                int on0 = 0;
                if (fast != null) for (int x : fast) on0 += 1 - x;
                System.out.println(n + " people, " + links.length + " pairs, clash " + clash + ": walking " + walk
                    + (fast == null ? " (no split)" : " (split, team 0 has " + on0 + ")") + tryNote + ", groups " + groups(adj));
            }
        }
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| People and their keep-apart partners as a row of rows | linked-node | `LinkedNode.joined` |
| The fair's sign-up sheet, with or without a clash | new | `BipartiteCheck.keepApart` |
| The first try: place people in order and back up when stuck | new | `BipartiteCheck.byTrying` |
| Forced teams by walking outward with a queue | new | `BipartiteCheck.twoTeams` |
| How many groups the pairs make | new | `BipartiteCheck.groups` |


## What it costs

The walk looks at each link twice and handles each person once, so the work is people plus twice the pairs. The 80-person sheet took 200 looks, against 129,198 team choices by trying. The full fair of 800 people took 2,000 looks and gave team 0 415 people, where trying gave up after 200 million. A clash usually ends the walk early: 291 looks on the full fair. For a state league of 200,000 people and 250,000 pairs, the walk takes 500,000 looks and finds 18,578 separate groups, so there are 2 to the power 18,578 different splits.


## Where it came from

Graphs whose points split into two sides with every edge crossing between them are called bipartite. Dénes König's 1936 book, the first textbook on graph theory, showed that a graph has such a split exactly when it has no ring of odd length [label: documented] [src: Dénes König, Theorie der endlichen und unendlichen Graphen, 1936].

Colouring by a breadth-first walk, giving each neighbour the other colour and stopping at a clash, has no single author. It appears in graph algorithm textbooks as a standard use of the walk [label: folklore].


## Unlocked

- LC 785 Is Graph Bipartite? · anchor
- LC 886 Possible Bipartition · structure
- LC 2493 Divide Nodes Into the Maximum Number of Groups · combo
- LC 3373 Maximize the Number of Target Nodes After Connecting Trees II · combo
- LC 3710 Maximum Partition Factor · combo


## The hook

After the tug of war, the crowd moves through the fair's marquees. Walking inside a marquee is free, but crossing from one marquee to the next costs a ticket at the flap. The organisers want the fewest tickets from the gate to the stage. A plain queue walk counts steps, not tickets, and a heap feels like too much when every step costs either nothing or one. Is there something lighter in between?
