---
stop: cat-and-mouse
title: Cat and mouse
class: CatAndMouse
builds_on: state multi-source-bfs
ideas: I-A0517
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The hedge maze behind the school has fifty bends, joined by paths, and one bend opens onto the hole under the fence. At break two children play cat and mouse in it. The mouse starts at one bend and the cat at another, and they take turns: the mouse moves first, along one path, then the cat along one path. The mouse wins by reaching the hole. The cat wins by stepping onto the mouse's bend, and the cat is too big for the hole, so it can never go there. A teacher on duty asks the question that ends every argument at the fence: if both play perfectly, who wins? Unlike the flip game at stop 229, nothing gets used up. The same two bends, with the same player to move, can come round again and again, and a game can go on until the bell.


## In hand

From stop 107 (state) the habit of asking what decides the rest of a game: here it is three things, the mouse's bend, the cat's bend and whose turn it is, so 50 bends make 5,000 positions. A position is a win for the player to move if some move reaches a position the other player loses, and a loss if every move does. From stop 160 (multi-source BFS) the trick of putting every starting square in the queue first and spreading outwards in rings.


## First try

Do what worked for the flip game: a function that asks what the player to move can force, with a box for each of the 5,000 positions. The only new problem is a loop, so a position that is asked about while it is already being asked about counts as a draw, and the search goes on.


## The wall

On a maze of 10 bends, the boxes give the wrong answer on 41 of 1,000 seeded mazes. On seed 42 they say draw, and the truth is that the cat wins. The draw came from a loop seen halfway through the search, and it was written in a box for good, though the rest of the search later showed a way round the loop. A box filled while the answer was still unknown holds a guess, and the guess spreads to every position that reads it. Making the boxes forget does not help either: then the work grows with every loop.


## The turn

Start from the end instead of the beginning. Some positions are decided before anyone moves: the mouse in the hole is a mouse win, the mouse and cat on one bend is a cat win. Put all of them in the queue at once, as the bus stations went in at stop 160. Take a decided position out and look at every position one move before it. If the player who made that move wins here, that earlier position is a win for that player, since one good move is enough. If not, cross that move off the earlier position's count of moves still open; when the count reaches zero, every move loses, so the earlier position is a loss. Each newly decided position goes in the queue. When the queue empties, whatever is still undecided is a draw: neither player can force the end. Each position is decided once and each move is crossed off once.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class CatAndMouse {
    public static long work;                            // calls made or states handled, to count the work
    public static final int DRAW = 0, MOUSE = 1, CAT = 2;

    // The hedge maze: bend 0 is the hole, the mouse starts at bend 1 and the cat at bend 2. The bends 1 to n - 1
    // are joined in a tree, `extra` more paths are added, and `holes` bends get a path to the hole. From a seed.
    public static int[][] maze(int n, int extra, int holes, long seed) {
        boolean[][] path = new boolean[n][n];
        for (int i = 2; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int j = 1 + (int) ((seed >>> 16) % (i - 1));
            path[i][j] = path[j][i] = true;
        }
        for (int k = 0; k < extra + holes; k++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int a = k < extra ? 1 + (int) ((seed >>> 16) % (n - 1)) : 0;
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int b = 1 + (int) ((seed >>> 16) % (n - 1));
            if (a != b) path[a][b] = path[b][a] = true;
        }
        int[][] g = new int[n][];
        for (int i = 0; i < n; i++) {
            List<Integer> next = new ArrayList<>();
            for (int j = 0; j < n; j++) if (path[i][j]) next.add(j);
            g[i] = new int[next.size()];
            for (int k = 0; k < g[i].length; k++) g[i][k] = next.get(k);
        }
        return g;
    }

    // First try, the boxes of the flip game: ask what the player to move can force, with a box per
    // (mouse, cat, whose turn), and call a position that is already being asked about a draw.
    public static int byBoxes(int[][] g) {
        int n = g.length;
        int[][][] box = new int[n][n][2];
        boolean[][][] asking = new boolean[n][n][2];
        for (int[][] a : box) for (int[] b : a) { b[0] = -1; b[1] = -1; }
        return ask(g, 1, 2, 0, box, asking);
    }

    static int ask(int[][] g, int m, int c, int t, int[][][] box, boolean[][][] asking) {
        work++;
        if (m == 0) return MOUSE;
        if (m == c) return CAT;
        if (box[m][c][t] >= 0) return box[m][c][t];
        if (asking[m][c][t]) return DRAW;
        asking[m][c][t] = true;
        int me = t == 0 ? MOUSE : CAT, result = t == 0 ? CAT : MOUSE;
        for (int next : g[t == 0 ? m : c]) {
            if (t == 1 && next == 0) continue;
            int r = t == 0 ? ask(g, next, c, 1, box, asking) : ask(g, m, next, 0, box, asking);
            if (r == me) { result = me; break; }
            if (r == DRAW) result = DRAW;
        }
        asking[m][c][t] = false;
        return box[m][c][t] = result;
    }

    // The turn: start from the positions whose result is known, the mouse in the hole or caught, and work
    // backwards, as the bus stations spread outwards. A position where the player to move can reach a win
    // is a win; one where every move has been shown to lose is a loss. Count the moves still open to know when.
    public static int[][][] results(int[][] g) {
        int n = g.length;
        int[][][] colour = new int[n][n][2], open = new int[n][n][2];
        for (int m = 0; m < n; m++)
            for (int c = 0; c < n; c++) {
                open[m][c][0] = g[m].length;
                for (int x : g[c]) if (x != 0) open[m][c][1]++;
            }
        int[] queue = new int[n * n * 2 * 3];
        int front = 0, back = 0;
        for (int c = 1; c < n; c++)
            for (int t = 0; t < 2; t++) {
                colour[0][c][t] = MOUSE; queue[back++] = 0; queue[back++] = c; queue[back++] = t;
                colour[c][c][t] = CAT;   queue[back++] = c; queue[back++] = c; queue[back++] = t;
            }
        while (front < back) {
            int m = queue[front++], c = queue[front++], t = queue[front++];
            int r = colour[m][c][t];
            work++;
            int pt = 1 - t;                                   // the position before this one had the other player to move
            for (int prev : g[pt == 0 ? m : c]) {
                int pm = pt == 0 ? prev : m, pc = pt == 0 ? c : prev;
                if (pc == 0 || colour[pm][pc][pt] != DRAW) continue;
                int mover = pt == 0 ? MOUSE : CAT;
                if (r == mover) colour[pm][pc][pt] = mover;
                else if (--open[pm][pc][pt] == 0) colour[pm][pc][pt] = r;
                else continue;
                queue[back++] = pm; queue[back++] = pc; queue[back++] = pt;
            }
        }
        return colour;
    }

    // Cat and Mouse: 1 if the mouse wins, 2 if the cat wins, 0 for a draw.
    public static int catMouseGame(int[][] graph) {
        return results(graph)[1][2][0];
    }

    // Cat and Mouse II: on a grid with walls, the mouse jumps up to mouseJump squares in a line and the cat up to
    // catJump; the mouse wins by reaching the food first. A game that never ends counts for the cat.
    public static boolean canMouseWin(String[] grid, int catJump, int mouseJump) {
        int rows = grid.length, cols = grid[0].length(), n = rows * cols;
        int mouse = 0, cat = 0, food = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                char ch = grid[r].charAt(c);
                if (ch == 'M') mouse = r * cols + c;
                if (ch == 'C') cat = r * cols + c;
                if (ch == 'F') food = r * cols + c;
            }
        int[][][] moves = new int[2][n][];
        for (int who = 0; who < 2; who++)
            for (int s = 0; s < n; s++) {
                List<Integer> list = new ArrayList<>();
                int r0 = s / cols, c0 = s % cols;
                if (grid[r0].charAt(c0) != '#') {
                    list.add(s);
                    int jump = who == 0 ? mouseJump : catJump;
                    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : dirs)
                        for (int k = 1; k <= jump; k++) {
                            int r = r0 + d[0] * k, c = c0 + d[1] * k;
                            if (r < 0 || r >= rows || c < 0 || c >= cols || grid[r].charAt(c) == '#') break;
                            list.add(r * cols + c);
                        }
                }
                moves[who][s] = new int[list.size()];
                for (int k = 0; k < list.size(); k++) moves[who][s][k] = list.get(k);
            }
        int[][][] colour = new int[n][n][2], open = new int[n][n][2];
        for (int m = 0; m < n; m++)
            for (int c = 0; c < n; c++) { open[m][c][0] = moves[0][m].length; open[m][c][1] = moves[1][c].length; }
        int[] queue = new int[n * n * 2 * 3];
        int front = 0, back = 0;
        for (int a = 0; a < n; a++)
            for (int t = 0; t < 2; t++) {
                if (a != food) {
                    if (colour[food][a][t] == DRAW) { colour[food][a][t] = MOUSE; queue[back++] = food; queue[back++] = a; queue[back++] = t; }
                    if (colour[a][food][t] == DRAW) { colour[a][food][t] = CAT; queue[back++] = a; queue[back++] = food; queue[back++] = t; }
                }
                if (colour[a][a][t] == DRAW) { colour[a][a][t] = CAT; queue[back++] = a; queue[back++] = a; queue[back++] = t; }
            }
        while (front < back) {
            int m = queue[front++], c = queue[front++], t = queue[front++];
            int r = colour[m][c][t], pt = 1 - t;
            for (int prev : moves[pt][pt == 0 ? m : c]) {
                int pm = pt == 0 ? prev : m, pc = pt == 0 ? c : prev;
                if (colour[pm][pc][pt] != DRAW) continue;
                int mover = pt == 0 ? MOUSE : CAT;
                if (r == mover) colour[pm][pc][pt] = mover;
                else if (--open[pm][pc][pt] == 0) colour[pm][pc][pt] = r;
                else continue;
                queue[back++] = pm; queue[back++] = pc; queue[back++] = pt;
            }
        }
        return colour[mouse][cat][0] == MOUSE;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert catMouseGame(new int[][] {{2, 5}, {3}, {0, 4, 5}, {1, 4, 5}, {2, 3}, {0, 2, 3}}) == DRAW;
        assert catMouseGame(new int[][] {{1, 3}, {0}, {3}, {0, 2}}) == MOUSE;
        assert canMouseWin(new String[] {"####F", "#C...", "M...."}, 1, 2);
        assert canMouseWin(new String[] {"M.C...F"}, 1, 4) && !canMouseWin(new String[] {"M.C...F"}, 1, 3);
        int[][] g = maze(8, 4, 2, 1);
        for (int i = 1; i < g.length; i++) {
            boolean other = false;
            for (int x : g[i]) if (x != 0) other = true;
            assert other;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int wrong = 0;
        long firstWrong = 0;
        for (long seed = 1; seed <= 1000; seed++) {
            int[][] g = maze(10, 6, 2, seed);
            if (byBoxes(g) != catMouseGame(g)) { wrong++; if (firstWrong == 0) firstWrong = seed; }
        }
        int[][] bad = maze(10, 6, 2, firstWrong);
        System.out.println("10 bends: boxes wrong on " + wrong + " of 1000 mazes; seed " + firstWrong + " boxes say " + byBoxes(bad) + ", truth " + catMouseGame(bad));
        int[][] fifty = maze(50, 40, 3, 246);
        work = 0; int r = catMouseGame(fifty);
        System.out.println("50 bends: result " + r + " after " + work + " positions");
        int[] count = new int[3];
        int[][][] all = results(fifty);
        for (int m = 1; m < 50; m++) for (int c = 1; c < 50; c++) if (m != c) count[all[m][c][0]]++;
        System.out.println("mouse to move, all starts: mouse " + count[MOUSE] + ", cat " + count[CAT] + ", draw " + count[DRAW]);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The seeded maze of bends | new | `CatAndMouse.maze` |
| The boxes, with a loop counted as a draw | new | `CatAndMouse.byBoxes` |
| Spreading results backwards from the decided ends | new | `CatAndMouse.results` |
| Cat and Mouse on a graph | new | `CatAndMouse.catMouseGame` |
| Cat and Mouse on a grid with jumps | new | `CatAndMouse.canMouseWin` |


## What it costs

Each of the 2n squared positions goes into the queue at most once, and each move into it is crossed off at most once, so the time is the positions times the paths per bend. On 50 bends the queue handled 4,863 positions. The space is the three counts per position.


## Where it came from

Working backwards from the ends of a game is retrograde analysis, used since the 1960s to solve chess endgames, documented by Ken Thompson's endgame tables [label: documented] [src: K. Thompson, Retrograde analysis of certain endgames, ICCA Journal 9(3), 1986]. The open-move count is the folklore way to decide draws in games that can loop [label: folklore].


## Unlocked

- LC 913 Cat and Mouse · anchor
- LC 1728 Cat and Mouse II · constraint


## The hook

On 50 bends the mouse wins from 2,280 of the starts with the mouse to move, the cat from 63, and 9 are draws. The queue that settled them all took the decided ends first and handled each thing only once every result it rested on was in. The same rule runs a school timetable. A course can be taken in a term only once every course it needs has been passed. With any number of courses allowed per term, how few terms does the whole list take? And what if each course takes its own number of months, or only two can fit in a term?
