<!-- V1 · 2026-12-21 20:02 CST -->
# B-network-boundary · Network boundaries

Layer 2 · level 1 · lenses: sec · keep or derive: KEEP

## The pressure

On one machine, the database listens only to the program beside it. Spread over a fleet, every part has an address, and any address that the internet can reach will be probed within hours. Many machines mean many doors, and each one has to be shut unless there is a reason to open it.

## The block

**Picture.** Rooms inside a building with locked doors between them. The front door lets visitors into the lobby only; the lobby can reach the offices; only the offices can reach the vault.

**Rule.**
- traffic flows only if every boundary on its path lets it through
- open paths = the pairs you allowed on purpose; everything else is closed

**Cost.** Rules to write, review and keep current; a mistake shows up as a request that silently fails, and debugging a closed door is slow.

**Breaks when.** A rule is wider than its reason, such as a port open to every address or a tier allowed to reach every other tier. Test it by listing every path that is open and checking each has a named reason. Three tiers have 6 one-way paths; a web, app and data design needs 2 of them, so 4 should be shut.

**Unlocks.** No block stands on it yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A path is the series of its boundaries: it is open only when all of them allow it. The fewer open paths, the fewer ways in.

**Fact** (AWS, dated). AWS secures the cloud's hardware, network and buildings; the customer secures what runs in it, including firewall settings and their own data, F003, as of 2026-12-20.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: VPC (a private address space with its own subnets and routes), security groups (allow lists on each resource for which traffic may reach it).

## In numbers

proposed: open_share = 100*allowed/(tiers*(tiers-1)) with tiers=3, allowed=2 gives 33.33 percent of one-way paths open.

## Referee

none: cited
