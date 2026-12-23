<!-- V5 · 2026-12-23 00:34 CST -->
# B-serialization-framing · Serialization and framing

Layer 1 · level 2 · lenses: perf, rel · keep or derive: KEEP

## The pressure

A request and its response (B-request-response) travel as bytes, not as objects. The receiver does not get one message per read: a 200-byte message may arrive in three pieces, or two messages may arrive glued into one read. Messages can also arrive late, twice or not at all (D02). A reader that treats each read as one message breaks on the first busy afternoon.

## The block

**Picture.** A train of parcels on a belt. Each parcel has a label on the front that says how long it is. The reader reads the label, waits until that many bytes have come, cuts there, and starts on the next label.

**Rule.**
- serialize: a value becomes bytes by a fixed, written-down layout, and the same layout turns the bytes back into the same value
- frame: every message carries its own end, either a length in front or a marker that cannot appear inside the body
- a 4-byte length in front costs 4 ÷ (4 + 200) = 1.96 percent on a 200-byte message and allows bodies up to 2³² − 1 bytes
- the reader keeps the leftover bytes of a read for the next message (LC-0158)

**Cost.** A few bytes and a little CPU on every message, plus a format that both sides must agree on and change together.

**Breaks when.** A marker can occur in the body and is not escaped: a name that holds the separator splits into two records (LC-0271 avoids this with a length). Or one side adds a field the other side cannot read, so an old reader rejects every new message.

**Unlocks.** Nothing stands on it in the tree yet; LC-0157, LC-0158, LC-0271, LC-0297, LC-0449 and LC-0604 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Any channel that delivers bytes in arbitrary chunks needs the message boundary carried inside the bytes, because nothing else on the wire marks it.

**Fact** (AWS, dated). F447: An Amazon SQS message can hold from 1 byte to 1,048,576 bytes (1 MiB). For bigger payloads the SQS Extended Client Library for Java or Python stores the payload in S3 and sends a reference to it, up to 2 GB and only with synchronous clients. One batch request carries at most 10 messages.

**Story** `[label: documented]` `[src: src-birrell-rpc-1984]`. In Birrell and Nelson's 1984 remote procedure call design, a user stub packs the procedure and its arguments into packets and a server stub unpacks them into an ordinary local call. A tool generated the stubs from interface modules, so nobody wrote the packing code by hand (F501).

## On AWS

Pointers only: Amazon Kinesis Data Streams and Amazon SQS (each record or message has its own boundary, so look up how big one may be), and API Gateway (where a request body's format is declared).

## In numbers

proposed: overhead = 100 × h ÷ (h + m), with a header h = 4 bytes and a body m = 200 bytes, gives 1.96 percent.

More drills: DR-051, DR-052.

## Referee

D02Silence lists every way a request and its reply can be lost, slowed or duplicated; it backs the pressure above, not the framing rule itself. BkSerializationFraming frames seeded bodies and records, reads them back from random chunks and from every way of cutting a short stream, checks the largest body each header width allows, replays DR-051 and DR-052, and shows that an unescaped marker breaks exactly the bodies that hold it.
