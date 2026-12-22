<!-- V1 · 2026-12-21 20:01 CST -->
# B-autoscaling · Autoscaling

Layer 2 · level 4 · lenses: perf, cost · keep or derive: DERIVE

## The pressure

A fleet sized for the peak of 6,944 requests a second runs 14 machines all day, though the quiet hours need three. Sized for the average, it falls over at lunch. The load moves every hour, and a fixed fleet is either wasteful or too small.

## The block

**Picture.** A thermostat for machines: it watches a reading such as busy share or requests per machine, and adds or removes machines to bring the reading back to a target.

**Rule.**
- machines = ⌈rate × seconds per request ÷ requests one machine holds at once ÷ target utilisation⌉
- headroom = 1 ÷ target utilisation; it must cover the growth that happens while new machines start

**Cost.** It reacts after the load moves, so the fleet always runs below full use to keep headroom. It is DERIVE: the count follows from Little's law and the target in a few lines, so work it out rather than memorise it.

**Breaks when.** Load grows faster than machines arrive. At a 60 percent target the fleet can absorb 1 ÷ 0.6 ≈ 1.67 times the load. If load grows 10 percent of the starting level each minute and machines take 5 minutes to serve, load reaches 1.5 times before help comes: just inside. At 20 percent a minute it reaches 2 times and the fleet overloads.

**Unlocks.** Nothing on the board stands on it yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Little's law gives the work in flight; the queue rule says waits explode near full load; so the target sits well below 100 percent, and the gap is what pays for slow reactions.

**Fact** (AWS, dated). Launching machines is control-plane work, and a data-plane dependency is likely to be more available than a control-plane one, F006, as of 2026-12-17. A design that must scale during an incident leans on the less available plane.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: EC2 Auto Scaling (changes the size of a group of instances), Application Auto Scaling (the same idea for other services' capacity).

## In numbers

proposed: headroom = 1/util with util=0.6 gives 1.6667 times the current load before the fleet is full.

## Referee

Q03Little tests Little's law, the rule behind the machine count.
