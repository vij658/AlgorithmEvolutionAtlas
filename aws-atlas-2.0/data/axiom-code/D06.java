// V1 · 2026-12-21 19:54 CST
// while two sides cannot talk, each side has exactly two choices
enum Choice { REFUSE, ANSWER_FROM_LOCAL_COPY }
// REFUSE keeps the answers consistent but not available; ANSWER_FROM_LOCAL_COPY is available but may be stale
