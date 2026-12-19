---
stop: open-the-lock-bfs
title: Open the lock BFS
class: OpenTheLockBfs
builds_on: linked-node
ideas: I-A0180
borrows:
status: draft
date: 2026-12-16
---

## The scene

A bicycle lock has four wheels of digits, and each wheel turns one step up or down, with 9 and 0 next to each other. The lock starts at 0000. Its maker warns that seven codes jam it for good if the wheels ever show them: 0100, 0900, 0010, 0090, 3000, 3100 and 3900. The owner knows the opening code is 4400 and wants the fewest single turns that reach it without ever showing a jamming code, because every turn takes a moment in the cold.


## In hand

From stop 26 (linked node) a web of points where each point keeps the list of points linked to it, and the breadth-first search that finds the distance from one point to every other point in that web, layer by layer.


## First try

Try every run of single turns of length one, then two, then three, and so on, stepping around the jamming codes, and stop at the first length where some run ends on 4400.


## The wall

Each turn has eight choices, so each extra turn multiplies the runs to try by nearly eight. Reaching 4400 takes 8 turns here, and the tries pile up to 3,221,266 even with the jamming codes cutting some runs short. Twelve turns would take hundreds of millions.


## The turn

There are only 10,000 codes, so link each code to the eight codes one turn away, leaving the jamming codes out. The fewest turns is then the distance from 0000 to 4400 in that web, and the breadth-first search from stop 26 finds every distance in one sweep, reaching each code once. It follows 79,892 links and finds the same 8 turns.


## The tool

```java
public class OpenTheLockBfs {
    public static long tries;                            // codes tried, so we can count the work

    // The code one turn away: wheel w (0 is the leftmost) turned one step up or down, 9 and 0 next to each other.
    public static int turn(int code, int w, int step) {
        int place = w == 0 ? 1000 : w == 1 ? 100 : w == 2 ? 10 : 1;
        int digit = code / place % 10;
        return code - digit * place + (digit + step + 10) % 10 * place;
    }

    // The first try: try every run of turns of length 1, then 2, then 3, and so on, never through a jamming
    // code, until some run ends on the opening code.
    public static int fewestTurnsByTrying(boolean[] dead, int target, int limit) {
        if (dead[0]) return -1;
        for (int length = 0; length <= limit; length++) if (reaches(0, length, dead, target)) return length;
        return -1;
    }

    private static boolean reaches(int code, int left, boolean[] dead, int target) {
        tries++;
        if (left == 0) return code == target;
        for (int w = 0; w < 4; w++)
            for (int step = -1; step <= 1; step += 2) {
                int next = turn(code, w, step);
                if (!dead[next] && reaches(next, left - 1, dead, target)) return true;
            }
        return false;
    }

    // The turn: the 10,000 codes are linked, each to the eight codes one turn away, with the jamming codes
    // left out. The fewest turns is the distance in that linked web, and a breadth-first search from 0000
    // finds every distance in one sweep.
    public static int fewestTurns(boolean[] dead, int target) {
        if (dead[0]) return -1;
        int[][] adj = new int[10_000][];
        for (int code = 0; code < 10_000; code++) {
            int[] near = new int[8];
            int k = 0;
            if (!dead[code])
                for (int w = 0; w < 4; w++)
                    for (int step = -1; step <= 1; step += 2) {
                        int next = turn(code, w, step);
                        if (!dead[next]) near[k++] = next;
                    }
            adj[code] = new int[k];
            System.arraycopy(near, 0, adj[code], 0, k);
        }
        LinkedNode.rounds = 0;
        int d = LinkedNode.distancesFrom(adj, 0)[target];
        tries = LinkedNode.rounds;
        return d;
    }

    public static boolean[] jamming(String... codes) {
        boolean[] dead = new boolean[10_000];
        for (String c : codes) dead[Integer.parseInt(c)] = true;
        return dead;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 752: dead ends 0201 0101 0102 1212 2002, target 0202, gives 6; dead end 8888, target 0009, gives 1;
        // every neighbour of 8888 dead and target 8888 gives -1.
        assert fewestTurns(jamming("0201", "0101", "0102", "1212", "2002"), 202) == 6;
        assert fewestTurnsByTrying(jamming("0201", "0101", "0102", "1212", "2002"), 202, 8) == 6;
        assert fewestTurns(jamming("8888"), 9) == 1;
        assert fewestTurns(jamming("8887", "8889", "8878", "8898", "8788", "8988", "7888", "9888"), 8888) == -1;
        assert fewestTurns(jamming("0000"), 8888) == -1;
        boolean[] dead = jamming("0100", "0900", "0010", "0090", "3000", "3100", "3900");
        tries = 0; int slow = fewestTurnsByTrying(dead, 4400, 12); long tried = tries;
        int fast = fewestTurns(dead, 4400); long linked = tries;
        assert slow == fast;
        assert slow == 8 && tried == 3_221_266 && linked == 79_892;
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
| Distances in a linked web, layer by layer | linked-node | `LinkedNode.distancesFrom` |
| One turn of one wheel | new | `OpenTheLockBfs.turn` |
| First try: runs of turns, longer and longer | new | `OpenTheLockBfs.fewestTurnsByTrying` |
| Link the codes, then search from 0000 | new | `OpenTheLockBfs.fewestTurns` |
| The jamming codes as a table | new | `OpenTheLockBfs.jamming` |


## What it costs

Building the web touches each of the 10,000 codes and its eight neighbours once, and the search follows each link at most once, so the work is fixed by the size of the lock, not by how far away the code is.


## Where it came from

Treating every state of a puzzle as a point and searching outward by distance is the standard breadth-first search on an implicit graph [label: folklore].


## Unlocked

- LC 752 Open the Lock · anchor


## The hook

A hiking map shows 26 junctions joined by one-way trails that only ever climb to a higher-numbered junction. The guide wants a list of every route from the trailhead, junction 0, to the summit, the last junction. Is there a way to walk them all without building each route from scratch?
