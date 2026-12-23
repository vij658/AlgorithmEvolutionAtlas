<!-- V4 · 2026-12-23 08:30 CST -->
# DS-010 · File sync and sharing

## The ask

Keep one folder identical across a person's laptop, phone and tablet, and let them share it with others. The figures are invented and each is worked out.

- 5 million people with a 10 GB folder each: 5,000,000 × 10 GB = 50 PB of file content.
- 5,000 files a folder is 25 billion file records; at 500 bytes each, 12.5 TB of folder data.
- Each person changes 50 files a day: 5,000,000 × 50 ÷ 86,400 = 2,894 changes a second, 8,681 at three times the average (B-sizing).
- Devices go offline for days. A change must reach the other devices within seconds when they are online, and no edit may be lost.

proposed: peak changes = 5000000 × 50 ÷ 86400 × 3 = 8681 a second.

## Version 1: one machine

One server keeps every folder on its own disk. Each device uploads a whole file when it changes and asks every minute for a list of what changed. For a family's photos it works. It breaks on size and on waste: 50 PB is far beyond one machine, and changing one line of a 1 GB file uploads the whole gigabyte again.

## Then, one pressure at a time

### Step 1 · Bytes as named chunks

**Pressure.** 50 PB of content, and a small edit to a big file resends all of it.
**Block.** B-object-storage and B-content-dedup: cut each file into 4 MB chunks and name each chunk by a hash of its bytes. A chunk is put once under its name; a 10 GB folder of 5,000 files, 2 MB each on average, is mostly one chunk per file: at least 5,000, and at most 5,000 + 10 GB ÷ 4 MB = 7,500. An edit uploads only the chunks whose names changed, usually one.
**Cost.** The device must hash every chunk it writes. A file is now a list of chunk names, which must live somewhere.
**Next.** The lists of chunks are the real folder.

### Step 2 · The folder as records

**Pressure.** 25 billion file records, each with a path, a size, a version and its chunk list, and the device must ask "what is in this folder now" in one call.
**Block.** B-record-store: one record per file, indexed by folder and path, holding the chunk names and a version number that rises on every change.
**Cost.** The records are the truth; losing them loses the meaning of 50 PB of chunks. They need copies of their own, and 12.5 TB will soon need splitting by folder.
**Next.** A device that was offline must learn what changed.

### Step 3 · A log of changes per folder

**Pressure.** A laptop comes back after three days. Listing all 5,000 files to compare them is slow and misses deletions.
**Block.** B-append-only-log and B-change-stream: every change to a folder is appended to that folder's log with the next position. Each device stores the last position it has applied and asks for everything after it.
**Cost.** The log grows forever unless it is cut; a device further behind than the cut must fall back to a full listing.
**Next.** Online devices should not have to ask at all.

### Step 4 · Tell the other devices

**Pressure.** Asking every minute from 15 million devices (5 million people with three each) is 15,000,000 ÷ 60 = 250,000 requests a second, nearly all answering "nothing new".
**Block.** B-pub-sub: each folder is a topic; a device online subscribes to the topics of its folders. A change publishes "folder F is at position n", and the device reads the log from its own position.
**Cost.** A notice can be lost; the device still checks the log when it reconnects, so a lost notice delays a change, never loses it.
**Next.** Sharing puts other people in the folder.

### Step 5 · Share with care

**Pressure.** Ana shares a project folder with Ben to read and Cleo to edit. Every request must be checked, and 8,681 changes a second must not each scan a list of people.
**Block.** B-identity-permission: every request names a person, an action and a folder; a share is a statement on the folder, such as Ben may read and Cleo may edit. Allowed = some statement allows it and none denies it.
**Cost.** A removed share must also stop notices and log reads at once; chunk names alone give no access, so chunk reads go through the same check.
**Next.** Two people, or two devices, can now change one file at once.

### Step 6 · When two edits meet

**Pressure.** Ana edits a file on a plane while Cleo edits the same file at her desk. Both upload version 8 of a file that was at version 7.
**Block.** B-conflict-resolution: the record store accepts the first version 8; the second upload, based on 7, is not merged blindly but kept beside it as a conflicted copy with the editor's name, and both people see both.
**Cost.** People have to merge by hand. Last writer wins would be simpler and would silently lose one person's afternoon.
**Next.** Nothing more of our own: one Region and no live co-editing, so no agreement on every keystroke.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 50 PB, small edits send little | B-object-storage, B-content-dedup | S3 |
| the folder as records | B-record-store | DynamoDB or Aurora |
| catch up after days offline | B-append-only-log | a change table keyed by folder and position |
| change notices in seconds | B-pub-sub | API Gateway WebSocket APIs or AWS IoT Core |
| shares checked on every call | B-identity-permission | IAM for the service, our own share table for people |
| two edits at once | B-conflict-resolution | service code |

When the notice service fails, devices keep working and pick up changes from the log when they next check; nothing is lost. The weak spot is the record store, whose loss would leave chunks with no meaning.

## Alternatives not taken

- Upload whole files: much simpler, but every small edit resends the file. It wins for folders of small documents.
- Merge text edits automatically: no conflicted copies, but only for formats the service understands. It wins for a notes app.
- Poll every minute: no notice service, but 250,000 idle requests a second. It wins below a few thousand devices.

## The six lenses, one line each

- Operational excellence: watch the time from a change to its arrival on another device.
- Security: every chunk read is checked against the share, and chunks are encrypted at rest.
- Reliability: the log makes every device able to catch up from any point it reached.
- Performance efficiency: an edit sends one chunk, not one file.
- Cost optimization: identical chunks are stored once across all folders.
- Sustainability: chunks that no record names any more are deleted.

## Referee

D04SameOrder checks that copies that apply the same changes in the same order end in the same state, which is why every device follows the folder's log in position order. D08Hashing checks that distinct keys spread evenly. The chunk, request and storage figures are proposed: sums.
