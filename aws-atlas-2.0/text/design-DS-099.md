<!-- V2 · 2026-12-23 09:05 CST -->
# DS-099 · Private path to object storage

## The ask

Servers in a private network must read 5 TB a day from object storage with no traffic crossing the public internet, at the least ongoing cost. The figures and prices are invented and each is worked out.

- 5 TB a day is 5,000,000 MB / 86,400 = 57.9 MB a second on average, 174 MB a second at three times that (B-sizing).
- A month is 5 × 30 = 150 TB, 150,000 GB, read into the network.
- The data holds customer records; it must not be readable from outside, or copied out to a bucket that is not the company's.

DR-017 does the same kind of sum: price × terabytes a day × 1,000 × days gives a monthly transfer bill.

## Version 1: one machine

One server with a public address reads the bucket over the internet. It works and needs nothing special. It breaks the ask at once: the traffic crosses the public internet, the server can be reached from outside, and anything on it can send data anywhere.

## Then, one pressure at a time

### Step 1 · Close the network

**Pressure.** A server with a route to the internet is one wrong rule away from being reachable, and one stolen password away from sending 5 TB anywhere.
**Block.** B-network-boundary: the servers live in private subnets with no route to or from the internet; rules are allow-only and name groups, not addresses.
**Cost.** With no route out, the servers cannot reach the storage service either, until a path is added; every update and package source now needs a path too.
**Next.** The servers need a way to the storage that is not the internet.

### Step 2 · Find the line that grows

**Pressure.** The usual way out of a private subnet is a translating gateway that charges for each GB passed: at an invented 0.045 per GB, 150,000 GB a month costs 6,750 dollars, and it still goes towards public addresses.
**Block.** B-metered-bill: bill = price × quantity over every metered thing; here the per-GB line for 150 TB is far larger than the hourly lines for any gateway or the servers' own reads.
**Cost.** Nothing to build; the point is that the path, not the servers, sets the largest line.
**Next.** Cut that line and the public path together.

### Step 3 · A private route to the storage

**Pressure.** 6,750 a month for a path the ask forbids anyway.
**Block.** B-cost-levers and B-network-boundary: add a private endpoint for the storage service inside the network and a route to it from the private subnets, so no request needs a public address; transfer between services in the same Region generally costs nothing, with exceptions to check (F019). Saving = share cut × line, here close to the whole 6,750 if the endpoint type has no per-GB charge, which is unverified and must be checked.
**Cost.** The endpoint reaches storage in its own Region only; a bucket in another Region still needs another path.
**Next.** A private path to all of the storage service is also a private path to anyone's bucket.

### Step 4 · Only our buckets, only through this path

**Pressure.** A compromised server could copy the 150 TB to a bucket owned by someone else, through the same private path.
**Block.** B-identity-permission: the endpoint's policy allows only the company's buckets, and each bucket's policy denies any request that does not come through the endpoint; a deny beats every allow (M04), and every request names who, what and which bucket.
**Cost.** Two policies to keep in step; a new bucket forgotten in the endpoint policy is unreachable until added, which fails safe.
**Next.** The path is private and fenced; it must also carry 174 MB a second.

### Step 5 · Read whole objects, many at once

**Pressure.** 174 MB a second at the peak; one reader taking one object at a time cannot reach it.
**Block.** B-object-storage: objects are put and got whole; many servers read different objects in parallel, and large objects are read in byte ranges side by side, so throughput grows with the readers, not with one connection.
**Cost.** Many small objects cost more requests per GB; group small records into objects of tens of MB where the producer allows.
**Next.** Nothing more: there is no write path, user traffic or second Region in the ask.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| no route to or from the internet | B-network-boundary | VPC private subnets, security groups |
| see which line costs most | B-metered-bill | Cost Explorer |
| private route to storage | B-cost-levers, B-network-boundary | S3 gateway VPC endpoint |
| only our buckets, only via the endpoint | B-identity-permission | VPC endpoint policy, S3 bucket policy |
| 174 MB a second | B-object-storage | S3 with parallel ranged reads |

If the endpoint is removed by mistake, the servers lose their path to storage and reads fail at once, which is loud and safe; nothing falls back to the public internet, because there is no route to it.

## Alternatives not taken

- Keep the translating gateway: no new parts, 6,750 a month and traffic towards public addresses. It wins when the servers need the internet anyway and the volume is small.
- An interface-type endpoint: works from other networks and on-premises too, but has its own hourly and per-GB charges. It wins when the data must be reached from outside this network.
- Copy the data onto the servers' own disks: no path at all after the copy, but 5 TB a day of copies to manage. It wins for a fixed data set read many times.

## The six lenses, one line each

- Operational excellence: the subnets, endpoint and both policies live in one reviewed file.
- Security: no internet route, a fenced endpoint, buckets that refuse any other path.
- Reliability: the endpoint is a route, not a machine, so there is no single gateway box to fail.
- Performance efficiency: parallel and ranged reads to reach 174 MB a second.
- Cost optimization: the per-GB gateway line of 6,750 a month removed, if the endpoint type carries no per-GB charge (still to be checked).
- Sustainability: no gateway processing every byte for no reason.

## Referee

none: cited. The rules are M04 and the network rules on the block pages, and no class in referee/ checks policies or routes; the transfer sums are proposed: sums with invented prices.
