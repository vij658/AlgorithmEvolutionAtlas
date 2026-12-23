<!-- V3 · 2026-12-23 08:52 CST -->
# DS-059 · Clinic appointment booking

## The ask

Patients book 15-minute appointments at 3,000 clinics. Two patients must never get the same slot, and most bookings arrive in the first hour after the clinics open, when the phones ring and the website fills. The figures are invented and each is worked out; the clinics are taken to be in one time zone, the worst case.

- 3,000 clinics × 10 doctors × 32 slots a day (8 hours × 4) = 960,000 slots a day.
- 600,000 bookings a day, 60 percent in the first hour: 360,000 / 3,600 = 100 a second, and 300 in the opening minutes.
- A booking takes about 8 requests (search, pick, confirm): 300 × 8 = 2,400 requests a second at the peak.
- The rest of the day: 240,000 bookings over 9 hours, 7.4 a second.

DR-057 is the same kind of sum as step 2: the chance that no one else writes during the gap between read and write, e^(−rate × window).

## Version 1: one machine

One server runs the program and a table of slots. A patient asks for Dr Rao at 8:15, the program reads that the slot is free, then writes the booking. It works for one clinic. What breaks first is correctness, not speed: two patients who ask in the same instant both read "free" and both are booked.

## Then, one pressure at a time

### Step 1 · One row per slot

**Pressure.** 960,000 slots a day must be found by clinic, doctor and day without scanning a table.
**Block.** B-record-store: each slot is a row keyed by clinic, doctor and start time, with a version number, and an ordered index finds a doctor's day in a few page reads.
**Cost.** The index adds a write to each change, and the table is one machine, one failure domain.
**Next.** The row exists; two patients can still write it at once.

### Step 2 · Book only if the slot is still free

**Pressure.** A popular doctor's first slot draws 5 patients a second; with 0.1 s between reading "free" and writing, the chance someone else writes in between is 1 − e^(−5 × 0.1) = 39 percent.
**Block.** B-conditional-write: "book 8:15 for patient P only if the slot's version is still 3"; the store checks and writes in one step, and the loser gets a clear refusal and is offered the next free slot of that doctor.
**Cost.** On the busiest slots many attempts lose and are retried, and the screen must handle "just taken" gracefully.
**Next.** Correct on one server; 2,400 requests a second will not fit there.

### Step 3 · Many servers for the opening hour

**Pressure.** 2,400 requests a second against a server that handles 500, planned at 70 percent.
**Block.** B-stateless-fleet: ceil(2,400 / 350) = 7 identical servers; any server can take any request, because the only truth is the slot row and its version.
**Cost.** Seven servers all day would sit idle for nine hours at 7.4 bookings a second.
**Next.** The fleet should follow the morning.

### Step 4 · Grow before the clinics open

**Pressure.** Load jumps from 7.4 to 300 bookings a second in minutes, faster than new servers can start.
**Block.** B-autoscaling: a schedule grows the fleet to 7 at 7:45, before the opening; after 9:00 it shrinks slowly, by measured load, to a floor of 2 in each of two zones.
**Cost.** Fifteen idle minutes each morning, and a holiday on which the clinics open late is planned for by hand.
**Next.** Seven servers now open connections to one database.

### Step 5 · Share a few connections

**Pressure.** Each request makes 2 queries: 2,400 × 2 = 4,800 a second; if each server opens 200 connections, the database faces 1,400 and slows for all.
**Block.** B-resource-pool: connections held = 4,800 × 0.01 = 48 (10 ms a query, invented), so a pool of 8 per server, 56 in all, carries the peak with room.
**Cost.** If queries slow from 10 ms to 100 ms, the same rate needs 480 connections and patients wait for the pool; keep queries short.
**Next.** One database holds; the network of clinics is growing.

### Step 6 · Split slots by clinic

**Pressure.** Ten times the clinics means 3,000 bookings a second at the peak against a primary that takes 1,000.
**Block.** B-hash-partition: hash each clinic to one of ceil(3,000 / 700) = 5 stores; a booking touches one slot of one clinic, so each conditional write stays on one store.
**Cost.** A search across clinics, such as "any dermatologist nearby tomorrow", asks every store, and a clinic chain that runs many sites is still one key per site.
**Next.** Nothing more: no queue is needed because each booking is answered at once, and agreement is the slot's version.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| slots found by clinic, doctor and time | B-record-store | DynamoDB, or Aurora |
| never two patients in one slot | B-conditional-write | DynamoDB condition expression |
| capacity for the opening hour | B-stateless-fleet, B-autoscaling | EC2 Auto Scaling with a scheduled action |
| a bounded number of connections | B-resource-pool | RDS Proxy, if the store is Aurora |
| room for ten times the clinics | B-hash-partition | DynamoDB |

If a server fails at 8:00, the balancer stops sending to it and the other six carry about 2,400 requests a second at about 80 percent each, slower but working. If a store fails, its fifth of clinics cannot book until its copy takes over; the slot rows are never wrong, only briefly unreachable.

## Alternatives not taken

- Lock the doctor's whole day while a patient books: simple and safe, but at 5 patients a second for one doctor, everyone waits in line. It wins for a single small clinic.
- Hold the slot for 5 minutes while the patient fills a form: kinder for slow typists, but a hold-then-confirm needs expiry. It wins when booking needs many details.
- Spread clinics over several time zones' openings: a lower peak, but the business decides opening hours, not the design. It wins whenever it is true.

## The six lenses, one line each

- Operational excellence: watch refused bookings per doctor and the 99th percentile of the confirm step.
- Security: patients see only free or taken, never who booked; health details stay out of the slot row.
- Reliability: correctness rests on one conditional write, not on servers agreeing.
- Performance efficiency: seven servers for the morning, four for the rest of the day.
- Cost optimization: 7 × 1.5 + 4 × 22.5 = 100.5 server-hours a day instead of 7 × 24 = 168, 40 percent fewer.
- Sustainability: release unbooked slots' cache entries at the end of each day.

## Referee

D04SameOrder checks that a store applying writes in one order gives every reader one history, which is what makes the version check final. Q03Little checks that the number inside equals rate times time, which gives the 48 connections. The contention, server and store counts are proposed: sums.
