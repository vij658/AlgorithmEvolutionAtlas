---
stop: student-attendance-record
title: Student attendance record
class: StudentAttendanceRecord
builds_on: fibonacci-with-memo
ideas: I-A0508
borrows:
status: draft
date: 2026-12-16
---

## The scene

A school keeps each student's attendance for the year as a string of days, one letter a day: P for present, L for late and A for absent. A record earns the attendance prize if it has fewer than 2 absences in all and never 3 lates in a row. The head of the school, planning a long study of attendance over a term of 100,000 school days, asks how many different records would earn the prize, the count taken modulo 1,000,000,007 because it is enormous.


## In hand

From stop 76 (Fibonacci with memo) the count for one length built from the counts for shorter lengths, each worked out once and carried forward rather than worked out again.


## First try

Write out every record, one letter a day, and check each one for the two rules: count the absences and the run of lates at the end as you read it.


## The wall

A fortnight of 14 days already has 4,782,969 records to write out and check, of which 54,736 earn the prize. Each extra day triples the records, so a term of 100,000 days is far beyond any listing.


## The turn

Whether tomorrow's letter is allowed depends on just two facts about the record so far: its absences, 0 or 1, and how many lates it ends with, 0, 1 or 2. So carry six counts, one for each pair, and move them forward a day at a time: present sends a count to no lates at the end, late adds one to the run, absent adds one absence. The term takes 599,991 moves.


## The tool

```java
public class StudentAttendanceRecord {
    public static long work;                             // records checked or boxes filled
    static final long MOD = 1_000_000_007L;

    // Does a record of P, L and A earn the prize: fewer than 2 A, and never 3 L in a row?
    public static boolean earnsPrize(char[] r) {
        int absent = 0, lateRun = 0;
        for (char c : r) {
            if (c == 'A') absent++;
            lateRun = c == 'L' ? lateRun + 1 : 0;
            if (absent >= 2 || lateRun >= 3) return false;
        }
        return true;
    }

    // The first try: write out every record of n days, one letter a day, and check each.
    public static long countByListing(int n) {
        char[] r = new char[n];
        return list(r, 0);
    }

    static long list(char[] r, int day) {
        if (day == r.length) { work++; return earnsPrize(r) ? 1 : 0; }
        long total = 0;
        for (char c : new char[]{'P', 'L', 'A'}) { r[day] = c; total += list(r, day + 1); }
        return total;
    }

    // The turn: what tomorrow may hold depends only on two things about the record so far, how many absences
    // it has (0 or 1) and how many lates it ends with (0, 1 or 2). So carry six counts, one for each pair, and
    // move them forward a day at a time, as the Fibonacci numbers were carried forward from the two before.
    public static int checkRecord(int n) {
        long[][] ways = new long[2][3];                 // [absences][lates at the end]
        ways[0][0] = 1;
        for (int day = 0; day < n; day++) {
            long[][] next = new long[2][3];
            for (int a = 0; a < 2; a++)
                for (int l = 0; l < 3; l++) {
                    long w = ways[a][l];
                    if (w == 0) continue;
                    work++;
                    next[a][0] = (next[a][0] + w) % MOD;                          // present
                    if (l < 2) next[a][l + 1] = (next[a][l + 1] + w) % MOD;       // late
                    if (a < 1) next[a + 1][0] = (next[a + 1][0] + w) % MOD;       // absent
                }
            ways = next;
        }
        long total = 0;
        for (long[] row : ways) for (long w : row) total += w;
        return (int) (total % MOD);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 552: n 2 gives 8, n 1 gives 3, n 10101 gives 183236316.
        assert checkRecord(2) == 8 && checkRecord(1) == 3 && checkRecord(10_101) == 183_236_316;
        for (int n = 1; n <= 10; n++) assert checkRecord(n) == countByListing(n);
        work = 0; long listed = countByListing(14); long listWork = work;
        work = 0; int tabled = checkRecord(14); long tableWork = work;
        assert listed == tabled;
        work = 0; int term = checkRecord(100_000); long termWork = work;
        assert listed == 54_736 && listWork == 4_782_969 && tableWork == 75;
        assert term == 749_184_020 && termWork == 599_991;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The two rules on one record | new | `StudentAttendanceRecord.earnsPrize` |
| First try: every record written out | new | `StudentAttendanceRecord.countByListing` |
| Six counts carried day by day | new | `StudentAttendanceRecord.checkRecord` |


## What it costs

Six counts and at most three moves each per day, so time in step with the number of days, and space for twelve counts, today's and tomorrow's.


## Where it came from

Counting strings that avoid patterns by carrying a small state from position to position is the standard finite-state counting method [label: folklore].


## Unlocked

- LC 552 Student Attendance Record II · anchor


## The hook

A park has 100,000 trees scattered over a field, and the council wants the shortest fence around all of them, with a tree at each corner. Checking every pair of trees to see whether all the others lie on one side means billions of checks. Can sorting the trees first turn it into one sweep with a stack?
