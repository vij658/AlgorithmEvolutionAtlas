<!-- V2 · 2026-12-28 20:29 CST -->
@@part reasoning "Reasoning tools" lilac

The axioms so far are things a program *does* or *holds*: add, compare, repeat, call, point. The last three are different. They are things you *know* about a program before you run it, and they let you say something true about code that has not been run yet. **Pigeonhole** tells you when a repeat must exist. **Induction** tells you why a promise that starts true and survives each step is true all the way to the end. **Counting steps** tells you how much work a method does as its input grows. They turn "it seems to work" into "it works, and this is what it costs". Every solution in the rest of the book leans on them.

@@axiom 25 pigeonhole "Pigeonhole" I-L0021 "If there are more things than boxes, some box must hold at least two."

::: guess title="Socks in the dark"
A drawer holds 10 black socks and 10 blue socks. You pull socks out one at a time in the dark, so you cannot see their colour. What is the smallest number of socks you must pull out to be sure of a matching pair? Write your number: <span class="blank">&nbsp;</span>
:::

**What it is.** Thirteen people are in a room, and a year has twelve months. Without asking anyone a single question, you can be sure that two of them were born in the same month. Here is why. Give each month a box, and put each person into the box of their birth month. There are 13 people and only 12 boxes, so some box gets two or more. You do not know which month, and you do not know which people. You know only that a repeat *exists*. That is the *pigeonhole principle*: put more things than boxes, and some box holds at least two. (The name comes from the small compartments of a post office or an old writing desk, one for each pigeon or each letter.)

@@fig pigeons 4 5 | Five items dropped, one after another, into four boxes. Whatever the order, the fifth item must go into a box that already holds one.

The idea has a stronger form. Put 7 items into 3 boxes. Then some box holds at least 3, because 7 ÷ 3 is more than 2, and the next whole number up is 3.

@@fig pigeons 3 7 | Seven items in three boxes. The fullest box holds 3 here. Another way of placing the items might make it hold more, but nothing can make it hold fewer than 3.

::: logic
Counting alone proves it, and the proof never looks inside a box. Suppose no box held two things. Then the number of things would be at most the number of boxes, which is not so. Therefore some box holds two. The stronger form comes from the same kind of argument: suppose the opposite, and watch the counting fail. It is a fact about counting, true before any program runs, and it is the same in every language.
:::

In symbols: n items go into m boxes. If n > m, some box holds at least 2. In general, some box holds at least k items, where k is n ÷ m rounded up. Why: k is the smallest whole number that is at least n ÷ m, so k − 1 is less than n ÷ m. If every box held at most k − 1 items, the total would be at most m × (k − 1), and m × (k − 1) is less than n. That cannot be, because all n items are somewhere.

**Boxes you build.** The principle is about what *must* happen. A program can make the boxes real with a row of numbered boxes (Axiom 23). This one puts 13 birth months into 12 boxes, finds the fullest box, and then works out what the principle promised with whole-number division and a remainder (Axiom 7): 13 ÷ 12 is 1 with a remainder, and a leftover means rounding up.

```java ex=pig1
import java.util.Arrays;

int[] months = {3, 7, 11, 3, 1, 12, 5, 9, 2, 7, 4, 6, 8};   // 13 birth months
int[] count = new int[12];                   // 12 boxes: box 0 = January
for (int i = 0; i < months.length; i++) {
    int box = months[i] - 1;                 // month 1 goes in box 0 (Axiom 3)
    count[box] = count[box] + 1;             // one more person in that box
}
int fullest = 0;                             // the number of the fullest box so far
for (int box = 1; box < 12; box++) {
    if (count[box] > count[fullest]) {
        fullest = box;
    }
}
int people = count[fullest];
System.out.println("people per month: " + Arrays.toString(count));
System.out.println("fullest: month " + (fullest + 1) + ", " + people + " people");
int promised = months.length / 12;           // 13 / 12 is 1, with a remainder...
if (months.length % 12 != 0) {
    promised = promised + 1;                 // ...so round up, to 2
}
System.out.println("promised at least: " + promised);
```
```python ex=pig1
months = [3, 7, 11, 3, 1, 12, 5, 9, 2, 7, 4, 6, 8]   # 13 birth months
count = [0] * 12                             # 12 boxes: box 0 = January
for month in months:
    box = month - 1                          # month 1 goes in box 0 (Axiom 3)
    count[box] = count[box] + 1              # one more person in that box
fullest = 0                                  # the number of the fullest box so far
for box in range(1, 12):
    if count[box] > count[fullest]:
        fullest = box
people = count[fullest]
print("people per month:", count)
print("fullest: month " + str(fullest + 1) + ", " + str(people) + " people")
promised = len(months) // 12                 # 13 // 12 is 1, with a remainder...
if len(months) % 12 != 0:
    promised = promised + 1                  # ...so round up, to 2
print("promised at least: " + str(promised))
```

Months 3 and 7 are tied for fullest. The principle promised one box with two or more. It did not promise that only one box would be like that, and it did not say what the others hold: month 10 is empty. "At least" is a floor, and everything above the floor is allowed.

**Hash numbers: a repeat that must exist.** Programs meet the principle most often in hashing (Interlude B). A hash number is a whole number of fixed width, but the things to be hashed, such as texts or longer numbers, are far more numerous. More things than boxes, so two different things must share a hash number. That is a *collision*, and no hash function, however clever, can avoid every one. This program shows how many boxes each language has, and one collision that really exists.

::: newjava
`Integer.MAX_VALUE` and `Integer.MIN_VALUE` are the biggest and smallest `int` (Axiom 10). Writing `(long)` first makes the arithmetic use `long`, so the subtraction cannot overflow. `"Aa".hashCode()` is Java's hash number for a text (Interlude B).
:::

::: newpy
`hash(x)` is Python's hash number for `x`. `sys.hash_info.width` is how many bits a hash number has, and it needs `import sys` first. `2 ** w` is 2 to the power w (shelf card M1).
:::

```java ex=pig2 diff
long boxes = (long) Integer.MAX_VALUE - Integer.MIN_VALUE + 1;   // every int value
System.out.println("hash numbers: " + boxes);
System.out.println("Aa -> " + "Aa".hashCode());
System.out.println("BB -> " + "BB".hashCode());
```
```python ex=pig2 diff
import sys

print("hash numbers: " + str(2 ** sys.hash_info.width))   # 2 to the number of bits
print("-1 -> " + str(hash(-1)))
print("-2 -> " + str(hash(-2)))
```

In Java the texts "Aa" and "BB" are different, and both give 2112. The reason is the formula from Interlude B: "Aa" is 65 × 31 + 97 = 2112, because `A` is 65 and `a` is 97, and "BB" is 66 × 31 + 66 = 2112. In Python a whole number is its own hash number, with one exception. The interpreter uses −1 inside its own code to mean "the hash failed", so a number that would hash to −1 is given −2 instead. The numbers −1 and −2 therefore collide. (Python's hash for text changes from run to run, as Interlude B said, so no fixed pair of texts can be printed for it.)

::: fact
**How many boxes a hash number has depends on the language.** Java's `hashCode` is an `int` of 32 bits: 4,294,967,296 possible hash numbers. Python's `hash` is 64 bits on a 64-bit machine; a 32-bit build of Python would show 32. The count of boxes does not change the logic. There are more possible keys than hash numbers in both languages, so collisions exist in both, and hash tables are built to cope with them (the chains of Interlude B).
:::

**A repeat in disguise: remainders.** Dividing by 7 leaves one of seven remainders, 0 to 6 (Axiom 7). Seven boxes! So among any 8 whole numbers, two leave the same remainder, and two numbers with the same remainder differ by a multiple of 7.

In symbols: if a = 7p + r and b = 7q + r, then b − a = 7q − 7p = 7 × (q − p) (Axiom 5).

The program keeps, in a row of seven boxes, the first number seen with each remainder. It stops at the first repeat. It has no "not found" ending, because the principle says the loop cannot run out: eight numbers cannot all land in different boxes of seven.

::: newjava
`Arrays.fill(first, -1)` writes -1 into every box of the row `first` (it needs `import java.util.Arrays;`). In Python, `[-1] * 7` makes a list of seven -1's (Axiom 23).
:::

```java ex=pig3
import java.util.Arrays;

int[] numbers = {23, 41, 17, 8, 56, 12, 30, 5};       // eight whole numbers
int[] first = new int[7];                    // box r: the first number with remainder r
Arrays.fill(first, -1);                      // -1 means "none yet"
for (int i = 0; i < numbers.length; i++) {
    int r = numbers[i] % 7;                  // which of the 7 boxes (Axiom 7)
    if (first[r] != -1) {
        System.out.println(first[r] + " and " + numbers[i] + " both leave " + r);
        System.out.println("their difference: " + (numbers[i] - first[r]));
        break;                               // Axiom 21: stop at the first repeat
    }
    first[r] = numbers[i];                   // first time this box is used
}
```
```python ex=pig3
numbers = [23, 41, 17, 8, 56, 12, 30, 5]              # eight whole numbers
first = [-1] * 7                             # box r: the first number with remainder r
for number in numbers:
    r = number % 7                           # which of the 7 boxes (Axiom 7)
    if first[r] != -1:
        print(str(first[r]) + " and " + str(number) + " both leave " + str(r))
        print("their difference: " + str(number - first[r]))
        break                                # Axiom 21: stop at the first repeat
    first[r] = number                        # first time this box is used
```

The pair found is 23 and 30: both leave remainder 2, and 30 − 23 = 7. A different list gives a different pair, but with eight numbers and seven boxes a pair is always there.

**Fence posts: a run that adds up to a multiple.** Here is a harder question. Take n numbers in a row. Must some run of neighbouring numbers add up to a multiple of n? Yes, and the proof is the same idea in a clever disguise. Count the *sums so far*: the sum of nothing (0), then of the first number, then of the first two, and so on. That is n + 1 sums, like the n + 1 fence posts around n fence panels. But there are only n possible remainders. So two posts show the same remainder, and the numbers between those two posts add up to a multiple of n.

@@fig fenceposts 7 3 1 4 1 5 9 2 | Seven numbers between eight fence posts. Each post shows the remainder, on division by 7, of the sum of all the numbers to its left. Eight posts and only seven possible remainders, so two posts must match. Posts 0 and 5 do, and the five numbers between them add up to 14.

In symbols: let S(j) be the sum of the first j numbers, with S(0) = 0. If S(i) and S(j), with i < j, leave the same remainder on division by n, then S(j) − S(i) = numbers[i] + … + numbers[j − 1] is a multiple of n, for the reason shown above.

The program is the remainder box again, now remembering the first *post* that showed each remainder.

::: newpy
An *f-string* is a text that starts with `f` before the opening quote. Every `{...}` inside it is replaced by the value of what is written there: `f"boxes {start} to {last}"` is the same as `"boxes " + str(start) + " to " + str(last)`, with less typing.
:::

```java ex=pig4
import java.util.Arrays;

int[] numbers = {3, 1, 4, 1, 5, 9, 2};       // seven numbers
int n = numbers.length;
int[] postWith = new int[n];                 // box r: the first post with remainder r
Arrays.fill(postWith, -1);
postWith[0] = 0;                             // post 0 is before every number: sum 0
int sum = 0;
for (int post = 1; post <= n; post++) {
    sum = sum + numbers[post - 1];           // the sum of all numbers left of this post
    int r = sum % n;
    if (postWith[r] != -1) {
        int from = postWith[r];              // the numbers from..last lie between
        int last = post - 1;
        int run = 0;
        for (int k = from; k <= last; k++) {
            run = run + numbers[k];
        }
        System.out.println("boxes " + from + " to " + last + " add up to " + run);
        System.out.println(run + " = " + (run / n) + " x " + n);
        break;
    }
    postWith[r] = post;
}
```
```python ex=pig4
numbers = [3, 1, 4, 1, 5, 9, 2]              # seven numbers
n = len(numbers)
post_with = [-1] * n                         # box r: the first post with remainder r
post_with[0] = 0                             # post 0 is before every number: sum 0
total = 0
for post in range(1, n + 1):
    total = total + numbers[post - 1]        # the sum of all numbers left of this post
    r = total % n
    if post_with[r] != -1:
        start = post_with[r]                 # the numbers start..last lie between
        last = post - 1
        run = 0
        for k in range(start, last + 1):
            run = run + numbers[k]
        print(f"boxes {start} to {last} add up to {run}")
        print(f"{run} = {run // n} x {n}")
        break
    post_with[r] = post
```

Posts 0 and 5 both show remainder 0, so boxes 0 to 4 (3 + 1 + 4 + 1 + 5) add up to 14, which is 2 × 7. The first loop never has to look for the run: the remainder box hands it over as soon as a post repeats.

::: fact
**Negative numbers and Java's remainder.** A box number must be from 0 to n − 1. Python's `x % n` always is (for a positive n). Java's is not: for a negative x it can be negative (`-1 % 7` is −1, Axiom 7), and that is no box at all. If the numbers can be negative, Java needs `Math.floorMod(x, n)`, which gives 0 to n − 1 for a positive n, or the longer `((x % n) + n) % n`. The trick itself does not change; only the way the remainder is computed does.
:::

::: story label=documented src=pigeonhole
The principle is often called Dirichlet's, after Peter Gustav Lejeune Dirichlet, who used it in number theory in the 1830s and is known to have called it the *Schubfachprinzip*, German for "drawer principle". It is older than his use of it. A Latin book of 1622 by Jean Leurechon states it in a single short sentence, with the example of two people who must have the same number of hairs. A French book of 1624 gives it more room. Who wrote the French book is in doubt.
:::

::: breaks
**Four slips.** (1) Forgetting the word *more*: 12 people can be born in 12 different months. The principle promises a repeat only when there are more things than boxes. (2) Reading *at least* as *exactly*: the promise is a floor, not a count, and one box may hold far more than two. (3) Expecting it to say *which* box: it says a repeat exists, never where. A program still has to look. (4) Counting the boxes wrongly: a year has 366 possible birthdays if 29 February is counted, so it takes 367 people, not 366, to be sure that two share one.
:::

::: try
Change the list in the months program to twelve people, one in each month. What do the last two lines print now? Then add a thirteenth person in any month and run it again. The principle promises a repeat only after the extra person arrives.
:::

::: later
Whenever a later question says "some pair must exist", look for the boxes. A walk through n places that follows references (Axiom 24) must come back to a place it has already seen within n + 1 steps, unless it reaches an end. That is why a chain of references that loops can be detected, and why the set of seen items in Interlude A finds the first repeat. Whole families of problems about runs of numbers whose sum is a multiple of k are solved by the fence-post trick above.
:::

```java ex=pigcheck hidden
static int[] firstRepeat(int[] numbers, int boxes) {
    int[] first = new int[boxes];
    java.util.Arrays.fill(first, -1);
    for (int i = 0; i < numbers.length; i++) {
        int r = Math.floorMod(numbers[i], boxes);
        if (first[r] != -1) {
            return new int[] {first[r], i};
        }
        first[r] = i;
    }
    return null;
}

static int[] zeroRun(int[] numbers) {
    int n = numbers.length;
    int[] post = new int[n];
    java.util.Arrays.fill(post, -1);
    post[0] = 0;
    int sum = 0;
    for (int p = 1; p <= n; p++) {
        sum = sum + numbers[p - 1];
        int r = Math.floorMod(sum, n);
        if (post[r] != -1) {
            return new int[] {post[r], p};
        }
        post[r] = p;
    }
    return null;
}

static int smallestFullest(int boxes, int items) {
    int total = 1;
    for (int i = 0; i < items; i++) {
        total = total * boxes;
    }
    int best = items + 1;
    for (int code = 0; code < total; code++) {
        int[] load = new int[boxes];
        int c = code;
        for (int i = 0; i < items; i++) {
            load[c % boxes]++;
            c = c / boxes;
        }
        int most = 0;
        for (int v : load) {
            most = Math.max(most, v);
        }
        best = Math.min(best, most);
    }
    return best;
}

public static void main(String[] args) {
    boolean ok = true;
    int[] months = {3, 7, 11, 3, 1, 12, 5, 9, 2, 7, 4, 6, 8};
    int[] count = new int[12];
    for (int m : months) {
        count[m - 1]++;
    }
    ok = ok && count[2] == 2 && count[6] == 2 && count[9] == 0 && months.length == 13;
    for (int m = 1; m <= 4; m++) {
        int len = m + 1;
        int range = 3 * m + 1;
        int total = 1;
        for (int i = 0; i < len; i++) {
            total = total * range;
        }
        for (int code = 0; code < total; code++) {
            int[] nums = new int[len];
            int c = code;
            for (int i = 0; i < len; i++) {
                nums[i] = c % range - m;
                c = c / range;
            }
            int[] pair = firstRepeat(nums, m);
            ok = ok && pair != null && pair[0] < pair[1]
                    && Math.floorMod(nums[pair[1]] - nums[pair[0]], m) == 0;
        }
    }
    for (int n = 1; n <= 5; n++) {
        int range = 3 * n + 1;
        int total = 1;
        for (int i = 0; i < n; i++) {
            total = total * range;
        }
        for (int code = 0; code < total; code++) {
            int[] nums = new int[n];
            int c = code;
            for (int i = 0; i < n; i++) {
                nums[i] = c % range - n;
                c = c / range;
            }
            int[] run = zeroRun(nums);
            int s = 0;
            ok = ok && run != null && run[0] < run[1];
            if (run != null) {
                for (int k = run[0]; k < run[1]; k++) {
                    s = s + nums[k];
                }
                ok = ok && Math.floorMod(s, n) == 0;
            }
        }
    }
    int[][] cases = {{1, 2}, {2, 3}, {3, 4}, {4, 5}, {3, 7}, {2, 5}, {5, 3}, {4, 4}, {3, 9}};
    for (int[] bi : cases) {
        int boxes = bi[0];
        int items = bi[1];
        int rounded = (items + boxes - 1) / boxes;
        ok = ok && smallestFullest(boxes, items) == rounded;
    }
    int[] eight = {23, 41, 17, 8, 56, 12, 30, 5};
    int[] pair = firstRepeat(eight, 7);
    ok = ok && pair[0] == 0 && pair[1] == 6 && eight[pair[1]] - eight[pair[0]] == 7;
    int[] seven = {3, 1, 4, 1, 5, 9, 2};
    int[] run = zeroRun(seven);
    ok = ok && run[0] == 0 && run[1] == 5;
    ok = ok && "Aa".hashCode() == 2112 && "BB".hashCode() == 2112;
    ok = ok && 65 * 31 + 97 == 2112 && 66 * 31 + 66 == 2112;
    ok = ok && ((long) Integer.MAX_VALUE - Integer.MIN_VALUE + 1) == 4294967296L;
    ok = ok && -1 % 7 == -1 && Math.floorMod(-1, 7) == 6 && ((-1 % 7) + 7) % 7 == 6;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=pigcheck hidden
import itertools
import sys


def first_repeat(numbers, boxes):
    first = [-1] * boxes
    for i, x in enumerate(numbers):
        r = x % boxes
        if first[r] != -1:
            return (first[r], i)
        first[r] = i
    return None


def zero_run(numbers):
    n = len(numbers)
    post = [-1] * n
    post[0] = 0
    total = 0
    for p in range(1, n + 1):
        total += numbers[p - 1]
        r = total % n
        if post[r] != -1:
            return (post[r], p)
        post[r] = p
    return None


def smallest_fullest(boxes, items):
    best = items + 1
    for placing in itertools.product(range(boxes), repeat=items):
        load = [0] * boxes
        for b in placing:
            load[b] += 1
        best = min(best, max(load))
    return best


ok = True
months = [3, 7, 11, 3, 1, 12, 5, 9, 2, 7, 4, 6, 8]
count = [months.count(m) for m in range(1, 13)]
ok = ok and count[2] == 2 and count[6] == 2 and count[9] == 0 and len(months) == 13
for m in range(1, 5):
    for nums in itertools.product(range(-m, 2 * m + 1), repeat=m + 1):
        pair = first_repeat(nums, m)
        ok = ok and pair is not None and pair[0] < pair[1] and (nums[pair[1]] - nums[pair[0]]) % m == 0
for n in range(1, 6):
    for nums in itertools.product(range(-n, 2 * n + 1), repeat=n):
        run = zero_run(nums)
        ok = ok and run is not None and run[0] < run[1] and sum(nums[run[0]:run[1]]) % n == 0
for boxes, items in [(1, 2), (2, 3), (3, 4), (4, 5), (3, 7), (2, 5), (5, 3), (4, 4), (3, 9)]:
    ok = ok and smallest_fullest(boxes, items) == -(-items // boxes)
eight = [23, 41, 17, 8, 56, 12, 30, 5]
pair = first_repeat(eight, 7)
ok = ok and pair == (0, 6) and eight[6] - eight[0] == 7
seven = [3, 1, 4, 1, 5, 9, 2]
ok = ok and zero_run(seven) == (0, 5)
ok = ok and 65 * 31 + 97 == 2112 and 66 * 31 + 66 == 2112
ok = ok and hash(-1) == -2 and hash(-2) == -2 and sys.hash_info.width == 64
ok = ok and all(hash(x) == x for x in range(-1000, 1000) if x != -1)
ok = ok and 2 ** sys.hash_info.width == 18446744073709551616
ok = ok and -1 % 7 == 6
print("OK" if ok else "WRONG")
```

::: answer
**3.** The two colours are the boxes and the socks are the things. Two socks may be one of each colour, but a third sock has to repeat a colour, because there are only two boxes and now more things than boxes. The 10 socks of each colour do not matter. The months program on this card is the same argument with twelve boxes: thirteen people, and it prints `promised at least: 2`.

In symbols: b boxes and b + 1 things always put two things in one box. Here b = 2, so 2 + 1 = 3.
:::

@@axiom 26 induction "Induction" I-L0022 "A promise that holds at the start, and survives every step, holds all the way."

::: guess title="True or false?"
The value n × n + n + 41 is a prime for n = 0, 1, 2, 3 and 4: it gives 41, 43, 47, 53 and 61. True or false: it is a prime for every whole number n from 0 upward. Write T or F: <span class="blank">&nbsp;</span>
:::

**What it is.** Stand a row of dominoes on end. To be sure that every one of them falls, you do not check each domino. You check two things. First, the first domino is pushed over. Second, each domino that falls knocks over the next one. From those two facts every domino falls, even if the row holds a million of them, even if it never ends. That is *induction*: two small checks that cover infinitely many cases.

@@fig dominoes P(0) P(1) P(2) ... P(k) P(k+1) | P(k) is the claim "domino k falls". The base: the first one falls. The step: whenever P(k) holds, P(k + 1) holds. Two checks cover the whole row.

::: logic
To show that a claim P(k) is true for k = 0, 1, 2, and so on without end, check two things. (1) The *base*: P(0) is true. (2) The *step*: for any k, if P(k) is true then P(k + 1) is true. Then P(k) is true for every k. P(0) holds by (1). Then P(1) holds by (2), then P(2) by (2) again, as far as you care to go. The argument is short and finite, and it covers every case. It is true in every language.
:::

In symbols: if P(0) holds, and P(k) ⟹ P(k + 1) for every k, then P(k) holds for every k.

Axiom 20 already used this: a loop is right if a promise about its boxes is true before the first round (the base) and each round keeps it true (the step). Here the idea stands on its own, and it is used for far more than loops.

**A first proof: adding odd numbers.** Add the first few odd numbers: 1, then 1 + 3 = 4, then 1 + 3 + 5 = 9, then 16. The totals are squares. Does that go on for ever? The picture shows why. A square of dots grows into the next square when an L-shaped border is wrapped around two of its sides, and the L around a k × k square has 2k + 1 dots, which is the next odd number.

@@fig lsquare 5 | A 5 by 5 square of dots built from L-shaped layers of 1, 3, 5, 7 and 9 dots. Each layer is the next odd number, and each layer makes the square one dot wider.

In symbols: the claim P(k) is 1 + 3 + 5 + … + (2k − 1) = k². Base: P(1) says 1 = 1², which is true. Step: suppose P(k) is true. Add the next odd number, 2k + 1, to both sides: 1 + 3 + … + (2k − 1) + (2k + 1) = k² + 2k + 1. The right side is (k + 1)², because (k + 1) × (k + 1) = k² + k + k + 1 (Axiom 5). That is exactly P(k + 1).

Two more claims fall to the same two checks. The first is the sum of powers of two, which this book has used several times (the all-ones patterns of Axiom 9, the doubling list of Interlude A): 1 + 2 + 4 + … + 2<sup>k−1</sup> = 2<sup>k</sup> − 1. The second is the sum of the counting numbers: 1 + 2 + … + k = k × (k + 1) ÷ 2.

In symbols: for powers of two, P(k) is 1 + 2 + … + 2<sup>k−1</sup> = 2<sup>k</sup> − 1. Base: P(1) says 1 = 2<sup>1</sup> − 1. Step: add 2<sup>k</sup> to both sides: (2<sup>k</sup> − 1) + 2<sup>k</sup> = 2 × 2<sup>k</sup> − 1 = 2<sup>k+1</sup> − 1, which is P(k + 1). For the counting numbers, P(k) is 1 + 2 + … + k = k(k + 1)/2. Base: P(1) says 1 = 1 × 2 ÷ 2. Step: add k + 1 to both sides: k(k + 1)/2 + (k + 1) = k(k + 1)/2 + 2(k + 1)/2 = (k + 2)(k + 1)/2, which is P(k + 1).

The program runs all three claims for k = 1 to 8. The loop adds up the numbers one by one, and the formula sits beside each total.

```java ex=ind1
int odds = 0;                                // 1 + 3 + 5 + ...
int twos = 0;                                // 1 + 2 + 4 + ...
int run = 0;                                 // 1 + 2 + 3 + ...
System.out.println("  k  odds   k*k  twos 2^k-1   run  k(k+1)/2");
for (int k = 1; k <= 8; k++) {
    odds = odds + (2 * k - 1);               // the k-th odd number
    twos = twos + (1 << (k - 1));            // the k-th power of two: 2^(k-1)
    run = run + k;
    int square = k * k;
    int allOnes = (1 << k) - 1;              // 2^k - 1: the pattern of k ones (Axiom 9)
    int shortcut = k * (k + 1) / 2;
    System.out.println(String.format("%3d %5d %5d %5d %5d %5d %9d",
            k, odds, square, twos, allOnes, run, shortcut));
}
```
```python ex=ind1
odds = 0                                     # 1 + 3 + 5 + ...
twos = 0                                     # 1 + 2 + 4 + ...
run = 0                                      # 1 + 2 + 3 + ...
print("  k  odds   k*k  twos 2^k-1   run  k(k+1)/2")
for k in range(1, 9):
    odds = odds + (2 * k - 1)                # the k-th odd number
    twos = twos + (1 << (k - 1))             # the k-th power of two: 2^(k-1)
    run = run + k
    square = k * k
    ones = (1 << k) - 1                      # 2^k - 1: the pattern of k ones (Axiom 9)
    shortcut = k * (k + 1) // 2
    print(f"{k:3d} {odds:5d} {square:5d} {twos:5d} {ones:5d} {run:5d} {shortcut:9d}")
```

In every row the loop's total sits next to its formula, and the two agree: `odds` with `k*k`, `twos` with `2^k-1`, `run` with `k(k+1)/2`. Eight rows prove nothing about row nine. The two checks above are what prove it for every row. The last column also gives the shortcut promised in Axiom 20: one multiplication and one division in place of a loop of k additions.

**A proof you can run: a function that calls itself.** Look at what the proofs did. They explained a big case by a smaller one: the claim for k + 1 rests on the claim for k. A program can be built the same way. The power x<sup>k</sup> is x times x<sup>k−1</sup>, and x<sup>0</sup> is 1. As a function (Axiom 22):

::: newjava
A function may call *itself* inside its own body: `power` below does so on its last line. Each call gets its own boxes `x` and `k` on the stack (Axiom 22), so the calls do not disturb each other.
:::

```java ex=ind2
static long power(long x, int k) {
    if (k == 0) {
        return 1;                            // the base: x to the power 0 is 1
    }
    return x * power(x, k - 1);              // the step: x times the smaller case
}

public static void main(String[] args) {
    System.out.println(power(2, 10));
    System.out.println(power(3, 4));
    System.out.println(power(5, 0));
}
```
```python ex=ind2
def power(x, k):
    if k == 0:
        return 1                             # the base: x to the power 0 is 1
    return x * power(x, k - 1)               # the step: x times the smaller case


print(power(2, 10))
print(power(3, 4))
print(power(5, 0))
```

The two parts of the function match the two checks of induction line for line. The `if` line is the base: the smallest case is answered directly. The last line is the step: it trusts that `power(x, k - 1)` is already right, and builds the answer for k from it. That trust is the whole trick. When you write a function that calls itself, you do not trace every call down to the bottom. You assume it works for the smaller input (this assumption is called the *induction hypothesis*) and check only the one step. If the base and the step are both right, the function is right for every k.

In symbols: P(k) says power(x, k) = x<sup>k</sup>. Base: power(x, 0) = 1 = x<sup>0</sup>. Step: if power(x, k − 1) = x<sup>k−1</sup>, then power(x, k) = x × x<sup>k−1</sup> = x<sup>k</sup>.

@@fig callstack "power: x = 2, k = 3" "power: x = 2, k = 2" "power: x = 2, k = 1" "power: x = 2, k = 0" | While power(2, 3) runs, four calls are alive at once, each with its own x and k. The top one, with k = 0, answers 1 and goes away. Then the call below it can finish 2 × 1, and so on down the pile: 2, then 4, then 8.

**Without a base, the chain never ends.** Take the base case away and the induction has nothing to stand on. The value of k goes 3, 2, 1, 0, −1, −2, … and the chain of calls never reaches a smallest case. Both languages notice, and stop the program with an error instead of running for ever.

```java ex=ind3 diff
static long broken(long x, int k) {
    return x * broken(x, k - 1);             // no base case: k never stops falling
}

public static void main(String[] args) {
    try {
        broken(2, 3);
    } catch (StackOverflowError e) {
        System.out.println("the calls never stopped: " + e.getClass().getSimpleName());
    }
}
```
```python ex=ind3 diff
def broken(x, k):
    return x * broken(x, k - 1)              # no base case: k never stops falling


try:
    broken(2, 3)
except RecursionError as e:
    print("the calls never stopped: " + type(e).__name__)
```

::: fact
**How deep a chain of calls may go depends on the language.** Every call keeps its boxes on the stack (Axiom 22), and the stack has a limit. Python stops at 1000 nested calls by default (`sys.getrecursionlimit()` says so) and raises `RecursionError`; the function above got 999 calls deep. Java's limit comes from the size of its stack, 1 MB by default on this machine, and it differs from try to try: I measured 8,000, 13,000 and 39,000 calls for this small function in three tries, one straight after another. Past it Java throws `StackOverflowError`. So `power(2, 100000)` fails in both languages although the logic is right. For a long chain, use a loop (Axiom 20), or a function whose chain is short: Problem 19 halves k instead of taking one off.
:::

**A proof that builds the answer.** Induction does more than confirm. A proof by induction is also a *recipe*. Here is a puzzle. You have as many 3-coins and 5-coins as you like. Some amounts can be paid exactly (3, 5, 6, 8, 9, 10, …) and some cannot (1, 2, 4, 7). Is there an amount after which *every* amount can be paid? Yes: every amount from 8 up. Here is the proof, and then the program it gives for free.

In symbols: P(n) says "n can be paid with 3-coins and 5-coins". Base cases: P(8), since 8 = 3 + 5; P(9), since 9 = 3 + 3 + 3; P(10), since 10 = 5 + 5. Step: for n ≥ 11, if P(n − 3) is true then P(n) is true, because you can pay n − 3 and add one 3-coin.

Why three base cases? The step reaches back by 3, so each amount from 11 on relies on the one three smaller. From 8 the step reaches 11, 14, 17, …; from 9 it reaches 12, 15, …; from 10 it reaches 13, 16, …. These three chains together hit every amount from 8 up (Axiom 7: the remainder on division by 3 tells which chain an amount is on).

```java ex=ind4
int top = 30;
int[] threes = new int[top + 1];             // threes[n]: how many 3-coins pay n
int[] fives = new int[top + 1];              // fives[n]: how many 5-coins pay n
threes[8] = 1;                               // base: 8 = 3 + 5
fives[8] = 1;
threes[9] = 3;                               // base: 9 = 3 + 3 + 3
fives[10] = 2;                               // base: 10 = 5 + 5
for (int n = 11; n <= top; n++) {
    threes[n] = threes[n - 3] + 1;           // step: pay n - 3, then add one 3-coin
    fives[n] = fives[n - 3];
}
for (int n = 8; n <= 14; n++) {
    System.out.println(n + " = " + threes[n] + " x 3 + " + fives[n] + " x 5");
}
```
```python ex=ind4
top = 30
threes = [0] * (top + 1)                     # threes[n]: how many 3-coins pay n
fives = [0] * (top + 1)                      # fives[n]: how many 5-coins pay n
threes[8] = 1                                # base: 8 = 3 + 5
fives[8] = 1
threes[9] = 3                                # base: 9 = 3 + 3 + 3
fives[10] = 2                                # base: 10 = 5 + 5
for n in range(11, top + 1):
    threes[n] = threes[n - 3] + 1            # step: pay n - 3, then add one 3-coin
    fives[n] = fives[n - 3]
for n in range(8, 15):
    print(f"{n} = {threes[n]} x 3 + {fives[n]} x 5")
```

Each answer above 10 is made from the answer three places earlier, which was made before it. That is induction run forwards as a loop. The loop's promise (Axiom 20) is "boxes 8 to n − 1 hold correct payments", and each round keeps it true. Many problems later in the book are solved in this shape: fill a row of boxes from the smallest case upwards, each box made from boxes already filled.

**A pattern is not a proof.** Checking many cases is not the same as the step. Here is a famous formula: n² + n + 41. For n = 0, 1, 2, … it gives 41, 43, 47, 53, 61, … and every one of these is prime. How far does that go on?

```java ex=ind5
int good = 0;                                // how many values in a row were prime
for (int n = 0; n <= 100; n++) {
    int value = n * n + n + 41;
    int divisor = 0;                         // 0 means "no divisor found yet"
    for (int d = 2; d * d <= value && divisor == 0; d++) {
        if (value % d == 0) {
            divisor = d;
        }
    }
    if (divisor != 0) {
        int other = value / divisor;
        System.out.println("first failure: n = " + n);
        System.out.println(value + " = " + divisor + " x " + other);
        break;
    }
    good = good + 1;
}
System.out.println("prime " + good + " times in a row");
```
```python ex=ind5
good = 0                                     # how many values in a row were prime
for n in range(0, 101):
    value = n * n + n + 41
    divisor = 0                              # 0 means "no divisor found yet"
    d = 2
    while d * d <= value and divisor == 0:
        if value % d == 0:
            divisor = d
        d = d + 1
    if divisor != 0:
        other = value // divisor
        print("first failure: n = " + str(n))
        print(str(value) + " = " + str(divisor) + " x " + str(other))
        break
    good = good + 1
print("prime " + str(good) + " times in a row")
```

Forty cases in a row, and then a failure: for n = 40 the formula gives 1681, which is 41 × 41. The pattern had evidence but no step. Nothing says that if n² + n + 41 is prime, then the next value is too. Induction needs both checks, and the step is the one that cannot be skipped.

::: story label=documented src=pascal,maurolico
Blaise Pascal wrote his treatise on the arithmetical triangle in 1654 (it was printed in 1665). To prove facts about every row of the triangle, he proved the first row and then showed that each row follows from the one before: the two checks of this axiom. A similar argument, for the sum of the first n odd numbers, had been printed by Francesco Maurolico in 1575. Historians still disagree about how much of the modern principle each of them had.
:::

::: breaks
**Four slips.** (1) Checking cases instead of proving the step: forty primes in a row (above) are no proof of a forty-first. (2) Forgetting the base. A step alone proves nothing. Let P(k) say "k = k + 1". If P(k) is true, add 1 to both sides: k + 1 = k + 2, which is P(k + 1). The step is valid, yet the claim is false for every k, because the base P(0), "0 = 1", is false. (3) Too few base cases for the step: the coin step reaches back by 3, so it needs three starting cases. With only 8 as a base it would never reach 9, 10, 12 or 13. (4) A call that does not get smaller: a function that calls itself with the same input, or with an input that moves away from the base, never stops (shown above).
:::

::: try
Change the coin program to 4-coins and 7-coins. The step now reaches back by 4, so it needs four base cases. Find the smallest amount after which every amount can be paid, and write its four base cases. (The answer is 18, with base cases 18, 19, 20 and 21; 17 cannot be paid.)
:::

::: later
Induction is behind every loop promise (Axiom 20), every function that calls itself (the recursion block of Layer 1), fast powers (Problem 19 builds x<sup>k</sup> from x<sup>k/2</sup>), and every solution that fills boxes from small cases up to large ones. Axiom 27 uses it to prove how many steps a loop takes.
:::

```java ex=indcheck hidden
static long power(long x, int k) {
    if (k == 0) {
        return 1;
    }
    return x * power(x, k - 1);
}

static long broken(long x, int k) {
    return x * broken(x, k - 1);
}

static boolean payable(int n, int a, int b) {
    for (int i = 0; i * a <= n; i++) {
        if ((n - i * a) % b == 0) {
            return true;
        }
    }
    return false;
}

public static void main(String[] args) {
    boolean ok = true;
    long odds = 0;
    long twos = 0;
    long run = 0;
    for (int k = 1; k <= 60; k++) {
        odds = odds + 2 * k - 1;
        twos = twos + (1L << (k - 1));
        run = run + k;
        ok = ok && odds == (long) k * k && twos == (1L << k) - 1 && run == (long) k * (k + 1) / 2;
    }
    for (long x = 0; x <= 5; x++) {
        for (int k = 0; k <= 20; k++) {
            long loop = 1;
            for (int i = 0; i < k; i++) {
                loop = loop * x;
            }
            ok = ok && power(x, k) == loop;
        }
    }
    int top = 3000;
    int[] threes = new int[top + 1];
    int[] fives = new int[top + 1];
    threes[8] = 1;
    fives[8] = 1;
    threes[9] = 3;
    fives[10] = 2;
    for (int n = 11; n <= top; n++) {
        threes[n] = threes[n - 3] + 1;
        fives[n] = fives[n - 3];
    }
    for (int n = 8; n <= top; n++) {
        ok = ok && 3 * threes[n] + 5 * fives[n] == n;
    }
    StringBuilder bad = new StringBuilder();
    for (int n = 1; n <= 60; n++) {
        if (!payable(n, 3, 5)) {
            bad.append(n).append(' ');
        }
    }
    ok = ok && bad.toString().equals("1 2 4 7 ");
    int largest = 0;
    for (int n = 1; n <= 300; n++) {
        if (!payable(n, 4, 7)) {
            largest = n;
        }
    }
    ok = ok && largest == 17 && !payable(17, 4, 7);
    for (int n = 18; n <= 300; n++) {
        ok = ok && payable(n, 4, 7);
    }
    int good = 0;
    int firstBad = -1;
    for (int n = 0; n <= 100 && firstBad < 0; n++) {
        int value = n * n + n + 41;
        boolean prime = true;
        for (int d = 2; d * d <= value; d++) {
            if (value % d == 0) {
                prime = false;
            }
        }
        if (prime) {
            good++;
        } else {
            firstBad = n;
        }
    }
    ok = ok && firstBad == 40 && good == 40 && 40 * 40 + 40 + 41 == 41 * 41;
    boolean overflowed = false;
    try {
        broken(2, 3);
    } catch (StackOverflowError e) {
        overflowed = true;
    }
    ok = ok && overflowed;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=indcheck hidden
import sys


def power(x, k):
    if k == 0:
        return 1
    return x * power(x, k - 1)


def broken(x, k):
    return x * broken(x, k - 1)


def payable(n, a, b):
    return any((n - i * a) % b == 0 for i in range(n // a + 1))


ok = True
odds = twos = run = 0
for k in range(1, 61):
    odds += 2 * k - 1
    twos += 1 << (k - 1)
    run += k
    ok = ok and odds == k * k and twos == (1 << k) - 1 and run == k * (k + 1) // 2
for x in range(0, 6):
    for k in range(0, 21):
        ok = ok and power(x, k) == x ** k
top = 3000
threes = [0] * (top + 1)
fives = [0] * (top + 1)
threes[8], fives[8], threes[9], fives[10] = 1, 1, 3, 2
for n in range(11, top + 1):
    threes[n] = threes[n - 3] + 1
    fives[n] = fives[n - 3]
for n in range(8, top + 1):
    ok = ok and 3 * threes[n] + 5 * fives[n] == n
ok = ok and [n for n in range(1, 61) if not payable(n, 3, 5)] == [1, 2, 4, 7]
ok = ok and [n for n in range(1, 301) if not payable(n, 4, 7)][-1] == 17
ok = ok and all(payable(n, 4, 7) for n in range(18, 301))


def is_prime(v):
    return v > 1 and all(v % d for d in range(2, int(v ** 0.5) + 1))


values = [n * n + n + 41 for n in range(0, 101)]
first_bad = [n for n, v in enumerate(values) if not is_prime(v)][0]
ok = ok and first_bad == 40 and values[40] == 41 * 41 and all(is_prime(v) for v in values[:40])
try:
    broken(2, 3)
    ok = False
except RecursionError as e:
    ok = ok and type(e).__name__ == "RecursionError"
ok = ok and sys.getrecursionlimit() == 1000
print("OK" if ok else "WRONG")
```

::: answer
**False.** It is a prime forty times in a row, for n = 0 up to 39, and then it fails at n = 40. The last program on this card tries n = 0 to 100 and prints `first failure: n = 40`, then `1681 = 41 x 41`. Forty cases that work are no proof that the forty-first works. To prove a claim for *every* n you need the two parts of this card: a base, and a step.

In symbols: for n = 40, n × n + n + 41 = 1600 + 40 + 41 = 1681 = 41 × 41.
:::

@@axiom 27 steps "Counting steps" I-L0024 "Cost is the number of basic steps, counted as a function of the size of the input."

::: guess title="Guess first"
Program A has a loop inside a loop. The outer loop runs i from 1 to n, and for each i the inner loop runs from i to n, one step per inner round. For n = 1,000 it takes 500,500 steps. If the input doubles, to n = 2,000, about how many times as many steps does it take?<br>
(a) about 2 times as many<br>
(b) about 4 times as many<br>
(c) about 8 times as many<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** Two programs can give the same answer and still do very different amounts of work. A stopwatch cannot settle which is better, because it measures one machine on one day. So you *count*. A *step* is one basic move from the axioms: one addition, one comparison, one look into a numbered box, one turn of a loop. Then you ask how the number of steps grows as the input grows. That count, written T(n) for an input of size n, is the program's *cost*.

In symbols: T(n) = the number of steps taken on an input of size n.

*Size* needs care. For a row, the size is the number of boxes. For a number, the size is the number of its *digits* (Axiom 8), not its value: the number 1,000,000 has size 7. The first example below depends on this. Shelf card M4 showed how the counts n, n², log n and 2<sup>n</sup> grow as n grows. This axiom is how you get such a count for a real program, by counting what the program does.

::: logic
Counting steps works because a step is an *agreement*: you decide what one step is (one look, one round of a loop, one call), and then you count how many happen. Once the agreement is made, the count does not depend on the machine. A faster machine makes each step shorter, and does not change how the number of steps grows with n. The counting is done by logic, so the same loops give the same counts in Java and in Python.
:::

**Two ways to find a greatest common divisor.** The *greatest common divisor* of two whole numbers is the largest number that divides both: for 48 and 18 it is 6. The first method is the one you would think of first. Start at the smaller number and count down until some d divides both. The second is Euclid's rule: replace the pair (a, b) by the pair (b, a mod b), and repeat until the second number is 0. The first number is then the answer.

In symbols: gcd(a, b) = gcd(b, a mod b). The reason: write a = q × b + r, where r = a mod b (Axiom 7). A number that divides both b and r divides q × b + r, which is a (Axiom 5). A number that divides both a and b divides a − q × b, which is r. So the pairs (a, b) and (b, r) have exactly the same common divisors, and therefore the same greatest one.

@@fig euclid 21 13 | Euclid's rule for 21 and 13, drawn as cutting a rectangle into squares. Each round cuts off the biggest squares that fit, and the strip left over is the new, smaller rectangle. The side of the last square is the greatest common divisor, 1. Neighbours in the Fibonacci list (1, 1, 2, 3, 5, 8, 13, 21, … where each number is the sum of the two before it) are the slowest case: every round but the last cuts off just one square.

The program counts the steps of both methods. A *try* is one test of a candidate d. A *round* is one replacement of the pair.

::: newjava
`static int steps = 0;` placed outside every function makes one box that belongs to the whole class. All the functions see the same box, and it keeps its value from one call to the next. (A box made inside a function is gone when the call ends, Axiom 22.) Here the box is a counter that each function adds to.
:::

::: newpy
`global steps` at the top of a function means: "the name `steps` is the box outside, at the top of the file". Without it, `steps = steps + 1` would try to make a new box inside the function, and Python stops with an `UnboundLocalError`, because the new box has no value to read yet. A function needs `global` only when it *gives a new value* to the outside box. Also, `range(min(a, b), 0, -1)` counts down from the smaller number to 1 (Axiom 20), and `a, b = b, a % b` is the swap of Axiom 19 with a remainder on the right.
:::

```java ex=cost1
static int steps = 0;                        // one box shared by all the functions

static int gcdTryAll(int a, int b) {
    for (int d = Math.min(a, b); d >= 1; d--) {   // from the smaller number down
        steps = steps + 1;                   // one try
        if (a % d == 0 && b % d == 0) {
            return d;                        // the first d that divides both
        }
    }
    return 1;                                // never reached: 1 divides everything
}

static int gcdEuclid(int a, int b) {
    while (b != 0) {
        steps = steps + 1;                   // one round
        int rest = a % b;                    // the remainder (Axiom 7)
        a = b;
        b = rest;
    }
    return a;
}

static void report(int a, int b) {
    steps = 0;
    int answer = gcdTryAll(a, b);
    int tries = steps;
    steps = 0;
    gcdEuclid(a, b);
    int rounds = steps;
    System.out.println(String.format("%7d %7d  answer %2d  try-all %7d  Euclid %3d",
            a, b, answer, tries, rounds));
}

public static void main(String[] args) {
    report(48, 18);
    report(1071, 462);
    report(832040, 514229);
}
```
```python ex=cost1
steps = 0                                    # one box shared by all the functions


def gcd_try_all(a, b):
    global steps
    for d in range(min(a, b), 0, -1):        # from the smaller number down to 1
        steps = steps + 1                    # one try
        if a % d == 0 and b % d == 0:
            return d                         # the first d that divides both


def gcd_euclid(a, b):
    global steps
    while b != 0:
        steps = steps + 1                    # one round
        a, b = b, a % b                      # the pair (b, remainder)
    return a


def report(a, b):
    global steps
    steps = 0
    answer = gcd_try_all(a, b)
    tries = steps
    steps = 0
    gcd_euclid(a, b)
    rounds = steps
    print(f"{a:7d} {b:7d}  answer {answer:2d}  try-all {tries:7d}  Euclid {rounds:3d}")


report(48, 18)
report(1071, 462)
report(832040, 514229)
```

Both methods give the same answers, at very different costs. For 48 and 18 the gap is small: 13 tries against 3 rounds. For 1071 and 462 it is 442 tries against 3 rounds. For the last pair, two neighbours in the Fibonacci list, it is 514,229 tries against 28 rounds, which is more than 18,000 times fewer.

Why does the gap grow? Try-all starts at the *value* of the smaller number and may count all the way down. Its cost is about that value, and a number with d digits has a value near 10<sup>d</sup>. Each extra digit multiplies the work by 10: this is the doubling cliff of shelf card M4, with 10 in the place of 2. Euclid's rule behaves very differently. The remainder a mod b is always less than half of a: if b is at most half of a, the remainder is less than b; if b is more than half of a, the remainder is a − b. So two rounds at least halve the larger number, and the rounds cannot go on for long. Each extra digit adds only a few rounds.

In symbols: a mod b < a ÷ 2. For a smaller number with d digits, try-all makes up to 10<sup>d</sup> tries. Euclid's rule makes at most 5 × d rounds. For d = 6 that is 30 rounds at most (the run above needed 28). For two 10-digit numbers it is 50 rounds at most, where try-all may need almost ten billion tries. The bound of 5 × d is reached: 13 and 8 need exactly 5 rounds.

**Counting looks: searching a row.** Here the steps are *looks* into numbered boxes (Axiom 23). To find a wanted item in a row, open the boxes one by one from the first, and stop as soon as you find it (Axiom 21). How many looks does that take? It depends on where the item is, so there are three questions: the best case, the worst case and the average. The helper `look` runs one search and prints its looks.

```java ex=cost2
static int steps = 0;                        // the number of looks so far

static int scan(int[] row, int wanted) {
    for (int i = 0; i < row.length; i++) {
        steps = steps + 1;                   // one look into one box
        if (row[i] == wanted) {
            return i;                        // found: stop early
        }
    }
    return -1;                               // not there
}

static void look(int[] row, int wanted, String what) {
    steps = 0;
    scan(row, wanted);
    System.out.println("looks needed, " + what + ": " + steps);
}

public static void main(String[] args) {
    int[] row = {40, 12, 7, 33, 25, 9, 18, 51, 2, 30};
    look(row, 40, "best case (first box)");
    look(row, 30, "worst case (last box)");
    look(row, 99, "item not there");
    int total = 0;
    for (int value : row) {
        steps = 0;
        scan(row, value);
        total = total + steps;
    }
    System.out.println("looks needed, average over the ten items: " + total / 10.0);
}
```
```python ex=cost2
steps = 0                                    # the number of looks so far


def scan(row, wanted):
    global steps
    for i in range(len(row)):
        steps = steps + 1                    # one look into one box
        if row[i] == wanted:
            return i                         # found: stop early
    return -1                                # not there


def look(row, wanted, what):
    global steps
    steps = 0
    scan(row, wanted)
    print("looks needed, " + what + ": " + str(steps))


row = [40, 12, 7, 33, 25, 9, 18, 51, 2, 30]
look(row, 40, "best case (first box)")
look(row, 30, "worst case (last box)")
look(row, 99, "item not there")
total = 0
for value in row:
    steps = 0
    scan(row, value)
    total = total + steps
print("looks needed, average over the ten items: " + str(total / 10))
```

The best case is 1 look: the item is in the first box. The worst case is 10: the item is in the last box, or it is not there at all, and you cannot be sure that it is missing until every box has been opened. The average over the ten items is 5.5.

In symbols: looking for each of n items in turn costs 1, 2, 3, …, n looks. The average is (1 + 2 + … + n) ÷ n = (n × (n + 1) ÷ 2) ÷ n = (n + 1) ÷ 2, using the sum that Axiom 26 proved. For a million boxes the average is 500,000.5 looks. Half of n is still proportional to n, so the average and the worst case grow the same way.

Which number should you quote? When you make a promise, quote the *worst case*: no input can cost more. The average is useful too, but it depends on which inputs you expect. The best case is rarely worth quoting.

**When the loops are tangled: the doubling test.** Often there is no easy formula, because the loops are nested with odd bounds. Then let the program do the counting, and watch how the count responds when the input *doubles*. Each of the three functions below counts its own steps; the comments say how its loops differ.

::: newjava
`(double) a[k + 1] / a[k]` turns the whole number `a[k + 1]` into a decimal *before* the division, so that Java keeps the fraction. Without `(double)`, a whole-number division would cut the fraction away (Axiom 7). `"%.2f"` writes a decimal with two digits after the point.
:::

```java ex=cost3
static long countA(int n) {
    long steps = 0;
    for (int i = 1; i <= n; i++) {
        for (int j = i; j <= n; j++) {       // the inner loop starts at i
            steps = steps + 1;
        }
    }
    return steps;
}

static long countB(int n) {
    long steps = 0;
    for (int i = 1; i <= n; i = i * 2) {     // i doubles: 1, 2, 4, 8, ...
        for (int j = 1; j <= n; j++) {
            steps = steps + 1;
        }
    }
    return steps;
}

static long countC(int n) {
    long steps = 0;
    for (int size = n; size >= 1; size = size / 2) {   // size halves: n, n/2, ...
        for (int j = 1; j <= size; j++) {
            steps = steps + 1;
        }
    }
    return steps;
}

public static void main(String[] args) {
    System.out.println("      n         A       B       C");
    for (int n = 500; n <= 2000; n = n * 2) {
        System.out.println(String.format("%7d %9d %7d %7d",
                n, countA(n), countB(n), countC(n)));
    }
    for (int n = 1000; n <= 2000; n = n * 2) {
        double ra = (double) countA(n) / countA(n / 2);
        double rb = (double) countB(n) / countB(n / 2);
        double rc = (double) countC(n) / countC(n / 2);
        System.out.println(String.format("n %d to %d: A x%.2f  B x%.2f  C x%.2f",
                n / 2, n, ra, rb, rc));
    }
}
```
```python ex=cost3
def count_a(n):
    steps = 0
    for i in range(1, n + 1):
        for j in range(i, n + 1):            # the inner loop starts at i
            steps = steps + 1
    return steps


def count_b(n):
    steps = 0
    i = 1
    while i <= n:                            # i doubles: 1, 2, 4, 8, ...
        for j in range(1, n + 1):
            steps = steps + 1
        i = i * 2
    return steps


def count_c(n):
    steps = 0
    size = n
    while size >= 1:                         # size halves: n, n/2, ...
        for j in range(1, size + 1):
            steps = steps + 1
        size = size // 2
    return steps


print("      n         A       B       C")
for n in [500, 1000, 2000]:
    print(f"{n:7d} {count_a(n):9d} {count_b(n):7d} {count_c(n):7d}")
for n in [1000, 2000]:
    ra = count_a(n) / count_a(n // 2)
    rb = count_b(n) / count_b(n // 2)
    rc = count_c(n) / count_c(n // 2)
    print(f"n {n // 2} to {n}: A x{ra:.2f}  B x{rb:.2f}  C x{rc:.2f}")
```

Read the last two lines. When n doubles, the count of A grows about 4 times, the count of C about 2 times, and the count of B a little more than 2 times, with the ratio creeping down (2.22, then 2.20). This is the *doubling test*, and it works as a rule of thumb. A ratio near 2 means the cost grows like n. A ratio near 4 means n². A ratio near 8 means n³. A ratio a little above 2, drifting down towards 2, means n × log n: faster than n, and far slower than n². Notice that `countC` has two loops, one inside the other, and still grows like n. Two nested loops do not always cost n². What counts is the *total* number of rounds of the inner loop, added up over all the rounds of the outer one.

In symbols: for A the total is n + (n − 1) + … + 1 = n × (n + 1) ÷ 2, the sum of Axiom 26. For B the outer index takes the values 1, 2, 4, … up to n, and each value costs n steps: for n = 1000 there are 10 values (1 to 512), so 10 × 1000 = 10,000. For C the total is n + n ÷ 2 + n ÷ 4 + … + 1, which is less than 2 × n. Read the sum backwards: 1 + 2 + 4 + … + 2<sup>k</sup> = 2<sup>k+1</sup> − 1 is less than 2 × 2<sup>k</sup>, which is the powers-of-two sum proved in Axiom 26.

**When the count explodes: calls that call themselves.** The function `fib` finds the Fibonacci numbers, 0, 1, 1, 2, 3, 5, 8, and so on, straight from their definition: fib(n) is fib(n − 1) + fib(n − 2), and fib(0) = 0 and fib(1) = 1. It is a function that calls itself (Axiom 26), and each call is one step here. A second version uses a loop and two boxes. Both give the same values. Count what each one costs.

```java ex=cost4
static long calls = 0;                       // how many times fib has been called

static long fib(int n) {
    calls = calls + 1;                       // one call
    if (n <= 1) {
        return n;                            // the base: fib(0) = 0, fib(1) = 1
    }
    return fib(n - 1) + fib(n - 2);          // the step: from two smaller cases
}

static long fibLoop(int n) {
    long before = 0;                         // fib(0)
    long now = 1;                            // fib(1)
    for (int i = 0; i < n; i++) {
        long next = before + now;
        before = now;
        now = next;
    }
    return before;                           // after n rounds: fib(n)
}

public static void main(String[] args) {
    for (int n = 5; n <= 25; n = n + 5) {
        calls = 0;
        long value = fib(n);
        System.out.println("fib(" + n + ") = " + value + " took " + calls + " calls");
    }
    System.out.println("the loop for fib(25): " + fibLoop(25) + " in 25 rounds");
}
```
```python ex=cost4
calls = 0                                    # how many times fib has been called


def fib(n):
    global calls
    calls = calls + 1                        # one call
    if n <= 1:
        return n                             # the base: fib(0) = 0, fib(1) = 1
    return fib(n - 1) + fib(n - 2)           # the step: from two smaller cases


def fib_loop(n):
    before = 0                               # fib(0)
    now = 1                                  # fib(1)
    for i in range(n):
        before, now = now, before + now
    return before                            # after n rounds: fib(n)


for n in range(5, 26, 5):
    calls = 0
    value = fib(n)
    print(f"fib({n}) = {value} took {calls} calls")
print(f"the loop for fib(25): {fib_loop(25)} in 25 rounds")
```

Each time n grows by 5, the number of calls grows about 11 times: 15, 177, 1,973, 21,891, 242,785. Adding a *fixed amount* to n *multiplies* the cost by a fixed factor. That is exponential growth, the doubling cliff of shelf card M4. One more place in n multiplies the calls by about 1.6. The loop gives the same answer, fib(25) = 75,025, in 25 rounds.

The cost of the loop is easy: n rounds. For the recursive version, count the calls themselves. A call of fib(n) is one call, plus all the calls made by fib(n − 1), plus all the calls made by fib(n − 2). So:

In symbols: calls(n) = 1 + calls(n − 1) + calls(n − 2), with calls(0) = calls(1) = 1. The count never goes down as n grows, so calls(n − 1) ≥ calls(n − 2), and therefore calls(n) ≥ 2 × calls(n − 2). Going two places down at least halves the count, so calls(n) is at least about 2<sup>n/2</sup>. The exact count has a neat form: calls(n) = 2 × fib(n + 1) − 1. Proof by induction (Axiom 26) with two base cases, since the step reaches back two places: calls(0) = 1 = 2 × fib(1) − 1, and calls(1) = 1 = 2 × fib(2) − 1. Step: calls(n) = 1 + (2 × fib(n) − 1) + (2 × fib(n − 1) − 1) = 2 × (fib(n) + fib(n − 1)) − 1 = 2 × fib(n + 1) − 1.

With the formula you can look far beyond what you would want to run: fib(30) takes 2,692,537 calls, fib(40) takes 331,160,281, and fib(50) takes 40,730,022,147. For fib(100) the count has 22 digits. I checked the formula against the counted calls for every n up to 22.

Why so many calls? The recursive version forgets what it has worked out. To find fib(5) it works out fib(3) twice. For fib(6) it works out fib(3) three times, and for fib(7) five times, from scratch each time. The loop works out each value once and keeps it in a box. A later layer shows how to give the recursive version a memory too, so that it also costs about n steps.

::: fact
**What counts as one step is not the same everywhere.** Adding two fixed-width integers (Axiom 10) is one step in Java. Python's integers have no fixed width, so adding two numbers of a million digits is not one step: it takes about as many steps as there are digits. Reading a box is one step in the count, yet on a real machine a box far from the ones read just before can take longer. Joining two pieces of text with `+` may copy every letter of both. The counting still works, as long as you say what you count and keep to it. When the details matter, find out what the library does.
:::

::: story label=documented src=lame,hartmanis,cobham
In 1844 the French mathematician Gabriel Lamé proved that Euclid's rule never needs more rounds than five times the number of digits of the smaller number, and he used the Fibonacci numbers to do it. Some histories of the subject start from this proof, because it states the cost of a method as a function of the size of its input. The field got its name in 1965, when Juris Hartmanis and Richard Stearns published a paper titled *On the Computational Complexity of Algorithms*. A related paper by Alan Cobham had been published a year earlier.
:::

::: breaks
**Four slips.** (1) Counting the *value* instead of the *size*. For a number, the size is its digits, so a loop that runs "n times" for a 10-digit number n runs billions of times (try-all above). (2) Missing a loop that hides inside a library call. `contains` on a Java list and `in` on a Python list look at every box. `insert(0, x)` slides every item along. Joining text may copy it. One such line inside a loop makes two loops, one inside the other. (3) Trusting a small test. Everything is fast for n = 10. Run n, 2n and 4n (the doubling test) before you believe a cost. (4) Mixing up best, average and worst case. Say which one you mean, and quote the worst case when you make a promise.
:::

::: try
In `countC`, change `size = size / 2` to `size = size - 3` and run the doubling test again. What ratio do you get, and what does it tell you? (The ratio is near 4, so the cost grows like n². The sizes n, n − 3, n − 6, … make about n ÷ 3 rounds with an average size of about n ÷ 2, which is about n² ÷ 6 steps in all.)
:::

::: later
From Problem 1 on, each solution says what it costs, in one line such as "one pass over the digits: about log n steps", and how many numbered boxes (Axiom 23) the plan needs. The same habit reaches past code. When you design a system you count too: requests a second, items in each request, trips over a network. The arithmetic is the one you have just used.
:::

```java ex=costcheck hidden
import java.math.BigInteger;

static int steps = 0;
static long calls = 0;
static int[] seen = new int[40];

static int gcdTryAll(int a, int b) {
    for (int d = Math.min(a, b); d >= 1; d--) {
        steps = steps + 1;
        if (a % d == 0 && b % d == 0) {
            return d;
        }
    }
    return 1;
}

static int gcdEuclid(int a, int b) {
    while (b != 0) {
        steps = steps + 1;
        int rest = a % b;
        a = b;
        b = rest;
    }
    return a;
}

static int scan(int[] row, int wanted) {
    for (int i = 0; i < row.length; i++) {
        steps = steps + 1;
        if (row[i] == wanted) {
            return i;
        }
    }
    return -1;
}

static long countA(int n) {
    long total = 0;
    for (int i = 1; i <= n; i++) {
        for (int j = i; j <= n; j++) {
            total = total + 1;
        }
    }
    return total;
}

static long countB(int n) {
    long total = 0;
    for (int i = 1; i <= n; i = i * 2) {
        for (int j = 1; j <= n; j++) {
            total = total + 1;
        }
    }
    return total;
}

static long countC(int n) {
    long total = 0;
    for (int size = n; size >= 1; size = size / 2) {
        for (int j = 1; j <= size; j++) {
            total = total + 1;
        }
    }
    return total;
}

static long countD(int n) {
    long total = 0;
    for (int size = n; size >= 1; size = size - 3) {
        for (int j = 1; j <= size; j++) {
            total = total + 1;
        }
    }
    return total;
}

static long fib(int n) {
    calls = calls + 1;
    if (n <= 1) {
        return n;
    }
    return fib(n - 1) + fib(n - 2);
}

static long fibSeen(int n) {
    seen[n] = seen[n] + 1;
    if (n <= 1) {
        return n;
    }
    return fibSeen(n - 1) + fibSeen(n - 2);
}

static long fibLoop(int n) {
    long before = 0;
    long now = 1;
    for (int i = 0; i < n; i++) {
        long next = before + now;
        before = now;
        now = next;
    }
    return before;
}

public static void main(String[] args) {
    boolean ok = true;
    for (int a = 1; a <= 120; a++) {
        for (int b = 1; b <= 120; b++) {
            ok = ok && gcdTryAll(a, b) == gcdEuclid(a, b);
        }
    }
    int[][] pairs = {{48, 18}, {1071, 462}, {832040, 514229}};
    int[] answers = {6, 21, 1};
    int[] tries = {13, 442, 514229};
    int[] rounds = {3, 3, 28};
    for (int k = 0; k < 3; k++) {
        steps = 0;
        ok = ok && gcdTryAll(pairs[k][0], pairs[k][1]) == answers[k] && steps == tries[k];
        steps = 0;
        ok = ok && gcdEuclid(pairs[k][0], pairs[k][1]) == answers[k] && steps == rounds[k];
    }
    ok = ok && 514229 / 28 > 18000;
    for (int a = 1; a <= 2000; a++) {
        for (int b = 1; b <= a; b++) {
            steps = 0;
            gcdEuclid(a, b);
            int digits = String.valueOf(b).length();
            int bits = 32 - Integer.numberOfLeadingZeros(a);
            ok = ok && steps <= 5 * digits && steps <= 2 * bits && 2 * (a % b) < a;
        }
    }
    steps = 0;
    gcdEuclid(13, 8);
    ok = ok && steps == 5;
    long[] f = new long[47];
    f[1] = 1;
    for (int n = 2; n <= 46; n++) {
        f[n] = f[n - 1] + f[n - 2];
    }
    for (int n = 2; n <= 45; n++) {
        steps = 0;
        int g = gcdEuclid((int) f[n + 1], (int) f[n]);
        ok = ok && g == 1 && steps == n - 1;
    }
    ok = ok && String.valueOf(9999999999L).length() == 10 && 5 * 10 == 50;
    for (int n = 1; n <= 50; n++) {
        int[] row = new int[n];
        for (int i = 0; i < n; i++) {
            row[i] = 7 * i + 3;
        }
        int sum = 0;
        for (int i = 0; i < n; i++) {
            steps = 0;
            scan(row, row[i]);
            sum = sum + steps;
        }
        ok = ok && sum == n * (n + 1) / 2;
        steps = 0;
        scan(row, -5);
        ok = ok && steps == n;
    }
    for (int n = 1; n <= 300; n++) {
        int top = 31 - Integer.numberOfLeadingZeros(n);
        ok = ok && countA(n) == (long) n * (n + 1) / 2;
        ok = ok && countB(n) == (long) n * (top + 1);
        ok = ok && countC(n) == 2L * n - Integer.bitCount(n);
    }
    ok = ok && countA(1000) == 500500 && countA(2000) == 2001000 && countA(4000) == 8002000;
    ok = ok && countB(1000) == 10000 && countB(2000) == 22000 && countB(4000) == 48000;
    ok = ok && countC(1000) == 1994 && countC(2000) == 3994 && countC(4000) == 7994;
    ok = ok && countA(500) == 125250 && countB(500) == 4500 && countC(500) == 994;
    String[] lines = new String[2];
    for (int k = 0; k < 2; k++) {
        int m = 1000 * (k + 1);
        lines[k] = String.format("A x%.2f  B x%.2f  C x%.2f",
                (double) countA(m) / countA(m / 2), (double) countB(m) / countB(m / 2),
                (double) countC(m) / countC(m / 2));
    }
    ok = ok && lines[0].equals("A x4.00  B x2.22  C x2.01")
            && lines[1].equals("A x4.00  B x2.20  C x2.00");
    ok = ok && countD(1000) == 167167 && countD(2000) == 667667;
    double ratio = (double) countD(2000) / countD(1000);
    ok = ok && ratio > 3.9 && ratio < 4.1;
    for (int n = 0; n <= 22; n++) {
        calls = 0;
        long value = fib(n);
        ok = ok && value == fibLoop(n) && calls == 2 * fibLoop(n + 1) - 1;
    }
    int[] counts = {15, 177, 1973, 21891, 242785};
    for (int k = 0; k < 5; k++) {
        calls = 0;
        fib(5 * (k + 1));
        ok = ok && calls == counts[k];
    }
    ok = ok && fibLoop(25) == 75025;
    ok = ok && 2 * fibLoop(31) - 1 == 2692537L;
    ok = ok && 2 * fibLoop(41) - 1 == 331160281L;
    ok = ok && 2 * fibLoop(51) - 1 == 40730022147L && fibLoop(51) == 20365011074L;
    BigInteger p = BigInteger.ZERO;
    BigInteger q = BigInteger.ONE;
    for (int i = 0; i < 101; i++) {
        BigInteger next = p.add(q);
        p = q;
        q = next;
    }
    BigInteger hundred = p.multiply(BigInteger.valueOf(2)).subtract(BigInteger.ONE);
    ok = ok && hundred.toString().length() == 22;
    ok = ok && hundred.toString().equals("1146295688027634168201");
    int[] expected = {2, 3, 5};
    for (int k = 0; k < 3; k++) {
        seen = new int[40];
        fibSeen(5 + k);
        ok = ok && seen[3] == expected[k];
    }
    ok = ok && 1000000 + 1 == 1000001 && String.valueOf(1000000).length() == 7;
    System.out.println(ok ? "OK" : "WRONG");
}
```
```python ex=costcheck hidden
steps = 0
calls = 0


def gcd_try_all(a, b):
    global steps
    for d in range(min(a, b), 0, -1):
        steps = steps + 1
        if a % d == 0 and b % d == 0:
            return d


def gcd_euclid(a, b):
    global steps
    while b != 0:
        steps = steps + 1
        a, b = b, a % b
    return a


def scan(row, wanted):
    global steps
    for i in range(len(row)):
        steps = steps + 1
        if row[i] == wanted:
            return i
    return -1


def count_a(n):
    total = 0
    for i in range(1, n + 1):
        for j in range(i, n + 1):
            total = total + 1
    return total


def count_b(n):
    total = 0
    i = 1
    while i <= n:
        for j in range(1, n + 1):
            total = total + 1
        i = i * 2
    return total


def count_c(n):
    total = 0
    size = n
    while size >= 1:
        for j in range(1, size + 1):
            total = total + 1
        size = size // 2
    return total


def count_d(n):
    total = 0
    size = n
    while size >= 1:
        for j in range(1, size + 1):
            total = total + 1
        size = size - 3
    return total


def fib(n):
    global calls
    calls = calls + 1
    if n <= 1:
        return n
    return fib(n - 1) + fib(n - 2)


seen = {}


def fib_seen(n):
    seen[n] = seen.get(n, 0) + 1
    if n <= 1:
        return n
    return fib_seen(n - 1) + fib_seen(n - 2)


def fib_loop(n):
    before, now = 0, 1
    for i in range(n):
        before, now = now, before + now
    return before


ok = True
for a in range(1, 121):
    for b in range(1, 121):
        ok = ok and gcd_try_all(a, b) == gcd_euclid(a, b)
for (a, b), answer, tries, rounds in [((48, 18), 6, 13, 3), ((1071, 462), 21, 442, 3),
                                      ((832040, 514229), 1, 514229, 28)]:
    steps = 0
    ok = ok and gcd_try_all(a, b) == answer and steps == tries
    steps = 0
    ok = ok and gcd_euclid(a, b) == answer and steps == rounds
ok = ok and 514229 // 28 > 18000
for a in range(1, 2001):
    for b in range(1, a + 1):
        steps = 0
        gcd_euclid(a, b)
        ok = ok and steps <= 5 * len(str(b)) and steps <= 2 * a.bit_length() and 2 * (a % b) < a
steps = 0
gcd_euclid(13, 8)
ok = ok and steps == 5
f = [0, 1]
for n in range(2, 47):
    f.append(f[n - 1] + f[n - 2])
for n in range(2, 46):
    steps = 0
    g = gcd_euclid(f[n + 1], f[n])
    ok = ok and g == 1 and steps == n - 1
ok = ok and len(str(9999999999)) == 10 and 5 * 10 == 50
for n in range(1, 51):
    row = [7 * i + 3 for i in range(n)]
    total = 0
    for value in row:
        steps = 0
        scan(row, value)
        total = total + steps
    ok = ok and total == n * (n + 1) // 2
    steps = 0
    scan(row, -5)
    ok = ok and steps == n
for n in range(1, 301):
    top = n.bit_length() - 1
    ok = ok and count_a(n) == n * (n + 1) // 2
    ok = ok and count_b(n) == n * (top + 1)
    ok = ok and count_c(n) == 2 * n - bin(n).count("1")
ok = ok and (count_a(1000), count_a(2000), count_a(4000)) == (500500, 2001000, 8002000)
ok = ok and (count_b(1000), count_b(2000), count_b(4000)) == (10000, 22000, 48000)
ok = ok and (count_c(1000), count_c(2000), count_c(4000)) == (1994, 3994, 7994)
ok = ok and (count_a(500), count_b(500), count_c(500)) == (125250, 4500, 994)
for m, expected in [(1000, "A x4.00  B x2.22  C x2.01"), (2000, "A x4.00  B x2.20  C x2.00")]:
    got = (f"A x{count_a(m) / count_a(m // 2):.2f}  B x{count_b(m) / count_b(m // 2):.2f}  "
           f"C x{count_c(m) / count_c(m // 2):.2f}")
    ok = ok and got == expected
ok = ok and count_d(1000) == 167167 and count_d(2000) == 667667
ratio = count_d(2000) / count_d(1000)
ok = ok and 3.9 < ratio < 4.1
for n in range(0, 23):
    calls = 0
    value = fib(n)
    ok = ok and value == fib_loop(n) and calls == 2 * fib_loop(n + 1) - 1
for k, expected in enumerate([15, 177, 1973, 21891, 242785]):
    calls = 0
    fib(5 * (k + 1))
    ok = ok and calls == expected
ok = ok and fib_loop(25) == 75025
ok = ok and 2 * fib_loop(31) - 1 == 2692537
ok = ok and 2 * fib_loop(41) - 1 == 331160281
ok = ok and 2 * fib_loop(51) - 1 == 40730022147 and fib_loop(51) == 20365011074
hundred = 2 * fib_loop(101) - 1
ok = ok and len(str(hundred)) == 22 and str(hundred) == "1146295688027634168201"
for k, expected in enumerate([2, 3, 5]):
    seen = {}
    fib_seen(5 + k)
    ok = ok and seen[3] == expected
ok = ok and len(str(1000000)) == 7
print("OK" if ok else "WRONG")
```

::: answer
**(b), about 4 times.** The table on this card shows A at 500,500 steps for n = 1,000 and at 2,001,000 steps for n = 2,000. The last line of its output says that doubling n multiplied A by 4.00, B by 2.20 and C by 2.00. Doubling the input quadruples the work of a loop inside a loop, while the other two programs, B and C, grow far more gently.

In symbols: A(n) = 1 + 2 + … + n = n × (n + 1) ÷ 2, so A(1,000) = 500,500 and A(2,000) = 2,001,000, and 2,001,000 ÷ 500,500 ≈ 4.
:::
