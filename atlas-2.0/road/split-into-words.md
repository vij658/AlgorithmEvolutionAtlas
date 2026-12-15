---
stop: split-into-words
title: Split into words
class: SplitIntoWords
builds_on: carry
ideas: I-W0016
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café's comment book has been typed into the till as one long line: 3,381 characters of praise and complaint, with the customers' own spacing kept, so there are double spaces, commas stuck to words and a space at the very end. The treasurer wants the obvious things first: how many words the customers wrote, the longest word anyone used, and the total of every price somebody mentioned, written with a dollar sign. All of those start with the same job, which the till cannot do by itself: finding where each word begins and ends.

## In hand

A string is a row of characters, read one at a time with `charAt`, and a character is a small number, so you can ask whether it lies between a and z. From One pass over the row you know how to walk a row once, keeping a little state in your hand. From Carry the one you have `addStrings`, which adds two numbers written as digit strings of any length.

## First try

A word is what lies between two spaces, so cut the line at every space. Walk it, and each time you meet a space, everything since the last cut is a word. For the comment book that gave 687 pieces.

## The wall

173 of those 687 pieces were empty. Two spaces in a row leave nothing between them, a space at the front leaves an empty piece before the first word, and one at the end leaves one after the last. Commas ride along inside the words, so "coffee," and "coffee" count as different words. Cutting at spaces mixes up two questions, where the separators are and where the words are, and real text does not keep one space between words.

## The turn

Walk the line once and keep one thing in your hand: where the current word started, or nothing if you are between words. Decide first what belongs inside a word, here letters, digits, an apostrophe and a dollar sign, and treat every other character as a separator. When you meet a word character and you are between words, a word begins here: remember the place. When you meet a separator, or reach the end, while inside a word, the word has just ended: cut it out from the remembered start to here, and go back to being between words. Separators in a row then cost nothing and make no empty words, and the commas fall away.

For the comment book that is 514 words after one reading of 3,382 places, the extra one for the end of the line. The same walk takes any separator you like, such as the dashes of a date. Once the words are out, each job is short: the longest word is a running best over them, and the prices are the words that are a dollar sign followed by digits, added up with the carry so that no price is too long to add.

## The tool

```java
public class SplitIntoWords {
    public static long rounds;                           // characters read

    // The first try: a word is whatever lies between two spaces, so cut at every space.
    // Two spaces in a row, or a space at either end, leave empty pieces behind.
    public static String[] cutAtEverySpace(String text) {
        int spaces = 0;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) == ' ') spaces++;
        String[] pieces = new String[spaces + 1];
        int start = 0, k = 0;
        for (int i = 0; i <= text.length(); i++) {
            rounds++;
            if (i == text.length() || text.charAt(i) == ' ') {
                pieces[k++] = text.substring(start, i);
                start = i + 1;
            }
        }
        return pieces;
    }

    // Is this character part of a word? Letters and digits are; anything else separates words.
    public static boolean inWord(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '$' || c == '\'';
    }

    // One scan: a word starts at a word character that follows a separator (or the start), and ends just before
    // the next separator (or the end). Returns the words with nothing empty among them.
    public static String[] words(String text) {
        String[] found = new String[text.length() / 2 + 1];
        int count = 0, start = -1;
        for (int i = 0; i <= text.length(); i++) {
            rounds++;
            boolean letter = i < text.length() && inWord(text.charAt(i));
            if (letter && start < 0) start = i;                       // a word begins
            if (!letter && start >= 0) {                              // a word has just ended
                found[count++] = text.substring(start, i);
                start = -1;
            }
        }
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = found[i];
        return out;
    }

    // The same scan with a separator of your choice, keeping no empty pieces.
    public static String[] splitOn(String text, char separator) {
        String[] found = new String[text.length() + 1];
        int count = 0, start = 0;
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == separator) {
                if (i > start) found[count++] = text.substring(start, i);
                start = i + 1;
            }
        }
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = found[i];
        return out;
    }

    // Every item split on the separator, all pieces in one row.
    public static String[] splitAll(String[] items, char separator) {
        int total = 0;
        for (String s : items) total += splitOn(s, separator).length;
        String[] out = new String[total];
        int k = 0;
        for (String s : items) for (String piece : splitOn(s, separator)) out[k++] = piece;
        return out;
    }

    public static String longestWord(String text) {
        String best = "";
        for (String w : words(text)) if (w.length() > best.length()) best = w;
        return best;
    }

    // A price is a word made of a dollar sign and then digits only.
    public static boolean isPrice(String w) {
        if (w.length() < 2 || w.charAt(0) != '$') return false;
        for (int i = 1; i < w.length(); i++) if (w.charAt(i) < '0' || w.charAt(i) > '9') return false;
        return true;
    }

    // Add up every price in a line, however long the numbers, with the column-by-column addition from Carry the one.
    public static String totalOfPrices(String text) {
        String total = "0";
        for (String w : words(text)) if (isPrice(w)) total = Carry.addStrings(total, w.substring(1));
        return total;
    }

    // Take percent off every price, writing it in dollars and cents; other words and the spaces stay as they are.
    public static String discounted(String sentence, int percent) {
        String[] pieces = cutAtEverySpace(sentence);     // here the single spaces are the separators to keep
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < pieces.length; i++) {
            if (i > 0) out.append(' ');
            String w = pieces[i];
            if (isPrice(w) && w.length() <= 11) {
                long dollars = 0;
                for (int j = 1; j < w.length(); j++) dollars = dollars * 10 + (w.charAt(j) - '0');
                long cents = dollars * (100 - percent);
                out.append('$').append(cents / 100).append('.').append(cents % 100 < 10 ? "0" : "").append(cents % 100);
            } else out.append(w);
        }
        return out.toString();
    }

    // A tag: a hash sign, the first word in small letters, every later word with a capital first letter, nothing else.
    public static String tagFor(String caption) {
        StringBuilder tag = new StringBuilder("#");
        String[] ws = words(caption);
        for (int i = 0; i < ws.length; i++) {
            String w = ws[i].toLowerCase();
            for (int j = 0; j < w.length(); j++) {
                char c = w.charAt(j);
                if (c < 'a' || c > 'z') continue;
                tag.append(i > 0 && j == 0 ? (char) (c - 'a' + 'A') : c);
            }
        }
        return tag.length() > 100 ? tag.substring(0, 100) : tag.toString();
    }

    // Share the spaces out evenly between the words; whatever is left over goes at the end.
    public static String evenSpaces(String text) {
        String[] ws = words(text);
        int spaces = 0;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) == ' ') spaces++;
        int gaps = ws.length - 1;
        int each = gaps == 0 ? 0 : spaces / gaps, left = gaps == 0 ? spaces : spaces % gaps;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < ws.length; i++) {
            out.append(ws[i]);
            if (i < gaps) for (int s = 0; s < each; s++) out.append(' ');
        }
        for (int s = 0; s < left; s++) out.append(' ');
        return out.toString();
    }

    // A date written year-month-day, each part in base 2 by halving.
    public static String dateInBinary(String date) {
        String[] parts = splitOn(date, '-');
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) out.append('-');
            int n = 0;
            for (int j = 0; j < parts[i].length(); j++) n = n * 10 + (parts[i].charAt(j) - '0');
            String bits = "";
            do { bits = (n % 2) + bits; n /= 2; } while (n > 0);
            out.append(bits);
        }
        return out.toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String line = "  great  coffee, slow service ";
        String[] naive = cutAtEverySpace(line);
        assert naive.length == 8 && naive[0].isEmpty() && naive[4].equals("coffee,");
        String[] ws = words(line);
        assert ws.length == 4 && ws[0].equals("great") && ws[1].equals("coffee") && ws[3].equals("service");
        String[] pieces = splitAll(new String[]{"one.two.three", "four.five", "six"}, '.');
        assert pieces.length == 6 && pieces[5].equals("six");
        assert splitAll(new String[]{"$easy$", "$problem$"}, '$').length == 2 && splitAll(new String[]{"|||"}, '|').length == 0;
        assert longestWord("the scones were wonderful today").equals("wonderful");
        assert totalOfPrices("paid $120 then $95, and $99999999999999999999 later").equals("100000000000000000214");
        assert discounted("there are $1 $2 and 5$ candies in the shop", 50).equals("there are $0.50 $1.00 and 5$ candies in the shop");
        assert discounted("1 2 $3 4 $5 $6 7 8$ $9 $10$", 100).equals("1 2 $0.00 4 $0.00 $0.00 7 8$ $0.00 $10$");
        assert tagFor("Leetcode daily streak achieved").equals("#leetcodeDailyStreakAchieved") && tagFor("can I Go There").equals("#canIGoThere");
        assert evenSpaces("  this   is  a sentence ").equals("this   is   a   sentence");
        assert evenSpaces(" practice   makes   perfect").equals("practice   makes   perfect ");
        assert dateInBinary("2080-02-29").equals("100000100000-10-11101") && dateInBinary("1900-01-01").equals("11101101100-1-1");
    }

    public static void main(String[] args) {
        selfCheck();
        StringBuilder book = new StringBuilder();
        String[] said = {"lovely", "scones", "", "slow  service", "great coffee,", " best cake in town ", "wonderful staff"};
        for (int i = 0; i < 300; i++) book.append(said[i % said.length]).append(' ');
        String text = book.toString();
        String[] naive = cutAtEverySpace(text);
        int empty = 0;
        for (String p : naive) if (p.isEmpty()) empty++;
        rounds = 0;
        String[] ws = words(text);
        System.out.println("comment line of " + text.length() + " characters: " + naive.length + " pieces cutting at spaces, " + empty + " of them empty");
        System.out.println("one scan: " + ws.length + " words after reading " + rounds + " characters; longest: " + longestWord(text));
        System.out.println("tag: " + tagFor("Best cake in town"));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: cut at every space | new | `SplitIntoWords.cutAtEverySpace` |
| What belongs inside a word | new | `SplitIntoWords.inWord` |
| One walk: begin a word, end a word | new | `SplitIntoWords.words` |
| The same walk with any separator | new | `SplitIntoWords.splitOn` |
| Many items split into one row | new | `SplitIntoWords.splitAll` |
| The longest word | new | `SplitIntoWords.longestWord` |
| A dollar sign and digits only | new | `SplitIntoWords.isPrice` |
| Add prices of any length, column by column | carry | `Carry.addStrings` |
| The total of every price in a line | new | `SplitIntoWords.totalOfPrices` |
| Prices with a discount, in dollars and cents | new | `SplitIntoWords.discounted` |
| A tag from a caption | new | `SplitIntoWords.tagFor` |
| Share the spaces evenly between words | new | `SplitIntoWords.evenSpaces` |
| A date split on dashes, each part in base 2 | new | `SplitIntoWords.dateInBinary` |

## What it costs

One reading of the line, one step per character plus one for the end, and room for the words themselves: 3,382 steps for the comment book. Cutting at spaces costs the same reading but leaves empty pieces to be cleaned up after. Adding up the prices costs one carry addition per price, each as long as the longer number.

## Where it came from

Splitting text into words is the first step of every compiler and text tool, where it is called tokenizing or lexical analysis; the scanner that recognises words by keeping one piece of state is a finite automaton, a model studied by Stephen Kleene in the 1950s [label: documented] [src: Wikipedia, Lexical analysis].

## Unlocked

- LC 2788 Split Strings by Separator · anchor
- LC 2288 Apply Discount to Prices · combo
- LC 3582 Generate Tag for Video Caption · combo
- LC 3758 Convert Number Words to Digits · combo
- LC 3775 Reverse Words With Same Vowel Count · combo
- LC 811 Subdomain Visit Count · combo
- LC 819 Most Common Word · combo
- LC 884 Uncommon Words from Two Sentences · constraint
- LC 1592 Rearrange Spaces Between Words · combo
- LC 2284 Sender With Largest Word Count · constraint
- LC 3280 Convert Date to Binary · combo
- LC 3926 Count Valid Word Occurrences · combo

## The hook

The till also prints a star rating for every customer, one digit from 1 to 5, in the order they paid. The treasurer has a long row of these digits for the year and wants to know the longest run of fives in a row, the café's best streak. Walking the row once is clearly enough. But what exactly should you carry from one customer to the next, and what happens to it when a four breaks the run?
