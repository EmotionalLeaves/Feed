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

## Now (cycle 2 → 7.2)

To be set by cycle 2's audit (see Next for the ranked candidates).

## Cycle 1 outcome (7.1)

- **Shipped:** Reddit search skip while rate-limited (emulator: Reddit search 5–218 ms instead of 12–15 s), diagnostics checked end to end on the emulator, live source table on every CI run's summary page.
- **Not fixed, reverted:** xHamster and Analdin. With the app's own requests, GitHub's network gets a bot-check page from both (xHamster: a 34 KB script-only page; Analdin: 404, then 503 with browser headers), while a plain fetch from the same runner gets the full page. That points to bot protection that judges the client, not changed markup, and nothing about it can be proven from CI. The header changes were reverted so the phone keeps exactly what worked before.

## Next

1. **xHamster, Analdin, HQPorner on the phone.** CI's network is blocked by all three; the phone's may not be. Check them with Settings → Sources → Check sources or the Diagnostics log. *Done when:* a phone result is known for each; any still failing on the phone gets a real fix or is switched off by default with a note in Sources.
2. **Photo sets (BabeSource) timed out** in cycle 1's emulator run after answering in 163 ms the run before. *Done when:* two emulator runs in a row answer, or its timeout and retry are tuned so a slow answer doesn't fail search.
3. **Process-death restore checked on a device.** The CI script installs the optimized APK, swipes a few posts, kills the process in the background, reopens, and checks the app logs that it restored the same post. *Done when:* the CI summary shows "restored: same post".
4. **Reddit from the phone.** Confirm via Check sources. If it's rate-limited there too, lower Reddit's request rate for the main feed.
5. **Time to the first batch of fresh posts** measured per run (the emulator gathered 60 For You posts in 32 s). *Done when:* the CI summary reports it, so later changes can be judged against it.

## Later

- Rotate to a private signing key (needs one reinstall with backup/restore; your call).
- A settings search box.
- Coomer/Kemono default (your call: it mirrors paid posts without the creators' consent).

## Done

| Date | Version | Item |
|---|---|---|
| 2026-12-16 | 7.1 | Search no longer waits on a rate-limited Reddit (answers from fetched posts at once; rests Reddit after a 429). |
| 2026-12-16 | 7.1 | Diagnostics path tested on the emulator: a logged problem reaches the report (links cut to their site) and shows in Settings → Help → Diagnostics. |
| 2026-12-16 | 7.1 | Every CI run's summary page lists each source and tube site as the emulator found them live. |
| 2026-12-16 | 7.0 | Rebuilt shell: feed and viewer lists survive process death, diagnostics log, database v2 with tested migration, quiet Offline mark, folded hold menu and playback settings, one-at-a-time tips, tabs that fit, faster CI. |
