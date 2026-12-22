<!-- V1 · 2026-12-21 21:45 CST -->
# DS-005 · Chat service

## The ask

Deliver messages between people and in groups, in the order they were sent, including to phones that are offline right now. The figures are invented and each is worked out.

- 20 million people send 40 messages a day: 20,000,000 × 40 ÷ 86,400 = 9,259 a second, 27,778 at three times the average (B-sizing).
- A message reaches 1.5 devices on average: 41,667 deliveries a second at the peak.
- 800 million messages a day at 200 bytes is 160 GB a day, 58.4 TB a year.
- 5 million phones hold an open connection at once.
- Never lose a sent message, never show one twice, keep the order inside each conversation.

proposed: connection servers = 5000000 ÷ (50000 × 0.7) = 142.9, so 143, if one server holds 50,000 open connections planned at 70 percent.

## Version 1: one machine

One server holds every open connection and a table of messages. A sent message is stored, then pushed down the receiver's connection if it is open. For an office of a hundred people it is complete. It breaks on connections: 5 million open at once on one server, and a single restart drops all of them.

## Then, one pressure at a time

### Step 1 · Many connection servers, one directory

**Pressure.** 5 million open connections need 143 servers, and a message for Ana must find the one server that holds Ana's phone.
**Block.** B-session-state: a shared directory maps each device to the server holding its connection, with a lifetime renewed every 30 seconds. A connection server that dies stops renewing, and its entries expire.
**Cost.** Every delivery starts with one directory lookup: 41,667 a second at the peak. A phone that moves servers is unreachable until it reconnects and registers.
**Next.** The phone must recognise each message for what it is.

### Step 2 · Give every message its own name

**Pressure.** A phone on a weak link sends again when the answer does not come, and the server cannot tell a resend from a new message saying the same words.
**Block.** B-unique-ids: the phone creates a 128-bit random id before the first try. The chance of any collision among a trillion ids is about 1.5 in a thousand trillion, so the id names the message for good.
**Cost.** 16 bytes more per message, about 12.8 GB a day at 800 million.
**Next.** With names, the order of a conversation can be fixed.

### Step 3 · One lane per conversation

**Pressure.** Two servers handle Ana's and Ben's replies at once; without a rule, the group can see them in different orders on different phones.
**Block.** B-ordering-keys and B-append-only-log: the conversation id is the key, every message of one conversation goes to one lane, and the lane gives it the next position, 0, 1, 2. Every phone shows the messages in position order, not by any clock (D03).
**Cost.** A huge group is one lane; its rate is that of one consumer. There is no order across conversations, and none is needed.
**Next.** The log also answers the phone that is offline.

### Step 4 · Catch up from the log

**Pressure.** A phone off for a night missed 300 messages, and a push to a closed connection goes nowhere.
**Block.** B-append-only-log again: each device stores the last position it has shown per conversation. On reconnect it asks for everything after that position. Messages are kept for 30 days, enough for any phone to return.
**Cost.** 30 days of messages is 160 GB × 30 = 4.8 TB online. A phone away longer than that must fetch older history from cold storage.
**Next.** Live phones still need the message pushed.

### Step 5 · Push to whoever is online

**Pressure.** The server that stored a message is rarely the server holding the receiver's connection.
**Block.** B-pub-sub: each connection server subscribes to a topic for itself; a delivery is published to the topic of the server the directory names, which pushes it down the open connection. B-idempotent-consumer on the phone: it keeps the ids it has shown and drops a repeat.
**Cost.** A push can be lost or doubled on the way (D02); the log catch-up repairs a loss, the id check removes a double.
**Next.** The log is too big for one machine.

### Step 6 · Split the log

**Pressure.** 4.8 TB online and 27,778 appends a second at the peak.
**Block.** B-hash-partition: place each conversation's lane by a hash of the conversation id, so one conversation stays on one node in one order while conversations spread evenly (D08).
**Cost.** "Every message I sent today" spans all nodes and needs its own index. The busiest group is still one node.
**Next.** Nothing more of our own: the ask has no message search and one Region, so no index and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 5 million open connections | B-session-state | API Gateway WebSocket APIs or an EC2 fleet, with ElastiCache as the directory |
| one name per message | B-unique-ids | ids made on the phone |
| order inside a conversation | B-ordering-keys, B-append-only-log | DynamoDB keyed by conversation id with a position sort key |
| offline phones catch up | B-append-only-log | the same table, read from a position |
| push to the right server | B-pub-sub, B-idempotent-consumer | SNS or an internal topic per server |
| room to grow | B-hash-partition | DynamoDB |

When a connection server dies, its 35,000 phones reconnect elsewhere, register again and read from their last position, so nothing is lost and nothing is shown twice. The weak spot is the reconnect storm: phones should wait a random second or two before coming back.

## Alternatives not taken

- Order by the sender's clock: no lanes, but phones disagree by seconds (D03). It wins nowhere a group talks fast.
- Store messages only until delivered: less storage, but a new phone has no history. It wins for messages meant to vanish.
- Poll every few seconds instead of open connections: simpler servers, but 5 million polls every 5 s is a million requests a second. It wins below ten thousand users.

## The six lenses, one line each

- Operational excellence: watch the time from send to delivery and the size of the reconnect wave after a deploy.
- Security: encrypt messages on the phone so servers hold only what they cannot read; sign each connection.
- Reliability: the log holds every message; push is only a shortcut that the catch-up repairs.
- Performance efficiency: one lookup and one push per delivery; no polling.
- Cost optimization: move messages older than 30 days to cheaper storage.
- Sustainability: drop connections idle for a day; phones reconnect when used.

## Referee

D03Clocks checks that cause and effect is found from message order, not from any clock, which is why positions and not times order a conversation. D02Silence checks that a caller cannot tell a lost reply from a slow one, which is why every message carries an id. D08Hashing checks that conversations spread evenly. The server count and storage are proposed: sums.
