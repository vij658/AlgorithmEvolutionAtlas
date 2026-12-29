<!-- V18 · 2026-12-29 04:21 CST -->
@@chapter how "How to read this book" yellow

This book teaches how big software systems behave: how fast they answer, how much load they take, how they fail, and why adding a machine does not always help. It teaches this through **laws**. A law is a short statement that stays true whatever the system is. Each one is small enough to work out in your head, and each one is checked by a program that really runs, in **Java** and in **Python**, one under the other.

The aim is **intuition**, not memory. You will not be asked to memorise product names, price lists or the settings of one cloud. Those change every year. You keep a few numbers and a few laws, and with them you can rebuild most of the rest on the back of an envelope.

Three promises:

1. **Every number is real.** The build that made this file compiled and ran each program and pasted in what the machine printed. Nobody typed an output by hand.
2. **Guess, then look.** Every law opens with a small guess: a number to estimate, a choice to make, a claim to judge. Write your answer down before you read on. The end of the law answers it, with numbers that a program of the same law printed. Being wrong is the point: that is how a hunch turns into a feel.
3. **Logic is kept, facts are dated.** A law of arithmetic never goes out of date. A fact about a product or a machine does. Facts sit in small yellow boxes with a source, and there are few of them.

## The boxes you will meet

Every card is made of the same few boxes, always in the same colour and with the same label, so your eye learns where to look.

::: guess title="Guess first"
This box is a **guess**. It sits at the top of a law and asks one question. The shape of the question changes from law to law, and the title of the box tells you which shape it is: *Pick one* offers choices, *True or false?* asks you to judge a claim, *Two guesses* asks for two numbers, and a question with a plain title asks for one number. Write your answer on the line before you read on: <span class="blank">&nbsp;</span> A wrong guess teaches more than a right one, because you notice the gap.
:::

::: answer
This box is the **answer** to the guess at the top of the same law. It sits at the end of the law, so you can read the law first and check afterwards. It gives the answer in bold, then the reason, and it points at the row of the law's own output that shows it.
:::

::: logic
This box holds **logic**. Logic is true for every system. If you forget it, you can rebuild it with pencil and paper.
:::

::: fact
This box holds a **fact**: something true of one product, one machine or one year. A fact names its source and goes out of date. The book keeps few of them, and keeps them small.
:::

::: story label=unknown
This box holds a **story**: how people came to need the idea. Each story says how sure we are: *documented* (a source exists and is named), *independent* (the same idea turned up in two places on its own), *folklore* (everybody tells it, nobody can prove it) or *unknown* (the honest answer).
:::

::: breaks
This box says **when the law breaks**, or what it leaves out, with an example you can run.
:::

::: peek
This box is a **peek ahead**. It shows something that comes later in the book, for the reader who cannot wait. You can skip it.
:::

::: newjava
This box explains a **new Java word** the first time it appears: what it does, in a line or two, and the Python word for the same thing.
:::

::: try
This box is a **try it**. It gives you a small change to make to the program above it. Reading is good; changing a number and running it again is better.
:::

::: later
This box says **where the law comes back**: which later card leans on it.
:::

::: keep
**Keep:** the few lines worth remembering. **Derive:** what you can always work out again, and how. **Watch:** the slips that catch people. Every law ends with this tan box. It answers one question: what do I keep in my head, and what can I derive?
:::

In symbols: every time the text explains a piece of maths in English, the next line says it again in symbols, like this one: 5 × 60 = 300.

## Java and Python, side by side

Every program is shown twice. Java has the tan bar. Python has the blue bar. Under them, a dashed box shows what the machine printed. If both languages print the same thing you get one output box. If they print different things, you get two, and that difference is usually the lesson.

Here is the smallest complete program. Later programs leave out the Java wrapper (the `class` and `main` lines) when they have no functions of their own, to save space. The wrapper is always there when you run the code yourself.

```java ex=first
public class Main {                           // every Java program lives in a class
    public static void main(String[] args) {  // the machine starts running here
        double rate = 5.0;                    // a named box: 5 requests a second
        double seconds = 60.0;
        double amount = rate * seconds;       // amount = rate x time (Law 1)
        System.out.println("requests in a minute: " + amount);   // print one line
    }
}
```
```python ex=first
rate = 5.0                    # a named box (Python does not need the word double)
seconds = 60.0
amount = rate * seconds       # amount = rate x time (Law 1)
print("requests in a minute:", amount)       # print one line
```

Java is strict. Every box has a **type** written in front of it (`double` is a number with a decimal point), every line ends with `;`, and blocks sit inside `{ }`. Python works out types for itself and uses indentation and a `:` instead of braces. Neither style is better; each is just a different set of habits.

::: newjava
`System.out.println(x)` prints `x` and then moves to a new line. In Python the word is `print(x)`. In Java, `"requests: " + amount` glues text and a number into one text.
:::

## The symbols in this book

| Symbol | Read it as | Example |
|---|---|---|
| `×` and `÷` | times, divided by | 5 × 60 = 300 |
| `≈` | is about | 1,000,000 ÷ 86,400 ≈ 11.6 |
| `≤` `≥` | at most, at least | 12.9 ≤ 13 |
| `λ` | "lambda": how many things arrive each second, on average | λ = 200 a second |
| `W` | how long one thing stays inside, on average | W = 0.05 s |
| `L` | how many things are inside, on average | L = 10 |
| `ρ` | "rho": how busy a worker is, from 0 (idle) to 1 (never idle) | ρ = 0.9 |
| `ln` and `eˣ` | the natural logarithm, and its opposite | ln 1 = 0 |
| `aⁿ` | a to the power n: a multiplied by itself n times | 0.99³ = 0.99 × 0.99 × 0.99 |
| `√` | square root: the number that gives this one when multiplied by itself | √9 = 3 |
| `n!` | n factorial: n × (n − 1) × … × 1 | 5! = 120 |
| `mod` | the remainder after dividing: a mod n is what is left when a is divided by n | 47 mod 10 = 7 |
| `→` | happened before (Law 11) | a → b |
| `Σ` | add up a list of terms | Σ of the stays |
| `ms` | a thousandth of a second | 55.7 ms |

## How a law is built

Every law has the same shape. Its name and one line come first. A **guess** follows at once. Then comes **What it is**, in words, followed by the same thing **In symbols**, and a picture where a picture helps. Then a program with its real output, a few boxes (logic, a small dated fact, a story with its source, and when the law breaks), one **Keep** box, and last the **answer** to the guess. A rung of the ladder in Part 3 has the same shape, and its *later* box names the trouble that the next rung exists to fix; the later box of the last rung names what is left beside the ladder.

## What this sample holds

This is a sample of the book, made so that you can judge the style before the rest is written. It holds all eight laws of Part 1, which are about numbers: how often times how long is how many; distance costs time; how many things are inside a system; why a queue explodes near full load; why parts in a row multiply their uptime; why copies side by side multiply their downtime; why a request that waits for many calls is as slow as the slowest; and why the part that cannot be split caps the speed-up.

It also holds all eight laws of Part 2, which is about machines that can only send each other messages, and about the data that is spread over them: failure is normal at scale; silence is ambiguous; there is no shared clock; copies that apply the same commands in the same order end in the same state; any two majorities of a group share a machine; a partition forces a choice between answering and agreeing; a request that may arrive twice must be safe to run twice; and a good hash spreads many keys evenly but cannot spread one popular key. It ends with the twelve rungs of Part 3, the ladder. The ladder takes one invented product through twelve designs, each added because a number says that the one before it has run out. The first rung is the plain one-machine design and the sums that show what ends it. The second pulls the photos and the database apart, and meets the next limit, which is uptime and not load. The third puts copies of the program machine behind a balancer, which meets the target, and then meets the one part that cannot be copied, the database. The fourth keeps recent answers in a cache and adds copies of the database that only read, which lifts that limit many times over, and then meets a limit of another kind: every copy stands in one zone, and copies that share their fate cannot meet the uptime target of a larger crowd. The fifth moves the copies into several zones and keeps room to lose a whole one, which meets the target by a wide margin, and then meets the data: the rows fill the disk of the primary, and no number of copies adds room. The sixth cuts the rows into shards, each with a disk of its own, which gives the room, and then meets the tail: a feed load must ask every shard, so each shard added makes it slower, and a third shard breaks the target. The seventh does the work when a note is written instead: it copies the note into the feed of each follower, through a queue and workers that may hand a message out twice, late or never, so that a feed load reads one row of one shard again. Then it meets failure, because ten million users take 211 machines and something fails every 4.74 days. The eighth guards every call between the parts: a deadline, a careful retry, a breaker for a part that is sick, a wall round each pool of workers, and a limit at the door. A part that stops answering then costs a few workers and some partial answers, and not the whole server. Then it meets agreement: a shard has to change its primary every 30.3 days, and the copies must agree on who leads. The ninth gives each shard three copies that vote: one leader at a time, its right a lease with a number that rises, and a command done only when a majority holds it, so that a change of leader costs about one lease and two histories cannot form. Then it meets change: all 33 shards run one release, so one bad release, one poison request or one noisy customer reaches every user at once. The tenth builds the whole stack as ten complete cells of a million users behind a thin router, sends each release to one cell at a time, reads each cell by its own signals against an error budget, and gives each customer a cap and only a small group of workers. One bad release then reaches a tenth of the users, and the walk needs 26 more machines. Then it meets distance: all ten cells stand in one Region, a user 8,000 km away pays at least 80 ms there and back, and a whole Region can be lost. The eleventh puts a second Region near the users who are far from the first, sends each user to the nearest Region that is up, and copies the data knowing that the copy is late, so that a lost Region costs a move of at most 90 seconds and the writes of a few seconds. It lays out four steps of readiness for the second Region, from a backup to a full second set of machines, from 284 to 540 machines, and keeps one count for each Region where two Regions both write. Far users then pay 10 ms and not 80 ms for a round trip. Then it meets the bill and the limits: 540 machines run every hour of the month, each Region has limits of its own, and a design that has not been tried is right only on paper. The twelfth runs the finished design. It reads the bill in machine-hours, the machines times 730 hours, and cuts the biggest line first; it commits only to the floor of the load; it gives every limit a date by asking when the growth reaches it; and it times the recovery in a game day, where the plan said 30 minutes and the first drill takes 47. No number forces a thirteenth rung, so the ladder stops there, and what is left stands beside it. The last page lists the plan for the whole book. It is a plan, and you may change it.
