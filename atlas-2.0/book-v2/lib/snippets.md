<!-- V7 · 2026-12-26 20:11 CST -->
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
