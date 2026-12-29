<!-- V5 · 2026-12-29 12:41 CST -->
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

**What it is.** A **retry** is the same request sent again because no reply came. Law 10 says that silence does not tell what happened: the request may have been lost, or carried out with its reply lost, or the reply may only be late. A sender that hears nothing has two choices. It can give up, and then a lost request is a lost payment. Or it can send again, and then, if the work had been done and only the reply was lost, the payment is carried out twice. Nothing the sender can do with the silence gets both "never lost" and "never twice", and the logic box below shows why. What can change is what a second carrying out does. An operation is **idempotent** when carrying it out twice leaves the same state as carrying it out once. "Set the balance to 90" is idempotent. "Take 10 off the balance" is not.

The law says that a request that may arrive twice has to be made idempotent, and the usual way is to give it an identity: the sender makes an **id** for the request once, sends the same id with every copy, and the receiver carries out each id once and answers a repeat from what it saved.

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

Look first at the row "retry, plain bank", in the column "twice or more": it prints 102 payments in 1,000, and counting the chances exactly gives 99.6. Most of them come from the first send: it is carried out and its reply is lost 9 times in 100, and a later send is then carried out too, nearly always (chance 0.999). About 1 more in 100 comes from later sends: a lost request, then a send that is carried out but not answered, then another.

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
**Where this comes back.** Law 16 turns from the messages to the data they carry: how a hash spreads keys over machines, and the one thing it cannot spread. Part 3 has the rung "Survive partial failure", where timeouts, retries and ids are used together. Part 4 (planned) has a design called "a retry storm", which is what happens when many shops retry at once and each retry adds to the load that caused the timeouts.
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
**(c) About 100 in 1,000.** A payment is carried out twice or more mostly when its first send is carried out and the reply is lost, which happens 9 times in 100, and a later send is then carried out as well (chance 0.999). Later sends add about 1 in 100, so the exact chance is 0.0996. The row "retry, plain bank" of the first table prints 102 in "twice or more", and the row "retry with an id" prints 0, because that bank carries out each id once. It is not 190, which is how many silences there are in 1,000 first sends: 100 of them are lost requests, and only the other 90 were carried out.

In symbols: chance of twice or more = 0.09 × 0.999 + 0.1 × 0.09 × 0.99 + 0.1 × 0.1 × 0.09 × 0.9 = 0.0996.
:::

@@axiom 16 hashing "Hashing spreads keys, and hot keys do not spread" D08 "A good hash spreads many keys almost evenly over the buckets, but a key that carries a large share of the traffic stays in one bucket, however many buckets there are."

::: guess title="A hundred keys, a hundred buckets"
A hash sends 100 keys into 100 buckets. It acts as if each key chose its bucket at random, so there is 1 key in each bucket on average.

(a) About how many keys are in the fullest bucket? <span class="blank">&nbsp;</span><br>
(b) About how many of the 100 buckets get no key at all? <span class="blank">&nbsp;</span>
:::

**What it is.** A system that is too big for one machine cuts its data, or its requests, into **buckets**, also called shards or partitions, one for each machine or group of machines. Every **key**, such as a user id, an order number or a file name, must go to one bucket, and whoever comes looking for it later must find the same one. A table that lists where every key lives would itself be big and shared, so most systems use a **hash function** instead. It turns the key into a large number that looks random, and the number picks the bucket. The usual rule is the remainder after dividing by n, the number of buckets, written `mod n`: 47 mod 10 = 7. Anyone who holds the key and n can compute the bucket, and nobody has to ask. A good hash acts as if every key chose its bucket at random, whatever the keys look like, so ids that are next to each other, such as 1001 and 1002, land far apart.

That turns "will the buckets be level?" into a question about chance, and the law has two halves. **The first half is about many small keys.** If m keys go to n buckets, the average bucket gets m ÷ n keys. The count in one bucket is random, and it swings around the average by about the square root of the average: a bucket that gets 100 keys on average is typically within about 10 of that. The swing grows more slowly than the average, so as a share of the average it shrinks, and when every bucket gets many keys the buckets are almost level. When every bucket gets only about one key they are not: some stay empty and some hold several. **The second half is about one big key.** The same key always goes to the same bucket, because that is what lets anyone find it again. So a key that carries a share f of all the requests puts at least f of the traffic on one bucket, and adding buckets does not move it.

In symbols: bucket = hash(key) mod n. For m keys over n buckets, average = m ÷ n, swing ≈ √(m ÷ n), and swing as a share of the average = 1 ÷ √(m ÷ n). For one key with a share f of the requests, the busiest bucket carries at least f of them, whatever n is.

@@fig hot | Ten buckets and 100 requests. Left: no hot key, and the buckets hold 8 to 12 requests each. Middle: one key carries 30 of the 100 requests, so its bucket holds 37 and every other bucket holds 7, which makes the busiest 3.7 times the average of 10. Right: the same key is split into 5 pieces that are hashed separately, and the busiest bucket holds 13. The price is on the read side: to read the whole key, 5 buckets must be asked.

The first program tests the first half. It puts keys into 100 buckets, each key into a bucket picked at random, which is what a good hash does. It tries 1, 10, 100, 1,000 and 10,000 keys for each bucket on average, and for each case it prints the fullest bucket, the emptiest, how many buckets stayed empty, and the fullest as a percent of the average.

::: newjava
`(int) (nextFraction() * n)` multiplies a number from 0 up to 1 by n and cuts off what comes after the point, which leaves a whole number from 0 to n − 1: the bucket. Python writes `int(next_fraction() * n)`. `load[b]++` adds 1 to one slot of the array. `Math.max(a, b)` is the larger of two numbers and `Math.min(a, b)` the smaller; Python has `max` and `min`, which also take a whole list, and `load.count(0)` counts the zeros in a list.
:::

```java ex=hash1
//@borrow generator

static int percent(int part, int whole) {           // the nearest whole percent
    return (200 * part + whole) / (2 * whole);      // whole-number division
}

static void row(int n, int perBucket) {             // n buckets, perBucket keys each
    int[] load = new int[n];                        // keys in each bucket
    for (int k = 0; k < n * perBucket; k++) {
        load[(int) (nextFraction() * n)]++;         // a good hash: a random pick
    }
    int fullest = 0;
    int emptiest = n * perBucket;
    int empty = 0;                                  // buckets that got no key
    for (int b = 0; b < n; b++) {
        fullest = Math.max(fullest, load[b]);
        emptiest = Math.min(emptiest, load[b]);
        if (load[b] == 0) {
            empty++;
        }
    }
    System.out.printf("%15d%9d%10d%7d%23d%n", perBucket, fullest, emptiest, empty,
                      percent(fullest, perBucket));
}

public static void main(String[] args) {
    System.out.println("100 buckets");
    System.out.print("keys per bucket  fullest  emptiest  empty");
    System.out.println("  fullest, % of average");
    for (int perBucket : new int[] {1, 10, 100, 1000, 10000}) {
        row(100, perBucket);
    }
}
```
```python ex=hash1
import math

#@borrow generator


def percent(part, whole):                           # the nearest whole percent
    return (200 * part + whole) // (2 * whole)      # whole-number division


def row(n, per_bucket):                             # n buckets, per_bucket keys each
    load = [0] * n                                  # keys in each bucket
    for k in range(n * per_bucket):
        load[int(next_fraction() * n)] += 1         # a good hash: a random pick
    fullest = max(load)
    emptiest = min(load)
    empty = load.count(0)                           # buckets that got no key
    print(f"{per_bucket:15d}{fullest:9d}{emptiest:10d}{empty:7d}"
          f"{percent(fullest, per_bucket):23d}")


print("100 buckets")
print("keys per bucket  fullest  emptiest  empty  fullest, % of average")
for per_bucket in [1, 10, 100, 1000, 10000]:
    row(100, per_bucket)
```

Start with the first row, which answers the guess. With 1 key for each bucket on average, the fullest bucket holds 4 keys and 37 of the 100 buckets are empty. A bucket stays empty with chance (1 − 1 ÷ 100)<sup>100</sup> = 0.366, close to 1 ÷ e, so whenever the keys are as many as the buckets, about 37 buckets in 100 stay empty, at any size. Now read down the last column: 400, 180, 121, 109, 103. A bucket's count swings by about the square root of its average, which is 1, 3, 10, 32 and 100 in the five rows, so the swing as a share of the average is 100%, 32%, 10%, 3% and 1%. The fullest of 100 buckets sits about 2.5 swings above the average, and the table agrees: 1 + 2.5 × 1 = 3.5 (printed 4), 10 + 2.5 × 3.2 ≈ 18 (printed 18), 100 + 2.5 × 10 = 125 (121), 1,000 + 2.5 × 32 ≈ 1,079 (1,094) and 10,000 + 2.5 × 100 = 10,250 (10,293). The emptiest bucket is about as far below the average as the fullest is above it: 77 against 121, and 919 against 1,094.

In symbols: fullest of 100 buckets ≈ average + 2.5 × √average. The factor 2.5 depends on how many buckets there are, and only slowly: about 1.5 for 10 buckets, 2.5 for 100, 3.2 for 1,000 and 4.9 for a million. To keep the fullest bucket within a share e above the average, the average must be at least (factor ÷ e)<sup>2</sup> keys: for 100 buckets and e = 10%, (2.5 ÷ 0.1)<sup>2</sup> = 625 keys for each bucket, and for e = 25%, 100.

So the first half is a count to make before a key is chosen: how many keys will each bucket get? A service with 1,000 customers hashed over 100 machines has 10 keys for each machine, and the second row says that its fullest machine will hold about 18, which is 80% above the average, with the best hash there is. The hash is not at fault: there are too few keys. The remedy is to give each machine many small pieces of the key space and not one big piece, so that the first half works on the pieces. Part 3 does that.

The second program tests the second half. It sends 100,000 requests to 100 buckets, so the average bucket gets 1,000. In every 100 requests the first few, 0, 1, 5 or 20 in the four runs of the first table, are for one hot key, and the rest are for other keys, each picked at random. Each request is counted in two worlds that see the same requests. In the first world the hot key is a single key, and every request for it goes to its one bucket. In the second world the hot key is split into 10 pieces, called `hot#1` to `hot#10`, each hashed on its own, and each request for it goes to a random piece. The program prints the busiest bucket of each world. The second table keeps the hot share at 5 in every 100 and adds buckets: 100, 200, 500 and 1,000.

::: newjava
`int[] where` holds one bucket for each key that matters: `where[0]` is the bucket of the hot key, and `where[1]` to `where[10]` are the buckets of its ten pieces, each picked once by the hash and then kept. `r % 100 < hotPercent` is true for the first hotPercent requests of every 100. `return new int[] {a, b}` gives back two numbers at once; Python writes `return a, b`. `%%` prints a percent sign.
:::

```java ex=hash2
//@borrow generator

static int percent(int part, int whole) {           // the nearest whole percent
    return (200 * part + whole) / (2 * whole);      // whole-number division
}

static int[] pick(int n, int count) {               // the hash of count keys, n buckets
    int[] bucket = new int[count];
    for (int i = 0; i < count; i++) {
        bucket[i] = (int) (nextFraction() * n);     // a key always gets this bucket
    }
    return bucket;
}

static int most(int[] load) {                       // the busiest bucket's count
    int top = 0;
    for (int b = 0; b < load.length; b++) {
        top = Math.max(top, load[b]);
    }
    return top;
}

static int[] busiest(int n, int hotPercent, int[] where) {
    int[] whole = new int[n];                       // requests per bucket, key whole
    int[] split = new int[n];                       // ... key split in 10 pieces
    for (int r = 0; r < 100000; r++) {
        if (r % 100 < hotPercent) {                 // a request for the hot key
            whole[where[0]]++;
            split[where[1 + (int) (nextFraction() * 10)]]++;     // one of its pieces
        } else {                                    // a request for any other key
            int b = (int) (nextFraction() * n);
            whole[b]++;
            split[b]++;
        }
    }
    return new int[] {most(whole), most(split)};
}

public static void main(String[] args) {
    int[] where = pick(100, 11);                    // the hot key, then its 10 pieces
    System.out.println("100,000 requests over 100 buckets, average 1000 per bucket");
    System.out.print("hot share  busiest, one key  % of average");
    System.out.println("  busiest, split in 10  % of average");
    for (int share : new int[] {0, 1, 5, 20}) {
        int[] top = busiest(100, share, where);
        System.out.printf("%8d%%%18d%14d%22d%14d%n", share, top[0],
                          percent(top[0], 1000), top[1], percent(top[1], 1000));
    }
    System.out.println("5% hot, one key, more buckets");
    System.out.println("buckets  average per bucket  busiest  % of average");
    for (int n : new int[] {100, 200, 500, 1000}) {
        int[] top = busiest(n, 5, pick(n, 11));
        System.out.printf("%7d%20d%9d%14d%n", n, 100000 / n, top[0],
                          percent(top[0], 100000 / n));
    }
}
```
```python ex=hash2
import math

#@borrow generator


def percent(part, whole):                           # the nearest whole percent
    return (200 * part + whole) // (2 * whole)      # whole-number division


def pick(n, count):                                 # the hash of count keys, n buckets
    bucket = []
    for i in range(count):
        bucket.append(int(next_fraction() * n))     # a key always gets this bucket
    return bucket


def busiest(n, hot_percent, where):
    whole = [0] * n                                 # requests per bucket, key whole
    split = [0] * n                                 # ... key split in 10 pieces
    for r in range(100000):
        if r % 100 < hot_percent:                   # a request for the hot key
            whole[where[0]] += 1
            split[where[1 + int(next_fraction() * 10)]] += 1     # one of its pieces
        else:                                       # a request for any other key
            b = int(next_fraction() * n)
            whole[b] += 1
            split[b] += 1
    return max(whole), max(split)


where = pick(100, 11)                               # the hot key, then its 10 pieces
print("100,000 requests over 100 buckets, average 1000 per bucket")
print("hot share  busiest, one key  % of average  busiest, split in 10  % of average")
for share in [0, 1, 5, 20]:
    top = busiest(100, share, where)
    print(f"{share:8d}%{top[0]:18d}{percent(top[0], 1000):14d}"
          f"{top[1]:22d}{percent(top[1], 1000):14d}")
print("5% hot, one key, more buckets")
print("buckets  average per bucket  busiest  % of average")
for n in [100, 200, 500, 1000]:
    top = busiest(n, 5, pick(n, 11))
    print(f"{n:7d}{100000 // n:20d}{top[0]:9d}{percent(top[0], 100000 // n):14d}")
```

Read the first table from the left. With no hot key the busiest bucket holds 1,086 requests, 109% of the average, which is what the first program predicts for 1,000 requests to a bucket. With a hot key that gets 1 request in 100 it holds 1,963: 1% of 100,000 is 1,000 requests, a whole average bucket's load, and it lands on top of the bucket's own ordinary share, about 990. At 5% the busiest bucket holds 5,960, and at 20% it holds 20,790: the hot key alone brings 5,000 and 20,000, and the ordinary keys in its bucket add 960 and 790. A key with a share f therefore brings f × n times the average to its bucket by itself, and with the ordinary load the bucket holds 1 + (n − 1) × f times the average: for n = 100 that is 1.99, 5.95 and 20.8 times, and the table prints 196%, 596% and 2,079%.

In symbols: busiest bucket ≈ f × R + (1 − f) × R ÷ n for R requests, which is 1 + (n − 1) × f times the average R ÷ n. For R = 100,000, n = 100 and f = 0.05: 5,000 + 950 = 5,950, which is 5.95 times 1,000.

Now the right half of that table, where the hot key is split into 10 pieces. The busiest bucket falls to 1,141, 1,505 and 2,897 for the three hot shares, 114%, 151% and 290% of the average, against 196%, 596% and 2,079%. A piece takes a tenth of the hot traffic, 100, 500 or 2,000 requests, and the bucket that holds it also has its ordinary share, so the busiest is near 100 + 990, 500 + 950 and 2,000 + 800: 1,090, 1,450 and 2,800. The printed numbers are a little higher because the program shows the busiest of ten such buckets, and some are above their expected load by chance. This run was lucky in one respect: the ten pieces landed in ten different buckets. The fifth point of the breaks box below says how often they do not.

In symbols: with s pieces, busiest bucket ≈ f × R ÷ s + (1 − f) × R ÷ n. For f = 0.05 and s = 10: 500 + 950 = 1,450, which is 1.45 times the average.

The second table keeps the hot share at 5% and adds buckets. Its first row, 100 buckets, is the same case as the 5% row of the first table, and it prints 5,933 where that row printed 5,960: each row draws its ordinary requests afresh, so the hot bucket's ordinary share, about 950, moves by 30 or so from row to row. The average load of a bucket falls ten times, from 1,000 requests to 100, but the busiest bucket falls only from 5,933 to 5,093, which is 14% less: the hot key's 5,000 requests stay in one bucket, however many buckets there are. Against the average the busiest climbs from 593% to 5,093%, so with 1,000 buckets the hot one is about 51 times as busy as the average one. Ten times the machines took 14% off the hot machine's load.

::: logic
**Why a hash cannot spread one key.** A hash is a function: the same key always gives the same bucket. That is what makes it useful, because whoever wrote the data can be found by whoever reads it, with no table in between. It is also the limit. If a share f of the requests is for one key, those requests all get the same answer, so they all go to one bucket, and that bucket carries at least f of the traffic whatever n is and whatever the hash is. No hash can send equal keys to different places. Law 8 then applies, with the hot key as the part that cannot be split: if one bucket can serve C requests a second, it is full when the total rate is C ÷ f, and the system cannot pass C ÷ f however many buckets it has. Law 4 adds that the trouble starts earlier. The hot bucket's requests wait 9 work times when it is 90% busy, and the average bucket gets only 0.17 times as much work as the hot one, so it is busy about 15% of the time: the cluster looks idle while everyone who asks for the hot key waits. The way out is to ask less of the hash and more of the key. If the hash cannot send equal keys apart, make the keys unequal: add to the key a number from 1 to s, chosen at random for each write, and the hash sees s different keys, `hot#1` to `hot#s`, which usually go to s different buckets. That is the second world of the program.

In symbols: busiest bucket ≥ f × R, whatever n is. Total rate ≤ C ÷ f. For C = 1,000 a second and f = 0.05: at most 20,000 a second, with 100 buckets or with 10,000, while 100 level buckets could serve 100,000. With n = 100 the busiest holds 5,960 of the 100,000 requests, a share of 0.0596, so the rate is at most 1,000 ÷ 0.0596 ≈ 16,800 a second, and when the hot bucket is 90% busy the average one is 0.9 × 0.01 ÷ 0.0596 = 0.15 busy.
:::

The split has a price, and it is paid on the read. A write picks a piece at random and costs nothing extra. A read of the whole key must ask all s pieces and put the answers together, and Law 7 says that a request that waits for s calls is as slow as the slowest of them. If each call is slow 1 time in 100, a read of one piece is slow 1 time in 100, and a read of 10 pieces is slow 1 − 0.99<sup>10</sup> = 0.096 of the time: about 1 read in 10. More pieces level the writes better and make the reads dearer, so the number to aim for is the least that brings the busiest bucket to what a bucket can stand. The formula above gives it: the busiest bucket holds (1 − f) + f × n ÷ s times the average, so s = f × n pieces leave it at about twice the average and 2 × f × n pieces at about 1.5 times.

In symbols: busiest ÷ average ≈ (1 − f) + f × n ÷ s. For f = 0.05 and n = 100: s = 1 gives 5.95, s = 5 gives 1.95, s = 10 gives 1.45 and s = 20 gives 1.2. A read of the key is slow with chance 1 − 0.99<sup>s</sup>: 0.096 for s = 10.

::: story label=documented src=karger97
**Hot spots, 1997.** Karger, Lehman, Leighton, Panigrahy, Levine and Lewin, of the MIT Laboratory for Computer Science, presented a paper on this problem at a theory conference in 1997. They called it a hot spot: many clients want data from one server at the same moment, and a server that is not ready for them may be swamped and become unusable. The paper names recent cases: the site of a space laboratory after a comet struck Jupiter, the site of a computer company during a chess match against a world champion, and several political sites on election night. It says that in some cases users were shut out for hours or even days. The authors gave two tools. The first spreads copies of a hot page as the demand grows: each page gets its own random tree of caches, and a cache keeps a copy only after it has seen a set number of requests for the page, so more caches hold the page as more requests pass through. The second is a hash that changes little when machines come and go, which they called consistent hashing: pages and caches are both hashed to places on a line, each page goes to the nearest cache, and when a cache joins or leaves only about the share that must move does move. Each cache is given several places on the line, so that its share comes out level, which is the first half of this law at work.
:::

::: fact src=dynamodb-keys,dynamodb-shard
**What one database says, read in late 2026.** The design guide of Amazon DynamoDB states the first half of this law as a rule: design for even activity across all partition keys. It also states the ceiling that the second half hits. Each partition can deliver at most 3,000 read units and 1,000 write units a second, where a write unit is one write a second of an item up to 1 KB, and a read unit is one strongly consistent read a second of an item up to 4 KB, or two eventually consistent reads. The guide works one example: an item of 20 KB costs 5 read units for each consistent read, so 600 such reads a second of that one item reach the limit of its partition, whatever the capacity of the whole table is. For a key that carries too much of the traffic, a second page of the guide describes the split of this law and calls it write sharding. Random sharding adds a number from 1 to 200 to the key, so that one date becomes 200 keys. Calculated sharding derives the number from the item, for instance from its order id, so that one item can still be found directly. The price is the one above: to read a whole day, the application must run one query for each of the 200 numbers and merge the answers itself. These are the numbers and names of one product in its year. The pattern is the law.
:::

::: breaks
**When the law stops applying.** (1) *The hash must really scatter.* The first half needs a hash that treats the keys as random. Ids that are all multiples of 10, sent to 100 buckets by "id mod 100", reach 10 buckets only, each with 10 times the average, and leave 90 empty. The try box below does exactly this. A hash that is made to scatter, and tested on the real keys, avoids it. (2) *Keys are not requests.* The first half levels the number of keys, not the work. If a few keys are much heavier than the rest, such as a few big customers among many small ones, the second half is back with several hot keys at once: the weight sits in the few, and no hash can spread them. Count the traffic, not the keys. (3) *Hashing scatters neighbours.* Keys that are close, such as consecutive ids or times in a row, land in unrelated buckets. That is why they spread, and it has a price: a request for a range of keys must ask every bucket, the same price as reading a split key. Keys kept in order have the opposite fault: if the key is the time, every new write goes to the bucket that holds the newest range, a hot spot of its own. (4) *Changing n moves the keys.* With "hash mod n", going from 10 buckets to 11 leaves a key where it was with chance 1 in 11, so 10 keys in 11 move; counted over the 110 keys 0 to 109, exactly 10 of them stay where they were. Moving data costs time and traffic. Part 3 meets consistent hashing, which moves only the keys that the new machine takes over. (5) *The pieces are keys too.* The 10 pieces of a split key are hashed like any other key, and 10 keys over 100 buckets put two in one bucket 37 times in 100 (1 − 0.99 × 0.98 × … × 0.91 = 0.372). That gives the bucket twice the hot traffic: at 20% it would hold 4,000 + 800 = 4,800 instead of 2,800. The number of pieces is part of the key names, so changing it later means rewriting data. And only some things can be split and merged: a counter can, by adding its pieces, but "the latest value" or "the first 10 in order" needs every piece to be read and compared.
:::

::: try
**A bad hash.** In the first program, replace the line that picks the bucket with `load[(k * 10) % n]++;` (in Python, `load[(k * 10) % n] += 1`), so that the keys are the numbers 0, 10, 20, … and the hash is "key mod n" with n = 100. Only 10 of the 100 buckets are ever used. Every row prints 90 in the column "empty", 0 in "emptiest", and 1000 in the last column: the fullest bucket holds 10 times the average in every row, however many keys there are. More keys do not help, because the fault is not the number of keys. It is a hash that does not scatter, and a bad hash is as bad as a hot key.
:::

::: later
**Where this comes back.** Part 3 has the rung "Split the data": a shard map that says which machine holds which part of the hash space, consistent hashing, in which the eleventh machine takes over only about 1 key in 11, and the hot-key split of this law with its fan-out on the read. The first half of the law is the reason that each machine there is given many small pieces of the hash space and not one big piece. Part 4 (planned) has a design called "a hot partition", where one key takes most of the traffic and more shards change nothing until that key is spread or cached, and a news feed, where a few accounts have millions of followers.
:::

::: keep
**Keep:** a hash sends each key to a bucket as if at random, so m keys over n buckets give an average of m ÷ n and a swing of about its square root. The fullest of 100 buckets is about 2.5 swings above the average, so the buckets are level only when each gets many keys: within 10% at 625 keys for each, within 25% at 100. The same key always goes to the same bucket, so a key with a share f of the requests puts at least f of them on one bucket, whatever n is, and a system whose buckets serve C requests a second cannot pass C ÷ f. The way out is to split the key into s pieces with a suffix: the busiest bucket is then about (1 − f) + f × n ÷ s times the average, and a read must ask s buckets. **Derive:** the empty share (1 − 1 ÷ n)<sup>n</sup> ≈ 0.37 when keys equal buckets; the swing √average; the hot bucket at 1 + (n − 1) × f times the average; the chance that two of s pieces share a bucket; the read that is slow with chance 1 − p<sup>s</sup>. **Watch:** a hash that does not scatter the real keys, keys of unequal weight, range requests that must ask every bucket, a change of n that moves nearly every key, and pieces that collide or cannot be merged.
:::

```python ex=hash-check hidden
import math
from collections import Counter

#@borrow generator

ok = True


def pmf(m, k, p):                                   # chance that a bucket holds k of m keys
    return math.exp(math.lgamma(m + 1) - math.lgamma(k + 1) - math.lgamma(m - k + 1)
                    + k * math.log(p) + (m - k) * math.log1p(-p))


def window(m, n):                                   # where the fullest and the emptiest lie
    p = 1 / n
    mu, sd = m * p, math.sqrt(m * p * (1 - p))
    lo, hi = max(0, int(mu - 12 * sd - 5)), int(mu + 12 * sd + 5)
    cdf, total = {}, 0.0
    for k in range(lo, hi + 1):
        total += pmf(m, k, p)
        cdf[k] = total
    ks = range(lo, hi + 1)
    full = ([k for k in ks if cdf[k] ** n >= 0.0005][0], [k for k in ks if cdf[k] ** n >= 0.9995][0])
    low = ([k for k in ks if 1 - (1 - cdf[k]) ** n >= 0.0005][0],
           [k for k in ks if 1 - (1 - cdf[k]) ** n >= 0.9995][0])
    return full, low


def at_most(m, n, k):                               # chance that no bucket holds more than k
    prev = [1.0] + [0.0] * m
    for b in range(1, n + 1):
        cur = [0.0] * (m + 1)
        for r in range(m + 1):
            cur[r] = sum(math.comb(r, j) * (1 / b) ** j * (1 - 1 / b) ** (r - j) * prev[r - j]
                         for j in range(min(k, r) + 1))
        prev = cur
    return prev[m]


def expected_max(N):                                # the largest of N bell-curve draws
    total, x, step = 0.0, -8.0, 0.001
    while x < 9.0:
        pdf = math.exp(-x * x / 2) / math.sqrt(2 * math.pi)
        if x >= 0:
            lnphi = math.log1p(-0.5 * math.erfc(x / math.sqrt(2)))
        else:
            lnphi = math.log(0.5 * math.erfc(-x / math.sqrt(2)))
        total += x * N * pdf * math.exp((N - 1) * lnphi) * step
        x += step
    return total


# the guess: 100 keys in 100 buckets
c3, c4, c5 = at_most(100, 100, 3), at_most(100, 100, 4), at_most(100, 100, 5)
ok = ok and [round(100 * v, 1) for v in (c3, c4 - c3, c5 - c4, 1 - c5)] == [12.6, 57.5, 24.6, 5.2]
ok = ok and round(0.99 ** 100, 3) == 0.366 and round(100 * 0.99 ** 100, 1) == 36.6
# the first table: every printed row lies in the middle 99.9% of what chance gives
printed1 = {1: (4, 0, 37, 400), 10: (18, 3, 0, 180), 100: (121, 77, 0, 121),
            1000: (1094, 919, 0, 109), 10000: (10293, 9719, 0, 103)}
for c, (full, low, empty, pct) in printed1.items():
    (f1, f2), (e1, e2) = window(100 * c, 100)
    ok = ok and f1 <= full <= f2 and e1 <= low <= e2
    ok = ok and pct == (200 * full + c) // (2 * c)
    ok = ok and abs(empty - 100 * math.exp(-c)) < 14
    ok = ok and abs(full - (c + 2.5 * math.sqrt(c))) <= math.sqrt(c) + 1
ok = ok and round(1 + 2.5, 1) == 3.5 and round(10 + 2.5 * math.sqrt(10), 1) == 17.9
ok = ok and round(1000 + 2.5 * math.sqrt(1000)) == 1079 and 10000 + 2.5 * 100 == 10250
ok = ok and [round(1 / math.sqrt(c), 2) for c in (1, 10, 100, 1000, 10000)] == [1.0, 0.32, 0.1, 0.03, 0.01]
ok = ok and [round(expected_max(N), 1) for N in (10, 100, 1000, 1000000)] == [1.5, 2.5, 3.2, 4.9]
ok = ok and round((2.5 / 0.1) ** 2) == 625 and round((2.5 / 0.25) ** 2) == 100
# the second table: the hot bucket is the hot key's own requests plus its ordinary share
R = 100000
printed2 = {0: (1086, 1086), 1: (1963, 1141), 5: (5960, 1505), 20: (20790, 2897)}
for share, (one, split) in printed2.items():
    f = share / 100
    if share == 0:
        lo, hi = window(R, 100)[0]
        ok = ok and lo <= one <= hi and one == split
        continue
    mu = f * R + (1 - f) * R / 100
    ok = ok and abs(one - mu) < 4 * math.sqrt((1 - f) * R * 0.01 * 0.99)
    mu_piece = f * R / 10 + (1 - f) * R / 100
    sd_piece = math.sqrt(f * R * 0.1 * 0.9 + (1 - f) * R * 0.01 * 0.99)
    ok = ok and mu_piece - 1.5 * sd_piece <= split <= mu_piece + 4 * sd_piece
ok = ok and [round(1 + 99 * f, 2) for f in (0.01, 0.05)] == [1.99, 5.95] and round(1 + 99 * 0.2, 1) == 20.8
ok = ok and [196, 596, 2079] == [round(100 * v) for v in (1.963, 5.96, 20.79)]
ok = ok and 0.05 * R + 0.95 * R / 100 == 5950 and 0.05 * R / 10 + 0.95 * R / 100 == 1450
ok = ok and [0.01 * R / 10 + 0.99 * R / 100, 0.2 * R / 10 + 0.8 * R / 100] == [1090, 2800]
# more buckets, the same hot key
for n, busiest in ((100, 5933), (200, 5486), (500, 5186), (1000, 5093)):
    ok = ok and abs(busiest - (5000 + 95000 / n)) < 4 * math.sqrt(95000 / n * (1 - 1 / n))
    ok = ok and (200 * busiest + R // n) // (2 * (R // n)) == round(100 * busiest / (R // n))
ok = ok and round(100 * (5933 - 5093) / 5933) == 14 and round(5093 / 100) == 51
# the ceiling of one bucket
ok = ok and 1000 / 0.05 == 20000 and round(1000 / 0.0596, -2) == 16800 and 1000 * 100 == 100000
ok = ok and round(0.01 / 0.0596, 2) == 0.17 and round(0.9 * 0.01 / 0.0596, 2) == 0.15
# the price of the split
ok = ok and round(1 - 0.99 ** 10, 3) == 0.096
ratio = lambda f, n, s: (1 - f) + f * n / s
ok = ok and [round(ratio(0.05, 100, s), 2) for s in (1, 5, 10, 20)] == [5.95, 1.95, 1.45, 1.2]
# the ten pieces landed in ten different buckets in the second program, and often do not
where = [int(next_fraction() * 100) for _ in range(11)]
ok = ok and len(set(where[1:])) == 10
ok = ok and round(1 - math.prod(1 - i / 100 for i in range(10)), 3) == 0.372
ok = ok and 2 * 2000 + 800 == 4800
# a bad hash: multiples of 10 into 100 buckets, as in the try box
ok = ok and len(Counter((10 * k) % 100 for k in range(1000))) == 10
for c in (1, 10, 100, 1000, 10000):
    load = Counter((k * 10) % 100 for k in range(100 * c))
    counts = [load[b] for b in range(100)]
    ok = ok and max(counts) == 10 * c and min(counts) == 0 and counts.count(0) == 90
    ok = ok and (200 * max(counts) + c) // (2 * c) == 1000
# changing the number of buckets from 10 to 11 with "mod"
ok = ok and sum(1 for key in range(110) if key % 10 == key % 11) == 10
# the arithmetic of the database page
ok = ok and 20 // 4 == 5 and 3000 // 5 == 600
print("OK" if ok else "WRONG")
```

::: answer
**(a) 4 or 5, and (b) about 37.** (a) The fullest bucket holds 3 or fewer keys in 12.6% of runs, exactly 4 in 57.5%, 5 in 24.6% and 6 or more in 5.2%, so 4 is the most likely answer and 5 the next. The first row of the first table prints 4. An average of 1 key does not mean that no bucket gets more than 2: with 100 buckets, some always do. (b) Each bucket stays empty with chance 0.99<sup>100</sup> = 0.366, so about 37 of the 100 do, and the first row prints 37. Both numbers are what chance does, not a fault in the hash.

In symbols: chance that a bucket stays empty = (1 − 1 ÷ 100)<sup>100</sup> = 0.366; expected empty buckets = 100 × 0.366 = 36.6.
:::
