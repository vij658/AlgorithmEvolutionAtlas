<!-- V1 · 2026-12-23 16:06 CST -->
# PR-A0-001 · Why a nonlinearity is needed

## The ask

Take two linear layers in a row with shifts and nothing between them: first h = W₁ x + b₁, then y = W₂ h + b₂. Show that the pair computes one linear layer, write down that layer's weights and shift, and say what this means for stacking layers without a bend.

## The walk

- B-linear-layer gives each step: a matrix times the input, plus a shift.
- B-activation-functions is the block this problem argues for. Its method `collapse` multiplies the two matrices, which is the whole proof below in code.

## The answer

Put the first layer inside the second:

y = W₂ (W₁ x + b₁) + b₂ = (W₂ W₁) x + (W₂ b₁ + b₂).

Matrix products spread over sums, so the bracket opens into two pieces. The first piece is a single matrix W = W₂ W₁ times x. The second piece, b = W₂ b₁ + b₂, does not depend on x at all: it is a fixed shift. So the pair is one linear layer with weights W₂ W₁ and shift W₂ b₁ + b₂.

Sizes check out. If x has n numbers, h has k and y has m, then W₁ is k × n and W₂ is m × k, so W₂ W₁ is m × n, the shape of a single layer from n inputs to m outputs. The shift W₂ b₁ is m numbers, the same as b₂.

The argument repeats. A third linear layer on top folds into the same form again, so a stack of any depth with no bend between its layers is still one matrix and one shift. Depth bought nothing: every boundary it can draw is a flat plane, and XOR stays out of reach.

What breaks the fold is a function between the layers that does not spread over sums. ReLU is one: take a positive a and a negative b larger in size; then max(0, a + b) is 0, while max(0, a) + max(0, b) is a. Once such a bend sits between W₁ and W₂, the bracket cannot be opened, and the stack can bend its boundary. That is why B-mlp alternates linear layers with B-activation-functions.

Keep in memory: linear after linear is linear. Derive the merged weights when you need them.
