<!-- V15 · 2026-12-28 20:29 CST -->
@@part problems0 "Problems that stand on the axioms alone" grey

The first fourteen problems need nothing but the axioms. No Layer 1 block is used yet, and that is on purpose. The blocks of the next part are *names for patterns*, and the patterns turn up again and again in these very problems: a loop that adds up as it goes, a remainder that tests for divisibility, a division that peels the last digit off a number. You meet each pattern by doing it by hand. Only afterwards does it get a name.

**Why this order.** Each problem adds exactly one new idea to the ones before it, so no problem is a bigger jump than the step it adds.

| # | Problem | The one new idea |
|---|---|---|
| 1 | Add Two Integers | the shape of an answer: a function |
| 2 | Convert the Temperature | stretch, then shift; decimals are close |
| 3 | Calculate Delayed Arrival Time | the remainder as a wrapping clock |
| 4 | Find Closest Person | compare distances, not positions |
| 5 | Type of Triangle | AND and OR; the order of the tests |
| 6 | Fizz Buzz | a loop with remainders |
| 7 | Categorize Box | two questions, four answers; overflow |
| 8 | Maximum Containers on a Ship | how many fit; the tighter limit wins |
| 9 | Account Balance After Rounded Purchase | rounding is "add half, then chop" |
| 10 | Power of Three | peel one factor at a time |
| 11 | Factorial Trailing Zeroes | count the factors, not the number |
| 12 | Excel Sheet Column Number | reading a number in base 26 |
| 13 | Sum of Digits in Base K | peel digits off with remainder |
| 14 | Number Complement | flip bits with a mask |

**How a problem card is laid out.** Every card has the same parts, in the same order, so you always know where you are.

- **The task** says what is asked, in my own words and with numbers of my own. The site's wording and examples are not copied here; read them on the site when you practise.
- **Think first** gives the picture and the plan before any code. Wherever a rule is told in English, a line marked *In symbols* tells it again in maths.
- **The code** has Java first and Python under it, the same plan in both. A coloured edge tells them apart: orange for Java, blue for Python. A box called *New in Java* or *New in Python* explains a piece of syntax the first time it is used.
- **Watch it run** shows what the program really printed. Every program in this book was run, and every output is the one the machine gave.
- **Why it works** gives the reason, so that you can trust the plan and not only copy it. Blue *Logic* boxes hold what is true in every language. Gold *Fact* boxes hold what changes with the language or the machine.
- **What it costs** counts the steps, as Axiom 27 taught.
- **Breaks when** shows concrete slips, each with its real output.

**Names.** The Java functions carry the names the practice site uses. The Python ones carry the same names in Python's usual style, with small letters and underscores (`find_closest`, where Java says `findClosest`). To paste one of the book's functions into the site, put it inside `class Solution { }` in Java (the word `static` may stay), or inside `class Solution:` in Python with `self` added as the first value in the brackets. Problem 1 shows the site's own container once, in full.

@@problem 1 2235 addtwo "Add Two Integers" "The axiom Add, wearing a function's coat." stands=ax:add,ax:fixedwidth,ax:call

::: guess title="Spot the slip"
A function is meant to add two numbers, but its body is only the line `a + b`, with no `return` in front of it. Python calls it with 12 and 5 and prints whatever comes back. What does it print?<br>
(a) 17<br>
(b) None<br>
(c) an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** Two whole numbers come in, and their sum goes out. For 12 and 5 the answer is 17, and for −4 and 9 it is 5. Each of the two numbers lies between −100 and 100.

**Think first.** There is nothing to work out. The machine's `+` does the whole job, and this book counts it as **one step** (Axiom 1). So why is the problem here? Because it shows the *shape* that every answer in this part will have: values go in through the round brackets of a function, and one value comes back with `return` (Axiom 22).

@@fig funcbox addTwo 17 "a = 12" "b = 5" | A function is a box with a name. The values are handed in on the left, and one value comes out on the right.

In symbols: addTwo(a, b) = a + b, so addTwo(12, 5) = 17 and addTwo(−4, 9) = 5.

**How the site wants it.** On the practice site your function lives inside a ready-made container called `Solution`. The site calls your function with its own test values and compares what comes back with the answer it expects. For this problem the site's box looks like the code below. The lines at the bottom, the ones that print, play the part of the site's test run.

```java ex=pr01a
class Solution {
    public int sum(int num1, int num2) {
        return num1 + num2;
    }
}

public class Main {
    public static void main(String[] args) {
        Solution site = new Solution();          // the site makes one container ...
        System.out.println(site.sum(12, 5));     // ... and runs your function inside it
        System.out.println(site.sum(-4, 9));
    }
}
```
```python ex=pr01a
class Solution:
    def sum(self, num1: int, num2: int) -> int:
        return num1 + num2

site = Solution()                 # the site makes one container ...
print(site.sum(12, 5))            # ... and runs your function inside it
print(site.sum(-4, 9))
```

::: newjava
`class Solution { ... }` is the container. `public int sum(int num1, int num2)` reads from left to right. `public` lets the site's own code see the function. `int` is the kind of value that comes back. `sum` is the name. Each `int name` in the brackets is a value handed in, with its kind. `new Solution()` makes one container, and `site.sum(12, 5)` runs the function inside it. In this book a function is written without the container and with the word `static`, as Axiom 22 showed. It is the same function.
:::

::: newpy
`class Solution:` is the container. Inside it, `def sum(self, num1: int, num2: int) -> int:` is the function. `self` stands for the container itself. Python always hands it in first, so it must be in the list even though you never write it when you call. `: int` and `-> int` are notes for the reader about the kinds of value. Python does not check them. `Solution()` makes one container, and `site.sum(12, 5)` runs the function inside it.
:::

From here on the book leaves the container out, to keep the code short. For this first problem the book also changes the name to `addTwo` (Python: `add_two`). Python already owns a function named `sum`, which adds up a whole list, and a function of your own with the same name would hide it. A name is only a label. The caller just has to use the same one.

**Watch it run.** The same function, called with five pairs. The last two pairs are the edges of the limits: the biggest and the smallest answer the problem can ask for.

```java ex=pr01b
static int addTwo(int a, int b) {
    return a + b;                            // Axiom 1: one step
}

static void show(int a, int b) {
    System.out.println(a + " + " + b + " = " + addTwo(a, b));
}

public static void main(String[] args) {
    show(12, 5);
    show(-4, 9);
    show(0, 0);
    show(100, 100);                          // the biggest answer the limits allow
    show(-100, -100);                        // the smallest
}
```
```python ex=pr01b
def add_two(a, b):
    return a + b                             # Axiom 1: one step

def show(a, b):
    print(a, "+", b, "=", add_two(a, b))

show(12, 5)
show(-4, 9)
show(0, 0)
show(100, 100)                               # the biggest answer the limits allow
show(-100, -100)                             # the smallest
```

**Read the limits first.** The problem promises that both numbers lie between −100 and 100. So the sum lies between −200 and 200, and that fits in an `int` with room to spare (Axiom 10). The limits are part of the problem. They tell you which box is safe and, later on, how many steps you can afford (Axiom 27). Outside the limits the same one line goes wrong in Java, and only in Java:

```java ex=pr01c
static int addTwo(int a, int b) {
    return a + b;
}

public static void main(String[] args) {
    System.out.println(addTwo(100, 100));          // inside the limits
    System.out.println(addTwo(2147483647, 1));     // far outside them
}
```
```python ex=pr01c diff
def add_two(a, b):
    return a + b

print(add_two(100, 100))                           # inside the limits
print(add_two(2147483647, 1))                      # far outside them
```

The Java box ran out of room and wrapped round to the bottom of the wheel (Axiom 10). The Python number simply grew. Nothing in the one line of code tells you which of the two you will get. The limits do.

**What it costs.** One addition, whatever the two numbers are.

In symbols: T(n) = 1. The count of steps is a constant, and it does not grow with the input (Axiom 27).

::: breaks
**No `return`.** Write `a + b` and forget the word `return`, and the sum is worked out and thrown away. Java notices before the program even starts. Python runs, and quietly hands back `None`, the value that means "nothing":
:::

```java ex=pr01d expect=compile-error
static int addTwo(int a, int b) {
    a + b;                                   // worked out, but nobody is handed it
}
```
```python ex=pr01d diff
def add_two(a, b):
    a + b                                    # worked out, but nobody is handed it

print(add_two(12, 5))
```

::: later
**Problem 18, Sum of Two Integers,** in the next edition, asks for this very answer with the `+` sign forbidden. You will build it from bit tricks (Axioms 17 and 18), and you will see that the chip itself adds this way.
:::

::: try
Call `addTwo` with 2147483647 and 1 in Java. Then call it with −2147483648 and −1. Which way does each one fall off the end of the box? The wheel in Axiom 10 will tell you. Then write `subtractTwo` and check it against `addTwo` with a minus sign put in front of the second number.
:::

```java ex=pr01z hidden
static int addTwo(int a, int b) {
    return a + b;
}

static int countOn(int a, int b) {           // slow reference: add or take away one at a time
    int r = a;
    for (int i = 0; i < Math.abs(b); i++) {
        r = (b >= 0) ? r + 1 : r - 1;
    }
    return r;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = -100; a <= 100; a++) {
        for (int b = -100; b <= 100; b++) {
            ok = ok && addTwo(a, b) == countOn(a, b);
        }
    }
    ok = ok && addTwo(100, 100) == 200 && addTwo(-100, -100) == -200;
    ok = ok && addTwo(12, 5) == 17 && addTwo(-4, 9) == 5;
    ok = ok && addTwo(2147483647, 1) == -2147483648;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr01z hidden
def add_two(a, b):
    return a + b

def count_on(a, b):                          # slow reference: add or take away one at a time
    r = a
    for i in range(abs(b)):
        r = r + 1 if b >= 0 else r - 1
    return r

ok = True
for a in range(-100, 101):
    for b in range(-100, 101):
        ok = ok and add_two(a, b) == count_on(a, b)
ok = ok and add_two(100, 100) == 200 and add_two(-100, -100) == -200
ok = ok and add_two(12, 5) == 17 and add_two(-4, 9) == 5
ok = ok and add_two(2147483647, 1) == 2147483648
print("OK" if ok else "FAILED")
```

::: answer
**(b), None.** Python works out 12 + 5 inside the function and then lets the 17 go, because nothing hands it back to the caller. A function that never reaches a `return` gives back the special value `None`, which means "nothing here". The program on this card prints `None`. Java will not run such a function at all: it stops at the compile step with `error: not a statement`.
:::

@@problem 2 2469 temperature "Convert the Temperature" "Same heat, three rulers: stretch the step, then shift the zero." stands=ax:multiply,ax:add,ax:floatnum,ax:call

::: guess title="A rise of ten"
A kettle warms up by 10 degrees Celsius. By how many degrees does a Fahrenheit thermometer in the same kettle rise?<br>
(a) 10<br>
(b) 18<br>
(c) 42<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** A temperature comes in as a decimal number of degrees Celsius, between 0 and 1000. Two numbers go out, together in one row: the same temperature in kelvin, and in degrees Fahrenheit. The two rules are given. Kelvin is Celsius plus 273.15. Fahrenheit is Celsius times 1.80, plus 32. An answer that lies within 0.00001 of the true one is accepted. For 36.5 degrees Celsius the answer is 309.65 kelvin and 97.7 degrees Fahrenheit.

**Think first.** The three scales measure the same heat with three different rulers. Two rulers can differ in only two ways: where they put their zero, and how long one step is.

@@fig rulers | Three rulers for one heat. The dashed lines mark the two landmarks, water freezing and water boiling. All three rulers are lined up on them.

Read the picture from top to bottom. Kelvin and Celsius have the *same step*: when it gets one degree Celsius hotter, it gets one kelvin hotter. Only the zero is moved, by 273.15. So the Kelvin answer is the Celsius number plus 273.15.

Fahrenheit differs in both ways. Its zero is somewhere else: water freezes at 32. And its step is shorter. The hundred Celsius steps between freezing and boiling are 180 Fahrenheit steps, from 32 up to 212. So one Celsius step is 180 ÷ 100 = 1.8 Fahrenheit steps. The rule is "stretch by 1.8, then shift by 32".

In symbols: K = C + 273.15 and F = 1.8 × C + 32. Check the two landmarks. C = 0 gives F = 0 + 32 = 32. C = 100 gives F = 180 + 32 = 212. Both are right.

A rule of the shape y = a × x + b is a *straight line*: a is the stretch and b is the shift. Two known points fix both numbers. Here a = (212 − 32) ÷ (100 − 0) = 1.8, and b is the value at x = 0, which is 32. (Maths shelf card M12, *Fitting a line*, goes the other way: it finds the line from many points.)

**The code.** A function can hand back only one value, so the two answers travel together in one row (Axiom 23).

::: newjava
`double[]` is a row of decimal numbers. `new double[] {kelvin, fahrenheit}` makes a new row holding the two answers. `Arrays.toString(row)` turns a row into text such as `[309.65, 97.7]`; it needs `import java.util.Arrays;` at the top of the file. Python hands back a list, `[kelvin, fahrenheit]`, and prints it in the same shape.
:::

```java ex=pr02a
import java.util.Arrays;

static double[] convertTemperature(double celsius) {
    double kelvin = celsius + 273.15;             // same step: only the zero moves
    double fahrenheit = celsius * 1.80 + 32.00;   // stretch by 1.8, then shift by 32
    return new double[] {kelvin, fahrenheit};     // a row of two numbers
}

public static void main(String[] args) {
    double[] cases = {0, 25, 36.5, 37, 100};
    for (double c : cases) {
        System.out.println(c + " C -> " + Arrays.toString(convertTemperature(c)));
    }
}
```
```python ex=pr02a
def convert_temperature(celsius):
    kelvin = celsius + 273.15                     # same step: only the zero moves
    fahrenheit = celsius * 1.80 + 32.00           # stretch by 1.8, then shift by 32
    return [kelvin, fahrenheit]                   # a list of two numbers

for c in [0.0, 25.0, 36.5, 37.0, 100.0]:
    print(c, "C ->", convert_temperature(c))
```

**Watch it run.** Read each line as [kelvin, fahrenheit]. The first row is the landmark: freezing water is 273.15 kelvin and 32 degrees Fahrenheit. The last row is the other landmark. Look closely at the line for 37 degrees, the usual body temperature. The Fahrenheit number should be 98.6, and it is not quite.

**Why 98.60000000000001?** A `double` keeps about 16 digits of a number and stores them in binary (Axiom 11). Neither 1.8 nor 98.6 is a sum of powers of two, so each is stored as the nearest number that is, and the small leftovers collect in the last digit. This is no fault of Java or Python: both do exactly the same, as the identical output shows. The site knows it and accepts anything within 0.00001. So the rule for decimals is: never ask whether two of them are *equal*. Ask whether their *distance* (Axiom 2) is small.

```java ex=pr02b
double fahrenheit = 37.0 * 1.80 + 32.00;
double expected = 98.6;
System.out.println(fahrenheit);                               // every digit there is
System.out.println(fahrenheit == expected ? "equal" : "not equal");   // exact
double gap = Math.abs(fahrenheit - expected);                 // the distance (Axiom 2)
System.out.println(gap < 0.00001 ? "close enough" : "too far");
System.out.println(String.format("%.5f", fahrenheit));        // rounded to 5 places
```
```python ex=pr02b
fahrenheit = 37.0 * 1.80 + 32.00
expected = 98.6
print(fahrenheit)                                             # every digit there is
print("equal" if fahrenheit == expected else "not equal")   # exact
gap = abs(fahrenheit - expected)                              # the distance (Axiom 2)
print("close enough" if gap < 0.00001 else "too far")
print(f"{fahrenheit:.5f}")                                    # rounded to 5 places
```

::: fact
**The tolerance is part of the problem.** "Within 0.00001" is how the site says that decimals are close, not exact. In your own programs, pick a tolerance that suits the job: far smaller than the differences you care about, and far bigger than the leftover in the last digit (about 0.000000000000014 here).
:::

::: logic
**Why a straight line is enough.** Both rulers move evenly. Twice the heat above freezing is twice as many steps on every ruler, so a rule that stretches by a fixed amount and then shifts by a fixed amount cannot go wrong anywhere on the scale. As a last check, the two scales meet at −40: 1.8 × (−40) + 32 = −72 + 32 = −40. That is the one temperature that reads the same on both.
:::

**What it costs.** One addition for kelvin, and one multiplication and one addition for Fahrenheit: three steps, whatever the temperature is.

In symbols: T(n) = 3, a constant (Axiom 27).

::: breaks
**Whole-number division in Java.** The rule is often remembered as "9 over 5 times C, plus 32". Written as `9 / 5 * celsius + 32`, the part `9 / 5` divides two whole numbers, so Java chops it down to 1 (Axiom 7) and the stretch disappears. Python's `/` always gives a decimal, so Python gets it right:
:::

```java ex=pr02c
double celsius = 37.0;
double right = celsius * 1.80 + 32.00;
double wrong = 9 / 5 * celsius + 32;               // 9 / 5 is chopped down to 1
System.out.println("9 / 5 = " + 9 / 5);
System.out.println(right);
System.out.println(wrong);
```
```python ex=pr02c diff
celsius = 37.0
right = celsius * 1.80 + 32.00
wrong = 9 / 5 * celsius + 32                       # Python's / keeps the decimals
print("9 / 5 =", 9 / 5)
print(right)
print(wrong)
```

The fix in Java is to write the decimal point: `9.0 / 5`, or simply `1.80` as the code above does.

::: story label=documented src=mco
On 23 September 1999 the spacecraft Mars Climate Orbiter was lost as it reached Mars. The board that investigated named the root cause: some thruster numbers were produced in English units by one piece of ground software, while the rest of the system expected metric units. Every number was a perfectly good number. It was the unit that was wrong. A number with no unit is half a fact, and in this problem the unit *is* the answer: kelvin and Fahrenheit are two different rulers.
:::

::: try
Add Rankine (Fahrenheit plus 459.67). Convert 0.1, 0.2, 0.3 and read the last digits.
:::

```java ex=pr02z hidden
import java.math.BigDecimal;

static double[] convertTemperature(double celsius) {
    return new double[] {celsius + 273.15, celsius * 1.80 + 32.00};
}

public static void main(String[] args) {
    boolean ok = true;
    for (int tenths = 0; tenths <= 10000; tenths++) {
        double c = tenths / 10.0;
        double[] got = convertTemperature(c);
        BigDecimal exactC = new BigDecimal(tenths).divide(new BigDecimal(10));
        double k = exactC.add(new BigDecimal("273.15")).doubleValue();
        double f = exactC.multiply(new BigDecimal("1.8")).add(new BigDecimal("32")).doubleValue();
        ok = ok && Math.abs(got[0] - k) < 0.00001 && Math.abs(got[1] - f) < 0.00001;
    }
    ok = ok && convertTemperature(0)[1] == 32.0 && convertTemperature(100)[1] == 212.0;
    ok = ok && Math.abs(convertTemperature(36.5)[0] - 309.65) < 0.00001;
    ok = ok && 37.0 * 1.80 + 32.00 != 98.6 && 9 / 5 == 1;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr02z hidden
from decimal import Decimal

def convert_temperature(celsius):
    return [celsius + 273.15, celsius * 1.80 + 32.00]

ok = True
for tenths in range(0, 10001):
    c = tenths / 10.0
    got = convert_temperature(c)
    exact_c = Decimal(tenths) / Decimal(10)
    k = float(exact_c + Decimal("273.15"))
    f = float(exact_c * Decimal("1.8") + Decimal("32"))
    ok = ok and abs(got[0] - k) < 0.00001 and abs(got[1] - f) < 0.00001
ok = ok and convert_temperature(0.0)[1] == 32.0 and convert_temperature(100.0)[1] == 212.0
ok = ok and abs(convert_temperature(36.5)[0] - 309.65) < 0.00001
ok = ok and 37.0 * 1.80 + 32.00 != 98.6 and 9 / 5 == 1.8
print("OK" if ok else "FAILED")
```

::: answer
**(b), 18.** A Fahrenheit degree is smaller than a Celsius degree: one Celsius step is 1.8 Fahrenheit steps. The 32 only moves the zero. A rise is a *difference*, so the shift cancels out and is not added to it, which rules out 42. The program on this card prints 0 degrees Celsius as 32.0 and 100 degrees as 212.0: a rise of 180 for 100 degrees, which is 1.8 for each.

In symbols: F = 1.8 × C + 32, so a step from C to C + 10 moves F by 1.8 × 10 = 18.
:::

@@problem 3 2651 delayed "Calculate Delayed Arrival Time" "A clock that wraps: the remainder keeps the hour between 0 and 23." stands=ax:add,ax:divide,ax:call

::: guess title="Guess first"
A parcel is due at hour 15 on a clock numbered 0 to 23, and it comes 100 hours late. At what hour does it arrive? Write the hour: <span class="blank">&nbsp;</span>
:::

**The task.** A parcel is due at some hour of the day, and it comes some hours late. At what hour of the day does it arrive? The clock has 24 hours, numbered 0 to 23. Midnight is 0, and after 23 the day starts again. A parcel due at 15 that is 5 hours late arrives at 20. A parcel due at 15 that is 13 hours late arrives at 4, early next morning. Both numbers lie between 1 and 23.

**Think first.** A 24-hour clock is a *ring*, not a line. Moving the hand on by d hours means walking d places clockwise round the ring. When the walk passes 23 it comes back to 0 and carries on.

@@fig hours 15 13 | Start at hour 15 and walk 13 places clockwise. The walk passes 0, so the count starts again, and the arc stops at hour 4.

Count it as plain adding first: 15 + 13 = 28. There is no hour 28. But a whole lap of the ring is 24 hours and brings you back to the very same place, so a lap tells you nothing about the hour. Take it off: 28 − 24 = 4. If the sum were big enough to hold two or three laps you would take off two or three laps. Taking off *all the whole laps* is exactly what the remainder does (Axiom 7).

In symbols: a + d = 24 × q + r, with 0 ≤ r < 24. The answer is r, and q counts the whole laps. For example 15 + 13 = 28 = 24 × 1 + 4, so q = 1 and the answer is 4.

**The code.** One line does the work: add, then keep the remainder. The rest of the program prints a table, so that you can watch the laps being dropped.

```java ex=pr03a
static int findDelayedArrivalTime(int arrivalTime, int delayedTime) {
    return (arrivalTime + delayedTime) % 24;     // add, then drop whole laps (Axiom 7)
}

static void row(int arrival, int late) {
    int sum = arrival + late;
    int hour = findDelayedArrivalTime(arrival, late);
    System.out.println(String.format("%7d  %4d  %3d  %4d  %4d",
            arrival, late, sum, sum / 24, hour));        // sum / 24 counts the laps
}

public static void main(String[] args) {
    System.out.println("arrival  late  sum  laps  hour");
    row(15, 5);
    row(15, 13);
    row(23, 1);
    row(23, 23);
    row(1, 23);
    row(15, 100);                                // beyond the limits: still right
}
```
```python ex=pr03a
def find_delayed_arrival_time(arrival_time, delayed_time):
    return (arrival_time + delayed_time) % 24    # add, then drop whole laps (Axiom 7)

def row(arrival, late):
    total = arrival + late
    hour = find_delayed_arrival_time(arrival, late)
    print(f"{arrival:7d}  {late:4d}  {total:3d}  {total // 24:4d}  {hour:4d}")

print("arrival  late  sum  laps  hour")
row(15, 5)
row(15, 13)
row(23, 1)
row(23, 23)
row(1, 23)
row(15, 100)                                     # beyond the limits: still right
```

**Watch it run.** Read the table along each row. In the first row the sum 20 is below 24, so there are no laps and the hour is the sum itself. In the second row 28 holds one lap, and 4 is left. In the third row, 23 + 1 = 24 is exactly one lap, and the clock shows 0: midnight. The last row has a delay of 100 hours, which is four laps and four hours: 15 + 100 = 115 = 24 × 4 + 19. The same one line handles it, with no extra rule.

::: logic
**Why the remainder is the right tool.** Each lap is 24 hours and puts the clock back where it was. So the laps carry no information about the hour, and removing every whole lap leaves exactly the part that matters. Because laps vanish, you may also remove them *before* adding and the hour is the same. In symbols: (a + d) mod 24 = ((a mod 24) + (d mod 24)) mod 24. Check with a = 15 and d = 100: 115 mod 24 = 19, and (15 + 4) mod 24 = 19. This is the reason programs can take the remainder at every step to keep their numbers small.
:::

**What it costs.** One addition and one remainder, whatever the numbers are.

In symbols: T(n) = 2, a constant (Axiom 27).

::: breaks
**Waiting for 24 is one step too late.** A reader who thinks "if the sum is over 24, take 24 off" writes `sum > 24`. But a sum of exactly 24 is a whole lap, and the clock must show 0, not 24. The slip is hard to see, because it is wrong only on the inputs where the two numbers add up to exactly 24:
:::

```java ex=pr03b
static int byIf(int a, int d) {
    int sum = a + d;
    if (sum > 24) {                              // slip: sum == 24 must wrap as well
        sum = sum - 24;
    }
    return sum;
}

public static void main(String[] args) {
    int wrong = 0;
    for (int a = 1; a <= 23; a++) {
        for (int d = 1; d <= 23; d++) {
            if (byIf(a, d) != (a + d) % 24) {
                wrong++;
            }
        }
    }
    System.out.print("byIf(23, 1) = " + byIf(23, 1));
    System.out.println(", but the clock shows " + (23 + 1) % 24);
    System.out.println("wrong for " + wrong + " of " + 23 * 23 + " pairs");
}
```
```python ex=pr03b
def by_if(a, d):
    total = a + d
    if total > 24:                               # slip: total == 24 must wrap as well
        total = total - 24
    return total

wrong = 0
for a in range(1, 24):
    for d in range(1, 24):
        if by_if(a, d) != (a + d) % 24:
            wrong += 1
print("byIf(23, 1) =", by_if(23, 1), end="")
print(", but the clock shows", (23 + 1) % 24)
print("wrong for", wrong, "of", 23 * 23, "pairs")
```

The remainder has no such edge to get wrong, and it needs no guess about how many laps there can be. That is why it is the better tool here.

::: fact
**Going backwards.** The problem never takes hours away. But suppose the parcel came 5 hours *early* and was due at 3. The hour should be 22 (yesterday's evening). Java's `%` keeps the sign of the left-hand number, so the answer comes out below zero. Python's `%` always lands between 0 and 23. Axiom 7 showed the same split. In Java, `Math.floorMod` or an "add 24, then `%` again" step repairs it.
:::

```java ex=pr03c
int hour = 3;
int early = -5;                                   // the parcel came five hours EARLY
System.out.println((hour + early) % 24);          // Java: -2, the sign stays
System.out.println(Math.floorMod(hour + early, 24));        // rounds down: 22
System.out.println(((hour + early) % 24 + 24) % 24);        // add 24, then % again: 22
```
```python ex=pr03c diff
hour = 3
early = -5                                        # the parcel came five hours EARLY
print((hour + early) % 24)                        # Python: never below 0, so 22
print(((hour + early) % 24 + 24) % 24)            # the add-24 trick works here too
```

::: later
**Layer 1, block "Even or odd",** is this same clock with only 2 hours: the remainder after dividing by 2 is 0 or 1. Block "Divisibility" asks whether a number leaves remainder 0. Both blocks are this problem with a different size of clock.
:::

::: try
Make the function work for an ordinary 12-hour clock, with hours numbered 1 to 12, where 12 stands in the place of 0. Hint: first turn the hour into a 0-based number (take 1 off), do the remainder, then turn it back (add 1).
:::

```java ex=pr03z hidden
static int findDelayedArrivalTime(int a, int d) {
    return (a + d) % 24;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = 0; a <= 23; a++) {
        for (int d = 0; d <= 500; d++) {
            int h = a;                               // slow clock: one hour at a time
            for (int i = 0; i < d; i++) {
                h = h + 1;
                if (h == 24) {
                    h = 0;
                }
            }
            ok = ok && h == findDelayedArrivalTime(a, d);
        }
        for (int e = 1; e <= 100; e++) {             // going back, one hour at a time
            int h = a;
            for (int i = 0; i < e; i++) {
                h = h - 1;
                if (h < 0) {
                    h = 23;
                }
            }
            ok = ok && h == Math.floorMod(a - e, 24) && h == ((a - e) % 24 + 24) % 24;
        }
    }
    ok = ok && findDelayedArrivalTime(15, 5) == 20 && findDelayedArrivalTime(15, 13) == 4;
    ok = ok && findDelayedArrivalTime(23, 1) == 0 && findDelayedArrivalTime(15, 100) == 19;
    ok = ok && (3 - 5) % 24 == -2;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr03z hidden
def find_delayed_arrival_time(a, d):
    return (a + d) % 24

ok = True
for a in range(0, 24):
    for d in range(0, 501):
        h = a                                        # slow clock: one hour at a time
        for i in range(d):
            h = h + 1
            if h == 24:
                h = 0
        ok = ok and h == find_delayed_arrival_time(a, d)
    for e in range(1, 101):                          # going back, one hour at a time
        h = a
        for i in range(e):
            h = h - 1
            if h < 0:
                h = 23
        ok = ok and h == (a - e) % 24 and h == ((a - e) % 24 + 24) % 24
ok = ok and find_delayed_arrival_time(15, 5) == 20 and find_delayed_arrival_time(15, 13) == 4
ok = ok and find_delayed_arrival_time(23, 1) == 0 and find_delayed_arrival_time(15, 100) == 19
ok = ok and (3 - 5) % 24 == 22
print("OK" if ok else "FAILED")
```

::: answer
**19.** A day has 24 hours, and 100 hours is 4 whole days and 4 more hours. The whole days bring the clock back to the same hour, so only the 4 left over count: 15 + 4 = 19. The program on this card prints a row for this very case: the sum 115, which is 4 laps of the clock, and the hour 19.

In symbols: (15 + 100) mod 24 = 115 mod 24 = 19, because 115 = 4 × 24 + 19.
:::

@@problem 4 3516 closest "Find Closest Person" "Compare two distances, not two positions." stands=ax:subtract,ax:compare,ax:branch,ax:call

::: guess title="Spot the slip"
To decide who is closer to z, a programmer compares the plain differences x − z and y − z and picks the smaller one. The absolute value is forgotten. Tried on all 1,000 inputs with x, y and z from 1 to 10, how often does this give the wrong answer?<br>
(a) never<br>
(b) about 1 time in 20<br>
(c) nearly half the time<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** Two people stand on a straight road, at whole-number positions x and y. A parcel lies at position z. Both set off towards it at the same speed. Who gets there first? Answer 1 if the person at x does, 2 if the person at y does, and 0 if they arrive together. For x = 8, y = 1 and z = 5 the answer is 1: person 1 has 3 steps to walk and person 2 has 4. All three positions lie between 1 and 100.

**Think first.** The same speed means the person with the *shorter walk* arrives first. So the real question is "who has the shorter distance to z?". Distance along a line is the difference of two positions with the sign thrown away: the absolute value (Axiom 2). Work out both distances, then compare them (Axiom 13).

@@fig meet 8 1 5 | Person 1 stands at 8 and person 2 at 1. The goal is at 5. The bars show the two walks. The shorter bar wins.

In symbols: d<sub>1</sub> = |x − z| and d<sub>2</sub> = |y − z|. The answer is 1 if d<sub>1</sub> < d<sub>2</sub>, it is 2 if d<sub>2</sub> < d<sub>1</sub>, and it is 0 if d<sub>1</sub> = d<sub>2</sub>. With x = 8, y = 1, z = 5 this reads d<sub>1</sub> = |8 − 5| = 3 and d<sub>2</sub> = |1 − 5| = 4, and 3 < 4 gives 1.

**The code.** Two distances, then a plain if-and-else chain that has three outcomes (Axiom 15).

```java ex=pr04a
static int findClosest(int x, int y, int z) {
    int first = Math.abs(x - z);                 // how far person 1 must walk
    int second = Math.abs(y - z);                // how far person 2 must walk
    if (first < second) {
        return 1;
    }
    if (second < first) {
        return 2;
    }
    return 0;                                    // equal walks: they arrive together
}

static void show(int x, int y, int z) {
    System.out.print("x=" + x + " y=" + y + " z=" + z);
    System.out.println(" -> " + findClosest(x, y, z));
}

public static void main(String[] args) {
    show(8, 1, 5);
    show(1, 8, 5);
    show(4, 6, 5);
    show(5, 9, 5);
    show(3, 3, 7);
}
```
```python ex=pr04a
def find_closest(x, y, z):
    first = abs(x - z)                           # how far person 1 must walk
    second = abs(y - z)                          # how far person 2 must walk
    if first < second:
        return 1
    if second < first:
        return 2
    return 0                                     # equal walks: they arrive together

def show(x, y, z):
    print("x=" + str(x), "y=" + str(y), "z=" + str(z), "->", find_closest(x, y, z))

show(8, 1, 5)
show(1, 8, 5)
show(4, 6, 5)
show(5, 9, 5)
show(3, 3, 7)
```

**Watch it run.** The first call is the picture above: 3 against 4, so person 1. The second call is the mirror image, so person 2. In the third call the two stand on opposite sides of the goal at equal distance (4 and 6 are both 1 step from 5), so the answer is 0. In the fourth call person 1 stands on the goal already: his distance is 0, and 0 is below any distance person 2 has. In the last call both stand on the same spot, so they cannot differ.

::: logic
**Why distances, and not positions.** Positions only say *where* someone is. The walk depends on how far the goal is, and the goal can lie on either side. A person at 8 and a person at 2 are both 3 steps away from a goal at 5, although one number is above the goal and the other below. Taking the absolute value makes "3 steps to the right" and "3 steps to the left" the same size, and a size is what you compare.
:::

**A shorter way, with a table.** The three outcomes of a comparison line up with the three answers: `Integer.compare(first, second)` is −1, 0 or +1 (Axiom 13), and the answers are 1, 0 and 2 in that order. A row of three numbered boxes (Axiom 23) can hold the answers, and the sign of the comparison, plus 1, is the number of the box to read:

```java ex=pr04b
static int findClosest(int x, int y, int z) {
    int[] answerFor = {1, 0, 2};                 // box 0: -1, box 1: 0, box 2: +1
    return answerFor[Integer.compare(Math.abs(x - z), Math.abs(y - z)) + 1];
}

public static void main(String[] args) {
    System.out.println(findClosest(8, 1, 5));
    System.out.println(findClosest(1, 8, 5));
    System.out.println(findClosest(4, 6, 5));
}
```
```python ex=pr04b
def find_closest(x, y, z):
    answer_for = [1, 0, 2]                       # box 0: -1, box 1: 0, box 2: +1
    first, second = abs(x - z), abs(y - z)
    return answer_for[(first > second) - (first < second) + 1]

print(find_closest(8, 1, 5))
print(find_closest(1, 8, 5))
print(find_closest(4, 6, 5))
```

Both ways give the same answers. The table version is shorter, and the if-and-else chain is easier to read. When you are in doubt, pick the one that you can read out loud without stopping.

**What it costs.** Two subtractions, two absolute values and at most two comparisons, whatever the positions are: a constant number of steps (Axiom 27).

::: breaks
**Comparing signed differences.** It is tempting to skip `Math.abs` and compare `x - z` with `y - z` directly. That compares the *directions as well as the sizes*. For x = 8, y = 1, z = 5 the signed differences are +3 and −4, and +3 is bigger than −4, so the slip says person 2 arrives first. Over all inputs from 1 to 10, the slip is wrong about half the time, which is no better than tossing a coin:
:::

```java ex=pr04c
static int pick(int first, int second) {         // the three-way answer for two numbers
    if (first < second) {
        return 1;
    }
    if (second < first) {
        return 2;
    }
    return 0;
}

static int slip(int x, int y, int z) {
    return pick(x - z, y - z);                   // slip: no Math.abs
}

static int findClosest(int x, int y, int z) {
    return pick(Math.abs(x - z), Math.abs(y - z));
}

public static void main(String[] args) {
    System.out.print("slip(8, 1, 5) = " + slip(8, 1, 5));
    System.out.println(", but the right answer is " + findClosest(8, 1, 5));
    int wrong = 0;
    for (int x = 1; x <= 10; x++) {
        for (int y = 1; y <= 10; y++) {
            for (int z = 1; z <= 10; z++) {
                if (slip(x, y, z) != findClosest(x, y, z)) {
                    wrong++;
                }
            }
        }
    }
    System.out.println("wrong for " + wrong + " of 1000 inputs");
}
```
```python ex=pr04c
def pick(first, second):                         # the three-way answer for two numbers
    if first < second:
        return 1
    if second < first:
        return 2
    return 0

def slip(x, y, z):
    return pick(x - z, y - z)                    # slip: signed differences, no abs

def find_closest(x, y, z):
    return pick(abs(x - z), abs(y - z))

print("slip(8, 1, 5) =", slip(8, 1, 5), end="")
print(", but the right answer is", find_closest(8, 1, 5))
wrong = 0
for x in range(1, 11):
    for y in range(1, 11):
        for z in range(1, 11):
            if slip(x, y, z) != find_closest(x, y, z):
                wrong += 1
print("wrong for", wrong, "of 1000 inputs")
```

::: later
**Distance as an absolute value** comes back when a program has to say how far a guess is from the truth (Problem 20, *Sqrt(x)*, in the next edition), and in every "closest" question: closest pair, closest value in a sorted list, nearest neighbour. The three-way comparison with its table of answers comes back as the sort order in Axiom 14's comparator.
:::

::: try
Three people instead of two: who arrives first, or is there a tie for first place? Which lines of `findClosest` change, and which stay? (Hint: find the smallest of three distances with `Math.min` and count how many people have it.)
:::

```java ex=pr04z hidden
static int findClosest(int x, int y, int z) {
    int first = Math.abs(x - z);
    int second = Math.abs(y - z);
    if (first < second) {
        return 1;
    }
    if (second < first) {
        return 2;
    }
    return 0;
}

static int table(int x, int y, int z) {
    int[] answerFor = {1, 0, 2};
    return answerFor[Integer.compare(Math.abs(x - z), Math.abs(y - z)) + 1];
}

static int walk(int x, int y, int z) {           // slow reference: both take one step a second
    int p = x;
    int q = y;
    while (true) {
        boolean a = p == z;
        boolean b = q == z;
        if (a && b) {
            return 0;
        }
        if (a) {
            return 1;
        }
        if (b) {
            return 2;
        }
        p += Integer.compare(z, p);
        q += Integer.compare(z, q);
    }
}

public static void main(String[] args) {
    boolean ok = true;
    for (int x = 1; x <= 40; x++) {
        for (int y = 1; y <= 40; y++) {
            for (int z = 1; z <= 40; z++) {
                ok = ok && findClosest(x, y, z) == walk(x, y, z) && table(x, y, z) == walk(x, y, z);
            }
        }
    }
    ok = ok && findClosest(8, 1, 5) == 1 && findClosest(1, 8, 5) == 2 && findClosest(4, 6, 5) == 0;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr04z hidden
def find_closest(x, y, z):
    first, second = abs(x - z), abs(y - z)
    if first < second:
        return 1
    if second < first:
        return 2
    return 0

def table(x, y, z):
    answer_for = [1, 0, 2]
    first, second = abs(x - z), abs(y - z)
    return answer_for[(first > second) - (first < second) + 1]

def walk(x, y, z):                                   # slow reference: both take one step a second
    p, q = x, y
    while True:
        a, b = p == z, q == z
        if a and b:
            return 0
        if a:
            return 1
        if b:
            return 2
        p += (z > p) - (z < p)
        q += (z > q) - (z < q)

ok = True
for x in range(1, 41):
    for y in range(1, 41):
        for z in range(1, 41):
            ok = ok and find_closest(x, y, z) == walk(x, y, z) and table(x, y, z) == walk(x, y, z)
ok = ok and find_closest(8, 1, 5) == 1 and find_closest(1, 8, 5) == 2 and find_closest(4, 6, 5) == 0
print("OK" if ok else "FAILED")
```

::: answer
**(c), nearly half the time.** A negative difference always looks "smaller" than a positive one, even when its distance is bigger. For x = 8, y = 1 and z = 5, the differences are 3 and −4, so the slip picks the second person, although the first has the shorter walk, 3 steps against 4. The program on this card prints `slip(8, 1, 5) = 2, but the right answer is 1` and then `wrong for 470 of 1000 inputs`.

In symbols: x − z = 3 and y − z = −4, but |x − z| = 3 is below |y − z| = 4. A distance needs the absolute value.
:::

@@problem 5 3024 triangle "Type of Triangle" "Can the sticks close up? Then, how many sides are equal?" stands=ax:compare,ax:transitive,ax:branch,ax:boolean

::: guess title="Which question first?"
Building a triangle from three sticks needs two answers: can the sticks close up at all, and how many sides are equal? A programmer asks only the second question and forgets the first. What does the program answer for the sticks 1, 1, 9?<br>
(a) none, because they cannot close up<br>
(b) isosceles<br>
(c) scalene<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** Three whole numbers give the lengths of three sticks, each between 1 and 100. Say what can be built from them. If the sticks cannot close up into a triangle at all, the answer is the word `none`. Otherwise it is `equilateral` when all three sticks are equally long, `isosceles` when exactly two are, and `scalene` when all three differ. The sticks 4, 4, 4 make an equilateral triangle. The sticks 4, 4, 7 make an isosceles one, and 3, 4, 5 a scalene one. The sticks 2, 3, 9 make none.

**Think first.** There are two questions, and the *order* in which they are asked matters. First: can these sticks close up at all? Only if the answer is yes does the second question make sense: how many of the sides are equal? The sticks 1, 1, 9 have two equal sides, but they cannot form a triangle. So they must be rejected before anybody looks at equal sides.

*The first question.* Lay the longest stick flat. Hinge the other two at its ends, and swing them up. Their free ends meet only if the two together are longer than the one on the ground.

@@fig sticks 4 4 7 | Sticks 4, 4 and 7. Four and four make 8, which is more than 7, so the ends meet.

@@fig sticks 2 3 9 | Sticks 2, 3 and 9. Two and three make 5, which is not more than 9, so the ends cannot meet.

This is the old saying that the straight way is the shortest way. The long stick goes straight from one corner to the other. The two short sticks go the long way round, by the third corner. The long way round must be *strictly* longer. If it were exactly as long, the third corner would lie on the line itself, and the sticks would lie flat on each other: no triangle.

In symbols: the sticks a, b and c close up into a triangle exactly when a + b > c and a + c > b and b + c > a.

*The second question.* Count the equal sides. If all three are equal, it is equilateral. If two are equal it is isosceles. If none are, it is scalene. Written as a list of questions to ask in order, where the first yes wins:

| Ask in this order | If yes, the answer is |
|---|---|
| the sticks cannot close up | none |
| are all three sides equal? | equilateral |
| are at least two sides equal? | isosceles |
| none of the above | scalene |

The third row says "at least two", though the answer means "exactly two". That is allowed, because the row above has already caught "all three". Each question may lean on the ones before it having said no.

**The code.** Three questions about sums, then two about equal sides.

```java ex=pr05a
import java.util.Arrays;

static String triangleType(int[] nums) {
    int a = nums[0];
    int b = nums[1];
    int c = nums[2];
    boolean closes = a + b > c && a + c > b && b + c > a;
    if (!closes) {
        return "none";
    }
    if (a == b && b == c) {                      // two tests are enough (Axiom 14)
        return "equilateral";
    }
    if (a == b || b == c || a == c) {            // all three pairs must be tried
        return "isosceles";
    }
    return "scalene";
}

static void show(int[] nums) {
    System.out.println(Arrays.toString(nums) + " -> " + triangleType(nums));
}

public static void main(String[] args) {
    show(new int[] {4, 4, 4});
    show(new int[] {4, 4, 7});
    show(new int[] {3, 4, 5});
    show(new int[] {2, 3, 9});
    show(new int[] {1, 1, 9});
    show(new int[] {3, 4, 7});
}
```
```python ex=pr05a
def triangle_type(nums):
    a, b, c = nums
    closes = a + b > c and a + c > b and b + c > a
    if not closes:
        return "none"
    if a == b and b == c:                        # two tests are enough (Axiom 14)
        return "equilateral"
    if a == b or b == c or a == c:               # all three pairs must be tried
        return "isosceles"
    return "scalene"

def show(nums):
    print(nums, "->", triangle_type(nums))

show([4, 4, 4])
show([4, 4, 7])
show([3, 4, 5])
show([2, 3, 9])
show([1, 1, 9])
show([3, 4, 7])
```

::: newpy
`a, b, c = nums` copies the three numbers of the list `nums` into three boxes at once. Java reads each box with `nums[0]`, `nums[1]` and `nums[2]` (Axiom 23).
:::

**Watch it run.** The first three lines are the three kinds of triangle. The fourth line is the picture above, which cannot close. The fifth line is the trap: two equal sides, and yet `none`, because the closing question came first. The last line is the flat case, 3 + 4 = 7: exactly equal, so not *strictly* more, so no triangle.

::: logic
**Why three questions are enough without finding the longest stick.** Only the longest stick can be too long, so the test really is "is the longest stick shorter than the other two together?". We do not know which one is the longest, so the code asks the question for all three sticks. For a stick that is *not* the longest the question is always answered yes. Say c is the longest (c ≥ b, c ≥ a). Then a + c is more than c, because a is at least 1, and c is at least b, so a + c is more than b (Axiom 14, chained). The same goes for b + c and a. So the two questions about the short sticks never fail, and only a + b > c is a real test. Asking all three gives the same verdict without sorting.
:::

::: breaks
**Two slips, each with a real output.** The first slip writes `>=` where the code says `>`: it lets the flat sticks through. The second slip asks about equal sides *first*, so that 1, 1, 9 is called isosceles before anyone has checked whether it closes.
:::

```java ex=pr05b
static String equalSides(int a, int b, int c) {      // the second question on its own
    if (a == b && b == c) {
        return "equilateral";
    }
    if (a == b || b == c || a == c) {
        return "isosceles";
    }
    return "scalene";
}

static String flatSlip(int a, int b, int c) {        // slip 1: >= instead of >
    if (a + b >= c && a + c >= b && b + c >= a) {
        return equalSides(a, b, c);
    }
    return "none";
}

static String orderSlip(int a, int b, int c) {       // slip 2: equal sides asked first
    String kind = equalSides(a, b, c);
    if (kind.equals("scalene") && !(a + b > c && a + c > b && b + c > a)) {
        return "none";
    }
    return kind;
}

public static void main(String[] args) {
    System.out.print("flatSlip(3, 4, 7)  = " + flatSlip(3, 4, 7));
    System.out.println("   (should be none)");
    System.out.print("orderSlip(1, 1, 9) = " + orderSlip(1, 1, 9));
    System.out.println("   (should be none)");
}
```
```python ex=pr05b
def equal_sides(a, b, c):                            # the second question on its own
    if a == b and b == c:
        return "equilateral"
    if a == b or b == c or a == c:
        return "isosceles"
    return "scalene"

def flat_slip(a, b, c):                              # slip 1: >= instead of >
    if a + b >= c and a + c >= b and b + c >= a:
        return equal_sides(a, b, c)
    return "none"

def order_slip(a, b, c):                             # slip 2: equal sides asked first
    kind = equal_sides(a, b, c)
    if kind == "scalene" and not (a + b > c and a + c > b and b + c > a):
        return "none"
    return kind

print("flatSlip(3, 4, 7)  =", flat_slip(3, 4, 7), "  (should be none)")
print("orderSlip(1, 1, 9) =", order_slip(1, 1, 9), "  (should be none)")
```

**What it costs.** Three additions and three comparisons for the first question, and at most five comparisons for the second: a fixed number of steps, however long the sticks are (Axiom 27).

::: later
**The tests joined by AND and OR** are Axiom 16 at work. The ordered list of questions, where the first yes wins, is the shape of almost every classification program: grading, tax bands, shipping classes. Problem 7 (*Categorize Box*) uses the same shape with two yes-or-no questions at once.
:::

::: try
Sort the three numbers first (so that a ≤ b ≤ c), and replace the three sums by the single test `a + b > c`. Does it give the same answers for the six triples above? Then list every kind of triangle with sides up to 6 and count how many of each kind there are.
:::

```java ex=pr05z hidden
static String triangleType(int[] nums) {
    int a = nums[0];
    int b = nums[1];
    int c = nums[2];
    boolean closes = a + b > c && a + c > b && b + c > a;
    if (!closes) {
        return "none";
    }
    if (a == b && b == c) {
        return "equilateral";
    }
    if (a == b || b == c || a == c) {
        return "isosceles";
    }
    return "scalene";
}

static String reference(int a, int b, int c) {       // sort, then one test, then count the distinct sides
    int[] s = {a, b, c};
    java.util.Arrays.sort(s);
    if (s[0] + s[1] <= s[2]) {
        return "none";
    }
    java.util.Set<Integer> distinct = new java.util.HashSet<>();
    for (int v : s) {
        distinct.add(v);
    }
    return distinct.size() == 1 ? "equilateral" : distinct.size() == 2 ? "isosceles" : "scalene";
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = 1; a <= 40; a++) {
        for (int b = 1; b <= 40; b++) {
            for (int c = 1; c <= 40; c++) {
                ok = ok && triangleType(new int[] {a, b, c}).equals(reference(a, b, c));
            }
        }
    }
    ok = ok && triangleType(new int[] {3, 4, 7}).equals("none") && triangleType(new int[] {1, 1, 9}).equals("none");
    ok = ok && triangleType(new int[] {100, 100, 100}).equals("equilateral");
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr05z hidden
def triangle_type(nums):
    a, b, c = nums
    closes = a + b > c and a + c > b and b + c > a
    if not closes:
        return "none"
    if a == b and b == c:
        return "equilateral"
    if a == b or b == c or a == c:
        return "isosceles"
    return "scalene"

def reference(a, b, c):                              # sort, then one test, then count the distinct sides
    s = sorted([a, b, c])
    if s[0] + s[1] <= s[2]:
        return "none"
    return {1: "equilateral", 2: "isosceles", 3: "scalene"}[len(set(s))]

ok = True
for a in range(1, 41):
    for b in range(1, 41):
        for c in range(1, 41):
            ok = ok and triangle_type([a, b, c]) == reference(a, b, c)
ok = ok and triangle_type([3, 4, 7]) == "none" and triangle_type([1, 1, 9]) == "none"
ok = ok and triangle_type([100, 100, 100]) == "equilateral"
print("OK" if ok else "FAILED")
```

::: answer
**(b), isosceles.** Two of the sticks are equal, and without the closing test nothing stops the program from saying so. But 1 + 1 = 2 is less than 9, so the two short sticks can never reach each other round the long one: the right answer is `none`. The closing test has to come first. The program on this card has a slip of this kind, with the questions in the wrong order, and prints `isosceles` for 1, 1, 9 where `none` is right.

In symbols: sticks a, b and c close up only if a + b > c, a + c > b and b + c > a. Here 1 + 1 > 9 is false.
:::

@@problem 6 412 fizzbuzz "Fizz Buzz" "Two yes-or-no questions on every number: build the answer piece by piece." stands=ax:divide,ax:repeat,ax:branch,ax:boolean,ch:containers

::: guess title="Guess the output"
A program builds each answer piece by piece. Every yes-or-no question adds its own word when the answer is yes: Fizz for a multiple of 3, Buzz for a multiple of 5 and, newly, Bazz for a multiple of 7. If no question says yes, the number itself is written. What does the program write for 105, which is 3 × 5 × 7?<br>
(a) Bazz<br>
(b) FizzBuzzBazz<br>
(c) 105<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** Write a list with one entry for each whole number from 1 up to n. The entry is the word `FizzBuzz` when the number is a multiple of both 3 and 5, the word `Fizz` when it is a multiple of 3 only, the word `Buzz` when it is a multiple of 5 only, and otherwise the number itself, written as text. For n = 5 the list reads 1, 2, Fizz, 4, Buzz. For n = 15 it ends with FizzBuzz. The number n is at most 10,000.

**Think first.** Every number is asked two questions that do not depend on each other: "is it a multiple of 3?" and "is it a multiple of 5?" Two yes-or-no questions have 2 × 2 = 4 possible answers, and each of the four has its own entry.

@@fig venn2 | The numbers from 1 to 15 sorted by the two questions. Numbers outside both circles (1, 2, 4, 7, 8, 11, 13, 14) are written as themselves.

A number is a multiple of 3 when dividing it by 3 leaves remainder 0 (Axiom 7), and the same goes for 5.

In symbols: i is a multiple of 3 exactly when i mod 3 = 0, and a multiple of 5 exactly when i mod 5 = 0. Both together mean i mod 15 = 0, because 3 and 5 share no factor.

There are two ways to turn this into a plan.

*Plan A: name all four cases.* Ask "both?" first, then "3?", then "5?", and otherwise write the number. The order matters. A multiple of 15 is also a multiple of 3, so if the plain "3?" question came first it would grab the 15 and call it Fizz.

*Plan B: build the word.* Start with an empty word. If the number is a multiple of 3, add `Fizz` to the word. If it is a multiple of 5, add `Buzz` to it. If the word is still empty, use the number. There is no "both" case. A multiple of 15 gets both words added, one after the other, and `FizzBuzz` comes out by itself.

**The code, plan A.** Read it from the top: one loop over the numbers (Axiom 20), and in each round one chain of questions (Axiom 15).

::: newjava
`List<String> answer = new ArrayList<>();` makes an empty list of texts (Interlude A). `answer.add(x)` puts `x` at the end. `String.valueOf(i)` turns the number `i` into text. `String.join(" ", list)` glues a list of texts into one text with a space between them. The two `import` lines at the top bring `ArrayList` and `List` in. Python writes the same moves as `[]`, `append(x)`, `str(i)` and `" ".join(list)`.
:::

```java ex=pr06a
import java.util.ArrayList;
import java.util.List;

static List<String> fizzBuzz(int n) {
    List<String> answer = new ArrayList<>();
    for (int i = 1; i <= n; i++) {               // the numbers 1 to n, in order
        if (i % 3 == 0 && i % 5 == 0) {          // both say yes: ask this first
            answer.add("FizzBuzz");
        } else if (i % 3 == 0) {
            answer.add("Fizz");
        } else if (i % 5 == 0) {
            answer.add("Buzz");
        } else {
            answer.add(String.valueOf(i));       // the number itself, as text
        }
    }
    return answer;
}

public static void main(String[] args) {
    System.out.println(String.join(" ", fizzBuzz(5)));
    System.out.println(String.join(" ", fizzBuzz(15)));
}
```
```python ex=pr06a
def fizz_buzz(n):
    answer = []
    for i in range(1, n + 1):                    # the numbers 1 to n, in order
        if i % 3 == 0 and i % 5 == 0:            # both say yes: ask this first
            answer.append("FizzBuzz")
        elif i % 3 == 0:
            answer.append("Fizz")
        elif i % 5 == 0:
            answer.append("Buzz")
        else:
            answer.append(str(i))                # the number itself, as text
    return answer

print(" ".join(fizz_buzz(5)))
print(" ".join(fizz_buzz(15)))
```

**Watch it run.** The first line is n = 5: the Buzz arrives at 5. The second line is n = 15. Walk along it and check each word against the circles: 3, 6, 9 and 12 say Fizz, 5 and 10 say Buzz, and 15, the only number from 1 to 15 in both circles, says FizzBuzz.

**The code, plan B.** The function `say` finds the word for one *single* number, and `fizzBuzz` would call it for each number from 1 to n.

```java ex=pr06b
static String say(int i) {                       // the word for one number
    String word = "";
    if (i % 3 == 0) {
        word = word + "Fizz";                    // question 1: a multiple of 3?
    }
    if (i % 5 == 0) {
        word = word + "Buzz";                    // question 2: a multiple of 5?
    }
    if (word.equals("")) {                       // neither said yes
        word = String.valueOf(i);
    }
    return word;
}

public static void main(String[] args) {
    int[] spots = {9, 10, 11, 15};
    for (int i : spots) {
        System.out.println(i + " -> " + say(i));
    }
}
```
```python ex=pr06b
def say(i):                                      # the word for one number
    word = ""
    if i % 3 == 0:
        word = word + "Fizz"                     # question 1: a multiple of 3?
    if i % 5 == 0:
        word = word + "Buzz"                     # question 2: a multiple of 5?
    if word == "":                               # neither said yes
        word = str(i)
    return word

for i in [9, 10, 11, 15]:
    print(i, "->", say(i))
```

(In Java, `word.equals("")` asks whether the *content* of two texts is the same. Interlude B explained why `==` is the wrong tool for that.)

**Why plan B is the better mental model.** Now somebody adds a third rule: multiples of 7 say `Bazz`. Count what each plan must do. Plan A has to name every combination of three yes-or-no answers: 2 × 2 × 2 = 8 branches, such as "3 and 7 but not 5", and so on. Plan B has to ask one more question and add one more word: a single new `if`.

```java ex=pr06c
static String say(int i) {
    String word = "";
    if (i % 3 == 0) {
        word = word + "Fizz";
    }
    if (i % 5 == 0) {
        word = word + "Buzz";
    }
    if (i % 7 == 0) {
        word = word + "Bazz";                    // the one new line: a third question
    }
    if (word.equals("")) {
        word = String.valueOf(i);
    }
    return word;
}

public static void main(String[] args) {
    int[] spots = {7, 14, 15, 21, 35, 105, 106};
    for (int i : spots) {
        System.out.println(i + " -> " + say(i));
    }
}
```
```python ex=pr06c
def say(i):
    word = ""
    if i % 3 == 0:
        word = word + "Fizz"
    if i % 5 == 0:
        word = word + "Buzz"
    if i % 7 == 0:
        word = word + "Bazz"                     # the one new line: a third question
    if word == "":
        word = str(i)
    return word

for i in [7, 14, 15, 21, 35, 105, 106]:
    print(i, "->", say(i))
```

::: logic
**When the questions do not depend on each other, add to the answer instead of naming every case.** Each yes-or-no question doubles the number of combinations: 2 questions give 2<sup>2</sup> = 4 cases, 3 give 2<sup>3</sup> = 8, and 10 give 2<sup>10</sup> = 1,024. A plan that names every case grows with that doubling. A plan that asks each question once and adds a piece to the answer grows by one line per question. In symbols: cases = 2<sup>k</sup> for k independent questions, lines in plan B = k. This holds in every language.
:::

**What it costs.** Each round does at most two remainders and a few comparisons, and there are n rounds, so the work is a fixed number of steps times n. Doubling n doubles the work: this is the doubling test of Axiom 27, with a ratio of 2.

In symbols: T(n) = c × n, where c is the small fixed number of steps per round.

::: breaks
**Asking about 3 before "both".** Put the plain "multiple of 3?" question first and the 15 never reaches the "both" question. The last entry of the list for n = 15 is `Fizz`, not `FizzBuzz`. A second, quieter slip: write `i < n` in the loop, and the loop stops one number early.
:::

```java ex=pr06d
import java.util.ArrayList;
import java.util.List;

static List<String> orderSlip(int n) {
    List<String> answer = new ArrayList<>();
    for (int i = 1; i <= n; i++) {
        if (i % 3 == 0) {                        // slip: asked before "both"
            answer.add("Fizz");
        } else if (i % 5 == 0) {
            answer.add("Buzz");
        } else if (i % 15 == 0) {                // never reached for 15
            answer.add("FizzBuzz");
        } else {
            answer.add(String.valueOf(i));
        }
    }
    return answer;
}

public static void main(String[] args) {
    System.out.println(String.join(" ", orderSlip(15)));
    List<String> shortList = new ArrayList<>();
    for (int i = 1; i < 5; i++) {                // slip: should be i <= 5
        shortList.add(String.valueOf(i));
    }
    System.out.println(String.join(" ", shortList) + "   <- wanted five items");
}
```
```python ex=pr06d
def order_slip(n):
    answer = []
    for i in range(1, n + 1):
        if i % 3 == 0:                           # slip: asked before "both"
            answer.append("Fizz")
        elif i % 5 == 0:
            answer.append("Buzz")
        elif i % 15 == 0:                        # never reached for 15
            answer.append("FizzBuzz")
        else:
            answer.append(str(i))
    return answer

print(" ".join(order_slip(15)))
short_list = []
for i in range(1, 5):                            # slip: should be range(1, 6)
    short_list.append(str(i))
print(" ".join(short_list) + "   <- wanted five items")
```

::: later
**Layer 1 block "Divisibility"** is the question "is this a multiple of that?", asked here twice per number. **Block "Accumulator"** is the pattern of the loop that collects its answers one by one. In this problem it collects a list of words. In Problems 11 and 13 it collects a count and a sum.
:::

::: try
Add a fourth rule to plan B, say multiples of 11 say `Zip`, and check that 33 says FizzZip. Then try to add the same rule to plan A and count the new branches you need.
:::

```java ex=pr06z hidden
import java.util.ArrayList;
import java.util.List;

static List<String> fizzBuzz(int n) {
    List<String> answer = new ArrayList<>();
    for (int i = 1; i <= n; i++) {
        if (i % 3 == 0 && i % 5 == 0) {
            answer.add("FizzBuzz");
        } else if (i % 3 == 0) {
            answer.add("Fizz");
        } else if (i % 5 == 0) {
            answer.add("Buzz");
        } else {
            answer.add(String.valueOf(i));
        }
    }
    return answer;
}

static String say(int i) {
    String word = "";
    if (i % 3 == 0) {
        word = word + "Fizz";
    }
    if (i % 5 == 0) {
        word = word + "Buzz";
    }
    if (word.equals("")) {
        word = String.valueOf(i);
    }
    return word;
}

static List<String> byCounters(int n) {          // reference with no remainder at all
    List<String> answer = new ArrayList<>();
    int c3 = 0;
    int c5 = 0;
    for (int i = 1; i <= n; i++) {
        c3++;
        c5++;
        String w = "";
        if (c3 == 3) {
            w = w + "Fizz";
            c3 = 0;
        }
        if (c5 == 5) {
            w = w + "Buzz";
            c5 = 0;
        }
        answer.add(w.equals("") ? String.valueOf(i) : w);
    }
    return answer;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 300; n++) {
        List<String> a = fizzBuzz(n);
        List<String> c = byCounters(n);
        ok = ok && a.size() == n && a.equals(c);
        for (int i = 1; i <= n; i++) {
            ok = ok && say(i).equals(a.get(i - 1));
        }
    }
    ok = ok && String.join(" ", fizzBuzz(15)).equals("1 2 Fizz 4 Buzz Fizz 7 8 Fizz Buzz 11 Fizz 13 14 FizzBuzz");
    ok = ok && fizzBuzz(10000).size() == 10000 && fizzBuzz(10000).get(9999).equals("Buzz");
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr06z hidden
def fizz_buzz(n):
    answer = []
    for i in range(1, n + 1):
        if i % 3 == 0 and i % 5 == 0:
            answer.append("FizzBuzz")
        elif i % 3 == 0:
            answer.append("Fizz")
        elif i % 5 == 0:
            answer.append("Buzz")
        else:
            answer.append(str(i))
    return answer

def say(i):
    word = ""
    if i % 3 == 0:
        word = word + "Fizz"
    if i % 5 == 0:
        word = word + "Buzz"
    if word == "":
        word = str(i)
    return word

def by_counters(n):                              # reference with no remainder at all
    answer = []
    c3 = c5 = 0
    for i in range(1, n + 1):
        c3 += 1
        c5 += 1
        w = ""
        if c3 == 3:
            w += "Fizz"
            c3 = 0
        if c5 == 5:
            w += "Buzz"
            c5 = 0
        answer.append(str(i) if w == "" else w)
    return answer

ok = True
for n in range(1, 301):
    a = fizz_buzz(n)
    c = by_counters(n)
    ok = ok and len(a) == n and a == c
    for i in range(1, n + 1):
        ok = ok and say(i) == a[i - 1]
ok = ok and " ".join(fizz_buzz(15)) == "1 2 Fizz 4 Buzz Fizz 7 8 Fizz Buzz 11 Fizz 13 14 FizzBuzz"
ok = ok and len(fizz_buzz(10000)) == 10000 and fizz_buzz(10000)[9999] == "Buzz"
print("OK" if ok else "FAILED")
```

::: answer
**(b), FizzBuzzBazz.** Each question is asked on its own and adds its word, so a number that is a multiple of all three gets all three words, in the order of the questions. Adding the third question took one new line. The program on this card prints `105 -> FizzBuzzBazz`, and also `15 -> FizzBuzz`, `21 -> FizzBazz` and `106 -> 106`.

In symbols: three yes-or-no questions have 2 × 2 × 2 = 8 possible answers, and the piece-by-piece program covers all eight with 3 tests, not 8.
:::

@@problem 7 2525 box "Categorize Box According to Criteria" "Two yes-or-no questions, four answers, and a product that outgrows its box." stands=ax:compare,ax:boolean,ax:branch,ax:fixedwidth,ax:multiply

::: guess title="True or false?"
In Java, the three sides of a box are `int` numbers, 2,000 each. The program works out `length * width * height` in an `int` and asks whether the volume is at least 1,000,000,000. True or false: the program says yes, the volume is big enough. Write T or F: <span class="blank">&nbsp;</span>
:::

**The task.** A box has a length, a width and a height, which are whole numbers up to 100,000, and a mass up to 1,000. The box is *bulky* if any one of its three sides is at least 10,000 long, or if its volume (length × width × height) is at least 1,000,000,000. The box is *heavy* if its mass is at least 100. Answer `Both`, `Bulky`, `Heavy` or `Neither`. A box of 200 × 300 × 400 with mass 150 is `Heavy`: its volume is 24,000,000 and no side reaches 10,000, so it is not bulky, but 150 is at least 100. A box of 2,000 × 2,000 × 2,000 with mass 50 is `Bulky`: its volume is 8,000,000,000.

**Think first.** Two independent yes-or-no questions, bulky and heavy, give four answers. A small table says which is which:

| | not heavy | heavy |
|---|---|---|
| **not bulky** | Neither | Heavy |
| **bulky** | Bulky | Both |

So the plan is: answer each question once and keep the two answers in two boxes (`bulky`, `heavy`), then read the table. This is the same idea as Fizz Buzz, plan B: do not name every combination while you are still working out the questions.

The heavy question is one comparison. The bulky question is a *combination*: "side one is big, or side two is big, or side three is big, or the volume is big" (Axiom 16, OR). The three sides can be tested in one go. If any side is at least 10,000, then the *biggest* side is at least 10,000, and the other way round.

In symbols: bulky when max(l, w, h) ≥ 10,000 or l × w × h ≥ 1,000,000,000. Heavy when m ≥ 100. The words "at least" mean ≥, so 10,000 itself is bulky and 100 itself is heavy.

**The code.** The size of the volume needs a thought before any code. The largest sides the limits allow are 100,000 each, and 100,000 × 100,000 × 100,000 = 10<sup>15</sup>. A Java `int` holds at most 2,147,483,647, about 2.1 × 10<sup>9</sup>. So the volume must live in a bigger box, a `long` (Axiom 10).

::: newjava
`(long) length * width * height` first turns `length` into a `long`, and then every multiplication that follows is done in `long`, because a `long` times an `int` is a `long`. The word in round brackets is a *cast*, which Axiom 11 introduced for `(int)`. The letter `L` after a number, as in `1000000000L`, says that the number is a `long` too. Python needs none of this: its whole numbers grow as big as they must.
:::

```java ex=pr07a
static String categorizeBox(int length, int width, int height, int mass) {
    long volume = (long) length * width * height;       // widen first, then multiply
    int longest = Math.max(length, Math.max(width, height));
    boolean bulky = longest >= 10000 || volume >= 1000000000L;
    boolean heavy = mass >= 100;
    if (bulky && heavy) {
        return "Both";
    }
    if (bulky) {
        return "Bulky";
    }
    if (heavy) {
        return "Heavy";
    }
    return "Neither";
}

static void show(int l, int w, int h, int m) {
    System.out.print(l + " x " + w + " x " + h + ", mass " + m);
    System.out.println(" -> " + categorizeBox(l, w, h, m));
}

public static void main(String[] args) {
    show(200, 300, 400, 150);
    show(2000, 2000, 2000, 50);
    show(10000, 1, 1, 100);
    show(9999, 100, 100, 99);
    show(1000, 1000, 1000, 10);
}
```
```python ex=pr07a
def categorize_box(length, width, height, mass):
    volume = length * width * height                    # Python numbers never run out
    longest = max(length, width, height)
    bulky = longest >= 10000 or volume >= 1000000000
    heavy = mass >= 100
    if bulky and heavy:
        return "Both"
    if bulky:
        return "Bulky"
    if heavy:
        return "Heavy"
    return "Neither"

def show(l, w, h, m):
    print(l, "x", w, "x", h, end="")
    print(", mass", m, "->", categorize_box(l, w, h, m))

show(200, 300, 400, 150)
show(2000, 2000, 2000, 50)
show(10000, 1, 1, 100)
show(9999, 100, 100, 99)
show(1000, 1000, 1000, 10)
```

**Watch it run.** The first box is heavy but not bulky. The second is bulky because of its volume only, since no side comes near 10,000. The third sits exactly on both borders: a side of 10,000 and a mass of 100. Both count, so the answer is `Both`. The fourth is just below every border (9,999 long, mass 99), and the answer is `Neither`. The fifth has a volume of exactly 1,000,000,000, which is "at least" that number, so it is bulky. The borders are where a `>` written instead of `>=` would go wrong.

**Where the width of the box matters.** Take the second box, 2,000 × 2,000 × 2,000, and multiply it three ways:

```java ex=pr07b
int length = 2000;
int width = 2000;
int height = 2000;
System.out.println(length * width * height);              // multiplied as int: it wraps
System.out.println((long) (length * width * height));     // widened too late
System.out.println((long) length * width * height);       // widened first: right
```
```python ex=pr07b diff
length = 2000
width = 2000
height = 2000
print(length * width * height)                            # Python never wraps
```

The true volume is 8,000,000,000, which does not fit in an `int`. The first Java line multiplies as `int` and wraps (Axiom 10). The second line does the same and only *then* widens the damaged result, which is too late. The third line widens before the first multiplication, and gets it right. Where the cast sits is the whole point.

::: breaks
**An `int` volume.** Write `int volume = l * w * h;` and the box of 2,000 × 2,000 × 2,000 gets a *negative* volume in Java. Negative is below 1,000,000,000, so the box is called not bulky, although it holds eight billion cubic units. Python has no such trouble.
:::

```java ex=pr07c
static boolean bulkySlip(int l, int w, int h) {
    int volume = l * w * h;                          // slip: the volume is an int
    return Math.max(l, Math.max(w, h)) >= 10000 || volume >= 1000000000;
}

public static void main(String[] args) {
    System.out.print("bulkySlip(2000, 2000, 2000) = " + bulkySlip(2000, 2000, 2000));
    System.out.println("   (should be true)");
}
```
```python ex=pr07c diff
def bulky_slip(l, w, h):
    volume = l * w * h                               # Python keeps the whole number
    return max(l, w, h) >= 10000 or volume >= 1000000000

print("bulkySlip(2000, 2000, 2000) =", bulky_slip(2000, 2000, 2000), end="")
print("   (should be true)")
```

::: fact
**The limits say which box is big enough.** The product of three numbers of 100,000 is 10<sup>15</sup>: far beyond an `int` (about 2.1 × 10<sup>9</sup>), far below the largest `long` (about 9.2 × 10<sup>18</sup>). The limits told us before any code that a `long` is needed and enough.
:::

**What it costs.** Two products and a few tests: a fixed number of steps (Axiom 27).

::: later
**Two questions give four answers** is a decision table. The overflow lesson returns in Problem 17 (*Reverse Integer*, next edition): spot an overflow *before* it happens.
:::

::: try
Add a fifth class, "Fragile", for a mass below 5. Which answers in the table split in two, and how many answers are there now?
:::

```java ex=pr07z hidden
static String categorizeBox(int length, int width, int height, int mass) {
    long volume = (long) length * width * height;
    int longest = Math.max(length, Math.max(width, height));
    boolean bulky = longest >= 10000 || volume >= 1000000000L;
    boolean heavy = mass >= 100;
    if (bulky && heavy) {
        return "Both";
    }
    if (bulky) {
        return "Bulky";
    }
    if (heavy) {
        return "Heavy";
    }
    return "Neither";
}

static String viaBig(long l, long w, long h, long m) {   // reference: three separate tests, all in long
    boolean bulky = l >= 10000 || w >= 10000 || h >= 10000 || l * w * h >= 1000000000L;
    boolean heavy = m >= 100;
    String[][] table = {{"Neither", "Heavy"}, {"Bulky", "Both"}};
    return table[bulky ? 1 : 0][heavy ? 1 : 0];
}

public static void main(String[] args) {
    boolean ok = true;
    int[] sizes = {1, 2, 99, 100, 999, 1000, 1001, 1500, 2000, 9999, 10000, 10001, 99999, 100000};
    int[] masses = {1, 99, 100, 101, 1000};
    for (int l : sizes) {
        for (int w : sizes) {
            for (int h : sizes) {
                for (int m : masses) {
                    ok = ok && categorizeBox(l, w, h, m).equals(viaBig(l, w, h, m));
                }
            }
        }
    }
    ok = ok && categorizeBox(2000, 2000, 2000, 50).equals("Bulky");
    ok = ok && categorizeBox(100000, 100000, 100000, 1000).equals("Both");
    ok = ok && 2000 * 2000 * 2000 == -589934592 && (long) 2000 * 2000 * 2000 == 8000000000L;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr07z hidden
def categorize_box(length, width, height, mass):
    volume = length * width * height
    longest = max(length, width, height)
    bulky = longest >= 10000 or volume >= 1000000000
    heavy = mass >= 100
    if bulky and heavy:
        return "Both"
    if bulky:
        return "Bulky"
    if heavy:
        return "Heavy"
    return "Neither"

def via_big(l, w, h, m):                         # reference: three separate tests
    bulky = l >= 10000 or w >= 10000 or h >= 10000 or l * w * h >= 1000000000
    heavy = m >= 100
    table = [["Neither", "Heavy"], ["Bulky", "Both"]]
    return table[1 if bulky else 0][1 if heavy else 0]

ok = True
sizes = [1, 2, 99, 100, 999, 1000, 1001, 1500, 2000, 9999, 10000, 10001, 99999, 100000]
masses = [1, 99, 100, 101, 1000]
for l in sizes:
    for w in sizes:
        for h in sizes:
            for m in masses:
                ok = ok and categorize_box(l, w, h, m) == via_big(l, w, h, m)
ok = ok and categorize_box(2000, 2000, 2000, 50) == "Bulky"
ok = ok and categorize_box(100000, 100000, 100000, 1000) == "Both"
ok = ok and 2000 * 2000 * 2000 == 8000000000
print("OK" if ok else "FAILED")
```

::: answer
**False.** The true volume is 8,000,000,000, but an `int` holds at most 2,147,483,647, so the product wraps round to a negative number (Axiom 10). The Java program on this card prints `-589934592` for it, and a negative number is not at least a billion, so the slip answers `false` where `true` is right. Python's whole numbers never wrap and give `True`. The card's fix widens the first number to a `long` before multiplying, and then Java prints 8000000000 as well.

In symbols: 2000 × 2000 × 2000 = 8,000,000,000, and 8,000,000,000 − 2 × 2<sup>32</sup> = 8,000,000,000 − 8,589,934,592 = −589,934,592.
:::

@@problem 8 3492 containers "Maximum Containers on a Ship" "How many whole ones fit, and the tighter of two limits wins." stands=ax:divide,ax:multiply,ax:compare,ax:call

::: guess title="Round up or down?"
The weight limit is 25 and every container weighs 10, so the weight allows 2.5 containers. Only whole containers can be loaded. Which way should 2.5 be rounded, and what happens if it is rounded the other way?<br>
(a) down to 2: safe. Up to 3 would weigh 30, over the limit<br>
(b) up to 3: safe. Down to 2 would waste space<br>
(c) either way, the ship stays within the limit<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** The deck of a ship is a square grid of n × n spaces, and each space holds one container. Every container has the same weight w. The ship may carry no more than `maxWeight` in all. How many containers can it load? With n = 3 (nine spaces), w = 4 and maxWeight = 20 the answer is 5: the weight allows 20 ÷ 4 = 5 containers, and there are nine spaces. With n = 2, w = 1 and maxWeight = 100 the answer is 4, because there are only four spaces. The numbers lie in these ranges: n up to 1,000, w up to 100, and maxWeight up to 1,000,000,000.

**Think first.** Two different things can stop the loading. The deck can run out of *space*, or the ship can run out of *weight*. Count how many containers each limit would allow on its own, and the ship takes the smaller of the two numbers, because loading has to stop at whichever limit it meets first.

@@fig slots 3 4 20 | A 3 × 3 deck, containers of weight 4, a weight limit of 20. Space allows nine containers and weight allows five. The ship takes five.

*Space.* The grid has n rows of n spaces, so n × n spaces (Axiom 4). *Weight.* How many containers of weight w fit under `maxWeight`? That is the question "how many times does w fit into `maxWeight`?", which is the *quotient* of the division with remainder (Axiom 7). The remainder is the weight that is left over, too little for one more whole container, and it must not be rounded up into one.

In symbols: answer = min(n × n, floor(maxWeight ÷ w)), where floor(x) means "drop the part after the point", which is what whole-number division does. With n = 3, w = 4 and maxWeight = 20: min(9, 20 ÷ 4) = min(9, 5) = 5.

**The code.** Two numbers, one `min`. In both languages the sign `/` between two whole numbers is exactly the division with remainder that we want: it keeps the whole number of times and drops the rest (Java always, Python through `//`).

```java ex=pr08a
static int maxContainers(int n, int w, int maxWeight) {
    int bySpace = n * n;                         // one container to a space
    int byWeight = maxWeight / w;                // whole containers the weight allows
    return Math.min(bySpace, byWeight);          // the tighter limit wins
}

static void row(int n, int w, int maxWeight) {
    int bySpace = n * n;
    int byWeight = maxWeight / w;
    String limit = "both";                       // which limit decided?
    if (bySpace < byWeight) {
        limit = "space";
    } else if (byWeight < bySpace) {
        limit = "weight";
    }
    System.out.println(String.format("%4d %3d %10d %8d %9d %7d  %s", n, w, maxWeight,
            bySpace, byWeight, maxContainers(n, w, maxWeight), limit));
}

public static void main(String[] args) {
    System.out.println("   n   w  maxWeight   spaces  byWeight  answer  limit");
    row(3, 4, 20);
    row(2, 1, 100);
    row(4, 5, 80);
    row(3, 10, 25);
    row(1000, 1, 1000000000);
}
```
```python ex=pr08a
def max_containers(n, w, max_weight):
    by_space = n * n                             # one container to a space
    by_weight = max_weight // w                  # whole containers the weight allows
    return min(by_space, by_weight)              # the tighter limit wins

def row(n, w, max_weight):
    by_space = n * n
    by_weight = max_weight // w
    limit = "both"                               # which limit decided?
    if by_space < by_weight:
        limit = "space"
    elif by_weight < by_space:
        limit = "weight"
    answer = max_containers(n, w, max_weight)
    print(f"{n:4d} {w:3d} {max_weight:10d} {by_space:8d}", end="")
    print(f" {by_weight:9d} {answer:7d}  {limit}")

print("   n   w  maxWeight   spaces  byWeight  answer  limit")
row(3, 4, 20)
row(2, 1, 100)
row(4, 5, 80)
row(3, 10, 25)
row(1000, 1, 1000000000)
```

**Watch it run.** The first row is the picture above: weight stops the loading at 5. The second row is the other way round: the weight would allow 100, and the 4 spaces stop it first. In the third row both limits happen to say 16. The fourth row is the one to study: 25 ÷ 10 is 2 with 5 left over, and the ship loads 2 containers, because a half-container does not exist. The last row is the biggest case the limits allow. The deck of a million spaces holds exactly a million containers, and nothing overflows, because 1,000 × 1,000 = 1,000,000 is far below the biggest `int`.

::: logic
**Floor, not ceiling: the question decides.** Two questions sound alike. "How many boxes *fit* under this weight?" rounds *down* (what fits is a whole number of boxes that actually fit). "How many boxes do I *need* for this much stuff?" rounds *up* (a part-filled box is still a box). Whenever you divide, ask which of the two questions you are answering. This holds in every language.
:::

::: breaks
**Rounding up by mistake.** The trick `(maxWeight + w - 1) / w` is a well-known way to divide and round *up*. Used here, it answers "how many containers are *needed* to account for all that weight?", and that is the wrong question. For n = 3, w = 10 and maxWeight = 25 it says 3 containers, which weigh 30, more than the 25 the ship may carry.
:::

```java ex=pr08b
static int roundUpSlip(int n, int w, int maxWeight) {
    int byWeight = (maxWeight + w - 1) / w;      // slip: this divides and rounds UP
    return Math.min(n * n, byWeight);
}

static int maxContainers(int n, int w, int maxWeight) {
    return Math.min(n * n, maxWeight / w);       // rounds down: whole ones that fit
}

public static void main(String[] args) {
    int up = roundUpSlip(3, 10, 25);
    int down = maxContainers(3, 10, 25);
    System.out.println("rounded up:   " + up + " containers, weight " + up * 10);
    System.out.println("rounded down: " + down + " containers, weight " + down * 10);
    System.out.println("the ship may carry at most 25");
}
```
```python ex=pr08b
def round_up_slip(n, w, max_weight):
    by_weight = (max_weight + w - 1) // w        # slip: this divides and rounds UP
    return min(n * n, by_weight)

def max_containers(n, w, max_weight):
    return min(n * n, max_weight // w)           # rounds down: whole ones that fit

up = round_up_slip(3, 10, 25)
down = max_containers(3, 10, 25)
print("rounded up:  ", up, "containers, weight", up * 10)
print("rounded down:", down, "containers, weight", down * 10)
print("the ship may carry at most 25")
```

**What it costs.** One multiplication, one division and one comparison: three steps, whatever the numbers (Axiom 27). The division is safe, because the problem promises w is at least 1. A weight of 0 would make `maxWeight / w` a division by zero (Axiom 7), and no limit of the ship could then ever stop the loading.

::: later
**Layer 1, block "How many fit and round up",** takes this idea apart into its two halves: "how many whole groups fit?" (round down, used here) and "how many groups are needed?" (round up, used when you must carry all the stuff). The one-line trick in the slip above is the block's second half.
:::

::: try
Change the task: containers now have different weights, listed in a row, and the ship takes them in the order given until the next one would not fit. What does the loop look like? (Hint: it is the Accumulator pattern of Layer 1, with a running total and an early stop.)
:::

```java ex=pr08z hidden
static int maxContainers(int n, int w, int maxWeight) {
    return Math.min(n * n, maxWeight / w);
}

static int load(int n, int w, int maxWeight) {          // slow reference: load one at a time
    int count = 0;
    int weight = 0;
    while (count < n * n && weight + w <= maxWeight) {
        count++;
        weight += w;
    }
    return count;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 8; n++) {
        for (int w = 1; w <= 12; w++) {
            for (int maxWeight = 1; maxWeight <= 150; maxWeight++) {
                ok = ok && maxContainers(n, w, maxWeight) == load(n, w, maxWeight);
            }
        }
    }
    ok = ok && maxContainers(3, 4, 20) == 5 && maxContainers(2, 1, 100) == 4;
    ok = ok && maxContainers(1000, 1, 1000000000) == 1000000;
    ok = ok && maxContainers(1000, 100, 1000000000) == 1000000;
    ok = ok && maxContainers(1000, 100, 99) == 0;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr08z hidden
def max_containers(n, w, max_weight):
    return min(n * n, max_weight // w)

def load(n, w, max_weight):                      # slow reference: load one at a time
    count = 0
    weight = 0
    while count < n * n and weight + w <= max_weight:
        count += 1
        weight += w
    return count

ok = True
for n in range(1, 9):
    for w in range(1, 13):
        for max_weight in range(1, 151):
            ok = ok and max_containers(n, w, max_weight) == load(n, w, max_weight)
ok = ok and max_containers(3, 4, 20) == 5 and max_containers(2, 1, 100) == 4
ok = ok and max_containers(1000, 1, 1000000000) == 1000000
ok = ok and max_containers(1000, 100, 1000000000) == 1000000
ok = ok and max_containers(1000, 100, 99) == 0
print("OK" if ok else "FAILED")
```

::: answer
**(a).** Whole containers that fit means rounding *down*. Three containers would weigh 30, more than the limit of 25. The program on this card prints `3 containers, weight 30` for the round-up slip and `2 containers, weight 20` for the right way, with a reminder that the ship may carry at most 25.

In symbols: 25 ÷ 10 = 2 remainder 5, so 2 × 10 = 20 ≤ 25 < 30 = 3 × 10.
:::

@@problem 9 2806 balance "Account Balance After Rounded Purchase" "Round to the nearest ten: add half a ten, then chop." stands=ax:add,ax:subtract,ax:multiply,ax:divide

::: guess title="Does round agree?"
To round a price to the nearest ten, with halves going up, there is the recipe "add 5, then chop to a ten". Python's built-in `round(price / 10) * 10` looks like the same job. Try both on every price from 0 to 100. On how many of those 101 prices do they disagree?<br>
(a) none<br>
(b) 5<br>
(c) about half of them<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** An account holds 100 coins. A shop sells something for p coins, where p is a whole number from 0 to 100. The shop's till only takes whole tens, so the price is first rounded to the *nearest* multiple of 10, and a price exactly halfway between two tens is rounded *up*. The customer pays the rounded price. How many coins are left? A price of 9 is rounded to 10, so 90 are left. A price of 15 is halfway between 10 and 20, so it goes up to 20 and 80 are left. A price of 24 goes down to 20, so 80 are left. A price of 25 goes up to 30, so 70 are left. A price of 0 leaves all 100.

**Think first.** There are two small jobs. The second is plain: take what was paid away from 100 (Axiom 2). The first is the rounding. We already own a tool that rounds *down* to a ten: divide by 10, drop the remainder, and multiply by 10 again (Axiom 7). For 24 that gives 24 ÷ 10 = 2 and 2 × 10 = 20. But 29 also gives 20, although 29 is much nearer to 30.

The repair is to move the price up by half a ten *before* chopping. Adding 5 slides every price up by 5. The prices that ought to round to 30 (they run from 25 to 34) land on 30 to 39, and every number from 30 to 39 has 3 whole tens in it.

@@fig nearest10 | The top line shows the prices. The bottom line is the same line, labelled with p + 5. A zone that surrounds a ten (5 to 14 around 10) turns into a zone that starts at a ten (10 to 19), and chopping gives the ten it starts at.

In symbols: paid = 10 × ((p + 5) ÷ 10), where ÷ drops the remainder (Axiom 7). The balance is 100 − paid. For p = 24: (24 + 5) ÷ 10 = 2, so paid = 20 and the balance is 80.

**The code.** Three lines: add half a ten, count the whole tens, turn them back into coins. The `row` function writes the steps down for one price.

```java ex=pr09a
static int accountBalanceAfterPurchase(int purchaseAmount) {
    int tens = (purchaseAmount + 5) / 10;        // add half a ten, count whole tens
    int paid = tens * 10;                        // back to coins: the price, rounded
    return 100 - paid;
}

static void row(int price) {
    int tens = (price + 5) / 10;
    int left = accountBalanceAfterPurchase(price);
    System.out.println(String.format("%5d %5d %5d %5d %5d",
            price, price + 5, tens, tens * 10, left));
}

public static void main(String[] args) {
    System.out.println("price   p+5  tens  paid  left");
    int[] prices = {0, 4, 5, 9, 14, 15, 24, 25, 95, 100};
    for (int price : prices) {
        row(price);
    }
}
```
```python ex=pr09a
def account_balance_after_purchase(purchase_amount):
    tens = (purchase_amount + 5) // 10           # add half a ten, count whole tens
    paid = tens * 10                             # back to coins: the price, rounded
    return 100 - paid

def row(price):
    tens = (price + 5) // 10
    left = account_balance_after_purchase(price)
    print(f"{price:5d} {price + 5:5d} {tens:5d} {tens * 10:5d} {left:5d}")

print("price   p+5  tens  paid  left")
for price in [0, 4, 5, 9, 14, 15, 24, 25, 95, 100]:
    row(price)
```

**Watch it run.** Read each row from left to right: the price, the price plus 5, the number of whole tens in that, the coins paid, and the coins left. Rows 2 and 3 sit either side of the first border. A price of 4 is below halfway, because 4 + 5 = 9 holds no whole ten, so the customer pays nothing. A price of 5 is exactly halfway, because 5 + 5 = 10 holds one whole ten, so the price goes up and the customer pays 10. The same border shows again between 14 and 15, and between 24 and 25. The last two rows are the top of the range. A price of 95 rounds up to 100, and so does a price of 100, so both leave nothing.

::: logic
**Why adding 5 picks the nearest ten.** Write the price as p = 10q + r, where q counts the whole tens and r is the ones digit, between 0 and 9 (Axiom 7). There are two cases. *If r is 0 to 4,* then p + 5 = 10q + (r + 5) and r + 5 is at most 9, so the whole tens in p + 5 are still q: the price is rounded down to 10q, and the ten below is the nearer one. *If r is 5 to 9,* then r + 5 is 10 to 14, so p + 5 = 10(q + 1) + (r − 5) and the whole tens are q + 1: the price is rounded up to 10(q + 1), and the ten above is the nearer one. The halfway price r = 5 falls in the second case, so it goes up. In symbols: r ≤ 4 gives paid = 10q, and r ≥ 5 gives paid = 10(q + 1).
:::

**What it costs.** An addition, a division, a multiplication and a subtraction: four steps, whatever the price is (Axiom 27).

In symbols: T(n) = 4, a constant.

::: breaks
**Reaching for the built-in `round`.** Both languages have one, and it is tempting to write "divide by 10, round, multiply by 10". Python's `round` sends a halfway number to the nearest *even* whole number (Axiom 11 showed it), so 0.5 goes down to 0 and 2.5 goes down to 2. Java's `Math.round` sends halfway up, which is what the shop does. Compare the recipe with each language's own rounding:
:::

```java ex=pr09b
import java.util.ArrayList;
import java.util.List;

System.out.println("price  recipe  Math.round");
int[] prices = {5, 15, 25, 29, 35};
for (int price : prices) {
    int recipe = (price + 5) / 10 * 10;
    long rounded = Math.round(price / 10.0) * 10;       // halfway goes up
    System.out.println(String.format("%5d %7d %11d", price, recipe, rounded));
}
List<Integer> differs = new ArrayList<>();
for (int price = 0; price <= 100; price++) {
    if (Math.round(price / 10.0) * 10 != (price + 5) / 10 * 10) {
        differs.add(price);
    }
}
System.out.println("prices where the two differ: " + differs);
```
```python ex=pr09b diff
print("price  recipe  round")
for price in [5, 15, 25, 29, 35]:
    recipe = (price + 5) // 10 * 10
    rounded = round(price / 10) * 10             # halfway goes to the EVEN ten
    print(f"{price:5d} {recipe:7d} {rounded:11d}")
differs = []
for price in range(0, 101):
    if round(price / 10) * 10 != (price + 5) // 10 * 10:
        differs.append(price)
print("prices where the two differ:", differs)
```

In Python, 5 of the 101 prices come out wrong: 5, 25, 45, 65 and 85. Each is a halfway price (0.5, 2.5, 4.5, 6.5 and 8.5 tens) whose even neighbour is the *lower* ten, so Python rounds down. At the halfway prices 15, 35, 55, 75 and 95 the even neighbour happens to be the upper ten, so there Python agrees with the shop by luck. The add-5 recipe does not depend on the language.

Java has a second trap. In `Math.round(price / 10)` the division `price / 10` is a whole-number division, so the half has already been chopped off before `Math.round` sees the number, and it has nothing left to round:

```java ex=pr09c
int[] prices = {24, 25, 29};
for (int price : prices) {
    int slip = Math.round(price / 10) * 10;      // slip: price / 10 is already chopped
    int right = (price + 5) / 10 * 10;
    System.out.println(price + ": slip " + slip + ", right " + right);
}
```
```python ex=pr09c
for price in [24, 25, 29]:
    slip = round(price // 10) * 10               # slip: price // 10 is already chopped
    right = (price + 5) // 10 * 10
    print(f"{price}: slip {slip}, right {right}")
```

::: later
**Layer 1, block "How many fit and round up",** has the same family shape: add a number, divide, multiply back. Add *nothing* to round down, add 5 to round to the nearest ten, and add 9 to round up to the next ten. Problem 8 met the round-up half already in its slip.
:::

::: try
Round the price to the nearest 5 instead, so that 7 becomes 5 and 8 becomes 10. Which number do you add before the division, and why does this version have no "halfway goes up" rule?
:::

```java ex=pr09z hidden
static int accountBalanceAfterPurchase(int purchaseAmount) {
    int tens = (purchaseAmount + 5) / 10;
    return 100 - tens * 10;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int p = 0; p <= 100; p++) {
        int best = 0;                                    // slow reference: try every ten
        for (int m = 0; m <= 100; m += 10) {
            int closer = Math.abs(p - m);
            int bestSoFar = Math.abs(p - best);
            if (closer < bestSoFar || (closer == bestSoFar && m > best)) {
                best = m;
            }
        }
        ok = ok && accountBalanceAfterPurchase(p) == 100 - best;
    }
    ok = ok && accountBalanceAfterPurchase(9) == 90 && accountBalanceAfterPurchase(15) == 80;
    ok = ok && accountBalanceAfterPurchase(24) == 80 && accountBalanceAfterPurchase(25) == 70;
    ok = ok && accountBalanceAfterPurchase(0) == 100 && accountBalanceAfterPurchase(100) == 0;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr09z hidden
def account_balance_after_purchase(purchase_amount):
    tens = (purchase_amount + 5) // 10
    return 100 - tens * 10

ok = True
for p in range(0, 101):
    best = 0                                             # slow reference: try every ten
    for m in range(0, 101, 10):
        closer, best_so_far = abs(p - m), abs(p - best)
        if closer < best_so_far or (closer == best_so_far and m > best):
            best = m
    ok = ok and account_balance_after_purchase(p) == 100 - best
ok = ok and account_balance_after_purchase(9) == 90 and account_balance_after_purchase(15) == 80
ok = ok and account_balance_after_purchase(24) == 80 and account_balance_after_purchase(25) == 70
ok = ok and account_balance_after_purchase(0) == 100 and account_balance_after_purchase(100) == 0
print("OK" if ok else "FAILED")
```

::: answer
**(b), 5.** They agree except at exact halves. Python's `round` sends a halfway number to the nearest *even* whole number, so it rounds 5 down to 0 and 25 down to 20, while the recipe rounds them up to 10 and 30. The program on this card prints `prices where the two differ: [5, 25, 45, 65, 85]`. This is the half-to-even rule from Axiom 11.

In symbols: price ÷ 10 = 0.5, 2.5, 4.5, 6.5 and 8.5 are exactly halfway, and `round` sends each to an even whole number: 0, 2, 4, 6 and 8, which are the tens 0, 20, 40, 60 and 80.
:::

@@problem 10 326 powerthree "Power of Three" "Peel off one factor of three at a time and see what is left." stands=ax:divide,ax:positional,ax:repeat,ax:stop,ax:floatnum

::: guess title="Spot the slip"
A programmer tests for powers of three with logarithms: k = log(n) ÷ log(3), and then asks whether k is a whole number. Try it on the 20 powers of three, from 3<sup>0</sup> up to 3<sup>19</sup>. How many of them does the test wrongly turn down?<br>
(a) none<br>
(b) 5<br>
(c) all but one<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** A power of three is what you get by multiplying 3 by itself some number of times: 3 × 3 × 3 = 27. The list begins 1, 3, 9, 27, 81, 243, and so on. The number 1 is on the list, because it is 3 used no times at all. Given a whole number n, answer yes if n is on the list and no if it is not. The number 27 gives yes. 45 gives no. 1 gives yes. 0 gives no, and so does −3. The number n can be any `int`: positive, zero or negative.

**Think first.** Walk backwards from 27. Dividing by 3 undoes one multiplication by 3, so 27 → 9 → 3 → 1: a power of three can be divided by 3 again and again, and it ends exactly at 1. A number that is not a power of three gets stuck before that: 45 → 15 → 5, and 5 leaves remainder 2 when divided by 3 (Axiom 7), so the walk cannot go on, and it has stopped at 5, not at 1.

@@fig places 3 1 0 0 0 | The number 27 written in base three is 1000: a one followed by zeros, just as 1000 in base ten is a one followed by zeros. Every division by 3 chops one zero off the right end.

This picture is Axiom 8 once more. In base ten a power of ten is a 1 followed by zeros, and dividing by 10 chops a zero off the end. In base three a power of three is a 1 followed by zeros, and dividing by 3 chops a zero off the end. So the question "does n leave remainder 0 when divided by 3?" is the question "does the written number end in a 0?".

In symbols: n is a power of three exactly when n = 3<sup>k</sup> for some k = 0, 1, 2, …. In base three it then reads a 1 followed by k zeros.

One guard has to come first. The powers of three are all at least 1, so a number below 1 is never a power of three. The guard matters for 0 in particular: 0 leaves remainder 0 when divided by 3, and 0 ÷ 3 is 0 again, so a walk that started at 0 would go round forever.

**The code.** The function is the walk with its guard. The `show` function writes the walk down, so that you can watch each number being chopped.

```java ex=pr10a
static boolean isPowerOfThree(int n) {
    if (n < 1) {
        return false;                            // 0 and negatives are never powers
    }
    while (n % 3 == 0) {                         // the last base-three digit is 0 ...
        n = n / 3;                               // ... so chop it off
    }
    return n == 1;                               // a power of three ends as a lone 1
}

static String yesNo(boolean answer) {
    return answer ? "yes" : "no";
}

static void show(int original) {                 // the same walk, written down
    int n = original;
    String walk = String.valueOf(n);
    while (n >= 1 && n % 3 == 0) {
        n = n / 3;
        walk = walk + " -> " + n;
    }
    String line = String.format("%-24s stops at %d: ", walk, n);
    System.out.println(line + yesNo(isPowerOfThree(original)));
}

public static void main(String[] args) {
    int[] tests = {81, 27, 1, 45, 6, 2, 0, -3};
    for (int n : tests) {
        show(n);
    }
    System.out.println("3^19 = 1162261467: " + yesNo(isPowerOfThree(1162261467)));
    System.out.println("one more:          " + yesNo(isPowerOfThree(1162261468)));
}
```
```python ex=pr10a
def is_power_of_three(n):
    if n < 1:
        return False                             # 0 and negatives are never powers
    while n % 3 == 0:                            # the last base-three digit is 0 ...
        n = n // 3                               # ... so chop it off
    return n == 1                                # a power of three ends as a lone 1

def yes_no(answer):
    return "yes" if answer else "no"

def show(original):                              # the same walk, written down
    n = original
    walk = str(n)
    while n >= 1 and n % 3 == 0:
        n = n // 3
        walk = walk + " -> " + str(n)
    print(f"{walk:<24} stops at {n}: " + yes_no(is_power_of_three(original)))

for n in [81, 27, 1, 45, 6, 2, 0, -3]:
    show(n)
print("3^19 = 1162261467: " + yes_no(is_power_of_three(1162261467)))
print("one more:          " + yes_no(is_power_of_three(1162261468)))
```

**Watch it run.** The first three lines are powers of three, and each walk ends at 1. The line for 45 is the stuck walk from above. For 6 the walk takes one step, 6 → 2, and then 2 leaves remainder 2, so it stops at 2. The number 2 does not move at all. The last two single lines show the edges of the `int`: 1,162,261,467 is 3<sup>19</sup>, the biggest power of three an `int` can hold, and one more than that is not a power.

::: logic
**Why the walk gives the right answer.** Take any n of at least 1 and peel off every factor of three: n = 3<sup>j</sup> × m, where m has no factor of three left (j may be 0). The loop removes exactly those j factors and stops at m, because m leaves a remainder when divided by 3. So the loop ends with n equal to m. If n is a power of three, then n = 3<sup>k</sup> and the peeling takes all k factors, leaving m = 1. If m is 1, then n = 3<sup>j</sup>, a power of three. So "the walk ends at 1" and "n is a power of three" are the same statement. In symbols: n = 3<sup>j</sup> × m with m mod 3 ≠ 0, and n is a power of three exactly when m = 1.
:::

**What it costs.** The loop runs once for every factor of three in n. An `int` cannot hold more than 19 of them, because 3<sup>19</sup> = 1,162,261,467 is the biggest power of three below 2,147,483,647, and the next one, 3<sup>20</sup> = 3,486,784,401, does not fit (Axiom 10). So the loop runs at most 19 times, however big n is. This is a *logarithm* at work (maths shelf card M2): the number of times you can divide n by 3 before nothing is left is log<sub>3</sub> n.

In symbols: rounds = k when n = 3<sup>k</sup>, and k = log<sub>3</sub> n.

::: breaks
**Leaving out the guard.** Without `if (n < 1) return false;`, the number 0 never leaves the loop. The test `n % 3 == 0` is true for 0, and `0 / 3` is 0 again. Here are the first six rounds of that loop, stopped on purpose; the real loop would never stop and the program would hang:
:::

```java ex=pr10b
int n = 0;                                       // the number the guard keeps out
for (int round = 1; round <= 6; round++) {       // stopped after 6 rounds, on purpose
    if (n % 3 == 0) {                            // true for 0, every time ...
        n = n / 3;                               // ... and 0 / 3 is 0 again
    }
    System.out.println("round " + round + ": n is still " + n);
}
```
```python ex=pr10b
n = 0                                            # the number the guard keeps out
for round_no in range(1, 7):                     # stopped after 6 rounds, on purpose
    if n % 3 == 0:                               # true for 0, every time ...
        n = n // 3                               # ... and 0 // 3 is 0 again
    print("round " + str(round_no) + ": n is still " + str(n))
```

::: breaks
**Asking the logarithm instead.** There is a short-looking way to write the test: the logarithm of n to the base 3 tells you the power, so n is a power of three exactly when that number is whole. Floating-point numbers are only *close* (Axiom 11), and the division of two logarithms is not exact. I tried it on the twenty powers of three that fit in an `int`:
:::

```java ex=pr10c
static boolean byLog(int n) {
    double k = Math.log(n) / Math.log(3);        // slip: ask the logarithm instead
    return k == Math.rint(k);                    // is k a whole number?
}

public static void main(String[] args) {
    System.out.println("log(243) / log(3)   = " + Math.log(243) / Math.log(3));
    System.out.println("log(1000) / log(10) = " + Math.log(1000) / Math.log(10));
    int missed = 0;
    long power = 1;
    for (int k = 0; k <= 19; k++) {
        if (!byLog((int) power)) {
            missed++;
        }
        power = power * 3;
    }
    System.out.println("powers of three the log test rejects: " + missed + " of 20");
}
```
```python ex=pr10c
import math

def by_log(n):
    k = math.log(n) / math.log(3)                # slip: ask the logarithm instead
    return k == round(k)                         # is k a whole number?

print("log(243) / log(3)   =", math.log(243) / math.log(3))
print("log(1000) / log(10) =", math.log(1000) / math.log(10))
missed = 0
for k in range(20):
    if not by_log(3 ** k):
        missed += 1
print("powers of three the log test rejects:", missed, "of 20")
```

The test rejects 5 of the 20 powers of three. One of them is 243: the machine says its logarithm to the base 3 is 4.999999999999999, not 5. (I also tried `Math.log10`. It happens to give a whole number for all twenty powers of three, but for powers of five it fails too: `Math.log10(125) / Math.log10(5)` is 2.9999999999999996. Nothing in the method promises a good result.) A walk that only divides and takes remainders never leaves the whole numbers, so it cannot go wrong this way.

::: peek
**Peek ahead: a one-line answer, and why it is allowed.** The biggest power of three in an `int` is 3<sup>19</sup> = 1,162,261,467. The number 3 is prime, so the only numbers that divide 3<sup>19</sup> are the powers of three up to 3<sup>19</sup> themselves, and every one of them does. So for an `int` the test `n > 0 && 1162261467 % n == 0` gives the same answer as the whole walk. It is a single division, which is quick. It leans on the size of the box (Axiom 10), so it is only right while n lives in an `int`.
:::

```java ex=pr10d
import java.util.ArrayList;
import java.util.List;

List<Integer> found = new ArrayList<>();
for (int n = 1; n <= 1000000; n++) {
    if (1162261467 % n == 0) {                   // the one-line test
        found.add(n);
    }
}
System.out.println(found);
```
```python ex=pr10d
found = []
for n in range(1, 1000001):
    if 1162261467 % n == 0:                      # the one-line test
        found.append(n)
print(found)
```

The one-line test finds exactly the thirteen powers of three between 1 and a million (3<sup>0</sup> to 3<sup>12</sup>), and nothing else.

::: later
**Problem 15, *Power of Two*,** in the next edition, asks the same question in base two. A power of two is a 1 followed by zeros in base two, and there a single bit trick answers it without any loop (Layer 1, block "Power of two check").
:::

::: try
Change the function to answer "is n a power of k?" for any k. What new guard does k need? (Hint: try k = 1 on paper: what does `n % 1 == 0` do, and what does `n / 1` do?)
:::

```java ex=pr10z hidden
static boolean isPowerOfThree(int n) {
    if (n < 1) {
        return false;
    }
    while (n % 3 == 0) {
        n = n / 3;
    }
    return n == 1;
}

static boolean oneLine(int n) {
    return n > 0 && 1162261467 % n == 0;
}

public static void main(String[] args) {
    java.util.Set<Long> powers = new java.util.HashSet<>();
    long p = 1;
    for (int k = 0; k <= 19; k++) {
        powers.add(p);
        p = p * 3;
    }
    boolean ok = true;
    for (int n = -1000; n <= 400000; n++) {
        boolean expected = powers.contains((long) n);
        ok = ok && isPowerOfThree(n) == expected && oneLine(n) == expected;
    }
    int[] edges = {Integer.MAX_VALUE, Integer.MIN_VALUE, 1162261467, 1162261466,
        1162261468, 387420489, 387420488, 2147483646, 1073741824};
    for (int n : edges) {
        boolean expected = powers.contains((long) n);
        ok = ok && isPowerOfThree(n) == expected && oneLine(n) == expected;
    }
    ok = ok && isPowerOfThree(27) && !isPowerOfThree(45) && isPowerOfThree(1);
    ok = ok && !isPowerOfThree(0) && !isPowerOfThree(-3);
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr10z hidden
def is_power_of_three(n):
    if n < 1:
        return False
    while n % 3 == 0:
        n = n // 3
    return n == 1

def one_line(n):
    return n > 0 and 1162261467 % n == 0

powers = set(3 ** k for k in range(20))
ok = True
for n in range(-1000, 400001):
    expected = n in powers
    ok = ok and is_power_of_three(n) == expected and one_line(n) == expected
for n in [2147483647, -2147483648, 1162261467, 1162261466, 1162261468, 387420489,
          387420488, 2147483646, 1073741824]:
    expected = n in powers
    ok = ok and is_power_of_three(n) == expected and one_line(n) == expected
ok = ok and is_power_of_three(27) and not is_power_of_three(45) and is_power_of_three(1)
ok = ok and not is_power_of_three(0) and not is_power_of_three(-3)
print("OK" if ok else "FAILED")
```

::: answer
**(b), 5.** A logarithm is worked out as a decimal, and decimals are only close (Axiom 11). For 243 the division gives 4.999999999999999 and not 5, so 243 is turned down although it is 3<sup>5</sup>. The program on this card prints `powers of three the log test rejects: 5 of 20`. The remainder walk of the card never leaves whole numbers, so it cannot be fooled in this way.

In symbols: 3<sup>5</sup> = 243, so log 243 ÷ log 3 should be exactly 5, but the machine gets 4.999999999999999.
:::

@@problem 11 172 zeros "Factorial Trailing Zeroes" "Do not build the giant number: count the fives that make its zeros." stands=ax:multiply,ax:regroup,ax:divide,ax:repeat,ax:fixedwidth

::: guess title="Zeros of 100!"
A zero at the end of a number comes from a factor of 10, and a 10 is 2 × 5. How many zeros does 100! = 1 × 2 × 3 × … × 100 end with? Write your guess: <span class="blank">&nbsp;</span>
:::

**The task.** The factorial of n, written n!, is the product 1 × 2 × 3 × … × n. For example 5! = 120, which ends in one zero, and 10! = 3,628,800, which ends in two. Given n, say how many zeros sit at the very end of n! when it is written out in ordinary digits. Do not build n! itself: n goes up to 10,000, and 10,000! has 35,660 digits (I had Python build it and count). For n = 25 the answer is 6, because 25! = 15,511,210,043,330,985,984,000,000. For n = 4 the answer is 0, because 4! = 24.

**Think first.** A zero at the end of a number is a factor of ten: 120 = 12 × 10, and 3,628,800 = 36,288 × 10 × 10. And a ten is 2 × 5. So the question becomes: how many pairs "one 2 and one 5" can be taken out of the product 1 × 2 × … × n? A product does not care about order (Axiom 6), so we can hunt for the 2s and the 5s wherever they hide among the factors.

Two facts settle it. *First,* there are always at least as many 2s as 5s: every second number is even and brings a 2, while only every fifth number brings a 5. So the 5s run out first, and the number of zeros is the number of 5s. *Second,* where are the 5s? Every multiple of 5 hides at least one: 5, 10, 15, 20, 25, and so on. But a multiple of 25 hides *two*, since 25 = 5 × 5 and 50 = 2 × 5 × 5, and a multiple of 125 hides three.

@@fig fives 25 | The numbers 1 to 25. Each gold square hides one 5. The rose square, 25, is 5 × 5 and hides a second one.

In symbols: zeros(n) = n ÷ 5 + n ÷ 25 + n ÷ 125 + …, where each ÷ drops the remainder, and the sum ends when a term is 0. The first term counts the multiples of 5, the second adds one more for each multiple of 25, the third adds one more for each multiple of 125, and so on. For n = 25: 25 ÷ 5 + 25 ÷ 25 = 5 + 1 = 6.

There is a short way to get the terms. The term n ÷ 25 is the same as (n ÷ 5) ÷ 5: dividing by 5 twice is dividing by 25 once. So the loop only ever divides by 5. Replace n by n ÷ 5, add the new n to the count, and go round again until n drops below 5.

::: logic
**Why dividing twice by 5 is dividing once by 25.** Write n = 25q + r with 0 ≤ r < 25 (Axiom 7). Then n ÷ 5 = 5q + (r ÷ 5), and r ÷ 5 is at most 4, so (n ÷ 5) ÷ 5 = q, which is n ÷ 25. The same reasoning works for 125 and beyond. In symbols: (n ÷ 5) ÷ 5 = n ÷ 25 for every whole number n of 0 or more.
:::

**The code.** The function is a loop of two lines. The `show` function writes down what each round found.

```java ex=pr11a
static int trailingZeroes(int n) {
    int count = 0;
    while (n >= 5) {
        n = n / 5;                               // multiples of 5, then 25, then 125
        count = count + n;                       // each round adds the fives it found
    }
    return count;
}

static void show(int n) {                        // the same loop, with its rounds shown
    int rest = n;
    String rounds = "";
    while (rest >= 5) {
        rest = rest / 5;
        rounds = rounds + " +" + rest;
    }
    System.out.println(String.format("%6d %-24s %5d", n, rounds, trailingZeroes(n)));
}

public static void main(String[] args) {
    System.out.println(String.format("%6s %-24s %5s", "n", "rounds", "zeros"));
    int[] tests = {4, 5, 10, 24, 25, 100, 125, 10000};
    for (int n : tests) {
        show(n);
    }
}
```
```python ex=pr11a
def trailing_zeroes(n):
    count = 0
    while n >= 5:
        n = n // 5                               # multiples of 5, then 25, then 125
        count = count + n                        # each round adds the fives it found
    return count

def show(n):                                     # the same loop, with its rounds shown
    rest = n
    rounds = ""
    while rest >= 5:
        rest = rest // 5
        rounds = rounds + " +" + str(rest)
    print(f"{n:6d} {rounds:<24} {trailing_zeroes(n):5d}")

print(f"{'n':>6} {'rounds':<24} {'zeros':>5}")
for n in [4, 5, 10, 24, 25, 100, 125, 10000]:
    show(n)
```

**Watch it run.** The first row has nothing to count: below 5 there is no multiple of 5. The second row finds one multiple of 5, and the third finds two, matching 10! = 3,628,800 with its two zeros. The fifth row is the one to study. For 25 the first round adds 5 (the multiples 5, 10, 15, 20 and 25) and the second round adds 1 (the extra five hidden in 25). That is six, the six zeros of 25! above. The last row is the largest n the task allows: five rounds, and 2,499 zeros, found with five divisions.

::: fact
**Why not build n! and count?** For small n it works, and it makes a good *check* of the fast way. But the number outgrows its box. A Java `long` holds 20! = 2,432,902,008,176,640,000 and then runs out (Axiom 10): the product for 21 wraps round to a negative number, and the slow way counts the zeros of the wrong number. Python's whole numbers do not wrap, so its slow way stays right, but 10,000! is a number of 35,660 digits, a lot of work for a question that five divisions answer. Here are both, side by side:
:::

```java ex=pr11b
static int zerosBySlowWay(int n) {
    long f = 1;
    for (int i = 2; i <= n; i++) {
        f = f * i;                               // a long wraps round after 20!
    }
    int zeros = 0;
    while (f != 0 && f % 10 == 0) {              // count the zeros at the end
        zeros++;
        f = f / 10;
    }
    return zeros;
}

static int zerosByFives(int n) {
    int count = 0;
    while (n >= 5) {
        n = n / 5;
        count = count + n;
    }
    return count;
}

public static void main(String[] args) {
    System.out.println("  n  by fives  slow way");
    int[] tests = {19, 20, 21, 24, 25};
    for (int n : tests) {
        int fives = zerosByFives(n);
        int slow = zerosBySlowWay(n);
        System.out.println(String.format("%3d %9d %9d", n, fives, slow));
    }
}
```
```python ex=pr11b diff
def zeros_by_slow_way(n):
    f = 1
    for i in range(2, n + 1):
        f = f * i                                # Python's whole numbers never wrap
    zeros = 0
    while f != 0 and f % 10 == 0:                # count the zeros at the end
        zeros += 1
        f = f // 10
    return zeros

def zeros_by_fives(n):
    count = 0
    while n >= 5:
        n = n // 5
        count = count + n
    return count

print("  n  by fives  slow way")
for n in [19, 20, 21, 24, 25]:
    fives = zeros_by_fives(n)
    slow = zeros_by_slow_way(n)
    print(f"{n:3d} {fives:9d} {slow:9d}")
```

The two columns agree up to 20 in Java and all the way in Python. From 21 on, Java's slow way reads the zeros of a wrapped, meaningless number, and the answers 0, 1 and 0 are wrong.

**What it costs.** One round for each division by 5. The number n runs out after about log<sub>5</sub> n rounds (maths shelf card M2): the row for 10,000 above took five. Even the biggest `int` would need only 13.

In symbols: rounds ≈ log<sub>5</sub> n.

::: breaks
**Counting only the multiples of 5.** The one-line version `n / 5` counts each multiple of 5 once, so it misses the second 5 hidden in 25, 50, 75 and so on, and the third in 125. It is right for every n below 25, and wrong from 25 onwards:
:::

```java ex=pr11c
static int trailingZeroes(int n) {
    int count = 0;
    while (n >= 5) {
        n = n / 5;
        count = count + n;
    }
    return count;
}

static int oneRound(int n) {
    return n / 5;                                // slip: only the multiples of 5
}

public static void main(String[] args) {
    System.out.print("n = 24: " + oneRound(24));
    System.out.println("   (right: " + trailingZeroes(24) + ")");
    System.out.print("n = 25: " + oneRound(25));
    System.out.println("   (right: " + trailingZeroes(25) + ")");
    int wrong = 0;
    for (int n = 1; n <= 10000; n++) {
        if (oneRound(n) != trailingZeroes(n)) {
            wrong++;
        }
    }
    System.out.println("wrong for " + wrong + " of 10000 values of n");
}
```
```python ex=pr11c
def trailing_zeroes(n):
    count = 0
    while n >= 5:
        n = n // 5
        count = count + n
    return count

def one_round(n):
    return n // 5                                # slip: only the multiples of 5

print("n = 24:", one_round(24), end="")
print("   (right: " + str(trailing_zeroes(24)) + ")")
print("n = 25:", one_round(25), end="")
print("   (right: " + str(trailing_zeroes(25)) + ")")
wrong = 0
for n in range(1, 10001):
    if one_round(n) != trailing_zeroes(n):
        wrong += 1
print("wrong for", wrong, "of 10000 values of n")
```

A test with n = 5, 10 or 20 would never have caught it. This is why the checks in this book include a value on each side of a border (24 and 25 here).

::: later
**Layer 1, block "Accumulator",** is the pattern `count = count + n` that collects the answer round by round. **Block "Digit extraction"** is the same walk as this one: dividing again and again by a base. Here the base is 5, and the quotients are the numbers 1 to n with their last base-five digit chopped off, once and twice and more. Problem 13 runs the same walk with remainders.
:::

::: try
In base three, the zeros at the end of n! come from the factors of 3 alone. Change the loop to count them. How many zeros does 10! have when it is written in base three? (Check by dividing 3,628,800 by 3 as often as it will go.)
:::

```java ex=pr11z hidden
static int trailingZeroes(int n) {
    int count = 0;
    while (n >= 5) {
        n = n / 5;
        count = count + n;
    }
    return count;
}

public static void main(String[] args) {
    boolean ok = true;
    java.math.BigInteger f = java.math.BigInteger.ONE;
    for (int n = 0; n <= 2000; n++) {
        if (n > 0) {
            f = f.multiply(java.math.BigInteger.valueOf(n));
        }
        String s = f.toString();
        int zeros = 0;
        while (s.charAt(s.length() - 1 - zeros) == '0') {
            zeros++;
        }
        ok = ok && trailingZeroes(n) == zeros;
    }
    ok = ok && trailingZeroes(25) == 6 && trailingZeroes(10000) == 2499;
    ok = ok && trailingZeroes(4) == 0 && trailingZeroes(5) == 1 && trailingZeroes(0) == 0;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr11z hidden
def trailing_zeroes(n):
    count = 0
    while n >= 5:
        n = n // 5
        count = count + n
    return count

ok = True
f = 1
for n in range(0, 2001):
    if n > 0:
        f = f * n
    g = f
    zeros = 0
    while g % 10 == 0:                               # count the zeros at the end
        g = g // 10
        zeros += 1
    ok = ok and trailing_zeroes(n) == zeros
ok = ok and trailing_zeroes(25) == 6 and trailing_zeroes(10000) == 2499
ok = ok and trailing_zeroes(4) == 0 and trailing_zeroes(5) == 1 and trailing_zeroes(0) == 0
print("OK" if ok else "FAILED")
```

::: answer
**24.** Fives are rarer than twos, so count the fives. Of the numbers up to 100, 20 are multiples of 5, one five each. But 25, 50, 75 and 100 are multiples of 25, which hold a second five, and that adds 4: 20 + 4 = 24. The table on this card shows these two rounds, 20 and then 4, for n = 100, and 24 zeros. A guess of 20 forgets the second fives.

In symbols: 100 ÷ 5 = 20, then 20 ÷ 5 = 4, then 4 ÷ 5 = 0 and the loop stops. The zeros are 20 + 4 = 24.
:::

@@problem 12 171 columnnumber "Excel Sheet Column Number" "A number written in letters: read left to right, times 26 at each step." stands=ax:positional,ax:multiply,ax:add,ax:charcode,ax:repeat

::: guess title="Guess first"
Column names run A to Z (the numbers 1 to 26), then AA (27), AB (28), and so on. What is the number of ZZ, the last name with two letters? Write your guess: <span class="blank">&nbsp;</span>
:::

**The task.** Spreadsheet columns are named with letters: A, B, …, Z, and then AA, AB, …, AZ, BA, …, ZZ, and then AAA and on. Given a column's name, say its number, counting A as 1. The name is made of capital letters only and has from one to seven of them. A is 1. Z is 26. AA is 27. AB is 28. ZY is 701.

**Think first.** Look at the names as numbers written with 26 digits, the letters. That is Axiom 8 again, with base 26 where we used base ten. Every place is worth 26 times the place to its right. There is one twist: *there is no digit for zero*. A is 1 and Z is 26, and nothing stands for 0. That is why Z (26) is followed by AA (27), and not by a name like "A0".

@@fig lettercols ZY | The headers A, B, C … Z, AA, AB with their numbers, and the name ZY taken apart: Z is worth 26 in the 26s place, and Y is worth 25 in the ones place.

In symbols: a name whose letters have the numbers d<sub>1</sub> d<sub>2</sub> … d<sub>m</sub> (A = 1, …, Z = 26) has the column number d<sub>1</sub> × 26<sup>m−1</sup> + … + d<sub>m−1</sub> × 26 + d<sub>m</sub>. For ZY: 26 × 26 + 25 = 701.

*Reading from the left.* There is a way to get the answer without ever writing a power of 26. Read the name from the left and keep a running number, which starts at 0. For each letter, multiply the running number by 26, which makes room for one more place, and then add the letter's number. This is how you read the number 407 aloud one digit at a time: 4, then 4 × 10 + 0 = 40, then 40 × 10 + 7 = 407. For ZY: the letter Z gives 0 × 26 + 26 = 26, and the letter Y gives 26 × 26 + 25 = 701.

In symbols: new = old × 26 + d, starting from old = 0.

The letter's number comes from Axiom 12. A letter is stored as a code, and the codes of A to Z are consecutive. So `letter - 'A'` is 0 for A and 25 for Z, and `letter - 'A' + 1` is the number we want, from 1 to 26.

**The code.** The function is the left-to-right reading. The `show` function calls it on longer and longer starts of the name, so that you can watch the running number grow letter by letter.

```java ex=pr12a
static int titleToNumber(String columnTitle) {
    int result = 0;
    for (int i = 0; i < columnTitle.length(); i++) {
        char letter = columnTitle.charAt(i);     // the next letter, from the left
        int digit = letter - 'A' + 1;            // A is 1, B is 2, ... Z is 26
        result = result * 26 + digit;            // make room for a place, then add
    }
    return result;
}

static void show(String title) {                 // the running number after each letter
    String steps = "0";
    for (int i = 1; i <= title.length(); i++) {
        steps = steps + " -> " + titleToNumber(title.substring(0, i));
    }
    System.out.println(String.format("%-8s %s", title, steps));
}

public static void main(String[] args) {
    String[] titles = {"A", "Z", "AA", "AB", "AZ", "ZY", "ZZ", "AAA"};
    for (String title : titles) {
        show(title);
    }
    String biggest = "FXSHRXW";
    System.out.println("the biggest name that fits an int: " + biggest
            + " = " + titleToNumber(biggest));
}
```
```python ex=pr12a
def title_to_number(column_title):
    result = 0
    for letter in column_title:                  # the next letter, from the left
        digit = ord(letter) - ord("A") + 1       # A is 1, B is 2, ... Z is 26
        result = result * 26 + digit             # make room for a place, then add
    return result

def show(title):                                 # the running number after each letter
    steps = "0"
    for i in range(1, len(title) + 1):
        steps = steps + " -> " + str(title_to_number(title[:i]))
    print(f"{title:<8} {steps}")

for title in ["A", "Z", "AA", "AB", "AZ", "ZY", "ZZ", "AAA"]:
    show(title)
biggest = "FXSHRXW"
print("the biggest name that fits an int: " + biggest, end="")
print(" = " + str(title_to_number(biggest)))
```

::: newpy
`ord(letter)` gives the code number of a letter (Axiom 12), so `ord(letter) - ord("A") + 1` is the same sum as Java's `letter - 'A' + 1`. A Python `for letter in text:` walks along the letters of a text by itself. Java needs a counter `i` and `text.charAt(i)` for the same walk. `title[:i]` is the first i letters of `title`, which Java writes `title.substring(0, i)`.
:::

**Watch it run.** Each arrow is one letter read. In AA the first A gives 1, and the second letter makes room (1 × 26) and adds 1: that is 27. AZ is 1 × 26 + 26 = 52. ZZ is 26 × 26 + 26 = 702, the last name with two letters, and the next name, AAA, is 703, the first with three. There is no gap, and no name is skipped. The last line is the biggest name that fits in an `int`: FXSHRXW is exactly 2,147,483,647.

::: fact
**A numbering with no zero.** Ordinary positional notation has a digit for "nothing in this place", the 0. The spreadsheet names do not. Their digits run from 1 to 26. The effect is that every number has exactly one name, and the names with m letters number exactly 26<sup>m</sup>: 26 one-letter names (numbers 1 to 26), 676 two-letter names (27 to 702), 17,576 three-letter names (703 to 18,278). A count with no gaps and no repeats is what makes the same loop work for every name.
:::

**What it costs.** One round for each letter, and a name has at most seven. In symbols: T(m) = m rounds for a name of m letters (Axiom 27).

::: breaks
**Treating A as zero.** The line `letter - 'A'` (without the `+ 1`) is the natural way to turn a letter into a number, and it makes A equal to 0. In a system with a zero digit that is right, but here it is wrong, and it is wrong for every name:
:::

```java ex=pr12b
static int titleToNumber(String title, int firstDigit) {
    int result = 0;
    for (int i = 0; i < title.length(); i++) {
        result = result * 26 + (title.charAt(i) - 'A' + firstDigit);
    }
    return result;
}

public static void main(String[] args) {
    String[] titles = {"A", "Z", "AA", "AB", "ZY"};
    for (String title : titles) {
        System.out.print(title + ": slip " + titleToNumber(title, 0));   // slip: A is 0
        System.out.println(", right " + titleToNumber(title, 1));
    }
}
```
```python ex=pr12b
def title_to_number(title, first_digit):
    result = 0
    for letter in title:
        result = result * 26 + (ord(letter) - ord("A") + first_digit)
    return result

for title in ["A", "Z", "AA", "AB", "ZY"]:
    print(title + ": slip " + str(title_to_number(title, 0)), end="")   # slip: A is 0
    print(", right " + str(title_to_number(title, 1)))
```

The task promised that no name is longer than FXSHRXW. A name one step further, FXSHRXX, would be 2,147,483,648, one more than the biggest `int`, and the two languages part ways (Axiom 10):

```java ex=pr12c
String title = "FXSHRXX";                        // one more than the biggest name
int result = 0;
for (int i = 0; i < title.length(); i++) {
    result = result * 26 + (title.charAt(i) - 'A' + 1);
}
System.out.println(title + " as an int: " + result);
```
```python ex=pr12c diff
title = "FXSHRXX"                                # one more than the biggest name
result = 0
for letter in title:
    result = result * 26 + (ord(letter) - ord("A") + 1)
print(title + " as an int: " + str(result))
```

::: later
**Layer 1, block "Assemble from digits",** is this loop with any base in place of 26: `result = result * base + digit`. Problem 17 (*Reverse Integer*, next edition) uses it with base ten, to build a number from digits that arrive one at a time. Problem 13, next, runs the walk in the opposite direction: it takes the digits *off*.
:::

::: try
Go the other way: given the number 701, build the name ZY. The remainder after dividing by 26 gives the last letter, but there is no zero digit. (Hint: take 1 off the number before each division, so that A becomes remainder 0.)
:::

```java ex=pr12z hidden
static int titleToNumber(String columnTitle) {
    int result = 0;
    for (int i = 0; i < columnTitle.length(); i++) {
        char letter = columnTitle.charAt(i);
        result = result * 26 + (letter - 'A' + 1);
    }
    return result;
}

static String next(String t) {                   // the next name, like an odometer
    char[] c = t.toCharArray();
    int i = c.length - 1;
    while (i >= 0) {
        if (c[i] == 'Z') {
            c[i] = 'A';
            i--;
        } else {
            c[i]++;
            return new String(c);
        }
    }
    return "A" + new String(c);
}

public static void main(String[] args) {
    boolean ok = true;
    String t = "A";
    for (int i = 1; i <= 20000; i++) {           // counting reference: name number i
        ok = ok && titleToNumber(t) == i;
        t = next(t);
    }
    ok = ok && titleToNumber("ZY") == 701 && titleToNumber("AA") == 27;
    ok = ok && titleToNumber("FXSHRXW") == 2147483647;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr12z hidden
def title_to_number(column_title):
    result = 0
    for letter in column_title:
        result = result * 26 + (ord(letter) - ord("A") + 1)
    return result

def next_name(t):                                # the next name, like an odometer
    chars = list(t)
    i = len(chars) - 1
    while i >= 0:
        if chars[i] == "Z":
            chars[i] = "A"
            i -= 1
        else:
            chars[i] = chr(ord(chars[i]) + 1)
            return "".join(chars)
    return "A" + "".join(chars)

ok = True
t = "A"
for i in range(1, 20001):                        # counting reference: name number i
    ok = ok and title_to_number(t) == i
    t = next_name(t)
ok = ok and title_to_number("ZY") == 701 and title_to_number("AA") == 27
ok = ok and title_to_number("FXSHRXW") == 2147483647
print("OK" if ok else "FAILED")
```

::: answer
**702.** There are 26 names with one letter and 26 × 26 = 676 names with two letters, so the last two-letter name, ZZ, is number 26 + 676 = 702. There is no letter for zero, so the answer is not the 676 that a plain count in base 26 would suggest. The program on this card reads names from the left and prints a row for ZZ that runs from 0 to 26 and on to 702.

In symbols: ZZ = 26 × 26 + 26 = 702. The first Z gives 26. The second makes room with 26 × 26 and adds 26 more.
:::

@@problem 13 1837 digitsum "Sum of Digits in Base K" "Peel the digits off the right end, one remainder at a time." stands=ax:positional,ax:divide,ax:repeat,ax:add

::: guess title="Guess first"
The number 100 is written in base 2, which is binary. Add up its binary digits. What total do you get? Write your guess: <span class="blank">&nbsp;</span>
:::

**The task.** Write a whole number n in base k, and then add up its digits, reading each digit as an ordinary number. For k = 10 that is the usual way of writing, and for k = 2 it is binary. In base 6 the number 34 is written 54, because it is five sixes and four ones (5 × 6 + 4 = 34), and 5 + 4 = 9. The number 10 in base 10 is written 10, and 1 + 0 = 1. Here n is from 1 to 100 and k is from 2 to 10.

**Think first.** The last digit of n in base k is the remainder when n is divided by k. Here is why: Axiom 8 says that n is its digits weighted by powers of k, and every weight except the last one is a multiple of k, so only the last digit is left over when you take out the multiples of k (Axiom 7). The digits in front of the last one make up the number n ÷ k: the same digits, with the last one gone. So the plan is a loop. Add the remainder to a running sum, replace n by n ÷ k, and go round again until nothing is left.

The digits come off from the right, which is the opposite order from the way you read them. That does not matter here, because a sum does not care about order (Axiom 6).

@@fig places 6 5 4 | The number 34 written in base six is 54: five sixes and four ones. Dividing 34 by 6 gives 5 with remainder 4. The 4 is the last digit, and the 5 is everything in front of it.

In symbols: n = k × q + r with 0 ≤ r < k. Then r is the last digit, and q = n ÷ k is the number without its last digit. For n = 34 and k = 6: 34 = 6 × 5 + 4, so the digit is 4 and q = 5. Then 5 = 6 × 0 + 5, so the next digit is 5 and q = 0, and the walk ends. The sum is 4 + 5 = 9.

**The code.** The function is the loop. The `show` function writes one row for each digit that comes off.

```java ex=pr13a
static int sumBase(int n, int k) {
    int sum = 0;
    while (n > 0) {
        sum = sum + n % k;                       // the last digit, in base k
        n = n / k;                               // drop that digit
    }
    return sum;
}

static void show(int n, int k) {                 // the same loop, a row for each digit
    System.out.println("n = " + n + " in base " + k);
    System.out.println("   n  digit  left  sum");
    int sum = 0;
    int rest = n;
    while (rest > 0) {
        int digit = rest % k;
        int left = rest / k;
        sum = sum + digit;
        System.out.println(String.format("%4d  %5d  %4d  %3d", rest, digit, left, sum));
        rest = left;
    }
    System.out.println("answer " + sumBase(n, k));
}

static void line(int n, int k) {
    System.out.println("n = " + n + ", base " + k + ": " + sumBase(n, k));
}

public static void main(String[] args) {
    show(34, 6);
    show(100, 2);
    line(10, 10);
    line(99, 10);
    line(64, 8);
    line(100, 3);
}
```
```python ex=pr13a
def sum_base(n, k):
    total = 0
    while n > 0:
        total = total + n % k                    # the last digit, in base k
        n = n // k                               # drop that digit
    return total

def show(n, k):                                  # the same loop, a row for each digit
    print("n = " + str(n) + " in base " + str(k))
    print("   n  digit  left  sum")
    total = 0
    rest = n
    while rest > 0:
        digit = rest % k
        left = rest // k
        total = total + digit
        print(f"{rest:4d}  {digit:5d}  {left:4d}  {total:3d}")
        rest = left
    print("answer " + str(sum_base(n, k)))

def line(n, k):
    print("n = " + str(n) + ", base " + str(k) + ": " + str(sum_base(n, k)))

show(34, 6)
show(100, 2)
line(10, 10)
line(99, 10)
line(64, 8)
line(100, 3)
```

**Watch it run.** In the first table, the first row takes 34 apart: 34 = 6 × 5 + 4, so the digit is 4 and 5 is left. The second row takes 5 apart: 5 = 6 × 0 + 5, so the digit is 5 and nothing is left, and the loop ends. Read the digit column from the *bottom up* and you have the written number, 54. The second table is the same walk in binary, seven rounds long. From the bottom up its digits read 1100100, which is 64 + 32 + 4 = 100, and the sum of the digits is 3, the number of ones. The last four lines give more answers: 10 is written 10 in base ten, so 1; 99 is 9 + 9 = 18; 64 is 100 in base eight, so 1; and 100 is 10201 in base three, so 1 + 0 + 2 + 0 + 1 = 4.

::: logic
**Why the remainder is the last digit.** By Axiom 8, n = d<sub>m</sub> k<sup>m−1</sup> + … + d<sub>1</sub> k + d<sub>0</sub>, where each digit d is from 0 to k − 1. Every term except d<sub>0</sub> has k as a factor, so n = k × (d<sub>m</sub> k<sup>m−2</sup> + … + d<sub>1</sub>) + d<sub>0</sub>, and 0 ≤ d<sub>0</sub> < k. That is a division with remainder (Axiom 7), and a division with remainder has only one answer. So the remainder is d<sub>0</sub>, and the quotient is d<sub>m</sub> k<sup>m−2</sup> + … + d<sub>1</sub>: the number with the digits d<sub>m</sub> … d<sub>1</sub>, which is n without its last digit. In symbols: n mod k = d<sub>0</sub>, and n ÷ k has the digits d<sub>m</sub> … d<sub>1</sub>. This holds for every base and in every language.
:::

**What it costs.** One round for each digit of n. The number of digits of n in base k is about log<sub>k</sub> n (maths shelf card M2). In this problem that is at most 7 rounds, because the most digits come from base 2, where 100 needs 7.

In symbols: rounds = the number of digits of n in base k.

::: breaks
**Stopping when a lone 1 is left.** A loop written `while (n > 1)` looks harmless: surely a last digit of 1 adds nothing? It adds 1. The loop stops with the leading 1 still there and never counts it. The slip is wrong exactly when the leading digit is 1, which happens in nearly half the pairs. The example from the task, 34 in base 6, has the leading digit 5 and passes:
:::

```java ex=pr13b
static int sumBase(int n, int k) {
    int sum = 0;
    while (n > 0) {
        sum = sum + n % k;
        n = n / k;
    }
    return sum;
}

static int slip(int n, int k) {
    int sum = 0;
    while (n > 1) {                              // slip: stops with a lone 1 left
        sum = sum + n % k;
        n = n / k;
    }
    return sum;
}

static void compare(int n, int k) {
    System.out.print("n = " + n + ", base " + k + ": slip " + slip(n, k));
    System.out.println(", right " + sumBase(n, k));
}

public static void main(String[] args) {
    compare(34, 6);
    compare(10, 10);
    compare(100, 2);
    compare(100, 3);
    int wrong = 0;
    for (int n = 1; n <= 100; n++) {
        for (int k = 2; k <= 10; k++) {
            if (slip(n, k) != sumBase(n, k)) {
                wrong++;
            }
        }
    }
    System.out.println("wrong for " + wrong + " of 900 pairs");
}
```
```python ex=pr13b
def sum_base(n, k):
    total = 0
    while n > 0:
        total = total + n % k
        n = n // k
    return total

def slip(n, k):
    total = 0
    while n > 1:                                 # slip: stops with a lone 1 left
        total = total + n % k
        n = n // k
    return total

def compare(n, k):
    print("n = " + str(n) + ", base " + str(k) + ": slip " + str(slip(n, k)), end="")
    print(", right " + str(sum_base(n, k)))

compare(34, 6)
compare(10, 10)
compare(100, 2)
compare(100, 3)
wrong = 0
for n in range(1, 101):
    for k in range(2, 11):
        if slip(n, k) != sum_base(n, k):
            wrong += 1
print("wrong for " + str(wrong) + " of 900 pairs")
```

::: later
**Layer 1, block "Digit extraction",** is the two moves used here and nowhere else: `n % k` reads the last digit, and `n / k` drops it. **Block "Assemble from digits"** is the same walk run backwards: Problem 12 built a number from letters that way. Problem 17 (*Reverse Integer*, next edition) uses both at once, taking digits off one end of a number and building them onto a new one.
:::

::: try
Make the function return the digits themselves as a text, left to right, such as "54". The remainders arrive right to left. What do you do with each new digit? (Hint: put it in *front of* the text you have so far.)
:::

```java ex=pr13z hidden
static int sumBase(int n, int k) {
    int sum = 0;
    while (n > 0) {
        sum = sum + n % k;
        n = n / k;
    }
    return sum;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 5000; n++) {
        for (int k = 2; k <= 10; k++) {
            String digits = Integer.toString(n, k);      // reference: the library's digits
            int expected = 0;
            for (int i = 0; i < digits.length(); i++) {
                expected += digits.charAt(i) - '0';
            }
            ok = ok && sumBase(n, k) == expected;
        }
    }
    ok = ok && sumBase(34, 6) == 9 && sumBase(10, 10) == 1 && sumBase(100, 2) == 3;
    ok = ok && sumBase(99, 10) == 18 && sumBase(64, 8) == 1 && sumBase(100, 3) == 4;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr13z hidden
def sum_base(n, k):
    total = 0
    while n > 0:
        total = total + n % k
        n = n // k
    return total

ok = True
for n in range(1, 5001):
    for k in range(2, 11):
        expected = 0
        for p in range(0, 14):                           # reference: the digit at each place
            expected += (n // k ** p) % k
        ok = ok and sum_base(n, k) == expected
ok = ok and sum_base(34, 6) == 9 and sum_base(10, 10) == 1 and sum_base(100, 2) == 3
ok = ok and sum_base(99, 10) == 18 and sum_base(64, 8) == 1 and sum_base(100, 3) == 4
print("OK" if ok else "FAILED")
```

::: answer
**3.** 100 = 64 + 32 + 4, which is 1100100 in binary: three 1s and four 0s. The zeros add nothing, so the digit sum in base 2 simply counts the 1s. The program on this card peels the digits off from the right, one remainder at a time, and prints a row for each: the digits 0, 0, 1, 0, 0, 1, 1 and the running sum 3.

In symbols: 100 = 1 × 2<sup>6</sup> + 1 × 2<sup>5</sup> + 0 × 2<sup>4</sup> + 0 × 2<sup>3</sup> + 1 × 2<sup>2</sup> + 0 × 2<sup>1</sup> + 0 × 2<sup>0</sup>, and 1 + 1 + 1 = 3.
:::

@@problem 14 476 complement "Number Complement" "Flip the bits of the number, but only the bits that belong to it." stands=ax:basetwo,ax:bitwise,ax:fixedwidth,ax:repeat

::: guess title="Flip the bits"
The number 8 is 1000 in binary. Flip each of its four bits, turning 0 into 1 and 1 into 0. Zeros in front of the number are not flipped. What number do you get?<br>
(a) 0<br>
(b) 7<br>
(c) 15<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**The task.** Write a positive whole number in binary and flip every bit: each 0 becomes 1 and each 1 becomes 0. The result is the number's *complement*. Only the bits that the number really uses are flipped. The zeros in front of the number are not part of it. The number 5 is 101 in binary, and flipped it is 010, which is 2. The number 10 is 1010, flipped it is 0101, which is 5. The number 7 is 111, flipped it is 000, which is 0. The number 1 gives 0. The input is from 1 up to 2,147,483,647.

**Think first.** To flip a bit is to turn 0 into 1 and 1 into 0. That is exactly what XOR with 1 does (Axiom 18): 0 ^ 1 = 1, 1 ^ 1 = 0, and XOR with 0 leaves a bit alone. So the complement is the number XOR a *mask*, a number with a 1 in every place the number uses and 0 everywhere else. For 101 the mask is 111, which is 7. For 1010 it is 1111, which is 15.

@@fig bitop 5 7 xor 3 | 5 XOR 7. The mask 111 flips all three bits of 101, and the answer is 010, which is 2.

*How to build the mask.* The mask needs one 1 for each bit that the number has. Walk through the number from the right: `rest >> 1` drops the lowest bit (Axiom 18). Each time round, add one more 1 to the mask by sliding the mask left and putting a 1 in the gap: `(mask << 1) | 1`. When nothing of the number is left, the mask is exactly as long as the number.

In symbols: the mask for a number of b bits is 2<sup>b</sup> − 1, a row of b ones, and the complement is num XOR mask. Because the mask is all ones, mask − num gives the same answer: subtracting from a row of ones never needs to borrow (1 − 0 = 1 and 1 − 1 = 0, the same as XOR). For 5: the mask is 7 = 2<sup>3</sup> − 1, and 7 − 5 = 2.

**The code.** The function `maskFor` builds the row of ones, and `findComplement` is one line on top of it. The `show` function prints the numbers in binary next to each other.

```java ex=pr14a
static int maskFor(int num) {                    // a row of ones, as long as num
    int mask = 0;
    int rest = num;
    while (rest > 0) {                           // one round for each bit of num
        mask = (mask << 1) | 1;                  // one more 1 on the right: 1, 11, 111
        rest = rest >> 1;                        // drop num's lowest bit
    }
    return mask;
}

static int findComplement(int num) {
    return num ^ maskFor(num);                   // XOR with ones flips those bits
}

static void show(int num) {
    int mask = maskFor(num);
    int answer = findComplement(num);
    System.out.println(String.format("%10d %10s %10s %10s %10d", num,
            Integer.toBinaryString(num), Integer.toBinaryString(mask),
            Integer.toBinaryString(answer), answer));
}

public static void main(String[] args) {
    System.out.println(String.format("%10s %10s %10s %10s %10s",
            "num", "binary", "mask", "flipped", "answer"));
    int[] tests = {5, 1, 7, 10, 8, 6};
    for (int num : tests) {
        show(num);
    }
    System.out.print("the biggest int, 2147483647, gives ");
    System.out.println(findComplement(2147483647));
}
```
```python ex=pr14a
def mask_for(num):                               # a row of ones, as long as num
    mask = 0
    rest = num
    while rest > 0:                              # one round for each bit of num
        mask = (mask << 1) | 1                   # one more 1 on the right: 1, 11, 111
        rest = rest >> 1                         # drop num's lowest bit
    return mask

def find_complement(num):
    return num ^ mask_for(num)                   # XOR with ones flips those bits

def show(num):
    mask = mask_for(num)
    answer = find_complement(num)
    print(f"{num:10d} {bin(num)[2:]:>10} {bin(mask)[2:]:>10} "
          f"{bin(answer)[2:]:>10} {answer:10d}")

print(f"{'num':>10} {'binary':>10} {'mask':>10} {'flipped':>10} {'answer':>10}")
for num in [5, 1, 7, 10, 8, 6]:
    show(num)
print("the biggest int, 2147483647, gives", find_complement(2147483647))
```

::: newpy
`bin(x)` writes a number as the text `0b101` (for 5), where `0b` only says "binary". The slice `[2:]` cuts those first two characters off. Java's `Integer.toBinaryString(x)` gives the plain `101` at once. The pieces `{... :>10}` in a Python f-string pad a text on the left to ten characters, the same as `%10s` in Java.
:::

**Watch it run.** Take the first row. 5 is 101, the mask is 111, and XOR flips each bit, giving 010, which the table shows as 10 because it leaves out leading zeros. The answer is 2. The row for 7 is all ones, so its complement is 0 (every bit flipped to 0). The row for 8 is a 1 followed by three zeros, so its complement is 111, which is 7. The row for 6 (110) gives 001, which is 1. The last line is the largest `int`: 2,147,483,647 is 31 ones in a row, so its complement is 0.

::: logic
**Why not just write `~num`?** The sign `~` flips *all* the bits of the box, and an `int` has 32 places (Axiom 10). Written as 32 bits, 5 is 29 zeros followed by 101, and `~5` turns all 29 leading zeros into ones as well, so `~5` is −6. The mask is what fences the flip in to the bits that belong to the number. Joined with AND (`~5 & 7`), the extra ones are thrown away, and the answer is right again. Both languages agree:
:::

```java ex=pr14b
int num = 5;
System.out.println("~5     = " + ~num);          // flips all 32 bits
System.out.println("~5 & 7 = " + (~num & 7));    // keep only the 3 low bits
System.out.println("5 ^ 7  = " + (num ^ 7));     // flip only the 3 low bits
```
```python ex=pr14b
num = 5
print("~5     =", ~num)                          # flips every bit
print("~5 & 7 =", ~num & 7)                      # keep only the 3 low bits
print("5 ^ 7  =", num ^ 7)                       # flip only the 3 low bits
```

**What it costs.** One round for each bit of the number: at most 31 for a positive `int`. The number of bits of n is about log<sub>2</sub> n + 1 (maths shelf card M2).

In symbols: rounds = the number of bits of n.

::: breaks
**Building the mask by doubling.** There is another way to find the mask: double a number `bit` from 1 until it is bigger than `num`, and then use `bit - 1`. For 5 it works: `bit` goes 1, 2, 4, 8, and 8 − 1 = 7. For a number of 1,073,741,824 (2<sup>30</sup>) or more, which is the whole upper half of the range, it never finishes: to get above such a number `bit` would have to reach 2<sup>31</sup>, and that does not fit in an `int`. Before it gets there, it wheels round the clock of Axiom 10. Here are the last rounds for the biggest `int`, 2,147,483,647 (I stopped the loop at round 34 on purpose, and print only from round 29):
:::

```java ex=pr14c
int num = 2147483647;                            // the biggest int
int bit = 1;
int count = 0;
while (bit <= num && count < 34) {               // count < 34: only so we can look
    bit = bit * 2;                               // double the number
    count++;
    if (count >= 29) {
        System.out.println("round " + count + ": bit = " + bit);
    }
}
System.out.println("stopped after " + count + " rounds");
```
```python ex=pr14c diff
num = 2147483647                                 # the biggest int
bit = 1
count = 0
while bit <= num and count < 34:                 # count < 34: only so we can look
    bit = bit * 2                                # double the number
    count += 1
    if count >= 29:
        print("round " + str(count) + ": bit = " + str(bit))
print("stopped after " + str(count) + " rounds")
```

In Java `bit` reaches 1,073,741,824 (2<sup>30</sup>) in round 30. The next doubling lands on −2,147,483,648, because one more than the biggest `int` becomes the smallest (Axiom 10). After that comes 0, and 0 doubled is 0 for ever. Every one of those values is `<= num`, so the loop condition never turns false, and the real loop would never end. Python's whole numbers do not wrap: `bit` simply passes `num` in round 31 and the loop ends. So the same code is fine in one language and hangs in the other, and not only for this one number. I tried the two numbers on either side of the line: 1,073,741,823 ends after 30 rounds, and 1,073,741,824 never ends.

The shifting loop in `maskFor` cannot do this. It takes bits *off* `rest`, so it only ever makes numbers smaller, and it builds the mask one bit at a time, up to a row of ones that fits.

::: later
**Layer 1 blocks "Binary doubling", "Lowest set bit trick" and "Power of two check"** are the tools of Problems 15 to 19, in the next edition. The walk `rest >> 1`, which drops one bit at a time, is also one way that Problem 16 (*Number of 1 Bits*) counts the ones.
:::

::: try
Flip only the lowest 8 bits of a number, leading zeros included, so that 5 becomes 250 (which is 11111010). Which mask do you need, and does it depend on the number?
:::

```java ex=pr14z hidden
static int maskFor(int num) {
    int mask = 0;
    int rest = num;
    while (rest > 0) {
        mask = (mask << 1) | 1;
        rest = rest >> 1;
    }
    return mask;
}

static int findComplement(int num) {
    return num ^ maskFor(num);
}

static String flip(int num) {                    // reference: flip the written bits
    String bits = Integer.toBinaryString(num);
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < bits.length(); i++) {
        out.append(bits.charAt(i) == '0' ? '1' : '0');
    }
    return out.toString();
}

public static void main(String[] args) {
    boolean ok = true;
    for (int num = 1; num <= 100000; num++) {
        ok = ok && findComplement(num) == Integer.parseInt(flip(num), 2);
        ok = ok && findComplement(num) == maskFor(num) - num;
    }
    int[] edges = {2147483647, 1073741824, 1073741823, 2147483646, 2, 3, 4};
    for (int num : edges) {
        ok = ok && findComplement(num) == Integer.parseInt(flip(num), 2);
    }
    ok = ok && findComplement(5) == 2 && findComplement(1) == 0 && findComplement(10) == 5;
    ok = ok && findComplement(7) == 0 && findComplement(2147483647) == 0;
    ok = ok && ~5 == -6 && (~5 & 7) == 2;
    System.out.println(ok ? "OK" : "FAILED");
}
```
```python ex=pr14z hidden
def mask_for(num):
    mask = 0
    rest = num
    while rest > 0:
        mask = (mask << 1) | 1
        rest = rest >> 1
    return mask

def find_complement(num):
    return num ^ mask_for(num)

def flip(num):                                   # reference: flip the written bits
    return "".join("1" if bit == "0" else "0" for bit in bin(num)[2:])

ok = True
for num in range(1, 100001):
    ok = ok and find_complement(num) == int(flip(num), 2)
    ok = ok and find_complement(num) == mask_for(num) - num
for num in [2147483647, 1073741824, 1073741823, 2147483646, 2, 3, 4]:
    ok = ok and find_complement(num) == int(flip(num), 2)
ok = ok and find_complement(5) == 2 and find_complement(1) == 0 and find_complement(10) == 5
ok = ok and find_complement(7) == 0 and find_complement(2147483647) == 0
ok = ok and ~5 == -6 and (~5 & 7) == 2
print("OK" if ok else "FAILED")
```

::: answer
**(b), 7.** Flipping 1000 gives 0111, which is 7. The number to XOR with 8 is a mask of four 1s, 1111 = 15, because XOR with a 1 flips a bit (Axiom 17). The table on this card has a row for 8: its binary form 1000, the mask 1111, the flipped bits 111 and the answer 7.

In symbols: 8 XOR 15 = 1000 XOR 1111 = 0111 = 7.
:::
