<!-- V8 · 2026-12-23 03:54 CST -->
# B-dead-letter · Dead-letter queue

Layer 5 · level 2 · lenses: ops, rel · keep or derive: DERIVE

## The pressure

One message in the queue can never succeed: its format is wrong. The consumer fails, puts it back, takes it again. Either it blocks the line, or it goes round for ever, and a message retried every 30 s wastes 86,400 ÷ 30 = 2,880 attempts a day. A hundred such messages would waste 288,000. Failing because of the message is different from failing because of the world (D02), and the two need different treatment.

## The block

**Picture.** The undeliverable-mail tray in a post office. A letter with no valid address does not stop the van; it goes to the tray, where a person looks at it.

**Rule.**
- count how many times each message has been delivered
- after N tries (5, say) move it to a second queue, with the reason for the failure kept beside it
- watch the size and age of that second queue and alarm on it (B-alarm)
- someone or something examines it, fixes the cause, and sends the messages back
- the second queue keeps its messages longer than the first, so they do not vanish while you investigate

**Cost.** Somebody has to look. Messages in the tray are late or never done, and sending them back repeats their earlier effects unless the consumer is idempotent (B-idempotent-consumer).

**Breaks when.** The tray is never watched: that is silent data loss with a polite name. Or N is too small and a short outage sends good messages to it in thousands: with 5 tries 30 s apart, a ten-minute outage sends every message that arrives in its first eight minutes there.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A line that cannot tell a bad message from a bad moment stops on every bad message. Counting tries and setting aside the repeat failures is the cheap way to tell the two apart.

**Fact** (AWS, dated). F113: Amazon teams track the age of queued messages as an early warning, alarm on dead-letter queue contents, and have a consumer heartbeat or stop before the SQS visibility timeout ends, because otherwise a second consumer can process the same message in parallel. F706: The SQS Developer Guide states that a FIFO queue scans the first 120,000 messages to find message groups it can serve, so a large backlog in one group keeps later messages of other groups waiting until it clears. Its advice is a dead-letter queue, so a message that keeps failing moves aside. The guide figure is 120,000, not the 20,000 that F114 takes from a 2019 article.

**Story** `[label: documented]` `[src: bl-17]`. Amazon's article on queue backlogs shows how one message that can never be processed hurts a whole queue: code that fails without deleting it leaves it in flight until the visibility timeout ends, and then it comes back again (F492). The remedy it describes is a limit on retries and a dead-letter queue where such messages are set aside, looked at, and reprocessed after a fix, with an alarm on anything that lands there (F492, F113).

## On AWS

Pointers only: Amazon SQS dead-letter queues and their redrive. Look up how the delivery count is set and how long messages are kept.

## In numbers

DR-138: wasted attempts a day = 86,400 ÷ 30 = 2,880 for one poison message; with N = 5 it costs at most 5.

## Referee

D02Silence lists every world of a lossy call (request lost or slow, callee crashing, reply lost) and checks that a caller who hears nothing cannot tell them apart (D02). BkDeadLetter replays a day of retries: one message that never succeeds costs 2,880 attempts, 100 cost 288,000, a limit of 5 caps them at 500. It shows a poison head blocking its lane, 480 of 600 good messages sent to the tray in a ten-minute outage, and an unwatched tray losing everything.
