<!-- V6 · 2026-12-29 12:41 CST -->
@@part numbers "Numbers you can feel" orange

Eight laws about quantities: how often, how far, how many at once, how full. They need only multiplication and a little patience, and every later part of the book leans on them. Each one is a line you can run in your head, and each one comes with a program that checks it by running it. The first four are about rates, waits and queues. The other four (nines in a row, nines in parallel, the slow tail of many calls, and the cap on speeding things up) follow them.

@@axiom 1 rate "Rate, time, amount" Q01 "How often times how long is how many, and the one number to remember: the seconds in a day."

::: guess title="How many a second?"
A service gets a million requests a day. About how many is that each second, on average?

(a) about 1<br>
(b) about 12<br>
(c) about 120<br>
(d) about 1,200<br>
Write a, b, c or d: <span class="blank">&nbsp;</span>
:::

**What it is.** If something happens at a steady **rate** of r times every second, then in t seconds it happens r × t times. Turn the sum round and you get the other two forms: divide an **amount** by a rate to learn how long it takes, and divide it by a time to learn the rate.

In symbols: amount = rate × time, so time = amount ÷ rate and rate = amount ÷ time. For example 5 a second for 60 seconds is 5 × 60 = 300.

@@fig triangle Amount Rate Time | Cover the one you want to find. Cover Amount and Rate × Time is left. Cover Time and Amount over Rate is left.

It sounds too plain to be a law. It earns the name because every sizing question starts here, and most sizing mistakes are slips in it: a rate in the wrong unit, a time in the wrong unit, or a rate that was true for the day but not for the hour that matters.

**The clock you will use most.** People talk about traffic per day or per month. Machines work per second. The bridge between them is the length of a day.

In symbols: 1 day = 24 × 60 × 60 = 86,400 seconds. That is a little under 100,000, so one request a second is about 86,000 a day, and a million a day is 1,000,000 ÷ 86,400 ≈ 11.6 a second.

::: newjava
`System.out.printf(template, values...)` prints values into a template. In the template `%s` is text, `%d` a whole number, `%9.2f` a decimal number 9 characters wide with 2 digits after the point, `%-10s` text padded on the right to 10 characters, and `%n` a new line. `static final int DAY = …` is a constant: a named box that nobody may change. `1e3` means 1 × 10³. Python does the job of `printf` with an f-string: `f"{rate:9.2f}"`.
:::

```java ex=rate1
static final int DAY = 24 * 60 * 60;            // seconds in a day

static double perSecond(double perDay) {
    return perDay / DAY;                        // amount ÷ time = rate
}

public static void main(String[] args) {
    System.out.println("seconds in an hour: " + 60 * 60);
    System.out.println("seconds in a day:   " + DAY);
    System.out.println("seconds in a month: " + 30 * DAY);     // a month of 30 days
    System.out.println("seconds in a year:  " + 365 * DAY);
    System.out.println();
    String[] names = {"a thousand", "a million", "a billion"};
    double[] perDay = {1e3, 1e6, 1e9};
    for (int i = 0; i < names.length; i++) {
        double rate = perSecond(perDay[i]);
        System.out.printf("%-10s a day = %9.2f a second%n", names[i], rate);
    }
    System.out.println();
    System.out.printf("one a second = %d a day%n", DAY);
}
```
```python ex=rate1
DAY = 24 * 60 * 60                              # seconds in a day

def per_second(per_day):
    return per_day / DAY                        # amount ÷ time = rate

print("seconds in an hour:", 60 * 60)
print("seconds in a day:  ", DAY)
print("seconds in a month:", 30 * DAY)          # a month of 30 days
print("seconds in a year: ", 365 * DAY)
print()
names = ["a thousand", "a million", "a billion"]
per_day = [1e3, 1e6, 1e9]
for i in range(len(names)):
    rate = per_second(per_day[i])
    print(f"{names[i]:<10} a day = {rate:9.2f} a second")
print()
print(f"one a second = {DAY} a day")
```

The middle row is the one to keep: **a million requests a day is about 12 a second.** A thousand a day is one request every minute and a half. A billion a day is a thousand times the million row, about 11,600 a second.

Two head tricks follow from the length of a day. To turn a daily count into a rate, divide by 100,000 and add a sixth. To turn a rate into a daily count, multiply by 100,000 and take off a seventh.

In symbols: 1,000,000 ÷ 100,000 = 10, and 10 + 10 ÷ 6 ≈ 11.7, against the exact 11.57. Back again: 12 × 100,000 = 1,200,000, and 1,200,000 − 1,200,000 ÷ 7 ≈ 1,028,600, against the exact 12 × 86,400 = 1,036,800.

The same 86,400 gives the month and the year: a 30-day month is about 2.6 million seconds and a year about 31.5 million. A year is also very nearly π × 10 million seconds, which is a good way to remember it.

In symbols: 30 × 86,400 = 2,592,000 and 365 × 86,400 = 31,536,000, while π × 10,000,000 ≈ 31,416,000, only 0.4% less.

::: fact
**Thousand, million, billion.** In this book k, M, G and T mean 10³, 10⁶, 10⁹ and 10¹²: powers of ten. Some tools count in steps of 1,024 instead. The two differ by 2.4% at the first step, by 4.9% at the second and by about 10% at the fourth, a terabyte. For sizing, ignore the difference. For billing or disk space, read the fine print.
:::

**Units are part of the number.** A rate "per second" times a time "in minutes" gives nonsense, so write the unit beside every number and check that the units cancel.

In symbols: (requests ÷ second) × seconds = requests. The seconds cancel.

Data brings one more trap. Network speeds are quoted in **bits** a second and file sizes in **bytes**, and a byte is 8 bits. So a link of 1 gigabit a second moves 125 megabytes a second, not 1,000. How long does it take to copy 2 terabytes over such a link?

In symbols: 1,000 megabits ÷ 8 = 125 megabytes a second, and 2,000,000 megabytes ÷ 125 = 16,000 seconds ≈ 4.4 hours.

```java ex=rate2
static double hoursToCopy(double megabytes, double megabytesPerSecond) {
    double seconds = megabytes / megabytesPerSecond;      // amount ÷ rate = time
    return seconds / 3600;
}

public static void main(String[] args) {
    double data = 2_000_000;                // 2 terabytes, in megabytes
    double linkBits = 1000;                 // a link of 1 gigabit a second, in megabits
    double linkBytes = linkBits / 8;        // 8 bits make a byte: megabytes a second
    System.out.printf("link speed: %.0f megabits = %.0f megabytes a second%n",
                      linkBits, linkBytes);
    System.out.printf("2 terabytes take %.2f hours%n", hoursToCopy(data, linkBytes));
    System.out.printf("if bits and bytes are mixed up: %.2f hours%n",
                      hoursToCopy(data, linkBits));
}
```
```python ex=rate2
def hours_to_copy(megabytes, megabytes_per_second):
    seconds = megabytes / megabytes_per_second          # amount ÷ rate = time
    return seconds / 3600

data = 2_000_000                # 2 terabytes, in megabytes
link_bits = 1000                # a link of 1 gigabit a second, in megabits
link_bytes = link_bits / 8      # 8 bits make a byte: megabytes a second
print(f"link speed: {link_bits} megabits = {link_bytes:.0f} megabytes a second")
print(f"2 terabytes take {hours_to_copy(data, link_bytes):.2f} hours")
print(f"if bits and bytes are mixed up: {hours_to_copy(data, link_bits):.2f} hours")
```

Mixing up bits and bytes makes the copy look eight times faster than it is. A plan built on that slip would promise the copy in about half an hour (0.56 hours) when it really takes about four and a half (4.44).

::: story label=documented src=gimli
**A units slip in the air.** On 23 July 1983 an Air Canada Boeing 767, flight 143, bound for Edmonton, ran out of fuel at 41,000 feet, about halfway there. The fuel load had to be converted from litres to kilograms, and the conversion used the factor 1.77, which is a figure in pounds per litre. The right factor was about 0.8 kilograms per litre. The crew therefore believed they carried about twice the fuel they really had. The pilots glided the aircraft to an old airfield at Gimli, Manitoba, and landed it. Nobody on board was killed.
:::

In symbols: 0.8 ÷ 1.77 ≈ 0.45, so the crew loaded about 45% of the fuel the plan called for.

**A rate belongs to a window.** The law multiplies a rate by a time, so the rate has to hold steady for that time. "A million a day" is the average over the day. Traffic is lumpy: the busiest hour of a day carries more than a twenty-fourth of it. The next program spreads a million requests over a made-up day (the shape is invented for the arithmetic; a real day has its own) and compares the busiest hour with the average.

```java ex=rate3
public static void main(String[] args) {
    // a made-up day: the percent of the day's requests that fall in each hour
    int[] percent = {1, 1, 1, 1, 1, 2,  2, 3, 4, 5,  5, 5, 5, 5,
                     5, 5, 5, 6,  7, 9, 9, 7,  4, 2};
    double perDay = 1_000_000;
    int busiest = 0;
    int sum = 0;
    for (int h = 0; h < 24; h++) {
        sum = sum + percent[h];
        if (percent[h] > percent[busiest]) {
            busiest = h;                            // the hour with the biggest share
        }
    }
    double average = perDay / 86400;                // a second, over the whole day
    double inBusiest = perDay * percent[busiest] / 100 / 3600; // a second, busiest hour
    System.out.println("shares add up to " + sum + " percent");
    System.out.printf("average over the day:   %.2f a second%n", average);
    System.out.printf("busiest hour (%d to %d): %.2f a second%n",
                      busiest, busiest + 1, inBusiest);
    System.out.printf("the busiest hour runs at %.2f times the average%n",
                      inBusiest / average);
}
```
```python ex=rate3
# a made-up day: the percent of the day's requests that fall in each hour
percent = [1, 1, 1, 1, 1, 2,  2, 3, 4, 5,  5, 5, 5, 5,
           5, 5, 5, 6,  7, 9, 9, 7,  4, 2]
per_day = 1_000_000
busiest = 0
for h in range(24):
    if percent[h] > percent[busiest]:
        busiest = h                                 # the hour with the biggest share
average = per_day / 86400                           # a second, over the whole day
in_busiest = per_day * percent[busiest] / 100 / 3600     # a second, busiest hour
print("shares add up to", sum(percent), "percent")
print(f"average over the day:   {average:.2f} a second")
print(f"busiest hour ({busiest} to {busiest + 1}): {in_busiest:.2f} a second")
print(f"the busiest hour runs at {in_busiest / average:.2f} times the average")
```

The busiest hour (7 to 8 in the evening) runs at 25 a second, which is 2.16 times the day's average of 11.57. Inside that hour some seconds are busier than others, and this program cannot see them. **When someone gives you a rate, ask: averaged over what?** Size a system for the busy window you care about, not for the average.

::: breaks
**When the rate is not steady.** The law still holds for the total: add up rate × time piece by piece, here hour by hour. What breaks is the shortcut of using one average. The average over a day hides the hour, and the average over an hour hides the second. Law 3 shows the same thing in miniature: clumps of arrivals have the same average as steady arrivals and a very different peak.
:::

::: try
**Change one number.** In the copy program make the link 10 gigabits (10,000 megabits). The answer should be about 0.44 hours, 1,600 seconds, a little under 27 minutes. Then give the last program a shape of your own day: keep the 24 shares adding up to 100 and watch how the busiest-hour ratio moves.
:::

::: later
**Where this comes back.** Law 3 multiplies a rate by a time to count what is inside a system. Law 4 asks what happens as the rate nears the speed of the worker. Part 3 starts its ladder by working out how many users one machine's disk can hold, which is this law again: data per user × number of users against the size of the disk.
:::

::: keep
**Keep:** a day is 86,400 seconds; a million a day is about 12 a second; a 30-day month is about 2.6 million seconds and a year about 31.5 million (π × 10 million); a byte is 8 bits, so a gigabit a second is 125 megabytes a second. **Derive:** any one of amount, rate and time from the other two; copy times; the busiest-hour rate from the shape of a day. **Watch:** the unit on every number, and the window a rate was averaged over.
:::

```python ex=rate-check hidden
import math

# every number the sentences of Law 1 quote, worked out again
ok = True
ok = ok and 24 * 60 * 60 == 86400 and 30 * 86400 == 2592000 and 365 * 86400 == 31536000
ok = ok and round(1_000_000 / 86400, 1) == 11.6 and round(1_000_000 / 86400, 2) == 11.57
ok = ok and round(1e9 / 86400) == 11574
ok = ok and round(86400 / 1000) == 86          # one every 86 seconds: a minute and a half
ok = ok and abs(10 + 10 / 6 - 11.67) < 0.01 and abs(1_200_000 - 1_200_000 / 7 - 1_028_571) < 1
ok = ok and 12 * 86400 == 1036800
ok = ok and abs(math.pi * 1e7 - 31_415_927) < 1 and round((1 - math.pi * 1e7 / 31536000) * 100, 1) == 0.4
ok = ok and [round((1.024 ** k - 1) * 100, 1) for k in (1, 2, 4)] == [2.4, 4.9, 10.0]
ok = ok and 2_000_000 / 125 == 16000 and round(16000 / 3600, 1) == 4.4
ok = ok and round(2_000_000 / 1250) == 1600 and round(1600 / 60, 1) == 26.7
ok = ok and round(0.8 / 1.77, 2) == 0.45 and round(1.77 / 0.8, 1) == 2.2
ok = ok and round(1000 / 8) == 125
print("OK" if ok else "WRONG")
```

::: answer
**(b), about 12.** A day is 86,400 seconds, a little under 100,000, so a million a day is a little over ten a second. The row for a million a day in the first output prints 11.57 a second. The row for a billion a day prints 11574.07, and one a second comes to 86,400 a day. The seconds in a day are the first number of this book to keep.

In symbols: 1 day = 24 × 60 × 60 = 86,400 seconds, and 1,000,000 ÷ 86,400 ≈ 11.6.
:::

@@axiom 2 distance "Distance costs time" Q02 "A signal takes time to travel, and no software can shorten the road."

::: guess title="Can tuning beat the road?"
A team lead says: "Once we tune the code, our server in New York will answer a user in London in under 30 milliseconds, there and back." The two cities are 5,570 km apart along the Earth's surface.

(a) True or false? <span class="blank">&nbsp;</span><br>
(b) What is the least that the round trip could ever take, through glass fibre, in milliseconds? <span class="blank">&nbsp;</span>
:::

**What it is.** Nothing travels faster than light, and light inside a glass fibre is slower than light in empty space: about 200 kilometres every millisecond. A request has to get there, and the answer has to come back. So a round trip between two places D kilometres apart takes **about D ÷ 100 milliseconds at the very best**, through glass. No cleverness in the software changes this. Only moving the two ends closer can.

In symbols: one way takes about D ÷ 200 ms at best, and there and back about 2 × D ÷ 200 = D ÷ 100 ms. For D = 1,000 km that is 10 ms.

@@fig ruler Dallas-Chicago=1290 New_York-London=5570 New_York-Tokyo=10850 Sydney-London=16990 | The ruler of this law: 1 ms of round trip for every 100 km. The marks are straight-line distances between city centres. Real cables bend and real routers add delay, so real times are longer.

::: fact src=corning-smf28
**Where the 200 comes from.** Light in empty space covers 299,792 km a second, about 300 km a millisecond. Glass slows it by a number called the *group index*. The maker's data sheet for a widely used long-distance fibre gives about 1.468 at the two wavelengths it lists. So light in that fibre covers 299,792 ÷ 1.468 ≈ 204 km a millisecond. This book rounds to 200 so that 100 km is 1 ms. The rounding makes each time about 2% longer than a perfectly straight fibre would give, and real routes are longer than the straight line by far more than that, so the rounded number still works as a floor in practice.
:::

```java ex=dist1
static final double FIBRE_KM_PER_MS = 200;        // light in glass fibre, rounded

static double roundTripMs(double km) {
    return 2 * km / FIBRE_KM_PER_MS;              // there and back, at the very least
}

public static void main(String[] args) {
    String[] pair = {"Dallas to Chicago", "New York to London",
                     "New York to Tokyo", "Sydney to London"};
    double[] km = {1290, 5570, 10850, 16990};     // straight lines over the Earth
    double budget = 100;                          // one page may take 100 ms in all
    System.out.println("pair                 distance  round trip  trips in 100 ms");
    for (int i = 0; i < pair.length; i++) {
        double floor = roundTripMs(km[i]);
        int fit = (int) (budget / floor);         // whole round trips that fit
        System.out.printf("%-19s %6.0f km %8.1f ms   %d%n", pair[i], km[i], floor, fit);
    }
}
```
```python ex=dist1
FIBRE_KM_PER_MS = 200                       # light in glass fibre, rounded

def round_trip_ms(km):
    return 2 * km / FIBRE_KM_PER_MS         # there and back, at the very least

pair = ["Dallas to Chicago", "New York to London",
        "New York to Tokyo", "Sydney to London"]
km = [1290, 5570, 10850, 16990]             # straight lines over the Earth
budget = 100                                # one page may take 100 ms in all
print("pair                 distance  round trip  trips in 100 ms")
for i in range(len(pair)):
    floor = round_trip_ms(km[i])
    fit = int(budget / floor)               # whole round trips that fit
    print(f"{pair[i]:<19} {km[i]:6.0f} km {floor:8.1f} ms   {fit}")
```

The third column is the **fibre floor**: about the best that any software, any money and any luck could do through glass. New York to London cannot be faster than about 56 ms. The last column turns the floor into a budget: how many round trips, **one after another**, fit in 100 ms? Seven to a city 1,290 km away. One to London. None to Tokyo or Sydney, where a single round trip is already over budget.

In symbols: k round trips one after another take about k × D ÷ 100 ms at best. Five of them to a server 16,990 km away take about 5 × 169.9 = 849.5 ms, nearly a second before any server has done any work.

That is why systems keep copies of their data near their users, and why a protocol that chats back and forth is cheap inside one building and ruinous across an ocean.

::: peek
**Waiting in a row, or waiting together.** The k round trips above depend on one another: each waits for the one before it. Requests that do not depend on each other can be sent together, and then you wait for the slowest, not for the sum. [[ax:fanout|Law 7]] and [[ax:amdahl|Law 8]] work out what that does to speed.
:::

::: story label=documented src=hopper-nmah,hopper-talk
**The wire called a nanosecond.** The computing pioneer and US Navy rear admiral Grace Hopper handed out pieces of wire about 30 cm (11.8 inches) long. Each stood for the farthest that an electrical signal can travel in one nanosecond, a billionth of a second. The Smithsonian, which keeps a bundle of about a hundred of them, says she began giving them out in the late 1960s to show that smaller parts make faster computers. Video clips of her holding up the wire and explaining it are still easy to find.
:::

In symbols: 299,792,458 m/s × 0.000000001 s ≈ 0.30 m. Light covers 30 cm in a nanosecond, 300 km in a millisecond, and in glass about two thirds of that.

::: breaks
**Short distances, long routes, other media.** Inside one building the floor is a few microseconds, and switches and software add far more, so this law says almost nothing there. Between cities, real cables bend around coasts and roads and every router adds delay, so a real round trip is longer than the floor. And radio is not glass: radio waves in air travel at nearly the speed of light in empty space, about one and a half times as fast as light in fibre, so a radio link can beat a fibre of the same length.
:::

::: try
**Your own pair.** Put your own two places into the program: look up the distance in kilometres, divide by 100, and see how many round trips fit in 100 ms. Then ask the same question about a service you use every day and where its servers might be.
:::

::: later
**Where this comes back.** The ladder in Part 3 has a step called "A second Region": it exists because of this law. [[ax:silence|Law 10]] asks what a machine can know about a far-away machine that it cannot hear from, and [[ax:clocks|Law 11]] shows that two far-away machines cannot even share the time. Both start from the floor you just computed.
:::

::: keep
**Keep:** 100 km costs 1 ms of round trip, so 1,000 km costs 10 ms, 10,000 km costs 100 ms, and the far side of the Earth (about 20,000 km) costs about 200 ms at best. Light covers 30 cm in a nanosecond, 300 km in a millisecond, and about two thirds of that in glass. **Derive:** the floor for any pair of places from the distance; how many dependent round trips fit in a time budget. **Watch:** it is a best case for glass, not a forecast; and it counts round trips, so a protocol that talks k times pays k times.
:::

```python ex=dist-check hidden
import math

# the straight-line distances in the book, checked against city-centre coordinates
cities = {"Dallas": (32.78, -96.80), "Chicago": (41.88, -87.63), "New York": (40.71, -74.01),
          "London": (51.51, -0.13), "Tokyo": (35.68, 139.69), "Sydney": (-33.87, 151.21)}

def straight_line(a, b):                        # along the surface of a sphere
    (la1, lo1), (la2, lo2) = cities[a], cities[b]
    p1, p2 = math.radians(la1), math.radians(la2)
    h = math.sin((p2 - p1) / 2) ** 2
    h += math.cos(p1) * math.cos(p2) * math.sin(math.radians(lo2 - lo1) / 2) ** 2
    return 2 * 6371.0 * math.asin(math.sqrt(h))

ok = True
for a, b, km in [("Dallas", "Chicago", 1290), ("New York", "London", 5570),
                 ("New York", "Tokyo", 10850), ("Sydney", "London", 16990)]:
    ok = ok and abs(straight_line(a, b) - km) <= 10
ok = ok and round(299792 / 1.468) == 204218 and round(2 * 10000 / 200) == 100
ok = ok and round(200 / 204.218, 2) == 0.98          # 200 against the exact 204: about 2 percent
ok = ok and round(5 * 169.9, 1) == 849.5 and abs(299792458 * 1e-9 - 0.2998) < 0.0001
ok = ok and int(100 / 12.9) == 7 and int(100 / 55.7) == 1
ok = ok and int(100 / 108.5) == 0 and int(100 / 169.9) == 0
ok = ok and round(299700 / 204190, 1) == 1.5          # radio in air against light in glass
print("OK" if ok else "WRONG")
```

::: answer
**(a) False. (b) About 55.7 ms.** Light in glass covers about 200 km in each millisecond, so the road alone takes 5,570 ÷ 200 = 27.85 ms each way, and a request needs there and back. The first table has the row for New York to London: a round trip of 55.7 ms at the very best, with room for only 1 trip in 100 ms. Tuning code cannot shorten a road. Only a server closer to the user can: Dallas to Chicago, at 1,290 km, prints 12.9 ms.

In symbols: round trip = 2 × D ÷ 200 = 2 × 5,570 ÷ 200 = 55.7 ms.
:::

@@axiom 3 little "Little's law" Q03 "On average, how many are inside = how fast they arrive × how long each stays."

::: guess title="Average or peak?"
200 requests arrive each second, and each spends 50 milliseconds inside the service.

(a) On average, how many are inside at the same moment? <span class="blank">&nbsp;</span><br>
(b) Now the same 200 a second arrive in clumps, 100 at once every half second. What is the most that are ever inside at one moment? <span class="blank">&nbsp;</span>
:::

**What it is.** Draw a box around anything that things enter, stay in for a while and then leave: a shop, a queue of jobs, a pool of database connections, a whole web service. Count how many things arrive each second, on average. Call that **λ**, "lambda". Count how long one thing stays inside, on average. Call that **W**. Then, as long as the box does not fill up for ever, the average number inside, **L**, is set by those two numbers: it is λ × W.

In symbols: L = λ × W. For example, 200 requests arrive each second and each stays 0.05 s: L = 200 × 0.05 = 10 inside.

@@fig inbox 2 5 minute minutes | A shop sees 2 customers arrive each minute, and each stays 5 minutes. Look at the shop at any moment: on average 10 people are inside.

This is [[ax:rate|Law 1]] applied to a box. The amount is "how many are inside", the rate is how fast things arrive, the time is how long each one stays. The same cover-up triangle shows the three forms.

@@fig triangle L λ W | The triangle of Law 1 again. Cover L and λ × W is left. Cover W and L ÷ λ is left.

**Why it is worth a law.** First, it sizes pools. The number of threads, connections or workers a service needs is its arrival rate times the time each request holds one. Second, it lets you read a dashboard: any two of rate, delay and number in flight give the third. Third, the box can be drawn anywhere. Draw it round the whole service, or only the waiting line, or only the workers: the law holds for each box, with its own λ, W and L.

And the surprise: the law needs nothing about *how* things arrive or *in which order* they are served. They can come evenly, at random or in clumps. The program below shows it.

::: fact src=openjdk-random
**One rule for both languages.** A Java `Random` and a Python `random.Random` use different rules, so the same seed gives different numbers in the two languages. To make Java and Python print the same numbers, this book writes out one small rule in both: multiply the state by a big number, add 11, keep the low 48 bits, and read the top 32 bits as a fraction. The multiplier and the 11 are the ones that Java's own `Random` is documented to use. The *Algorithms* book explains it in its maths shelf (cards M7 and M14). The fixed starting state, 12345, makes every run print the same numbers.
:::

::: logic
**Random waits.** Requests that arrive independently of one another, like phone calls, leave gaps that are mostly short and now and then long. For such arrivals the chance that a gap lasts longer than t is e<sup>−t/m</sup>, where m is the average gap. A gap with average m can be made from a random fraction u (from 0 up to, not including, 1) as −m × ln(1 − u). The `ln` only bends an even spread of fractions into this shape.
:::

In symbols: the chance that a gap is longer than t is e<sup>−t/m</sup>; a gap made from u is −m × ln(1 − u); the average of many such gaps is m.

The program is a clock-watcher. It makes 20,000 requests that arrive in three different styles (evenly, at random, and in clumps of 100), gives each a random stay with an average of 50 ms, and then walks along the timeline event by event. At each event someone either arrives (the count goes up) or leaves (the count goes down). Between two events the count does not change, so the program adds *count × time since the last event* to a running total. At the end, the total divided by the length of the whole run is the average number inside, **watched** directly.

::: newjava
`Arrays.sort(a)` puts the numbers of array `a` in order, smallest first; it needs `import java.util.Arrays;`. Python: `a.sort()`. `s.equals(t)` asks whether two texts are the same; Python writes `s == t`. `c ? x : y` means "x if c is true, otherwise y"; Python writes `x if c else y`. `Math.max(a, b)` is the bigger of two; Python `max(a, b)`.
:::

```java ex=little1
import java.util.Arrays;

//@borrow generator

static double[] arrivals(String style, int n, double rate) {
    double[] when = new double[n];
    double clock = 0;
    for (int i = 0; i < n; i++) {
        if (style.equals("steady")) {
            clock += 1 / rate;                      // the same gap every time
        } else if (style.equals("random")) {
            clock += nextGap(1 / rate);             // random gaps, same average
        } else if (i % 100 == 0) {
            clock += 100 / rate;                    // clumps: 100 arrive together
        }
        when[i] = clock;
    }
    return when;
}

static void watch(String style, double[] in, double meanStay) {
    int n = in.length;
    double[] out = new double[n];
    double stayTotal = 0;
    for (int i = 0; i < n; i++) {
        double stay = nextGap(meanStay);            // each request stays a random time
        out[i] = in[i] + stay;
        stayTotal += stay;
    }
    Arrays.sort(out);                               // leave times, earliest first

    double area = 0;                                // (how many inside) x (seconds)
    int inside = 0;
    int most = 0;
    double last = 0;
    int a = 0;                                      // next arrival
    int d = 0;                                      // next departure
    while (d < n) {
        boolean arrival = a < n && in[a] < out[d];  // which event comes first?
        double now = arrival ? in[a] : out[d];
        area += inside * (now - last);              // the count held steady until now
        last = now;
        if (arrival) {
            inside++;
            a++;
            most = Math.max(most, inside);
        } else {
            inside--;
            d++;
        }
    }
    double lambda = n / last;                       // arrivals a second over the run
    double w = stayTotal / n;                       // average stay
    System.out.printf("%-7s %8.2f %8.4f %10.4f %11.4f %6d%n",
                      style, lambda, w, area / last, lambda * w, most);
}

public static void main(String[] args) {
    int n = 20000;
    double rate = 200;                              // 200 requests arrive a second
    double meanStay = 0.050;                        // each stays 50 ms, on average
    System.out.printf("%-7s %8s %8s %10s %11s %6s%n",
                      "style", "rate/s", "stay s", "L watched", "rate x stay", "most");
    for (String style : new String[]{"steady", "random", "bursty"}) {
        watch(style, arrivals(style, n, rate), meanStay);
    }
}
```
```python ex=little1
import math

#@borrow generator

def arrivals(style, n, rate):
    when = []
    clock = 0
    for i in range(n):
        if style == "steady":
            clock += 1 / rate                       # the same gap every time
        elif style == "random":
            clock += next_gap(1 / rate)             # random gaps, same average
        elif i % 100 == 0:
            clock += 100 / rate                     # clumps: 100 arrive together
        when.append(clock)
    return when

def watch(style, came, mean_stay):
    n = len(came)
    left = []
    stay_total = 0
    for i in range(n):
        stay = next_gap(mean_stay)                  # each request stays a random time
        left.append(came[i] + stay)
        stay_total += stay
    left.sort()                                     # leave times, earliest first

    area = 0                                        # (how many inside) x (seconds)
    inside = 0
    most = 0
    last = 0
    a = 0                                           # next arrival
    d = 0                                           # next departure
    while d < n:
        arrival = a < n and came[a] < left[d]       # which event comes first?
        now = came[a] if arrival else left[d]
        area += inside * (now - last)               # the count held steady until now
        last = now
        if arrival:
            inside += 1
            a += 1
            most = max(most, inside)
        else:
            inside -= 1
            d += 1
    lam = n / last                                  # arrivals a second over the run
    w = stay_total / n                              # average stay
    print(f"{style:<7} {lam:8.2f} {w:8.4f} {area / last:10.4f} "
          f"{lam * w:11.4f} {most:6d}")

n = 20000
rate = 200                                          # 200 requests arrive a second
mean_stay = 0.050                                   # each stays 50 ms, on average
print("%-7s %8s %8s %10s %11s %6s"
      % ("style", "rate/s", "stay s", "L watched", "rate x stay", "most"))
for style in ["steady", "random", "bursty"]:
    watch(style, arrivals(style, n, rate), mean_stay)
```

Read the fourth and fifth columns. **"L watched" and "rate × stay" agree to four decimals in every row.** The first came from watching the clock, the second from the law, and the law never saw the arrival pattern. (The measured rate comes out a little under 200. In the steady and bursty rows that is because the run ends when the last request leaves. In the random row the 20,000 random gaps happened to add up to a little over 100 seconds.) The average is about 10 inside whatever the style, just as 200 × 0.05 says.

This is not luck or rounding. Every request adds its own stay to the total *count × time*, and the walk along the timeline adds up the same total in another order. The two totals are one number, counted by requests or counted by moments.

In symbols: let T be the length of the run and n the number of requests. Then L = (Σ of the stays) ÷ T, because that sum is the area under the count. Also λ = n ÷ T and W = (Σ of the stays) ÷ n. So λ × W = (n ÷ T) × ((Σ of the stays) ÷ n) = (Σ of the stays) ÷ T = L.

Now the last column. **The averages are the same and the peaks are not:** 19 inside at once for steady arrivals, 26 for random ones, 101 for clumps. A pool sized for the average of 10 would turn away or delay most of a clump. The law gives the average; the peak is a separate matter, and Law 4 shows what happens when the peak meets a worker that is nearly full.

The next program turns the law into a sizing table: requests inside = rate × time inside.

```java ex=little2
public static void main(String[] args) {
    double[] rates = {100, 1000, 10000};            // requests a second
    double[] seconds = {0.005, 0.05, 0.5};          // time inside: 5 ms, 50 ms, 500 ms
    System.out.println("requests/s      5 ms     50 ms    500 ms   (requests inside)");
    for (double r : rates) {
        System.out.printf("%10.0f", r);
        for (double s : seconds) {
            System.out.printf("%10.1f", r * s);     // L = rate x time
        }
        System.out.println();
    }
    double pool = 100;                              // a pool of 100 workers
    System.out.printf("a pool of %.0f at 50 ms carries at most %.0f a second%n",
                      pool, pool / 0.050);
    System.out.printf("the same pool at 500 ms carries at most %.0f a second%n",
                      pool / 0.5);
}
```
```python ex=little2
rates = [100, 1000, 10000]                          # requests a second
seconds = [0.005, 0.05, 0.5]                        # time inside: 5 ms, 50 ms, 500 ms
print("requests/s      5 ms     50 ms    500 ms   (requests inside)")
for r in rates:
    row = f"{r:10.0f}"
    for s in seconds:
        row += f"{r * s:10.1f}"                     # L = rate x time
    print(row)
pool = 100                                          # a pool of 100 workers
print(f"a pool of {pool} at 50 ms carries at most {pool / 0.050:.0f} a second")
print(f"the same pool at 500 ms carries at most {pool / 0.5:.0f} a second")
```

The table is the whole skill. 10,000 requests a second that each take 50 ms keep 500 requests inside at once, so a service built from workers that each take one request at a time needs about 500 of them, and more for the peaks. The last two lines turn the law round: a fixed pool caps the rate at pool ÷ time. When a dependency slows down tenfold, the same pool carries a tenth of the traffic. **A slow dependency is a cut in throughput.**

In symbols: rate ≤ pool ÷ time. For a pool of 100: 100 ÷ 0.05 = 2,000 a second, and 100 ÷ 0.5 = 200 a second.

::: story label=documented src=little61,little11
**A rule that waited for its proof.** Before 1961 the rule L = λW appeared in queueing work with arguments that were only heuristic. In 1961 John D. C. Little published a proof that it holds whenever the three averages are finite and the system is in a steady state, and the formula has carried his name ever since. Fifty years later he looked back and described a version for any stretch of time that starts and ends with the box empty, which is the kind of run the clock-watcher makes. In that version the law holds exactly, with no assumption about how things arrive or in what order they are served.
:::

::: breaks
**When the law stops applying.** (1) If work arrives faster than it leaves, the count grows for ever and there is no average to speak of; Law 4 shows how that happens. (2) L, λ and W must describe the same box and the same things. A request turned away at the door never enters, so it belongs in neither λ nor W; a retry is a new arrival each time. (3) It is a law of averages. It says nothing about the spread, and the "most" column differs by a factor of five between rows that agree on L.
:::

::: try
**Change the stay.** Make `meanStay` 0.5 seconds. L should become 100 in every row, and the peaks should grow. Then change the rate to 2,000 and see that λ × W is still the number the clock-watcher finds.
:::

::: later
**Where this comes back.** Law 4 puts one worker behind arrivals like these, and uses the same random waits. Part 3 sizes the pools of a growing service with this law. Part 5 (optional) uses it for the number of requests an AI model has in flight.
:::

::: keep
**Keep:** L = λ × W: on average, the number inside is the arrival rate times the time each one stays. Draw the box where you like. **Derive:** pool size = rate × time; the highest rate a pool can carry = pool ÷ time; the time inside = number inside ÷ rate. **Watch:** it gives the average, not the peak; count the same things on both sides; the system must be stable.
:::

```python ex=little-check hidden
import math

#@borrow generator

# the identity L = rate x stay on random traces of every size, with random stays
ok = True
for trial in range(30):
    n = 50 + 37 * trial
    came = []
    clock = 0
    for i in range(n):
        clock += next_gap(0.01 + 0.002 * (trial % 5))
        came.append(clock)
    stays = [next_gap(0.02 + 0.003 * (trial % 7)) for i in range(n)]
    events = sorted([(came[i], 1) for i in range(n)] + [(came[i] + stays[i], -1) for i in range(n)])
    inside, last, area = 0, 0.0, 0.0
    for t, step in events:
        area += inside * (t - last)
        last = t
        inside += step
    window = last
    ok = ok and inside == 0
    ok = ok and abs(area / window - (n / window) * (sum(stays) / n)) < 1e-9
ok = ok and 200 * 0.05 == 10 and 100 / 0.050 == 2000 and 100 / 0.5 == 200
ok = ok and 10000 * 0.05 == 500 and 2 * 5 == 10
print("OK" if ok else "WRONG")
```

::: answer
**(a) 10. (b) About 100.** The average depends only on the rate and the stay, whatever the pattern of arrival: 200 × 0.05 = 10. The first table prints about 10 inside for all three styles of arrival, in the column "L watched": 10.08, 9.87 and 10.10. But the most inside at one moment depends a great deal on the pattern: 19 for the steady style, 26 for the random one, and 101 for the bursty one. A pool has to be sized for the peak and not for the average.

In symbols: L = λ × W = 200 × 0.05 = 10. A clump of 100 that arrives together is all inside together.
:::

@@axiom 4 queue "Queues explode near full load" Q04 "Near 100 percent busy the wait has no limit: the last slice of capacity is the dearest."

::: guess title="How long in line?"
One worker is busy 9 minutes in every 10. Requests arrive at random, and each takes 1 minute of work on average. How many minutes does an average request wait in line before work on it starts? Write your number: <span class="blank">&nbsp;</span>
:::

**What it is.** One worker (a till, a thread, a disk) serves one request at a time. Requests arrive at random, and when the worker is busy they wait in a line. As the worker gets busier, the line does not grow in step. It grows faster and faster, and the last bit of spare capacity is the most expensive.

How busy a worker is has a name, the **utilisation**, written ρ ("rho"). It is the share of time the worker has something to do: the arrival rate times the average work per request.

In symbols: ρ = λ × (average work) = λ ÷ μ, where μ ("mu") is how many requests the worker finishes each second when it never runs dry. For example 9 arrivals a minute, each needing 6 seconds of work, give ρ = 9 × 6 ÷ 60 = 0.9.

For one worker, random arrivals and random work, the long-run averages are simple. Measure time in units of the average work. A request spends 1 ÷ (1 − ρ) units in the system, and all but one of them is spent in the line.

In symbols: time in the system = 1 ÷ (1 − ρ) work times, and wait in line = ρ ÷ (1 − ρ) work times. For example ρ = 0.9: 1 ÷ 0.1 = 10 work times in the system, of which 0.9 ÷ 0.1 = 9 are spent waiting.

@@fig qcurve | A request takes 2 work times at 50% busy, 5 at 80%, 10 at 90% and 20 at 95%. At 100% the curve has no end.

The program needs no list of events this time. When customer k is being served and the next one arrives after a gap, the next one finds whatever is left of the work ahead of it: customer k's wait plus customer k's work, minus the gap. If that is below zero the worker had a rest and the next one waits nothing.

In symbols: wait(k + 1) = max(0, wait(k) + work(k) − gap(k)).

The program runs a million customers through such a line at four levels of busyness. It does it twice: once with random work (average 1) and once with the same work, exactly 1, every time. Next to each result it prints what the formula says.

```java ex=queue1
//@borrow generator

// one worker, customers served in order; the average work is 1 time unit
static double meanWait(double busy, boolean randomWork, int n) {
    double wait = 0;                           // this customer's wait in line
    double total = 0;
    for (int k = 0; k < n; k++) {
        total += wait;
        double work = randomWork ? nextGap(1) : 1;   // work for this customer
        double gap = nextGap(1 / busy);        // time until the next one arrives
        wait = Math.max(0, wait + work - gap); // what is still ahead of the next
    }
    return total / n;
}

public static void main(String[] args) {
    int n = 1000000;
    double[] busy = {0.5, 0.8, 0.9, 0.95};
    System.out.println("       random work        same work");
    System.out.println("busy      run  formula      run  formula");
    for (double b : busy) {
        double random = meanWait(b, true, n);
        double same = meanWait(b, false, n);
        System.out.printf("%3.0f%%%9.2f%9.2f%9.2f%9.2f%n",
                          100 * b, random, b / (1 - b), same, b / (2 * (1 - b)));
    }
}
```
```python ex=queue1
import math

#@borrow generator

# one worker, customers served in order; the average work is 1 time unit
def mean_wait(busy, random_work, n):
    wait = 0                                   # this customer's wait in line
    total = 0
    for k in range(n):
        total += wait
        work = next_gap(1) if random_work else 1   # work for this customer
        gap = next_gap(1 / busy)               # time until the next one arrives
        wait = max(0, wait + work - gap)       # what is still ahead of the next
    return total / n

n = 1000000
print("       random work        same work")
print("busy      run  formula      run  formula")
for b in [0.5, 0.8, 0.9, 0.95]:
    rnd = mean_wait(b, True, n)
    same = mean_wait(b, False, n)
    print(f"{100 * b:3.0f}%{rnd:9.2f}{b / (1 - b):9.2f}"
          f"{same:9.2f}{b / (2 * (1 - b)):9.2f}")
```

Read the "random work" columns first. At 50% busy a request waits about 1 work time. At 80% it waits 4. At 90% it waits 9, which is the answer to the guess: nine times as long as the work itself, from a worker that is idle one minute in ten. The run and the formula agree to within about 1% on those three rows. At 95% the run is some 9% above the formula, and the formula says 19. A million customers is not enough at 95%: near full load the line drifts for a long time before it settles, so an average over a short run is unreliable exactly where you most want to trust it.

Now the "same work" columns. When every request takes exactly the same time, the formula says the wait in line is exactly **half** as long at every level, and the runs agree with it to within about 3%. The line still explodes as the worker fills up, but the variation in the work was costing half of the wait.

::: peek
**Variation in the work.** Call c the spread of the work times divided by their average. Random work as in this program has c = 1, and the same work every time has c = 0. Queueing theory says the wait in line is the random-work wait times (1 + c²) ÷ 2. The two sets of columns in the table, random work and same work, are its two ends. The book does not derive it, but a hidden check in this card runs a third case, work spread evenly between 0 and 2, and confirms the formula.
:::

In symbols: wait in line = ρ ÷ (1 − ρ) × (1 + c²) ÷ 2 work times. Random work: c = 1, factor 1. Same work every time: c = 0, factor ½. Work spread evenly between 0 and 2: c² = 1 ÷ 3, factor 2 ÷ 3.

The practical reading: cut the variation in work (split huge jobs, cap the size of a request) and the same worker keeps a shorter line.

**A rule for headroom.** Suppose you can accept a request taking at most m times its bare work time. Then ρ may be at most 1 − 1 ÷ m.

In symbols: 1 ÷ (1 − ρ) ≤ m is the same as ρ ≤ 1 − 1 ÷ m. For m = 2 that is 50%, for m = 3 it is 67%, for m = 5 it is 80%, for m = 10 it is 90%.

**Above 100%.** If work arrives faster than the worker can do it, no average exists. The line just grows. The next program follows the line ahead of the next customer at exactly 100% and at 110% busy.

```java ex=queue2
//@borrow generator

public static void main(String[] args) {
    int[] checkpoints = {1000, 10000, 100000, 1000000};
    double[] busy = {1.0, 1.1};                     // 100% and 110% busy
    System.out.println("line ahead of the next customer, after this many customers:");
    System.out.println("busy      1000     10000    100000   1000000");
    for (double b : busy) {
        double wait = 0;                            // the line ahead of the next one
        System.out.printf("%3.0f%%", 100 * b);
        int next = 0;
        for (int k = 1; k <= 1000000; k++) {
            double work = nextGap(1);               // work of customer k
            double gap = nextGap(1 / b);            // time until customer k + 1 arrives
            wait = Math.max(0, wait + work - gap);
            if (k == checkpoints[next]) {
                System.out.printf("%10.0f", wait);
                next++;
            }
        }
        System.out.println();
    }
}
```
```python ex=queue2
import math

#@borrow generator

checkpoints = [1000, 10000, 100000, 1000000]
print("line ahead of the next customer, after this many customers:")
print("busy      1000     10000    100000   1000000")
for b in [1.0, 1.1]:                                # 100% and 110% busy
    wait = 0                                        # the line ahead of the next one
    row = f"{100 * b:3.0f}%"
    nxt = 0
    for k in range(1, 1000001):
        work = next_gap(1)                          # work of customer k
        gap = next_gap(1 / b)                       # time until customer k + 1 arrives
        wait = max(0, wait + work - gap)
        if k == checkpoints[nxt]:
            row += f"{wait:10.0f}"
            nxt += 1
    print(row)
```

At 110% busy the line grows by about 0.09 work times for every customer, so after a million customers it is about 91,000 work times long, and no amount of waiting makes it settle. At exactly 100% the line also keeps growing, more slowly: each tenfold step in the number of customers multiplies it by 3 or 4 in this run. A line that can never go below zero, and has nothing pulling it back, drifts away. Either way there is nothing to average. A worker that is full needs less work, more workers, or a place to send the surplus.

In symbols: at 110% each customer adds 1 − 1 ÷ 1.1 ≈ 0.0909 work times to the line, and 1,000,000 × 0.0909 ≈ 91,000.

::: story label=documented src=erlang
**Telephone lines, not computers.** A telephone company has to decide how many circuits to install: too few and callers are turned away, too many and the equipment sits idle. The Danish mathematician A. K. Erlang joined the Copenhagen Telephone Company in 1908 and used probability to answer. His first paper on the subject came out in 1909, and a paper of 1917 gave formulas for lost calls and for waiting time that telephone companies went on to use. The unit of telephone traffic is named the erlang after him.
:::

In symbols: traffic in erlangs = λ × W, the call rate times the time each call holds a line. That is L of Law 3, the average number of lines busy. One erlang keeps one line busy all the time, which is utilisation 1 for one line.

::: breaks
**What the formulas assume.** One worker; arrivals at random; a line served in order; a run long enough to settle. If arrivals are clumpier than random (the third row of Law 3), the line is longer than the formulas say. Several workers sharing one line do better than the same total capacity cut into separate lines; this book does not work out by how much. Near full load a run must be very long before its average can be trusted, as the 95% row showed.
:::

::: try
**Settle the 95% row.** In the Java version change `n` to 10000000 and run it again. Does the gap at 95% shrink? Then try 99%. How long a run do you need there?
:::

::: later
**Where this comes back.** [[ax:fanout|Law 7]] asks how long the slowest of many calls takes, and the slow calls are often ones that waited in a line like this one. [[ax:amdahl|Law 8]] shows a shared lock or database as the one worker that everybody queues for. Part 3 gives the worker partners, and uses this law to ask how busy the survivors are when one of a group is lost. The rung "Survive partial failure" in Part 3 holds retries to a budget so that they do not make a busy worker busier, and Part 4 (planned) has a design called "a retry storm".
:::

::: keep
**Keep:** busy ρ = arrival rate × work per request. Time in the system = 1 ÷ (1 − ρ) work times: 2 at 50%, 5 at 80%, 10 at 90%, 20 at 95%, no end at 100%. Wait in line = ρ ÷ (1 − ρ): 9 work times at 90%. Headroom: to keep the slowdown under m, keep ρ under 1 − 1 ÷ m. **Derive:** these from the run and the recursion; the factor (1 + c²) ÷ 2 for uneven work. **Watch:** one worker and random arrivals assumed; clumps and uneven work make the line longer; above 100% it never settles; averages settle slowly near full load.
:::

```python ex=queue-check hidden
import math

#@borrow generator

def run(busy, work, n, pair=False):
    """Mean wait in line. work() gives one work time with average 1. With pair=True the
    customers come two at a time: the second follows the first at once."""
    wait = 0
    total = 0
    for k in range(n):
        total += wait
        w = work()
        if pair:
            gap = 0 if k % 2 == 0 else next_gap(2 / busy)
        else:
            gap = next_gap(1 / busy)
        wait = max(0, wait + w - gap)
    return total / n

ok = True
# the numbers the sentences quote
ok = ok and [round(1 / (1 - r), 2) for r in (0.5, 0.8, 0.9, 0.95)] == [2.0, 5.0, 10.0, 20.0]
ok = ok and [round(r / (1 - r), 2) for r in (0.5, 0.8, 0.9, 0.95)] == [1.0, 4.0, 9.0, 19.0]
ok = ok and round(9 * 6 / 60, 2) == 0.9
ok = ok and [round(1 - 1 / m, 2) for m in (2, 3, 5, 10)] == [0.5, 0.67, 0.8, 0.9]
ok = ok and round(1 - 1 / 1.1, 2) == 0.09 and round(1000000 * (1 - 1 / 1.1), -3) == 91000
# the factor (1 + c^2) / 2 with work spread evenly between 0 and 2: c^2 = 1/3, factor 2/3
random_wait = 0.8 / (1 - 0.8)
even = run(0.8, lambda: 2 * next_fraction(), 1000000)
ok = ok and abs(even - random_wait * 2 / 3) < 0.05 * random_wait * 2 / 3
# customers that come two at a time wait longer than random arrivals would
paired = run(0.8, lambda: next_gap(1), 1000000, pair=True)
ok = ok and paired > 1.2 * random_wait
print("OK" if ok else "WRONG")
```

::: answer
**9 minutes**, nine times as long as the work itself, from a worker that is idle one minute in ten. In the first table, the "random work" columns for 90% busy print 8.99 in the run and 9.00 by the formula. The rows above show how fast the wait grows: 1 minute at 50% busy, 4 at 80%, and 9 at 90%, which is more than twice the wait at 80%. At 95% the formula says 19.

In symbols: wait in line = ρ ÷ (1 − ρ) work times = 0.9 ÷ 0.1 = 9.
:::
