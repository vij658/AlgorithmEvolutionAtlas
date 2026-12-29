<!-- V5 · 2026-12-29 12:41 CST -->
@@color green

@@axiom 11 clocks "There is no shared clock" D03 "Each machine can read only its own clock, so a time stamp from one machine says little about the order of events on another."

::: guess title="Stamp minus stamp"
Machine A's clock runs 5 milliseconds ahead of machine B's. A puts its own time on a message at the moment it sends it. The message takes 2 milliseconds to arrive, and B puts its own time on it when it arrives.

(a) True or false: the arrival stamp is always later than the send stamp. <span class="blank">&nbsp;</span><br>
(b) What is B's stamp minus A's stamp, in milliseconds? It may be negative. <span class="blank">&nbsp;</span>
:::

**What it is.** Every machine has a clock of its own: a counter driven by a crystal that ticks a little too fast or a little too slow, and that was set from somewhere, at some moment. No wire makes all the clocks tick together. A reading can be carried from one machine to another only by a message, and a message takes time (Law 2) by an amount that is not known exactly. Let D be how far A's clock is ahead of B's. If A stamps a message with its own time and the message travels for d, then B reads that time plus d minus D when it arrives.

In symbols: arrival stamp − send stamp = d − D. For D = 5 ms and d = 2 ms: 2 − 5 = −3 ms. The message seems to arrive 3 ms before it was sent.

@@fig skew | Machine A's clock is 5 ms ahead. It stamps a message 10.005 when it sends it. The message travels for 2 ms, and B's clock reads 10.002 on arrival: three milliseconds before the stamp on the send.

The first program sends a million messages. Each takes at least 1 ms, plus a random wait of 1 ms on average (as in Law 3), so 2 ms on average. For several values of D it counts the messages whose arrival stamp is earlier than their send stamp.

```java ex=clocks1
//@borrow generator

public static void main(String[] args) {
    int messages = 1000000;
    double[] ahead = {0, 1, 2, 5, 10};              // how far A's clock is ahead, ms
    int[] early = new int[ahead.length];            // arrival stamp before send stamp
    double[] sum = new double[ahead.length];        // for the average stamped delay
    for (int m = 0; m < messages; m++) {
        double delay = 1 + nextGap(1);              // at least 1 ms, 2 ms on average
        for (int i = 0; i < ahead.length; i++) {
            double stamped = delay - ahead[i];      // B's stamp minus A's stamp
            sum[i] += stamped;
            if (stamped < 0) {
                early[i]++;
            }
        }
    }
    System.out.println("A ahead (ms)   arrives before it is sent %"
                       + "   formula %   average stamped delay (ms)");
    for (int i = 0; i < ahead.length; i++) {
        double formula = ahead[i] <= 1 ? 0 : 100 * (1 - Math.exp(1 - ahead[i]));
        System.out.printf("%12.0f%29.2f%12.2f%28.2f%n", ahead[i],
                          100.0 * early[i] / messages, formula, sum[i] / messages);
    }
}
```
```python ex=clocks1
import math

#@borrow generator

messages = 1000000
ahead = [0, 1, 2, 5, 10]                            # how far A's clock is ahead, ms
early = [0] * len(ahead)                            # arrival stamp before send stamp
total = [0.0] * len(ahead)                          # for the average stamped delay
for m in range(messages):
    delay = 1 + next_gap(1)                         # at least 1 ms, 2 ms on average
    for i in range(len(ahead)):
        stamped = delay - ahead[i]                  # B's stamp minus A's stamp
        total[i] += stamped
        if stamped < 0:
            early[i] += 1
print("A ahead (ms)   arrives before it is sent %"
      "   formula %   average stamped delay (ms)")
for i in range(len(ahead)):
    formula = 0 if ahead[i] <= 1 else 100 * (1 - math.exp(1 - ahead[i]))
    print(f"{ahead[i]:12.0f}{100 * early[i] / messages:29.2f}{formula:12.2f}"
          f"{total[i] / messages:28.2f}")
```

Read the first two rows. With a gap of 0 or 1 ms nothing arrives early, because no message takes less than 1 ms. At a gap of 2 ms, **63.2% of the messages seem to arrive before they were sent**, and the formula, the chance that the delay is shorter than the gap, says 63.21%. At 5 ms the share is 98.2%, and at 10 ms it is 99.99%.

The last column answers the guess. With a gap of 5 ms the average stamped delay is **−3.00 ms**: a message that really takes 2 ms seems to arrive 3 ms before it was sent. With a gap of 10 ms the average message seems to arrive 8 ms before it left. Anything that measures a delay, or orders events, by comparing stamps from two machines gets nonsense as soon as the gap between the clocks is larger than the delay.

::: logic
**What one machine can know about another's clock.** One machine can measure a *round trip* on its own clock, with no second clock at all: it sends a request at its time t₁ and gets the reply at its time t₄. Suppose the other machine put its own reading r in the reply. The best guess for how far the other clock is ahead is r minus the middle of the round trip, and that guess is wrong by half the difference between the two legs. A leg cannot be shorter than zero, so the error is at most half the round trip.

In symbols: guess = r − (t₁ + t₄) ÷ 2, and the error, in either direction, is at most (t₄ − t₁) ÷ 2. For a round trip of 2 ms the guess is within 1 ms of the truth, whatever the two legs were, and the error is zero only if they took exactly the same time. This calculation takes no account of the time the other machine spends before it replies. That time simply counts as part of the round trip, so it widens the possible error and does not break the bound.
:::

::: fact src=nist-ntp
**What good practice reaches.** In 2015 Andrew Novick and Michael Lombardi of the US National Institute of Standards and Technology wrote that when a machine sets its clock over a wide-area network, the difference between the delays in the two directions typically limits the result to about a millisecond. That is the half-round-trip error of the box above, met in practice. Faster protocols and better hardware shrink it, and none makes it zero. The number belongs to its year. The reason does not.
:::

If time stamps cannot order events that happen on different machines, what can? Only cause and effect can. A message is sent before it is received, whatever the clocks say. Leslie Lamport turned that fact into a counter that needs no clock. Each machine keeps a number. It adds 1 for every event on that machine. A message carries the sender's number, and the receiver sets its own number to the larger of its own and the one that came, and then adds 1.

In symbols: for a send or a local event, C = C + 1. For the receipt of a message that carries c, C = max(C, c) + 1. Say that event a **happened before** event b, written a → b, if a comes earlier on the same machine, or a is the sending of a message and b its receipt, or there is a chain of such steps from a to b. Then if a → b, C(a) < C(b).

The second program replays seven events on three machines. The script lists them in the order in which they really happened, with the true time in milliseconds. B's clock is 5 ms behind true time, and C's is 2 ms ahead. For each event the program prints what the machine's own clock read and what its logical counter said.

```java ex=clocks2
public static void main(String[] args) {
    String[] script = {                             // true ms, machine, event, message
        "10 A send 1", "11 C local 0", "12 B recv 1", "13 B send 2",
        "15 C recv 2", "20 C send 3", "23 A recv 3"};
    int[] ahead = {0, -5, 2};                       // A, B, C: clock ahead of true time
    int[] counter = new int[3];                     // each machine's logical clock
    int[] sentOwn = new int[4];                     // by message: own-clock stamp ...
    int[] sentLogical = new int[4];                 // ... and logical stamp at the send
    int earlyOwn = 0;                               // arrivals stamped before the send,
    int earlyLogical = 0;                           // by own clocks and by logical ones
    System.out.println("true ms  machine  event     own clock  logical");
    for (String line : script) {
        String[] part = line.split(" ");
        int time = Integer.parseInt(part[0]);
        int machine = part[1].charAt(0) - 'A';      // A, B, C are 0, 1, 2
        int msg = Integer.parseInt(part[3]);
        int own = time + ahead[machine];            // what this machine's clock reads
        if (part[2].equals("recv")) {
            counter[machine] = Math.max(counter[machine], sentLogical[msg]) + 1;
            if (own < sentOwn[msg]) {
                earlyOwn++;                         // stamped before it was sent
            }
            if (counter[machine] <= sentLogical[msg]) {
                earlyLogical++;                     // (this never happens)
            }
        } else {
            counter[machine]++;                     // a send or a local event
        }
        if (part[2].equals("send")) {
            sentOwn[msg] = own;                     // the message carries these two
            sentLogical[msg] = counter[machine];
        }
        String event = part[2].equals("local") ? "local" : part[2] + " " + msg;
        System.out.printf("%7d  %-7s  %-8s%11d%9d%n", time, part[1], event, own,
                          counter[machine]);
    }
    System.out.println("messages stamped as arriving before they were sent: own clocks "
                       + earlyOwn + ", logical clocks " + earlyLogical);
}
```
```python ex=clocks2
script = ["10 A send 1", "11 C local 0", "12 B recv 1", "13 B send 2",
          "15 C recv 2", "20 C send 3", "23 A recv 3"]  # true ms, machine, event, msg
ahead = [0, -5, 2]                                  # A, B, C: clock ahead of true time
counter = [0, 0, 0]                                 # each machine's logical clock
sent_own = [0] * 4                                  # by message: own-clock stamp ...
sent_logical = [0] * 4                              # ... and logical stamp at the send
early_own = 0                                       # arrivals stamped before the send,
early_logical = 0                                   # by own clocks and by logical ones
print("true ms  machine  event     own clock  logical")
for line in script:
    time, name, kind, msg = line.split()
    time = int(time)
    msg = int(msg)
    machine = "ABC".index(name)                     # A, B, C are 0, 1, 2
    own = time + ahead[machine]                     # what this machine's clock reads
    if kind == "recv":
        counter[machine] = max(counter[machine], sent_logical[msg]) + 1
        if own < sent_own[msg]:
            early_own += 1                          # stamped before it was sent
        if counter[machine] <= sent_logical[msg]:
            early_logical += 1                      # (this never happens)
    else:
        counter[machine] += 1                       # a send or a local event
    if kind == "send":
        sent_own[msg] = own                         # the message carries these two
        sent_logical[msg] = counter[machine]
    event = "local" if kind == "local" else f"{kind} {msg}"
    print(f"{time:7d}  {name:<7}  {event:<8}{own:11d}{counter[machine]:9d}")
print("messages stamped as arriving before they were sent: own clocks",
      f"{early_own}, logical clocks {early_logical}")
```

Read the last two columns together. Message 1 leaves A at true time 10 ms, when A's clock reads 10, and arrives at B at true time 12 ms, when B's clock, which is 5 ms behind, reads **7**. By the clocks it arrived 3 ms before it was sent. The logical counters say 1 for the send and 2 for the receipt, which is right, and no clock was needed. By the clocks, messages 2 and 3 arrive after they are sent, but only by luck, and their delays are wrong. Message 2 really took 2 ms, and the clocks say 9 ms (8, then 17), because C is 7 ms ahead of B. Message 3 really took 3 ms, and the clocks make it look as if it took 1 ms (22, then 23), because C is 2 ms ahead of A. The last line counts the damage: by own clocks one message is stamped as arriving before it was sent, and by logical counters none.

Look also at the second row. C's own event at 11 ms has the logical stamp 1, and B's receipt at 12 ms has the stamp 2. No message connects the two events, so neither could have caused the other, and the counters put them in an order all the same. **The counters never contradict cause and effect. They say nothing about which of two unrelated events came first.**

::: story label=documented src=lamport78,lamport-account
**A paper that began with a complaint.** Leslie Lamport published the paper on clocks and ordering in 1978. By his own account it began when he read a note by Johnson and Thomas about time stamps for keeping duplicated databases consistent, and saw that their algorithm could produce behaviour that went against cause and effect. An action could be ordered before the action that caused it. The paper defines the happened-before relation and gives the counter rule of this law. It also shows how to turn the partial order into one total order by breaking ties between machines in a fixed way, and it then uses one order of commands, seen by every machine, to run a whole system. That last idea is the subject of Law 12.
:::

::: breaks
**When the law stops applying.** (1) *The logical order is not the real order.* If a happened before b, then C(a) < C(b). The reverse is false. Events with no chain of messages between them, like C's local event and B's receipt above, get stamps in an order that is arbitrary, and nothing in the stamps shows that it is. Do not read "stamp 1 came before stamp 2" as "it happened earlier". (2) *Clocks drift.* A clock that is off by one part in a million gains or loses 86.4 ms a day, so a clock set once is wrong by tomorrow. That figure is an example, not a measurement of any clock, and real clocks differ. (3) *Events closer than the clock error cannot be ordered by stamps.* If two events on two machines are 1 ms apart and the clocks are known to within 5 ms, either order is possible. (4) *Counters carry no meaning in seconds.* If a rule must say "within 30 seconds", it needs a clock, and with it an error bound that has to be paid for.
:::

::: try
**Change the offsets.** In the second program give A and C the offset 0 and B the offset −1. Message 1 now arrives in order by its own clocks, because a gap of 1 ms is less than the 2 ms that message took. Then make B's offset −3: it looks early again, because 3 ms is more than 2. The logical column does not move in any of these cases.
:::

::: later
**Where this comes back.** Law 12 uses numbered commands, which are logical time with a purpose, to keep copies equal. Part 3 has a rung called "Agree on one history" that leans on this law, and Part 4 (planned) has a design that stamps its events with counters in place of times.
:::

::: keep
**Keep:** with two clocks, the difference between a send stamp and an arrival stamp is d − D: the real delay minus the gap between the clocks, so it can be negative. A machine can measure a round trip alone, and then knows the other clock to within half of it. Cause and effect order events without clocks: add 1 per event, and on receipt take the larger of the two counters plus 1. **Derive:** the share of messages that look early, 1 − e<sup>−(D−1)</sup> for the delays of the first program; the stamps of any script. **Watch:** reading logical order as real order; drift; events closer in time than the clock error.
:::

```python ex=clocks-check hidden
import math

#@borrow generator

ok = True
# the guess
ok = ok and 2 - 5 == -3
# the share of messages that look early: delay = 1 + a random wait with mean 1
def early(d):
    return 0.0 if d <= 1 else 1 - math.exp(-(d - 1))
ok = ok and [round(100 * early(d), 2) for d in (0, 1, 2, 5, 10)] == [0.0, 0.0, 63.21, 98.17, 99.99]
ok = ok and round(100 * early(10), 4) == 99.9877
# the average stamped delay is 2 - D
ok = ok and [2 - d for d in (0, 1, 2, 5, 10)] == [2, 1, 0, -3, -8]
# one part in a million: 86.4 ms a day
ok = ok and round(86400 * 1e-6 * 1000, 1) == 86.4
# the round trip: the error of the guess is half the difference of the legs
for d1, d2, theta in [(1, 1, 7), (1, 5, -3), (4, 0, 2), (0.5, 0.5, 0)]:
    t1 = 100.0
    r = t1 + d1 + theta                  # the other clock when the request arrives
    t4 = t1 + d1 + d2
    guess = r - (t1 + t4) / 2
    ok = ok and abs((guess - theta) - (d1 - d2) / 2) < 1e-9
    ok = ok and abs(guess - theta) <= (t4 - t1) / 2 + 1e-9
# the script: logical stamps as the longest chain of events that leads to each event
events = [(10, "A", "send", 1), (11, "C", "local", 0), (12, "B", "recv", 1),
          (13, "B", "send", 2), (15, "C", "recv", 2), (20, "C", "send", 3),
          (23, "A", "recv", 3)]
longest = []
for i, (t, who, kind, msg) in enumerate(events):
    best = 0
    for j in range(i):
        tj, wj, kj, mj = events[j]
        same_machine = wj == who
        its_send = kind == "recv" and kj == "send" and mj == msg
        if same_machine or its_send:
            best = max(best, longest[j])
    longest.append(best + 1)
ok = ok and longest == [1, 1, 2, 3, 4, 5, 6]
ahead = {"A": 0, "B": -5, "C": 2}
own = [t + ahead[who] for (t, who, kind, msg) in events]
ok = ok and own == [10, 13, 7, 8, 17, 22, 23]
early_own = 0
for i, (t, who, kind, msg) in enumerate(events):
    if kind == "recv":
        s = [j for j in range(i) if events[j][2] == "send" and events[j][3] == msg][0]
        early_own += own[i] < own[s]
ok = ok and early_own == 1
# a long random run over three machines, with events put in true order
sends = []
t = 0.0
for m in range(3000):
    t += next_gap(0.5)
    a = int(next_fraction() * 3)
    b = (a + 1 + int(next_fraction() * 2)) % 3
    sends.append((t, t + 1 + next_gap(1), a, b))
log = []
for m, (ts, tr, a, b) in enumerate(sends):
    log.append((ts, 0, m))
    log.append((tr, 1, m))
log.sort()
counter = [0, 0, 0]
c_send = {}
c_recv = {}
for time, kind, m in log:
    ts, tr, a, b = sends[m]
    if kind == 0:
        counter[a] += 1
        c_send[m] = counter[a]
    else:
        counter[b] = max(counter[b], c_send[m]) + 1
        c_recv[m] = counter[b]
ok = ok and all(c_recv[m] > c_send[m] for m in range(3000))
# a send that was earlier in real time but has the larger logical stamp: order is not time
flips = sum(1 for m in range(2999) if c_send[m] > c_send[m + 1])
ok = ok and flips > 0
# own clocks with offsets 0, -5 and +2 ms: some arrivals look early
offset = [0, -5, 2]
looks_early = sum(1 for m, (ts, tr, a, b) in enumerate(sends)
                  if tr + offset[b] < ts + offset[a])
share = looks_early / 3000
exact = sum(early(offset[a] - offset[b]) for (ts, tr, a, b) in sends) / 3000
ok = ok and abs(share - exact) < 0.04 and share > 0.2
print("OK" if ok else "WRONG")
```

::: answer
**(a) False. (b) −3 ms.** B's clock reads 5 less than A's at any moment, and the trip adds 2, so the message looks as if it arrived 3 milliseconds before it was sent. In the first table, the row for a gap of 5 prints an average stamped delay of −3.00, and 98.16 percent of the messages carry an arrival stamp earlier than their send stamp (the trips there vary around 2 ms). The logical counters of the second program never do this: its last line prints 1 such message for the machines' own clocks and 0 for the logical clocks.

In symbols: arrival stamp − send stamp = d − D = 2 − 5 = −3 ms.
:::

@@axiom 12 order "Same order, same state" D04 "Copies that start equal and apply the same commands in the same order end equal. In a different order they need not."

::: guess title="Same commands, how many endings?"
Three copies of a bank balance each start at 100. All receive the same three commands: withdraw 80, withdraw 60, deposit 50. A withdrawal that would take the balance below zero is refused, and the balance stays as it was. The commands may reach a copy in any order. Over all the possible orders, how many different final balances can there be?

(a) 1<br>
(b) 3<br>
(c) 6<br>
Write a, b or c: <span class="blank">&nbsp;</span>
:::

**What it is.** A **replicated state machine** is a service kept on several machines, the copies. Each copy is a *deterministic* machine: from the same state and with the same command it always reaches the same next state. Then the whole story of a copy is fixed by two things, where it started and the list of commands it has applied, in order.

In symbols: state after n commands = f(…f(f(s₀, c₁), c₂)…, cₙ), where s₀ is the start and f applies one command. Copies with the same s₀ and the same list c₁ … cₙ end in the same state. Copies with the same commands in a different order end in the same state only if swapping the commands never changes the result.

@@fig replicas | Three copies start at 100 and hear the same three commands. When all of them apply the commands in one order, all end at 70. When each applies them in an order of its own, the copies can end at 70, at 10 and at 90.

Which commands can be swapped freely? The first program tries every order. It uses three kinds of command: **+50** adds 50, **−80** takes 80 off unless that would go below zero, and **=30** sets the balance to 30. A copy always starts at 100. Each row is a set of commands, and the program applies the commands of the set in every possible order and collects the end balances.

```java ex=order1
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

static int apply(int balance, String command) {
    int amount = Integer.parseInt(command.substring(1));
    char kind = command.charAt(0);
    if (kind == '+') {
        return balance + amount;                    // deposit
    }
    if (kind == '-') {
        return balance >= amount ? balance - amount : balance;   // refused if short
    }
    return amount;                                  // '=' sets the balance
}

static void explore(int balance, List<String> left, List<Integer> ends) {
    if (left.isEmpty()) {
        ends.add(balance);                          // one complete order is done
        return;
    }
    for (int i = 0; i < left.size(); i++) {
        List<String> rest = new ArrayList<>(left);
        String next = rest.remove(i);               // try each command as the next one
        explore(apply(balance, next), rest, ends);
    }
}

public static void main(String[] args) {
    String[][] sets = {
        {"+50", "+30", "+20"}, {"-80", "-60", "-30"}, {"-80", "-60", "+50"},
        {"=30", "=70", "=90"}, {"+40", "-70", "=50", "-30", "+20"}};
    System.out.println("commands (from 100)  orders  different ends  the ends");
    for (String[] set : sets) {
        List<Integer> ends = new ArrayList<>();
        explore(100, new ArrayList<>(List.of(set)), ends);
        System.out.printf("%-21s%6d%16d  %s%n", String.join(" ", set), ends.size(),
                          new TreeSet<>(ends).size(), new TreeSet<>(ends));
    }
}
```
```python ex=order1
def apply(balance, command):
    amount = int(command[1:])
    if command[0] == "+":
        return balance + amount                     # deposit
    if command[0] == "-":
        return balance - amount if balance >= amount else balance   # refused if short
    return amount                                   # "=" sets the balance


def explore(balance, left, ends):
    if not left:
        ends.append(balance)                        # one complete order is done
        return
    for i in range(len(left)):                      # try each command as the next one
        explore(apply(balance, left[i]), left[:i] + left[i + 1:], ends)


sets = [["+50", "+30", "+20"], ["-80", "-60", "-30"], ["-80", "-60", "+50"],
        ["=30", "=70", "=90"], ["+40", "-70", "=50", "-30", "+20"]]
print("commands (from 100)  orders  different ends  the ends")
for commands in sets:
    ends = []
    explore(100, commands, ends)
    print(f"{' '.join(commands):<21}{len(ends):6d}{len(set(ends)):16d}"
          f"  {sorted(set(ends))}")
```

The answer to the guess is **3**. The six orders of withdraw 80, withdraw 60 and deposit 50 end at 10, 70 or 90, so three copies that each heard the commands in an order of their own can hold three different balances, and every one of them has applied every command correctly. Read the rows from the top.

**Deposits** can be swapped freely: six orders and one end, 200. **Refusals** break that. Three withdrawals of 80, 60 and 30 from 100 end at 20 if the 80 goes first (nothing else fits after it) and at 10 if any other goes first (two of them fit). **Overwrites** give three ends from three commands, because the last one wins. And the five mixed commands at the bottom end in ten different balances over their 120 orders, which are 0, 10, 20, 40, 50, 60, 70, 80, 90 and 110. **Order matters exactly when two commands cannot be swapped.**

The number of orders grows fast. The count of ways to put n commands in a row is n × (n − 1) × … × 1, written n!, and it is 6 for three commands, 120 for five, and 3,628,800 for ten. Nobody can check all the orders of a busy service, and nobody needs to, if every copy is given **one** order.

The second program is a test. Each trial makes five random commands (a deposit, a withdrawal or a set, with an amount from 10 to 100) and numbers them 0 to 4, in the order that a leader chose. It then hands the commands to three copies, each starting at 100, in three different ways. First: all three get the leader's order. Second: each copy applies the commands in the order in which they happen to reach it, which is a separate random shuffle for each copy. Third: each copy gets the same arrival order as in the second way, but it keeps what it has heard in a log by number, applies a command only when every lower number has been applied, and holds a command back until then. The program runs 10,000 trials and counts the trials in which all three copies end with the same balance.

```java ex=order2
//@borrow generator

static int apply(int balance, int kind, int amount) {
    if (kind == 0) {
        return balance + amount;                    // deposit
    }
    if (kind == 1) {
        return balance >= amount ? balance - amount : balance;   // refused if short
    }
    return amount;                                  // set the balance
}

static int[] shuffled(int n) {                      // the numbers 0 to n-1, mixed up
    int[] order = new int[n];
    for (int i = 0; i < n; i++) {
        order[i] = i;
    }
    for (int i = n - 1; i > 0; i--) {
        int j = (int) (nextFraction() * (i + 1));   // a random place from 0 to i
        int swap = order[i];
        order[i] = order[j];
        order[j] = swap;
    }
    return order;
}

static int runInOrder(int[] order, int[] kind, int[] amount) {
    int balance = 100;
    for (int c : order) {
        balance = apply(balance, kind[c], amount[c]);   // apply in this order
    }
    return balance;
}

static int held = 0;                                // commands that had to wait

static int runNumbered(int[] arrival, int[] kind, int[] amount) {
    boolean[] here = new boolean[arrival.length];   // which numbers have arrived
    int balance = 100;
    int want = 0;                                   // the number to apply next
    for (int number : arrival) {
        here[number] = true;
        if (number != want) {
            held++;                                 // an earlier number is missing
        }
        while (want < here.length && here[want]) {  // apply as far as the log is whole
            balance = apply(balance, kind[want], amount[want]);
            want++;
        }
    }
    return balance;
}

public static void main(String[] args) {
    int trials = 10000;
    int n = 5;                                      // commands in each trial
    int[] agree = new int[3];                       // trials in which all copies agree
    for (int t = 0; t < trials; t++) {
        int[] kind = new int[n];
        int[] amount = new int[n];
        int[] leader = new int[n];                  // the order that the leader chose
        for (int c = 0; c < n; c++) {
            kind[c] = (int) (nextFraction() * 3);                // 0, 1 or 2
            amount[c] = 10 * (1 + (int) (nextFraction() * 10));  // 10, 20, ... 100
            leader[c] = c;
        }
        int[][] end = new int[3][3];                // end[way][copy]: the final balance
        for (int copy = 0; copy < 3; copy++) {
            int[] arrival = shuffled(n);            // the order this copy hears them in
            end[0][copy] = runInOrder(leader, kind, amount);
            end[1][copy] = runInOrder(arrival, kind, amount);
            end[2][copy] = runNumbered(arrival, kind, amount);
        }
        for (int way = 0; way < 3; way++) {
            if (end[way][0] == end[way][1] && end[way][1] == end[way][2]) {
                agree[way]++;
            }
        }
    }
    String[] label = {"the leader's order for everybody",
                      "each copy in its own arrival order",
                      "own arrival order, held back by number"};
    System.out.println("the three copies get the commands"
                       + "            all agree   trials");
    for (int way = 0; way < 3; way++) {
        System.out.printf("%-42s%11d%9d%n", label[way], agree[way], trials);
    }
    double harmonic = 0;
    for (int k = 1; k <= n; k++) {
        harmonic += 1.0 / k;                        // 1 + 1/2 + 1/3 + ... + 1/n
    }
    System.out.printf("commands held back: %.1f%%, formula %.1f%%%n",
                      100.0 * held / (trials * 3 * n), 100 * (1 - harmonic / n));
}
```
```python ex=order2
#@borrow generator


def apply(balance, kind, amount):
    if kind == 0:
        return balance + amount                     # deposit
    if kind == 1:
        return balance - amount if balance >= amount else balance   # refused if short
    return amount                                   # set the balance


def shuffled(n):                                    # the numbers 0 to n-1, mixed up
    order = list(range(n))
    for i in range(n - 1, 0, -1):
        j = int(next_fraction() * (i + 1))          # a random place from 0 to i
        order[i], order[j] = order[j], order[i]
    return order


def run_in_order(order, kind, amount):
    balance = 100
    for c in order:
        balance = apply(balance, kind[c], amount[c])    # apply in this order
    return balance


held = 0                                            # commands that had to wait


def run_numbered(arrival, kind, amount):
    global held
    here = [False] * len(arrival)                   # which numbers have arrived
    balance = 100
    want = 0                                        # the number to apply next
    for number in arrival:
        here[number] = True
        if number != want:
            held += 1                               # an earlier number is missing
        while want < len(here) and here[want]:      # apply as far as the log is whole
            balance = apply(balance, kind[want], amount[want])
            want += 1
    return balance


trials = 10000
n = 5                                               # commands in each trial
agree = [0, 0, 0]                                   # trials in which all copies agree
for t in range(trials):
    kind = []
    amount = []
    for c in range(n):
        kind.append(int(next_fraction() * 3))                  # 0, 1 or 2
        amount.append(10 * (1 + int(next_fraction() * 10)))    # 10, 20, ... 100
    leader = list(range(n))                         # the order that the leader chose
    end = [[], [], []]                              # end[way][copy]: the final balance
    for copy in range(3):
        arrival = shuffled(n)                       # the order this copy hears them in
        end[0].append(run_in_order(leader, kind, amount))
        end[1].append(run_in_order(arrival, kind, amount))
        end[2].append(run_numbered(arrival, kind, amount))
    for way in range(3):
        if len(set(end[way])) == 1:
            agree[way] += 1
label = ["the leader's order for everybody",
         "each copy in its own arrival order",
         "own arrival order, held back by number"]
print("the three copies get the commands            all agree   trials")
for way in range(3):
    print(f"{label[way]:<42}{agree[way]:11d}{trials:9d}")
harmonic = sum(1 / k for k in range(1, n + 1))      # 1 + 1/2 + 1/3 + ... + 1/n
print(f"commands held back: {100 * held / (trials * 3 * n):.1f}%,"
      f" formula {100 * (1 - harmonic / n):.1f}%")
```

The first row is the leader's order, and all 10,000 trials agree, as they must: the copies run the same list. The middle row is the surprise. **When each copy applies the commands in the order in which they happen to reach it, all three copies agree in only 1,320 of the 10,000 trials, about 13%.** In the other 87% at least one copy ends with a different balance from the rest, although every copy received every command. In the last row the copies still hear the commands in different orders, but each holds back what came early and applies by number, and all three agree in 10,000 of 10,000 trials.

The price is on the last line. **54.5% of the commands arrived before an earlier one and had to wait.** The formula says 54.3%. A command with number k goes straight in only if all k lower numbers came before it, which has the chance 1 ÷ (k + 1), and adding those chances over the n commands, and dividing by n, gives the share that goes straight in.

In symbols: share held back = 1 − (1 + 1/2 + 1/3 + … + 1/n) ÷ n. For n = 5: 1 − 2.2833 ÷ 5 = 0.5433.

::: story label=documented src=schneider90,lamport78,lamport-account
**Two conditions.** In 1990 Fred Schneider wrote a tutorial on what he calls the state machine approach to building a service that goes on working when some of its machines fail. A service is a deterministic state machine, and its copies must behave alike. He names two conditions that are enough. *Agreement*: every correct copy receives every request. *Order*: every correct copy processes the requests it receives in the same relative order. He credits Lamport's 1978 paper with first describing the approach. The conditions are short to state. Getting them when messages are lost and machines die is the hard part, and it is the work of the next laws of this part.
:::

::: breaks
**When the law stops applying.** (1) *The commands must be deterministic.* A command that reads the local clock, rolls a random number, or looks at anything that is not in the shared state gives different answers on different copies, even in one order. Such a value has to be chosen once, by the leader, and put into the command. (2) *Agreeing on the order is the hard part.* One leader that numbers the commands is simple, and it is also a single point of failure. Replacing a dead leader needs the machines to agree on who the next one is, and Law 10 says they cannot be sure that a silent leader is dead. (3) *A copy that was away has to catch up.* It replays the commands it missed, or takes a copy of a recent state and replays from there. (4) *Order has a price.* Every command waits for its number, so the thing that numbers is a serial part in the sense of Law 8. If it needs 0.1 ms per command, the group cannot take more than 1 ÷ 0.0001 = 10,000 commands a second, however many copies there are. That number is an example. (5) *Commands that can be swapped need no order.* The deposits in the first row of the first table do not care. A service built only from such commands can skip the agreement, and good designs look for them.
:::

::: try
**Add a gap to the numbered log.** In the second program, let every copy lose command 2: at the top of the loop in `runNumbered` add `if (number == 2) { continue; }` (in Python, `if number == 2: continue`). Commands 3 and 4 now wait for ever, and the balance stops after command 1. That is Law 10 inside a log: the missing number is a visible gap, and the copy has to ask for that command again.
:::

::: later
**Where this comes back.** Law 13 shows why a majority is enough when some machines are silent, and Law 14 what happens when the group is cut in two. Part 3 has the rungs "Copies nearby", "Several zones" and "Agree on one history", where this law is the reason for the cost. Part 4 (planned) builds a small service on a numbered log.
:::

::: keep
**Keep:** copies of a deterministic machine that start equal and apply the same commands in the same order end equal, with *Agreement* (every copy gets every command) and *Order* (the same order everywhere). Without an agreed order, commands that cannot be swapped lead different copies to different states: 3 outcomes from 6 orders in the guess. Numbers on commands let a copy hold back and fill gaps. Commands that can be swapped need no order. **Derive:** the number of orders, n!; the end states of a small set by trying every order. **Watch:** commands that read a local clock or a random number, the leader that numbers the commands, and the waiting that a gap causes.
:::

```python ex=order-check hidden
import itertools
import math

#@borrow generator

ok = True
def step(b, c):
    kind, amt = c[0], int(c[1:])
    if kind == "+":
        return b + amt
    if kind == "-":
        return b - amt if b - amt >= 0 else b
    return amt
def ends(cmds, start=100):
    out = []
    for perm in itertools.permutations(cmds):
        b = start
        for c in perm:
            b = step(b, c)
        out.append(b)
    return out
# the guess, one order at a time, worked by hand
by_hand = {("-80", "-60", "+50"): 70, ("-80", "+50", "-60"): 10,
           ("-60", "-80", "+50"): 90, ("-60", "+50", "-80"): 10,
           ("+50", "-80", "-60"): 10, ("+50", "-60", "-80"): 10}
e = ends(["-80", "-60", "+50"])
ok = ok and len(e) == 6 and sorted(set(e)) == [10, 70, 90]
for perm, want in by_hand.items():
    b = 100
    for c in perm:
        b = step(b, c)
    ok = ok and b == want
# the other rows
ok = ok and set(ends(["+50", "+30", "+20"])) == {200}
ok = ok and sorted(set(ends(["=30", "=70", "=90"]))) == [30, 70, 90]
# n!
ok = ok and [math.factorial(k) for k in (3, 5, 10)] == [6, 120, 3628800]
# the share held back: 1 - (1 + 1/2 + ... + 1/n) / n, checked by listing every arrival order
n = 5
held = 0
total = 0
for arrival in itertools.permutations(range(n)):
    seen = set()
    want = 0
    for number in arrival:
        seen.add(number)
        if number != want:
            held += 1
        while want in seen:
            want += 1
    total += n
exact = held / total
ok = ok and abs(exact - (1 - sum(1 / k for k in range(1, n + 1)) / n)) < 1e-12
ok = ok and round(100 * exact, 1) == 54.3
# the throughput cap of a numbering step: 0.1 ms per command
ok = ok and round(1 / 0.0001) == 10000
# a Monte Carlo of the three ways, with Python's own random numbers
import random
rng = random.Random(7)
trials = 20000
agree_own = 0
agree_numbered = 0
for t in range(trials):
    cmds = ["+-="[rng.randrange(3)] + str(10 * rng.randint(1, 10)) for c in range(n)]
    def run(order):
        b = 100
        for c in order:
            b = step(b, cmds[c])
        return b
    own = []
    numbered = []
    for copy in range(3):
        arrival = list(range(n))
        rng.shuffle(arrival)
        own.append(run(arrival))
        numbered.append(run(sorted(arrival)))
    agree_own += len(set(own)) == 1
    agree_numbered += len(set(numbered)) == 1
ok = ok and agree_numbered == trials
# the program printed 1320 of 10,000 for the middle row: the same within the noise
ok = ok and abs(agree_own / trials - 0.132) < 0.02
print("OK" if ok else "WRONG")
```

::: answer
**(b), 3.** The three commands can arrive in 6 orders. In some orders a withdrawal is refused and in others it is not, so the copies can end at 10, 70 or 90. The first table has the row with these commands: 6 orders, 3 different ends, and the ends 10, 70 and 90. Compare its row with three deposits, which end at 200 in every order: the order matters only when the commands cannot be swapped.

In symbols: withdraw 80 first, then the withdrawal of 60 is refused, then deposit 50: 100 − 80 = 20, 20 + 50 = 70. Deposit first: 150 − 80 − 60 = 10. Withdraw 60 first: 100 − 60 = 40, the 80 is refused, 40 + 50 = 90.
:::
