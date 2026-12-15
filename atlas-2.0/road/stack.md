---
stop: stack
title: Stack
class: StopStack
builds_on: index-arithmetic recursion linked-node direct-address-table
ideas: I-L0047 I-A0261
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café's till has an Undo key. Each press cancels the latest item still standing on the order, a second press cancels the one before that, and the cashier can type a new item between presses. On a busy catering order the cashier entered 20,000 items and then, when the client changed their mind, pressed Undo 20,000 times. The till froze. The same shape of question turns up all over the back office: a browser's Back button, brackets that must close in the right order, a manager passing news down to the staff who report to them.

## In hand

From Index arithmetic you know a row of numbered boxes and how to work with the box numbers. From Recursion you know a procedure that calls itself, with a smallest case it answers at once. From Linked node you have `LinkedNode.joined`, which turns a list of links into a row of rows: box v holds every node joined to v. From Direct-address table you can use an id as a box number.

## First try

Keep every key in one list in the order it was pressed, with a mark for items that were cancelled. On Undo, search back from the end of the list for the latest item without a mark, and mark it. On the small order 5, 3, Undo, 4, Undo, Undo, 7 it leaves just the 7.

## The wall

Each Undo walks back over every item already cancelled before it finds one still standing. For 20,000 items followed by 20,000 Undos that is 200,010,000 places read, and the till slows down with every press. Marks keep the cancelled items in the way, though nothing will ever need them again.

## The turn

Keep only the items still standing, in a row of boxes with a counter for how many there are, and touch the row at one end only. A new item goes in the box after the last, and the counter goes up: that is a push. An Undo takes the last box back and the counter goes down: that is a pop. The latest item still standing is always the top box, so the till never searches. The last item in is the first item out, and a row used this way is a stack. The 20,000 items and 20,000 Undos cost one step per key, 40,000 in all.

The same stack checks brackets, because the bracket that must close next is the last one opened. It tracks a path of folders, where ".." pops a folder. And it is already hiding inside Recursion: each call waits while the call it made runs, and returns before it does, so the calls themselves form a stack. That is why a recursive search can go deep, following one key to one room and the next, and then come back step by step to try the other ways. A search done like this, all the way down one path before backing up, is called depth-first.

## The tool

```java
public class StopStack {
    public static long steps;                            // places read or moved

    // ---- a stack of whole numbers kept in a row of boxes: box 0 holds how many are stored, boxes 1.. hold them,
    // and only the last one stored, the top, is ever touched.
    public static int[] newStack(int capacity) { return new int[capacity + 1]; }
    public static void push(int[] s, int v) { s[++s[0]] = v; }
    public static int pop(int[] s) { return s[s[0]--]; }
    public static int peek(int[] s) { return s[s[0]]; }
    public static boolean isEmpty(int[] s) { return s[0] == 0; }
    public static int size(int[] s) { return s[0]; }

    // Everything taken off the top, one by one: the order they went in, reversed.
    public static int[] popAll(int[] s) {
        int[] out = new int[s[0]];
        for (int i = 0; i < out.length; i++) out[i] = pop(s);
        return out;
    }

    // The first try at Undo: keep every key in one list with a cancelled mark, and on Undo search back from the
    // end for the latest item not yet cancelled. Keys > 0 are item prices; -1 is Undo. Returns the total left.
    public static long undoByScanning(int[] keys) {
        int[] items = new int[keys.length];
        boolean[] cancelled = new boolean[keys.length];
        int n = 0;
        for (int k : keys) {
            if (k > 0) { items[n++] = k; continue; }
            for (int i = n - 1; i >= 0; i--) {
                steps++;
                if (!cancelled[i]) { cancelled[i] = true; break; }
            }
        }
        long total = 0;
        for (int i = 0; i < n; i++) if (!cancelled[i]) total += items[i];
        return total;
    }

    // With a stack the latest item still standing is always the top: an item is pushed, an Undo pops.
    public static long undoWithStack(int[] keys) {
        int[] s = newStack(keys.length);
        for (int k : keys) {
            steps++;
            if (k > 0) push(s, k);
            else if (!isEmpty(s)) pop(s);
        }
        long total = 0;
        while (!isEmpty(s)) total += pop(s);
        return total;
    }

    // Scores: a number is a new score, "+" the sum of the last two, "D" double the last, "C" cancels the last.
    public static int scoreTotal(String[] ops) {
        int[] s = newStack(ops.length);
        for (String op : ops) {
            if (op.equals("+")) { int a = pop(s), b = peek(s); push(s, a); push(s, a + b); }
            else if (op.equals("D")) push(s, 2 * peek(s));
            else if (op.equals("C")) pop(s);
            else push(s, Integer.parseInt(op));
        }
        int total = 0;
        while (!isEmpty(s)) total += pop(s);
        return total;
    }

    // What is left after typing, where '#' is a backspace.
    public static String typed(String keys) {
        char[] s = new char[keys.length()];
        int top = 0;
        for (int i = 0; i < keys.length(); i++) {
            char c = keys.charAt(i);
            if (c != '#') s[top++] = c;
            else if (top > 0) top--;
        }
        return new String(s, 0, top);
    }

    public static boolean sameAfterBackspaces(String a, String b) {
        return typed(a).equals(typed(b));
    }

    // Remove every run of k equal neighbours, again and again: a stack of letters with the length of the run
    // each one ends.
    public static String removeRunsOfK(String s, int k) {
        char[] letters = new char[s.length()];
        int[] run = new int[s.length()];
        int top = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            run[top] = top > 0 && letters[top - 1] == c ? run[top - 1] + 1 : 1;
            letters[top++] = c;
            if (run[top - 1] == k) top -= k;
        }
        return new String(letters, 0, top);
    }

    // Could these pushes and pops, in this order, have happened on one stack? Push in order, and pop whenever
    // the top is the next value to come off.
    public static boolean canHappen(int[] pushed, int[] popped) {
        int[] s = newStack(pushed.length);
        int j = 0;
        for (int v : pushed) {
            push(s, v);
            while (!isEmpty(s) && peek(s) == popped[j]) { pop(s); j++; }
        }
        return isEmpty(s);
    }

    // Build the row `target` (rising, from 1..n) by reading 1, 2, 3 ... and pushing each; a number not wanted is
    // popped straight away.
    public static String[] buildSteps(int[] target, int n) {
        String[] out = new String[2 * n];
        int k = 0, want = 0;
        for (int v = 1; v <= n && want < target.length; v++) {
            out[k++] = "Push";
            if (target[want] == v) want++;
            else out[k++] = "Pop";
        }
        String[] trimmed = new String[k];
        for (int i = 0; i < k; i++) trimmed[i] = out[i];
        return trimmed;
    }

    // A browser's history: pages in a row, the current place, and how far forward is still valid. Commands are
    // "visit URL", "back N", "forward N"; back and forward give the page they land on.
    public static String[] browse(String homepage, String[] commands) {
        String[] pages = new String[commands.length + 1];
        String[] out = new String[commands.length];
        pages[0] = homepage;
        int cur = 0, last = 0, k = 0;
        for (String c : commands) {
            int sp = c.indexOf(' ');
            String verb = c.substring(0, sp), arg = c.substring(sp + 1);
            if (verb.equals("visit")) { pages[++cur] = arg; last = cur; }
            else if (verb.equals("back")) { cur = Math.max(0, cur - Integer.parseInt(arg)); out[k++] = pages[cur]; }
            else { cur = Math.min(last, cur + Integer.parseInt(arg)); out[k++] = pages[cur]; }
        }
        String[] trimmed = new String[k];
        for (int i = 0; i < k; i++) trimmed[i] = out[i];
        return trimmed;
    }

    // n * (n-1) / (n-2) + (n-3) - (n-4) * (n-5) / (n-6) + ...: times and divide act on the top at once, plus
    // pushes a new term, minus pushes a negative one; the answer is the sum of the stack.
    public static int clumsy(int n) {
        int[] s = newStack(n);
        push(s, n);
        int op = 0;
        for (int v = n - 1; v >= 1; v--, op = (op + 1) % 4) {
            if (op == 0) push(s, pop(s) * v);
            else if (op == 1) push(s, pop(s) / v);
            else if (op == 2) push(s, v);
            else push(s, -v);
        }
        int total = 0;
        while (!isEmpty(s)) total += pop(s);
        return total;
    }

    // A folder path with "." (stay) and ".." (go up): a stack of folder names.
    public static String simplifyPath(String path) {
        String[] names = new String[path.length()];
        int top = 0, start = 0;
        for (int i = 0; i <= path.length(); i++) {
            if (i < path.length() && path.charAt(i) != '/') continue;
            String part = path.substring(start, i);
            start = i + 1;
            if (part.isEmpty() || part.equals(".")) continue;
            if (part.equals("..")) { if (top > 0) top--; }
            else names[top++] = part;
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < top; i++) out.append('/').append(names[i]);
        return top == 0 ? "/" : out.toString();
    }

    // The longest well-formed stretch of brackets: a stack of places, its bottom the place just before the
    // current stretch could start.
    public static int longestValidBrackets(String s) {
        int[] st = newStack(s.length() + 1);
        push(st, -1);
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') { push(st, i); continue; }
            pop(st);
            if (isEmpty(st)) push(st, i);
            else best = Math.max(best, i - peek(st));
        }
        return best;
    }

    // Logs "id:start:t" and "id:end:t" of nested calls on one processor: the running call is the top, and the
    // time since the last event belongs to it.
    public static int[] exclusiveTime(int n, String[] logs) {
        int[] time = new int[n];
        int[] s = newStack(logs.length);
        int prev = 0;
        for (String log : logs) {
            int c1 = log.indexOf(':'), c2 = log.lastIndexOf(':');
            int id = Integer.parseInt(log.substring(0, c1)), t = Integer.parseInt(log.substring(c2 + 1));
            if (log.charAt(c1 + 1) == 's') {
                if (!isEmpty(s)) time[peek(s)] += t - prev;
                push(s, id);
                prev = t;
            } else {
                time[pop(s)] += t - prev + 1;
                prev = t + 1;
            }
        }
        return time;
    }

    // The smallest number using digits 1..9 once each that follows a pattern of I (up) and D (down): push each
    // digit, and at every I, or at the end, pop everything, which turns the falling run round.
    public static String smallestForPattern(String pattern) {
        int[] s = newStack(pattern.length() + 1);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i <= pattern.length(); i++) {
            push(s, i + 1);
            if (i == pattern.length() || pattern.charAt(i) == 'I')
                for (int d : popAll(s)) out.append(d);
        }
        return out.toString();
    }

    // The longest path to a file in a listing where tabs give the depth: the stack holds the path length at
    // each depth above the current line.
    public static int longestFilePath(String listing) {
        int[] lenAt = new int[listing.length() + 2];
        int best = 0, start = 0;
        for (int i = 0; i <= listing.length(); i++) {
            if (i < listing.length() && listing.charAt(i) != '\n') continue;
            String line = listing.substring(start, i);
            start = i + 1;
            int depth = 0;
            while (depth < line.length() && line.charAt(depth) == '\t') depth++;
            int len = (depth == 0 ? 0 : lenAt[depth - 1] + 1) + line.length() - depth;
            if (line.indexOf('.') >= 0) best = Math.max(best, len);
            else lenAt[depth] = len;
        }
        return best;
    }

    // Is a code snippet valid: wrapped in one closed tag, tag names 1 to 9 capitals, tags matched like brackets,
    // and CDATA sections skipped whole.
    public static boolean validTags(String code) {
        String[] open = new String[code.length()];
        int top = 0, i = 0;
        while (i < code.length()) {
            if (i > 0 && top == 0) return false;                       // text outside the one wrapping tag
            if (code.startsWith("<![CDATA[", i)) {
                if (top == 0) return false;
                int j = code.indexOf("]]>", i + 9);
                if (j < 0) return false;
                i = j + 3;
            } else if (code.startsWith("</", i)) {
                int j = code.indexOf('>', i + 2);
                if (j < 0) return false;
                String name = code.substring(i + 2, j);
                if (top == 0 || !open[top - 1].equals(name)) return false;
                top--;
                i = j + 1;
            } else if (code.charAt(i) == '<') {
                int j = code.indexOf('>', i + 1);
                if (j < 0 || j == i + 1 || j - i - 1 > 9) return false;
                String name = code.substring(i + 1, j);
                for (int k = 0; k < name.length(); k++) if (name.charAt(k) < 'A' || name.charAt(k) > 'Z') return false;
                open[top++] = name;
                i = j + 1;
            } else {
                if (top == 0) return false;
                i++;
            }
        }
        return top == 0 && i > 0;
    }

    // ---- going deep: a search that follows one way as far as it can before coming back, by calling itself.
    // The calls themselves form a stack.

    // Rooms whose keys open other rooms, starting in room 0: can every room be opened?
    public static boolean canOpenAll(int[][] rooms) {
        boolean[] seen = new boolean[rooms.length];
        enter(rooms, 0, seen);
        for (boolean b : seen) if (!b) return false;
        return true;
    }

    private static void enter(int[][] rooms, int r, boolean[] seen) {
        seen[r] = true;
        for (int key : rooms[r]) if (!seen[key]) enter(rooms, key, seen);
    }

    // Employees {id, importance, report ids...}: the importance of one and everyone below. Ids index a table.
    public static int totalImportance(int[][] employees, int id) {
        int maxId = 0;
        for (int[] e : employees) maxId = Math.max(maxId, e[0]);
        int[] row = new int[maxId + 1];
        for (int i = 0; i < employees.length; i++) row[employees[i][0]] = i;
        return importanceBelow(employees, row, id);
    }

    private static int importanceBelow(int[][] employees, int[] row, int id) {
        int[] e = employees[row[id]];
        int total = e[1];
        for (int k = 2; k < e.length; k++) total += importanceBelow(employees, row, e[k]);
        return total;
    }

    // A frog starts at node 1 of a tree and each second jumps to an unvisited neighbour at random, or stays when
    // there is none. The chance it is on `target` after t seconds.
    public static double frogChance(int n, int[][] edges, int t, int target) {
        int[][] links = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) links[i] = new int[]{edges[i][0] - 1, edges[i][1] - 1};
        return hop(LinkedNode.joined(n, links), 0, -1, t, target - 1);
    }

    private static double hop(int[][] adj, int at, int from, int t, int target) {
        int choices = adj[at].length - (from >= 0 ? 1 : 0);
        if (at == target) return t == 0 || choices == 0 ? 1.0 : 0.0;
        if (t == 0) return 0.0;
        for (int next : adj[at])
            if (next != from) {
                double p = hop(adj, next, at, t - 1, target);
                if (p > 0) return p / choices;
            }
        return 0.0;
    }

    // Roads a -> b between cities 0..n-1 that form a tree: how many must be turned so every city can reach 0.
    // Search out from 0 along roads either way; a road that points away from 0 must be turned.
    public static int roadsToTurn(int n, int[][] roads) {
        int[][] adj = LinkedNode.joined(n, roads);
        int[] deg = new int[n];
        int[][] away = new int[n][];
        for (int v = 0; v < n; v++) away[v] = new int[adj[v].length];
        for (int[] r : roads) { away[r[0]][deg[r[0]]++] = 1; away[r[1]][deg[r[1]]++] = 0; }
        return turnFrom(adj, away, 0, -1);
    }

    private static int turnFrom(int[][] adj, int[][] away, int city, int parent) {
        int count = 0;
        for (int k = 0; k < adj[city].length; k++) {
            int next = adj[city][k];
            if (next == parent) continue;
            count += away[city][k] + turnFrom(adj, away, next, city);
        }
        return count;
    }

    // Bombs {x, y, r}: one reaches another when the other's centre lies within its radius. Most bombs set off by one.
    public static int mostDetonated(int[][] bombs) {
        int n = bombs.length, best = 0;
        for (int start = 0; start < n; start++) best = Math.max(best, blast(bombs, start, new boolean[n]));
        return best;
    }

    private static int blast(int[][] b, int i, boolean[] seen) {
        seen[i] = true;
        int count = 1;
        for (int j = 0; j < b.length; j++) {
            long dx = b[i][0] - b[j][0], dy = b[i][1] - b[j][1], r = b[i][2];
            if (!seen[j] && dx * dx + dy * dy <= r * r) count += blast(b, j, seen);
        }
        return count;
    }

    // Each node has at most one way out (edges[v], -1 for none): the longest cycle, or -1. Walk from each node,
    // stamping the step each node was reached; meeting a node stamped on this same walk closes a cycle.
    public static int longestCycle(int[] edges) {
        int n = edges.length, clock = 1, best = -1;
        int[] stamp = new int[n], walk = new int[n];
        for (int start = 0; start < n; start++) {
            if (stamp[start] != 0) continue;
            int v = start, first = clock;
            while (v != -1 && stamp[v] == 0) { stamp[v] = clock++; walk[v] = start; v = edges[v]; }
            if (v != -1 && walk[v] == start && stamp[v] >= first) best = Math.max(best, clock - stamp[v]);
        }
        return best;
    }

    // A tree given by parents, a letter on each node: each node moves under its nearest ancestor with the same
    // letter, if any. Then the size of each subtree. While searching down, a stack per letter holds the
    // ancestors with that letter, so the nearest is its top.
    public static int[] subtreeSizesAfterMoves(int[] parent, String s) {
        int n = parent.length;
        int[][] children = childrenOf(parent);
        int[][] lastOf = new int[26][];
        for (int c = 0; c < 26; c++) lastOf[c] = newStack(n);
        int[] newParent = parent.clone();
        moveUnder(children, s, 0, lastOf, newParent);
        int[] size = new int[n];
        sizeOf(childrenOf(newParent), 0, size);
        return size;
    }

    private static int[][] childrenOf(int[] parent) {
        int n = parent.length;
        int[] count = new int[n];
        for (int v = 1; v < n; v++) count[parent[v]]++;
        int[][] ch = new int[n][];
        for (int v = 0; v < n; v++) ch[v] = new int[count[v]];
        int[] filled = new int[n];
        for (int v = 1; v < n; v++) ch[parent[v]][filled[parent[v]]++] = v;
        return ch;
    }

    private static void moveUnder(int[][] ch, String s, int v, int[][] lastOf, int[] newParent) {
        int c = s.charAt(v) - 'a';
        if (v != 0 && !isEmpty(lastOf[c])) newParent[v] = peek(lastOf[c]);
        push(lastOf[c], v);
        for (int w : ch[v]) moveUnder(ch, s, w, lastOf, newParent);
        pop(lastOf[c]);
    }

    private static int sizeOf(int[][] ch, int v, int[] size) {
        size[v] = 1;
        for (int w : ch[v]) size[v] += sizeOf(ch, w, size);
        return size[v];
    }

    // The head tells their reports, who tell theirs; each takes informTime minutes to pass it on.
    // The time until everyone knows is the slowest chain down from the head.
    public static int timeToInformAll(int n, int headID, int[] manager, int[] informTime) {
        int[][] reports = childrenOfManager(n, headID, manager);
        return slowestChain(reports, informTime, headID);
    }

    private static int[][] childrenOfManager(int n, int head, int[] manager) {
        int[] count = new int[n];
        for (int v = 0; v < n; v++) if (v != head) count[manager[v]]++;
        int[][] ch = new int[n][];
        for (int v = 0; v < n; v++) ch[v] = new int[count[v]];
        int[] filled = new int[n];
        for (int v = 0; v < n; v++) if (v != head) ch[manager[v]][filled[manager[v]]++] = v;
        return ch;
    }

    private static int slowestChain(int[][] reports, int[] informTime, int v) {
        int worst = 0;
        for (int w : reports[v]) worst = Math.max(worst, slowestChain(reports, informTime, w));
        return informTime[v] + worst;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] s = newStack(4);
        push(s, 1); push(s, 2); push(s, 3);
        assert peek(s) == 3 && size(s) == 3 && java.util.Arrays.equals(popAll(s), IndexArithmetic.reversed(new int[]{1, 2, 3})) && isEmpty(s);
        int[] keys = {5, 3, -1, 4, -1, -1, 7};
        assert undoByScanning(keys) == 7 && undoWithStack(keys) == 7;
        assert scoreTotal(new String[]{"5", "2", "C", "D", "+"}) == 30 && scoreTotal(new String[]{"5", "-2", "4", "C", "D", "9", "+", "+"}) == 27;
        assert sameAfterBackspaces("ab#c", "ad#c") && sameAfterBackspaces("a#c", "b") == false && typed("a##c").equals("c");
        assert removeRunsOfK("deeedbbcccbdaa", 3).equals("aa") && removeRunsOfK("abcd", 2).equals("abcd");
        assert canHappen(new int[]{1, 2, 3, 4, 5}, new int[]{4, 5, 3, 2, 1}) && !canHappen(new int[]{1, 2, 3, 4, 5}, new int[]{4, 3, 5, 1, 2});
        String[] b = buildSteps(new int[]{1, 3}, 3);
        assert b.length == 4 && b[0].equals("Push") && b[1].equals("Push") && b[2].equals("Pop") && b[3].equals("Push");
        assert buildSteps(new int[]{1, 2}, 4).length == 2;
        String[] h = browse("leetcode.com", new String[]{"visit google.com", "visit facebook.com", "visit youtube.com", "back 1", "back 1", "forward 1", "visit linkedin.com", "forward 2", "back 2", "back 7"});
        assert h.length == 6 && h[0].equals("facebook.com") && h[1].equals("google.com") && h[2].equals("facebook.com") && h[3].equals("linkedin.com") && h[4].equals("google.com") && h[5].equals("leetcode.com");
        assert clumsy(4) == 7 && clumsy(10) == 12 && clumsy(1) == 1;
        assert simplifyPath("/home/").equals("/home") && simplifyPath("/home//foo/").equals("/home/foo") && simplifyPath("/../").equals("/") && simplifyPath("/a/./b/../../c/").equals("/c");
        assert longestValidBrackets("(()") == 2 && longestValidBrackets(")()())") == 4 && longestValidBrackets("") == 0;
        int[] et = exclusiveTime(2, new String[]{"0:start:0", "1:start:2", "1:end:5", "0:end:6"});
        assert et[0] == 3 && et[1] == 4;
        assert smallestForPattern("IIIDIDDD").equals("123549876") && smallestForPattern("DDD").equals("4321");
        assert longestFilePath("docs\n\tnote.md") == 12 && longestFilePath("a") == 0;
        String listing = "cafe" + "\n" + "\tmenus" + "\n" + "\t\tdrinks.txt" + "\n" + "\torders";
        listing = listing + "\n" + "\t\t2026" + "\n" + "\t\t\tdecember.csv";
        assert longestFilePath(listing) == 29;
        assert validTags("<DIV>This is the first line <![CDATA[<div>]]></DIV>") && validTags("<DIV>>>  ![cdata[]] <![CDATA[<div>]>]]>]]>>]</DIV>");
        assert !validTags("<A>  <B> </A>   </B>") && !validTags("<DIV>  div tag is not closed  <DIV>") && !validTags("<A></A><B></B>");
        assert canOpenAll(new int[][]{{1}, {2}, {3}, {}}) && !canOpenAll(new int[][]{{1, 3}, {3, 0, 1}, {2}, {0}});
        assert totalImportance(new int[][]{{1, 5, 2, 3}, {2, 3}, {3, 3}}, 1) == 11 && totalImportance(new int[][]{{1, 2, 5}, {5, -3}}, 5) == -3;
        int[][] tree = {{1, 2}, {1, 3}, {1, 7}, {2, 4}, {2, 6}, {3, 5}};
        assert Math.abs(frogChance(7, tree, 2, 4) - 1.0 / 6) < 1e-9 && Math.abs(frogChance(7, tree, 1, 7) - 1.0 / 3) < 1e-9;
        assert roadsToTurn(6, new int[][]{{0, 1}, {1, 3}, {2, 3}, {4, 0}, {4, 5}}) == 3 && roadsToTurn(3, new int[][]{{1, 0}, {2, 0}}) == 0;
        assert mostDetonated(new int[][]{{2, 1, 3}, {6, 1, 4}}) == 2 && mostDetonated(new int[][]{{1, 1, 5}, {10, 10, 5}}) == 1;
        assert mostDetonated(new int[][]{{1, 2, 3}, {2, 3, 1}, {3, 4, 2}, {4, 5, 3}, {5, 6, 4}}) == 5;
        assert longestCycle(new int[]{3, 3, 4, 2, 3}) == 3 && longestCycle(new int[]{2, -1, 3, 1}) == -1;
        assert java.util.Arrays.equals(subtreeSizesAfterMoves(new int[]{-1, 0, 0, 1, 1, 1}, "abaabc"), new int[]{6, 3, 1, 1, 1, 1});
        assert java.util.Arrays.equals(subtreeSizesAfterMoves(new int[]{-1, 0, 4, 0, 1}, "abbba"), new int[]{5, 2, 1, 1, 1});
        assert timeToInformAll(6, 2, new int[]{2, 2, -1, 2, 2, 2}, new int[]{0, 0, 1, 0, 0, 0}) == 1 && timeToInformAll(1, 0, new int[]{-1}, new int[]{0}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 20_000;
        int[] keys = new int[2 * n];
        for (int i = 0; i < n; i++) { keys[i] = 100 + i % 900; keys[n + i] = -1; }   // a long order, then Undo all the way back
        steps = 0;
        long a = undoByScanning(keys);
        long scanning = steps;
        steps = 0;
        long b = undoWithStack(keys);
        System.out.println(n + " items then " + n + " Undos: scanning back read " + scanning + " places, the stack " + steps + " keys; totals " + a + " and " + b);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A row of boxes with a counter | new | `StopStack.newStack` |
| Put on top | new | `StopStack.push` |
| Take off the top | new | `StopStack.pop` |
| Look at the top | new | `StopStack.peek` |
| Empty or not, and how many | new | `StopStack.isEmpty` |
| How many are stored | new | `StopStack.size` |
| Take everything off, last first | new | `StopStack.popAll` |
| A row turned back to front, to check popAll | index-arithmetic | `IndexArithmetic.reversed` |
| The first try: scan back past cancelled items | new | `StopStack.undoByScanning` |
| Undo with a stack | new | `StopStack.undoWithStack` |
| Scores with cancel and double | new | `StopStack.scoreTotal` |
| Typing with backspaces | new | `StopStack.typed` |
| Two typings compared | new | `StopStack.sameAfterBackspaces` |
| Remove runs of k equal letters | new | `StopStack.removeRunsOfK` |
| Could these pops have happened | new | `StopStack.canHappen` |
| Pushes and pops to build a row | new | `StopStack.buildSteps` |
| A browser's back and forward | new | `StopStack.browse` |
| Times and divide on the top first | new | `StopStack.clumsy` |
| A folder path with dots | new | `StopStack.simplifyPath` |
| The longest well-formed brackets | new | `StopStack.longestValidBrackets` |
| Time spent in each nested call | new | `StopStack.exclusiveTime` |
| Smallest number for an up-down pattern | new | `StopStack.smallestForPattern` |
| The longest file path in a listing | new | `StopStack.longestFilePath` |
| Tags matched like brackets | new | `StopStack.validTags` |
| Keys that open rooms, followed deep | new | `StopStack.canOpenAll` |
| Importance of a boss and everyone below | new | `StopStack.totalImportance` |
| Links into a row of rows | linked-node | `LinkedNode.joined` |
| A frog's chance on a tree | new | `StopStack.frogChance` |
| Roads to turn toward city 0 | new | `StopStack.roadsToTurn` |
| Bombs that set off bombs | new | `StopStack.mostDetonated` |
| The longest cycle with one way out each | new | `StopStack.longestCycle` |
| Move under the nearest same letter, then sizes | new | `StopStack.subtreeSizesAfterMoves` |
| The slowest chain of news | new | `StopStack.timeToInformAll` |

## What it costs

A push, a pop and a look at the top each cost one step, whatever the stack holds, and the stack needs one box per item still standing. Undo through 20,000 items took 40,000 steps against 200,010,000 for scanning back. A depth-first search visits each node once and follows each link once, and its calls stack up as deep as the longest path it follows.

## Where it came from

The stack was described by Alan Turing in 1946 for returning from subroutines, and Klaus Samelson and Friedrich L. Bauer patented a stack method for evaluating expressions in 1957 [label: documented] [src: Wikipedia, Stack (abstract data type)]. Depth-first search was used in the nineteenth century by Charles Pierre Trémaux to solve mazes [label: documented] [src: Wikipedia, Depth-first search].

## Unlocked

- LC 32 Longest Valid Parentheses · anchor
- LC 71 Simplify Path · anchor
- LC 636 Exclusive Time of Functions · anchor
- LC 682 Baseball Game · anchor
- LC 690 Employee Importance · anchor
- LC 841 Keys and Rooms · anchor
- LC 844 Backspace String Compare · anchor
- LC 946 Validate Stack Sequences · anchor
- LC 1006 Clumsy Factorial · anchor
- LC 1441 Build an Array With Stack Operations · anchor
- LC 1472 Design Browser History · anchor
- LC 439 Ternary Expression Parser · anchor
- LC 536 Construct Binary Tree from String · anchor
- LC 1377 Frog Position After T Seconds · structure
- LC 1466 Reorder Routes to Make All Paths Lead to the City Zero · structure
- LC 2101 Detonate the Maximum Bombs · structure
- LC 2360 Longest Cycle in a Graph · structure
- LC 2375 Construct Smallest Number From DI String · structure
- LC 3331 Find Subtree Sizes After Changes · structure
- LC 1516 Move Sub-Tree of N-Ary Tree · structure
- LC 4103 Remove Elements by Type and Color · structure
- LC 388 Longest Absolute File Path · constraint
- LC 1209 Remove All Adjacent Duplicates in String II · constraint
- LC 1376 Time Needed to Inform All Employees · constraint
- LC 591 Tag Validator · combo

## The hook

The club's raffle uses tickets numbered 1 to 100,000, and the prize rule says a ticket wins a bonus for every smaller ticket number that divides it. To score each ticket, you could test every possible divisor of every ticket, which is a lot of division. The sieve once crossed off multiples by stepping through them. Could you go the other way here too, and from each number step through all of its multiples, so that every ticket is reached by each of its divisors without a single division?
