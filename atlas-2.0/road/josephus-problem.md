---
stop: josephus-problem
title: Josephus problem
class: JosephusProblem
builds_on: modular-arithmetic
ideas: I-A0962
borrows:
status: draft
date: 2026-12-16
---

## The scene

A games club plays a counting-out game at its yearly gathering. All 100,000 players stand in a circle, numbered 1 upward, and the counting goes round the circle: every seventh player still standing steps out, and the counting carries on from the next one. The last player left wins the prize. Before the game the club wants to print the number of the winning place, so that it can check the referees' own count at the very end of the evening.


## In hand

From stop 9 (modular arithmetic) the remainder after dividing by a number, which wraps a count round a circle the way the hours wrap round a clock face.


## First try

Seat the players in a row and count round it with a remainder, taking out every seventh one and closing the gap by moving everyone after them one place along. When one is left, that is the winner.


## The wall

Every player taken out moves everyone after them, so the game moves players 2,692,341,946 times before the winner, place 27,152, is known. A circle with twice as many players would mean about four times as many moves again.


## The turn

Once the first player steps out, the game goes on as a circle of 99,999 players, counted from the one just after. So the winning place among n players is the winning place among n minus 1 moved on by 7, wrapping round with the remainder by n. With one player the place is the first. Climb from one player up to 100,000: 99,999 steps, and the same place 27,152.


## The tool

```java
public class JosephusProblem {
    public static long work;                             // places moved or steps taken

    // The first try: seat the people in a row and count round it, taking out every k-th one and closing the
    // gap by moving everyone after them one place along. Returns the survivor's number, counting from 1.
    public static int survivorByCounting(int n, int k) {
        int[] row = new int[n];
        for (int i = 0; i < n; i++) row[i] = i + 1;
        int size = n, at = 0;
        while (size > 1) {
            at = (at + k - 1) % size;                    // the k-th person from here, wrapping round
            for (int i = at; i + 1 < size; i++) { work++; row[i] = row[i + 1]; }
            size--;
            if (at == size) at = 0;
        }
        return row[0];
    }

    // The turn: after the first person is out, the game goes on with n - 1 people, starting just after the
    // one who left. So the survivor's place among n is the place among n - 1, moved on by k, wrapping round
    // modulo n. With one person the place is 0. Climb from 1 person up to n.
    public static int survivor(int n, int k) {
        int place = 0;
        for (int m = 2; m <= n; m++) {
            work++;
            place = (place + k) % m;
        }
        return place + 1;
    }

    // Find the Winner of the Circular Game: friends 1 to n, every k-th one leaves.
    public static int findTheWinner(int n, int k) {
        return survivor(n, k);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1823: n 5, k 2 gives 3; n 6, k 5 gives 1.
        assert findTheWinner(5, 2) == 3 && findTheWinner(6, 5) == 1;
        assert survivorByCounting(5, 2) == 3 && survivorByCounting(6, 5) == 1;
        // The story's own case: 41 people, every third one, and the last place is 31.
        assert survivor(41, 3) == 31;
        for (int n = 1; n <= 60; n++)
            for (int k = 1; k <= 9; k++) assert survivor(n, k) == survivorByCounting(n, k);
        work = 0; int slow = survivorByCounting(100_000, 7); long moved = work;
        work = 0; int fast = survivor(100_000, 7); long stepped = work;
        assert slow == fast && fast == 27_152 && moved == 2_692_341_946L && stepped == 99_999;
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
| First try: a row, closing every gap | new | `JosephusProblem.survivorByCounting` |
| The place for n from the place for n minus 1 | new | `JosephusProblem.survivor` |
| The winner of the circular game | new | `JosephusProblem.findTheWinner` |


## What it costs

One step and one remainder for each size of circle from 2 up to the number of players, so time in step with the players, and a single number kept.


## Where it came from

The counting-out puzzle is named after Flavius Josephus's account of the siege of Jotapata; the recurrence is in Graham, Knuth and Patashnik's Concrete Mathematics [label: documented] [src: Graham, Knuth, Patashnik, Concrete Mathematics, 1989, section 1.3].


## Unlocked

- LC 1823 Find the Winner of the Circular Game · anchor


## The hook

A string of 20 digits is to be split into two or more numbers, each exactly one less than the number before it, as 100, 99 and 98 would be. Trying every way to cut the string means a great many cuts. Can a search read each next number as it goes and give up early?
