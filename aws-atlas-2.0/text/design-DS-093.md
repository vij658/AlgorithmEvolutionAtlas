<!-- V3 · 2026-12-22 03:51 CST -->
# DS-093 · Bursty image generation on accelerators

## The ask

Image generation requests arrive in bursts of ten times the average, and a new accelerator machine takes 5 minutes to start. Keep waits under 30 seconds without paying for idle machines all day. The figures and prices are invented and each is worked out.

- 2 requests a second on average, 6 seconds of accelerator time each: 2 × 6 = 12 machines busy (Q03, B-sizing).
- A burst is 20 a second: 20 × 6 = 120 busy. At 70 percent, ⌈12 ÷ 0.7⌉ = 18 machines normally and ⌈120 ÷ 0.7⌉ = 172 in a burst.
- 30 percent of requests come from paying users, 6 a second in a burst.
- Waits under 30 s for paying users always; free users may be asked to try later.

proposed: machines busy in a burst = 20 × 6 = 120 (Q03; DR-006 is the same sum, rate × time each).

## Version 1: one machine

One accelerator machine takes requests one at a time and makes users wait in line. At a request every few seconds it works. What breaks first is the burst: at 20 a second and 6 seconds each, the line grows by nearly 20 every second, and within a minute the wait is many minutes.

## Then, one pressure at a time

### Step 1 · A line and a pool

**Pressure.** Requests come at uneven times and each holds a machine for 6 s, so a caller cannot wait on an open connection for a free machine.
**Block.** B-queue and B-worker-pool: each request becomes a message; 18 machines pull work as they free up, taking 18 ÷ 6 = 3 a second; the user polls for the image. The number to watch is the age of the oldest message.
**Cost.** Users get an answer later instead of at once; the line repeats a message now and then, so making the same image twice must be harmless.
**Next.** 3 a second will not survive a burst of 20.

### Step 2 · Grow with the line, knowing the lag

**Pressure.** During the 5 minutes a new machine takes to start, 20 arrive and 3 leave each second: (20 − 3) × 300 = 5,100 waiting, the last for 5,100 ÷ 3 = 1,700 s.
**Block.** B-autoscaling: scale on messages waiting per machine, not on busy share, scale out quickly and in slowly, up to a ceiling of 172 machines; but the 5-minute lag means scaling alone cannot meet 30 s at the start of a burst.
**Cost.** A ceiling must match the accelerator quota, or the fleet stops short; scaling in too fast wastes start-ups on the next burst.
**Next.** The line must stop growing past what 30 s allows.

### Step 3 · Bound the line by age

**Pressure.** A line of 5,100 says little by its length and is 28 minutes old by age.
**Block.** B-backpressure: bound the line at 30 seconds of work, 30 × 3 = 90 messages with 18 machines (it rises as machines join); when it is full the front door answers "busy" with a retry time instead of accepting a request it cannot finish in time.
**Cost.** Users are told no during the first minutes of a burst; the bound must be recomputed as the fleet grows, or it refuses work the new machines could do.
**Next.** Who should be told no first?

### Step 4 · Refuse the free requests first

**Pressure.** In a burst, paying users send 6 a second and need 6 × 6 = 36 busy machines; with 18 they too would be refused.
**Block.** B-load-shedding: two lines, paid and free; paid work always goes first, and refusals hit free requests first; a free request that has already waited longer than its user will stay is dropped before it runs.
**Cost.** Free users see more refusals; the split must be visible to them, with a retry hint.
**Next.** Paid traffic still needs 36 busy machines from the first second of a burst.

### Step 5 · A floor that covers the paid burst

**Pressure.** Paying users need 36 busy machines in a burst at once, and the fleet takes 5 minutes to grow; keeping 172 machines all day would mean 154 × 24 × 1.5 = 5,544 dollars a day of idle machines at an invented 1.5 an hour.
**Block.** B-cost-levers: keep a floor of 40 machines, enough for 40 ÷ 6 = 6.7 paid requests a second, and commit to it for a discount, since it is always there; buy the burst on demand for the minutes it lasts. The extra 22 machines over 18 cost 22 × 24 × 1.5 = 792 a day.
**Cost.** On a quiet day the floor runs at 2 ÷ 6.7 = 30 percent busy; that idle share is the price of the 30-second promise.
**Next.** Nothing more: images are stored and served by ordinary means, and no second Region is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| work waits in line, machines pull | B-queue, B-worker-pool | SQS, EC2 accelerator instances |
| grow with the line | B-autoscaling | EC2 Auto Scaling on queue depth |
| line bounded at 30 seconds | B-backpressure | admission check in the front door |
| paid first, free refused first | B-load-shedding | two SQS queues |
| a floor for the paid burst | B-cost-levers | Savings Plans for the floor, On-Demand for bursts |

If a zone with a third of the floor is lost during a burst, about 27 machines remain, 4.5 paid requests a second; paying users then wait past 30 s for a few minutes until new machines start.

## Alternatives not taken

- A floor of 172 machines: every promise kept, 5,544 dollars a day of idle machines. It wins when bursts are most of the day.
- No floor, scale from zero: cheapest, but every burst begins with minutes of waits. It wins for batch jobs with no wait promise.
- Smaller, faster models during bursts: more images per machine at lower quality. It wins if users accept a draft image first.

## The six lenses, one line each

- Operational excellence: alarm on the age of the paid line, the refusal rate and the scaling lag.
- Security: prompts and images are private to their user; signed links for downloads.
- Reliability: the floor spread over zones; a bounded line instead of an endless one.
- Performance efficiency: machines pull work, so none sits idle while others queue.
- Cost optimization: commit for 40, buy bursts by the minute, scale in slowly to save start-ups.
- Sustainability: 30 percent floor use is the waste to watch; tighten the floor as paid traffic is measured.

## Referee

Q03Little checks that busy machines equal arrival rate times time each, which gives 12, 36 and 120. Q04Queue checks that a server fed above its rate builds a backlog that keeps growing, which is the 5,100 waiting. The floor and price sums are proposed: sums.
