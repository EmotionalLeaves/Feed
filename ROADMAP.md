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

## Now (cycle 1 → 7.1)

1. **xHamster lists nothing.** Stop asking for the mobile layout; the full page carries the list as JSON the parser already reads. *Done when:* the emulator's live check says "xHamster: N videos, plays directly".
2. **Analdin returns 404.** Send it the browser headers the other blocked tubes get. *Done when:* the emulator's live check says "Analdin: N videos, plays directly".
3. **Search waits 14 s on a rate-limited Reddit.** A source already known to be resting answers from what it has at once. *Done when:* a unit test shows a resting Reddit search returns without a network call, and emulator search timings show Reddit under 1 s while it's resting.
4. **Diagnostics checked end to end on a device.** *Done when:* the emulator test writes a problem, finds it in the report, and opens Settings → Help → Diagnostics.
5. **Scraper health visible at a glance every cycle.** The emulator job writes a table of every source and tube site (works / fails and why) to the run's summary page. *Done when:* the summary page of a CI run shows the table.

## Next

- HQPorner: confirm on the phone (Settings → Sources → Check sources). If it's blocked there too, try its other mirror, and if that fails, turn it off by default with a note instead of letting it fail silently.
- Reddit from the phone: confirm via Check sources. If it's rate-limited there too, lower Reddit's request rate for the main feed.
- Process-death restore checked on a device: an emulator test that kills the app process in the background, reopens it, and lands on the same post.
- Feed start time: For You took 32 s on the emulator to gather 60 posts. Profile which sources hold up the first batch and stop waiting on the slow ones.

## Later

- Rotate to a private signing key (needs one reinstall with backup/restore; your call).
- A settings search box.
- Coomer/Kemono default (your call: it mirrors paid posts without the creators' consent).

## Done

| Date | Version | Item |
|---|---|---|
| 2026-12-16 | 7.0 | Rebuilt shell: feed and viewer lists survive process death, diagnostics log, database v2 with tested migration, quiet Offline mark, folded hold menu and playback settings, one-at-a-time tips, tabs that fit, faster CI. |
