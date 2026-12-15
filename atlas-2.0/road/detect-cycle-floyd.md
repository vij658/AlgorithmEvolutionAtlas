---
stop: detect-cycle-floyd
title: Detect cycle (Floyd)
class: DetectCycleFloyd
builds_on: fast-and-slow-pointers
ideas: I-A0125 I-A0126 I-A0043
borrows:
status: draft
date: 2026-12-15
---

## The scene

The children's treasure trail runs through 1,000,000 numbered clue cards, starting at card 0, and each card names the card to go to next. The printer's mistake is on the last card: instead of saying the trail is over, it names a card the trail has already passed, so anyone following it goes round the same stretch for ever. The organisers want to know whether a trail has such a loop, and if so which card it starts at, so they can reprint the card that points there. The same printer also sent a box of 1,000,001 raffle tickets numbered 1 to 1,000,000, so one number was printed twice. Which one?


## In hand

From Fast and slow pointers: two fingers moving the same way at different paces over one row, the fast one reading every place and the slow one keeping the place where the next kept item goes. The slow finger never passes the fast one, and neither ever goes back.


## First try

Follow the trail and tick off every card on a list as it is reached. The first card that is already ticked is where the loop starts, and if the trail ends no card is ever ticked twice. On the misprinted trail that finds card 912,540 after 1,000,001 moves.


## The wall

The tick list is as long as the trail: a million entries to answer one question. Without the list, the only way to know whether a card came up before is to walk the trail again from the start before every move. On a small trail of 5,000 cards with a loop that already costs 12,500,501 moves, and on the full trail it would be about half a million million. Neither the list nor the rewalking is acceptable.


## The turn

Send two walkers along the trail, a slow one moving one card at a time and a fast one moving two. If the trail ends, the fast walker reaches the end first and there is no loop. If there is a loop, both walkers end up going round it, and once both are inside, the fast one gains one card on the slow one at every move, so it catches it within one lap. Now count: when they meet, the slow walker has gone some distance d, the fast one 2d, and the extra d is a whole number of laps. So walking from the meeting card the distance from the start to the loop's first card lands exactly on that first card. Put one walker back at the start, move both one card at a time, and they meet on the card where the loop begins. The raffle tickets are the same puzzle: read each ticket's number as pointing to a place in the box, and the two tickets with one number point to the same place, which is where the loop starts.


## The tool

```java
public class DetectCycleFloyd {
    public static long steps;                            // moves along the trail, by any walker

    // The trail starts at card 0, and card next[i] follows card i, and -1 means the trail ends there. The cards are visited
    // in a shuffled order from the first card; the misprinted last card sends the trail back to the card
    // in place loopAt of that order. A loopAt of -1 means no misprint.
    public static int[] trail(int n, int loopAt, long seed) {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        long x = seed;
        for (int i = n - 1; i > 1; i--) {               // card 0 stays first
            x = x * 6364136223846793005L + 1442695040888963407L;
            int k = 1 + (int) ((x >>> 33) % i);
            int t = order[i]; order[i] = order[k]; order[k] = t;
        }
        int[] next = new int[n];
        for (int i = 0; i + 1 < n; i++) next[order[i]] = order[i + 1];
        next[order[n - 1]] = loopAt < 0 ? -1 : order[loopAt];
        return next;
    }

    // The first try: tick every card off as it is reached; the first card already ticked is where the loop starts.
    public static int loopStartByTicking(int[] next, int start) {
        boolean[] ticked = new boolean[next.length];
        for (int c = start; c >= 0; c = next[c]) {
            steps++;
            if (ticked[c]) return c;
            ticked[c] = true;
        }
        return -1;
    }

    // With no list: before each move, walk the trail again from the start to see whether this card came up before.
    public static int loopStartByRewalking(int[] next, int start) {
        int k = 0;
        for (int c = start; c >= 0; c = next[c], k++) {
            int d = start;
            for (int j = 0; j < k; j++, d = next[d]) {
                steps++;
                if (d == c) return c;
            }
        }
        return -1;
    }

    // The turn: a slow walker moves one card at a time and a fast one two. If the trail ends, there is no loop.
    // Otherwise the fast walker laps the slow one inside the loop. Then one walker goes back to the start and both
    // move one card at a time: they meet on the card where the loop begins.
    public static int loopStart(int[] next, int start) {
        int slow = start, fast = start;
        while (true) {
            if (fast < 0 || next[fast] < 0) return -1;
            slow = next[slow];
            fast = next[next[fast]];
            steps += 3;
            if (slow == fast) break;
        }
        slow = start;
        while (slow != fast) {
            slow = next[slow];
            fast = next[fast];
            steps += 2;
        }
        return slow;
    }

    // How many cards the loop holds: from a card inside it, walk round until back there.
    public static int loopLength(int[] next, int inside) {
        int len = 1;
        for (int c = next[inside]; c != inside; c = next[c]) { len++; steps++; }
        return len;
    }

    // LC 287: n + 1 numbers from 1 to n, one of them repeated. Read each number as a pointer to a place:
    // place i points to nums[i]. Two places point to the repeated number, so that is where the loop begins.
    public static int duplicate(int[] nums) {
        return loopStart(nums, 0);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 1_000_000;
        int[] next = trail(n, 637_214, 142_2026L);
        steps = 0; int ticked = loopStartByTicking(next, 0); long tickSteps = steps;
        steps = 0; int floyd = loopStart(next, 0); long floydSteps = steps;
        steps = 0; int len = loopLength(next, floyd);
        int[] clean = trail(n, -1, 142_2026L);
        steps = 0; int none = loopStart(clean, 0); long noneSteps = steps;

        int[] small = trail(5_000, 3_000, 287_2026L);
        steps = 0; int rewalked = loopStartByRewalking(small, 0); long rewalkSteps = steps;
        steps = 0; int smallFloyd = loopStart(small, 0); long smallFloydSteps = steps;

        int[] nums = new int[n + 1];                     // the numbers 1 to n, with 271,828 printed twice, shuffled
        for (int i = 0; i < n; i++) nums[i] = i + 1;
        nums[n] = 271_828;
        long x = 287_2027L;
        for (int i = n; i > 0; i--) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int k = (int) ((x >>> 33) % (i + 1));
            int s = nums[i]; nums[i] = nums[k]; nums[k] = s;
        }
        steps = 0; int dup = duplicate(nums); long dupSteps = steps;

        assert ticked == 912_540 && floyd == ticked && len == 362_786;
        assert tickSteps == 1_000_001 && floydSteps == 3_451_144;
        assert none == -1 && noneSteps == 1_500_000;
        assert rewalked == 3_989 && smallFloyd == rewalked && rewalkSteps == 12_500_501 && smallFloydSteps == 18_000;
        assert dup == 271_828 && dupSteps == 3_321_977;
        assert loopStart(new int[] {1, 2, 3, 1}, 0) == 1 && loopStart(new int[] {1, 0}, 0) == 0 && loopStart(new int[] {-1}, 0) == -1;
        assert duplicate(new int[] {1, 3, 4, 2, 2}) == 2 && duplicate(new int[] {3, 1, 3, 4, 2}) == 3 && duplicate(new int[] {3, 3, 3, 3, 3}) == 3;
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
| The shuffled trail, with or without a misprint | new | `DetectCycleFloyd.trail` |
| The first try: tick every card | new | `DetectCycleFloyd.loopStartByTicking` |
| With no list: walk again from the start before every move | new | `DetectCycleFloyd.loopStartByRewalking` |
| A slow and a fast walker, then both at one pace from the start | new | `DetectCycleFloyd.loopStart` |
| Walk round the loop once to measure it | new | `DetectCycleFloyd.loopLength` |
| The repeated raffle number, as the start of a loop | new | `DetectCycleFloyd.duplicate` |


## What it costs

The two walkers make 3,451,144 moves in all on the misprinted trail, about three times the 1,000,001 of the tick list, and keep two card numbers instead of a million ticks. They find the same card, 912,540, at the head of a loop of 362,786 cards. A clean trail is cleared in 1,500,000 moves. The small trail takes 18,000 moves against 12,500,501 by rewalking, and the raffle's repeat, 271,828, takes 3,321,977.


## Where it came from

Knuth credits the idea of moving one pointer at single speed and another at double speed to find a cycle to Robert W. Floyd, and notes that it does not appear in Floyd's published papers. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 2: Seminumerical Algorithms, Addison-Wesley, 1969, section 3.1, exercise 6]

John Pollard used the same two walkers to factor numbers, in what is now called Pollard's rho method. [label: documented] [src: J. M. Pollard, "A Monte Carlo method for factorization", BIT 15, 1975]

Reading the numbers of a list as pointers, so that a repeated number becomes the start of a loop, is a well-known interview puzzle; I do not know who first set it. [label: unknown]


## Unlocked

- LC 142 Linked List Cycle II · anchor
- LC 287 Find the Duplicate Number · anchor


## The hook

The club's website has a box for finding a member: start typing a name, and it lists every member whose name begins with what has been typed so far. There are tens of thousands of names, and many begin the same way. Checking every name at every keystroke repeats the same comparisons over and over. What if the names were stored as a tree of letters, so that names sharing a beginning share the path down to it?
