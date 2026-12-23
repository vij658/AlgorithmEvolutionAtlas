<!-- V4 · 2026-12-23 08:41 CST -->
# DS-034 · Hotel reservations

## The ask

Let guests book hotel rooms for ranges of nights and never sell the same room for the same night twice. The figures are invented and each is worked out.

- 5,000 hotels with 10 room types each, sold a year ahead: 5,000 × 10 × 365 = 18,250,000 room-type nights to track.
- 2,000 searches a second and 20 booking attempts a second at the peak; a stay averages 3 nights.
- On the night a popular hotel opens its New Year dates, 10 guests a second try for the same room type.
- A guest takes up to 10 minutes to pay; no room may be double sold, and a guest charged must have a room.

DR-154 is the same sum: chance another booking lands inside a 0.05-second window = 100 × (1 − e^(−10 × 0.05)) = 39 percent.

## Version 1: one machine

One database with a bookings table. To book, the program asks whether any booking overlaps the chosen nights, and if none does it inserts one. It works for a guesthouse. What breaks first is correctness, not load: two guests ask at the same moment, both see the room free, and both get it.

## Then, one pressure at a time

### Step 1 · Count rooms per night

**Pressure.** Asking "does any booking overlap these dates?" scans bookings and checks ranges, and two such checks can run side by side.
**Block.** B-record-store: one record per hotel, room type and night, holding how many rooms are left. A stay of 3 nights touches exactly 3 records, found by key; a search for a week reads a short ordered range of 7 records, so 2,000 searches a second are 14,000 small reads a second, about 2.8 a second for each of 5,000 hotels.
**Cost.** 18 million small records to keep in step with the hotel's own changes, such as rooms closed for repair.
**Next.** Two guests can still read "1 left" at once.

### Step 2 · Take a room only if it is still there

**Pressure.** Two guests read "1 left" for the same night and both write "0".
**Block.** B-conditional-write: the write says "set to 0 only if it is still 1 at version 7"; the store checks and writes in one step, and the loser is told so and can choose another night or room. At 10 tries a second for one room type with 0.05 s between read and write, 39 percent of tries meet a rival and must retry.
**Cost.** Busy nights mean many refusals; the page must say "just taken" kindly and offer the next choice.
**Next.** A stay is three nights, not one.

### Step 3 · All nights or none

**Pressure.** Night one and two succeed, night three is taken: the guest holds two nights of a three-night stay.
**Block.** B-atomic-commit: the three conditional writes go in one transaction that commits all or none. All nights of one hotel are kept in one partition, so the store's own transaction covers them and no outside coordinator is needed.
**Cost.** A transaction holds its records a little longer, so contention on hot nights rises; stays longer than the store's transaction limit, if any, are unverified here.
**Next.** Paying takes minutes, and the room must wait.

### Step 4 · Hold the room while the guest pays

**Pressure.** A guest takes up to 10 minutes to pay; a room sold to someone else meanwhile breaks the promise, and a room held forever by someone who left is lost revenue. At 20 holds a second for 600 seconds, 12,000 holds are open at once.
**Block.** B-lease-fencing: the transaction takes the rooms into a hold with an expiry 10 minutes ahead and a hold number. A sweeper returns expired holds to the count. Confirmation is a conditional write that succeeds only if that hold number is still live.
**Cost.** A guest who pays at minute 11 finds the hold gone; payment must be refunded, or the price page must show the time left.
**Next.** The payment confirmation can arrive twice.

### Step 5 · Confirm once, however often told

**Pressure.** The payment provider calls back, our reply is lost, and it calls again: two confirmations, possibly two bookings.
**Block.** B-idempotent-consumer: each confirmation carries the payment's id, and the booking record stores it in the same write; a second confirmation with the same id finds it and does nothing (D07).
**Cost.** Ids must be kept at least as long as the provider can retry.
**Next.** Hotels and guests ask questions the key does not answer.

### Step 6 · Find bookings by guest and by arrival day

**Pressure.** "My bookings" by email, and each hotel's list of tonight's arrivals, cannot be read by hotel-room-night key.
**Block.** B-secondary-index: indexes on guest and on hotel with arrival date, fed from the bookings after each commit.
**Cost.** Each booking costs two more writes, and a guest who looks the moment after paying may not see it yet; the confirmation page reads the booking by its own key.
**Next.** Nothing more of our own: one hotel lives in one partition, so no agreement across stores, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| rooms left per night | B-record-store | DynamoDB or Aurora |
| no double sale of a night | B-conditional-write | condition expressions on the count |
| all nights or none | B-atomic-commit | DynamoDB transactions or a database transaction |
| hold while paying | B-lease-fencing | an expiry and hold number on the record |
| one booking per payment | B-idempotent-consumer | the payment id stored with the booking |
| bookings by guest and by day | B-secondary-index | global secondary indexes |

When the store's node for a hotel fails, bookings for that hotel wait until its copy takes over; no room is sold twice, because every sale is a conditional write on one record set.

## Alternatives not taken

- Overbook a little and settle at the desk, as airlines do: more sales, angry guests. It wins where walk-outs are cheap to compensate.
- Lock the whole hotel during a booking: simple, but 10 guests a second queue in line. It wins for small hotels.
- Store bookings as date ranges and check overlap with an interval search (B-interval-index): fewer records, but the check and the insert must still be one step. It wins for rooms booked by the hour.

## The six lenses, one line each

- Operational excellence: alarm on refusal rates per hotel and on expired holds.
- Security: guests see only their own bookings; hotel staff only their hotel.
- Reliability: every sale is one conditional transaction, so failures can only refuse, never double sell.
- Performance efficiency: a 3-night booking touches 3 records by key.
- Cost optimization: searches read counts, not bookings.
- Sustainability: drop night records once the night has passed.

## Referee

D07Idempotency checks that a repeated operation has one effect only when keyed or made idempotent, the guard of Step 5. D04SameOrder checks that a store applying writes in one order gives every reader one history, which conditional writes rely on. The conflict chance is a proposed: sum.
