<!-- V23 · 2026-12-28 20:29 CST -->
@@part layer1 "Layer 1: the building blocks" tan

The axioms are the smallest true ideas. A **block** is the next size up: a habit, made only of axioms and of earlier blocks, that turns up again and again. You have already used the first few of them, by hand and without a name, in the fourteen problems of the last part. Here each block gets a name, a picture, code you can paste, and the reasons it works.

**An order that never looks forward.** A block may use the axioms and the blocks before it, and nothing else. The line under each title says exactly which. So a card is never a puzzle that needs a later card to solve.

| # | Block | Made from | Met by hand in | Comes back in |
|--:|---|---|---|---|
| 1 | Accumulator | variable, repeat, add, compare | Problems 6, 11 | Problems 16, 19 |
| 2 | Even or odd | divide with remainder, base two, bitwise operations | Problem 3 | Problem 19, Blocks 3 and 10 |
| 3 | Divisibility | divide with remainder, compare, even or odd | Problems 3, 6 | Problem 15 |
| 4 | How many fit, and round up | divide with remainder, add, subtract, compare, divisibility | Problems 8, 9 | the problems on grouping |
| 5 | Digit extraction | positional notation, divide with remainder, repeat, accumulator | Problems 11, 13 | Problem 17, Block 7 |
| 6 | Assemble from digits | positional notation, multiply, add, repeat, digit extraction | Problems 12, 13 | Problem 17 |
| 7 | Carry | add, divide with remainder, positional notation, digit extraction | none yet | Problem 18 |
| 8 | Lowest set bit trick | bitwise operations, subtract, base two, fixed-width integer | Problem 14 | Problems 15, 16, Block 9 |
| 9 | Power of two check | lowest set bit trick, compare, Boolean logic, positional notation | Problem 10 (for 3) | Problem 15 |
| 10 | Binary doubling | add, base two, positional notation, repeat, even or odd | Axiom 4, Problem 14 | Problem 19 |
| 11 | Guess and refine | repeat, compare, stop early, divide with remainder, fixed-width integer | none yet | Problem 20 |

Problems 15 to 20, where the blocks come back, are the next piece of the book and are not in this edition.

**How a block card is laid out.**

- **What it is** says the idea in plain words, with a picture. Every sentence of maths in English is said again *in symbols*.
- **The code** is Java and Python, the same plan in both, with the output the machine really printed.
- **Why it works** *derives* the block: each step names the axiom it stands on. If you forget a block, this is how you rebuild it.
- **Breaks when** shows a concrete failure and its real output.
- **Keep in your head, derive the rest** is the tan box at the end. It answers one question: of everything on this card, what is worth remembering, and what can you always work out again?

**What this edition covers, honestly.** The Atlas registry lists 49 blocks at this level. The eleven cards of this part cover twelve of them (Block 4 holds two). The other **37** are real blocks, listed in a few short tables at the end of this part, but they have no card of their own yet. The twenty problems of this book need only the eleven.

@@block 1 accumulator "Accumulator" I-L0025 "A loop that keeps one small thing in its pocket from round to round." needs=ax:variable,ax:repeat,ax:add,ax:compare

::: guess title="Spot the slip"
A loop finds the biggest item of a row. It keeps a "best so far" box and starts it at 0. The row is −5, −2, −9. What does the loop report?<br>
(a) −2<br>
(b) 0<br>
(c) −9<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Most loops exist to *collect* something. The collecting needs one box that lives *outside* the loop, so that each round can read what the earlier rounds left there and leave something new (Axiom 19, Axiom 20). That box is the **accumulator**. Three flavours cover almost every use:

- a **running total**: start at 0 and add each item;
- a **running count**: start at 0 and add 1 for each item that passes a test;
- a **best so far**: start with the first item and replace it whenever a better one comes along.

@@fig varbox "item=none" "total=0" -> "item=15" "total=15" -> "item=4" "total=19" -> "item=42" "total=61" | A running total over the row 15, 4, 42, ... The shaded box is the one that changed. Each round reads the old total and leaves a new one.

In symbols: total<sub>0</sub> = 0, and total<sub>k</sub> = total<sub>k−1</sub> + a<sub>k</sub>. After k rounds, total<sub>k</sub> = a<sub>1</sub> + a<sub>2</sub> + … + a<sub>k</sub>.

**The code.** One loop, three accumulators. The `print` line inside the loop shows the boxes after every round, so you can watch the pocket fill.

::: newjava title="Reminder · counting the boxes of a row"
`row.length` is the number of boxes in a Java row, and `row[i]` is the item in box number `i`, counted from 0 (Axiom 23). Python's twins are `len(row)` and `row[i]`. `String.format("%5d", n)` pads a number to five places so that columns line up; Python's `f"{n:5d}"` does the same.
:::

```java ex=b01a
int[] row = {15, 4, 42, 8, 23, 16};
int total = 0;                          // starts at 0: adding 0 changes nothing
int evens = 0;                          // a count starts at 0 as well
int best = row[0];                      // a best starts with the first item
System.out.println("round  item  total  evens  best");
for (int i = 0; i < row.length; i++) {
    int item = row[i];
    total = total + item;               // the running total
    if (item % 2 == 0) {
        evens = evens + 1;              // the running count
    }
    if (item > best) {
        best = item;                    // the best so far
    }
    System.out.print(String.format("%5d %5d", i + 1, item));
    System.out.println(String.format(" %6d %6d %5d", total, evens, best));
}
System.out.println("total " + total + ", evens " + evens + ", best " + best);
```
```python ex=b01a
row = [15, 4, 42, 8, 23, 16]
total = 0                               # starts at 0: adding 0 changes nothing
evens = 0                               # a count starts at 0 as well
best = row[0]                           # a best starts with the first item
print("round  item  total  evens  best")
for i in range(len(row)):
    item = row[i]
    total = total + item                # the running total
    if item % 2 == 0:
        evens = evens + 1               # the running count
    if item > best:
        best = item                     # the best so far
    print(f"{i + 1:5d} {item:5d} {total:6d} {evens:6d} {best:5d}")
print("total", total, end="")
print(", evens", evens, end="")
print(", best", best)
```

**Watch it run.** Read down one column at a time. The *total* column only ever grows: 15, then 19, then 61, and so on up to 108. The *evens* column goes up only on the rounds whose item is even (4, 42, 8 and 16 are even; 15 and 23 are not), so it ends at 4. The *best* column starts at 15 and stays there through the 4, jumps to 42 when the 42 arrives, and then never moves again, because nothing after it is bigger. Three accumulators, one loop, one pass over the row.

::: logic
**Why the answer is right: say what is true after every round.** After round k, the total holds a<sub>1</sub> + … + a<sub>k</sub>. Before the first round that is true, because the sum of no items is 0 (Axiom 3). If it is true before a round, then the round adds the next item, so it is true after the round. A statement that holds at the start and survives every round holds at the end (induction, Axiom 26). So when the loop stops, the total is the sum of the whole row. The same argument works for the count ("after round k, evens is how many of the first k items are even") and for the best ("after round k, best is the biggest of the first k items"). In symbols: best<sub>k</sub> = max(best<sub>k−1</sub>, a<sub>k</sub>), with best<sub>1</sub> = a<sub>1</sub>.
:::

**The starting value is the one that changes nothing.** Pick the start for each accumulator by asking: *which value can sit in the box before the first item without spoiling the answer?* For a sum it is 0, because x + 0 = x. For a product it is 1, because x × 1 = x. For a best-so-far there is no such number inside the world of numbers, which is why the best starts with the *first item* and not with some guess.

In symbols: x + 0 = x, and x × 1 = x, and max(x, x) = x.

::: breaks
**A best that starts at 0.** Writing `best = 0` looks harmless, since every number in the row is bigger than 0 — until the row holds only negative numbers. Then nothing ever beats the 0, and the "best" printed is a number that is not in the row at all. The product has the matching slip: a product that starts at 0 stays 0 for ever.
:::

```java ex=b01b
static int bestSlip(int[] row) {
    int best = 0;                                // slip: 0 is not an item of the row
    for (int item : row) {
        if (item > best) {
            best = item;
        }
    }
    return best;
}

static int bestRight(int[] row) {
    int best = row[0];                           // right: the first item
    for (int item : row) {
        if (item > best) {
            best = item;
        }
    }
    return best;
}

static int productSlip(int[] row) {
    int product = 0;                             // slip: 0 times anything is 0
    for (int item : row) {
        product = product * item;
    }
    return product;
}

public static void main(String[] args) {
    int[] negatives = {-5, -2, -9};
    System.out.print("row -5 -2 -9: best slip " + bestSlip(negatives));
    System.out.println(", right " + bestRight(negatives));
    int[] small = {2, 3, 4};
    System.out.print("row 2 3 4: product slip " + productSlip(small));
    System.out.println(", right 24");
}
```
```python ex=b01b
def best_slip(row):
    best = 0                                     # slip: 0 is not an item of the row
    for item in row:
        if item > best:
            best = item
    return best

def best_right(row):
    best = row[0]                                # right: the first item
    for item in row:
        if item > best:
            best = item
    return best

def product_slip(row):
    product = 0                                  # slip: 0 times anything is 0
    for item in row:
        product = product * item
    return product

negatives = [-5, -2, -9]
print("row -5 -2 -9: best slip", best_slip(negatives), end="")
print(", right", best_right(negatives))
small = [2, 3, 4]
print("row 2 3 4: product slip", product_slip(small), end="")
print(", right 24")
```

::: fact
**The pocket has a fixed size.** An accumulator is a whole-number box with a fixed width (Axiom 10). The numbers 1 to 100,000 add up to 5,000,050,000. That does not fit in a Java `int` (the biggest is 2,147,483,647), so an `int` accumulator wraps round and ends with a wrong number, while a `long` keeps the right one. Python never wraps.
:::

```java ex=b01c
int total = 0;                                   // slip: an int box
long bigTotal = 0;                               // a long box
for (int n = 1; n <= 100000; n++) {
    total = total + n;
    bigTotal = bigTotal + n;
}
System.out.println("int:  " + total);
System.out.println("long: " + bigTotal);
```
```python ex=b01c diff
total = 0                                        # no fixed width in Python
for n in range(1, 100001):
    total = total + n
print("python:", total)
```

**What it costs.** One pass over the row, with a fixed number of steps in each round: n rounds in all. Doubling the row doubles the work (Axiom 27). In symbols: T(n) = c × n, where c is the number of steps in one round.

::: keep
**Keep:** the shape. A box before the loop, one line inside the loop that updates it, and the answer after the loop. **Derive:** the starting value (the one that changes nothing: 0 for a sum or a count, 1 for a product, the first item for a best), and the reason the answer is right (say what is true after every round). **Watch:** the width of the box (Axiom 10).
:::

::: later
**You have met this block already.** Problem 6 collected a list of words round by round, Problem 11 counted fives, and Problem 13 added up digits. **Block 5** uses it to add digits, **Problem 16** (next edition) counts bits with it, and **Problem 19** (next edition) multiplies as it goes. Whenever a problem says "how many", "how much in total" or "the best", look for an accumulator.
:::

```java ex=b01z hidden
static int bestRight(int[] row) {
    int best = row[0];
    for (int item : row) {
        if (item > best) {
            best = item;
        }
    }
    return best;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 0; n <= 1000; n++) {            // total of 1..n against n(n+1)/2
        int total = 0;
        for (int k = 1; k <= n; k++) {
            total = total + k;
        }
        ok = ok && total == n * (n + 1) / 2;
    }
    long seed = 12345;
    for (int trial = 0; trial < 300; trial++) {  // best against a second way of finding it
        int len = 1 + (int) (seed % 9);
        int[] row = new int[len];
        for (int i = 0; i < len; i++) {
            seed = (seed * 1103515245L + 12345L) % 2147483648L;
            row[i] = (int) (seed % 201) - 100;
        }
        int[] sorted = row.clone();
        java.util.Arrays.sort(sorted);
        ok = ok && bestRight(row) == sorted[len - 1];
    }
    long big = 0;
    int wrapped = 0;
    for (int n = 1; n <= 100000; n++) {
        big = big + n;
        wrapped = wrapped + n;
    }
    ok = ok && big == 5000050000L && wrapped == 705082704;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b01z hidden
def best_right(row):
    best = row[0]
    for item in row:
        if item > best:
            best = item
    return best

ok = True
for n in range(0, 1001):                         # total of 1..n against n(n+1)/2
    total = 0
    for k in range(1, n + 1):
        total = total + k
    ok = ok and total == n * (n + 1) // 2
seed = 12345
for trial in range(300):                         # best against a second way of finding it
    length = 1 + seed % 9
    row = []
    for i in range(length):
        seed = (seed * 1103515245 + 12345) % 2147483648
        row.append(seed % 201 - 100)
    ok = ok and best_right(row) == sorted(row)[-1]
big = 0
for n in range(1, 100001):
    big = big + n
wrapped = (big + 2147483648) % 4294967296 - 2147483648   # what a 32-bit box would hold
ok = ok and big == 5000050000 and wrapped == 705082704
print("OK" if ok else "FAILED")
```

::: answer
**(b), 0.** The number 0 is not an item of the row, and nothing in the row beats it, so it is never replaced. The loop reports a number that was never there. The best start is the first item of the row, and then the answer is −2. The same slip hits a running product: started at 0, the product of 2, 3 and 4 stays 0, and it needs a start of 1 to reach 24. The program on this card prints `row -5 -2 -9: best slip 0, right -2` and `row 2 3 4: product slip 0, right 24`.

In symbols: the start must leave the first round unchanged. A total starts at 0, because 0 + x = x. A product starts at 1, because 1 × x = x. A best starts at the first item.
:::

@@block 2 evenodd "Even or odd" I-L0026 "Every whole number is one of two kinds, and the remainder by two says which." needs=ax:divide,ax:basetwo,ax:bitwise

::: guess title="True or false?"
In Java, `n % 2 == 1` looks like a fair test for "n is odd". True or false: it gives the right answer for every whole number from −10 to 10. Write T or F: <span class="blank">&nbsp;</span>
:::

**What it is.** Put n dots into boxes of two. Either every dot has a partner and nothing is left over, or exactly one dot is left over. The remainder can be 0 or 1 and nothing else, because a remainder is always smaller than the box size (Axiom 7). A number that leaves 0 is **even**. A number that leaves 1 is **odd**.

@@fig divide 7 2 | Seven dots in boxes of two: three full boxes and one dot left over, so 7 is odd. Eight dots would leave none, so 8 is even.

In symbols: n = 2q + r, with r = 0 or r = 1. Even: n = 2q. Odd: n = 2q + 1.

**The code.** There are two ways to ask the question. The first uses the remainder: `n % 2`. The second looks at the last digit of the number in base two. In base two every place except the last is worth an even number (2, 4, 8, …), so the last digit alone decides whether the number is odd (Axiom 9). The operation `n & 1` keeps that last digit and clears the rest (Axiom 18).

In symbols: n = … + 4b<sub>2</sub> + 2b<sub>1</sub> + b<sub>0</sub> = 2 × (… + 2b<sub>2</sub> + b<sub>1</sub>) + b<sub>0</sub>, so the remainder by 2 is b<sub>0</sub>, the last bit.

```java ex=b02a diff
//@borrow iseven

static boolean isOdd(int n) {
    return n % 2 != 0;                          // "not 0" also works when n is negative
}

static boolean lastBitIsOne(int n) {
    return (n & 1) == 1;                        // the place worth 1 holds a 1
}

//@borrow yesno

public static void main(String[] args) {
    System.out.println("    n  n % 2  n & 1  even  odd  last bit is 1");
    int[] tests = {6, 7, 0, -3, -4};
    for (int n : tests) {
        String e = yesNo(isEven(n));
        String o = yesNo(isOdd(n));
        String b = yesNo(lastBitIsOne(n));
        System.out.print(String.format("%5d %6d %6d", n, n % 2, n & 1));
        System.out.println(String.format("  %-5s %-4s %s", e, o, b));
    }
}
```
```python ex=b02a diff
#@borrow iseven

def is_odd(n):
    return n % 2 != 0                           # "not 0" also works when n is negative

def last_bit_is_one(n):
    return (n & 1) == 1                         # the place worth 1 holds a 1

#@borrow yesno

print("    n  n % 2  n & 1  even  odd  last bit is 1")
for n in [6, 7, 0, -3, -4]:
    e = yes_no(is_even(n))
    o = yes_no(is_odd(n))
    b = yes_no(last_bit_is_one(n))
    print(f"{n:5d} {n % 2:6d} {n & 1:6d}", end="")
    print(f"  {e:<5} {o:<4} {b}")
```

**Watch it run.** The three tests give the same verdict in every row: 6 and 0 and −4 are even, and 7 and −3 are odd. Zero is even: it leaves nothing over. Only one cell differs between the languages. In the row for −3 the column `n % 2` says −1 in Java and 1 in Python. That is the negative-remainder difference of Axiom 7. It does not change the verdict, because the tests ask "is it 0 or not 0" and never "is it 1".

::: breaks
**Testing for odd with `== 1`.** `n % 2 == 1` looks like the mirror of `n % 2 == 0`. In Java it is wrong for every negative odd number, because the remainder of −3 is −1, and −1 is not 1. The Python version is right, which makes the slip easy to miss if you test in Python first. The safe test is "not 0", or the last bit.
:::

```java ex=b02b diff
static boolean oddSlip(int n) {
    return n % 2 == 1;                          // slip: in Java -3 % 2 is -1, not 1
}

public static void main(String[] args) {
    System.out.print("oddSlip is wrong for:");
    int wrong = 0;
    for (int n = -10; n <= 10; n++) {
        boolean truth = (n & 1) == 1;
        if (oddSlip(n) != truth) {
            System.out.print(" " + n);
            wrong = wrong + 1;
        }
    }
    System.out.println();
    System.out.println(wrong + " of 21 numbers");
}
```
```python ex=b02b diff
def odd_slip(n):
    return n % 2 == 1                           # in Python -3 % 2 is 1, so this is fine

print("oddSlip is wrong for:", end="")
wrong = 0
for n in range(-10, 11):
    truth = (n & 1) == 1
    if odd_slip(n) != truth:
        print(" " + str(n), end="")
        wrong = wrong + 1
print()
print(str(wrong) + " of 21 numbers")
```

::: logic
**Why the two kinds behave so neatly.** Write an even number as 2p and an odd number as 2p + 1, and use the distributive law (Axiom 5) to see what a sum or a product turns into.

| first | second | sum | product |
|---|---|---|---|
| even | even | even | even |
| even | odd | odd | even |
| odd | odd | even | odd |

In symbols: (2p + 1) + (2q + 1) = 2(p + q + 1), which is even. And (2p + 1) × (2q + 1) = 4pq + 2p + 2q + 1 = 2(2pq + p + q) + 1, which is odd. A product is odd only when *both* factors are odd. That is why a single even factor in a product makes the whole product even, and why even numbers are the ones that can be halved with nothing left over.
:::

::: fact
**Why `n & 1` is safe for negative numbers too.** A Java `int` stores a negative number on the clock of Axiom 10, so −3 is the pattern 11111101 in the low eight places, and its last bit is 1: odd. −4 ends in 00: even. Python behaves as if its numbers had endless 1s to the left of every negative number, so the last bit comes out the same:
:::

```java ex=b02c
System.out.println("-3 in the low 8 bits: " + Integer.toBinaryString(-3 & 255));
System.out.println("-4 in the low 8 bits: " + Integer.toBinaryString(-4 & 255));
System.out.println("-3 & 1 = " + (-3 & 1) + ",  -4 & 1 = " + (-4 & 1));
```
```python ex=b02c
print("-3 in the low 8 bits:", format(-3 & 255, "b"))
print("-4 in the low 8 bits:", format(-4 & 255, "b"))
print("-3 & 1 =", -3 & 1, end="")
print(",  -4 & 1 =", -4 & 1)
```

**What it costs.** One remainder, or one AND: one step whatever the number is (Axiom 27). In symbols: T(n) = 1.

::: keep
**Keep:** "even" is `n % 2 == 0`, and "odd" is `n % 2 != 0` (not `== 1`). **Derive:** the rules for sums and products from n = 2p or 2p + 1, and the bit view from base two. **Watch:** the sign of the remainder when n is negative (Axiom 7).
:::

::: later
**Block 3** widens the question from "divides by 2" to "divides by d". **Problem 19** (next edition) asks "is this bit of the exponent a 1?", which is exactly this block.
:::

```java ex=b02z hidden
//@borrow iseven

public static void main(String[] args) {
    boolean ok = true;
    for (int n = -1000; n <= 1000; n++) {
        boolean byHalf = (n / 2) * 2 == n;       // even numbers halve exactly
        boolean byBit = (n & 1) == 0;
        ok = ok && isEven(n) == byBit && byBit == byHalf && (n % 2 != 0) == ((n & 1) == 1);
    }
    for (int a = -30; a <= 30; a++) {
        for (int b = -30; b <= 30; b++) {
            ok = ok && isEven(a + b) == (isEven(a) == isEven(b));
            ok = ok && isEven(a * b) == (isEven(a) || isEven(b));
        }
    }
    ok = ok && (-3 % 2 == -1) && ((-3 & 1) == 1) && ((-3 & 255) == 253);
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b02z hidden
#@borrow iseven

ok = True
for n in range(-1000, 1001):
    by_half = (n // 2) * 2 == n                  # even numbers halve exactly
    by_bit = (n & 1) == 0
    ok = ok and is_even(n) == by_bit and by_bit == by_half and (n % 2 != 0) == ((n & 1) == 1)
for a in range(-30, 31):
    for b in range(-30, 31):
        ok = ok and is_even(a + b) == (is_even(a) == is_even(b))
        ok = ok and is_even(a * b) == (is_even(a) or is_even(b))
ok = ok and (-3 % 2 == 1) and ((-3 & 1) == 1) and ((-3 & 255) == 253)
print("OK" if ok else "FAILED")
```

::: answer
**False.** For a negative odd number, Java's remainder is negative: `-3 % 2` is −1 and not 1 (Axiom 7), so the test says no. The Java program on this card prints `oddSlip is wrong for: -9 -7 -5 -3 -1` and then `5 of 21 numbers`. Python's remainder is never negative here, so its version is right for all 21 numbers. The tests `n % 2 != 0` and `(n & 1) == 1` are right for every number in both languages.

In symbols: in Java −3 = (−1) × 2 + (−1), so −3 % 2 = −1, and −1 is not 1.
:::

@@block 3 divisible "Divisibility" I-L0040 "A number is a multiple of d exactly when dividing by d leaves nothing over." needs=ax:divide,ax:compare,bl:evenodd

::: guess title="Both 4 and 6"
What is the smallest number above 0 that both 4 and 6 divide exactly?<br>
(a) 12<br>
(b) 24<br>
(c) 10<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** We say *d divides n*, or *n is a multiple of d*, when n fills whole boxes of size d and nothing is left over. Block 2 was the case d = 2. For any box size d the test is the same: look at the remainder and ask whether it is 0.

@@fig divide 15 5 | Fifteen dots in boxes of five: three full boxes and nothing left over, so 15 is a multiple of 5. Seventeen dots would leave two.

In symbols: n is a multiple of d exactly when n mod d = 0, which means n = d × q for some whole number q.

**The code.** Block 2's `isEven` is copied in below, with its origin written in the first comment line, to show that it is the same test with d = 2. Then comes the general test. The first line of `isMultiple` refuses to divide by 0 (Axiom 7): no number counts as a multiple of 0 here.

```java ex=b03a
//@borrow iseven
//@borrow ismultiple

static void multiplesOf(int d, int limit) {
    int tests = 0;
    int found = 0;
    System.out.print("multiples of " + d + " up to " + limit + ":");
    for (int n = 1; n <= limit; n++) {
        tests = tests + 1;                      // one remainder for every n
        if (isMultiple(n, d)) {
            System.out.print(" " + n);
            found = found + 1;
        }
    }
    System.out.println();
    System.out.println(found + " found, " + tests + " remainders worked out");
    int steps = 0;
    for (int m = d; m <= limit; m = m + d) {    // stepping by d lands on the multiples
        steps = steps + 1;
    }
    System.out.println("stepping by " + d + " instead: " + steps + " additions");
}

public static void main(String[] args) {
    multiplesOf(6, 40);
    int agree = 0;
    for (int n = 1; n <= 40; n++) {
        if (isEven(n) == isMultiple(n, 2)) {
            agree = agree + 1;
        }
    }
    System.out.print("isEven and isMultiple(n, 2) agree");
    System.out.println(" for " + agree + " of 40 numbers");
}
```
```python ex=b03a
#@borrow iseven
#@borrow ismultiple

def multiples_of(d, limit):
    tests = 0
    found = 0
    print("multiples of " + str(d) + " up to " + str(limit) + ":", end="")
    for n in range(1, limit + 1):
        tests = tests + 1                       # one remainder for every n
        if is_multiple(n, d):
            print(" " + str(n), end="")
            found = found + 1
    print()
    print(str(found) + " found, " + str(tests) + " remainders worked out")
    steps = 0
    for m in range(d, limit + 1, d):            # stepping by d lands on the multiples
        steps = steps + 1
    print("stepping by " + str(d) + " instead: " + str(steps) + " additions")

multiples_of(6, 40)
agree = 0
for n in range(1, 41):
    if is_even(n) == is_multiple(n, 2):
        agree = agree + 1
print("isEven and isMultiple(n, 2) agree for " + str(agree) + " of 40 numbers")
```

::: newpy
`range(d, limit + 1, d)` counts from `d` up to `limit`, in steps of `d`: here 6, 12, 18, … The third number is the step. Java's twin is the loop head `for (int m = d; m <= limit; m = m + d)`.
:::

**Watch it run.** The first line lists the multiples of 6 up to 40. There are six, and finding them by testing every number took 40 remainders. Stepping by 6 lands on the same six numbers with only 6 additions. Both are fine for 40 numbers; for a limit of a billion the difference is the whole running time. The last line shows that `isEven` is `isMultiple` with d = 2.

Now the edges. Zero is a multiple of every number, since 0 = d × 0. A negative number can be a multiple, and the verdict is the same in both languages even though the *sign* of the remainder is not, because the test only asks whether the remainder is 0:

```java ex=b03b
//@borrow yesno
//@borrow ismultiple

public static void main(String[] args) {
    System.out.println("0 is a multiple of 7:  " + yesNo(isMultiple(0, 7)));
    System.out.println("-6 is a multiple of 3: " + yesNo(isMultiple(-6, 3)));
    System.out.println("-7 is a multiple of 3: " + yesNo(isMultiple(-7, 3)));
    System.out.println("5 is a multiple of 0:  " + yesNo(isMultiple(5, 0)));
}
```
```python ex=b03b
#@borrow yesno
#@borrow ismultiple

print("0 is a multiple of 7: ", yes_no(is_multiple(0, 7)))
print("-6 is a multiple of 3:", yes_no(is_multiple(-6, 3)))
print("-7 is a multiple of 3:", yes_no(is_multiple(-7, 3)))
print("5 is a multiple of 0: ", yes_no(is_multiple(5, 0)))
```

::: logic
**Derive it: divisibility survives sums and differences.** If d divides a and d divides b, then d divides a + b and a − b. Write a = d × p and b = d × q. By the distributive law (Axiom 5), a + b = d × p + d × q = d × (p + q), so a + b is d times a whole number. The same works for a − b. In symbols: d divides a and d divides b ⇒ d divides a + b and a − b, and also a − k × b for any whole number k. The last form is the engine of Euclid's method, below.
:::

::: breaks
**Testing for two divisors with their product.** "Divisible by 3 and by 5" can be tested as "divisible by 15", and that is why FizzBuzz in Problem 6 landed on 15, 30, 45 and so on. The shortcut works only because 3 and 5 share no factor. "Divisible by 4 and by 6" is **not** "divisible by 24": 12 is divisible by both and not by 24. The right partner is the *least common multiple*, 12.
:::

```java ex=b03c
//@borrow ismultiple

public static void main(String[] args) {
    int rightCount = 0;
    int slipCount = 0;
    System.out.print("both 4 and 6 (right):");
    for (int n = 1; n <= 100; n++) {
        if (isMultiple(n, 4) && isMultiple(n, 6)) {
            System.out.print(" " + n);
            rightCount = rightCount + 1;
        }
        if (isMultiple(n, 24)) {
            slipCount = slipCount + 1;
        }
    }
    System.out.println();
    System.out.print(rightCount + " numbers are multiples of both; ");
    System.out.println("the 24 test finds " + slipCount);
}
```
```python ex=b03c
#@borrow ismultiple

right_count = 0
slip_count = 0
print("both 4 and 6 (right):", end="")
for n in range(1, 101):
    if is_multiple(n, 4) and is_multiple(n, 6):
        print(" " + str(n), end="")
        right_count = right_count + 1
    if is_multiple(n, 24):
        slip_count = slip_count + 1
print()
print(str(right_count) + " numbers are multiples of both; ", end="")
print("the 24 test finds " + str(slip_count))
```

::: answer
**(a), 12.** 12 = 3 × 4 = 2 × 6. Multiplying the two, 4 × 6 = 24, does give a number that both divide, but not the smallest one, because 4 and 6 share a factor of 2. The program on this card lists the numbers up to 100 that both divide: 12, 24, 36, 48, 60, 72, 84 and 96, eight in all. A test for multiples of 24 finds only 4 of them.

In symbols: a number is a multiple of both 4 and 6 exactly when it is a multiple of 12, not of 4 × 6 = 24.
:::

@@block 4 howmany "How many fit, and round up" I-W0012 "Two questions about boxes: how many full ones, and how many do I need." needs=ax:divide,ax:add,ax:subtract,ax:compare,bl:divisible

::: guess title="One box too many?"
You have a things and boxes that hold b each. A programmer works out the boxes needed as `(a + b) // b`, which adds b and then chops. For 15 things in boxes of 5, what does it say?<br>
(a) 3<br>
(b) 4<br>
(c) 5<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** You have a things and boxes that each hold b. Two different questions hide here, and people mix them up.

- *How many full boxes can I make?* That is the quotient of Axiom 7: divide, and chop.
- *How many boxes do I need to hold everything?* That is the quotient **rounded up**: if anything is left over, it needs a box of its own.

@@fig divide 17 5 | Seventeen dots, boxes of five. Three boxes are full, so 3 fit. Two dots are left over and need a fourth box, so 4 are needed.

In symbols: a = q × b + r with 0 ≤ r < b. Full boxes: q. Boxes needed: q when r = 0, and q + 1 when r > 0. The two answers differ exactly when something is left over, which is Block 3's question: is a a multiple of b?

**The trick for rounding up.** Add one *less than the box size* to a, then divide and chop: (a + b − 1) ÷ b. Here is why it works. Write a = q × b + r. Then a + b − 1 = q × b + (r + b − 1). If r = 0, the part in brackets is b − 1, which is smaller than b, so the chop gives q. If r is at least 1, the part in brackets is at least b and still smaller than 2b, so the chop gives q + 1. Adding b − 1 pushes any leftover over the line and a leftover of nothing stays under it.

In symbols: for 0 ≤ r < b, floor((q × b + r + b − 1) ÷ b) = q + floor((r + b − 1) ÷ b), and floor((r + b − 1) ÷ b) is 0 when r = 0 and 1 when 1 ≤ r ≤ b − 1.

**The code.** Two small functions and a table. The column `a + 4` shows the trick at work for b = 5: the number that gets divided.

```java ex=b04a
static int fullBoxes(int a, int b) {
    return a / b;                               // the quotient, chopped down
}

static int boxesNeeded(int a, int b) {
    return (a + b - 1) / b;                     // add b - 1, then chop
}

public static void main(String[] args) {
    System.out.println("  a  b  left  full  a+b-1  needed");
    int[] things = {17, 15, 1, 0, 20, 21};
    for (int a : things) {
        int b = 5;
        int left = a % b;
        System.out.print(String.format("%3d %2d %5d %5d", a, b, left, fullBoxes(a, b)));
        System.out.println(String.format(" %6d %7d", a + b - 1, boxesNeeded(a, b)));
    }
}
```
```python ex=b04a
def full_boxes(a, b):
    return a // b                               # the quotient, chopped down

def boxes_needed(a, b):
    return (a + b - 1) // b                     # add b - 1, then chop

print("  a  b  left  full  a+b-1  needed")
for a in [17, 15, 1, 0, 20, 21]:
    b = 5
    print(f"{a:3d} {b:2d} {a % b:5d} {full_boxes(a, b):5d}", end="")
    print(f" {a + b - 1:6d} {boxes_needed(a, b):7d}")
```

**Watch it run.** Take 17: two are left over, so 3 boxes are full and a 4th is needed; 17 + 4 = 21, and 21 ÷ 5 chops to 4. Take 15: nothing is left over, so 3 full boxes are enough, and 15 + 4 = 19 chops to 3, not 4. Take 1: it is less than one box, so 0 are full but 1 is needed. Take 0: nothing to hold, so 0 and 0. Take 21: one is left over, so 4 full and 5 needed. The two columns agree on every row where `left` is 0 and differ by one on every other row.

::: breaks
**Two slips, one of them quiet.** The first slip forgets the "minus 1" and writes `(a + b) / b`. It is right whenever something is left over and one too many whenever a is an exact multiple of b: 15 things would need 4 boxes. The second slip is the trick itself near the top of the number line: `a + b - 1` is a sum, and a sum can leave the box of Axiom 10.
:::

```java ex=b04b diff
static int neededNoMinus(int a, int b) {
    return (a + b) / b;                         // slip 1: forgot the minus 1
}

static int neededTrick(int a, int b) {
    return (a + b - 1) / b;                     // the trick: can overflow
}

static int neededSafe(int a, int b) {
    int q = a / b;
    if (a % b != 0) {                           // something left over: one more box
        q = q + 1;
    }
    return q;
}

public static void main(String[] args) {
    System.out.print("15 things, boxes of 5: slip 1 says " + neededNoMinus(15, 5));
    System.out.println(", right is " + neededSafe(15, 5));
    int big = 2147483647;
    System.out.print("2147483647 things, boxes of 2: ");
    System.out.print("trick says " + neededTrick(big, 2));
    System.out.println(", safe says " + neededSafe(big, 2));
}
```
```python ex=b04b diff
def needed_no_minus(a, b):
    return (a + b) // b                         # slip 1: forgot the minus 1

def needed_trick(a, b):
    return (a + b - 1) // b                     # the trick: Python cannot overflow

def needed_safe(a, b):
    q = a // b
    if a % b != 0:                              # something left over: one more box
        q = q + 1
    return q

print("15 things, boxes of 5: slip 1 says", needed_no_minus(15, 5), end="")
print(", right is", needed_safe(15, 5))
big = 2147483647
print("2147483647 things, boxes of 2: trick says", needed_trick(big, 2), end="")
print(", safe says", needed_safe(big, 2))
```

In Java the sum 2,147,483,647 + 2 − 1 is 2,147,483,648, one more than the biggest `int`, so it wraps round to −2,147,483,648, and the division then gives a negative count of boxes. The safe version never adds anything big: it divides first and then looks at the remainder (Block 3's question). Use the trick when the numbers are known to be small, and the safe version when they might reach the top of the box.

::: fact
**Python can round up by negating twice.** Python's `//` chops *down*, towards minus infinity, so `-(-a // b)` is a rounding *up*: −17 // 5 is −4, and negating gives 4. Java's `/` chops towards *zero*, so the same line gives the wrong answer there, but Java's `Math.floorDiv` rounds down like Python:
:::

```java ex=b04c diff
System.out.println(-(-17 / 5));                 // Java chops toward zero: -3, negated 3
System.out.println(-Math.floorDiv(-17, 5));     // floorDiv chops down: -4, negated 4
```
```python ex=b04c diff
print(-(-17 // 5))                              # // chops down: -4, negated 4
```

**What it costs.** One addition and one division, or one division and one remainder: a fixed number of steps whatever a and b are (Axiom 27). In symbols: T(a, b) = 2.

::: keep
**Keep:** full boxes are `a / b`; boxes needed are `(a + b - 1) / b`. **Derive:** why the "minus 1" (any leftover must reach the next multiple of b, and no leftover must not). **Watch:** a and b must be non-negative and b above 0, and the sum `a + b - 1` can overflow near the top of an `int`.
:::

::: later
**Problem 8** (*Maximum Containers on a Ship*) used the first question, the quotient, and the tighter of two such limits. **Problem 9** (*Account Balance After Rounded Purchase*) is a close cousin: "add half a ten, then chop" is "add b − 1, then chop" with a different number added. Whenever a problem says "fewest trips", "how many pages" or "how many buckets", it is asking the second question.
:::

```java ex=b04z hidden
static int boxesNeeded(int a, int b) {
    return (a + b - 1) / b;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = 0; a <= 300; a++) {
        for (int b = 1; b <= 40; b++) {
            int count = 0;                       // reference: fill boxes one by one
            int left = a;
            while (left > 0) {
                left = left - b;
                count = count + 1;
            }
            ok = ok && boxesNeeded(a, b) == count;
            ok = ok && (a / b) * b + a % b == a;
        }
    }
    ok = ok && boxesNeeded(2147483647, 2) < 0 && (2147483647 + 2 - 1) == -2147483648;
    ok = ok && -(-17 / 5) == 3 && -Math.floorDiv(-17, 5) == 4;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b04z hidden
def boxes_needed(a, b):
    return (a + b - 1) // b

ok = True
for a in range(0, 301):
    for b in range(1, 41):
        count = 0                                # reference: fill boxes one by one
        left = a
        while left > 0:
            left = left - b
            count = count + 1
        ok = ok and boxes_needed(a, b) == count
        ok = ok and (a // b) * b + a % b == a
ok = ok and boxes_needed(2147483647, 2) == 1073741824
ok = ok and -(-17 // 5) == 4
print("OK" if ok else "FAILED")
```

::: answer
**(b), 4, which is one box too many.** 15 things fill exactly 3 boxes of 5. The right recipe adds b − 1 and then chops: that gives 3 for 15 things, and 4 for 17. The program on this card prints `15 things, boxes of 5: slip 1 says 4, right is 3`.

In symbols: needed = (a + b − 1) // b = (15 + 4) // 5 = 19 // 5 = 3, while (a + b) // b = 20 // 5 = 4.
:::

@@block 5 digits "Digit extraction" I-L0027 "Peel a number into its digits from the right, one remainder at a time." needs=ax:positional,ax:divide,ax:repeat,bl:accumulator

::: guess title="Zero digits?"
A digit counter divides by 10 again and again and counts the rounds, in a loop that runs `while n > 0`. How many digits does it report for the number 0, which is written with one digit?<br>
(a) 1<br>
(b) 0<br>
(c) an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** The last digit of a number is the remainder you get when you divide by the base. What is left when you throw that digit away is the quotient. Do the same to the quotient to get the next digit, and go on until nothing is left. Problem 13 did exactly this in any base. Here it is in base ten, with a name.

@@fig places 10 4 2 0 7 | The number 4207. Dividing by 10 gives 420 and a remainder of 7: the 7 is the last digit and 420 is the number without it.

In symbols: n = 10 × q + r, where r = n mod 10 is the last digit and q = n ÷ 10 is the number without its last digit. For 4207: 4207 = 10 × 420 + 7. The same two lines work in any base b: replace 10 by b.

**The code.** The loop takes the digits off from the right and, on the way, counts them and adds them up. Both are accumulators (Block 1): `count` starts at 0 and gets 1 for every digit, `sum` starts at 0 and gets every digit. The first function writes down each round so that you can watch the number shrink.

```java ex=b05a
static void peel(int n) {
    System.out.println("   n  digit  left");
    while (n > 0) {
        int digit = n % 10;                     // the last digit
        n = n / 10;                             // everything else
        System.out.println(String.format("%4d  %5d  %4d", n * 10 + digit, digit, n));
    }
}

static int digitCount(int n) {
    if (n == 0) {
        return 1;                               // zero is written with one digit
    }
    int count = 0;
    while (n > 0) {
        count = count + 1;
        n = n / 10;
    }
    return count;
}

static int digitSum(int n) {
    int sum = 0;
    while (n > 0) {
        sum = sum + n % 10;
        n = n / 10;
    }
    return sum;
}

public static void main(String[] args) {
    peel(4207);
    int[] tests = {4207, 9, 0, 1000000, 2147483647};
    for (int n : tests) {
        System.out.print(String.format("%11d: %2d digits", n, digitCount(n)));
        System.out.println(", digit sum " + digitSum(n));
    }
}
```
```python ex=b05a
def peel(n):
    print("   n  digit  left")
    while n > 0:
        digit = n % 10                          # the last digit
        n = n // 10                             # everything else
        print(f"{n * 10 + digit:4d}  {digit:5d}  {n:4d}")

def digit_count(n):
    if n == 0:
        return 1                                # zero is written with one digit
    count = 0
    while n > 0:
        count = count + 1
        n = n // 10
    return count

def digit_sum(n):
    total = 0
    while n > 0:
        total = total + n % 10
        n = n // 10
    return total

peel(4207)
for n in [4207, 9, 0, 1000000, 2147483647]:
    print(f"{n:11d}: {digit_count(n):2d} digits", end="")
    print(", digit sum", digit_sum(n))
```

**Watch it run.** The first table is the number being eaten from the right: 4207 gives the digit 7 and leaves 420; 420 gives 0 and leaves 42; 42 gives 2 and leaves 4; 4 gives 4 and leaves 0, and the loop stops. The digits came out as 7, 0, 2, 4: **backwards**. The second table counts and adds them for five numbers. The count of 2,147,483,647 is 10, and its digits add to 46.

::: logic
**Derive it: why the remainder is the last digit.** By Axiom 8, n = d<sub>m</sub> × 10<sup>m−1</sup> + … + d<sub>1</sub> × 10 + d<sub>0</sub>, each digit d being from 0 to 9. Every term except d<sub>0</sub> has 10 as a factor, so n = 10 × (d<sub>m</sub> × 10<sup>m−2</sup> + … + d<sub>1</sub>) + d<sub>0</sub> with 0 ≤ d<sub>0</sub> ≤ 9. That has the shape of Axiom 7, and a division with remainder has only one answer, so the remainder is d<sub>0</sub> and the quotient is the number made of the other digits. In symbols: n mod 10 = d<sub>0</sub>, and n ÷ 10 has the digits d<sub>m</sub> … d<sub>1</sub>. The loop therefore runs once per digit, and the number of digits is about log<sub>10</sub> n + 1 (maths shelf card M2).
:::

**Reading the digits in the right order.** The digits arrive from the right. To get them left to right, put each new digit *in front of* the text built so far, as the next example does for 4207.

```java ex=b05b
int n = 4207;
String text = "";                               // a text that starts empty
while (n > 0) {
    text = (n % 10) + text;                     // the new digit goes in front
    n = n / 10;
    System.out.println("text is now " + text);
}
```
```python ex=b05b
n = 4207
text = ""                                       # a text that starts empty
while n > 0:
    text = str(n % 10) + text                   # the new digit goes in front
    n = n // 10
    print("text is now " + text)
```

::: breaks
**Zero and negative numbers.** The loop `while (n > 0)` never runs for 0, so a count of its digits comes out as 0, although the number 0 is written with one digit. It never runs for a negative number either, so −305 has no digits at all. The usual repair for a negative number is to work with its absolute value. In Java that repair has one more trap: the smallest `int` has no positive twin (Axiom 10), so `Math.abs` of it is still negative.
:::

```java ex=b05c diff
static int digitCountSlip(int n) {
    int count = 0;
    while (n > 0) {                             // slip: never runs for 0 or below
        count = count + 1;
        n = n / 10;
    }
    return count;
}

public static void main(String[] args) {
    System.out.print("digitCountSlip(0)    = " + digitCountSlip(0));
    System.out.println("   (should be 1)");
    System.out.print("digitCountSlip(-305) = " + digitCountSlip(-305));
    System.out.println("   (should be 3)");
    System.out.println("Math.abs(-305)       = " + Math.abs(-305));
    System.out.println("Math.abs(-2147483648) = " + Math.abs(Integer.MIN_VALUE));
}
```
```python ex=b05c diff
def digit_count_slip(n):
    count = 0
    while n > 0:                                # slip: never runs for 0 or below
        count = count + 1
        n = n // 10
    return count

print("digitCountSlip(0)    =", digit_count_slip(0), "  (should be 1)")
print("digitCountSlip(-305) =", digit_count_slip(-305), "  (should be 3)")
print("abs(-305)            =", abs(-305))
print("abs(-2147483648)     =", abs(-2147483648))
```

**What it costs.** One round for each digit of n, and a fixed number of steps in a round. For n up to 2,147,483,647 that is at most 10 rounds. In symbols: T(n) = c × (log<sub>10</sub> n + 1).

::: keep
**Keep:** `n % 10` reads the last digit and `n / 10` drops it, in a loop that runs while n is above 0. **Derive:** why that is so (Axiom 8 and Axiom 7), the base (replace 10 by b), and the fact that the digits arrive backwards. **Watch:** the number 0, negative numbers, and the smallest `int`.
:::

::: later
**Problem 13** was this block in any base. **Block 6** runs it backwards: it *builds* a number from digits. **Problem 17** (*Reverse Integer*, next edition) uses both at once, taking digits off one end and putting them on the other.
:::

```java ex=b05z hidden
static int digitCount(int n) {
    if (n == 0) {
        return 1;
    }
    int count = 0;
    while (n > 0) {
        count = count + 1;
        n = n / 10;
    }
    return count;
}

static int digitSum(int n) {
    int sum = 0;
    while (n > 0) {
        sum = sum + n % 10;
        n = n / 10;
    }
    return sum;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 0; n <= 200000; n++) {
        String text = String.valueOf(n);          // reference: the library's digits
        int expected = 0;
        for (int i = 0; i < text.length(); i++) {
            expected = expected + (text.charAt(i) - '0');
        }
        ok = ok && digitCount(n) == text.length() && digitSum(n) == expected;
    }
    ok = ok && digitCount(2147483647) == 10 && digitSum(2147483647) == 46;
    ok = ok && Math.abs(Integer.MIN_VALUE) == Integer.MIN_VALUE;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b05z hidden
def digit_count(n):
    if n == 0:
        return 1
    count = 0
    while n > 0:
        count = count + 1
        n = n // 10
    return count

def digit_sum(n):
    total = 0
    while n > 0:
        total = total + n % 10
        n = n // 10
    return total

ok = True
for n in range(0, 200001):
    text = str(n)                                # reference: the library's digits
    expected = 0
    for ch in text:
        expected = expected + (ord(ch) - ord("0"))
    ok = ok and digit_count(n) == len(text) and digit_sum(n) == expected
ok = ok and digit_count(2147483647) == 10 and digit_sum(2147483647) == 46
ok = ok and abs(-2147483648) == 2147483648
print("OK" if ok else "FAILED")
```

::: answer
**(b), 0.** The loop's question, is n above 0?, is answered no from the start, so the loop never runs and the count stays at 0. Zero needs a special case that answers 1. The slip program on this card reports 0 digits for the number 0, where 1 is right, and also 0 digits for −305, where 3 is right, because that loop never runs either.

In symbols: for n = 0 the question n > 0 is false, so the count keeps its starting value 0.
:::

@@block 6 assemble "Assemble from digits" I-L0034 "Build a number from its digits, left to right: slide what you have one place left, then drop the digit in." needs=ax:positional,ax:multiply,ax:add,ax:repeat,bl:digits

::: guess title="Guess first"
Start with the number 0. For each of the bits 1, 0, 1, 1, 0, 1, read from the left, double the number you have and then add the bit. What number do you end with? Write your guess: <span class="blank">&nbsp;</span>
:::

**What it is.** Block 5 takes a number apart. This block puts one together. You read the digits of a number from left to right, the way people read: 4, then 2, then 0, then 7. At every digit, the number you have so far moves one place to the left, which means it is multiplied by the base, and the new digit lands in the units place, which means it is added.

@@fig varbox "digit=none" "number=0" -> "digit=4" "number=4" -> "digit=2" "number=42" -> "digit=0" "number=420" -> "digit=7" "number=4207" | Building 4207 from its digits. Each round multiplies the number by 10 and adds the new digit. The shaded box is the one that changed.

In symbols: number<sub>0</sub> = 0, and number<sub>k</sub> = 10 × number<sub>k−1</sub> + digit<sub>k</sub>. For 4207 that is ((4 × 10 + 2) × 10 + 0) × 10 + 7. In base b, replace 10 by b.

**The code.** The function `assemble` takes a row of digits and a base. The line that matters is `number = number * base + d`. The accumulator `number` starts at 0 (Block 1: the value that changes nothing). The second call builds the same way in base two, where the row 1, 0, 1, 1, 0, 1 is the number 45.

```java ex=b06a
static int assemble(int[] digits, int base) {
    int number = 0;                             // nothing built yet
    for (int d : digits) {
        number = number * base + d;             // slide left one place, drop d in
        System.out.println("digit " + d + ": the number is now " + number);
    }
    return number;
}

public static void main(String[] args) {
    int[] ten = {4, 2, 0, 7};
    System.out.println("base 10: answer " + assemble(ten, 10));
    int[] two = {1, 0, 1, 1, 0, 1};
    System.out.println("base 2:  answer " + assemble(two, 2));
}
```
```python ex=b06a
def assemble(digits, base):
    number = 0                                  # nothing built yet
    for d in digits:
        number = number * base + d              # slide left one place, drop d in
        print("digit " + str(d) + ": the number is now " + str(number))
    return number

ten = [4, 2, 0, 7]
print("base 10: answer", assemble(ten, 10))
two = [1, 0, 1, 1, 0, 1]
print("base 2:  answer", assemble(two, 2))
```

**Watch it run.** In base ten: 4, then 4 × 10 + 2 = 42, then 42 × 10 + 0 = 420, then 420 × 10 + 7 = 4207. In base two the number grows more slowly: 1, 2, 5, 11, 22, 45. Each round is "double, then add the new bit", and the last value is 32 + 8 + 4 + 1 = 45.

**Digits that come as text.** Often the digits arrive as *characters*, as in the text "4207". A character is a number code (Axiom 12), and the codes of the digit characters '0' to '9' are consecutive. So the value of a digit character is its code minus the code of '0'.

::: newjava
`text.charAt(i)` is the character in place `i` of a text, counted from 0. Subtracting `'0'` from a digit character gives its value as a number: `'7' - '0'` is 7. Python's twin is `ord(ch) - ord("0")`, where `ord` gives the code of a character; `for ch in text` walks through the characters one by one.
:::

```java ex=b06b
String text = "4207";
int number = 0;
for (int i = 0; i < text.length(); i++) {
    char ch = text.charAt(i);
    int d = ch - '0';                           // its code, minus the code of '0'
    number = number * 10 + d;
    System.out.print("'" + ch + "' has code " + (int) ch);
    System.out.println(", digit " + d + ", number " + number);
}
```
```python ex=b06b
text = "4207"
number = 0
for ch in text:
    d = ord(ch) - ord("0")                      # its code, minus the code of '0'
    number = number * 10 + d
    print("'" + ch + "' has code", ord(ch), end="")
    print(", digit", d, end="")
    print(", number", number)
```

The code of '0' is 48, so '4' (52) gives 4, '2' (50) gives 2, '0' (48) gives 0 and '7' (55) gives 7.

::: logic
**Derive it: this is the place-value sum with the powers folded away.** By Axiom 8, the number with digits d<sub>3</sub> d<sub>2</sub> d<sub>1</sub> d<sub>0</sub> is d<sub>3</sub> × 10<sup>3</sup> + d<sub>2</sub> × 10<sup>2</sup> + d<sub>1</sub> × 10 + d<sub>0</sub>. Pull a 10 out of the first three terms with the distributive law (Axiom 5) and you get 10 × (d<sub>3</sub> × 10<sup>2</sup> + d<sub>2</sub> × 10 + d<sub>1</sub>) + d<sub>0</sub>. Do it again inside the brackets, and again, until nothing is left but ((d<sub>3</sub> × 10 + d<sub>2</sub>) × 10 + d<sub>1</sub>) × 10 + d<sub>0</sub>. That is the loop: each round is one bracket. In symbols: d<sub>3</sub>b<sup>3</sup> + d<sub>2</sub>b<sup>2</sup> + d<sub>1</sub>b + d<sub>0</sub> = ((d<sub>3</sub>b + d<sub>2</sub>)b + d<sub>1</sub>)b + d<sub>0</sub>. The folded form needs only 3 multiplications for 4 digits and never works out a power. This way of writing a polynomial is called **Horner's rule**.
:::

::: breaks
**Two slips: a wrong start, and a number that outgrows its box.** If the accumulator starts at 1 instead of 0, an extra leading 1 is built in: 4207 becomes 14207. And if there are too many digits, the number leaves the box of Axiom 10: the ten digits of 2,147,483,648, one more than the biggest `int`, wrap round to the smallest `int` in Java, while Python keeps the true value.
:::

```java ex=b06c diff
static int assemble(int[] digits, int start) {
    int number = start;
    for (int d : digits) {
        number = number * 10 + d;
    }
    return number;
}

public static void main(String[] args) {
    int[] small = {4, 2, 0, 7};
    System.out.print("start 0: " + assemble(small, 0));
    System.out.println(",  start 1 (slip): " + assemble(small, 1));
    int[] big = {2, 1, 4, 7, 4, 8, 3, 6, 4, 8};
    System.out.println("2147483648 assembled in an int: " + assemble(big, 0));
}
```
```python ex=b06c diff
def assemble(digits, start):
    number = start
    for d in digits:
        number = number * 10 + d
    return number

small = [4, 2, 0, 7]
print("start 0:", assemble(small, 0), end="")
print(",  start 1 (slip):", assemble(small, 1))
big = [2, 1, 4, 7, 4, 8, 3, 6, 4, 8]
print("2147483648 assembled in an int:", assemble(big, 0))
```

**What it costs.** One multiplication and one addition for each digit: for n digits, 2n steps. In symbols: T(n) = 2n.

::: keep
**Keep:** `number = number * base + digit`, starting from 0, once for each digit from left to right. **Derive:** why it works (the distributive law folds the powers of the base away), and how a digit character becomes a number (its code minus the code of '0'). **Watch:** the box can overflow when there are many digits, and every digit must be smaller than the base.
:::

::: later
**Problem 12** (*Excel Sheet Column Number*) was this block in base 26, with letters for digits. **Problem 17** (*Reverse Integer*, next edition) peels digits off one number with Block 5 and builds the reversed number with this line, and has to stop it *before* the box overflows.
:::

```java ex=b06z hidden
static int assemble(int[] digits, int base) {
    int number = 0;
    for (int d : digits) {
        number = number * base + d;
    }
    return number;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 0; n <= 100000; n++) {
        String text = String.valueOf(n);
        int[] digits = new int[text.length()];
        for (int i = 0; i < digits.length; i++) {
            digits[i] = text.charAt(i) - '0';
        }
        ok = ok && assemble(digits, 10) == n;    // assemble undoes the writing of n
    }
    for (int n = 0; n <= 3000; n++) {
        String bits = Integer.toString(n, 2);
        int[] digits = new int[bits.length()];
        for (int i = 0; i < digits.length; i++) {
            digits[i] = bits.charAt(i) - '0';
        }
        ok = ok && assemble(digits, 2) == n;
    }
    int[] ten = {2, 1, 4, 7, 4, 8, 3, 6, 4, 8};
    ok = ok && assemble(ten, 10) == -2147483648 && '0' == 48 && ('7' - '0') == 7;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b06z hidden
def assemble(digits, base):
    number = 0
    for d in digits:
        number = number * base + d
    return number

ok = True
for n in range(0, 100001):
    digits = [ord(ch) - ord("0") for ch in str(n)]
    ok = ok and assemble(digits, 10) == n        # assemble undoes the writing of n
for n in range(0, 3001):
    digits = [int(ch) for ch in format(n, "b")]
    ok = ok and assemble(digits, 2) == n
ok = ok and assemble([2, 1, 4, 7, 4, 8, 3, 6, 4, 8], 10) == 2147483648 and ord("0") == 48
print("OK" if ok else "FAILED")
```

::: answer
**45.** The number so far runs 1, 2, 5, 11, 22, 45. Each round slides what you have one place to the left, which in base two is a doubling, and drops the new bit in. This is how a number written in any base is read. The program on this card prints these very steps for the bits 1, 0, 1, 1, 0, 1 and ends with the answer 45.

In symbols: 101101 in base two = 1 × 32 + 0 × 16 + 1 × 8 + 1 × 4 + 0 × 2 + 1 × 1 = 45.
:::

@@block 7 carry "Carry" I-L0036 "A column holds one digit, so whatever overflows moves one place to the left." needs=ax:add,ax:divide,ax:positional,bl:digits

::: guess title="Guess first"
In base two a column can hold only one digit, 0 or 1. Three bits meet in a column: the two bits being added and a carry that came in from the right, all three equal to 1. What digit is written in the column, and what is carried to the next column? Write both: <span class="blank">&nbsp;</span>
:::

**What it is.** Adding on paper goes column by column, from the right. A column can hold only one digit. When the digits in a column add up to ten or more, you write the last digit of the total and **carry** the rest to the column on the left, where it is added as one extra.

@@fig carry 478 396 | 478 + 396. The right column gives 8 + 6 = 14: write 4 and carry 1. The middle column gives 7 + 9 + 1 = 17: write 7 and carry 1. The left column gives 4 + 3 + 1 = 8.

In symbols: for one column, the total is t = x + y + c, where x and y are the two digits and c is the carry that came in. The digit written is t mod 10, and the carry that goes on is t ÷ 10 (Axiom 7).

**The carry is never more than 1.** The biggest possible column is 9 + 9 + 1 = 19, and 19 ÷ 10 is 1. In symbols: in any base b a digit is at most b − 1, so t ≤ (b − 1) + (b − 1) + 1 = 2b − 1, which is less than 2b. So t ÷ b is 0 or 1. That is why a single extra 0 or 1 is all a column ever hands on.

**The code.** The numbers are rows of digits with the *last* digit first, which is the order in which Block 5 takes digits off a number. The loop walks the columns from the first box to the last. The answer row has one spare box, for a carry that comes out of the last column. The function `show` turns an answer row back into the usual way of writing a number, skipping zeros in front. With `trace` set to true, the function prints one row of the table for every column.

```java ex=b07a
//@borrow adddigits
//@borrow showdigits

public static void main(String[] args) {
    int[] a = {8, 7, 4};                        // 478, last digit first
    int[] b = {6, 9, 3};                        // 396
    System.out.println("column   x   y  in  total  write  out");
    int[] sum = addDigits(a, b, 10, true);
    System.out.println("478 + 396 = " + show(sum));
    int[] c = {9, 9, 9};
    int[] d = {1};
    System.out.println("999 + 1 = " + show(addDigits(c, d, 10, false)));
}
```
```python ex=b07a
#@borrow adddigits
#@borrow showdigits

a = [8, 7, 4]                                   # 478, last digit first
b = [6, 9, 3]                                   # 396
print("column   x   y  in  total  write  out")
total = add_digits(a, b, 10, True)
print("478 + 396 =", show(total))
c = [9, 9, 9]
d = [1]
print("999 + 1 =", show(add_digits(c, d, 10, False)))
```

**Watch it run.** Column 0 is the right-hand column: 8 + 6 with nothing carried in gives 14, so the digit written is 4 and the carry out is 1. In column 1 that carry comes *in*: 7 + 9 + 1 = 17, write 7, carry 1. In column 2: 4 + 3 + 1 = 8, write 8, carry 0. The spare box gets the final carry, 0, which `show` leaves out. The second line shows why the spare box is there: 999 + 1 produces a carry out of the last column, and that carry becomes the leading 1 of 1000.

**The same loop in base two.** Nothing in the loop says "ten" except the argument `base`. Give it 2 and the same code adds numbers written in bits. Here 1011 (which is 11) plus 110 (which is 6):

```java ex=b07b
//@borrow adddigits
//@borrow showdigits

public static void main(String[] args) {
    int[] a = {1, 1, 0, 1};                     // 1011 in base two, last digit first
    int[] b = {0, 1, 1};                        // 110
    System.out.println("column   x   y  in  total  write  out");
    int[] sum = addDigits(a, b, 2, true);
    System.out.println("1011 + 110 = " + show(sum) + " in base two");
}
```
```python ex=b07b
#@borrow adddigits
#@borrow showdigits

a = [1, 1, 0, 1]                                # 1011 in base two, last digit first
b = [0, 1, 1]                                   # 110
print("column   x   y  in  total  write  out")
total = add_digits(a, b, 2, True)
print("1011 + 110 =", show(total), "in base two")
```

The answer 10001 is 16 + 1 = 17, which is 11 + 6. Look at the `total` column: it is never more than 3 (1 + 1 + 1), so the carry out is 0 or 1 again, as promised.

::: peek
**In base two a column is a pair of gates.** A column adds three bits: x, y and the carry c that came in. The digit written is 1 exactly when an odd number of the three is 1, which is x XOR y XOR c. The carry goes on when at least two of the three are 1, which is (x AND y) OR (c AND (x XOR y)). These are the gates of Axiom 17, wired as the half adder of that card, twice, and a whole row of them is how a chip adds. The program below checks all eight cases against the column rule:
:::

```java ex=b07c
int agree = 0;
System.out.println("x y c | total digit carry | gates: digit carry");
for (int x = 0; x <= 1; x++) {
    for (int y = 0; y <= 1; y++) {
        for (int c = 0; c <= 1; c++) {
            int total = x + y + c;
            int ruleDigit = total % 2;                  // the column rule
            int ruleCarry = total / 2;
            int digit = x ^ y ^ c;                      // XOR of the three bits
            int out = (x & y) | (c & (x ^ y));          // at least two of the three
            System.out.print(String.format("%d %d %d | %5d", x, y, c, total));
            System.out.print(String.format(" %5d %5d", ruleDigit, ruleCarry));
            System.out.println(String.format(" |        %5d %5d", digit, out));
            if (digit == ruleDigit && out == ruleCarry) {
                agree = agree + 1;
            }
        }
    }
}
System.out.println(agree + " of 8 cases agree");
```
```python ex=b07c
agree = 0
print("x y c | total digit carry | gates: digit carry")
for x in range(2):
    for y in range(2):
        for c in range(2):
            total = x + y + c
            rule_digit = total % 2                      # the column rule
            rule_carry = total // 2
            digit = x ^ y ^ c                           # XOR of the three bits
            out = (x & y) | (c & (x ^ y))               # at least two of the three
            print(f"{x} {y} {c} | {total:5d}", end="")
            print(f" {rule_digit:5d} {rule_carry:5d}", end="")
            print(f" |        {digit:5d} {out:5d}")
            if digit == rule_digit and out == rule_carry:
                agree = agree + 1
print(agree, "of 8 cases agree")
```

::: breaks
**Two slips: ten is already too many, and the last carry has nowhere to go.** A column total of exactly 10 must carry. The test `total > 10` misses it and leaves the "digit" 10 in a box that holds one digit. And if the answer row has no spare box, the carry out of the last column is thrown away: 999 + 1 comes out as 0.
:::

::: newjava
`Arrays.copyOf(row, 3)` makes a new row that holds the first 3 items of `row`; it needs `import java.util.Arrays;` at the top of the file. Python's twin is the slice `row[:3]`. And `new int[] {9, 9, 9}` writes a row out in place, where Python writes `[9, 9, 9]`.
:::

```java ex=b07d
import java.util.Arrays;

//@borrow adddigits
//@borrow showdigits

static void column(int total) {
    int digitSlip = total;                      // slip: only when total > 10
    int carrySlip = 0;
    if (total > 10) {
        digitSlip = total - 10;
        carrySlip = 1;
    }
    System.out.print("total " + total + ": right is digit " + total % 10);
    System.out.print(", carry " + total / 10);
    System.out.println(";  slip is digit " + digitSlip + ", carry " + carrySlip);
}

public static void main(String[] args) {
    column(9);
    column(10);
    column(11);
    int[] full = addDigits(new int[] {9, 9, 9}, new int[] {1}, 10, false);
    int[] noSpare = Arrays.copyOf(full, 3);     // slip: no spare box
    System.out.println("999 + 1 with the spare box: " + show(full));
    System.out.println("999 + 1 without it (slip):  " + show(noSpare));
}
```
```python ex=b07d
#@borrow adddigits
#@borrow showdigits

def column(total):
    digit_slip = total                          # slip: only when total > 10
    carry_slip = 0
    if total > 10:
        digit_slip = total - 10
        carry_slip = 1
    print("total " + str(total) + ": right is digit " + str(total % 10), end="")
    print(", carry " + str(total // 10), end="")
    print(";  slip is digit " + str(digit_slip) + ", carry " + str(carry_slip))

column(9)
column(10)
column(11)
full = add_digits([9, 9, 9], [1], 10, False)
no_spare = full[:3]                             # slip: no spare box
print("999 + 1 with the spare box: " + show(full))
print("999 + 1 without it (slip):  " + show(no_spare))
```

**What it costs.** One round for each column, and a fixed number of steps per column. Count the *digits*, not the size of the number: adding two numbers of n digits takes n rounds. In symbols: T(n) = c × n. A single `+` on two `int`s still counts as one step, as Axiom 1 says, because the chip does this very column work all at once inside. The loop above is what you need when the numbers have *more* digits than any box holds, as with the huge numbers of Python's `int` or Java's `BigInteger`.

::: keep
**Keep:** in each column write `total % base` and carry `total / base`; add the carry into the next column; a last carry becomes a new leading digit. **Derive:** why the carry is only ever 0 or 1 (the largest column is 2b − 1), and why the column rule in base two is XOR for the digit and AND for the carry. **Watch:** a total of exactly the base must carry, and the answer needs one spare column.
:::

::: later
**Problem 18** (*Sum of Two Integers*, next edition) adds two numbers *without using `+`*. It does exactly the base-two column rule above, on all the columns at once: XOR gives every digit, AND moved one place left gives every carry, and the two are combined again until no carry is left.
:::

```java ex=b07z hidden
import java.math.BigInteger;

//@borrow adddigits
//@borrow showdigits

static String text(int[] digits) {               // high digit first, as a text
    String out = "";
    for (int i = 0; i < digits.length; i++) {
        out = digits[i] + out;
    }
    return out;
}

public static void main(String[] args) {
    boolean ok = true;
    long seed = 987654321L;
    int[] bases = {2, 3, 8, 10};
    for (int trial = 0; trial < 3000; trial++) {
        int base = bases[trial % 4];
        int[] a = new int[1 + (int) (seed % 12)];
        seed = (seed * 1103515245L + 12345L) % 2147483648L;
        int[] b = new int[1 + (int) (seed % 12)];
        for (int i = 0; i < a.length; i++) {
            seed = (seed * 1103515245L + 12345L) % 2147483648L;
            a[i] = (int) (seed / 7 % base);
        }
        for (int i = 0; i < b.length; i++) {
            seed = (seed * 1103515245L + 12345L) % 2147483648L;
            b[i] = (int) (seed / 7 % base);
        }
        BigInteger sum = new BigInteger(text(a), base).add(new BigInteger(text(b), base));
        ok = ok && show(addDigits(a, b, base, false)).equals(sum.toString(base));
    }
    ok = ok && show(addDigits(new int[] {9, 9, 9}, new int[] {1}, 10, false)).equals("1000");
    ok = ok && show(addDigits(new int[] {1, 1, 0, 1}, new int[] {0, 1, 1}, 2, false)).equals("10001");
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b07z hidden
#@borrow adddigits
#@borrow showdigits

def text(digits):                                # high digit first, as a text
    out = ""
    for d in digits:
        out = str(d) + out
    return out

def in_base(value, base):                        # a plain whole number written in base 2, 3, 8 or 10
    if value == 0:
        return "0"
    out = ""
    while value > 0:
        out = str(value % base) + out
        value = value // base
    return out

ok = True
seed = 987654321
bases = [2, 3, 8, 10]
for trial in range(3000):
    base = bases[trial % 4]
    a = [0] * (1 + seed % 12)
    seed = (seed * 1103515245 + 12345) % 2147483648
    b = [0] * (1 + seed % 12)
    for i in range(len(a)):
        seed = (seed * 1103515245 + 12345) % 2147483648
        a[i] = seed // 7 % base
    for i in range(len(b)):
        seed = (seed * 1103515245 + 12345) % 2147483648
        b[i] = seed // 7 % base
    total = int(text(a), base) + int(text(b), base)
    ok = ok and show(add_digits(a, b, base, False)) == in_base(total, base)
ok = ok and show(add_digits([9, 9, 9], [1], 10, False)) == "1000"
ok = ok and show(add_digits([1, 1, 0, 1], [0, 1, 1], 2, False)) == "10001"
print("OK" if ok else "FAILED")
```

::: answer
**Digit 1, carry 1.** 1 + 1 + 1 = 3, and 3 is written 11 in base two: one bit stays in the column and the other moves on to the next. The gates table on this card has this very row: x = 1, y = 1, carry in 1, total 3, digit 1, carry out 1. For all eight combinations of three bits, the column rule and the gates agree.

In symbols: digit = 3 mod 2 = 1, and carry = 3 ÷ 2 = 1, the quotient.
:::

@@block 8 lowbit "Lowest set bit trick" I-A0816 "Two one-liners: n & (n - 1) switches off the lowest 1 bit, and n & -n keeps only that bit." needs=ax:bitwise,ax:subtract,ax:basetwo,ax:fixedwidth

::: guess title="Which bit is left?"
The number 12 is 1100 in binary. The expression `n & -n` works on the bits of n. What does `12 & -12` give?<br>
(a) 12<br>
(b) 4<br>
(c) 0<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** In base two (Axiom 9) a bit that is 1 is called *set*. The *lowest set bit* of a number is its right-most 1. Two one-line tricks work on it. Both use only subtraction (Axiom 2) and AND (Axiom 18):

- `n & (n - 1)` is n with its lowest 1 **switched off**.
- `n & -n` is **only** that lowest 1: every other bit is 0.

Take 12, which is 1100 in base two. Its lowest 1 sits in the place worth 4. Then 12 − 1 = 11 = 1011, and 12 AND 11 is 1000 = 8: the 4 is gone. In a box of 8 bits, −12 is the pattern 11110100 (which is 244 when read without a sign), and 12 AND −12 is 00000100 = 4: only the 4 is left.

@@fig bitop 12 11 and 4 | 12 & 11. The two patterns differ in the lowest 1 of 12 and in every place to its right, so the AND keeps only the places above it. The answer is 8.

@@fig bitop 12 244 and 8 | 12 & −12, where −12 is written as the 8-bit pattern 244. The two patterns are both 1 only in the lowest 1 of 12, so only that place survives. The answer is 4.

In symbols: if the lowest 1 of n is in place p, then n & (n − 1) = n − 2<sup>p</sup> and n & −n = 2<sup>p</sup>. For n = 12 the place is p = 2, so 12 − 4 = 8 and 2<sup>2</sup> = 4.

**The code.** The two tricks are one line each. The helper `bits8` shows the low 8 bits of a number with zeros in front, so that the patterns in the table line up. It is the same `& 255` idea as in Block 2.

::: newpy
`format(x, "08b")` writes `x` in base two, padded with zeros on the left to 8 places. The `& 255` keeps only the low 8 bits, so a negative number shows the pattern of its box. Java has no padding switch for `Integer.toBinaryString`, so the Java version adds zeros in a small loop.
:::

```java ex=b08a
//@borrow bits8

static int clearLowest(int n) {
    return n & (n - 1);                         // switch off the lowest 1
}

static int keepLowest(int n) {
    return n & -n;                              // keep only the lowest 1
}

static void show(int n, int other, int result) {
    System.out.print(String.format("%4d  %s  %s", n, bits8(n), bits8(other)));
    System.out.println(String.format("  %s  %5d", bits8(result), result));
}

public static void main(String[] args) {
    int[] tests = {12, 40, 44, 7, 8, 1, 0};
    System.out.println("   n    n bits     n - 1   cleared  value");
    for (int n : tests) {
        show(n, n - 1, clearLowest(n));
    }
    System.out.println("   n    n bits        -n      kept  value");
    for (int n : tests) {
        show(n, -n, keepLowest(n));
    }
}
```
```python ex=b08a
#@borrow bits8

def clear_lowest(n):
    return n & (n - 1)                          # switch off the lowest 1

def keep_lowest(n):
    return n & -n                               # keep only the lowest 1

def show(n, other, result):
    print(f"{n:4d}  {bits8(n)}  {bits8(other)}", end="")
    print(f"  {bits8(result)}  {result:5d}")

tests = [12, 40, 44, 7, 8, 1, 0]
print("   n    n bits     n - 1   cleared  value")
for n in tests:
    show(n, n - 1, clear_lowest(n))
print("   n    n bits        -n      kept  value")
for n in tests:
    show(n, -n, keep_lowest(n))
```

**Watch it run.** In the first table, read each row across: the number, the number minus one, and what is left after the AND. For 12 (00001100) the number minus one is 00001011 and the AND is 00001000, which is 8. For 44 (00101100) the lowest 1 is the one worth 4, and clearing it leaves 00101000 = 40. For 8 there is a single 1, so clearing it leaves 0. For 0 there is nothing to switch off, so 0 stays 0 (and 0 − 1 is −1, the pattern of all ones). In the second table, 12 gives 4, 40 gives 8, 44 gives 4, and 7 (00000111) gives 1, because its lowest 1 is the last place. A number such as 8 that has only one 1 gives itself back.

::: logic
**Derive it: subtracting 1 borrows through the zeros.** Write n as a top part P, then its lowest 1, then a run of zeros: n = P 1 0…0. Take 1 away. As in base ten, where 1000 − 1 = 999 (the borrow runs through every zero and turns each into a 9), in base two the borrow turns each zero into a 1 and turns the lowest 1 itself into a 0. So n − 1 = P 0 1…1, and the top part P is not touched. Now AND the two. Above the lowest 1 the bits are the same, so they stay. From the lowest 1 downwards the bits are opposites, so every place gives 0. The result is P 0 0…0: n with its lowest 1 switched off.

For the second trick, use −n = ~n + 1: flip every bit, then add 1 (from Problem 14, where ~n = −1 − n). Flipping n gives ~P 0 1…1. Adding 1 makes the carry run through that run of ones (Block 7) and gives ~P 1 0…0. So −n has the *opposite* bits above the lowest 1 and the *same* bits from the lowest 1 downwards. AND them: above, opposites give 0; at the lowest 1 both are 1; below, both are 0. Only the lowest 1 is left.

In symbols: write n = P × 2<sup>p+1</sup> + 2<sup>p</sup>. Then n − 1 = P × 2<sup>p+1</sup> + (2<sup>p</sup> − 1), and the AND of the two is P × 2<sup>p+1</sup> = n − 2<sup>p</sup>.
:::

::: peek
**One round for each 1.** Because `n & (n - 1)` removes exactly one 1, repeating it until the number is 0 takes as many rounds as the number has ones. This is one way to count the ones of a number (Problem 16, in the next edition, does it):
:::

```java ex=b08b
//@borrow bits8

public static void main(String[] args) {
    int n = 44;                                 // 101100 in base two
    int rounds = 0;
    while (n != 0) {
        System.out.println("n is " + bits8(n) + " (" + n + ")");
        n = n & (n - 1);                        // switch off the lowest 1
        rounds = rounds + 1;
    }
    System.out.print("n is " + bits8(n) + " (" + n + ")");
    System.out.println(", after " + rounds + " rounds");
}
```
```python ex=b08b
#@borrow bits8

n = 44                                          # 101100 in base two
rounds = 0
while n != 0:
    print("n is", bits8(n), "(" + str(n) + ")")
    n = n & (n - 1)                             # switch off the lowest 1
    rounds = rounds + 1
print("n is", bits8(n), "(" + str(n) + "), after", rounds, "rounds")
```

44 has three ones, and the loop ran three rounds: 44, then 40, then 32, then 0.

::: breaks
**Breaks when the number is the smallest `int`.** In a Java box of 32 bits, −2,147,483,648 is a 1 in the very top place and 31 zeros. That 1 is its only 1, so clearing it leaves 0, and keeping it gives the number itself, which reads as negative because the top place of a signed box is worth −2<sup>31</sup>. Python's numbers have no top place: the same value has endless 1s on its left, so there are more ones above the lowest one and the answers differ.
:::

```java ex=b08c diff
int n = Integer.MIN_VALUE;                      // -2147483648
System.out.println("n                = " + n);
System.out.println("n & (n - 1)      = " + (n & (n - 1)));
System.out.println("n & -n           = " + (n & -n));
```
```python ex=b08c diff
n = -2147483648                                 # the smallest Java int
print("n                =", n)
print("n & (n - 1)      =", n & (n - 1))
print("n & -n           =", n & -n)
```

**What it costs.** One subtraction and one AND: two steps, whatever the number is (Axiom 27). Finding the lowest 1 by testing the places one by one from the right takes up to 32 rounds. In symbols: T(n) = 2, which does not grow with n.

::: keep
**Keep:** `n & (n - 1)` switches off the lowest 1, and `n & -n` keeps only the lowest 1. **Derive:** both, from "subtracting 1 turns the lowest 1 into 0 and the zeros under it into 1s", and from −n = ~n + 1. **Watch:** `n & -n` gives the *worth* of the lowest 1 (4, 8, 32), not its place number (2, 3, 5); and the smallest `int` gives different answers in Java and Python.
:::

::: later
**Block 9** uses the first trick to test for a power of two: such a number has exactly one 1, so switching it off leaves 0. **Problem 16** (*Number of 1 Bits*, next edition) counts the ones with the loop of the peek above. **Problem 15** (*Power of Two*, next edition) rests on Block 9.
:::

```java ex=b08z hidden
static int lowestByLoop(int n) {                // the plain way: the worth of the lowest 1
    int worth = 1;
    while ((n & worth) == 0) {
        worth = worth * 2;
    }
    return worth;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 200000; n++) {
        int w = lowestByLoop(n);
        ok = ok && (n & -n) == w && (n & (n - 1)) == n - w;
    }
    for (int n = -100000; n < 0; n++) {
        int w = lowestByLoop(n);
        ok = ok && (n & -n) == w && (n & (n - 1)) == n - w;
    }
    int[] edge = {Integer.MIN_VALUE, Integer.MAX_VALUE, 1 << 30, -(1 << 30)};
    for (int n : edge) {
        int w = lowestByLoop(n);
        ok = ok && (n & -n) == w && (n & (n - 1)) == n - w;
    }
    ok = ok && (0 & -0) == 0 && (0 & (0 - 1)) == 0;
    ok = ok && (12 & 11) == 8 && (12 & -12) == 4 && (44 & 43) == 40 && (7 & -7) == 1;
    ok = ok && (Integer.MIN_VALUE & (Integer.MIN_VALUE - 1)) == 0;
    ok = ok && (Integer.MIN_VALUE & -Integer.MIN_VALUE) == Integer.MIN_VALUE;
    int rounds = 0;
    for (int n = 44; n != 0; n = n & (n - 1)) {
        rounds = rounds + 1;
    }
    ok = ok && rounds == Integer.bitCount(44);
    for (int n = 0; n <= 5000; n++) {
        int r = 0;
        for (int m = n; m != 0; m = m & (m - 1)) {
            r = r + 1;
        }
        ok = ok && r == Integer.bitCount(n);
    }
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b08z hidden
def lowest_by_loop(n):                          # the plain way: the worth of the lowest 1
    worth = 1
    while n & worth == 0:
        worth = worth * 2
    return worth

ok = True
for n in list(range(1, 200001)) + list(range(-100000, 0)) + [-2147483648, 2147483647, 1 << 30, -(1 << 30)]:
    w = lowest_by_loop(n)
    ok = ok and (n & -n) == w and (n & (n - 1)) == n - w
ok = ok and (0 & -0) == 0 and (0 & (0 - 1)) == 0
ok = ok and (12 & 11) == 8 and (12 & -12) == 4 and (44 & 43) == 40 and (7 & -7) == 1
n = -2147483648
ok = ok and n & (n - 1) == -4294967296 and n & -n == 2147483648
for n in range(0, 5001):
    r = 0
    m = n
    while m != 0:
        m = m & (m - 1)
        r = r + 1
    ok = ok and r == bin(n).count("1")
print("OK" if ok else "FAILED")
```

::: answer
**(b), 4.** The lowest 1 bit of 1100 sits in the 4s place. The expression `n & -n` keeps that bit and clears all the others. The tables on this card show 12 giving 4, 40 giving 8, 44 giving 4, 7 giving 1 and 8 giving 8. The minus sign flips every bit above the lowest 1, so the AND clears them.

In symbols: in eight bits, 12 = 00001100 and −12 = 11110100. Place by place they give 00000100 = 4.
:::

@@block 9 pow2check "Power of two check" I-A0802 "A positive number is a power of two exactly when it has a single 1 bit, so clearing its lowest 1 leaves 0." needs=bl:lowbit,ax:compare,ax:boolean,ax:positional

::: guess title="Which slip?"
A programmer tests "is n a power of two?" with `(n & (n - 1)) == 0` and forgets to check that n is above 0. In Java, for which inputs does this test wrongly say yes?<br>
(a) only 0<br>
(b) 0 and the smallest `int`, −2147483648<br>
(c) 6 and 12<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** The powers of two are 1, 2, 4, 8, 16, and so on. In base two (Axiom 9) each is a 1 followed by zeros: 1, 10, 100, 1000, 10000. A power of two has exactly one 1 bit, and a number with exactly one 1 bit is a power of two. So the question "is n a power of two?" is the question "does n have only one 1?". Block 8 gives a one-line way to ask it: switch off the lowest 1 and see whether anything is left.

The test is `n > 0 && (n & (n - 1)) == 0`. In words: n is positive, and after clearing its lowest 1 the number is 0.

@@fig bitop 8 7 and 4 | 8 & 7. Eight is 1000 and seven is 0111. They have no 1 in the same place, so the AND is 0: eight is a power of two.

@@fig bitop 6 5 and 4 | 6 & 5. Six is 0110 and five is 0101. They share the 1 in the place worth 4, so the AND is 4, not 0: six is not a power of two. It had two ones, and only one was switched off.

In symbols: n = 2<sup>k</sup> for some k ≥ 0 exactly when n > 0 and n AND (n − 1) = 0. For example 8 AND 7 = 0, but 6 AND 5 = 4.

**The code.** The first lines are a copy of the method from Block 8, so that you do not have to turn back. The test is then one line. The helper `yesNo` is copied from Block 2, so that Java and Python print the same words.

```java ex=b09a
//@borrow clearlowest
//@borrow yesno

static boolean isPowerOfTwo(int n) {
    return n > 0 && clearLowest(n) == 0;        // positive, and only one 1 to clear
}

public static void main(String[] args) {
    int[] tests = {-8, 0, 1, 2, 3, 6, 8, 12, 16, 1024, 1073741824, 2147483647};
    System.out.println("         n  n & (n - 1)  power of two?");
    for (int n : tests) {
        System.out.print(String.format("%10d %12d", n, n & (n - 1)));
        System.out.println("  " + yesNo(isPowerOfTwo(n)));
    }
}
```
```python ex=b09a
#@borrow clearlowest
#@borrow yesno

def is_power_of_two(n):
    return n > 0 and clear_lowest(n) == 0       # positive, and only one 1 to clear

tests = [-8, 0, 1, 2, 3, 6, 8, 12, 16, 1024, 1073741824, 2147483647]
print("         n  n & (n - 1)  power of two?")
for n in tests:
    print(f"{n:10d} {n & (n - 1):12d}", end="")
    print("  " + yes_no(is_power_of_two(n)))
```

**Watch it run.** Read the middle column first. It is 0 for 1, 2, 8, 16, 1024 and 1,073,741,824 (that is 2<sup>30</sup>), the numbers with a single 1. It is not 0 for 3 (which gives 2), for 6 (which gives 4), for 12 (which gives 8) and for 2,147,483,647, which is thirty-one ones in a row and gives 2,147,483,646. The two rows at the top show why the test needs the `n > 0` part: for 0 the middle column is 0 too, although 0 is not a power of two, and −8 is not one either.

**The same test with a loop.** Before the trick, the usual test was to halve the number while it is even and see whether you end at 1. Each halving drops one trailing 0 bit (Block 2: even means the last bit is 0). The loop below counts its rounds, so you can compare the cost with the one step of the trick.

```java ex=b09b
static int halvings(int n) {                    // how many times n halves exactly
    int rounds = 0;
    while (n % 2 == 0) {
        n = n / 2;                              // drop one trailing 0 bit
        rounds = rounds + 1;
    }
    return rounds;
}

public static void main(String[] args) {
    int[] tests = {1, 6, 96, 1024, 1073741824};
    System.out.println("         n  rounds  ends at");
    for (int n : tests) {
        int rounds = halvings(n);
        int last = n;
        for (int i = 0; i < rounds; i++) {
            last = last / 2;
        }
        System.out.println(String.format("%10d %7d %8d", n, rounds, last));
    }
}
```
```python ex=b09b
def halvings(n):                                # how many times n halves exactly
    rounds = 0
    while n % 2 == 0:
        n = n // 2                              # drop one trailing 0 bit
        rounds = rounds + 1
    return rounds

tests = [1, 6, 96, 1024, 1073741824]
print("         n  rounds  ends at")
for n in tests:
    rounds = halvings(n)
    last = n
    for i in range(rounds):
        last = last // 2
    print(f"{n:10d} {rounds:7d} {last:8d}")
```

A number is a power of two exactly when it ends at 1. 1,073,741,824 needed 30 rounds, which is the 30 in 2<sup>30</sup>. The number 96 = 3 × 32 halved five times and ended at 3, so it is not one.

::: logic
**Derive it: one 1 means a power of two.** By Axiom 8, a base-two number is the sum of the weights of its 1 places. With a single 1, in place k, the sum is 2<sup>k</sup>. A number has only one base-two writing, so a number whose writing has two or more 1s is not the same number as any power of two (4 + 1 = 5 and 8 + 4 = 12 are not). Block 8 says that n AND (n − 1) is n with its lowest 1 switched off. If n has a single 1, switching it off leaves nothing, which is 0. If n has two or more, a 1 is left, so the answer is not 0. And n = 0 has no 1 at all, which is why the test needs n > 0 as well. In symbols: n AND (n − 1) = n − 2<sup>p</sup>, which is 0 exactly when n = 2<sup>p</sup>.
:::

::: breaks
**Breaks when the check `n > 0` is left out.** Without it, 0 passes, and so does the smallest Java `int`. Java keeps −2,147,483,648 in a box where the top place is the only 1, so switching it off leaves 0 (Block 8), and the test calls a negative number a power of two. Python has no top place, so for it the smallest Java `int` fails the test, by luck.
:::

::: newjava
`%b` in `String.format` writes a `boolean` as `true` or `false`, and `%-5b` pads it with spaces on the right to 5 places: the `-` means "pad on the right". Python writes `True` and `False`. In `{slip(n)!s:<5}` the `!s` turns the value into text and the `<5` pads it on the right to 5 places.
:::

```java ex=b09c diff
static boolean slip(int n) {
    return (n & (n - 1)) == 0;                  // slip: no n > 0
}

static boolean right(int n) {
    return n > 0 && (n & (n - 1)) == 0;
}

public static void main(String[] args) {
    int[] tests = {0, 1, 6, -2147483648};
    for (int n : tests) {
        System.out.print(String.format("%11d  slip says %-5b", n, slip(n)));
        System.out.println(String.format("  right says %b", right(n)));
    }
}
```
```python ex=b09c diff
def slip(n):
    return (n & (n - 1)) == 0                   # slip: no n > 0

def right(n):
    return n > 0 and (n & (n - 1)) == 0

for n in [0, 1, 6, -2147483648]:
    print(f"{n:11d}  slip says {slip(n)!s:<5}", end="")
    print(f"  right says {right(n)}")
```

**A second trap, only in Java: the brackets are needed.** The sign `==` binds *tighter* than `&` in Java, so `n & (n - 1) == 0` is read as `n & ((n - 1) == 0)`, which asks for an AND between a number and a yes-or-no value. Java refuses to compile it. Python does the opposite: there `&` binds tighter than `==`, so the same line means what you meant.

```java ex=b09d expect=compile-error diff
int n = 8;
boolean answer = n & (n - 1) == 0;              // read as n & ((n - 1) == 0)
```
```python ex=b09d diff
n = 8
answer = n & (n - 1) == 0                       # read as (n & (n - 1)) == 0
print(answer)
```

The safe habit in both languages is to put brackets around the AND: `(n & (n - 1)) == 0`.

**What it costs.** One subtraction, one AND and two comparisons: a handful of steps, whatever the size of n (Axiom 27). The halving loop takes up to 30 rounds for a positive `int` (the table above: 30 for 2<sup>30</sup>). In symbols: trick T(n) = 4, loop T(n) = log<sub>2</sub> n at the most.

::: keep
**Keep:** `n > 0 && (n & (n - 1)) == 0`, with the brackets. **Derive:** a power of two has exactly one 1 bit, and `n & (n - 1)` switches one 1 off (Block 8). **Watch:** the `n > 0` part, and in Java the brackets around the AND.
:::

::: later
**Problem 15** (*Power of Two*, next edition) is this block, with the loop as the slower cousin. **Problem 10** (*Power of Three*) asked the same question for 3, where there is no such bit pattern, which is why it needed division and a loop.
:::

```java ex=b09z hidden
//@borrow clearlowest

static boolean byLoop(int n) {
    if (n <= 0) {
        return false;
    }
    while (n % 2 == 0) {
        n = n / 2;
    }
    return n == 1;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = -5000; n <= 200000; n++) {
        boolean trick = n > 0 && clearLowest(n) == 0;
        ok = ok && trick == byLoop(n) && trick == (n > 0 && Integer.bitCount(n) == 1);
    }
    for (int k = 0; k <= 30; k++) {
        int p = 1 << k;
        ok = ok && byLoop(p) && p > 0 && clearLowest(p) == 0;
        ok = ok && (k == 0 || !byLoop(p + 1));                  // p + 1 is odd and above 1
    }
    ok = ok && !byLoop(Integer.MIN_VALUE) && !byLoop(Integer.MAX_VALUE);
    ok = ok && clearLowest(Integer.MIN_VALUE) == 0;           // the slip passes the smallest int
    ok = ok && clearLowest(0) == 0;                             // and 0
    ok = ok && (8 & 7) == 0 && (6 & 5) == 4;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b09z hidden
#@borrow clearlowest

def by_loop(n):
    if n <= 0:
        return False
    while n % 2 == 0:
        n = n // 2
    return n == 1

ok = True
for n in range(-5000, 200001):
    trick = n > 0 and clear_lowest(n) == 0
    ok = ok and trick == by_loop(n) and trick == (n > 0 and bin(n).count("1") == 1)
for k in range(31):
    p = 1 << k
    ok = ok and by_loop(p) and clear_lowest(p) == 0
ok = ok and not by_loop(-2147483648) and not by_loop(2147483647)
ok = ok and clear_lowest(-2147483648) == -4294967296 and clear_lowest(0) == 0
ok = ok and (8 & 7) == 0 and (6 & 5) == 4
print("OK" if ok else "FAILED")
```

::: answer
**(b).** The number 0 has no 1 bit at all, so clearing "its lowest 1" changes nothing and the test gives 0: a wrong yes. For the smallest Java `int`, the subtraction n − 1 wraps round to the largest `int` (Axiom 10), the AND of the two is 0, and the test wrongly says yes again. The Java program on this card prints `true` for the slip on 0 and on −2147483648, while the right test, with `n > 0`, says `false` for both. Python's whole numbers do not wrap, so its slip says `False` for −2147483648.
:::

@@block 10 doubling "Binary doubling" I-L0038 "Doubling reaches far in few steps, and doubling plus halving multiplies with nothing but adding." needs=ax:add,ax:positional,ax:basetwo,ax:repeat,bl:evenodd

::: guess title="How many rounds?"
To multiply 13 × 7 with only halving, doubling and adding, each round halves the 13 (dropping the remainder: 13, 6, 3, 1, …), doubles the 7, and adds the doubled number to the total whenever the half is odd. How many rounds does it take before the half reaches 0?<br>
(a) 2<br>
(b) 4<br>
(c) 13<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Doubling is the quickest way to grow. Start at 1 and double: 1, 2, 4, 8, 16. After k doublings you stand at 2<sup>k</sup> (Axiom 9). Twenty doublings pass a million; thirty pass a billion. This block has two jobs for doubling. The first is *reaching* a big number in few steps. The second is *multiplying* with only adding, halving and doubling, which is the table of the Rhind papyrus from Axiom 4 turned into a loop.

**First job: reach a number by doubling.** The loop below doubles `value` until it is at least the target, and counts the rounds. Counting up by ones would take as many rounds as the target itself.

In symbols: after k doublings the value is 2<sup>k</sup>. The loop stops at the first k with 2<sup>k</sup> ≥ target, so k is about log<sub>2</sub> of the target (maths shelf card M2).

```java ex=b10a
public static void main(String[] args) {
    int[] targets = {10, 1000, 1000000, 1000000000};
    System.out.println("    target  doublings  value reached");
    for (int target : targets) {
        int value = 1;
        int rounds = 0;
        while (value < target) {
            value = value * 2;                  // double
            rounds = rounds + 1;
        }
        System.out.println(String.format("%10d %10d %14d", target, rounds, value));
    }
}
```
```python ex=b10a
targets = [10, 1000, 1000000, 1000000000]
print("    target  doublings  value reached")
for target in targets:
    value = 1
    rounds = 0
    while value < target:
        value = value * 2                       # double
        rounds = rounds + 1
    print(f"{target:10d} {rounds:10d} {value:14d}")
```

**Watch it run.** Ten needs 4 doublings (you reach 16), a thousand needs 10 (1,024), a million needs 20 (1,048,576) and a billion needs 30 (1,073,741,824). The last row is 2<sup>30</sup>, the number of Axiom 9 that is "about a billion". Counting up would have taken 10, then 1,000, then 1,000,000, then 1,000,000,000 rounds.

**Second job: multiply by doubling and halving.** To work out a × b, keep two numbers. The right one starts as b and is *doubled* every round: b, 2b, 4b, 8b. The left one starts as a and is *halved* every round, dropping the remainder: a, a ÷ 2, and so on, until it reaches 0. In every round where the left number is odd, add the right number to the total. Here is 13 × 7:

| half of 13 | double of 7 | odd? | total so far |
|--:|--:|:--:|--:|
| 13 | 7 | yes | 7 |
| 6 | 14 | no | 7 |
| 3 | 28 | yes | 35 |
| 1 | 56 | yes | 91 |

The picked numbers are 7, 28 and 56, and 7 + 28 + 56 = 91 = 13 × 7. This is exactly the table of Axiom 4, where you picked the rows by eye so that the left numbers added up to the multiplier (1 + 4 + 8 = 13). Here the odd test does the picking.

In symbols: 13 = 1101 in base two = 8 + 4 + 1, so 13 × 7 = (8 + 4 + 1) × 7 = 56 + 28 + 7 = 91.

**The code.** `multiply` is that table as a loop. The test "is the left number odd?" is the helper `isEven` copied from Block 2, and `yesNo` is copied from Block 2 too. With `trace` set to true the function prints one table row per round.

```java ex=b10b
//@borrow iseven
//@borrow yesno

static int multiply(int a, int b, boolean trace) {
    int total = 0;
    while (a > 0) {
        boolean picked = !isEven(a);            // a is odd: pick this row
        if (picked) {
            total = total + b;
        }
        if (trace) {
            System.out.print(String.format("%6d %7d", a, b));
            System.out.println(String.format("  %-6s %6d", yesNo(picked), total));
        }
        a = a / 2;                              // halve, dropping the remainder
        b = b + b;                              // double
    }
    return total;
}

public static void main(String[] args) {
    System.out.println("  half  double  picked  total");
    System.out.println("13 x 7 = " + multiply(13, 7, true));
    System.out.println("7 x 7 = " + multiply(7, 7, false));
    System.out.println("12345 x 6789 = " + multiply(12345, 6789, false));
    System.out.println("the machine says " + 12345 * 6789);
}
```
```python ex=b10b
#@borrow iseven
#@borrow yesno

def multiply(a, b, trace):
    total = 0
    while a > 0:
        picked = not is_even(a)                 # a is odd: pick this row
        if picked:
            total = total + b
        if trace:
            print(f"{a:6d} {b:7d}", end="")
            print(f"  {yes_no(picked):<6} {total:6d}")
        a = a // 2                              # halve, dropping the remainder
        b = b + b                               # double
    return total

print("  half  double  picked  total")
print("13 x 7 =", multiply(13, 7, True))
print("7 x 7 =", multiply(7, 7, False))
print("12345 x 6789 =", multiply(12345, 6789, False))
print("the machine says", 12345 * 6789)
```

**Watch it run.** The table prints the four rows. 13 is odd, so pick 7. Halve 13 to 6, double 7 to 14: 6 is even, so skip it. Next 3 is odd, so pick 28, and the total is 35. Then 1 is odd, so pick 56, and the total is 91. Halving 1 gives 0 and the loop stops. The next lines check 7 × 7 = 49 (all three rows picked: 7 + 14 + 28, the table of Axiom 4) and a bigger product, 12,345 × 6,789 = 83,810,205, which the machine's own multiplication agrees with.

::: logic
**Derive it: the distributive law plus base two.** Write a in base two, with bits a<sub>0</sub> (the last), a<sub>1</sub>, a<sub>2</sub> and so on, so that a = a<sub>0</sub> + 2a<sub>1</sub> + 4a<sub>2</sub> + … (Axiom 8). By the distributive law (Axiom 5), a × b = a<sub>0</sub>b + a<sub>1</sub>(2b) + a<sub>2</sub>(4b) + …, and that is a sum of the *doubled* values 2<sup>i</sup>b, each one kept or left out depending on the bit a<sub>i</sub>. The right column of the table is exactly the row of values 2<sup>i</sup>b. The left column tells you the bits: halving drops the last bit (Axiom 9 slid the digits right), so in round i the left number is a with its i lowest bits gone, and whether it is odd is the bit a<sub>i</sub> (Block 2). So the picked rows are the ones with a 1 bit. In symbols: a × b = the sum, over the bits with a<sub>i</sub> = 1, of 2<sup>i</sup> × b.
:::

::: peek
**On the chip, halving and doubling are shifts.** Halving drops the last bit and doubling slides the bits left, so a chip does both by shifting (Axiom 18): `a >> 1` halves a, `b << 1` doubles b, and `(a & 1) == 1` is the odd test. The loop above is therefore a loop of shifts and adds, and this is the way a simple multiplier circuit works. That is why the block has *binary* in its name.
:::

::: breaks
**Three ways the loop goes wrong.** (1) Double *before* adding: the first row then adds 14 instead of 7, and every picked row is twice too big, so 13 × 7 comes out as 182. (2) Give it a negative left number: `while (a > 0)` never runs, so −3 × 5 comes out as 0 instead of −15. (3) Multiply two numbers whose product does not fit the box: 100,000 × 100,000 is 10,000,000,000, which is past the top of a Java `int` (Axiom 10), so Java wraps and Python does not.
:::

```java ex=b10c diff
static int multiply(int a, int b, boolean doubleFirst) {
    int total = 0;
    while (a > 0) {
        if (doubleFirst) {
            b = b + b;                          // slip: double before the add
        }
        if (a % 2 == 1) {
            total = total + b;
        }
        a = a / 2;
        if (!doubleFirst) {
            b = b + b;                          // right: double after the add
        }
    }
    return total;
}

public static void main(String[] args) {
    System.out.println("13 x 7, right:  " + multiply(13, 7, false));
    System.out.println("13 x 7, slip:   " + multiply(13, 7, true));
    System.out.println("-3 x 5:         " + multiply(-3, 5, false));
    System.out.println("100000 x 100000: " + multiply(100000, 100000, false));
}
```
```python ex=b10c diff
def multiply(a, b, double_first):
    total = 0
    while a > 0:
        if double_first:
            b = b + b                           # slip: double before the add
        if a % 2 == 1:
            total = total + b
        a = a // 2
        if not double_first:
            b = b + b                           # right: double after the add
    return total

print("13 x 7, right: ", multiply(13, 7, False))
print("13 x 7, slip:  ", multiply(13, 7, True))
print("-3 x 5:        ", multiply(-3, 5, False))
print("100000 x 100000:", multiply(100000, 100000, False))
```

**What it costs.** One round for each bit of the left number: about log<sub>2</sub> a + 1 rounds, each doing a few steps (Axiom 27). For a = 1,000,000 that is 20 rounds, where adding b a million times would take 1,000,000. In symbols: T(a) is about log<sub>2</sub> a.

::: keep
**Keep:** to multiply a × b, double b and halve a each round, and add b into the total when a is odd. To reach a big number, double. **Derive:** why it works, from a's bits and the distributive law (Axiom 5). **Watch:** add before you double; start the total at 0; the answer must fit the box.
:::

::: later
**Problem 19** (*Pow(x, n)*, next edition) is this block with multiplication in place of addition: it *squares* the base instead of doubling it, and multiplies the answer by the base instead of adding it, whenever the exponent is odd. **Problem 14** (*Number Complement*) used a doubling `bit` by hand in its "Breaks when" box.
:::

```java ex=b10z hidden
static int multiply(int a, int b) {
    int total = 0;
    while (a > 0) {
        if (a % 2 == 1) {
            total = total + b;
        }
        a = a / 2;
        b = b + b;
    }
    return total;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = 0; a <= 1500; a++) {
        for (int b = 0; b <= 300; b++) {
            ok = ok && multiply(a, b) == a * b;
        }
    }
    ok = ok && multiply(12345, 6789) == 83810205 && multiply(7, 7) == 49 && multiply(13, 7) == 91;
    ok = ok && multiply(100000, 100000) == 1410065408 && multiply(-3, 5) == 0;
    int rounds = 0;
    for (int value = 1; value < 1000000; value = value * 2) {
        rounds = rounds + 1;
    }
    ok = ok && rounds == 20;
    rounds = 0;
    for (int value = 1; value < 1000000000; value = value * 2) {
        rounds = rounds + 1;
    }
    ok = ok && rounds == 30 && 1 << 30 == 1073741824;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b10z hidden
def multiply(a, b):
    total = 0
    while a > 0:
        if a % 2 == 1:
            total = total + b
        a = a // 2
        b = b + b
    return total

ok = True
for a in range(0, 1501):
    for b in range(0, 301):
        ok = ok and multiply(a, b) == a * b
ok = ok and multiply(12345, 6789) == 83810205 and multiply(7, 7) == 49 and multiply(13, 7) == 91
ok = ok and multiply(100000, 100000) == 10000000000 and multiply(-3, 5) == 0
rounds = 0
value = 1
while value < 1000000:
    value = value * 2
    rounds = rounds + 1
ok = ok and rounds == 20
rounds = 0
value = 1
while value < 1000000000:
    value = value * 2
    rounds = rounds + 1
ok = ok and rounds == 30 and value == 1073741824
print("OK" if ok else "FAILED")
```

::: answer
**(b), 4.** The halves run 13, 6, 3, 1 and then 0: four rounds, one for each bit of 13 = 1101 in binary. The program on this card prints the four rows, picks the rows whose half is odd, which add 7, 28 and 56, and ends with `13 x 7 = 91`. A loop that simply added 7 thirteen times would take 13 rounds. The halving loop takes about as many rounds as the number has bits.

In symbols: 13 = 1 + 4 + 8, so 13 × 7 = 1 × 7 + 4 × 7 + 8 × 7 = 7 + 28 + 56 = 91.
:::

@@block 11 refine "Guess and refine" I-L0039 "Keep a guess, test it, and let the test tell you how to guess better, until the answer is good enough or there is no room left." needs=ax:repeat,ax:compare,ax:stop,ax:divide,ax:fixedwidth

::: guess title="How fast does it settle?"
A guess for the square root of 2 starts at 1.0. In every round the guess is replaced by the middle of two numbers: the guess itself and 2 ÷ guess. After how many rounds is the guess as close to the true root as a decimal number can get?<br>
(a) 5<br>
(b) 50<br>
(c) a million<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Some answers cannot be worked out in one step but are easy to *check*. Guess, check the guess, and use the check to guess better. Repeat. The check must say more than "wrong": it must say *which way* to go. Two jobs fit this shape, and both are in this block:

- **Narrowing a range.** "I am thinking of a number from 1 to 100." Every guess is answered "too low", "too high" or "right". The best guess is always the middle, because whatever the answer, half of the possible numbers disappear.
- **Improving a number.** To find the square root of 2, start from any guess and improve it with a rule. Every round the guess gets closer.

**First job: the guessing game.** Keep two numbers, `low` and `high`, for the smallest and the biggest number that can still be the secret. Guess the middle, `mid`. If it is too low, everything up to and including `mid` is ruled out, so `low` becomes `mid + 1`. If it is too high, `high` becomes `mid - 1`. Stop when the guess is right, or when `low` has passed `high`, which means that no number is left.

In symbols: mid = (low + high) ÷ 2 (Axiom 7). Each guess keeps at most half of the numbers that were possible, so after k guesses at most N ÷ 2<sup>k</sup> remain. The game must end once 2<sup>k</sup> is more than N. For N = 100 that is k = 7, because 2<sup>7</sup> = 128 is more than 100 and 2<sup>6</sup> = 64 is not.

@@fig narrow 73 1 100 | The secret is 73. The bar is the range of numbers still possible, the thick mark is the guess. Each round the bar is cut to the half that can still hold the secret: 100, 50, 24, 12, 6, 3 numbers possible, and the sixth guess is right.

**The code.** The function `guess` plays the game against a secret. With `show` set to true it prints one table row for each guess. The loop stops on its own (Axiom 21): either by returning when the guess is right, or because `low <= high` is no longer true.

```java ex=b11a
static int guess(int secret, int low, int high, boolean show) {
    int guesses = 0;
    while (low <= high) {
        int mid = (low + high) / 2;             // guess the middle
        guesses = guesses + 1;
        String verdict = "right";
        if (mid < secret) {
            verdict = "too low";
        } else if (mid > secret) {
            verdict = "too high";
        }
        if (show) {
            System.out.print(String.format("%6d %5d %5d %5d", guesses, low, high, mid));
            System.out.println("   " + verdict);
        }
        if (mid == secret) {
            return guesses;                     // found it
        } else if (mid < secret) {
            low = mid + 1;                      // mid and below are ruled out
        } else {
            high = mid - 1;                     // mid and above are ruled out
        }
    }
    return -1;                                  // nothing left: not in the range
}

public static void main(String[] args) {
    System.out.println(" guess   low  high   mid");
    System.out.println("found 73 in " + guess(73, 1, 100, true) + " guesses");
    int most = 0;
    int total = 0;
    for (int secret = 1; secret <= 100; secret++) {
        int g = guess(secret, 1, 100, false);
        total = total + g;
        most = Math.max(most, g);
    }
    System.out.print("all 100 secrets: at most " + most + " guesses, ");
    System.out.println(total + " in all");
}
```
```python ex=b11a
def guess(secret, low, high, show):
    guesses = 0
    while low <= high:
        mid = (low + high) // 2                 # guess the middle
        guesses = guesses + 1
        verdict = "right"
        if mid < secret:
            verdict = "too low"
        elif mid > secret:
            verdict = "too high"
        if show:
            print(f"{guesses:6d} {low:5d} {high:5d} {mid:5d}", end="")
            print("   " + verdict)
        if mid == secret:
            return guesses                      # found it
        elif mid < secret:
            low = mid + 1                       # mid and below are ruled out
        else:
            high = mid - 1                      # mid and above are ruled out
    return -1                                   # nothing left: not in the range

print(" guess   low  high   mid")
print("found 73 in", guess(73, 1, 100, True), "guesses")
most = 0
total = 0
for secret in range(1, 101):
    g = guess(secret, 1, 100, False)
    total = total + g
    most = max(most, g)
print("all 100 secrets:", "at most", most, "guesses,", total, "in all")
```

**Watch it run.** The table is the picture above in numbers. The first guess is 50, which is too low, so everything up to 50 goes and `low` becomes 51. The second guess is 75, too high, so `high` becomes 74. Then 62, 68 and 71 are all too low, and the range shrinks to 72 to 74. The sixth guess is the middle of that, 73, and it is right. The last line plays the game for every secret from 1 to 100: the most it ever took was 7 guesses, exactly the 7 that the maths promised, and 580 guesses in all, which is 5.8 on average.

**Second job: improve a number.** Now the guess is a *number* and the check is a *calculation*. To find the square root of 2, the number whose square is 2, start from a guess `g`. Look at `g` and at `2 / g`. Their product is exactly 2. So if `g` is too small, `2 / g` is too big, and the other way round: the true root always lies between the two. Their average is a better guess. Repeat.

In symbols: g<sub>next</sub> = (g + 2 ÷ g) ÷ 2. For the square root of any positive number a, use g<sub>next</sub> = (g + a ÷ g) ÷ 2.

```java ex=b11b
public static void main(String[] args) {
    double guess = 1.0;                         // a first guess for the root of 2
    double root = Math.sqrt(2);                 // the machine's own answer, to compare
    System.out.println("round  guess              square of guess    error");
    for (int step = 0; step <= 5; step++) {
        double square = guess * guess;
        System.out.print(String.format("%5d  %.15f  %.15f", step, guess, square));
        System.out.println(String.format("  %.1e", Math.abs(guess - root)));
        // the root lies between guess and 2 / guess: take the middle of the two
        guess = (guess + 2 / guess) / 2;
    }
}
```
```python ex=b11b
import math

guess = 1.0                                     # a first guess for the root of 2
root = math.sqrt(2)                             # the machine's own answer, to compare
print("round  guess              square of guess    error")
for step in range(6):
    square = guess * guess
    print(f"{step:5d}  {guess:.15f}  {square:.15f}", end="")
    print(f"  {abs(guess - root):.1e}")
    # the root lies between guess and 2 / guess: take the middle of the two
    guess = (guess + 2 / guess) / 2
```

::: newjava
`Math.sqrt(x)` is the machine's square root of `x`; Python's twin is `math.sqrt(x)`, after `import math` at the top. `Math.abs(x)` is the size of `x` without its sign, and Python's is `abs(x)`. In the format `%.1e` the `e` means scientific form, so 8.6e-02 is 8.6 × 10<sup>−2</sup>; Python's `:.1e` does the same.
:::

**Watch it run.** The guess goes 1, 1.5, 1.41666…, 1.414215…, and by round 4 it agrees with the machine's answer to eleven places. Look at the last column, the error. It goes 4.1e-01, 8.6e-02, 2.5e-03, 2.1e-06, 1.6e-12. From round 1 on, each error is about a third of the square of the one before: 0.086 squared is about 0.0074, and a third of that is 0.0025, the next error. So the number of correct digits roughly doubles every round, which is far faster than the guessing game, where the range only halves. Round 5 reaches the limit of what a `double` can hold (Axiom 11), an error of about 2.2e-16, and no further round can improve it.

::: logic
**Derive it: why the check tells you the way.** In the game, the check (`mid` against `secret`) says whether the secret is above or below `mid`, so half of the range is thrown away *for certain*. That is the whole reason it works: a check that points the way lets you discard a whole region at once. In the second job the check is the product: g × (2 ÷ g) = 2 for every g, so g and 2 ÷ g always stand on opposite sides of the root (or are the root), and the root is trapped between them. Taking the middle of the trapped interval is a better guess, the same idea as taking the middle of the range in the game. In symbols: if g < √2 then 2 ÷ g > √2, and if g > √2 then 2 ÷ g < √2.
:::

::: peek
**Training a model is guess and refine.** A model starts with a guess for its numbers, measures how wrong it is, nudges the numbers to be less wrong, and repeats. That is the loop of the peek in Axiom 20. The nudge there is a small step instead of a halving, but the shape is the same: guess, check, use the check to improve.
:::

::: breaks
**Three slips in the guessing loop.** (1) Writing `low < high` instead of `low <= high` stops the loop while one number is still left, and that number is never tested. (2) Writing `low = mid` instead of `low = mid + 1` rules nothing out when `low` and `high` are neighbours, so the loop repeats the same guess for ever. The example below stops it after 12 rounds. (3) Computing the middle as `(low + high) / 2` can overflow (next example).
:::

```java ex=b11c
static int right(int secret) {
    int low = 1;
    int high = 100;
    int guesses = 0;
    while (low <= high) {
        int mid = (low + high) / 2;
        guesses = guesses + 1;
        if (mid == secret) {
            return guesses;
        } else if (mid < secret) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return -1;
}

static int slipLess(int secret) {
    int low = 1;
    int high = 100;
    int guesses = 0;
    while (low < high) {                        // slip: stops with one number left
        int mid = (low + high) / 2;
        guesses = guesses + 1;
        if (mid == secret) {
            return guesses;
        } else if (mid < secret) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return -1;
}

static int slipStuck(int secret) {
    int low = 1;
    int high = 100;
    int guesses = 0;
    while (low <= high && guesses < 12) {       // a guard of 12 rounds
        int mid = (low + high) / 2;
        guesses = guesses + 1;
        if (mid == secret) {
            return guesses;
        } else if (mid < secret) {
            low = mid;                          // slip: forgets the + 1
        } else {
            high = mid - 1;
        }
    }
    return -2;                                  // still guessing after 12 rounds
}

public static void main(String[] args) {
    int failures = 0;
    int first = 0;
    for (int secret = 1; secret <= 100; secret++) {
        if (slipLess(secret) == -1) {
            failures = failures + 1;
            if (first == 0) {
                first = secret;
            }
        }
    }
    System.out.print("slip low < high: not found for " + failures);
    System.out.println(" of 100 secrets");
    System.out.print("the first is " + first + ": right takes " + right(first));
    System.out.println(" guesses, the slip says " + slipLess(first));
    System.out.print("slip low = mid, secret 100: " + slipStuck(100));
    System.out.println("  (-2: still guessing after 12 rounds)");
}
```
```python ex=b11c
def right(secret):
    low = 1
    high = 100
    guesses = 0
    while low <= high:
        mid = (low + high) // 2
        guesses = guesses + 1
        if mid == secret:
            return guesses
        elif mid < secret:
            low = mid + 1
        else:
            high = mid - 1
    return -1

def slip_less(secret):
    low = 1
    high = 100
    guesses = 0
    while low < high:                           # slip: stops with one number left
        mid = (low + high) // 2
        guesses = guesses + 1
        if mid == secret:
            return guesses
        elif mid < secret:
            low = mid + 1
        else:
            high = mid - 1
    return -1

def slip_stuck(secret):
    low = 1
    high = 100
    guesses = 0
    while low <= high and guesses < 12:         # a guard of 12 rounds
        mid = (low + high) // 2
        guesses = guesses + 1
        if mid == secret:
            return guesses
        elif mid < secret:
            low = mid                           # slip: forgets the + 1
        else:
            high = mid - 1
    return -2                                   # still guessing after 12 rounds

failures = 0
first = 0
for secret in range(1, 101):
    if slip_less(secret) == -1:
        failures = failures + 1
        if first == 0:
            first = secret
print("slip low < high: not found for", failures, "of 100 secrets")
print("the first is " + str(first) + ": right takes", right(first), end="")
print(" guesses, the slip says", slip_less(first))
print("slip low = mid, secret 100:", slip_stuck(100), end="")
print("  (-2: still guessing after 12 rounds)")
```

**The overflow slip.** In a Java `int` the sum `low + high` can pass 2,147,483,647 even when both numbers are well inside the box. Then the middle comes out negative, and the guess lands outside the range. The safe way is to start from `low` and add half the distance: `low + (high - low) / 2`. Both give the same answer whenever there is no overflow.

```java ex=b11d diff
int low = 1500000000;
int high = 2000000000;
System.out.println("low + high           = " + (low + high));
System.out.println("slip (low+high)/2    = " + (low + high) / 2);
System.out.println("safe low+(high-low)/2 = " + (low + (high - low) / 2));
```
```python ex=b11d diff
low = 1500000000
high = 2000000000
print("low + high           =", low + high)
print("slip (low+high)/2    =", (low + high) // 2)
print("safe low+(high-low)/2 =", low + (high - low) // 2)
```

**What it costs.** The guessing game takes at most k guesses, where 2<sup>k</sup> is more than the number N of possible secrets: 7 for 100, 20 for a million, and 31 for every positive `int` (Axiom 27). Going through them one by one would take up to N guesses. The improving job gains digits fast: in the run above, 11 correct places after 4 rounds. In symbols: T(N) is about log<sub>2</sub> N.

::: keep
**Keep:** keep a range `low` to `high` that surely holds the answer; test the middle; throw away the half that cannot hold it; stop when found, or when `low > high`. For a number, replace a guess with the average of the guess and what it ought to be. **Derive:** why at most log<sub>2</sub> N guesses (each halves the range), and why `mid + 1` and `mid - 1` (the middle itself has just been tested). **Watch:** `<=` in the loop test, the `+ 1` and `- 1`, and `low + (high - low) / 2`.
:::

::: later
**Problem 20** (*Sqrt(x)*, next edition) finds the biggest whole number whose square is at most x. It is this guessing game, played on the whole numbers from 0 to x, with the question "is mid × mid too big?". The second job above is the way to get many digits of a root when the answer is not a whole number.
:::

```java ex=b11z hidden
static int guess(int secret, int low, int high) {
    int guesses = 0;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        guesses = guesses + 1;
        if (mid == secret) {
            return guesses;
        } else if (mid < secret) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return -1;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 300; n++) {
        int k = 0;
        while ((1 << k) <= n) {
            k = k + 1;                          // k: the smallest with 2^k more than n
        }
        for (int secret = 1; secret <= n; secret++) {
            int g = guess(secret, 1, n);
            ok = ok && g >= 1 && g <= k;
        }
        ok = ok && guess(0, 1, n) == -1 && guess(n + 1, 1, n) == -1;
    }
    ok = ok && guess(2147483647, 1, 2147483647) >= 1 && guess(2147483647, 1, 2147483647) <= 31;
    ok = ok && guess(73, 1, 100) == 6;
    int most = 0;
    int total = 0;
    for (int secret = 1; secret <= 100; secret++) {
        int g = guess(secret, 1, 100);
        total = total + g;
        most = Math.max(most, g);
    }
    ok = ok && most == 7 && total == 580;
    double g = 1.0;
    for (int step = 0; step < 6; step++) {
        g = (g + 2 / g) / 2;
    }
    ok = ok && Math.abs(g - Math.sqrt(2)) < 1e-15;
    for (int a = 1; a <= 1000; a++) {
        double x = a;
        for (int step = 0; step < 40; step++) {
            x = (x + a / x) / 2;
        }
        ok = ok && Math.abs(x - Math.sqrt(a)) < 1e-9;
    }
    int low = 1500000000;
    int high = 2000000000;
    ok = ok && (low + high) / 2 == -397483648 && low + (high - low) / 2 == 1750000000;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=b11z hidden
import math

def guess(secret, low, high):
    guesses = 0
    while low <= high:
        mid = low + (high - low) // 2
        guesses = guesses + 1
        if mid == secret:
            return guesses
        elif mid < secret:
            low = mid + 1
        else:
            high = mid - 1
    return -1

ok = True
for n in range(1, 301):
    k = 0
    while (1 << k) <= n:
        k = k + 1                               # k: the smallest with 2^k more than n
    for secret in range(1, n + 1):
        g = guess(secret, 1, n)
        ok = ok and 1 <= g <= k
    ok = ok and guess(0, 1, n) == -1 and guess(n + 1, 1, n) == -1
ok = ok and 1 <= guess(2147483647, 1, 2147483647) <= 31
ok = ok and guess(73, 1, 100) == 6
gs = [guess(secret, 1, 100) for secret in range(1, 101)]
ok = ok and max(gs) == 7 and sum(gs) == 580
g = 1.0
for step in range(6):
    g = (g + 2 / g) / 2
ok = ok and abs(g - math.sqrt(2)) < 1e-15
for a in range(1, 1001):
    x = float(a)
    for step in range(40):
        x = (x + a / x) / 2
    ok = ok and abs(x - math.sqrt(a)) < 1e-9
low = 1500000000
high = 2000000000
ok = ok and (low + high) // 2 == 1750000000 and low + (high - low) // 2 == 1750000000
print("OK" if ok else "FAILED")
```

::: answer
**(a), 5.** Every round roughly doubles the number of correct digits. The error falls from 0.41 to 0.086, then 0.0025, then about 0.000002, then about 0.0000000000016, and then 2.2 × 10<sup>−16</sup>, which is the size of the last digit that a decimal number holds. The program on this card prints these six rows, for rounds 0 to 5.

In symbols: guess ← (guess + 2 ÷ guess) ÷ 2. From 1, that is (1 + 2) ÷ 2 = 1.5, then (1.5 + 1.3333…) ÷ 2 = 1.41666…, and so on.
:::

@@chapter blockshelf "The other 37 blocks of Layer 1" tan

The registry of the Atlas lists 49 blocks at this level, the level just above the axioms. The eleven cards of this part cover twelve of them, and these are the other 37. Each is a real block, made only from the axioms named in its row. None has a card of its own yet, so read this page as a map: it tells you what exists, so that when a problem leans on one of these you know it is a known idea and not something made up on the spot.

**How to read the tables.** *Block* is the name. The next column says in plain words what the block gives you. *Made from* names the axioms it stands on. *Problems* counts how many problems of the whole Atlas stand on the block, as the registry stood on 26 December 2026: a high number means you will meet it often. *Id* is the block's number in the registry, which links this page to the Atlas data.

### Holding things: rows, tables, sets and chains

| Block | In plain words | Made from | Problems | Id |
|---|---|---|--:|---|
| sort the row | Put a row in rising order with the library's sort, treated as a black box that takes about n log n compares. | compare, order is transitive, counting steps | 271 | <span class="nb">I-W0036</span> |
| direct-address table | When keys are small whole numbers or letters, use the key itself as the box number: one read finds the value. | numbered box, character code | 147 | <span class="nb">I-L0043</span> |
| grid of boxes | A row whose boxes each hold a row: an item is found with two numbers, the row and then the place in it. | numbered box, reference | 138 | <span class="nb">I-L0044</span> |
| scan the row | Visit the boxes of a row in order, first to last or last to first. | numbered box, repeat | 123 | <span class="nb">I-L0032</span> |
| index arithmetic | Box numbers are numbers, so where to read or write can be worked out: i + n, 2i, 2i + 1, n − 1 − i. | numbered box, add, multiply | 97 | <span class="nb">I-L0045</span> |
| bits as flags | Keep yes-or-no facts about a few items as the bits of one number, so the whole set fits in one box. | bitwise operations, positional notation | 83 | <span class="nb">I-W0030</span> |
| priority queue | A bag that always gives up its largest (or smallest) item first, used as a library black box. | compare, order is transitive, counting steps | 64 | <span class="nb">I-W0037</span> |
| sorted set | A set or map kept in key order; the smallest, the largest and the nearest key take about log n steps. | compare, order is transitive, counting steps | 43 | <span class="nb">I-W0039</span> |
| Union-find with path compression | Items in groups, each item pointing at a parent; the root names the group, and joining groups points one root at the other. | reference, numbered box, repeat | 38 | <span class="nb">I-A0321</span> |
| swap two boxes | Exchange the contents of two boxes by holding one value in a spare variable while the other is copied across. | variable, numbered box | 11 | <span class="nb">I-L0046</span> |
| linked node | One item that carries the address of the next, so a chain can grow without its items sitting side by side. | reference, numbered box | 3 | <span class="nb">I-L0048</span> |

### Numbers, remainders and sums

| Block | In plain words | Made from | Problems | Id |
|---|---|---|--:|---|
| modular arithmetic | Sums and products leave a remainder that depends only on the remainders of the parts, so you may reduce at every step. | divide with remainder, distributive law | 112 | <span class="nb">I-L0030</span> |
| sum of 1 to n | 1 + 2 + … + n = n × (n + 1) ÷ 2: a run of whole numbers is summed in one step. | add, regroup and reorder, multiply | 35 | <span class="nb">I-W0005</span> |
| numbers with d digits | The whole numbers with exactly d digits run from 10<sup>d−1</sup> to 10<sup>d</sup> − 1, so a range can be counted in bands. | positional notation, subtract | 7 | <span class="nb">I-W0013</span> |
| Long division to decimal digits | Write a fraction as decimal digits: divide, multiply the remainder by ten, divide again, one digit per step. | divide with remainder, multiply, repeat | 2 | <span class="nb">I-W0040</span> |
| geometric series | 1 + k + k<sup>2</sup> + … + k<sup>m</sup> = (k<sup>m+1</sup> − 1) ÷ (k − 1); in base k it is written as m + 1 ones. | multiply, subtract, distributive law, positional notation | 1 | <span class="nb">I-W0024</span> |
| Polynomial hashing | Turn a sequence into one number by treating its items as digits in a big base, then take the remainder by a big prime. | positional notation, multiply, add, divide with remainder | 0 | <span class="nb">I-A0662</span> |

### Bits

| Block | In plain words | Made from | Problems | Id |
|---|---|---|--:|---|
| xor cancels itself | x XOR x = 0 and x XOR 0 = x, so in a long XOR every value that appears twice disappears. | bitwise operations, regroup and reorder | 10 | <span class="nb">I-L0058</span> |
| Gray code generation | List all n-bit numbers so that neighbours differ in exactly one bit: take each i XOR (i shifted right by one). | bitwise operations, repeat | 1 | <span class="nb">I-A0573</span> |
| Gray code math | The Gray code of n is n XOR (n shifted right by one); undo it by XOR-ing all the right shifts of the code. | bitwise operations, positional notation | 1 | <span class="nb">I-A0772</span> |
| Reverse bits | Mirror the bits of a fixed-width number: move the lowest bit of the input onto the answer from the right, once for each place. | bitwise operations, repeat, positional notation | 1 | <span class="nb">I-A0807</span> |
| Bitwise AND of range | The AND of every number in a range keeps only the leading bits that both ends share. | bitwise operations, repeat | 1 | <span class="nb">I-A0812</span> |

### Reasoning, searching and counting

| Block | In plain words | Made from | Problems | Id |
|---|---|---|--:|---|
| intervals overlap | Two stretches on a line share a point exactly when neither ends before the other begins. | compare, boolean logic | 10 | <span class="nb">I-W0018</span> |
| recursion | A procedure that solves a problem by calling itself on smaller versions of it, until a case is small enough to answer at once. | call, branch, induction | 9 | <span class="nb">I-W0017</span> |
| monotone predicate | A yes-or-no test along an ordered range that says no up to one point and yes after it, never flipping back; a search finds the flip. | order is transitive, boolean logic | 8 | <span class="nb">I-L0057</span> |
| Inclusion-exclusion | The size of a union is the sum of the sizes, minus the pair overlaps, plus the triple overlaps, and so on with alternating signs. | add, subtract, boolean logic | 7 | <span class="nb">I-A0765</span> |
| pair largest with largest | To make a sum of products as large as possible, pair the largest with the largest, the next with the next, and so on. | distributive law, multiply, compare | 4 | <span class="nb">I-W0031</span> |
| amortized cost | Some steps are slow, but each item can be handled only a fixed number of times, so the average step stays cheap. | counting steps, regroup and reorder | 2 | <span class="nb">I-L0059</span> |
| Nim game theory | In the game Nim the player to move loses exactly when the XOR of all pile sizes is zero. | bitwise operations, regroup and reorder, induction | 2 | <span class="nb">I-A0512</span> |
| Rejection sampling | Get a fair choice from an awkward set by drawing from a bigger, easy set and trying again whenever the draw misses. | repeat, branch, divide with remainder | 2 | <span class="nb">I-A0953</span> |
| Intersection of two lists | Find where two linked lists join: walk both, and send each walker to the other list's start when it runs out. | reference, repeat, compare | 2 | <span class="nb">I-A0135</span> |
| Gradient descent | Step downhill from a guess to find a low point of a smooth cost, and shrink the step when a move no longer helps. | floating-point number, repeat, compare | 1 | <span class="nb">I-A0981</span> |

### Shapes and distances

| Block | In plain words | Made from | Problems | Id |
|---|---|---|--:|---|
| Manhattan distance by sum and difference | The grid distance of two points is the larger of the gaps in x + y and in x − y. | add, subtract, compare | 8 | <span class="nb">I-W0025</span> |
| lines through a square | Two squares of a board share a row, a column or a diagonal when a coordinate gap is zero or the two gaps are equal in size. | subtract, compare, boolean logic | 3 | <span class="nb">I-W0011</span> |
| Pythagorean theorem | In a right triangle the long side squared is the sum of the squares of the other two sides. | multiply, add | 3 | <span class="nb">I-W0019</span> |
| law of cosines | In any triangle the sides fix every angle: cos A = (b<sup>2</sup> + c<sup>2</sup> − a<sup>2</sup>) ÷ 2bc. | multiply, subtract, floating-point number | 1 | <span class="nb">I-W0014</span> |
| Polygon area (shoelace) | The area of a polygon from its corner coordinates: add the cross products of neighbouring corners and halve the absolute value. | multiply, subtract, add | 1 | <span class="nb">I-A0796</span> |

**What comes next for these.** When a problem needs one, the block gets a card in the same layout as the eleven before it: a picture, code in Java and Python, a derivation from the axioms, a "Breaks when", and the tan box on what to keep and what to derive. The blocks with the biggest counts come first: sorting a row, the direct-address table, the grid of boxes, scanning a row and modular arithmetic.
