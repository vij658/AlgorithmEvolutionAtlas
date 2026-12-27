<!-- V9 · 2026-12-26 20:03 CST -->
@@part layer1 "Layer 1: the building blocks" tan

The axioms are the smallest true ideas. A **block** is the next size up: a habit, made only of axioms and of earlier blocks, that turns up again and again. You have already used the first few of them, by hand and without a name, in the fourteen problems of the last part. Here each block gets a name, a picture, code you can paste, and the reasons it works.

**An order that never looks forward.** A block may use the axioms and the blocks before it, and nothing else. The line under each title says exactly which. So a card is never a puzzle that needs a later card to solve.

| # | Block | Made from | Used again in |
|---|---|---|---|
| 1 | Accumulator | variable, repeat, add, compare | Problems 16, 19 |
| 2 | Even or odd | divide with remainder, base two, bitwise operations | Problem 19 |
| 3 | Divisibility | divide with remainder, even or odd | Problem 15 |
| 4 | How many fit, and round up | divide with remainder, add, subtract | Problem 8's cousins |
| 5 | Digit extraction | positional notation, divide, repeat | Problem 17 |
| 6 | Assemble from digits | positional notation, multiply, add | Problem 17 |
| 7 | Carry | add, divide, positional notation | Problem 18 |
| 8 | Lowest set bit trick | bitwise operations, subtract | Problems 15, 16 |
| 9 | Power of two check | lowest set bit trick | Problem 15 |
| 10 | Binary doubling | add, base two, repeat | Problem 19 |
| 11 | Guess and refine | repeat, compare, stop early | Problem 20 |

**How a block card is laid out.**

- **What it is** says the idea in plain words, with a picture. Every sentence of maths in English is said again *in symbols*.
- **The code** is Java and Python, the same plan in both, with the output the machine really printed.
- **Why it works** *derives* the block: each step names the axiom it stands on. If you forget a block, this is how you rebuild it.
- **Breaks when** shows a concrete failure and its real output.
- **Keep in your head, derive the rest** is the tan box at the end. It answers one question: of everything on this card, what is worth remembering, and what can you always work out again?

**What this edition covers, honestly.** The Atlas registry lists 49 blocks at this level. This edition writes the **11** that the twenty problems need, in full. The other 38 are real blocks, listed in one short table at the end of this part, but they have no card of their own yet.

@@block 1 accumulator "Accumulator" I-L0025 "A loop that keeps one small thing in its pocket from round to round." needs=ax:variable,ax:repeat,ax:add,ax:compare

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
**You have met this block already.** Problem 6 collected a list of words round by round, Problem 11 counted fives, and Problem 13 added up digits. **Block 5** uses it to add digits, **Problem 16** counts bits with it, and **Problem 19** multiplies as it goes. Whenever a problem says "how many", "how much in total" or "the best", look for an accumulator.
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

@@block 2 evenodd "Even or odd" I-L0026 "Every whole number is one of two kinds, and the remainder by two says which." needs=ax:divide,ax:basetwo,ax:bitwise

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
**Block 3** widens the question from "divides by 2" to "divides by d". **Problem 19** asks "is this bit of the exponent a 1?", which is exactly this block.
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

@@block 3 divisible "Divisibility" I-L0040 "A number is a multiple of d exactly when dividing by d leaves nothing over." needs=ax:divide,ax:compare,bl:evenodd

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

@@block 4 howmany "How many fit, and round up" I-W0012 "Two questions about boxes: how many full ones, and how many do I need." needs=ax:divide,ax:add,ax:subtract,ax:compare,bl:divisible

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

@@block 5 digits "Digit extraction" I-L0027 "Peel a number into its digits from the right, one remainder at a time." needs=ax:positional,ax:divide,ax:repeat,bl:accumulator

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
**Problem 13** was this block in any base. **Block 6** runs it backwards: it *builds* a number from digits. **Problem 17** (*Reverse Integer*) uses both at once, taking digits off one end and putting them on the other.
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

@@block 6 assemble "Assemble from digits" I-L0034 "Build a number from its digits, left to right: slide what you have one place left, then drop the digit in." needs=ax:positional,ax:multiply,ax:add,ax:repeat,bl:digits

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
**Problem 12** (*Excel Sheet Column Number*) was this block in base 26, with letters for digits. **Problem 17** (*Reverse Integer*) peels digits off one number with Block 5 and builds the reversed number with this line, and has to stop it *before* the box overflows.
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

@@block 7 carry "Carry" I-L0036 "A column holds one digit, so whatever overflows moves one place to the left." needs=ax:add,ax:divide,ax:positional,bl:digits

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
**Problem 18** (*Sum of Two Integers*) adds two numbers *without using `+`*. It does exactly the base-two column rule above, on all the columns at once: XOR gives every digit, AND moved one place left gives every carry, and the two are combined again until no carry is left.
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
