// V1 · 2026-12-21 19:54 CST
// a Lamport clock: one counter per machine
class LamportClock {
    long time;
    long event() { return ++time; }                                  // something happens here, or a message is sent
    void receive(long stamp) { time = Math.max(time, stamp) + 1; }   // a received message is later than its send
}
