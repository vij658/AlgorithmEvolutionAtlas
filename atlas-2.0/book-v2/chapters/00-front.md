<!-- V4 · 2026-12-28 20:29 CST -->
@@chapter how "How to read this book" yellow

This book teaches the **smallest true ideas of programming**, called *axioms*. It solves real problems with nothing else: fourteen in this edition, and six more in the next. Then it shows the first **tools** you can build from the axioms (we call these *Layer 1*): the habits that the problems keep repeating, each given a name. Every idea is shown in **Java** and in **Python**, one under the other, so you can read the language you know and pick up the other one on the way.

Four promises:

1. **You never have to flip back.** When a page uses a method from an earlier page, the method is copied onto the new page, in a tinted box, with a label that says where it came from.
2. **Every output is real.** The build that made this file compiled and ran each program and pasted in what the machine printed. Nobody typed an output by hand.
3. **Read merrily.** One idea per card. If a card feels heavy, look at the picture and the output first. The words make more sense afterwards.
4. **Guess, then look.** Every card opens with a small guess: a number to estimate, an output to predict, a choice to make, a slip to find. Write your answer down before you read on. The end of the card answers it. Being wrong is the point, because that is how a hunch turns into a feel.

## The boxes you will meet

Every card is made of the same few boxes, always in the same colour and with the same label, so your eye learns where to look.

::: guess title="Guess first"
This box is a **guess**. It sits at the top of a card and asks one small question. The shape of the question changes from card to card, and the title of the box tells you which shape it is: *Pick one* offers choices, *Guess the output* asks what a program prints, *Spot the slip* asks what goes wrong, *True or false?* wants a T or an F, and *Guess first* asks for a number. Write your answer on the line before you read on: <span class="blank">&nbsp;</span> A wrong guess teaches more than a right one, because you notice the gap.
:::

::: answer
This box is the **answer** to the guess at the top of the same card. It sits at the end of the card, so you can read the card first and check afterwards. It gives the answer in bold, then the reason, and it usually points at a line of the card's own printed output that shows it.
:::

::: fact
This box holds **facts**. A fact depends on the language or the machine. You keep it in memory because you cannot work it out: a Java `int` has 32 bits, Python counts from the first box as 0, and so on.
:::

::: logic
This box holds **logic**. Logic is true in every language and on every machine. If you forget it, you can rebuild it with pencil and paper.
:::

::: story label=unknown
This box holds a **story**: how people came to need the idea. Each story says how sure we are: *documented* (a source exists and is named), *independent* (the same idea turned up in two places on its own), *folklore* (everybody tells it, nobody can prove it) or *unknown* (the honest answer).
:::

::: breaks
This box says **when the idea breaks**, with a real example you can run.
:::

::: peek
This box is a **peek ahead**. It shows something that comes later in the book, for the reader who cannot wait. You can skip it.
:::

::: newjava
This box explains a **new Java function** the first time it appears: what it does, in a line or two, and the Python word for the same thing. A box called *New in Python* does the same for a Python word.
:::

::: try
This box is a **try it**. It gives you a small change to make to the program above it, so you can see for yourself what happens. Reading is good; changing a number and running it again is better.
:::

::: later
This box says **where the idea comes back**: which later card or problem leans on it. Some of them name problems of the next edition, which is not in your hands yet. Treat those names as a map, not as pages to look up.
:::

::: keep
**Keep:** the few lines worth remembering. **Derive:** what you can always work out again, and how. **Watch:** the slips that catch people. Every Layer 1 card ends with this tan box. It answers one question: what do I keep in my head, and what can I derive?
:::

In symbols: every time the text explains a piece of maths in English, the next line says it again in symbols, like this one: 7 × 6 = 42.

## Java and Python, side by side

Every program is shown twice. Java has the tan bar. Python has the blue bar. Under them, a dashed box shows what the machine printed. If both languages print the same thing you get one output box. If they print different things, you get two, and that difference is usually the lesson.

Here is the very first program in full. Later programs hide the Java wrapper (the `class` and `main` lines) to save space. They are always there when you run the code yourself.

```java ex=first
public class Main {                           // every Java program lives in a class
    public static void main(String[] args) {  // the machine starts running here
        int apples = 2;                       // a named box holding 2
        int pears = 3;
        int total = apples + pears;           // add the two boxes: Axiom 1
        System.out.println("total = " + total);   // print one line
    }
}
```
```python ex=first
apples = 2                    # a named box (Python does not need the word int)
pears = 3
total = apples + pears        # add the two boxes: Axiom 1
print("total =", total)       # print one line
```

Java is strict. Every box has a **type** written in front of it (`int` is a whole number), every line ends with `;`, and blocks sit inside `{ }`. Python works out types for itself and uses indentation and a `:` instead of braces. Neither style is better; each is just a different set of habits.

::: newjava
`System.out.println(x)` prints `x` and then moves to a new line. In Python the word is `print(x)`. In Java, `"total = " + total` glues text and a number into one text.
:::

## The symbols in this book

| Symbol | Read it as | Example |
|---|---|---|
| `×` and `÷` | times, divided by | 6 × 7 = 42 |
| `a mod b` | the remainder when a is divided by b | 17 mod 5 = 2 |
| `⌊x⌋` | x rounded down (the *floor*) | ⌊3.99⌋ = 3 |
| `Σ` | add up a list of terms | Σ for i = 0 to 5 of 7 = 42 |
| `2ⁿ` | 2 multiplied by itself n times | 2⁵ = 32 |
| `≤` `≥` `≠` | at most, at least, not equal | 3 ≤ 3, 3 ≠ 4 |
| `∧` `∨` `¬` `⊕` | and, or, not, exactly one of | true ∧ false = false |
| `⇒` | so (if the left is true, the right is true) | a < b ∧ b < c ⇒ a < c |
| `∀` and `∃` | for every, there is some | ∀ n ≥ 0 : n + 0 = n |
| `a₀ a₁ a₂` | the first, second, third item: counted from 0 | 7₀ + 7₁ + 7₂ |

## How the book is laid out

Part 1 to Part 6 hold the **27 axioms**, one card each. Two short *interludes* meet the everyday containers (array, list, set, map, queue, stack) and the question *same or different?*. After them comes the **maths shelf**: sixteen short yellow cards on the maths that coding leans on, from powers and logarithms to remainders, chance, the shapes of chances and how to read an A/B test. Then come **fourteen problems** that need nothing but axioms. Then **eleven Layer 1 blocks**: habits you will have noticed in those problems, now given names, followed by one page that lists the other 37 blocks of that layer. **Problems 15 to 20**, which use the blocks, are the next piece of the book and are not in this edition.

@@chapter rosetta "Python and Java on one page" yellow

Read the left column if you know Python and want Java. Read the right column if you know Java and want Python. The notes in the last column are the places where the two languages disagree.

| Idea | Python | Java | Careful |
|---|---|---|---|
| print a value | `print(x)` | `System.out.println(x);` | |
| name a value | `n = 5` | `int n = 5;` | Java needs the type |
| comment | `# note` | `// note` | |
| whole-number division | `7 // 2` is 3 | `7 / 2` is 3 | with negatives they differ (Axiom 7) |
| real division | `7 / 2` is 3.5 | `7 / 2.0` is 3.5 | Java `7 / 2` alone is 3 |
| remainder | `7 % 3` | `7 % 3` | with negatives they differ (Axiom 7) |
| power | `2 ** 10` | `1 << 10` or `Math.pow(2, 10)` | `Math.pow` returns a `double` |
| and, or, not | `a and b`, `a or b`, `not a` | `a && b`, `a \|\| b`, `!a` | Python returns one of the two values |
| true, false, nothing | `True`, `False`, `None` | `true`, `false`, `null` | |
| decide | `if x > 0:` then `elif` then `else:` | `if (x > 0) { } else if (...) { } else { }` | Java needs `( )` and `{ }` |
| count loop | `for i in range(5):` | `for (int i = 0; i < 5; i++) { }` | both give 0 1 2 3 4 |
| loop while true | `while n > 0:` | `while (n > 0) { }` | |
| function | `def add(a, b):` and `return a + b` | `static int add(int a, int b) { return a + b; }` | Java writes the types |
| row of numbers | `xs = [4, 8, 15]` | `int[] xs = {4, 8, 15};` | Java rows have a fixed length |
| length | `len(xs)` | `xs.length`, `list.size()`, `s.length()` | three spellings in Java |
| same text? | `s == t` | `s.equals(t)` | Java `==` asks something else (interlude B) |
| bigger of two | `max(a, b)` | `Math.max(a, b)` | |
| size of whole numbers | no limit | `int` has 32 bits, `long` has 64 | Axiom 10 |
| blocks | indentation | `{ }` and `;` | |
| when types are checked | while running | before running | Java refuses some programs Python accepts |

A good habit: when you learn a new Java word, write down its Python twin next to it. A good habit the other way round: when a Python line looks too easy, ask what Java would make you spell out. Usually it is a type, a size or a copy, and those are the things worth knowing.
