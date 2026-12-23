<!-- V1 · 2026-12-23 15:16 CST -->
# PR-P1-001 · Three ways to cut one line

## The ask

The sample is `the cat sat on the mat`. A new line arrives: `the dog sat`. Turn it into ids in three ways and say what each way loses.

## The walk

B-character-tokens gives one id per character, from a list built on the sample. B-word-vocabulary cuts at spaces and gives one id per word. B-byte-tokens needs no sample: every byte is its own id. All three rest on the same test, that decoding should give the text back.

## The answer

```java
import atlas.*;

public class CutOneLine {
    public static void main(String[] args) {
        String sample = "the cat sat on the mat";
        String text = "the dog sat";
        System.out.println(CharacterTokens.characterTokens(CharacterTokens.vocabulary(sample), text));
        System.out.println(WordVocabulary.wordVocabulary(WordVocabulary.vocabulary(sample), text));
        System.out.println(ByteTokens.byteTokens(text));
    }
}
```

| way | ids | what is lost |
|---|---|---|
| characters | `[9, 4, 3, 0, 10, 7, 10, 0, 8, 1, 9]` | d and g share the spare id 10: a share of 2/11 of the line (drill DR-P1-001) |
| words | `[4, 5, 3]` | `dog` becomes the unknown word: one of three |
| bytes | `[116, 104, 101, 32, 100, 111, 103, 32, 115, 97, 116]` | nothing |

Words give the shortest row and the largest holes. Characters and bytes both give 11 ids here, one per letter or space, and only bytes lose nothing. The pressure for merged byte pairs is exactly this gap.
