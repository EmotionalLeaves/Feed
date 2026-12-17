## 7.12 — 2026-12-17
Quicker search, more feeds

- **Faster search in All feeds.** A search now stops as soon as it has a page of the best matches, instead of gathering every match first: common words like "lingerie" answer in a few hundredths of a second.
- **100,000+ feeds.** Performers found on any tube site are now looked up on all of them, and each site's own listing for them is a feed of its own.

## 7.11 — 2026-12-17
The catalog, ready faster

- **The feed catalog is ready almost straight away.** Its categories now come ready-made in the download, so after a fresh download only the search index is built on the phone (seconds, not a minute). Big categories open by reading straight down a list.
- **Tidier categories.** Anime-board feeds no longer turn up under ethnicity categories just because of words in their posts' tags.
- **More kinds of feeds.** RedGIFs creators, tube channels, and performers looked up across all the tube sites join the catalog as they're found.

## 7.10 — 2026-12-17
Keeps up with a big catalog

- **Faster with tens of thousands of feeds.** Big categories open in a moment instead of most of a second, search stays well under a third of a second, and setting up a freshly downloaded catalog takes about a third of the time it did.
- **80,000+ feeds and climbing.** The catalog now rebuilds back to back, adding about 20,000 feeds a build. Pornhub categories and many more performers are in.
- The catalog is downloaded only once on first launch, even if several parts of the app ask for it at the same time.

## 7.9 — 2026-12-16
Feeds that keep coming

- **New feeds arrive within the hour.** The catalog is rebuilt every hour, and the app catches up each time you open it and hourly in the background, on any connection. Each update is small: only what changed. A phone that's been away applies the missed updates in order. A whole new catalog is downloaded only after more than four days away, and then only on Wi-Fi.
- **Much smaller catalog download.** About 2 MB instead of 13 MB at 25,000 feeds; the phone builds its search index after downloading.
- **25,000+ feeds and growing.** More image boards, six tube sites' tags, performers and categories, RedGIFs tags and Furbooru are in the catalog.
- **Following, at the top of All feeds.** Feeds you follow are listed first. Settings → Sources links to All feeds too.
- **Catalog feed pages keep their name** after the app has been closed in the background.

## 7.8 — 2026-12-16
Every feed, in one place

- **All feeds.** Search → "All feeds" lists every working feed the app knows, by category and subcategory, or search them all by name. Sort by popular, freshest or most reliable. Follow, mute or hide any feed, or hide a whole site; your choices stay through every update. Open a feed to scroll it on its own.
- **For You draws from them.** It now picks from the whole catalog: the feeds you follow first, then the ones that match your tastes best.
- **Kept up to date by itself.** The catalog downloads the first time you open the app (with a progress bar), then updates in the background on Wi-Fi. It's rebuilt every few hours on GitHub, and every feed in it has been checked to load and to have posts from the last 30 days. It starts at about 1,100 feeds and grows from here.
- **e621 works again.** Its site changed how it answers; posts from it load again.
- **Content rules narrowed** to real harm only: fantasy, role-play, kink and drawn content all stay, and search answers every adult term.

## 7.7 — 2026-12-16
Tablets, and quicker source checks

- **Fits tablets and phones held sideways.** The calculator lock's keys no longer run off the bottom of a wide screen. On a tablet, Settings, Sources, Your taste, the age check and the topic picker sit in a centred column instead of stretching edge to edge, and Library shows more, smaller tiles per row.
- **Check sources answers faster.** A site that's limiting requests (often Reddit) is reported as resting straight away instead of after a 30-second wait, and a slow photo-set site gives up after 10 seconds with "slow right now".
- **Tidier corners.** Rounded corners across the app now come in a few matching sizes.

## 7.6 — 2026-12-16
Easier to find things, easier to read

- **Search in Settings.** Tap the magnifier at the top of Settings and type: matching options show up with their section, and tapping one takes you straight to it (it glows for a moment). Options folded under "More playback options" are found too.
- **Large text works.** With your phone's text size turned up, the bottom tabs, the feed's tabs, Library's tabs, the counts in Settings and the rows of buttons in Library and Search no longer get cut off or broken into pieces.

## 7.5 — 2026-12-16
For You finds more of what you like

- **More of your tastes, less of the same thing.** Once For You has found two things you like, it keeps looking for a third for a while instead of settling. On the test simulation, people with three tastes got all three served noticeably more often, and the feed repeated one theme less, with no drop in how much they enjoyed it.
- **Moving on is noticed sooner.** If you stop liking everything For You had learned, it starts looking around properly right away instead of slowly.

## 7.4 — 2026-12-16
See which sites work on your phone

- **Check sources names every tube site.** Settings → Sources → Check sources now ends with "Tube sites: N of 49 work here" and lists the ones that don't, with what went wrong. Copy report includes them, and so does Settings → Help → Diagnostics.

## 7.3 — 2026-12-16
Lighter and quicker

- **Pages are read in one pass.** The way the app searched each web page for videos copied the whole page once for every video it found. Now it reads each page once, so search uses about a quarter less memory, finishes sooner, and the first fresh posts arrive in about 5 seconds instead of 10 on the test phone.
- **Live cams load faster:** the three cam sites are asked at the same time instead of one after another.
- **Sources → Check sources is more honest:** a site that shows a state age-verification page now says so instead of looking broken.

## 7.2 — 2026-12-16
Smoother while things load

- **No more freezes while pages load.** Some screens read whole web pages on the thread that draws the app, which could freeze it for seconds on a slow phone: looking for a longer or sharper copy of a video, Search's Discover rows, opening a video's stream, live checks and Reddit comments. All of that now happens in the background.
- **Photo-set search keeps what it found** when the photo site is slow, instead of coming back empty.
- Under the hood: every build now checks on an emulator that the app reopens on the same post after Android closes it, and measures how long the first fresh posts take.

## 7.1 — 2026-12-16
Search doesn't wait on Reddit

- **Search finishes sooner when Reddit is limiting requests.** Reddit sometimes refuses requests for a few minutes. Search used to wait its full 14 seconds on Reddit anyway; now it answers from Reddit posts already loaded and leaves Reddit alone until it's ready again.
- Under the hood: every build now checks every site live and lists the results, and the Diagnostics screen is tested on an emulator.

## 7.0 — 2026-12-16
A rebuilt app shell: same feeds, steadier underneath

- **You land where you left off.** If Android closes the app in the background, coming back opens the feed on the post you were on, with what was coming next. Lists opened from Search or Library (and "More like this") come back too, instead of an empty screen.
- **Diagnostics in Settings → Help.** A log of the last crash and recent problems (a site that wouldn't load, a video that wouldn't play, an update that failed), ready to copy or share. It names sites, never what you watched. After a crash, the next launch offers the report once.
- **A quiet "Offline" mark** when the phone loses its connection; what's loaded keeps playing.
- **Tidier hold menu.** The everyday actions come first; video tools, while-you-watch options and hide/share/report are folded into groups a tap away.
- **Tips one at a time.** The first-run gesture tips are a small pill under the tabs instead of a card over the first post.
- **Feed tabs never slide under the icons** on narrower phones; they scroll instead.
- **Playback settings fold their finer options** under one row.
- **Search's result count stays on one line.**
- Under the hood: database upgrades now have a tested migration path, the biggest screen file is split into focused parts, test-only code is out of the app, and releases build in about a third of the time.

## 6.30 — 2026-12-11
Search shows what you searched for

- **Search results now match what you typed.** Videos that actually contain your words — in the title, a tag, or a credited performer — always rank above ones that don't. Before, your general taste and a video's quality were added to every result and could outweigh the match, so unrelated-but-on-taste videos floated to the top. Once there are enough real matches, the unrelated ones are dropped entirely.
- **One-word searches match properly too.** They used to get no partial credit at all, which left taste deciding the order.
- **The same scene shows once.** A copy of the same video from another site, or another cut of it, is now collapsed even when its title is worded a little differently (an added "HD" or studio name). Numbered parts and episodes still count as separate videos.

## 6.29.1 — 2026-11-21
Less of the same (fixed)

- **6.29's "same scene" check no longer mixes up numbered parts:** "Scene 12" and "Scene 13", or part 1 and part 2, count as different videos. It also needs more of a title in common before two count as the same scene. (6.29 didn't pass its checks and wasn't published; this release carries its changes.)

## 6.29 — 2026-11-21
Less of the same

- **Less of the same thing over and over:**
  - **One performer no longer fills the feed.** Within any dozen posts, she appears at most twice while there's anyone else to show, whichever site or uploader the videos come from. This rule ranks above keeping sites balanced. Her own page and a Following feed of just her still play through.
  - **The same scene from another site, or another cut of it, isn't shown again** within 40 posts. It's matched by title, so a different site's added words ("HD", the studio name) don't make it count as new.

## 6.28 — 2026-11-21
Your week, by who

- **Your week (top of History) now names the performer you watched most,** with her face, ahead of the uploader you watched most. Tap her for her page.
