<!-- V1 · 2026-12-23 15:46 CST -->
# DS-P2-001 · A delivery-time estimator with thirty features

## The ask

Promise each customer a delivery time in minutes. There are 200,000 past trips, each with 30 numbers: distance in metres, number of stops, rain as 0 or 1, hour of the day, the weight of the parcel, and so on. Two of them are nearly the same, the road distance and the straight-line distance. The single-feature line of DS-P1-001 is no longer good enough. Design the fit, the scoring and the choice of the penalty.

## The walk

The data flow through these blocks, in order:

1. B-train-val-test: split the trips once, by seed, 80, 10 and 10, and keep the 20,000 test trips out of every choice. Trips of one route on one day can be near copies, so split by day.
2. B-feature-scaling: fit the means and deviations on the training trips only, then scale every column. Metres and flags live on scales millions apart.
3. B-linear-layer: minutes = w · x + b, one weight per feature.
4. B-vectorised-batch: all training trips form one matrix X, and predictions are one product.
5. B-least-squares, or B-minibatch-sgd when the rows will not fit: solve for all 31 knobs together.
6. B-ridge-regression: add λ to the diagonal, so that the two near-equal distances cannot swing to huge weights of opposite sign.
7. B-cross-validation: choose λ by 5-fold cross-validation on the pooled training and validation trips.
8. B-bias-variance: read the result. Too large a λ gives a model that is wrong in the same way on every fold; too small a λ gives one whose weights jump from fold to fold.

## The numbers

- The model has 31 knobs (DR-P2-103) and trains on 160,000 trips (DR-P2-104).
- Scale matters: on the four-trip example of layer 2, the curvature along the metres weight is 15,000,000 (DR-P2-019) against 1 along the rain weight (DR-P2-020). Unscaled, a step safe for the first leaves about 0.905 of the second's gap after a million steps (DR-P2-022).
- Building the normal equations, Xᵀ X with a column of ones, costs 160,000 · 31 · 31 = 153,760,000 multiply-adds (DR-P2-105). Solving the 31 equations costs about 9,930 more (DR-P2-106): nothing. One full pass of the gradient costs 9,920,000 (DR-P2-107), so the exact solve costs as much as about 15.5 passes (DR-P2-108). With two near-equal features the walk is slow along their difference, so with 31 knobs the exact solve is the safer choice.
- Memory: the training rows as doubles take 39,680,000 bytes (DR-P2-112) and the 31 by 31 matrix 7,688 bytes (DR-P2-113). Both fit; if the trips grew a hundredfold, Xᵀ X could still be added up one batch at a time, or minibatches of 512 could be used, 313 steps per pass (DR-P2-109).
- Near-equal features: in the two-row example of B-ridge-regression, moving one label by 0.01 swings the plain fit's second weight to 10 (DR-L2a-057), while ridge with λ = 0.01 keeps it near 1 (DR-L2a-059, DR-L2a-060).
- Choosing λ: 8 penalties times 5 folds is 40 fits (DR-P2-110), each on 144,000 trips (DR-P2-111). Each fit builds and solves one 31 by 31 system, so the search is cheap.
- What the extra features buy: on the four trips, distance alone leaves a mean squared error of 1.575 (DR-P2-018) where distance and rain leave 0.0625 (DR-P2-016).

## Alternatives not taken

- Keep the single-feature line. It is simple, but it blames every effect it cannot see, rain or the hour, on distance, as DR-P2-018 shows.
- Plain least squares with no penalty. With two near-equal distances the solve is badly conditioned: the weights swing with tiny changes in the data, and a trip where the two distances disagree gets a wild prediction.
- Gradient descent on the raw columns. One step size cannot suit columns whose curvatures differ by a factor of millions; the walk stalls.
- Look up the most similar past trips and average their times (nearest neighbours, layer 4). It needs every trip stored and searched at each request, and it cannot extrapolate past the trips it has seen.
