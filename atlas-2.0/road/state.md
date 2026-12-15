---
stop: state
title: State
class: State
builds_on: recursion direct-address-table linked-node running-best
ideas: I-L0061 I-L0053 I-A0512 I-L0050 I-A0514 I-A0513
borrows: HashMap Arrays
status: draft
date: 2026-12-15
---

## The scene

For the opening on Monday the café puts a pile of 2,000 sugar cubes on the counter. A customer and the cashier take turns removing one, two or three cubes, and whoever takes the last cube wins a cake. The manager has one question before the doors open: should the cashier offer to go first, or let the customer start? If the game can be won from the start, she would rather the cake stayed in the kitchen, and she would like a rule the cashier can apply without a calculator.

## In hand

From Recursion you have a procedure that answers a problem by calling itself on smaller versions, and `Recursion.mergeSort` to put a row in order. From Direct-address table you have a row of boxes where a small number is its own box number. From Linked node you have nodes that hold a value and a link, with `LinkedNode.chainOf` and `LinkedNode.spelled`. From Running best you have `RunningBest.largest`. This chapter uses the recursion to play the game, the boxes to remember it, the sort to name a position, and nodes with two links to see the shape the calls make.

## First try

Play every game in your head, the recursive way. From a pile of n cubes, the player to move wins if some move, taking one, two or three, leaves the other player a pile from which they lose. An empty pile means the last cube has gone, so the player now to move has lost. Three lines of code, and for a pile of 10 the answer is instant.

## The wall

Count the positions it works out. A pile of 20 took 39,215; a pile of 25 took 274,514; a pile of 30 took 3,843,200. Each extra cube multiplies the work by about 1.7, so a pile of 2,000 is out of reach of any machine there will ever be. Yet watch what it is doing: the pile of 25 is reached after taking 1 then 2 cubes, after 2 then 1, after 3 then 1 then 1 and so on, and every time the whole game from 25 is played again from scratch.

## The turn

Ask what actually decides the rest of the game. Not how the pile got to 25, nor who took which cubes: only the number of cubes left, because both players have the same moves. That number is the state, the few values that fix everything that can still happen. Two paths that reach the same state have the same future, so the answer for a state only needs working out once. Keep a box for each pile size, as Direct-address table taught you, and before working out a pile, look in its box; after, write the answer in. That is memoization. The pile of 2,000 now takes 2,001 positions, one per box, and the boxes show a pattern: the losing piles are exactly the multiples of 4. Since 2,000 is one, the cashier should let the customer go first and then always leave a multiple of 4.

A state can be more than one number. With several piles where a move takes any number from one pile, the state is the list of pile sizes, and since their order changes nothing, sort them, so that (3, 1, 2) and (1, 2, 3) share a box. The boxes there reveal Bouton's rule: write the piles in binary, xor them together, and the player to move loses exactly when the result is 0. Give each position of any such game a value, the smallest number no move reaches, and separate games add up by xor of their values. And look back at the first try: each call branched into smaller calls, and a node with up to two links, left and right, is a binary tree, the linked node with a second link. Its depth is one more than the deeper of its children, a running best over two.

## The tool

```java
import java.util.HashMap;

public class State {
    public static long calls;                            // times a position was worked out

    // ---- the sugar-cube game: take 1, 2 or 3 cubes; whoever takes the last one wins.

    // The first try: from a pile of n, the player to move wins if some move leaves the other player a lost pile.
    // Every line of play is followed again wherever it turns up.
    public static boolean winsByTrying(int n) {
        calls++;
        for (int take = 1; take <= 3 && take <= n; take++)
            if (!winsByTrying(n - take)) return true;
        return false;                                    // no move wins (and a pile of 0 means the last cube is gone)
    }

    // The state is the pile size alone: whose turn it is does not matter, since the rules are the same for both.
    // Box n of the table says whether pile n is known, and box n of the other row whether it is won.
    public static boolean wins(int n, boolean[] known, boolean[] won) {
        if (known[n]) return won[n];
        calls++;
        boolean w = false;
        for (int take = 1; take <= 3 && take <= n; take++)
            if (!wins(n - take, known, won)) { w = true; break; }
        known[n] = true;
        won[n] = w;
        return w;
    }

    public static boolean winsWithMemo(int n) {
        boolean[] known = new boolean[n + 1], won = new boolean[n + 1];
        for (int p = 0; p <= n; p++) wins(p, known, won);  // fill from small piles up, so the calls stay shallow
        return won[n];
    }

    // What the table shows: the piles that lose are exactly the multiples of 4.
    public static boolean canWinNim(int n) {
        return n % 4 != 0;
    }

    // Several piles, take any number from one pile: the player to move loses exactly when the xor of the piles is 0.
    public static boolean nimWins(int[] piles) {
        int x = 0;
        for (int p : piles) x ^= p;
        return x != 0;
    }

    // Check the xor rule by brute force with memo. The order of the piles does not change the future,
    // so the state is the piles sorted: (3, 1, 2) and (1, 2, 3) share one box.
    public static boolean nimWinsBySearch(int[] piles, HashMap<String, Boolean> memo) {
        int[] sorted = Recursion.mergeSort(piles);
        String key = java.util.Arrays.toString(sorted);
        Boolean saved = memo.get(key);
        if (saved != null) return saved;
        calls++;
        boolean w = false;
        for (int i = 0; i < sorted.length && !w; i++)
            for (int take = 1; take <= sorted[i] && !w; take++) {
                int[] next = sorted.clone();
                next[i] -= take;
                if (!nimWinsBySearch(next, memo)) w = true;
            }
        memo.put(key, w);
        return w;
    }

    // The value of a position: the smallest number that no move reaches. A lost position has value 0.
    // For the 1-2-3 game it comes out as n % 4; separate games add up by xor of their values.
    public static int[] grundyOneTwoThree(int n) {
        int[] g = new int[n + 1];
        for (int p = 1; p <= n; p++) {
            boolean[] reached = new boolean[4];
            for (int take = 1; take <= 3 && take <= p; take++) reached[g[p - take]] = true;
            int v = 0;
            while (reached[v]) v++;
            g[p] = v;
        }
        return g;
    }

    // ---- states in other clothes

    // Valid number: while reading, the state is what has been seen so far: a digit, a dot, an exponent,
    // and a digit after the exponent. Each character either moves the state on or makes the text invalid.
    public static boolean isNumber(String s) {
        boolean digit = false, dot = false, exp = false, digitAfterExp = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') { digit = true; digitAfterExp = true; }
            else if (c == '+' || c == '-') { if (i > 0 && s.charAt(i - 1) != 'e' && s.charAt(i - 1) != 'E') return false; }
            else if (c == '.') { if (dot || exp) return false; dot = true; }
            else if (c == 'e' || c == 'E') { if (exp || !digit) return false; exp = true; digitAfterExp = false; }
            else return false;
        }
        return digit && digitAfterExp;
    }

    // Removing pairs that all score the same: the state is the stretch still left, (i, j), once the score is fixed.
    public static int sameScoreOps(int[] nums) {
        int n = nums.length;
        int best = 0;
        int[] scores = {nums[0] + nums[1], nums[n - 2] + nums[n - 1], nums[0] + nums[n - 1]};
        for (int score : scores) {
            int[][] memo = new int[n][n];
            for (int[] row : memo) java.util.Arrays.fill(row, -1);
            best = Math.max(best, ops(nums, 0, n - 1, score, memo));
        }
        return best;
    }

    public static int ops(int[] nums, int i, int j, int score, int[][] memo) {
        if (j - i < 1) return 0;
        if (memo[i][j] >= 0) return memo[i][j];
        int best = 0;
        if (nums[i] + nums[i + 1] == score) best = Math.max(best, 1 + ops(nums, i + 2, j, score, memo));
        if (nums[j - 1] + nums[j] == score) best = Math.max(best, 1 + ops(nums, i, j - 2, score, memo));
        if (nums[i] + nums[j] == score) best = Math.max(best, 1 + ops(nums, i + 1, j - 1, score, memo));
        memo[i][j] = best;
        return best;
    }

    // Removing two of the first three each time at the price of the larger: the state is the one item carried
    // over from earlier (keep) and the place where the untouched rest begins (i).
    public static int removeCost(int[] nums) {
        int[][] memo = new int[nums.length][nums.length + 1];
        return cost(nums, 0, 1, memo);
    }

    public static int cost(int[] nums, int keep, int i, int[][] memo) {
        int n = nums.length;
        if (i == n) return nums[keep];
        if (i == n - 1) return Math.max(nums[keep], nums[i]);
        if (memo[keep][i] > 0) return memo[keep][i];
        int a = nums[keep], b = nums[i], c = nums[i + 1];
        int best = Math.max(a, b) + cost(nums, i + 1, i + 2, memo);
        best = Math.min(best, Math.max(a, c) + cost(nums, i, i + 2, memo));
        best = Math.min(best, Math.max(b, c) + cost(nums, keep, i + 2, memo));
        memo[keep][i] = best;
        return best;
    }

    // Eating oranges: one a day, or half if the count divides by 2, or two thirds if by 3. The best plan eats single
    // oranges only to reach a multiple. The counts reached are few but huge, so they go in a borrowed table.
    public static int daysToEat(int n, HashMap<Integer, Integer> memo) {
        if (n <= 1) return n;
        Integer saved = memo.get(n);
        if (saved != null) return saved;
        int d = 1 + Math.min(n % 2 + daysToEat(n / 2, memo), n % 3 + daysToEat(n / 3, memo));
        memo.put(n, d);
        return d;
    }

    // Routes from start to finish with the fuel given: the state is (city, fuel left). Counted modulo 1,000,000,007.
    public static int routes(int[] at, int start, int finish, int fuel) {
        int[][] memo = new int[at.length][fuel + 1];
        for (int[] row : memo) java.util.Arrays.fill(row, -1);
        return countRoutes(at, start, finish, fuel, memo);
    }

    public static int countRoutes(int[] at, int city, int finish, int fuel, int[][] memo) {
        if (memo[city][fuel] >= 0) return memo[city][fuel];
        long ways = city == finish ? 1 : 0;
        for (int next = 0; next < at.length; next++) {
            int cost = Math.abs(at[city] - at[next]);
            if (next != city && cost <= fuel) ways += countRoutes(at, next, finish, fuel - cost, memo);
        }
        memo[city][fuel] = (int) (ways % 1_000_000_007L);
        return memo[city][fuel];
    }

    // ---- binary trees: the calls of the first try branch, and a node with two links is the shape they make.

    public static class Tree {
        public int value;
        public Tree left, right;
        public Tree(int value, Tree left, Tree right) { this.value = value; this.left = left; this.right = right; }
    }

    // How many levels: one for this node, plus the deeper of its two children, a running best over two.
    public static int depth(Tree t) {
        if (t == null) return 0;
        return 1 + RunningBest.largest(new int[]{depth(t.left), depth(t.right)});
    }

    public static Tree mirrored(Tree t) {
        if (t == null) return null;
        Tree l = mirrored(t.left);
        t.left = mirrored(t.right);
        t.right = l;
        return t;
    }

    public static boolean allSame(Tree t, int v) {
        return t == null || (t.value == v && allSame(t.left, v) && allSame(t.right, v));
    }

    public static boolean rootIsSum(Tree t) {
        return t.value == t.left.value + t.right.value;
    }

    // Build a tree from parent, child, is-left lines. Values are box numbers for the nodes;
    // the root is the one node that is nobody's child.
    public static Tree fromDescriptions(int[][] lines, int largestValue) {
        Tree[] node = new Tree[largestValue + 1];
        boolean[] isChild = new boolean[largestValue + 1];
        for (int[] d : lines) {
            for (int k = 0; k < 2; k++) if (node[d[k]] == null) node[d[k]] = new Tree(d[k], null, null);
            if (d[2] == 1) node[d[0]].left = node[d[1]]; else node[d[0]].right = node[d[1]];
            isChild[d[1]] = true;
        }
        for (int[] d : lines) if (!isChild[d[0]]) return node[d[0]];
        return null;
    }

    // Read the values left to right into a chain of nodes from Linked node, and spell it.
    public static String leftToRight(Tree t) {
        StringBuilder out = new StringBuilder();
        collect(t, out);
        String text = out.toString().trim();
        return text.isEmpty() ? "" : LinkedNode.spelled(LinkedNode.chainOf(text.split(" ")));
    }

    public static void collect(Tree t, StringBuilder out) {
        if (t == null) return;
        collect(t.left, out);
        out.append(t.value).append(' ');
        collect(t.right, out);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        calls = 0;
        assert winsByTrying(30) && calls == 3_843_200L;
        calls = 0;
        assert winsWithMemo(30) && calls == 31;
        calls = 0;
        assert !winsWithMemo(2_000) && calls == 2_001;
        for (int n = 1; n <= 2_000; n++) assert winsWithMemo(n) == canWinNim(n);
        assert canWinNim(2_001) && !canWinNim(4) && canWinNim(1);
        assert nimWins(new int[]{3, 4, 5}) && !nimWins(new int[]{1, 2, 3}) && !nimWins(new int[]{4, 4});
        HashMap<String, Boolean> memo = new HashMap<String, Boolean>();
        for (int a = 0; a <= 4; a++) for (int b = 0; b <= 4; b++) for (int c = 0; c <= 4; c++)
            assert nimWinsBySearch(new int[]{a, b, c}, memo) == nimWins(new int[]{a, b, c});
        int[] g = grundyOneTwoThree(12);
        assert g[4] == 0 && g[5] == 1 && g[7] == 3 && g[12] == 0;
        assert ((g[5] ^ g[6] ^ g[3]) == 0) && ((g[5] ^ g[6]) != 0);
        assert isNumber("2") && isNumber("-0.1") && isNumber("4.") && isNumber("-.9") && isNumber("2e10") && isNumber("-90E3") && isNumber("53.5e93");
        assert !isNumber("abc") && !isNumber("1e") && !isNumber("e3") && !isNumber("99e2.5") && !isNumber("--6") && !isNumber(".") && !isNumber("95a54e53");
        assert sameScoreOps(new int[]{3, 2, 1, 2, 3, 4}) == 3 && sameScoreOps(new int[]{3, 2, 6, 1, 4}) == 2;
        assert removeCost(new int[]{6, 2, 8, 4}) == 12 && removeCost(new int[]{2, 1, 3, 3}) == 5;
        assert daysToEat(10, new HashMap<Integer, Integer>()) == 4 && daysToEat(6, new HashMap<Integer, Integer>()) == 3;
        assert daysToEat(2_000_000_000, new HashMap<Integer, Integer>()) == 32;
        assert routes(new int[]{2, 3, 6, 8, 4}, 1, 3, 5) == 4 && routes(new int[]{4, 3, 1}, 1, 0, 6) == 5 && routes(new int[]{5, 2, 1}, 0, 2, 3) == 0;
        Tree t = new Tree(4, new Tree(2, new Tree(1, null, null), new Tree(3, null, null)), new Tree(7, new Tree(6, null, null), new Tree(9, null, null)));
        assert depth(t) == 3 && leftToRight(t).equals("1 2 3 4 6 7 9");
        assert leftToRight(mirrored(t)).equals("9 7 6 4 3 2 1");
        assert allSame(new Tree(1, new Tree(1, null, null), new Tree(1, null, new Tree(1, null, null))), 1) && !allSame(t, 4);
        assert rootIsSum(new Tree(10, new Tree(4, null, null), new Tree(6, null, null))) && !rootIsSum(new Tree(5, new Tree(3, null, null), new Tree(1, null, null)));
        Tree built = fromDescriptions(new int[][]{{20, 15, 1}, {20, 17, 0}, {50, 20, 1}, {50, 80, 0}, {80, 19, 1}}, 80);
        assert built.value == 50 && depth(built) == 3 && leftToRight(built).equals("15 20 17 50 19 80");
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[]{20, 25, 30}) {
            calls = 0;
            winsByTrying(n);
            System.out.println("pile of " + n + ": " + calls + " positions worked out following every line");
        }
        calls = 0;
        boolean w = winsWithMemo(2_000);
        System.out.println("pile of 2,000 with a box per pile size: " + calls + " positions, the player to move " + (w ? "wins" : "loses"));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: play every line | new | `State.winsByTrying` |
| A box per pile size, looked at before working it out | new | `State.wins` |
| Fill the boxes from small piles up | new | `State.winsWithMemo` |
| The rule the boxes show | new | `State.canWinNim` |
| Several piles: xor of the sizes | new | `State.nimWins` |
| Sort the piles to name the state | recursion | `Recursion.mergeSort` |
| The xor rule checked by search | new | `State.nimWinsBySearch` |
| The smallest value no move reaches | new | `State.grundyOneTwoThree` |
| Reading a number: what has been seen so far | new | `State.isNumber` |
| Same-score pairs: the stretch left | new | `State.sameScoreOps` |
| The stretch from i to j with its box | new | `State.ops` |
| Cheapest removal: the item carried and the rest | new | `State.removeCost` |
| One carried item and a place | new | `State.cost` |
| Oranges: few states, large numbers | new | `State.daysToEat` |
| Routes: city and fuel left | new | `State.routes` |
| Count the routes from one state | new | `State.countRoutes` |
| The deeper of two children | running-best | `RunningBest.largest` |
| Depth of a tree | new | `State.depth` |
| Swap every left and right | new | `State.mirrored` |
| Every value the same | new | `State.allSame` |
| The root is the sum of its children | new | `State.rootIsSum` |
| A tree from parent and child lines | new | `State.fromDescriptions` |
| Read the tree into a chain | linked-node | `LinkedNode.chainOf` |
| Spell the chain | linked-node | `LinkedNode.spelled` |
| Left to right through a tree | new | `State.leftToRight` |
| Collect the values in order | new | `State.collect` |

## What it costs

With one box per state, each state is worked out once: 2,001 positions for the pile of 2,000, against 3,843,200 for a pile of only 30 without the boxes. The memory is one box per state, so the art is to find the fewest values that decide the future. For the routes that is a city and the fuel left, a few thousand boxes; for the oranges the counts reached from 2,000,000,000 are so few and so large that a borrowed table fits them better than a row of boxes, and the answer is 32 days.

## Where it came from

Charles L. Bouton published the complete analysis of Nim, with the rule that the player to move loses when the binary xor of the piles is zero, in 1901 [label: documented] [src: Wikipedia, Nim].

Roland Sprague in 1935 and Patrick Grundy in 1939 showed, independently, that every such game can be given a number that adds by xor [label: documented] [src: Wikipedia, Sprague–Grundy theorem].

The word memoization was coined by Donald Michie in 1968 for saving the results of function calls [label: documented] [src: Wikipedia, Memoization].

## Unlocked

- LC 292 Nim Game · anchor
- LC 2236 Root Equals Sum of Children · anchor
- LC 1908 Game of Nim · anchor
- LC 3040 Maximum Number of Operations With the Same Score II · structure
- LC 3469 Find Minimum Cost to Remove Array Elements · structure
- LC 2005 Subtree Removal Game with Fibonacci Tree · structure
- LC 4113 Game of Divisible Sums · structure
- LC 65 Valid Number · combo
- LC 1553 Minimum Number of Days to Eat N Oranges · combo
- LC 1575 Count All Possible Routes · combo
- LC 1815 Maximum Number of Groups Getting Fresh Donuts · combo
- LC 2196 Create Binary Tree From Descriptions · combo
- LC 104 Maximum Depth of Binary Tree · anchor
- LC 226 Invert Binary Tree · combo
- LC 851 Loud and Rich · structure
- LC 965 Univalued Binary Tree · anchor
- LC 1872 Stone Game VIII · combo
- LC 2876 Count Visited Nodes in a Directed Graph · combo
- LC 418 Sentence Screen Fitting · anchor
- LC 964 Least Operators to Express Number · combo
- LC 2689 Extract Kth Character From The Rope Tree · combo
- LC 2764 is Array a Preorder of Some ‌Binary Tree · constraint

## The hook

The game was a hit, and the café now delivers its cakes across town. The streets run in a grid, so a van drives in blocks: three east and four north is seven blocks, never the five of a straight line. The manager has 20,000 customer addresses and wants the two that lie farthest apart in blocks, to plan the longest run. Every pair is about 200 million pairs. Is there a way to turn the block distance into something a running best finds in one pass?
