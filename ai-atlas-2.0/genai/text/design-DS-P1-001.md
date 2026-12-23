<!-- V1 · 2026-12-23 15:16 CST -->
# DS-P1-001 · Suggest the next word while someone types

## The ask

A small device offers three next words after each word typed. It learns from a fixed body of example messages, works with no network and has little memory. Assume for sizing that it knows 10000 words, that the training text holds 2000000 different neighbouring pairs, and that one stored pair takes 12 bytes. These are design assumptions, not measurements.

## The walk

The data flows through five blocks.

1. B-word-vocabulary turns the typed text into word ids. A suggestion is a whole word, so words are the natural unit here. A word outside the list becomes the unknown mark, which is never offered.
2. B-ngram-model counts, for each short history, which word came next. The device starts with a history of one word.
3. B-add-k-smoothing turns a row of counts into probabilities with no zeros, including the row of a history never seen.
4. B-top-k-sampling supplies the ranking: order the row and keep the three largest. The device shows them and draws nothing at random, so the same text always gives the same three words.
5. B-perplexity judges a choice of history length or of the added amount on messages held back from counting.

Counting happens once, before shipping. At typing time the device reads one row, ranks it and waits for the next word.

## The numbers

A full table with one cell for every pair of 10000 words has 100000000 cells (drill DR-P1-007). At 4 bytes each that is 400000000 bytes (drill DR-P1-008). Storing only the pairs that occur takes 2000000 times 12, which is 24000000 bytes (drill DR-P1-009). So the table must be sparse.

A history of two words would give a full table of 1000000000000 cells (drill DR-P1-012). The sparse form would grow far less, but its rows would be thinner, and many two-word histories would likely have seen very little.

Smoothing needs care at this vocabulary size. Take a history seen 20 times. With one added to every count, the real counts carry only about 0.002 of the row's weight (drill DR-P1-010). With 0.01 added they carry about 0.167 (drill DR-P1-011). The order of the words inside one row does not change with the added amount, so the three suggestions stay the same. The probabilities do change, and with them the perplexity, which is why the amount is chosen on held-back text.

The unseen history is the weak case. Every word then has the same probability and the ranking is just list order. The device should instead offer three common words, or nothing. That is a rule added by the program; none of the five blocks gives it.

## What can go wrong

The word list is fixed when the device ships. New names become unknown, and the row after an unknown word says little. The counts also carry whatever the example messages held, so private text must not be used to build a table that others receive.

## Alternatives not taken

- Byte pair pieces in place of words. Nothing would be unknown, but one suggestion would need several steps and could be half a word on screen.
- A small network in place of counts. It can share what it learns between like words, but it needs training and arithmetic at typing time, and this design has not sized either.
- A two-word history. It may predict better where the rows are full, at the cost of memory and of thin rows. Held-back text should decide.
