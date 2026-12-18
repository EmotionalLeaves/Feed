# Changelog

## 7.29 — 2026-12-18

- **Tighter feed names in search:** "girl on girl" no longer turns up "girl on top".

## 7.28 — 2026-12-18

Sharper feed search

- **Whole words:** "joi" no longer finds "joints"; plurals still count.
- **Feed names first:** a feed named for what you searched comes before ones that only mention it.
- **Every part shows:** when no feed has all of your words, each part gets its own share of the list ("two girls on a couch": threesome, lesbian and couch feeds).

## 7.27 — 2026-12-18

- **More like this** in a catalog feed's menu finds similar feeds with the same smart search.

## 7.26 — 2026-12-18

Search that understands

- **Slang and abbreviations:** "joi", "pov", "bbw", "dp", "pawg" and hundreds more are understood, along with emoji (🍑, 🍆, 💦) and words in other languages (tetas, nakadashi, titten…).
- **Descriptions:** "two girls on a couch" looks for lesbian, threesome, sofa…, and each part of a search can be found by any of its words.
- **Typos:** a word that isn't anywhere is matched to the closest one that is ("lesbain" finds "lesbian").
- **Never empty:** if nothing has every word, the closest matches show, and a quiet line says so; if not one word is known, the most popular feeds show.
- **Thin results get widened:** a search with few results is asked again in more common words, and the results are added.
- **Searches that found little** are kept on your phone only (Settings → Privacy) so the dictionary can grow.

## 7.25 — 2026-12-18

- **Lighter launch.** Starting the app no longer counts every feed in the catalog just to see that it's there.

## 7.24 — 2026-12-18

- **The feed catalog's search index is built before the catalog goes live** (now over 500,000 feeds), without the extra journal writing. On the test emulator this made no measurable difference.

## 7.23 — 2026-12-18

Fediverse feeds that answer, nhentai fix

- **The newest-English nhentai feed works again.** It asked nhentai for a sort it no longer accepts.
- **Default fediverse feeds that load.** rubber.social and sex.social no longer answer without an account, so they're gone; cum.salon is now its #nsfw hashtag.

## 7.21 — 2026-12-18

- **Plurals match in search.** "glasses" finds "glass", "kisses" finds "kiss".

## 7.20 — 2026-12-18

- **Derpibooru and Furbooru feeds show their newest posts first** in the catalog (their best-rated pages are mostly years old).
- **Data saver respected.** With Data saver on, background catalog updates wait for Wi-Fi; opening the app still updates.

## 7.19 — 2026-12-18

- **Search shows results as they come in** without each site waiting for the others.

## 7.18 — 2026-12-17

- **Feeds for your search.** Search results open with a "N feeds for …" row that opens the feed catalog on the same words.
- **Search pages stay on topic.** Tapping a tag or opening a followed search keeps only posts about it.
- **Back after a while?** If the catalog updates since your last visit add up to more than the whole catalog, it downloads the whole catalog instead.
- **"Not checked yet"** marks feeds from sites GitHub can't reach; the app checks each the first time you open it.
- Feeds from sites blocked where you are stay out of sight unless you've set a proxy.

## 7.16 — 2026-12-17

Relevant search

- **Whole words only:** "ass" no longer matches "class". Plurals count, filler words like "porn" and "video" are ignored, and a result needs all your words to count as a match.
- **The feed catalog puts exact names first**, then names that start with your words.
- **Your feed's interest searches** drop videos that aren't about the interest.

## 7.15 — 2026-12-17

- A site that refuses to load because of your state or region now shows as blocked where you are, with the proxy option.

## 7.14 — 2026-12-17

- **Half the first download.** The feed catalog downloads in a tighter format: about 12 MB instead of 21 MB.

## 7.13 — 2026-12-17

- **Settings shows the whole catalog:** every feed and how many sites they come from.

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

## 6.27.4 — 2026-11-21

Hold to follow, everywhere

- **Holding a face follows them everywhere faces show:** Library → Following's "You watch them a lot", and the Often with and Similar creators rows on a creator's page.

## 6.27.3 — 2026-11-21

Hold a face to follow

- **On Discover, hold a face in Creators for you or Often with people you watch to follow them.** They move out of the suggestions and into your Following.

## 6.27.2 — 2026-11-21

Lighter name matching

- **Recognising performers in titles takes far less work** now that the app knows thousands of names: each title's two- and three-word runs are looked up, instead of the title being searched once for every name. That means less battery and smoother scrolling when big lists load.

## 6.27.1 — 2026-11-21

Who you follow, at a glance

- **People you follow are lit on a post:** their chip shows in the brand colour, so you can see at a glance who in a video you already follow.

## 6.27 — 2026-11-21

Hold to follow

- **Hold a performer's chip on a post to follow her** (hold again to stop), without leaving the video. A tap still opens her page.

## 6.26.1 — 2026-11-21

HQPorner steadier

- HQPorner's player page is asked once more when it doesn't answer the first time, so its videos play in the app's own player more often instead of the site's web player.

## 6.26 — 2026-11-21

Data saver on mobile data

- **New setting, Data saver on mobile data** (Settings, under Data saver): videos are capped at 480p while you're on mobile data and go back to full quality on Wi-Fi, switching by itself as the phone moves between them.

## 6.25.2 — 2026-11-21

Porntrex change undone

- Undid 6.25.1's HTTP/1.1 change for Porntrex: the device check showed it didn't get past the site's bot check. Porntrex still works whenever the check lets the app through, and its videos still turn up from the other sites that carry them.

## 6.25.1 — 2026-11-21

Porntrex over HTTP/1.1

- **Porntrex is asked over HTTP/1.1:** its bot check had been turning the app away while letting the same request through from a plain client.

## 6.25 — 2026-11-21

The TV keeps going

- **Casting keeps going:** when a video ends on the TV, the next video in the feed that can play there follows on its own. Ones that only play on their own site are passed over.

## 6.24.1 — 2026-11-21

Second chance after a refusal

- A site's list that's refused once (a bot check's "403", as Porntrex sometimes answers) is asked again a moment later, instead of leaving its videos out of that load.

## 6.24 — 2026-11-21

Saved, by person

- **Saved sorts itself by the people in it:** everyone in three or more of your saved posts gets a folder chip (with her face) next to the tag folders. Tap one for just her.
- **Performer chips on posts show her face** when the app has a still of her.

## 6.23.2 — 2026-11-21

Steadier site lists

- **A site's newest or top list that comes back empty is asked again once**, a moment later. Some sites (Analdin) now and then send a first visit to an advertiser's page instead of the list, and their videos went missing from that load.

## 6.23.1 — 2026-11-21

Stop casting

- **Stop casting** is in the hold menu while a TV is playing.

## 6.23 — 2026-11-21

Cast to TV

- **Cast to TV:** hold a video → Cast to TV, pick your Chromecast or Google TV, and it plays there from where you were. The phone's copy pauses.
  - **Discreet:** nothing shows in the phone's notifications or lock screen, and the TV is told only "Video".
  - **Needs Google Play services.** Videos from sites that only serve their files to their own pages can't be cast; the app says so.

## 6.22.1 — 2026-11-21

Order and filter tag pages too

- **Tag pages get the same chips:** Newest, Longest and Not watched, above the grid.

## 6.22 — 2026-11-21

What you haven't watched

- **"Not watched" on a creator's or performer's page** hides everything of theirs you've already seen, so you can go straight to what's new to you. It combines with Newest, Longest and the tag chips.

## 6.21.2 — 2026-11-21

Photo sets load again

- **Photo sets load again:** BabeSource had started turning away requests that didn't look like a browser. The app now asks it the way it asks the video sites.

## 6.21.1 — 2026-11-21

More like this, with the same faces

- **More like this now also looks for the people in the video,** and one each of those they're most often with, alongside its creator and tags.

## 6.21 — 2026-11-21

Did you mean

- **Typed a name slightly wrong?** When a search for a name finds little, the app offers the person it knows with a name like it ("lena pual" → Did you mean Lena Paul?). Tap it to search again.

## 6.20 — 2026-11-21

People you watch, in Library

- **Library → Following starts with the people you watch a lot but don't follow yet,** shown as faces with how many of their videos you've watched. Tap one for her page.

## 6.19.1 — 2026-11-21

Newest and longest on a page

- **A creator's or performer's page can be put in order:** Newest or Longest chips above the grid, alongside the chips for what they make most.

## 6.19 — 2026-11-21

Popular searches as you type

- **As you type a search, popular searches from the sites show up** under your own matches ("redhead" → redhead anal, redhead milf, redhead pov…), marked with a trending arrow. They're asked for after a short pause in typing. Anything that could suggest a minor is left out.

## 6.18.3 — 2026-11-21

Picture cache back to full size

- The in-memory picture cache is back to its usual size (a quarter of the app's memory, at most 128 MB), so scrolling back doesn't reload thumbnails. The 6.18.2 cap had made it smaller than needed on most phones.

## 6.18.2 — 2026-11-21

Lighter on memory

- **The feed holds fewer decoded pictures in memory** (at most 128 MB), so long sessions are less likely to be closed by Android on phones with less memory.

## 6.18.1 — 2026-11-21

Videos with both

- **"Often with" on a performer's search card now finds the videos with both of them** in one tap, not just the other person.
- Combined searches ("name + name", "name + tag") also count the performers a site credits.
- Members-only qualities listed by some sites as a link to their login page are skipped, so the best quality that actually plays is picked.

## 6.18 — 2026-11-21

Your searches on Discover

- **Discover shows a row for each search you follow** (up to three), with its newest finds you haven't seen.
- **Searching a performer's name now ranks videos the site credits her in** near the top, even when the title doesn't name her. The New with people you watch row includes them too.

## 6.17.1 — 2026-11-21

Credited performers everywhere

- **Following a performer now also brings videos where she's only credited by the site** (not named in the title), and For You learns from those credits the way it learns from names in titles.

## 6.17 — 2026-11-21

Your follows at a tap

- **Tap Following again** (while you're on it) for a row of everyone and everything you follow: people, searches, tags and sites. Tap one to see just that.
- **Searched something again?** The Follow search button is shown in colour, since you keep coming back to it.

## 6.16 — 2026-11-21

Follow a search

- **Follow a search:** search for anything ("redhead pov", "office anal") and tap **Follow search** above the results. Posts with every one of its words, from every site, then come to Following, and count toward its new-post number.
- Followed searches are listed in Library → Following as searches; open one to see its latest, or unfollow it there.

## 6.15.1 — 2026-11-21

HQPorner plays in the app's player

- **HQPorner videos play in the app's own player** (with all its gestures, speed and quality), no longer in the site's web player. Its player page only answers when the video page is named as where it was opened from.

## 6.15 — 2026-11-21

Narrow a page by what they make

- **A creator's or performer's page now has chips for what they make most** (anal, milf, pov…) above the grid. Tap one to see only those, tap All to see everything again.

## 6.14.1 — 2026-11-21

Faces appear as they're found

- Avatars showing a performer's initial switch to her picture as soon as one is found, for example while her page is loading, without having to reopen it.

## 6.14 — 2026-11-21

Faces for performers

- **Performers get a picture:** wherever a performer's round avatar shows (Often with, her page, your follows, captions), it's now a still from one of her own videos rather than just her initial. The still comes from the latest listing that names only her. With Blur previews on, the initial stays.
- **Hiding a performer now also hides videos whose site credits her,** whoever uploaded them.

## 6.13 — 2026-11-21

Often with people you watch

- **New Discover row, "Often with people you watch":** performers who keep turning up alongside the ones you watch and follow, that you don't follow yet. Tap one for her page.
- **Creators for you and the people typeahead** now also count the performers sites credit, not only the ones titles name.

## 6.12.1 — 2026-11-21

Often with on her page

- **A performer's page shows who she's often with,** as a row of faces above Similar creators. Tap one to go to her page.

## 6.12 — 2026-11-21

Often with

- **"Often with" on a performer's card:** search a name and see who she's most often in videos with. The app learns it from every listing that names two or more people. Tap one to go on to her.
- **Pornhub's and XVideos' credited pornstars count:** once a video opens, the people its page credits show as chips on the post, can be followed, and For You learns them, even when the title doesn't name them.

## 6.11 — 2026-11-21

New in Following

- **A number on the Following tab** says how many new posts wait there since your last visit. It's counted in the background on Wi-Fi while the app is closed (with Ready when you are on), and goes away when you open Following.
- **Search a performer and see what she's in most:** under her card, chips such as "milf" or "anal" narrow the results to her in that, in one tap.
- Her card also counts the videos whose site credits her, not only the ones whose title names her.

## 6.10 — 2026-11-21

Credited performers

- **Performers the site credits now count:** on InPorn, HotMovs and the rest of the TXXX network, the models a video is credited with show as chips you can tap or follow, and For You learns them, even when the title doesn't name them.
- **Studios as creators:** those sites' videos now show the studio (Daughter Swap, AnalVids…) as the creator, and no longer the made-up uploader names the network posts under, which used to show up as "creators" to follow.

## 6.9 — 2026-11-21

Sharper copy

- **Sharper copy:** when a video plays below 720p and another site has the same upload in HD, the app offers it, and it carries on from where you were.
- **InPorn videos play** (its files want the site named as the page they're played from).

## 6.8 — 2026-11-21

Six more sites

- **Six more video sites:** HotMovs, InPorn, Fetish Shrine and Pornicom join the feeds and search (49 in all).
- **TheGay and Shemalez** are there too, switched off to start: turn them on in Settings → Sources → Tube sites and they join your feeds, search and Discover.
- Sites that only list tags in their player now bring those tags too, so For You learns from them.

## 6.7 — 2026-11-21

Every site, A to Z

- **Discover → Browse a site now ends with an "All 43 →" chip** that opens every site in one alphabetical list; tap any to open its own newest and top videos.

## 6.6.1 — 2026-11-21

DrTuber tags

- **DrTuber videos now bring their categories and tags**, so For You learns from them and hidden tags apply to them like on other sites.

## 6.6.0 — 2026-11-20

Follow a site

- **Follow a site**: a site's page (tap its name on a post, or Browse a site on Discover) has a Follow button. Its new videos then join Following, and it's listed under Library → Following as a site.

## 6.5.1 — 2026-11-20

Site pages: newest and top

- **Site pages mix the site's newest and its top rated**, a page of each in turn.
- README: performers, sites, HD, Discover rows and photo sets described.

## 6.5.0 — 2026-11-20

Browse a site

- **Browse a site** on Discover: the sites you watch most (a few big ones before you've watched anything), one tap each for that site's own newest videos.

## 6.4.0 — 2026-11-20

Site pages

- **Tap a site's name for its page**: on any tube video, the site's name at the top of the caption now opens that site's own newest videos ("TXXX", "Pornhub"…), best for you first, scrolling through its pages.

## 6.3.2 — 2026-11-20

Steer by quality and length

- **"only HD" and "full length"** are now among the one-tap suggestions when you steer For You (What are you in the mood for?).

## 6.3.1 — 2026-11-20

HD from Porntrex and ThisVid

- **HD and 4K badges for Porntrex and ThisVid**, so HD only and For You's HD learning cover them (6.3 didn't publish: the phone closed the app for memory during the offline-saving test; the test now records memory as it saves, to find the cause).

## 6.3.0 — 2026-11-20

HD from Porntrex and ThisVid

- **HD and 4K badges for Porntrex and ThisVid** too, so HD only and For You's HD learning cover them.

## 6.2.0 — 2026-11-20

For You learns if you like HD

- **For You learns whether you prefer HD**: where the site says a video is HD, that counts like any other trait, so if you stay with HD and skip the rest you get more of it. It shows under Your taste.
- **Ask For You for HD**: type "only HD" or "more HD videos" in the steer box.

## 6.1.0 — 2026-11-20

Hide a performer

- **Hide a performer**: the long-press menu's Hide a tag… now lists the performers a video names first. Pick one and every post that names her is hidden, from every site.

## 6.0.1 — 2026-11-20

Tidier titles

- **Tidier titles from the TXXX sites**: uploads titled all in lower case start with a capital.

## 6.0.0 — 2026-11-20

More with her

- **More with her, at a scene's end**: as a full scene finishes, above Up next, a "More with Lena Paul" button opens everything with the performer it named, from every site.
- 6.0: forty-three tube sites, photo sets, live cams, boards, comics and more, with performers followed across all of them.

## 5.99.0 — 2026-11-20

HD on more sites

- **HD badges and HD only now cover XVideos and AnySex too**, from the quality their listings show.

## 5.98.0 — 2026-11-20

HD only

- **HD only** in search Filters: just the videos their site lists as HD or 4K.

## 5.97.0 — 2026-11-20

HD badges; a startup crash fixed

- **HD and 4K badges** on video tiles, where the site's listing says so (TXXX's network, TNAFlix, EMPFlix, KatesTube and its sister sites, IcePorn and others): "HD · 12:31".
- **Fixed a rare crash at startup**: the app's colours could be first set up from a background thread just as the first screen drew, which crashed it (caught by the device test).
- Also ships 5.96's **New photo sets** row (5.96 didn't publish because of that crash).

## 5.96.0 — 2026-11-20

New photo sets on Discover

- **New photo sets** on Discover: the studios' latest photo sets, best for you first. Tap Play to swipe through them.

## 5.95.0 — 2026-11-20

DrTuber, Nuvid, IcePorn play directly

- **DrTuber, Nuvid and IcePorn now play in the app's own player** (5.94 fell back to their embedded players): the files are asked for the way the site's own player asks, from the video's page.

## 5.94.0 — 2026-11-20

DrTuber, Nuvid and IcePorn

- **Three more big tube sites: DrTuber, Nuvid and IcePorn**, with preview clips in the grids and high quality where they have it. 43 tube sites in all.

## 5.93.0 — 2026-11-20

Her photo sets too

- **New with people you watch** now also brings the performers' photo sets, not only their videos.
- The long-press menu says **In this set** on photo sets.

## 5.92.0 — 2026-11-20

Photo sets

- **New source: Photo sets.** The studios' own photo sets of their scenes (from BabeSource): newest, top rated and most viewed, each a gallery you swipe through, credited to the studio, with the performers recognised (follow her and her sets join Following too). Searchable, and switchable in Sources like every source.

## 5.91.0 — 2026-11-20

Find by person in your Library

- **People in your Library**: open Find in Saved, Liked, a collection or History and the performers its titles name most show as chips ("Lena Paul · 6"). Tap one to see just hers.

## 5.90.0 — 2026-11-20

Only what you haven't seen

- **Hide what I've watched** in search Filters: leave out everything you've watched before, so a big search only shows what's new to you.

## 5.89.0 — 2026-11-20

New with people you watch

- **New with people you watch** on Discover: the latest videos naming the performers you watch most (followed or not), from every site, that you haven't seen yet. Taking turns between them; tap Play for all.
- Also ships 5.88's **person card** on name searches (5.88's build didn't compile).

## 5.88.0 — 2026-11-20

Search a name, follow the person

- **Searching a person's name shows her card**: when you search a name and at least three results name her, a card above the results says how many do, with a Follow button and a tap through to her page with everything from every site.

## 5.87.0 — 2026-11-20

Performers wherever the title names them

- **Performers recognised anywhere in a title**: once the app knows a name is a person (you follow her, or titles have credited her before), it spots her in any title, not just the "Name – Title" form, for the chips on the post and the long-press menu.

## 5.86.0 — 2026-11-20

Top on the sites

- **Top on the sites** on Discover: what's at the top of the sites' own top-rated lists right now, from the sites you watch most plus a few others (a different few each day), best for you first and without what you've already watched. Tap Play for all of it.

## 5.85.0 — 2026-11-20

Your sites first

- **Sources → Tube sites puts the sites you watch first**, each with how many of its videos you've watched; the rest follow by name. With 40 sites, the ones you'd switch off or check are easy to find.

## 5.84.0 — 2026-11-20

Lighter warm-up

- **Pictures ahead are warmed at screen size**: the next posts' pictures are loaded ahead at the size they're shown, not as full originals. Same instant swipes, a fraction of the memory. (After 5.83, a search session on the test phone went from 880 MB to under 400 MB.)

## 5.83.0 — 2026-11-20

Lighter on memory with big pictures

- **Big pictures use far less memory**: very large originals (board posts, photo sets) are now decoded to fit the app's size cap exactly, instead of up to four times its pixels. On the test phone a search session had climbed past 800 MB; a few of those pictures warming at once were the likely cause, and the app could be closed by the phone for it.

## 5.82.0 — 2026-11-20

Performers as you type

- **Search suggests performers as you type**: names from the titles of what you've watched (most watched first) join the suggestions, so typing "len" offers Lena Paul.

## 5.81.0 — 2026-11-20

Performers on the post

- **Performers on the post**: in the feed, the performers a studio title names now show as chips above the tags. Tap one for everything with her, from every site (and follow her from there).

## 5.80.0 — 2026-11-20

Related videos on the TXXX sites

- **Related videos for TXXX, HClips, Upornia and the rest of that network**: their videos now come with the site's own "related" list, like the other tube sites already did. More like this, Up next and Watched together use it.

## 5.79.0 — 2026-11-20

Hide a word

- **Hide a word from the title**: the long-press menu's Hide a tag… now also offers the title's words when a post has few tags (most tube videos). Pick one and posts whose titles say it are hidden from then on.

## 5.78.0 — 2026-11-20

Hidden tags cover titles too

- **Hide a tag now catches titles too**: tube listings rarely carry tags, so a hidden tag slipped through on those sites. Now a hidden tag also hides posts whose title says it (whole words: hiding "scat" doesn't hide "scatter"), and tags read later from a video's page count as well.
- Nudez is out again: its videos only played in the site's own player and it often errored.

## 5.77.0 — 2026-11-20

Two more sites; memory check

- **BigTitsLust and Nudez** join (41 tube sites). AlotPorn plays directly on the test phone.
- 5.76 didn't publish: on the test phone the app was closed for using too much memory late in a long test session. The device test now records memory after each step, to find what grows it (fix to follow).

## 5.76.0 — 2026-11-20

AlotPorn: full-length scenes

- **AlotPorn** joins: mostly full-length scenes (30 minutes and more), with preview clips in the grids, genres as tags, and HD where the site has it. 38 tube sites.

## 5.75.0 — 2026-11-20

Three more tube sites

- **PornWhite, SleazyNeasy and VikiPorn** join (KatesTube's sister sites): uploaders, dates, preview clips in the grids, up to 1080p. 37 tube sites in all.

## 5.74.0 — 2026-11-20

For You learns performers

- **For You learns who you like watching**: a performer named in a studio title now counts like a tag for her, the same one boards use. Enjoy her in one upload and her other videos, on any site, rank higher; For You may also search her name for you.
- **Creators for you** on Discover now also suggests performers you keep watching (named in three or more videos you watched) that you don't follow yet.

## 5.73.0 — 2026-11-20

Who's in it

- **In this video**: the long-press menu now names the performers a studio upload's title credits ("Lena Paul & Abella Danger – …", "…, Anna Bell Peaks"), each with a one-tap Follow. Following then brings their videos from every site.

## 5.72.0 — 2026-11-20

Pick the sites in search

- **Tube sites filter in search**: with results from several tube sites, Filters lists them with how many each found ("Pornhub · 42", "TXXX · 38"…). Pick one or a few to see only theirs.

## 5.71.0 — 2026-11-20

Cleaner tags from the TXXX sites

- **Cleaner tags on TXXX, HClips, Upornia and the rest of that network**: uploaders there pile nationalities onto videos for traffic (Bangladeshi, Estonian, Greek, Swiss… on one video). When a video has three or more, they're dropped, so they don't steer what For You learns or searches for you.

## 5.70.0 — 2026-11-20

Find full scenes in search

- **Search filters for full scenes**: Length now has **5–20 min** and **Over 20 min** (full scenes and films, no clips or short cuts), and Order has **Newest first**.

## 5.69.0 — 2026-11-20

EMPFlix, and previews for TNAFlix

- **EMPFlix** joins (TNAFlix's sister site, same kind of catalogue): 34 tube sites.
- **TNAFlix and EMPFlix tiles come alive**: their preview clips now play in the grids, and the uploader is shown and followable.

## 5.68.0 — 2026-11-20

Seven more tube sites

- **Seven more tube sites, one network**: TXXX, HClips, Upornia, TubePornClassic (vintage and classics), VXXX, HDZog and ManySex. Millions of videos between them, with uploaders, categories, dates and preview clips in the grids; searchable like the rest. 33 tube sites in all, each switchable in Sources.

## 5.67.0 — 2026-11-20

Follow a performer, see her everywhere

- **Following finds people in anyone's uploads**: follow a performer and Following now brings her videos from every site, not only from the account you followed. Tube sites credit the uploader or studio, but name the performers in the title or tags; when a name you follow (two words or more, so one-word follows can't match half the site) is there, the video is hers too.
- **Creator pages** put those videos up top with the creator's own uploads.
- A followed tag of two words or more ("big tits", "anna bell peaks") also counts when it's in a video's title.

## 5.66.0 — 2026-11-20

The full scene, from a short cut

- **Longer version**: many sites keep only a 10–15 minute cut of a studio scene. Partway into one, the app quietly looks on the other sites and, if the full scene is there, offers it: "Longer version: 34 min on Pornhub · Watch". Also in the long-press menu as **Find a longer version**.
- Xozilla is out again: it sends the app to an ad site instead of its videos too often. Analdin and KatesTube stay (26 tube sites).

## 5.65.0 — 2026-11-20

Three more tube sites

- **Three more tube sites: Xozilla, Analdin and KatesTube.** Their videos join For You, search and tag pages, with live preview clips in the grids, the uploader on KatesTube and a scrub-preview strip on Analdin. 27 sites in all, each switchable in Sources.

## 5.64.0 — 2026-11-20

From your Saved, a while back

- **From your Saved, a while back** on Discover: a few things you saved and haven't been back to in two weeks or more, a different few each day.
- Also ships 5.63's **Best for you right now** order for Saved, Liked and collections (5.63's build didn't finish its device test).

## 5.63.0 — 2026-11-20

Saved, sorted for you

- **Best for you right now**: a new order for Saved, Liked and collections. It puts first what suits your taste at this hour, the way For You would, so a big Saved list surfaces what you're in the mood for.

## 5.62.0 — 2026-11-20

Later, from the queue

- **Coming up** has a clock button: send a queued post to Watch later instead of watching it now, without it counting as a skip.

## 5.61.0 — 2026-11-20

One word for one thing

- **More sites' words understood as the same thing**: handjob/hand job, titjob/titty fuck, cunnilingus/pussy licking, squirt/squirting, facial/facials, rimming/rimjob, DP/double penetration, cowgirl/riding, reverse cowgirl, missionary, fingering, masturbation, cum in mouth, gangbang, and more. A taste learned on one site now carries to the others, and searching an act finds videos that call it by another name.

## 5.60.0 — 2026-11-20

From clip to full video

- **Watch the full video** on any clip (long-press menu): opens the video it came from, starting where the clip starts.

## 5.59.0 — 2026-11-20

Watch later from search

- **Watch later from Search and Discover**: hold any result or tile to put it on Watch later, next to Save.

## 5.58.0 — 2026-11-20

Watch later, finished

- **Watch later on Discover**: a row of what you meant to come back to.
- Watch most of something on Watch later and it comes off the list by itself.

## 5.57.0 — 2026-11-20

Watch later

- **Watch later** (long-press menu): keep a video to come back to without downloading it. Saving downloads it to play offline; Watch later just keeps it in a list, under Saved → Watch later. It also counts as a quiet "yes" for For You.

## 5.56.0 — 2026-11-20

A reel of your moments

- **Clip them all + reel** on Discover's Your moments: after clipping each moment, the app also joins them into one reel, so all your favourite bits play back to back from a single video, offline.

## 5.55.0 — 2026-11-20

Your clips on Discover

- **Your reel works**: the CI phone test now cuts two clips from a live site and joins them into a reel every build (1.6 MB in about 3 seconds).
- **Your clips** on Discover: the clips and reels you made, one tap to play them.

## 5.54.0 — 2026-11-20

Make a reel

- **Make a reel** in Saved → Clips: joins your clips (up to 20, oldest first) into one video, kept in Clips. It's your own highlight reel, offline. Clips of different sizes are matched to 720p, and ones without sound get silence so the reel plays smoothly.

## 5.53.0 — 2026-11-20

Loop this scene

- **Loop this scene · 11:19–14:02** in the long-press menu: when a video's scenes or acts are known, one tap loops the scene that's on screen, start to cut, until you clear the loop.

## 5.52.0 — 2026-11-20

Clips your length

- **Save a clip** now asks how much: 15 s, 30 s, 1 min or 2 min, from just before where you are.

## 5.51.0 — 2026-11-20

Clip them all

- Includes 5.50's **All caught up** marker in Following (its phone test lost the emulator, so it never published).
- **Clip them all** on Discover's Your moments row: every moment you've marked becomes a 30-second clip kept on your phone (Saved → Clips), one after another, with a count as it goes. It's an offline reel of your favourite bits.

## 5.50.0 — 2026-11-20

All caught up

- **Following knows where you left off**: going through Following, when you reach the first post from before your last visit, a note says you're all caught up, so you know everything above it is new to you.

## 5.49.0 — 2026-11-19

Times in comments you can tap

- **Tap a time in a comment**: in a video's Comments, any time someone wrote ("12:31") shows as a ▶ chip. Tap it and the video goes straight there.

## 5.48.0 — 2026-11-19

Clip the best part

- **Clip the best part · 12:31** in the long-press menu: one tap saves 30 seconds from the best place the app knows (your moment, your favourite act, the site's most-rewatched stretch, or where commenters point), with no scrubbing.
- **Save a clip** now starts a few seconds before where you are, since you usually reach for it just after the good bit begins.

## 5.47.0 — 2026-11-19

Clips leave with you

- **Export clips and frames**: the long-press menu's **Export to Downloads** now works on the clips and frames you made, so you can take one outside the app.
- Unsaving a clip or frame deletes its file too, so they don't pile up on your phone.

## 5.46.0 — 2026-11-19

Clip it sideways

- **Clip 30 s** button in the sideways player, next to Save moment.
- The phone test in CI now cuts a real clip from a live site every build, so Save a clip keeps working.

## 5.45.0 — 2026-11-19

Save a clip

- **Save a clip** (long-press menu on a video): cuts the next 30 seconds from where you are into a small file on your phone, kept in **Saved → Clips** as a clip of its own. It plays offline and loops, and only that stretch is fetched, so a clip of a long scene is a few MB, not the whole video.

## 5.44.0 — 2026-11-19

Scrubbing that knows where to stop

- **The scrub bar snaps**: drag near a scene cut, a named act or one of your moments and the thumb settles on it with a light tick, so landing on the start of a scene takes no fiddling.
- **Your best acts on Discover**: the acts you sit through most join the "Based on what you like" chips.

## 5.43.0 — 2026-11-19

More of what's on screen

- **More <act>** in the long-press menu: when the site names what's happening at this moment (cowgirl, doggystyle…), one tap opens videos of exactly that. They start right at that act, too.

## 5.42.0 — 2026-11-19

Coming up

- **Coming up** (long-press menu): see the next dozen posts queued in your feed. Tap one to jump straight to it, or pass over the ones you don't fancy before they arrive. For You takes those as a skip.

## 5.41.0 — 2026-11-19

XVideos comments

- **XVideos comments**: the long-press menu's Comments now works on XVideos too, fetched quietly alongside the video. Times written in them ("12:31") feed the **Commenters point to…** best part and Highlights, as on Pornhub.

## 5.40.0 — 2026-11-19

Your call

- **Settings → Playback** has two new switches: **Up next card** and **Mark the bits I go back to** (auto-moments). Both are on by default; turn either off if you'd rather not have it.

## 5.39.0 — 2026-11-19

Commenters point the way

- **Commenters point to…**: times written in a video's comments ("12:31 omg") are people's own bookmarks. When the site keeps no heatmap, the time most commenters point to becomes the video's best part: the pill says "Commenters point to 12:31", and Highlights starts there.

## 5.38.0 — 2026-11-19

Your moments on Discover

- Includes 5.37's **live badge** (its device test hit an emulator hiccup, so it never published).
- **Your moments** on Discover: the videos you marked moments in (yourself, or by going back to the same bit twice), each showing where the moment is. Tap one and it plays from there.

## 5.37.0 — 2026-11-19

Live badge

- **Live rooms say they're live**: a small red-dot badge shows "LIVE · 1.2k watching · CamSoda" (or Cam4 / Flirt4Free) on every room in the feed.

## 5.36.0 — 2026-11-19

Next video, sideways

- **Next video** button in the sideways player's controls: move on to the next post without turning the phone back upright.

## 5.35.0 — 2026-11-19

Co-watching remembers

- **What the sites showed beside videos you enjoyed is now kept between launches**, encrypted with the app's own key. So the co-watching boost in For You and Discover's **Watched with your favourites** row don't start from nothing every time you open the app. Clearing history clears it too.

## 5.34.0 — 2026-11-19

A favourite act that remembers

- **Your favourite act learns from you directly**: the app now keeps a small tally of each act you sit through or jump over, so the "Jump to …, your favourite" pill gets sharper every time, even for acts For You has never seen as tags. Resetting your taste clears it.

## 5.33.0 — 2026-11-19

Watched with your favourites

- **Watched with your favourites** on Discover: videos that sit beside two or more of the ones you enjoyed lately on their sites, the ones those sites' viewers keep pairing with your kind of thing. Tap Play to watch them in a row.
- The Up next card stays out of the way in the sideways player.

## 5.32.0 — 2026-11-19

Following, live

- **Following chip in the Live tab**: shows only the rooms of people you follow who are on now.
- In Discover's **Live now** row, people you follow come first.

## 5.31.0 — 2026-11-19

Know when they go live

- **Live alerts inside the app**: while you're in For You on Wi-Fi, the app looks every ten minutes for people you follow who've just come on cam. When one has, you get a quiet banner, "<name> is live now · Watch", which opens their room. No system notifications, as always.

## 5.30.0 — 2026-11-19

The bit you keep going back to

- Includes 5.29's **Creators for you** row on Discover (that build didn't compile).
- **Auto-moments**: scrub back to the same bit of a video twice and the app marks it as a moment (amber dot, "Your moment" next time), with an Undo.

## 5.29.0 — 2026-11-19

Creators for you

- **Creators for you** on Discover: the people whose posts you keep staying for but don't follow yet, as a row of round pictures (their latest post you saw). Tap one for their page, where Follow is one tap.
- Lighter on memory while finding scenes (one preview sheet held at a time).

## 5.28.0 — 2026-11-19

Scenes respect mobile data

- On mobile data, scenes are only found when you ask for them (**Next scene**) or when Highlights needs them. On Wi-Fi they're still found in the background as you watch.
- **Next scene** now finds the scenes on the spot if they aren't known yet, instead of saying it doesn't know.

## 5.27.0 — 2026-11-19

Up next

- **Up next card**: in the last 8 seconds of a full scene, a card shows what's coming next (picture and title) with a countdown. Tap **Stay** and the video starts over, paused, instead of moving on.
- Playing Saved → Moments as highlights now starts each video at its moment, not at the best part.

## 5.26.0 — 2026-11-19

Skip-run shake-up, and a dedupe fix

- Includes 5.25's **skip-run shake-up** (that build didn't compile): skip six For You posts at a glance in a row and the next batch steers away from them and explores further.
- **Fix**: the same-video check (one copy of each reupload) is now kept per feed. Before, a video you'd scrolled past in For You could be missing from a tag or creator page.

## 5.25.0 — 2026-11-19

For You notices when nothing's landing

- **Skip-run shake-up**: skip six For You posts at a glance in a row and the feed takes the hint. The queued posts make way, and the next batch steers away from what you just skipped and explores further than usual.

## 5.24.0 — 2026-11-19

Scrub previews and scenes on more sites

- Includes 5.23's **ZB Porn** (that build failed a test).
- **Scrub previews, Next scene and the scene strip** now work on Porntrex, 3Movs and ZB Porn too, from their players' timeline pictures.

## 5.23.0 — 2026-11-19

ZB Porn

- **ZB Porn** joins the tube sites (24 now): preview clips on every tile, the full-bitrate MP4 on play, and tags read as you watch.

## 5.22.0 — 2026-11-19

Highlights that follow scenes

- **Highlights now work in scenes**: when a long video's scenes are known, Highlights opens it at the start of a scene, plays that scene through (30–90 seconds) and moves on. Scenes for the next video are found while the current one plays.

## 5.21.0 — 2026-11-19

Flirt4Free in Live

- **Flirt4Free joins the Live tab**: its open rooms (about 200 at a time) are woven in with CamSoda and Cam4. They have categories as tags, so the Live tab learns your taste there too, and play in HD where the performer streams it.

## 5.20.0 — 2026-11-19

Two new sites: 3Movs and AnySex

- **3Movs** and **AnySex** join the tube sites (23 now). Both play their own MP4s directly (AnySex up to 720p), show preview clips in grids, and read their tags when you play a video. AnySex tiles carry the channel or model, so you can follow them. Both can be switched off in Sources like the others.

## 5.19.0 — 2026-11-19

Scenes as pictures

- **Scene strip**: once a long video's scenes are known, the long-press menu shows them as a row of pictures with start times; tap one to go there. The sideways player shows the same strip, with the scene you're in outlined.

## 5.18.0 — 2026-11-19

Next scene

- **Next scene**: in long videos the app now finds where the video cuts to a new scene, by comparing the site's preview frames (Pornhub family and XVideos), or uses the acts the site names. Jump straight to the next one from the long-press menu, or with the **Next scene** button in the sideways player.
- Scene cuts show as thin marks on the scrub bar while you drag.

## 5.17.0 — 2026-11-19

A real player when you turn sideways

- **Landscape player controls**: sideways, tap the video to bring up proper controls. You get play/pause, 10-second skips, the title, the time, the video's acts as chips (the current one lit), a speed button and **Save moment**. They fade after a few seconds of playing.
- **Saving a moment teaches For You** as strongly as saving the video.

## 5.16.0 — 2026-11-19

One copy of each video, real faces in Following

- **No more reuploads**: the same video posted to several sites (same length, nearly the same title) now shows once per feed instead of two or three times.
- **Following row shows real pictures**: each followed creator's avatar is their newest post, ringed in the brand colour when they have posts in your feed (and red when live). People with something new come first.

## 5.15.0 — 2026-11-18

Save this moment

- **Save this moment** (long-press menu on a video): marks where you are. The moment shows as an amber dot on the scrub bar, and the video offers "Your moment · 12:31" next time.
- **Saved → Moments** collects those videos (kept offline like any save) and plays each from its first moment.

## 5.14.0 — 2026-11-18

Co-watched videos rank higher

- **Co-watching**: when the same video sits beside several videos you enjoyed on their sites, the sites' own viewers keep pairing it with your kind of thing. For You now ranks it higher, more so the more of your favourites it's beside.

## 5.13.0 — 2026-11-18

Searches land on the moment

- **Search lands on the moment**: search or open a tag for an act (cowgirl, blowjob, doggystyle…) and videos that mark that act start right at it, with a "From the start" undo.
- **Highlights reel from your library**: the flame button on Saved, Liked, History and collections plays their long videos as highlights.
- **Highlights pill** at the top of the feed while the mode is on; tap it to turn it off.
- **The Wall uses preview clips** where sites offer them: much lighter than several full videos at once.

## 5.12.0 — 2026-11-18

XVideos scrubbing and previews

- Includes everything in 5.11 (Highlights mode, favourite act, per-act learning). That build didn't compile, so this is the first one to get it.
- **Scrub previews on XVideos**: dragging the scrub bar now shows the frame under your finger, from XVideos' 100-frame sheet.
- **XVideos tiles play preview clips**: grids and Discover rows use the site's 200 KB preview instead of opening the full video.

## 5.11.0 — 2026-11-18

Highlights, and your favourite act

- **Highlights mode** (long-press menu on any video): long videos open at their best stretch, play 45 seconds with a countdown pill, then move on. Seek, tap a chapter, or tap "Keep watching" and that video plays on as normal.
- **Your favourite act**: when a site names a video's acts (Pornhub/RedTube chapters), the app now knows which one suits your taste best. The pill says "Jump to missionary, your favourite · 11:19" and that chip glows in the chapter row. Highlights starts there too.
- **The algorithm learns per act**: sitting through an act counts toward that act; jumping over one counts against it, separately from the verdict on the whole video. Much finer taste signal from long videos.

## 5.10.0 — 2026-11-18

Comments and instant previews

- **Comments under Pornhub videos**: the long-press menu now shows "Comments (N)" read straight from the video page you already loaded, no extra request.
- **Instant tile previews**: PerfectGirls, OK.XXX, PornGo and Porndig cards now play the site's own few-second preview clip in grids instead of opening the full video, a fraction of the data and much faster to start.
- Videos found as "related" no longer get a stray "related" tag that skewed your taste profile.

## 5.9.0 — 2026-11-18

For You learns what you actually watched

- Better: When you open a Pornhub or XVideos video (and the new sites), the tags its own page gives (categories, positions, performers) are what For You learns from watching it, not just its title. Chapters (positions) count too.

## 5.8.0 — 2026-11-18

Your weekly mix, live follows

- New: Your weekly mix. Once a week on Wi-Fi, For You picks 30 posts it thinks you'll love and haven't seen, into a Library collection of that name (replacing last week's), to watch whenever. They aren't added to Saved or downloaded.
- New: Because you liked …: Discover shows what the site itself puts beside videos you enjoyed lately (its own viewers' "watched together"); For You takes those in right after you enjoy one, and More like this starts from them.
- New: Following shows who you follow that's live on cam right now: first in the row, ringed in red, marked LIVE. One tap into their room. (Follow someone from their live room to get this.)
- New: Start at the best part (Settings → Playback). Long Pornhub videos start at their most-watched stretch the first time you open them.

## 5.7.0 — 2026-11-18

See where you're going, skip to the best part

- New: Scrub previews. Drag along a video's progress bar and a frame from that moment shows above your finger (Pornhub, RedTube, YouPorn and Tube8, which publish preview frames).
- New: Skip to the best part. On long Pornhub videos, a pill offers to jump to the stretch people watch and rewatch most (from the site's own counts, leaving out the opening everyone starts at). While you scrub, those counts show as a soft wave above the bar.
- New: Chapters. Where the site marks the positions (RedTube, Pornhub), long videos show a row of them with their times for the first seconds (tap one to jump), and the bar marks where each starts while you scrub; the time label names the one you're on.

## 5.6.0 — 2026-11-18

Live: choose who

- New: Tap Live while you're on it to choose who's on cam: Everyone, Women, Couples, Men or Trans.
- README: the Live tab and the 21 tube sites.

## 5.5.0 — 2026-11-18

Live, and three new sites

- New: Live. A new tab beside For You: people on cam right now (CamSoda's and Cam4's public rooms, up to 1080p), full screen and swipeable like everything else, the ones you'd most enjoy first (by everything For You knows about you), with how many are watching. Live rooms also turn up in search, and Discover opens with a Live now row. Turn it off in Sources (Live cams).
- New sites: HQPorner (HD and 4K studio scenes), Porndig (studio scenes, many in 4K), PerfectGirls, OK.XXX, PornGo and XFreeHD. Each read with its tags and performers, so For You knows what they are. Their parsers were written against the pages the sites serve today.
- Better: the feed's tabs now fit four, and Live has a beating red dot.
- Smoother: on Wi-Fi the next three videos get more of their opening seconds loaded ahead (two on mobile data).

## 5.4.0 — 2026-11-18

Search by voice, results for you

- New: Search by voice: the mic in the search field (your phone's own speech recogniser).
- New: Sort search results For you: what you'd most enjoy first, by everything For You knows about you.
- Better: Tag pages put the posts you'd most enjoy first (newer ones a little ahead), instead of newest only.
- Better: This or that ends by saying what it learned: "More #… Less #…".

## 5.3.0 — 2026-11-18

Your tastes, one tap away

- New: Tap For You while you're on it: your tastes appear as chips under the tabs (All, then each taste). Tap one to play just that taste for a while, or All to go back.
- Better: Discover's rows are now one per taste For You knows (so two rows are never the same taste twice), and each row is ordered for you: what you like, near your tastes, nothing like what you've turned down.
- Better: For You gives more room to the sources whose posts land for you, and less to the ones that keep missing, so fetching and slots go where your taste is.
- New: When you paste someone's taste code you see how well you match ("You match 64%"), what you both like and what theirs would add.

## 5.2.0 — 2026-11-18

Fixes: notes that wouldn't go away, the feed tab marker

- Fixed: notes along the bottom ("Loved: saved…", "For You: …", Undo and the like) stayed on screen until you tapped them. They now go by themselves after a few seconds, go as soon as you swipe on to another post, and a tap on the note puts it away.
- Fixed: the update banner came back every time the app opened. Later now means a day without asking, and it steps aside by itself after a few seconds.
- Fixed: the white marker under Following / For You / Latest sat in the wrong place; it now sits under the feed you're on and slides to the next.
- New: Your taste over time (Settings → Interests): a bar a day showing how For You shared its slots between your interests.
- New: For newcomers, a one-time nudge after the first posts to play This or that.

## 5.1.0 — 2026-11-18

Looking for your second taste

- Better: While For You knows only one of your tastes, it looks around a good deal more (on the parts of the map you haven't seen), for a while, because most people have more than one. Once it finds a second, or after a few dozen looks with nothing new, it's back to normal. In the simulated world, for people with two or three tastes, how much they enjoyed the feed after the first half-hour rose 2-8%.
- New: Tap the glow at the centre of a colour on your taste map to play that taste as a mix.

## 5.0.0 — 2026-11-18

Five

- Better: For You learns your own weighting of what makes a post good (tags, creator, votes, freshness, fit, mood, looks) faster and more fairly: each part is judged against its own average, and each learns at the same pace. For someone who mostly stays for top-voted posts, the simulated feed got 5-7% more enjoyable; overall +1.5%.
- Since 4.88: a new For You brain (a taste map, several interests, mood, time of day, your eye), the taste map, steering in your own words, This or that, mixes, blending, similar creators, plays from elsewhere, ready when you are. See the notes for 4.89-4.99.

## 4.99.0 — 2026-11-18

For You says when it finds a new taste

- New: When For You becomes sure of a new taste (you keep enjoying what's near it), it says so once: "For You noticed a new taste: #… · #…", with Not really to turn it down.
- Better: Ready when you are also loads the opening seconds of the first few videos, where their links don't expire.
- Faster, lighter: what For You has learned is written half the size, at most once a minute while you watch and when you leave the app (it was every 15 seconds).

## 4.98.0 — 2026-11-18

Mixes

- New: Play any of your interests as a mix (Settings → Interests → ▶): For You leans toward that one taste for a while.
- New: Any collection, Saved or Liked can become a mix: ✦ above the grid steers For You toward what those posts have in common.
- Better: More like this finds posts about the same thing even when they're tagged differently (by meaning, on your map) and ones that look alike.
- Changed: starting a mix or a blend from anywhere switches the feed to For You.

## 4.97.0 — 2026-11-18

A better first five minutes

- Better: On a fresh start (or after starting your taste over), For You's first posts each come from a different part of the map, so your first reactions cover as many kinds of thing as possible. In the simulated world, first batches land about 10% more often and someone with two tastes finds both sooner.
- Faster: choosing what to search for each load does a fraction of the work.
- README: how the taste engine works.

## 4.96.0 — 2026-11-18

This or that, and words that mean the same

- New: This or that (hold the For You tab). Two upcoming posts, as different as can be: tap the one you'd rather watch, or Neither. Ten quick picks teach For You more than ten minutes of scrolling, and the feed starts over with them.
- New: Also try, under search results: tags that mean nearly the same as what you searched, on your own map (redhead → ginger, freckles…), leaning toward what you like.
- Better: Tag pages suggest related tags by meaning first (from your map), then by what turns up alongside them.

## 4.95.0 — 2026-11-18

Similar creators, plays from elsewhere, how well For You knows you

- New: Similar creators on every creator's page. Who else makes the same kind of thing, judged by where their posts sit on your taste map and leaning toward what you like. Tap one to open them. Creators you've blocked never show.
- New: Plays from elsewhere. When a tube video won't load or play (taken down, geo-blocked, a dead link), For You looks for the same upload on the other sites (same title, same length to the second) and plays that copy instead of skipping it.
- Better: A post that says little about itself (a Reddit post's one tag) is read partly by who posted it, when they stick to one kind of thing.
- New: How well For You knows you (Settings → Interests). The share of its picks that landed this week, the change from the week before, and a bar for each day.

## 4.94.0 — 2026-11-18

Your eye

- New: For You learns what you like the look of. Each thumbnail is read on the phone (no AI model, nothing sent anywhere): its colours and brightness, how much skin, how detailed, photo or drawn. Over time a small model learns which looks you stay for, and For You weighs it as much as it proves worth for you. It matters most where tags say little, as on Reddit, where a post's only tag is its subreddit.
- New: Your eye (Settings → Interests), once it has seen enough: "You stay longer for lots of skin, bright pictures, photos; and pass quicker on drawn art…" And "Why you're seeing this" can say "Looks like what you stay for".

## 4.93.0 — 2026-11-18

For You knows what time it is

- New: For You learns when in the day each of your tastes lands. A taste you only want late at night gets the late-night slots and steps aside in the afternoon, and the other way round, instead of one average for all hours. In a simulated world, for someone whose taste changes between day and night, the feed's hit rate rose from 56% to 82%. Your interests shows "Mostly late at night" (or in the mornings, evenings…) where a taste clearly has a time, and "Why you're seeing this" says so when it's that time.
- Better: Settling in for the night no longer drags down a daytime taste (and the other way round): how a taste has been going lately is judged per time of day.

## 4.92.0 — 2026-11-18

Ready when you are, and taste blending

- New: Ready when you are (Settings → Playback, on by default). Every few hours on Wi-Fi, while the app is closed, For You fetches and ranks your next posts and loads their pictures, so the app opens straight onto them instead of a spinner. Nothing is shown, learned or marked seen.
- New: Share your taste (Settings → Interests → Share & blend). A short code holding only the tags you like most; send it to someone.
- New: Blend with someone's taste. Paste their code and For You mixes their favourites in with yours for the next few hours (the chip on For You shows it; × stops it).
- Changed: changing what For You is steered by, from anywhere, starts For You over with it.

## 4.91.0 — 2026-11-18

Tell For You what you want

- New: Tell For You what you're in the mood for, in your own words. Hold the For You tab → Tell it what you want: "more redheads, less cosplay", "only amateur", "no feet", "just videos", "short clips and pov". It understands more of, less of, no and only, matches your words to the tags it knows (redheads → redhead, big boobs → big tits), reaches posts that mean the same thing even when they're tagged differently, and searches every site for what you asked for straight away. A chip under the tabs shows what it's following; tap it to change, × to go back to normal. It lapses by itself after a few hours.

## 4.90.0 — 2026-11-18

Your taste map, and exploring that finds more of you

- New: Your taste map (Settings → Interests). Your tags as a night sky: tags that keep company sit together, bigger for what you like more, each interest a glowing colour sized by its share of For You. Tap a star to open that tag.
- New: "Why you're seeing this" now says which of your tastes a post was picked for (and its share of For You), when it's like what you've just been watching, or when For You was trying something new.
- Better: Exploring tries each part of the map you haven't been shown lately, in turn, instead of drawing at random. A second or third taste turns up sooner, and the feed's share of each taste follows how much you like it. In the simulated world: +2-4% overall, shares 40/32/28 for someone who likes three things 100/85/70.
- Better: Interests are named by their most telling tags, not the ones on everything.

## 4.89.0 — 2026-11-18

A For You that learns you

- New: For You has a new brain. It learns a map of what tags mean from what it sees, keeps several separate interests instead of one average, gives each a share of the feed by how much you enjoy it, follows the mood you're in right now, and steers away from what you skip or reject. In a simulated world, first batches land 45-65% more often and a change of taste is followed about 30% sooner.
- New: Your interests (Settings → Interests). The groups For You has found in your taste, named by their tags, with each one's share. Less of this, or Forget.
- New: For You learns which things matter to you (tags, creators, quality, freshness), and weighs them your way.
- Better: For You searches the sites for each of your tastes by the tag at its heart on the map, even one you found two posts ago, so a new taste fills the feed sooner. Tastes you've gone off lose their place within a few posts. Exploring on the map needs fewer wasted slots.
- New: Peek in grids. Hold a tile to see it big; let go to close.
- New: Library sort order: newest, oldest, A to Z, most watched.
- New: Hide from recents (Settings → Privacy) blanks the app in the app switcher.
- New: Leave to (Settings → Privacy). A panic can land on the browser, calculator or messages instead of the home screen.

## 4.88.0 — 2026-11-18

Love it, best quality, wrong-PIN alerts

- New: Hold the heart to love a post. It's liked, saved to Favourites, and For You shows you much more like it, with a fountain of hearts.
- New: Best quality (Settings → Playback). Up to 4K where the site has it.
- New: Wrong PINs while you were away. After you unlock, a note says how many were typed and when.
- Changed: Private mode now means always incognito. It also stops seen marks and resume points. For a while only, use Go incognito in the hold menu.

## 4.87.0 — 2026-11-18

Reddit comments, quick filters, two-finger mute

- New: Comments on Reddit posts, in the hold menu. The top comments, read-only.
- New: Hold the For You tab to choose what the feeds show (everything, videos only, pictures & GIFs, comics only) as well as its mood.
- New: Tap with two fingers anywhere in a feed to turn the sound on or off.

## 4.86.0 — 2026-11-18

Chameleon colour, edge slides, break reminder

- New: Chameleon colour (Settings → Look). The app takes its colour from the post you're on, changing as you scroll.
- New: Full screen, as in video players. Slide up or down along the left edge for brightness, along the right edge for volume.
- New: Headphone and remote buttons. Next and previous track go to the next or previous post.
- New: Break reminder (Settings → Playback, off). A quiet nudge after a long stretch of watching, with a 15-minute sleep timer one tap away.

## 4.85.0 — 2026-11-18

Smart folders, secret collections, search combos

- New: Smart folders in Saved. Your most-saved tags appear as chips next to your collections, so Saved sorts itself.
- New: Secret collections. Name a collection starting with a dot (like .mine) and it's hidden, along with its posts, from Saved and the collection list. Type its full name in Library's Find to open it.
- New: Search combos. Use + to need every part and -word to leave something out, as in “pov + redhead -toys”.
- New: Carry on. When you open the app after leaving a long video partway, it offers to pick up where you stopped.
- New: Pick several in Library. Hold a post, choose Pick several…, tap more, then remove them all at once.
- New: Dim the screen, in the hold menu. Darker than your phone's lowest brightness, for watching in the dark.

## 4.84.0 — 2026-11-18

For the road, zoom into videos, For You moods

- New: Take 20 for the road, in the hold menu. This post and the next ones are saved to Saved → For the road and downloaded so you can watch them offline. Videos wait for Wi-Fi.
- New: Pinch to zoom into videos, up to 4×. While zoomed, move around with one finger.
- New: For You's mood. Hold the For You tab to pick Familiar (more of what you like), Balanced, or Adventurous (lots you haven't seen).
- New: Save this frame, in the hold menu. Keeps the exact moment as a picture in Saved → Frames.
- New: Surprise me on Search opens a random topic you haven't explored yet.

## 4.83.0 — 2026-11-18

Calculator lock, emergency PIN, weekly backups

- New: Calculator lock screen (Settings → Privacy, with the lock on). The lock screen is a working calculator. Type your PIN and press = to get in, or hold = for your fingerprint.
- New: Emergency PIN. A second PIN that erases everything and closes the app instead of opening it, in case you're ever made to unlock it.
- New: Back up every week. An encrypted backup goes to a folder you pick (a cloud drive's folder works too). The last 4 are kept.
- New: Pinch in on the feed to zoom out to the Wall. On a tag or creator page, it goes to the grid.
- New: Volume keys turn pages (Settings → Playback, off). Volume down goes to the next post, up to the one before.
- New: Sound only with headphones (off). With just the speaker, the feed stays silent.
- New: Battery saver (on). At 15% or less, videos drop to 480p and grids stay still until you charge.

## 4.82.0 — 2026-11-17

Share to Feed, incognito, sleep timer, smart volume

- New: Share to Feed. Share a link from your browser or any app (a RedGIFs clip, a tube site's video page, a video or picture file, any page) and it plays here, ready to save. It shows under your disguise's name and icon.
- New: Incognito, from the hold menu or Settings → Privacy. Until you turn it off or close the app, nothing you watch is remembered: no History, no seen marks, no resume points, and the algorithm learns nothing. Saves and follows still work.
- New: Flip or shake to hide (Settings → Privacy, off by default). Turn the phone face down or shake it and the app leaves at once, locked.
- New: Sleep timer in the hold menu (15 min to 1 h 30 min). A countdown pill, then a dim 'Time's up' screen.
- New: Loop a part. From the hold menu, mark where it starts, tap when it reaches the end you want, and it plays that bit over and over.
- New: Smart volume (on). Evens out loudness so quiet clips come up and loud ones don't blast.
- New: Feel the sound, in the hold menu. The phone vibrates with the audio, stronger as it gets louder, with sound on or off.
- New: Skip intros (Settings → Playback, off). Videos of 5 minutes or more start 25 s in the first time.
- New: A 'Lock' tile for Quick Settings. Add it to the notification shade to lock the app from anywhere.
- New: Updates also check in the background twice a day on Wi-Fi. When Android allows, they install while the app is closed.
- New: 'Why you're seeing this' in the hold menu now lists what you follow first. Tap a reason to go to its page.
- New: Data used, this session and this month, in Settings → Playback.

## 4.81.0 — 2026-11-17

Updates from GitHub, profiles, colours

- New: Updates straight from GitHub. Every version that passes the tests is published on the project's GitHub releases page. The app checks there every few hours and downloads new versions on Wi-Fi. It checks each download is signed like the app before installing it. Android asks you to confirm the first update; after that, on Android 12 and up, updates can install by themselves once you've left the app. See Settings → Updates.
- New: Creator and tag pages open as a page, with a big avatar (or # tile), counts, Follow, Play all, Shuffle, related tags and a live grid of everything there.
- New: Spotlight at the top of Search. One big card per thing you like, playing silently and moving on by itself.
- New: Long videos: double-tap the left or right edge to skip 10 s, upright too. Keep tapping to skip further.
- New: Settings → Look: pick the app's colour (Rose, Violet, Ocean, Emerald, Amber, Crimson).

## 4.80.0 — 2026-11-16

Live grids, Your week

- New: Live grids. In Search results, Library and tag grids, the video nearest the middle of the screen plays silently in its tile, and every few seconds the next one takes over. Turn it off in Settings → Playback. Off Wi-Fi it waits, unless you've allowed autoplay on mobile data.
- New: Your week. A card at the top of History shows how long you watched in the last seven days and how many posts, a bar for each day, who you watched most and your top tags. Tap one to go there.

## 4.79.0 — 2026-11-16

Picture-in-picture, swipe right to save

- New: Picture-in-picture (Settings → Playback, off by default). Leave the app while a video plays and it keeps going in a small window.
- New: Swipe right on a post to save it. A 'Save' hint grows at the edge as you pull, and a big bookmark pops when it lands. Swipe left still opens the creator's page.

## 4.78.0 — 2026-11-16

Your mixes, Clean screen

- New: Your mixes on Search. Playlists that weave two of your interests together, shown as big cards with three covers fanned out. Tap one to play the whole mix.
- New: Clean screen. In the hold menu, it hides everything over the post: caption, buttons, top bar and tab bar. Touch the screen and a 'Show everything' button appears for a moment.
- Copy link moved from the round buttons into the menu list to make room.

## 4.77.0 — 2026-11-16

More like this, Wall, no XNXX

- New: More like this. Hold any post and pick More like this at the top of the menu for an endless feed built around that post. Its creator and strongest tags are searched on every source, and results are ranked by how much they share with the post.
- New: Wall. Tap the grid button at the top left of the feed for four clips playing at once, muted, a screen at a time. Swipe up for the next four, or tap one to watch it full screen from there.
- XNXX is gone: it's no longer listed, searched or shown. Posts you'd already saved from it still play.
- If you pick a speed other than 1×, a small badge on videos reminds you, and the hold-for-speed badge shows the real speed.

## 4.76.0 — 2026-11-16

Playback speed

- New: a Speed button in the hold menu on videos. Tap it to step through 1×, 1.25×, 1.5×, 2× and 0.75×; the speed you pick stays for every video until the app restarts.
- Holding the right side of a video still speeds it up, now to double whatever speed you've picked (up to 3×).
- The menu's round buttons now share the row evenly, so they fit on smaller phones.

## 4.75.0 — 2026-11-16

Hold a search result

- In search results, press and hold a tile to save it straight from the grid, open it on its site, or copy its link. Saving here teaches For You just like saving in the feed.

## 4.74.0 — 2026-11-16

Hold a Library tile

- In the Library, press and hold any tile to take it off that list (Saved, Liked, History or a collection), open it on its site, or copy its link.

## 4.73.0 — 2026-11-16

Where you are, when paused

- Pause a video that's a minute or longer and a pill under the play button shows where you are in it (12:30 / 35:45).

## 4.72.0 — 2026-11-16

Tap to turn comic pages

- Comics: tap the left or right edge of a page to turn it, as in a reader app. Swiping still works, and the middle still pauses (tap) and likes (double-tap).

## 4.71.0 — 2026-11-16

Smarter suggestions

- Search suggestions now show what each one is (a past search, something you follow, or a topic) and bold the part you've typed.

## 4.70.0 — 2026-11-16

Following, at a glance

- The Following feed shows the creators you follow as a row of round avatars under the tabs. Tap one for everything by them.
- The adults-only screen eases in when the app first opens.

## 4.69.0 — 2026-11-16

Lock screen feel

- A wrong PIN shakes the dots and gives a buzz, and a PIN that doesn't match when you set one does too.
- The PIN dots swell a little as they fill, and each key gives a light tick.

## 4.68.0 — 2026-11-16

Follow feedback, update notes

- Tapping Follow gives a quick pop and shows a tick as it turns to Following.
- From your next update on, the feed will say 'Updated to …' once after the app updates, with What's new a tap away.

## 4.67.0 — 2026-11-16

Creator avatars on posts

- On each post, the creator's name now has a round, coloured initial beside it. It's the same colour as in Library → Following, so a creator is easy to recognise, and tapping it opens their page.

## 4.66.0 — 2026-11-16

Watched marks in search

- Search results you've already watched are dimmed and marked with a small eye, so the new ones stand out.

## 4.65.0 — 2026-11-16

Your tags, lit

- Each post's tags that For You knows you like are now lit pink and listed first, so you can see at a glance why a post showed up.

## 4.64.0 — 2026-11-16

Collection covers

- In Library → Saved, each collection chip shows the latest post you put in it as a little round cover. Collections with no posts yet keep the folder icon.

## 4.63.1 — 2026-11-16

Smoother feed

- The soft backdrop behind posts that don't fill the screen is now blurred once, on a tiny copy, instead of live on every frame. Scrolling and playback are smoother again, and it looks the same.
- The 'loading more' pill and the source checks use the new brand spinner.

## 4.63.0 — 2026-11-16

Steadier memory, polish

- Fix: opening creator and tag pages from other pages (for example by swiping left again and again) no longer piles up pages without end. Each one kept a feed in memory, and in a long session that could make the app run out of memory and close. Past four deep, the new page now takes the place of the current one.
- While you drag the scrub bar, its fill turns the brand gradient.
- Browse-card colours are chosen to sit well beside the app's pink and orange.
- The Blocked sites screen title fits on one line, and its proxy choices no longer wrap.
- Shorter wording on Your taste and Hidden & blocked.

## 4.62.0 — 2026-11-16

Browse cards, brand spinner

- Search's Popular topics are now colour cards, two to a row, each in its own colour, which is the same every time.
- A new loading spinner in the app's pink-to-orange gradient everywhere something is on its way: a video starting, the feed filling, a search.
- Save now gives the same little pop as Like when you tap it.

## 4.61.0 — 2026-11-16

New typeface

- The app now uses Plus Jakarta Sans, a rounder, more characterful typeface. It's bundled with the app, so it looks the same on every phone, and it loads in the background so the app doesn't start any slower.
- The underline under Following / For You / Latest slides to the feed you pick, and Library's tabs do the same.

## 4.60.0 — 2026-11-16

Search button, roomier Search, follow avatars

- The feed has a search button at the top right, on phones wide enough to fit it beside the feed tabs.
- Search's big title steps aside once you start searching, so results get more room.
- Library → Following shows each creator or tag with a round, coloured initial (or #) and a cleaner Unfollow button.
- The gesture tips now include swipe left for everything by a post's creator.

## 4.59.0 — 2026-11-16

Quicker post menu

- The hold menu now opens with a row of round buttons: Collection, Hands-free, Copy link and Open on site. The 'less of this' options (Not interested, hide a tag, block, hide a site, report) follow as a list.
- Long captions fold to two lines; tap them to read the rest.
- Empty screens (an empty Following feed, an empty library list, no connection) show their icon in a soft brand-coloured halo.

## 4.58.0 — 2026-11-16

Design pass

- Videos and pictures that don't fill the screen sit on a soft, blurred copy of themselves instead of black bars.
- Grid tiles are calmer: the source and length share one quiet line along the bottom, with rounder corners. Search's topic rows match.
- Buttons give a little when pressed (Like, Save and the rest of the rail, plus the main pink buttons).
- The lock keypad sizes itself to your screen, so nothing crowds the top on smaller phones.
- Your taste names how strong each interest is: Strong, Steady, Light or Less.
- A softer fade behind the topic picker's Start button.

## 4.57.0 — 2026-11-16

Tab bar, finished

- Over the feed, the tab bar now goes fully out of sight after a while of just watching. Touch the screen and it's back; a tap on the hidden bar only brings it back, it never switches tabs by surprise.
- One accent mark slides to the tab you pick.
- Tap Search again to go straight into the search box. Tap Library again to leave a collection and see everything saved.
- On tablets and wide screens, the tabs stay together in the middle.

## 4.56.0 — 2026-11-16

Tab bar steps back

- The tab bar tucks away as you scroll down Search, Library or Settings, and comes back when you scroll up. It also steps aside while the keyboard is open.
- Over the feed, only the current tab shows its name, the fade is lighter, and in hands-free mode the bar settles back sooner.
- Settings: the jump chips light up the section you're in. Sources rows now say when a site is blocked where you are; for tube sites they name which ones, since the rest still work.

## 4.55.0 — 2026-11-16

Calmer tab bar, tidier Settings

- Tab bar: over the feed it fades back after a few seconds of just watching and returns the moment you touch the screen. Tabs give a light haptic tick, and tapping Feed again jumps back to the top, or loads fresh posts if you're already there.
- Settings has chips under the title that jump to each section, and a card at the top with your Saved, Liked and Following counts that opens the Library.
- Settings is regrouped into Privacy & security and Network (Encrypted DNS, Blocked where you are), with shorter descriptions. Erase everything now sits on its own at the bottom.

## 4.54.0 — 2026-11-16

AI filter, blocked-site fix, slimmer tab bar

- New: Hide AI-generated art, on by default (Settings → Feed shows). It catches Stable Diffusion, NovelAI, Midjourney and similar posts by their tags and titles, and skips AI-only boards and communities. This covers search and tag pages too.
- New: Settings → Privacy → Blocked where you are. The app now notices when a site shuts out your state or country, as RedGIFs and the Pornhub family do in states with age-verification laws, names the blocked sites, and can route just those sites through a proxy. You can use Orbot (Tor, free) or your own HTTP or SOCKS5 proxy, and everything else stays direct. The feed tells you once when a site turns out to be blocked.
- The tab bar is slimmer, with no pill and no solid slab. On the feed, videos run to the bottom edge under a soft fade, with captions and buttons kept above the bar. Turn a video sideways and the bar steps out of the way.

## 4.53.0 — 2026-11-16

PornHat

- New source: PornHat, a 16th tube site. It has new uploads, top rated and search, with each video's model or studio as its creator, its length and when it went up. Videos play in up to 720p, and it can be turned off in Sources → Tube sites.
- Checked a dozen other tube sites; the ones that block apps, are region-locked, or draw their pages by script are listed in SOURCES.md.

## 4.52.0 — 2026-11-16

Grid view for tags and creators

- New: tag and creator pages have a grid button at the top. You see everything loaded as tiles, and more loads as you scroll; tap one to watch from there. Back returns to the feed where you were.

## 4.51.0 — 2026-11-16

Backups keep your library

- Settings → Backup now carries saved and liked posts and your collections, along with settings, hidden things and follows, in one password-encrypted file. Moving to a new phone keeps your library; saved videos download again after the import.
- Importing adds to what's already here and never removes anything.

## 4.50.0 — 2026-11-16

Adults-only gate

- New: an 18+ confirmation the first time the app opens (you'll see it once after this update too). Leave closes the app; nothing plays behind it, and it never comes back once you've confirmed.

## 4.49.0 — 2026-11-16

Swipe left for the creator

- New: swipe left on a post to open its creator's page, with everything by them from every source. Comics still turn pages that way, and a zoomed-in picture still pans.

## 4.48.0 — 2026-11-16

Collections

- New: Collections. Hold any post → Add to collection to sort saved posts into your own folders (or start a new one right there).
- Library → Saved shows your collections as chips above the grid; open one to play, shuffle, rename or delete it. Deleting a collection keeps its posts saved.
- A post put in a collection is saved too, so it's kept offline. Unsaving a post takes it out of its collections.

## 4.47.0 — 2026-11-16

Video length

- New: Settings → Feed shows → Video length: Any, Clips (under 3 min) or Full videos (3 min and up). Search and tag pages still show everything.
- Hands-free no longer teaches For You: posts it moved on from by itself aren't counted as watched, and don't change how long your usual view is. A longer video it let play to the end still counts a little.

## 4.46.0 — 2026-11-16

Hands-free

- New: Hands-free mode, from the hold menu on any post. The feed moves on by itself — pictures after 6 s, galleries flip a page every 4 s, short clips move on after looping about 12 s, longer videos at their end.
- Tap a post to pause the countdown; a Hands-free pill at the top stops it (with an undo).

## 4.45.4 — 2026-11-16

Add topics shows only new ones

- Settings → Interests → Add topics no longer offers topics the app already knows you like.

## 4.45.3 — 2026-11-16

Clear the video cache

- **Settings → Storage → Video cache → Clear** empties the cache of recently watched videos. Saved posts kept offline aren't touched.

## 4.45.2 — 2026-11-16

App code compiled ahead of time

- A baseline profile compiles the app's own code ahead of time at install. Cold start measured 0.79 s on the test emulator (it was 1.7–2.3 s with the old debug APK).

## 4.45.1 — 2026-11-16

Smoother from the first minute

- Ahead-of-time profiles for Compose and the other libraries are now installed on sideloaded installs too (normally the Play Store does it), so the app is smoother from its first minutes of use. Cold start measured 0.84 s.

## 4.45.0 — 2026-11-16

A much faster APK

- **New download: app-optimized.** Each build now also produces an optimized APK (R8-shrunk and not debuggable). It starts about twice as fast (0.9 s against 1.7–2.3 s on the test emulator), scrolls more smoothly and is 13 MB instead of 34 MB. It uses the same app id and key as the APK you have, so it installs over it and keeps your library, taste and settings.
- Search filters: order by best match, longest or shortest.

## 4.44.1 — 2026-11-16

Sort search results

- Search filters (the sliders icon) have an **Order** choice: best match, longest first (full scenes), or shortest first (quick clips).

## 4.44.0 — 2026-11-16

Choose what the feed shows

- **Settings → Feed shows**: switch videos, pictures, GIFs or comics on or off for the main feeds (For You, Following, Latest). Search and tag pages still show everything.

## 4.43.10 — 2026-11-16

Smoother with many saved posts

- Checks for kept offline copies no longer touch the disk on the main thread (the Saved grid, opening a post, the post menu). With many saved posts, the app stays smooth.

## 4.43.9 — 2026-11-16

RedGIFs creator pages

- A RedGIFs creator's page now starts with their own clips (fetched from their profile), not just clips that mention their name.

## 4.43.8 — 2026-11-16

Readable hidden sites

- Hidden & blocked lists hidden sites by name (Pornhub, HentaiFox), not internal ids.
- SOURCES.md rewritten for the sources the app actually uses, plus the ones tried and skipped.

## 4.43.7 — 2026-11-16

Gestures help updated

- **Settings → Gestures** lists every gesture, including the newer ones: pinch and pan, pull to refresh, double-tap an edge to skip while sideways, volume up for sound, and the comic page strip.

## 4.43.6 — 2026-11-16

Crash fix for huge images

- Fixed a crash: a very large image (a long strip or a huge original) could become a picture too big for Android to draw, which closed the app. Every image is now sized safely, wherever it appears.

## 4.43.5 — 2026-11-16

Typeahead knows your follows

- As you type in Search, suggestions now include the creators and tags you follow.

## 4.43.4 — 2026-11-16

XVideos and XNXX creators

- XVideos and XNXX videos now show their uploader or pornstar, which you can tap and follow like any creator.

## 4.43.3 — 2026-11-16

xHamster creators

- xHamster videos now show their creator, channel or pornstar, which you can tap and follow like any other creator. They also carry their real upload date.

## 4.43.2 — 2026-11-16

Switch comic sites on and off

- **Sources → Comic sites** has a switch for each site (IMHentai, HentaiFox, HentaiEra, HentaiRox, 8muses). A site you switch off isn't fetched or searched at all.

## 4.43.1 — 2026-11-16

Switch tube sites on and off

- **Sources → Tube sites** has a switch for each of the 15 sites. A site you switch off isn't fetched or searched at all. This is the same as hiding it from a post's menu, and it shows in Hidden & blocked.

## 4.43.0 — 2026-11-16

Shuffle

- **Library → Shuffle** (beside Play all) plays Saved or Liked in a random order.

## 4.42.4 — 2026-11-16

Storage section

- Settings has its own **Storage** section: the video cache and offline copies of saved posts (with the space they take).

## 4.42.3 — 2026-11-16

Picture rows from day one

- On a new install, before anything has been learned, Search shows picture rows for popular topics, so there's something to tap straight away.

## 4.42.2 — 2026-11-16

Comics: From the start

- Reopening a comic partway says which page it carries on from, with **From the start** to go back to page 1.

## 4.42.1 — 2026-11-16

Start over

- Reopening a long video you left partway says where it carries on from, with **Start over** to go back to the beginning.

## 4.42.0 — 2026-11-16

Full scenes move on

- A full scene (3 minutes or longer) now plays once, and when it ends the feed moves on to the next post. Short clips still loop.

## 4.41.2 — 2026-11-16

Hidden tags match every spelling

- Hiding a tag now also hides its other spellings: hiding "big tits" hides posts tagged "big_tits" or "large breasts". Before, a tag typed with a space didn't match the same tag written with an underscore.

## 4.41.1 — 2026-11-16

One taste, many spellings

- For You treats different sites' words for the same thing as one interest: a like on a board's "large breasts" also brings more "big tits" videos, "fellatio" counts as "blowjob", and so on. Searching and hiding tags use the same matching.

## 4.41.0 — 2026-11-16

What's new, in the app

- **Settings → tap the version** at the bottom to see What's new: notes for the last three releases, built into the app.

## 4.40.1 — 2026-11-16

History by day

- History is grouped under **Today**, **Yesterday**, **This week** and **Earlier**.

## 4.40.0 — 2026-11-16

Export to Downloads

- **Export to Downloads** (post menu): a saved post that's already kept on your phone can be copied into your phone's Downloads folder, where your gallery and other apps can see it. Only when you ask: nothing leaves the app's private storage otherwise. Android 10+. Streamed videos (HLS) can't be exported.

## 4.39.1 — 2026-11-16

Double-tap to skip, sideways

- Watching a video sideways (Rotate), double-tap the left or right edge to skip back or ahead 10 seconds, as in video players. The middle is still a like.

## 4.39.0 — 2026-11-16

Find in Library

- **Library → Find** (the search icon): filter Saved, Liked or History by title, creator or tag.

## 4.38.3 — 2026-11-16

Safer long images

- Images are decoded at most 2048×8192 pixels, so a very long comic strip can no longer become a picture too large to draw (which would crash the feed).
- Every build now also runs 2,500 random taps and swipes on the emulator after the tests (0 crashes, 0 freezes so far).

## 4.38.2 — 2026-11-16

Mixed search results

- Search results still put the best matches first, but never more than two in a row from one source, so the first screen shows every site that answered.

## 4.38.1 — 2026-11-16

Browser disguise, new icon

- **Home screen icon → Browser**: the app can appear as a plain "Browser" with a globe icon, alongside Notes and Calculator.
- The default icon is a rounded play mark in the app's pink-to-coral gradient.

## 4.38.0 — 2026-11-16

Related tags

- Tag pages show a row of related tags under the title (the ones that turn up most alongside it), so you can hop sideways to similar content.
- Everything you copy (links, reports) is marked sensitive, so Android 13+ doesn't preview it.
- Code tidy: the build now has no compiler warnings.

## 4.37.0 — 2026-11-16

Picture rows in Search

- The Search screen now opens with picture rows for your top interests (videos from across the tube sites). Tap one to watch, or **See all** for the full search. These are the same searches For You already runs, so they're usually ready instantly.

## 4.36.4 — 2026-11-16

Volume up unmutes

- Pressing volume up while the feed is muted turns the sound on, as in other video apps.
- PornOne: listing parsing loosened to match more of its page layouts.

## 4.36.3 — 2026-11-16

Topic picker only for new installs

- The "What are you into?" screen now appears only on a new install, when nothing has been learned yet. It no longer appears for people updating the app.

## 4.36.2 — 2026-11-15

Why this post

- The post menu (press and hold) says why a post is in your feed, for example "Because you like #milf, #pov": the learned interests it matches most.

## 4.36.1 — 2026-11-15

Add topics from Your taste

- **Your taste → Add topics you like**: the same quick picker as on first run, available any time.
- Your taste reads better: full labels (they were cut off), the strength shown underneath, and proper site names.

## 4.36.0 — 2026-11-15

Pick your interests; Undo

- **First run:** a quick "What are you into?" screen. Tap a few topics and For You starts from them instead of from nothing. You can skip it; the feed learns from what you watch either way.
- Hiding a tag, creator or site, and **Not interested**, can be undone straight from the confirmation.

## 4.35.0 — 2026-11-15

Post age and a Comics filter

- Posts show how long ago they went up ("3h", "2d") next to the site name, when the site gives a date. Dates the app only estimated aren't shown.
- Search has a **Comics** filter for multi-page posts. **Images** now means single pictures.

## 4.34.1 — 2026-11-15

Offline copies on mobile data

- Saved pictures and comics are now kept on your phone over mobile data too. Only videos wait for Wi-Fi.
- README rewritten to match the app as it is now: sources, how For You learns, privacy features and tests.

## 4.34.0 — 2026-11-15

Follow suggestions

- After you like or save a second post by the same creator in a session, the app offers to follow them, with a one-tap Follow. It's offered once per creator and never for someone you already follow.

## 4.33.1 — 2026-11-15

HentaiRox comics

- **HentaiRox** joins Comic sites. Each gallery's first page is checked before it's shown, so comics that wouldn't load are left out.

## 4.33.0 — 2026-11-15

HentaiEra comics

- **HentaiEra** joins Comic sites (with IMHentai, HentaiFox and 8muses): more doujinshi, manga and western comics. As always, every gallery's own tags are checked, and ones without tags aren't shown.

## 4.32.0 — 2026-11-15

Two more video sites

- **ThisVid**: amateur and home-made videos. Tags are checked first, like Rule34Video, and private (friends-only) videos are skipped.
- **PornOne**: long full scenes, up to 1080p.
- There are now 15 video sites, and all of them play directly.

## 4.31.1 — 2026-11-15

Comics teach For You properly; Copy link

- For You now learns from comics by how far you read them (most of it counts like finishing a video), not by minutes spent. Before, every comic you opened looked like a favourite, and the long reading time also made ordinary images look skipped.
- Post menu: **Copy link**. The copied link is marked sensitive, so Android 13+ doesn't show it in the clipboard preview.

## 4.31.0 — 2026-11-15

Comic reading upgrades

- **Page strip:** tap a comic's page counter to see every page; tap one to jump there.
- **Long pages scroll:** a page taller than the screen scrolls from top to bottom at normal size, and the same swipe carries on to the next post at its end. Before, its top and bottom were cut off unless you zoomed.
- If the feed can't load (no connection, say) and you have saved posts, it offers them; they play offline.

## 4.30.1 — 2026-11-15

xHamster fix, faster Reddit search

- xHamster lists videos again: its pages moved the video list where the app wasn't looking. On networks where xHamster sends an empty page (a regional block), the app now leaves it alone for 20 minutes instead of asking four domains on every load, and the source check says so plainly.
- Reddit searches go ahead of background feed requests in Reddit's request queue, so they come back within the search's time limit more often.
- The double-tap heart bursts in the brand gradient.

## 4.30.0 — 2026-11-15

Bolder look, Continue, and reading where you left off

- **A signature look:** the main action on each screen, Follow, liked hearts and saved bookmarks now use a pink-to-coral gradient.
- **Continue** in Search: long videos you left partway and comics you were reading, with how much is left or the page you're on. Tap to carry on.
- **Comics reopen on the page you were reading.**
- Search results show which site each tile is from, and the progress bar fills in as each site answers.
- Library lists show how many posts they hold, with a Play all.
- Confirmations ("Saved", "Hidden") are a compact dark pill instead of a light bar.

## 4.29.0 — 2026-11-15

Polish pass

- **Zoomed in, one finger pans.** On an image or comic page you've zoomed into, dragging moves around the picture instead of turning the page or the post.
- Saved posts work offline: thumbnails are kept too, so Saved looks right without a connection, and saved tiles show a ✓ once the post is on your phone. Unsaving stops a download under way.
- Pull down on the first post to refresh the feed.
- The feed loads as a shimmering post outline instead of a spinner on black.
- New gesture tips card (it broke apart on narrow phones and covered the buttons).
- Library tabs are equal and always fit; empty Saved and Liked offer a way back to For You.
- Search: filled topic chips, and a search hint that stays on one line.
- Selected tabs show a filled icon and the others an outline; screens change with quick fades.
- Fixed: the lock screen's "Enter PIN" title was black on black.
- Tighter, more modern letter spacing throughout.

## 4.28.0 — 2026-11-15

Saved posts work offline

- **Saved posts are kept on your phone.** Saving something is all it takes: on Wi-Fi it downloads into the app's private storage (nothing shows up in your gallery), then plays instantly and without a connection. Videos (streamed ones too), images and whole comics are kept. Unsaving deletes the copy. A new switch in Settings → Playback turns this off and shows the space used.
- Long videos no longer stall partway through: video streams and downloads aren't cut off by the 45-second request limit any more.

## 4.27.0 — 2026-11-15

Faster first search

- Search runs on its own threads, so a search started while the feed is still loading no longer waits behind it (first search after launch: 30 s → 15 s).
- The feed's learning is now checked against a change of taste mid-session: once you start skipping what you used to like, it follows the new interest within a few screens.

## 4.26.0 — 2026-11-15

8muses comics

- **8muses** joins Comic sites: western porn comics from the artists on its front page, read issue by issue at full size. Issues without tags are left out, so every one is checked like the other comic sites.

## 4.25.0 — 2026-11-15

Hentai videos: Rule34Video

- **New video site: Rule34Video** — hentai, 3D and animated porn (newest, most popular and every category/search), up to 1080p in the app's player. 13 video sites now.
- Its listings don't carry tags, so every video's page is read first and the post is shown only once its tags are known and pass the always-on minors filter. The stream found on that page is kept, so opening it costs nothing extra.

## 4.24.0 — 2026-11-15

Your taste, editable

- **Your taste is grouped** the way you'd think about it: *Formats* (videos, pictures, comics, clip or full scene), *Sites*, then *More of* / *Less of* for subjects and creators.
- **Forget any one thing** For You learned with the × next to it, instead of starting over completely.

## 4.23.0 — 2026-11-15

Tighter MLP limit, comics in every search

- **The one-in-36 My Little Pony limit really is one in 36 now.** The feed only remembered the last 12 posts when applying it, so pony could come back sooner than intended. Measured on the test device: 1 pony post in For You's first 60.
- **Comic sites answer every search in time** (they read fewer galleries per search, so they no longer miss the deadline). Measured: 550–630 results per search from 8 sources, no source timing out.

## 4.22.0 — 2026-11-15

Search suggestions, blurred previews

- **Search suggests as you type** — your past searches, what you like, and common tags, best matches first.
- **Blur previews** (Settings → Privacy): thumbnails in Library and Search stay blurred until you open one, for using the app with people around.

## 4.21.0 — 2026-11-15

Erase everything

- **Settings → Privacy → Erase everything**: deletes everything the app has stored on the phone (saves, likes, history, what For You learned, sources, settings) and closes it, as if just installed. Asks once to confirm.
- A light haptic tick when you like or save.

## 4.20.0 — 2026-11-15

TNAFlix plays again

- **TNAFlix videos play** (its file servers wanted the site's www address as the referring page; checked on the test device: all 12 tube sites list and play natively).
- Videos that play in a site's own embedded player now count as shown once the player page loads, so spacing and site health see them like any other post.

## 4.19.0 — 2026-11-15

Erome, and fewer embed fallbacks

- **New tube site: Erome** — amateur video albums (newest, top and every category/search), playing each album's clip natively. 12 video sites now.
- **Fewer videos stuck in a site's embed player.** When a video page was refused for a moment (a rate limit), the app remembered "embed only" for that video for the rest of the session; now it asks the page again next time. Stream links are also remembered for only 20 minutes, because they carry expiring tokens — a video reopened later no longer fails on a dead link.

## 4.18.0 — 2026-11-15

Pick up where you left off

- **Long videos resume.** Leave a video of 3+ minutes part-way and open it again from History or Saved: it carries on from where you were. Grid tiles show a thin bar for how far you got. Cleared with your history; nothing is remembered in Private mode.

## 4.17.0 — 2026-11-15

Data saver, clip-or-scene learning

- **Data saver** (Settings → Playback): videos at most 480p — tube MP4s pick the 480p file, adaptive streams are capped by the player, RedGIFs uses its SD files.
- **For You learns whether you want clips or full scenes.** Videos of known length also teach it short (under a minute), medium (1–8 min) or long (8 min+); it shows in *Your taste* like formats and sites do.

## 4.16.0 — 2026-11-15

Private mode, and searches teach For You

- **Private mode** (Settings → Privacy): while it's on, nothing goes into watch history or search history and watching teaches For You nothing; likes and saves still count because they're deliberate. A small *Private* marker sits on the feed so it's never left on by accident.
- **What you search for, For You learns.** A search nudges For You toward its words (gently: one curious search doesn't take over; searching again adds up). Only the words are learned, not a site or a format.

## 4.15.0 — 2026-11-15

My Little Pony, properly contained

- **Why you could still be seeing a lot of MLP:** the earlier fix let the pony niche open again once For You had learned an interest in pony tags, and it learned that just from watching — so if the flood had already trained it, it came straight back. Now the niche opens only on **explicit** interest: liking or saving 3 pony posts, or following a pony tag.
- While closed, My Little Pony gets **at most one post in 36** (was one in 12), Derpibooru no longer feeds the main feed at all, and e621, the rule34 boards and Furbooru are asked for their feeds **without** pony posts (they carry a lot of it). Pony characters tagged the board way ("rarity_(mlp)", "equestria_girls…") are recognised too.
- Measured on the test device: 1 MLP post in For You's first 60, none in Latest. Searching for pony, a pony tag page, or opening the niche still shows all of it.
- If For You still leans pony from before, *Settings → Your taste → Start over* clears what it learned.

## 4.14.0 — 2026-11-14

Balanced Latest

- **Latest is no longer half Mastodon.** One source (all its sites together) now fills at most 4 of any 12 posts whenever anything else is available; measured, Mastodon's share of Latest dropped from 53% to 30%, and tube videos and comics now appear there (their newest listings are dated by position, since the sites don't say when a video went up).
- Per-source share and the My Little Pony niche are *soft* rules: always kept when another post can take the slot, never a reason for the feed to wait.
- For You on a fresh install, measured: 60% video, 18 different sites in 60 posts.

## 4.13.0 — 2026-11-14

Video-first For You

- **Fresh installs now open on mostly video.** Measured on a test device, For You's first 60 posts went from 35% video / 20% comics / 10% tube sites to **65% video**, with tube sites and RedGIFs the largest sources and comics a few percent. It's a small lean that your own taste overrides quickly: For You now learns formats (videos, pictures, comics) like it learns tags.
- Tube sites can hold more of the candidate pool (eleven sites behind one source).
- Comics count once when shown, not once per page, so spacing and health stats see them correctly.
- Verified: 45-swipe session, memory steady (java ~45–70 MB), no failures.

## 4.12.0 — 2026-11-14

Crash reports

- If the app ever closes unexpectedly, *Settings → Help* offers **Copy crash report** (app and Android version and where it failed, nothing you were viewing), so a problem can be pinned down instead of guessed at.
- The per-site tube check now quotes what an empty site answered (a block page, a region notice), so you can tell a site that's down from one your region blocks.
- Verified on the test device: all 11 tube sites list and play natively.

## 4.11.0 — 2026-11-14

Smarter For You, unblockable DNS

- **For You learns which sites and formats you like.** Every post now also teaches it where it's from and what it is (video, picture, GIF, comic), so if you always skip one site or only watch videos, you get less of the rest. They show in *Your taste* as "Posts from …" and "Videos".
- **Fairer quality ranking.** Community scores now count relative to the same site's other posts, so sites with huge vote numbers no longer outrank everything (the same cause as the MLP flood). Posts without a date are no longer treated as old.
- **Blocked by your network? Not any more, in most cases.** When the network's DNS refuses or sinkholes a site (ISPs in several countries, school/office filters, family-safety DNS), the app looks it up again privately over 1.1.1.1. *Settings → Privacy → Encrypted DNS* does this for every site, so the network can't see which ones you open.

## 4.10.0 — 2026-11-14

Much less My Little Pony

- **Why there was so much MLP:** the built-in *Derpibooru / Furbooru* source includes Derpibooru, which is a My Little Pony board (measured: every post is MLP; 66–78% even match an explicit pony-tag list). It's fast and never fails, so it always had items ready, and its very high community scores maxed out the For You quality bonus, so pony posts ranked above almost everything. Every search was also sent to Derpibooru ("milf" returned dozens of pony milfs). Furbooru adds more (6–22% of its explicit posts are MLP).
- **Now:** My Little Pony is a niche that gets at most one slot in any 12 posts, wherever it comes from (Derpibooru, or MLP-tagged posts on any board). Derpibooru's scores no longer max out the quality bonus, and it's searched only when the search is about ponies. Nothing is removed: if you like, save or follow pony posts, For You opens the niche back up, and a pony tag page shows everything.
- Comic sites and Eporner/xHamster/TNAFlix stream fixes from the last releases are all verified on the test device: all 13 sources and all 11 tube sites working.

## 4.9.0 — 2026-11-14

More comics: IMHentai and HentaiFox

- **New source: Comic sites** — IMHentai and HentaiFox, newest plus 60 tags each, alongside nhentai. Every gallery opens as a comic you swipe through, in the right format page by page.
- Each gallery's own tag list is read before it's shown; anything the minors filter rejects (checked live: lolicon/shotacon galleries do appear in their listings) is dropped, and a gallery whose tags can't be read is never shown.
- Searched by every search, too.

## 4.8.0 — 2026-11-14

11 video sites

- **Three more video sites:** TNAFlix, Porntrex and YouJizz, each with newest, top and 28 category sections, playing direct MP4s up to 1080p in the app's player. That's 11 tube sites and 330 tube feeds.
- They're also searched by every search.

## 4.7.0 — 2026-11-14

xHamster plays natively

- **xHamster videos play in the app's own player** (adaptive HLS up to 1080p). The site now hides its stream links behind a cipher; the app deciphers them the same way the site's player does (checked live against its current pages).
- Parsing its player settings no longer fails on pages where some fields are empty.

## 4.6.0 — 2026-11-14

Eporner plays natively

- **Eporner videos play in the app's own player** (direct MP4, up to 1080p) instead of the site's embedded page with its ads and controls. The player's stream request is read from the embed page and asked for the same way the site's player does.
- Follow pills, mode tabs and tag chips have larger touch targets.
- New on-device checks run on every build: the Following feed, a tag page and a creator page must load (measured ~4 s each).

## 4.5.0 — 2026-11-14

Faster search, smoother feed

- **Search is about 5× faster.** Sorting results re-scored every item on every comparison, which ate the phone's background threads: empty sources took 9 s to answer and a search could run a minute. Each result is now scored once, and each source gets a hard deadline. Measured on a test device: 600–670 results from 7 sources in 10–14 s, most sources answering in under 6 s.
- **The feed's own work moved off the main thread** (ranking, de-duplication, thumbnail matching), so swiping isn't competing with it.
- An empty **Following** feed offers *Browse For You* instead of a retry button.
- Tag chips drop prefixes like language:, artist:, parody: (comic tags read and search as plain names).

## 4.4.0 — 2026-11-14

Search works across every source

- **RedGIFs search was broken** (it asked for a sort order the API rejects) and now brings 120+ clips per search.
- **nhentai feeds and search now actually filter.** The listing endpoint ignored the query, so every nhentai feed was the same newest-uploads list; feeds and search now use the site's search endpoint, paced to its rate limits (10 searches and 15 gallery reads a minute). Galleries tagged lolicon or shotacon are excluded by name in every query, by tag id on every result, and by the minors filter.
- **Search timeouts now really stop slow sources.** Background requests ignored the cut-off, so one slow site could hold a search for 30 s. Measured on a test device: 600+ results from 7 sources, in 8–19 s, streaming in as each answers.

## 4.3.0 — 2026-11-14

Comics fixed, Help, cleaner grids

- **nhentai pages no longer 404.** Every page now comes from its exact file on the site's current image servers, instead of a guessed extension.
- **Settings → Help → Gestures** lists everything you can do on a post, for when you've missed the first-run tips.
- Grids in Library and Search run edge to edge with bold length badges on a soft gradient; filter chips use the accent.
- Measured on a test device after this release: 25 posts shown in 19 swipes from 16 different sites, none failed to load.

## 4.2.0 — 2026-11-14

Coomer loads, creator pages, sturdier sources

- **Coomer / Kemono load again.** Their file servers time out from many networks (checked: nN.coomer.st unreachable while the rest of the site answers), so pictures are now shown from the site's thumbnail server (up to 800 px) whenever the originals can't be reached, and the original is used again as soon as it can. File checks run in parallel and the slow API gets more time.
- **Creator pages.** Tap @name on any post to see everything by them from every source, with a Follow button. Following → creators open the same page.
- **xHamster** falls back to its mirror domains when the main one answers with a bot check.
- **Reddit** requests are paced to Reddit's real anonymous limit (one every 6 s, 100 posts each), and a rate-limit answer pauses Reddit for 3 minutes at once instead of after several failures.
- **Tube sites sheet** has *Check each site*: whether each of the 8 sites lists videos and plays them directly or in its own player.
- First run shows the gestures once (swipe, double-tap, hold right for 2×, long-press, three fingers), then never again.
- Bolder loading screen and clearer empty-feed messages.

## 4.1.0 — 2026-11-14

Reddit galleries, durations, viewer titles

- Reddit gallery posts now appear (their first picture at full size) instead of being skipped.
- Video lengths show for XNXX, YouPorn and Tube8, and XVideos lengths over an hour are read correctly.
- A list opened from Library or Search says what it is at the top ("Saved", "“milf”").
- The home-screen name shows as Feed everywhere in Settings.

## 4.0.0 — 2026-11-14

Redesign: fewer screens, one way to everything

- **Settings is one screen.** Three places to go (Sources, Your taste, Hidden & blocked); every other setting sits right there in grouped cards. The ranking sliders and "what For You learned" are now one *Your taste* screen with a single *Start over*.
- **Sources rebuilt.** One list with a switch per source and a live status line. Tap a source to see what it pulls from, add to it (the one add control for that source), fix sign-in or board keys. A health card tests everything from your phone; *Find more* adds sources by topic. The old quick-add bar, reorder mode and separate lists are gone.
- **Blocked lives in one place** (Settings → Hidden & blocked), with a way to block a tag or creator by name. Library is now Saved, Liked, History, Following.
- **Post menu trimmed** to what isn't on the post already: Not interested, Hide a tag, Block creator, Hide source, Open, Report. Rotate shows only on videos.
- **New look:** heavier type, grouped section cards, tinted icons, pinned headers, a flat bottom bar, a cleaner lock keypad, a bolder caption, and clearer empty states and messages.

## 3.30.1 — 2026-11-10

Reddit pacing, Coomer outage check

- Reddit: requests are spaced 2.5 s apart, one at a time, so the anonymous limit is never hit; any 429 from a site now rests that site for 3 minutes immediately instead of after four failures.
- Coomer/Kemono: the file-server check tries two files from different posts and a thumbnail before declaring an outage, so one deleted upload no longer hides the whole site.

## 3.30.0 — 2026-11-10

Tube sites and nhentai

- New **tube** source: XVideos, XNXX, Pornhub, YouPorn, Tube8, RedTube, xHamster and Eporner, each rotated through 30 sections (newest, top, 28 categories). Videos play as real HLS/MP4 streams pulled from the video page (Pornhub-family index requests handled); when a site hides its stream the in-app embed player is used instead (Eporner always, xHamster when it serves its challenge page).
- New **nhentai** source on the site's v2 API: 67 queries across languages, tags and sorts; every gallery opens as a swipeable comic with the real per-page image types and tags fetched from the gallery endpoint. lolicon/shotacon are excluded in every query and again by the minors filter.
- Every site is one origin for spacing and novelty, so the feed mixes sites instead of running one.
- Browser disguise extended to all new hosts and their CDNs (age-gate cookies for the Pornhub network).

## 3.29.0 — 2026-11-10

Comics are readable; more variety; faster page-to-page.

- **Comics and photo sets are one post you page through.** A Coomer post with 24 images used to become 24 separate feed items, of which the pool kept three and the spacer scattered across your feed — page 7 now, page 22 ten minutes later. Such a post is now a single item: swipe left/right to turn pages (pinch to zoom works on each), with a page counter and a progress line along the top; swipe up to move on. The next two pages are loaded as you read, so turning a page is instant. Its video, if any, stays a separate clip.
- **Real comics from the boards.** e621 and Danbooru *pools* (their ordered multi-page sets — on e621 nearly all explicit comics) are new built-in feeds, each pool one comic in reading order. Safe pages are dropped, and a blocked tag on any page blocks the whole comic. Library version 9.
- **More variety.** The spacing rules stop runs but never pulled in places you don't see; with thousands of feeds the same dozen subreddits and sites could still fill every slot. The ranker now gives a bonus to any subreddit, site or server not shown in the last ~80 posts.
- **Faster from post to post.** The real file is resolved for the next 5 posts instead of 3 (board posts need a page fetch each), and thumbnails for 6 ahead.
- HEIC/HEIF and .jfif images are recognised.

## 3.28.0 — 2026-11-10

Coomer: present as a browser so its servers serve the files.

- coomer.st / kemono.cr sit behind DDoS-Guard, which only serves their API and their image/video files to requests that look like a browser on the site. For these hosts (and their `img.`, `n1`–`n4` and `data.` subdomains) the app now sends a browser User-Agent and names the site as the referring page. This covers the post list, thumbnails and video playback, which all share one HTTP client.
- If Coomer still doesn't load after this, it means its file servers are genuinely down or your network blocks them (not a header the app can change) — the per-source "Check sources" test will say which.

## 3.27.0 — 2026-11-09

Round 10: the build proves posts really display.

- **The end-to-end test now counts posts that actually displayed** (an image drawn or a video's first frame) on a real emulator with a real network: one within 90 s of launch and at least three while swiping. The earlier version only checked that a post page existed, and could hang while a video played.
- Check sources no longer flags sources that are simply empty because you haven't added anything to them (RSS, local files, direct links).

## 3.26.0 — 2026-11-10

Round 9: Coomer posts get real tags.

- **Hashtags in Coomer posts become tags.** Coomer posts had only the platform and creator as tags, so recommendations and search had nothing to match on. Hashtags the creator wrote (#milf, #latina…) are now read as tags, and the content filters see them like any other tag.

## 3.25.0 — 2026-11-10

Round 8: see what is paused.

- **Sources shows which sites are paused right now** (not answering, rate-limiting, or files not loading) under each source. They resume on their own after about 10 minutes.

## 3.24.0 — 2026-11-09

Round 7: search is tested end to end too.

- **New end-to-end test:** search a popular term against the live sources, get results, open them in the viewer, save a post, and swipe on through the results.

## 3.23.0 — 2026-11-09

Round 6: the build is now tested on what the app is for.

- **New end-to-end test on every build:** on a real emulator with a real network, the feed must show a post from the built-in sources within a minute, and keep showing posts through eight swipes. Before, the automated test only checked that screens opened; a build where nothing loaded would still pass.

## 3.22.0 — 2026-11-09

Round 5: sites that are down stop costing time.

- **A site that's down or rate-limiting is left alone for 10 minutes** after four failures in a row, then tried again. Checked live: Danbooru was in maintenance (every one of its ~500 feeds answering 503) and Reddit answers 429 after a few quick requests; before, part of every fetch round kept going to them.
- **No more 20-second sleeps on network threads.** A 429/503 used to be retried twice with waits of up to 10 s each, on the same threads video and images use. Now it's one retry, only when the server asks for 2 s or less.

## 3.21.0 — 2026-11-09

Round 4: every fetch round spans many sites.

- **No more bursts at one site.** With hundreds of feeds on rule34.xxx and gelbooru, a random pick of feeds often sent several requests to the same site at once, which sites answer with 403/429, and filled the round with one site's posts. Each round now asks any one board (or Mastodon server) for at most two feeds, so a round covers many sites: fewer refusals and a more varied pool.

## 3.20.0 — 2026-11-09

Round 3: source check report.

- **Check sources** now ends with a summary ("7 of 9 sources working from this phone") and a **Copy report** button, so the exact per-source results can be pasted into a bug report.

## 3.19.0 — 2026-11-09

Round 2: instant start.

- **The feed opens with posts already there.** Posts that were fetched and ranked last session but never shown are kept (encrypted, up to 36, for up to 6 hours) and shown immediately on the next launch, while fresh ones load behind them. Before, every launch waited on the network for its first screen. RedGIFs clips aren't kept because their links expire.

## 3.18.0 — 2026-11-09

Round 1: pruning no longer switches off working feeds.

- **Feeds wrongly marked dead are restored.** Earlier versions saw rule34.xxx, gelbooru, realbooru and tbib as empty (app bugs) and marked hundreds of their feeds dead for a week. That record is wiped once on update.
- **A 403 no longer counts against a feed.** Sites answer 403 at random when busy; only 404/410 (really gone) and repeatedly empty first pages count. Skipped feeds are retried after two days instead of seven.

## 3.17.0 — 2026-11-09

Sources fixed against the live sites (each claim below was checked by asking the real site, not assumed).

- **rule34.xxx returned nothing.** Without a key its API answers with a text message that parsed as "no posts", and the web-page fallback never ran. It now reads the web page directly.
- **gelbooru.com and realbooru.com returned nothing you could see.** Both changed their page layout (posts weren't found), and both only serve images and videos to requests naming the site as the referring page, so every file came back as a web page. New page reader for all three layouts; requests for their files now name the site.
- **tbib returned nothing.** Its API gives no file addresses, only a folder and file name; they're now built from those.
- **GIFs tagged "animated" were dropped as broken videos.** They show as GIFs.
- **Dead sites removed** (domain gone, shut down, or needs an account): rule34.us, dollbooru, and 13 Mastodon servers. Removed from saved settings too. Mastodon tag feeds now use five servers verified to answer.
- **Coomer:** its post list answers, but its file servers (n1–n4.coomer.st) did not respond at all when checked, which matches public reports of long outages. The app now tests one file before handing out Coomer posts, and says so instead of filling the feed with spinners.
- **A site whose files stop loading is rested** for 10 minutes after 3 failures in a row (while other sites load fine), instead of stalling on each of its posts.
- **Reddit:** blurry 320 px previews are no longer shown as posts (640 px minimum); fewer subreddits are asked at once, because Reddit rate-limits quickly.
- **Check sources** (Settings → Sources): tests every source from your phone and connection and shows, per source, whether it lists posts and whether their files load.
- Verified working as-is: RedGIFs, e621, e6ai, yande.re, Konachan, xbooru, hypnohub, Derpibooru, Furbooru. Danbooru was down for maintenance during the check; aibooru and Sankaku refused the test machine, which may differ on a phone.

## 3.16.0 — 2026-11-09

Round 10: Following feed.

- **Following actually fills.** It only filtered whatever the general feeds happened to bring in, and among thousands of feeds the creators and tags you follow rarely show up that way, so it could sit loading. It now searches every source for each followed creator and tag directly, paging deeper each time.

## 3.15.0 — 2026-11-09

Round 9: library growth.

- **+512 board feeds:** the body type × act pairings now also run on tbib and rule34.us (≈5,900 built-in feeds). Pairings with no posts are pruned automatically by feed health. Library version 7.

## 3.14.0 — 2026-11-09

Round 8: code health.

- Build is warning-free: replaced the last deprecated icons (volume on/off) with their auto-mirrored versions.

## 3.13.0 — 2026-11-09

Round 7: privacy and safety audit.

- Audited: every dialog and sheet sets the no-screenshot flag; nothing logs URLs or content; cleartext HTTP is off; the screen-awake flag drops when the app locks.
- **Minors filter** also catches plurals and unambiguous compounds it missed (`lolis`, `shotas`, `underaged`, `little_girl`, `young_girl`, `kindergarten`…), while ordinary tags such as `young_adult` still pass.

## 3.12.0 — 2026-11-09

Round 6: long-session performance.

- **No more full history re-read on every swipe.** The "already seen" filter re-queried every post in your history (up to 30 days, often tens of thousands of rows) and rebuilt a set from it each time you swiped, because each swipe adds a history row. It now loads history once and only watches the row count (to notice a clear or purge); new views are tracked in memory as they happen.

## 3.11.0 — 2026-11-09

Round 5: Library and Sources.

- **Library → Blocked shows hidden sources correctly** ("Hidden source", by name) instead of mislabelling them as blocked creators.
- **Followed creators are tappable** in Library → Following, opening a feed that searches every source for them (tags already did this).
- **Sources shows skipped feeds:** each source lists how many of its feeds are currently skipped as dead, and "Retry now" gives them all another try immediately.

## 3.10.0 — 2026-11-09

Round 4: playback.

- **Unplugging headphones never plays sound on the speaker.** Disconnecting headphones or Bluetooth mutes the feed (with a short notice) and keeps playing silently; before, unmuted audio moved straight to the speaker.
- **Muted feed doesn't stop your music.** While muted the player no longer takes audio focus, so a podcast or music keeps playing underneath. With sound on it takes focus normally, and a call pauses the video.
- **Screen stays awake** while the feed is on screen, so long videos don't get cut off by the screen timeout.

## 3.9.0 — 2026-11-09

Round 3: recommendations.

- **Short looping clips no longer hijack your taste.** Every automatic loop of a clip counted as a "rewatch", one of the strongest like signals, so a 3-second RedGIFs loop you sat on for 10 seconds read as a favourite and the feed drifted toward short loops. Automatic loops now count only for clips 15 s or longer; for short ones, time spent and completion carry the signal. Scrubbing back still counts as a rewatch.
- **Fair quality scores across sources.** RedGIFs like counts and board vote scores were on one scale, so every RedGIFs clip maxed out; each source now has its own scale. Sources with no votes (Reddit, Mastodon, Coomer) sit at the median instead of a hidden penalty.

## 3.8.0 — 2026-11-09

Round 2: search.

- **"Play all" no longer stops at the last result.** Opening search results plays them, then keeps going as an endless feed of the same search (it learns from what you watch, like any tag feed). With filters on, it plays just the filtered results, since the endless feed can't apply them.
- **RedGIFs search fetches three pages at once** (≈120 clips instead of 40).

## 3.7.0 — 2026-11-09

Round 1: dead feeds stop wasting requests; ~5,400 built-in feeds.

- **Dead-feed pruning.** With thousands of feeds, some will be dead (renamed subreddit, tag with no posts, text-only sub). Each one that answers "not found/forbidden" or whose first page has nothing showable gets a strike; at 3 strikes it's skipped for a week, then gets one more try. Strikes only count when other feeds in the same batch returned content, and network errors, timeouts, rate limits and server errors never count, so going offline or a site outage can't switch anything off.
- **+768 board feeds:** body type × act pairings (e.g. `milf paizuri`) on rule34.xxx, gelbooru and danbooru. Library version 6.

## 3.6.0 — 2026-11-09

Pass 3 of 3: faster images and network, ~4,600 built-in feeds.

- **Images load much faster.** Board posts used the original file, often a 5–20 MB PNG; stills now use the board's sample (~850–1500 px, a few hundred KB; Philomena's 1280 px rendition), and the original loads only when you pinch-zoom past 1.5× (the sample stays on screen meanwhile). GIFs and videos still use the original, since their "samples" are stills.
- **No more queuing behind playback.** OkHttp allowed only 5 requests per host at once, shared by video streaming, video preloads, images and API calls; raised to 16 per host / 96 total with a larger connection pool.
- **~4,600 built-in feeds** (was ~4,000): franchise feeds on every anime board (series with an adult main cast only), real-photo "video + act" feeds on realbooru, hypnohub, 1,124 RedGIFs feeds (more categories), 838 subreddits. Library version 5.
- Watch-time learning treats a post that turned out to be a clip as a video.

## 3.5.0 — 2026-11-09

Pass 2 of 3: landscape that stays put, hide a whole source, ~4,000 built-in feeds.

- **Landscape mode replaces the one-video fullscreen window.** "Rotate" turns the whole feed sideways and immersive, and it stays landscape while you swipe from post to post (videos and images), until you tap exit or press Back. Before, fullscreen was a separate window for one video that you couldn't swipe in and that ended on every new post.
- **Hide a source from any post.** The ⋯ menu has "Hide r/…" / "Hide Gelbooru" / "Hide RedGIFs": never show posts from that subreddit, board site or server again, without blocking the topic itself (hiding r/anal doesn't hide anal content elsewhere). Hidden sources are listed under Settings → Blocklist and can be unhidden.
- **~4,000 built-in feeds** (was ~3,100): "animated + act" board feeds on every anime board (short looping clips: the most TikTok-like board content), 973 RedGIFs category and pairing feeds (was 523), 768 subreddits (was 644). Merged into existing installs (library version 4).
- Mastodon search asks the 24 busiest servers instead of all ~70, which mostly returned the same federated posts.

## 3.4.0 — 2026-11-09

Pass 1 of 3: playback fixes, Coomer back online, ~3,100 built-in feeds.

- **"One-frame videos" fixed (three causes).** (1) Reddit posts were built from the feed's ~140 px `media:thumbnail` because the escaped post HTML was never decoded: images were blurry stills and every v.redd.it / RedGIFs post was a single frame. Reddit now plays v.redd.it as HLS (with sound), resolves RedGIFs links through the RedGIFs API, turns imgur `.gifv`/`.gif` into MP4, and shows full-size `i.redd.it` images. (2) A post listed as an image whose file is really MP4/WebM was drawn by the image loader's video-frame decoder — one still frame. Posts are now rendered by their actual file type. (3) A "video" whose only file is a still is skipped instead of shown.
- **Coomer works again.** coomer.su stopped resolving in mid-2025; the site moved to coomer.st. Default and saved settings are migrated, old domains are mapped automatically, and the API request uses the header it now expects.
- **Faster.** Coomer video thumbnails pointed at the video file, so preloading thumbnails downloaded whole clips several posts ahead; the duplicate-checker did the same. Neither touches video files now. The next 3 posts are resolved ahead of time (board post pages, RedGIFs lookups), full-size images are pre-warmed, the first-screen duplicate check waits 0.4 s instead of 2 s, and dead clips are skipped after 12 s instead of 20 s.
- **No more stalls after a short batch.** The feed keeps loading until 10 posts are buffered ahead instead of waiting for a swipe.
- **Reddit pages deep.** Subreddits now page with `after` (50 per page, up to 10 pages per pass) instead of stopping at 25 posts; search results carry their own subreddit.
- **~3,100 built-in feeds** (was ~1,000): 644 subreddits, 1,673 image-board feeds (real tag vocabularies × rule34.xxx, gelbooru, tbib, xbooru, rule34.us, danbooru, aibooru, realbooru, e621, e6ai, yande.re, konachan), 266 Mastodon tag feeds, 523 RedGIFs category and pairing feeds (was 24). Merged into existing installs by a settings migration. Nothing age-adjacent is generated.
- **Safety:** the minors filter also blocks `high_school`/`jailbait`-type tags and any stated age under 18 in titles ("16yo", "15 years old").

## 3.3.0 — 2026-11-08

~320 more feeds, and existing installs get them too.

- **Reddit:** ~185 more subreddits (amateur/international, body types, acts, fetish, trans/gay/lesbian, hentai/game, categories). Each subreddit is its own origin, so this also widens the variety the spacer has to work with.
- **Boorus:** ~95 more tag feeds across the reliable no-key hosts (rule34.xxx, gelbooru, e621, danbooru, realbooru, yande.re, konachan, tbib, xbooru, aibooru, e6ai), plus a new host — **rule34.us** (gelbooru engine), registered in `BooruFamily`.
- **Mastodon:** ~40 more tag timelines on the big instances (mastodon.social, mstdn.jp, lewd.town, yiff.social, femdom.social, and a few more).
- **Reaches existing installs:** a v2 settings migration merges the grown default library into saved settings — your own entries stay first, defaults are appended and de-duplicated, and SFW-only hosts are still filtered. Before this, new defaults only showed up on a clean install.
- **Unchanged:** the always-on minors filter and the `pawoo.net`/`baraag.net` exclusion stay; nothing age-adjacent or incest-themed was added.

## 3.2.1 — 2026-11-07

No more runs of one source on screen.

- **Root cause:** the spacing rules can only interleave what's in the candidate pool. On a cold start, or any moment when just one source has answered, the pool is briefly all one origin, so the spacer had no choice but to emit it back-to-back — a screen full of one subreddit/site.
- **Fix:** while any source might still add a different origin, a batch now stops short instead of emitting a forced run; the feed fills the rest on the next load, once varied candidates have arrived (`Spread.order` / `Ranker.rank` gain an `allowForcedRun` flag, wired to whether variety is still coming). A single origin is only ever run when it's genuinely all there is (every source exhausted, or the pool is one origin and nothing is loading — e.g. a lone image board).
- **Unchanged:** the non-porn filter (board safe ratings, unmarked Mastodon media, SFW-only sites) and the always-on minors filter stay exactly as they were; no other content is filtered.
- Tests: the single-origin case now asserts no on-screen run; added coverage for cold-start hold-back and the exhausted-source fallback.

## 1.1.0 — 2026-11-05

More sources and a faster way to add them.

- **New adapters:** Direct links, Reddit (public JSON), Mastodon/Fediverse (public + tag timelines), Booru (Danbooru/e621/moebooru-style `posts.json`), and a **Generic JSON** adapter that maps any JSON endpoint via user-defined field paths.
- **Quick-add UI:** Settings → Sources now has a type picker + inline fields for every source type, with a combined list of everything added and one-tap delete.
- **Refactor:** pure parsers extracted to `source/parse/` (`MediaTypes`, `JsonPath`, and the per-source parsers) and a shared `source/net/` (`HttpJson`, `CachingAdapter`). 10 new unit tests (JsonPath + the four parsers); 29 tests total.
- No site-specific scrapers: sources without a feed/API are left to the Direct and JSON adapters (see SOURCES.md).

## 1.0.0 — 2026-11-05

Initial build covering all seven phases of the spec. Written in a single pass and committed as one commit.

- **Phase 1, Skeleton:** Gradle/Hilt/Compose project, Room + SQLCipher with a Keystore-wrapped key, PIN + biometric gate, `FLAG_SECURE`, vertical pager.
- **Phase 2, Playback:** Media3 player pool (3 instances), LRU `SimpleCache`, preloading of the next 2 items, tap/double-tap/long-press gestures, overlay, remembered mute.
- **Phase 3, Sources:** `SourceAdapter` + `SourceRegistry` (enable/priority), RSS/Atom adapter, local-files (SAF) adapter, API adapter with OAuth PKCE (target service pending owner choice, see SOURCES.md), and per-source error messages instead of crashes.
- **Phase 4, Safety filter:** blocklist applied at ingest and live, plus block creator/tag, not-interested, report link and blocklist editor.
- **Phase 5, Recommendations & library:** signal log, decaying tag/creator affinities, ε-greedy ranker with freshness and diversity, cross-source dedup (title + duration + dHash), Saved/Liked/History/Following/Blocked screens, reset.
- **Phase 6, Search & settings:** parallel fan-out search (2.5 s per-source deadline) with source/type/duration chips; full settings screen.
- **Phase 7, Polish:** disguised launcher aliases, three-finger panic gesture, encrypted settings export/import, R8 rules, release signing from `local.properties`, unit tests.
