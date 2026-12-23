<!-- V8 · 2026-12-23 08:03 CST -->
# B-outbox · Outbox

Layer 5 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

An order service must save the order in its database and send an "order placed" message. Two systems, no shared transaction. Save and then crash before sending: the order exists and nobody is told. Send first and then fail to save: a message about an order that does not exist. If one run in a thousand fails between the two steps, a million orders a day leave 1,000 of them half done.

## The block

**Picture.** A clerk writes the sale in the ledger and clips a note "tell shipping" to the same page, in one stroke. A courier then walks the pages and delivers the notes.

**Rule.**
- in one local transaction write the order and an outbox row holding the message to send; they succeed or fail together
- a relay reads the outbox, or the database's change feed (its list of changes), and publishes each message to the queue
- after publishing, the relay marks the row done; if it crashes between the two, it publishes again, so consumers must be idempotent (B-idempotent-consumer, D07)
- publish in the order of the rows, or the messages for one key can arrive scrambled (B-ordering-keys)

**Cost.** One more table, a relay to run, and a delay equal to the relay's polling interval or feed lag. Delivery is at least once, never exactly once. The outbox grows while the relay is down.

**Breaks when.** The two writes cannot be in one transaction, as when the order and the outbox row live in different partitions of a store that cannot span them. Put them in one item, or use a store that can commit both together. It also breaks if nobody watches the outbox's age.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Replace an atomic step across two systems, which cannot be had cheaply, with an atomic step in one system and a delivery step that can be repeated. The outbox row is the promise that the message will be sent.

**Fact** (AWS, dated). F442: AWS Prescriptive Guidance presents the transactional outbox as the fix for dual writes, where a service updates its database and also sends a message, and the two can disagree. The event is written to an outbox table in the same database transaction; a separate process reads committed rows, sends them to a queue and deletes them once accepted. Standard SQS delivers at least once, so consumers should be idempotent. Change data capture, such as DynamoDB Streams, can replace the outbox table.

**Story** `[label: documented]` `[src: src-richardson-outbox, src-outbox-pg]`. Chris Richardson's pattern entry states the need plainly: a service must change its own database and tell a message broker, both or neither, as when it takes part in a saga or publishes a domain event, and a distributed transaction across the two is not an option (F490). His way out is to write the message into the database in the same local transaction and let a relay send it, accepting that the relay may send twice (F491). AWS's own guidance presents the same fix for dual writes (F442).

## On AWS

Pointers only: Amazon DynamoDB Streams (a change feed from a table) and Amazon RDS (a relational database whose one transaction can cover both rows). Look up how long a feed keeps changes and in what order.

## In numbers

DR-143: half-done orders a day = 1,000,000 × 0.001 = 1,000 without an outbox, and 0 with one, at the price of a few repeated messages.

## Referee

D07Idempotency lets clients retry payments through a lossy channel with a server that can crash after applying, and checks that the effect stays single only when the record is stored with the effect (D07). BkOutbox runs a million orders with one run in a thousand dying between the two steps: two stores leave 1,000 half done, one transaction none. It also sends 10,000 rows with a relay that dies between publishing and marking (100 repeats, none lost), and fills the outbox while the relay is down.
