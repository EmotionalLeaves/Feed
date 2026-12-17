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
**Latest catalog build (2026-12-17 01:59 UTC): 1,104 working feeds from 3 sites.** 1,104 added, 0 removed, 1,600 checked this run (1,104 passed), 9 min. Next milestone: 10,000.

| Site | Feeds |
|---|---|
| danbooru.donmai.us | 370 |
| aibooru.online | 369 |
| yande.re | 365 |

| Category | Feeds |
|---|---|
| Acts | 616 |
| Positions | 8 |
| Bodies | 1,060 |
| People | 20 |
| Looks | 448 |
| Kink & fetish | 89 |
| Outfits | 474 |
| Drawn, 3D & AI | 1,104 |
| Formats | 334 |
| Creators | 0 |

Broken in the latest run: e6ai.net (its index answered nothing); konachan.com (its index answered nothing)
<!-- catalog:end -->

Content rules (narrow; every false positive is a bug), in the builder (a feed only when its own name is one of these), on items and in search: minors, real or depicted; real non-consent (hidden-camera footage, revenge porn, leaked or stolen intimate content, deepfakes of real people); actual assault footage; bestiality with real animals. Fiction, drawn, AI, role-play, kink and fetish content stays, whatever the category is called. The lists only grow in specificity, and a test pins every entry (`HardRules`, `MinorsFilter`).

## Now

**Feeds milestone 1, step 1: the catalog builder.** A JVM runner over the app's own adapters (so a feed that passes in the builder works in the app). It discovers feeds from each source's own indexes (tag APIs with post counts, category pages), health-checks each one with the app's adapter (it loads, has items, newest item within 30 days), drops duplicates (same first items under another name), drops feeds whose own name is a real-harm kind, maps each feed to the shared categories and scores it. Output: a compressed SQLite catalog plus a delta, published as a release asset by a scheduled workflow, with a report in the job summary. *Done when:* a CI run publishes a catalog with 1,000 or more working feeds and its report.

## Backlog

1. **Feeds M1, step 2: the app side.** Download the catalog on first launch (with progress) and apply deltas in the background (WorkManager, Wi-Fi by default); keep working offline. Catalog in its own Room database with full-text search, paged everywhere. Browse by category → subcategory → feed; global search; sort by popular, fresh or reliable. Follow, hide or mute any feed or whole source (stored in the encrypted database, so it survives catalog updates). *Done when:* a fresh install downloads the CI catalog, browsing and search work on the emulator, and search answers in under 300 ms.
2. **Feeds M1, step 3: For You draws from the catalog.** Adapters take their entries from a taste-weighted selection of catalog feeds instead of fixed lists; feeds from a source that's down are left out and come back when it recovers. *Done when:* the reco simulation is no worse, and a live emulator run serves posts from catalog feeds.
3. **Feeds M1, step 4: release at 1,000 feeds** after the milestone checks: cold start under about 2 s with the catalog loaded, smooth category and search scrolling, search under 300 ms, catalog download a reasonable size.
4. **Feeds M2–M4: 10,000 → 50,000 → 250,000.** Add sources one at a time (tube categories, tags, performers and channels; more boards; RedGIFs niches and creators; Mastodon hashtags; Philomena; comics), with the builder's health checks spread over scheduled shards. Re-check app speed at each milestone.
5. **Unfinished — xHamster plays only in its own player.** Its stream links use a protection scheme the app won't reverse-engineer (see docs/CYCLES.md, cycle 3). Nothing to do unless xHamster changes again; kept here so it's re-checked each audit.

## Waiting on the user

- **Check sources from the phone.** GitHub's servers are blocked by HQPorner, get xHamster's age-verification wall in some states, and are rate-limited by Reddit. Only the phone shows what works where you are. Needs: Settings → Sources → Check sources → Copy report, pasted into the chat.
- **Private signing key.** The installed app is signed with a key whose file and password are public in this repo. A new key can't be undone and needs one reinstall (back up in the app, install, restore). Needs: your go-ahead.
- **Repository visibility.** The repo is public under your name; making it private can't be undone casually and needs a read-only update token so the updater keeps working. Needs: your decision, and the token if private.
- **OAuth "API source".** The generic OAuth source adapter only appears when six signing secrets are set in the repo. Needs: the client ID/secret of a service you want, or the go-ahead to remove the dead adapter.
- **Coomer/Kemono.** These mirror creators' paid posts without consent. Needs: your call on whether they stay on by default.

## Done

| Date | Version | Commit | Change |
|---|---|---|---|
| 2026-12-16 | next release | 08c4cc4 | Content rules narrowed to real harm only, as asked: kink, fantasy and role-play categories (forced, rough, spy, voyeur, sleeping…) and all drawn content stay. What's blocked: minors (real or depicted), hidden-camera footage, revenge porn, leaks and deepfakes of real people, actual assault footage, and bestiality with real animals. Coomer is a default source again. |
| 2026-12-16 | next release | dd1df5d | Hard content rules: posts, searches and built-in or saved feeds that refer to real assault, hidden cameras or other non-consensual filming, or bestiality are dropped everywhere (alongside the existing minors filter). A blocked search returns nothing. |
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
