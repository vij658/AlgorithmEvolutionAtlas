<!-- V5 · 2026-12-23 08:41 CST -->
# DS-029 · Global content delivery

## The ask

Serve the images and pages of a site from near each user, anywhere in the world, and keep them fresh when the site changes them. The figures are invented and each is worked out.

- 50,000 requests a second at the peak, averaging 200 KB each: 50,000 × 200 KB = 10 GB a second, 80 gigabits a second.
- Users up to 12,000 km from the one origin Region: a round trip of at least 12,000 ÷ 100 = 120 ms (Q02).
- 2,000 pages change often; images change by being replaced, never edited.
- A changed page should show within a minute; a deleted image within an hour.

DR-018 is the same sum: requests that reach the origin = 50,000 × (1 − 0.95) = 2,500 a second at a 95 percent hit rate.

## Version 1: one machine

One web server in one Region with the files on its disk. It works for ten users nearby. What breaks first is the pipe: 80 gigabits a second cannot leave one machine. Right behind it is distance: a page of 30 images over 6 connections needs about 5 round trips, 5 × 120 = 600 ms of waiting before any work, for users on the far side.

## Then, one pressure at a time

### Step 1 · Files in object storage

**Pressure.** Files on one server's disk die with it, and a fleet of servers would each need every file.
**Block.** B-object-storage: every image and page part is an object, put and got by name. Each new version of an image gets a new name, such as one with its content hash, so nothing is ever overwritten. The bucket is the origin.
**Cost.** Pages that refer to images must be rewritten with the new names on each change.
**Next.** The origin is still far from most users.

### Step 2 · Copies near the users

**Pressure.** 10 GB a second from one Region, and 120 ms round trips for the farthest users.
**Block.** B-edge-cache: many locations around the world keep copies of what their users ask for. At a 95 percent hit rate the origin sees 2,500 requests a second, 0.5 GB a second, and a user's round trip falls to that of the nearest location, about 10 ms at 1,000 km. A 2010 paper on Akamai dates the start of content delivery networks more than a decade earlier (F512).
**Cost.** A copy can be out of date, and a response meant for one user must never be stored for others.
**Next.** Each user must be sent to a nearby location.

### Step 3 · Names that point nearby

**Pressure.** The site has one name; a user in another continent must reach a location near them, not one near the origin.
**Block.** B-dns: the site's name answers each resolver with the address of a nearby location, with a lifetime of 60 seconds, so a location that is taken out of service stops receiving new users within about a minute.
**Cost.** Some resolvers keep answers longer than they should, and a user behind a resolver far from them may be sent to a location far from them too.
**Next.** The copies must stay fresh.

### Step 4 · Lifetimes by kind of file

**Pressure.** A changed page must show within a minute; a deleted image within an hour.
**Block.** B-eviction-ttl: images, which never change under a name, live a year at the edge; pages live 60 seconds. A deleted image is also removed from every location on request, which meets the hour. The refresh load from pages is bounded: 2,000 hot pages refreshed every 60 seconds by each of, say, 100 locations is 2,000 × 100 ÷ 60 = 3,333 requests a second at the origin.
**Cost.** 3,333 page renders a second at the origin, on top of the 2,500 misses: 5,833 requests a second in all, so the hit rate over all requests is 1 − 5,833 ÷ 50,000 = 88 percent, not the 95 percent assumed above.
**Next.** The origin must not render the same page 100 times a minute.

### Step 5 · A cache at the origin

**Pressure.** 100 locations each asking for the same page once a minute make the page renderer do the same work 100 times.
**Block.** B-cache-aside: the origin keeps rendered pages in memory for 30 seconds; the first request renders and stores, the next 99 read the copy. At a 95 percent hit rate the renderer sees 3,333 × 0.05 = 167 requests a second.
**Cost.** A page can now be up to 30 + 60 = 90 seconds old at the edge, over the minute asked; the origin cache must be emptied for a page when it is published.
**Next.** Nothing more of our own: one origin Region is enough for files that live in durable storage, so routing between Regions (B-global-routing) is left out until the ask names the loss of a Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| files kept safe, new name per version | B-object-storage | Amazon S3 (F002) |
| copies near every user | B-edge-cache | Amazon CloudFront |
| each user sent nearby | B-dns | Amazon Route 53, CloudFront's own names |
| pages fresh in a minute, images in an hour | B-eviction-ttl | cache lifetimes, CloudFront invalidation |
| origin renders each page once | B-cache-aside | ElastiCache in front of the renderer |

When one location fails, its name stops pointing there and its users go to the next nearest, a little slower. When the origin fails, images keep coming from the edge for their year, while pages stop refreshing after 60 seconds; a second origin is the next step if that matters.

## Alternatives not taken

- Servers in every Region instead of an edge network: full control, many fleets to run. It wins when pages are made per user and cannot be stored.
- One long lifetime for everything and removal on change: fewer refreshes, but every edit needs a removal request that reaches every location. It wins for sites that change weekly.
- No origin cache: simpler, 3,333 renders a second. It wins when pages are cheap to make.

## The six lenses, one line each

- Operational excellence: alarm on the edge hit rate and the origin error rate.
- Security: only the edge may read the bucket; personal pages are marked never to be stored.
- Reliability: images outlive an origin failure at the edge.
- Performance efficiency: 88 percent of requests come from a nearby location, and the origin's own cache holds the renderer to 167 a second.
- Cost optimization: data out of the origin is the big line, and the hit rate cuts it.
- Sustainability: bytes travel 1,000 km instead of 12,000.

## Referee

Q02Distance checks that no round trip beats the fibre floor, which sets the 120 ms that the edge removes. The hit rates and refresh rates are proposed: sums.
