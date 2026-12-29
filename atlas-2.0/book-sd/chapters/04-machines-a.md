<!-- V8 · 2026-12-29 12:41 CST -->
@@part machines "How machines that only talk behave" green

Eight laws about what changes when the parts of a system are separate machines that can only send each other messages. Any machine can break. A message can be lost, or late. Nobody holds the true time. All eight laws are in this sample (failure is normal, silence is ambiguous, there is no shared clock, same order gives the same state, quorums overlap, a partition forces a choice, retries need idempotency, hashing spreads keys while hot keys do not). Each law is checked by a program that simulates the machines and the lost messages, or the keys and the requests that a hash sends to them.

@@axiom 9 normal "Failure is normal at scale" D01 "A part that fails once in many years fails every day when you own enough of them: failures a day are the number of parts times the rate of each."

::: guess title="A day in the data centre"
A data centre runs 100,000 disks. Each disk fails on average once in 50 years, which is 2% of the disks in a year, a rate that is typical in the field.

(a) On an average day, how many disks fail? <span class="blank">&nbsp;</span><br>
(b) On what share of days does at least one disk fail? <span class="blank">&nbsp;</span>
:::

**What it is.** A **failure rate** says how often one unit fails. Here it is 2% a year, which is 0.02 ÷ 365 = 0.0000548 a day for one disk. That looks like nothing. But a fleet of N units fails N times as often as one unit, so the average number of failures a day is N times the rate of one, and the average wait between two failures is one divided by that.

In symbols: failures a day = N × r, and the average gap between failures = 1 ÷ (N × r) days. For N = 100,000 and r = 0.02 ÷ 365: 100,000 × 0.0000548 = 5.48 a day, which is one failure every 24 ÷ 5.48 = 4.4 hours.

"Once in fifty years" is a sentence about one disk. Owning 100,000 of them turns it into a chore that comes round every four hours. Failures of separate units are independent and random, so they arrive the way Law 3's random waits do, and the chance that a whole day passes without one follows from the average.

In symbols: if x = N × r failures a day are expected, the chance of none in a day is e<sup>−x</sup>. For x = 5.48 that is 0.004, so about 99.6% of days have at least one failure.

The first program follows fleets of three sizes for ten years, one random failure at a time, using the random waits of Law 3. It counts the failures on each day and prints what it found next to the formulas.

```java ex=fleet1
//@borrow generator

public static void main(String[] args) {
    int days = 3650;                                // ten years
    double rate = 0.02 / 365;                       // one disk: 2% a year, over days
    int[] fleet = {1000, 10000, 100000};
    System.out.println("disks    a day  formula  days with a failure %"
                       + "  formula  most in a day");
    for (int disks : fleet) {
        double perDay = disks * rate;               // failures a day, on average
        int[] count = new int[days];                // failures on each day
        double time = nextGap(1 / perDay);          // when the first failure comes
        while (time < days) {
            count[(int) time]++;
            time += nextGap(1 / perDay);            // a random wait to the next one
        }
        int total = 0;
        int busy = 0;
        int most = 0;
        for (int d = 0; d < days; d++) {
            total += count[d];
            if (count[d] > 0) {
                busy++;
            }
            most = Math.max(most, count[d]);
        }
        System.out.printf("%6d%9.3f%9.3f%24.1f%9.1f%15d%n", disks,
                          (double) total / days, perDay, 100.0 * busy / days,
                          100 * (1 - Math.exp(-perDay)), most);
    }
}
```
```python ex=fleet1
import math

#@borrow generator

days = 3650                                         # ten years
rate = 0.02 / 365                                   # one disk: 2% a year, over days
print("disks    a day  formula  days with a failure %"
      "  formula  most in a day")
for disks in [1000, 10000, 100000]:
    per_day = disks * rate                          # failures a day, on average
    count = [0] * days                              # failures on each day
    time = next_gap(1 / per_day)                    # when the first failure comes
    while time < days:
        count[int(time)] += 1
        time += next_gap(1 / per_day)               # a random wait to the next one
    busy = sum(1 for c in count if c > 0)
    print(f"{disks:6d}{sum(count) / days:9.3f}{per_day:9.3f}"
          f"{100 * busy / days:24.1f}{100 * (1 - math.exp(-per_day)):9.1f}"
          f"{max(count):15d}")
```

The answer to the guess is in the bottom row: **5.5 failures a day, and 99.6% of days have at least one.** The run counted 5.45 a day and 99.5% of the days, and on its worst day 15 disks failed. A quiet day in this data centre is a rarity: about 1 day in 240. Now read up the table. A fleet of 10,000 disks sees a failure about every other day (0.54 a day in the run, 0.55 by the formula, with 42% of days having one). A fleet of 1,000 sees one about every 18 days. **The failure rate of one disk did not change from row to row. Only the number of disks did.**

How good is the 2% a year? The sticker on a disk does not say 2%. It gives a **mean time to failure** (MTTF) in hours, and the rate follows from it: a year has 365 × 24 = 8,760 hours, so a disk with an MTTF of M hours loses about 8,760 ÷ M of its kind each year.

In symbols: yearly rate ≈ 8,760 ÷ MTTF. For M = 1,000,000 hours: 8,760 ÷ 1,000,000 = 0.876%.

The second program turns both ways: from datasheet hours to a yearly rate, and from the yearly rates seen in the field back to hours, with what each means for a fleet of 100,000 disks.

```java ex=fleet2
double hoursInYear = 365 * 24;                      // 8,760 hours
System.out.println("source             a year %   MTTF hours"
                   + "   failures a day, 100000 disks");
double[] sheet = {1500000, 1000000};                // MTTF on a datasheet, in hours
for (double hours : sheet) {
    double yearly = hoursInYear / hours;            // the share lost in a year
    System.out.printf("%-16s%10.2f%13.0f%18.2f%n", "datasheet", 100 * yearly,
                      hours, 100000 * yearly / 365);
}
double[] field = {1, 2, 4, 13};                     // yearly rates seen in the field, %
for (double pct : field) {
    double yearly = pct / 100;
    System.out.printf("%-16s%10.2f%13.0f%18.2f%n", "field", pct,
                      hoursInYear / yearly, 100000 * yearly / 365);
}
```
```python ex=fleet2
hours_in_year = 365 * 24                            # 8,760 hours
print("source             a year %   MTTF hours"
      "   failures a day, 100000 disks")
for hours in [1500000, 1000000]:                    # MTTF on a datasheet, in hours
    yearly = hours_in_year / hours                  # the share lost in a year
    print(f"{'datasheet':<16}{100 * yearly:10.2f}{hours:13.0f}"
          f"{100000 * yearly / 365:18.2f}")
for pct in [1, 2, 4, 13]:                           # yearly rates seen in the field, %
    yearly = pct / 100
    print(f"{'field':<16}{pct:10.2f}{hours_in_year / yearly:13.0f}"
          f"{100000 * yearly / 365:18.2f}")
```

Read the two datasheet rows. A disk with an MTTF of 1,500,000 hours promises 0.58% a year, and one of 1,000,000 hours promises 0.88%. For 100,000 disks that is 1.6 or 2.4 failures a day. Now the field rows. At 1% a year the fleet loses 2.7 a day, at 2% 5.5 a day, at 4% 11 a day, and at 13% almost 36 a day, a failure every 40 minutes. The last row would mean an "MTTF" of 67,385 hours, under eight years, on a disk whose sticker says more than a hundred years. **Against the 0.88% on the sticker, a field rate of 2% means 2.3 times as many failures, 4% means 4.6 times, and 13% means nearly 15 times.**

::: story label=documented src=schroeder07
**The sticker and the field.** In 2007 Bianca Schroeder and Garth Gibson of Carnegie Mellon University published what disks really did in large installations: replacement records for about 100,000 disks, from high-performance computing sites and internet services. The makers' datasheets gave a mean time to failure of 1,000,000 to 1,500,000 hours, which means at most 0.88% of disks lost in a year. In the field the yearly replacement rate usually passed 1%, rates of 2% to 4% were common, and some systems saw as much as 13%. The first two rows of the second program are therefore a hope, and the four rows below them are the data. Whatever the sticker says, measure your own fleet.
:::

::: fact src=netflix-simian
**What one company did about it.** In July 2011 the Netflix technology blog described a tool, Chaos Monkey, that switches off production instances at random. It ran in the middle of a working day, closely watched, with engineers standing by, so that weak spots showed up while people were there to fix them. The stated aim was automatic recovery, so that a machine dying at three in the morning on a Sunday would go unnoticed. A fact like this is about one company in one year. The law behind it holds everywhere: if failure is certain, the only choice is when to find out how the system copes.
:::

::: breaks
**When the law stops applying.** (1) *Independent failures at a steady rate* is the assumption of the program. Real rates change with the age of the part and with the batch it came from, and real failures come in clumps (a bad batch, a hot row of racks, a power event), so the worst days are worse than the "most in a day" column shows. Law 6 called such clumps a shared cause. (2) *What counts as a failure?* A replaced disk, a disk that lost data and a disk that answered slowly are three different things, and the 2% above is only one of them. (3) *The unit matters.* The same arithmetic applies to servers, to network links, to whole zones and to software releases: anything you own many of, fails somewhere every day.
:::

::: try
**Make the fleet bigger.** Change the sizes in the first program to 100,000 and 1,000,000 disks. For a million disks the formula gives about 55 failures a day, one every 26 minutes. A system that treats a failure as an emergency is in an emergency all the time.
:::

::: later
**Where this comes back.** Law 10 asks how one machine finds out that another has failed. Part 3 designs for the loss of one copy, one zone and one Region, and sizes the spare capacity with Law 6. Part 4 (planned) has a design that keeps working while a machine fails every few minutes.
:::

::: keep
**Keep:** failures a day = units × the rate of one unit a day. At 2% a year, 100,000 disks fail 5.5 times a day, one every 4.4 hours, and almost no day is quiet. The chance of a quiet day is e<sup>−x</sup> for x failures expected. A datasheet MTTF is a hope; field rates of 1% to 4% a year are normal, and some systems see more. **Derive:** yearly rate ≈ 8,760 ÷ MTTF in hours; the gap between failures; the chance of a quiet day. **Watch:** failures that come in clumps, rates that change with age, and what you count as a failure.
:::

```python ex=fleet-check hidden
import math

#@borrow generator

ok = True
rate = 0.02 / 365
ok = ok and round(rate, 7) == 0.0000548
ok = ok and round(100000 * rate, 2) == 5.48 and round(24 / (100000 * rate), 1) == 4.4
ok = ok and round(100 * (1 - math.exp(-100000 * rate)), 1) == 99.6
ok = ok and round(math.exp(-100000 * rate), 3) == 0.004
ok = ok and round(100 * (1 - math.exp(-10000 * rate)), 1) == 42.2
ok = ok and round(100 * (1 - math.exp(-1000 * rate)), 1) == 5.3
# the chance of a quiet day by another route: split the day into a million parts
parts = 1000000
x = 100000 * rate
ok = ok and abs((1 - x / parts) ** parts - math.exp(-x)) < 1e-6
# a million disks
ok = ok and round(1000000 * rate) == 55 and round(24 * 60 / (1000000 * rate)) == 26
# datasheet hours to a yearly rate, and the field rates back to hours
ok = ok and 365 * 24 == 8760 and round(100 * 8760 / 1000000, 2) == 0.88
ok = ok and round(100 * 8760 / 1500000, 2) == 0.58
ok = ok and [round(8760 / (p / 100)) for p in (1, 2, 4, 13)] == [876000, 438000, 219000, 67385]
ok = ok and [round(100000 * p / 100 / 365, 2) for p in (1, 2, 4, 13)] == [2.74, 5.48, 10.96, 35.62]
ok = ok and round(100000 * 8760 / 1500000 / 100 / 365 * 100, 2) == 1.60
# a short run of the simulation: one year of a 100,000-disk fleet
days = 365
count = [0] * days
t = next_gap(1 / x)
while t < days:
    count[int(t)] += 1
    t += next_gap(1 / x)
ok = ok and abs(sum(count) / days - x) < 0.5
ok = ok and sum(1 for c in count if c > 0) >= 355
print("OK" if ok else "WRONG")
```

::: answer
**(a) About 5.5. (b) About 99.6 percent of days.** 2% of 100,000 disks is 2,000 disks a year, and 2,000 ÷ 365 = 5.5 a day. With 5.5 failures expected in a day, a day without any is a rarity. The bottom row of the first table prints 5.479 a day by the formula and 5.453 in the run, 99.6 and 99.5 percent of days with at least one failure, and 15 failures on the worst day. At this size a failure is a chore, not an event.

In symbols: failures a day = N × r = 100,000 × 0.02 ÷ 365 = 5.48, and the chance of a day with none is e<sup>−5.48</sup> = 0.004.
:::

@@axiom 10 silence "Silence is ambiguous" D02 "When no answer comes, a sender cannot tell a lost request, a dead machine, a lost reply and a late reply apart."

::: guess title="How long to wait?"
A machine sends a heartbeat to a monitor once a second, and the monitor declares it dead when it has heard nothing for a while. The network is poor: each heartbeat is lost, on its own, 1 time in 10. The machine itself is perfectly healthy. How many heartbeats in a row must the monitor miss before it calls the machine dead? Choose the smallest number that gives at most one false alarm a day.

(a) 2<br>
(b) 5<br>
(c) 10<br>
(d) 30<br>
Write a, b, c or d: <span class="blank">&nbsp;</span>
:::

**What it is.** A machine that sends a message and hears nothing back has to decide what the silence means. It has at least four stories to choose from, and from where it sits they look the same. The request may have been lost on the way. The other machine may be down. The request may have arrived and been done, and the reply lost. Or the reply may be on its way and only late.

@@fig silence | Four ways to hear nothing back. In the first two the work was not done. In the last two it was done. The sender cannot tell which from the silence alone.

The reply is the only thing the sender gets. **A timeout is a guess, not a report.** If it is short, the sender gives up on work that was about to succeed. If it is long, the sender waits for the dead for a long time. Neither setting is right, and the program below shows the price of each.

The first program is a monitor watching a healthy machine. Every second the machine sends a heartbeat, and each heartbeat is lost with chance 1 in 10. The monitor calls the machine dead after m heartbeats in a row have gone missing. The program runs 30 days of heartbeats, 2,592,000 in all, and counts the false alarms for each m, which are the runs of at least m lost heartbeats.

```java ex=silence1
//@borrow generator

public static void main(String[] args) {
    int seconds = 30 * 24 * 3600;                   // 30 days, one heartbeat a second
    double lost = 0.1;                              // 1 heartbeat in 10 is lost
    int[] alarms = new int[9];                      // alarms[m]: m missed in a row
    int streak = 0;                                 // missed so far, in a row
    for (int s = 0; s < seconds; s++) {
        if (nextFraction() < lost) {
            streak++;
            if (streak <= 8) {
                alarms[streak]++;                   // a monitor that waits m calls now
            }
        } else {
            streak = 0;
        }
    }
    System.out.println("missed in a row   wait (s)   false alarms in 30 days"
                       + "   a day, run   a day, formula");
    for (int m = 1; m <= 8; m++) {
        double formula = 86400 * (1 - lost) * Math.pow(lost, m);
        System.out.printf("%15d%11d%26d%13.2f%16.2f%n", m, m, alarms[m],
                          alarms[m] / 30.0, formula);
    }
}
```
```python ex=silence1
import math

#@borrow generator

seconds = 30 * 24 * 3600                            # 30 days, one heartbeat a second
lost = 0.1                                          # 1 heartbeat in 10 is lost
alarms = [0] * 9                                    # alarms[m]: m missed in a row
streak = 0                                          # missed so far, in a row
for s in range(seconds):
    if next_fraction() < lost:
        streak += 1
        if streak <= 8:
            alarms[streak] += 1                     # a monitor that waits m calls now
    else:
        streak = 0
print("missed in a row   wait (s)   false alarms in 30 days"
      "   a day, run   a day, formula")
for m in range(1, 9):
    formula = 86400 * (1 - lost) * lost ** m
    print(f"{m:15d}{m:11d}{alarms[m]:26d}{alarms[m] / 30:13.2f}{formula:16.2f}")
```

Read down the "a day" columns. With a monitor that calls the machine dead after one missed heartbeat, a healthy machine is declared dead about 7,780 times a day. After two the run finds 781 a day, after three 78, after four 7.1, after five **0.87**. For six the formula expects about 2.3 alarms in the 30 days and the run saw none, and for seven and eight the formula expects less than one. The run and the formula agree to within the noise that a count of a few dozen events carries. The first row in which the run goes under one a day is the fifth.

The answer to the guess is **5**: wait for five missed heartbeats in a row, which is five seconds. Each extra heartbeat that the monitor waits for divides the false alarms by ten, because it must now be lost as well. This is Law 6 again. Five heartbeats in a window are five copies of the message "I am alive", side by side, and the monitor is wrong only when every copy is lost.

In symbols: false alarms a day ≈ heartbeats a day × (1 − p) × pᵐ, where p is the chance that one heartbeat is lost. For p = 0.1 and m = 5: 86,400 × 0.9 × 0.00001 = 0.78 a day.

Now the price. If the machine really dies, the monitor needs about m seconds of silence before it says so. During those seconds requests may still be sent to a dead machine, which is the "switching is not instant" of Law 6. Faster detection means more false alarms, and a false alarm is not free: it may start a failover that moves work, hurts the machine it wrongly accused, and creates its own trouble.

The second program asks a different question about silence: when a *request* gets no answer within a timeout, was the work done? In each of a million requests, 1 in 500 never gets there (it is lost, or the machine is down), and 1 reply in 1,000 is lost on the way back. Other replies take 10 ms on average, and 1 in 100 is held up for an extra second. For each timeout the program counts the requests that look failed, and how many of those had in fact been done.

```java ex=silence2
//@borrow generator

public static void main(String[] args) {
    int requests = 1000000;
    double[] timeout = {20, 50, 100, 500, 2000};    // in milliseconds
    int[] silent = new int[timeout.length];         // no answer in time
    int[] silentDone = new int[timeout.length];     // ... although the work was done
    for (int r = 0; r < requests; r++) {
        boolean done = nextFraction() >= 0.002;     // 1 request in 500 never gets there
        boolean replyLost = nextFraction() < 0.001; // 1 reply in 1000 is lost
        double answer = nextGap(10);                // a reply takes 10 ms on average
        if (nextFraction() < 0.01) {
            answer += 1000;                         // 1 in 100 is held up for a second
        }
        for (int i = 0; i < timeout.length; i++) {
            boolean heard = done && !replyLost && answer <= timeout[i];
            if (!heard) {
                silent[i]++;
                if (done) {
                    silentDone[i]++;
                }
            }
        }
    }
    System.out.println("timeout ms   looks failed %   work was done, in these %");
    for (int i = 0; i < timeout.length; i++) {
        System.out.printf("%10.0f%17.2f%27.1f%n", timeout[i],
                          100.0 * silent[i] / requests,
                          100.0 * silentDone[i] / silent[i]);
    }
}
```
```python ex=silence2
import math

#@borrow generator

requests = 1000000
timeout = [20, 50, 100, 500, 2000]                  # in milliseconds
silent = [0] * len(timeout)                         # no answer in time
silent_done = [0] * len(timeout)                    # ... although the work was done
for r in range(requests):
    done = next_fraction() >= 0.002                 # 1 request in 500 never gets there
    reply_lost = next_fraction() < 0.001            # 1 reply in 1000 is lost
    answer = next_gap(10)                           # a reply takes 10 ms on average
    if next_fraction() < 0.01:
        answer += 1000                              # 1 in 100 is held up for a second
    for i in range(len(timeout)):
        heard = done and not reply_lost and answer <= timeout[i]
        if not heard:
            silent[i] += 1
            if done:
                silent_done[i] += 1
print("timeout ms   looks failed %   work was done, in these %")
for i in range(len(timeout)):
    print(f"{timeout[i]:10.0f}{100 * silent[i] / requests:17.2f}"
          f"{100 * silent_done[i] / silent[i]:27.1f}")
```

Read the last column first. **With a timeout of 20 ms, 14.7% of the requests look failed, and in 98.6% of those the work was done.** Replies take 10 ms on average, but a random wait has a tail: 13.5 of every 100 ordinary replies take longer than 20 ms, and the sender calls all of those failed. At 50 ms the share that look failed falls to 1.96%, and 89.8% of those had been done. At 100 ms it is 1.30%, with 84.6% done. The next step shows something that a rule of thumb would miss: **between 100 ms and 500 ms nothing changes**, since the slow replies are slow by a whole second, and a timeout anywhere in that gap catches almost exactly the same requests. Only a timeout beyond a second helps: at 2,000 ms only 0.30% look failed. Even then, one case of silence in three is a request whose work was done and whose reply was lost.

**No timeout turns silence into knowledge.** A short timeout calls many requests failed, and nearly all of them were done. A long one calls few failed, and still a third of them were done. What a sender should do after silence depends on whether doing the work twice is harmful, which a later law takes up (Law 15: retries need idempotency).

::: story label=documented src=flp85
**A proof that waiting cannot be perfect.** In 1985 Michael Fischer, Nancy Lynch and Michael Paterson proved a result that is known by their initials, FLP. Take machines that must agree on one value by sending messages, in a world where a message may take any time at all to arrive and no machine has a clock it can trust. They showed that no procedure can be sure of reaching agreement if even one machine may die without warning, because the others can never tell a dead machine from a slow one. The proof does not say that agreement is impossible in practice. It says that no procedure can finish in every case if nothing at all is assumed about timing. Real systems assume that messages usually arrive within some time, which is exactly what a timeout is, and accept that sometimes they will wait for a long while or guess wrong.
:::

::: breaks
**When the law stops applying.** (1) *Losses come in clumps.* The program loses heartbeats independently. A real bad switch or a congested link loses many in a row, and the false alarms come in bursts at much higher rates than pᵐ says. (2) *The monitor can fail too.* The question "is it dead?" is asked by a machine that may be dead, or cut off. (3) *Dead and unreachable are different.* A machine can be alive and reachable from a second monitor but not from the first, and then two monitors give two answers. (4) *Silence is not the only evidence.* A reply that arrives with an error message or a connection that is refused outright tells more than a timeout does, and good systems use every clue they get.
:::

::: try
**Better links, fewer heartbeats.** In the first program set `lost` to 0.01. How many missed heartbeats now keep the false alarms under one a day? Work it out from the formula first: 86,400 × 0.99 × 0.01ᵐ, which is below 1 from m = 3. Then try sending a heartbeat every two seconds with the same loss chance and ask what happens to the speed of detection.
:::

::: later
**Where this comes back.** Law 12 needs machines to agree on an order even though some of them are silent. Law 15 shows what a retry does when the first attempt had worked. Part 3 has a rung called "Survive partial failure" that depends on the timeouts of this law, and a rung called "Agree on one history" that depends on its proof.
:::

::: keep
**Keep:** silence has at least four causes: the request was lost, the machine is down, the reply was lost, the reply is late. In the last two the work was done. A timeout is a guess: longer means fewer false alarms and a slower reaction. Waiting for m heartbeats in a row cuts false alarms by a factor pᵐ, as copies do in Law 6. **Derive:** false alarms a day ≈ heartbeats a day × (1 − p) × pᵐ; the share of silent requests whose work was done. **Watch:** losses that come in clumps, a monitor that may itself fail, and machines that are alive for some observers and dead for others.
:::

```python ex=silence-check hidden
import math

#@borrow generator

ok = True
# false alarms a day for runs of m lost heartbeats: 86,400 x (1 - p) x p^m
fa = [86400 * 0.9 * 0.1 ** m for m in range(1, 9)]
ok = ok and [round(x, 2) for x in fa[:6]] == [7776.0, 777.6, 77.76, 7.78, 0.78, 0.08]
ok = ok and fa[3] > 1 > fa[4]
fb = [86400 * 0.99 * 0.01 ** m for m in range(1, 5)]
ok = ok and fb[1] > 1 > fb[2]
ok = ok and round(fb[1], 2) == 8.55 and round(fb[2], 2) == 0.09
# the same count by exact arithmetic: a run of m lost starts at a heartbeat that follows a received one
ok = ok and abs(86400 * 0.9 * 0.1 ** 5 - 0.7776) < 1e-12
# the timeouts: the chance a reply is later than t, and the share of silent requests that were done
def later(t):
    return 0.99 * math.exp(-t / 10) + 0.01 * math.exp(-max(0, t - 1000) / 10)
def silent(t):
    return 0.002 + 0.998 * (0.001 + 0.999 * later(t))
def done_in_silent(t):
    return (silent(t) - 0.002) / silent(t)
ok = ok and round(100 * silent(20), 1) == 14.7 and round(100 * done_in_silent(20), 1) == 98.6
ok = ok and round(100 * silent(2000), 2) == 0.30 and round(100 * done_in_silent(2000), 1) == 33.3
ok = ok and round(100 * silent(500), 2) == 1.30 and round(100 * done_in_silent(500), 1) == 84.6
ok = ok and round(100 * silent(50), 2) == 1.96 and round(100 * done_in_silent(50), 1) == 89.8
# a short run of the heartbeat simulation: 5 days, runs of at least 3 lost heartbeats
streak = 0
three = 0
for s in range(5 * 86400):
    if next_fraction() < 0.1:
        streak += 1
        if streak == 3:
            three += 1
    else:
        streak = 0
ok = ok and abs(three / 5 - fa[2]) < 0.15 * fa[2]
print("OK" if ok else "WRONG")
```

::: answer
**(b), 5.** Each extra heartbeat that the monitor waits for divides the false alarms by ten, because it must now be lost as well. The formula column of the first output prints 777.60 false alarms a day for two misses in a row, 77.76 for three, 7.78 for four and 0.78 for five, which is less than one a day. For six it prints 0.08. Every extra second of waiting is also a second more before a real death is noticed, so you stop at the first number that is low enough.

In symbols: false alarms a day ≈ 86,400 × (1 − p) × p<sup>m</sup>. For p = 0.1 and m = 5: 86,400 × 0.9 × 0.00001 = 0.78 a day.
:::
