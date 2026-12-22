<!-- V1 · 2026-12-21 18:17 CST -->
# referee/ : the code decides what code can decide

One Java class per axiom (or per pair that share a model). Rules:

1. Java 11, no libraries: it must compile with `javac --release 11`.
2. Fixed seed (`new Random(20261221L)`) for anything random; exhaustive enumeration wherever the model is small enough.
3. The first line printed is `OK <axiom ids separated by commas> checks=<n>`, then exit 0. On any failure print `FAIL <id> <what>` and `System.exit(1)`. A referee finishes within two minutes.
4. A referee checks the claim of the axiom against a model built in a different way from the formula it checks (count both sides by different routes). It never just re-types the formula.
5. A claim that is only true under a stated assumption gets the counter-case too (Q06: independent copies against copies with a shared cause).
6. Add one row per axiom to `INDEX.csv` (`axiom_id,class,0,new`). Then run `python3 -I tools/awsatlas.py referee`: it compiles every class here, runs each class listed in the index, and writes the real `checks` and `status` (`ok` or `fail`) back. Never type those two by hand.

An axiom with `status=ok` in `data/axioms.csv` and a referee kind other than `cited` needs an `ok` row here; the lead changes `status`, not the referee lane.

Write the model first, the check second, and say in a comment what the model is.
