// V1 · 2026-12-21 19:54 CST
// allowed only when some statement allows it and none explicitly denies it
static boolean allowed(boolean someAllow, boolean someDeny) { return someAllow && !someDeny; }
