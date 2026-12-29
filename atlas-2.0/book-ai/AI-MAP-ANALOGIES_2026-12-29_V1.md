V1 · 2026-12-29 12:18 CST

# Where the AI map's System Design links are analogies

Source: `atlas-2.0/book-ai/AI-BOOK-MAP_2026-12-29_V1.md`. Each line below is a card whose link to a law or rung of the System Design book shares a picture or a piece of arithmetic, but the card would stand unchanged if that book did not exist. Links not listed (for example G10, G18, G22 and G24) are true dependencies: the card uses the law to reason about real machines and requests.

| Card | Link | Why it is only an analogy |
|---|---|---|
| A3 The loss is the average miss | L1 rate, time, amount | The loss is a plain mean of misses; nothing about flow, rate or waiting time is used. |
| A5 Blame flows backward | L5 parts in a row multiply | The chain rule multiplies slopes, while L5 multiplies uptimes; same multiplication, different quantity and meaning. |
| A7 The best guess makes the data least surprising | L5 parts in a row multiply | Likelihood multiplies chances of data points, not uptimes of parts; only the shrinking product is shared. |
| A14 Predict the average | R1 one box | Both are the simplest thing that works, but the baseline model needs no machine design at all. |
| A19 Many trees | L6 copies side by side | Averaging trees cancels independent errors in a guess; L6 is about spare copies keeping a service up, and no tree is a spare. |
| A22 Keep deep networks steady | L5 parts in a row multiply | Slopes shrinking along layers is the chain rule again; L5's uptime product plays no part. |
| G1 A sequence's chance is a chain | L5 parts in a row multiply | The text's chance is a product of next-piece chances; it borrows the product picture, not the availability law. |
| G5 Attention is a soft lookup | L16 hashing spreads keys | Attention compares a query with every key and never hashes; the hard lookup is a contrast, not a building block. |
| G9 Each new piece reads every weight once | L4 queues explode near full load | The ceiling here is memory bandwidth for one request, not a queue filling up; L1 is the real link on this card. |
| G11 The cache trades memory for speed | R7 precompute what readers want | The key-value cache keeps work done inside one request, while R7 precomputes for many future readers; the trade looks alike but the design differs. |
| G14 A table of counts | L16 hot keys do not spread | A few words carrying most counts is skew in the data, but the table is not sharded across machines, so no hot shard arises. |
| G21 Fetch, then answer | L16 hashing spreads keys | Nearest-passage search ranks by distance and does not hash; L7 and R7 on this card are the true links. |
| G29 How it goes wrong | L10 silence is ambiguous | Confident errors and injected orders are wrong content, not a missing reply; the link only shares the idea of not trusting what comes back. |

Thirteen entries.
