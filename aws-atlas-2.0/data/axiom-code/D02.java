// V1 · 2026-12-21 19:54 CST
// one request and its reply: four things can have happened
enum Outcome { WORKED, REQUEST_LOST, RAN_BUT_REPLY_LOST, STILL_RUNNING }
// only WORKED brings an answer; the other three look the same from outside, so a timeout is a guess
