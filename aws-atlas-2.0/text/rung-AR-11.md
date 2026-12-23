<!-- V5 · 2026-12-23 10:07 CST -->
# AR-11 · Run it

## How we got here

At AR-10 the design is whole on paper: ten cells in two Regions, shards that agree, guarded calls. Three things are still unknown: what it costs each month, whether the platform will let it grow (every service has quotas), and whether the recovery plan works, since nobody has run it. A design right on paper still has to be paid for, sized against limits and broken on purpose.

## The design

The bill is a sum, price times quantity over everything metered. Compute, storage and data sent out are the big drivers; data coming in, or moving between services in one Region, in most cases costs nothing, with exceptions to check (F019). A cut saves its share of the line it is cut from, so list the lines and cut the largest. The five levers: match the fleet to the peak, commit for the steady part of the load, move cold data to cheaper storage, send less data out, delete what nobody uses. Each trades flexibility for money: a commitment cannot be undone and a fleet cut to the average fails at the peak (**B-cost-levers**; F711 describes Savings Plans, a commitment to spend a set amount an hour for one or three years, for a lower rate).

Quotas are part of the machine. Headroom is the limit divided by today's peak, and growth gives the time left. A change takes time, unknown until it is asked for once, so ask early. Plan at ten times today's load and list every limit it meets, in order, looking each up in the service's own list when deciding (**B-capacity-planning**; F020: Amazon forecasts demand and scales early, with room to lose a zone, and keeps shedding and rate limits as the fallback).

Last, break it. A recovery plan is a prediction until it has run. Write the hypothesis, the blast radius, the abort condition and who watches which signal; inject the failure, time every step, fix the largest and run again, because the system will have changed (**B-game-day**; F451 describes AWS Fault Injection Service: its experiment template holds actions, targets and stop conditions, a stop condition is an alarm threshold, and it acts on real resources, so try it in pre-production first).

## The numbers

These figures are assumptions of the walk: the machine counts come from the model, and every price, discount and quota is invented and unverified.

The bill as a sum. Both Regions live at ten million users run 2 × 270 = 540 machines. At an invented 0.10 dollars a machine-hour (unverified) and 8,760 / 12 = 730 hours a month, a machine costs 73 dollars: 540 × 73 = 39,420 dollars a month (DR-358), against 244 × 73 = 17,812 (DR-359) for the one fleet of AR-08. Storage and data sent out are further lines that the model does not count.

A lever. 2 × 10 × 12 database machines = 240 of the 540 hold data and run every hour; at an invented 30 percent off for a commitment (unverified), 0.3 × 240 × 73 = 5,256 dollars a month is saved (DR-360). The other 2 × 10 × 15 program servers = 300 are sized for three times the average and their floor is unknown, so nothing is committed for them: unknown is not zero.

A quota. At an invented limit of 300 machines in one Region (unverified), each Region's 270 leaves headroom 300 / 270 = 1.11; at an invented growth of 5 percent a month the limit arrives in ln(300 / 270) / ln(1.05) = 2.2 months (DR-361). A second Region has its own limit, so each is counted alone.

A game day. A recovery of 30 minutes spends 30 / 52.56 = 57 percent (DR-362) of a 99.99 percent year's budget (AR-09). Measured, 5 + 10 + 25 + 7 = 47 minutes (the block's invented steps), a gap of 17, it spends 47 / 52.56 = 89 percent in one event (DR-363).

No breaking point is stated: cost, quotas and rehearsal are not user counts.

## What breaks next

M06 says a bill is a function of the shape of the design, so each added feature adds lines, and M05 says every service has quotas, so each is a limit to list. There is no next rung. Beside the ladder grow features that growth never forces, such as search, trending, nearby and history: ten blocks that hang off it as branches later, and three types that stand beside it (serverless, batch and stream pipelines, peer to peer), each with its own bill and limits to list and rehearse.

## Alternatives and skips

- Pay as you go with no commitment while the load is unknown: dearer an hour, nothing locked in.
- Ask for a quota change only on meeting the limit, if a refusal on a bad day is acceptable; the cost is learning how long a change takes at the worst moment.
- Walk through the recovery plan on paper when no one may risk real users; the steps stay untimed.

## Referee

ArLadder re-adds the bill, the lever, the quota month and the game day; every price and quota is invented. DR-358 to DR-363 are the same sums as drills. This rung's row stays drafted until a second reader has read it. All three blocks have a block referee.
