<!-- V3 · 2026-12-23 08:41 CST -->
# DS-047 · Live updates to browsers

## The ask

A million browsers stay connected to a live sports site. When a score changes, every browser that follows that match must show it within one second. The figures are invented and each is worked out.

- 1,000,000 open connections, each following 5 of 10,000 matches: on average 1,000,000 × 5 / 10,000 = 500 followers a match.
- 100 updates a second across all matches × 500 followers = 50,000 messages a second; at 500 bytes each, 50,000 × 500 = 25 MB a second, 200 Mbps.
- The final of the season has 200,000 followers, so one goal is 200,000 messages that must all leave within a second.
- A browser that loses its connection reconnects on its own.

proposed: servers = ceil(1,000,000 / (50,000 × 0.7)) = 29, if one server holds 50,000 connections (DR-107 is the same shape: ceil(rate / (per machine × target))).

## Version 1: one machine

One server keeps every browser's connection open and, when a score arrives, writes it to each browser that follows the match. It works for a few thousand fans. What breaks first is the count of connections: if one server holds 50,000, a million is twenty servers' worth, and that one server's restart drops every fan at once.

## Then, one pressure at a time

### Step 1 · Many connection servers behind one name

**Pressure.** 1,000,000 connections against 50,000 a server.
**Block.** B-load-balancer, balancing by connection: one name in front of ceil(1,000,000 / 35,000) = 29 servers run at 70 percent, so about 34,483 browsers each. B-sizing sets the count from the peak, not from a quiet evening.
**Cost.** Connections live for hours, so a new server only gets new arrivals; the balancer cannot even out the old ones without closing them.
**Next.** Each server knows only its own fans; a server lost is 34,483 fans lost.

### Step 2 · Keep who follows what outside the server

**Pressure.** When a server dies, 34,483 browsers reconnect to other servers, which do not know which matches they follow.
**Block.** B-session-state: the browser keeps a session id; a shared store maps it to the 5 matches, 1,000,000 sessions × about 1 KB = 1 GB. Any server can resume a fan after one lookup. Browsers wait a random time of up to 10 s before reconnecting, so the storm comes at 34,483 / 10 = 3,448 a second, not all at once.
**Cost.** One lookup per reconnect, and if the store is down nobody can resume; the page still loads and shows scores by polling.
**Next.** Fans are spread over 29 servers; the source of scores does not know which.

### Step 3 · One publish reaches every server

**Pressure.** The scoring service would have to know which of 29 servers hold followers of each match and call them one by one.
**Block.** B-pub-sub: the scoring service publishes each update once to the match's topic; every connection server subscribes to the topics its own fans follow, and adds or drops a topic as fans come and go.
**Cost.** Each update becomes one delivery per subscribing server; a popular match reaches all 29. Delivery is at least once, so an update may arrive twice; each carries a match id and a sequence number, and a browser ignores a number it has already shown.
**Next.** Each server now holds an update and a list of local fans.

### Step 4 · Write the update to every follower

**Pressure.** One goal in the final means 200,000 messages within a second, about 200,000 / 29 = 6,897 a server.
**Block.** B-fan-out-write: each server keeps a local index from match to its open connections and writes the update to each. If a server writes 100,000 messages a second (an invented speed), its share takes 6,897 / 100,000 = 0.069 s, 69 ms.
**Cost.** The work is paid on each update, multiplied by followers, and a fan who never looks at the tab still gets every message.
**Next.** The server writes fast; some browsers read slowly.

### Step 5 · Slow browsers must not sink a server

**Pressure.** A phone on a weak signal stops taking messages for a while, and in the busiest minute of the final say 5 a second are sent to each fan (an invented worst case; the average is 50,000 / 1,000,000 = 0.05 a second). Without a limit its queue grows for ever, and a server with thousands of such phones runs out of memory.
**Block.** B-backpressure: bound each connection's buffer at 100 messages, which 5 a second fills in 100 / 5 = 20 s; then drop the queued scores and send only the latest one, since an old score has no value. The worst case per server is 34,483 × 100 × 500 bytes = 1.7 GB, known in advance.
**Cost.** A slow fan skips intermediate scores, and the server must track each buffer's length.
**Next.** Nothing more: there is no data to split, and the order of scores holds per match through the sequence number, so no agreement is needed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a million connections spread over servers | B-load-balancer, B-sizing | Network Load Balancer, or API Gateway WebSocket APIs |
| resume a fan after a lost server | B-session-state | ElastiCache or DynamoDB |
| one publish reaches every server | B-pub-sub | SNS, or ElastiCache channels |
| each update written to each follower | B-fan-out-write | EC2 Auto Scaling for the connection servers |
| slow browsers cost bounded memory | B-backpressure | the connection servers' own code |

When a connection server fails, its 34,483 fans reconnect over 10 s, resume from the session store and miss at most a few updates, which the next score corrects. A failure of the topic layer is the worst: browsers then fall back to asking every few seconds.

## Alternatives not taken

- Browsers poll every second: no open connections to hold, but 1,000,000 requests a second, mostly with no news. It wins below about 10,000 fans.
- Fan out on read: each server asks for the latest scores of its fans' matches on a timer; simpler, but the one-second promise becomes the timer. It wins when scores change rarely.
- One topic per fan: exact delivery, but a million topics and a publish per fan. It wins for private messages, not shared scores.

## The six lenses, one line each

- Operational excellence: watch connections per server, delivery delay at the 99th percentile, and buffers at their bound.
- Security: a browser can follow only public matches; the session id is signed so it cannot be changed.
- Reliability: reconnect with jitter, resume from the shared store, and a polling fallback.
- Performance efficiency: one goal costs each server 69 ms of writing, well inside the second.
- Cost optimization: idle connections cost memory, so close tabs hidden for an hour.
- Sustainability: send only the changed score, not the whole match page.

## Referee

Q07FanOut checks that a request waiting for n parallel calls, each slow with probability p, is slow with probability one minus (1 − p) to the n; a goal must reach all 29 servers, so with a 1 percent chance each, 1 − 0.99^29 = 25 percent of goals meet one slow server, and then only that server's 1 in 29 of the fans see the update late. The server count, the buffer bound and the fan-out times are proposed: sums.
