<!-- V1 · 2026-12-27 16:23 CST -->
@@snippet generator home=ax:little
```java
static long state = 12345;                      // the generator's one box of memory

static double nextFraction() {                  // from 0 up to (not including) 1
    state = (state * 25214903917L + 11) & 281474976710655L;   // keep the low 48 bits
    return (state >> 16) / 4294967296.0;        // the top 32 bits, as a fraction
}

static double nextGap(double mean) {            // a random wait with this average
    return -mean * Math.log(1 - nextFraction());
}
```
```python
state = 12345                                   # the generator's one box of memory


def next_fraction():                            # from 0 up to (not including) 1
    global state
    state = (state * 25214903917 + 11) % (1 << 48)    # keep the low 48 bits
    return (state >> 16) / 4294967296           # the top 32 bits, as a fraction


def next_gap(mean):                             # a random wait with this average
    return -mean * math.log(1 - next_fraction())
```
