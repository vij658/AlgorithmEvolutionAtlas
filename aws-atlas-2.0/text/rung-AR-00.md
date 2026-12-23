<!-- V4 · 2026-12-23 02:56 CST -->
# AR-00 · One box

## How we got here

Nothing yet. The product is Notes: people post short notes with an optional photo, follow each other, and read a feed of what the people they follow wrote. On day one it has a handful of users and one person to look after it, and the right design is the plainest one that works: everything on one machine. The force that ends this design is data, not traffic, and the number comes below.

## The design

A phone or a browser finds the machine by name, which **B-dns** turns into an address; the answer can change later without anyone noticing, which leaves one door open for growth. The client sends a request and waits for the reply (**B-request-response**), and both sides agree how a value becomes bytes and where one message ends (**B-serialization-framing**). One program on the machine handles requests with a fixed pool of workers (**B-worker-pool**); workers that touch the same data take turns with locks and signals (**B-thread-coordination**), and the connections to the database are a small set that is lent out and handed back (**B-resource-pool**).

The program keeps its records in a database on the same machine (**B-record-store**) and its photos as files on the machine's own disk (**B-block-storage**). Who may post, delete or read a private note is decided by one rule: nothing is allowed unless a policy allows it (**B-identity-permission**). The bill is one line, one machine by the hour (**B-metered-bill**). Before any of it, **B-sizing** turned users and actions into rates and bytes.

That is the whole system. For the first thousand users it is the right one: nothing to coordinate, nothing to get out of step, one thing to look after.

## The numbers

These figures are assumptions of the walk, not facts about AWS. The machine, the habits of the users and the size of the photos are invented to be plausible, and anyone can change them and redo the sums. The checker recomputes each sum from the drills named here.

A daily user makes 100 calls a day: 96 reads (24 loads of the feed and 72 light reads) and 4 writes (one post and three reactions). The busiest moment runs at three times the average rate. The machine has 4 cores, planned to run only 60 percent busy so that waits stay short, which gives 2.4 core-seconds of work every second.

- The program costs 100 calls × 10 ms = 1.0 core-second per user per day, so one program server alone carries 4 × 0.6 × 86,400 / (3 × 1.0) = 69,120 users (DR-302).
- The database costs 24 × 12 ms + 72 × 1 ms + 4 × 4 ms = 0.376 core-seconds per user per day (DR-301); the feed loads are most of it.
- Both on the same four cores: 2.4 × 86,400 / (3 × 1.376) = 50,232 users (DR-303).
- The disk: each user posts once a day and three posts in ten carry a 2 MB photo, so 365 × 0.3 × 2 = 219 MB of photos a year, plus 0.4745 MB of rows. The disk holds 800,000 MB, so it is full at 800,000 / 219.47 = 3,645 users (DR-300).

The disk comes first, by a factor of nearly fourteen. At 3,645 users the processor uses about 7 percent of its planned budget and the disk has no room left.

What if: a photo of 1 MB (DR-364), or photos on one post in ten (DR-365).

## What breaks next

The first limit is a quantity, Q01: an amount divided by a rate is a time, and here the amount of photos fills 800 GB in about a year. The second is M02: durability is not availability, and this disk is also the only copy of every note and photo, so one failed disk or one lost machine takes everything with it. A bigger disk postpones the first and does nothing for the second. Both point to the next design, AR-01: keep the photos in storage built for bytes, put the database on its own machine with backups, and keep that machine off the public network.

## Alternatives and skips

- Buy a bigger disk. It is the cheapest move at 3,645 users and wins when the data will stay small for years; here every user adds 219 MB a year, so it buys one year.
- Stay on one box and back it up often. Right for an internal tool with a few hundred users that can lose a day of work; the design leaves this rung once losing a day costs more than a second machine.
- Start higher. A product that expects photos at the start, or a target of 99.9 percent from day one, begins at AR-01, and a bank or a game may begin higher still. That is why the walk is a ladder and not a rule.

## Referee

ArLadder recomputes these figures by a second route: it fills the disk day by day, searches for the largest crowd that the processor carries, and checks that the disk limit comes first.
