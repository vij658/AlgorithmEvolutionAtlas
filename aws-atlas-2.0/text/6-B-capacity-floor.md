<!-- V5 · 2026-12-23 08:03 CST -->
# B-capacity-floor · Capacity floor

Layer 6 · level 5 · lenses: rel, ops · keep or derive: KEEP

## The pressure

An operator runs a command to remove a few servers and mistypes one input; the tool removes far more than meant, including servers that other parts depend on (OU-009). Elsewhere a configuration update drops the setting for the minimum number of healthy hosts, a low default applies, and too many hosts leave service (OU-008). Autoscaling (B-autoscaling) can remove capacity as fast as it adds it, and nothing tells it when to stop.

## The block

**Picture.** A tank with a mark near the bottom and a narrow drain: the level falls slowly and never below the mark.

**Rule.**
- every tool that removes capacity checks a floor first and refuses to go below it
- the floor is sized for peak load with a zone lost: floor = ceil(ceil(peak / per_host) / (2/3)) for three even zones, the hosts needed rounded up first (DR-112 shows two thirds left; higher than B-autoscaling's floor, which carries only the quietest hour)
- removal is rate-limited: at most r hosts per interval, whatever the command asks
- a missing or unreadable floor setting means "refuse", never "use a default"
- if health checks (B-health-check) suddenly call most hosts unhealthy, suspect the checker and stop removing (D01 says a few fail, not most)

**Cost.** Scale-in is slow, so you pay for idle hosts longer. A real emergency needs an override, which must itself be logged and limited. The floor must grow with traffic.

**Breaks when.** The floor lives in the same configuration that went wrong, so one bad update removes the protection and the capacity together (OU-008). It also breaks when several tools each respect their own rate but act at once: three tools each removing 50 hosts an hour remove 150.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because OU-008 and OU-009 show what happens without it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A tool fast enough to remove capacity in one step is fast enough to remove all of it by mistake. Speed limits and floors turn one wrong command into a slow, visible problem that a person can stop.

**Fact** (AWS, dated). A Builders' Library article on correlated failures recommends velocity controls and feedback loops on operational tools, F412, as of 2026-12-21. F625: AWS wrote that the tool had let too much capacity be removed too quickly. It changed the tool to remove capacity more slowly, added a safeguard that refuses any removal that would take a subsystem below its minimum required capacity, and began auditing its other operational tools for similar checks. A full restart had not been done in the larger Regions for many years, and growth had made it slower than expected.

**Story** `[label: documented]` `[src: src-s3-pes-2017]`. On 28 February 2017 an S3 engineer mistyped one input to a playbook command and removed far more servers than meant, among them the index and placement subsystems, which then had to restart fully (F624). AWS then added a minimum-capacity safeguard to the tool (F625).

## On AWS

Pointers only: Amazon EC2 Auto Scaling (a group's minimum size and scale-in protection), Elastic Load Balancing (target health, and how it treats many unhealthy targets) and AWS Systems Manager (rate controls when a command runs on many hosts).

## In numbers

proposed: floor = ceil(ceil(peak / per_host) / (2/3)), with peak = 30,000 requests a second, per_host = 500 and three even zones, gives 90 hosts.

More drills: DR-093, DR-094.

## Referee

BkCapacityFloor fails each zone of every fleet: 90 hosts is the least for 30,000 requests a second and 89 breaks for two zones of three; rounding once at the end gives 91 for 30,200 where 92 are needed. Three tools that decide before they act can remove 150 hosts, and a missing floor must refuse. D02Silence enumerates the loss patterns of one request and reply and checks that a missing reply cannot tell a dead host from a slow one (D02), which is why mass failed health checks are a reason to stop, not to remove.
