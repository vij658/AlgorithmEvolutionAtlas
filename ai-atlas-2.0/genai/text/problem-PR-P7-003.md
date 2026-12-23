<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-003 · Twenty steps, each nearly sure

## The ask

A task takes twenty steps and each step is right with chance 0.95, independently of the others. What is the chance the whole task is right? What do three tries a step give back when a check can tell a wrong result every time, and when it catches only 0.8 of wrong results? What must each step reach for a fifty-step task to be right nine times in ten?

## The walk

B-multi-step-success multiplies: a task is right only if every step is, so the chances of the steps multiply. B-check-and-retry adds a test outside the model to one step. A result the test refuses is noted in the history and the step is tried again, up to a limit. A right result is never refused, so what is lost is a wrong result the test misses, or every try refused.

## The answer

```java
import atlas.*;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class StepsMultiply {
    public static void main(String[] args) {
        double[] steps = new double[20];
        Arrays.fill(steps, 0.95);
        System.out.println(MultiStepSuccess.multiStepSuccess(steps));
        Arrays.fill(steps, MultiStepSuccess.withRetries(0.95, 3));
        System.out.println(MultiStepSuccess.multiStepSuccess(steps));
        double[] odds = CheckAndRetry.odds(0.95, 0.8, 3);
        System.out.println(Arrays.toString(odds));
        Arrays.fill(steps, odds[0]);
        System.out.println(MultiStepSuccess.multiStepSuccess(steps));
        System.out.println(MultiStepSuccess.neededPerStep(0.9, 50));

        // one checked step: the first request is wrong, and a test outside the model refuses it
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("square", new ToolCall.Tool(new String[][] {{"x", "integer"}},
                a -> String.valueOf((Long) a.get("x") * (Long) a.get("x"))));
        Function<String, String> model = input -> input.contains("rejected: ")
                ? "{\"tool\":\"square\",\"x\":13}" : "{\"tool\":\"square\",\"x\":12}";
        Function<String, String> fault = r -> r.equals("169") ? null : "not the square of 13";
        System.out.print(CheckAndRetry.checkAndRetry(model, "square 13", "", tools, fault, 3));
    }
}
```

Twenty steps at 0.95 are all right with chance 0.358 (drill DR-P7-007). For comparison, twenty steps at 0.99 give 0.818 (drill DR-L7a-007): a small gap a step becomes a large gap a task.

With a perfect check and three tries, one step fails only if all three tries do, so it is right with chance 0.999875 (drill DR-P7-008) and twenty such steps with 0.9975 (drill DR-P7-009). The check, not the model, did that.

With a check that catches 0.8 of wrong results, a step ends right with chance 0.98952 (drill DR-P7-010), and twenty steps with 0.810 (drill DR-P7-011). A step accepts a wrong result with chance 0.010416 (drill DR-P7-012), and nothing is accepted after three tries only rarely. Retries cannot fix what the check cannot see: the misses of the checker now set the task's chance. The lane drill DR-L7b-001 makes the same point at 0.9 a try: 0.97776.

To be right nine times in ten over fifty steps, each step must reach 0.99790 (drill DR-P7-013); over twenty, 0.99475 (drill DR-L7a-008).

The last lines of the program show one checked step. The model first asks for the square of 12, the test refuses 144, the refusal is written into the history, and the next try asks for 13 and gets 169, which the test accepts. Both calls ran: a check after the fact does not undo an action, which is why steps that cannot be undone need the approval gate of PR-P7-004 instead.
