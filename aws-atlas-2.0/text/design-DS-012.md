<!-- V2 · 2026-12-23 08:30 CST -->
# DS-012 · Ride matching

## The ask

Pair each rider with a nearby free driver within seconds, while every driver's position changes every few seconds. The figures are invented and each is worked out.

- 300,000 drivers online, each sending a position every 4 s: 300,000 ÷ 4 = 75,000 updates a second.
- A position record of about 50 bytes: 300,000 × 50 = 15 MB in all. The data is tiny; the rate is not.
- 1 million rides a day is 11.6 requests a second on average, 58 at five times that on a rainy Friday night (B-sizing).
- A match within 5 s; never give one driver two riders; a driver who stops answering is skipped quickly.

proposed: position updates = 300000 ÷ 4 = 75000 a second.

## Version 1: one machine

One server keeps a table of drivers and positions. A ride request computes the distance to every driver and offers the ride to the nearest free one. For a town with fifty taxis it is fine. It breaks twice: 75,000 updates a second is more than one table takes comfortably, and each request measures 300,000 distances to find one driver.

## Then, one pressure at a time

### Step 1 · Positions that expire

**Pressure.** 75,000 writes a second of data that is stale after 4 s. Writing it to disk keeps nothing worth keeping and costs every write.
**Block.** B-session-state: positions live in a shared in-memory store, one entry per driver with a lifetime of 30 s, renewed by each update. A driver whose phone goes quiet drops out by itself.
**Cost.** A lost store loses every position, but they all come back within 4 s from the phones. Nothing here is a record of the ride; that lives elsewhere.
**Next.** The store still has to be searched by distance.

### Step 2 · Search by cell, not by distance

**Pressure.** Measuring 300,000 distances per request, 58 times a second, is 17.4 million distance sums a second for a handful of answers.
**Block.** B-location-index: cut the map into cells of about one kilometre, each named by a prefix of a coordinate code, so nearby places share a name. A driver's entry is filed under its cell; a request reads its own cell and the eight around it.
**Cost.** A driver who crosses a cell edge must be moved from one cell to the next. In a dense centre a cell may hold hundreds of drivers, in the country nine cells may hold none, so the search widens ring by ring.
**Next.** 75,000 updates a second still land on one store.

### Step 3 · Split by cell

**Pressure.** Suppose one store node takes 10,000 updates a second planned at 70 percent, 7,000: 75,000 ÷ 7,000 = 10.7, so 11 nodes.
**Block.** B-hash-partition: place each cell on a node by a hash of the cell name, so every server finds a cell's drivers on one node and cells spread evenly over the fleet.
**Cost.** A search reads nine cells, which may sit on nine nodes. A stadium letting out makes one cell hot; that node must have room, or the cell is cut finer.
**Next.** A driver must be asked and must answer.

### Step 4 · Offer and wait, briefly

**Pressure.** The chosen driver's phone holds an open connection on one of many servers, and a driver may be in a tunnel.
**Block.** B-pub-sub: the offer is published to the topic of the connection server holding that driver, which pushes it to the phone. B-timeout: the driver has 10 s to accept; silence counts as no, and the next driver is asked.
**Cost.** Silence is ambiguous (D02): the driver may have pressed accept just as the time ran out. Their acceptance must then be refused politely. A silent first driver costs the whole 10 s, so the 5 s goal holds only when the first driver answers within about 4 s (5 s less about a second, assumed, to search and push); the share of offers that time out is the number to watch.
**Next.** Two riders can choose the same driver at the same moment.

### Step 5 · One driver, one rider

**Pressure.** Two requests in the same street, a millisecond apart, both find driver 812 as the nearest free one.
**Block.** B-conditional-write: an offer sets driver 812 from free to offered only if the driver is still free. The second request's write fails, and it takes its next nearest driver.
**Cost.** One more write per offer, on the hot path. A driver who was offered and timed out must be set back to free by the same rule.
**Next.** Nothing more of our own: the ask has no pricing and one city per Region, so no surge counts and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 75,000 positions a second that expire | B-session-state | ElastiCache |
| nearby drivers fast | B-location-index | ElastiCache sets keyed by cell |
| room to grow | B-hash-partition | ElastiCache with several shards |
| offers reach the phone | B-pub-sub | API Gateway WebSocket APIs |
| a quiet driver is skipped | B-timeout | service code |
| no driver gets two riders | B-conditional-write | DynamoDB condition expression |

When a store node fails, its cells are empty for a few seconds until the phones' next updates refill a replacement; requests in those cells widen their search meanwhile. The weak spot is a single very hot cell.

## Alternatives not taken

- A spatial database with a distance query: one product does it all, but one machine carries every update. It wins for a few thousand drivers.
- Let drivers pick rides from a board: no matching logic, but two drivers race for each ride and riders wait. It wins for scheduled rides.
- Offer to three drivers at once: faster, but two may accept and one must be turned away. It wins when riders are scarce.

## The six lenses, one line each

- Operational excellence: watch time to match by city and the share of offers that time out.
- Security: a driver's exact position is shown to the rider only after a match.
- Reliability: positions rebuild themselves from the phones within one update.
- Performance efficiency: nine cells read per request instead of 300,000 distances.
- Cost optimization: memory for 15 MB of positions, no disk writes on the hot path.
- Sustainability: phones send less often when the driver is parked.

## Referee

D02Silence checks that a caller cannot tell a lost reply from a slow one, which is why step 4 treats silence as a no and step 5 guards the state. D08Hashing checks that cells spread over nodes while one hot cell cannot be spread. The node count is a proposed: sum.
