<!-- V7 · 2026-12-28 20:29 CST -->
@@part deciding "Deciding" green

A program that cannot decide is only a calculator. This part has six ideas. Asking which of two numbers is bigger. Why that answer can be trusted along a whole line of things. Choosing a road. Joining several yes-or-no answers into one. The small gates that do the joining. And working on all the bits of a number at once.

@@axiom 13 compare "Compare" I-L0005 "Ask whether one number is smaller than, equal to, or bigger than another."

::: guess title="Words or numbers?"
In Python, texts can be compared with `<`. The question: is the text `"10"` below the text `"9"`? What does `"10" < "9"` give?<br>
(a) True<br>
(b) False<br>
(c) an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Take any two numbers a and b. Exactly one of three things is true: a is smaller than b, or a is equal to b, or a is bigger than b. To compare is to find out which one. The answer to each question is a yes or a no (programmers say *true* or *false*).

::: logic
For any two numbers, exactly one of the three statements "smaller", "equal", "bigger" is true. This holds in every language and on every machine.
:::

In symbols: for any numbers a and b, exactly one of a < b, a = b, a > b is true. The six questions a program asks are a < b, a ≤ b, a > b, a ≥ b, a = b and a ≠ b.

**The sign of a hop.** On the number line, bigger means further right. To go from a to b you hop b − a. A hop to the right is positive, no hop is zero, and a hop to the left is negative.

@@fig numberline 0 10 3 4 | From 3 to 7 the hop is +4. It goes to the right, so 7 is the bigger number.

In symbols: a < b exactly when b − a is positive. a = b exactly when b − a = 0. a > b exactly when b − a is negative. Only the *sign* of the hop matters here, not its size.

**A plain if and else.** The first thing a program does with a comparison is choose a road. Here is the smallest example: which of two numbers is the bigger one?

::: newjava
`if (condition) { A } else { B }` runs block A when the condition is true, and block B when it is false. In Java the condition sits in round brackets and each block sits in curly brackets. `else if (...)` adds one more test in the middle. Python writes `if condition:`, `elif condition:` and `else:`. It uses a colon instead of curly brackets, and the *indented* lines are the block. Axiom 15 is all about this.
:::

```java ex=cmp1
int a = 3;
int b = 7;
if (a > b) {
    System.out.println(a + " is the bigger one");
} else if (a < b) {
    System.out.println(b + " is the bigger one");
} else {
    System.out.println("they are equal");
}
```
```python ex=cmp1
a = 3
b = 7
if a > b:
    print(a, "is the bigger one")
elif a < b:
    print(b, "is the bigger one")
else:
    print("they are equal")
```

::: try
Change `b` to 3 and run it again. Then change `a` to 9. Which of the three roads runs each time?
:::

**The bigger and the smaller of two.** The biggest of two numbers, written max, and the smallest, written min, are used everywhere. Written by hand with an if and else, they look like this.

In symbols: max(a, b) = a when a ≥ b, otherwise b. And min(a, b) = a when a ≤ b, otherwise b. The two always share out the same total: max(a, b) + min(a, b) = a + b.

```java ex=cmp2
int a = 3;
int b = 7;
int biggest;
int smallest;
if (a > b) {
    biggest = a;
    smallest = b;
} else {
    biggest = b;
    smallest = a;
}
System.out.println("by hand:  max " + biggest + ", min " + smallest);
System.out.println("built in: max " + Math.max(a, b) + ", min " + Math.min(a, b));
```
```python ex=cmp2
a = 3
b = 7
if a > b:
    biggest = a
    smallest = b
else:
    biggest = b
    smallest = a
print("by hand:  max", biggest, end=", ")
print("min", smallest)
print("built in: max", max(a, b), end=", ")
print("min", min(a, b))
```

::: newjava
`Math.max(a, b)` gives the bigger of two numbers and `Math.min(a, b)` gives the smaller. Python has `max(a, b)` and `min(a, b)`. In Python `print(..., end=", ")` stops the line from ending, so the next `print` carries on the same line.
:::

**Only the sign, please.** Some jobs, sorting above all, do not want a yes or a no. They want to know *which of the three* is true. The answer is a number: negative, zero or positive. Java has `Integer.compare(a, b)` for two whole numbers. Python has no such function, but it can be built from two comparisons.

In symbols: compare(a, b) = −1 if a < b, 0 if a = b, +1 if a > b. In other words, the sign of a − b.

::: newjava
`Integer.compare(a, b)` returns −1, 0 or 1 for two `int` numbers. Python has no `compare`, but `True` counts as 1 and `False` as 0 there, so `(a > b) - (a < b)` gives the same answer. In Java `true` and `false` are not numbers, so that trick does not compile.
:::

```java ex=cmp3
System.out.println(Integer.compare(3, 5));   // 3 is smaller: negative
System.out.println(Integer.compare(5, 5));   // equal: zero
System.out.println(Integer.compare(7, 5));   // 7 is bigger: positive
```
```python ex=cmp3
print((3 > 5) - (3 < 5))                     # 3 is smaller: negative
print((5 > 5) - (5 < 5))                     # equal: zero
print((7 > 5) - (7 < 5))                     # 7 is bigger: positive
```

**Words are compared by their codes.** Because every letter has a number (Axiom 12), words can be compared too. The first place where two words differ decides. Java's `compareTo` hands back a number whose *sign* is the answer (the size is Java's own business, so look only at the sign), and Python's `<` hands back a yes or no.

In symbols: "Z" against "a": code(Z) − code(a) = 90 − 97 = −7, which is negative, so "Z" comes first. "10" against "9": code(1) − code(9) = 49 − 57 = −8, so the text "10" comes before the text "9".

```java ex=cmp4 diff
System.out.println("apple".compareTo("banana"));    // a comes before b: negative
System.out.println("Z".compareTo("a"));             // 90 - 97: capitals come first
System.out.println("10".compareTo("9"));            // 49 - 57: "10" comes before "9"
System.out.println("apple".compareTo("apple"));     // same word: zero
```
```python ex=cmp4 diff
print("apple" < "banana")                    # True: a comes before b
print("Z" < "a")                             # True: 90 is below 97
print("10" < "9")                            # True: 49 is below 57
print("apple" == "apple")                    # True: the same word
```

Java will not let you write `<` between two pieces of text. Python will.

```java ex=cmp5 expect=compile-error diff
boolean first = "apple" < "banana";          // can Java compare words with < ?
```
```python ex=cmp5 diff
first = "apple" < "banana"                   # Python can
print(first)
```

::: fact
**`==` does not always mean the same thing.** For numbers, both languages read `==` as "the same number". For text and other objects, Python's `==` asks "is the content the same?". Java's `==` asks "is this the very same object in memory?", and Java uses `.equals()` for the content. The interlude *Same or different?* explains why.
:::

**The shortcut that breaks.** Because the sign of a − b is the answer, it is tempting to compare by subtracting. In a box of fixed size (Axiom 10) the subtraction can run out of room, and then the sign is wrong.

In symbols: 2,000,000,000 − (−2,000,000,000) = 4,000,000,000. That does not fit in an `int`: 4,000,000,000 − 2<sup>32</sup> = 4,000,000,000 − 4,294,967,296 = −294,967,296. The sign says "smaller" when the truth is "bigger".

```java ex=cmp6 diff
int a = 2000000000;
int b = -2000000000;
int gap = a - b;                             // the true gap is 4,000,000,000
System.out.println("a - b   = " + gap);
System.out.println("compare = " + Integer.compare(a, b));
```
```python ex=cmp6 diff
a = 2000000000
b = -2000000000
gap = a - b                                  # Python's int has no limit
print("a - b   =", gap)
print("compare =", (a > b) - (a < b))
```

`Integer.compare` never subtracts. It only asks "is a below b?" and "is a above b?", so it can never run out of room.

::: story label=documented src=recorde,harriot
In 1557 the Welsh mathematician Robert Recorde printed the first equals sign: a pair of parallel lines of equal length, longer than the sign we use today. He chose them because no two things could be more alike. The signs for "less than" and "greater than" came later, in a book by Thomas Harriot printed in 1631, ten years after Harriot's death.
:::

::: breaks
**Three traps.** (1) Do not test decimals with `==`: compare the gap with a small tolerance (Axiom 11). (2) Do not compare by subtracting: the subtraction can wrap, as above. (3) Numbers written as text are compared like words, so "10" comes before "9". Turn the text into a number first.
:::

```java ex=cmpcheck hidden
boolean ok = Integer.compare(3, 5) == -1 && Integer.compare(5, 5) == 0 && Integer.compare(7, 5) == 1
    && Math.max(3, 9) + Math.min(3, 9) == 3 + 9 && (2000000000 - (-2000000000)) < 0
    && "10".compareTo("9") == -8 && "Z".compareTo("a") == -7 && "apple".compareTo("app") == 2
    && Double.NaN != Double.NaN && !(Double.NaN < 1) && !(Double.NaN > 1);
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=cmpcheck hidden
nan = float("nan")
ok = ((7 > 5) - (7 < 5) == 1 and "10" < "9" and "Z" < "a" and max(3, 9) + min(3, 9) == 12
      and 2000000000 - (-2000000000) == 4000000000 and ord("1") - ord("9") == -8
      and nan != nan and not (nan < 1) and not (nan > 1) and not (nan == 1))
print("OK" if ok else "WRONG")
```

::: answer
**(a), True.** A text is compared letter by letter, by the code of each letter (Axiom 12), and the numbers it spells out do not count. The first letters are `1` (code 49) and `9` (code 57), and 49 is below 57, so `"10"` comes first. The comparison program on this card prints `True` for this pair. Java will not even compile `<` on texts, as the next program shows. It uses `compareTo` instead, which gives a negative number (−8) for this pair.

In symbols: code("1") = 49 and code("9") = 57, so 49 − 57 = −8, which is below zero.
:::

@@axiom 14 transitive "Order is transitive" I-L0023 "If a is below b and b is below c, then a is below c: that is what lets us put things in a line."

::: guess title="Guess the output"
In rock, paper, scissors, paper beats rock, rock beats scissors and scissors beats paper. Ask Python to sort the three hands with the rule "x beats y", starting from three different orders. Is the sorted list the same each time?<br>
(a) yes, one answer every time<br>
(b) no, it depends on the order you start from<br>
(c) Python refuses and prints an error<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Suppose a is smaller than b, and b is smaller than c. Then a is smaller than c as well, and nobody has to check it. This is *transitivity*. It is why a list of things can be put in one straight line, why "the smallest of many" has one right answer, and why binary search works.

::: logic
Transitivity is a property of the relation, not of any language. Whenever it holds, comparing neighbours is enough to know about things far apart.
:::

In symbols: if a < b and b < c then a < c.

**Why it holds for numbers.** Hop from a to b: the hop b − a is positive. Hop from b to c: the hop c − b is positive. Two hops to the right make one longer hop to the right (Axiom 1: a positive amount plus a positive amount is positive).

@@fig numberline 0 10 2 3 4 | From 2 hop +3 to 5, then hop +4 to 9. Two hops to the right make one long hop to the right: +7.

In symbols: c − a = (b − a) + (c − b), and a sum of two positive numbers is positive. So c − a > 0, which means a < c.

**What sorting needs.** To sort a list, a program only ever compares two items at a time. Transitivity is what makes those small answers add up to one consistent line. After sorting, every item is below the next one, and so it is below *every* item further along, without anyone checking the pair.

**When it does not hold.** Not every "beats" or "is better than" is transitive. In rock, paper, scissors, paper beats rock, rock beats scissors, and scissors beats paper. Follow the arrows and you come round in a circle. There is no smallest and no biggest, so no way to sort.

@@fig cycle3 paper rock scissors | Follow the arrows and you come back to where you started, so there is no right order.

What happens if you ask a computer to sort with such a rule anyway? The two languages react differently. Java checks while it sorts, and if it sees the circle it may stop with an error. Python does not check. It hands back *some* order, and which one depends on where you started.

::: newjava
A *comparator* is a small function that takes two items and answers with the sign of their comparison. `Arrays.sort(items, comparator)` sorts with it, and `(x, y) -> beats(x, y)` is a short way to write one. `new Random(1)` makes a dice with a fixed starting point, so every run gives the same numbers. `static int beats(int x, int y) { ... }` defines a small function named `beats` (Axiom 22). `try { ... } catch (...) { ... }` is the same as in Axiom 3.
:::

```java ex=ord1 diff
// 0 = rock, 1 = paper, 2 = scissors. beats(x, y) is +1 if x beats y, -1 if y beats x.
static int beats(int x, int y) {
    if (x == y) {
        return 0;
    }
    return ((x - y + 3) % 3 == 1) ? 1 : -1;  // 1 beats 0, 2 beats 1, 0 beats 2
}

public static void main(String[] args) {
    java.util.Random dice = new java.util.Random(1);
    Integer[] hands = new Integer[200];
    for (int i = 0; i < hands.length; i++) {
        hands[i] = dice.nextInt(3);          // a random 0, 1 or 2
    }
    try {
        java.util.Arrays.sort(hands, (x, y) -> beats(x, y));
        System.out.println("sorted without complaint");
    } catch (IllegalArgumentException e) {
        System.out.println("Java says: " + e.getMessage());
    }
}
```
```python ex=ord1 diff
import functools


def beats(x, y):                             # 0 = rock, 1 = paper, 2 = scissors
    if x == y:
        return 0
    return 1 if (x - y + 3) % 3 == 1 else -1


for start in ([0, 1, 2], [1, 2, 0], [2, 0, 1]):
    result = sorted(start, key=functools.cmp_to_key(beats))
    print(start, "sorted to", result)
```

::: newpy
`sorted(items, key=...)` returns a new sorted list. Normally the `key` is a function that gives each item a sort value, for example `key=len`. `functools.cmp_to_key(beats)` turns a two-argument compare function, like Java's comparator, into such a key.
:::

The Python lines show the problem plainly. Each start comes out exactly as it went in, so the same three hands give three different "sorted" lists. Which one you get depends only on where you began. No order is right.

**The same circle hides in plain numbers.** Remember the shortcut that compares by subtracting (Axiom 13). Take three ordinary numbers: 0, 1,500,000,000 and −1,500,000,000. Say "x is below y" when x − y is negative.

In symbols: 0 − 1,500,000,000 is negative, so 0 is below 1,500,000,000. Next, 1,500,000,000 − (−1,500,000,000) = 3,000,000,000, and in an `int` box that wraps to 3,000,000,000 − 2<sup>32</sup> = −1,294,967,296, which is negative, so 1,500,000,000 is "below" −1,500,000,000. And (−1,500,000,000) − 0 is negative, so −1,500,000,000 is below 0. Round and round: a circle, exactly like rock, paper, scissors.

```java ex=ord2 diff
int a = 0;
int b = 1500000000;
int c = -1500000000;
System.out.println("a below b? " + (a - b < 0));    // 0 - 1500000000 is negative
System.out.println("b below c? " + (b - c < 0));    // 3000000000 wraps to negative
System.out.println("c below a? " + (c - a < 0));    // -1500000000 - 0 is negative
```
```python ex=ord2 diff
a = 0
b = 1500000000
c = -1500000000
print("a below b?", a - b < 0)               # 0 - 1500000000 is negative
print("b below c?", b - c < 0)               # 3000000000 is positive: no wrap
print("c below a?", c - a < 0)               # -1500000000 - 0 is negative
```

Java answers "true" three times: a circle. Python answers true, false, true, which is a proper order.

::: story label=documented src=euclid-i
Around 300 BC Euclid began his *Elements* with a short list of "common notions", things too plain to need proof. The first one says that two things which are each equal to a third thing are equal to each other. That is transitivity of equality, written down over two thousand years ago.
:::

::: breaks
**A rule that is not transitive cannot sort.** It can happen with a "beats" rule that goes in a circle, with subtraction that wraps, and with the not-a-number value NaN, which is not below, equal to or above anything, not even itself. Java may stop with the message *Comparison method violates its general contract!*, or it may quietly return a wrong order. Python never complains.
:::

```java ex=ordcheck hidden
boolean cycle = (0 - 1500000000 < 0) && (1500000000 - (-1500000000) < 0) && (-1500000000 - 0 < 0);
boolean transitive = true;
for (int a = -6; a <= 6; a++) {
    for (int b = -6; b <= 6; b++) {
        for (int c = -6; c <= 6; c++) {
            if (a < b && b < c && !(a < c)) {
                transitive = false;
            }
        }
    }
}
System.out.println(cycle && transitive ? "OK" : "WRONG");
```
```python ex=ordcheck hidden
import functools


def beats(x, y):
    if x == y:
        return 0
    return 1 if (x - y + 3) % 3 == 1 else -1


key = functools.cmp_to_key(beats)
cycle_a = sorted([0, 1, 2], key=key)
cycle_b = sorted([1, 2, 0], key=key)
cycle_c = sorted([2, 0, 1], key=key)
transitive = all(a < c for a in range(-6, 7) for b in range(-6, 7) for c in range(-6, 7) if a < b < c)
ok = cycle_a == [0, 1, 2] and cycle_b == [1, 2, 0] and cycle_c == [2, 0, 1] and transitive
ok = ok and (0 - 1500000000 < 0) and not (1500000000 - (-1500000000) < 0)
print("OK" if ok else "WRONG")
```

::: answer
**(b).** The circle has no first hand and no last hand, so there is no right answer for the sort to find. The Python program on this card prints three different "sorted" lists: each start comes back exactly as it went in, `[0, 1, 2]`, `[1, 2, 0]` and `[2, 0, 1]`. Python never complains. Java does the opposite and checks: with 200 random hands it stops and says the comparison rule breaks its contract.
:::

@@axiom 15 branch "Branch" I-L0009 "Do one thing or the other, depending on a yes-or-no answer."

::: guess title="Pick one"
A tiny "nerve cell" adds up two inputs, each 0 or 1, and gives out 1 when the total reaches a threshold t, otherwise 0. Which threshold makes it behave as AND, giving 1 only when both inputs are 1?<br>
(a) t = 1<br>
(b) t = 2<br>
(c) t = 3<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

::: peek title="Is branching really at the heart of AI? We checked." src=mcculloch,rosenblatt,minsky,mycin,serra,hanin,han
**The claim.** A *branch*, a yes-or-no test followed by a choice of road, was the first building block of artificial intelligence. Today's AI still rests on it. It cuts the space of possible inputs into regions with boundaries, and it does this very fast.

**Verdict: right in spirit, with two small corrections.**

**What holds.** The first artificial nerve cell, from McCulloch and Pitts in 1943, was a branch: add up the inputs and *fire* if the total reaches a threshold. Rosenblatt's perceptron of 1958 kept that rule and added a way to learn the weights. Today's favourite neuron, the ReLU, is max(0, x), which is "if x is below zero, give 0, otherwise give x". A network made of them cuts its inputs into flat pieces, and each cut is where one neuron's value is exactly 0. That is a boundary.

**Correction 1: "guessing".** The boundaries are *learned* by guess and correct while the network is trained. Once it is trained, running it does no guessing. It just evaluates the same tests.

**Correction 2: "at speed".** Many of the chips that run AI are graphics chips, and they dislike real jumps. Their threads move in lockstep groups. When threads in one group disagree on an `if`, the chip runs both roads one after the other. So AI code is written as plain arithmetic, such as max, instead of a jump. The *comparison* is everywhere. The *jump* is avoided.

**Not the whole story.** The AI of the 1970s, such as the MYCIN medical program, was a list of hand-written if-then rules, a different way of branching. And one threshold unit alone cannot compute XOR (Axiom 17).
:::

**What it is.** A branch picks one of two roads, using a yes-or-no answer from a comparison (Axiom 13). Yes: go one way. No: go the other. Afterwards both roads join again.

@@fig branch "x < 0 ?" "flip the sign" "keep it" | A branch asks a yes-or-no question, takes one of two roads, and then both roads meet again.

**Mathematics already branches.** A function defined "by cases" is a branch. The absolute value is the classic one.

In symbols: |x| = x when x ≥ 0, and |x| = −x when x < 0.

```java ex=br1
int x = -7;
int absolute;
if (x < 0) {
    absolute = -x;                           // below zero: flip the sign
} else {
    absolute = x;                            // zero or more: keep it
}
System.out.println("|" + x + "| = " + absolute);
```
```python ex=br1
x = -7
if x < 0:
    absolute = -x                            # below zero: flip the sign
else:
    absolute = x                             # zero or more: keep it
print("|" + str(x) + "| = " + str(absolute))
```

There is a short way to write a branch that gives a value. Java calls it the conditional operator and Python calls it a conditional expression. Both read "this if the test is yes, otherwise that".

::: newjava
Java: `test ? valueIfYes : valueIfNo`. Python: `valueIfYes if test else valueIfNo`. Both pick one of two values.
:::

```java ex=br2
int x = -7;
int absolute = (x < 0) ? -x : x;             // if x < 0 then -x, otherwise x
System.out.println(absolute);
```
```python ex=br2
x = -7
absolute = -x if x < 0 else x                # -x if x < 0, otherwise x
print(absolute)
```

**Many roads.** Put branches one after another and the first test that says yes wins. Each test cuts the number line, so a chain of tests slices it into regions. Two cuts make three regions.

In symbols: cuts at 0 and 20 split the number line into t < 0, then 0 ≤ t < 20, then t ≥ 20.

::: newjava
The `for` line here works as in Axiom 9. `for (int t = -10; t <= 30; t += 20)` starts t at −10 and adds 20 each time, so t is −10, then 10, then 30. Python writes it `for t in range(-10, 31, 20):`. The first number is where to start, the second is where to stop (not included), and the third is the step.
:::

```java ex=br3
for (int t = -10; t <= 30; t += 20) {        // t is -10, then 10, then 30
    String word;
    if (t < 0) {
        word = "freezing";
    } else if (t < 20) {
        word = "cool";
    } else {
        word = "warm";
    }
    System.out.println(t + " degrees: " + word);
}
```
```python ex=br3
for t in range(-10, 31, 20):                 # t is -10, then 10, then 30
    if t < 0:
        word = "freezing"
    elif t < 20:
        word = "cool"
    else:
        word = "warm"
    print(t, "degrees:", word)
```

**A neuron is one branch.** Early AI used a unit that adds up its inputs, each multiplied by a weight, and says yes if the total reaches a threshold. That is a single branch. The same unit with threshold 2 acts as AND, and with threshold 1 it acts as OR.

In symbols: the unit says yes when w<sub>1</sub> × x<sub>1</sub> + w<sub>2</sub> × x<sub>2</sub> ≥ t. Here x<sub>1</sub> and x<sub>2</sub> are the inputs, w<sub>1</sub> and w<sub>2</sub> are the weights and t is the threshold.

```java ex=br4
int w1 = 1;                                  // how much input x1 counts
int w2 = 1;                                  // how much input x2 counts
System.out.println("x1 x2 | AND OR");
for (int x1 = 0; x1 <= 1; x1++) {
    for (int x2 = 0; x2 <= 1; x2++) {
        int total = w1 * x1 + w2 * x2;       // add up the weighted inputs
        int andOut = 0;
        int orOut = 0;
        if (total >= 2) {
            andOut = 1;                      // threshold 2: yes only if both are 1
        }
        if (total >= 1) {
            orOut = 1;                       // threshold 1: yes if at least one is 1
        }
        System.out.println(" " + x1 + "  " + x2 + " |  " + andOut + "   " + orOut);
    }
}
```
```python ex=br4
w1 = 1                                       # how much input x1 counts
w2 = 1                                       # how much input x2 counts
print("x1 x2 | AND OR")
for x1 in range(2):
    for x2 in range(2):
        total = w1 * x1 + w2 * x2            # add up the weighted inputs
        and_out = 0
        or_out = 0
        if total >= 2:
            and_out = 1                      # threshold 2: yes only if both are 1
        if total >= 1:
            or_out = 1                       # threshold 1: yes if at least one is 1
        print(f" {x1}  {x2} |  {and_out}   {or_out}")
```

Where is the boundary? Think of the four possible inputs as four points on a flat sheet, with x<sub>1</sub> across and x<sub>2</sub> up. The test w<sub>1</sub>x<sub>1</sub> + w<sub>2</sub>x<sub>2</sub> = t is a straight line across the sheet. One side is the *yes* side, and the other is the *no* side. One `if` tells you which side a point is on.

@@fig boundary and or | A single branch draws a straight line across the sheet. The green side says yes. Different thresholds put the line in different places.

Changing the weights and the threshold moves or turns the line. **Training an AI is, at heart, finding good places for lines like these**, by trying, checking against examples, and nudging. A real network has many neurons, and so many lines, and the lines live in a space with thousands of directions instead of two. But the unit is the same.

**Two branches make a V.** The ReLU neuron is the simplest branch of all: let a number through if it is above zero, otherwise give zero.

In symbols: ReLU(x) = max(0, x), which is x when x > 0 and 0 otherwise. Two of them added together make the absolute value: |x| = max(0, x) + max(0, −x).

@@fig relu3 | The kink max(0, x), its mirror max(0, −x), and their sum. Two bends make a V. More bends make any zig-zag.

::: newjava
`String.format("%2d", x)` writes the whole number `x` using at least 2 characters, padding with spaces on the left, so that columns line up. A bigger number such as `%9d` means a field 9 characters wide. Python does the same inside an f-string: `f"{x:2}"` and `f"{up:9}"`.
:::

```java ex=br5
System.out.println(" x | max(0,x) max(0,-x) sum");
for (int x = -3; x <= 3; x++) {
    int up = 0;
    int down = 0;
    if (x > 0) {
        up = x;                              // max(0, x)
    }
    if (-x > 0) {
        down = -x;                           // max(0, -x)
    }
    System.out.println(String.format("%2d |%9d%10d%4d", x, up, down, up + down));
}
```
```python ex=br5
print(" x | max(0,x) max(0,-x) sum")
for x in range(-3, 4):
    up = 0
    down = 0
    if x > 0:
        up = x                               # max(0, x)
    if -x > 0:
        down = -x                            # max(0, -x)
    print(f"{x:2} |{up:9}{down:10}{up + down:4}")
```

Look at the last column. It is |x| for every x. A network of such bends can follow a curve with short straight pieces, and each bend is a branch.

::: fact
**What the condition may be.** Java insists on a true-or-false answer in an `if`. Python accepts anything, and counts 0, 0.0, the empty text `""`, the empty list `[]` and `None` as *no*, and everything else as *yes*. Java's strictness catches the classic slip of writing `=` (store a value) where `==` (compare) was meant. In Python that slip is a syntax error as well.
:::

```java ex=br6 expect=compile-error diff
int x = 5;
if (x) {                                     // Java wants true or false here
    System.out.println("x is not zero");
}
```
```python ex=br6 diff
x = 5
if x:                                        # Python accepts any value
    print("x is not zero")
```

::: fact src=hennessy
**Computers guess which road a branch takes.** A processor works on several instructions at once, like a production line. When it meets a branch it does not yet know the answer, so it *predicts* one and keeps going. If the guess was right, nothing is lost. If it was wrong, the work on the wrong road is thrown away. This is why a branch that goes the same way most of the time costs little. Graphics chips, which run AI, take another route: see the box at the top of this card.
:::

::: story label=documented src=mcculloch,rosenblatt,minsky
In 1943 the neurophysiologist Warren McCulloch and the logician Walter Pitts described an artificial nerve cell that adds up its inputs and fires when the total reaches a threshold: one branch. In 1958 Frank Rosenblatt kept that rule, gave the inputs weights that can change, and added a way to correct the weights from examples. He called it the perceptron. In 1969 Marvin Minsky and Seymour Papert studied exactly what one such unit can and cannot do (Axiom 17).
:::

::: breaks
**A road that leaves something unset.** If a variable gets its value on only one road, the other road reaches the line that uses it with nothing there. Java refuses to compile such a program. Python only finds out when it runs the line.
:::

```java ex=br7 expect=compile-error diff
int x = 1;
int word;
if (x > 3) {
    word = 1;                                // only this road sets word
}
System.out.println(word);                    // what if x was not above 3?
```
```python ex=br7 diff
x = 1
try:
    if x > 3:
        word = 1                             # only this road sets word
    print(word)                              # what if x was not above 3?
except NameError as problem:
    print("Python says:", problem)
```

```java ex=brcheck hidden
boolean ok = true;
for (int x = -9; x <= 9; x++) {
    int absolute = (x < 0) ? -x : x;
    int up = x > 0 ? x : 0;
    int down = -x > 0 ? -x : 0;
    ok = ok && absolute == Math.abs(x) && up + down == Math.abs(x);
}
for (int x1 = 0; x1 <= 1; x1++) {
    for (int x2 = 0; x2 <= 1; x2++) {
        ok = ok && ((x1 + x2 >= 2 ? 1 : 0) == (x1 & x2)) && ((x1 + x2 >= 1 ? 1 : 0) == (x1 | x2));
    }
}
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=brcheck hidden
ok = all(((-x if x < 0 else x) == abs(x)) and (max(0, x) + max(0, -x) == abs(x)) for x in range(-9, 10))
ok = ok and all((x1 + x2 >= 2) == bool(x1 & x2) and (x1 + x2 >= 1) == bool(x1 | x2) for x1 in (0, 1) for x2 in (0, 1))
try:
    compile("if x = 5:\n    pass", "source", "exec")
    syntax_error = False
except SyntaxError:
    syntax_error = True
falsy = not any([0, 0.0, "", [], None]) and all([1, -1, "a", [0]])
print("OK" if ok and syntax_error and falsy else "WRONG")
```

::: answer
**(b), t = 2.** Only the pair 1 and 1 adds up to 2. The table that the neuron program prints on this card shows it: with threshold 2 the AND column is 1 only for the last row. With threshold 1, a single 1 is enough, and that is OR. A threshold of 3 would never be reached, so the cell would never fire.

In symbols: out = 1 if x1 + x2 ≥ t, otherwise 0. AND uses t = 2 and OR uses t = 1.
:::

@@axiom 16 boolean "Boolean logic" I-L0010 "Join yes-or-no answers with AND, OR and NOT to ask bigger questions."

::: guess title="Which years?"
A year is a leap year if it divides by 4, except when it divides by 100, unless it also divides by 400. Which of these years are leap years: 1900, 1950, 2000, 2050, 2100? Write the leap years: <span class="blank">&nbsp;</span>
:::

**What it is.** One comparison gives one yes or no. Real questions need several answers joined together. *Can three sticks make a triangle?* Only if each stick is shorter than the other two put together. That is three comparisons, and all three must say yes. Joining answers like this is *Boolean logic*, named after George Boole. It has just three joiners: AND, OR and NOT. Small as it is, it is the core of computing: every decision a program makes, and even the adding done inside the chip (Axiom 17), is built from these joiners.

**The stick puzzle.** Lay the longest stick down. Hinge the other two sticks at its ends and swing them up. If together they are longer than the longest stick, their free ends meet and you have a triangle. If not, they cannot reach.

@@fig sticks 3 4 5 | Sticks 3, 4 and 5. The two shorter sticks together (3 + 4 = 7) are longer than the longest one (5), so the ends meet.

@@fig sticks 2 3 6 | Sticks 2, 3 and 6. The two shorter sticks together (2 + 3 = 5) are shorter than the longest one (6). Laid flat they leave a gap of 1.

In symbols: sticks a, b and c make a triangle exactly when a < b + c AND b < a + c AND c < a + b. If c is the longest stick, only the last test can fail, because a ≤ c < b + c and b ≤ c < a + c. If a + b = c exactly, the sticks lie flat on the longest one, and that is not a triangle either.

```java ex=bool1 diff
int a = 2;
int b = 3;
for (int c = 4; c <= 6; c++) {               // third stick: 4, then 5, then 6
    boolean closes = (a < b + c) && (b < a + c) && (c < a + b);   // all three must hold
    System.out.println(a + ", " + b + ", " + c + " make a triangle: " + closes);
}
```
```python ex=bool1 diff
a = 2
b = 3
for c in range(4, 7):                        # third stick: 4, then 5, then 6
    closes = (a < b + c) and (b < a + c) and (c < a + b)   # all three must hold
    print(f"{a}, {b}, {c} make a triangle: {closes}")
```

Sticks 2, 3 and 5 are the flat case: 2 + 3 is exactly 5, which is *not more than* 5, so the answer is no.

**The three joiners.** AND is true only when both answers are true. OR is true when at least one answer is true: the first, or the second, or both. NOT turns true into false and false into true. Java writes them `&&`, `||` and `!`. Python writes `and`, `or` and `not`.

In symbols: ∧ means AND, ∨ means OR and ¬ means NOT. Writing 1 for true and 0 for false, the whole story fits in a small table.

| p | q | p ∧ q (AND) | p ∨ q (OR) | ¬p (NOT) |
|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 | 1 |
| 0 | 1 | 0 | 1 | 1 |
| 1 | 0 | 0 | 1 | 0 |
| 1 | 1 | 1 | 1 | 0 |

**Logic is arithmetic on 0 and 1.** If true is counted as 1 and false as 0, the three joiners become plain sums and products from Axioms 1 and 4.

In symbols: p ∧ q = p × q. ¬p = 1 − p. p ∨ q = p + q − p × q. The product is 1 only when both are 1. The OR formula adds the two and then subtracts the overlap, so that 1 + 1 counts as 1 and not as 2.

```java ex=bool2
System.out.println("p q | AND OR NOT p");
for (int p = 0; p <= 1; p++) {
    for (int q = 0; q <= 1; q++) {
        int both = p * q;                    // AND: 1 only if both are 1
        int either = p + q - p * q;          // OR: 1 if at least one is 1
        int notP = 1 - p;                    // NOT: flips 0 and 1
        System.out.println(p + " " + q + " | " + both + "   " + either + "  " + notP);
    }
}
```
```python ex=bool2
print("p q | AND OR NOT p")
for p in range(2):
    for q in range(2):
        both = p * q                         # AND: 1 only if both are 1
        either = p + q - p * q               # OR: 1 if at least one is 1
        not_p = 1 - p                        # NOT: flips 0 and 1
        print(f"{p} {q} | {both}   {either}  {not_p}")
```

::: fact
**Java prints `true` and `false`. Python prints `True` and `False`.** The words are the same, only the capital letter differs. In Python, `True` and `False` really are the numbers 1 and 0 under another name. In Java they are a separate kind of value and cannot be added.
:::

**The opposite of a joined question.** What is the opposite of "all three tests hold"? It is "at least one test fails". In general, to flip a joined question, flip each part and swap AND for OR (or OR for AND). These are *De Morgan's laws*.

In symbols: ¬(p ∧ q) = ¬p ∨ ¬q, and ¬(p ∨ q) = ¬p ∧ ¬q. Check with p = 1 and q = 0: ¬(1 ∧ 0) = ¬0 = 1, and ¬1 ∨ ¬0 = 0 ∨ 1 = 1. Both sides agree.

For the sticks: "cannot make a triangle" is a ≥ b + c OR b ≥ a + c OR c ≥ a + b. Each `<` became `≥`, and each AND became an OR.

```java ex=bool3 diff
int a = 2;
int b = 3;
int c = 6;
boolean closes = (a < b + c) && (b < a + c) && (c < a + b);
boolean cannot = (a >= b + c) || (b >= a + c) || (c >= a + b);   // De Morgan's flip
System.out.println("closes = " + closes + ", cannot = " + cannot);
System.out.println("always opposite: " + (closes != cannot));
```
```python ex=bool3 diff
a = 2
b = 3
c = 6
closes = (a < b + c) and (b < a + c) and (c < a + b)
cannot = (a >= b + c) or (b >= a + c) or (c >= a + b)   # De Morgan's flip
print("closes =", closes, end=", ")
print("cannot =", cannot)
print("always opposite:", closes != cannot)
```

**Stopping early.** AND is false as soon as one part is false, so there is no need to look at the rest. OR is true as soon as one part is true. Both languages stop early, and programmers use this on purpose: put the safe test first.

In symbols: false ∧ anything = false, and true ∨ anything = true.

```java ex=bool4
int x = 0;
if (x != 0 && 10 / x > 1) {                  // x is 0, so the right side never runs
    System.out.println("10 / x is more than 1");
} else {
    System.out.println("skipped: no division by zero happened");
}
```
```python ex=bool4
x = 0
if x != 0 and 10 / x > 1:                    # x is 0, so the right side never runs
    print("10 / x is more than 1")
else:
    print("skipped: no division by zero happened")
```

Python's `and` and `or` do one more thing. They hand back one of the two values you gave them, not just true or false. `0 or 5` is 5, because `or` returns the first value that counts as yes. Java's `||` insists on true or false on both sides.

```java ex=bool5 expect=compile-error diff
int pick = 0 || 5;                           // Java wants true or false on both sides
```
```python ex=bool5 diff
print(0 or 5)                                # the first one that counts as yes: 5
print(3 and 4)                               # all count as yes: the last one, 4
print("" or "default")                       # empty text counts as no: default
```

**A chain of comparisons.** Mathematics writes 1 < x < 10 for "x is between 1 and 10". Python reads it exactly like that. Java does not allow it. Java needs an AND between two separate tests.

```java ex=bool6 expect=compile-error diff
int x = 5;
boolean between = 1 < x < 10;                // Java reads this as (1 < x) < 10
```
```python ex=bool6 diff
x = 5
print(1 < x < 10)                            # Python reads it the way mathematics does
```

In Java the correct line is `boolean between = 1 < x && x < 10;`.

**Putting it together: the leap year.** A year is a leap year if it divides by 4, except that a century year must divide by 400 as well.

In symbols: leap(y) = (y mod 4 = 0 ∧ y mod 100 ≠ 0) ∨ y mod 400 = 0. So 1900 is not a leap year, because it divides by 100 but not by 400. And 2000 is one, because it divides by 400.

```java ex=bool7 diff
for (int year = 1900; year <= 2100; year += 50) {
    boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    System.out.println(year + " leap year: " + leap);
}
```
```python ex=bool7 diff
for year in range(1900, 2101, 50):
    leap = (year % 4 == 0 and year % 100 != 0) or year % 400 == 0
    print(year, "leap year:", leap)
```

The brackets matter. Without them the joiners would group differently.

::: story label=documented src=boole
In 1854 George Boole, a professor in Cork, published *An Investigation of the Laws of Thought*. His idea was to treat true and false as the numbers 1 and 0, and to show that reasoning with "and", "or" and "not" follows rules much like those of arithmetic. For decades it stayed a subject for logicians. Its great payoff for machines came in 1937 (Axiom 17).
:::

::: breaks
**Four slips.** (1) In Python, `x == 1 or 2` means `(x == 1) or 2`, and that always counts as yes. Write `x == 1 or x == 2`. (2) Java's `&` and `|` also work on true and false, but they run *both* sides, with no early stop. (3) `!a && b` means `(!a) && b`, not `!(a && b)`. (4) The "or" of everyday speech often means "one or the other but not both". The programmer's OR also allows both.
:::

```java ex=boolcheck hidden
boolean ok = true;
for (int p = 0; p <= 1; p++) {
    for (int q = 0; q <= 1; q++) {
        boolean bp = p == 1;
        boolean bq = q == 1;
        ok = ok && ((p * q == 1) == (bp && bq)) && ((p + q - p * q == 1) == (bp || bq)) && ((1 - p == 1) == !bp);
        ok = ok && (!(bp && bq) == (!bp || !bq)) && (!(bp || bq) == (!bp && !bq));
    }
}
for (int a = 1; a <= 12; a++) {
    for (int b = 1; b <= 12; b++) {
        for (int c = 1; c <= 12; c++) {
            boolean closes = (a < b + c) && (b < a + c) && (c < a + b);
            int longest = Math.max(a, Math.max(b, c));
            ok = ok && closes == (2 * longest < a + b + c) && closes != ((a >= b + c) || (b >= a + c) || (c >= a + b));
        }
    }
}
int x = 0;
boolean bothSides = false;
try {
    bothSides = (x != 0) & (10 / x > 1);
} catch (ArithmeticException e) {
    bothSides = true;
}
int[] years = {1900, 2000, 2024, 2026, 2100, 2400};
boolean[] leaps = {false, true, true, false, false, true};
for (int i = 0; i < years.length; i++) {
    ok = ok && (((years[i] % 4 == 0 && years[i] % 100 != 0) || years[i] % 400 == 0) == leaps[i]);
}
System.out.println(ok && bothSides ? "OK" : "WRONG");
```
```python ex=boolcheck hidden
ok = True
for p in (0, 1):
    for q in (0, 1):
        bp, bq = bool(p), bool(q)
        ok = ok and (p * q == 1) == (bp and bq) and (p + q - p * q == 1) == (bp or bq) and (1 - p == 1) == (not bp)
        ok = ok and (not (bp and bq)) == ((not bp) or (not bq)) and (not (bp or bq)) == ((not bp) and (not bq))
for a in range(1, 13):
    for b in range(1, 13):
        for c in range(1, 13):
            closes = (a < b + c) and (b < a + c) and (c < a + b)
            ok = ok and closes == (2 * max(a, b, c) < a + b + c) and closes != ((a >= b + c) or (b >= a + c) or (c >= a + b))
x = 5
ok = ok and (x == 1 or 2) == 2 and (0 or 5) == 5 and (3 and 4) == 4 and ("" or "default") == "default"
for year, leap in ((1900, False), (2000, True), (2024, True), (2026, False), (2100, False), (2400, True)):
    ok = ok and (((year % 4 == 0 and year % 100 != 0) or year % 400 == 0) == leap)
print("OK" if ok else "WRONG")
```

::: answer
**Only 2000.** 1950 and 2050 do not divide by 4. 1900 and 2100 divide by 4 and by 100, but not by 400. 2000 divides by 400. The leap-year program on this card prints `False` for 1900 and 1950, `True` for 2000 and `False` for 2050 and 2100. Its one line is the rule of the question, written with AND, OR and the "not equal" test.

In symbols: leap(y) = (y mod 4 = 0 AND y mod 100 ≠ 0) OR y mod 400 = 0.
:::

@@axiom 17 gates "Gates" - "The small building blocks that join bits: AND, OR, NOT, NAND, NOR, XOR and XNOR."

::: guess title="Guess first"
A gate looks at two bits, so there are four input pairs: 00, 01, 10 and 11. For how many of the four pairs does each gate give 1? Guess for AND, OR, NAND, NOR and XOR, in that order: <span class="blank">&nbsp;</span>
:::

**What it is.** Boolean logic says *what* can be joined. A *gate* is the small part, in a program or in a circuit, that joins two bits and gives one bit back. There are only seven gates worth knowing. With them, and nothing else, a computer adds, compares and decides. This card is the key to the inside of every computer, so it takes a few pages.

@@fig gates | The seven gates. For each: its name, its symbol, and what it answers for the four pairs of inputs. In words: AND wants both, OR wants at least one, NAND is NOT-AND, NOR is NOT-OR, XOR wants exactly one (different), XNOR wants the same.

In symbols: NAND(p, q) = ¬(p ∧ q). NOR(p, q) = ¬(p ∨ q). XOR(p, q) = p ⊕ q = (p ∨ q) ∧ ¬(p ∧ q). XNOR(p, q) = ¬(p ⊕ q).

**XOR means "different".** XOR is 1 when its two inputs are different, and 0 when they are the same. It is also *addition on a clock with two hours*: 0 + 0 = 0, 0 + 1 = 1, 1 + 0 = 1, and 1 + 1 = 2, which on a two-hour clock is back at 0 (Axiom 7).

In symbols: p ⊕ q = (p + q) mod 2. Two handy facts follow: p ⊕ p = 0 (anything XOR itself cancels) and p ⊕ 0 = p (XOR with 0 changes nothing).

::: newjava
The signs `&`, `|` and `^` work on whole numbers. On the numbers 0 and 1 they act as AND, OR and XOR. (Axiom 18 shows them on bigger numbers.) Taking `1 ^ x` flips a single bit. In **both** languages `^` means XOR. It never means "to the power of": for powers use `Math.pow` in Java and `**` in Python.
:::

```java ex=gate1
System.out.println("a b | AND OR NAND NOR XOR XNOR");
for (int a = 0; a <= 1; a++) {
    for (int b = 0; b <= 1; b++) {
        int both = a & b;                    // AND: 1 only if both are 1
        int either = a | b;                  // OR: 1 if at least one is 1
        int nand = 1 ^ (a & b);              // NAND: the opposite of AND
        int nor = 1 ^ (a | b);               // NOR: the opposite of OR
        int xor = a ^ b;                     // XOR: 1 if they are different
        int xnor = 1 ^ (a ^ b);              // XNOR: 1 if they are the same
        System.out.println(a + " " + b + " | " + both + "   " + either + "  " + nand
                + "    " + nor + "   " + xor + "   " + xnor);
    }
}
```
```python ex=gate1
print("a b | AND OR NAND NOR XOR XNOR")
for a in range(2):
    for b in range(2):
        both = a & b                         # AND: 1 only if both are 1
        either = a | b                       # OR: 1 if at least one is 1
        nand = 1 ^ (a & b)                   # NAND: the opposite of AND
        nor = 1 ^ (a | b)                    # NOR: the opposite of OR
        xor = a ^ b                          # XOR: 1 if they are different
        xnor = 1 ^ (a ^ b)                   # XNOR: 1 if they are the same
        print(f"{a} {b} | {both}   {either}  {nand}    {nor}   {xor}   {xnor}")
```

**Why have so many?** Because each one is the answer to a different small question: *both?* (AND), *at least one?* (OR), *not both?* (NAND), *neither?* (NOR), *different?* (XOR), *same?* (XNOR). A circuit designer picks the one that asks the right question.

**One gate is enough: NAND.** Here is the surprise. You do not need all seven. NAND alone can build all the others. A factory that makes only NAND gates can build any computer.

In symbols, using NAND(p, q) = ¬(p ∧ q):

- NOT p = NAND(p, p). When both inputs are the same, the AND is just p, and NAND flips it.
- p ∧ q = NAND(NAND(p, q), NAND(p, q)). The inner NAND is the opposite of AND, so flipping it again gives AND.
- p ∨ q = NAND(NAND(p, p), NAND(q, q)). Flip each input first, then NAND them (De Morgan, Axiom 16).
- p ⊕ q = NAND(NAND(p, t), NAND(q, t)) where t = NAND(p, q). Four NANDs make XOR.

::: newjava
`static int nand(int a, int b) { ... }` defines a little recipe called `nand`. It takes two whole numbers and hands back one. Writing `nand(x, y)` later runs the recipe (Axiom 22 explains this properly). Python writes the same with `def nand(a, b):`. A Java program that defines such recipes also needs to say where it starts, so it has a `main`.
:::

```java ex=gate2
static int nand(int a, int b) {              // the only gate we are allowed to use
    return 1 ^ (a & b);
}

public static void main(String[] args) {
    System.out.println("a b | NOT AND OR XOR   (all built from NAND)");
    for (int a = 0; a <= 1; a++) {
        for (int b = 0; b <= 1; b++) {
            int notA = nand(a, a);                          // NAND of a with itself
            int both = nand(nand(a, b), nand(a, b));        // flip the NAND
            int either = nand(nand(a, a), nand(b, b));      // flip both, then NAND
            int t = nand(a, b);
            int xor = nand(nand(a, t), nand(b, t));         // four NANDs make XOR
            System.out.println(a + " " + b + " | " + notA + "   " + both
                    + "   " + either + "  " + xor);
        }
    }
}
```
```python ex=gate2
def nand(a, b):                              # the only gate we are allowed to use
    return 1 ^ (a & b)


print("a b | NOT AND OR XOR   (all built from NAND)")
for a in range(2):
    for b in range(2):
        not_a = nand(a, a)                           # NAND of a with itself
        both = nand(nand(a, b), nand(a, b))          # flip the NAND
        either = nand(nand(a, a), nand(b, b))        # flip both, then NAND
        t = nand(a, b)
        xor = nand(nand(a, t), nand(b, t))           # four NANDs make XOR
        print(f"{a} {b} | {not_a}   {both}   {either}  {xor}")
```

Compare the printed columns with the table above. They are the same.

**Adding with gates.** Add two single bits and there are two answers to report: the *sum* bit and a *carry* bit for when the sum does not fit in one bit. 1 + 1 is 2, which is 10 in base two: sum 0, carry 1. The sum is XOR and the carry is AND.

@@fig halfadder | A half adder. XOR gives the sum bit. AND gives the carry bit.

In symbols: a + b = 2 × carry + sum, with sum = a ⊕ b and carry = a ∧ b. For 1 + 1: 2 × 1 + 0 = 2. 

| a | b | carry | sum | meaning |
|:-:|:-:|:-:|:-:|:--|
| 0 | 0 | 0 | 0 | 0 + 0 = 0 |
| 0 | 1 | 0 | 1 | 0 + 1 = 1 |
| 1 | 0 | 0 | 1 | 1 + 0 = 1 |
| 1 | 1 | 1 | 0 | 1 + 1 = 10 in base two |

For longer numbers each place also receives the carry from the place on its right. That makes three bits to add: a, b and the carry-in. The *full adder* handles that.

In symbols: sum = a ⊕ b ⊕ carry-in. The carry-out is 1 when at least two of the three bits are 1, which is (a ∧ b) ∨ (carry-in ∧ (a ⊕ b)).

Put four full adders in a row, each passing its carry on to the next, and you can add two 4-bit numbers. Here is 6 + 7 done bit by bit using only gates. The carry ripples from the right to the left, like the carrying you do by hand (Axiom 1).

::: peek
Two small tools from Axiom 18 appear here. `(x >> bit) & 1` picks out the bit of `x` at place number `bit` (0 is the rightmost place). `sum << bit` slides a bit to its place. Read both as "the bit at that place" for now.
:::

```java ex=gate3
int x = 6;                                   // 0110 in base two
int y = 7;                                   // 0111 in base two
int carry = 0;                               // nothing comes in at the right-hand end
int answer = 0;
for (int bit = 0; bit < 4; bit++) {
    int a = (x >> bit) & 1;                  // the bit of x at this place
    int b = (y >> bit) & 1;                  // the bit of y at this place
    int sum = a ^ b ^ carry;                 // sum bit: XOR of the three
    int carryOut = (a & b) | (carry & (a ^ b));   // carry: at least two are 1
    System.out.println("bit " + bit + ": " + a + " + " + b + " + carry " + carry
            + " -> sum " + sum + ", carry out " + carryOut);
    answer = answer | (sum << bit);          // put the sum bit in its place
    carry = carryOut;                        // the carry moves one place left
}
System.out.println(x + " + " + y + " = " + answer);
```
```python ex=gate3
x = 6                                        # 0110 in base two
y = 7                                        # 0111 in base two
carry = 0                                    # nothing comes in at the right-hand end
answer = 0
for bit in range(4):
    a = (x >> bit) & 1                       # the bit of x at this place
    b = (y >> bit) & 1                       # the bit of y at this place
    total = a ^ b ^ carry                    # sum bit: XOR of the three
    carry_out = (a & b) | (carry & (a ^ b))  # carry: at least two are 1
    print(f"bit {bit}: {a} + {b} + carry {carry} -> sum {total}, carry out {carry_out}")
    answer = answer | (total << bit)         # put the sum bit in its place
    carry = carry_out                        # the carry moves one place left
print(x, "+", y, "=", answer)
```

In symbols: 0110<sub>2</sub> + 0111<sub>2</sub> = 1101<sub>2</sub>, and 1101<sub>2</sub> = 8 + 4 + 0 + 1 = 13. A real processor wires 32 or 64 full adders in a row, and every `+` in a program goes through them.

@@pagebreak

**Switching circuits obey the same algebra.** A switch is a gap in a wire that a lever can close. The lamp lights only if current can get all the way round. Now wire two switches *in a row* (one after the other). Current must pass both, so the lamp lights only if A is pressed AND B is pressed. Wire them *side by side*. Current may take either road, so the lamp lights if A OR B is pressed. And a switch that is *closed until you press it* lights the lamp until you press: that is NOT.

@@fig circuits | Switches in a row make AND. Switches side by side make OR. A switch that starts closed makes NOT.

In symbols: let A be 1 when switch A is pressed, and 0 when not. A row is A · B, which is the product (Axiom 16). Side by side is A + B in the OR sense (A ∨ B). A normally closed switch is ¬A. **Every rule of Boole's algebra is now a rule about wires.**

That is more than a curiosity. It means a circuit can be *simplified on paper*, with algebra, before anything is built. Here is a circuit that lights the lamp when "A and B are pressed, or A and C are pressed". Built as written, it has four switches.

In symbols: A · B + A · C = A · (B + C). This is the distributive law of Axiom 5, now for wires. The right side needs only three switches: A in a row with the pair B, C side by side. One switch saved, and the same behaviour.

```java ex=gate4
System.out.println("A B C | 4 switches  3 switches");
for (int a = 0; a <= 1; a++) {
    for (int b = 0; b <= 1; b++) {
        for (int c = 0; c <= 1; c++) {
            int four = (a & b) | (a & c);    // A and B, or A and C: four switches
            int three = a & (b | c);         // A, then B or C: three switches
            System.out.println(a + " " + b + " " + c + " | " + four
                    + "           " + three);
        }
    }
}
```
```python ex=gate4
print("A B C | 4 switches  3 switches")
for a in range(2):
    for b in range(2):
        for c in range(2):
            four = (a & b) | (a & c)         # A and B, or A and C: four switches
            three = a & (b | c)              # A, then B or C: three switches
            print(f"{a} {b} {c} | {four}           {three}")
```

Every row shows the same answer in both columns, so the two circuits behave the same.

**The twist: Boolean algebra bends one more rule.** With ordinary numbers, multiplication spreads over addition, but addition does *not* spread over multiplication. In Boolean algebra both directions work. OR spreads over AND, just as AND spreads over OR.

In symbols: A + (B · C) = (A + B) · (A + C) holds for true and false. With ordinary numbers it fails: 2 + 3 × 4 = 14, but (2 + 3) × (2 + 4) = 5 × 6 = 30.

```java ex=gate5 diff
boolean allSame = true;
for (int a = 0; a <= 1; a++) {
    for (int b = 0; b <= 1; b++) {
        for (int c = 0; c <= 1; c++) {
            int left = a | (b & c);                  // A or (B and C)
            int right = (a | b) & (a | c);           // (A or B) and (A or C)
            if (left != right) {
                allSame = false;
            }
        }
    }
}
System.out.println("equal in all 8 cases: " + allSame);
System.out.println("ordinary numbers: " + (2 + 3 * 4)
        + " against " + ((2 + 3) * (2 + 4)));
```
```python ex=gate5 diff
all_same = True
for a in range(2):
    for b in range(2):
        for c in range(2):
            left = a | (b & c)                       # A or (B and C)
            right = (a | b) & (a | c)                # (A or B) and (A or C)
            if left != right:
                all_same = False
print("equal in all 8 cases:", all_same)
print("ordinary numbers:", 2 + 3 * 4, "against", (2 + 3) * (2 + 4))
```

So Boolean algebra is not just arithmetic wearing a disguise. It is its own algebra, with its own laws. Shannon's idea was that wires obey *that* one.

::: story label=documented src=shannon
In 1937, as a master's student at MIT, Claude Shannon saw that the relay switches in a telephone exchange follow Boole's algebra. Switches in a row act like AND and switches side by side act like OR. So circuits could be designed, and made smaller, by working with symbols on paper. His thesis, published in 1938, became a foundation of digital circuit design.
:::

@@pagebreak

**One gate cannot do everything: why XOR is special.** Remember the neuron of Axiom 15, one branch that fires when a weighted sum reaches a threshold. It can be an AND, an OR, a NAND or a NOR, just by choosing weights. It can **not** be an XOR. Here is the proof, in four lines.

In symbols: suppose the unit fires when w<sub>1</sub>x<sub>1</sub> + w<sub>2</sub>x<sub>2</sub> ≥ t, and suppose it computed XOR. XOR(0, 0) = 0, so 0 < t. XOR(0, 1) = 1, so w<sub>2</sub> ≥ t. XOR(1, 0) = 1, so w<sub>1</sub> ≥ t. Then w<sub>1</sub> + w<sub>2</sub> ≥ 2t, and 2t > t because t is positive. So the unit would also fire for (1, 1). But XOR(1, 1) = 0. A contradiction. No weights work.

@@fig boundary and or xor | Each gate asks for a straight line that puts the dark dots on one side and the white dots on the other. AND and OR have such a line. XOR does not.

The cure is to use *more than one unit*. XOR is "at least one, but not both", which is OR and NAND joined by AND. Each of those three is a single unit that can be built.

::: newjava
`neuron(x1, x2, w1, w2, t)` is a small recipe of our own (Axiom 22) that gives 1 when `w1 * x1 + w2 * x2 >= t` and 0 otherwise. Python writes it with `def`.
:::

```java ex=gate6
static int neuron(int x1, int x2, int w1, int w2, int t) {   // one branch
    if (w1 * x1 + w2 * x2 >= t) {
        return 1;
    }
    return 0;
}

public static void main(String[] args) {
    System.out.println("x1 x2 | XOR from three neurons");
    for (int x1 = 0; x1 <= 1; x1++) {
        for (int x2 = 0; x2 <= 1; x2++) {
            int either = neuron(x1, x2, 1, 1, 1);            // OR
            int notBoth = neuron(x1, x2, -1, -1, -1);        // NAND
            int answer = neuron(either, notBoth, 1, 1, 2);   // AND of those two
            System.out.println(" " + x1 + "  " + x2 + " |  " + answer);
        }
    }
}
```
```python ex=gate6
def neuron(x1, x2, w1, w2, t):               # one branch
    if w1 * x1 + w2 * x2 >= t:
        return 1
    return 0


print("x1 x2 | XOR from three neurons")
for x1 in range(2):
    for x2 in range(2):
        either = neuron(x1, x2, 1, 1, 1)             # OR
        not_both = neuron(x1, x2, -1, -1, -1)        # NAND
        answer = neuron(either, not_both, 1, 1, 2)   # AND of those two
        print(f" {x1}  {x2} |  {answer}")
```

Three units, two layers: the first two look at the inputs, the third looks at their answers. That is the smallest example of a *layered* network, and every deep network is a very large version of it.

::: story label=documented src=minsky
In 1969 Marvin Minsky and Seymour Papert published *Perceptrons*, which worked out exactly what a single layer of threshold units can and cannot compute. XOR is the famous example. The book did not rule out several layers, which can do XOR as above, but it is often blamed for a long chill in research on neural networks.
:::

::: breaks
**Mixing up the gate with its opposite.** NAND is "not both", so it is 1 for three of the four input pairs. NOR is "neither", so it is 1 for only one pair. And XOR is not the OR of everyday speech: XOR(1, 1) = 0, while OR(1, 1) = 1.
:::

```java ex=gatecheck hidden
boolean ok = true;
for (int a = 0; a <= 1; a++) {
    for (int b = 0; b <= 1; b++) {
        int nandAB = 1 ^ (a & b);
        int notA = 1 ^ (a & a);
        int t = 1 ^ (a & b);
        int xor = 1 ^ ((1 ^ (a & t)) & (1 ^ (b & t)));
        int andViaNand = 1 ^ (1 ^ (a & b));
        int orViaNand = 1 ^ ((1 ^ (a & a)) & (1 ^ (b & b)));
        ok = ok && notA == 1 - a && andViaNand == (a & b) && orViaNand == (a | b) && xor == (a ^ b) && nandAB == 1 - (a & b);
        ok = ok && ((a ^ b) == (a + b) % 2) && ((a ^ a) == 0) && ((a ^ 0) == a);
        for (int c = 0; c <= 1; c++) {
            ok = ok && ((a | (b & c)) == ((a | b) & (a | c))) && (((a & b) | (a & c)) == (a & (b | c)));
            ok = ok && (((a & b) | (c & (a ^ b))) == (a + b + c >= 2 ? 1 : 0));
        }
    }
}
for (int x = 0; x < 16; x++) {
    for (int y = 0; y < 16; y++) {
        int carry = 0;
        int answer = 0;
        for (int bit = 0; bit < 4; bit++) {
            int a = (x >> bit) & 1;
            int b = (y >> bit) & 1;
            answer |= (a ^ b ^ carry) << bit;
            carry = (a & b) | (carry & (a ^ b));
        }
        ok = ok && answer == (x + y) % 16 && carry == (x + y) / 16;
    }
}
int xorUnits = 0;
int[] gatesFound = new int[4];
for (int w1 = -5; w1 <= 5; w1++) {
    for (int w2 = -5; w2 <= 5; w2++) {
        for (int t = -5; t <= 5; t++) {
            int pattern = 0;
            for (int x1 = 0; x1 <= 1; x1++) {
                for (int x2 = 0; x2 <= 1; x2++) {
                    pattern = pattern * 2 + ((w1 * x1 + w2 * x2 >= t) ? 1 : 0);
                }
            }
            if (pattern == 6 || pattern == 9) {
                xorUnits++;
            }
            if (pattern == 1) { gatesFound[0] = 1; }
            if (pattern == 7) { gatesFound[1] = 1; }
            if (pattern == 14) { gatesFound[2] = 1; }
            if (pattern == 8) { gatesFound[3] = 1; }
        }
    }
}
ok = ok && xorUnits == 0 && gatesFound[0] + gatesFound[1] + gatesFound[2] + gatesFound[3] == 4;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=gatecheck hidden
def nand(a, b):
    return 1 ^ (a & b)


ok = True
for a in (0, 1):
    for b in (0, 1):
        t = nand(a, b)
        ok = ok and nand(a, a) == 1 - a and nand(t, t) == (a & b)
        ok = ok and nand(nand(a, a), nand(b, b)) == (a | b) and nand(nand(a, t), nand(b, t)) == (a ^ b)
        ok = ok and (a ^ b) == (a + b) % 2 and (a ^ a) == 0 and (a ^ 0) == a
        for c in (0, 1):
            ok = ok and (a | (b & c)) == ((a | b) & (a | c)) and ((a & b) | (a & c)) == (a & (b | c))
            ok = ok and ((a & b) | (c & (a ^ b))) == (1 if a + b + c >= 2 else 0)
for x in range(16):
    for y in range(16):
        carry, answer = 0, 0
        for bit in range(4):
            a, b = (x >> bit) & 1, (y >> bit) & 1
            answer |= (a ^ b ^ carry) << bit
            carry = (a & b) | (carry & (a ^ b))
        ok = ok and answer == (x + y) % 16 and carry == (x + y) // 16
patterns = set()
for w1 in range(-5, 6):
    for w2 in range(-5, 6):
        for t in range(-5, 6):
            p = 0
            for x1 in (0, 1):
                for x2 in (0, 1):
                    p = p * 2 + (1 if w1 * x1 + w2 * x2 >= t else 0)
            patterns.add(p)
ok = ok and 6 not in patterns and 9 not in patterns and {1, 7, 14, 8} <= patterns
print("OK" if ok else "WRONG")
```

::: answer
**1, 3, 3, 1, 2.** The table that the first program prints on this card shows each gate as a column of four answers. AND is 1 only for the pair 11. OR is 1 for every pair except 00. NAND is the exact opposite of AND, and NOR the exact opposite of OR, so their counts are 4 − 1 = 3 and 4 − 3 = 1. XOR is 1 when the two bits differ: the pairs 01 and 10.

In symbols: count of 1s in NOT g = 4 − count of 1s in g.
:::

@@axiom 18 bitwise "Bitwise operations" I-L0008 "Work on all the bits of a number at once: AND, OR, XOR, NOT and shifts."

::: guess title="Guess the output"
Sliding every bit one place to the right halves a number. What does `-7 >> 1` print?<br>
(a) -3<br>
(b) -4<br>
(c) 3<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Inside the machine a whole number is a row of bits (Axiom 9). The gates of Axiom 17 can work on a whole row at once. AND, OR and XOR line two numbers up *place by place*, and NOT flips every place. A *shift* slides the whole row left or right. These are the *bitwise operations*. They are quick, and they let one number carry many yes-or-no facts at the same time.

::: logic
For AND, OR, XOR and NOT, place k of the answer depends only on place k of the inputs. Places never disturb each other. Only a shift moves bits from one place to another. This is true in every language.
:::

@@fig bitop 12 10 and 4 | 12 is 1100 (8 + 4) and 10 is 1010 (8 + 2). AND keeps a 1 only where both numbers have one: the 8s place. The answer is 1000, which is 8.

@@fig bitop 12 10 xor 4 | The same two numbers with XOR. A 1 appears wherever they differ: the 4s place and the 2s place. The answer is 0110, which is 4 + 2 = 6.

| Operation | Java | Python | What it does |
|:--|:-:|:-:|:--|
| AND | `a & b` | `a & b` | 1 where both have a 1 |
| OR | `a | b` | `a | b` | 1 where at least one has a 1 |
| XOR | `a ^ b` | `a ^ b` | 1 where they differ |
| NOT | `~a` | `~a` | flips every place |
| shift left | `a << k` | `a << k` | slide k places left, fill with 0 |
| shift right | `a >> k` | `a >> k` | slide k places right, keep the sign |
| shift right, fill with 0 | `a >>> k` | none | Java only (see the Fact below) |

In symbols: 1100<sub>2</sub> AND 1010<sub>2</sub> = 1000<sub>2</sub> = 8. OR gives 1110<sub>2</sub> = 14. XOR gives 0110<sub>2</sub> = 6.

```java ex=bit1
int a = 12;                                  // 1100 in base two
int b = 10;                                  // 1010 in base two
System.out.println("a & b = " + (a & b));    // 1000, which is 8
System.out.println("a | b = " + (a | b));    // 1110, which is 14
System.out.println("a ^ b = " + (a ^ b));    // 0110, which is 6
System.out.println("~a    = " + (~a));        // every place flipped: -13
```
```python ex=bit1
a = 12                                       # 1100 in base two
b = 10                                       # 1010 in base two
print("a & b =", a & b)                      # 1000, which is 8
print("a | b =", a | b)                      # 1110, which is 14
print("a ^ b =", a ^ b)                      # 0110, which is 6
print("~a    =", ~a)                         # every place flipped: -13
```

**Why is ~12 equal to −13?** Add a number to its own flip. In every place one of the two has a 1 and the other has a 0, so the sum is a row of all ones. And a row of all ones is −1: it is one step below zero on the dial of Axiom 10.

In symbols: a + ~a = −1, so ~a = −a − 1. Check: ~12 = −12 − 1 = −13.

**Shifts slide the row.** In base ten, sliding every digit of 25 one place to the left and filling the gap with 0 gives 250, ten times as big (Axiom 8). In base two the same slide *doubles* the number, because every place is worth twice the place on its right. Sliding to the right halves it, and the place that falls off the end is lost.

@@fig shift 5 2 8 | 5 is 101. One slide to the left gives 1010, which is 10. Two slides give 10100, which is 20. Every slide doubles.

In symbols: a << k = a × 2<sup>k</sup>. And a >> k = floor(a ÷ 2<sup>k</sup>), where *floor* means "round down to the whole number below". So 5 << 3 = 5 × 8 = 40, and 40 >> 3 = 40 ÷ 8 = 5.

```java ex=bit2 diff
System.out.println(5 << 1);                  // 10: the same as 5 * 2
System.out.println(5 << 3);                  // 40: the same as 5 * 8
System.out.println(40 >> 3);                 // 5: the same as 40 / 8
System.out.println(-7 >> 1);                 // -4: sliding right rounds DOWN
System.out.println(-7 / 2);                  // -3: Java's division cuts toward zero
```
```python ex=bit2 diff
print(5 << 1)                                # 10: the same as 5 * 2
print(5 << 3)                                # 40: the same as 5 * 8
print(40 >> 3)                               # 5: the same as 40 // 8
print(-7 >> 1)                               # -4: sliding right rounds DOWN
print(-7 // 2)                               # -4: Python's // rounds down as well
```

Look at the last two lines. −7 ÷ 2 is −3.5. Rounding *down* gives −4, and cutting toward zero gives −3. A right slide always rounds down. Python's `//` rounds down too, so in Python the two agree. Java's `/` cuts toward zero (Axiom 7), so for negative odd numbers Java's `/` and `>>` differ by one.

**Masks: reading and changing single bits.** To work on place k alone, make a number with a single 1 at place k. It is `1 << k`, which is 2<sup>k</sup>, and it is called a *mask*. Then use one gate:

In symbols: let m = 2<sup>k</sup>. Bit k of x is floor(x ÷ 2<sup>k</sup>) mod 2. To *set* it to 1: x OR m. To *clear* it to 0: x AND (NOT m). To *flip* it: x XOR m.

```java ex=bit3
int x = 10;                                  // 1010 in base two
System.out.println("read bit 3:  " + ((x >> 3) & 1));    // slide it to place 0
System.out.println("set bit 0:   " + (x | (1 << 0)));    // OR with 0001
System.out.println("clear bit 1: " + (x & ~(1 << 1)));   // AND with 1101
System.out.println("flip bit 2:  " + (x ^ (1 << 2)));    // XOR with 0100
```
```python ex=bit3
x = 10                                       # 1010 in base two
print(f"read bit 3:  {(x >> 3) & 1}")        # slide it to place 0
print(f"set bit 0:   {x | (1 << 0)}")        # OR with 0001
print(f"clear bit 1: {x & ~(1 << 1)}")       # AND with 1101
print(f"flip bit 2:  {x ^ (1 << 2)}")        # XOR with 0100
```

Check by hand. 1010 has a 1 at place 3, so reading place 3 gives 1. Setting place 0 gives 1011, which is 11. Clearing place 1 gives 1000, which is 8. Flipping place 2 gives 1110, which is 14. One `int` can carry 32 such yes-or-no facts, so programs use it as a bag of switches.

**Even or odd, from the last bit.** Every place except the rightmost is worth an even number (2, 4, 8, ...). So a whole number is even exactly when its rightmost bit is 0, and `x & 1` gives that bit. (Layer 1 comes back to this.) But there is a trap in the way it is written:

```java ex=bit4 expect=compile-error diff
int x = 6;
boolean even = x & 1 == 0;                   // is the rightmost bit 0?
```
```python ex=bit4 diff
for x in (6, 5):
    even = x & 1 == 0                        # Python reads this as (x & 1) == 0
    print(x, "is even:", even)
```

Java tests `==` *before* `&`, so it reads `x & (1 == 0)`: a number AND a yes-or-no answer, which makes no sense, and it refuses. Python happens to read it the way you meant. **Always write the brackets**: `(x & 1) == 0`. They are correct in both languages.

::: fact
**A shift cannot slide past the end of the box.** A Java `int` has 32 places. `1 << 31` slides the 1 into the sign place, so the answer is −2,147,483,648. And the count is taken *modulo the width*: `1 << 32` asks for 32 places, which counts as 0 places, so you get 1 back. For 64 places start from a `long`: `1L << 32`. Python's integers have no width, so `1 << 32` is simply 4,294,967,296.

Java also has `>>>`, which slides right and fills the gap with 0 instead of copying the sign. Python has no `>>>`. To get the same answer, first cut the number to 32 bits with the mask `0xFFFFFFFF` (`0x` starts base sixteen, and each `F` is four 1-bits, so eight Fs are 32 ones).
:::

```java ex=bit5 diff
System.out.println(1 << 31);                 // the 1 lands on the sign place
System.out.println(1 << 32);                 // 32 places counts as 0 places
System.out.println(1L << 32);                // a long has 64 places: no problem
System.out.println(-8 >> 1);                 // keeps the sign: -4
System.out.println(-8 >>> 1);                // fills with 0: big and positive
```
```python ex=bit5 diff
print(1 << 31)                               # no box, so no sign place
print(1 << 32)                               # the number just keeps growing
print(1 << 32)                               # the same as Java's 1L << 32
print(-8 >> 1)                               # keeps the sign: -4
print((-8 & 0xFFFFFFFF) >> 1)                # cut to 32 bits first, then slide
```

**A mask can replace a remainder.** Take a power of two such as 8 = 2<sup>3</sup>. Then 8 − 1 = 7 is 111 in base two: three ones. ANDing with 7 keeps the lowest three bits and throws the rest away. What is left is exactly what remains after dividing by 8.

In symbols: x mod 2<sup>k</sup> = x AND (2<sup>k</sup> − 1). For example 9 = 1001<sub>2</sub>, and 1001 AND 0111 = 0001 = 1, which is 9 mod 8.

```java ex=bit6 diff
for (int x = -3; x <= 9; x += 6) {           // x is -3, then 3, then 9
    System.out.println(x + ": % 8 gives " + (x % 8) + ", & 7 gives " + (x & 7));
}
```
```python ex=bit6 diff
for x in range(-3, 10, 6):                   # x is -3, then 3, then 9
    print(f"{x}: % 8 gives {x % 8}, & 7 gives {x & 7}")
```

For −3 the two languages differ on `% 8`. Java's `%` follows its division and gives −3 (Axiom 7). Python's `%` gives 5. The mask `& 7` gives 5 in *both*: −3 = −1 × 8 + 5, and the lowest three bits of −3 are 101, which is 5. So `& 7` is the same as Python's `% 8`, the mathematician's remainder.

::: fact src=openjdk
**Java's HashMap uses exactly this trick.** A `HashMap` (Interludes A and B) keeps its list of slots at a power-of-two size n. To pick the slot for a key it computes `(n - 1) & hash` (after mixing the key's hash number a little): the mask from above, instead of a division. With n = 16 that is `hash & 15`, the lowest four bits. I checked this in the compiled code of the library: the instructions `iconst_1`, `isub`, `iand` appear in its method `putVal`.
:::

::: peek title="Why computers love shifts"
**Shifting is among the cheapest things a processor does.** Moving every bit one place is a change of wiring: each bit is passed to its neighbour's place. Nothing is added and no carry has to ripple along (Axiom 17). A general division is much more work: on most processors it takes many clock ticks where a shift takes one. (The exact numbers differ from chip to chip, so none are given here.) So the programs that turn your code into machine instructions, the *compilers*, swap an operation for a shift whenever they can.

**I tried it.** I wrote four one-line functions in the language C, compiled them with gcc 13.3.0 at its usual speed setting (`-O2`) and read the instructions it chose:

| What the code says | What the machine is told to do |
|:--|:--|
| `x * 8` (no negatives) | scale by 8 in the address unit: a shift left by 3 |
| `x / 16` (no negatives) | `shr 4`: a shift right by 4 |
| `x % 8` (no negatives) | `and 7`: keep the lowest three bits |
| `x / 2` (negatives allowed) | `shr 31`, `add`, `sar 1`: a shift with a small fix-up |

Why the fix-up in the last row? A right slide rounds down, but C and Java cut toward zero. They differ only for negative odd numbers. So the compiler first adds 1 to a negative number (`shr 31` pulls out the sign bit, which is 1 for a negative number) and then slides. Check with −7: (−7 + 1) >> 1 = −6 >> 1 = −3, the same as −7 / 2 in Java.

**Where else this shows up.** The same bit tricks come back in Layer 1: checking whether a number is a power of two, counting the 1s in a number, and picking out its lowest 1. You do not have to remember any of them now. This box only says: when a programmer writes a shift, there is a reason.
:::

**Multiplying with shifts: the scribes' table again.** In Axiom 4 the Rhind scribes worked out 7 × 7 with a table of doublings: 1 → 7, 2 → 14, 4 → 28. They ticked the rows whose left number is part of 7 = 4 + 2 + 1, and added the right-hand numbers: 28 + 14 + 7 = 49. The computer does the very same thing with real shifts. The doubling is `a << 1`. The ticking is the lowest bit of the other number, `b & 1`. And moving on to the next row is `b >> 1`, which drops the bit that was just used.

::: newjava
`while (condition) { ... }` repeats the block for as long as the condition is true, and checks it again before every round. Python writes `while condition:` with an indented block. Axiom 20 explains loops properly.
:::

```java ex=bit7
int a = 7;                                   // doubles each round: 7, 14, 28
int b = 7;                                   // halves each round: 7, 3, 1
int total = 0;
while (b > 0) {
    if ((b & 1) == 1) {                      // is the rightmost bit of b a 1?
        total = total + a;                   // then this row is ticked: add it
    }
    System.out.println("a = " + a + ", b = " + b + ", total so far = " + total);
    a = a << 1;                              // double a
    b = b >> 1;                              // drop the bit just used
}
System.out.println("7 x 7 = " + total);
```
```python ex=bit7
a = 7                                        # doubles each round: 7, 14, 28
b = 7                                        # halves each round: 7, 3, 1
total = 0
while b > 0:
    if (b & 1) == 1:                         # is the rightmost bit of b a 1?
        total = total + a                    # then this row is ticked: add it
    print(f"a = {a}, b = {b}, total so far = {total}")
    a = a << 1                               # double a
    b = b >> 1                               # drop the bit just used
print("7 x 7 =", total)
```

In symbols: 7 = 111<sub>2</sub> = 4 + 2 + 1, so 7 × 7 = 7 × 4 + 7 × 2 + 7 × 1 = 28 + 14 + 7 = 49. Try 6 × 7: 6 = 110<sub>2</sub> = 4 + 2, so the row for 1 is *not* ticked, and 6 × 7 = 28 + 14 = 42, the six sevens of Axiom 4.

::: story label=unknown
Nobody knows who first noticed that sliding digits is the same as multiplying by the base. In base ten it is easy to see: 25 with a zero added is 250. The Rhind papyrus (Axiom 4) already multiplies by doubling and adding, which is the same method, but no line of descent from those scribes to the shift instruction of a computer is documented.
:::

::: breaks
**Four slips.** (1) `2 ^ 3` is **1**, not 8: `^` is XOR in both languages (Axiom 17). For powers use `1 << 3` or `Math.pow` in Java and `2 ** 3` in Python. (2) A shift count that is as big as the width wraps round in Java (`1 << 32` is 1). (3) For negative numbers, `>>` and `/` differ in Java. (4) Without brackets, `x & 1 == 0` is read differently in the two languages.
:::

```java ex=bitcheck hidden
boolean ok = true;
for (int x = -40; x <= 40; x++) {
    for (int k = 0; k <= 10; k++) {
        ok = ok && ((x << k) == x * (1 << k)) && ((x >> k) == Math.floorDiv(x, 1 << k));
    }
    ok = ok && ((x & 7) == Math.floorMod(x, 8)) && (~x == -x - 1) && ((x + ~x) == -1);
    ok = ok && (((x & 1) == 0) == (x % 2 == 0));
}
for (int x = 0; x <= 40; x++) {
    for (int k = 0; k <= 5; k++) {
        ok = ok && (((x >> k) & 1) == (x / (1 << k)) % 2);
        ok = ok && ((x | (1 << k)) == x + (((x >> k) & 1) == 0 ? (1 << k) : 0));
        ok = ok && ((x & ~(1 << k)) == x - (((x >> k) & 1) == 1 ? (1 << k) : 0));
        ok = ok && ((x ^ (1 << k)) == (((x >> k) & 1) == 1 ? x - (1 << k) : x + (1 << k)));
    }
}
for (int p = 0; p <= 50; p++) {
    for (int q = 0; q <= 50; q++) {
        int a = p;
        int b = q;
        int total = 0;
        while (b > 0) {
            if ((b & 1) == 1) {
                total = total + a;
            }
            a = a << 1;
            b = b >> 1;
        }
        ok = ok && total == p * q;
    }
}
ok = ok && (-8 >>> 1) == 2147483644 && (1 << 32) == 1 && (1L << 32) == 4294967296L;
ok = ok && (1 << 31) == Integer.MIN_VALUE && (2 ^ 3) == 1 && (-7 >> 1) == -4 && (-7 / 2) == -3;
ok = ok && (12 & 10) == 8 && (12 | 10) == 14 && (12 ^ 10) == 6 && ~12 == -13;
ok = ok && (-3 % 8) == -3 && (-3 & 7) == 5;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=bitcheck hidden
ok = True
for x in range(-40, 41):
    for k in range(11):
        ok = ok and (x << k) == x * 2 ** k and (x >> k) == x // 2 ** k
    ok = ok and (x & 7) == x % 8 and ~x == -x - 1 and (x + ~x) == -1
    ok = ok and ((x & 1) == 0) == (x % 2 == 0)
for x in range(41):
    for k in range(6):
        ok = ok and ((x >> k) & 1) == (x // 2 ** k) % 2
        ok = ok and (x | (1 << k)) == x + (2 ** k if ((x >> k) & 1) == 0 else 0)
        ok = ok and (x & ~(1 << k)) == x - (2 ** k if ((x >> k) & 1) == 1 else 0)
        ok = ok and (x ^ (1 << k)) == (x - 2 ** k if ((x >> k) & 1) == 1 else x + 2 ** k)
for p in range(51):
    for q in range(51):
        a, b, total = p, q, 0
        while b > 0:
            if (b & 1) == 1:
                total = total + a
            a = a << 1
            b = b >> 1
        ok = ok and total == p * q
ok = ok and ((-8 & 0xFFFFFFFF) >> 1) == 2147483644 and (1 << 32) == 4294967296
ok = ok and (2 ^ 3) == 1 and (-7 >> 1) == -4 and (-7 // 2) == -4
ok = ok and (12 & 10) == 8 and (12 | 10) == 14 and (12 ^ 10) == 6 and ~12 == -13
ok = ok and (-3 % 8) == 5 and (-3 & 7) == 5
print("OK" if ok else "WRONG")
```

::: answer
**(b), −4.** Halving −7 gives −3.5, and sliding right rounds *down*, to −4. The shift program on this card prints `-4` in both languages. Division behaves differently in Java: the line under it, `-7 / 2`, prints `-3`, because Java's division cuts toward zero (Axiom 6). Python's `//` rounds down like the shift, and prints `-4`.

In symbols: −7 ÷ 2 = −3.5, and rounded down it is −4.
:::
