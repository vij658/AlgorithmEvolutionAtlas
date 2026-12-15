---
stop: linked-node
title: Linked node
class: LinkedNode
builds_on: index-arithmetic grid-of-boxes direct-address-table
ideas: I-L0048 I-L0052 I-W0006 I-W0007 I-A0161 I-A0263 I-A0277
borrows:
status: draft
date: 2026-12-15
---

## The scene

The secretary's membership list holds 12,000 names in joining order, and a member from 1995 was left off by mistake. Her name belongs in the middle, after the 6,000th name. The club's records also say who brought in whom: the founder brought three friends, each of them brought three, and so on down the years. The treasurer has a question about that too. Two members have never met; how many introductions apart are they, and through whom? Both questions are about the same thing: items that do not sit side by side but know where the next one is.

## In hand

Grid of boxes gave you a row of rows, a box that holds a whole row. Index arithmetic taught you that a box number is a number you can compute with, so a square at row r and column c of a maze can be called r times the width plus c, and `reversed` turns a row round. Direct-address table gave you a row of marks keyed by a small number, which answers in one look whether something has been seen. Every structure so far has been a row: items in boxes numbered 0, 1, 2, one after another.

## First try

The list is a row of 12,000 boxes, so make room. Start from the last name and move each name one box on, down to box 6,000, then write the missing name into box 6,000. The list is right and in order.

## The wall

That one name cost 6,000 moves, and the next late name costs about as many again. A row keeps its items side by side, which is what makes box k quick to find, and it is also what makes squeezing an item between two others expensive: everything after the gap has to shift. The introductions are worse. A member can know many others, and there is no order in which to lay members side by side so that everyone each of them knows sits next to them.

## The turn

Stop keeping the order by position. Let each name carry, along with itself, the address of the name that comes next: a node, holding a value and a reference. The list is then the first node, and you read it by following the references until one of them is empty. To put a name after some node, make a new node that points where that node pointed, then point that node at the new one: two changes, wherever in the list it is. Taking a name out is one change, the node before skipping over it. The price is that there is no box number any more, so reaching the 6,000th name means following 6,000 links. You pay at the place you are standing, not for the whole list.

Now let a node carry many references instead of one, and you have a graph: members joined by introductions. Keep it as a row of rows, box v holding every member joined to v, so the neighbours of anyone are read in one sweep. To measure distances, walk outward from one member with a queue: a row read at the front and written at the back, so whoever joined the queue first leaves it first. Take the member at the front, and put each neighbour not yet marked at the back, marking it with a distance one more. Everyone at distance 1 leaves the queue before anyone at distance 2, so the first time a member is reached is by a shortest chain of introductions. Remember who reached whom, walk back from the goal, and turn that row round to read the path.

## The tool

```java
public class LinkedNode {
    public static long rounds;                           // names moved, links followed or changed

    // One member on the list: a name, and the address of whoever comes next. null means the end.
    public static class Node {
        public String name;
        public Node next;
        public Node(String name, Node next) { this.name = name; this.next = next; }
    }

    // The first try: the list is a row of boxes, so a name squeezed in at box at pushes every later name one box on.
    public static int insertByShifting(String[] row, int used, int at, String name) {
        for (int i = used; i > at; i--) {
            rounds++;
            row[i] = row[i - 1];
        }
        row[at] = name;
        return used + 1;
    }

    // With links: make a node that points where before pointed, then point before at it. Two changes, wherever it is.
    public static Node insertAfter(Node before, String name) {
        rounds += 2;
        Node added = new Node(name, before.next);
        before.next = added;
        return added;
    }

    // Taking a node out is one change: the one before skips over it.
    public static void removeAfter(Node before) {
        rounds++;
        if (before.next != null) before.next = before.next.next;
    }

    // The price of links: to reach the k-th node you follow k links from the front.
    public static Node nodeAt(Node head, int k) {
        Node at = head;
        for (int i = 0; i < k; i++) { rounds++; at = at.next; }
        return at;
    }

    public static Node chainOf(String[] names) {
        Node head = null;
        for (int i = names.length - 1; i >= 0; i--) head = new Node(names[i], head);
        return head;
    }

    public static String spelled(Node head) {
        StringBuilder out = new StringBuilder();
        for (Node at = head; at != null; at = at.next) out.append(at.name).append(at.next == null ? "" : " ");
        return out.toString();
    }

    // Many links per node is a graph. Keep it as a row of rows: box v holds every node joined to v.
    // Count each node's links first, so each inner row can be made the right size.
    public static int[][] joined(int n, int[][] links) {
        int[] degree = new int[n];
        for (int[] e : links) { degree[e[0]]++; degree[e[1]]++; }
        int[][] adj = new int[n][];
        for (int v = 0; v < n; v++) adj[v] = new int[degree[v]];
        int[] filled = new int[n];
        for (int[] e : links) {
            adj[e[0]][filled[e[0]]++] = e[1];
            adj[e[1]][filled[e[1]]++] = e[0];
        }
        return adj;
    }

    // A star: the middle node is on every link, so it is the node the first two links share.
    public static int starCentre(int[][] links) {
        int a = links[0][0], b = links[0][1];
        return a == links[1][0] || a == links[1][1] ? a : b;
    }

    // Breadth-first: a queue in a row, read at front, written at back, and a table of marks so nobody joins twice.
    // Everyone at distance d leaves the queue before anyone at distance d + 1, so the first visit is a shortest one.
    public static int[] distancesFrom(int[][] adj, int start) {
        int n = adj.length;
        int[] dist = new int[n];
        for (int v = 0; v < n; v++) dist[v] = -1;        // -1 marks a node not yet reached
        int[] queue = new int[n];
        int front = 0, back = 0;
        queue[back++] = start;
        dist[start] = 0;
        while (front < back) {
            int v = queue[front++];
            for (int w : adj[v]) {
                rounds++;
                if (dist[w] == -1) {
                    dist[w] = dist[v] + 1;
                    queue[back++] = w;
                }
            }
        }
        return dist;
    }

    // How many nodes sit at each distance: the size of every layer.
    public static int[] layerSizes(int[][] adj, int start) {
        int[] dist = distancesFrom(adj, start);
        int deepest = 0;
        for (int d : dist) deepest = Math.max(deepest, d);
        int[] size = new int[deepest + 1];
        for (int d : dist) if (d >= 0) size[d]++;
        return size;
    }

    // A shortest path, start first: remember who first reached each node, walk back from the goal, then turn the row round.
    public static int[] shortestPath(int[][] adj, int from, int to) {
        int n = adj.length;
        int[] cameFrom = new int[n];
        for (int v = 0; v < n; v++) cameFrom[v] = -2;    // -2: not reached yet
        int[] queue = new int[n];
        int front = 0, back = 0;
        queue[back++] = from;
        cameFrom[from] = -1;
        while (front < back) {
            int v = queue[front++];
            for (int w : adj[v]) if (cameFrom[w] == -2) { cameFrom[w] = v; queue[back++] = w; }
        }
        if (cameFrom[to] == -2) return new int[0];
        int length = 0;
        for (int v = to; v != -1; v = cameFrom[v]) length++;
        int[] backwards = new int[length];
        int i = 0;
        for (int v = to; v != -1; v = cameFrom[v]) backwards[i++] = v;
        return IndexArithmetic.reversed(backwards);
    }

    // A maze of '+' walls and '.' floor: the nearest floor square on the edge, other than the entrance.
    // Square (r, c) is node r * cols + c, so the queue holds plain numbers.
    public static int stepsToNearestExit(char[][] maze, int r0, int c0) {
        int rows = maze.length, cols = maze[0].length;
        int[] dist = new int[rows * cols];
        for (int i = 0; i < dist.length; i++) dist[i] = -1;
        int[] queue = new int[rows * cols];
        int front = 0, back = 0;
        queue[back++] = r0 * cols + c0;
        dist[r0 * cols + c0] = 0;
        int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
        while (front < back) {
            int cell = queue[front++];
            int r = cell / cols, c = cell % cols;
            if ((r == 0 || c == 0 || r == rows - 1 || c == cols - 1) && cell != r0 * cols + c0) return dist[cell];
            for (int k = 0; k < 4; k++) {
                int nr = r + dr[k], nc = c + dc[k];
                if (nr < 0 || nc < 0 || nr >= rows || nc >= cols || maze[nr][nc] == '+') continue;
                int next = nr * cols + nc;
                if (dist[next] == -1) { dist[next] = dist[cell] + 1; queue[back++] = next; }
            }
        }
        return -1;
    }

    // Calls in the last 3,000 milliseconds: times arrive in order, so the oldest leave from the front of the queue.
    public static int[] recentCalls(int[] times) {
        int[] queue = new int[times.length];
        int front = 0, back = 0;
        int[] answer = new int[times.length];
        for (int i = 0; i < times.length; i++) {
            queue[back++] = times[i];
            while (queue[front] < times[i] - 3_000) front++;
            answer[i] = back - front;
        }
        return answer;
    }

    // Two parties take turns in a ring; each speaker silences the next opponent and goes to the back of the queue.
    // Two queues of seat numbers: the earlier seat wins the duel and comes back n seats later.
    public static String lastPartyStanding(String seats) {
        int n = seats.length();
        int[] r = new int[2 * n], d = new int[2 * n];          // each duel removes one speaker and requeues one, so 2n is room enough
        int rf = 0, rb = 0, df = 0, db = 0;
        for (int i = 0; i < n; i++) {
            if (seats.charAt(i) == 'R') r[rb++] = i; else d[db++] = i;
        }
        while (rf < rb && df < db) {
            int a = r[rf++], b = d[df++];
            if (a < b) r[rb++] = a + n; else d[db++] = b + n;
        }
        return rf < rb ? "Radiant" : "Dire";
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] row = new String[12_001];
        for (int i = 0; i < 12_000; i++) row[i] = "m" + i;
        rounds = 0;
        int used = insertByShifting(row, 12_000, 6_000, "late");
        assert used == 12_001 && rounds == 6_000 && row[6_000].equals("late") && row[6_001].equals("m6000");
        Node list = chainOf(new String[]{"Ada", "Ben", "Cy"});
        rounds = 0;
        insertAfter(list, "Bo");
        assert rounds == 2 && spelled(list).equals("Ada Bo Ben Cy");
        removeAfter(list.next);
        assert spelled(list).equals("Ada Bo Cy");
        rounds = 0;
        assert nodeAt(list, 2).name.equals("Cy") && rounds == 2;
        assert starCentre(new int[][]{{1, 2}, {2, 3}, {4, 2}}) == 2 && starCentre(new int[][]{{1, 2}, {5, 1}, {1, 3}, {1, 4}}) == 1;
        int[][] adj = joined(6, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}});
        int[] dist = distancesFrom(adj, 0);
        assert dist[3] == 2 && dist[4] == 3 && dist[5] == -1;
        int[] sizes = layerSizes(adj, 0);
        assert sizes.length == 4 && sizes[0] == 1 && sizes[1] == 2 && sizes[2] == 1 && sizes[3] == 1;
        int[] path = shortestPath(adj, 0, 4);
        assert path.length == 4 && path[0] == 0 && path[2] == 3 && path[3] == 4;
        assert shortestPath(adj, 0, 5).length == 0;
        char[][] maze = {"++.+".toCharArray(), "...+".toCharArray(), "+++.".toCharArray()};
        assert stepsToNearestExit(maze, 1, 2) == 1;
        char[][] sealed = {".+".toCharArray()};
        assert stepsToNearestExit(sealed, 0, 0) == -1;
        int[] calls = recentCalls(new int[]{1, 100, 3_001, 3_002});
        assert calls[0] == 1 && calls[1] == 2 && calls[2] == 3 && calls[3] == 3;
        assert lastPartyStanding("RD").equals("Radiant") && lastPartyStanding("RDD").equals("Dire");
    }

    public static void main(String[] args) {
        selfCheck();
        String[] row = new String[12_001];
        for (int i = 0; i < 12_000; i++) row[i] = "member " + i;
        rounds = 0;
        insertByShifting(row, 12_000, 6_000, "late joiner");
        long moved = rounds;
        String[] names = new String[12_000];
        for (int i = 0; i < names.length; i++) names[i] = "member " + i;
        Node head = chainOf(names);
        Node place = nodeAt(head, 5_999);
        rounds = 0;
        insertAfter(place, "late joiner");
        System.out.println("12,000 names: " + moved + " moves in a row, " + rounds + " link changes in a chain");
        int n = 12_000;
        int[][] links = new int[n - 1][];
        for (int k = 1; k < n; k++) links[k - 1] = new int[]{k, (k - 1) / 3};   // member k was brought in by member (k - 1) / 3
        int[][] adj = joined(n, links);
        rounds = 0;
        int[] sizes = layerSizes(adj, 0);
        System.out.println("introductions from the founder: " + sizes.length + " layers, " + rounds + " links read; layer sizes " + java.util.Arrays.toString(sizes));
        System.out.println("path from member 11,999 to member 4,000: " + java.util.Arrays.toString(shortestPath(adj, 11_999, 4_000)));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: shift every later name one box on | new | `LinkedNode.insertByShifting` |
| A node: a value and the address of the next | new | `LinkedNode.insertAfter` |
| Take a node out by skipping over it | new | `LinkedNode.removeAfter` |
| The price: follow k links to reach the k-th node | new | `LinkedNode.nodeAt` |
| A graph as a row of rows, sized by counting first | new | `LinkedNode.joined` |
| The node every link shares | new | `LinkedNode.starCentre` |
| Queue, marks and layers: distances from one node | new | `LinkedNode.distancesFrom` |
| How many nodes at each distance | new | `LinkedNode.layerSizes` |
| Walk back from the goal, then turn the row round | index-arithmetic | `IndexArithmetic.reversed` |
| A shortest path, start first | new | `LinkedNode.shortestPath` |
| Square (r, c) as the number r times width plus c | new | `LinkedNode.stepsToNearestExit` |
| The oldest leave from the front | new | `LinkedNode.recentCalls` |
| Two queues taking turns | new | `LinkedNode.lastPartyStanding` |

## What it costs

Squeezing a name in costs 2 link changes against 6,000 moves in the row, but finding the 6,000th node costs 6,000 steps, so links pay off where you already stand. The walk outward reads every link once from each end: for the 12,000 members and their 11,999 introductions it read 23,998 links and found 10 layers, the last holding 2,159 members. It keeps three rows the size of the club: the queue, the marks and the distances.

## Where it came from

Lists built from nodes that point to the next node came out of the IPL languages written by Allen Newell, Cliff Shaw and Herbert A. Simon at RAND around 1955 and 1956 [label: documented] [src: Wikipedia, Linked list].

Breadth-first search was used by Konrad Zuse in 1945 and published by Edward F. Moore in 1959, who used it to find the shortest way through a maze [label: documented] [src: Wikipedia, Breadth-first search].

## Unlocked

- LC 933 Number of Recent Calls · anchor
- LC 1791 Find Center of Star Graph · anchor
- LC 649 Dota2 Senate · anchor
- LC 2059 Minimum Operations to Convert Number · anchor
- LC 158 Read N Characters Given Read4 II - Call multiple times · anchor
- LC 281 Zigzag Iterator · anchor
- LC 379 Design Phone Directory · anchor
- LC 773 Sliding Puzzle · structure
- LC 909 Snakes and Ladders · structure
- LC 1298 Maximum Candies You Can Get from Boxes · structure
- LC 2359 Find Closest Node to Given Two Nodes · structure
- LC 2641 Cousins in Binary Tree II · structure
- LC 3372 Maximize the Number of Target Nodes After Connecting Trees I · structure
- LC 3528 Unit Conversion I · structure
- LC 1215 Stepping Numbers · structure
- LC 3311 Construct 2D Grid Matching Graph Layout · structure
- LC 1091 Shortest Path in Binary Matrix · constraint
- LC 1926 Nearest Exit from Entrance in Maze · constraint
- LC 2045 Second Minimum Time to Reach Destination · constraint
- LC 2415 Reverse Odd Levels of Binary Tree · constraint
- LC 2608 Shortest Cycle in a Graph · constraint
- LC 3243 Shortest Distance After Road Addition Queries I · constraint
- LC 1197 Minimum Knight Moves · constraint
- LC 1730 Shortest Path to Get Food · constraint
- LC 3157 Find the Level of Tree with Minimum Sum · constraint

## The hook

The queue took members from the front and added them at the back. Turn it the other way: the club's cloakroom hangs coats on a single rail, each new coat in front of the last, and the attendant always hands back the coat at the front first, the one hung most recently. Some things work exactly like that, last in and first out: undoing your last edit, or checking that every bracket in a long formula is closed in the right order. What does a row look like that is only ever used from one end?
