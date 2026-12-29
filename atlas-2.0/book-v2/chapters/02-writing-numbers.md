<!-- V4 · 2026-12-28 20:29 CST -->
@@part writing "How numbers are written" blue

Numbers on paper, numbers in a computer and letters in a computer all use one trick: a row of boxes, where the *place* of a box tells you what it is worth. Five ideas: places, base two, boxes of a fixed size, numbers with a floating point, and letters as numbers.

@@axiom 8 positional "Positional notation" I-L0018 "A digit is worth more or less depending on the place it stands in."

::: guess title="Pick one"
In Java people sometimes write a number with a leading zero, as in a date or a ZIP code. What does `System.out.println(010)` print?<br>
(a) 10<br>
(b) 8<br>
(c) an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** In the number 305 the digit 3 is worth 300, because it stands in the hundreds place. The digit 5 is worth just 5, because it stands in the ones place. The 0 holds the tens place open, so the 3 stays where it is. Move the digits around and you get a different number: 503 is not 305.

In symbols: 305 = 3 × 100 + 0 × 10 + 5 × 1 = 3 × 10<sup>2</sup> + 0 × 10<sup>1</sup> + 5 × 10<sup>0</sup>.

In words: each place is worth ten times the place on its right. The places are numbered from the right, starting at 0 (Axiom 3): ones are place 0, tens are place 1, hundreds are place 2.

@@fig places 10 3 0 5 | The number 305 as three boxes. Each digit is multiplied by the weight of its place, and the products are added.

**Why is 10<sup>0</sup> equal to 1?** Each step to the left multiplies the weight by 10, so each step to the right divides it by 10. Start at 100, step right to 10, step right again and you get 10 ÷ 10 = 1. So the ones place is worth 1.

In symbols: 10<sup>2</sup> = 100, 10<sup>1</sup> = 10, 10<sup>0</sup> = 10 ÷ 10 = 1. In general b<sup>0</sup> = 1 for every base b.

**Other bases.** Ten is a choice (we have ten fingers). Any whole number b of 2 or more can be the base. Then the weights are powers of b, and the digits run from 0 up to b − 1.

In symbols: a number with digits d<sub>n</sub> … d<sub>1</sub> d<sub>0</sub> in base b is worth d<sub>n</sub> × b<sup>n</sup> + … + d<sub>1</sub> × b<sup>1</sup> + d<sub>0</sub> × b<sup>0</sup>. With the sum sign: Σ<sub>i=0</sub><sup>n</sup> d<sub>i</sub> × b<sup>i</sup>.

**Taking a number apart.** The last digit is what is left over when you divide by ten, and what is left of the number is the quotient (Axiom 7). So `%` and `/` peel the digits off, one at a time, from the right.

In symbols: 345 mod 10 = 5 and 345 ÷ 10 = 34. Then 34 mod 10 = 4 and 34 ÷ 10 = 3. Then 3 mod 10 = 3.

Read `n = n / 10` as: work out n ÷ 10, then put the answer back into the box called n.

```java ex=pos1
int n = 345;
int ones = n % 10;                       // the last digit: 5
n = n / 10;                              // drop that digit: n is now 34
int tens = n % 10;                       // 4
n = n / 10;                              // n is now 3
int hundreds = n % 10;                   // 3
System.out.println(hundreds + " hundreds, " + tens + " tens, " + ones + " ones");
```
```python ex=pos1
n = 345
ones = n % 10                            # the last digit: 5
n = n // 10                              # drop that digit: n is now 34
tens = n % 10                            # 4
n = n // 10                              # n is now 3
hundreds = n % 10                        # 3
print(hundreds, "hundreds,", tens, "tens,", ones, "ones")
```

**Putting a number together.** Going the other way, multiply each digit by its weight and add (Axioms 4 and 1).

```java ex=pos2
int hundreds = 3;
int tens = 4;
int ones = 5;
int n = hundreds * 100 + tens * 10 + ones;     // weight each digit, then add
System.out.println(n);
```
```python ex=pos2
hundreds = 3
tens = 4
ones = 5
n = hundreds * 100 + tens * 10 + ones          # weight each digit, then add
print(n)
```

::: fact
**Java reads a leading zero as base eight.** You can write numbers in other bases right in the code. In Java `0x` starts base sixteen, `0b` starts base two, and a plain leading `0` starts base eight, so `010` is *eight*, not ten. Python spells base eight `0o10`, and it refuses `010` altogether.
:::

```java ex=pos3
System.out.println(010);                 // base eight: 1 x 8 + 0 = 8
System.out.println(0x1F);                // base sixteen: 1 x 16 + 15 = 31
System.out.println(0b101);               // base two: 1 x 4 + 0 x 2 + 1 = 5
```
```python ex=pos3
print(0o10)                              # base eight: 1 x 8 + 0 = 8
print(0x1F)                              # base sixteen: 1 x 16 + 15 = 31
print(0b101)                             # base two: 1 x 4 + 0 x 2 + 1 = 5
```

```java ex=poscheck hidden
boolean ok = (010 == 8) && (0x1F == 31) && (0b101 == 5) && (345 % 10 == 5)
    && (345 / 10 == 34) && (34 % 10 == 4) && (34 / 10 == 3);
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=poscheck hidden
try:
    compile("010", "source", "eval")
    syntax_error = False
except SyntaxError:
    syntax_error = True
ok = syntax_error and 0o10 == 8 and 345 % 10 == 5 and 345 // 10 == 34
print("OK" if ok else "WRONG")
```

::: story label=documented src=ifrah
Scribes in Babylon wrote numbers with places worth powers of *sixty*, some 3,500 to 4,000 years ago. We still count minutes and seconds in sixties. Our own ten digits, with a real zero to hold an empty place, came from India and reached Europe through Arabic books. Georges Ifrah's history of numbers tells both stories.
:::

::: breaks
**Count the places from 0, and from the right.** A three-digit number such as 100 has its top place at 10<sup>2</sup>, not 10<sup>3</sup>.

In symbols: a number with n digits has its top place at b<sup>n−1</sup>. So 100 has 3 digits and its top weight is 10<sup>2</sup> = 100. Being out by one here is the oldest mistake with places.
:::

::: answer
**(b).** In Java a leading 0 means base eight, so `010` is 1 × 8 + 0 = 8. The program on this card prints the three kinds of prefix, `010`, `0x1F` and `0b101`, as 8, 31 and 5. Python refuses a bare `010` and writes base eight as `0o10`.

In symbols: 010 in base eight = 1 × 8 + 0 × 1 = 8.
:::

@@axiom 9 basetwo "Base two" - "Write numbers with only two digits, 0 and 1: the way a row of switches counts."

::: guess title="Guess first"
A row of 10 switches, each one either on or off. How many different patterns can the row show? Write your number: <span class="blank">&nbsp;</span>
:::

::: fact title="Fact · in everyday life, numbers are written in base ten"
Prices, ages, distances, phone numbers, page numbers and scores all use the ten digits 0 to 9. Even clocks and calendars do. Their *units* roll over at 60, 24, 7 and 12, but the number you write for each, such as 45 minutes or 17 March, is written in base ten. A **base** is only a choice of how to *write* a number. It never changes the number itself: 4207 apples are 4207 apples however the 4207 is written. Base two is the machine's choice, not ours.
:::

**What it is.** Base two writes every number with just two digits, 0 and 1. The weights are the powers of two: 1, 2, 4, 8, 16 and so on. Each digit is a *bit*, short for *binary digit*. A bit fits a switch: off is 0 and on is 1. That is why a computer, which is built of billions of tiny switches, counts in base two.

In symbols: 1011<sub>2</sub> = 1 × 2<sup>3</sup> + 0 × 2<sup>2</sup> + 1 × 2<sup>1</sup> + 1 × 2<sup>0</sup> = 8 + 0 + 2 + 1 = 11. The small 2 after the number says which base it is written in.

@@fig places 2 1 0 1 1 | The number 1011 in base two is 11. The weights are 8, 4, 2 and 1.

To read a binary number, add up the weights of the places that hold a 1, and ignore the 0s.

**The powers of two, up to 2<sup>10</sup>.** Start at 1 and keep doubling. These numbers turn up all over computing, so it pays to know them by heart.

@@fig pow2 10 | The powers of two from 2<sup>0</sup> to 2<sup>10</sup>. Each one is double the one before.

In symbols: 2<sup>10</sup> = 1,024. That is very nearly a thousand, and it is the most useful number in computing.

**Where kilo, mega and giga come from.** Ten steps of doubling is about a thousand. Twenty steps is about a million. Thirty steps is about a billion. Computer memory is counted in these sizes. A *byte* is 8 bits, which is 2<sup>8</sup> = 256 different patterns.

| name | in bytes | as a power of two | roughly |
|:--|--:|:--:|:--|
| kibibyte (KiB) | 1,024 | 2<sup>10</sup> | a thousand |
| mebibyte (MiB) | 1,048,576 | 2<sup>20</sup> | a million |
| gibibyte (GiB) | 1,073,741,824 | 2<sup>30</sup> | a billion |

In symbols: 2<sup>10</sup> = 1,024 ≈ 10<sup>3</sup>, 2<sup>20</sup> = 1,048,576 ≈ 10<sup>6</sup>, 2<sup>30</sup> = 1,073,741,824 ≈ 10<sup>9</sup>.

**n bits tell apart 2<sup>n</sup> things.** One bit tells apart 2 things (yes or no). Two bits tell apart 4. Each extra bit doubles the number of patterns.

In symbols: n bits give 2<sup>n</sup> patterns. 1 bit: 2. 2 bits: 4. 3 bits: 8. 8 bits: 256. 10 bits: 1,024.

**Ten yes-or-no questions find any number from 1 to 1,000.** Ask "is it more than 500?", then halve what is left, again and again. Each answer is one bit.

In symbols: the choices shrink 1000, 500, 250, 125, 63, 32, 16, 8, 4, 2, 1. That is 10 halvings. And 2<sup>10</sup> = 1,024 is at least 1,000, while 2<sup>9</sup> = 512 is not.

Here are the doublings as a program. The loop repeats its lines once for each k from 0 to 10.

::: newjava
`for (int k = 0; k <= 10; k++) { ... }` repeats the lines inside the braces once for each value of k, from 0 up to 10. The part `k++` means "add 1 to k". Axiom 20 explains loops properly. Python writes it `for k in range(11):`, where `range(11)` means 0 up to, but not including, 11 (the rule from Axiom 3).
:::

```java ex=two1
int power = 1;                               // 2 to the power 0
for (int k = 0; k <= 10; k++) {              // k is 0, then 1, then 2, ... then 10
    System.out.println("2^" + k + " = " + power);
    power = power * 2;                       // double it for the next round
}
```
```python ex=two1
power = 1                                    # 2 to the power 0
for k in range(11):                          # k is 0, then 1, then 2, ... then 10
    print("2^" + str(k), "=", power)
    power = power * 2                        # double it for the next round
```

**One number, three ways of writing it.** The number of apples in a crate stays the same when you change the base. Only the digits change. Here is one number in the three bases that a programmer meets most.

In symbols: 4207<sub>10</sub> = 1000001101111<sub>2</sub> = 106F<sub>16</sub>. The small number after each one says which base it is written in.

| written in | digits | how the places add up |
|:--|:--|:--|
| base ten | 4207 | 4 × 1000 + 2 × 100 + 0 × 10 + 7 |
| base two | 1000001101111 | 4096 + 64 + 32 + 8 + 4 + 2 + 1 |
| base sixteen | 106F | 1 × 4096 + 0 × 256 + 6 × 16 + 15 |

**The computer keeps base two inside and shows base ten outside.** Its memory is made of switches, so inside the machine every number is a row of bits. Yet you type 4207 and you read 4208. A program converts at the two edges and nowhere else. On the way in, the characters you typed (Axiom 12) become a number; Layer 1 shows how, in *Assemble from digits*. On the way out, the number is cut back into digits that become characters again; Layer 1 shows that too, in *Digit extraction*.

@@fig journey 4207 1 | A number's trip through a program. Base ten is only the edge, the keys and the screen. Everything in between is bits.

In symbols: the machine does 1000001101111<sub>2</sub> + 1<sub>2</sub> = 1000001110000<sub>2</sub>, and the person sees 4207 + 1 = 4208.

Now moving between the everyday way of writing a number and base two, in code.

::: newjava
`Integer.toBinaryString(n)` returns the bits of `n` as text, with no leading zeros. `Integer.parseInt(text, 2)` reads text as a number written in base 2. `Integer.toHexString(n)` gives base sixteen. Python: `format(n, "b")` and `format(n, "x")` give the text, and `int(text, 2)` reads it. Python's `bin(n)` also works but adds the prefix `0b`.
:::

```java ex=two2
int n = 11;
System.out.println(Integer.toBinaryString(n));      // 11 written in base two
System.out.println(Integer.parseInt("1011", 2));    // the text 1011 read as base two
System.out.println(Integer.toHexString(255));       // 255 written in base sixteen
```
```python ex=two2
n = 11
print(format(n, "b"))                        # 11 written in base two
print(int("1011", 2))                        # the text 1011 read as base two
print(format(255, "x"))                      # 255 written in base sixteen
```

**Base sixteen is shorthand for base two.** Since 16 = 2<sup>4</sup>, one base-sixteen digit stands for exactly four bits. The digits are 0 to 9, then A to F for 10 to 15. Programmers use it for colours and memory addresses.

In symbols: FF<sub>16</sub> = 15 × 16 + 15 = 255 = 1111 1111<sub>2</sub>.

::: fact
**KB, MB and GB can mean two different things.** The units KiB, MiB and GiB (with the "i") are powers of two: 1 GiB is 1,073,741,824 bytes. The units kB, MB and GB are powers of ten: 1 GB is 1,000,000,000 bytes. Disk makers use the power-of-ten units, and some operating systems show the power-of-two size under the same short name. So a "500 GB" drive can show up as about 465.7 GiB.
:::

::: story label=documented src=leibniz
In 1703 Gottfried Leibniz published an explanation of counting and calculating with only the digits 0 and 1, showing that adding and multiplying are simple in base two. He worked with pen and paper. Machines built from switches made the idea pay more than two centuries later.
:::

::: breaks
**A thousand and 1,024 are not the same.** The gap grows with each step.

In symbols: 2<sup>10</sup> ÷ 10<sup>3</sup> = 1.024 (2.4 percent more), 2<sup>20</sup> ÷ 10<sup>6</sup> = 1.048576 (4.9 percent more), 2<sup>30</sup> ÷ 10<sup>9</sup> = 1.073741824 (7.4 percent more). Count with the wrong one and a gigabyte is out by almost a tenth.
:::

```java ex=twocheck hidden
boolean ok = (Integer.toBinaryString(11).equals("1011")) && (Integer.parseInt("1011", 2) == 11)
    && (Integer.toHexString(255).equals("ff")) && (0xFF == 255) && (1 << 10 == 1024)
    && (Math.abs(500e9 / 1073741824.0 - 465.66) < 0.01)
    && (1024.0 / 1000 == 1.024) && (1073741824.0 / 1e9 == 1.073741824)
    && Integer.toBinaryString(4207).equals("1000001101111") && Integer.toHexString(4207).equals("106f")
    && Integer.toBinaryString(4208).equals("1000001110000")
    && (4096 + 64 + 32 + 8 + 4 + 2 + 1 == 4207) && (1 * 4096 + 0 * 256 + 6 * 16 + 15 == 4207)
    && (Integer.parseInt("1000001101111", 2) + 1 == 4208);
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=twocheck hidden
halves, x = 0, 1000
while x > 1:
    x = (x + 1) // 2
    halves += 1
ok = (format(11, "b") == "1011" and int("1011", 2) == 11 and format(255, "x") == "ff"
      and halves == 10 and 2 ** 10 >= 1000 > 2 ** 9 and abs(500e9 / 2 ** 30 - 465.66) < 0.01
      and 2 ** 10 / 10 ** 3 == 1.024 and 2 ** 30 / 10 ** 9 == 1.073741824
      and format(4207, "b") == "1000001101111" and format(4207, "x") == "106f"
      and format(4208, "b") == "1000001110000"
      and 4096 + 64 + 32 + 8 + 4 + 2 + 1 == 4207 and 1 * 4096 + 0 * 256 + 6 * 16 + 15 == 4207
      and int("1000001101111", 2) + 1 == 4208)
print("OK" if ok else "WRONG")
```

::: answer
**1,024.** Each switch doubles the count: 2 patterns for one switch, 4 for two, 8 for three, and so on. The first program on this card prints the whole doubling table, down to `2^10 = 1024`. This is why the "kilo" of computer memory has meant 1,024 and not 1,000 (see the Fact box about KB, MB and GB).

In symbols: 2 × 2 × … × 2 (ten twos) = 2<sup>10</sup> = 1,024.
:::

@@axiom 10 fixedwidth "Fixed-width integer" I-L0006 "A whole number lives in a box of a fixed size, so it can run out of room."

::: guess title="Spot the slip"
To find the middle of two numbers, a Java programmer writes `(lo + hi) / 2`. Take lo = 1,500,000,000 and hi = 2,000,000,000, both of which fit in an `int`. What does the line give?<br>
(a) 1750000000<br>
(b) a number below zero<br>
(c) 2000000000<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A computer keeps a whole number in a box with a fixed number of bits. A box of n bits has 2<sup>n</sup> patterns (Axiom 9), so it can tell apart at most 2<sup>n</sup> different numbers. Go past the last one and the count starts again from the other end. It does not stop, and it does not warn you.

In symbols: n bits hold 2<sup>n</sup> numbers. So 8 bits hold 2<sup>8</sup> = 256 numbers, and 32 bits hold 2<sup>32</sup> = 4,294,967,296.

**Wrapping, for numbers with no sign.** If the box only holds 0 and up, the numbers go round like the wheels of a car's odometer. A three-wheel odometer shows 999, and one more click makes it 000. The box fills up and the count rolls over to zero.

In symbols: (999 + 1) mod 10<sup>3</sup> = 0. For an 8-bit box: (255 + 1) mod 2<sup>8</sup> = 0.

**Wrapping, for numbers with a sign.** Java's `int` also needs negative numbers, so it splits the patterns in half. The first half stands for 0 and up. The second half stands for the negatives. Picture a dial marked in degrees. Turn one degree further than 179 and you face the same way as 180, so a dial that runs from −180 to 179 calls it −180. The numbers sit on a circle, with a seam in it. Crossing the seam takes you from the biggest number to the smallest.

@@fig wheel 3 | A box of 3 bits has 8 patterns. Read as signed numbers they run from −4 to 3. One more than 3 lands on −4: that is the seam.

In symbols: a box of n bits holds the numbers from −2<sup>n−1</sup> up to 2<sup>n−1</sup> − 1. A pattern that reads as p (an ordinary 0-and-up number) stands for p when p < 2<sup>n−1</sup>, and for p − 2<sup>n</sup> otherwise.

For 3 bits that is −4 up to 3. The pattern 100 reads as p = 4, which is not below 4, so it stands for 4 − 8 = −4.

**One more than the largest becomes the smallest.** The largest number is 2<sup>n−1</sup> − 1. Add 1 and you reach 2<sup>n−1</sup>, which reads as 2<sup>n−1</sup> − 2<sup>n</sup> = −2<sup>n−1</sup>. That is the smallest number.

In symbols: for a 32-bit box, 2<sup>31</sup> reads as 2<sup>31</sup> − 2<sup>32</sup> = −2<sup>31</sup>. That is the jump from 2,147,483,647 to −2,147,483,648.

Here are three Java boxes of different sizes, each given one more than its largest number. The Python version shows the same arithmetic as a formula.

::: newjava
`(byte) x` is a *cast*. It squeezes the number `x` into a `byte` box by keeping only the lowest 8 bits. `(short)` does the same for 16 bits. Python has no such boxes, so the Python code uses a small recipe called `wrap` that does the same job with the formula below. (`def` defines a recipe with a name: Axiom 22.)
:::

In symbols: wrap(x) = ((x + 2<sup>n−1</sup>) mod 2<sup>n</sup>) − 2<sup>n−1</sup>.

```java ex=fw1
byte b = 127;                                // the largest byte (8 bits)
b = (byte) (b + 1);                          // add 1, then squeeze back into a byte
System.out.println("byte:  127 + 1 = " + b);
short s = 32767;                             // the largest short (16 bits)
s = (short) (s + 1);
System.out.println("short: 32767 + 1 = " + s);
int i = 2147483647;                          // the largest int (32 bits)
i = i + 1;
System.out.println("int:   2147483647 + 1 = " + i);
```
```python ex=fw1
def wrap(x, bits):                           # squeeze x into a signed box of that size
    half = 2 ** (bits - 1)
    return (x + half) % (2 * half) - half

print("byte:  127 + 1 =", wrap(127 + 1, 8))
print("short: 32767 + 1 =", wrap(32767 + 1, 16))
print("int:   2147483647 + 1 =", wrap(2147483647 + 1, 32))
```

Java has four whole-number boxes. Python's formula for the range gives the same numbers.

```java ex=fw2
System.out.println("byte : " + Byte.MIN_VALUE + " to " + Byte.MAX_VALUE);
System.out.println("short: " + Short.MIN_VALUE + " to " + Short.MAX_VALUE);
System.out.println("int  : " + Integer.MIN_VALUE + " to " + Integer.MAX_VALUE);
System.out.println("long : " + Long.MIN_VALUE + " to " + Long.MAX_VALUE);
```
```python ex=fw2
for name, bits in (("byte ", 8), ("short", 16), ("int  ", 32), ("long ", 64)):
    print(name + ":", -2 ** (bits - 1), "to", 2 ** (bits - 1) - 1)
```

::: fact
**Python integers have no box size.** A Python `int` grows as large as memory allows, so `2147483647 + 1` is simply 2147483648. Java's `int` has 32 bits and its `long` has 64, and both wrap. Moving between the two languages, this is the biggest surprise. Use the `wrap` formula to see what Java would do.
:::

**The rules of arithmetic still hold on the wheel.** Wrapping is just arithmetic on a clock with 2<sup>32</sup> hours. The laws of Axioms 5 and 6 still work there. What is lost is only the *meaning* of the answer as an ordinary number.

```java ex=fw5 diff
int a = 123456789;
int b = 987654321;
int c = 555555555;
System.out.println(a * (b + c));             // add first, then multiply
System.out.println(a * b + a * c);           // multiply first, then add
```
```python ex=fw5 diff
a = 123456789
b = 987654321
c = 555555555
print(a * (b + c))                           # add first, then multiply
print(a * b + a * c)                         # multiply first, then add
```

Both lines of each program agree with each other, which is the distributive law at work. The two languages print different numbers because Java wrapped the true answer into its box.

::: newjava
`Math.addExact(a, b)` adds two `int`s but, instead of wrapping, throws an `ArithmeticException` when the answer does not fit. `Math.multiplyExact` does the same for multiplying, and `Math.toIntExact(x)` squeezes a `long` into an `int` the same careful way. Python never needs them.
:::

```java ex=fw4 diff
try {
    System.out.println(Math.addExact(2147483647, 1));   // complains on overflow
} catch (ArithmeticException e) {
    System.out.println("Java says: " + e.getMessage());
}
```
```python ex=fw4 diff
print(2147483647 + 1)                        # nothing to complain about: it just grows
```

```java ex=fwcheck hidden
boolean ok = ((int) 190519736044048164L == -979677404)
    && ((short) 40000 == -25536) && ((byte) 200 == -56) && ((int) 3_000_000_000L == -1294967296)
    && (Math.abs(Math.pow(2, 31) / 100 / 86400 - 248.55) < 0.01)
    && ((1_500_000_000 + 2_000_000_000) / 2 == -397483648);
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=fwcheck hidden
def wrap(x, bits):
    half = 2 ** (bits - 1)
    return (x + half) % (2 * half) - half
a, b, c = 123456789, 987654321, 555555555
ok = (wrap(a * (b + c), 32) == -979677404 and a * (b + c) == a * b + a * c
      and wrap(40000, 16) == -25536 and wrap(200, 8) == -56 and wrap(3_000_000_000, 32) == -1294967296
      and abs(2 ** 31 / 100 / 86400 - 248.55) < 0.01 and wrap(1_500_000_000 + 2_000_000_000, 32) // 2 == -397483648)
print("OK" if ok else "WRONG")
```

::: story label=documented src=ariane
On 4 June 1996 the first Ariane 5 rocket flew for about forty seconds, then turned off course and broke up. The inquiry traced it to a few lines reused from the smaller Ariane 4. A number tied to the rocket's sideways speed was held as a 64-bit decimal, and it was converted into a signed 16-bit whole number, whose largest value is 32,767. Ariane 5 flew faster than Ariane 4, so the number grew past 32,767. The conversion was not protected, the guidance computer stopped, and its identical twin, running the same code, stopped for the same reason.

In symbols: a 16-bit box holds −2<sup>15</sup> = −32,768 up to 2<sup>15</sup> − 1 = 32,767. Anything bigger does not fit.
:::

::: breaks
**Midpoints.** To find the middle of lo and hi, the obvious line `(lo + hi) / 2` adds first, so the sum can pass the largest `int` before it is halved. In 2006 Joshua Bloch described this very slip in a widely used binary search that had been in the Java library for years. The fix adds half the gap instead, and never goes past hi.

In symbols: lo + (hi − lo) ÷ 2 is the same number as (lo + hi) ÷ 2, but every step stays between lo and hi.
:::

```java ex=fw3 diff
int lo = 1_500_000_000;                      // underscores just ease reading
int hi = 2_000_000_000;
int broken = (lo + hi) / 2;                  // lo + hi is 3.5 billion: wraps first
int safe = lo + (hi - lo) / 2;               // never goes past hi
System.out.println("(lo + hi) / 2      = " + broken);
System.out.println("lo + (hi - lo) / 2 = " + safe);
```
```python ex=fw3 diff
lo = 1_500_000_000                           # underscores just ease reading
hi = 2_000_000_000
broken = (lo + hi) // 2                      # Python does not wrap, so this is fine
safe = lo + (hi - lo) // 2
print("(lo + hi) / 2      =", broken)
print("lo + (hi - lo) / 2 =", safe)
```

::: breaks
**Counters that never stop.** In 2015 the US aviation regulator ordered operators of the Boeing 787 to switch the aircraft's power systems off and on before 248 days of continuous running, because an internal counter would overflow (Airworthiness Directive 2015-09-07).

In symbols: 2<sup>31</sup> hundredths of a second = 2<sup>31</sup> ÷ 100 ÷ 86,400 days ≈ 248.55 days. The directive does not give the size of the counter. This sum only shows that a 32-bit counter ticking every hundredth of a second would run out at about that time.
:::

::: answer
**(b).** The sum lo + hi is 3,500,000,000, which is past the top of an `int` (2,147,483,647), so it wraps round to a negative number before the halving. The midpoint program on this card prints `-397483648` for Java. Python, whose whole numbers never wrap, prints 1750000000. The safe line is `lo + (hi - lo) / 2`, which never builds the big sum.
:::

@@axiom 11 floatnum "Floating-point number" I-L0007 "A number with a decimal point, kept as a few digits and a scale, so it is close but not exact."

::: guess title="Bigger or smaller?"
The decimal 0.1 cannot be kept exactly in a computer's box of bits, so the machine keeps a close neighbour. Ask it to print every digit of the number it really keeps for 0.1. Is that number exactly 0.1, a little above it, or a little below it?<br>
(a) exactly 0.1<br>
(b) a little above<br>
(c) a little below<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A whole number only needs a box of bits (Axiom 10). A number with a decimal point, such as 3.14, needs more. It has to say *which digits* and *where the point goes*. A computer keeps both, like scientific notation: a short list of digits (the *significand*) and a scale (the *exponent*). The point "floats" as the exponent changes.

In symbols: x = ± m × 2<sup>e</sup>. For example 6.5 = 1.625 × 2<sup>2</sup>, with m = 1.625 and e = 2. The part m has a fixed number of bits, so only that many digits are exact.

Java's `double` keeps 53 bits for m, which is about 15 or 16 decimal digits. Java's `float` keeps 24 bits, about 7 digits. Python's `float` is the same as Java's `double`.

**Why 0.1 is not exact.** In base ten, one third never ends: 0.3333… In base two, one tenth never ends either. The block 0011 repeats for ever, so the box has to cut it off.

In symbols: 0.1 = 0.0001100110011…<sub>2</sub>, with the block 1100 repeating. The stored number is a tiny bit different from 0.1.

::: newjava
`new java.math.BigDecimal(0.1)` makes an exact decimal copy of whatever number the `double` really holds, so printing it shows every digit. Python's `Decimal(0.1)` (from the `decimal` module) does the same.
:::

```java ex=fp1
System.out.println(new java.math.BigDecimal(0.1));   // the exact number the box holds
System.out.println(0.1 + 0.2);                       // two tiny errors add up
```
```python ex=fp1
from decimal import Decimal
print(Decimal(0.1))                          # the exact number the box holds
print(0.1 + 0.2)                             # two tiny errors add up
```

So 0.1 + 0.2 is not exactly 0.3. The difference is tiny, but it means two decimals that *should* be equal can differ in the last place.

::: newjava
`String.format("%.3e", x)` turns the number `x` into text in scientific form, with 3 digits after the point. Later we also use `"%.2f"`, which means two digits after the point. Python does the same with `f"{x:.3e}"` and `f"{x:.2f}"`: an `f` before the quotes lets you put a value inside curly braces.
:::

```java ex=fp2
double sum = 0.1 + 0.2;
double gap = sum - 0.3;                              // not exactly zero!
System.out.println(String.format("%.3e", gap));      // the leftover, in scientific form
```
```python ex=fp2
total = 0.1 + 0.2
gap = total - 0.3                            # not exactly zero!
print(f"{gap:.3e}")                          # the leftover, in scientific form
```

So never test decimals with plain equality. Ask whether the gap is smaller than a tolerance you can live with (Axiom 13).

In symbols: instead of a = b, test |a − b| < ε, where ε is a small number such as 10<sup>−9</sup>.

**A whole number goes into a decimal box.** Every `int` fits exactly inside a `double`, because 32 bits fit inside 53. Java does the change for you when you mix the two. This is called *widening*. (Java also uses the word *boxing* for something else: turning an `int` into an `Integer` object. We meet that one in the interlude on containers.)

```java ex=fp3
int whole = 7;
double wide = whole;                         // fits exactly: Java widens it for you
System.out.println(wide);                    // 7.0
System.out.println(whole / 2);               // two whole numbers: whole-number division
System.out.println(whole / 2.0);             // one decimal: the 7 is widened first
```
```python ex=fp3
whole = 7
wide = float(whole)                          # Python changes it when you ask
print(wide)                                  # 7.0
print(whole // 2)                            # whole-number division
print(whole / 2)                             # Python's / always gives a decimal
```

Widening is not always perfect. A `float` has 24 bits, so above 2<sup>24</sup> = 16,777,216 it can no longer hold every whole number: 16,777,217 becomes 16,777,216. A `double` does the same above 2<sup>53</sup>.

In symbols: 2<sup>53</sup> = 9,007,199,254,740,992. Above this number a `double` skips every other whole number.

```java ex=fp4
long big = 9007199254740993L;                // 2^53 + 1
double d = big;                              // widen to a double
System.out.println((long) d);                // the 1 is lost
```
```python ex=fp4
big = 9007199254740993                       # 2^53 + 1
d = float(big)                               # widen to a float
print(int(d))                                # the 1 is lost
```

**A decimal goes into a whole-number box.** Here is the opposite problem, and it is the one to picture with boxes and squares. A whole-number box holds *whole squares* only. The number 3.99 is three whole squares and 99 hundredths of a fourth one. Push it into a whole-number box with `(int)` and the box keeps three whole squares and drops the rest. It *cuts off*. It does not round.

@@fig squares 3.99 | A whole-number box keeps whole squares only. The 0.99 of a fourth square does not fit and is dropped.

In symbols: (int) 3.99 = 3 and (int) −3.99 = −3. The cut always goes toward zero. Rounding 3.99 to the nearest whole number would give 4 instead.

Java will not do this behind your back. It stops the program from compiling and tells you that some of the number would be lost. Python has no whole-number box for a name, so it raises no complaint.

```java ex=fp5 expect=compile-error diff
int boxes = 3.99;                            // a decimal into a whole-number box?
```
```python ex=fp5 diff
boxes = 3.99                                 # fine: a Python name is not tied to a type
print(boxes)
```

When you really want it, ask for it with a cast, or choose how to round.

::: newjava
`(int) x` is a cast. It forces the value into an `int` box and cuts off the decimals. `Math.round(x)` rounds to the nearest whole number, and a half goes *up*. Python: `int(x)` cuts off, and `round(x)` rounds to the nearest whole number, with a half going to the nearest *even* number.
:::

```java ex=fp6 diff
System.out.println((int) 3.99);              // cut off: 3
System.out.println((int) -3.99);             // cut off toward zero: -3
System.out.println(Math.round(3.99));        // round to nearest: 4
System.out.println(Math.round(2.5));         // a half goes up: 3
System.out.println(Math.round(3.5));         // 4
System.out.println(Math.round(-2.5));        // up means toward +infinity: -2
```
```python ex=fp6 diff
print(int(3.99))                             # cut off: 3
print(int(-3.99))                            # cut off toward zero: -3
print(round(3.99))                           # round to nearest: 4
print(round(2.5))                            # a half goes to the even number: 2
print(round(3.5))                            # 4
print(round(-2.5))                           # -2
```

**Watching the error pile up.** A tiny error is harmless once. It is a problem when it is repeated millions of times. Here is a model of the clock in the story below. It stores a tenth of a second with the endless binary expansion cut off after 23 places, and then adds that tenth up for 100 hours.

In symbols: lost per tick = 0.1 − stored ≈ 0.0000000954 seconds. Ticks in 100 hours = 100 × 60 × 60 × 10 = 3,600,000. Total lost ≈ 3,600,000 × 0.0000000954 ≈ 0.34 seconds.

```java ex=fp7
double places = 8388608.0;                   // 2^23: the clock kept 23 binary places
double stored = Math.floor(0.1 * places) / places;   // 0.1 with the rest chopped off
double lostPerTick = 0.1 - stored;           // lost every tenth of a second
double ticks = 100 * 60 * 60 * 10;           // tenths of a second in 100 hours
System.out.println(String.format("lost per tick: %.10f seconds", lostPerTick));
System.out.println(String.format("after 100 hours: %.2f seconds", lostPerTick * ticks));
```
```python ex=fp7
import math
places = 8388608.0                           # 2^23: the clock kept 23 binary places
stored = math.floor(0.1 * places) / places   # 0.1 with the rest chopped off
lost_per_tick = 0.1 - stored                 # lost every tenth of a second
ticks = 100 * 60 * 60 * 10                   # tenths of a second in 100 hours
print(f"lost per tick: {lost_per_tick:.10f} seconds")
print(f"after 100 hours: {lost_per_tick * ticks:.2f} seconds")
```

```java ex=fpcheck hidden
boolean ok = ((int) (float) 16777217 == 16777216) && ((int) 3.99 == 3) && ((int) -3.99 == -3)
    && (Math.round(2.5) == 3) && (Math.round(-2.5) == -2) && (7 / 2 == 3) && (7 / 2.0 == 3.5)
    && (0.1 + 0.2 != 0.3) && (Math.abs(0.1 + 0.2 - 0.3) < 1e-9) && (6.5 == 1.625 * 4);
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=fpcheck hidden
from fractions import Fraction
x, bits = Fraction(1, 10), ""
for _ in range(24):
    x *= 2
    bits += "1" if x >= 1 else "0"
    if x >= 1:
        x -= 1
ok = (bits == "000110011001100110011001" and int(3.99) == 3 and int(-3.99) == -3
      and round(2.5) == 2 and round(-2.5) == -2 and 7 // 2 == 3 and 7 / 2 == 3.5
      and 0.1 + 0.2 != 0.3 and abs(0.1 + 0.2 - 0.3) < 1e-9 and 6.5 == 1.625 * 4
      and float(2 ** 53 + 1) == float(2 ** 53))
print("OK" if ok else "WRONG")
```

::: story label=documented src=patriot
On 25 February 1991, during the Gulf War, a Patriot missile battery at Dhahran did not fire at an incoming Scud missile, which hit a barracks and killed 28 American soldiers. The US General Accounting Office traced the failure to the battery's clock. Time was counted in tenths of a second, and the number 0.1 was held in a 24-bit register with its endless binary expansion cut off. Every tick lost a tiny piece. After about 100 hours of running, the clock was off by about a third of a second. A Scud covers more than half a kilometre in that time, so the radar looked in the wrong place.
:::

::: breaks
**Decimals are for measuring, not for counting.** Two decimals that should be equal can differ in the last place, so compare them with a tolerance and never with plain equality. Money is better counted as a whole number of cents, because cents are whole numbers and a box of whole numbers is exact. Very large and very small numbers also drop digits: add 1 to 2<sup>53</sup> in a `double` and nothing changes.
:::

::: answer
**(b).** The first program on this card prints the stored number in full: `0.1000000000000000055511151231257827021181583404541015625`. It is a little above 0.1, by about 5.55 × 10<sup>−18</sup>. The same program shows how such small errors add up: `0.1 + 0.2` prints `0.30000000000000004`.
:::

@@axiom 12 charcode "Character code" I-L0017 "Every letter, digit and symbol is stored as a number."

::: guess title="Guess first"
One smiling-face emoji is stored in a text. Python's `len` counts whole characters. Java's `length()` counts 16-bit units. What does each report for that single emoji? Write two numbers, Python first: <span class="blank">&nbsp;</span>
:::

**What it is.** A computer stores only numbers. To store text it uses a table that gives every letter, digit and symbol a number, called its *code*. The letter A is 65, B is 66, and so on. A word is then a row of those numbers: the row of boxes from Axiom 3.

In symbols: code(A) = 65, code(B) = 66, …, code(Z) = 90. And code(a) = 97, …, code(z) = 122. The digit characters have code(0) = 48, …, code(9) = 57, and the space has code 32.

Notice that the code of the *character* 7 is 55, not 7. The character and the number are different things. To get the number from the digit character, subtract the code of 0.

In symbols: code(7) − code(0) = 55 − 48 = 7.

**Capitals and small letters differ by one bit.** Look at A and a in base two (Axiom 9).

@@fig bits 65 8 | The capital A is 65, which is 01000001 in base two.

@@fig bits 97 8 | The small a is 97, which is 01100001. Only the lamp worth 32 has changed.

In symbols: code(a) − code(A) = 97 − 65 = 32 = 2<sup>5</sup>. Adding 32 turns a capital into a small letter.

::: newjava
A Java `char` is a 16-bit number that *prints* as a character. In arithmetic it counts as its code, so `'a' - 'A'` is the number 32, and `'a' + 1` is the number 98. `(char) n` turns a number back into a character. Python has no separate character type. A single character is just a text of length 1. `ord(c)` gives its code and `chr(n)` turns a code back into a character. In Python `"a" + 1` is an error.
:::

```java ex=ch1
char letter = 'A';                           // a char holds one character
System.out.println((int) letter);            // its code: 65
System.out.println('a' - 'A');               // small letter minus capital: 32
System.out.println('7' - '0');               // the digit character 7, as the number 7
System.out.println('a' + 1);                 // char plus int is an int: 98
System.out.println((char) ('a' + 1));        // turn the code back into a letter: b
```
```python ex=ch1
letter = "A"                                 # a text of length 1
print(ord(letter))                           # its code: 65
print(ord("a") - ord("A"))                   # small letter minus capital: 32
print(ord("7") - ord("0"))                   # the digit character 7, as the number 7
print(ord("a") + 1)                          # 98
print(chr(ord("a") + 1))                     # turn the code back into a letter: b
```

**Letters can be added to.** Because letters are numbers, you can do arithmetic on them. Shift each letter three places on and wrap round after Z, and you get a simple secret code. The wrap-round is the clock from Axiom 7.

In symbols: number(letter) = code(letter) − code(A), so A is 0 and X is 23. Then shifted = (23 + 3) mod 26 = 0, and 0 is the letter A.

```java ex=ch2
char letter = 'X';
int number = letter - 'A';                   // A is 0, B is 1, ... Z is 25
int shifted = (number + 3) % 26;             // go on 3 places, wrapping after Z
char coded = (char) ('A' + shifted);         // back to a letter
System.out.println(letter + " becomes " + coded);
```
```python ex=ch2
letter = "X"
number = ord(letter) - ord("A")              # A is 0, B is 1, ... Z is 25
shifted = (number + 3) % 26                  # go on 3 places, wrapping after Z
coded = chr(ord("A") + shifted)              # back to a letter
print(letter, "becomes", coded)
```

**More than 128 characters.** The first table, ASCII, has 128 codes, because 7 bits give 2<sup>7</sup> = 128 patterns. That covers English letters, digits and punctuation. *Unicode* extends the idea to every writing system, and to emoji, with room for 1,114,112 codes. The emoji 😀 has code 128,512.

In symbols: 17 planes of 2<sup>16</sup> = 65,536 codes each give 17 × 65,536 = 1,114,112 codes.

The two languages store such characters differently. Java text is a row of 16-bit units, so a character with a big code needs two units. Python text counts whole characters.

::: newjava
`s.length()` is the number of 16-bit units in `s`. `s.codePointCount(0, s.length())` is the number of real characters. `s.codePointAt(0)` is the code of the first character. In Python `len(s)` counts whole characters and `ord(c)` gives the code.
:::

```java ex=ch3 diff
String smile = "😀";                                       // one emoji
System.out.println(smile.length());                        // 16-bit units: 2
System.out.println(smile.codePointCount(0, smile.length()));   // real characters: 1
System.out.println(smile.codePointAt(0));                  // its code
```
```python ex=ch3 diff
smile = "😀"                                               # one emoji
print(len(smile))                                          # whole characters: 1
print(ord(smile))                                          # its code
```

```java ex=chcheck hidden
boolean ok = ((int) 'A' == 65) && ((int) 'a' == 97) && ((int) '0' == 48) && ((int) ' ' == 32)
    && ((int) '9' == 57) && ((int) '7' == 55) && ('a' - 'A' == 32) && ('a' + 1 == 98)
    && (65 == 0b1000001) && (97 == 0b1100001) && (17 * 65536 == 1114112) && (128 == 1 << 7)
    && ("😀".codePointAt(0) == 128512) && ("Z".compareTo("a") < 0);
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=chcheck hidden
ok = (ord("A") == 65 and ord("a") == 97 and ord("0") == 48 and ord(" ") == 32 and ord("9") == 57
      and ord("7") == 55 and ord("a") - ord("A") == 32 and format(65, "b") == "1000001"
      and format(97, "b") == "1100001" and 17 * 65536 == 1114112 and ord("😀") == 128512
      and "Z" < "a")
try:
    "a" + 1
    failed = False
except TypeError:
    failed = True
print("OK" if ok and failed else "WRONG")
```

::: fact
**What `length` counts depends on the language.** Java counts 16-bit units, Python counts whole characters. For plain English letters they agree. For an emoji, or a letter outside the first 65,536 codes, they do not. When you move code between the languages, check anything that counts characters.
:::

::: story label=documented src=ascii
In 1963 the American Standards Association published ASCII, a 7-bit code that gave 128 characters their numbers, so that machines from different makers could swap text. Before that, each maker had its own table. The first 32 codes are control signals, such as "new line". The letters are placed in alphabet order, so sorting by code puts words in alphabet order.
:::

::: breaks
**A letter is not always one box, and not always the letter you meant.** In Java `'a' + 1` is the number 98, not the letter b. A missing `(char)` is the classic slip. Sorting by code puts every capital before every small letter, so "Z" (90) sorts before "a" (97). And what you see as one character may be two boxes in Java.
:::

::: answer
**Python 1, Java 2.** Python counts the emoji as one character. Its code, 128512, is too big for one 16-bit unit, so Java stores it in two, and `length()` reports 2. The emoji program on this card prints both counts. For plain English letters the two languages agree, which hides the difference until an emoji turns up.
:::
