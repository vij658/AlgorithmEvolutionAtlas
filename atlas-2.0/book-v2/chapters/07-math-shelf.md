<!-- V3 · 2026-12-26 16:44 CST -->
@@part mathshelf "The maths shelf" yellow

The axioms are the rules everything else stands on. Beside them sits a small shelf of *maths tools* that programmers pick up again and again. Code is a way of doing maths with a machine: the maths gives the base, and the machine gives the speed.

None of these tools is hard, and you do not have to master them now. Every card here is short. It says what the tool is in plain words, writes the same idea in symbols, runs it in Java and in Python, and ends with a box that says where it comes back later in the Atlas. Some tools are already inside an axiom: binary, hexadecimal, decimals, true and false, remainders and counting steps. A table at the end of the shelf says where each one lives.

@@shelf 1 exponents "Exponents" "Multiply a number by itself again and again."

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

@@shelf 2 logarithms "Logarithms" "The question a power asks backwards: how many times?"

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
print("OK" if ok else "WRONG")
```

@@shelf 3 factorials "Factorials and counting" "How many ways can things be lined up, or picked?"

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

::: later
Counting orders and choices is how you size a search before running it: 20 people have more than two million million million orderings, so a program that tries them all is hopeless (M4). Problem 11 counts the zeros at the end of n!. A stair-climbing question is the Fibonacci rule in disguise, and computing Fibonacci naively, by calling itself twice for every number, does a doubling amount of work (M4) until answers are remembered instead of recomputed. Later layers meet counting in permutation, subset and "how many ways" problems, and in system design when you count how many combinations a design must handle.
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

@@shelf 4 growth "How fast the work grows" "Count steps, and watch how the count changes as the input gets bigger."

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

@@shelf 5 bases "Hex and base 64" "Writing bits in a shorter way."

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

@@shelf 6 stats "Mean, median and spread" "Three small numbers that describe a big pile of numbers."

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

@@shelf 7 random "Random numbers and entropy" "A rule that looks random, and what it takes to be truly unpredictable."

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

@@shelf 8 sets "Sets" "A pile of different things, with no order and no repeats."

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

@@shelf 9 vectors "Vectors" "A short list of numbers that is treated as one thing."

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

@@shelf 10 matrices "Matrices" "A table of numbers that turns one vector into another."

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

@@shelf 11 graphs "Graphs" "Dots joined by lines: the shape of roads, friends and links."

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

@@shelf 12 fit "Fitting a line" "Learning a rule from examples: guess, measure the miss, nudge."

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

Suppose a line had been fitted to pass-or-fail results, and it came out as z = −3 + 1.2 × (hours studied). These numbers are made up for the illustration. The sigmoid turns each z into the chance of passing.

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
This card is the whole outline of machine learning in miniature: a model (a line, then a sigmoid), a way to measure the miss, and the guess-and-refine loop that shrinks it. A neuron in the AI chapters is a dot product (M9) followed by a squash such as the sigmoid or the ReLU of Axiom 15, and a layer is a matrix (M10) of such neurons. Layer 1's "guess and refine" block and Problem 20 (Sqrt) are the same loop on a smaller scale.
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
| Fitting a line, probabilities | M12 |
