<!-- V1 · 2026-12-23 16:30 CST -->
# PR-P8-002 · The question was in the practice sheet

## The ask

A model is tested on word problems. One of them, about a train that leaves at noon, also stands word for word in a practice sheet that was part of its training text, together with its answer. Find that case by its runs of five words, and score the seen and the unseen cases apart. Then, on a set of 500 where 60 cases were seen, work out how much the seen cases lift the score that gets reported.

## The walk

B-evaluation-set holds the cases and their answers. B-test-contamination cuts each case into runs of k words, counts how many of them one training document holds, and marks a case as seen when that share reaches a limit. The score is then given twice, once for the seen cases and once for the rest.

## The answer

```java
import atlas.*;
import java.util.HashSet;
import java.util.List;

public class Seen {
    public static void main(String[] args) {
        String[][] cases = {
            {"a train leaves at noon at sixty miles an hour how far has it gone by three", "180"},
            {"a tank holds forty litres and loses two each hour when is it empty", "20"},
            {"seven boxes hold nine apples each how many apples in all", "63"},
            {"a rope of twelve metres is cut into pieces of a quarter metre how many pieces", "48"}};
        EvaluationSet set = EvaluationSet.evaluationSet(cases, new HashSet<>());
        List<String> training = List.of(
            "practice sheet: a train leaves at noon at sixty miles an hour how far has it gone by three answer 180",
            "notes on fractions and a rope cut into equal pieces");
        boolean[] seen = TestContamination.testContamination(set, training, 5, 0.5);
        for (int i = 0; i < seen.length; i++) {
            System.out.printf("case %d: overlap %.2f, seen %b%n", i + 1,
                TestContamination.overlap(cases[i][0], training.get(0), 5), seen[i]);
        }
        boolean[] passed = {true, false, true, false};
        System.out.println("seen cases " + TestContamination.scoreWhere(passed, seen, true)
            + ", fresh cases " + TestContamination.scoreWhere(passed, seen, false));
    }
}
```

The train question has 17 words, so 13 runs of five words (drill DR-P8-007), and the sheet holds every one of them: the program prints an overlap of 1.00 and marks the case as seen. The other three cases share no run of five words with the sheet. The rope case shares words such as rope, cut and pieces with the second document, but never five in a row, so it stays fresh. That is the point of runs: single shared words are common, long shared runs are rare by chance.

With the made-up results in the program, the seen case passes (1.0) and the fresh cases pass one in three (0.333). One number for all four, 0.5, would hide that split.

On the larger set, suppose the 60 seen cases pass 95 percent and the 440 fresh ones 62 percent. The reported score is 0.6596 (drill DR-P8-006), about four points above what the model does on questions it has not met. The rates are made up for the exercise; the arithmetic is the point. Report the fresh score as the main one, and say how many cases were set aside.

A run of five words misses a question that was reworded, so a clean overlap check lowers the doubt and does not remove it. Keeping some cases that were never published is the stronger guard.
