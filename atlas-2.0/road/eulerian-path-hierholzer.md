---
stop: eulerian-path-hierholzer
title: Eulerian path (Hierholzer)
class: EulerianPathHierholzer
builds_on: stack
ideas: I-A0359
borrows: Arrays, ArrayList, HashMap, HashSet, TreeSet
status: draft
date: 2026-12-15
---

## The scene

After the fair closes, the street sweeper has to drive along every lane between the 30 stalls exactly once. The lanes are one way, 400 of them, and some pairs of stalls have several. The sweeper may have to start at one particular stall, the one with one more lane out than in, and ends where the lanes run out. The city's market has 2,000,000 lanes between 5,000 stalls. The same office also books flights from a pile of tickets, lines up dominoes end to end, and writes the shortest code that tries every combination of a safe.


## In hand

- **Stack** (`StopStack`): a row of boxes touched at one end only; `newStack`, `push`, `pop`, `peek`, `isEmpty`, and `popAll`, which takes everything off the top, last in first.
- Through it, the **linked node** (`LinkedNode`), **recursion** (`Recursion`) and the **direct address table** (`DirectAddressTable`).


## First try

Start at the stall where the walk must begin and keep driving: at each stall take the first lane not yet swept, until there is none. It sweeps a lot quickly, but it stops at a stall whose lanes are all used, with 34 of the 400 lanes still unswept. A careful version keeps the walk so far and, when stuck too early, takes back the last lane and tries the next one instead.


## The wall

Taking lanes back and trying others does find a walk over all 400 lanes, but only after 36,175,658 tries, because a wrong turn early is found out only far later and every choice after it is tried again. The number of orders grows faster than any power of the lanes. For two million lanes, backtracking would never finish, and walking until stuck leaves lanes unswept with no way back to them.


## The turn

Getting stuck is not a mistake; it just happens early. Keep the stalls passed on a stack. If the stall on top still has an unswept lane, drive it and push where it leads. If not, that stall is finished: pop it onto the route and back up to the stall before, which may still have lanes to start a side loop. Every lane is driven once and every stall popped once per arrival, and a stall can only be finished after every loop through it. The route comes out last stall first, so a second stack turns it around.


## The tool

```java
public class EulerianPathHierholzer {
    public static long steps;                            // lanes tried or crossed
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // One-way lanes {from, to} between the stalls, drawn by a route that wanders the map, then shuffled,
    // so some walk crosses each lane exactly once.
    public static int[][] lanes(int stalls, int count, long start) {
        seed = start;
        int[][] l = new int[count][];
        int at = next(stalls);
        for (int i = 0; i < count; i++) {
            int to = next(stalls);
            l[i] = new int[] {at, to};
            at = to;
        }
        for (int i = count - 1; i > 0; i--) { int j = next(i + 1); int[] t = l[i]; l[i] = l[j]; l[j] = t; }
        return l;
    }

    // Lanes out of each stall, in rising order of where they lead: out[first[v] .. first[v + 1]).
    public static int[] firstOut(int stalls, int[][] lanes) {
        int[] first = new int[stalls + 1];
        for (int[] l : lanes) first[l[0] + 1]++;
        for (int v = 0; v < stalls; v++) first[v + 1] += first[v];
        return first;
    }

    public static int[] outTo(int[][] lanes) {
        long[] keyed = new long[lanes.length];
        for (int i = 0; i < lanes.length; i++) keyed[i] = (long) lanes[i][0] << 32 | lanes[i][1];
        java.util.Arrays.sort(keyed);
        int[] to = new int[lanes.length];
        for (int i = 0; i < lanes.length; i++) to[i] = (int) keyed[i];
        return to;
    }

    // Where the walk must begin: a stall with one more lane out than in, or else any stall with a lane out.
    public static int startStall(int stalls, int[][] lanes) {
        int[] balance = new int[stalls];
        for (int[] l : lanes) { balance[l[0]]++; balance[l[1]]--; }
        for (int v = 0; v < stalls; v++) if (balance[v] == 1) return v;
        return lanes.length == 0 ? 0 : lanes[0][0];
    }

    // The first try: start where the walk must, and keep taking the first unswept lane until there is none.
    public static int walkUntilStuck(int stalls, int[][] lanes) {
        int[] first = firstOut(stalls, lanes), to = outTo(lanes), used = first.clone();
        int at = startStall(stalls, lanes), swept = 0;
        while (used[at] < first[at + 1]) { steps++; swept++; at = to[used[at]++]; }
        return swept;
    }

    // The careful first try: take lanes in order, and when stuck with lanes left, take the last lane back
    // and try the next one. Gives up after a limit of steps; returns lanes in the best walk found.
    static boolean[] taken;
    static int bestDepth;

    public static int byBacktracking(int stalls, int[][] lanes, long limit) {
        int[] first = firstOut(stalls, lanes), to = outTo(lanes);
        taken = new boolean[lanes.length];
        bestDepth = 0;
        steps = 0;
        tryFrom(startStall(stalls, lanes), 0, first, to, lanes.length, limit);
        return bestDepth;
    }

    static boolean tryFrom(int at, int depth, int[] first, int[] to, int total, long limit) {
        bestDepth = Math.max(bestDepth, depth);
        if (depth == total) return true;
        for (int e = first[at]; e < first[at + 1]; e++) {
            if (taken[e]) continue;
            if (++steps > limit) return false;
            taken[e] = true;
            if (tryFrom(to[e], depth + 1, first, to, total, limit)) return true;
            taken[e] = false;
            if (steps > limit) return false;
        }
        return false;
    }

    // The turn (Hierholzer): walk unswept lanes, keeping the stalls passed on a stack. When the stall on
    // top has no lane left, it is finished: move it to the route and back up to the stall before. A dead
    // end only ever happens at the walk's true end, so the route comes out last stall first.
    public static int[] route(int stalls, int[][] lanes) {
        int[] first = firstOut(stalls, lanes), to = outTo(lanes), used = first.clone();
        int[] walk = StopStack.newStack(lanes.length + 1), done = StopStack.newStack(lanes.length + 1);
        StopStack.push(walk, startStall(stalls, lanes));
        while (!StopStack.isEmpty(walk)) {
            int at = StopStack.peek(walk);
            steps++;
            if (used[at] < first[at + 1]) StopStack.push(walk, to[used[at]++]);
            else StopStack.push(done, StopStack.pop(walk));
        }
        return StopStack.popAll(done);
    }

    // Reconstruct Itinerary: tickets {from, to}, starting at JFK, the route that reads first in
    // alphabetical order. Airports are numbered in alphabetical order, so smaller numbers come first.
    public static String[] itinerary(String[][] tickets) {
        java.util.TreeSet<String> names = new java.util.TreeSet<>();
        for (String[] t : tickets) { names.add(t[0]); names.add(t[1]); }
        String[] byNumber = names.toArray(new String[0]);
        java.util.HashMap<String, Integer> number = new java.util.HashMap<>();
        for (int i = 0; i < byNumber.length; i++) number.put(byNumber[i], i);
        int[][] lanes = new int[tickets.length][];
        for (int i = 0; i < tickets.length; i++) lanes[i] = new int[] {number.get(tickets[i][0]), number.get(tickets[i][1])};
        int n = byNumber.length;
        int[] first = firstOut(n, lanes);
        int[] to = outTo(lanes), used = first.clone();
        int[] walk = StopStack.newStack(tickets.length + 1), done = StopStack.newStack(tickets.length + 1);
        StopStack.push(walk, number.get("JFK"));
        while (!StopStack.isEmpty(walk)) {
            int at = StopStack.peek(walk);
            if (used[at] < first[at + 1]) StopStack.push(walk, to[used[at]++]);
            else StopStack.push(done, StopStack.pop(walk));
        }
        int[] r = StopStack.popAll(done);
        String[] out = new String[r.length];
        for (int i = 0; i < r.length; i++) out[i] = byNumber[r[i]];
        return out;
    }

    // Valid Arrangement of Pairs: order the pairs so each one starts where the one before ended.
    public static int[][] arrangement(int[][] pairs) {
        java.util.HashMap<Integer, Integer> number = new java.util.HashMap<>();
        java.util.ArrayList<Integer> value = new java.util.ArrayList<>();
        int[][] lanes = new int[pairs.length][];
        for (int i = 0; i < pairs.length; i++) {
            for (int s = 0; s < 2; s++) if (!number.containsKey(pairs[i][s])) { number.put(pairs[i][s], value.size()); value.add(pairs[i][s]); }
            lanes[i] = new int[] {number.get(pairs[i][0]), number.get(pairs[i][1])};
        }
        int[] r = route(value.size(), lanes);
        int[][] out = new int[pairs.length][];
        for (int i = 0; i < pairs.length; i++) out[i] = new int[] {value.get(r[i]), value.get(r[i + 1])};
        return out;
    }

    // Cracking the Safe: the shortest string holding every code of n digits from 0 to k - 1. Each code of
    // n - 1 digits is a stall, and a lane adds one digit; a route over every lane writes every code once.
    public static String crackSafe(int n, int k) {
        int stalls = 1;
        for (int i = 1; i < n; i++) stalls *= k;
        int[][] lanes = new int[stalls * k][];
        for (int v = 0; v < stalls; v++)
            for (int d = 0; d < k; d++) lanes[v * k + d] = new int[] {v, (v * k + d) % stalls};
        int[] r = route(stalls, lanes);
        StringBuilder b = new StringBuilder();
        if (n == 1) {                                    // one stall, every lane a loop: just write each digit
            for (int d = 0; d < k; d++) b.append((char) ('0' + d));
            return b.toString();
        }
        for (int i = 0; i < n - 1; i++) b.append('0');
        for (int i = 1; i < r.length; i++) b.append((char) ('0' + r[i] % k));
        return b.toString();
    }

    // ---- the checks (not part of the tool)
    static boolean coversEveryLaneOnce(int[][] lanes, int[] r) {
        if (r.length != lanes.length + 1) return false;
        java.util.HashMap<Long, Integer> left = new java.util.HashMap<>();
        for (int[] l : lanes) left.merge((long) l[0] << 32 | l[1], 1, Integer::sum);
        for (int i = 0; i + 1 < r.length; i++) {
            Integer c = left.get((long) r[i] << 32 | r[i + 1]);
            if (c == null || c == 0) return false;
            left.put((long) r[i] << 32 | r[i + 1], c - 1);
        }
        return true;
    }

    public static void selfCheck() {
        assert String.join(" ", itinerary(new String[][] {{"MUC", "LHR"}, {"JFK", "MUC"}, {"SFO", "SJC"}, {"LHR", "SFO"}}))
            .equals("JFK MUC LHR SFO SJC");
        assert String.join(" ", itinerary(new String[][] {{"JFK", "SFO"}, {"JFK", "ATL"}, {"SFO", "ATL"}, {"ATL", "JFK"}, {"ATL", "SFO"}}))
            .equals("JFK ATL JFK SFO ATL SFO");
        assert String.join(" ", itinerary(new String[][] {{"JFK", "KUL"}, {"JFK", "NRT"}, {"NRT", "JFK"}})).equals("JFK NRT JFK KUL");
        assert java.util.Arrays.deepEquals(arrangement(new int[][] {{5, 1}, {4, 5}, {11, 9}, {9, 4}}),
            new int[][] {{11, 9}, {9, 4}, {4, 5}, {5, 1}});
        for (int n = 1; n <= 3; n++)
            for (int k = 1; k <= 4; k++) {
                String s = crackSafe(n, k);
                int codes = (int) Math.pow(k, n);
                java.util.HashSet<String> seen = new java.util.HashSet<>();
                for (int i = 0; i + n <= s.length(); i++) seen.add(s.substring(i, i + n));
                assert s.length() == codes + n - 1 && seen.size() == codes;
            }
        for (long s = 1; s <= 30; s++) {
            int[][] l = lanes(3 + (int) (s % 7), 5 + (int) (s % 40), s);
            int stalls = 3 + (int) (s % 7);
            assert coversEveryLaneOnce(l, route(stalls, l));
            assert byBacktracking(stalls, l, 100_000_000L) == l.length;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int stalls = 30, count = 400;
        int[][] l = lanes(stalls, count, 2091);
        steps = 0;
        int stuck = walkUntilStuck(stalls, l);
        int found = byBacktracking(stalls, l, 200_000_000L);
        long tried = steps;
        steps = 0;
        int[] r = route(stalls, l);
        System.out.println(count + " lanes: walking until stuck swept " + stuck + "; backtracking reached " + found
            + " after " + tried + " tries; Hierholzer swept " + (r.length - 1) + " in " + steps + " steps (every lane once "
            + coversEveryLaneOnce(l, r) + ")");
        int[][] city = lanes(5000, 2_000_000, 2092);
        steps = 0;
        int[] big = route(5000, city);
        System.out.println("2000000 lanes between 5000 stalls: route of " + (big.length - 1) + " lanes in " + steps + " steps");
        System.out.println("safe with 4 digits from 0 to 9: " + crackSafe(4, 10).length() + " digits");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A new stack | stack | `StopStack.newStack` |
| Push a stall | stack | `StopStack.push` |
| Pop a finished stall | stack | `StopStack.pop` |
| The stall on top | stack | `StopStack.peek` |
| Is the walk empty | stack | `StopStack.isEmpty` |
| Take the route off, turned around | stack | `StopStack.popAll` |
| The lanes on the map | new | `EulerianPathHierholzer.lanes` |
| Where each stall's lanes begin | new | `EulerianPathHierholzer.firstOut` |
| Where each lane leads, in order | new | `EulerianPathHierholzer.outTo` |
| Where the walk must begin | new | `EulerianPathHierholzer.startStall` |
| First try: drive until stuck | new | `EulerianPathHierholzer.walkUntilStuck` |
| First try: take lanes back and retry | new | `EulerianPathHierholzer.byBacktracking` |
| Every lane once, by the stack | new | `EulerianPathHierholzer.route` |
| Reconstruct Itinerary | new | `EulerianPathHierholzer.itinerary` |
| Valid Arrangement of Pairs | new | `EulerianPathHierholzer.arrangement` |
| Cracking the Safe | new | `EulerianPathHierholzer.crackSafe` |


## What it costs

The stack swept all 400 lanes in 801 steps, against 36,175,658 tries for backtracking, and each lane was crossed exactly once. The two million lanes of the city took 4,000,001 steps: one push and one pop for each lane, plus the start. Sorting each stall's lanes by where they lead adds one sort, and with smallest first the route is the one that reads first in order, as the itinerary needs. The safe with 4 digits from 0 to 9 opens with a code of 10,003 digits.


## Where it came from

Euler showed in 1736 that the bridges of Königsberg cannot all be crossed once, and set out when such a walk exists [label: documented] [src: Leonhard Euler, Solutio problematis ad geometriam situs pertinentis, Commentarii academiae scientiarum Petropolitanae, 1741].

The method of walking until stuck and splicing in side loops was published after Carl Hierholzer's death by Christian Wiener [label: documented] [src: Carl Hierholzer, Ueber die Möglichkeit, einen Linienzug ohne Wiederholung und ohne Unterbrechung zu umfahren, Mathematische Annalen 6, 1873].

Running it with a stack and popping finished stalls onto the route is the usual programming form [label: folklore].


## Unlocked

- LC 332 Reconstruct Itinerary · anchor
- LC 2097 Valid Arrangement of Pairs · anchor
- LC 753 Cracking the Safe · structure


## The hook

The fair's volunteers are organised as a family tree of 100,000 people, each with one supervisor, up to the director. Two volunteers with a dispute go to the nearest supervisor they share. Walking both up one level at a time can take thousands of steps on a long chain, for each of 100,000 disputes. Can each volunteer keep a few shortcuts up the tree, so that the shared supervisor is found in a handful of jumps?
