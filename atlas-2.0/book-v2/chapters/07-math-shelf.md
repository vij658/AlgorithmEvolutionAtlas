<!-- V9 · 2026-12-28 20:29 CST -->
@@part mathshelf "The maths shelf" yellow

The axioms are the rules everything else stands on. Beside them sits a small shelf of *maths tools* that programmers pick up again and again. Code is a way of doing maths with a machine: the maths gives the base, and the machine gives the speed.

None of these tools is hard, and you do not have to master them now. Each card says what the tool is in plain words, writes the same idea in symbols, runs it in Java and in Python, and says where it comes back later. A table at the end of the shelf says where each tool lives.

**A good order to read them in.** The cards are numbered by when they were written, but they lean on each other. Keep the order within a path; the paths can be read in any order.

- *Counting and cost:* M1, M2, M3, M4. A logarithm undoes a power.
- *Chance and data:* M6, M7, M14, M15, M16. M3 and M13 help with M14.
- *Bits and structure:* M5, M13, M8, M11.
- *Models:* M9, M10, M12. A fit uses vectors, matrices, the mean and logs.

@@shelf 1 exponents "Exponents" "Multiply a number by itself again and again."

::: guess title="How many digits?"
A power is repeated multiplication. Multiply 3 by itself forty times: that is 3<sup>40</sup>. How many digits long is the answer?<br>
(a) about 10 digits<br>
(b) about 20 digits<br>
(c) about 40 digits<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A *power* is repeated multiplication, in the same way that a product (Axiom 4) is repeated addition. 2 × 2 × 2 is written 2<sup>3</sup> and read "two to the power three". The small raised number, the *exponent*, counts how many copies of the number are multiplied together.

In symbols: a<sup>n</sup> = a × a × … × a, with n copies of a. So 2<sup>3</sup> = 2 × 2 × 2 = 8, 2<sup>4</sup> = 16 and 3<sup>5</sup> = 243.

Two special cases look odd but follow a pattern. Each step *down* in the exponent divides by the base: 2<sup>3</sup> = 8, 2<sup>2</sup> = 4, 2<sup>1</sup> = 2. So the next step down, 2<sup>0</sup>, has to be 2 ÷ 2 = 1.

In symbols: a<sup>1</sup> = a, and a<sup>0</sup> = 1 for every a except 0. Powers add when you multiply: a<sup>m</sup> × a<sup>n</sup> = a<sup>m+n</sup>. Check: 2<sup>3</sup> × 2<sup>4</sup> = 8 × 16 = 128 = 2<sup>7</sup>.

The definition as code is a loop that multiplies once for each copy.

```java ex=exp1
long result = 1;                             // a^0 = 1: no copies yet
for (int copies = 0; copies < 5; copies++) { // five copies of 3
    result = result * 3;
}
System.out.println("3^5 = " + result);
```
```python ex=exp1
result = 1                                   # a^0 = 1: no copies yet
for copies in range(5):                      # five copies of 3
    result = result * 3
print("3^5 =", result)
```

Both languages also have a ready-made power. Look at the last line.

::: newjava
`Math.pow(a, b)` gives a to the power b, but as a decimal number (a `double`, Axiom 11), so `Math.pow(2, 10)` is `1024.0`. Python writes a power with `**`, and whole numbers stay whole.
:::

```java ex=exp2 diff
System.out.println(Math.pow(2, 10));         // 2^10, as a decimal number
System.out.println(Math.pow(5, 0));          // anything to the power 0 is 1
System.out.println(Math.pow(3, 40));         // too big to keep every digit
```
```python ex=exp2 diff
print(2 ** 10)                               # 2^10, a whole number
print(5 ** 0)                                # anything to the power 0 is 1
print(3 ** 40)                               # Python keeps every digit
```

A `double` keeps about 16 digits (Axiom 11), so Java rounds 3<sup>40</sup> and prints it in scientific form: `1.2157665459056929E19` means 1.2157665459056929 × 10<sup>19</sup>. Python's whole numbers have no limit and print all 20 digits.

::: later
Powers of two are why memory comes in 1,024s (Axiom 9) and why a shift doubles (Axiom 18). Problems 10 and 15 ask whether a number is a power of three or a power of two, and Problem 19 computes x to the n in about log n multiplications instead of n (see M2).
:::

```java ex=expcheck hidden
boolean ok = true;
for (int a = 1; a <= 6; a++) {
    for (int m = 0; m <= 6; m++) {
        for (int n = 0; n <= 6; n++) {
            long left = (long) Math.pow(a, m) * (long) Math.pow(a, n);
            long right = (long) Math.pow(a, m + n);
            ok = ok && left == right;
        }
    }
    ok = ok && Math.pow(a, 0) == 1.0 && Math.pow(a, 1) == a;
}
ok = ok && new java.math.BigInteger("3").pow(40).toString().equals("12157665459056928801");
ok = ok && Math.pow(3, 40) != 12157665459056928801.0 * 1.0000001;
long r = 1;
for (int i = 0; i < 5; i++) {
    r = r * 3;
}
ok = ok && r == 243 && 8 * 16 == 128;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=expcheck hidden
ok = all(a ** m * a ** n == a ** (m + n) for a in range(1, 7) for m in range(7) for n in range(7))
ok = ok and all(a ** 0 == 1 and a ** 1 == a for a in range(1, 7))
ok = ok and 3 ** 40 == 12157665459056928801 and len(str(3 ** 40)) == 20
ok = ok and 2 ** 3 * 2 ** 4 == 128 == 2 ** 7 and 3 ** 5 == 243
print("OK" if ok else "WRONG")
```

::: answer
**(b), about 20 digits.** The power program on this card prints `12157665459056928801` for 3<sup>40</sup>, which is 20 digits. Python keeps every digit of a whole number. Java's `Math.pow` hands back a decimal number, so it prints `1.2157665459056929E19`, the same size written in scientific form, with the last digits no longer exact (Axiom 11).

In symbols: 3<sup>40</sup> = 12,157,665,459,056,928,801 ≈ 1.2 × 10<sup>19</sup>, which is 19 + 1 = 20 digits long.
:::

@@shelf 2 logarithms "Logarithms" "The question a power asks backwards: how many times?"

::: guess title="Halve it"
A sorted list holds one million names. A search looks at the middle name, throws away the half that cannot hold the one it wants, and repeats on what is left. About how many looks until one name remains?<br>
(a) about 20<br>
(b) about 1,000<br>
(c) about 500,000<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A power answers "what is 2 to the power 3?" with 8. A *logarithm* asks it the other way round: "2 to what power makes 8?". The answer is 3, and it is written log<sub>2</sub> 8 = 3. The small number is the *base*.

Here is an easier way to feel it. **A logarithm counts halvings.** Halve 8 until you reach 1: 8, 4, 2, 1. That took 3 halvings, and log<sub>2</sub> 8 = 3.

In symbols: log<sub>b</sub> x = n exactly when b<sup>n</sup> = x. So log<sub>2</sub> 8 = 3, log<sub>2</sub> 1,024 = 10 and log<sub>10</sub> 1,000 = 3.

```java ex=log1
long n = 1099511627776L;                     // 2^40: about a million million
int halvings = 0;
while (n > 1) {
    n = n / 2;                               // halve it
    halvings = halvings + 1;                 // and count the halving
}
System.out.println("halvings: " + halvings);
```
```python ex=log1
n = 1099511627776                            # 2^40: about a million million
halvings = 0
while n > 1:
    n = n // 2                               # halve it
    halvings = halvings + 1                  # and count the halving
print("halvings:", halvings)
```

A million million is only 40 halvings away from 1. **Logarithms grow very slowly**, while powers grow very fast: 2<sup>10</sup> is 1,024 but log<sub>2</sub> 1,024 is only 10. This is why a search that throws away half the pile at every look can find one item among a million million in about 40 looks.

**How many halvings for a big pile?** Count them for a thousand, a million, a thousand million and a million million items. The program also writes each size in base two (Axiom 9) and counts the digits.

::: newjava
`long[] sizes = {...}` is a row of `long` numbers (Axiom 23). `Long.toBinaryString(n)` is `Integer.toBinaryString(n)` for a `long`, and `.length()` counts the characters of the text. Python: `format(n, "b")` and `len(text)`.
:::

```java ex=log3
long[] sizes = {1000L, 1000000L, 1000000000L, 1000000000000L};
for (long size : sizes) {
    long n = size;
    int halvings = 0;
    while (n > 1) {
        n = n / 2;                           // halve it
        halvings = halvings + 1;
    }
    int digits = Long.toBinaryString(size).length();     // its length in base two
    String line = size + " items: " + halvings + " halvings";
    System.out.println(line + ", " + digits + " binary digits");
}
```
```python ex=log3
for size in [1000, 1000000, 1000000000, 1000000000000]:
    n = size
    halvings = 0
    while n > 1:
        n = n // 2                           # halve it
        halvings = halvings + 1
    digits = len(format(size, "b"))          # its length in base two
    line = str(size) + " items: " + str(halvings) + " halvings"
    print(line + ", " + str(digits) + " binary digits")
```

Each pile needs **one halving fewer than it has binary digits**. The reason is in Axiom 9: halving a whole number in base two just drops its last digit, so a number with 20 digits needs 19 halvings to shrink to the single digit 1. That is why people say "a million items, about 20 steps": 2<sup>20</sup> = 1,048,576 is the first power of two above a million, and a search that looks at one item and throws away half of the rest needs at most 20 looks (Layer 1, guess and refine, does it for real).

In symbols: the number of binary digits of n is the whole part of log<sub>2</sub> n, plus 1. For n = 1,000,000, log<sub>2</sub> n is 19.93, the whole part is 19, and there are 20 digits.

Both languages also have a logarithm function, but it works with decimals, and decimals are not always exact (Axiom 11). It gives the *natural* logarithm (base e ≈ 2.718), so to get another base use the change-of-base rule.

In symbols: log<sub>b</sub> x = ln x ÷ ln b.

```java ex=log2
System.out.println(Math.log(8) / Math.log(2));        // log base 2 of 8
System.out.println(Math.log(1000) / Math.log(10));    // log base 10 of 1000
```
```python ex=log2
import math

print(math.log(8) / math.log(2))             # log base 2 of 8
print(math.log(1000) / math.log(10))         # log base 10 of 1000
```

::: newjava
`Math.log(x)` is the natural logarithm of `x` (Python: `math.log(x)`). Python needs `import math` first to use `math.log`.
:::

::: fact
**A logarithm by decimals can miss by a hair.** The second answer should be exactly 3, but it prints just below 3. For whole numbers, count halvings as above. Java also has `31 - Integer.numberOfLeadingZeros(n)`, and Python has `n.bit_length() - 1`, which give the exact whole number part of log<sub>2</sub> n.
:::

**The mirror image is the cliff.** A power makes a small number huge, and a logarithm makes a huge number small: a million million costs 40 halvings. Go the other way and the work explodes. In Axiom 27, a function that calls itself twice for every step of a Fibonacci number needs 242,785 calls to find the 25th number, where a loop needs 25 rounds, and it would need about 40 billion calls for the 50th. Logarithms and the doubling cliff are the same curve, seen from its two ends.

::: later
Logarithms are the reason binary search is fast (Layer 1: guess and refine, Problem 20) and why fast powers need only about log n steps (Problem 19). The same idea sizes a balanced tree (a tree holding a million items is about 20 levels deep) and answers system-design questions such as how many splits it takes to get from a million users down to one. Axiom 27 counts steps this way.
:::

```java ex=logcheck hidden
boolean ok = true;
for (int n = 1; n <= 10000; n++) {
    int halvings = 0;
    for (int size = n; size > 1; size = size / 2) {
        halvings++;
    }
    ok = ok && halvings == 31 - Integer.numberOfLeadingZeros(n);
}
ok = ok && Math.log(1000) / Math.log(10) != 3.0 && Math.log(8) / Math.log(2) == 3.0;
long[] piles = {1000L, 1000000L, 1000000000L, 1000000000000L};
int[] expectHalvings = {9, 19, 29, 39};
for (int p = 0; p < piles.length; p++) {
    long m = piles[p];
    int count = 0;
    while (m > 1) {
        m = m / 2;
        count++;
    }
    int digits = Long.toBinaryString(piles[p]).length();
    ok = ok && count == expectHalvings[p] && digits == count + 1;
    ok = ok && digits == 64 - Long.numberOfLeadingZeros(piles[p]);
}
ok = ok && String.format("%.2f", Math.log(1000000) / Math.log(2)).equals("19.93");
ok = ok && (1 << 19) < 1000000 && 1000000 < (1 << 20) && (1 << 20) == 1048576;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=logcheck hidden
import math

ok = True
for n in range(1, 10001):
    halvings, size = 0, n
    while size > 1:
        size = size // 2
        halvings += 1
    ok = ok and halvings == n.bit_length() - 1
ok = ok and math.log(1000) / math.log(10) != 3.0 and math.log(8) / math.log(2) == 3.0
for pile, expect in ((1000, 9), (10**6, 19), (10**9, 29), (10**12, 39)):
    m, count = pile, 0
    while m > 1:
        m //= 2
        count += 1
    digits = len(format(pile, "b"))
    ok = ok and count == expect and digits == count + 1 == pile.bit_length()
ok = ok and f"{math.log(10**6) / math.log(2):.2f}" == "19.93" and 2**19 < 10**6 < 2**20 == 1048576
print("OK" if ok else "WRONG")
```

::: answer
**(a), about 20.** Each look halves the list, and a million halved 19 times is down to one. The halving program on this card prints `1000000 items: 19 halvings, 20 binary digits`. A billion names need only 29 halvings and a trillion only 39. This is what a logarithm counts: how many times you can halve. It grows so slowly that even enormous lists stay cheap.

In symbols: log<sub>2</sub> 1,000,000 ≈ 19.9, because 2<sup>20</sup> = 1,048,576 is just above a million.
:::

@@shelf 3 factorials "Factorials and counting" "How many ways can things be lined up, or picked?"

::: guess title="Queue of ten"
Ten people stand in a queue, and any of them may stand first, second, and so on. How many different orders can the queue have?<br>
(a) under 100,000<br>
(b) between 100,000 and 1,000,000<br>
(c) over 1,000,000<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** The *factorial* of n, written n!, is the product of all the whole numbers from n down to 1. It counts the ways to put n different things in a line. Three people can queue in 3! = 3 × 2 × 1 = 6 different orders: ABC, ACB, BAC, BCA, CAB, CBA. There are 3 choices for who is first, then 2 for second, then 1 for last.

In symbols: n! = n × (n − 1) × … × 2 × 1, so 5! = 120. Also 0! = 1: there is exactly one way to line up nothing. It is the empty product, just as 0 is what you get from adding nothing at all (Axiom 3). Each factorial is the one before it times n: n! = n × (n − 1)!.

**Factorials grow faster than powers.** 2<sup>20</sup> is about a million. 20! is about 2.4 million million million (2.4 × 10<sup>18</sup>). The run below shows where a Java `long` runs out of room (Axiom 10).

```java ex=fac1 diff
long product = 1;                            // 0! = 1: the empty product
for (int n = 1; n <= 21; n++) {
    product = product * n;                   // n! = (n - 1)! * n
    if (n == 5 || n == 10 || n == 20 || n == 21) {
        System.out.println(n + "! = " + product);
    }
}
```
```python ex=fac1 diff
product = 1                                  # 0! = 1: the empty product
for n in range(1, 22):
    product = product * n                    # n! = (n - 1)! * n
    if n in (5, 10, 20, 21):                 # show only these four
        print(f"{n}! = {product}")
```

20! still fits. 21! does not, and Java quietly wraps to a negative number. Python's whole numbers simply grow.

**When every place has the same choices.** A password has 8 places, and each place can hold any of 62 characters: 26 small letters, 26 capitals and 10 digits. There are 62 choices for the first place, and *for each of those* 62 for the second, and so on: the choices multiply, as in Axiom 4. The difference from queueing is that a character may be used again, so the number of choices does not shrink.

In symbols: with c choices for each of k places, the number of ways is c × c × … × c (k factors) = c<sup>k</sup>. A queue of n people is the same kind of product with shrinking choices: n × (n − 1) × … × 1 = n!.

The program counts the passwords of 4, 6, 8 and 10 places, and how long a machine that tries a billion passwords a second would need for the two longest.

```java ex=fac3
static long passwords(int places) {          // 62 choices for each of the places
    long ways = 1;
    for (int i = 0; i < places; i++) {
        ways = ways * 62;                    // one more place: 62 times as many
    }
    return ways;
}

public static void main(String[] args) {
    for (int places = 4; places <= 10; places = places + 2) {
        System.out.println(places + " places: " + passwords(places));
    }
    long perSecond = 1000000000L;            // a billion guesses each second
    System.out.println("8 places take " + passwords(8) / perSecond + " seconds");
    System.out.println("10 places take " + passwords(10) / perSecond + " seconds");
}
```
```python ex=fac3
def passwords(places):                       # 62 choices for each of the places
    ways = 1
    for i in range(places):
        ways = ways * 62                     # one more place: 62 times as many
    return ways


for places in range(4, 11, 2):
    print(places, "places:", passwords(places))
per_second = 1000000000                      # a billion guesses each second
print("8 places take", passwords(8) // per_second, "seconds")
print("10 places take", passwords(10) // per_second, "seconds")
```

218,340 seconds is about 2.5 days. 839,299,365 seconds is about 27 years. **Every extra place multiplies the work by 62**, so two more places cost 62 × 62 = 3,844 times as much. The count for 10 places also shows a limit of the box (Axiom 10): 62<sup>10</sup> still fits in a Java `long`, but 62<sup>11</sup> is about 5.2 × 10<sup>19</sup> and does not, while Python's whole numbers simply grow. (Real systems also slow the guessing down, and M7 turns the count into bits of surprise.)

**Choosing, when the order does not matter.** To pick 2 people out of 5 for a team, the order of picking does not matter: Ann-then-Bob is the same team as Bob-then-Ann. Line all 5 up in 5! ways, then divide out the orders that make no difference: the 2! orders of the chosen pair and the 3! orders of the rest.

In symbols: the number of ways to choose k things from n is n! ÷ (k! × (n − k)!). For n = 5 and k = 2: 120 ÷ (2 × 6) = 10.

::: newjava
`static long factorial(int n) { ... }` defines a small recipe called `factorial` that gives back a `long` (Axiom 22 explains this properly). A Java file with such a recipe also needs its own `main`, where the program starts. Python writes the recipe with `def`.
:::

```java ex=fac2
static long factorial(int n) {               // n! = n * (n - 1) * ... * 1
    long product = 1;                        // 0! = 1: the empty product
    for (int i = 2; i <= n; i++) {
        product = product * i;
    }
    return product;
}

public static void main(String[] args) {
    int pairs = 0;                           // count the teams by hand
    for (int first = 1; first <= 5; first++) {
        for (int second = first + 1; second <= 5; second++) {
            pairs++;                         // one team: (first, second)
        }
    }
    long byFormula = factorial(5) / (factorial(2) * factorial(3));
    System.out.println("counted: " + pairs + ", formula: " + byFormula);
}
```
```python ex=fac2
def factorial(n):                            # n! = n * (n - 1) * ... * 1
    product = 1                              # 0! = 1: the empty product
    for i in range(2, n + 1):
        product = product * i
    return product


pairs = 0                                    # count the teams by hand
for first in range(1, 6):
    for second in range(first + 1, 6):
        pairs = pairs + 1                    # one team: (first, second)
by_formula = factorial(5) // (factorial(2) * factorial(3))
print("counted:", pairs, end=", ")
print("formula:", by_formula)
```

Counting by hand and counting by formula agree. Notice that `second` starts one above `first`, so each team is found exactly once.

**A counting pattern that adds up.** You climb a staircase, taking 1 stair or 2 stairs at a time. In how many different ways can you reach stair n? Look at the very last move. It was either 1 stair (so you were on stair n − 1) or 2 stairs (so you were on stair n − 2). Those two groups of ways never overlap, so you just add them. For 3 stairs: 1+1+1, 1+2 and 2+1, which is 3 ways, and indeed ways(2) + ways(1) = 2 + 1.

In symbols: ways(n) = ways(n − 1) + ways(n − 2), with ways(1) = 1 and ways(2) = 2. The numbers 1, 2, 3, 5, 8, 13, … are the **Fibonacci numbers**, which start 1, 1, 2, 3, 5, 8, … Each one is the sum of the two before it.

```java ex=fib1
long previous = 1;                           // the first two numbers are 1 and 1
long current = 1;
String line = "1 1";
for (int i = 3; i <= 10; i++) {
    long next = previous + current;          // the sum of the two before it
    previous = current;                      // slide the pair along one place
    current = next;
    line = line + " " + next;
}
System.out.println(line);
```
```python ex=fib1
previous = 1                                 # the first two numbers are 1 and 1
current = 1
line = "1 1"
for i in range(3, 11):
    following = previous + current           # the sum of the two before it
    previous = current                       # slide the pair along one place
    current = following
    line = line + " " + str(following)
print(line)
```

**The same last-move trick counts routes on a grid.** A robot stands in the top-left square of a grid and may only step right or down. How many different routes lead to the bottom-right square? Look at the last step. It came either from the square above or from the square to the left, and those two groups of routes never overlap, so you add them, as with the stairs. A grid with a single row or a single column has just one route.

In symbols: routes(r, c) = routes(r − 1, c) + routes(r, c − 1), with routes(1, c) = routes(r, 1) = 1. Another way to count: every route has r − 1 steps down and c − 1 steps right, r + c − 2 steps in all. A route is settled once you choose *which* of those steps go down, so routes(r, c) = (r + c − 2)! ÷ ((r − 1)! × (c − 1)!), the choosing formula above.

The first part of the program is a function that calls itself (Axiom 26: each call trusts that the smaller grids are already answered). It also counts its own calls. The second part is the formula, with the same `factorial` recipe as in the example above.

```java ex=fac4
static long calls = 0;                       // how many times paths has been called

static long paths(int rows, int cols) {      // routes, top-left to bottom-right
    calls = calls + 1;
    if (rows == 1 || cols == 1) {
        return 1;                            // one row or one column: a single route
    }
    return paths(rows - 1, cols) + paths(rows, cols - 1);   // last step: down or right
}

static long factorial(int n) {               // the same recipe as in the example above
    long product = 1;
    for (int i = 2; i <= n; i++) {
        product = product * i;
    }
    return product;
}

public static void main(String[] args) {
    int[][] grids = {{3, 3}, {3, 7}, {10, 10}};
    for (int[] g : grids) {
        calls = 0;
        long counted = paths(g[0], g[1]);
        int steps = g[0] + g[1] - 2;         // every route takes this many steps
        int downs = g[0] - 1;                // and this many of them go down
        long formula = factorial(steps) / (factorial(downs) * factorial(steps - downs));
        String line = g[0] + " by " + g[1] + " grid: " + counted + " routes";
        System.out.println(line + ", " + calls + " calls, formula says " + formula);
    }
}
```
```python ex=fac4
calls = 0                                    # how many times paths has been called


def paths(rows, cols):                       # routes, top-left to bottom-right
    global calls
    calls = calls + 1
    if rows == 1 or cols == 1:
        return 1                             # one row or one column: a single route
    return paths(rows - 1, cols) + paths(rows, cols - 1)    # last step: down or right


def factorial(n):                            # the same recipe as in the example above
    product = 1
    for i in range(2, n + 1):
        product = product * i
    return product


for rows, cols in [(3, 3), (3, 7), (10, 10)]:
    calls = 0
    counted = paths(rows, cols)
    steps = rows + cols - 2                  # every route takes this many steps
    downs = rows - 1                         # and this many of them go down
    formula = factorial(steps) // (factorial(downs) * factorial(steps - downs))
    line = f"{rows} by {cols} grid: {counted} routes"
    print(line + f", {calls} calls, formula says {formula}")
```

The two ways of counting agree. Now look at the number of calls: it is always **twice the routes, minus one** (11 = 2 × 6 − 1, 55 = 2 × 28 − 1 and 97,239 = 2 × 48,620 − 1). Every call either answers at once (one route) or splits into two smaller calls, so the recursion meets the routes one at a time and can never be faster than the answer is large. The formula needs a few multiplications. A grid of 18 by 18 has 2,333,606,220 routes, so walking through them would take about 4.7 billion calls (Axiom 27 counts the cost), while the formula still answers at once, in Python or in a Java box wider than `long`.

::: later
Counting orders and choices is how you size a search before running it: 20 people have more than two million million million orderings, so a program that tries them all is hopeless (M4). Problem 11 counts the zeros at the end of n!. A stair-climbing question is the Fibonacci rule in disguise, and computing Fibonacci naively, by calling itself twice for every number, does a doubling amount of work (Axiom 27 counts the calls) until answers are remembered instead of recomputed. The password count of this card is the reason keys and tokens are long (M7), and the grid routes are the first step towards the path-counting problems of later layers. Later layers meet counting in permutation, subset and "how many ways" problems, and in system design when you count how many combinations a design must handle.
:::

```java ex=faccheck hidden
boolean ok = true;
long f = 1;
for (int n = 1; n <= 20; n++) {
    f = f * n;
}
ok = ok && f == 2432902008176640000L && f * 21 < 0;
int orders = 0;
for (int a = 0; a < 3; a++) {
    for (int b = 0; b < 3; b++) {
        for (int c = 0; c < 3; c++) {
            if (a != b && b != c && a != c) {
                orders++;
            }
        }
    }
}
int teams = 0;
for (int i = 1; i <= 5; i++) {
    for (int j = i + 1; j <= 5; j++) {
        teams++;
    }
}
ok = ok && orders == 6 && teams == 10 && 120 / (2 * 6) == 10 && 5 * 4 * 3 * 2 * 1 == 120;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=faccheck hidden
import itertools
import math

ok = math.factorial(20) == 2432902008176640000 and math.factorial(21) == 51090942171709440000
ok = ok and math.factorial(0) == 1 and len(list(itertools.permutations("ABC"))) == 6
ok = ok and sorted("".join(p) for p in itertools.permutations("ABC")) == ["ABC", "ACB", "BAC", "BCA", "CAB", "CBA"]
ok = ok and math.comb(5, 2) == 10 == len(list(itertools.combinations(range(1, 6), 2)))
ok = ok and math.factorial(5) // (math.factorial(2) * math.factorial(3)) == 10
print("OK" if ok else "WRONG")
```

```java ex=gridcheck hidden
import java.math.BigInteger;

static long calls = 0;

static long paths(int rows, int cols) {
    calls++;
    if (rows == 1 || cols == 1) {
        return 1;
    }
    return paths(rows - 1, cols) + paths(rows, cols - 1);
}

static long choose(int n, int k) {           // a different route: Pascal's table of sums
    long[][] table = new long[n + 1][n + 1];
    for (int i = 0; i <= n; i++) {
        table[i][0] = 1;
        for (int j = 1; j <= i; j++) {
            table[i][j] = table[i - 1][j - 1] + table[i - 1][j];
        }
    }
    return table[n][k];
}

public static void main(String[] args) {
    boolean ok = true;
    for (int r = 1; r <= 12; r++) {
        for (int c = 1; c <= 12; c++) {
            calls = 0;
            long counted = paths(r, c);
            ok = ok && counted == choose(r + c - 2, r - 1) && calls == 2 * counted - 1;
        }
    }
    ok = ok && choose(34, 17) == 2333606220L && 2 * choose(34, 17) - 1 == 4667212439L;
    long ways = 1;
    for (int i = 0; i < 10; i++) {
        ways = ways * 62;
    }
    ok = ok && ways == 839299365868340224L && ways / 1000000000L == 839299365L;
    ok = ok && 218340105584896L / 1000000000L == 218340L;
    ok = ok && 218340 / 86400.0 > 2.5 && 218340 / 86400.0 < 2.6;
    ok = ok && String.format("%.0f", 839299365 / 31557600.0).equals("27");
    BigInteger limit = BigInteger.valueOf(Long.MAX_VALUE);
    ok = ok && BigInteger.valueOf(62).pow(10).compareTo(limit) < 0;
    ok = ok && BigInteger.valueOf(62).pow(11).compareTo(limit) > 0;
    boolean overflow = false;
    try {
        Math.multiplyExact(ways, 62L);
    } catch (ArithmeticException e) {
        overflow = true;
    }
    ok = ok && overflow && 26 + 26 + 10 == 62 && 62 * 62 == 3844;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=gridcheck hidden
import math

calls = 0


def paths(rows, cols):
    global calls
    calls += 1
    if rows == 1 or cols == 1:
        return 1
    return paths(rows - 1, cols) + paths(rows, cols - 1)


ok = True
for r in range(1, 13):
    for c in range(1, 13):
        calls = 0
        counted = paths(r, c)
        ok = ok and counted == math.comb(r + c - 2, r - 1) and calls == 2 * counted - 1
ok = ok and math.comb(34, 17) == 2333606220 and 2 * math.comb(34, 17) - 1 == 4667212439
ok = ok and 62 ** 10 == 839299365868340224 and 62 ** 10 // 10 ** 9 == 839299365
ok = ok and 62 ** 8 // 10 ** 9 == 218340 and 2.5 < 218340 / 86400 < 2.6
ok = ok and f"{839299365 / 31557600:.0f}" == "27" and 62 ** 10 < 2 ** 63 <= 62 ** 11
ok = ok and 26 + 26 + 10 == 62 and 62 * 62 == 3844
print("OK" if ok else "WRONG")
```

```java ex=fibcheck hidden
static int ways(int n) {                     // every list of 1s and 2s that adds up to n
    if (n == 0) {
        return 1;
    }
    if (n < 0) {
        return 0;
    }
    return ways(n - 1) + ways(n - 2);
}

public static void main(String[] args) {
    boolean ok = true;
    long[] fib = new long[25];
    fib[1] = 1;
    fib[2] = 1;
    for (int i = 3; i < 25; i++) {
        fib[i] = fib[i - 1] + fib[i - 2];
    }
    for (int n = 1; n <= 15; n++) {
        int count = 0;
        for (int length = 1; length <= n; length++) {      // how many jumps were taken
            for (int mask = 0; mask < (1 << length); mask++) {   // a 1 bit is a jump of 2
                if (length + Integer.bitCount(mask) == n) {
                    count++;
                }
            }
        }
        ok = ok && count == ways(n) && count == fib[n + 1];
    }
    ok = ok && ways(3) == 3 && ways(5) == 8 && fib[10] == 55;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=fibcheck hidden
def ways(n):
    if n == 0:
        return 1
    if n < 0:
        return 0
    return ways(n - 1) + ways(n - 2)


fib = [0, 1, 1]
for i in range(3, 25):
    fib.append(fib[i - 1] + fib[i - 2])
ok = True
for n in range(1, 16):
    count = sum(1 for length in range(1, n + 1) for mask in range(1 << length)
                if length + bin(mask).count("1") == n)
    ok = ok and count == ways(n) == fib[n + 1]
ok = ok and ways(3) == 3 and ways(5) == 8 and fib[10] == 55
print("OK" if ok else "WRONG")
```

::: answer
**(c), over a million: 3,628,800.** The first place can be filled in 10 ways, the second in 9, the third in 8, and so on down to 1 way for the last person. The factorial program on this card prints `10! = 3628800`. For twenty people it prints `20! = 2432902008176640000`, which is more than two million million million.

In symbols: 10! = 10 × 9 × 8 × … × 2 × 1 = 3,628,800.
:::

@@shelf 4 growth "How fast the work grows" "Count steps, and watch how the count changes as the input gets bigger."

::: guess title="How long?"
A program takes 2<sup>n</sup> steps for n items. On a machine that does a billion steps a second, 30 items take about 1 second. How long do 60 items take, thirty more?<br>
(a) about 2 seconds<br>
(b) about a minute<br>
(c) over 30 years<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A program is useful only if it finishes. The question is rarely "how many seconds?" (that depends on the machine). It is "when the input becomes ten times bigger, what happens to the number of steps?". The answer is a *growth rate*, and the name for writing it down is **Big O**.

@@fig growth | The same input sizes, five kinds of growth. The doubling curve leaves the page almost at once.

| Name | Written | What the program does | Ten times more input costs |
|:--|:--|:--|:--|
| Constant | O(1) | read one item by its number (Axiom 23) | the same |
| Logarithmic | O(log n) | halve the pile each time (M2) | 3 or so more steps |
| Linear | O(n) | look at every item once | 10 times more |
| Quadratic | O(n<sup>2</sup>) | compare every item with every item | 100 times more |
| Doubling | O(2<sup>n</sup>) | try every yes-or-no combination | the old cost to the power 10 |

In symbols: T(n) = O(f(n)) means that T(n) ≤ c × f(n) for some fixed number c, once n is big enough. Constants and small terms do not matter, so 3n + 5 and n are both O(n).

Instead of trusting the table, count. Each method below does the work of its row and counts its own steps.

::: newjava
`static int name(int n) { ... }` defines a small recipe that gives back a whole number (Axiom 22), and the file then needs its own `main`. `String.format("%4d", n)` writes `n` in a field 4 characters wide (Python: `f"{n:4d}"`), which lines the columns up.
:::

```java ex=big1
static int stepsLog(int n) {                 // halve until 1, count the halvings
    int steps = 0;
    for (int size = n; size > 1; size = size / 2) {
        steps++;
    }
    return steps;
}

static int stepsLinear(int n) {              // look at every item once
    int steps = 0;
    for (int i = 0; i < n; i++) {
        steps++;
    }
    return steps;
}

static int stepsSquare(int n) {              // every item against every item
    int steps = 0;
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            steps++;
        }
    }
    return steps;
}

public static void main(String[] args) {
    System.out.println(String.format("%4s %6s %9s %9s",
            "n", "log", "linear", "square"));
    for (int n = 10; n <= 1000; n = n * 10) {
        System.out.println(String.format("%4d %6d %9d %9d",
                n, stepsLog(n), stepsLinear(n), stepsSquare(n)));
    }
}
```
```python ex=big1
def steps_log(n):                            # halve until 1, count the halvings
    steps = 0
    size = n
    while size > 1:
        size = size // 2
        steps = steps + 1
    return steps


def steps_linear(n):                         # look at every item once
    steps = 0
    for i in range(n):
        steps = steps + 1
    return steps


def steps_square(n):                         # every item against every item
    steps = 0
    for i in range(n):
        for j in range(n):
            steps = steps + 1
    return steps


print(f"{'n':>4} {'log':>6} {'linear':>9} {'square':>9}")
for n in (10, 100, 1000):
    print(f"{n:4d} {steps_log(n):6d} {steps_linear(n):9d} {steps_square(n):9d}")
```

Read down the columns. When n grows a hundredfold (10 to 1,000), the log column grows from 3 to 9, the linear column a hundredfold, and the square column ten thousandfold.

**The doubling cliff.** If every extra item doubles the work (all the yes-or-no combinations of n items), the count is 2<sup>n</sup>. Suppose a computer did a billion steps every second:

```java ex=big2
for (int n = 30; n <= 60; n = n + 10) {
    long steps = 1L << n;                    // 2^n steps (Axiom 18: a shift doubles)
    long seconds = steps / 1000000000L;      // at a billion steps each second
    System.out.println(n + " items: " + steps + " steps, " + seconds + " s");
}
```
```python ex=big2
for n in range(30, 70, 10):
    steps = 1 << n                           # 2^n steps (Axiom 18: a shift doubles)
    seconds = steps // 1000000000            # at a billion steps each second
    print(f"{n} items: {steps} steps, {seconds} s")
```

Those seconds are 1 second, about 18 minutes, about 13 days and more than 36 years. Thirty more items turned a blink into a lifetime, so a program of this kind is hopeless beyond a few dozen items, whatever the machine.

::: later
Axiom 27 turns counting steps into a habit. From Problem 1 on, each solution says what it costs, such as "one pass over the digits: O(log n)". The same table is how a system design decides whether a plan survives a million users, and the same words describe memory: how many numbered boxes (Axiom 23) the plan needs.
:::

```java ex=bigcheck hidden
static int log2(int n) {
    return 31 - Integer.numberOfLeadingZeros(n);
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 300; n++) {
        int log = 0;
        int lin = 0;
        int sq = 0;
        for (int s = n; s > 1; s = s / 2) {
            log++;
        }
        for (int i = 0; i < n; i++) {
            lin++;
            for (int j = 0; j < n; j++) {
                sq++;
            }
        }
        ok = ok && log == log2(n) && lin == n && sq == n * n;
    }
    long forty = 1L << 40;
    ok = ok && forty == 1099511627776L && forty / 1000000000L == 1099;
    ok = ok && (1L << 50) / 1000000000L / 86400 == 13;
    ok = ok && (1L << 60) / 1000000000L / 31557600 == 36;
    ok = ok && (1L << 30) / 1000000000L == 1;
    ok = ok && 1099 / 60 == 18 && (1L << 60) / (1L << 30) == 1073741824L;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=bigcheck hidden
ok = True
for n in range(1, 301):
    log, size = 0, n
    while size > 1:
        size //= 2
        log += 1
    ok = ok and log == n.bit_length() - 1
ok = ok and (1 << 40) == 1099511627776 and (1 << 40) // 10**9 == 1099
ok = ok and (1 << 50) // 10**9 // 86400 == 13 and (1 << 60) // 10**9 // 31557600 == 36
ok = ok and (1 << 30) // 10**9 == 1 and 1099 // 60 == 18
print("OK" if ok else "WRONG")
```

::: answer
**(c), over 30 years.** Thirty more items multiply the work by 2<sup>30</sup>, which is about a billion, so one second becomes about a billion seconds. The program on this card prints `60 items: 1152921504606846976 steps, 1152921504 s`, and a billion seconds is more than 36 years. The same table shows 40 items taking 1099 seconds, about 18 minutes.

In symbols: 2<sup>60</sup> ÷ 10<sup>9</sup> ≈ 1.15 × 10<sup>9</sup> seconds. A year is about 3.2 × 10<sup>7</sup> seconds, so that is about 36 years.
:::

@@shelf 5 bases "Hex and base 64" "Writing bits in a shorter way."

::: guess title="Which number?"
Web colours write each of red, green and blue as two hex digits, for example `88`. Hex digits count in sixteens, not in tens. What ordinary number is hex 88?<br>
(a) 88<br>
(b) 136<br>
(c) 64<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Binary (Axiom 9) is exact, but long: 255 is 11111111. People group the bits to write them shorter. Four bits can make 16 different patterns, so one symbol with 16 possible values stands for four bits. That is **hexadecimal**, or *hex*: sixteen digits, 0 to 9 and then A to F (A is ten, B is eleven, up to F, which is fifteen). A byte is exactly two hex digits.

In symbols: a hex number h<sub>1</sub>h<sub>0</sub> has the value 16 × h<sub>1</sub> + h<sub>0</sub>. So FF = 16 × 15 + 15 = 255, and 2A = 16 × 2 + 10 = 42. Each hex digit is four bits (2<sup>4</sup> = 16).

Screens mix colours from three bytes: red, green and blue, each 0 to 255. The colour FF8800 is just three hex pairs glued together: FF (red 255), 88 (green 136) and 00 (blue 0). Pulling the pairs apart is the shift-and-mask job of Axiom 18.

::: newjava
`Integer.parseInt(text, 16)` reads text as a hex number. `String.format("%02X", n)` writes `n` as at least two hex digits, with a leading zero if needed (Python: `format(n, "02X")`). Python's `int(text, 16)` reads hex.
:::

```java ex=base1
int rgb = Integer.parseInt("FF8800", 16);    // six hex digits: three bytes
int red = (rgb >> 16) & 255;                 // shift the byte down, keep 8 bits
int green = (rgb >> 8) & 255;
int blue = rgb & 255;
System.out.println("FF8800 = " + rgb);
System.out.println("red " + red + ", green " + green + ", blue " + blue);
System.out.println(String.format("%02X", green) + " is " + green);
```
```python ex=base1
rgb = int("FF8800", 16)                      # six hex digits: three bytes
red = (rgb >> 16) & 255                      # shift the byte down, keep 8 bits
green = (rgb >> 8) & 255
blue = rgb & 255
print("FF8800 =", rgb)
print(f"red {red}, green {green}, blue {blue}")
print(format(green, "02X"), "is", green)
```

**Base 64** goes the other way: more symbols, so that fewer symbols carry the same bits. It uses 64 symbols: A to Z, a to z, 0 to 9, then + and /. One symbol is 6 bits (2<sup>6</sup> = 64). Three bytes (24 bits) are exactly four symbols (4 × 6 = 24).

In symbols: 3 bytes × 8 bits = 24 bits = 4 symbols × 6 bits. So every 3 bytes become 4 characters: the text is one third longer than the bytes it carries.

Here is the text `Hi!` done by hand. Its three character codes (Axiom 12) are 72, 105 and 33. Glue them into 24 bits, cut the bits into four groups of six, and look each group up in the alphabet.

```java ex=base2
String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
int b0 = "Hi!".charAt(0);                     // a letter's code, as a number
int b1 = "Hi!".charAt(1);
int b2 = "Hi!".charAt(2);
int bits24 = (b0 << 16) | (b1 << 8) | b2;    // glue the three bytes together
String text = "";
for (int shift = 18; shift >= 0; shift = shift - 6) {
    int group = (bits24 >> shift) & 63;      // 63 is 111111: keep six bits
    String six = String.format("%6s", Integer.toBinaryString(group)).replace(' ', '0');
    System.out.println(six + " = " + group + " -> " + alphabet.charAt(group));
    text = text + alphabet.charAt(group);
}
String library = java.util.Base64.getEncoder().encodeToString("Hi!".getBytes());
System.out.println("by hand: " + text + ", library: " + library);
```
```python ex=base2
import base64

alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
b0 = ord("H")                                # a letter's code, as a number
b1 = ord("i")
b2 = ord("!")
bits24 = (b0 << 16) | (b1 << 8) | b2         # glue the three bytes together
text = ""
for shift in (18, 12, 6, 0):
    group = (bits24 >> shift) & 63           # 63 is 111111: keep six bits
    six = format(group, "06b")
    print(six, "=", group, "->", alphabet[group])
    text = text + alphabet[group]
library = base64.b64encode(b"Hi!").decode()
print(f"by hand: {text}, library: {library}")
```

When the number of bytes is not a multiple of three, the end is padded with `=`. The text `Hi` (2 bytes) becomes `SGk=` and the single letter `H` becomes `SA==`.

::: fact
**Base 64 hides nothing.** It is only a way of writing bytes using characters that every text channel accepts, such as e-mail or a web address. Anyone can turn it back into the bytes, so it is never a replacement for encryption.
:::

::: later
Hex is how programmers read raw memory, colours, hash values and ids. Base 64 carries attachments and the readable-looking parts of login tokens. The positional idea of Axiom 8 returns with other bases in Problem 12 (spreadsheet column letters, a base-26 number) and Problem 13 (digits in base k), and a short-link service uses base 62 (a to z, A to Z, 0 to 9) to turn a number into a short code.
:::

```java ex=basecheck hidden
boolean ok = true;
String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
for (int a = 0; a < 256; a += 5) {
    for (int b = 0; b < 256; b += 7) {
        for (int c = 0; c < 256; c += 11) {
            int bits24 = (a << 16) | (b << 8) | c;
            String text = "";
            for (int shift = 18; shift >= 0; shift = shift - 6) {
                text = text + alphabet.charAt((bits24 >> shift) & 63);
            }
            byte[] raw = {(byte) a, (byte) b, (byte) c};
            ok = ok && text.equals(java.util.Base64.getEncoder().encodeToString(raw));
        }
    }
}
for (int v = 0; v < 256; v++) {
    String two = String.format("%02X", v);
    ok = ok && two.length() == 2 && Integer.parseInt(two, 16) == v;
}
ok = ok && Integer.parseInt("FF8800", 16) == 16746496 && Integer.parseInt("2A", 16) == 42;
ok = ok && java.util.Base64.getEncoder().encodeToString("Hi".getBytes()).equals("SGk=");
ok = ok && java.util.Base64.getEncoder().encodeToString("H".getBytes()).equals("SA==");
ok = ok && "Hi!".charAt(0) == 72 && "Hi!".charAt(1) == 105 && "Hi!".charAt(2) == 33;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=basecheck hidden
import base64

ok = True
alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
for a in range(0, 256, 5):
    for b in range(0, 256, 7):
        for c in range(0, 256, 11):
            bits24 = (a << 16) | (b << 8) | c
            text = "".join(alphabet[(bits24 >> s) & 63] for s in (18, 12, 6, 0))
            ok = ok and text == base64.b64encode(bytes([a, b, c])).decode()
for v in range(256):
    ok = ok and int(format(v, "02X"), 16) == v and len(format(v, "02X")) == 2
ok = ok and int("FF8800", 16) == 16746496 and int("2A", 16) == 42
ok = ok and base64.b64encode(b"Hi").decode() == "SGk=" and base64.b64encode(b"H").decode() == "SA=="
ok = ok and [ord(ch) for ch in "Hi!"] == [72, 105, 33]
print("OK" if ok else "WRONG")
```

::: answer
**(b), 136.** In hex the left digit counts sixteens and the right digit counts ones, so `88` means 8 × 16 + 8 = 136. The colour program on this card takes the colour `FF8800` apart and prints `88 is 136` for its green part. The red part `FF` is 255, which is 15 × 16 + 15, and the blue part `00` is 0.

In symbols: hex 88 = 8 × 16<sup>1</sup> + 8 × 16<sup>0</sup> = 128 + 8 = 136.
:::

@@shelf 6 stats "Mean, median and spread" "Three small numbers that describe a big pile of numbers."

::: guess title="One big visitor"
A pile of four numbers, 0, 5, 3 and 2, has a mean of 2.5 and a median of 2.5. Now one very big number, 75, joins the pile. What happens?<br>
(a) both the mean and the median rise a lot<br>
(b) the mean rises a lot and the median hardly moves<br>
(c) the median rises a lot and the mean hardly moves<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A pile of numbers is hard to look at, so we describe it with three small numbers.

- The **mean** (the average): add them all up, then divide by how many there are.
- The **median**: sort them and take the one in the middle. If two share the middle, average those two.
- The **spread** (the *standard deviation*): about how far a typical number sits from the mean.

In symbols: mean μ = (x<sub>1</sub> + x<sub>2</sub> + … + x<sub>n</sub>) ÷ n. Spread σ = √( ((x<sub>1</sub> − μ)<sup>2</sup> + … + (x<sub>n</sub> − μ)<sup>2</sup>) ÷ n ). The squares stop a number below the mean from cancelling a number above it.

By hand, for 0, 5, 3, 2: the sum is 10 and there are 4 numbers, so the mean is 2.5. Sorted they are 0, 2, 3, 5, so the middle pair is 2 and 3 and the median is 2.5. The distances from 2.5 are −2.5, 2.5, 0.5 and −0.5. Their squares are 6.25, 6.25, 0.25 and 0.25, which add to 13. Then 13 ÷ 4 = 3.25, and its square root is about 1.80.

::: newjava
`int[] numbers = {0, 5, 3, 2};` is a row of whole numbers (Axiom 23), and `numbers.length` is how many there are. `Arrays.copyOf(a, n)` makes a copy so that sorting does not disturb the original, and `Arrays.sort(a)` puts a row in order. `Math.sqrt(x)` is the square root. `(double) sum` turns a whole number into a decimal before the division. Without it, Java cuts `10 / 4` to 2 (Axiom 7).
:::

```java ex=stat1
import java.util.Arrays;

static double mean(int[] numbers) {          // add them all up, divide by how many
    int sum = 0;
    for (int value : numbers) {
        sum = sum + value;
    }
    return (double) sum / numbers.length;    // (double) first, or the division cuts
}

static double median(int[] numbers) {        // the middle one, once sorted
    int[] sorted = Arrays.copyOf(numbers, numbers.length);   // keep the original
    Arrays.sort(sorted);
    int middle = sorted.length / 2;
    if (sorted.length % 2 == 1) {
        return sorted[middle];               // an odd count: the one in the middle
    }
    return (sorted[middle - 1] + sorted[middle]) / 2.0;      // even: average the two
}

static double spread(int[] numbers) {        // the standard deviation
    double average = mean(numbers);
    double total = 0;
    for (int value : numbers) {
        double distance = value - average;   // how far this value is from the mean
        total = total + distance * distance; // squared: below and above both count
    }
    return Math.sqrt(total / numbers.length);
}

static void show(String label, int[] numbers) {
    System.out.println(String.format("%-10s mean %5.2f, median %5.2f, spread %5.2f",
            label, mean(numbers), median(numbers), spread(numbers)));
}

public static void main(String[] args) {
    show("0 5 3 2", new int[] {0, 5, 3, 2});
    show("0 5 3 2 75", new int[] {0, 5, 3, 2, 75});
}
```
```python ex=stat1
def mean(numbers):                           # add them all up, divide by how many
    return sum(numbers) / len(numbers)       # Python's / always gives a decimal


def median(numbers):                         # the middle one, once sorted
    ordered = sorted(numbers)                # a sorted copy: the original stays
    middle = len(ordered) // 2
    if len(ordered) % 2 == 1:
        return ordered[middle]               # an odd count: the one in the middle
    return (ordered[middle - 1] + ordered[middle]) / 2   # even: average the two


def spread(numbers):                         # the standard deviation
    average = mean(numbers)
    total = 0
    for value in numbers:
        distance = value - average           # how far this value is from the mean
        total = total + distance * distance  # squared: below and above both count
    return (total / len(numbers)) ** 0.5     # a square root is the power 1/2 (M1)


def show(label, numbers):
    print(f"{label:<10} mean {mean(numbers):5.2f}, median {median(numbers):5.2f}, "
          f"spread {spread(numbers):5.2f}")


show("0 5 3 2", [0, 5, 3, 2])
show("0 5 3 2 75", [0, 5, 3, 2, 75])
```

The numbers agree with the hand work. Look at the second line: **one huge number drags the mean but hardly moves the median.** Adding 75 pushes the mean from 2.5 up to 17, a value that sits near none of the numbers in the pile. The median only moves from 2.5 to 3. When a pile has a few extreme values, the median describes the typical one better.

A list that is only a *sample* of something bigger is usually measured with n − 1 in the last division instead of n. Python's `statistics.stdev` does that, and `statistics.pstdev` divides by n as above.

::: later
System design reports response times as the median (called p50) and the 99th percentile (p99): the time that 99 out of 100 requests beat once they are sorted. The mean would hide the slow tail. In AI, inputs are usually *normalised* before training: subtract the mean and divide by the spread. The squared-distance idea comes back in M12, where a line is fitted by making the squared misses as small as possible.
:::

```java ex=statcheck hidden
import java.util.Arrays;

static double mean(int[] a) {
    long sum = 0;
    for (int v : a) {
        sum += v;
    }
    return (double) sum / a.length;
}

static double median(int[] a) {
    int[] s = a.clone();
    Arrays.sort(s);
    int m = s.length / 2;
    return s.length % 2 == 1 ? s[m] : (s[m - 1] + s[m]) / 2.0;
}

static double spread(int[] a) {
    double mu = mean(a);
    double t = 0;
    for (int v : a) {
        t += (v - mu) * (v - mu);
    }
    return Math.sqrt(t / a.length);
}

public static void main(String[] args) {
    int[] classic = {2, 4, 4, 4, 5, 5, 7, 9};
    boolean ok = mean(classic) == 5.0 && median(classic) == 4.5 && spread(classic) == 2.0;
    int[] small = {0, 5, 3, 2};
    int[] big = {0, 5, 3, 2, 75};
    ok = ok && mean(small) == 2.5 && median(small) == 2.5;
    ok = ok && Math.abs(spread(small) - Math.sqrt(3.25)) < 1e-12;
    ok = ok && String.format("%.2f", spread(small)).equals("1.80");
    ok = ok && mean(big) == 17.0 && median(big) == 3.0;
    ok = ok && String.format("%.2f", spread(big)).equals("29.04");
    ok = ok && 10 / 4 == 2 && (double) 10 / 4 == 2.5;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=statcheck hidden
import statistics

classic = [2, 4, 4, 4, 5, 5, 7, 9]
small = [0, 5, 3, 2]
big = [0, 5, 3, 2, 75]
ok = statistics.mean(classic) == 5 and statistics.median(classic) == 4.5
ok = ok and statistics.pstdev(classic) == 2.0
ok = ok and statistics.mean(small) == 2.5 and statistics.median(small) == 2.5
ok = ok and f"{statistics.pstdev(small):.2f}" == "1.80" and f"{statistics.pstdev(big):.2f}" == "29.04"
ok = ok and statistics.mean(big) == 17 and statistics.median(big) == 3
ok = ok and f"{statistics.stdev(small):.2f}" == "2.08" and 10 // 4 == 2 and 10 / 4 == 2.5
print("OK" if ok else "WRONG")
```

::: answer
**(b).** The mean adds everything up, so one huge number drags it along. The median is the middle number once the pile is sorted, and one huge number only takes the last place. The program on this card prints a mean of 2.50 and a median of 2.50 for the pile of four, and a mean of 17.00 and a median of 3.00 once 75 joins. This is why response times are reported as a median and a high percentile and not as a mean.

In symbols: (0 + 5 + 3 + 2 + 75) ÷ 5 = 85 ÷ 5 = 17. Sorted, the pile is 0, 2, 3, 5, 75, and its middle number is 3.
:::

@@shelf 7 random "Random numbers and entropy" "A rule that looks random, and what it takes to be truly unpredictable."

::: guess title="Will it repeat?"
A simple generator keeps one number x. At each step it replaces x by (5 × x + 3) mod 16, which means "multiply by 5, add 3, and keep the remainder after dividing by 16". It starts at 7, and the first step gives 6. After how many steps does it first come back to 7?<br>
(a) 4 steps<br>
(b) 16 steps<br>
(c) never<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A computer follows rules, so it cannot simply "be random". What it offers is a *pseudo-random* generator: a rule that turns one number into the next, so that the list looks random. The first number is the **seed**.

Here is the smallest useful rule. Multiply by 5, add 3, and wrap around at 16 (the remainder of Axiom 7).

In symbols: x<sub>next</sub> = (5 × x + 3) mod 16, starting from the seed x = 7. A rule of this shape (multiply, add, wrap) is called a *linear congruential generator*.

```java ex=rnd1
int x = 7;                                   // the seed
String line = "" + x;
for (int i = 0; i < 16; i++) {
    x = (5 * x + 3) % 16;                    // multiply, add, wrap at 16
    line = line + " " + x;
}
System.out.println(line);
```
```python ex=rnd1
x = 7                                        # the seed
line = str(x)
for i in range(16):
    x = (5 * x + 3) % 16                     # multiply, add, wrap at 16
    line = line + " " + str(x)
print(line)
```

The list looks jumbled, yet it is completely fixed. It visits every value from 0 to 15 exactly once, then returns to 7 and repeats: the rule has a *period* of 16. Run it again from the same seed and you get the same list. That is not a flaw: tests, simulations and AI training runs often want a "random" sequence they can replay.

::: fact src=openjdk-random,cpython-random
**Real generators are the same idea with bigger numbers.** Java's `Random` keeps a 48-bit state and moves it on with state = (state × 25214903917 + 11) mod 2<sup>48</sup>; it hands out the top bits. Python's `random` module uses a different rule, the Mersenne Twister, with 624 numbers of state. Both are fixed rules, so one seed always gives one list in one language, but the two languages give different lists.
:::

::: newpy
`print(*numbers)` prints the items of a list one after another, separated by spaces. `random.Random(7)` makes a generator with seed 7, and its `random()` gives a decimal from 0 up to (not including) 1.
:::

```java ex=rnd2 diff
import java.util.Random;

Random first = new Random(7);                // a generator that starts at seed 7
Random second = new Random(7);               // a second one with the same seed
String line = "";
boolean same = true;
for (int i = 0; i < 5; i++) {
    int number = first.nextInt(100);         // a number from 0 to 99
    same = same && number == second.nextInt(100);
    line = line + (i > 0 ? " " : "") + number;
}
System.out.println(line);
System.out.println("same seed, same numbers: " + (same ? "yes" : "no"));
```
```python ex=rnd2 diff
import random

first = random.Random(7)                     # a generator that starts at seed 7
second = random.Random(7)                    # a second one with the same seed
numbers = []
same = True
for i in range(5):
    number = int(first.random() * 100)       # a whole number from 0 to 99
    same = same and number == int(second.random() * 100)
    numbers.append(number)
print(*numbers)
print("same seed, same numbers:", "yes" if same else "no")
```

**Unpredictable numbers need entropy.** Anyone who knows the rule and sees a few outputs can work out the rest, so a plain generator must never guard a password or a key. For those, programs use *entropy*: real surprise taken from the world, such as the timing of key presses and tiny hardware noise, which the operating system collects. Entropy is counted in **bits**: a choice among N equally likely options carries log<sub>2</sub> N bits (M2).

In symbols: bits = log<sub>2</sub> N. A coin flip has N = 2, so 1 bit. A guess among N options takes up to N tries, so each extra bit of entropy doubles the work of an attacker.

```java ex=rnd3
static double bits(double options) {
    return Math.log(options) / Math.log(2);  // log base 2 (M2)
}

public static void main(String[] args) {
    System.out.println(String.format("a coin flip:       %5.2f bits", bits(2)));
    System.out.println(String.format("a die roll:        %5.2f bits", bits(6)));
    System.out.println(String.format("a 4-digit PIN:     %5.2f bits", bits(10000)));
    double password = Math.pow(62, 8);       // 62 symbols, 8 places
    System.out.println(String.format("8 letters/digits:  %5.2f bits", bits(password)));
}
```
```python ex=rnd3
import math


def bits(options):
    return math.log2(options)                # log base 2 (M2)


print(f"a coin flip:       {bits(2):5.2f} bits")
print(f"a die roll:        {bits(6):5.2f} bits")
print(f"a 4-digit PIN:     {bits(10000):5.2f} bits")
print(f"8 letters/digits:  {bits(62 ** 8):5.2f} bits")
```

("8 letters/digits" means 8 characters chosen at random from 62 symbols: 26 + 26 + 10.) Both languages have a generator that draws on the operating system's entropy: Java's `SecureRandom` and Python's `secrets`. Its numbers cannot be replayed, so all the program can print is a fact about them.

```java ex=rnd4
import java.security.SecureRandom;

SecureRandom secure = new SecureRandom();    // draws on the system's entropy
long a = secure.nextLong();
long b = secure.nextLong();
System.out.println("two secure numbers differ: " + (a != b ? "yes" : "no"));
```
```python ex=rnd4
import secrets

a = secrets.randbits(64)                     # 64 random bits from the system
b = secrets.randbits(64)
print("two secure numbers differ:", "yes" if a != b else "no")
```

::: later
Use the plain generator when you want speed or a replayable run (games, simulations, shuffling test data) and the secure one for anything an attacker could exploit (passwords, tokens, keys). Hashing and hash tables (Interlude B) lean on the same wrap-around arithmetic, and sampling, shuffling and random starts return in AI and system-design work, where reproducible runs depend on fixing a seed.
:::

```java ex=rndcheck hidden
import java.util.Random;

boolean ok = true;
int seen = 0;
for (int start = 0; start < 16; start++) {
    int x = start;
    int mask = 0;
    for (int i = 0; i < 16; i++) {
        mask |= 1 << x;
        x = (5 * x + 3) % 16;
    }
    ok = ok && mask == 0xFFFF && x == start;
}
int y = 7;
String line = "" + y;
for (int i = 0; i < 16; i++) {
    y = (5 * y + 3) % 16;
    line = line + " " + y;
}
ok = ok && line.equals("7 6 1 8 11 10 5 12 15 14 9 0 3 2 13 4 7");
long mask48 = (1L << 48) - 1;
for (long seed = -50; seed < 3000; seed++) {
    long state = (seed ^ 0x5DEECE66DL) & mask48;
    Random library = new Random(seed);
    for (int k = 0; k < 20; k++) {
        state = (state * 0x5DEECE66DL + 0xBL) & mask48;
        ok = ok && (int) (state >>> 16) == library.nextInt();
    }
}
ok = ok && 0x5DEECE66DL == 25214903917L && 0xBL == 11;
Random r = new Random(7);
ok = ok && r.nextInt(100) == 36 && r.nextInt(100) == 64 && r.nextInt(100) == 85;
ok = ok && r.nextInt(100) == 44 && r.nextInt(100) == 80;
double flips = Math.log(2) / Math.log(2);
ok = ok && flips == 1.0 && String.format("%.2f", Math.log(6) / Math.log(2)).equals("2.58");
ok = ok && String.format("%.2f", Math.log(10000) / Math.log(2)).equals("13.29");
ok = ok && String.format("%.2f", Math.log(Math.pow(62, 8)) / Math.log(2)).equals("47.63");
ok = ok && Math.pow(62, 8) == 218340105584896.0;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=rndcheck hidden
import math
import random

ok = True
for start in range(16):
    x, seen = start, set()
    for i in range(16):
        seen.add(x)
        x = (5 * x + 3) % 16
    ok = ok and len(seen) == 16 and x == start
rng = random.Random(7)
ok = ok and [int(rng.random() * 100) for _ in range(5)] == [32, 15, 65, 7, 53]
state = random.getstate()
ok = ok and state[0] == 3 and len(state[1]) == 625
ok = ok and [round(math.log2(n), 2) for n in (2, 6, 10000, 62 ** 8)] == [1.0, 2.58, 13.29, 47.63]
ok = ok and 62 ** 8 == 218340105584896
print("OK" if ok else "WRONG")
```

::: answer
**(b), 16 steps.** The number x can only be one of 16 values, 0 to 15, so the list must repeat before long (the pigeonhole of Axiom 25). This rule is a lucky one: it visits all 16 values once each and only then returns to 7. The program on this card prints `7 6 1 8 11 10 5 12 15 14 9 0 3 2 13 4 7`. A rule that looks random is still a rule, and the list it makes goes round and round.

In symbols: next x = (5 × x + 3) mod 16, so 7 → 38 mod 16 = 6, and 6 → 33 mod 16 = 1.
:::

@@shelf 8 sets "Sets" "A pile of different things, with no order and no repeats."

::: guess title="In one, not both"
Set a holds 1, 2, 3 and 4. Set b holds 3, 4 and 5. Which numbers are in exactly one of the two sets, but not in both? Write them: <span class="blank">&nbsp;</span>
:::

**What it is.** A *set* is a collection in which each thing appears at most once and the order does not matter. {1, 2, 3} and {3, 2, 1} and {1, 1, 2, 3} are the same set. Two questions about a set matter most: *is this thing in it?* and *what do two sets have in common?*

In symbols: x ∈ A means "x is a member of A". A ∪ B (union) holds everything that is in A or in B. A ∩ B (intersection) holds what is in both. A − B (difference) holds what is in A but not in B.

@@fig venn "1 2" "3 4" "5" | A = {1, 2, 3, 4} and B = {3, 4, 5}. The overlap is A ∩ B = {3, 4}.

::: newjava
A Java `Set<Integer>` holds each whole number at most once. A `TreeSet` keeps its members in order, so it prints in a steady order. (`HashSet` is the other common kind: usually faster, but it promises no order.) `addAll` adds the members of another set, `retainAll` keeps only the ones also in another set, and `removeAll` removes the ones that are in another set. They change the set they are called on, so each line below starts from a copy. Python writes the same four ideas as `|`, `&`, `-` and `^` on sets, and `sorted(...)` gives the members in order.
:::

```java ex=set1
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

Set<Integer> a = new TreeSet<>(List.of(1, 2, 3, 4));
Set<Integer> b = new TreeSet<>(List.of(3, 4, 5));
Set<Integer> union = new TreeSet<>(a);       // a copy of a ...
union.addAll(b);                             // ... plus everything in b
Set<Integer> both = new TreeSet<>(a);
both.retainAll(b);                           // keep only what is also in b
Set<Integer> onlyA = new TreeSet<>(a);
onlyA.removeAll(b);                          // take away what is in b
Set<Integer> oneOnly = new TreeSet<>(union);
oneOnly.removeAll(both);                     // in one of them, not in both
System.out.println("union          " + union);
System.out.println("both           " + both);
System.out.println("a without b    " + onlyA);
System.out.println("one, not both  " + oneOnly);
```
```python ex=set1
a = {1, 2, 3, 4}
b = {3, 4, 5}
print(f"union          {sorted(a | b)}")     # everything in a or in b
print(f"both           {sorted(a & b)}")     # only what is in both
print(f"a without b    {sorted(a - b)}")     # in a, not in b
print(f"one, not both  {sorted(a ^ b)}")     # in exactly one of them
```

**Bits are sets in disguise.** The operations of Axiom 18 are these four operations. Read each 1-bit of a number as "this position is in the set". Then 12 (binary 1100) is the set {2, 3} and 10 (1010) is the set {1, 3}.

| Set idea | Bit operation | Result for 12 and 10 |
|:--|:--|:--|
| both (intersection) | `12 & 10` | 8 = 1000, the set {3} |
| either (union) | `12 | 10` | 14 = 1110, the set {1, 2, 3} |
| one, not both | `12 ^ 10` | 6 = 0110, the set {1, 2} |
| 12 without 10 | `12 & ~10` | 4 = 0100, the set {2} |

**The question that sets answer best: have I seen this before?** Looking something up in a hash-based set takes about one step, however big the set is, because the item's hash code points straight at its place (Interlude B). Looking through a list takes up to n steps.

```java ex=set2
import java.util.HashSet;
import java.util.Set;

int[] ids = {3, 1, 4, 1, 5};
Set<Integer> seen = new HashSet<>();
for (int item : ids) {
    if (seen.contains(item)) {               // one step, however big the set is
        System.out.println("first repeat: " + item);
        break;                               // stop early (Axiom 21)
    }
    seen.add(item);
}
```
```python ex=set2
ids = [3, 1, 4, 1, 5]
seen = set()
for item in ids:
    if item in seen:                         # one step, however big the set is
        print("first repeat:", item)
        break                                # stop early (Axiom 21)
    seen.add(item)
```

::: later
"Have I seen it?" is the first container to reach for in problems about repeats, pairs and lookups. Graph walks keep a set of visited dots so that they never go in circles (M11). In databases, a join on a key is an intersection of keys, and a union of two tables is a union of rows. Interlude A shows the sets, maps and lists side by side.
:::

```java ex=setcheck hidden
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

boolean ok = true;
for (int x = 0; x < 64; x++) {
    for (int y = 0; y < 64; y++) {
        Set<Integer> a = new TreeSet<>();
        Set<Integer> b = new TreeSet<>();
        for (int bit = 0; bit < 6; bit++) {
            if (((x >> bit) & 1) == 1) {
                a.add(bit);
            }
            if (((y >> bit) & 1) == 1) {
                b.add(bit);
            }
        }
        Set<Integer> both = new TreeSet<>(a);
        both.retainAll(b);
        Set<Integer> union = new TreeSet<>(a);
        union.addAll(b);
        Set<Integer> oneOnly = new TreeSet<>(union);
        oneOnly.removeAll(both);
        Set<Integer> without = new TreeSet<>(a);
        without.removeAll(b);
        int andBits = 0;
        for (int bit : both) {
            andBits |= 1 << bit;
        }
        int orBits = 0;
        for (int bit : union) {
            orBits |= 1 << bit;
        }
        int xorBits = 0;
        for (int bit : oneOnly) {
            xorBits |= 1 << bit;
        }
        int diffBits = 0;
        for (int bit : without) {
            diffBits |= 1 << bit;
        }
        ok = ok && andBits == (x & y) && orBits == (x | y) && xorBits == (x ^ y);
        ok = ok && diffBits == (x & ~y & 63);
    }
}
ok = ok && (12 & 10) == 8 && (12 | 10) == 14 && (12 ^ 10) == 6 && (12 & ~10) == 4;
Set<Integer> seen = new HashSet<>();
int found = -1;
for (int id : new int[] {3, 1, 4, 1, 5}) {
    if (!seen.add(id)) {
        found = id;
        break;
    }
}
ok = ok && found == 1;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=setcheck hidden
ok = True
for x in range(64):
    for y in range(64):
        a = {bit for bit in range(6) if (x >> bit) & 1}
        b = {bit for bit in range(6) if (y >> bit) & 1}
        def bits(s):
            return sum(1 << bit for bit in s)
        ok = ok and bits(a & b) == x & y and bits(a | b) == x | y and bits(a ^ b) == x ^ y
        ok = ok and bits(a - b) == (x & ~y & 63)
ok = ok and 12 & 10 == 8 and 12 | 10 == 14 and 12 ^ 10 == 6 and 12 & ~10 == 4
seen, found = set(), None
for id in [3, 1, 4, 1, 5]:
    if id in seen:
        found = id
        break
    seen.add(id)
ok = ok and found == 1
print("OK" if ok else "WRONG")
```

::: answer
**1, 2 and 5.** The numbers 3 and 4 sit in both sets, so they are left out. The program on this card asks four questions about these two sets: the union `[1, 2, 3, 4, 5]`, what is in both `[3, 4]`, `a` without `b` `[1, 2]`, and this one, `[1, 2, 5]` for one, not both. Python writes it `a ^ b`, the same XOR as in Axiom 17, applied to sets.

In symbols: (in a or b) minus (in a and b) = {1, 2, 3, 4, 5} minus {3, 4} = {1, 2, 5}.
:::

@@shelf 9 vectors "Vectors" "A short list of numbers that is treated as one thing."

::: guess title="How long is the arrow?"
An arrow goes 3 steps east and then 4 steps north. How long is the arrow itself, measured in a straight line from its start to its end?<br>
(a) 7<br>
(b) 5<br>
(c) 3.5<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A *vector* is a list of numbers treated as a single object. It can be a point on a map (x and y), an arrow with a direction and a length, a colour (red, green and blue), or the 1,000 numbers that an AI model uses to describe the meaning of a sentence. You do arithmetic on whole vectors, one place at a time.

- **Add** two vectors: add the numbers in the same places. Mixing red light (255, 0, 0) with green light (0, 255, 0) gives (255, 255, 0), which is yellow.
- **Scale** a vector: multiply every place by the same number (a single ordinary number like this is called a *scalar*). Doubling (3, 4) gives (6, 8): the same direction, twice as long.
- **Length**: by Pythagoras, the arrow (3, 4) has length √(3<sup>2</sup> + 4<sup>2</sup>) = 5.
- **Dot product**: multiply place by place, then add the results. It says how much two vectors point the same way.

@@fig vec 3 4 | The vector (3, 4): go 3 across and 4 up. Its length is 5 (the 3-4-5 triangle).

In symbols: u + v = (u<sub>1</sub> + v<sub>1</sub>, u<sub>2</sub> + v<sub>2</sub>, …). k × v = (k × v<sub>1</sub>, k × v<sub>2</sub>, …). |v| = √(v<sub>1</sub><sup>2</sup> + v<sub>2</sub><sup>2</sup> + …). u · v = u<sub>1</sub>v<sub>1</sub> + u<sub>2</sub>v<sub>2</sub> + …. Notice that v · v = |v|<sup>2</sup>, so a length is the square root of a vector's dot product with itself.

For two vectors, cos θ = (u · v) ÷ (|u| × |v|), where θ is the angle between them. It is 1 when they point the same way and 0 when they are at right angles.

::: newjava
`int[] u = {3, 4};` is a row of numbers (Axiom 23), `u[0]` is its first number, and `u.length` is how many it holds. `new int[n]` makes a row of `n` zeros. A method can give back a whole row (`static int[] add(...)`). `Arrays.toString(row)` turns a row into text such as `[3, 4]`.
:::

```java ex=vec1
import java.util.Arrays;

static int[] add(int[] u, int[] v) {         // add place by place
    int[] sum = new int[u.length];
    for (int i = 0; i < u.length; i++) {
        sum[i] = u[i] + v[i];
    }
    return sum;
}

static int dot(int[] u, int[] v) {           // multiply place by place, then add up
    int total = 0;
    for (int i = 0; i < u.length; i++) {
        total = total + u[i] * v[i];
    }
    return total;
}

static double length(int[] v) {              // Pythagoras: root of v . v
    return Math.sqrt(dot(v, v));
}

public static void main(String[] args) {
    int[] red = {255, 0, 0};                 // a colour: red, green, blue
    int[] green = {0, 255, 0};
    System.out.println("red + green = " + Arrays.toString(add(red, green)));
    System.out.println("length of (3, 4) = " + length(new int[] {3, 4}));

    int[] a = {1, 2, 0};
    int[] b = {2, 4, 0};                     // the same direction as a, twice as long
    int[] c = {0, 0, 3};                     // at right angles to a
    System.out.println("a . b = " + dot(a, b) + ", a . c = " + dot(a, c));
    double cosine = dot(a, b) / (length(a) * length(b));
    System.out.println(String.format("cosine of a and b: %.2f", cosine));
}
```
```python ex=vec1
def add(u, v):                               # add place by place
    return [p + q for p, q in zip(u, v)]


def dot(u, v):                               # multiply place by place, then add up
    total = 0
    for p, q in zip(u, v):
        total = total + p * q
    return total


def length(v):                               # Pythagoras: root of v . v
    return dot(v, v) ** 0.5


red = [255, 0, 0]                            # a colour: red, green, blue
green = [0, 255, 0]
print("red + green =", add(red, green))
print("length of (3, 4) =", length([3, 4]))

a = [1, 2, 0]
b = [2, 4, 0]                                # the same direction as a, twice as long
c = [0, 0, 3]                                # at right angles to a
print(f"a . b = {dot(a, b)}, a . c = {dot(a, c)}")
cosine = dot(a, b) / (length(a) * length(b))
print(f"cosine of a and b: {cosine:.2f}")
```

**Where this shows up in AI.** A model turns a word, a sentence or a picture into a vector of hundreds or thousands of numbers, called an *embedding*. Things with similar meaning get vectors that point the same way, so the cosine (or the dot product) of two embeddings measures how alike they are, just as above: 1 for "the same direction", 0 for "unrelated".

::: later
Vectors are why Python lists of numbers, Java arrays and later NumPy-style libraries are everywhere in AI. A distance between two points is the length of the difference of their vectors. A dot product is also the core of one neuron (M12): multiply the inputs by weights and add up.
:::

```java ex=veccheck hidden
static int dot(int[] u, int[] v) {
    int t = 0;
    for (int i = 0; i < u.length; i++) {
        t += u[i] * v[i];
    }
    return t;
}

public static void main(String[] args) {
    boolean ok = Math.sqrt(dot(new int[] {3, 4}, new int[] {3, 4})) == 5.0;
    ok = ok && dot(new int[] {1, 2, 0}, new int[] {2, 4, 0}) == 10;
    ok = ok && dot(new int[] {1, 2, 0}, new int[] {0, 0, 3}) == 0;
    ok = ok && dot(new int[] {3, 4}, new int[] {1, 2}) == 11;
    ok = ok && 255 + 0 == 255 && 3 * 2 == 6 && 4 * 2 == 8;
    for (int x = -20; x <= 20; x++) {
        for (int y = -20; y <= 20; y++) {
            int[] v = {x, y};
            int[] w = {2 * x, 2 * y};
            ok = ok && dot(v, v) == x * x + y * y && dot(w, w) == 4 * dot(v, v);
        }
    }
    double c = 10 / (Math.sqrt(5) * Math.sqrt(20));
    ok = ok && String.format("%.2f", c).equals("1.00");
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=veccheck hidden
import math


def dot(u, v):
    return sum(p * q for p, q in zip(u, v))


ok = math.sqrt(dot([3, 4], [3, 4])) == 5.0 and dot([1, 2, 0], [2, 4, 0]) == 10
ok = ok and dot([1, 2, 0], [0, 0, 3]) == 0 and dot([3, 4], [1, 2]) == 11
for x in range(-20, 21):
    for y in range(-20, 21):
        ok = ok and dot([x, y], [x, y]) == x * x + y * y
        ok = ok and dot([2 * x, 2 * y], [2 * x, 2 * y]) == 4 * dot([x, y], [x, y])
ok = ok and f"{10 / (math.sqrt(5) * math.sqrt(20)):.2f}" == "1.00"
print("OK" if ok else "WRONG")
```

::: answer
**(b), 5.** The 3 and the 4 are the two short sides of a right-angled triangle, and the arrow is its long side. The program on this card prints `length of (3, 4) = 5.0`. It gets there by taking the dot product of the arrow with itself, multiplying place by place and adding, and then the square root.

In symbols: length(3, 4) = √(3 × 3 + 4 × 4) = √25 = 5.
:::

@@shelf 10 matrices "Matrices" "A table of numbers that turns one vector into another."

::: guess title="Turn it twice"
The matrix `[0, -1, 1, 0]` makes a quarter turn: it takes the point (3, 1) to (−1, 3). Turn the new point (−1, 3) a quarter turn again. Where does it land?<br>
(a) (−3, −1)<br>
(b) (3, −1)<br>
(c) (1, −3)<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A *matrix* is a rectangle of numbers. Its job is to turn a vector into a new vector. Each place of the answer is a dot product (M9) of one row of the matrix with the vector.

In symbols: a 2 × 2 matrix with rows (a, b) and (c, d) turns the vector (x, y) into (a × x + b × y, c × x + d × y).

Three small matrices show what that can do to the point (3, 1):

| Matrix rows | Effect | Point (3, 1) becomes |
|:--|:--|:--|
| (2, 0) and (0, 2) | scale: twice as far from the middle | (6, 2) |
| (0, −1) and (1, 0) | turn a quarter of a turn, anticlockwise | (−1, 3) |
| (−1, 0) and (0, 1) | mirror left and right | (−3, 1) |

@@fig rotate 3 1 | A quarter turn takes (3, 1) to (−1, 3): the length stays the same, the direction turns.

**Doing two steps as one.** To apply one matrix and then another, first multiply the two matrices to make a single new one. Entry by entry, each place of the product is a dot product of a row of the first matrix with a column of the second. Turning a quarter turn twice must be a half turn, which sends (x, y) to (−x, −y). The multiplication below gets that answer by itself.

In symbols: rows (a, b), (c, d) times rows (e, f), (g, h) = rows (ae + bg, af + bh), (ce + dg, cf + dh).

::: newjava
We store a 2 × 2 matrix as a row of four numbers, read row by row: `{a, b, c, d}`. So `m[0]` is a, `m[1]` is b, `m[2]` is c and `m[3]` is d.
:::

```java ex=mat1
import java.util.Arrays;

static int[] apply(int[] m, int x, int y) {  // matrix times the point (x, y)
    return new int[] {m[0] * x + m[1] * y, m[2] * x + m[3] * y};
}

static int[] multiply(int[] m, int[] n) {    // matrix times matrix
    return new int[] {
        m[0] * n[0] + m[1] * n[2], m[0] * n[1] + m[1] * n[3],
        m[2] * n[0] + m[3] * n[2], m[2] * n[1] + m[3] * n[3]
    };
}

public static void main(String[] args) {
    int[] twice = {2, 0, 0, 2};
    int[] quarter = {0, -1, 1, 0};           // a quarter turn
    System.out.println("scale by 2: " + Arrays.toString(apply(twice, 3, 1)));
    System.out.println("quarter turn: " + Arrays.toString(apply(quarter, 3, 1)));
    int[] half = multiply(quarter, quarter); // a quarter turn, twice
    System.out.println("quarter times quarter: " + Arrays.toString(half));
    System.out.println("half turn: " + Arrays.toString(apply(half, 3, 1)));
}
```
```python ex=mat1
def apply(m, x, y):                          # matrix times the point (x, y)
    return [m[0] * x + m[1] * y, m[2] * x + m[3] * y]


def multiply(m, n):                          # matrix times matrix
    return [m[0] * n[0] + m[1] * n[2], m[0] * n[1] + m[1] * n[3],
            m[2] * n[0] + m[3] * n[2], m[2] * n[1] + m[3] * n[3]]


twice = [2, 0, 0, 2]
quarter = [0, -1, 1, 0]                      # a quarter turn
print("scale by 2:", apply(twice, 3, 1))
print("quarter turn:", apply(quarter, 3, 1))
half = multiply(quarter, quarter)            # a quarter turn, twice
print("quarter times quarter:", half)
print("half turn:", apply(half, 3, 1))
```

::: later
Graphics turns, stretches and moves every point of an image with matrices. In AI, one layer of a neural network is a matrix times a vector (a dot product for each neuron, M9) followed by a squashing step (M12). A matrix can also hold a whole graph (M11): a 1 in row i and column j means "dot i is joined to dot j".
:::

```java ex=matcheck hidden
import java.util.Arrays;

static int[] apply(int[] m, int x, int y) {
    return new int[] {m[0] * x + m[1] * y, m[2] * x + m[3] * y};
}

static int[] multiply(int[] m, int[] n) {
    return new int[] {
        m[0] * n[0] + m[1] * n[2], m[0] * n[1] + m[1] * n[3],
        m[2] * n[0] + m[3] * n[2], m[2] * n[1] + m[3] * n[3]
    };
}

public static void main(String[] args) {
    boolean ok = true;
    int[] quarter = {0, -1, 1, 0};
    int[] half = multiply(quarter, quarter);
    ok = ok && Arrays.equals(half, new int[] {-1, 0, 0, -1});
    ok = ok && Arrays.equals(apply(new int[] {2, 0, 0, 2}, 3, 1), new int[] {6, 2});
    ok = ok && Arrays.equals(apply(quarter, 3, 1), new int[] {-1, 3});
    ok = ok && Arrays.equals(apply(new int[] {-1, 0, 0, 1}, 3, 1), new int[] {-3, 1});
    ok = ok && Arrays.equals(apply(half, 3, 1), new int[] {-3, -1});
    for (int x = -9; x <= 9; x++) {
        for (int y = -9; y <= 9; y++) {
            int[] once = apply(quarter, x, y);
            int[] twiceStep = apply(quarter, once[0], once[1]);
            ok = ok && Arrays.equals(twiceStep, apply(half, x, y));
            ok = ok && once[0] * once[0] + once[1] * once[1] == x * x + y * y;
        }
    }
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=matcheck hidden
def apply(m, x, y):
    return [m[0] * x + m[1] * y, m[2] * x + m[3] * y]


def multiply(m, n):
    return [m[0] * n[0] + m[1] * n[2], m[0] * n[1] + m[1] * n[3],
            m[2] * n[0] + m[3] * n[2], m[2] * n[1] + m[3] * n[3]]


quarter = [0, -1, 1, 0]
half = multiply(quarter, quarter)
ok = half == [-1, 0, 0, -1] and apply([2, 0, 0, 2], 3, 1) == [6, 2]
ok = ok and apply(quarter, 3, 1) == [-1, 3] and apply([-1, 0, 0, 1], 3, 1) == [-3, 1]
ok = ok and apply(half, 3, 1) == [-3, -1]
for x in range(-9, 10):
    for y in range(-9, 10):
        once = apply(quarter, x, y)
        ok = ok and apply(quarter, *once) == apply(half, x, y)
        ok = ok and once[0] ** 2 + once[1] ** 2 == x * x + y * y
print("OK" if ok else "WRONG")
```

::: answer
**(a), (−3, −1).** Two quarter turns make a half turn, and a half turn sends every point to the opposite side of the middle. The program on this card prints `quarter turn: [-1, 3]`. It then multiplies the quarter-turn matrix by itself and gets `[-1, 0, 0, -1]`, and that matrix sends (3, 1) to `half turn: [-3, -1]`.

In symbols: a quarter turn sends (x, y) to (−y, x). Twice over, (3, 1) → (−1, 3) → (−3, −1).
:::

@@shelf 11 graphs "Graphs" "Dots joined by lines: the shape of roads, friends and links."

::: guess title="Handshakes"
A graph has 5 edges, the lines between its dots. For every dot, count how many edges touch it (its degree), and add those counts up over all the dots. What total do you get?<br>
(a) 5<br>
(b) 10<br>
(c) it depends on the graph<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A *graph* is a set of dots, called **nodes**, and lines between them, called **edges**. It says who is joined to whom and nothing else: how the picture is drawn does not matter. Roads between towns, friends in a network, web pages that link to each other and the steps of a recipe are all graphs.

@@fig graph 0-1 0-2 1-2 2-3 3-4 | Five nodes and five edges. The number beside each node is its degree, the count of edges that touch it.

A few words are worth knowing.

- The **degree** of a node is the number of edges that touch it.
- A **path** is a walk along edges from one node to another. A **cycle** is a path that comes back to where it started (here 0, 1, 2 and back to 0).
- A graph is **connected** if there is a path between every two nodes.
- A **tree** is a connected graph with no cycle. Remove the edge between 1 and 2 above and what is left is a tree: 5 nodes and 4 edges.
- Edges can be **directed** (one-way arrows, like links between web pages) or **weighted** (a number on each edge, like a distance or a cost).

The simplest way to keep a graph in a program is a list of its edges. From the list we can count the degrees, and the counts show something that is always true.

In symbols: the sum of all degrees = 2 × (the number of edges). Each edge has two ends, so it adds 1 to the degree of each of its two nodes. Here 2 + 2 + 3 + 2 + 1 = 10 = 2 × 5.

::: newjava
`int[][] edges = {{0, 1}, {0, 2}};` is a row of rows: each inner pair `{0, 1}` is one edge, and `edges[0][1]` means "the second number of the first pair". `for (int[] edge : edges)` visits the pairs one at a time, and `degree[edge[0]]++` adds 1 to a counter, as in Axiom 19. Python writes each edge as a pair of numbers in a list.
:::

```java ex=graph1
import java.util.Arrays;

int[][] edges = {{0, 1}, {0, 2}, {1, 2}, {2, 3}, {3, 4}};   // each pair joins two nodes
int[] degree = new int[5];                   // one counter per node
for (int[] edge : edges) {
    degree[edge[0]]++;                       // each edge touches two nodes
    degree[edge[1]]++;
}
int total = 0;
for (int d : degree) {
    total = total + d;
}
System.out.println("degrees: " + Arrays.toString(degree));
System.out.println("sum of degrees: " + total
        + ", twice the edges: " + 2 * edges.length);
```
```python ex=graph1
edges = [(0, 1), (0, 2), (1, 2), (2, 3), (3, 4)]   # each pair joins two nodes
degree = [0] * 5                             # one counter per node
for first, second in edges:
    degree[first] = degree[first] + 1        # each edge touches two nodes
    degree[second] = degree[second] + 1
total = 0
for d in degree:
    total = total + d
print("degrees:", degree)
print("sum of degrees:", total, end=", ")
print("twice the edges:", 2 * len(edges))
```

::: later
Almost every "find a route", "can these be done in some order?" and "how many groups are there?" problem is a graph problem in disguise. A walk through a graph keeps a *visited* set (M8) so that it never goes in circles. A grid of cells is a graph, and so is a family tree, a folder structure and the call chain of Axiom 22. Shortest-path and ordering problems come in the later layers, and system design draws its boxes and arrows as graphs.
:::

```java ex=graphcheck hidden
import java.util.Random;

boolean ok = true;
int[][] edges = {{0, 1}, {0, 2}, {1, 2}, {2, 3}, {3, 4}};
int[] degree = new int[5];
for (int[] edge : edges) {
    degree[edge[0]]++;
    degree[edge[1]]++;
}
ok = ok && degree[0] == 2 && degree[1] == 2 && degree[2] == 3;
ok = ok && degree[3] == 2 && degree[4] == 1;
Random random = new Random(3);
for (int round = 0; round < 500; round++) {
    int nodes = 2 + random.nextInt(8);
    int count = random.nextInt(15);
    int[] d = new int[nodes];
    for (int i = 0; i < count; i++) {
        int a = random.nextInt(nodes);
        int b = random.nextInt(nodes);
        d[a]++;
        d[b]++;
    }
    int sum = 0;
    for (int x : d) {
        sum += x;
    }
    ok = ok && sum == 2 * count;
}
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=graphcheck hidden
import random

ok = True
edges = [(0, 1), (0, 2), (1, 2), (2, 3), (3, 4)]
degree = [0] * 5
for a, b in edges:
    degree[a] += 1
    degree[b] += 1
ok = ok and degree == [2, 2, 3, 2, 1] and sum(degree) == 2 * len(edges) == 10
rng = random.Random(3)
for _ in range(500):
    nodes, count = 2 + rng.randrange(8), rng.randrange(15)
    d = [0] * nodes
    for _ in range(count):
        d[rng.randrange(nodes)] += 1
        d[rng.randrange(nodes)] += 1
    ok = ok and sum(d) == 2 * count
print("OK" if ok else "WRONG")
```

::: answer
**(b), 10.** Every edge has two ends, so it is counted once at each of its two dots: twice in all. The total is always twice the number of edges, however the graph is drawn. The program on this card prints `degrees: [2, 2, 3, 2, 1]` and then `sum of degrees: 10, twice the edges: 10`.

In symbols: the sum of all the degrees = 2 × (number of edges) = 2 × 5 = 10.
:::

@@shelf 12 fit "Fitting a line" "Learning a rule from examples: guess, measure the miss, nudge."

::: guess title="Guess the slope"
Four points lie roughly along a line: (1, 2), (2, 3), (3, 5) and (4, 4). Imagine the straight line that fits them best. About how much does it rise for each step to the right? That is its slope. Write your guess: <span class="blank">&nbsp;</span>
:::

**What it is.** You have points that lie roughly along a line, for instance (1, 2), (2, 3), (3, 5) and (4, 4). Find the straight line y = m × x + c that comes closest. Here m is the *slope* (how steeply the line climbs) and c is the *intercept* (the height of the line at x = 0).

For a line, the **miss** at a point is the prediction minus the truth. Misses can be above or below, so we square them: squares are never negative, and a big miss counts much more than a small one. The best line has the smallest total of squared misses. This is the method of *least squares*, and it is the simplest case of "training a model".

In symbols: choose m and c to make the total Σ (m × x<sub>i</sub> + c − y<sub>i</sub>)<sup>2</sup> as small as possible. The answer has a formula: m = Σ (x<sub>i</sub> − x̄)(y<sub>i</sub> − ȳ) ÷ Σ (x<sub>i</sub> − x̄)<sup>2</sup> and c = ȳ − m × x̄, where x̄ and ȳ are the means (M6).

By hand: x̄ = 2.5 and ȳ = 3.5. The top is (−1.5)(−1.5) + (−0.5)(−0.5) + (0.5)(1.5) + (1.5)(0.5) = 4. The bottom is 2.25 + 0.25 + 0.25 + 2.25 = 5. So m = 4 ÷ 5 = 0.8, and c = 3.5 − 0.8 × 2.5 = 1.5.

@@fig fitline | The four points, the line y = 0.8x + 1.5 and the miss at each point.

```java ex=fit1
double[] xs = {1, 2, 3, 4};
double[] ys = {2, 3, 5, 4};
double meanX = 0;
double meanY = 0;
for (int i = 0; i < xs.length; i++) {
    meanX = meanX + xs[i] / xs.length;       // adds up to the mean (M6)
    meanY = meanY + ys[i] / ys.length;
}
double top = 0;
double bottom = 0;
for (int i = 0; i < xs.length; i++) {
    top = top + (xs[i] - meanX) * (ys[i] - meanY);
    bottom = bottom + (xs[i] - meanX) * (xs[i] - meanX);
}
double slope = top / bottom;
double intercept = meanY - slope * meanX;
System.out.println("slope " + slope + ", intercept " + intercept);
System.out.println("prediction at x = 5: " + (slope * 5 + intercept));
```
```python ex=fit1
xs = [1, 2, 3, 4]
ys = [2, 3, 5, 4]
mean_x = 0
mean_y = 0
for i in range(len(xs)):
    mean_x = mean_x + xs[i] / len(xs)        # adds up to the mean (M6)
    mean_y = mean_y + ys[i] / len(ys)
top = 0
bottom = 0
for i in range(len(xs)):
    top = top + (xs[i] - mean_x) * (ys[i] - mean_y)
    bottom = bottom + (xs[i] - mean_x) * (xs[i] - mean_x)
slope = top / bottom
intercept = mean_y - slope * mean_x
print("slope", slope, end=", ")
print("intercept", intercept)
print("prediction at x = 5:", slope * 5 + intercept)
```

**The same answer by guess and refine.** For most models there is no tidy formula, so computers *learn* the numbers by the method of Layer 1, block 11. Start with a bad guess (a flat line at 0). Measure how wrong it is. Work out which way to nudge m and c so that the total miss shrinks. Take a small step that way, and repeat. Training an AI model is exactly this loop, with millions of numbers in place of two.

In symbols: m<sub>new</sub> = m − r × (the slope of the error with respect to m), and the same for c. Here r is the *learning rate*, the size of each nudge. For the mean squared miss, those slopes are (2 ÷ n) × Σ miss × x and (2 ÷ n) × Σ miss.

```java ex=fit2
double[] xs = {1, 2, 3, 4};
double[] ys = {2, 3, 5, 4};
double m = 0;                                // first guess: a flat line at 0
double c = 0;
double rate = 0.05;                          // how big each nudge is
for (int step = 0; step <= 2000; step++) {
    double pullM = 0;                        // which way, and how hard, to nudge
    double pullC = 0;
    double error = 0;
    for (int i = 0; i < xs.length; i++) {
        double miss = (m * xs[i] + c) - ys[i];      // prediction minus truth
        pullM = pullM + 2 * miss * xs[i] / xs.length;
        pullC = pullC + 2 * miss / xs.length;
        error = error + miss * miss / xs.length;    // mean squared miss
    }
    if (step == 0 || step == 2000) {
        System.out.println(String.format(
                "step %4d: slope %.3f, intercept %.3f, error %.2f", step, m, c, error));
    }
    m = m - rate * pullM;                    // nudge both numbers downhill
    c = c - rate * pullC;
}
```
```python ex=fit2
xs = [1, 2, 3, 4]
ys = [2, 3, 5, 4]
m = 0                                        # first guess: a flat line at 0
c = 0
rate = 0.05                                  # how big each nudge is
for step in range(2001):
    pull_m = 0                               # which way, and how hard, to nudge
    pull_c = 0
    error = 0
    for i in range(len(xs)):
        miss = (m * xs[i] + c) - ys[i]       # prediction minus truth
        pull_m = pull_m + 2 * miss * xs[i] / len(xs)
        pull_c = pull_c + 2 * miss / len(xs)
        error = error + miss * miss / len(xs)       # mean squared miss
    if step == 0 or step == 2000:
        print(f"step {step:4d}: slope {m:.3f}, intercept {c:.3f}, error {error:.2f}")
    m = m - rate * pull_m                    # nudge both numbers downhill
    c = c - rate * pull_c
```

After 2,000 small nudges the loop lands on the same line as the formula, and the error has fallen from 13.50 to 0.45.

**From a number to a probability.** A line can predict any number. For a yes-or-no question we want a probability between 0 and 1, so the line's output is passed through a *squashing* function, the **sigmoid**. It turns big negative numbers into values near 0, big positive numbers into values near 1, and 0 into exactly one half.

In symbols: sigmoid(z) = 1 ÷ (1 + e<sup>−z</sup>), where e ≈ 2.718 (it is the base of the natural logarithm of M2). A line followed by a sigmoid is called *logistic regression*.

Say a line fitted to pass-or-fail results came out as z = −3 + 1.2 × (hours studied), with made-up numbers. The sigmoid turns each z into the chance of passing.

::: newjava
`Math.exp(x)` is e to the power x (Python: `math.exp(x)`).
:::

```java ex=fit3
static double sigmoid(double z) {
    return 1 / (1 + Math.exp(-z));           // squashes any number into 0 to 1
}

public static void main(String[] args) {
    double[] hours = {1, 2.5, 4};
    for (double h : hours) {
        double z = -3 + 1.2 * h;             // the line
        System.out.println(String.format("%.1f hours: z = %5.2f, chance %.2f",
                h, z, sigmoid(z)));
    }
}
```
```python ex=fit3
import math

def sigmoid(z):
    return 1 / (1 + math.exp(-z))            # squashes any number into 0 to 1

for h in (1, 2.5, 4):
    z = -3 + 1.2 * h                         # the line
    print(f"{h:.1f} hours: z = {z:5.2f}, chance {sigmoid(z):.2f}")
```

::: later
Machine learning in miniature: a model, a measure of the miss, and a guess-and-refine loop. A neuron in the AI chapters is a dot product (M9) plus a squash such as the sigmoid or the ReLU (Axiom 15); a layer is a matrix (M10) of neurons. Block 11, *Guess and refine*, is the same loop.
:::

```java ex=fitcheck hidden
boolean ok = true;
double[] xs = {1, 2, 3, 4};
double[] ys = {2, 3, 5, 4};
double bestError = Double.MAX_VALUE;
double bestM = 0;
double bestC = 0;
for (int mi = -200; mi <= 300; mi++) {
    for (int ci = -200; ci <= 400; ci++) {
        double m = mi / 100.0;
        double c = ci / 100.0;
        double e = 0;
        for (int i = 0; i < 4; i++) {
            double miss = m * xs[i] + c - ys[i];
            e += miss * miss;
        }
        if (e < bestError) {
            bestError = e;
            bestM = m;
            bestC = c;
        }
    }
}
ok = ok && Math.abs(bestM - 0.8) < 1e-9 && Math.abs(bestC - 1.5) < 1e-9;
ok = ok && Math.abs(bestError / 4 - 0.45) < 1e-9;
double sumMiss = 0;
for (int i = 0; i < 4; i++) {
    sumMiss += 0.8 * xs[i] + 1.5 - ys[i];
}
ok = ok && Math.abs(sumMiss) < 1e-9;
double flat = 0;
for (int i = 0; i < 4; i++) {
    flat += ys[i] * ys[i] / 4;
}
ok = ok && flat == 13.5;
ok = ok && 1 / (1 + Math.exp(0)) == 0.5;
ok = ok && String.format("%.2f", 1 / (1 + Math.exp(1.8))).equals("0.14");
ok = ok && String.format("%.2f", 1 / (1 + Math.exp(-1.8))).equals("0.86");
ok = ok && String.format("%.2f", 1 / (1 + Math.exp(-2))).equals("0.88");
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=fitcheck hidden
import math

xs, ys = [1, 2, 3, 4], [2, 3, 5, 4]
best = min(((sum((m / 100 * x + c / 100 - y) ** 2 for x, y in zip(xs, ys)), m, c)
            for m in range(-200, 301) for c in range(-200, 401)))
ok = best[1] == 80 and best[2] == 150 and abs(best[0] / 4 - 0.45) < 1e-9
ok = ok and abs(sum(0.8 * x + 1.5 - y for x, y in zip(xs, ys))) < 1e-9
ok = ok and sum(y * y for y in ys) / 4 == 13.5
sig = lambda z: 1 / (1 + math.exp(-z))
ok = ok and sig(0) == 0.5 and f"{sig(-1.8):.2f}" == "0.14" and f"{sig(1.8):.2f}" == "0.86"
ok = ok and f"{sig(2):.2f}" == "0.88"
print("OK" if ok else "WRONG")
```

::: answer
**0.8.** The best line is y = 0.8 × x + 1.5: it starts at 1.5 when x is 0, and it rises 0.8 for every step to the right. The first program on this card prints `slope 0.8, intercept 1.5` and `prediction at x = 5: 5.5`. The second finds the same line by guessing and nudging. It starts flat, with `slope 0.000, intercept 0.000, error 13.50`, and after 2000 nudges it prints `slope 0.800, intercept 1.500, error 0.45`.

In symbols: y = m × x + c with m = 0.8 and c = 1.5, so at x = 5: 0.8 × 5 + 1.5 = 5.5.
:::

@@shelf 13 modular "Modular arithmetic" "Numbers on a ring: count round and round, and keep only where you land."

::: guess title="Which day?"
Today is a Monday. Count forward 100 days. What day of the week is it then?<br>
(a) Tuesday<br>
(b) Wednesday<br>
(c) Friday<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** On a clock, 9 o'clock plus 5 hours is 2 o'clock, not 14. The count wraps round when it passes 12. The seven days of the week do the same thing: 100 days after a Monday, the week has gone round 14 times and 2 days are left over, so it is a Wednesday. **Modular arithmetic** is ordinary arithmetic with one change: after each calculation you keep only the remainder when you divide by a fixed number, the **modulus**. The wrap-round is the remainder of Axiom 7.

@@fig ring 7 0 100 | 100 days after a Monday. The walk goes round the ring of seven days 14 full times, and only the 2 places left over decide where it lands.

In symbols: a mod m is the remainder when a is divided by m, so it is always one of 0, 1, …, m − 1. Here 100 mod 7 = 2, because 100 = 14 × 7 + 2. Two numbers that leave the same remainder sit on the same place of the ring. They are called *congruent* modulo m, and it is written a ≡ b (mod m). So 2 ≡ 9 ≡ 16 ≡ 23 ≡ 100 (mod 7).

One line of code answers "which day is it n days from now?" for any n.

```java ex=mod1
String[] names = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
int[] later = {0, 1, 6, 7, 8, 100, 1000};
for (int i = 0; i < later.length; i++) {
    System.out.println(later[i] + " days after Monday: " + names[later[i] % 7]);
}
```
```python ex=mod1
names = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
for later in [0, 1, 6, 7, 8, 100, 1000]:
    print(later, "days after Monday:", names[later % 7])
```

The remainder is the number of the box to look in (Axiom 23). After 7 days the week has come round to Monday again, so 7 days is the same as no days at all.

**The rule that makes it useful: wrap early or wrap late, you land in the same place.** Add up a long list of numbers on the clock, and it makes no difference whether you wrap after every addition or only once at the end. The same is true of multiplying.

In symbols: (a + b) mod m = ((a mod m) + (b mod m)) mod m, and (a × b) mod m = ((a mod m) × (b mod m)) mod m.

The reason is the distributive law (Axiom 5). Write a = q<sub>1</sub> × m + r<sub>1</sub> and b = q<sub>2</sub> × m + r<sub>2</sub>, where r<sub>1</sub> and r<sub>2</sub> are the remainders. Then a + b = (q<sub>1</sub> + q<sub>2</sub>) × m + (r<sub>1</sub> + r<sub>2</sub>), and a × b = (q<sub>1</sub> × q<sub>2</sub> × m + q<sub>1</sub> × r<sub>2</sub> + q<sub>2</sub> × r<sub>1</sub>) × m + r<sub>1</sub> × r<sub>2</sub>. In both lines everything in front of the last bracket is a whole number of turns round the ring, and whole turns change nothing.

Base ten shows it plainly. With m = 10 the remainder is the last digit, and with m = 1,000 it is the last three digits (Axiom 8). The last digit of a product depends only on the last digits of the two numbers: 7 × 8 = 56 ends in 6, and so does 17 × 28 = 476. The program below checks the rule with two big numbers.

```java ex=mod2
long a = 123456789L;
long b = 987654321L;
System.out.println("sum, then wrap: " + ((a + b) % 1000));
System.out.println("wrap, then add: " + (((a % 1000) + (b % 1000)) % 1000));
System.out.println("product, then wrap: " + ((a * b) % 1000));
System.out.println("wrap, then multiply: " + (((a % 1000) * (b % 1000)) % 1000));
```
```python ex=mod2
a = 123456789
b = 987654321
print("sum, then wrap: " + str((a + b) % 1000))
print("wrap, then add: " + str(((a % 1000) + (b % 1000)) % 1000))
print("product, then wrap: " + str((a * b) % 1000))
print("wrap, then multiply: " + str(((a % 1000) * (b % 1000)) % 1000))
```

Both orders agree. In the second way of each pair, the program only ever handles numbers below 1,000: 789 + 321 = 1,110, which ends in 110, and 789 × 321 = 253,269, which ends in 269. **This is the point of the whole card: a calculation can be wrapped at every step, so its numbers never grow large.**

**Going round a ring in code.** Five servers are numbered 0 to 4 and form a ring, so the one after server 4 is server 0. The next place is `(i + 1) % n`. The place before needs a little care. Stepping back from 0 gives −1, which is no place at all, so add n first: `(i - 1 + n) % n`. Java's `%` follows the sign of the left-hand number (Axiom 7), so the tempting shortcut `(i - 1) % n` prints −1 for server 0 in Java, while Python prints 4.

```java ex=mod3 diff
int n = 5;                                   // five servers in a ring: 0, 1, 2, 3, 4
for (int i = 0; i < n; i++) {
    int next = (i + 1) % n;                  // one place on, wrapping after 4
    int previous = (i - 1 + n) % n;          // one place back: add n first
    int shortcut = (i - 1) % n;              // the tempting version, without + n
    String line = "server " + i + ": next " + next;
    line = line + ", previous " + previous;
    System.out.println(line + ", shortcut " + shortcut);
}
```
```python ex=mod3 diff
n = 5                                        # five servers in a ring: 0, 1, 2, 3, 4
for i in range(n):
    following = (i + 1) % n                  # one place on, wrapping after 4
    previous = (i - 1 + n) % n               # one place back: add n first
    shortcut = (i - 1) % n                   # the tempting version, without + n
    line = "server " + str(i) + ": next " + str(following)
    line = line + ", previous " + str(previous)
    print(line + ", shortcut " + str(shortcut))
```

Only the first line differs. A service that hands out requests to servers in turn (*round-robin*) uses `request % n`, and a queue stored in a fixed row of boxes, where the end wraps round to the start (a *ring buffer*), uses the same two lines.

**Turning text into a bucket.** A hash table (Interlude B) picks a bucket by taking a remainder, so it first needs the item as a number. For text there is a simple recipe. Start at 0. For each character, multiply the running number by 31, add the character's code (Axiom 12), and wrap at 2<sup>32</sup> = 4,294,967,296 so the number stays inside 32 bits. Wrapping at every step is allowed by the rule above, and a 32-bit fixed-width integer (Axiom 10) makes the same wrap by itself. Last, the bucket is the remainder after dividing by the number of buckets.

In symbols: h<sub>0</sub> = 0, h<sub>next</sub> = (31 × h + code) mod 2<sup>32</sup>, and bucket = h mod 8. For "ab": h = 31 × 97 + 98 = 3,105.

```java ex=mod4
static long hash(String word) {
    long h = 0;
    for (int i = 0; i < word.length(); i++) {
        h = (h * 31 + word.charAt(i)) % 4294967296L;   // times 31, plus the code, wrap
    }
    return h;
}

public static void main(String[] args) {
    String[] words = {"apple", "banana", "cherry", "date",
                      "fig", "grape", "kiwi", "lemon"};
    for (int i = 0; i < words.length; i++) {
        long h = hash(words[i]);
        System.out.println(words[i] + " " + h + " bucket " + (h % 8));
    }
}
```
```python ex=mod4
def hash_text(word):
    h = 0
    for letter in word:
        h = (h * 31 + ord(letter)) % 4294967296        # times 31, plus the code, wrap
    return h


words = ["apple", "banana", "cherry", "date",
         "fig", "grape", "kiwi", "lemon"]
for word in words:
    h = hash_text(word)
    print(word, h, "bucket", h % 8)
```

@@fig hashrow 8 0:kiwi 1:cherry 2:apple 3:grape,lemon 4:fig 5:banana 6:date | The eight words in eight buckets. Grape and lemon both leave remainder 3, so they share bucket 3, while bucket 7 stays empty.

Eight words went into eight buckets, yet two of them share bucket 3 and one bucket is empty. A shared bucket (a *collision*) is normal. With nine words in eight buckets it would be certain, by the pigeonhole principle (Axiom 25).

::: fact src=java-string-hash,cpython-hash
**Java's own text hash is this sum, with one difference.** `"apple".hashCode()` is 93,029,210, the same number as above. But Java keeps it in a *signed* 32-bit `int` (Axiom 10) instead of wrapping at 2<sup>32</sup>, so the result can be negative: `"banana".hashCode()` is −1,396,355,227, which is 2,898,612,069 − 2<sup>32</sup>. In Java, `-1396355227 % 8` is −3, no bucket at all, while `Math.floorMod(h, 8)` gives 5, the bucket in the table above. Python's own `hash(text)` is mixed with a random number that changes every time Python starts, so this book writes its own function and prints the same numbers on every run.
:::

**Counting problems that ask for the answer "modulo 1,000,000,007".** Many counting questions have enormous answers. 25! is about 1.55 × 10<sup>25</sup>, far more than a `long` can hold. Those questions often ask only for the remainder after dividing by 1,000,000,007, and the rule lets you wrap after every multiplication, so the numbers never grow.

In symbols: start with f<sub>0</sub> = 1 and compute f<sub>k</sub> = (f<sub>k−1</sub> × k) mod p. Then f<sub>n</sub> is n! mod p, with p = 1,000,000,007.

```java ex=mod5
long p = 1000000007L;                        // a prime number, just over a billion
long f = 1;
for (int n = 1; n <= 25; n++) {
    f = (f * n) % p;                         // multiply, then wrap at once
    if (n == 5 || n == 20 || n == 21 || n == 25) {
        System.out.println(n + "! mod p = " + f);
    }
}
```
```python ex=mod5
p = 1000000007                               # a prime number, just over a billion
f = 1
for n in range(1, 26):
    f = (f * n) % p                          # multiply, then wrap at once
    if n in (5, 20, 21, 25):
        print(str(n) + "! mod p = " + str(f))
```

Without the wrap, 21! already overflows a `long` (M3). With it, the running number stays below p, and each product stays below about 25 billion, far under the limit of a `long`.

::: fact
**Why this particular number.** 1,000,000,007 is a prime, which matters later when you need to divide. It is also just over a billion, so the product of any two remainders is below 1,000,000,006 × 1,000,000,006 = 1,000,000,012,000,000,036, and a `long` holds up to 9,223,372,036,854,775,807 (Axiom 10). A product of two remainders never overflows, so the usual loop is safe in Java. Python never overflows at all, but it follows the same recipe, so that its answers match.
:::

**Going round the alphabet.** The 26 letters form a ring. Shifting a word by 3 places (a becomes d, and z wraps round to c) is a remainder of 26, and Axiom 12 did it for one letter. To undo a shift of 3 you could go back 3 places, or just keep going forwards: 3 + 23 = 26 is one whole turn, which is no change at all. So *undo a shift of k by shifting by 26 − k*.

In symbols: (x + 3 + 23) mod 26 = (x + 26) mod 26 = x, because 26 ≡ 0 (mod 26).

```java ex=mod6
static String shift(String text, int places) {
    String result = "";
    for (int i = 0; i < text.length(); i++) {
        int number = text.charAt(i) - 'a';   // a is 0, b is 1, ... z is 25
        int moved = (number + places) % 26;  // go round the ring of 26 letters
        result = result + (char) ('a' + moved);
    }
    return result;
}

public static void main(String[] args) {
    String secret = shift("hello", 3);
    System.out.println(secret);
    System.out.println(shift(secret, 23));   // 23 = 26 - 3: the rest of the turn
    System.out.println(shift("xyz", 3));     // wraps past z
}
```
```python ex=mod6
def shift(text, places):
    result = ""
    for letter in text:
        number = ord(letter) - ord("a")      # a is 0, b is 1, ... z is 25
        moved = (number + places) % 26       # go round the ring of 26 letters
        result = result + chr(ord("a") + moved)
    return result


secret = shift("hello", 3)
print(secret)
print(shift(secret, 23))                     # 23 = 26 - 3: the rest of the turn
print(shift("xyz", 3))                       # wraps past z
```

This shift code is a toy: there are only 26 possible shifts, so anyone can try them all in a moment. Real encryption also rests on remainders, but of numbers hundreds of digits long, and it is built by specialists and used through tested libraries, never written by hand.

::: later
Hash tables (Interlude B) pick a bucket with a remainder. In system design the same ring appears in *consistent hashing*: servers and keys share one ring, so a new server moves only a few keys. Round-robin schedulers and ring buffers wrap their index. Problems that ask for the answer "modulo 1,000,000,007" use the wrap-at-every-step rule (the catalogue of Layer 1 lists 112 problems under *modular arithmetic*).
:::

```java ex=modcheck hidden
import java.math.BigInteger;

static long hash(String word) {
    long h = 0;
    for (int i = 0; i < word.length(); i++) {
        h = (h * 31 + word.charAt(i)) % 4294967296L;
    }
    return h;
}

static String shift(String text, int places) {
    String result = "";
    for (int i = 0; i < text.length(); i++) {
        result = result + (char) ('a' + (text.charAt(i) - 'a' + places) % 26);
    }
    return result;
}

public static void main(String[] args) {
    boolean ok = true;
    int day = 0;
    for (int n = 0; n <= 3000; n++) {
        ok = ok && day == n % 7;
        day = (day + 1) % 7;
    }
    for (long a = 0; a < 300; a += 7) {
        for (long b = 0; b < 300; b += 11) {
            for (long m = 1; m <= 40; m++) {
                ok = ok && (a + b) % m == ((a % m) + (b % m)) % m;
                ok = ok && (a * b) % m == ((a % m) * (b % m)) % m;
            }
        }
    }
    ok = ok && (123456789L + 987654321L) % 1000 == 110 && 789 + 321 == 1110;
    ok = ok && (123456789L * 987654321L) % 1000 == 269 && 789 * 321 == 253269;
    ok = ok && 100 == 14 * 7 + 2 && 100 % 7 == 2 && 1000 % 7 == 6 && 17 * 28 == 476 && 7 * 8 == 56;
    ok = ok && hash("ab") == 3105;
    String[] words = {"apple", "banana", "cherry", "date", "fig", "grape", "kiwi", "lemon"};
    long[] expect = {2, 5, 1, 6, 4, 3, 0, 3};
    for (int i = 0; i < words.length; i++) {
        ok = ok && hash(words[i]) == (words[i].hashCode() & 0xFFFFFFFFL);
        ok = ok && hash(words[i]) % 8 == expect[i];
        ok = ok && Math.floorMod(words[i].hashCode(), 8) == expect[i];
    }
    ok = ok && "apple".hashCode() == 93029210 && hash("apple") == 93029210L;
    ok = ok && "banana".hashCode() == -1396355227 && hash("banana") == 2898612069L;
    ok = ok && 2898612069L - 4294967296L == -1396355227L;
    ok = ok && "banana".hashCode() % 8 == -3 && Math.floorMod("banana".hashCode(), 8) == 5;
    BigInteger p = BigInteger.valueOf(1000000007L);
    BigInteger exact = BigInteger.ONE;
    long f = 1;
    long plain = 1;
    for (int n = 1; n <= 300; n++) {
        exact = exact.multiply(BigInteger.valueOf(n));
        f = (f * n) % 1000000007L;
        ok = ok && exact.mod(p).longValue() == f;
        if (n <= 20) {
            plain = plain * n;
            ok = ok && plain > 0;
        }
    }
    ok = ok && p.isProbablePrime(60);
    long big = 1000000006L;
    ok = ok && Math.multiplyExact(big, big) == 1000000012000000036L;
    ok = ok && 1000000012000000036L < Long.MAX_VALUE;
    long wrapped = 1;
    for (int n = 1; n <= 21; n++) {
        wrapped = wrapped * n;
    }
    ok = ok && wrapped < 0;
    ok = ok && new BigInteger("15511210043330985984000000").equals(exactFactorial(25));
    String[] samples = {"hello", "xyz", "abc", "zebra", "modular"};
    for (int k = 0; k < 26; k++) {
        for (int i = 0; i < samples.length; i++) {
            ok = ok && shift(shift(samples[i], k), 26 - k).equals(samples[i]);
        }
    }
    ok = ok && shift("hello", 3).equals("khoor") && shift("khoor", 23).equals("hello") && shift("xyz", 3).equals("abc");
    for (int i = 0; i < 5; i++) {
        ok = ok && (i - 1 + 5) % 5 == Math.floorMod(i - 1, 5) && (i + 1) % 5 == Math.floorMod(i + 1, 5);
    }
    ok = ok && (0 - 1) % 5 == -1;
    System.out.println(ok ? "OK" : "WRONG");
}

static BigInteger exactFactorial(int n) {
    BigInteger f = BigInteger.ONE;
    for (int i = 2; i <= n; i++) {
        f = f.multiply(BigInteger.valueOf(i));
    }
    return f;
}
```
```python ex=modcheck hidden
import math


def hash_text(word):
    h = 0
    for letter in word:
        h = (h * 31 + ord(letter)) % 4294967296
    return h


def shift(text, places):
    return "".join(chr(ord("a") + (ord(c) - ord("a") + places) % 26) for c in text)


ok = True
day = 0
for n in range(3001):
    ok = ok and day == n % 7
    day = (day + 1) % 7
for a in range(0, 300, 7):
    for b in range(0, 300, 11):
        for m in range(1, 41):
            ok = ok and (a + b) % m == ((a % m) + (b % m)) % m
            ok = ok and (a * b) % m == ((a % m) * (b % m)) % m
ok = ok and (123456789 + 987654321) % 1000 == 110 and 789 + 321 == 1110
ok = ok and (123456789 * 987654321) % 1000 == 269 and 789 * 321 == 253269
ok = ok and 100 == 14 * 7 + 2 and 100 % 7 == 2 and 1000 % 7 == 6 and 17 * 28 == 476 and 7 * 8 == 56
ok = ok and hash_text("ab") == 3105
words = ["apple", "banana", "cherry", "date", "fig", "grape", "kiwi", "lemon"]
expect = [2, 5, 1, 6, 4, 3, 0, 3]
for i, word in enumerate(words):
    ok = ok and hash_text(word) % 8 == expect[i]
ok = ok and hash_text("apple") == 93029210 and hash_text("banana") == 2898612069
ok = ok and 2898612069 - 4294967296 == -1396355227
p = 1000000007
f = 1
for n in range(1, 301):
    f = (f * n) % p
    ok = ok and math.factorial(n) % p == f
ok = ok and all(p % d != 0 for d in range(2, 31700)) and 31700 ** 2 > p
ok = ok and 1000000006 * 1000000006 == 1000000012000000036 < 2 ** 63 - 1
ok = ok and math.factorial(25) == 15511210043330985984000000
ok = ok and math.factorial(21) > 2 ** 63 - 1 >= math.factorial(20)
for k in range(26):
    for sample in ["hello", "xyz", "abc", "zebra", "modular"]:
        ok = ok and shift(shift(sample, k), 26 - k) == sample
ok = ok and shift("hello", 3) == "khoor" and shift("khoor", 23) == "hello" and shift("xyz", 3) == "abc"
for i in range(5):
    ok = ok and (i - 1 + 5) % 5 == (i - 1) % 5
ok = ok and (0 - 1) % 5 == 4
print("OK" if ok else "WRONG")
```

::: answer
**(b), Wednesday.** The week repeats every 7 days, so only the remainder after dividing the days by 7 matters: 100 = 14 × 7 + 2, and two days after Monday is Wednesday. The program on this card prints `100 days after Monday: Wed`, and for a thousand days it prints `1000 days after Monday: Sun`.

In symbols: 100 mod 7 = 2, because 100 = 14 × 7 + 2. And 1000 mod 7 = 6, because 1000 = 142 × 7 + 6: six days after Monday.
:::

@@shelf 14 probability "Probability basics" "How likely is it? Count the ways it can happen, and divide."

::: guess title="Birthdays"
A room holds 23 people. About how likely is it that at least two of them share a birthday? Ignore leap years, so there are 365 possible birthdays.<br>
(a) about 6 percent<br>
(b) about 50 percent<br>
(c) about 90 percent<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A *probability* is a number from 0 to 1 that says how likely something is. 0 means it cannot happen, 1 means it is certain, and 0.5 is the chance that a fair coin lands heads. When every outcome is equally likely, there is a simple recipe: **count the ways it can happen, count all the ways, and divide.** One face of a die in six is a six, so the chance of a six is 1 ÷ 6, about 0.167, or 16.7%.

In symbols: P(event) = (the number of outcomes where it happens) ÷ (the number of outcomes), and 0 ≤ P ≤ 1. For a die, P(six) = 1/6.

The counting is the counting of M3. Two dice give 6 × 6 = 36 equally likely pairs (Axiom 4): 6 choices for the first die, and 6 for the second whatever the first one showed. How likely is a total of 7? The pairs that make 7 are 1+6, 2+5, 3+4, 4+3, 5+2 and 6+1, six of them. The program below counts every total at once, by running through all 36 pairs.

```java ex=prb1
int[] ways = new int[13];                    // ways[s]: how many pairs add up to s
for (int first = 1; first <= 6; first++) {
    for (int second = 1; second <= 6; second++) {
        ways[first + second] = ways[first + second] + 1;
    }
}
System.out.println("total  pairs  chance");
for (int total = 2; total <= 12; total++) {
    double chance = ways[total] / 36.0;
    System.out.println(String.format("%5d %6d  %.4f", total, ways[total], chance));
}
```
```python ex=prb1
ways = [0] * 13                              # ways[s]: how many pairs add up to s
for first in range(1, 7):
    for second in range(1, 7):
        ways[first + second] = ways[first + second] + 1
print("total  pairs  chance")
for total in range(2, 13):
    chance = ways[total] / 36
    print(f"{total:5d} {ways[total]:6d}  {chance:.4f}")
```

Seven has the most pairs, so it is the most likely total: P(7) = 6/36 = 1/6. A total of 2 or 12 can happen in only one way each. Nothing here is random: counting gives the *exact* chance.

**Trying it many times gives an estimate.** The other way to find a chance is to try the thing again and again, and count how often it happened. That is a *simulation*. It needs random numbers, and M7 explained that a computer makes them with a rule. The rule below is the one inside Java's `Random`: multiply the box by a big number, add 11, and keep the low 48 bits. The top 32 bits of the box, divided by 2<sup>32</sup>, make a decimal from 0 up to (but not including) 1, and every decimal in that range is equally likely. A die roll is that decimal times 6, with the decimals cut off, plus 1.

In symbols: state<sub>next</sub> = (25,214,903,917 × state + 11) mod 2<sup>48</sup>, and fraction = (the top 32 bits of state) ÷ 2<sup>32</sup>. Roll = 1 + (6 × fraction, with its decimals cut off).

::: newjava
`static long state = 12345;` written outside every method is one box shared by the whole program: each method can read it and change it. The `L` after a number (`25214903917L`) says it is a `long`, because it is too big for an `int`. `x >> 16` shifts the bits of `x` 16 places to the right, which divides by 2<sup>16</sup> and drops the remainder, and `x & 281474976710655L` keeps only the low 48 bits (that number is 2<sup>48</sup> − 1, all 48 lamps on: Axiom 18). `(int) 3.9` cuts a decimal down to the whole number 3.
:::

::: newpy
A box that lives outside a function can be read inside it with no special word. To *change* it, the function must say `global state` first. `x >> 16` shifts right, as in Java. `int(3.9)` cuts the decimals off and gives 3.
:::

```java ex=prb2
static long state = 12345;                   // the generator's one box of memory

static double nextFraction() {               // from 0 up to (not including) 1
    state = (state * 25214903917L + 11) & 281474976710655L;   // keep the low 48 bits
    return (state >> 16) / 4294967296.0;     // the top 32 bits, as a fraction
}

static int roll() {
    return (int) (nextFraction() * 6) + 1;   // a whole number from 1 to 6
}

public static void main(String[] args) {
    int trials = 100000;
    int sevens = 0;
    for (int t = 0; t < trials; t++) {
        if (roll() + roll() == 7) {          // two dice, one after the other
            sevens = sevens + 1;
        }
    }
    double found = (double) sevens / trials;
    System.out.println("sevens: " + sevens + " in " + trials + " throws");
    System.out.println(String.format("by simulation: %.4f", found));
    System.out.println(String.format("by counting:   %.4f", 6 / 36.0));
}
```
```python ex=prb2
state = 12345                                # the generator's one box of memory


def next_fraction():                         # from 0 up to (not including) 1
    global state
    state = (state * 25214903917 + 11) % (1 << 48)    # keep the low 48 bits
    return (state >> 16) / 4294967296        # the top 32 bits, as a fraction


def roll():
    return int(next_fraction() * 6) + 1      # a whole number from 1 to 6


trials = 100000
sevens = 0
for t in range(trials):
    if roll() + roll() == 7:                 # two dice, one after the other
        sevens = sevens + 1
found = sevens / trials
print("sevens:", sevens, "in", trials, "throws")
print(f"by simulation: {found:.4f}")
print(f"by counting:   {6 / 36:.4f}")
```

The two answers are close but not equal. **A simulation never gives the exact chance, only an estimate, and the estimate gets better with more trials** (the end of this card measures how fast). Run it again and you get the same numbers, because the generator starts from the same box each time. Change the starting number 12345 and the estimate moves a little.

::: fact src=openjdk-random
**One rule for both languages.** A Java `Random` and a Python `random.Random` use different rules (M7), so the same simulation would print different numbers in the two languages. Writing the rule out, as above, makes both programs print the same numbers, so you can compare them. It is fine for simulations. It is *not* secure: never use it for passwords or keys.
:::

**Counting the opposite.** Sometimes the ways something *does* happen are awkward to count, and the ways it does *not* happen are easy. The two always add up to everything, so P(event) = 1 − P(not the event). Take "at least one six in four rolls". That covers exactly one six, two, three or four, which is messy. The opposite is "no six in any of the four rolls". A single roll avoids a six with chance 5/6. The four rolls do not affect each other, which is called being *independent*, and for independent things the chances multiply.

In symbols: P(A and B) = P(A) × P(B) when A and B are independent. So P(no six in four rolls) = (5/6)<sup>4</sup> ≈ 0.4823, and P(at least one six) = 1 − 0.4823 = 0.5177.

```java ex=prb3
//@borrow nextfraction
//@borrow rolldie

public static void main(String[] args) {
    double noSix = 5.0 / 6.0;                // one roll is not a six: 5 chances in 6
    double allFour = noSix * noSix * noSix * noSix;       // four rolls, none a six
    System.out.println(String.format("by the opposite: %.4f", 1 - allFour));

    int trials = 100000;
    int found = 0;
    for (int t = 0; t < trials; t++) {
        boolean sawSix = false;
        for (int k = 0; k < 4; k++) {
            if (roll() == 6) {
                sawSix = true;
            }
        }
        if (sawSix) {
            found = found + 1;
        }
    }
    System.out.println(String.format("by simulation:   %.4f", (double) found / trials));
}
```
```python ex=prb3
#@borrow nextfraction
#@borrow rolldie

no_six = 5 / 6                               # one roll is not a six: 5 chances in 6
all_four = no_six * no_six * no_six * no_six           # four rolls, none a six
print(f"by the opposite: {1 - all_four:.4f}")

trials = 100000
found = 0
for t in range(trials):
    saw_six = False
    for k in range(4):
        if roll() == 6:
            saw_six = True
    if saw_six:
        found = found + 1
print(f"by simulation:   {found / trials:.4f}")
```

More than half the time, then. The same step solves a question that matters a great deal to programmers: **how likely is it that two things land in the same place?** With *n* items placed at random into *m* places, the first item can go anywhere. The second must avoid the 1 place already taken, so it has chance (m − 1) ÷ m of doing so. The third has (m − 2) ÷ m, and so on. Multiply those, and subtract from 1.

In symbols: P(no clash) = (m ÷ m) × ((m − 1) ÷ m) × ((m − 2) ÷ m) × … × ((m − n + 1) ÷ m), and P(a clash) = 1 − P(no clash).

```java ex=prb4
static double clashChance(int items, int places) {
    double allApart = 1.0;
    for (int k = 0; k < items; k++) {
        // item k must miss the k places already taken
        allApart = allApart * (places - k) / places;
    }
    return 1 - allApart;                     // the opposite: at least one clash
}

static void show(String label, double chance) {
    System.out.println(label + String.format("%.4f", chance));
}

public static void main(String[] args) {
    show("23 people, 365 birthdays:  ", clashChance(23, 365));
    show("8 words, 8 buckets:        ", clashChance(8, 8));
    show("1000 ids out of a million: ", clashChance(1000, 1000000));
}
```
```python ex=prb4
def clash_chance(items, places):
    all_apart = 1.0
    for k in range(items):
        # item k must miss the k places already taken
        all_apart = all_apart * (places - k) / places
    return 1 - all_apart                     # the opposite: at least one clash


def show(label, chance):
    print(label + f"{chance:.4f}")


show("23 people, 365 birthdays:  ", clash_chance(23, 365))
show("8 words, 8 buckets:        ", clash_chance(8, 8))
show("1000 ids out of a million: ", clash_chance(1000, 1000000))
```

With only 23 people, a shared birthday is already more likely than not. That feels wrong, and it is a famous surprise, because there are 253 *pairs* of people to compare, not 23. The eight words of M13 had a 99.8% chance of at least one shared bucket, and they did share one. A thousand ids drawn at random from a million possible values still clash about 4 times in 10. **A clash becomes likely when the number of items is only about the square root of the number of places** (for a million places, about 1,200 items), so short random ids, small hash tables and 32-bit checksums need more room than they seem to.

**The average you would get: expected value.** Repeat something many times, and what is the average result? Multiply each possible value by its chance, and add the results up. For a die the values 1 to 6 each have chance 1/6, and the average is 3.5, a number no single roll can show. A bet makes the idea useful. Say a play wins 10 with chance 0.2 and loses 3 otherwise. The average per play is 10 × 0.2 − 3 × 0.8 = −0.4, so you lose on average, although you win one play in five.

In symbols: E = x<sub>1</sub> × P<sub>1</sub> + x<sub>2</sub> × P<sub>2</sub> + … + x<sub>k</sub> × P<sub>k</sub>, where P<sub>i</sub> is the chance of the value x<sub>i</sub>.

```java ex=prb5
//@borrow nextfraction
//@borrow rolldie

public static void main(String[] args) {
    double expected = 0;
    for (int face = 1; face <= 6; face++) {
        expected = expected + face * (1.0 / 6);           // the value times its chance
    }
    System.out.println(String.format("die, by the formula: %7.4f", expected));

    int trials = 100000;
    long total = 0;
    for (int t = 0; t < trials; t++) {
        total = total + roll();
    }
    double average = (double) total / trials;
    System.out.println(String.format("die, average roll:   %7.4f", average));

    double gain = 10 * 0.2 - 3 * 0.8;        // win 10 with chance 0.2, lose 3 otherwise
    double bank = 0;
    for (int t = 0; t < trials; t++) {
        if (nextFraction() < 0.2) {
            bank = bank + 10;
        } else {
            bank = bank - 3;
        }
    }
    System.out.println(String.format("bet, by the formula: %7.4f", gain));
    System.out.println(String.format("bet, average play:   %7.4f", bank / trials));
}
```
```python ex=prb5
#@borrow nextfraction
#@borrow rolldie

expected = 0
for face in range(1, 7):
    expected = expected + face * (1 / 6)     # the value times its chance
print(f"die, by the formula: {expected:7.4f}")

trials = 100000
total = 0
for t in range(trials):
    total = total + roll()
print(f"die, average roll:   {total / trials:7.4f}")

gain = 10 * 0.2 - 3 * 0.8                    # win 10 with chance 0.2, lose 3 otherwise
bank = 0
for t in range(trials):
    if next_fraction() < 0.2:
        bank = bank + 10
    else:
        bank = bank - 3
print(f"bet, by the formula: {gain:7.4f}")
print(f"bet, average play:   {bank / trials:7.4f}")
```

Expected value is how to compare choices whose results are uncertain: a retry that costs time but often saves a failure, or a change that helps a few users a lot and the rest a little. It is an *average*, so it says nothing about one play: you can lose several plays of the bet in a row. It also needs honest chances, and the chances are usually estimated, which is the next idea.

**More tries, a smaller miss, but slowly.** A router sends each request to server A with chance 0.7 and otherwise to server B. After n requests, the share that went to A will not be exactly 0.7. How far off will it typically be? The program repeats the whole experiment 300 times for each n, counts the requests that went to A in each repeat, and takes the spread (M6) of those 300 counts. Dividing by n turns that into the spread of the *share*.

In symbols: the typical miss of a share is √(p × (1 − p) ÷ n). With p = 0.7 that is √(0.21 ÷ n), about 0.46 ÷ √n.

```java ex=prb6
//@borrow nextfraction
//@borrow meanspread

static int requestsToA(int n) {
    int count = 0;
    for (int i = 0; i < n; i++) {
        if (nextFraction() < 0.7) {          // 7 requests in 10 go to server A
            count = count + 1;
        }
    }
    return count;
}

public static void main(String[] args) {
    System.out.println("requests  typical miss  by the formula");
    int[] sizes = {25, 100, 400, 1600, 6400};
    for (int n : sizes) {
        int[] counts = new int[300];
        for (int run = 0; run < 300; run++) {
            counts[run] = requestsToA(n);    // one experiment: n requests
        }
        double miss = spread(counts) / n;    // the spread of the share
        double formula = Math.sqrt(0.7 * 0.3 / n);
        System.out.println(String.format("%8d  %12.4f  %14.4f", n, miss, formula));
    }
}
```
```python ex=prb6
#@borrow nextfraction
#@borrow meanspread


def requests_to_a(n):
    count = 0
    for i in range(n):
        if next_fraction() < 0.7:            # 7 requests in 10 go to server A
            count = count + 1
    return count


print("requests  typical miss  by the formula")
for n in [25, 100, 400, 1600, 6400]:
    counts = []
    for run in range(300):
        counts.append(requests_to_a(n))      # one experiment: n requests
    miss = spread(counts) / n                # the spread of the share
    formula = (0.7 * 0.3 / n) ** 0.5
    print(f"{n:8d}  {miss:12.4f}  {formula:14.4f}")
```

Look down the middle column. Every time n is 4 times bigger, the typical miss is about half as big, just as the formula says. (The two columns wobble apart a little because each row rests on only 300 repeats.) **To halve the error you need 4 times the data, and to cut it to a tenth you need 100 times.** Precision is expensive, and this one rule is behind polls, load tests and the A/B tests of M16.

::: later
Chances describe how a model's answer is read (a score squashed into 0 to 1, M12), how traffic is split between versions, and failure rates: "one request in a thousand fails" means about a thousand failures in a million requests. The next two cards describe the *shape* of random results (M15) and use it to read an experiment (M16). A random choice is also a tool of algorithms: a random pivot gives a good *expected* cost on every input.
:::

```java ex=prbcheck hidden
import java.util.Random;

//@borrow nextfraction
//@borrow rolldie

static double clashChance(int items, int places) {
    double allApart = 1.0;
    for (int k = 0; k < items; k++) {
        allApart = allApart * (places - k) / places;
    }
    return 1 - allApart;
}

public static void main(String[] args) {
    boolean ok = true;
    int[] ways = new int[13];
    for (int a = 1; a <= 6; a++) {
        for (int b = 1; b <= 6; b++) {
            ways[a + b]++;
        }
    }
    int sum = 0;
    for (int s = 2; s <= 12; s++) {
        ok = ok && ways[s] == 6 - Math.abs(s - 7);
        sum += ways[s];
    }
    ok = ok && sum == 36 && ways[7] == 6 && 6 * 6 == 36;
    long mask = (1L << 48) - 1;
    for (long seed = 0; seed < 200; seed++) {
        Random library = new Random(seed);
        state = (seed ^ 0x5DEECE66DL) & mask;
        for (int k = 0; k < 30; k++) {
            double f = nextFraction();
            ok = ok && (int) (state >> 16) == library.nextInt() && f >= 0 && f < 1;
        }
    }
    ok = ok && 0x5DEECE66DL == 25214903917L && mask == 281474976710655L;
    state = 12345;
    long[] first = {454757875L, 3428499331L, 68972694L, 2852015737L, 184400468L};
    for (int k = 0; k < first.length; k++) {
        nextFraction();
        ok = ok && (state >> 16) == first[k];
    }
    ok = ok && (12345L * 25214903917L + 11) % 281474976710656L == 29803012144720L;
    state = 12345;
    for (int t = 0; t < 1000; t++) {
        int r = roll();
        ok = ok && r >= 1 && r <= 6;
    }
    ok = ok && String.format("%.4f", 1 - Math.pow(5.0 / 6, 4)).equals("0.5177");
    ok = ok && String.format("%.4f", Math.pow(5.0 / 6, 4)).equals("0.4823");
    ok = ok && String.format("%.4f", clashChance(23, 365)).equals("0.5073");
    ok = ok && String.format("%.4f", clashChance(8, 8)).equals("0.9976");
    ok = ok && String.format("%.4f", clashChance(1000, 1000000)).equals("0.3933");
    ok = ok && clashChance(9, 8) == 1.0 && clashChance(22, 365) < 0.5 && clashChance(23, 365) > 0.5;
    ok = ok && clashChance(1177, 1000000) < 0.5 && clashChance(1200, 1000000) > 0.5;
    ok = ok && 23 * 22 / 2 == 253 && 10 * 0.2 - 3 * 0.8 < -0.39999 && 10 * 0.2 - 3 * 0.8 > -0.40001;
    ok = ok && String.format("%.4f", Math.sqrt(0.7 * 0.3 / 25)).equals("0.0917");
    ok = ok && String.format("%.4f", Math.sqrt(0.7 * 0.3 / 6400)).equals("0.0057");
    ok = ok && Math.abs(Math.sqrt(0.21) - 0.4583) < 0.0001;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=prbcheck hidden
import math

#@borrow nextfraction
#@borrow rolldie


def clash_chance(items, places):
    all_apart = 1.0
    for k in range(items):
        all_apart = all_apart * (places - k) / places
    return 1 - all_apart


ok = True
ways = [0] * 13
for a in range(1, 7):
    for b in range(1, 7):
        ways[a + b] += 1
ok = ok and all(ways[s] == 6 - abs(s - 7) for s in range(2, 13)) and sum(ways) == 36
state = 12345
draws = []
for k in range(5):
    next_fraction()
    draws.append(state >> 16)
ok = ok and draws == [454757875, 3428499331, 68972694, 2852015737, 184400468]
ok = ok and (12345 * 25214903917 + 11) % (1 << 48) == 29803012144720 and 0x5DEECE66D == 25214903917
state = 12345
for k in range(2000):
    f = next_fraction()
    r = roll()
    ok = ok and 0 <= f < 1 and 1 <= r <= 6
ok = ok and f"{1 - (5 / 6) ** 4:.4f}" == "0.5177" and f"{(5 / 6) ** 4:.4f}" == "0.4823"
ok = ok and f"{clash_chance(23, 365):.4f}" == "0.5073" and f"{clash_chance(8, 8):.4f}" == "0.9976"
ok = ok and f"{clash_chance(1000, 1000000):.4f}" == "0.3933" and clash_chance(9, 8) == 1.0
ok = ok and clash_chance(22, 365) < 0.5 < clash_chance(23, 365)
ok = ok and clash_chance(1177, 1000000) < 0.5 < clash_chance(1200, 1000000)
ok = ok and 23 * 22 // 2 == 253 and abs(10 * 0.2 - 3 * 0.8 + 0.4) < 1e-9
ok = ok and f"{(0.7 * 0.3 / 25) ** 0.5:.4f}" == "0.0917" and f"{(0.7 * 0.3 / 6400) ** 0.5:.4f}" == "0.0057"
print("OK" if ok else "WRONG")
```

::: answer
**(b), about 50 percent.** It feels too high, because 23 is so much smaller than 365. But the question is about *any* pair, and 23 people make 253 pairs. The program on this card counts the opposite, that everyone's birthday is different, and prints 0.5073 for 23 people and 365 birthdays. The same count gives 0.9976 for 8 words in 8 buckets: put eight things at random into eight places and a clash is almost certain.

In symbols: P(a clash) = 1 − (365/365 × 364/365 × … × 343/365) = 1 − 0.4927 = 0.5073.
:::

@@shelf 15 distributions "Distributions" "The shape of the chances: which values are common, and which are rare."

::: guess title="What shape?"
Take twelve random numbers, each anywhere from 0 to 1 with every value equally likely, and add them up. Do that 100,000 times and count how often the totals land in each stretch. What shape do the counts make?<br>
(a) flat: every stretch gets about the same count<br>
(b) a bell: most totals near the middle, few far away<br>
(c) two humps<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Roll a die and every face is equally likely. Time how long a web page takes to load, and most answers cluster near a typical time, with a few far away. A **distribution** says how likely each possible value is, or each range of values. It is the *shape* of the chances. Three shapes cover a great deal of everyday engineering and product work: the *uniform* (everything equally likely), the *normal* or bell curve, and the *beta* (what you believe about a rate).

In symbols: a distribution gives a chance P to every value, or every range of values, and all the chances together add up to 1.

**Uniform: every value equally likely.** The generator of M14 is uniform from 0 up to 1. The program below draws 100,000 numbers, drops each into one of ten boxes (0.0 to 0.1, 0.1 to 0.2, and so on) and counts. It prints one `#` for every 500 draws, so the bars draw the shape.

::: newjava
`"#".repeat(3)` makes the text `###` (Python: `"#" * 3`).
:::

```java ex=uni1
//@borrow nextfraction

public static void main(String[] args) {
    int[] bins = new int[10];                // ten boxes: 0.0 to 0.1, 0.1 to 0.2, ...
    for (int t = 0; t < 100000; t++) {
        int bin = (int) (nextFraction() * 10);          // which tenth did it land in?
        bins[bin] = bins[bin] + 1;
    }
    for (int b = 0; b < 10; b++) {
        String bar = "#".repeat(bins[b] / 500);
        System.out.println(String.format("%.1f %6d %s", b / 10.0, bins[b], bar));
    }
}
```
```python ex=uni1
#@borrow nextfraction

bins = [0] * 10                              # ten boxes: 0.0 to 0.1, 0.1 to 0.2, ...
for t in range(100000):
    bin_number = int(next_fraction() * 10)   # which tenth did it land in?
    bins[bin_number] = bins[bin_number] + 1
for b in range(10):
    bar = "#" * (bins[b] // 500)
    print(f"{b / 10:.1f} {bins[b]:6d} {bar}")
```

Every box holds about 10,000, give or take a little luck, so the bars are nearly the same length. A flat shape is what *uniform* means.

**Normal: the bell curve.** Many quantities bunch round a middle value and thin out evenly on both sides: measurement errors, and anything made of many small independent pushes added together. The middle is the *mean* μ and the width is the *spread* σ (both from M6). A neat way to make a bell is to **add up many uniform numbers**. One uniform number from 0 to 1 has mean 1/2 and spread 1/√12, about 0.289. Twelve of them have a mean of 12 × 1/2 = 6. Spreads of independent things combine through their *squares*, so the spread of the total is √(12 × 1/12) = 1. Subtract 6, and the result has mean 0 and spread 1.

In symbols: for independent pieces, σ<sub>total</sub><sup>2</sup> = σ<sub>1</sub><sup>2</sup> + σ<sub>2</sub><sup>2</sup> + … + σ<sub>n</sub><sup>2</sup>. Twelve pieces of spread 1/√12 give σ<sub>total</sub><sup>2</sup> = 12 × (1/12) = 1.

The same rule explains M14. The share of n requests that went to server A is an average of n independent yes-or-no outcomes, so its spread is √(p × (1 − p)) ÷ √n, and the 1/√n comes from the square root of the sum of squares.

The program makes 100,000 such numbers. It prints a bar for each bin of width 0.5, then measures the mean and spread as in M6, and counts how many values lie within 1, 2 and 3 spreads of the mean.

::: newjava
`double[] values = new double[count]` is a row of decimals (Axiom 23), and `for (double x : values)` visits each one in turn. `Math.floor(x)` rounds down to a whole number but still gives a decimal, so `(int)` follows it to make a box number.
:::

```java ex=nrm1
//@borrow nextfraction

static double bell() {                       // one number from a bell: mean 0, spread 1
    double sum = 0;
    for (int k = 0; k < 12; k++) {
        sum = sum + nextFraction();          // twelve numbers from 0 to 1 ...
    }
    return sum - 6;                          // ... added up, minus their mean of 6
}

public static void main(String[] args) {
    int count = 100000;
    double[] values = new double[count];
    for (int i = 0; i < count; i++) {
        values[i] = bell();
    }
    int[] bins = new int[14];                // bins of width 0.5, from -3.5 up to 3.5
    for (double x : values) {
        int bin = (int) Math.floor((x + 3.5) / 0.5);
        if (bin >= 0 && bin < 14) {
            bins[bin] = bins[bin] + 1;
        }
    }
    for (int b = 0; b < 14; b++) {
        String bar = "#".repeat(bins[b] / 500);
        System.out.println(String.format("%5.1f %7d %s", -3.5 + 0.5 * b, bins[b], bar));
    }
    double mean = 0;                         // the mean and the spread, as in M6
    for (double x : values) {
        mean = mean + x / count;
    }
    double total = 0;
    for (double x : values) {
        total = total + (x - mean) * (x - mean);
    }
    double spread = Math.sqrt(total / count);
    System.out.println(String.format("mean %.4f, spread %.4f", mean, spread));
    for (int k = 1; k <= 3; k++) {
        int inside = 0;
        for (double x : values) {
            if (Math.abs(x - mean) <= k * spread) {
                inside = inside + 1;         // within k spreads of the mean
            }
        }
        double percent = 100.0 * inside / count;
        System.out.println(String.format("within %d: %.2f percent", k, percent));
    }
}
```
```python ex=nrm1
#@borrow nextfraction


def bell():                                  # one number from a bell: mean 0, spread 1
    total = 0
    for k in range(12):
        total = total + next_fraction()      # twelve numbers from 0 to 1 ...
    return total - 6                         # ... added up, minus their mean of 6


count = 100000
values = []
for i in range(count):
    values.append(bell())
bins = [0] * 14                              # bins of width 0.5, from -3.5 up to 3.5
for x in values:
    bin_number = int((x + 3.5) // 0.5)
    if 0 <= bin_number < 14:
        bins[bin_number] = bins[bin_number] + 1
for b in range(14):
    bar = "#" * (bins[b] // 500)
    print(f"{-3.5 + 0.5 * b:5.1f} {bins[b]:7d} {bar}")
mean = 0                                     # the mean and the spread, as in M6
for x in values:
    mean = mean + x / count
total = 0
for x in values:
    total = total + (x - mean) * (x - mean)
spread = (total / count) ** 0.5
print(f"mean {mean:.4f}, spread {spread:.4f}")
for k in range(1, 4):
    inside = 0
    for x in values:
        if abs(x - mean) <= k * spread:
            inside = inside + 1             # within k spreads of the mean
    percent = 100 * inside / count
    print(f"within {k}: {percent:.2f} percent")
```

The bars rise to a peak in the middle and fall away evenly on both sides: a bell. The measured mean is almost 0 and the spread almost 1, as planned. And the last three lines are the famous rule of the bell curve.

@@fig bell | The bell curve with its three bands. About 68% of the values lie within one spread of the middle, about 95% within two, and about 99.7% within three.

In symbols: the share of values within k spreads of the mean is 68.3% for k = 1, 95.4% for k = 2 and 99.7% for k = 3. The height of the curve at x is proportional to e<sup>−z<sup>2</sup>/2</sup>, where **z = (x − μ) ÷ σ** is the *z-score*: how many spreads x lies from the middle.

The run gives 67.8, 95.6 and 99.8, close to the rule. (Adding only twelve numbers makes a slightly short-tailed bell, and 100,000 values still leave a little luck in the last digit.)

The z-score is a ruler for "is this unusual?" Say a page loads in 300 ms on average with a spread of 50 ms. A load of 450 ms has z = (450 − 300) ÷ 50 = 3. Only about 3 loads in 1,000 are 3 or more spreads from the mean, in either direction, so 450 ms is worth a look. M16 uses the same z-score to judge the gap between two versions of a page.

**Not everything is a bell.** Response times and file sizes have a *long tail*: most values are small and a few are enormous. For those, the mean and the spread mislead, and the rule above does not hold. Quote the median and a high percentile such as p99 instead (M6). Check the shape before you trust the rule.

**Beta: what you believe about a rate.** Say 30 visitors out of 100 clicked a button. Is the real click rate 0.30? Probably not exactly: another 100 visitors could give 27 or 34. A *beta curve* shows how strongly each possible rate is believed, given what was seen. Before any visits, every rate from 0 to 1 is equally believable, which is the flat uniform curve. Then the data arrives. If the real rate were x, the chance of seeing s clicks and f misses (in one particular order) is x<sup>s</sup> × (1 − x)<sup>f</sup>. Rates that make the data likely deserve more belief, and that product is exactly the height of the curve.

In symbols: after s clicks and f misses, the height of the belief at rate x is proportional to x<sup>s</sup> × (1 − x)<sup>f</sup>. This is the beta curve Beta(α, β) with α = 1 + s and β = 1 + f. Its mean is α ÷ (α + β), and its spread is √(α × β ÷ ((α + β)<sup>2</sup> × (α + β + 1))).

The two settings of the curve are written α and β (alpha and beta), which is where the phrase "alpha-beta" comes from. The program below works out the curve on a grid of 10,000 possible rates, adds the heights up from the left, and reads off where the middle 95% of the belief lies.

::: newjava
`int[][] data = {{3, 10}, {30, 100}}` is a table: a row of rows (M10). `for (int[] one : data)` visits one row at a time, and `one[0]` is the first number in it. `Math.exp(x)` is e<sup>x</sup> (M12) and `Math.log(x)` is the natural logarithm (M2).
:::

```java ex=bet1
static double[] belief(int clicks, int misses) {   // how strongly each rate is believed
    int steps = 10000;
    double[] weight = new double[steps];
    double total = 0;
    for (int i = 0; i < steps; i++) {
        double rate = (i + 0.5) / steps;     // a possible rate, from 0 to 1
        weight[i] = Math.exp(clicks * Math.log(rate) + misses * Math.log(1 - rate));
        total = total + weight[i];
    }
    for (int i = 0; i < steps; i++) {
        weight[i] = weight[i] / total;       // scale: the weights now add up to 1
    }
    return weight;
}

static double rateBelow(double[] weight, double share) {   // the rate with share below
    double running = 0;
    for (int i = 0; i < weight.length; i++) {
        running = running + weight[i];
        if (running >= share) {
            return (i + 0.5) / weight.length;
        }
    }
    return 1;
}

public static void main(String[] args) {
    int[][] data = {{3, 10}, {30, 100}, {300, 1000}};   // clicks and visits
    for (int[] one : data) {
        int clicks = one[0];
        int visits = one[1];
        int alpha = 1 + clicks;
        int beta = 1 + visits - clicks;
        double size = alpha + beta;
        double mean = alpha / size;
        double spread = Math.sqrt(alpha * beta / (size * size * (size + 1)));
        double[] weight = belief(clicks, visits - clicks);
        double low = rateBelow(weight, 0.025);   // 2.5% of the belief lies below
        double high = rateBelow(weight, 0.975);  // and 2.5% lies above
        String line = String.format("%3d of %4d: ", clicks, visits);
        line = line + String.format("mean %.3f, spread %.4f", mean, spread);
        System.out.println(line + String.format(", range %.3f to %.3f", low, high));
    }
}
```
```python ex=bet1
import math


def belief(clicks, misses):                  # how strongly each rate is believed
    steps = 10000
    weight = []
    total = 0
    for i in range(steps):
        rate = (i + 0.5) / steps             # a possible rate, from 0 to 1
        height = math.exp(clicks * math.log(rate) + misses * math.log(1 - rate))
        weight.append(height)
        total = total + height
    for i in range(steps):
        weight[i] = weight[i] / total        # scale: the weights now add up to 1
    return weight


def rate_below(weight, share):               # the rate with this share below it
    running = 0
    for i in range(len(weight)):
        running = running + weight[i]
        if running >= share:
            return (i + 0.5) / len(weight)
    return 1


for clicks, visits in [(3, 10), (30, 100), (300, 1000)]:
    alpha = 1 + clicks
    beta = 1 + visits - clicks
    size = alpha + beta
    mean = alpha / size
    spread = (alpha * beta / (size * size * (size + 1))) ** 0.5
    weight = belief(clicks, visits - clicks)
    low = rate_below(weight, 0.025)          # 2.5% of the belief lies below
    high = rate_below(weight, 0.975)         # and 2.5% lies above
    line = f"{clicks:3d} of {visits:4d}: "
    line = line + f"mean {mean:.3f}, spread {spread:.4f}"
    print(line + f", range {low:.3f} to {high:.3f}")
```

@@fig betacurves | The same click rate of 0.3, seen through 10, 100 and 1,000 visits. The belief is always centred near 0.3, and it narrows as the data grows.

The three means are 0.333, 0.304 and 0.300, all near 0.3, but the spread shrinks from 0.13 to 0.045 to 0.0145, and the range of believable rates narrows from 0.11 to 0.61 down to 0.27 to 0.33. **More data does not change the best guess much. It makes you surer of it.** The spread falls like 1/√n again.

Beliefs also carry over from one round of testing to the next. Thirty clicks in 100 visits gives Beta(31, 71). If the next 900 visits bring 270 more clicks, the counts simply add: the belief becomes Beta(301, 701), the same as having seen 300 clicks in 1,000 visits in one go. Today's belief is tomorrow's starting point.

**Other shapes you will meet.** There is no code for these, only what to remember.

| Shape | Where you meet it | Worth remembering |
|:--|:--|:--|
| Binomial | The number of clicks among n visitors, heads in n flips, failures among n requests | With chance p each, the mean is n × p and the spread is √(n × p × (1 − p)). M16 uses it. |
| Poisson | Requests per second, or errors per hour: events that arrive independently at a steady average rate | The spread is the square root of the mean. |
| Exponential | The waiting time between such events | Many short gaps and a few long ones. Having waited a while tells you nothing about how much longer. |
| Heavy-tailed | Response times, file sizes, how popular pages are | A few huge values dominate. The mean misleads: quote the median and p99. |

::: later
Distributions are how an engineer says what "normal" looks like. An alert that fires when a metric is more than 3 spreads from its usual value uses the z-score. A load test reports p50 and p99 because response times are heavy-tailed. A model's weights usually start as small random numbers drawn from a bell or uniform shape. The next card uses the bell shape to decide whether a new version of a page really is better (M16).
:::

```java ex=dstcheck hidden
//@borrow nextfraction

static double bell() {
    double sum = 0;
    for (int k = 0; k < 12; k++) {
        sum = sum + nextFraction();
    }
    return sum - 6;
}

static double normalShare(double k) {        // the area under the bell between -k and k
    int slices = 200000;
    double width = 2 * k / slices;
    double area = 0;
    for (int i = 0; i < slices; i++) {
        double z = -k + (i + 0.5) * width;
        area = area + Math.exp(-z * z / 2) / Math.sqrt(2 * Math.PI) * width;
    }
    return area;
}

static double[] belief(int clicks, int misses) {
    int steps = 10000;
    double[] weight = new double[steps];
    double total = 0;
    for (int i = 0; i < steps; i++) {
        double rate = (i + 0.5) / steps;
        weight[i] = Math.exp(clicks * Math.log(rate) + misses * Math.log(1 - rate));
        total = total + weight[i];
    }
    for (int i = 0; i < steps; i++) {
        weight[i] = weight[i] / total;
    }
    return weight;
}

public static void main(String[] args) {
    boolean ok = true;
    ok = ok && String.format("%.3f", normalShare(1)).equals("0.683");
    ok = ok && String.format("%.3f", normalShare(2)).equals("0.954");
    ok = ok && String.format("%.3f", normalShare(3)).equals("0.997");
    ok = ok && Math.abs(Math.sqrt(1.0 / 12) - 0.2887) < 0.0001 && Math.abs(12 * (1.0 / 12) - 1.0) < 1e-12;
    int[] bins = new int[10];
    int count = 100000;
    double sum = 0;
    double squares = 0;
    for (int i = 0; i < count; i++) {
        int bin = (int) (nextFraction() * 10);
        bins[bin]++;
    }
    int total = 0;
    for (int b = 0; b < 10; b++) {
        total += bins[b];
        ok = ok && bins[b] > 9500 && bins[b] < 10500;
    }
    ok = ok && total == count;
    for (int i = 0; i < count; i++) {
        double x = bell();
        sum += x;
        squares += x * x;
    }
    double mean = sum / count;
    double spread = Math.sqrt(squares / count - mean * mean);
    ok = ok && Math.abs(mean) < 0.02 && Math.abs(spread - 1) < 0.02;
    int[][] data = {{3, 10}, {30, 100}, {300, 1000}};
    String[] expectRange = {"0.109 to 0.610", "0.219 to 0.396", "0.272 to 0.329"};
    String[] expectMean = {"0.333", "0.304", "0.300"};
    String[] expectSpread = {"0.1307", "0.0453", "0.0145"};
    for (int d = 0; d < 3; d++) {
        int clicks = data[d][0];
        int misses = data[d][1] - clicks;
        double[] w = belief(clicks, misses);
        double m = 0;
        double v = 0;
        double running = 0;
        double low = 0;
        double high = 1;
        for (int i = 0; i < w.length; i++) {
            double rate = (i + 0.5) / w.length;
            m += rate * w[i];
            running += w[i];
            if (low == 0 && running >= 0.025) {
                low = rate;
            }
            if (high == 1 && running >= 0.975) {
                high = rate;
            }
        }
        for (int i = 0; i < w.length; i++) {
            double rate = (i + 0.5) / w.length;
            v += (rate - m) * (rate - m) * w[i];
        }
        double alpha = 1 + clicks;
        double beta = 1 + misses;
        double formulaMean = alpha / (alpha + beta);
        double formulaSpread = Math.sqrt(alpha * beta / ((alpha + beta) * (alpha + beta) * (alpha + beta + 1)));
        ok = ok && Math.abs(m - formulaMean) < 0.0001 && Math.abs(Math.sqrt(v) - formulaSpread) < 0.0001;
        ok = ok && String.format("%.3f", formulaMean).equals(expectMean[d]);
        ok = ok && String.format("%.4f", formulaSpread).equals(expectSpread[d]);
        ok = ok && String.format("%.3f to %.3f", low, high).equals(expectRange[d]);
    }
    ok = ok && 1 + 30 + 270 == 301 && 1 + 70 + 630 == 701 && 100 + 900 == 1000;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=dstcheck hidden
import math

#@borrow nextfraction


def bell():
    return sum(next_fraction() for k in range(12)) - 6


def belief(clicks, misses):
    steps = 10000
    weight = []
    for i in range(steps):
        rate = (i + 0.5) / steps
        weight.append(math.exp(clicks * math.log(rate) + misses * math.log(1 - rate)))
    total = sum(weight)
    return [w / total for w in weight]


ok = True
for k, share in ((1, "0.683"), (2, "0.954"), (3, "0.997")):
    ok = ok and f"{math.erf(k / math.sqrt(2)):.3f}" == share
ok = ok and abs(math.sqrt(1 / 12) - 0.2887) < 0.0001
count = 100000
bins = [0] * 10
for i in range(count):
    bins[int(next_fraction() * 10)] += 1
ok = ok and sum(bins) == count and all(9500 < b < 10500 for b in bins)
values = [bell() for i in range(count)]
mean = sum(values) / count
spread = math.sqrt(sum(v * v for v in values) / count - mean * mean)
ok = ok and abs(mean) < 0.02 and abs(spread - 1) < 0.02
expect = [("0.333", "0.1307", "0.109 to 0.610"), ("0.304", "0.0453", "0.219 to 0.396"),
          ("0.300", "0.0145", "0.272 to 0.329")]
for (clicks, visits), (em, es, er) in zip([(3, 10), (30, 100), (300, 1000)], expect):
    misses = visits - clicks
    w = belief(clicks, misses)
    m = sum((i + 0.5) / len(w) * w[i] for i in range(len(w)))
    v = sum(((i + 0.5) / len(w) - m) ** 2 * w[i] for i in range(len(w)))
    running = 0
    low = high = None
    for i in range(len(w)):
        running += w[i]
        if low is None and running >= 0.025:
            low = (i + 0.5) / len(w)
        if high is None and running >= 0.975:
            high = (i + 0.5) / len(w)
    alpha, beta = 1 + clicks, 1 + misses
    f_mean = alpha / (alpha + beta)
    f_spread = math.sqrt(alpha * beta / ((alpha + beta) ** 2 * (alpha + beta + 1)))
    ok = ok and abs(m - f_mean) < 0.0001 and abs(math.sqrt(v) - f_spread) < 0.0001
    ok = ok and f"{f_mean:.3f}" == em and f"{f_spread:.4f}" == es and f"{low:.3f} to {high:.3f}" == er
ok = ok and 1 + 30 + 270 == 301 and 1 + 70 + 630 == 701
print("OK" if ok else "WRONG")
```

::: answer
**(b), a bell.** One random number alone is flat: the first program on this card gives each tenth of the range about 10,000 of the 100,000 numbers. But a total of twelve is near the middle unless almost all twelve are high, or almost all low, and that is rare. The second program takes 6 off each total, so that the middle is 0, and prints bars. The stretch near 0 holds about 19,000 of the numbers, and the stretch at −3.0 holds only 460.

In symbols: twelve numbers from 0 to 1 have a mean total of 12 × 0.5 = 6, so total − 6 is centred on 0.
:::

@@shelf 16 abtest "Reading an A/B test" "Did the new version really win, or was it luck?"

::: guess title="Pure luck?"
Versions A and B of a web page are really identical: each turns 11 visitors in 100 into sign-ups. You show each version to 1,000 visitors. How often will the two sign-up counts differ by 20 or more, a gap of 2 points, by luck alone?<br>
(a) almost never, under 1 time in 100<br>
(b) about 1 time in 6<br>
(c) about half the time<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** An *A/B test* shows version A (the current page, the *control*) to some visitors and version B (the change) to others, chosen **at random**. Because of the random choice, the two groups differ only by the change and by chance. Then it compares one number, such as the share of visitors who sign up (the *conversion rate*). The question is not "which number is bigger?", because B will almost always look a little different from A. The question is **"is the gap bigger than luck alone would make?"** This card uses the cards before it: chances and the 1/√n rule (M14), the spread and the bell curve (M15).

Say 1,000 visitors saw each version. A got 100 sign-ups (10%) and B got 120 (12%). B looks 2 points better. Is that real?

**Step 1: how much does a measured rate wobble?** M14 showed that a share measured on n visitors misses the real rate by about √(p × (1 − p) ÷ n), and M15 showed that the wobbles of independent things combine through their *squares*. The wobble of one measured rate has a name, its *standard error*. The gap between two rates wobbles by the two errors combined. Divide the gap by that wobble and you get a z-score (M15): how many spreads the gap lies from zero, and zero means "no difference". Last, luck keeps a measured gap within 1.96 spreads of the real gap 95% of the time (M15's "within two spreads, about 95%", made exact). So the measured gap plus or minus 1.96 spreads is a range that holds the real gap in 95% of repeated tests. Statisticians call it a *95% confidence interval*.

In symbols: miss(p) = √(p × (1 − p) ÷ n) for each version. miss(gap) = √(miss(A)<sup>2</sup> + miss(B)<sup>2</sup>). z = gap ÷ miss(gap). The 95% range is gap ± 1.96 × miss(gap).

::: newjava
In a `String.format` pattern, `%%` prints one percent sign. A lone `%` starts a placeholder such as `%.4f`, so a real percent sign has to be doubled. Python's f-strings need no such trick.
:::

```java ex=abt1
static void report(int visits, int signupsA, int signupsB) {
    double rateA = (double) signupsA / visits;
    double rateB = (double) signupsB / visits;
    double missA = Math.sqrt(rateA * (1 - rateA) / visits);    // the wobble of rate A
    double missB = Math.sqrt(rateB * (1 - rateB) / visits);
    double gap = rateB - rateA;
    double both = missA * missA + missB * missB;   // wobbles combine through squares
    double missGap = Math.sqrt(both);
    double z = gap / missGap;                // the gap, counted in spreads
    double low = gap - 1.96 * missGap;
    double high = gap + 1.96 * missGap;
    String line = visits + " each: gap " + String.format("%.4f", gap);
    line = line + String.format(", wobble %.4f, z %.2f", missGap, z);
    System.out.println(line + String.format(", 95%% range %.4f to %.4f", low, high));
}

public static void main(String[] args) {
    report(1000, 100, 120);                  // 10% against 12%
    report(4000, 400, 480);                  // same rates, 4 times the visitors
}
```
```python ex=abt1
def report(visits, signups_a, signups_b):
    rate_a = signups_a / visits
    rate_b = signups_b / visits
    miss_a = (rate_a * (1 - rate_a) / visits) ** 0.5     # the wobble of rate A
    miss_b = (rate_b * (1 - rate_b) / visits) ** 0.5
    gap = rate_b - rate_a
    both = miss_a * miss_a + miss_b * miss_b     # wobbles combine through squares
    miss_gap = both ** 0.5
    z = gap / miss_gap                       # the gap, counted in spreads
    low = gap - 1.96 * miss_gap
    high = gap + 1.96 * miss_gap
    line = str(visits) + " each: gap " + f"{gap:.4f}"
    line = line + f", wobble {miss_gap:.4f}, z {z:.2f}"
    print(line + f", 95% range {low:.4f} to {high:.4f}")


report(1000, 100, 120)                       # 10% against 12%
report(4000, 400, 480)                       # same rates, 4 times the visitors
```

@@fig gapbar | The same measured gap of 2 points. With 1,000 visitors a version, the 95% range runs from below zero to nearly 5 points, so the test cannot say whether B is better. With 4,000 a version, the range sits wholly above zero.

Read the two lines. **The measured gap is the same, 2 points, but the verdicts differ.** With 1,000 visitors a version, z is only 1.43, below 2, so the gap is the kind of thing the bell curve of M15 produces most of the time (95% of values lie within 2 spreads). The range runs from −0.74 to +4.74 points. It includes 0, so "no difference" is still possible. It also includes +4.7, so "a big win" is possible too. The test has simply not collected enough evidence. **"Not significant" does not mean "no effect"; it means "we do not know yet".** With 4,000 visitors a version, the wobble halves (4 times the data: M14), z is 2.86, and the whole range lies above zero: B is better, by somewhere between 0.6 and 3.4 points.

**Step 2: what would luck alone do?** Another way to see it is to pretend there is no difference at all. Give both versions the same sign-up rate, here 11% (the 220 sign-ups of both groups together, out of 2,000 visitors), and run the whole test 2,000 times with the generator of M14. In how many pretend tests does luck alone make a gap of 2 points or more?

```java ex=abt2
//@borrow nextfraction
//@borrow signups

public static void main(String[] args) {
    double shared = 220 / 2000.0;            // pretend A and B are really the same: 11%
    int tests = 2000;
    int bigGaps = 0;
    for (int t = 0; t < tests; t++) {
        int a = signups(1000, shared);       // one pretend test: 1,000 visitors each
        int b = signups(1000, shared);
        if (Math.abs(b - a) >= 20) {         // a gap of 2 points or more, either way
            bigGaps = bigGaps + 1;
        }
    }
    System.out.println(bigGaps + " of " + tests + " pretend tests: gap of 2+ points");
    double percent = 100.0 * bigGaps / tests;
    System.out.println(String.format("luck alone: %.2f percent of the time", percent));
}
```
```python ex=abt2
#@borrow nextfraction
#@borrow signups

shared = 220 / 2000                          # pretend A and B are really the same: 11%
tests = 2000
big_gaps = 0
for t in range(tests):
    a = signups(1000, shared)                # one pretend test: 1,000 visitors each
    b = signups(1000, shared)
    if abs(b - a) >= 20:                     # a gap of 2 points or more, either way
        big_gaps = big_gaps + 1
print(big_gaps, "of", tests, "pretend tests: gap of 2+ points")
percent = 100 * big_gaps / tests
print(f"luck alone: {percent:.2f} percent of the time")
```

That chance has a name, the **p-value**: *if there were really no difference, how often would luck alone give a gap at least this big?* Here it is about 1 in 6, far too common to be convincing. (The bell curve gives about 15% for z = 1.43. The pretend tests gave 16.65%, close enough, since 2,000 pretend tests carry some luck of their own.) By convention, people call a result *statistically significant* when the p-value is below 0.05, 1 chance in 20. That line is a convention, not a law of nature. A small p-value says the result would be surprising if nothing were going on. It does **not** say how likely it is that B is better.

**Step 3: the peeking trap.** The traffic arrives day by day, and it is tempting to check the numbers every morning and stop as soon as B looks like a winner. That breaks the 5% promise, because each look is another chance for luck to fool you. To see how much, run **A/A tests**, where both versions are the same and every "winner" is false. The program runs 1,000 of them, with 100 visitors a day per version for 20 days. It counts the tests that looked like a win (|z| above 1.96) on *at least one* day, and the tests that looked like a win on the *last* day.

```java ex=abt3
//@borrow nextfraction
//@borrow gapz

public static void main(String[] args) {
    int experiments = 1000;
    int sawAWin = 0;                         // looked like a win on at least one day
    int winAtTheEnd = 0;                     // looked like a win on day 20
    for (int e = 0; e < experiments; e++) {
        int a = 0;                           // sign-ups so far, version A
        int b = 0;                           // sign-ups so far, version B
        boolean peekedWin = false;
        for (int day = 1; day <= 20; day++) {
            for (int v = 0; v < 100; v++) {
                if (nextFraction() < 0.10) {
                    a = a + 1;               // 100 visitors a day see A: 10% sign up
                }
            }
            for (int v = 0; v < 100; v++) {
                if (nextFraction() < 0.10) {
                    b = b + 1;               // 100 see B: the same 10%
                }
            }
            if (Math.abs(zOfGap(a, b, day * 100)) > 1.96) {
                peekedWin = true;            // an eager team would stop here and ship B
            }
        }
        if (peekedWin) {
            sawAWin = sawAWin + 1;
        }
        if (Math.abs(zOfGap(a, b, 2000)) > 1.96) {
            winAtTheEnd = winAtTheEnd + 1;
        }
    }
    System.out.println("false win on some day: " + sawAWin + " of " + experiments);
    System.out.println("false win on day 20:    " + winAtTheEnd + " of " + experiments);
}
```
```python ex=abt3
#@borrow nextfraction
#@borrow gapz

experiments = 1000
saw_a_win = 0                                # looked like a win on at least one day
win_at_the_end = 0                           # looked like a win on day 20
for e in range(experiments):
    a = 0                                    # sign-ups so far, version A
    b = 0                                    # sign-ups so far, version B
    peeked_win = False
    for day in range(1, 21):
        for v in range(100):
            if next_fraction() < 0.10:
                a = a + 1                    # 100 visitors a day see A: 10% sign up
        for v in range(100):
            if next_fraction() < 0.10:
                b = b + 1                    # 100 see B: the same 10%
        if abs(z_of_gap(a, b, day * 100)) > 1.96:
            peeked_win = True                # an eager team would stop here and ship B
    if peeked_win:
        saw_a_win = saw_a_win + 1
    if abs(z_of_gap(a, b, 2000)) > 1.96:
        win_at_the_end = win_at_the_end + 1
print("false win on some day:", saw_a_win, "of", experiments)
print("false win on day 20:   ", win_at_the_end, "of", experiments)
```

Look at the two lines. Looking once, at the end, is fooled about 1 time in 20, as promised. **Looking every day and stopping at the first win is fooled more than 1 time in 4.** The more often you look, the more chances luck gets. The fix is to decide in advance how many visitors to collect, and to look only when you have them. (There are methods built for repeated looks, called sequential tests, but they must be designed in advance too.)

**Step 4: how many visitors?** Decide the *smallest gap worth shipping* before the test. A tiny gap needs a huge test, because the wobble must be smaller than the gap. A test that is too small will miss a real gap, as the first row of step 1 did. The chance that a test notices a real gap of the chosen size is its **power**, and 80% is the usual aim.

In symbols: the number of visitors per version is about n = 16 × p × (1 − p) ÷ gap<sup>2</sup>. The 16 comes from asking that the gap be (1.96 + 0.84) spreads wide, where 1.96 sets the 5% line and 0.84 gives 80% power, and from the two versions each adding their wobble: 2 × (1.96 + 0.84)<sup>2</sup> ≈ 15.7, rounded to 16. For p = 0.10 and a gap of 0.02: n = 16 × 0.1 × 0.9 ÷ 0.0004 = 3,600.

The program tests the rule of thumb. It runs 1,000 tests in which B is *really* 12% against A's 10%, with 3,600 visitors a version, and counts how many show B winning (z above 1.96).

```java ex=abt4
//@borrow nextfraction
//@borrow signups
//@borrow gapz

public static void main(String[] args) {
    double p = 0.10;                         // today's sign-up rate
    double gap = 0.02;                       // the smallest gap worth shipping
    int n = (int) Math.round(16 * p * (1 - p) / (gap * gap));
    System.out.println("visitors per version, by the rule: " + n);
    int tests = 1000;
    int noticed = 0;
    for (int t = 0; t < tests; t++) {
        int a = signups(n, 0.10);            // the old version: really 10%
        int b = signups(n, 0.12);            // the new version: really 12%
        if (zOfGap(a, b, n) > 1.96) {
            noticed = noticed + 1;           // this test noticed the real gap
        }
    }
    System.out.println("tests that noticed it: " + noticed + " of " + tests);
}
```
```python ex=abt4
#@borrow nextfraction
#@borrow signups
#@borrow gapz

p = 0.10                                     # today's sign-up rate
gap = 0.02                                   # the smallest gap worth shipping
n = round(16 * p * (1 - p) / (gap * gap))
print("visitors per version, by the rule:", n)
tests = 1000
noticed = 0
for t in range(tests):
    a = signups(n, 0.10)                     # the old version: really 10%
    b = signups(n, 0.12)                     # the new version: really 12%
    if z_of_gap(a, b, n) > 1.96:
        noticed = noticed + 1                # this test noticed the real gap
print("tests that noticed it:", noticed, "of", tests)
```

About 78 tests in 100 notice the gap, close to the 80% that the rule aims for. Notice what 3,600 visitors a version means for a page with 500 visitors a day: both versions together need 7,200 visitors, which takes about two weeks (7,200 ÷ 500 = 14.4 days). That is a cost to weigh *before* starting.

**Step 5: many numbers, one winner.** A dashboard often shows 20 numbers per test. Each has its own 1-in-20 false alarm. By the rule of M14 (count the opposite): the chance that *none* of m independent numbers raises a false alarm is 0.95<sup>m</sup>, so the chance of at least one is 1 − 0.95<sup>m</sup>.

```java ex=abt5
public static void main(String[] args) {
    System.out.println("numbers checked   chance of at least one false alarm");
    int[] counts = {1, 5, 20};
    for (int m : counts) {
        double chance = 1 - Math.pow(0.95, m);
        System.out.println(String.format("%15d   %.4f", m, chance));
    }
}
```
```python ex=abt5
print("numbers checked   chance of at least one false alarm")
for m in [1, 5, 20]:
    chance = 1 - 0.95 ** m
    print(f"{m:15d}   {chance:.4f}")
```

Check 20 numbers and you should expect a "win" somewhere almost two times in three, even if nothing changed. **Name the one number that decides the test before it starts.** The others can still be reported, but as clues for the next test, not as proof.

**A short checklist for reading an A/B result.** These are the questions to ask, or to answer, in a debate about whether to ship.

1. What was the guess, written as a sentence that can be wrong? ("The shorter form raises sign-ups.")
2. Which *one* number decides it, and what is the smallest gap worth shipping?
3. How many visitors per version, and was that decided before the test began?
4. How often was the result looked at, and when did the test stop?
5. How many other numbers were checked?
6. What is the gap *and its 95% range*, not just "significant"? Is even the low end of the range worth shipping?
7. What do we now believe, and what is the next guess? The range from this test is the starting belief of the next one, and counts from earlier rounds simply add (M15).

::: later
This is the same reasoning behind a load test, a model comparison and a canary release: measure, say how much the measurement can wobble, and decide by the size of the wobble rather than by the size of the difference. Run a model against the old one on the same test set and the same question comes up: is the gain bigger than luck? The tools here are the beginning. Real experiments also deal with uneven groups, results that differ by user type, and effects that fade, and a statistician is a good person to bring in early.
:::

```java ex=abtcheck hidden
//@borrow nextfraction
//@borrow signups
//@borrow gapz

static double erf(double x) {                // the area under the bell, by thin slices
    int slices = 100000;
    double width = x / slices;
    double sum = 0;
    for (int i = 0; i < slices; i++) {
        double t = (i + 0.5) * width;
        sum = sum + Math.exp(-t * t) * width;
    }
    return 2 / Math.sqrt(Math.PI) * sum;
}

public static void main(String[] args) {
    boolean ok = true;
    double rateA = 0.10;
    double rateB = 0.12;
    double missA = Math.sqrt(rateA * (1 - rateA) / 1000);
    double missB = Math.sqrt(rateB * (1 - rateB) / 1000);
    double missGap = Math.sqrt(missA * missA + missB * missB);
    ok = ok && String.format("%.4f", missGap).equals("0.0140");
    ok = ok && String.format("%.2f", 0.02 / missGap).equals("1.43");
    ok = ok && String.format("%.4f", 0.02 - 1.96 * missGap).equals("-0.0074");
    ok = ok && String.format("%.4f", 0.02 + 1.96 * missGap).equals("0.0474");
    double missGap4 = Math.sqrt(rateA * (1 - rateA) / 4000 + rateB * (1 - rateB) / 4000);
    ok = ok && Math.abs(missGap4 * 2 - missGap) < 1e-12;
    ok = ok && String.format("%.2f", 0.02 / missGap4).equals("2.86");
    ok = ok && String.format("%.4f", 0.02 - 1.96 * missGap4).equals("0.0063");
    ok = ok && String.format("%.4f", 0.02 + 1.96 * missGap4).equals("0.0337");
    ok = ok && Math.abs(erf(1.96 / Math.sqrt(2)) - 0.95) < 0.0001;
    ok = ok && String.format("%.3f", 1 - erf(1.43 / Math.sqrt(2))).equals("0.153");
    ok = ok && Math.abs(zOfGap(100, 120, 1000) - 0.02 / missGap) < 0.05;
    ok = ok && zOfGap(0, 0, 100) == 0 && zOfGap(50, 50, 100) == 0;
    ok = ok && Math.round(16 * 0.1 * 0.9 / (0.02 * 0.02)) == 3600;
    ok = ok && Math.abs(2 * (1.96 + 0.84) * (1.96 + 0.84) - 15.68) < 1e-9;
    ok = ok && String.format("%.4f", 1 - Math.pow(0.95, 20)).equals("0.6415");
    ok = ok && String.format("%.4f", 1 - Math.pow(0.95, 5)).equals("0.2262");
    ok = ok && Math.abs(2 * 3600 / 500.0 - 14.4) < 1e-12 && 220 / 2000.0 == 0.11;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=abtcheck hidden
import math

#@borrow nextfraction
#@borrow signups
#@borrow gapz

ok = True
rate_a, rate_b = 0.10, 0.12
miss_a = math.sqrt(rate_a * (1 - rate_a) / 1000)
miss_b = math.sqrt(rate_b * (1 - rate_b) / 1000)
miss_gap = math.sqrt(miss_a ** 2 + miss_b ** 2)
ok = ok and f"{miss_gap:.4f}" == "0.0140" and f"{0.02 / miss_gap:.2f}" == "1.43"
ok = ok and f"{0.02 - 1.96 * miss_gap:.4f}" == "-0.0074" and f"{0.02 + 1.96 * miss_gap:.4f}" == "0.0474"
miss_gap4 = math.sqrt(rate_a * (1 - rate_a) / 4000 + rate_b * (1 - rate_b) / 4000)
ok = ok and abs(miss_gap4 * 2 - miss_gap) < 1e-12 and f"{0.02 / miss_gap4:.2f}" == "2.86"
ok = ok and f"{0.02 - 1.96 * miss_gap4:.4f}" == "0.0063" and f"{0.02 + 1.96 * miss_gap4:.4f}" == "0.0337"
ok = ok and abs(math.erf(1.96 / math.sqrt(2)) - 0.95) < 0.0001
ok = ok and f"{1 - math.erf(1.43 / math.sqrt(2)):.3f}" == "0.153"
ok = ok and abs(z_of_gap(100, 120, 1000) - 0.02 / miss_gap) < 0.05
ok = ok and z_of_gap(0, 0, 100) == 0 and z_of_gap(50, 50, 100) == 0
ok = ok and round(16 * 0.1 * 0.9 / (0.02 * 0.02)) == 3600
ok = ok and abs(2 * (1.96 + 0.84) ** 2 - 15.68) < 1e-9
ok = ok and f"{1 - 0.95 ** 20:.4f}" == "0.6415" and f"{1 - 0.95 ** 5:.4f}" == "0.2262"
ok = ok and abs(2 * 3600 / 500 - 14.4) < 1e-12 and 220 / 2000 == 0.11
print("OK" if ok else "WRONG")
```

::: answer
**(b), about 1 time in 6.** Each count wobbles from test to test around 110, and the gap between two wobbling counts wobbles even more. The program on this card runs 2,000 pretend tests of two identical versions and prints `333 of 2000 pretend tests: gap of 2+ points` and then `luck alone: 16.65 percent of the time`. So a 2-point gap seen once, with 1,000 visitors on each side, does not prove that B is better.

In symbols: 333 ÷ 2000 = 0.1665, which is 16.65 percent.
:::

@@chapter toolindex "Where each maths tool lives" yellow

Some of the tools on this shelf were already needed by the axioms, so they live there. This table says where to find each one, and the cards of the shelf say where each tool comes back later.

| The tool | Where to find it |
|:--|:--|
| Binary: counting with 0 and 1 | Axioms 8 and 9 |
| Decimals and their rounding | Axiom 11 |
| True, false, AND, OR, NOT | Axioms 16 and 17 |
| Division, floor division, remainders, even and odd | Axiom 7, then Layer 1 |
| Powers | M1 |
| Logarithms | M2 |
| Factorials, counting orders and choices | M3 |
| How fast work grows (Big O) | M4, then Axiom 27 |
| Hexadecimal and base 64 | M5 |
| Mean, median and spread | M6 |
| Random numbers and entropy | M7 |
| Sets | M8, then Interlude A |
| Vectors | M9 |
| Matrices | M10 |
| Graphs | M11 |
| Fitting a line, turning a number into a probability | M12 |
| Remainders on a ring, wrapping round, hashing text | M13 |
| Chance, the opposite, independence, expected value | M14 |
| Distributions: uniform, normal, beta | M15 |
| Reading an A/B test, confidence ranges, peeking | M16 |
