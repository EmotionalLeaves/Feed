# Roadmap

How this works: each cycle audits what's on `main`, ships 3–6 items as one release, and logs them under Done. Ranking: broken things → reliability → core experience → polish → new features.

## Audit, cycle 1 (16 Dec 2026, on 7.0)

- CI on `main` green; release v7.0 has `PrivateFeed-7.0.apk`, versionCode 881 (> 875 for 6.30), same signer as 6.30, same app id `dev.pfeed.debug`.
- Emulator: 14/14 tests, monkey 6,000 events with 0 crashes and 0 ANRs, cold start 1.66 s, heap settles at ~20–40 MB Java after the run.
- Live source check from the emulator (real network): every source family answers except Reddit (429 from GitHub's network). 46 of 49 tube sites list and play. Broken: **xHamster** (34 KB page, no list), **Analdin** (HTTP 404), **HQPorner** (HTTP 403).
- The same xHamster and Analdin pages fetched from the same runner with a browser's headers are complete and parse with the current code (23 and 100 videos). So the markup hasn't changed: what the app sends has stopped working. The app asks xHamster for its mobile layout (`xh_mobile_ver=1`) and sends Analdin a non-browser User-Agent.
- HQPorner answers 403 to every request from GitHub's network, browser headers included (bot protection). It can't be checked from CI.
- Search on the emulator always took ~15 s to finish because it waited the full 14 s budget on Reddit, even while Reddit was already known to be rate-limiting.
- Diagnostics: the log and dialog compile and unit tests pass, but nothing on a device checks the path end to end.
- No crash reports or feedback from the phone since 7.0.

## Now (cycle 8)

Set by cycle 8's audit.

## Cycle 7 outcome (7.6): design pass

Owner's pick: design pass. Audit of 7.5: CI on `main` failed once while downloading the emulator image (GitHub-side, not the app); 7.5 stayed the latest release.

1. **See the app at 200% text size.** CI now takes every design screenshot a second time at system font scale 2.0 (`large_*`). ✅ The first set showed: bottom tab labels pushed below the bar, feed tabs clipped top and bottom, Library tabs running together, "5 posts" and "Followi/ng" broken across lines by buttons beside them, the Wall title squeezed by its hint, and the tip pill's counter crushed.
2. **Fix what it showed.** ✅
   - Bottom tab labels and their line height grow only to 1.3× (fixed-height bar; TalkBack still reads each tab).
   - The feed's top bar grows with its text instead of clipping.
   - Library tabs and the Settings counts use labels capped at 1.3×, on one line.
   - The rows with a count and buttons (Library lists, search results) wrap: buttons move to a line of their own.
   - The Wall title keeps its room; the hint shortens with "…".
   - The tip pill's text takes what's left, so "1/5" stays readable.
   Checked on run 0b72677's `large_*` screenshots; all emulator tests pass at normal size.
3. **Search in Settings.** A search button in the header swaps the section chips for a field; matches (title and description, every word, best first) show on a card over the page, with their section; tapping one scrolls to the row and makes it glow. Folded options open while searching, so "Smart volume" is found. ✅ Ranking unit-tested; emulator test types "smart vol", taps the result, lands on the row. Found and fixed on the way: rows re-registered on every layout pass, which kept the results redrawing forever (the emulator caught it as "Compose busy").
4. **Consistency check.** One icon set throughout (filled; outlined only for unselected tabs, by design). Corner radii use 14 different values; tidying them into tokens is cosmetic churn without a visible problem, so it's in Later.

## Cycle 6 outcome: player (no release; tooling only)

Audit of 7.5: CI green on `main`; v7.5 has `PrivateFeed-7.5.apk`, versionCode 905 (> 902), same signer; monkey 0/0; process death restored the same post.

1. **Measure how fast a video starts.** Each video logs the time from being on screen to its first frame (0 when it was ready ahead), on the CI summary. ✅ Runs b10e1fe and 7618969: 25 videos, 22 ready ahead (0 ms), the rest 0.45–1.3 s. Median 0 ms. Preloading already does its job; there's no start-up delay worth chasing on a normal connection.
2. **Measure it on a slow connection.** Tried: CI throttled the emulator to EDGE and swiped 8 posts. One run showed 3 videos starting, the next showed no page changes at all during the throttled pass (the swipes didn't reach the feed), so the measurement wasn't reliable and was taken out of CI. Not done: a weak-connection check needs a real phone or a sturdier harness.
3. **Act on the numbers.** Nothing to act on: item 1 shows fast starts, and item 2 gave no trustworthy data.

## Cycle 5 outcome (7.5): recommendations

Audit of 7.4: CI green on `main`; v7.4 has `PrivateFeed-7.4.apk`, versionCode 902 (> 896), same signer. Release run: monkey 0 ANRs, process death restored the same post, Check sources on screen "47 of 49 work here". Live failures: HQPorner 403, Reddit and Photo sets timed out at 30 s in the health check. No feedback from the phone since the last cycle; the owner re-sent the loop instructions without picking a direction, so this cycle takes the recommended one (recommendations).

Measured with `RecoBenchmark` (the simulated world and people the engine was tuned with; 40 fixed seeds; run with `-Preco.bench=true -Preco.seeds=40`). Baseline, the engine as of 7.4:

| User | Hits early / mid / late | Enjoyment | Tastes found* | Same-theme repeats** |
|---|---|---|---|---|
| One taste | 0.374 / 0.835 / 0.942 | 0.581 | 1.00 | 4.52 |
| Three tastes | 0.652 / 0.924 / 0.949 | 0.691 | 0.73 | 2.59 |
| Six tastes | 0.751 / 0.954 / 0.960 | 0.664 | 0.61 | 1.63 |
| Taste changes at batch 12 | after: 0.163 (b13–16), 0.634 (b17–22) | | | |

\* share of a person's tastes that reach 5% of the late feed. \*\* of the previous 6 posts, how many were the same theme.

1. **A benchmark for For You.** Repetition metrics in the simulation (same-theme run, creator repeats) and a benchmark that prints all of the above. *Done when:* it runs in the unit suite on request and its numbers are recorded here. ✅
2. **Keep looking for a third taste.** Once two tastes are found, exploration stays up for a 20-look budget of its own (it fell straight back to the base rate, so a third taste was often never found). *Done when:* three-taste users find more of their tastes without lower enjoyment. ✅ Three tastes: found 0.73 → 0.79, same-theme repeats 2.59 → 2.35, enjoyment 0.691 → 0.692, late hits 0.949 → 0.945. Six tastes: found 0.61 → 0.66, repeats 1.63 → 1.50, enjoyment 0.664 → 0.663, late hits 0.960 → 0.950. A unit test holds the three-taste result at ≥ 0.77.
3. **Look around at the full rate when every taste has gone sour.** The look-around budget used up finding the old taste kept exploration low after you stopped liking it. *Done when:* a change of taste is followed sooner. ✅ After a change: 0.163 → 0.178 (batches 13–16), 0.634 → 0.670 (batches 17–22); one taste, mid hits 0.835 → 0.849.
- Checked on run fb8aee3: all emulator tests green, monkey 0 crashes / 0 ANRs, process death restored the same post.

## Cycle 4 outcome (7.4)

Audit: the open problems (xHamster, Analdin, HQPorner, Reddit) all depend on the network the app runs on, and GitHub's runners sit in states with age-verification laws or behind blocks. The phone is the only place to check them, and today Check sources there only says "Tube sites: working" for all 49 at once.

1. **Check sources lists each tube site from the phone.** After the check: "Tube sites: N of 49 work here", the ones that don't with what went wrong, in Copy report, and in Diagnostics. *Done when:* the emulator test runs Check sources and finds the per-site line on screen. ✅ (run 8f14e39: "Tube sites: 48 of 49 work here")
- Also: the CI process-death check now kills the app with `kill -9`. On 7.3's release run, `am kill` had left the app alive, so nothing needed restoring; the app itself was fine. Since the change: killed, restored the same post.

## Cycle 3 outcome (7.3)

Audit of 7.2: CI green on `main`; v7.2 has `PrivateFeed-7.2.apk`, versionCode 889 (> 885), same signer. Release run: monkey 0 ANRs, process death restored the same post. Live check: Analdin answered on one run and 404'd on another; xHamster's small page turned out to be **Virginia's age-verification wall** (GitHub's runners are in Virginia), not a broken parser; on a run where it listed, its videos played only in the site's embed, not directly. HQPorner 403 on every run. Search peaked at 500–555 MB PSS on the emulator.

1. **Regex scanning copied the whole page per match.** On Android, Kotlin's `findAll` makes a new matcher for each match, and each one copies the page into native memory (the ANR stack showed it). Replaced in every parser with a one-pass `scan`. *Done when:* parser tests pass and two emulator runs show search under 450 MB PSS with tube search faster than before. *First run:* 438 MB (native 171 MB, was 207–272); searches 8.3 / 8.3 / 15.2 s (were 11.6–22.9 s); For You first batch 5.7 s (was 9.2–10.1 s). *Second run:* 399 MB (native 111 MB); searches 10.1 / 6.9 / 15.9 s; first batch 4.8 s. ✅
2. **xHamster videos play only in the embed.** The health report now lists what xHamster's player offers (source kinds, qualities, the shape of each value), without links. *Outcome:* since December 2026 the stream values are ~270 characters of base64url whose first byte (173) is none of the old cipher's generators. A test decode as the old cipher came out as noise. It's a new scheme the site's own player decodes, and the app won't reverse-engineer a site's deliberate protection. xHamster videos keep playing in the site's embedded player (sound, seeking and full screen work there; the app's own player features like smart volume, loops and clips don't). Closed as recorded.
3. **Age-verification walls named honestly.** The health report says when a site shows a state age-verification wall instead of calling it broken. The app doesn't try to get around such walls. *Done when:* a run served the wall reports it that way. ✅ (run e129cd1: "asks for age verification in Texas (a state law)")
4. **Live cams search** timed out once (11–14 s). The three cam sites are now fetched in parallel. *Done when:* two runs without it. ✅ (runs 5930bb5 and e129cd1: no Live cams timeout; health check 1.2 s, was 2.7 s)

## Cycle 2 outcome (7.2)

Audit of 7.1: CI green on `main`; v7.1 has `PrivateFeed-7.1.apk`, versionCode 885 (> 881), same signer. The candidate run before release had one ANR during the 6,000-event monkey (event 168, emulator offline, CPU load 6.2 on 2 cores); the release run had none. No stack was captured, so the cause is unknown.

1. **Find the cause of the monkey ANR.** CI pulls the ANR trace's main-thread stack after monkey. *Done when:* either a captured stack points to app code and that code is fixed, or three runs in a row show 0 ANRs with traces being collected (that is, it was emulator load).
   - *Found (run on 2365c54, retraced with the R8 mapping):* the main thread was parsing a Pornhub search page (`TubeSite.Pornhub.parseList` ← `TubeAdapter.listOnce`) for the "longer / sharper copy" lookup, which ran in `viewModelScope` (main thread). This dates back before 7.0. The same pattern was in Discover's rows, stream resolving (feed, live grids, "clip them all"), live checks, Reddit comments and Settings' source check and search. All of them now run on a background dispatcher.
2. **Process-death restore checked on a device.** *Done when:* the CI summary shows "Process death: ✅ restored: same post".
3. **Photo-set search keeps partial results when BabeSource is slow** (listing 6 s, galleries 6 s, then whatever has opened). *Done when:* emulator search no longer reports "Photo sets: didn't answer in time" while it returns photo results, or reports it with photo results still present.
4. **Time to the first fresh batch** reported on the CI summary. *Done when:* the summary shows it.

- **Checked on run f41ef4c:** monkey 0 ANRs, 0 crashes; process death "kept = restored" (same post); search had no Photo sets timeout; first batch of fresh posts: For You 12 posts in 10.1 s, Latest 12 in 4.0 s (emulator).

## Cycle 1 outcome (7.1)

- **Shipped:** Reddit search skip while rate-limited (emulator: Reddit search 5–218 ms instead of 12–15 s), diagnostics checked end to end on the emulator, live source table on every CI run's summary page.
- **Not fixed, reverted:** xHamster and Analdin. With the app's own requests, GitHub's network gets a bot-check page from both (xHamster: a 34 KB script-only page; Analdin: 404, then 503 with browser headers), while a plain fetch from the same runner gets the full page. That points to bot protection that judges the client, not changed markup, and nothing about it can be proven from CI. The header changes were reverted so the phone keeps exactly what worked before.

## Next

0. **Rare crash while drawing (watch).** 7.4's first release run: the app crashed in `designScreenshots` with Compose's "performMeasureAndLayout called during measure layout", from a normal frame draw. No earlier exception in the log; the same commit passed on the working branch, and this test passed in about a dozen runs before. That usually means an earlier exception during a layout pass left Compose's layout flag set. *Done when:* it either doesn't recur in the next five runs, or a recurrence comes with the screen and step it happened on (the test logs each screenshot step) and the cause is fixed.
1. **xHamster, Analdin, HQPorner on the phone.** CI's network is blocked by all three; the phone's may not be. Check them with Settings → Sources → Check sources or the Diagnostics log. *Done when:* a phone result is known for each; any still failing on the phone gets a real fix or is switched off by default with a note in Sources.
2. **Reddit from the phone.** Confirm via Check sources. If it's rate-limited there too, lower Reddit's request rate for the main feed.

## Later

- Rotate to a private signing key (needs one reinstall with backup/restore; your call).
- A settings search box.
- Corner radius tokens (14 distinct values today: 1–28 dp).
- Coomer/Kemono default (your call: it mirrors paid posts without the creators' consent).

## Done

| Date | Version | Item |
|---|---|---|
| 2026-12-17 | 7.6 | Search in Settings: jumps to the row, opens folded options. |
| 2026-12-17 | 7.6 | Large text (200%): tab labels fit, feed bar grows, Library and search rows wrap, Wall title keeps its room. CI screenshots every screen at 200% too. |
| 2026-12-16 | 7.5 | For You keeps looking for a third taste once two are found (three-taste users: 73% → 79% of their tastes served; repeats of one theme down 9%). |
| 2026-12-16 | 7.5 | For You looks around at the full rate once every taste you had has gone sour (follows a change of taste sooner). |
| 2026-12-16 | 7.5 | Recommendation benchmark with repetition metrics (`-Preco.bench=true`). |
| 2026-12-16 | 7.4 | Check sources lists each tube site from the phone ("N of 49 work here", what fails and why), in Copy report and Diagnostics. |
| 2026-12-16 | 7.3 | Parsers scan each page once (Kotlin's findAll copied the whole page per match on Android): search ~380–440 MB on the emulator (was 500–555), searches and the first batch faster. |
| 2026-12-16 | 7.3 | Live cam sites fetched in parallel (health check 1.2 s, was 2.7 s). |
| 2026-12-16 | 7.3 | Health report names state age-verification walls, and shows what xHamster's player offers when a video won't play directly. |
| 2026-12-16 | 7.2 | Web pages are parsed off the main thread everywhere a screen asks a source directly (fixes a freeze/ANR caught by the monkey test). |
| 2026-12-16 | 7.2 | Process-death restore checked on the emulator each run (CI summary: same post). |
| 2026-12-16 | 7.2 | Photo-set search returns what opened in time when BabeSource is slow, instead of nothing. |
| 2026-12-16 | 7.2 | CI reports the time to the first batch of fresh posts (baseline: For You 10.1 s, Latest 4.0 s on the emulator). |
| 2026-12-16 | 7.1 | Search no longer waits on a rate-limited Reddit (answers from fetched posts at once; rests Reddit after a 429). |
| 2026-12-16 | 7.1 | Diagnostics path tested on the emulator: a logged problem reaches the report (links cut to their site) and shows in Settings → Help → Diagnostics. |
| 2026-12-16 | 7.1 | Every CI run's summary page lists each source and tube site as the emulator found them live. |
| 2026-12-16 | 7.0 | Rebuilt shell: feed and viewer lists survive process death, diagnostics log, database v2 with tested migration, quiet Offline mark, folded hold menu and playback settings, one-at-a-time tips, tabs that fit, faster CI. |
