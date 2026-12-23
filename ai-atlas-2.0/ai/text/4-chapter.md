<!-- V1 · 2026-12-23 16:21 CST -->
# Layer 4 · Structure in data

Layer 3 learned to bend, but it bent blindly. A dense layer on a 28 × 28 picture joins every pixel to every unit, needs millions of weights, and learns an edge in one corner as something unrelated to the same edge in another. A word id is just a number, so "cat" is no nearer to "kitten" than to "tax". And nothing in layer 3 can say which stored items look like a new one. This layer uses the shape of the data: places that repeat, steps in time, links in a graph, and nearness.

**Share the weights over places.** B-convolution slides one small kernel everywhere. B-pooling keeps one number per tile, and B-receptive-field counts how wide a view a stack of both reaches. B-data-augmentation makes more labelled rows from shifts and mirrors, and B-transfer-learning reuses the lower layers trained on a large task.

**Share the weights over time and over links.** B-recurrent-network runs one cell step by step with a state; B-gated-recurrence adds a guarded memory line so that old inputs survive. B-message-passing lets each node of a graph update from its neighbours.

**Give items a place in space.** B-embedding-lookup turns an id into a learned vector, B-cosine-similarity compares two vectors by angle, and B-nearest-neighbour finds the closest; B-approximate-nearest-neighbour finds it fast enough for millions. B-k-means groups points around centres, and B-contrastive-learning trains vectors so that alike pairs sit close.

**Find the few directions that matter.** B-low-rank-factorisation writes a big table as a product of two thin ones, B-principal-components keeps the directions of largest spread, and B-autoencoder learns a squeeze and its undoing.

**What breaks next.** Every model here gives one answer and no sense of how sure it is. A blurred digit, a reading with noise or an input with a missing value gets a confident output all the same, and none of these blocks can draw a new example. Layer 5 counts what it does not know.
