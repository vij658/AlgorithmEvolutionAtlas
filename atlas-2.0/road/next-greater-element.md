---
stop: next-greater-element
title: Next greater element
class: NextGreaterElement
builds_on: stack carry balanced-parentheses assemble-from-digits cancel-neighbours-on-a-stack amortized-cost
ideas: I-A0144 I-A0147 I-A0158 I-A0149 I-A0151
borrows: Arrays ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The queue for the puzzle tent runs down the avenue past 100,000 lamp posts, all of different makes and heights, from one metre to just under ten. A child waits beside every post, and every child has the same question: further along the avenue, which is the first post taller than mine? That is where the light from beyond my post will stop. The stewards want to write the answer on a card at every post before the evening, and they have one helper with a tape measure who can compare two posts at a time.

## In hand

Stack keeps items in a row of boxes and touches only the top: the newest item still standing. Balanced parentheses used it to hold the openers still waiting for their closer. Cancel neighbours on a stack walked a row once and let each new letter cancel the one on top. Amortized cost taught that a single step may be expensive if every item can cause that expense only once, so the whole walk stays cheap. Assemble from digits turned typed digits into a number, one digit at a time.

## First try

Take each post in turn and look along the avenue, one post at a time, until a taller one turns up. Write its number on the card. For the avenue as it stands this takes 6,471,148 comparisons: most posts find a taller one within a few steps, because heights are mixed.

## The wall

The mixing is luck, not a guarantee. On the stretch near the tent the council planted 20,000 posts that get shorter one by one, and there no child ever finds a taller post. Each look runs all the way to the end of the stretch: 199,990,000 comparisons for 20,000 posts, and four times as many if the stretch doubles. The first try forgets everything it saw. A child who looked past 500 short posts learned that they are short, and the next child looks past all of them again.

## The turn

Walk the avenue once, from the front, and keep on a stack the posts that are still waiting for an answer. When a new post arrives, look at the top of the stack. If the waiting post there is shorter, the new post is its answer: write it on that card and pop the post. Look at the new top, and keep popping while the new post beats it. When the top is at least as tall, or the stack is empty, push the new post: it is waiting now too.

Two facts make this work. The posts on the stack are always in order, tallest at the bottom, because any post that was shorter than a later one would already have been answered and popped. So the moment the new post fails to beat the top, it cannot beat anything lower down, and the looking can stop. And every post goes on the stack once and comes off at most once, so, as in Amortized cost, a long run of pops is paid for by the pushes before it. The whole avenue takes 199,868 comparisons, never more than two per post; the shrinking stretch takes 19,999. Posts still on the stack at the end have no taller post after them; on this avenue there are 125.

The weather tent asks the same question of a row of daily temperatures: how many days until a warmer one? It is the same walk, with the answer written as a distance. Other tents bring other stack jobs. The scoreboard's calculator takes each operator after its two numbers: numbers wait on a stack, and an operator takes the newest two, older one first, and puts back the result. The sign painter writes a count before brackets to mean repeat what is inside, with brackets inside brackets. An opener saves the text so far and the count, which is built from its digits as Assemble from digits does; a closer repeats the inner text and puts it after what was saved. And on the dodgem track, cars moving right wait on a stack, and a car moving left knocks out lighter right-movers on top until it meets one at least its weight, which is Cancel neighbours on a stack with a weigh-in.

## The tool

```java
public class NextGreaterElement {
    public static long looks;                            // comparisons made

    // The avenue: n lamp posts with heights from 100 to 999 centimetres, from a fixed rule.
    public static int[] posts(int n) {
        int[] h = new int[n];
        long x = 7;
        for (int i = 0; i < n; i++) { x = (x * 48_271) % 2_147_483_647; h[i] = (int) (x % 900) + 100; }
        return h;
    }

    // The first try: from each post, look along the line until a taller post. -1 if none.
    public static int[] nextTallerByLooking(int[] h) {
        int[] out = new int[h.length];
        for (int i = 0; i < h.length; i++) {
            out[i] = -1;
            for (int j = i + 1; j < h.length; j++) {
                looks++;
                if (h[j] > h[i]) { out[i] = j; break; }
            }
        }
        return out;
    }

    // The turn: walk the line once and keep, on a stack, the posts still waiting for a taller one. They are
    // in order, tallest at the bottom. Each new post answers every waiting post it beats, popping them,
    // then waits itself. Every post is pushed once and popped at most once.
    public static int[] nextTaller(int[] h) {
        int[] out = new int[h.length];
        java.util.Arrays.fill(out, -1);
        int[] waiting = StopStack.newStack(h.length);
        for (int j = 0; j < h.length; j++) {
            while (!StopStack.isEmpty(waiting)) {
                looks++;
                if (h[StopStack.peek(waiting)] >= h[j]) break;
                out[StopStack.pop(waiting)] = j;
            }
            StopStack.push(waiting, j);
        }
        return out;
    }

    // Daily temperatures: how many days until a warmer day, 0 if none. The same walk, counted as a distance.
    public static int[] daysUntilWarmer(int[] t) {
        int[] next = nextTaller(t), out = new int[t.length];
        for (int i = 0; i < t.length; i++) out[i] = next[i] < 0 ? 0 : next[i] - i;
        return out;
    }

    // The scoreboard's calculator takes each operator after its two numbers. Numbers wait on a stack; an
    // operator takes the newest two, the older one first, and puts back the result.
    public static int evaluate(String[] tokens) {
        int[] s = StopStack.newStack(tokens.length);
        for (String t : tokens) {
            if (t.length() == 1 && "+-*/".indexOf(t.charAt(0)) >= 0) {
                int b = StopStack.pop(s), a = StopStack.pop(s);
                char op = t.charAt(0);
                StopStack.push(s, op == '+' ? a + b : op == '-' ? a - b : op == '*' ? a * b : a / b);
            } else StopStack.push(s, Integer.parseInt(t));
        }
        return StopStack.pop(s);
    }

    // The sign painter's shorthand: a count before brackets means repeat what is inside. An opener saves the
    // text so far and the count; a closer repeats the inner text and puts it after what was saved.
    public static String decode(String code) {
        java.util.List<StringBuilder> saved = new java.util.ArrayList<>();
        int[] counts = StopStack.newStack(code.length());
        StringBuilder text = new StringBuilder();
        int i = 0;
        while (i < code.length()) {
            char c = code.charAt(i);
            if (Character.isDigit(c)) {
                int start = i;
                while (Character.isDigit(code.charAt(i))) i++;
                StopStack.push(counts, (int) AssembleFromDigits.fromText(code.substring(start, i), 10));
                continue;
            }
            if (c == '[') { saved.add(text); text = new StringBuilder(); }
            else if (c == ']') {
                StringBuilder outer = saved.remove(saved.size() - 1);
                int k = StopStack.pop(counts);
                for (int r = 0; r < k; r++) outer.append(text);
                text = outer;
            } else text.append(c);
            i++;
        }
        return text.toString();
    }

    // Dodgem cars on one straight track: positive move right, negative move left, the size is the weight.
    // Right-movers wait on the stack; a left-mover breaks lighter right-movers on top until it meets one at
    // least its weight or none is left. Equal weights both break.
    public static int[] dodgems(int[] cars) {
        int[] s = StopStack.newStack(cars.length);
        for (int c : cars) {
            boolean alive = true;
            while (alive && c < 0 && !StopStack.isEmpty(s) && StopStack.peek(s) > 0) {
                int top = StopStack.peek(s);
                if (top < -c) StopStack.pop(s);
                else { if (top == -c) StopStack.pop(s); alive = false; }
            }
            if (alive) StopStack.push(s, c);
        }
        int[] out = new int[StopStack.size(s)];
        for (int i = out.length - 1; i >= 0; i--) out[i] = StopStack.pop(s);
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] h = posts(100_000);
        looks = 0;
        int[] slow = nextTallerByLooking(h);
        long slowLooks = looks;
        looks = 0;
        int[] fast = nextTaller(h);
        assert java.util.Arrays.equals(slow, fast);
        assert slowLooks == SLOW && looks == FAST && looks < 200_000;
        int[] down = new int[20_000];
        for (int i = 0; i < down.length; i++) down[i] = 20_000 - i;
        looks = 0;
        nextTallerByLooking(down);
        assert looks == 199_990_000L;
        looks = 0;
        nextTaller(down);
        assert looks == 19_999;
        assert java.util.Arrays.equals(nextTaller(new int[]{4, 2, 3, 1, 5}), new int[]{4, 2, 4, 4, -1});
        assert java.util.Arrays.equals(daysUntilWarmer(new int[]{12, 14, 11, 9, 13, 16, 15}), new int[]{1, 4, 2, 1, 1, 0, 0});
        assert evaluate(new String[]{"6", "3", "-", "4", "*", "7", "2", "/", "+"}) == 15;
        assert decode("2[ab3[c]]d").equals("abcccabcccd") && decode("10[x]").equals("xxxxxxxxxx");
        assert java.util.Arrays.equals(dodgems(new int[]{5, 8, -6, 3, -3, -9, 2}), new int[]{-9, 2});
        assert java.util.Arrays.equals(dodgems(new int[]{-2, 4, -1}), new int[]{-2, 4});
    }
    static final long SLOW = 6_471_148, FAST = 199_868;

    public static void main(String[] args) {
        int[] h = posts(100_000);
        looks = 0; nextTallerByLooking(h); System.out.println("looking along: " + looks + " comparisons");
        looks = 0; int[] f = nextTaller(h); System.out.println("waiting stack: " + looks + " comparisons");
        int none = 0; for (int x : f) if (x < 0) none++;
        System.out.println("posts with no taller post: " + none + "; post 0 height " + h[0] + " -> " + f[0]);
        System.out.println(decode("2[ab3[c]]d") + " " + evaluate(new String[]{"6", "3", "-", "4", "*", "7", "2", "/", "+"}));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The avenue's posts | new | `NextGreaterElement.posts` |
| The first try: look along from every post | new | `NextGreaterElement.nextTallerByLooking` |
| The posts still waiting, in order on a stack | new | `NextGreaterElement.nextTaller` |
| A waiting post goes on the stack | stack | `StopStack.push` |
| A post that is beaten comes off | stack | `StopStack.pop` |
| The shortest post still waiting | stack | `StopStack.peek` |
| Days until a warmer day | new | `NextGreaterElement.daysUntilWarmer` |
| Numbers wait, an operator takes the newest two | new | `NextGreaterElement.evaluate` |
| A count built from its digits | assemble-from-digits | `AssembleFromDigits.fromText` |
| Repeat what is inside the brackets | new | `NextGreaterElement.decode` |
| Right-movers wait, a left-mover knocks out the lighter | new | `NextGreaterElement.dodgems` |

## What it costs

Looking along from every post costs up to n − 1 comparisons per post, about n² / 2 in the worst case: 199,990,000 for 20,000 shrinking posts. The waiting stack costs at most two comparisons per post, one that pops and one that stops the popping, so under 2n in all, plus a stack of up to n boxes. The calculator, the sign painter's decoding and the dodgem track each push and pop every item at most once, so they cost time in proportion to their input; the decoding also writes every character of its output, which can be far longer than the code.

## Where it came from

Evaluating a formula by keeping operands on a stack and applying each operator to the top two was set out by Bauer and Samelson as the stack principle for translating formulas. [label: documented] [src: K. Samelson and F. L. Bauer, Sequential formula translation, Communications of the ACM 3(2), 1960]

Writing operators before or after their operands, so that no brackets are needed, goes back to Jan Lukasiewicz in the 1920s, which is why the after-form is called reverse Polish. [label: folklore]

Answering every item's next larger item with a stack kept in order is a common programming technique, often called a monotonic stack; I do not know who first wrote it down. [label: folklore]

## Unlocked

- LC 150 Evaluate Reverse Polish Notation · anchor
- LC 394 Decode String · anchor
- LC 496 Next Greater Element I · anchor
- LC 735 Asteroid Collision · anchor
- LC 739 Daily Temperatures · anchor
- LC 1944 Number of Visible People in a Queue · anchor
- LC 385 Mini Parser · structure
- LC 1019 Next Greater Node In Linked List · structure
- LC 2487 Remove Nodes From Linked List · structure
- LC 3113 Find the Number of Subarrays Where Boundary Elements Are Maximum · structure
- LC 3542 Minimum Operations to Convert All Elements to Zero · structure
- LC 768 Max Chunks To Make Sorted II · structure
- LC 1628 Design an Expression Tree With Evaluate Function · structure
- LC 1776 Car Fleet II · structure
- LC 2282 Number of People That Can Be Seen in a Grid · structure
- LC 2454 Next Greater Element IV · structure
- LC 2863 Maximum Length of Semi-Decreasing Subarrays · structure
- LC 3749 Evaluate Valid Expressions · structure
- LC 3878 Count Good Subarrays · structure
- LC 4045 Count Robot Groups · structure
- LC 4114 Count Consistent Subarrays II · structure
- LC 503 Next Greater Element II · constraint
- LC 880 Decoded String at Index · constraint
- LC 1130 Minimum Cost Tree From Leaf Values · constraint
- LC 1190 Reverse Substrings Between Each Pair of Parentheses · constraint

## The hook

The lost-property tent keeps its ticket numbers in a sorted book, so that Classic binary search can find any ticket in a handful of looks. But tickets keep arriving all evening, and every new ticket has to go in its place in the sorted book, which means shifting every later entry along by one. The tent wants the halving search without the shifting: a way to keep the numbers in order where a new one slots in by changing just one arrow.
