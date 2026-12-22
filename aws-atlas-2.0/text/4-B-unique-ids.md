<!-- V1 · 2026-12-21 20:05 CST -->
# B-unique-ids · Unique ids without a coordinator

Layer 4 · level 1 · lenses: perf · keep or derive: KEEP

## The pressure

A URL shortener needs a fresh id for every new link. One counter on one machine hands them out in order, but every create in every split must now ask that machine, which is serial work: it caps the whole system at whatever that one machine can do, and when it is down nobody can create anything.

## The block

**Picture.** An id built in three parts, like a date stamp, a machine number and a ticket number: milliseconds since a start date, then the machine's own number, then a counter that resets every millisecond.

**Rule.**
- id = time bits | machine bits | sequence bits
- 41 bits of milliseconds last about 69.7 years
- or a long random id: with n ids of b random bits, the chance of any repeat is about n² ÷ 2^(b+1)

**Cost.** Machine numbers must be handed out once and never reused while ids are being made. Ids are only roughly ordered by time, because clocks differ.

**Breaks when.** A clock jumps back: the machine can issue a time it already used and repeat ids unless it waits. Random ids break by size: one billion ids of 64 random bits give about a 2.7 percent chance of a repeat, while 128 bits make it negligible.

**Unlocks.** Problem LC-0535; design DS-001.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Two machines can never make the same id if the machine number is part of the id. Time inside an id is local time, so it orders events only roughly.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. A well-known social network is often credited with the time-machine-sequence layout, but we have read no source, so we claim no origin.

## On AWS

Pointers only: the block row names no service.

## In numbers

proposed: bits=41; 2**41/1000/86400/365.25 = 69.7 years of millisecond time stamps.

## Referee

none: cited until the R1 branch is folded. Its class D03Clocks shows that local clocks can order two events wrongly, which is why these ids are only roughly in time order.
