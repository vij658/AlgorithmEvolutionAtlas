<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-004 · An answer a program can always read

## The ask

A program wants the reply { "ok": true } or { "ok": false } and nothing else. Six tokens exist: an opening brace, the key with its colon, true, false, a closing brace, and the word Sure!. The model, given here as a fixed distribution, prefers Sure! with chance 0.6. Write a small machine of states that allows only valid next tokens, and show what it does to the choice.

## The walk

B-constrained-decoding gives each state a row: for every token, the next state, or -1 where the token would break the format. Before each draw it removes the forbidden tokens and spreads their chance over the allowed ones.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class OnlyValidTokens {
    public static void main(String[] args) {
        // tokens: 0 "{", 1 "\"ok\":", 2 "true", 3 "false", 4 "}", 5 "Sure!"
        int[][] next = {
            {1, -1, -1, -1, -1, -1},
            {-1, 2, -1, -1, -1, -1},
            {-1, -1, 3, 3, -1, -1},
            {-1, -1, -1, -1, 4, -1},
        };
        double[] p = {0.10, 0.05, 0.15, 0.05, 0.05, 0.60};
        System.out.println(Arrays.toString(ConstrainedDecoding.mask(p, next[2])));
        int state = 0;
        double[] u = {0.5, 0.5, 0.5, 0.5};
        StringBuilder out = new StringBuilder();
        for (int i = 0; state != 4; i++) {
            int t = TemperatureSampling.temperatureSampling(ConstrainedDecoding.mask(p, next[state]), 1.0, u[i]);
            out.append(t).append(' ');
            state = next[state][t];
        }
        System.out.println(out);
        System.out.println(TemperatureSampling.temperatureSampling(p, 1.0, 0.5));
    }
}
```

Left alone with the same random number, the model writes token 5, Sure!, which no parser accepts. With the machine, the four states allow one token, one token, true or false, and one token, and the program writes 0 1 2 4: { "ok": true }.

At the value step only true and false are allowed. Together they carried 0.2 of the model's chance (drill DR-P5-022), and after spreading, true gets 0.75 (drill DR-P5-021) and false the rest. The order of the model's preference between allowed tokens is kept; only the impossible ones are gone.

Two warnings. The format is now guaranteed, but the content is not: the model may still pick false when true is right. And if the model has almost no chance on any allowed token, forcing the format hides a model that did not understand the request, so it is worth logging how much chance was removed at each step.
