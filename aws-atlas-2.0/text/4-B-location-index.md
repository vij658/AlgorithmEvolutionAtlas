<!-- V9 · 2026-12-23 08:03 CST -->
# B-location-index · Location index

Layer 4 · level 5 · lenses: perf · keep or derive: KEEP

## The pressure

Ride matching (DS-012) has 300,000 drivers reporting a position every 4 seconds: 75,000 writes a second. A rider wants the drivers within 2 km. Measuring the distance to every driver for each of 10,000 requests a second is 3,000,000,000 distance checks a second. A prefix index (B-prefix-index) finds keys that start alike, but a position is two numbers, and sorting by one says nothing about the other.

## The block

**Picture.** A map cut into squares, each with a code like "9q8yy"; close squares share the start of their code. To find drivers near you, look in your square and the eight around it.

**Rule.**
- interleave the bits of latitude and longitude into one code (a geohash); every 5 bits make one character, and a longer prefix names a smaller rectangle
- five characters give 13 bits of longitude and 12 of latitude; on an Earth about 40,075 km round, a cell is 4.9 km on a side at the equator (a six-character cell is 1.2 km wide but only 0.6 km tall)
- choose the length so that the smaller side of a cell is at least the search radius; then the rider's cell and its 8 neighbours cover the whole circle (east-west a cell is only 4.9 cos(latitude) km wide, 2 km at 65.9 degrees)
- a search reads the rider's cell and its 8 neighbours, then measures the true distance to the drivers it found
- the 9 cells may live on different shards, so the search is a scatter-gather (B-scatter-gather)

**Cost.** Each report is a write, and a driver crossing an edge moves cells. Cells are equal in degrees, not in area or in people: a downtown cell can hold thousands of drivers while a rural one holds none, which makes hot keys (D08) and wasted reads.

**Breaks when.** Two points sit on either side of a big edge, such as the equator or longitude 180: they are close, yet their codes share no prefix, so the neighbours must be computed, never guessed from the prefix. It also breaks as dimensions grow (DS-090): the cells around a cell number 3^d − 1, which is 8 on a map but 59,048 in 10 dimensions, so embeddings need a different index.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because DS-012 and DS-090 need it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Interleaving bits maps two dimensions onto one line that mostly keeps neighbours together; "mostly" is why you read the surrounding cells and then filter by true distance.

**Fact** (AWS, dated). F466: An AWS Compute Blog article says a geohash names a rectangular grid cell whose length sets its precision, and a typical search radius overlaps several cells; its diagram shows nine, and a geohash makes a target cell's eight neighbours easy to find. The query returns the pins in those cells; only some are relevant to the radial search. It gives no length for a given radius.

**Story** `[label: documented]` `[src: src-uber-h3-2018]`. In 2018 Uber described H3, a grid it built and open-sourced to bucket its millions of daily location events into cells, for uses such as weighing supply against demand for surge pricing (F610). It chose hexagons because a hexagon's centre is equally far from every neighbour; H3 has 16 resolutions and gives each cell a 64-bit index (F611).

## On AWS

Pointers only: Amazon OpenSearch Service (geo-point fields and distance queries) and Amazon DynamoDB (a cell code as the partition key, with the neighbour cells read in parallel). F466 draws the same nine-cell search.

## In numbers

proposed: cell width = 40075 / 2^13 km, with a 5-character code (13 bits of longitude, 12 of latitude), gives 4.892 km at the equator; the height, 20037.5 / 2^12 km, is the same.

More drills: DR-085, DR-086.

## Referee

BkLocationIndex builds the codes and measures cells: east-west they narrow with latitude, so at 70 degrees a 2 km search misses 0.6 percent of the drivers in reach. Q07FanOut checks the 9-cell tail (Q07).
