<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-001 · From raw text to a stream that can be resumed

## The ask

Six short texts arrive. One is another with its last word changed and one is a two-word scrap. Turn what is worth keeping into windows of 64 ids, and deal the windows so that a stopped run can pick up at the same place.

## The walk

B-corpus-cleaning drops scraps and near copies. B-document-packing closes each survivor with its end mark and packs the pieces, longest first. B-training-stream shuffles the shards, then the windows of a few open shards at a time, from a seed and an epoch.

## The answer

```java
import atlas.*;
import java.util.*;

public class StreamFromText {
    public static void main(String[] args) {
        List<String> raw = List.of(
                "the cat sat on the mat near the old red door",
                "the cat sat on the mat near the old red gate",
                "click here",
                "a dog ran over the wet sand",
                "rain fell on the tin roof all night",
                "she counted seven small boats in the bay");
        List<String> kept = CorpusCleaning.corpusCleaning(raw, 3, 0.7, 4);
        System.out.println(kept.size());
        List<int[]> merges = new ArrayList<>();
        List<DocumentPacking.Window> windows = DocumentPacking.documentPacking(merges, kept, 64);
        System.out.println(windows.size() + " " + DocumentPacking.paddingShare(windows));
        List<List<DocumentPacking.Window>> shards = new ArrayList<>();
        for (DocumentPacking.Window w : windows) {
            shards.add(List.of(w));
        }
        List<DocumentPacking.Window> order = TrainingStream.trainingStream(shards, 2, 7L, 0);
        List<DocumentPacking.Window> again = TrainingStream.trainingStream(shards, 2, 7L, 0);
        System.out.println(TrainingStream.batch(order, 1, 2).equals(TrainingStream.batch(again, 1, 2)));
        Set<DocumentPacking.Window> seen = new HashSet<>(TrainingStream.part(order, 0, 2));
        int first = seen.size();
        seen.addAll(TrainingStream.part(order, 1, 2));
        System.out.println(first + " " + seen.size());
    }
}
```

The two lines that differ only in their last word share 8 of their runs of three words, a similarity of 0.8 (drill DR-P3-002). That passes the limit of 0.7, so the second is dropped. With the scrap gone too, 4 documents remain (drill DR-P3-001).

With one byte per id and one end mark each, they need 150 ids (drill DR-P3-003), which would be 45, 28, 36 and 41 per document. The two of 28 and 36 fill one window of 64 exactly and the other two get one each: 3 windows with a padding share of 0.21875 (drill DR-P3-004).

The same seed and epoch give the same order, so a saved position picks out the same batch. Of two workers, the first takes 2 of the 3 windows (drill DR-P3-005) and together they cover all of them.

The cleaning compares word runs only. A paraphrase of a kept line would pass it.
