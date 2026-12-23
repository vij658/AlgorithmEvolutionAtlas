<!-- V7 · 2026-12-23 08:03 CST -->
# B-encryption-keys · Encryption and key management

Layer 8 · level 2 · lenses: sec · keep or derive: KEEP

## The pressure

The store holds 10,000,000 objects of 1 MB each: 10 TB. If a disk, a backup or a copy leaks, the plain data leaks with it, so the data must be encrypted. That moves the secret from the data to the key, and raises two new problems: where the keys live, and what happens on the day a key must change. Re-encrypting 10 TB to change one key is a project, not a setting.

## The block

**Picture.** A safe-deposit room. Every box has its own small key. Those small keys hang in a locked cabinet, and the cabinet's key is held by the bank, which writes down every time it is used.

**Rule.**
- each object is encrypted with its own data key; the data key is stored next to it only in wrapped form (encrypted under another key), wrapped by a master key
- reading needs two permissions: to the data, and to use the master key; both uses are recorded
- changing the master key re-wraps the data keys: 10,000,000 × 32 bytes = 320 MB, against 10,000,000 × 1 MB = 10 TB to re-encrypt everything
- passwords and tokens are secrets too: keep them in a store that hands them out by permission and can change them, never in code or in files

**Cost.** One more call before a read, which is why data keys are held for a short time and reused. And a new part in the request path: if the master key cannot be used, nothing under it can be read, so its availability multiplies into the product of Q05.

**Breaks when.** The master key is disabled or deleted. The data is still there and cannot be read by anyone, ever, so the durability of the data is only as good as the durability of the key. The second break is one role holding both permissions: a leaked role then gets the data and the key together.

**Unlocks.** Nothing stands on it in the tree yet; B-backup-restore on layer 6 needs the keys to be restorable as well.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Encryption does not remove the secret; it concentrates it in something small enough to guard, count and record. The smaller the thing that must be protected, the cheaper it is to protect it well and to replace it.

**Fact** (AWS, dated). F003: the customer is responsible for security in the cloud, which depends on the services chosen, for example guest systems, applications, firewalls and their own data. The fact does not name keys; guarding the keys is one way the customer meets that duty for the data.

**Story** `[label: documented]` `[src: src-kms-blog-2014]`. AWS's 2014 post introducing its Key Management Service describes the state before it: server-side encryption in S3, EBS, Redshift and two RDS engines used master keys that AWS itself generated, stored and managed, and customers had no central place to manage their own. KMS added one, with keys created, rotated, enabled and disabled on request, defined per service, application type or data classification, and every use logged (F995).

## On AWS

Pointers only: AWS Key Management Service (keys, wrapping and key policies) and AWS Secrets Manager (secrets and their rotation). Look up how each service charges and how a key policy is evaluated.

## In numbers

DR-164: bytes moved when the master key changes = objects × key size = 10,000,000 × 32 = 320 MB, against objects × object size = 10,000,000 × 1,000,000 = 10 TB.

## Referee

BkEncryptionKeys wraps one data key per object under a master key. It checks that a rotation moves only the keys, 32 bytes each (320 MB against 10 TB), that the old key then opens nothing, that one shared key would re-encrypt everything and open everything when leaked, that reading needs both permissions, and that a disabled key leaves everything unreadable.
