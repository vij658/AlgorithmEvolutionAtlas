<!-- V1 · 2026-12-23 15:45 CST -->
# Layer 7 · Act

A grounded answer is still only words. It cannot file the form, run the sum or send the message. The repair is to let the model ask and let the program do.

First the answer takes a shape that code can read (B-structured-output). Then it names a function and its arguments (B-tool-call), and the result goes back in so that it can decide again (B-agent-loop). A loop needs brakes: limits on steps, tokens and time (B-step-budget), actions that are safe to repeat (B-repeat-safe-action), and a person before anything that cannot be undone (B-approval-gate). Then the arithmetic bites: steps that rarely fail make long tasks that often fail (B-multi-step-success).

So write a plan first (B-plan-then-act) and check each result (B-check-and-retry). Shrink a history that outgrows the window (B-context-compaction), keep notes outside it (B-external-memory), agree on one way to describe tools (B-tool-protocol) and hand parts of the work to other loops (B-delegated-agents).

What breaks next: it acts, and nobody yet knows how often it acts well.
