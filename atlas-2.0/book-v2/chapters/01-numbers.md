<!-- V3 · 2026-12-28 20:29 CST -->
@@part numbers "Counting and arithmetic" orange

Seven ideas about whole numbers: put together, take away, nothing, many equal groups, how a product splits, how order does not matter, and how many fit. Everything else in the book is made from these and the ideas in the next parts.

@@axiom 1 add "Add" I-L0001 "Put two amounts together and count what you have."

::: guess title="Pick one"
A Java `int` is a box that holds numbers up to 2,147,483,647 and no more. A variable holds exactly that number, and the program adds 1. What does Java print?<br>
(a) `2147483648`<br>
(b) an error message<br>
(c) a number below zero<br>
Write a, b or c: <span class="blank">&nbsp;</span> Python gets the same question further down, and may answer differently.
:::

**What it is.** Two quantities become one: their *sum*. Three apples and four apples are seven apples. In code a single `+` adds two numbers, and this book counts that as **one step**. What the chip does inside to get the answer is below the line this book draws.

In symbols: 3 + 4 = 7, and in general a + b = c.

@@fig numberline 0 8 0 3 4 | Start at 0, hop 3, then hop 4: you land on 7.

```java ex=add1
int apples = 2;
int pears = 3;
int total = apples + pears;                 // the one-step move: add
System.out.println(apples + " + " + pears + " = " + total);
```
```python ex=add1
apples = 2
pears = 3
total = apples + pears                      # the one-step move: add
print(apples, "+", pears, "=", total)
```

::: logic
**Why add cannot be taken apart.** You could say that adding is *counting on*: to do 3 + 4, start at 3 and step to the next number four times: 4, 5, 6, 7. But each of those steps is itself "add one". So counting on is adding, done slowly. Adding is the place where counting turns into arithmetic, and that is why the book takes it as given.
:::

In symbols: a + b = a + 1 + 1 + … + 1, with b ones. For example 3 + 4 = 3 + 1 + 1 + 1 + 1 = 7.

::: fact
**Java and Python add differently when the answer is huge.** A Java `int` is a box of 32 bits and cannot hold more than 2,147,483,647. Python whole numbers grow as large as you like. Try the biggest `int` plus one:
:::

```java ex=add2
int big = 2147483647;              // the largest value a Java int can hold
System.out.println(big + 1);       // one more than the largest
```
```python ex=add2 diff
big = 2147483647
print(big + 1)                     # Python simply grows
```

The Java answer is the smallest `int`, not a bigger number. Axiom 10 explains why, and draws it as a wheel.

::: story label=folklore
Tally marks scratched on bones are tens of thousands of years old, and they are often read as the first records of counting. Whether their makers ever combined two tallies into one is a guess, and scholars disagree about what the marks mean.
:::

::: breaks
When the answer does not fit the box. In Java `2147483647 + 1` is `-2147483648`. And with fractions, `0.1 + 0.2` is not exactly `0.3` (Axiom 11).
:::

::: answer
**(c).** Java prints `-2147483648`: past the top of the box, the count wraps round to the bottom. Python prints `2147483648`, because its whole numbers grow as far as they need. Both runs are in the Fact box above, and Axiom 10 draws the wheel that explains the wrap.
:::

@@axiom 2 subtract "Subtract" I-L0002 "How much is left, or how far apart two things are."

::: guess title="Spot the slip"
A programmer wants to know which of two Java `int` numbers is bigger, and writes: `if (a - b > 0)` means "a is bigger". For which pair does this give the wrong answer?<br>
(a) a = 3 and b = 10<br>
(b) a = -7 and b = 7<br>
(c) a = 2,000,000,000 and b = -2,000,000,000<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** The *difference* between two quantities: how much one exceeds the other. It answers two questions: *how much is left* when you take some away, and *how far apart* two points are on a line. In code it is one `-`, and the book counts it as one step.

In symbols: 12 − 5 = 7, because 5 + 7 = 12. In general a − b = c means b + c = a.

@@fig numberline 0 12 12 -5 | Start at 12 and hop back 5: you land on 7. Subtracting is hopping the other way.

::: logic
**Why subtract cannot be taken apart.** Subtraction *undoes* addition, but undoing is a new move. Knowing how to add 3 does not by itself tell you how to remove it. (The machine has its own instruction for it.)
:::

Subtracting can step **below zero**. The answer is then a negative number, and swapping the two numbers flips its sign:

In symbols: 3 − 10 = −7 because 10 + (−7) = 3, and 10 − 3 = 7. In general b − a = −(a − b).

The *distance* between two points does not care which one you start from, so it throws the sign away. That is the **absolute value**, written |x| in maths:

In symbols: distance(a, b) = |a − b|. For example |3 − 10| = |10 − 3| = 7.

```java ex=sub1
int a = 3;
int b = 10;
System.out.println("a - b = " + (a - b));          // negative: a is smaller
System.out.println("b - a = " + (b - a));          // same size, other sign
System.out.println("distance = " + Math.abs(a - b)); // sign dropped
```
```python ex=sub1
a = 3
b = 10
print("a - b =", a - b)          # negative: a is smaller
print("b - a =", b - a)          # same size, other sign
print("distance =", abs(a - b))  # sign dropped
```

::: newjava
`Math.abs(x)` returns the absolute value of `x`: how far `x` is from zero, with no sign. In Python the word is `abs(x)`.
:::

::: fact
The subtraction operator is the same in both languages, but a Java `int` can wrap here too: the smallest `int` minus 1 jumps to the largest. Python numbers do not wrap.
:::

::: story label=documented src=rhind
The Rhind papyrus, an Egyptian scribe's workbook copied around 1550 BC, works problems about sharing loaves and measuring grain. Many of them need taking away as well as adding.
:::

::: breaks
When the two numbers are far apart. The smallest `int` minus 1 does not give a smaller number: in Java it gives 2147483647. The same wrap breaks the shortcut "compare two numbers by looking at the sign of their difference" (Axiom 13).
:::

::: answer
**(c).** The true difference is 4,000,000,000, which does not fit in an `int`, so the subtraction wraps round to a negative number, and the test says "a is not bigger" about the bigger number. In (a) and (b) the difference fits, and the test works. This is the trap in the Breaks box: the sign of a difference can be trusted only when the difference fits in the box.
:::

@@axiom 3 zero "Zero" - "The number for none, the place counting starts, and the gap-filler in written numbers."

::: guess title="Guess the output"
A word is a row of letter boxes numbered from 0. The program holds the word `SKY` and asks for the letter in box 3. What happens?<br>
(a) it prints `Y`<br>
(b) it prints nothing and carries on<br>
(c) it stops with an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Zero is the amount you have when nothing is there. It does three jobs, and this card shows all three:

1. **None.** Zero apples is an empty basket.
2. **A place to start.** Counting from zero means the first thing you reach has *nothing before it*.
3. **A gap-filler.** In the written number 105 the 0 says "no tens here", so the 1 stays in the hundreds place (Axiom 8).

In symbols: a + 0 = a, a − a = 0 and a × 0 = 0, for every number a.

In words: adding nothing changes nothing; taking a number away from itself leaves nothing; and any number of groups of nothing is still nothing.

::: logic
**Why zero is an axiom.** You cannot get to zero by counting things, because counting starts at "one apple". The idea of *none* has to be agreed on as a number of its own. Once it is, the three rules above come with it.
:::

**Why programmers start counting at 0.** Picture a row of boxes on a shelf. A box's *number* tells the computer how far to walk from the start of the row. The first box is 0 steps away, the second is 1 step away, the third is 2 steps away. So a box's number is simply *how many boxes come before it*.

@@fig boxrow S K Y | Three letter boxes. The small number above each box counts the boxes in front of it. The big number below is the box's number. They are always the same number.

In symbols: place of box i = start + i × size. For the first box i = 0, so its place is exactly start: no walking at all.

There is a second, tidier reason. If you number from 0 and stop *before* the end, a row of n boxes is 0 ≤ i < n, and that holds exactly n numbers. The next row can start where this one stopped, with no gap and no overlap.

In symbols: start ≤ i < end holds end − start numbers. For example 2 ≤ i < 5 holds 5 − 2 = 3 numbers: 2, 3 and 4. And 0 ≤ i < 3 followed by 3 ≤ i < 7 together make 0 ≤ i < 7.

Here it is in code. A word is a row of letter boxes, so it is a handy place to see the numbering.

::: newjava
`word.charAt(i)` returns the letter in box number `i`. `word.length()` is how many boxes there are. `word.substring(a, b)` copies the letters from box `a` up to, but not including, box `b`. Python writes the same three as `word[i]`, `len(word)` and `word[a:b]`.
:::

```java ex=zero1
String word = "SKY";                        // a word is a row of letter boxes
System.out.println("box 0 holds " + word.charAt(0));
System.out.println("box 1 holds " + word.charAt(1));
System.out.println("box 2 holds " + word.charAt(2));
System.out.println("boxes in all: " + word.length());
System.out.println("box 0 up to box 2: " + word.substring(0, 2));
```
```python ex=zero1
word = "SKY"                                # a word is a row of letter boxes
print("box 0 holds", word[0])
print("box 1 holds", word[1])
print("box 2 holds", word[2])
print("boxes in all:", len(word))
print("box 0 up to box 2:", word[0:2])
```

Three boxes are numbered 0, 1 and 2, so the last box is one less than the count.

In symbols: n boxes are numbered 0 to n − 1. Here n = 3, so the last box is 3 − 1 = 2.

Ask for box 3 and the machine objects. Each language words its complaint differently.

::: newjava
`try { ... } catch (...) { ... }` runs the first part. If it fails with that kind of error, the second part runs instead of the whole program stopping. Python writes the same as `try:` and `except ...:`.
:::

```java ex=zero2 diff
String word = "SKY";
try {
    System.out.println(word.charAt(3));      // there is no box 3
} catch (StringIndexOutOfBoundsException e) {    // catch the complaint
    System.out.println("Java says: " + e.getMessage());
}
```
```python ex=zero2 diff
word = "SKY"
try:
    print(word[3])                           # there is no box 3
except IndexError as e:                      # catch the complaint
    print("Python says:", e)
```

::: fact
**Counting from 0 is a choice, and not every language makes it.** Java, Python, C and JavaScript number from 0. Lua, MATLAB and R number from 1. Before you trust a position number, check which one the language uses.
:::

::: story label=documented src=dijkstra
In August 1982 Edsger Dijkstra wrote a short note called *Why numbering should start at zero*. He compared four ways of writing a run of whole numbers, such as the numbers 2 to 12. He chose the way that includes the first number and leaves out the one after the last (2 ≤ i < 13). Then he showed that starting from 0 keeps the bounds tidy: a run of N things is 0 up to, but not including, N.
:::

::: breaks
**Zero is not "unknown".** A zero means "we counted and found none". If a reading is missing and you count it as 0, the answers go wrong.

In symbols: (10 + 20) / 2 = 15, but if a missing third reading is counted as 0, then (10 + 20 + 0) / 3 = 10.

One more rule belongs to zero: you may not divide by it. Axiom 7 shows why, and what Java and Python do when you try.
:::

::: answer
**(c).** The boxes are numbered 0, 1 and 2, so there is no box 3. Python stops with `string index out of range`, and Java with `Index 3 out of bounds for length 3`. The number of the last box is always one less than the number of boxes.

In symbols: a word of n letters has boxes 0, 1, …, n − 1. For SKY, n = 3 and the last box is 2.
:::

@@axiom 4 multiply "Multiply" I-L0003 "Put together equal groups and count the lot."

::: guess title="Guess first"
You may only double a row or add two rows you already have. The seven-times table starts with 7 × 1 = 7. Which rows do you need to build 7 × 7? Write the multipliers you would add: <span class="blank">&nbsp;</span>
:::

**What it is.** Six groups of seven. Multiplying tells you how many you have when you put several equal groups together. In code one `*` does it, and this book counts that as **one step**.

In symbols: 6 × 7 = 7 + 7 + 7 + 7 + 7 + 7 = 42.

@@fig groups 6 7 | Six groups of seven dots. The small number under each group says which group it is: 0, 1, 2, 3, 4, 5.

Every group holds the same seven, but they are different groups. Giving the groups numbers makes that plain.

In symbols: 6 × 7 = 7<sub>0</sub> + 7<sub>1</sub> + 7<sub>2</sub> + 7<sub>3</sub> + 7<sub>4</sub> + 7<sub>5</sub> = 42. The small numbers 0 to 5 only say *which* group it is (counting from 0, as in Axiom 3). Each group is worth 7.

In symbols: Σ<sub>i=0</sub><sup>5</sup> 7 = 42. The sign Σ means "add up all of these". Here i runs from 0 to 5, and each time round a 7 is added: six sevens.

**How the Egyptian scribes did it, and how a computer still does.** The Rhind papyrus multiplies with no times-table at all. You only *double* and *add*. To work out 7 × 7:

1. Start a table with 1 on the left and 7 on the right.
2. Double both numbers, row after row, until the left number would pass 7.
3. Pick the left numbers that add up to 7. Add the matching right numbers.

| left: how many 7s | right: their total | pick it? |
|:--:|:--:|:--:|
| 1 | 7 | yes |
| 2 | 14 | yes |
| 4 | 28 | yes |
| 8 | 56 | no: 8 is more than 7 |

In symbols: 7 = 1 + 2 + 4, so 7 × 7 = 7 × 1 + 7 × 2 + 7 × 4 = 7 + 14 + 28 = 49.

The same table also does 6 × 7. Pick the rows 2 and 4, because 6 = 2 + 4. Then add 14 + 28 = 42. The picture below is that very sum: six rows of seven squares, cut into a band of 2 rows and a band of 4 rows.

@@fig area 6 7 2 4 | Six rows of seven squares, cut into a band of 2 rows and a band of 4 rows: 14 + 28 = 42.

In symbols: 6 × 7 = (2 + 4) × 7 = 2 × 7 + 4 × 7 = 14 + 28 = 42.

Now the table as code. Read each line as one row of the table.

```java ex=mul1
int row1 = 7;                            // 7 x 1
int row2 = row1 + row1;                  // 7 x 2: double the row above
int row4 = row2 + row2;                  // 7 x 4: double again
System.out.println("7 x 1 = " + row1);
System.out.println("7 x 2 = " + row2);
System.out.println("7 x 4 = " + row4);
int product = row1 + row2 + row4;        // 7 = 1 + 2 + 4: take these three rows
System.out.println("7 x 7 = " + product);
System.out.println("check: " + 7 * 7);   // the machine's own multiply
```
```python ex=mul1
row1 = 7                                 # 7 x 1
row2 = row1 + row1                       # 7 x 2: double the row above
row4 = row2 + row2                       # 7 x 4: double again
print("7 x 1 =", row1)
print("7 x 2 =", row2)
print("7 x 4 =", row4)
product = row1 + row2 + row4             # 7 = 1 + 2 + 4: take these three rows
print("7 x 7 =", product)
print("check:", 7 * 7)                   # the machine's own multiply
```

The code never used `*` to get its answer. Doubling is just adding a number to itself, so multiplying is adding made quick.

::: logic
**Why multiply is an axiom when add can build it.** The table shows that × can be made from + and doubling. But a machine does × in one step, and the doubling table is itself a trick that needs ideas from later cards. So this book takes × as given, and comes back to the table in Layer 1.
:::

::: peek
**Peek ahead: doubling is a shift.** Inside a computer a number is a row of 0s and 1s (Axiom 9). Doubling slides every digit one place to the left and puts a 0 in the gap. In base two, 7 is 111, then 14 is 1110, then 28 is 11100. The chip does this slide in one quick move, so the Rhind table is also how fast multiplication works. Axiom 18 shows it.
:::

::: fact
**Big products fit in Python but not always in Java.** A Java `int` holds at most 2,147,483,647. Ten billion is far past that, so a plain `int` times `int` quietly wraps round. Adding `L` after a number makes it a 64-bit `long`, which is roomier. Python numbers grow to any size.
:::

```java ex=mul2 diff
System.out.println(100000 * 100000);         // int times int stays an int: wraps
System.out.println(100000L * 100000L);       // the L makes a long: no wrap
```
```python ex=mul2 diff
print(100000 * 100000)                       # Python numbers just grow
```

::: story label=documented src=rhind
The Rhind papyrus is an Egyptian scribe's workbook, copied around 1550 BC by a scribe named Ahmose, who says he is copying an older text. Many of its worked problems multiply by doubling and adding, just as in the table above.
:::

::: breaks
**When the product does not fit the box.** The factors can look small while the product is huge. 100000 is only six digits, yet 100000 × 100000 needs eleven, and the Java `int` gave 1410065408. Axiom 10 explains why.
:::

::: answer
**7 × 1, 7 × 2 and 7 × 4.** The program prints these three rows and adds them to get 49. The scribes of the Story box multiplied in just this way. Every whole number is a sum of 1, 2, 4, 8, … with each used at most once, and 7 = 1 + 2 + 4.

In symbols: 7 × 7 = 7 × (1 + 2 + 4) = 7 + 14 + 28 = 49.
:::

@@axiom 5 distribute "Distributive law" I-L0019 "A product of a sum is the sum of the products."

::: guess title="True or false?"
Multiplication spreads over a sum: 6 × (3 + 4) = 6 × 3 + 6 × 4. Does division spread in the same way when each division keeps only the whole part? Test it on (1 + 1) ÷ 2 against 1 ÷ 2 + 1 ÷ 2. True or false: both ways give the same answer. Write T or F: <span class="blank">&nbsp;</span>
:::

**What it is.** To multiply a number by a sum, you may multiply it by each part and add the answers. The result is the same either way.

In symbols: a × (b + c) = a × b + a × c. For example 6 × (3 + 4) = 6 × 3 + 6 × 4 = 18 + 24 = 42.

The easiest way to *see* it is a rectangle of squares. Take seven rows of six. Draw a line after the third row. The top part is 3 rows of 6, the bottom part is 4 rows of 6, and together they are the whole rectangle.

@@fig area 7 6 3 4 | Seven rows of six squares, cut after three rows: 3 × 6 = 18 and 4 × 6 = 24, and 18 + 24 = 42 = 7 × 6.

In symbols: (3 + 4) × 6 = 3 × 6 + 4 × 6, because the whole rectangle is the sum of its two parts.

::: logic
**Why it is an axiom.** It is the one rule that ties the two big operations together. Add alone cannot say what a product of a sum is, and neither can multiply alone. Everything that mixes + and × (factoring, expanding brackets, long multiplication by hand) leans on it.
:::

Here it is in code. Each side is worked out its own way, and then we look at the difference.

```java ex=dist1
int a = 6;                               // how many squares in a row
int b = 3;                               // rows in the first part
int c = 4;                               // rows in the second part
int whole = a * (b + c);                 // add the rows first, then multiply
int parts = a * b + a * c;               // multiply each part, then add
System.out.println("a * (b + c) = " + whole);
System.out.println("a * b + a * c = " + parts);
System.out.println("they differ by " + (whole - parts));
```
```python ex=dist1
a = 6                                    # how many squares in a row
b = 3                                    # rows in the first part
c = 4                                    # rows in the second part
whole = a * (b + c)                      # add the rows first, then multiply
parts = a * b + a * c                    # multiply each part, then add
print("a * (b + c) =", whole)
print("a * b + a * c =", parts)
print("they differ by", whole - parts)
```

**Where the law stops.** It lets × spread over +. It does not let ÷ spread over + when the division throws away a remainder (Axiom 7).

In symbols: (1 + 1) ÷ 2 = 1, but 1 ÷ 2 + 1 ÷ 2 = 0 + 0 = 0, using whole-number division.

```java ex=dist2
System.out.println((1 + 1) / 2);         // add first, then divide: 2 / 2
System.out.println(1 / 2 + 1 / 2);       // divide each, then add: 0 + 0
```
```python ex=dist2
print((1 + 1) // 2)                      # // is whole-number division in Python
print(1 // 2 + 1 // 2)
```

::: story label=documented src=euclid-ii
Around 300 BC Euclid's *Elements* states this law as a fact about rectangles: cut one side of a rectangle into pieces, and the rectangle is the sum of the smaller rectangles. There are no letters and no times signs, only pictures. The algebra with letters came about nineteen centuries later.
:::

::: breaks
**Dividing is not spread out by the law.** Splitting a sum before dividing rounds each piece separately, and the lost remainders add up, as in the example above. The law holds for multiplying, not for whole-number division.
:::

::: answer
**False.** (1 + 1) ÷ 2 is 2 ÷ 2 = 1. But 1 ÷ 2 + 1 ÷ 2 is 0 + 0 = 0, because each half is cut down to 0 before the two are added. The second program on this card prints 1 and then 0. The law holds for multiplying, not for whole-number division (Breaks box).
:::

@@axiom 6 regroup "Regroup and reorder" I-L0020 "Adding and multiplying do not care about order or brackets."

::: guess title="Guess the output"
Adding does not care about brackets, so `(0.1 + 0.2) + 0.3` and `0.1 + (0.2 + 0.3)` should print the same number. Do they?<br>
(a) yes, both print 0.6<br>
(b) no, the two numbers differ in their last digits<br>
Write a or b: <span class="blank">&nbsp;</span>
:::

**What it is.** Two small laws that let you move numbers around.

- **Swap** (the commutative law): the order of the two numbers does not matter. 3 + 4 = 4 + 3 and 6 × 7 = 7 × 6.
- **Regroup** (the associative law): the brackets can move. (2 + 3) + 4 = 2 + (3 + 4) and (2 × 3) × 4 = 2 × (3 × 4).

In symbols: a + b = b + a and a × b = b × a. And (a + b) + c = a + (b + c) and (a × b) × c = a × (b × c).

The swap law is the rectangle turned on its side. Six rows of seven and seven rows of six hold the same 42 squares.

@@fig area 7 6 | Seven rows of six squares. Turn the six-rows-of-seven picture on its side and it is this one: 7 × 6 = 6 × 7 = 42.

```java ex=reg0
System.out.println(6 * 7);               // six groups of seven
System.out.println(7 * 6);               // seven groups of six
```
```python ex=reg0
print(6 * 7)                             # six groups of seven
print(7 * 6)                             # seven groups of six
```

**What the laws buy you.** A long sum has one answer, however you add it. So you may add in any order you like, and pick the order that is easiest. A famous case is adding 1 + 2 + 3 + … + 10. Pair the first number with the last, the second with the second-to-last, and so on.

| pair | 1 + 10 | 2 + 9 | 3 + 8 | 4 + 7 | 5 + 6 |
|:--|:--:|:--:|:--:|:--:|:--:|
| sum | 11 | 11 | 11 | 11 | 11 |

Five pairs of 11 make 55.

In symbols: 1 + 2 + … + 10 = 5 × 11 = 55.

**Why the pairing always works.** Write the numbers forwards, and again backwards underneath. Every column adds up to the same number, n + 1. There are n columns. That counts every number twice, so halve it.

| | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|:--|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| forwards | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| backwards | 10 | 9 | 8 | 7 | 6 | 5 | 4 | 3 | 2 | 1 |
| column sum | 11 | 11 | 11 | 11 | 11 | 11 | 11 | 11 | 11 | 11 |

In symbols: 2 × (1 + 2 + … + n) = n × (n + 1). So 1 + 2 + … + n = n × (n + 1) ÷ 2. For n = 10 that is 10 × 11 ÷ 2 = 55.

```java ex=reg1
int oneByOne = 1 + 2 + 3 + 4 + 5 + 6 + 7 + 8 + 9 + 10;   // add them in order
int paired = 10 * 11 / 2;                                // the pairing trick
System.out.println("one by one: " + oneByOne);
System.out.println("pairing trick: " + paired);
```
```python ex=reg1
one_by_one = 1 + 2 + 3 + 4 + 5 + 6 + 7 + 8 + 9 + 10      # add them in order
paired = 10 * 11 // 2                                    # the pairing trick
print("one by one:", one_by_one)
print("pairing trick:", paired)
```

::: story label=documented src=servois
In 1814 the French mathematician François Servois, writing about the calculus, gave names to the swap law and the distributive law. His word *commutative* is still the one we use. The laws themselves were used long before they had names.
:::

::: breaks
**Only + and × may be moved around.** With − and ÷ the order and the brackets change the answer.

In symbols: (10 − 3) − 2 = 5, but 10 − (3 − 2) = 9. And with whole-number division, (10 × 11) ÷ 2 = 55, but 10 × (11 ÷ 2) = 10 × 5 = 50.

**Even + can fail on decimals.** Decimal fractions are stored in a box that cannot hold them exactly (Axiom 11), so the order of adding can change the last digit.
:::

```java ex=reg2
System.out.println((0.1 + 0.2) + 0.3);   // add the first two, then the third
System.out.println(0.1 + (0.2 + 0.3));   // add the last two, then the first
```
```python ex=reg2
print((0.1 + 0.2) + 0.3)                 # add the first two, then the third
print(0.1 + (0.2 + 0.3))                 # add the last two, then the first
```

::: answer
**(b).** The first prints `0.6000000000000001` and the second prints `0.6`, in Java and in Python alike. Whole numbers obey the law exactly. A decimal such as 0.1 is stored with a tiny rounding error, and a different order of adding rounds in a different place. Axiom 11 explains those errors.
:::

@@axiom 7 divide "Divide with remainder" I-L0004 "Share into equal boxes: how many full boxes, and what is left over."

::: guess title="Guess the output"
In Python, what do `(-7) // 2` and `(-7) % 2` print? Then guess what Java prints for `-7 / 2` and `-7 % 2`. Write your four numbers: <span class="blank">&nbsp;</span>
:::

**What it is.** You have 17 dots, and each box holds 5. Fill the boxes. You get 3 full boxes and 2 dots left over. The number of full boxes is the *quotient* (here 3). What is left is the *remainder* (here 2). In code `/` gives the quotient and `%` gives the remainder, and each counts as **one step**.

@@fig divide 17 5 | Seventeen dots put into boxes of five: three full boxes, two dots left over.

In symbols: 17 = 3 × 5 + 2. In general a = q × b + r, with 0 ≤ r < b. Here a is the amount, b is the box size, q is the number of full boxes and r is what is left over.

```java ex=div1
int dots = 17;
int boxSize = 5;
int fullBoxes = dots / boxSize;          // quotient: how many full boxes
int leftOver = dots % boxSize;           // remainder: what is left over
System.out.println(dots + " = " + fullBoxes + " x " + boxSize + " + " + leftOver);
```
```python ex=div1
dots = 17
box_size = 5
full_boxes = dots // box_size            # quotient: how many full boxes
left_over = dots % box_size              # remainder: what is left over
print(dots, "=", full_boxes, "x", box_size, "+", left_over)
```

::: fact
**Python has two kinds of division sign.** In Java, `/` between two whole numbers gives a whole number, so `17 / 5` is 3. In Python, `/` always gives a fraction, so `17 / 5` is 3.4. The whole-number quotient is written `//` in Python.
:::

```java ex=div2 diff
System.out.println(17 / 5);              // whole numbers in, whole number out
System.out.println(17 % 5);              // the remainder
```
```python ex=div2 diff
print(17 / 5)                            # a fraction
print(17 // 5)                           # the whole-number quotient
print(17 % 5)                            # the remainder
```

**Remainders make a clock.** A clock that counts 0 to 11 goes back to 0 after 11. Going on from 3 o'clock for 14 hours takes you to 5 o'clock.

In symbols: (3 + 14) mod 12 = 17 mod 12 = 5, because 17 = 1 × 12 + 5. The word *mod* means "the remainder after dividing by".

```java ex=div3
int now = 3;                             // 3 o'clock
int later = (now + 14) % 12;             // go on 14 hours, wrapping round at 12
System.out.println("14 hours after 3 o'clock it is " + later + " o'clock");
```
```python ex=div3
now = 3                                  # 3 o'clock
later = (now + 14) % 12                  # go on 14 hours, wrapping round at 12
print("14 hours after 3 o'clock it is", later, "o'clock")
```

**What if the boxes hold 0?** You can never fill them. If 17 ÷ 0 had an answer x, then 0 × x would have to equal 17. But 0 × anything is 0 (Axiom 3), so no x works. And 0 ÷ 0 is worse: every x would work, so there is no single answer.

In symbols: a ÷ 0 = x would mean 0 × x = a. But 0 × x = 0 for every x. So if a ≠ 0 there is no x, and if a = 0 every x works.

Programs must cope with it. Java stops a whole-number division with an error. For decimals it gives a special value instead. Python stops in both cases.

```java ex=div4 diff
try {
    System.out.println(17 / 0);              // whole numbers: an error
} catch (ArithmeticException e) {
    System.out.println("whole: " + e.getMessage());
}
System.out.println(17.0 / 0);                // decimals: a special value
System.out.println(0.0 / 0);                 // zero over zero: "not a number"
```
```python ex=div4 diff
try:
    print(17 / 0)                            # whole numbers: an error
except ZeroDivisionError as e:
    print("whole:", e)
try:
    print(17.0 / 0)                          # decimals: an error too
except ZeroDivisionError as e:
    print("decimal:", e)
```

**Negative numbers: Java and Python disagree.** Both languages keep the rule a = q × b + r. They only differ on how to round the quotient, and so on the sign of the remainder.

- Java rounds the quotient *toward zero*. The remainder takes the sign of the amount.
- Python rounds the quotient *down*. The remainder takes the sign of the box size.

In symbols: Java: −7 = (−3) × 2 + (−1). Python: −7 = (−4) × 2 + 1. Both are true, so both obey the rule.

```java ex=div5 diff
System.out.println((-7) / 2);            // rounds toward zero
System.out.println((-7) % 2);            // sign follows the amount
System.out.println(Math.floorDiv(-7, 2));    // rounds down, like Python
System.out.println(Math.floorMod(-7, 2));    // sign follows the box size
```
```python ex=div5 diff
print((-7) // 2)                         # rounds down
print((-7) % 2)                          # sign follows the box size
```

::: newjava
`Math.floorDiv(a, b)` and `Math.floorMod(a, b)` are Java's versions of `/` and `%` that round *down*, so they match Python's `//` and `%`.
:::

This matters when a remainder picks a box number. With 5 boxes numbered 0 to 4, the box for number `i` is `i % 5`. For i = −1 Python gives box 4, a real box. Java gives −1, which is no box at all.

```java ex=divcheck hidden
boolean ok = (17 / 5 == 3) && (17 % 5 == 2)
    && ((-7) / 2 == -3) && ((-7) % 2 == -1)
    && (Math.floorDiv(-7, 2) == -4) && (Math.floorMod(-7, 2) == 1)
    && ((-1) % 5 == -1) && (Math.floorMod(-1, 5) == 4)
    && (Integer.MIN_VALUE / -1 == Integer.MIN_VALUE)
    && ((3 + 14) % 12 == 5) && (-7 == (-7 / 2) * 2 + (-7 % 2));
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=divcheck hidden
ok = (17 // 5 == 3 and 17 % 5 == 2 and (-7) // 2 == -4 and (-7) % 2 == 1
      and (-1) % 5 == 4 and (3 + 14) % 12 == 5
      and -2147483648 // -1 == 2147483648 and -7 == (-7 // 2) * 2 + (-7 % 2))
print("OK" if ok else "WRONG")
```

::: story label=documented src=euclid-vii
Around 300 BC Book VII of Euclid's *Elements* finds the biggest number that divides two given numbers. The method takes the smaller number away from the larger again and again until nothing is left over. All the takings-away of one round, done in one go, are a division with remainder.

In symbols: 48 = 2 × 18 + 12, then 18 = 1 × 12 + 6, then 12 = 2 × 6 + 0. The last non-zero remainder, 6, is the biggest number that divides both 48 and 18.
:::

::: breaks
**Three traps in one card.** Dividing by 0 stops the program (or gives Infinity or NaN for decimals). A negative amount gives a negative remainder in Java but not in Python. And the one whole-number division that overflows is the smallest Java `int` divided by −1: the true answer, 2147483648, does not fit, so Java quietly gives back −2147483648. Python gives 2147483648.
:::

::: answer
**Python prints -4 and 1. Java prints -3 and -1.** Python rounds the quotient *down*, so the remainder is never negative. Java cuts the fraction off toward zero, so the remainder can be negative. Both keep the rule that quotient times 2 plus remainder gives back -7. The program under "Negative numbers: Java and Python disagree" prints them, and the line in symbols just above it shows the rule at work.
:::
