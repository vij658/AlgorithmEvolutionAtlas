<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-005 · Write the plan first

## The ask

A task asks for the total price of a pen, its cap and ink. The shop's price tool knows pen, lid and ink, and returns an error for cap. Let the model write all its requests at once, run them in order, and ask for a new plan only after one fails. Count the model calls and the input tokens against the plain loop that asks after every step.

## The walk

B-plan-then-act stands on B-agent-loop and on B-worked-steps. One reply is either an answer, marked Answer:, or a plan of one request per line. The requests run in order through the tool; after a failed request the rest of the plan is dropped and the model is asked again with everything so far. Limits on plans and steps end it if the model never settles.

## The answer

```java
import atlas.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class PlanFirst {
    public static void main(String[] args) {
        Map<String, Long> prices = new LinkedHashMap<>();
        prices.put("pen", 5L);
        prices.put("lid", 3L);
        prices.put("ink", 7L);
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("price", new ToolCall.Tool(new String[][] {{"item", "text"}}, a -> {
            Long p = prices.get(a.get("item"));
            return p == null ? "error: no item " + a.get("item") + "; the shop lists pen, lid, ink" : String.valueOf(p);
        }));
        int[] calls = {0};
        Function<String, String> model = input -> {
            calls[0]++;
            if (!input.contains("result: ")) {
                return "{\"tool\":\"price\",\"item\":\"pen\"}\n{\"tool\":\"price\",\"item\":\"cap\"}\n"
                        + "{\"tool\":\"price\",\"item\":\"ink\"}";
            }
            if (!input.contains("\"lid\"")) {
                return "{\"tool\":\"price\",\"item\":\"lid\"}\n{\"tool\":\"price\",\"item\":\"ink\"}";
            }
            return "Answer: 15";
        };
        System.out.println(PlanThenAct.planThenAct(model, "total price of a pen, its cap and ink", tools, 3, 10, h -> h));
        System.out.println(calls[0] + " model calls");
    }
}
```

The first plan asks for pen, cap and ink. Pen returns 5, cap fails with a message that the shop lists pen, lid and ink, and the rest of the plan is dropped. The second plan asks for lid and ink, which return 3 and 7. The third call reads all of that and answers 15. The program prints 15 and 3 model calls, for four tool steps.

The saving is in what the model reads. With 2000 tokens of task and tools and 500 per step, a ten-step loop that asks after every step, plus its final call, reads 49500 input tokens (drill DR-L7b-002). A ten-step plan with no surprise reads 9000: the plan call and the final call (drill DR-L7b-003). That saves 40500 tokens (drill DR-P7-017). With one surprise after step five and a second plan, it reads 13500 (drill DR-P7-016), still far below the plain loop.

The price is that a plan is written before the results are known. A step whose request depends on an earlier result cannot be planned ahead, and a plan that goes wrong quietly, with no error, runs to its end. So the plan is checked where a check is cheap, and a step that cannot be undone still goes through a gate.
