<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-002 · A loop that sums a list and a loop that never ends

## The ask

A task asks for the sum of 17, 25 and 58, and the only tool adds two numbers. A stand-in for the model reads its whole input each time and writes the next request. Run it in the agent loop. Then give the loop a stuck model that repeats a request missing an argument, and stop it, first by a cap on steps and then by a cap on tokens. How fast does the input grow, and how many steps fit under a cap?

## The walk

B-agent-loop asks the model, runs the request through B-tool-call, appends the call and its result to the history, and asks again until the model writes a final line. It never ends by itself. B-step-budget wraps the same loop in three limits, steps, tokens and time, each tested before the next call, so a stuck loop stops with a reason instead of spending without end.

## The answer

```java
import atlas.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

public class SumAndStop {
    public static void main(String[] args) {
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("add", new ToolCall.Tool(new String[][] {{"a", "integer"}, {"b", "integer"}},
                a -> String.valueOf((Long) a.get("a") + (Long) a.get("b"))));
        long[] xs = {17, 25, 58};
        // a stand-in for a model: it reads the whole input and writes the next request
        Function<String, String> model = input -> {
            int done = input.split("\nresult: ", -1).length - 1;
            long total = done == 0 ? 0 : Long.parseLong(input.substring(input.lastIndexOf("result: ") + 8).trim());
            return done == xs.length ? "final: " + total
                    : "{\"tool\":\"add\",\"a\":" + total + ",\"b\":" + xs[done] + "}";
        };
        System.out.println(AgentLoop.agentLoop(model, "add 17, 25 and 58", tools));

        // a stuck model repeats a request that always fails; agentLoop alone would never return
        Function<String, String> stuck = input -> "{\"tool\":\"add\",\"a\":1}";
        ToIntFunction<String> count = s -> s.length() / 4 + 1;
        System.out.println(StepBudget.stepBudget(stuck, "add 1 and 2", tools, count, 20, 10, 1_000_000, 60_000, () -> 0L));
        System.out.println(StepBudget.stepBudget(stuck, "add 1 and 2", tools, count, 20, 100, 300, 60_000, () -> 0L));
    }
}
```

The first loop makes three add calls, 0 plus 17, 17 plus 25, 42 plus 58, and the fourth call reads the last result and writes final: 100, so the program prints 100. The stuck model gets error: need exactly 2 fields every time and never writes a final line. With ten steps allowed the budget prints stopped: steps; with a cap of 300 tokens, counted here as a quarter of the characters, it prints stopped: tokens before the step limit is reached.

The input grows with every step, because each call reads all the steps before it. With 2000 tokens of task and tools and 500 more per step, ten steps read 42500 input tokens (drill DR-L7a-003) and twenty read 135000 (drill DR-L7a-004): doubling the steps roughly triples the input. The fortieth call alone reads 21500 tokens (drill DR-P7-006). Under a cap of 100000 tokens the same loop can take 16 whole steps (drill DR-P7-005).

So the cap is set from the task: steps a real run needs, plus a margin, and a token cap that the worst case of those steps fits under. Time is the third limit because a slow tool can hold a loop without spending a single token.
