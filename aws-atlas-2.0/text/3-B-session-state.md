<!-- V2 · 2026-12-21 20:46 CST -->
# B-session-state · Session state

Layer 3 · level 4 · lenses: rel · keep or derive: DERIVE

## The pressure

A fleet of identical machines (B-stateless-fleet) is useful because any machine can answer and any can be lost. A login kept in one machine's memory breaks both: that user must go back to that machine, and when it goes, so does their session. Lose one machine of twenty and 5 percent of the users are signed out.

## The block

**Picture.** A cloakroom with numbered tickets. The coat is in the cloakroom, not on the waiter; any waiter who is given the ticket can fetch it.

**Rule.**
- the browser holds only a session id in a cookie
- a shared store maps the id to the session data, with an expiry equal to the idle timeout, say 30 minutes
- every request starts with one lookup, about a millisecond inside a zone (Q02); the data is read from the store, not from the machine's memory
- the store itself keeps copies, so that losing one machine of its own does not lose sessions
- 2,000,000 sessions of 2 KB each is 4 GB; at 20,000 requests a second that is 20,000 lookups a second

**Cost.** A part in every request's path: a session store at 99.9 percent with an application at 99.99 percent gives 0.999 × 0.9999 = 99.89 percent (Q05). Plus memory for the sessions and a lookup per request.

**Breaks when.** The store is down and nobody can sign in or stay signed in; plan for public pages to keep working. Or the session data grows large. Or the cookie holds the data itself without a signature and a user changes it. (A signed token in the cookie needs no store but cannot be taken back and is small.)

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). State has to live somewhere. Moving it out of the machines that can be lost into a place built to keep it lets the machines stay identical and replaceable.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Amazon ElastiCache or Amazon DynamoDB as the shared store, each with an expiry feature. Look up how each replicates and what happens to entries when a node is lost.

## In numbers

DR-117: availability with the store in series = 0.999 × 0.9999 = 0.9989. DR-118: storage = 2,000,000 × 2 KB = 4 GB.

## Referee

Q05Q06Availability checks the series product used above.
