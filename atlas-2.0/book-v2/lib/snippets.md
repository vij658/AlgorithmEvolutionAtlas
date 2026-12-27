<!-- V9 · 2026-12-26 20:52 CST -->
@@snippet iseven home=bl:evenodd
```java
static boolean isEven(int n) {
    return n % 2 == 0;                          // remainder 0: every dot has a partner
}
```
```python
def is_even(n):
    return n % 2 == 0                           # remainder 0: every dot has a partner
```

@@snippet yesno home=bl:evenodd
```java
static String yesNo(boolean answer) {
    if (answer) {
        return "yes";
    }
    return "no";
}
```
```python
def yes_no(answer):
    if answer:
        return "yes"
    return "no"
```

@@snippet ismultiple home=bl:divisible
```java
static boolean isMultiple(int n, int d) {
    return d != 0 && n % d == 0;                // never divide by 0
}
```
```python
def is_multiple(n, d):
    return d != 0 and n % d == 0                # never divide by 0
```

@@snippet adddigits home=bl:carry
```java
static int[] addDigits(int[] a, int[] b, int base, boolean trace) {
    int n = Math.max(a.length, b.length);
    int[] answer = new int[n + 1];              // one spare column
    int carry = 0;
    for (int i = 0; i < n; i++) {
        int x = 0;
        if (i < a.length) {
            x = a[i];                           // a's digit in this column, if any
        }
        int y = 0;
        if (i < b.length) {
            y = b[i];
        }
        int total = x + y + carry;              // the whole column
        int write = total % base;               // the last digit: write it
        int out = total / base;                 // the rest: carry it
        answer[i] = write;
        if (trace) {
            System.out.print(String.format("%6d %3d %3d %3d", i, x, y, carry));
            System.out.println(String.format(" %6d %6d %4d", total, write, out));
        }
        carry = out;
    }
    answer[n] = carry;                          // a carry out of the last column
    return answer;
}
```
```python
def add_digits(a, b, base, trace):
    n = max(len(a), len(b))
    answer = [0] * (n + 1)                      # one spare column
    carry = 0
    for i in range(n):
        x = 0
        if i < len(a):
            x = a[i]                            # a's digit in this column, if any
        y = 0
        if i < len(b):
            y = b[i]
        total = x + y + carry                   # the whole column
        write = total % base                    # the last digit: write it
        out = total // base                     # the rest: carry it
        answer[i] = write
        if trace:
            print(f"{i:6d} {x:3d} {y:3d} {carry:3d}", end="")
            print(f" {total:6d} {write:6d} {out:4d}")
        carry = out
    answer[n] = carry                           # a carry out of the last column
    return answer
```

@@snippet showdigits home=bl:carry
```java
static String show(int[] digits) {              // last digit first
    String text = "";
    for (int i = digits.length - 1; i >= 0; i--) {
        if (text.length() > 0 || digits[i] != 0 || i == 0) {
            text = text + digits[i];            // skip the zeros in front of the number
        }
    }
    return text;
}
```
```python
def show(digits):                               # last digit first
    text = ""
    for i in range(len(digits) - 1, -1, -1):
        if len(text) > 0 or digits[i] != 0 or i == 0:
            text = text + str(digits[i])        # skip the zeros in front of the number
    return text
```

@@snippet bits8 home=bl:lowbit
```java
static String bits8(int x) {                    // the low 8 bits, zeros in front
    String text = Integer.toBinaryString(x & 255);
    while (text.length() < 8) {
        text = "0" + text;
    }
    return text;
}
```
```python
def bits8(x):                                   # the low 8 bits, zeros in front
    return format(x & 255, "08b")
```

@@snippet clearlowest home=bl:lowbit
```java
static int clearLowest(int n) {
    return n & (n - 1);                         // switch off the lowest 1
}
```
```python
def clear_lowest(n):
    return n & (n - 1)                          # switch off the lowest 1
```

@@snippet nextfraction home=sh:probability
```java
static long state = 12345;                      // the generator's one box of memory

static double nextFraction() {                  // from 0 up to (not including) 1
    state = (state * 25214903917L + 11) & 281474976710655L;   // keep the low 48 bits
    return (state >> 16) / 4294967296.0;        // the top 32 bits, as a fraction
}
```
```python
state = 12345                                   # the generator's one box of memory


def next_fraction():                            # from 0 up to (not including) 1
    global state
    state = (state * 25214903917 + 11) % (1 << 48)    # keep the low 48 bits
    return (state >> 16) / 4294967296           # the top 32 bits, as a fraction
```

@@snippet rolldie home=sh:probability
```java
static int roll() {
    return (int) (nextFraction() * 6) + 1;      // a whole number from 1 to 6
}
```
```python
def roll():
    return int(next_fraction() * 6) + 1         # a whole number from 1 to 6
```

@@snippet meanspread home=sh:stats
```java
static double mean(int[] numbers) {             // add them all up, divide by how many
    int sum = 0;
    for (int value : numbers) {
        sum = sum + value;
    }
    return (double) sum / numbers.length;       // (double) first, or the division cuts
}

static double spread(int[] numbers) {           // the standard deviation
    double average = mean(numbers);
    double total = 0;
    for (int value : numbers) {
        double distance = value - average;      // how far this value is from the mean
        total = total + distance * distance;    // squared: below and above both count
    }
    return Math.sqrt(total / numbers.length);
}
```
```python
def mean(numbers):                              # add them all up, divide by how many
    return sum(numbers) / len(numbers)          # Python's / always gives a decimal


def spread(numbers):                            # the standard deviation
    average = mean(numbers)
    total = 0
    for value in numbers:
        distance = value - average              # how far this value is from the mean
        total = total + distance * distance     # squared: below and above both count
    return (total / len(numbers)) ** 0.5        # a square root is the power 1/2 (M1)
```

@@snippet signups home=sh:abtest
```java
static int signups(int visitors, double rate) {
    int count = 0;
    for (int i = 0; i < visitors; i++) {
        if (nextFraction() < rate) {            // this visitor signs up
            count = count + 1;
        }
    }
    return count;
}
```
```python
def signups(visitors, rate):
    count = 0
    for i in range(visitors):
        if next_fraction() < rate:              # this visitor signs up
            count = count + 1
    return count
```

@@snippet gapz home=sh:abtest
```java
static double zOfGap(int signupsA, int signupsB, int visits) {
    double rateA = (double) signupsA / visits;
    double rateB = (double) signupsB / visits;
    double varA = rateA * (1 - rateA) / visits;          // the squared miss of rate A
    double varB = rateB * (1 - rateB) / visits;
    double miss = Math.sqrt(varA + varB);       // spreads combine through squares
    if (miss == 0) {
        return 0;                               // nobody signed up in either version
    }
    return (rateB - rateA) / miss;              // the gap, counted in spreads: z
}
```
```python
def z_of_gap(signups_a, signups_b, visits):
    rate_a = signups_a / visits
    rate_b = signups_b / visits
    var_a = rate_a * (1 - rate_a) / visits      # the squared miss of rate A
    var_b = rate_b * (1 - rate_b) / visits
    miss = (var_a + var_b) ** 0.5               # spreads combine through squares
    if miss == 0:
        return 0                                # nobody signed up in either version
    return (rate_b - rate_a) / miss             # the gap, counted in spreads: z
```
