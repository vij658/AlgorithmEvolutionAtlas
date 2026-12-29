<!-- V1 · 2026-12-28 21:03 CST -->
@@color green

@@axiom 15 idempotent "Retries need idempotency" D07 "A request that may arrive twice must be safe to run twice: give it an identity, and let the receiver carry out each identity once."

::: guess title="Charged twice?"
A shop sends a payment to a bank and waits for the reply. If no reply comes, it sends the same payment again, up to 4 sends in all. Each request is lost on the way 1 time in 10, and each reply that is sent is lost 1 time in 10. The bank carries out every request that reaches it. Of 1,000 payments, about how many are carried out more than once?

(a) none<br>
(b) about 10<br>
(c) about 100<br>
(d) about 190<br>
Write a, b, c or d: <span class="blank">&nbsp;</span>
:::

**What it is.** A **retry** is the same request sent again because no reply came. Law 10 says that silence does not tell what happened: the request may have been lost, or carried out with its reply lost, or the reply may only be late. A sender that hears nothing has two choices. It can give up, and then a lost request is a lost payment. Or it can send again, and then, in the second case, the payment is carried out twice. Nothing the sender can do with the silence gets both "never lost" and "never twice", and the logic box below shows why. What can change is what a second carrying out does. An operation is **idempotent** when carrying it out twice leaves the same state as carrying it out once. "Set the balance to 90" is idempotent. "Take 10 off the balance" is not. The law says that a request that may arrive twice has to be made idempotent, and the usual way is to give it an identity: the sender makes an **id** for the request once, sends the same id with every copy, and the receiver carries out each id once and answers a repeat from what it saved.

In symbols: an operation f is idempotent when f(f(s)) = f(s) for every state s. Set to 90: f(s) = 90, and f(f(s)) = 90. Take 10 off: f(s) = s − 10, and f(f(s)) = s − 20.

@@fig retry | A payment of 10 from an account of 100. The first copy is carried out, its reply is lost, and the shop sends again. Without an id the bank carries the payment out a second time: 100 − 10 − 10 = 80. With an id the bank sees that it has met this id before and answers from memory: 100 − 10 = 90.

Each send ends in one of three ways, and the shop can tell only the last from the other two.

In symbols: the request is lost, 0.1; the request is carried out and the reply is lost, 0.9 × 0.1 = 0.09; the request is carried out and the reply comes back, 0.9 × 0.9 = 0.81. The shop hears nothing with chance 0.1 + 0.09 = 0.19, and then it sends again.

The first program runs 100,000 payments through the same lost messages under three policies. **Send once** never retries. **Retry, plain bank** sends again until a reply comes, up to 4 sends, and the bank carries out every request that reaches it. **Retry with an id** sends in the same way, but the bank keeps the id of every payment: it carries a payment out the first time it sees the id, and for a repeat it only sends the reply again. The three policies see the same losses, so their rows can be compared. For each policy the program counts, for every 1,000 payments, how many were carried out never, once, and twice or more, how many carry-outs there were in all, and for how many payments the shop was told the result because a reply got back.

::: newjava
`k < sends[r] && !heard` keeps the loop going while both parts are true: `&&` is "and" and `!heard` is "not heard". `r != 2 || carried == 0` is true when r is not 2 or when nothing has been carried out yet: `!=` is "is not equal to" and `||` is "or". Python writes `and`, `or` and `not` for these, and leaves the loop early with `break` once a reply has been heard. `per1000` divides whole numbers and rounds to the nearest whole number, so the table needs no decimals.
:::

```java ex=retry1
//@borrow generator

static int per1000(int part, int whole) {           // part out of whole, per 1,000
    return (2000 * part + whole) / (2 * whole);     // whole-number division, rounded
}

static void table(int n) {                          // n payments
    String[] names = {"send once", "retry, plain bank", "retry with an id"};
    int[] sends = {1, 4, 4};                        // the most sends each policy makes
    int[] never = new int[3];                       // payments carried out 0 times
    int[] once = new int[3];                        // ... exactly once
    int[] twice = new int[3];                       // ... twice or more
    int[] total = new int[3];                       // carry-outs in all
    int[] told = new int[3];                        // payments whose reply got back
    for (int p = 0; p < n; p++) {
        boolean[] arrives = new boolean[4];         // does send k reach the bank?
        boolean[] answered = new boolean[4];        // does reply k get back?
        for (int k = 0; k < 4; k++) {
            arrives[k] = nextFraction() < 0.9;      // 1 request in 10 is lost
            answered[k] = nextFraction() < 0.9;     // 1 reply in 10 is lost
        }
        for (int r = 0; r < 3; r++) {               // the same sends, three policies
            int carried = 0;
            boolean heard = false;
            for (int k = 0; k < sends[r] && !heard; k++) {   // stop at the first reply
                if (arrives[k]) {
                    if (r != 2 || carried == 0) {   // with ids: carry out only once
                        carried++;
                    }
                    heard = answered[k];
                }
            }
            if (carried == 0) {
                never[r]++;
            } else if (carried == 1) {
                once[r]++;
            } else {
                twice[r]++;
            }
            total[r] += carried;
            if (heard) {
                told[r]++;
            }
        }
    }
    System.out.println("per 1,000 payments");
    System.out.printf("%-19s%6s%6s%15s%13s%6s%n", "policy", "never", "once",
                      "twice or more", "carried out", "told");
    for (int r = 0; r < 3; r++) {
        System.out.printf("%-19s%6d%6d%15d%13d%6d%n", names[r],
                          per1000(never[r], n), per1000(once[r], n),
                          per1000(twice[r], n), per1000(total[r], n),
                          per1000(told[r], n));
    }
}

public static void main(String[] args) {
    table(100000);
}
```
```python ex=retry1
import math

#@borrow generator


def per1000(part, whole):                           # part out of whole, per 1,000
    return (2000 * part + whole) // (2 * whole)     # whole-number division, rounded


def table(n):                                       # n payments
    names = ["send once", "retry, plain bank", "retry with an id"]
    sends = [1, 4, 4]                               # the most sends each policy makes
    never = [0, 0, 0]                               # payments carried out 0 times
    once = [0, 0, 0]                                # ... exactly once
    twice = [0, 0, 0]                               # ... twice or more
    total = [0, 0, 0]                               # carry-outs in all
    told = [0, 0, 0]                                # payments whose reply got back
    for p in range(n):
        arrives = []                                # does send k reach the bank?
        answered = []                               # does the reply to send k get back?
        for k in range(4):
            arrives.append(next_fraction() < 0.9)   # 1 request in 10 is lost
            answered.append(next_fraction() < 0.9)  # 1 reply in 10 is lost
        for r in range(3):                          # the same sends, three policies
            carried = 0
            heard = False
            for k in range(sends[r]):
                if heard:
                    break                           # stop at the first reply
                if arrives[k]:
                    if r != 2 or carried == 0:      # with ids: carry out only once
                        carried += 1
                    heard = answered[k]
            if carried == 0:
                never[r] += 1
            elif carried == 1:
                once[r] += 1
            else:
                twice[r] += 1
            total[r] += carried
            if heard:
                told[r] += 1
    print("per 1,000 payments")
    print(f"{'policy':<19}{'never':>6}{'once':>6}{'twice or more':>15}"
          f"{'carried out':>13}{'told':>6}")
    for r in range(3):
        print(f"{names[r]:<19}{per1000(never[r], n):6d}{per1000(once[r], n):6d}"
              f"{per1000(twice[r], n):15d}{per1000(total[r], n):13d}"
              f"{per1000(told[r], n):6d}")


table(100000)
```

Look first at the row "retry, plain bank", in the column "twice or more": it prints 102 payments in 1,000, and counting the chances exactly gives 99.6. Most of them come from the first send: it is carried out and its reply is lost 9 times in 100, and the second send is then carried out too, as it nearly always is. About 1 more in 100 comes from later sends: a lost request, then a send that is carried out but not answered, then another.

Read the rows against each other. **Send once** loses 100 payments in 1,000 and never carries one out twice, and the shop is told the result for only 809 of the 1,000. For the other 191 it hears nothing, and in about 100 of those the payment did not happen and in about 90 it did. **Retry, plain bank** removes the lost payments (0 never) and tells the shop almost everything (999), and it pays for that: 102 payments carried out twice or more, and 1,112 carry-outs for 1,000 payments. **Retry with an id** keeps the 0 never and the 999 told, and carries out 1,000 for 1,000 payments, one each.

::: logic
**Why sending alone cannot do both.** Take two worlds. In the first the request was lost on the way. In the second the bank carried it out and the reply was lost. The shop hears nothing in both (Law 10), so whatever it does, it does in both. If it sends again, the second world has the payment carried out twice. If it never sends again, the first world has it carried out no times. A shop that only sends and waits has no third thing to do. So "never lost" and "never twice" cannot both be had by sending, however carefully the sending is done. The way out is to ask less of the sender and more of the receiver. If carrying out twice is the same as carrying out once, the shop may send as often as it likes, and the worst case is some wasted work.

In symbols: world 1: the request is lost, the shop hears nothing, the balance is 100. World 2: the request is carried out, the reply is lost, the shop hears nothing, the balance is 90. After one more send, world 1 ends at 90 and world 2 at 80, unless the second copy changes nothing.
:::

An id is worth something only if the bank looks at it at the right moment. The second program has one request and at most one retry. Copy 1 reaches the bank at time 0 and takes a random time to carry out, 100 ms on average. If no reply has come by the shop's **timeout**, the shop sends copy 2, which reaches the bank at that moment. No reply comes when the reply is lost (1 time in 10), and none comes when the bank is still at work. Three banks are compared on the same requests. The first has no memory of ids. The second **checks first**: when a copy arrives it looks for the id and carries the request out if the id is not there, and it writes the id down when the work is finished. The third **claims first**: when a copy arrives it writes the id down at once, before carrying anything out, and a copy that finds the id there is not carried out. Each row is 10,000 requests. The last column is a formula, 100 × e<sup>−T/100</sup>, the chance that a first copy with an average time of 100 ms is still running at the timeout T.

::: newjava
`boolean[] known = {false}` is a box with one slot. A function that is given the box can change the slot, and its caller sees the change. Python uses a list with one item, `[False]`. `for (int timeout : new int[] {30, 60, ...})` goes through the listed numbers one by one; Python writes `for timeout in [30, 60, ...]`. `x ? a : b` means a if x is true and b if not; Python writes `a if x else b`. `Math.exp(x)` is e to the power x; Python writes `math.exp(x)`. `%21.1f` prints a decimal number in 21 places with 1 after the point.
:::

```java ex=retry2
//@borrow generator

static int percent(int part, int whole) {           // the nearest whole percent
    return (200 * part + whole) / (2 * whole);      // whole-number division
}

static boolean onArrival(int policy, boolean[] known) {   // carry this copy out?
    if (policy == 0) {
        return true;                                // no memory of ids at all
    }
    if (known[0]) {
        return false;                               // id seen: repeat the saved reply
    }
    if (policy == 2) {
        known[0] = true;                            // claim the id before carrying out
    }
    return true;
}

static void onFinish(int policy, boolean[] known) { // the request has been carried out
    if (policy == 1) {
        known[0] = true;                            // write the id down only now
    }
}

public static void main(String[] args) {
    int trials = 10000;
    System.out.println("percent of requests carried out twice");
    System.out.print("timeout ms   no id  check first  claim first");
    System.out.println("  first still running");
    for (int timeout : new int[] {30, 60, 100, 150, 250}) {
        int[] twice = new int[3];
        for (int t = 0; t < trials; t++) {
            double service = nextGap(100);          // how long copy 1 takes, in ms
            boolean lost = nextFraction() < 0.1;    // is its reply lost?
            boolean retry = service > timeout || lost;      // no reply by the timeout
            for (int p = 0; p < 3; p++) {
                boolean[] known = {false};          // has the bank this id yet?
                int runs = onArrival(p, known) ? 1 : 0;     // copy 1 arrives at time 0
                if (service <= timeout) {
                    onFinish(p, known);             // copy 1 done before copy 2
                }
                if (retry && onArrival(p, known)) { // copy 2 arrives at the timeout
                    runs++;
                }
                if (runs == 2) {
                    twice[p]++;
                }
            }
        }
        System.out.printf("%10d%8d%13d%13d%21.1f%n", timeout, percent(twice[0], trials),
                          percent(twice[1], trials), percent(twice[2], trials),
                          100 * Math.exp(-timeout / 100.0));
    }
}
```
```python ex=retry2
import math

#@borrow generator


def percent(part, whole):                           # the nearest whole percent
    return (200 * part + whole) // (2 * whole)      # whole-number division


def on_arrival(policy, known):                      # carry this copy out?
    if policy == 0:
        return True                                 # no memory of ids at all
    if known[0]:
        return False                                # id seen: repeat the saved reply
    if policy == 2:
        known[0] = True                             # claim the id before carrying out
    return True


def on_finish(policy, known):                       # the request has been carried out
    if policy == 1:
        known[0] = True                             # write the id down only now


trials = 10000
print("percent of requests carried out twice")
print("timeout ms   no id  check first  claim first  first still running")
for timeout in [30, 60, 100, 150, 250]:
    twice = [0, 0, 0]
    for t in range(trials):
        service = next_gap(100)                     # how long copy 1 takes, in ms
        lost = next_fraction() < 0.1                # is its reply lost?
        retry = service > timeout or lost           # no reply by the timeout
        for p in range(3):
            known = [False]                         # has the bank this id yet?
            runs = 1 if on_arrival(p, known) else 0     # copy 1 arrives at time 0
            if service <= timeout:
                on_finish(p, known)                 # copy 1 is done before copy 2 comes
            if retry and on_arrival(p, known):      # copy 2 arrives at the timeout
                runs += 1
            if runs == 2:
                twice[p] += 1
    print(f"{timeout:10d}{percent(twice[0], trials):8d}{percent(twice[1], trials):13d}"
          f"{percent(twice[2], trials):13d}{100 * math.exp(-timeout / 100):21.1f}")
```

Read the columns from the right. The last column falls from 74% to 8% as the timeout grows from 30 ms to 250 ms, and **the "check first" column follows it: 74, 55, 37, 22, 8**. That is the whole story of a bank that checks first. It catches the copy that arrives after the first one has finished, and it misses the copy that arrives while the first is still running, because the id is not written down yet. A longer timeout makes the second case rarer and never makes it impossible, since the formula is never 0. The **claim first** column prints 0 in every row: the look and the claim are one step, so nothing can slip in between.

The "no id" column is the "check first" column plus the lost replies: 77 against 74, 60 against 55, and 18 against 8 at the end, where the lost replies, 1 in 10, have become the larger part. So a plain retry has two sources of duplicates, and a bank that checks first and writes the id down afterwards removes only one of them.

In symbols: the chance that the first copy is still running at the timeout T is e<sup>−T/m</sup>, for run times that average m. For m = 100 ms and T = 100 ms that is e<sup>−1</sup> = 0.368, 37%. Real run times have longer tails than this model, so a real window is, if anything, wider.

The memory costs space. The bank must keep each id for as long as a copy of it can still arrive, and Law 3 says how much that is: the number kept is the rate at which ids arrive times the time each one is kept. A bank that gets 2,000 payments a second and keeps each id for 24 hours holds 2,000 × 86,400 = 172,800,000 ids. At 40 bytes each that is 6.9 gigabytes. A shorter window saves space and risks a late copy, because an id that has been forgotten looks like a new request.

In symbols: ids kept = arrival rate × time kept = 2,000 × 86,400 = 172,800,000; at 40 bytes each, 6.912 × 10<sup>9</sup> bytes.

::: story label=documented src=saltzer84
**Only the ends can tell, 1981 to 1984.** J. H. Saltzer, D. P. Reed and D. D. Clark, of the MIT Laboratory for Computer Science, presented a first version of a design rule at a conference in Paris in 1981, and published the full paper in 1984. They called it the end-to-end argument. It says that some functions can be done completely and correctly only with the help of the programs at the two ends of a conversation, so that the network in between can at best make them cheaper. Removing duplicate messages was one of their examples. A network that resends a message after its own timeout can also remove the copies that it made itself. It cannot see a duplicate that the application makes when it retries after its own failure, because to the network that is a new message. The authors give two cases: a user who starts a second login because the first one got no answer, and a request that is retried after a crash, where a lost acknowledgement turns the retry into a duplicate. In both, they say, only the application can discover the duplicate. That is the setting of this law: the id has to be made and checked at the two ends.
:::

::: fact src=stripe-idem
**What one payment service does, read in December 2026.** Stripe's documentation describes the pattern of this law. The caller makes a unique key for each operation and sends the same key with every attempt. For the first request made with a key, once its operation has begun, Stripe saves the status and the body of the answer, errors included, and answers later requests with that key from the saved copy. Keys may be removed once they are at least 24 hours old, and a key used after that starts a new operation. A request with a used key but different parameters is an error, and one that arrives while the first copy is still running gets a conflict answer and not a second run. Requests that only read or delete need no key, because they are idempotent by nature. The newer version of its interface keeps keys for 30 days and replays them differently. These are the rules of one product in its year. The pattern is the law.
:::

::: breaks
**When the law stops applying.** (1) *The id is made once.* The shop must make the id before the first send and reuse it. A new id for each send gives the bank nothing to match, and an id made from the content alone, such as "pay 10 to Ann", would stop two real payments that happen to look alike. (2) *The memory has a window.* An id is forgotten after a time, 24 hours in the fact above. A copy that arrives later is carried out again, so the window has to be longer than any copy can be delayed, and it costs space: the rate times the window, as in the arithmetic above. (3) *Look and claim must be one step.* The second program shows it: a bank that looks first and writes the id down afterwards leaves a gap in which another copy slips through. In a database this is what a unique key is for, because the first insert of an id succeeds and every later insert of it fails. (4) *The id and the effect must be saved together.* If the bank takes the money and crashes before it writes the id, the retry takes the money again. If it writes the id and crashes before it takes the money, the retry is told "done" and nothing was done. The two writes must succeed or fail as one. (5) *Effects outside the bank.* An email that was sent cannot be called back, and a call to another service is safe only if that service gets the same id. The id has to travel with the request all the way down.
:::

::: try
**No lost replies.** In the first program, change the 0.9 in the line that sets `answered[k]` to 1.0 (in Python, `next_fraction() < 1.0`), so that every reply that is sent gets back. The column "twice or more" drops to 0 in every row, and the plain retry now carries out 1,000 for 1,000 payments, the same as the id bank. Without lost replies the shop never sends a second copy of a payment that was carried out. Duplicates come from lost replies, and from slow ones, which the second program shows.
:::

::: later
**Where this comes back.** Law 16 turns from the messages to the data they carry: how a hash spreads keys over machines, and the one thing it cannot spread. Part 3 (next piece) has the rung "Survive partial failure", where timeouts, retries and ids are used together. Part 4 (planned) has a design called "a retry storm", which is what happens when many shops retry at once and each retry adds to the load that caused the timeouts.
:::

::: keep
**Keep:** a sender that hears nothing cannot tell a lost request from a lost reply, so it must risk losing the request or risk sending it twice, and sending alone cannot avoid both. The way out is an operation that is safe to run twice: idempotent by its nature, or made so by an id that the sender makes once, sends with every copy, and the receiver carries out once. The receiver must look at the id and claim it in one step, and must save the id together with the effect. Law 3 sizes the memory: ids kept = rate × time kept. **Derive:** the chance of silence after one send, 0.1 + 0.9 × 0.1 = 0.19; the share of payments carried out twice or more under plain retries, 0.0996 for these losses and 4 sends; the chance that a first copy is still running at the timeout, e<sup>−T/m</sup>; the memory, 2,000 × 86,400 ids. **Watch:** an id made again for each send, a window shorter than a late copy, a look that is not the claim, an id saved apart from the effect, and effects outside the bank.
:::

```python ex=retry-check hidden
import math
from fractions import Fraction

ok = True
# one send: the request lost, carried out with the reply lost, carried out and answered
A, B, C = Fraction(1, 10), Fraction(9, 100), Fraction(81, 100)
ok = ok and A + B + C == 1 and A + B == Fraction(19, 100)
# every way up to four sends can go, the shop stopping at the first reply
def solve(sends, id_bank, a=A, b=B, c=C):
    out = {"never": Fraction(0), "once": Fraction(0), "twice": Fraction(0),
           "total": Fraction(0), "told": Fraction(0)}
    def go(k, p, carried, heard):
        if heard or k == sends:
            out["never" if carried == 0 else "once" if carried == 1 else "twice"] += p
            out["total"] += p * carried
            if heard:
                out["told"] += p
            return
        for outcome, chance in (("A", a), ("B", b), ("C", c)):
            more = 1 if outcome != "A" and (not id_bank or carried == 0) else 0
            go(k + 1, p * chance, carried + more, outcome == "C")
    go(0, Fraction(1), 0, False)
    return out
once_only = solve(1, False)
plain = solve(4, False)
with_id = solve(4, True)
ok = ok and (once_only["never"], once_only["once"], once_only["told"]) == (A, 1 - A, C)
# the guess: twice or more, by hand and by the table
by_hand = B * (1 - A ** 3) + A * B * (1 - A ** 2) + A * A * B * (1 - A)
ok = ok and plain["twice"] == by_hand and round(float(by_hand), 4) == 0.0996
ok = ok and round(1000 * float(plain["twice"]), 1) == 99.6
ok = ok and with_id["twice"] == 0 and with_id["once"] + with_id["never"] == 1
ok = ok and with_id["never"] == plain["never"] == A ** 4
ok = ok and round(1000 * float(plain["total"]), 1) == 1109.7
ok = ok and round(1000 * float(plain["told"]), 1) == round(1000 * float(1 - (A + B) ** 4), 1) == 998.7
ok = ok and once_only["told"] == Fraction(81, 100) and round(1000 * float(1 - C), 0) == 190
# the printed table, 100,000 payments: each count is within 4 of the exact one
printed = {"once": (100, 900, 0, 900, 809), "plain": (0, 898, 102, 1112, 999),
           "id": (0, 1000, 0, 1000, 999)}
for name, row in (("once", once_only), ("plain", plain), ("id", with_id)):
    exact = [1000 * float(row[k]) for k in ("never", "once", "twice", "total", "told")]
    ok = ok and all(abs(e - p) < 4 for e, p in zip(exact, printed[name]))
# the exercise: with no lost replies nothing is ever carried out twice
no_loss = solve(4, False, a=A, b=Fraction(0), c=1 - A)
ok = ok and no_loss["twice"] == 0 and no_loss["total"] == 1 - A ** 4
# the second table: the chance a first copy is still running, and the lost replies on top
for timeout, row in ((30, (77, 74, 0)), (60, (60, 55, 0)), (100, (43, 37, 0)),
                     (150, (30, 22, 0)), (250, (17, 8, 0))):
    slow = math.exp(-timeout / 100)
    exact = (100 * (slow + (1 - slow) / 10), 100 * slow, 0)
    ok = ok and all(abs(e - p) < 1.6 for e, p in zip(exact, row))
ok = ok and round(100 * math.exp(-0.3), 1) == 74.1 and round(100 * math.exp(-2.5), 1) == 8.2
ok = ok and round(math.exp(-1), 3) == 0.368
# the memory of ids
ok = ok and 2000 * 86400 == 172800000 and 172800000 * 40 == 6912000000
# idempotent by nature, not idempotent, and made idempotent by an id
def set_to_90(s):
    return 90
def take_10(s):
    return s - 10
def take_10_once(state, rid):
    balance, seen = state
    return (balance, seen) if rid in seen else (balance - 10, seen | {rid})
ok = ok and all(set_to_90(set_to_90(s)) == set_to_90(s) for s in range(0, 200, 7))
ok = ok and all(take_10(take_10(s)) != take_10(s) for s in range(0, 200, 7))
ok = ok and all(take_10_once(take_10_once((s, frozenset()), 7), 7) == take_10_once((s, frozenset()), 7)
                for s in range(0, 200, 7))
print("OK" if ok else "WRONG")
```

::: answer
**(c) About 100 in 1,000.** A payment is carried out twice or more mostly when its first send is carried out and the reply is lost, which happens 9 times in 100, and the second send is then carried out as well. Later sends add about 1 in 100, so the exact chance is 0.0996. The row "retry, plain bank" of the first table prints 102 in "twice or more", and the row "retry with an id" prints 0, because that bank carries out each id once. It is not 190, which is how many silences there are in 1,000 first sends: 100 of them are lost requests, and only the other 90 were carried out.

In symbols: chance of twice or more = 0.09 × 0.999 + 0.1 × 0.09 × 0.99 + 0.1 × 0.1 × 0.09 × 0.9 = 0.0996.
:::
