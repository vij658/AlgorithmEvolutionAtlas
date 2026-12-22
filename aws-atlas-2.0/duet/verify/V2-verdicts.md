<!-- V1 · 2026-12-21 22:10 CST -->
# V2: second reader for the AWS service facts F430, F431, F700 to F737

Each source page was read through the fetch tool's stored copy (retrieval dates are in Doubts where they matter). No Fact row was changed.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F430 | ok | nothing | Page says a new account starts with one identity holding full access, and advises root only for tasks that need it. |
| F431 | ok | nothing | Page says the service rebuilds the signature and runs the request only on a match; SDK and CLI sign with the keys you give. |
| F700 | ok | nothing | Three operations, both headers, and the delete-marker rule for If-None-Match in versioned buckets all match. |
| F701 | weak | last clause | Codes 412, 404 and 409 and first-to-finish match; the page says to start a new multipart upload only after the delete race (409 or 404), not after every failed completion. |
| F702 | ok | nothing | Three operations, check against the latest version, the exception name, ALL_OLD and the empty default all match. |
| F703 | ok | nothing | Capacity is still used (size of the existing item, at least 1), the error gives no amount, and the same-attribute idempotency rule matches. |
| F704 | weak | "different groups move independently" | Page states one-at-a-time strict order within a group and fair queues in standard queues; it implies but does not say that groups move independently. |
| F705 | ok | nothing | 5-minute interval, body hash when no ID is given, and tracking after delete all match. |
| F706 | ok | nothing | Page gives 120,000 scanned messages, the blocking effect and the dead-letter advice. |
| F707 | ok | nothing | No group quota, unlimited backlog, 120,000 in flight, no error at the limit, Support can raise it. |
| F708 | ok | nothing | At-least-once with occasional duplicates and best-effort order; exactly-once and order within a group for FIFO. |
| F709 | ok | nothing | 300 calls per second per method, 3,000 messages with batches of 10, 30,000 in high throughput mode, "very high, nearly unlimited" for standard. |

counts so far (12 of 40): ok 10, weak 2, wrong 0, unread 0
