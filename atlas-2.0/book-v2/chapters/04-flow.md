<!-- V3 · 2026-12-28 20:29 CST -->
@@part flow "Flow" pink

So far every idea has been a single step: add, compare, branch. A program is made of many steps, and four ideas turn single steps into a program. A **variable** is a place to keep a value from one step to the next. **Repeat** does a step again and again. **Stop early** leaves the moment the answer is known. And a **call** gives a group of steps a name, so that the group can be used again without being written again. A variable and a repeat give you a running total. Add a stop and you can search. Add a call and you can build on your own work.

@@axiom 19 variable "Variable" I-L0014 "A named box that holds one value, which can be read or overwritten."

::: guess title="Where did the 5 go?"
Two boxes hold a = 5 and b = 9. A programmer wants to swap them and writes two lines: `a = b` and then `b = a`. Where does the 5 end up?<br>
(a) in b, so the two boxes are swapped<br>
(b) nowhere: it is lost, and both boxes hold 9<br>
(c) in both boxes<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A *variable* is a name for a box. The box holds one value at a time. You can *read* it, which looks at the value and leaves it alone. You can *write* it, which puts a new value in and throws the old one away. Anything a program remembers from one step to the next (a running total, the best answer so far, a counter) it remembers in a variable.

::: logic
A variable holds exactly one value at a time. Reading it changes nothing. Writing it replaces what was there, and the old value is gone. This is true in every language.
:::

In symbols: x ← x + 1 means x<sub>new</sub> = x<sub>old</sub> + 1. As an equation, x = x + 1 is false for every number. As a step it is fine: read the old x, add 1, write the answer back into x. Programmers write the arrow as a single equals sign, so `=` means "put into the box". The question "are these two equal?" is written with two of them: `==`.

**Making a box, reading it, writing it.** `int a = 5;` makes a box called `a` and puts 5 in it. A name on the right of an equals sign *reads* the box. A name on the left *writes* it. So `a = a + 10` reads a, adds 10, and writes the answer back into the very same box.

::: newjava
`int a = 5;` makes a new box. The word `int` says what kind of value the box may hold (a whole number, Axiom 10), `a` is its name, and `= 5` puts in the first value. Later steps leave out the `int`: `a = a + 10;` only writes. Python has no kind word: `a = 5` makes the box the first time and writes into it afterwards. In Python `+` joins text only to text, so a number goes through `str(...)` first. (`print("a =", a)`, with a comma, does that for you.)
:::

```java ex=var1
int a = 5;                                   // make a box called a, put 5 in it
int b = a;                                   // read a: put a copy of its 5 into b
a = a + 10;                                  // read a, add 10, write 15 back into a
System.out.println("a = " + a + ", b = " + b);
```
```python ex=var1
a = 5                                        # make a box called a, put 5 in it
b = a                                        # read a: put a copy of its 5 into b
a = a + 10                                   # read a, add 10, write 15 back into a
print("a = " + str(a) + ", b = " + str(b))
```

@@fig varbox "a=5" "b=5" -> "a=15" "b=5" | Before: a and b both hold 5, because b got a copy of a. After `a = a + 10`: a holds 15, and b still holds 5.

**Overwriting throws the old value away.** A write replaces what was there, so the order of the steps matters. Here is the classic puzzle: swap what two boxes hold. The obvious try copies b into a, and then a into b. By then the old a is gone, and both boxes hold the same number.

@@fig varbox "a=5" "b=9" -> "a=9" "b=9" | The first try: `a = b` overwrites the 5, so there is nothing left to put into b.

The fix is a third box, a spare, that keeps the old value safe while its own box is overwritten.

```java ex=var2
int a = 5;
int b = 9;
a = b;                                       // wrong: the 5 is overwritten
b = a;                                       // ...so b only gets the 9 back
System.out.println("wrong: a = " + a + ", b = " + b);

a = 5;                                       // start again
b = 9;
int spare = a;                               // right: park the old a in a spare box
a = b;                                       // now a may be overwritten
b = spare;                                   // and b takes the parked value
System.out.println("right: a = " + a + ", b = " + b);
```
```python ex=var2
a = 5
b = 9
a = b                                        # wrong: the 5 is overwritten
b = a                                        # ...so b only gets the 9 back
print("wrong: a = " + str(a) + ", b = " + str(b))

a = 5                                        # start again
b = 9
spare = a                                    # right: park the old a in a spare box
a = b                                        # now a may be overwritten
b = spare                                    # and b takes the parked value
print("right: a = " + str(a) + ", b = " + str(b))
```

::: fact
**Python can swap in one line.** `a, b = b, a` reads both boxes first and only then writes both, so no spare is needed. Java has no such line and needs the spare box.
:::

::: try
Rotate three boxes: when you finish, a should hold what b held, b should hold what c held, and c should hold what a held. How many spare boxes do you need?
:::

**A box has a kind, and a place where it can be seen.** In Java every box has a kind that never changes: `int` for whole numbers, `double` for decimals, `boolean` for true or false, `String` for text. Putting the wrong kind of value in is refused before the program even starts. A Java box can also be seen only inside the curly brackets where it was made. Python is looser on both counts.

```java ex=var3 expect=compile-error diff
int x = 5;
x = "five";                                  // text into a whole-number box?
```
```python ex=var3 diff
x = 5
x = "five"                                   # Python lets the name hold text now
print(x)
```
```java ex=var4 expect=compile-error diff
int x = 3;
if (x > 0) {
    int doubled = x * 2;                     // this box is made inside the brackets
}
System.out.println(doubled);                 // and cannot be seen out here
```
```python ex=var4 diff
x = 3
if x > 0:
    doubled = x * 2                          # Python has no brackets to hide it
print(doubled)
```

::: fact
**Where a box lives changes with the language.** A Java box lives from the line that makes it to the closing curly bracket of the block it was made in. A Python box made inside an `if` or a loop stays alive afterwards. Only the boxes made inside a function (Axiom 22) are private to that function. Names follow habits too: Java writes `bestSoFar`, Python writes `best_so_far`. In both, capitals matter: `total` and `Total` are two different boxes.
:::

**Two mistakes the languages catch.** The first is writing `=` where `==` was meant. The second is reading a box that has nothing in it yet. Java refuses both before the program runs. Python refuses the first one as well (it reports a syntax error for `if x = 5:`), and stops with an error on the second one only when that line is reached.

```java ex=var5 expect=compile-error diff
int x = 1;
if (x = 5) {                                 // one = writes, it does not ask
    System.out.println("five");
}
```
```python ex=var5 diff
x = 1
if x == 5:                                   # two equals signs ask the question
    print("five")
else:
    print("not five")
```
```java ex=var6 expect=compile-error diff
int total;                                   // a box with nothing in it yet
System.out.println(total);                   // read it anyway?
```
```python ex=var6 diff
try:
    print(total)                             # no box called total was ever made
except NameError as e:
    print("NameError:", e)
```

::: newpy
`try:` runs the indented lines under it. If they stop with an error of the kind named after `except`, Python runs the lines under `except` instead, with the error in `e`. Here it is used only to show the message without ending the program.
:::

::: story label=documented src=viete
Before the year 1591 algebra could use a symbol for the unknown, but a rule still had to be worked out again for each particular set of numbers. That year the French lawyer François Viète printed a book, *In artem analyticem isagoge*, which also used letters for the numbers that are *given*: vowels for the quantities being sought and consonants for the quantities known. Now a single line could state a rule for every number at once. Later writers changed the convention to the one we use today, with x, y and z for the unknowns. A program's variable is Viète's letter with a box behind it: the name stands for a number, and the number may change.
:::

::: breaks
**Four slips.** (1) `=` writes and `==` asks. `if (x = 5)` is refused by Java and by Python. (2) A write replaces the old value, so the order of the writes matters: the first swap above ends with two 9s. (3) `b = a` copies a number into b, and from then on the boxes are independent. Axiom 24 shows when two names share one box instead. (4) A box is only as big as its kind: an `int` box wraps round after 2,147,483,647 (Axiom 10), and a `double` box rounds (Axiom 11).
:::

```java ex=varcheck hidden
boolean ok = true;
for (int a0 = -30; a0 <= 30; a0++) {
    for (int b0 = -30; b0 <= 30; b0++) {
        int a = a0;                          // the swap with a spare box
        int b = b0;
        int spare = a;
        a = b;
        b = spare;
        ok = ok && a == b0 && b == a0;
        int c = a0;                          // a copy is independent of its source
        int d = c;
        c = c + 10;
        ok = ok && d == a0 && c == a0 + 10;
        int p = a0;                          // the wrong swap leaves two equal boxes
        int q = b0;
        p = q;
        q = p;
        ok = ok && p == b0 && q == b0;
    }
}
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=varcheck hidden
ok = True
for a0 in range(-30, 31):
    for b0 in range(-30, 31):
        a, b = a0, b0                        # the swap with a spare box
        spare = a
        a = b
        b = spare
        ok = ok and a == b0 and b == a0
        c = a0                               # a copy is independent of its source
        d = c
        c = c + 10
        ok = ok and d == a0 and c == a0 + 10
        p, q = a0, b0                        # the wrong swap leaves two equal boxes
        p = q
        q = p
        ok = ok and p == b0 and q == b0
print("OK" if ok else "WRONG")
```

::: answer
**(b).** The first line copies b's 9 into a, and the 5 that was in a is thrown away. The second line then copies a into b, but a already holds 9, so b gets a 9 back. The first program on this card prints `wrong: a = 9, b = 9`. It then fixes the swap with a spare box that parks the old 5 for a moment, and prints `right: a = 9, b = 5`.

In symbols: writing a box replaces its old value. After a ← b the old a is gone, so b ← a can only copy 9.
:::

@@axiom 20 repeat "Repeat" I-L0011 "Do a step again and again while a condition holds: a loop, counted or conditional."

::: guess title="Does it ever stop?"
A loop starts with n = 10. Before every round it asks "is n different from 0?", and in every round it subtracts 3 from n. It stops when the answer to the question is no. Will it stop on its own?<br>
(a) yes, when n reaches 0<br>
(b) no, it runs for ever<br>
(c) yes, after ten rounds<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Computers are good at doing the same thing many times without getting bored. A *loop* is a step together with a rule for when to stop. There are two kinds. A *counted* loop runs a number of rounds that is known in advance: do this 5 times. A *conditional* loop keeps going while a question has the answer yes: halve the number while it is even.

@@fig loopflow | The shape of every loop: set up once, ask the question, do the step, go back and ask again. When the answer is no, leave.

::: logic
Every loop has three parts: a *set-up* that runs once, a *question* that is asked before every round, and a *step* that changes something, so that the question can one day get the answer no. If nothing in the step can ever turn the answer into no, the loop never ends. This is true in every language.
:::

**A running total.** Add the numbers from 1 to 5. A box called `total` starts at 0, and each round adds the next number to it. The sign Σ from Axiom 4 is this very loop written as maths.

In symbols: Σ<sub>i=1</sub><sup>5</sup> i = 1 + 2 + 3 + 4 + 5 = 15. Here i runs from 1 to 5. Round by round the box holds 1, then 3, then 6, then 10, then 15: after round k it holds 1 + 2 + … + k.

::: newjava
`for (int i = 1; i <= 5; i++) { ... }` has three parts in the round brackets, separated by semicolons: where to start (`int i = 1`), the question asked before every round (`i <= 5`), and what to do after every round (`i++`, which means "add 1 to i"). Python writes `for i in range(1, 6):`. That hands `i` the values 1, 2, 3, 4, 5 one after another. `range(1, 6)` includes the first number and leaves out the second, the tidy rule from Axiom 3.
:::

```java ex=rep1
int total = 0;                               // the running total starts at nothing
for (int i = 1; i <= 5; i++) {               // i is 1, then 2, then 3, then 4, then 5
    total = total + i;                       // read total, add i, write it back
    System.out.println("round " + i + ": total = " + total);
}
System.out.println("1 + 2 + 3 + 4 + 5 = " + total);
```
```python ex=rep1
total = 0                                    # the running total starts at nothing
for i in range(1, 6):                        # i is 1, then 2, then 3, then 4, then 5
    total = total + i                        # read total, add i, write it back
    print("round " + str(i) + ": total = " + str(total))
print("1 + 2 + 3 + 4 + 5 = " + str(total))
```

**The same job with `while`.** A `for` loop packs the set-up, the question and the move-on into one line. A `while` loop leaves the three parts out in the open, so they are easy to point at.

```java ex=rep2
int total = 0;
int i = 1;                                   // set-up: the counter starts at 1
while (i <= 5) {                             // the question, asked before every round
    total = total + i;                       // the step
    i = i + 1;                               // move on, or the loop never ends
}
System.out.println(total);
```
```python ex=rep2
total = 0
i = 1                                        # set-up: the counter starts at 1
while i <= 5:                                # the question, asked before every round
    total = total + i                        # the step
    i = i + 1                                # move on, or the loop never ends
print(total)
```

**Why a loop is right: the promise.** How can you be sure that a loop gives the right answer without running it by hand? Make a promise about the boxes after every round, and check two things.

::: logic
Pick a promise P(k) about the boxes after round k. If (1) P(0) is true before the first round, and (2) whenever P(k) is true, one more round makes P(k + 1) true, then the promise is true after every round, the last one included. This is the idea of induction (Axiom 26), and it is true in every language.
:::

In symbols: for the running total, P(k) says "total = 1 + 2 + … + k". P(0) says total = 0, the empty sum, which is how the loop starts. If total = 1 + … + k and the round adds k + 1, the new total is 1 + … + k + (k + 1), and that is P(k + 1). When the loop ends k = 5, so total = 15.

**A loop that asks a question.** Halve 100 while it is even. Nobody tells the loop how many rounds to run; the question decides.

```java ex=rep3
int n = 100;
int halvings = 0;
while (n % 2 == 0) {                         // is n even? (the remainder is 0, Axiom 7)
    n = n / 2;                               // halve it
    halvings = halvings + 1;
    System.out.println("n is now " + n);
}
System.out.println("stopped after " + halvings + " halvings, at " + n);
```
```python ex=rep3
n = 100
halvings = 0
while n % 2 == 0:                            # is n even? (the remainder is 0, Axiom 7)
    n = n // 2                               # halve it (// keeps whole numbers)
    halvings = halvings + 1
    print("n is now " + str(n))
print("stopped after " + str(halvings) + " halvings, at " + str(n))
```

In symbols: 100 = 2<sup>2</sup> × 25. The loop strips off every factor 2 and stops at the odd part, 25. The number of halvings, 2, is the exponent. For any n above 0 the loop finds k and m with n = 2<sup>k</sup> × m and m odd.

**Loops inside loops.** The step of a loop may itself be a loop. The inner loop then runs from start to end once for every round of the outer loop. Three rows of four columns make 12 rounds of the inner step.

```java ex=rep4
for (int row = 1; row <= 3; row++) {         // outer loop: one round for each row
    String line = "";
    for (int col = 1; col <= 4; col++) {     // inner loop: 4 rounds for each row
        line = line + String.format("%3d", row * col);
    }
    System.out.println(line);
}
```
```python ex=rep4
for row in range(1, 4):                      # outer loop: one round for each row
    line = ""
    for col in range(1, 5):                  # inner loop: 4 rounds for each row
        line = line + f"{row * col:3d}"
    print(line)
```

The `%3d` and `{...:3d}` pad each number to 3 characters so that the columns line up (Axiom 15 showed them).

In symbols: the inner step runs 3 × 4 = 12 times. Adding up the twelve numbers is a double sum: Σ<sub>row=1</sub><sup>3</sup> Σ<sub>col=1</sub><sup>4</sup> row × col = (1 + 2 + 3) × (1 + 2 + 3 + 4) = 6 × 10 = 60. A loop inside a loop multiplies the work: n rounds outside and n inside is n × n steps (Axiom 27).

::: fact
**Counting up, down and in steps.** Java puts all three parts in the header, so `for (int i = 10; i >= 0; i = i - 2)` counts 10, 8, 6, 4, 2, 0. Python's `range` takes one, two or three numbers: `range(5)` is 0 1 2 3 4, `range(1, 6)` is 1 2 3 4 5, and `range(10, -1, -2)` is 10 8 6 4 2 0. A Python `for` always walks over *things*: a range now, and later (Axiom 23) the numbers in a row or the letters of a word. Java has that form too, written `for (int x : numbers)`.
:::

::: peek title="A neural network is trained by a loop"
Every model you will train in an AI course is trained by a loop of this shape: make a guess, measure how far off it is, nudge the numbers in the boxes, and go round again. The boxes are the model's weights, which are variables (Axiom 19), and the number of rounds can be millions. Shelf card M12 runs a loop of exactly this kind, 2000 rounds, to fit a straight line.
:::

**Two loops that cannot finish.** A loop ends only if its question can turn into no. The first loop steps down from 10 in jumps of 3 and asks "is n still not 0?". It jumps over 0, so the answer is yes for ever. The second one adds a tenth ten times and then compares with 1. To keep this page safe, the first loop has a safety stop that real programs do not have.

```java ex=rep5
int n = 10;
int rounds = 0;
while (n != 0 && rounds < 6) {               // "rounds < 6" is a safety stop here
    n = n - 3;                               // 7, 4, 1, -2, ...: it jumps over 0
    rounds = rounds + 1;
    System.out.println("n = " + n);
}
System.out.println("after " + rounds + " rounds n is still not 0");
```
```python ex=rep5
n = 10
rounds = 0
while n != 0 and rounds < 6:                 # "rounds < 6" is a safety stop here
    n = n - 3                                # 7, 4, 1, -2, ...: it jumps over 0
    rounds = rounds + 1
    print("n = " + str(n))
print("after " + str(rounds) + " rounds n is still not 0")
```
```java ex=rep6 diff
double x = 0;
for (int k = 0; k < 10; k++) {
    x = x + 0.1;                             // ten tenths should make exactly 1
}
System.out.println(x);
System.out.println(x == 1.0);
```
```python ex=rep6 diff
x = 0.0
for k in range(10):
    x = x + 0.1                              # ten tenths should make exactly 1
print(x)
print(x == 1.0)
```

::: story label=documented src=lovelace
In 1843 Ada Lovelace added a set of long notes to her translation of a paper about Charles Babbage's planned Analytical Engine. In one of them she defined a *cycle*: any group of operations that is run more than once. She went on to describe a cycle inside a cycle, and a cycle whose number of rounds changes each time round. We now call these a nested loop and a loop with a changing count. Her sample program for the Bernoulli numbers has a group of operations (numbers 13 to 23 in her table) that is run once more with every step up in the number she asks for. The Engine was never built, so her program was never run on it.
:::

::: breaks
**Four traps.** (1) Off by one: `i < 5` where `i <= 5` was meant adds 1 + 2 + 3 + 4 = 10, not 15. Count the rounds: `range(a, b)` has b − a of them. (2) A question that cannot turn to no: stepping down from 10 by 3 and asking `n != 0` jumps over 0 and runs for ever. Ask `n > 0` instead. (3) Decimals: ten additions of 0.1 do not make exactly 1 (Axiom 11), so a loop that waits for `x == 1.0` never gets there. (4) The halving loop is only right above 0: for n = 0 the question "is n even?" is always yes, because 0 halved is 0, and the loop never ends.
:::

::: try
Change the first loop so that it adds only the even numbers from 2 to 10. What total do you get? (Start at 2 and move on by 2.)
:::

::: later
The sum 1 + 2 + … + n has a shortcut that takes one step instead of n: n × (n + 1) / 2. A loop is the slow way to get the same answer. Counting how many steps a loop takes, and why that matters so much, is Axiom 27. The quick way is a small block in Layer 1.
:::

```java ex=repcheck hidden
boolean ok = true;
for (int n = 0; n <= 200; n++) {             // the running total equals n(n + 1)/2
    int total = 0;
    for (int i = 1; i <= n; i++) {
        total = total + i;
    }
    ok = ok && total == n * (n + 1) / 2;
}
for (int n = 1; n <= 2000; n++) {            // halving finds n = 2^k x m with m odd
    int m = n;
    int k = 0;
    while (m % 2 == 0) {
        m = m / 2;
        k = k + 1;
    }
    ok = ok && m % 2 == 1 && m * (1 << k) == n;
}
int pairs = 0;                               // a loop inside a loop: 7 x 9 rounds
for (int r = 1; r <= 7; r++) {
    for (int c = 1; c <= 9; c++) {
        pairs = pairs + 1;
    }
}
ok = ok && pairs == 63;
String down = "";                            // counting down in steps of 2
for (int i = 10; i >= 0; i = i - 2) {
    down = down + i + " ";
}
ok = ok && down.equals("10 8 6 4 2 0 ");
int evens = 0;                               // the try-it: even numbers 2 to 10
for (int i = 2; i <= 10; i = i + 2) {
    evens = evens + i;
}
ok = ok && evens == 30;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=repcheck hidden
ok = True
for n in range(0, 201):                      # the running total equals n(n + 1)/2
    total = 0
    for i in range(1, n + 1):
        total = total + i
    ok = ok and total == n * (n + 1) // 2
for n in range(1, 2001):                     # halving finds n = 2^k x m with m odd
    m = n
    k = 0
    while m % 2 == 0:
        m = m // 2
        k = k + 1
    ok = ok and m % 2 == 1 and m * (1 << k) == n
pairs = 0                                    # a loop inside a loop: 7 x 9 rounds
for r in range(1, 8):
    for c in range(1, 10):
        pairs = pairs + 1
ok = ok and pairs == 63
down = ""                                    # counting down in steps of 2
for i in range(10, -1, -2):
    down = down + str(i) + " "
ok = ok and down == "10 8 6 4 2 0 "
evens = 0                                    # the try-it: even numbers 2 to 10
for i in range(2, 11, 2):
    evens = evens + i
ok = ok and evens == 30
print("OK" if ok else "WRONG")
```

::: answer
**(b).** The values of n run 10, 7, 4, 1, −2, −5, … They jump over 0 without ever landing on it, so the question never gets the answer no. The loop on this card has a safety stop after six rounds. It prints `n = 7`, `4`, `1`, `-2`, `-5`, `-8` and then `after 6 rounds n is still not 0`. Asking `n > 0` instead would have stopped it.

In symbols: n = 10 − 3k is 0 only if 3k = 10, and no whole number k does that, because 10 is not a multiple of 3.
:::

@@axiom 21 stop "Stop early" I-L0012 "Leave a loop or a function the moment the answer is known: break and return."

::: guess title="Prime or not?"
A prime is a number above 1 that only 1 and itself divide exactly. Is 91 a prime? Write yes or no, and if no, two numbers that multiply to 91: <span class="blank">&nbsp;</span>
:::

**What it is.** A loop that runs to its end costs its full length every time. But often the answer is known long before the end. To *stop early* is to leave the loop the moment you know. Look for the first whole number whose square is bigger than 20. The squares go 1, 4, 9, 16, 25. At 5 you know, and you never look at 6, 7, 8 or any later number.

@@fig scan 8 5 sq | The loop looks at tiles 1 to 5 and stops at the first square above 20, which is 25. It never looks at 6, 7 or 8.

In symbols: k* = the smallest k with k × k > 20, and k* = 5. The loop looks at k = 1, 2, …, k* and goes no further. Had the loop been set to look through 1 to 1,000,000, stopping at 5 would save 1,000,000 − 5 = 999,995 rounds.

::: newjava
`break;` leaves the nearest loop at once and carries on with the line after it. `continue;` skips the rest of this round and starts the next one. Python spells both the same way. `return` is a third way out: it leaves a whole function, and Axiom 22 shows it at work.
:::

```java ex=stop1
int found = -1;                              // -1 means "not found yet"
for (int k = 1; k <= 100; k++) {
    System.out.println("looking at " + k + ": " + k * k);
    if (k * k > 20) {
        found = k;
        break;                               // stop early: leave the loop right now
    }
}
System.out.println("first k with k * k above 20: " + found);
```
```python ex=stop1
found = -1                                   # -1 means "not found yet"
for k in range(1, 101):
    print("looking at " + str(k) + ": " + str(k * k))
    if k * k > 20:
        found = k
        break                                # stop early: leave the loop right now
print("first k with k * k above 20: " + str(found))
```

**Skipping one round with `continue`.** Where `break` ends the whole loop, `continue` only gives up on the current round. Here is the total of 1 to 10, leaving out the multiples of 3.

In symbols: 1 + 2 + … + 10 = 55, and the multiples of 3 are 3 + 6 + 9 = 18, so the loop should end with 55 − 18 = 37.

```java ex=stop2
int total = 0;
for (int i = 1; i <= 10; i++) {
    if (i % 3 == 0) {
        continue;                            // a multiple of 3: skip to the next round
    }
    total = total + i;
}
System.out.println(total);
```
```python ex=stop2
total = 0
for i in range(1, 11):
    if i % 3 == 0:
        continue                             # a multiple of 3: skip to the next round
    total = total + i
print(total)
```

**Stopping at the first divisor: is 91 prime?** A whole number above 1 is *prime* when only 1 and itself divide it exactly. To test a number n, look for a divisor: try d = 2, 3, 4, … and stop at the first d for which `n % d == 0` (Axiom 7). One divisor settles the question, so there is no reason to go on. And there is no need to try every d up to n either.

::: logic
Why can the search stop at the square root? Suppose n = a × b with 2 ≤ a ≤ b. Then a × a ≤ a × b = n, so the smaller factor of any split is at most the square root of n. If none of 2, 3, … up to that point divides n, no split exists, and n is prime. This is true in every language.
:::

In symbols: n = a × b and 2 ≤ a ≤ b ⟹ a<sup>2</sup> ≤ a × b = n. So it is enough to try the divisors d with d<sup>2</sup> ≤ n. For 91 that means d = 2, 3, …, 9, because 9 × 9 = 81 ≤ 91 but 10 × 10 = 100 is too big.

```java ex=stop3
int n = 91;
int divisor = 0;                             // 0 means "no divisor found yet"
for (int d = 2; d * d <= n; d++) {           // try d = 2, 3, ... while d * d <= n
    if (n % d == 0) {                        // d divides n exactly
        divisor = d;
        break;                               // one divisor settles it: stop
    }
}
if (divisor == 0) {
    System.out.println(n + " is prime");
} else {
    System.out.println(n + " = " + divisor + " x " + n / divisor);
}
```
```python ex=stop3
n = 91
divisor = 0                                  # 0 means "no divisor found yet"
d = 2
while d * d <= n:                            # try d = 2, 3, ... while d * d <= n
    if n % d == 0:                           # d divides n exactly
        divisor = d
        break                                # one divisor settles it: stop
    d = d + 1
if divisor == 0:
    print(str(n) + " is prime")
else:
    print(str(n) + " = " + str(divisor) + " x " + str(n // divisor))
```

The loop stops at d = 7, in its sixth round. Change `n` to 97 and it runs through d = 2 to 9 without finding a divisor, and reports that 97 is prime.

**The smallest stop: `&&` and `||`.** AND and OR (Axiom 16) are loops over just two answers. If the left answer of an AND is false, the whole AND is false, and the right side is never looked at. If the left answer of an OR is true, the whole OR is true. That is stopping early at its smallest size, and it is used to guard against mistakes.

In symbols: "∃k ≤ N : P(k)" says that some k up to N has the property P. It is P(1) OR P(2) OR … OR P(N), and a loop for it can stop at the first yes. "∀k ≤ N : P(k)" says that every k up to N has the property. It is P(1) AND P(2) AND … AND P(N), and a loop for it can stop at the first no. The prime test above is a ∃ search for a divisor.

```java ex=stop4
int x = 0;
if (x != 0 && 10 / x > 1) {                  // x != 0 is false, so 10 / x is never run
    System.out.println("10 / x is more than 1");
} else {
    System.out.println("safe: the division was never run");
}
```
```python ex=stop4
x = 0
if x != 0 and 10 / x > 1:                    # x != 0 is False, so 10 / x is never run
    print("10 / x is more than 1")
else:
    print("safe: the division was never run")
```

::: fact
**Both languages skip the right side, so the order matters.** Writing `10 / x > 1 && x != 0` would divide first, and for x = 0 the program stops with an error. Java also has single `&` and `|` on yes-or-no values: those always look at both sides, with no skipping.
:::

**Leaving two loops at once.** Find two different whole numbers a < b, each at most 36, with a × b = 36 and a + b = 13. The search has a loop inside a loop. When the pair is found, both loops should stop, but a plain `break` leaves only the inner one.

```java ex=stop5
int foundA = 0;
int foundB = 0;
search:                                      // a label: a name for the outer loop
for (int a = 1; a <= 36; a++) {
    for (int b = a + 1; b <= 36; b++) {
        if (a * b == 36 && a + b == 13) {
            foundA = a;
            foundB = b;
            break search;                    // leave BOTH loops at once
        }
    }
}
System.out.println("a = " + foundA + ", b = " + foundB);
```
```python ex=stop5
found_a = 0
found_b = 0
done = False                                 # Python has no labels: use a flag instead
for a in range(1, 37):
    for b in range(a + 1, 37):
        if a * b == 36 and a + b == 13:
            found_a = a
            found_b = b
            done = True
            break                            # leaves the inner loop only
    if done:
        break                                # so the outer loop leaves here
print("a = " + str(found_a) + ", b = " + str(found_b))
```

::: fact
**Leaving two loops: Java names the loop, Python raises a flag.** A plain `break` leaves only the loop it is written in. Java can give the outer loop a label and write `break search;` to leave both. Python has no labels: use a flag, as above, or put the search in a function and `return` from inside it (Axiom 22). Python loops also have an odd extra: an `else:` part under a loop runs only if the loop finished *without* a `break`. Java has nothing like it.
:::

**The trap with `continue`.** A `continue` jumps straight back to the question. In a `while` loop, any line below it, including the one that moves the counter on, is skipped. Below, once `i` reaches 2 the counter never moves again. The safety stop ends the demo after 8 rounds; a real loop would run for ever.

```java ex=stop6
int i = 0;
int rounds = 0;
while (i < 5 && rounds < 8) {                // "rounds < 8" is a safety stop here
    rounds = rounds + 1;
    if (i == 2) {
        continue;                            // back to the question: i never moves on
    }
    i = i + 1;
}
System.out.println("i = " + i + " after " + rounds + " rounds");
```
```python ex=stop6
i = 0
rounds = 0
while i < 5 and rounds < 8:                  # "rounds < 8" is a safety stop here
    rounds = rounds + 1
    if i == 2:
        continue                             # back to the question: i never moves on
    i = i + 1
print("i = " + str(i) + " after " + str(rounds) + " rounds")
```

::: story label=documented src=dijkstra-goto,knuth-goto
Before `break` and `return` were common, a programmer who wanted out of a loop wrote a *jump*: a `goto` that sent the computer to some other line, anywhere in the program. In March 1968 Edsger Dijkstra published a short letter arguing that programs were far easier to follow without such jumps. The editor gave it the headline "Go To Statement Considered Harmful"; Dijkstra's own title had been "A Case against the GO TO Statement". In December 1974 Donald Knuth answered with a long paper. He agreed that programs must be clear, but he showed cases where a jump makes them clearer: a search that leaves its loop the moment the value is found, and an error that must leave several nested loops at once. `break` and `return` are the tamed descendants. They can jump only out of the place they are in, and only to one known place.
:::

::: breaks
**Four traps.** (1) The first answer found is the answer only if the question asks for the *first*. The *largest* k with k × k ≤ 20 cannot stop at the first k whose square passes 20: that is 5, and the answer is 4, one step back. (2) A plain `break` leaves only the loop it sits in: in a loop inside a loop, the outer loop carries on. (3) `continue` in a `while` loop skips the lines below it, the counter's move included, so the loop may never end (shown above). (4) Putting the cheap test on the wrong side of `&&`: `x != 0` must come before `10 / x`.
:::

::: try
Change `n` to 97 in the prime test and count the rounds. Then change it to 1000004. In which round does the loop stop now, and why so soon?
:::

```java ex=stopcheck hidden
boolean ok = true;
for (int limit = 0; limit <= 3000; limit++) {      // first k with k * k > limit
    int k = 1;
    while (k * k <= limit) {
        k = k + 1;
    }
    int first = -1;
    for (int j = 1; j <= 100; j++) {
        if (j * j > limit) {
            first = j;
            break;
        }
    }
    ok = ok && first == k && first == (int) Math.floor(Math.sqrt(limit)) + 1;
}
for (int n = 2; n <= 3000; n++) {                  // early stop = full scan
    int early = 0;
    for (int d = 2; d * d <= n; d++) {
        if (n % d == 0) {
            early = d;
            break;
        }
    }
    int slow = 0;
    for (int d = n - 1; d >= 2; d--) {              // no stop: remember the smallest
        if (n % d == 0) {
            slow = d;
        }
    }
    int smallest = 0;
    for (int d = 2; d <= n - 1 && smallest == 0; d++) {
        if (n % d == 0) {
            smallest = d;
        }
    }
    ok = ok && smallest == slow;
    ok = ok && (smallest == 0) == (early == 0);
    ok = ok && (smallest == 0 || early == smallest);
}
int skip = 0;                                       // continue: 55 - 18 = 37
for (int i = 1; i <= 10; i++) {
    if (i % 3 == 0) {
        continue;
    }
    skip = skip + i;
}
ok = ok && skip == 37;
int fa = 0;                                         // labelled break leaves both loops
int fb = 0;
search:
for (int a = 1; a <= 36; a++) {
    for (int b = a + 1; b <= 36; b++) {
        if (a * b == 36 && a + b == 13) {
            fa = a;
            fb = b;
            break search;
        }
    }
}
ok = ok && fa == 4 && fb == 9;
int x = 0;                                          // && skips the right side
boolean guarded = x != 0 && 10 / x > 1;
ok = ok && !guarded;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=stopcheck hidden
import math
ok = True
for limit in range(0, 3001):                        # first k with k * k > limit
    k = 1
    while k * k <= limit:
        k = k + 1
    first = -1
    for j in range(1, 101):
        if j * j > limit:
            first = j
            break
    ok = ok and first == k and first == math.isqrt(limit) + 1
for n in range(2, 3001):                            # early stop = full scan
    early = 0
    d = 2
    while d * d <= n:
        if n % d == 0:
            early = d
            break
        d = d + 1
    slow = 0
    for d in range(n - 1, 1, -1):                   # no stop: remember the smallest
        if n % d == 0:
            slow = d
    smallest = 0
    for d in range(2, n):
        if n % d == 0:
            smallest = d
            break
    ok = ok and smallest == slow
    ok = ok and (smallest == 0) == (early == 0)
    ok = ok and (smallest == 0 or early == smallest)
skip = 0                                            # continue: 55 - 18 = 37
for i in range(1, 11):
    if i % 3 == 0:
        continue
    skip = skip + i
ok = ok and skip == 37
fa = 0                                              # a flag leaves both loops
fb = 0
done = False
for a in range(1, 37):
    for b in range(a + 1, 37):
        if a * b == 36 and a + b == 13:
            fa = a
            fb = b
            done = True
            break
    if done:
        break
ok = ok and fa == 4 and fb == 9
x = 0                                               # and skips the right side
guarded = x != 0 and 10 / x > 1
ok = ok and not guarded
print("OK" if ok else "WRONG")
```

::: answer
**No: 91 = 7 × 13.** It passes the quick tests for 2, 3 and 5, which is why it fools people. The prime test on this card tries d = 2, 3, 4, 5, 6 and then 7. At 7 it has its answer and leaves the loop at once, without looking at 8, 9 or anything further. It prints `91 = 7 x 13`. It never needs to try the second factor, 13, because the smaller factor of any split turns up first.

In symbols: 91 = 7 × 13, and 7 × 7 = 49 ≤ 91, so the loop reaches d = 7 before its own limit d × d ≤ n runs out.
:::

@@axiom 22 call "Call" I-L0013 "Give a sequence of steps a name, then run it by name, passing values in and getting one back."

::: guess title="Does a change?"
A function `bump(x)` adds 10 to x and prints the result. A program makes a box a = 5, calls `bump(a)`, and afterwards prints a. What does it print?<br>
(a) 15<br>
(b) 5<br>
(c) an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Some steps are worth using again and again. A *function* is a group of steps with a name. To run the group you *call* it: you write its name and hand it the values it should work on, called its *arguments*. When the function is done it *returns* one value to the place that called it. You have been calling functions all along: `Math.max`, `Integer.compare` and `print` were written by somebody else. Now you write your own.

In symbols: f(x) = x × x gives f(9) = 81. A function is a rule that turns each input into exactly one output. Its name is f, its input is x, and the output for 9 is written f(9).

::: logic
A call hands the function some values, runs its steps in a private place with boxes of its own, and gives back one answer. The function's own boxes disappear when it returns, and the caller's boxes are left as they were. This is true in every language.
:::

::: newjava
`static int square(int n) { ... }` reads from left to right. `static` is needed for now, so that `main` can call the function without any set-up. `int` is the kind of value handed back. `square` is the name. `(int n)` says what must be handed in and of what kind: `n` is the function's own box for it, called a *parameter*. `return n * n;` ends the call and hands the answer back. A Java file with functions of its own also needs its own `main`, the place where the machine starts running.
:::

::: newpy
`def square(n):` starts a function. The indented lines under it are its steps. No kinds are written. `return n * n` hands the answer back.
:::

```java ex=call1
static int square(int n) {                   // hand in n, get n * n back
    return n * n;
}

public static void main(String[] args) {
    System.out.println(square(9));           // call it with 9: prints 81
    System.out.println(square(4) + square(3));   // two calls: 16 + 9 = 25
}
```
```python ex=call1
def square(n):                               # hand in n, get n * n back
    return n * n

print(square(9))                             # call it with 9: prints 81
print(square(4) + square(3))                 # two calls: 16 + 9 = 25
```

**Functions calling functions.** A function can call another one. Here `sumsq` (the sum of two squares) calls `square` twice. While a function runs, the function that called it waits. The calls stack up like plates: the newest sits on top and runs, and when it returns, it is taken off and the one below carries on.

```java ex=call2
static int square(int n) {
    return n * n;
}

static int sumsq(int x, int y) {             // x * x + y * y, built from square
    return square(x) + square(y);
}

public static void main(String[] args) {
    int a = 3;
    int b = 4;
    System.out.println("3 squared + 4 squared = " + sumsq(a, b));
}
```
```python ex=call2
def square(n):
    return n * n

def sumsq(x, y):                             # x * x + y * y, built from square
    return square(x) + square(y)

a = 3
b = 4
print("3 squared + 4 squared = " + str(sumsq(a, b)))
```

@@fig callstack "main: a = 3, b = 4" "sumsq: x = 3, y = 4" "square: n = 3" | The moment square(3) is running. main waits for sumsq, and sumsq waits for square. When square returns 9, its box is taken away and sumsq goes on to its second call.

In symbols: sumsq(a, b) = a<sup>2</sup> + b<sup>2</sup>, so sumsq(3, 4) = 9 + 16 = 25 = 5<sup>2</sup>. (3, 4 and 5 are the sides of a right-angled triangle, and that is why 3<sup>2</sup> + 4<sup>2</sup> = 5<sup>2</sup>.) Calls nest just as function notation nests: square(square(2)) = square(4) = 16.

**What goes in is a copy.** The function gets its own box for each parameter, and the box starts as a copy of the value handed in. If the function writes to its box, it changes only the copy. The caller's variable is left as it was.

```java ex=call3
static void bump(int x) {                    // void: it hands nothing back
    x = x + 10;                              // changes only its own box x
    System.out.println("inside bump: x = " + x);
}

public static void main(String[] args) {
    int a = 5;
    bump(a);                                 // x starts as a copy of a's 5
    System.out.println("back in main: a = " + a);
}
```
```python ex=call3
def bump(x):                                 # no return: it hands nothing back
    x = x + 10                               # changes only its own box x
    print("inside bump: x = " + str(x))

a = 5
bump(a)                                      # x starts as a copy of a's 5
print("back in main: a = " + str(a))
```

@@fig callstack "main: a = 5" "bump: x = 5" | While bump runs it has its own box x. It starts as a copy of a's 5. Writing 15 into x leaves a alone.

::: fact
**What is handed in is a copy.** Java passes every argument by value: the function gets its own copy of a number, or a copy of a *reference* (Axiom 24), so it can never change the caller's variable. A function that must give back a changed number does it with `return`. Python hands the function the value under a new name; because numbers and text cannot be changed in place, a Python function cannot change the caller's number either.
:::

**Stopping early with `return`.** In Axiom 21 the third way out of a loop was `return`. Inside a function it does two jobs at once: it stops the loop, and it hands the answer back. Here is the prime test of Axiom 21 as a function. It gives the smallest divisor above 1, or the number itself when there is none.

```java ex=call4
static int smallestDivisor(int n) {          // smallest d above 1 that divides n
    for (int d = 2; d * d <= n; d++) {
        if (n % d == 0) {
            return d;                        // stop early AND leave the function
        }
    }
    return n;                                // no divisor found: n is prime
}

public static void main(String[] args) {
    System.out.println(smallestDivisor(91));        // 7
    System.out.println(smallestDivisor(1000004));   // 2
    System.out.println(smallestDivisor(1000003));   // 1000003, so it is prime
}
```
```python ex=call4
def smallest_divisor(n):                     # smallest d above 1 that divides n
    d = 2
    while d * d <= n:
        if n % d == 0:
            return d                         # stop early AND leave the function
        d = d + 1
    return n                                 # no divisor found: n is prime

print(smallest_divisor(91))                  # 7
print(smallest_divisor(1000004))             # 2
print(smallest_divisor(1000003))             # 1000003, so it is prime
```

The test now has a name, so three different numbers need only one line each. The last one, 1000003, is prime: the loop tried d = 2 to 1000 (999 rounds, not a million) and found nothing.

**A function that forgets to return.** Making an answer is not the same as handing it back. Java notices and refuses. Python does not: a function that reaches its end without a `return` quietly hands back `None`, which means "nothing".

```java ex=call5 expect=compile-error diff
static int square(int n) {
    int r = n * n;                           // made, but never handed back
}
```
```python ex=call5 diff
def square(n):
    r = n * n                                # made, but never handed back

print(square(4))                             # a call with no return hands back None
```

::: fact
**Functions differ in the small print.** Java writes the kind of every parameter and of the answer (`void` when nothing comes back), and a function returns exactly one value. Java also lets several functions share one name if their parameters differ in number or kind. Python writes no kinds, may return several values at once (`return q, r`), and lets a parameter have a default value (`def power(x, n=2):`). In Java the order of the functions in the file does not matter. In Python a function must already be defined when the line that calls it runs. Names follow habit: `smallestDivisor` in Java, `smallest_divisor` in Python.
:::

::: peek title="A neural network is functions calling functions"
A neural network is a function built by calling smaller functions one after another. The first layer takes the input and hands its answer to the second layer, and so on to the last: y = f<sub>3</sub>(f<sub>2</sub>(f<sub>1</sub>(x))). Each layer is a function with its own boxes of numbers, its weights (Axiom 19). Training, which is a loop (Axiom 20), rewrites those boxes.
:::

::: story label=documented src=wilkes
In 1951 Maurice Wilkes, David Wheeler and Stanley Gill, working at Cambridge, published the first textbook on programming. At its heart was a library of ready-made routines for their computer, the EDSAC, kept as paper tapes in a steel cabinet. A programmer copied the tapes that were needed onto the tape of their own program, and the routines were built to be entered and left in a standard way, so that any program could use any routine. The names have changed (subroutine, procedure, function, method) but the idea has not: write the steps once, give them a name, and use them again.
:::

::: breaks
**Four slips.** (1) Forgetting `return`: Java refuses to compile it, but Python quietly hands back `None` (shown above). (2) Handing the arguments in the wrong order: they are matched to the parameters by *position*. `sumsq` does not mind, but a function that subtracts does: `subtract(10, 2)` is 8 and `subtract(2, 10)` is −8. (3) Expecting a function to change the caller's number: it changes only its copy (shown above). (4) Reading a function's own box from outside: the parameter `n` and the box `r` exist only while the call runs, and afterwards the name is unknown (Axiom 19).
:::

::: try
Write `cube(n)`, which gives n × n × n, and use it to print the cube of 2 and of 3. Then write `isPrime(n)` that calls `smallestDivisor`: for n above 1 it is true exactly when the smallest divisor of n is n itself.
:::

::: later
A function may call itself. That is *recursion*, and it needs nothing new: every call gets its own boxes on the stack, the calls pile up, and then they return one by one. The route counting in shelf card M3 uses it. Layer 1 has a block for it.
:::

```java ex=callcheck hidden
static int square(int n) {
    return n * n;
}

static int sumsq(int x, int y) {
    return square(x) + square(y);
}

static void bump(int x) {
    x = x + 10;
}

static int smallestDivisor(int n) {
    for (int d = 2; d * d <= n; d++) {
        if (n % d == 0) {
            return d;
        }
    }
    return n;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = -20; a <= 20; a++) {
        ok = ok && square(a) == a * a;
        for (int b = -20; b <= 20; b++) {
            ok = ok && sumsq(a, b) == a * a + b * b && sumsq(a, b) == sumsq(b, a);
        }
        int copy = a;                        // a function gets a copy
        bump(copy);
        ok = ok && copy == a;
    }
    ok = ok && square(square(2)) == 16 && sumsq(3, 4) == 25;
    for (int n = 2; n <= 5000; n++) {        // early return = scan for the smallest
        int slow = n;
        for (int d = n - 1; d >= 2; d--) {
            if (n % d == 0) {
                slow = d;
            }
        }
        ok = ok && smallestDivisor(n) == slow;
    }
    ok = ok && smallestDivisor(1000003) == 1000003 && smallestDivisor(1000004) == 2;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=callcheck hidden
def square(n):
    return n * n

def sumsq(x, y):
    return square(x) + square(y)

def bump(x):
    x = x + 10

def smallest_divisor(n):
    d = 2
    while d * d <= n:
        if n % d == 0:
            return d
        d = d + 1
    return n

def forgets(n):
    r = n * n

ok = True
for a in range(-20, 21):
    ok = ok and square(a) == a * a
    for b in range(-20, 21):
        ok = ok and sumsq(a, b) == a * a + b * b and sumsq(a, b) == sumsq(b, a)
    copy = a                                 # a function gets a copy
    bump(copy)
    ok = ok and copy == a
ok = ok and square(square(2)) == 16 and sumsq(3, 4) == 25
for n in range(2, 5001):                     # early return = scan for the smallest
    slow = n
    for d in range(n - 1, 1, -1):
        if n % d == 0:
            slow = d
    ok = ok and smallest_divisor(n) == slow
ok = ok and smallest_divisor(1000003) == 1000003 and smallest_divisor(1000004) == 2
ok = ok and forgets(4) is None
print("OK" if ok else "WRONG")
```

::: answer
**(b), 5.** A call hands the function a *copy* of the 5, in a box of the function's own. The function adds 10 to its copy and the copy disappears when the function returns. The box a in the caller is never touched. The program on this card prints `inside bump: x = 15` and then `back in main: a = 5`.

In symbols: x ← a gives x = 5 (a copy). Then x ← x + 10 gives x = 15. Meanwhile a is still 5.
:::
