---
stop: generate-binary-numbers-with-queue
title: Generate binary numbers with queue
class: GenerateBinaryNumbersWithQueue
builds_on: linked-node
ideas: I-A0177
borrows:
status: draft
date: 2026-12-16
---

## The scene

A teacher is preparing a counting exercise and wants the binary forms of the numbers 1 to 1,000,000 printed in order, one form per line on a long sheet: 1, 10, 11, 100, 101 and on to 11110100001001000000. The class will look for patterns in how the forms grow. The printing program writes each form as a string, and the teacher would like it to finish before the lesson, so the work of writing out all of those characters matters a great deal.


## In hand

From stop 26 (linked node) the queue used by breadth-first search: take the point at the front, put its unvisited neighbours at the end, so that points come out in rounds by their distance from the start.


## First try

Write each number in binary by halving it again and again, putting each remainder in front of the digits found so far, until the number itself is worn down to zero.


## The wall

Putting a digit in front of a string means writing the whole string again, so a twenty-digit form is written over and over as it grows. The million forms cost 190,077,265 characters written, about ten times the characters actually printed.


## The turn

The forms in order are a queue. Start with 1. Take the form at the front and put it at the end twice, once with 0 added and once with 1, so 1 gives 10 and 11, then 10 gives 100 and 101. Each form is its parent plus one digit, and the list being built is the queue itself: the front is the next form to read, the end the next free place. The million forms cost 18,951,445 characters.


## The tool

```java
public class GenerateBinaryNumbersWithQueue {
    public static long work;                             // characters written

    // The first try: write each number in binary by halving, putting each remainder in front of the
    // digits so far. Putting a digit in front of a string writes the whole string again.
    public static String[] byHalving(int n) {
        String[] out = new String[n];
        for (int i = 1; i <= n; i++) {
            String s = "";
            for (int x = i; x > 0; x /= 2) {
                s = (x % 2) + s;
                work += s.length();
            }
            out[i - 1] = s;
        }
        return out;
    }

    // The turn: the binary forms in order are a queue. Start with 1; take the form at the front and put it
    // back at the end twice, once with a 0 added and once with a 1. The list being built is the queue
    // itself: the front is the next form to read, the end is the next free place.
    public static String[] byQueue(int n) {
        String[] out = new String[n];
        if (n == 0) return out;
        out[0] = "1";
        work++;
        int end = 1;
        for (int front = 0; end < n; front++) {
            for (char d = '0'; d <= '1' && end < n; d++) {
                out[end] = out[front] + d;
                work += out[end].length();
                end++;
            }
        }
        return out;
    }

    // The same order as a walk from 1 over the links i to 2i and 2i + 1, which is what the queue visits.
    public static int[] visitOrder(int n) {
        int[][] links = new int[n + 1][];
        for (int i = 0; i <= n; i++) {
            int k = 0;
            int[] two = new int[2];
            if (i >= 1 && 2 * i <= n) two[k++] = 2 * i;
            if (i >= 1 && 2 * i + 1 <= n) two[k++] = 2 * i + 1;
            links[i] = new int[k];
            for (int j = 0; j < k; j++) links[i][j] = two[j];
        }
        int[] depth = LinkedNode.distancesFrom(links, 1);
        int[] order = new int[n];
        int at = 0;
        for (int d = 0; at < n; d++)
            for (int i = 1; i <= n; i++) if (depth[i] == d) order[at++] = i;
        return order;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert String.join(" ", byQueue(5)).equals("1 10 11 100 101");
        assert String.join(" ", byHalving(5)).equals("1 10 11 100 101");
        String[] a = byHalving(300), b = byQueue(300);
        int[] order = visitOrder(300);
        for (int i = 0; i < 300; i++) assert a[i].equals(b[i]) && order[i] == i + 1 && Integer.parseInt(b[i], 2) == i + 1;
        work = 0; String[] slow = byHalving(1_000_000); long halved = work;
        work = 0; String[] fast = byQueue(1_000_000); long queued = work;
        assert slow[999_999].equals(fast[999_999]) && fast[999_999].equals("11110100001001000000");
        assert halved == 190_077_265 && queued == 18_951_445;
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
| Distances by rounds, with a queue | linked-node | `LinkedNode.distancesFrom` |
| First try: halving, digit in front | new | `GenerateBinaryNumbersWithQueue.byHalving` |
| Take the front, add 0 and 1 at the end | new | `GenerateBinaryNumbersWithQueue.byQueue` |
| The order the queue visits, from 1 to 2i and 2i plus 1 | new | `GenerateBinaryNumbersWithQueue.visitOrder` |


## What it costs

Each form is written once from its parent with one more digit, so time in step with the characters printed, and the list of forms is the only room used.


## Where it came from

Generating the binary numbers in order with a queue, each form spawning two longer ones, is a common teaching exercise for queues [label: folklore].


## Unlocked

- LC 1256 Encode Number · anchor


## The hook

A van's route is a chain of 5,000 cards, each naming the next stop, and the route sheet may not be changed. The driver wants the stops read out from last to first for the trip home. Walking from the first card to each stop in turn is slow. Is there a better way?
