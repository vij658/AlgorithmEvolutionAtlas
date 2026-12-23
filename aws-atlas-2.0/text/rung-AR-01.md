<!-- V2 · 2026-12-23 10:07 CST -->
# AR-01 · Two tiers and an object store

## How we got here

At 3,645 users the disk of the one box fills, and that disk is also the only copy of every note and photo. The photos are the cause: 219 MB a year for each user. So the first move is to take the bytes out of the machine, and the second is to stop trusting one machine with the only copy. The force that comes next is availability: Notes now has people who notice when it is down, and the business sets a target of 99.9 percent a month from 10,000 users.

## The design

Photos go to an object store (**B-object-storage**): whole objects, stored and fetched by name, with the program keeping only the name in a row. On AWS this is S3, whose stated design targets are eleven nines of durability and four nines of availability (F002). The two numbers answer different questions: the photo is almost never lost, yet four nines of availability still allow 0.0001 × 525,600 = 52.56 minutes a year when it cannot be reached. When users repost the same picture, naming each photo by a hash of its bytes (**B-content-dedup**) stores an identical photo once. The price is a hash on every upload and a rule for deleting something that two users share.

The database moves to its own machine, so it can be sized for its job and kept apart from the program. Its data is copied on a schedule and the copies are proved by restoring one (**B-backup-restore**): a backup that was never restored is a guess. A backup protects durability. It does nothing for availability, because restoring takes time.

Two machines now talk over a network, so the network gets a boundary (**B-network-boundary**): the database has no public address, and only the program machine may reach it. On AWS that is a private network with its own address ranges (F735). Each part receives only the access it needs and every use is recorded (**B-least-privilege**), and the data and its keys are kept apart, with the keys under their own audited control (**B-encryption-keys**). AWS secures the facility; what is inside, such as the data, the access rules and who may use the keys, stays the owner's job (F003).

## The numbers

These figures are assumptions of the walk, not facts about AWS: every machine and every volume is taken as 99.9 percent available, and the target is a business choice. A request now needs the program machine, the database machine and its volume, all at once, so the availabilities multiply (DR-304): 0.999 × 0.999 × 0.999 = 0.997003.

A month is 43,800 minutes. The design is down (1 − 0.997003) × 43,800 = 131.3 minutes a month (DR-305), about 2.2 hours, while a 99.9 percent target allows 43.8 minutes (DR-306). It misses by a factor of three, and the split made things a little worse, not better: the old box was 0.998001 and was also over budget, at 87.6 minutes a month. The target arrives at 10,000 users, so this is where the design ends.

The processor is not the problem yet. The program machine carries 69,120 users and the database 183,829, as computed on AR-00 and AR-02.

## What breaks next

Q05 says a request that needs every part is up only when all parts are up, so more parts in series means less availability, and D01 says that at scale some part is always failing. No better machine fixes this: the answer is a second copy of each part. That is AR-02, a pair of program servers behind a balancer and a standby for the database. The new trouble is deciding which copy answers, keeping state out of the program servers, and the fact that one database is still the part every server asks.

## Alternatives and skips

- Keep the photos on the box and buy a bigger disk. A 2 TB disk holds about 9,000 users for a year, so it only moves the wall a little, and the single copy remains.
- Use a managed database service. The machine is still a part in the chain; the provider takes over backups and patching, but the arithmetic of the series stays.
- Skip this rung. A product that starts with a 99.9 percent target, such as a bank, begins at AR-02 with the copies, and puts the object store and the boundary in at the same time.

## Referee

ArLadder lists every up and down state of the three parts and finds the same 0.997003, so the product rule and the listing agree, and it shows the series is worse than one box.
