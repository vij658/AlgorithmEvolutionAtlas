<!-- V2 · 2026-12-21 22:13 CST -->
# DS-096 · Decoupling a slow order page

## The ask

An order page calls stock, payment and email in one request, so slow email makes orders fail. Orders must succeed at 1,000 a minute with the least change to the code. The figures are invented and each is worked out.

- 1,000 orders a minute is 1,000 / 60 = 16.7 a second.
- Stock takes 50 ms, payment 300 ms, email 200 ms on a good day: 16.7 × 0.55 = 9.2 requests in flight (Q03).
- When email slows to 10 s, in flight becomes 16.7 × 10.35 ≈ 172.5 against a pool of 50 workers, and orders fail behind the email.
- An order once paid must get its confirmation email; no order may be charged twice.

DR-143 counts half-done orders without an outbox: orders a day × failure share.

## Version 1: one machine

One request does it all in a row: reserve stock, take payment, send the email, show the page. At a few orders a minute nobody notices. What breaks first is coupling: the order only succeeds if all three answer quickly, so the slowest and least important part, the email, decides whether a customer can buy.

## Then, one pressure at a time

### Step 1 · Send the email later

**Pressure.** A 10 s email holds every order for 10 s and fills the 50 workers at 172.5 needed.
**Block.** B-queue: the page reserves stock and takes payment, then puts "send confirmation for order X" in a queue and replies; a separate worker sends emails at its own pace. The page now holds 16.7 × 0.35 = 5.8 workers.
**Cost.** The email arrives seconds later rather than before the page loads; if the email service stops for 10 minutes, 16.7 × 600 ≈ 10,000 messages wait, and the oldest one's age is the number to watch.
**Next.** The order is saved and the message queued in two separate steps; a crash between them loses the email.

### Step 2 · Save the order and the message together

**Pressure.** If one in a thousand requests crashes between saving the order and queuing the message, that is 1,000 × 60 × 24 × 0.001 = 1,440 paid orders a day with no email.
**Block.** B-outbox: in one local transaction write the order and an outbox row holding the message; a relay reads the outbox and publishes each row, then marks it done.
**Cost.** One extra table and a relay to run; if the relay crashes after publishing and before marking, it publishes again, so consumers will see repeats.
**Next.** Email is one consumer; others want the same event.

### Step 3 · One event, many listeners

**Pressure.** Analytics and loyalty points also want to hear about each order, and adding each one to the page is more coupling.
**Block.** B-pub-sub: the relay publishes "order placed" once to a topic; email, analytics and loyalty each have their own queue and fail on their own; a new listener is added without touching the page.
**Cost.** The page no longer knows whether listeners succeeded; each listener's queue age must be watched on its own.
**Next.** Listeners will see some events twice.

### Step 4 · Safe to do twice

**Pressure.** The relay and the queue both deliver at least once; a customer who gets two confirmations is confused, and two loyalty credits cost money.
**Block.** B-idempotent-consumer: every event carries the order id; each listener records the id in the same write as its effect and skips ids it has seen. Keep the ids as long as redelivery is possible.
**Cost.** A small table of seen ids per listener, about 1,440,000 rows a day at this rate, trimmed after the redelivery window.
**Next.** Stock and payment are still called inside the request.

### Step 5 · Limits on the calls that stay

**Pressure.** Payment must stay in the request, since the page shows "paid"; if it hangs for 5 s, 16.7 × 5 = 83 workers are tied up and the pool runs out.
**Block.** B-timeout: stock gets 200 ms and payment 1 s, a little above their slow normal times; the payment call carries an idempotency key, so a retry after a timeout cannot charge twice.
**Cost.** A timeout does not prove the payment failed; the page says "we are confirming your payment" and a later check settles it.
**Next.** Some messages will never succeed, however often they are tried.

### Step 6 · A place for the messages that fail

**Pressure.** An email to a malformed address fails on every try; retried every 30 s it wastes 2,880 tries a day and blocks nothing but hides the problem.
**Block.** B-dead-letter: after 5 tries a message moves to a second queue with its error, an alarm fires on that queue's size, and someone fixes the cause and sends it back.
**Cost.** The second queue must be watched; left alone it is silent loss with a polite name.
**Next.** Nothing more: 16.7 orders a second needs no partitioning or second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| email off the order path | B-queue | SQS |
| order and message saved together | B-outbox | a table in the order database, DynamoDB Streams or a relay |
| many listeners on one event | B-pub-sub | SNS or EventBridge |
| repeats harmless | B-idempotent-consumer | a table of seen order ids |
| calls that stay are bounded | B-timeout | limits in the page's outgoing calls |
| failing messages kept and seen | B-dead-letter | SQS dead-letter queue, CloudWatch alarm |

If the email provider is down for an hour, orders keep succeeding; 60,000 messages wait, then drain when it returns, and customers get late but single confirmations.

## Alternatives not taken

- Make the email call faster with a cache or a better provider: no new parts, but the next slow call breaks orders again. It wins if email is the only side effect forever.
- Move everything, payment too, to queues: fully decoupled, but the page can no longer say "paid". It wins when orders are confirmed later anyway.
- A workflow engine for the whole order: clear steps and retries, more change than the ask allows. It wins when orders have many steps that must all finish.

## The six lenses, one line each

- Operational excellence: alarms on the outbox age, each queue's age and the dead-letter queue.
- Security: messages carry order ids, not card data; each listener reads only its queue.
- Reliability: orders succeed while email is down; nothing is lost between save and send.
- Performance efficiency: the page holds 5.8 workers instead of up to 172.5.
- Cost optimization: a queue and a topic at this rate cost little beside lost orders.
- Sustainability: emails are sent once, not retried without end.

## Referee

Q03Little checks that work in flight equals rate times time, which gives 9.2, 172.5 and 5.8. D07Idempotency checks that retries apply an effect once only when the key and the effect are written together. The outbox and backlog sums are proposed: sums.
