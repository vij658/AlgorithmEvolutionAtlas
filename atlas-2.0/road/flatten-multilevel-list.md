---
stop: flatten-multilevel-list
title: Flatten multilevel list
class: FlattenMultilevelList
builds_on: stack
ideas: I-A0140
borrows:
status: draft
date: 2026-12-16
---

## The scene

The handbook's contents are stored as a list of 100,000 headings, each linked to the one before and the one after. Any heading may hang a whole list of subheadings under it, and a subheading may hang its own, down to six levels. The typesetter's new program wants one flat list in reading order, every heading followed by everything under it, still linked both ways and with nothing hanging. The handbook goes to the typesetter on Wednesday, and the old contents cannot be retyped by hand.


## In hand

From stop 41 (stack) the pile of numbers where the newest one put on is the first taken off. From stop 28 (linked list) and the reversal at stop 68, the links between cards, changed one card at a time without losing the rest of the list.


## First try

Read from the top for the first heading with a list hanging under it. Splice that list in right after the heading, walking along it to find its end, and start again from the top. Stop when no heading has anything under it.


## The wall

Every splice reads the list again from the top, past everything already flattened. For 100,000 headings that comes to 426,721,845 headings stepped over, and twice the contents would take about four times as long, because both the number of splices and the length of each rescan double.


## The turn

Make one pass from the top. At a heading with a list under it, the heading that came after it must wait, so put it on a stack. Splice the list in and carry on into it. When a list runs out, take the newest waiting heading off the stack and link it on. The stack holds the places to come back to, deepest first. Each heading is passed once: 100,000 steps.


## The tool

```java
public class FlattenMultilevelList {
    public static long looks;                            // entries stepped over, so we can count the work

    public static class Node {
        public int val;
        public Node prev, next, child;
        public Node(int val) { this.val = val; }
    }

    // The contents: entries numbered 1 to n in reading order, as a list of headings where a heading may
    // hang a list of subheadings under it, down to six levels.
    public static Node contents(int n, long seed) {
        Node[] all = new Node[n + 2];
        for (int v = 1; v <= n; v++) all[v] = new Node(v);
        long[] x = {seed};
        return level(all, 1, n, 0, x);
    }

    private static Node level(Node[] all, int lo, int hi, int depth, long[] x) {
        Node first = all[lo], last = null;
        int v = lo;
        while (v <= hi) {
            Node at = all[v];
            if (last != null) { last.next = at; at.prev = last; }
            last = at;
            x[0] = x[0] * 6364136223846793005L + 1442695040888963407L;
            int left = hi - v;
            if (depth < 6 && left > 1 && (x[0] >>> 33) % 10 == 0) {
                int size = 1 + (int) ((x[0] >>> 40) % Math.min(left - 1, 40));
                at.child = level(all, v + 1, v + size, depth + 1, x);
                v += size + 1;
            } else v++;
        }
        return first;
    }

    // The first try: read from the top for the first entry with a list hanging under it, splice that list in
    // right after the entry (walking it to find its end), and start again from the top. Stop when none is left.
    public static Node flattenByRescanning(Node head) {
        while (true) {
            Node at = head;
            while (at != null && at.child == null) { at = at.next; looks++; }
            if (at == null) return head;
            Node sub = at.child, end = sub;
            while (end.next != null) { end = end.next; looks++; }
            end.next = at.next;
            if (at.next != null) at.next.prev = end;
            at.next = sub; sub.prev = at; at.child = null;
        }
    }

    // The turn: one pass from the top. At an entry with a list under it, keep what came after the entry on a
    // stack, splice the list in, and go on into it. At the end of a list, take back the newest kept entry.
    public static Node flatten(Node head, int n) {
        Node[] byVal = new Node[n + 1];                    // the kept entries, found again by number
        int[] kept = StopStack.newStack(n);
        Node at = head;
        while (at != null) {
            looks++;
            if (at.child != null) {
                if (at.next != null) { byVal[at.next.val] = at.next; StopStack.push(kept, at.next.val); }
                at.next = at.child; at.child.prev = at; at.child = null;
            } else if (at.next == null && !StopStack.isEmpty(kept)) {
                Node back = byVal[StopStack.pop(kept)];
                at.next = back; back.prev = at;
            }
            at = at.next;
        }
        return head;
    }

    // ---- the checks (not part of the tool)
    private static boolean readsInOrder(Node head, int n) {
        int want = 1;
        Node before = null;
        for (Node a = head; a != null; a = a.next) {
            if (a.val != want++ || a.child != null || a.prev != before) return false;
            before = a;
        }
        return want == n + 1;
    }

    public static void selfCheck() {
        for (long seed = 1; seed <= 30; seed++) {
            assert readsInOrder(flatten(contents(300, seed), 300), 300);
            assert readsInOrder(flattenByRescanning(contents(300, seed)), 300);
        }
        assert readsInOrder(flatten(contents(1, 5), 1), 1);
        // LC 430's first example: 1-2-3-4-5-6, 7-8-9-10 under 3, 11-12 under 8, reading 1 2 3 7 8 11 12 9 10 4 5 6.
        Node[] e = new Node[13];
        for (int v = 1; v <= 12; v++) e[v] = new Node(v);
        int[][] links = {{1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {7, 8}, {8, 9}, {9, 10}, {11, 12}};
        for (int[] l : links) { e[l[0]].next = e[l[1]]; e[l[1]].prev = e[l[0]]; }
        e[3].child = e[7]; e[8].child = e[11];
        StringBuilder s = new StringBuilder();
        for (Node a = flatten(e[1], 12); a != null; a = a.next) s.append(a.val).append(' ');
        assert s.toString().equals("1 2 3 7 8 11 12 9 10 4 5 6 ");
        looks = 0; Node slow = flattenByRescanning(contents(100_000, 2026L)); long rescanned = looks;
        looks = 0; Node fast = flatten(contents(100_000, 2026L), 100_000); long once = looks;
        assert readsInOrder(slow, 100_000) && readsInOrder(fast, 100_000);
        assert rescanned == 426_721_845 && once == 100_000;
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
| A stack of waiting headings | stack | `StopStack.push` |
| Take back the newest | stack | `StopStack.pop` |
| The handbook's contents | new | `FlattenMultilevelList.contents` |
| First try: rescan from the top | new | `FlattenMultilevelList.flattenByRescanning` |
| One pass with a stack | new | `FlattenMultilevelList.flatten` |


## What it costs

One step per heading, so time in step with the size of the contents, and a stack that holds one waiting heading for each list still open.


## Where it came from

Flattening nested lists depth first with a stack of continuations is a standard technique with no single first source [label: folklore].


## Unlocked

- LC 430 Flatten a Multilevel Doubly Linked List · anchor


## The hook

The catalogue must drop a discontinued part number from its search tree. A part with nothing under it simply goes, but one with branches on both sides leaves a hole that both branches need. Writing the tree to tape without that part and reading it back costs 100,000 reads. Can the hole be patched where it is?
