---
stop: exchange-argument
title: Exchange argument
class: ExchangeArgument
builds_on: sort-the-row swap-two-boxes
ideas: I-A0632
borrows: Arrays PriorityQueue
status: draft
date: 2026-12-16
---

## The scene

The repair bay has 10 vans waiting and only one mechanic. Each van has a repair time in hours and a cost for every hour it stands idle, counted until its own repair is done, because the depot rents a replacement for it. Van 9 takes an hour and costs 45 an hour; van 7 takes three hours and costs only 5. The manager wants the order of repairs that makes the total idle cost smallest, and a rule the night shift can follow without a computer.


## In hand

From stop 38 (sort the row) any row put in order by a rule that compares two items. From stop 17 (swap two boxes) exchanging two places, which also walks through every order of a row.


## First try

Try every order of the 10 vans, swapping two at a time to step through all of them, add up the idle cost of each order, and keep the cheapest one.


## The wall

Ten vans have 3,628,800 orders, and the cheapest costs 2,770. Twelve would have 479,001,600. Shortest repair first is a natural rule, and so is costliest van first, but each one fails when a long repair belongs to a very costly van.


## The turn

Look at any order and two neighbours in it, a then b. Swapping them changes nothing for the other vans: everyone before is unaffected, and everyone after finishes at the same time. Only a and b change, and a first is no worse exactly when hours of a times rate of b is at most hours of b times rate of a. So any order with a neighbour pair the wrong way can be improved, and the best order is the one sorted by that comparison: 2,770, by one sort. The same argument orders deals and courses.


## The tool

```java
import java.util.Arrays;
import java.util.PriorityQueue;

public class ExchangeArgument {

    // Total idle cost: each van waits until its repair is done, costing its rate per hour.
    public static long idleCost(int[] hours, int[] rate, int[] order) {
        long clock = 0, cost = 0;
        for (int v : order) {
            clock += hours[v];
            cost += clock * rate[v];
        }
        return cost;
    }

    public static long orders = 0;

    // First try: every order of the vans, by swapping two at a time.
    public static long bestByTrying(int[] hours, int[] rate) {
        int n = hours.length;
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        orders = 0;
        return tryOrders(hours, rate, order, 0);
    }

    private static long tryOrders(int[] hours, int[] rate, int[] order, int at) {
        if (at == order.length) {
            orders++;
            return idleCost(hours, rate, order);
        }
        long best = Long.MAX_VALUE;
        for (int i = at; i < order.length; i++) {
            SwapTwoBoxes.swap(order, at, i);
            best = Math.min(best, tryOrders(hours, rate, order, at + 1));
            SwapTwoBoxes.swap(order, at, i);
        }
        return best;
    }

    // The turn: two neighbours a then b beat b then a exactly when hours[a]*rate[b] <= hours[b]*rate[a].
    // Sort by that rule.
    public static int[] smithOrder(int[] hours, int[] rate) {
        Integer[] o = new Integer[hours.length];
        for (int i = 0; i < o.length; i++) o[i] = i;
        Arrays.sort(o, (a, b) -> Long.compare((long) hours[a] * rate[b], (long) hours[b] * rate[a]));
        int[] out = new int[o.length];
        for (int i = 0; i < o.length; i++) out[i] = o[i];
        return out;
    }

    // Money needed so that every order of the deals goes through.
    public static long minimumMoney(int[][] transactions) {
        long loss = 0, worst = 0;
        for (int[] t : transactions) {
            loss += Math.max(0, t[0] - t[1]);
            worst = Math.max(worst, Math.min(t[0], t[1]));
        }
        return loss + worst;
    }

    // By last day, the exchange argument says; when the days run over, drop the longest taken.
    public static int scheduleCourse(int[][] courses) {
        int[][] c = courses.clone();
        Arrays.sort(c, (a, b) -> Integer.compare(a[1], b[1]));
        PriorityQueue<Integer> taken = new PriorityQueue<>((a, b) -> b - a);
        long day = 0;
        for (int[] k : c) {
            taken.add(k[0]);
            day += k[0];
            if (day > k[1]) day -= taken.poll();
        }
        return taken.size();
    }

    // ---- the checks (not part of the tool)

    private static long seed = 23;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static long moneyByTrying(int[][] t) {
        int n = t.length;
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        return moneyOrders(t, order, 0);
    }

    private static long moneyOrders(int[][] t, int[] order, int at) {
        if (at == order.length) {
            long need = 0, have = 0;
            for (int i : order) {
                if (have < t[i][0]) { need += t[i][0] - have; have = t[i][0]; }
                have += t[i][1] - t[i][0];
            }
            return need;
        }
        long most = 0;
        for (int i = at; i < order.length; i++) {
            SwapTwoBoxes.swap(order, at, i);
            most = Math.max(most, moneyOrders(t, order, at + 1));
            SwapTwoBoxes.swap(order, at, i);
        }
        return most;
    }

    private static int coursesByTrying(int[][] c) {
        int n = c.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            int[][] pick = new int[Integer.bitCount(mask)][];
            for (int i = 0, k = 0; i < n; i++) if ((mask >> i & 1) == 1) pick[k++] = c[i];
            Arrays.sort(pick, (a, b) -> Integer.compare(a[1], b[1]));
            long day = 0;
            boolean ok = true;
            for (int[] p : pick) { day += p[0]; ok &= day <= p[1]; }
            if (ok) best = Math.max(best, pick.length);
        }
        return best;
    }

    public static void selfCheck() {
        assert minimumMoney(new int[][] {{2, 1}, {5, 0}, {4, 2}}) == 10;
        assert minimumMoney(new int[][] {{3, 0}, {0, 3}}) == 3;
        assert scheduleCourse(new int[][] {{100, 200}, {200, 1300}, {1000, 1250}, {2000, 3200}}) == 3;
        assert scheduleCourse(new int[][] {{1, 2}}) == 1;
        assert scheduleCourse(new int[][] {{3, 2}, {4, 3}}) == 0;

        for (int round = 0; round < 200; round++) {
            int n = 1 + round % 6;
            int[] h = new int[n], r = new int[n];
            for (int i = 0; i < n; i++) { h[i] = 1 + roll(9); r[i] = 1 + roll(9); }
            assert idleCost(h, r, smithOrder(h, r)) == bestByTrying(h, r);
            int[][] t = new int[n][];
            for (int i = 0; i < n; i++) t[i] = new int[] {roll(8), roll(8)};
            assert minimumMoney(t) == moneyByTrying(t);
            int[][] c = new int[n + 2][];
            for (int i = 0; i < c.length; i++) c[i] = new int[] {1 + roll(6), 1 + roll(15)};
            assert scheduleCourse(c) == coursesByTrying(c);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] hours = {3, 1, 4, 2, 5, 2, 6, 3, 1, 4};
        int[] rate = {20, 15, 35, 10, 40, 25, 30, 5, 45, 15};
        long slow = bestByTrying(hours, rate);
        System.out.println("10 vans, every order: " + slow + " after " + String.format("%,d", orders) + " orders");
        int[] order = smithOrder(hours, rate);
        System.out.println("10 vans, by the swap rule: " + idleCost(hours, rate, order) + " " + Arrays.toString(order));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Exchange two places, to walk every order | swap-two-boxes | `SwapTwoBoxes.swap` |
| The idle cost of an order | new | `ExchangeArgument.idleCost` |
| First try: every order | new | `ExchangeArgument.bestByTrying` |
| Sort by the neighbour swap rule | new | `ExchangeArgument.smithOrder` |
| Minimum Money Required Before Transactions | new | `ExchangeArgument.minimumMoney` |
| Course Schedule III | new | `ExchangeArgument.scheduleCourse` |


## What it costs

One sort of the n vans with a comparison of two products, about n log n comparisons, and one pass to add up the cost.


## Where it came from

Ordering jobs by time over weight to minimise weighted completion time is Smith's rule, proved by this exchange of neighbours [label: documented] [src: W. E. Smith, Various optimizers for single-stage production, Naval Research Logistics Quarterly 3(1-2), 1956, 59-66].


## Unlocked

- LC 2412 Minimum Money Required Before Transactions · anchor
- LC 3897 Maximum Value of Concatenated Binary Segments · combo
- LC 4059 Lexicographically Largest Power Array · combo
- LC 630 Course Schedule III · combo


## The hook

The depot's lottery machine for parking spots rolls a die with 7 faces, but the clerk needs a fair pick among 10 spots. Adding rolls together makes some totals more likely than others. Rolling twice gives 49 equally likely pairs, which is not a multiple of 10. How can an even pick come from an awkward die?
