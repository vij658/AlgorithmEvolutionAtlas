<!-- V2 · 2026-12-23 14:13 CST -->
# V7: second reader for Fact rows F100 to F119 and F001 to F025

An independent second reading of 45 Fact rows written by the first source readers (S1 and S4). Each source was fetched and read on 2026-12-23; no Fact row was changed. Running: 9 of 45 rows read, in card order.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F100 | ok | none | The timeouts article picks the acceptable false-timeout rate first and then the matching downstream percentile; its in-Region example is 0.1 percent and p99.9, as the row says. |
| F101 | ok | none | The article calls single-point retry best practice for low-cost control-plane and data-plane calls and gives five layers, three tries each, 243 times the database load; the article itself words it as three retries but its sum counts three attempts, as the row does. |
| F102 | ok | none | The article describes a local token bucket that allows free retries while tokens last, then a fixed rate, and dates the SDK change to 2016. |
| F103 | ok | none | The article adds jitter to backoff, suggests it for all timers and delayed work, and gives each host a fixed jitter value for scheduled work so repeated overload shows a pattern. |
| F104 | ok | none | The idempotency article says many AWS operations model the client request identifier as ClientToken, prefers a semantically equivalent reply, and says the SDK and CLI create one when none is given and reuse it on retries. |
| F105 | ok | none | The article returns a validation error on a parameter mismatch, stores the original parameters with the identifier, records token and change all or nothing, and keeps it for a limited time (for EC2, the resource's life plus an interval, no figure). |
| F106 | ok | none | The fallback article says Amazon almost never uses fallback because it is hard to test, may itself fail and can widen an outage, and prefers a more available primary path plus caller retries. |
| F107 | ok | none | The article recommends keeping needed data local ahead of the request and gives IAM role credentials pushed to EC2 instances that stay valid for many hours (no exact figure). |
| F108 | ok | none | The article says a fallback that must exist should be exercised in production, both paths run continuously, choosing at random between two returned answers, and that this then counts as failover. |

counts: ok 9, weak 0, wrong 0, unread 0
