---
stop: hamming-distance
title: Hamming distance
class: HammingDistance
builds_on: accumulator
ideas: I-A0808
borrows:
status: draft
date: 2026-12-16
---

## The scene

The water company has 20,000 sensors along its pipes, and each one reports a status word of 30 flags: valve open, pressure high, battery low, and so on. When two sensors disagree on a flag, one of them may be faulty. The engineer wants the total number of flags on which pairs of sensors disagree, added over every pair of sensors, as one figure for how far the network is from agreement. The figure goes in the monthly report due on Friday.


## In hand

From stop 7 (accumulator) the running total kept in one box and updated in a loop, one item at a time, and the loop that counts rounds until a number is used up.


## First try

For every pair of sensors, xor their status words, which leaves a 1 at exactly the flags where they differ. Count the ones, and add that count to the running total kept in one box.


## The wall

Twenty thousand sensors make 199,990,000 pairs, each with its own xor and count, for a total of 2,999,847,306 disagreements. Twice the sensors would mean four times the pairs, so the monthly figure gets slower every time the network grows.


## The turn

Count flag by flag instead of pair by pair. At one flag, say c sensors have it on and the rest have it off. Every pair made of one on and one off disagrees there, and no other pair does: exactly c times (n minus c) pairs. Read each sensor's flag once at each of 32 places and add up. That is 640,000 looks for the same 2,999,847,306.


## The tool

```java
public class HammingDistance {
    public static long looks;                            // pairs or bit places looked at

    // How many places two status words differ in: xor them, which leaves a 1 exactly where they differ,
    // then count the ones, clearing the lowest one each round.
    public static int distance(int a, int b) {
        int x = a ^ b, count = 0;
        while (x != 0) { x &= x - 1; count++; }
        return count;
    }

    // The sensors' status words: 30 flags each.
    public static int[] statusWords(int n, long seed) {
        int[] w = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            w[i] = (int) (x >>> 34);
        }
        return w;
    }

    // The first try: add up the distance of every pair of sensors.
    public static long totalByPairs(int[] w) {
        long total = 0;
        for (int i = 0; i < w.length; i++)
            for (int j = i + 1; j < w.length; j++) { looks++; total += distance(w[i], w[j]); }
        return total;
    }

    // The turn: count place by place instead of pair by pair. At one flag place, if c sensors have it on and
    // the rest have it off, exactly c times (n - c) pairs differ there.
    public static long total(int[] w) {
        long total = 0;
        for (int bit = 0; bit < 32; bit++) {
            long on = 0;
            for (int v : w) { looks++; on += (v >>> bit) & 1; }
            total += on * (w.length - on);
        }
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 461: 1 and 4 differ in 2 places; 3 and 1 in 1.
        assert distance(1, 4) == 2 && distance(3, 1) == 1 && distance(-1, 0) == 32;
        // LC 477: [4,14,2] gives 6; [4,14,4] gives 4.
        assert total(new int[] {4, 14, 2}) == 6 && total(new int[] {4, 14, 4}) == 4;
        assert totalByPairs(new int[] {4, 14, 2}) == 6;
        for (long seed = 1; seed <= 20; seed++) {
            int[] w = statusWords(200, seed);
            assert total(w) == totalByPairs(w);
        }
        int[] w = statusWords(20_000, 2026L);
        looks = 0; long slow = totalByPairs(w); long pairs = looks;
        looks = 0; long fast = total(w); long places = looks;
        assert slow == fast;
        assert slow == 2_999_847_306L && pairs == 199_990_000 && places == 640_000;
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
| Places where two words differ | new | `HammingDistance.distance` |
| The sensors' status words | new | `HammingDistance.statusWords` |
| First try: every pair | new | `HammingDistance.totalByPairs` |
| Flag by flag, on times off | new | `HammingDistance.total` |


## What it costs

One look per sensor at each of the 32 flag places, so time in step with the number of sensors, and one small count kept for each place.


## Where it came from

The distance between two code words as the number of places where they differ was defined by Hamming [label: documented] [src: Hamming, Error detecting and error correcting codes, Bell System Technical Journal 29(2), 1950].


## Unlocked

- LC 477 Total Hamming Distance · anchor


## The hook

The orchestra seats 15 players in 15 numbered chairs, and the conductor insists that each player's number and the chair's number divide one another. How many seatings follow the rule? Writing out every order of 15 players means over a million million orders. Is there a way to count them without writing each one out?
