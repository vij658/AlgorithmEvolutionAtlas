<!-- V1 · 2026-12-21 20:08 CST -->
# B-encryption-keys · Encryption and key management

Layer 8 · level 2 · lenses: sec · keep or derive: KEEP

## The pressure

Least privilege limits who may call; it does not protect data that leaves through another door: a copied snapshot, a mis-shared bucket, a disk sent for repair. Data stored in the clear is readable by whoever ends up holding the bytes.

## The block

**Picture.** A strongbox whose key sits in a separate safe with its own guard and visitor book. Stealing the box gives you nothing without a signed visit to the safe.

**Rule.**
- encrypt data at rest and in transit
- envelope encryption: a data key encrypts the data; a master key, kept in a key service, encrypts the data key
- using the master key is a logged, permissioned call, separate from access to the data

**Cost.** One more service on the path, key policies to manage, and a call to the key service for each new data key.

**Breaks when.** Every object asks the key service for its own data key at high rate. At 10,000 objects a second that is 10,000 key calls a second; reusing a data key for 1,000 objects cuts it to 10, at the price of a wider exposure if that one data key leaks.

**Unlocks.** B-tenant-isolation.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Splitting data and key across two separately guarded places means an attacker must defeat both; logging the key's use turns every decryption into evidence.

**Fact** (AWS, dated). AWS secures the cloud itself, and the customer secures what they put in it, including their own data, F003, as of 2026-12-20.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: KMS (master keys, key policies, logged use), Secrets Manager (stores and rotates credentials), S3 and EBS (encryption at rest with KMS keys), ACM (certificates for traffic).

## In numbers

proposed: objects = 10000, reuse = 1000; objects ÷ reuse = 10 key calls a second.

## Referee

none: cited. The block rests on M03 and F003.
