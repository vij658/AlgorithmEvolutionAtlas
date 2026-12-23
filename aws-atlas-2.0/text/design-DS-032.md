<!-- V4 · 2026-12-23 05:34 CST -->
# DS-032 · Email service

## The ask

Receive, store and search the mail of ten million mailboxes, and never lose a message once it has been accepted. The figures are invented and each is worked out.

- 10,000,000 mailboxes receiving 40 messages a day: 400,000,000 ÷ 86,400 = 4,630 a second, 13,889 at three times the average.
- An average message with its attachments is 50 KB: 400,000,000 × 50 KB = 20 TB a day, 7.3 PB a year.
- Its headers (sender, subject, date, folder) are about 1 KB: 400 GB a day.
- The inbox list appears in under 200 ms; search within a mailbox answers in about a second.

DR-136 is the same sum: backlog = (arrivals − service) × seconds = (13,889 − 8,000) × 1,800 = 10.6 million messages after a 30-minute peak.

## Version 1: one machine

One mail server writes each message as a file in a folder per mailbox and keeps a small table of headers. It works for a company of fifty. What breaks first is storage: 7.3 PB a year cannot sit on one machine's disks, and one disk failure loses mail that was already accepted.

## Then, one pressure at a time

### Step 1 · Bodies as objects

**Pressure.** 20 TB of message bodies a day, which must not be lost once accepted.
**Block.** B-object-storage: each message, with its attachments, is one object, named by mailbox and message id, and never changed after it is written. The store keeps copies across zones, so one disk or machine is not one loss (F002).
**Cost.** An object is read whole; listing a mailbox by reading bodies would be hopeless.
**Next.** The inbox needs a small, ordered list.

### Step 2 · Headers as ordered records

**Pressure.** Showing the newest 50 messages must not touch 50 KB bodies.
**Block.** B-record-store: one 1 KB header record per message, kept in an ordered index on mailbox, folder and date; the inbox is one short range read, a few page reads at most.
**Cost.** Header and body are two writes in two stores; the header is written last, so a message appears only once its body is safe.
**Next.** 400 GB of headers a day outgrows one machine.

### Step 3 · Cut by mailbox

**Pressure.** Headers grow by 400 GB a day, and 13,889 messages a second arrive at the peak.
**Block.** B-hash-partition: a mailbox is placed by a hash of its id over 100 stores, 100,000 mailboxes each; every query of one mailbox touches one store.
**Cost.** Anything across mailboxes, such as finding every copy of a spam wave, must ask all 100 stores.
**Next.** Arrivals come in waves the stores cannot follow.

### Step 4 · Accept now, store soon

**Pressure.** Delivery workers store 8,000 messages a second; at the 13,889 peak a sending server kept waiting will time out and try again later.
**Block.** B-queue: the receiving servers write each message to a durable queue and say "accepted" at once; delivery workers take from the queue at their own pace. A 30-minute peak leaves 10.6 million queued, which drains at night, with 2,000 a second arriving, in 10,600,000 ÷ (8,000 − 2,000) = 1,767 seconds.
**Cost.** A queued message is accepted but not yet visible; the age of the oldest message is the number to alarm on. A worker that crashes mid-delivery gets the message again, so the message id makes a second delivery harmless (D07).
**Next.** Outgoing mail meets other people's busy servers.

### Step 5 · Back off from busy receivers

**Pressure.** A large provider answers "try later" to a burst of outgoing mail; immediate retries from all our senders keep it refusing.
**Block.** B-retry-jitter: retry after 1 minute, then 2, 4 and so on up to a few hours, each wait chosen at random below its bound, and give up after a few days with a bounce to the sender.
**Cost.** Mail to a busy provider can be hours late, and a queue of pending retries must be kept and watched.
**Next.** Users look for old mail by its words.

### Step 6 · Search inside a mailbox

**Pressure.** Finding "invoice March" by scanning a mailbox of 50,000 headers and bodies takes far longer than a second.
**Block.** B-secondary-index and B-inverted-index: a second arrangement of the same messages by word, each word listing the messages that hold it, kept per mailbox on the same partition and built from the stream of new messages after they are stored.
**Cost.** Writes multiply: every message costs a write per index, and a message of 200 distinct words touches 200 lists, so 13,889 messages a second would make 13,889 × 200 = 2,777,800 list updates a second, or 27,778 on each of the 100 stores, if each message went straight into the big index. The block's remedy is to gather new mail in a small fresh index on each store and merge it into the big one later, so a message just received may not be found for a few seconds.
**Next.** Nothing more of our own: one mailbox lives in one place, so no agreement across stores is needed, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| bodies never lost | B-object-storage | Amazon S3 (F002) |
| inbox in one range read | B-record-store | DynamoDB or Aurora |
| millions of mailboxes | B-hash-partition | partition key on mailbox id |
| peaks absorbed | B-queue | Amazon SQS |
| polite retries to other servers | B-retry-jitter | the sending program |
| search by word | B-secondary-index, B-inverted-index | Amazon OpenSearch Service |

When a zone of delivery workers fails, the queue holds the messages and the other zones drain them; nothing accepted is lost because acceptance means "in the queue", and the queue keeps copies. Users see new mail later, not never.

## Alternatives not taken

- Everything in one database, bodies included: one system to run, but 7.3 PB a year in a store priced for small records. It wins at thousands of mailboxes.
- Accept only when stored: no queue, but senders time out at every peak. It wins when peaks are below 8,000 a second.
- One search index across all mailboxes: one system, but every search touches every shard and one user's mail sits beside another's. It wins nowhere for private mail.

## The six lenses, one line each

- Operational excellence: alarm on the oldest queued message and on bounces per provider.
- Security: each mailbox readable only by its owner's identity; bodies encrypted at rest.
- Reliability: acceptance means a durable queue, and storage keeps copies over zones.
- Performance efficiency: the inbox reads headers, never bodies.
- Cost optimization: move old bodies to colder storage classes.
- Sustainability: drop spam before it is stored.

## Referee

Q04Queue checks that waits grow without bound as a server nears full load, which is why delivery stays below its 8,000 and the queue takes the peak. D07Idempotency checks that a repeated delivery has one effect only when keyed by its id. The backlog and drain times are proposed: sums.
