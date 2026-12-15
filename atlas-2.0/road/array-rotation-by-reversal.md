---
stop: array-rotation-by-reversal
title: Array rotation by reversal
class: ArrayRotationByReversal
builds_on: swap-two-boxes
ideas: I-A0044
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café's old till keeps the year as a single row of 365 numbers, day 0 in the first box and day 364 in the last. The treasurer wants the chart to open on day 230, the first day of the year's best stretch, with days 230 to 364 at the front and days 0 to 229 after them, in order. The till has room for that one row and a couple of spare numbers, not for a second copy of the year. So every number has to be moved into its new box inside the row it already lives in, and nothing may be lost on the way.

## In hand

Swap two boxes gave you the spare hand: to exchange two values, hold one while the other moves across. It also gave you `reverse`, two fingers that start at the ends of a stretch and swap their way inward until they meet. You know `%` gives the remainder, so box i moved k places round a ring of n boxes lands in box (i + k) % n.

## First try

Turn the row round by one place: hold the last number, move every other number one box to the right, and put the held number in the first box. Do that 135 times, because moving day 230 to the front means turning the row 135 places to the right. It works and needs only the one spare number. With a second row the job is one sweep instead: copy box i to box (i + k) % n of the new row, and copy it back.

## The wall

One place at a time cost 49,275 moves for 135 places, every number shifted 135 times. The second row cost only 365 moves, but it needs 365 more boxes, which is the one thing the till does not have. And the plain step of sending box i straight to box (i + k) % n in place overwrites the number already sitting there before it has been moved.

## The turn

Reversing changes order without needing room, and three reversals rotate. Reverse the whole row: days 364 down to 0. Now the 135 days that belong at the front are at the front, but backwards, and the 230 days that belong at the back are at the back, also backwards. Reverse the first 135 boxes and the last 230 boxes separately, and both halves come out the right way round. Each reversal is two fingers swapping inward, so the whole rotation costs about one swap per number, 364 swaps here, and uses only the spare hand.

Two small cares make it safe. Rotating by n changes nothing, so cut k down to k % n first. A turn to the left by k is a turn to the right by n minus k. Several turns, some left and some right, add up to one net turn, so add them up and rotate once. And to rotate only some of the boxes, such as the days that made money, gather them, rotate that shorter row, and put them back into the same boxes.

## The tool

```java
public class ArrayRotationByReversal {
    public static long rounds;                           // values moved

    // The first try: move everything one place right, carrying the last value round to the front; do it k times.
    public static void rotateOneStepAtATime(int[] a, int k) {
        int n = a.length;
        for (int step = 0; step < k; step++) {
            int last = a[n - 1];
            for (int i = n - 1; i > 0; i--) { rounds++; a[i] = a[i - 1]; }
            a[0] = last;
            rounds++;
        }
    }

    // With room for a second row: value i goes to box (i + k) % n of the copy, then the copy comes back.
    public static void rotateWithCopy(int[] a, int k) {
        int n = a.length;
        int[] copy = new int[n];
        for (int i = 0; i < n; i++) { rounds++; copy[(i + k) % n] = a[i]; }
        for (int i = 0; i < n; i++) a[i] = copy[i];
    }

    // In place: reverse the whole row, then reverse the first k and the rest. Each reversal is two fingers swapping inward.
    // Rotating by n changes nothing, so k is first cut down to k % n.
    public static void rotate(int[] a, int k) {
        int n = a.length;
        if (n == 0) return;
        k %= n;
        SwapTwoBoxes.reverse(a, 0, n - 1);
        SwapTwoBoxes.reverse(a, 0, k - 1);
        SwapTwoBoxes.reverse(a, k, n - 1);
    }

    // Left by k is right by n - k.
    public static void rotateLeft(int[] a, int k) {
        int n = a.length;
        if (n == 0) return;
        rotate(a, n - k % n);
    }

    // Letters too: the same three reversals on a row of characters.
    public static String rotateText(String s, int k) {
        char[] c = s.toCharArray();
        int n = c.length;
        if (n == 0) return s;
        k = ((k % n) + n) % n;                           // a negative k means to the left
        SwapTwoBoxes.reverse(c, 0, n - 1);
        SwapTwoBoxes.reverse(c, 0, k - 1);
        SwapTwoBoxes.reverse(c, k, n - 1);
        return new String(c);
    }

    // Several shifts in a row, each left or right, add up to one: sum them, then rotate once.
    public static String afterShifts(String s, int[][] shifts) {
        int net = 0;
        for (int[] sh : shifts) net += sh[0] == 0 ? -sh[1] : sh[1];   // 0 means left, 1 means right
        return rotateText(s, net);
    }

    // Rotate only the days that made money, k places to the left among themselves; loss days keep their boxes.
    // Gather them, rotate the gathered row, and put them back in the same boxes.
    public static void rotateOnlyGoodDays(int[] a, int k) {
        int count = 0;
        for (int x : a) if (x >= 0) count++;
        int[] good = new int[count];
        int g = 0;
        for (int x : a) if (x >= 0) good[g++] = x;
        rotateLeft(good, k);
        g = 0;
        for (int i = 0; i < a.length; i++) if (a[i] >= 0) a[i] = good[g++];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] a = {1, 2, 3, 4, 5, 6, 7};
        rotate(a, 3);
        assert a[0] == 5 && a[1] == 6 && a[2] == 7 && a[3] == 1 && a[6] == 4;
        int[] b = {-1, -100, 3, 99};
        rotate(b, 2);
        assert b[0] == 3 && b[1] == 99 && b[2] == -1 && b[3] == -100;
        int[] c = {1, 2, 3};
        rotate(c, 10);                                   // 10 % 3 = 1
        assert c[0] == 3 && c[1] == 1 && c[2] == 2;
        int[] d = {1, 2, 3, 4, 5};
        rotateLeft(d, 2);
        assert d[0] == 3 && d[4] == 2;
        int[] e = {1, 2, 3, 4, 5};
        rounds = 0;
        rotateOneStepAtATime(e, 2);
        assert e[0] == 4 && e[1] == 5 && rounds == 10;
        assert rotateText("abcdefg", 2).equals("fgabcde") && rotateText("abcdefg", -2).equals("cdefgab");
        assert afterShifts("abc", new int[][]{{0, 1}, {1, 2}}).equals("cab");
        assert afterShifts("abcdefg", new int[][]{{1, 1}, {1, 1}, {0, 2}, {1, 3}}).equals("efgabcd");
        int[] f = {1, -2, 3, -4, 5};
        rotateOnlyGoodDays(f, 1);
        assert f[0] == 3 && f[1] == -2 && f[2] == 5 && f[3] == -4 && f[4] == 1;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = new int[365];
        for (int i = 0; i < 365; i++) year[i] = i;
        int[] one = year.clone();
        rounds = 0;
        rotateOneStepAtATime(one, 365 - 230);
        long slow = rounds;
        int[] two = year.clone();
        rounds = 0;
        rotateWithCopy(two, 365 - 230);
        long copied = rounds;
        int[] three = year.clone();
        SwapTwoBoxes.rounds = 0;
        rotate(three, 365 - 230);
        System.out.println("365 days, day 230 to the front: " + slow + " moves one step at a time, " + copied + " with a second row, " + SwapTwoBoxes.rounds + " swaps in place");
        System.out.println("first box now holds day " + three[0] + ", last box day " + three[364]);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: one place at a time, k times | new | `ArrayRotationByReversal.rotateOneStepAtATime` |
| A second row, each value to (i + k) % n | new | `ArrayRotationByReversal.rotateWithCopy` |
| Two fingers swapping inward | swap-two-boxes | `SwapTwoBoxes.reverse` |
| Reverse all, then the first k, then the rest | new | `ArrayRotationByReversal.rotate` |
| Left by k is right by n minus k | new | `ArrayRotationByReversal.rotateLeft` |
| Three reversals on a row of letters | new | `ArrayRotationByReversal.rotateText` |
| Many shifts add up to one | new | `ArrayRotationByReversal.afterShifts` |
| Rotate only some boxes among themselves | new | `ArrayRotationByReversal.rotateOnlyGoodDays` |

## What it costs

Three reversals touch every box twice and cost about n swaps in all, 364 for the year, with one spare value of memory. The copy costs n moves and n extra boxes; one place at a time costs n moves per place, 49,275 for 135 places. Rotating only some boxes costs a gather and a put-back, plus a row the size of the boxes moved.

## Where it came from

Rotating by three reversals is an old programmers' trick; Jon Bentley presents it in Programming Pearls, where it is credited to folklore and to its use in text editors [label: documented] [src: Wikipedia, Programming Pearls].

## Unlocked

- LC 189 Rotate Array · anchor
- LC 1427 Perform String Shifts · structure
- LC 3819 Rotate Non Negative Elements · constraint

## The hook

The café also keeps a comment book, and the treasurer has typed this year's comments into the till as one long line of letters and spaces. She would like to know how many words the customers wrote, which word they used most and how long the longest comment was. The till sees only a row of characters, though, one after another, with no idea where one word ends and the next begins. How do you cut a line of text into its words?
