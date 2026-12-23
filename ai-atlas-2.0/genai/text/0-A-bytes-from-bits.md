<!-- V1 · 2026-12-23 14:37 CST -->
# A-bytes-from-bits · Bytes are count times width

Axiom · family accounting · keep or derive: KEEP

## The statement

n numbers stored at b bits each, packed with no gaps, take

```
bytes = n · b / 8        (rounded up to a whole byte)
```

n is how many numbers, b the width of one in bits, and a byte is 8 bits. So halving the width halves the bytes to keep and the bytes to move.

## Why it needs nothing earlier

It only counts. n numbers of b bits are n · b bits laid end to end, and bytes are those bits in groups of eight. Nothing about what the numbers mean is used.

## The proof or the check

One number takes b bits, and no two share a bit, so n take n · b bits. Divide by 8. A last, partly filled byte still costs a whole byte: 3 numbers of 4 bits are 12 bits, which need 2 bytes.

1000 numbers take 4000 bytes at 32 bits, 2000 at 16 and 500 at 4.

It holds for the packed values only. Padding, headers or a table of scale factors are extra bytes to add on top. The check fails if a real packed array ever needs a different size.

## Story

[label: unknown] Who first wrote this count down is not known here. Remember it as the first sum to do before asking whether something fits.

## The code

```java
package atlas;

public class BytesFromBits {
    /** Whole bytes taken by n numbers packed at b bits each: n*b/8, rounded up. */
    public static long bytesFromBits(long n, int b) {
        if (n < 0 || b <= 0) throw new IllegalArgumentException("need n >= 0 and b > 0");
        return Math.addExact(Math.multiplyExact(n, (long) b), 7) / 8;
    }
}
```

## Referee

`AxBytesFromBits`: packs n values into a byte array for widths 1 to 32, counts the bytes touched and reads every value back. A variant that gives each value whole bytes is told apart.
