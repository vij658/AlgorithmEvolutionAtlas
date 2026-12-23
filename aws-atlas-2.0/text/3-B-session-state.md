<!-- V7 · 2026-12-23 05:29 CST -->
# B-session-state · Session state

Layer 3 · level 4 · lenses: rel · keep or derive: DERIVE

## The pressure

A fleet of identical machines (B-stateless-fleet) is useful because any machine can answer and any can be lost. A login kept in one machine's memory breaks both: that user must go back to that machine, and when it goes, so does their session. Lose one machine of twenty and 5 percent of the users are signed out.

## The block

**Picture.** A cloakroom with numbered tickets. The coat is in the cloakroom, not on the waiter; any waiter who is given the ticket can fetch it.

**Rule.**
- the browser holds only a session id in a cookie
- a shared store maps the id to the session data, with an expiry equal to the idle timeout, say 30 minutes
- every request starts with one lookup, about a millisecond inside a zone (Q02), not a read of the machine's memory
- the store itself keeps copies, so that losing one machine of its own does not lose sessions
- 2,000,000 sessions of 2 KB each is 4 GB; at 20,000 requests a second that is 20,000 lookups a second
- every request also renews the expiry, a write; renewing only when the last renewal is at least 5 minutes old (one request per session every 100 s) cuts 20,000 writes a second to 5,000, and a session ends up to 5 minutes early, never late

**Cost.** A part in every request's path: a session store at 99.9 percent with an application at 99.99 percent gives 0.999 × 0.9999 = 99.89 percent (Q05). Plus memory for the sessions.

**Breaks when.** The store is down and nobody can sign in or stay signed in; plan for public pages to keep working. Or the session data grows large. Or the cookie holds the data itself without a signature and a user changes it. (A signed token in the cookie needs no store, but cannot be taken back.)

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). State has to live somewhere. Moving it out of the machines that can be lost into a place built to keep it lets the machines stay identical and replaceable.

**Fact** (AWS, dated). F434: DynamoDB's Time to Live removes an item some time after its expiry time, typically within a few days, not at the moment it passes. Until it is removed, an expired item can still appear in Scan and Query results, so the guide tells readers to filter such items out. The TTL attribute must be a number holding Unix time in seconds. The first delete uses no write capacity; deletes copied to global-table replicas do. F437: In the default ElastiCache parameter groups for Valkey and Redis OSS, maxmemory-policy is volatile-lru: when memory is full, only keys that carry a TTL are evicted, least recently used first. With noeviction, a write fails with an out-of-memory error once the node is full. Other policies, such as allkeys-lru, may evict any key.

**Story** `[label: documented]` `[src: src-12factor]`. The Twelve-Factor App calls a login kept in one process's memory, with a router that sends the visitor back to it, a breach of its rules (F475). Its advice is that session state is a good candidate for a datastore that expires entries, such as Memcached or Redis, and that no process should be assumed to remember the previous request (F474, F475).

## On AWS

Pointers only: Amazon ElastiCache or Amazon DynamoDB as the shared store, each with an expiry feature (DynamoDB: F434; ElastiCache: F437). Our reading of F437: sessions usually carry a TTL, so under that default they are the keys that can be evicted first. Look up how each replicates and what happens to entries when a node is lost.

## In numbers

DR-117: availability with the store in series = 0.999 × 0.9999 = 0.9989. DR-118: storage = 2,000,000 × 2 KB = 4 GB.

## Referee

Q05Q06Availability checks the series product used above. BkSessionState checks the renewal rate by simulation and the early ending schedule by schedule.
