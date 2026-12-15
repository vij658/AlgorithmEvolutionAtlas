---
stop: fixed-size-sliding-window
title: Fixed-size sliding window
class: FixedSizeSlidingWindow
builds_on: accumulator index-arithmetic one-pass-over-the-row linked-node
ideas: I-A0008 I-A0168
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The café's till writes down what it takes every minute, and at the end of the year the owner has a row of 525,600 numbers, one per minute. She wants one thing from it: which hour of the year was the busiest. Not which clock hour, 2 to 3 on a Tuesday, but any run of 60 minutes in a row, starting wherever it likes. That is where she will put a second person behind the counter next year.

## In hand

A running total from The running total: a number that lives outside the loop and changes once per round. A row you can read once from left to right, as in One pass over the row. Box numbers you can do arithmetic with, from Index arithmetic, including the trick of laying a ring out twice so that every stretch of the ring becomes a plain stretch of the row. And from Linked node, a chain you can add to at one end and cut from the other without moving anything else.

## First try

Try every start. A window starting at minute s covers minutes s to s + 59. Add its 60 numbers, compare the total with the best so far, move the start on by one, and add the next 60 numbers afresh. There are 525,600 - 60 + 1 = 525,541 places to start, so this is 525,541 × 60 = 31,532,460 additions. It finds the right hour: on the till's row the busiest hour starts at minute 461,791.

## The wall

Thirty-one million additions is fine for a café, but look at what they are. The window starting at minute 1,000 and the window starting at minute 1,001 share 59 of their 60 minutes. The first try adds those 59 numbers, throws the total away, and adds the same 59 numbers again. With a window of a day (1,440 minutes) the waste grows to about 750 million additions, and with a window of a week to over 5 billion. The work grows with the row times the window, and almost all of it is repeated.

## The turn

When the window moves on by one minute, only two numbers change: the minute that comes in on the right and the minute that drops out on the left, k places back. So keep one running total for the window. Build it once from the first k numbers, and then at each step add the new minute and take away the old one. Two operations per step, whatever the size of the window.

For the café that is 60 additions to fill the first window and 2 for each of the other 525,540 steps: 1,051,140 in all, against 31,532,460. It names the same hour, minute 461,791.

The window does not have to hold a total. It can hold a count (how many vowels, how many white tiles, how many 1s) and the step is the same: count what comes in, uncount what goes out. When the row is a ring, lay it out twice with IndexArithmetic.twice and slide along that; every window of the ring is now an ordinary window.

The second block is the same idea fed one number at a time. A stream arrives and you want the average of the last k values. The running total is easy to keep, but when a new value arrives you must know which value is leaving. So the last k values wait in a queue: the new one joins the back, and once there are more than k the front one leaves and its value comes off the total. Here the queue is a chain from Linked node, with a placeholder in front, so that joining is LinkedNode.insertAfter at the back and leaving is LinkedNode.removeAfter on the placeholder.

## The tool

```java
public class FixedSizeSlidingWindow {
    public static long additions;                        // numbers added or taken away

    // The till's takings for each minute of a year, in pence, by a fixed scrambling rule.
    public static int[] takings(int minutes) {
        int[] t = new int[minutes];
        long r = 7;
        for (int i = 0; i < minutes; i++) {
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            t[i] = (int) (r % 1_000);
        }
        return t;
    }

    // The first try: for every window of k minutes, add its k numbers afresh. Returns where the best one starts.
    public static int bestStartByReadding(int[] row, int k) {
        long best = -1;
        int at = 0;
        for (int s = 0; s + k <= row.length; s++) {
            long total = 0;
            for (int i = s; i < s + k; i++) { total += row[i]; additions++; }
            if (total > best) { best = total; at = s; }
        }
        return at;
    }

    // Slide the window: add the item that comes in and take off the item k places back.
    public static int bestStart(int[] row, int k) {
        long total = 0;
        for (int i = 0; i < k; i++) { total += row[i]; additions++; }
        long best = total;
        int at = 0;
        for (int i = k; i < row.length; i++) {
            total += row[i] - row[i - k];
            additions += 2;
            if (total > best) { best = total; at = i - k + 1; }
        }
        return at;
    }

    public static double bestAverage(int[] row, int k) {
        int s = bestStart(row, k);
        long total = 0;
        for (int i = s; i < s + k; i++) total += row[i];
        return (double) total / k;
    }

    // How many windows of k have an average of at least the threshold: compare totals with k times the threshold.
    public static int windowsAtLeast(int[] row, int k, int threshold) {
        long total = 0, need = (long) k * threshold;
        int count = 0;
        for (int i = 0; i < row.length; i++) {
            total += row[i];
            if (i >= k) total -= row[i - k];
            if (i >= k - 1 && total >= need) count++;
        }
        return count;
    }

    // A moving average of the last k values of a stream. The values wait in a queue (a chain from Linked node,
    // a placeholder in front), so the one that leaves is known when a new one arrives.
    public static class MovingAverage {
        public LinkedNode.Node front = new LinkedNode.Node("", null), last = front;
        public int k, size;
        public long total;
        public MovingAverage(int k) { this.k = k; }
        public double next(int value) {
            last = LinkedNode.insertAfter(last, Integer.toString(value));
            total += value;
            if (++size > k) {
                total -= Integer.parseInt(front.next.name);
                LinkedNode.removeAfter(front);
                size--;
            }
            return (double) total / size;
        }
    }

    // Feed a stream to a moving average and keep each answer.
    public static double[] movingAverages(int[] stream, int k) {
        MovingAverage m = new MovingAverage(k);
        double[] out = new double[stream.length];
        for (int i = 0; i < stream.length; i++) out[i] = m.next(stream[i]);
        return out;
    }

    // Cards from the two ends: taking k cards from the ends leaves a window of n - k in the middle.
    // The best hand is the total minus the smallest middle window.
    public static int bestHand(int[] cards, int k) {
        int n = cards.length, w = n - k;
        long all = 0, win = 0;
        for (int c : cards) all += c;
        for (int i = 0; i < w; i++) win += cards[i];
        long least = win;
        for (int i = w; i < n; i++) { win += cards[i] - cards[i - w]; if (win < least) least = win; }
        return (int) (all - least);
    }

    // A ring of numbers: lay it out twice (Index arithmetic), then every window of the ring is a plain window.
    // Each place gets the sum of the next k (k > 0) or the previous -k (k < 0).
    public static int[] decode(int[] code, int k) {
        int n = code.length;
        int[] out = new int[n];
        if (k == 0) return out;
        int[] two = IndexArithmetic.twice(code);
        int start = k > 0 ? 1 : n + k, len = k > 0 ? k : -k;
        int total = 0;
        for (int i = start; i < start + len; i++) total += two[i];
        for (int i = 0; i < n; i++) {
            out[i] = total;
            total += two[start + i + len] - two[start + i];
        }
        return out;
    }

    // Groups of three tiles round a ring whose middle differs from both neighbours.
    public static int alternatingTriples(int[] colors) {
        int n = colors.length, count = 0;
        int[] two = IndexArithmetic.twice(colors);
        for (int i = 0; i < n; i++) if (two[i] != two[i + 1] && two[i + 1] != two[i + 2]) count++;
        return count;
    }

    // Swaps to bring all the 1s of a ring together: a window as wide as the number of 1s, slid round the ring;
    // the swaps are the 0s inside the best window.
    public static int swapsToGroupOnes(int[] ring) {
        int ones = 0;
        for (int b : ring) ones += b;
        if (ones == 0) return 0;
        int[] two = IndexArithmetic.twice(ring);
        int inside = 0;
        for (int i = 0; i < ones; i++) inside += two[i];
        int most = inside;
        for (int i = ones; i < ring.length + ones; i++) { inside += two[i] - two[i - ones]; if (inside > most) most = inside; }
        return ones - most;
    }

    // Customers served while the owner is calm, plus the best window of minutes in which a calming trick
    // turns grumpy minutes into served ones.
    public static int mostSatisfied(int[] customers, int[] grumpy, int minutes) {
        int base = 0, extra = 0, best = 0;
        for (int i = 0; i < customers.length; i++) {
            if (grumpy[i] == 0) base += customers[i];
            else extra += customers[i];
            if (i >= minutes && grumpy[i - minutes] == 1) extra -= customers[i - minutes];
            if (extra > best) best = extra;
        }
        return base + best;
    }

    public static boolean isVowel(char c) {
        return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u';
    }

    public static int mostVowels(String s, int k) {
        int inside = 0, most = 0;
        for (int i = 0; i < s.length(); i++) {
            if (isVowel(s.charAt(i))) inside++;
            if (i >= k && isVowel(s.charAt(i - k))) inside--;
            if (inside > most) most = inside;
        }
        return most;
    }

    public static int threesAllDifferent(String s) {
        int count = 0;
        for (int i = 2; i < s.length(); i++) {
            char a = s.charAt(i - 2), b = s.charAt(i - 1), c = s.charAt(i);
            if (a != b && b != c && a != c) count++;
        }
        return count;
    }

    // The fewest white blocks to repaint to get k black in a row: the fewest whites in any window of k.
    public static int fewestRepaints(String blocks, int k) {
        int whites = 0, least = Integer.MAX_VALUE;
        for (int i = 0; i < blocks.length(); i++) {
            if (blocks.charAt(i) == 'W') whites++;
            if (i >= k && blocks.charAt(i - k) == 'W') whites--;
            if (i >= k - 1 && whites < least) least = whites;
        }
        return least;
    }

    // The average of the 2r + 1 items centred on each place, or -1 where the window does not fit.
    public static int[] radiusAverages(int[] nums, int r) {
        int n = nums.length, w = 2 * r + 1;
        int[] out = new int[n];
        java.util.Arrays.fill(out, -1);
        long total = 0;
        for (int i = 0; i < n; i++) {
            total += nums[i];
            if (i >= w) total -= nums[i - w];
            if (i >= w - 1) out[i - r] = (int) (total / w);
        }
        return out;
    }

    // Windows of k digits of num that divide num. The digits are counted with The running total's digitCount.
    public static int kBeauty(int num, int k) {
        String s = Integer.toString(num);
        int count = 0;
        for (int i = 0; i + k <= Accumulator.digitCount(num); i++) {
            int part = Integer.parseInt(s.substring(i, i + k));
            if (part != 0 && num % part == 0) count++;
        }
        return count;
    }

    // Numbers between low and high whose digits each go up by one: every one is a window of 123456789.
    public static int[] sequentialDigits(int low, int high) {
        String all = "123456789";
        int[] found = new int[36];
        int n = 0;
        for (int len = 2; len <= 9; len++)
            for (int s = 0; s + len <= 9; s++) {
                int v = Integer.parseInt(all.substring(s, s + len));
                if (v >= low && v <= high) found[n++] = v;
            }
        return java.util.Arrays.copyOf(found, n);
    }

    // Points for a diet: each window of k days scores -1 below lower, +1 above upper.
    public static int dietPoints(int[] calories, int k, int lower, int upper) {
        int total = 0, points = 0;
        for (int i = 0; i < calories.length; i++) {
            total += calories[i];
            if (i >= k) total -= calories[i - k];
            if (i >= k - 1) { if (total < lower) points--; else if (total > upper) points++; }
        }
        return points;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] year = takings(525_600);
        additions = 0;
        int slow = bestStartByReadding(year, 60);
        assert additions == 525_541L * 60;
        additions = 0;
        assert bestStart(year, 60) == slow && additions == 60 + 2L * (525_600 - 60);
        assert bestAverage(new int[]{1, 12, -5, -6, 50, 3}, 4) == 12.75 && bestAverage(new int[]{5}, 1) == 5.0;
        assert windowsAtLeast(new int[]{2, 2, 2, 2, 5, 5, 5, 8}, 3, 4) == 3;
        MovingAverage m = new MovingAverage(3);
        assert m.next(1) == 1.0 && m.next(10) == 5.5 && m.next(3) == 14.0 / 3 && m.next(5) == 6.0;
        assert java.util.Arrays.equals(movingAverages(new int[]{4, 8, 6, 2}, 2), new double[]{4.0, 6.0, 7.0, 4.0});
        assert bestHand(new int[]{1, 2, 3, 4, 5, 6, 1}, 3) == 12 && bestHand(new int[]{9, 7, 7, 9, 7, 7, 9}, 7) == 55;
        assert java.util.Arrays.equals(decode(new int[]{5, 7, 1, 4}, 3), new int[]{12, 10, 16, 13});
        assert java.util.Arrays.equals(decode(new int[]{2, 4, 9, 3}, -2), new int[]{12, 5, 6, 13});
        assert alternatingTriples(new int[]{0, 1, 0, 0, 1}) == 3 && alternatingTriples(new int[]{1, 1, 1}) == 0;
        assert swapsToGroupOnes(new int[]{0, 1, 0, 1, 1, 0, 0}) == 1 && swapsToGroupOnes(new int[]{0, 1, 1, 1, 0, 0, 1, 1, 0}) == 2;
        assert mostSatisfied(new int[]{1, 0, 1, 2, 1, 1, 7, 5}, new int[]{0, 1, 0, 1, 0, 1, 0, 1}, 3) == 16;
        assert mostVowels("abciiidef", 3) == 3 && mostVowels("leetcode", 3) == 2;
        assert threesAllDifferent("xyzzaz") == 1 && threesAllDifferent("aababcabc") == 4;
        assert fewestRepaints("WBBWWBBWBW", 7) == 3 && fewestRepaints("WBWBBBW", 2) == 0;
        assert java.util.Arrays.equals(radiusAverages(new int[]{7, 4, 3, 9, 1, 8, 5, 2, 6}, 3), new int[]{-1, -1, -1, 5, 4, 4, -1, -1, -1});
        assert kBeauty(240, 2) == 2 && kBeauty(430043, 2) == 2;
        assert java.util.Arrays.equals(sequentialDigits(100, 300), new int[]{123, 234});
        assert dietPoints(new int[]{4, 1, 6, 2, 5}, 2, 6, 8) == -1 && dietPoints(new int[]{9, 9, 1}, 2, 3, 10) == 1;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] year = takings(525_600);
        additions = 0;
        int a = bestStartByReadding(year, 60);
        long slow = additions;
        additions = 0;
        int b = bestStart(year, 60);
        System.out.println("best hour starts at minute " + a + " (" + slow + " additions) and " + b + " (" + additions + " with a sliding window)");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: add each window afresh | new | `FixedSizeSlidingWindow.bestStartByReadding` |
| One total: add the item that comes in, take off the item k back | new | `FixedSizeSlidingWindow.bestStart` |
| The best average, from the best window | new | `FixedSizeSlidingWindow.bestAverage` |
| Compare totals with k times the bar, so no division | new | `FixedSizeSlidingWindow.windowsAtLeast` |
| Join the back of the queue | linked-node | `LinkedNode.insertAfter` |
| Leave the front of the queue | linked-node | `LinkedNode.removeAfter` |
| The moving average of a stream | new | `FixedSizeSlidingWindow.movingAverages` |
| Cards from both ends leave one middle window | new | `FixedSizeSlidingWindow.bestHand` |
| A ring laid out twice | index-arithmetic | `IndexArithmetic.twice` |
| Sums round a ring | new | `FixedSizeSlidingWindow.decode` |
| Triples round a ring | new | `FixedSizeSlidingWindow.alternatingTriples` |
| Group the 1s of a ring | new | `FixedSizeSlidingWindow.swapsToGroupOnes` |
| A window that holds a count of vowels | new | `FixedSizeSlidingWindow.mostVowels` |
| A window that counts white tiles | new | `FixedSizeSlidingWindow.fewestRepaints` |
| A window of calmed minutes | new | `FixedSizeSlidingWindow.mostSatisfied` |
| Windows of three | new | `FixedSizeSlidingWindow.threesAllDifferent` |
| A window centred on each place | new | `FixedSizeSlidingWindow.radiusAverages` |
| How many digit windows a number has | accumulator | `Accumulator.digitCount` |
| Digit windows that divide the number | new | `FixedSizeSlidingWindow.kBeauty` |
| Every window of the digits 1 to 9 | new | `FixedSizeSlidingWindow.sequentialDigits` |
| Points for each window of days | new | `FixedSizeSlidingWindow.dietPoints` |

## What it costs

The first try costs (n - k + 1) × k additions for a row of n and a window of k; the slide costs k + 2(n - k), which is under 2n whatever k is. For the café, 31,532,460 against 1,051,140, about 30 times fewer, and the gap grows with the window. Memory is one total and one best, plus the start of the best window. The moving average keeps k values in its queue, because it cannot look back at a row that is not stored; each new value costs one join, at most one leave, and two changes to the total.

One caution about the totals: with many large numbers a window total can pass the range of an int, so the tool keeps totals in a long. Averages are compared through totals (total ≥ k × bar) so that no division and no rounding enters the comparison.

## Where it came from

Moving averages are older than computers. Actuaries smoothing tables of deaths and sickness averaged each figure with its neighbours, and Spencer's 15-term formula of 1904 is a weighted average over a fixed window slid along a table. [label: documented] [src: J. Spencer, On the graduation of the rates of sickness and mortality, Journal of the Institute of Actuaries 38, 1904]

Updating such a sum by adding the new term and subtracting the old one is how anyone computing the averages by hand would do it, and it has no known first author. [label: folklore]

The name sliding window for this programming habit spread through teaching and contest practice; I could not find who first used it in this sense. [label: unknown]

## Unlocked

- LC 643 Maximum Average Subarray I · anchor
- LC 1291 Sequential Digits · anchor
- LC 346 Moving Average from Data Stream · anchor
- LC 1423 Maximum Points You Can Obtain from Cards · structure
- LC 1604 Alert Using Same Key-Card Three or More Times in a One Hour Period · structure
- LC 1652 Defuse the Bomb · structure
- LC 1888 Minimum Number of Flips to Make the Binary String Alternatings · structure
- LC 2134 Minimum Swaps to Group All 1's Together II · structure
- LC 3206 Alternating Groups I · structure
- LC 3439 Reschedule Meetings for Maximum Free Time I · structure
- LC 1151 Minimum Swaps to Group All 1's Together · structure
- LC 2107 Number of Unique Flavors After Sharing K Candies · structure
- LC 4044 Count Good Cyclic Rotations · structure
- LC 1052 Grumpy Bookstore Owner · constraint
- LC 1343 Number of Sub-arrays of Size K and Average Greater than or Equal to Threshold · constraint
- LC 1456 Maximum Number of Vowels in a Substring of Given Length · constraint
- LC 1876 Substrings of Size Three with Distinct Characters · constraint
- LC 1984 Minimum Difference Between Highest and Lowest of K Scores · constraint
- LC 2090 K Radius Subarray Averages · constraint
- LC 2269 Find the K-Beauty of a Number · constraint
- LC 2379 Minimum Recolors to Get K Consecutive Black Blocks · constraint
- LC 1100 Find K-Length Substrings With No Repeated Characters · constraint
- LC 1176 Diet Plan Performance · constraint
- LC 1852 Distinct Numbers in Each Subarray · constraint
- LC 683 K Empty Slots · combo

## The hook

The window here never changes size. But the owner's next question is different: what is the shortest run of minutes that took at least £500? Now the window has no fixed width. It has to grow when it holds too little and shrink when it holds enough, and both ends move on their own. That needs a window whose edges are two separate pointers.
