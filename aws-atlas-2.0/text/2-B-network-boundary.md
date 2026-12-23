<!-- V9 · 2026-12-23 04:43 CST -->
# B-network-boundary · Network boundary

Layer 2 · level 1 · lenses: sec · keep or derive: KEEP

## The pressure

A database must be reachable by the application and by nobody else. On a network open to everyone, every address is tried by strangers within minutes, so something that should be private is not safe by being hard to find. A private network has to be drawn on purpose, with rules about which part may talk to which.

## The block

**Picture.** A building with a front desk. The lobby is open; the offices are behind doors, and a door opens only for the badges on its list. Nobody walks from the street to the vault.

**Rule.**
- a private address range of your own, cut into subnets: some with a route to the internet, some without
- a rule set on each part, allow-only: traffic is refused unless a rule permits it, and rules name groups, not addresses, because addresses change
- with three tiers, web, application and data, there are 6 ordered pairs, and only 2 should be allowed: web to application, and application to data
- a rule list that can deny as well as allow must say which wins; in IAM policies the deny wins (M04)
- the data tier has no route to or from the internet at all

**Cost.** Failures look like silence: a missing rule shows as a timeout, which is not told apart from a dead machine (D02). Reaching other services from a private subnet needs a gateway or an endpoint, and these are billed (M06).

**Breaks when.** Rules widen over time: a door is opened to the whole internet for a test and never closed. Or the network is flat and a break-in at the web tier reaches the data tier directly. Or the rules name addresses that have since changed hands.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Every allowed path is a possible path for an attacker. Fewer allowed pairs mean fewer paths, and a boundary drawn by the rule that nothing is allowed unless listed keeps the count honest.

**Fact** (AWS, dated). F003: the customer is responsible for security in the cloud, which depends on the services chosen, for example guest systems, applications, firewalls and their own data. The network rules on this page are on the customer's side of that line. F735: A VPC is a logically isolated virtual network that the owner defines. A subnet is a range of IP addresses in the VPC and must sit in a single Availability Zone. An internet gateway connects the VPC to the internet, and a VPC endpoint reaches AWS services privately, with no internet gateway or NAT device in the path. F736: A NAT gateway lets instances in a private subnet open connections to services outside the VPC while outside services cannot open connections to them. The public type sits in a public subnet with an Elastic IP address and reaches the internet through the internet gateway; the private type reaches other VPCs or an on-premises network and takes no Elastic IP. Connections always start from inside the VPC.

**Story** `[label: documented]` `[src: src-rfc1918-1996]`. RFC 1918, in 1996, split an enterprise's hosts into those needing no outside access, those needing a few outside services through a gateway, and those needing network-layer access outside; only the last need addresses unique worldwide, and the first two get private blocks (F988). The fear was running out of addresses and, more pressingly, routing growth (F988); private hosts can still reach outside services through gateways (F989).

## On AWS

Pointers only: Amazon VPC (your private network, with subnets and route tables) and security groups (allow rules attached to parts). Look up how network ACLs differ from security groups, and which of the two can deny.

## In numbers

DR-108: ordered pairs of 3 tiers = 3 × 2 = 6; allowed = 2, a third of them.

More drills: DR-077, DR-078.

## Referee

BkNetworkBoundary tries all 6 tier pairs (2 open) and every rule order (deny wins); with no route, no rule exposes data.
