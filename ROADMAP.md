# Roadmap

The single source of truth for what's being worked on. Rank: broken → unreliable → unfinished → ugly → missing. Cycle-by-cycle history with measurements: [docs/CYCLES.md](docs/CYCLES.md). Live source health: the summary page of the latest CI run.

## Now

**Feed scroll: the app's own spikes.** The first trace (6 swipes, release build) shows the long frames are the main thread waiting on the emulator's software GPU (postAndWait 103 ms at worst), not app work. The app's own work per frame is small: median 0.3 ms, 90th percentile 1.4 ms. Only 4 of 600 frames go over 16.7 ms: up to 31 ms in Compose:onForgotten when the page two away is removed mid-swipe, most likely detaching its player from the video surface, which waits for the decoder. Trace sections now name that step. *Done when:* the next trace confirms or rules out the detach, and if it's confirmed, the spike is moved out of the swipe or gone.

## Backlog

1. **Unfinished — xHamster plays only in its own player.** Its stream links use a protection scheme the app won't reverse-engineer (see docs/CYCLES.md, cycle 3). Nothing to do unless xHamster changes again; kept here so it's re-checked each audit.

## Waiting on the user

- **Check sources from the phone.** GitHub's servers are blocked by HQPorner, get xHamster's age-verification wall in some states, and are rate-limited by Reddit. Only the phone shows what works where you are. Needs: Settings → Sources → Check sources → Copy report, pasted into the chat.
- **Private signing key.** The installed app is signed with a key whose file and password are public in this repo. A new key can't be undone and needs one reinstall (back up in the app, install, restore). Needs: your go-ahead.
- **Repository visibility.** The repo is public under your name; making it private can't be undone casually and needs a read-only update token so the updater keeps working. Needs: your decision, and the token if private.
- **OAuth "API source".** The generic OAuth source adapter only appears when six signing secrets are set in the repo. Needs: the client ID/secret of a service you want, or the go-ahead to remove the dead adapter.
- **Coomer/Kemono.** These mirror creators' paid posts without consent. Needs: your call on whether they stay on by default.

## Done

| Date | Version | Commit | Change |
|---|---|---|---|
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
