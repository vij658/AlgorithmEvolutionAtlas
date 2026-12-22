<!-- V3 · 2026-12-21 22:12 CST -->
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
| F710 | ok | nothing | Pay as you go with no commitment or upfront cost, per-second billing for Linux, RHEL and Windows, and a 60-second minimum in the table. |
| F711 | ok | nothing | One- or three-year spend per hour; up to 66 percent for Compute (any Region, family, OS, plus Fargate and Lambda) and 72 percent for EC2 Instance plans (one family in one Region). |
| F712 | ok | nothing | Reserved Instances called older with Savings Plans advised instead, newer families may lack them, Spot up to 90 percent off, Savings Plans do not cover Spot. |
| F713 | ok | nothing | Two-minute notice through EventBridge and instance-action metadata, best effort, no two-minute lead with hibernation, check every 5 seconds. |
| F714 | weak | list of current types | Classic as previous generation, spreading over targets in one or more zones and healthy-only routing all match; the page copy also lists Elastic Load Balancing for Envoy among current-generation types, which the claim leaves out. |
| F715 | ok | nothing | Application layer with path routing, layer 4 TCP and UDP from the layer-4 header, GENEVE appliances with no layer named, Classic at either layer. |
| F716 | ok | nothing | The page names the same nine policies; multivalue gives up to eight healthy records at random; AZ-affinity also falls back through a zone group, a detail the claim skips without being wrong. |
| F717 | ok | nothing | Checks run on a schedule, probe the health check's endpoint and not the record value, an unhealthy pick is dropped and chosen again, a record with no check counts as healthy. |
| F718 | ok | nothing | Per-request billing, nothing for idle throughput, default and recommended, 4,000 writes and 12,000 reads for a new table, double the previous peak, 30 minutes. |
| F719 | ok | nothing | Hourly bill for set capacity, 4 KB per read unit (one strong or two eventual reads), 1 KB per write unit, sizes rounded up. |
| F720 | ok | nothing | Target between a minimum and maximum, two minutes in a row, 70 percent suggested, on by default from the console, 40,000 account units, four switches to on-demand in a rolling 24 hours. |
| F721 | ok | nothing | 1,000 environments per 10 seconds per function per Region (10,000 requests per second), refilled gradually without saving up, up to the account limit, 429 on throttle, reserved concurrency caps a function. |
| F722 | ok | nothing | 1,000 per Region raisable to tens of thousands, new accounts lower, 1,800 seconds, 128 to 10,240 MB, 6 MB sync each way and 1 MB async. |
| F723 | weak | "changing the account email, root password or root access keys" | The page limits those three changes to standalone accounts outside an organization, and says an organization's management account can also fix the deny-all S3 and SQS policies of member accounts; the rest of the list matches. |
| F724 | weak | "removing root credentials after use" | Advice against everyday use, an Identity Center admin, deleting unneeded keys and MFA enforced but registered by the customer all match; for member accounts the page copy says root credentials can be removed centrally and new member accounts have none, with no "after use" wording. |
| F725 | ok | nothing | Events from an identity or a service through console, SDKs or command line; management, data, network activity and Insights; CreateSubnet, console sign-in, S3 object calls and Lambda Invoke; management only by default. |
| F726 | weak | last sentence | 90 days, one Region at a time, no charge, no data, Insights or network events, and trail, event data store or Lake for more all match; the "not in call order" sentence is on the CloudTrail concepts page, not this one. |
| F727 | ok | nothing | 1,000 records and 1 MB per second in, 5 reads and 2 MB per second out, 256-character key, MD5 to hash ranges, on-demand scales by itself, provisioned bills per shard per hour. |
| F728 | ok | nothing | Sequence number unique per partition key within a shard and generally rising; one consumer instance per shard keeps shard order. |
| F729 | ok | nothing | 24 hours by default, up to 8,760 hours (365 days), extra charge above 24 hours, pricing page for the amount. |
| F730 | ok | nothing | The page names the same classes with the same uses, and advises against Reduced Redundancy. |
| F731 | ok | nothing | Eleven nines for every class but Reduced Redundancy (99.99), the same availability figures, 99.99 after restore for the two colder Glacier classes, and three or more zones for all but the one-zone classes. |
| F732 | ok | nothing | 30, 30, 90, 90 and 180 days, none for the other three, 128 KB minimum and per-GB retrieval for Standard-IA, One Zone-IA and Instant Retrieval, 40 KB metadata and a restore for the colder two. |
| F733 | ok | nothing | Synchronous standby in another zone that serves no reads (read replica or Multi-AZ cluster instead) and higher write and commit latency. |
| F734 | ok | nothing | The trigger list, the DNS switch, typically 60 to 120 seconds, longer with large transactions, reconnect, and a Java DNS cache of at most 60 seconds all match. |
| F735 | ok | nothing | Logically isolated network you define, subnet in a single zone, internet gateway to the internet, endpoint with no internet gateway or NAT device. |
| F736 | ok | nothing | Outbound only from a private subnet, public type in a public subnet with an Elastic IP through the internet gateway, private type to other VPCs or on premises with no Elastic IP, always started from inside. |
| F737 | ok | nothing | Prices differ by Region from local land, fibre, power and taxes; cheaper Region where requirements allow, count data transfer, move only when the forecast saving beats the cost of moving. |

counts: ok 34, weak 6, wrong 0, unread 0
