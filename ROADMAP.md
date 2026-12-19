# Roadmap

The single source of truth for what's being worked on. Rank: broken → unreliable → unfinished → ugly → missing. Cycle-by-cycle history with measurements: [docs/CYCLES.md](docs/CYCLES.md). Live source health: the summary page of the latest CI run.

## Feeds (top initiative: 250,000 working feeds, built automatically)

| | |
|---|---|
| Working feeds (health-checked, deduplicated, seen in the last 30 days) | **0**: no catalog has been built yet. The app ships 7,256 generated feeds (board hosts × tag lists); none of them are health-checked, so none count. |
| Sources | 0 in the catalog. Candidates: tube sites (49 adapters), image boards (Gelbooru, Danbooru, Moebooru and e621 engines), RedGIFs, Mastodon, Philomena boards, photo sets, comics, nhentai, Reddit. |
| Coverage per category | (filled in by the builder) |
| Sources in progress | Image boards and RedGIFs (milestone 1) |
| Sources dropped | None. Policy: a source is used if its feeds load and return items; it's dropped only if it's dead for weeks, every feed is broken after retries, or it hosts nothing but the four real-harm kinds. |
| Sources with a workaround | Reddit: GitHub's network gets HTTP 429, so its feeds can't be health-checked in CI. Plan: list them as "unchecked" in the catalog and let the app check each one the first time it loads. Coomer/Kemono: the app's adapter keeps working as before (Coomer is a default source again), but Claude won't write bulk catalog discovery for sites that re-host creators' paid content; those feeds stay what the adapter already offers. |
| Next milestone | **1: 1,000 feeds end to end** (builder → release asset → app downloads it → browse, search, follow/hide → For You draws from it) |

<!-- catalog:start -->
**Latest catalog build (2026-12-19 06:48 UTC): 497,227 working feeds from 66 sites** (plus 7,884 unchecked feeds from sources CI can't reach, which the app checks itself). 20,698 added, 1 removed, 179,181 checked this run (20,647 passed), 40 min. 250,000 reached: keep it healthy and growing.

| Site | Feeds |
|---|---|
| xvideos.com | 40,703 |
| pornone.com | 33,166 |
| drtuber.com | 24,487 |
| nuvid.com | 24,332 |
| iceporn.com | 23,765 |
| anysex.com | 22,948 |
| tube8.com | 16,739 |
| zbporn.com | 16,463 |
| youporn.com | 16,276 |
| 3movs.com | 15,140 |
| alotporn.com | 14,811 |
| e621.net | 14,695 |
| porngo.com | 14,124 |
| fetishshrine.com | 13,265 |
| katestube.com | 12,863 |
| pornwhite.com | 12,671 |
| vikiporn.com | 12,655 |
| pornicom.com | 12,232 |
| empflix.com | 11,399 |
| danbooru.donmai.us | 10,837 |
| porntrex.com | 10,529 |
| perfectgirls.xxx | 10,318 |
| ok.xxx | 10,314 |
| thisvid.com | 9,996 |
| xhamster.com | 9,872 |
| analdin.com | 9,628 |
| youjizz.com | 9,393 |
| tbib.org | 8,801 |
| yande.re | 7,318 |
| pornhat.com | 4,165 |
| hclips.com | 4,119 |
| pornhub.com | 3,912 |
| realbooru.com | 3,860 |
| aibooru.online | 3,032 |
| konachan.com | 2,907 |
| inporn.com | 2,196 |
| erome.com | 2,145 |
| tnaflix.com | 1,951 |
| xfreehd.com | 1,948 |
| furbooru.org | 1,849 |
| manysex.com | 1,824 |
| rule34video.com | 1,504 |
| hdzog.com | 1,304 |
| nhentai.net | 920 |
| derpibooru.org | 776 |
| eporner.com | 757 |
| vxxx.com | 750 |
| gelbooru.com | 736 |
| tubepornclassic.com | 712 |
| txxx.com | 652 |
| redtube.com | 621 |
| upornia.com | 556 |
| shemalez.com | 505 |
| freeporn8.com | 491 |
| mastodon.social | 484 |
| bigtitslust.com | 482 |
| mstdn.jp | 460 |
| mas.to | 459 |
| xbooru.com | 374 |
| thegay.com | 291 |
| hotmovs.com | 283 |
| kinktroet.social | 172 |
| porndig.com | 140 |
| redgifs.com | 80 |
| hypnohub.net | 59 |
| cum.salon | 11 |

| Category | Feeds |
|---|---|
| Acts | 50,005 |
| Positions | 990 |
| Bodies | 62,355 |
| People | 21,062 |
| Looks | 27,318 |
| Kink & fetish | 12,968 |
| Outfits | 13,209 |
| Drawn, 3D & AI | 58,358 |
| Formats | 16,683 |
| Creators | 382,260 |

Broken in the latest run: aibooru.online (its index answered nothing); analdin.com (3000 of 3000 checks failed); e6ai.net (its index answered nothing); eporner.com (its index answered nothing); furbooru.org (1250 of 1287 checks failed); hypnohub.net (its index answered nothing); pornhub.com (its index answered nothing); realbooru.com (its index answered nothing); redtube.com (its index answered nothing); rule34video.com (2738 of 3000 checks failed); xbooru.com (its index answered nothing); youporn.com (its index answered nothing)
<!-- catalog:end -->

Content rules (narrow; every false positive is a bug), in the builder (a feed only when its own name is one of these), on items and in search: minors, real or depicted; real non-consent (hidden-camera footage, revenge porn, leaked or stolen intimate content, deepfakes of real people); actual assault footage; bestiality with real animals. Fiction, drawn, AI, role-play, kink and fetish content stays, whatever the category is called. The lists only grow in specificity, and a test pins every entry (`HardRules`, `MinorsFilter`).

## Now

**Feeds: keep the catalog healthy and growing.** Milestone 4 was reached at 261,028 working feeds; the catalog is at 514,297 from 66 sites, and the first download is about 17 MB as .xz. Builds keep running back to back. Watch each build's removed count and the emulator's speed numbers, and fix any slowdown before adding more sources. *Done when:* ongoing. Each audit checks that the 30-day, health, duplicate and name-match rules still hold.

## Backlog


1. **Feeds: sources CI can't reach.** Done for Reddit, rule34.xxx, HQPorner and SleazyNeasy (YouPorn is reachable again and checked normally): they're listed unchecked, and the app checks each on first load. Left: SpankBang, which has no adapter yet. It answers both GitHub and this build workspace with HTTP 403, so its pages can't be read to write one. Re-check each audit.
2. **Slow — the search index on first install.** It indexes name, site and categories for every feed: 27–35 s on the emulator at about 530k feeds (0.8 s on the build machine; a phone probably takes a few seconds). Options: index names only (a new catalog layout, v4, with a migration), or ship the index built (+4.8 MB, 22.8 → 27.6 MB). Pick one once a phone timing is known.
3. **Unfinished — xHamster plays only in its own player.** Its stream links use a protection scheme the app won't reverse-engineer (see docs/CYCLES.md, cycle 3). Nothing to do unless xHamster changes again; kept here so it's re-checked each audit.

## Waiting on the user

- **Private signing key.** The installed app is signed with a key whose file and password are public in this repo. A new key can't be undone and needs one reinstall (back up in the app, install, restore). Needs: your go-ahead.
- **Repository visibility.** The repo is public under your name; making it private can't be undone casually and needs a read-only update token so the updater keeps working. Needs: your decision, and the token if private.
- **OAuth "API source".** The generic OAuth source adapter only appears when six signing secrets are set in the repo. Needs: the client ID/secret of a service you want, or the go-ahead to remove the dead adapter.

## Done

| Date | Version | Commit | Change |
|---|---|---|---|
| 2026-12-18 | 7.29 (building) | — | Name search skips phrases that repeat a word ("girl on girl"), which matched "girl on top" word by word. Catalog at 601,166 working feeds. |
| 2026-12-18 | 7.28 (1069) | 8751de2 | The sharper catalog search from 13f17ee (whole words, names first, every part side by side). Released, same signer, with about 160 more dictionary terms and the last 16 searches' first pages kept. Emulator at 612,572 rows: catalog search median 104 ms, worst 169 ms (target: under 300 ms on a mid-range phone); "joi" finds Joi feeds, "two girls on a couch" finds threesome and lesbian feeds, "redhead outdoor glasses" finds red hair feeds; search relevance 100%; cold start 1.5 s; 0 crashes. |
| 2026-12-18 | 7.27 (building) | — | "More like this" in a catalog feed's menu runs the feed's name and subject through smart search. Feed picks check that the catalog exists by reading one row. Fix found while testing: SQLite builds with the "enhanced" FTS syntax read "a OR b c" as "a OR (b AND c)". The app now checks which syntax the phone has (PRAGMA compile_options) and puts parentheses around each group of alternatives when needed. Tested against the real 600k catalog: words now match whole, with their plural (before, "joi" found "joints" and "thick" found "thick eyebrows"); feed names are searched before categories; and when no feed has every part, each part is listed side by side. "two girls on a couch" now finds threesome and lesbian feeds, "stepmom kitchen" finds Stepmom and MILF feeds, and "redhead outdoor glasses" finds Redhead and Ginger feeds, each in a few ms. |
| 2026-12-18 | 7.26 (1065) | e0cc2a2 | **Smart search.** QueryPlan normalizes the query (emoji to words, filler out), matches the longest dictionary term at each point, and corrects typos against the dictionary (edit distance 1 for short words, 2 for long). SearchDictionary has about 560 lines: abbreviations, slang, acts, bodies, places, scenarios, moods, other languages and emoji, with nothing about minors or real non-consent. Catalog search tries every concept first (each by any of its words), then drops the least specific, then any concept, then shows the best feeds overall; an unknown word is corrected against the catalog's own index words. Results are ranked by how many concepts they have. Live search sends sites the cleaned query, scores results with synonyms, and widens thin results with the expanded or relaxed query. Searches that found little are kept on the phone (Settings → Privacy). The catalog search waits 250 ms after typing stops. Released, same signer. Emulator at 604,939 rows: cold start 1.3 s, search index setup 3.0 s, search relevance 100%, 0 crashes. Its smart-search log showed the problems 7.28 fixes ("joi" finding "joints"), and catalog search was slower with the extra words (median 121 ms, worst 337 ms). |
| 2026-12-18 | 7.25 (building) | — | Launch checks that the catalog is there by reading one row instead of counting all 518k (the emulator's cold start had crept up to 2.0 s). |
| 2026-12-18 | 7.24 (1059) | 9fb2a9b | The catalog's search index is built in the downloaded file before it goes live, with no journal or syncing, instead of inside the live journaled database. At 518k rows the emulator took 27.6 s for that step (6.7 s at 453k). Other numbers at 518k: cold start 2.0 s, catalog search median 6 ms, search relevance 100%, 0 crashes. Released, same signer. **Not the speed-up hoped for:** at 535,624 rows the emulator took 35.1 s for the index step (27.6 s before, at 518k), and the first searches after install were slower (median 94 ms) because the index wasn't in the live connection's cache yet. The emulator varies a lot run to run, but no gain is measurable, so the release note's "quicker" isn't backed by these numbers. Cold start 1.7 s, 0 crashes. |
| 2026-12-18 | — (CI) | — | **Past 500,000:** 514,297 working feeds from 66 sites (09:10 UTC build). |
| 2026-12-18 | — (CI) | — | Honesty audit: about 150 feeds were named after site navigation or filler ("Home", "Video", "Videos", "Popular"…), picked up from menus and then looked up across sites. Such names are now never checked, and the existing ones get removed (phones receive the removals). YouPorn's performer list joins the performer pool, and a tube site whose own index fails still does its searches for the others' names. |
| 2026-12-18 | — (CI) | — | Catalog at 496,732 working feeds from 66 sites. xHamster (2,463 passed in its first build; its videos play in its own player) and YouPorn (1,320 passed) now get checked searches. YouPorn answered GitHub this time; its unchecked feeds stay as the fallback. Philomena tags need 250+ images, which saves about 1,950 Furbooru requests a build that found 2 feeds. |
| 2026-12-18 | — (CI) | — | Catalog at 461,542 working feeds from 64 sites. YouPorn answers GitHub again (the app's own smoke test loads 36 videos from it there), so it moved from unchecked to checked: it joins the search-only tube sites. cum.salon's hashtags turned out mostly empty without an account (2 of 406 passed). |
| 2026-12-18 | — (CI) | — | Catalog at 431,685 working feeds from 63 sites. nhentai's first build: 260 of 273 passed. |
| 2026-12-18 | 7.23 (1049) | 60861ea | The fediverse default fixes listed under 7.22 (rubber.social and sex.social out, cum.salon as #nsfw). Released on the first attempt, same signer, with 7.22's changes (nhentai sort fix). Emulator at 452,982 catalog rows: cold start 1.5 s, catalog search median 6 ms, 0 crashes. Search relevance in the smoke test: 100% of shown results have every word of the search ("milf" 432 of 432, "cosplay" 390 of 390, "hentai" 340 of 340). |
| 2026-12-18 | — (CI) | — | Catalog at 416,209 working feeds from 62 sites (20,454 added, 405 removed). New sources: fediverse hashtag feeds (about 935 from 4 servers) and the five added tube sites (Analdin brought 2,257). RedGIFs stays slow: about 285 checks per build because it limits requests, and the builder respects that limit (spreading its checks over several runners to get around it is not done). |
| 2026-12-18 | 7.22 (not published) | b77ece7 | Fix: the app's "newest English" nhentai feed asked for sort "recent", which nhentai rejects (HTTP 400); it now asks for "date". New catalog source: nhentai's tag directory (tags, artists, parodies, characters, groups; most-used first), each one a newest-first search, in its own shard. nhentai's own pace allows about 380 checks per build. Trial: 5 of 6 passed. Also fediverse fixes. rubber.social refuses timelines without an account (HTTP 422), so it's gone from the defaults and the catalog. cum.salon's public timeline needs an account (401) but its tag timelines work, so its default is now #nsfw and it joined the catalog. sex.social isn't a Mastodon server (404), so it's gone. Tests passed; publishing hit GitHub's passing HTTP 403 again, so the publish step now retries (60861ea). Its changes ship in 7.23. |
| 2026-12-18 | — (CI) | — | Catalog at 396,160 working feeds (19,599 added, 1,124 removed). More sources: Rule34Video, Erome, Analdin, TheGay and Shemalez joined the search-only tube sites (new shard); Eporner's performer list, 1,200 pages read in windows, feeds the cross-site performer pool. |
| 2026-12-18 | — (CI) | — | New source in the catalog: fediverse hashtag timelines on mastodon.social, mas.to, mstdn.jp, kinktroet.social and rubber.social. The hashtags are the app's own plus the tube sites' best 400 tag names. Only media its posters marked sensitive counts, and posts are compared by their original address, so one post reaching several servers isn't counted twice. Trial run: 19 of 24 passed. |
| 2026-12-18 | — (CI) | — | Catalog at 377,685 working feeds (17,935 added, 2,738 removed). The Derpibooru/Furbooru fix worked: 687 and 1,115 of their tags pass now (before: 0). Each build's update is 1.7 MB, down from 2.5 MB, even with more feeds added. RedGIFs: its creator directory (trending, up to 40 pages) now joins the tag list as "u:name" feeds, and checks are spaced 2.5 s apart (was 1.5 s) to rest less on rate limits. |
| 2026-12-18 | 7.21 (1039) | f4d6781 | Search folds -sses plurals too ("glasses" finds "glass", "kisses" finds "kiss"). Released, same signer. Cold start 1.4 s, catalog search median 53 ms, 0 crashes. |
| 2026-12-18 | — (CI) | — | Tubes shard: 8,000 lookups per site (was 5,000), because the XVideos and Pornhub performer windows were hitting the cap. Noted: the TXXX-network sites (HotMovs, Upornia, HDZog, VXXX, TubePornClassic) can't sort search results by date, so their first page is mostly years old and few of their searches pass the 30-day rule. Their newest uploads are also about three weeks old. Left as is: the rule stays strict. |
| 2026-12-18 | — (CI) | — | Smaller catalog updates: a re-check that changes nothing a phone would see (only the check time, streak or item count, or a small move in score or newest post) is no longer sent. Before, each build's update was about 2 MB because every re-checked feed went in. Background updates also skip mobile data when Data saver is on. |
| 2026-12-18 | 7.20 (1038) | 60c96ae | Fix: Derpibooru and Furbooru health checks read the best-scored page, which is mostly years old, so every one of their tags failed the 30-day rule ("anthro: newest item 772 days old"; 0 of 2,627 passed). Checks and catalog feeds now read newest first. Released, same signer. It also has the Data-saver rule for background updates. Emulator at 375,131 rows: catalog search median 36 ms, cold start 1.5 s, 0 crashes. |
| 2026-12-18 | — (CI) | build 00:53 UTC | First build with the four search shards, dated board posts and name-matched index performers: 353,846 working feeds (14,112 added, 13,931 removed), plus 21,285 unchecked (the YouPorn/HQPorner/SleazyNeasy searches joined). 160,710 checks per build, up from about 120,000. With real dates, yande.re and konachan long-tail tags with nothing new in 30 days no longer pass (0 of 6,656 new ones this run), and existing board feeds will face the same rule as their 3-day re-checks come due. So expect the total to dip, honestly, before the extra search shards make it up. |
| 2026-12-18 | 7.19 (1033) | fff5f86 | Faster multi-source search. Each source's results are merged quickly under the lock. The shown list (dedup, scene collapse, mixing) is built outside the lock, at most every 300 ms while sources are still answering, and a delayed refresh catches results that arrive in between. On the emulator "milf" took 16.5 s, partly because each source waited behind the others' list-building. Released, same signer. The timings now show each source's own answer time: the slow ones (Comics, Live cams, Coomer/Kemono at 10 s or more on the emulator's network) are slow at the source, not in the app. 0 crashes; cold start 1.5 s. |
| 2026-12-17 | — (CI + 7.18) | — | Sites that answer GitHub with HTTP 403 but work from phones (YouPorn, HQPorner, SleazyNeasy) are now in the catalog as unchecked searches for the 2,000 best tags, categories and performers from the other tube sites. On its first load the app checks each one, including that the results are actually about the name. Feeds that fail are taken out. Unchecked feeds aren't counted. |
| 2026-12-17 | 7.18 (1032) | a82b89f | Catalog updates: when the updates since your last sync add up to more than the full catalog, the app downloads the full catalog instead. The update list now records each file's size. Catalog browse and search hide feeds from sites that are blocked where you are, unless a proxy is set. Feeds GitHub couldn't check are labeled "not checked yet". Board posts from yande.re, konachan and Gelbooru now carry their dates, so the catalog's 30-day rule and the Fresh sort apply to them. The catalog builder ignores dates guessed from a post's place in a newest list. Tag and search pages (tap a tag, or open a followed search) keep only posts about what was asked for, and a site that answers with unrelated posts stops being asked for that page. Image boards and Philomena are trusted as they are, because their search is tag-based with aliases ("boobs" finds "breasts"). Search results now open with a "N feeds for "…"" row; tapping it opens the feed catalog on that search. Released, same signer. It also includes 7.17's changes and the "N feeds for …" row in Search. Emulator at 375,786 rows: cold start 1.6 s, catalog search median 44 ms, the name-ranking pool 272 ms at worst (in the background), first search page 140–253 ms, 0 crashes. |
| 2026-12-17 | — (CI) | afee5fd | The 34 tube search sites now run as four shards of 5,000 lookups each (before: two shards of 3,000). sleazyneasy.com dropped because it answers GitHub with HTTP 403. |
| 2026-12-17 | 7.17 (not published) | e0484bc | Catalog search shows its first page at once: the first matches in catalog order, ranked by name. The wider 400-match pool is ranked in the background and replaces the first page if you haven't scrolled. On the emulator the pool took 1.3 s for "anal"; searches with few matches have to collect all of them. The smoke test now logs the pool's time too. Smoke test passed, but publishing got HTTP 403 from GitHub (a passing glitch, seen once before with 7.8). Its changes ship in 7.18. |
| 2026-12-17 | — (CI) | 0edd444 | Catalog name-match uses whole words ("Ana" is not named in "banana"), with run-together tags counting for long names. Name searches get checked again under the new rule. |
| 2026-12-17 | — | — | Phone source check (from you): every source works except Reddit, which is resting because of its anonymous-reader limit, and Photo sets, which gets HTTP 410 from babesource.com (the site loads from GitHub, so probably a block for Nebraska; see 7.15). |
| 2026-12-17 | 7.16 (1020) | e797b00 | Relevant search. Search matches whole words only ("ass" no longer matches "class"), folds plurals and ignores filler words like "porn" and "video". A result counts as a match only when it has all the words (two thirds for 3+ word searches). Partial matches show only while real matches are few, and unrelated items only when nothing matches at all. Catalog search: whole words except the one being typed, and names that match exactly come first, then names that start with the query, contain it, or have all its words. Feed interest searches drop items unrelated to the interest, and stop asking a site that answers with unrelated videos. Also: a catalog feed GitHub couldn't check (Reddit, rule34) is checked on its first load on the phone. If it shows posts it is marked checked; if the site answers with nothing it is taken out of the catalog on that phone. Errors decide nothing. Released, same signer. Emulator at 366,231 rows: cold start 1.2 s, catalog search median 11 ms, 0 crashes. |
| 2026-12-17 | 7.15 (1017) | 045f63f | Phone source check (Lincoln, NE): Tube sites, RedGIFs, image boards, Coomer/Kemono, nhentai, comics, Derpibooru/Furbooru, Mastodon and Live cams all work. Reddit was resting after its anonymous rate limit (handled: it pauses and retries). Photo sets got HTTP 410 from babesource.com, which answers normally from elsewhere. A 410 page that names your state or region now counts as "blocked where you are", like 451, so the Sources row says that plainly. Released, same signer. Emulator at 343,291 rows: cold start 1.3 s, search median 21 ms, 0 crashes. |
| 2026-12-17 | — (CI) | run 50144118896 | Emulator installed the .xz catalog: 322,718 rows (307,434 working plus 15,284 unchecked). The download is 13.9 MB instead of 24.5 MB as .gz. Search index built in 10.1 s on the emulator; search median 34 ms, worst 105 ms; category page 26 ms. |
| 2026-12-17 | 7.14 (1015) | 2abebf1 | Smaller first download: the catalog also ships as .xz (16 MB dictionary), 12.1 MB instead of 21.3 MB as .gz at 261k feeds. The app tries .xz first and falls back to .gz. A unit test checks that the app reads the workflow's xz settings. |
| 2026-12-17 | — (CI) | — | **Milestone 4 reached: 261,028 working feeds from 53 sites** (18:17 UTC build). 7.13 on the emulator at 259,724 rows: cold start 1.5 s, search median 11 ms. |
| 2026-12-17 | — (CI) | 0653b96 build | First build with the name-match re-check: 48,109 of the checked name searches passed and 4,288 were removed. Catalog at 246,227 working feeds from 53 sites. |
| 2026-12-17 | 7.13 (1014) | fed4445 | Settings → Sources shows the installed catalog's size, every feed and the number of sites (for example "244,440 feeds from 55 sites"), not just the sources you have turned on. The Sources screen header shows the same. Released with the same signer. Emulator at 259,724 catalog rows: cold start 1.5 s, search median 11 ms (worst 20 ms), category page 7 ms, 0 crashes, 0 ANRs. |
| 2026-12-17 | — (CI) | 83c74af | Fix: name searches from before the name-match rule were carried over for 3 days without a re-check, so the 230,973 total included unchecked ones. They get checked again in the next build. Emulator at 169k feeds: cold start 1.8 s, search median 100 ms (worst 153 ms), category page 51 ms. |
| 2026-12-17 | — (CI) | 0f9e263, cb10c01 | Catalog at 153,930 working feeds from 51 sites after the 35 search-only tube sites joined. Name-match rule: a feed from a site's search counts only if 3 or more of its first 12 results, and at least a third of them, name the performer or term. Earlier name searches get checked again. Tube sites also search for each other's tags and categories. |
| 2026-12-17 | — (CI) | efd7d3e | Catalog: 35 more tube sites join through their own search, in two new shards: each looks up the performers that the other sites and the catalog already list. Performers found on one tube site are looked up on the others too, which added about 7,700 feeds in one build. |
| 2026-12-17 | 7.12 (1009) | 9535483 | Released. Emulator: search median 38 ms and worst 69 ms (was 983 ms worst), category page 7 ms, setup 5.5 s, 0 crashes, 0 ANRs. Same signer. Catalog at 108,079 working feeds. |
| 2026-12-17 | 7.11 | 0cc8d6e | Released 7.11 (versionCode 1003): same signer and app id, monkey 0/0, restore matched, cold start 1.4 s. First-install setup is now 5.8 s, down from 57 s. Search was still slow on the emulator just after install (lingerie 983 ms, anal 499 ms): too many matches collected before sorting. |
| 2026-12-17 | next release | dd7ae9e | Search streams matches in the index's own order (row order is score order) and stops at a page. Locally 1.6 ms → 0.2 ms. |
| 2026-12-17 | 7.11 | fab2d3a | Catalog layout 3. The emulator showed setup taking 57 s at 105k feeds (37 s of it splitting categories), so the category index now ships ready-built in a compact table: 1.6 MB extra in the download (9.5 MB at 108k feeds). The phone only builds the search index (about 9 s on the emulator). Category pages walk that table with no sorting. Drawn feeds no longer land in ethnicity categories because of their posts' tags. |
| 2026-12-17 | — (CI) | 36cc6c5 | Catalog: RedGIFs creators and tube channels found in each site's own feeds become feeds of their own; Gelbooru-engine tag lists are read one moving 120-page window per build. |
| 2026-12-17 | 7.10 | 08d6180 | Released 7.10 (versionCode 993): same signer and app id, monkey 0/0, restore matched, cold start 1.5 s. Emulator with about 103,000 catalog rows: search median 54 ms (worst 294), category page 123 ms, but the first-install index build took 69 s; that's being measured step by step to cut it. |
| 2026-12-17 | 7.10 | 74e4f56 | Emulator, with about 93,000 catalog rows: the category page takes 57 ms (was 735), search has a 98 ms median and 183 ms worst (was 118 and 313), and the index build takes 11.7 s (was about 30 s at a third of the size). |
| 2026-12-17 | — (CI) | 7c19e7f | The CI emulator gets 4 GB of RAM and a bigger disk (it died mid-run with the big catalog), stops at once if it's gone, and has a 75-minute limit. Catalog at 79,909 working feeds. |
| 2026-12-17 | — (CI) | d90448f+ | Catalog builds now run back to back (each one starts the next as it finishes; GitHub's hourly schedule wasn't firing). Set the repository variable CATALOG_LOOP to "off" to stop them. Pornhub categories added, and Pornhub performers go to 200 pages. |
| 2026-12-17 | 7.9 | 979d112 | Released 7.9 (versionCode 978): same signer and app id, monkey 0/0, restore matched, cold start 1.2 s. At 34k feeds the emulator measured index build 28–32 s, search median 118 ms (worst 313 ms) and a category page at 735 ms, which is too slow at this size; fixed in the next row. |
| 2026-12-17 | 7.10 | 6b760a8 | Catalog speed at scale: the category index is built in SQL with its indexes made afterwards (locally 3.0 s → 1.2 s for 417k rows), category pages walk the (cat, score) index (locally under 1 ms), and search reads matches in score order. |
| 2026-12-17 | — (CI) | a601736 | Catalog: 60,204 working feeds from 18 sites (plus 7,333 unchecked). Milestone 3 passed. Download 5.6 MB; delta chain live. |
| 2026-12-17 | 7.9 | 284a21e | Caught by the emulator before release: after downloading the smaller catalog, search found nothing (the full-text index was never built, because checking it read through to the feeds). The index is now always rebuilt after a full download. |
| 2026-12-17 | 7.9 | a84df11 | Faster feed updates: the catalog is rebuilt hourly, and every build is published as a link in a chain of small deltas. The app applies the chain from its own version on every open (at most every 5 minutes) and hourly in the background on any connection; a whole new catalog downloads only on unmetered connections. |
| 2026-12-17 | — (CI) | a601736 | Catalog builder: the time budget now holds (queued checks used to ignore it, so a shard could run for hours). Latest build: 30,561 working feeds from 15 sites, plus 3,428 unchecked (Reddit, rule34.xxx). |
| 2026-12-17 | 7.8 | 0349f4b | Released 7.8 (versionCode 967): same signer and app id, monkey 0/0, restore matched. The first publish attempt got a temporary GitHub 403; the next run published it. |
| 2026-12-17 | — (CI) | 24a2177 | Catalog: 25,160 working feeds from 10 sites in 20 minutes. Added the Gelbooru-engine boards (gelbooru, tbib, xbooru, realbooru, hypnohub); Konachan works again. Milestone 2 passed. |
| 2026-12-17 | 7.9 | dfbe256 | Catalog download about 6× smaller (2.1 MB instead of 13.3 MB for 25,000 feeds): the file carries only the feeds, and the phone builds the search and category indexes after downloading. 7.8 keeps getting the first layout. |
| 2026-12-16 | 7.9 | 26900b4 | A catalog feed page keeps its name after the app is restarted. |
| 2026-12-16 | 7.8 | 98c8e56 | Feeds milestone 1 passed on the emulator: the catalog installed (1,126 feeds, 107 KB download), search median 3 ms and worst 13 ms, category page 23 ms, a catalog feed opened, cold start 1.1 s, monkey 0 crashes / 0 ANRs. |
| 2026-12-16 | 7.8 | b48d5c2 | e621 posts load again: its API now answers a bare list with "files" groups and flat tags (tested on a real answer). |
| 2026-12-16 | 7.8 | 298c914 | The main feed shows the catalog's first download as a small pill. |
| 2026-12-16 | — (CI) | 8daa8c1 | Feed catalog builder and its workflow: first build published 1,104 health-checked feeds (Danbooru 370, aibooru 369, yande.re 365) in 9 minutes. |
| 2026-12-16 | 7.8 | fc1f1b4 | App side of the catalog: download with progress, background deltas on Wi-Fi, Browse (category → subcategory → feed), search, popular/fresh/reliable sort, follow/mute/hide per feed or source, catalog feeds open as their own page, For You draws catalog feeds. |
| 2026-12-16 | 7.8 | 08c4cc4 | Content rules narrowed to real harm only, as asked: kink, fantasy and role-play categories (forced, rough, spy, voyeur, sleeping…) and all drawn content stay. What's blocked: minors (real or depicted), hidden-camera footage, revenge porn, leaks and deepfakes of real people, actual assault footage, and bestiality with real animals. Coomer is a default source again. |
| 2026-12-16 | 7.8 | dd1df5d | Hard content rules: posts, searches and built-in or saved feeds that refer to real assault, hidden cameras or other non-consensual filming, or bestiality are dropped everywhere (alongside the existing minors filter). A blocked search returns nothing. |
| 2026-12-16 | — (CI only) | 9450b31 | Scroll trace, second run: detaching the player costs 0.6 ms (ruled out); the app's own work per frame is a median of 0.4 ms, with 1 of 667 frames over budget. The jank CI measures is the emulator's software drawing. Closed. |
| 2026-12-16 | — (CI only) | 9450b31 | Scroll trace analysed: the jank CI measures comes from the emulator drawing in software. The app's own work per frame is a median of 0.3 ms. The report now shows that figure separately. |
| 2026-12-16 | — (CI only) | 117c768 | Scroll smoothness reading is reliable: CI skips the first-run topic picker before swiping (it was covering the feed). Two runs measured 628 and 363 frames. CI also traces the swipes with Perfetto now. |
| 2026-12-16 | 7.7 | 3019f5b | Released 7.7 (versionCode 934): same signer, app id dev.pfeed.debug, monkey 0 crashes / 0 ANRs, process-death restore matched. |
| 2026-12-16 | 7.7 | 2399e08 | Tablet audit (new tablet_* CI screenshots at 800 dp): the calculator lock's keypad ran off the bottom of wide screens and now fits; settings, sources, taste, blocked, network, age gate and the topic picker are capped at 640 dp and centred; library grids add columns on wide screens instead of three giant tiles. Phones unchanged. |
| 2026-12-16 | — (CI only) | 9874474 | Scroll smoothness is now measured: janky frames and frame-time percentiles over 6 feed swipes on the release build, in every run summary (the old reading came after the monkey and was always blank). |
| 2026-12-16 | 7.7 | c54e881 | Corner radii: every rounded corner now uses one of six sizes (3, 6, 10, 14, 20, 28 dp) or a round-ended bar, instead of 14 different values. |
| 2026-12-16 | 7.7 | 656e302 | Photo sets: a slow BabeSource fails in 10 s with "slow right now" instead of a 30 s timeout; sets get 12 s to open and the ones that did are shown. Emulator check pending (two runs without a 30 s timeout). |
| 2026-12-16 | 7.7 | d7df6ef | Check sources says "Resting" at once for a source that's already rate-limited (Reddit), instead of waiting 30 s. Checked on the emulator: Reddit now reports "Resting" in 1 ms (was 17.8 s). |
| 2026-12-16 | — | — | Closed the "rare crash while drawing" watch: not seen in the 10 emulator runs since 7.4's first release run. |
| 2026-12-16 | 7.6 | 31bf02c | Search in Settings: jumps to the row, opens folded options. |
| 2026-12-16 | 7.6 | 31bf02c | Large text (200%): tab labels fit, feed bar grows, Library and search rows wrap, Wall title keeps its room. CI screenshots every screen at 200% too. |
| 2026-12-16 | 7.5 | e1007d7 | For You keeps looking for a third taste once two are found (three-taste users: 73% → 79% of their tastes served; repeats of one theme down 9%). |
| 2026-12-16 | 7.5 | e1007d7 | For You looks around at the full rate once every taste you had has gone sour (follows a change of taste sooner). |
| 2026-12-16 | 7.5 | e1007d7 | Recommendation benchmark with repetition metrics (`-Preco.bench=true`). |
| 2026-12-16 | 7.4 | d3109f1 | Check sources lists each tube site from the phone ("N of 49 work here", what fails and why), in Copy report and Diagnostics. |
| 2026-12-16 | 7.3 | bcf4491 | Parsers scan each page once (Kotlin's findAll copied the whole page per match on Android): search ~380–440 MB on the emulator (was 500–555), searches and the first batch faster. |
| 2026-12-16 | 7.3 | bcf4491 | Live cam sites fetched in parallel (health check 1.2 s, was 2.7 s). |
| 2026-12-16 | 7.3 | bcf4491 | Health report names state age-verification walls, and shows what xHamster's player offers when a video won't play directly. |
| 2026-12-16 | 7.2 | cb6b7a0 | Web pages are parsed off the main thread everywhere a screen asks a source directly (fixes a freeze/ANR caught by the monkey test). |
| 2026-12-16 | 7.2 | cb6b7a0 | Process-death restore checked on the emulator each run (CI summary: same post). |
| 2026-12-16 | 7.2 | cb6b7a0 | Photo-set search returns what opened in time when BabeSource is slow, instead of nothing. |
| 2026-12-16 | 7.2 | cb6b7a0 | CI reports the time to the first batch of fresh posts (baseline: For You 10.1 s, Latest 4.0 s on the emulator). |
| 2026-12-16 | 7.1 | 354e742 | Search no longer waits on a rate-limited Reddit (answers from fetched posts at once; rests Reddit after a 429). |
| 2026-12-16 | 7.1 | 354e742 | Diagnostics path tested on the emulator: a logged problem reaches the report (links cut to their site) and shows in Settings → Help → Diagnostics. |
| 2026-12-16 | 7.1 | 354e742 | Every CI run's summary page lists each source and tube site as the emulator found them live. |
| 2026-12-16 | 7.0 | (merge of rebuild) | Rebuilt shell: feed and viewer lists survive process death, diagnostics log, database v2 with tested migration, quiet Offline mark, folded hold menu and playback settings, one-at-a-time tips, tabs that fit, faster CI. |
