// V1 · 2026-12-21 19:54 CST
// a retry runs the operation again; an idempotent operation cannot tell
static long addOnce(java.util.Set<String> seen, long balance, String requestId, long amount) {
    return seen.add(requestId) ? balance + amount : balance;   // the same request id twice: no second effect
}
