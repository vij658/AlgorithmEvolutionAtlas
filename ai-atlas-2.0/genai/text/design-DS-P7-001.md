<!-- V1 · 2026-12-23 16:29 CST -->
# DS-P7-001 · A refund assistant for an online shop

## The ask

An online shop lets an assistant settle refund requests from start to end: read the order, check it against the shop's rules, pay the refund, and write to the customer. Assume, as design choices and not measurements: 2000 requests a day; a task of eight steps when nothing goes wrong; each step right with chance 0.98; a test outside the model that catches 0.9 of wrong results, with two tries a step; 0.05 of refunds above the amount that needs a person; 0.002 of replies lost on the way back; 3000 tokens of instructions, tools and request on every call and 400 more per step; a cap of twelve steps. How often does it go right, how much does a person do, and what does it read?

## The walk

The data flows through these blocks.

1. B-structured-output makes every model reply a record that the program can read and check.
2. B-tool-call runs only checked requests to four tools: read the order, read the rules, refund, write to the customer.
3. B-agent-loop asks, runs, appends and asks again until the model writes a final line.
4. B-check-and-retry tests each result outside the model: the order exists, the amount matches the order, the rules allow it.
5. B-multi-step-success says what those tests are worth over the whole task.
6. B-approval-gate stops a refund above the limit and shows the person the exact record.
7. B-repeat-safe-action gives each refund a key kept by the payment side, so a lost reply never pays twice.
8. B-step-budget caps steps, tokens and time so a stuck task stops and is handed to a person.
9. B-context-compaction keeps a long task under its window, and B-external-memory writes every step down so nothing summarised away is lost.

## The numbers

Without checks, eight steps at 0.98 are all right with chance 0.851 (drill DR-P7-025): about one task in seven needs a person. With the outside test and two tries, a step ends right with chance 0.99764 (drill DR-P7-026), and the task with 0.981 (drill DR-P7-027). That still leaves about 37 tasks a day that go wrong (drill DR-P7-028), mostly through the wrong results the test misses, which is why the last step, the refund, also goes through the gate when it is large and through the keys always.

A person answers about 100 questions a day (drill DR-P7-029), one for every refund above the limit. At the 1.5 minutes a question assumed in PR-P7-004 (drill DR-P7-015) that is part of one person's day, and the limit is the dial between questions and unseen money.

Without keys, about 4 refunds a day would be paid twice (drill DR-P7-030). With keys kept where the payments are, none.

Input. One eight-step task reads 35200 tokens (drill DR-P7-031), and 2000 tasks a day read 70400000 (drill DR-P7-033). A task stopped at the cap of twelve steps reads 62400 (drill DR-P7-032), so the cap bounds the worst case at less than twice the normal one. If a long task's first six steps are replaced by a summary of 600 tokens, the twelve steps read 51600 instead (drill DR-P7-034).

## What can go wrong

The step chance and the catch rate are assumptions: they are measured on past requests before the assistant is trusted, and again after every change of model or rules. A customer's message is text in the model's input; if it says to refund more, the amount check and the gate are what stop it, not the model's good sense. A tool that fails often makes the loop spend its budget on retries; the budget then stops it and a person takes over.

## Alternatives not taken

- One long prompt with all four tools and no outside checks. Simpler, but about one task in seven would be wrong (drill DR-P7-025), and a lost reply could pay twice.
- Plan every step first with B-plan-then-act. Cheaper in input, but the refund amount depends on what the order and the rules say, so the plan would have to change on most tasks.
- A person approves every refund. Safe, but 2000 questions a day instead of about 100, and the assistant then saves little.
