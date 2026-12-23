<!-- V5 · 2026-12-23 08:52 CST -->
# DS-057 · Team chat outgrows one server

## The ask

A team chat app runs on one server, and with 500,000 daily users that server is full. Move it onto many machines while every channel shows its messages in one order, the same for every reader. The figures are invented and each is worked out.

- 500,000 users × 40 messages a day = 20,000,000 messages, 20,000,000 / 86,400 = 231.5 a second, and 926 at four times the average when offices open.
- 200,000 people are connected at the peak; a channel has about 20 members, so 926 × 20 = 18,520 deliveries a second.
- At 1 KB a message, history grows 20 GB a day, 7.3 TB a year.
- Within one channel every member sees the same order; across channels no order is promised.

DR-001 is the same sum as the first bullet: users × actions / 86,400.

## Version 1: one machine

One server holds every connection and one database table of messages with a counter that numbers them. The counter gives both identity and order, for free. What breaks first is the connections: one server holds about 20,000 connections and 200,000 is ten times that, and the free order disappears the moment there are two servers.

## Then, one pressure at a time

### Step 1 · Size the busy hour

**Pressure.** The daily average of 231.5 messages a second hides the morning peak of 926, and connections, not messages, fill the server first.
**Block.** B-sizing: plan for 926 messages and 18,520 deliveries a second, and 200,000 open connections.
**Cost.** Most of the day the capacity sits idle.
**Next.** One server cannot hold 200,000 connections.

### Step 2 · Many connection servers

**Pressure.** 200,000 connections against 14,000 per server (the 20,000 a server can hold, kept at 70 percent).
**Block.** B-stateless-fleet: ceil(200,000 / 14,000) = 15 identical servers; a user may connect to any of them, and nothing about a channel lives on one server.
**Cost.** A message sent through server 3 must reach members on server 11, and the database counter is now a single point every message waits on.
**Next.** Messages need names that no shared counter hands out.

### Step 3 · Ids made on every server

**Pressure.** A client whose send timed out sends again, and the message appears twice; a shared counter for 926 a second is one machine every send depends on.
**Block.** B-unique-ids: each message gets a 64-bit id made of 41 bits of time in milliseconds, 10 bits of server number, 12 bits of count and one bit left at zero, 4,096,000 ids a second per server for about 70 years. The id is made on the server that accepts the message, so the 500,000 clients need no machine number. Each send also carries a request key of 128 random bits made by the client (the block's other option), and a resend with the same key is kept once, because the lane reader of Step 4 drops a key it has already seen.
**Cost.** Ids from different servers follow time only to within clock skew (D03), so two messages sent in the same moment through two servers can carry ids in the wrong order. The id names a message; it cannot order a channel.
**Next.** Order must come from something other than clocks.

### Step 4 · One lane per channel

**Pressure.** Two members of a channel post within a few milliseconds through different servers; ordered by id or arrival, readers could see them in different orders.
**Block.** B-ordering-keys on B-append-only-log: every message of a channel goes to the same lane, lane = hash(channel) mod lanes (the remainder after dividing by the number of lanes), and its position in that lane is its place in the channel. One reader per lane hands messages on in that order; it also remembers the request keys of the last few minutes and drops a repeat, since a resend can reach it through another server. If one lane carries 700 messages a second, ceil(926 / 700) = 2 lanes would do today; plan 6, enough for four times the peak, because changing the count moves most channels.
**Cost.** A very busy channel is one lane however many exist, and a message that fails must hold its lane until it succeeds or is set aside, or later ones overtake it.
**Next.** The order is decided; 7.3 TB a year of history must be kept and read.

### Step 5 · History split by channel

**Pressure.** 7.3 TB a year in one table on one machine, and "show the last 50 messages of this channel" is the most common read.
**Block.** B-hash-partition: store history in a table split by channel id, sorted inside each channel by lane position, so a channel's recent page is one read on one store.
**Cost.** Searching across channels must ask every store, and the company-wide channel sits on one store.
**Next.** The message is stored in order; its members, on 15 servers, still have not seen it.

### Step 6 · Tell the servers that hold the members

**Pressure.** 18,520 deliveries a second to members spread over 15 servers.
**Block.** B-pub-sub: each channel is a topic; each connection server subscribes to the channels of the users it holds and passes new messages on in lane order, keeping the position so a repeat or a gap is noticed.
**Cost.** A delivery may repeat; the client drops an id it already shows. A server that falls behind asks the history store for the gap.
**Next.** Nothing more: no Region failover or cross-channel order is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| capacity for the busy hour | B-sizing, B-stateless-fleet | EC2 Auto Scaling behind a Network Load Balancer |
| ids without a shared counter, resends kept once | B-unique-ids | the servers' own id generator |
| one order per channel | B-ordering-keys, B-append-only-log | Kinesis Data Streams, or SQS FIFO with the channel as group |
| history by channel | B-hash-partition | DynamoDB |
| messages reach every member's server | B-pub-sub | ElastiCache channels, or SNS |

When a connection server fails, its users reconnect to the others and fetch anything newer than their last position from history. When a lane's reader fails, another takes over from the saved position; messages in that channel pause, but none is reordered.

## Alternatives not taken

- Order by timestamp from the sending server: no lanes, but clock skew swaps messages sent close together. It wins when order within a second does not matter.
- One database with a counter, made bigger: keeps the free order, but every message waits on one machine. It wins up to a few hundred messages a second.
- A lane per channel: perfect isolation, but every channel is a lane to manage: at least 500,000 / 20 = 25,000. It wins for a few very busy channels.

## The six lenses, one line each

- Operational excellence: watch lag per lane and the age of the oldest undelivered message.
- Security: a server delivers only to members of the channel, checked when they subscribe.
- Reliability: saved positions let readers and servers resume without reordering.
- Performance efficiency: a channel's recent page is one read on one store.
- Cost optimization: move history older than a year to cheaper storage.
- Sustainability: deliver only to connected members; others read history when they return.

## Referee

D03Clocks checks that clocks which drift cannot order events while cause and effect can, which is why the channel's lane, not the id, sets the order. D04SameOrder checks that copies applying the same operations in the same order end equal, which every reader of a lane relies on. The lane, server and delivery counts are proposed: sums.
