<!-- V2 · 2026-12-23 08:52 CST -->
# DS-070 · Factory sensor readings

## The ask

Gather a reading from each of 200,000 factory sensors every second, raise an alert within 5 seconds when a reading leaves its safe band, and keep a year of history cheaply. The figures are invented and each is worked out.

- 200,000 readings a second, all day: 200,000 × 86,400 = 17,280,000,000 readings a day (B-sizing).
- About 50 bytes a reading: 17,280,000,000 × 50 = 864 GB a day, 315 TB in a year if every reading is kept.
- One-minute summaries (lowest, highest, mean) of 40 bytes: 200,000 × 1,440 × 365 × 40 = 4.2 TB a year.
- An alert within 5 seconds of the bad reading; a missed alert can mean a damaged machine.

proposed: raw bytes a year = 200000 × 86400 × 50 × 365 = 315 TB; summaries = 200000 × 1440 × 365 × 40 = 4.2 TB.

## Version 1: one machine

One server receives the readings, compares each with its band and writes it to a table. 200,000 inserts a second is far beyond one table on one machine, and a year of rows would fill 315 TB of disk; if the server stops, alerts stop with it.

## Then, one pressure at a time

### Step 1 · A log for every reading

**Pressure.** 200,000 readings a second must be kept before anything is done with them, and a crash in the checker must not lose a reading.
**Block.** B-append-only-log: gateways append each reading; the checker and the archiver read the log independently and keep their own positions.
**Cost.** One more hop before the check, a few hundred milliseconds of the 5-second budget.
**Next.** One log cannot take 10 MB a second (200,000 × 50 bytes) at one point.

### Step 2 · Split by sensor

**Pressure.** If one log partition is planned at 5,000 readings a second (70 percent of a limit of about 7,100), 200,000 need 200,000 / 5,000 = 40 partitions.
**Block.** B-hash-partition: readings go to a partition by a hash of the sensor id; every sensor sends at the same rate, so 40 partitions stay even and each sensor's readings stay together.
**Cost.** Adding partitions later moves sensors between checkers, which must hand over their recent state.
**Next.** Each checker now sees its sensors in order and must decide what counts as out of band.

### Step 3 · Judge over a few seconds

**Pressure.** A single noisy reading out of band would alert many times a day; waiting a minute misses the 5 seconds.
**Block.** B-time-window: each sensor keeps a sliding window of its last 3 readings; the checker alerts when all 3 are out of band, so the alert comes about 3 seconds after the trouble starts.
**Cost.** A real spike shorter than 3 seconds is not alerted; a sensor that stops sending says nothing, so silence for 5 seconds is treated as its own alert.
**Next.** An alert has to reach a person, once.

### Step 4 · Page a person, once per fault

**Pressure.** A sensor out of band for an hour would raise 3,600 alerts, and the person stops reading them.
**Block.** B-alarm: an alert opens one incident per sensor and stays open until the reading returns to the band; it pages on what the factory cares about, the reading itself, not on the health of the servers.
**Cost.** A second fault on the same sensor while an incident is open is folded into it; the incident shows the latest value so nothing hides.
**Next.** The readings themselves must be kept for a year.

### Step 5 · History in object storage

**Pressure.** 864 GB a day in a database is costly to keep and slow to scan.
**Block.** B-object-storage: the archiver writes the log's readings as large compressed files, one folder per day and partition.
**Cost.** A question about one sensor in March reads files, not an index; answers take seconds, not milliseconds.
**Next.** A year of every reading is still 315 TB.

### Step 6 · Keep detail only while it is useful

**Pressure.** 315 TB a year for readings nobody looks at after a month.
**Block.** B-cost-levers: keep raw readings for 30 days, 864 × 30 = 25.9 TB, and one-minute summaries for the year, 4.2 TB; move older files to a colder storage class.
**Cost.** A question about a single second from last spring cannot be answered; ask the factory before choosing 30 days.
**Next.** Nothing more of our own: there are no writes that need ordering across sensors, no agreement and no second Region in the ask.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 200,000 readings a second kept | B-append-only-log | Kinesis Data Streams |
| 40 even partitions | B-hash-partition | partition key the sensor id |
| out of band for 3 seconds | B-time-window | Managed Service for Apache Flink |
| one page per fault | B-alarm | SNS to the on-call tool |
| a year of history | B-object-storage, B-cost-levers | S3 with lifecycle rules |

If a checker fails, another takes its partitions and resumes from the saved position; the alerts for those sensors come a few seconds late, which is why the checkers run with spare room.

## Alternatives not taken

- A time-series database for everything: easy queries, but a year of raw readings there costs far more than files. It wins at a few thousand sensors.
- Check the band on the sensor gateway itself: fastest alert, but bands change and every gateway must be updated. It wins for fixed safety limits that never change.

## The six lenses, one line each

- Operational excellence: alarm when a partition's checker falls more than 2 seconds behind the log.
- Security: gateways may only append to the log; nobody outside the plant network reaches them.
- Reliability: two checkers can run on one partition, since a duplicate alert opens the same incident.
- Performance efficiency: each checker holds 3 readings per sensor, so the state fits in memory.
- Cost optimization: 30 days of raw plus summaries is 30.1 TB instead of 315.
- Sustainability: compressed files and a cold class for old data.

## Referee

Q01Units counts a seeded log by second, by hour and by size times count and checks that the totals agree, which is the arithmetic of the daily and yearly sizes. D08Hashing checks that distinct keys spread evenly over buckets, which holds here because every sensor sends at the same rate. The partition count is proposed: sums.
