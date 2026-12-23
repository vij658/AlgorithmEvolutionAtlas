<!-- V1 · 2026-12-23 15:56 CST -->
# Layer 8 · Judge and guard

Layer 7 let the system act, and nobody yet knows how often it acts well. A few tries by hand show almost nothing. The repair is to measure before trusting.

Fix the cases first (B-evaluation-set). Let code decide where it can (B-program-scoring), and make sure the answers were not learned by heart (B-test-contamination). A score from a sample has a width (B-score-uncertainty), and two versions are told apart on the same cases (B-paired-comparison-eval). Where only a reader can judge, ask how far readers agree (B-rater-agreement), let a model grade once it has been tested against them (B-model-judge), and watch its leanings (B-judge-bias). An agent is graded by what it changed and how (B-trajectory-evaluation). Then no change ships without passing (B-release-gate).

Measuring is not enough, because some people will push on the system on purpose. It reads text it must not obey (B-prompt-injection), so inputs and outputs are screened (B-input-output-filters), it gets only the permissions it needs (B-narrow-permissions), attacks are tried first by its owners (B-red-teaming), private data is handled with care (B-personal-data-handling) because models can repeat what they memorised (B-memorised-text), claims are checked against sources (B-claim-checking), the system is allowed to say it does not know (B-abstention), quality is watched in use (B-quality-monitoring) and every release can be traced (B-lineage-record).

What breaks next: text is not the only thing people send. Pictures, sound and video have no tokens yet, and layer 9 makes them.
