<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-007 · Room left for the words

## The ask

A language model reads pictures as extra tokens. Each picture is 336 pixels square, cut at patch side 14. The context window is 4096 positions, an assumed figure. A question comes with three pictures. How many positions do the pictures take, how many are left for words, and what does one picture add to the attention of a 100 word question? What if neighbouring patch vectors are merged in twos each way before they enter?

## The walk

B-images-in-language-models projects the patch vectors of the picture encoder into the model's width and sets them before the words, so every picture position counts against the window like a word.

## The answer

Three pictures take 1728 positions (drill DR-P9-026), 576 each (drill DR-L9b-003). That leaves 2368 for the question, the answer and any earlier turns (drill DR-P9-027).

With the causal mask, one picture and 100 words give 228826 attention pairs per head and layer (drill DR-P9-028), against 5050 for the words alone (drill DR-P9-029). The picture costs far more attention than the question it comes with.

Merging each square of four neighbouring patch vectors into one cuts a picture to 144 positions (drill DR-P9-030), a quarter. The price is the same as a larger patch: detail inside a merged square must survive one map. When the answer depends on small print in the picture, keep more positions for that picture and fewer for the rest.

Two checks follow. Count the positions of every picture before the call, since the window, not the words, is often what runs out. And test that the answer changes when the picture changes, or the adapter is not doing its work.
