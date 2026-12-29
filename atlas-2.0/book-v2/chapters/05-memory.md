<!-- V2 · 2026-12-28 20:29 CST -->
@@part memory "Memory" teal

A variable holds one value. Most programs need many: a thousand temperatures, a list of names, the roads between towns. This part has two ideas. *Numbered boxes*: memory as one long row of boxes, where the number of a box is all you need to reach it. *References*: a box that holds not a quantity but the number of another box, so that one thing can point at another. Two short interludes then show how the everyday containers (lists, sets, maps, queues and stacks) are made from these two ideas, and how to tell whether two things are the *same* or only *look the same*.

@@axiom 23 numbered "Numbered box" I-L0015 "Memory is a row of boxes numbered from zero, and box i can be reached in one step, whatever i is."

::: guess title="Which box?"
A table with 2 rows and 3 columns is stored as one long row of 6 boxes, numbered from 0: first the three boxes of row 0, then the three boxes of row 1. Rows and columns are counted from 0 as well. In which box of the long row does row 1, column 2 land? Write the box number: <span class="blank">&nbsp;</span>
:::

**What it is.** A variable (Axiom 19) is one box with a name. A computer's memory is a huge row of boxes, and the boxes have numbers instead of names: 0, 1, 2, 3, and so on. To use one you say its number. An *array* (Java) or a *list* (Python) is a stretch of such boxes, usually all holding the same kind of thing, that gets a single name for the whole stretch. The name says where the stretch starts, and the number says which box in it.

@@fig boxrow 18 21 19 25 23 | A row of five boxes holding five temperatures. The number below a box counts how many boxes come before it, so the first box is number 0 and the last is number 4.

::: logic
Box number i can be read or written directly, however big i is. Reading box 7 does not mean walking past boxes 0 to 6: the machine works out where box 7 is and goes straight there. That reach by number, counted as one step, is a promise the machine makes, and half the blocks in this book depend on it. This is true in every language.
:::

In symbols: if a row starts at address s and each box takes b bytes, box i sits at address s + i × b. For a row of 4-byte numbers that starts at 1000, box 7 is at 1000 + 7 × 4 = 1028. One multiplication and one addition, whatever i is. This is also why the first box is number 0: it sits 0 boxes after the start (Axiom 3).

**Making a row, reading it, writing it.**

::: newjava
`int[] temps = {18, 21, 19, 25, 23};` makes a row of whole numbers called `temps`. The `[]` after `int` says "a row of". `temps[0]` is box 0, `temps[2] = 20;` writes box 2, and `temps.length` is how many boxes there are. A Java row cannot change its length once it is made. Python's `[...]` makes a *list*; `len(temps)` is its length, and unlike a Java row a list can grow (Interlude A).
:::

```java ex=arr1
int[] temps = {18, 21, 19, 25, 23};          // a row of 5 boxes, numbered 0 to 4
System.out.println(temps[0]);                // read box 0: 18
System.out.println(temps[4]);                // read box 4, the last one: 23
temps[2] = 20;                               // write box 2: the 19 is replaced
System.out.println(temps.length);            // how many boxes: 5
int total = 0;
for (int i = 0; i < temps.length; i++) {     // visit every box: 0, 1, 2, 3, 4
    total = total + temps[i];
}
System.out.println("total " + total);
```
```python ex=arr1
temps = [18, 21, 19, 25, 23]                 # a row of 5 boxes, numbered 0 to 4
print(temps[0])                              # read box 0: 18
print(temps[4])                              # read box 4, the last one: 23
temps[2] = 20                                # write box 2: the 19 is replaced
print(len(temps))                            # how many boxes: 5
total = 0
for i in range(len(temps)):                  # visit every box: 0, 1, 2, 3, 4
    total = total + temps[i]
print("total " + str(total))
```

**The best so far.** A variable, a loop and a row together find the highest temperature. The variable `best` starts as the first box. Each round compares the next value with it and overwrites it when the new one is higher.

::: newjava
`for (int t : temps) { ... }` hands `t` each value of the row in turn, so no box numbers are needed. Python writes `for t in temps:`.
:::

```java ex=arr2
int[] temps = {18, 21, 20, 25, 23};
int best = temps[0];                         // best so far: start with the first box
for (int t : temps) {                        // t is each value in turn
    if (t > best) {
        best = t;                            // a new best: overwrite the old one
    }
}
System.out.println("highest " + best);
```
```python ex=arr2
temps = [18, 21, 20, 25, 23]
best = temps[0]                              # best so far: start with the first box
for t in temps:                              # t is each value in turn
    if t > best:
        best = t                             # a new best: overwrite the old one
print("highest " + str(best))
```

In symbols: after the loop has looked at k boxes, best = max(t<sub>0</sub>, …, t<sub>k−1</sub>). That is the promise P(k) of Axiom 20. At the start k = 1 and best = t<sub>0</sub>. Each round keeps the promise true, so after the last box best is the largest of all.

**Off the end of the row.** A row of 5 boxes has boxes 0 to 4. Asking for box 5 is a mistake, and both languages stop the program with an error. Both are caught here, only so that the message can be shown.

::: newjava
`try { ... } catch (ArrayIndexOutOfBoundsException e) { ... }` is Java's twin of Python's `try` and `except` (Axiom 19). It runs the first block, and if that stops with an error of the named kind it runs the second block, with the error in `e`. `e.getMessage()` is the error's text.
:::

```java ex=arr3 diff
int[] temps = {18, 21, 19, 25, 23};
try {
    System.out.println(temps[5]);            // the last box is number 4: no box 5
} catch (ArrayIndexOutOfBoundsException e) {
    System.out.println("Java stops: " + e.getMessage());
}
try {
    System.out.println(temps[-1]);           // Java has no box -1
} catch (ArrayIndexOutOfBoundsException e) {
    System.out.println("Java stops: " + e.getMessage());
}
```
```python ex=arr3 diff
temps = [18, 21, 19, 25, 23]
try:
    print(temps[5])                          # the last box is number 4: no box 5
except IndexError as e:
    print("Python stops:", e)
print(temps[-1])                             # Python counts back from the end: 23
```

Python's negative numbers are handy (`temps[-1]` is the last box), but they hide mistakes. A program that works out `i - 1` at i = 0 gets box −1, which Java refuses and Python quietly accepts as the *last* box. The program carries on with the wrong number.

::: fact
**Rows differ between the languages.** A Java row has a fixed length and a fixed kind of item. `new int[5]` is five boxes that all start as 0. A Python list can grow, can hold different kinds of things in one row, and accepts negative numbers to count from the end. Java's `int[]` stores the numbers themselves, side by side, which makes it compact and fast. Python's list stores a reference to each item (Axiom 24).
:::

**A table is a row of rows.** A table with 2 rows and 3 columns can be written as a row of two rows. The number in row 1, column 2 is `grid[1][2]`: first pick the row, then pick the box in it. The machine itself has only one long row of boxes, so a table can also be stored flat, the first row followed by the second.

```java ex=arr4
int[][] grid = {{1, 2, 3}, {4, 5, 6}};       // a row of 2 rows, each a row of 3
System.out.println(grid[1][2]);              // row 1, column 2: 6
System.out.println(grid.length + " rows, " + grid[0].length + " columns");
int[] flat = {1, 2, 3, 4, 5, 6};             // the same six numbers, one long row
int columns = 3;
System.out.println(flat[1 * columns + 2]);   // row 1, column 2 again: box 5
```
```python ex=arr4
grid = [[1, 2, 3], [4, 5, 6]]                # a row of 2 rows, each a row of 3
print(grid[1][2])                            # row 1, column 2: 6
print(str(len(grid)) + " rows, " + str(len(grid[0])) + " columns")
flat = [1, 2, 3, 4, 5, 6]                    # the same six numbers, one long row
columns = 3
print(flat[1 * columns + 2])                 # row 1, column 2 again: box 5
```

In symbols: in a table with c columns, the number in row r and column k is box r × c + k of the long row. For (r, k) = (1, 2) and c = 3 that is 1 × 3 + 2 = 5, and box 5 holds the sixth number, 6. Shelf card M10 stores a matrix this way.

**Text is a row of characters.** A piece of text is a row of characters (Axiom 12), numbered from 0 like any other row. The characters are small whole numbers, so they can be subtracted.

```java ex=arr5
String word = "banana";
System.out.println(word.length());           // 6 characters
System.out.println(word.charAt(0));          // the first character, box 0: b
System.out.println(word.charAt(word.length() - 1));   // the last character: a
System.out.println(word.charAt(1) - word.charAt(0));  // 'a' - 'b' is -1
```
```python ex=arr5
word = "banana"
print(len(word))                             # 6 characters
print(word[0])                               # the first character, box 0: b
print(word[len(word) - 1])                   # the last character: a
print(ord(word[1]) - ord(word[0]))           # 'a' - 'b' is -1
```

Text can be read by box number, but it cannot be written that way. A piece of text is fixed once it is made. To "change" a letter you make a new text from the old one.

```java ex=arr6 expect=compile-error diff
String word = "banana";
word.charAt(0) = 'B';                        // write into box 0 of the text?
```
```python ex=arr6 diff
word = "banana"
try:
    word[0] = "B"                            # write into box 0 of the text?
except TypeError as e:
    print("Python stops:", e)
print("B" + word[1:])                        # a new text: B, then boxes 1 onwards
```

Java's `"B" + word.substring(1)` does the same as Python's `"B" + word[1:]`: the new first letter, then the old text from box 1 onwards.

::: story label=documented src=vonneumann
In 1945 John von Neumann wrote a draft report on a planned computer, the EDVAC. It described a memory made of numbered places, each able to hold a number, and it said that the same memory should hold the program's instructions as well as its data. Nearly every computer since has worked this way, which is why such a machine is called a von Neumann machine.
:::

::: breaks
**Four slips.** (1) Off by one: a row of n boxes is numbered 0 to n − 1, so a loop that runs to `i <= temps.length` reads one box too far and the program stops. (2) A number outside the row stops a Java program (shown above). Python stops too, except for negative numbers, which count from the end: `temps[i - 1]` at i = 0 quietly reads the last box. (3) A Java row cannot grow. To hold more you make a longer row and copy, or use a list, which does that for you (Interlude A). (4) Text cannot be changed box by box: you build a new text.
:::

::: try
Change the "best so far" program so that it finds the *lowest* temperature. Then make it find the *position* of the highest one, keeping the position in a second variable.
:::

::: later
Because box i is one step away whatever i is, a program can jump straight to the middle of a sorted row and throw half of it away with one comparison. That is what makes binary search work. Shelf card M2 counts its halvings.
:::

```java ex=arrcheck hidden
boolean ok = true;
int[] t = {18, 21, 19, 25, 23};
t[2] = 20;
int total = 0;
for (int i = 0; i < t.length; i++) {
    total = total + t[i];
}
ok = ok && total == 107 && t.length == 5 && t[0] == 18 && t[4] == 23;
long state = 12345;                          // the best so far, against a plain scan
for (int round = 0; round < 500; round++) {
    int[] row = new int[1 + round % 9];
    for (int i = 0; i < row.length; i++) {
        state = (state * 1103515245L + 12345L) % 2147483648L;
        row[i] = (int) (state % 201) - 100;
    }
    int best = row[0];
    for (int v : row) {
        if (v > best) {
            best = v;
        }
    }
    int[] sorted = row.clone();
    java.util.Arrays.sort(sorted);
    ok = ok && best == sorted[sorted.length - 1];
}
int[][] g = new int[6][7];                   // table position = r * c + k
int[] flat = new int[42];
for (int r = 0; r < 6; r++) {
    for (int k = 0; k < 7; k++) {
        g[r][k] = r * 10 + k;
        flat[r * 7 + k] = r * 10 + k;
    }
}
for (int r = 0; r < 6; r++) {
    for (int k = 0; k < 7; k++) {
        ok = ok && flat[r * 7 + k] == g[r][k];
    }
}
String w = "banana";
ok = ok && w.length() == 6 && w.charAt(0) == 'b' && w.charAt(w.length() - 1) == 'a';
ok = ok && w.charAt(1) - w.charAt(0) == -1 && ("B" + w.substring(1)).equals("Banana");
boolean stopped = false;
try {
    int boom = t[t.length];
} catch (ArrayIndexOutOfBoundsException e) {
    stopped = true;
}
ok = ok && stopped;
System.out.println(ok ? "OK" : "WRONG");
```
```python ex=arrcheck hidden
ok = True
t = [18, 21, 19, 25, 23]
t[2] = 20
total = 0
for i in range(len(t)):
    total = total + t[i]
ok = ok and total == 107 and len(t) == 5 and t[0] == 18 and t[4] == 23
state = 12345                                # the best so far, against a plain scan
for round_no in range(500):
    row = []
    for i in range(1 + round_no % 9):
        state = (state * 1103515245 + 12345) % 2147483648
        row.append(state % 201 - 100)
    best = row[0]
    for v in row:
        if v > best:
            best = v
    ok = ok and best == sorted(row)[-1]
g = [[0] * 7 for _ in range(6)]              # table position = r * c + k
flat = [0] * 42
for r in range(6):
    for k in range(7):
        g[r][k] = r * 10 + k
        flat[r * 7 + k] = r * 10 + k
for r in range(6):
    for k in range(7):
        ok = ok and flat[r * 7 + k] == g[r][k]
w = "banana"
ok = ok and len(w) == 6 and w[0] == "b" and w[len(w) - 1] == "a"
ok = ok and ord(w[1]) - ord(w[0]) == -1 and "B" + w[1:] == "Banana"
stopped = False
try:
    boom = t[len(t)]
except IndexError:
    stopped = True
ok = ok and stopped and t[-1] == t[len(t) - 1]
print("OK" if ok else "WRONG")
```

::: answer
**Box 5.** Row 0 fills boxes 0, 1 and 2, so row 1 starts at box 3. Column 2 is two boxes further on, and 3 + 2 = 5. The grid program on this card reads the same entry two ways: as row 1, column 2 of the table, and as box `1 * columns + 2` of the long row. Both give 6.

In symbols: box = row × columns + column = 1 × 3 + 2 = 5. Each row is `columns` boxes long, so row r starts at box r × columns.
:::

@@axiom 24 reference "Reference" I-L0016 "A box can hold the number of another box, so one thing can point at another."

::: guess title="Pick one"
In Python, `a = [1, 2, 3]` makes a list, then `b = a` is written, and then `b[0] = 99`. What does `a[0]` hold now? (Java's rows behave the same way.)<br>
(a) 1<br>
(b) 99<br>
(c) an error message<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** In Axiom 23 every box has a number. So a box can hold *a box number* instead of a quantity: "the thing you want is in box 7". Such a box is a *reference* (some languages say *pointer*). To *follow* it is to go to the box it names. The box that holds the reference and the box it points at are two different boxes, so references can make a chain: box 0 points at box 2, box 2 points at box 1, and so on until a reference that says "nothing more".

Here is the smallest example. A word is stored in three boxes, but not in order: box 0 holds `c`, box 1 holds `t` and box 2 holds `a`. A second row, `after`, says for each box which box comes next. Reading starts at box 0.

@@fig chain c@0 a@2 t@1 | Box 0 says "go to box 2 next". Box 2 says "go to box 1 next". Box 1 says −1, which here means "nothing more". Following the references spells c, a, t.

```java ex=ref1
char[] letter = {'c', 't', 'a'};             // box 0: c, box 1: t, box 2: a
int[] after = {2, -1, 1};                    // after[i]: the box that comes after box i
String word = "";
int at = 0;                                  // start at box 0
while (at != -1) {                           // -1 means "nothing more"
    word = word + letter[at];                // read the letter in this box
    at = after[at];                          // follow the reference to the next box
}
System.out.println(word);
```
```python ex=ref1
letter = ["c", "t", "a"]                     # box 0: c, box 1: t, box 2: a
after = [2, -1, 1]                           # after[i]: the box that comes after box i
word = ""
at = 0                                       # start at box 0
while at != -1:                              # -1 means "nothing more"
    word = word + letter[at]                 # read the letter in this box
    at = after[at]                           # follow the reference to the next box
print(word)
```

In symbols: the references are a function (Axiom 22): after(0) = 2, after(2) = 1, after(1) = −1. Two steps from box 0 land on after(after(0)) = after(2) = 1. The loop keeps applying `after` until it meets −1.

::: logic
A reference is a *place*, not a *quantity*. The number in `after[0]` does not say "how many", it says "where". That one change of meaning lets data of any shape be built from boxes: lists, trees, maps of roads. This is true in every language.
:::

**Names that refer.** Real programs hold references all the time without showing them. In both languages, a variable that names a row (or any object) does not hold the row itself. It holds a reference to where the row lives. A number is different: its box holds the number itself (Axiom 19). The result is surprising the first time. When you write `b = a` for a row, the *reference* is copied, so there is still just one row, now with two names.

::: newjava
`Arrays.copyOf(a, a.length)` makes a new row of the same length and copies the numbers across. `a == b` between two rows asks whether both names refer to the very same row. Python's `list(a)` makes a new list with the same items, and `a is b` asks the same question as Java's `==` between references (Interlude B).
:::

```java ex=ref2 diff
import java.util.Arrays;

int[] a = {1, 2, 3};
int[] b = a;                                 // copies the REFERENCE: one row, two names
b[0] = 99;                                   // write through b...
System.out.println("a[0] = " + a[0]);        // ...and a sees it: 99
int[] c = Arrays.copyOf(a, a.length);        // a real copy: a new row
c[1] = 55;
System.out.println("a[1] = " + a[1] + ", c[1] = " + c[1]);
System.out.println(a == b);                  // the same row? true
System.out.println(a == c);                  // the same row? false
```
```python ex=ref2 diff
a = [1, 2, 3]
b = a                                        # copies the REFERENCE: one row, two names
b[0] = 99                                    # write through b...
print("a[0] = " + str(a[0]))                 # ...and a sees it: 99
c = list(a)                                  # a real copy: a new list
c[1] = 55
print("a[1] = " + str(a[1]) + ", c[1] = " + str(c[1]))
print(a is b)                                # the same list? True
print(a is c)                                # the same list? False
```

@@fig alias "99 2 3" "1 55 3" | The state at the end of the program above. a and b are two names for one row. c is a row of its own, so writing 55 into it left the first row alone.

**What a function can and cannot change.** Axiom 22 said that a function gets a copy of what is handed in. For a row, the thing copied is the reference. So the function and the caller now share one row: the function *can* write into it, and the caller will see the change. What the function cannot do is make the caller's name point at a different row. Giving its own parameter a new row changes only its own copy of the reference.

::: newjava
`new int[] {7, 7, 7}` makes a brand-new row holding 7, 7, 7. `Arrays.toString(row)` turns a whole row into text such as `[0, 6, 7]`. Printing a row directly would show only a code for its place in memory.
:::

```java ex=ref3
import java.util.Arrays;

static void change(int[] row) {
    row[0] = 0;                              // writes into the shared row
    row = new int[] {7, 7, 7};               // points only this name elsewhere
    row[1] = 8;                              // so this write goes into the new row
}

public static void main(String[] args) {
    int[] data = {5, 6, 7};
    change(data);
    System.out.println(Arrays.toString(data));
}
```
```python ex=ref3
def change(row):
    row[0] = 0                               # writes into the shared list
    row = [7, 7, 7]                          # points only this name elsewhere
    row[1] = 8                               # so this write goes into the new list

data = [5, 6, 7]
change(data)
print(data)
```

**A reference to nothing.** A reference may also point at nothing at all. Java calls this `null`, and Python calls it `None`. Following such a reference stops the program, because there is no box to go to.

```java ex=ref4 diff
String name = null;                          // a reference to nothing
try {
    System.out.println(name.length());       // follow it: there is nothing there
} catch (NullPointerException e) {
    System.out.println("Java stops: NullPointerException");
}
```
```python ex=ref4 diff
name = None                                  # a reference to nothing
try:
    print(len(name))                         # follow it: there is nothing there
except TypeError as e:
    print("Python stops:", e)
```

::: fact
**Which things are held by reference?** In Java the eight basic kinds (`int`, `long`, `double`, `boolean`, `char` and the rest) are held directly in their box. Everything else, rows, text and every object, is held by reference. In Python every value is an object and every name is a reference. Numbers and text cannot be changed in place, so for them the sharing never shows. Both languages free an object when no reference to it is left: this is called *garbage collection*.
:::

**The same row twice.** A grid made by repeating one row is a classic trap. The grid holds the same reference twice, so there is only one row.

```java ex=ref5
import java.util.Arrays;

int[] row = {0, 0, 0};
int[][] grid = {row, row};                   // two entries, but ONE row
grid[0][1] = 5;                              // write into "row 0"...
System.out.println(Arrays.toString(grid[1]));   // ...and row 1 changed too
```
```python ex=ref5
row = [0, 0, 0]
grid = [row, row]                            # two entries, but ONE row
grid[0][1] = 5                               # write into "row 0"...
print(grid[1])                               # ...and row 1 changed too
```

In Python the same slip hides inside `[[0] * 3] * 2`, which repeats the one inner list. `[[0] * 3 for _ in range(2)]` makes a new inner list for each row. In Java, `new int[2][3]` makes separate rows.

::: story label=documented src=mccarthy
The list-processing languages of the late 1950s built their data from small *cells*, each holding a value and the place of the next cell. John McCarthy's 1960 paper on Lisp describes such cells. A chain of cells has an advantage over a row of numbered boxes: to add something in the middle you change one reference, and nothing else has to move.
:::

::: breaks
**Four slips.** (1) `b = a` on a row or list copies the reference, not the row: two names, one row. A write through either name shows through the other. Make a real copy when you need one. (2) A copy of a row of rows copies only the outer row, so the inner rows are still shared. (3) A function can write into a row it is given, but it cannot make the caller's name point somewhere else (shown above). (4) Following a reference to nothing (`null`, `None`) stops the program. Check before you follow.
:::

::: try
In the "cat" program, change `after` and the starting box so that the word comes out as "act". The letters stay where they are: only the references and the start change.
:::

::: later
Give each box *two* references and you can build a tree. Let boxes point back at each other and you have a graph (shelf card M11). A cell that points at the next cell is a linked list. Later layers build all three out of this one idea.
:::

```java ex=refcheck hidden
static void change(int[] row) {
    row[0] = 0;
    row = new int[] {7, 7, 7};
    row[1] = 8;
}

public static void main(String[] args) {
    boolean ok = true;
    char[] letter = {'c', 't', 'a'};
    int[] after = {2, -1, 1};
    String w = "";
    for (int at = 0; at != -1; at = after[at]) {
        w = w + letter[at];
    }
    ok = ok && w.equals("cat");
    int[] after2 = {1, -1, 0};               // the try-it: a, c, t from box 2
    w = "";
    for (int at = 2; at != -1; at = after2[at]) {
        w = w + letter[at];
    }
    ok = ok && w.equals("act");
    int[] a = {1, 2, 3};
    int[] b = a;
    b[0] = 99;
    int[] c = java.util.Arrays.copyOf(a, a.length);
    c[1] = 55;
    ok = ok && a[0] == 99 && a[1] == 2 && c[1] == 55 && a == b && a != c;
    int[] data = {5, 6, 7};
    change(data);
    ok = ok && data[0] == 0 && data[1] == 6 && data[2] == 7;
    int[][] grid = {{1, 2}, {3, 4}};         // a copy of a row of rows is shallow
    int[][] copy = java.util.Arrays.copyOf(grid, grid.length);
    copy[0][0] = 100;
    ok = ok && grid[0][0] == 100 && copy[0] == grid[0];
    int[] row = {0, 0, 0};
    int[][] twice = {row, row};
    twice[0][1] = 5;
    ok = ok && twice[1][1] == 5;
    int[][] separate = new int[2][3];
    separate[0][1] = 5;
    ok = ok && separate[1][1] == 0;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=refcheck hidden
def change(row):
    row[0] = 0
    row = [7, 7, 7]
    row[1] = 8

ok = True
letter = ["c", "t", "a"]
after = [2, -1, 1]
w = ""
at = 0
while at != -1:
    w = w + letter[at]
    at = after[at]
ok = ok and w == "cat"
after2 = [1, -1, 0]                          # the try-it: a, c, t from box 2
w = ""
at = 2
while at != -1:
    w = w + letter[at]
    at = after2[at]
ok = ok and w == "act"
a = [1, 2, 3]
b = a
b[0] = 99
c = list(a)
c[1] = 55
ok = ok and a[0] == 99 and a[1] == 2 and c[1] == 55 and a is b and a is not c
data = [5, 6, 7]
change(data)
ok = ok and data == [0, 6, 7]
grid = [[1, 2], [3, 4]]                      # a copy of a list of lists is shallow
copy = list(grid)
copy[0][0] = 100
ok = ok and grid[0][0] == 100 and copy[0] is grid[0]
row = [0, 0, 0]
twice = [row, row]
twice[0][1] = 5
ok = ok and twice[1][1] == 5
repeated = [[0] * 3] * 2
repeated[0][1] = 5
separate = [[0] * 3 for _ in range(2)]
separate[0][1] = 5
ok = ok and repeated[1][1] == 5 and separate[1][1] == 0
print("OK" if ok else "WRONG")
```

::: answer
**(b), 99.** The line `b = a` copies the *reference*, the place of the list, and not the list. There is still one list, with two names for it, so a write through `b` shows through `a`. The first program on this card prints `a[0] = 99`. It then makes a real copy with `list(a)` (Java: `Arrays.copyOf`) and shows that a write into the copy leaves `a` alone: `a[1] = 2, c[1] = 55`. The last two lines ask "is it the same list?" and answer true for `a` and `b`, false for `a` and `c`.

In symbols: after b = a, the names a and b hold the same place p. There is one list, at place p, whichever name is used to write into it.
:::

@@chapter containers "Interlude A: Meet the containers" teal

Axioms 23 and 24 gave memory two moves: numbered boxes, and boxes that point. Programs seldom use them raw. They use **containers**: ready-made arrangements of boxes with a *promise* attached, each made to answer one kind of question. Do I need my items in order? Do I only need to know whether I have seen one before? Do I need to look one up by name? Should the oldest leave first, or the newest?

| Container | Its promise | In Java | In Python |
|---|---|---|---|
| Array | a fixed number of boxes, box i in one step | `int[]` | (a list kept at one length) |
| List | like an array, but it grows | `ArrayList<Integer>` | `list` |
| Set | each item at most once; "is it in?" in about one step | `HashSet<Integer>` | `set` |
| Map | each key has one value; find it by its key in about one step | `HashMap<String, Integer>` | `dict` |
| Queue | first in, first out | `ArrayDeque<Integer>` | `collections.deque` |
| Stack | last in, first out | `ArrayDeque<Integer>` | `list` |

The names differ between the languages; the promises do not. Learn the promises. The method names you can look up in a minute.

## A list is a row that grows

A Java array has its length fixed on the day it is made. A list lets you keep adding. Underneath, it is still a row of numbered boxes (Axiom 23). It keeps a few *spare boxes* at the end, and when they run out it makes a longer row, copies everything across, and carries on. The name then points at the new row (Axiom 24).

@@fig room 5 8 | A list of 5 items living in a row of 8 boxes. Adding an item fills box 5. When all 8 boxes are full, the next add makes a longer row and copies the items across.

::: newjava
`ArrayList<Integer> steps = new ArrayList<>();` makes an empty list that holds whole numbers; the `<Integer>` says what it holds (more on that below). `steps.add(x)` puts x at the end. `steps.get(i)` reads box i. `steps.size()` counts the items. `steps.add(i, x)` inserts x at box i. `steps.remove(i)` takes out box i. `steps.contains(x)` asks whether x is in. Printing a list shows its items in square brackets. In Python the same moves are `append(x)`, `steps[i]`, `len(steps)`, `insert(i, x)`, `pop(i)` and `x in steps`.
:::

```java ex=cont1
import java.util.ArrayList;

ArrayList<Integer> steps = new ArrayList<>();   // an empty list of whole numbers
steps.add(4200);                             // add at the end
steps.add(8100);
steps.add(6500);
System.out.println(steps.get(1));            // read box 1: 8100
System.out.println(steps.size());            // how many items: 3
steps.add(1, 7000);                          // insert at box 1: later items move up
System.out.println(steps);                   // the whole list, printed as text
steps.remove(0);                             // remove box 0: later items move down
System.out.println(steps);
if (steps.contains(6500)) {                  // is 6500 in the list?
    System.out.println("6500 is in the list");
}
```
```python ex=cont1
steps = []                                   # an empty list
steps.append(4200)                           # add at the end
steps.append(8100)
steps.append(6500)
print(steps[1])                              # read box 1: 8100
print(len(steps))                            # how many items: 3
steps.insert(1, 7000)                        # insert at box 1: later items move up
print(steps)                                 # the whole list, printed as text
steps.pop(0)                                 # remove box 0: later items move down
print(steps)
if 6500 in steps:                            # is 6500 in the list?
    print("6500 is in the list")
```

Inserting or removing in the *middle* is not free: every later item has to move one box. In symbols: inserting at box i in a list of n items moves n − i items, so inserting at the front moves all n. Adding at the end moves none.

**How often does a list copy?** One add can be expensive: the add that finds the row full has to copy every item. What matters is the cost *on average*. The next program counts the copies while 1000 items are added to a row that starts with room for just one box. It tries two ways of growing: doubling the length, and adding a fixed 10 boxes. (`Arrays.copyOf(row, n)` makes a new row of length n with the old items copied in first. Python's `row + [0] * k` joins the old list and k zeros into a new, longer list. Either way, every old item is copied.)

```java ex=cont2
import java.util.Arrays;

static int copiesFor(int appends, boolean doubling) {
    int[] row = new int[1];                  // start with room for 1
    int used = 0;
    int copies = 0;
    for (int v = 1; v <= appends; v++) {
        if (used == row.length) {            // full: make a longer row
            int newLength = row.length + 10; // grow by a fixed 10 boxes...
            if (doubling) {
                newLength = row.length * 2;  // ...or by doubling
            }
            row = Arrays.copyOf(row, newLength);   // a longer row, old items copied
            copies = copies + used;          // so many items were copied
        }
        row[used] = v;                       // add at the end
        used = used + 1;
    }
    return copies;
}

public static void main(String[] args) {
    int a = copiesFor(16, true);
    int b = copiesFor(1000, true);
    int c = copiesFor(1000, false);
    System.out.println("16 appends, doubling: " + a + " copies");
    System.out.println("1000 appends, doubling: " + b + " copies");
    System.out.println("1000 appends, +10 boxes: " + c + " copies");
}
```
```python ex=cont2
def copies_for(appends, doubling):
    row = [0]                                # start with room for 1
    used = 0
    copies = 0
    for v in range(1, appends + 1):
        if used == len(row):                 # full: make a longer row
            new_length = len(row) + 10       # grow by a fixed 10 boxes...
            if doubling:
                new_length = len(row) * 2    # ...or by doubling
            row = row + [0] * (new_length - len(row))   # a longer row, old items copied
            copies = copies + used           # so many items were copied
        row[used] = v                        # add at the end
        used = used + 1
    return copies

a = copies_for(16, True)
b = copies_for(1000, True)
c = copies_for(1000, False)
print("16 appends, doubling: " + str(a) + " copies")
print("1000 appends, doubling: " + str(b) + " copies")
print("1000 appends, +10 boxes: " + str(c) + " copies")
```

In symbols: doubling copies 1 item, then 2, then 4, and so on, so for 2<sup>k</sup> appends the copies add up to 1 + 2 + 4 + … + 2<sup>k−1</sup> = 2<sup>k</sup> − 1. That is the all-ones pattern of Axiom 9: 1111<sub>2</sub> = 8 + 4 + 2 + 1 = 15 = 2<sup>4</sup> − 1, so for k = 4 the copies number 15. For 1000 appends the last copy happens at the 513th add and moves 512 items, so the total is 2<sup>10</sup> − 1 = 1023. Growing by a fixed c boxes copies about c + 2c + 3c + … + n, which is roughly n<sup>2</sup> ÷ (2c). With n = 1000 and c = 10 that is about 1000<sup>2</sup> ÷ 20 = 50000 (the program counted 49600). With n = 1 000 000 it is 10<sup>12</sup> ÷ 20 = 5 × 10<sup>10</sup> copies, against about a million for doubling.

::: logic
A list keeps the promise "adding at the end takes about one step, on average" by making each new row a *multiple* of the old one. Growing by a fixed amount breaks the promise: the bigger the list, the more each regrowth costs, and the total cost climbs with the *square* of the size. This holds in every language. I measured both lists on this machine. Java's `ArrayList` starts at 10 boxes and then grows by half again (10, 15, 22, 33, 49, 73, …). Python's `list` grows by about an eighth plus a few boxes (4, 8, 16, 24, 32, 40, 52, 64, …).
:::

## Java's containers hold objects

The Java list above was written `ArrayList<Integer>`, not `ArrayList<int>`. Java will not accept the second:

```java ex=cont3 expect=compile-error diff
import java.util.ArrayList;

ArrayList<int> numbers = new ArrayList<>();  // a list of plain ints?
```
```python ex=cont3 diff
mixed = [3, "three", 3.0]                    # a Python list takes anything
print(mixed)
print(type(mixed[0]).__name__, type(mixed[1]).__name__, type(mixed[2]).__name__)
```

::: newpy
`type(x).__name__` is the name of the kind of thing x is: `int`, `str`, `float`, `list`, and so on.
:::

The reason is the Fact of Axiom 24. An `int` sits directly in its box, whereas a Java container stores *references*, and a reference needs an object to point at. So Java has a small object for each basic kind: `Integer` for `int`, `Double` for `double`, `Character` for `char`, `Boolean` for `boolean`. Wrapping an `int` into an `Integer` is called **boxing**, and taking it out again is **unboxing**. Java does both for you, which is why `steps.add(4200)` and `int x = steps.get(1)` look so innocent. Python has no such split: every value is already an object, so a list takes anything.

::: fact
**An `int[]` and an `ArrayList<Integer>` are not the same shape.** An `int[]` is a million numbers side by side. An `ArrayList<Integer>` is a million references, each pointing at its own small `Integer` object elsewhere in memory. The second takes more memory and more steps to read, which is why Java programs that need speed with large amounts of numbers use `int[]`. An `Integer` can also be `null` (Axiom 24), which an `int` never is: the map example below shows what that causes.
:::

## A set remembers what it has seen

A **set** is a bag that keeps each item once. It does not remember an order and it does not count. It answers one question fast: *is this item in?* A list answers by looking at every box, up to n of them. A set answers in about one step on average, however large it is, because it uses the item itself to work out where to look. Interlude B shows how.

In symbols: a set such as S = {3, 5} holds each value once, so adding 3 again leaves S = {3, 5}. The question "is x in S?" is written x ∈ S, and adding x makes S ∪ {x}.

```java ex=cont4
import java.util.HashSet;

HashSet<Integer> seen = new HashSet<>();     // an empty set of whole numbers
seen.add(3);
seen.add(5);
seen.add(3);                                 // 3 is already in: nothing changes
System.out.println("size " + seen.size());   // 2, not 3
if (seen.contains(5)) {                      // is 5 in the set?
    System.out.println("5 is in the set");
}
if (!seen.contains(4)) {
    System.out.println("4 is not in the set");
}
seen.remove(5);                              // take 5 out
System.out.println("size " + seen.size());   // 1
```
```python ex=cont4
seen = set()                                 # an empty set ({} would make a dict)
seen.add(3)
seen.add(5)
seen.add(3)                                  # 3 is already in: nothing changes
print("size " + str(len(seen)))              # 2, not 3
if 5 in seen:                                # is 5 in the set?
    print("5 is in the set")
if 4 not in seen:
    print("4 is not in the set")
seen.remove(5)                               # take 5 out
print("size " + str(len(seen)))              # 1
```

The question a set answers best is *have I seen this before?* Here it finds the first repeated number in a row, in one pass:

```java ex=cont5
import java.util.HashSet;

int[] values = {4, 8, 15, 16, 23, 8, 42};
HashSet<Integer> seen = new HashSet<>();
for (int v : values) {
    if (seen.contains(v)) {                  // have I seen this before?
        System.out.println("first repeat: " + v);
        break;
    }
    seen.add(v);                             // no: remember it
}
```
```python ex=cont5
values = [4, 8, 15, 16, 23, 8, 42]
seen = set()
for v in values:
    if v in seen:                            # have I seen this before?
        print("first repeat: " + str(v))
        break
    seen.add(v)                              # no: remember it
```

With a list in place of the set, every `contains` would look through up to n boxes, and the whole job would take up to n × n steps. With the set it takes about n.

## A map finds a value by its key

A **map** (Python calls it a *dict*, short for dictionary) stores pairs: a *key* and the *value* that goes with it. You ask with a key and get the value back, like a phone book. Keys are unique; values need not be. Like a set, a map finds a key in about one step.

In symbols: a map is a function (Axiom 22) that you fill in yourself. After counting the letters of "banana", count(a) = 3, count(b) = 1 and count(n) = 2.

::: newjava
`TreeMap<Character, Integer>` is a map from letters to whole numbers that keeps its keys in sorted order. `put(key, value)` stores a pair. `getOrDefault(key, 0)` gives the stored value, or 0 when the key is not there. `get(key)` gives the stored value. `keySet()` is all the keys. The everyday, faster map is `HashMap`, which promises no order at all; a `TreeMap` is used here only so that the printout comes out in a fixed order. In Python, `counts[key] = value` stores a pair, `counts.get(key, 0)` is the twin of `getOrDefault`, and `sorted(counts)` gives the keys in order.
:::

```java ex=cont6
import java.util.TreeMap;

String word = "banana";
TreeMap<Character, Integer> counts = new TreeMap<>();   // letter -> how many
for (int i = 0; i < word.length(); i++) {
    char ch = word.charAt(i);
    counts.put(ch, counts.getOrDefault(ch, 0) + 1);      // old count (or 0), plus 1
}
for (char key : counts.keySet()) {           // a TreeMap lists its keys in order
    System.out.println(key + " " + counts.get(key));
}
```
```python ex=cont6
word = "banana"
counts = {}                                  # letter -> how many
for ch in word:
    counts[ch] = counts.get(ch, 0) + 1       # old count (or 0), plus 1
for key in sorted(counts):                   # sorted, to match the Java order
    print(key, counts[key])
```

**Asking for a key that is not there.** The two languages answer differently, and Java's answer ties back to boxing. `stock.get("plum")` returns `null`, a reference to nothing (Axiom 24). Assigned to a plain `int`, Java has to unbox that `null`, and there is nothing to unbox.

```java ex=cont7 diff
import java.util.HashMap;

HashMap<String, Integer> stock = new HashMap<>();
stock.put("pear", 3);                        // key "pear" holds 3
System.out.println(stock.get("pear"));       // 3
System.out.println(stock.get("plum"));       // no such key: null
try {
    int n = stock.get("plum");               // unwrap "nothing" into an int
    System.out.println(n);
} catch (NullPointerException e) {
    System.out.println("Java stops: NullPointerException");
}
```
```python ex=cont7 diff
stock = {}
stock["pear"] = 3                            # key "pear" holds 3
print(stock["pear"])                         # 3
print(stock.get("plum"))                     # no such key: None
try:
    n = stock["plum"]                        # [] on a missing key stops the program
    print(n)
except KeyError as e:
    print("Python stops: KeyError", e)
```

::: fact
**Order of the keys.** A list and an array keep the order you gave. Python's `dict` keeps the order in which keys were added (promised since Python 3.7), and a Python `set` promises no order. Java's `HashSet` and `HashMap` promise no order: never rely on the order they print in. For an order you can rely on, Java has `TreeMap` and `TreeSet` (sorted) and `LinkedHashMap` (the order of adding).
:::

## A queue serves the oldest first

A **queue** is a line at a shop. Items join at the back and leave from the front, so the first to arrive is the first to leave: *first in, first out*.

@@fig qs queue Ann Bo Cy | A queue of three people. Ann joined first, so she is at the front and leaves first. A new person joins behind Cy.

::: newjava
`ArrayDeque<String> line = new ArrayDeque<>();` makes an empty queue that can also act as a stack. `line.add(x)` joins at the back. `line.peek()` looks at the front without removing it. `line.poll()` removes and returns the front, or gives `null` if the queue is empty. Python's tool is `deque` from the `collections` module: `append(x)` joins at the back, `line[0]` looks at the front and `popleft()` removes it. A plain Python list could do the same with `pop(0)`, but that moves every later item down one box each time (up to n steps), while `popleft` takes one step.
:::

```java ex=cont8
import java.util.ArrayDeque;

ArrayDeque<String> line = new ArrayDeque<>();   // a queue of names
line.add("Ann");                             // join at the back
line.add("Bo");
line.add("Cy");
System.out.println(line.peek());             // look at the front: Ann
System.out.println(line.poll());             // serve the front: Ann leaves
System.out.println(line.poll());             // Bo leaves
System.out.println(line.size() + " still waiting");
```
```python ex=cont8
from collections import deque

line = deque()                               # a queue of names
line.append("Ann")                           # join at the back
line.append("Bo")
line.append("Cy")
print(line[0])                               # look at the front: Ann
print(line.popleft())                        # serve the front: Ann leaves
print(line.popleft())                        # Bo leaves
print(str(len(line)) + " still waiting")
```

Queues organise anything that must be handled in the order it arrived: print jobs, requests to a web server, and the *breadth-first* walk of a graph, which visits the nearest dots first (shelf card M11 introduces graphs).

## A stack serves the newest first

A **stack** is a pile of plates. You put a plate on top and you take a plate from the top, so the last one in is the first one out: *last in, first out*.

@@fig qs stack ")" "]" | The stack after reading the two opening brackets "[(". Each opener pushed the closer it needs. The "]" went in first and sits at the bottom. The ")" went in last and sits on top, so ")" must be the next closer to arrive.

The call stack of Axiom 22 is exactly this: the newest call sits on top and finishes first. An editor's *undo* is a stack too. A classic use is checking brackets. Every closing bracket must match the *newest* opening bracket that is still unclosed. So each opener pushes the closer it will need, and each closer that arrives must be the one on top.

::: newjava
`ArrayDeque<Character>` is the same container as the queue above, used from one end only. `push(x)` puts x on top, `pop()` takes the top one off and returns it, `peek()` looks at the top, and `isEmpty()` asks whether anything is left. (Take care: on an `ArrayDeque`, `push` and `pop` work on the same end, the *front*, while `add` works on the back. Use one set of words per container.) The test `waiting.isEmpty() || waiting.pop() != ch` uses the short-circuit rule of Axiom 21: `pop` runs only when the stack is not empty. In Python, a plain list is a fine stack: `append(x)` pushes and `pop()` pops.
:::

```java ex=cont9 diff
import java.util.ArrayDeque;

static boolean balanced(String text) {
    ArrayDeque<Character> waiting = new ArrayDeque<>();   // closers still owed
    for (int i = 0; i < text.length(); i++) {
        char ch = text.charAt(i);
        if (ch == '(') {
            waiting.push(')');               // an opener: remember the closer it needs
        } else if (ch == '[') {
            waiting.push(']');
        } else if (ch == '{') {
            waiting.push('}');
        } else if (waiting.isEmpty() || waiting.pop() != ch) {
            return false;                    // a closer that is not the one expected
        }
    }
    return waiting.isEmpty();                // nothing may be left owed
}

public static void main(String[] args) {
    System.out.println(balanced("([]{})"));
    System.out.println(balanced("([)]"));
    System.out.println(balanced("(("));
}
```
```python ex=cont9 diff
def balanced(text):
    waiting = []                             # a list used as a stack
    for ch in text:
        if ch == "(":
            waiting.append(")")              # an opener: remember the closer it needs
        elif ch == "[":
            waiting.append("]")
        elif ch == "{":
            waiting.append("}")
        elif len(waiting) == 0 or waiting.pop() != ch:
            return False                     # a closer that is not the one expected
    return len(waiting) == 0                 # nothing may be left owed

print(balanced("([]{})"))
print(balanced("([)]"))
print(balanced("(("))
```

The three texts pass or fail for three different reasons. `([]{})` passes: every closer is the one on top when it arrives. `([)]` fails at the `)`: by then the stack holds `)` and `]` with `]` on top (it came from the `[`), so the closer expected is `]`, not `)`. `((` fails at the end: two closers are still owed.

## Which container for which question

| The question | Reach for | What it costs, for n items |
|---|---|---|
| Item number i, in order | array or list | reading box i: 1 step |
| Have I seen this before? | set | about 1 step |
| What goes with this key? | map | about 1 step |
| Who has waited longest? | queue | take from the front: about 1 step |
| What came last? | stack | take from the top: about 1 step |
| Is x anywhere in this list? | list | up to n steps |

"About 1 step" for a set or a map is an *average*: Interlude B shows when it can go wrong. A list grows by doubling (above), so adding at its end also costs about 1 step on average.

**Keep and derive.** Keep in your head the five promises of the table, the cost of each, and the picture of a stack as a pile and a queue as a line. Derive on the day: the method names (look them up), the growth factors, and which language has which spelling.

::: later
Other containers are built from the same two ideas. A *sorted map* keeps its keys in order using a tree of boxes that point at each other. A *priority queue* hands out the smallest item first using a heap, a tree stored in a numbered row. A *graph* is boxes pointing at boxes (shelf card M11). Layer 1 and the later layers build them one at a time.
:::

```java ex=contcheck hidden
static int copiesFor(int appends, boolean doubling) {
    int[] row = new int[1];
    int used = 0;
    int copies = 0;
    for (int v = 1; v <= appends; v++) {
        if (used == row.length) {
            int newLength = doubling ? row.length * 2 : row.length + 10;
            int[] bigger = new int[newLength];
            for (int i = 0; i < used; i++) {
                bigger[i] = row[i];
                copies = copies + 1;
            }
            row = bigger;
        }
        row[used] = v;
        used = used + 1;
    }
    return copies;
}

static boolean balanced(String text) {
    java.util.ArrayDeque<Character> waiting = new java.util.ArrayDeque<>();
    for (int i = 0; i < text.length(); i++) {
        char ch = text.charAt(i);
        if (ch == '(') {
            waiting.push(')');
        } else if (ch == '[') {
            waiting.push(']');
        } else if (ch == '{') {
            waiting.push('}');
        } else if (waiting.isEmpty() || waiting.pop() != ch) {
            return false;
        }
    }
    return waiting.isEmpty();
}

static boolean balancedByRemoval(String text) {
    String s = text;
    while (s.contains("()") || s.contains("[]") || s.contains("{}")) {
        s = s.replace("()", "").replace("[]", "").replace("{}", "");
    }
    return s.isEmpty();
}

public static void main(String[] args) {
    boolean ok = true;
    for (int n = 1; n <= 3000; n++) {        // doubling: the copies are p - 1, p = least power of 2 >= n
        int p = 1;
        while (p < n) {
            p = p * 2;
        }
        ok = ok && copiesFor(n, true) == p - 1;
    }
    ok = ok && copiesFor(1000, false) == 49600 && copiesFor(1000, false) > 40 * copiesFor(1000, true);
    String alphabet = "()[]{}";               // every text of up to 6 brackets
    for (int len = 0; len <= 6; len++) {
        int total = 1;
        for (int i = 0; i < len; i++) {
            total = total * 6;
        }
        for (int code = 0; code < total; code++) {
            StringBuilder sb = new StringBuilder();
            int rest = code;
            for (int i = 0; i < len; i++) {
                sb.append(alphabet.charAt(rest % 6));
                rest = rest / 6;
            }
            ok = ok && balanced(sb.toString()) == balancedByRemoval(sb.toString());
        }
    }
    ok = ok && balanced("([]{})") && !balanced("([)]") && !balanced("((");
    long state = 99;                         // first repeat: a set against two loops
    for (int round = 0; round < 400; round++) {
        int[] row = new int[1 + round % 12];
        for (int i = 0; i < row.length; i++) {
            state = (state * 1103515245L + 12345L) % 2147483648L;
            row[i] = (int) (state % 15);
        }
        java.util.HashSet<Integer> seen = new java.util.HashSet<>();
        int viaSet = -1;
        for (int v : row) {
            if (seen.contains(v)) {
                viaSet = v;
                break;
            }
            seen.add(v);
        }
        int viaLoops = -1;
        int bestSecond = row.length;
        for (int j = 0; j < row.length; j++) {
            for (int i = 0; i < j; i++) {
                if (row[i] == row[j] && j < bestSecond) {
                    bestSecond = j;
                    viaLoops = row[j];
                }
            }
        }
        ok = ok && viaSet == viaLoops;
    }
    java.util.TreeMap<Character, Integer> counts = new java.util.TreeMap<>();
    for (char ch : "banana".toCharArray()) {
        counts.put(ch, counts.getOrDefault(ch, 0) + 1);
    }
    ok = ok && counts.get('a') == 3 && counts.get('b') == 1 && counts.get('n') == 2 && counts.size() == 3;
    java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<>();   // a queue serves in order of arrival
    int next = 0;
    int served = 0;
    for (int step = 0; step < 3000; step++) {
        state = (state * 1103515245L + 12345L) % 2147483648L;
        if (state % 3 != 0 || q.isEmpty()) {
            q.add(next);
            next = next + 1;
        } else {
            ok = ok && q.poll() == served;
            served = served + 1;
        }
    }
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=contcheck hidden
def copies_for(appends, doubling):
    row = [0]
    used = 0
    copies = 0
    for v in range(1, appends + 1):
        if used == len(row):
            new_length = len(row) * 2 if doubling else len(row) + 10
            bigger = [0] * new_length
            for i in range(used):
                bigger[i] = row[i]
                copies = copies + 1
            row = bigger
        row[used] = v
        used = used + 1
    return copies

def balanced(text):
    waiting = []
    for ch in text:
        if ch == "(":
            waiting.append(")")
        elif ch == "[":
            waiting.append("]")
        elif ch == "{":
            waiting.append("}")
        elif len(waiting) == 0 or waiting.pop() != ch:
            return False
    return len(waiting) == 0

def balanced_by_removal(text):
    s = text
    while "()" in s or "[]" in s or "{}" in s:
        s = s.replace("()", "").replace("[]", "").replace("{}", "")
    return s == ""

ok = True
for n in range(1, 3001):                     # doubling: the copies are p - 1, p = least power of 2 >= n
    p = 1
    while p < n:
        p = p * 2
    ok = ok and copies_for(n, True) == p - 1
ok = ok and copies_for(1000, False) == 49600 and copies_for(1000, False) > 40 * copies_for(1000, True)
alphabet = "()[]{}"                          # every text of up to 6 brackets
for length in range(7):
    for code in range(6 ** length):
        chars = []
        rest = code
        for i in range(length):
            chars.append(alphabet[rest % 6])
            rest = rest // 6
        text = "".join(chars)
        ok = ok and balanced(text) == balanced_by_removal(text)
ok = ok and balanced("([]{})") and not balanced("([)]") and not balanced("((")
state = 99                                   # first repeat: a set against two loops
for round_no in range(400):
    row = []
    for i in range(1 + round_no % 12):
        state = (state * 1103515245 + 12345) % 2147483648
        row.append(state % 15)
    seen = set()
    via_set = -1
    for v in row:
        if v in seen:
            via_set = v
            break
        seen.add(v)
    via_loops = -1
    best_second = len(row)
    for j in range(len(row)):
        for i in range(j):
            if row[i] == row[j] and j < best_second:
                best_second = j
                via_loops = row[j]
    ok = ok and via_set == via_loops
counts = {}
for ch in "banana":
    counts[ch] = counts.get(ch, 0) + 1
ok = ok and counts["a"] == 3 and counts["b"] == 1 and counts["n"] == 2 and len(counts) == 3
from collections import deque
q = deque()                                  # a queue serves in order of arrival
nxt = 0
served = 0
for step in range(3000):
    state = (state * 1103515245 + 12345) % 2147483648
    if state % 3 != 0 or len(q) == 0:
        q.append(nxt)
        nxt = nxt + 1
    else:
        ok = ok and q.popleft() == served
        served = served + 1
print("OK" if ok else "WRONG")
```

@@chapter same "Interlude B: Same or different?" teal

Three questions sound alike. *Is it the very same box? Does it hold the same content? Which one comes first?* Each language has a separate tool for each, and mixing them up is behind some of the oldest bugs in the trade. This interlude takes the three in turn. In the middle it opens up the trick that makes sets and maps fast: the *hash number*.

| The question | In Java | In Python |
|---|---|---|
| Plain numbers: the same number? | `a == b` | `a == b` |
| Two names for one object? | `a == b` | `a is b` |
| The same content? | `a.equals(b)` | `a == b` |
| Which comes first? | `Integer.compare(a, b)`, `a.compareTo(b)` | `a < b`, `sorted(..., key=...)` |
| Which bucket does it go in? | `a.hashCode()` | `hash(a)` |

## Same object, or same content?

A name for an object holds a reference (Axiom 24). So there are two different questions to ask about two names. Do they point at the *same object*? And do the objects they point at hold the *same content*?

@@fig alias "1 2" "1 2" | Rows a and b are one row with two names. Row c is a different row that happens to hold the same numbers: equal content, but not the same row.

In symbols: write a ≡ b for "the same object" and a = b for "equal content". The same object always has equal content (a ≡ b ⟹ a = b), but equal content does not make the same object (a = b does not give a ≡ b). That one-way arrow is the whole story of this section.

```java ex=same1 diff
import java.util.Arrays;

int[] a = {1, 2};
int[] b = a;                                 // the same row, a second name
int[] c = {1, 2};                            // a different row with the same numbers
System.out.println(a == b);                  // the same row?
System.out.println(a == c);                  // the same row?
System.out.println(a.equals(c));             // arrays do not compare their content
System.out.println(Arrays.equals(a, c));     // the same numbers in the same order?
```
```python ex=same1 diff
a = [1, 2]
b = a                                        # the same list, a second name
c = [1, 2]                                   # a different list with the same items
print(a is b)                                # the same list?
print(a is c)                                # the same list?
print(a == c)                                # the same items in the same order?
print(a == [1, 2])                           # the same question, with a fresh list
```

Java's `==` on two names asks "same object?", and an array never answers any other question: even `a.equals(c)` is false, because arrays use the built-in `equals`, which is the same-object question again. `Arrays.equals` is the tool for content. Python's `==` asks about content, and `is` is the tool for identity.

**Plain numbers are the exception, in Java.** An `int` sits directly in its box (Axiom 24), so there is no object to be the same as: `==` compares the numbers. But `Integer`, the wrapped kind from Interlude A, *is* an object.

```java ex=same2 diff
Integer p = 100;                             // a boxed whole number: an object
Integer q = 100;
Integer r = 1000;
Integer s = 1000;
System.out.println(p == q);                  // the same object?
System.out.println(r == s);                  // the same object?
System.out.println(r.equals(s));             // the same number?
int x = 1000;                                // a plain int sits directly in its box
int y = 1000;
System.out.println(x == y);                  // plain numbers: compared as numbers
```
```python ex=same2 diff
p = 100
q = 100
r = 1000
s = 1000
print(p == q)                                # one question for numbers: same number?
print(r == s)
print(r == s)                                # (what Java spells r.equals(s))
x = 1000
y = 1000
print(x == y)
```

Java keeps ready-made `Integer` objects for the numbers −128 to 127 and hands out the same one each time, so `p == q` is true. The language promises that for boxing a constant in that range. For other values it promises nothing: on this machine two boxings of 1000 are two objects, so `r == s` is false. A program that works with 100 and fails with 1000 is a very hard bug to find. The rule never changes: `==` on two names asks about *objects*, and an `Integer` is an object.

**Text is the same story.** Two pieces of text written as `"hello"` in one Java program are one shared object (the language promises that for text written out in the program), so `==` appears to work. That luck is what makes the bug so hard to spot. As soon as one text is built while the program runs, from typing, from a file, or by gluing pieces together, `==` says no.

```java ex=same3 diff
String a = "hello";
String part = "hel";
String c = part + "lo";                      // built at run time: a new text object
System.out.println(a == c);                  // the same object?
System.out.println(a.equals(c));             // the same letters in the same order?
```
```python ex=same3 diff
a = "hello"
part = "hel"
c = part + "lo"                              # built at run time: a new text object
print(a == c)                                # the same letters in the same order?
```

::: logic
"Equal content" is a question that each *kind* of thing answers for itself. For numbers it is "the same value". For text it is "the same letters in the same order". For a row it is "the same items in the same order". The language cannot guess what equal should mean for a kind you invent, so it asks you, and it keeps the answer in one place: `equals` in Java, `__eq__` in Python. "Same object" needs no such answer, which is why it is cheap and never changes. This holds in every language.
:::

**Rows as members of a set.** The same fact causes a classic bug in programs that keep a *set of visited cells*, each cell a pair (row, column). In Java, an `int[]` as a set member is compared by identity, so a set never recognises a fresh row with the same numbers. A `List<Integer>` compares by content and works. Python goes further: a list cannot be a set member at all, and refuses at once. A *tuple* can.

::: newjava
`List.of(1, 2)` makes a fixed list holding 1 and 2. Lists compare by content, so two separate `List.of(1, 2)` are equal, and both can be set members. `HashSet<int[]>` is allowed by the compiler, but identity is all it can use.
:::

::: newpy
`(1, 2)` is a *tuple*: a row that cannot be changed after it is made. Like text, a tuple is compared by content and can go in a set. A list cannot go in a set, because a list can change, and an item whose content changes would be lost.
:::

```java ex=same4 diff
import java.util.HashSet;
import java.util.List;

HashSet<int[]> seen = new HashSet<>();
seen.add(new int[] {1, 2});                  // a row holding 1 and 2
System.out.println(seen.contains(new int[] {1, 2}));   // another row, same numbers
HashSet<List<Integer>> pairs = new HashSet<>();
pairs.add(List.of(1, 2));                    // a list: compared by content
System.out.println(pairs.contains(List.of(1, 2)));
```
```python ex=same4 diff
seen = set()
try:
    seen.add([1, 2])                         # a list cannot be a set member
except TypeError as e:
    print("Python stops:", e)
seen.add((1, 2))                             # a tuple can: compared by content
print((1, 2) in seen)
```

## How a set finds things: the hash number

A list answers *is x in?* by looking at up to n boxes. A set or a map does better by arranging its boxes so that x itself tells you where to look. The arrangement is a **hash table**, and it is built from the two ideas of this part:

1. A row of numbered boxes called **buckets** (Axiom 23).
2. In each bucket, a reference to a short chain of the items that belong there (Axiom 24).

To choose a bucket for an item, turn the item into a whole number, its **hash number** (Java says *hash code*), then take the remainder after dividing by the number of buckets (Axiom 7). To find an item later, compute its bucket again and look *only* there.

In symbols: bucket(x) = h(x) mod m, where h(x) is the hash number and m is the number of buckets. For whole numbers take h(x) = x. With m = 8 buckets, bucket(13) = 13 mod 8 = 5.

@@fig hashrow 8 2:2,10 5:5,13,21 | Eight buckets holding the keys 5, 2, 13, 10 and 21. The keys 5, 13 and 21 all leave remainder 5 when divided by 8, so they share bucket 5. Two keys that want the same bucket are called a collision, and the chain of references in the bucket takes care of it.

The next program builds exactly this table by hand, then looks up three numbers and counts how many stored keys each lookup had to look at.

```java ex=hash1
import java.util.ArrayList;

static String lookup(ArrayList<ArrayList<Integer>> buckets, int key) {
    ArrayList<Integer> chain = buckets.get(key % 8);   // go straight to one bucket
    int looks = 0;
    for (int k : chain) {
        looks = looks + 1;                   // one look at one stored key
        if (k == key) {
            return key + ": found after " + looks + " looks";
        }
    }
    return key + ": not found after " + looks + " looks";
}

public static void main(String[] args) {
    ArrayList<ArrayList<Integer>> buckets = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
        buckets.add(new ArrayList<>());      // 8 empty buckets, numbered 0 to 7
    }
    int[] keys = {5, 2, 13, 10, 21};
    for (int key : keys) {
        buckets.get(key % 8).add(key);       // the bucket is chosen by the remainder
    }
    System.out.println(buckets);
    System.out.println(lookup(buckets, 13));
    System.out.println(lookup(buckets, 29));
    System.out.println(lookup(buckets, 7));
}
```
```python ex=hash1
def lookup(buckets, key):
    chain = buckets[key % 8]                 # go straight to one bucket
    looks = 0
    for k in chain:
        looks = looks + 1                    # one look at one stored key
        if k == key:
            return str(key) + ": found after " + str(looks) + " looks"
    return str(key) + ": not found after " + str(looks) + " looks"

buckets = []
for i in range(8):
    buckets.append([])                       # 8 empty buckets, numbered 0 to 7
for key in [5, 2, 13, 10, 21]:
    buckets[key % 8].append(key)             # the bucket is chosen by the remainder
print(buckets)
print(lookup(buckets, 13))
print(lookup(buckets, 29))
print(lookup(buckets, 7))
```

Looking for 13 went straight to bucket 5 and looked at 2 keys. Looking for 29, which is not stored, also went to bucket 5, looked at all 3 keys there and gave up. Looking for 7 found its bucket empty and looked at nothing. No lookup looked at all five keys. That is the saving.

**Why "about one step" is only an average.** If the keys spread evenly, a table with n keys and m buckets has chains of about n ÷ m keys, so a lookup looks at about n ÷ m of them. Keep m at least as large as n, by growing the row of buckets when it fills (the same doubling as the list of Interlude A), and that is about one look, however large n is. The saving can be lost if the keys are *not* spread. Keys that follow a pattern can all pile into one bucket.

In symbols: the chain length is the load n ÷ m. With 10 keys in 8 buckets the load is 10 ÷ 8 = 1.25. If every key lands in one bucket, the chain holds all n keys and the table has turned into a list.

```java ex=hash2
static int longestChain(int[] keys, int buckets) {
    int[] sizes = new int[buckets];          // how many keys sit in each bucket
    for (int key : keys) {
        sizes[key % buckets] = sizes[key % buckets] + 1;
    }
    int longest = 0;
    for (int s : sizes) {
        if (s > longest) {
            longest = s;
        }
    }
    return longest;
}

public static void main(String[] args) {
    int[] spread = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
    int[] bunched = {8, 16, 24, 32, 40, 48, 56, 64, 72, 80};   // all multiples of 8
    System.out.println("keys 1 to 10, 8 buckets: " + longestChain(spread, 8));
    System.out.println("multiples of 8, 8 buckets: " + longestChain(bunched, 8));
    System.out.println("multiples of 8, 7 buckets: " + longestChain(bunched, 7));
}
```
```python ex=hash2
def longest_chain(keys, buckets):
    sizes = [0] * buckets                    # how many keys sit in each bucket
    for key in keys:
        sizes[key % buckets] = sizes[key % buckets] + 1
    longest = 0
    for s in sizes:
        if s > longest:
            longest = s
    return longest

spread = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
bunched = [8, 16, 24, 32, 40, 48, 56, 64, 72, 80]   # all multiples of 8
print("keys 1 to 10, 8 buckets: " + str(longest_chain(spread, 8)))
print("multiples of 8, 8 buckets: " + str(longest_chain(bunched, 8)))
print("multiples of 8, 7 buckets: " + str(longest_chain(bunched, 7)))
```

Ten keys that are all multiples of 8 leave remainder 0 when divided by 8, so they all sit in bucket 0, and a lookup in that table is a search through a list of ten. The last line shows one cure: with 7 buckets the same ten keys spread out, and the longest chain is 2. A real hash function cures it for any pattern: it *scrambles* the key, so that patterns in the keys do not turn into patterns in the buckets.

::: fact
**What the real ones do.** Java's `HashMap` and `HashSet` are this table with the details done well. The row starts at 16 buckets and doubles when the table holds more than three-quarters as many entries as buckets. I watched it happen in a real `HashMap`: 16 buckets after the first entry, 32 after the 13th, 64 after the 25th and 128 after the 49th. For text, Java's hash number is fixed by the library: for a text of n characters with character codes s<sub>0</sub>, s<sub>1</sub>, … it is s<sub>0</sub> × 31<sup>n−1</sup> + s<sub>1</sub> × 31<sup>n−2</sup> + … + s<sub>n−1</sub>. For "abc" that is (97 × 31 + 98) × 31 + 99 = 96,354. The `HashMap` then mixes the high bits into the low ones and picks the bucket with `(16 − 1) & (h ^ (h >>> 16))`, the mask trick of Axiom 18: bucket 3 for "abc". I checked by looking inside a real `HashMap` that "abc" does sit in bucket 3 of 16. Python's `dict` and `set` arrange their boxes a little differently inside, with the same promise. For text, Python mixes a random value, chosen when the program starts, into the hash number, so `hash("abc")` changes from run to run. That is deliberate, so that nobody can prepare keys that all collide. Never print it, store it or rely on it.
:::

## The promise that makes it work

A lookup works out the bucket from the hash number and looks only there. So if two items count as *equal* but have *different* hash numbers, they may be sent to different buckets, and a lookup will never find the one that is stored. That gives the one rule that both languages share:

> **Equal items must have equal hash numbers.**

In symbols: a = b ⟹ h(a) = h(b). The arrow does not run backwards. Different items may share a hash number: that is only a collision, and the chain copes with it. So h(a) = h(b) does not give a = b.

The first program does it right. It makes a `Point` kind of its own, with a rule for "equal" and a hash number that follows the rule.

::: newjava
`static class Point { ... }` describes a new kind of object with two boxes, `x` and `y`. `Point(int x, int y) { ... }` is its *constructor*, the function that runs when `new Point(1, 2)` makes one. `this.x = x;` stores the argument in the object's own box `x`. Every Java object already has an `equals(Object other)` and a `hashCode()`. The built-in `equals` asks "the same object?", so for a kind of your own you replace both. `@Override` tells the compiler "this replaces a method that already exists", so that a misspelt name is caught. `other instanceof Point` asks "is `other` a Point?", and `(Point) other` then treats it as one.
:::

::: newpy
`class Point:` describes a new kind of object. `__init__(self, x, y)` is its constructor: it runs when `Point(1, 2)` makes one, and `self.x = x` stores the argument in the object's own box `x` (`self` is the object itself). `__eq__` is the method Python calls for `==`, and `__hash__` the one it calls for `hash(...)`. `isinstance(other, Point)` asks "is `other` a Point?".
:::

```java ex=same5 diff
import java.util.HashSet;

public class Main {
    static class Point {
        int x;
        int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Point)) {
                return false;                // not even a Point
            }
            Point p = (Point) other;
            return x == p.x && y == p.y;     // the same x and the same y
        }

        @Override
        public int hashCode() {
            return 31 * x + y;               // equal points give equal numbers
        }
    }

    public static void main(String[] args) {
        Point p = new Point(1, 2);
        Point q = new Point(1, 2);
        System.out.println(p.equals(q));
        System.out.println(p.hashCode() + " " + q.hashCode());
        HashSet<Point> set = new HashSet<>();
        set.add(p);
        set.add(q);                          // equal to p: nothing changes
        System.out.println("size " + set.size());
        System.out.println(set.contains(new Point(1, 2)));
    }
}
```
```python ex=same5 diff
class Point:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __eq__(self, other):
        return isinstance(other, Point) and self.x == other.x and self.y == other.y

    def __hash__(self):
        return 31 * self.x + self.y          # equal points give equal numbers

p = Point(1, 2)
q = Point(1, 2)
print(p == q)
print(hash(p), hash(q))
s = set()
s.add(p)
s.add(q)                                     # equal to p: nothing changes
print("size " + str(len(s)))
print(Point(1, 2) in s)
```

The hash number mixes both fields: `31 * x + y`. Multiplying before adding makes (1, 2) and (2, 1) give different numbers, 33 and 63, which keeps them apart. Any recipe will do if it follows the rule. Use every field that `equals` looks at, and none that it ignores.

**Now break the promise.** Suppose someone decides that two columns of a chart are equal whenever their `x` match, rewrites `equals` to say so, and does not touch `hashCode`.

```java ex=same6 diff
import java.util.HashSet;

public class Main {
    static class Column {
        int x;
        int y;

        Column(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Column)) {
                return false;
            }
            return x == ((Column) other).x;  // equal when the x values match
        }

        @Override
        public int hashCode() {
            return 31 * x + y;               // but this still looks at y as well
        }
    }

    public static void main(String[] args) {
        Column p = new Column(1, 2);
        Column q = new Column(1, 5);
        System.out.println(p.equals(q));     // equal: yes
        System.out.println(p.hashCode() + " " + q.hashCode());
        HashSet<Column> set = new HashSet<>();
        set.add(p);
        System.out.println(set.contains(q)); // is an equal item in the set?
        set.add(q);
        System.out.println("size " + set.size());
    }
}
```
```python ex=same6 diff
class Column:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __eq__(self, other):
        return isinstance(other, Column) and self.x == other.x   # equal if x matches

    def __hash__(self):
        return 31 * self.x + self.y          # but this still looks at y as well

p = Column(1, 2)
q = Column(1, 5)
print(p == q)                                # equal: yes
print(hash(p), hash(q))
s = set()
s.add(p)
print(q in s)                                # is an equal item in the set?
s.add(q)
print("size " + str(len(s)))
```

`p` and `q` are equal, yet their hash numbers are 33 and 36. In a table of 16 buckets those send them to buckets 1 and 4 (33 & 15 and 36 & 15). The lookup for `q` went to bucket 4, found nothing and answered no, while an equal item sat in bucket 1. Adding `q` then stored a second "equal" item, so the set holds two things that it considers the same. Nothing stopped the program and nothing printed an error. It just returns wrong answers.

::: fact
**What happens if you forget the hash number altogether.** In Python, a class that defines `__eq__` and not `__hash__` is *unhashable*: Python refuses to put its objects in a set or use them as dict keys, and tells you so. It protects you. Java does not. If you write `equals` and forget `hashCode`, Java falls back on the built-in hash number, which, as far as is practical, is different for every separate object, so two equal objects land in different buckets and the sets misbehave exactly as above, only with luck deciding which cases fail. Both languages have a shortcut for the common case "equal means every field equal". In Java, `record Point(int x, int y) {}` (Java 16 and later) writes `equals`, `hashCode` and a readable text form from its fields. In Python, `@dataclass(frozen=True)` from the `dataclasses` module does the same. Write your own only when equal should mean something else.
:::

**One more way to lose an item.** The bucket is worked out once, when the item goes in. If you then *change* a field that the hash number uses, its number changes, but it is still sitting in the old bucket. A lookup now goes to the new bucket and finds nothing. The item is in the set and can no longer be found. That is why the keys of a map are best made of things that cannot change: numbers, text, tuples, records.

## Which comes first?

Sorting, "the smallest" and searching in order all need a third question: of two items, *which comes first?* There are only three answers: the first, the second, or neither (they tie). Programs write them as a number that is **negative, zero or positive**, and only the *sign* counts.

In symbols: cmp(a, b) is negative when a < b, zero when a = b and positive when a > b. Whatever rule you write must obey Axiom 14 (if a comes before b and b before c, then a comes before c), or sorting with it gives nonsense.

For whole numbers a tempting shortcut is `a - b`: negative when a is smaller, zero when equal, positive when larger. It is right until the subtraction overflows (Axiom 10).

::: newjava
`Integer.compare(a, b)` gives a negative number, zero or a positive number, without any subtraction, so it cannot overflow. `Integer.signum(n)` turns any number into its sign: −1, 0 or 1.
:::

::: newpy
Python has no built-in `compare` for two values: you ask `a < b` or `a > b`. `True` counts as 1 and `False` as 0 in a sum or difference, so `(a > b) - (a < b)` gives 1, 0 or −1, and the program below wraps that as `compare`.
:::

```java ex=inord1 diff
int a = 2147483647;                          // the largest int
int b = -1;
System.out.println(Integer.compare(a, b));   // the right answer: a is the larger
System.out.println(a - b);                   // the shortcut: the subtraction overflows
int low = Integer.compare(3, 8);
int same = Integer.compare(8, 8);
int high = Integer.compare(8, 3);
System.out.println(low + " " + same + " " + high);
```
```python ex=inord1 diff
def compare(a, b):
    return (a > b) - (a < b)                 # True counts as 1, False as 0

a = 2147483647
b = -1
print(compare(a, b))                         # the right answer: a is the larger
print(a - b)                                 # no overflow: Python's whole numbers grow
low = compare(3, 8)
same = compare(8, 8)
high = compare(8, 3)
print(low, same, high)
```

In symbols: a − b = 2147483647 − (−1) = 2147483648 = 2<sup>31</sup>, which is one more than the largest `int`, 2<sup>31</sup> − 1. It wraps round to −2<sup>31</sup> = −2147483648, a negative number, so the shortcut claims that the largest `int` is *smaller* than −1.

**Text** compares letter by letter, by character code (Axiom 12), up to the first place where the two differ, and then by length if one is the start of the other. Java's `compareTo` returns the difference of the two character codes at that first place. That exact number is not promised, so test only its sign.

```java ex=inord2
String a = "apple";
String b = "banana";
int first = a.compareTo(b);
System.out.println(Integer.signum(first));                 // apple comes first
System.out.println(Integer.signum("pear".compareTo("pear")));   // the same
System.out.println(Integer.signum("pear".compareTo("peach")));  // pear comes after
System.out.println("apple".compareTo("apricot"));    // the exact number: 'p' - 'r'
```
```python ex=inord2
def compare(a, b):
    return (a > b) - (a < b)                 # -1, 0 or 1

print(compare("apple", "banana"))            # apple comes first
print(compare("pear", "pear"))               # the same
print(compare("pear", "peach"))              # pear comes after
print(ord("p") - ord("r"))                   # 'p' - 'r', as in Java
```

**Your own rule.** Real sorting asks for a rule you invent: shortest word first, and alphabetical among words of the same length. In Java the rule is a `Comparator`. Python takes a different route: you give the sort a function, `key`, that turns each item into something that already compares the way you want.

::: newjava
A `Comparator` is a rule that says which of two items comes first. `Comparator.comparingInt(String::length)` builds the rule "compare by length" (`String::length` is a short way to say "the `length` function of String"). `.thenComparing(...)` adds a tie-breaker, and `Comparator.naturalOrder()` is the ordinary order of the items, here alphabetical. `words.sort(rule)` reorders the list in place.
:::

::: newpy
`words.sort(key=f)` reorders the list in place, comparing the values `f(w)` instead of the words themselves. `lambda w: (len(w), w)` is a one-line function: from a word `w` it makes the pair (length, word). Pairs compare first by their first entry and, on a tie, by their second, which is exactly the rule wanted. `sorted(words)` does the same but makes a new list and leaves `words` alone.
:::

```java ex=ord3 diff
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

List<String> words = new ArrayList<>(List.of("pear", "fig", "apple", "kiwi", "date"));
Comparator<String> byLength = Comparator.comparingInt(String::length);
words.sort(byLength.thenComparing(Comparator.naturalOrder()));
System.out.println(words);                   // shortest first; ties in alphabet order
```
```python ex=ord3 diff
words = ["pear", "fig", "apple", "kiwi", "date"]
words.sort(key=lambda w: (len(w), w))        # by the pair: length, then the word
print(words)
```

Both sorts are *stable*: items that tie keep the order they had before. That is guaranteed in both languages, and it lets you sort twice (by the less important rule first, then by the more important) when one rule is awkward to write.

::: breaks
**Six slips.** (1) Java `==` on text, an `Integer`, a row or any object asks "the same object?". Use `.equals`, or `Arrays.equals` for rows. (2) Writing `equals` and forgetting `hashCode`: Java does not warn you, and sets and maps quietly give wrong answers. (3) A hash number built from fields that `equals` ignores, or `equals` built from fields the hash number ignores: the same failure. (4) Changing an object after it went into a set or became a map key. (5) Comparing numbers with `a - b`, which overflows near the ends of the range. (6) Trusting the order in which a hash set or hash map prints.
:::

::: try
Make a record (Java) or a frozen dataclass (Python) called `Point` with two whole-number fields, and put three points into a set, two of them equal. How many does the set hold? Then ask yourself: if points were to count as equal whenever x + y is the same, what would the hash number have to be made from?
:::

::: later
A *sorted* set or map does not use hash numbers at all. It keeps its items in a tree of boxes that point at each other and finds an item by asking `compare` at each step: go left on a negative sign, right on a positive one, stop on zero. Each step halves the search (shelf card M2), so it takes about log n steps instead of about one, and in exchange the items stay in order. Java's `TreeMap` and `TreeSet` work this way.
:::

**Keep and derive.** Keep the three questions (same object? same content? which first?), the one-way arrow a = b ⟹ h(a) = h(b), and the picture of buckets with short chains. Derive on the day: the spelling of `equals`, `compareTo` and `key=`, and the exact hash recipe.

```java ex=samecheck hidden
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public class Main {
    static class Plain {
        int x;
        int y;

        Plain(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    static class Point {
        int x;
        int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Point)) {
                return false;
            }
            Point p = (Point) other;
            return x == p.x && y == p.y;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }

    static class Column {
        int x;
        int y;

        Column(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Column)) {
                return false;
            }
            return x == ((Column) other).x;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }

    record Pt(int x, int y) {}

    static int h(String s) {
        int value = 0;
        for (int i = 0; i < s.length(); i++) {
            value = 31 * value + s.charAt(i);
        }
        return value;
    }

    static boolean less(String a, String b) {
        if (a.length() != b.length()) {
            return a.length() < b.length();
        }
        return a.compareTo(b) < 0;
    }

    public static void main(String[] args) {
        boolean ok = true;
        int[] a = {1, 2};
        int[] b = a;
        int[] c = {1, 2};
        ok = ok && a == b && a != c && !a.equals(c) && Arrays.equals(a, c);
        Integer p = 100;
        Integer q = 100;
        ok = ok && p == q && Integer.valueOf(1000).equals(Integer.valueOf(1000));
        for (int v = -128; v <= 127; v++) {
            ok = ok && Integer.valueOf(v) == Integer.valueOf(v);
        }
        String part = "hel";
        String built = part + "lo";
        ok = ok && built != "hello" && built.equals("hello") && built.intern() == "hello";
        HashSet<List<Integer>> pairs = new HashSet<>();
        pairs.add(List.of(1, 2));
        ok = ok && pairs.contains(List.of(1, 2));
        HashSet<int[]> rows = new HashSet<>();
        rows.add(new int[] {1, 2});
        ok = ok && !rows.contains(new int[] {1, 2});
        ok = ok && !new Plain(1, 2).equals(new Plain(1, 2));
        ok = ok && new Point(1, 2).equals(new Point(1, 2));
        ok = ok && new Point(1, 2).hashCode() == 33 && new Point(2, 1).hashCode() == 63;
        HashSet<Point> set = new HashSet<>();
        set.add(new Point(1, 2));
        set.add(new Point(1, 2));
        ok = ok && set.size() == 1 && set.contains(new Point(1, 2));
        Column c1 = new Column(1, 2);
        Column c2 = new Column(1, 5);
        HashSet<Column> loose = new HashSet<>();
        loose.add(c1);
        ok = ok && c1.equals(c2) && !loose.contains(c2);
        ok = ok && c1.hashCode() == 33 && c2.hashCode() == 36 && (33 & 15) == 1 && (36 & 15) == 4;
        loose.add(c2);
        ok = ok && loose.size() == 2;
        Point mover = new Point(1, 2);
        HashSet<Point> keep = new HashSet<>();
        keep.add(mover);
        mover.x = 5;
        ok = ok && keep.size() == 1 && !keep.contains(mover) && !keep.contains(new Point(1, 2));
        HashSet<Pt> recs = new HashSet<>();
        recs.add(new Pt(1, 2));
        recs.add(new Pt(1, 2));
        recs.add(new Pt(2, 1));
        ok = ok && recs.size() == 2;
        long state = 7;
        for (int round = 0; round < 300; round++) {
            ArrayList<ArrayList<Integer>> buckets = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                buckets.add(new ArrayList<>());
            }
            HashSet<Integer> real = new HashSet<>();
            for (int n = 0; n < 1 + round % 20; n++) {
                state = (state * 1103515245L + 12345L) % 2147483648L;
                int key = (int) (state % 60);
                if (!buckets.get(key % 8).contains(key)) {
                    buckets.get(key % 8).add(key);
                }
                real.add(key);
            }
            for (int probe = 0; probe < 60; probe++) {
                ok = ok && buckets.get(probe % 8).contains(probe) == real.contains(probe);
            }
        }
        ok = ok && "abc".hashCode() == 96354 && h("abc") == 96354;
        int hh = "abc".hashCode();
        ok = ok && ((16 - 1) & (hh ^ (hh >>> 16))) == 3;
        for (int round = 0; round < 200; round++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < round % 17; i++) {
                state = (state * 1103515245L + 12345L) % 2147483648L;
                sb.append((char) ('a' + state % 26));
            }
            ok = ok && sb.toString().hashCode() == h(sb.toString());
        }
        int[] edges = {Integer.MIN_VALUE, -5, -1, 0, 1, 5, Integer.MAX_VALUE};
        for (int x : edges) {
            for (int y : edges) {
                long exact = (long) x - (long) y;
                int sign = exact < 0 ? -1 : (exact > 0 ? 1 : 0);
                ok = ok && Integer.signum(Integer.compare(x, y)) == sign;
            }
        }
        ok = ok && Integer.signum(Integer.MAX_VALUE - (-1)) == -1;
        ok = ok && Integer.signum("apple".compareTo("banana")) == -1;
        ok = ok && "apple".compareTo("apricot") == -2;
        ok = ok && Integer.signum("pear".compareTo("pear")) == 0;
        ok = ok && Integer.signum("pear".compareTo("peach")) == 1;
        List<String> words = new ArrayList<>(List.of("pear", "fig", "apple", "kiwi", "date"));
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        words.sort(byLength.thenComparing(Comparator.naturalOrder()));
        ok = ok && words.equals(List.of("fig", "date", "kiwi", "pear", "apple"));
        for (int round = 0; round < 200; round++) {
            ArrayList<String> mine = new ArrayList<>();
            ArrayList<String> theirs = new ArrayList<>();
            for (int n = 0; n < 1 + round % 9; n++) {
                StringBuilder sb = new StringBuilder();
                state = (state * 1103515245L + 12345L) % 2147483648L;
                int len = 1 + (int) (state % 4);
                for (int i = 0; i < len; i++) {
                    state = (state * 1103515245L + 12345L) % 2147483648L;
                    sb.append((char) ('a' + state % 3));
                }
                theirs.add(sb.toString());
                int at = mine.size();
                mine.add(sb.toString());
                while (at > 0 && less(mine.get(at), mine.get(at - 1))) {
                    String t = mine.get(at);
                    mine.set(at, mine.get(at - 1));
                    mine.set(at - 1, t);
                    at = at - 1;
                }
            }
            theirs.sort(byLength.thenComparing(Comparator.naturalOrder()));
            ok = ok && theirs.equals(mine);
        }
        System.out.println(ok ? "OK" : "WRONG");
    }
}
```
```python ex=samecheck hidden
from dataclasses import dataclass

class Plain:
    def __init__(self, x, y):
        self.x = x
        self.y = y

class OnlyEq:
    def __init__(self, x):
        self.x = x

    def __eq__(self, other):
        return isinstance(other, OnlyEq) and self.x == other.x

class Point:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __eq__(self, other):
        return isinstance(other, Point) and self.x == other.x and self.y == other.y

    def __hash__(self):
        return 31 * self.x + self.y

class Column:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __eq__(self, other):
        return isinstance(other, Column) and self.x == other.x

    def __hash__(self):
        return 31 * self.x + self.y

@dataclass(frozen=True)
class Pt:
    x: int
    y: int

def h(s):
    value = 0
    for ch in s:
        value = (31 * value + ord(ch)) % 4294967296
    return value - 4294967296 if value >= 2147483648 else value

def compare(a, b):
    return (a > b) - (a < b)

def less(a, b):
    if len(a) != len(b):
        return len(a) < len(b)
    return a < b

ok = True
a = [1, 2]
b = a
c = [1, 2]
ok = ok and a is b and a is not c and a == c and a == [1, 2]
p = 100
q = 100
ok = ok and p == q
built = "hel" + "lo"
ok = ok and built == "hello"
seen = set()
try:
    seen.add([1, 2])
    ok = False
except TypeError:
    pass
seen.add((1, 2))
ok = ok and (1, 2) in seen
try:
    hash(OnlyEq(1))
    ok = False
except TypeError:
    pass
ok = ok and OnlyEq(1) == OnlyEq(1) and Plain(1, 2) != Plain(1, 2)
ok = ok and Point(1, 2) == Point(1, 2) and hash(Point(1, 2)) == 33 and hash(Point(2, 1)) == 63
s = set()
s.add(Point(1, 2))
s.add(Point(1, 2))
ok = ok and len(s) == 1 and Point(1, 2) in s
c1 = Column(1, 2)
c2 = Column(1, 5)
loose = set()
loose.add(c1)
ok = ok and c1 == c2 and c2 not in loose and hash(c1) == 33 and hash(c2) == 36
loose.add(c2)
ok = ok and len(loose) == 2
mover = Point(1, 2)
keep = set()
keep.add(mover)
mover.x = 5
ok = ok and len(keep) == 1 and mover not in keep and Point(1, 2) not in keep
recs = {Pt(1, 2), Pt(1, 2), Pt(2, 1)}
ok = ok and len(recs) == 2
state = 7
for round_no in range(300):
    buckets = [[] for _ in range(8)]
    real = set()
    for n in range(1 + round_no % 20):
        state = (state * 1103515245 + 12345) % 2147483648
        key = state % 60
        if key not in buckets[key % 8]:
            buckets[key % 8].append(key)
        real.add(key)
    for probe in range(60):
        ok = ok and (probe in buckets[probe % 8]) == (probe in real)
ok = ok and h("abc") == 96354
hh = h("abc")
ok = ok and ((16 - 1) & (hh ^ (hh >> 16))) == 3
edges = [-2147483648, -5, -1, 0, 1, 5, 2147483647]
for x in edges:
    for y in edges:
        exact = x - y
        sign = -1 if exact < 0 else (1 if exact > 0 else 0)
        ok = ok and compare(x, y) == sign
ok = ok and compare("apple", "banana") == -1 and ord("p") - ord("r") == -2
ok = ok and compare("pear", "pear") == 0 and compare("pear", "peach") == 1
words = ["pear", "fig", "apple", "kiwi", "date"]
words.sort(key=lambda w: (len(w), w))
ok = ok and words == ["fig", "date", "kiwi", "pear", "apple"]
for round_no in range(200):
    mine = []
    theirs = []
    for n in range(1 + round_no % 9):
        state = (state * 1103515245 + 12345) % 2147483648
        length = 1 + state % 4
        chars = []
        for i in range(length):
            state = (state * 1103515245 + 12345) % 2147483648
            chars.append(chr(ord("a") + state % 3))
        word = "".join(chars)
        theirs.append(word)
        mine.append(word)
        at = len(mine) - 1
        while at > 0 and less(mine[at], mine[at - 1]):
            mine[at], mine[at - 1] = mine[at - 1], mine[at]
            at = at - 1
    theirs.sort(key=lambda w: (len(w), w))
    ok = ok and theirs == mine
print("OK" if ok else "WRONG")
```
