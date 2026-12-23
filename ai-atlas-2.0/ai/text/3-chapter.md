<!-- V2 · 2026-12-23 15:52 CST -->
# Layer 3 · Bending the line

Layer 2 could take many numbers and many examples, and score them honestly. But every model in it was a weighted sum of the inputs as they came, so every boundary between classes was straight. No straight line splits XOR, or a ring from its middle, and stacking linear layers only gives one linear layer again. Something has to bend. There are three ways, and each brings its own repairs.

**Bend with new features.** B-feature-maps adds products and powers, so a flat cut in the new space is a curve in the old one. The feature lists explode, and B-kernel-trick gets by with their dot products alone. Many cuts may separate the same rows, and B-margin-classifier takes the one with the widest road.

**Bend by cutting up the space.** B-decision-tree asks about one feature at a time. A single tree is shaky or weak, so B-bagging averages many grown on resamples, and B-boosting adds small ones, each fixing what is still wrong.

**Bend with layers.** B-activation-functions puts a bend between linear layers, and B-mlp stacks them so that the features are learned. B-autodiff walks the graph of a calculation, and B-backprop uses it to give every weight its slope. Deep stacks need more care: B-initialisation scales the starting weights, B-vanishing-gradient shows why the signal fades or blows up, B-residual-connection gives the gradient a shortcut, B-batch-norm and B-layer-norm keep the numbers in range, and B-dropout stops units leaning on each other.

**Train without falling over.** B-momentum and B-adam steady and scale the steps, B-learning-rate-schedule starts gently and slows down, B-gradient-clipping caps a wild step, B-early-stopping halts when the validation error turns, and B-hyperparameter-search chooses the settings that gradients cannot.

**Which bend?** B-sample-complexity counts the rows that make a winner trustworthy. B-inductive-bias says why no bend wins everywhere: each one assumes something about the world.

**What breaks next.** A dense layer on a picture needs a huge number of weights and relearns each pattern at each place. Word ids have no geometry, and nothing yet finds similar items. Layer 4 shares weights, learns vectors and searches them.
